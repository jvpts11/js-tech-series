/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.WanGatewayBlockEntity;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.operation.payload.network.NetworkAddressingPayload;
import dev.jstech.computers.operation.payload.network.NetworkAddressingPayloads;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.core.text.Text;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.TerminalAt;
import dev.jstech.tests.testkit.computers.WanFixtures;
import java.util.List;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * A WAN Gateway Computer is one of its own network's computers: it has a hostname and an address there like any other,
 * and is reached by them. And what a network says of those it is federated with: their own names, and every right a
 * port lets the far side have.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class GatewayOnItsNetworkGameTests {

    private static final String ARENA = "wan";
    private static final String FAR_NAME = "Quarry";

    private GatewayOnItsNetworkGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void gateway_hasANameAndAnAddressOnItsOwnNetwork(final GameTestHelper helper) {
        final WanGatewayBlockEntity gateway = WanFixtures.nearGateway(helper);
        final MainframeBlockEntity mainframe = WanFixtures.nearMainframe(helper);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(gateway.networkUuid() != null
                        && gateway.networkUuid().equals(mainframe.networkUuid()), "the gateway joins its network"))
                .thenWaitUntil(() -> {
                    final List<String> names = HostIndex.hostsOf(helper.getLevel(), mainframe.networkUuid()).stream()
                            .map(NetworkHosts.Host::hostname).toList();
                    helper.assertTrue(names.contains(gateway.hostname()), "its network's computers are " + names);
                })
                .thenExecute(() -> {
                    final List<ICliComputer.RemoteHost> seen =
                            new ServerCliComputer(mainframe, helper.getLevel()).reachableHosts();
                    final ICliComputer.RemoteHost found = seen.stream()
                            .filter(host -> host.hostname().equals(gateway.hostname())).findFirst().orElse(null);
                    helper.assertTrue(found != null, "the Mainframe reaches it by its name; it reaches " + seen);
                    helper.assertValueEqual(found.type(), "WAN Gateway Computer", "what it is listed as");
                    final String pinged = new TerminalAt(mainframe, helper.getLevel())
                            .type("ping " + gateway.hostname());
                    helper.assertFalse(pinged.contains("could not find"), "and ping knows it; got " + pinged);
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void federated_networksGoByTheirOwnNames(final GameTestHelper helper) {
        final WanGatewayBlockEntity near = WanFixtures.nearGateway(helper);
        WanFixtures.farGateway(helper);
        final MainframeBlockEntity mainframe = WanFixtures.nearMainframe(helper);
        final MainframeBlockEntity far = WanFixtures.farMainframe(helper);
        WanFixtures.line(helper);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(far.networkUuid() != null && mainframe.networkUuid() != null,
                        "both networks are up"))
                .thenExecute(() -> NetworkNames.name(helper.getLevel().getServer(), far.networkUuid(), name(far)))
                .thenWaitUntil(() -> {
                    final NetworkAddressingPayload page =
                            NetworkAddressingPayloads.collect(helper.getLevel(), mainframe, Text.EMPTY, false);
                    helper.assertTrue(page != null && page.federated().equals(List.of(name(far))),
                            "the Addressing page lists the network by its name; got "
                                    + (page == null ? "nothing" : page.federated()));
                })
                .thenExecute(() -> {
                    final TerminalAt term = new TerminalAt(near, helper.getLevel());
                    term.type("borderlink port " + WanFixtures.NEAR_PORT + " call on");
                    final String said = term.type("borderlink port " + WanFixtures.NEAR_PORT);
                    helper.assertTrue(said.contains("call on"), "the port says the far side may call; got " + said);
                })
                .thenSucceed();
    }

    /* A name of that network's alone: a world kept from an earlier run holds the names its own networks took. */
    private static String name(final MainframeBlockEntity mainframe) {
        return FAR_NAME + " " + mainframe.networkUuid().asString().substring(0, 6);
    }
}
