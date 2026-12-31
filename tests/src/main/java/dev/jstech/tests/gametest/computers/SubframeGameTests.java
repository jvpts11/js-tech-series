/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.MainframeModules;
import dev.jstech.computers.block.MainframePartBlock;
import dev.jstech.computers.block.SubframeBlock;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.SubframeBlockEntity;
import dev.jstech.computers.engine.EngineRole;
import dev.jstech.computers.eventlog.EventLevel;
import dev.jstech.computers.eventlog.NetworkEvent;
import dev.jstech.computers.eventlog.NetworkEventLog;
import dev.jstech.computers.hardware.PsuCondition;
import dev.jstech.computers.hardware.PsuConditions;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.internet.AddressPlan;
import dev.jstech.computers.internet.MachineAddresses;
import dev.jstech.computers.mainframe.MainframeModuleBlock;
import dev.jstech.computers.mainframe.MainframeModuleKind;
import dev.jstech.computers.mainframe.MainframeModuleStructure;
import dev.jstech.computers.mainframe.MainframeSide;
import dev.jstech.computers.mainframe.MainframeStyle;
import dev.jstech.computers.menu.MainframeMenu;
import dev.jstech.computers.operation.payload.NetworkPulsePayload;
import dev.jstech.computers.operation.payload.network.NetworkPulsePayloads;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.core.content.BlockEntry;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.util.ShortId;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.testkit.gametest.GameTestPlayers;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.EraKit;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.Arrays;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static dev.jstech.tests.testkit.computers.NetworkFixtures.droppedItems;
import static dev.jstech.tests.testkit.computers.NetworkFixtures.placeRunningMainframe;

