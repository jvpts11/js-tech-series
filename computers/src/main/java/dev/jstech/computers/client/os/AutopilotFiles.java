/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.core.client.gui.component.IMenuPicture;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * Frames 12's File Explorer, on one of Autopilot's panes: the folders on the way to this one under the window's name,
 * one row with what can be made, the order, the view, the search and the asking, the places down the left, the pictures
 * themselves in place of their icons, and beside them what is chosen with what Autopilot says of it.
 */
@TextHolder
final class AutopilotFiles extends FilesFace {

    /** How large its window opens, with room for three pictures between the places and what is told of one. */
    static final int WINDOW_W = 356;
    static final int WINDOW_H = 232;
    static final int SIDE_W = 80;
    private static final int BAR_H = 23;
    private static final int ASIDE_W = 90;
    private static final int ROW_H = 17;
    private static final float ICON = 12.8F;
    private static final int ASK_W = 74;
    private static final int BUTTON_H = 14;
    private static final int MENU_STEP = 32;
    private static final int MENU_PAD = 15;
    private static final int SEARCH_X = 108;
    private static final int SEARCH_W = 84;
    private static final int LEAST_SEARCH = 40;
    private static final float CELL_IN = 3;
    private static final float PICTURE_H = 32;
    private static final float WORDS_X = 26;
    private static final float ROAD_Y = 14;
    private static final int LINE = 9;
    /** What stands between two folders of the way. */
    static final String BETWEEN = "  >  ";

    private static final TextKey ASK = TextKey.of("jsc.files.ask_about_it", "Ask about it");
    private static final IMenuPicture GALLERY = MenuPictures.action("pictures");
    private static final IMenuPicture PARCEL = MenuPictures.action("downloads");
    private static final ResourceLocation PAPER = own("editor");
    private static final ResourceLocation RECORDS = own("soundfoundry");
    private static final ResourceLocation COMPUTER = own("this_pc");

    /* How far the row of menus reaches from the content's left, as it was drawn last. */
    private int menusEnd = SEARCH_X;

    AutopilotFiles(final IFilesWindow window, final OsSkin skin) {
        super(window, skin);
    }

    @Override
    boolean suits(final OsSkin now, final boolean droidix) {
        return !droidix && now.twelve();
    }

    @Override
    AutopilotPen pen(final GuiGraphics g, final Font font, final List<ShellPen.Hit> to, final int mouseX,
                     final int mouseY) {
        return new AutopilotPen(g, font, this.skin.isDark(), to, mouseX, mouseY);
    }

    @Override
    int sideW() {
        return SIDE_W;
    }

    @Override
    int sideTop() {
        return BAR_H + 4;
    }

    @Override
    int sideRowH() {
        return ROW_H;
    }

    @Override
    int top() {
        return BAR_H;
    }

    @Override
    int foot() {
        return 0;
    }

    @Override
    int cellW() {
        return 59;
    }

    @Override
    int cellH() {
        return 49;
    }

    @Override
    int cellsX() {
        return 3;
    }

    @Override
    int cellsY() {
        return 4;
    }

    @Override
    int nameTop() {
        return 37;
    }

    @Override
    int[] pathField(final int width) {
        return new int[] {5, 4, width - 10 - (this.window.autopilot() ? ASK_W + 6 : 0), BUTTON_H};
    }

    @Override
    int[] searchField(final int width) {
        final int room = width - this.menusEnd - 8 - (this.window.autopilot() ? ASK_W + 6 : 0);
        return new int[] {this.menusEnd, 4, Math.max(LEAST_SEARCH, Math.min(SEARCH_W, room)), BUTTON_H};
    }

    @Override
    int asideW() {
        return ASIDE_W;
    }

    @Override
    float[] pictureBox(final int cellW) {
        return new float[] {CELL_IN, CELL_IN, cellW - 8.33F, PICTURE_H};
    }

