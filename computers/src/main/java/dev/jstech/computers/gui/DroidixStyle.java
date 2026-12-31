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
import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * What a PC with Droidix keeps of its look (computers/docs/design/interface.md): its theme, the colour of what is on,
 * the Night Light, whether its bar of tasks stays, and the widgets on its desk, each where it was left.
 *
 * <p>It is kept as one short line of text, {@code light;first;off;stay;clock@26@34,network@120@92}, and read back
 * forgivingly: whatever cannot be read is what a machine starts with, so nothing it was left with can stop its desktop
 * from being drawn.
 *
 * @param theme      dark, light, or dark while the sun is down
 * @param light      the colour of what is on
 * @param nightLight whether the screen turns warm, always or while the sun is down
 * @param barHides   whether the bar of tasks goes away while a window stands over its place
 * @param widgets    what stands on the desk and where, each kind once at most
 */
public record DroidixStyle(Theme theme, Light light, NightLight nightLight, boolean barHides, List<Widget> widgets) {

    /** The widgets a machine starts with, as they stand on a desk nobody touched. */
    public static final List<Widget> STARTING = List.of(new Widget(Kind.CLOCK, 26, 34),
            new Widget(Kind.WEATHER, 26, 92), new Widget(Kind.NETWORK, 120, 92), new Widget(Kind.CRAFT, 26, 158));
    /** What a machine starts with. */
    public static final DroidixStyle DEFAULT = new DroidixStyle(Theme.LIGHT, Light.FIRST, NightLight.OFF, false,
            STARTING);
    /** The longest a kept style can be written: the longest of each part and every widget at the far corner. */
    public static final int MOST_LETTERS = 128;

    private static final int MOST_PLACE = 4095;
    private static final int DAWN = 6;
    private static final int DUSK = 18;
    private static final String PARTS = ";";
    private static final String EACH = ",";
    private static final String AT = "@";
    private static final String HIDES = "hide";
    private static final String STAYS = "stay";
    private static final StableNames<Theme> THEMES = StableNames.of(Theme.class);
    private static final StableNames<Light> LIGHTS = StableNames.of(Light.class);
    private static final StableNames<NightLight> NIGHT_LIGHTS = StableNames.of(NightLight.class);
    private static final StableNames<Kind> KINDS = StableNames.of(Kind.class);

    public DroidixStyle {
        final List<Widget> once = new ArrayList<>();
        for (final Widget widget : widgets) {
            if (once.stream().noneMatch(other -> other.kind() == widget.kind())) {
                once.add(widget);
            }
        }
        widgets = List.copyOf(once);
    }

    /** A style read back from how it was kept; anything unreadable in it is what a machine starts with. */
    public static DroidixStyle parse(final String kept) {
        if (kept == null || kept.isBlank()) {
            return DEFAULT;
        }
        final String[] parts = kept.split(PARTS, -1);
        final List<Widget> widgets = new ArrayList<>();
        if (parts.length < 5) {
            widgets.addAll(STARTING);
        } else {
            for (final String one : parts[4].split(EACH, -1)) {
                final Widget widget = Widget.parse(one.trim());
                if (widget != null) {
                    widgets.add(widget);
                }
            }
        }
        return new DroidixStyle(THEMES.byName(part(parts, 0), DEFAULT.theme()),
                LIGHTS.byName(part(parts, 1), Light.FIRST), NIGHT_LIGHTS.byName(part(parts, 2), NightLight.OFF),
                HIDES.equals(part(parts, 3)), widgets);
    }

    /** Whether the sun is down at that hour of the world's day. */
    public static boolean sunDown(final int hour) {
        return hour < DAWN || hour >= DUSK;
    }

    /** The style as it is kept. */
    public String encoded() {
        final List<String> each = new ArrayList<>(this.widgets.size());
        for (final Widget widget : this.widgets) {
            each.add(widget.kind().serializedName() + AT + widget.x() + AT + widget.y());
        }
        return String.join(PARTS, this.theme.serializedName(), this.light.serializedName(),
                this.nightLight.serializedName(), this.barHides ? HIDES : STAYS, String.join(EACH, each));
    }

    /** Whether the system is dark at that hour of the world's day. */
    public boolean darkAt(final int hour) {
        return this.theme == Theme.DARK || this.theme == Theme.DUSK && sunDown(hour);
    }

