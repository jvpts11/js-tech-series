/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.operation.payload.neural.MachineRow.HeldRow;
import dev.jstech.core.format.UnitFormatter;
import dev.jstech.core.text.Text;
import java.util.Locale;
import net.minecraft.util.CommonColors;

/** How the Neural Manager's pages of machines read and colour what is on the cards. */
final class NeuralLook {

    /** A conversation's mark: a balloon with a line of words in it. */
    static final String[] TALK = {".XXXXX.", "X.....X", "X.XXX.X", "X.....X", ".XX.XX.", ".XX....", ".X....."};
    /** The little arrow of what opens a list. */
    static final String[] DOWN = {"XXXXX", ".XXX.", "..X.."};
    /** How much lighter than its model each conversation is drawn, one after another, and then the same again. */
    private static final double[] TONES = {0.30, 0.45, 0.58};
    /* A tile is a pale ground for an icon; on a card its colour stands alone, so it is taken this deep. */
    private static final double DEEP = 0.42;
    private static final double RICH = 0.56;
    private static final long KB = 1L << 10;
    private static final long MB = 1L << 20;
    private static final double GB = 1L << 30;
    private static final double TB = 1L << 40;
    private static final long TICKS = 20L;

    private NeuralLook() {
    }

    /** The colour a model of {@code tile} is on a card: its tile's own hue, deep enough to stand on its own. */
    static int strong(final String tile, final int fallback) {
        final int colour;
        try {
            colour = Integer.parseInt(tile.startsWith("#") ? tile.substring(1) : tile, 16);
        } catch (final NumberFormatException none) {
            return fallback;
        }
        final double r = (colour >> 16 & 0xFF) / 255.0;
        final double g = (colour >> 8 & 0xFF) / 255.0;
        final double b = (colour & 0xFF) / 255.0;
        final double most = Math.max(r, Math.max(g, b));
        final double least = Math.min(r, Math.min(g, b));
        final double spread = most - least;
        if (spread < 0.01) {
            return fallback;
        }
        final double turn = most == r ? (g - b) / spread : most == g ? 2.0 + (b - r) / spread : 4.0 + (r - g) / spread;
        final double light = Math.min(DEEP, (most + least) / 2.0);
        return hsl((turn + 6.0) % 6.0, RICH, light);
    }

    /** The colour of the conversation {@code index} of a model drawn in {@code model}. */
    static int tone(final int model, final int index) {
        return PagePen.mix(model, CommonColors.WHITE, TONES[index % TONES.length]);
    }

    /** A size of memory as a card's list reads it: {@code 13.4 GB}, {@code 559 GB}, {@code 2.25 TB}. */
    static String size(final long bytes) {
        final double tera = bytes / TB;
        if (tera >= 1.0) {
            return PagePen.say(NeuralManagerTexts.TERABYTES.with(figure(tera, tera >= 10.0 ? 1 : 2)));
        }
        final double giga = bytes / GB;
        if (giga >= 1.0) {
            return PagePen.say(NeuralManagerTexts.GIGABYTES.with(figure(giga, giga >= 100.0 ? 0 : 1)));
        }
        return bytes >= MB || bytes == 0L ? PagePen.say(NeuralManagerTexts.MEGABYTES.with(bytes / MB))
                : PagePen.say(NeuralManagerTexts.KILOBYTES.with(Math.max(1L, bytes / KB)));
    }

    /** A length in tokens: {@code 27K tokens}. */
    static String tokens(final long tokens) {
        return PagePen.say(NeuralManagerTexts.TOKENS.with(UnitFormatter.forCurrentLocale().compact(tokens)));
    }

    /** A figure with its thousands apart: {@code 3,480}. */
    static String count(final long value) {
        return String.format(UnitFormatter.forCurrentLocale().locale(), "%,d", value);
    }

    /** What a machine draws: {@code 412 W}, {@code 5.5 kW}. */
    static String power(final int watts) {
        return watts < 1_000 ? PagePen.say(NeuralManagerTexts.WATTS.with(watts))
                : PagePen.say(NeuralManagerTexts.KILOWATTS.with(figure(watts / 1_000.0, 1)));
    }

    /** How long something takes: {@code 12 s}, {@code 3 min 20 s}, {@code 2 h 5 min}. */
    static String lasts(final long ticks) {
        final long seconds = Math.max(1L, (ticks + TICKS - 1L) / TICKS);
        final Text words = seconds < 60L ? NeuralManagerTexts.SECONDS.with(seconds)
                : seconds < 3_600L ? seconds % 60L == 0L ? NeuralManagerTexts.MINUTES.with(seconds / 60L)
                : NeuralManagerTexts.MINUTES_SECONDS.with(seconds / 60L, seconds % 60L)
                : NeuralManagerTexts.HOURS_MINUTES.with(seconds / 3_600L, seconds % 3_600L / 60L);
        return PagePen.say(words);
    }

    /** How long ago a conversation was answered, or that it is being answered now, or waits. */
    static String when(final HeldRow row) {
        if (row.waits()) {
            return PagePen.say(NeuralManagerTexts.TALK_WAITING);
        }
        if (row.ticks() == 0L) {
            return PagePen.say(NeuralManagerTexts.ANSWERING);
        }
        final long minutes = row.ticks() / TICKS / 60L;
        return PagePen.say(minutes < 1L ? NeuralManagerTexts.JUST_NOW.text() : minutes == 1L
                ? NeuralManagerTexts.A_MINUTE_AGO.text() : minutes < 120L ? NeuralManagerTexts.MINUTES_AGO.with(minutes)
                : NeuralManagerTexts.HOURS_AGO.with(minutes / 60L));
    }

    private static String figure(final double value, final int places) {
        final Locale locale = UnitFormatter.forCurrentLocale().locale();
        final String words = String.format(locale, "%." + places + "f", value);
        // A whole number is said whole: "16 GB", not "16.0 GB"; two places are kept, as a shelf's label does.
        return places == 1 && words.endsWith("0") ? String.format(locale, "%.0f", value) : words;
    }

    private static int hsl(final double turn, final double rich, final double light) {
        final double chroma = (1.0 - Math.abs(2.0 * light - 1.0)) * rich;
        final double other = chroma * (1.0 - Math.abs(turn % 2.0 - 1.0));
        final double base = light - chroma / 2.0;
        final double r = turn < 1.0 || turn >= 5.0 ? chroma : turn < 2.0 || turn >= 4.0 ? other : 0.0;
        final double g = turn >= 1.0 && turn < 3.0 ? chroma : turn < 4.0 ? other : 0.0;
        final double b = turn >= 3.0 && turn < 5.0 ? chroma : turn >= 2.0 ? other : 0.0;
        return 0xFF << 24 | (int) Math.round((r + base) * 255.0) << 16 | (int) Math.round((g + base) * 255.0) << 8
                | (int) Math.round((b + base) * 255.0);
    }
}
