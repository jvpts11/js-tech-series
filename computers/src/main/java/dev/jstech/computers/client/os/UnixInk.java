/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.gui.UnixTheme;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import org.jetbrains.annotations.Nullable;

/**
 * The colours GNOME, KDE Plasma and Cinnamon are drawn in from the Standard on
 * (computers/docs/design/operating-systems.md): each desktop's own face for the machine's age, its colours in the light
 * and in the dark, and the colour a distribution's theme or the player gives it. On the Exa the same parts are of dark
 * glass with a run of light. The palettes are {@code jsc:desktop/gnome*}, {@code plasma*} and {@code cinnamon*}, and
 * the themes' colours {@code jsc:desktop/unix_accents}.
 */
@PaletteHolder
final class UnixInk {

    private final Desk desk;
    private final Face face;
    private final UnixTheme theme;
    private final boolean dark;
    /** The colour picked over the theme's own, or 0. */
    private final int accent;
    /** The palette the colours were last mixed from, which a resource pack loaded since replaces. */
    private Colours from;
    private Colours colours;
    private SkinColours skin;
    private int runFrom;
    private int runTo;

    private static final Palette<Colours> GNOME_STANDARD = Palettes.declare(JsComputers.MODID,
            "desktop/gnome_standard", new Colours(0xFFF6F5F4, 0xFFE1DEDB, 0xFFFFFFFF, 0xFFEBE9E7, 0xFFFFFFFF,
                    0xFF2E3436, 0xFF7A7D7E, 0xFFCDC7C2, 0xFF3584E4, 0xFF3584E4, 0xFFFFFFFF, 0xFFC5DAF7, 0xFF000000,
                    0xFFFFFFFF, 0xFFF6F5F4, 0xFFE1DEDB, 0xFF2E3436, 0xFFF6F5F4));
    private static final Palette<Colours> GNOME_ADVANCED = Palettes.declare(JsComputers.MODID,
            "desktop/gnome_advanced", new Colours(0xFFFAFAFA, 0xFFFAFAFA, 0xFFFFFFFF, 0xFFEBEBED, 0xFFE4E4E8,
                    0xFF2E2E33, 0xFF6E6D72, 0xFFDCDCE0, 0xFF3584E4, 0xFFD8D8DC, 0xFF2E2E33, 0xFFD8D8DC, 0xFF000000,
                    0xFFFFFFFF, 0xFFFAFAFA, 0xFFFAFAFA, 0xFF2E2E33, 0xFFFAFAFA));
    private static final Palette<Colours> GNOME_DARK = Palettes.declare(JsComputers.MODID, "desktop/gnome_dark",
            new Colours(0xFF242428, 0xFF242428, 0xFF1D1D20, 0xFF2E2E33, 0xFF38383D, 0xFFFFFFFF, 0xFFA0A0A8, 0xFF3E3E44,
                    0xFF3584E4, 0xFF4A4A50, 0xFFFFFFFF, 0xFF4A4A50, 0xFF000000, 0xFFFFFFFF, 0xFF303036, 0xFF303036,
                    0xFFFFFFFF, 0xFF242428));
    private static final Palette<Colours> YARU = Palettes.declare(JsComputers.MODID, "desktop/gnome_ubuntu",
            new Colours(0xFFFAF9F8, 0xFFECE9E7, 0xFFFFFFFF, 0xFFF3F1F0, 0xFFFFFFFF, 0xFF2A2626, 0xFF6E6764, 0xFFD4CFCB,
                    0xFFE95420, 0xFFE4DFDC, 0xFF2A2626, 0xFFF8D3C4, 0xFF1D1D1D, 0xFFFFFFFF, 0xFF3B3B3B, 0xFF2C2C2C,
                    0xFFFFFFFF, 0xFFFAF9F8));
    private static final Palette<Colours> GNOME_EXA = Palettes.declare(JsComputers.MODID, "desktop/gnome_exa",
            new Colours(0xDC1A1A26, 0xDC1A1A26, 0x40000000, 0x0CFFFFFF, 0x14FFFFFF, 0xFFF4F4FB, 0xFFA0A0B8, 0xFF3C3C58,
                    0xFFA78BFF, 0x1EFFFFFF, 0xFFF4F4FB, 0x1EFFFFFF, 0xD805050C, 0xFFFFFFFF, 0xDC1A1A26, 0xDC1A1A26,
                    0xFFF4F4FB, 0xFF14141E));
    private static final Palette<Colours> PLASMA = Palettes.declare(JsComputers.MODID, "desktop/plasma",
            new Colours(0xFFEFF0F1, 0xFFDEE0E2, 0xFFFCFCFC, 0xFFFCFCFC, 0xFFFFFFFF, 0xFF232629, 0xFF6C797A, 0xFFC4C8CC,
                    0xFF3DAEE9, 0xFF3DAEE9, 0xFFFFFFFF, 0xFFBDE3F7, 0xFFEFF0F1, 0xFF232629, 0xFFE6E8E9, 0xFFDEE0E2,
                    0xFF232629, 0xFFEFF0F1));
    private static final Palette<Colours> PLASMA_DARK = Palettes.declare(JsComputers.MODID, "desktop/plasma_dark",
            new Colours(0xFF2A2E32, 0xFF31363B, 0xFF1B1E20, 0xFF202326, 0xFF31363B, 0xFFFCFCFC, 0xFFA1A9B1, 0xFF4D5359,
                    0xFF3DAEE9, 0xFF1D5A7A, 0xFFFFFFFF, 0xFF1D5A7A, 0xFF2A2E32, 0xFFFCFCFC, 0xFF3B4045, 0xFF31363B,
                    0xFFFCFCFC, 0xFF2A2E32));
    private static final Palette<Colours> OXYGEN = Palettes.declare(JsComputers.MODID, "desktop/plasma_oxygen",
            new Colours(0xFFDCDAD9, 0xFFB9B6B4, 0xFFFFFFFF, 0xFFECEAE9, 0xFFFFFFFF, 0xFF1F1C1B, 0xFF66615E, 0xFF9C9896,
                    0xFF3D9FE0, 0xFF3D9FE0, 0xFFFFFFFF, 0xFFBCDCF3, 0xFF1E2632, 0xFFEEF4FA, 0xFFE6E4E3, 0xFFB9B6B4,
                    0xFF1F1C1B, 0xFFDCDAD9));
    private static final Palette<Colours> PLASMA_EXA = Palettes.declare(JsComputers.MODID, "desktop/plasma_exa",
            new Colours(0xDC0C1424, 0xDC0C1424, 0x48000000, 0x08FFFFFF, 0x12FFFFFF, 0xFFF2F8FD, 0xFF93A6BA, 0xFF28405E,
                    0xFF3DAEE9, 0x3C3DAEE9, 0xFFFFFFFF, 0x3C3DAEE9, 0xDC0A1120, 0xFFF2F8FD, 0xDC0C1424, 0xDC0C1424,
                    0xFFF2F8FD, 0xFF091019));
    private static final Palette<Colours> CINNAMON = Palettes.declare(JsComputers.MODID,
            "desktop/cinnamon_standard", new Colours(0xFFF6F6F6, 0xFFEBEBEB, 0xFFF6F6F6, 0xFFEBEBEB, 0xFFE6E6E6,
                    0xFF303030, 0xFF6A6A6A, 0xFFC8C8C8, 0xFF6E8062, 0xFF6E8062, 0xFFFFFFFF, 0xFFD6DCD2, 0xFF2F2F2F,
                    0xFFF0F0F0, 0xFF2F2F2F, 0xFF2F2F2F, 0xFFE8E8E8, 0xFFF6F6F6));
    private static final Palette<Colours> CINNAMON_DARK = Palettes.declare(JsComputers.MODID,
            "desktop/cinnamon_dark", new Colours(0xFF2F2F2F, 0xFF262626, 0xFF2A2A2A, 0xFF262626, 0xFF454545,
                    0xFFE8E8E8, 0xFFA8A8A8, 0xFF4A4A4A, 0xFF8A9A80, 0xFF4C5A44, 0xFFFFFFFF, 0xFF4C5A44, 0xFF222222,
                    0xFFF0F0F0, 0xFF222222, 0xFF222222, 0xFFE8E8E8, 0xFF2F2F2F));
    private static final Palette<Colours> CINNAMON_EXA = Palettes.declare(JsComputers.MODID, "desktop/cinnamon_exa",
            new Colours(0xE00E1A14, 0xE00E1A14, 0x40000000, 0x0AFFFFFF, 0x12FFFFFF, 0xFFF0F8F2, 0xFF92AA9C, 0xFF2A4A38,
                    0xFF8AD45A, 0x386AC850, 0xFFFFFFFF, 0x386AC850, 0xEC0A1410, 0xFFF0F8F2, 0xE00E1A14, 0xE00E1A14,
                    0xFFF0F8F2, 0xFF0B1510));
    /** The Exa's runs of light, each from its desktop's colour to the cyan the whole age ends in. */
    private static final Palette<Runs> RUNS = Palettes.declare(JsComputers.MODID, "desktop/unix_runs",
            new Runs(0xFFA78BFF, 0xFF3DAEE9, 0xFFA8E05A, 0xFF5EEAF4));
    /** The colour each distribution's theme gives a desktop, one for all three but where they differ. */
    private static final Palette<Accents> ACCENTS = Palettes.declare(JsComputers.MODID, "desktop/unix_accents",
            new Accents(0xFFE95420, 0xFFD70A53, 0xFF3584E4, 0xFF3DAEE9, 0xFF51A2DA, 0xFF6AA84A, 0xFF7EB8F4, 0xFF1793D1,
                    0xFF9B86D8, 0xFF6E56AF, 0xFF00B88A, 0xFFE0402C, 0xFFE0A81A, 0xFFE8862A));
    /** The colours a player picks from beside the theme's own, {@code jsc:desktop/unix_choices}. */
    private static final Palette<Choices> CHOICES = Palettes.declare(JsComputers.MODID, "desktop/unix_choices",
            new Choices(0xFF3584E4, 0xFF2190A4, 0xFF3A944A, 0xFFC88800, 0xFFED5B00, 0xFFE62D42, 0xFFD56199, 0xFF9141AC,
                    0xFF6F8396));