    @Override
    void draw(final ShellPen shell, final int x, final int y, final int width, final int height) {
        final AutopilotPen pen = (AutopilotPen) shell;
        pen.rule(x, y + 22, width);
        pen.rect(x + SIDE_W, y + BAR_H, ShellPen.THIN, height - BAR_H, pen.colours().line());
        if (this.window.typingPath()) {
            this.ask(pen, x, y, width);
            return;
        }
        float at = x + 9;
        at = this.menu(pen, "new", FilesTexts.NEW, at, y, () -> this.window.openNew(x + 6, y + 19));
        final int sort = (int) at;
        at = this.menu(pen, "sort", FilesTexts.SORT, at, y, () -> this.window.openSort(sort - 3, y + 19));
        final int view = (int) at;
        at = this.menu(pen, "view", FilesTexts.VIEW_TAB, at, y, () -> this.window.openView(view - 3, y + 19));
        this.menusEnd = Math.max(SEARCH_X, (int) at - x + 3);
        this.ask(pen, x, y, width);
    }

    /** The lens of the search, over the field that is drawn after the bars. */
    @Override
    void drawOver(final ShellPen pen, final int x, final int y, final int width, final int height) {
        if (!this.window.typingPath()) {
            pen.glyph(UnixMarks.FIND, x + this.menusEnd + 4, y + 7.6F, ((AutopilotPen) pen).dim(), 0.8F);
        }
    }

    /** What is chosen, or the folder: its picture, its name, its size and what Autopilot says of it. */
    @Override
    void drawAside(final ShellPen shell, final int x, final int y, final int w, final int h) {
        final AutopilotPen pen = (AutopilotPen) shell;
        final IFilesWindow.About about = this.window.about();
        pen.rect(x, y, ShellPen.THIN, h, pen.colours().line());
        final float left = x + 7;
        final float room = w - 14;
        if (about.peek() != null && about.peek().picture() != null) {
            pen.rect(left, y + 7, room, 48, pen.colours().card());
            about.peek().draw(pen.graphics(), left, y + 7, room, 48);
            pen.frame(left, y + 7, room, 48, pen.colours().paneEdge(), ShellPen.THIN);
        } else {
            about.picture().draw(pen.graphics(), left + room / 2 - 16, y + 15, 32);
        }
        pen.bold(pen.cutBold(about.name(), room, ShellPen.SMALL), left, y + 62, pen.ink(), ShellPen.SMALL);
        pen.text(pen.cut(about.line(), room, ShellPen.SMALL), left, y + 73, pen.dim(), ShellPen.SMALL);
        if (about.words().isEmpty()) {
            return;
        }
        pen.plane(left, y + 87);
        float at = y + 88;
        for (final String line : lines(pen, about.words(), w - 26)) {
            if (at + LINE > y + h) {
                break;
            }
            pen.text(line, x + 20, at, pen.ink(), ShellPen.SMALL);
            at += LINE;
        }
    }

    /** The folders on the way under the window's name, each one pressed to go to; the bar itself writes them. */
    @Override
    boolean drawTitle(final ShellPen pen, final int x, final int y, final int width, final int end) {
        float at = x + WORDS_X;
        for (final IFilesWindow.Step step : this.window.road()) {
            final float wide = pen.wide(step.name(), ShellPen.SMALL);
            if (at + wide > end) {
                break;
            }
            if (pen.over(at - 1, y + ROAD_Y - 1, wide + 2, 8)) {
                pen.rect(at, y + ROAD_Y + 7, wide, ShellPen.THIN, ((AutopilotPen) pen).link());
            }
            pen.hit("road." + step.target(), at - 1, y + ROAD_Y - 1, wide + 2, 8,
                    () -> this.window.go(step.target()));
            at += pen.wide(step.name() + BETWEEN, ShellPen.SMALL);
        }
        return false;
    }

