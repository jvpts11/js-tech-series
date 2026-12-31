/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.portable.MobileCanvas.Align;
import dev.jstech.computers.portable.MobileApp;
import dev.jstech.computers.portable.MobileSystem;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * The qOS's apps, its network, its camera and its maps among them: white pages under a bar with
 * the app's name centred (a blue-grey band in 2007, a large title on the left from 2017), the segmented tabs, the
 * rows ruled from their name on, the blue buttons and the green switches; from 2017 the grouped grey with white cards
 * and the home bar at the foot of a device with no home button. The camera and the maps are dark, as their pictures
 * fill the screen, the Clock of 2017 and every Calculator are black, and the settings are white cells on grey.
 */
@PaletteHolder
public final class QosKit implements IAppKit {

    private final MobileSystem system;
    private final MobileStyle style;
    /* Whether the page whose ground was drawn last is dark, which the home bar at its foot stands out from. */
    private boolean onDark;

    private static final float PITCH = 15.0F;
    private static final float BUTTON_H = 14.0F;
    private static final float SWITCH_W = 16.0F;
    private static final float SWITCH_H = 9.0F;
    /* A cell of the settings: its height, a slider's, the room between two panels, and where its words start. */
    private static final float CELL = 16.0F;
    private static final float SLIDER_CELL = 20.0F;
    private static final float BETWEEN = 7.0F;
    private static final float WORDS_X = 7.0F;
    private static final float ICON = 11.0F;
    /* The large title of a first page, in half pixels to a pixel of the font. */
    private static final float HEADING = 2.6F;
    /* The question over a page: its width, its answers' height and its corners. */
    private static final float ASKED_W = 88.0F;
    private static final float ANSWERS_H = 21.0F;
    private static final float LINE_H = 8.0F;
    private static final String[] BACK = {"..X", ".X.", "X..", ".X.", "..X"};
    /** Its colours. */
    private static final Palette<Colours> COLOURS = Palettes.declare(JsComputers.MODID, "mobile/qos_apps",
            new Colours(0xFFFFFFFF, 0xFF000000, 0xFF8E8E93, 0xFF2F7EF0, 0xFF007AFF, 0xFFFF3B30, 0xFFFF9500,
                    0xFF34C759, 0xFFE8E8EC, 0xFFE8E8ED, 0xFFE5E5EA, 0xFFF2F2F7, 0xFF6D6D72, 0xFFB4C2D4, 0xFF6D84A2,
                    0xFF2D3D53, 0xFF4CD964, 0xFFE0E8F4, 0xFFC5CCD4, 0xFFC8C7CC, 0xFFD1D1D6, 0x66000000, 0xF5F4F4F6,
                    0xFFC7C7CC));

    QosKit(final MobileSystem system, final MobileStyle style) {
        this.system = system;
        this.style = style;
    }

    @Override
    public boolean dark(final MobileApp app) {
        return switch (app) {
            case CAMERA, MAPS, CALCULATOR, WEATHER, SOUNDFOUNDRY -> true;
            case CLOCK -> system == MobileSystem.QOS_2017;
            default -> false;
        };
    }

    @Override
    public void ground(final MobileCanvas c, final MobileApp app) {
        final Colours k = COLOURS.get();
        final int ground;
        onDark = dark(app);
        if (onDark) {
            ground = k.black();
        } else if (app == MobileApp.SETTINGS) {
            ground = system == MobileSystem.QOS_2007 ? k.striped() : k.grouped();
        } else {
            ground = system == MobileSystem.QOS_2017 ? k.grouped() : k.white();
        }
        c.rect(0, 0, c.width(), c.height(), ground);
    }

    @Override
    public int ink(final Tone tone) {
        final Colours k = COLOURS.get();
        return switch (tone) {
            case TEXT -> k.black();
            case DIM -> k.grey();
            case ACCENT -> k.blue();
            case GOOD -> k.green();
            case WARN -> k.orange();
            case BAD -> k.red();
            case LINE -> k.line();
            case SURFACE -> system == MobileSystem.QOS_2017 ? k.white() : k.field();
        };
    }

    @Override
    public MobileStyle style() {
        return style;
    }

    @Override
    public boolean plainBar() {
        return system == MobileSystem.QOS_2017;
    }

