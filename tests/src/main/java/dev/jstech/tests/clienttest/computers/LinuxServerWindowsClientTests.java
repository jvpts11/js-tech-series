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
import dev.jstech.computers.client.os.BeaconApp;
import dev.jstech.computers.client.os.CourierTowerApp;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.DesktopWindow;
import dev.jstech.computers.client.os.FramerConfigApp;
import dev.jstech.computers.client.os.HarborerDesktopApp;
import dev.jstech.computers.client.os.HelmsmanDashboardApp;
import dev.jstech.computers.client.os.IDesktopApp;
import dev.jstech.computers.os.courier.Courier;
import dev.jstech.computers.os.harbor.Harbor;
import dev.jstech.computers.os.helm.Helmsman;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * The Linux servers' windows on an Ubuntu machine with GNOME, maximized: Harborer Desktop with containers running,
 * the Helmsman Dashboard over a cluster with a deployment, Courier Tower after a job, the Beacon dashboard, and
 * Framer's configuration (computers/docs/design/virtual-machines.md).
 */
public final class LinuxServerWindowsClientTests {

    private static final int SETTLE = 4;
    private static final int SCREEN_WAIT = 160;
    private static final int BOOT_WAIT = 1_200;
    /* Long enough for a window to ask the machine what it shows and draw it. */
    private static final int SHOWN = 40;
    private static final BlockPos COMPUTER = new BlockPos(5, 2, 2);
    private static final BlockPos MONITOR = new BlockPos(6, 2, 2);
    private static final BlockPos PLAYER_AT_MONITOR = new BlockPos(8, 2, 2);
    private static final String GNOME = "jsc:gnome";
    private static final String HARBORER = "jsc:harborer";

    private LinuxServerWindowsClientTests() {
    }

    @ClientTest(timeoutTicks = 2400)
    public static void harborerDesktop_showsTheRunningContainers(final ClientTestContext ctx) {
        // The containers start once the machine is up: its start stops every container, as Docker's does.
        opened(ctx, "jsc:harborer_desktop", pc -> pc.console().install(HARBORER),
                app -> app instanceof HarborerDesktopApp)
                .thenServer(SETTLE, level -> {
                    final PersonalComputerBlockEntity pc = pc(ctx, level);
                    ctx.assertTrue(Harbor.run(pc, "shop", "webshop:2.1", 1_024, "8080:80", level.getGameTime()).ok(),
                            "the shop container starts");
                    ctx.assertTrue(Harbor.run(pc, "index", "itemindex:5", 2_048, "", level.getGameTime()).ok(),
                            "the index container starts");
                })
                .thenScreenshot(SHOWN, "harborer-desktop");
    }

    @ClientTest(timeoutTicks = 2400)
    public static void helmsmanDashboard_showsTheClusterAndItsDeployment(final ClientTestContext ctx) {
        final String dashboard = "jsc:helmsman_dashboard";
        ctx.thenBuild(0, world -> {
            final PersonalComputerBlockEntity pc = world.placeRunningPersonalComputer(COMPUTER, jsc("ubuntu"));
            pc.console().install(GNOME);
            pc.console().install("jsc:helmsman");
            pc.console().install(dashboard);
            world.placeMonitor(MONITOR, Direction.EAST);
        }).thenServer(SETTLE, level -> {
            final PersonalComputerBlockEntity pc = pc(ctx, level);
            Helmsman.act(level, pc, Helmsman.Verb.INIT, "", "", 0);
            Helmsman.act(level, pc, Helmsman.Verb.CREATE, "shop", "webshop", 2);
        });
        atDesktop(ctx, dashboard, app -> app instanceof HelmsmanDashboardApp)
                .thenScreenshot(SHOWN, "helmsman-dashboard");
    }

