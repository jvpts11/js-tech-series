/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.eventlog.EventLevel;
import dev.jstech.computers.eventlog.NetworkEvent;
import dev.jstech.computers.eventlog.NetworkEventLog;
import dev.jstech.computers.program.IqlEngine;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.core.text.GameText;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.NetworkFixtures;
import java.util.List;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * A job whose body waits in the middle: the statement that stops it after the WAIT is named by its place in the body
 * as it was written, and the event log says it once however many times the job fires and stops there again.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class JobWaitGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 14;
    private static final long STOCK = 100L;

    private JobWaitGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void job_stoppedAfterItsWaitNamesTheStatementOnce(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = NetworkFixtures.storageNetwork(helper);
        helper.runAfterDelay(SETTLE, () -> {
            NetworkFixtures.seededRack(helper).unitHost(0)
                    .installOs(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "debian"));
            NetworkFixtures.seededRack(helper).getServerStorage(0).insert(Items.COBBLESTONE, STOCK);
        });
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(mainframe.networkIndex().snapshot().values().stream()
                        .mapToLong(Long::longValue).sum() == STOCK, "the network indexes its stone"))
                .thenExecute(() -> {
                    mainframe.installAutomationEngine();
                    final IqlEngine.Outcome made = NetworkFixtures.runIql(mainframe,
                            new ServerCliComputer(mainframe, helper.getLevel()),
                            "CREATE JOB three AS { QUERY items; WAIT 5t; EXEC nowhere } EVERY 20t");
                    helper.assertTrue(made.ok(), "the job is made; said " + made.message());
                })
                .thenWaitUntil(() -> helper.assertFalse(warnings(helper, mainframe).isEmpty(), "it says it stopped"))
                // Long enough for the job to fire, wait and stop several times more.
                .thenExecuteAfter(120, () -> {
                    final List<String> said = warnings(helper, mainframe);
                    helper.assertValueEqual(said.size(), 1, "how many times it says so");
                    helper.assertTrue(said.getFirst().contains("the job three stopped at statement 3"),
                            "the statement is counted from the start of the body, the WAIT included: " + said);
                })
                .thenSucceed();
    }

    private static List<String> warnings(final GameTestHelper helper, final MainframeBlockEntity mainframe) {
        return NetworkEventLog.of(helper.getLevel()).newest(mainframe.networkUuid(), helper.getLevel().getGameTime(),
                event -> event.level() == EventLevel.WARN, 20).stream().map(NetworkEvent::message)
                .map(GameText::resolve).toList();
    }
}
