/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.knot.KnotDiff;
import dev.jstech.computers.knot.KnotGraph;
import dev.jstech.computers.knot.KnotHistory;
import dev.jstech.computers.operation.payload.KnotStatePayload;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.time.GameCalendar;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;

/**
 * What Knot's window draws: a repository's branches beside its commits, the files a commit or the working folder
 * changed, and a file's lines with what came and went.
 */
@PaletteHolder
final class KnotPaint {

    static final int COMMIT_H = 28;
    static final int FILE_H = 14;
    static final int LINE_H = 12;
    static final int COLUMN = 8;
    static final String[] BRANCH = {"XX...XX", "XX...XX", ".X...X.", ".X..XX.", ".XXXX..", ".X.....", "XX.....",
        "XX....."};
    static final String[] REPOSITORY = {"XXXXXX", "X....X", "X.XX.X", "X....X", "XXXXXX", "X.X..."};
    static final String[] UP = {"..X..", ".XXX.", "XXXXX", "..X..", "..X..", "..X.."};
    static final String[] DOWN = {"..X..", "..X..", "..X..", "XXXXX", ".XXX.", "..X.."};
    static final String[] ROUND = {".XXX.", "X...X", "X....", "X..XX", ".XXX."};
    static final String[] OPENS = {"X...X", ".X.X.", "..X.."};
    static final String[] CLOSE = {"X...X", ".X.X.", "..X..", ".X.X.", "X...X"};
    private static final int WIDE_MARKS = 40;
    private static final int LIT = 0x80;
    /** The colours of the branches, one after the other, on a light window and on a dark one alike. */
    private static final Palette<Colours> LIGHT = Palettes.declare(JsComputers.MODID, "app/knot",
            new Colours(0xFF24292F, 0xFFFFFFFF, 0xFFAAB4C0, 0xFF454D57, 0xFFF0702A, 0xFF2F9E4F, 0xFF2A6FD6, 0xFF8A5AD0,
                    0xFFC86A00, 0xFF1A8A8A, 0xFF6A737D, 0xFF8A6A1A, 0xFFD1453B, 0xFFE2F6E6, 0xFFFDE8E6, 0xFFE8F1FC,
                    0xFFC88A1A));
    private static final Palette<Colours> DARK = Palettes.declare(JsComputers.MODID, "app/knot_dark",
            new Colours(0xFF10141A, 0xFFFFFFFF, 0xFF8A94A0, 0xFF2C343E, 0xFFF0702A, 0xFF3FB962, 0xFF5A9AF0, 0xFFAA84E8,
                    0xFFE09040, 0xFF40B0B0, 0xFF6A737D, 0xFFB08A2A, 0xFFF0665C, 0xFF12301C, 0xFF3A1A1C, 0xFF16263C,
                    0xFFE0A840));

    private KnotPaint() {
    }

    static Colours colours(final PagePen pen) {
        return ((pen.ink() & 0xFF) > LIT ? DARK : LIGHT).get();
    }

    /** The branches' colours for what is drawn on no page of its own yet. */
    static Colours settled() {
        return LIGHT.get();
    }

    /** The branches passing a commit's row, and its own dot. */
    static void branches(final PagePen pen, final KnotStatePayload.Row row, final int x, final int y) {
        final Colours c = colours(pen);
        final int mid = y + 11;
        for (final KnotGraph.Line line : row.lines()) {
            final int colour = c.of(line.colour());
            if (line.from() >= 0 && line.from() == line.to()) {
                pen.fill(at(x, line.from()), y, 1, COMMIT_H, colour);
            } else if (line.to() < 0) {
                // One that ends at this commit: down to its row, then across to it.
                pen.fill(at(x, line.from()), y, 1, mid - y, colour);
                across(pen, at(x, line.from()), at(x, row.column()), mid, colour);
            } else {
                pen.fill(at(x, line.to()), mid, 1, y + COMMIT_H - mid, colour);
                across(pen, at(x, row.column()), at(x, line.to()), mid, colour);
            }
        }
        // Its own colour is the line's that leaves it for its first parent, or, with none, the one that reaches it.
        final int own = c.of(row.lines().stream().filter(line -> line.from() < 0).findFirst()
                .or(() -> row.lines().stream().filter(line -> line.to() < 0 && line.from() == row.column()).findFirst())
                .map(KnotGraph.Line::colour).orElse(0));
        final int dot = at(x, row.column());
        pen.fill(dot - 2, mid - 1, 5, 3, own);
        pen.fill(dot - 1, mid - 2, 3, 5, own);
    }

    /** How wide the branches' part of the list is. */
    static int wide(final List<KnotStatePayload.Row> rows) {
        int most = 0;
        for (final KnotStatePayload.Row row : rows) {
            most = Math.max(most, row.column());
            for (final KnotGraph.Line line : row.lines()) {
                most = Math.max(most, Math.max(line.from(), line.to()));
            }
        }
        return Math.min(WIDE_MARKS * 2, 14 + (most + 1) * COLUMN);
    }

