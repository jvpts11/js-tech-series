/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.writing.RichText;
import dev.jstech.computers.writing.TextAlign;
import dev.jstech.computers.writing.TextFace;
import dev.jstech.computers.writing.TextStyle;
import dev.jstech.computers.writing.WrappedRows;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.PointerShape;
import dev.jstech.core.client.gui.component.TextKeys;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.UiComponent;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.client.gui.logic.TextDocument;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntUnaryOperator;
import java.util.function.UnaryOperator;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * The page a text editor writes on, whichever system's it is: the lines, broken at the page's edge or not, with their
 * numbers beside them where the editor has them, letters each in a style of its own where the page keeps any, the
 * caret, what is selected and the page's bars. How it looks is the editor's to say ({@link Look}).
 */
final class WritingArea extends UiComponent {

    private final TextDocument doc = new TextDocument();
    /** How the page was written at the texts it lately had, so a change taken back brings its styles back too. */
    private final Map<String, RichText> styledBefore = new LinkedHashMap<>();
    private Runnable onEdit = () -> { };
    /** How the letters are written, or null on a page of plain text, which has nothing of the kind. */
    @Nullable
    private RichText rich;
    /** The text {@link #rich} is of. */
    private String followed = "";
    /** What the next letter typed is written in, and the letter it was settled at. */
    private TextStyle typing = TextStyle.PLAIN;
    private int typedAt = -1;
    /** Whether the styles are drawn; an editor of plain text keeps them and draws every letter alike. */
    private boolean showsStyles;
    private boolean wraps = true;
    private boolean overstrike;
    private boolean restoring;
    private TextFace face = TextFace.SANS;
    private float size = Texts.SMALL;
    private int pitch = 11;
    private Look look = Look.BARE;
    /** The rows as they were last laid out, and what they were laid out for. */
    private List<Placed> rows = List.of();
    private int[] lineStarts = {0};
    private int tall;
    private float widest;
    private Object laidFor = "";
    @Nullable
    private Font font;
    /** How far the page is turned, down and across, in pixels. */
    private int scroll;
    private int shift;
    /** Where the caret was when the page was last turned to it. */
    private int followedLine = -1;
    private int followedCol = -1;
    /** Where across the arrows up and down keep to, or less than nought. */
    private int wish = -1;
    private long pressedAt;
    private int pressedOn = -1;
    /** What the pointer holds: the text, the bar at the side or the one at the foot. */
    private Grip grip = Grip.NONE;
    private int gripAt;

    /** How wide a bar with its arrows is, and one without. */
    static final int BAR = 11;
    private static final int SLIM = 3;
    private static final int WIDE = 7;
    private static final int LEAST_THUMB = 8;
    private static final int KEPT_STYLES = 40;
    private static final long TWICE_MS = 300L;
    private static final int TURN = 3;
    private static final float USUAL = TextStyle.USUAL;
    private static final ResourceLocation THIN = ResourceLocation.withDefaultNamespace("uniform");
    private static final String[] UP = {"..X..", ".XXX.", "XXXXX"};
    private static final String[] DOWN = {"XXXXX", ".XXX.", "..X.."};
    private static final String[] BACK = {"..X", ".XX", "XXX", ".XX", "..X"};
    private static final String[] ON = {"X..", "XX.", "XXX", "XX.", "X.."};

    /** How the page shows where it is turned to. */
    enum Bars {
        /** Bars as wide as a button, an arrow at each end, seen whether there is anything to turn to or not. */
        ARROWS,
        /** A thin mark along the edge while the page is longer than its room. */
        THIN,
        /** The system's own handle along the edge, with no arrows, while the page is longer than its room. */
        HANDLE
    }

    /** What the pointer took hold of. */
    private enum Grip {
        NONE,
        TEXT,
        SIDE,
        FOOT
    }

    /**
     * How a page looks.
     *
     * @param paper     its ground
     * @param ink       its letters where they have no colour of their own
     * @param quiet     its line numbers
     * @param here      the ground of the line the caret is on, or 0 for none
     * @param chosen    the ground of what is selected
     * @param onChosen  the letters on it, or 0 to keep their own
     * @param gutter    how wide the column of numbers is, or 0 for none
     * @param margin    the ground of that column
     * @param pad       how far the letters keep from the edge
     * @param head      how far under the top the first line begins
     * @param bars      its bars
     * @param framed    whether the system's own edge of a field runs round it
     * @param marks     the colour of the mark beside a line, or 0 for none
     */
    record Look(int paper, int ink, int quiet, int here, int chosen, int onChosen, int gutter, int margin, int pad,
                int head, Bars bars, boolean framed, IntUnaryOperator marks) {

        static final Look BARE = new Look(0xFF << 24 | 0xFFFFFF, 0xFF << 24, 0xFF << 24 | 0x808080, 0,
                0xFF << 24 | 0xB4D0F8, 0, 0, 0xFF << 24 | 0xFFFFFF, 4, 3, Bars.THIN, true, line -> 0);

        /** The same with what is selected on another ground, its letters in {@code letters} or, for 0, in their own. */
        Look choosing(final int ground, final int letters) {
            return new Look(this.paper, this.ink, this.quiet, this.here, ground, letters, this.gutter, this.margin,
                    this.pad, this.head, this.bars, this.framed, this.marks);
        }

        /** The same with the column of numbers on a ground of its own. */
        Look numbered(final int ground) {
            return new Look(this.paper, this.ink, this.quiet, this.here, this.chosen, this.onChosen, this.gutter,
                    ground, this.pad, this.head, this.bars, this.framed, this.marks);
        }

        /** The same on another paper. */
        Look on(final int sheet) {
            return new Look(sheet, this.ink, this.quiet, this.here, this.chosen, this.onChosen, this.gutter, sheet,
                    this.pad, this.head, this.bars, this.framed, this.marks);
        }
    }

