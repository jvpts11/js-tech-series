/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.gui.IconFit;
import dev.jstech.computers.portable.MobileApp;
import dev.jstech.computers.portable.MobileSystem;
import dev.jstech.computers.portable.PortableModel;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import net.minecraft.resources.ResourceLocation;

/**
 * The pictures the portables' systems are drawn with: the apps' icons in each family's look, each kept at the few
 * texels it is drawn of; the wallpapers, each device's face held up and its start picture, kept at twice the GUI's
 * pixels; Droidix's robot; and the small glyphs drawn mark by mark.
 */
@PaletteHolder
public final class MobileArt {

    /** The apps' own colours, which their icons are drawn in. */
    private static final Palette<Apps> APPS = Palettes.declare(JsComputers.MODID, "mobile/apps",
            new Apps(0xFF1FA595, 0xFFE8A020, 0xFFE0A020, 0xFF3A8EE6, 0xFF5C6370, 0xFFE0507A, 0xFF42A846,
                    0xFFA8703A, 0xFF2D7FE0, 0xFFF2B51C, 0xFFB35BD6, 0xFF3A3F48, 0xFF7A7F88, 0xFF3E8EDB));
    /** How large a wallpaper out of focus is, in its texels. */
    public static final int BLURRED_WIDTH = 16;
    public static final int BLURRED_HEIGHT = 28;
    /** Droidix's robot, on its start: twelve marks by nine. */
    public static final ResourceLocation DROID = gui("mobile/droid");
    public static final int DROID_WIDTH = 12;
    public static final int DROID_HEIGHT = 9;
    /** The Wi-Fi's arcs on a status bar, eleven pixels by six. */
    public static final String[] WIFI = {"..XXXXXXX..", ".X.......X.", "X..XXXXX..X", "..X.....X..", "....XXX....",
        ".....X....."};
    /** The padlock of Frames Pocket's locked Today. */
    public static final String[] PADLOCK = {"..XXXX..", ".X....X.", ".X....X.", "XXXXXXXX", "XXX..XXX", "XXX..XXX",
        "XXXXXXXX"};
    /** The arrow on qOS's slider. */
    public static final String[] SLIDER_ARROW = {"X...", "XX..", "XXX.", "XX..", "X..."};
    /** The disclosure arrow at the end of a qOS settings row. */
    public static final String[] CHEVRON = {"X..", ".X.", "..X", ".X.", "X.."};
    /** qOS's back arrow, at the left of a page's title. */
    public static final String[] BACK = {"..X", ".X.", "X..", ".X.", "..X"};
    /** qOS's tick by the time chosen in a list. */
    public static final String[] TICK = {".....X", "....X.", "X..X..", ".XX...", "..X..."};
    /** Frames Pocket's tick in a box, and the arrow of its drop-down list. */
    public static final String[] BOX_TICK = {"....X", "...X.", "X.X..", ".X..."};
    public static final String[] DROP = {"XXXXX", ".XXX.", "..X.."};
    /** The bolt over a battery charging. */
    public static final String[] BOLT = {"..XX", ".XX.", "XXXX", ".XX.", "XX.."};
    /** The dots of Droidix's app drawer. */
    public static final String[] DRAWER = {"X.X.X", ".....", "X.X.X", ".....", "X.X.X"};
    /** Droidix 2009's padlock on its unlock tab. */
    public static final String[] UNLOCK_TAB = {"..XXX..", ".X...X.", ".X...X.", "XXXXXXX", "XXXXXXX"};
    /** The torch on qOS 2017's lock. */
    public static final String[] TORCH = {".XX.", ".XX.", "XXXX", ".XX.", ".XX."};
    /** The camera on qOS 2017's lock: the camera icon's body. */
    public static final String[] CAMERA = {"....XXXX....", ".XXXXXXXXXX.", "XXXX....XXXX", "XXX..XX..XXX",
        "XXX.X..X.XXX", "XXX..XX..XXX", "XXXX....XXXX", ".XXXXXXXXXX."};
    /** The network app's glyph, twelve by twelve, drawn bare on Droidix's shade. */
    public static final String[] NETWORK_GLYPH = {".....XX.....", ".....XX.....", "......X.....", "......X.....",
        "...XXXXXX...", "...X....X...", "..XX....XX..", "..XX....XX..", "............", "............",
        "............", "............"};
    /** The alerts app's glyph. */
    public static final String[] ALERTS_GLYPH = {".....XX.....", "....XXXX....", "...XXXXXX...", "...XXXXXX...",
        "...XXXXXX...", "..XXXXXXXX..", "..XXXXXXXX..", ".XXXXXXXXXX.", "............", ".....XX.....",
        "............", "............"};
    /** The settings' glyph. */
    public static final String[] SETTINGS_GLYPH = {".....XX.....", "..X.XXXX.X..", "...XXXXXX...", "..XXX..XXX..",
        "XXXX....XXXX", "XXXX....XXXX", "..XXX..XXX..", "...XXXXXX...", "..X.XXXX.X..", ".....XX.....",
        "............", "............"};

    private MobileArt() {
    }

    /** The icon of {@code app} in {@code style}. */
    public static ResourceLocation icon(final IconStyle style, final MobileApp app) {
        return icon(style, glyph(app));
    }

