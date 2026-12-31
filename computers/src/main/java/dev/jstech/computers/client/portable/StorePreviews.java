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
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;

/**
 * The pictures on an app's page in a portable's store (computers/docs/design/wireless.md): what it looks like with
 * something in it, each drawn at the very size it is shown, so no letter is ever brought down with a larger screen.
 */
@PaletteHolder
@TextHolder
final class StorePreviews {

    /* The part of the wallet's two buttons the shorter word takes. */
    private static final float SEND_PART = 0.4F;
    private static final TextKey NOW_PLAYING = TextKey.of("jsc.mobile.preview.now_playing", "Now playing");
    private static final TextKey LIBRARY = TextKey.of("jsc.mobile.preview.library", "Library");
    private static final TextKey SEND = TextKey.of("jsc.mobile.preview.send", "Send");
    private static final TextKey RECEIVE = TextKey.of("jsc.mobile.preview.receive", "Receive");
    private static final TextKey POOL = TextKey.of("jsc.mobile.preview.pool", "Pool");
    private static final TextKey DIAMOND = TextKey.of("jsc.mobile.preview.diamond", "Diamond");
    private static final TextKey GOLD = TextKey.of("jsc.mobile.preview.gold", "Gold");
    private static final TextKey COPPER = TextKey.of("jsc.mobile.preview.copper", "Copper");
    private static final TextKey IRON = TextKey.of("jsc.mobile.preview.iron", "Iron");
    private static final TextKey REDSTONE = TextKey.of("jsc.mobile.preview.redstone", "Redstone");
    private static final TextKey COAL = TextKey.of("jsc.mobile.preview.coal", "Coal");
    private static final TextKey NEAR = TextKey.of("jsc.mobile.preview.near", "near");
    private static final TextKey FAR = TextKey.of("jsc.mobile.preview.far", "far");
    private static final TextKey SURVEY = TextKey.of("jsc.mobile.preview.survey", "Survey");
    private static final TextKey ROOMS = TextKey.of("jsc.mobile.preview.rooms", "Rooms");
    private static final TextKey MESSAGE = TextKey.of("jsc.mobile.preview.message", "Message");
    private static final TextKey CREW = TextKey.of("jsc.mobile.preview.crew", "Mine crew");
    private static final TextKey TRADING = TextKey.of("jsc.mobile.preview.trading", "Trading");
    private static final TextKey STATION = TextKey.of("jsc.mobile.preview.station", "Station");
    private static final TextKey FARM = TextKey.of("jsc.mobile.preview.farm", "Farm");
    private static final TextKey AT_THE_MINE = TextKey.of("jsc.mobile.preview.at_the_mine", "At the mine?");
    private static final TextKey ON_MY_WAY = TextKey.of("jsc.mobile.preview.on_my_way", "On my way");
    private static final TextKey BRING_RAILS = TextKey.of("jsc.mobile.preview.bring_rails", "Bring rails");
    private static final TextKey AND_COAL = TextKey.of("jsc.mobile.preview.and_coal", "64, and coal");
    private static final TextKey TAKING_THEM = TextKey.of("jsc.mobile.preview.taking_them", "Taking them");
    private static final TextKey SEE_YOU = TextKey.of("jsc.mobile.preview.see_you", "See you");
    private static final TextKey WHEAT_IS_IN = TextKey.of("jsc.mobile.preview.wheat_is_in", "Wheat is in");
    private static final TextKey TRAIN_LATE = TextKey.of("jsc.mobile.preview.train_late", "Train late");
    private static final TextKey CRAFTED = TextKey.of("jsc.mobile.preview.crafted", "Crafted");
    private static final TextKey RUNS_LOW = TextKey.of("jsc.mobile.preview.runs_low", "Runs low");
    private static final TextKey SHOPPING = TextKey.of("jsc.mobile.preview.shopping", "To the mine");
    private static final TextKey TORCHES = TextKey.of("jsc.mobile.preview.torches", "Torches, two stacks");
    private static final TextKey LADDER = TextKey.of("jsc.mobile.preview.ladder", "A ladder");
    private static final TextKey BREAD = TextKey.of("jsc.mobile.preview.bread", "Bread");
    private static final TextKey DOG = TextKey.of("jsc.mobile.preview.dog", "Not the dog");
    private static final TextKey PLAINS = TextKey.of("jsc.mobile.preview.plains", "Plains");
    private static final TextKey CLEAR = TextKey.of("jsc.mobile.preview.clear", "Clear");
    private static final TextKey RAIN = TextKey.of("jsc.mobile.preview.rain", "Rain");
    private static final TextKey STORM = TextKey.of("jsc.mobile.preview.storm", "Storm");
    private static final TextKey DAY = TextKey.of("jsc.mobile.preview.day", "Day %s");
    private static final TextKey ALARM = TextKey.of("jsc.mobile.preview.alarm", "Wake up");
    private static final TextKey WELCOME = TextKey.of("jsc.mobile.preview.welcome", "Welcome");
    private static final TextKey YOU = TextKey.of("jsc.mobile.preview.you", "You");

