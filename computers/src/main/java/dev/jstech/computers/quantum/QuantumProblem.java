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

/**
 * A problem handed to a quantum processor (computers/docs/design/quantum.md): what it is of, how many choices it
 * weighs at once, and the logical qubits and the gates that takes of the processor. Each choice is a qubit, and the
 * choices that exclude each other have to be kept apart, which takes four more for every five pairs of them; the
 * gates grow with the square of the qubits, each being turned against every other. The key of a wallet's 256-bit
 * curve is no choice: Shor's algorithm finds it on the 2,330 logical qubits it is reckoned to take, whatever the key.
 *
 * @param kind    what is being chosen
 * @param choices the choices it weighs
 */
public record QuantumProblem(Kind kind, int choices) {

    /** The fewest choices worth a quantum processor: a planner weighs fewer than these by itself. */
    public static final int FEWEST_CHOICES = 5;
    /* The extra qubits that keep apart the choices that exclude each other: so many for so many pairs. */
    private static final long EXTRA_QUBITS = 4L;
    private static final long EXTRA_PAIRS = 5L;
    /* The gates a qubit takes against each other one. */
    private static final long GATES_A_PAIR = 250L;
    /* Past so many qubits the gates are no number a processor has, nor one a long holds. */
    private static final long MOST_QUBITS = 100_000_000L;
    /* How long a problem holds the processor: this many ticks, and so many more for every tenfold of its gates. */
    private static final int LEAST_TICKS = 40;
    private static final int TICKS_A_TENFOLD = 20;
    private static final double SMALLEST_GATES = 10_000.0;
    /* What finding a 256-bit curve's key takes, and how long it would hold a processor that spent its whole budget. */
    private static final long KEY_QUBITS = 2_330L;
    private static final long KEY_GATES = 2_500_000_000L;
    private static final double KEY_TICKS = 14_400.0;

    public QuantumProblem {
        choices = Math.max(0, choices);
    }

    /** What a problem chooses. */
    public enum Kind implements IStableId {
        /** Which recipe makes each thing a craft goes through. */
        CRAFT_PLAN(1, "craft-plan"),
        /** Which server each raw material of a craft is drawn from. */
        ROUTES(2, "bus-routes"),
        /** The order the Mainframe's waiting Operations are run in. */
        SCHEDULE(3, "schedule"),
        /** The key a wallet signs with, from its public key. */
        WALLET_KEY(4, "ecc-256-key");

        private static final StableIds<Kind> IDS = StableIds.of(Kind.class);

        private final int id;
        private final String word;

        Kind(final int id, final String word) {
            this.id = id;
            this.word = word;
        }

        /** What the log calls it, the same in every language as the kinds of Operation are. */
        public String word() {
            return word;
        }

        /** The kind whose id is {@code id}; a craft's plan for a number none has. */
        public static Kind byId(final int id) {
            return IDS.byId(id, CRAFT_PLAN);
        }

        @Override
        public int id() {
            return id;
        }
    }

    /** The search for one wallet's key. */
    public static QuantumProblem walletKey() {
        return new QuantumProblem(Kind.WALLET_KEY, 1);
    }

    /** The logical qubits it takes. */
    public long qubits() {
        if (kind == Kind.WALLET_KEY) {
            return KEY_QUBITS;
        }
        final long pairs = (long) choices * Math.max(0, choices - 1) / 2L;
        return choices + pairs / EXTRA_PAIRS * EXTRA_QUBITS + pairs % EXTRA_PAIRS * EXTRA_QUBITS / EXTRA_PAIRS;
    }

    /** The gates it runs. */
    public long gates() {
        if (kind == Kind.WALLET_KEY) {
            return KEY_GATES;
        }
        final long qubits = qubits();
        return qubits > MOST_QUBITS ? Long.MAX_VALUE : qubits * qubits * GATES_A_PAIR;
    }

    /**
     * How many ticks a processor of {@code gateBudget} is on it: seconds for a choice, on any of them; minutes for a
     * wallet's key, the fewer the more gates the processor runs.
     */
    public int ticks(final long gateBudget) {
        if (kind == Kind.WALLET_KEY) {
            return Math.max(LEAST_TICKS, (int) Math.round(KEY_TICKS * KEY_GATES / Math.max(KEY_GATES, gateBudget)));
        }
        final double tenfolds = Math.log10(Math.max(1.0, gates() / SMALLEST_GATES));
        return LEAST_TICKS + (int) Math.round(TICKS_A_TENFOLD * tenfolds);
    }

    /** Whether it takes minutes, so the problems of seconds go ahead of it. */
    public boolean givesWay() {
        return kind == Kind.WALLET_KEY;
    }

    /** Whether it is big enough to be worth one. */
    public boolean worthIt() {
        return choices >= FEWEST_CHOICES;
    }

    /** Whether a processor of so many logical qubits and gates can take it. */
    public boolean fits(final int logicalQubits, final long gateBudget) {
        return qubits() <= logicalQubits && gates() <= gateBudget;
    }
}
