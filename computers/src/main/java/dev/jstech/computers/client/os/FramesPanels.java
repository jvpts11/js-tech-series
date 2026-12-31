/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.FramesEmblem;
import dev.jstech.computers.gui.TaskbarGroups;
import dev.jstech.computers.os.PanelStyle;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.MutableComponent;

/**
 * The bars the Frames systems put their open windows on.
 *
 * <p>There are two, and they are a generation apart. The classic one runs along the bottom with a Start
 * button at the left corner, a named button per open program beside it, and the notification area sunken
 * into the right end; Frames 95 draws it in bevelled grey and Frames XP in the blue gradient with the green
 * Start pill and the quick launch strip. The modern one is a flat dark band whose Start button and program
 * icons sit centered together, each icon carrying a mark underneath that says what its program is doing,
 * with no window titles at all.
 *
 * <p>Both take their measurements from the same task strip the clicks are tested against, so a button a
 * player sees and the button they hit are the same rectangle. What differs is only how the state behind it
 * is shown: the classic bar says it with a pushed-in button, the modern one with a pill or a dot.
 *
 * <p>The colours each bar adds to its theme's are the palettes {@code jsc:panel/frames_95},
 * {@code jsc:panel/frames_xp} and {@code jsc:panel/frames_11}.
 */
@PaletteHolder
final class FramesPanels {

    private final DesktopState desktop;

    private static final Palette<Classic> CLASSIC = Palettes.declare(JsComputers.MODID, "panel/frames_95",
            new Classic(0xFFFFFFFF, 0xFFFFFFFF, 0xFF808080, 0xFF000000, 0x30FFFFFF, 0xFF606060, 0xFFC0C0C0));
    private static final Palette<Classic> SERVER = Palettes.declare(JsComputers.MODID, "panel/frames_server_2003",
            new Classic(0xFFFFFFFF, 0xFFFFFFFF, 0xFF808080, 0xFF000000, 0x30FFFFFF, 0xFF606060, 0xFFE8E6E0));
    private static final Palette<Luna> LUNA = Palettes.declare(JsComputers.MODID, "panel/frames_xp",
            new Luna(0xFF4A86D4, 0xFF1C4D9C, 0xFF8FBCEC, 0x38FFFFFF, 0xFFD0DCF0,
                    0xFF1A53C4, 0xFF0D3590, 0xFF4A83E6, 0xFF0A2C7A, 0xFFFFFFFF,
                    0x30FFFFFF, 0xFF2C5FA8, 0xFF6FA3EF,
                    0xFF1E4FBC, 0xFF3670DC, 0x40000000, 0xFF5B95DD, 0xFF2C5FA8, 0x33FFFFFF, 0xFF1A4CBF,
                    0x3AFFFFFF, 0xFFFFFFFF,
                    0xFF8FDD72, 0xFF57C04B, 0xFF4CB745, 0xFF2E9A33, 0xFF2E9A33, 0xFF24802A));
    private static final Palette<Modern> MODERN = Palettes.declare(JsComputers.MODID, "panel/frames_11",
            new Modern(0xF01E1F23, 0x18FFFFFF, 0x18FFFFFF, 0x26FFFFFF, 0x901E1F23, 0xFFE6E8EC, 0xFFE3E5EE,
                    0xFF4C84F0, 0xFF8A93A4, 0xFF5E6570, 0x10FFFFFF, 0x40FFFFFF));

    FramesPanels(final DesktopState desktop) {
        this.desktop = desktop;
    }

    /**
     * The Frames 95 and XP taskbar, and the plain one a Legacy-era Frames desktop wears: background, Start
     * button, the row of named window buttons, and the notification area, each in the edition's own dress. Frames
     * Server 2003 keeps XP's quick launch on a bar of grey.
     */
    void renderClassic(final GuiGraphics g, final int tbY, final int sw, final int sh,
                       final int lmx, final int lmy) {
        final boolean xp = desktop.lunaPanel();
        drawBand(g, tbY, sw, sh, xp);
        drawStart(g, tbY, sh, xp);

        final TaskStrip strip = desktop.taskbar().strip(sw);
        if (desktop.isPanel(PanelStyle.FRAMES_XP)) {
            drawQuickLaunch(g, strip, tbY, sh, lmx, lmy);
        }
        drawTasks(g, strip, tbY, sh, xp);
        drawNotificationArea(g, tbY, sw, sh, xp);
    }

