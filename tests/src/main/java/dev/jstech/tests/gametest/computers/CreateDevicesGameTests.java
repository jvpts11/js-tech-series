/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import dev.jstech.computers.integration.IntegrationBlocks;
import dev.jstech.computers.integration.create.CreateComputers;
import dev.jstech.computers.integration.create.LogisticsUplinkBlockEntity;
import dev.jstech.computers.integration.create.RotationalInterface;
import dev.jstech.computers.integration.create.RotationalScanner;
import dev.jstech.computers.integration.create.StationMonitorBlockEntity;
import dev.jstech.computers.integration.create.StationReport;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * J's Computers' blocks for Create (computers/docs/CREATE.md): without Create each is hidden and does nothing; with it
 * a Rotational Interface drives its shaft only while a running computer it is linked to powers it, the shaft beyond it
 * turning at its speed, and a Rotational Scanner in line reads the network; a Logistics Uplink with no Packager is not
 * linked and holds no stock of Create's; a Station Monitor with no station reports none. Run them with
 * {@code -PwithCreate}; Create's classes are reached only from the nested class, which loads only with Create.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class CreateDevicesGameTests {

    private static final String ARENA = "empty";
    /*
     * A running computer, the interface against it with its shaft going east, a shaft, the scanner after it looking
     * back at the shaft, and the scanner's own computer against its port.
     */
    private static final BlockPos PC = new BlockPos(2, 2, 2);
    private static final BlockPos LINKED = PC.east();
    private static final BlockPos SHAFT = LINKED.east();
    private static final BlockPos SCANNER = SHAFT.east();
    private static final BlockPos SCANNER_PC = SCANNER.east();
    /* An interface with no computer, far from the rest. */
    private static final BlockPos ALONE = new BlockPos(2, 2, 7);
    private static final BlockPos UPLINK = new BlockPos(6, 2, 7);
    private static final BlockPos MONITOR = new BlockPos(8, 2, 7);
    private static final int SPEED = 64;
    private static final long CAPACITY = 2048;

    private CreateDevicesGameTests() {
    }

    @GameTest(template = ARENA)
    public static void blocks_areShownExactlyWithCreate(final GameTestHelper helper) {
        helper.assertTrue(IntegrationBlocks.shown(IntegrationBlocks.ROTATIONAL_INTERFACE.get().asItem())
                == CreateComputers.on(), "the Rotational Interface is shown exactly with Create");
        helper.assertTrue(IntegrationBlocks.shown(IntegrationBlocks.LOGISTICS_UPLINK.get().asItem())
                == CreateComputers.on(), "and the Logistics Uplink");
        helper.succeed();
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void rotationalInterface_drivesItsShaftOnlyWhileARunningComputerPowersIt(
            final GameTestHelper helper) {
        if (!CreateComputers.on()) {
            helper.succeed();
            return;
        }
        TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(PC);
        helper.setBlock(LINKED, facing(IntegrationBlocks.ROTATIONAL_INTERFACE.get().defaultBlockState(),
                Direction.EAST));
        helper.setBlock(ALONE, facing(IntegrationBlocks.ROTATIONAL_INTERFACE.get().defaultBlockState(),
                Direction.EAST));
        WithCreate.shaft(helper, SHAFT);
        helper.runAfterDelay(5, () -> {
            rotation(helper, LINKED).drive(SPEED, CAPACITY, "");
            rotation(helper, ALONE).drive(SPEED, CAPACITY, "");
        });
        helper.succeedWhen(() -> {
            helper.assertTrue(rotation(helper, LINKED).peripheral().live(), "the interface links to the computer");
            helper.assertTrue(rotation(helper, LINKED).drivenSpeed() == SPEED,
                    "linked, it drives at its speed: " + rotation(helper, LINKED).drivenSpeed());
            helper.assertTrue(rotation(helper, ALONE).drivenSpeed() == 0, "with no computer it drives nothing");
            helper.assertTrue(Math.abs(WithCreate.speed(helper, SHAFT)) == SPEED,
                    "and the shaft beyond it turns at its speed: " + WithCreate.speed(helper, SHAFT));
        });
    }

    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void rotationalScanner_readsTheNetworkItStandsIn(final GameTestHelper helper) {
        if (!CreateComputers.on()) {
            helper.succeed();
            return;
        }
        TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(PC);
        helper.setBlock(LINKED, facing(IntegrationBlocks.ROTATIONAL_INTERFACE.get().defaultBlockState(),
                Direction.EAST));
        WithCreate.shaft(helper, SHAFT);
        helper.setBlock(SCANNER, facing(IntegrationBlocks.ROTATIONAL_SCANNER.get().defaultBlockState(),
                Direction.WEST));
        TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(SCANNER_PC);
        helper.runAfterDelay(5, () -> rotation(helper, LINKED).drive(SPEED, CAPACITY, ""));
        helper.succeedWhen(() -> {
            helper.assertTrue(scanner(helper).peripheral().live(), "the scanner links to the computer at its port");
            final RotationalScanner.Scan scan = scanner(helper).scan();
            helper.assertTrue(scan.members().size() >= 3, "it reads the interface, the shaft and itself: "
                    + scan.members().size());
            helper.assertTrue(Math.abs(scan.rpm()) == SPEED, "at the speed the network turns at: " + scan.rpm());
            helper.assertTrue(scan.capacity() >= CAPACITY, "with the capacity the interface gives: "
                    + scan.capacity());
        });
    }

    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void uplinkAndMonitor_withNothingOfCreateBesideThemHoldNothing(final GameTestHelper helper) {
        helper.setBlock(UPLINK, IntegrationBlocks.LOGISTICS_UPLINK.get().defaultBlockState());
        helper.setBlock(MONITOR, IntegrationBlocks.STATION_MONITOR.get().defaultBlockState());
        helper.runAfterDelay(30, () -> {
            final BlockEntity uplink = helper.getBlockEntity(UPLINK);
            helper.assertTrue(uplink instanceof LogisticsUplinkBlockEntity, "the uplink has its block entity");
            helper.assertFalse(((LogisticsUplinkBlockEntity) uplink).linked(), "with no Packager it is not linked");
            helper.assertTrue(((LogisticsUplinkBlockEntity) uplink).createStock().isEmpty(),
                    "and holds no stock of Create's");
            final BlockEntity monitor = helper.getBlockEntity(MONITOR);
            helper.assertTrue(monitor instanceof StationMonitorBlockEntity, "the monitor has its block entity");
            helper.assertTrue(((StationMonitorBlockEntity) monitor).report().equals(StationReport.EMPTY),
                    "with no station it reports none");
            helper.succeed();
        });
    }

    private static BlockState facing(final BlockState state, final Direction way) {
        return state.setValue(BlockStateProperties.FACING, way);
    }

    private static RotationalInterface rotation(final GameTestHelper helper, final BlockPos at) {
        final RotationalInterface rotation = RotationalInterface.of(helper.getBlockEntity(at));
        helper.assertTrue(rotation != null, "a Rotational Interface stands at " + at);
        return rotation;
    }

    private static RotationalScanner scanner(final GameTestHelper helper) {
        final RotationalScanner scanner = RotationalScanner.of(helper.getBlockEntity(SCANNER));
        helper.assertTrue(scanner != null, "a Rotational Scanner stands at " + SCANNER);
        return scanner;
    }

    /* Create's side: its shaft along the east-west line, and the speed it turns at. */
    private static final class WithCreate {

        private WithCreate() {
        }

        static void shaft(final GameTestHelper helper, final BlockPos at) {
            helper.setBlock(at, BuiltInRegistries.BLOCK.get(ResourceLocation.parse("create:shaft")).defaultBlockState()
                    .setValue(BlockStateProperties.AXIS, Direction.Axis.X));
        }

        static float speed(final GameTestHelper helper, final BlockPos at) {
            return helper.getBlockEntity(at) instanceof KineticBlockEntity kinetic ? kinetic.getSpeed() : 0F;
        }
    }
}
