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
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.remote.RemoteConnect;
import dev.jstech.computers.remote.RemoteProtocol;
import dev.jstech.computers.remote.RemoteSessions;
import dev.jstech.computers.remote.TeamPeeker;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import io.netty.channel.embedded.EmbeddedChannel;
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
 * TeamPeeker (computers/docs/design/programs.md): a partner is reached by its name and its one-time code, and only
 * while it runs TeamPeeker; a File transfer sees the partner's disk from here; a licence file loads once its seal
 * matches, and one changed by hand does not.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class TeamPeekerGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 10;
    private static final ResourceLocation FRAMES_XP = ResourceLocation.fromNamespaceAndPath("jsc", "frames_xp");

    private TeamPeekerGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void peek_reachesAPartnerByItsNameAndCode(final GameTestHelper helper) {
        final Pair pair = wire(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final ServerPlayer steve = player(helper, "steve");
                    final IHostAddress farAddress = Hosts.addressOf(pair.far());
                    pair.local().console().install(TeamPeeker.PROGRAM);
                    final RemoteConnect.Outcome notThere = RemoteConnect.peek(helper.getLevel(), steve, pair.local(),
                            pair.far().hostname(), "1 23 45", false);
                    helper.assertTrue(notThere.refusal() != null, "a partner without TeamPeeker is not reached");
                    pair.far().console().install(TeamPeeker.PROGRAM);
                    final String code = TeamPeeker.newCode(helper.getLevel(), farAddress);
                    final RemoteConnect.Outcome wrong = RemoteConnect.peek(helper.getLevel(), steve, pair.local(),
                            pair.far().hostname(), code.equals("0 00 00") ? "1 11 11" : "0 00 00", false);
                    helper.assertTrue(wrong.refusal() != null, "a wrong code is turned away");
                    final RemoteConnect.Outcome right = RemoteConnect.peek(helper.getLevel(), steve, pair.local(),
                            pair.far().hostname(), code.replace(" ", ""), false);
                    helper.assertTrue(right.refusal() == null && farAddress.equals(right.far())
                                    && right.opening() != null,
                            "the right code, spaces or not, reaches the partner's desktop; refused with "
                                    + right.refusal());
                    helper.assertTrue(RemoteSessions.of(steve.getUUID()).map(session -> session.protocol()
                            == RemoteProtocol.TEAMPEEKER).orElse(false), "the session is TeamPeeker's");
                    helper.getLevel().getServer().getPlayerList().remove(steve);
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void transfer_seesThePartnersDiskFromHere(final GameTestHelper helper) {
        final Pair pair = wire(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final ServerPlayer steve = player(helper, "steve");
                    pair.local().console().install(TeamPeeker.PROGRAM);
                    pair.far().console().install(TeamPeeker.PROGRAM);
                    final ServerCliComputer there = new ServerCliComputer(pair.far(), helper.getLevel());
                    helper.assertTrue(there.writeFile("C:\\rig-config.sgs", "rig").ok(), "a file is on the partner");
                    final String code = TeamPeeker.newCode(helper.getLevel(), Hosts.addressOf(pair.far()));
                    final RemoteConnect.Outcome files = RemoteConnect.peek(helper.getLevel(), steve, pair.local(),
                            pair.far().hostname(), code, true);
                    helper.assertTrue(files.refusal() == null && files.opening() == null,
                            "a File transfer starts, with no desktop to draw; refused with " + files.refusal());
                    final ServerCliComputer here = new ServerCliComputer(pair.local(), helper.getLevel());
                    final String path = "\\\\" + pair.far().hostname() + "\\C\\rig-config.sgs";
                    helper.assertTrue("rig".equals(here.readFile(path).message().english()),
                            "this computer reads the partner's disk; got " + here.readFile(path).message());
                    RemoteSessions.end(steve.getUUID());
                    helper.assertTrue(!here.readFile(path).ok(), "and no longer once it is over");
                    helper.getLevel().getServer().getPlayerList().remove(steve);
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void licence_loadsWhenSealedAndNotWhenChanged(final GameTestHelper helper) {
        final Pair pair = wire(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final ServerCliComputer shell = new ServerCliComputer(pair.local(), helper.getLevel());
                    helper.assertTrue(TeamPeeker.licenceOf(helper.getLevel(), pair.local()).isEmpty(),
                            "a computer starts on the free licence");
                    final String forged = TeamPeeker.licenceFile("Mesa Works").replace("Mesa Works", "Me");
                    helper.assertTrue(shell.writeMade("C:\\forged.lic", forged).ok(), "a changed licence is written");
                    helper.assertTrue(TeamPeeker.load(helper.getLevel(), pair.local(), "C:\\forged.lic").licence()
                            == null, "a licence changed by hand does not load");
                    helper.assertTrue(shell.writeMade("C:\\teampeeker.lic", TeamPeeker.licenceFile("Mesa Works"))
                            .ok(), "the licence from the stick is copied over");
                    final TeamPeeker.Loaded loaded = TeamPeeker.load(helper.getLevel(), pair.local(),
                            "C:\\teampeeker.lic");
                    helper.assertTrue(loaded.licence() != null && "Mesa Works".equals(loaded.licence().licensee()),
                            "the sealed licence loads; refused with " + loaded.refusal());
                    helper.assertTrue(TeamPeeker.licenceOf(helper.getLevel(), pair.local())
                            .map(TeamPeeker.Licence::licensee).filter("Mesa Works"::equals).isPresent(),
                            "and the computer's TeamPeeker keeps it");
                })
                .thenSucceed();
    }

    /* Two Frames XP computers on one network, behind the Mainframe's router. */
    private static Pair wire(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        world.placeRunningMainframe(new BlockPos(1, 2, 2));
        TestCables.lay(helper, new BlockPos(2, 2, 2), ComputingModule.HBW_CABLE);
        helper.setBlock(new BlockPos(3, 2, 2), ComputingModule.PERSONAL_ROUTER.get());
        TestCables.lay(helper, new BlockPos(4, 2, 2), ComputingModule.ETHERNET_CABLE);
        TestCables.lay(helper, new BlockPos(4, 2, 3), ComputingModule.ETHERNET_CABLE);
        return new Pair(world.placeRunningPersonalComputer(new BlockPos(5, 2, 2), FRAMES_XP),
                world.placeRunningPersonalComputer(new BlockPos(5, 2, 3), FRAMES_XP));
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

    /** The two computers: the one peeking, and the partner. */
    private record Pair(PersonalComputerBlockEntity local, PersonalComputerBlockEntity far) {
    }
}
