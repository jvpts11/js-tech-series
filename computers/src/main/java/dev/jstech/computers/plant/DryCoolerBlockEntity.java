/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.plant;

import dev.jstech.computers.chain.machine.ChainMachine;
import dev.jstech.computers.chain.machine.ChainMachineBlockEntity;
import dev.jstech.core.heat.HeatClimate;
import dev.jstech.core.machine.ProcessingInput;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * The Dry Cooler at work (computers/docs/design/temperature.md): the plant's air-cooled heat rejection. Its two fans
 * draw the outside air through its finned coil, and each second it cools as much Hot Water into Cold Water as the air
 * lets, spending energy and no water: up to {@link #MOST_A_SECOND} millibuckets (100 kW) in cold air, less as the air
 * warms, a tenth of it in a desert or the Nether ({@link #climateShare}), so the Chiller and the Cooling Tower stay
 * needed where it is warm. Its fans draw their full {@link #FAN_WATTS} only at full load. Estimates, all of them.
 */
public class DryCoolerBlockEntity extends ChainMachineBlockEntity {

    /** The most Hot Water it cools a second in cold air, in millibuckets: 100 kW of heat. */
    public static final int MOST_A_SECOND = 100;
    /** What its fans draw at full load, in watts. */
    public static final int FAN_WATTS = 3_000;
    /** The air's temperature, in degrees Celsius, at and above which it cools only its least share. */
    public static final double HOT_AIR_CELSIUS = 35.0;
    /** The least share of its most it cools, in the hottest air. */
    public static final double LEAST_SHARE = 0.1;
    private static final double KELVIN_AT_ZERO_CELSIUS = 273.15;
    private static final int TICKS = 20;
    private static final int OUTPUTS = 1;

    public DryCoolerBlockEntity(final ChainMachine machine, final BlockPos pos, final BlockState state) {
        super(machine, pos, state);
    }

    /**
     * The share of its most it cools in air at {@code kelvin}: all of it at 0 degrees Celsius and below, falling to a
     * tenth at {@link #HOT_AIR_CELSIUS} and above, as a real dry cooler's capacity falls with the air's temperature.
     */
    public static double climateShare(final double kelvin) {
        final double celsius = kelvin - KELVIN_AT_ZERO_CELSIUS;
        return Math.max(LEAST_SHARE, Math.min(1.0, (HOT_AIR_CELSIUS - celsius) / HOT_AIR_CELSIUS));
    }

    /** The most it cools a second where it stands, the air's share of {@link #MOST_A_SECOND}, in millibuckets. */
    public int mostHere() {
        if (level == null) {
            return MOST_A_SECOND;
        }
        final double share = climateShare(HeatClimate.ambient(level, worldPosition));
        return Math.max(1, (int) Math.floor(MOST_A_SECOND * share));
    }

    /* A second's cooling: the Hot Water there is, as far as the air and the Cold Water's room allow. */
    @Override
    protected Optional<Processing> process(final Level level, final ProcessingInput input) {
        final int hot = PlantTanks.holding(input, CoolingWater.HOT.get());
        final int cooled = Math.min(Math.min(mostHere(), PlantTanks.amount(input, hot)),
                PlantTanks.room(this, OUTPUTS, CoolingWater.COLD.get()));
        if (cooled <= 0) {
            return Optional.empty();
        }
        return run(level, input, new Processing(List.of(), List.of(new Take(hot, cooled)), List.of(),
                List.of(new FluidStack(CoolingWater.COLD.get(), cooled)), TICKS,
                PlantTanks.energyPerTick(FAN_WATTS, cooled, MOST_A_SECOND), List.of(), List.of(), List.of(),
                List.of()), null);
    }
}
