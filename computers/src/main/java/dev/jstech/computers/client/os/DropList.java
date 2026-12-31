/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import java.util.List;

/**
 * A list that a field of Mint's installer opens: each choice with a word on what it is for beside it, the ones that
 * cannot be picked now in grey with the reason, the one under the pointer or the arrow keys lit.
 */
final class DropList {

    private final float x;
    private final float y;
    private final float w;
    private final float notesAt;
    private final List<Choice> choices;
    /* The choice the arrow keys are on, -1 for none; the pointer lights another without moving it. */
    private int lit;

    private static final int ROW = 13;

    /**
     * @param notesAt how far in the words beside the choices begin
     * @param lit     the choice that is picked now, or -1
     */
    DropList(final float x, final float y, final float w, final float notesAt, final List<Choice> choices,
             final int lit) {
        this.x = x;
        this.y = y;
        this.w = w;
        this.notesAt = notesAt;
        this.choices = List.copyOf(choices);
        this.lit = lit;
    }

    /** One thing to pick: its name, the word beside it, whether it can be picked, and what picking it does. */
    record Choice(String name, String note, boolean open, Runnable pick) {
    }

    /** How tall a list of that many choices is. */
    static float tall(final int count) {
        return count * ROW + 2;
    }

    void draw(final ShellPen pen, final MintPartitionPage.Colours c) {
        final float tall = tall(this.choices.size());
        pen.rect(this.x + 2, this.y + 2, this.w, tall, c.shade());
        pen.rect(this.x, this.y, this.w, tall, c.field());
        pen.frame(this.x, this.y, this.w, tall, c.edge(), ShellPen.THIN);
        for (int i = 0; i < this.choices.size(); i++) {
            final Choice choice = this.choices.get(i);
            final float ry = this.y + 1 + i * ROW;
            final boolean on = choice.open()
                    && (pen.over(this.x, ry, this.w, ROW) || i == this.lit && !this.pointed(pen));
            if (on) {
                pen.rect(this.x + 1, ry, this.w - 2, ROW, c.chosen());
            }
            final int ink = !choice.open() ? c.off() : on ? c.chosenInk() : c.ink();
            pen.text(pen.cut(choice.name(), choice.note().isEmpty() ? this.w - 12 : this.notesAt - 8,
                    ShellPen.SMALL), this.x + 6, ry + 3.4F, ink, ShellPen.SMALL);
            pen.text(pen.cut(choice.note(), this.w - this.notesAt - 4, ShellPen.SMALL), this.x + this.notesAt,
                    ry + 3.4F, choice.open() ? c.dim() : c.off(), ShellPen.SMALL);
            // One that cannot be picked still takes the press, so the list stays and nothing under it is pressed.
            pen.hit("choice." + i, this.x, ry, this.w, ROW, () -> this.pick(choice));
        }
    }

    /** Moves the lit choice to the next one that can be picked that way. */
    void step(final int by) {
        int at = this.lit;
        for (int i = 0; i < this.choices.size(); i++) {
            at = Math.floorMod(at < 0 && by < 0 ? this.choices.size() - 1 : at + by, this.choices.size());
            if (this.choices.get(at).open()) {
                this.lit = at;
                return;
            }
        }
    }

    /** Picks the lit choice; false when none is. */
    boolean enter() {
        if (this.lit < 0 || this.lit >= this.choices.size()) {
            return false;
        }
        this.pick(this.choices.get(this.lit));
        return true;
    }

    private boolean pointed(final ShellPen pen) {
        return pen.over(this.x, this.y, this.w, tall(this.choices.size()));
    }

    private void pick(final Choice choice) {
        if (choice.open()) {
            choice.pick().run();
        }
    }
}
