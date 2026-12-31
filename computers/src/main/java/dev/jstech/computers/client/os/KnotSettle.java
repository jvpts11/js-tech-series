/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.knot.KnotMerge;
import dev.jstech.computers.operation.payload.KnotStatePayload;
import dev.jstech.computers.writing.TextFace;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.UiContext;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import org.jetbrains.annotations.Nullable;

/**
 * A file two branches both changed, being settled: each side above as its own branch has it, the file as it will be
 * below, and at every place the two differ the choice between them. Once every place is settled the file can be
 * written in like any other.
 */
final class KnotSettle {

    private final Panel fields;
    private final WritingArea area = new WritingArea();
    private KnotStatePayload.Lines file = KnotStatePayload.Lines.NONE;
    /** For each stretch of the file, whose lines stay: null while nobody chose, for the ones there is a choice in. */
    private Boolean[] ours = {};
    private boolean written;
    private int scroll;
    private int[] marks = {};
    private static final int TOP_H = 20;
    private static final int SIDE_HEAD = 17;
    private static final int BAR_H = 22;
    private static final int LINE_H = 13;
    private static final int MOST_WORDS = 10;

    KnotSettle(final Panel fields) {
        this.fields = fields;
        fields.add(this.area);
        this.area.setVisible(false);
    }

    /** Whether it has a file to settle. */
    boolean open() {
        return !this.file.sides().isEmpty();
    }

    String name() {
        return this.file.file();
    }

    /** Takes the file the machine says is to be settled; what was chosen of the same one already stays. */
    void take(final KnotStatePayload.Lines lines) {
        if (lines.sides().equals(this.file.sides()) && lines.file().equals(this.file.file())) {
            return;
        }
        this.file = lines;
        this.ours = new Boolean[lines.sides().size()];
        this.written = false;
        this.area.setVisible(false);
        this.toNext();
    }

    /* Turns the file to the next place to choose at, with a couple of the lines before it. */
    private void toNext() {
        int line = 0;
        for (int i = 0; i < this.ours.length; i++) {
            final KnotMerge.Part part = this.file.sides().get(i);
            if (part.from() == KnotMerge.From.UNSETTLED && this.ours[i] == null) {
                this.scroll = Math.max(0, line - 2);
                return;
            }
            line += part.ours().size();
        }
    }

    /** The file as it was settled, or null while a place of it is not. */
    @Nullable
    String text() {
        return this.places() != this.settled() ? null : this.written ? this.area.text() : this.chosen();
    }

    /** Takes one side everywhere there is a choice. */
    void take(final boolean mine) {
        for (int i = 0; i < this.ours.length; i++) {
            if (this.file.sides().get(i).from() == KnotMerge.From.UNSETTLED) {
                this.ours[i] = mine;
            }
        }
        this.write();
    }

    int places() {
        return (int) this.file.sides().stream().filter(part -> part.from() == KnotMerge.From.UNSETTLED).count();
    }

    int settled() {
        return (int) Arrays.stream(this.ours).filter(Objects::nonNull).count();
    }

    /** Turns the two sides, or the file below them. */
    boolean scrolled(final double mouseX, final double mouseY, final double delta) {
        if (this.area.visible() && this.area.contains(mouseX, mouseY)) {
            return this.area.mouseScrolled(mouseX, mouseY, delta);
        }
        this.scroll = Math.max(0, this.scroll - (int) Math.signum(delta) * 3);
        return true;
    }

    void draw(final PagePen pen, final UiContext ctx, final int x, final int y, final int w, final int h,
              final boolean last, final Runnable leave, final Runnable keep) {
        final KnotPaint.Colours c = KnotPaint.colours(pen);
        final String mine = this.side(0).name();
        final String their = this.side(1).name();
        pen.fill(x, y, w, TOP_H, pen.soft());
        final String places = PagePen.say(KnotTexts.PLACES.with(this.settled(), this.places()));
        pen.small(pen.cut(PagePen.say(KnotTexts.BOTH_CHANGED.with(mine, their)), w - 30 - pen.smallW(places)), x + 9,
                y + 7, pen.ink());
        pen.smallTo(places, x + w - 9, y + 7, this.settled() == this.places() ? c.of(0) : c.of(3));
        pen.fill(x, y + TOP_H, w, 1, pen.line());
        final int top = y + TOP_H + 1;
        final int half = w / 2;
        final int sidesH = Math.max(46, (h - TOP_H - BAR_H - 16) / 2);
        this.side(pen, c, true, x, top, half, sidesH);
        this.side(pen, c, false, x + half + 1, top, w - half - 1, sidesH);
        pen.fill(x + half, top, 1, sidesH, pen.line());
        final int below = top + sidesH;
        pen.fill(x, below, w, 1, pen.line());
        pen.fill(x, below + 1, w, 15, PagePen.mix(pen.soft(), pen.ink(), 0.05));
        pen.strong(PagePen.say(KnotTexts.AS_IT_WILL_BE), x + 9, below + 5, pen.ink());
        final boolean all = this.settled() == this.places();
        pen.smallTo(PagePen.say(all ? KnotTexts.WRITE_IN_IT : KnotTexts.WRITE_AFTER), x + w - 9, below + 5, pen.dim());
        this.result(pen, ctx, c, x, below + 16, w, y + h - BAR_H - below - 16);
        final int foot = y + h - BAR_H;
        pen.fill(x, foot, w, BAR_H, pen.soft());
        pen.fill(x, foot, w, 1, pen.line());
        pen.button("settle.leave", x + 8, foot + 5, 84, PagePen.say(KnotTexts.LEAVE_MERGE), false, leave);
        final String keeps = PagePen.say(last ? KnotTexts.COMMIT_MERGE : KnotTexts.KEEP_FILE);
        if (all) {
            pen.button("settle.keep", x + w - 98, foot + 5, 90, keeps, true, keep);
        } else {
            pen.buttonOff(x + w - 98, foot + 5, 90, keeps);
        }
    }

