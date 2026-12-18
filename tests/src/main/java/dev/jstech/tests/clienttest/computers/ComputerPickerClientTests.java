/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.DesktopWindow;
import dev.jstech.computers.client.os.NetworkInteractorApp;
import dev.jstech.computers.program.Programs;
import dev.jstech.testkit.client.ClientTestFailure;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;

/**
 * Every picker of a computer shows it by the name a player gave it, with its full name and address smaller under it,
 * and narrows to what is typed: the Network Interactor's SEND TO lists the rack's server by its name, with its srv-
 * hostname in the network's zone and its leased address, and a search by the name takes it.
 */
public final class ComputerPickerClientTests {

    private static final int SETTLE = 4;
    private static final int SCREEN_WAIT = 80;
    private static final int BOOT_WAIT = 400;
    private static final String NETWORK_LAUNCHER = "Network";
    private static final String SERVER_NAME = "Web server";

    private static final BlockPos MONITOR = new BlockPos(6, 2, 2);
    private static final BlockPos PLAYER_AT_MONITOR = new BlockPos(8, 2, 2);

    private static final ResourceLocation FRAMES_XP =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "frames_xp");

    private ComputerPickerClientTests() {
    }

    @ClientTest(timeoutTicks = 2400)
    public static void sendTo_listsComputersByTheirNameWithFullNameAndAddressAndSearches(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
                    final TestWorldBuilder.CraftingNetwork net = world.buildCraftingNetwork();
                    TestWorldBuilder.installDesktop(net.cc(), FRAMES_XP, Programs.CRAFTING_MANAGER);
                    net.cc().togglePower();
                    net.cc().togglePower();
                    world.placeMonitor(MONITOR, Direction.EAST);
                    net.rack().consoleOf(0).setComputerName(SERVER_NAME);
                    net.seed(Items.COAL, 12);
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .then(2, () -> launch(ctx))
                .thenWaitUntil(() -> interactor(ctx) != null, SCREEN_WAIT, "the Network Interactor window")
                .then(2, () -> ctx.clickDesktop(point(ctx, interactor(ctx).networkTabCenter())))
                .thenWaitUntil(() -> interactor(ctx).listedNames().contains("Coal"), SCREEN_WAIT,
                        "the network grid to list the coal", () -> "listed=" + interactor(ctx).listedNames())
                .then(1, () -> {
                    ctx.clickDesktop(point(ctx, interactor(ctx).gridCellCenter(0)));
                    ctx.clickDesktop(point(ctx, interactor(ctx).gridCellCenter(0)));
                })
                .thenWaitUntil(() -> interactor(ctx).isRequestPopupOpen(), SCREEN_WAIT, "the coal's request dialog")
                .then(2, () -> ctx.clickDesktop(point(ctx, interactor(ctx).requestAdvancedCenter())))
                // The server is listed by its name once the network's computers arrive, its names under it.
                .thenWaitUntil(() -> serverDetail(ctx).startsWith("srv-") && serverDetail(ctx).contains(" 10."),
                        SCREEN_WAIT, "the server listed with its srv- full name and its address",
                        () -> "details=" + interactor(ctx).destDetails())
                .then(1, () -> ctx.assertTrue(interactor(ctx).destChosen().equals("This computer"),
                        "a request goes to this computer until another is chosen; got " + interactor(ctx).destChosen()))
                .then(1, () -> ctx.clickDesktop(point(ctx, interactor(ctx).destPickerCenter())))
                .then(1, () -> ctx.assertTrue(interactor(ctx).destPickerOpen()
                                && interactor(ctx).destNames().contains(SERVER_NAME),
                        "a click opens the list of the network's computers; shown=" + interactor(ctx).destNames()))
                .thenScreenshot(2, "send-to-open")
                // Typed letters narrow the list to the computers whose names or address hold them.
                .then(1, () -> ctx.type("web"))
                .then(1, () -> ctx.assertTrue(interactor(ctx).destNames().equals(List.of(SERVER_NAME)),
                        "typing 'web' leaves only the web server; shown=" + interactor(ctx).destNames()))
                .then(1, () -> ctx.type("x"))
                .then(1, () -> ctx.assertTrue(interactor(ctx).destNames().isEmpty(),
                        "a search nothing answers to lists none; shown=" + interactor(ctx).destNames()))
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_BACKSPACE))
                .then(1, () -> ctx.clickDesktop(point(ctx, interactor(ctx).destRowCenter(SERVER_NAME))))
                .then(1, () -> ctx.assertTrue(!interactor(ctx).destPickerOpen()
                                && interactor(ctx).destChosen().equals(SERVER_NAME),
                        "a click on its row chooses the server and closes the list; chosen="
                                + interactor(ctx).destChosen()))
                .thenScreenshot(2, "send-to-chosen")
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenAwaitNoScreen(SCREEN_WAIT);
    }

    // helpers

    /* The full name and address the SEND TO list shows under the server's name, empty while it is not listed. */
    private static String serverDetail(final ClientTestContext ctx) {
        final NetworkInteractorApp app = interactor(ctx);
        final List<String> details = app.destDetails();
        for (final String detail : details) {
            if (detail.startsWith("srv-")) {
                return detail;
            }
        }
        return "";
    }

    private static void launch(final ClientTestContext ctx) {
        final DesktopScreen desktop = ctx.screen(DesktopScreen.class);
        ctx.click(desktop.startButtonX(), desktop.startButtonY());
        final int item = desktop.launcherLabels().indexOf(NETWORK_LAUNCHER);
        ctx.assertTrue(item >= 0, "the Start menu must list " + NETWORK_LAUNCHER + "; got " + desktop.launcherLabels());
        ctx.click(desktop.startMenuItemX(item), desktop.startMenuItemY(item));
    }

    private static NetworkInteractorApp interactor(final ClientTestContext ctx) {
        return DesktopSteps.app(ctx, NETWORK_LAUNCHER, NetworkInteractorApp.class);
    }

    private static int[] point(final ClientTestContext ctx, final int[] local) {
        final DesktopWindow window = ctx.screen(DesktopScreen.class).windowFor(NETWORK_LAUNCHER);
        if (window == null) {
            throw new ClientTestFailure("the " + NETWORK_LAUNCHER + " window is gone");
        }
        return DesktopSteps.contentPoint(window, local);
    }
}
