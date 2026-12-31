/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program;

import dev.jstech.computers.program.cli.DosPath;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

/**
 * Where a machine's shells stand: the command line's current drive and the directory it keeps on each drive, and
 * where the shell of each terminal has gone.
 *
 * <p>The command line's own is kept in memory, like the session of a real terminal: a machine that is loaded again
 * starts at its boot drive's root. Each drive remembers its own directory, so switching back to a drive returns to
 * where it was left. A terminal window left open on the desktop comes back in the folder it was in.
 */
public final class ShellLocations {

    private char drive = 'C';
    private final Map<Character, String> dirs = new LinkedHashMap<>();
    /*
     * The shell of each terminal, by its number, the one longest unused first. Every terminal window is a shell of its
     * own, so a cd in one leaves the others where they were.
     */
    private final Map<Integer, Shell> windows = new LinkedHashMap<>(16, 0.75F, true);

    /**
     * The most terminals whose shells a machine keeps. The numbers come from the players' games, and a window asked
     * for a line and gone says no goodbye, so past this the shell longest unused is let go, back to where a fresh one
     * starts.
     */
    static final int MOST_WINDOWS = 64;

    /** Where one terminal's shell is: its drive and directory. */
    public record Spot(char drive, String dir) {
    }

    /**
     * What is kept of one terminal's shell with the world.
     *
     * @param terminal  the terminal's number
     * @param spot      where it went with cd, null while it stands where the command line does
     * @param megashell whether it stands in Megashell, true in a window of Megashell's own; null for not
     * @param underCmd  the Megashell its cmd was started from, as {@code megashell} says it; null for none
     * @param nixShells what each nix-shell it is in brought, the last one started first
     */
    public record Kept(int terminal, @Nullable Spot spot, @Nullable Boolean megashell, @Nullable Boolean underCmd,
                       List<List<String>> nixShells) {
    }

    /** The command line's current drive letter (upper-cased). */
    public char drive() {
        return this.drive;
    }

    /** The current directory of the current drive as a {@code '/'}-separated storage path; {@code ""} is the root. */
    public String dir() {
        return this.dirs.getOrDefault(this.drive, "");
    }

    /** Whether the command line has explicitly set a directory on the current drive (false: a fresh session). */
    public boolean moved() {
        return this.dirs.containsKey(this.drive);
    }

    /** Switches the current drive, which comes back to the directory it keeps. */
    public void setDrive(final char letter) {
        this.drive = Character.toUpperCase(letter);
    }

    /** Sets the current drive and the directory it keeps. */
    public void set(final char letter, final String dir) {
        this.drive = Character.toUpperCase(letter);
        this.dirs.put(this.drive, dir == null ? "" : dir);
    }

    /** Where the shell of that terminal is, or null when it has not moved from the command line's spot. */
    @Nullable
    public Spot spotOf(final int terminal) {
        final Shell shell = this.windows.get(terminal);
        return shell == null ? null : shell.spot;
    }

    /**
     * Where a shell stands: a terminal window that has moved with {@code cd} is where it went, whatever the other
     * windows and the full-screen prompt are doing; one that has not is wherever the command line is.
     *
     * @param terminal the terminal's number, {@link AtTerminal#PROMPT} for the machine's own prompt
     * @param home     where a fresh session starts, for a shell that starts at home rather than at the drive root;
     *                 null for one that starts at the root. Once the player has changed directory the stored
     *                 location wins, so {@code cd /} really lands on the root.
     */
    public DosPath.Location where(final int terminal, @Nullable final DosPath.Location home) {
        final Spot spot = this.spotOf(terminal);
        if (spot != null) {
            return new DosPath.Location(spot.drive(), segments(spot.dir()));
        }
        if (home != null && !this.moved() && this.drive == 'C') {
            return home;
        }
        return new DosPath.Location(this.drive, segments(this.dir()));
    }

    /** Moves a shell: a terminal window's, or the command line's for the machine's own prompt. */
    public void moveTo(final int terminal, final DosPath.Location location) {
        if (terminal != AtTerminal.PROMPT) {
            this.shellOf(terminal).spot = new Spot(Character.toUpperCase(location.drive()), location.storagePath());
        } else {
            this.set(location.drive(), location.storagePath());
        }
    }

    /**
     * Switches a shell's drive, which comes back to the directory the command line keeps on it: a terminal window's
     * alone, or the command line's for the machine's own prompt.
     */
    public void switchDrive(final int terminal, final char letter) {
        final char wanted = Character.toUpperCase(letter);
        if (terminal != AtTerminal.PROMPT) {
            this.shellOf(terminal).spot = new Spot(wanted, this.dirs.getOrDefault(wanted, ""));
        } else {
            this.setDrive(wanted);
        }
    }

    /** Whether that terminal's shell is Megashell. */
    public boolean megashell(final int terminal) {
        final Shell shell = this.windows.get(terminal);
        return shell != null && shell.megashell != null;
    }

