/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.gui.CdeScheme;
import dev.jstech.computers.gui.CdeStyle;
import dev.jstech.computers.os.PanelStyle;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * Every wallpaper of this mod's own, in one table: the id a machine keeps its choice under, and the picture it is.
 * Those other mods bring stand beside them on the {@link WallpaperShelf}, where a wallpaper is looked for.
 *
 * <p>Each is a picture at {@code textures/gui/wallpaper/<id>.png}, made at the size of the monitor's glass so it is
 * drawn 1:1, and the thumbnail a player picks from is the same picture drawn small. A wallpaper that also has a
 * picture at {@code <id>_dark.png} hangs that one on a desktop set to its dark theme. A picture is changed by
 * replacing its file.
 *
 * <p>The id is what is written down with the machine, so it never changes. The order is the order the
 * Personalize page offers them in, each on the systems of the house it came with.
 */
public enum WallpaperStyle implements IWallpaper {

    /** Frames 95: the classic teal. */
    TEAL("win95", House.FRAMES),

    /** Frames XP: a green hill under a blue sky. */
    BLISS("winxp", House.FRAMES),

    /** Frames 7: a night blue banded with falling light, the waving flag glowing in its middle. */
    HARMONY("win7", House.FRAMES),

    /** Frames 10: a dark room with the window of four panes lit in it, its light falling out to the left. */
    HERO("win10", House.FRAMES),

    /** Frames 11: the blue bloom, with a dark picture for the dark theme. */
    BLOOM("win11", House.FRAMES),

    /** KDE Plasma's Breeze. */
    BREEZE("breeze", House.UNIX),

    /** GNOME's Adwaita. */
    ADWAITA("adwaita", House.UNIX),

    /** Cinnamon's Mint-Y. */
    MINT_Y("minty", House.UNIX),

    /** FreeBSD's own wallpaper for KDE Plasma: the Next wall of blocks in FreeBSD's reds, with the orb. */
    FREEBSD_PLASMA("freebsd_plasma", House.UNIX),

    /** FreeBSD's own wallpaper for GNOME: the dusk turned into a FreeBSD night, the orb rising as the sun. */
    FREEBSD_GNOME("freebsd_gnome", House.UNIX),

    /** FreeBSD's own wallpaper for Cinnamon: the folded sheets in FreeBSD's crimson, with the orb. */
    FREEBSD_CINNAMON("freebsd_cinnamon", House.UNIX),

    /** OpenBSD's one wallpaper, for every desktop it takes: the sea as blocks, with Puffy swimming in it. */
    OPENBSD_SEA("openbsd_sea", House.UNIX),

    /** The Quince System's desktop: its grey of black and white pixels, checked. */
    QUINCE_CHECKER("quince_system", House.QUINCE),

    /** Quince OS 9's: a deep blue, faintly textured. */
    QUINCE_BLUE("quince_os_9", House.QUINCE),

    /** Quince OS X's in Pulp: the deep blue with its soft bands of light. */
    QUINCE_PULP("quince_pulp", House.QUINCE),

    /** Quince OS X's from the Standard on: a sky over mountains at dusk, in flat bands. */
    QUINCE_RIDGE("quince_flat", House.QUINCE),

    /** quinceOS's: soft hills in its own colours. */
    QUINCE_HILLS("quinceos", House.QUINCE),

    /** Frames 12's, the Exa's: navy into teal, wide circles lit one over another. */
    EXA("exa", House.FRAMES),

    /** Droidix's on the PC: hills one behind another at the end of an afternoon, and under the moon for the dark one. */
    DROIDIX("droidix", House.DROIDIX),

    /** ChromoOS's on the Standard: green hills one behind another under a clear morning. */
    CHROMO_STANDARD("chromo_standard", House.CHROMO),

    /** ChromoOS's on the Advanced: the same hills at dawn, rose into violet. */
    CHROMO_ADVANCED("chromo_advanced", House.CHROMO),

    /** ChromoOS's on the Exa: the hills at night, navy one behind another. */
    CHROMO_EXA("chromo_exa", House.CHROMO),

    /** quinceOS 30's: violet into rose, wide soft hills one over another behind the glass. */
    QUINCE_GLASS("quinceos_30", House.QUINCE),

    /** OpenWindows': a slate blue dotted in a staggered grid, the backdrop OPEN LOOK came up on. */
    OPEN_LOOK("openwindows", House.UNIX),

