/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.SeismicDevices;
import dev.jstech.computers.backup.BackupArchive;
import dev.jstech.computers.backup.BackupJob;
import dev.jstech.computers.backup.BackupPart;
import dev.jstech.computers.backup.BackupService;
import dev.jstech.computers.backup.TapeContents;
import dev.jstech.computers.block.SeismicStationBlock;
import dev.jstech.computers.blockentity.FloorServerBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.SeismicStationBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.blockentity.ServerServices;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.item.ServerItem;
import dev.jstech.computers.item.TapeItem;
import dev.jstech.computers.menu.ServerAssemblyMenu;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.rack.RackLayout;
import dev.jstech.computers.rack.RaidMode;
import dev.jstech.computers.rack.ServerConsoles;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.NetworkFixtures;
import dev.jstech.tests.testkit.computers.ServerStacks;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Work under way as its block is saved and loaded again, as when its chunk unloads or the world closes: a backup
 * waiting for its tape is written all the same, a seismic survey keeps the ground it has read, and what a Floor
 * Server's system did since the last save, and what its drives hold, go with it when it is broken or renamed where it
 * stands.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class KeptAcrossReloadsGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 6;
    private static final int LIBRARY_ROW = 4;
    private static final int FIRST_SLOT = LIBRARY_ROW * RackLayout.SLOTS_PER_U;
    private static final String JOB = "Nightly";
    private static final int DIAMONDS = 64;
    private static final int STRIKES = 3;
    private static final String RECORDING = "Recording";
    private static final BlockPos MAINFRAME = new BlockPos(1, 2, 3);
    private static final BlockPos CABLE_A = new BlockPos(2, 2, 3);
    private static final BlockPos CABLE_B = new BlockPos(3, 2, 3);
    private static final BlockPos STATION_REAR = new BlockPos(3, 2, 2);
    private static final BlockPos STATION_FRONT = new BlockPos(3, 2, 1);
    private static final BlockPos FLOOR = new BlockPos(4, 2, 2);
    private static final String SMITHY = "Smithy";
    private static final String COMPRESSOR = Programs.DATA_COMPRESSOR.toString();

    private KeptAcrossReloadsGameTests() {
    }

    /** A backup queued at a library's drive is written after its rack was away, and its job ends as done. */
    @GameTest(template = ARENA, timeoutTicks = 800)
    public static void queuedBackup_isWrittenAfterItsRackWasAway(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = NetworkFixtures.storageNetwork(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> withLibraryAndDiamonds(helper))
                .thenExecuteAfter(2, () -> {
                    final ServerRackBlockEntity rack = NetworkFixtures.seededRack(helper);
                    rack.consoleOf(0).install(Programs.BACKUP_SERVICE.toString());
                    final ServerServices.Host host = BackupService.serviceOf(helper.getLevel(),
                            mainframe.networkUuid());
                    helper.assertTrue(host != null, "the seeded server runs the Backup Service");
                    rack.backupsAt(0).put(new BackupJob(JOB, EnumSet.of(BackupPart.ITEMS), BackupJob.Target.library(
                            rack.getBlockPos().asLong(), LIBRARY_ROW), BackupJob.Schedule.BY_HAND, -1L,
                            BackupJob.RunState.NEVER));
                    helper.assertTrue(BackupService.run(helper.getLevel(), mainframe.networkUuid(), host, JOB)
                            .result() == BackupJob.RunState.RUNNING, "the backup waits for the library's drive");
                    helper.assertTrue(tape(helper).spots().isEmpty(), "and is not on the tape yet");
                    reload(helper, rack);
                })
                .thenWaitUntil(() -> helper.assertTrue(tape(helper).spots().size() == 1,
                        "loaded again, the drive writes the backup onto its tape"))
                .thenExecute(() -> {
                    final TapeContents.Spot spot = tape(helper).spots().getFirst();
                    helper.assertTrue(spot.items() == DIAMONDS
                            && BackupArchive.of(helper.getLevel()).get(spot.backup()) != null,
                            "with the 64 diamonds it was taken with, which the world keeps; got " + spot);
                    final BackupJob job = NetworkFixtures.seededRack(helper).backupsAt(0).named(JOB);
                    helper.assertTrue(job != null && job.result() == BackupJob.RunState.DONE,
                            "and its job is done; got " + job);
                })
                .thenSucceed();
    }

    /** A survey goes on from the strike it was at with what the strikes before it found. */
    @GameTest(template = ARENA, timeoutTicks = 800)
    public static void survey_keepsWhatItsStrikesFound(final GameTestHelper helper) {
        placeStation(helper);
        final int[] before = new int[1];
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(station(helper).network() != null, "it is on the network"))
                .thenExecute(() -> {
                    station(helper).chooseSide(0);
                    station(helper).startOrStop(helper.getLevel());
                })
                .thenWaitUntil(() -> helper.assertTrue(station(helper).strikes() >= STRIKES, "it struck three times"))
                .thenExecute(() -> {
                    before[0] = station(helper).strikes();
                    helper.assertTrue(saved(helper, station(helper)).getCompound(RECORDING).contains("Top"),
                            "what it found is saved with it");
                    reload(helper, station(helper));
                    helper.assertTrue(saved(helper, station(helper)).getCompound(RECORDING).contains("Top"),
                            "and is there again once loaded");
                })
                .thenWaitUntil(() -> helper.assertTrue(station(helper).strikes() > before[0],
                        "it strikes on from there; at " + station(helper).strikes()))
                .thenSucceed();
    }

    /** A survey saved before what it found was kept with it strikes from the start, its first ground not left bare. */
    @GameTest(template = ARENA, timeoutTicks = 800)
    public static void survey_ofAnOldSaveStrikesFromTheStart(final GameTestHelper helper) {
        placeStation(helper);
        final int[] before = new int[1];
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(station(helper).network() != null, "it is on the network"))
                .thenExecute(() -> {
                    station(helper).chooseSide(0);
                    station(helper).startOrStop(helper.getLevel());
                })
                .thenWaitUntil(() -> helper.assertTrue(station(helper).strikes() >= STRIKES, "it struck three times"))
                .thenExecute(() -> {
                    before[0] = station(helper).strikes();
                    final CompoundTag old = saved(helper, station(helper));
                    old.remove(RECORDING);
                    load(helper, station(helper).getBlockPos(), old);
                })
                .thenWaitUntil(() -> helper.assertTrue(station(helper).strikes() < before[0],
                        "it began again; at " + station(helper).strikes()))
                .thenExecute(() -> helper.assertTrue(station(helper).surveying(), "and is still surveying"))
                .thenSucceed();
    }

    /** Broken before the world was saved, a Floor Server's item keeps what was put on its system meanwhile. */
    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void floorServer_goesWithWhatItsSystemDidSinceTheLastSave(final GameTestHelper helper) {
        final FloorServerBlockEntity floor = placeFloorServer(helper);
        helper.startSequence()
                .thenExecuteAfter(2, () -> {
                    floor.consoleOf(FloorServerBlockEntity.SERVER_ROW).install(COMPRESSOR);
                    floor.asItem();
                    final CompoundTag session = ServerConsoles.of(floor.getServers().getStackInSlot(
                            FloorServerBlockEntity.SERVER_ROW));
                    helper.assertTrue(session != null && session.toString().contains(COMPRESSOR),
                            "its session has the program installed since; got " + session);
                })
                .thenSucceed();
    }

    /** Broken and set down again, a Floor Server whose drives are a stripe still holds what the stripe held. */
    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void floorServer_placedAgainKeepsWhatItsStripeHolds(final GameTestHelper helper) {
        final FloorServerBlockEntity floor = placeFloorServer(helper);
        final int row = FloorServerBlockEntity.SERVER_ROW;
        floor.getServers().setStackInSlot(row, ServerStacks.withCard(ComputingModule.FLOOR_SERVER_MACHINE.get(),
                ComputingModule.VAULTIS_ARRAY_PCIE3.get()));
        for (int drive = 0; drive < 2; drive++) {
            helper.assertTrue(floor.insertDrive(row, new ItemStack(ComputingModule.disk(StorageTier.NVME,
                    DiskSize.TB_1))), "a bay takes a drive");
        }
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    TestWorldBuilder.giveSystem(floor, row);
                    helper.assertTrue(floor.setRaidMode(row, RaidMode.RAID0), "its two drives form a stripe");
                    floor.getServerStorage(row).insert(Items.DIAMOND, DIAMONDS);
                    final ItemStack whole = floor.asItem();
                    helper.setBlock(FLOOR, Blocks.AIR);
                    final FloorServerBlockEntity again = placeFloorServer(helper, whole);
                    // The game hands a block its item twice as a player places it.
                    again.applyComponentsFromItemStack(whole);
                    final long kept = again.getServerStorage(row).count(Items.DIAMOND);
                    helper.assertTrue(kept == DIAMONDS, "the stripe holds its 64 diamonds; got " + kept);
                })
                .thenSucceed();
    }

    /** The name taken off a Floor Server's server in its assembly stays off: its system kept it and gave it back. */
    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void floorServer_namedAndUnnamedInItsAssemblyKeepsNoName(final GameTestHelper helper) {
        final FloorServerBlockEntity floor = placeFloorServer(helper);
        final Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        helper.startSequence()
                .thenExecuteAfter(2, () -> {
                    final ServerAssemblyMenu menu = new ServerAssemblyMenu(1, player.getInventory(), floor);
                    menu.setServerName(SMITHY);
                    helper.assertTrue(SMITHY.equals(floor.unitName(FloorServerBlockEntity.SERVER_ROW)),
                            "it goes by the name given; got " + floor.unitName(FloorServerBlockEntity.SERVER_ROW));
                    menu.setServerName("");
                    helper.assertTrue(floor.unitName(FloorServerBlockEntity.SERVER_ROW).isEmpty()
                                    && ServerItem.customName(floor.getServers().getStackInSlot(
                                    FloorServerBlockEntity.SERVER_ROW)).isEmpty(),
                            "and by none once it is taken off; got "
                                    + floor.unitName(FloorServerBlockEntity.SERVER_ROW));
                })
                .thenSucceed();
    }

    /* A Tape Library with one blank tape under the seeded server, which runs Debian and holds 64 diamonds. */
    private static void withLibraryAndDiamonds(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = NetworkFixtures.seededRack(helper);
        rack.unitHost(0).installOs(ResourceLocation.fromNamespaceAndPath("jsc", "debian"));
        rack.getServers().insertItem(LIBRARY_ROW, new ItemStack(ComputingModule.TAPE_LIBRARY.get()), false);
        rack.getFrontSlots().insertItem(FIRST_SLOT, new ItemStack(ComputingModule.LTO6_TAPE.get()), false);
        rack.getServerStorage(0).insert(Items.DIAMOND, DIAMONDS);
    }

    private static TapeContents tape(final GameTestHelper helper) {
        return TapeItem.contents(NetworkFixtures.seededRack(helper).getFrontSlots().getStackInSlot(FIRST_SLOT));
    }

    /* A Mainframe's network with a seismic station on it, the port at its rear's back meeting the second cable. */
    private static void placeStation(final GameTestHelper helper) {
        TestWorldBuilder.forGameTest(helper).placeRunningMainframe(MAINFRAME);
        TestCables.lay(helper, CABLE_A, ComputingModule.HBW_CABLE);
        TestCables.lay(helper, CABLE_B, ComputingModule.HBW_CABLE);
        final BlockState rear = SeismicDevices.SEISMIC_STATION.get().defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH)
                .setValue(SeismicStationBlock.PART, SeismicStationBlock.REAR);
        helper.setBlock(STATION_REAR, rear);
        helper.setBlock(STATION_FRONT, rear.setValue(SeismicStationBlock.PART, SeismicStationBlock.FRONT));
    }

    private static SeismicStationBlockEntity station(final GameTestHelper helper) {
        if (!(helper.getBlockEntity(STATION_REAR) instanceof SeismicStationBlockEntity station)) {
            throw new IllegalStateException("no seismic station at " + STATION_REAR);
        }
        return station;
    }

    private static FloorServerBlockEntity placeFloorServer(final GameTestHelper helper) {
        return placeFloorServer(helper, ItemStack.EMPTY);
    }

    private static FloorServerBlockEntity placeFloorServer(final GameTestHelper helper, final ItemStack from) {
        final Block block = ComputingModule.FLOOR_SERVER.get();
        final BlockState state = block.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.EAST);
        helper.setBlock(FLOOR, state);
        block.setPlacedBy(helper.getLevel(), helper.absolutePos(FLOOR), state, null, from);
        if (!(helper.getBlockEntity(FLOOR) instanceof FloorServerBlockEntity floor)) {
            throw new IllegalStateException("no Floor Server at " + FLOOR);
        }
        return floor;
    }

    private static CompoundTag saved(final GameTestHelper helper, final BlockEntity block) {
        return block.saveWithFullMetadata(helper.getLevel().registryAccess());
    }

    /* Saves {@code block} and loads it again in its place, as when its chunk unloads and comes back. */
    private static void reload(final GameTestHelper helper, final BlockEntity block) {
        load(helper, block.getBlockPos(), saved(helper, block));
    }

    private static void load(final GameTestHelper helper, final BlockPos at, final CompoundTag saved) {
        final ServerLevel level = helper.getLevel();
        level.removeBlockEntity(at);
        final BlockEntity loaded = BlockEntity.loadStatic(at, level.getBlockState(at), saved,
                level.registryAccess());
        if (loaded == null) {
            throw new IllegalStateException("nothing loaded at " + at);
        }
        level.setBlockEntity(loaded);
    }
}
