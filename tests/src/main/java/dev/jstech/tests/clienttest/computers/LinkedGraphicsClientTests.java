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
import dev.jstech.computers.blockentity.AbstractSmallComputerBlockEntity;
import dev.jstech.computers.blockentity.ComputerHardwareLayout;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.client.MainframeScreen;
import dev.jstech.computers.client.PersonalComputerScreen;
import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.item.GpuBridgeItem;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * Linked graphics cards as a player sees them: a Mainframe whose two Radiance HD 7970 are linked by their CrossWire
 * Bridge over its risers' tops runs them as one queue, its bridge in its seat on the board's face; a Standard tower's
 * two Vertex GTX 980 Ti by their SLX bridge across the first and the third slot; and a Vintage tower's two Tridex
 * Voodoo GFX by the Tridex SLI cable across the two slots they stand in.
 */
public final class LinkedGraphicsClientTests {

    private static final int SETTLE = 6;
    private static final int SCREEN_WAIT = 60;
    private static final int RUNS_WITHIN = 100;
    private static final BlockPos MAINFRAME = new BlockPos(2, 2, 12);
    private static final BlockPos STANDARD_TOWER = new BlockPos(2, 2, 20);
    private static final BlockPos VINTAGE_TOWER = new BlockPos(6, 2, 20);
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
            for (int i = 0; i < 2; i++) {
                slots.setStackInSlot(MainframeBlockEntity.GPU_SLOTS_START + i,
                        new ItemStack(ComputingModule.GPU_HD_7970.get()));
            }
            slots.setStackInSlot(mainframe.bridgeSlot(), new ItemStack(HardwareItems.CROSSWIRE_BRIDGE.get()));
            slots.setStackInSlot(MainframeBlockEntity.PSU_SLOT, stack("psu_2000p"));
            slots.setStackInSlot(MainframeBlockEntity.DISK_SLOTS_START,
                    new ItemStack(ComputingModule.disk(StorageTier.HDD, DiskSize.GB_500)));
            mainframe.togglePower();
        }).thenWaitUntilServer(level -> linkedPair(mainframeIn(level, ctx.abs(MAINFRAME))), RUNS_WITHIN,
                "the Mainframe to run its two cards as one linked pair",
                level -> mainframeIn(level, ctx.abs(MAINFRAME)) instanceof ComputerBuild build
                        ? "graphics " + build.graphics() : "no build yet");
        ctx.thenTeleport(SETTLE, MAINFRAME.south(3), Direction.NORTH)
                .thenRightClick(SETTLE, MAINFRAME)
                .thenAwaitScreen(MainframeScreen.class, SCREEN_WAIT)
                .thenScreenshot(SETTLE, "mainframe-bridge")
                .thenAssert(0, () -> bridgeShown(ctx.screen(MainframeScreen.class)),
                        "the bridge sits in its seat over the risers on the board's face")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenAwaitNoScreen(SCREEN_WAIT);
    }

    @ClientTest(timeoutTicks = 1200)
    public static void towers_drawTheirBridgeAcrossTheCardsItLinks(final ClientTestContext ctx) {
        ctx.thenGive(0).thenBuild(0, world -> {
            world.setBlock(STANDARD_TOWER, ComputingModule.PERSONAL_COMPUTER.get().defaultBlockState()
                    .setValue(HorizontalDirectionalBlock.FACING, Direction.SOUTH));
            install(world.blockEntity(STANDARD_TOWER, AbstractSmallComputerBlockEntity.class),
                    "motherboard_atx_standard_lga1150", "cpu_integra_centro_c7_4790k", "ram_ddr3_8192",
                    new String[] {"gpu_vertex_gtx_980_ti", "", "gpu_vertex_gtx_980_ti"}, "slx_bridge_2way",
                    "psu_850g", "disk_ssd_500g");
            world.setBlock(VINTAGE_TOWER, ComputingModule.VINTAGE_PERSONAL_COMPUTER.get().defaultBlockState()
                    .setValue(HorizontalDirectionalBlock.FACING, Direction.SOUTH));
            install(world.blockEntity(VINTAGE_TOWER, AbstractSmallComputerBlockEntity.class),
                    "motherboard_at_vintage", "cpu_integra_pentix_133", "ram_edo_32",
                    new String[] {"gpu_prism_4", "gpu_voodoo_gfx", "gpu_voodoo_gfx"}, "sli_cable", "psu_200",
                    "disk_vaultis_trench_20m");
        }).thenWaitUntilServer(level -> linked(level, ctx.abs(STANDARD_TOWER)) && linked(level, ctx.abs(VINTAGE_TOWER)),
                RUNS_WITHIN, "both towers to run their two cards as one linked pair",
                level -> "standard " + linked(level, ctx.abs(STANDARD_TOWER)) + ", vintage "
                        + linked(level, ctx.abs(VINTAGE_TOWER)));
        for (final BlockPos tower : new BlockPos[] {STANDARD_TOWER, VINTAGE_TOWER}) {
            final String name = tower == STANDARD_TOWER ? "standard-slx" : "vintage-sli";
            ctx.thenTeleport(SETTLE, tower.south(3), Direction.NORTH)
                    .thenRightClick(SETTLE, tower)
                    .thenAwaitScreen(PersonalComputerScreen.class, SCREEN_WAIT)
                    .thenScreenshot(SETTLE, name)
                    .thenAssert(0, () -> bridgeIn(ctx.screen(PersonalComputerScreen.class)),
                            "the " + name + " tower's bridge sits in its seat")
                    .then(0, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                    .thenAwaitNoScreen(SCREEN_WAIT);
        }
    }

    /* Seats a tower's parts, its cards in the card seats in order, an empty name leaving a seat empty. */
    private static void install(final AbstractSmallComputerBlockEntity computer, final String board, final String cpu,
                                final String ram, final String[] cards, final String bridge, final String psu,
                                final String disk) {
        final ComputerHardwareLayout layout = computer.hardwareLayout();
        final ItemStackHandler slots = computer.getHardware();
        slots.setStackInSlot(layout.motherboardSlot(), stack(board));
        slots.setStackInSlot(layout.cpuStart(), stack(cpu));
        slots.setStackInSlot(layout.ramStart(), stack(ram));
        slots.setStackInSlot(layout.ramStart() + 1, stack(ram));
        for (int i = 0; i < cards.length; i++) {
            if (!cards[i].isEmpty()) {
                slots.setStackInSlot(layout.pcieStart() + i, stack(cards[i]));
            }
        }
        slots.setStackInSlot(layout.bridgeSlot(), stack(bridge));
        slots.setStackInSlot(layout.psuSlot(), stack(psu));
        slots.setStackInSlot(layout.diskStart(), stack(disk));
    }

    /* Whether the tower at {@code at}, in the world's own coordinates, runs two of its cards linked into one. */
    private static boolean linked(final ServerLevel level, final BlockPos at) {
        return level.getBlockEntity(at) instanceof AbstractSmallComputerBlockEntity computer
                && computer.currentBuild() != null && computer.currentBuild().linkedGraphics() != null;
    }

    /* Whether the tower's screen shows a bridge in an active slot. */
    private static boolean bridgeIn(final PersonalComputerScreen screen) {
        for (final Slot slot : screen.getMenu().slots) {
            if (slot.isActive() && slot.getItem().getItem() instanceof GpuBridgeItem) {
                return true;
            }
        }
        return false;
    }

    /* The build of the Mainframe at {@code at}, in the world's own coordinates, or null while it has none. */
    @Nullable
    private static ComputerBuild mainframeIn(final ServerLevel level, final BlockPos at) {
        return level.getBlockEntity(at) instanceof MainframeBlockEntity mainframe ? mainframe.currentBuild() : null;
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
