/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.vm.program;

/**
 * A function a program runs on its machine's graphics card (computers/docs/design/sigma.md): the same few lines over
 * many cells, a call for each with the cell's number. It is a thread like the others, but it is given the card's
 * instructions and none of the processor's, and it may only compute: what the machine, the network or the screen
 * answers is out of a card's reach.
 */
final class CardWork {

    final Values.DelegateValue work;
    final int cells;
    /** The cell the next call is for. */
    int next;

    CardWork(final Values.DelegateValue work, final int cells, final int next) {
        this.work = work;
        this.cells = cells;
        this.next = next;
    }

    /** Whether there is a cell nobody computed yet. */
    boolean more() {
        return this.next < this.cells;
    }
}
