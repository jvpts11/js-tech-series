/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.HardwareItems;
import dev.jstech.computers.MainframeModules;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.mainframe.MainframeModuleBlock;
import dev.jstech.computers.mainframe.MainframeModuleKind;
import dev.jstech.computers.mainframe.MainframeStyle;
import dev.jstech.computers.mainframe.PartsModuleBlockEntity;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.client.KeyMapping;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The bays of a Mainframe's modules as the player works them, by their own clicks: a sled comes out by its latch, takes
 * the disk and goes home; the card module's cover swings open, its numbered slots take a card; a drawer of memory slides
 * out with what is in it. And every style's three modules with a bay of each open.
 */
public final class ModuleBaysClientTests {

    private static final BlockPos MODULE = new BlockPos(6, 2, 6);
    /* Where the player stands to work the front: before it and a little to its left, as the module faces south. */
    private static final BlockPos BEFORE = MODULE.offset(-1, 0, 3);
    private static final int SETTLE = 6;
    /* Longer than a bay takes to come out. */
    private static final int RIDE = 14;
    private static final int HALF_WAY = 4;
    private static final int WAIT = 60;
    /* On the front of the upper block, in sixty-fourths from its top left: the third sled, the third slot. */
    private static final double MIDDLE = 32;
    private static final double SLED = 40;
    private static final double SLOT = 46;
    private static final double DRAWER = 50;

    private ModuleBaysClientTests() {
    }

    @ClientTest(timeoutTicks = 1200)
    public static void sled_comesOutTakesTheDiskAndGoesHome(final ClientTestContext ctx) {
        stands(ctx, MainframeModuleKind.STORAGE, module -> {
            for (final int bay : new int[] {0, 1, 3, 4, 5}) {
                module.setPart(bay, disk());
            }
        });
        ctx.thenScreenshot(SETTLE, "bay-storage-shut");
        click(ctx, SLED);
        ctx.thenScreenshot(HALF_WAY, "bay-storage-opening");
        seen(ctx, "the third sled out", module -> module.isOut(2));
        ctx.thenScreenshot(RIDE, "bay-storage-open").thenGive(0, disk());
        click(ctx, SLED);
        seen(ctx, "the disk in it", module -> !module.part(2).isEmpty());
        ctx.thenScreenshot(SETTLE, "bay-storage-with-disk").thenGive(0);
        click(ctx, SLED);
        seen(ctx, "the sled home", module -> !module.isOut(2));
        ctx.thenScreenshot(RIDE, "bay-storage-home");
    }

    @ClientTest(timeoutTicks = 1200)
    public static void cover_swingsAndASlotTakesACard(final ClientTestContext ctx) {
        stands(ctx, MainframeModuleKind.CARD_EXPANSION, module -> {
            module.setPart(0, new ItemStack(HardwareItems.GPU_TESSERA_K40.get()));
            module.setPart(4, new ItemStack(ComputingModule.OPTICAL_NETWORK_CARD.get()));
        });
        ctx.thenScreenshot(SETTLE, "bay-cards-shut");
        click(ctx, SLOT);
        ctx.thenScreenshot(HALF_WAY, "bay-cards-opening");
        seen(ctx, "the cover open", module -> !module.coverOn());
        ctx.thenScreenshot(RIDE, "bay-cards-open").thenGive(0, new ItemStack(HardwareItems.GPU_TESSERA_K40.get()));
        click(ctx, SLOT);
        seen(ctx, "the card in the third slot", module -> !module.part(2).isEmpty());
        ctx.thenGive(0).thenScreenshot(SETTLE, "bay-cards-with-card");
    }

    @ClientTest(timeoutTicks = 1200)
    public static void drawer_slidesOutWithItsMemory(final ClientTestContext ctx) {
        stands(ctx, MainframeModuleKind.MEMORY_EXPANSION, module -> {
            for (final int bank : new int[] {0, 1, 2, 4, 5, 8, 12, 13}) {
                module.setPart(bank, new ItemStack(ComputingModule.RAM_DDR3_8192.get()));
            }
        });
        ctx.thenScreenshot(SETTLE, "bay-memory-shut");
        click(ctx, DRAWER);
        seen(ctx, "the second drawer out", module -> module.isOut(1));
        ctx.thenScreenshot(RIDE, "bay-memory-open")
                .thenGive(0, new ItemStack(ComputingModule.RAM_DDR3_8192.get(), 2));
        click(ctx, DRAWER);
        seen(ctx, "a third module in it", module -> !module.part(6).isEmpty());
        ctx.thenGive(0).thenScreenshot(SETTLE, "bay-memory-with-three");
    }

    @ClientTest(timeoutTicks = 2400)
    public static void everyStyle_opensItsBays(final ClientTestContext ctx) {
        for (final MainframeStyle style : MainframeStyle.values()) {
            ctx.thenGive(0).thenBuild(0, world -> {
                final PartsModuleBlockEntity storage = raise(world, MODULE.west(2), MainframeModuleKind.STORAGE, style);
                storage.setPart(1, disk());
                storage.slide(world.level(), 1);
                storage.slide(world.level(), 4);
                raise(world, MODULE, MainframeModuleKind.MEMORY_EXPANSION, style).slide(world.level(), 2);
                raise(world, MODULE.east(2), MainframeModuleKind.CARD_EXPANSION, style).turnCover(world.level());
            })
                    .thenTeleport(SETTLE, MODULE.south(3), Direction.NORTH)
                    .thenScreenshot(RIDE, "bays-" + style.path().replace('_', '-'))
                    .thenBuild(0, world -> {
                        for (int x = -2; x <= 2; x += 2) {
                            world.level().removeBlock(world.absolute(MODULE.offset(x, 0, 0)), false);
                        }
                    });
        }
    }

    private static void stands(final ClientTestContext ctx, final MainframeModuleKind kind,
                               final Consumer<PartsModuleBlockEntity> filled) {
        ctx.thenGive(0)
                .thenBuild(0, world -> filled.accept(raise(world, MODULE, kind, MainframeStyle.STANDARD)))
                .thenTeleport(SETTLE, BEFORE, Direction.NORTH)
                .then(SETTLE, () -> ctx.lookAtFront(MODULE.above(), MIDDLE, SLED));
    }

    /* The player turns to that height of the upper block's front and uses what the crosshair is on. */
    private static void click(final ClientTestContext ctx, final double y) {
        ctx.then(SETTLE, () -> ctx.lookAtFront(MODULE.above(), MIDDLE, y))
                .then(2, () -> KeyMapping.click(ctx.mc().options.keyUse.getKey()));
    }

    private static void seen(final ClientTestContext ctx, final String what,
                             final Predicate<PartsModuleBlockEntity> is) {
        ctx.thenWaitUntil(() -> ctx.mc().level.getBlockEntity(ctx.abs(MODULE)) instanceof PartsModuleBlockEntity
                module && is.test(module), WAIT, what);
    }

    private static PartsModuleBlockEntity raise(final TestWorldBuilder world, final BlockPos at,
                                                final MainframeModuleKind kind, final MainframeStyle style) {
        final MainframeModuleBlock block = MainframeModules.block(kind, style);
        final BlockState state = block.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING,
                Direction.SOUTH);
        world.setBlock(at, state);
        block.setPlacedBy(world.level(), world.absolute(at), state, null, ItemStack.EMPTY);
        return world.blockEntity(at, PartsModuleBlockEntity.class);
    }

    private static ItemStack disk() {
        return new ItemStack(ComputingModule.disk(StorageTier.HDD, DiskSize.TB_4));
    }
}
