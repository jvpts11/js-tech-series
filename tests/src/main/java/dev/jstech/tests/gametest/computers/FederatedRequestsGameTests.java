/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import static dev.jstech.tests.testkit.computers.WanFixtures.FAR_PORT;
import static dev.jstech.tests.testkit.computers.WanFixtures.farGateway;
import static dev.jstech.tests.testkit.computers.WanFixtures.farMainframe;
import static dev.jstech.tests.testkit.computers.WanFixtures.farRack;
import static dev.jstech.tests.testkit.computers.WanFixtures.line;
import static dev.jstech.tests.testkit.computers.WanFixtures.nearGateway;
import static dev.jstech.tests.testkit.computers.WanFixtures.nearMainframe;
import static dev.jstech.tests.testkit.computers.WanFixtures.nearRack;

import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.blockentity.WanGatewayBlockEntity;
import dev.jstech.computers.operation.HandLocks;
import dev.jstech.computers.program.IqlEngine;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.wan.WanFederation;
import dev.jstech.computers.wan.WanRight;
import dev.jstech.core.util.ShortId;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.NetworkFixtures;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The requests between federated networks typed in IQL, each by the right its port grants: RECEIVE, QUERY ON, LOCK ON,
 * and a lock set aside FOR NETWORK, which the network it is for takes first.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class FederatedRequestsGameTests {

    private static final String ARENA = "wan";
    private static final StorageKey COBBLE = StorageKey.of(Items.COBBLESTONE);

    private FederatedRequestsGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 500)
    public static void receive_bringsTheFarNetworksItemsIntoThisOnesStorage(final GameTestHelper helper) {
        final MainframeBlockEntity near = nearMainframe(helper);
        nearGateway(helper);
        nearRack(helper);
        final MainframeBlockEntity far = farMainframe(helper);
        final WanGatewayBlockEntity farGateway = farGateway(helper);
        farGateway.setPortSettings(FAR_PORT, farGateway.portSettings(FAR_PORT).with(WanRight.TAKE, true));
        final ServerRackBlockEntity rack = farRack(helper);
        line(helper);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(federated(helper, near, far), "federated"))
                .thenExecute(() -> rack.getServerStorage(0).insert(Items.COBBLESTONE, 64))
                .thenWaitUntil(() -> helper.assertTrue(far.networkIndex().available(COBBLE) == 64, "stocked"))
                .thenExecute(() -> {
                    final IqlEngine.Outcome said = iql(helper, near, "RECEIVE 32 cobblestone FROM NETWORK '"
                            + name(far) + "'");
                    helper.assertTrue(said.ok(), "the RECEIVE goes out; got " + said.message());
                })
                .thenWaitUntil(() -> helper.assertTrue(near.networkIndex().available(COBBLE) == 32,
                        "32 come into this network's storage"))
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void queryOn_readsTheFarNetworksStockBySeeing(final GameTestHelper helper) {
        final MainframeBlockEntity near = nearMainframe(helper);
        nearGateway(helper);
        final MainframeBlockEntity far = farMainframe(helper);
        final WanGatewayBlockEntity farGateway = farGateway(helper);
        farGateway.setPortSettings(FAR_PORT, farGateway.portSettings(FAR_PORT).with(WanRight.SEE, true));
        final ServerRackBlockEntity rack = farRack(helper);
        line(helper);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(federated(helper, near, far), "federated"))
                .thenExecute(() -> rack.getServerStorage(0).insert(Items.COBBLESTONE, 48))
                .thenWaitUntil(() -> helper.assertTrue(far.networkIndex().available(COBBLE) == 48, "stocked"))
                .thenExecute(() -> {
                    final IqlEngine.Outcome said = iql(helper, near, "COUNT cobblestone ON NETWORK '" + name(far)
                            + "'");
                    helper.assertTrue(said.ok() && said.rows().size() == 1 && said.rows().getFirst().quantity() == 48L,
                            "the far network's count, a row; got " + said.message() + " " + said.rows());
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void lockOn_holdsItemsOnTheFarNetwork(final GameTestHelper helper) {
        final MainframeBlockEntity near = nearMainframe(helper);
        nearGateway(helper);
        final MainframeBlockEntity far = farMainframe(helper);
        final WanGatewayBlockEntity farGateway = farGateway(helper);
        farGateway.setPortSettings(FAR_PORT, farGateway.portSettings(FAR_PORT).with(WanRight.TAKE, true));
        final ServerRackBlockEntity rack = farRack(helper);
        line(helper);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(federated(helper, near, far), "federated"))
                .thenExecute(() -> rack.getServerStorage(0).insert(Items.COBBLESTONE, 64))
                .thenWaitUntil(() -> helper.assertTrue(far.networkIndex().available(COBBLE) == 64, "stocked"))
                .thenExecute(() -> {
                    final IqlEngine.Outcome said = iql(helper, near, "LOCK 20 cobblestone ON NETWORK '" + name(far)
                            + "' AS 'rocket' FOR 10m");
                    helper.assertTrue(said.ok(), "the lock is taken there; got " + said.message());
                    final HandLocks.HandLock lock = far.networkIndex().handLocks().named("rocket");
                    helper.assertTrue(lock != null && lock.amount() == 20L, "on the far network, by its name");
                    helper.assertTrue(far.networkIndex().available(COBBLE) == 44L, "and its items are held");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 500)
    public static void lockForNetwork_isTakenFirstByTheNetworkItIsFor(final GameTestHelper helper) {
        final MainframeBlockEntity near = nearMainframe(helper);
        nearGateway(helper);
        nearRack(helper);
        final MainframeBlockEntity far = farMainframe(helper);
        final WanGatewayBlockEntity farGateway = farGateway(helper);
        farGateway.setPortSettings(FAR_PORT, farGateway.portSettings(FAR_PORT).with(WanRight.TAKE, true));
        final ServerRackBlockEntity rack = farRack(helper);
        line(helper);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(federated(helper, near, far), "federated"))
                .thenExecute(() -> rack.getServerStorage(0).insert(Items.COBBLESTONE, 30))
                .thenWaitUntil(() -> helper.assertTrue(far.networkIndex().available(COBBLE) == 30, "stocked"))
                .thenExecute(() -> {
                    // Everything the far network has, held there for the near one; nothing is free to take.
                    final IqlEngine.Outcome held = iql(helper, far, "LOCK 30 cobblestone IN MEMORY AS 'for_near' "
                            + "FOR NETWORK '" + name(near) + "'");
                    helper.assertTrue(held.ok(), "the lock is set aside; got " + held.message());
                    helper.assertTrue(far.networkIndex().available(COBBLE) == 0L, "nothing left free");
                    helper.assertTrue(iql(helper, near, "RECEIVE 30 cobblestone FROM NETWORK '" + name(far) + "'")
                            .ok(), "the near network asks");
                })
                .thenWaitUntil(() -> helper.assertTrue(near.networkIndex().available(COBBLE) == 30,
                        "and gets what was set aside for it"))
                .thenExecute(() -> helper.assertTrue(far.networkIndex().handLocks().named("for_near") == null,
                        "the lock spent to nothing is gone"))
                .thenSucceed();
    }

    private static IqlEngine.Outcome iql(final GameTestHelper helper, final MainframeBlockEntity mainframe,
                                         final String statement) {
        return NetworkFixtures.runIql(mainframe, new ServerCliComputer(mainframe, helper.getLevel()), statement);
    }

    private static String name(final MainframeBlockEntity mainframe) {
        return ShortId.of(mainframe.networkUuid().asString());
    }

    private static boolean federated(final GameTestHelper helper, final MainframeBlockEntity from,
                                     final MainframeBlockEntity to) {
        final NetworkUuid a = from.networkUuid();
        final NetworkUuid b = to.networkUuid();
        return a != null && b != null && WanFederation.of(helper.getLevel())
                .path(a, b, helper.getLevel().getGameTime()).isPresent();
    }
}
