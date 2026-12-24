/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.CraftingComputerBlockEntity;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.DesktopWindow;
import dev.jstech.computers.client.os.ExceedApp;
import dev.jstech.computers.client.os.ExposureApp;
import dev.jstech.computers.client.os.FilesApp;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * Work a player already has on a disk, and what a program must not do to it: a new file made under a name that is
 * taken, a sheet opened and saved without a cell being touched, and a file manager left behind another screen and
 * come back to.
 */
public final class KeptWorkClientTests {

    private static final int SETTLE = 4;
    private static final int SCREEN_WAIT = 80;
    private static final int BOOT_WAIT = 400;
    private static final BlockPos COMPUTER = new BlockPos(5, 2, 2);
    private static final BlockPos MONITOR = new BlockPos(6, 2, 2);
    private static final BlockPos PLAYER_AT_MONITOR = new BlockPos(8, 2, 2);
    private static final String FOLDER = "progs";
    private static final ResourceLocation FRAMES_XP =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "frames_xp");

    private KeptWorkClientTests() {
    }

    /** New File on a name already there opens that file, and saving it leaves what it held. */
    @ClientTest(timeoutTicks = 2400)
    public static void newFile_onATakenNameOpensTheFileThere(final ClientTestContext ctx) {
        final String path = FOLDER + "/kept.sgs";
        atDesktop(ctx, path, FileType.SGS, "class Kept { }", "exposure")
                .thenWaitUntil(() -> inStart(ctx, "Exposure"), SCREEN_WAIT, "Exposure to be listed in Start")
                .then(SETTLE, () -> DesktopSteps.launch(ctx, "Exposure"))
                .thenWaitUntil(() -> exposure(ctx) != null, SCREEN_WAIT, "Exposure to open")
                .then(SETTLE, () -> exposure(ctx).createFile("kept.sgs"))
                .thenWaitUntil(() -> exposure(ctx).text().contains("class Kept"), SCREEN_WAIT,
                        "the file already under that name to be on the tab", () -> exposure(ctx).text())
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_S, GLFW.GLFW_MOD_CONTROL))
                .thenServer(SETTLE * 4, level -> ctx.assertTrue(diskText(ctx, level, path).contains("class Kept"),
                        "the file keeps what it held, has '" + diskText(ctx, level, path) + "'"));
    }

    /** A sheet opened shows its first cell in the bar, so clicking another and saving leaves the first as it was. */
    @ClientTest(timeoutTicks = 2400)
    public static void exceed_keepsTheFirstCellOfASheetItOpened(final ClientTestContext ctx) {
        final String path = FOLDER + "/sum.csv";
        atDesktop(ctx, path, FileType.CSV, "12,30", "exceed")
                .thenWaitUntil(() -> inStart(ctx, "Exceed"), SCREEN_WAIT, "Exceed to be listed in Start")
                .then(SETTLE, () -> DesktopSteps.launch(ctx, "Exceed"))
                .thenWaitUntil(() -> exceed(ctx) != null, SCREEN_WAIT, "Exceed to open")
                .then(SETTLE, () -> exceed(ctx).openFile(path))
                .thenWaitUntil(() -> "12".equals(exceed(ctx).shown(0, 0)), SCREEN_WAIT, "the sheet to be read")
                .then(SETTLE, () -> ctx.clickDesktop(exceed(ctx).cellPoint(1, 1)))
                .then(SETTLE, () -> {
                    ctx.type("9");
                    ctx.key(GLFW.GLFW_KEY_ENTER);
                })
                .thenAssert(SETTLE, () -> "12".equals(exceed(ctx).shown(0, 0)), "the first cell keeps its number")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_S, GLFW.GLFW_MOD_CONTROL))
                .thenWaitUntilServer(level -> diskText(ctx, level, path).contains("9"), SCREEN_WAIT,
                        "the sheet to be saved", level -> diskText(ctx, level, path))
                .thenServer(0, level -> ctx.assertTrue(diskText(ctx, level, path).contains("12"),
                        "the first cell is in the file, has '" + diskText(ctx, level, path) + "'"));
    }

    /** A desktop another screen covered for a moment, as a recipe viewer does, still hears its disk when it is back. */
    @ClientTest(timeoutTicks = 2400)
    public static void explorer_hearsItsDiskAfterAnotherScreenWasUp(final ClientTestContext ctx) {
        final DesktopScreen[] desktop = new DesktopScreen[1];
        atDesktop(ctx, FOLDER + "/first.txt", FileType.TXT, "one", "")
                .then(SETTLE, () -> DesktopScreen.requestOpenFiles(FOLDER))
                .thenWaitUntil(() -> lists(ctx, "first.txt"), SCREEN_WAIT, "the explorer to list the folder")
                .then(SETTLE, () -> {
                    desktop[0] = ctx.screen(DesktopScreen.class);
                    ctx.mc().setScreen(new Screen(Component.empty()) {
                        @Override
                        public boolean isPauseScreen() {
                            return false;
                        }
                    });
                })
                .then(SETTLE, () -> ctx.mc().setScreen(desktop[0]))
                .thenWaitUntil(() -> lists(ctx, "first.txt"), SCREEN_WAIT, "the explorer to be back")
                .then(SETTLE, () -> explorer(ctx).newFile(FileType.SGS))
                .thenWaitUntil(() -> lists(ctx, "New File.sgs"), SCREEN_WAIT,
                        "the file made after that to show in the explorer");
    }

    /* A computer with that file on its disk and that program on its desktop, and the player at its desktop. */
    private static ClientTestContext atDesktop(final ClientTestContext ctx, final String path, final FileType type,
                                               final String text, final String program) {
        return ctx.thenBuild(0, world -> {
                    final CraftingComputerBlockEntity computer = world.placeRunningCraftingComputer(COMPUTER);
                    computer.installOs(FRAMES_XP);
                    if (!program.isEmpty()) {
                        computer.console().install(
                                ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, program).toString());
                    }
                    DiskFilesystem.write(computer.systemDisk(), path, type, text, 1000L,
                            FilesystemKind.HIERARCHICAL);
                    world.placeMonitor(MONITOR, Direction.EAST);
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT);
    }

    /* Whether the Start menu lists that program yet: what the machine has comes after the desktop is up. */
    private static boolean inStart(final ClientTestContext ctx, final String label) {
        return ctx.screen(DesktopScreen.class).launcherLabels().contains(label);
    }

    @Nullable
    private static ExposureApp exposure(final ClientTestContext ctx) {
        return DesktopSteps.app(ctx, "Exposure", ExposureApp.class);
    }

    @Nullable
    private static ExceedApp exceed(final ClientTestContext ctx) {
        return DesktopSteps.app(ctx, "Exceed", ExceedApp.class);
    }

    @Nullable
    private static FilesApp explorer(final ClientTestContext ctx) {
        final DesktopScreen desktop = ctx.openScreen(DesktopScreen.class);
        if (desktop == null) {
            return null;
        }
        for (final DesktopWindow window : desktop.windowsFor("Files")) {
            if (window.app() instanceof FilesApp files) {
                return files;
            }
        }
        return null;
    }

    private static boolean lists(final ClientTestContext ctx, final String name) {
        final FilesApp files = explorer(ctx);
        return files != null && files.names().contains(name);
    }

    private static String diskText(final ClientTestContext ctx, final ServerLevel level, final String path) {
        return DiskFilesystem.read(TestWorldBuilder.at(level, ctx.origin())
                .blockEntity(COMPUTER, CraftingComputerBlockEntity.class).systemDisk(), path).orElse("");
    }
}
