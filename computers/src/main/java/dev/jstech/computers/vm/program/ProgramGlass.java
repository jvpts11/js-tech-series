/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.vm.program;

import dev.jstech.core.text.Text;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;

/**
 * What a program does at its terminal beyond printing lines and reading them (computers/docs/design/sigma.md): the
 * keys it reads one at a time, as they are pressed, and the glass it draws on by itself.
 *
 * <p>The glass is the program's from the first time it puts the cursor somewhere, chooses a colour or hides the
 * cursor. It begins with the last lines the program printed, so nothing jumps, and from then on what it prints is
 * written where the cursor is, in the colours it chose. When the program ends what was on it goes back among its
 * lines, as a screen stays on a terminal after the program that drew it.
 *
 * <p>Pure, and only of the program's own thread of work: the machine reads it between its turns.
 */
public final class ProgramGlass {

    private final Deque<Integer> keys = new ArrayDeque<>();
    /* The line being typed on the glass while the program reads one, which the glass shows as it is typed. */
    private final StringBuilder typing = new StringBuilder();
    private boolean readsKeys;
    /* The glass it draws on, or null while it only prints lines. */
    private SystemScreen screen;
    private boolean cursorShown = true;
    private long changes;

    /** The keys kept waiting for the program to read them; what is pressed past them is let go. */
    static final int MOST_KEYS = 32;
    /** The keys that are no letter, by the codes they come with. */
    public static final int ENTER = 257;
    public static final int BACKSPACE = 259;
    /** The first code that is a key and no letter: every letter's own code is under it, or past the last key's. */
    public static final int FIRST_KEY = 256;
    public static final int LAST_KEY = 511;

    /** Whether the program draws on its terminal's glass by itself. */
    public boolean drawing() {
        return this.screen != null;
    }

    /** The glass it draws on, or null while it only prints lines. */
    public SystemScreen screen() {
        return this.screen;
    }

    /** Whether the cursor shows on the glass. */
    public boolean cursorShown() {
        return this.cursorShown;
    }

    /** How many times anything of it changed, so whoever shows it knows when it has something to send. */
    public long changes() {
        return this.changes;
    }

    /** Whether the program reads the keyboard a key at a time, having asked for one, or draws the glass itself. */
    public boolean wantsKeys() {
        return this.readsKeys || this.screen != null;
    }

    /**
     * A key pressed at the terminal: a letter by its own code, or one of the other keys. While the program reads a
     * line on a glass of its own the key goes into the line; else it waits to be read as a key.
     *
     * @return the line typed, once Enter ended it, or null
     */
    String pressed(final int key, final boolean readingLine) {
        if (this.screen == null || !readingLine) {
            if (this.keys.size() < MOST_KEYS) {
                this.keys.addLast(key);
            }
            return null;
        }
        if (key == ENTER) {
            final String line = this.typing.toString();
            this.typing.setLength(0);
            this.screen.write("\n");
            this.changes++;
            return line;
        }
        if (key == BACKSPACE) {
            if (!this.typing.isEmpty()) {
                this.typing.setLength(this.typing.length() - 1);
                this.screen.backspace();
                this.changes++;
            }
        } else if ((key < FIRST_KEY || key > LAST_KEY) && this.typing.length() < SystemScreen.COLUMNS) {
            this.typing.append((char) key);
            this.screen.write(String.valueOf((char) key));
            this.changes++;
        }
        return null;
    }

    /** Whether a key was pressed that the program has not read yet. */
    boolean waiting() {
        return !this.keys.isEmpty();
    }

    /** The same as the program asks it; asking is what makes the terminal send them. */
    boolean hasKey() {
        this.readsKeys = true;
        return !this.keys.isEmpty();
    }

    /** The next key pressed, or 0 when none waits. */
    int takeKey() {
        this.readsKeys = true;
        final Integer key = this.keys.pollFirst();
        return key == null ? 0 : key;
    }

    /** Has the glass be the program's from now on, with the last of what it printed on it. */
    SystemScreen takeOver(final ProgramConsole console) {
        if (this.screen == null) {
            this.screen = new SystemScreen();
            final List<Text> lines = console.texts();
            for (final Text line : lines.subList(Math.max(0, lines.size() - SystemScreen.ROWS + 1), lines.size())) {
                this.screen.writeLine(line.english());
            }
            this.screen.write(console.open());
        }
        this.changes++;
        return this.screen;
    }

