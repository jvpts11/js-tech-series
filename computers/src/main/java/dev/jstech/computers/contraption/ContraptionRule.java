/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.contraption;

import dev.jstech.core.id.IStableName;
import dev.jstech.core.id.StableNames;
import java.util.List;
import java.util.Map;

/**
 * What a contraption does by itself: when one thing about it is so, others are set. It acts once, as the thing comes
 * to be so, and again only after it has stopped being so.
 *
 * @param subject what is looked at: one of the readings below, or something aboard by its id
 * @param acts    what is set, in order
 */
public record ContraptionRule(String subject, Is test, int value, List<Act> acts, boolean on) {

    /** The readings a rule can look at besides the things aboard. */
    public static final String HEIGHT = "height";
    public static final String SPEED = "speed";
    public static final String STRESS = "stress";
    public static final String LOAD = "load";
    public static final List<String> READINGS = List.of(HEIGHT, SPEED, STRESS, LOAD);
    /** The most rules one contraption keeps, and the most each sets. */
    public static final int MOST = 32;
    public static final int MOST_ACTS = 8;

    /** How a reading is compared. */
    public enum Is implements IStableName {
        UNDER("under"),
        OVER("over"),
        EXACTLY("is");

        private final String name;
        private static final StableNames<Is> NAMES = StableNames.of(Is.class);

        Is(final String name) {
            this.name = name;
        }

        @Override
        public String serializedName() {
            return this.name;
        }

        /** The one saved or sent under {@code name}, or the first for a name none has. */
        public static Is named(final String name) {
            return NAMES.byName(name, UNDER);
        }
    }

    /** Something aboard set to a value. */
    public record Act(String thing, int value) {
    }

    public ContraptionRule {
        acts = List.copyOf(acts.subList(0, Math.min(MOST_ACTS, acts.size())));
    }

    /** Whether what it looks at is so now; never for something that is not aboard any more. */
    public boolean holds(final Map<String, Integer> readings) {
        final Integer now = readings.get(this.subject);
        return now != null && switch (this.test) {
            case UNDER -> now < this.value;
            case OVER -> now > this.value;
            case EXACTLY -> now == this.value;
        };
    }

    public ContraptionRule turned(final boolean now) {
        return new ContraptionRule(this.subject, this.test, this.value, this.acts, now);
    }

    /** The same rule for a thing aboard that goes by another id now, as one renamed does. */
    public ContraptionRule renamed(final String was, final String now) {
        return new ContraptionRule(this.subject.equals(was) ? now : this.subject, this.test, this.value,
                this.acts.stream().map(act -> act.thing().equals(was) ? new Act(now, act.value()) : act).toList(),
                this.on);
    }
}
