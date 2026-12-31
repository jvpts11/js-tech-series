/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.client.os.SigmaCanvas;
import dev.jstech.computers.client.portable.IAppKit.Tone;
import dev.jstech.computers.client.portable.MobileCanvas.Align;
import dev.jstech.computers.operation.payload.UiWindowPayload;
import dev.jstech.computers.operation.payload.UiWindowPayload.Stroke;
import dev.jstech.computers.operation.payload.UiWindowPayload.Widget;
import dev.jstech.computers.portable.MobileSystem;
import dev.jstech.computers.vm.program.UiWidgets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * The parts of an app made by a player, drawn one under the other as a family's system draws them
 * (computers/docs/design/wireless.md): its words, its lists, its buttons, its fields, its switches and sliders, its
 * pictures and its canvases, each touched as the system's own are. On a portable and in Virtual Studio's emulator
 * alike, so an app looks in the one as it does on the other.
 */
public final class OwnAppParts {

    private final MobileCanvas c;
    private final IAppKit kit;
    private final MobileSystem system;
    private final OwnAppState state;
    private final IPictures pictures;
    private final List<Widget> roots = new ArrayList<>();
    private final Map<Long, List<Widget>> under = new HashMap<>();

    private static final float SIDE = 7;
    private static final float GAP = 4;
    private static final float LINE = 9;
    /* A card of a list on Droidix from 2019, and the space from one to the next. */
    private static final float CARD_H = 15;
    private static final float CARD_PITCH = 17;
    private static final float CARD_X = 4;
    private static final float ITEM = 16;
    private static final float CHART_H = 44;
    private static final float PICTURE_H = 60;
    private static final String[] LESS = {"....", "XXXX", "...."};
    private static final String[] MORE = {".X.", "XXX", ".X."};

    public OwnAppParts(final MobileCanvas c, final IAppKit kit, final MobileSystem system, final OwnAppState state,
                       final IPictures pictures, final UiWindowPayload window) {
        this.c = c;
        this.kit = kit;
        this.system = system;
        this.state = state;
        this.pictures = pictures;
        for (final Widget widget : window.widgets()) {
            if (!widget.shows()) {
                continue;
            }
            if (widget.parent() == 0L) {
                roots.add(widget);
            } else {
                under.computeIfAbsent(widget.parent(), any -> new ArrayList<>()).add(widget);
            }
        }
    }

    /** Draws them from {@code top} down; returns where they end. */
    public float paint(final float top) {
        float y = top;
        for (final Widget widget : roots) {
            y = part(widget, y);
        }
        return y;
    }

    private float part(final Widget widget, final float y) {
        return switch (widget.kind()) {
            case "Column", "ScrollView" -> all(widget, y);
            case "Row" -> row(widget, y);
            case "GroupBox" -> all(widget, kit.section(c, y + GAP, widget.text()));
            case "Label", "LogView" -> label(widget, y);
            case "Button" -> kit.button(c, SIDE + 4, y + GAP, c.width() - 2 * SIDE - 8, widget.text(), true,
                    touched(widget)) + GAP;
            case "TextBox", "TextArea", "NumberBox" -> kit.field(c, SIDE, y + 1, c.width() - 2 * SIDE,
                    state.textOf(widget), "", state.focused(widget), MobileTap.run(() -> state.focus(widget))) + GAP;
            case "CheckBox" -> kit.panel(c, y + 1, List.of(new IAppKit.Switch(widget.text(), "", widget.ticked(),
                    MobileTap.run(() -> state.touch(widget.id(), "toggle", "", widget.ticked() ? 0 : 1, 0)))));
            case "Slider" -> slider(widget, y);
            case "ProgressBar" -> meter(widget, y);
            case "RadioGroup", "ComboBox" -> choices(widget, y);
            case "ListBox", "Table", "TreeView" -> list(widget, y);
            case "TabView" -> tabs(widget, y);
            case "Image" -> picture(widget, y);
            case "ItemSlot" -> item(widget, y);
            case "Chart" -> chart(widget, y);
            case "Canvas" -> canvas(widget, y);
            case "TextGrid" -> sheet(widget, y);
            // A menu and a dialog of a desktop have no place on a telephone's page.
            default -> y;
        };
    }

