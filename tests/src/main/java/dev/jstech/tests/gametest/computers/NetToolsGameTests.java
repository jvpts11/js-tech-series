/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.internet.AddressPlan;
import dev.jstech.computers.internet.DnsRecord;
import dev.jstech.computers.internet.Domains;
import dev.jstech.computers.internet.HostIdentities;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.Ipv4;
import dev.jstech.computers.internet.MachineAddresses;
import dev.jstech.computers.internet.NetworkDns;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.internet.PortProtocol;
import dev.jstech.computers.internet.PortRoutes;
import dev.jstech.computers.os.virt.VirtualHosts;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.TerminalAt;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static dev.jstech.tests.testkit.computers.NetworkFixtures.faceRearTowardCable;
import static dev.jstech.tests.testkit.computers.NetworkFixtures.placeRunningMainframe;

/**
 * The network tools on a real network (computers/docs/design/internet.md): a hostname set at the prompt, ip and
 * ipconfig showing the lease, ping answered by name and refused for a name nobody holds, nslookup and dig through
 * a domain the network gave itself, and two computers with one hostname found as DNS's conflict.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class NetToolsGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 10;
    private static final ResourceLocation UBUNTU = ResourceLocation.fromNamespaceAndPath("jsc", "ubuntu");
    private static final ResourceLocation FRAMES_10 = ResourceLocation.fromNamespaceAndPath("jsc", "frames_10");
    private static final ResourceLocation FREEBSD = ResourceLocation.fromNamespaceAndPath("jsc", "freebsd");
    private static final ResourceLocation SOLARIX = ResourceLocation.fromNamespaceAndPath("jsc", "solarix_10");

    private NetToolsGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void linuxTools_showTheLeaseAndReachTheMainframeByName(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = placeRunningMainframe(helper, new BlockPos(1, 2, 2));
        final PersonalComputerBlockEntity pc = wired(helper, UBUNTU, new BlockPos(5, 2, 2));
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final TerminalAt term = new TerminalAt(pc, helper.getLevel());
                    final String address = MachineAddresses.of(server(helper), pc).orElseThrow().ipv4().toString();
                    final String ip = term.type("ip addr");
                    helper.assertTrue(ip.contains("inet " + address + "/16"), "ip addr shows the lease; got " + ip);
                    helper.assertTrue(term.type("ip route").contains("default via "), "and ip route the gateway");
                    term.type("hostname desk");
                    helper.assertTrue("desk".equals(pc.hostname()), "hostname NAME sets the hostname; got "
                            + pc.hostname());
                    helper.assertTrue(term.type("hostname Bad_Name").contains("a hostname is"),
                            "a name that is not a hostname is refused");
                    final String pinged = term.type("ping " + mainframe.hostname());
                    helper.assertTrue(pinged.contains("64 bytes from " + mainframe.hostname() + ".")
                                    && pinged.contains("0% packet loss"),
                            "the Mainframe answers by its hostname; got " + pinged);
                    helper.assertTrue(term.type("ping nobody-here").contains("Name or service not known"),
                            "a name nobody holds is not found");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void dnsTools_followAnOwnDomainToTheComputer(final GameTestHelper helper) {
        placeRunningMainframe(helper, new BlockPos(1, 2, 2));
        final PersonalComputerBlockEntity pc = wired(helper, UBUNTU, new BlockPos(5, 2, 2));
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final MinecraftServer server = server(helper);
                    helper.assertTrue(pc.networkUuid() != null, "the PC is on the network");
                    final String address = MachineAddresses.of(server, pc).orElseThrow().ipv4().toString();
                    helper.assertTrue(Domains.add(server, pc.networkUuid(), "oresnetwork.test", true).isEmpty(),
                            "a network gives itself a domain");
                    helper.assertTrue(Domains.setName(server, pc.networkUuid(), "oresnetwork.test",
                            new DnsRecord("www", DnsRecord.Type.CNAME, pc.hostname())).isEmpty(),
                            "and names www in it");
                    final TerminalAt term = new TerminalAt(pc, helper.getLevel());
                    final String looked = term.type("nslookup www.oresnetwork.test");
                    helper.assertTrue(looked.contains("Address:  " + address) && looked.contains("Aliases:"),
                            "nslookup follows the CNAME to the computer; got " + looked);
                    final String dug = term.type("dig www.oresnetwork.test");
                    helper.assertTrue(dug.contains("CNAME") && dug.contains("IN\tA\t" + address),
                            "dig prints the CNAME and the address; got " + dug);
                    Domains.forget(server, pc.networkUuid());
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void framesTools_answerInFramesWords(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = placeRunningMainframe(helper, new BlockPos(1, 2, 2));
        final PersonalComputerBlockEntity pc = wired(helper, FRAMES_10, new BlockPos(5, 2, 2));
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final TerminalAt term = new TerminalAt(pc, helper.getLevel());
                    final String ipconfig = term.type("ipconfig");
                    helper.assertTrue(ipconfig.contains("IPv4 Address") && ipconfig.contains("Default Gateway"),
                            "ipconfig shows the adapter; got " + ipconfig);
                    final String mainframeAddress = AddressPlan.host(AddressPlan.privateBase(
                            pc.networkUuid().value()), AddressPlan.MAINFRAME).toString();
                    final String pinged = term.type("ping " + mainframeAddress);
                    helper.assertTrue(pinged.contains("Reply from " + mainframeAddress),
                            "the Mainframe answers at its address; got " + pinged);
                    helper.assertTrue(term.type("ping nobody-here").contains("could not find host"),
                            "a name nobody holds is not found, in Frames' words");
                    helper.assertTrue(term.type("tracert " + mainframe.hostname()).contains("Trace complete."),
                            "tracert walks to the Mainframe");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void bsdAndSolarixIfconfig_showTheAddressesTheNetworkGave(final GameTestHelper helper) {
        placeRunningMainframe(helper, new BlockPos(1, 2, 2));
        final PersonalComputerBlockEntity bsd = wired(helper, FREEBSD, new BlockPos(5, 2, 2));
        final PersonalComputerBlockEntity solarix = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(new BlockPos(4, 2, 3), SOLARIX);
        faceRearTowardCable(helper, new BlockPos(4, 2, 3));
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final String bsdAddress = MachineAddresses.of(server(helper), bsd).orElseThrow().ipv4().toString();
                    final String shown = new TerminalAt(bsd, helper.getLevel()).type("ifconfig");
                    helper.assertTrue(shown.contains("inet " + bsdAddress + " netmask 0xffff0000"),
                            "FreeBSD's ifconfig shows the lease on its card; got " + shown);
                    final String solarisAddress = MachineAddresses.of(server(helper), solarix).orElseThrow().ipv4()
                            .toString();
                    final String all = new TerminalAt(solarix, helper.getLevel()).type("ifconfig -a");
                    helper.assertTrue(all.contains("e1000g0:") && all.contains("inet " + solarisAddress
                            + " netmask ffff0000"), "Solarix's ifconfig -a shows it on e1000g0; got " + all);
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void sharedHostname_isFoundAsAConflict(final GameTestHelper helper) {
        placeRunningMainframe(helper, new BlockPos(1, 2, 2));
        final PersonalComputerBlockEntity first = wired(helper, UBUNTU, new BlockPos(5, 2, 2));
        // The second beside the first's cable, its back turned to it.
        final PersonalComputerBlockEntity second = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(new BlockPos(4, 2, 3), UBUNTU);
        faceRearTowardCable(helper, new BlockPos(4, 2, 3));
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(first.networkUuid() != null && first.networkUuid().equals(second.networkUuid()),
                            "both computers are on the network");
                    helper.assertTrue(NetworkDns.duplicates(helper.getLevel(), first.networkUuid()).isEmpty(),
                            "two automatic hostnames never clash");
                    // Set at each prompt, so the second one also tells both desktops of the clash.
                    new TerminalAt(first, helper.getLevel()).type("hostname srv-web");
                    new TerminalAt(second, helper.getLevel()).type("hostname srv-web");
                    helper.assertTrue("srv-web".equals(second.console().chosenHostname()),
                            "hostname sets the name at the prompt; got " + second.console().chosenHostname());
                    helper.assertTrue(NetworkDns.duplicates(helper.getLevel(), first.networkUuid())
                            .contains("srv-web"), "one hostname on two computers is DNS's conflict");
                })
                .thenSucceed();
    }

    /**
     * The index a message's way is found by finds a computer by its node, hostname and address as walking the network
     * does, and is built again only when something changes: kept while nothing does, built again as a computer joins,
     * takes another hostname or leaves. A hostname two computers share is left to DNS, which answers them in turn.
     */
    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void hostIndex_isBuiltAgainOnlyWhenAComputerComesChangesOrGoes(final GameTestHelper helper) {
        placeRunningMainframe(helper, new BlockPos(1, 2, 2));
        final PersonalComputerBlockEntity first = wired(helper, UBUNTU, new BlockPos(5, 2, 2));
        final BlockPos secondAt = new BlockPos(4, 2, 3);
        final HostIndex.Index[] seen = new HostIndex.Index[1];
        final PersonalComputerBlockEntity[] second = new PersonalComputerBlockEntity[1];
        final long[] stamps = new long[2];
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final ServerLevel level = helper.getLevel();
                    final NetworkUuid network = first.networkUuid();
                    seen[0] = HostIndex.of(level, network);
                    stamps[0] = NetworkSystem.get(level).rosterOf(network);
                    stamps[1] = HostIdentities.of(network);
                    for (final NetworkHosts.Host walked : NetworkHosts.on(level, network)) {
                        final Ipv4 address = walked.address(level, network).ipv4();
                        helper.assertTrue(seen[0].byNode().get(walked.node()) != null
                                        && seen[0].byHostname().get(walked.hostname()) != null
                                        && seen[0].byIpv4().get(address) != null
                                        && seen[0].byIpv4().get(address).node().equals(walked.node()),
                                "the index finds " + walked.hostname() + " as the walk does");
                    }
                })
                .thenExecuteAfter(5, () -> {
                    final ServerLevel level = helper.getLevel();
                    final NetworkUuid network = first.networkUuid();
                    // Every machine re-registers every tick: that is no computer coming or going.
                    helper.assertValueEqual(NetworkSystem.get(level).rosterOf(network), stamps[0],
                            "with no computer coming or going, ticks later its roster stamp");
                    // Other tests change their own computers' hostnames meanwhile; this network's stamp stays.
                    helper.assertValueEqual(HostIdentities.of(network), stamps[1],
                            "with no computer of it renamed, its identity stamp");
                    helper.assertTrue(HostIndex.of(level, network) == seen[0]
                                    && HostIndex.hostsOf(level, network) == seen[0].hosts(),
                            "with nothing changed, ticks later it is the same index, and its list is the one shown");
                })
                .thenExecute(() -> {
                    second[0] = TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(secondAt, UBUNTU);
                    faceRearTowardCable(helper, secondAt);
                })
                .thenWaitUntil(() -> helper.assertTrue(first.networkUuid().equals(second[0].networkUuid()),
                        "the second computer joins the network"))
                .thenExecute(() -> {
                    final ServerLevel level = helper.getLevel();
                    final NetworkUuid network = first.networkUuid();
                    final HostIndex.Index joined = HostIndex.of(level, network);
                    helper.assertTrue(joined != seen[0] && joined.byNode().containsKey(second[0].nodeUuid()),
                            "a computer joining builds it again, with the computer in it");
                    seen[0] = joined;
                    helper.assertTrue(route(level, network, first, second[0].hostname()) != null
                                    && route(level, network, first, second[0].hostname()).host().node()
                                    .equals(second[0].nodeUuid()), "and its hostname finds it");
                    second[0].console().setChosenHostname("web2");
                    final HostIndex.Index renamed = HostIndex.of(level, network);
                    helper.assertTrue(renamed != seen[0] && renamed.byHostname().containsKey("web2"),
                            "a hostname taken builds it again, with the new name");
                    first.console().setChosenHostname("web2");
                    helper.assertTrue(HostIndex.of(level, network).shared().contains("web2")
                                    && NetworkDns.duplicates(level, network).contains("web2"),
                            "two computers holding one name is in it, the conflict DNS reports");
                    helper.assertTrue(route(level, network, first, "web2") != null,
                            "and DNS answers the shared name with one of them");
                    first.console().setChosenHostname("");
                    seen[0] = HostIndex.of(level, network);
                    helper.setBlock(secondAt, Blocks.AIR);
                })
                .thenExecuteAfter(2, () -> {
                    final ServerLevel level = helper.getLevel();
                    final NetworkUuid network = first.networkUuid();
                    helper.assertTrue(HostIndex.of(level, network) != seen[0]
                                    && HostIndex.nodeOf(level, network, second[0].nodeUuid()).isEmpty()
                                    && route(level, network, first, "web2") == null,
                            "a computer leaving builds it again, and its name finds nothing");
                })
                .thenSucceed();
    }

    /**
     * A virtual machine a computer runs is a computer of the network: a lease of its own, its name as its hostname,
     * described as the machine's guest, and the network's DNS answers for it; stopped, it is gone from the network.
     */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void runningGuest_isAComputerOfTheNetworkWithItsOwnAddress(final GameTestHelper helper) {
        placeRunningMainframe(helper, new BlockPos(1, 2, 2));
        final PersonalComputerBlockEntity pc = wired(helper, UBUNTU, new BlockPos(5, 2, 2));
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(VirtualHosts.create(pc, "web1", "jsc:debian", 1, 512).ok()
                            && VirtualHosts.start(pc, "web1", helper.getLevel().getGameTime()).ok(),
                            "the computer makes and starts a virtual machine");
                    final NetworkHosts.Host guest = HostIndex.hostnameOf(helper.getLevel(), pc.networkUuid(), "web1")
                            .orElse(null);
                    helper.assertTrue(guest != null && guest.description().equals("guest of " + pc.hostname()),
                            "the running guest is a computer of the network, the machine's guest");
                    final String guestAddress = guest.address(helper.getLevel(), pc.networkUuid()).ipv4().toString();
                    final String hostAddress = MachineAddresses.of(server(helper), pc).orElseThrow().ipv4()
                            .toString();
                    helper.assertTrue(!guestAddress.equals(hostAddress), "with an address of its own; both "
                            + guestAddress);
                    final String looked = new TerminalAt(pc, helper.getLevel()).type("nslookup web1");
                    helper.assertTrue(looked.contains(guestAddress), "the network's DNS answers for it; got "
                            + looked);
                    VirtualHosts.stop(pc, "web1");
                    helper.assertTrue(HostIndex.hostsOf(helper.getLevel(), pc.networkUuid()).stream()
                                    .noneMatch(host -> host.hostname().equals("web1")),
                            "stopped, it is no computer of the network");
                })
                .thenSucceed();
    }

    /* A computer of {@code os} at {@code pos}, cabled to the Mainframe at (1, 2, 2) through a router. */
    private static PersonalComputerBlockEntity wired(final GameTestHelper helper, final ResourceLocation os,
                                                     final BlockPos pos) {
        TestCables.lay(helper, new BlockPos(2, 2, 2), ComputingModule.HBW_CABLE);
        helper.setBlock(new BlockPos(3, 2, 2), ComputingModule.PERSONAL_ROUTER.get());
        TestCables.lay(helper, new BlockPos(4, 2, 2), ComputingModule.ETHERNET_CABLE);
        return TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(pos, os);
    }

    private static MinecraftServer server(final GameTestHelper helper) {
        return helper.getLevel().getServer();
    }

    /* The way from {@code from} to port 7000 of {@code target} on {@code network}, or null when there is none. */
    private static PortRoutes.Route route(final ServerLevel level, final NetworkUuid network,
                                          final PersonalComputerBlockEntity from, final String target) {
        final NetworkHosts.Host sender = HostIndex.nodeOf(level, network, from.nodeUuid()).orElseThrow();
        return PortRoutes.route(level, network, sender, false, target, 7000, PortProtocol.TCP).route();
    }
}
