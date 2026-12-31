/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.gui.DroidixStyle;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import org.jetbrains.annotations.Nullable;

/**
 * What Droidix on the PC is drawn in: flat tones taken from its wallpaper, by day or by night, and the colour of what
 * is on, which the player picks or the wallpaper gives. The desktop being drawn says which, before anything of it is.
 */
@PaletteHolder
final class DroidixInk {

    /** The system by night, {@code jsc:desktop/droidix}, and by day. */
    private static final Palette<Colours> NIGHT = Palettes.declare(JsComputers.MODID, "desktop/droidix",
            new Colours(0xFF1B1B16, 0xFF23231D, 0xFF2F2F27, 0x1EFFFFFF, 0xFFE8E5D8, 0xFFA5A294, 0xFF45443A, 0xFFC3CC93,
                    0xFF2C3209, 0xFF434A21, 0xFFE2EAB9, 0xFF6A3A22, 0xFFFFDBC8, 0xFF274B57, 0xFFCFE9F3, 0xFFFF9B7A,
                    0xFFF0C466, 0xFF1F1F19, 0xFFECEEF4, 0x4A000000, 0xA014140F));
    private static final Palette<Colours> DAY = Palettes.declare(JsComputers.MODID, "desktop/droidix_day",
            new Colours(0xFFF7F5EC, 0xFFEEECDF, 0xFFE3E1D1, 0x14000000, 0xFF1D1C16, 0xFF67655A, 0xFFCFCCB9, 0xFF59612F,
                    0xFFFFFFFF, 0xFFDDE4B8, 0xFF2C3209, 0xFFF6D6C0, 0xFF5A2C12, 0xFFCFE3EA, 0xFF14404D, 0xFFB3401F,
                    0xFF8A5600, 0xFFF1EFE2, 0xFF34261C, 0x33000000, 0x96F1EFE2));
    /** The colours to pick from for what is on, {@code jsc:desktop/droidix_lights}. */
    private static final Palette<Lights> LIGHTS = Palettes.declare(JsComputers.MODID, "desktop/droidix_lights",
            new Lights(0xFF7FB6E6, 0xFFB9A2EE, 0xFFF2A08C, 0xFFE8C56A, 0xFFB9C6CC));
    /* How far a colour goes to the ground's for what is chosen, and to black by day. */
    private static final double DEEP = 0.62;
    private static final double PALE = 0.74;
    private static final double DIMMED = 0.52;
    private static final int BLACK = 0xFF << 24;
    private static final int WHITE = ~0;
    /* What is being drawn now; everything is drawn on one thread. */
    private static DroidixInk now;

    private final Colours colours;
    private final boolean dark;

    private DroidixInk(final boolean dark, final DroidixStyle.Light light,
                       @Nullable final WallpaperFrost.Frost frost) {
        this.dark = dark;
        final Colours own = dark ? NIGHT.get() : DAY.get();
        this.colours = light == DroidixStyle.Light.FIRST ? own : own.litBy(accentOf(light, frost, dark), dark);
    }

    /** Says that {@code desktop} is what is drawn from here on. */
    static void begin(final DesktopState desktop) {
        final DroidixStyle style = desktop.prefs().droidixStyle();
        now = new DroidixInk(desktop.prefs().droidixDark(), style.light(),
                style.light() == DroidixStyle.Light.WALLPAPER ? WallpaperFrost.of(desktop) : null);
    }

    /** Says that a machine with no desktop yet is what is drawn from here on: its installer. */
    static void beginNew() {
        now = new DroidixInk(DroidixStyle.DEFAULT.theme() == DroidixStyle.Theme.DARK, DroidixStyle.Light.FIRST, null);
    }

    /** What is drawn now: the desktop said last, or a machine's own look before any was. */
    static DroidixInk now() {
        if (now == null) {
            beginNew();
        }
        return now;
    }

    /** The colour of what is on under that choice, which the programs take for their accent. */
    static int accentOf(final DroidixStyle.Light light, @Nullable final WallpaperFrost.Frost frost,
                        final boolean dark) {
        final Lights l = LIGHTS.get();
        final int found = switch (light) {
            case FIRST -> 0;
            case SEA -> l.sea();
            case VIOLET -> l.violet();
            case EMBER -> l.ember();
            case SUN -> l.sun();
            case ICE -> l.ice();
            case WALLPAPER -> frost == null ? 0 : PagePen.mix(frost.from(), frost.to(), 0.5);
        };
        if (found == 0) {
            return (dark ? NIGHT : DAY).get().accent();
        }
        return dark ? found : PagePen.mix(found, BLACK, DIMMED);
    }

    Colours colours() {
        return this.colours;
    }

    boolean dark() {
        return this.dark;
    }

    /**
     * Droidix's colours.
     *
     * @param solid    the ground of a window, a pane and a page
     * @param card     a rail beside a page, and what stands on one
     * @param high     a well: a field, a tile that is off, what a meter has not filled
     * @param veil     what lies over anything the pointer is on
     * @param ink      what is written
     * @param dim      the quieter words
     * @param line     the edge of a pane
     * @param accent   what is on and what can be pressed
     * @param onAccent what is written on it
     * @param chosen   the ground of what is chosen, and of the network's card
     * @param onChosen what is written on it
     * @param clay     the ground of the crafting's card, and of what ends something
     * @param onClay   what is written on it
     * @param sky      the ground of the weather's card
     * @param onSky    what is written on it
     * @param bad      what is wrong
     * @param warn     what is nearly wrong
     * @param shelf    the ground of the bar of tasks
     * @param bar      what is written on the wallpaper
     * @param shadow   a pane's shadow
     * @param deep     what lies over the desk under every window together
     */
    record Colours(int solid, int card, int high, int veil, int ink, int dim, int line, int accent, int onAccent,
                   int chosen, int onChosen, int clay, int onClay, int sky, int onSky, int bad, int warn, int shelf,
                   int bar, int shadow, int deep) {

        /* The same with another colour for what is on, what is chosen and what is written on both. */
        private Colours litBy(final int light, final boolean dark) {
            final int ground = PagePen.mix(light, dark ? BLACK : WHITE, dark ? DEEP : PALE);
            return new Colours(this.solid, this.card, this.high, this.veil, this.ink, this.dim, this.line, light,
                    dark ? PagePen.mix(light, BLACK, 0.85) : WHITE, ground, PagePen.mix(light, dark ? WHITE : BLACK,
                    0.7), this.clay, this.onClay, this.sky, this.onSky, this.bad, this.warn, this.shelf, this.bar,
                    this.shadow, this.deep);
        }
    }

    /** The colours to pick from, as they are by night. */
    private record Lights(int sea, int violet, int ember, int sun, int ice) {
    }
}
