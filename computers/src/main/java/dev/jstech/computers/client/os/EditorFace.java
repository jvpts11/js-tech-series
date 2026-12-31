/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.os.DesktopEnvironmentDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.PanelStyle;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import java.util.List;
import java.util.function.IntUnaryOperator;
import net.minecraft.resources.ResourceLocation;

/**
 * How a system's text editor stands round the page: its bars, its menus, its tabs and the panel it finds with. What
 * the page is and what is done to it is every editor's ({@link EditorApp}).
 */
@PaletteHolder
abstract class EditorFace {

    final EditorApp app;

    static final String[] CROSS = {"X...X", ".X.X.", "..X..", ".X.X.", "X...X"};
    static final String[] PLUS = {"..X..", "..X..", "XXXXX", "..X..", "..X.."};
    static final String[] DOWN = {"X...X", ".X.X.", "..X.."};
    static final String[] UP = {"..X..", ".X.X.", "X...X"};
    static final String[] FIND = {".XXX...", "X...X..", "X...X..", "X...X..", ".XXX...", "....XX.", ".....XX"};
    static final String[] LINES = {"XXXXX", ".....", "XXXXX", ".....", "XXXXX"};
    static final String[] NEW = {"XXXX.", "X..XX", "X...X", "X...X", "XXXXX"};
    static final String[] OPEN = {"XXX...", "XXXXXX", "X.XXXX", "XXXXX."};
    static final String[] SAVE = {"XXXXXX", "X.XX.X", "X.XX.X", "X....X", "XXXXXX"};
    static final String[] PRINT = {".XXXX.", ".X..X.", "XXXXXX", "X....X", "XXXXXX"};
    static final String[] UNDO = {".X...", "XXXX.", ".X..X", "....X", ".XXX."};
    static final String[] REDO = {"...X.", ".XXXX", "X..X.", "X....", ".XXX."};
    static final String[] CUT = {"X...X", ".X.X.", "..X..", "XX.XX", "XX.XX"};
    static final String[] COPY = {"XXXX..", "X..X..", "X.XXXX", "XXX..X", "..XXXX"};
    static final String[] PASTE = {".XX..", "XXXXX", "X...X", "X...X", "XXXXX"};
    static final ResourceLocation ICON = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "editor");
    /** How many blanks a tab is worth, as the bars say. */
    static final int TAB_BLANKS = 4;
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/editor",
            new Colours(0xFFF67400, 0xFF27AE60, 0xFF1A4A9A, 0xFF2A7A3A, 0xFFB03030, 0xFFC87A1A, 0xFF7A3AA0,
                    0xFF707070, 0xFF5A5A5A, 0xFF6AA84A, 0xFF3A7AC0, 0xFFC88A2A, 0xFFC04A3A, 0xFF8A6A3A, 0xFF2A68C8,
                    0xFFF4F0E4));

    EditorFace(final EditorApp app) {
        this.app = app;
    }

    /** The editor of a desktop, in the years the skin is of. */
    static EditorFace of(final EditorApp app, final ResourceLocation desktopId, final OsSkin skin) {
        final DesktopEnvironmentDef desktop = OsRegistry.getDesktop(desktopId);
        final PanelStyle style = desktop == null ? PanelStyle.PLAYER : desktop.panelStyle();
        return switch (style) {
            case FRAMES_95 -> new NotepadFace(app, true);
            case FRAMES_XP, FRAMES_7, FRAMES_10 -> new NotepadFace(app, false);
            case FRAMES_11 -> new TabbedNotepadFace(app);
            case GNOME -> skin.unixInk() != null ? new GnomeEditFace(app) : new XedFace(app);
            case KDE -> new KateFace(app);
            case CINNAMON -> new XedFace(app);
            case CDE -> new MotifEditFace(app, true);
            case OPEN_LOOK, CTWM -> new MotifEditFace(app, false);
            case QUINCE_CLASSIC -> new SimpleTextFace(app);
            case QUINCE_X -> new TextPadFace(app);
            case DROIDIX, CHROMO, PLAYER -> new PlainEditFace(app);
        };
    }

    /** The colours letters may be given, after the page's own ink. */
    static List<Integer> letterColours() {
        final Colours c = PALETTE.get();
        return List.of(c.blue() & 0xFFFFFF, c.green() & 0xFFFFFF, c.red() & 0xFFFFFF, c.orange() & 0xFFFFFF,
                c.purple() & 0xFFFFFF, c.grey() & 0xFFFFFF);
    }

    static Colours palette() {
        return PALETTE.get();
    }

    /** How large the window comes, its bars and edges left in: across, then down. */
    abstract int[] size();

    /** The menus of the editor. */
    abstract List<MenuStrip.Menu> menus();

    /** Draws the bars and the page. */
    abstract void draw(PagePen pen, int x, int y, int w, int h);

    /** What the window is called with that page in front; {@code shown} is its name, marked while it is not saved. */
    String title(final EditorPages.Page page, final String shown) {
        return PagePen.say(EditorAppTexts.TITLE.with(shown, ActiveDesktop.windowName(EditorApp.PROGRAM)));
    }

    /** Whether a window has one page alone. */
    boolean single() {
        return false;
    }

    /** Whether the letters are shown in the styles a page keeps. */
    boolean rich() {
        return false;
    }

    /** Whether its menus stand at the top of the screen rather than in the window. */
    boolean menusAtTop() {
        return false;
    }

    boolean fillsWindow() {
        return false;
    }

    /** Whether a line longer than the window goes on under itself until the player says otherwise. */
    boolean wrapsAtFirst() {
        return true;
    }

    /** Draws what it has on the window's own bar; answers whether the window's name was written too. */
    boolean drawTitle(final PagePen pen, final int x, final int y, final int w, final int end) {
        return false;
    }

    // what several of them have

    /** Sets the letters of the page to the window's zoom, a line {@code step} under the last at its usual size. */
    final void letters(final float step) {
        this.app.area().setLetters(this.app.shownIn(), Texts.SMALL * this.app.zoom() / 100.0F,
                Math.max(6, Math.round(step * this.app.zoom() / 100.0F)));
    }

    /** The page in the system's own colours of a field. */
    final WritingArea.Look look(final PagePen pen, final int gutter, final int pad, final int head,
                                final WritingArea.Bars bars, final boolean framed, final IntUnaryOperator marks) {
        final int paper = pen.skin().fieldBg();
        final int here = this.app.hereLit() && gutter > 0 ? PagePen.mix(paper, pen.accent(), 0.1) : 0;
        final boolean solid = gutter <= 0;
        return new WritingArea.Look(paper, pen.skin().fieldText(), PagePen.mix(paper, pen.dim(), 0.7), here,
                solid ? pen.skin().listSelect() : PagePen.mix(paper, pen.accent(), 0.35),
                solid ? pen.skin().listRowText(true) : 0, gutter, paper, pad, head, bars, framed, marks);
    }

    /** How wide the column of numbers is, or 0 where they are put away. */
    final int gutter(final PagePen pen) {
        return this.app.numbers() ? Math.max(24, pen.smallW(Integer.toString(
                this.app.area().document().lineCount())) + 14) : 0;
    }

    final String lineAndColumn() {
        return PagePen.say(EditorTexts.LINE_AND_COLUMN.with(this.app.area().document().cursorLine() + 1,
                this.app.area().document().cursorCol() + 1));
    }

    /** What the page holds, as the bars of the Unix editors say. */
    final String kind() {
        return PagePen.say(this.app.area().rich() != null && !this.app.area().rich().plain()
                ? EditorMenuTexts.RICH_TEXT : EditorMenuTexts.PLAIN_TEXT);
    }

    /** A button of a panel that finds. */
    final void key(final PagePen pen, final String id, final int x, final int y, final int w, final String label,
                   final boolean primary, final Runnable pressed) {
        pen.button(id, x, y, w, label, primary, pressed);
    }

    /** A sign that answers a press, lit under the pointer. */
    final void sign(final PagePen pen, final String id, final String[] rows, final int x, final int y, final int side,
                    final int ink, final Runnable pressed) {
        if (pen.over(x, y, side, side)) {
            pen.fill(x, y, side, side, pen.skin().listHover());
        }
        pen.glyph(rows, x + (side - rows[0].length()) / 2, y + (side - rows.length) / 2, ink);
        pen.spot(id, x, y, side, side, pressed);
    }

    /** A tick before its words, as a panel that finds has it for the capitals. */
    final void tick(final PagePen pen, final String id, final int x, final int y, final String words,
                    final boolean on, final Runnable pressed) {
        final int wide = 14 + pen.smallW(words);
        pen.skin().checkbox(pen.graphics(), pen.font(), x, y, 9, on, pen.over(x, y, wide, 9));
        pen.small(words, x + 13, y + 2, pen.ink());
        pen.spot(id, x, y - 1, wide, 11, pressed);
    }

    /** The pages as tabs of one width; gives where they end. */
    final int tabs(final PagePen pen, final int x, final int y, final int w, final int h, final int most,
                   final TabPainter painter) {
        final List<EditorPages.Page> pages = this.app.pages().all();
        final int wide = Math.min(most, Math.max(34, w / Math.max(1, pages.size())));
        for (int i = 0; i < pages.size(); i++) {
            final int at = i;
            final EditorPages.Page page = pages.get(i);
            final boolean on = i == this.app.pages().active();
            painter.draw(x + i * wide, y, wide, h, page, on);
            pen.spot("page." + i, x + i * wide, y, wide, h, () -> this.app.pages().switchTo(at),
                    () -> this.app.pages().close(at));
            // The cross closes it; a page with something not saved has a dot in its place until the pointer is there.
            final int cx = x + (i + 1) * wide - 14;
            final boolean over = pen.over(cx - 2, y, 12, h);
            if (page.dirty() && !over) {
                pen.fill(cx + 1, y + h / 2 - 1, 3, 3, pen.dim());
            } else {
                pen.glyph(CROSS, cx, y + (h - 5) / 2, over ? pen.ink() : pen.dim());
            }
            pen.spot("page." + i + ".close", cx - 2, y, 12, h, () -> this.app.pages().close(at));
        }
        return x + pages.size() * wide;
    }

    /** Draws a tab but for its cross. */
    @FunctionalInterface
    interface TabPainter {

        void draw(int x, int y, int w, int h, EditorPages.Page page, boolean on);
    }

    /**
     * The marks beside lines changed and saved since; the letters' colours; what Xed's bar paints its signs in, its
     * paper, folder, disk, arrows, scissors and clipboard; the stops of TextPad's ruler; and the cream of CDE's page.
     */
    record Colours(int changed, int saved, int blue, int green, int red, int orange, int purple, int grey, int paper,
                   int folder, int disk, int arrow, int scissors, int clipboard, int stop, int cream) {
    }
}
