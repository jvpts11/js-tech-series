/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.ai.Architecture;
import dev.jstech.computers.ai.ModelFile;
import dev.jstech.computers.crafting.CraftingPattern;
import dev.jstech.computers.operation.payload.crafting.CraftManagerPayloads;
import dev.jstech.computers.operation.payload.crafting.CraftSources;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.fs.Archive;
import dev.jstech.computers.os.fs.CraftFile;
import dev.jstech.computers.os.fs.DiskFiles;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.os.fs.MachineSeal;
import dev.jstech.computers.os.fs.StoredFile;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.CraftFiles;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * A file is text a player may write as they like, so what a file written by hand says is worth nothing by itself: a
 * recipe is held to the game's own recipes, and a model, a dataset and an archive to the seal of the world that made
 * them.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class HandWrittenFileGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 6;
    private static final long ROOM = 1_000_000L;
    private static final String MODEL = "models/gems.mdl";

    private HandWrittenFileGameTests() {
    }

    /** A recipe file that says a block of dirt makes a diamond is loaded by no card, and makes none out of one. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void recipe_theGameDoesNotKnowMakesNothing(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        final CraftingPattern invented = pattern(new ItemStack(Items.DIRT), new ItemStack(Items.DIAMOND, 64));
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final ItemStack disc = new ItemStack(ComputingModule.DVD_RW.get());
                    final String file = write(helper, disc, "gems.craft", invented);
                    final CraftManagerPayloads.Loaded loaded = CraftManagerPayloads.loadFromMedia(net.cc(),
                            helper.getLevel(), new CraftSources.Volume("media:0", disc, FilesystemKind.HIERARCHICAL),
                            "", List.of(file), -1, false);
                    helper.assertTrue(loaded.loaded() == 0 && loaded.parsed() == 0, "the file is no recipe: " + loaded);
                    // On the card anyhow, as a card carried in from elsewhere may be.
                    helper.assertTrue(net.cc().loadPattern(invented) && net.cc().loadPattern(CraftFiles.oakPlanks()),
                            "both are on the card");
                })
                .thenExecuteAfter(SETTLE, () -> {
                    final List<CraftingPattern> known = net.mainframe().networkPatterns();
                    helper.assertTrue(known.size() == 1 && known.getFirst().result().is(Items.OAK_PLANKS),
                            "the network crafts the planks and nothing else: " + known);
                    helper.assertTrue(net.cc().romPatterns().size() == 2, "the card keeps what it was given");
                    helper.assertTrue(net.mainframe().submitNetworkCraft(StorageKey.of(Items.DIAMOND), 64, false,
                            "test") == null, "nothing on the network makes a diamond");
                })
                .thenSucceed();
    }

    /** A recipe written with a result finer than the recipe gives makes what the recipe gives. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void recipe_makesWhatTheGameMakesOfTheGrid(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        final ItemStack named = new ItemStack(Items.OAK_PLANKS, 4);
        named.set(DataComponents.CUSTOM_NAME, Component.literal("Planks of a king"));
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> helper.assertTrue(
                        net.cc().loadPattern(pattern(new ItemStack(Items.OAK_LOG), named)), "it is on the card"))
                .thenExecuteAfter(SETTLE, () -> {
                    final List<CraftingPattern> known = net.mainframe().networkPatterns();
                    helper.assertTrue(known.size() == 1 && ItemStack.matches(known.getFirst().result(),
                            new ItemStack(Items.OAK_PLANKS, 4)), "plain planks: " + known);
                })
                .thenSucceed();
    }

    /** A tag a cell was never written for settles into nothing the recipe does not take. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void recipe_takesNoTagItsCellWasNotWrittenFor(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> helper.assertTrue(net.cc().loadPattern(
                        CraftFiles.oakPlanks().withAnyTag(0, "minecraft:dirt")), "it is on the card"))
                .thenExecuteAfter(SETTLE, () -> helper.assertTrue(net.mainframe().networkPatterns().isEmpty(),
                        "planks of any dirt are no recipe"))
                .thenSucceed();
    }

    /** A model written by hand is no model; the world's own is, wherever it is copied, until it is changed. */
    @GameTest(template = ARENA)
    public static void model_isOnlyWhatTheWorldSealed(final GameTestHelper helper) {
        final ItemStack disc = new ItemStack(ComputingModule.DVD_RW.get());
        final String text = model();
        helper.assertTrue(put(disc, MODEL, FileType.MDL, text) == DiskFilesystem.WriteResult.READ_ONLY,
                "written by hand it is refused");
        helper.assertTrue(put(disc, "gems.txt", FileType.TXT, text) == DiskFilesystem.WriteResult.OK,
                "as any other text it may be kept");
        helper.assertFalse(DiskFilesystem.rename(disc, "gems.txt", "gems.mdl", FilesystemKind.HIERARCHICAL),
                "and does not become one by its name");
        final String sealed = MachineSeal.sealed(FileType.MDL, text);
        helper.assertTrue(put(disc, MODEL, FileType.MDL, sealed) == DiskFilesystem.WriteResult.OK,
                "a machine's is kept");
        final String read = DiskFilesystem.read(disc, MODEL).orElseThrow();
        helper.assertTrue(put(disc, "copy.mdl", FileType.MDL, read) == DiskFilesystem.WriteResult.OK, "and copied");
        helper.assertTrue(ModelFile.read(read) != null, "and is read as the model it is");
        helper.assertTrue(put(disc, "more.mdl", FileType.MDL, read.replace("parameters=1000", "parameters=9000"))
                == DiskFilesystem.WriteResult.READ_ONLY, "changed by one digit it is refused");
        helper.succeed();
    }

    /** What an old archive holds comes out of it, and one written by hand brings no model with it. */
    @GameTest(template = ARENA)
    public static void archive_bringsNoModelNobodyMade(final GameTestHelper helper) {
        final ItemStack disc = new ItemStack(ComputingModule.DVD_RW.get());
        final StoredFile model = new StoredFile("gems.mdl", FileType.MDL, model());
        final String sealed = Archive.pack(List.of(model));
        final String byHand = sealed.substring(0, sealed.lastIndexOf('\n', sealed.length() - 2) + 1);
        helper.assertTrue(put(disc, "hand.ark", FileType.ARK, byHand) == DiskFilesystem.WriteResult.READ_ONLY,
                "an archive written by hand is refused");
        for (final StoredFile inside : Archive.unpack(byHand)) {
            helper.assertFalse(MachineSeal.made(inside.type(), inside.content()), "and nothing in it is sealed");
        }
        // One from before the seals lies on the disk as it was written, and is good.
        DiskFiles.set(disc, DiskFiles.of(disc).with(new StoredFile("old.ark", FileType.ARK, byHand)));
        final String old = DiskFilesystem.read(disc, "old.ark").orElseThrow();
        helper.assertTrue(put(disc, "copy.ark", FileType.ARK, old) == DiskFilesystem.WriteResult.OK, "it is copied");
        final List<StoredFile> inside = Archive.unpack(old);
        helper.assertTrue(inside.size() == 1 && MachineSeal.made(FileType.MDL, inside.getFirst().content()),
                "and what it holds comes out as good as it went in: " + inside.size());
        helper.succeed();
    }

    private static String model() {
        return ModelFile.create(new UUID(7L, 7L), "gems", "gem", "blue", Architecture.TRANSFORMER, 1_000L, 1_000L)
                .writing(ModelFile.WRITTEN).write();
    }

    private static DiskFilesystem.WriteResult put(final ItemStack disc, final String path, final FileType type,
                                                  final String content) {
        return DiskFilesystem.write(disc, path, type, content, ROOM, FilesystemKind.HIERARCHICAL);
    }

    private static CraftingPattern pattern(final ItemStack from, final ItemStack makes) {
        final List<ItemStack> grid = CraftFiles.emptyGrid();
        grid.set(0, from);
        return new CraftingPattern(grid, makes);
    }

    private static String write(final GameTestHelper helper, final ItemStack disc, final String name,
                                final CraftingPattern pattern) {
        final String text = CraftFile.serialize(pattern, helper.getLevel().registryAccess()).orElseThrow();
        helper.assertTrue(put(disc, name, FileType.CRAFT, text) == DiskFilesystem.WriteResult.OK,
                "the file is written");
        return name;
    }
}
