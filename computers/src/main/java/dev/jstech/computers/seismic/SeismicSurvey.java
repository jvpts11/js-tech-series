/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.seismic;

import java.util.List;

/**
 * A survey a Seismic Survey Station recorded, as its file on the network keeps it: its number, the station that
 * recorded it (by the name the station goes by), the area (its north-west corner and its side), the highest ground it
 * started from, when it was recorded, the kinds of ore it found and their blocks, and how far the supercomputer
 * has imaged it, from nothing to whole, with the job, the machine and the nodes that image it.
 *
 * @param day    the day time it was recorded at, in ticks: its day and its hour
 * @param kinds  the ores found, by block id; a cell's kind is its place in this list
 * @param cells  the ore blocks, packed by {@link OreCells}
 * @param imaged how much of it is imaged, from 0 to 1, top down: what lies below {@link #reached()} is not known yet
 */
public record SeismicSurvey(int id, String station, int x0, int z0, int side, int top, long day, List<String> kinds,
                            List<Long> cells, double imaged, int job, String machine, int nodes) {

    /* A game day in ticks. */
    private static final long DAY = 24_000L;

    public SeismicSurvey {
        kinds = List.copyOf(kinds);
        cells = List.copyOf(cells);
        imaged = Math.max(0.0, Math.min(1.0, imaged));
    }

    /** The day it was recorded on, as the game counts them from day 1. */
    public long dayNumber() {
        return Math.floorDiv(day, DAY) + 1;
    }

    /** How many layers the survey goes down through, from its top to the bottom of the world. */
    public int layers() {
        return Math.max(1, top - OreCells.BOTTOM + 1);
    }

    /** The lowest layer imaged so far: everything above it is known; the top when imaging has not begun. */
    public int reached() {
        return top - (int) Math.floor(imaged * (layers() - 1));
    }

    /** The file name the network keeps it by: the station's name, its number. */
    public String fileName() {
        return station.replace(' ', '_') + "_" + id + ".sgy";
    }

    /** This survey imaged to {@code share}, on job {@code onJob} of {@code onMachine}'s {@code onNodes} nodes. */
    public SeismicSurvey imagedTo(final double share, final int onJob, final String onMachine, final int onNodes) {
        return new SeismicSurvey(id, station, x0, z0, side, top, day, kinds, cells, share, onJob, onMachine, onNodes);
    }
}
