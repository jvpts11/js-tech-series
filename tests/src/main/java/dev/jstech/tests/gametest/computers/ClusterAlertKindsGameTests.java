/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.cluster.ClusterAlerts;
import dev.jstech.computers.cluster.ClusterBook;
import dev.jstech.computers.eventlog.NetworkEvent;
import dev.jstech.computers.eventlog.NetworkEventLog;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.NetworkFixtures;
import java.util.List;
import java.util.Set;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * A site that turns browsers away and a call answered from another network are alerts of their own kinds, which a
 * network that asked for them sees, and each is one line of the log a day however often it happens.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class ClusterAlertKindsGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 14;
    private static final int PORT = 8080;
    private static final int MOST = 50;
    private static final String CALLER = "203.0.113.7";

    private ClusterAlertKindsGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void alerts_aFullSiteAndACallFromOutsideAreOneLineADay(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = NetworkFixtures.storageNetwork(helper);
        helper.runAfterDelay(SETTLE, () -> {
            final ServerLevel level = helper.getLevel();
            final NetworkUuid network = mainframe.networkUuid();
            final List<NetworkHosts.Host> hosts = HostIndex.hostsOf(level, network);
            helper.assertFalse(hosts.isEmpty(), "the network has a computer to be told of");
            final NetworkHosts.Host host = hosts.getFirst();
            for (int i = 0; i < 3; i++) {
                ClusterAlerts.siteFull(level, network, host, PORT, CALLER);
                ClusterAlerts.calledIn(level, network, host, PORT, CALLER);
            }
            helper.assertValueEqual(shown(level, network, ClusterBook.Alerts.REFUSED), 1L,
                    "the lines a network that asks for its sites' 503s sees");
            helper.assertValueEqual(shown(level, network, ClusterBook.Alerts.CALL), 1L,
                    "the lines a network that asks for its calls sees");
            helper.assertValueEqual(shown(level, network, ClusterBook.Alerts.JOB), 0L,
                    "the lines one that asks for its jobs alone sees");
            helper.succeed();
        });
    }

    private static long shown(final ServerLevel level, final NetworkUuid network, final String kind) {
        final List<NetworkEvent> newest = NetworkEventLog.of(level).newest(network, level.getGameTime(),
                event -> event.message().english().contains(Integer.toString(PORT)), MOST);
        return newest.stream().filter(event -> ClusterAlerts.shows(event, Set.of(kind))).count();
    }
}
