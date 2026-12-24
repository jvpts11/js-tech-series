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
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.blockentity.WanGatewayBlockEntity;
import dev.jstech.computers.internet.Domains;
import dev.jstech.computers.internet.NetworkDns;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.remote.RemoteConnect;
import dev.jstech.computers.remote.RemoteSessions;
import dev.jstech.computers.wan.WanMode;
import dev.jstech.core.jstechseries.network.FailoverRole;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.TestPhones;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static dev.jstech.tests.testkit.computers.WanFixtures.FAR_PORT;
import static dev.jstech.tests.testkit.computers.WanFixtures.NEAR_MAINFRAME;
import static dev.jstech.tests.testkit.computers.WanFixtures.NEAR_PORT;
import static dev.jstech.tests.testkit.computers.WanFixtures.farGateway;
import static dev.jstech.tests.testkit.computers.WanFixtures.farMainframe;
import static dev.jstech.tests.testkit.computers.WanFixtures.farRack;
import static dev.jstech.tests.testkit.computers.WanFixtures.line;
import static dev.jstech.tests.testkit.computers.WanFixtures.nearGateway;
import static dev.jstech.tests.testkit.computers.WanFixtures.nearMainframe;

/**
 * Where one network ends and another begins (computers/docs/design/network.md, computers/docs/design/internet.md): a
 * federation stays one while a standby takes a fallen Mainframe's network over and while a Mainframe is switched off,
 * no network gives itself the domain another has by its name, and a computer of another dimension is not mistaken for
 * the one that stands at its place in this one.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class NetworkBordersGameTests {

    private static final String ARENA = "empty";
    private static final String WAN_ARENA = "wan";
    /* The near place's second Mainframe, on a cable over the backbone's: the two reach each other without the first. */
    private static final BlockPos STANDBY = NEAR_MAINFRAME.above();
    private static final BlockPos STANDBY_CABLE = STANDBY.west();
    /* Longer than a standby waits before it takes a network over, and than a gateway bears a line reading otherwise. */
    private static final int A_WHILE = 120;
    private static final int SETTLE = 20;
    private static final int NETHER_Y = 100;

    private NetworkBordersGameTests() {
    }

    @GameTest(template = WAN_ARENA, timeoutTicks = 500)
    public static void standbyTakingANetworkOver_keepsItFederated(final GameTestHelper helper) {
        final MainframeBlockEntity near = nearMainframe(helper);
        final WanGatewayBlockEntity nearGateway = nearGateway(helper);
        TestCables.lay(helper, STANDBY_CABLE, ComputingModule.HBW_CABLE);
        final MainframeBlockEntity standby = TestWorldBuilder.forGameTest(helper).placeMainframeWithSystem(STANDBY,
                TestWorldBuilder.NETWORK_OS);
        standby.toggleFailover();
        final MainframeBlockEntity far = farMainframe(helper);
        final WanGatewayBlockEntity farGateway = farGateway(helper);
        line(helper);
        final NetworkUuid[] own = new NetworkUuid[2];
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(federated(nearGateway, farGateway)
                        && near.networkUuid() != null && near.networkUuid().equals(standby.networkUuid())
                        && standby.failoverRole() == FailoverRole.PASSIVE, "federated, the standby standing by"))
                .thenExecute(() -> {
                    own[0] = near.networkUuid();
                    own[1] = far.networkUuid();
                    helper.setBlock(NEAR_MAINFRAME, Blocks.AIR);
                })
                .thenExecuteFor(A_WHILE, () -> helper.assertTrue(federated(nearGateway, farGateway),
                        "the line stays a federation while the network changes hands"))
                .thenWaitUntil(() -> helper.assertTrue(standby.failoverRole() == FailoverRole.ACTIVE
                        && own[0].equals(standby.networkUuid()), "the standby runs the same network"))
                .thenIdle(A_WHILE)
                .thenExecute(() -> helper.assertTrue(federated(nearGateway, farGateway)
                        && own[1].equals(far.networkUuid()),
                        "and goes on federated with the other, which is as it was"))
                .thenSucceed();
    }

    @GameTest(template = WAN_ARENA, timeoutTicks = 500)
    public static void mainframeSwitchedOff_leavesItsServersToNobody(final GameTestHelper helper) {
        final MainframeBlockEntity near = nearMainframe(helper);
        final WanGatewayBlockEntity nearGateway = nearGateway(helper);
        final MainframeBlockEntity far = farMainframe(helper);
        final WanGatewayBlockEntity farGateway = farGateway(helper);
        final ServerRackBlockEntity rack = farRack(helper);
        line(helper);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(federated(nearGateway, farGateway)
                        && far.networkUuid() != null && far.networkUuid().equals(rack.networkUuid()),
                        "federated, the rack on the far network"))
                .thenExecute(() -> far.setPowered(false))
                .thenIdle(A_WHILE)
                .thenExecute(() -> {
                    helper.assertTrue(federated(nearGateway, farGateway), "off, the far network is still another's");
                    helper.assertFalse(near.networkUuid() == null || near.networkUuid().equals(rack.networkUuid()),
                            "and its rack is not on the near one");
                    helper.assertTrue(NetworkSystem.get(helper.getLevel()).serversOf(near.networkUuid()).isEmpty(),
                            "which serves itself of none of its servers");
                    far.setPowered(true);
                })
                .thenWaitUntil(() -> helper.assertTrue(far.networkUuid() != null
                        && far.networkUuid().equals(rack.networkUuid()), "on again, it has its rack as before"))
                .thenIdle(SETTLE)
                .thenExecute(() -> helper.assertTrue(federated(nearGateway, farGateway), "and is federated still"))
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void ownDomain_isNeverTheOneAnotherNetworkHasByItsName(final GameTestHelper helper) {
        final MinecraftServer server = helper.getLevel().getServer();
        final NetworkUuid named = new NetworkUuid(UUID.randomUUID());
        final NetworkUuid other = new NetworkUuid(UUID.randomUUID());
        NetworkNames.name(server, named, "Mesa Works " + named.asString().substring(0, 6));
        final String domain = NetworkDns.zone(server, named);
        helper.assertTrue(domain.startsWith("mesa-works-"), "a network's name is its domain: " + domain);
        helper.assertTrue(Domains.add(server, other, domain, false).isPresent(),
                "another network cannot give itself that domain");
        helper.assertTrue(Domains.of(server, other).isEmpty(), "and holds nothing of it");
        helper.assertTrue(Domains.add(server, named, domain, false).isEmpty(), "the network it is may");
        helper.assertTrue(Domains.add(server, other, domain.replace(".com", ".org"), false).isEmpty(),
                "and any other ending is anybody's");
        Domains.forget(server, named);
        Domains.forget(server, other);
        NetworkNames.forget(server, named);
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void remoteSession_reachesNoComputerOfAnotherDimension(final GameTestHelper helper) {
        final ServerLevel nether = helper.getLevel().getServer().getLevel(Level.NETHER);
        helper.assertTrue(nether != null, "the server has a Nether");
        final BlockPos here = helper.absolutePos(BlockPos.ZERO);
        final BlockPos at = new BlockPos(here.getX(), NETHER_Y, here.getZ());
        nether.setBlockAndUpdate(at, ComputingModule.PERSONAL_COMPUTER.get().defaultBlockState());
        final ServerPlayer player = TestPhones.player(helper, "far-screen");
        try {
            final PersonalComputerBlockEntity far = (PersonalComputerBlockEntity) nether.getBlockEntity(at);
            helper.assertTrue(far != null, "a computer stands in the Nether");
            final NetworkHosts.Host host = new NetworkHosts.Host(far, -1, far.nodeUuid(), "", "nether-pc",
                    far.console(), null, 0, true, null);
            final RemoteConnect.Outcome outcome = RemoteConnect.fromGlasses(helper.getLevel(), player,
                    new NetworkUuid(UUID.randomUUID()), host);
            helper.assertTrue(outcome.refusal() != null && outcome.refusal().english().contains("another dimension"),
                    "its screen is refused, not another's shown for it; got " + outcome.refusal());
            helper.assertTrue(RemoteSessions.of(player.getUUID()).isEmpty(), "and no session starts");
        } finally {
            nether.removeBlock(at, false);
        }
        helper.succeed();
    }

    private static boolean federated(final WanGatewayBlockEntity near, final WanGatewayBlockEntity far) {
        return near.links().mode(NEAR_PORT) == WanMode.FEDERATION && far.links().mode(FAR_PORT) == WanMode.FEDERATION;
    }
}
