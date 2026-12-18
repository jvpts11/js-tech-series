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
import dev.jstech.computers.internet.Addresses;
import dev.jstech.computers.internet.GoneNetworks;
import dev.jstech.computers.internet.Ipv4;
import dev.jstech.computers.internet.MachineAddresses;
import dev.jstech.computers.internet.NetworkDns;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.MinecraftServer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static dev.jstech.tests.testkit.computers.NetworkFixtures.placeRunningMainframe;
import static dev.jstech.tests.testkit.computers.NetworkFixtures.placeRunningPC;

/**
 * Every computer's address (computers/docs/design/internet.md): the Mainframe as the network's DHCP server, a lease
 * for each machine that joins, a fixed address refused when another machine holds it, the public IPv4 the server
 * hands a network, and all of it going back to the server when the network is gone.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class AddressesGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 10;

    private AddressesGameTests() {
    }

    @GameTest(template = ARENA)
    public static void joining_leasesTheFirstFreeAddressAndTheMainframeHoldsTheSecond(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = placeRunningMainframe(helper, new BlockPos(1, 2, 2));
        TestCables.lay(helper, new BlockPos(2, 2, 2), ComputingModule.HBW_CABLE);
        helper.setBlock(new BlockPos(3, 2, 2), ComputingModule.PERSONAL_ROUTER.get());
        TestCables.lay(helper, new BlockPos(4, 2, 2), ComputingModule.ETHERNET_CABLE);
        final PersonalComputerBlockEntity pc = placeRunningPC(helper, new BlockPos(5, 2, 2));
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final MinecraftServer server = helper.getLevel().getServer();
                    helper.assertTrue(pc.networkUuid() != null, "the PC joins the Mainframe's network");
                    final NetworkUuid network = pc.networkUuid();
                    final Ipv4 base = AddressPlan.privateBase(network.value());
                    final MachineAddresses.Address own = MachineAddresses.of(server, mainframe).orElseThrow();
                    helper.assertTrue(own.ipv4().equals(AddressPlan.host(base, AddressPlan.MAINFRAME)),
                            "the Mainframe holds the range's second address; got " + own.ipv4());
                    final MachineAddresses.Address leased = MachineAddresses.of(server, pc).orElseThrow();
                    helper.assertTrue(leased.ipv4().equals(AddressPlan.host(base, AddressPlan.FIRST_LEASE)),
                            "the PC is leased the first free address; got " + leased.ipv4());
                    helper.assertFalse(leased.fixed(), "a leased address is not a fixed one");
                    helper.assertTrue(leased.ipv6().startsWith("2001:db8:"),
                            "a system that knows IPv6 makes a global address; got " + leased.ipv6());
                    helper.assertTrue(MachineAddresses.of(server, pc).orElseThrow().ipv4().equals(leased.ipv4()),
                            "asking again keeps the same lease");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void fixing_refusesAnAddressAnotherMachineHolds(final GameTestHelper helper) {
        final MinecraftServer server = helper.getLevel().getServer();
        final NetworkUuid network = new NetworkUuid(UUID.randomUUID());
        final NodeUuid server1 = new NodeUuid(UUID.randomUUID());
        final NodeUuid desk = new NodeUuid(UUID.randomUUID());
        final int held = Addresses.lease(server, network, server1);
        helper.assertTrue(Addresses.fix(server, network, desk, held).refused(),
                "a fixed address another machine holds is refused");
        helper.assertFalse(Addresses.fix(server, network, desk, held + 40).refused(), "a free one is taken");
        helper.assertTrue(Addresses.lease(server, network, desk) == held + 40,
                "the machine keeps its fixed address");
        Addresses.forget(server, network);
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void publicAddress_isHandedOnceAndFreedWhenTheNetworkIsGone(final GameTestHelper helper) {
        final MinecraftServer server = helper.getLevel().getServer();
        final NetworkUuid network = new NetworkUuid(UUID.randomUUID());
        helper.assertTrue(Addresses.publicOf(server, network).isEmpty(), "no public address before a gateway");
        final Ipv4 first = Addresses.handPublic(server, network);
        helper.assertTrue(Addresses.handPublic(server, network).equals(first),
                "a second gateway shares the address the network was handed");
        final NetworkUuid other = new NetworkUuid(UUID.randomUUID());
        helper.assertFalse(Addresses.handPublic(server, other).equals(first),
                "another network is handed another address");
        GoneNetworks.forget(helper.getLevel(), network);
        helper.assertTrue(Addresses.publicOf(server, network).isEmpty(), "a network that is gone gives it back");
        Addresses.forget(server, other);
        helper.succeed();
    }

    /**
     * A server in a rack is a computer of its own on the network: its own hostname, srv- and six of its node, its own
     * lease, and a name in the network's DNS.
     */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void rackServer_holdsItsOwnHostnameAddressAndDnsName(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork built = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(built.cc().networkUuid() != null
                        && NetworkHosts.on(helper.getLevel(), built.cc().networkUuid()).stream()
                                .anyMatch(host -> host.slot() >= 0), "the rack's server joins the network"))
                .thenExecute(() -> {
                    final NetworkUuid network = built.cc().networkUuid();
                    final NetworkHosts.Host server = NetworkHosts.on(helper.getLevel(), network).stream()
                            .filter(host -> host.slot() >= 0).findFirst().orElseThrow();
                    helper.assertTrue(server.hostname().startsWith("srv-"),
                            "a server's own hostname is srv- and six of its node; got " + server.hostname());
                    final MachineAddresses.Address address = server.address(helper.getLevel(), network);
                    helper.assertTrue(AddressPlan.leasable(address.host()),
                            "the server is leased an address of its own; got " + address.ipv4());
                    helper.assertTrue(NetworkDns.view(helper.getLevel(), network).hosts().containsKey(
                            server.hostname()), "and the network's DNS answers for it");
                })
                .thenSucceed();
    }
}
