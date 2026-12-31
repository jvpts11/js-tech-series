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
import dev.jstech.computers.SeismicDevices;
import dev.jstech.computers.block.SeismicStationBlock;
import dev.jstech.computers.blockentity.HbwInterfaceBlockEntity;
import dev.jstech.computers.blockentity.SeismicStationBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.seismic.SeismicReach;
import dev.jstech.computers.seismic.SeismicSurvey;
import dev.jstech.computers.seismic.SeismicSurveys;
import dev.jstech.computers.supercomputer.Supercomputers;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.ServerStacks;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Which supercomputer a Seismic Survey Station sends a survey to: the one chosen in its window and, with that one gone
 * from the network, the first that is enough, so a survey recorded never waits for a machine nobody has.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class SeismicStationGameTests {

    private static final String ARENA = "empty";
    private static final int TIMEOUT = 600;
    private static final int SIDE = SeismicReach.SIDES.getFirst();
    private static final BlockPos MAINFRAME = new BlockPos(1, 2, 3);
    private static final BlockPos CABLE_A = new BlockPos(2, 2, 3);
    private static final BlockPos CABLE_B = new BlockPos(3, 2, 3);
    private static final BlockPos HUB = new BlockPos(3, 2, 4);
    private static final BlockPos FABRIC = new BlockPos(4, 2, 4);
    private static final BlockPos NODE_RACK = new BlockPos(4, 3, 4);
    private static final BlockPos STATION_REAR = new BlockPos(3, 2, 2);
    private static final BlockPos STATION_FRONT = new BlockPos(3, 2, 1);
    /* The rows of the nodes that fill a rack, two units each: as many as the smallest square needs. */
    private static final List<Integer> NODE_ROWS = List.of(0, 2, 4, 6);
    private static final ResourceLocation DEBIAN = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "debian");

    private SeismicStationGameTests() {
    }

    /** A survey waiting for a chosen supercomputer that is no longer there goes to one that is, once it is enough. */
    @GameTest(template = ARENA, timeoutTicks = TIMEOUT)
    public static void station_withItsChosenMachineGoneSendsToOneThatIsEnough(final GameTestHelper helper) {
        placeSupercomputer(helper);
        placeStation(helper);
        final int[] survey = {0};
        helper.startSequence()
                .thenWaitUntil(() -> {
                    helper.assertTrue(network(helper) != null && network(helper).equals(station(helper).network()),
                            "the station and the supercomputer are on one network");
                    final int ready = Supercomputers.figures(helper.getLevel(), hub(helper)).readyNodes();
                    helper.assertTrue(ready >= SeismicReach.nodesFor(SIDE), "its nodes are ready; " + ready + " are");
                })
                .thenExecute(() -> {
                    survey[0] = SeismicSurveys.write(helper.getLevel(), network(helper), new SeismicSurvey(0, "rig-1",
                            0, 0, SIDE, 64, helper.getLevel().getDayTime(), List.of("minecraft:iron_ore"), List.of(),
                            0.0, 0, "", 0)).id();
                    station(helper).chooseMachine("one-that-left");
                    waitingWith(helper, survey[0]);
                })
                .thenWaitUntil(() -> helper.assertTrue(
                        station(helper).stage() == SeismicStationBlockEntity.IMAGING, "the survey is sent; the"
                                + " station is at stage " + station(helper).stage()))
                .thenExecute(() -> {
                    final SeismicSurvey sent = SeismicSurveys.get(helper.getLevel(), network(helper), survey[0])
                            .orElseThrow();
                    helper.assertTrue(sent.job() > 0, "it has a job in the supercomputer's queue");
                    helper.assertTrue(station(helper).machine().equals("one-that-left"),
                            "and the station still remembers the one its player chose");
                })
                .thenSucceed();
    }

    /** Until its player picks a square, the station is on the largest its network's supercomputer can image. */
    @GameTest(template = ARENA, timeoutTicks = TIMEOUT)
    public static void station_isOnTheLargestSquareTheNetworkCanImageUntilOneIsPicked(final GameTestHelper helper) {
        placeSupercomputer(helper);
        placeStation(helper);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(station(helper).side() == SIDE, "four nodes image the smallest"
                        + " square and no larger; the station is on " + station(helper).side()))
                .thenExecute(() -> station(helper).chooseSide(2))
                .thenExecuteAfter(60, () -> helper.assertTrue(station(helper).sideIndex() == 2,
                        "a square its player picked stays"))
                .thenSucceed();
    }

    /* Puts the station where a recording leaves it with no supercomputer to image it: that survey in hand, waiting. */
    private static void waitingWith(final GameTestHelper helper, final int survey) {
        final HolderLookup.Provider registries = helper.getLevel().registryAccess();
        final SeismicStationBlockEntity station = station(helper);
        final CompoundTag saved = station.saveWithoutMetadata(registries);
        saved.putInt("Stage", SeismicStationBlockEntity.WAITING);
        saved.putInt("Survey", survey);
        station.loadWithComponents(saved, registries);
    }

    /* A running Mainframe, and on its cables a supercomputer of a full rack of nodes, each with a system. */
    private static void placeSupercomputer(final GameTestHelper helper) {
        TestWorldBuilder.forGameTest(helper).placeRunningMainframe(MAINFRAME);
        TestCables.lay(helper, CABLE_A, ComputingModule.HBW_CABLE);
        TestCables.lay(helper, CABLE_B, ComputingModule.HBW_CABLE);
        helper.setBlock(HUB, ComputingModule.HBW_INTERFACE.get());
        TestCables.lay(helper, FABRIC, ComputingModule.HPC_CABLE);
        helper.setBlock(NODE_RACK, ComputingModule.SUPERCOMPUTER_RACK.get());
        if (!(helper.getBlockEntity(NODE_RACK) instanceof ServerRackBlockEntity rack)) {
            throw new IllegalStateException("no rack at " + NODE_RACK);
        }
        for (final int row : NODE_ROWS) {
            rack.getServers().setStackInSlot(row, ServerStacks.defaultSupercomputerNode());
            if (!rack.insertDrive(row, new ItemStack(ComputingModule.disk(StorageTier.NVME, DiskSize.TB_1)))) {
                throw new IllegalStateException("the node in row " + row + " took no drive");
            }
            if (!rack.unitHost(row).installOs(DEBIAN)) {
                throw new IllegalStateException("could not install Debian on the node in row " + row);
            }
        }
    }

    /* The station's two blocks, facing north, the port on its rear's back meeting the second cable. */
    private static void placeStation(final GameTestHelper helper) {
        final BlockState rear = SeismicDevices.SEISMIC_STATION.get().defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH)
                .setValue(SeismicStationBlock.PART, SeismicStationBlock.REAR);
        helper.setBlock(STATION_REAR, rear);
        helper.setBlock(STATION_FRONT, rear.setValue(SeismicStationBlock.PART, SeismicStationBlock.FRONT));
    }

    private static HbwInterfaceBlockEntity hub(final GameTestHelper helper) {
        if (!(helper.getBlockEntity(HUB) instanceof HbwInterfaceBlockEntity hub)) {
            throw new IllegalStateException("no HBW Interface at " + HUB);
        }
        return hub;
    }

    private static SeismicStationBlockEntity station(final GameTestHelper helper) {
        if (!(helper.getBlockEntity(STATION_REAR) instanceof SeismicStationBlockEntity station)) {
            throw new IllegalStateException("no seismic station at " + STATION_REAR);
        }
        return station;
    }

    private static NetworkUuid network(final GameTestHelper helper) {
        return hub(helper).networkUuid();
    }
}
