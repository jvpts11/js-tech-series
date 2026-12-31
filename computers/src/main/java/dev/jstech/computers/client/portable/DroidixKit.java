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
 * Droidix's apps: the black of 2009 under a grey title band, its lists in white and its accents orange; the dark 2014
 * under a band in the app's own colour, its sections in pale blue and its switches pills; and the light 2019, its
 * large title on the left, its tabs pills, its parts on white cards and its buttons round, which dark mode turns to
 * light words on dark cards.
 */
@PaletteHolder
public final class DroidixKit implements IAppKit {

    private final MobileSystem system;
    private final MobileStyle style;
    /* Whether it is the look of 2019, whose shapes are round, and whether its pages are light. */
    private final boolean round;
    private final boolean light;

    private static final float PITCH = 15.0F;
    /* A row of a panel with a line under its name, one without, a slider's, and the room at a card's two ends. */
    private static final float TWO_LINES = 23.0F;
    private static final float ONE_LINE = 17.0F;
    private static final float SLIDER_ROW = 20.0F;
    private static final float CARD_ENDS = 2.0F;
    private static final float BETWEEN = 6.0F;
    private static final float CARD_X = 5.0F;
    private static final float LINE_H = 8.0F;
    private static final float ANSWERS_H = 18.0F;
    /* The large title of a first page, in half pixels to a pixel of the font. */
    private static final float HEADING = 3.0F;
    private static final String[] BACK = {"..X", ".X.", "X..", ".X.", "..X"};
    private static final String[] TICK = {"....X", "...X.", "X.X..", ".X..."};
    /** Its colours. */
    private static final Palette<Colours> COLOURS = Palettes.declare(JsComputers.MODID, "mobile/droidix_apps",
            new Colours(0xFFFFFFFF, 0xFF000000, 0xFF20242A, 0xFF7A8090, 0xFFF4F5F9, 0xFF1A73E8, 0xFFE8F0FE,
                    0xFF202326, 0xFF33373C, 0xFF7FD0FF, 0xFFA0A8B0, 0xFF4A4E54, 0xFFA0A4AA, 0xFF101010, 0xFF5A5A5A,
                    0xFF2A2A2A, 0xFFFFB000, 0xFF30A050, 0xFFE04040, 0xFFF0A020, 0xFFE3E7EE, 0xFF5A6070,
                    0xFF9AA0AA, 0xFF2C3036, 0xFFDFE3EA, 0xFF1FA595, 0xFF3A3A3A, 0xFFC9C9CE));
    /** Dark mode's own: its ground, its cards, its words, the words under them, its rules, its blue and its pale. */
    private static final Palette<Night> NIGHT = Palettes.declare(JsComputers.MODID, "mobile/droidix_night",
            new Night(0xFF0E0F11, 0xFF1D2024, 0xFFE8EAED, 0xFF9AA0A6, 0xFF30343A, 0xFF8AB4F8, 0xFF263248, 0xFF2A2D32,
                    0x99000000));

    DroidixKit(final MobileSystem system, final MobileStyle style) {
        this.system = system;
        this.style = style;
        this.round = system == MobileSystem.DROIDIX_2019;
        this.light = round && !style.night();
    }

    @Override
    public boolean dark(final MobileApp app) {
        return !light || switch (app) {
            // Its music player is Soundfoundry, dark on every system.
            case CAMERA, WEATHER, MUSIC -> true;
            default -> false;
        };
    }

    @Override
    public void ground(final MobileCanvas c, final MobileApp app) {
        final Colours k = COLOURS.get();
        final int ground = app == MobileApp.CAMERA ? k.black() : switch (system) {
            case DROIDIX_2009 -> k.ground2009();
            case DROIDIX_2014 -> k.ground2014();
            default -> light ? k.ground2019() : NIGHT.get().ground();
        };
        c.rect(0, 0, c.width(), c.height(), ground);
    }

    @Override
    public int ink(final Tone tone) {
        final Colours k = COLOURS.get();
        final Night n = NIGHT.get();
        return switch (tone) {
            case TEXT -> light ? k.darkInk() : round ? n.text() : k.white();
            case DIM -> light ? k.softInk() : round ? n.under() : k.value2014();
            case ACCENT -> system == MobileSystem.DROIDIX_2009 ? k.orange() : light ? k.blue()
                    : round ? n.blue() : k.caps2014();
            case GOOD -> k.good();
            case WARN -> k.warn();
            case BAD -> k.bad();
            case LINE -> light ? k.line2019() : round ? n.line() : system == MobileSystem.DROIDIX_2014
                    ? k.line2014() : k.line2009();
            case SURFACE -> light ? k.white() : round ? n.card() : k.fieldDark();
        };
    }

