/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.vm.program.IProgramRuntime;
import dev.jstech.computers.vm.program.ProgramGlass;
import dev.jstech.computers.api.language.ILanguageProcess;
import dev.jstech.computers.api.language.IProgrammingLanguage;
import dev.jstech.core.text.Text;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * A program as a machine runs it: what every language gives a machine, what the machine keeps of every program (what it
 * wrote and the memory it may hold), and what the machine's program table asks of every program.
 *
 * <p>A program the machine runs from a listing is one of these already. One of any other language is wrapped once, when
 * it starts or comes back, in a runtime that holds the view its language was given and gives the table's answers for a
 * language that has none of them; after that, nothing asks what language a program is in.
 */
public interface IMachineRuntime extends ILanguageProcess, IProgramRuntime {

    @Override
    String name();

    /**
     * What the program has written, oldest kept line first, in English: what a program reading another's output reads,
     * and what goes into a file.
     */
    List<String> console();

    /**
     * The same lines as a terminal shows them: what the program printed as it printed it, and what its runtime said of
     * it as a sentence in the player's language.
     */
    List<Text> consoleText();

    /** How many lines it has written since it started, the ones no longer kept included. */
    long written();

    /**
     * What it has printed since its last line ended, which a terminal shows before what is typed while it waits for a
     * line; nothing for a runtime that only writes whole lines.
     */
    default String openLine() {
        return "";
    }

    /**
     * Hands the program a line a terminal already showed as it was typed, as the tty of a kernel a player wrote does:
     * read as any typed line, and not printed a second time. A runtime with no echo of its own reads it as any line.
     */
    default void offerShownInput(final String line) {
        offerInput(line);
    }

    /**
     * The keys the program reads one at a time and the glass it draws on by itself, or null for a runtime that only
     * prints lines and reads them.
     */
    @Nullable
    default ProgramGlass glass() {
        return null;
    }

    /**
     * Whether its turn ended in the middle of its work rather than with the program at rest, so that what it draws may
     * be half of a picture. A runtime that cannot tell never is.
     */
    default boolean midway() {
        return false;
    }

    /** Hands the program a key pressed at the terminal it is in front of, a letter by its own code. */
    default void offerKey(final int key) {
    }

    /** How many bytes it may hold at once. */
    long heapBytes();

    /**
     * Whether a debugger started it. Such a program belongs to its debugger: it is not written down with the world, and
     * a world brought back has it no more, as a program a debugger was holding does not outlive the debugger.
     */
    default boolean debugged() {
        return false;
    }

    /** The language that runs the program, or null for one the machine runs from a listing itself. */
    @Nullable
    default IProgrammingLanguage language() {
        return null;
    }

    /**
     * Lets the program say goodbye out of at most {@code budget} instructions, and says how many it used. A runtime
     * that cannot tell is charged the whole budget.
     */
    default int farewell(final int budget) {
        this.onStop(budget);
        return budget;
    }

    /**
     * Whether the program gave up its turn since it was last asked, answered true once: what a cooperative system waits
     * for before the next program runs. A runtime that cannot yield never does.
     */
    default boolean gaveUpTurn() {
        return false;
    }

    /**
     * Whether the program has ended for good without saying so, answered true once. A program of the machine's own
     * language tells the machine the moment it ends; one of another language cannot, so the tick asks when it finds
     * the program over.
     */
    default boolean endedUnannounced() {
        return false;
    }

    /**
     * The program has part of itself in swap, and runs at {@code percent} hundredths of its share for it
     * (computers/docs/design/hardware.md); 100 when none of it is. A runtime that is not paced ignores it.
     */
    default void slowedTo(final int percent) {
    }

    /**
     * How many dots it drew on its windows' canvases since this was last asked, which is what the machine's graphics
     * card is kept busy by. A runtime with no canvases draws none.
     */
    default long takeDrawn() {
        return 0L;
    }

    /** Whether something of it computes on the machine's graphics card now; a runtime that cannot has nothing there. */
    default boolean onCard() {
        return false;
    }

    /** Says what the machine's graphics card is worth to it in a tick, in instructions; 0 for none that computes. */
    default void cardWorth(final int instructions) {
    }

    /** Runs what it has on the card for at most {@code budget} of the card's instructions, and says how many it used. */
    default int stepCard(final int budget) {
        return 0;
    }
}
