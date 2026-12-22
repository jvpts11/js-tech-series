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
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.client.CommandPromptScreen;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.TestMirrors;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/**
 * A system that builds what it installs, watched from its monitor: the package manager takes the glass, what
 * it prints arrives while it works, and the prompt comes back when the program is on the machine.
 */
public final class SourceBuildClientTests {

    private static final int SETTLE = 4;
    private static final int SCREEN_WAIT = 80;
    private static final int BOOT_WAIT = 600;
    private static final int BUILD_WAIT = 1_200;

    private static final BlockPos MACHINE = new BlockPos(5, 2, 2);
    private static final BlockPos MONITOR = new BlockPos(6, 2, 2);
    private static final BlockPos PLAYER_AT_MONITOR = new BlockPos(8, 2, 2);
    private static final ResourceLocation GENTOO = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "gentoo");
    private static final ResourceLocation KDE_PLASMA =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "kde_plasma");

    private SourceBuildClientTests() {
    }

    /**
     * A desktop asked for by its real name lists everything it is made of before it asks, and told no it
     * leaves without building any of it.
     */
    @ClientTest(timeoutTicks = 2400)
    public static void emerge_listsWhatADesktopIsMadeOfAndLeavesWhenToldNo(final ClientTestContext ctx) {
        atTheGentooPrompt(ctx)
                .then(SETTLE, () -> ctx.type("emerge --ask kde-plasma/plasma-meta"))
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .thenWaitUntil(() -> said(ctx, "Total: 6 packages"), SCREEN_WAIT * 3,
                        "the manager to list the six packages a desktop comes to")
                .thenScreenshot(2, "emerge-desktop-asks")
                .thenAssert(0, () -> lineOf(ctx, "dev-qt/qtbase-6.7.3") >= 0
                                && lineOf(ctx, "dev-qt/qtbase-6.7.3") < lineOf(ctx, "kde-plasma/plasma-meta-6.1.5"),
                        "the toolkit is first and the desktop itself is last")
                .then(1, () -> ctx.type("n"))
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .thenWaitUntil(() -> said(ctx, "Quitting."), SCREEN_WAIT, "the manager to say it is leaving")
                .thenWaitUntilServer(level -> !machine(ctx, level).console().foreground().running(), SCREEN_WAIT,
                        "the terminal to be the shell's again", level -> "still held")
                .thenServer(0, level -> ctx.assertTrue(
                        !machine(ctx, level).console().isInstalled(KDE_PLASMA.toString()),
                        "told no, it built nothing: the desktop is not on the machine"))
                .thenScreenshot(2, "emerge-desktop-told-no");
    }

    /* The line of the prompt's scrollback that first holds {@code what}, or -1. */
    private static int lineOf(final ClientTestContext ctx, final String what) {
        final CommandPromptScreen<?> screen = ctx.screen(CommandPromptScreen.class);
        if (screen == null) {
            return -1;
        }
        final List<String> lines = screen.scrollbackText();
        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i).contains(what)) {
                return i;
            }
        }
        return -1;
    }

    @ClientTest(timeoutTicks = 3600)
    public static void emerge_printsWhileItBuildsAndGivesThePromptBack(final ClientTestContext ctx) {
        atTheGentooPrompt(ctx)
                .then(SETTLE, () -> ctx.type("emerge --ask mines"))
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                // The question itself stands where the prompt would, so what is waited for is the list above it.
                .thenWaitUntil(() -> said(ctx, "Total: 1 package"), SCREEN_WAIT * 2,
                        "the manager to list what it would merge and ask")
                .thenScreenshot(2, "emerge-asks")
                .then(1, () -> ctx.type("y"))
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .thenWaitUntil(() -> said(ctx, "Compiling source"), BUILD_WAIT, "the compile to be under way")
                .thenScreenshot(30, "emerge-compiling")
                .thenWaitUntilServer(level -> machine(ctx, level).console().isInstalled("jsc:minesweeper"),
                        BUILD_WAIT, "the program to be on the machine", level -> "still building")
                .thenScreenshot(10, "emerge-merged");
    }

    /** A machine running a system that builds what it installs, with the player at its prompt. */
    private static ClientTestContext atTheGentooPrompt(final ClientTestContext ctx) {
        return ctx.thenBuild(0, world -> {
                    /*
                     * Built by hand rather than from the usual fixture, which puts the network's own system on
                     * the disk: a machine with two systems stops at its boot manager to be asked which.
                     */
                    world.setBlock(MACHINE, ComputingModule.MAINFRAME.get());
                    final MainframeBlockEntity machine = world.blockEntity(MACHINE, MainframeBlockEntity.class);
                    final ItemStackHandler parts = machine.getInventory();
                    parts.setStackInSlot(MainframeBlockEntity.MOTHERBOARD_SLOT,
                            new ItemStack(ComputingModule.MOTHERBOARD_MTX_S_2011.get()));
                    parts.setStackInSlot(MainframeBlockEntity.CPU_SLOTS_START,
                            new ItemStack(ComputingModule.CPU_SERVO_2620.get()));
                    parts.setStackInSlot(MainframeBlockEntity.RAM_SLOTS_START,
                            new ItemStack(ComputingModule.RAM_DDR3_8192.get()));
                    parts.setStackInSlot(MainframeBlockEntity.PSU_SLOT, new ItemStack(ComputingModule.PSU_650G.get()));
                    // A graphics card for the video output the monitor takes.
                    parts.setStackInSlot(MainframeBlockEntity.GPU_SLOTS_START,
                            new ItemStack(ComputingModule.GPU_HD_7970.get()));
                    parts.setStackInSlot(MainframeBlockEntity.DISK_SLOTS_START,
                            new ItemStack(ComputingModule.disk(StorageTier.SSD, DiskSize.GB_500)));
                    machine.togglePower();
                    machine.installOs(GENTOO);
                    TestMirrors.whole(machine);
                    world.placeMonitor(MONITOR, Direction.EAST);
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(CommandPromptScreen.class, BOOT_WAIT);
    }

    private static boolean said(final ClientTestContext ctx, final String what) {
        final CommandPromptScreen<?> screen = ctx.screen(CommandPromptScreen.class);
        return screen != null && screen.scrollbackText().stream().anyMatch(line -> line.contains(what));
    }

    private static MainframeBlockEntity machine(final ClientTestContext ctx, final ServerLevel level) {
        return TestWorldBuilder.at(level, ctx.origin()).blockEntity(MACHINE, MainframeBlockEntity.class);
    }
}