    /** What the pictures are drawn in, as the approved ones were. */
    private static final Palette<Colours> COLOURS = Palettes.declare(JsComputers.MODID, "mobile/store_previews",
            new Colours(0xFFFFFFFF, 0xFF000000, 0xFF1C1F24, 0xFF8A90A0, 0xFFD8DCE4, 0xFF5A321C, 0xFF141014, 0xFF17131A,
                    0xFFFFB870, 0xFFD8B8A0, 0xFF6A5650, 0xFFFF9A2A, 0xFF0C0D10, 0xFF34373F, 0xFFA89AA4, 0xFFC05A3A,
                    0xFF8A3AC0, 0xFF3A6AC0, 0xFF3AA08A, 0xFFC0A03A, 0xFFF4F5F8, 0xFF7A5028, 0xFF442812, 0xFFE8C898,
                    0xFF1A9A4A, 0xFFF2F4F9, 0xFFB8C2D4, 0xFFDFE5EE, 0xFF2AC4C0, 0xFFE0A020, 0xFFC86A3A, 0xFF8A94A4,
                    0xFFF0F1F4, 0xFFE6E7EC, 0xFF2A86F0, 0xFFC4C6CC, 0xFFFFF6E8, 0xFF5AA8E8, 0xFFB8DCF4, 0xFF5C6A80,
                    0xFF3A4450, 0xFF6AA84A, 0xFF8CC46A, 0xFF4A7AC0, 0xFFD8C48A));
    private static final float T = 1.0F;
    private static final float S = MobileCanvas.SMALL;
    private static final float N = MobileCanvas.NORMAL;

    private StorePreviews() {
    }

    /** The pictures of {@code app}, the first the one that says most; none for an app of a player's own. */
    static List<IPicture> of(final MobileApp app) {
        return switch (app) {
            case SOUNDFOUNDRY, MUSIC -> List.of(StorePreviews::play, StorePreviews::songs);
            case CRYPTO_WALLET -> List.of(StorePreviews::wallet, StorePreviews::code);
            case PROSPECTING -> List.of(StorePreviews::ore, StorePreviews::survey);
            case MESSENGER -> List.of(StorePreviews::chat, StorePreviews::rooms);
            case NETWORK -> List.of(StorePreviews::stock, StorePreviews::alerts);
            case ALERTS -> List.of(StorePreviews::alerts, StorePreviews::stock);
            case MAPS -> List.of((c, w, h) -> map(c, w, h, 1), (c, w, h) -> map(c, w, h, 2));
            case CAMERA, GALLERY -> List.of(StorePreviews::view, StorePreviews::album);
            case NOTES -> List.of(StorePreviews::note);
            case CLOCK -> List.of(StorePreviews::clock);
            case CALCULATOR -> List.of(StorePreviews::keys);
            case WEATHER -> List.of(StorePreviews::sky);
            case BROWSER -> List.of(StorePreviews::site);
            case FILES -> List.of(StorePreviews::files);
            case PLAYER, WIFI, SETTINGS -> List.of();
        };
    }

    /** A record, {@code r} across from its middle at {@code (cx, cy)}, its label in {@code label}. */
    static void vinyl(final MobileCanvas c, final float cx, final float cy, final float r, final int label) {
        final Colours k = COLOURS.get();
        c.disc(cx, cy, r, k.disc());
        c.ring(cx, cy, r * 0.86F, 0.5F, k.groove());
        c.ring(cx, cy, r * 0.7F, 0.5F, k.groove());
        c.ring(cx, cy, r * 0.55F, 0.5F, k.groove());
        c.disc(cx, cy, r * 0.36F, label);
        c.disc(cx, cy, Math.max(0.8F, r * 0.09F), k.disc());
    }