    /**
     * The Frames 11 taskbar: a dark bar with the Start logo and the open windows' icons centered, each app
     * carrying an indicator under it (a wide pill for the focused window, a short dot otherwise), and the
     * clock pinned to the right.
     */
    void renderModern(final GuiGraphics g, final int tbY, final int sw, final int lmx, final int lmy) {
        final Modern c = MODERN.get();
        final int bottom = tbY + DesktopScreen.TASKBAR_H;
        g.fill(0, tbY, sw, bottom, c.bar());          // dark, slightly translucent bar
        g.fill(0, tbY, sw, tbY + 1, c.hairline());    // faint top hairline

        final int iconY = tbY + (DesktopScreen.TASKBAR_H - DesktopScreen.WIN11_ICON) / 2;

        /*
         * Start: follows the taskbar alignment (centered as the leftmost of the centered group, or left
         * corner), with a hover highlight, the four-pane blue logo, no text.
         */
        final int startX = desktop.taskbar().modernStartLeft(sw);
        if (lmx >= startX && lmx < startX + DesktopScreen.WIN11_SLOT && lmy >= tbY) {
            g.fill(startX, tbY + 2, startX + DesktopScreen.WIN11_SLOT, bottom - 2, c.hover());
        }
        final OsSkin skin = desktop.prefs().skin();
        final AutopilotPen pen = skin.twelve() ? new AutopilotPen(g, desktop.textFont(), skin.isDark(), null, lmx, lmy)
                : null;
        if (pen != null) {
            if (desktop.start().isOpen()) {
                g.fill(startX, tbY + 2, startX + DesktopScreen.WIN11_SLOT, bottom - 2, c.active());
            }
            pen.mark(startX + (DesktopScreen.WIN11_SLOT - 11.33F) / 2, tbY + 6.33F, 5.33F, ShellPen.THIN);
        } else {
            drawModernStart(g, startX + (DesktopScreen.WIN11_SLOT - 11) / 2, iconY + 2);
        }
        // Frames 12 asks Autopilot from a box right of Start, its neural processor marked beside the tray.
        FramesAutopilot.drawBox(g, desktop.textFont(), desktop, startX + DesktopScreen.WIN11_SLOT, tbY,
                desktop.tray().taskStripRight(sw), lmx, lmy);

        /*
         * One icon per program, CENTERED: the pinned ones first, then the open ones, each with a hover or
         * active background and an indicator underneath that says how it stands. A pinned program with
         * nothing open is the icon alone; an open one carries a dot; the one in front a wide pill; a
         * program with several windows has the edge of a second button behind its own, on Frames 12 its mark split
         * in two; and a program whose windows are all put away sits dimmed.
         */
        final TaskStrip strip = desktop.taskbar().strip(sw);
        for (int i = 0; i < strip.entries().size(); i++) {
            final TaskbarGroups.Entry entry = strip.entries().get(i);
            final int ix = strip.x()[i];
            // Never under the notification area, where no click would reach it.
            if (ix + DesktopScreen.WIN11_SLOT > strip.right()) {
                break;
            }
            final boolean hover = lmx >= ix && lmx < ix + DesktopScreen.WIN11_SLOT && lmy >= tbY;
            final boolean active = entry.state() == TaskbarGroups.State.ACTIVE;
            final boolean shown = entry.key().equals(desktop.openTaskPopup());
            if (pen == null && entry.windows() > 1) {
                final int edge = ix + DesktopScreen.WIN11_SLOT;
                g.fill(ix + 3, tbY + 2, edge, bottom - 4, c.behind());
                g.fill(edge, tbY + 3, edge + 1, bottom - 4, c.behindEdge());
            }
            if (hover || active || shown) {
                g.fill(ix + 1, tbY + 2, ix + DesktopScreen.WIN11_SLOT - 1, bottom - 2,
                        active ? c.active() : c.hover());
            }
            final int iconX = ix + (DesktopScreen.WIN11_SLOT - DesktopScreen.WIN11_ICON) / 2;
            ProgramIcons.draw(g, iconX, iconY, DesktopScreen.WIN11_ICON, DesktopScreen.WIN11_ICON - 2,
                    desktop.programIdFor(entry.key()), pen == null ? "frames_11" : desktop.icons());
            if (entry.state() == TaskbarGroups.State.MINIMIZED) {
                g.fill(iconX, iconY, iconX + DesktopScreen.WIN11_ICON,
                        iconY + DesktopScreen.WIN11_ICON - 2, c.minimizedShade());
            }
            if (pen == null) {
                drawModernIndicator(g, ix + DesktopScreen.WIN11_SLOT / 2, bottom, entry);
            } else {
                drawFade(pen, ix + DesktopScreen.WIN11_SLOT / 2, bottom, entry);
            }
        }

        desktop.tray().draw(g, tbY, sw, c.trayInk());
    }

