/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * Droidix's hand on the PC: solid panes in the wallpaper's tones with a thin edge and a short shadow, plain icons and
 * two sizes of words. Nothing of it glows and nothing shows through.
 */
final class DroidixPen extends ShellPen {

    /** An app's icon in a list, on the bar of tasks, and in the drawer and on the desk. */
    static final float ICON = 12.0F;
    static final float SHELF_ICON = 18.0F;
    static final float LARGE_ICON = 20.0F;
    /** How thick a pane's edge is. */
    static final float LINE = 1.0F;

    private final DroidixInk ink;

    DroidixPen(final GuiGraphics g, final Font font, @Nullable final List<Hit> hits, final int mouseX,
               final int mouseY) {
        super(g, font, hits, mouseX, mouseY);
        this.ink = DroidixInk.now();
    }

    DroidixInk ink() {
        return this.ink;
    }

    DroidixInk.Colours colours() {
        return this.ink.colours();
    }

    /** A pane over the desk, its shadow under it. */
    void panel(final float x, final float y, final float w, final float h) {
        this.shadow(x, y, w, h);
        this.rect(x, y, w, h, this.colours().solid());
        this.frame(x, y, w, h, this.colours().line(), LINE);
    }

    void shadow(final float x, final float y, final float w, final float h) {
        this.rect(x + 2, y + 3, w, h, this.colours().shadow());
    }

    /** What is under the pointer, whatever its own colour, a shade apart. */
    void hover(final float x, final float y, final float w, final float h) {
        if (this.over(x, y, w, h)) {
            this.rect(x, y, w, h, this.colours().veil());
        }
    }

    /** A program's icon, {@code side} across. */
    void icon(@Nullable final ResourceLocation program, final float x, final float y, final float side) {
        this.icon(program, OsSkin.DROIDIX_ICONS, x, y, side);
    }

    /** One of Droidix's own pictures, for what is no program of the PC's: an alert, a telephone's app. */
    void picture(final String name, final float x, final float y, final float side) {
        final GuiGraphics g = this.graphics();
        g.pose().pushPose();
        g.pose().translate(x, y, 0.0F);
        g.pose().scale(side / ProgramIcons.SIZE, side / ProgramIcons.SIZE, 1.0F);
        SkinSprites.draw(g, ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "textures/gui/droidix/" + name
                + "/" + OsSkin.DROIDIX_ICONS + ".png"), 0, 0, ProgramIcons.SIZE, ProgramIcons.SIZE,
                ProgramIcons.SIZE);
        g.pose().popPose();
    }

    /** How full something is, in the accent, or in {@code colour} where one is given. */
    void meter(final float x, final float y, final float w, final double share, final float h,
               @Nullable final Integer colour) {
        this.rect(x, y, w, h, this.colours().high());
        this.rect(x, y, (float) (w * Math.clamp(share, 0.0, 1.0)), h, colour == null ? this.colours().accent()
                : colour);
    }

    /** A button filled with the accent, or with the quieter ground of what is chosen; answers how wide it is. */
    float button(final String id, final String label, final float x, final float y, final float w, final float h,
                 final boolean main, final Runnable pressed) {
        final DroidixInk.Colours c = this.colours();
        return this.button(id, label, x, y, w, h, main ? c.accent() : c.chosen(), main ? c.onAccent() : c.onChosen(),
                pressed);
    }

    /** The same on a ground and in an ink of its own. */
    float button(final String id, final String label, final float x, final float y, final float w, final float h,
                 final int ground, final int written, final Runnable pressed) {
        final float wide = w > 0 ? w : this.wide(label, SMALL) + 18;
        this.rect(x, y, wide, h, ground);
        this.hover(x, y, wide, h);
        this.textMid(this.cut(label, wide - 4, SMALL), x + wide / 2, y + (h - 6) / 2, written, SMALL);
        this.hit(id, x, y, wide, h, pressed);
        return wide;
    }

    /** A word that does something, in the accent; answers how wide it is. */
    float link(final String id, final String label, final float x, final float y, final Runnable pressed) {
        final float wide = this.text(label, x, y, this.colours().accent(), SMALL);
        if (this.over(x - 2, y - 3, wide + 4, 13)) {
            this.rect(x, y + 8, wide, THIN, this.colours().accent());
        }
        this.hit(id, x - 2, y - 3, wide + 4, 13, pressed);
        return wide;
    }
}