    private static void play(final MobileCanvas c, final float w, final float h) {
        final Colours k = COLOURS.get();
        c.gradient(0, 0, w, h, k.playTop(), k.playFoot());
        centred(c, say(NOW_PLAYING), w / 2, 3, k.peach(), T, w - 4);
        final float r = Math.min(w * 0.4F, h * 0.25F);
        vinyl(c, w / 2, 11 + r, r, k.orange());
        final float y = 11 + 2 * r + 4;
        centred(c, "Pigstep", w / 2, y, k.white(), S, w - 4);
        centred(c, "Lena Raine", w / 2, y + 8, k.sand(), T, w - 4);
        c.rect(5, y + 16, w - 10, 1, k.bar());
        c.rect(5, y + 16, (w - 10) * 0.42F, 1, k.orange());
        if (y + 30 <= h) {
            final float cy = Math.min(h - 8, y + 26);
            c.disc(w / 2, cy, 6, k.orange());
            c.rect(w / 2 - 2.5F, cy - 3, 1.5F, 6, k.night());
            c.rect(w / 2 + 1, cy - 3, 1.5F, 6, k.night());
            c.glyph(MobileGlyphs.PREVIOUS, w / 2 - 15, cy - 2.5F, k.sand(), 1);
            c.glyph(MobileGlyphs.NEXT, w / 2 + 11, cy - 2.5F, k.sand(), 1);
        }
    }

    private static void songs(final MobileCanvas c, final float w, final float h) {
        final Colours k = COLOURS.get();
        c.rect(0, 0, w, h, k.night());
        left(c, say(LIBRARY), 4, 3, k.white(), S, w - 8);
        final int[] covers = {k.brick(), k.violet(), k.cobalt(), k.jade(), k.straw()};
        final String[][] songs = {{"Sweden", "C418"}, {"Pigstep", "Lena Raine"}, {"11", "C418"},
            {"Otherside", "Lena Raine"}, {"Cat", "C418"}, {"Wet Hands", "C418"}, {"Relic", "Aaron Cherof"}};
        for (int n = 0; n < songs.length && 14 + n * 13 + 11 <= h; n++) {
            final float y = 14 + n * 13;
            c.rect(4, y, 10, 10, covers[n % covers.length]);
            c.disc(9, y + 5, 4, k.disc());
            c.disc(9, y + 5, 1.5F, k.peach());
            left(c, songs[n][0], 17, y, k.white(), T, w - 19);
            left(c, songs[n][1], 17, y + 5.5F, k.mauve(), T, w - 19);
        }
    }

    private static void wallet(final MobileCanvas c, final float w, final float h) {
        final Colours k = COLOURS.get();
        c.rect(0, 0, w, h, k.paper());
        c.gradient(0, 0, w, 25, k.leatherTop(), k.leatherFoot());
        centred(c, "Teracoin", w / 2, 3, k.cream(), T, w - 4);
        centred(c, "12.4471", w / 2, 10, k.white(), N, w - 6);
        final TextKey[] buttons = {SEND, RECEIVE};
        // The longer word has the wider button.
        final float send = (w - 9) * SEND_PART;
        final float[] wide = {send, w - 9 - send};
        for (int n = 0; n < buttons.length; n++) {
            final float x = 3 + n * (send + 3);
            c.rounded(x, 28, wide[n], 9, 1, k.white(), k.rule());
            centred(c, say(buttons[n]), x + wide[n] / 2, 30, k.leatherFoot(), T, wide[n] - 1);
        }
        final String[][] moves = {{say(POOL), "+0.042"}, {"Kai", "-1.200"}, {"Alex", "+3.000"}, {say(POOL), "+0.039"},
            {"Coldkey", "-5.000"}};
        for (int n = 0; n < moves.length && 41 + n * 9 + 6 <= h; n++) {
            final float y = 41 + n * 9;
            left(c, moves[n][0], 4, y, k.ink(), T, w / 2);
            c.text(moves[n][1], w - 4, y, moves[n][1].charAt(0) == '+' ? k.good() : k.ink(), T, Align.RIGHT, false);
            c.rect(4, y + 6.5F, w - 8, 0.5F, k.rule());
        }
    }

