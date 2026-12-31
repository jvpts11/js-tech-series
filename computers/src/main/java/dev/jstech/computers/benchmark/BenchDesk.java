/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.benchmark;

import com.mojang.serialization.Codec;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.AbstractSmallComputerBlockEntity;
import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.CoolerSpec;
import dev.jstech.computers.hardware.CpuSpec;
import dev.jstech.computers.hardware.GpuSpec;
import dev.jstech.computers.hardware.Overclock;
import dev.jstech.computers.hardware.ThermalModel;
import dev.jstech.computers.hardware.ThermalState;
import dev.jstech.computers.os.SolderedParts;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * What a machine measured of itself with its benchmarks, and the one at work on it now, one at a time. A benchmark
 * goes on with its window closed and ends with the system: a machine that falls in the middle of one says so.
 */
public final class BenchDesk {

    private final AbstractComputerBlockEntity machine;
    private final List<BenchRun> runs = new ArrayList<>();
    private final List<MarcRun> marcs = new ArrayList<>();
    /** The index of Morton's last runs, in tenths, and the clock each was measured at. */
    private final List<Integer> index = new ArrayList<>();
    private final List<Integer> indexMhz = new ArrayList<>();
    @Nullable
    private IBenchWork work;
    /** The stress test going on, or the last one, for as long as the world is up. */
    @Nullable
    private StressTest stress;
    /** Whether the last benchmark ended with the system falling. */
    private boolean fell;
    private int made;
    private int overclocks;

    /** How many runs of each benchmark a machine keeps, and how many of Morton's. */
    public static final int MOST_RUNS = 24;
    public static final int MOST_INDEX = 100;
    /** How long a stress test goes on, in minutes of the game's clock: half an hour, two hours, a night. */
    public static final List<Integer> MINUTES = List.of(30, 120, 480);
    /** How many of Morton's runs are made by hand, and how many an hour holds. */
    private static final int A_FEW = 10;
    private static final int AN_HOUR = 100;
    private static final double HUNDREDTHS = 100.0;
    private static final Codec<List<BenchRun>> RUNS = BenchRun.CODEC.listOf();
    private static final Codec<List<MarcRun>> MARCS = MarcRun.CODEC.listOf();

    public BenchDesk(final AbstractComputerBlockEntity machine) {
        this.machine = machine;
    }

    /** A tick of the machine: the benchmark at work goes on, or falls with the system. */
    public void tick(final ServerLevel level) {
        final IBenchWork now = this.work;
        if (now == null) {
            return;
        }
        if (!this.up()) {
            now.ends(true, level.getDayTime());
            this.fell = true;
            this.work = null;
            this.machine.setChanged();
            return;
        }
        this.machine.reportLoad(now.load());
        if (now.tick(this.machine, level)) {
            this.work = null;
            this.machine.setChanged();
        }
    }

    /* Whether its system is up: a machine starting over after a crash runs, and does no work. */
    private boolean up() {
        return this.machine.isRunning() && !this.machine.needsPost() && !this.machine.booting()
                && this.machine.downRemaining() <= 0;
    }

    /** Begins Nerdbench's run, unless something is at work already. */
    public void run(final ServerLevel level) {
        final ComputerBuild build = this.ready();
        if (build == null) {
            return;
        }
        final BenchRig rig = BenchRig.of(build);
        final BenchSetting setting = this.setting();
        this.work = new RunWork(rig, cores(build), done -> {
            final ThermalState heat = this.machine.thermal();
            this.overclocks += setting.overclocked() ? 1 : 0;
            keep(this.runs, new BenchRun(++this.made, setting.overclocked() ? this.overclocks : 0, level.getDayTime(),
                    setting.at(done.hottest()), done.scores(), BenchScores.of(rig.at(setting.mhz() == 0 ? 1.0
                    : (double) setting.ownMhz() / setting.mhz())), done.slowed(), (int) ThermalModel.FULL_UP_TO
                    - done.hottest(), Math.max(0, heat.budgetWatts() - heat.heatWatts())));
        });
    }

    /** Begins a stress test of so many minutes, one of {@link #MINUTES}. */
    public void stress(final ServerLevel level, final int minutes) {
        final ComputerBuild build = MINUTES.contains(minutes) ? this.ready() : null;
        if (build != null) {
            // The weakest core is the chip's own: the same machine always finds the same one.
            final int seed = this.setting().processor().english().hashCode() * 31 + this.machine.getBlockPos()
                    .hashCode();
            this.stress = new StressTest(minutes, cores(build), seed, level.getDayTime());
            this.work = new StressWork(this.stress);
        }
    }

    /** Begins 3DMarc's benchmark, on a machine that can draw. */
    public void marc(final ServerLevel level) {
        final ComputerBuild build = this.ready();
        final BenchRig rig = build == null ? null : BenchRig.of(build);
        if (rig != null && rig.draws()) {
            final BenchSetting setting = this.setting();
            this.work = new MarcWork(rig, (scores, hottest) -> keep(this.marcs, new MarcRun(++this.made,
                    level.getDayTime(), setting.at(hottest), scores)));
        }
    }

    /** Begins Morton's index: a few runs, or an hour of them. */
    public void index(final boolean anHour) {
        final ComputerBuild build = this.ready();
        if (build != null) {
            final int mhz = this.machine.maxCpuMhz();
            this.work = new IndexWork(BenchRig.of(build), anHour ? AN_HOUR : A_FEW, tenths -> {
                this.index.add(tenths);
                this.indexMhz.add((int) Math.round(mhz * this.machine.heatClock()));
                while (this.index.size() > MOST_INDEX) {
                    this.index.removeFirst();
                    this.indexMhz.removeFirst();
                }
                this.machine.setChanged();
            });
        }
    }

