/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.operation.payload.MachinePowerPayload;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * Frames XP's Turn off computer and Log Off Frames: the blue window with its pale light, the ways out as large buttons
 * in a row across it, and Cancel at its foot, over a desktop losing its colour. The one under the cursor lights up.
 */
@PaletteHolder
final class LunaPowerWindow {

    private static final int W = 220;
    private static final int H = 139;
    private static final int HEAD_H = 30;
    private static final int LIGHT_H = 80;
    private static final int BUTTON = 24;
    private static final int BUTTON_TOP = HEAD_H + 19;
    private static final int CANCEL_W = 42;
    private static final int CANCEL_H = 14;
    private static final int MARK = 21;
    /* How large the title is written, against the desktop's own words. */
    private static final float TITLE = 1.33F;
    private static final ResourceLocation LIGHT = LunaStartMenu.art("xp_turn_off_light");
    private static final ResourceLocation FLAG =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "textures/gui/splash/frames_xp_mark.png");
    private static final int FLAG_SHEET = 64;

    private static final List<Choice> TURN_OFF = List.of(
            new Choice(LunaStartTexts.STAND_BY, "xp_stand_by", MachinePowerPayload.ACTION_STAND_BY),
            new Choice(LunaStartTexts.TURN_OFF, "xp_turn_off", MachinePowerPayload.ACTION_SHUTDOWN),
            new Choice(LunaStartTexts.RESTART, "xp_restart", MachinePowerPayload.ACTION_RESTART));
    private static final List<Choice> LOG_OFF = List.of(
            new Choice(LunaStartTexts.SWITCH_USER, "xp_switch_user", MachinePowerPayload.ACTION_SWITCH_USER),
            new Choice(LunaStartTexts.LOG_OFF, "xp_log_off", MachinePowerPayload.ACTION_LOG_OFF));

    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "desktop/xp_turn_off",
            new Colours(0xFF003399, 0xFFD4E2FF, 0xFF3F63C8, 0xFFFFFFFF, 0xFF0A1F5C, 0xFFFFFFFF, 0xFFD2CCBE,
                    0xFF000000, 0x7F8FA6D8, 0xFF9FB4E6));

    /** What pressing somewhere on the window means: nothing, putting it away, or an action the machine is told. */
    static final int NOTHING = -1;
    static final int CANCEL = -2;

    private LunaPowerWindow() {
    }

    /**
     * Draws the window in the middle of a surface {@code sw} by {@code sh}.
     *
     * @param logOff  whether it asks how to log off rather than how to turn off
     * @param standBy whether this machine can stand by, or the button is dead as it was on one that could not
     */
    static void render(final GuiGraphics g, final Font font, final String system, final boolean logOff,
                       final boolean standBy, final int sw, final int sh, final int mx, final int my) {
        final Colours c = PALETTE.get();
        final int x = x(sw);
        final int y = y(sh);
        g.fill(x, y, x + W, y + H, c.blue());
        Draw.blended(() -> g.blit(LIGHT, x, y + HEAD_H, 0.0F, 0.0F, W, LIGHT_H, W, LIGHT_H));
        g.fill(x, y + HEAD_H - 1, x + W, y + HEAD_H, c.edge());
        g.fill(x, y + HEAD_H + LIGHT_H, x + W, y + HEAD_H + LIGHT_H + 1, c.footEdge());
        final String title = GameText.resolve(logOff ? LunaStartTexts.LOG_OFF_TITLE.with(system)
                : LunaStartTexts.TURN_OFF_TITLE.text());
        Draw.textScaled(g, font, StartCascade.cut(font, title, W - MARK - 28, TITLE), x + 9, y + 10, c.ink(), TITLE);
        Draw.blended(() -> g.blit(FLAG, x + W - 9 - MARK, y + (HEAD_H - MARK) / 2, MARK, MARK, 0.0F, 0.0F,
                FLAG_SHEET, FLAG_SHEET, FLAG_SHEET, FLAG_SHEET));
        final List<Choice> choices = logOff ? LOG_OFF : TURN_OFF;
        for (int i = 0; i < choices.size(); i++) {
            final Choice choice = choices.get(i);
            final int bx = buttonX(x, i, choices.size());
            final boolean dead = choice.action() == MachinePowerPayload.ACTION_STAND_BY && !standBy;
            final boolean lit = !dead && on(mx, my, bx, y + BUTTON_TOP);
            LunaStartMenu.picture(g, LunaStartMenu.art(lit ? choice.picture() + "_lit" : choice.picture()), bx,
                    y + BUTTON_TOP, BUTTON, BUTTON);
            if (dead) {
                g.fill(bx, y + BUTTON_TOP, bx + BUTTON, y + BUTTON_TOP + BUTTON, c.deadVeil());
            }
            Draw.textCentered(g, font, GameText.resolve(choice.name()), bx + BUTTON / 2, y + BUTTON_TOP + BUTTON + 7,
                    dead ? c.deadInk() : c.ink());
        }
        final int cx = x + W - 9 - CANCEL_W;
        final int cy = y + H - 7 - CANCEL_H;
        g.fill(cx, cy, cx + CANCEL_W, cy + CANCEL_H, c.cancelRim());
        g.fillGradient(cx + 1, cy + 1, cx + CANCEL_W - 1, cy + CANCEL_H - 1, c.cancelTop(), c.cancelFoot());
        if (mx >= cx && mx < cx + CANCEL_W && my >= cy && my < cy + CANCEL_H) {
            Draw.outline(g, cx + 1, cy + 1, CANCEL_W - 2, CANCEL_H - 2, c.edge());
        }
        Draw.textCentered(g, font, GameText.resolve(LunaStartTexts.CANCEL), cx + CANCEL_W / 2, cy + 3, c.cancelInk());
    }

    /** What a press at the point on that surface means: an action, {@link #CANCEL} or {@link #NOTHING}. */
    static int pressed(final boolean logOff, final boolean standBy, final int sw, final int sh, final double mx,
                       final double my) {
        final int x = x(sw);
        final int y = y(sh);
        final int cx = x + W - 9 - CANCEL_W;
        final int cy = y + H - 7 - CANCEL_H;
        if (mx >= cx && mx < cx + CANCEL_W && my >= cy && my < cy + CANCEL_H) {
            return CANCEL;
        }
        final List<Choice> choices = logOff ? LOG_OFF : TURN_OFF;
        for (int i = 0; i < choices.size(); i++) {
            if (on(mx, my, buttonX(x, i, choices.size()), y + BUTTON_TOP)) {
                final int action = choices.get(i).action();
                return action == MachinePowerPayload.ACTION_STAND_BY && !standBy ? NOTHING : action;
            }
        }
        return NOTHING;
    }

    /** The middle of the button for {@code action}, where a test presses it; null when the window has none. */
    static int[] pointOf(final int action, final boolean logOff, final int sw, final int sh) {
        final List<Choice> choices = logOff ? LOG_OFF : TURN_OFF;
        for (int i = 0; i < choices.size(); i++) {
            if (choices.get(i).action() == action) {
                return new int[] {buttonX(x(sw), i, choices.size()) + BUTTON / 2, y(sh) + BUTTON_TOP + BUTTON / 2};
            }
        }
        return null;
    }

    private static boolean on(final double mx, final double my, final int bx, final int by) {
        return mx >= bx && mx < bx + BUTTON && my >= by && my < by + BUTTON;
    }

    private static int buttonX(final int x, final int i, final int count) {
        final int pitch = count == 3 ? 60 : 81;
        return x + W / 2 - pitch * (count - 1) / 2 + i * pitch - BUTTON / 2;
    }

    private static int x(final int sw) {
        return (sw - W) / 2;
    }

    /* A little over the middle, where the real one stood. */
    private static int y(final int sh) {
        return Math.max(0, (sh - H) / 2 - 12);
    }

    /** One way out: what it is called, its picture and what the machine is told. */
    private record Choice(TextKey name, String picture, int action) {
    }

    /**
     * The window's colours: its blue, the bright line under its head and the one over its foot, its words, Cancel's
     * rim, its face from top to foot and its word, and the veil and the words of a button that is dead.
     */
    private record Colours(int blue, int edge, int footEdge, int ink, int cancelRim, int cancelTop, int cancelFoot,
                           int cancelInk, int deadVeil, int deadInk) {
    }
}