    private static final int BLACK = 0xFF << 24;
    private static final int WHITE = ~0;
    /* How far a theme's colour goes to white behind what is picked in the light, and to black in the dark. */
    private static final double PALE = 0.68;
    private static final double DEEP = 0.58;
    private static final int GLASS_CHOSEN = 0x3C;

    private UnixInk(final Desk desk, final Face face, final UnixTheme theme, final boolean dark, final int accent) {
        this.desk = desk;
        this.face = face;
        this.theme = theme;
        this.dark = dark || face == Face.EXA;
        this.accent = accent;
        this.mix();
    }

    /**
     * The ink of {@code desk} on hardware of {@code era}.
     *
     * @param theme  whose theme it wears, never {@link UnixTheme#SYSTEM}
     * @param dark   whether it is dark; the Exa's glass always is
     * @param accent the colour picked for what is marked, opaque, or 0 for the theme's own
     */
    static UnixInk of(final Desk desk, final Era era, final UnixTheme theme, final boolean dark, final int accent) {
        return new UnixInk(desk, Face.on(era), theme, dark, accent);
    }

    /** The desktop as its makers ship it. */
    static UnixInk plain(final Desk desk, final Era era) {
        return of(desk, era, UnixTheme.PLAIN, false, 0);
    }

    /** The colours to pick from, in their order. */
    static int[] choices() {
        final Choices c = CHOICES.get();
        return new int[] {c.blue(), c.teal(), c.green(), c.yellow(), c.orange(), c.red(), c.pink(), c.purple(),
                c.slate()};
    }