    /* A wallet's address as the square of blocks another phone reads. */
    private static void code(final MobileCanvas c, final float w, final float h) {
        final Colours k = COLOURS.get();
        c.rect(0, 0, w, h, k.paper());
        centred(c, say(RECEIVE), w / 2, 3, k.ink(), S, w - 4);
        final int across = 13;
        final float size = (float) Math.floor(Math.min(w - 12, h - 28) * 2 / across) / 2;
        final float x0 = (w - across * size) / 2;
        final float y0 = 14;
        c.rect(x0 - 2, y0 - 2, across * size + 4, across * size + 4, k.white());
        for (int j = 0; j < across; j++) {
            for (int i = 0; i < across; i++) {
                // Three of its corners are the squares it is found by: a ring with nothing round it.
                final int cx = Math.min(i, across - 1 - i);
                final int cy = Math.min(j, across - 1 - j);
                final boolean corner = cx < 4 && cy < 4 && !(i > across / 2 && j > across / 2);
                final boolean ring = cx < 3 && cy < 3 && (cx != 1 || cy != 1);
                if (corner ? ring : (i * 7 + j * 5 + i * j) % 3 == 0) {
                    c.rect(x0 + i * size, y0 + j * size, size, size, k.ink());
                }
            }
        }
        centred(c, "TQm4kZ...9dRw", w / 2, y0 + across * size + 5, k.dim(), T, w - 4);
    }

    private static void ore(final MobileCanvas c, final float w, final float h) {
        final Colours k = COLOURS.get();
        c.rect(0, 0, w, h, k.mist());
        centred(c, MobileParts.name(MobileApp.PROSPECTING), w / 2, 3, k.ink(), T, w - 4);
        final float r = Math.min(w * 0.42F, h * 0.27F);
        final float cx = w / 2;
        final float cy = 11 + r;
        c.disc(cx, cy, r, k.white());
        c.ring(cx, cy, r, 0.5F, k.ringEdge());
        c.ring(cx, cy, r * 0.6F, 0.5F, k.ringSoft());
        c.text("N", cx, cy - r + 1.5F, k.dim(), T, Align.CENTRE, false);
        c.text("S", cx, cy + r - 6.5F, k.dim(), T, Align.CENTRE, false);
        c.text("E", cx + r - 3.5F, cy - 2.5F, k.dim(), T, Align.CENTRE, false);
        c.text("W", cx - r + 4, cy - 2.5F, k.dim(), T, Align.CENTRE, false);
        vein(c, cx, cy, r * 0.76F, -50, k.teal());
        vein(c, cx, cy, r * 0.5F, 24, k.amber());
        vein(c, cx, cy, r * 0.7F, 155, k.copper());
        c.disc(cx, cy, 1.6F, k.ink());
        final TextKey[] names = {DIAMOND, GOLD, COPPER};
        final int[] inks = {k.teal(), k.amber(), k.copper()};
        for (int n = 0; n < names.length; n++) {
            final float y = 11 + 2 * r + 4 + n * 9;
            if (y + 7 > h) {
                return;
            }
            c.rect(3, y, w - 6, 8, k.white());
            c.disc(6.5F, y + 4, 1.8F, inks[n]);
            left(c, say(names[n]), 10, y + 1.7F, k.ink(), T, w - 30);
            c.text(say(n < 2 ? NEAR : FAR), w - 5, y + 1.7F, k.dim(), T, Align.RIGHT, false);
        }
    }

    private static void vein(final MobileCanvas c, final float cx, final float cy, final float r, final double degrees,
                             final int ink) {
        c.disc(cx + (float) Math.cos(Math.toRadians(degrees)) * r, cy + (float) Math.sin(Math.toRadians(degrees)) * r,
                2.4F, ink);
    }