    /** A row where it stands on the page: how far down, how tall, and how far in for the side it keeps to. */
    private record Placed(WrappedRows.Row row, int y, int h, float x, float w) {
    }

    TextDocument document() {
        return this.doc;
    }

    String text() {
        return this.doc.text();
    }

    /** Puts a page in place of the one there was, turned to its top; {@code styles} is null for one of plain text. */
    void setPage(final String text, @Nullable final RichText styles) {
        this.doc.setText(text);
        this.rich = styles;
        this.followed = text;
        this.styledBefore.clear();
        this.typedAt = -1;
        this.scroll = 0;
        this.shift = 0;
        this.followedLine = 0;
        this.followedCol = 0;
        this.laidFor = "";
    }

    /** Runs after every change to the page, its words or their styles. */
    void setOnEdit(final Runnable action) {
        this.onEdit = action;
    }

    @Nullable
    RichText rich() {
        return this.rich;
    }

    /** Writes the letters there are in other styles, or for null as the plain text they are from now on. */
    void setStyles(@Nullable final RichText styles) {
        this.rich = styles;
        this.followed = this.doc.text();
        this.styledBefore.clear();
        this.typedAt = -1;
    }

    void setShowsStyles(final boolean value) {
        this.showsStyles = value;
    }

    boolean wraps() {
        return this.wraps;
    }

    void setWraps(final boolean value) {
        this.wraps = value;
        this.shift = 0;
    }

    boolean overstrike() {
        return this.overstrike;
    }

    void setOverstrike(final boolean value) {
        this.overstrike = value;
    }

    TextFace face() {
        return this.face;
    }

    /** What plain letters are written in, how large, and how far a line stands under the last. */
    void setLetters(final TextFace which, final float scale, final int step) {
        this.face = which;
        this.size = scale;
        this.pitch = step;
    }

    void setLook(final Look value) {
        this.look = value;
    }

    // what is done to the page

    /** Has something done to the document as one change of the page's. */
    void change(final Runnable what) {
        this.doc.breakUndo();
        final long before = this.doc.revision();
        what.run();
        this.doc.breakUndo();
        if (this.doc.revision() != before) {
            this.changed();
        }
    }

    void undo() {
        this.press(GLFW.GLFW_KEY_Z, GLFW.GLFW_MOD_CONTROL);
    }

    void redo() {
        this.press(GLFW.GLFW_KEY_Y, GLFW.GLFW_MOD_CONTROL);
    }

    void cut() {
        TextKeys.cut(this.doc, this::changed);
    }

    void copy() {
        TextKeys.copy(this.doc);
    }

    void paste() {
        TextKeys.paste(this.doc, this::changed);
    }

    /** Writes words at the caret, over what is selected. */
    void write(final String words) {
        this.change(() -> this.doc.insertText(words));
    }

    /** Selects from one letter of the whole text to before another, and turns the page to it. */
    void select(final int from, final int to) {
        final TextDocument.Spot a = this.spot(from);
        final TextDocument.Spot b = this.spot(to);
        this.doc.select(a.line(), a.col(), b.line(), b.col());
    }

    /** Which letter of the whole text the caret stands before. */
    int caret() {
        return this.offset(this.doc.cursorLine(), this.doc.cursorCol());
    }

    /** Where what is selected begins and ends in the whole text; both the caret where nothing is. */
    int[] selection() {
        final TextDocument.Spot from = this.doc.selectionStart();
        final TextDocument.Spot to = this.doc.selectionEnd();
        return new int[] {this.offset(from.line(), from.col()), this.offset(to.line(), to.col())};
    }

    /** The style of what is selected, or the one the next letter comes in. */
    TextStyle styleNow() {
        if (this.rich == null) {
            return TextStyle.PLAIN;
        }
        if (this.doc.hasSelection()) {
            return this.rich.styleAt(this.selection()[0]);
        }
        final int at = this.caret();
        if (at != this.typedAt) {
            this.typing = this.rich.styleAt(Math.max(0, at - 1));
            this.typedAt = at;
        }
        return this.typing;
    }