    @Override
    public MobileStyle style() {
        return style;
    }

    @Override
    public boolean plainBar() {
        return round;
    }

    @Override
    public float bar(final MobileCanvas c, final MobileApp app, final float top, final String title,
                     @Nullable final String right, final boolean back) {
        final Colours k = COLOURS.get();
        final float w = c.width();
        if (round) {
            if (back) {
                c.glyph(BACK, 6, top + 5.5F, ink(Tone.TEXT), 1);
                c.press(0, top, 20, 16, MobileTap.BACK);
            }
            c.text(c.fit(title, w - (right == null ? 21 : 50), MobileCanvas.NORMAL), back ? 15 : 8, top + 4,
                    ink(Tone.TEXT), MobileCanvas.NORMAL, Align.LEFT, true);
            if (right != null) {
                c.text(c.fit(right, 40, MobileCanvas.SMALL), w - 6, top + 5.5F, ink(Tone.DIM), MobileCanvas.SMALL,
                        Align.RIGHT, false);
            }
            return top + 18;
        }
        final boolean old = system == MobileSystem.DROIDIX_2009;
        if (old) {
            c.gradient(0, top, w, 15, k.bar2009Top(), k.bar2009Bottom());
        } else {
            // The alerts' band is a green-blue of its own; the others wear their icon's colour.
            c.rect(0, top, w, 16, app == MobileApp.ALERTS ? k.teal() : MobileArt.colour(app));
        }
        if (back) {
            c.glyph(BACK, 4, top + 5, k.white(), 1);
            c.press(0, top, 16, 16, MobileTap.BACK);
        }
        c.text(c.fit(title, w - (right == null ? 16 : 50), MobileCanvas.NORMAL), back ? 11 : 6, top + 4, k.white(),
                MobileCanvas.NORMAL, Align.LEFT, !old);
        if (right != null) {
            c.text(c.fit(right, 44, MobileCanvas.SMALL), w - 5, top + 5.5F, k.white(), MobileCanvas.SMALL,
                    Align.RIGHT, false);
        }
        return top + 21;
    }

    @Override
    public float heading(final MobileCanvas c, final float top, final String title) {
        if (!round) {
            return bar(c, MobileApp.SETTINGS, top, title, null, false);
        }
        c.text(c.fit(title, c.width() - 16, HEADING), 8, top + 10, ink(Tone.TEXT), HEADING, Align.LEFT, true);
        return top + 28;
    }

    @Override
    public float tabs(final MobileCanvas c, final float y, final List<String> labels, final int on,
                      final List<MobileTap> taps) {
        final Colours k = COLOURS.get();
        final float w = c.width();
        if (round) {
            float x = 6;
            float all = 0;
            for (final String label : labels) {
                all += c.width(label, MobileCanvas.SMALL) + 2;
            }
            // As roomy as they come where they fit, and no more than the page has where they do not.
            final float room = Math.max(3, Math.min(10, (w - 12 - all) / labels.size()));
            for (int n = 0; n < labels.size(); n++) {
                final float pill = Math.max(room < 10 ? 0 : 32, c.width(labels.get(n), MobileCanvas.SMALL) + room);
                if (n == on) {
                    c.rounded(x, y, pill, 11, 5.5F, k.blue(), null);
                }
                c.text(labels.get(n), x + pill / 2, y + 2.5F, n == on ? k.white() : light ? k.pillText()
                        : ink(Tone.DIM), MobileCanvas.SMALL, Align.CENTRE, false);
                c.press(x, y, pill, 11, taps.get(n));
                x += pill + 2;
            }
            return y + 16;
        }
        final float cell = w / labels.size();
        for (int n = 0; n < labels.size(); n++) {
            c.text(c.fit(labels.get(n), cell - 2, MobileCanvas.SMALL), n * cell + cell / 2, y + 2,
                    n == on ? k.white() : k.value2014(), MobileCanvas.SMALL, Align.CENTRE, n == on);
            if (n == on) {
                c.rect(n * cell + 2, y + 10, cell - 4, 1.5F, ink(Tone.ACCENT));
            }
            c.press(n * cell, y, cell, 12, taps.get(n));
        }
        c.rect(0, y + 11.5F, w, 0.5F, ink(Tone.LINE));
        return y + 16;
    }

