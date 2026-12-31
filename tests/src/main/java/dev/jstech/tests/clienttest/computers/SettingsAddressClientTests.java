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
import dev.jstech.computers.internet.AddressPlan;
import dev.jstech.computers.internet.Addresses;
import dev.jstech.computers.internet.MachineAddresses;
import dev.jstech.computers.operation.payload.desktop.MachineAddressPayload;
import dev.jstech.core.text.GameText;
import dev.jstech.testkit.client.ClientTestFailure;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * The Address page of Settings shows the address a computer leased from its Mainframe, fixes another one typed by
 * hand, refuses one outside the network's range, and gives the computer back to the Mainframe's leases.
 */
public final class SettingsAddressClientTests {

    private static final int SETTLE = 4;
    private static final int SCREEN_WAIT = 80;
    private static final int BOOT_WAIT = 400;
    private static final String SETTINGS = "Settings";
    /** The host the test fixes: well inside the range, past the first leases. */
    private static final int FIXED_HOST = 77;
    /* The Address page's boxes the test types in. */
    private static final int ADDRESS_BOX = 0;
    private static final int GATEWAY_BOX = 2;

    private static final BlockPos COMPUTER = new BlockPos(5, 2, 2);
    private static final BlockPos MONITOR = new BlockPos(6, 2, 2);
    private static final BlockPos PLAYER_AT_MONITOR = new BlockPos(8, 2, 2);

