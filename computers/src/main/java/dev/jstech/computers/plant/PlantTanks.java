/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.plant;

import dev.jstech.core.blockentity.FieldFluidTank;
import dev.jstech.core.machine.ProcessingInput;
import dev.jstech.core.machine.ProcessingMachineBlockEntity;
import java.util.List;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * Where a cooling plant machine's waters stand in its tanks: each of its ports lets one water alone through, so each
 * water is found by what it is, not by its tank's place, and an output tank holds one water or none.
 */
final class PlantTanks {

    private static final int TICKS = 20;

    private PlantTanks() {
    }

    /** The input tank holding {@code fluid}, or -1 when none does. */
    static int holding(final ProcessingInput input, final Fluid fluid) {
        for (int tank = 0; tank < input.fluids().size(); tank++) {
            if (input.fluids().get(tank).is(fluid)) {
                return tank;
            }
        }
        return -1;
    }

    /** How much the input tank {@code tank} holds, nothing for none. */
    static int amount(final ProcessingInput input, final int tank) {
        return tank < 0 ? 0 : input.fluids().get(tank).getAmount();
    }

    /** How much more {@code fluid} its first {@code outputs} output tanks take: the one holding it, else an empty. */
    static int room(final ProcessingMachineBlockEntity machine, final int outputs, final Fluid fluid) {
        int empty = 0;
        for (int tank = 0; tank < outputs; tank++) {
            final FluidStack held = machine.outputTank(tank).getFluid();
            if (held.is(fluid)) {
                return machine.outputTank(tank).getSpace();
            }
            empty = held.isEmpty() ? machine.outputTank(tank).getCapacity() : empty;
        }
        return empty;
    }

    /**
     * Makes the plain water in the first {@code inputs} input tanks of {@code machine} the Cold Water its COLD inlet
     * takes it for, joined to the Cold Water another of them holds, and gives what its inputs hold then. Left as it
     * came, the two waters took a tank each and left the Hot Water none, so a loop filled from the mains stopped for
     * good once its own Cold Water came back. The plain water there is no room for in the one tank goes down the drain.
     */
    static ProcessingInput settle(final ProcessingMachineBlockEntity machine, final ProcessingInput input,
                                  final int inputs) {
        if (holding(input, Fluids.WATER) < 0) {
            return input;
        }
        for (int tank = 0; tank < inputs; tank++) {
            final FieldFluidTank plain = machine.inputTank(tank);
            if (plain.getFluid().is(Fluids.WATER)) {
                final int amount = plain.getFluidAmount();
                final int cold = holding(machine.input(), CoolingWater.COLD.get());
                plain.drainInside(amount, IFluidHandler.FluidAction.EXECUTE);
                machine.inputTank(cold < 0 ? tank : cold).fillInside(new FluidStack(CoolingWater.COLD.get(), amount),
                        IFluidHandler.FluidAction.EXECUTE);
            }
        }
        return machine.input();
    }

    /**
     * Puts up to {@code amount} of {@code fluid} in one of {@code tanks}: the one holding it, else the first empty
     * one; how much went in, or would.
     */
    static int put(final List<FieldFluidTank> tanks, final Fluid fluid, final int amount,
                   final IFluidHandler.FluidAction action) {
        FieldFluidTank into = null;
        for (final FieldFluidTank tank : tanks) {
            if (tank.getFluid().is(fluid)) {
                into = tank;
                break;
            }
            if (into == null && tank.getFluid().isEmpty()) {
                into = tank;
            }
        }
        return into == null || amount <= 0 ? 0 : into.fillInside(new FluidStack(fluid, amount), action);
    }

    /** How much of {@code fluid} {@code tanks} hold. */
    static int held(final List<FieldFluidTank> tanks, final Fluid fluid) {
        int held = 0;
        for (final FieldFluidTank tank : tanks) {
            held += tank.getFluid().is(fluid) ? tank.getFluidAmount() : 0;
        }
        return held;
    }

    /** The energy a tick of a second's work on {@code amount} of the most {@code most} takes, at {@code fullWatts}. */
    static int energyPerTick(final int fullWatts, final int amount, final int most) {
        final long whole = (long) most * TICKS;
        return (int) Math.max(1, ((long) fullWatts * amount + whole - 1) / whole);
    }
}
