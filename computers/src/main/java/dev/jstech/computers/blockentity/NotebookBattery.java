/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.notebook.NotebookBatteryWear;
import dev.jstech.computers.power.UpsRating;
import dev.jstech.computers.registry.ComputingComponents;
import net.minecraft.world.item.ItemStack;

/**
 * A notebook's battery as its machine draws on it (computers/docs/design/power.md): while its charger or its dock
 * brings what the tick takes, the line carries the machine and what it brings beyond charges the battery, up to what
 * the charger gives; with nothing plugged in, the battery makes up the tick. What a battery holds is the notebook's
 * watt-hours, less what its cycles have worn away.
 */
final class NotebookBattery {

    private NotebookBattery() {
    }

    /** How full the battery in {@code stack} is, in millionths; a new one is full. */
    static int fullness(final ItemStack stack) {
        return stack.getOrDefault(ComputingComponents.NOTEBOOK_BATTERY_CHARGE.get(), NotebookBatteryWear.FULL);
    }

    /** What the battery in {@code stack} holds full in a notebook of {@code wattHours}, in joules. */
    static long capacity(final ItemStack stack, final double wattHours) {
        return NotebookBatteryWear.capacityJoules(wattHours,
                stack.getOrDefault(ComputingComponents.NOTEBOOK_BATTERY_CYCLES.get(), 0));
    }

    /**
     * Before the machine draws its tick of {@code watts}: a line that falls short of it is made up from the battery in
     * {@code stack}, the store run down first.
     */
    static void carry(final ItemStack stack, final double wattHours, final IUpsLine line, final double watts) {
        if (stack.isEmpty() || watts <= 0.0 || (line.fed() && line.canRun(watts))) {
            return;
        }
        final long capacity = capacity(stack, wattHours);
        final long held = NotebookBatteryWear.joules(fullness(stack), capacity);
        final long lacks = Math.max(0L, UpsRating.tickOf(watts) - line.stored());
        final long taken = line.fromBattery(Math.min(held, lacks));
        if (taken > 0L) {
            stack.set(ComputingComponents.NOTEBOOK_BATTERY_CHARGE.get(),
                    NotebookBatteryWear.millionths(held - taken, capacity));
        }
    }

    /**
     * A charger gives the battery in {@code stack} of a sleeping notebook of {@code wattHours} up to {@code joules},
     * the charge wearing it; answers how many it took.
     */
    static long topUp(final ItemStack stack, final double wattHours, final long joules) {
        if (stack.isEmpty() || joules <= 0L) {
            return 0L;
        }
        final long capacity = capacity(stack, wattHours);
        final long held = NotebookBatteryWear.joules(fullness(stack), capacity);
        final long taken = Math.max(0L, Math.min(joules, capacity - held));
        fill(stack, held, taken, capacity);
        return taken;
    }

    /**
     * After the machine drew its tick of {@code watts}: what the line brought beyond it charges the battery in
     * {@code stack}, at most a tick of a charger of {@code chargerWatts}, the charge wearing it.
     */
    static void recharge(final ItemStack stack, final double wattHours, final int chargerWatts, final IUpsLine line,
                         final double watts) {
        if (stack.isEmpty() || !line.fed()) {
            return;
        }
        final long capacity = capacity(stack, wattHours);
        final long held = NotebookBatteryWear.joules(fullness(stack), capacity);
        final long room = Math.min(UpsRating.tickOf(chargerWatts), capacity - held);
        final long taken = room <= 0L ? 0L : line.spareForCharging(room, watts);
        fill(stack, held, taken, capacity);
    }

    /* Puts {@code taken} more joules into the battery in {@code stack}, which held {@code held}, wearing it by them. */
    private static void fill(final ItemStack stack, final long held, final long taken, final long capacity) {
        if (taken <= 0L) {
            return;
        }
        stack.set(ComputingComponents.NOTEBOOK_BATTERY_CHARGE.get(), NotebookBatteryWear.millionths(held + taken,
                capacity));
        stack.set(ComputingComponents.NOTEBOOK_BATTERY_CYCLES.get(), NotebookBatteryWear.cyclesAfter(
                stack.getOrDefault(ComputingComponents.NOTEBOOK_BATTERY_CYCLES.get(), 0), taken, capacity));
    }
}
