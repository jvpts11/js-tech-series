/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.operation.payload.WireLine;
import dev.jstech.computers.operation.payload.program.ProgramGlassPayload;
import dev.jstech.computers.operation.payload.program.TerminalViewers;
import dev.jstech.computers.program.AtTerminal;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.cli.CliStyle;
import dev.jstech.computers.vm.program.ProgramGlass;
import dev.jstech.computers.vm.program.SystemScreen;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

/**
 * Shows whoever is at a terminal the glass the program in front of it draws on by itself: the whole of it to somebody
 * who has just come to look, and after that only the rows that changed. Now and then what is on it is written on the
 * terminal's own glass too, in plain letters, which is what a monitor in the world shows of it.
 */
final class GlassFeed {

    private final IFedTerminal terminal;
    /* What was last shown of each terminal whose program has the glass, by the terminal's number. */
    private final Map<Integer, Shown> shown = new HashMap<>();

    /* How often the monitors in the world are shown it, in ticks. */
    private static final int WORLD_EVERY = 10;

    GlassFeed(final IFedTerminal terminal) {
        this.terminal = terminal;
    }

    /** Lets go of the glass of every terminal but those of {@code busy}, whose programs are gone from in front. */
    void keepOnly(final Collection<Integer> busy, final Supplier<List<ServerPlayer>> viewers) {
        for (final int number : this.shown.isEmpty() ? List.<Integer>of() : List.copyOf(this.shown.keySet())) {
            if (!busy.contains(number)) {
                AtTerminal.run(number, () -> this.over(viewers.get()));
            }
        }
    }

    /**
     * One tick of the terminal being spoken for.
     *
     * @param glass what the program in front does with its terminal, or null while none stands there
     */
    void push(@Nullable final ProgramGlass glass, final List<ServerPlayer> viewers, final long now) {
        final int number = AtTerminal.now();
        if (glass == null || !glass.drawing()) {
            this.over(viewers);
            return;
        }
        Shown before = this.shown.get(number);
        if (before == null) {
            before = new Shown();
            this.shown.put(number, before);
        }
        final SystemScreen screen = glass.screen();
        final boolean changed = before.changes != glass.changes();
        final List<ProgramGlassPayload.Row> rows = changed || before.anybodyNew(viewers) ? rows(screen) : List.of();
        final List<ProgramGlassPayload.Row> fresh = changed ? before.changed(rows) : List.of();
        final Set<UUID> here = new HashSet<>();
        for (final ServerPlayer viewer : viewers) {
            here.add(viewer.getUUID());
            final boolean came = !before.viewers.contains(viewer.getUUID());
            if (came || changed) {
                TerminalViewers.glass(viewer, new ProgramGlassPayload(this.terminal.windowOf(viewer), true,
                        came ? rows : fresh, screen.cursorAt()[0], screen.cursorAt()[1], glass.cursorShown()));
            }
        }
        before.viewers = here;
        before.changes = glass.changes();
        before.unwritten |= changed;
        if (before.unwritten && now % WORLD_EVERY == 0) {
            before.unwritten = false;
            this.onGlass(screen);
        }
    }

    /** The program let go of the glass, or the terminal: whoever is at it sees its lines again. */
    void over(final List<ServerPlayer> viewers) {
        if (this.shown.remove(AtTerminal.now()) == null) {
            return;
        }
        // What was written there of the glass goes: the program's last screen comes as its lines, once.
        this.wipe();
        for (final ServerPlayer viewer : viewers) {
            TerminalViewers.glass(viewer, ProgramGlassPayload.over(this.terminal.windowOf(viewer)));
        }
    }

    private void onGlass(final SystemScreen screen) {
        final ComputerConsoleState console = this.terminal.console();
        if (console != null && console.terminals().has(AtTerminal.now())) {
            final List<WireLine> lines = new ArrayList<>();
            for (final String row : screen.rows()) {
                lines.add(new WireLine(row.stripTrailing(), CliStyle.PLAIN.id()));
            }
            console.printed(true, lines);
        }
    }

    private void wipe() {
        final ComputerConsoleState console = this.terminal.console();
        if (console != null && console.terminals().has(AtTerminal.now())) {
            console.printed(true, List.of());
        }
    }

    private static List<ProgramGlassPayload.Row> rows(final SystemScreen screen) {
        final List<String> text = screen.rows();
        final int[] inks = screen.foregrounds();
        final int[] grounds = screen.backgrounds();
        final List<ProgramGlassPayload.Row> out = new ArrayList<>(text.size());
        for (int row = 0; row < text.size(); row++) {
            final List<ProgramGlassPayload.Run> runs = new ArrayList<>();
            int from = 0;
            for (int column = 1; column <= SystemScreen.COLUMNS; column++) {
                final int first = row * SystemScreen.COLUMNS + from;
                final int at = row * SystemScreen.COLUMNS + column;
                if (column == SystemScreen.COLUMNS || inks[at] != inks[first] || grounds[at] != grounds[first]) {
                    runs.add(new ProgramGlassPayload.Run(column - from, inks[first], grounds[first]));
                    from = column;
                }
            }
            out.add(new ProgramGlassPayload.Row(row, text.get(row), runs));
        }
        return out;
    }

    /* What was last shown of one terminal's glass, and to whom. */
    private static final class Shown {

        private final Map<Integer, ProgramGlassPayload.Row> rows = new HashMap<>();
        private Set<UUID> viewers = Set.of();
        private long changes = -1L;
        private boolean unwritten;

        private boolean anybodyNew(final List<ServerPlayer> now) {
            return now.stream().anyMatch(viewer -> !this.viewers.contains(viewer.getUUID()));
        }

        /* Those of {@code now} that are not as they were last shown, which are kept as shown from here on. */
        private List<ProgramGlassPayload.Row> changed(final List<ProgramGlassPayload.Row> now) {
            final List<ProgramGlassPayload.Row> out = new ArrayList<>();
            for (final ProgramGlassPayload.Row row : now) {
                if (!row.equals(this.rows.put(row.index(), row))) {
                    out.add(row);
                }
            }
            return out;
        }
    }
}
