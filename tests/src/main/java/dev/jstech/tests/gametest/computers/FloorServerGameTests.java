/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import static dev.jstech.tests.testkit.computers.NetworkFixtures.placeRunningMainframe;

import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.HouseParts;
import dev.jstech.computers.block.FloorServerBlock;
import dev.jstech.computers.blockentity.FloorServerBlockEntity;
import dev.jstech.computers.blockentity.IServerHost;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.item.ServerHardwareHandler;
import dev.jstech.computers.item.ServerItem;
import dev.jstech.computers.menu.FloorServerMenu;
import dev.jstech.computers.menu.ServerAssemblyMenu;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.operation.payload.network.NetworkLookup;
import dev.jstech.core.heat.IThermalBudget;
import dev.jstech.core.heat.ThermalBudgets;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.jstechseries.network.ServerNode;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.ServerStacks;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import dev.jstech.testkit.gametest.GameTestPlayers;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The Floor Server (computers/docs/design/computers.md): a real Server standing on the floor with no rack, one per
 * era, a big block placed whole, two blocks wide, one tall and two deep. It holds one server, which joins the network
 * at its own address, stores the network's items on its drives, leaves the network when its cable is cut, stays the
 * same server when the block is broken and placed again, opens its window, and takes the boards its maker allows.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class FloorServerGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 6;
    /* Each era's Floor Server, by its id: Sun's Enterprise 450, the generic ones and Pakard's two Integrums. */
    private static final List<String> FLOOR_SERVERS = List.of("sun_enterprise_450", "floor_server_legacy",
            "floor_server_transition", "floor_server", "floor_server_advanced", "floor_server_exa",
            "pakard_integrum_rx4640", "pakard_integrum_rx3600");
    /* A Floor Server facing east, its cells reaching back west to x 3, where the network's cable meets its rear. */
    private static final BlockPos ORIGIN = new BlockPos(4, 2, 2);
    private static final BlockPos CABLE = new BlockPos(2, 2, 2);
    private static final BlockPos MAINFRAME = new BlockPos(1, 2, 2);

    private FloorServerGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void everyFloorServer_placesWholeHoldsOneServerAndGivesItselfBack(final GameTestHelper helper) {
        for (final String id : FLOOR_SERVERS) {
            final Block block = floorServer(helper, id);
            place(helper, block, ItemStack.EMPTY);
            int cells = 0;
            for (final BlockPos at : BlockPos.betweenClosed(2, 2, 0, 6, 2, 4)) {
                cells += helper.getBlockState(at).isAir() ? 0 : 1;
            }
            helper.assertTrue(cells == 4, id + " stands in its four cells: " + cells);
            final IServerHost host = host(helper);
            // It holds its server at its one place, and no other: the host's other rows stay empty.
            helper.assertTrue(host.computerSlots().equals(List.of(0))
                    && host.getServers().getStackInSlot(0).getItem() instanceof ServerItem,
                    id + " holds one server of its own: " + host.computerSlots());
            helper.getLevel().destroyBlock(helper.absolutePos(ORIGIN), true);
            helper.assertItemEntityPresent(block.asItem(), ORIGIN, 3.0);
            for (final BlockPos at : BlockPos.betweenClosed(2, 2, 0, 6, 2, 4)) {
                helper.assertTrue(helper.getBlockState(at).isAir(), id + " goes whole; still standing at " + at);
            }
            helper.killAllEntities();
        }
        helper.succeed();
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void floorServer_joinsTheNetworkAtItsOwnAddress(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = network(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final ServerNode server = soleServer(helper, mainframe);
                    final NetworkSystem.ServerLocation at = NetworkSystem.get(helper.getLevel())
                            .locationOf(server.nodeUuid()).orElse(null);
                    helper.assertTrue(at != null && at.rackPos() == helper.absolutePos(ORIGIN).asLong()
                            && at.slot() == 0, "the Floor Server's server stands at the Floor Server: " + at);
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void floorServer_storesTheNetworksItemsAndIsNamed(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = network(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final ServerNode server = soleServer(helper, mainframe);
                    host(helper).getServerStorage(0).insert(Items.COBBLESTONE, 200);
                    final NetworkStorage storage = NetworkStorage.of(helper.getLevel(), mainframe.networkUuid());
                    final long used = storage.usedOf(server.nodeUuid());
                    helper.assertTrue(used > 0 && storage.capacityOf(server.nodeUuid()) > used,
                            "its drives hold the network's items: " + used);
                    final String label = NetworkLookup.serverLabel(helper.getLevel(), server.nodeUuid());
                    helper.assertTrue(label != null && !label.isBlank(), "and the network names it: " + label);
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void floorServer_leavesTheNetworkWhenItsCableIsCut(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = network(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    soleServer(helper, mainframe);
                    helper.setBlock(CABLE, Blocks.AIR);
                })
                .thenExecuteAfter(SETTLE, () -> helper.assertTrue(NetworkSystem.get(helper.getLevel())
                        .serversOf(mainframe.networkUuid()).isEmpty(), "cut off, its server leaves the network"))
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void floorServer_brokenAndPlacedAgain_isTheSameServer(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = network(helper);
        final Block block = floorServer(helper, "floor_server");
        final UUID[] identity = new UUID[1];
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    soleServer(helper, mainframe);
                    identity[0] = ServerItem.nodeUuid(host(helper).getServers().getStackInSlot(0));
                    helper.getLevel().destroyBlock(helper.absolutePos(ORIGIN), true);
                    final ItemStack dropped = dropped(helper, block);
                    helper.killAllEntities();
                    place(helper, block, dropped);
                    final ItemStack server = host(helper).getServers().getStackInSlot(0);
                    helper.assertTrue(identity[0] != null && identity[0].equals(ServerItem.nodeUuid(server)),
                            "placed again, it holds the same server");
                    helper.assertFalse(ServerItem.hardware(server).getStackInSlot(ServerHardwareHandler.MOBO)
                            .isEmpty(), "with its parts");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void floorServer_opensItsWindowAndKeepsIt(final GameTestHelper helper) {
        final Block block = floorServer(helper, "floor_server");
        place(helper, block, ItemStack.EMPTY);
        // A player logged in over a connection, so the window it opens is sent as a player's game is sent it.
        final ServerPlayer player = GameTestPlayers.connected(helper, "floor-server");
        try {
            final BlockPos at = helper.absolutePos(ORIGIN);
            player.setPos(Vec3.atCenterOf(at.east()));
            helper.getBlockState(ORIGIN).useWithoutItem(helper.getLevel(), player,
                    new BlockHitResult(Vec3.atCenterOf(at), Direction.EAST, at, false));
            helper.assertTrue(player.containerMenu != player.inventoryMenu, "using it opens its window");
            helper.assertTrue(player.containerMenu.stillValid(player), "and the window stays open");
        } finally {
            GameTestPlayers.leave(player);
        }
        helper.succeed();
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void floorServer_opensItsAssemblyOnlySwitchedOff(final GameTestHelper helper) {
        network(helper);
        final ServerPlayer player = GameTestPlayers.connected(helper, "floor-assembly");
        try {
            final FloorServerBlockEntity floor = floor(helper);
            player.setPos(Vec3.atCenterOf(helper.absolutePos(ORIGIN).east()));
            final FloorServerMenu window = new FloorServerMenu(1, player.getInventory(), floor);
            player.containerMenu = window;
            // Fed as a cable would feed it, so its switch can throw.
            floor.feEnergy().receiveEnergy(Integer.MAX_VALUE, false);
            helper.assertTrue(floor.setBayPower(FloorServerBlockEntity.SERVER_ROW, true), "its server switches on");
            window.clickMenuButton(player, FloorServerMenu.ASSEMBLY);
            helper.assertTrue(player.containerMenu == window, "switched on, its server is not opened");
            floor.setBayPower(FloorServerBlockEntity.SERVER_ROW, false);
            window.clickMenuButton(player, FloorServerMenu.ASSEMBLY);
            helper.assertTrue(player.containerMenu instanceof ServerAssemblyMenu,
                    "switched off, its server's assembly opens: " + player.containerMenu);
            helper.assertTrue(player.containerMenu.stillValid(player), "and stays open at the Floor Server");
            // A new one has its bay switched on and nothing in it to run: it opens to be built.
            floor.getServers().setStackInSlot(FloorServerBlockEntity.SERVER_ROW, new ItemStack(floor.getServers()
                    .getStackInSlot(FloorServerBlockEntity.SERVER_ROW).getItem()));
            floor.setBayPower(FloorServerBlockEntity.SERVER_ROW, true);
            final FloorServerMenu again = new FloorServerMenu(2, player.getInventory(), floor);
            player.containerMenu = again;
            again.clickMenuButton(player, FloorServerMenu.ASSEMBLY);
            helper.assertTrue(player.containerMenu instanceof ServerAssemblyMenu,
                    "a server with no parts opens whatever its switch says: " + player.containerMenu);
        } finally {
            GameTestPlayers.leave(player);
        }
        helper.succeed();
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void floorServer_assembledWhereItStands_isReadAfresh(final GameTestHelper helper) {
        network(helper);
        final ServerPlayer player = GameTestPlayers.connected(helper, "floor-parts");
        try {
            final FloorServerBlockEntity floor = floor(helper);
            final ComputerBuild before = floor.buildIn(FloorServerBlockEntity.SERVER_ROW);
            helper.assertTrue(before != null, "its server is built");
            final ServerAssemblyMenu assembly = new ServerAssemblyMenu(1, player.getInventory(), floor);
            final ItemStack supply = assembly.slots.get(1).remove(1);
            helper.assertFalse(supply.isEmpty(), "its supply comes out of its assembly");
            helper.assertTrue(ServerItem.psu(floor.getServers().getStackInSlot(FloorServerBlockEntity.SERVER_ROW))
                    .isEmpty(), "and out of the server the Floor Server holds");
            helper.assertTrue(floor.buildIn(FloorServerBlockEntity.SERVER_ROW) != before,
                    "which the Floor Server reads afresh");
        } finally {
            GameTestPlayers.leave(player);
        }
        helper.succeed();
    }

    /**
     * Every Floor Server's block writes through its codec which of the eight it is and the machine it holds, and the
     * model reads back as itself: the codec wrote every one of them as the Standard. (A block itself is never read
     * back while the game runs: its registry is closed by then.)
     */
    @GameTest(template = ARENA)
    public static void floorServerBlocks_keepTheirModelThroughTheirCodec(final GameTestHelper helper) {
        for (final Block block : List.of(ComputingModule.EXA_FLOOR_SERVER.get(),
                ComputingModule.SUN_ENTERPRISE_450.get(), ComputingModule.FLOOR_SERVER.get())) {
            final FloorServerBlock floor = (FloorServerBlock) block;
            final JsonObject written = FloorServerBlock.CODEC.codec().encodeStart(JsonOps.INSTANCE, floor)
                    .getOrThrow().getAsJsonObject();
            final String name = floor.model().model();
            helper.assertTrue(name.equals(written.get("model").getAsString()), name + " writes itself, not "
                    + written.get("model"));
            helper.assertTrue(BuiltInRegistries.ITEM.getKey(floor.machine()).toString()
                    .equals(written.get("machine").getAsString()), name + " writes its own machine: "
                    + written.get("machine"));
            helper.assertTrue(FloorServerBlock.MODEL_CODEC.parse(JsonOps.INSTANCE, written.get("model")).getOrThrow()
                    == floor.model(), name + " reads back as itself");
        }
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void floorServer_isCooledByAirOnly(final GameTestHelper helper) {
        place(helper, floorServer(helper, "floor_server"), ItemStack.EMPTY);
        helper.assertFalse(floor(helper).liquidCooled(), "a Floor Server takes no water");
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void floorServer_tellsItsHeatOnAnyOfItsBlocks(final GameTestHelper helper) {
        place(helper, floorServer(helper, "floor_server"), ItemStack.EMPTY);
        final FloorServerBlockEntity floor = floor(helper);
        for (final BlockPos at : FloorServerBlock.FOOTPRINT.allPositions(helper.absolutePos(ORIGIN), Direction.EAST)) {
            final IThermalBudget budget = ThermalBudgets.at(helper.getLevel(), at, null);
            helper.assertTrue(budget != null && budget.budgetWatts() == floor.thermalBudgetWatts(),
                    "its block at " + at + " tells the Floor Server's heat");
        }
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void floorServers_takeTheBoardsTheirMakerAllows(final GameTestHelper helper) {
        place(helper, floorServer(helper, "sun_enterprise_450"), ItemStack.EMPTY);
        final ServerHardwareHandler sun = new ServerHardwareHandler(host(helper).getServers().getStackInSlot(0));
        helper.assertTrue(sun.isItemValid(ServerHardwareHandler.MOBO,
                new ItemStack(HouseParts.SUN_BOARD_GIGAPLANE.get())), "the Enterprise 450 takes Sun's Gigaplane board");
        helper.assertFalse(sun.isItemValid(ServerHardwareHandler.MOBO,
                new ItemStack(ComputingModule.MOTHERBOARD_EEB_S_2011.get())), "and no common server board");
        helper.getLevel().destroyBlock(helper.absolutePos(ORIGIN), false);
        place(helper, floorServer(helper, "floor_server"), ItemStack.EMPTY);
        final ServerHardwareHandler generic = new ServerHardwareHandler(host(helper).getServers()
                .getStackInSlot(0));
        helper.assertTrue(generic.isItemValid(ServerHardwareHandler.MOBO,
                new ItemStack(ComputingModule.MOTHERBOARD_EEB_S_2011.get())), "a generic one takes a server board");
        helper.assertFalse(generic.isItemValid(ServerHardwareHandler.MOBO,
                new ItemStack(HouseParts.SUN_BOARD_GIGAPLANE.get())), "and no Sun board");
        helper.succeed();
    }

    /* A running Mainframe, its HBW cable, and the Standard Floor Server behind it with the default parts and drives. */
    private static MainframeBlockEntity network(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = placeRunningMainframe(helper, MAINFRAME);
        TestCables.lay(helper, CABLE, ComputingModule.HBW_CABLE);
        place(helper, floorServer(helper, "floor_server"), ItemStack.EMPTY);
        final IServerHost host = host(helper);
        final ItemStack server = host.getServers().getStackInSlot(0).copy();
        ServerStacks.fillDefault(server);
        host.getServers().setStackInSlot(0, server);
        host.insertDrive(0, new ItemStack(ComputingModule.disk(StorageTier.NVME, DiskSize.TB_1)));
        host.insertDrive(0, new ItemStack(ComputingModule.disk(StorageTier.NVME, DiskSize.TB_1)));
        TestWorldBuilder.giveSystem(host, 0);
        return mainframe;
    }

    /* The Floor Server registered as {@code jsc:<id>}, failing the test when there is none. */
    private static Block floorServer(final GameTestHelper helper, final String id) {
        final Block block = BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath("jsc", id));
        if (block == Blocks.AIR) {
            helper.fail("no Floor Server registered as jsc:" + id);
        }
        return block;
    }

    /* Places {@code block} facing east at the origin and raises its cells as a player's placing does. */
    private static void place(final GameTestHelper helper, final Block block, final ItemStack stack) {
        helper.setBlock(ORIGIN, block.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,
                Direction.EAST));
        block.setPlacedBy(helper.getLevel(), helper.absolutePos(ORIGIN), helper.getBlockState(ORIGIN), null, stack);
    }

    private static FloorServerBlockEntity floor(final GameTestHelper helper) {
        if (!(helper.getBlockEntity(ORIGIN) instanceof FloorServerBlockEntity floor)) {
            throw new IllegalStateException("no Floor Server at " + ORIGIN);
        }
        return floor;
    }

    private static IServerHost host(final GameTestHelper helper) {
        if (!(helper.getBlockEntity(ORIGIN) instanceof IServerHost host)) {
            throw new IllegalStateException("no server host at " + ORIGIN);
        }
        return host;
    }

    /* The item {@code block} gave back where it was broken. */
    private static ItemStack dropped(final GameTestHelper helper, final Block block) {
        final AABB around = new AABB(helper.absolutePos(ORIGIN)).inflate(3.0);
        for (final ItemEntity entity : helper.getLevel().getEntitiesOfClass(ItemEntity.class, around)) {
            if (entity.getItem().is(block.asItem())) {
                return entity.getItem().copy();
            }
        }
        throw new IllegalStateException("the Floor Server gave nothing back");
    }

    private static ServerNode soleServer(final GameTestHelper helper, final MainframeBlockEntity mainframe) {
        final NetworkUuid network = mainframe.networkUuid();
        helper.assertTrue(network != null, "the Mainframe owns a network");
        final List<ServerNode> servers = NetworkSystem.get(helper.getLevel()).serversOf(network);
        helper.assertTrue(servers.size() == 1, "the network has its one server: " + servers.size());
        return servers.getFirst();
    }
}
