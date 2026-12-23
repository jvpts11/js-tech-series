/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import static dev.jstech.tests.testkit.computers.ChainMachineSite.formed;
import static dev.jstech.tests.testkit.computers.ChainMachineSite.holds;
import static dev.jstech.tests.testkit.computers.ChainMachineSite.machine;
import static dev.jstech.tests.testkit.computers.ChainMachineSite.machineAt;
import static dev.jstech.tests.testkit.computers.ChainMachineSite.place;
import static dev.jstech.tests.testkit.computers.ChainMachineSite.portSide;

import dev.jstech.computers.chain.ChainChips;
import dev.jstech.computers.chain.ChainParts;
import dev.jstech.computers.chain.ChipWafers;
import dev.jstech.computers.chain.machine.ChainMachine;
import dev.jstech.computers.chain.machine.ChainMachineBlockEntity;
import dev.jstech.core.content.ItemEntry;
import dev.jstech.core.jstechseries.Element;
import dev.jstech.core.jstechseries.Elements;
import dev.jstech.core.jstechseries.SeriesChemicals;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.machine.ProcessingRecipe;
import dev.jstech.core.material.Forms;
import dev.jstech.core.material.Material;
import dev.jstech.core.material.MaterialLiquids;
import dev.jstech.core.material.MaterialUses;
import dev.jstech.core.material.MatterState;
import dev.jstech.core.matter.MatterStack;
import dev.jstech.core.matter.MatterTank;
import dev.jstech.tests.JsTests;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * A chip made in one pass (computers/docs/design/survival.md, "How a chip is made"), each step a recipe turning one of
 * the chip's wafers into the next: the Lithography Station exposes a silicon wafer through the chip's mask, which stays
 * in its slot; the Plasma Etcher etches it with its acid, or its chlorine plasma; the Ion Implanter dopes it with one
 * dust; the Deposition Chamber lays its wiring on and finishes it, up to four metals at once; the Packaging Line cuts
 * the finished wafer into its chips. Every wafer a step takes is made by the step before, so a network that only reads
 * recipes, as another mod's does, can make a chip from its silicon wafer. A machine makes nothing from more than it
 * takes.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class WaferGameTests {

    private static final String ARENA = "empty";
    /* The chips a memory wafer is cut into. */
    private static final int MEMORY_CHIPS = 8;
    /* The wafers of light: the gallium arsenide and AlGaInP lasers', and the gallium nitride laser's and LEDs'. */
    private static final int LIGHTS = 4;
    private static final int BUCKET = 1_000;

    private WaferGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void lithography_exposesAMemoryWaferThroughItsMask(final GameTestHelper helper) {
        final ChainMachine station = machine("lithography_vintage");
        final BlockPos terminal = formed(helper, station);
        final Item mask = ChainParts.MEMORY_MASKS.getFirst().get();
        helper.runAfterDelay(20, () -> {
            final IItemHandler in = machineAt(helper, terminal).getInventory();
            in.insertItem(0, new ItemStack(MaterialUses.item(Elements.of(Element.SILICON), Forms.WAFER).get()),
                    false);
            in.insertItem(1, new ItemStack(mask), false);
            pour(helper, station, SeriesChemicals.PHOTORESIST);
        });
        helper.succeedWhen(() -> {
            final ChainMachineBlockEntity machine = machineAt(helper, terminal);
            helper.assertTrue(holds(machine, vintageMemory(ChipWafers.Step.EXPOSED), 1),
                    "the memory chip's exposed wafer, for the etcher");
            helper.assertTrue(machine.getInventory().getStackInSlot(1).is(mask),
                    "the mask stays in its slot, never used up");
        });
    }

    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void etcher_etchesAnAdvancedWaferWithChlorineAndArgon(final GameTestHelper helper) {
        final BlockPos terminal = formed(helper, machine("plasma_etcher"));
        helper.runAfterDelay(20, () -> {
            final ChainMachineBlockEntity etcher = machineAt(helper, terminal);
            etcher.getInventory().insertItem(0, new ItemStack(advancedMemory(ChipWafers.Step.EXPOSED)), false);
            final List<MatterTank> gas = etcher.matter().inputs(MatterState.GAS);
            gas.get(0).set(new MatterStack(Elements.of(Element.CHLORINE), BUCKET));
            gas.get(1).set(new MatterStack(Elements.of(Element.ARGON), 100));
        });
        helper.succeedWhen(() -> helper.assertTrue(holds(machineAt(helper, terminal),
                advancedMemory(ChipWafers.Step.ETCHED), 1), "the Advanced wafer etched by its chlorine plasma"));
    }

    /* The acid an older era's wafers left in the etcher stays in its tank and stops no Advanced wafer. */
    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void etcher_etchesAnAdvancedWaferWithAcidLeftInIt(final GameTestHelper helper) {
        final ChainMachine machine = machine("plasma_etcher");
        final BlockPos terminal = formed(helper, machine);
        helper.runAfterDelay(20, () -> {
            pour(helper, machine, SeriesChemicals.HYDROFLUORIC_ACID);
            final ChainMachineBlockEntity etcher = machineAt(helper, terminal);
            etcher.getInventory().insertItem(0, new ItemStack(advancedMemory(ChipWafers.Step.EXPOSED)), false);
            final List<MatterTank> gas = etcher.matter().inputs(MatterState.GAS);
            gas.get(0).set(new MatterStack(Elements.of(Element.CHLORINE), BUCKET));
            gas.get(1).set(new MatterStack(Elements.of(Element.ARGON), 100));
        });
        helper.succeedWhen(() -> helper.assertTrue(holds(machineAt(helper, terminal),
                advancedMemory(ChipWafers.Step.ETCHED), 1), "the Advanced wafer is etched with old acid in the tank"));
    }

    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void etcher_etchesAVintageWaferWithItsAcid(final GameTestHelper helper) {
        final ChainMachine etcher = machine("plasma_etcher");
        final BlockPos terminal = formed(helper, etcher);
        helper.runAfterDelay(20, () -> {
            machineAt(helper, terminal).getInventory().insertItem(0,
                    new ItemStack(vintageMemory(ChipWafers.Step.EXPOSED)), false);
            pour(helper, etcher, SeriesChemicals.HYDROFLUORIC_ACID);
        });
        helper.succeedWhen(() -> helper.assertTrue(holds(machineAt(helper, terminal),
                vintageMemory(ChipWafers.Step.ETCHED), 1), "the etched wafer, for the implanter"));
    }

    /* What a machine was given is its own to spend: nothing draws its acid back out, whichever way it asks. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void etcher_givesNoneOfTheAcidItWasGivenBackOut(final GameTestHelper helper) {
        final ChainMachine etcher = machine("plasma_etcher");
        final BlockPos terminal = formed(helper, etcher);
        helper.runAfterDelay(20, () -> {
            pour(helper, etcher, SeriesChemicals.HYDROFLUORIC_ACID);
            final IFluidHandler whole = helper.getLevel().getCapability(Capabilities.FluidHandler.BLOCK,
                    helper.absolutePos(terminal), null);
            helper.assertTrue(whole != null, "the machine offers its tanks");
            final FluidStack acid = new FluidStack(MaterialLiquids.fluid(SeriesChemicals.HYDROFLUORIC_ACID).get(),
                    BUCKET);
            helper.assertTrue(whole.drain(BUCKET, IFluidHandler.FluidAction.EXECUTE).isEmpty()
                            && whole.drain(acid, IFluidHandler.FluidAction.EXECUTE).isEmpty(),
                    "no pipe or bucket draws the acid back out of the machine");
            int held = 0;
            for (int tank = 0; tank < whole.getTanks(); tank++) {
                held += whole.getFluidInTank(tank).getAmount();
            }
            helper.assertTrue(held == BUCKET, "the bucket of acid stays in the machine; it holds " + held);
            helper.succeed();
        });
    }

    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void implanter_dopesAWaferWithOneDust(final GameTestHelper helper) {
        final BlockPos terminal = formed(helper, machine("ion_implanter"));
        final Item phosphorus = MaterialUses.item(Elements.of(Element.PHOSPHORUS), Forms.DUST).get();
        helper.runAfterDelay(20, () -> {
            final IItemHandler in = machineAt(helper, terminal).getInventory();
            in.insertItem(0, new ItemStack(vintageMemory(ChipWafers.Step.ETCHED)), false);
            in.insertItem(1, new ItemStack(phosphorus), false);
        });
        helper.succeedWhen(() -> {
            final ChainMachineBlockEntity implanter = machineAt(helper, terminal);
            helper.assertTrue(holds(implanter, vintageMemory(ChipWafers.Step.DOPED), 1),
                    "the doped wafer, for the deposition chamber");
            helper.assertTrue(!holds(implanter, phosphorus, 1), "its one dust spent");
        });
    }

    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void deposition_finishesAVintageWaferWithItsAluminium(final GameTestHelper helper) {
        final BlockPos terminal = formed(helper, machine("deposition_chamber"));
        helper.runAfterDelay(20, () -> {
            final IItemHandler in = machineAt(helper, terminal).getInventory();
            in.insertItem(0, new ItemStack(vintageMemory(ChipWafers.Step.DOPED)), false);
            in.insertItem(1, new ItemStack(nugget(Element.ALUMINIUM), 2), false);
        });
        helper.succeedWhen(() -> helper.assertTrue(holds(machineAt(helper, terminal),
                vintageMemory(ChipWafers.Step.FINISHED), 1), "the finished wafer, for the packaging line"));
    }

    /* The Standard's wafer takes its copper, its tungsten and its gate's hafnium at once, through four inlets. */
    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void deposition_finishesAStandardWaferThroughItsFourInlets(final GameTestHelper helper) {
        final BlockPos terminal = formed(helper, machine("deposition_chamber"));
        final ChipWafers.Wafers memory = memory(HardwareEra.STANDARD);
        helper.runAfterDelay(20, () -> {
            final IItemHandler in = machineAt(helper, terminal).getInventory();
            in.insertItem(0, new ItemStack(nugget(Element.COPPER), 3), false);
            in.insertItem(1, new ItemStack(memory.at(ChipWafers.Step.DOPED).get()), false);
            in.insertItem(2, new ItemStack(nugget(Element.TUNGSTEN), 3), false);
            in.insertItem(3, new ItemStack(nugget(Element.HAFNIUM)), false);
        });
        helper.succeedWhen(() -> helper.assertTrue(holds(machineAt(helper, terminal),
                memory.at(ChipWafers.Step.FINISHED).get(), 1), "the Standard wafer finished with all four inputs"));
    }

    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void packaging_cutsAFinishedWaferIntoItsChips(final GameTestHelper helper) {
        final BlockPos terminal = formed(helper, machine("packaging_line"));
        helper.runAfterDelay(20, () -> {
            final IItemHandler in = machineAt(helper, terminal).getInventory();
            in.insertItem(0, new ItemStack(vintageMemory(ChipWafers.Step.FINISHED)), false);
            in.insertItem(1, new ItemStack(ChainParts.CERAMIC_PACKAGE.get(), MEMORY_CHIPS), false);
            in.insertItem(2, new ItemStack(ChainParts.ALUMINIUM_BONDING_WIRE.get(), 2 * MEMORY_CHIPS), false);
        });
        helper.succeedWhen(() -> helper.assertTrue(holds(machineAt(helper, terminal),
                ChainParts.MEMORY_CHIPS.getFirst().get(), MEMORY_CHIPS), "eight memory chips, each in ceramic"));
    }

    /*
     * A lot bigger than one stack, as two wafers' packages fed at once, lies over two slots: the line takes the first
     * run's from one and the second's from the other, and makes both.
     */
    @GameTest(template = ARENA, timeoutTicks = 900)
    public static void packaging_takesALotLyingOverTwoSlots(final GameTestHelper helper) {
        final BlockPos terminal = formed(helper, machine("packaging_line"));
        helper.runAfterDelay(20, () -> {
            final IItemHandler in = machineAt(helper, terminal).getInventory();
            in.insertItem(0, new ItemStack(vintageMemory(ChipWafers.Step.FINISHED), 2), false);
            in.insertItem(1, new ItemStack(ChainParts.CERAMIC_PACKAGE.get(), MEMORY_CHIPS), false);
            in.insertItem(2, new ItemStack(ChainParts.ALUMINIUM_BONDING_WIRE.get(), 4 * MEMORY_CHIPS), false);
            in.insertItem(3, new ItemStack(ChainParts.CERAMIC_PACKAGE.get(), MEMORY_CHIPS), false);
        });
        helper.succeedWhen(() -> helper.assertTrue(holds(machineAt(helper, terminal),
                ChainParts.MEMORY_CHIPS.getFirst().get(), 2 * MEMORY_CHIPS), "both wafers packaged"));
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void lithography_makesNothingFromMoreThanItTakes(final GameTestHelper helper) {
        final ChainMachine station = machine("lithography_vintage");
        final BlockPos terminal = formed(helper, station);
        helper.runAfterDelay(20, () -> {
            final IItemHandler in = machineAt(helper, terminal).getInventory();
            in.insertItem(0, new ItemStack(MaterialUses.item(Elements.of(Element.SILICON), Forms.WAFER).get(), 2),
                    false);
            in.insertItem(1, new ItemStack(Items.COBBLESTONE), false);
            pour(helper, station, SeriesChemicals.PHOTORESIST);
        });
        helper.runAfterDelay(160, () -> {
            helper.assertTrue(!holds(machineAt(helper, terminal), vintageMemory(ChipWafers.Step.EXPOSED), 1),
                    "no wafer is exposed with no mask, a stray block in the mask's slot");
            helper.succeed();
        });
    }

    /*
     * Every chip's route is recipes a network reads as any other: each of its wafers is made by exactly one recipe,
     * from the wafer before it (the exposed one from a plain wafer, through its mask as the tool), and the Packaging
     * Line cuts the finished one into the chip. A wafer of light included: its finished wafer has a recipe to show.
     */
    @GameTest(template = ARENA)
    public static void everyChipsWafers_areMadeByOneRecipeFromTheWaferBefore(final GameTestHelper helper) {
        final List<ProcessingRecipe> recipes = new ArrayList<>();
        for (final RecipeHolder<?> holder : helper.getLevel().getRecipeManager().getRecipes()) {
            if (holder.value() instanceof ProcessingRecipe recipe) {
                recipes.add(recipe);
            }
        }
        final List<String> wrong = new ArrayList<>();
        for (final ChipWafers.Wafers wafers : ChipWafers.all()) {
            Item before = null;
            // The steps it takes, in their order: a qubit's wafer goes from its exposure straight to the deposition.
            for (final ItemEntry<Item> at : wafers.steps().values()) {
                final Item wafer = at.get();
                final List<ProcessingRecipe> making = recipes.stream()
                        .filter(recipe -> recipe.outputs().stream().anyMatch(out -> out.is(wafer))).toList();
                if (making.size() != 1) {
                    wrong.add(wafer + " is made by " + making.size() + " recipes");
                } else if (before == null ? !takes(making.getFirst().catalysts(), wafers.mask().get())
                        : !takes(making.getFirst().inputs(), before)) {
                    wrong.add(wafer + " is not made from " + (before == null ? "its mask" : before));
                }
                before = wafer;
            }
            final Item finished = before;
            final Item chip = wafers.made().get();
            if (recipes.stream().noneMatch(recipe -> takes(recipe.inputs(), finished)
                    && recipe.outputs().stream().anyMatch(out -> out.is(chip)))) {
                wrong.add(finished + " is cut into no " + chip);
            }
        }
        helper.assertTrue(wrong.isEmpty(), wrong.size() + " wafers off their route: "
                + String.join("; ", wrong.subList(0, Math.min(8, wrong.size()))));
        helper.succeed();
    }

    /* Every mask exposes some chip's wafers and every chip the chain makes has its own, the four of light too. */
    @GameTest(template = ARENA)
    public static void everyMaskAndEveryChip_haveTheirWafers(final GameTestHelper helper) {
        final Set<Item> masks = new HashSet<>();
        final Set<Item> chips = new HashSet<>();
        for (final ChipWafers.Wafers wafers : ChipWafers.all()) {
            masks.add(wafers.mask().get());
            chips.add(wafers.made().get());
        }
        final Set<Item> expected = new HashSet<>();
        final Set<Item> made = new HashSet<>();
        for (int i = 0; i < ChainParts.ERAS.size(); i++) {
            expected.add(ChainParts.MEMORY_MASKS.get(i).get());
            expected.add(ChainParts.CONTROLLER_MASKS.get(i).get());
            made.add(ChainParts.MEMORY_CHIPS.get(i).get());
            made.add(ChainParts.CONTROLLER_CHIPS.get(i).get());
        }
        for (final ChainChips.Die die : ChainChips.all()) {
            expected.add(die.mask().get());
            made.add(die.chip().get());
        }
        expected.add(ChainChips.LASER_DIODE_MASK.get());
        expected.add(ChainChips.LED_MASK.get());
        helper.assertTrue(masks.equals(expected), "every mask exposes wafers: " + masks.size() + " of "
                + expected.size());
        helper.assertTrue(chips.containsAll(made) && ChipWafers.all().size() == made.size() + LIGHTS,
                "every chip has its wafers, and the four of light theirs: " + ChipWafers.all().size());
        helper.succeed();
    }

    /* Whether one of {@code ingredients} takes {@code item}. */
    private static boolean takes(final List<SizedIngredient> ingredients, final Item item) {
        return ingredients.stream().anyMatch(ingredient -> ingredient.ingredient().test(new ItemStack(item)));
    }

    /* The Vintage memory chip's wafer after {@code step}. */
    private static Item vintageMemory(final ChipWafers.Step step) {
        return memory(HardwareEra.VINTAGE).at(step).get();
    }

    /* The Advanced memory chip's wafer after {@code step}. */
    private static Item advancedMemory(final ChipWafers.Step step) {
        return memory(HardwareEra.ADVANCED).at(step).get();
    }

    /* The wafers of {@code era}'s memory chip. */
    private static ChipWafers.Wafers memory(final Era era) {
        return ChipWafers.ofChip(ChainParts.MEMORY_CHIPS.get(ChainParts.ERAS.indexOf(era)).get()).orElseThrow();
    }

    private static Item nugget(final Element element) {
        return MaterialUses.item(Elements.of(element), Forms.NUGGET).get();
    }

    /* A bucket of {@code liquid} poured in through the machine's liquid inlet. */
    private static void pour(final GameTestHelper helper, final ChainMachine machine, final Material liquid) {
        final BlockPos at = helper.absolutePos(place(machine, "liquid_inlet"));
        final IFluidHandler inlet = helper.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, at,
                portSide(helper, at, Capabilities.FluidHandler.BLOCK));
        helper.assertTrue(inlet != null, "the liquid inlet opens onto the machine");
        inlet.fill(new FluidStack(MaterialLiquids.fluid(liquid).get(), BUCKET), IFluidHandler.FluidAction.EXECUTE);
    }
}