    /** The colour {@code theme} gives {@code desk}, or 0 for the desktop's own. */
    static int themed(final UnixTheme theme, final Desk desk) {
        final Accents a = ACCENTS.get();
        return switch (theme) {
            case SYSTEM, PLAIN, TWILIGHT, OXYGEN -> 0;
            case UBUNTU -> a.ubuntu();
            case DEBIAN -> a.debian();
            case FEDORA -> switch (desk) {
                case GNOME -> a.fedora();
                case PLASMA -> a.fedoraPlasma();
                case CINNAMON -> a.fedoraCinnamon();
            };
            case MINT -> a.mint();
            case NIXOS -> a.nixos();
            case ARCH -> a.arch();
            case GENTOO -> desk == Desk.PLASMA ? a.gentooPlasma() : a.gentoo();
            case CACHYOS -> a.cachyos();
            case FREEBSD -> a.freebsd();
            case OPENBSD -> a.openbsd();
            case SOLARIX -> a.solarix();
        };
    }

    Desk desk() {
        return this.desk;
    }

    Face face() {
        return this.face;
    }

    UnixTheme theme() {
        return this.theme;
    }

    boolean dark() {
        return this.dark;
    }

    Colours colours() {
        if (this.palette().get() != this.from) {
            this.mix();
        }
        return this.colours;
    }