/**
 * The Subframe as a computer of its own (computers/docs/design/computers.md): a cabinet of four blocks on a server's
 * board, that lends from the moment it is wired, holds the network only while its Mainframe is gone and gives it back,
 * takes a second supply that steps in for the first, and the Mainframe's modules at both its sides.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class SubframeGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 8;
    private static final BlockPos FIRST = new BlockPos(1, 2, 2);
    private static final BlockPos SECOND = new BlockPos(5, 2, 2);
    private static final Direction FACING = Direction.NORTH;
    /* Past the promotion delay of 60 ticks, with room for the takeover to settle. */
    private static final int PAST_THE_DELAY = 75;
    /* A supply about to fail at the next minute it wears. */
    private static final float ALMOST_FAILED = 0.9999999f;
    private static final int OVER_A_MINUTE = 1_400;
    private static final List<BlockEntry<SubframeBlock>> SUBFRAMES = List.of(ComputingModule.VINTAGE_SUBFRAME,
            ComputingModule.LEGACY_SUBFRAME, ComputingModule.TRANSITION_SUBFRAME, ComputingModule.SUBFRAME,
            ComputingModule.ADVANCED_SUBFRAME, ComputingModule.EXA_SUBFRAME);

    private SubframeGameTests() {
    }

    @GameTest(template = ARENA)
    public static void subframe_isFourBlocksAndComesDownWhole(final GameTestHelper helper) {
        raise(helper, FIRST);
        final List<BlockPos> cells = MainframeModuleStructure.FOOTPRINT.allPositions(FIRST, FACING);
        helper.startSequence()
                .thenExecuteAfter(2, () -> helper.assertTrue(cells.size() == 4 && cells.stream().allMatch(cell ->
                                isCabinet(helper, cell)), "one block wide, two tall and two deep"))
                .thenExecute(() -> helper.setBlock(cells.getLast(), Blocks.AIR))
                .thenExecuteAfter(2, () -> helper.assertTrue(cells.stream().noneMatch(cell -> isCabinet(helper, cell)),
                        "breaking one of its blocks takes the whole cabinet down"))
                .thenSucceed();
    }

    /** Every age's Subframe takes its age's server board and leaves the Mainframe's to the Mainframe. */
    @GameTest(template = ARENA)
    public static void subframe_takesItsAgesServerBoard(final GameTestHelper helper) {
        for (final BlockEntry<SubframeBlock> entry : SUBFRAMES) {
            helper.setBlock(FIRST, entry.get());
            final SubframeBlockEntity subframe = helper.getBlockEntity(FIRST);
            final EraKit kit = Arrays.stream(EraKit.values()).filter(one -> one.era() == entry.get().era())
                    .findFirst().orElseThrow();
            helper.assertTrue(subframe.isValidForSlot(SubframeBlockEntity.MOTHERBOARD_SLOT,
                    new ItemStack(kit.serverBoard())), entry.getId() + " takes its age's server board");
            helper.assertFalse(subframe.isValidForSlot(SubframeBlockEntity.MOTHERBOARD_SLOT,
                    new ItemStack(kit.mainframeBoard())), entry.getId() + " does not take the Mainframe's");
            subframe.getInventory().setStackInSlot(SubframeBlockEntity.MOTHERBOARD_SLOT,
                    new ItemStack(kit.serverBoard()));
            helper.assertTrue(subframe.boardCpuSlots() <= 2, "a server's board has two sockets at most");
            helper.setBlock(FIRST, Blocks.AIR);
        }
        helper.succeed();
    }

    /** Wired to a network that is up, a Subframe lends to it at once, with nobody giving it any part. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void subframe_wiredToARunningNetworkLendsAndNeverContests(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = placeRunningMainframe(helper, FIRST);
        final MainframeBlockEntity[] subframe = new MainframeBlockEntity[1];
        cables(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> subframe[0] = running(helper, SECOND))
                .thenExecuteAfter(1, () -> helper.assertFalse(mainframe.hasNetworkConflict()
                        || subframe[0].hasNetworkConflict(), "it is in no conflict at any moment"))
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertFalse(mainframe.hasNetworkConflict() || subframe[0].hasNetworkConflict(),
                            "nor later");
                    helper.assertTrue(mainframe.networkUuid() != null && mainframe.networkUuid()
                            .equals(subframe[0].networkUuid()), "it is on its Mainframe's network");
                    helper.assertTrue(subframe[0].engineRole() == EngineRole.SUBFRAME, "as a Subframe");
                    helper.assertTrue(mainframe.pooledCapacity() > mainframe.capacity(), "and lends its share");
                })
                .thenSucceed();
    }

    /** The Network Manager tells of a Subframe what it tells of any computer: its name, its address and its load. */
    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void subframe_isToldOfAsAnyComputerInTheNetworkManager(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = placeRunningMainframe(helper, FIRST);
        final MainframeBlockEntity[] subframe = new MainframeBlockEntity[1];
        cables(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> subframe[0] = running(helper, SECOND))
                // The pulse is taken once a second.
                .thenExecuteAfter(3 * 20 + SETTLE, () -> {
                    final String id = ShortId.of(subframe[0].nodeUuid().asString());
                    final NetworkPulsePayload told = NetworkPulsePayloads.build(helper.getLevel(), mainframe, id);
                    final NetworkPulsePayload.Row row = told.rows().stream().filter(one -> one.id().equals(id))
                            .findFirst().orElse(null);
                    helper.assertTrue(row != null, "it is on the list: " + told.rows());
                    helper.assertFalse(row.hostname().isEmpty(), "with its hostname");
                    helper.assertFalse(row.address().isEmpty(), "and its address: " + row);
                    helper.assertFalse(row.era().isEmpty(), "and its era");
                    helper.assertTrue(row.memory() > 0, "and the memory its system takes: " + row);
                    helper.assertTrue(told.picked().cpu().length > 0, "and its last minutes: " + told.picked());
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void subframe_holdsTheNetworkAndGivesItBack(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = placeRunningMainframe(helper, FIRST);
        final MainframeBlockEntity subframe = running(helper, SECOND);
        final NetworkUuid[] network = new NetworkUuid[1];
        cables(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    network[0] = mainframe.networkUuid();
                    helper.assertTrue(network[0] != null, "the Mainframe runs a network");
                    mainframe.togglePower();
                })
                .thenExecuteAfter(PAST_THE_DELAY, () -> {
                    helper.assertTrue(runs(helper, network[0], subframe), "with its Mainframe off the Subframe runs it");
                    helper.assertTrue(hostNumber(helper, subframe) == AddressPlan.MAINFRAME,
                            "and answers at the address the network asks its names at");
                    mainframe.togglePower();
                })
                .thenExecuteAfter(1, () -> helper.assertFalse(mainframe.hasNetworkConflict()
                        || subframe.hasNetworkConflict(), "the Mainframe back is no conflict"))
                .thenWaitUntil(() -> helper.assertTrue(runs(helper, network[0], mainframe),
                        "the Mainframe runs the same network again"))
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertFalse(mainframe.hasNetworkConflict() || subframe.hasNetworkConflict(),
                            "and the two never contest it");
                    helper.assertTrue(subframe.engineRole() == EngineRole.SUBFRAME
                            && network[0].equals(subframe.networkUuid()), "the Subframe lends again");
                    helper.assertTrue(hostNumber(helper, mainframe) == AddressPlan.MAINFRAME
                            && AddressPlan.leasable(hostNumber(helper, subframe)), "each at an address of its own");
                    helper.assertTrue(logged(helper, network[0], "Gave the network back"), "and the log says so");
                })
                .thenSucceed();
    }

    /** Alone it runs no network, and nobody makes it by hand the orchestrator it is not. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void subframe_aloneRunsNoNetworkAndItsPartIsItsOwn(final GameTestHelper helper) {
        final MainframeBlockEntity subframe = running(helper, SECOND);
        cables(helper);
        helper.startSequence()
                .thenExecuteAfter(PAST_THE_DELAY, () -> {
                    helper.assertTrue(subframe.isRunning() && subframe.networkUuid() == null,
                            "with no Mainframe it lays down no network");
                    helper.assertFalse(subframe.setEngineRole(EngineRole.ORCHESTRATOR), "its part is not given");
                    helper.assertFalse(new ServerCliComputer(subframe, helper.getLevel())
                            .engineRole("orchestrator").ok(), "nor at the prompt");
                    subframe.toggleFailover();
                    helper.assertFalse(subframe.failoverEnabled(), "and it has no failover switch");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = OVER_A_MINUTE)
    public static void subframe_secondSupplyStepsInForAFailedOne(final GameTestHelper helper) {
        final SubframeBlockEntity subframe = running(helper, SECOND);
        subframe.spare().setStackInSlot(0, new ItemStack(ComputingModule.PSU_650G.get()));
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> PsuConditions.set(subframe.psuStack(),
                        new PsuCondition(1f, List.of(ALMOST_FAILED))))
                .thenWaitUntil(() -> helper.assertTrue(PsuConditions.failed(subframe.spare().getStackInSlot(0)),
                        "within a minute the first fails and its place is the second's"))
                .thenExecute(() -> helper.assertTrue(subframe.isRunning() && !PsuConditions.failed(subframe.psuStack()),
                        "the machine runs on, on the second supply"))
                .thenExecuteAfter(SETTLE, () -> helper.assertTrue(subframe.isRunning() && !subframe.stoppedSuddenly(),
                        "and never went dark"))
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void subframe_secondSupplyStepsInForOnePulledOut(final GameTestHelper helper) {
        final SubframeBlockEntity subframe = running(helper, SECOND);
        subframe.spare().setStackInSlot(0, new ItemStack(ComputingModule.PSU_650G.get()));
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    subframe.getInventory().setStackInSlot(SubframeBlockEntity.PSU_SLOT, ItemStack.EMPTY);
                    helper.assertTrue(subframe.isRunning() && !subframe.psuStack().isEmpty()
                            && subframe.spare().getStackInSlot(0).isEmpty(), "the second takes the first's place");
                })
                .thenExecuteAfter(2, () -> {
                    helper.assertTrue(subframe.isRunning(), "and the machine runs on");
                    subframe.getInventory().setStackInSlot(SubframeBlockEntity.PSU_SLOT, ItemStack.EMPTY);
                })
                .thenExecuteAfter(2, () -> helper.assertFalse(subframe.isRunning(), "with neither it goes dark"))
                .thenSucceed();
    }

    /** What it was doing and what it carries come back with the world, and all of it falls when it is broken. */
    @GameTest(template = ARENA)
    public static void subframe_keepsItsSecondSupplyAndDropsIt(final GameTestHelper helper) {
        raise(helper, FIRST);
        final SubframeBlockEntity subframe = helper.getBlockEntity(FIRST);
        subframe.spare().setStackInSlot(0, new ItemStack(ComputingModule.PSU_650G.get()));
        final CompoundTag saved = subframe.saveWithFullMetadata(helper.getLevel().registryAccess());
        subframe.spare().setStackInSlot(0, ItemStack.EMPTY);
        subframe.loadWithComponents(saved, helper.getLevel().registryAccess());
        helper.assertTrue(subframe.spare().getStackInSlot(0).is(ComputingModule.PSU_650G.get()),
                "the second supply is saved with the machine");
        helper.assertTrue(subframe.engineRole() == EngineRole.SUBFRAME, "and its part is a Subframe's");
        helper.startSequence()
                .thenExecuteAfter(1, () -> ((SubframeBlock) helper.getBlockState(FIRST).getBlock()).brokenBy(
                        helper.getLevel(), helper.absolutePos(FIRST), helper.makeMockPlayer(GameType.SURVIVAL)))
                .thenExecute(() -> helper.destroyBlock(FIRST))
                .thenExecuteAfter(2, () -> helper.assertTrue(droppedItems(helper, FIRST) == 2,
                        "the cabinet and its second supply lie there, " + droppedItems(helper, FIRST) + " do"))
                .thenSucceed();
    }

    /** The modules of its age stand right against its block, at both its sides, as against a Mainframe's cabinet. */
    @GameTest(template = ARENA)
    public static void subframe_takesTheMainframesModulesAtBothSides(final GameTestHelper helper) {
        raise(helper, SECOND);
        final SubframeBlockEntity subframe = helper.getBlockEntity(SECOND);
        for (final MainframeSide side : MainframeSide.values()) {
            module(helper, side, 1);
            module(helper, side, 2);
        }
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    for (final MainframeSide side : MainframeSide.values()) {
                        helper.assertTrue(side.in(subframe.moduleSides()), "a row docks at its " + side);
                    }
                })
                .thenSucceed();
    }

    /** Its window has a seat for the second supply, and its door stands open for as long as somebody is at it. */
    @GameTest(template = ARENA)
    public static void subframe_windowHoldsItsDoorOpen(final GameTestHelper helper) {
        raise(helper, FIRST);
        final SubframeBlockEntity subframe = helper.getBlockEntity(FIRST);
        final Player player = helper.makeMockPlayer(GameType.CREATIVE);
        final BlockPos at = helper.absolutePos(FIRST);
        player.setPos(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
        final MainframeMenu[] menu = new MainframeMenu[1];
        helper.startSequence()
                .thenExecuteAfter(2, () -> {
                    helper.assertFalse(subframe.servicePanelOff(), "its door is shut");
                    menu[0] = new MainframeMenu(1, player.getInventory(), subframe);
                    helper.assertTrue(menu[0].stillValid(player) && menu[0].madeToLend(), "its window opens");
                    helper.assertTrue(menu[0].slots.stream().filter(slot -> slot.mayPlace(
                            new ItemStack(ComputingModule.PSU_650G.get()))).count() >= 2, "with two supplies' seats");
                })
                .thenExecuteAfter(2, () -> {
                    helper.assertTrue(subframe.servicePanelOff(), "and its door with it");
                    menu[0].removed(player);
                })
                .thenExecuteAfter(2, () -> helper.assertFalse(subframe.servicePanelOff(), "and shuts after"))
                .thenSucceed();
    }

    /** A click on its front opens the door, one on the name plate shuts it, and sneaking does either from a side. */
    @GameTest(template = ARENA)
    public static void subframe_doorAnswersClicksOnItsFront(final GameTestHelper helper) {
        raise(helper, FIRST);
        final SubframeBlockEntity subframe = helper.getBlockEntity(FIRST);
        final ServerPlayer player = GameTestPlayers.connected(helper, "door");
        player.setGameMode(GameType.CREATIVE);
        helper.startSequence()
                .thenExecuteAfter(1, () -> click(helper, player, FACING, 0.5))
                .thenExecuteAfter(2, () -> {
                    helper.assertTrue(subframe.servicePanelOff(), "a click on the shut door opens it");
                    helper.assertFalse(player.containerMenu instanceof MainframeMenu, "and no window yet");
                    click(helper, player, FACING, 1.9);
                })
                .thenExecuteAfter(2, () -> {
                    helper.assertFalse(subframe.servicePanelOff(), "one on the name plate shuts it");
                    player.setShiftKeyDown(true);
                    click(helper, player, FACING.getClockWise(), 0.5);
                })
                .thenExecuteAfter(2, () -> {
                    helper.assertTrue(subframe.servicePanelOff(), "sneaking opens it from a side");
                    player.setShiftKeyDown(false);
                    click(helper, player, FACING, 0.5);
                    helper.assertTrue(player.containerMenu instanceof MainframeMenu,
                            "and a click on what is behind it opens the window");
                    player.closeContainer();
                    GameTestPlayers.leave(player);
                })
                .thenSucceed();
    }

    /* The player's empty hand on the {@code face} of the Subframe at FIRST, {@code up} blocks from the ground. */
    private static void click(final GameTestHelper helper, final ServerPlayer player, final Direction face,
                              final double up) {
        final BlockPos at = up < 1 ? FIRST : FIRST.above();
        final BlockPos there = helper.absolutePos(at);
        final Vec3 where = Vec3.atCenterOf(there).relative(face, 0.5)
                .add(0, up - Math.floor(up) - 0.5, 0);
        helper.getBlockState(at).useWithoutItem(helper.getLevel(), player, new BlockHitResult(where, face, there, false));
    }

    /* A Standard Subframe raised whole as its item raises it. */
    private static void raise(final GameTestHelper helper, final BlockPos at) {
        final SubframeBlock block = ComputingModule.SUBFRAME.get();
        final BlockState state = block.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, FACING);
        helper.setBlock(at, state);
        block.setPlacedBy(helper.getLevel(), helper.absolutePos(at), state, null, ItemStack.EMPTY);
    }

    /* A Standard Subframe with a server's build and the network's system, switched on. */
    private static SubframeBlockEntity running(final GameTestHelper helper, final BlockPos at) {
        raise(helper, at);
        final SubframeBlockEntity subframe = helper.getBlockEntity(at);
        TestWorldBuilder.installMainframeParts(subframe, StorageTier.HDD, false);
        subframe.getInventory().setStackInSlot(SubframeBlockEntity.MOTHERBOARD_SLOT,
                new ItemStack(ComputingModule.MOTHERBOARD_EEB_S_2011.get()));
        subframe.installOs(EraKit.NETWORK_OS);
        subframe.togglePower();
        return subframe;
    }

    private static void module(final GameTestHelper helper, final MainframeSide side, final int n) {
        final BlockPos at = MainframeModuleStructure.place(SECOND, FACING, side, n, 0);
        final MainframeModuleBlock block = MainframeModules.block(MainframeModuleKind.STORAGE,
                MainframeStyle.ofEra(ComputingModule.SUBFRAME.get().era()));
        final BlockState state = block.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, FACING);
        helper.setBlock(at, state);
        block.setPlacedBy(helper.getLevel(), helper.absolutePos(at), state, null, ItemStack.EMPTY);
    }

    private static boolean isCabinet(final GameTestHelper helper, final BlockPos at) {
        final Block block = helper.getBlockState(at).getBlock();
        return block instanceof SubframeBlock || block instanceof MainframePartBlock;
    }

    /* The backbone between the Mainframe's side and the Subframe's. */
    private static void cables(final GameTestHelper helper) {
        for (int x = FIRST.getX() + 1; x < SECOND.getX(); x++) {
            TestCables.lay(helper, new BlockPos(x, FIRST.getY(), FIRST.getZ()), ComputingModule.HBW_CABLE);
        }
    }

    private static boolean runs(final GameTestHelper helper, final NetworkUuid network,
                                final MainframeBlockEntity machine) {
        return NetworkSystem.get(helper.getLevel()).mainframeOf(network)
                .map(node -> node.nodeUuid().equals(machine.nodeUuid())).orElse(false);
    }

    /* The host number of the machine's address in its network's range. */
    private static int hostNumber(final GameTestHelper helper, final MainframeBlockEntity machine) {
        return MachineAddresses.of(helper.getLevel().getServer(), machine).orElseThrow().host();
    }

    private static boolean logged(final GameTestHelper helper, final NetworkUuid network, final String words) {
        final List<NetworkEvent> events = NetworkEventLog.of(helper.getLevel()).newest(network,
                helper.getLevel().getGameTime(), any -> true, NetworkEventLog.MOST);
        return events.stream().anyMatch(event -> event.level() == EventLevel.INFO
                && event.message().english().contains(words));
    }
}
