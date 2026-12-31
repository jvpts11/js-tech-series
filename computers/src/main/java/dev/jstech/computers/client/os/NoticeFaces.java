/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.core.guide.TextTable;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;

/**
 * The notices of each system, no two alike: a box with a button on the ones that had nothing that goes by itself,
 * Frames XP's balloon and 7's white one, 10's dark card, 11's light one and 12's pane, the slip of GNOME 2, the card
 * under GNOME's clock, Plasma's with its line running out, Cinnamon's in the upper corner, and Quince OS X's dark slip.
 */
@PaletteHolder
final class NoticeFaces {

    private static final Palette<Tone> XP = Palettes.declare(JsComputers.MODID, "notice/frames_xp",
            new Tone(0xFFFFFFE1, 0xFFFFFFE1, 0xFF000000, 0xFF000000, 0xFF000000, 0xFF606060, 0xFF2A5AD0, 0xFFFFFFFF,
                    0xFF000000));
    private static final Palette<Tone> SEVEN = Palettes.declare(JsComputers.MODID, "notice/frames_7",
            new Tone(0xFFFFFFFF, 0xFFE4E8F2, 0xFF76767C, 0xFF0A3A9C, 0xFF2A2A30, 0xFF8A8A90, 0xFF0A3A9C, 0xFFFFFFFF,
                    0xFF76767C));
    private static final Palette<Tone> TEN = Palettes.declare(JsComputers.MODID, "notice/frames_10",
            new Tone(0xFF1F1F1F, 0xFF1F1F1F, 0xFF484848, 0xFFFFFFFF, 0xFFA8A8A8, 0xFFA8A8A8, 0xFFF0B23A, 0xFF3A3A3A,
                    0xFF3A3A3A));
    private static final Palette<Tone> ELEVEN = Palettes.declare(JsComputers.MODID, "notice/frames_11",
            new Tone(0xF4F4F7FC, 0xF4F4F7FC, 0xFFC4CCD8, 0xFF1A1C20, 0xFF4A505A, 0xFF3A4048, 0xFF3A6AE0, 0xFFFFFFFF,
                    0xFFCCD4E0));
    private static final Palette<Tone> ELEVEN_DARK = Palettes.declare(JsComputers.MODID, "notice/frames_11_dark",
            new Tone(0xF42B2D33, 0xF42B2D33, 0xFF454852, 0xFFF2F3F6, 0xFFB4B8C2, 0xFFC8CCD6, 0xFF7FA6FF, 0xFF3A3D45,
                    0xFF50545E));
    private static final Palette<Tone> GNOME_2 = Palettes.declare(JsComputers.MODID, "notice/gnome_2",
            new Tone(0xFFFBFAF4, 0xFFFBFAF4, 0xFF6A665C, 0xFF1A1A1A, 0xFF3A3A3A, 0xFF6A665C, 0xFFE8A030, 0xFF2A5AB0,
                    0xFF6A665C));
    private static final Palette<Tone> QUINCE = Palettes.declare(JsComputers.MODID, "notice/quince_os_x",
            new Tone(0xC8101014, 0xC8101014, 0x50FFFFFF, 0xFFFFFFFF, 0xFFE4E4E8, 0xFFA8A8B0, 0xFF6AB8F0, 0xFFFFFFFF,
                    0x50FFFFFF));
    private static final Palette<Tone> OXYGEN = Palettes.declare(JsComputers.MODID, "notice/kde_4",
            new Tone(0xFFF4F5F6, 0xFFE3E6E8, 0xFFB0B6BC, 0xFF232629, 0xFF3A4044, 0xFF4A5054, 0xFF3DAEE9, 0xFFFCFCFC,
                    0xFFA8B0B6));
    /** The sign on a box that warns, and the shadow under any of them: {@code jsc:notice/common}. */
    private static final Palette<Common> COMMON = Palettes.declare(JsComputers.MODID, "notice/common",
            new Common(0x40000000, 0xFFF0C040, 0xFFB08010, 0xFF1A1A1A));

    private NoticeFaces() {
    }

    /** The one of that desktop as it looks now. */
    static NoticeFace of(final DesktopState desktop) {
        final OsSkin skin = desktop.prefs().skin();
        if (skin.twelve()) {
            return new Pane(desktop);
        }
        if (desktop.unixShell().active()) {
            return switch (skin.unixInk().desk()) {
                case GNOME -> new Gnome(desktop);
                case PLASMA -> new Plasma(desktop);
                case CINNAMON -> new Cinnamon(desktop);
            };
        }
        if (desktop.clearlooks()) {
            return new GnomeTwo(desktop);
        }
        if (desktop.kde4()) {
            return new OldPlasma(desktop);
        }
        if (desktop.periodPanel()) {
            return new Box(desktop);
        }
        return switch (desktop.panelStyle()) {
            case FRAMES_XP -> new Balloon(desktop);
            case FRAMES_7 -> new WhiteBalloon(desktop);
            case FRAMES_10 -> new Toast(desktop);
            case FRAMES_11, CHROMO, PLAYER, KDE, GNOME, CINNAMON -> new Card(desktop);
            case QUINCE_X -> new Slip(desktop);
            case DROIDIX -> new DroidixPane(desktop);
            // Nothing of theirs went by itself: what they had to say they said in a box, and waited.
            case FRAMES_95, CDE, OPEN_LOOK, CTWM, QUINCE_CLASSIC -> new Box(desktop);
        };
    }

