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
import dev.jstech.computers.client.os.ContraptionManagerApp;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.DesktopWindow;
import dev.jstech.core.moving.StructureResult;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.TestAirship;
import dev.jstech.tests.testkit.computers.TestWifi;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * The Contraption Manager as a player uses it: a ship in the air found by the computer aboard, its blocks turned by
 * hand with what has a name marked on them, a thing set, put on the panel and worked there, and a rule written.
 */
public final class ContraptionManagerClientTests {

    private static final int SETTLE = 4;
    private static final int SCREEN_WAIT = 160;
    private static final int WORK_WAIT = 600;
    private static final int BOOT_WAIT = 1_200;
    private static final String PROGRAM = "jsc:contraption_manager";
    private static final BlockPos CABLE = new BlockPos(3, 2, 3);
    private static final BlockPos COMPUTER = new BlockPos(3, 2, 4);
    private static final BlockPos MONITOR = new BlockPos(4, 2, 4);
    private static final BlockPos PLAYER = new BlockPos(6, 2, 4);
    private static final String BURNER = "redstone/burner";
    private static final String LAMP = "redstone/landing lamp";
    private static final ResourceLocation FRAMES_11 = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
            "frames_11");

    private ContraptionManagerClientTests() {
    }

    @ClientTest(timeoutTicks = 4000)
    public static void manager_showsWorksAndRulesAShip(final ClientTestContext ctx) {
        final AtomicReference<MainframeBlockEntity> mainframe = new AtomicReference<>();
        final AtomicReference<StructureResult> ship = new AtomicReference<>();
        ctx.thenBuild(0, world -> {
                    mainframe.set(TestAirship.build(world));
                    world.setBlock(CABLE, ComputingModule.ETHERNET_CABLE);
                    world.placeRunningPersonalComputer(COMPUTER, FRAMES_11).console().install(PROGRAM);
                    world.placeMonitor(MONITOR, Direction.EAST);
                })
                .thenWaitUntilServer(level -> mainframe.get().networkUuid() != null && TestAirship.name(
                        TestWorldBuilder.at(level, ctx.origin())), SCREEN_WAIT, "the interfaces to be named",
                        level -> "network " + mainframe.get().networkUuid())
                .thenServer(SETTLE, level -> {
                    ship.set(TestAirship.launch(TestWorldBuilder.at(level, ctx.origin())));
                    ctx.assertTrue(ship.get().ok(), "the ship is made: " + ship.get().refusal());
                })
                .thenWaitUntilServer(level -> TestAirship.computer(ship.get().structure()) != null && TestWifi.pick(level,
                        TestAirship.computer(ship.get().structure()), mainframe.get().networkUuid()), WORK_WAIT,
                        "its computer to pick the ground's Wi-Fi", level -> "none")
                .thenTeleport(SETTLE, PLAYER, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenWaitUntil(() -> !ctx.screen(DesktopScreen.class).launcherLabels().isEmpty(), SCREEN_WAIT,
                        "the desktop to list its programs")
                .then(SETTLE, () -> {
                    ctx.mc().getToasts().clear();
                    DesktopScreen.requestOpen(PROGRAM);
                })
                .thenWaitUntil(() -> manager(ctx) != null && manager(ctx).shownDetail() != null
                                && manager(ctx).shownDetail().things().size() == 4 && manager(ctx).drawn(), WORK_WAIT,
                        "the ship with its things and its blocks", () -> manager(ctx) == null ? "no window"
                                : "rows " + manager(ctx).rows() + " detail " + manager(ctx).shownDetail())
                .then(4, () -> ctx.clickDesktop(manager(ctx).at("thing." + BURNER)))
                .then(4, () -> ctx.clickDesktop(manager(ctx).at("signal.9")))
                .thenWaitUntil(() -> manager(ctx).shownDetail().things().stream().anyMatch(one -> one.id().equals(BURNER)
                        && one.value() == 9), SCREEN_WAIT, "the burner at nine")
                .thenScreenshot(10, "contraption-aboard")
                .then(4, () -> ctx.clickDesktop(manager(ctx).at("panel.toggle")))
                .then(4, () -> ctx.clickDesktop(manager(ctx).at("thing." + LAMP)))
                .then(4, () -> ctx.clickDesktop(manager(ctx).at("panel.toggle")))
                .thenWaitUntil(() -> manager(ctx).shownDetail().panel().size() == 2, SCREEN_WAIT,
                        "both on the panel", () -> "panel " + manager(ctx).shownDetail().panel())
                .then(4, () -> ctx.clickDesktop(manager(ctx).at("page.controls")))
                .then(4, () -> ctx.clickDesktop(manager(ctx).at("panel.edit")))
                .then(4, () -> ctx.clickDesktop(manager(ctx).at("card.turn." + LAMP)))
                .thenWaitUntil(() -> manager(ctx).shownDetail().panel().contains(LAMP + "|switch"), SCREEN_WAIT,
                        "the lamp worked as a switch", () -> "panel " + manager(ctx).shownDetail().panel())
                .then(4, () -> ctx.clickDesktop(manager(ctx).at("panel.edit")))
                .then(4, () -> ctx.clickDesktop(manager(ctx).at("switch." + LAMP)))
                .then(4, () -> ctx.screen(DesktopScreen.class).windowFor(PROGRAM).toggleMaximize())
                .then(4, () -> ctx.clickDesktop(manager(ctx).at("rule.new")))
                .thenWaitUntil(() -> manager(ctx).shownDetail().rules().size() == 1, SCREEN_WAIT, "a rule begun")
                .thenScreenshot(10, "contraption-rules")
                .then(4, () -> ctx.clickDesktop(manager(ctx).at("page.controls")))
                .thenScreenshot(10, "contraption-controls")
                .then(0, () -> ctx.assertTrue(manager(ctx).shownDetail().things().stream().anyMatch(one ->
                        one.id().equals(LAMP) && one.value() == 15), "the switch gave the lamp all of it"))
                .then(SETTLE, () -> leave(ctx))
                .thenAwaitNoScreen(SCREEN_WAIT);
    }

    private static void leave(final ClientTestContext ctx) {
        for (int i = 0; i < 4 && ctx.mc().screen != null; i++) {
            ctx.key(GLFW.GLFW_KEY_ESCAPE);
        }
    }

    @Nullable
    private static ContraptionManagerApp manager(final ClientTestContext ctx) {
        if (!(ctx.mc().screen instanceof DesktopScreen desktop)) {
            return null;
        }
        final DesktopWindow window = desktop.windowFor(PROGRAM);
        return window != null && window.app() instanceof ContraptionManagerApp app ? app : null;
    }
}