    @Override
    public float columns(final MobileCanvas c, final float y, final String left, final String right) {
        return y;
    }

    @Override
    public float section(final MobileCanvas c, final float y, final String label) {
        c.text(label, 5, y + 1, round ? ink(Tone.DIM) : ink(Tone.ACCENT), MobileCanvas.SMALL, Align.LEFT, false,
                c.width() - 10);
        return y + 10;
    }

    @Override
    public float row(final MobileCanvas c, final float y, @Nullable final ItemStack icon, final String name,
                     final String value, final Tone tone, @Nullable final MobileTap tap, final boolean chosen) {
        final float w = c.width();
        if (chosen) {
            c.rect(0, y - 1, w, PITCH, light ? COLOURS.get().paleBlue() : round ? NIGHT.get().pale()
                    : COLOURS.get().chosenDark());
        }
        final float nameX = icon == null ? 5 : 21;
        if (icon != null) {
            c.item(icon, 5, y, 12);
        }
        final float valueW = c.width(value, MobileCanvas.SMALL);
        said(c, name, nameX, y + 3, w - nameX - valueW - 8);
        c.text(value, w - 5, y + 3, tone == Tone.TEXT ? ink(Tone.DIM) : ink(tone), MobileCanvas.SMALL, Align.RIGHT,
                false);
        c.rect(5, y + PITCH - 2, w - 10, 1, ink(Tone.LINE));
        if (tap != null) {
            c.press(0, y - 1, w, PITCH, tap);
        }
        return y + PITCH;
    }

    @Override
    public float button(final MobileCanvas c, final float x, final float y, final float w, final String label,
                        final boolean primary, final MobileTap tap) {
        final Colours k = COLOURS.get();
        final float h;
        switch (system) {
            case DROIDIX_2019 -> {
                h = 16;
                c.rounded(x, y, w, h, 8, primary ? k.blue() : light ? k.paleBlue() : NIGHT.get().pale(), null);
                c.text(label, x + w / 2, y + 4.5F, primary ? k.white() : ink(Tone.ACCENT), MobileCanvas.SMALL,
                        Align.CENTRE, false, w - 6);
            }
            case DROIDIX_2014 -> {
                h = 14;
                c.rounded(x, y, w, h, 2, primary ? k.teal() : k.fieldDark(), null);
                c.text(label, x + w / 2, y + 3.5F, k.white(), MobileCanvas.SMALL, Align.CENTRE, primary, w - 6);
            }
            default -> {
                h = 14;
                c.gradient(x, y, w, h, k.bar2009Top(), k.bar2009Bottom());
                c.rounded(x, y, w, h, 2, null, primary ? k.orange() : k.button2009Edge());
                c.text(label, x + w / 2, y + 3.5F, k.white(), MobileCanvas.SMALL, Align.CENTRE, false, w - 6);
            }
        }
        c.press(x, y, w, h, tap);
        return y + h;
    }

    @Override
    public float toggle(final MobileCanvas c, final float y, final String label, final boolean on,
                        final MobileTap tap) {
        final float w = c.width();
        said(c, label, 5, y + 2, w - 30);
        knob(c, w - 5, y, on);
        c.rect(5, y + 11, w - 10, 1, ink(Tone.LINE));
        c.press(0, y - 1, w, 13, tap);
        return y + 13;
    }

    @Override
    public float field(final MobileCanvas c, final float x, final float y, final float w, final String typed,
                       final String placeholder, final boolean focused, final MobileTap tap) {
        final Colours k = COLOURS.get();
        if (round) {
            c.rounded(x, y, w, 13, 6, ink(Tone.SURFACE), null);
        } else {
            c.rect(x, y, w, 13, k.fieldDark());
            c.rect(x, y + 12, w, 1, focused ? ink(Tone.ACCENT) : k.value2014());
        }
        final String shown = typed.isEmpty() ? placeholder : c.fit(typed, w - 12, MobileCanvas.SMALL);
        final float tw = c.text(shown, x + 6 + (typed.isEmpty() && focused ? MobileCanvas.CARET_ROOM : 0), y + 3.5F,
                typed.isEmpty() ? k.hint() : ink(Tone.TEXT), MobileCanvas.SMALL);
        if (focused) {
            c.rect(x + 6 + (typed.isEmpty() ? 0 : tw) + 0.5F, y + 3, 0.5F, 7, ink(Tone.ACCENT));
        }
        c.press(x, y, w, 13, tap);
        return y + 13;
    }

