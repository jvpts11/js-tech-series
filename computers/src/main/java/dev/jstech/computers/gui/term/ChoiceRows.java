/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.term;

import dev.jstech.computers.program.cli.CliRun;
import dev.jstech.computers.program.cli.CliStyle;
import dev.jstech.computers.program.cli.tab.LineChoice;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

/**
 * The choices Tab goes round, laid out under the line in columns on the terminal's own grid: in its quiet colour, with
 * the one on the line now set as a label. More of them than there are rows for, and the rows show the part the chosen
 * one is in, with a last row that says how many are left out.
 */
public final class ChoiceRows {

    /* The room between two columns. */
    private static final int GAP = 2;
    private static final String CUT = "..";

    private ChoiceRows() {
    }

    /**
     * @param choices the choices, in the order Tab goes round them
     * @param chosen  which of them is on the line
     * @param total   how many there are in all, when that is more than {@code choices} holds
     * @param columns how many cells a row of this glass has
     * @param most    the most rows to take
     * @param more    how the terminal says that so many are left out
     */
    public static List<TermRow> of(final List<LineChoice> choices, final int chosen, final int total,
                                   final int columns, final int most, final IntFunction<String> more) {
        if (choices.isEmpty() || most <= 0 || columns <= GAP) {
            return List.of();
        }
        int widest = 0;
        for (final LineChoice choice : choices) {
            widest = Math.max(widest, choice.shown().length());
        }
        final int cell = Math.min(widest, columns - GAP) + GAP;
        final int across = Math.max(1, columns / cell);
        final int rows = (choices.size() + across - 1) / across;
        final boolean all = rows <= most && total <= choices.size();
        // One row goes to saying how many are left out, on a glass with room for more than that.
        final int shown = all ? rows : Math.max(1, Math.min(rows, most - 1));
        final int first = Math.max(0, chosen) / across / shown * shown;
        final List<TermRow> out = new ArrayList<>(shown + 1);
        int drawn = 0;
        for (int row = first; row < Math.min(rows, first + shown); row++) {
            final List<CliRun> runs = new ArrayList<>();
            for (int i = row * across; i < Math.min(choices.size(), (row + 1) * across); i++) {
                final String name = cut(choices.get(i).shown(), cell - GAP);
                runs.add(new CliRun(name, i == chosen ? CliStyle.TAG : CliStyle.DIM));
                runs.add(new CliRun(" ".repeat(cell - name.length()), CliStyle.DIM));
                drawn++;
            }
            out.add(new TermRow(runs));
        }
        if (!all && most > 1) {
            out.add(new TermRow(List.of(new CliRun(cut(more.apply(Math.max(total, choices.size()) - drawn), columns),
                    CliStyle.DIM))));
        }
        return out;
    }

    private static String cut(final String text, final int room) {
        if (text.length() <= room) {
            return text;
        }
        return room <= CUT.length() ? text.substring(0, room) : text.substring(0, room - CUT.length()) + CUT;
    }
}