    /** Whether its parts are of glass, with a run of light. */
    boolean glass() {
        return this.face == Face.EXA;
    }

    /** Whether it is Ubuntu's GNOME, the one distribution that changes the parts of a desktop too. */
    boolean ubuntu() {
        return this.desk == Desk.GNOME && this.theme == UnixTheme.UBUNTU;
    }

    /** The run of light {@code share} of the way along. */
    int lit(final double share) {
        return PagePen.mix(this.runFrom, this.runTo, Math.max(0.0, Math.min(1.0, share)));
    }

    /** What is written on something filled with the accent: white, or black where white would not be read. */
    int onAccent() {
        return onColour(this.colours().accent());
    }

    /** What is written on {@code colour}. */
    static int onColour(final int colour) {
        final int light = (colour >> 16 & 0xFF) * 30 + (colour >> 8 & 0xFF) * 59 + (colour & 0xFF) * 11;
        return light > 16_000 ? BLACK : WHITE;
    }

    /** The skin's ten colours, for the programs' own controls. */
    SkinColours skin() {
        this.colours();
        return this.skin;
    }

    /* The colours from the palette as it is now, with what the theme or the player marks things in. */
    private void mix() {
        this.from = this.palette().get();
        Colours own = this.from;
        if (this.theme == UnixTheme.TWILIGHT && !this.dark && this.desk == Desk.PLASMA) {
            // Breeze Twilight is Breeze with its panel in the dark.
            own = own.withBar(PLASMA_DARK.get().bar(), PLASMA_DARK.get().barInk());
        }
        final int given = this.accent != 0 ? this.accent : themed(this.theme, this.desk);
        final Colours c = given == 0 || given == own.accent() ? own : own.markedIn(given, this.dark, this.glass());
        this.colours = c;
        final Runs runs = RUNS.get();
        this.runFrom = given != 0 ? given : switch (this.desk) {
            case GNOME -> runs.gnome();
            case PLASMA -> runs.plasma();
            case CINNAMON -> runs.cinnamon();
        };
        this.runTo = runs.end();
        final int field = this.glass() ? PagePen.mix(c.solid(), BLACK, 0.3) : c.view();
        final int picked = this.glass() ? PagePen.mix(c.solid(), c.accent(), 0.3) : c.picked();
        this.skin = new SkinColours(c.headInk(), c.solid(), c.line(), c.accent(), c.ink(), c.dim(), field, picked,
                c.ink(), PagePen.mix(field, c.ink(), 0.08));
    }