    /* The shadow a card throws, then the card. */
    private static void card(final ShellPen pen, final int[] r, final float down, final Tone t) {
        pen.rect(r[0] + 2, r[1] + down, r[2], r[3], COMMON.get().shadow());
        pen.fall(r[0], r[1], r[2], r[3], t.card(), t.foot());
        pen.frame(r[0], r[1], r[2], r[3], t.edge(), ShellPen.THIN);
        pen.hit("ground", r[0], r[1], r[2], r[3], () -> { });
    }

    /* A wedge from a balloon towards what it came from, upright at its left: down from {@code y}, or up from it. */
    private static void tail(final ShellPen pen, final float x, final float y, final int fill, final int edge,
                             final boolean up) {
        for (int i = 0; i < 7; i++) {
            final float at = up ? y - i : y + i;
            pen.rect(x, at, 7 - i, 1, fill);
            pen.rect(x - ShellPen.THIN, at, ShellPen.THIN, 1, edge);
            pen.rect(x + 7 - i, at, ShellPen.THIN, 1, edge);
        }
    }

    private static void button(final ShellPen pen, final String id, final String label, final float x, final float y,
                               final float w, final float h, final int ground, final int edge, final int ink) {
        pen.rect(x, y, w, h, pen.over(x, y, w, h) ? PagePen.mix(ground, ink, 0.12) : ground);
        pen.frame(x, y, w, h, edge, ShellPen.THIN);
        pen.textMid(pen.cut(label, w - 6, ShellPen.SMALL), x + w / 2, y + h / 2 - 3, ink, ShellPen.SMALL);
        pen.hit(id, x, y, w, h, () -> { });
    }

    /** A window of the system's own with what it says and its buttons, which waits where it is. */
    private static final class Box extends NoticeFace {

        private static final int W = 206;
        private static final int TITLE = 14;
        private static final int WORDS_X = 45;
        private static final int BUTTON_W = 52;
        private static final int BUTTON_H = 15;
        private static final float STEP = 10;

        Box(final DesktopState desktop) {
            super(desktop);
        }

        @Override
        boolean waits() {
            return true;
        }

        @Override
        int[] box(final DesktopNotices.Balloon shown, final int tbY, final int sw) {
            final int h = TITLE + 12 + (int) (Math.max(2, this.said(shown).size()) * STEP) + BUTTON_H + 16;
            final int top = this.desktop.view().workAreaTop();
            return new int[] {(sw - W) / 2, top + Math.max(0, (tbY - top - h) / 2), W, h};
        }

        @Override
        void paint(final ShellPen pen, final DesktopNotices.Balloon shown, final int[] r) {
            final OsSkin skin = this.desktop.prefs().skin();
            final GuiGraphics g = pen.graphics();
            pen.rect(r[0] + 2, r[1] + 2, r[2], r[3], COMMON.get().shadow());
            skin.windowFrame(g, r[0], r[1], r[2], r[3], TITLE, 2);
            skin.titleBar(g, r[0] + 2, r[1] + 2, r[2] - 4, TITLE - 2);
            pen.bold(pen.cutBold(this.from(shown), r[2] - 20, ShellPen.SMALL), r[0] + 8, r[1] + 4.6F,
                    skin.titleText(), ShellPen.SMALL);
            pen.rect(r[0] + 3, r[1] + TITLE, r[2] - 6, r[3] - TITLE - 3, skin.windowBg());
            pen.hit("ground", r[0], r[1], r[2], r[3], () -> { });
            final float top = r[1] + TITLE + 9;
            final Common c = COMMON.get();
            if (shown.opens().isEmpty() && shown.battery() == null) {
                pen.rect(r[0] + 14, top - 1, 18, 18, c.sign());
                pen.frame(r[0] + 14, top - 1, 18, 18, c.signEdge(), ShellPen.THIN);
                pen.boldMid("!", r[0] + 23, top + 4, c.signInk(), ShellPen.WORDS);
            } else {
                this.icon(pen, shown, r[0] + 12, top - 2, 21, skin.text(), c.sign());
            }
            lines(pen, this.said(shown), r[0] + WORDS_X, top + 1, STEP, skin.text());
            final String action = action(shown);
            final float y = r[1] + r[3] - BUTTON_H - 7;
            if (action.isEmpty()) {
                this.push(pen, skin, "close", ShellPen.say(DesktopTexts.QUESTION_OK), r[0] + (r[2] - BUTTON_W) / 2, y);
                return;
            }
            this.push(pen, skin, "act", action, r[0] + r[2] / 2 - BUTTON_W - 8, y);
            this.push(pen, skin, "close", ShellPen.say(DesktopTexts.QUESTION_OK), r[0] + r[2] / 2 + 8, y);
        }