    /** A name on a ground of its own; gives how wide it was. */
    static int label(final PagePen pen, final KnotStatePayload.Label label, final int x, final int y) {
        final Colours c = colours(pen);
        final int ground = switch (label.kind()) {
            case KnotStatePayload.Label.TAG -> c.tag();
            case KnotStatePayload.Label.REMOTE -> c.remote();
            default -> label.name().equals("main") ? c.of(0) : c.of(1);
        };
        final int w = Math.round(pen.font().width(label.name()) * 0.67F) + 8;
        pen.fill(x, y, w, 9, ground);
        Texts.scaled(pen.graphics(), pen.font(), label.name(), x + 4, y + 2, 0.67F, c.onBar());
        return w;
    }

    /** The little box beside a file that says whether it came, changed or went. */
    static void mark(final PagePen pen, final KnotHistory.Kind kind, final int x, final int y) {
        final Colours c = colours(pen);
        final int colour = switch (kind) {
            case ADDED -> c.of(0);
            case MODIFIED -> c.changed();
            case DELETED -> c.gone();
        };
        pen.outline(x, y, 7, 7, colour);
        pen.fill(x + 2, y + 2, 3, 3, colour);
    }

    /** How many lines of a file came and went, as {@code +7 -3}. */
    static String counts(final int added, final int removed) {
        return (added > 0 || removed == 0 ? "+" + added : "") + (added > 0 && removed > 0 ? " " : "")
                + (removed > 0 ? "-" + removed : "");
    }

    /** A line of a comparison: both its numbers, its sign and itself, on the ground of what became of it. */
    static void line(final PagePen pen, final KnotDiff.Line line, final int x, final int y, final int w) {
        final Colours c = colours(pen);
        final int ground = switch (line.kind()) {
            case ADDED -> c.cameGround();
            case REMOVED -> c.wentGround();
            case HEAD -> c.headGround();
            case SAME -> pen.page();
        };
        pen.fill(x, y, w, LINE_H, ground);
        pen.fill(x, y, 40, LINE_H, PagePen.mix(ground, pen.ink(), 0.04));
        number(pen, line.before(), x + 17, y);
        number(pen, line.after(), x + 36, y);
        final String sign = line.kind() == KnotDiff.Kind.ADDED ? "+" : line.kind() == KnotDiff.Kind.REMOVED ? "-" : "";
        pen.small(sign, x + 44, y + 3, line.kind() == KnotDiff.Kind.ADDED ? c.of(0) : c.gone());
        final boolean head = line.kind() == KnotDiff.Kind.HEAD;
        Draw.pushScissor(pen.graphics(), x + 52, y, x + w, y + LINE_H);
        pen.small((head ? "@@ " : "") + line.text().replace("\t", "    "), x + 53, y + 3, head ? c.of(1) : pen.ink());
        Draw.popScissor(pen.graphics());
    }

    static void number(final PagePen pen, final int number, final int right, final int y) {
        if (number > 0) {
            final String words = Integer.toString(number);
            Texts.scaled(pen.graphics(), pen.font(), words, right - Math.round(pen.font().width(words) * 0.67F), y + 3,
                    0.67F, pen.dim());
        }
    }

    /** When something was done: the hour today, the day before that. */
    static String when(final long at) {
        final Minecraft mc = Minecraft.getInstance();
        final long now = mc.level == null ? at : mc.level.getDayTime();
        return GameCalendar.day(at) == GameCalendar.day(now)
                ? String.format(Locale.ROOT, "%02d:%02d", GameCalendar.hourOf(at), GameCalendar.minuteOf(at)) : day(at);
    }

    /** The day of the world {@code at} falls on, today's too. */
    static String day(final long at) {
        return PagePen.say(KnotTexts.DAY.with(GameCalendar.day(at)));
    }

    private static int at(final int x, final int column) {
        return x + 10 + column * COLUMN;
    }

    private static void across(final PagePen pen, final int from, final int to, final int y, final int colour) {
        if (from != to) {
            pen.fill(Math.min(from, to), y, Math.abs(to - from) + 1, 1, colour);
        }
    }

    /**
     * Knot's colours: the bar along the top, what is written on it, its quieter words and the lines on it; the line
     * under the list in front; the branches', main's first; a remote's label and a tag's; what went; the grounds of a
     * line that came, one that went and a stretch's head; and a file that changed.
     */
    record Colours(int bar, int onBar, int barDim, int barLine, int front, int main, int second, int third, int fourth,
                   int fifth, int remote, int tag, int gone, int cameGround, int wentGround, int headGround,
                   int changed) {

        /** The colour of a branch, by its number; they come round again after the fifth. */
        int of(final int branch) {
            return switch (Math.floorMod(branch, 5)) {
                case 0 -> this.main;
                case 1 -> this.second;
                case 2 -> this.third;
                case 3 -> this.fourth;
                default -> this.fifth;
            };
        }
    }
}
