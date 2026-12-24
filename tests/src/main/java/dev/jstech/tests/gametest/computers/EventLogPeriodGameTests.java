/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.eventlog.EventLevel;
import dev.jstech.computers.eventlog.NetworkEvent;
import dev.jstech.computers.eventlog.NetworkEventLog;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.NetworkEventsPayload;
import dev.jstech.computers.operation.payload.RequestNetworkEventsPayload;
import dev.jstech.computers.operation.payload.network.NetworkEventPayloads;
import dev.jstech.core.text.Text;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.tests.JsTests;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The Network Manager's log shown for a period keeps to it as time goes by: an event that leaves the last hour leaves
 * the window too, with no other event coming to a quiet network.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class EventLogPeriodGameTests {

    private static final String ARENA = "empty";
    private static final long HOUR = 1_000L;

    private EventLogPeriodGameTests() {
    }

    @GameTest(template = ARENA)
    public static void lastHour_letsAnEventGoOnceItIsOlder(final GameTestHelper helper) {
        final NetworkEventLog log = new NetworkEventLog();
        final NetworkUuid network = NetworkUuid.random();
        log.add(network, new NetworkEvent(100L, 100L, EventLevel.INFO, null, "", Text.literal("Storm")));
        log.add(network, new NetworkEvent(600L, 600L, EventLevel.INFO, null, "", Text.literal("Calm")));

        final NetworkEventsPayload both = ask(log, network, RequestNetworkEventsPayload.NOTHING_KNOWN, 700L);
        helper.assertTrue(both.rows().size() == 2, "both are of the last hour: " + both.rows());
        helper.assertTrue(ask(log, network, both.revision(), 800L).unchanged(), "nothing changed a while later");
        final NetworkEventsPayload one = ask(log, network, both.revision(), 101L + HOUR);
        helper.assertTrue(!one.unchanged() && one.rows().size() == 1
                && one.rows().getFirst().message().english().equals("Calm"),
                "an hour after the first, only the second is left: " + one);
        helper.assertTrue(ask(log, network, one.revision(), 102L + HOUR).unchanged(), "and that is told once");
        helper.succeed();
    }

    private static NetworkEventsPayload ask(final NetworkEventLog log, final NetworkUuid network, final long known,
                                            final long now) {
        final IHostAddress host = IHostAddress.of(BlockPos.ZERO);
        return NetworkEventPayloads.collect(log, host, network, new RequestNetworkEventsPayload(host,
                RequestNetworkEventsPayload.ANY_LEVEL, RequestNetworkEventsPayload.ANY_MACHINE,
                RequestNetworkEventsPayload.PERIOD_HOUR, known), now);
    }
}
