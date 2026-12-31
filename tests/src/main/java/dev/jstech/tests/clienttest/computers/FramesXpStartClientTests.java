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
import dev.jstech.computers.operation.payload.MachinePowerPayload;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.program.Programs;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.testkit.client.ClientTestFailure;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

/**
 * The Start menus of Frames XP and 95 on a computer with every program its system takes installed: XP's stands whole
 * above the taskbar with All Programs opening its folders beside it, and 95's opens Programs the same way; a program
 * deep in the folders starts from there. XP's ways out are its Turn off computer window, whose Stand By leaves the
 * screen dark until a hand at it wakes the machine, and its Log Off.
 */
public final class FramesXpStartClientTests {

    private static final int SETTLE = 4;
    private static final int SCREEN_WAIT = 120;
    private static final int BOOT_WAIT = 1_200;
    /* How long the desktop takes to lose its colour behind the window that asks how to leave. */
    private static final int GREYING = 40;
    private static final BlockPos COMPUTER = new BlockPos(5, 2, 2);
    private static final BlockPos MONITOR = new BlockPos(6, 2, 2);
    private static final BlockPos PLAYER_AT_MONITOR = new BlockPos(8, 2, 2);
    private static final ResourceLocation FRAMES_XP = system("frames_xp");
    private static final ResourceLocation FRAMES_95 = system("frames_95");
    private static final String DEEP = "Disk Defragmenter";

    private FramesXpStartClientTests() {
    }

    @ClientTest(timeoutTicks = 3000)
    public static void framesXp_startStaysOnTheScreenAndAllProgramsHoldsTheFolders(final ClientTestContext ctx) {
        atTheDesktop(ctx, FRAMES_XP);
        openStart(ctx)
                .then(0, () -> {
                    final DesktopScreen desktop = ctx.screen(DesktopScreen.class);
                    if (desktop.startMenuTop() < desktop.desktopY()) {
                        throw new ClientTestFailure("the Start menu runs above the desktop, its top at "
                                + desktop.startMenuTop() + " over the desktop's " + desktop.desktopY());
                    }
                })
                .thenScreenshot(0, "xp-start")
                .then(0, () -> {
                    final int[] all = ctx.screen(DesktopScreen.class).allProgramsPoint();
                    ctx.click(all[0], all[1]);
                })
                .thenWaitUntil(() -> ctx.screen(DesktopScreen.class).isAllProgramsOpen(), SCREEN_WAIT,
                        "All Programs to open")
                .thenScreenshot(SETTLE * 3, "xp-all-programs")
                .then(0, () -> ctx.screen(DesktopScreen.class).startMenuItemX(item(ctx, DEEP)))
                .thenScreenshot(SETTLE, "xp-all-programs-folders")
                .then(0, () -> clickItem(ctx, DEEP))
                .thenWaitUntil(() -> ctx.screen(DesktopScreen.class).windowFor(DEEP) != null, SCREEN_WAIT,
                        "the program to open from its folder")
                .thenWaitUntil(() -> !ctx.screen(DesktopScreen.class).isStartOpen(), SCREEN_WAIT,
                        "the Start menu to close behind it");
        // Started once, it is among the programs the menu lists for this player the next time.
        openStart(ctx)
                .thenScreenshot(0, "xp-start-learned");
    }

    @ClientTest(timeoutTicks = 3000)
    public static void framesXp_standByDarkensTheScreenUntilSomebodyIsBackAtIt(final ClientTestContext ctx) {
        atTheDesktop(ctx, FRAMES_XP)
                .then(0, () -> ctx.screen(DesktopScreen.class).openLogOffDialog())
                .thenWaitUntil(() -> ctx.screen(DesktopScreen.class).powerDialogShown(), SCREEN_WAIT,
                        "Log Off to ask")
                .thenScreenshot(GREYING, "xp-log-off")
                .then(0, () -> ctx.screen(DesktopScreen.class).openPowerDialog())
                .thenWaitUntil(() -> ctx.screen(DesktopScreen.class).powerDialogShown(), SCREEN_WAIT,
                        "Turn off computer to ask")
                .thenScreenshot(GREYING, "xp-turn-off")
                .then(0, () -> {
                    final int[] button = ctx.screen(DesktopScreen.class)
                            .powerButtonPoint(MachinePowerPayload.ACTION_STAND_BY);
                    ctx.click(button[0], button[1]);
                })
                .thenWaitUntil(() -> !(ctx.mc().screen instanceof DesktopScreen), SCREEN_WAIT,
                        "the desktop to go away as the machine stands by")
                .thenScreenshot(SETTLE * 6, "xp-stand-by")
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, SCREEN_WAIT);
    }

    @ClientTest(timeoutTicks = 3000)
    public static void frames95_startOpensProgramsInTheirFolders(final ClientTestContext ctx) {
        atTheDesktop(ctx, FRAMES_95);
        openStart(ctx)
                .thenScreenshot(0, "95-start")
                .then(0, () -> ctx.screen(DesktopScreen.class).startMenuItemX(item(ctx, DEEP)))
                .thenScreenshot(SETTLE, "95-programs")
                .then(0, () -> clickItem(ctx, DEEP))
                .thenWaitUntil(() -> ctx.screen(DesktopScreen.class).windowFor(DEEP) != null, SCREEN_WAIT,
                        "the program to open from its folder");
    }

    /* A computer with that system and every program it lets a player install, its desktop up in front of the player. */
    private static ClientTestContext atTheDesktop(final ClientTestContext ctx, final ResourceLocation id) {
        return ctx.thenBuild(0, world -> {
                    final PersonalComputerBlockEntity pc = world.placeRunningPersonalComputer(COMPUTER, id);
                    final OsDef system = OsRegistry.getOs(id);
                    final int rank = OsRegistry.osVersionRank(id);
                    for (final ProgramSpec program : Programs.all()) {
                        if (JsComputers.MODID.equals(program.id().getNamespace()) && program.installable()
                                && program.platforms().contains(system.platform())
                                && (rank == 0 || rank >= program.minOsRank())) {
                            pc.console().install(program.id().toString());
                        }
                    }
                    // The one the player has just installed, which XP's folders show as new.
                    pc.console().uninstall("jsc:backup_console");
                    pc.console().installNew("jsc:backup_console");
                    world.placeMonitor(MONITOR, Direction.EAST);
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenWaitUntil(() -> !ctx.screen(DesktopScreen.class).launcherLabels().isEmpty(), SCREEN_WAIT,
                        "the desktop to list its programs");
    }

    private static ClientTestContext openStart(final ClientTestContext ctx) {
        return ctx.then(SETTLE, () -> {
                    final DesktopScreen desktop = ctx.screen(DesktopScreen.class);
                    ctx.click(desktop.startButtonX(), desktop.startButtonY());
                })
                .thenWaitUntil(() -> ctx.screen(DesktopScreen.class).isStartOpen(), SCREEN_WAIT,
                        "the Start menu to open")
                .then(SETTLE * 3, () -> { });
    }

    private static int item(final ClientTestContext ctx, final String label) {
        final int item = ctx.screen(DesktopScreen.class).launcherLabels().indexOf(label);
        ctx.assertTrue(item >= 0, "the desktop lists " + label + "; got "
                + ctx.screen(DesktopScreen.class).launcherLabels());
        return item;
    }

    private static void clickItem(final ClientTestContext ctx, final String label) {
        final DesktopScreen desktop = ctx.screen(DesktopScreen.class);
        final int item = item(ctx, label);
        ctx.click(desktop.startMenuItemX(item), desktop.startMenuItemY(item));
    }

    private static ResourceLocation system(final String path) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, path);
    }
}