    private static void survey(final MobileCanvas c, final float w, final float h) {
        final Colours k = COLOURS.get();
        c.rect(0, 0, w, h, k.mist());
        left(c, say(SURVEY), 4, 3, k.ink(), T, w - 8);
        final int across = 8;
        final float q = (w - 8) / across;
        final int rows = Math.max(1, Math.min(7, (int) ((h - 44) / q)));
        for (int j = 0; j < rows; j++) {
            for (int i = 0; i < across; i++) {
                final int v = (i * 7 + j * 5 + i * j) % 11;
                final int at = v == 4 ? k.teal() : v == 5 ? k.amber() : v == 9 ? k.copper()
                        : v % 2 == 0 ? k.ringEdge() : k.ringSoft();
                c.rect(4 + i * q, 11 + j * q, q - 0.5F, q - 0.5F, at);
            }
        }
        final TextKey[] names = {DIAMOND, GOLD, COPPER, IRON};
        final float[] shares = {0.24F, 0.5F, 0.84F, 0.7F};
        final int[] inks = {k.teal(), k.amber(), k.copper(), k.steel()};
        float widest = 0;
        for (final TextKey name : names) {
            widest = Math.max(widest, Math.min(w / 2, c.width(say(name), T)));
        }
        for (int n = 0; n < names.length; n++) {
            final float y = 11 + rows * q + 3 + n * 8;
            if (y + 6 > h) {
                return;
            }
            final float x = 4 + widest + 2;
            left(c, say(names[n]), 4, y, k.ink(), T, widest);
            c.rect(x, y + 1, w - 4 - x, 3, k.ringSoft());
            c.rect(x, y + 1, (w - 4 - x) * shares[n], 3, inks[n]);
        }
    }

    private static void chat(final MobileCanvas c, final float w, final float h) {
        final Colours k = COLOURS.get();
        c.rect(0, 0, w, h, k.white());
        c.rect(0, 0, w, 11, k.head());
        c.rect(0, 11, w, 0.5F, k.field());
        centred(c, say(CREW), w / 2, 3, k.black(), T, w - 4);
        final TextKey[] said = {AT_THE_MINE, ON_MY_WAY, BRING_RAILS, AND_COAL, TAKING_THEM, SEE_YOU};
        final boolean[] mine = {false, true, false, false, true, true};
        float y = 14;
        for (int n = 0; n < said.length && y + 9 <= h - 11; n++) {
            final String words = c.fit(say(said[n]), w - 14, T);
            final float wide = c.width(words, T) + 6;
            final float x = mine[n] ? w - 3 - wide : 3;
            c.rounded(x, y, wide, 9, 3, mine[n] ? k.blue() : k.bubble(), null);
            c.text(words, x + 3, y + 2.2F, mine[n] ? k.white() : k.black(), T);
            y += 11;
        }
        c.rounded(3, h - 10, w - 6, 8, 3, k.white(), k.field());
        left(c, say(MESSAGE), 7, h - 8.2F, k.dim(), T, w - 14);
    }

    private static void rooms(final MobileCanvas c, final float w, final float h) {
        final Colours k = COLOURS.get();
        c.rect(0, 0, w, h, k.white());
        left(c, say(ROOMS), 4, 3, k.black(), S, w - 8);
        final String[][] rows = {{say(CREW), say(SEE_YOU)}, {"Kai", say(ON_MY_WAY)}, {say(TRADING), say(AND_COAL)},
            {say(STATION), say(TRAIN_LATE)}, {say(FARM), say(WHEAT_IS_IN)}};
        final int[] faces = {k.copper(), k.jade(), k.violet(), k.cobalt(), k.straw()};
        for (int n = 0; n < rows.length && 14 + n * 14 + 12 <= h; n++) {
            final float y = 14 + n * 14;
            c.disc(9, y + 6, 5, faces[n]);
            c.text(rows[n][0].substring(0, 1), 9, y + 3.5F, k.white(), T, Align.CENTRE, false);
            left(c, rows[n][0], 17, y + 0.5F, k.black(), T, w - 19);
            left(c, rows[n][1], 17, y + 6.5F, k.dim(), T, w - 19);
            c.rect(17, y + 12.5F, w - 17, 0.5F, k.rule());
        }
    }