    @Override
    public void meter(final MobileCanvas c, final float x, final float y, final float w, final float share,
                      final Tone tone) {
        final Colours k = COLOURS.get();
        c.rect(x, y, w, 3, light ? k.line2019() : round ? NIGHT.get().line() : k.offTrack2014());
        c.rect(x, y, w * Math.max(0.0F, Math.min(1.0F, share)), 3, tone == Tone.TEXT
                ? (light ? k.blue() : ink(Tone.ACCENT)) : ink(tone));
    }

    @Override
    public void card(final MobileCanvas c, final float x, final float y, final float w, final float h) {
        if (round) {
            c.rounded(x, y, w, h, 8, ink(Tone.SURFACE), null);
        }
    }

    @Override
    public void note(final MobileCanvas c, final float y, final String words, final Tone tone) {
        c.text(words, c.width() / 2.0F, y, tone == Tone.DIM && light ? COLOURS.get().hint() : ink(tone),
                MobileCanvas.SMALL, Align.CENTRE, false, c.width() - 8);
    }

    @Override
    public float bottom(final MobileCanvas c) {
        return c.height();
    }

    @Override
    public void keys(final MobileCanvas c, @Nullable final Entry left, final List<Entry> menu, final int chosen,
                     final boolean menuOpen, final MobileTap toggleMenu) {
        // Droidix's own keys are the system's, under every app alike.
    }

    @Override
    public float rowPitch() {
        return PITCH;
    }

    @Override
    public boolean picksBeforeOpening() {
        return false;
    }

    /* A card of rows in 2019, rows ruled across the page before it; what each is set to is said under its name. */
    @Override
    public float panel(final MobileCanvas c, final float top, final List<IRow> rows) {
        final float w = c.width();
        float tall = 2 * CARD_ENDS;
        for (final IRow row : rows) {
            tall += height(row);
        }
        final float ends = round ? CARD_ENDS : 0;
        card(c, CARD_X, top, w - 2 * CARD_X, tall);
        float y = top + ends;
        for (final IRow row : rows) {
            draw(c, y, row);
            y += height(row);
            if (!round) {
                c.rect(0, y - 0.5F, w, 0.5F, ink(Tone.LINE));
            }
        }
        return y + ends + BETWEEN;
    }

    @Override
    public float words(final MobileCanvas c, final float top, final String said) {
        final float x = round ? CARD_X + 6 : 5;
        float y = top - BETWEEN + 3;
        for (final String line : c.wrap(said, c.width() - 2 * x, MobileCanvas.SMALL)) {
            c.text(line, x, y, ink(Tone.DIM), MobileCanvas.SMALL);
            y += LINE_H;
        }
        return y + BETWEEN - 1;
    }

    @Override
    public float directory(final MobileCanvas c, final float top, final Directory directory) {
        final float w = c.width();
        float y = top;
        for (final Group group : directory.groups()) {
            card(c, CARD_X, y, w - 2 * CARD_X, group.entries().size() * TWO_LINES + 2 * CARD_ENDS);
            y += round ? CARD_ENDS : 0;
            for (final Setting entry : group.entries()) {
                final float cx = CARD_X + 11;
                final float cy = y + TWO_LINES / 2;
                if (round) {
                    c.disc(cx, cy, 6.5F, entry.colour());
                }
                c.glyph(entry.glyph(), cx - MobileGlyphs.width(entry.glyph()) / 2.0F, cy - entry.glyph().length / 2.0F,
                        round ? COLOURS.get().white() : ink(Tone.ACCENT), 1);
                final float x = CARD_X + 22;
                two(c, x, y, entry.label(), entry.value(), w - x - CARD_X - 4);
                c.press(CARD_X, y, w - 2 * CARD_X, TWO_LINES, entry.tap());
                y += TWO_LINES;
                if (!round) {
                    c.rect(0, y - 0.5F, w, 0.5F, ink(Tone.LINE));
                }
            }
            y += (round ? CARD_ENDS : 0) + BETWEEN;
        }
        return y;
    }

