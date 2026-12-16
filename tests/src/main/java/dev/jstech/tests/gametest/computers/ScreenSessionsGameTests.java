/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.menu.DesktopMenu;
import dev.jstech.computers.menu.MonitorSessionMenu;
import dev.jstech.computers.operation.payload.ScreenSessions;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.testkit.gametest.GameTestPlayers;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Who is in front of a machine, as the machine finds them to hand them what it is doing: the players at one of its
 * plain screens (its self-test, its firmware, its start), and the players at any of its screens at all, its desktop
 * among them, each with the monitor they are looking at.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class ScreenSessionsGameTests {

    private static final String ARENA = "empty";
    private static final BlockPos COMPUTER = new BlockPos(5, 2, 2);
    private static final BlockPos MONITOR = new BlockPos(6, 2, 2);
    private static final BlockPos AT_MONITOR = new BlockPos(8, 2, 2);

    private ScreenSessionsGameTests() {
    }

    @GameTest(template = ARENA)
    public static void watchers_areThePlayersAtThatMachinesPlainScreens(final GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        world.placeRunningPersonalComputer(COMPUTER);
        world.placeMonitor(MONITOR, Direction.EAST);
        final BlockPos host = helper.absolutePos(COMPUTER);
        final BlockPos monitor = helper.absolutePos(MONITOR);
        final ServerPlayer player = GameTestPlayers.connected(helper, "watcher");
        try {
            standAt(helper, player, AT_MONITOR);
            player.containerMenu = new MonitorSessionMenu(1, player.getInventory(), IHostAddress.of(monitor),
                    IHostAddress.of(host),
                    HardwareEra.STANDARD, MonitorSessionMenu.Phase.FIRMWARE);
            helper.assertTrue(watched(level, host, player).equals(List.of(monitor)),
                    "the player at its firmware watches the machine on that monitor");
            helper.assertTrue(ScreenSessions.firstWatcher(level, IHostAddress.of(host)).isPresent(),
                    "and is the first watcher it finds");
            helper.assertTrue(watched(level, host.north(3), player).isEmpty(), "another machine has no watcher");
            helper.assertTrue(atMachine(level, host, player).equals(List.of(monitor)),
                    "a plain screen is a screen of the machine too");
            player.containerMenu = desktopOf(player, monitor, host);
            helper.assertTrue(watched(level, host, player).isEmpty(), "a desktop is not a plain screen");
            helper.assertTrue(atMachine(level, host, player).equals(List.of(monitor)),
                    "but at its desktop the player is at the machine, on that monitor");
            helper.assertTrue(atMachine(level, host.north(3), player).isEmpty(),
                    "and not at another machine");
        } finally {
            player.containerMenu = player.inventoryMenu;
            GameTestPlayers.leave(player);
        }
        helper.succeed();
    }

    /** The monitors {@code player} watches {@code host} on, at a plain screen. */
    private static List<BlockPos> watched(final ServerLevel level, final BlockPos host, final ServerPlayer player) {
        final List<BlockPos> monitors = new ArrayList<>();
        ScreenSessions.eachWatcher(level, IHostAddress.of(host), (who, monitor) -> {
            if (who == player) {
                monitors.add(monitor.blockPos());
            }
        });
        return monitors;
    }

    /** The monitors {@code player} is at {@code host} on, at any of its screens. */
    private static List<BlockPos> atMachine(final ServerLevel level, final BlockPos host, final ServerPlayer player) {
        final List<BlockPos> monitors = new ArrayList<>();
        ScreenSessions.eachAtMachine(level, IHostAddress.of(host), (who, monitor) -> {
            if (who == player) {
                monitors.add(monitor.blockPos());
            }
        });
        return monitors;
    }

    private static DesktopMenu desktopOf(final ServerPlayer player, final BlockPos monitor, final BlockPos host) {
        return new DesktopMenu(1, player.getInventory(), IHostAddress.of(monitor), IHostAddress.of(host),
                ResourceLocation.fromNamespaceAndPath("jsc", "frames_xp"), "Desk", 8192, 0);
    }

    private static void standAt(final GameTestHelper helper, final ServerPlayer player, final BlockPos relative) {
        final Vec3 at = helper.absoluteVec(Vec3.atBottomCenterOf(relative));
        player.setPos(at.x, at.y, at.z);
    }
}