    /** Changes the style of what is selected, or of what is typed next. */
    void style(final UnaryOperator<TextStyle> change) {
        if (this.rich == null) {
            return;
        }
        if (this.doc.hasSelection()) {
            final int[] chosen = this.selection();
            this.rich = this.rich.styled(chosen[0], chosen[1], change);
            this.onEdit.run();
        } else {
            this.typing = change.apply(this.styleNow());
            this.typedAt = this.caret();
        }
    }

    /** Which side the caret's line keeps to. */
    TextAlign alignNow() {
        return this.rich == null ? TextAlign.LEFT : this.rich.alignOf(this.doc.selectionStart().line());
    }

    /** Keeps the caret's line, or every one selected, to a side. */
    void align(final TextAlign side) {
        if (this.rich != null) {
            this.rich = this.rich.aligned(this.doc.selectionStart().line(), this.doc.selectionEnd().line(), side);
            this.onEdit.run();
        }
    }

    /** The first line there is anything of on the page as it is turned. */
    int firstLine() {
        for (final Placed one : this.rows) {
            if (one.y() + one.h() > this.scroll) {
                return one.row().line();
            }
        }
        return 0;
    }

    /** Turns the page so that a line is its first, as a reader left it. */
    void showFrom(final int line) {
        this.followedLine = this.doc.cursorLine();
        this.followedCol = this.doc.cursorCol();
        for (final Placed one : this.rows) {
            if (one.row().line() == line) {
                this.scroll = one.y();
                return;
            }
        }
        this.scroll = line * this.pitch;
    }

    // drawing

    @Override
    public boolean focusable() {
        return true;
    }

    @Override
    public boolean takesTyping() {
        return true;
    }

    @Override
    public void render(final GuiGraphics g, final UiContext ctx) {
        this.font = ctx.font();
        if (this.hovered(ctx)) {
            PointerShape.ask(PointerShape.TEXT);
        }
        if (this.look.framed()) {
            // The caret says well enough that it takes what is typed; an edge lit for hours would only shout it.
            ctx.skin().field(g, this.x(), this.y(), this.width(), this.height(), false);
        }
        final int edge = this.look.framed() ? 1 : 0;
        g.fill(this.x() + edge, this.y() + edge, this.right() - edge, this.bottom() - edge, this.look.paper());
        this.lay();
        this.follow();
        final int left = this.x() + edge;
        final int top = this.y() + edge;
        if (this.look.gutter() > 0) {
            g.fill(left, top, left + this.look.gutter(), top + this.shownH(), this.look.margin());
        }
        Draw.pushScissor(g, left, top, left + this.shownW() + this.look.gutter(), top + this.shownH());
        final int caretRow = this.rowOf(this.doc.cursorLine(), this.doc.cursorCol());
        for (int i = 0; i < this.rows.size(); i++) {
            final Placed one = this.rows.get(i);
            final int at = top + this.look.head() + one.y() - this.scroll;
            if (at + one.h() < top) {
                continue;
            }
            if (at > top + this.shownH()) {
                break;
            }
            this.beside(g, one, left, at);
        }
        Draw.popScissor(g);
        final int textX = left + this.look.gutter();
        Draw.pushScissor(g, textX, top, textX + this.shownW(), top + this.shownH());
        for (int i = 0; i < this.rows.size(); i++) {
            final Placed one = this.rows.get(i);
            final int at = top + this.look.head() + one.y() - this.scroll;
            if (at + one.h() >= top && at <= top + this.shownH()) {
                this.row(g, one, textX, at, i == caretRow);
            }
        }
        Draw.popScissor(g);
        this.bars(g, ctx);
    }

    /** The number of a line and its mark, in the column beside the text. */
    private void beside(final GuiGraphics g, final Placed one, final int left, final int at) {
        final int line = one.row().line();
        final int mark = this.look.marks().applyAsInt(line);
        if (this.look.gutter() <= 0) {
            return;
        }
        if (one.row().from() == 0) {
            final String number = Integer.toString(line + 1);
            final int wide = Texts.smallWidth(this.font, number);
            Texts.small(g, this.font, number, left + this.look.gutter() - 7 - wide, at + this.drop(one),
                    this.look.quiet());
        }
        if (mark != 0) {
            g.fill(left + this.look.gutter() - 3, at, left + this.look.gutter() - 1, at + one.h(), mark);
        }
    }

