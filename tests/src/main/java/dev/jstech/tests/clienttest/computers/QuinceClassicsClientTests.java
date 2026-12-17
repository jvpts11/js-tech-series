/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.QuinceItems;
import dev.jstech.computers.blockentity.ComputerHardwareLayout;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.DesktopWindow;
import dev.jstech.computers.client.os.HyperDeckApp;
import dev.jstech.computers.client.os.IDesktopApp;
import dev.jstech.computers.client.os.QuartzPressApp;
import dev.jstech.computers.client.os.QuinceSystemProfilerApp;
import dev.jstech.computers.hardware.GpuSpec;
import dev.jstech.computers.hardware.MotherboardSpec;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.EraParts;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Quince OS 9 on a Russet Power G4, at its monitor: HyperDeck's Item Catalog, a QuartzPress page, and the System
 * Profiler naming the G4's AltiVec.
 */
public final class QuinceClassicsClientTests {

    private static final int SETTLE = 4;
    private static final int BOOT_WAIT = 1_600;
    private static final int WINDOW_WAIT = 200;
    /* Long enough for a window to ask the machine what it shows and draw it. */
    private static final int SHOWN = 40;
    private static final BlockPos COMPUTER = new BlockPos(3, 2, 2);
    private static final BlockPos MONITOR = COMPUTER.east();
    private static final BlockPos PLAYER_AT_MONITOR = MONITOR.east(2);

    private QuinceClassicsClientTests() {
    }

    @ClientTest(timeoutTicks = 3000)
    public static void hyperDeck_showsTheItemCatalog(final ClientTestContext ctx) {
        opened(atDesktop(ctx, "jsc:hyperdeck"), ctx, "jsc:hyperdeck", app -> app instanceof HyperDeckApp)
                .thenScreenshot(SHOWN, "hyperdeck");
    }

    @ClientTest(timeoutTicks = 3000)
    public static void quartzPress_laysOutAPage(final ClientTestContext ctx) {
        opened(atDesktop(ctx, "jsc:quartzpress"), ctx, "jsc:quartzpress", app -> app instanceof QuartzPressApp)
                .thenScreenshot(SHOWN, "quartzpress");
    }

    @ClientTest(timeoutTicks = 3000)
    public static void systemProfiler_namesTheG4sAltiVec(final ClientTestContext ctx) {
        opened(atDesktop(ctx, ""), ctx, "jsc:system_profiler", app -> app instanceof QuinceSystemProfilerApp)
                .thenScreenshot(SHOWN, "system-profiler-altivec");
    }

    /* Opens {@code program} on the desktop and waits for its window, holding the app {@code is} expects. */
    private static ClientTestContext opened(final ClientTestContext steps, final ClientTestContext ctx,
                                            final String program, final Predicate<IDesktopApp> is) {
        return steps.then(SETTLE, () -> DesktopScreen.requestOpen(program))
                .thenWaitUntil(() -> window(ctx, program) != null, WINDOW_WAIT, program + " to open")
                .thenAssert(0, () -> is.test(window(ctx, program).app()), program + " opens its own window")
                .then(SETTLE, () -> ctx.mc().getToasts().clear());
    }

    /*
     * The G4 built with a graphics card for its monitor, Quince OS 9 on it and {@code installed} too when one is
     * named, running, and the player at the monitor with the desktop open.
     */
    private static ClientTestContext atDesktop(final ClientTestContext ctx, final String installed) {
        return ctx.thenBuild(0, world -> {
                    world.setBlock(COMPUTER, ComputingModule.RUSSET_POWER_G4.get().defaultBlockState()
                            .setValue(HorizontalDirectionalBlock.FACING, Direction.EAST));
                    final PersonalComputerBlockEntity machine = world.blockEntity(COMPUTER,
                            PersonalComputerBlockEntity.class);
                    build(machine, QuinceItems.BOARD_POWER_G4.get());
                    if (!machine.installOs(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "quince_os_9"))) {
                        throw new IllegalStateException("Quince OS 9 does not install on the Russet Power G4");
                    }
                    if (!installed.isEmpty()) {
                        machine.console().install(installed);
                    }
                    machine.togglePower();
                    world.placeMonitor(MONITOR, Direction.EAST, ComputingModule.QUINCE_LEGACY_MONITOR.get());
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .then(SETTLE * 10, () -> ctx.mc().getToasts().clear());
    }

    /* The board, its processor, memory, power supply and disk, and a graphics card the monitor links to. */
    private static void build(final PersonalComputerBlockEntity machine, final Item board) {
        final MotherboardSpec spec = EraParts.board(board);
        final ItemStackHandler hardware = machine.getHardware();
        final ComputerHardwareLayout map = machine.hardwareLayout();
        hardware.setStackInSlot(map.motherboardSlot(), new ItemStack(board));
        hardware.setStackInSlot(map.cpuSlot(0), new ItemStack(EraParts.cpuFor(board)));
        hardware.setStackInSlot(map.ramSlot(0), new ItemStack(EraParts.ramFor(board)));
        hardware.setStackInSlot(map.psuSlot(), new ItemStack(EraParts.psuFor(spec.era())));
        hardware.setStackInSlot(map.diskStart(), new ItemStack(EraParts.diskFor(spec.era())));
        final ItemStack card = new ItemStack(EraParts.cardFor(board, GpuSpec.class));
        for (int slot = map.pcieStart(); slot < map.pcieStart() + map.pcieCount(); slot++) {
            if (hardware.getStackInSlot(slot).isEmpty() && machine.isValidForSlot(slot, card)) {
                hardware.setStackInSlot(slot, card);
                return;
            }
        }
        throw new IllegalStateException("no card slot for the graphics card in the Russet Power G4");
    }

    @Nullable
    private static DesktopWindow window(final ClientTestContext ctx, final String program) {
        final DesktopScreen desktop = ctx.openScreen(DesktopScreen.class);
        return desktop == null ? null : desktop.windowFor(program);
    }
}
