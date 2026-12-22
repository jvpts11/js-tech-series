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
import dev.jstech.computers.operation.payload.portable.PortableActionPayload;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload.Action;
import dev.jstech.computers.operation.payload.portable.PortableWeatherPayload;
import dev.jstech.computers.portable.MobileFamily;
import dev.jstech.computers.portable.PortableClock;
import dev.jstech.computers.portable.PortableTimes;
import dev.jstech.computers.weather.WeatherDays;
import dev.jstech.computers.weather.WeatherWords;
import dev.jstech.core.client.motion.MotionClock;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.weather.cycle.Sky;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import org.jetbrains.annotations.Nullable;

/**
 * The Weather of every portable (computers/docs/design/wireless.md): the sky over it, as its page's own sky, with its
 * rain falling; where it is and how warm; and the days its network's forecast sees coming, each with how sure it is,
 * which a supercomputer's weather job sees further into than the network's computers alone.
 */
@PaletteHolder
final class WeatherAppView implements IMobileAppView {

    /** The page's skies, by day and by night, clear, raining and in a storm; and what is written on them. */
    private static final Palette<Colours> COLOURS = Palettes.declare(JsComputers.MODID, "mobile/weather",
            new Colours(0xFF2F7DD1, 0xFF7FBCEB, 0xFF0B1432, 0xFF2B3A6B, 0xFF4A5A6C, 0xFF7E8FA0, 0xFF1D2430, 0xFF3A4454,
                    0xFFFFFFFF, 0xC8FFFFFF, 0xFFFFD54A, 0xFFE8EDF4, 0x8CCFE4FF, 0x28FFFFFF, 0xFFFFE07A));
    private static final int ASK_EVERY = 100;
    private static final int MOST_DAYS = 10;
    private static final float ROW = 15;
    /* The marks of a sky, over a day's row. */
    private static final String[] SUN = {"..X..", ".XXX.", "XXXXX", ".XXX.", "..X.."};
    private static final String[] CLOUD = {"..XXX..", ".XXXXX.", "XXXXXXX"};
    private static final String[] DROPS = {".X..X..", "..X..X."};
    private static final String[] BOLT = {"..XX", ".XX.", "XXXX", "..X.", ".X.."};
    /* The rain falling down the page: how many drops, how fast in pixels a millisecond, and how long. */
    private static final int RAINING = 34;
    private static final double FALLS = 0.16;
    private static final float DROP = 5;
    private static final int LIGHTNING_EVERY = 4_200;
    private static final int LIGHTNING = 90;

    @Override
    public int askEvery() {
        return ASK_EVERY;
    }

    @Override
    @Nullable
    public PortableActionPayload ask(final UUID device, final MobileAppState state) {
        return PortableActionPayload.of(device, Action.WEATHER);
    }

    @Override
    public void paint(final AppPage page) {
        final MobileCanvas c = page.c();
        final Colours k = COLOURS.get();
        final PortableWeatherPayload view = PortableApps.weather(page.device());
        final float w = c.width();
        final boolean night = night();
        final Sky sky = view == null ? Sky.CLEAR : view.sky();
        // The sky fills the glass under the status bar, but not under Frames Pocket's own title bar.
        final float from = page.frame().model().system().family() == MobileFamily.FRAMES_POCKET ? page.top() : 0;
        c.clipped(0, from, w, c.height() - from, () -> sky(c, sky, night));
        if (view == null) {
            c.text(say(DailyTexts.ASKING), w / 2, c.height() / 2.0F, k.soft(), MobileCanvas.SMALL, Align.CENTRE, false);
            return;
        }
        final float top = page.top() + 6;
        final String place = view.place().isEmpty() ? say(DailyTexts.SOMEWHERE) : MobileTexts.say(view.place());
        c.text(c.fit(place, w - 12, MobileCanvas.NORMAL), w / 2, top, k.words(), MobileCanvas.NORMAL, Align.CENTRE,
                false);
        c.text(MobileTexts.say(DailyTexts.DEGREES.with(view.celsius())), w / 2 + 3, top + 14, k.words(), 7.0F,
                Align.CENTRE, false);
        c.text(say(wordOf(sky, night, view.celsius())), w / 2, top + 46, k.soft(), MobileCanvas.SMALL, Align.CENTRE,
                false);
        final float y = top + 62;
        c.rounded(5, y - 4, w - 10, page.bottom() - y, 7, k.card(), null);
        if (!view.joined()) {
            words(c, y + 2, say(DailyTexts.NO_NETWORK));
            return;
        }
        final float foot = days(page, view, y);
        words(c, foot + 4, view.by().isEmpty() ? say(DailyTexts.HOURS_AHEAD)
                : MobileTexts.say(DailyTexts.WORKED_OUT_BY.with(view.by())));
    }