    // the two sides

    private void side(final PagePen pen, final KnotPaint.Colours c, final boolean mine, final int x, final int y,
                      final int w, final int h) {
        final int colour = c.of(mine ? 0 : 1);
        final KnotStatePayload.Side side = this.side(mine ? 0 : 1);
        pen.fill(x, y, w, SIDE_HEAD, PagePen.mix(pen.page(), colour, 0.14));
        pen.glyph(KnotPaint.BRANCH, x + 7, y + 5, colour);
        final int named = pen.strong(pen.cut(side.name(), w - 150), x + 19, y + 6, pen.ink());
        final String who = PagePen.say(KnotTexts.BY_AT.with(side.author(), KnotPaint.when(side.at())));
        if (named + 24 + pen.smallW(who) < w - 60) {
            pen.smallTo(who, x + w - 60, y + 6, pen.dim());
        }
        pen.button(mine ? "take.ours" : "take.theirs", x + w - 54, y + 2, 48, PagePen.say(KnotTexts.TAKE_THIS), false,
                () -> this.take(mine));
        final int from = y + SIDE_HEAD;
        pen.fill(x, from, w, h - SIDE_HEAD, pen.page());
        Draw.pushScissor(pen.graphics(), x, from, x + w, y + h);
        int at = 0;
        int number = 0;
        for (final KnotMerge.Part part : this.file.sides()) {
            final List<String> lines = mine ? part.ours() : part.theirs();
            // A stretch only the other side touched reads here as it was before, which is what this side still has.
            final boolean lit = part.from() == KnotMerge.From.UNSETTLED
                    || part.from() == (mine ? KnotMerge.From.OURS : KnotMerge.From.THEIRS);
            for (final String line : lines) {
                number++;
                final int rowY = from + 3 + (at - this.scroll) * LINE_H;
                if (at >= this.scroll && rowY < y + h) {
                    if (lit) {
                        pen.fill(x, rowY, w, LINE_H, PagePen.mix(pen.page(), colour,
                                part.from() == KnotMerge.From.UNSETTLED ? 0.18 : 0.08));
                    }
                    KnotPaint.number(pen, number, x + 16, rowY);
                    pen.small(line.replace("\t", "    "), x + 23, rowY + 3, pen.ink());
                }
                at++;
            }
        }
        Draw.popScissor(pen.graphics());
    }

    private KnotStatePayload.Side side(final int which) {
        return which < this.file.theirs().size() ? this.file.theirs().get(which)
                : new KnotStatePayload.Side("", "", 0L);
    }

    // the file as it will be

    private void result(final PagePen pen, final UiContext ctx, final KnotPaint.Colours c, final int x, final int y,
                        final int w, final int h) {
        pen.fill(x, y, w, h, pen.page());
        if (this.written) {
            this.area.setVisible(true);
            this.area.setLetters(TextFace.SANS, Texts.SMALL, LINE_H);
            this.area.setLook(new WritingArea.Look(pen.page(), pen.ink(), pen.dim(), 0, PagePen.mix(pen.page(),
                    pen.accent(), 0.35), 0, 22, pen.page(), 4, 3, WritingArea.Bars.THIN, false,
                    line -> line < this.marks.length ? this.marks[line] : 0));
            this.area.setBounds(x, y, w, h);
            this.area.render(pen.graphics(), ctx);
            return;
        }
        this.area.setVisible(false);
        Draw.pushScissor(pen.graphics(), x, y, x + w, y + h);
        int at = 0;
        int number = 0;
        for (int i = 0; i < this.ours.length; i++) {
            final KnotMerge.Part part = this.file.sides().get(i);
            if (part.from() == KnotMerge.From.UNSETTLED && this.ours[i] == null) {
                final int rowY = y + 3 + (at - this.scroll) * LINE_H;
                number++;
                if (at >= this.scroll && rowY < y + h) {
                    this.choice(pen, c, part, i, number, x, rowY, w);
                }
                at++;
                continue;
            }
            final boolean mine = part.from() == KnotMerge.From.UNSETTLED ? this.ours[i]
                    : part.from() != KnotMerge.From.THEIRS;
            final int colour = part.from() == KnotMerge.From.BOTH ? 0 : c.of(mine ? 0 : 1);
            for (final String line : mine ? part.ours() : part.theirs()) {
                number++;
                final int rowY = y + 3 + (at - this.scroll) * LINE_H;
                if (at >= this.scroll && rowY < y + h) {
                    if (colour != 0) {
                        pen.fill(x, rowY, w, LINE_H, PagePen.mix(pen.page(), colour, 0.14));
                        pen.fill(x, rowY, 2, LINE_H, colour);
                    }
                    KnotPaint.number(pen, number, x + 18, rowY);
                    pen.small(line.replace("\t", "    "), x + 26, rowY + 3, pen.ink());
                }
                at++;
            }
        }
        Draw.popScissor(pen.graphics());
    }