    /** Whether a desktop-local point is on the bottom panel's Start button. */
    boolean startButtonHit(final double mx, final double my, final int tbY) {
        if (desktop.lunaPanel()) {
            return my >= tbY && mx >= 0 && mx <= DesktopScreen.XP_START_W;
        }
        return my >= tbY + 3 && mx >= 4 && mx <= 58;
    }

    /* The grey bar's own colours: Frames 95's, or those of the server that kept it. */
    private Classic classic() {
        return desktop.serverLook() == null ? CLASSIC.get() : SERVER.get();
    }

    /** The bar itself: Frames 95 in flat grey with a light top edge, Frames XP in the blue gradient. */
    private void drawBand(final GuiGraphics g, final int tbY, final int sw, final int sh, final boolean xp) {
        if (xp) {
            final Luna c = LUNA.get();
            g.fillGradient(0, tbY, sw, sh, c.bandFrom(), c.bandTo());
            g.fill(0, tbY, sw, tbY + 1, c.bandTop());
        } else {
            g.fill(0, tbY, sw, sh, desktop.themeColours().taskbar());
            g.fill(0, tbY, sw, tbY + 1, classic().bandTop());
        }
    }

    /** The Start button, which each Frames version draws its own way and with its own mark. */
    private void drawStart(final GuiGraphics g, final int tbY, final int sh, final boolean xp) {
        if (xp) {
            drawXpStart(g, tbY, sh);
            return;
        }
        final Classic c = classic();
        final int sbW = 54;
        g.fill(4, tbY + 3, 4 + sbW, sh - 3, desktop.themeColours().startButton());
        bevel(g, 4, tbY + 3, sbW, DesktopScreen.TASKBAR_H - 6, c.bevelLight(), c.bevelDark());
        // The edition's own mark, the same one its setup and its boot screen wear.
        FramesEmblem.draw(g, 8, tbY + 7, desktop.panelStyle());
        final MutableComponent start = GameText.component(PanelTexts.START);
        Draw.text(g, desktop.textFont(), desktop.serverLook() == null ? start : start.withStyle(ChatFormatting.BOLD),
                8 + FramesEmblem.SIZE + 3, tbY + 8, c.startInk());
    }

