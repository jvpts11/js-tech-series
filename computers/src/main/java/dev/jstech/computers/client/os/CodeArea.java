/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.os.edit.CodeRuns;
import dev.jstech.computers.os.edit.InkPalette;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.UiComponent;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.client.gui.logic.TextDocument;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.IntConsumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import org.lwjgl.glfw.GLFW;

/**
 * The text area every editor in the mod writes code in: numbered rows, a colour per piece of source,
 * a mark in the margin and a red line under the word where the compiler complained.
 *
 * <p>It knows no language. Something else says how a row is coloured and what the marks are, and this
 * draws the answer, so the same component serves Σ# today and whatever a pack registers tomorrow.
 * Colouring is asked for only when the text has actually changed, because reading a whole program to
 * paint one frame of a window nobody typed into is work for nothing.
 *
 * <p>What it does know is how code is typed: a selection made with the mouse or Shift, cut, copy and
 * paste through the game's clipboard, undo, a new line that keeps its depth, brackets that close
 * themselves, Tab that pushes a whole selection in, and text that can be made bigger or smaller.
 */
@PaletteHolder
public final class CodeArea extends UiComponent {

    private static final int LINE_H = 9;
    private static final int INSET = 3;
    private static final int GUTTER_PAD = 4;
    private static final int MARK_W = 5;
    /* The side of the sample of a colour a row gives, its edge in it. */
    private static final int SAMPLE = 7;
    /**
     * The editor's own colours, {@code jsc:editor/code_area}: the blue laid over selected text, a scroll bar's
     * track and thumb (all translucent, so the code under them still reads), the marks of an error and of a
     * warning in the gutter, and the debugger's: a breakpoint's dot, the line the program stopped at, and its arrow.
     */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "editor/code_area",
            new Colours(0x663A72B0, 0x30808080, 0xA0909090, 0xFFC0392B, 0xFFD08A1E, 0xFFE51400, 0x70FFE45C,
                    0xFFF2B705));
    private static final float MIN_SCALE = 0.75f;
    private static final float MAX_SCALE = 2.0f;
    /** How thick the two scroll bars are, in screen pixels. */
    private static final int BAR = 3;
    /**
     * How far either side of a bar a click still takes hold of it.
     *
     * <p>A bar three pixels wide is drawn thin on purpose, and a desktop drawn at three quarters makes
     * it thinner still; aiming at it exactly is not something a player should have to do, so the grab
     * is wider than the paint, the way it is in any editor worth typing in.
     */
    private static final int BAR_GRIP = 3;

    /** Says how the rows of a document are coloured. */
    @FunctionalInterface
    public interface IColouring {
        /** The runs of every row, in order, as {@link CodeRuns#byLine} builds them. */
        List<List<CodeRuns.Run>> runsOf(List<String> lines);

        /** The colour each row gives something, by the row counted from one, shown as a sample before its words. */
        default Map<Integer, Integer> samplesOf(final List<String> lines) {
            return Map.of();
        }
    }

    /**
     * Something the compiler said about a row: shown as a square in the margin and, when it knows
     * which word, as a line under that word.
     *
     * @param line    the row, counted from one
     * @param column  the column the complaint points at, counted from one, or 0 for the whole row
     * @param length  how many characters the complaint covers from that column
     * @param error   whether it stops the build, rather than only being worth a look
     * @param message what was said
     */
    public record Mark(int line, int column, int length, boolean error, String message) {

        /** A mark on a whole row, which is all an older compiler could say. */
        public Mark(final int line, final boolean error, final String message) {
            this(line, 0, 0, error, message);
        }
    }

    private final TextDocument doc = new TextDocument();
    private IColouring colouring = lines -> List.of();
    private List<Mark> marks = List.of();
    /** The inks, asked for each time a row is painted, since a resource pack can change them. */
    private Supplier<InkPalette> palette = InkPalette.LIGHT;
    private Runnable onEdit = () -> { };
    /*
     * A code area is used on its own, with no panel to hand the keyboard around, so it keeps its own
     * flag rather than the one a panel would set. Which window gets the keyboard is already the
     * desktop's decision, and it routes input to that window's app.
     */
    private boolean active = true;
    private int scroll;
    /** How far the rows are slid to the left, in unscaled pixels, so a long line can be read to its end. */
    private int shift;
    /** Which of the two bars the mouse is dragging: 'v', 'h', or 0 for neither. */
    private char draggingBar;
    /** Where in the thumb it was taken hold of, so the view does not jump when the grab is not at its top. */
    private double grabbedAt;
    private Font lastFont;
    /** How big the text is drawn, 1 being the game's own size. */
    private float scale = 1.0f;
    /** How far apart the rows stand, in unscaled pixels: as tall as the letters unless a program sets them apart. */
    private int rowH = LINE_H;
    /** Whether the mouse is sweeping a selection since the last click. */
    private boolean sweeping;
    /** The colouring stands until the text changes; painting is not a reason to read the program again. */
    private List<List<CodeRuns.Run>> cached = List.of();
    private Map<Integer, Integer> samples = Map.of();
    /** The document revision the cached colouring and widest row were worked out for, or -1 for none. */
    private long colouredRevision = -1;
    private long widestRevision = -1;
    private Font widestFont;
    private int widestWidth;
    /** How many spaces the Tab key puts down; four unless an editor's settings say otherwise. */
    private int tabSize = 4;
    /** Whether the rows are numbered in the gutter, as every editor does but the oldest. */
    private boolean numbered = true;
    /** The rows a debugger's breakpoint stands on, counted from one. */
    private Set<Integer> breakpoints = Set.of();
    /** The row a debugged program is stopped at, counted from one, or 0 while it is stopped at none here. */
    private int stoppedAt;
    /** What a click in the gutter does to the row it is beside, counted from one, or null for nothing. */
    private IntConsumer onMarginClick;

    /** The document being edited, so an owner can read it or put a file in it. */
    public TextDocument document() {
        return this.doc;
    }

    /** The whole text. */
    public String text() {
        return this.doc.text();
    }

    /** Replaces the whole text and puts the view back at the top. */
    public CodeArea setText(final String value) {
        this.doc.setText(value);
        this.scroll = 0;
        this.shift = 0;
        this.colouredRevision = -1;
        return this;
    }

    /** The first row shown, for an owner that keeps a view in step with another. */
    public int scroll() {
        return this.scroll;
    }

    /** Moves the view {@code rows} down (or up, when negative) without moving the caret. */
    public void scrollBy(final int rows) {
        this.scroll = Math.max(0, Math.min(Math.max(0, this.doc.lineCount() - visibleLines()), this.scroll + rows));
    }

    /** Says how to colour the rows. */
    public CodeArea setColouring(final IColouring value) {
        this.colouring = value == null ? lines -> List.of() : value;
        this.colouredRevision = -1;
        return this;
    }

    /** What the compiler said that is marked now. */
    public List<Mark> marks() {
        return this.marks;
    }

    /** What the compiler said, to show in the margin and under the words. */
    public CodeArea setMarks(final List<Mark> value) {
        this.marks = value == null ? List.of() : List.copyOf(value);
        return this;
    }

    /** What is drawn on: the colours follow the window's own ground. */
    public CodeArea setPalette(final Supplier<InkPalette> value) {
        this.palette = value == null ? InkPalette.LIGHT : value;
        return this;
    }

    /** Numbers the rows in the gutter, or leaves only the room for marks there. */
    public CodeArea setNumbered(final boolean value) {
        this.numbered = value;
        return this;
    }

    /** The rows a debugger's breakpoint stands on, counted from one, each shown as a dot in the gutter. */
    public CodeArea setBreakpoints(final Set<Integer> lines) {
        this.breakpoints = lines == null ? Set.of() : Set.copyOf(lines);
        return this;
    }

    /** The row a debugged program is stopped at, counted from one, or 0: marked by an arrow and a band. */
    public CodeArea setStoppedAt(final int line) {
        this.stoppedAt = Math.max(0, line);
        return this;
    }

    /** What a click in the gutter does to the row beside it, counted from one: a debugger sets a breakpoint there. */
    public CodeArea setOnMarginClick(final IntConsumer action) {
        this.onMarginClick = action;
        return this;
    }

    /** Sets how many spaces the Tab key puts down, between two and eight. */
    public CodeArea setTabSize(final int value) {
        this.tabSize = Math.max(2, Math.min(8, value));
        return this;
    }

    public int tabSize() {
        return this.tabSize;
    }

    /** Runs after every change the player makes, for an owner that recompiles as it is typed. */
    public CodeArea setOnEdit(final Runnable action) {
        this.onEdit = action == null ? () -> { } : action;
        return this;
    }

    /** Whether the keyboard is on this area: the caret shows and typing lands here. */
    public CodeArea setActive(final boolean value) {
        this.active = value;
        return this;
    }

    /** How big the text is drawn, 1 being the game's own size, held between three quarters and double. */
    public CodeArea setScale(final float value) {
        this.scale = Math.max(MIN_SCALE, Math.min(MAX_SCALE, value));
        return this;
    }

    /** Sets the rows {@code value} pixels apart, before the scale; never closer than the letters are tall. */
    public CodeArea setRowHeight(final int value) {
        this.rowH = Math.max(LINE_H, value);
        return this;
    }

    public float scale() {
        return this.scale;
    }

    /** One step bigger or smaller, the way Ctrl and the wheel or the plus and minus keys ask. */
    public void zoom(final int steps) {
        setScale(this.scale + steps * 0.25f);
    }

    @Override
    public boolean focusable() {
        return true;
    }

    /**
     * How many rows fit: counted in the unscaled units the rows are drawn in, a row's pitch the line's height times
     * the scale exactly, never rounded, so a zoom between whole sizes counts the rows it draws.
     */
    public int visibleLines() {
        return Math.max(1, (int) ((height() / (double) this.scale - 2) / this.rowH));
    }

    /** The width the numbers take, which is what the code is indented past, in unscaled units. */
    private int gutterWidth(final Font font) {
        if (!this.numbered) {
            return MARK_W + GUTTER_PAD;
        }
        final int widest = font.width(String.valueOf(Math.max(1, this.doc.lineCount())));
        return MARK_W + GUTTER_PAD + widest + GUTTER_PAD;
    }

    private void followCaret() {
        final int visible = visibleLines();
        if (this.doc.cursorLine() < this.scroll) {
            this.scroll = this.doc.cursorLine();
        } else if (this.doc.cursorLine() >= this.scroll + visible) {
            this.scroll = this.doc.cursorLine() - visible + 1;
        }
        this.scroll = Math.max(0, Math.min(Math.max(0, this.doc.lineCount() - visible), this.scroll));
    }

    /** The width of the room the code has beside the gutter, in unscaled units. */
    private int codeRoom(final Font font) {
        return Math.round((width() - BAR) / this.scale) - gutterWidth(font) - INSET - 2;
    }

    /** The widest row, in unscaled units, which is how far the view can slide. */
    private int widestLine(final Font font) {
        // Measuring every row is work in proportion to the program, so it is redone only when the text changes.
        if (this.widestRevision != this.doc.revision() || this.widestFont != font) {
            int most = 0;
            for (int i = 0; i < this.doc.lineCount(); i++) {
                most = Math.max(most, font.width(this.doc.line(i)));
            }
            this.widestWidth = most;
            this.widestRevision = this.doc.revision();
            this.widestFont = font;
        }
        return this.widestWidth;
    }

    /** Slides the rows so the caret stays in view, and never past the end of the widest one. */
    private void followCaretAcross(final Font font) {
        final String line = this.doc.line(this.doc.cursorLine());
        final int col = Math.min(this.doc.cursorCol(), line.length());
        final int caretX = font.width(line.substring(0, col));
        final int room = Math.max(8, codeRoom(font));
        if (this.active) {
            if (caretX - this.shift < 0) {
                this.shift = caretX;
            } else if (caretX - this.shift > room - 4) {
                this.shift = caretX - room + 4;
            }
        }
        this.shift = Math.max(0, Math.min(Math.max(0, widestLine(font) + 4 - room), this.shift));
    }

    /** The rows, coloured, reading the program again only when it is not the one already coloured. */
    private List<List<CodeRuns.Run>> runs() {
        if (this.colouredRevision != this.doc.revision()) {
            final List<String> lines = new ArrayList<>(this.doc.lineCount());
            for (int i = 0; i < this.doc.lineCount(); i++) {
                lines.add(this.doc.line(i));
            }
            this.cached = this.colouring.runsOf(lines);
            this.samples = this.colouring.samplesOf(lines);
            this.colouredRevision = this.doc.revision();
        }
        return this.cached;
    }

    @Override
    public void render(final GuiGraphics g, final UiContext ctx) {
        this.lastFont = ctx.font();
        final boolean focused = this.active;
        followCaret();
        final Font font = ctx.font();
        followCaretAcross(font);
        final int gutter = gutterWidth(font);
        final InkPalette ink = this.palette.get();
        g.fill(x(), y(), right(), bottom(), ink.ground());
        g.fill(x(), y(), x() + Math.round(gutter * this.scale), bottom(), ink.gutter());
        final List<List<CodeRuns.Run>> runs = runs();
        final int visible = visibleLines();
        final TextDocument.Spot from = this.doc.selectionStart();
        final TextDocument.Spot to = this.doc.selectionEnd();
        final boolean selected = this.doc.hasSelection();
        /*
         * The code is clipped to the right of the gutter, so a row slid to the left disappears under
         * the numbers rather than over them.
         */
        Draw.pushScissor(g, x() + Math.round(gutter * this.scale), y(), right(), bottom());
        /*
         * Everything inside is drawn in unscaled units under one scaling of the pose, so the font, the
         * rows and the caret all grow together; the area's own frame stays where the window put it.
         */
        g.pose().pushPose();
        g.pose().translate(x(), y(), 0);
        g.pose().scale(this.scale, this.scale, 1);
        final int innerRight = Math.round((right() - x()) / this.scale);
        // Rows set apart have their letters in the middle of the room each has.
        final int air = (this.rowH - LINE_H) / 2;
        int ry = 1;
        for (int i = this.scroll; i < this.doc.lineCount() && i - this.scroll < visible; i++) {
            final String line = this.doc.line(i);
            final int textX = gutter + INSET - this.shift;
            if (i == this.doc.cursorLine() && focused && !selected) {
                g.fill(gutter, ry, innerRight, ry + this.rowH, ink.currentLine());
            }
            // The line a debugged program stopped at is banded across, over the caret's own line.
            if (i + 1 == this.stoppedAt) {
                g.fill(gutter, ry, innerRight, ry + this.rowH, PALETTE.get().stopped());
            }
            if (selected && i >= from.line() && i <= to.line()) {
                final int startCol = i == from.line() ? Math.min(from.col(), line.length()) : 0;
                final int endCol = i == to.line() ? Math.min(to.col(), line.length()) : line.length();
                final int sx = textX + font.width(line.substring(0, startCol));
                // A line wholly inside the selection shows a little past its end, the way editors do.
                final int ex = i == to.line() ? textX + font.width(line.substring(0, endCol))
                        : textX + font.width(line) + 4;
                g.fill(sx, ry, Math.max(sx + 1, ex), ry + this.rowH, PALETTE.get().selection());
            }
            drawLine(g, font, line, i < runs.size() ? runs.get(i) : List.of(), textX, ry + air + 1);
            drawSquiggles(g, font, i, line, textX, ry + air);
            final Integer sample = this.samples.get(i + 1);
            if (sample != null) {
                final int before = textX + font.width(line.substring(0, line.length() - line.stripLeading().length()));
                g.fill(before - SAMPLE - 2, ry + air + 1, before - 2, ry + air + 1 + SAMPLE, ink.gutterText());
                g.fill(before - SAMPLE - 1, ry + air + 2, before - 3, ry + air + SAMPLE, sample);
            }
            if (focused && i == this.doc.cursorLine()) {
                final int col = Math.min(this.doc.cursorCol(), line.length());
                final int cx = textX + font.width(line.substring(0, col));
                g.fill(cx, ry + air, cx + 1, ry + air + LINE_H, ink.caret());
            }
            ry += this.rowH;
        }
        g.pose().popPose();
        Draw.popScissor(g);
        // The gutter is drawn after the code, over whatever slid under it, and never slides itself.
        Draw.pushScissor(g, x(), y(), x() + Math.round(gutter * this.scale), bottom());
        g.pose().pushPose();
        g.pose().translate(x(), y(), 0);
        g.pose().scale(this.scale, this.scale, 1);
        ry = 1;
        for (int i = this.scroll; i < this.doc.lineCount() && i - this.scroll < visible; i++) {
            drawMark(g, i, ry + air);
            drawDebugMarks(g, i + 1, ry + air);
            if (this.numbered) {
                final String number = String.valueOf(i + 1);
                Draw.text(g, font, number, gutter - GUTTER_PAD - font.width(number), ry + air + 1,
                        ink.gutterText());
            }
            ry += this.rowH;
        }
        g.pose().popPose();
        Draw.popScissor(g);
        drawBars(g, font);
    }

    /**
     * The two scroll bars: a thin one down the right edge when there are more rows than fit, and one
     * along the bottom when a row is wider than the room. Each shows where the view is and can be
     * dragged.
     */
    private void drawBars(final GuiGraphics g, final Font font) {
        final int rows = this.doc.lineCount();
        final int visible = visibleLines();
        if (rows > visible) {
            g.fill(right() - BAR, y(), right(), y() + height() - BAR, PALETTE.get().track());
            g.fill(right() - BAR, verticalThumbY(), right(), verticalThumbY() + verticalThumbHeight(),
                    PALETTE.get().thumb());
        }
        final int room = Math.max(8, codeRoom(font));
        final int widest = widestLine(font) + 4;
        if (widest > room) {
            final int trackX = x() + Math.round(gutterWidth(font) * this.scale);
            final int trackW = right() - BAR - trackX;
            final int thumbW = Math.max(6, trackW * room / widest);
            final int thumbX = trackX + (trackW - thumbW) * this.shift / Math.max(1, widest - room);
            g.fill(trackX, bottom() - BAR, trackX + trackW, bottom(), PALETTE.get().track());
            g.fill(thumbX, bottom() - BAR, thumbX + thumbW, bottom(), PALETTE.get().thumb());
        }
    }

    /** How tall the vertical thumb is: the share of the rows that fit, never too small to grab. */
    private int verticalThumbHeight() {
        final int trackH = height() - BAR;
        return Math.max(6, trackH * visibleLines() / Math.max(1, this.doc.lineCount()));
    }

    /** Where that thumb sits right now. */
    private int verticalThumbY() {
        final int span = height() - BAR - verticalThumbHeight();
        final int scrollable = Math.max(1, this.doc.lineCount() - visibleLines());
        return y() + span * this.scroll / scrollable;
    }

    /** Whether the point is near enough the vertical bar's track to take hold of it. */
    private boolean onVerticalBar(final double mx, final double my) {
        return this.doc.lineCount() > visibleLines() && mx >= right() - BAR - BAR_GRIP && mx < right()
                && my >= y() && my < bottom() - BAR;
    }

    /** Whether the point is near enough the horizontal bar's track to take hold of it. */
    private boolean onHorizontalBar(final double mx, final double my) {
        return this.lastFont != null && widestLine(this.lastFont) + 4 > Math.max(8, codeRoom(this.lastFont))
                && my >= bottom() - BAR - BAR_GRIP && my < bottom() && mx >= x() && mx < right() - BAR;
    }

    /**
     * Puts the view where the thumb now is, given where in the thumb it was taken hold of.
     *
     * <p>The offset matters: a thumb grabbed at its middle must stay under the pointer rather than jump
     * so its top is there, which is the difference between dragging a scroll bar and fighting one.
     */
    private void dragBar(final double mx, final double my) {
        if (this.draggingBar == 'v') {
            final int rows = this.doc.lineCount();
            final int visible = visibleLines();
            final int span = Math.max(1, height() - BAR - verticalThumbHeight());
            final double along = (my - this.grabbedAt - y()) / span;
            this.scroll = (int) Math.round(along * (rows - visible));
            this.scroll = Math.max(0, Math.min(Math.max(0, rows - visible), this.scroll));
        } else if (this.draggingBar == 'h' && this.lastFont != null) {
            final int room = Math.max(8, codeRoom(this.lastFont));
            final int widest = widestLine(this.lastFont) + 4;
            final int trackX = x() + Math.round(gutterWidth(this.lastFont) * this.scale);
            final double along = (mx - trackX) / Math.max(1, right() - BAR - trackX);
            this.shift = (int) Math.round(along * (widest - room));
            this.shift = Math.max(0, Math.min(Math.max(0, widest - room), this.shift));
        }
    }

    /** One row, run by run, each stretch in the colour its piece of source asked for. */
    private void drawLine(final GuiGraphics g, final Font font, final String line,
                          final List<CodeRuns.Run> runs, final int startX, final int textY) {
        final InkPalette ink = this.palette.get();
        if (runs.isEmpty()) {
            Draw.text(g, font, line, startX, textY, ink.plain());
            return;
        }
        int rx = startX;
        for (final CodeRuns.Run run : runs) {
            final int from = Math.min(run.start(), line.length());
            final int to = Math.min(run.start() + run.length(), line.length());
            if (to <= from) {
                continue;
            }
            final String piece = line.substring(from, to);
            Draw.text(g, font, piece, rx, textY, ink.of(run.ink()));
            rx += font.width(piece);
        }
    }

    /*
     * The debugger's marks beside a row: a breakpoint's dot, drawn a pixel at a time as a round dot, and over it the
     * arrow of the line the program is stopped at, pointing at the code.
     */
    private void drawDebugMarks(final GuiGraphics g, final int line, final int rowY) {
        final int top = rowY + 2;
        if (this.breakpoints.contains(line)) {
            final int dot = PALETTE.get().breakpoint();
            g.fill(1, top + 1, 1 + MARK_W, top + MARK_W - 1, dot);
            g.fill(2, top, MARK_W, top + MARK_W, dot);
        }
        if (line == this.stoppedAt) {
            final int arrow = PALETTE.get().arrow();
            g.fill(1, top + 1, 3, top + MARK_W - 1, arrow);
            g.fill(3, top, 4, top + MARK_W, arrow);
            g.fill(4, top + 1, 5, top + MARK_W - 1, arrow);
            g.fill(5, top + 2, 6, top + 3, arrow);
        }
    }

    /** The margin beside a row: a square where the compiler complained, red for an error. */
    private void drawMark(final GuiGraphics g, final int line, final int rowY) {
        for (final Mark mark : this.marks) {
            if (mark.line() - 1 != line) {
                continue;
            }
            g.fill(1, rowY + 2, 1 + MARK_W - 1, rowY + 2 + MARK_W - 1, colourOf(mark));
            return;
        }
    }

    /**
     * A dotted line under the word a complaint points at, the way an editor underlines what the
     * compiler stopped on; a complaint with no column has the square in the margin and nothing more.
     */
    private void drawSquiggles(final GuiGraphics g, final Font font, final int line, final String text,
                               final int textX, final int rowY) {
        for (final Mark mark : this.marks) {
            if (mark.line() - 1 != line || mark.column() <= 0) {
                continue;
            }
            final int from = Math.min(mark.column() - 1, text.length());
            final int to = Math.min(from + Math.max(1, mark.length()), text.length());
            final int sx = textX + font.width(text.substring(0, from));
            final int ex = to > from ? textX + font.width(text.substring(0, to)) : sx + 4;
            final int colour = colourOf(mark);
            for (int px = sx; px < ex; px += 2) {
                g.fill(px, rowY + LINE_H - 1, px + 1, rowY + LINE_H, colour);
            }
        }
    }

    private static int colourOf(final Mark mark) {
        return mark.error() ? PALETTE.get().error() : PALETTE.get().warning();
    }

    /**
     * Where the caret is on the screen, as {@code x, y} of its top-left, or null before the first frame
     * has measured the font. What an owner needs to put something beside it.
     */
    public int[] caretPixel() {
        if (this.lastFont == null) {
            return null;
        }
        final String line = this.doc.line(this.doc.cursorLine());
        final int col = Math.min(this.doc.cursorCol(), line.length());
        final int cx = gutterWidth(this.lastFont) + INSET - this.shift + this.lastFont.width(line.substring(0, col));
        final int cy = 1 + (this.doc.cursorLine() - this.scroll) * this.rowH;
        return new int[] {x() + Math.round(cx * this.scale), y() + Math.round(cy * this.scale)};
    }

    /** The height of one row, which is what an owner leaves clear when it draws beside the caret. */
    public static int lineHeight() {
        return LINE_H;
    }

    /** What the compiler said about the row under the cursor, for the owner to show as a tooltip. */
    public String messageAt(final double mx, final double my) {
        if (this.lastFont == null || !contains(mx, my)) {
            return "";
        }
        final int line = lineAt(my);
        for (final Mark mark : this.marks) {
            if (mark.line() - 1 == line) {
                return mark.message();
            }
        }
        return "";
    }

    /** The row under a screen y, which may be past the last: in the unscaled units the rows are drawn in. */
    private int lineAt(final double my) {
        return this.scroll + (int) Math.floor(((my - y()) / this.scale - 1) / this.rowH);
    }

    /** The column a screen x falls on within {@code text}, snapping to the nearer edge of a character. */
    private int columnAt(final String text, final double mx) {
        final double target = (mx - x()) / this.scale - (gutterWidth(this.lastFont) + INSET - this.shift);
        int col = 0;
        while (col < text.length()
                && this.lastFont.width(text.substring(0, col + 1))
                - this.lastFont.width(text.substring(col, col + 1)) / 2.0 <= target) {
            col++;
        }
        return col;
    }

    @Override
    public boolean mouseClicked(final double mx, final double my, final int button) {
        if (this.lastFont == null) {
            return true;
        }
        if (button == 0 && onVerticalBar(mx, my)) {
            this.draggingBar = 'v';
            /*
             * On the thumb, the drag keeps the grip; on the bare track, the thumb comes to the pointer
             * with its middle, which is what a click on a track is asking for.
             */
            final double within = my - verticalThumbY();
            this.grabbedAt = within >= 0 && within < verticalThumbHeight() ? within : verticalThumbHeight() / 2.0;
            dragBar(mx, my);
            return true;
        }
        if (button == 0 && onHorizontalBar(mx, my)) {
            this.draggingBar = 'h';
            dragBar(mx, my);
            return true;
        }
        final int line = Math.max(0, Math.min(this.doc.lineCount() - 1, lineAt(my)));
        // A click in the gutter of a studio that debugs sets or takes away the breakpoint beside it.
        if (button == 0 && this.onMarginClick != null
                && mx < x() + Math.round(gutterWidth(this.lastFont) * this.scale)) {
            this.onMarginClick.accept(line + 1);
            return true;
        }
        final int col = columnAt(this.doc.line(line), mx);
        // Shift and a click stretch the selection to the click; a plain click starts one for a sweep.
        this.doc.setCursor(line, col, Screen.hasShiftDown());
        this.sweeping = button == 0;
        this.doc.breakUndo();
        return true;
    }

    @Override
    public boolean mouseDragged(final double mx, final double my, final int button) {
        if (this.draggingBar != 0) {
            dragBar(mx, my);
            return true;
        }
        if (!this.sweeping || this.lastFont == null) {
            return false;
        }
        final int line = Math.max(0, Math.min(this.doc.lineCount() - 1, lineAt(my)));
        final int col = columnAt(this.doc.line(line), mx);
        this.doc.setCursor(line, col, true);
        return true;
    }

    @Override
    public boolean mouseReleased(final double mx, final double my, final int button) {
        this.sweeping = false;
        this.draggingBar = 0;
        return false;
    }

    @Override
    public boolean charTyped(final char c) {
        if (!this.active) {
            return false;
        }
        if (c < 32 || c == 127) {
            return true;
        }
        /*
         * A closing bracket typed where one is already waiting steps over it, since the opening one
         * put it there; an opening bracket brings its partner along, with the caret between them, but
         * only where the caret is at the end of a word or line, so typing one in front of text does
         * not wrap the text in brackets it did not ask for.
         */
        final char after = this.doc.charAfter();
        if ((c == ')' || c == ']' || c == '}' || c == '"') && after == c && !this.doc.hasSelection()) {
            this.doc.right();
            return true;
        }
        final char partner = partnerOf(c);
        if (partner != 0 && !this.doc.hasSelection() && (after == 0 || after == ' ' || after == ')' || after == ']'
                || after == '}' || after == ';' || after == ',')) {
            this.doc.insert(c);
            this.doc.insert(partner);
            this.doc.left();
            this.onEdit.run();
            return true;
        }
        this.doc.insert(c);
        this.onEdit.run();
        return true;
    }

    /** Whether the caret sits after nothing but spaces on its line, and after at least one. */
    private boolean inLeadingSpaces() {
        final int col = this.doc.cursorCol();
        if (col <= 0) {
            return false;
        }
        final String line = this.doc.line(this.doc.cursorLine());
        for (int i = 0; i < Math.min(col, line.length()); i++) {
            if (line.charAt(i) != ' ') {
                return false;
            }
        }
        return true;
    }

    private static char partnerOf(final char c) {
        return switch (c) {
            case '(' -> ')';
            case '[' -> ']';
            case '{' -> '}';
            case '"' -> '"';
            default -> 0;
        };
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        if (!this.active) {
            return false;
        }
        final boolean shift = (modifiers & GLFW.GLFW_MOD_SHIFT) != 0;
        final boolean ctrl = (modifiers & GLFW.GLFW_MOD_CONTROL) != 0;
        if (ctrl) {
            switch (key) {
                case GLFW.GLFW_KEY_A -> this.doc.selectAll();
                case GLFW.GLFW_KEY_C -> copy();
                case GLFW.GLFW_KEY_X -> cut();
                case GLFW.GLFW_KEY_V -> paste();
                case GLFW.GLFW_KEY_Z -> {
                    if (shift ? this.doc.redo() : this.doc.undo()) {
                        this.onEdit.run();
                    }
                }
                case GLFW.GLFW_KEY_Y -> {
                    if (this.doc.redo()) {
                        this.onEdit.run();
                    }
                }
                case GLFW.GLFW_KEY_HOME -> this.doc.setCursor(0, 0, shift);
                case GLFW.GLFW_KEY_END -> this.doc.setCursor(this.doc.lineCount() - 1,
                        this.doc.line(this.doc.lineCount() - 1).length(), shift);
                case GLFW.GLFW_KEY_EQUAL, GLFW.GLFW_KEY_KP_ADD -> zoom(1);
                case GLFW.GLFW_KEY_MINUS, GLFW.GLFW_KEY_KP_SUBTRACT -> zoom(-1);
                case GLFW.GLFW_KEY_0, GLFW.GLFW_KEY_KP_0 -> setScale(1.0f);
                case GLFW.GLFW_KEY_L -> this.doc.selectLine();
                default -> {
                    return false;
                }
            }
            return true;
        }
        switch (key) {
            case GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER -> {
                this.doc.newlineIndented(this.tabSize);
                this.onEdit.run();
            }
            case GLFW.GLFW_KEY_BACKSPACE -> {
                /*
                 * Backspace between a pair that came together takes both away; inside a line's leading
                 * spaces it takes a whole step of indentation, the way an editor that indents for you
                 * lets you back out of it. Only a real partner counts: a space before the caret and the
                 * end of the line after it are both "nothing", and nothing is not a pair.
                 */
                final char before = this.doc.charBefore();
                final char partner = before == 0 ? 0 : partnerOf(before);
                if (!this.doc.hasSelection() && partner != 0 && partner == this.doc.charAfter()) {
                    this.doc.delete();
                    this.doc.backspace();
                } else if (!this.doc.hasSelection() && inLeadingSpaces()) {
                    final int steps = (this.doc.cursorCol() - 1) % this.tabSize + 1;
                    for (int i = 0; i < steps; i++) {
                        this.doc.backspace();
                    }
                } else {
                    this.doc.backspace();
                }
                this.onEdit.run();
            }
            case GLFW.GLFW_KEY_DELETE -> {
                this.doc.delete();
                this.onEdit.run();
            }
            case GLFW.GLFW_KEY_TAB -> {
                /*
                 * Spaces, not a tab character: the file is read back by a compiler that counts
                 * columns, and a column has to mean the same thing to it as it does on the screen.
                 * With lines selected, the whole stretch moves in or out.
                 */
                if (shift) {
                    this.doc.outdent(this.tabSize);
                } else if (this.doc.hasSelection()
                        && this.doc.selectionStart().line() != this.doc.selectionEnd().line()) {
                    this.doc.indent(this.tabSize);
                } else {
                    final int pad = this.tabSize - this.doc.cursorCol() % this.tabSize;
                    for (int i = 0; i < pad; i++) {
                        this.doc.insert(' ');
                    }
                }
                this.onEdit.run();
            }
            case GLFW.GLFW_KEY_LEFT -> this.doc.left(shift);
            case GLFW.GLFW_KEY_RIGHT -> this.doc.right(shift);
            case GLFW.GLFW_KEY_UP -> this.doc.up(shift);
            case GLFW.GLFW_KEY_DOWN -> this.doc.down(shift);
            case GLFW.GLFW_KEY_HOME -> this.doc.home(shift);
            case GLFW.GLFW_KEY_END -> this.doc.end(shift);
            case GLFW.GLFW_KEY_PAGE_UP -> this.doc.setCursor(this.doc.cursorLine() - visibleLines(),
                    this.doc.cursorCol(), shift);
            case GLFW.GLFW_KEY_PAGE_DOWN -> this.doc.setCursor(this.doc.cursorLine() + visibleLines(),
                    this.doc.cursorCol(), shift);
            default -> {
                return false;
            }
        }
        return true;
    }

    /** Takes the last edit back, as Edit's Undo and Ctrl+Z do. */
    public void undo() {
        if (this.doc.undo()) {
            this.onEdit.run();
        }
    }

    /** Puts back the edit Undo took, as Edit's Redo and Ctrl+Y do. */
    public void redo() {
        if (this.doc.redo()) {
            this.onEdit.run();
        }
    }

    /**
     * Puts the selection on the clipboard and takes it out, as Edit's Cut and Ctrl+X do. With nothing selected it is
     * the caret's whole line that goes, its line break with it, as the editors that cut a line do: pasted where the
     * caret is left, it comes back as it was.
     */
    public void cut() {
        if (!this.doc.hasSelection()) {
            final int line = this.doc.cursorLine();
            if (line < this.doc.lineCount() - 1) {
                this.doc.select(line, 0, line + 1, 0);
            } else {
                this.doc.selectLine();
            }
        }
        // The last line with nothing on it has nothing to cut, and leaves the clipboard as it is.
        if (this.doc.hasSelection()) {
            copy();
        }
        if (this.doc.deleteSelection()) {
            this.onEdit.run();
        }
    }

    /** Chooses every line, as Edit's Select All and Ctrl+A do. */
    public void selectAll() {
        this.doc.selectAll();
    }

    /** Puts the selection, or the caret's line when nothing is selected, on the clipboard. */
    public void copy() {
        final String text = this.doc.hasSelection() ? this.doc.selectedText() : this.doc.line(this.doc.cursorLine());
        Minecraft.getInstance().keyboardHandler.setClipboard(text);
    }

    /** Types what is on the clipboard at the caret, in place of the selection. */
    public void paste() {
        final String text = Minecraft.getInstance().keyboardHandler.getClipboard();
        if (text == null || text.isEmpty()) {
            return;
        }
        this.doc.insertText(text.replace("\r\n", "\n").replace('\t', ' '));
        this.onEdit.run();
    }

    @Override
    public boolean mouseScrolled(final double mx, final double my, final double delta) {
        // Ctrl and the wheel change the size of the text, the way every editor lets them.
        if (Screen.hasControlDown()) {
            zoom(delta > 0 ? 1 : -1);
            return true;
        }
        // Shift and the wheel slide the rows sideways, the way every editor lets them.
        if (Screen.hasShiftDown() && this.lastFont != null) {
            final int room = Math.max(8, codeRoom(this.lastFont));
            final int widest = widestLine(this.lastFont) + 4;
            this.shift = Math.max(0, Math.min(Math.max(0, widest - room), this.shift - (int) Math.signum(delta) * 24));
            return true;
        }
        final int visible = visibleLines();
        this.scroll = Math.max(0, Math.min(Math.max(0, this.doc.lineCount() - visible),
                this.scroll - (int) Math.signum(delta) * 3));
        return true;
    }

    /** The editor's colours, as the palette above names them. */
    private record Colours(int selection, int track, int thumb, int error, int warning, int breakpoint, int stopped,
                           int arrow) {
    }
}