    private static void stock(final MobileCanvas c, final float w, final float h) {
        final Colours k = COLOURS.get();
        c.rect(0, 0, w, h, k.white());
        c.rect(0, 0, w, 11, k.jade());
        left(c, MobileParts.name(MobileApp.NETWORK), 4, 3, k.white(), T, w - 8);
        final TextKey[] names = {IRON, REDSTONE, COAL, GOLD, COPPER, DIAMOND};
        final String[] counts = {"12.4k", "8,210", "6,048", "1,204", "980", "61"};
        final int[] inks = {k.steel(), k.brick(), k.night(), k.amber(), k.copper(), k.teal()};
        for (int n = 0; n < names.length && 14 + n * 10 + 8 <= h; n++) {
            final float y = 14 + n * 10;
            c.rect(4, y, 6, 6, inks[n]);
            left(c, say(names[n]), 13, y + 0.5F, k.ink(), T, w - 34);
            c.text(counts[n], w - 4, y + 0.5F, k.dim(), T, Align.RIGHT, false);
            c.rect(4, y + 8, w - 8, 0.5F, k.rule());
        }
    }

    private static void alerts(final MobileCanvas c, final float w, final float h) {
        final Colours k = COLOURS.get();
        c.rect(0, 0, w, h, k.mist());
        c.rect(0, 0, w, 11, k.amber());
        left(c, MobileParts.name(MobileApp.ALERTS), 4, 3, k.white(), T, w - 8);
        final TextKey[] titles = {CRAFTED, RUNS_LOW, CRAFTED, RUNS_LOW};
        final TextKey[] of = {IRON, COAL, GOLD, REDSTONE};
        for (int n = 0; n < titles.length && 14 + n * 17 + 15 <= h; n++) {
            final float y = 14 + n * 17;
            c.rounded(3, y, w - 6, 15, 2, k.white(), null);
            c.disc(9, y + 7.5F, 3, n % 2 == 0 ? k.good() : k.brick());
            left(c, say(titles[n]), 15, y + 2, k.ink(), T, w - 20);
            left(c, say(of[n]), 15, y + 8, k.dim(), T, w - 20);
        }
    }

    private static void map(final MobileCanvas c, final float w, final float h, final int near) {
        final Colours k = COLOURS.get();
        final float q = 4 * near;
        for (int j = 0; j * q < h; j++) {
            for (int i = 0; i * q < w; i++) {
                final double at = Math.sin(i * 0.9 / near + 1) + Math.cos(j * 0.7 / near) * 0.9;
                final int land = at > 0.9 ? k.water() : at > 0.55 ? k.sandBank()
                        : (i * 3 + j * 5) % 4 == 0 ? k.meadow() : k.grass();
                c.rect(i * q, j * q, Math.min(q, w - i * q), Math.min(q, h - j * q), land);
            }
        }
        c.ring(w * 0.6F, h * 0.4F, 15 * near, 0.5F, k.white());
        c.disc(w * 0.6F, h * 0.4F, 2, k.jade());
        c.disc(w / 2, h * 0.52F, 3, k.white());
        c.disc(w / 2, h * 0.52F, 2, k.blue());
        c.rounded(3, h - 13, w - 6, 10, 2, k.white(), null);
        left(c, say(YOU), 6, h - 10, k.ink(), T, w - 12);
    }

    private static void view(final MobileCanvas c, final float w, final float h) {
        final Colours k = COLOURS.get();
        scene(c, 0, 8, w, h - 24, 0);
        c.rect(0, 0, w, 8, k.black());
        c.rect(0, h - 16, w, 16, k.black());
        for (int n = 1; n < 3; n++) {
            c.rect(w * n / 3, 8, 0.5F, h - 24, k.field());
            c.rect(0, 8 + (h - 24) * n / 3, w, 0.5F, k.field());
        }
        c.disc(w / 2, h - 8, 5.5F, k.white());
        c.ring(w / 2, h - 8, 4.5F, 0.5F, k.black());
    }

    private static void album(final MobileCanvas c, final float w, final float h) {
        final Colours k = COLOURS.get();
        c.rect(0, 0, w, h, k.white());
        left(c, MobileParts.name(MobileApp.GALLERY), 4, 3, k.ink(), S, w - 8);
        final float cell = (w - 2) / 3;
        for (int n = 0; 13 + n / 3 * (cell + 1) + cell <= h; n++) {
            scene(c, n % 3 * (cell + 1), 13 + n / 3 * (cell + 1), cell, cell, n);
        }
    }