    private void row(final GuiGraphics g, final Placed one, final int textX, final int at, final boolean here) {
        final WrappedRows.Row row = one.row();
        final float x = textX + this.look.pad() + one.x() - this.shift;
        final int y = at + this.drop(one);
        if (row.line() == this.doc.cursorLine() && this.look.here() != 0 && !this.doc.hasSelection()) {
            g.fill(textX, at, textX + this.shownW(), at + one.h(), this.look.here());
        }
        final int[] chosen = this.chosenOn(row);
        if (chosen != null) {
            final int from = Math.round(x + this.width(row.line(), row.from(), chosen[0]));
            final int to = Math.round(x + this.width(row.line(), row.from(), chosen[1])) + chosen[2];
            g.fill(from, at, Math.max(to, from + 1), at + one.h(), this.look.chosen());
        }
        this.letters(g, row, x, y, chosen);
        if (here && this.isFocused()) {
            final int cx = Math.round(x + this.width(row.line(), row.from(),
                    Math.max(row.from(), Math.min(row.to(), this.doc.cursorCol()))));
            final int wide = this.overstrike ? 4 : 1;
            g.fill(cx, this.overstrike ? at + one.h() - 2 : at + 1, cx + wide, at + one.h() - (this.overstrike ? 0 : 1),
                    this.look.ink());
        }
    }

    /** The letters of a row, those selected in the ink that is read on their ground. */
    private void letters(final GuiGraphics g, final WrappedRows.Row row, final float x, final int y,
                         final int @Nullable [] chosen) {
        final String line = this.doc.line(row.line());
        final boolean cut = chosen != null && this.look.onChosen() != 0;
        final int[] cuts = cut ? new int[] {row.from(), chosen[0], chosen[1], row.to()}
                : new int[] {row.from(), row.to()};
        for (int i = 0; i + 1 < cuts.length; i++) {
            final int from = cuts[i];
            final int to = cuts[i + 1];
            if (from >= to) {
                continue;
            }
            final int ink = cut && i == 1 ? this.look.onChosen() : 0;
            if (!this.styled()) {
                this.piece(g, line.substring(from, to), TextStyle.PLAIN.withFace(this.face), this.size,
                        x + this.width(row.line(), row.from(), from), y, ink);
                continue;
            }
            int at = from;
            for (final RichText.Run run : this.rich.between(this.lineStarts[row.line()] + from,
                    this.lineStarts[row.line()] + to)) {
                // Letters of different sizes stand on one line at their feet.
                final float scale = this.scaleOf(run.style());
                final int foot = Math.round((this.largest(row) - scale) * 8);
                this.piece(g, line.substring(at, at + run.length()), run.style(), scale,
                        x + this.width(row.line(), row.from(), at), y + foot, ink);
                at += run.length();
            }
        }
    }

    private void piece(final GuiGraphics g, final String words, final TextStyle style, final float scale,
                       final float x, final int y, final int forced) {
        final Component drawn = component(words, style);
        final int ink = forced != 0 ? forced : style.colour() == TextStyle.INK ? this.look.ink()
                : 0xFF << 24 | style.colour();
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(scale, scale, 1.0F);
        if (style.shadow()) {
            Draw.text(g, this.font, drawn, 1, 1, PagePen.mix(ink, this.look.paper(), 0.6));
        }
        if (style.outline()) {
            for (int side = 0; side < 4; side++) {
                Draw.text(g, this.font, drawn, side == 0 ? -1 : side == 1 ? 1 : 0, side == 2 ? -1 : side == 3 ? 1 : 0,
                        ink);
            }
            Draw.text(g, this.font, drawn, 0, 0, this.look.paper());
        } else {
            Draw.text(g, this.font, drawn, 0, 0, ink);
        }
        g.pose().popPose();
    }

    private void bars(final GuiGraphics g, final UiContext ctx) {
        final int room = this.shownH() - this.look.head();
        if (this.look.bars() != Bars.ARROWS) {
            if (this.tall > room) {
                final int at = this.y() + 2 + this.thumbAt(this.scroll, this.tall, room, this.height() - 4);
                final int long2 = this.thumb(this.tall, room, this.height() - 4);
                if (this.look.bars() == Bars.HANDLE) {
                    ctx.skin().scrollThumb(g, this.right() - 1 - WIDE, at, WIDE, long2);
                } else {
                    g.fill(this.right() - 1 - SLIM, at, this.right() - 1, at + long2, this.look.quiet());
                }
            }
            return;
        }
        final int edge = this.look.framed() ? 1 : 0;
        final int bx = this.right() - edge - BAR;
        final int by = this.y() + edge;
        final int h = this.shownH();
        final int track = PagePen.mix(ctx.skin().windowBg(), this.look.paper(), 0.5);
        g.fill(bx, by, bx + BAR, by + h, track);
        this.arrow(g, ctx, bx, by, UP);
        this.arrow(g, ctx, bx, by + h - BAR, DOWN);
        if (this.tall > room) {
            final int long2 = h - 2 * BAR;
            ctx.skin().scrollThumb(g, bx, by + BAR + this.thumbAt(this.scroll, this.tall, room, long2), BAR,
                    this.thumb(this.tall, room, long2));
        }
        if (this.wraps) {
            return;
        }
        final int fy = by + h;
        final int w = this.shownW() + this.look.gutter();
        g.fill(this.x() + edge, fy, this.x() + edge + w, fy + BAR, track);
        this.arrow(g, ctx, this.x() + edge, fy, BACK);
        this.arrow(g, ctx, this.x() + edge + w - BAR, fy, ON);
        g.fill(bx, fy, bx + BAR, fy + BAR, ctx.skin().windowBg());
        final int across = this.shownW() - 2 * this.look.pad();
        if (this.widest > across) {
            final int wide = w - 2 * BAR;
            ctx.skin().scrollThumb(g, this.x() + edge + BAR + this.thumbAt(this.shift, Math.round(this.widest),
                    across, wide), fy, this.thumb(Math.round(this.widest), across, wide), BAR);
        }
    }