    private static final ResourceLocation UBUNTU = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "ubuntu");
    private static final String GNOME = "jsc:gnome";
    private static final ResourceLocation FRAMES_11 =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "frames_11");

    private SettingsAddressClientTests() {
    }

    @ClientTest(timeoutTicks = 2400)
    public static void address_showsTheLeaseFixesAnAddressAndRefusesOneOutsideTheRange(final ClientTestContext ctx) {
        final String[] fixed = new String[1];
        ctx.thenBuild(0, world -> {
                    final TestWorldBuilder.CraftingNetwork network = world.buildCraftingNetwork();
                    network.cc().installOs(UBUNTU);
                    network.cc().console().install(GNOME);
                    world.placeMonitor(MONITOR, Direction.EAST);
                })
                .thenWaitUntilServer(level -> computerAt(ctx, level).networkUuid() != null, SCREEN_WAIT,
                        "the computer to join the Mainframe's network", level -> "no network yet")
                .thenServer(0, level -> fixed[0] = AddressPlan.host(AddressPlan.privateBase(
                        computerAt(ctx, level).networkUuid().value()), FIXED_HOST).toString())
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .then(SETTLE, () -> DesktopScreen.requestOpen(SETTINGS))
                .thenWaitUntil(() -> settings(ctx) != null
                        && settings(ctx).navCenter(SettingsApp.PAGE_ADDRESS)[0] > 0, SCREEN_WAIT, "the Settings window")
                .then(SETTLE, () -> ctx.clickDesktop(settings(ctx).navCenter(SettingsApp.PAGE_ADDRESS)))
                .thenWaitUntil(() -> shown(ctx) != null && !shown(ctx).ipv4().isEmpty()
                        && settings(ctx).addressApplyCenter()[0] > 0, SCREEN_WAIT, "the Address page with the lease")
                .then(0, () -> {
                    final MachineAddressPayload address = shown(ctx);
                    ctx.assertTrue(!address.fixed() && !address.reserved(),
                            "the computer's address is a lease from the Mainframe; got " + address);
                    ctx.assertTrue(address.fqdn().contains("."), "the page names the computer in the network's "
                            + "zone; got " + address.fqdn());
                })
                .thenScreenshot(2, "leased")
                // A fixed address, typed over the lease the field starts with.
                .then(SETTLE, () -> ctx.clickDesktop(settings(ctx).at("address.source")))
                .thenWaitUntil(() -> settings(ctx).listPoint("Fixed address") != null, SCREEN_WAIT,
                        "where the address comes from to drop its list")
                .then(0, () -> ctx.clickDesktop(settings(ctx).listPoint("Fixed address")))
                .then(SETTLE, () -> ctx.clickDesktop(settings(ctx).addressFieldCenter(ADDRESS_BOX)))
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_A, GLFW.GLFW_MOD_CONTROL))
                .then(SETTLE, () -> ctx.type(fixed[0]))
                .then(SETTLE, () -> ctx.clickDesktop(settings(ctx).addressApplyCenter()))
                .thenWaitUntil(() -> shown(ctx).fixed() && shown(ctx).ipv4().equals(fixed[0]), SCREEN_WAIT,
                        "the page to show the fixed address")
                .thenServer(0, level -> {
                    final CraftingComputerBlockEntity computer = computerAt(ctx, level);
                    final MachineAddresses.Address held = MachineAddresses.of(level.getServer(), computer)
                            .orElseThrow();
                    ctx.assertTrue(held.fixed() && held.host() == FIXED_HOST,
                            "the Mainframe keeps the fixed address for the computer; got " + held);
                })
                .thenScreenshot(2, "fixed")
                // One outside the range is refused, and the page says why.
                .then(SETTLE, () -> ctx.clickDesktop(settings(ctx).addressFieldCenter(ADDRESS_BOX)))
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_A, GLFW.GLFW_MOD_CONTROL))
                .then(SETTLE, () -> ctx.type("192.168.1.5"))
                .then(SETTLE, () -> ctx.clickDesktop(settings(ctx).addressApplyCenter()))
                .thenWaitUntil(() -> notice(ctx).contains("range"), SCREEN_WAIT, "the page to refuse the address")
                .then(0, () -> ctx.assertTrue(shown(ctx).ipv4().equals(fixed[0]),
                        "a refused address leaves the fixed one; got " + shown(ctx).ipv4()))
                .thenScreenshot(2, "refused")
                // A gateway that is not the network's is refused too: only its WAN Gateway routes out.
                .then(SETTLE, () -> ctx.clickDesktop(settings(ctx).addressFieldCenter(GATEWAY_BOX)))
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_A, GLFW.GLFW_MOD_CONTROL))
                .then(SETTLE, () -> ctx.type("10.9.9.9"))
                .then(SETTLE, () -> ctx.clickDesktop(settings(ctx).addressApplyCenter()))
                .thenWaitUntil(() -> notice(ctx).contains("gateway"), SCREEN_WAIT, "the page to refuse the gateway")
                .thenScreenshot(2, "refused-gateway")
                // Back to the Mainframe's leases.
                .then(SETTLE, () -> ctx.clickDesktop(settings(ctx).at("address.source")))
                .thenWaitUntil(() -> settings(ctx).listPoint("From the Mainframe") != null, SCREEN_WAIT,
                        "where the address comes from to drop its list again")
                .then(0, () -> ctx.clickDesktop(settings(ctx).listPoint("From the Mainframe")))
                .then(SETTLE, () -> ctx.clickDesktop(settings(ctx).addressApplyCenter()))
                .thenWaitUntil(() -> !shown(ctx).fixed(), SCREEN_WAIT, "the computer to lease its address again")
                .thenServer(0, level -> {
                    final CraftingComputerBlockEntity computer = computerAt(ctx, level);
                    ctx.assertTrue(!Addresses.of(level.getServer(), computer.networkUuid()).leases()
                            .get(computer.nodeUuid()).fixed(), "the Mainframe no longer keeps a fixed address");
                });
    }

    /** A Frames sets its address on the same page as every system, and its Users page says who may use the screen. */
    @ClientTest(timeoutTicks = 1600)
    public static void frames_showsTheAddressAndTheUsersPages(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
                    world.buildCraftingNetwork().cc().installOs(FRAMES_11);
                    world.placeMonitor(MONITOR, Direction.EAST);
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .then(SETTLE, () -> DesktopScreen.requestOpen(SETTINGS))
                .thenWaitUntil(() -> settings(ctx) != null
                        && settings(ctx).navCenter(SettingsApp.PAGE_ADDRESS)[0] > 0, SCREEN_WAIT, "the Settings window")
                .then(SETTLE, () -> ctx.clickDesktop(settings(ctx).navCenter(SettingsApp.PAGE_ADDRESS)))
                .thenWaitUntil(() -> shown(ctx) != null && !shown(ctx).ipv4().isEmpty()
                        && settings(ctx).addressApplyCenter()[0] > 0, SCREEN_WAIT, "the Address page with the lease")
                .thenScreenshot(2, "frames-address")
                .then(SETTLE, () -> ctx.clickDesktop(settings(ctx).navCenter(SettingsApp.PAGE_USERS)))
                .thenWaitUntil(() -> settings(ctx).page() == SettingsApp.PAGE_USERS && settings(ctx).accessKnown(),
                        SCREEN_WAIT, "the Users page to hear who may use the screen")
                .thenScreenshot(2, "frames-users");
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
    private static MachineAddressPayload shown(final ClientTestContext ctx) {
        final SettingsApp app = settings(ctx);
        return app == null ? null : app.addressShown();
    }

    /* Why the page last refused an address, in the words it shows; empty when it did not. */
    private static String notice(final ClientTestContext ctx) {
        final MachineAddressPayload address = shown(ctx);
        return address == null ? "" : GameText.resolve(address.notice());
    }

    /* The machine the test placed; a missing one fails the step instead of letting it pass unchecked. */
    private static CraftingComputerBlockEntity computerAt(final ClientTestContext ctx, final ServerLevel level) {
        if (level.getBlockEntity(ctx.abs(COMPUTER)) instanceof CraftingComputerBlockEntity computer) {
            return computer;
        }
        throw new ClientTestFailure("the crafting computer is not where the test placed it");
    }
}
