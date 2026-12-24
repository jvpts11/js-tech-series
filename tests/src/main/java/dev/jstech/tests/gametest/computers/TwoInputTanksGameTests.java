/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.block.ServerRackStructure;
import dev.jstech.computers.plant.CduBlockEntity;
import dev.jstech.computers.plant.CoolingPlant;
import dev.jstech.computers.plant.CoolingWater;
import dev.jstech.core.jstechseries.Element;
import dev.jstech.core.jstechseries.Elements;
import dev.jstech.core.jstechseries.SeriesChemicals;
import dev.jstech.core.machine.MatterTanks;
import dev.jstech.core.material.MatterState;
import dev.jstech.core.matter.IMatterHandler;
import dev.jstech.core.matter.MatterStack;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.ChainMachineSite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * A machine whose recipe takes two liquids or two gases keeps a tank for each: a line that goes on giving the first
 * fills one tank and waits, and the second still finds the other one empty.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class TwoInputTanksGameTests {

    private static final String ARENA = "empty";
    private static final BlockPos CDU = new BlockPos(2, 1, 2);
    private static final int TOP = ServerRackStructure.HEIGHT - 1;

    private TwoInputTanksGameTests() {
    }

    /** The racks' hot water, poured on past what a CDU holds of it, leaves the plant's cold water its own tank. */
    @GameTest(template = ARENA)
    public static void cdu_keepsATankForThePlantsWater(final GameTestHelper helper) {
        final CduBlockEntity cdu = cdu(helper);
        final IFluidHandler racks = cdu.waterPort(top(cdu, 1, 1));
        final IFluidHandler plant = cdu.waterPort(top(cdu, 0, 0));
        helper.assertTrue(racks != null && plant != null, "both its inlets are in its roof");
        final int full = cdu.inputTank(0).getCapacity();
        helper.assertValueEqual(pour(racks, CoolingWater.HOT.get(), full), full, "the hot water it takes at first");
        helper.assertValueEqual(pour(racks, CoolingWater.HOT.get(), full), 0, "the hot water it takes after that");
        helper.assertTrue(cdu.inputTank(1).isEmpty(), "its second tank is empty still");
        helper.assertValueEqual(pour(plant, CoolingWater.COLD.get(), full), full, "the cold water it has room for");
        helper.succeed();
    }

    /** Hydrogen given on and on to a Siemens Reactor leaves the chloride its recipe takes with it a tank of its own. */
    @GameTest(template = ARENA)
    public static void siemensReactor_keepsATankForItsSecondGas(final GameTestHelper helper) {
        final BlockPos terminal = ChainMachineSite.formed(helper, ChainMachineSite.machine("siemens_reactor"));
        final MatterTanks tanks = ChainMachineSite.machineAt(helper, terminal).matter();
        final IMatterHandler inlet = tanks.outside(MatterState.GAS);
        helper.assertTrue(inlet != null && tanks.inputs(MatterState.GAS).size() == 2, "it has two tanks for gases");
        final long full = tanks.inputs(MatterState.GAS).getFirst().capacity();
        final MatterStack hydrogen = new MatterStack(Elements.of(Element.HYDROGEN), full);
        helper.assertValueEqual(inlet.insert(hydrogen, false), full, "the hydrogen it takes at first");
        helper.assertValueEqual(inlet.insert(hydrogen, false), 0L, "the hydrogen it takes after that");
        helper.assertTrue(tanks.inputs(MatterState.GAS).get(1).held().isEmpty(), "its second tank is empty still");
        helper.assertValueEqual(inlet.insert(new MatterStack(SeriesChemicals.HYDROGEN_CHLORIDE, full), false), full,
                "the chloride it has room for");
        helper.succeed();
    }

    /** More hydrogen than a tank holds, given at once to a Siemens Reactor still empty, fills its first tank alone. */
    @GameTest(template = ARENA)
    public static void siemensReactor_fillsOneTankAloneWhenAllAreEmpty(final GameTestHelper helper) {
        final BlockPos terminal = ChainMachineSite.formed(helper, ChainMachineSite.machine("siemens_reactor"));
        final MatterTanks tanks = ChainMachineSite.machineAt(helper, terminal).matter();
        final IMatterHandler inlet = tanks.outside(MatterState.GAS);
        helper.assertTrue(inlet != null, "it takes gases");
        final long full = tanks.inputs(MatterState.GAS).getFirst().capacity();
        final MatterStack hydrogen = new MatterStack(Elements.of(Element.HYDROGEN), full + full / 2);
        helper.assertValueEqual(inlet.insert(hydrogen, true), full, "the hydrogen it says it would take");
        helper.assertValueEqual(inlet.insert(hydrogen, false), full, "the hydrogen it takes, and the rest refused");
        helper.assertValueEqual(tanks.inputs(MatterState.GAS).getFirst().held().map(MatterStack::amount).orElse(0L),
                full, "what its first tank holds");
        helper.assertTrue(tanks.inputs(MatterState.GAS).get(1).held().isEmpty(), "its second tank is empty still");
        helper.succeed();
    }

    /* A CDU, facing north, raised whole as a player's placing raises it. */
    private static CduBlockEntity cdu(final GameTestHelper helper) {
        final Block block = CoolingPlant.CDU.get();
        final BlockState state = block.defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH);
        helper.setBlock(CDU, state);
        block.setPlacedBy(helper.getLevel(), helper.absolutePos(CDU), state, null, ItemStack.EMPTY);
        if (!(helper.getBlockEntity(CDU) instanceof CduBlockEntity cdu)) {
            throw new IllegalStateException("no CDU at " + CDU);
        }
        return cdu;
    }

    /* Its top block {@code w} columns clockwise and {@code d} back, where its water ports are. */
    private static BlockPos top(final CduBlockEntity cdu, final int w, final int d) {
        return ServerRackStructure.at(cdu.getBlockPos(), Direction.NORTH, w, TOP, d);
    }

    /* Pours that much into the port, and gives back how much of it went in. */
    private static int pour(final IFluidHandler into, final Fluid fluid, final int amount) {
        return into.fill(new FluidStack(fluid, amount), IFluidHandler.FluidAction.EXECUTE);
    }
}
