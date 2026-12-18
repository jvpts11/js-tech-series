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
import dev.jstech.computers.client.os.DesktopWindow;
import dev.jstech.computers.client.os.SettingsApp;
import dev.jstech.computers.client.os.ThisPcApp;
import dev.jstech.testkit.client.ClientTestFailure;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * Rename this computer sets the computer's two names at once: the name people see and the hostname the network knows,
 * which the This PC card on Frames and the About page on GNOME then show with the network's domain after it.
 */
public final class RenameComputerClientTests {

    private static final int SETTLE = 4;
    private static final int SCREEN_WAIT = 80;
    private static final int BOOT_WAIT = 400;
    private static final String THIS_PC = "jsc:this_pc";
    private static final String SETTINGS = "Settings";
    private static final String NEW_HOSTNAME = "steve-desk";

    private static final BlockPos COMPUTER = new BlockPos(5, 2, 2);
    private static final BlockPos MONITOR = new BlockPos(6, 2, 2);
    private static final BlockPos PLAYER_AT_MONITOR = new BlockPos(8, 2, 2);

    private static final ResourceLocation FRAMES_10 =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "frames_10");
    private static final ResourceLocation UBUNTU = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "ubuntu");

    private RenameComputerClientTests() {
    }

    @ClientTest(timeoutTicks = 2000)
    public static void framesSystemPage_renamesBothNamesAndShowsTheFullName(final ClientTestContext ctx) {
        // Frames keeps the machine's facts and its Rename this PC on Settings' System page, as Frames 10 does.
        desktop(ctx, FRAMES_10, null)
                .then(SETTLE, () -> DesktopScreen.requestOpen(SETTINGS))
                .thenWaitUntil(() -> settings(ctx) != null
                        && settings(ctx).navCenter(SettingsApp.PAGE_SYSTEM)[0] > 0, SCREEN_WAIT, "the Settings window")
                .then(SETTLE, () -> ctx.clickDesktop(settings(ctx).navCenter(SettingsApp.PAGE_SYSTEM)))
                .thenWaitUntil(() -> settings(ctx).renameButtonCenter()[0] > 0, SCREEN_WAIT,
                        "the System page with Rename this PC")
                .then(SETTLE, () -> ctx.clickDesktop(settings(ctx).renameButtonCenter()))
                .thenWaitUntil(() -> settings(ctx).renaming(), SCREEN_WAIT, "Rename this computer to open")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_A, GLFW.GLFW_MOD_CONTROL))
                .then(SETTLE, () -> ctx.type(NEW_HOSTNAME))
                .thenScreenshot(2, "frames-rename")
                .then(SETTLE, () -> ctx.clickDesktop(settings(ctx).renameOkCenter()))
                .thenWaitUntilServer(level -> NEW_HOSTNAME.equals(computer(ctx, level).console().chosenHostname()),
                        SCREEN_WAIT, "the computer to take the hostname", level -> "hostname "
                                + computer(ctx, level).console().chosenHostname())
                .thenWaitUntil(() -> settings(ctx).addressShown() != null
                        && settings(ctx).addressShown().fqdn().startsWith(NEW_HOSTNAME + "."), SCREEN_WAIT,
                        "the System page to show the full device name")
                .thenScreenshot(2, "frames-renamed");
    }

    @ClientTest(timeoutTicks = 2000)
    public static void gnomeAbout_showsTheHostnameRowAndRenamesFromTheDeviceName(final ClientTestContext ctx) {
        desktop(ctx, UBUNTU, "jsc:gnome")
                .then(SETTLE, () -> DesktopScreen.requestOpen(THIS_PC))
                .thenWaitUntil(() -> thisPc(ctx) != null && thisPc(ctx).addressShown() != null
                        && thisPc(ctx).deviceNameRowCenter()[0] > 0, SCREEN_WAIT, "the About page with the address")
                .thenScreenshot(2, "gnome-about")
                .then(SETTLE, () -> ctx.clickDesktop(thisPc(ctx).deviceNameRowCenter()))
                .thenWaitUntil(() -> thisPc(ctx).renaming(), SCREEN_WAIT, "the Device Name to open the rename")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_A, GLFW.GLFW_MOD_CONTROL))
                .then(SETTLE, () -> ctx.type(NEW_HOSTNAME))
                .thenScreenshot(2, "gnome-rename")
                .then(SETTLE, () -> ctx.clickDesktop(thisPc(ctx).renameOkCenter()))
                .thenWaitUntilServer(level -> NEW_HOSTNAME.equals(computer(ctx, level).console().chosenHostname()),
                        SCREEN_WAIT, "the computer to take the hostname", level -> "hostname "
                                + computer(ctx, level).console().chosenHostname());
    }

    /* A Crafting Computer on the standard network with {@code os}, and its desktop up on the monitor. */
    private static ClientTestContext desktop(final ClientTestContext ctx, final ResourceLocation os,
                                             @Nullable final String desktopPackage) {
        return ctx.thenBuild(0, world -> {
                    final CraftingComputerBlockEntity computer = world.buildCraftingNetwork().cc();
                    computer.installOs(os);
                    if (desktopPackage != null) {
                        computer.console().install(desktopPackage);
                    }
                    world.placeMonitor(MONITOR, Direction.EAST);
                })
                .thenWaitUntilServer(level -> computer(ctx, level).networkUuid() != null, SCREEN_WAIT,
                        "the computer to join the network", level -> "no network yet")
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT);
    }

    @Nullable
    private static SettingsApp settings(final ClientTestContext ctx) {
        final DesktopScreen desktop = ctx.screen(DesktopScreen.class);
        if (desktop == null) {
            return null;
        }
        final DesktopWindow window = desktop.windowFor(SETTINGS);
        return window != null && window.app() instanceof SettingsApp app ? app : null;
    }

    @Nullable
    private static ThisPcApp thisPc(final ClientTestContext ctx) {
        final DesktopScreen desktop = ctx.screen(DesktopScreen.class);
        if (desktop == null) {
            return null;
        }
        // Frames names the window This PC; GNOME names the same window About.
        for (final String label : new String[] {"This PC", "About"}) {
            final DesktopWindow window = desktop.windowFor(label);
            if (window != null && window.app() instanceof ThisPcApp app) {
                return app;
            }
        }
        return null;
    }

    private static CraftingComputerBlockEntity computer(final ClientTestContext ctx, final ServerLevel level) {
        if (level.getBlockEntity(ctx.abs(COMPUTER)) instanceof CraftingComputerBlockEntity computer) {
            return computer;
        }
        throw new ClientTestFailure("the crafting computer is not where the test placed it");
    }
}