    /** The icon called {@code name} (an app's glyph, settings, store, clock) in {@code style}. */
    public static ResourceLocation icon(final IconStyle style, final String name) {
        return gui("mobile/icon/" + style.folder() + "/" + name);
    }

    /** The name of the glyph {@code app}'s icon is drawn from. */
    public static String glyph(final MobileApp app) {
        return switch (app) {
            case NETWORK -> "network";
            case ALERTS -> "alerts";
            case CRYPTO_WALLET -> "wallet";
            case MESSENGER -> "messenger";
            case CAMERA -> "camera";
            case GALLERY -> "gallery";
            case MAPS -> "maps";
            case PROSPECTING -> "prospect";
            case BROWSER -> "browser";
            case NOTES -> "notes";
            case MUSIC -> "music";
            case SOUNDFOUNDRY -> "soundfoundry";
            case FILES -> "files";
            case CLOCK -> "clock";
            case CALCULATOR -> "calculator";
            case WEATHER -> "weather";
            // The Wi-Fi page is the system's own and has no icon of its own: it wears the network's.
            case WIFI -> "network";
            case SETTINGS -> "settings";
            // Which one it is says its own icon; one nobody knows any more is drawn grey.
            case PLAYER -> OwnIcons.glyph("");
        };
    }

    /** The colour {@code app} is known by: its icon's, where a system draws it as a disc or a bar. */
    public static int colour(final MobileApp app) {
        final Apps apps = APPS.get();
        return switch (app) {
            case NETWORK, WIFI -> apps.network();
            case ALERTS -> apps.alerts();
            case CRYPTO_WALLET -> apps.wallet();
            case MESSENGER -> apps.messenger();
            case CAMERA -> apps.camera();
            case GALLERY -> apps.gallery();
            case MAPS -> apps.maps();
            case PROSPECTING -> apps.prospecting();
            case BROWSER -> apps.browser();
            case NOTES -> apps.notes();
            case MUSIC, SOUNDFOUNDRY -> apps.music();
            case FILES -> apps.maps();
            case CLOCK -> apps.clock();
            case CALCULATOR, SETTINGS, PLAYER -> apps.settings();
            case WEATHER -> apps.weather();
        };
    }

    /** The wallpaper of a qOS or Droidix device, at its screen's size. */
    public static ResourceLocation wallpaper(final PortableModel model) {
        return gui("mobile/wallpaper/" + model.serializedName());
    }

    /** The same out of focus, small, its texels smoothed as it is drawn across the screen. */
    public static ResourceLocation blurredWallpaper(final PortableModel model) {
        return gui("mobile/wallpaper/blurred/" + model.serializedName());
    }

    /** The device's face held up, its screen cut out. */
    public static ResourceLocation face(final PortableModel model) {
        return gui("portable/" + model.serializedName());
    }

    /** What the device shows as it starts: its maker's mark, or its system's. */
    public static ResourceLocation start(final PortableModel model) {
        return gui("portable/start/" + model.serializedName());
    }

    private static ResourceLocation gui(final String path) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "textures/gui/" + path + ".png");
    }

    /** The apps' colours, as the palette above names them. */
    private record Apps(int network, int alerts, int wallet, int messenger, int camera, int gallery, int maps,
                        int prospecting, int browser, int notes, int music, int clock, int settings, int weather) {
    }

    /** The look of an app's icon: Frames Pocket's, each qOS's, each Droidix's. */
    public enum IconStyle {
        FRAMES_POCKET("fp", 16, false),
        QOS_2007("q_t", 22, true),
        QOS_2013("q_s", 22, true),
        QOS_2017("q_a", 22, true),
        DROIDIX_2009("d_t", 20, false),
        DROIDIX_2014("d_s", 20, false),
        DROIDIX_2019("d_a", 22, true);

        private final String folder;
        private final int size;
        private final boolean tile;

        /* How many texels a side a tile has, a drawing with none, and what shows of the latter. */
        private static final int TILE = 20;
        private static final int LOOSE = 16;
        private static final int LOOSE_SHOWS = 14;

        IconStyle(final String folder, final int size, final boolean tile) {
            this.folder = folder;
            this.size = size;
            this.tile = tile;
        }

        /** The look {@code system} draws its icons in. */
        public static IconStyle of(final MobileSystem system) {
            return switch (system.family()) {
                case FRAMES_POCKET -> FRAMES_POCKET;
                case QOS -> system == MobileSystem.QOS_2007 ? QOS_2007
                        : system == MobileSystem.QOS_2013 ? QOS_2013 : QOS_2017;
                case DROIDIX -> system == MobileSystem.DROIDIX_2009 ? DROIDIX_2009
                        : system == MobileSystem.DROIDIX_2014 ? DROIDIX_2014 : DROIDIX_2019;
            };
        }

        public String folder() {
            return folder;
        }

        /** How wide and tall the place of one of its icons is, in GUI pixels. */
        public int size() {
            return size;
        }

        /** Draws the icon called {@code name} in a place {@code place} pixels square at {@code (x, y)}. */
        void draw(final MobileCanvas c, final String name, final float x, final float y, final float place) {
            final int texels = tile ? TILE : LOOSE;
            final float side = IconFit.side(place, texels, tile ? TILE : LOOSE_SHOWS);
            final float in = (place - side) / 2;
            c.picture(icon(this, name), texels, texels, x + in, y + in, side, side);
        }
    }
}
