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
import dev.jstech.computers.operation.payload.network.RemotePayload;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.remote.RemoteAccess;
import dev.jstech.computers.remote.RemoteConnect;
import dev.jstech.computers.remote.RemoteLocks;
import dev.jstech.computers.remote.RemoteProtocol;
import dev.jstech.computers.remote.RemoteSessions;
import dev.jstech.computers.remote.RemoteTargets;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

/**
 * Remote desktop (computers/docs/design/programs.md): a desktop computer turns a connection away until its Remote
 * settings allow it, then the player's session reaches it, an RDP session keeps a second player out, and the computer
 * connected to is remembered first among the ones offered. A session in a window hands the near desktop what it needs
 * to draw the far one, and lets the player act on the far computer from the near one's screen.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class RemoteDesktopGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 10;
    private static final ResourceLocation FRAMES_XP = ResourceLocation.fromNamespaceAndPath("jsc", "frames_xp");

    private RemoteDesktopGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void connect_isRefusedUntilAllowedThenStartsASessionThatKeepsOthersOut(final GameTestHelper helper) {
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
                    final ServerPlayer steve = player(helper, "steve");
                    final IHostAddress screen = Hosts.addressOf(local);
                    final RemoteConnect.Outcome refused = RemoteConnect.connect(helper.getLevel(), steve, local,
                            screen, far.hostname(), RemoteProtocol.RDP);
                    helper.assertTrue(refused.refusal() != null && refused.far() == null,
                            "a desktop computer turns the connection away until its owner allows it");
                    helper.assertTrue(RemoteConnect.setAccess(helper.getLevel(), far,
                            new RemoteAccess(true, List.of(), true)), "its Remote settings are written");
                    final RemoteConnect.Outcome on = RemoteConnect.connect(helper.getLevel(), steve, local, screen,
                            far.hostname(), RemoteProtocol.RDP);
                    helper.assertTrue(on.refusal() == null && Hosts.addressOf(far).equals(on.far()),
                            "allowed, the session starts; refused with " + on.refusal());
                    helper.assertTrue(RemoteSessions.allows(steve, Hosts.addressOf(far)),
                            "the session lets the player act on the far computer");
                    helper.assertTrue(RemoteSessions.locking(Hosts.addressOf(far)).isPresent(),
                            "an RDP session locks the far monitor");
                    final ServerPlayer alex = player(helper, "alex");
                    final RemoteConnect.Outcome second = RemoteConnect.connect(helper.getLevel(), alex, local,
                            screen, far.hostname(), RemoteProtocol.RDP);
                    helper.assertTrue(second.refusal() != null, "a second RDP session is turned away while one is on");
                    helper.assertTrue(RemoteTargets.of(helper.getLevel(), local).getFirst().recent(),
                            "the computer connected to is offered first");
                    RemoteConnect.disconnect(helper.getLevel(), steve, screen);
                    helper.assertTrue(!RemoteSessions.allows(steve, Hosts.addressOf(far)),
                            "disconnecting ends the session");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void connect_inAWindowHandsTheFarDesktopToTheNearOne(final GameTestHelper helper) {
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
                    final ServerPlayer steve = player(helper, "steve");
                    final IHostAddress screen = Hosts.addressOf(local);
                    final IHostAddress farAddress = Hosts.addressOf(far);
                    helper.assertTrue(RemoteConnect.setAccess(helper.getLevel(), far,
                            new RemoteAccess(true, List.of(), true)), "its Remote settings are written");
                    final RemoteConnect.Outcome on = RemoteConnect.connect(helper.getLevel(), steve, local, screen,
                            far.hostname(), RemoteProtocol.RDP, true);
                    helper.assertTrue(on.refusal() == null && farAddress.equals(on.far()),
                            "the session in a window starts; refused with " + on.refusal());
                    helper.assertTrue(on.opening() != null && FRAMES_XP.equals(on.opening().osId()),
                            "the window is told the far computer's system, to draw its desktop");
                    helper.assertTrue(RemoteSessions.windowedTo(steve, farAddress),
                            "the session is one in a window");
                    helper.assertTrue(RemoteSessions.windowedOn(steve, screen, farAddress),
                            "from the near desktop, the player acts on the far computer");
                    helper.assertTrue(!RemoteSessions.windowedOn(steve, farAddress, screen),
                            "the far desktop is not a way back into the near one");
                    RemoteConnect.disconnect(helper.getLevel(), steve, screen);
                    helper.assertTrue(!RemoteSessions.windowedTo(steve, farAddress),
                            "disconnecting ends the session");
                    helper.getLevel().getServer().getPlayerList().remove(steve);
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void lock_saysWhoAndSigningInThereEndsTheSession(final GameTestHelper helper) {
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
                    final ServerPlayer steve = player(helper, "steve");
                    final IHostAddress screen = Hosts.addressOf(local);
                    final IHostAddress farAddress = Hosts.addressOf(far);
                    helper.assertTrue(!RemoteLocks.lockOf(farAddress).locked(), "a computer nobody is on is free");
                    helper.assertTrue(RemoteConnect.setAccess(helper.getLevel(), far,
                            new RemoteAccess(true, List.of(), true)), "its Remote settings are written");
                    final RemoteConnect.Outcome on = RemoteConnect.connect(helper.getLevel(), steve, local, screen,
                            far.hostname(), RemoteProtocol.RDP, true);
                    helper.assertTrue(on.refusal() == null, "the session starts; refused with " + on.refusal());
                    final RemotePayload.Lock lock = RemoteLocks.lockOf(farAddress);
                    helper.assertTrue(lock.locked() && "steve".equals(lock.who()),
                            "the far monitor is locked by steve; got " + lock);
                    helper.assertTrue(lock.fromFull().startsWith(local.hostname().toLowerCase(Locale.ROOT) + "."),
                            "it says the full name of the computer he came from; got " + lock.fromFull());
                    RemoteLocks.signIn(helper.getLevel(), farAddress);
                    helper.assertTrue(!RemoteSessions.allows(steve, farAddress),
                            "signing in at the far monitor ends the session");
                    helper.assertTrue(!RemoteLocks.lockOf(farAddress).locked(), "and frees the monitor");
                    helper.getLevel().getServer().getPlayerList().remove(steve);
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void connect_isRefusedWhileTheRemoteServicesAreOff(final GameTestHelper helper) {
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
                    final ServerPlayer steve = player(helper, "steve");
                    helper.assertTrue(RemoteConnect.setAccess(helper.getLevel(), far,
                            new RemoteAccess(true, List.of(), true)), "its Remote settings are written");
                    far.console().settings().setRemoteAllowed(false);
                    final RemoteConnect.Outcome off = RemoteConnect.connect(helper.getLevel(), steve, local,
                            Hosts.addressOf(local), far.hostname(), RemoteProtocol.RDP);
                    helper.assertTrue(off.refusal() != null && off.far() == null,
                            "with its remote services switched off, nothing answers on port 3389");
                    helper.getLevel().getServer().getPlayerList().remove(steve);
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void pcElsewhere_callsOnlyAHostWaitingForCalls(final GameTestHelper helper) {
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
                    final ServerPlayer steve = player(helper, "steve");
                    final IHostAddress screen = Hosts.addressOf(local);
                    final RemoteConnect.Outcome waiting = RemoteConnect.connect(helper.getLevel(), steve, local,
                            screen, far.hostname(), RemoteProtocol.PC_ELSEWHERE, true);
                    helper.assertTrue(waiting.refusal() != null,
                            "a computer without PC Elsewhere is not waiting for calls");
                    far.console().install("jsc:pc_elsewhere");
                    final RemoteConnect.Outcome called = RemoteConnect.connect(helper.getLevel(), steve, local,
                            screen, far.hostname(), RemoteProtocol.PC_ELSEWHERE, true);
                    helper.assertTrue(called.refusal() == null && Hosts.addressOf(far).equals(called.far()),
                            "with it, the host takes the call; refused with " + called.refusal());
                    helper.assertTrue(RemoteSessions.locking(Hosts.addressOf(far)).isEmpty(),
                            "and both see its screen: nothing locks it");
                    RemoteConnect.disconnect(helper.getLevel(), steve, screen);
                    helper.getLevel().getServer().getPlayerList().remove(steve);
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void drives_showTheNearDiskOnTheFarComputerForTheSession(final GameTestHelper helper) {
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
                    final ServerPlayer steve = player(helper, "steve");
                    final IHostAddress screen = Hosts.addressOf(local);
                    final ServerCliComputer near = new ServerCliComputer(local, helper.getLevel());
                    helper.assertTrue(near.writeFile("C:\\notes.txt", "from here").ok(), "a file is on the near disk");
                    helper.assertTrue(RemoteConnect.setAccess(helper.getLevel(), far,
                            new RemoteAccess(true, List.of(), true)), "its Remote settings are written");
                    final RemoteConnect.Outcome on = RemoteConnect.connect(helper.getLevel(), steve, local, screen,
                            far.hostname(), RemoteProtocol.RDP, true, true);
                    helper.assertTrue(on.refusal() == null, "the session starts; refused with " + on.refusal());
                    final ServerCliComputer there = new ServerCliComputer(far, helper.getLevel());
                    final String drive = "\\\\" + local.hostname() + "\\C\\notes.txt";
                    helper.assertTrue("from here".equals(there.readFile(drive).message().english()),
                            "the far computer reads the near disk as C on it; got " + there.readFile(drive).message());
                    RemoteConnect.disconnect(helper.getLevel(), steve, screen);
                    helper.assertTrue(!there.readFile(drive).ok(), "and no longer once the session is over");
                    helper.getLevel().getServer().getPlayerList().remove(steve);
                })
                .thenSucceed();
    }

    /* A player of that name, whose connection takes the mod's payloads as a real one's does. */
    private static ServerPlayer player(final GameTestHelper helper, final String name) {
        final ServerLevel level = helper.getLevel();
        final CommonListenerCookie cookie = CommonListenerCookie.createInitial(new GameProfile(UUID.randomUUID(),
                name), false);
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