    @Override
    public float bar(final MobileCanvas c, final MobileApp app, final float top, final String title,
                     @Nullable final String right, final boolean back) {
        final Colours k = COLOURS.get();
        final float w = c.width();
        if (system == MobileSystem.QOS_2007) {
            c.gradient(0, top, w, 16, k.navTop(), k.navBottom());
            c.rect(0, top + 16, w, 1, k.navLine());
            c.text(c.fit(title, w - 50, MobileCanvas.NORMAL), w / 2, top + 4, k.white(), MobileCanvas.NORMAL,
                    Align.CENTRE, true);
            if (back) {
                c.glyph(BACK, 5, top + 5.5F, k.white(), 1);
                c.press(0, top, 24, 16, MobileTap.BACK);
            }
            if (right != null) {
                c.text(c.fit(right, 30, MobileCanvas.SMALL), w - 4, top + 5.5F, k.white(), MobileCanvas.SMALL,
                        Align.RIGHT, false);
            }
            return top + 20;
        }
        final boolean large = system == MobileSystem.QOS_2017;
        if (back) {
            c.glyph(BACK, 5, top + 4.5F, k.blue(), 1);
            c.press(0, top, 24, 14, MobileTap.BACK);
        }
        if (large) {
            c.text(c.fit(title, w - (right == null ? 19 : 50), MobileCanvas.NORMAL), back ? 13 : 8, top + 4, k.black(),
                    MobileCanvas.NORMAL, Align.LEFT, true);
        } else {
            c.text(c.fit(title, w - 60, MobileCanvas.NORMAL), w / 2, top + 2, k.black(), MobileCanvas.NORMAL,
                    Align.CENTRE, true);
        }
        if (right != null) {
            c.text(c.fit(right, 34, MobileCanvas.SMALL), w - 4, top + (large ? 5 : 3.5F), k.grey(),
                    MobileCanvas.SMALL, Align.RIGHT, false);
        }
        return top + (large ? 17 : 13);
    }

    @Override
    public float heading(final MobileCanvas c, final float top, final String title) {
        if (system != MobileSystem.QOS_2017) {
            return bar(c, MobileApp.SETTINGS, top, title, null, false);
        }
        c.text(c.fit(title, c.width() - 2 * WORDS_X, HEADING), WORDS_X, top + 5, COLOURS.get().black(), HEADING,
                Align.LEFT, true);
        return top + 21;
    }

    @Override
    public float tabs(final MobileCanvas c, final float y, final List<String> labels, final int on,
                     final List<MobileTap> taps) {
        final Colours k = COLOURS.get();
        final float x = 6;
        final float w = c.width() - 12;
        c.rounded(x, y, w, 11, 3, null, k.blue());
        final float cell = w / labels.size();
        for (int n = 0; n < labels.size(); n++) {
            if (n == on) {
                c.rect(x + n * cell, y, cell, 11, k.blue());
            } else if (n > 0) {
                c.rect(x + n * cell, y, 1, 11, k.blue());
            }
            c.text(c.fit(labels.get(n), cell - 2, MobileCanvas.SMALL), x + n * cell + cell / 2, y + 2.5F,
                    n == on ? k.white() : k.blue(), MobileCanvas.SMALL, Align.CENTRE, false);
            c.press(x + n * cell, y, cell, 11, taps.get(n));
        }
        return y + 15;
    }

    @Override
    public float columns(final MobileCanvas c, final float y, final String left, final String right) {
        return y;
    }

    @Override
    public float section(final MobileCanvas c, final float y, final String label) {
        c.text(label, 6, y + 1, COLOURS.get().caps(), MobileCanvas.SMALL, Align.LEFT, false, c.width() - 12);
        return y + 10;
    }

    @Override
    public float row(final MobileCanvas c, final float y, @Nullable final ItemStack icon, final String name,
                     final String value, final Tone tone, @Nullable final MobileTap tap, final boolean chosen) {
        final Colours k = COLOURS.get();
        final float w = c.width();
        if (chosen) {
            c.rect(0, y - 1, w, PITCH, k.chosen());
        }
        final float valueW = c.width(value, MobileCanvas.SMALL);
        final float nameX = icon == null ? 6 : 20;
        if (icon != null) {
            c.item(icon, 4, y, 12);
        }
        said(c, name, nameX, y + 3, w - nameX - valueW - 8, k.black());
        c.text(value, w - 4, y + 3, tone == Tone.TEXT ? k.grey() : ink(tone), MobileCanvas.SMALL, Align.RIGHT,
                false);
        c.rect(nameX, y + PITCH - 2, w - nameX, 1, k.line());
        if (tap != null) {
            c.press(0, y - 1, w, PITCH, tap);
        }
        return y + PITCH;
    }

