/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.text;

import org.jetbrains.annotations.ApiStatus;

/**
 * One change to a text: the letters from {@code from} up to {@code to} taken out and {@code added} put in their place.
 * It is what goes over the wire while somebody types in a text others are looking at, instead of the whole of it, and
 * what lets two people write in one text at once: a change made against a text somebody else changed meanwhile is
 * carried over that change ({@link #after}), so neither loses what they wrote.
 *
 * @param from  the first letter taken out, counted from nought
 * @param to    the letter after the last one taken out
 * @param added what stands there now
 */
@ApiStatus.Experimental
public record TextPatch(int from, int to, String added) {

    public TextPatch {
        from = Math.max(0, from);
        to = Math.max(from, to);
        added = added == null ? "" : added;
    }

    /** The smallest change that makes {@code after} of {@code before}. */
    public static TextPatch between(final String before, final String after) {
        final int most = Math.min(before.length(), after.length());
        int head = 0;
        while (head < most && before.charAt(head) == after.charAt(head)) {
            head++;
        }
        int tail = 0;
        while (tail < most - head
                && before.charAt(before.length() - 1 - tail) == after.charAt(after.length() - 1 - tail)) {
            tail++;
        }
        return new TextPatch(head, before.length() - tail, after.substring(head, after.length() - tail));
    }

    /** The change that puts {@code after} in the place of all of {@code before}, for a value that is one thing. */
    public static TextPatch whole(final String before, final String after) {
        return new TextPatch(0, before.length(), after);
    }

    /** Whether it changes nothing. */
    public boolean nothing() {
        return this.from == this.to && this.added.isEmpty();
    }

    /** {@code text} with the change made. */
    public String applyTo(final String text) {
        final int start = Math.min(this.from, text.length());
        final int end = Math.min(Math.max(start, this.to), text.length());
        return text.substring(0, start) + this.added + text.substring(end);
    }

    /** Where a caret that stood at {@code caret} stands once the change is made, beside the letters it stood beside. */
    public int carry(final int caret) {
        if (caret <= this.from) {
            return caret;
        }
        return caret >= this.to ? caret + this.grows() : this.from + this.added.length();
    }

    /**
     * This change, made against the same text as {@code first}, as it is to be made once {@code first} has been: moved
     * with the letters it was made at, taking out only what is still there. Where both write at the same spot this one
     * goes after, and where it takes out all that {@code first} touched it stands instead of it.
     */
    public TextPatch after(final TextPatch first) {
        final boolean sameSpot = this.from == this.to && first.from == first.to && this.from == first.from;
        if (this.to <= first.from && !sameSpot) {
            return this;
        }
        if (this.from >= first.to) {
            return new TextPatch(this.from + first.grows(), this.to + first.grows(), this.added);
        }
        final int written = first.from + first.added.length();
        if (this.from <= first.from) {
            return this.to >= first.to ? new TextPatch(this.from, this.to + first.grows(), this.added)
                    : new TextPatch(this.from, first.from, this.added);
        }
        return new TextPatch(written, this.to >= first.to ? this.to + first.grows() : written, this.added);
    }

    /* How many letters longer the text is once the change is made. */
    private int grows() {
        return this.added.length() - (this.to - this.from);
    }
}