    /* A small picture of the land: its sky, its hills and, on some, its sun or its tree. */
    private static void scene(final MobileCanvas c, final float x, final float y, final float w, final float h,
                              final int which) {
        final Colours k = COLOURS.get();
        final boolean night = which % 4 == 3;
        c.rect(x, y, w, h, night ? k.storm() : which % 3 == 1 ? k.peach() : k.skyFoot());
        c.rect(x + w * (0.6F - which % 3 * 0.2F), y + h * 0.16F, h * 0.14F, h * 0.14F, night ? k.white() : k.straw());
        final int steps = 6;
        for (int n = 0; n < steps; n++) {
            final float top = h * (0.55F + 0.12F * (float) Math.sin(n * 1.7 + which));
            c.rect(x + n * w / steps, y + top, w / steps, h - top, n % 2 == 0 ? k.grass() : k.meadow());
        }
        if (which % 2 == 0) {
            c.rect(x + w * 0.3F, y + h * 0.42F, w * 0.05F, h * 0.24F, k.leatherTop());
            c.rect(x + w * 0.2F, y + h * 0.26F, w * 0.25F, h * 0.2F, k.jade());
        }
    }

    private static void note(final MobileCanvas c, final float w, final float h) {
        final Colours k = COLOURS.get();
        c.rect(0, 0, w, h, k.notes());
        c.rect(0, 0, w, 11, k.straw());
        left(c, say(SHOPPING), 4, 3, k.black(), T, w - 8);
        final TextKey[] lines = {TORCHES, LADDER, BREAD, DOG};
        float y = 15;
        for (final TextKey line : lines) {
            for (final String part : c.wrap(say(line), w - 10, T)) {
                if (y + 7 > h) {
                    return;
                }
                c.text(part, 5, y, k.ink(), T);
                c.rect(3, y + 6.5F, w - 6, 0.5F, k.sandBank());
                y += 8;
            }
        }
    }

    private static void clock(final MobileCanvas c, final float w, final float h) {
        final Colours k = COLOURS.get();
        c.rect(0, 0, w, h, k.white());
        final float r = Math.min(w * 0.38F, h * 0.26F);
        final float cy = 8 + r;
        c.disc(w / 2, cy, r, k.night());
        for (int n = 0; n < 12; n++) {
            final double at = n * Math.PI / 6;
            c.disc(w / 2 + (float) Math.sin(at) * r * 0.84F, cy - (float) Math.cos(at) * r * 0.84F, 0.7F, k.white());
        }
        c.line(w / 2, cy, w / 2 + r * 0.44F, cy - r * 0.2F, 1.5F, k.white());
        c.line(w / 2, cy, w / 2 - r * 0.18F, cy - r * 0.66F, 1, k.orange());
        final String[] times = {"06:00", "12:30", "18:00"};
        for (int n = 0; n < times.length; n++) {
            final float y = 14 + 2 * r + n * 13;
            if (y + 11 > h) {
                return;
            }
            c.text(times[n], 4, y, k.ink(), S);
            c.rounded(w - 15, y, 11, 6, 3, n == 1 ? k.rule() : k.good(), null);
            c.disc(n == 1 ? w - 12 : w - 7, y + 3, 2.5F, k.white());
            left(c, say(ALARM), 4 + c.width(times[n], S) + 3, y + 1, k.dim(), T, w - 38);
            c.rect(4, y + 10, w - 8, 0.5F, k.rule());
        }
    }

    private static void keys(final MobileCanvas c, final float w, final float h) {
        final Colours k = COLOURS.get();
        c.rect(0, 0, w, h, k.black());
        c.text("1,728", w - 4, 6, k.white(), N, Align.RIGHT, false);
        final String[] marks = {"7", "8", "9", "x", "4", "5", "6", "-", "1", "2", "3", "+", "0", ".", "C", "="};
        final float cell = Math.min((w - 6) / 4, (h - 22) / 4);
        final float x0 = (w - 4 * cell) / 2;
        for (int n = 0; n < marks.length; n++) {
            final float cx = x0 + (n % 4 + 0.5F) * cell;
            final float cy = h - 4 * cell - 2 + (n / 4 + 0.5F) * cell;
            c.disc(cx, cy, cell / 2 - 0.7F, n % 4 == 3 ? k.orange() : k.slate());
            c.text(marks[n], cx, cy - 2.5F, k.white(), T, Align.CENTRE, false);
        }
    }