    @Override
    public float button(final MobileCanvas c, final float x, final float y, final float w, final String label,
                        final boolean primary, final MobileTap tap) {
        final Colours k = COLOURS.get();
        final float r = system == MobileSystem.QOS_2017 ? 7 : 4;
        c.rounded(x, y, w, BUTTON_H, r, primary ? k.buttonBlue() : k.buttonGrey(), null);
        c.text(label, x + w / 2, y + 3.5F, primary ? k.white() : k.buttonBlue(), MobileCanvas.SMALL, Align.CENTRE,
                false, w - 4);
        c.press(x, y, w, BUTTON_H, tap);
        return y + BUTTON_H;
    }

    @Override
    public float toggle(final MobileCanvas c, final float y, final String label, final boolean on,
                        final MobileTap tap) {
        final float w = c.width();
        said(c, label, 6, y + 3, w - 34, COLOURS.get().black());
        knob(c, w - SWITCH_W - 5, y + 1, on);
        c.rect(6, y + PITCH - 2, w - 6, 1, COLOURS.get().line());
        c.press(0, y - 1, w, PITCH, tap);
        return y + PITCH;
    }

    @Override
    public float field(final MobileCanvas c, final float x, final float y, final float w, final String typed,
                       final String placeholder, final boolean focused, final MobileTap tap) {
        final Colours k = COLOURS.get();
        c.rounded(x, y, w, 11, 3, k.field(), null);
        final String shown = typed.isEmpty() ? placeholder : c.fit(typed, w - 10, MobileCanvas.SMALL);
        // What goes in it stands clear of the caret, which is before it while nothing is typed.
        final float tw = c.text(shown, x + 5 + (typed.isEmpty() && focused ? MobileCanvas.CARET_ROOM : 0), y + 2.5F,
                typed.isEmpty() ? k.grey() : k.black(), MobileCanvas.SMALL);
        if (focused) {
            c.rect(x + 5 + (typed.isEmpty() ? 0 : tw) + 0.5F, y + 2, 0.5F, 7, k.blue());
        }
        c.press(x, y, w, 11, tap);
        return y + 11;
    }

    @Override
    public void meter(final MobileCanvas c, final float x, final float y, final float w, final float share,
                      final Tone tone) {
        final Colours k = COLOURS.get();
        c.rect(x, y, w, 3, k.buttonGrey());
        c.rect(x, y, w * Math.max(0.0F, Math.min(1.0F, share)), 3, tone == Tone.TEXT ? k.blue() : ink(tone));
    }

    @Override
    public void card(final MobileCanvas c, final float x, final float y, final float w, final float h) {
        if (system == MobileSystem.QOS_2017) {
            c.rounded(x, y, w, h, 8, COLOURS.get().white(), null);
        }
    }

    @Override
    public void note(final MobileCanvas c, final float y, final String words, final Tone tone) {
        c.text(words, c.width() / 2.0F, y, ink(tone), MobileCanvas.SMALL, Align.CENTRE, false, c.width() - 8);
    }

    @Override
    public float bottom(final MobileCanvas c) {
        return system == MobileSystem.QOS_2017 ? c.height() - 7 : c.height();
    }

    @Override
    public void keys(final MobileCanvas c, @Nullable final Entry left, final List<Entry> menu, final int chosen,
                     final boolean menuOpen, final MobileTap toggleMenu) {
        if (system == MobileSystem.QOS_2017) {
            // The home bar of a device with no home button, a swipe up from it going home.
            c.rounded(c.width() / 2.0F - 18, c.height() - 4, 36, 2, 1, onDark ? COLOURS.get().white()
                    : COLOURS.get().black(), null);
        }
    }

    @Override
    public float rowPitch() {
        return PITCH;
    }

    @Override
    public boolean picksBeforeOpening() {
        return false;
    }

