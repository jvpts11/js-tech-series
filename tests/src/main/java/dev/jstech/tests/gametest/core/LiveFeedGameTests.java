/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.core;

import dev.jstech.core.live.LiveFeed;
import dev.jstech.testkit.gametest.GameTestPlayers;
import dev.jstech.tests.JsTests;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * What a thing in the world shows is sent to a player near it only when it changes, and afresh to one who walks out
 * of reach and comes back.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class LiveFeedGameTests {

    private static final String ARENA = "empty";
    private static final BlockPos THING = new BlockPos(2, 2, 2);
    private static final double REACH = 8;

    private LiveFeedGameTests() {
    }

    @GameTest(template = ARENA)
    public static void tick_sendsOnlyWhatChangedAndAfreshAfterLeaving(final GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final BlockPos at = helper.absolutePos(THING);
        final LiveFeed<String> feed = new LiveFeed<>(REACH);
        final ServerPlayer player = GameTestPlayers.connected(helper, "viewer");
        final List<String> got = new ArrayList<>();
        final BiConsumer<ServerPlayer, String> send = (who, picture) -> {
            if (who == player) {
                got.add(picture);
            }
        };
        try {
            standAt(player, Vec3.atBottomCenterOf(at).add(2, 0, 0));
            feed.tick(level, at, () -> "first", send);
            feed.tick(level, at, () -> "first", send);
            helper.assertTrue(got.equals(List.of("first")), "the same picture is sent once: " + got);
            feed.tick(level, at, () -> "second", send);
            helper.assertTrue(got.equals(List.of("first", "second")), "a changed picture is sent: " + got);
            standAt(player, Vec3.atBottomCenterOf(at).add(REACH * 4, 0, 0));
            feed.tick(level, at, () -> "second", send);
            helper.assertTrue(got.size() == 2, "out of reach, nothing is sent: " + got);
            standAt(player, Vec3.atBottomCenterOf(at).add(2, 0, 0));
            feed.tick(level, at, () -> "second", send);
            helper.assertTrue(got.equals(List.of("first", "second", "second")),
                    "back in reach, the picture is sent afresh: " + got);
        } finally {
            GameTestPlayers.leave(player);
        }
        helper.succeed();
    }

    private static void standAt(final ServerPlayer player, final Vec3 at) {
        player.setPos(at.x, at.y, at.z);
    }
}