    /** Whether that terminal is a Megashell window of its own, rather than Megashell started from the prompt. */
    public boolean megashellWindow(final int terminal) {
        final Shell shell = this.windows.get(terminal);
        return shell != null && Boolean.TRUE.equals(shell.megashell);
    }

    /** Puts that terminal's shell in Megashell: a window of its own when {@code own}, or started from the prompt. */
    public void enterMegashell(final int terminal, final boolean own) {
        this.shellOf(terminal).megashell = own;
    }

    /** Takes that terminal's shell back to the Command Prompt. */
    public void leaveMegashell(final int terminal) {
        final Shell shell = this.windows.get(terminal);
        if (shell != null) {
            shell.megashell = null;
        }
    }

    /** Starts cmd inside that terminal's Megashell, which the cmd's exit comes back to. */
    public void cmdInMegashell(final int terminal) {
        final Shell shell = this.windows.get(terminal);
        if (shell != null && shell.megashell != null) {
            shell.underCmd = shell.megashell;
            shell.megashell = null;
        }
    }

    /** Whether that terminal's prompt was started from a Megashell, which its exit returns to. */
    public boolean returnsToMegashell(final int terminal) {
        final Shell shell = this.windows.get(terminal);
        return shell != null && shell.underCmd != null;
    }

    /** Leaves a cmd started from Megashell, back to that Megashell. */
    public void backToMegashell(final int terminal) {
        final Shell shell = this.windows.get(terminal);
        if (shell != null && shell.underCmd != null) {
            shell.megashell = shell.underCmd;
            shell.underCmd = null;
        }
    }

    /** Whether that terminal's shell is one nix-shell started. */
    public boolean nixShell(final int terminal) {
        final Shell shell = this.windows.get(terminal);
        return shell != null && !shell.nixShells.isEmpty();
    }

    /** Starts a shell of nix-shell's in that terminal, over any it is in, which brought those programs for itself. */
    public void enterNixShell(final int terminal, final List<String> brought) {
        this.shellOf(terminal).nixShells.push(List.copyOf(brought));
    }

    /** Leaves the last such shell of that terminal, answering what it had brought; null when it is in none. */
    @Nullable
    public List<String> leaveNixShell(final int terminal) {
        final Shell shell = this.windows.get(terminal);
        return shell == null ? null : shell.nixShells.poll();
    }

    /** Forgets the shell of that terminal, whose window was closed. */
    public void end(final int terminal) {
        this.windows.remove(terminal);
    }

    /** Back to the boot drive's root, every terminal included. */
    public void clear() {
        this.drive = 'C';
        this.dirs.clear();
        this.windows.clear();
    }

    /** What there is to keep of the shells of {@code terminals} with the world. */
    public List<Kept> kept(final Collection<Integer> terminals) {
        final List<Kept> out = new ArrayList<>();
        for (final int terminal : terminals) {
            final Shell shell = this.windows.get(terminal);
            if (shell != null) {
                out.add(new Kept(terminal, shell.spot, shell.megashell, shell.underCmd,
                        List.copyOf(shell.nixShells)));
            }
        }
        return out;
    }

    /** Puts back the shell of a terminal as {@link #kept} told of it. */
    public void restore(final Kept told) {
        final Shell shell = this.shellOf(told.terminal());
        shell.spot = told.spot();
        shell.megashell = told.megashell();
        shell.underCmd = told.underCmd();
        shell.nixShells.clear();
        told.nixShells().forEach(shell.nixShells::addLast);
    }

    /* What is kept of that terminal's shell, begun now when there was nothing to keep of it yet. */
    private Shell shellOf(final int terminal) {
        final Shell shell = this.windows.computeIfAbsent(terminal, fresh -> new Shell());
        final Iterator<Integer> oldest = this.windows.keySet().iterator();
        // The machine's own prompt is no window, and stays.
        while (this.windows.size() > MOST_WINDOWS && oldest.hasNext()) {
            if (oldest.next() != AtTerminal.PROMPT) {
                oldest.remove();
            }
        }
        return shell;
    }

    private static List<String> segments(final String dir) {
        return dir.isEmpty() ? List.of() : List.of(dir.split("/"));
    }

    /* What is kept of one terminal's shell. */
    private static final class Shell {

        /* Where it went with cd, or null while it stands where the command line does. */
        @Nullable
        private Spot spot;
        /*
         * Whether it stands in Megashell rather than the Command Prompt, null for not: true in a Megashell window of
         * its own, false where Megashell was started from the prompt, which its exit returns to.
         */
        @Nullable
        private Boolean megashell;
        /* The Megashell its cmd was started from, which that cmd's exit returns to, as Megashell kept it; or null. */
        @Nullable
        private Boolean underCmd;
        /* What each nix-shell it is in brought, the last one started first. */
        private final Deque<List<String>> nixShells = new ArrayDeque<>();
    }
}
