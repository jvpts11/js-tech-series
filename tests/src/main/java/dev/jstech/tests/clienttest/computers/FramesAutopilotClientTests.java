/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.FramesTree;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.AiFixtures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

/** Frames 12's Autopilot: the box in the taskbar, its pane, and the card of what it would do to the player's files. */
public final class FramesAutopilotClientTests {

    private static final BlockPos COMPUTER = new BlockPos(5, 2, 2);
    private static final BlockPos MONITOR = new BlockPos(6, 2, 2);
    private static final BlockPos AT_MONITOR = new BlockPos(8, 2, 2);
    private static final int SETTLE = 6;
    private static final int WAIT = 400;
    private static final int BOOT_WAIT = 2_400;
    private static final int INTO_THE_BOX = 30;
    private static final int SHOTS = 6;
    private static final long ROOM = 1_000_000L;

    private FramesAutopilotClientTests() {
    }

    /** It finds the screenshots, says on a card where it would put them, and moves them on a yes and not before. */
    @ClientTest(timeoutTicks = 6_000)
    public static void autopilot_movesTheScreenshotsOnAYes(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
                    final PersonalComputerBlockEntity computer = AiFixtures.exaComputer(world, COMPUTER,
                            ItemStack.EMPTY);
                    for (int i = 1; i <= SHOTS; i++) {
                        DiskFilesystem.write(computer.systemDisk(), tree(computer).desktop() + "/screenshot-" + i
                                + ".txt", FileType.TXT, "a wall", ROOM, FilesystemKind.HIERARCHICAL);
                    }
                    world.placeMonitor(MONITOR, Direction.EAST);
                })
                .thenTeleport(SETTLE, AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .then(SETTLE, () -> ctx.mc().getToasts().clear())
                .thenScreenshot(SETTLE, "autopilot-box")
                .then(0, () -> ctx.click(ctx.screen(DesktopScreen.class).startButtonX() + INTO_THE_BOX,
                        ctx.screen(DesktopScreen.class).startButtonY()))
                .thenScreenshot(SETTLE, "autopilot-greets")
                .then(0, () -> ctx.type("put my screenshots in Pictures"))
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .thenWaitUntil(() -> button(ctx) != null, WAIT, "the card of what it would do")
                .thenScreenshot(SETTLE, "autopilot-asks")
                .thenWaitUntilServer(level -> moved(ctx, level) == 0, 1, "nothing to be moved before the yes",
                        level -> moved(ctx, level) + " were")
                .then(0, () -> ctx.click(button(ctx)[0], button(ctx)[1]))
                .thenWaitUntilServer(level -> moved(ctx, level) == SHOTS, WAIT, "the screenshots to be moved",
                        level -> moved(ctx, level) + " were")
                .thenScreenshot(SETTLE, "autopilot-did");
    }

    private static int[] button(final ClientTestContext ctx) {
        return ctx.screen(DesktopScreen.class).autopilotButton("do");
    }

    /* How many of the screenshots are off the Desktop. */
    private static int moved(final ClientTestContext ctx, final ServerLevel level) {
        final PersonalComputerBlockEntity computer = (PersonalComputerBlockEntity) level.getBlockEntity(
                ctx.abs(COMPUTER));
        return SHOTS - (int) DiskFilesystem.list(computer.systemDisk(), tree(computer).desktop(),
                FilesystemKind.HIERARCHICAL).stream().filter(file -> file.path().contains("screenshot")).count();
    }

    private static FramesTree tree(final PersonalComputerBlockEntity computer) {
        return FramesTree.of(computer.installedOs());
    }
}
