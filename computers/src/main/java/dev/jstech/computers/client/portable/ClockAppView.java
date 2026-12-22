/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.portable.IAppKit.Tone;
import dev.jstech.computers.client.portable.MobileCanvas.Align;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload.Action;
import dev.jstech.computers.portable.MobileApp;
import dev.jstech.computers.portable.MobileFamily;
import dev.jstech.computers.portable.MobileSetting;
import dev.jstech.computers.portable.MobileSystem;
import dev.jstech.computers.portable.PortableClock;
import dev.jstech.computers.portable.PortableTimes;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.function.IntConsumer;
import org.jetbrains.annotations.Nullable;

/**
 * The Clock of every portable (computers/docs/design/wireless.md): its alarms, each with its time, its label and its
 * switch, which ring by the world's clock; a stopwatch with its laps; and a timer. On the qOS of 2017 it is black with
 * its marks in orange, its pages in the bar at its foot; the others wear their kit's look.
 */
@PaletteHolder
final class ClockAppView implements IMobileAppView {

    /** The qPhone X's own, as its approved picture drew it: its orange, its words and its rules on black. */
    private static final Palette<Colours> COLOURS = Palettes.declare(JsComputers.MODID, "mobile/clock",
            new Colours(0xFFFF9500, 0xFFFFFFFF, 0xFF8E8E93, 0xFF2C2C2E, 0xFF121212, 0xFF34C759, 0xFF39393D, 0xFF1C3A24,
                    0xFF3A1A18, 0xFFFF453A, 0xFFF9F9F9));
    /* Its pages in the order of their tabs, which their words and their marks below follow. */
    private static final List<ClockState.Page> ORDER = List.of(ClockState.Page.ALARMS, ClockState.Page.STOPWATCH,
            ClockState.Page.TIMER);
    private static final TextKey[] PAGES = {DailyTexts.ALARM, DailyTexts.STOPWATCH, DailyTexts.TIMER};
    private static final String[][] MARKS = {MobileGlyphs.BELL, MobileGlyphs.RECORD, MobileGlyphs.ROTATE};
    private static final String[] UP = {"..X..", ".XXX.", "XXXXX"};
    private static final String[] DOWN = {"XXXXX", ".XXX.", "..X.."};
    private static final float ROW = 28;
    private static final float FOOT = 22;
    private static final float TIME = 3.4F;
    private static final float DIAL = 4.4F;
    private static final float DIAL_W = 32;
    private static final int TICKS_A_SECOND = 20;
    private static final int TICKS_A_TENTH = 2;
    private static final int SECONDS_A_MINUTE = 60;
    private static final int MINUTES_AN_HOUR = 60;
    private static final int LAPS_SHOWN = 12;
    /* How far apart the marks of the timer's ring are, in degrees. */
    private static final int RING_STEP = 6;

    @Override
    public int askEvery() {
        return Integer.MAX_VALUE;
    }

    /* The device's own clock is all it needs, which its system is told. */
    @Override
    @Nullable
    public PortableActionPayload ask(final UUID device, final MobileAppState state) {
        return null;
    }

    @Override
    public void paint(final AppPage page) {
        final MobileCanvas c = page.c();
        final IAppKit kit = page.kit();
        final ClockState at = page.session().clock();
        final MobileFamily family = page.frame().model().system().family();
        if (at.editing() != ClockState.NONE) {
            edit(page, at);
            return;
        }
        final int on = ORDER.indexOf(at.page());
        float top;
        float bottom = page.bottom();
        if (family == MobileFamily.QOS) {
            top = title(page, say(PAGES[on]));
            bottom = c.height() - FOOT;
            foot(page, at);
        } else {
            top = kit.bar(c, MobileApp.CLOCK, page.top(), MobileParts.name(MobileApp.CLOCK), null, false);
            top = kit.tabs(c, top, List.of(say(PAGES[0]), say(PAGES[1]), say(PAGES[2])), on,
                    List.of(to(at, ClockState.Page.ALARMS), to(at, ClockState.Page.STOPWATCH),
                            to(at, ClockState.Page.TIMER)));
            // Under a title bar with no tabs of its own, the page keeps a little room.
            top += family == MobileFamily.FRAMES_POCKET ? 3 : 0;
        }
        switch (at.page()) {
            case ALARMS -> alarms(page, at, top, bottom);
            case STOPWATCH -> stopwatch(page, top, bottom);
            case TIMER -> timer(page, at, top, bottom);
        }
        if (family == MobileFamily.FRAMES_POCKET) {
            page.keys(at.page() == ClockState.Page.ALARMS ? new IAppKit.Entry(say(DailyTexts.ADD),
                            MobileTap.run(at::add)) : null,
                    List.of(new IAppKit.Entry(say(PAGES[0]), to(at, ClockState.Page.ALARMS)),
                            new IAppKit.Entry(say(PAGES[1]), to(at, ClockState.Page.STOPWATCH)),
                            new IAppKit.Entry(say(PAGES[2]), to(at, ClockState.Page.TIMER))), on);
        }
    }