    /* The days ahead, a row each: the day, its sky's mark, what it does, and how sure the forecast is. */
    private static float days(final AppPage page, final PortableWeatherPayload view, final float top) {
        final MobileCanvas c = page.c();
        final Colours k = COLOURS.get();
        final float w = c.width();
        final List<WeatherDays.Day> days = WeatherDays.of(view.spells(), view.dayTime(), view.reach(), MOST_DAYS);
        final int rows = (int) Math.max(1, (page.bottom() - top - 26) / ROW);
        final int from = Math.min(page.frame().scroll(), Math.max(0, days.size() - rows));
        final long today = PortableClock.day(view.dayTime()) + 1;
        float y = top;
        for (int n = from; n < days.size() && n < from + rows; n++) {
            final WeatherDays.Day day = days.get(n);
            final String name = day.number() == today ? say(DailyTexts.TODAY)
                    : MobileTexts.say(DailyTexts.DAY.with(day.number()));
            c.text(c.fit(name, 26, MobileCanvas.SMALL), 9, y + 4, k.words(), MobileCanvas.SMALL);
            mark(c, day.sky(), 38, y + 3);
            final String sure = MobileTexts.say(DailyTexts.SURE.with(Math.round(day.sure() / 10.0F)));
            final float sureW = c.width(sure, MobileCanvas.SMALL);
            c.text(c.fit(MobileTexts.say(WeatherWords.describe(day)), w - 62 - sureW, MobileCanvas.SMALL), 48, y + 4,
                    k.words(), MobileCanvas.SMALL);
            c.text(sure, w - 9, y + 4, k.soft(), MobileCanvas.SMALL, Align.RIGHT, false);
            y += ROW;
        }
        return y;
    }

    private static void words(final MobileCanvas c, final float top, final String said) {
        float y = top;
        for (final String line : c.wrap(said, c.width() - 22, MobileCanvas.SMALL)) {
            c.text(line, 10, y, COLOURS.get().soft(), MobileCanvas.SMALL);
            y += 9;
        }
    }

    /* The mark of a day's sky: the sun, a cloud with its rain, or one with a bolt. */
    private static void mark(final MobileCanvas c, final Sky sky, final float x, final float y) {
        final Colours k = COLOURS.get();
        if (sky == Sky.CLEAR) {
            c.glyph(SUN, x + 0.5F, y + 1, k.sun(), 1);
            return;
        }
        c.glyph(CLOUD, x - 0.5F, y, k.cloud(), 1);
        if (sky == Sky.THUNDER) {
            c.glyph(BOLT, x + 1, y + 3, k.bolt(), 1);
        } else {
            c.glyph(DROPS, x - 0.5F, y + 4, k.rain(), 1);
        }
    }

    /* The page's own sky: its colours by the hour and the weather, its sun or its stars, its rain and its lightning. */
    private static void sky(final MobileCanvas c, final Sky sky, final boolean night) {
        final Colours k = COLOURS.get();
        final float w = c.width();
        final float h = c.height();
        if (sky == Sky.CLEAR) {
            c.gradient(0, 0, w, h, night ? k.nightTop() : k.dayTop(), night ? k.nightFoot() : k.dayFoot());
            if (night) {
                for (int n = 0; n < RAINING; n++) {
                    c.rect(Math.floorMod(n * 47 + 13, (int) w), Math.floorMod(n * 71 + 7, (int) (h * 0.7F)), 0.5F, 0.5F,
                            k.soft());
                }
            }
            return;
        }
        final double now = MotionClock.loopMs();
        final boolean storm = sky == Sky.THUNDER;
        c.gradient(0, 0, w, h, storm ? k.stormTop() : k.rainTop(), storm ? k.stormFoot() : k.rainFoot());
        if (storm && now % LIGHTNING_EVERY < LIGHTNING && now > LIGHTNING_EVERY) {
            c.rect(0, 0, w, h, k.card());
        }
        for (int n = 0; n < RAINING; n++) {
            final double speed = FALLS * (0.8 + Math.floorMod(n * 31, 10) / 25.0);
            final float y = (float) ((n * 53 + now * speed) % (h + 2 * DROP)) - DROP;
            c.rect(Math.floorMod(n * 37 + 11, (int) w), y, 0.5F, DROP, k.rain());
        }
    }

    /* What the sky does now, in a word: rain where it is freezing is snow. */
    private static TextKey wordOf(final Sky sky, final boolean night, final int celsius) {
        return switch (sky) {
            case CLEAR -> night ? DailyTexts.CLEAR_NIGHT : DailyTexts.SUNNY;
            case RAIN -> celsius <= 0 ? DailyTexts.SNOW : DailyTexts.RAIN;
            case THUNDER -> DailyTexts.STORM;
        };
    }

    /* Whether it is night by the world's clock: from seven in the evening to five in the morning. */
    private static boolean night() {
        final Minecraft game = Minecraft.getInstance();
        final int hour = game.level == null ? 12 : PortableTimes.minuteOf(game.level.getDayTime()) / 60;
        return hour >= 19 || hour < 5;
    }

    private static String say(final TextKey key) {
        return MobileTexts.say(key);
    }

    /** The Weather's colours, as the palette above names them. */
    private record Colours(int dayTop, int dayFoot, int nightTop, int nightFoot, int rainTop, int rainFoot,
                           int stormTop, int stormFoot, int words, int soft, int sun, int cloud, int rain, int card,
                           int bolt) {
    }
}
