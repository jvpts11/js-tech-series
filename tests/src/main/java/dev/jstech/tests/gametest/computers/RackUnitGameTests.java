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
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.PartRefusals;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.ExpansionCardKind;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.item.ServerHardwareHandler;
import dev.jstech.computers.item.ServerItem;
import dev.jstech.computers.item.StorageCards;
import dev.jstech.computers.menu.ServerRackMenu;
import dev.jstech.computers.operation.payload.FirmwareStatePayload;
import dev.jstech.computers.operation.payload.firmware.FirmwarePayloads;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.rack.RackChassis;
import dev.jstech.computers.rack.RackLayout;
import dev.jstech.computers.rack.RaidMode;
import dev.jstech.computers.rack.ServerConsoles;
import dev.jstech.computers.registry.ComputerRegistry;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.storage.DriveVolumes;
import dev.jstech.computers.storage.ServerStore;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.PartSheets;
import dev.jstech.tests.testkit.computers.ServerStacks;
import dev.jstech.tests.testkit.computers.TestComputerLoad;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * The rack-unit model of the Server Rack: front-panel hotswap slots belong to the rack, a mounted
 * chassis claims the drive slots of the rows it occupies, and server storage is the
 * union of the claimed bay drives, so drives (and their data) stay in the rack when the server
 * itself is pulled.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class RackUnitGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 4;
    /* Ticks for machines just mounted to be at work: a tick said, the next drawn by. */
    private static final int LOAD_TICKS = 3;
    /* A storage server's ten bays full, and one drive more, on the shelf under it. */
    private static final int SHELVED_MIRROR = 11;

    private static ServerRackBlockEntity placeRack(final GameTestHelper helper, final BlockPos pos) {
        helper.setBlock(pos, ComputingModule.SERVER_RACK.get());
        if (!(helper.getBlockEntity(pos) instanceof ServerRackBlockEntity rack)) {
            throw new IllegalStateException("no server rack at " + pos);
        }
        return rack;
    }

    private static ItemStack nvmeDrive() {
        return new ItemStack(ComputingModule.disk(StorageTier.NVME, DiskSize.TB_1));
    }

    /*
     * Asking a mounted unit's bay how many it takes leaves the unit where it is: once, the question took it out and
     * put it back, a running server's session lost. And a unit carried onto a row a taller unit covers stays in hand.
     */
    @GameTest(template = ARENA)
    public static void rackMenu_aCoveredRowKeepsTheCarriedUnitAndABayKeepsItsServer(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = placeRack(helper, new BlockPos(2, 2, 2));
        helper.assertTrue(rack.getServers().insertItem(2, ServerStacks.defaultStorageServer(), false).isEmpty(),
                "a 2U storage server mounts at row 2, covering row 3");
        final FakePlayer player = FakePlayerFactory.getMinecraft(helper.getLevel());
        player.getInventory().clearContent();
        final ServerRackMenu menu = new ServerRackMenu(0, player.getInventory(), rack);
        final ItemStack mounted = rack.getServers().getStackInSlot(2);
        helper.assertTrue(menu.getSlot(2).getMaxStackSize(ServerStacks.defaultServer()) == 1, "a bay takes one unit");
        helper.assertTrue(rack.getServers().getStackInSlot(2) == mounted, "and asking leaves its server mounted");
        menu.setCarried(ServerStacks.defaultServer());
        menu.clicked(3, 0, ClickType.PICKUP, player);
        helper.assertTrue(menu.getCarried().is(ComputingModule.SERVER.get())
                        && rack.getServers().getStackInSlot(3).isEmpty(),
                "a unit carried onto the covered row stays in hand; carried " + menu.getCarried()
                        + ", row 3 " + rack.getServers().getStackInSlot(3));
        helper.assertTrue(rack.getServers().getStackInSlot(2).is(ComputingModule.STORAGE_SERVER.get()),
                "and the storage server stays mounted");
        helper.succeed();
    }

    /* A Vent Panel carried onto a row of the rack's window mounts there, and the rack draws its face at that row. */
    @GameTest(template = ARENA)
    public static void rackMenu_mountsAVentPanelAtTheRowClicked(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = placeRack(helper, new BlockPos(2, 2, 2));
        final FakePlayer player = FakePlayerFactory.getMinecraft(helper.getLevel());
        player.getInventory().clearContent();
        final ServerRackMenu menu = new ServerRackMenu(0, player.getInventory(), rack);
        menu.setCarried(new ItemStack(ComputingModule.VENT_PANEL.get()));
        menu.clicked(2, 0, ClickType.PICKUP, player);
        helper.assertTrue(menu.getCarried().isEmpty()
                        && rack.getServers().getStackInSlot(2).is(ComputingModule.VENT_PANEL.get()),
                "the panel mounts at row 2; carried " + menu.getCarried() + ", row 2 "
                        + rack.getServers().getStackInSlot(2));
        helper.assertTrue(rack.unitCodeAt(2) == ServerRackBlockEntity.UNIT_VENT_PANEL_VINTAGE
                        + HardwareEra.partsIndex(rack.rackEra()),
                "and the rack draws the panel's face there; got " + rack.unitCodeAt(2));
        helper.succeed();
    }

    /** A hit on the given face of {@code pos}, {@code up} blocks above the block's floor, at its centre. */
    private static BlockHitResult hitOn(final GameTestHelper helper, final BlockPos pos, final Direction face,
                                        final double up) {
        final BlockPos abs = helper.absolutePos(pos);
        final double x = abs.getX() + 0.5 + face.getStepX() * 0.5;
        final double z = abs.getZ() + 0.5 + face.getStepZ() * 0.5;
        return new BlockHitResult(new Vec3(x, abs.getY() + up, z), face, abs, false);
    }

    private static int mountedServers(final ServerRackBlockEntity rack) {
        int count = 0;
        for (int row = 0; row < ServerRackBlockEntity.CAPACITY_U; row++) {
            if (rack.getServers().getStackInSlot(row).getItem() instanceof ServerItem) {
                count++;
            }
        }
        return count;
    }

    @GameTest(template = ARENA)
    public static void mountFromHand_seatsTheUnitInTheRowUnderTheCrosshair(final GameTestHelper helper) {
        final BlockPos pos = new BlockPos(2, 2, 2);
        final ServerRackBlockEntity rack = placeRack(helper, pos);   // faces NORTH: the front is its north face
        final Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    /*
                     * Half a block up the origin's front is texel 16: the second rack unit from the
                     * bottom, which is row 6 counted from the top.
                     */
                    player.setItemInHand(InteractionHand.MAIN_HAND, ServerStacks.defaultServer());
                    helper.useBlock(pos, player, hitOn(helper, pos, Direction.NORTH, 0.5));
                    helper.assertTrue(rack.getServers().getStackInSlot(6).getItem() instanceof ServerItem,
                            "the server seats in the row under the crosshair");
                    helper.assertTrue(player.getItemInHand(InteractionHand.MAIN_HAND).isEmpty(),
                            "the hand is empty: the server went in");
                    // The same row again is refused; nothing sneaks into another row.
                    player.setItemInHand(InteractionHand.MAIN_HAND, ServerStacks.defaultServer());
                    helper.useBlock(pos, player, hitOn(helper, pos, Direction.NORTH, 0.5));
                    helper.assertTrue(mountedServers(rack) == 1
                                    && !player.getItemInHand(InteractionHand.MAIN_HAND).isEmpty(),
                            "a taken row refuses the unit instead of seating it elsewhere");
                    // The bottom row (texel 8) cannot take a 2U chassis: refused, not moved up.
                    player.setItemInHand(InteractionHand.MAIN_HAND,
                            new ItemStack(ComputingModule.STORAGE_SERVER.get()));
                    helper.useBlock(pos, player, hitOn(helper, pos, Direction.NORTH, 0.25));
                    helper.assertTrue(mountedServers(rack) == 1 && rack.getServers().getStackInSlot(7).isEmpty(),
                            "a 2U chassis aimed at the bottom row is refused");
                    // Aimed at a side, the unit takes the first row that fits, top down.
                    helper.useBlock(pos, player, hitOn(helper, pos, Direction.WEST, 0.5));
                    helper.assertTrue(rack.getServers().getStackInSlot(0).getItem() instanceof ServerItem
                                    && player.getItemInHand(InteractionHand.MAIN_HAND).isEmpty(),
                            "from the side the 2U chassis takes the top row");
                })
                .thenSucceed();
    }

    /**
     * How hot a cabinet runs belongs to the cabinet, cabled or not. The screen's reading used to be written only
     * for a server registered on a data network, so a rack off the network (and every supercomputer rack, which
     * is never on one directly) read nothing, which the screen shows as running free.
     */
    @GameTest(template = ARENA)
    public static void throttle_isReportedForARackOffTheNetwork(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = placeRack(helper, new BlockPos(2, 2, 2));
        TestWorldBuilder.mountDefaultServer(rack, 0);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final int shown = rack.throttleShown();
                    helper.assertTrue(shown > 0 && shown == rack.thermalThrottlePercent(),
                            "the screen reads the cabinet's own throttle, " + rack.thermalThrottlePercent()
                                    + "%, with no network; it read " + shown);
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void frontSlots_roleGatesDriveInsertion(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = placeRack(helper, new BlockPos(2, 2, 2));
        rack.getServers().setStackInSlot(0, ServerStacks.defaultServer());
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    // The Standard 1U server chassis cables 4 drive slots in its row.
                    helper.assertTrue(rack.getFrontSlots().insertItem(0, nvmeDrive(), false).isEmpty(),
                            "a drive slot of the occupied row must accept a drive");
                    helper.assertTrue(rack.getFrontSlots().insertItem(3, nvmeDrive(), false).isEmpty(),
                            "the fourth slot is a drive bay too");
                    helper.assertTrue(!rack.getFrontSlots().insertItem(4, nvmeDrive(), false).isEmpty(),
                            "a slot beyond the chassis budgets must reject a drive");
                    helper.assertTrue(!rack.getFrontSlots()
                                    .insertItem(RackLayout.SLOTS_PER_U, nvmeDrive(), false).isEmpty(),
                            "a row with no mounted unit must reject a drive");
                })
                .thenSucceed();
    }

    /** A server pulled out takes its drives, and their data, into its item, and mounted again brings them back. */
    @GameTest(template = ARENA)
    public static void pullingServer_takesItsDrivesAndDataWithIt(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = placeRack(helper, new BlockPos(2, 2, 2));
        rack.getServers().setStackInSlot(0, ServerStacks.defaultServer());
        helper.assertTrue(rack.insertDrive(0, nvmeDrive()), "the bay must take the first drive");
        helper.assertTrue(rack.insertDrive(0, nvmeDrive()), "the bay must take the second drive");
        TestWorldBuilder.giveSystem(rack, 0);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final long stored = rack.getServerStorage(0).insert(StorageKey.of(Items.COBBLESTONE), 100L);
                    helper.assertTrue(stored == 100L, "the bay drives must hold 100 items; got " + stored);

                    final ItemStack pulled = rack.getServers().extractItem(0, 1, false);
                    final ItemContainerContents carried = pulled.get(ComputingComponents.SERVER_DRIVES.get());
                    helper.assertTrue(carried != null && carried.nonEmptyStream().count() == 2,
                            "the pulled server carries its two drives; got " + carried);
                    helper.assertTrue(rack.getFrontSlots().getStackInSlot(0).isEmpty()
                                    && rack.getFrontSlots().getStackInSlot(1).isEmpty(),
                            "and its bays are left empty");

                    // Mounted three rows lower, its drives go into that row's bays, with their data.
                    helper.assertTrue(rack.getServers().insertItem(3, pulled, false).isEmpty(), "it mounts again");
                    final ItemStack firstBay = rack.getFrontSlots().getStackInSlot(3 * RackLayout.SLOTS_PER_U);
                    helper.assertTrue(DriveVolumes.isDisk(firstBay) && !rack.getServers().getStackInSlot(3)
                                    .has(ComputingComponents.SERVER_DRIVES.get()),
                            "its drives are back in its new bays and out of its item");
                    final long recovered = rack.getServerStorage(3).count(Items.COBBLESTONE);
                    helper.assertTrue(recovered == 100L, "the data came with the drives; got " + recovered);
                })
                .thenSucceed();
    }

    /** A drive whose bay is taken stays in the server's item, so nothing is lost. */
    @GameTest(template = ARENA)
    public static void mountingServer_keepsTheDriveWhoseBayIsTaken(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = placeRack(helper, new BlockPos(2, 2, 2));
        rack.getServers().setStackInSlot(0, ServerStacks.defaultServer());
        rack.insertDrive(0, nvmeDrive());
        rack.insertDrive(0, nvmeDrive());
        final ItemStack pulled = rack.getServers().extractItem(0, 1, false);
        // A drive already in its first bay when it comes back.
        rack.getFrontSlots().setStackInSlot(0, nvmeDrive());
        helper.assertTrue(rack.getServers().insertItem(0, pulled, false).isEmpty(), "the server mounts");
        final ItemContainerContents left = rack.getServers().getStackInSlot(0)
                .get(ComputingComponents.SERVER_DRIVES.get());
        helper.assertTrue(left != null && left.nonEmptyStream().count() == 1,
                "the drive for the taken bay stays in its item; got " + left);
        helper.assertTrue(DriveVolumes.isDisk(rack.getFrontSlots().getStackInSlot(1)), "the other goes to its bay");
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void tallChassis_fitsAndBlocksCoveredRows(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = placeRack(helper, new BlockPos(2, 2, 2));
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final ItemStack storage = new ItemStack(ComputingModule.STORAGE_SERVER.get());
                    helper.assertTrue(rack.getServers().insertItem(0, storage, false).isEmpty(),
                            "a 2U chassis must mount at the top of an empty rack");
                    helper.assertTrue(!rack.getServers()
                                    .insertItem(1, new ItemStack(ComputingModule.SERVER.get()), false).isEmpty(),
                            "the row covered by the 2U chassis must reject another server");
                    helper.assertTrue(rack.getServers()
                                    .insertItem(2, new ItemStack(ComputingModule.SERVER.get()), false).isEmpty(),
                            "the first free row after the 2U chassis must accept a 1U server");
                    helper.assertTrue(!rack.getServers()
                                    .insertItem(7, new ItemStack(ComputingModule.COMPUTE_SERVER.get()), false)
                                    .isEmpty(),
                            "a 2U chassis must not hang past the bottom of the rack");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void storageChassis_claimsTenDrivesAcrossTwoRows(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = placeRack(helper, new BlockPos(2, 2, 2));
        rack.getServers().setStackInSlot(0, new ItemStack(ComputingModule.STORAGE_SERVER.get()));
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    // 10 drive slots row-major: all 5 of the first row, then all 5 of the second.
                    for (int slot = 0; slot < 2 * RackLayout.SLOTS_PER_U; slot++) {
                        helper.assertTrue(rack.getFrontSlots().insertItem(slot, nvmeDrive(), false).isEmpty(),
                                "drive slot " + slot + " of the storage chassis must accept a drive");
                    }
                    helper.assertTrue(!rack.getFrontSlots()
                                    .insertItem(RackLayout.SLOTS_PER_U * 2, nvmeDrive(), false).isEmpty(),
                            "the row below the chassis must reject a drive");
                    helper.assertTrue(rack.getServerStorage(0).capacity() > 0,
                            "the unit must read the drives of both of its rows");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void computeChassis_wiresTwoDrivesOnly(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = placeRack(helper, new BlockPos(2, 2, 2));
        rack.getServers().setStackInSlot(0, new ItemStack(ComputingModule.COMPUTE_SERVER.get()));
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(rack.getFrontSlots().insertItem(0, nvmeDrive(), false).isEmpty(),
                            "the compute chassis cables a first drive bay");
                    helper.assertTrue(rack.getFrontSlots().insertItem(1, nvmeDrive(), false).isEmpty(),
                            "and a second one");
                    helper.assertTrue(!rack.getFrontSlots().insertItem(2, nvmeDrive(), false).isEmpty(),
                            "slots beyond the compute chassis budgets must be blocked");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void rackHost_bootsFirmwareThenInstalledOs(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = placeRack(helper, new BlockPos(2, 2, 2));
        rack.getServers().setStackInSlot(0, ServerStacks.defaultServer());
        rack.insertDrive(0, nvmeDrive());
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(rack.isRunning(), "a complete powered build makes the host run");
                    helper.assertTrue(rack.needsPost(), "a freshly mounted server runs POST first");
                    helper.assertTrue(dev.jstech.computers.os.boot.BootController
                                    .targetForComputer(rack)
                                    == dev.jstech.computers.os.boot.BootController.BootTarget.FIRMWARE,
                            "with no system on the bay drive the host boots to the firmware");
                    final net.minecraft.resources.ResourceLocation mcNet =
                            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                                    JsComputers.MODID, "mc_net");
                    helper.assertTrue(rack.installOs(mcNet), "the OS must install onto the bay drive");
                    helper.assertTrue(rack.hasOs(), "the host sees the system on its bay drive");
                    helper.assertTrue(mcNet.equals(rack.installedOsId()),
                            "the installed OS id reads back from the bay drive");
                    helper.assertTrue(rack.getFrontSlots().getStackInSlot(0)
                                    .get(ComputingComponents.DISK_SYSTEMS.get()) != null,
                            "the DISK_SYSTEMS component lives on the drive itself");
                    helper.assertTrue(dev.jstech.computers.os.boot.BootController
                                    .targetForComputer(rack)
                                    != dev.jstech.computers.os.boot.BootController.BootTarget.FIRMWARE,
                            "with a system installed the host boots past the firmware");
                })
                .thenSucceed();
    }

    /**
     * What the rack sends the players who see it names the system its server boots: the client copy holds no
     * mounted servers, and a help program on the server opened on the wrong book without it.
     */
    @GameTest(template = ARENA)
    public static void rackHost_tellsItsPlayersTheSystemItBoots(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = placeRack(helper, new BlockPos(2, 2, 2));
        rack.getServers().setStackInSlot(0, ServerStacks.defaultServer());
        rack.insertDrive(0, nvmeDrive());
        final ResourceLocation mcNet = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "mc_net");
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(rack.installOs(mcNet), "the OS must install onto the bay drive");
                    helper.assertTrue(rack.getUpdateTag(helper.getLevel().registryAccess()).toString()
                            .contains(mcNet.toString()), "the update the players are sent names " + mcNet);
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void rackHost_sessionDiesWhenOsDrivePulled(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = placeRack(helper, new BlockPos(2, 2, 2));
        rack.getServers().setStackInSlot(0, ServerStacks.defaultServer());
        rack.insertDrive(0, nvmeDrive());
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    rack.installOs(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                            JsComputers.MODID, "mc_net"));
                    helper.assertTrue(rack.validateOsSession(), "an installed system validates the session");
                    // Hotswap the OS drive out: the system travels with it and the session dies.
                    final ItemStack pulled = rack.getFrontSlots().extractItem(0, 1, false);
                    helper.assertTrue(pulled.get(ComputingComponents.DISK_SYSTEMS.get()) != null,
                            "the pulled drive carries the installed system with it");
                    helper.assertTrue(!rack.validateOsSession(),
                            "pulling the OS drive kills the machine's session");
                    helper.assertTrue(!rack.hasOs(), "no drive, no system");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void rackHost_consoleTravelsWithTheServer(final GameTestHelper helper) {
        final ServerRackBlockEntity rackA = placeRack(helper, new BlockPos(1, 2, 1));
        final ServerRackBlockEntity rackB = placeRack(helper, new BlockPos(4, 2, 4));
        rackA.getServers().setStackInSlot(0, ServerStacks.defaultServer());
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    rackA.console().pushHistory("uname -a");
                    // Pulling the server flushes the live console onto the item.
                    final ItemStack moved = rackA.getServers().extractItem(0, 1, false);
                    helper.assertTrue(!moved.has(ComputingComponents.SERVER_CONSOLE.get())
                                    && ServerConsoles.of(moved) != null,
                            "the extracted server carries its console state");
                    rackB.getServers().setStackInSlot(0, moved);
                    helper.assertTrue(rackB.console().history().contains("uname -a"),
                            "the console history follows the server into the next rack");
                })
                .thenSucceed();
    }

    /* A rack server's firmware reads the server's own processor and memory, as a desk computer's does its own. */
    @GameTest(template = ARENA)
    public static void rackFirmware_readsTheServersProcessorAndMemory(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = placeRack(helper, new BlockPos(1, 2, 1));
        rack.getServers().setStackInSlot(0, ServerStacks.defaultServer());
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final FirmwareStatePayload.Machine machine = FirmwarePayloads.buildFirmwareState(
                            helper.getLevel(), rack, IHostAddress.of(rack.getBlockPos())).machine();
                    helper.assertTrue(machine.cores() > 0 && machine.ramMb() > 0 && !machine.cpuName().isEmpty(),
                            "the firmware shows the server's processor and memory; got " + machine.cores()
                                    + " cores and " + machine.ramMb() + " MB");
                })
                .thenSucceed();
    }

    /* A server saved while its session rode on the item hands it to the world's save, and comes up as itself. */
    @GameTest(template = ARENA)
    public static void rackHost_aSessionSavedOnTheItem_movesIntoTheWorld(final GameTestHelper helper) {
        final ServerRackBlockEntity rackA = placeRack(helper, new BlockPos(1, 2, 1));
        final ServerRackBlockEntity rackB = placeRack(helper, new BlockPos(4, 2, 4));
        rackA.getServers().setStackInSlot(0, ServerStacks.defaultServer());
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    rackA.console().pushHistory("uptime");
                    final ItemStack pulled = rackA.getServers().extractItem(0, 1, false);
                    final CompoundTag session = ServerConsoles.of(pulled);
                    helper.assertTrue(session != null, "the pulled server's session is in the world's save");
                    // A server as one was saved before: no id, its whole session on the item.
                    final ItemStack old = ServerStacks.defaultServer();
                    old.set(ComputingComponents.SERVER_CONSOLE.get(), session.copy());
                    rackB.getServers().setStackInSlot(0, old);
                    helper.assertTrue(rackB.console().history().contains("uptime"),
                            "a server saved with its session on the item comes up with it");
                    final ItemStack mounted = rackB.getServers().getStackInSlot(0);
                    final UUID id = mounted.get(ComputingComponents.SERVER_CONSOLE_ID.get());
                    helper.assertTrue(!mounted.has(ComputingComponents.SERVER_CONSOLE.get()) && id != null
                                    && !id.equals(pulled.get(ComputingComponents.SERVER_CONSOLE_ID.get())),
                            "and from then on its item carries only the id of a session of its own");
                })
                .thenSucceed();
    }

    /* What a rack writes into the world's save as its chunk is saved is written again once the dimension is. */
    @GameTest(template = ARENA)
    public static void rackHost_sessionWrittenWithTheChunk_isSavedAfterIt(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = placeRack(helper, new BlockPos(1, 2, 1));
        rack.getServers().setStackInSlot(0, ServerStacks.defaultServer());
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final ServerConsoles store = ServerConsoles.get(helper.getLevel().getServer());
                    rack.console().pushHistory("df -h " + System.nanoTime());
                    // The rack as its chunk saves it: its machines' sessions go into the world's save.
                    rack.saveWithoutMetadata(helper.getLevel().registryAccess());
                    helper.assertTrue(store.isDirty(), "the session written with the chunk waits to be saved");
                    NeoForge.EVENT_BUS.post(new LevelEvent.Save(helper.getLevel()));
                    helper.assertTrue(!store.isDirty(), "and is written once the dimension's chunks are");
                    final ItemStack server = rack.getServers().getStackInSlot(0);
                    helper.assertTrue(!server.has(ComputingComponents.SERVER_CONSOLE.get())
                                    && server.has(ComputingComponents.SERVER_CONSOLE_ID.get()),
                            "while the item in the chunk carries only its id");
                    helper.assertTrue(ServerConsoles.bootDisk(server) == rack.bootDiskSlot(),
                            "and the disk it boots from, for the rack's screen: " + ServerConsoles.bootDisk(server));
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void bayPower_switchDropsTheNodeFromTheNetwork(final GameTestHelper helper) {
        final RackOnNetwork fixture = rackOnNetwork(helper);
        final MainframeBlockEntity mainframe = fixture.mainframe();
        final ServerRackBlockEntity rack = fixture.rack();
        helper.startSequence()
                .thenExecuteAfter(SETTLE + 2, () -> {
                    final var net = mainframe.networkUuid();
                    helper.assertTrue(net != null, "the mainframe owns a network");
                    helper.assertTrue(NetworkSystem.get(helper.getLevel()).serversOf(net).size() == 1,
                            "the powered bay registers its server on the network");
                    rack.toggleBayPower(0);
                })
                .thenExecuteAfter(SETTLE + 2, () -> {
                    final var net = mainframe.networkUuid();
                    helper.assertTrue(NetworkSystem.get(helper.getLevel()).serversOf(net).isEmpty(),
                            "switching the bay off drops the node from the network");
                    helper.assertTrue(!rack.isRunning(), "the delegating host is off with the bay");
                    // Leave a window on the machine's desktop: the power cycle must not carry it over.
                    rack.setOpenWindows(java.util.List.of(
                            new dev.jstech.computers.os.OpenWindow(
                                    "jsc:files", 40, 30, 200, 140, false, false)));
                    rack.toggleBayPower(0);
                })
                .thenExecuteAfter(SETTLE + 2, () -> {
                    final var net = mainframe.networkUuid();
                    helper.assertTrue(NetworkSystem.get(helper.getLevel()).serversOf(net).size() == 1,
                            "switching the bay back on re-registers the node");
                    helper.assertTrue(rack.needsPost(), "a power-cycled machine POSTs again");
                    helper.assertTrue(rack.openWindows().isEmpty(),
                            "a power cycle closes every window the machine had open");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void rackWithTwoComputers_hostGoesDark(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = placeRack(helper, new BlockPos(2, 2, 2));
        rack.getServers().setStackInSlot(0, ServerStacks.defaultServer());
        rack.getServers().setStackInSlot(2, ServerStacks.defaultServer());
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    // Two computers need a KVM switch for monitor access; the direct host is dark.
                    helper.assertTrue(rack.soleComputerSlot() == -1,
                            "two mounted computers mean no single addressable machine");
                    helper.assertTrue(!rack.isRunning(), "the delegating host reports no machine");
                    helper.assertTrue(rack.console() == null, "no single console to talk to");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void kvmSwitch_letsTheMonitorAddressEachMachine(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = placeRack(helper, new BlockPos(2, 2, 2));
        rack.getServers().setStackInSlot(0, ServerStacks.defaultServer());
        rack.getServers().setStackInSlot(2, ServerStacks.defaultServer());
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(!rack.hasKvmSwitch(), "no switch is mounted yet");
                    helper.assertTrue(rack.soleComputerSlot() == -1, "so the monitor cannot pick one");

                    // Mounting the switch is what turns the bays into addressable channels.
                    helper.assertTrue(rack.getServers()
                                    .insertItem(1, new ItemStack(ComputingModule.KVM_SWITCH.get()), false).isEmpty(),
                            "the 1U switch mounts in the free row between the machines");
                    helper.assertTrue(rack.hasKvmSwitch(), "the rack now has a switch");
                    helper.assertTrue(rack.computerSlots().size() == 2,
                            "the switch is not a computer, so it adds no channel");
                    helper.assertTrue(rack.soleComputerSlot() == 0,
                            "the first machine answers by default; got " + rack.soleComputerSlot());

                    rack.setActiveChannel(2);
                    helper.assertTrue(rack.soleComputerSlot() == 2,
                            "switching the channel moves the monitor to the other machine");
                    helper.assertTrue(rack.isRunning(), "the selected machine answers as the host");

                    rack.setActiveChannel(5);
                    helper.assertTrue(rack.soleComputerSlot() == 2,
                            "an empty row is not a channel, so the selection stands");

                    // And the switch keeps its channel through a save, as the physical one would.
                    final var registries = helper.getLevel().registryAccess();
                    final CompoundTag saved = rack.saveWithoutMetadata(registries);
                    rack.setActiveChannel(0);
                    rack.loadWithComponents(saved, registries);
                    helper.assertTrue(rack.soleComputerSlot() == 2,
                            "the channel comes back from a save; got " + rack.soleComputerSlot());
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void rackUnits_spendTheSameRackUnitBudget(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = placeRack(helper, new BlockPos(2, 2, 2));
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(rack.getServers()
                                    .insertItem(0, new ItemStack(ComputingModule.STORAGE_SERVER.get()), false)
                                    .isEmpty(),
                            "the 2U storage chassis mounts at the top");
                    helper.assertTrue(!rack.getServers()
                                    .insertItem(1, new ItemStack(ComputingModule.RACK_UPS.get()), false).isEmpty(),
                            "a rack unit cannot take a row the chassis above already covers");
                    helper.assertTrue(rack.getServers()
                                    .insertItem(2, new ItemStack(ComputingModule.RACK_UPS.get()), false).isEmpty(),
                            "the free row below takes the UPS");
                    helper.assertTrue(rack.getServers()
                                    .insertItem(3, new ItemStack(ComputingModule.COOLING_UNIT.get()), false).isEmpty(),
                            "cooling takes the next row");
                    // Rack equipment cables no front slots: its rows stay blocked.
                    helper.assertTrue(rack.roleOfFrontSlot(2 * RackLayout.SLOTS_PER_U)
                                    == RackLayout.SlotRole.BLOCKED_BUDGET,
                            "a UPS wires no hotswap slots, and the slot says so");
                    helper.assertTrue(rack.computerSlots().size() == 1,
                            "rack units are equipment, never computers");
                })
                .thenSucceed();
    }

    /** A storage server with {@code drives} NVMe members and a Vaultis Array card among its expansion cards. */
    private static ServerRackBlockEntity storageArray(final GameTestHelper helper, final BlockPos pos,
                                                      final int drives) {
        final ServerRackBlockEntity rack = placeRack(helper, pos);
        rack.getServers().setStackInSlot(0, ServerStacks.raidStorageServer());
        for (int i = 0; i < drives; i++) {
            rack.insertDrive(0, nvmeDrive());
        }
        return rack;
    }

    @GameTest(template = ARENA)
    public static void raid_modeNeedsEnoughDrivesAndSetsTheLogicalVolume(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = storageArray(helper, new BlockPos(2, 2, 2), 3);
        final long perDrive = PartSheets.disk(nvmeDrive().getItem()).capacityItems();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(rack.hasRaidController(0),
                            "the card seated in the storage server is its array controller");
                    helper.assertTrue(rack.getServerStorage(0).capacity() == perDrive * 3,
                            "without a mode the drives stay independent volumes");

                    helper.assertTrue(rack.setRaidMode(0, RaidMode.RAID5), "3 drives form a RAID 5");
                    helper.assertTrue(rack.getServerStorage(0).capacity() == perDrive * 2,
                            "RAID 5 costs one drive: got " + rack.getServerStorage(0).capacity());

                    helper.assertTrue(rack.setRaidMode(0, RaidMode.RAID1), "3 drives form a mirror");
                    helper.assertTrue(rack.getServerStorage(0).capacity() == perDrive,
                            "a mirror presents a single drive's capacity");

                    helper.assertTrue(rack.setRaidMode(0, RaidMode.RAID0), "3 drives form a stripe");
                    helper.assertTrue(rack.getServerStorage(0).capacity() == perDrive * 3,
                            "a stripe presents the full sum");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void raid_settingsTravelWithTheServerOnItsCard(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = storageArray(helper, new BlockPos(2, 2, 2), 3);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(rack.setRaidMode(0, RaidMode.RAID5), "3 drives form a RAID 5");
                    final ItemStack pulled = rack.getServers().getStackInSlot(0).copy();
                    final ItemStack card = ServerItem.card(pulled, ExpansionCardKind.RAID_CONTROLLER);
                    helper.assertTrue(StorageCards.raidMode(card) == RaidMode.RAID5,
                            "the mode is kept on the card in the server, not in the rack");
                    helper.assertTrue(card.getOrDefault(ComputingComponents.RAID_MEMBERS.get(), 0) == 3,
                            "the card remembers how many drives its array was formed with");
                })
                .thenSucceed();
    }

    /** A player seats a storage card through the server's own slots, as its assembly screen does. */
    @GameTest(template = ARENA)
    public static void storageCard_seatsThroughTheServersOwnSlots(final GameTestHelper helper) {
        final Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, ServerStacks.defaultServer());
        final ServerHardwareHandler slots = new ServerHardwareHandler(player, InteractionHand.MAIN_HAND);
        final ItemStack isa = new ItemStack(ComputingModule.VAULTIS_ARRAY_ISA.get());
        helper.assertFalse(slots.isItemValid(ServerHardwareHandler.GPU_START, isa),
                "an ISA card does not fit a Standard board's slots");
        helper.assertTrue(slots.refusal(ServerHardwareHandler.GPU_START, isa) == PartRefusals.CARD_BUS,
                "and the server says it is the bus");
        helper.assertTrue(slots.insertItem(ServerHardwareHandler.GPU_START,
                        new ItemStack(ComputingModule.VAULTIS_ARRAY_PCIE3.get()), false).isEmpty(),
                "the Standard Array goes in an expansion slot");
        helper.assertTrue(slots.insertItem(ServerHardwareHandler.GPU_START + 1,
                        new ItemStack(ComputingModule.VAULTIS_CACHE_PCIE3.get()), false).isEmpty(),
                "and the Standard Cache in the next");
        helper.assertTrue(StorageCards.kindOf(ServerItem.card(player.getItemInHand(InteractionHand.MAIN_HAND),
                        ExpansionCardKind.RAID_CONTROLLER)) == ExpansionCardKind.RAID_CONTROLLER,
                "the server carries the Array it was given");
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void readCache_cutsItsOwnServersReadsByItsEra(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = placeRack(helper, new BlockPos(2, 2, 2));
        rack.getServers().setStackInSlot(0, ServerStacks.defaultServer());
        rack.getServers().setStackInSlot(1, ServerStacks.withCard(ComputingModule.SERVER.get(),
                ComputingModule.VAULTIS_CACHE_PCIE3.get()));
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(rack.cacheCutPercent(0) == 0,
                            "a server without a cache reads at its drives' own speed");
                    helper.assertTrue(rack.cacheCutPercent(1) == 25,
                            "the Standard cache takes a quarter off its server's reads; got "
                                    + rack.cacheCutPercent(1));
                    final List<ItemStack> caches = List.of(
                            new ItemStack(ComputingModule.VAULTIS_CACHE_ISA.get()),
                            new ItemStack(ComputingModule.VAULTIS_CACHE_PCI.get()),
                            new ItemStack(ComputingModule.VAULTIS_CACHE_PCIE2.get()),
                            new ItemStack(ComputingModule.VAULTIS_CACHE_PCIE3.get()),
                            new ItemStack(ComputingModule.VAULTIS_CACHE_PCIE4.get()));
                    for (int era = 0; era < caches.size(); era++) {
                        final int expected = 10 + 5 * era;
                        helper.assertTrue(StorageCards.readCutPercent(caches.get(era)) == expected,
                                caches.get(era).getHoverName().getString() + " cuts " + expected + "%");
                    }
                    helper.assertTrue(StorageCards.readCutPercent(
                                    new ItemStack(ComputingModule.VAULTIS_ARRAY_PCIE3.get())) == 0,
                            "an array card caches nothing");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void raid_mirrorSurvivesAPulledMemberWithoutDuplicatingItems(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = storageArray(helper, new BlockPos(2, 2, 2), 3);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    TestWorldBuilder.giveSystemOnLastDrive(rack, 0);
                    helper.assertTrue(rack.setRaidMode(0, RaidMode.RAID1), "the mirror forms");
                    final long stored = rack.getServerStorage(0).insert(StorageKey.of(Items.COBBLESTONE), 900L);
                    helper.assertTrue(stored == 900L, "the mirror must accept 900 items; got " + stored);

                    /*
                     * Pull a member: the volume survives and the drive comes out blank, so nothing
                     * is duplicated into the player's hands.
                     */
                    final ItemStack pulled = rack.getFrontSlots().extractItem(0, 1, false);
                    helper.assertTrue(DriveVolumes.contents(pulled).items().isEmpty(),
                            "a pulled array member must come out blank - never a second copy");
                    helper.assertTrue(rack.getServerStorage(0).count(Items.COBBLESTONE) == 900L,
                            "the degraded mirror still serves every item; got "
                                    + rack.getServerStorage(0).count(Items.COBBLESTONE));
                    helper.assertTrue(rack.raidDegraded(0), "the array reads as degraded");
                    helper.assertTrue(!rack.raidFailed(0), "a mirror down one member has not failed");
                    helper.assertTrue(rack.getServerStorage(0).capacity()
                                    == PartSheets.disk(nvmeDrive().getItem()).capacityItems(),
                            "a degraded array keeps the volume size it promised");
                })
                .thenSucceed();
    }

    /* A drive shelf's bays are its server's: a mirror member pulled from the shelf leaves as one from its own bays. */
    @GameTest(template = ARENA)
    public static void raid_mirrorSurvivesAMemberPulledFromItsDriveShelf(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = placeRack(helper, new BlockPos(2, 2, 2));
        rack.getServers().setStackInSlot(0, ServerStacks.raidStorageServer());
        helper.assertTrue(rack.getServers().insertItem(2, new ItemStack(ComputingModule.DRIVE_SHELF.get()), false)
                .isEmpty(), "the shelf mounts under the 2U server");
        int inserted = 0;
        while (inserted < SHELVED_MIRROR && rack.insertDrive(0, nvmeDrive())) {
            inserted++;
        }
        final int shelfBay = 2 * RackLayout.SLOTS_PER_U;
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(DriveVolumes.isDisk(rack.getFrontSlots().getStackInSlot(shelfBay)),
                            "a member stands in the shelf's first bay");
                    TestWorldBuilder.giveSystem(rack, 0);
                    helper.assertTrue(rack.setRaidMode(0, RaidMode.RAID1), "the mirror forms");
                    rack.getServerStorage(0).insert(StorageKey.of(Items.COBBLESTONE), 900L);
                    final ItemStack pulled = rack.getFrontSlots().extractItem(shelfBay, 1, false);
                    helper.assertTrue(DriveVolumes.contents(pulled).items().isEmpty(),
                            "the member pulled from the shelf comes out blank, never a second copy");
                    helper.assertTrue(rack.getServerStorage(0).count(Items.COBBLESTONE) == 900L,
                            "the mirror still serves every item; got "
                                    + rack.getServerStorage(0).count(Items.COBBLESTONE));
                    helper.assertTrue(rack.raidDegraded(0), "and reads as degraded");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void raid_stripeLosesEverythingWhenAMemberIsPulled(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = storageArray(helper, new BlockPos(2, 2, 2), 3);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    TestWorldBuilder.giveSystemOnLastDrive(rack, 0);
                    helper.assertTrue(rack.setRaidMode(0, RaidMode.RAID0), "the stripe forms");
                    helper.assertTrue(rack.getServerStorage(0).insert(StorageKey.of(Items.COBBLESTONE), 900L) == 900L,
                            "and holds 900 items");

                    final ItemStack pulled = rack.getFrontSlots().extractItem(0, 1, false);
                    helper.assertTrue(DriveVolumes.contents(pulled).items().isEmpty(),
                            "the pulled member carries nothing out of a dead stripe");
                    helper.assertTrue(rack.getServerStorage(0).count(Items.COBBLESTONE) == 0L,
                            "a broken stripe loses the whole array - that is the honest risk");
                    helper.assertTrue(rack.raidFailed(0), "the stripe reads as failed");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void raid_replacementDriveTriggersAMultiTickRebuild(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = storageArray(helper, new BlockPos(2, 2, 2), 3);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    TestWorldBuilder.giveSystemOnLastDrive(rack, 0);
                    helper.assertTrue(rack.setRaidMode(0, RaidMode.RAID5), "the parity array forms");
                    rack.getServerStorage(0).insert(StorageKey.of(Items.COBBLESTONE), 500L);
                    rack.getFrontSlots().extractItem(0, 1, false);
                    helper.assertTrue(rack.raidDegraded(0), "the array is degraded after the pull");
                    helper.assertTrue(!rack.raidRebuilding(0), "nothing rebuilds without a replacement");
                    // Slot the replacement drive back in: the rebuild job starts.
                    rack.getFrontSlots().setStackInSlot(0, nvmeDrive());
                    helper.assertTrue(rack.raidRebuilding(0), "a replacement member starts the rebuild");
                    helper.assertTrue(rack.raidRebuildPermille(0) < 1000, "the rebuild starts unfinished");
                })
                .thenExecuteAfter(60, () -> {
                    helper.assertTrue(rack.raidRebuildPermille(0) > 0 || !rack.raidRebuilding(0),
                            "the rebuild advances tick by tick");
                })
                .thenExecuteAfter(120, () -> {
                    helper.assertTrue(!rack.raidRebuilding(0), "the rebuild finishes on its own");
                    helper.assertTrue(!rack.raidDegraded(0), "the rebuilt array is whole again");
                    helper.assertTrue(rack.getServerStorage(0).count(Items.COBBLESTONE) == 500L,
                            "the volume kept its contents through the rebuild");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void hotPull_flagsTheIndexAndAReindexClearsIt(final GameTestHelper helper) {
        final RackOnNetwork fixture = rackOnNetwork(helper);
        final MainframeBlockEntity mainframe = fixture.mainframe();
        final ServerRackBlockEntity rack = fixture.rack();
        helper.startSequence()
                .thenExecuteAfter(SETTLE + 2, () -> {
                    rack.getServerStorage(0).insert(StorageKey.of(Items.COBBLESTONE), 64L);
                })
                .thenExecuteAfter(SETTLE + 2, () -> {
                    final var index = mainframe.networkIndex();
                    helper.assertTrue(index.health().isClean(), "a settled index starts clean");
                    // Pulling a drive out from under a running machine leaves rows unconfirmed.
                    rack.getFrontSlots().extractItem(0, 1, false);
                    helper.assertTrue(index.health().state()
                                    == dev.jstech.computers.operation.index.IndexHealth.State.STALE,
                            "a hot pull marks the index stale");
                    helper.assertTrue(index.health().recommendedAction().equals("REINDEX"),
                            "the strip asks for a reindex");
                    helper.assertTrue(!index.health().affectedTypes().isEmpty(),
                            "the strip names the affected item types");
                    index.rebuild(helper.getLevel(), mainframe.networkUuid());
                    helper.assertTrue(index.health().isClean(), "a reindex settles the doubt");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void ssh_opensARemoteShellOnARackServer(final GameTestHelper helper) {
        final RackOnNetwork fixture = rackOnNetwork(helper);
        final MainframeBlockEntity mainframe = fixture.mainframe();
        final ServerRackBlockEntity rack = fixture.rack();
        helper.startSequence()
                .thenExecuteAfter(SETTLE + 2, () -> {
                    // Give the server a hostname worth typing: its own, set in its system, not its description.
                    rack.console().setChosenHostname("vault");
                })
                .thenExecuteAfter(SETTLE + 2, () -> {
                    final var cli = new dev.jstech.computers.program.ServerCliComputer(
                            mainframe, helper.getLevel());
                    helper.assertTrue(cli.reachableHosts().stream()
                                    .anyMatch(h -> h.hostname().equals("vault")),
                            "the rack server shows up as a reachable host");

                    helper.assertTrue(cli.sshSession().isEmpty(),
                            "with no session open the shell names no machine");

                    helper.assertTrue(cli.sshConnect("vault").ok(), "ssh connects to the server");
                    helper.assertTrue(mainframe.console().sshTarget() != null,
                            "the session records the machine it is connected to");
                    /*
                     * The session has to name the machine at the OTHER end. It used to answer with the local
                     * machine's name, which nothing read, so a DOS prompt looked the same connected or not.
                     */
                    helper.assertTrue(cli.sshSession().equals("vault"),
                            "the session names the machine it is connected to; got '" + cli.sshSession() + "'");

                    /*
                     * Every line typed while the session is open goes to the far machine, and both terminals a
                     * player can type at ask this one rule. The shell window on a desktop used to ask nobody and
                     * ran everything on the machine standing in front of the player.
                     */
                    final var routed = dev.jstech.computers.program.cli.SshTerminal.targetOf(
                            mainframe, helper.getLevel(), "help");
                    helper.assertTrue(routed != null, "an open session sends the line to the far machine");
                    helper.assertTrue("vault".equals(routed.hostname()),
                            "to the machine it is connected to; got " + routed.hostname());
                    helper.assertTrue(dev.jstech.computers.program.cli.SshTerminal.targetOf(
                                    mainframe, helper.getLevel(), "exit") == null,
                            "while exit stays at home, or there would be no way back out of the session");
                    final String shown = dev.jstech.computers.program.cli.SshTerminal.prompt(cli, cli);
                    helper.assertTrue(shown.startsWith("[vault] "),
                            "and the prompt says where the lines are going; got '" + shown + "'");

                    helper.assertTrue(cli.sshConnect("nowhere").message().english().contains("host not found"),
                            "an unknown host is reported, not silently ignored");

                    helper.assertTrue(cli.sshDisconnect().ok(), "exit closes the session");
                    helper.assertTrue(mainframe.console().sshTarget() == null,
                            "the session is gone after exit");
                    helper.assertTrue(cli.sshSession().isEmpty(),
                            "the shell names no machine once the session is closed");
                    helper.assertTrue(!cli.sshDisconnect().ok(),
                            "exit with no session says so instead of pretending");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void pckmgr_installsAndTracksThePackageVersion(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final var mainframe = world.placeRunningMainframe(new BlockPos(1, 2, 2));
        helper.startSequence()
                .thenExecuteAfter(SETTLE + 2, () -> {
                    final var console = mainframe.console();
                    final String build = dev.jstech.computers.program
                            .ServerCliComputer.modVersion();
                    /*
                     * A package is held to its own version and not to the mod's build, which is what an
                     * update reconciles: the machine already carries the interface its system shipped with,
                     * at that interface's own version, and holding it to a build number would call it
                     * outdated for ever.
                     */
                    final String own = dev.jstech.computers.os.ProgramVersions.of("jsc:test_package");

                    console.install("jsc:test_package");
                    helper.assertTrue(console.installedVersion("jsc:test_package").isEmpty(),
                            "a package installed outside the manager carries no version yet");
                    helper.assertTrue(console.outdatedPackages().contains("jsc:test_package"),
                            "an unversioned package reads as outdated");

                    console.setInstalledVersion("jsc:test_package", own);
                    helper.assertTrue(console.outdatedPackages().isEmpty(),
                            "every package at its own version is up to date; got " + console.outdatedPackages());
                    helper.assertTrue(!build.isEmpty(), "the current build has a version string");
                })
                .thenSucceed();
    }

    /**
     * The era of the machine on the active channel, asked of a cabinet in every state a player can put
     * it in. A server's hardware is a data component, so a machine that was never assembled carries a
     * container with no slots at all, where reading the board out of it must answer "no era", not throw.
     */
    @GameTest(template = ARENA)
    public static void displayEra_followsTheActiveChannelAndSurvivesBareHardware(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = placeRack(helper, new BlockPos(2, 2, 2));
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(rack.installedEra() == null,
                            "an empty cabinet reports no era");

                    // A server straight from the creative tab: no hardware component was ever written.
                    rack.getServers().setStackInSlot(0, new ItemStack(ComputingModule.SERVER.get()));
                    helper.assertTrue(rack.installedEra() == null,
                            "an unassembled machine reports no era instead of throwing");

                    rack.getServers().setStackInSlot(0, ServerStacks.defaultServer());
                    helper.assertTrue(rack.installedEra() != null,
                            "an assembled machine reports the era of its board");

                    /*
                     * Two machines and no KVM: the monitor cannot say which one it means, so there is
                     * no channel to read an era from.
                     */
                    rack.getServers().setStackInSlot(1, ServerStacks.defaultServer());
                    helper.assertTrue(rack.installedEra() == null,
                            "two machines without a KVM switch address none");

                    rack.getServers().setStackInSlot(2, new ItemStack(ComputingModule.KVM_SWITCH.get()));
                    rack.setActiveChannel(1);
                    helper.assertTrue(rack.installedEra() != null,
                            "with a KVM switch the active channel answers");

                    // The era has to reach the client: screens that dress by era render there.
                    final var tag = rack.getUpdateTag(helper.getLevel().registryAccess());
                    helper.assertTrue(tag.getInt("DisplayEra") >= 0,
                            "the update tag carries the active channel's era to the client");
                })
                .thenSucceed();
    }

    /**
     * The server assembly's expansion slot seats the crafting co-processor only in a Supercomputer
     * Node, and seats a GPU in any server. This goes through the same handler the assembly GUI uses,
     * so it fails the way the player would see it: a slot that will not take the part.
     */
    @GameTest(template = ARENA)
    public static void serverAssembly_seatsThePhiOnlyInANode(final GameTestHelper helper) {
        final net.minecraft.world.entity.player.Player player =
                helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        final net.minecraft.world.InteractionHand hand = net.minecraft.world.InteractionHand.MAIN_HAND;
        final int slot = dev.jstech.computers.item.ServerHardwareHandler.GPU_START;
        final ItemStack phi = new ItemStack(ComputingModule.PHI_5100.get());
        final ItemStack gpu = new ItemStack(ComputingModule.GPU_HD_7970.get());
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    player.setItemInHand(hand, new ItemStack(ComputingModule.SUPERCOMPUTER_NODE.get()));
                    final var node = new dev.jstech.computers.item.ServerHardwareHandler(player, hand);
                    helper.assertTrue(node.insertItem(slot, phi.copy(), false).isEmpty(),
                            "a node's expansion slot takes the co-processor");
                    /*
                     * The second slot is for the GPU a machine needs to be sat at, not for a second
                     * co-processor, which the cluster would never count.
                     */
                    helper.assertTrue(!node.insertItem(slot + 1, phi.copy(), true).isEmpty(),
                            "a node seats exactly one co-processor");
                    helper.assertTrue(node.insertItem(slot + 1, gpu.copy(), true).isEmpty(),
                            "the node's second expansion slot takes a GPU");

                    player.setItemInHand(hand, new ItemStack(ComputingModule.SERVER.get()));
                    final var server = new dev.jstech.computers.item.ServerHardwareHandler(player, hand);
                    helper.assertTrue(!server.insertItem(slot, phi.copy(), true).isEmpty(),
                            "a plain server refuses the co-processor");
                    helper.assertTrue(server.insertItem(slot, gpu.copy(), true).isEmpty(),
                            "a plain server still takes a GPU");
                })
                .thenSucceed();
    }

    /** A server carrying accelerators: the hot machine a dense rack is actually built out of. */
    private static ItemStack hotServer() {
        final ItemStack server = ServerStacks.defaultServer();
        final net.minecraft.core.NonNullList<ItemStack> hw = net.minecraft.core.NonNullList.withSize(
                dev.jstech.computers.item.ServerHardwareHandler.SLOTS, ItemStack.EMPTY);
        final var existing = dev.jstech.computers.item.ServerItem.hardware(server);
        for (int i = 0; i < hw.size() && i < existing.getSlots(); i++) {
            hw.set(i, existing.getStackInSlot(i).copy());
        }
        // One accelerator: enough to make the machine hot, still inside the 650W supply.
        hw.set(dev.jstech.computers.item.ServerHardwareHandler.GPU_START,
                new ItemStack(ComputingModule.GPU_HD_7970.get()));
        server.set(ComputingComponents.SERVER_HARDWARE.get(),
                net.minecraft.world.item.component.ItemContainerContents.fromItems(hw));
        return server;
    }

    @GameTest(template = ARENA)
    public static void coolingUnit_buysBackTheThrottleOfADenseRack(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = placeRack(helper, new BlockPos(2, 2, 2));
        // Its machines at work, drawing all their parts' watts.
        TestComputerLoad.full(helper, rack);
        final AtomicInteger throttled = new AtomicInteger();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(rack.thermalThrottlePercent() == 100,
                            "an empty cabinet runs free");
                    /*
                     * Fill the cabinet with accelerator-laden machines: this is the dense rack the
                     * thermal budget exists for (plain servers stay comfortably inside it).
                     */
                    for (int row = 0; row < 4; row++) {
                        rack.getServers().setStackInSlot(row, hotServer());
                    }
                    helper.assertTrue(rack.thermalLoadWatts() > 0, "mounted machines make heat");
                })
                // Once its machines are at work, the cabinet heats up over half a minute: settled, as time would.
                .thenExecuteAfter(LOAD_TICKS, rack::settleHeat)
                .thenExecuteAfter(1, () -> {
                    helper.assertTrue(rack.thermalThrottled(),
                            "a dense cabinet with no cooling throttles; load " + rack.thermalLoadWatts()
                                    + "W over budget " + rack.thermalBudgetWatts() + "W");
                    throttled.set(rack.thermalThrottlePercent());
                    // A Cooling Unit costs a rack unit and buys the headroom back.
                    rack.getServers().setStackInSlot(5, new ItemStack(ComputingModule.COOLING_UNIT.get()));
                })
                .thenExecuteAfter(1, rack::settleHeat)
                .thenExecuteAfter(1, () -> {
                    helper.assertTrue(rack.thermalThrottlePercent() > throttled.get(),
                            "cooling raises the budget and eases the throttle");
                    helper.assertTrue(!rack.thermalThrottled(),
                            "one Cooling Unit clears this cabinet; now "
                                    + rack.thermalLoadWatts() + "W of " + rack.thermalBudgetWatts() + "W");

                    // Switching a bay off takes its heat with it.
                    rack.getServers().setStackInSlot(5, ItemStack.EMPTY);
                    final int hot = rack.thermalLoadWatts();
                    rack.toggleBayPower(0);
                    helper.assertTrue(rack.thermalLoadWatts() < hot,
                            "a powered-off machine stops heating the cabinet");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void serverServices_giveTheMachineItsRole(final GameTestHelper helper) {
        final RackOnNetwork fixture = rackOnNetwork(helper);
        final MainframeBlockEntity mainframe = fixture.mainframe();
        final ServerRackBlockEntity rack = fixture.rack();
        helper.startSequence()
                .thenExecuteAfter(SETTLE + 2, () -> {
                    helper.assertTrue(!rack.hasService(0, Programs.LOAD_BALANCER),
                            "a fresh server runs no services");

                    /*
                     * Load Balancer: each write goes to the emptiest drive, so the bay evens out
                     * instead of filling drive after drive. The first write lands anywhere; what the
                     * service changes is where the SECOND one goes.
                     */
                    final long perDrive = PartSheets.disk(nvmeDrive().getItem()).capacityItems();
                    rack.getServerStorage(0).insert(StorageKey.of(Items.COBBLESTONE), perDrive / 4);
                    rack.consoleOf(0).install("jsc:load_balancer");
                    rack.getServerStorage(0).insert(StorageKey.of(Items.DIRT), perDrive / 4);
                    long fullest = 0L;
                    long emptiest = Long.MAX_VALUE;
                    for (final ItemStack drive : rack.claimedDriveStacks(0)) {
                        final long used = DriveVolumes.usedWeight(drive);
                        fullest = Math.max(fullest, used);
                        emptiest = Math.min(emptiest, used);
                    }
                    helper.assertTrue(emptiest > 0L,
                            "the balanced write went to the drive the first one skipped");
                    helper.assertTrue(fullest == emptiest,
                            "two equal writes leave the bay even; " + fullest + " vs " + emptiest);

                    /*
                     * Integrity Monitor: the machine re-reads its own bay, so a hot pull leaves the
                     * index clean instead of stale.
                     */
                    rack.consoleOf(0).install("jsc:integrity_monitor");
                    mainframe.networkIndex().health().onFullRebuild();
                    rack.getFrontSlots().extractItem(0, 1, false);
                    helper.assertTrue(mainframe.networkIndex().health().isClean(),
                            "a monitored bay does not leave the index in doubt");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void rackType_takesOnlyItsOwnChassis(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = placeRack(helper, new BlockPos(2, 2, 2));
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(rack.rackType() == RackChassis.RackType.SERVER,
                            "the Server Rack is the general cabinet");
                    /*
                     * The server chassis belong to this cabinet; the supercomputer nodes and the AI Servers, of every
                     * era, do not, and a Floor Server's own chassis belongs to no rack at all.
                     */
                    for (final RackChassis chassis : ComputerRegistry.servers().stream().map(ComputerRegistry::chassis)
                            .toList()) {
                        if (chassis.rackType() == RackChassis.RackType.FLOOR) {
                            continue;
                        }
                        final boolean server = !chassis.isSupercomputerNode() && !chassis.isAiServer();
                        helper.assertTrue((chassis.rackType() == RackChassis.RackType.SERVER) == server,
                                chassis + (server ? " belongs in the Server Rack"
                                        : " belongs in the Supercomputer Rack or the AI Rack"));
                    }
                    helper.assertTrue(!rack.acceptsChassis(new ItemStack(ComputingModule.AI_SERVER.get())),
                            "an AI Server is refused by the general cabinet");
                    final ItemStack aiUnit = new ItemStack(ComputingModule.GPU_INTERCONNECT_SWITCH.get());
                    helper.assertTrue(!rack.acceptsChassis(aiUnit),
                            "an AI Rack's own unit is refused by the general cabinet");
                    helper.assertTrue(!rack.acceptsChassis(ServerStacks.defaultSupercomputerNode()),
                            "a node is refused by the general cabinet");
                    helper.assertTrue(!rack.acceptsChassis(new ItemStack(ComputingModule.FLOOR_SERVER_MACHINE.get())),
                            "a Floor Server's own server is refused by every rack");
                    helper.assertTrue(rack.acceptsChassis(ServerStacks.defaultServer()),
                            "a server chassis fits its own cabinet");
                    // Rack equipment fits every cabinet, whatever its type.
                    helper.assertTrue(rack.acceptsChassis(new ItemStack(ComputingModule.KVM_SWITCH.get())),
                            "rack equipment is not chassis-typed");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void storageCards_seatInTheServerNeverInItsBays(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = placeRack(helper, new BlockPos(2, 2, 2));
        rack.getServers().setStackInSlot(0, ServerStacks.defaultServer());
        rack.getServers().setStackInSlot(1, ServerStacks.withCard(ComputingModule.SERVER.get(),
                ComputingModule.VAULTIS_ARRAY_PCIE3.get()));
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(!rack.getFrontSlots()
                                    .insertItem(0, new ItemStack(ComputingModule.VAULTIS_ARRAY_PCIE3.get()), false)
                                    .isEmpty(),
                            "a drive bay must reject a storage card");
                    helper.assertTrue(rack.roleOfFrontSlot(3) == RackLayout.SlotRole.DRIVE,
                            "the server's fourth bay takes a drive");
                    helper.assertTrue(!rack.getFrontSlots()
                                    .insertItem(4, new ItemStack(ComputingModule.VAULTIS_CACHE_PCIE3.get()), false)
                                    .isEmpty(),
                            "a blocked slot takes nothing");
                    helper.assertTrue(!rack.hasRaidController(0), "a server without the card has no array");
                    helper.assertTrue(rack.hasRaidController(1), "the card seated in the server is its controller");
                    helper.assertTrue(rack.raidModeOf(1) == RaidMode.NONE,
                            "a fresh controller leaves the drives independent");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void bayStorage_capacityComesFromClaimedDrives(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = placeRack(helper, new BlockPos(2, 2, 2));
        rack.getServers().setStackInSlot(0, ServerStacks.defaultServer());
        final ItemStack drive = nvmeDrive();
        final long perDrive = PartSheets.disk(drive.getItem()).capacityItems();
        rack.insertDrive(0, drive.copy());
        rack.insertDrive(0, drive.copy());
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final ServerStore store = rack.getServerStorage(0);
                    helper.assertTrue(store.capacity() == perDrive * 2,
                            "capacity must be the sum of the claimed drives; got " + store.capacity());
                    helper.assertTrue(rack.bayStorageMb(0)
                                    == PartSheets.disk(drive.getItem()).capacityMb() * 2,
                            "the registered node capacity must come from the bay drives");
                    // A drive parked in an unclaimed row counts for nothing.
                    rack.getFrontSlots().setStackInSlot(RackLayout.SLOTS_PER_U * 2, nvmeDrive());
                    helper.assertTrue(rack.getServerStorage(0).capacity() == perDrive * 2,
                            "a drive outside the unit's claimed rows must not add capacity");
                })
                .thenSucceed();
    }

    /** A running Mainframe with a seeded rack behind a data cable, the setup most rack tests start from. */
    private static RackOnNetwork rackOnNetwork(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final MainframeBlockEntity mainframe = world.placeRunningMainframe(new BlockPos(1, 2, 2));
        TestCables.lay(helper, new BlockPos(2, 2, 2), ComputingModule.HBW_CABLE);
        // Cables attach through the rack's rear, which faces west here.
        final ServerRackBlockEntity rack = world.placeSeededRack(new BlockPos(3, 2, 2), Direction.EAST);
        return new RackOnNetwork(mainframe, rack);
    }

    private record RackOnNetwork(MainframeBlockEntity mainframe, ServerRackBlockEntity rack) {
    }
}
