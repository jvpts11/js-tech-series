/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.block.part.CraftingInterfacePart;
import dev.jstech.computers.block.part.ReceivingBusPart;
import dev.jstech.computers.chain.ChainParts;
import dev.jstech.computers.chain.ChipWafers;
import dev.jstech.computers.crafting.CraftPlanner;
import dev.jstech.computers.crafting.CraftingFloor;
import dev.jstech.computers.crafting.NetworkProcessingOperation;
import dev.jstech.computers.crafting.NetworkRecipe;
import dev.jstech.computers.crafting.PatternWorkbench;
import dev.jstech.computers.crafting.ProcessingPattern;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.jstechseries.Element;
import dev.jstech.core.jstechseries.Elements;
import dev.jstech.core.jstechseries.SeriesChemicals;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.machine.ProcessingMachineBlockEntity;
import dev.jstech.core.material.Forms;
import dev.jstech.core.material.MaterialLiquids;
import dev.jstech.core.material.MaterialUses;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.ChainMachineSite;
import dev.jstech.tests.testkit.computers.CraftingRig;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * A machine-pattern input that lasts several runs, as a Lithography Station's mask lasts every wafer it exposes: it is
 * kept in the machine, put in only when the machine holds none, and planned once for every few runs it lasts.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class KeptInputGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 4;
    /* The station stands clear of the standard crafting network, its front west corner here. */
    private static final BlockPos STATION_CORNER = new BlockPos(2, 1, 5);
    private static final int LASTS = 8;
    /* A bucket of photoresist; a pattern's timeout longer than a station's step. */
    private static final int BUCKET = 1_000;
    private static final int STATION_TIMEOUT = 600;

    private KeptInputGameTests() {
    }

    /** A kept input keeps its runs through a pattern file; a file written before inputs could last reads as one run. */
    @GameTest(template = ARENA)
    public static void pattern_aKeptInputKeepsItsRunsInAFile(final GameTestHelper helper) {
        final RegistryOps<Tag> ops = RegistryOps.create(NbtOps.INSTANCE, helper.getLevel().registryAccess());
        final ProcessingPattern.ProcessingInput kept =
                new ProcessingPattern.ProcessingInput(StorageKey.of(new ItemStack(Items.REDSTONE)), 1, false, LASTS);
        final Tag written = ProcessingPattern.ProcessingInput.CODEC.encodeStart(ops, kept).getOrThrow();
        helper.assertTrue(ProcessingPattern.ProcessingInput.CODEC.parse(ops, written).getOrThrow().equals(kept),
                "the file gives the input back lasting eight runs");
        final CompoundTag old = ((CompoundTag) written).copy();
        old.remove("lasts");
        helper.assertTrue(ProcessingPattern.ProcessingInput.CODEC.parse(ops, old).getOrThrow().lasts() == 1,
                "an older file's input lasts one run, as every input did");
        helper.assertTrue(kept.lasting(0).lasts() == 1 && kept.lasting(1 << 20).lasts()
                        == ProcessingPattern.ProcessingInput.MOST_LASTS, "the runs are held between 1 and the most");
        helper.assertTrue(kept.need(9) == 2 && kept.lasting(1).need(9) == 9,
                "nine runs take two of an input lasting eight, nine of one lasting one");
        helper.succeed();
    }

    /** Three steps that each keep the same input take one of it between them, as the machine keeps it between jobs. */
    @GameTest(template = ARENA)
    public static void planner_stepsOfOneKeptInputTakeOneBetweenThem(final GameTestHelper helper) {
        final List<ProcessingPattern> kept = chain(LASTS);
        final Map<StorageKey, Long> stock = Map.of(key(Items.COBBLESTONE), 64L, key(Items.REDSTONE), 64L);
        final CraftPlanner.Plan one = CraftPlanner.plan(key(Items.STONE_BRICKS), 1, List.of(), kept, stock);
        helper.assertTrue(one.feasible() && one.rawConsumption().get(key(Items.REDSTONE)) == 1L,
                "one brick takes one redstone over its three steps; took " + one.rawConsumption());
        final CraftPlanner.Plan many = CraftPlanner.plan(key(Items.STONE_BRICKS), 16, List.of(), kept, stock);
        helper.assertTrue(many.rawConsumption().get(key(Items.REDSTONE)) == 6L,
                "sixteen bricks, forty-eight runs, take six; took " + many.rawConsumption());
        final CraftPlanner.Plan each = CraftPlanner.plan(key(Items.STONE_BRICKS), 1, List.of(), chain(1), stock);
        helper.assertTrue(each.rawConsumption().get(key(Items.REDSTONE)) == 3L,
                "fed every run, it takes one a step; took " + each.rawConsumption());
        final CraftPlanner.Plan scarce = CraftPlanner.plan(key(Items.STONE_BRICKS), 1, List.of(), kept,
                Map.of(key(Items.COBBLESTONE), 1L, key(Items.REDSTONE), 1L));
        helper.assertTrue(scarce.feasible(), "a single redstone is enough for one brick; missing " + scarce.missing());
        helper.succeed();
    }

    /**
     * The interface reads the machine rather than counting what it fed: a Lithography Station's mask, the tool its
     * recipe keeps in it, is lent once for a job of two wafers, never one a run, and goes back when the job ends.
     */
    @GameTest(template = ARENA, timeoutTicks = 2400)
    public static void engine_aKeptToolIsLentOnceForTheWholeJob(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final TestWorldBuilder.CraftingNetwork net = world.buildCraftingNetwork();
        final BlockPos terminal = ChainMachineSite.formed(helper, ChainMachineSite.machine("lithography_vintage"),
                STATION_CORNER);
        // The station draws its item inlet's and outlet's ports on their east faces: each is met there.
        final CraftingFloor.Site feeding = new CraftingFloor.Site(STATION_CORNER.offset(3, 0, 0), Direction.WEST);
        final CraftingFloor.Site receiving = new CraftingFloor.Site(STATION_CORNER.offset(3, 0, 1), Direction.WEST);
        CraftingRig.lay(world, new BlockPos(5, 2, 3), new BlockPos(5, 2, 4), new BlockPos(5, 2, 5), feeding.cable(),
                new BlockPos(5, 2, 6), receiving.cable());
        final CraftingInterfacePart part = CraftingRig.addPart(world, feeding,
                new CraftingInterfacePart(HardwareEra.STANDARD));
        CraftingRig.addPart(world, receiving, new ReceivingBusPart());
        final Item silicon = MaterialUses.item(Elements.of(Element.SILICON), Forms.WAFER).get();
        final Item mask = ChainParts.MEMORY_MASKS.getFirst().get();
        final ProcessingPattern expose = new ProcessingPattern(
                List.of(new ProcessingPattern.ProcessingInput(key(silicon), 1),
                        new ProcessingPattern.ProcessingInput(key(mask), 1, false,
                                ProcessingPattern.ProcessingInput.MOST_LASTS)),
                List.of(new ProcessingPattern.ProcessingOutput(StorageKey.of(wafer(ChipWafers.Step.EXPOSED)), 1,
                        ProcessingPattern.FULL_CHANCE)), STATION_TIMEOUT);
        final AtomicReference<NetworkProcessingOperation> op = new AtomicReference<>();
        final AtomicInteger most = new AtomicInteger();
        helper.startSequence()
                .thenExecuteAfter(SETTLE + 2, () -> {
                    net.rack().getServerStorage(0).insert(key(silicon), 2);
                    net.rack().getServerStorage(0).insert(key(mask), 2);
                    helper.assertTrue(part.place(NetworkRecipe.ofProcessing(expose)), "the interface takes it");
                    final BlockPos inlet = helper.absolutePos(STATION_CORNER.offset(1, 1, 1));
                    final IFluidHandler resist = helper.getLevel().getCapability(Capabilities.FluidHandler.BLOCK,
                            inlet, ChainMachineSite.portSide(helper, inlet, Capabilities.FluidHandler.BLOCK));
                    helper.assertTrue(resist != null, "the station's liquid inlet takes its photoresist");
                    resist.fill(new FluidStack(MaterialLiquids.fluid(SeriesChemicals.PHOTORESIST).get(), BUCKET),
                            IFluidHandler.FluidAction.EXECUTE);
                    net.cc().forgetFloor();
                })
                .thenExecuteAfter(SETTLE, () -> op.set(net.mainframe().submitNetworkProcessing(expose, 2, "kept")))
                .thenWaitUntil(() -> {
                    most.accumulateAndGet(masksIn(helper, terminal), Math::max);
                    helper.assertTrue(op.get().isDone(), "both wafers are exposed");
                })
                .thenExecute(() -> {
                    helper.assertTrue(op.get().produced() == 2, "both wafers came back: " + op.get().produced());
                    helper.assertTrue(most.get() == 1, "one mask was lent for the whole job, never one a run; the "
                            + "station held up to " + most.get());
                    final long back = net.storage(helper.getLevel()).count(key(mask));
                    helper.assertTrue(back == 2 && masksIn(helper, terminal) == 0,
                            "the mask is back on the network when the job ends; it holds " + back);
                })
                .thenSucceed();
    }

    /** The Studio's machine draft makes an input it is told lasts several runs a kept one, and keeps that saved. */
    @GameTest(template = ARENA)
    public static void studio_anInputSetToLastSeveralRunsIsKept(final GameTestHelper helper) {
        final PatternWorkbench studio = new PatternWorkbench();
        studio.setProcCell(false, 0, new PatternWorkbench.DataCell(key(Items.REDSTONE), 1, false));
        studio.setProcCell(true, 0, new PatternWorkbench.DataCell(key(Items.STONE), 1, false));
        studio.setInputLasts(0, LASTS);
        helper.assertTrue(studio.processingPattern().inputs().getFirst().lasts() == LASTS, "the pattern keeps it");
        final CompoundTag saved = new CompoundTag();
        studio.save(saved, helper.getLevel().registryAccess());
        final PatternWorkbench reloaded = new PatternWorkbench();
        reloaded.load(saved, helper.getLevel().registryAccess());
        helper.assertTrue(reloaded.inputLasts(0) == LASTS, "the draft keeps it through a save");
        studio.setProcCell(false, 0, null);
        helper.assertTrue(studio.inputLasts(0) == 1, "a cleared cell lasts one run again");
        studio.setInputLasts(0, LASTS);
        helper.assertTrue(studio.inputLasts(0) == 1, "an empty cell takes no runs");
        helper.succeed();
    }

    /**
     * A recipe brought from the viewer with a tool, a mask its machine never uses up, keeps the tool in the machine for
     * as many runs as an input lasts, so each job lends it; its other inputs are fed with every run.
     */
    @GameTest(template = ARENA)
    public static void studio_aToolFromTheViewerIsKeptInTheMachine(final GameTestHelper helper) {
        final PatternWorkbench studio = new PatternWorkbench();
        studio.applyProcessingCells(List.of(new PatternWorkbench.DataCell(key(Items.COBBLESTONE), 1, false),
                new PatternWorkbench.DataCell(key(ChainParts.MEMORY_MASKS.getFirst().get()), 1, false)),
                List.of(new PatternWorkbench.DataCell(key(Items.STONE), 1, false)), List.of(1, 7, -1));
        helper.assertTrue(studio.inputLasts(0) == 1, "the cobblestone is fed every run");
        helper.assertTrue(studio.inputLasts(1) == ProcessingPattern.ProcessingInput.MOST_LASTS
                && studio.processingPattern().inputs().get(1).kept(), "the mask is kept, lent to each job");
        helper.assertTrue(studio.inputLasts(7) == 1, "a tool where no input stands is nothing");
        helper.succeed();
    }

    /* Cobblestone to stone to smooth stone to bricks, each step taking a redstone that lasts {@code lasts} runs. */
    private static List<ProcessingPattern> chain(final int lasts) {
        final Item[] steps = {Items.COBBLESTONE, Items.STONE, Items.SMOOTH_STONE, Items.STONE_BRICKS};
        final List<ProcessingPattern> out = new ArrayList<>();
        for (int i = 0; i < steps.length - 1; i++) {
            out.add(new ProcessingPattern(
                    List.of(new ProcessingPattern.ProcessingInput(key(steps[i]), 1),
                            new ProcessingPattern.ProcessingInput(key(Items.REDSTONE), 1, false, lasts)),
                    List.of(new ProcessingPattern.ProcessingOutput(key(steps[i + 1]), 1,
                            ProcessingPattern.FULL_CHANCE)), 200));
        }
        return out;
    }

    private static StorageKey key(final Item item) {
        return StorageKey.of(new ItemStack(item));
    }

    /* The Vintage memory chip's wafer after {@code step}. */
    private static ItemStack wafer(final ChipWafers.Step step) {
        return new ItemStack(ChipWafers.ofChip(ChainParts.MEMORY_CHIPS.getFirst().get()).orElseThrow().at(step).get());
    }

    /* How many masks the station at {@code terminal} holds in its input slots. */
    private static int masksIn(final GameTestHelper helper, final BlockPos terminal) {
        final ProcessingMachineBlockEntity machine = ChainMachineSite.machineAt(helper, terminal);
        int held = 0;
        for (int slot = 0; slot < machine.layout().firstOutput(); slot++) {
            final ItemStack stack = machine.getInventory().getStackInSlot(slot);
            if (machine.usesAsTool(stack)) {
                held += stack.getCount();
            }
        }
        return held;
    }
}
