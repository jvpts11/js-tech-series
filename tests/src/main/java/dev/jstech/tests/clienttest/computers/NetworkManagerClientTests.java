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
import dev.jstech.computers.block.AccessPointBlock;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.DesktopWindow;
import dev.jstech.computers.client.os.NetworkManagerApp;
import dev.jstech.computers.client.os.netmap.NetworkMapCache;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.internet.DnsRecord;
import dev.jstech.computers.internet.Domains;
import dev.jstech.computers.operation.payload.NetworkMapPayload;
import dev.jstech.computers.wireless.AccessPointMount;
import dev.jstech.computers.wireless.NetworkWifi;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * The Network Manager's pages on a Frames XP Mainframe (computers/docs/design/network.md): its Devices with how long
 * each has been up and its Stats with what the Operations took, shot for the side-by-side with their mocks. Its Log
 * and its Services have tests of their own.
 */
public final class NetworkManagerClientTests {

    private static final int SETTLE = 4;
    private static final int SCREEN_WAIT = 160;
    private static final int BOOT_WAIT = 600;
    /* Long enough for a page to ask the network for what it shows and draw it. */
    private static final int PAGE_WAIT = 30;
    private static final BlockPos COMPUTER = new BlockPos(5, 2, 2);
    private static final BlockPos MONITOR = new BlockPos(6, 2, 2);
    private static final BlockPos PLAYER_AT_MONITOR = new BlockPos(8, 2, 2);
    private static final ResourceLocation FRAMES_XP =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "frames_xp");
    private static final String WIFI_NAME = "Plant Floor";
    private static final String WIFI_PASSWORD = "copper42";
    /* How far the world is moved on for a certificate of 90 days to run out, and how long a day is. */
    private static final long DAYS_ON = 91L;
    private static final long TICKS_PER_DAY = 24000L;

    private NetworkManagerClientTests() {
    }

    @ClientTest(timeoutTicks = 2400)
    public static void networkManager_showsItsDevicesStatsAndServices(final ClientTestContext ctx) {
        mainframeDesktop(ctx)
                .thenWaitUntilServer(level -> mainframe(ctx, level).networkUuid() != null, SCREEN_WAIT,
                        "the Mainframe to own its network", level -> "running " + mainframe(ctx, level).isRunning())
                .then(SETTLE, () -> DesktopScreen.requestOpen(NetworkManagerApp.TITLE))
                .thenWaitUntil(() -> manager(ctx) != null, SCREEN_WAIT, "the Network Manager to open")
                .then(SETTLE * 4, () -> ctx.clickDesktop(manager(ctx).tabPoint("devices")))
                .thenScreenshot(PAGE_WAIT, "devices")
                .then(0, () -> ctx.clickDesktop(manager(ctx).tabPoint("stats")))
                .thenScreenshot(PAGE_WAIT, "stats")
                // The network's Wi-Fi, open and named after the network until it is set; its tab scrolled into view.
                .then(0, () -> manager(ctx).revealTab("wireless"))
                .then(SETTLE, () -> ctx.clickDesktop(manager(ctx).tabPoint("wireless")))
                .thenWaitUntil(() -> manager(ctx).wirelessReady(), SCREEN_WAIT, "the Wireless tab to hear its Wi-Fi")
                .thenScreenshot(PAGE_WAIT, "wireless");
    }

    /* The Map draws the network as it is: the Mainframe at the top and what hangs from it, read from the Mainframe. */
    @ClientTest(timeoutTicks = 2400)
    public static void mapTab_drawsTheMachinesItHears(final ClientTestContext ctx) {
        mainframeDesktop(ctx)
                .thenWaitUntilServer(level -> mainframe(ctx, level).networkUuid() != null, SCREEN_WAIT,
                        "the Mainframe to own its network", level -> "running " + mainframe(ctx, level).isRunning())
                .then(SETTLE, () -> DesktopScreen.requestOpen(NetworkManagerApp.TITLE))
                .thenWaitUntil(() -> manager(ctx) != null, SCREEN_WAIT, "the Network Manager to open")
                .then(SETTLE * 4, () -> ctx.clickDesktop(manager(ctx).tabPoint("map")))
                .thenWaitUntil(() -> {
                    final NetworkMapPayload map = NetworkMapCache.of(IHostAddress.of(ctx.abs(COMPUTER)));
                    return map != null && !map.nodes().isEmpty();
                }, PAGE_WAIT * 4, "the Map to hear the network's machines")
                // The toasts of what was just earned go first, so the Map is seen alone.
                .then(0, () -> ctx.mc().getToasts().clear())
                .thenScreenshot(PAGE_WAIT, "network-map");
    }

    /*
     * The Wi-Fi is named and given a password as a player does it: a click into each field of the Wireless tab and
     * the keys typed, which the window hands to the field that has the keyboard, then Apply.
     */
    @ClientTest(timeoutTicks = 2400)
    public static void wirelessTab_takesTheWifiNameAndPasswordTyped(final ClientTestContext ctx) {
        mainframeDesktop(ctx)
                .thenWaitUntilServer(level -> mainframe(ctx, level).networkUuid() != null, SCREEN_WAIT,
                        "the Mainframe to own its network", level -> "running " + mainframe(ctx, level).isRunning())
                .then(SETTLE, () -> DesktopScreen.requestOpen(NetworkManagerApp.TITLE))
                .thenWaitUntil(() -> manager(ctx) != null, SCREEN_WAIT, "the Network Manager to open")
                .then(SETTLE * 4, () -> manager(ctx).revealTab("wireless"))
                .then(SETTLE, () -> ctx.clickDesktop(manager(ctx).tabPoint("wireless")))
                .thenWaitUntil(() -> manager(ctx).wirelessReady(), SCREEN_WAIT, "the Wireless tab to hear its Wi-Fi")
                .then(PAGE_WAIT, () -> {
                    ctx.clickDesktop(manager(ctx).wirelessPoint("name"));
                    ctx.key(GLFW.GLFW_KEY_A, GLFW.GLFW_MOD_CONTROL);
                    ctx.type(WIFI_NAME);
                    ctx.clickDesktop(manager(ctx).wirelessPoint("password"));
                    ctx.key(GLFW.GLFW_KEY_A, GLFW.GLFW_MOD_CONTROL);
                    ctx.type(WIFI_PASSWORD);
                })
                .then(SETTLE, () -> ctx.clickDesktop(manager(ctx).wirelessPoint("apply")))
                .thenWaitUntilServer(level -> typedWifiSet(ctx, level), SCREEN_WAIT,
                        "the typed Wi-Fi name and password to be set on the network",
                        level -> "the network's Wi-Fi is " + wifi(ctx, level));
    }

    /*
     * The Addressing tab: the network's own line and its computers with their hostnames and addresses, then its DNS
     * page with a domain the network gave itself and a name set in it.
     */
    @ClientTest(timeoutTicks = 2400)
    public static void addressingTab_showsTheComputersAndTheDomains(final ClientTestContext ctx) {
        mainframeDesktop(ctx)
                .thenWaitUntilServer(level -> mainframe(ctx, level).networkUuid() != null, SCREEN_WAIT,
                        "the Mainframe to own its network", level -> "running " + mainframe(ctx, level).isRunning())
                .thenServer(SETTLE, level -> {
                    final MainframeBlockEntity mainframe = mainframe(ctx, level);
                    Domains.add(level.getServer(), mainframe.networkUuid(), "ironworks.test", true);
                    Domains.setName(level.getServer(), mainframe.networkUuid(), "ironworks.test",
                            new DnsRecord("www", DnsRecord.Type.CNAME, mainframe.hostname()));
                })
                .then(SETTLE, () -> DesktopScreen.requestOpen(NetworkManagerApp.TITLE))
                .thenWaitUntil(() -> manager(ctx) != null, SCREEN_WAIT, "the Network Manager to open")
                .then(SETTLE * 4, () -> ctx.clickDesktop(manager(ctx).tabPoint("addressing")))
                .thenWaitUntil(() -> manager(ctx).addressingReady() && manager(ctx).addressingRows() > 0,
                        SCREEN_WAIT, "the Addressing tab to list the network's computers")
                .thenScreenshot(PAGE_WAIT, "addressing")
                .then(0, () -> manager(ctx).addressingPage(true))
                .thenScreenshot(PAGE_WAIT, "addressing-dns")
                .thenServer(0, level -> Domains.forget(level.getServer(), mainframe(ctx, level).networkUuid()));
    }

    /*
     * The Addressing tab's Port forwarding page: a rule typed into its form is put in place and listed, one with no
     * port outside is refused saying why, and the rule picked is removed.
     */
    @ClientTest(timeoutTicks = 2400)
    public static void portForwarding_addsListsRefusesAndRemovesARule(final ClientTestContext ctx) {
        mainframeDesktop(ctx)
                .thenWaitUntilServer(level -> mainframe(ctx, level).networkUuid() != null, SCREEN_WAIT,
                        "the Mainframe to own its network", level -> "running " + mainframe(ctx, level).isRunning())
                .then(SETTLE, () -> DesktopScreen.requestOpen(NetworkManagerApp.TITLE))
                .thenWaitUntil(() -> manager(ctx) != null, SCREEN_WAIT, "the Network Manager to open")
                .then(SETTLE * 4, () -> ctx.clickDesktop(manager(ctx).tabPoint("addressing")))
                .thenWaitUntil(() -> manager(ctx).addressingReady(), SCREEN_WAIT, "the Addressing tab")
                .then(0, () -> manager(ctx).addressingPorts())
                .thenWaitUntil(() -> manager(ctx).portsPartCenter("add") != null, SCREEN_WAIT, "the page's buttons")
                .then(SETTLE, () -> ctx.clickDesktop(manager(ctx).portsPartCenter("add")))
                .then(SETTLE, () -> typeInto(ctx, "name", "Shop site"))
                .then(SETTLE, () -> typeInto(ctx, "outside", "80"))
                .then(SETTLE, () -> typeInto(ctx, "inside", "shop"))
                .then(SETTLE, () -> typeInto(ctx, "insidePort", "8080"))
                .thenScreenshot(PAGE_WAIT, "ports-form")
                .then(SETTLE, () -> ctx.clickDesktop(manager(ctx).portsPartCenter("ok")))
                .thenWaitUntil(() -> manager(ctx).forwardingRules().equals(List.of("Shop site 80 TCP shop:8080 true")),
                        SCREEN_WAIT, "the rule to be listed", () -> "rules " + manager(ctx).forwardingRules())
                .thenScreenshot(PAGE_WAIT, "ports")
                .then(SETTLE, () -> ctx.clickDesktop(manager(ctx).portsPartCenter("add")))
                .then(SETTLE, () -> typeInto(ctx, "name", "Nothing outside"))
                .then(SETTLE, () -> typeInto(ctx, "inside", "shop"))
                .thenScreenshot(PAGE_WAIT, "ports-second-form")
                .then(SETTLE, () -> ctx.clickDesktop(manager(ctx).portsPartCenter("ok")))
                .thenWaitUntil(() -> manager(ctx).addressingNotice().equals("0 is not a port: 1 to 65535"),
                        SCREEN_WAIT, "a rule with no port outside to be refused saying why",
                        () -> "notice '" + manager(ctx).addressingNotice() + "'")
                .then(SETTLE, () -> ctx.clickDesktop(manager(ctx).forwardingRulePoint(0)))
                .then(SETTLE, () -> ctx.clickDesktop(manager(ctx).portsPartCenter("remove")))
                .thenWaitUntil(() -> manager(ctx).forwardingRules().isEmpty(), SCREEN_WAIT,
                        "the picked rule to be removed", () -> "rules " + manager(ctx).forwardingRules());
    }

    /**
     * The Certificates page: an authority set up on the Mainframe from the page's dialog, a certificate issued with no
     * limit and one for 90 days, the second revoked; then, ninety-one days on, the first is still valid while a third
     * has expired and comes back valid once renewed, and the root certificate is exported to the Mainframe's disk.
     */
    @ClientTest(timeoutTicks = 3000)
    public static void certificates_setUpIssueRevokeRenewAndExport(final ClientTestContext ctx) {
        mainframeDesktop(ctx)
                .thenWaitUntilServer(level -> mainframe(ctx, level).networkUuid() != null, SCREEN_WAIT,
                        "the Mainframe to own its network", level -> "running " + mainframe(ctx, level).isRunning())
                .thenServer(0, level -> NetworkNames.name(level.getServer(), mainframe(ctx, level).networkUuid(),
                        "Iron Network"))
                .then(SETTLE, () -> DesktopScreen.requestOpen(NetworkManagerApp.TITLE))
                .thenWaitUntil(() -> manager(ctx) != null, SCREEN_WAIT, "the Network Manager to open")
                .then(SETTLE * 4, () -> ctx.clickDesktop(manager(ctx).tabPoint("addressing")))
                .thenWaitUntil(() -> manager(ctx).addressingReady(), SCREEN_WAIT, "the Addressing tab")
                .then(0, () -> manager(ctx).addressingCertificates())
                .thenWaitUntil(() -> manager(ctx).certificatesPartCenter("authority") != null, SCREEN_WAIT,
                        "the page's buttons")
                .thenScreenshot(PAGE_WAIT, "certificates-no-authority")
                .then(SETTLE, () -> ctx.clickDesktop(manager(ctx).certificatesPartCenter("authority")))
                .then(SETTLE, () -> ctx.clickDesktop(manager(ctx).certificatesPartCenter("picker")))
                .thenWaitUntil(() -> !manager(ctx).certificateServers().isEmpty() && manager(ctx)
                        .certificateServerPoint(manager(ctx).certificateServers().getFirst()) != null, SCREEN_WAIT,
                        "the servers to be listed", () -> "servers " + manager(ctx).certificateServers())
                .then(SETTLE, () -> ctx.clickDesktop(manager(ctx).certificateServerPoint(
                        manager(ctx).certificateServers().getFirst())))
                .then(SETTLE, () -> ctx.clickDesktop(manager(ctx).certificatesPartCenter("setUp")))
                .thenWaitUntil(() -> manager(ctx).certificateAuthority().equals("Iron Network Root CA"), SCREEN_WAIT,
                        "the authority to be set up", () -> "authority '" + manager(ctx).certificateAuthority() + "'")
                .then(SETTLE, () -> ctx.clickDesktop(manager(ctx).certificatesPartCenter("issue")))
                .then(SETTLE, () -> ctx.type("board.ironnetwork.com"))
                .then(SETTLE, () -> ctx.clickDesktop(manager(ctx).certificatesPartCenter("also")))
                .then(SETTLE, () -> ctx.type("board.iron.fed"))
                .thenScreenshot(PAGE_WAIT, "certificates-issue")
                .then(SETTLE, () -> ctx.clickDesktop(manager(ctx).certificatesPartCenter("issueOk")))
                .thenWaitUntil(() -> manager(ctx).certificates().equals(List.of("board.ironnetwork.com -1 valid")),
                        SCREEN_WAIT, "a certificate with no limit to be issued",
                        () -> "certificates " + manager(ctx).certificates())
                .then(SETTLE, () -> issue(ctx, "mirror.ironnetwork.com"))
                .then(SETTLE, () -> ctx.clickDesktop(manager(ctx).certificateValidityPoint(0)))
                .then(SETTLE, () -> ctx.clickDesktop(manager(ctx).certificatesPartCenter("issueOk")))
                // The dialog stays until the server says the certificate was issued, so a refusal is said in it.
                .thenWaitUntil(() -> !manager(ctx).modalActive(), SCREEN_WAIT,
                        "the dialog to close once the certificate is issued")
                .then(SETTLE, () -> issue(ctx, "shop.ironnetwork.com"))
                .then(SETTLE, () -> ctx.clickDesktop(manager(ctx).certificateValidityPoint(0)))
                .then(SETTLE, () -> ctx.clickDesktop(manager(ctx).certificatesPartCenter("issueOk")))
                .thenWaitUntil(() -> manager(ctx).certificates().size() == 3, SCREEN_WAIT,
                        "two certificates for 90 days to be issued",
                        () -> "certificates " + manager(ctx).certificates())
                .then(SETTLE, () -> ctx.clickDesktop(manager(ctx).certificatePoint(2)))
                .then(SETTLE, () -> ctx.clickDesktop(manager(ctx).certificatesPartCenter("revoke")))
                .thenWaitUntil(() -> manager(ctx).certificates().get(2).endsWith(" revoked"), SCREEN_WAIT,
                        "the picked certificate to be revoked", () -> "certificates " + manager(ctx).certificates())
                .thenServer(0, level -> level.getServer().overworld().setDayTime(
                        level.getServer().overworld().getDayTime() + DAYS_ON * TICKS_PER_DAY))
                .thenWaitUntil(() -> manager(ctx).certificates().get(1).endsWith(" expired"), SCREEN_WAIT,
                        "the second to have expired ninety-one days on",
                        () -> "certificates " + manager(ctx).certificates())
                .thenAssert(0, () -> manager(ctx).certificates().getFirst().endsWith(" valid"),
                        "a certificate with no limit never expires")
                .then(SETTLE, () -> ctx.clickDesktop(manager(ctx).certificatePoint(1)))
                .thenScreenshot(PAGE_WAIT, "certificates")
                .then(SETTLE, () -> ctx.clickDesktop(manager(ctx).certificatesPartCenter("renew")))
                .thenWaitUntil(() -> manager(ctx).certificates().stream().filter(c -> c.endsWith(" valid")).count()
                        == 2, SCREEN_WAIT, "the expired one to be valid again once renewed",
                        () -> "certificates " + manager(ctx).certificates())
                .then(SETTLE, () -> ctx.clickDesktop(manager(ctx).certificatesPartCenter("authority")))
                .thenWaitUntil(() -> manager(ctx).addressingNotice().equals(
                        "The root certificate was saved on this computer as C:\\iron-network-root-ca.crt."),
                        SCREEN_WAIT, "the root certificate to be exported saying where",
                        () -> "notice '" + manager(ctx).addressingNotice() + "'")
                .thenAssert(0, () -> manager(ctx).networkLine().contains("certificate authority on"),
                        "the window's line names the server the authority runs on");
    }

    /* Opens the Issue a certificate dialog and types {@code name} in its first field, which has the keyboard. */
    private static void issue(final ClientTestContext ctx, final String name) {
        ctx.clickDesktop(manager(ctx).certificatesPartCenter("issue"));
        ctx.type(name);
    }

    /* Clicks the Port forwarding page's field {@code part} and types {@code text} into it. */
    private static void typeInto(final ClientTestContext ctx, final String part, final String text) {
        ctx.clickDesktop(manager(ctx).portsPartCenter(part));
        ctx.type(text);
    }

    /** A Frames XP Mainframe brought up at its desktop on a monitor. */
    private static ClientTestContext mainframeDesktop(final ClientTestContext ctx) {
        return ctx.thenBuild(0, world -> {
                    world.setBlock(COMPUTER, ComputingModule.MAINFRAME.get());
                    final MainframeBlockEntity machine = world.blockEntity(COMPUTER, MainframeBlockEntity.class);
                    final ItemStackHandler inv = machine.getInventory();
                    inv.setStackInSlot(MainframeBlockEntity.MOTHERBOARD_SLOT,
                            new ItemStack(ComputingModule.MOTHERBOARD_MTX_S_2011.get()));
                    inv.setStackInSlot(MainframeBlockEntity.CPU_SLOTS_START,
                            new ItemStack(ComputingModule.CPU_SERVO_2620.get()));
                    inv.setStackInSlot(MainframeBlockEntity.RAM_SLOTS_START,
                            new ItemStack(ComputingModule.RAM_DDR3_8192.get()));
                    inv.setStackInSlot(MainframeBlockEntity.PSU_SLOT, new ItemStack(ComputingModule.PSU_650G.get()));
                    // A graphics card gives the machine peripheral ports, which is what the monitor links to.
                    inv.setStackInSlot(MainframeBlockEntity.GPU_SLOTS_START,
                            new ItemStack(ComputingModule.GPU_HD_7970.get()));
                    inv.setStackInSlot(MainframeBlockEntity.DISK_SLOTS_START,
                            new ItemStack(ComputingModule.disk(StorageTier.SSD, DiskSize.GB_500)));
                    machine.installOs(FRAMES_XP);
                    machine.togglePower();
                    world.placeMonitor(MONITOR, Direction.EAST);
                    // An access point on the network down a router, so the Wireless tab has a row to show.
                    world.setBlock(COMPUTER.west(), ComputingModule.HBW_CABLE);
                    world.setBlock(COMPUTER.west(2), ComputingModule.PERSONAL_ROUTER.get());
                    world.setBlock(COMPUTER.west(3), ComputingModule.ETHERNET_CABLE);
                    world.setBlock(COMPUTER.west(4), ComputingModule.TRANSITION_ACCESS_POINT.get().defaultBlockState()
                            .setValue(HorizontalDirectionalBlock.FACING, Direction.WEST)
                            .setValue(AccessPointBlock.MOUNT, AccessPointMount.DESK));
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT);
    }

    private static MainframeBlockEntity mainframe(final ClientTestContext ctx, final ServerLevel level) {
        return TestWorldBuilder.at(level, ctx.origin()).blockEntity(COMPUTER, MainframeBlockEntity.class);
    }

    private static boolean typedWifiSet(final ClientTestContext ctx, final ServerLevel level) {
        final NetworkWifi.Wifi wifi = wifi(ctx, level);
        return WIFI_NAME.equals(wifi.name()) && WIFI_PASSWORD.equals(wifi.password());
    }

    private static NetworkWifi.Wifi wifi(final ClientTestContext ctx, final ServerLevel level) {
        return NetworkWifi.of(level.getServer(), mainframe(ctx, level).networkUuid());
    }

    @Nullable
    private static NetworkManagerApp manager(final ClientTestContext ctx) {
        final DesktopScreen desktop = ctx.openScreen(DesktopScreen.class);
        final DesktopWindow window = desktop == null ? null : desktop.windowFor(NetworkManagerApp.TITLE);
        return window != null && window.app() instanceof NetworkManagerApp app ? app : null;
    }
}
