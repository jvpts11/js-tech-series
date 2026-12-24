/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.Notebooks;
import dev.jstech.computers.block.NotebookBlock;
import dev.jstech.computers.blockentity.NotebookBlockEntity;
import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.GpuSpec;
import dev.jstech.computers.menu.NotebookMenu;
import dev.jstech.computers.notebook.NotebookCatalogue;
import dev.jstech.computers.notebook.NotebookModel;
import dev.jstech.computers.registry.ComputingContent;
import dev.jstech.computers.registry.ComputingContent.Shelf;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.tests.JsTests;
import dev.jstech.testkit.gametest.GameTestPlayers;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestSequence;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The Chromobooks as a player takes them from their era's creative tab: each set on a desk is a whole computer with the
 * processor, the graphics and the memory its page gives, and its flash as a disk; the window of its underside opens and
 * stays open; and its era's Electronics Workbench makes it.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class ChromobookGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 4;
    private static final BlockPos DESK = new BlockPos(2, 2, 2);
    /* An item of memory is four megabytes. */
    private static final long MB_PER_ITEM = 4L;
    /* What the notebooks' page (computers/docs/design/new-parts.md) gives of each. */
    private static final List<Page> PAGES = List.of(
            new Page("doodle_chromobook_pixel", HardwareEra.STANDARD, "Integra Centro c5 3427U", 415L,
                    "Integra HD Graphics 4000", 198L, 4_096),
            new Page("pakard_chromobook_11", HardwareEra.STANDARD, "Integra Celer 847", 211L,
                    "Integra HD Graphics (Sandy Bridge)", 31L, 2_048),
            new Page("tokiba_chromobook_2", HardwareEra.STANDARD, "Integra Celer 2955U", 302L,
                    "Integra HD Graphics (Haswell)", 126L, 4_096),
            new Page("doodle_pixelbook", HardwareEra.ADVANCED, "Integra Centro c5 7Y57", 334L,
                    "Integra HD Graphics 615", 274L, 8_192),
            new Page("dwell_chromobook_3100", HardwareEra.ADVANCED, "Integra Celer N3060", 141L,
                    "Integra HD Graphics 400", 82L, 4_096),
            new Page("legendo_flex_5_chromobook", HardwareEra.ADVANCED, "Integra Celer 5205U", 441L,
                    "Integra UHD Graphics (12 EU)", 135L, 4_096),
            new Page("doodle_pixelbook_exa", HardwareEra.EXA, "Integra Centro Ultra 500U (Razar Lake)", 3_523L,
                    "Integra Arco C390 (12 Xe)", 5_391L, 16_384),
            new Page("pakard_chromobook_exa_14", HardwareEra.EXA, "Integra Centro 700U (Juniper Lake)", 3_339L,
                    "Integra Arco E340 (8 Xe)", 4_444L, 16_384));

    private ChromobookGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void chromobook_fromTheCreativeTab_isTheComputerItsPageGives(final GameTestHelper helper) {
        final GameTestSequence sequence = helper.startSequence();
        for (final Page page : PAGES) {
            sequence.thenExecute(() -> place(helper, model(page.id())))
                    .thenExecuteAfter(SETTLE, () -> checkBuild(helper, page));
        }
        sequence.thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void chromobook_closed_opensItsUndersideWindowAndKeepsIt(final GameTestHelper helper) {
        final ServerPlayer player = GameTestPlayers.connected(helper, "cb-underside");
        try {
            final BlockPos at = helper.absolutePos(DESK);
            player.setPos(Vec3.atCenterOf(at.east()));
            player.setShiftKeyDown(true);
            for (final Page page : PAGES) {
                final NotebookBlockEntity notebook = place(helper, model(page.id()));
                notebook.setLidOpen(false);
                helper.getBlockState(DESK).useWithoutItem(helper.getLevel(), player,
                        new BlockHitResult(Vec3.atCenterOf(at), Direction.EAST, at, false));
                helper.assertTrue(player.containerMenu instanceof NotebookMenu,
                        page.id() + ", closed, opens its underside");
                helper.assertTrue(player.containerMenu.stillValid(player), page.id() + "'s window stays open");
                player.closeContainer();
            }
        } finally {
            GameTestPlayers.leave(player);
        }
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void chromobook_isMadeOnItsErasWorkbench(final GameTestHelper helper) {
        for (final Page page : PAGES) {
            final ResourceLocation id = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
                    page.era().path() + "_electronics/" + page.id());
            final RecipeHolder<?> holder = helper.getLevel().getRecipeManager().byKey(id).orElse(null);
            helper.assertTrue(holder != null, "a recipe makes " + page.id());
            final Recipe<?> recipe = holder.value();
            helper.assertTrue(recipe.getResultItem(helper.getLevel().registryAccess())
                    .is(Notebooks.block(model(page.id())).asItem()), id + " makes that Chromobook");
        }
        helper.succeed();
    }

    /* The Chromobook at the desk against its page: its processor, its graphics, its memory and its soldered disk. */
    private static void checkBuild(final GameTestHelper helper, final Page page) {
        final NotebookModel model = model(page.id());
        helper.assertTrue(model.era().equals(page.era()), page.id() + " is of the " + page.era().path());
        helper.assertTrue(model.processor().name().equals(page.processor()),
                page.id() + "'s processor: " + model.processor().name());
        helper.assertTrue(model.graphics().name().equals(page.graphics()),
                page.id() + "'s graphics: " + model.graphics().name());
        final NotebookBlockEntity notebook = notebook(helper);
        final ComputerBuild build = notebook.currentBuild();
        helper.assertTrue(build.validate().valid(), page.id() + " is a whole machine: " + build.validate().problems());
        helper.assertValueEqual(build.totalCapacity(), page.capacity(), page.id() + "'s capacity");
        final List<GpuSpec> graphics = build.gpus();
        helper.assertTrue(graphics.size() == 1, page.id() + " has its graphics and no other: " + graphics.size());
        helper.assertValueEqual(graphics.getFirst().power(), page.power(), page.id() + "'s graphics power");
        helper.assertValueEqual(build.ramBuffer() * MB_PER_ITEM, (long) page.memoryMb(), page.id() + "'s memory");
        helper.assertTrue(notebook.diskSlots() == 1 && build.allDisks().size() == 1,
                page.id() + "'s flash is a disk its system goes on: " + build.allDisks().size());
    }

    private static NotebookModel model(final String id) {
        return NotebookCatalogue.byId(id).orElseThrow(() -> new IllegalStateException("no notebook " + id));
    }

    /* {@code model}'s item, taken from the notebooks' shelf of its era's creative tab. */
    private static ItemStack fromTheTab(final NotebookModel model) {
        return ComputingContent.shelf(Shelf.NOTEBOOKS, model.era()).items().stream()
                .filter(item -> item == Notebooks.block(model).asItem()).findFirst().map(ItemStack::new)
                .orElseThrow(() -> new IllegalStateException(model.id() + " is on no shelf of its era's tab"));
    }

    /* {@code model}'s notebook set on the desk from its creative tab, in place of the one there. */
    private static NotebookBlockEntity place(final GameTestHelper helper, final NotebookModel model) {
        final ItemStack stack = fromTheTab(model);
        final NotebookBlock block = Notebooks.block(model);
        helper.setBlock(DESK, Blocks.AIR);
        helper.setBlock(DESK, block.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,
                Direction.EAST));
        block.setPlacedBy(helper.getLevel(), helper.absolutePos(DESK), helper.getBlockState(DESK), null, stack);
        // The one it took the place of was given back as an item, which nobody here picks up.
        helper.killAllEntities();
        return notebook(helper);
    }

    private static NotebookBlockEntity notebook(final GameTestHelper helper) {
        if (!(helper.getBlockEntity(DESK) instanceof NotebookBlockEntity notebook)) {
            throw new IllegalStateException("no notebook at " + DESK);
        }
        return notebook;
    }

    /** What its page gives of a Chromobook: its era, its processor and capacity, its graphics and power, its memory. */
    private record Page(String id, Era era, String processor, long capacity, String graphics, long power,
                        int memoryMb) {
    }
}