        private void push(final ShellPen pen, final OsSkin skin, final String id, final String label, final int x,
                          final float y) {
            skin.button(pen.graphics(), this.desktop.textFont(), x, Math.round(y), BUTTON_W, BUTTON_H,
                    pen.cut(label, BUTTON_W - 6, ShellPen.WORDS), pen.over(x, y, BUTTON_W, BUTTON_H), false,
                    "close".equals(id));
            pen.hit(id, x, y, BUTTON_W, BUTTON_H, () -> { });
        }

        /* Its heading as a sentence, then its words. */
        private List<String> said(final DesktopNotices.Balloon shown) {
            final char last = shown.title().isEmpty() ? '.' : shown.title().charAt(shown.title().length() - 1);
            final String title = Character.isLetterOrDigit(last) ? shown.title() + "." : shown.title();
            final List<String> out = new ArrayList<>(TextTable.wrap(title,
                    (int) ((W - WORDS_X - 10) / ShellPen.SMALL), this.desktop.textFont()::width));
            out.addAll(this.words(shown, W - WORDS_X - 10, true));
            return out;
        }
    }

    /** Frames XP's: pale yellow over the notification area, a wedge down to it, and what a press on it does. */
    private static final class Balloon extends NoticeFace {

        private static final int W = 196;

        Balloon(final DesktopState desktop) {
            super(desktop);
        }

        @Override
        int[] box(final DesktopNotices.Balloon shown, final int tbY, final int sw) {
            final int rows = this.words(shown, W - 16, true).size() + (click(shown).isEmpty() ? 0 : 1);
            final int h = 26 + rows * LINE;
            return new int[] {Math.max(4, sw - W - 16), tbY - h - 13, W, h};
        }

        @Override
        void paint(final ShellPen pen, final DesktopNotices.Balloon shown, final int[] r) {
            final Tone t = XP.get();
            card(pen, r, 2, t);
            tail(pen, r[0] + r[2] - 24, r[1] + r[3] - ShellPen.THIN, t.foot(), t.edge(), false);
            pen.rect(r[0] + 7, r[1] + 7, 9, 9, t.mark());
            pen.boldMid("i", r[0] + 11.5F, r[1] + 9, t.button(), ShellPen.SMALL);
            pen.bold(pen.cutBold(shown.title(), W - 38, ShellPen.SMALL), r[0] + 21, r[1] + 8, t.title(),
                    ShellPen.SMALL);
            cross(pen, r[0] + r[2] - 12, r[1] + 6, t.from());
            final float next = lines(pen, this.words(shown, W - 16, true), r[0] + 8, r[1] + 22, LINE, t.words());
            pen.text(click(shown), r[0] + 8, next, t.words(), ShellPen.SMALL);
        }
    }

    /** Frames 7's: the same place, white falling to a pale blue, with the picture of what it is about. */
    private static final class WhiteBalloon extends NoticeFace {

        private static final int W = 206;
        private static final int LEFT = 29;

        WhiteBalloon(final DesktopState desktop) {
            super(desktop);
        }

        @Override
        int[] box(final DesktopNotices.Balloon shown, final int tbY, final int sw) {
            final int rows = this.words(shown, W - LEFT - 8, true).size() + (click(shown).isEmpty() ? 0 : 1);
            final int h = 30 + rows * LINE;
            return new int[] {Math.max(4, sw - W - 14), tbY - h - 13, W, h};
        }

        @Override
        void paint(final ShellPen pen, final DesktopNotices.Balloon shown, final int[] r) {
            final Tone t = SEVEN.get();
            card(pen, r, 3, t);
            tail(pen, r[0] + r[2] - 52, r[1] + r[3] - ShellPen.THIN, t.foot(), t.edge(), false);
            this.icon(pen, shown, r[0] + 7, r[1] + 7, 16, t.words(), t.mark());
            pen.bold(pen.cutBold(shown.title(), W - LEFT - 18, ShellPen.SMALL), r[0] + LEFT, r[1] + 8, t.title(),
                    ShellPen.SMALL);
            cross(pen, r[0] + r[2] - 11, r[1] + 6, t.from());
            final float next = lines(pen, this.words(shown, W - LEFT - 8, true), r[0] + LEFT, r[1] + 22, LINE,
                    t.words());
            pen.text(click(shown), r[0] + LEFT, next, t.words(), ShellPen.SMALL);
        }
    }

