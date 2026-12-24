/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.blockentity.HbwInterfaceBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.GpuSpec;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.item.ServerItem;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.operation.payload.NetworkMapPayload;
import dev.jstech.computers.operation.payload.NetworkNodeInfo;
import dev.jstech.computers.operation.payload.network.NetworkMapPayloads;
import dev.jstech.computers.operation.payload.network.NetworkPayloads;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.rack.NodeState;
import dev.jstech.core.jstechseries.network.ClusterNode;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.jstechseries.network.ServerNode;
import dev.jstech.core.util.ShortId;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.EraKit;
import dev.jstech.tests.testkit.computers.EraParts;
import dev.jstech.tests.testkit.computers.ServerStacks;
import dev.jstech.tests.testkit.computers.TestShell;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * A supercomputer's node on the network (computers/docs/design/servers-and-racks.md): one node beside a KVM switch in
 * an Advanced Supercomputer Rack, on an Advanced HBW Interface, whose backbone is the Transition's, to an Advanced
 * Mainframe. Once its fabric reaches an interface that is on a network, the node is a computer of it as a rack's server
 * is, with an address, a hostname, ping and ssh both ways, and it is no storage of it; it leaves with the fabric, its
 * bay and the cabinet, comes back with the address it had, and says why whenever it is not online.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class SupercomputerNodeNetworkGameTests {

    private static final String ARENA = "empty";
    private static final int TIMEOUT = 400;
    /* A few ticks: how long a node whose cable went has to leave its network. */
    private static final int A_FEW_TICKS = 6;

    private static final BlockPos MAINFRAME = new BlockPos(2, 2, 2);
    private static final BlockPos BACKBONE_A = new BlockPos(3, 2, 2);
    private static final BlockPos BACKBONE_B = new BlockPos(4, 2, 2);
    private static final BlockPos HUB = new BlockPos(5, 2, 2);
    private static final BlockPos FABRIC_A = new BlockPos(5, 2, 3);
    private static final BlockPos FABRIC_B = new BlockPos(5, 2, 4);
    // Its back, where the fabric comes in, is the row of blocks at z 5.
    private static final BlockPos RACK = new BlockPos(5, 2, 6);
    private static final int NODE_ROW = 0;
    private static final int KVM_ROW = 7;

    private SupercomputerNodeNetworkGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = TIMEOUT)
    public static void node_onAnInterfaceOfTheNetwork_isAComputerOfItAndNoStorage(final GameTestHelper helper) {
        final Machines machines = machines(helper);
        helper.startSequence()
                .thenWaitUntil(() -> assertOnTheNetwork(helper, machines))
                .thenExecute(() -> {
                    final ServerLevel level = helper.getLevel();
                    final NetworkUuid network = machines.network();
                    final NodeUuid node = machines.node();
                    helper.assertTrue(NetworkHosts.on(level, network).stream()
                            .filter(host -> host.node().equals(node)).count() == 1,
                            "the network's computers hold the node once");
                    helper.assertTrue(HostIndex.hostnameOf(level, network, machines.rack().hostnameOf(NODE_ROW))
                            .filter(host -> host.node().equals(node)).isPresent(), "it is found by its hostname");
                    helper.assertFalse(address(helper, machines).isEmpty(), "it has an address");
                    final NetworkSystem system = NetworkSystem.get(level);
                    helper.assertTrue(system.serversOf(network).stream().map(ServerNode::nodeUuid)
                            .noneMatch(node::equals), "it is none of the network's servers");
                    helper.assertTrue(system.clusterNodesOf(network).stream().map(ClusterNode::nodeUuid).toList()
                            .equals(List.of(node)), "it is the one node of its supercomputers");
                    helper.assertTrue(NetworkStorage.of(level, network).capacityOf(node) == 0L,
                            "and its disk is no room of the network's storage; it gives it "
                                    + NetworkStorage.of(level, network).capacityOf(node));
                    helper.assertTrue(machines.rack().nodeStateShown(NODE_ROW) == NodeState.ONLINE,
                            "its rack's window calls it online; it says " + machines.rack().nodeStateShown(NODE_ROW));
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = TIMEOUT)
    public static void node_andTheMainframeAnswerEachOther(final GameTestHelper helper) {
        final Machines machines = machines(helper);
        helper.startSequence()
                .thenWaitUntil(() -> assertOnTheNetwork(helper, machines))
                .thenExecute(() -> {
                    final String mainframe = machines.mainframe().hostname();
                    final String node = machines.rack().hostnameOf(NODE_ROW);
                    final List<String> there = TestShell.shell(helper, machines.rack(), "ping " + mainframe);
                    helper.assertTrue(TestShell.says(there, "Reply from"), "the Mainframe answers the node; got "
                            + there);
                    final List<String> back = TestShell.shell(helper, machines.mainframe(), "ping " + node);
                    helper.assertTrue(TestShell.says(back, "Reply from"), "the node answers the Mainframe; got "
                            + back);
                    final ICliComputer.OpResult in = new ServerCliComputer(machines.mainframe(), helper.getLevel())
                            .sshConnect(node);
                    helper.assertTrue(in.ok(), "a remote shell opens on the node; said " + in.message().english());
                    final ICliComputer.OpResult out = new ServerCliComputer(machines.rack(), helper.getLevel())
                            .sshConnect(mainframe);
                    helper.assertTrue(out.ok(), "and one on the Mainframe from it; said " + out.message().english());
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = TIMEOUT)
    public static void fabric_cut_takesTheNodeOffTheNetworkAndPutBackItHasTheSameAddress(
            final GameTestHelper helper) {
        final Machines machines = machines(helper);
        final String[] had = {""};
        final NetworkUuid[] on = new NetworkUuid[1];
        final long[] room = {0L};
        helper.startSequence()
                .thenWaitUntil(() -> assertOnTheNetwork(helper, machines))
                .thenExecute(() -> {
                    had[0] = address(helper, machines);
                    on[0] = machines.network();
                    room[0] = NetworkStorage.of(helper.getLevel(), on[0]).capacity();
                    helper.setBlock(FABRIC_A, Blocks.AIR);
                })
                .thenExecuteAfter(A_FEW_TICKS, () -> {
                    helper.assertTrue(machines.rack().unitHost(NODE_ROW).networkUuid() == null,
                            "with its fabric cut the node is on no network");
                    helper.assertTrue(NetworkSystem.get(helper.getLevel()).clusterNodesOf(on[0]).isEmpty()
                            && NetworkHosts.on(helper.getLevel(), on[0]).stream()
                            .noneMatch(host -> host.node().equals(machines.node())),
                            "and the network lists it no more");
                    helper.assertTrue(NetworkStorage.of(helper.getLevel(), on[0]).capacity() == room[0],
                            "its storage is as large without the node as it was with it, " + room[0]);
                    helper.assertTrue(machines.rack().nodeStateShown(NODE_ROW) == NodeState.NO_INTERFACE,
                            "its rack's window says its cable reaches no interface; it says "
                                    + machines.rack().nodeStateShown(NODE_ROW));
                    TestCables.lay(helper, FABRIC_A, ComputingModule.OSFP_CABLE);
                })
                .thenWaitUntil(() -> assertOnTheNetwork(helper, machines))
                .thenExecute(() -> helper.assertTrue(had[0].equals(address(helper, machines)),
                        "back on the network it has the address it had, " + had[0] + "; it has "
                                + address(helper, machines)))
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = TIMEOUT)
    public static void bay_switchedOffOrEmptied_takesTheNodeOffTheNetwork(final GameTestHelper helper) {
        final Machines machines = machines(helper);
        final NetworkUuid[] on = new NetworkUuid[1];
        helper.startSequence()
                .thenWaitUntil(() -> assertOnTheNetwork(helper, machines))
                .thenExecute(() -> {
                    on[0] = machines.network();
                    machines.rack().toggleBayPower(NODE_ROW);
                })
                .thenExecuteAfter(A_FEW_TICKS, () -> {
                    helper.assertTrue(nodesOn(helper, on[0]) == 0, "a node switched off is on no network");
                    helper.assertTrue(machines.rack().nodeStateShown(NODE_ROW) == NodeState.BAY_OFF,
                            "and its window says its bay is off");
                    machines.rack().toggleBayPower(NODE_ROW);
                })
                .thenWaitUntil(() -> helper.assertTrue(nodesOn(helper, on[0]) == 1, "switched on, it is back"))
                .thenExecute(() -> machines.rack().getServers().setStackInSlot(NODE_ROW, ItemStack.EMPTY))
                .thenExecuteAfter(A_FEW_TICKS, () -> helper.assertTrue(nodesOn(helper, on[0]) == 0,
                        "and out of the rack it is on none"))
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = TIMEOUT)
    public static void networkManager_listsTheNodeOnceAndHangsItFromItsSupercomputer(final GameTestHelper helper) {
        final Machines machines = machines(helper);
        helper.startSequence()
                .thenWaitUntil(() -> assertOnTheNetwork(helper, machines))
                .thenExecute(() -> {
                    final ServerLevel level = helper.getLevel();
                    final String id = ShortId.of(machines.node().asString());
                    final List<NetworkNodeInfo> listed = NetworkPayloads.collectNetworkManager(level,
                            machines.mainframe()).nodes().stream().filter(row -> row.id().equals(id)).toList();
                    helper.assertTrue(listed.size() == 1
                            && listed.getFirst().kind() == NetworkNodeInfo.KIND_SUPERCOMPUTER_NODE
                            && listed.getFirst().online() && listed.getFirst().storageTotalMb() == 0L,
                            "one row, a supercomputer's node, online, with no storage of the network; got " + listed);
                    final String supercomputer = ShortId.of(NetworkSystem.get(level)
                            .supercomputersOf(machines.network()).iterator().next().nodeUuid().asString());
                    final List<NetworkMapPayload.Node> drawn = NetworkMapPayloads.build(level, machines.mainframe())
                            .nodes().stream().filter(node -> node.id().equals(id)).toList();
                    helper.assertTrue(drawn.size() == 1 && drawn.getFirst().parent().equals(supercomputer),
                            "and once on the map, under its supercomputer; got " + drawn);
                })
                .thenSucceed();
    }

    /** Its way onto the network, a step at a time, and what its rack's window says of it at each. */
    @GameTest(template = ARENA, timeoutTicks = TIMEOUT)
    public static void nodeState_saysWhatKeepsTheNodeFromBeingOnline(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = rack(helper, false);
        helper.startSequence()
                .thenWaitUntil(() -> assertState(helper, rack, NodeState.NO_INTERFACE))
                .thenExecute(() -> {
                    helper.setBlock(HUB, ComputingModule.ADVANCED_HBW_INTERFACE.get());
                    fabric(helper);
                })
                .thenWaitUntil(() -> assertState(helper, rack, NodeState.NO_NETWORK))
                .thenExecute(() -> {
                    helper.assertTrue(rack.unitHost(NODE_ROW).networkUuid() == null, "with no Mainframe, no network");
                    mainframe(helper);
                    backbone(helper);
                })
                .thenWaitUntil(() -> assertState(helper, rack, NodeState.NO_SYSTEM))
                .thenExecute(() -> helper.assertTrue(rack.unitHost(NODE_ROW).installOs(TestWorldBuilder.DESKTOP_OS),
                        "Frames 11 goes on its disk"))
                .thenWaitUntil(() -> assertState(helper, rack, NodeState.ONLINE))
                .thenSucceed();
    }

    // The machines

    /* The whole of it standing and switched on, the Mainframe and the node both on Frames 11. */
    private static Machines machines(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = mainframe(helper);
        backbone(helper);
        helper.setBlock(HUB, ComputingModule.ADVANCED_HBW_INTERFACE.get());
        fabric(helper);
        return new Machines(mainframe, rack(helper, true));
    }

    /* The Transition's backbone between the Mainframe and the interface. */
    private static void backbone(final GameTestHelper helper) {
        TestCables.lay(helper, BACKBONE_A, ComputingModule.CX4_CABLE);
        TestCables.lay(helper, BACKBONE_B, ComputingModule.CX4_CABLE);
    }

    /* The Advanced's high compute cable between the interface and the rack's back. */
    private static void fabric(final GameTestHelper helper) {
        TestCables.lay(helper, FABRIC_A, ComputingModule.OSFP_CABLE);
        TestCables.lay(helper, FABRIC_B, ComputingModule.OSFP_CABLE);
    }

    private static MainframeBlockEntity mainframe(final GameTestHelper helper) {
        raise(helper, MAINFRAME, EraKit.ADVANCED.mainframe(), Direction.EAST);
        if (!(helper.getBlockEntity(MAINFRAME) instanceof MainframeBlockEntity mainframe)) {
            throw new IllegalStateException("no Mainframe at " + MAINFRAME);
        }
        final ItemStackHandler slots = mainframe.getInventory();
        final Item board = EraKit.ADVANCED.mainframeBoard();
        slots.setStackInSlot(MainframeBlockEntity.MOTHERBOARD_SLOT, new ItemStack(board));
        slots.setStackInSlot(MainframeBlockEntity.CPU_SLOTS_START, new ItemStack(EraParts.cpuFor(board)));
        slots.setStackInSlot(MainframeBlockEntity.COOLER_SLOTS_START,
                new ItemStack(EraParts.coolerFor(EraKit.ADVANCED.era())));
        slots.setStackInSlot(MainframeBlockEntity.RAM_SLOTS_START, new ItemStack(EraParts.ramFor(board)));
        slots.setStackInSlot(MainframeBlockEntity.PSU_SLOT,
                new ItemStack(EraParts.psuFor(EraKit.ADVANCED.era())));
        slots.setStackInSlot(MainframeBlockEntity.DISK_SLOTS_START,
                new ItemStack(EraParts.diskFor(EraKit.ADVANCED.era())));
        slots.setStackInSlot(MainframeBlockEntity.GPU_SLOTS_START,
                new ItemStack(EraParts.cardFor(board, GpuSpec.class)));
        if (!mainframe.installOs(TestWorldBuilder.DESKTOP_OS)) {
            throw new IllegalStateException("could not install Frames 11 on the Mainframe");
        }
        mainframe.togglePower();
        return mainframe;
    }

    /* The rack, its back on the fabric, with one node and a KVM switch, the node with a disk and maybe a system. */
    private static ServerRackBlockEntity rack(final GameTestHelper helper, final boolean system) {
        raise(helper, RACK, ComputingModule.ADVANCED_SUPERCOMPUTER_RACK.get(), Direction.SOUTH);
        if (!(helper.getBlockEntity(RACK) instanceof ServerRackBlockEntity rack)) {
            throw new IllegalStateException("no rack at " + RACK);
        }
        rack.getServers().setStackInSlot(NODE_ROW, ServerStacks.advancedSupercomputerNode());
        rack.getServers().setStackInSlot(KVM_ROW, new ItemStack(ComputingModule.ADVANCED_KVM_SWITCH.get()));
        if (!rack.insertDrive(NODE_ROW, new ItemStack(ComputingModule.disk(StorageTier.NVME, DiskSize.TB_1)))) {
            throw new IllegalStateException("the node took no drive");
        }
        if (system && !rack.unitHost(NODE_ROW).installOs(TestWorldBuilder.DESKTOP_OS)) {
            throw new IllegalStateException("could not install Frames 11 on the node");
        }
        return rack;
    }

    /* A big block set down and raised whole as a player's placing raises it. */
    private static void raise(final GameTestHelper helper, final BlockPos at, final Block block,
                              final Direction facing) {
        final BlockState state = block.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, facing);
        helper.setBlock(at, state);
        block.setPlacedBy(helper.getLevel(), helper.absolutePos(at), state, null, new ItemStack(block));
    }

    // What they are asked

    private static void assertOnTheNetwork(final GameTestHelper helper, final Machines machines) {
        final NetworkUuid network = machines.network();
        helper.assertTrue(network != null, "the Mainframe has its network");
        final NetworkUuid hub = helper.getBlockEntity(HUB) instanceof HbwInterfaceBlockEntity found
                ? found.networkUuid() : null;
        helper.assertTrue(network.equals(hub), "the Transition's backbone joins the Advanced interface to it; it is on "
                + hub);
        final NetworkUuid node = machines.rack().unitHost(NODE_ROW).networkUuid();
        helper.assertTrue(network.equals(node), "and the node is on its interface's network; it is on " + node);
        helper.assertTrue(machines.rack().unitRunning(NODE_ROW) && machines.mainframe().computerRunning(),
                "with both of them up");
    }

    private static void assertState(final GameTestHelper helper, final ServerRackBlockEntity rack,
                                    final NodeState state) {
        final NodeState now = rack.nodeStateShown(NODE_ROW);
        helper.assertTrue(now == state, "the node is " + state + "; it is " + now);
    }

    private static int nodesOn(final GameTestHelper helper, final NetworkUuid network) {
        return NetworkSystem.get(helper.getLevel()).clusterNodesOf(network).size();
    }

    /* The node's address on the network, or nothing while the network does not know it. */
    private static String address(final GameTestHelper helper, final Machines machines) {
        return HostIndex.nodeOf(helper.getLevel(), machines.network(), machines.node())
                .map(host -> host.address(helper.getLevel(), machines.network()).ipv4().toString()).orElse("");
    }

    /**
     * The machines of a test.
     *
     * @param mainframe the network's Mainframe
     * @param rack      the rack its supercomputer's one node is in
     */
    private record Machines(MainframeBlockEntity mainframe, ServerRackBlockEntity rack) {

        private NetworkUuid network() {
            return this.mainframe.networkUuid();
        }

        private NodeUuid node() {
            final UUID node = ServerItem.nodeUuid(this.rack.getServers().getStackInSlot(NODE_ROW));
            if (node == null) {
                throw new IllegalStateException("the node has no identity yet");
            }
            return new NodeUuid(node);
        }
    }
}
