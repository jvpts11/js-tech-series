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
import dev.jstech.computers.eventlog.NetworkEventLog;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.TerminalAt;
import dev.jstech.tests.testkit.computers.WanFixtures;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * What a gateway tells of its lines: a line that comes up is in the network's log once, and again only after it fell;
 * coming back with its chunk is no news. And a line that reaches no gateway says where it stops.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class GatewayLogGameTests {

    private static final String ARENA = "wan";
    private static final int SETTLE = 60;
    private static final int MOST = 64;

    private GatewayLogGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 800)
    public static void line_isToldOnceAndNotAgainAsTheGatewayComesBack(final GameTestHelper helper) {
        final WanGatewayBlockEntity near = WanFixtures.nearGateway(helper);
        WanFixtures.farGateway(helper);
        final MainframeBlockEntity mainframe = WanFixtures.nearMainframe(helper);
        WanFixtures.farMainframe(helper);
        WanFixtures.line(helper);
        final long[] before = new long[1];
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(near.line(WanFixtures.NEAR_PORT)
                        == WanGatewayBlockEntity.LINE_UP, "the line comes up"))
                .thenExecuteAfter(SETTLE, () -> {
                    // The first place up has the other as its extension for a moment, which is news of its own.
                    before[0] = told(helper, mainframe, "line up");
                    helper.assertTrue(before[0] >= 1L, "the log says so");
                    // Out of the world with its chunk and back: what it saved, read again, and its lines found anew.
                    final CompoundTag saved = near.saveWithoutMetadata(helper.getLevel().registryAccess());
                    near.links().leave(helper.getLevel());
                    near.loadWithComponents(saved, helper.getLevel().registryAccess());
                })
                .thenWaitUntil(() -> helper.assertTrue(near.line(WanFixtures.NEAR_PORT)
                        == WanGatewayBlockEntity.LINE_UP, "the line is up again"))
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertValueEqual(told(helper, mainframe, "line up"), before[0],
                            "and nothing more is said of it");
                    helper.assertValueEqual(told(helper, mainframe, "line down"), 0L, "nor that it fell");
                    helper.destroyBlock(WanFixtures.middleOfLine());
                })
                .thenWaitUntil(() -> helper.assertValueEqual(told(helper, mainframe, "line down"), 1L,
                        "a cable cut is a fall, and is told"))
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void line_withAGapSaysWhereItStops(final GameTestHelper helper) {
        final WanGatewayBlockEntity near = WanFixtures.nearGateway(helper);
        WanFixtures.nearMainframe(helper);
        WanFixtures.line(helper);
        helper.destroyBlock(WanFixtures.middleOfLine());
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(near.line(WanFixtures.NEAR_PORT)
                        == WanGatewayBlockEntity.LINE_DOWN, "the port has a card and no far end"))
                .thenExecute(() -> {
                    final String said = new TerminalAt(near, helper.getLevel())
                            .type("borderlink port " + WanFixtures.NEAR_PORT);
                    helper.assertTrue(said.contains("its line ends 1 cable away, at "),
                            "one cable past the port, and where that is; got " + said);
                })
                .thenSucceed();
    }

    private static long told(final GameTestHelper helper, final MainframeBlockEntity mainframe, final String words) {
        return NetworkEventLog.of(helper.getLevel()).newest(mainframe.networkUuid(), helper.getLevel().getGameTime(),
                event -> event.message().english().contains(words), MOST).size();
    }
}