    @Override
    void place(final ShellPen shell, final Place place, final int x, final int y, final int w, final int h,
               final boolean over) {
        if (place.kind() == Kind.GAP || place.kind() == Kind.HEADING) {
            return;
        }
        final AutopilotPen pen = (AutopilotPen) shell;
        if (place.here()) {
            pen.picked(x + 4, y, w - 8, 16);
        } else if (over) {
            pen.rect(x + 4, y, w - 8, 16, pen.pale());
        }
        if (place.kind() == Kind.PICTURES || place.kind() == Kind.DOWNLOADS) {
            (place.kind() == Kind.PICTURES ? GALLERY : PARCEL).draw(pen.graphics(), x + 9, y + 1.6F, ICON);
        } else {
            pen.icon(picture(place.kind()), this.skin.iconSet(), x + 9, y + 1.6F, ICON);
        }
        pen.text(pen.cut(place.name(), w - 32 - (place.removable() ? 10 : 0), ShellPen.SMALL), x + 26, y + 5,
                place.here() ? pen.link() : pen.ink(), ShellPen.SMALL);
        drive(pen, new Place(place.kind(), "", false, place.removable(), -1), x + 26, x, y, w, 16, 0, 0, pen.dim());
    }

    @Override
    Cell cell(final ShellPen shell, final int x, final int y, final int w, final int h, final boolean over,
              final boolean chosen) {
        final AutopilotPen pen = (AutopilotPen) shell;
        if (chosen || over) {
            pen.rect(x + 0.33F, y + 0.33F, w - 3, h - 2, pen.pale());
        }
        if (chosen) {
            pen.frame(x + 0.33F, y + 0.33F, w - 3, h - 2, pen.chosen(), ShellPen.THIN);
        }
        final float middle = x + CELL_IN + (w - 8.33F) / 2;
        return new Cell(middle - 12, y + 7, 24, middle, y + CELL_IN + 36.67F, w - 6, pen.ink());
    }

    /** {@code words} in lines no wider than {@code room}, broken between words. */
    static List<String> lines(final ShellPen pen, final String words, final float room) {
        final List<String> out = new ArrayList<>();
        String line = "";
        for (final String word : words.split(" ")) {
            final String longer = line.isEmpty() ? word : line + " " + word;
            if (!line.isEmpty() && pen.wide(longer, ShellPen.SMALL) > room) {
                out.add(line);
                line = pen.cut(word, room, ShellPen.SMALL);
            } else {
                line = pen.cut(longer, room, ShellPen.SMALL);
            }
        }
        if (!line.isEmpty()) {
            out.add(line);
        }
        return out;
    }

    /* A word of the row and the arrow after it; answers where the next one begins. */
    private float menu(final AutopilotPen pen, final String id, final TextKey said, final float x, final int y,
                       final Runnable opens) {
        final String word = ShellPen.say(said);
        final float wide = pen.wide(word, ShellPen.SMALL);
        if (pen.over(x - 4, y + 4, wide + 14, BUTTON_H)) {
            pen.rect(x - 4, y + 4, wide + 14, BUTTON_H, pen.pale());
        }
        pen.text(word, x, y + 8, pen.ink(), ShellPen.SMALL);
        pen.glyph(UnixMarks.DOWN, x + 3 + wide, y + 9.67F, pen.dim(), ShellPen.THIN);
        pen.hit(id, x - 4, y + 4, wide + 14, BUTTON_H, opens);
        return x + Math.max(MENU_STEP, wide + MENU_PAD);
    }

    private void ask(final AutopilotPen pen, final int x, final int y, final int width) {
        if (!this.window.autopilot()) {
            return;
        }
        final int left = x + width - ASK_W - 6;
        pen.buttonFace(left, y + 4, ASK_W, BUTTON_H, true, pen.over(left, y + 4, ASK_W, BUTTON_H), false);
        pen.plane(left + 4, y + 6.67F);
        pen.text(pen.cut(ShellPen.say(ASK), ASK_W - 20, ShellPen.SMALL), left + 18, y + 8.67F,
                pen.colours().mineText(), ShellPen.SMALL);
        pen.hit("ask", left, y + 4, ASK_W, BUTTON_H, this.window::ask);
    }

    private static ResourceLocation picture(final Kind kind) {
        return switch (kind) {
            case DOCUMENTS -> PAPER;
            case MUSIC -> RECORDS;
            case COMPUTER -> COMPUTER;
            case NETWORK -> NETWORK;
            case DRIVE -> DISK;
            default -> FOLDER;
        };
    }

    private static ResourceLocation own(final String program) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, program);
    }
}