    /** Frames 10's: a dark card flush with the edge of the screen, who sends it last, its two buttons in dark grey. */
    private static final class Toast extends NoticeFace {

        private static final int W = 190;
        private static final int LEFT = 40;

        Toast(final DesktopState desktop) {
            super(desktop);
        }

        @Override
        int[] box(final DesktopNotices.Balloon shown, final int tbY, final int sw) {
            final int h = 21 + this.words(shown, W - LEFT - 8, true).size() * LINE + 14
                    + (action(shown).isEmpty() ? 0 : 20);
            return new int[] {Math.max(0, sw - W), tbY - h - 5, W, h};
        }

        @Override
        void paint(final ShellPen pen, final DesktopNotices.Balloon shown, final int[] r) {
            final Tone t = TEN.get();
            card(pen, r, 0, t);
            this.icon(pen, shown, r[0] + 9, r[1] + 9, 24, t.title(), t.mark());
            pen.text(pen.cut(shown.title(), W - LEFT - 14, ShellPen.SMALL), r[0] + LEFT, r[1] + 9, t.title(),
                    ShellPen.SMALL);
            cross(pen, r[0] + r[2] - 11, r[1] + 7, t.from());
            final float next = lines(pen, this.words(shown, W - LEFT - 8, true), r[0] + LEFT, r[1] + 21, LINE,
                    t.words());
            pen.text(pen.cut(this.from(shown), W - LEFT - 8, ShellPen.SMALL), r[0] + LEFT, next, t.from(),
                    ShellPen.SMALL);
            final String action = action(shown);
            if (!action.isEmpty()) {
                button(pen, "act", action, r[0] + 9, r[1] + r[3] - 20, 84, 14, t.button(), t.buttonEdge(), t.title());
                button(pen, "later", ShellPen.say(DISMISS), r[0] + 97, r[1] + r[3] - 20, 84, 14, t.button(),
                        t.buttonEdge(), t.title());
            }
        }
    }

    /** Frames 11's: a light card that floats clear of the corner, who sends it along its head. */
    private static final class Card extends NoticeFace {

        private static final int W = 186;

        Card(final DesktopState desktop) {
            super(desktop);
        }

        @Override
        int[] box(final DesktopNotices.Balloon shown, final int tbY, final int sw) {
            final int h = 39 + this.words(shown, W - 18, true).size() * LINE + (action(shown).isEmpty() ? 0 : 20);
            return new int[] {Math.max(4, sw - W - 8), tbY - h - 4, W, h};
        }

        @Override
        void paint(final ShellPen pen, final DesktopNotices.Balloon shown, final int[] r) {
            final Tone t = (this.desktop.prefs().skin().isDark() ? ELEVEN_DARK : ELEVEN).get();
            card(pen, r, 3, t);
            this.icon(pen, shown, r[0] + 8, r[1] + 5, 10.67F, t.from(), t.mark());
            pen.text(pen.cut(this.from(shown), W - 60, ShellPen.SMALL), r[0] + 22, r[1] + 7, t.from(),
                    ShellPen.SMALL);
            cross(pen, r[0] + r[2] - 14, r[1] + 7, t.from());
            pen.bold(pen.cutBold(shown.title(), W - 18, ShellPen.SMALL), r[0] + 9, r[1] + 22, t.title(),
                    ShellPen.SMALL);
            lines(pen, this.words(shown, W - 18, true), r[0] + 9, r[1] + 33, LINE, t.words());
            final String action = action(shown);
            if (!action.isEmpty()) {
                button(pen, "act", action, r[0] + 9, r[1] + r[3] - 20, 82, 15, t.button(), t.buttonEdge(), t.title());
                button(pen, "later", ShellPen.say(DISMISS), r[0] + 95, r[1] + r[3] - 20, 82, 15, t.button(),
                        t.buttonEdge(), t.title());
            }
        }
    }

    /** Frames 12's: one of Autopilot's panes, its button in the fade. */
    private static final class Pane extends NoticeFace {

        private static final int W = 178;
        private static final float STEP = 10.67F;

        Pane(final DesktopState desktop) {
            super(desktop);
        }

        @Override
        AutopilotPen pen(final GuiGraphics g, final List<ShellPen.Hit> to) {
            return new AutopilotPen(g, this.desktop.textFont(), this.desktop.prefs().skin().isDark(), to,
                    this.desktop.hoverX(), this.desktop.hoverY());
        }

