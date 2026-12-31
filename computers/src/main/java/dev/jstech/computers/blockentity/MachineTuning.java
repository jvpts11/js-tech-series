/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.benchmark.StressTest;
import dev.jstech.computers.hardware.CpuSpec;
import dev.jstech.computers.hardware.LiquidNitrogen;
import dev.jstech.computers.hardware.Overclock;
import dev.jstech.computers.hardware.OverclockTraits;
import dev.jstech.computers.registry.HardwareRegistry;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;

/**
 * What a small computer's firmware was told to run its processors at, and the nitrogen in the pot over them
 * (computers/docs/design/temperature.md, "Overclocking"). Once a second it says how the machine takes it: it holds, it
 * crashes, or, for settings it cannot come up with, it goes back to the processor's own and says so at the next
 * self-test, as a real board does.
 */
final class MachineTuning {

    private Overclock set = Overclock.STOCK;
    /* The settings its owner kept for another day, the firmware's Profile 1; the processors' own when none were. */
    private Overclock kept = Overclock.STOCK;
    private double nitrogen;
    /* Whether the last settings did not start, which the next self-test warns of. */
    private boolean failed;

    /** What the processors are set to. */
    Overclock set() {
        return this.set;
    }

    /** Sets them to {@code next}, kept to what the processors in the machine, {@code cpus}, let; whether that moved. */
    boolean set(final Overclock next, final List<ItemStack> cpus) {
        final Overclock kept = next.within(unlocked(cpus));
        final boolean moved = !kept.equals(this.set);
        this.set = kept;
        this.failed = false;
        return moved;
    }

    /** The settings kept for another day; the processors' own when none were. */
    Overclock kept() {
        return this.kept;
    }

    /** Keeps those settings for another day; nothing runs at them until they are chosen and saved. */
    void keep(final Overclock settings) {
        this.kept = settings;
    }

    /** Whether the settings it last started with never came up. */
    boolean failed() {
        return this.failed;
    }

    /** The self-test has said so. */
    void warned() {
        this.failed = false;
    }

    /** {@code cpu}, the processor {@code stack} is, as it runs with these settings. */
    CpuSpec tuned(final ItemStack stack, final CpuSpec cpu) {
        return this.set.stock() ? cpu : this.set.within(OverclockTraits.unlocked(id(stack), cpu)).of(cpu);
    }

    /** The nitrogen in the pot, in millibuckets. */
    int nitrogen() {
        return (int) Math.ceil(this.nitrogen);
    }

    /** Pours up to {@code offered} millibuckets into the pot; what it took. */
    int pour(final int offered) {
        final int taken = Math.clamp(LiquidNitrogen.POT - nitrogen(), 0, offered);
        this.nitrogen += taken;
        return taken;
    }

    /** Empties the pot, taken off its processor. */
    void spill() {
        this.nitrogen = 0;
    }

    /** A second of the pot under processors making {@code watts}; whether it ran dry now. */
    boolean boil(final double watts) {
        if (this.nitrogen <= 0) {
            return false;
        }
        this.nitrogen = Math.max(0, this.nitrogen - LiquidNitrogen.boiled(watts));
        return this.nitrogen <= 0;
    }

    /**
     * How the machine takes a second of it at {@code celsius}: dead when a processor of {@code cpus} cannot run so at
     * all, shaking when its system crashes this second, holding otherwise.
     */
    Overclock.Verdict second(final List<ItemStack> cpus, final double celsius, final RandomSource random) {
        if (this.set.stock()) {
            return Overclock.Verdict.HOLDS;
        }
        for (final ItemStack stack : cpus) {
            final CpuSpec cpu = HardwareRegistry.cpu(stack);
            if (cpu == null) {
                continue;
            }
            final String id = id(stack);
            final Overclock its = this.set.within(OverclockTraits.unlocked(id, cpu));
            final boolean cheapest = OverclockTraits.cheapest(id);
            final Overclock.Verdict verdict = its.verdict(cpu.era(), cheapest, celsius);
            if (verdict == Overclock.Verdict.DEAD || verdict == Overclock.Verdict.SHAKES
                    && random.nextDouble() < its.crashChance(cpu.era(), cheapest, celsius)) {
                return verdict;
            }
        }
        return Overclock.Verdict.HOLDS;
    }

    /**
     * How far under the fastest clock the processors {@code cpus} hold at {@code celsius} the settings are, in
     * hundredths, below 0 past it; {@link StressTest#HOLDS_EASILY} for the settings they were sold with.
     */
    int room(final List<ItemStack> cpus, final double celsius) {
        int least = StressTest.HOLDS_EASILY;
        if (this.set.stock()) {
            return least;
        }
        for (final ItemStack stack : cpus) {
            final CpuSpec cpu = HardwareRegistry.cpu(stack);
            if (cpu != null) {
                final String id = id(stack);
                final Overclock its = this.set.within(OverclockTraits.unlocked(id, cpu));
                least = Math.min(least, its.holds(cpu.era(), OverclockTraits.cheapest(id), celsius) - its.clock());
            }
        }
        return least;
    }

    /** Back to the processors' own settings, which the next self-test says. */
    void fail() {
        this.set = Overclock.STOCK;
        this.failed = true;
    }

    void save(final CompoundTag tag) {
        if (!this.set.stock()) {
            tag.putInt("OverclockClock", this.set.clock());
            tag.putInt("OverclockVolts", this.set.millivolts());
        }
        if (!this.kept.stock()) {
            tag.putInt("ProfileClock", this.kept.clock());
            tag.putInt("ProfileVolts", this.kept.millivolts());
        }
        if (this.nitrogen > 0) {
            tag.putDouble("PotNitrogen", this.nitrogen);
        }
        if (this.failed) {
            tag.putBoolean("OverclockFailed", true);
        }
    }

    void load(final CompoundTag tag) {
        this.set = new Overclock(tag.getInt("OverclockClock"), tag.getInt("OverclockVolts"));
        this.kept = new Overclock(tag.getInt("ProfileClock"), tag.getInt("ProfileVolts"));
        this.nitrogen = Math.clamp(tag.getDouble("PotNitrogen"), 0, LiquidNitrogen.POT);
        this.failed = tag.getBoolean("OverclockFailed");
    }

    /** Whether every processor of {@code cpus} is one whose clock is open. */
    static boolean unlocked(final List<ItemStack> cpus) {
        for (final ItemStack stack : cpus) {
            final CpuSpec cpu = HardwareRegistry.cpu(stack);
            if (cpu != null && !OverclockTraits.unlocked(id(stack), cpu)) {
                return false;
            }
        }
        return true;
    }

    /** Whether every processor of {@code cpus} is one of the bottom of its maker's line, so all hold as they do. */
    static boolean cheapest(final List<ItemStack> cpus) {
        return !cpus.isEmpty() && cpus.stream().allMatch(stack -> OverclockTraits.cheapest(id(stack)));
    }

    private static String id(final ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
    }
}