    /**
     * The row of window buttons. The program in front reads as a pushed-in button, the way a taskbar has
     * always said which program you are actually looking at; one whose windows are all put away sits raised
     * and paler, so it reads as "on the panel only".
     */
    private void drawTasks(final GuiGraphics g, final TaskStrip strip, final int tbY,
                           final int sh, final boolean xp) {
        final Classic classic = classic();
        final Luna luna = LUNA.get();
        for (int i = 0; i < strip.entries().size(); i++) {
            final TaskbarGroups.Entry entry = strip.entries().get(i);
            final int bx = strip.x()[i];
            final int btnW = strip.w()[i];
            if (btnW == 0) {
                continue; // on the quick launch only, or not shown at all
            }
            if (bx + btnW > strip.right()) {
                break;
            }
            final boolean active = entry.state() == TaskbarGroups.State.ACTIVE;
            final boolean minimized = entry.state() == TaskbarGroups.State.MINIMIZED;
            taskButton(g, bx, tbY + 3, btnW, DesktopScreen.TASKBAR_H - 6, active);
            if (minimized) {
                g.fill(bx + 1, tbY + 4, bx + btnW - 1, sh - 4, xp ? luna.minimizedWash() : classic.minimizedWash());
            }
            ProgramIcons.draw(g, bx + 4, tbY + 6, 12, 12, desktop.programIdFor(entry.key()), desktop.icons());
            /*
             * No shadow: the taskbar button name sits on a solid button, where a shadow only muddies it
             * (a dark blob behind the dark 95 text, a halo behind the light XP text).
             */
            final boolean several = entry.windows() > 1;
            final int textColor = minimized
                    ? (xp ? luna.minimizedInk() : classic.minimizedInk())
                    : desktop.themeColours().startText();
            Draw.text(g, desktop.textFont(),
                    desktop.shorten(desktop.taskbar().label(entry), TaskbarModel.titleRoom(btnW - (several ? 8 : 0))),
                    bx + 20, tbY + 8, textColor);
            if (several) {
                TaskbarModel.drawCaret(g, bx + btnW - 8, tbY + 10, textColor);
            }
        }
    }

    /** The notification area, dressed in each version's own frame: XP inset in blue, 95 sunken in grey. */
    private void drawNotificationArea(final GuiGraphics g, final int tbY, final int sw, final int sh,
                                      final boolean xp) {
        final int trayX = desktop.tray().left(sw);
        if (xp) {
            final Luna c = LUNA.get();
            g.fillGradient(trayX, tbY + 2, sw, sh - 2, c.trayFrom(), c.trayTo());
            g.fill(trayX, tbY + 2, trayX + 1, sh - 2, c.trayEdge()); // the lit left edge
            g.fill(trayX + 1, tbY + 2, trayX + 2, sh - 2, c.trayShadow()); // and its inset shadow
            desktop.tray().draw(g, tbY, sw, c.trayInk());
            return;
        }
        if (desktop.isPanel(PanelStyle.FRAMES_95) || desktop.serverLook() != null) {
            final Classic c = classic();
            g.fill(trayX, tbY + 3, sw - 2, sh - 3, desktop.themeColours().taskbar());
            bevel(g, trayX, tbY + 3, sw - 2 - trayX, DesktopScreen.TASKBAR_H - 6, c.bevelDark(), c.bevelLight());
        }
        desktop.tray().draw(g, tbY, sw, desktop.themeColours().startText());
    }

    /**
     * The Frames XP quick launch: the pinned programs as small icons right after Start, with a rule
     * between them and the task buttons, the way that desktop kept them.
     */
    private void drawQuickLaunch(final GuiGraphics g, final TaskStrip strip, final int tbY,
                                 final int sh, final int lmx, final int lmy) {
        if (strip.quickCount() == 0) {
            return;
        }
        final Luna c = LUNA.get();
        final boolean grey = !desktop.lunaPanel();
        int j = 0;
        for (final TaskbarGroups.Entry entry : strip.entries()) {
            if (!entry.pinned()) {
                continue;
            }
            final int qx = strip.quickX() + j * TaskStrip.QL_W;
            if (lmx >= qx && lmx < qx + TaskStrip.QL_W && lmy >= tbY) {
                g.fill(qx, tbY + 3, qx + TaskStrip.QL_W, sh - 3, grey ? classic().minimizedWash() : c.quickHover());
            }
            ProgramIcons.draw(g, qx + 2, tbY + 6, 12, 12, desktop.programIdFor(entry.key()), desktop.icons());
            j++;
        }
        final int rule = strip.quickX() + strip.quickCount() * TaskStrip.QL_W + 2;
        g.fill(rule, tbY + 5, rule + 1, sh - 5, grey ? classic().bevelDark() : c.ruleDark());
        g.fill(rule + 1, tbY + 5, rule + 2, sh - 5, grey ? classic().bevelLight() : c.ruleLight());
    }

