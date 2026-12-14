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
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.client.MainframeScreen;
import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.lwjgl.glfw.GLFW;

/**
 * Linked graphics cards as a player sees them: a Mainframe whose two Radiance HD 7970 are linked by their CrossWire
 * Bridge over its risers' tops runs them as one queue, its bridge in its seat on the board's face.
 */
public final class LinkedGraphicsClientTests {

    private static final int SETTLE = 6;
    private static final int SCREEN_WAIT = 60;
    private static final int RUNS_WITHIN = 100;
    private static final BlockPos MAINFRAME = new BlockPos(2, 2, 12);
    private static final int CPUS = 2;
    private static final int MODULES = 4;

    private LinkedGraphicsClientTests() {
    }

    @ClientTest(timeoutTicks = 900)
    public static void mainframe_linksTwoCardsByTheirBridgeOverItsRisers(final ClientTestContext ctx) {
        ctx.thenGive(0).thenBuild(0, world -> {
            world.setBlock(MAINFRAME, ComputingModule.MAINFRAME.get().defaultBlockState()
                    .setValue(HorizontalDirectionalBlock.FACING, Direction.SOUTH));
            final MainframeBlockEntity mainframe = world.blockEntity(MAINFRAME, MainframeBlockEntity.class);
            final ItemStackHandler slots = mainframe.getHardware();
            slots.setStackInSlot(MainframeBlockEntity.MOTHERBOARD_SLOT,
                    new ItemStack(ComputingModule.MOTHERBOARD_MTX_S_2011.get()));
            for (int i = 0; i < CPUS; i++) {
                slots.setStackInSlot(MainframeBlockEntity.CPU_SLOTS_START + i,
                        new ItemStack(ComputingModule.CPU_SERVO_2620.get()));
            }
            for (int i = 0; i < MODULES; i++) {
                slots.setStackInSlot(MainframeBlockEntity.RAM_SLOTS_START + i,
                        new ItemStack(ComputingModule.RAM_DDR3_8192.get()));
            }
            slots.setStackInSlot(MainframeBlockEntity.GPU_SLOTS_START, new ItemStack(ComputingModule.GPU_HD_7970.get()));
            slots.setStackInSlot(MainframeBlockEntity.GPU_SLOTS_START + 1,
                    new ItemStack(ComputingModule.GPU_HD_7970.get()));
            slots.setStackInSlot(mainframe.bridgeSlot(), new ItemStack(HardwareItems.CROSSWIRE_BRIDGE.get()));
            slots.setStackInSlot(MainframeBlockEntity.PSU_SLOT, stack("psu_2000p"));
            slots.setStackInSlot(MainframeBlockEntity.DISK_SLOTS_START,
                    new ItemStack(ComputingModule.disk(StorageTier.HDD, DiskSize.GB_500)));
            mainframe.togglePower();
        }).thenWaitUntilServer(level -> level.getBlockEntity(ctx.abs(MAINFRAME)) instanceof MainframeBlockEntity mainframe
                        && linkedPair(mainframe.currentBuild()), RUNS_WITHIN,
                "the Mainframe to run its two cards as one linked pair",
                level -> level.getBlockEntity(ctx.abs(MAINFRAME)) instanceof MainframeBlockEntity mainframe
                        && mainframe.currentBuild() != null ? "graphics " + mainframe.currentBuild().graphics()
                        : "no build yet");
        ctx.thenTeleport(SETTLE, MAINFRAME.south(3), Direction.NORTH)
                .thenRightClick(SETTLE, MAINFRAME)
                .thenAwaitScreen(MainframeScreen.class, SCREEN_WAIT)
                .thenScreenshot(SETTLE, "mainframe-bridge")
                .thenAssert(0, () -> bridgeShown(ctx.screen(MainframeScreen.class)),
                        "the bridge sits in its seat over the risers on the board's face")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenAwaitNoScreen(SCREEN_WAIT);
    }

    /* Whether {@code build} runs its graphics as one pair of linked cards. */
    private static boolean linkedPair(final ComputerBuild build) {
        return build != null && build.graphics().size() == 1 && build.graphics().getFirst().cards() == 2;
    }

    /* Whether the screen's menu shows the CrossWire Bridge in an active slot. */
    private static boolean bridgeShown(final MainframeScreen screen) {
        for (final Slot slot : screen.getMenu().slots) {
            if (slot.isActive() && slot.getItem().is(HardwareItems.CROSSWIRE_BRIDGE.get())) {
                return true;
            }
        }
        return false;
    }

    private static ItemStack stack(final String path) {
        final Item item = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("jsc", path));
        return new ItemStack(item);
    }
}
