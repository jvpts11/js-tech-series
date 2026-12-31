/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui;

import dev.jstech.core.id.IStableName;
import dev.jstech.core.id.StableNames;
import java.util.Locale;

/**
 * What a machine keeps of the look of its GNOME, KDE Plasma or Cinnamon: the theme its windows wear, and the ones its
 * icons, its panel and its pointer wear where they were picked apart from it; whether it is light or dark, or as the
 * sun is; and the colour that marks what is chosen, where it is not the theme's.
 *
 * <p>It is kept as one short line, {@code ubuntu;dark;e95420;-;-;-;-}, and read back forgivingly: what cannot be read
 * is what the system came with, so nothing a machine was left with stops its desktop from being drawn.
 *
 * @param theme   whose theme its windows wear
 * @param tone    light, dark, as the theme comes, or by the sun
 * @param accent  the colour of what is chosen, as {@code 0xRRGGBB}, or {@link #NO_ACCENT} for the theme's own
 * @param icons   whose icons, or {@link UnixTheme#SYSTEM} for the theme's
 * @param panel   whose panel and menu, likewise
 * @param pointer whose pointer, likewise
 * @param warm    whether the Night Light is on
 */
public record UnixStyle(UnixTheme theme, Tone tone, int accent, UnixTheme icons, UnixTheme panel, UnixTheme pointer,
                        boolean warm) {

    /** The theme's own colour. */
    public static final int NO_ACCENT = -1;
    /** The longest it is written. */
    public static final int MOST_LETTERS = 80;
    /** As the system came. */
    public static final UnixStyle DEFAULT = new UnixStyle(UnixTheme.SYSTEM, Tone.THEME, NO_ACCENT, UnixTheme.SYSTEM,
            UnixTheme.SYSTEM, UnixTheme.SYSTEM, false);

    private static final String PARTS = ";";
    private static final String NONE = "-";
    private static final String WARM = "warm";
    private static final int COUNT = 7;
    private static final int HEX = 16;
    private static final int WHITE = 0xFFFFFF;
    /* The hours the sun is up, for a desktop that is light by day and dark by night. */
    private static final int DAWN = 6;
    private static final int DUSK = 18;

    public UnixStyle {
        accent = accent == NO_ACCENT ? NO_ACCENT : accent & WHITE;
    }

    /** A style read back from how it was kept. */
    public static UnixStyle parse(final String kept) {
        final String[] parts = kept == null ? new String[0] : kept.split(PARTS, -1);
        if (parts.length != COUNT) {
            return DEFAULT;
        }
        return new UnixStyle(UnixTheme.byName(parts[0]), Tone.byName(parts[1]), colourIn(parts[2]),
                UnixTheme.byName(parts[3]), UnixTheme.byName(parts[4]), UnixTheme.byName(parts[5]),
                parts[6].equals(WARM));
    }

    /** The style as it is kept. */
    public String encoded() {
        return String.join(PARTS, this.theme.serializedName(), this.tone.serializedName(),
                this.accent == NO_ACCENT ? NONE : String.format(Locale.ROOT, "%06x", this.accent),
                named(this.icons), named(this.panel), named(this.pointer), this.warm ? WARM : NONE);
    }

    /** Whether it is dark at {@code hour} of the world's day, on the system of that id's path. */
    public boolean darkAt(final int hour, final String systemPath) {
        return switch (this.tone) {
            case LIGHT -> false;
            case DARK -> true;
            case SUN -> hour < DAWN || hour >= DUSK;
            case THEME -> this.theme.on(systemPath).dark();
        };
    }

    public UnixStyle withTheme(final UnixTheme next) {
        return new UnixStyle(next, this.tone, this.accent, this.icons, this.panel, this.pointer, this.warm);
    }

    public UnixStyle withTone(final Tone next) {
        return new UnixStyle(this.theme, next, this.accent, this.icons, this.panel, this.pointer, this.warm);
    }

    public UnixStyle withAccent(final int next) {
        return new UnixStyle(this.theme, this.tone, next, this.icons, this.panel, this.pointer, this.warm);
    }

    public UnixStyle withIcons(final UnixTheme next) {
        return new UnixStyle(this.theme, this.tone, this.accent, next, this.panel, this.pointer, this.warm);
    }

    public UnixStyle withPanel(final UnixTheme next) {
        return new UnixStyle(this.theme, this.tone, this.accent, this.icons, next, this.pointer, this.warm);
    }

    public UnixStyle withPointer(final UnixTheme next) {
        return new UnixStyle(this.theme, this.tone, this.accent, this.icons, this.panel, next, this.warm);
    }

    public UnixStyle withWarm(final boolean next) {
        return new UnixStyle(this.theme, this.tone, this.accent, this.icons, this.panel, this.pointer, next);
    }

    private static String named(final UnixTheme theme) {
        return theme == UnixTheme.SYSTEM ? NONE : theme.serializedName();
    }

    private static int colourIn(final String part) {
        try {
            return part.equals(NONE) ? NO_ACCENT : Integer.parseInt(part, HEX);
        } catch (final NumberFormatException unreadable) {
            return NO_ACCENT;
        }
    }

    /** Whether a desktop is light or dark. */
    public enum Tone implements IStableName {
        /** As its theme comes. */
        THEME("theme"),
        LIGHT("light"),
        DARK("dark"),
        /** Light while the sun is up and dark after it. */
        SUN("sun");

        private final String serializedName;

        private static final StableNames<Tone> NAMES = StableNames.of(Tone.class);

        Tone(final String serializedName) {
            this.serializedName = serializedName;
        }

        static Tone byName(final String name) {
            return NAMES.byName(name, THEME);
        }

        @Override
        public String serializedName() {
            return this.serializedName;
        }
    }
}
