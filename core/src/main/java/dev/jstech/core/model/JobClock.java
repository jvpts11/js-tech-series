/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.model;

import dev.jstech.core.model.WorkStages.Lengths;
import dev.jstech.core.model.WorkStages.Stage;
import java.util.List;
import java.util.Objects;
import org.jetbrains.annotations.ApiStatus;

/**
 * Where a machine is in a job told from end to end, one thing brought in, worked on and taken away, by how much of the
 * job is done: its start brings it, its working loop goes round as many whole times as fit while it is worked on, and
 * its finish takes it away, so the animation begins and ends with the job however long it is. What counts how far the
 * work has come goes by once over it all instead, and may be told where each of its parts ends, so it shows each
 * part as that part is done. Pure.
 *
 * @param lengths the lengths of the machine's stages, as its model has them
 * @param seconds how long the job takes
 * @param parts   the parts the work is in, in order, none for a work of one
 */
@ApiStatus.Experimental
public record JobClock(Lengths lengths, double seconds, List<Part> parts) {

    /* A job of at least this many starts and finishes plays them as they are; a shorter one plays them faster. */
    private static final double ROOM = 4.0;

    public JobClock {
        Objects.requireNonNull(lengths, "lengths");
        if (!(seconds > 0)) {
            throw new IllegalArgumentException("a job takes some time: " + seconds);
        }
        parts = List.copyOf(parts);
    }

    /** Where it is with {@code done} of the job done, from 0 to 1. */
    public Moment at(final double done) {
        final double into = Math.clamp(done, 0.0, 1.0) * this.seconds;
        final double bringing = edge(this.lengths.start());
        final double taking = edge(this.lengths.finish());
        final double work = this.seconds - bringing - taking;
        if (into < bringing) {
            final double time = into / bringing * this.lengths.start();
            return new Moment(Stage.START, time, time, time, 0);
        }
        if (into >= bringing + work) {
            final double time = taking <= 0 ? 0 : (into - bringing - work) / taking * this.lengths.finish();
            return new Moment(Stage.FINISH, time, time, time, 1);
        }
        final double worked = work <= 0 ? 0 : (into - bringing) / work;
        final double round = this.lengths.working();
        final double rounds = Math.max(1, Math.round(work / round));
        final double time = worked * rounds * round % round;
        for (final Part part : this.parts) {
            if (worked < part.until()) {
                final double share = (worked - part.from()) / Math.max(part.until() - part.from(), Double.MIN_NORMAL);
                final double span = part.ends() - part.begins();
                // What goes round shows only the frames of the part it is in, over and over.
                return new Moment(Stage.WORKING, time, part.begins() + share * span,
                        part.begins() + (span <= 0 ? 0 : worked * rounds * round % span), worked);
            }
        }
        return new Moment(Stage.WORKING, time, worked * round, time, worked);
    }

    /* How long a start or a finish of {@code length} seconds lasts in this job. */
    private double edge(final double length) {
        return Math.min(length, this.seconds / ROOM);
    }

    /**
     * One part of a job's work.
     *
     * @param begins the second of the working animation it begins at
     * @param ends   the second it ends at
     * @param from   how much of the work is done as it begins, from 0 to 1
     * @param until  how much is done as it ends
     */
    public record Part(double begins, double ends, double from, double until) {
    }

    /**
     * A moment of a job.
     *
     * @param stage  the stage its model is in
     * @param time   how far into it, in seconds of the stage's own, going round in the working one
     * @param once   the same for what goes by once over the whole work
     * @param within the same for what goes round within the part of the work the job is in
     * @param worked how much of the work itself is done, the bringing and the taking aside, from 0 to 1
     */
    public record Moment(Stage stage, double time, double once, double within, double worked) {
    }
}