    /* A sheet over the dimmed page, its two answers at its right, in capitals before 2019, as its real ones wrote. */
    @Override
    public void dialog(final MobileCanvas c, final String title, final String body, final Entry no, final Entry yes) {
        final float w = c.width();
        c.forgetPresses();
        c.rect(0, 0, w, c.height(), NIGHT.get().veil());
        final float x = 7;
        final float wide = w - 2 * x;
        final List<String> head = c.wrap(title, wide - 16, MobileCanvas.SMALL);
        final List<String> said = body.isEmpty() ? List.of() : c.wrap(body, wide - 16, MobileCanvas.SMALL);
        final float tall = 9 + (head.size() + said.size()) * LINE_H + (said.isEmpty() ? 0 : 3) + 4 + ANSWERS_H;
        final float top = round ? c.height() - tall - 8 : (c.height() - tall) / 2;
        c.rounded(x, top, wide, tall, round ? 9 : 2, ink(Tone.SURFACE), round ? null : ink(Tone.LINE));
        float y = top + 8;
        for (final String line : head) {
            c.text(line, x + 8, y, ink(Tone.TEXT), MobileCanvas.SMALL, Align.LEFT, true);
            y += LINE_H;
        }
        y += 3;
        for (final String line : said) {
            c.text(line, x + 8, y, ink(Tone.DIM), MobileCanvas.SMALL);
            y += LINE_H;
        }
        final float foot = top + tall - ANSWERS_H;
        // Answers too long to stand side by side take the panel's width between them, and are written smaller.
        final float asked = c.width(yes.label(), MobileCanvas.SMALL) + c.width(no.label(), MobileCanvas.SMALL) + 24;
        final float share = Math.min(1.0F, (wide - 6) / asked);
        final float yesW = (c.width(yes.label(), MobileCanvas.SMALL) + 12) * share;
        final float noW = (c.width(no.label(), MobileCanvas.SMALL) + 12) * share;
        final float right = x + wide - 3;
        c.text(yes.label(), right - yesW / 2, foot + 5, ink(Tone.ACCENT), MobileCanvas.SMALL, Align.CENTRE, true,
                yesW - 5);
        c.press(right - yesW, foot, yesW, ANSWERS_H, yes.tap());
        c.text(no.label(), right - yesW - noW / 2, foot + 5, ink(Tone.ACCENT), MobileCanvas.SMALL, Align.CENTRE,
                true, noW - 5);
        c.press(right - yesW - noW, foot, noW, ANSWERS_H, no.tap());
    }

    /* How tall a row of a panel is: two lines where something is said under its name. */
    private static float height(final IRow row) {
        return switch (row) {
            case Link link -> link.value().isEmpty() ? ONE_LINE : TWO_LINES;
            case Switch turned -> turned.under().isEmpty() ? ONE_LINE : TWO_LINES;
            case Slider any -> SLIDER_ROW;
            case Choice any -> ONE_LINE;
            case Act any -> ONE_LINE;
        };
    }