    /* qOS's page: its name large on the qPhone X, on the bar before it, and the plus that writes an alarm. */
    private static float title(final AppPage page, final String name) {
        final MobileCanvas c = page.c();
        final ClockState at = page.session().clock();
        final boolean alarms = at.page() == ClockState.Page.ALARMS;
        final float w = c.width();
        final float after;
        if (page.frame().model().system() == MobileSystem.QOS_2017) {
            c.text(name, 7, page.top() + 15, ink(page), 2.6F, Align.LEFT, true);
            after = page.top() + 32;
        } else {
            after = page.kit().bar(c, MobileApp.CLOCK, page.top(), name, null, false);
        }
        if (alarms) {
            final boolean old = page.frame().model().system() == MobileSystem.QOS_2007;
            c.glyph(MobileGlyphs.PLUS, w - 13, page.top() + (old ? 6 : 4), old ? COLOURS.get().words() : accent(page),
                    1);
            c.press(w - 22, page.top(), 22, 15, MobileTap.run(at::add));
        }
        return after;
    }

    /* The three pages in the bar at a qPhone's foot, the one open in its colour. */
    private static void foot(final AppPage page, final ClockState at) {
        final MobileCanvas c = page.c();
        final Colours k = COLOURS.get();
        final boolean dark = page.kit().dark(MobileApp.CLOCK);
        final float y = c.height() - FOOT;
        c.rect(0, y, c.width(), FOOT, dark ? k.foot() : k.paleFoot());
        c.rect(0, y, c.width(), 0.5F, line(page));
        final float cell = c.width() / (float) PAGES.length;
        for (int n = 0; n < PAGES.length; n++) {
            final int colour = ORDER.get(n) == at.page() ? accent(page) : k.soft();
            final float cx = (n + 0.5F) * cell;
            c.glyph(MARKS[n], cx - MobileGlyphs.width(MARKS[n]) / 2.0F, y + 3, colour, 1);
            c.text(c.fit(say(PAGES[n]), cell - 2, 1.0F), cx, y + 11, colour, 1.0F, Align.CENTRE, false);
            c.press(n * cell, y, cell, FOOT, to(at, ORDER.get(n)));
        }
    }

    /* The alarms, by the time they ring at, each opened by a tap and turned on or off by its switch. */
    private static void alarms(final AppPage page, final ClockState at, final float top, final float bottom) {
        final MobileCanvas c = page.c();
        final Colours k = COLOURS.get();
        final List<PortableTimes.Alarm> alarms = page.frame().setup().times().alarms();
        final float w = c.width();
        float y = top;
        if (alarms.isEmpty()) {
            page.kit().note(c, y + 14, say(DailyTexts.NO_ALARMS), Tone.DIM);
            y += 24;
        }
        final int most = (int) Math.max(1, (bottom - top - 26) / ROW);
        final int from = Math.min(page.frame().scroll(), Math.max(0, alarms.size() - most));
        for (int n = from; n < alarms.size() && n < from + most; n++) {
            final PortableTimes.Alarm alarm = alarms.get(n);
            final int ink = alarm.on() ? ink(page) : k.soft();
            final float wide = c.text(time(page, alarm.minute()), 7, y + 2, ink, TIME);
            half(page, alarm.minute(), 9 + wide, y + 9, ink);
            c.text(c.fit(label(alarm), w - 42, MobileCanvas.SMALL), 7, y + 17, ink, MobileCanvas.SMALL);
            c.press(0, y, w - 32, ROW, MobileTap.run(() -> at.edit(alarm)));
            knob(c, w - 27, y + 7, alarm.on());
            c.press(w - 32, y, 32, ROW, MobileTap.run(() -> page.send(PortableActionPayload.numbered(page.device(),
                    Action.ALARM_TURN, alarm.on() ? "off" : "on", alarm.number()))));
            y += ROW;
            c.rect(7, y - 2, w - 7, 0.5F, line(page));
        }
        if (page.frame().model().system().family() == MobileFamily.DROIDIX
                && alarms.size() < PortableTimes.MOST_ALARMS) {
            y = page.kit().button(c, w / 2 - 30, y + 4, 60, say(DailyTexts.ADD), true, MobileTap.run(at::add));
        }
        float line = y + 4;
        for (final String words : c.wrap(say(DailyTexts.GAMES_CLOCK), w - 14, MobileCanvas.SMALL)) {
            if (line + 8 > bottom) {
                break;
            }
            c.text(words, 7, line, k.soft(), MobileCanvas.SMALL);
            line += 9;
        }
    }