    /** Stops the benchmark at work. */
    public void stop(final long now) {
        if (this.work != null) {
            this.work.ends(false, now);
            this.work = null;
        }
    }

    /** Forgets one of its runs, of either benchmark. */
    public void forget(final int id) {
        this.runs.removeIf(one -> one.id() == id);
        this.marcs.removeIf(one -> one.id() == id);
        this.machine.setChanged();
    }

    /* The machine as it is built, when it can begin one now. */
    @Nullable
    private ComputerBuild ready() {
        if (this.work != null || !this.up()) {
            return null;
        }
        this.fell = false;
        return this.machine.currentBuild();
    }

    private static <T> void keep(final List<T> all, final T one) {
        all.addFirst(one);
        while (all.size() > MOST_RUNS) {
            all.removeLast();
        }
    }

    private static int cores(final ComputerBuild build) {
        int cores = 0;
        for (final CpuSpec cpu : build.cpus()) {
            cores += cpu.cores() + cpu.design().efficiencyCores();
        }
        return cores;
    }

    /** How the machine is set now, and how hot it is. */
    public BenchSetting setting() {
        Text processor = Text.EMPTY;
        Text card = Text.EMPTY;
        int processors = 0;
        int cards = 0;
        int own = 0;
        for (final ItemStack part : this.machine.hardwareStacks()) {
            final CpuSpec cpu = HardwareRegistry.cpu(part);
            final GpuSpec gpu = cpu == null ? HardwareRegistry.gpu(part) : null;
            if (cpu != null) {
                processors++;
                own = Math.max(own, cpu.freqMhz());
                processor = processor.isEmpty() ? GameText.of(part.getHoverName()) : processor;
            } else if (gpu != null) {
                cards++;
                card = card.isEmpty() ? GameText.of(part.getHoverName()) : card;
            }
        }
        final SolderedParts soldered = this.machine.solderedParts();
        final Overclock set = this.machine instanceof AbstractSmallComputerBlockEntity small ? small.overclock()
                : Overclock.STOCK;
        final int now = this.machine.maxCpuMhz();
        return new BenchSetting(processor.isEmpty() ? soldered.processor() : processor, Math.max(1, processors),
                card.isEmpty() ? soldered.graphics() : card, cards, cooling(this.machine), now, set.stock() || own == 0
                ? now : own, set.millivolts(), this.machine.thermal().celsius());
    }

    private static String cooling(final AbstractComputerBlockEntity machine) {
        final CoolerSpec cooler = machine instanceof AbstractSmallComputerBlockEntity small ? HardwareRegistry.cooler(
                small.cpuCooler()) : null;
        return cooler == null ? "" : cooler.kind().name().toLowerCase(Locale.ROOT);
    }

    /** How far under the fastest clock its processors hold now its settings are, in hundredths. */
    static int roomOf(final AbstractComputerBlockEntity machine) {
        return machine instanceof AbstractSmallComputerBlockEntity small ? small.overclockRoom()
                : StressTest.HOLDS_EASILY;
    }

    // what is told of it

    public List<BenchRun> runs() {
        return List.copyOf(this.runs);
    }

    public List<MarcRun> marcs() {
        return List.copyOf(this.marcs);
    }

    public List<Integer> index() {
        return List.copyOf(this.index);
    }

    public List<Integer> indexMhz() {
        return List.copyOf(this.indexMhz);
    }

    @Nullable
    public StressTest stress() {
        return this.stress;
    }

    /** Whether the last one ended with the system falling. */
    public boolean fell() {
        return this.fell;
    }

    public BenchJob job() {
        return this.work == null ? BenchJob.NONE : this.work.state();
    }

    // kept with the machine

    public void save(final CompoundTag tag, final HolderLookup.Provider registries) {
        if (this.made == 0 && this.index.isEmpty() && !this.fell) {
            return;
        }
        final CompoundTag out = new CompoundTag();
        out.putInt("Made", this.made);
        out.putInt("Overclocks", this.overclocks);
        out.putBoolean("Fell", this.fell);
        RUNS.encodeStart(NbtOps.INSTANCE, this.runs).result().ifPresent(kept -> out.put("Runs", kept));
        MARCS.encodeStart(NbtOps.INSTANCE, this.marcs).result().ifPresent(kept -> out.put("Marc", kept));
        out.putIntArray("Index", this.index);
        out.putIntArray("IndexMhz", this.indexMhz);
        tag.put("Benchmarks", out);
    }

    public void load(final CompoundTag tag, final HolderLookup.Provider registries) {
        final CompoundTag in = tag.getCompound("Benchmarks");
        this.made = in.getInt("Made");
        this.overclocks = in.getInt("Overclocks");
        this.fell = in.getBoolean("Fell");
        this.runs.clear();
        this.runs.addAll(read(RUNS, in.get("Runs")));
        this.marcs.clear();
        this.marcs.addAll(read(MARCS, in.get("Marc")));
        this.index.clear();
        this.indexMhz.clear();
        final int[] tenths = in.getIntArray("Index");
        final int[] mhz = in.getIntArray("IndexMhz");
        for (int i = 0; i < Math.min(tenths.length, mhz.length); i++) {
            this.index.add(tenths[i]);
            this.indexMhz.add(mhz[i]);
        }
    }

    private static <T> List<T> read(final Codec<List<T>> codec, @Nullable final Tag kept) {
        return kept == null ? List.of() : codec.parse(NbtOps.INSTANCE, kept).result().orElse(List.of());
    }
}
