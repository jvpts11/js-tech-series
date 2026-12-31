/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.gui.component;

import dev.jstech.core.client.gui.logic.TextDocument;
import java.util.Arrays;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

/**
 * A plain multi-line text editor: rows of text in a field, a caret that the arrows move and a click
 * lands, Enter and Backspace splitting and joining lines, and the view scrolling both ways to keep the
 * caret in view. A thin bar down the right edge shows where the view is when there are more rows than
 * fit, and one along the bottom when a row is wider than the field; Shift with the wheel slides the rows
 * sideways. Shift with the arrows or a click selects, and Control with A, C, X, V, Z and Y chooses it all, copies,
 * cuts, pastes, takes a change back and puts it back.
 */
public final class TextArea extends UiComponent {

    private static final int LINE_H = 9;
    private static final int INSET = 3;
    private static final int BAR = 3;

    private final TextDocument doc = new TextDocument();
    private int scroll;
    /** How far the rows are slid to the left, in pixels, so a long line can be read to its end. */
    private int shift;
    /* Where the caret was, how many lines there were and how large the view, when it was last drawn. */
    private int[] caretSeen = {};
    private Runnable onEdit = () -> { };
    @Nullable
    private Font lastFont;

    public TextDocument document() {
        return doc;
    }

    public String text() {
        return doc.text();
    }

    public TextArea setText(final String value) {
        doc.setText(value);
        scroll = 0;
        shift = 0;
        return this;
    }

    /** Fires after every edit, for an owner that tracks unsaved changes. */
    public TextArea setOnEdit(final Runnable action) {
        onEdit = action;
        return this;
    }

    @Override
    public boolean focusable() {
        return true;
    }

    @Override
    public boolean takesTyping() {
        return true;
    }

    @Override
    @ApiStatus.Experimental
    public String shownState() {
        return scroll + " " + shift + "\n" + doc.text();
    }

    @Override
    @ApiStatus.Experimental
    public void showState(final String told) {
        final int end = told.indexOf('\n');
        if (end < 0) {
            return;
        }
        final String text = told.substring(end + 1);
        if (!text.equals(doc.text())) {
            doc.follow(text);
            onEdit.run();
        }
        // Whoever is writing in it here keeps the place they are looking at.
        if (!isFocused()) {
            final int[] numbers = StateNumbers.of(told.substring(0, end), scroll, shift);
            scroll = Math.max(0, Math.min(doc.lineCount() - 1, numbers[0]));
            shift = Math.max(0, numbers[1]);
        }
    }

    /** How many lines fit in the bounds. */
    public int visibleLines() {
        return Math.max(1, (height() - 2) / LINE_H);
    }

    /**
     * The first line the view is showing, counting from nothing.
     *
     * <p>Anything drawn beside the text has to agree with where the text actually is: a column of line
     * numbers down the side is the case this exists for, and it is wrong by a whole screen without it.
     */
    public int firstVisibleLine() {
        return scroll;
    }

    /** Shows the text from that line down, counting from nothing, as a reader left it; the next key follows the caret. */
    @ApiStatus.Experimental
    public void showFrom(final int line) {
        scroll = Math.max(0, Math.min(doc.lineCount() - 1, line));
    }

    /** How tall one row is, which is the pitch anything drawn alongside the text has to match. */
    public int lineHeight() {
        return LINE_H;
    }

    /** Where the first row is drawn inside the bounds, so a column beside it lines up with the text. */
    public int textTop() {
        return y() + 1;
    }

    /*
     * Brings the caret into view when it moves, the text round it changes or the view is not as it was, and at no other
     * time: the wheel and the bars turn the view away from it, and it stays where they left it.
     */
    private void followCaret(final boolean moved) {
        final int visible = visibleLines();
        if (moved && doc.cursorLine() < scroll) {
            scroll = doc.cursorLine();
        } else if (moved && doc.cursorLine() >= scroll + visible) {
            scroll = doc.cursorLine() - visible + 1;
        }
        scroll = Math.max(0, Math.min(Math.max(0, doc.lineCount() - visible), scroll));
    }

    private boolean caretMoved() {
        final int[] now = {doc.cursorLine(), doc.cursorCol(), doc.lineCount(), width(), height()};
        final boolean moved = !Arrays.equals(now, caretSeen);
        caretSeen = now;
        return moved;
    }

    private int room() {
        return width() - 2 * INSET - BAR;
    }

    private int widest(final Font font) {
        int widest = 0;
        for (int i = 0; i < doc.lineCount(); i++) {
            widest = Math.max(widest, font.width(doc.line(i)));
        }
        return widest;
    }

    private void followCaretAcross(final Font font, final int widest, final boolean moved) {
        final String line = doc.line(doc.cursorLine());
        final int caretX = font.width(line.substring(0, Math.min(doc.cursorCol(), line.length())));
        final int room = Math.max(8, room());
        if (isFocused() && moved) {
            if (caretX - shift < 0) {
                shift = caretX;
            } else if (caretX - shift > room - 2) {
                shift = caretX - room + 2;
            }
        }
        shift = Math.max(0, Math.min(Math.max(0, widest + 2 - room), shift));
    }

