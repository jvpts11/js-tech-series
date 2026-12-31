/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program;

import dev.jstech.computers.operation.payload.WireLine;
import dev.jstech.computers.os.virt.GuestKey;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import org.jetbrains.annotations.Nullable;

/**
 * One terminal of a machine: its own prompt, or a terminal window open on its desktop. It holds what was printed on
 * it, the tool running in front of it and the session it has open on another machine, so whoever looks at it, now or
 * after the world was closed, finds the same terminal.
 */
public final class MachineTerminal {

    private final TerminalForeground foreground = new TerminalForeground();
    private final Deque<WireLine> glass = new ArrayDeque<>();
    /* Where its session goes, null while its shell is the machine's own; in memory, as a real one hangs up. */
    @Nullable
    private Far far;
    /* Whether a session's far end went away under the line being typed, until that line's reply says so. */
    private boolean lostFar;
    /* Whether its glass was wiped, so that no greeting stands above what was printed since. */
    private boolean wiped;
    /* Whether a window of the desktop was ever seen showing it, which is when its closing means something. */
    private boolean shown;
    /* Whether what stood in front was stopped by somebody at none of the screens showing it, till they are told. */
    private boolean promptBack;

    /** How many printed lines a glass keeps, as far back as a window scrolls. */
    public static final int GLASS_LINES = 256;
    /* How many of them are written down with the world. */
    private static final int SAVED_LINES = 64;
    private static final String GLASS = "Glass";
    private static final String WIPED = "Wiped";

    /**
     * The other end of a session.
     *
     * @param target the machine's packed position
     * @param slot   the server of a rack it reaches there, -1 for a machine of its own
     * @param guest  the guest it reaches inside that machine, null for the machine itself
     * @param across the federated network the machine is on, null for one of this machine's own network
     */
    public record Far(long target, int slot, @Nullable GuestKey guest, @Nullable NetworkUuid across) {
    }

    /** The tool running in front of it, if one is. */
    public TerminalForeground foreground() {
        return this.foreground;
    }

    /** The session it has open on another machine, or null. */
    @Nullable
    public Far far() {
        return this.far;
    }

    /** Opens a session on another machine, or closes the one it has with null. */
    public void setFar(@Nullable final Far session) {
        this.far = session;
    }

    /** Closes a session whose far end no longer answers, for the line typed into it to be told. */
    public void loseFar() {
        this.far = null;
        this.lostFar = true;
    }

    /** Whether the line about to be run was typed into a session that has just been lost; asking takes it back. */
    public boolean takeLostFar() {
        final boolean lost = this.lostFar;
        this.lostFar = false;
        return lost;
    }

    /**
     * Says that what stood in front was stopped by somebody at none of the screens showing it, which are told at the
     * next tick that the prompt is back.
     */
    public void promptBack() {
        this.promptBack = true;
    }

    /** Whether that was said since this was last asked. */
    public boolean takePromptBack() {
        final boolean back = this.promptBack;
        this.promptBack = false;
        return back;
    }

    /**
     * Notes lines printed on it, after a wipe of the glass when {@code clear}: a line printed over the last one takes
     * its place, the way a bar grows where it stands.
     */
    public void printed(final boolean clear, final List<WireLine> lines) {
        if (clear) {
            this.glass.clear();
            this.wiped = true;
        }
        for (final WireLine line : lines) {
            // The lines under the one drawn over are put back as they were.
            final Deque<WireLine> under = new ArrayDeque<>();
            for (int i = 1; i < line.fromLast() && this.glass.size() > 1; i++) {
                under.push(this.glass.removeLast());
            }
            if (line.over() && !this.glass.isEmpty()) {
                this.glass.removeLast();
            }
            this.glass.addLast(line.standing());
            this.glass.addAll(under);
        }
        while (this.glass.size() > GLASS_LINES) {
            this.glass.removeFirst();
            // What scrolled off took the greeting above it with it.
            this.wiped = true;
        }
    }

    /** The lines on its glass, oldest first. */
    public List<WireLine> glass() {
        return List.copyOf(this.glass);
    }

    /** Whether its glass was wiped, or scrolled past what it opened with. */
    public boolean wiped() {
        return this.wiped;
    }

    /** Whether there is something of it to move along at the next tick. */
    boolean busy() {
        return this.promptBack || this.foreground.running();
    }

    /** That a window of the machine's desktop shows it. */
    void showing() {
        this.shown = true;
    }

    /** Whether a window ever showed it. */
    boolean wasShown() {
        return this.shown;
    }

    /** Whether there is anything of it to keep: something in front, something printed, a session. */
    boolean inUse() {
        return this.foreground.running() || !this.glass.isEmpty() || this.far != null;
    }

    /** What it was doing is over: nothing in front, nothing on the glass, no session. */
    public void clear() {
        this.foreground.clear();
        this.glass.clear();
        this.far = null;
        this.lostFar = false;
        this.wiped = false;
    }

    /** Its glass and what runs in front of it, written down. */
    CompoundTag save() {
        final CompoundTag tag = new CompoundTag();
        if (this.foreground.running()) {
            this.foreground.save(tag);
        }
        final ListTag lines = new ListTag();
        int skipped = this.glass.size() - SAVED_LINES;
        for (final WireLine line : this.glass) {
            if (skipped-- <= 0) {
                lines.add(line.save());
            }
        }
        tag.put(GLASS, lines);
        if (this.wiped || this.glass.size() > SAVED_LINES) {
            tag.putBoolean(WIPED, true);
        }
        return tag;
    }

    /** Takes back what {@link #save} wrote. */
    void load(final CompoundTag tag) {
        this.clear();
        this.foreground.load(tag);
        for (final Tag line : tag.getList(GLASS, Tag.TAG_COMPOUND)) {
            this.glass.addLast(WireLine.load((CompoundTag) line).standing());
        }
        this.wiped = tag.getBoolean(WIPED);
    }
}
