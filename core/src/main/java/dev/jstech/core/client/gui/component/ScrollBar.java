/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.gui.component;

import dev.jstech.core.api.client.ISkin;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.ApiStatus;

/**
 * A thin vertical scrollbar beside something that scrolls in steps: a track with the skin's thumb, sized by
 * how much of the whole is in view. It reads the position and the range from the thing it scrolls every
 * frame and hands a click or a drag on it back as a new position.
 */
public final class ScrollBar extends UiComponent {

    private final IntSupplier max;
    private final IntSupplier value;
    private final IntConsumer onChange;

    /** How wide the bar of a list drawn by its own screen is. */
    @ApiStatus.Experimental
    public static final int BESIDE = 4;
    private static final int MIN_THUMB = 8;

    /**
     * @param max      the largest position, read each frame; the bar draws nothing at or below zero
     * @param value    the current position, read each frame
     * @param onChange fires with the position a click or a drag asks for
     */
    public ScrollBar(final IntSupplier max, final IntSupplier value, final IntConsumer onChange) {
        this.max = max;
        this.value = value;
        this.onChange = onChange;
    }

    /**
     * The bar of a list a screen lays out and draws itself, its right side at {@code right}, drawn over the list's
     * end after its rows: {@code shown} rows of {@code all} from the one numbered {@code first}; {@code to} is told
     * the row it is dragged to. Nothing for a list shown whole.
     */
    @ApiStatus.Experimental
    public static void beside(final GuiGraphics g, final ISkin skin, final int right, final int y, final int height,
                              final int first, final int shown, final int all, final IntConsumer to) {
        beside(g, skin.edge(), (x, top, tall) -> skin.scrollThumb(g, x, top, BESIDE, tall), right, y, height, first,
                shown, all, to);
    }

    /** The same in two colours, for a program with colours of its own: its track's and its thumb's. */
    @ApiStatus.Experimental
    public static void beside(final GuiGraphics g, final int track, final int thumb, final int right, final int y,
                              final int height, final int first, final int shown, final int all,
                              final IntConsumer to) {
        beside(g, track, (x, top, tall) -> g.fill(x, top, x + BESIDE, top + tall, thumb), right, y, height, first,
                shown, all, to);
    }

    private static void beside(final GuiGraphics g, final int track, final IThumb thumb, final int right, final int y,
                               final int height, final int first, final int shown, final int all,
                               final IntConsumer to) {
        if (shown <= 0 || all <= shown || height <= MIN_THUMB) {
            return;
        }
        final int x = right - BESIDE;
        final int tall = Math.max(MIN_THUMB, height * shown / all);
        final int top = y + (height - tall) * Math.min(first, all - shown) / (all - shown);
        g.fill(x, y, right, y + height, track);
        thumb.draw(x, top, tall);
        ScrollGrips.upright(g, x, y, BESIDE, height, top, tall, all - shown, to);
    }

    private int thumbHeight(final int range) {
        return Math.max(MIN_THUMB, height() / (range + 1));
    }

    @Override
    public void render(final GuiGraphics g, final UiContext ctx) {
        final int range = max.getAsInt();
        if (range <= 0) {
            return;
        }
        g.fill(x(), y(), right(), bottom(), ctx.skin().edge());
        final int th = thumbHeight(range);
        final int ty = y() + (height() - th) * Math.max(0, Math.min(range, value.getAsInt())) / range;
        ctx.skin().scrollThumb(g, x(), ty, width(), th);
        ScrollGrips.upright(g, x(), y(), width(), height(), ty, th, range, onChange);
    }

    private void jumpTo(final double my) {
        final int range = max.getAsInt();
        if (range <= 0) {
            return;
        }
        final int travel = Math.max(1, height() - thumbHeight(range));
        final int position = (int) Math.round((my - y() - thumbHeight(range) / 2.0) * range / travel);
        onChange.accept(Math.max(0, Math.min(range, position)));
    }

    @Override
    public boolean mouseClicked(final double mx, final double my, final int button) {
        if (max.getAsInt() <= 0) {
            return false;
        }
        jumpTo(my);
        return true;
    }

    @Override
    public boolean mouseDragged(final double mx, final double my, final int button) {
        jumpTo(my);
        return true;
    }

    @Override
    public boolean mouseScrolled(final double mx, final double my, final double delta) {
        final int range = max.getAsInt();
        if (range <= 0) {
            return false;
        }
        onChange.accept(Math.max(0, Math.min(range, value.getAsInt() + (delta > 0 ? -1 : 1))));
        return true;
    }

    /* Draws a thumb with its left at {@code x} and its top at {@code top}, {@code tall} pixels tall. */
    @FunctionalInterface
    private interface IThumb {

        void draw(int x, int top, int tall);
    }
}
