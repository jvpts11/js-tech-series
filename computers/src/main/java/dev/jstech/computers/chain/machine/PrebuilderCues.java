/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.chain.machine;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * The moments of the Prebuilder's work that are heard, or seen to spark (computers/docs/design/survival.md), each met
 * as its drawn work reaches it: the press as the lift brings the empty case up, and again as the built computer goes;
 * an arm as it sets off for a part, and again as it takes it; and the part clicking into its seat. Pure, so it is
 * tested without the game.
 *
 * @param cues the moments of the job, in the order they are met
 */
public record PrebuilderCues(List<Cue> cues) {

    /** When the press is heard as the lift brings the case up: the job's start. */
    public static final float START = 0;
    /* A moment before any job's start, where a job not yet heard stands. */
    private static final float BEFORE = -1;
    /* The trip of a moment of no trip. */
    private static final int NO_TRIP = -1;

    public PrebuilderCues {
        cues = cues.stream().sorted(Comparator.comparingDouble(Cue::at)).toList();
    }

    /**
     * The moments of a job whose trips start at {@code starts}, each {@code each} long, its part taken at the share
     * {@code taken} of a trip and set in its seat at the share {@code seated}, the built computer going at
     * {@code goesAt}.
     */
    public static PrebuilderCues of(final float[] starts, final float each, final float taken, final float seated,
                                    final float goesAt) {
        final List<Cue> cues = new ArrayList<>();
        cues.add(new Cue(START, Moment.BROUGHT_IN, NO_TRIP));
        for (int trip = 0; trip < starts.length; trip++) {
            cues.add(new Cue(starts[trip], Moment.SETS_OFF, trip));
            cues.add(new Cue(starts[trip] + taken * each, Moment.TAKEN, trip));
            cues.add(new Cue(starts[trip] + seated * each, Moment.SEATED, trip));
        }
        cues.add(new Cue(goesAt, Moment.TAKEN_AWAY, NO_TRIP));
        return new PrebuilderCues(cues);
    }

    /**
     * What is met going from {@code from} to {@code to}, {@code from} itself left out: a moment behind {@code from} is
     * a new job, met from its start, and {@link #notYet()} is before any job's start.
     */
    public List<Cue> crossed(final float from, final float to) {
        final float since = to < from ? BEFORE : from;
        return cues.stream().filter(cue -> cue.at() > since && cue.at() <= to).toList();
    }

    /** Where a Prebuilder not yet met at work stands: before any job's start. */
    public static float notYet() {
        return BEFORE;
    }

    /** What happens at a moment. */
    public enum Moment {
        /** The lift's press brings the case up. */
        BROUGHT_IN(Sound.PRESS),
        /** An arm sets off for a part. */
        SETS_OFF(Sound.ARM),
        /** The arm takes the part and carries it over. */
        TAKEN(Sound.ARM),
        /** The part goes into its seat. */
        SEATED(Sound.PART),
        /** The press lets the computer down. */
        TAKEN_AWAY(Sound.PRESS);

        private final Sound sound;

        Moment(final Sound sound) {
            this.sound = sound;
        }

        /** What is heard of it. */
        public Sound sound() {
            return sound;
        }
    }

    /** What is heard. */
    public enum Sound {
        /** The lift's press, bringing the case up or letting the computer down. */
        PRESS,
        /** An arm on the move. */
        ARM,
        /** A part going into its seat. */
        PART
    }

    /**
     * Something that happens, and when.
     *
     * @param at     when
     * @param moment what
     * @param trip   the trip of the arms it is of, counted from 0; negative for one of none
     */
    public record Cue(float at, Moment moment, int trip) {
    }
}
