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
import dev.jstech.computers.client.os.FramesServicesApp;
import dev.jstech.computers.machine.ServiceRunner;
import dev.jstech.computers.operation.payload.desktop.ServicesPayload;
import dev.jstech.computers.os.service.ServiceReport;
import dev.jstech.computers.os.service.ServiceUnit;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.testkit.client.ClientTestFailure;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;

/**
 * Frames' Services window lists the system's services and the one installed with sc, starts it from the Actions pane,
 * sets it to start with the system in its properties, and stops it.
 */
public final class FramesServicesClientTests {

    private static final int SETTLE = 4;
    private static final int SCREEN_WAIT = 80;
    private static final int BOOT_WAIT = 400;
    /* Long enough for the advancement toasts of the first boot to leave the Actions pane in sight. */
    private static final int TOASTS_GONE = 120;
    private static final String TITLE = "Services";
    private static final String SHOP = "shop";
    /* The Actions pane's lines for a service picked: its name, then Start or Stop, Restart, Properties, Help. */
    private static final int START_STOP = 1;
    private static final int PROPERTIES = 3;
    private static final String PROGRAM = "using System.*; using System.Network.*; namespace Tests; " + """
            class Shop : IScript {
                public void OnInit() { Port.Listen(8080, c => Console.PrintLine("took " + c.Remote)); }
                public void OnTick() { }
                public void OnDestroy() { }
            }
            """;

    private static final BlockPos COMPUTER = new BlockPos(5, 2, 2);
    private static final BlockPos MONITOR = new BlockPos(6, 2, 2);
    private static final BlockPos PLAYER_AT_MONITOR = new BlockPos(8, 2, 2);

    private static final ResourceLocation FRAMES_10 =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "frames_10");

    private FramesServicesClientTests() {
    }

    @ClientTest(timeoutTicks = 2000)
    public static void services_startsSetsAutomaticAndStopsAServiceInstalledWithSc(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
                    final TestWorldBuilder.CraftingNetwork net = world.buildCraftingNetwork();
                    TestWorldBuilder.installDesktop(net.cc(), FRAMES_10);
                    net.cc().togglePower();
                    net.cc().togglePower();
                    world.placeMonitor(MONITOR, Direction.EAST);
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenServer(SETTLE, level -> {
                    final CraftingComputerBlockEntity computer = computer(ctx, level);
                    ctx.assertTrue(new ServerCliComputer(computer, level).writeFile("C:\\Services\\shop.sgs", PROGRAM)
                            .ok(), "the shop's program is written");
                    ServiceRunner.define(computer, new ServiceUnit(SHOP, "Shop site", "C:\\Services\\shop.sgs",
                            List.of(), ServiceUnit.Restart.ON_FAILURE, 20, ServiceUnit.Startup.MANUAL));
                })
                .then(SETTLE * 4, () -> DesktopScreen.requestOpen("jsc:frames_services"))
                .thenWaitUntil(() -> services(ctx) != null && services(ctx).rowNames().contains(SHOP), SCREEN_WAIT,
                        "the Services window to list the shop", () -> "rows " + (services(ctx) == null ? "none"
                                : services(ctx).rowNames()))
                .then(SETTLE, () -> {
                    ctx.assertTrue(services(ctx).rowNames().contains("MpsSvc"),
                            "the system's own services are listed too; got " + services(ctx).rowNames());
                    ctx.clickDesktop(services(ctx).rowPoint(services(ctx).rowNames().indexOf(SHOP)));
                })
                .then(SETTLE, () -> ctx.clickDesktop(services(ctx).linkPoint(START_STOP)))
                .thenWaitUntilServer(level -> active(ctx, level), SCREEN_WAIT, "Start to start the shop",
                        level -> "report " + ServiceRunner.report(computer(ctx, level), SHOP))
                .thenWaitUntil(() -> ServicesPayload.Service.RUNNING.equals(services(ctx).stateOf(SHOP)),
                        SCREEN_WAIT * 2, "the window to show it running", () -> services(ctx).stateOf(SHOP))
                .then(TOASTS_GONE, () -> ctx.assertTrue(services(ctx).ready(), "the window still hears the computer"))
                .thenScreenshot(2, "running")
                .then(SETTLE, () -> ctx.clickDesktop(services(ctx).linkPoint(PROPERTIES)))
                .thenWaitUntil(() -> services(ctx).dialogOpen(), SCREEN_WAIT, "Properties to open the dialog")
                // Manual, then Disabled, then Automatic: the startup type turns through the three.
                .then(SETTLE, () -> ctx.clickDesktop(services(ctx).dialogPoint("startup")))
                .then(SETTLE, () -> ctx.clickDesktop(services(ctx).dialogPoint("startup")))
                .thenScreenshot(2, "properties")
                .then(SETTLE, () -> ctx.clickDesktop(services(ctx).dialogPoint("ok")))
                .thenWaitUntilServer(level -> {
                    final ServiceReport report = ServiceRunner.report(computer(ctx, level), SHOP);
                    return report != null && report.unit().startup() == ServiceUnit.Startup.AUTOMATIC;
                }, SCREEN_WAIT, "OK to set the shop to start with the system",
                        level -> "report " + ServiceRunner.report(computer(ctx, level), SHOP))
                .thenWaitUntil(() -> ServicesPayload.Service.RUNNING.equals(services(ctx).stateOf(SHOP)),
                        SCREEN_WAIT, "the window to hear back", () -> services(ctx).stateOf(SHOP))
                .then(SETTLE, () -> ctx.clickDesktop(services(ctx).linkPoint(START_STOP)))
                .thenWaitUntilServer(level -> !active(ctx, level), SCREEN_WAIT, "Stop to stop the shop",
                        level -> "report " + ServiceRunner.report(computer(ctx, level), SHOP))
                .thenScreenshot(2, "stopped");
    }

    private static FramesServicesApp services(final ClientTestContext ctx) {
        return DesktopSteps.app(ctx, TITLE, FramesServicesApp.class);
    }

    private static boolean active(final ClientTestContext ctx, final ServerLevel level) {
        final ServiceReport report = ServiceRunner.report(computer(ctx, level), SHOP);
        return report != null && report.run().active();
    }

    /* The computer the test placed; a missing one fails the step instead of letting it pass. */
    private static CraftingComputerBlockEntity computer(final ClientTestContext ctx, final ServerLevel level) {
        if (level.getBlockEntity(ctx.abs(COMPUTER)) instanceof CraftingComputerBlockEntity computer) {
            return computer;
        }
        throw new ClientTestFailure("no computer at " + COMPUTER);
    }
}