        @Override
        int[] box(final DesktopNotices.Balloon shown, final int tbY, final int sw) {
            final int h = Math.round(36 + this.words(shown, W - 16, true).size() * STEP
                    + (action(shown).isEmpty() ? 0 : 16));
            return new int[] {Math.max(4, sw - W - 8), tbY - h - 9, W, h};
        }

        @Override
        void paint(final ShellPen shell, final DesktopNotices.Balloon shown, final int[] r) {
            final AutopilotPen pen = (AutopilotPen) shell;
            pen.pane(r[0], r[1], r[2], r[3]);
            pen.hit("ground", r[0], r[1], r[2], r[3], () -> { });
            this.icon(pen, shown, r[0] + 7, r[1] + 6, 10.67F, pen.dim(), pen.link());
            pen.text(pen.cut(this.from(shown), W - 70, ShellPen.SMALL), r[0] + 21, r[1] + 8, pen.dim(),
                    ShellPen.SMALL);
            final boolean over = pen.over(r[0], r[1], r[2], r[3]);
            if (over) {
                cross(pen, r[0] + r[2] - 13, r[1] + 8, pen.dim());
            } else {
                pen.textTo(ShellPen.say(NOW), r[0] + r[2] - 8, r[1] + 8, pen.dim(), ShellPen.SMALL);
                pen.hit("close", r[0] + r[2] - 20, r[1] + 2, 20, 14, () -> { });
            }
            pen.bold(pen.cutBold(shown.title(), W - 16, ShellPen.SMALL), r[0] + 8, r[1] + 20, pen.ink(),
                    ShellPen.SMALL);
            lines(pen, this.words(shown, W - 16, true), r[0] + 8, r[1] + 30.67F, STEP, pen.ink());
            final String action = action(shown);
            if (!action.isEmpty()) {
                final float wide = Math.min(W - 64, Math.max(44, pen.buttonWide(action)));
                final float y = r[1] + r[3] - 19.33F;
                pen.button("act", action, r[0] + 8, y, wide, 14, true, () -> { });
                pen.button("later", ShellPen.say(DesktopTexts.LATER), r[0] + 12 + wide, y, 40, 14, false, () -> { });
            }
        }
    }

    /** GNOME 2's: a pale slip hanging from the tray of its upper panel, a stripe down its side. */
    private static final class GnomeTwo extends NoticeFace {

        private static final int W = 218;
        private static final int LEFT = 42;
        private static final int STEP = 12;

        GnomeTwo(final DesktopState desktop) {
            super(desktop);
        }

        @Override
        int[] box(final DesktopNotices.Balloon shown, final int tbY, final int sw) {
            final int h = 24 + this.words(shown, W - LEFT - 8, true).size() * STEP + (action(shown).isEmpty() ? 4 : 14);
            return new int[] {Math.max(4, sw - W - 8), this.desktop.view().workAreaTop() + 9, W, Math.max(36, h)};
        }

        @Override
        void paint(final ShellPen pen, final DesktopNotices.Balloon shown, final int[] r) {
            final Tone t = GNOME_2.get();
            card(pen, r, 2, t);
            pen.rect(r[0] + ShellPen.THIN, r[1] + ShellPen.THIN, 4, r[3] - 2 * ShellPen.THIN, t.mark());
            tail(pen, r[0] + r[2] - 94, r[1], t.card(), t.edge(), true);
            this.icon(pen, shown, r[0] + 11, r[1] + 8, 24, t.title(), t.mark());
            pen.bold(pen.cutBold(shown.title(), W - LEFT - 18, ShellPen.SMALL), r[0] + LEFT, r[1] + 9, t.title(),
                    ShellPen.SMALL);
            cross(pen, r[0] + r[2] - 11, r[1] + 6, t.from());
            final float next = lines(pen, this.words(shown, W - LEFT - 8, true), r[0] + LEFT, r[1] + 22, STEP,
                    t.words());
            link(pen, action(shown), r[0] + LEFT, next, t.button());
        }
    }

    /** GNOME's: under its clock, who sends it and when along its head, what it does in a word under it. */
    private static final class Gnome extends NoticeFace {

        private static final int W = 196;

        Gnome(final DesktopState desktop) {
            super(desktop);
        }

        @Override
        UnixPen pen(final GuiGraphics g, final List<ShellPen.Hit> to) {
            return unixPen(this.desktop, g, to);
        }

        @Override
        int[] box(final DesktopNotices.Balloon shown, final int tbY, final int sw) {
            final int h = 40 + this.words(shown, W - 18, true).size() * LINE + (action(shown).isEmpty() ? 0 : 7);
            return new int[] {(sw - W) / 2, this.desktop.view().workAreaTop() + 4, W, h};
        }

