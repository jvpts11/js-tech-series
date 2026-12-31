/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.desktop.MachineAddressPayload;
import dev.jstech.computers.operation.payload.desktop.MachineAddressPayloads;
import dev.jstech.computers.operation.payload.network.RemoteSessionWatch;
import dev.jstech.computers.remote.RemoteConnect;
import dev.jstech.computers.remote.RemoteTargets;
import dev.jstech.computers.remote.ServerControllers;
import dev.jstech.computers.remote.TeamPeeker;
import dev.jstech.core.text.Text;
import dev.jstech.testkit.gametest.GameTestPlayers;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * A server in a rack reaches other computers, and is reached by them, as a machine that is its own block does
 * (computers/docs/design/programs.md): its remote desktop programs are offered the computers of its network, it finds
 * a server's management controller by its name, its Address page says its name and address, and its TeamPeeker is
 * peeked at by the code it shows. Another server of its own rack is refused it, since the rack shows one at a time.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class RackRemoteDesktopGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 10;
    /* The rows of a rack's two servers, the KVM Switch between them. */
    private static final int FIRST = 0;
    private static final int SECOND = 2;

    private RackRemoteDesktopGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void rackServer_isOfferedTheComputersOfItsNetwork(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe =
                TestWorldBuilder.forGameTest(helper).placeRunningMainframe(new BlockPos(1, 2, 2));
        final ServerRackBlockEntity rack = rackBeside(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(mainframe.networkUuid() != null && mainframe.networkUuid()
                            .equals(rack.networkUuid()), "the rack's server is on the Mainframe's network");
                    final List<RemoteTargets.Target> offered = RemoteTargets.of(helper.getLevel(), rack);
                    final String own = rack.hostnameOf(FIRST).toLowerCase(Locale.ROOT) + ".";
                    helper.assertTrue(!offered.isEmpty(),
                            "a rack's server is offered the computers of its network, the Mainframe among them");
                    helper.assertTrue(offered.stream().noneMatch(target -> target.fullName().startsWith(own)),
                            "and is not offered itself; got " + offered);
                    helper.assertTrue(ServerControllers.find(helper.getLevel(), rack,
                            rack.hostnameOf(FIRST) + ServerControllers.SUFFIX).isPresent(),
                            "a rack's server finds a management controller by its name");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void rackServer_saysItsNameAndAddress(final GameTestHelper helper) {
        TestWorldBuilder.forGameTest(helper).placeRunningMainframe(new BlockPos(1, 2, 2));
        final ServerRackBlockEntity rack = rackBeside(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final MachineAddressPayload page = MachineAddressPayloads.collect(helper.getLevel(), rack,
                            Text.EMPTY);
                    helper.assertTrue(page.fqdn().startsWith(rack.hostnameOf(FIRST) + ".") && !page.ipv4().isEmpty(),
                            "the server's own name and address; got " + page);
                    helper.assertTrue(!page.taken().contains(rack.hostnameOf(FIRST)),
                            "a rename is not told the server's own name is taken; got " + page.taken());
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void rackServer_isPeekedAtByTheCodeItShows(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final ServerPlayer steve = GameTestPlayers.connected(helper, "peek_rack");
                    final IHostAddress there = Hosts.addressOf(net.rack());
                    net.cc().console().install(TeamPeeker.PROGRAM);
                    net.rack().unitHost(FIRST).console().install(TeamPeeker.PROGRAM);
                    final String code = TeamPeeker.newCode(helper.getLevel(), there);
                    final RemoteConnect.Outcome on = RemoteConnect.peek(helper.getLevel(), steve, net.cc(),
                            net.rack().hostnameOf(FIRST), code, true);
                    helper.assertTrue(on.refusal() == null && there.equals(on.far()),
                            "a server in a rack is a partner like any other; refused with " + on.refusal());
                    helper.assertTrue(RemoteSessionWatch.goesOn(steve), "and the session goes on");
                    GameTestPlayers.leave(steve);
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void rackServer_doesNotReachAnotherOfItsOwnRack(final GameTestHelper helper) {
        TestWorldBuilder.forGameTest(helper).placeRunningMainframe(new BlockPos(1, 2, 2));
        final ServerRackBlockEntity rack = rackBeside(helper);
        rack.getServers().setStackInSlot(FIRST + 1, new ItemStack(ComputingModule.KVM_SWITCH.get()));
        TestWorldBuilder.mountDefaultServer(rack, SECOND);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final ServerPlayer steve = GameTestPlayers.connected(helper, "peek_same_rack");
                    helper.assertValueEqual(rack.shownRow(), FIRST, "the server the rack shows");
                    rack.unitHost(FIRST).console().install(TeamPeeker.PROGRAM);
                    rack.unitHost(SECOND).console().install(TeamPeeker.PROGRAM);
                    final RemoteConnect.Outcome refused = RemoteConnect.peek(helper.getLevel(), steve, rack,
                            rack.hostnameOf(SECOND), "0 00 00", false);
                    helper.assertTrue(refused.refusal() != null && refused.refusal().english().contains("own rack"),
                            "its own rack shows one server at a time, and it says so; got " + refused.refusal());
                    helper.assertValueEqual(rack.shownRow(), FIRST, "the server the rack still shows");
                    GameTestPlayers.leave(steve);
                })
                .thenSucceed();
    }

    /* A rack with one server, on the backbone cable east of the Mainframe. */
    private static ServerRackBlockEntity rackBeside(final GameTestHelper helper) {
        TestCables.lay(helper, new BlockPos(2, 2, 2), ComputingModule.HBW_CABLE);
        return TestWorldBuilder.forGameTest(helper).placeSeededRack(new BlockPos(3, 2, 2), Direction.EAST);
    }
}