    private Palette<Colours> palette() {
        return switch (this.desk) {
            case GNOME -> this.face == Face.EXA ? GNOME_EXA : this.dark ? GNOME_DARK
                    : this.face == Face.ADVANCED ? GNOME_ADVANCED
                    : this.theme == UnixTheme.UBUNTU ? YARU : GNOME_STANDARD;
            case PLASMA -> this.face == Face.EXA ? PLASMA_EXA : this.dark ? PLASMA_DARK
                    : this.theme == UnixTheme.OXYGEN ? OXYGEN : PLASMA;
            case CINNAMON -> this.face == Face.EXA ? CINNAMON_EXA : this.dark ? CINNAMON_DARK : CINNAMON;
        };
    }

    /** The three desktops, each by the desktop environment it is. */
    enum Desk {
        GNOME, PLASMA, CINNAMON
    }

    /** The face a desktop has by the machine's age. */
    enum Face {
        STANDARD, ADVANCED, EXA;

        static Face on(@Nullable final Era era) {
            if (era == null || era.isAtMost(HardwareEra.STANDARD)) {
                return STANDARD;
            }
            return era.isAtMost(HardwareEra.ADVANCED) ? ADVANCED : EXA;
        }
    }

    /**
     * One desktop's colours.
     *
     * @param win      a window's plate and its bars
     * @param win2     their shaded end
     * @param view     the ground of what a window shows
     * @param side     a window's list of places
     * @param card     a button, or what stands on a plate
     * @param ink      what is written
     * @param dim      the quieter words
     * @param line     a hairline
     * @param accent   what is on, and what is marked
     * @param chosen   the ground of the row chosen in a list of places
     * @param onChosen what is written on it
     * @param picked   the ground of a picked file, or of what is under the pointer
     * @param bar      the panel
     * @param barInk   what is written on it
     * @param head     a window's title bar
     * @param head2    its shaded end
     * @param headInk  what is written on it
     * @param solid    the opaque ground of a program's page
     */
    record Colours(int win, int win2, int view, int side, int card, int ink, int dim, int line, int accent, int chosen,
                   int onChosen, int picked, int bar, int barInk, int head, int head2, int headInk, int solid) {

        private Colours withBar(final int ground, final int ink) {
            return new Colours(this.win, this.win2, this.view, this.side, this.card, this.ink, this.dim, this.line,
                    this.accent, this.chosen, this.onChosen, this.picked, ground, ink, this.head, this.head2,
                    this.headInk, this.solid);
        }

        /* The same with another colour marking what is on and what is chosen. */
        private Colours markedIn(final int given, final boolean dark, final boolean glass) {
            final int soft = glass ? given & 0xFFFFFF | GLASS_CHOSEN << 24
                    : PagePen.mix(given, dark ? BLACK : WHITE, dark ? DEEP : PALE);
            final int row = glass || dark ? soft : given;
            return new Colours(this.win, this.win2, this.view, this.side, this.card, this.ink, this.dim, this.line,
                    given, row, glass || dark ? WHITE : onColour(given), soft, this.bar, this.barInk, this.head,
                    this.head2, this.headInk, this.solid);
        }
    }

    /** The first colour of each desktop's run of light, and the one all three end in. */
    private record Runs(int gnome, int plasma, int cinnamon, int end) {
    }

    /** The distributions' colours. */
    private record Accents(int ubuntu, int debian, int fedora, int fedoraPlasma, int fedoraCinnamon, int mint,
                           int nixos, int arch, int gentoo, int gentooPlasma, int cachyos, int freebsd, int openbsd,
                           int solarix) {
    }

    /** The colours to pick from. */
    private record Choices(int blue, int teal, int green, int yellow, int orange, int red, int pink, int purple,
                           int slate) {
    }
}
