/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.nix;

import java.util.ArrayList;
import java.util.List;

/**
 * What has to be got together before a machine is what its configuration says: what comes from the Mirror or off the
 * installation's disc, and what is made on the machine itself. It is worked at several at a time and in order, so how
 * far each has got follows from how far the whole has.
 */
public final class NixWork {

    private final List<Thing> things;
    private final double[] from;
    private final double[] until;

    /** How many are worked at side by side. */
    private static final int AT_ONCE = 3;

    public NixWork(final List<Thing> things) {
        this.things = List.copyOf(things);
        this.from = new double[things.size()];
        this.until = new double[things.size()];
        this.spread();
    }

    /** Where something comes from. */
    public enum Source {
        DISC, MIRROR, HERE
    }

    /** One thing: its name with its version, how big it is, and where it comes from. */
    public record Thing(String name, double sizeMb, Source source) {
    }

    public List<Thing> things() {
        return this.things;
    }

    public boolean isEmpty() {
        return this.things.isEmpty();
    }

    /** How many come from elsewhere. */
    public int fetched() {
        return (int) this.things.stream().filter(thing -> thing.source() != Source.HERE).count();
    }

    /** And how many are made here. */
    public int built() {
        return this.things.size() - this.fetched();
    }

    /** How much there is to bring from the Mirror, or off the disc. */
    public double sizeMb(final Source source) {
        return this.things.stream().filter(thing -> thing.source() == source).mapToDouble(Thing::sizeMb).sum();
    }

    /** How far that thing is, from 0 to 1, with the whole that far. */
    double done(final int thing, final double whole) {
        if (whole >= 1.0) {
            return 1.0;
        }
        final double length = this.until[thing] - this.from[thing];
        return length <= 0.0 ? whole >= this.until[thing] ? 1.0 : 0.0
                : Math.clamp((whole - this.from[thing]) / length, 0.0, 1.0);
    }

    /* Each begins once one of those being worked at is done, and takes as long as it is big. */
    private void spread() {
        final List<Double> free = new ArrayList<>();
        for (int i = 0; i < AT_ONCE; i++) {
            free.add(0.0);
        }
        double end = 0.0;
        for (int i = 0; i < this.things.size(); i++) {
            int next = 0;
            for (int one = 1; one < free.size(); one++) {
                next = free.get(one) < free.get(next) ? one : next;
            }
            this.from[i] = free.get(next);
            // A small file takes its moment too, or it would never be seen.
            this.until[i] = this.from[i] + Math.max(4.0, this.things.get(i).sizeMb());
            free.set(next, this.until[i]);
            end = Math.max(end, this.until[i]);
        }
        for (int i = 0; i < this.things.size(); i++) {
            this.from[i] /= Math.max(1.0, end);
            this.until[i] /= Math.max(1.0, end);
        }
    }
}
