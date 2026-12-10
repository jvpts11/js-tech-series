/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.block.part.CraftingInterfacePart;
import dev.jstech.computers.blockentity.CraftingComputerBlockEntity;
import dev.jstech.computers.blockentity.PatternEncoderBlockEntity;
import dev.jstech.computers.crafting.CraftingFloor;
import dev.jstech.computers.crafting.CraftingPattern;
import dev.jstech.computers.crafting.NetworkRecipe;
import dev.jstech.computers.crafting.PatternWorkbench;
import dev.jstech.computers.crafting.RecipeBook;
import dev.jstech.computers.operation.payload.PatternStudioPayloads;
import dev.jstech.computers.operation.payload.PatternStudioStatePayload;
import dev.jstech.computers.os.fs.CraftFile;
import dev.jstech.computers.os.media.MediaReaderBlockEntity;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.CraftFiles;
import dev.jstech.tests.testkit.computers.CraftingRig;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * The Pattern Studio's workbench on a computer: its drafts survive the machine's save, the Recipe Book lays a
 * recipe out with the tags its ingredients stand for and pairs a machine recipe with a machine the data maps,
 * the state a window receives says what the network holds behind each cell and which drives hold files, and
 * a finished draft goes to the encoder, the disk and the Recipe ROM.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class PatternStudioGameTests {

    private PatternStudioGameTests() {
    }

    private static final String ARENA = "empty";
    private static final int SETTLE = 4;
    private static final BlockPos ENCODER = new BlockPos(5, 2, 1);
    private static final BlockPos DVD_DRIVE = new BlockPos(5, 2, 3);
    private static final BlockPos INTERFACE_CABLE = new BlockPos(6, 2, 2);

    @GameTest(template = ARENA)
    public static void workbench_draftsSurviveTheComputersSave(final GameTestHelper helper) {
        final HolderLookup.Provider reg = helper.getLevel().registryAccess();
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final CraftingComputerBlockEntity cc = world.placeRunningCraftingComputer(new BlockPos(2, 2, 2));
        final PatternWorkbench studio = cc.studio();
        studio.setGhost(0, new ItemStack(Items.OAK_LOG));
        studio.setAnyTag(0, "minecraft:logs");
        studio.setBenchName("Planks of any log", "the log the network has most of");
        studio.setProcCell(false, 2, new PatternWorkbench.DataCell(StorageKey.of(Items.RAW_IRON), 3, false));
        studio.setProcCell(true, 0, new PatternWorkbench.DataCell(StorageKey.of(Items.IRON_INGOT), 1, false));
        studio.setOutputChance(0, 50);
        studio.setProcTimeout(600);
        studio.setProcName("Smelt", "");
        studio.addStage(dev.jstech.computers.crafting.MultiStagePattern.Stage.proc(
                CraftFiles.furnaceIron(200)));
        studio.setPipelineName("Iron line", "");
        studio.remember(PatternWorkbench.Kind.MACHINE, "disk", "smelt.craft");

        final CompoundTag saved = new CompoundTag();
        studio.save(saved, reg);
        final PatternWorkbench back = new PatternWorkbench();
        back.load(saved, reg);
        helper.assertTrue(back.grid().get(0).is(Items.OAK_LOG) && "minecraft:logs".equals(back.anyTags().get(0)),
                "the bench cell and its tag survive");
        helper.assertTrue("Planks of any log".equals(back.benchName()), "the bench name survives");
        helper.assertTrue(back.procInput(2) != null && back.procInput(2).amount() == 3
                && back.procOutput(0) != null && back.outputChance(0) == 50, "the machine cells survive");
        helper.assertTrue(back.procTimeout() == 600 && "Smelt".equals(back.procName()),
                "the machine header survives");
        helper.assertTrue(back.stages().size() == 1 && "Iron line".equals(back.pipelineName()), "the pipeline survives");
        helper.assertTrue("smelt.craft".equals(back.openedFile(PatternWorkbench.Kind.MACHINE))
                && "disk".equals(back.openedSource(PatternWorkbench.Kind.MACHINE)), "the provenance survives");

        // The computer itself carries it: its own save holds the drafts under its Studio tag.
        final CompoundTag ccTag = cc.saveWithFullMetadata(reg);
        helper.assertTrue(ccTag.contains("Studio") && ccTag.getCompound("Studio").contains("Grid"),
                "the computer saves its workbench");
        helper.succeed();
    }

    /**
     * A recipe brought from the viewer keeps the chance its byproduct comes by, as the crusher's raw nickel gives
     * ruthenium dust in 5 runs of 100, so a plan counts it at its chance; its main output comes every run.
     */
    @GameTest(template = ARENA)
    public static void transfer_keepsTheChanceEachOutputComesBy(final GameTestHelper helper) {
        final CraftingComputerBlockEntity cc = TestWorldBuilder.forGameTest(helper)
                .placeRunningCraftingComputer(new BlockPos(2, 2, 2));
        final StorageKey dust = StorageKey.of(Items.GLOWSTONE_DUST);
        PatternStudioPayloads.applyProcessingCells(cc,
                List.of(new PatternWorkbench.DataCell(StorageKey.of(Items.RAW_IRON), 1, false)),
                List.of(new PatternWorkbench.DataCell(StorageKey.of(Items.IRON_INGOT), 2, false),
                        new PatternWorkbench.DataCell(dust, 1, false)),
                List.of(100, 5), List.of());
        final PatternWorkbench studio = cc.studio();
        helper.assertTrue(studio.outputChance(0) == 100 && studio.outputChance(1) == 5,
                "each output keeps its chance; got " + studio.outputChance(0) + " and " + studio.outputChance(1));
        helper.assertTrue(studio.processingPattern().outputs().get(1).chancePercent() == 5,
                "the pattern made of the draft keeps it");
        // A transfer that names no chances is a recipe whose outputs all come every run.
        studio.applyProcessingCells(List.of(new PatternWorkbench.DataCell(StorageKey.of(Items.RAW_IRON), 1, false)),
                List.of(new PatternWorkbench.DataCell(dust, 1, false)));
        helper.assertTrue(studio.outputChance(0) == 100, "a transfer with no chances comes every run");
        helper.succeed();
    }

    /**
     * A recipe brought from the viewer is a new draft, and goes by no name the last draft was saved under: the old
     * name stayed, and a new pattern was saved as furnace_2.craft beside the furnace one.
     */
    @GameTest(template = ARENA)
    public static void transfer_dropsTheNameTheLastDraftWentBy(final GameTestHelper helper) {
        final CraftingComputerBlockEntity cc = TestWorldBuilder.forGameTest(helper)
                .placeRunningCraftingComputer(new BlockPos(2, 2, 2));
        final PatternWorkbench studio = cc.studio();
        studio.setProcName("furnace", "smelts iron");
        studio.setBenchName("chest", "");
        PatternStudioPayloads.applyProcessingCells(cc,
                List.of(new PatternWorkbench.DataCell(StorageKey.of(Items.RAW_IRON), 1, false)),
                List.of(new PatternWorkbench.DataCell(StorageKey.of(Items.IRON_INGOT), 1, false)),
                List.of(100), List.of());
        helper.assertTrue(studio.procName().isEmpty(),
                "the machine draft's old name is gone; got " + studio.procName());
        PatternStudioPayloads.applyBenchGrid(cc, helper.getLevel(),
                Collections.nCopies(9, new ItemStack(Items.OAK_PLANKS)), "");
        helper.assertTrue(studio.benchName().isEmpty(), "the bench draft's too; got " + studio.benchName());
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void recipeLayout_benchGridAndTags(final GameTestHelper helper) {
        final var level = helper.getLevel();
        // A chest: eight planks around an empty middle, and every planks ingredient stands for the planks tag.
        final var chest = level.getRecipeManager().byKey(ResourceLocation.withDefaultNamespace("chest")).orElseThrow();
        final List<ItemStack> grid = RecipeBook.benchGrid(chest.value());
        helper.assertTrue(grid.size() == 9 && grid.get(4).isEmpty() && !grid.get(0).isEmpty(),
                "the chest lays out on the 3x3 grid with an empty middle");
        final List<String> tags = RecipeBook.benchTags(chest.value());
        helper.assertTrue("minecraft:planks".equals(tags.get(0)) && tags.get(4).isEmpty(),
                "a planks ingredient stands for the planks tag; got " + tags);
        // A shapeless recipe fills the grid in reading order, and a single-item ingredient carries no tag.
        final var nugget = level.getRecipeManager().byKey(ResourceLocation.withDefaultNamespace("iron_nugget")).orElseThrow();
        final List<ItemStack> nuggetGrid = RecipeBook.benchGrid(nugget.value());
        helper.assertTrue(nuggetGrid.get(0).is(Items.IRON_INGOT) && nuggetGrid.get(1).isEmpty(),
                "the nugget recipe puts its one ingot in the first cell");
        helper.assertTrue(RecipeBook.benchTags(nugget.value()).get(0).isEmpty(), "an exact ingredient has no tag");
        helper.succeed();
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void studioState_showsStockDrivesEncoderAndRom(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final TestWorldBuilder.CraftingNetwork net = world.buildCraftingNetwork();
        world.setBlock(ENCODER, ComputingModule.PATTERN_ENCODER.get());
        world.setBlock(DVD_DRIVE, ComputingModule.DVD_DRIVE.get());
        final PatternEncoderBlockEntity encoder = world.blockEntity(ENCODER, PatternEncoderBlockEntity.class);
        encoder.media().setStackInSlot(0, new ItemStack(ComputingModule.DVD_RW.get()));
        final MediaReaderBlockEntity drive = world.blockEntity(DVD_DRIVE, MediaReaderBlockEntity.class);
        final ItemStack disc = new ItemStack(ComputingModule.DVD_RW.get());
        CraftFiles.writeBench(disc, CraftFiles.oakPlanks(), helper.getLevel().registryAccess());
        drive.mediaSlot().setStackInSlot(0, disc);
        net.seed(Items.BIRCH_PLANKS, 20);
        net.seed(Items.OAK_PLANKS, 5);

        final PatternWorkbench studio = net.cc().studio();
        for (int i = 0; i < 9; i++) {
            if (i != 4) {
                studio.setGhost(i, new ItemStack(Items.OAK_PLANKS));
                studio.setAnyTag(i, "minecraft:planks");
            }
        }
        helper.startSequence()
                .thenExecuteAfter(SETTLE + 2, () -> {
                    studio.refreshPreview(helper.getLevel());
                    helper.assertTrue(studio.preview().is(Items.CHEST), "eight planks preview a chest");
                    final PatternStudioStatePayload state =
                            PatternStudioPayloads.buildState(helper.getLevel(), net.cc(), Text.EMPTY, -1);
                    final PatternStudioStatePayload.BenchCell cell = state.bench().get(0);
                    helper.assertTrue(cell.resolved().is(Items.BIRCH_PLANKS) && cell.stock() == 20L,
                            "an any-planks cell resolves to the planks the network has most of; got "
                                    + cell.resolved() + " x" + cell.stock());
                    helper.assertTrue(state.encoder().linked() && "Standard".equals(state.encoder().era().english())
                            && !state.encoder().media().isEmpty(), "the linked encoder is reported; got " + state.encoder());
                    boolean discListed = false;
                    for (final PatternStudioStatePayload.Drive d : state.drives()) {
                        if (d.key().startsWith("media:") && d.files().contains("oak_planks.craft")) {
                            discListed = true;
                        }
                    }
                    helper.assertTrue(discListed, "the drive's disc and its file are listed; got " + state.drives());
                    helper.assertTrue(state.craftingComputer() && state.hasCard() && !state.romHasBench(),
                            "a Crafting Computer with a card, the draft not yet in the ROM");
                    helper.assertTrue(net.cc().loadPattern(studio.benchPattern()), "the draft loads into the ROM");
                    final PatternStudioStatePayload after =
                            PatternStudioPayloads.buildState(helper.getLevel(), net.cc(), Text.EMPTY, -1);
                    helper.assertTrue(after.romHasBench(), "the state says the draft is in the ROM now");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void studio_opensAMachineFileWithItsName(final GameTestHelper helper) {
        final HolderLookup.Provider reg = helper.getLevel().registryAccess();
        final String content = CraftFile.serializeProcessing(CraftFiles.furnaceIron(300)
                .withName("Iron by furnace", "for the rails"), reg).orElseThrow();
        final PatternWorkbench studio = new PatternWorkbench();
        studio.loadMachine(CraftFile.parseProcessing(content, reg).orElseThrow(), "disk", "iron_by_furnace.craft");
        helper.assertTrue("Iron by furnace".equals(studio.procName()) && "for the rails".equals(studio.procNote()),
                "a machine recipe saved with a name opens with it: " + studio.procName() + ", " + studio.procNote());
        // A draft saved before it was named keeps no name, and opens with none: the Name field shows the file's own.
        final String unnamed = CraftFile.serializeProcessing(CraftFiles.furnaceIron(300), reg).orElseThrow();
        studio.loadMachine(CraftFile.parseProcessing(unnamed, reg).orElseThrow(), "disk", "iron_ingot.craft");
        helper.assertTrue(studio.procName().isEmpty(), "an unnamed file opens unnamed: " + studio.procName());
        helper.succeed();
    }

    /**
     * Load puts a machine recipe into the interface chosen, not the first with room; with none chosen, the first; a
     * chosen one gone says so and the recipe goes nowhere.
     */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void studio_loadsIntoTheInterfaceChosen(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final TestWorldBuilder.CraftingNetwork net = world.buildCraftingNetwork();
        CraftingRig.lay(world, INTERFACE_CABLE);
        final CraftingInterfacePart first = new CraftingInterfacePart(HardwareEra.STANDARD);
        final CraftingInterfacePart chosen = new CraftingInterfacePart(HardwareEra.STANDARD);
        CraftingRig.addPart(world, new CraftingFloor.Site(INTERFACE_CABLE, Direction.EAST), first);
        CraftingRig.addPart(world, new CraftingFloor.Site(INTERFACE_CABLE, Direction.UP), chosen);
        helper.setBlock(INTERFACE_CABLE.east(), Blocks.FURNACE);
        helper.setBlock(INTERFACE_CABLE.above(), Blocks.FURNACE);
        final PatternWorkbench studio = net.cc().studio();
        studio.setProcCell(false, 0, new PatternWorkbench.DataCell(StorageKey.of(Items.RAW_IRON), 1, false));
        studio.setProcCell(true, 0, new PatternWorkbench.DataCell(StorageKey.of(Items.IRON_INGOT), 1, false));
        helper.startSequence()
                .thenExecuteAfter(SETTLE + 2, () -> {
                    final ServerLevel level = helper.getLevel();
                    net.cc().forgetFloor();
                    final String gone = GameText.resolve(PatternStudioPayloads.loadIntoRom(level, net.cc(),
                            PatternWorkbench.Kind.MACHINE, UUID.randomUUID().toString()));
                    helper.assertTrue(gone.startsWith("Not loaded: that interface is no longer")
                            && first.patterns().isEmpty() && chosen.patterns().isEmpty(),
                            "an interface gone is said gone, and the recipe goes into none: " + gone);
                    final String loaded = GameText.resolve(PatternStudioPayloads.loadIntoRom(level, net.cc(),
                            PatternWorkbench.Kind.MACHINE, chosen.id().toString()));
                    final BlockPos furnace = helper.absolutePos(INTERFACE_CABLE.above());
                    helper.assertTrue(chosen.patterns().size() == 1 && first.patterns().isEmpty(),
                            "the recipe goes into the interface chosen, not the first: " + loaded);
                    helper.assertTrue(loaded.endsWith("placed in Furnace (" + furnace.getX() + ", " + furnace.getY()
                            + ", " + furnace.getZ() + ")"), "and says so by its machine: " + loaded);
                    studio.setProcCell(true, 0, new PatternWorkbench.DataCell(StorageKey.of(Items.IRON_NUGGET), 9,
                            false));
                    PatternStudioPayloads.loadIntoRom(level, net.cc(), PatternWorkbench.Kind.MACHINE, "");
                    // The first in the order the cable reaches them, the one chosen above holding room still.
                    final CraftingInterfacePart firstReached = net.cc().drivenInterfaces().getFirst()
                            .part(level, CraftingInterfacePart.class);
                    helper.assertTrue(firstReached != null && firstReached.patterns().stream().anyMatch(held ->
                                    held.recipe().displayName().contains("Iron Nugget")),
                            "with none chosen, a recipe goes into the first the cable reaches with room");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void studio_opensFilesAndBurnsDrafts(final GameTestHelper helper) {
        final HolderLookup.Provider reg = helper.getLevel().registryAccess();
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final TestWorldBuilder.CraftingNetwork net = world.buildCraftingNetwork();
        world.setBlock(ENCODER, ComputingModule.PATTERN_ENCODER.get());
        world.setBlock(DVD_DRIVE, ComputingModule.DVD_DRIVE.get());
        final PatternEncoderBlockEntity encoder = world.blockEntity(ENCODER, PatternEncoderBlockEntity.class);
        encoder.media().setStackInSlot(0, new ItemStack(ComputingModule.DVD_RW.get()));
        final MediaReaderBlockEntity drive = world.blockEntity(DVD_DRIVE, MediaReaderBlockEntity.class);
        final ItemStack disc = new ItemStack(ComputingModule.DVD_RW.get());
        CraftFiles.writeProcessing(disc, CraftFiles.furnaceIron(300), reg);
        drive.mediaSlot().setStackInSlot(0, disc);
        // A Crafting Interface beside the computer, east of it, to take the pipeline in the end.
        CraftingRig.lay(world, INTERFACE_CABLE);
        CraftingRig.addPart(world, new CraftingFloor.Site(INTERFACE_CABLE, Direction.EAST),
                new CraftingInterfacePart(HardwareEra.STANDARD));
        final PatternWorkbench studio = net.cc().studio();

        helper.startSequence()
                .thenExecuteAfter(SETTLE + 2, () -> {
                    // Open the machine file from the drive: it lands in the machine draft with its provenance.
                    final String key = "media:" + helper.absolutePos(DVD_DRIVE).asLong();
                    final String content = dev.jstech.computers.os.fs.DiskFilesystem
                            .read(disc, "iron_ingot.craft").orElseThrow();
                    helper.assertTrue("proc".equals(CraftFile.typeOf(content)), "the file is a machine recipe");
                    studio.loadMachine(CraftFile.parseProcessing(content, reg).orElseThrow(), key, "iron_ingot.craft");
                    helper.assertTrue(studio.machineComplete() && studio.procTimeout() == 300
                            && "iron_ingot.craft".equals(studio.openedFile(PatternWorkbench.Kind.MACHINE)),
                            "the opened machine recipe fills the draft");
                    // Add it as a pipeline stage, then a bench stage from the bench draft, and burn the pipeline.
                    helper.assertTrue(studio.addProcessingStage(), "the machine draft becomes a stage");
                    helper.assertFalse(studio.machineComplete(), "adding a stage clears the machine cells");
                    studio.setGhost(0, new ItemStack(Items.IRON_INGOT));
                    studio.refreshPreview(helper.getLevel());
                    helper.assertTrue(studio.preview().is(Items.IRON_NUGGET), "an ingot previews nuggets");
                    helper.assertTrue(studio.addBenchStage(), "the bench draft becomes a stage");
                    helper.assertTrue(studio.stages().size() == 2 && studio.stages().get(0).isProcessing(),
                            "two stages in order");
                    studio.setPipelineName("Nuggets from ore", "");
                    final var content2 = studio.serialize(PatternWorkbench.Kind.PIPELINE, reg);
                    helper.assertTrue(content2.isPresent() && encoder.queueBurn("nuggets_from_ore", content2.get()),
                            "the pipeline goes to the encoder");
                })
                .thenExecuteAfter(150, () -> {
                    helper.assertTrue(encoder.completed() == 1, "the pipeline burned; completed=" + encoder.completed());
                    final String back = dev.jstech.computers.os.fs.DiskFilesystem
                            .read(encoder.mediaStack(), "nuggets_from_ore.craft").orElse("");
                    final var parsed = CraftFile.parseMultiStage(back, reg);
                    helper.assertTrue(parsed.isPresent() && parsed.get().stages().size() == 2
                            && "Nuggets from ore".equals(parsed.get().name()), "the burned pipeline reads back with its name");
                    // The same draft goes straight into an interface the computer drives.
                    helper.assertTrue(net.cc().loadMachineRecipe(
                            NetworkRecipe.ofMultiStage(studio.multiStagePattern())) != null,
                            "the pipeline goes into the interface");
                    final CraftingPattern bench = CraftFiles.oakPlanks();
                    helper.assertTrue(net.cc().loadPattern(bench), "a bench pattern loads beside it");
                })
                .thenSucceed();
    }
}
