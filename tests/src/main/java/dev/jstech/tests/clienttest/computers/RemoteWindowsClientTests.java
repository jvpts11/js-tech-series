/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.os.ConnectionsApp;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.DesktopWindow;
import dev.jstech.computers.client.os.IDesktopApp;
import dev.jstech.computers.client.os.MirrorServerApp;
import dev.jstech.computers.client.os.PcElsewhereApp;
import dev.jstech.computers.client.os.RdcApp;
import dev.jstech.computers.client.os.SoftwareSourcesApp;
import dev.jstech.computers.client.os.TeamPeekerApp;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * The windows that reach other computers and the network's mirrors (computers/docs/design/programs.md): each opened on
 * a system it comes with, pictured as it first stands, then made to try what it does against a computer nobody has,
 * and pictured again saying why it could not.
 */
public final class RemoteWindowsClientTests {

    private static final int SETTLE = 4;
    private static final int SCREEN_WAIT = 80;
    private static final int BOOT_WAIT = 400;
    private static final int ANSWER_WAIT = 160;
    private static final String NOBODY = "nobody-here";
    private static final BlockPos MONITOR = new BlockPos(6, 2, 2);
    private static final BlockPos PLAYER_AT_MONITOR = new BlockPos(8, 2, 2);

    private RemoteWindowsClientTests() {
    }

    @ClientTest(timeoutTicks = 2400)
    public static void remoteDesktopConnection_onFramesXp_showsItsOptionsAndWhyAComputerIsOutOfReach(
            final ClientTestContext ctx) {
        final String key = key("remote_desktop_connection");
        atDesktop(ctx, "frames_xp", "remote_desktop_connection", key)
                .thenScreenshot(SETTLE * 2, "rdc")
                .then(SETTLE, () -> app(ctx, key, RdcApp.class).showOptions(2))
                .thenScreenshot(SETTLE, "rdc-local-resources")
                .then(SETTLE, () -> app(ctx, key, RdcApp.class).connectTo(NOBODY))
                .thenWaitUntil(() -> app(ctx, key, RdcApp.class).refusalDialogUp(), ANSWER_WAIT,
                        "the dialog that says the computer is out of reach")
                .thenScreenshot(2, "rdc-out-of-reach");
    }

    @ClientTest(timeoutTicks = 2400)
    public static void pcElsewhere_onFrames95_opensAsTheRemoteThatCallsHosts(final ClientTestContext ctx) {
        final String key = key("pc_elsewhere");
        atDesktop(ctx, "frames_95", "pc_elsewhere", key)
                .thenAssert(SETTLE, () -> app(ctx, key, PcElsewhereApp.class).title().contains("PC Elsewhere"),
                        "PC Elsewhere's window opens with its title")
                .thenScreenshot(SETTLE * 2, "pc-elsewhere");
    }

    @ClientTest(timeoutTicks = 2400)
    public static void teamPeeker_onFramesXp_showsItsCodeAndRefusesAPartnerNobodyHas(final ClientTestContext ctx) {
        final String key = key("teampeeker");
        atDesktop(ctx, "frames_xp", "teampeeker", key)
                .thenWaitUntil(() -> !app(ctx, key, TeamPeekerApp.class).codeShown().isBlank(), ANSWER_WAIT,
                        "the one-time code")
                .thenScreenshot(SETTLE, "teampeeker")
                .then(SETTLE, () -> app(ctx, key, TeamPeekerApp.class).peekAt(NOBODY, "1 23 45", false))
                .thenScreenshot(ANSWER_WAIT / 4, "teampeeker-no-partner");
    }

    @ClientTest(timeoutTicks = 2400)
    public static void connections_onUbuntu_saysWhyAComputerIsOutOfReach(final ClientTestContext ctx) {
        final String key = key("connections");
        atDesktop(ctx, "ubuntu", "connections", key, "gnome")
                .thenScreenshot(SETTLE * 2, "connections")
                .then(SETTLE, () -> app(ctx, key, ConnectionsApp.class).connectTo("vnc://" + NOBODY))
                .thenWaitUntil(() -> !app(ctx, key, ConnectionsApp.class).refusal().isEmpty(), ANSWER_WAIT,
                        "the refusal")
                .thenScreenshot(2, "connections-out-of-reach");
    }

    @ClientTest(timeoutTicks = 2400)
    public static void softwareSources_onMint_listsTheNetworksMirrors(final ClientTestContext ctx) {
        final String key = key("software_sources");
        atDesktop(ctx, "linux_mint", "software_sources", key)
                .thenWaitUntil(() -> app(ctx, key, SoftwareSourcesApp.class).view() != null, ANSWER_WAIT,
                        "what the network's mirrors are")
                .thenScreenshot(SETTLE, "software-sources");
    }

    @ClientTest(timeoutTicks = 2400)
    public static void mirrorServer_onUbuntu_saysWhatItServes(final ClientTestContext ctx) {
        final String key = key("mirror_server");
        atDesktop(ctx, "ubuntu", "mirror_server", key, "gnome")
                .thenWaitUntil(() -> app(ctx, key, MirrorServerApp.class).view() != null, ANSWER_WAIT,
                        "the mirror's view")
                .thenScreenshot(SETTLE, "mirror-server");
    }

    /*
     * The Crafting Computer of a network running {@code os} with {@code program} on it, its window {@code key} open; a
     * system that comes up at a prompt is given {@code desktop} first, a desktop to open the window on.
     */
    private static ClientTestContext atDesktop(final ClientTestContext ctx, final String os, final String program,
                                               final String key, final String... desktop) {
        final ResourceLocation[] programs = new ResourceLocation[desktop.length + 1];
        for (int i = 0; i < desktop.length; i++) {
            programs[i] = rl(desktop[i]);
        }
        programs[desktop.length] = rl(program);
        return ctx.thenBuild(0, world -> {
                    final TestWorldBuilder.CraftingNetwork net = world.buildCraftingNetwork();
                    TestWorldBuilder.installDesktop(net.cc(), rl(os), programs);
                    net.cc().togglePower();
                    net.cc().togglePower();
                    world.placeMonitor(MONITOR, Direction.EAST);
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .then(SETTLE * 4, () -> DesktopScreen.requestOpen(key))
                .thenWaitUntil(() -> window(ctx, key) != null, SCREEN_WAIT, program + " to open");
    }

    @Nullable
    private static DesktopWindow window(final ClientTestContext ctx, final String key) {
        final DesktopScreen desktop = ctx.openScreen(DesktopScreen.class);
        return desktop == null ? null : desktop.windowFor(key);
    }

    /* The app of the window {@code key}, which the test has waited for. */
    private static <A extends IDesktopApp> A app(final ClientTestContext ctx, final String key, final Class<A> kind) {
        final DesktopWindow window = window(ctx, key);
        ctx.assertTrue(window != null && kind.isInstance(window.app()), key + " is open as a " + kind.getSimpleName());
        return kind.cast(window.app());
    }

    private static String key(final String program) {
        return JsComputers.MODID + ":" + program;
    }

    private static ResourceLocation rl(final String path) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, path);
    }
}
