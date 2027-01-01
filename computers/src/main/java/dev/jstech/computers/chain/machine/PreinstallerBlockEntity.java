/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.chain.machine;

import com.google.gson.JsonObject;
import dev.jstech.computers.advancement.JscEvents;
import dev.jstech.computers.os.fs.DiskFiles;
import dev.jstech.core.blockentity.DerivedInt;
import dev.jstech.core.blockentity.IntField;
import dev.jstech.core.blockentity.ValueField;
import dev.jstech.core.id.StableCodecs;
import dev.jstech.core.machine.MachineStatus;
import dev.jstech.core.machine.ProcessingInput;
import dev.jstech.core.model.JobClock;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * The Preinstaller and the Large Preinstaller at work (computers/docs/design/survival.md): one job at a time, taken in
 * through its inlet, written as {@link Preinstalls} says, and sent out of its outlet, while the install media among
 * its inputs are read and stay where they are. It takes its machine's step a job, and a second more for every hundred
 * megabytes it writes. The two differ only in what they write onto: the large one onto the computers of several
 * blocks. What it works on, at which station, how far and how much of it is the firmware and the system, is kept for
 * the players' games, which draw its console's bars.
 */
public final class PreinstallerBlockEntity extends ChainMachineBlockEntity implements IJobMachine {

    private final Predicate<ItemStack> takes;
    private final ValueField<ItemStack> working;
    private final ValueField<Preinstalls.Station> station;
    private final IntField firmwareShare;
    private final IntField systemShare;
    private final DerivedInt shown;
    private final DerivedInt ticks;
    /* The inputs last worked out and what they made, so a job is worked out once and not every tick. */
    private List<ItemStack> lastInputs = List.of();
    private Optional<Processing> lastWork = Optional.empty();
    private Text lastRefusal = Text.EMPTY;
    private @Nullable Preinstalls.Job lastJob;
    private ItemStack lastShown = ItemStack.EMPTY;

    /** Its inputs: the work, and the install media it reads, as many as a system on several floppies takes. */
    public static final int INPUTS = 9;
    /** The input its window shows apart, under WORK: what it writes onto; the others take its media. */
    public static final int WORK_SLOT = INPUTS - 1;
    /* How far through its job it is, and how much of the job the firmware takes, in thousandths. */
    private static final int WHOLE = 1_000;
    private static final int TICKS_A_SECOND = 20;
    /* What it writes, in order, as its models' files mark where each ends. */
    private static final List<String> WRITTEN = List.of("firmware", "system", "programs");

    private PreinstallerBlockEntity(final ChainMachine machine, final BlockPos pos, final BlockState state,
                                    final Predicate<ItemStack> takes) {
        super(machine, pos, state);
        this.takes = takes;
        this.working = fields().value("Working", ItemStack.OPTIONAL_CODEC, ItemStack.EMPTY).toClient();
        this.station = fields().value("Station", StableCodecs.byName(Preinstalls.Station.class),
                Preinstalls.Station.CRADLE).toClient();
        this.firmwareShare = fields().integer("FirmwareShare", 0).toClient();
        this.systemShare = fields().integer("SystemShare", 0).toClient();
        this.shown = fields().derived("Shown", () -> getMaxProgress() <= 0 ? 0
                : (int) ((long) getProgress() * WHOLE / getMaxProgress())).toClient();
        this.ticks = fields().derived("Ticks", () -> Math.max(0, getMaxProgress())).toClient();
    }

    /** The one of the computers of one block, the loose boards and disks and the rack servers. */
    public static PreinstallerBlockEntity small(final ChainMachine machine, final BlockPos pos,
                                                final BlockState state) {
        return new PreinstallerBlockEntity(machine, pos, state, Preinstalls::isWork);
    }

    /** The one of the Mainframes, the Subframes and the WAN Gateways. */
    public static PreinstallerBlockEntity large(final ChainMachine machine, final BlockPos pos,
                                                final BlockState state) {
        return new PreinstallerBlockEntity(machine, pos, state, Preinstalls::isLargeWork);
    }

    /** What it is writing onto, as it will come out; empty while it writes nothing. */
    public ItemStack working() {
        return working.get();
    }

    /** The station that does the job. */
    public Preinstalls.Station station() {
        return station.get();
    }

    /** How far through the job it is, from 0 to 1, as its players see it. */
    @Override
    public float done() {
        return shown.getAsInt() / (float) WHOLE;
    }

    @Override
    public ItemStack subject() {
        return working.get();
    }

    @Override
    public int ticks() {
        return ticks.getAsInt();
    }

    /* The loose boards and disks are jobs of their own, each at its station. */
    @Override
    public String service() {
        return switch (station.get()) {
            case CRADLE -> "";
            case BOARD_FIXTURE -> "board";
            case DISK_DOCK -> "disk";
        };
    }

    @Override
    public boolean writesSystem() {
        return firmwareShare.get() < WHOLE;
    }

