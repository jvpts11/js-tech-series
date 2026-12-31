/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.UnixMonitorApp;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.clienttest.computers.DesktopShots.Shot;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

/**
 * The system monitors of the Unix desktops and of Quince OS X, each its own
 * (computers/docs/design/operating-systems.md): how each looks at the age it is of, and on a real machine GNOME's pages
 * turned on its title bar and a process of the list picked and looked for.
 */
public final class MonitorFacesClientTests {

    private static final int SETTLE = 4;
    private static final int SCREEN_WAIT = 200;
    private static final int BOOT_WAIT = 1_200;
    private static final BlockPos COMPUTER = new BlockPos(5, 2, 2);
    private static final BlockPos MONITOR = new BlockPos(6, 2, 2);
    private static final BlockPos PLAYER_AT_MONITOR = new BlockPos(8, 2, 2);
    private static final String SYSTEM_MONITOR = "jsc:system_monitor";
    private static final String TASK_MANAGER = "jsc:task_manager";

    private MonitorFacesClientTests() {
    }

    @ClientTest(timeoutTicks = 2_400)
    public static void monitors_areEachTheirSystemsOwn(final ClientTestContext ctx) {
        DesktopShots.shoot(ctx, List.of(
                new Shot("monitor-gnome", of("fedora", "gnome", "advanced", SYSTEM_MONITOR, 34, 20, 444, 306)),
                new Shot("monitor-gnome-exa", of("fedora", "gnome", "exa", SYSTEM_MONITOR, 34, 20, 444, 306)),
                new Shot("monitor-gnome-list", of("fedora", "gnome", "advanced", TASK_MANAGER, 34, 20, 444, 306)),
                new Shot("monitor-gnome-2", of("solarix_9", "gnome", "transition", SYSTEM_MONITOR, 34, 20, 444, 290)),
                new Shot("monitor-cinnamon", of("linux_mint", "cinnamon", "standard", SYSTEM_MONITOR, 34, 8, 444,
                        300)),
                new Shot("monitor-kde", of("fedora", "kde_plasma", "advanced", SYSTEM_MONITOR, 26, 12, 460, 292)),
                new Shot("monitor-kde-list", of("fedora", "kde_plasma", "exa", TASK_MANAGER, 26, 12, 460, 292)),
                new Shot("monitor-cde", of("solarix_9", "cde", "transition", TASK_MANAGER, 34, 14, 444, 244)),
                new Shot("monitor-osx", of("quince_os_x", "", "transition", SYSTEM_MONITOR, 40, 20, 432, 286)),
                new Shot("monitor-osx-flat", of("quince_os_x", "", "standard", SYSTEM_MONITOR, 40, 20, 432, 286))));
    }

    /** On a machine, its pages answer on the title bar, a press picks a process and a name finds one. */
    @ClientTest(timeoutTicks = 3_000)
    public static void gnome_turnsItsPagesOnTheTitleBarAndFindsAProcess(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
            world.placeRunningPersonalComputer(COMPUTER, ResourceLocation.fromNamespaceAndPath("jsc", "fedora"))
                    .console().install("jsc:gnome");
            world.placeMonitor(MONITOR, Direction.EAST);
        })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE * 3, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .then(SETTLE * 5, () -> DesktopScreen.requestOpen(SYSTEM_MONITOR))
                .thenWaitUntil(() -> monitor(ctx) != null && monitor(ctx).pageCentre(0) != null, SCREEN_WAIT,
                        "the System Monitor to open")
                .thenScreenshot(60, "gnome-monitor-resources")
                .then(SETTLE, () -> ctx.clickDesktop(monitor(ctx).pageCentre(0)))
                .thenWaitUntil(() -> monitor(ctx).page() == 0 && !monitor(ctx).rowLabels().isEmpty(), SCREEN_WAIT,
                        "a press on the title bar to turn to the processes")
                .then(SETTLE, () -> ctx.clickDesktop(monitor(ctx).pointOf("search")))
                .then(SETTLE, () -> ctx.type("systemd"))
                .thenWaitUntil(() -> monitor(ctx).rowLabels().stream().allMatch(name -> name.contains("systemd")),
                        SCREEN_WAIT, "the list to be of what was typed alone")
                .then(SETTLE, () -> ctx.clickDesktop(monitor(ctx).rowPoint(monitor(ctx).rowLabels().getFirst())))
                .thenScreenshot(SETTLE, "gnome-monitor-processes")
                .then(SETTLE, () -> ctx.clickDesktop(monitor(ctx).pageCentre(2)))
                .thenScreenshot(SETTLE, "gnome-monitor-file-systems");
    }

    private static UnixMonitorApp monitor(final ClientTestContext ctx) {
        return DesktopSteps.app(ctx, SYSTEM_MONITOR, UnixMonitorApp.class);
    }

    private static String of(final String system, final String desktop, final String era, final String program,
                             final int x, final int y, final int w, final int h) {
        return "{system: \"jsc:" + system + "\"" + (desktop.isEmpty() ? "" : ", desktop: \"jsc:" + desktop + "\"")
                + ", era: \"" + era + "\", windows: [{program: \"" + program + "\", x: " + x + ", y: " + y + ", w: "
                + w + ", h: " + h + ", example: \"machine\"}]}";
    }
}