    /* An alarm being written: its hour and its minute on two dials, what it is for, and whether it rings every day. */
    private static void edit(final AppPage page, final ClockState at) {
        final MobileCanvas c = page.c();
        final IAppKit kit = page.kit();
        final boolean fresh = at.editing() == ClockState.NEW;
        final float w = c.width();
        final float top;
        if (kit.dark(MobileApp.CLOCK) && page.frame().model().system() == MobileSystem.QOS_2017) {
            c.glyph(MobileGlyphs.BACK, 6, page.top() + 5, accent(page), 1);
            c.press(0, page.top(), 24, 15, MobileTap.BACK);
            c.text(say(fresh ? DailyTexts.NEW_ALARM : DailyTexts.EDIT_ALARM), w / 2, page.top() + 4, ink(page),
                    MobileCanvas.SMALL, Align.CENTRE, true);
            top = page.top() + 18;
        } else {
            top = kit.bar(c, MobileApp.CLOCK, page.top(), say(fresh ? DailyTexts.NEW_ALARM : DailyTexts.EDIT_ALARM),
                    null, true);
        }
        final boolean all = page.frame().on(MobileSetting.HOURS_24);
        final int hour = at.minute() / MINUTES_AN_HOUR;
        final int shown = all ? hour : (hour + 11) % 12 + 1;
        dial(page, w / 2 - 20, top + 6, two(shown), by -> at.turn(by, 0));
        c.text(":", w / 2, top + 17, ink(page), DIAL, Align.CENTRE, false);
        dial(page, w / 2 + 20, top + 6, two(at.minute() % MINUTES_AN_HOUR), by -> at.turn(0, by * 5));
        half(page, at.minute(), w / 2 + 38, top + 24, ink(page));
        float y = top + 58;
        y = kit.field(c, 7, y, w - 14, at.label(), say(DailyTexts.LABEL), at.naming(), MobileTap.run(at::name)) + 6;
        c.text(say(DailyTexts.REPEAT), 7, y + 2, ink(page), MobileCanvas.SMALL);
        knob(c, w - 27, y, at.daily());
        c.press(0, y - 2, w, 14, MobileTap.run(at::toggleDaily));
        y += 18;
        y = kit.button(c, 7, y, w - 14, say(DailyTexts.SAVE), true, MobileTap.run(() -> {
            page.send(PortableActionPayload.texted(page.device(), Action.ALARM_SET, at.label().strip(), at.written(),
                    at.editing()));
            at.close();
        })) + 4;
        if (!fresh) {
            kit.button(c, 7, y, w - 14, say(DailyTexts.DELETE), false, MobileTap.run(() -> {
                page.send(PortableActionPayload.numbered(page.device(), Action.ALARM_DELETE, "", at.editing()));
                at.close();
            }));
        }
    }

    /* The stopwatch: what it counted, its two buttons, and its laps, the last first. */
    private static void stopwatch(final AppPage page, final float top, final float bottom) {
        final MobileCanvas c = page.c();
        final PortableTimes times = page.frame().setup().times();
        final long now = page.frame().ticks();
        final boolean running = times.startedAt() >= 0L;
        final float w = c.width();
        c.text(counted(times.stopwatch(now)), w / 2, top + 16, ink(page), DIAL, Align.CENTRE, false);
        final float y = top + 44;
        two(page, y, new IAppKit.Entry(say(running || times.stopwatch(now) == 0L ? DailyTexts.LAP : DailyTexts.RESET),
                        act(page, Action.LAP)),
                new IAppKit.Entry(say(running ? DailyTexts.STOP : DailyTexts.START), act(page, Action.STOPWATCH)),
                running);
        final List<Long> laps = times.laps();
        float row = y + 40;
        for (int n = 0; n < laps.size() && n < LAPS_SHOWN && row + 10 < bottom; n++) {
            c.rect(7, row - 3, w - 14, 0.5F, line(page));
            final long lap = laps.get(n) - (n + 1 < laps.size() ? laps.get(n + 1) : 0L);
            c.text(MobileTexts.say(DailyTexts.LAP_N.with(laps.size() - n)), 7, row, ink(page), MobileCanvas.SMALL);
            c.text(counted(lap), w - 7, row, ink(page), MobileCanvas.SMALL, Align.RIGHT, false);
            row += 13;
        }
    }