        @Override
        void paint(final ShellPen shell, final DesktopNotices.Balloon shown, final int[] r) {
            final UnixPen pen = (UnixPen) shell;
            final UnixPanes.Tone t = this.desktop.unixShell().tone(pen);
            plate(this.desktop, pen, r, t);
            this.icon(pen, shown, r[0] + 8, r[1] + 7, 10.67F, t.dim(), pen.colours().accent());
            pen.text(pen.cut(this.from(shown), W - 90, ShellPen.SMALL), r[0] + 23, r[1] + 9, t.dim(), ShellPen.SMALL);
            pen.textTo(ShellPen.say(JUST_NOW), r[0] + r[2] - 22, r[1] + 9, t.dim(), ShellPen.SMALL);
            cross(pen, r[0] + r[2] - 14, r[1] + 9, t.dim());
            pen.bold(pen.cutBold(shown.title(), W - 18, ShellPen.SMALL), r[0] + 9, r[1] + 23, t.ink(), ShellPen.SMALL);
            final float next = lines(pen, this.words(shown, W - 18, true), r[0] + 9, r[1] + 34, LINE, t.ink());
            link(pen, action(shown), r[0] + 9, next + 1, PagePen.mix(pen.colours().accent(), t.ink(), 0.25));
        }
    }

    /** Plasma's: over the end of its panel, a band across its head with the line of how long it still stays. */
    private static final class Plasma extends NoticeFace {

        private static final int W = 192;

        Plasma(final DesktopState desktop) {
            super(desktop);
        }

        @Override
        UnixPen pen(final GuiGraphics g, final List<ShellPen.Hit> to) {
            return unixPen(this.desktop, g, to);
        }

        @Override
        int[] box(final DesktopNotices.Balloon shown, final int tbY, final int sw) {
            return plasmaBox(shown, this.words(shown, W - 18, false).size(), tbY, sw);
        }

        @Override
        void paint(final ShellPen shell, final DesktopNotices.Balloon shown, final int[] r) {
            final UnixPen pen = (UnixPen) shell;
            final UnixPanes.Tone t = this.desktop.unixShell().tone(pen);
            final UnixInk.Colours c = pen.colours();
            plate(this.desktop, pen, r, t);
            pen.rect(r[0], r[1] + 15, r[2], r[3] - 15, t.card());
            plasma(pen, shown, r, new Tone(t.card(), t.plate(), c.line(), t.ink(), t.dim(), t.dim(), c.accent(),
                    t.card(), c.line()), this.from(shown), this.words(shown, W - 18, false));
            this.icon(pen, shown, r[0] + 5, r[1] + 2, 10.67F, t.dim(), c.accent());
            if (shown.battery() != null) {
                this.battery(pen, shown.battery(), r[0] + 9, r[1] + r[3] - 20, W - 18, t.track(), c.accent(), t.ink(),
                        t.dim());
            }
        }
    }

    /** KDE 4's, as its Plasma first drew them, in the light greys it came with. */
    private static final class OldPlasma extends NoticeFace {

        OldPlasma(final DesktopState desktop) {
            super(desktop);
        }

        @Override
        int[] box(final DesktopNotices.Balloon shown, final int tbY, final int sw) {
            return plasmaBox(shown, this.words(shown, Plasma.W - 18, false).size(), tbY, sw);
        }

        @Override
        void paint(final ShellPen pen, final DesktopNotices.Balloon shown, final int[] r) {
            final Tone t = OXYGEN.get();
            pen.rect(r[0] + 2, r[1] + 3, r[2], r[3], COMMON.get().shadow());
            pen.rect(r[0], r[1], r[2], r[3], t.card());
            pen.frame(r[0], r[1], r[2], r[3], t.edge(), ShellPen.THIN);
            pen.hit("ground", r[0], r[1], r[2], r[3], () -> { });
            plasma(pen, shown, r, t, this.from(shown), this.words(shown, Plasma.W - 18, false));
            this.icon(pen, shown, r[0] + 5, r[1] + 2, 10.67F, t.from(), t.mark());
            if (shown.battery() != null) {
                this.battery(pen, shown.battery(), r[0] + 9, r[1] + r[3] - 20, r[2] - 18, t.buttonEdge(), t.mark(),
                        t.title(), t.words());
            }
        }
    }

    /**
     * Cinnamon's: in the upper corner, as dark as its panel under any theme, the picture large at its left and its
     * button in the theme's colour.
     */
    private static final class Cinnamon extends NoticeFace {

        private static final int W = 216;
        private static final int LEFT = 38;

        Cinnamon(final DesktopState desktop) {
            super(desktop);
        }

        @Override
        UnixPen pen(final GuiGraphics g, final List<ShellPen.Hit> to) {
            return unixPen(this.desktop, g, to);
        }

        @Override
        int[] box(final DesktopNotices.Balloon shown, final int tbY, final int sw) {
            final int h = 27 + this.words(shown, W - LEFT - 8, true).size() * LINE + (action(shown).isEmpty() ? 0 : 16);
            return new int[] {Math.max(4, sw - W - 8), 8, W, Math.max(40, h)};
        }