    private float all(final Widget widget, final float top) {
        float y = top;
        for (final Widget child : under.getOrDefault(widget.id(), List.of())) {
            y = part(child, y);
        }
        return y;
    }

    /* A row shares the width among its parts, each drawn on a canvas of its own width. */
    private float row(final Widget widget, final float y) {
        final List<Widget> parts = under.getOrDefault(widget.id(), List.of());
        float x = SIDE;
        final float each = parts.isEmpty() ? 0 : (c.width() - 2 * SIDE) / parts.size();
        float foot = y;
        for (final Widget part : parts) {
            if ("Button".equals(part.kind())) {
                foot = Math.max(foot, kit.button(c, x + 1, y + 1, each - 2, part.text(), true, touched(part)));
            } else {
                c.text(c.fit(part.text(), each - 2, kit.style().small()), x, y + GAP, kit.ink(Tone.TEXT),
                        kit.style().small());
                foot = Math.max(foot, y + LINE + GAP);
            }
            x += each;
        }
        return foot + GAP;
    }

    private float label(final Widget widget, final float top) {
        float y = top + 1;
        final List<String> said = widget.rows().isEmpty() ? List.of(widget.text()) : widget.rows();
        for (final String text : said) {
            for (final String line : c.wrap(text, c.width() - 2 * SIDE, kit.style().small())) {
                c.text(line, SIDE, y, kit.ink(Tone.TEXT), kit.style().small(), Align.LEFT, kit.style().bold());
                y += LINE * kit.style().words();
            }
        }
        return y + 2;
    }

    private float slider(final Widget widget, final float y) {
        final int least = widget.number(2);
        final int most = Math.max(least + 1, widget.number(3));
        return kit.panel(c, y + 1, List.of(new IAppKit.Slider((float) (state.standing(widget) - least)
                / (most - least), LESS, MORE, (share, done) -> state.slide(widget,
                least + Math.round(share * (most - least)), done))));
    }

    private float meter(final Widget widget, final float y) {
        final int least = widget.number(2);
        final int most = Math.max(least + 1, widget.number(3));
        kit.meter(c, SIDE, y + GAP, c.width() - 2 * SIDE, (float) (widget.number(1) - least) / (most - least),
                Tone.ACCENT);
        return y + 3 * GAP;
    }

    private float choices(final Widget widget, final float y) {
        final List<IAppKit.IRow> rows = new ArrayList<>();
        for (int n = 0; n < widget.rows().size(); n++) {
            final int one = n + 1;
            rows.add(new IAppKit.Choice(widget.row(n), widget.number(4) == one, MobileTap.run(() ->
                    state.touch(widget.id(), "select", "", one, 0))));
        }
        return rows.isEmpty() ? y : kit.panel(c, y + 1, rows);
    }

    /* Rows of a name and a value: each on a card of its own on Droidix from 2019, one under the other elsewhere. */
    private float list(final Widget widget, final float top) {
        float y = top + 1;
        for (int n = 0; n < widget.rows().size(); n++) {
            final int one = n + 1;
            final String name = widget.row(n).replace('\t', ' ');
            final String value = n < widget.details().size() ? widget.details().get(n) : "";
            final MobileTap tap = MobileTap.run(() -> state.touch(widget.id(), "select", "", one, 0));
            if (system == MobileSystem.DROIDIX_2019) {
                kit.card(c, CARD_X, y, c.width() - 2 * CARD_X, CARD_H);
                final float valueW = c.width(value, MobileCanvas.SMALL);
                c.text(c.fit(name, c.width() - valueW - 3 * SIDE, MobileCanvas.SMALL), SIDE + 2, y + 4.5F,
                        kit.ink(Tone.TEXT), MobileCanvas.SMALL);
                c.text(value, c.width() - SIDE - 2, y + 4.5F, kit.ink(Tone.DIM), MobileCanvas.SMALL, Align.RIGHT,
                        false);
                c.press(CARD_X, y, c.width() - 2 * CARD_X, CARD_H, tap);
                y += CARD_PITCH;
            } else {
                y = kit.row(c, y, null, name, value, Tone.DIM, tap, false);
            }
        }
        return y + 2;
    }