    /* A place nobody chose at yet, on one line: what the two have in common of it, and a button for each side. */
    private void choice(final PagePen pen, final KnotPaint.Colours c, final KnotMerge.Part part, final int index,
                        final int number, final int x, final int y, final int w) {
        pen.fill(x, y, w, LINE_H, PagePen.mix(pen.page(), c.gone(), 0.14));
        pen.fill(x, y, 2, LINE_H, c.gone());
        KnotPaint.number(pen, number, x + 18, y);
        final String mine = this.side(0).name();
        final String their = this.side(1).name();
        final String[] apart = apart(part);
        final String one;
        final String other;
        final String told;
        if (apart != null) {
            pen.small(pen.cut(apart[0] + "?" + apart[3], w / 2), x + 26, y + 3, pen.ink());
            one = apart[1];
            other = apart[2];
            told = PagePen.say(KnotTexts.ON_EACH.with(one, mine, other, their));
        } else {
            pen.small("...", x + 26, y + 3, pen.ink());
            one = mine;
            other = their;
            told = PagePen.say(KnotTexts.LINES_ON_EACH.with(part.ours().size(), mine, part.theirs().size(), their));
        }
        final int buttons = x + w - 112;
        pen.smallTo(pen.cut(told, w / 2 - 60), buttons - 8, y + 3, c.gone());
        pen.button("choose." + index + ".ours", buttons, y, 48, pen.cut(one, 40), false,
                () -> this.choose(index, true));
        pen.button("choose." + index + ".theirs", buttons + 54, y, 48, pen.cut(other, 40), false,
                () -> this.choose(index, false));
    }

    private void choose(final int index, final boolean mine) {
        this.ours[index] = mine;
        this.toNext();
        this.write();
    }

    /* Once nothing is left to choose the file is one to write in. */
    private void write() {
        if (this.settled() != this.places()) {
            return;
        }
        final KnotPaint.Colours c = KnotPaint.settled();
        final List<Integer> colours = new ArrayList<>();
        for (int i = 0; i < this.ours.length; i++) {
            final KnotMerge.Part part = this.file.sides().get(i);
            final boolean mine = part.from() == KnotMerge.From.UNSETTLED ? this.ours[i]
                    : part.from() != KnotMerge.From.THEIRS;
            for (int line = 0; line < (mine ? part.ours() : part.theirs()).size(); line++) {
                colours.add(part.from() == KnotMerge.From.BOTH ? 0 : c.of(mine ? 0 : 1));
            }
        }
        this.marks = colours.stream().mapToInt(Integer::intValue).toArray();
        this.area.setPage(this.chosen(), null);
        this.written = true;
        this.fields.focus(this.area);
    }

    private String chosen() {
        final List<String> out = new ArrayList<>();
        for (int i = 0; i < this.ours.length; i++) {
            final KnotMerge.Part part = this.file.sides().get(i);
            final boolean mine = part.from() == KnotMerge.From.UNSETTLED ? this.ours[i]
                    : part.from() != KnotMerge.From.THEIRS;
            out.addAll(mine ? part.ours() : part.theirs());
        }
        return String.join("\n", out);
    }

    /* What two single lines share at each end, and what each has between, or null for what would not say much. */
    private static String @Nullable [] apart(final KnotMerge.Part part) {
        if (part.ours().size() != 1 || part.theirs().size() != 1) {
            return null;
        }
        final String one = part.ours().getFirst();
        final String other = part.theirs().getFirst();
        int head = 0;
        while (head < one.length() && head < other.length() && one.charAt(head) == other.charAt(head)) {
            head++;
        }
        int tail = 0;
        while (tail < one.length() - head && tail < other.length() - head
                && one.charAt(one.length() - 1 - tail) == other.charAt(other.length() - 1 - tail)) {
            tail++;
        }
        final String mine = one.substring(head, one.length() - tail);
        final String their = other.substring(head, other.length() - tail);
        return mine.length() > MOST_WORDS || their.length() > MOST_WORDS || mine.isEmpty() || their.isEmpty() ? null
                : new String[] {one.substring(0, head).replace("\t", "    "), mine, their,
                        one.substring(one.length() - tail)};
    }
}