    /** Draws a taskbar window button in the system's style (95 bevelled, XP gradient, 11 flat). */
    private void taskButton(final GuiGraphics g, final int x, final int y, final int w, final int h,
                            final boolean active) {
        // The server on XP's desktop has Frames 95's buttons, the one in front lighter for being pushed in.
        switch (desktop.serverLook() == null ? desktop.panelStyle() : PanelStyle.FRAMES_95) {
            case FRAMES_XP -> {
                final Luna c = LUNA.get();
                if (active) {
                    // Pushed in: the gradient runs the other way, with a shadow along the top edge.
                    g.fillGradient(x, y, x + w, y + h, c.activeFrom(), c.activeTo());
                    g.fill(x, y, x + w, y + 1, c.activeShade());
                } else {
                    g.fillGradient(x, y, x + w, y + h, c.idleFrom(), c.idleTo());
                    g.fill(x, y, x + w, y + 1, c.idleGloss());
                }
                desktop.drawOutline(g, x, y, w, h, c.buttonEdge());
            }
            case FRAMES_11 -> g.fill(x, y, x + w, y + h, MODERN.get().classicButton());
            default -> {
                final Classic c = classic();
                g.fill(x, y, x + w, y + h, active ? c.pressed() : desktop.themeColours().taskButton());
                // The classic bevel inverts when the button is pressed: dark on top, light underneath.
                bevel(g, x, y, w, h, active ? c.bevelDark() : c.bevelLight(), active ? c.bevelLight() : c.bevelDark());
            }
        }
    }

    /**
     * The Frames XP Start button: a glossy green pill flush with the left edge and rounded at its right end,
     * carrying the four-pane flag and the word in italics. It is the one control of that desktop everybody
     * pictures, and a plain green rectangle never read as it.
     */
    private void drawXpStart(final GuiGraphics g, final int tbY, final int sh) {
        final Luna c = LUNA.get();
        final int top = tbY + 1;
        final int bottom = sh - 1;
        final int h = bottom - top;
        final int round = 6;
        xpStartBand(g, c, 0, top, DesktopScreen.XP_START_W - round, h);
        for (int i = 0; i < round; i++) {
            final double d = i + 1;
            final int inset = (int) Math.round(round - Math.sqrt(Math.max(0.0, round * round - d * d)));
            xpStartBand(g, c, DesktopScreen.XP_START_W - round + i, top + inset, 1, h - inset * 2);
        }
        // The gloss along the top.
        g.fill(2, top + 1, DesktopScreen.XP_START_W - round, top + 1 + h / 3, c.startGloss());
        // The edition's own mark, the same one its setup and its boot screen wear.
        final int fx = 7;
        final int fy = tbY + 7;
        FramesEmblem.draw(g, fx, fy, PanelStyle.FRAMES_XP);
        Draw.text(g, desktop.textFont(), GameText.component(PanelTexts.XP_START)
                        .withStyle(ChatFormatting.BOLD, ChatFormatting.ITALIC),
                fx + 13, tbY + 8, c.startInk());
    }

    /** One vertical slice of the Start pill: light crown, body, and a darker foot, as the Luna button had. */
    private static void xpStartBand(final GuiGraphics g, final Luna c, final int x, final int y, final int w,
                                    final int h) {
        if (w <= 0 || h <= 0) {
            return;
        }
        final int q = Math.max(1, h / 4);
        g.fillGradient(x, y, x + w, y + q, c.pillCrownFrom(), c.pillCrownTo());
        g.fillGradient(x, y + q, x + w, y + h - q, c.pillBodyFrom(), c.pillBodyTo());
        g.fillGradient(x, y + h - q, x + w, y + h, c.pillFootFrom(), c.pillFootTo());
    }

