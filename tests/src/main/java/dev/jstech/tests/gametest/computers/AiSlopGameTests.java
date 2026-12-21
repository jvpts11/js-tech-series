/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.ai.AiList;
import dev.jstech.computers.ai.ContextWindow;
import dev.jstech.computers.ai.ModelFile;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.config.ComputersServerConfig;
import dev.jstech.computers.neural.AiSettings;
import dev.jstech.computers.neural.AiSlop;
import dev.jstech.computers.neural.InferOperation;
import dev.jstech.computers.neural.NeuralWork;
import dev.jstech.computers.neural.PretrainedModelFunction;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.os.fs.DiskFiles;
import dev.jstech.computers.os.fs.StoredFile;
import dev.jstech.computers.os.media.ModelTooltip;
import dev.jstech.computers.program.IqlEngine;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.NetworkFixtures;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.registries.datamaps.builtin.Compostable;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;

/**
 * AI Slop and what goes with it (computers/docs/design/ai.md): the slop composts as a plant does and a DELETE clears it
 * with nowhere to send it; the server's [ai] settings decide what an INFER may make and whether its misses come out as
 * slop; and a pretrained model found as loot rides its USB drive as a model file, its tooltip saying what it knows.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class AiSlopGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 10;
    private static final int ROWS = 64;
    private static final int SLOP = 5;
    private static final int DELETED = 3;
    private static final int ASKED = 4;
    /* The tooltip a carried model gets: its name, its shape, what it knows, its synthetic share, and how to load it. */
    private static final int TOOLTIP_LINES = 5;
    /* How many found models are drawn to see none knows what it cannot make. */
    private static final int DRAWS = 64;

    private AiSlopGameTests() {
    }

    /** AI Slop composts as a plant does: the composter's data map takes it, at its chance. */
    @GameTest(template = ARENA)
    public static void slop_compostsAsAPlant(final GameTestHelper helper) {
        final Compostable compost = AiSlop.ITEM.get().builtInRegistryHolder().getData(NeoForgeDataMaps.COMPOSTABLES);
        helper.assertTrue(compost != null && compost.chance() == AiSlop.COMPOST_CHANCE,
                "AI Slop composts at its chance; got " + compost);
        helper.succeed();
    }

    /**
     * A DELETE of AI Slop needs nowhere to send it: the slop is cleared out of storage. Any other item's DELETE still
     * asks where its items go.
     */
    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void delete_clearsAiSlopWithNoDestination(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = NetworkFixtures.storageNetwork(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> NetworkFixtures.seededRack(helper).getServerStorage(0)
                        .insert(AiSlop.ITEM.get(), SLOP))
                // The network reads its storage once a tick: the DELETE is asked once its index knows the slop.
                .thenWaitUntil(() -> helper.assertTrue(!mainframe.networkIndex()
                        .locations(StorageKey.of(AiSlop.ITEM.get())).isEmpty(), "the network knows the slop"))
                .thenExecute(() -> {
                    final IqlEngine.Outcome cleared = query(mainframe, "DELETE " + DELETED + " ai_slop");
                    helper.assertTrue(cleared.ok(), "a DELETE of AI Slop runs with no destination; said "
                            + cleared.message());
                    final IqlEngine.Outcome other = query(mainframe, "DELETE " + DELETED + " cobblestone");
                    helper.assertFalse(other.ok(), "another item's DELETE still asks where they go; said "
                            + other.message());
                })
                .thenWaitUntil(() -> helper.assertTrue(slop(helper, mainframe) == SLOP - DELETED,
                        "the slop deleted is gone: " + slop(helper, mainframe) + " left; the Operations "
                                + mainframe.recentOperations().stream().map(record -> record.query() + " "
                                + record.status() + " " + record.cause()).toList()))
                .thenSucceed();
    }

    /**
     * The [ai] settings: an item off the list is never made, an INFER of it refused at once, and the slop setting
     * turns the misses' AI Slop off. Both are put back as they were.
     */
    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void aiSettings_decideWhatAnInferMakesAndWhetherItsMissesAreSlop(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = NetworkFixtures.storageNetwork(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    try {
                        ComputersServerConfig.FILE.set(AiSettings.LIST, List.of("minecraft:diamond=3000000"));
                        final NeuralWork.Outcome off = NeuralWork.infer(mainframe, StorageKey.of(Items.COBBLESTONE),
                                ASKED, null, "", "IQL");
                        helper.assertFalse(off.ok(), "cobblestone off the list is refused; said "
                                + off.said().english());
                        ComputersServerConfig.FILE.set(AiSettings.SLOP, false);
                        helper.assertFalse(AiSettings.slop(), "the slop setting turns AI Slop off");
                    } finally {
                        ComputersServerConfig.FILE.set(AiSettings.LIST, AiList.DEFAULTS);
                        ComputersServerConfig.FILE.set(AiSettings.SLOP, true);
                    }
                    final NeuralWork.Outcome on = NeuralWork.infer(mainframe, StorageKey.of(Items.COBBLESTONE), ASKED,
                            null, "", "IQL");
                    helper.assertTrue(on.ok() && on.operation() instanceof InferOperation,
                            "back on the list, the INFER is queued; said " + on.said().english());
                    on.operation().cancel();
                    helper.assertTrue(AiSettings.slop(), "and the misses are AI Slop again");
                })
                .thenSucceed();
    }

    /**
     * The pretrained model loot: a USB drive drawn with it carries a model, written and knowing an item on the AI's
     * list, as a model file on the drive; its tooltip says the model's name, its shape and what it knows.
     */
    @GameTest(template = ARENA)
    public static void pretrainedModel_putsAModelFileOnItsDriveAndItsTooltipSaysWhatItKnows(
            final GameTestHelper helper) {
        final LootTable table = LootTable.lootTable().withPool(LootPool.lootPool()
                .add(LootItem.lootTableItem(ComputingModule.USB_FLASH_DRIVE_64G.get())
                        .apply(PretrainedModelFunction.builder()))).build();
        final List<ItemStack> drawn = table.getRandomItems(new LootParams.Builder(helper.getLevel())
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(helper.absolutePos(BlockPos.ZERO)))
                .create(LootContextParamSets.CHEST));
        helper.assertTrue(drawn.size() == 1, "one drive is drawn; got " + drawn);
        final ItemStack drive = drawn.getFirst();
        final ModelFile model = ModelFile.read(drive.get(ComputingComponents.CARRIED_MODEL.get()));
        helper.assertTrue(model != null && model.made() && !model.known().isEmpty(),
                "the drive carries a written model that knows something; got " + model);
        helper.assertTrue(AiSettings.list().has(model.known().getFirst().item()),
                "what it knows is on the AI's list: " + model.known().getFirst().item());
        final boolean filed = DiskFiles.of(drive).files().values().stream().map(StoredFile::path)
                .anyMatch(path -> path.startsWith(PretrainedModelFunction.FOLDER + "/")
                        && path.endsWith("." + ModelFile.EXTENSION));
        helper.assertTrue(filed, "the model is a file in the drive's models folder; got "
                + DiskFiles.of(drive).files().keySet());
        final List<Component> lines = new ArrayList<>();
        ModelTooltip.append(drive, lines);
        helper.assertTrue(lines.size() == TOOLTIP_LINES && lines.getFirst().getString().contains(model.name()),
                "the tooltip names the model and says what it knows; got "
                        + lines.stream().map(Component::getString).toList());
        helper.succeed();
    }

    /**
     * A model found in a ruin can make what it knows: draw after draw, its architecture's window takes the tokens of
     * every item it learned, so no found model knows an item it could never generate.
     */
    @GameTest(template = ARENA)
    public static void pretrainedModel_knowsOnlyWhatItsWindowCanMake(final GameTestHelper helper) {
        final LootTable table = LootTable.lootTable().withPool(LootPool.lootPool()
                .add(LootItem.lootTableItem(ComputingModule.USB_FLASH_DRIVE_64G.get())
                        .apply(PretrainedModelFunction.builder()))).build();
        final LootParams params = new LootParams.Builder(helper.getLevel())
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(helper.absolutePos(BlockPos.ZERO)))
                .create(LootContextParamSets.CHEST);
        for (int draw = 0; draw < DRAWS; draw++) {
            final ModelFile model = ModelFile.read(table.getRandomItems(params).getFirst()
                    .get(ComputingComponents.CARRIED_MODEL.get()));
            helper.assertTrue(model != null, "every draw carries a model");
            for (final ModelFile.Known known : model.known()) {
                helper.assertTrue(ContextWindow.fits(AiSettings.list().tokens(known.item()), model.window()),
                        model.architecture().serializedName() + " found knowing " + known.item()
                                + ", which its window of " + model.window() + " tokens cannot make");
            }
        }
        helper.succeed();
    }

    private static long slop(final GameTestHelper helper, final MainframeBlockEntity mainframe) {
        return NetworkStorage.of(helper.getLevel(), mainframe.networkUuid()).count(AiSlop.ITEM.get());
    }

    private static IqlEngine.Outcome query(final MainframeBlockEntity mainframe, final String statement) {
        if (!(mainframe.getLevel() instanceof ServerLevel level)) {
            throw new IllegalStateException("the Mainframe is not in a server's world");
        }
        return mainframe.networkOperations().query(IqlEngine.viewOf(new ServerCliComputer(mainframe, level)),
                statement, ROWS);
    }
}
