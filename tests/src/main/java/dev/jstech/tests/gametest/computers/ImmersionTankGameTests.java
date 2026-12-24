/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.block.ImmersionTankStructure;
import dev.jstech.computers.block.OpticalPort;
import dev.jstech.computers.blockentity.ImmersionTankBlockEntity;
import dev.jstech.computers.plant.CoolingWater;
import dev.jstech.computers.plant.ImmersionFluids;
import dev.jstech.core.connect.Connection;
import dev.jstech.core.jstechseries.network.DataLine;
import dev.jstech.core.jstechseries.network.DataLines;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.ServerStacks;
import dev.jstech.tests.testkit.computers.TestComputerLoad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.jetbrains.annotations.Nullable;

/**
 * The Immersion Tank (computers/docs/design/temperature.md): three blocks long, two high and two deep; it seats the
 * servers alone, in one fluid at a time poured in through its roof; the facility's water comes in and goes out at its
 * end clockwise of its front; its budget is what that water carries away, as far as its fluid takes the heat to it,
 * nothing with its pump off or no water; and the two-phase fluid boils off with the heat it takes.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class ImmersionTankGameTests {

    private static final String ARENA = "empty";
    private static final BlockPos TANK = new BlockPos(3, 1, 2);
    private static final int SECOND = 20;
    private static final int FULL = ImmersionTankBlockEntity.CAPACITY;

    private ImmersionTankGameTests() {
    }

    @GameTest(template = ARENA)
    public static void tank_standsThreeLongTwoHighTwoDeep(final GameTestHelper helper) {
        final ImmersionTankBlockEntity tank = place(helper);
        for (int w = -1; w <= 1; w++) {
            for (int h = 0; h < ImmersionTankStructure.HEIGHT; h++) {
                for (int d = 0; d < ImmersionTankStructure.DEPTH; d++) {
                    final BlockState state = helper.getLevel().getBlockState(block(tank, w, h, d));
                    helper.assertTrue(state.is(ComputingModule.IMMERSION_TANK.get())
                                    || state.is(ComputingModule.SERVER_RACK_PART.get()),
                            "the tank's block " + w + "," + h + "," + d + " stands; got " + state);
                }
            }
        }
        final BlockState past = helper.getLevel().getBlockState(block(tank, 2, 0, 0));
        helper.assertTrue(!past.is(ComputingModule.IMMERSION_TANK.get())
                && !past.is(ComputingModule.SERVER_RACK_PART.get()), "and none of it past its end; got " + past);
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void tank_seatsServersAndNoRackUnit(final GameTestHelper helper) {
        final ImmersionTankBlockEntity tank = place(helper);
        helper.assertTrue(tank.acceptsChassis(new ItemStack(ComputingModule.EXA_SERVER.get())), "an Exa server");
        helper.assertTrue(tank.acceptsChassis(ServerStacks.defaultServer()), "an older server too");
        helper.assertFalse(tank.acceptsChassis(new ItemStack(ComputingModule.EXA_RACK_UPS.get())),
                "a rack's unit has no place in the fluid");
        helper.succeed();
    }

    /* No Fibre Optic Interface goes in it, so its own port takes the fibre, before a server is in it and after. */
    @GameTest(template = ARENA)
    public static void tank_takesTheFibreWithNoInterface(final GameTestHelper helper) {
        final ImmersionTankBlockEntity tank = place(helper);
        final Connection newest = DataLines.upTo(HardwareEra.EXA, DataLine.BACKBONE);
        helper.assertTrue(OpticalPort.admits(helper.getLevel().getBlockState(tank.getBlockPos()), newest),
                "an empty tank takes the CPO Fibre");
        tank.getServers().setStackInSlot(0, new ItemStack(ComputingModule.EXA_SERVER.get()));
        helper.assertTrue(OpticalPort.admits(helper.getLevel().getBlockState(tank.getBlockPos()), newest),
                "and so does one with a server in it");
        helper.assertTrue(OpticalPort.admits(helper.getLevel().getBlockState(block(tank, 1, 0, 0)), newest),
                "on every block of it");
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void tank_holdsOneFluidPouredInThroughItsRoof(final GameTestHelper helper) {
        final ImmersionTankBlockEntity tank = place(helper);
        final IFluidHandler roof = port(helper, block(tank, 0, 1, 0), Direction.UP);
        helper.assertTrue(roof != null && roof.fill(oil(1_000), IFluidHandler.FluidAction.EXECUTE) == 1_000,
                "its roof takes the oil");
        helper.assertTrue(roof.fill(twoPhase(1_000), IFluidHandler.FluidAction.EXECUTE) == 0,
                "the two-phase fluid never mixes with it");
        helper.assertTrue(roof.fill(new FluidStack(Fluids.WATER, 1_000), IFluidHandler.FluidAction.EXECUTE) == 0,
                "nor anything else");
        helper.assertTrue(tank.kind() == ImmersionFluids.Kind.SINGLE_PHASE, "it holds the oil");
        helper.assertTrue(port(helper, block(tank, 0, 1, 0), Direction.NORTH) == null, "its fluid goes in from above");
        helper.assertTrue(port(helper, block(tank, 0, 0, 0), Direction.UP) == null, "through its top blocks alone");
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void tank_takesColdWaterAndGivesHotAtItsEnd(final GameTestHelper helper) {
        final ImmersionTankBlockEntity tank = place(helper);
        final Direction end = ImmersionTankStructure.portFace(Direction.NORTH);
        final IFluidHandler inlet = port(helper, ImmersionTankStructure.coldInlet(tank.getBlockPos(), Direction.NORTH),
                end);
        final IFluidHandler outlet = port(helper,
                ImmersionTankStructure.hotOutlet(tank.getBlockPos(), Direction.NORTH), end);
        helper.assertTrue(inlet != null && inlet.fill(cold(500), IFluidHandler.FluidAction.EXECUTE) == 500,
                "the lower port at its end takes cold water");
        helper.assertTrue(inlet.fill(new FluidStack(CoolingWater.HOT.get(), 10), IFluidHandler.FluidAction.EXECUTE)
                == 0, "and no hot water");
        helper.assertTrue(outlet != null && outlet.fill(cold(10), IFluidHandler.FluidAction.SIMULATE) == 0,
                "the upper one is the way out");
        helper.assertTrue(port(helper, ImmersionTankStructure.coldInlet(tank.getBlockPos(), Direction.NORTH),
                Direction.SOUTH) == null, "its water ports are on its end alone");
        helper.succeed();
    }

    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void tank_budgetIsWhatItsWaterCarries(final GameTestHelper helper) {
        final ImmersionTankBlockEntity tank = filled(helper, oil(FULL), 1_000);
        // Full, the oil takes 100 kW to its heat exchanger: 100 mB of water a second.
        helper.runAfterDelay(SECOND + 2, () -> {
            helper.assertTrue(tank.thermalBudgetWatts() == 100_000, "a full tank of oil carries 100 kW; got "
                    + tank.thermalBudgetWatts());
            helper.succeed();
        });
    }

    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void tank_budgetFallsBelowThreeQuartersFull(final GameTestHelper helper) {
        final ImmersionTankBlockEntity tank = filled(helper, oil(FULL / 2), 1_000);
        helper.runAfterDelay(SECOND + 2, () -> {
            // Half full against the three quarters that cover the servers: two thirds of its 100 kW.
            helper.assertTrue(tank.thermalBudgetWatts() == 66_667, "half full, two thirds of it; got "
                    + tank.thermalBudgetWatts());
            helper.assertTrue(tank.wantsTopUp(), "and it asks to be topped up");
            helper.succeed();
        });
    }

    @GameTest(template = ARENA, timeoutTicks = 150)
    public static void tank_carriesNothingWithNoWaterOrItsPumpOff(final GameTestHelper helper) {
        final ImmersionTankBlockEntity tank = filled(helper, oil(FULL), 0);
        helper.startSequence()
                .thenExecuteAfter(SECOND + 2, () -> {
                    helper.assertTrue(tank.thermalBudgetWatts() == 0, "no water, no budget; got "
                            + tank.thermalBudgetWatts());
                    port(helper, ImmersionTankStructure.coldInlet(tank.getBlockPos(), Direction.NORTH),
                            ImmersionTankStructure.portFace(Direction.NORTH))
                            .fill(cold(1_000), IFluidHandler.FluidAction.EXECUTE);
                    tank.togglePump();
                })
                .thenExecuteAfter(SECOND + 2, () -> helper.assertTrue(!tank.pumpOn()
                        && tank.thermalBudgetWatts() == 0, "its pump off, none either; got "
                        + tank.thermalBudgetWatts()))
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 150)
    public static void tank_twoPhaseFluidBoilsOffWithTheHeatItTakes(final GameTestHelper helper) {
        final ImmersionTankBlockEntity tank = filled(helper, twoPhase(FULL), 1_000);
        tank.getServers().setStackInSlot(0, ServerStacks.defaultServer());
        TestComputerLoad.full(helper, tank);
        helper.runAfterDelay(3 * SECOND + 2, () -> {
            final double boiled = boiledOff(tank);
            helper.assertTrue(boiled > 0.0, "the heat it took away boiled some of it off; got " + boiled);
            helper.succeed();
        });
    }

    @GameTest(template = ARENA, timeoutTicks = 150)
    public static void tank_oilNeverBoilsOff(final GameTestHelper helper) {
        final ImmersionTankBlockEntity tank = filled(helper, oil(FULL), 1_000);
        tank.getServers().setStackInSlot(0, ServerStacks.defaultServer());
        TestComputerLoad.full(helper, tank);
        helper.runAfterDelay(3 * SECOND + 2, () -> {
            helper.assertTrue(boiledOff(tank) == 0.0 && tank.immersionFluid().getFluidAmount() == FULL,
                    "the single-phase oil stays whole");
            helper.succeed();
        });
    }

    @GameTest(template = ARENA)
    public static void tank_seatsRunFromThePortsEnd(final GameTestHelper helper) {
        helper.assertTrue(ImmersionTankStructure.seatAt(0.0) == 0, "at the ports' end, the first seat");
        helper.assertTrue(ImmersionTankStructure.seatAt(0.5) == 1, "half a block in, the second");
        helper.assertTrue(ImmersionTankStructure.seatAt(3.0) == 7, "at the far end, the eighth");
        helper.succeed();
    }

    /* The tank facing north, raised whole as a player's placing raises it. */
    private static ImmersionTankBlockEntity place(final GameTestHelper helper) {
        final BlockState state = ComputingModule.IMMERSION_TANK.get().defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH);
        helper.setBlock(TANK, state);
        state.getBlock().setPlacedBy(helper.getLevel(), helper.absolutePos(TANK), state, null, ItemStack.EMPTY);
        if (!(helper.getBlockEntity(TANK) instanceof ImmersionTankBlockEntity tank)) {
            throw new IllegalStateException("no tank at " + TANK);
        }
        return tank;
    }

    /* A tank with {@code fluid} poured in through its roof and {@code coldMb} of cold water at its inlet. */
    private static ImmersionTankBlockEntity filled(final GameTestHelper helper, final FluidStack fluid,
                                                   final int coldMb) {
        final ImmersionTankBlockEntity tank = place(helper);
        port(helper, block(tank, 0, 1, 0), Direction.UP).fill(fluid, IFluidHandler.FluidAction.EXECUTE);
        if (coldMb > 0) {
            port(helper, ImmersionTankStructure.coldInlet(tank.getBlockPos(), Direction.NORTH),
                    ImmersionTankStructure.portFace(Direction.NORTH)).fill(cold(coldMb),
                    IFluidHandler.FluidAction.EXECUTE);
        }
        return tank;
    }

    private static BlockPos block(final ImmersionTankBlockEntity tank, final int w, final int h, final int d) {
        return ImmersionTankStructure.at(tank.getBlockPos(), Direction.NORTH, w, h, d);
    }

    private static @Nullable IFluidHandler port(final GameTestHelper helper, final BlockPos at, final Direction side) {
        return helper.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, at, side);
    }

    /* The two-phase fluid boiled off and not yet a whole millibucket, as the tank saves it. */
    private static double boiledOff(final ImmersionTankBlockEntity tank) {
        final CompoundTag saved = tank.saveWithoutMetadata(tank.getLevel().registryAccess());
        return find(saved, "Boiled");
    }

    private static double find(final CompoundTag tag, final String key) {
        if (tag.contains(key, Tag.TAG_DOUBLE)) {
            return tag.getDouble(key);
        }
        for (final String name : tag.getAllKeys()) {
            if (tag.get(name) instanceof CompoundTag inner) {
                final double found = find(inner, key);
                if (found != 0.0) {
                    return found;
                }
            }
        }
        return 0.0;
    }

    private static FluidStack oil(final int millibuckets) {
        return new FluidStack(ImmersionFluids.OIL_FLUID.get(), millibuckets);
    }

    private static FluidStack twoPhase(final int millibuckets) {
        return new FluidStack(ImmersionFluids.TWO_PHASE_FLUID.get(), millibuckets);
    }

    private static FluidStack cold(final int millibuckets) {
        return new FluidStack(CoolingWater.COLD.get(), millibuckets);
    }
}