        @Override
        void paint(final ShellPen shell, final DesktopNotices.Balloon shown, final int[] r) {
            final UnixPen pen = (UnixPen) shell;
            final int bar = pen.colours().bar();
            final int ink = pen.colours().barInk();
            pen.plate(r[0], r[1], r[2], r[3], bar, this.desktop.unixShell().shade());
            pen.hit("ground", r[0], r[1], r[2], r[3], () -> { });
            pen.frame(r[0], r[1], r[2], r[3], PagePen.mix(bar, ink, 0.25), ShellPen.THIN);
            this.icon(pen, shown, r[0] + 8, r[1] + 9, 24, ink, pen.colours().accent());
            pen.bold(pen.cutBold(shown.title(), W - LEFT - 18, ShellPen.SMALL), r[0] + LEFT, r[1] + 9, ink,
                    ShellPen.SMALL);
            cross(pen, r[0] + r[2] - 13, r[1] + 8, PagePen.mix(bar, ink, 0.6));
            final float next = lines(pen, this.words(shown, W - LEFT - 8, true), r[0] + LEFT, r[1] + 21, LINE,
                    PagePen.mix(bar, ink, 0.8));
            final String action = action(shown);
            if (!action.isEmpty()) {
                final int accent = pen.colours().accent();
                button(pen, "act", action, r[0] + LEFT, next + 2, Math.min(W - LEFT - 10, Math.max(50,
                        pen.wide(action, ShellPen.SMALL) + 14)), 13, accent, accent, pen.ink().onAccent());
            }
        }
    }

    /** Quince OS X's: a dark see-through slip under the end of its menu bar, with no button of any kind. */
    private static final class Slip extends NoticeFace {

        private static final int W = 208;
        private static final int LEFT = 40;

        Slip(final DesktopState desktop) {
            super(desktop);
        }

        @Override
        int[] box(final DesktopNotices.Balloon shown, final int tbY, final int sw) {
            final int rows = this.words(shown, W - LEFT - 8, true).size() + (click(shown).isEmpty() ? 0 : 1);
            return new int[] {Math.max(4, sw - W - 8), this.desktop.view().workAreaTop() + 6, W, Math.max(40,
                    26 + rows * LINE)};
        }

        @Override
        void paint(final ShellPen pen, final DesktopNotices.Balloon shown, final int[] r) {
            final Tone t = QUINCE.get();
            pen.rect(r[0], r[1], r[2], r[3], t.card());
            pen.frame(r[0], r[1], r[2], r[3], t.edge(), ShellPen.THIN);
            pen.hit("ground", r[0], r[1], r[2], r[3], () -> { });
            this.icon(pen, shown, r[0] + 9, r[1] + 10, 24, t.title(), t.mark());
            pen.bold(pen.cutBold(shown.title(), W - LEFT - 8, ShellPen.SMALL), r[0] + LEFT, r[1] + 10, t.title(),
                    ShellPen.SMALL);
            final float next = lines(pen, this.words(shown, W - LEFT - 8, true), r[0] + LEFT, r[1] + 23, LINE,
                    t.words());
            pen.text(click(shown), r[0] + LEFT, next, t.from(), ShellPen.SMALL);
            // With the pointer on it, the cross that puts it away without opening anything.
            if (pen.over(r[0], r[1], r[2], r[3])) {
                cross(pen, r[0] + r[2] - 12, r[1] + 6, t.from());
            }
        }
    }

    /** Droidix's: a pane of its glass down from the hour, where its notices are kept. */
    private static final class DroidixPane extends NoticeFace {

        private static final int W = 180;
        private static final int LEFT = 28;
        private static final int STEP = 9;

        DroidixPane(final DesktopState desktop) {
            super(desktop);
        }

        @Override
        DroidixPen pen(final GuiGraphics g, final List<ShellPen.Hit> to) {
            return new DroidixPen(g, this.desktop.textFont(), to, this.desktop.hoverX(), this.desktop.hoverY());
        }

        @Override
        int[] box(final DesktopNotices.Balloon shown, final int tbY, final int sw) {
            final int h = Math.max(29, 22 + this.words(shown, W - LEFT - 10, true).size() * STEP
                    + (action(shown).isEmpty() || shown.action().isEmpty() ? 0 : 18));
            return new int[] {8, DroidixShell.BAR + 5, W, h};
        }