    /* White cells across the page, ruled from their words on, as its settings' cells were from the first. */
    @Override
    public float panel(final MobileCanvas c, final float top, final List<IRow> rows) {
        final Colours k = COLOURS.get();
        final float w = c.width();
        c.rect(0, top - 0.5F, w, 0.5F, k.cellLine());
        float y = top;
        for (int n = 0; n < rows.size(); n++) {
            final IRow row = rows.get(n);
            final float tall = row instanceof Slider ? SLIDER_CELL : CELL;
            c.rect(0, y, w, tall, k.white());
            cell(c, y, row);
            y += tall;
            if (n < rows.size() - 1) {
                c.rect(WORDS_X, y - 0.5F, w - WORDS_X, 0.5F, k.cellLine());
            }
        }
        c.rect(0, y, w, 0.5F, k.cellLine());
        return y + BETWEEN;
    }

    @Override
    public float words(final MobileCanvas c, final float top, final String said) {
        float y = top - BETWEEN + 3;
        for (final String line : c.wrap(said, c.width() - 2 * WORDS_X, MobileCanvas.SMALL)) {
            c.text(line, WORDS_X, y, COLOURS.get().grey(), MobileCanvas.SMALL);
            y += LINE_H;
        }
        return y + BETWEEN - 1;
    }

    @Override
    public float directory(final MobileCanvas c, final float top, final Directory directory) {
        final Colours k = COLOURS.get();
        final float w = c.width();
        float y = top;
        for (final Group group : directory.groups()) {
            c.rect(0, y - 0.5F, w, 0.5F, k.cellLine());
            for (int n = 0; n < group.entries().size(); n++) {
                final Setting entry = group.entries().get(n);
                c.rect(0, y, w, CELL, k.white());
                c.rounded(WORDS_X, y + 2.5F, ICON, ICON, 2.5F, entry.colour(), null);
                c.glyph(entry.glyph(), WORDS_X + ICON / 2 - MobileGlyphs.width(entry.glyph()) / 2.0F,
                        y + 2.5F + ICON / 2 - entry.glyph().length / 2.0F, k.white(), 1);
                final float x = WORDS_X + ICON + 5;
                final float label = said(c, entry.label(), x, y + 5.5F, w - x - 10, k.black());
                value(c, entry.value(), y, x + label);
                c.press(0, y, w, CELL, entry.tap());
                y += CELL;
                c.rect(n < group.entries().size() - 1 ? x : 0, y - 0.5F, w, 0.5F, k.cellLine());
            }
            y += BETWEEN;
        }
        return y;
    }

    /* The white question in the middle of the page, its two answers side by side under a rule, as in r10m. */
    @Override
    public void dialog(final MobileCanvas c, final String title, final String body, final Entry no, final Entry yes) {
        final Colours k = COLOURS.get();
        final float w = c.width();
        c.forgetPresses();
        c.rect(0, 0, w, c.height(), k.veil());
        final float wide = Math.min(ASKED_W, w - 16);
        final List<String> head = c.wrap(title, wide - 8, MobileCanvas.SMALL);
        final List<String> said = body.isEmpty() ? List.of() : c.wrap(body, wide - 10, MobileCanvas.SMALL);
        final float tall = 10 + (head.size() + said.size()) * LINE_H + (said.isEmpty() ? 0 : 3) + 5 + ANSWERS_H;
        final float x = (w - wide) / 2;
        final float top = (c.height() - tall) / 2;
        c.rounded(x, top, wide, tall, system == MobileSystem.QOS_2007 ? 5 : 7, k.asked(), null);
        float y = top + 8;
        for (final String line : head) {
            c.text(line, w / 2, y, k.black(), MobileCanvas.SMALL, Align.CENTRE, true);
            y += LINE_H;
        }
        y += 3;
        for (final String line : said) {
            c.text(line, w / 2, y, k.black(), MobileCanvas.SMALL, Align.CENTRE, false);
            y += LINE_H;
        }
        final float foot = top + tall - ANSWERS_H;
        c.rect(x, foot, wide, 0.5F, k.cellLine());
        c.rect(w / 2, foot, 0.5F, ANSWERS_H, k.cellLine());
        answer(c, no, x, foot, wide / 2, false);
        answer(c, yes, w / 2, foot, wide / 2, true);
    }

    private void answer(final MobileCanvas c, final Entry entry, final float x, final float y, final float w,
                        final boolean bold) {
        c.text(entry.label(), x + w / 2, y + 7, COLOURS.get().buttonBlue(), MobileCanvas.SMALL, Align.CENTRE, bold,
                w - 4);
        c.press(x, y, w, ANSWERS_H, entry.tap());
    }

