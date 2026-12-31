/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.FramesTree;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

/**
 * What is Frames 11's own (computers/docs/design/operating-systems.md): its Start, with the programs kept there whole of
 * name and every other a press away, and its menus, with what is done most to a file beside one another at their head.
 */
public final class FramesElevenClientTests {

    private static final int SETTLE = 4;
    private static final int SCREEN_WAIT = 200;
    private static final int BOOT_WAIT = 1_200;
    private static final BlockPos COMPUTER = new BlockPos(5, 2, 2);
    private static final BlockPos MONITOR = new BlockPos(6, 2, 2);
    private static final BlockPos PLAYER_AT_MONITOR = new BlockPos(8, 2, 2);
    private static final ResourceLocation FRAMES_11 = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
            "frames_11");

    private FramesElevenClientTests() {
    }

    /** Start opens on what is kept there and the last files, and All programs lists every one. */
    @ClientTest(timeoutTicks = 3_000)
    public static void start_keepsProgramsAndTheLastFiles(final ClientTestContext ctx) {
        started(ctx, false)
                .then(SETTLE, () -> DesktopScreen.requestOpenFile(tree().documents() + "/orders.iql"))
                .thenWaitUntil(() -> desktop(ctx).windowFor("Notepad") != null, SCREEN_WAIT, "a file to be opened")
                .then(SETTLE, () -> ctx.click(desktop(ctx).startButtonX(), desktop(ctx).startButtonY()))
                .thenWaitUntil(() -> desktop(ctx).startPoint("lately.0") != null, SCREEN_WAIT,
                        "Start to come up with the file")
                .thenScreenshot(SETTLE * 3, "11-start")
                .then(SETTLE, () -> ctx.clickDesktop(desktop(ctx).startPoint("all")))
                .thenScreenshot(SETTLE, "11-start-all")
                .then(SETTLE, () -> ctx.clickDesktop(desktop(ctx).startPoint("app.jsc:calculator")))
                .thenWaitUntil(() -> desktop(ctx).windowFor("Calculator") != null, SCREEN_WAIT,
                        "a program of the list to open");
    }

    /** A file's menu has renaming and deleting beside one another, and each answers where it stands. */
    @ClientTest(timeoutTicks = 3_000)
    public static void menu_hasWhatIsDoneMostAtItsHead(final ClientTestContext ctx) {
        started(ctx, false)
                .thenWaitUntil(() -> desktop(ctx).filePoint("notes.txt") != null, SCREEN_WAIT, "the file on the desk")
                .then(SETTLE, () -> ctx.rightClickDesktop(desktop(ctx).filePoint("notes.txt")))
                .thenScreenshot(SETTLE, "11-menu")
                .then(SETTLE, () -> ctx.clickDesktop(desktop(ctx).deskMenuItemCenter(
                        desktop(ctx).deskMenuLabels().indexOf("Delete"))))
                .thenScreenshot(SETTLE, "11-menu-deleting")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .thenWaitUntil(() -> desktop(ctx).filePoint("notes.txt") == null, SCREEN_WAIT,
                        "Delete to throw the file away");
    }

    /** In the dark mode Start and the menus are dark too. */
    @ClientTest(timeoutTicks = 3_000)
    public static void darkMode_reachesStartAndTheMenus(final ClientTestContext ctx) {
        started(ctx, true)
                .thenWaitUntil(() -> desktop(ctx).filePoint("notes.txt") != null, SCREEN_WAIT, "the file on the desk")
                .then(SETTLE, () -> ctx.rightClickDesktop(desktop(ctx).filePoint("notes.txt")))
                .thenScreenshot(SETTLE, "11-dark-menu")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .then(SETTLE, () -> ctx.click(desktop(ctx).startButtonX(), desktop(ctx).startButtonY()))
                .thenScreenshot(SETTLE * 3, "11-dark-start");
    }

    /* A computer running Frames 11 with a note on its desk and a query in its Documents, at its desktop. */
    private static ClientTestContext started(final ClientTestContext ctx, final boolean dark) {
        return ctx.thenBuild(0, world -> {
            final PersonalComputerBlockEntity computer = world.placeRunningPersonalComputer(COMPUTER, FRAMES_11);
            // The welcome would stand over the desk's files.
            computer.setSystemWelcome(computer.systemWelcome().met().showingAtStartup(false));
            computer.console().settings().setDarkMode(dark);
            final ItemStack disk = computer.systemDisk();
            write(disk, tree().desktop() + "/notes.txt", FileType.TXT, "Two stacks of iron");
            write(disk, tree().documents() + "/orders.iql", FileType.IQL, "SELECT * FROM orders;\n");
            computer.setChanged();
            world.placeMonitor(MONITOR, Direction.EAST);
        })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenWaitUntil(() -> !desktop(ctx).launcherLabels().isEmpty(), SCREEN_WAIT,
                        "the desktop to list its programs")
                .then(SETTLE * 5, () -> { });
    }

    private static void write(final ItemStack disk, final String path, final FileType type, final String content) {
        final DiskFilesystem.WriteResult written = DiskFilesystem.write(disk, path, type, content, Long.MAX_VALUE,
                FilesystemKind.HIERARCHICAL);
        if (written != DiskFilesystem.WriteResult.OK) {
            throw new IllegalStateException(path + " was not written: " + written);
        }
    }

    private static FramesTree tree() {
        return FramesTree.ofRank(5);
    }

    private static DesktopScreen desktop(final ClientTestContext ctx) {
        return ctx.screen(DesktopScreen.class);
    }
}