        @Override
        void paint(final ShellPen shell, final DesktopNotices.Balloon shown, final int[] r) {
            final DroidixPen pen = (DroidixPen) shell;
            final DroidixInk.Colours c = pen.colours();
            pen.panel(r[0], r[1], r[2], r[3]);
            pen.hit("ground", r[0], r[1], r[2], r[3], () -> { });
            DroidixNotices.icon(this.desktop, pen, shown.opens(), r[0] + 7, r[1] + 7);
            pen.text(pen.cut(shown.title(), W - 46, ShellPen.SMALL), r[0] + LEFT, r[1] + 7, c.ink(), ShellPen.SMALL);
            cross(pen, r[0] + r[2] - 12, r[1] + 7, c.dim());
            lines(pen, this.words(shown, W - LEFT - 10, true), r[0] + LEFT, r[1] + 17, STEP, c.dim());
            if (!shown.action().isEmpty()) {
                final float each = (W - LEFT - 14) / 2.0F;
                final float y = r[1] + r[3] - 17;
                button(pen, "act", shown.action(), r[0] + LEFT, y, each, 12, c.chosen(), c.line(), c.onChosen());
                button(pen, "later", ShellPen.say(DesktopTexts.LATER), r[0] + LEFT + each + 4, y, each, 12, c.card(),
                        c.line(), c.ink());
            }
        }
    }

    private static UnixPen unixPen(final DesktopState desktop, final GuiGraphics g, final List<ShellPen.Hit> to) {
        return new UnixPen(g, desktop.textFont(), desktop.prefs().unixPanel(), to, desktop.hoverX(),
                desktop.hoverY());
    }

    /* The theme's plate, its glass lit along the foot where it is of glass. */
    private static void plate(final DesktopState desktop, final UnixPen pen, final int[] r, final UnixPanes.Tone t) {
        pen.plate(r[0], r[1], r[2], r[3], t.plate(), desktop.unixShell().shade());
        if (pen.ink().glass()) {
            pen.light(r[0], r[1] + r[3] - ShellPen.THIN, r[2], ShellPen.THIN);
        }
        pen.hit("ground", r[0], r[1], r[2], r[3], () -> { });
    }

    private static void link(final ShellPen pen, final String said, final float x, final float y, final int ink) {
        if (said.isEmpty()) {
            return;
        }
        final float wide = pen.wide(said, ShellPen.SMALL);
        pen.text(said, x, y, ink, ShellPen.SMALL);
        if (pen.over(x - 2, y - 2, wide + 4, 11)) {
            pen.rect(x, y + 7.33F, wide, ShellPen.THIN, ink);
        }
        pen.hit("act", x - 2, y - 2, wide + 4, 11, () -> { });
    }

    private static int[] plasmaBox(final DesktopNotices.Balloon shown, final int lines, final int tbY, final int sw) {
        final int h = 38 + lines * NoticeFace.LINE + (shown.battery() == null ? 0 : 20)
                + (NoticeFace.action(shown).isEmpty() ? 0 : 17);
        return new int[] {Math.max(4, sw - Plasma.W - 8), tbY - h - 7, Plasma.W, h};
    }

    /* The band with who sends it and the line running out, the title and its words, and its one button at the right. */
    private static void plasma(final ShellPen pen, final DesktopNotices.Balloon shown, final int[] r, final Tone t,
                               final String from, final List<String> words) {
        pen.rect(r[0], r[1], r[2], 15, t.foot());
        pen.text(pen.cut(from, r[2] - 40, ShellPen.SMALL), r[0] + 19, r[1] + 4.4F, t.from(), ShellPen.SMALL);
        NoticeFace.cross(pen, r[0] + r[2] - 13, r[1] + 5, t.from());
        pen.rect(r[0], r[1] + 14.4F, (float) (r[2] * shown.left(System.currentTimeMillis())), ShellPen.EDGE, t.mark());
        pen.bold(pen.cutBold(shown.title(), r[2] - 18, ShellPen.SMALL), r[0] + 9, r[1] + 21, t.title(),
                ShellPen.SMALL);
        NoticeFace.lines(pen, words, r[0] + 9, r[1] + 32, NoticeFace.LINE, t.words());
        final String action = NoticeFace.action(shown);
        if (!action.isEmpty()) {
            final float wide = Math.min(r[2] - 18, Math.max(54, pen.wide(action, ShellPen.SMALL) + 14));
            button(pen, "act", action, r[0] + r[2] - 8 - wide, r[1] + r[3] - (shown.battery() == null ? 20 : 38), wide,
                    14, t.button(), t.buttonEdge(), t.title());
        }
    }

    /**
     * What a notice is drawn in: its card at its head and at its foot, the line round it, its title and its words, what
     * is quieter, its mark, and the ground and the line of a button.
     */
    private record Tone(int card, int foot, int edge, int title, int words, int from, int mark, int button,
                        int buttonEdge) {
    }

    /** What several share: the shadow, and the sign of a box that warns, its edge and what is written on it. */
    private record Common(int shadow, int sign, int signEdge, int signInk) {
    }
}
