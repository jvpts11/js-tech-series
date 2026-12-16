/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.NotebookBlockEntity;
import dev.jstech.computers.client.theme.MonitorFrameStyle;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.notebook.NotebookLook;
import dev.jstech.computers.notebook.NotebookModel;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.FastColor;
import org.jetbrains.annotations.Nullable;

/**
 * What a notebook's screen is framed in, held up or sat at (computers/docs/design/computers.md): its lid round the
 * glass in its own colours, the black of the panel round the glass, the camera over it and the maker's word under
 * it, the hinge, and the deck in perspective at the foot of the window, narrow at the hinge and wider toward the
 * player, with the top rows of its keys, each row a step nearer and taller.
 */
@PaletteHolder
public final class NotebookFrame {

    /* The camera's housing and its lens, over the glass. */
    private static final Palette<Colours> COLOURS = Palettes.declare(JsComputers.MODID, "notebook/frame",
            new Colours(0xFF08080A, 0xFF283C5A));

    /*
     * The panel's black round the glass, the hinge's inset and height, and the deck's and the keys' insets at the
     * hinge and their spread at the window's foot, in GUI pixels.
     */
    private static final int PANEL = 3;
    private static final int HINGE_INSET = 24;
    private static final int HINGE = 2;
    private static final int DECK_INSET = 6;
    private static final int DECK_SPREAD = 18;
    private static final int KEYS_INSET = 18;
    private static final int KEYS_SPREAD = 4;
    /* The rows of keys under the hinge: how far below the deck's top each starts, how tall its keys are, how many. */
    private static final int[][] KEY_ROWS = {{3, 3, 15}, {8, 5, 14}, {15, 6, 14}, {23, 7, 14}};
    /* How much darker the lid's edge and the hinge are, and how much lighter a key's top. */
    private static final float EDGE = 0.72F;
    private static final float HINGE_SHADE = 0.86F;
    private static final float KEY_TOP = 1.6F;
    private static final float WORD_SCALE = 0.75F;
    private static final int WORD_HEIGHT = 6;

    private NotebookFrame() {
    }

    /** The notebook the screen at {@code screen} is, held up or on a desk, or null when it is no notebook. */
    @Nullable
    public static NotebookModel at(@Nullable final IHostAddress screen) {
        return screen != null && ClientHosts.at(screen) instanceof NotebookBlockEntity notebook ? notebook.model()
                : null;
    }

    /** The bounds of the lid round the glass {@code (sx, sy, sw, sh)} of {@code model}, without the deck under it. */
    public static MonitorFrameStyle.Geometry bounds(final int sx, final int sy, final int sw, final int sh,
                                                    final NotebookModel model) {
        final NotebookLook look = model.look();
        return new MonitorFrameStyle.Geometry(sx - look.side(), sy - look.top(), sw + 2 * look.side(),
                sh + look.top() + look.bottom(), sy + sh);
    }

    /** Draws {@code model}'s lid round the glass {@code (sx, sy, sw, sh)} and its deck down to the window's foot. */
    public static void renderBody(final GuiGraphics g, final int sx, final int sy, final int sw, final int sh,
                                  final NotebookModel model, final Font font) {
        final NotebookLook look = model.look();
        final NotebookColours.Colours paint = NotebookColours.of(model);
        final MonitorFrameStyle.Geometry lid = bounds(sx, sy, sw, sh, model);
        g.fill(lid.x(), lid.y(), lid.right(), lid.bottom(), paint.lid());
        g.renderOutline(lid.x(), lid.y(), lid.w(), lid.h(), shade(paint.lid(), EDGE));
        g.fill(sx - PANEL, sy - PANEL, sx + sw + PANEL, sy + sh + PANEL, paint.bezel());
        final int cameraX = sx + sw / 2;
        final int cameraY = lid.y() + look.top() / 2;
        final Colours k = COLOURS.get();
        g.fill(cameraX - 1, cameraY - 1, cameraX + 2, cameraY + 2, k.camera());
        g.fill(cameraX, cameraY, cameraX + 1, cameraY + 1, k.lens());
        if (!look.mark().isEmpty()) {
            final int wordY = sy + sh + (look.bottom() - WORD_HEIGHT) / 2 + 1;
            g.pose().pushPose();
            g.pose().translate(sx + sw / 2.0F - font.width(look.mark()) * WORD_SCALE / 2.0F, wordY, 0.0F);
            g.pose().scale(WORD_SCALE, WORD_SCALE, 1.0F);
            Draw.text(g, font, look.mark(), 0, 0, paint.legend());
            g.pose().popPose();
        }
        g.fill(lid.x() + HINGE_INSET, lid.bottom(), lid.right() - HINGE_INSET, lid.bottom() + HINGE,
                shade(paint.lid(), HINGE_SHADE));
        deck(g, lid, paint);
    }

    /* The deck under the hinge, widening toward the window's foot, and its top rows of keys. */
    private static void deck(final GuiGraphics g, final MonitorFrameStyle.Geometry lid,
                             final NotebookColours.Colours look) {
        final int top = lid.bottom() + HINGE;
        final int foot = g.guiHeight();
        final int depth = Math.max(1, foot - top);
        for (int y = top; y < foot; y++) {
            final float t = (y - top) / (float) depth;
            g.fill(Math.round(lerp(lid.x() + DECK_INSET, lid.x() - DECK_SPREAD, t)), y,
                    Math.round(lerp(lid.right() - DECK_INSET, lid.right() + DECK_SPREAD, t)), y + 1, look.deck());
        }
        final int keyTop = shade(look.key(), KEY_TOP);
        for (final int[] row : KEY_ROWS) {
            final int y = top + row[0];
            if (y >= foot) {
                return;
            }
            final float t = (y - top) / (float) depth;
            final float left = lerp(lid.x() + KEYS_INSET, lid.x() - KEYS_SPREAD, t);
            final float step = (lerp(lid.right() - KEYS_INSET, lid.right() + KEYS_SPREAD, t) - left) / row[2];
            for (int k = 0; k < row[2]; k++) {
                final int x0 = Math.round(left + k * step) + 1;
                final int x1 = Math.round(left + (k + 1) * step) - 1;
                g.fill(x0, y, x1, Math.min(foot, y + row[1]), look.key());
                g.fill(x0, y, x1, y + 1, keyTop);
            }
        }
    }

    private static float lerp(final float a, final float b, final float t) {
        return a + (b - a) * t;
    }

    /* {@code argb} with its colour scaled by {@code factor}, kept opaque. */
    private static int shade(final int argb, final float factor) {
        return FastColor.ARGB32.color(0xFF, channel(FastColor.ARGB32.red(argb), factor),
                channel(FastColor.ARGB32.green(argb), factor), channel(FastColor.ARGB32.blue(argb), factor));
    }

    private static int channel(final int value, final float factor) {
        return Math.min(0xFF, Math.round(value * factor));
    }

    /**
     * The frame's colours of its own, the lid's and the deck's being each notebook's.
     *
     * @param camera the camera's housing over the glass
     * @param lens   its lens
     */
    private record Colours(int camera, int lens) {
    }
}
