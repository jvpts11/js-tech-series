/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.gui.SettingsOutline;
import dev.jstech.computers.gui.SettingsSubject;
import dev.jstech.core.client.gui.component.Draw;
import java.util.List;
import java.util.function.IntUnaryOperator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.resources.ResourceLocation;

/**
 * How a system's settings are found: a list beside the page, a folder of icons, categories with their links. The pages
 * themselves are the same everywhere ({@link SettingsContents}); a face draws the way to them and says where they go.
 */
abstract class SettingsFace {

    final SettingsApp window;

    static final int ICON = 16;
    private static final String SET = "setting";

    SettingsFace(final SettingsApp window) {
        this.window = window;
    }

    /** The face of the system the window is on. */
    static SettingsFace of(final SettingsApp window) {
        final SettingsOutline outline = window.outline();
        if (outline == SettingsOutline.FRAMES_XP) {
            return new LunaSettings(window);
        }
        if (outline == SettingsOutline.FRAMES_7) {
            return new AeroSettings(window);
        }
        if (outline == SettingsOutline.FRAMES_95 || outline == SettingsOutline.CINNAMON
                || outline == SettingsOutline.QUINCE_9 || outline == SettingsOutline.QUINCE_X) {
            return new IconSettings(window);
        }
        return new ListSettings(window);
    }

    /** How large the window comes, its bars and edges left out: across, then down. */
    abstract int[] size();

    /** Whether the window opens on a page of its own rather than on the first thing there is to set. */
    abstract boolean hasHome();

    /** Draws the way to the pages and the page that is open. */
    abstract void draw(PagePen pen, int x, int y, int w, int h);

    /** Whether each thing opens in a window of its own. */
    boolean opensSheets() {
        return false;
    }

    /** Which part of an entry a subject is shown as, for a face that shows one part at a time. */
    int partOf(final SettingsOutline.Entry entry, final SettingsSubject subject) {
        return 0;
    }

    /** Draws what it has on the window's bar; answers whether the name was written too. */
    boolean title(final PagePen pen, final int x, final int y, final int w, final int end) {
        return false;
    }

    /**
     * The picture of a subject, in the look of the desktop. GNOME, Plasma and Cinnamon have each their own from the
     * Standard on: GNOME's signs are inked with its words' colour, so they read in the light and in the dark.
     */
    static void icon(final PagePen pen, final String name, final float x, final float y, final float side) {
        final UnixInk ink = pen.skin().unixInk();
        final ResourceLocation picture = SkinSprites.find(SET, name, "system",
                ink == null ? pen.skin().iconSet() : signs(ink));
        final int tint = ink != null && ink.desk() == UnixInk.Desk.GNOME ? pen.ink() : ~0;
        final GuiGraphics g = pen.graphics();
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(side / ICON, side / ICON, 1.0F);
        g.setColor((tint >> 16 & 0xFF) / 255F, (tint >> 8 & 0xFF) / 255F, (tint & 0xFF) / 255F, 1.0F);
        Draw.blended(() -> g.blit(picture, 0, 0, 0.0F, 0.0F, ICON, ICON, ICON, ICON));
        g.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        g.pose().popPose();
    }

    private static String signs(final UnixInk ink) {
        return switch (ink.desk()) {
            case GNOME -> "gnome_symbolic";
            case PLASMA -> "breeze";
            case CINNAMON -> "mint_y";
        };
    }

    /** The head of the player at the screen. */
    static void player(final PagePen pen, final int x, final int y, final int side) {
        final Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            PlayerFaceRenderer.draw(pen.graphics(), mc.player.getSkin(), x, y, side);
        }
    }

    /** Draws the subjects of a page in a box that scrolls ({@link SettingsWindow#page}). */
    final void page(final PagePen pen, final int x, final int y, final int w, final int h, final String id,
                    final String title, final List<SettingsOutline.Part> parts, final boolean named) {
        this.window.page(pen, x, y, w, h, id, title, parts, named);
    }

    /** Draws in a box that scrolls: {@code drawn} is given the top to draw from, and gives where it ended. */
    final void scrolling(final PagePen pen, final String id, final int x, final int y, final int w, final int h,
                         final IntUnaryOperator drawn) {
        final int top = y - this.window.hands().scrolled(id);
        this.window.cut(pen, x, y, w, h);
        final int end = drawn.applyAsInt(top);
        this.window.uncut(pen);
        this.window.scrolls(pen, id, x, y, w, h, end - top);
    }

    /** The entries this desktop has something of. */
    final List<SettingsOutline.Entry> entries() {
        return this.window.outline().entries().stream().filter(one -> !parts(one).isEmpty()).toList();
    }

    /** The parts of an entry this desktop has. */
    static List<SettingsOutline.Part> parts(final SettingsOutline.Entry entry) {
        return SettingsWindow.parts(entry);
    }

    /** The place of a subject among the parts of an entry this desktop has. */
    static int place(final SettingsOutline.Entry entry, final SettingsSubject subject) {
        final List<SettingsOutline.Part> parts = parts(entry);
        for (int i = 0; i < parts.size(); i++) {
            if (parts.get(i).subject() == subject) {
                return i;
            }
        }
        return 0;
    }

    /** What an entry is about in a few words, for a system that tells it under the name. */
    final String told(final SettingsOutline.Entry entry) {
        for (final SettingsOutline.Part part : entry.parts()) {
            final String said = this.window.contents().told(part.subject());
            if (!said.isEmpty()) {
                return said;
            }
        }
        return "";
    }

    /** Whether what was typed in the search finds an entry: by its name, or by one of its parts'. */
    final boolean finds(final SettingsOutline.Entry entry) {
        final SearchBox search = this.window.search();
        if (search.empty() || search.finds(PagePen.say(entry.name()))) {
            return true;
        }
        for (final SettingsOutline.Part part : entry.parts()) {
            if (search.finds(PagePen.say(part.name()), PagePen.say(part.subject().title()))) {
                return true;
            }
        }
        return false;
    }
}