    /* The timer: its three dials before it starts; the time left in its ring once it runs. */
    private static void timer(final AppPage page, final ClockState at, final float top, final float bottom) {
        final MobileCanvas c = page.c();
        final PortableTimes times = page.frame().setup().times();
        final long left = times.timerLeft(page.frame().ticks());
        final float w = c.width();
        if (left > 0L) {
            final float r = Math.min(w / 2 - 12, (bottom - top) / 2 - 24);
            final float cy = top + r + 6;
            final double share = times.timerSet() <= 0L ? 0.0 : (double) left / times.timerSet();
            for (int degrees = 0; degrees < 360; degrees += RING_STEP) {
                final double turn = Math.toRadians(degrees);
                c.disc(w / 2 + (float) Math.sin(turn) * r, cy - (float) Math.cos(turn) * r, 1.5F,
                        degrees < share * 360.0 ? accent(page) : line(page));
            }
            c.text(remaining(left), w / 2, cy - 8, ink(page), DIAL, Align.CENTRE, false);
            final boolean paused = times.timerEnds() <= 0L;
            two(page, Math.min(cy + r + 8, bottom - 36), new IAppKit.Entry(say(DailyTexts.CANCEL),
                    act(page, Action.TIMER_CANCEL)), new IAppKit.Entry(say(paused ? DailyTexts.RESUME
                    : DailyTexts.PAUSE), act(page, Action.TIMER_PAUSE)), !paused);
            return;
        }
        final float y = top + 10;
        dial(page, w / 2 - 34, y, two(at.hours()), by -> at.turnTimer(by, 0, 0));
        dial(page, w / 2, y, two(at.minutes()), by -> at.turnTimer(0, by, 0));
        dial(page, w / 2 + 34, y, two(at.seconds()), by -> at.turnTimer(0, 0, by * 5));
        final TextKey[] units = {DailyTexts.HOURS, DailyTexts.MINUTES, DailyTexts.SECONDS};
        for (int n = 0; n < units.length; n++) {
            c.text(say(units[n]), w / 2 + (n - 1) * 34, y + 46, COLOURS.get().soft(), MobileCanvas.SMALL,
                    Align.CENTRE, false);
        }
        page.kit().button(c, w / 2 - 34, y + 62, 68, say(DailyTexts.START), true, MobileTap.run(() -> {
            if (at.timerTicks() > 0L) {
                page.send(PortableActionPayload.numbered(page.device(), Action.TIMER_START, "", at.timerTicks()));
            }
        }));
    }

    /* A dial: its number between an arrow up and one down. */
    private static void dial(final AppPage page, final float cx, final float y, final String number,
                             final IntConsumer turn) {
        final MobileCanvas c = page.c();
        c.glyph(UP, cx - 2.5F, y, accent(page), 1);
        c.press(cx - DIAL_W / 2, y - 6, DIAL_W, 15, MobileTap.run(() -> turn.accept(1)));
        c.text(number, cx, y + 11, ink(page), DIAL, Align.CENTRE, false);
        c.glyph(DOWN, cx - 2.5F, y + 35, accent(page), 1);
        c.press(cx - DIAL_W / 2, y + 29, DIAL_W, 15, MobileTap.run(() -> turn.accept(-1)));
    }

    /* The two buttons under a count: round on the qPhones from 2013, the kit's own on the others. */
    private static void two(final AppPage page, final float y, final IAppKit.Entry left, final IAppKit.Entry right,
                            final boolean stops) {
        final MobileCanvas c = page.c();
        final MobileSystem system = page.frame().model().system();
        final float w = c.width();
        if (system.family() != MobileFamily.QOS || system == MobileSystem.QOS_2007) {
            final float half = (w - 18) / 2;
            page.kit().button(c, 7, y, half, left.label(), false, left.tap());
            page.kit().button(c, 11 + half, y, half, right.label(), true, right.tap());
            return;
        }
        final Colours k = COLOURS.get();
        final boolean dark = page.kit().dark(MobileApp.CLOCK);
        c.disc(24, y + 15, 15, dark ? k.off() : page.kit().ink(Tone.LINE));
        c.text(c.fit(left.label(), 27, MobileCanvas.SMALL), 24, y + 12, ink(page), MobileCanvas.SMALL, Align.CENTRE,
                false);
        c.press(9, y, 30, 30, left.tap());
        c.disc(w - 24, y + 15, 15, dark ? stops ? k.stops() : k.starts() : page.kit().ink(Tone.LINE));
        c.text(c.fit(right.label(), 27, MobileCanvas.SMALL), w - 24, y + 12, stops ? k.red() : k.green(),
                MobileCanvas.SMALL, Align.CENTRE, false);
        c.press(w - 39, y, 30, 30, right.tap());
    }

