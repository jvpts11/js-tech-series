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
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.blockentity.WanGatewayBlockEntity;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.integration.IntegrationBlocks;
import dev.jstech.computers.operation.payload.wan.BorderLinkStatePayload;
import dev.jstech.computers.operation.payload.wan.FederationPayloads;
import dev.jstech.computers.operation.payload.wan.FederationStatePayload;
import dev.jstech.computers.operation.payload.wan.WanPayloads;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.CliCommands;
import dev.jstech.computers.program.cli.CliLine;
import dev.jstech.computers.program.cli.CliShell;
import dev.jstech.computers.souk.SoukDelivery;
import dev.jstech.computers.souk.SoukItems;
import dev.jstech.computers.souk.SoukService;
import dev.jstech.computers.souk.SoukSite;
import dev.jstech.computers.souk.SoukState;
import dev.jstech.computers.souk.SoukTicks;
import dev.jstech.computers.storage.IDataSink;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.wan.FederatedOperation;
import dev.jstech.computers.wan.FederationPath;
import dev.jstech.computers.wan.WanFederation;
import dev.jstech.computers.wan.WanLink;
import dev.jstech.computers.wan.WanMode;
import dev.jstech.computers.wan.WanRight;
import dev.jstech.computers.wan.WanTexts;
import dev.jstech.core.jstechseries.network.ConnectivityIndex;
import dev.jstech.core.jstechseries.network.FailoverRole;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.core.jstechseries.operation.OperationStatus;
import dev.jstech.core.util.ShortId;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static dev.jstech.tests.testkit.computers.WanFixtures.DOCK_FAR;
import static dev.jstech.tests.testkit.computers.WanFixtures.FAR_MAINFRAME;
import static dev.jstech.tests.testkit.computers.WanFixtures.FAR_PORT;
import static dev.jstech.tests.testkit.computers.WanFixtures.NEAR_PORT;
import static dev.jstech.tests.testkit.computers.WanFixtures.dockedLine;
import static dev.jstech.tests.testkit.computers.WanFixtures.farGateway;
import static dev.jstech.tests.testkit.computers.WanFixtures.farMainframe;
import static dev.jstech.tests.testkit.computers.WanFixtures.farRack;
import static dev.jstech.tests.testkit.computers.WanFixtures.line;
import static dev.jstech.tests.testkit.computers.WanFixtures.middleOfLine;
import static dev.jstech.tests.testkit.computers.WanFixtures.nearGateway;
import static dev.jstech.tests.testkit.computers.WanFixtures.nearMainframe;
import static dev.jstech.tests.testkit.computers.WanFixtures.nearRack;

