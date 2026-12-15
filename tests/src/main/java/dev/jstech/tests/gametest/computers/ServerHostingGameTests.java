/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import static dev.jstech.tests.testkit.computers.NetworkFixtures.runIql;
import static dev.jstech.tests.testkit.computers.NetworkFixtures.seededRack;
import static dev.jstech.tests.testkit.computers.NetworkFixtures.storageNetwork;

import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.item.ServerItem;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.operation.payload.network.NetworkLookup;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.iql.IqlTable;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.jstechseries.network.ServerNode;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * What hosting a server means to the network, as a rack does it: the server joins the network at its address (the
 * block it stands in and its row), leaves it when it is pulled, when its cable is cut, keeps its identity when it moves
 * to another row, is named and read by the network, and keeps its bay's switch through a save. The Floor Server is
 * held to the same.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class ServerHostingGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 6;
    private static final BlockPos RACK = new BlockPos(3, 2, 2);
    private static final BlockPos CABLE = new BlockPos(2, 2, 2);
    /* A row clear of the seeded server's, for a second one. */
    private static final int SECOND_ROW = 4;
    private static final ResourceLocation DEBIAN = ResourceLocation.fromNamespaceAndPath("jsc", "debian");

    private ServerHostingGameTests() {
    }

    @GameTest(template = ARENA)
    public static void rackServer_registersAtItsRowsAddress(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = storageNetwork(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final ServerNode server = soleServer(helper, mainframe);
                    final NetworkSystem.ServerLocation at = NetworkSystem.get(helper.getLevel())
                            .locationOf(server.nodeUuid()).orElse(null);
                    helper.assertTrue(at != null, "the network knows where its server stands");
                    helper.assertTrue(at.rackPos() == helper.absolutePos(RACK).asLong() && at.slot() == 0,
                            "at its rack and its row: " + at);
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void rackServer_pulledFromItsRow_leavesTheNetwork(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = storageNetwork(helper);
        final NodeUuid[] node = new NodeUuid[1];
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    node[0] = soleServer(helper, mainframe).nodeUuid();
                    seededRack(helper).getServers().setStackInSlot(0, ItemStack.EMPTY);
                })
                .thenExecuteAfter(SETTLE, () -> {
                    final NetworkSystem network = NetworkSystem.get(helper.getLevel());
                    helper.assertTrue(network.serversOf(mainframe.networkUuid()).isEmpty(),
                            "a server pulled from its row leaves the network");
                    helper.assertTrue(network.locationOf(node[0]).isEmpty(), "and the network forgets where it was");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void rackServer_cableCut_leavesTheNetwork(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = storageNetwork(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    soleServer(helper, mainframe);
                    helper.setBlock(CABLE, Blocks.AIR);
                })
                .thenExecuteAfter(SETTLE, () -> helper.assertTrue(NetworkSystem.get(helper.getLevel())
                        .serversOf(mainframe.networkUuid()).isEmpty(),
                        "a server whose cable is cut leaves the network"))
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void rackServer_movedToAnotherRow_keepsItsIdentity(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = storageNetwork(helper);
        final UUID[] identity = new UUID[1];
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    soleServer(helper, mainframe);
                    final ServerRackBlockEntity rack = seededRack(helper);
                    final ItemStack server = rack.getServers().getStackInSlot(0).copy();
                    identity[0] = ServerItem.nodeUuid(server);
                    helper.assertTrue(identity[0] != null, "a registered server carries its identity on the item");
                    rack.getServers().setStackInSlot(0, ItemStack.EMPTY);
                    rack.getServers().setStackInSlot(2, server);
                })
                .thenExecuteAfter(SETTLE, () -> {
                    final ServerNode server = soleServer(helper, mainframe);
                    helper.assertTrue(server.nodeUuid().value().equals(identity[0]),
                            "moved to another row, it is the same server on the network");
                    helper.assertTrue(NetworkSystem.get(helper.getLevel()).locationOf(server.nodeUuid())
                            .map(at -> at.slot() == 2).orElse(false), "now addressed at its new row");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void rackServer_isNamedAndReadByTheNetwork(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = storageNetwork(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final ServerNode server = soleServer(helper, mainframe);
                    seededRack(helper).getServerStorage(0).insert(Items.COBBLESTONE, 200);
                    final String label = NetworkLookup.serverLabel(helper.getLevel(), server.nodeUuid());
                    helper.assertTrue(label != null && !label.isBlank(), "the network names its server: " + label);
                    final NetworkStorage storage = NetworkStorage.of(helper.getLevel(), mainframe.networkUuid());
                    final long used = storage.usedOf(server.nodeUuid());
                    final long capacity = storage.capacityOf(server.nodeUuid());
                    helper.assertTrue(used > 0 && capacity > used,
                            "and reads what it holds, " + used + " of " + capacity);
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void rackServer_baySwitchAndIdentitySurviveASave(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = storageNetwork(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    soleServer(helper, mainframe);
                    final ServerRackBlockEntity rack = seededRack(helper);
                    final UUID identity = ServerItem.nodeUuid(rack.getServers().getStackInSlot(0));
                    rack.setBayPower(0, false);
                    final HolderLookup.Provider registries = helper.getLevel().registryAccess();
                    final CompoundTag saved = rack.saveWithoutMetadata(registries);
                    rack.loadWithComponents(saved, registries);
                    helper.assertFalse(rack.bayPowerOn(0), "the bay's switch stays off through a save");
                    helper.assertTrue(identity != null
                            && identity.equals(ServerItem.nodeUuid(rack.getServers().getStackInSlot(0))),
                            "and the server keeps its identity");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void rackServers_eachShowTheirOwnSystemInTheComputersTable(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = storageNetwork(helper);
        final ServerRackBlockEntity rack = seededRack(helper);
        TestWorldBuilder.mountDefaultServer(rack, SECOND_ROW);
        rack.unitHost(SECOND_ROW).installOs(DEBIAN);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final IqlTable computers = runIql(mainframe, new ServerCliComputer(mainframe, helper.getLevel()),
                            "QUERY computers").table();
                    final String bare = osOf(helper, computers, labelAt(helper, rack, 0));
                    final String installed = osOf(helper, computers, labelAt(helper, rack, SECOND_ROW));
                    helper.assertTrue(bare.isEmpty(), "the server with no system shows none, not its neighbour's: "
                            + bare);
                    helper.assertFalse(installed.isEmpty(), "the one with Debian shows it");
                })
                .thenSucceed();
    }

    /* The name the network shows for the server in {@code row} of {@code rack}. */
    private static String labelAt(final GameTestHelper helper, final ServerRackBlockEntity rack, final int row) {
        final UUID node = ServerItem.nodeUuid(rack.getServers().getStackInSlot(row));
        helper.assertTrue(node != null, "the server in row " + row + " has its identity");
        return NetworkLookup.serverLabel(helper.getLevel(), new NodeUuid(node));
    }

    /* The {@code os} cell of the {@code computers} row named {@code name}, failing the test if there is none. */
    private static String osOf(final GameTestHelper helper, final IqlTable table, final String name) {
        for (int row = 0; row < table.rows().size(); row++) {
            if (name.equals(table.cell(row, "name").english())) {
                return table.cell(row, "os").english();
            }
        }
        helper.fail("the computers table lists " + name + ": " + table.rows());
        return "";
    }

    /* The network's one server, failing the test if there is none or more. */
    private static ServerNode soleServer(final GameTestHelper helper, final MainframeBlockEntity mainframe) {
        final NetworkUuid network = mainframe.networkUuid();
        helper.assertTrue(network != null, "the Mainframe owns a network");
        final List<ServerNode> servers = NetworkSystem.get(helper.getLevel()).serversOf(network);
        helper.assertTrue(servers.size() == 1, "the network has its one server: " + servers.size());
        return servers.getFirst();
    }
}
