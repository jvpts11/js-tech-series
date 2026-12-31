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
import dev.jstech.computers.client.os.FramesTaskManagerApp;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * The Task Manager of each Frames (computers/docs/design/operating-systems.md): Close Program on 95, the tabs of XP and
 * of 7, the two forms of 10, the rail of 11 and the Home of 12, each on a running machine with a program open, its
 * pages turned and shot, and that program ended from it.
 */
public final class FramesTaskManagerClientTests {

    private static final int SETTLE = 4;
    private static final int SCREEN_WAIT = 160;
    private static final int BOOT_WAIT = 1_200;
    /* Long enough for the scopes to draw a few seconds of the machine. */
    private static final int FIGURES_WAIT = 160;
    private static final BlockPos COMPUTER = new BlockPos(5, 2, 2);
    private static final BlockPos MONITOR = new BlockPos(6, 2, 2);
    private static final BlockPos PLAYER_AT_MONITOR = new BlockPos(8, 2, 2);
    private static final String TASK_MANAGER = "jsc:task_manager";
    private static final String CALCULATOR = "Calculator";

    private FramesTaskManagerClientTests() {
    }

    @ClientTest(timeoutTicks = 2400)
    public static void frames95_closeProgramListsTheWindowsAndEndsOne(final ClientTestContext ctx) {
        opened(ctx, "frames_95").thenScreenshot(SETTLE, "tm-95");
        endsTheCalculator(ctx);
    }

    @ClientTest(timeoutTicks = 3000)
    public static void framesXp_everyTabShowsItsPageAndEndTaskEndsAProgram(final ClientTestContext ctx) {
        opened(ctx, "frames_xp").thenScreenshot(FIGURES_WAIT, "tm-xp-applications");
        pages(ctx, "tm-xp-page-", 5);
        turn(ctx, 0);
        endsTheCalculator(ctx);
    }

    @ClientTest(timeoutTicks = 3000)
    public static void frames7_everyTabShowsItsPageAndEndTaskEndsAProgram(final ClientTestContext ctx) {
        opened(ctx, "frames_7").thenScreenshot(FIGURES_WAIT, "tm-7-applications");
        pages(ctx, "tm-7-page-", 6);
        turn(ctx, 0);
        endsTheCalculator(ctx);
    }

    @ClientTest(timeoutTicks = 3000)
    public static void frames10_moreDetailsTurnsTheWindowToItsFullForm(final ClientTestContext ctx) {
        opened(ctx, "frames_10").thenScreenshot(FIGURES_WAIT, "tm-10-small")
                .then(SETTLE, () -> ctx.clickDesktop(app(ctx).pointOf("details")))
                .thenWaitUntil(() -> app(ctx).pageCentre(0) != null, SCREEN_WAIT, "the full form with its pages")
                .thenScreenshot(SETTLE, "tm-10-processes");
        pages(ctx, "tm-10-page-", 6);
        turn(ctx, 0);
        endsTheCalculator(ctx);
    }

    @ClientTest(timeoutTicks = 3000)
    public static void frames11_theRailTurnsThePagesAndEndTaskEndsAProgram(final ClientTestContext ctx) {
        opened(ctx, "frames_11").thenScreenshot(FIGURES_WAIT, "tm-11-processes");
        pages(ctx, "tm-11-page-", 6);
        turn(ctx, 0);
        endsTheCalculator(ctx);
    }

    @ClientTest(timeoutTicks = 3000)
    public static void frames12_homeAndItsPagesShowTheMachine(final ClientTestContext ctx) {
        // Frames 12 asks a processor of the Exa.
        ctx.thenBuild(0, world -> {
            final PersonalComputerBlockEntity computer = AutodeckClientTests.exaComputer(world);
            if (!computer.installOs(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "frames_12"))) {
                throw new IllegalStateException("could not install Frames 12 on the Exa computer");
            }
            computer.togglePower();
            world.placeMonitor(MONITOR, Direction.EAST);
        });
        opensBoth(ctx).thenScreenshot(FIGURES_WAIT, "tm-12-home");
        pages(ctx, "tm-12-page-", 6);
        turn(ctx, 1);
        endsTheCalculator(ctx);
    }

    /* Each page after the first, turned to and shot. */
    private static void pages(final ClientTestContext ctx, final String label, final int last) {
        for (int page = 1; page <= last; page++) {
            turn(ctx, page).thenScreenshot(SETTLE * 2, label + page);
        }
    }

    private static ClientTestContext turn(final ClientTestContext ctx, final int page) {
        return ctx.then(SETTLE, () -> ctx.clickDesktop(app(ctx).pageCentre(page)))
                .thenWaitUntil(() -> app(ctx).page() == page, SCREEN_WAIT, "page " + page + " in front");
    }

    private static void endsTheCalculator(final ClientTestContext ctx) {
        ctx.thenWaitUntil(() -> app(ctx).rowPoint(CALCULATOR) != null, SCREEN_WAIT, "the Calculator in the list")
                .then(SETTLE, () -> ctx.clickDesktop(app(ctx).rowPoint(CALCULATOR)))
                .then(SETTLE, () -> ctx.clickDesktop(app(ctx).endPoint()))
                .thenWaitUntil(() -> ctx.screen(DesktopScreen.class).windowFor(CALCULATOR) == null, SCREEN_WAIT,
                        "End task to end the Calculator");
    }

    /* A running computer with that system, its Calculator and its Task Manager open. */
    private static ClientTestContext opened(final ClientTestContext ctx, final String system) {
        ctx.thenBuild(0, world -> {
            world.placeRunningPersonalComputer(COMPUTER,
                    ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, system));
            world.placeMonitor(MONITOR, Direction.EAST);
        });
        return opensBoth(ctx);
    }

    /* The desktop of the computer standing there brought up, then its Calculator and its Task Manager. */
    private static ClientTestContext opensBoth(final ClientTestContext ctx) {
        return ctx.thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenWaitUntil(() -> !ctx.screen(DesktopScreen.class).launcherLabels().isEmpty(), SCREEN_WAIT,
                        "the desktop to list its programs")
                .then(SETTLE, () -> DesktopScreen.requestOpen("jsc:calculator"))
                .thenWaitUntil(() -> ctx.screen(DesktopScreen.class).windowFor(CALCULATOR) != null, SCREEN_WAIT,
                        "the Calculator to open")
                .then(SETTLE, () -> DesktopScreen.requestOpen(TASK_MANAGER))
                .thenWaitUntil(() -> app(ctx) != null && !app(ctx).rowLabels().isEmpty(), SCREEN_WAIT,
                        "the Task Manager to open with what the machine runs");
    }

    @Nullable
    private static FramesTaskManagerApp app(final ClientTestContext ctx) {
        return DesktopSteps.app(ctx, TASK_MANAGER, FramesTaskManagerApp.class);
    }
}
