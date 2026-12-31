/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.vm.program;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The windows a process has open on its machine's desktop, and the numbers its windows and widgets are known by.
 *
 * <p>A window is the program's own object, so what it shows is written down and brought back with the program; this
 * is the list of the ones that are open, which is what the machine draws, in the order the program opened them. Every
 * change to a window or a widget, the program's or a player's, goes through the one {@link UiMutator} kept here, which
 * sees these windows as they are.
 */
@TextHolder
final class ProgramWindows {

    /** The most windows one program may have open at a time. */
    static final int MOST_WINDOWS = 8;

    private static final TextKey TOO_MANY_WINDOWS = TextKey.of("jsc.vm.program_windows.too_many_windows",
            "a program may have %s windows open at once");

    private final List<Values.Obj> open = new ArrayList<>();
    /** The numbers the next window and the next widget get, so an event can name what it happened to. */
    private long nextWindow = 1;
    private long nextWidget = 1;
    /** Set when a person shut the last window: the program ends once it has heard about it. */
    private boolean endWithWindows;
    /** The one door every change to a window or a widget goes through. */
    private final UiMutator mutator;

    ProgramWindows(final Heap heap) {
        this.mutator = new UiMutator(heap, Collections.unmodifiableList(this.open));
    }

    /** The one door every change to a window or a widget goes through, whether the program or a player makes it. */
    UiMutator mutator() {
        return this.mutator;
    }

    /** Puts a window on the desktop under the next number; one already open stays as it is. */
    void open(final Values.Obj window, final int line) {
        if (Boolean.TRUE.equals(window.get(UiWidgets.OPEN))) {
            return;
        }
        if (this.open.size() >= MOST_WINDOWS) {
            throw new Halt(Halt.Reason.OUT_OF_RANGE, line, TOO_MANY_WINDOWS.with(MOST_WINDOWS));
        }
        window.set(UiWidgets.ID, this.nextWindow++);
        window.set(UiWidgets.OPEN, Boolean.TRUE);
        UiWidgets.touch(window);
        this.open.add(window);
    }

    /** Takes a window off the desktop; closing one that is not open is nothing at all. */
    void close(final Values.Obj window) {
        window.set(UiWidgets.OPEN, Boolean.FALSE);
        UiWidgets.touch(window);
        this.open.remove(window);
    }

    /**
     * A program says the picture in that widget is whole: the windows showing it can be shown as they stand, whatever
     * else of the program is in the middle of its work.
     */
    void presented(final Values.Obj picture) {
        for (final Values.Obj window : this.open) {
            if (UiWidgets.shows(window, picture)) {
                window.set(UiWidgets.WHOLE, window.get(UiWidgets.REVISION));
            }
        }
    }

    /** The windows open, in the order they were opened. */
    List<Values.Obj> all() {
        return new ArrayList<>(this.open);
    }

    /** The open window of that number, or null when there is none. */
    Values.Obj of(final long id) {
        for (final Values.Obj window : this.open) {
            if (Numbers.toLong(window.get(UiWidgets.ID)) == id) {
                return window;
            }
        }
        return null;
    }

    /** Whether no window is open. */
    boolean isEmpty() {
        return this.open.isEmpty();
    }

    /** The number the next widget the program makes is known by. */
    long nextWidgetId() {
        return this.nextWidget++;
    }

    /** A person shut a window: when it was the last one, the program ends once it has heard about it. */
    void closedByPerson() {
        this.endWithWindows = this.open.isEmpty();
    }

    /**
     * Whether the program ends now, because a person shut its last window and nothing is open again; saying yes is
     * the end of it.
     */
    boolean endsNow() {
        // Asked once the program has heard of it: one that opened another window by then carries on, and is over it.
        final boolean ends = this.endWithWindows && this.open.isEmpty();
        this.endWithWindows = false;
        return ends;
    }

    /** Whether a person shut the last window and the program has still to hear about it, for the save. */
    boolean endWithWindows() {
        return this.endWithWindows;
    }

    /** Puts back whether a person had shut the last window when the program was saved. */
    void restoreEnding(final boolean endWithWindows) {
        this.endWithWindows = endWithWindows;
    }

    /** The open windows, for the save. */
    List<Object> held() {
        return new ArrayList<>(this.open);
    }

    /** The number the next window opened gets. */
    long nextWindow() {
        return this.nextWindow;
    }

    /** The number the next widget made gets. */
    long nextWidget() {
        return this.nextWidget;
    }

    /** Puts back a window that was open when the program was saved. */
    void restoreOpen(final Values.Obj window) {
        this.open.add(window);
    }

    /** Carries on numbering from what a save wrote down; no number is ever below one. */
    void startFrom(final long nextWindow, final long nextWidget) {
        this.nextWindow = Math.max(1, nextWindow);
        this.nextWidget = Math.max(1, nextWidget);
    }
}
