/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.program.AtTerminal;
import dev.jstech.computers.program.LineRun;
import dev.jstech.computers.program.cli.CliLine;
import dev.jstech.computers.vm.program.ProgramEntry;
import dev.jstech.computers.vm.program.ProgramTable;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntPredicate;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import org.jetbrains.annotations.Nullable;

/**
 * A machine's terminals as its programs see them: which program is in front of each, what that program printed that
 * the terminal has not shown yet, and where a typed line goes. What is asked is asked of the terminal being spoken for
 * ({@link AtTerminal}).
 *
 * <p>A terminal has one prompt, so it has at most one program in front of it. That program keeps its place in the
 * list after it returns, because what it printed last is not read until the terminal has had its turn; every other
 * finished program is cleared away as soon as it is done.
 */
final class TerminalFocus {

    private final ProgramTable<IMachineRuntime> table;
    private final IntPredicate stopper;
    /* What stands in front of each terminal with a program there, by the terminal's number. */
    private final Map<Integer, Front> fronts = new LinkedHashMap<>();

    private static final String HELD = "held";
    private static final String SHOWN = "shown";
    private static final String WINDOWS = "windows";
    private static final String TERMINAL = "terminal";

    /**
     * @param table   the machine's programs
     * @param stopper how the machine stops one of them, farewell included
     */
    TerminalFocus(final ProgramTable<IMachineRuntime> table, final IntPredicate stopper) {
        this.table = table;
        this.stopper = stopper;
    }

    /** The program the terminal is holding, or 0. */
    int held() {
        final Front front = this.fronts.get(AtTerminal.now());
        return front == null ? 0 : front.program;
    }

    /** The terminals with a program in front of them. */
    List<Integer> terminals() {
        return this.fronts.isEmpty() ? List.of() : new ArrayList<>(this.fronts.keySet());
    }

    /** The terminals holding the program of that number, which is one at the most. */
    List<Integer> holding(final int id) {
        final List<Integer> out = new ArrayList<>(1);
        this.fronts.forEach((terminal, front) -> {
            if (front.program == id) {
                out.add(terminal);
            }
        });
        return out;
    }

    /** Whether any terminal is holding the program of that number. */
    boolean holds(final int id) {
        for (final Front front : this.fronts.values()) {
            if (front.program == id) {
                return true;
            }
        }
        return false;
    }

    /** Says the terminal is now waiting on that program. */
    void hold(final int id) {
        final ProgramEntry<IMachineRuntime> before = this.table.byId(this.held());
        if (before != null && before.id() != id && !before.process().isService()) {
            /*
             * The terminal is one, and a program that loses it can never read from it again: what is
             * typed goes to the program in front. Left alone it would wait for ever at no cost and some
             * memory, listed as running, so it is stopped the moment the terminal moves on.
             */
            this.stopper.test(before.id());
        }
        this.fronts.put(AtTerminal.now(), new Front(id));
    }

    /** Hands a line typed at the terminal to the program it is holding; false when it holds none. */
    boolean offerInput(final String line) {
        final ProgramEntry<IMachineRuntime> one = this.table.byId(this.held());
        if (one == null) {
            return false;
        }
        one.process().offerInput(line);
        return true;
    }

    /** Hands a key pressed at the terminal to the program it is holding, when it holds one. */
    void offerKey(final int key) {
        final ProgramEntry<IMachineRuntime> one = this.table.byId(this.held());
        if (one != null) {
            one.process().offerKey(key);
        }
    }

    /** Lets the terminal go, clearing the program away if it had already finished. */
    void release() {
        final Front front = this.fronts.remove(AtTerminal.now());
        final ProgramEntry<IMachineRuntime> one = front == null ? null : this.table.byId(front.program);
        if (one != null && !MachinePrograms.running(one.process())) {
            this.table.remove(one.id());
        }
    }

    /** The prompt that comes back when the program in front returns, or null when no shell gave one. */
    @Nullable
    CliLine prompt() {
        final Front front = this.fronts.get(AtTerminal.now());
        return front == null ? null : front.prompt;
    }

