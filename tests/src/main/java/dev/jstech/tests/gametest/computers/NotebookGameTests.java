/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.Notebooks;
import dev.jstech.computers.block.AccessPointBlock;
import dev.jstech.computers.block.NotebookBlock;
import dev.jstech.computers.block.NotebookChargerBlock;
import dev.jstech.computers.block.NotebookDock;
import dev.jstech.computers.block.NotebookDockBlock;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.NotebookBlockEntity;
import dev.jstech.computers.blockentity.NotebookChargerBlockEntity;
import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.host.NotebookId;
import dev.jstech.computers.item.NotebookBatteryItem;
import dev.jstech.computers.menu.NotebookMenu;
import dev.jstech.computers.notebook.FormworkPort;
import dev.jstech.computers.notebook.NotebookCatalogue;
import dev.jstech.computers.notebook.NotebookCords;
import dev.jstech.computers.notebook.NotebookMachines;
import dev.jstech.computers.notebook.NotebookModel;
import dev.jstech.computers.notebook.NotebookSaves;
import dev.jstech.computers.notebook.PowerMode;
import dev.jstech.computers.operation.payload.FirmwareStatePayload;
import dev.jstech.computers.operation.payload.firmware.FirmwarePayloads;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.wireless.AccessPointMount;
import dev.jstech.computers.wireless.WifiJoin;
import dev.jstech.core.content.BlockEntry;
import dev.jstech.core.content.ItemEntry;
import dev.jstech.core.energy.IEnergyPort;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.TestComputerEnergy;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import dev.jstech.testkit.gametest.GameTestPlayers;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The notebooks as a player meets them: set on a desk with the parts they come with, picked up and set down again as
 * the same machine, carried running, charged by their charger's cord asleep, set on a dock of their era and the dock
 * left behind when picked up, a Formwork's ports following its cards, and the window of its underside.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class NotebookGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 4;
    private static final BlockPos DESK = new BlockPos(2, 2, 2);
    private static final BlockPos BRICK = new BlockPos(4, 2, 2);
    /* An IMB ThinkPack T40: Legacy, its memory and disk in seats, its Wi-Fi a card. */
    private static final String SEATED = "imb_thinkpack_t40";
    /* A Russet Air Q1: Advanced, its memory and storage soldered to its board. */
    private static final String SOLDERED = "russet_air_q1";
    /* A Formwork Notebook 13: Advanced, its ports the cards in its four bays. */
    private static final String FORMWORK = "formwork_notebook_13";
    /* A Dwell XPZ 13: Standard, on an SSD, quick to bring Frames 10 up. */
    private static final String RUNNING = "dwell_xpz_13";
    private static final ResourceLocation FRAMES_10 = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
            "frames_10");
    /* A Mainframe, a router onto the access line, and the notebook at the line's end, its back to it. */
    private static final BlockPos MAINFRAME = new BlockPos(1, 2, 2);
    private static final BlockPos ON_THE_LINE = new BlockPos(5, 2, 2);
    /* Where a player carrying a notebook stands, in reach of an access point at the line's end. */
    private static final BlockPos NEAR_THE_POINT = new BlockPos(5, 2, 5);
    /* More than an item lying in the world can take. */
    private static final float BURNS_AWAY = 10.0F;

    private NotebookGameTests() {
    }

    @GameTest(template = ARENA)
    public static void notebook_setOnADeskNew_comesWithItsFactoryParts(final GameTestHelper helper) {
        final NotebookBlockEntity notebook = place(helper, SEATED, ItemStack.EMPTY);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(notebook.notebookId() != null, "it is given an identity of its own");
                    helper.assertTrue(notebook.battery().is(Notebooks.battery(HardwareEra.LEGACY)),
                            "it comes with its era's battery: " + notebook.battery());
                    helper.assertTrue(notebook.batteryShare() == 1.0, "full: " + notebook.batteryShare());
                    final ComputerBuild build = notebook.currentBuild();
                    helper.assertTrue(build.validate().valid(), "a whole machine: " + build.validate().problems());
                    helper.assertTrue(build.allDisks().size() == 1 && !build.rams().isEmpty(),
                            "with its disk and its memory in their seats");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void notebook_withItsMemoryAndStorageSoldered_isAWholeMachineWithADisk(final GameTestHelper helper) {
        final NotebookBlockEntity notebook = place(helper, SOLDERED, ItemStack.EMPTY);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final ComputerBuild build = notebook.currentBuild();
                    helper.assertTrue(build.validate().valid(), "a whole machine: " + build.validate().problems());
                    helper.assertTrue(!build.rams().isEmpty(), "its soldered memory counts");
                    // Its soldered SSD is a disk the system sees, so it takes a system and keeps its files.
                    helper.assertTrue(notebook.diskSlots() == 1 && build.allDisks().size() == 1,
                            "its soldered storage is a disk: " + notebook.diskSlots());
                    // Its firmware names what is on its board, which no seat holds an item of.
                    final FirmwareStatePayload.Machine read = FirmwarePayloads.buildFirmwareState(helper.getLevel(),
                            notebook, notebook.hostAddress()).machine();
                    helper.assertTrue(read.cpuName().english().equals(notebook.model().processor().name())
                                    && read.gpuName().english().equals(notebook.model().graphics().name())
                                    && read.boardName().english().startsWith(notebook.model().name()),
                            "its firmware names its own chips and board: " + read);
                })
                .thenSucceed();
    }

    /** Its power mode is its clock and its watts at once: less of both to save, a little more of both to be quick. */
    @GameTest(template = ARENA)
    public static void notebook_powerMode_changesItsClockAndItsWatts(final GameTestHelper helper) {
        final NotebookBlockEntity notebook = place(helper, SOLDERED, ItemStack.EMPTY);
        final int[] watts = new int[1];
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    notebook.togglePower();
                    watts[0] = notebook.partsWatts();
                    helper.assertTrue(watts[0] > 0 && notebook.powerMode() == PowerMode.BALANCED,
                            "balanced as it comes: " + watts[0] + " W, " + notebook.powerMode());
                    helper.assertTrue(notebook.console().settings().applySetting("powermode", "saver"), "saver is a mode");
                })
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(notebook.partsWatts() == Math.round(watts[0] * PowerMode.SAVER.watts()),
                            "sparing, it takes less: " + notebook.partsWatts() + " of " + watts[0]);
                    helper.assertTrue(notebook.heatClock() <= PowerMode.SAVER.clock(),
                            "and works slower: " + notebook.heatClock());
                    helper.assertTrue(notebook.console().settings().applySetting("powermode", "best"),
                            "best is a mode");
                })
                .thenExecuteAfter(SETTLE, () -> helper.assertTrue(
                        notebook.partsWatts() == Math.round(watts[0] * PowerMode.BEST.watts()),
                        "at its best it takes more: " + notebook.partsWatts() + " of " + watts[0]))
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void notebook_goesDownFromTheHandOntoTheFloor(final GameTestHelper helper) {
        helper.setBlock(DESK.below(), Blocks.STONE);
        final ServerPlayer player = GameTestPlayers.connected(helper, "nb-hand");
        try {
            final ItemStack stack = new ItemStack(Notebooks.block(model(SEATED)));
            player.setItemInHand(InteractionHand.MAIN_HAND, stack);
            player.setPos(Vec3.atCenterOf(helper.absolutePos(DESK.south(3))));
            final BlockPos floor = helper.absolutePos(DESK.below());
            final InteractionResult result = player.gameMode.useItemOn(player, helper.getLevel(), stack,
                    InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(floor).add(0.0, 0.5, 0.0),
                            Direction.UP, floor, false));
            helper.assertTrue(helper.getBlockState(DESK).getBlock() instanceof NotebookBlock,
                    "a click on the floor sets the notebook down: " + result + ", " + helper.getBlockState(DESK));
        } finally {
            GameTestPlayers.leave(player);
        }
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void notebook_carriedAWhile_goesDownFromTheHandOfACreativePlayer(final GameTestHelper helper) {
        helper.setBlock(DESK.below(), Blocks.STONE);
        final ServerPlayer player = GameTestPlayers.connected(helper, "nb-carried");
        try {
            player.setGameMode(GameType.CREATIVE);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Notebooks.block(model(SEATED))));
            player.setPos(Vec3.atCenterOf(helper.absolutePos(DESK.south(3))));
            // Carried a few ticks, as in a player's hand: it is given its identity and its machine runs.
            for (int tick = 0; tick < 3; tick++) {
                final ItemStack held = player.getMainHandItem();
                held.getItem().inventoryTick(held, helper.getLevel(), player, player.getInventory().selected, true);
            }
            final ItemStack stack = player.getMainHandItem();
            final BlockPos floor = helper.absolutePos(DESK.below());
            final InteractionResult result = player.gameMode.useItemOn(player, helper.getLevel(), stack,
                    InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(floor).add(0.0, 0.5, 0.0),
                            Direction.UP, floor, false));
            helper.assertTrue(helper.getBlockState(DESK).getBlock() instanceof NotebookBlock,
                    "carried, it still goes down from the hand: " + result + ", " + helper.getBlockState(DESK));
            // The game goes on: the hand still holds it (a creative player's), and both are ticked.
            for (int tick = 0; tick < 3; tick++) {
                final ItemStack held = player.getMainHandItem();
                held.getItem().inventoryTick(held, helper.getLevel(), player, player.getInventory().selected, true);
            }
        } finally {
            GameTestPlayers.leave(player);
        }
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> helper.assertTrue(helper.getBlockState(DESK).getBlock()
                        instanceof NotebookBlock, "and it stays down: " + helper.getBlockState(DESK)))
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 1600)
    public static void notebook_asleep_isOffItsNetworkAndJoinsAgainAwake(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final MainframeBlockEntity mainframe = world.placeRunningMainframe(MAINFRAME);
        world.setBlock(new BlockPos(2, 2, 2), ComputingModule.HBW_CABLE);
        world.setBlock(new BlockPos(3, 2, 2), ComputingModule.PERSONAL_ROUTER.get());
        world.setBlock(new BlockPos(4, 2, 2), ComputingModule.ETHERNET_CABLE);
        final NotebookBlock block = Notebooks.block(model(RUNNING));
        helper.setBlock(ON_THE_LINE, block.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,
                Direction.EAST));
        block.setPlacedBy(helper.getLevel(), helper.absolutePos(ON_THE_LINE), helper.getBlockState(ON_THE_LINE), null,
                ItemStack.EMPTY);
        final NotebookBlockEntity notebook = (NotebookBlockEntity) helper.getBlockEntity(ON_THE_LINE);
        helper.assertTrue(notebook.installOs(FRAMES_10), "Frames 10 goes onto its disk");
        notebook.setSystemWelcome(notebook.systemWelcome().met());
        notebook.togglePower();
        final NetworkSystem system = NetworkSystem.get(helper.getLevel());
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(system.personalComputersOf(mainframe.networkUuid()).size() == 1,
                        "running, it joins its network through the cable behind it"))
                .thenExecute(() -> notebook.setLidOpen(false))
                .thenExecuteAfter(SETTLE, () -> helper.assertTrue(system.personalComputersOf(
                        mainframe.networkUuid()).isEmpty(), "asleep, its lid closed, it is off its network"))
                .thenExecute(() -> notebook.setLidOpen(true))
                .thenWaitUntil(() -> helper.assertTrue(system.personalComputersOf(mainframe.networkUuid()).size() == 1,
                        "awake again, it joins again"))
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void notebook_pickedUpAndSetDownAgain_isTheSameMachine(final GameTestHelper helper) {
        final NotebookBlockEntity first = place(helper, SEATED, ItemStack.EMPTY);
        first.setLidOpen(false);
        final NotebookId id = first.notebookId();
        helper.getLevel().destroyBlock(helper.absolutePos(DESK), true);
        final ItemStack given = dropped(helper);
        helper.assertTrue(id != null && id.value().equals(given.get(ComputingComponents.NOTEBOOK_ID.get())),
                "it is given back as itself");
        final NotebookBlockEntity again = place(helper, SEATED, given);
        helper.assertTrue(id.equals(again.notebookId()), "set down again, it is the same notebook");
        helper.assertFalse(again.lidOpen(), "as it was left, its lid closed");
        helper.succeed();
    }

    /** Its item destroyed, a notebook is let go; a copy of that item that turns up after is that notebook still. */
    @GameTest(template = ARENA)
    public static void notebook_destroyedLyingInTheWorld_isKeptForACopyOfItsItem(final GameTestHelper helper) {
        final NotebookBlockEntity first = place(helper, SEATED, ItemStack.EMPTY);
        first.setLidOpen(false);
        helper.getLevel().destroyBlock(helper.absolutePos(DESK), true);
        final AABB around = new AABB(helper.absolutePos(DESK)).inflate(3.0);
        final ItemEntity lying = helper.getLevel().getEntitiesOfClass(ItemEntity.class, around).stream()
                .filter(entity -> entity.getItem().has(ComputingComponents.NOTEBOOK_ID.get())).findFirst()
                .orElseThrow(() -> new IllegalStateException("the notebook gave nothing back"));
        final ItemStack copy = lying.getItem().copy();
        // Burnt, blown up or fallen out of the world: the notebook is gone, and its machine is kept no longer.
        lying.kill();
        final NotebookId id = Objects.requireNonNull(first.notebookId());
        helper.assertTrue(NotebookSaves.get(helper.getLevel().getServer()).take(id.value()) == null,
                "its machine is let go");
        final NotebookBlockEntity again = place(helper, SEATED, copy);
        helper.assertTrue(id.equals(again.notebookId()) && !again.lidOpen(),
                "the copy of its item, the only one left, is the notebook as it was, its lid closed");
        helper.succeed();
    }

    /** Burned where it lay, a notebook is gone, and its machine is let go rather than kept among those at rest. */
    @GameTest(template = ARENA)
    public static void notebook_burnedLyingInTheWorld_isLetGo(final GameTestHelper helper) {
        final NotebookBlockEntity first = place(helper, SEATED, ItemStack.EMPTY);
        final NotebookId id = first.notebookId();
        helper.getLevel().destroyBlock(helper.absolutePos(DESK), true);
        final AABB around = new AABB(helper.absolutePos(DESK)).inflate(3.0);
        final ItemEntity lying = helper.getLevel().getEntitiesOfClass(ItemEntity.class, around).stream()
                .filter(entity -> entity.getItem().has(ComputingComponents.NOTEBOOK_ID.get())).findFirst()
                .orElseThrow(() -> new IllegalStateException("the notebook gave nothing back"));
        lying.hurt(helper.getLevel().damageSources().inFire(), BURNS_AWAY);
        helper.assertTrue(lying.isRemoved(), "the fire burns the notebook away");
        helper.assertTrue(id != null && NotebookSaves.get(helper.getLevel().getServer()).take(id.value()) == null,
                "and its machine goes with it");
        helper.succeed();
    }

    /** Taken by a player in creative, a notebook leaves no item, and so no machine kept for an item to come. */
    @GameTest(template = ARENA)
    public static void notebook_takenInCreative_leavesNoMachineBehind(final GameTestHelper helper) {
        final NotebookBlockEntity first = place(helper, SEATED, ItemStack.EMPTY);
        final NotebookId id = first.notebookId();
        final ServerPlayer player = GameTestPlayers.connected(helper, "nb-creative");
        try {
            player.setGameMode(GameType.CREATIVE);
            player.gameMode.destroyBlock(helper.absolutePos(DESK));
        } finally {
            GameTestPlayers.leave(player);
        }
        helper.assertFalse(helper.getBlockState(DESK).getBlock() instanceof NotebookBlock, "the notebook is taken");
        helper.assertTrue(id != null && NotebookSaves.get(helper.getLevel().getServer()).take(id.value()) == null,
                "and nothing of its machine is kept");
        helper.succeed();
    }

    /** A copy of a notebook standing on a desk, set down too, is a notebook of its own, not the first one's machine. */
    @GameTest(template = ARENA)
    public static void notebook_copyOfOneOnADesk_isANotebookOfItsOwnSetDown(final GameTestHelper helper) {
        final NotebookBlockEntity first = place(helper, SEATED, ItemStack.EMPTY);
        final NotebookId id = first.notebookId();
        final NotebookBlock block = Notebooks.block(model(SEATED));
        final ItemStack copy = new ItemStack(block);
        copy.set(ComputingComponents.NOTEBOOK_ID.get(), Objects.requireNonNull(id).value());
        helper.setBlock(BRICK, block.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,
                Direction.EAST));
        block.setPlacedBy(helper.getLevel(), helper.absolutePos(BRICK), helper.getBlockState(BRICK), null, copy);
        final NotebookBlockEntity second = (NotebookBlockEntity) helper.getBlockEntity(BRICK);
        helper.assertFalse(id.equals(second.notebookId()), "the copy gets an identity of its own");
        helper.assertTrue(NotebookMachines.find(helper.getLevel(), id) == first, "and the first keeps its own");
        helper.succeed();
    }

    /** Copied with its desk, as a clone command and a structure copy it, it is another notebook, asleep or not. */
    @GameTest(template = ARENA)
    public static void notebook_copiedWithItsDesk_isANotebookOfItsOwn(final GameTestHelper helper) {
        final NotebookBlockEntity first = place(helper, SEATED, ItemStack.EMPTY);
        first.setLidOpen(false);
        final NotebookId id = Objects.requireNonNull(first.notebookId());
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final CompoundTag saved = first.saveWithFullMetadata(helper.getLevel().registryAccess());
                    helper.setBlock(BRICK, helper.getBlockState(DESK));
                    helper.getBlockEntity(BRICK).loadWithComponents(saved, helper.getLevel().registryAccess());
                })
                .thenExecuteAfter(SETTLE, () -> {
                    final NotebookBlockEntity copy = (NotebookBlockEntity) helper.getBlockEntity(BRICK);
                    helper.assertTrue(id.equals(first.notebookId()), "the first keeps its identity");
                    helper.assertTrue(copy.notebookId() != null && !id.equals(copy.notebookId()),
                            "the copy has one of its own: " + copy.notebookId());
                    helper.assertTrue(NotebookMachines.find(helper.getLevel(), id) == first
                            && NotebookMachines.find(helper.getLevel(), copy.notebookId()) == copy,
                            "and each is found by its own");
                    helper.setBlock(BRICK, Blocks.AIR);
                })
                .thenExecuteAfter(SETTLE, () -> helper.assertTrue(NotebookMachines.find(helper.getLevel(), id) == first,
                        "with the copy broken, the first is found still"))
                .thenSucceed();
    }

    /**
     * Asleep on a dock, its lid closed and the dock's displays off, a notebook still charges from the dock's line. In
     * the batch that draws energy, since a world that draws none charges nothing from a line.
     */
    @GameTest(template = ARENA, timeoutTicks = 200, batch = TestComputerEnergy.BATCH)
    public static void dock_chargesANotebookAsleepOnIt(final GameTestHelper helper) {
        dock(helper, NotebookDock.PORT_REPLICATOR);
        final ServerPlayer player = GameTestPlayers.join(helper, "nb-dock-sleep");
        setOnDock(helper, player, SEATED);
        GameTestPlayers.leave(player);
        final NotebookBlockEntity notebook = notebook(helper);
        notebook.setDrivesDisplaysClosed(false);
        notebook.setLidOpen(false);
        notebook.battery().set(ComputingComponents.NOTEBOOK_BATTERY_CHARGE.get(), 0);
        final Direction back = NotebookBlock.back(helper.getBlockState(DESK));
        helper.onEachTick(() -> {
            final IEnergyPort line = notebook.dockEnergy(back);
            if (line != null) {
                line.receive(Long.MAX_VALUE / 2, false);
            }
        });
        helper.startSequence()
                .thenExecuteAfter(40, () -> {
                    helper.assertFalse(notebook.awake(), "it sleeps on the dock");
                    helper.assertTrue(notebook.batteryShare() > 0.0, "and its battery charges from the dock: "
                            + notebook.batteryShare());
                })
                .thenSucceed();
    }

    /**
     * A notebook carried on the network's Wi-Fi and then put away (in a chest, dropped, gone with a player who left)
     * leaves its network, so the network never counts on a machine no one carries.
     */
    @GameTest(template = ARENA, timeoutTicks = 1600)
    public static void notebook_carriedOnWifiAndPutAway_leavesItsNetwork(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final MainframeBlockEntity mainframe = world.placeRunningMainframe(MAINFRAME);
        world.setBlock(new BlockPos(2, 2, 2), ComputingModule.HBW_CABLE);
        world.setBlock(new BlockPos(3, 2, 2), ComputingModule.PERSONAL_ROUTER.get());
        world.setBlock(new BlockPos(4, 2, 2), ComputingModule.ETHERNET_CABLE);
        helper.setBlock(ON_THE_LINE, ComputingModule.TRANSITION_ACCESS_POINT.get().defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.EAST)
                .setValue(AccessPointBlock.MOUNT, AccessPointMount.DESK));
        final NotebookBlock block = Notebooks.block(model(RUNNING));
        final ItemStack stack = new ItemStack(block);
        final ServerPlayer player = GameTestPlayers.connected(helper, "nb-wifi");
        player.setPos(Vec3.atCenterOf(helper.absolutePos(NEAR_THE_POINT)));
        final boolean[] carried = {true};
        helper.onEachTick(() -> {
            if (carried[0]) {
                NotebookMachines.carried(player, stack, block);
            }
        });
        final NotebookBlockEntity machine = NotebookMachines.carried(player, stack, block);
        helper.assertTrue(machine.installOs(FRAMES_10), "Frames 10 goes onto its disk");
        machine.setSystemWelcome(machine.systemWelcome().met());
        machine.togglePower();
        final NetworkSystem system = NetworkSystem.get(helper.getLevel());
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> helper.assertTrue(machine.joinWifi(helper.getLevel(),
                        mainframe.networkUuid(), "", true) == WifiJoin.JOINED, "it joins the network's Wi-Fi"))
                .thenWaitUntil(() -> helper.assertTrue(system.personalComputersOf(mainframe.networkUuid()).size() == 1,
                        "carried, it is on the network"))
                .thenExecute(() -> carried[0] = false)
                .thenWaitUntil(() -> helper.assertTrue(system.personalComputersOf(mainframe.networkUuid()).isEmpty(),
                        "put away, it leaves the network"))
                .thenExecute(() -> GameTestPlayers.leave(player))
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void notebook_carried_runsAsTheSameMachineWhereItsPlayerStands(final GameTestHelper helper) {
        final NotebookBlockEntity first = place(helper, SEATED, ItemStack.EMPTY);
        final NotebookId id = first.notebookId();
        final NotebookBlock block = Notebooks.block(model(SEATED));
        helper.getLevel().destroyBlock(helper.absolutePos(DESK), true);
        final ItemStack given = dropped(helper);
        final ServerPlayer player = GameTestPlayers.connected(helper, "nb-carrier");
        try {
            player.setPos(Vec3.atCenterOf(helper.absolutePos(BRICK)));
            final NotebookBlockEntity carried = NotebookMachines.carried(player, given, block);
            helper.assertTrue(carried.isCarried(), "in a hand, it stands in no block");
            helper.assertTrue(id != null && id.equals(carried.notebookId()), "and it is the same notebook");
            helper.assertTrue(carried.getBlockPos().equals(player.blockPosition()), "where its player stands");
        } finally {
            GameTestPlayers.leave(player);
        }
        final NotebookBlockEntity again = place(helper, SEATED, given);
        helper.assertTrue(id.equals(again.notebookId()), "set down, the machine it ran as is the one on the desk");
        helper.succeed();
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void charger_chargesTheBatteryOfASleepingNotebookAndWearsIt(final GameTestHelper helper) {
        final NotebookBlockEntity notebook = place(helper, SEATED, ItemStack.EMPTY);
        notebook.setLidOpen(false);
        notebook.battery().set(ComputingComponents.NOTEBOOK_BATTERY_CHARGE.get(), 0);
        final NotebookChargerBlockEntity charger = charger(helper);
        helper.onEachTick(() -> feed(charger));
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> charger.plug(helper.absolutePos(DESK)))
                .thenExecuteAfter(40, () -> {
                    helper.assertTrue(charger.plugged() && charger.charging(), "its cord charges the notebook");
                    helper.assertTrue(notebook.batteryShare() > 0.0, "asleep, into its battery: "
                            + notebook.batteryShare());
                    helper.assertTrue(notebook.battery().getOrDefault(
                            ComputingComponents.NOTEBOOK_BATTERY_CYCLES.get(), 0) > 0,
                            "and charged a tick at a time, the battery wears by it");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void charger_letsGoOfANotebookThatIsGone(final GameTestHelper helper) {
        place(helper, SEATED, ItemStack.EMPTY);
        final NotebookChargerBlockEntity charger = charger(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> charger.plug(helper.absolutePos(DESK)))
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(charger.plugged(), "plugged into the notebook, it stays");
                    helper.getLevel().destroyBlock(helper.absolutePos(DESK), false);
                })
                .thenExecuteAfter(SETTLE, () -> helper.assertFalse(charger.plugged(),
                        "the notebook gone, its cord comes back to it"))
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void cord_heldByAPlayerWhoLeaves_isLetGo(final GameTestHelper helper) {
        final ServerPlayer player = GameTestPlayers.connected(helper, "nb-cord");
        NotebookCords.hold(player, helper.absolutePos(BRICK));
        helper.assertTrue(helper.absolutePos(BRICK).equals(NotebookCords.held(player)), "the cord is in hand");
        GameTestPlayers.leave(player);
        helper.assertTrue(NotebookCords.held(player) == null, "a player who leaves lets go of the cord");
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void dock_takesANotebookOfItsEraAndIsLeftWhenItIsPickedUp(final GameTestHelper helper) {
        dock(helper, NotebookDock.PORT_REPLICATOR);
        final ServerPlayer player = GameTestPlayers.join(helper, "nb-docker");
        setOnDock(helper, player, SEATED);
        final BlockState standing = helper.getBlockState(DESK);
        helper.assertTrue(standing.getBlock() instanceof NotebookBlock && NotebookBlock.docked(standing)
                && standing.getValue(NotebookBlock.DOCK) == NotebookDock.PORT_REPLICATOR,
                "the notebook stands on the dock: " + standing);
        helper.getLevel().destroyBlock(helper.absolutePos(DESK), false);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.killAllEntities();
                    helper.assertTrue(helper.getBlockState(DESK).getBlock() instanceof NotebookDockBlock,
                            "picked up, it leaves the dock where it stood: " + helper.getBlockState(DESK));
                })
                .thenSucceed();
        GameTestPlayers.leave(player);
    }

    @GameTest(template = ARENA)
    public static void dock_refusesANotebookOfAnotherEra(final GameTestHelper helper) {
        dock(helper, NotebookDock.USB_DOCK);
        final ServerPlayer player = GameTestPlayers.connected(helper, "nb-wrong-dock");
        try {
            setOnDock(helper, player, SEATED);
            helper.assertTrue(helper.getBlockState(DESK).getBlock() instanceof NotebookDockBlock,
                    "a Standard dock takes no Legacy notebook");
            helper.assertTrue(player.getMainHandItem().is(Notebooks.block(model(SEATED)).asItem()),
                    "which stays in the hand");
        } finally {
            GameTestPlayers.leave(player);
        }
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void dock_givesAFormworkItsLineAndNetworkThroughItsUsbC(final GameTestHelper helper) {
        dock(helper, NotebookDock.USB_C_DOCK);
        final ServerPlayer player = GameTestPlayers.join(helper, "nb-formwork");
        setOnDock(helper, player, FORMWORK);
        GameTestPlayers.leave(player);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final NotebookBlockEntity notebook = notebook(helper);
                    final BlockState state = helper.getBlockState(DESK);
                    helper.assertTrue(state.getValue(NotebookBlock.NETWORK), "the dock's network through USB-C");
                    helper.assertTrue(notebook.dockEnergy(NotebookBlock.back(state)) != null,
                            "the dock's line behind it");
                    helper.assertTrue(notebook.dockEnergy(NotebookBlock.back(state).getOpposite()) == null,
                            "and nowhere else");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void formwork_hasThePortsOfTheCardsInItsBays(final GameTestHelper helper) {
        final NotebookBlockEntity formwork = place(helper, FORMWORK, ItemStack.EMPTY);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final BlockState state = helper.getBlockState(DESK);
                    helper.assertTrue(state.getValue(NotebookBlock.CHARGES)
                            && state.getValue(NotebookBlock.PERIPHERALS),
                            "its factory cards charge it and link its peripherals");
                    helper.assertFalse(state.getValue(NotebookBlock.NETWORK), "with no Ethernet card, no network");
                    formwork.bays().setStackInSlot(3, new ItemStack(Notebooks.formworkCard(FormworkPort.ETHERNET)));
                })
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(helper.getBlockState(DESK).getValue(NotebookBlock.NETWORK),
                            "an Ethernet card takes the network cable");
                    for (int i = 0; i < formwork.bays().getSlots(); i++) {
                        formwork.bays().setStackInSlot(i, ItemStack.EMPTY);
                    }
                })
                .thenExecuteAfter(SETTLE, () -> {
                    final BlockState state = helper.getBlockState(DESK);
                    helper.assertFalse(state.getValue(NotebookBlock.CHARGES)
                            || state.getValue(NotebookBlock.PERIPHERALS) || state.getValue(NotebookBlock.NETWORK),
                            "its bays empty, it has no port at all");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void notebook_closed_opensItsUndersideWindowAndKeepsIt(final GameTestHelper helper) {
        final NotebookBlockEntity notebook = place(helper, SEATED, ItemStack.EMPTY);
        notebook.setLidOpen(false);
        final ServerPlayer player = GameTestPlayers.connected(helper, "nb-underside");
        try {
            final BlockPos at = helper.absolutePos(DESK);
            player.setPos(Vec3.atCenterOf(at.east()));
            player.setShiftKeyDown(true);
            helper.getBlockState(DESK).useWithoutItem(helper.getLevel(), player,
                    new BlockHitResult(Vec3.atCenterOf(at), Direction.EAST, at, false));
            helper.assertTrue(player.containerMenu instanceof NotebookMenu, "closed, it opens its underside");
            helper.assertTrue(player.containerMenu.stillValid(player), "and the window stays open");
        } finally {
            GameTestPlayers.leave(player);
        }
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void recipes_makeEveryNotebookAndWhatGoesWithIt(final GameTestHelper helper) {
        final Set<Item> made = helper.getLevel().getRecipeManager().getRecipes().stream()
                .map(holder -> holder.value().getResultItem(helper.getLevel().registryAccess()).getItem())
                .collect(Collectors.toSet());
        // The Exa's notebooks, battery, charger and dock come with the Exa's own recipes, later.
        for (final NotebookModel model : NotebookCatalogue.ALL) {
            if (!model.era().equals(HardwareEra.EXA)) {
                helper.assertTrue(made.contains(Notebooks.block(model).asItem()), "a recipe makes " + model.id());
            }
        }
        for (final ItemEntry<NotebookBatteryItem> battery : Notebooks.BATTERIES) {
            final NotebookBatteryItem item = battery.get();
            helper.assertTrue(item.era().equals(HardwareEra.EXA) || made.contains(item), "a recipe makes " + item);
        }
        for (final BlockEntry<NotebookChargerBlock> charger : Notebooks.CHARGERS) {
            final NotebookChargerBlock block = charger.get();
            helper.assertTrue(block.era().equals(HardwareEra.EXA) || made.contains(block.asItem()),
                    "a recipe makes " + block);
        }
        for (final NotebookDock dock : Notebooks.DOCKS.keySet()) {
            helper.assertTrue(dock == NotebookDock.EXA_DOCK || made.contains(Notebooks.dockBlock(dock).asItem()),
                    "a recipe makes the " + dock.path());
        }
        helper.assertTrue(made.contains(Notebooks.KEYBOARD.get()), "a recipe makes the notebook keyboard");
        for (final FormworkPort port : FormworkPort.values()) {
            helper.assertTrue(made.contains(Notebooks.formworkCard(port)),
                    "a recipe makes the " + port.path() + " card");
        }
        helper.succeed();
    }

    private static NotebookModel model(final String id) {
        return NotebookCatalogue.byId(id).orElseThrow(() -> new IllegalStateException("no notebook " + id));
    }

    /* The notebook {@code id} set on the desk from {@code stack}, as a player sets one down. */
    private static NotebookBlockEntity place(final GameTestHelper helper, final String id, final ItemStack stack) {
        final NotebookBlock block = Notebooks.block(model(id));
        helper.setBlock(DESK, block.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,
                Direction.EAST));
        block.setPlacedBy(helper.getLevel(), helper.absolutePos(DESK), helper.getBlockState(DESK), null, stack);
        return notebook(helper);
    }

    private static NotebookBlockEntity notebook(final GameTestHelper helper) {
        if (!(helper.getBlockEntity(DESK) instanceof NotebookBlockEntity notebook)) {
            throw new IllegalStateException("no notebook at " + DESK);
        }
        return notebook;
    }

    /* A Legacy charger beside the notebook, its line behind it. */
    private static NotebookChargerBlockEntity charger(final GameTestHelper helper) {
        final Block block = Notebooks.CHARGERS.get(HardwareEra.seriesLevel(HardwareEra.LEGACY)).get();
        helper.setBlock(BRICK, block.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,
                Direction.EAST));
        if (!(helper.getBlockEntity(BRICK) instanceof NotebookChargerBlockEntity charger)) {
            throw new IllegalStateException("no charger at " + BRICK);
        }
        return charger;
    }

    /* Its line brings the charger as much as it holds. */
    private static void feed(final NotebookChargerBlockEntity charger) {
        final IEnergyPort port = charger.energyPort(NotebookChargerBlock.cableFace(charger.getBlockState()));
        if (port != null) {
            port.receive(Long.MAX_VALUE / 2, false);
        }
    }

    private static void dock(final GameTestHelper helper, final NotebookDock dock) {
        helper.setBlock(DESK, Notebooks.dockBlock(dock).defaultBlockState()
                .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST));
    }

    /* {@code player}, holding the notebook {@code id}, uses it on the dock at the desk. */
    private static void setOnDock(final GameTestHelper helper, final ServerPlayer player, final String id) {
        final ItemStack notebook = new ItemStack(Notebooks.block(model(id)));
        player.setItemInHand(InteractionHand.MAIN_HAND, notebook);
        final BlockPos at = helper.absolutePos(DESK);
        helper.getBlockState(DESK).useItemOn(notebook, helper.getLevel(), player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(at), Direction.UP, at, false));
    }

    /*
     * The notebook given back beside the desk, taken up as a player picks it up: the item leaves the world without
     * being destroyed, which would let its machine go.
     */
    private static ItemStack dropped(final GameTestHelper helper) {
        final AABB around = new AABB(helper.absolutePos(DESK)).inflate(3.0);
        for (final ItemEntity entity : helper.getLevel().getEntitiesOfClass(ItemEntity.class, around)) {
            if (entity.getItem().has(ComputingComponents.NOTEBOOK_ID.get())) {
                final ItemStack taken = entity.getItem().copy();
                entity.discard();
                return taken;
            }
        }
        throw new IllegalStateException("the notebook gave nothing back");
    }
}