    @ClientTest(timeoutTicks = 2400)
    public static void courierTower_showsTheLastJob(final ClientTestContext ctx) {
        final String tower = "jsc:courier_tower";
        ctx.thenBuild(0, world -> {
            final PersonalComputerBlockEntity pc = world.placeRunningPersonalComputer(COMPUTER, jsc("ubuntu"));
            pc.console().install(GNOME);
            pc.console().install("jsc:courier");
            pc.console().install(tower);
            world.placeMonitor(MONITOR, Direction.EAST);
        }).thenServer(SETTLE, level -> {
            final PersonalComputerBlockEntity pc = pc(ctx, level);
            final String playbook = String.join("\n", "- name: settings", "  hosts: web", "  tasks:",
                    "    - name: write the settings", "      file: shop.conf", "      content: port=80");
            Courier.run(level, pc, pc, "site.yml", playbook, "machines", "[web]\n" + pc.hostname());
            ctx.assertTrue(!Courier.jobs(pc).isEmpty(), "the job is kept for the tower");
        });
        atDesktop(ctx, tower, app -> app instanceof CourierTowerApp).thenScreenshot(SHOWN, "courier-tower");
    }

    @ClientTest(timeoutTicks = 2400)
    public static void beacon_drawsTheNetwork(final ClientTestContext ctx) {
        opened(ctx, "jsc:beacon", pc -> { }, app -> app instanceof BeaconApp).thenScreenshot(SHOWN, "beacon");
    }

    @ClientTest(timeoutTicks = 2400)
    public static void framer_showsItsConfiguration(final ClientTestContext ctx) {
        opened(ctx, "jsc:framer", pc -> { }, app -> app instanceof FramerConfigApp).thenScreenshot(SHOWN, "framer");
    }

    /*
     * An Ubuntu computer with GNOME, {@code program} installed and {@code before} done to it, opened on its desktop,
     * maximized, its window holding the app {@code is} expects.
     */
    private static ClientTestContext opened(final ClientTestContext ctx, final String program,
                                            final Consumer<PersonalComputerBlockEntity> before,
                                            final Predicate<IDesktopApp> is) {
        ctx.thenBuild(0, world -> {
            final PersonalComputerBlockEntity pc = world.placeRunningPersonalComputer(COMPUTER, jsc("ubuntu"));
            pc.console().install(GNOME);
            pc.console().install(program);
            before.accept(pc);
            world.placeMonitor(MONITOR, Direction.EAST);
        });
        return atDesktop(ctx, program, is);
    }

    /* At the monitor, {@code program} opened and maximized, its window holding the app {@code is} expects. */
    private static ClientTestContext atDesktop(final ClientTestContext ctx, final String program,
                                               final Predicate<IDesktopApp> is) {
        return ctx.thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenWaitUntil(() -> !ctx.screen(DesktopScreen.class).launcherLabels().isEmpty(), SCREEN_WAIT,
                        "the desktop to list its programs")
                .then(SETTLE, () -> DesktopScreen.requestOpen(program))
                .thenWaitUntil(() -> window(ctx, program) != null, SCREEN_WAIT, program + " to open in a window")
                .thenAssert(0, () -> is.test(window(ctx, program).app()), program + " opens its own window")
                .then(SHOWN, () -> window(ctx, program).setMaximized(true))
                .thenWaitUntil(() -> window(ctx, program).maximized(), SCREEN_WAIT, program + " to be maximized")
                .then(0, () -> ctx.mc().getToasts().clear());
    }

    private static PersonalComputerBlockEntity pc(final ClientTestContext ctx, final ServerLevel level) {
        return (PersonalComputerBlockEntity) level.getBlockEntity(ctx.abs(COMPUTER));
    }

    @Nullable
    private static DesktopWindow window(final ClientTestContext ctx, final String program) {
        final DesktopScreen desktop = ctx.openScreen(DesktopScreen.class);
        return desktop == null ? null : desktop.windowFor(program);
    }

    private static ResourceLocation jsc(final String path) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, path);
    }
}