    /*
     * The firmware, the system and the programs, each where its model's marks have it, as long as it takes of the
     * work; one the job writes none of is passed over, and the last the model marks takes what is left.
     */
    @Override
    public List<JobClock.Part> parts(final JsonObject rig) {
        final String marked = service().isEmpty() ? "marks" : "marks@" + service();
        if (!rig.has(marked)) {
            return List.of();
        }
        final JsonObject marks = rig.getAsJsonObject(marked);
        final float[] shares = {firmwareShare(), systemShare(), 1};
        final List<JobClock.Part> parts = new ArrayList<>();
        double begins = 0;
        double from = 0;
        for (int i = 0; i < WRITTEN.size(); i++) {
            if (!marks.has(WRITTEN.get(i))) {
                continue;
            }
            final double ends = marks.get(WRITTEN.get(i)).getAsDouble();
            final boolean last = i + 1 == WRITTEN.size() || !marks.has(WRITTEN.get(i + 1));
            final double until = last ? 1 : Math.min(1, from + shares[i]);
            if (until > from) {
                parts.add(new JobClock.Part(begins, ends, from, until));
            }
            begins = ends;
            from = until;
        }
        return parts;
    }

    /** How much of the job the firmware takes, from 0 to 1: its console's amber bar, before the green one. */
    public float firmwareShare() {
        return firmwareShare.get() / (float) WHOLE;
    }

    /** How much of what it writes the system is, from 0 to 1; what neither it nor the firmware is, is programs. */
    public float systemShare() {
        return systemShare.get() / (float) WHOLE;
    }

    /* Each thing where its window shows it, by hand and by pipe: the work in its own slot, the media in the others. */
    @Override
    protected boolean goesIn(final int slot, final ItemStack stack) {
        return slot == WORK_SLOT ? takes.test(stack) : Preinstalls.isMedium(stack);
    }

    /* The first thing among its inputs it writes onto, from the install media among them; why not, when it will not. */
    @Override
    protected Optional<Processing> process(final Level level, final ProcessingInput input) {
        if (!sameStacks(lastInputs, input.items())) {
            lastInputs = input.items().stream().map(ItemStack::copy).toList();
            workOut(input.items());
        }
        note(lastRefusal);
        if (lastJob != null && lastWork.isPresent()) {
            if (!ItemStack.matches(working.get(), lastShown)) {
                working.set(lastShown);
            }
            if (station.get() != lastJob.station()) {
                station.set(lastJob.station());
            }
            final int seconds = lastJob.seconds(machine().seconds());
            firmwareShare.set(lastJob.firmware() ? machine().seconds() * WHOLE / seconds : 0);
            systemShare.set(Math.round(lastJob.systemShare(machine().seconds()) * WHOLE));
        }
        return lastWork;
    }

    /* Idle, it shows nothing at its stations; with nothing given it says nothing more. */
    @Override
    protected void settled(final ServerLevel level, final MachineStatus status) {
        super.settled(level, status);
        if (status != MachineStatus.WORKING && !working.get().isEmpty()) {
            working.set(ItemStack.EMPTY);
        }
        if (inputsEmpty()) {
            note(Text.EMPTY);
        }
    }

    /*
     * What came out is a used disk's or computer's with its files in the world's save again; and a job that wrote a
     * board's firmware is told the advancements as a flash.
     */
    @Override
    protected void madeThings(final int count, final long gameTime) {
        super.madeThings(count, gameTime);
        final int out = layout().laneOutput(0, 0);
        getInventory().setStackInSlot(out, Preinstalls.kept(getInventory().getStackInSlot(out)));
        if (lastJob != null && lastJob.firmware()) {
            JscEvents.awardOperator(this, JscEvents.FIRMWARE_FLASHED);
        }
    }

    /*
     * The first thing among {@code items} it can write onto, past any it refuses, as one saved with several in its
     * inputs holds; why it refuses the first, when it can write onto none. Worked out as a draft, whose files are kept
     * by the world only once what came out is first read: worked out for real, each disk of a full line came out as
     * the one planned first, and all of them shared its files.
     */
    private void workOut(final List<ItemStack> items) {
        final List<Integer> works = new ArrayList<>();
        final List<ItemStack> media = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) {
            final ItemStack item = items.get(i);
            if (Preinstalls.isMedium(item)) {
                media.add(item);
            } else if (takes.test(item)) {
                works.add(i);
            }
        }
        lastWork = Optional.empty();
        lastJob = null;
        lastRefusal = Text.EMPTY;
        for (final int at : works) {
            final Preinstalls.Job job = DiskFiles.drafting(() -> Preinstalls.prepare(items.get(at), media));
            if (job.done()) {
                lastRefusal = job.refusal();
                lastJob = job;
                lastShown = Preinstalls.shown(job.result());
                lastWork = Optional.of(new Processing(List.of(new Take(at, 1)), List.of(), List.of(job.result()),
                        List.of(), job.seconds(machine().seconds()) * TICKS_A_SECOND, 0));
                return;
            }
            if (lastRefusal.isEmpty()) {
                lastRefusal = job.refusal();
            }
        }
    }

    private boolean inputsEmpty() {
        for (int slot = 0; slot < INPUTS; slot++) {
            if (!getInventory().getStackInSlot(slot).isEmpty()) {
                return false;
            }
        }
        return true;
    }
}
