/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.quantum;

import dev.jstech.core.id.IStableId;
import dev.jstech.core.id.StableIds;
import java.util.ArrayList;
import java.util.List;

/**
 * A problem in a quantum computer's queue, as its console shows it.
 *
 * @param problem the problem
 * @param state   where it stands
 * @param percent how far it is, while it runs
 */
public record QuantumJob(QuantumProblem problem, State state, int percent) {

    /** How many of its queue a console shows. */
    public static final int SHOWN = 3;
    private static final String ROW = ";";
    private static final String CELL = ",";
    private static final int CELLS = 4;

    /** Where a problem stands. */
    public enum State implements IStableId {
        QUEUED(0),
        RUNNING(1),
        /** The computer is not cold and calibrated, so nothing moves. */
        HELD(2);

        private static final StableIds<State> IDS = StableIds.of(State.class);

        private final int id;

        State(final int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }
    }

    /** {@code jobs} as one string, to be sent to whoever looks. */
    public static String written(final List<QuantumJob> jobs) {
        final StringBuilder out = new StringBuilder();
        for (final QuantumJob job : jobs) {
            out.append(job.problem().kind().id()).append(CELL).append(job.problem().choices()).append(CELL)
                    .append(job.state().id()).append(CELL).append(job.percent()).append(ROW);
        }
        return out.toString();
    }

    /** The jobs {@code written} says; a row that does not read is left out. */
    public static List<QuantumJob> read(final String written) {
        final List<QuantumJob> out = new ArrayList<>();
        for (final String row : written.split(ROW)) {
            final String[] cells = row.split(CELL, -1);
            if (cells.length != CELLS) {
                continue;
            }
            try {
                out.add(new QuantumJob(new QuantumProblem(QuantumProblem.Kind.byId(Integer.parseInt(cells[0])),
                        Integer.parseInt(cells[1])), State.IDS.byId(Integer.parseInt(cells[2]), State.QUEUED),
                        Integer.parseInt(cells[3])));
            } catch (final NumberFormatException notANumber) {
                continue;
            }
        }
        return out;
    }
}