    @Override
    public void render(final GuiGraphics g, final UiContext ctx) {
        lastFont = ctx.font();
        if (hovered(ctx)) {
            PointerShape.ask(PointerShape.TEXT);
        }
        final boolean focused = isFocused();
        ctx.skin().field(g, x(), y(), width(), height(), focused);
        final boolean moved = caretMoved();
        followCaret(moved);
        final int widest = widest(ctx.font());
        followCaretAcross(ctx.font(), widest, moved);
        final int visible = visibleLines();
        Draw.pushScissor(g, x() + 1, y() + 1, right() - 1, bottom() - 1);
        int ry = y() + 1;
        for (int i = scroll; i < doc.lineCount() && i - scroll < visible; i++) {
            final String text = doc.line(i);
            if (doc.hasSelection()) {
                drawSelection(g, ctx.font(), i, text, ry);
            }
            Draw.text(g, ctx.font(), text, x() + INSET - shift, ry + 1, ctx.skin().fieldText(), ctx.skin().fieldBg());
            if (focused && i == doc.cursorLine()) {
                final int cx = x() + INSET - shift
                        + ctx.font().width(text.substring(0, Math.min(doc.cursorCol(), text.length())));
                g.fill(cx, ry, cx + 1, ry + LINE_H, ctx.skin().fieldText());
            }
            ry += LINE_H;
        }
        Draw.popScissor(g);
        drawBars(g, widest);
    }

    private void drawBars(final GuiGraphics g, final int widestLine) {
        final int rows = doc.lineCount();
        final int visible = visibleLines();
        final ComponentPalette.Colours colours = ComponentPalette.get();
        if (rows > visible) {
            final int trackH = height() - 2 - BAR;
            final int thumbH = Math.max(6, trackH * visible / rows);
            final int thumbY = y() + 1 + (trackH - thumbH) * scroll / Math.max(1, rows - visible);
            g.fill(right() - 1 - BAR, y() + 1, right() - 1, y() + 1 + trackH, colours.barTrack());
            g.fill(right() - 1 - BAR, thumbY, right() - 1, thumbY + thumbH, colours.barThumb());
            ScrollGrips.upright(g, right() - 1 - BAR, y() + 1, BAR, trackH, thumbY, thumbH, rows - visible,
                    to -> scroll = to);
        }
        final int room = Math.max(8, room());
        final int widest = widestLine + 2;
        if (widest > room) {
            final int trackX = x() + 1;
            final int trackW = width() - 2 - BAR;
            final int thumbW = Math.max(6, trackW * room / widest);
            final int thumbX = trackX + (trackW - thumbW) * shift / Math.max(1, widest - room);
            g.fill(trackX, bottom() - 1 - BAR, trackX + trackW, bottom() - 1, colours.barTrack());
            g.fill(thumbX, bottom() - 1 - BAR, thumbX + thumbW, bottom() - 1, colours.barThumb());
            ScrollGrips.lying(g, trackX, bottom() - 1 - BAR, trackW, BAR, thumbX, thumbW, widest - room,
                    to -> shift = to);
        }
    }

    @Override
    public boolean mouseClicked(final double mx, final double my, final int button) {
        // The click puts the caret on the line it landed on, at the nearest character boundary.
        final int line = scroll + (int) Math.floor((my - y() - 1) / (double) LINE_H);
        if (line >= 0 && line < doc.lineCount() && lastFont != null) {
            final String text = doc.line(line);
            final int target = (int) mx - (x() + INSET - shift);
            int col = 0;
            while (col < text.length() && lastFont.width(text.substring(0, col + 1)) - lastFont.width(text.substring(col, col + 1)) / 2 <= target) {
                col++;
            }
            doc.setCursor(line, col, Screen.hasShiftDown());
        }
        return true;
    }

    @Override
    public boolean charTyped(final char c) {
        if (!isFocused()) {
            return false;
        }
        TextKeys.typed(doc, c, onEdit);
        return true;
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        if (!isFocused()) {
            return false;
        }
        // A focused editor eats every key, one it does nothing for too, so nothing behind it reacts to typing.
        TextKeys.pressed(doc, key, modifiers, onEdit);
        return true;
    }

    @Override
    public boolean mouseScrolled(final double mx, final double my, final double delta) {
        if (Screen.hasShiftDown() && lastFont != null) {
            final int room = Math.max(8, room());
            final int max = Math.max(0, widest(lastFont) + 2 - room);
            shift = Math.max(0, Math.min(max, shift - (int) Math.signum(delta) * 24));
            return true;
        }
        final int max = Math.max(0, doc.lineCount() - visibleLines());
        if (max == 0) {
            return false;
        }
        scroll = Math.max(0, Math.min(max, scroll + (delta > 0 ? -1 : 1)));
        return true;
    }

    /* The wash behind what is selected on row {@code index} of the text, whose top is at {@code ry}. */
    private void drawSelection(final GuiGraphics g, final Font font, final int index, final String text, final int ry) {
        final TextDocument.Spot from = doc.selectionStart();
        final TextDocument.Spot to = doc.selectionEnd();
        if (index < from.line() || index > to.line()) {
            return;
        }
        final int start = index == from.line() ? Math.min(from.col(), text.length()) : 0;
        final int end = index == to.line() ? Math.min(to.col(), text.length()) : text.length();
        final int left = x() + INSET - shift;
        // A row whose break is selected too shows it, so an empty line in the selection can be seen.
        final int past = index < to.line() ? 3 : 0;
        g.fill(left + font.width(text.substring(0, start)), ry, left + font.width(text.substring(0, end)) + past,
                ry + LINE_H, ComponentPalette.get().selection());
    }
}