/**
 * Two places joined by a long-distance line between their WAN Gateway Computers (computers/docs/design/network.md):
 * a federation when each has a Mainframe, an extension when only one does, a Mainframe coming up over an extension
 * turning it into a federation rather than a conflict, Operations crossing a federation as the far network allows, a
 * line carried across two docked Portable Computational Interfaces, and what a network keeps sent across from IQL.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class WanFederationGameTests {

    private static final String ARENA = "wan";
    private static final StorageKey COBBLE = StorageKey.of(Items.COBBLESTONE);
    /* Ticks enough for a Mainframe and the gateways to settle what one tick changed. */
    private static final int SETTLE = 20;

    private WanFederationGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void federation_twoMainframesLinkAndStayTwoNetworks(final GameTestHelper helper) {
        final MainframeBlockEntity near = nearMainframe(helper);
        final WanGatewayBlockEntity nearGateway = nearGateway(helper);
        final MainframeBlockEntity far = farMainframe(helper);
        final WanGatewayBlockEntity farGateway = farGateway(helper);
        line(helper);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(nearGateway.links().mode(NEAR_PORT) == WanMode.FEDERATION
                        && farGateway.links().mode(FAR_PORT) == WanMode.FEDERATION, "both ports federate"))
                .thenExecute(() -> {
                    helper.assertTrue(near.networkUuid() != null && far.networkUuid() != null
                            && !near.networkUuid().equals(far.networkUuid()), "two networks, never merged");
                    helper.assertFalse(near.hasNetworkConflict() || far.hasNetworkConflict(), "and no conflict");
                    helper.assertTrue(path(helper, near, far) != null && path(helper, far, near) != null,
                            "each reaches the other");
                    helper.assertTrue(nearGateway.links().farName(NEAR_PORT).equals(farGateway.displayName()),
                            "the near port names the far gateway");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void extension_farPlaceJoinsTheNetwork(final GameTestHelper helper) {
        final MainframeBlockEntity near = nearMainframe(helper);
        final WanGatewayBlockEntity nearGateway = nearGateway(helper);
        final WanGatewayBlockEntity farGateway = farGateway(helper);
        TestCables.lay(helper, FAR_MAINFRAME, ComputingModule.HBW_CABLE);
        final ServerRackBlockEntity rack = farRack(helper);
        line(helper);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(nearGateway.links().mode(NEAR_PORT) == WanMode.EXTENSION
                        && near.networkUuid() != null && near.networkUuid().equals(farGateway.networkUuid()),
                        "the far gateway is on the near network"))
                .thenWaitUntil(() -> helper.assertTrue(near.networkUuid().equals(rack.networkUuid()),
                        "and so is the far place's rack"))
                .thenExecute(() -> helper.assertTrue(!NetworkSystem.get(helper.getLevel())
                        .serversOf(near.networkUuid()).isEmpty(), "whose servers serve the near network"))
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void mainframeOverAnExtension_makesAFederationNotAConflict(final GameTestHelper helper) {
        final MainframeBlockEntity near = nearMainframe(helper);
        final WanGatewayBlockEntity nearGateway = nearGateway(helper);
        farGateway(helper);
        TestCables.lay(helper, FAR_MAINFRAME, ComputingModule.HBW_CABLE);
        line(helper);
        final MainframeBlockEntity[] far = new MainframeBlockEntity[1];
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(nearGateway.links().mode(NEAR_PORT) == WanMode.EXTENSION,
                        "first an extension"))
                .thenExecute(() -> far[0] = farMainframe(helper))
                .thenWaitUntil(() -> helper.assertTrue(nearGateway.links().mode(NEAR_PORT) == WanMode.FEDERATION
                        && far[0].networkUuid() != null && !far[0].networkUuid().equals(near.networkUuid()),
                        "then a federation, the far Mainframe running a network of its own"))
                .thenExecute(() -> helper.assertFalse(near.hasNetworkConflict() || far[0].hasNetworkConflict(),
                        "with no conflict on either side"))
                .thenSucceed();
    }

    /*
     * The far Mainframe's network, left over the near place by the extension while it was off, is the one the near
     * Mainframe takes up; once the far one runs its own network again, the near one must not wait on it for good.
     */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void networkTakenWhileItsOwnerWasOff_eachRunsItsOwnOnceBothAreUp(final GameTestHelper helper) {
        final WanGatewayBlockEntity nearGateway = nearGateway(helper);
        final WanGatewayBlockEntity farGateway = farGateway(helper);
        final MainframeBlockEntity far = farMainframe(helper);
        line(helper);
        final NetworkUuid farOwn = far.nativeNetworkUuid();
        final MainframeBlockEntity[] near = new MainframeBlockEntity[1];
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(farGateway.links().mode(FAR_PORT) == WanMode.EXTENSION
                        && farOwn.equals(nearGateway.networkUuid()), "the far network over the near place"))
                .thenExecute(() -> far.setPowered(false))
                .thenWaitUntil(() -> helper.assertFalse(far.isRunning(), "the far Mainframe off"))
                .thenExecute(() -> near[0] = nearMainframe(helper))
                .thenWaitUntil(() -> helper.assertTrue(farOwn.equals(near[0].networkUuid()),
                        "the near Mainframe up on the network the line left over its place"))
                .thenExecute(() -> far.setPowered(true))
                .thenWaitUntil(() -> helper.assertTrue(nearGateway.links().mode(NEAR_PORT) == WanMode.FEDERATION
                        && farOwn.equals(far.networkUuid()), "federated, the far Mainframe on its own network"))
                .thenIdle(SETTLE)
                .thenExecute(() -> helper.assertTrue(near[0].networkUuid() != null
                        && !near[0].networkUuid().equals(far.networkUuid())
                        && near[0].failoverRole() != FailoverRole.PASSIVE,
                        "and the near one on a network of its own, not standing by"))
                .thenSucceed();
    }

    /*
     * The far network's id on the near place's cables after the line has become a federation, which is what a place
     * that took that network up while its owner was off is left with when the owner lays it again: no line extends
     * it over the near place, so the near Mainframe lets it go and runs its own rather than standing by for good.
     */
    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void farNetworksIdLeftOverAFederation_isLetGoOf(final GameTestHelper helper) {
        final MainframeBlockEntity near = nearMainframe(helper);
        final WanGatewayBlockEntity nearGateway = nearGateway(helper);
        final MainframeBlockEntity far = farMainframe(helper);
        final WanGatewayBlockEntity farGateway = farGateway(helper);
        line(helper);
        final NetworkUuid nearOwn = near.nativeNetworkUuid();
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(nearGateway.links().mode(NEAR_PORT) == WanMode.FEDERATION
                        && farGateway.links().mode(FAR_PORT) == WanMode.FEDERATION
                        && nearOwn.equals(near.networkUuid()), "federated, each on its own network"))
                .thenExecute(() -> {
                    final ConnectivityIndex index = NetworkSystem.get(helper.getLevel()).connectivity();
                    index.assignUuid(index.bridgedBy(near.getBlockPos().asLong()).iterator().next(),
                            far.networkUuid());
                })
                .thenIdle(SETTLE)
                .thenExecute(() -> helper.assertTrue(nearOwn.equals(near.networkUuid())
                        && near.failoverRole() != FailoverRole.PASSIVE && far.networkUuid() != null
                        && !nearOwn.equals(far.networkUuid()), "the near Mainframe back on its own network"))
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void take_bringsTheFarNetworksItemsAcrossTheLine(final GameTestHelper helper) {
        final MainframeBlockEntity near = nearMainframe(helper);
        nearGateway(helper);
        final MainframeBlockEntity far = farMainframe(helper);
        final WanGatewayBlockEntity farGateway = farGateway(helper);
        farGateway.setPortSettings(FAR_PORT, farGateway.portSettings(FAR_PORT).with(WanRight.TAKE, true));
        final ServerRackBlockEntity rack = farRack(helper);
        line(helper);
        final Map<StorageKey, Long> got = new HashMap<>();
        final FederatedOperation[] op = new FederatedOperation[1];
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(path(helper, near, far) != null, "federated"))
                .thenExecute(() -> rack.getServerStorage(0).insert(Items.COBBLESTONE, 64))
                .thenWaitUntil(() -> helper.assertTrue(far.networkIndex().available(COBBLE) == 64, "stocked"))
                .thenExecute(() -> op[0] = near.submitFederated(FederatedOperation.take(helper.getLevel(),
                        path(helper, near, far), COBBLE, 32, collecting(got)), OperationPriority.DEFAULT))
                .thenWaitUntil(() -> helper.assertTrue(op[0] != null && op[0].isDone(), "the take settles"))
                .thenExecute(() -> {
                    helper.assertTrue(op[0].toRecord().status() == OperationStatus.COMPLETED.id(), "completed");
                    helper.assertTrue(got.getOrDefault(COBBLE, 0L) == 32L, "32 came across; " + got);
                })
                .thenWaitUntil(() -> helper.assertTrue(far.networkIndex().available(COBBLE) == 32,
                        "and 32 are left on the far network"))
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void take_refusedWhereTheFarPortDoesNotAllowIt(final GameTestHelper helper) {
        final MainframeBlockEntity near = nearMainframe(helper);
        nearGateway(helper);
        final MainframeBlockEntity far = farMainframe(helper);
        farGateway(helper);
        line(helper);
        final FederatedOperation[] op = new FederatedOperation[1];
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(path(helper, near, far) != null, "federated"))
                .thenExecute(() -> {
                    helper.assertFalse(path(helper, near, far).allows(WanRight.TAKE),
                            "a new port lets nothing be taken");
                    op[0] = near.submitFederated(FederatedOperation.take(helper.getLevel(), path(helper, near, far),
                            COBBLE, 8, collecting(new HashMap<>())), OperationPriority.DEFAULT);
                })
                .thenWaitUntil(() -> helper.assertTrue(op[0].isDone(), "settles at once"))
                .thenExecute(() -> {
                    helper.assertTrue(op[0].toRecord().status() == OperationStatus.FAILED.id(), "failed");
                    helper.assertTrue(op[0].note().key().equals(WanTexts.NOT_ALLOWED.key()), "and says why");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void lineCut_losesWhatWasOnIt(final GameTestHelper helper) {
        final MainframeBlockEntity near = nearMainframe(helper);
        nearGateway(helper);
        final MainframeBlockEntity far = farMainframe(helper);
        final WanGatewayBlockEntity farGateway = farGateway(helper);
        farGateway.setPortSettings(FAR_PORT, farGateway.portSettings(FAR_PORT).with(WanRight.TAKE, true));
        final ServerRackBlockEntity rack = farRack(helper);
        line(helper);
        final FederatedOperation[] op = new FederatedOperation[1];
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(path(helper, near, far) != null, "federated"))
                .thenExecute(() -> rack.getServerStorage(0).insert(Items.COBBLESTONE, 4000))
                .thenWaitUntil(() -> helper.assertTrue(far.networkIndex().available(COBBLE) == 4000, "stocked"))
                .thenExecute(() -> op[0] = near.submitFederated(FederatedOperation.take(helper.getLevel(),
                        path(helper, near, far), COBBLE, 4000, collecting(new HashMap<>())),
                        OperationPriority.DEFAULT))
                .thenExecuteAfter(10, () -> helper.setBlock(middleOfLine(), Blocks.AIR))
                .thenWaitUntil(() -> helper.assertTrue(op[0].isDone(), "the take ends with the line"))
                .thenExecute(() -> {
                    helper.assertTrue(op[0].toRecord().status() == OperationStatus.FAILED.id(), "failed");
                    helper.assertTrue(op[0].note().key().equals(WanTexts.LINE_FELL.key()), "the line fell");
                    helper.assertTrue(op[0].toRecord().moved() < 4000L, "short of what was asked");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void send_putsItemsIntoTheFarNetwork(final GameTestHelper helper) {
        final MainframeBlockEntity near = nearMainframe(helper);
        nearGateway(helper);
        final MainframeBlockEntity far = farMainframe(helper);
        final WanGatewayBlockEntity farGateway = farGateway(helper);
        farGateway.setPortSettings(FAR_PORT, farGateway.portSettings(FAR_PORT).with(WanRight.SEND, true));
        farRack(helper);
        line(helper);
        final Player sender = helper.makeMockPlayer(GameType.SURVIVAL);
        final FederatedOperation[] op = new FederatedOperation[1];
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(path(helper, near, far) != null, "federated"))
                .thenExecute(() -> op[0] = near.submitFederated(FederatedOperation.send(helper.getLevel(),
                        path(helper, near, far), COBBLE, 16, sender), OperationPriority.DEFAULT))
                .thenWaitUntil(() -> helper.assertTrue(op[0].isDone(), "the send settles"))
                .thenExecute(() -> helper.assertTrue(op[0].toRecord().status() == OperationStatus.COMPLETED.id(),
                        "completed; " + op[0].note()))
                .thenWaitUntil(() -> helper.assertTrue(far.networkIndex().available(COBBLE) == 16,
                        "the far network holds the 16"))
                .thenSucceed();
    }

    /* A train's interface docked with a station's carries the line between their gateways, and parts it as it goes. */
    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void dockedInterfaces_carryTheLineBetweenTwoGateways(final GameTestHelper helper) {
        // The Portable Computational Interface is Create's; without Create the run with every mod plays this.
        if (IntegrationBlocks.PCI == null) {
            helper.succeed();
            return;
        }
        final MainframeBlockEntity near = nearMainframe(helper);
        final WanGatewayBlockEntity nearGateway = nearGateway(helper);
        final MainframeBlockEntity far = farMainframe(helper);
        final WanGatewayBlockEntity farGateway = farGateway(helper);
        dockedLine(helper);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(nearGateway.links().mode(NEAR_PORT) == WanMode.FEDERATION
                        && farGateway.links().mode(FAR_PORT) == WanMode.FEDERATION, "both ports federate"))
                .thenExecute(() -> {
                    final WanLink link = nearGateway.links().link(NEAR_PORT);
                    helper.assertTrue(link != null && link.legs().size() == 2, "the line runs along both runs");
                    helper.assertTrue(path(helper, near, far) != null, "and the two networks reach each other");
                    helper.setBlock(DOCK_FAR, Blocks.AIR);
                })
                .thenWaitUntil(() -> helper.assertTrue(
                        nearGateway.links().state(NEAR_PORT) == WanGatewayBlockEntity.LINE_DOWN
                                && farGateway.links().state(FAR_PORT) == WanGatewayBlockEntity.LINE_DOWN,
                        "the line goes down with the dock"))
                .thenWaitUntil(() -> helper.assertTrue(path(helper, near, far) == null, "and the federation with it"))
                .thenSucceed();
    }

    /* MOVE ALL TO NETWORK sends all the network keeps across, by the far network's id, where the far port lets it. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void moveAllToNetwork_sendsWhatThisNetworkKeepsAcross(final GameTestHelper helper) {
        final MainframeBlockEntity near = nearMainframe(helper);
        nearGateway(helper);
        final ServerRackBlockEntity nearRack = nearRack(helper);
        final MainframeBlockEntity far = farMainframe(helper);
        final WanGatewayBlockEntity farGateway = farGateway(helper);
        farGateway.setPortSettings(FAR_PORT, farGateway.portSettings(FAR_PORT).with(WanRight.SEND, true));
        farRack(helper);
        line(helper);
        final ServerCliComputer cli = new ServerCliComputer(near, helper.getLevel());
        final CliShell shell = CliCommands.newShell(60);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(path(helper, near, far) != null, "federated"))
                .thenExecute(() -> nearRack.getServerStorage(0).insert(Items.COBBLESTONE, 64))
                .thenWaitUntil(() -> helper.assertTrue(near.networkIndex().available(COBBLE) == 64, "stocked"))
                .thenExecute(() -> {
                    final String nowhere = text(shell.run("iql MOVE ALL TO NETWORK 'Nowhere'", cli));
                    helper.assertTrue(nowhere.contains("no network called Nowhere"),
                            "a network it is not federated with is refused; got " + nowhere);
                    final String sent = text(shell.run("iql MOVE ALL TO NETWORK '"
                            + ShortId.of(far.networkUuid().asString()) + "'", cli));
                    helper.assertTrue(sent.contains("sending 64"), "the far network by its short id; got " + sent);
                })
                .thenWaitUntil(() -> helper.assertTrue(far.networkIndex().available(COBBLE) == 64
                        && near.networkIndex().available(COBBLE) == 0, "the 64 crossed over"))
                .thenSucceed();
    }

    /* A MOVE to a network with no room is refused before anything leaves, and says so with the names. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void moveToAFullNetwork_isRefusedAndTakesNothing(final GameTestHelper helper) {
        final MainframeBlockEntity near = nearMainframe(helper);
        nearGateway(helper);
        final ServerRackBlockEntity nearRack = nearRack(helper);
        final MainframeBlockEntity far = farMainframe(helper);
        final WanGatewayBlockEntity farGateway = farGateway(helper);
        farGateway.setPortSettings(FAR_PORT, farGateway.portSettings(FAR_PORT).with(WanRight.SEND, true));
        final ServerRackBlockEntity farRack = farRack(helper);
        line(helper);
        final ServerCliComputer cli = new ServerCliComputer(near, helper.getLevel());
        final CliShell shell = CliCommands.newShell(60);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(path(helper, near, far) != null, "federated"))
                .thenExecute(() -> {
                    nearRack.getServerStorage(0).insert(Items.COBBLESTONE, 64);
                    fill(farRack);
                })
                .thenWaitUntil(() -> helper.assertTrue(near.networkIndex().available(COBBLE) == 64, "stocked"))
                .thenExecute(() -> {
                    final String said = text(shell.run("iql MOVE ALL minecraft:cobblestone TO NETWORK '"
                            + ShortId.of(far.networkUuid().asString()) + "'", cli));
                    helper.assertTrue(said.contains("Refused") && said.contains("has no room for Cobblestone"),
                            "refused, naming what has no room; got " + said);
                })
                .thenExecuteAfter(SETTLE, () -> helper.assertTrue(near.networkIndex().available(COBBLE) == 64
                        && far.networkIndex().available(COBBLE) == 0, "and the 64 never left"))
                .thenSucceed();
    }

    /*
     * A far network with room for half of what is sent takes half, and the other half never leaves: nothing is taken
     * out for room the far side does not have (the 12,000 cobblestone lost on 4 Dec), and the send says it was partial.
     */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void farNetworkWithRoomForHalf_takesHalfAndTheRestStays(final GameTestHelper helper) {
        final MainframeBlockEntity near = nearMainframe(helper);
        nearGateway(helper);
        final ServerRackBlockEntity nearRack = nearRack(helper);
        final MainframeBlockEntity far = farMainframe(helper);
        final WanGatewayBlockEntity farGateway = farGateway(helper);
        farGateway.setPortSettings(FAR_PORT, farGateway.portSettings(FAR_PORT).with(WanRight.SEND, true));
        final ServerRackBlockEntity farRack = farRack(helper);
        line(helper);
        final FederatedOperation[] op = new FederatedOperation[1];
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(path(helper, near, far) != null, "federated"))
                .thenExecute(() -> {
                    nearRack.getServerStorage(0).insert(Items.COBBLESTONE, 64);
                    fill(farRack);
                    farRack.getServerStorage(0).extract(Items.STONE, 32);
                })
                .thenWaitUntil(() -> helper.assertTrue(near.networkIndex().available(COBBLE) == 64
                        && FederatedOperation.roomFor(helper.getLevel(), far, COBBLE) == 32,
                        "stocked, with room for 32 over there"))
                .thenExecute(() -> op[0] = near.submitFederated(FederatedOperation.sendStored(helper.getLevel(),
                        path(helper, near, far), COBBLE, 64), OperationPriority.DEFAULT))
                .thenWaitUntil(() -> helper.assertTrue(op[0].isDone(), "the send settles"))
                .thenExecute(() -> helper.assertTrue(
                        op[0].toRecord().status() == OperationStatus.COMPLETED_PARTIAL.id(),
                        "half went, and it says so; " + op[0].note()))
                .thenWaitUntil(() -> helper.assertTrue(near.networkIndex().available(COBBLE) == 32
                        && far.networkIndex().available(COBBLE) == 32, "32 went over and 32 stayed home; here "
                        + near.networkIndex().available(COBBLE) + ", there " + far.networkIndex().available(COBBLE)))
                .thenSucceed();
    }

    /*
     * What OpenSouk sells is delivered once all of it is in the buyer's network: half of it there leaves the order
     * paid and waiting, its seller owed nothing, and the other half alone goes when there is room.
     */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void openSoukOrder_isDeliveredOnlyOnceAllOfItIsThere(final GameTestHelper helper) {
        final MainframeBlockEntity near = nearMainframe(helper);
        nearGateway(helper);
        final ServerRackBlockEntity nearRack = nearRack(helper);
        final MainframeBlockEntity far = farMainframe(helper);
        final WanGatewayBlockEntity farGateway = farGateway(helper);
        farGateway.setPortSettings(FAR_PORT, farGateway.portSettings(FAR_PORT).with(WanRight.SEND, true));
        final ServerRackBlockEntity farRack = farRack(helper);
        line(helper);
        final MinecraftServer server = helper.getLevel().getServer();
        final SoukSite state = SoukState.of(server).site(UUID.randomUUID().toString());
        final SoukSite.Order[] order = new SoukSite.Order[1];
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(path(helper, near, far) != null, "federated"))
                .thenExecute(() -> {
                    nearRack.getServerStorage(0).insert(Items.COBBLESTONE, 64);
                    fill(farRack);
                    farRack.getServerStorage(0).extract(Items.STONE, 32);
                })
                .thenWaitUntil(() -> helper.assertTrue(near.networkIndex().available(COBBLE) == 64
                        && FederatedOperation.roomFor(helper.getLevel(), far, COBBLE) == 32,
                        "stocked, with room for 32 over there"))
                .thenExecute(() -> {
                    state.join("Steve", "hash", "trc1qsteve", 0L);
                    state.join("Alex", "hash", "trc1qalex", 0L);
                    final SoukSite.Listing listing = state.list("Steve", SoukSite.Kind.ITEM, "Cobblestone", "", 5L,
                            SoukItems.encode(COBBLE, helper.getLevel().registryAccess()), 64, "", "", 0, 0L);
                    order[0] = state.buy(listing.id(), "Alex", SoukDelivery.TO_NETWORK + far.networkUuid().asString(),
                            "trc1qalex", helper.getLevel().getGameTime(), 0L);
                    helper.assertTrue(SoukDelivery.toBuyer(helper.getLevel(), siteOn(helper, near, state), state,
                            order[0]), "the items leave");
                    helper.assertValueEqual(order[0].state(), SoukSite.OrderState.PAID, "leaving is not arriving");
                })
                .thenWaitUntil(() -> {
                    SoukTicks.second(server, false);
                    helper.assertValueEqual(order[0].sent(), 32, "half of it is there");
                })
                .thenExecute(() -> {
                    helper.assertValueEqual(order[0].state(), SoukSite.OrderState.PAID, "half is not delivered");
                    helper.assertTrue(state.owed().isEmpty(), "so nobody is owed yet");
                    farRack.getServerStorage(0).extract(Items.STONE, 64);
                })
                .thenWaitUntil(() -> helper.assertTrue(FederatedOperation.roomFor(helper.getLevel(), far, COBBLE)
                        >= 32 && near.networkIndex().available(COBBLE) == 32, "there is room for the rest"))
                .thenExecute(() -> SoukDelivery.toBuyer(helper.getLevel(), siteOn(helper, near, state), state,
                        order[0]))
                .thenWaitUntil(() -> {
                    SoukTicks.second(server, false);
                    helper.assertValueEqual(order[0].state(), SoukSite.OrderState.DELIVERED, "the rest is there");
                })
                .thenExecute(() -> {
                    helper.assertFalse(state.owed().isEmpty(), "and the seller is owed");
                    helper.assertTrue(far.networkIndex().available(COBBLE) == 64
                            && near.networkIndex().available(COBBLE) == 0, "64 went over, no more and no fewer");
                })
                .thenSucceed();
    }

    /* A listing from another network opens once its items are in the site's, and closes when they never come. */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void openSoukListingFromAfar_opensOnceItsItemsAreThere(final GameTestHelper helper) {
        final MainframeBlockEntity near = nearMainframe(helper);
        nearGateway(helper);
        final ServerRackBlockEntity nearRack = nearRack(helper);
        final MainframeBlockEntity far = farMainframe(helper);
        final WanGatewayBlockEntity farGateway = farGateway(helper);
        farGateway.setPortSettings(FAR_PORT, farGateway.portSettings(FAR_PORT).with(WanRight.SEND, true));
        final ServerRackBlockEntity farRack = farRack(helper);
        line(helper);
        final MinecraftServer server = helper.getLevel().getServer();
        final SoukSite state = SoukState.of(server).site(UUID.randomUUID().toString());
        final SoukSite.Listing[] listing = new SoukSite.Listing[2];
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(path(helper, near, far) != null, "federated"))
                .thenExecute(() -> {
                    nearRack.getServerStorage(0).insert(Items.COBBLESTONE, 64);
                    fill(farRack);
                    farRack.getServerStorage(0).extract(Items.STONE, 32);
                })
                .thenWaitUntil(() -> helper.assertTrue(near.networkIndex().available(COBBLE) == 64
                        && FederatedOperation.roomFor(helper.getLevel(), far, COBBLE) == 32, "stocked"))
                .thenExecute(() -> {
                    state.join("Steve", "hash", "trc1qsteve", 0L);
                    listing[0] = bring(helper, near, far, state, 32);
                    helper.assertFalse(listing[0].open(), "nobody buys what is still on its way");
                    helper.assertTrue(state.buy(listing[0].id(), "Steve", "", "", 0L, 0L) == null, "nor can they");
                })
                .thenWaitUntil(() -> {
                    SoukTicks.second(server, false);
                    helper.assertTrue(listing[0].open(), "it opens once they are there");
                })
                .thenExecute(() -> {
                    helper.assertTrue(far.networkIndex().available(COBBLE) == 32, "32 in the site's network");
                    listing[1] = bring(helper, near, far, state, 32);
                })
                .thenWaitUntil(() -> {
                    SoukTicks.second(server, false);
                    helper.assertTrue(listing[1].closed() && !listing[1].arriving(), "a full network takes no more");
                })
                .thenExecute(() -> helper.assertTrue(near.networkIndex().available(COBBLE) == 32,
                        "and those stayed at home"))
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void portOff_borderLinkStillShowsTheFarEndAndWhatTheLineDid(final GameTestHelper helper) {
        nearMainframe(helper);
        final WanGatewayBlockEntity nearGateway = nearGateway(helper);
        farMainframe(helper);
        final WanGatewayBlockEntity farGateway = farGateway(helper);
        line(helper);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(nearGateway.links().mode(NEAR_PORT) == WanMode.FEDERATION,
                        "federated"))
                .thenExecute(() -> farGateway.setPortSettings(FAR_PORT,
                        farGateway.portSettings(FAR_PORT).withOn(false)))
                .thenWaitUntil(() -> helper.assertTrue(
                        nearGateway.links().state(NEAR_PORT) == WanGatewayBlockEntity.LINE_DOWN, "the line is down"))
                .thenExecute(() -> {
                    final BorderLinkStatePayload.Port port = WanPayloads.state(nearGateway, helper.getLevel())
                            .ports().get(NEAR_PORT - 1);
                    helper.assertFalse(port.up(), "BorderLink shows it down");
                    helper.assertTrue(port.far().equals(farGateway.displayName()), "with the gateway still there");
                    helper.assertTrue(port.wanMode() == WanMode.FEDERATION, "and what the line did while up");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void federatedTab_listsTheFarNetworkAndOnlyWhatItLetsBeSeen(final GameTestHelper helper) {
        final MainframeBlockEntity near = nearMainframe(helper);
        nearGateway(helper);
        final MainframeBlockEntity far = farMainframe(helper);
        final WanGatewayBlockEntity farGateway = farGateway(helper);
        final ServerRackBlockEntity rack = farRack(helper);
        line(helper);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(path(helper, near, far) != null, "federated"))
                .thenExecute(() -> rack.getServerStorage(0).insert(Items.COBBLESTONE, 64))
                .thenWaitUntil(() -> helper.assertTrue(far.networkIndex().available(COBBLE) == 64, "stocked"))
                .thenExecute(() -> {
                    final FederationStatePayload state = FederationPayloads.state(helper.getLevel(), near,
                            IHostAddress.of(near.getBlockPos()), "");
                    helper.assertTrue(state.peers().size() == 1, "one network federated with this one");
                    final FederationStatePayload.Peer peer = state.shownPeer();
                    helper.assertTrue(peer != null && peer.name().equals(farGateway.displayName()),
                            "shown by the gateway its line ends in");
                    helper.assertTrue(peer.allows(WanRight.SEE) && !peer.allows(WanRight.TAKE),
                            "a new port lets it see and nothing more");
                    helper.assertTrue(state.items().stream().anyMatch(e -> e.key().equals(COBBLE)),
                            "what it holds is listed");
                    farGateway.setPortSettings(FAR_PORT, farGateway.portSettings(FAR_PORT).with(WanRight.SEE,
                            false));
                })
                .thenExecuteAfter(2, () -> helper.assertTrue(FederationPayloads.state(helper.getLevel(), near,
                        IHostAddress.of(near.getBlockPos()), "").items().isEmpty(),
                        "and nothing once it does not let it see"))
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void borderlinkCommand_setsAPortsSwitchAndListsThePorts(final GameTestHelper helper) {
        nearMainframe(helper);
        final WanGatewayBlockEntity nearGateway = nearGateway(helper);
        farMainframe(helper);
        farGateway(helper);
        line(helper);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(nearGateway.links().mode(NEAR_PORT) == WanMode.FEDERATION,
                        "federated"))
                .thenExecute(() -> {
                    final CliShell shell = CliCommands.newShell(60);
                    final ServerCliComputer cli = new ServerCliComputer(nearGateway, helper.getLevel());
                    shell.run("borderlink port " + NEAR_PORT + " relay on", cli);
                    helper.assertTrue(nearGateway.portSettings(NEAR_PORT).relay(), "the prompt set the switch");
                    final String listed = text(shell.run("borderlink", cli));
                    helper.assertTrue(listed.contains("UP") && listed.contains("Federation"),
                            "and lists the port up, federating; got " + listed);
                })
                .thenSucceed();
    }

    /* Fills a rack's first server with stone until it takes no more: a network with no room. */
    /* A listing of cobblestone on {@code to}'s site, its items sent from {@code from}'s network. */
    private static SoukSite.Listing bring(final GameTestHelper helper, final MainframeBlockEntity from,
                                          final MainframeBlockEntity to, final SoukSite state, final int count) {
        final FederatedOperation sent = SoukDelivery.toSite(helper.getLevel(), siteOn(helper, to, state),
                from.networkUuid(), COBBLE, count).orElseThrow();
        final SoukSite.Listing made = state.list("Steve", SoukSite.Kind.ITEM, "Cobblestone", "", 5L,
                new SoukSite.Goods(SoukItems.encode(COBBLE, helper.getLevel().registryAccess()), count, "", "", 0), 0L,
                new SoukSite.Origin(from.networkUuid().asString(), "near"));
        SoukDelivery.bring(state, made, from.networkUuid(), COBBLE, sent);
        return made;
    }

    /* The site of {@code state} as one that runs on {@code host}'s network. */
    private static SoukService.Site siteOn(final GameTestHelper helper, final MainframeBlockEntity host,
                                           final SoukSite state) {
        return new SoukService.Site(helper.getLevel(), null, 0, state.id(), host.networkUuid(), null);
    }

    private static void fill(final ServerRackBlockEntity rack) {
        for (int i = 0; i < 10_000 && rack.getServerStorage(0).insert(Items.STONE, 1_000_000) > 0; i++) {
            // keeps writing until the server is full
        }
    }

    private static String text(final CliShell.Response response) {
        return response.lines().stream().map(CliLine::text).collect(Collectors.joining("\n"));
    }

    /* The way from {@code from}'s network to {@code to}'s, as the world's federations stand now, or null. */
    private static FederationPath path(final GameTestHelper helper, final MainframeBlockEntity from,
                                       final MainframeBlockEntity to) {
        final NetworkUuid a = from.networkUuid();
        final NetworkUuid b = to.networkUuid();
        return a == null || b == null ? null : WanFederation.of(helper.getLevel())
                .path(a, b, helper.getLevel().getGameTime()).orElse(null);
    }

    /* Where a take lands in a test: it keeps all it is given. */
    private static IDataSink collecting(final Map<StorageKey, Long> got) {
        return (key, amount, simulate) -> {
            if (!simulate) {
                got.merge(key, amount, Long::sum);
            }
            return amount;
        };
    }
}