    /** The Frames 11 Start glyph, the edition's mark centred in the eleven pixels its slot keeps for it. */
    private static void drawModernStart(final GuiGraphics g, final int x, final int y) {
        FramesEmblem.draw(g, x + 1, y + 1, PanelStyle.FRAMES_11);
    }

    /** The mark under a Frames 11 icon: what the program is doing, in the bar's own language. */
    private static void drawModernIndicator(final GuiGraphics g, final int cx, final int bottom,
                                            final TaskbarGroups.Entry entry) {
        final Modern c = MODERN.get();
        switch (entry.state()) {
            case ACTIVE -> g.fill(cx - 6, bottom - 2, cx + 6, bottom - 1, c.activeMark());
            case OPEN, MINIMIZED -> g.fill(cx - 2, bottom - 2, cx + 2, bottom - 1,
                    entry.state() == TaskbarGroups.State.OPEN ? c.openMark() : c.minimizedMark());
            default -> {
            }
        }
    }

    /** The same mark on Frames 12, in Autopilot's line: in two where the program has several windows. */
    private static void drawFade(final AutopilotPen pen, final int cx, final int bottom,
                                 final TaskbarGroups.Entry entry) {
        final float wide = switch (entry.state()) {
            case ACTIVE -> 14;
            case OPEN, MINIMIZED -> 5;
            default -> 0;
        };
        final float y = bottom - 2.67F;
        if (wide > 0 && entry.windows() > 1) {
            final float each = Math.max(3, wide / 2 - 1);
            pen.line(cx - 1 - each, y, each, ShellPen.EDGE);
            pen.line(cx + 1, y, each, ShellPen.EDGE);
        } else if (wide > 0) {
            pen.line(cx - wide / 2, y, wide, ShellPen.EDGE);
        }
    }

    /** A 1px 3D bevel: light top/left, dark bottom/right (the classic raised look). */
    private static void bevel(final GuiGraphics g, final int x, final int y, final int w, final int h,
                              final int light, final int dark) {
        g.fill(x, y, x + w, y + 1, light);
        g.fill(x, y, x + 1, y + h, light);
        g.fill(x, y + h - 1, x + w, y + h, dark);
        g.fill(x + w - 1, y, x + w, y + h, dark);
    }

    /**
     * What the grey bar adds to its theme: the light along its top, the two edges of its bevels, the Start
     * button's word, the wash and ink of a program whose windows are all put away, and the face of the button of the
     * one in front.
     */
    private record Classic(int bandTop, int bevelLight, int bevelDark, int startInk, int minimizedWash,
                           int minimizedInk, int pressed) {
    }

    /**
     * The blue bar: its gradient and top light, a put-away program's wash and ink, the notification area's inset,
     * the quick launch's hover and rule, a window button pushed in and standing, and the green Start pill.
     */
    private record Luna(int bandFrom, int bandTo, int bandTop, int minimizedWash, int minimizedInk,
                        int trayFrom, int trayTo, int trayEdge, int trayShadow, int trayInk,
                        int quickHover, int ruleDark, int ruleLight,
                        int activeFrom, int activeTo, int activeShade, int idleFrom, int idleTo, int idleGloss,
                        int buttonEdge, int startGloss, int startInk,
                        int pillCrownFrom, int pillCrownTo, int pillBodyFrom, int pillBodyTo, int pillFootFrom,
                        int pillFootTo) {
    }

    /**
     * The dark centred bar: the bar and its hairline, an icon hovered and in front, a put-away icon's shade, the
     * tray's ink, a flat window button, the marks under an icon in front, open and put away, and the button behind
     * that of a program with several windows, with its edge.
     */
    private record Modern(int bar, int hairline, int hover, int active, int minimizedShade, int trayInk,
                          int classicButton, int activeMark, int openMark, int minimizedMark, int behind,
                          int behindEdge) {
    }
}