    private void draw(final MobileCanvas c, final float y, final IRow row) {
        final Colours k = COLOURS.get();
        final float w = c.width();
        final float x = round ? CARD_X + 6 : 6;
        final float right = w - x;
        final float h = height(row);
        switch (row) {
            case Link link -> {
                two(c, x, y, link.label(), link.value(), right - x);
                if (link.tap() != null) {
                    c.press(CARD_X, y, w - 2 * CARD_X, h, link.tap());
                }
            }
            case Switch turned -> {
                two(c, x, y, turned.label(), turned.under(), right - x - 20);
                knob(c, right, y + h / 2 - 4.5F, turned.on());
                c.press(CARD_X, y, w - 2 * CARD_X, h, turned.tap());
            }
            case Choice choice -> {
                c.ring(x + 4, y + h / 2, 4, 1, choice.chosen() ? ink(Tone.ACCENT) : ink(Tone.DIM));
                if (choice.chosen()) {
                    c.disc(x + 4, y + h / 2, 2, ink(Tone.ACCENT));
                }
                said(c, choice.label(), x + 13, y + h / 2 - 3, right - x - 13);
                c.press(CARD_X, y, w - 2 * CARD_X, h, choice.tap());
            }
            case Act act -> {
                c.text(c.fit(act.label(), right - x, style.small()), x, y + h / 2 - 3, ink(act.tone()), style.small());
                c.press(CARD_X, y, w - 2 * CARD_X, h, act.tap());
            }
            case Slider slider -> {
                final float from = x + 11;
                final float wide = right - 11 - from;
                final float knobX = from + wide * Math.max(0.0F, Math.min(1.0F, slider.share()));
                c.glyph(slider.less(), x, y + h / 2 - slider.less().length / 2.0F, ink(Tone.DIM), 1);
                c.glyph(slider.more(), right - MobileGlyphs.width(slider.more()),
                        y + h / 2 - slider.more().length / 2.0F, ink(Tone.DIM), 1);
                if (round) {
                    // The thick rounded track of 2019, as its quick settings draw it.
                    c.rounded(from, y + h / 2 - 3.5F, wide, 7, 3.5F, light ? k.muted() : NIGHT.get().track(), null);
                    c.rounded(from, y + h / 2 - 3.5F, Math.max(7, knobX - from), 7, 3.5F, k.blue(), null);
                    c.disc(Math.max(from + 3.5F, knobX - 3.5F), y + h / 2, 2.5F, k.white());
                } else {
                    c.rect(from, y + h / 2 - 1, wide, 2, k.offTrack2014());
                    c.rect(from, y + h / 2 - 1, knobX - from, 2, ink(Tone.ACCENT));
                    c.disc(knobX, y + h / 2, 4, ink(Tone.ACCENT));
                }
                c.press(from, y, wide, h, MobileTap.slide(slider.slide()));
            }
        }
    }

    /* A row's name, and what it is set to under it, or its name alone in the middle of its height. */
    private void two(final MobileCanvas c, final float x, final float y, final String name, final String under,
                     final float room) {
        if (under.isEmpty()) {
            said(c, name, x, y + ONE_LINE / 2 - 3, room);
            return;
        }
        said(c, name, x, y + 5, room);
        c.text(c.fit(under, room, MobileCanvas.SMALL), x, y + 13, ink(Tone.DIM), MobileCanvas.SMALL);
    }

    /* A switch whose right end is at {@code right}: the first Droidix's check box, a pill after it. */
    private void knob(final MobileCanvas c, final float right, final float y, final boolean on) {
        final Colours k = COLOURS.get();
        if (system == MobileSystem.DROIDIX_2009) {
            // The check box of the first Droidix, green when on.
            c.rect(right - 9, y, 9, 9, k.white());
            if (on) {
                c.glyph(TICK, right - 7, y + 2.5F, k.good(), 1);
            }
            return;
        }
        if (round) {
            // The pill of 2019, its knob inside it.
            c.rounded(right - 17, y, 17, 9, 4.5F, on ? k.blue() : light ? k.off() : NIGHT.get().track(), null);
            c.disc(on ? right - 4.5F : right - 12.5F, y + 4.5F, 3.5F, on || light ? k.white() : k.offKnob2014());
            return;
        }
        c.rounded(right - 14, y + 1, 14, 7, 3.5F, on ? k.teal() : k.offTrack2014(), null);
        c.disc(on ? right - 3.5F : right - 10.5F, y + 4.5F, 3.5F, on ? k.white() : k.offKnob2014());
    }

    /* The words read on a page, at the size and the weight its settings give them. */
    private void said(final MobileCanvas c, final String words, final float x, final float y, final float room) {
        final float size = style.small();
        c.text(words, x, y - (size - MobileCanvas.SMALL) * 2, ink(Tone.TEXT), size, Align.LEFT, style.bold(), room);
    }

    /** Dark mode's colours, as the palette above names them. */
    private record Night(int ground, int card, int text, int under, int line, int blue, int pale, int track,
                         int veil) {
    }

    /** Droidix apps' colours, as the palette above names them. */
    private record Colours(int white, int black, int darkInk, int softInk, int ground2019, int blue, int paleBlue,
                           int ground2014, int line2014, int caps2014, int value2014, int offTrack2014,
                           int offKnob2014, int ground2009, int bar2009Top, int bar2009Bottom, int orange, int good,
                           int bad, int warn, int line2019, int pillText, int hint, int fieldDark, int muted, int teal,
                           int button2009Edge, int off) {

        /* The rule between rows on the first Droidix. */
        int line2009() {
            return button2009Edge;
        }

        /* A chosen row on the dark Droidixes. */
        int chosenDark() {
            return fieldDark;
        }
    }
}