    private float tabs(final Widget widget, final float y) {
        final List<MobileTap> taps = new ArrayList<>();
        for (int n = 0; n < widget.rows().size(); n++) {
            final int one = n + 1;
            taps.add(MobileTap.run(() -> state.touch(widget.id(), "select", "", one, 0)));
        }
        final int on = Math.max(0, widget.number(4) - 1);
        final float top = widget.rows().isEmpty() ? y : kit.tabs(c, y + 1, widget.rows(), on, taps);
        final List<Widget> pages = under.getOrDefault(widget.id(), List.of());
        return on < pages.size() ? part(pages.get(on), top) : top;
    }

    private float picture(final Widget widget, final float y) {
        final float h = widget.height() > 0 ? Math.min(widget.height(), c.height()) : PICTURE_H;
        pictures.draw(c, widget.text(), SIDE, y + 2, c.width() - 2 * SIDE, h);
        return y + h + GAP;
    }

    private float item(final Widget widget, final float y) {
        final ResourceLocation id = ResourceLocation.tryParse(widget.text());
        final Item item = id == null ? null : BuiltInRegistries.ITEM.getOptional(id).orElse(null);
        if (item == null) {
            return y;
        }
        final ItemStack stack = new ItemStack(item);
        kit.card(c, CARD_X, y + 1, c.width() - 2 * CARD_X, ITEM + 4);
        c.item(stack, SIDE + 1, y + 3, ITEM);
        c.text(c.fit(stack.getHoverName().getString(), c.width() - ITEM - 5 * SIDE, MobileCanvas.SMALL),
                SIDE + ITEM + 5, y + 7.5F, kit.ink(Tone.TEXT), MobileCanvas.SMALL);
        if (widget.number(1) > 0) {
            c.text(MobileParts.number(widget.number(1)), c.width() - SIDE - 2, y + 7.5F, kit.ink(Tone.DIM),
                    MobileCanvas.SMALL, Align.RIGHT, false);
        }
        c.press(CARD_X, y + 1, c.width() - 2 * CARD_X, ITEM + 4, touched(widget));
        return y + ITEM + 4 + GAP;
    }

    private float chart(final Widget widget, final float y) {
        final float w = c.width() - 2 * SIDE;
        kit.card(c, SIDE - 2, y + 1, w + 4, CHART_H);
        double least = Double.MAX_VALUE;
        double most = -Double.MAX_VALUE;
        final List<Double> points = new ArrayList<>();
        for (final String row : widget.rows()) {
            final double value = number(row);
            points.add(value);
            least = Math.min(least, value);
            most = Math.max(most, value);
        }
        final double span = Math.max(1e-6, most - least);
        for (int n = 1; n < points.size(); n++) {
            c.line(SIDE + w * (n - 1) / (points.size() - 1), high(y, points.get(n - 1), least, span),
                    SIDE + w * n / (points.size() - 1), high(y, points.get(n), least, span), 1, kit.ink(Tone.ACCENT));
        }
        return y + CHART_H + GAP;
    }

    private static float high(final float y, final double value, final double least, final double span) {
        return (float) (y + CHART_H - 4 - (value - least) / span * (CHART_H - 8));
    }

    private static double number(final String written) {
        try {
            return Double.parseDouble(written);
        } catch (final NumberFormatException notANumber) {
            return 0.0;
        }
    }

    /* A free canvas, as large as the page's width lets it be, in the sixteen colours programs draw in. */
    private float canvas(final Widget widget, final float top) {
        final float wide = Math.max(1, widget.width());
        final float tall = Math.max(1, widget.height());
        final float scale = Math.min((c.width() - 2 * SIDE) / wide, Math.max(0.1F, (c.height() - 40) / tall));
        final float x = (c.width() - wide * scale) / 2;
        final float y = top + 2;
        c.clipped(x, y, wide * scale, tall * scale, () -> {
            for (final Stroke stroke : widget.drawing()) {
                stroke(stroke, x, y, wide, tall, scale);
            }
        });
        c.press(x, y, wide * scale, tall * scale, MobileTap.drag((across, down, done) -> {
            if (done) {
                state.touch(widget.id(), "click", "", Math.round(Math.clamp(across, 0.0F, 1.0F) * (wide - 1)),
                        Math.max(1, Math.round(Math.clamp(down, 0.0F, 1.0F) * (tall - 1))));
            }
        }));
        return y + tall * scale + GAP;
    }

