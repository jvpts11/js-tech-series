/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.effect;

import dev.jstech.core.machine.WorkChannels;
import dev.jstech.core.multiblock.Orientation;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

/**
 * What one machine gives off as it goes through its work: each line of its model's file held in the world from when
 * its time comes until it is over, where the machine stands, turned as it was built, in the colours of what it works.
 * Told each tick where its work is; let go of with {@link #release}.
 */
@ApiStatus.Experimental
public final class StagedEffects {

    private final List<ModelEffects.Line> lines;
    private final Vec3 floor;
    private final Orientation standing;
    /* The holder of each line given off now, and the round of its stage it was begun in. */
    private final Object[] holders;
    private final int[] begunIn;
    /* The colour each line was begun in, or its own. */
    private final int[] colours;
    /* What was asked for at a moment of the work and is not over yet, and how many ticks it has been played for. */
    private final List<Passing> passing = new ArrayList<>();
    private int age;

    private static final int OWN = -1;
    private static final int GREY = 0x808080;
    private static final double TICKS_A_SECOND = 20;

    /**
     * @param effects  what its model gives off
     * @param floor    the middle of its terminal's floor
     * @param standing how the machine stands
     */
    public StagedEffects(final ModelEffects effects, final Vec3 floor, final Orientation standing) {
        this.lines = effects.lines();
        this.floor = Objects.requireNonNull(floor, "floor");
        this.standing = Objects.requireNonNull(standing, "standing");
        this.holders = new Object[this.lines.size()];
        this.begunIn = new int[this.lines.size()];
        this.colours = new int[this.lines.size()];
    }

    /**
     * Gives off what the work does {@code time} seconds into the stage named {@code stage}, and lets go of the rest.
     *
     * @param turn     a number that changes each time a stage begins and each round of a loop
     * @param channels what goes through the machine
     */
    public void play(final String stage, final double time, final int turn, final WorkChannels channels) {
        this.age++;
        this.passing.removeIf(each -> each.isOver(this.age));
        for (int i = 0; i < this.holders.length; i++) {
            final ModelEffects.Line line = this.lines.get(i);
            if (!line.plays(stage, time) || !line.mode().isEmpty() && !line.mode().equals(channels.mode())) {
                letGo(i);
                continue;
            }
            final int colour = line.tint().isEmpty() ? OWN : channels.colour(line.tint(), GREY);
            final boolean again = this.holders[i] != null && this.begunIn[i] != turn && bursts(line);
            if (this.holders[i] == null || again || this.colours[i] != colour) {
                begin(i, line, colour);
                this.begunIn[i] = turn;
            }
        }
    }

    /**
     * Gives off {@code cues} once, each when its delay is over and for as long as it lasts, at {@code at}, a point of
     * the machine as it stands facing north.
     */
    public void cue(final List<ModelEffects.Cue> cues, final Vec3 at) {
        final Vec3 there = place(at);
        for (final ModelEffects.Cue cue : cues) {
            this.passing.add(new Passing(new Object(), cue, there, turned(cue.way()), this.age));
        }
    }

    /** Lets go of everything it gives off: what is in the air lives out its life. */
    public void release() {
        this.passing.forEach(Passing::letGo);
        this.passing.clear();
        for (int i = 0; i < this.holders.length; i++) {
            letGo(i);
        }
    }

    /** Where a point of the machine as it stands facing north is in the world. */
    public Vec3 place(final Vec3 at) {
        return this.floor.add(turned(at));
    }

    /** Which way {@code way} of the machine as it stands facing north points in the world. */
    public Vec3 turned(final Vec3 way) {
        final double[] from = {way.x, way.y, way.z};
        return new Vec3(this.standing.xSign() * from[this.standing.xFrom()],
                this.standing.ySign() * from[this.standing.yFrom()],
                this.standing.zSign() * from[this.standing.zFrom()]);
    }

    private void begin(final int index, final ModelEffects.Line line, final int colour) {
        if (this.holders[index] == null) {
            this.holders[index] = new Object();
        }
        this.colours[index] = colour;
        final Vec3 at = place(line.at());
        final Vec3 way = turned(line.way());
        if (colour == OWN) {
            ClientEffects.hold(this.holders[index], line.effect(), () -> at, () -> way);
        } else {
            ClientEffects.hold(this.holders[index], line.effect(), () -> at, () -> way, colour);
        }
    }

    private void letGo(final int index) {
        final @Nullable Object holder = this.holders[index];
        if (holder != null) {
            ClientEffects.release(holder);
            this.holders[index] = null;
        }
    }

    /* Whether an effect has bursts, which one held gives once and not each round. */
    private static boolean bursts(final ModelEffects.Line line) {
        return EffectFiles.get(line.effect()).map(effect -> effect.emitters().stream().anyMatch(emitter ->
                !emitter.emission().bursts().isEmpty())).orElse(false);
    }

    /* One effect asked for at a moment: its holder, where, which way, and the age it was asked for at. */
    private record Passing(Object holder, ModelEffects.Cue cue, Vec3 at, Vec3 way, int born) {

        /* Goes on to {@code age}, begun when its delay is over; whether it has lasted what it does, and is let go. */
        private boolean isOver(final int age) {
            final int begins = (int) Math.round(this.cue.after() * TICKS_A_SECOND);
            final int ends = begins + Math.max(1, (int) Math.round(this.cue.lasts() * TICKS_A_SECOND));
            final int gone = age - this.born - 1;
            if (gone == begins) {
                ClientEffects.hold(this.holder, this.cue.effect(), () -> this.at, () -> this.way);
            }
            if (gone < ends) {
                return false;
            }
            letGo();
            return true;
        }

        private void letGo() {
            ClientEffects.release(this.holder);
        }
    }
}