    /** The shell that started the program in front gives the prompt that comes back when it returns. */
    void setPrompt(final CliLine prompt) {
        final Front front = this.fronts.get(AtTerminal.now());
        if (front != null) {
            front.prompt = prompt;
        }
    }

    /** The line that follows the program in front, or null when none does. */
    @Nullable
    LineRun run() {
        final Front front = this.fronts.get(AtTerminal.now());
        return front == null ? null : front.run;
    }

    /** Has {@code typed} follow the program in front, or nobody with null. */
    void setRun(@Nullable final LineRun typed) {
        final Front front = this.fronts.get(AtTerminal.now());
        if (front != null) {
            front.run = typed;
        }
    }

    /**
     * What the held program has printed since this was last asked, and never the same line twice.
     *
     * <p>A program that printed more than its console keeps while nobody was looking has scrolled: what
     * fell off the end is gone, the way it is gone from any terminal nobody was watching.
     */
    List<Text> unseen() {
        final Front front = this.fronts.get(AtTerminal.now());
        final ProgramEntry<IMachineRuntime> one = front == null ? null : this.table.byId(front.program);
        if (one == null) {
            return List.of();
        }
        final List<Text> kept = one.process().consoleText();
        final long written = one.process().written();
        final int fresh = (int) Math.min(written - front.shown, kept.size());
        front.shown = written;
        return fresh <= 0 ? List.of() : List.copyOf(kept.subList(kept.size() - fresh, kept.size()));
    }

    /** Lets go of a program that has been stopped, if a terminal was holding it. */
    void forget(final int id) {
        this.fronts.values().removeIf(front -> front.program == id);
    }

    /**
     * Lets go of held programs the machine does not have, as after a load that could not bring one back: its
     * language gone, or its saved state refused. Held, it would take every line typed at the prompt into nothing.
     */
    void letGoOfMissing() {
        this.fronts.values().removeIf(front -> this.table.byId(front.program) == null);
    }

    /** Writes the terminals' places down beside the machine's programs. */
    void save(final CompoundTag tag) {
        final Front prompt = this.fronts.get(AtTerminal.PROMPT);
        tag.putInt(HELD, prompt == null ? 0 : prompt.program);
        tag.putLong(SHOWN, prompt == null ? 0L : prompt.shown);
        final ListTag windows = new ListTag();
        this.fronts.forEach((terminal, front) -> {
            if (terminal != AtTerminal.PROMPT) {
                final CompoundTag one = new CompoundTag();
                one.putInt(TERMINAL, terminal);
                one.putInt(HELD, front.program);
                one.putLong(SHOWN, front.shown);
                windows.add(one);
            }
        });
        if (!windows.isEmpty()) {
            tag.put(WINDOWS, windows);
        }
    }

    /** Reads the terminals' places back. */
    void load(final CompoundTag tag) {
        this.fronts.clear();
        this.put(AtTerminal.PROMPT, tag);
        for (final Tag each : tag.getList(WINDOWS, Tag.TAG_COMPOUND)) {
            final CompoundTag one = (CompoundTag) each;
            this.put(one.getInt(TERMINAL), one);
        }
    }

    private void put(final int terminal, final CompoundTag tag) {
        final int program = tag.getInt(HELD);
        if (program != 0) {
            final Front front = new Front(program);
            front.shown = tag.getLong(SHOWN);
            this.fronts.put(terminal, front);
        }
    }

    /* The program in front of one terminal, and how far the terminal has read it. */
    private static final class Front {

        private final int program;
        private long shown;
        /*
         * The prompt of the shell that started it, in the folder it stood in, which is the one that comes back when it
         * returns; null when no shell said, and then the terminal's own prompt comes back.
         */
        @Nullable
        private CliLine prompt;
        /* The line of a program that follows it, or null when nobody does. */
        @Nullable
        private LineRun run;

        Front(final int program) {
            this.program = program;
        }
    }
}