    private void arrow(final GuiGraphics g, final UiContext ctx, final int x, final int y, final String[] sign) {
        ctx.skin().button(g, this.font, x, y, BAR, BAR, "", false, false, false);
        final int left = x + (BAR - sign[0].length()) / 2;
        for (int r = 0; r < sign.length; r++) {
            for (int c = 0; c < sign[r].length(); c++) {
                if (sign[r].charAt(c) == 'X') {
                    final int at = y + (BAR - sign.length) / 2 + r;
                    g.fill(left + c, at, left + c + 1, at + 1, this.look.ink());
                }
            }
        }
    }

    // the pointer and the keys

    @Override
    public boolean mouseClicked(final double mx, final double my, final int button) {
        if (this.font == null) {
            return true;
        }
        this.wish = -1;
        if (button == 0 && this.onBar(mx, my)) {
            return true;
        }
        final int[] at = this.letterAt(mx, my);
        if (button != 0) {
            // The other button keeps what is selected, for the menu it brings up.
            if (!this.doc.hasSelection()) {
                this.doc.setCursor(at[0], at[1]);
            }
            return true;
        }
        final int on = this.offset(at[0], at[1]);
        final long now = Util.getMillis();
        if (on == this.pressedOn && now - this.pressedAt < TWICE_MS) {
            this.selectWord(at[0], at[1]);
            this.pressedOn = -1;
            return true;
        }
        this.pressedOn = on;
        this.pressedAt = now;
        this.doc.setCursor(at[0], at[1], Screen.hasShiftDown());
        this.grip = Grip.TEXT;
        return true;
    }

