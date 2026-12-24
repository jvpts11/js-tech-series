/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import com.mojang.authlib.GameProfile;
import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.menu.IMonitorMenu;
import dev.jstech.computers.remote.RemoteAccess;
import dev.jstech.computers.remote.RemoteConnect;
import dev.jstech.computers.remote.RemoteLocks;
import dev.jstech.computers.remote.RemoteProtocol;
import dev.jstech.computers.remote.RemoteSessions;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

/**
 * A remote desktop over the whole screen ends as its player closes it, with Esc as with the bar's button: the far
 * monitor is free again and the player acts on the far computer no more. While the far desktop is up it goes on, and
 * so does one drawn in a window, which lasts as its window does.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class RemoteScreenClosedGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 10;
    private static final ResourceLocation FRAMES_XP = ResourceLocation.fromNamespaceAndPath("jsc", "frames_xp");

    private RemoteScreenClosedGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void sessionOverTheWholeScreen_endsOnceItsScreenIsClosed(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        world.placeRunningMainframe(new BlockPos(1, 2, 2));
        TestCables.lay(helper, new BlockPos(2, 2, 2), ComputingModule.HBW_CABLE);
        helper.setBlock(new BlockPos(3, 2, 2), ComputingModule.PERSONAL_ROUTER.get());
        TestCables.lay(helper, new BlockPos(4, 2, 2), ComputingModule.ETHERNET_CABLE);
        TestCables.lay(helper, new BlockPos(4, 2, 3), ComputingModule.ETHERNET_CABLE);
        final PersonalComputerBlockEntity local = world.placeRunningPersonalComputer(new BlockPos(5, 2, 2),
                FRAMES_XP);
        final PersonalComputerBlockEntity far = world.placeRunningPersonalComputer(new BlockPos(5, 2, 3), FRAMES_XP);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final MinecraftServer server = helper.getLevel().getServer();
                    final ServerPlayer steve = player(helper);
                    try {
                        helper.assertTrue(RemoteConnect.setAccess(helper.getLevel(), far,
                                new RemoteAccess(true, List.of(), true)), "its Remote settings are written");
                        inAWindow(helper, server, steve, local, far);
                        overTheScreen(helper, server, steve, local, far);
                    } finally {
                        RemoteSessions.end(steve.getUUID());
                        server.getPlayerList().remove(steve);
                    }
                })
                .thenSucceed();
    }

    private static void inAWindow(final GameTestHelper helper, final MinecraftServer server, final ServerPlayer steve,
                                  final PersonalComputerBlockEntity local, final PersonalComputerBlockEntity far) {
        final IHostAddress near = Hosts.addressOf(local);
        final RemoteConnect.Outcome on = RemoteConnect.connect(helper.getLevel(), steve, local, near, far.hostname(),
                RemoteProtocol.RDP, true);
        helper.assertTrue(on.refusal() == null, "the session in a window starts; refused with " + on.refusal());
        lookTwice(server);
        helper.assertTrue(RemoteSessions.allows(steve, Hosts.addressOf(far)), "one in a window goes on");
        RemoteConnect.disconnect(helper.getLevel(), steve, near);
    }

    private static void overTheScreen(final GameTestHelper helper, final MinecraftServer server,
                                      final ServerPlayer steve, final PersonalComputerBlockEntity local,
                                      final PersonalComputerBlockEntity far) {
        final IHostAddress there = Hosts.addressOf(far);
        final RemoteConnect.Outcome on = RemoteConnect.connect(helper.getLevel(), steve, local, Hosts.addressOf(local),
                far.hostname(), RemoteProtocol.RDP);
        helper.assertTrue(on.refusal() == null, "the session starts; refused with " + on.refusal());
        helper.assertTrue(steve.containerMenu instanceof IMonitorMenu at && there.equals(at.hostAddress()),
                "the far desktop is on the screen");
        lookTwice(server);
        helper.assertTrue(RemoteSessions.allows(steve, there) && RemoteLocks.lockOf(there).locked(),
                "with the far desktop up it goes on, and keeps the far monitor");
        steve.closeContainer();
        RemoteSessions.endClosed(server);
        helper.assertTrue(RemoteSessions.allows(steve, there), "a screen may be giving way to another of its own");
        RemoteSessions.endClosed(server);
        helper.assertTrue(!RemoteSessions.allows(steve, there), "closed for good, the session is over");
        helper.assertTrue(!RemoteLocks.lockOf(there).locked(), "and the far monitor is free");
    }

    private static void lookTwice(final MinecraftServer server) {
        RemoteSessions.endClosed(server);
        RemoteSessions.endClosed(server);
    }

    /* A player whose connection takes the mod's payloads as a real one's does. */
    private static ServerPlayer player(final GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final CommonListenerCookie cookie = CommonListenerCookie.createInitial(new GameProfile(UUID.randomUUID(),
                "steve"), false);
        final ServerPlayer player = new ServerPlayer(level.getServer(), level, cookie.gameProfile(),
                cookie.clientInformation());
        final Connection connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        NetworkRegistry.configureMockConnection(connection);
        level.getServer().getPlayerList().placeNewPlayer(connection, player, cookie);
        for (int id = 0; id <= 8; id++) {
            player.connection.handleAcceptTeleportPacket(new ServerboundAcceptTeleportationPacket(id));
        }
        player.setGameMode(GameType.SURVIVAL);
        final Vec3 there = helper.absoluteVec(Vec3.atBottomCenterOf(new BlockPos(5, 2, 1)));
        player.moveTo(there.x, there.y, there.z, 0, 0);
        return player;
    }
}