    /* A sheet of letters, as large as the page's width lets it be, each letter in the middle of a cell of its own. */
    private float sheet(final Widget widget, final float top) {
        final int rows = Math.min(widget.rows().size(), widget.details().size());
        final int columns = Math.max(1, widget.row(0).length());
        final float cell = Math.min((c.width() - 2 * SIDE) / columns,
                Math.max(0.1F, (c.height() - 40) / Math.max(1, rows)) * UiWidgets.CELL_W / UiWidgets.CELL_H);
        final float pitch = cell * UiWidgets.CELL_H / UiWidgets.CELL_W;
        final float x = (c.width() - columns * cell) / 2;
        final float y = top + 2;
        for (int row = 0; row < rows; row++) {
            letters(widget.rows().get(row), widget.details().get(row), x, y + row * pitch, cell, pitch);
        }
        c.press(x, y, columns * cell, rows * pitch, MobileTap.drag((across, down, done) -> {
            if (done) {
                state.touch(widget.id(), "click", "",
                        Math.min(columns - 1, (int) (Math.clamp(across, 0.0F, 1.0F) * columns)),
                        Math.min(rows - 1, (int) (Math.clamp(down, 0.0F, 1.0F) * rows)));
            }
        }));
        return y + rows * pitch + GAP;
    }

    private void letters(final String letters, final String colours, final float x, final float y, final float cell,
                         final float pitch) {
        final int end = Math.min(letters.length(), colours.length());
        int start = 0;
        while (start < end) {
            final int ground = UiWidgets.inkOf(colours.charAt(start), true);
            int next = start + 1;
            while (next < end && UiWidgets.inkOf(colours.charAt(next), true) == ground) {
                next++;
            }
            c.rect(x + start * cell, y, (next - start) * cell, pitch, SigmaCanvas.paint(ground));
            start = next;
        }
        for (int at = 0; at < end; at++) {
            if (letters.charAt(at) != ' ') {
                c.text(String.valueOf(letters.charAt(at)), x + (at + 0.5F) * cell, y,
                        SigmaCanvas.paint(UiWidgets.inkOf(colours.charAt(at), false)),
                        MobileCanvas.NORMAL * cell / UiWidgets.CELL_W, Align.CENTRE, false);
            }
        }
    }

    private void stroke(final Stroke stroke, final float x, final float y, final float wide, final float tall,
                        final float scale) {
        final int colour = SigmaCanvas.paint(stroke.colour());
        final float x0 = x + stroke.x() * scale;
        final float y0 = y + stroke.y() * scale;
        switch (stroke.kind()) {
            case "Clear" -> c.rect(x, y, wide * scale, tall * scale, colour);
            case "FillRect" -> c.rect(x0, y0, Math.min(stroke.x2(), wide) * scale, Math.min(stroke.y2(), tall) * scale,
                    colour);
            case "DrawLine" -> {
                // A line far longer than its canvas is not walked to its end.
                if (Math.abs(stroke.x2() - stroke.x()) <= 2 * wide && Math.abs(stroke.y2() - stroke.y()) <= 2 * tall) {
                    c.line(x0, y0, x + stroke.x2() * scale, y + stroke.y2() * scale, scale, colour);
                }
            }
            case "DrawText" -> c.text(stroke.text(), x0, y0, colour, MobileCanvas.NORMAL * scale);
            case "SetPixel" -> c.rect(x0, y0, scale, scale, colour);
            default -> {
                // A stroke of a kind this version does not draw is left out rather than guessed at.
            }
        }
    }

    private MobileTap touched(final Widget widget) {
        return widget.answers() ? MobileTap.run(() -> state.touch(widget.id(), "click", "", 0, 0))
                : MobileTap.run(() -> { });
    }

    /** The pictures an app names, drawn fitted in a place. */
    @FunctionalInterface
    public interface IPictures {

        void draw(MobileCanvas c, String path, float x, float y, float w, float h);
    }
}
