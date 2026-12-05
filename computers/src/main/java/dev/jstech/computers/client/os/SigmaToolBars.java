/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.gui.layout.UiLayout;
import dev.jstech.computers.operation.payload.UiWindowPayload;
import dev.jstech.core.client.gui.component.Draw;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.Nullable;

/**
 * A program's tool bar, as its window draws it and answers it: each button its picture, by the name the program gave
 * it, then its words, the buttons in a row from the left. Where each button stands is worked out the same way for the
 * drawing, the clicks and the room the bar asks for.
 */
final class SigmaToolBars {

    /** The pictures a program can give a button, by the names it gives them. */
    private static final Map<String, CommandGlyphs> PICTURES = Map.ofEntries(
            Map.entry("refresh", CommandGlyphs.REFRESH), Map.entry("export", CommandGlyphs.EXPORT),
            Map.entry("new", CommandGlyphs.PLUS), Map.entry("open", CommandGlyphs.FOLDERS),
            Map.entry("save", CommandGlyphs.SAVE), Map.entry("delete", CommandGlyphs.DELETE),
            Map.entry("cut", CommandGlyphs.CUT), Map.entry("copy", CommandGlyphs.COPY),
            Map.entry("paste", CommandGlyphs.PASTE), Map.entry("search", CommandGlyphs.SEARCH),
            Map.entry("settings", CommandGlyphs.PROPERTIES), Map.entry("back", CommandGlyphs.BACK),
            Map.entry("forward", CommandGlyphs.FORWARD), Map.entry("up", CommandGlyphs.UP),
            Map.entry("sort", CommandGlyphs.SORT), Map.entry("filter", CommandGlyphs.FILTER));
    private static final int PAD = 4;
    private static final int GAP = 2;

    private SigmaToolBars() {
    }

    /** Where one button stands, from {@code x} and {@code w} wide. */
    record Place(int x, int w) {
    }

    /** Where each of the bar's buttons stands in its rectangle, left to right. */
    static List<Place> places(final Font font, final UiWindowPayload.Widget bar, final UiLayout.Rect rect) {
        final List<Place> out = new ArrayList<>();
        int x = rect.x() + 2;
        for (int i = 0; i < bar.rows().size(); i++) {
            final int w = wide(font, bar, i);
            out.add(new Place(x, w));
            x += w + GAP;
        }
        return out;
    }

    /** How wide the whole bar wants to be. */
    static int wide(final Font font, final UiWindowPayload.Widget bar) {
        int total = 4;
        for (int i = 0; i < bar.rows().size(); i++) {
            total += wide(font, bar, i) + GAP;
        }
        return total;
    }

    /** Draws the bar: each button its picture and its words, lit under the pointer. */
    static void draw(final GuiGraphics g, final Font font, final OsSkin skin, final UiWindowPayload.Widget bar,
                     final UiLayout.Rect rect, final int mouseX, final int mouseY) {
        final List<Place> places = places(font, bar, rect);
        for (int i = 0; i < places.size(); i++) {
            final Place place = places.get(i);
            if (mouseX >= place.x() && mouseX < place.x() + place.w() && mouseY >= rect.y()
                    && mouseY < rect.y() + rect.h()) {
                g.fill(place.x(), rect.y() + 1, place.x() + place.w(), rect.y() + rect.h() - 1, skin.listHover());
            }
            int tx = place.x() + PAD;
            final CommandGlyphs picture = pictureOf(bar, i);
            if (picture != null) {
                picture.draw(g, tx, rect.y() + (rect.h() - picture.height()) / 2, skin.accent());
                tx += picture.width() + 3;
            }
            Draw.text(g, font, bar.rows().get(i), tx, rect.y() + (rect.h() - 8) / 2, skin.text());
        }
        g.fill(rect.x(), rect.y() + rect.h() - 1, rect.x() + rect.w(), rect.y() + rect.h(), skin.edge());
    }

    /** The button under {@code x}, counted from nought, or -1. */
    static int at(final Font font, final UiWindowPayload.Widget bar, final UiLayout.Rect rect, final double x) {
        final List<Place> places = places(font, bar, rect);
        for (int i = 0; i < places.size(); i++) {
            if (x >= places.get(i).x() && x < places.get(i).x() + places.get(i).w()) {
                return i;
            }
        }
        return -1;
    }

    private static int wide(final Font font, final UiWindowPayload.Widget bar, final int i) {
        final CommandGlyphs picture = pictureOf(bar, i);
        return PAD * 2 + (picture == null ? 0 : picture.width() + 3) + font.width(bar.rows().get(i));
    }

    @Nullable
    private static CommandGlyphs pictureOf(final UiWindowPayload.Widget bar, final int i) {
        return i < bar.details().size() ? PICTURES.get(bar.details().get(i).toLowerCase(Locale.ROOT)) : null;
    }
}
