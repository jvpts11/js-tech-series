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
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.DesktopWindow;
import dev.jstech.computers.client.os.NetworkInteractorApp;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.wan.WanRight;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.testkit.client.ClientTestFailure;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.WanFixtures;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;

/**
 * The Network Interactor's request window: the same one, with the same parts, for what this network holds and for
 * what a federated one does; where the items come from and go, some held by hand, and the statement that asks it.
 */
public final class InteractorRequestClientTests {

    private static final int SETTLE = 4;
    private static final int SCREEN_WAIT = 120;
    private static final int WORK_WAIT = 400;
    private static final int BOOT_WAIT = 1_200;
    private static final String LAUNCHER = "Network";
    private static final String INTERACTOR = "jsc:network";
    private static final BlockPos ROUTER_CABLE = WanFixtures.NEAR_MAINFRAME.east();
    private static final BlockPos ROUTER = WanFixtures.NEAR_MAINFRAME.east(2);
    private static final BlockPos COMPUTER_CABLE = WanFixtures.NEAR_MAINFRAME.east(3);
    private static final BlockPos COMPUTER = WanFixtures.NEAR_MAINFRAME.east(4);
    private static final BlockPos MONITOR = WanFixtures.NEAR_MAINFRAME.east(5);
    private static final BlockPos PLAYER = WanFixtures.NEAR_MAINFRAME.east(7);
    /** The parts both windows must have: how many, from where, to where, how soon, and the button that asks. */
    private static final List<String> PARTS = List.of("act", "quick.one", "quick.stack", "quick.half", "quick.max",
            "best", "level.0", "level.1", "level.2", "iql", "close");
    private static final StorageKey IRON = StorageKey.of(Items.IRON_INGOT);
    private static final StorageKey PLANKS = StorageKey.of(Items.BIRCH_PLANKS);
    private static final ResourceLocation FRAMES_11 = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
            "frames_11");

    private InteractorRequestClientTests() {
    }

    /** What the network holds, held by hand and then taken; then a federated network's, through the same window. */
    @ClientTest(timeoutTicks = 4000)
    public static void request_isTheSameWindowForBothNetworks(final ClientTestContext ctx) {
        final AtomicReference<WanFixtures.Joined> both = new AtomicReference<>();
        ctx.thenBuild(0, world -> {
                    final WanFixtures.Joined joined = WanFixtures.joined(world);
                    world.setBlock(ROUTER_CABLE, ComputingModule.HBW_CABLE);
                    world.setBlock(ROUTER, ComputingModule.PERSONAL_ROUTER.get());
                    world.setBlock(COMPUTER_CABLE, ComputingModule.ETHERNET_CABLE);
                    world.placeRunningPersonalComputer(COMPUTER, FRAMES_11).console().install(INTERACTOR);
                    world.placeMonitor(MONITOR, Direction.EAST);
                    joined.farGateway().setPortSettings(WanFixtures.FAR_PORT, joined.farGateway().portSettings(
                            WanFixtures.FAR_PORT).with(WanRight.SEE, true).with(WanRight.TAKE, true)
                            .with(WanRight.SEND, true));
                    both.set(joined);
                })
                .thenWaitUntilServer(level -> both.get().near().networkUuid() != null
                                && both.get().far().networkUuid() != null, SCREEN_WAIT, "both networks to form",
                        level -> "near " + both.get().near().networkUuid())
                .thenServer(SETTLE, level -> {
                    NetworkNames.name(level.getServer(), both.get().far().networkUuid(), "Old Iron");
                    both.get().nearRack().getServerStorage(0).insert(Items.IRON_INGOT, 384);
                    both.get().nearRack().getServerStorage(0).insert(Items.STICK, 192);
                    both.get().farRack().getServerStorage(0).insert(Items.BIRCH_PLANKS, 768);
                })
                .thenTeleport(SETTLE, PLAYER, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenWaitUntil(() -> !ctx.screen(DesktopScreen.class).launcherLabels().isEmpty(), SCREEN_WAIT,
                        "the desktop to list its programs")
                .then(SETTLE, () -> {
                    ctx.mc().getToasts().clear();
                    DesktopScreen.requestOpen(INTERACTOR);
                })
                .thenWaitUntil(() -> interactor(ctx) != null, SCREEN_WAIT, "the Network Interactor window")
                .then(2, () -> ctx.clickDesktop(point(ctx, interactor(ctx).networkTabCenter())))
                .thenWaitUntil(() -> interactor(ctx).listedNames().contains("Iron Ingot"), WORK_WAIT,
                        "the network's items", () -> "listed=" + interactor(ctx).listedNames())
                .then(2, () -> open(ctx, "Iron Ingot"))
                .thenWaitUntil(() -> interactor(ctx).requestKnown() && interactor(ctx).requestShows("best"),
                        SCREEN_WAIT, "how the iron stands")
                .then(2, () -> parts(ctx, "this network's"))
                .then(0, () -> expect(ctx, interactor(ctx).requestQuantity() == 64L
                                && interactor(ctx).requestStatement().equals("SELECT 64 iron_ingot;"),
                        "a stack from anywhere to here; got " + interactor(ctx).requestStatement()))
                .thenScreenshot(4, "request-low")
                // With the window as large as the desktop, the way it comes by has its box as well.
                .then(2, () -> ctx.screen(DesktopScreen.class).windowFor(LAUNCHER).toggleMaximize())
                .thenScreenshot(4, "request-network")
                // Half of what is free is locked by hand, so nothing else takes it.
                .then(2, () -> ctx.clickDesktop(point(ctx, interactor(ctx).requestSpot("mode.lock"))))
                .then(2, () -> ctx.clickDesktop(point(ctx, interactor(ctx).requestSpot("quick.half"))))
                .thenScreenshot(2, "request-lock")
                .then(2, () -> ctx.clickDesktop(point(ctx, interactor(ctx).requestPopupSubmitCenter())))
                .thenWaitUntilServer(level -> both.get().near().networkIndex().available(IRON) == 192L, WORK_WAIT,
                        "half the iron to be held", level -> "free " + both.get().near().networkIndex().available(
                                IRON))
                .then(2, () -> open(ctx, "Iron Ingot"))
                .thenWaitUntil(() -> interactor(ctx).requestKnown() && interactor(ctx).requestShows("best"),
                        SCREEN_WAIT, "how the iron stands now")
                // Typing over the stack offered begins the number again.
                .then(2, () -> ctx.type("40"))
                .then(1, () -> expect(ctx, interactor(ctx).requestQuantity() == 40L, "forty typed; got "
                        + interactor(ctx).requestQuantity()))
                .then(1, () -> ctx.clickDesktop(point(ctx, interactor(ctx).requestSpot("level.2"))))
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .thenWaitUntilServer(level -> both.get().near().networkIndex().available(IRON) == 152L, WORK_WAIT,
                        "forty ingots to come to this computer", level -> "free "
                                + both.get().near().networkIndex().available(IRON))
                // The federated network's, through the same window.
                .then(2, () -> ctx.clickDesktop(point(ctx, interactor(ctx).federatedTabCenter())))
                .thenWaitUntil(() -> interactor(ctx).listedNames().contains("Birch Planks"), WORK_WAIT,
                        "the federated network's items", () -> "listed=" + interactor(ctx).listedNames())
                .then(2, () -> open(ctx, "Birch Planks"))
                .thenWaitUntil(() -> interactor(ctx).requestKnown() && interactor(ctx).requestShows("best"),
                        SCREEN_WAIT, "how the planks stand there")
                .then(2, () -> parts(ctx, "the federated one's"))
                .then(0, () -> expect(ctx, interactor(ctx).requestStatement().startsWith(
                                "RECEIVE 64 birch_planks FROM NETWORK "), "the statement that brings them; got "
                                + interactor(ctx).requestStatement()))
                .thenScreenshot(4, "request-federated")
                .then(2, () -> ctx.clickDesktop(point(ctx, interactor(ctx).requestPopupSubmitCenter())))
                .thenWaitUntilServer(level -> both.get().far().networkIndex().available(PLANKS) == 704L, WORK_WAIT,
                        "a stack of planks to leave the far network", level -> "there "
                                + both.get().far().networkIndex().available(PLANKS))
                .then(SETTLE, () -> leave(ctx))
                .thenAwaitNoScreen(SCREEN_WAIT);
    }


    private static void parts(final ClientTestContext ctx, final String whose) {
        for (final String part : PARTS) {
            expect(ctx, interactor(ctx).requestShows(part), whose + " window has no " + part);
        }
        expect(ctx, interactor(ctx).requestModes().size() == 3, whose + " window does three things; got "
                + interactor(ctx).requestModes());
    }

    private static void open(final ClientTestContext ctx, final String name) {
        final int at = interactor(ctx).listedNames().indexOf(name);
        ctx.clickDesktop(point(ctx, interactor(ctx).gridCellCenter(at)));
        ctx.clickDesktop(point(ctx, interactor(ctx).gridCellCenter(at)));
    }

    /* An assertion read when its step runs, so its words may say what the window shows then. */
    private static void expect(final ClientTestContext ctx, final boolean condition, final String message) {
        ctx.assertTrue(condition, message);
    }

    private static void leave(final ClientTestContext ctx) {
        for (int i = 0; i < 4 && ctx.mc().screen != null; i++) {
            ctx.key(GLFW.GLFW_KEY_ESCAPE);
        }
    }

    private static NetworkInteractorApp interactor(final ClientTestContext ctx) {
        return DesktopSteps.app(ctx, LAUNCHER, NetworkInteractorApp.class);
    }

    private static int[] point(final ClientTestContext ctx, final int[] local) {
        final DesktopWindow window = ctx.screen(DesktopScreen.class).windowFor(LAUNCHER);
        if (window == null) {
            throw new ClientTestFailure("the " + LAUNCHER + " window is gone");
        }
        return DesktopSteps.contentPoint(window, local);
    }
}