    /** Whether the screen is warm at that hour of the world's day. */
    public boolean warmAt(final int hour) {
        return this.nightLight == NightLight.ON || this.nightLight == NightLight.DUSK && sunDown(hour);
    }

    /** The widget of that kind on the desk, or null while it is not there. */
    @Nullable
    public Widget widget(final Kind kind) {
        for (final Widget widget : this.widgets) {
            if (widget.kind() == kind) {
                return widget;
            }
        }
        return null;
    }

    public DroidixStyle withTheme(final Theme next) {
        return new DroidixStyle(next, this.light, this.nightLight, this.barHides, this.widgets);
    }

    public DroidixStyle withLight(final Light next) {
        return new DroidixStyle(this.theme, next, this.nightLight, this.barHides, this.widgets);
    }

    public DroidixStyle withNightLight(final NightLight next) {
        return new DroidixStyle(this.theme, this.light, next, this.barHides, this.widgets);
    }

    public DroidixStyle withBarHides(final boolean next) {
        return new DroidixStyle(this.theme, this.light, this.nightLight, next, this.widgets);
    }

    /** The same style with the widget of that kind standing there, brought to the desk when it was off it. */
    public DroidixStyle withWidget(final Kind kind, final int x, final int y) {
        final List<Widget> next = new ArrayList<>(this.widgets);
        next.removeIf(widget -> widget.kind() == kind);
        next.add(new Widget(kind, x, y));
        return new DroidixStyle(this.theme, this.light, this.nightLight, this.barHides, next);
    }

    /** The same style with the widget of that kind off the desk. */
    public DroidixStyle withoutWidget(final Kind kind) {
        final List<Widget> next = new ArrayList<>(this.widgets);
        next.removeIf(widget -> widget.kind() == kind);
        return new DroidixStyle(this.theme, this.light, this.nightLight, this.barHides, next);
    }

    private static String part(final String[] parts, final int index) {
        return index < parts.length ? parts[index].trim() : "";
    }

    /** The theme: dark always, light always, or dark from dusk to dawn. */
    public enum Theme implements IStableName {
        DARK("dark"),
        LIGHT("light"),
        DUSK("dusk");

        private final String serializedName;

        Theme(final String serializedName) {
            this.serializedName = serializedName;
        }

        @Override
        public String serializedName() {
            return this.serializedName;
        }
    }

    /** The colour of what is on and of what can be pressed: the system's own, one to pick, or the wallpaper's. */
    public enum Light implements IStableName {
        FIRST("first"),
        SEA("sea"),
        VIOLET("violet"),
        EMBER("ember"),
        SUN("sun"),
        ICE("ice"),
        WALLPAPER("wallpaper");

        private final String serializedName;

        Light(final String serializedName) {
            this.serializedName = serializedName;
        }

        @Override
        public String serializedName() {
            return this.serializedName;
        }
    }

    /** The Night Light: off, on, or on from dusk to dawn. */
    public enum NightLight implements IStableName {
        OFF("off"),
        ON("on"),
        DUSK("dusk");

        private final String serializedName;

        NightLight(final String serializedName) {
            this.serializedName = serializedName;
        }

        @Override
        public String serializedName() {
            return this.serializedName;
        }
    }

    /** What a widget shows: the hour, the weather, the network, what is being crafted, the hottest machine. */
    public enum Kind implements IStableName {
        CLOCK("clock"),
        WEATHER("weather"),
        NETWORK("network"),
        CRAFT("craft"),
        HEAT("heat");

        private final String serializedName;

        Kind(final String serializedName) {
            this.serializedName = serializedName;
        }

        @Override
        public String serializedName() {
            return this.serializedName;
        }
    }

    /**
     * A widget on the desk.
     *
     * @param kind what it shows
     * @param x    where its left is, in the desktop's pixels
     * @param y    where its top is
     */
    public record Widget(Kind kind, int x, int y) {

        public Widget {
            x = Math.max(0, Math.min(MOST_PLACE, x));
            y = Math.max(0, Math.min(MOST_PLACE, y));
        }

        @Nullable
        private static Widget parse(final String kept) {
            final String[] parts = kept.split(AT, -1);
            final Kind kind = parts.length == 3 ? KINDS.find(parts[0]) : null;
            if (kind == null) {
                return null;
            }
            try {
                return new Widget(kind, Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
            } catch (final NumberFormatException unreadable) {
                return null;
            }
        }
    }
}