    private static void sky(final MobileCanvas c, final float w, final float h) {
        final Colours k = COLOURS.get();
        c.gradient(0, 0, w, h, k.skyTop(), k.skyFoot());
        centred(c, say(PLAINS), w / 2, 4, k.white(), S, w - 4);
        centred(c, "21\u00b0", w / 2, 13, k.white(), MobileCanvas.BIG, w - 4);
        c.disc(w * 0.76F, 12, 5, k.straw());
        final TextKey[] days = {CLEAR, RAIN, STORM, CLEAR};
        final int[] marks = {k.straw(), k.water(), k.storm(), k.straw()};
        for (int n = 0; n < days.length; n++) {
            final float y = 36 + n * 11;
            if (y + 10 > h) {
                return;
            }
            c.rounded(3, y, w - 6, 9.5F, 2, k.white(), null);
            c.disc(8, y + 4.7F, 2.4F, marks[n]);
            left(c, MobileTexts.say(DAY.with(129 + n)), 13, y + 2.4F, k.ink(), T, w / 2 - 12);
            c.text(c.fit(say(days[n]), w / 2 - 6, T), w - 6, y + 2.4F, k.dim(), T, Align.RIGHT, false);
        }
    }

    private static void site(final MobileCanvas c, final float w, final float h) {
        final Colours k = COLOURS.get();
        c.rect(0, 0, w, h, k.white());
        c.rect(0, 0, w, 13, k.head());
        c.rounded(3, 2, w - 6, 9, 3, k.white(), null);
        left(c, "home.net", 7, 4, k.dim(), T, w - 14);
        c.rect(0, 13, w, 26, k.cobalt());
        centred(c, say(WELCOME), w / 2, 22, k.white(), S, w - 6);
        for (int n = 0; 44 + n * 7 + 4 <= h; n++) {
            c.rect(5, 44 + n * 7, (w - 10) * (n % 3 == 2 ? 0.55F : 0.95F), 2, n == 0 ? k.blue() : k.rule());
        }
    }

    private static void files(final MobileCanvas c, final float w, final float h) {
        final Colours k = COLOURS.get();
        c.rect(0, 0, w, h, k.white());
        c.rect(0, 0, w, 11, k.straw());
        left(c, MobileParts.name(MobileApp.FILES), 4, 3, k.black(), T, w - 8);
        final String[] names = {"OreDiary.apk", "Dash.apk", "Timer.apk", "Notes.txt", "Map.pix"};
        for (int n = 0; n < names.length && 14 + n * 12 + 10 <= h; n++) {
            final float y = 14 + n * 12;
            c.rect(4, y, 6, 8, n < 3 ? k.jade() : k.field());
            c.rect(7.5F, y, 2.5F, 2.5F, k.white());
            left(c, names[n], 13, y + 2, k.ink(), T, w - 16);
            c.rect(13, y + 10, w - 16, 0.5F, k.rule());
        }
    }

    private static void left(final MobileCanvas c, final String words, final float x, final float y, final int argb,
                             final float size, final float room) {
        c.text(c.fit(words, room, size), x, y, argb, size);
    }

    private static void centred(final MobileCanvas c, final String words, final float x, final float y, final int argb,
                                final float size, final float room) {
        final float used = c.width(words, size) <= room ? size : Math.max(T, size - 0.5F);
        c.text(c.fit(words, room, used), x, y, argb, used, Align.CENTRE, false);
    }

    private static String say(final TextKey key) {
        return MobileTexts.say(key);
    }

    /** One picture of an app, {@code w} by {@code h}, drawn from the canvas' own corner. */
    @FunctionalInterface
    interface IPicture {

        void draw(MobileCanvas c, float w, float h);
    }

    /** The pictures' colours, as the palette above names them. */
    private record Colours(int white, int black, int ink, int dim, int rule, int playTop, int playFoot, int night,
                           int peach, int sand, int bar, int orange, int disc, int groove, int mauve, int brick,
                           int violet, int cobalt, int jade, int straw, int paper, int leatherTop, int leatherFoot,
                           int cream, int good, int mist, int ringEdge, int ringSoft, int teal, int amber, int copper,
                           int steel, int head, int bubble, int blue, int field, int notes, int skyTop, int skyFoot,
                           int storm, int slate, int grass, int meadow, int water, int sandBank) {
    }
}