    /* What a cell of a panel says and does. */
    private void cell(final MobileCanvas c, final float y, final IRow row) {
        final Colours k = COLOURS.get();
        final float w = c.width();
        switch (row) {
            case Link link -> {
                final float label = said(c, link.label(), WORDS_X, y + 5.5F, w - WORDS_X - 12, k.black());
                if (link.tap() != null) {
                    value(c, link.value(), y, WORDS_X + label);
                    c.press(0, y, w, CELL, link.tap());
                } else {
                    c.text(c.fit(link.value(), w - WORDS_X - label - 12, MobileCanvas.SMALL), w - 6, y + 5.5F, k.grey(),
                            MobileCanvas.SMALL, Align.RIGHT, false);
                }
            }
            case Switch turned -> {
                said(c, turned.label(), WORDS_X, y + 5.5F, w - WORDS_X - SWITCH_W - 10, k.black());
                knob(c, w - SWITCH_W - 6, y + 3.5F, turned.on());
                c.press(0, y, w, CELL, turned.tap());
            }
            case Choice choice -> {
                said(c, choice.label(), WORDS_X, y + 5.5F, w - WORDS_X - 16, k.black());
                if (choice.chosen()) {
                    c.glyph(MobileArt.TICK, w - 13, y + 5.5F, k.buttonBlue(), 1);
                }
                c.press(0, y, w, CELL, choice.tap());
            }
            case Act act -> {
                said(c, act.label(), WORDS_X, y + 5.5F, w - 2 * WORDS_X, act.tone() == Tone.TEXT ? k.black()
                        : act.tone() == Tone.ACCENT ? k.buttonBlue() : ink(act.tone()));
                c.press(0, y, w, CELL, act.tap());
            }
            case Slider slider -> {
                final float x = 15;
                final float wide = w - 2 * x;
                final float knobX = x + wide * Math.max(0.0F, Math.min(1.0F, slider.share()));
                c.glyph(slider.less(), 5, y + SLIDER_CELL / 2 - slider.less().length / 2.0F, k.grey(), 1);
                c.glyph(slider.more(), w - 5 - MobileGlyphs.width(slider.more()),
                        y + SLIDER_CELL / 2 - slider.more().length / 2.0F, k.grey(), 1);
                c.rect(x, y + SLIDER_CELL / 2 - 0.5F, wide, 1.5F, k.trough());
                c.rect(x, y + SLIDER_CELL / 2 - 0.5F, knobX - x, 1.5F, k.buttonBlue());
                c.disc(knobX, y + SLIDER_CELL / 2, 5, k.trough());
                c.disc(knobX, y + SLIDER_CELL / 2, 4.5F, k.white());
                c.press(x, y, wide, SLIDER_CELL, MobileTap.slide(slider.slide()));
            }
        }
    }

    /* What a cell is set to, before the arrow at its end, in the room its name leaves of the row. */
    private void value(final MobileCanvas c, final String value, final float y, final float from) {
        final Colours k = COLOURS.get();
        final float w = c.width();
        c.text(c.fit(value, w - 13 - from - 4, MobileCanvas.SMALL), w - 13, y + 5.5F, k.grey(), MobileCanvas.SMALL,
                Align.RIGHT, false);
        c.glyph(MobileArt.CHEVRON, w - 9, y + 5.5F, k.arrow(), 1);
    }

    private void knob(final MobileCanvas c, final float x, final float y, final boolean on) {
        final Colours k = COLOURS.get();
        c.rounded(x, y, SWITCH_W, SWITCH_H, SWITCH_H / 2, on ? k.switchOn() : k.buttonGrey(), null);
        c.disc(on ? x + SWITCH_W - SWITCH_H / 2 : x + SWITCH_H / 2, y + SWITCH_H / 2, SWITCH_H / 2 - 1, k.white());
    }

    /* The words read on a page, at the size and the weight its settings give them; their width. */
    private float said(final MobileCanvas c, final String words, final float x, final float y, final float room,
                       final int argb) {
        final float size = style.small();
        return c.text(words, x, y - (size - MobileCanvas.SMALL) * 2, argb, size, Align.LEFT, style.bold(), room);
    }

    /** The qOS apps' colours, as the palette above names them. */
    private record Colours(int white, int black, int grey, int blue, int buttonBlue, int red, int orange, int green,
                           int line, int field, int buttonGrey, int grouped, int caps, int navTop, int navBottom,
                           int navLine, int switchOn, int chosen, int striped, int cellLine, int trough, int veil,
                           int asked, int arrow) {
    }
}
