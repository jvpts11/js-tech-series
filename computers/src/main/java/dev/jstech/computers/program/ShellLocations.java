/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program;

import dev.jstech.computers.program.cli.DosPath;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

/**
 * Where a machine's shells stand: the command line's current drive and the directory it keeps on each drive, and
 * where each terminal window's shell has gone.
 *
 * <p>Kept in memory, like the session of a real terminal: a machine that is loaded again starts at its boot drive's
 * root. Each drive remembers its own directory, so switching back to a drive returns to where it was left.
 */
public final class ShellLocations {

    private char drive = 'C';
    private final Map<Character, String> dirs = new LinkedHashMap<>();
    /*
     * Each terminal window's shell, the one longest unused first. Every terminal window is a shell of its own, so a
     * cd in one leaves the others where they were.
     */
    private final Map<Window, Shell> windows = new LinkedHashMap<>(16, 0.75F, true);
    /*
     * Who last typed in each session number, for what a window left running and asks its prompt with nobody typing;
     * the one longest unused first.
     */
    private final Map<Integer, Integer> speakers = new LinkedHashMap<>(16, 0.75F, true);

    /**
     * The most terminal windows whose shells a machine keeps. The numbers come from the players' games and nothing
     * says when a window closes, so past this the shell longest unused is let go, back to where a fresh one starts.
     */
    static final int MOST_WINDOWS = 64;

    /** Where one terminal window's shell is: its drive and directory. */
    public record Spot(char drive, String dir) {
    }

    /**
     * One terminal window of one player. Each player's game counts its windows from one, and counts them again each
     * time it is started, so the number alone names nobody's window: with whoever types in it, for as long as they are
     * on the server, it names one.
     *
     * @param speaker who types in it, by the number their player has while they are on the server; 0 for nobody
     * @param session the window's number in that player's game, 0 for the machine's own prompt
     */
    public record Window(int speaker, int session) {

        /** The machine's own prompt, which is one for everybody. */
        public static final Window PROMPT = new Window(0, 0);
    }

    /**
     * The window {@code session} of {@code speaker}'s game, or of whoever last typed in a window of that number when
     * {@code speaker} is 0, as a tool left running in it asks.
     */
    public Window window(final int speaker, final int session) {
        if (session == 0) {
            return Window.PROMPT;
        }
        if (speaker == 0) {
            return new Window(this.speakers.getOrDefault(session, 0), session);
        }
        this.speakers.put(session, speaker);
        trim(this.speakers);
        return new Window(speaker, session);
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

    /** Where that terminal window's shell is, or null when it has not moved from the command line's spot. */
    @Nullable
    public Spot spotOf(final Window window) {
        final Shell shell = this.windows.get(window);
        return shell == null ? null : shell.spot;
    }

    /**
     * Where a shell stands: a terminal window that has moved with {@code cd} is where it went, whatever the other
     * windows and the full-screen prompt are doing; one that has not is wherever the command line is.
     *
     * @param window the terminal window, or {@link Window#PROMPT} for the machine's own prompt
     * @param home   where a fresh session starts, for a shell that starts at home rather than at the drive root;
     *               null for one that starts at the root. Once the player has changed directory the stored
     *               location wins, so {@code cd /} really lands on the root.
     */
    public DosPath.Location where(final Window window, @Nullable final DosPath.Location home) {
        final Spot spot = this.spotOf(window);
        if (spot != null) {
            return new DosPath.Location(spot.drive(), segments(spot.dir()));
        }
        if (home != null && !this.moved() && this.drive == 'C') {
            return home;
        }
        return new DosPath.Location(this.drive, segments(this.dir()));
    }

    /** Moves a shell: a terminal window's, or the command line's for the machine's own prompt. */
    public void moveTo(final Window window, final DosPath.Location location) {
        if (window.session() != 0) {
            this.shellOf(window).spot = new Spot(Character.toUpperCase(location.drive()), location.storagePath());
        } else {
            this.set(location.drive(), location.storagePath());
        }
    }

    /**
     * Switches a shell's drive, which comes back to the directory the command line keeps on it: a terminal window's
     * alone, or the command line's for the machine's own prompt.
     */
    public void switchDrive(final Window window, final char letter) {
        final char wanted = Character.toUpperCase(letter);
        if (window.session() != 0) {
            this.shellOf(window).spot = new Spot(wanted, this.dirs.getOrDefault(wanted, ""));
        } else {
            this.setDrive(wanted);
        }
    }

    /** Whether that window's shell is Megashell. */
    public boolean megashell(final Window window) {
        final Shell shell = this.windows.get(window);
        return shell != null && shell.megashell != null;
    }

    /** Whether that window is a Megashell window of its own, rather than Megashell started from the prompt. */
    public boolean megashellWindow(final Window window) {
        final Shell shell = this.windows.get(window);
        return shell != null && Boolean.TRUE.equals(shell.megashell);
    }

    /** Puts that window's shell in Megashell: as a window of its own when {@code own}, or started from the prompt. */
    public void enterMegashell(final Window window, final boolean own) {
        this.shellOf(window).megashell = own;
    }

    /** Takes that window's shell back to the Command Prompt. */
    public void leaveMegashell(final Window window) {
        final Shell shell = this.windows.get(window);
        if (shell != null) {
            shell.megashell = null;
        }
    }

    /** Starts cmd inside that window's Megashell, which the cmd's exit comes back to. */
    public void cmdInMegashell(final Window window) {
        final Shell shell = this.windows.get(window);
        if (shell != null && shell.megashell != null) {
            shell.underCmd = shell.megashell;
            shell.megashell = null;
        }
    }

    /** Whether that window's prompt was started from a Megashell, which its exit returns to. */
    public boolean returnsToMegashell(final Window window) {
        final Shell shell = this.windows.get(window);
        return shell != null && shell.underCmd != null;
    }

    /** Leaves a cmd started from Megashell, back to that Megashell. */
    public void backToMegashell(final Window window) {
        final Shell shell = this.windows.get(window);
        if (shell != null && shell.underCmd != null) {
            shell.megashell = shell.underCmd;
            shell.underCmd = null;
        }
    }

    /** Back to the boot drive's root, every window included. */
    public void clear() {
        this.drive = 'C';
        this.dirs.clear();
        this.windows.clear();
        this.speakers.clear();
    }

    /* What is kept of that window's shell, begun now when there was nothing to keep of it yet. */
    private Shell shellOf(final Window window) {
        final Shell shell = this.windows.computeIfAbsent(window, fresh -> new Shell());
        trim(this.windows);
        return shell;
    }

    /* Lets the longest unused go past the most kept; the machine's own prompt is no window, and stays. */
    private static void trim(final Map<?, ?> kept) {
        final Iterator<?> oldest = kept.keySet().iterator();
        while (kept.size() > MOST_WINDOWS && oldest.hasNext()) {
            if (!Window.PROMPT.equals(oldest.next())) {
                oldest.remove();
            }
        }
    }

    private static List<String> segments(final String dir) {
        return dir.isEmpty() ? List.of() : List.of(dir.split("/"));
    }

    /* What is kept of one window's shell. */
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
    }
}
