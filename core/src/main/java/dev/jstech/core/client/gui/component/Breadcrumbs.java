/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.gui.component;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * An address as a trail of crumbs in a field: each crumb but the last is a click target that navigates to
 * what it names, and a trail wider than the field ends in "..".
 */
public final class Breadcrumbs extends UiComponent {

    /** One crumb: what it shows and where a click on it goes. */
    public record Crumb(String label, String target) {
    }

    private static final String SEPARATOR = " > ";
    private static final int INSET = 3;
    /* A crumb drawn as a button: the room around its words, the gap between two, and the side of its picture. */
    private static final int PAD = 4;
    private static final int GAP = 1;
    private static final int ICON = 9;

    private final Supplier<List<Crumb>> crumbs;
    private final Consumer<String> onNavigate;
    @Nullable
    private Font lastFont;
    /* Whether each crumb is a button of its own, the place shown pressed, as the path bars of Linux desktops are. */
    private boolean buttons;
    /* What the first crumb wears before its name when the crumbs are buttons, or null. */
    @Nullable
    private IIcon firstIcon;

    /** Draws a picture {@code ICON} pixels square with its corner at {@code (x, y)}. */
    @FunctionalInterface
    public interface IIcon {

        void draw(GuiGraphics g, int x, int y);
    }

    public Breadcrumbs(final Supplier<List<Crumb>> crumbs, final Consumer<String> onNavigate) {
        this.crumbs = crumbs;
        this.onNavigate = onNavigate;
    }

    /**
     * Has each crumb drawn as a button of its own, with no field around them, the place shown pressed and
     * {@code icon}, when there is one, before the first crumb's name: the path bar of GNOME's Files, Nemo and Dolphin.
     * A trail wider than the bar leaves out its first crumbs, as theirs do. With {@code value} false the trail stays
     * in its field, {@code icon} before its first crumb, as File Explorer's address shows the place's picture.
     */
    public Breadcrumbs setButtons(final boolean value, @Nullable final IIcon icon) {
        buttons = value;
        firstIcon = icon;
        return this;
    }

    @Override
    public void render(final GuiGraphics g, final UiContext ctx) {
        lastFont = ctx.font();
        if (buttons) {
            renderButtons(g, ctx);
            return;
        }
        ctx.skin().field(g, x(), y(), width(), height(), false);
        final int ground = ctx.skin().fieldBg();
        final List<Crumb> trail = crumbs.get();
        final int cy = y() + (height() - 7) / 2;
        final int maxX = x() + width() - INSET;
        int px = x() + INSET;
        // In a field too, the place's picture comes first, as File Explorer's address shows it.
        if (firstIcon != null) {
            firstIcon.draw(g, px, y() + (height() - ICON) / 2);
            px += ICON + 3;
        }
        for (int i = 0; i < trail.size(); i++) {
            final String label = trail.get(i).label();
            final int w = ctx.font().width(label);
            if (px + w > maxX) {
                // As much of the crumb as fits, so a long volume name still reads, then the dots.
                final int room = maxX - px - ctx.font().width("..");
                final String head = room > 0 ? ctx.font().plainSubstrByWidth(label, room) : "";
                Draw.text(g, ctx.font(), head + "..", px, cy, ctx.skin().dim(), ground);
                break;
            }
            final boolean last = i == trail.size() - 1;
            final boolean hover = !last && ctx.over(px - 1, y() + 1, w + 2, height() - 2);
            Draw.text(g, ctx.font(), label, px, cy,
                    hover ? ctx.skin().accent() : (last ? ctx.skin().text() : ctx.skin().dim()), ground);
            px += w;
            if (!last) {
                Draw.text(g, ctx.font(), SEPARATOR, px, cy, ctx.skin().dim(), ground);
                px += ctx.font().width(SEPARATOR);
            }
        }
    }

    /** The target of the crumb under {@code mx}, or null when the point is not on a crumb that navigates. */
    @Nullable
    public String crumbAt(final double mx) {
        if (lastFont == null) {
            return null;
        }
        final List<Crumb> trail = crumbs.get();
        if (buttons) {
            final int[] at = buttonSpans(lastFont, trail);
            for (int i = 0; i < trail.size() - 1; i++) {
                if (at[i * 2 + 1] > 0 && mx >= at[i * 2] && mx < at[i * 2] + at[i * 2 + 1]) {
                    return trail.get(i).target();
                }
            }
            return null;
        }
        int px = x() + INSET + (firstIcon != null ? ICON + 3 : 0);
        for (int i = 0; i < trail.size() - 1; i++) {
            final int w = lastFont.width(trail.get(i).label());
            if (mx >= px && mx < px + w) {
                return trail.get(i).target();
            }
            px += w + lastFont.width(SEPARATOR);
        }
        return null;
    }

    /* The crumbs as buttons, the place pressed, the first one's picture before its name. */
    private void renderButtons(final GuiGraphics g, final UiContext ctx) {
        final List<Crumb> trail = crumbs.get();
        final int[] at = buttonSpans(ctx.font(), trail);
        final int ty = y() + (height() - 7) / 2;
        for (int i = 0; i < trail.size(); i++) {
            final int bx = at[i * 2];
            final int bw = at[i * 2 + 1];
            if (bw <= 0) {
                continue;
            }
            final boolean last = i == trail.size() - 1;
            final boolean hover = !last && ctx.over(bx, y(), bw, height());
            ctx.skin().button(g, ctx.font(), bx, y(), bw, height(), "", hover, last, false, true);
            int tx = bx + PAD;
            if (i == 0 && firstIcon != null) {
                firstIcon.draw(g, tx, y() + (height() - ICON) / 2);
                tx += ICON + 3;
            }
            Draw.text(g, ctx.font(), trail.get(i).label(), tx, ty, ctx.skin().text());
        }
    }

    /*
     * Where each crumb's button is, as {x, width} pairs, a width of 0 for a crumb left out: from the bar's left, and
     * when the trail is wider than the bar, the first crumbs left out until the rest fit.
     */
    private int[] buttonSpans(final Font font, final List<Crumb> trail) {
        final int[] widths = new int[trail.size()];
        int total = 0;
        for (int i = 0; i < trail.size(); i++) {
            widths[i] = font.width(trail.get(i).label()) + PAD * 2 + (i == 0 && firstIcon != null ? ICON + 3 : 0);
            total += widths[i] + GAP;
        }
        int first = 0;
        while (first < trail.size() - 1 && total > width()) {
            total -= widths[first] + GAP;
            first++;
        }
        final int[] out = new int[trail.size() * 2];
        int px = x();
        for (int i = first; i < trail.size(); i++) {
            out[i * 2] = px;
            out[i * 2 + 1] = Math.min(widths[i], x() + width() - px);
            px += widths[i] + GAP;
        }
        return out;
    }

    /** What a click on the empty part of the field does: an explorer turns the trail into text to edit. */
    private Runnable onEmptyClick = () -> { };

    public Breadcrumbs setOnEmptyClick(final Runnable action) {
        onEmptyClick = action == null ? () -> { } : action;
        return this;
    }

    @Override
    public boolean mouseClicked(final double mx, final double my, final int button) {
        final String target = crumbAt(mx);
        if (target != null) {
            onNavigate.accept(target);
        } else {
            onEmptyClick.run();
        }
        return true;
    }
}