    /** Solarix's up to the Transition, Sun's Java desktop's: a sun of blocks going down over a violet sea. */
    SOLARIX_SUN("solarix_sun", House.UNIX),

    /** Prophet Solarix's, from 11: a red sun over a lake of lava, under a roof of netherrack. */
    SOLARIX_PROPHET("solarix_prophet", House.UNIX),

    /** CTWM's root on NetBSD: a steel blue woven with a darker checker. */
    CTWM("ctwm", House.UNIX),

    /** CachyOS's: its arrows of speed in green blocks. */
    CACHYOS("cachyos", House.UNIX),

    /** Ubuntu's: an axolotl of blocks over an aubergine evening. */
    UBUNTU("ubuntu", House.UNIX),

    /** Debian's: its swirl in red blocks over a deep teal. */
    DEBIAN("debian", House.UNIX),

    /** Fedora's: spires of blue blocks over the snow. */
    FEDORA("fedora", House.UNIX),

    /** NixOS's: a snowflake of blue blocks over a frozen shore. */
    NIXOS("nixos", House.UNIX),

    /** Arch's: its peak in blue blocks. */
    ARCH("arch", House.UNIX),

    /** Gentoo's: the curve of its mark in violet blocks. */
    GENTOO("gentoo", House.UNIX),

    /** NetBSD's: its orange flag on a grassy hill. */
    NETBSD("netbsd", House.UNIX),

    /** GNOME's on the Exa: an aurora over dark blocks. */
    GNOME_EXA("gnome_exa", House.UNIX),

    /** KDE Plasma's on the Exa: arcs of light over a blue floor. */
    PLASMA_EXA("plasma_exa", House.UNIX),

    /** Cinnamon's on the Exa: a leaf of green light over dark blocks. */
    CINNAMON_EXA("cinnamon_exa", House.UNIX),

    /** Frames Server 2003's: the plain blue of a computer nobody sits at. */
    SERVER_2003("server_2003", House.FRAMES),

    /** Frames Server 2008's: slow waves of light in a deep teal. */
    SERVER_2008("server_2008", House.FRAMES),

    /**
     * CDE's backdrop: no picture to hang, only a pattern in two colours of its palette. It is CDE's own and
     * no other desktop offers it.
     */
    MOTIF("cde", House.NOBODY);

    private final String id;
    private final House house;

    WallpaperStyle(final String id, final House house) {
        this.id = id;
        this.house = house;
    }

    @Override
    public String id() {
        return this.id;
    }

    @Override
    public boolean offered() {
        return this.house != House.NOBODY;
    }

    /** A system comes with its own house's pictures and nobody else's; a desktop a player wrote may hang any. */
    @Override
    public boolean offered(final PanelStyle desktop) {
        return this.offered() && (desktop == PanelStyle.PLAYER || this.house == House.of(desktop));
    }

    @Override
    public ResourceLocation picture(final boolean dark) {
        return WallpaperShelf.picture(JsComputers.MODID, this.id, dark);
    }

    @Override
    public void paint(final GuiGraphics g, final int w, final int h, final boolean dark) {
        if (this == MOTIF) {
            MotifChrome.backdrop(g, w, h, CdeScheme.DEFAULT.colours(), CdeStyle.DEFAULT.backdrop(0));
        } else {
            IWallpaper.super.paint(g, w, h, dark);
        }
    }

    @Override
    public void swatch(final GuiGraphics g, final int x, final int y, final int w, final int h) {
        if (this == MOTIF) {
            g.pose().pushPose();
            g.pose().translate(x, y, 0);
            paint(g, w, h, false);
            g.pose().popPose();
        } else {
            IWallpaper.super.swatch(g, x, y, w, h);
        }
    }

    /** Who makes the systems a wallpaper comes with. The free ones share theirs, as their packages do. */
    private enum House {
        FRAMES,
        UNIX,
        QUINCE,
        DROIDIX,
        CHROMO,
        NOBODY;

        private static House of(final PanelStyle desktop) {
            return switch (desktop) {
                case FRAMES_95, FRAMES_XP, FRAMES_7, FRAMES_10, FRAMES_11 -> FRAMES;
                case QUINCE_CLASSIC, QUINCE_X -> QUINCE;
                case DROIDIX -> DROIDIX;
                case CHROMO -> CHROMO;
                case KDE, GNOME, CINNAMON, CDE, OPEN_LOOK, CTWM, PLAYER -> UNIX;
            };
        }
    }
}