    private static void knob(final MobileCanvas c, final float x, final float y, final boolean on) {
        final Colours k = COLOURS.get();
        c.rounded(x, y, 20, 10, 5, on ? k.green() : k.off(), null);
        c.disc(on ? x + 15 : x + 5, y + 5, 4.5F, k.words());
    }

    private static MobileTap act(final AppPage page, final Action action) {
        return MobileTap.run(() -> page.send(PortableActionPayload.of(page.device(), action)));
    }

    private static MobileTap to(final ClockState at, final ClockState.Page to) {
        return MobileTap.run(() -> at.page(to));
    }

    private static String label(final PortableTimes.Alarm alarm) {
        if (alarm.label().isBlank()) {
            return say(alarm.daily() ? DailyTexts.ONLY_EVERY_DAY : DailyTexts.ONCE);
        }
        return alarm.daily() ? MobileTexts.say(DailyTexts.EVERY_DAY.with(alarm.label())) : alarm.label();
    }

    /* The time an alarm rings at, as the device's clock counts it. */
    private static String time(final AppPage page, final int minute) {
        return PortableClock.ofMinute(minute, page.frame().on(MobileSetting.HOURS_24));
    }

    /* Before noon or after it, beside a time on a clock of twelve hours. */
    private static void half(final AppPage page, final int minute, final float x, final float y, final int argb) {
        if (!page.frame().on(MobileSetting.HOURS_24)) {
            page.c().text(say(PortableClock.afterNoon(minute) ? DailyTexts.PM : DailyTexts.AM), x, y, argb,
                    MobileCanvas.SMALL);
        }
    }

    /* Ticks as a stopwatch writes them: minutes, seconds and tenths, with the hours once there are any. */
    private static String counted(final long ticks) {
        final long seconds = ticks / TICKS_A_SECOND;
        final long tenths = ticks % TICKS_A_SECOND / TICKS_A_TENTH;
        final long minutes = seconds / SECONDS_A_MINUTE;
        return minutes >= MINUTES_AN_HOUR ? String.format(Locale.ROOT, "%d:%02d:%02d", minutes / MINUTES_AN_HOUR,
                minutes % MINUTES_AN_HOUR, seconds % SECONDS_A_MINUTE)
                : String.format(Locale.ROOT, "%02d:%02d.%d", minutes, seconds % SECONDS_A_MINUTE, tenths);
    }

    /* What is left of a timer, a second begun counted whole. */
    private static String remaining(final long ticks) {
        final long seconds = (ticks + TICKS_A_SECOND - 1) / TICKS_A_SECOND;
        final long minutes = seconds / SECONDS_A_MINUTE;
        return minutes >= MINUTES_AN_HOUR ? String.format(Locale.ROOT, "%d:%02d:%02d", minutes / MINUTES_AN_HOUR,
                minutes % MINUTES_AN_HOUR, seconds % SECONDS_A_MINUTE)
                : String.format(Locale.ROOT, "%02d:%02d", minutes, seconds % SECONDS_A_MINUTE);
    }

    private static String two(final int number) {
        return String.format(Locale.ROOT, "%02d", number);
    }

    private static int ink(final AppPage page) {
        return page.frame().model().system() == MobileSystem.QOS_2017 ? COLOURS.get().words()
                : page.kit().ink(Tone.TEXT);
    }

    private static int accent(final AppPage page) {
        return page.frame().model().system() == MobileSystem.QOS_2017 ? COLOURS.get().orange()
                : page.kit().ink(Tone.ACCENT);
    }

    private static int line(final AppPage page) {
        return page.frame().model().system() == MobileSystem.QOS_2017 ? COLOURS.get().rule()
                : page.kit().ink(Tone.LINE);
    }

    private static String say(final TextKey key) {
        return MobileTexts.say(key);
    }

    /** The Clock's colours, as the palette above names them. */
    private record Colours(int orange, int words, int soft, int rule, int foot, int green, int off, int starts,
                           int stops, int red, int paleFoot) {
    }
}
