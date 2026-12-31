/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

/**
 * Every terminal of a machine, by number: its own prompt and one for each terminal window of its desktop, begun the
 * first time anything is typed at it or a window shows it. One nothing was left on is let go when there are many.
 */
public final class MachineTerminals {

    private final MachineTerminal prompt = new MachineTerminal();
    /* The windows' terminals, the one longest unused first. */
    private final Map<Integer, MachineTerminal> windows = new LinkedHashMap<>(16, 0.75F, true);

    /**
     * How many terminals no window shows and nothing runs in are kept. The numbers come from the players' games, and a
     * window asked for a line and gone, as a button of a program that runs one, says no goodbye.
     */
    private static final int MOST_IDLE = 64;
    private static final String NUMBER = "Terminal";

    /** The terminal being spoken for ({@link AtTerminal}). */
    public MachineTerminal now() {
        return this.at(AtTerminal.now());
    }

    /** The terminal of that number, begun now when there was none. */
    public MachineTerminal at(final int number) {
        if (number == AtTerminal.PROMPT) {
            return this.prompt;
        }
        MachineTerminal found = this.windows.get(number);
        if (found == null) {
            this.trim();
            found = new MachineTerminal();
            this.windows.put(number, found);
        }
        return found;
    }

    /** Whether there is a terminal of that number, which asking does not begin. */
    public boolean has(final int number) {
        return number == AtTerminal.PROMPT || this.windows.containsKey(number);
    }

    /** The numbers of every terminal, the machine's own prompt first. */
    public List<Integer> numbers() {
        final List<Integer> out = new ArrayList<>(this.windows.size() + 1);
        out.add(AtTerminal.PROMPT);
        out.addAll(this.windows.keySet());
        return out;
    }

    /** The numbers of those with something to be moved along: a tool in front, or a prompt just given back. */
    public List<Integer> busy() {
        List<Integer> out = List.of();
        if (this.prompt.busy()) {
            out = new ArrayList<>();
            out.add(AtTerminal.PROMPT);
        }
        for (final Map.Entry<Integer, MachineTerminal> one : this.windows.entrySet()) {
            if (one.getValue().busy()) {
                out = out.isEmpty() ? new ArrayList<>() : out;
                out.add(one.getKey());
            }
        }
        return out;
    }

    /** Whether something runs in front of any of them. */
    public boolean anyRunning() {
        if (this.prompt.foreground().running()) {
            return true;
        }
        for (final MachineTerminal one : this.windows.values()) {
            if (one.foreground().running()) {
                return true;
            }
        }
        return false;
    }

    /** Whether any of them has a session open on another machine. */
    public boolean anyFar() {
        if (this.prompt.far() != null) {
            return true;
        }
        for (final MachineTerminal one : this.windows.values()) {
            if (one.far() != null) {
                return true;
            }
        }
        return false;
    }

    /**
     * The terminals the desktop's windows show now are {@code shown}: one that was shown and is no more had its window
     * closed, and goes with it, as whatever ran in front of it does.
     *
     * @return the numbers of those let go, for what else the machine keeps of them
     */
    public List<Integer> shownBy(final Collection<Integer> shown) {
        for (final int number : shown) {
            if (number != AtTerminal.PROMPT) {
                this.at(number).showing();
            }
        }
        final List<Integer> closed = new ArrayList<>();
        this.windows.forEach((number, terminal) -> {
            if (terminal.wasShown() && !shown.contains(number)) {
                closed.add(number);
            }
        });
        closed.forEach(this::end);
        return closed;
    }

    /** Ends the terminal of that number: what ran in front of it is stopped. */
    public void end(final int number) {
        final MachineTerminal gone = this.windows.remove(number);
        if (gone != null) {
            gone.clear();
        }
    }

    /** Every one of them is over, as when the machine starts again; the windows' own are gone. */
    public void clear() {
        this.prompt.clear();
        this.windows.values().forEach(MachineTerminal::clear);
        this.windows.clear();
    }

    /** Closes every session they have open on other machines. */
    public void hangUp() {
        this.prompt.setFar(null);
        this.windows.values().forEach(one -> one.setFar(null));
    }

    /** The windows' terminals with something on them, written down. */
    ListTag save() {
        final ListTag out = new ListTag();
        this.windows.forEach((number, terminal) -> {
            if (terminal.inUse()) {
                final CompoundTag tag = terminal.save();
                tag.putInt(NUMBER, number);
                out.add(tag);
            }
        });
        return out;
    }

    /** Takes back the windows' terminals {@link #save} wrote, in place of what there were. */
    void load(final ListTag saved) {
        this.windows.clear();
        for (final Tag each : saved) {
            final CompoundTag tag = (CompoundTag) each;
            final MachineTerminal terminal = new MachineTerminal();
            terminal.load(tag);
            this.windows.put(tag.getInt(NUMBER), terminal);
        }
    }

    /** The numbers of the windows' terminals, for what else is kept by them. */
    Set<Integer> windowNumbers() {
        return this.windows.keySet();
    }

    /* Lets the longest unused go past the most kept, of those no window shows and nothing runs in. */
    private void trim() {
        if (this.windows.size() < MOST_IDLE) {
            return;
        }
        final Iterator<MachineTerminal> oldest = this.windows.values().iterator();
        while (this.windows.size() >= MOST_IDLE && oldest.hasNext()) {
            final MachineTerminal one = oldest.next();
            if (!one.wasShown() && !one.foreground().running()) {
                oldest.remove();
            }
        }
    }
}