    @Override
    public boolean mouseDragged(final double mx, final double my, final int button) {
        switch (this.grip) {
            case TEXT -> {
                final int[] at = this.letterAt(mx, my);
                this.doc.setCursor(at[0], at[1], true);
            }
            case SIDE -> this.scroll = this.draggedTo((int) my - this.gripAt - this.y() - BAR, this.tall,
                    this.shownH() - this.look.head(), this.look.bars() == Bars.ARROWS ? this.shownH() - 2 * BAR
                            : this.height() - 4);
            case FOOT -> this.shift = this.draggedTo((int) mx - this.gripAt - this.x() - BAR,
                    Math.round(this.widest), this.shownW() - 2 * this.look.pad(),
                    this.shownW() + this.look.gutter() - 2 * BAR);
            case NONE -> {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean mouseReleased(final double mx, final double my, final int button) {
        final boolean held = this.grip != Grip.NONE;
        this.grip = Grip.NONE;
        return held;
    }

    @Override
    public boolean mouseScrolled(final double mx, final double my, final double delta) {
        if (Screen.hasShiftDown() && !this.wraps) {
            this.shift = this.within(this.shift - (int) Math.signum(delta) * 24, Math.round(this.widest),
                    this.shownW() - 2 * this.look.pad());
            return true;
        }
        this.turn(-(int) Math.signum(delta) * TURN * this.pitch);
        return true;
    }

    @Override
    public boolean charTyped(final char c) {
        if (!this.isFocused()) {
            return false;
        }
        this.wish = -1;
        this.styleNow();
        if (this.overstrike && c >= 32 && !this.doc.hasSelection()
                && this.doc.cursorCol() < this.doc.line(this.doc.cursorLine()).length()) {
            this.doc.delete();
        }
        TextKeys.typed(this.doc, c, this::changed);
        return true;
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        if (!this.isFocused()) {
            return false;
        }
        this.styleNow();
        this.press(key, modifiers);
        return true;
    }

    private void press(final int key, final int modifiers) {
        final boolean select = (modifiers & GLFW.GLFW_MOD_SHIFT) != 0;
        if ((modifiers & GLFW.GLFW_MOD_CONTROL) == 0 && this.moved(key, select)) {
            return;
        }
        this.wish = -1;
        if (key == GLFW.GLFW_KEY_INSERT && modifiers == 0) {
            this.overstrike = !this.overstrike;
            return;
        }
        this.restoring = (modifiers & GLFW.GLFW_MOD_CONTROL) != 0
                && (key == GLFW.GLFW_KEY_Z || key == GLFW.GLFW_KEY_Y);
        TextKeys.pressed(this.doc, key, modifiers, this::changed);
        this.restoring = false;
    }

    /** Goes by the rows that are seen, where a line may be on several; false for a key that goes nowhere. */
    private boolean moved(final int key, final boolean select) {
        if (this.rows.isEmpty() || this.font == null) {
            return false;
        }
        this.lay();
        final int here = this.rowOf(this.doc.cursorLine(), this.doc.cursorCol());
        final WrappedRows.Row row = this.rows.get(here).row();
        final int page = Math.max(1, (this.shownH() - this.look.head()) / this.pitch - 1);
        switch (key) {
            case GLFW.GLFW_KEY_UP -> this.toRow(here - 1, select);
            case GLFW.GLFW_KEY_DOWN -> this.toRow(here + 1, select);
            case GLFW.GLFW_KEY_PAGE_UP -> this.toRow(Math.max(0, here - page), select);
            case GLFW.GLFW_KEY_PAGE_DOWN -> this.toRow(Math.min(this.rows.size() - 1, here + page), select);
            case GLFW.GLFW_KEY_HOME -> {
                this.wish = -1;
                this.doc.setCursor(row.line(), row.from(), select);
            }
            case GLFW.GLFW_KEY_END -> {
                this.wish = -1;
                final boolean last = row.to() == this.doc.line(row.line()).length();
                this.doc.setCursor(row.line(), last ? row.to() : Math.max(row.from(), row.to() - 1), select);
            }
            default -> {
                return false;
            }
        }
        return true;
    }

    private void toRow(final int index, final boolean select) {
        if (this.wish < 0) {
            final Placed from = this.rows.get(this.rowOf(this.doc.cursorLine(), this.doc.cursorCol()));
            this.wish = Math.round(from.x() + this.width(from.row().line(), from.row().from(), this.doc.cursorCol()));
        }
        if (index < 0) {
            this.doc.setCursor(0, 0, select);
        } else if (index >= this.rows.size()) {
            this.doc.setCursor(this.doc.lineCount() - 1, this.doc.line(this.doc.lineCount() - 1).length(), select);
        } else {
            final Placed to = this.rows.get(index);
            this.doc.setCursor(to.row().line(), this.colAt(to, this.wish), select);
        }
    }

    private void selectWord(final int line, final int col) {
        final String text = this.doc.line(line);
        int from = Math.min(col, text.length());
        int to = from;
        while (from > 0 && Character.isLetterOrDigit(text.charAt(from - 1))) {
            from--;
        }
        while (to < text.length() && Character.isLetterOrDigit(text.charAt(to))) {
            to++;
        }
        this.doc.select(line, from, line, to);
    }

    /** A press on one of the page's bars: an arrow turns it a line, the thumb is held, the rest turns it a page. */
    private boolean onBar(final double mx, final double my) {
        final int edge = this.look.framed() ? 1 : 0;
        final int room = this.shownH() - this.look.head();
        if (this.look.bars() != Bars.ARROWS) {
            if (mx < this.right() - 2 - (this.look.bars() == Bars.HANDLE ? WIDE : SLIM) || this.tall <= room) {
                return false;
            }
            this.grip = Grip.SIDE;
            this.gripAt = this.thumb(this.tall, room, this.height() - 4) / 2 - BAR;
            return true;
        }
        final int by = this.y() + edge;
        if (mx >= this.right() - edge - BAR && my < by + this.shownH()) {
            final int thumb = by + BAR + this.thumbAt(this.scroll, this.tall, room, this.shownH() - 2 * BAR);
            final int long2 = this.thumb(this.tall, room, this.shownH() - 2 * BAR);
            if (my < by + BAR) {
                this.turn(-this.pitch);
            } else if (my >= by + this.shownH() - BAR) {
                this.turn(this.pitch);
            } else if (this.tall > room && my >= thumb && my < thumb + long2) {
                this.grip = Grip.SIDE;
                this.gripAt = (int) my - thumb;
            } else {
                this.turn(my < thumb ? -room : room);
            }
            return true;
        }
        if (this.wraps || my < by + this.shownH()) {
            return false;
        }
        final int left = this.x() + edge;
        final int across = this.shownW() - 2 * this.look.pad();
        final int whole = Math.round(this.widest);
        final int track = this.shownW() + this.look.gutter() - 2 * BAR;
        final int thumb = left + BAR + this.thumbAt(this.shift, whole, across, track);
        if (mx < left + BAR) {
            this.shift = this.within(this.shift - 12, whole, across);
        } else if (mx >= left + track + BAR) {
            this.shift = this.within(this.shift + 12, whole, across);
        } else if (whole > across && mx >= thumb && mx < thumb + this.thumb(whole, across, track)) {
            this.grip = Grip.FOOT;
            this.gripAt = (int) mx - thumb;
        }
        return true;
    }

    // the page's measure

    /** The words changed: their styles follow them, and whoever watches the page is told. */
    private void changed() {
        if (this.rich != null) {
            final String now = this.doc.text();
            final RichText then = this.restoring ? this.styledBefore.get(now) : null;
            this.styledBefore.put(this.followed, this.rich);
            if (this.styledBefore.size() > KEPT_STYLES) {
                this.styledBefore.remove(this.styledBefore.keySet().iterator().next());
            }
            this.rich = then != null ? then : this.rich.following(this.followed, now, this.typing);
            this.followed = now;
            this.typedAt = -1;
        }
        this.onEdit.run();
    }

    private boolean styled() {
        return this.showsStyles && this.rich != null;
    }

    private void lay() {
        final int room = this.wraps ? Math.max(20, this.shownW() - 2 * this.look.pad() - 1) : 0;
        final Object now = List.of(this.doc.revision(), room, this.size, this.pitch, this.face, this.styled(),
                System.identityHashCode(this.rich));
        if (now.equals(this.laidFor)) {
            return;
        }
        this.laidFor = now;
        final int[] starts = new int[this.doc.lineCount()];
        int at = 0;
        for (int i = 0; i < starts.length; i++) {
            starts[i] = at;
            at += this.doc.line(i).length() + 1;
        }
        this.lineStarts = starts;
        final List<Placed> out = new ArrayList<>();
        int y = 0;
        float most = 0;
        for (int i = 0; i < starts.length; i++) {
            for (final WrappedRows.Row row : WrappedRows.of(i, this.doc.line(i), room, this::width)) {
                final float wide = this.width(i, row.from(), row.to());
                final int h = this.styled() ? Math.round(this.pitch * this.largest(row) / this.size) : this.pitch;
                final TextAlign side = this.styled() ? this.rich.alignOf(i) : TextAlign.LEFT;
                final float over = Math.max(0, this.shownW() - 2 * this.look.pad() - 1 - wide);
                out.add(new Placed(row, y, h, side == TextAlign.LEFT ? 0 : side == TextAlign.RIGHT ? over : over / 2,
                        wide));
                y += h;
                most = Math.max(most, wide + 2);
            }
        }
        this.rows = out;
        this.tall = y + this.look.head();
        this.widest = most;
    }

    /** Turns the page to the caret once it moved, and lets a page turned by hand be until then. */
    private void follow() {
        final int line = this.doc.cursorLine();
        final int col = this.doc.cursorCol();
        final int room = this.shownH() - this.look.head();
        if (line != this.followedLine || col != this.followedCol) {
            this.followedLine = line;
            this.followedCol = col;
            final Placed one = this.rows.get(this.rowOf(line, col));
            if (one.y() < this.scroll) {
                this.scroll = one.y();
            } else if (one.y() + one.h() > this.scroll + room) {
                this.scroll = one.y() + one.h() - room;
            }
            final int across = this.shownW() - 2 * this.look.pad();
            final int cx = Math.round(this.width(line, one.row().from(), col));
            if (this.wraps) {
                this.shift = 0;
            } else if (cx < this.shift) {
                this.shift = cx;
            } else if (cx > this.shift + across - 2) {
                this.shift = cx - across + 2;
            }
        }
        this.scroll = this.within(this.scroll, this.tall, room);
    }

    private void turn(final int by) {
        this.scroll = this.within(this.scroll + by, this.tall, this.shownH() - this.look.head());
    }

    private int within(final int at, final int whole, final int room) {
        return Math.max(0, Math.min(at, whole - room));
    }

    private int thumb(final int whole, final int room, final int track) {
        return Math.max(LEAST_THUMB, Math.min(track, track * room / Math.max(1, whole)));
    }

    private int thumbAt(final int at, final int whole, final int room, final int track) {
        return (track - this.thumb(whole, room, track)) * at / Math.max(1, whole - room);
    }

    private int draggedTo(final int thumbAt, final int whole, final int room, final int track) {
        return this.within(thumbAt * (whole - room) / Math.max(1, track - this.thumb(whole, room, track)), whole, room);
    }

    /** How wide the text's part is, its numbers and its bar left out. */
    private int shownW() {
        final int edge = this.look.framed() ? 2 : 0;
        return this.width() - edge - this.look.gutter() - switch (this.look.bars()) {
            case ARROWS -> BAR;
            case HANDLE -> WIDE + 2;
            case THIN -> 0;
        };
    }

    private int shownH() {
        final int edge = this.look.framed() ? 2 : 0;
        return this.height() - edge - (this.look.bars() == Bars.ARROWS && !this.wraps ? BAR : 0);
    }

    /** How far under a row's top its letters begin. */
    private int drop(final Placed one) {
        return Math.max(1, Math.round((one.h() - (this.styled() ? this.largest(one.row()) : this.size) * 8) / 2));
    }

    private float scaleOf(final TextStyle style) {
        return this.size * style.size() / USUAL;
    }

    private float largest(final WrappedRows.Row row) {
        float most = 0;
        final int start = this.lineStarts[row.line()];
        for (final RichText.Run run : this.rich.between(start + row.from(), start + Math.max(row.to(), row.from() + 1))) {
            most = Math.max(most, this.scaleOf(run.style()));
        }
        return most == 0 ? this.size : most;
    }

    /** How wide the letters of a line are from one to before another. */
    private float width(final int line, final int from, final int to) {
        if (this.font == null || to <= from) {
            return 0;
        }
        final String text = this.doc.line(line);
        final int end = Math.min(to, text.length());
        if (!this.styled()) {
            return end <= from ? 0 : this.font.width(component(text.substring(from, end),
                    TextStyle.PLAIN.withFace(this.face))) * this.size;
        }
        float wide = 0;
        int at = from;
        for (final RichText.Run run : this.rich.between(this.lineStarts[line] + from, this.lineStarts[line] + end)) {
            wide += this.font.width(component(text.substring(at, at + run.length()), run.style()))
                    * this.scaleOf(run.style());
            at += run.length();
        }
        return wide;
    }

    private static Component component(final String words, final TextStyle style) {
        Style worn = Style.EMPTY;
        if (style.bold()) {
            worn = worn.withBold(true);
        }
        if (style.italic()) {
            worn = worn.withItalic(true);
        }
        if (style.underline()) {
            worn = worn.withUnderlined(true);
        }
        if (style.face() == TextFace.MONO) {
            worn = worn.withFont(THIN);
        }
        return Component.literal(words).withStyle(worn);
    }

    /** What is selected of a row: from, to, and how far past its last letter the break it ends with shows. */
    private int @Nullable [] chosenOn(final WrappedRows.Row row) {
        if (!this.doc.hasSelection()) {
            return null;
        }
        final TextDocument.Spot from = this.doc.selectionStart();
        final TextDocument.Spot to = this.doc.selectionEnd();
        if (row.line() < from.line() || row.line() > to.line()) {
            return null;
        }
        final int begins = Math.max(row.from(), row.line() == from.line() ? from.col() : 0);
        final int ends = Math.min(row.to(), row.line() == to.line() ? to.col() : row.to());
        final boolean past = row.line() < to.line() && row.to() == this.doc.line(row.line()).length();
        return begins > ends || begins == ends && !past ? null : new int[] {begins, ends, past ? 3 : 0};
    }

    private int rowOf(final int line, final int col) {
        int found = 0;
        for (int i = 0; i < this.rows.size(); i++) {
            final WrappedRows.Row row = this.rows.get(i).row();
            if (row.line() > line || row.line() == line && row.from() > col) {
                break;
            }
            found = i;
        }
        return found;
    }

    /** The letter a point is nearest to, as its line and its place on it. */
    private int[] letterAt(final double mx, final double my) {
        final int edge = this.look.framed() ? 1 : 0;
        final int down = (int) my - this.y() - edge - this.look.head() + this.scroll;
        Placed on = this.rows.getFirst();
        for (final Placed one : this.rows) {
            if (one.y() > down) {
                break;
            }
            on = one;
        }
        final int across = (int) mx - this.x() - edge - this.look.gutter() - this.look.pad() + this.shift;
        return new int[] {on.row().line(), this.colAt(on, across)};
    }

    private int colAt(final Placed one, final int across) {
        final WrappedRows.Row row = one.row();
        int col = row.from();
        float at = one.x();
        while (col < row.to()) {
            final float next = one.x() + this.width(row.line(), row.from(), col + 1);
            if ((at + next) / 2 > across) {
                break;
            }
            at = next;
            col++;
        }
        // The end of a row that goes on in the next is the next one's beginning, so the caret stops short of it.
        return col == row.to() && row.to() < this.doc.line(row.line()).length() && col > row.from() ? col - 1 : col;
    }

    private int offset(final int line, final int col) {
        int at = 0;
        for (int i = 0; i < line; i++) {
            at += this.doc.line(i).length() + 1;
        }
        return at + col;
    }

    private TextDocument.Spot spot(final int offset) {
        int left = Math.max(0, offset);
        for (int i = 0; i < this.doc.lineCount(); i++) {
            final int length = this.doc.line(i).length();
            if (left <= length) {
                return new TextDocument.Spot(i, left);
            }
            left -= length + 1;
        }
        final int last = this.doc.lineCount() - 1;
        return new TextDocument.Spot(last, this.doc.line(last).length());
    }
}
