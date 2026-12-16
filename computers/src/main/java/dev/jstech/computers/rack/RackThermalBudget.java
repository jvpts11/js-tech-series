/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.rack;

import dev.jstech.computers.blockentity.AbstractServerHostBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.blockentity.ServerRackPartBlockEntity;
import dev.jstech.core.bigblock.BigBlockPartBlockEntity;
import dev.jstech.core.heat.IThermalBudget;
import dev.jstech.core.util.Loaded;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

/**
 * The heat of a Server Rack, or of a Floor Server, as J's Core reads machines' heat: the draw of the machines turned on
 * in it, what its cabinet, its Cooling Units and its Vent Panels take away ({@link RackThermals}), the one temperature
 * it has for all of them, and the share of their speed its machines keep. Read live from it each time it is asked.
 *
 * @param rack the rack or the Floor Server it reads
 */
public record RackThermalBudget(AbstractServerHostBlockEntity rack) implements IThermalBudget {

    private static final double PERCENT = 100.0;
    private static final double KELVIN = 273.15;

    /**
     * The budget of the rack or Floor Server {@code part} is a block of, or none while it is bound to none that is
     * loaded.
     */
    public static @Nullable IThermalBudget ofPart(final BigBlockPartBlockEntity part) {
        final BlockPos origin = part.originPos();
        if (origin == null || part.getLevel() == null) {
            return null;
        }
        return Loaded.blockEntity(part.getLevel(), origin) instanceof AbstractServerHostBlockEntity host
                ? new RackThermalBudget(host) : null;
    }

    /**
     * The fluid port at {@code part} through {@code side}, a block of a liquid-cooled rack or of an immersion tank, as
     * its cabinet offers it; none elsewhere.
     */
    public static @Nullable IFluidHandler coolantPort(final ServerRackPartBlockEntity part,
                                                      final @Nullable Direction side) {
        final BlockPos origin = part.originPos();
        if (origin == null || part.getLevel() == null) {
            return null;
        }
        return Loaded.blockEntity(part.getLevel(), origin) instanceof ServerRackBlockEntity rack
                ? rack.coolantPort(part.getBlockPos(), side) : null;
    }

    @Override
    public double loadWatts() {
        return rack.thermalLoadWatts();
    }

    @Override
    public double budgetWatts() {
        return rack.thermalBudgetWatts();
    }

    @Override
    public double temperature() {
        return rack.thermal().celsius() + KELVIN;
    }

    @Override
    public double performance() {
        return rack.thermalThrottlePercent() / PERCENT;
    }
}