    /** Prints on the program's own glass, where the cursor is. */
    void print(final String text) {
        if (this.screen != null) {
            this.screen.write(text);
            this.changes++;
        }
    }

    /** Empties the program's own glass in the colours chosen. */
    void clear() {
        if (this.screen != null) {
            this.screen.clear();
            this.changes++;
        }
    }

    /** Shows the cursor on the glass, or hides it. */
    void showCursor(final boolean shown) {
        this.cursorShown = shown;
        this.changes++;
    }

    /**
     * The program is over: what is on its glass goes among its lines, the empty rows at its foot left out, and the
     * terminal is the shell's again.
     */
    void handBack(final ProgramConsole console) {
        if (this.screen == null) {
            return;
        }
        final List<String> rows = this.screen.rows();
        int last = rows.size();
        while (last > 0 && rows.get(last - 1).isBlank()) {
            last--;
        }
        console.clear();
        for (int row = 0; row < last; row++) {
            console.write(rows.get(row).stripTrailing());
        }
        this.screen = null;
        this.keys.clear();
        this.readsKeys = false;
        this.changes++;
    }

    /** All of it, to be put away with the program. */
    Shot shot() {
        final SystemScreen on = this.screen;
        return new Shot(this.readsKeys, List.copyOf(this.keys), on == null ? List.of() : on.rows(),
                on == null ? new int[0] : on.foregrounds(), on == null ? new int[0] : on.backgrounds(),
                on == null ? new int[0] : on.cursorAt(), on == null ? new int[0] : on.chosenColours(),
                this.cursorShown, this.typing.toString());
    }

    /** Puts back what {@link #shot} gave. */
    void restore(final Shot kept) {
        this.readsKeys = kept.readsKeys();
        this.keys.clear();
        this.keys.addAll(kept.keys());
        this.cursorShown = kept.cursorShown();
        this.typing.setLength(0);
        this.typing.append(kept.typing());
        this.screen = null;
        if (!kept.rows().isEmpty()) {
            this.screen = new SystemScreen();
            this.screen.chooseColours(kept.colours());
            this.screen.restore(kept.rows(), kept.foregrounds(), kept.backgrounds(), kept.cursor());
        }
        this.changes++;
    }

    /**
     * A program's keys and glass as they are saved: no rows while it only prints lines.
     *
     * @param readsKeys   whether it reads the keyboard a key at a time
     * @param keys        the keys that wait for it
     * @param rows        each row of the glass
     * @param foregrounds the colour of each character, row after row
     * @param backgrounds the colour behind each
     * @param cursor      the cursor's column and row
     * @param colours     the two colours what is written next is in
     * @param cursorShown whether the cursor shows
     * @param typing      what was typed so far of the line it reads
     */
    public record Shot(boolean readsKeys, List<Integer> keys, List<String> rows, int[] foregrounds,
                       int[] backgrounds, int[] cursor, int[] colours, boolean cursorShown, String typing) {

        /** A program that prints lines and reads lines, as most do. */
        public static final Shot NONE = new Shot(false, List.of(), List.of(), new int[0], new int[0], new int[0],
                new int[0], true, "");

        public Shot {
            keys = List.copyOf(keys);
            rows = List.copyOf(rows);
        }

        /** Whether there is anything of it to save. */
        public boolean empty() {
            return !this.readsKeys && this.keys.isEmpty() && this.rows.isEmpty();
        }

        @Override
        public boolean equals(final Object other) {
            return other instanceof Shot shot && this.readsKeys == shot.readsKeys && this.keys.equals(shot.keys)
                    && this.rows.equals(shot.rows) && Arrays.equals(this.foregrounds, shot.foregrounds)
                    && Arrays.equals(this.backgrounds, shot.backgrounds) && Arrays.equals(this.cursor, shot.cursor)
                    && Arrays.equals(this.colours, shot.colours) && this.cursorShown == shot.cursorShown
                    && this.typing.equals(shot.typing);
        }

        @Override
        public int hashCode() {
            return 31 * (31 * this.keys.hashCode() + this.rows.hashCode()) + Arrays.hashCode(this.foregrounds)
                    + this.typing.hashCode();
        }
    }
}
