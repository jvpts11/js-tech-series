/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.blockentity.CraftingComputerBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.MonitorBlockEntity;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.internet.PortForward;
import dev.jstech.computers.internet.PortForwards;
import dev.jstech.computers.internet.PortProtocol;
import dev.jstech.computers.menu.DesktopMenu;
import dev.jstech.computers.operation.payload.GatewayManagerStatePayload;
import dev.jstech.computers.operation.payload.KnotActionPayload;
import dev.jstech.computers.operation.payload.KnotStatePayload;
import dev.jstech.computers.operation.payload.RequestGatewayManagerPayload;
import dev.jstech.computers.operation.payload.network.NetworkAddressingPayload;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.testkit.gametest.GameTestPlayers;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * What a machine answers a window says which window it is for, by the computer and what that window had picked, so two
 * windows open at once never take each other's; and what a window changes is told by what it is, so a list somebody
 * else changed meanwhile never has the wrong line of it changed.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class WindowAnswersGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 10;
    private static final ResourceLocation FRAMES_XP = ResourceLocation.fromNamespaceAndPath("jsc", "frames_xp");
    private static final BlockPos COMPUTER = new BlockPos(5, 2, 2);
    private static final BlockPos MONITOR = new BlockPos(6, 2, 2);
    private static final BlockPos AT_MONITOR = new BlockPos(8, 2, 2);
    private static final String SHOP = "shop";

    private WindowAnswersGameTests() {
    }

    /** Knot's answer names the working copy it was asked about, though the network keeps no hub at all. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void knot_answersTheWorkingCopyItWasAskedAbout(final GameTestHelper helper) {
        final CraftingComputerBlockEntity computer = benchWithMonitor(helper);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(shows(helper, computer.hostAddress())
                        && computer.networkUuid() != null, "the computer is on its network, with a monitor"))
                .thenExecuteAfter(SETTLE, () -> {
                    final ServerPlayer player = seated(helper, "knot-windows", computer.hostAddress());
                    try {
                        for (final String folder : List.of("progs/farm", "progs/quarry")) {
                            send(player, new KnotActionPayload(computer.hostAddress(), monitor(helper),
                                    KnotActionPayload.LOOK, new KnotActionPayload.Where("", folder), "", "", 0,
                                    List.of()));
                            final KnotStatePayload answer = sent(player, KnotStatePayload.class);
                            helper.assertTrue(answer != null, "Knot answers about " + folder);
                            helper.assertValueEqual(answer.asked(), folder, "the working copy the answer is about");
                            helper.assertValueEqual(answer.hostPos(), computer.hostAddress(),
                                    "the computer the answer is for");
                        }
                    } finally {
                        GameTestPlayers.leave(player);
                    }
                })
                .thenSucceed();
    }

    /** The Gateway Manager's answer names the Gateway its window had picked, one that is not there as well. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void gatewayManager_answersTheGatewayItWasAskedAbout(final GameTestHelper helper) {
        final CraftingComputerBlockEntity computer = benchWithMonitor(helper);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(shows(helper, computer.hostAddress()), "the monitor is linked"))
                .thenExecuteAfter(SETTLE, () -> {
                    final ServerPlayer player = seated(helper, "gateway-windows", computer.hostAddress());
                    try {
                        for (final long picked : new long[] {GatewayManagerStatePayload.NONE, 42L}) {
                            send(player, new RequestGatewayManagerPayload(computer.hostAddress(), picked));
                            final GatewayManagerStatePayload answer = sent(player, GatewayManagerStatePayload.class);
                            helper.assertTrue(answer != null, "the Gateway Manager answers about " + picked);
                            helper.assertTrue(answer.asked() == picked, "the answer is about the Gateway asked of, "
                                    + picked + "; got " + answer.asked());
                            helper.assertValueEqual(answer.hostPos(), computer.hostAddress(),
                                    "the computer the answer is for");
                        }
                    } finally {
                        GameTestPlayers.leave(player);
                    }
                })
                .thenSucceed();
    }

    /**
     * A port forwarding rule is edited and removed by its own port and protocol: with the rule above it taken out by
     * somebody else meanwhile, the one edited is still the one that changes, and an edit of the one taken out is
     * refused rather than put over another or added as a new one.
     */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void portRules_areToldByTheirPortWhenTheListHasMoved(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = mainframeWithMonitor(helper);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(shows(helper, mainframe.hostAddress())
                        && mainframe.networkUuid() != null, "the Mainframe owns its network, with a monitor"))
                .thenExecuteAfter(SETTLE, () -> {
                    final MinecraftServer server = helper.getLevel().getServer();
                    final NetworkUuid network = mainframe.networkUuid();
                    final ServerPlayer player = seated(helper, "port-rules", mainframe.hostAddress());
                    try {
                        for (final int port : new int[] {8001, 8002, 8003}) {
                            helper.assertTrue(PortForwards.put(server, network, -1, new PortForward("Rule " + port,
                                    port, PortProtocol.TCP, SHOP, 80, true)).isEmpty(), "rule " + port + " goes in");
                        }
                        // Somebody else takes the first one out while this player's list still shows all three.
                        PortForwards.remove(server, network, 0);
                        send(player, act(mainframe, "put_rule", "8002/TCP", "Moved", "9002", "tcp", SHOP, "80", "1"));
                        helper.assertValueEqual(outsidePorts(server, network), List.of(9002, 8003),
                                "the ports in force after the second rule is edited");
                        send(player, act(mainframe, "put_rule", "8001/TCP", "Late", "9001", "tcp", SHOP, "80", "1"));
                        helper.assertValueEqual(outsidePorts(server, network), List.of(9002, 8003),
                                "the ports in force after an edit of the rule that is gone");
                        final NetworkAddressingPayload answer = sent(player, NetworkAddressingPayload.class);
                        helper.assertTrue(answer != null && !answer.notice().english().isEmpty(),
                                "the player is told why the edit was refused");
                        send(player, act(mainframe, "remove_rule", "8003/TCP"));
                        helper.assertValueEqual(outsidePorts(server, network), List.of(9002),
                                "the ports in force after the third rule is removed");
                    } finally {
                        PortForwards.forget(server, network);
                        GameTestPlayers.leave(player);
                    }
                })
                .thenSucceed();
    }

    private static NetworkAddressingPayload.Act act(final MainframeBlockEntity mainframe, final String verb,
                                                    final String... args) {
        return new NetworkAddressingPayload.Act(mainframe.hostAddress(), verb, List.of(args));
    }

    private static List<Integer> outsidePorts(final MinecraftServer server, final NetworkUuid network) {
        return PortForwards.of(server, network).stream().map(PortForward::outside).toList();
    }

    /* The standard network's Crafting Computer, with a monitor beside it. */
    private static CraftingComputerBlockEntity benchWithMonitor(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final CraftingComputerBlockEntity computer = world.buildCraftingNetwork().cc();
        world.placeMonitor(MONITOR, Direction.EAST);
        return computer;
    }

    /* A Mainframe with a graphics card, whose ports a monitor beside it links to, and a system on its disk. */
    private static MainframeBlockEntity mainframeWithMonitor(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        world.setBlock(COMPUTER, ComputingModule.MAINFRAME.get());
        final MainframeBlockEntity machine = world.blockEntity(COMPUTER, MainframeBlockEntity.class);
        final ItemStackHandler inv = machine.getInventory();
        inv.setStackInSlot(MainframeBlockEntity.MOTHERBOARD_SLOT,
                new ItemStack(ComputingModule.MOTHERBOARD_MTX_S_2011.get()));
        inv.setStackInSlot(MainframeBlockEntity.CPU_SLOTS_START, new ItemStack(ComputingModule.CPU_SERVO_2620.get()));
        inv.setStackInSlot(MainframeBlockEntity.RAM_SLOTS_START, new ItemStack(ComputingModule.RAM_DDR3_8192.get()));
        inv.setStackInSlot(MainframeBlockEntity.PSU_SLOT, new ItemStack(ComputingModule.PSU_650G.get()));
        inv.setStackInSlot(MainframeBlockEntity.GPU_SLOTS_START, new ItemStack(ComputingModule.GPU_HD_7970.get()));
        inv.setStackInSlot(MainframeBlockEntity.DISK_SLOTS_START,
                new ItemStack(ComputingModule.disk(StorageTier.SSD, DiskSize.GB_500)));
        machine.installOs(FRAMES_XP);
        machine.togglePower();
        world.placeMonitor(MONITOR, Direction.EAST);
        return machine;
    }

    /* A player logged in and standing at the monitor, with that machine's desktop open on it. */
    private static ServerPlayer seated(final GameTestHelper helper, final String name, final IHostAddress host) {
        final ServerPlayer player = GameTestPlayers.connected(helper, name);
        final Vec3 place = helper.absoluteVec(Vec3.atBottomCenterOf(AT_MONITOR));
        player.setPos(place.x, place.y, place.z);
        player.containerMenu = new DesktopMenu(1, player.getInventory(), monitor(helper), host, FRAMES_XP, "Desk",
                8192, 0);
        return player;
    }

    private static IHostAddress monitor(final GameTestHelper helper) {
        return IHostAddress.of(helper.absolutePos(MONITOR));
    }

    private static boolean shows(final GameTestHelper helper, final IHostAddress machine) {
        return helper.getBlockEntity(MONITOR) instanceof MonitorBlockEntity monitor && monitor.shows(machine);
    }

    /* What {@code player}'s game sends the server, handled at once as this is the server's thread. */
    private static void send(final ServerPlayer player, final CustomPacketPayload payload) {
        player.connection.handleCustomPayload(new ServerboundCustomPayloadPacket(payload));
    }

    /* The last payload of that kind the server sent {@code player}'s game, or null. */
    private static <P extends CustomPacketPayload> P sent(final ServerPlayer player, final Class<P> kind) {
        final EmbeddedChannel channel = (EmbeddedChannel) player.connection.getConnection().channel();
        // The server sends a tick's packets out at its end; they are let out here, to be read.
        channel.flushOutbound();
        P last = null;
        for (final Object message : channel.outboundMessages()) {
            if (message instanceof ClientboundCustomPayloadPacket packet && kind.isInstance(packet.payload())) {
                last = kind.cast(packet.payload());
            }
        }
        return last;
    }
}
