/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import dev.jstech.computers.gui.MonitorGlass;
import dev.jstech.core.gui.layout.GuiLayout;

/**
 * Pure layout of the start screens the systems with a picture of their own come up behind: Quince's welcome box, its
 * Platinum window with the extensions along the foot, its panel in Pulp, its login windows, Droidix's word, the banner
 * of OpenWindows, a player's desktop's card and Frames 12's mark and sign-in. Every place is in the glass's own
 * pixels, and a window's insides are from its top left corner.
 */
public final class StartScreenLayout {

    public static final int WIDTH = MonitorGlass.WIDTH;
    public static final int HEIGHT = MonitorGlass.HEIGHT;

    /** The Quince System's welcome: a box a little over the middle, the Russet drawn at its left, the words beside. */
    public static final int WELCOME_W = 230;
    public static final int WELCOME_H = 90;
    public static final int WELCOME_X = (WIDTH - WELCOME_W) / 2;
    public static final int WELCOME_Y = (HEIGHT - WELCOME_H) / 2 - 10;
    public static final int RUSSET_X = 20;
    public static final int RUSSET_Y = 12;
    public static final int RUSSET_W = 45;
    public static final int RUSSET_H = 65;
    public static final int WELCOME_TEXT_X = 86;
    public static final int WELCOME_TEXT_Y = 41;
    public static final int WELCOME_TEXT_W = 132;

    /** Quince OS 9's window: the well with the two faces and the name, the line under it and its bar. */
    public static final int PLATINUM_W = 230;
    public static final int PLATINUM_H = 146;
    public static final int PLATINUM_X = (WIDTH - PLATINUM_W) / 2;
    public static final int PLATINUM_Y = 38;
    public static final int WELL = 7;
    public static final int WELL_BOTTOM = 106;
    public static final int FACES = 60;
    public static final int FACES_X = 45;
    public static final int FACES_Y = 26;
    public static final int NAME_X = 120;
    public static final int NAME_Y = 33;
    public static final int NAME_STEP = 21;
    public static final int VERSION_Y = 75;
    public static final int STATUS_Y = 112;
    public static final int BAR_X = 45;
    public static final int BAR_Y = 126;
    public static final int BAR_W = 140;
    public static final int BAR_H = 9;

    /** The extensions, one beside another along the foot of the screen, as they come in. */
    public static final int EXTENSIONS = 14;
    public static final int EXTENSION_X = 8;
    public static final int EXTENSION_Y = HEIGHT - 24;
    public static final int EXTENSION = 16;
    public static final int EXTENSION_STEP = 26;

    /** Quince OS X's panel in Pulp: the letter, the name, the gel bar and what is starting. */
    public static final int PULP_W = 210;
    public static final int PULP_H = 165;
    public static final int PULP_X = (WIDTH - PULP_W) / 2;
    public static final int PULP_Y = 42;
    /** The air round the panel's picture, which holds its shadow. */
    public static final int PULP_AIR = 16;
    public static final int LETTER_W = 58;
    public static final int LETTER_H = 63;
    public static final int LETTER_Y = 22;
    public static final int PULP_NAME_Y = 100;
    public static final int PULP_NAME_H = 12;
    public static final int GEL_X = 45;
    public static final int GEL_Y = 126;
    public static final int GEL_W = 120;
    public static final int GEL_H = 7;
    public static final int PULP_WORDS_Y = 143;

    /** The login window of the flat Quince OS X and of quinceOS: the account's picture, its name, the spinner. */
    public static final int LOGIN_PICTURE = 56;
    public static final int LOGIN_PICTURE_Y = HEIGHT / 2 - 22 - LOGIN_PICTURE / 2;
    public static final int LOGIN_NAME_Y = HEIGHT / 2 + 15;
    public static final int LOGIN_SPINNER_Y = HEIGHT / 2 + 39;
    public static final int LOGIN_CLOCK_Y = 6;
    public static final int LOGIN_CLOCK_RIGHT = 8;

    /** quinceOS 30's: the day and the hour large at the top, and the account in a strip of glass near the foot. */
    public static final int GLASS_DAY_Y = 29;
    public static final int GLASS_CLOCK_Y = 43;
    public static final int GLASS_CLOCK_SCALE = 5;
    public static final int STRIP_W = 140;
    public static final int STRIP_H = 40;
    public static final int STRIP_X = (WIDTH - STRIP_W) / 2;
    public static final int STRIP_Y = HEIGHT - 68;
    public static final int STRIP_PICTURE = 28;
    public static final int STRIP_PICTURE_X = 9;
    public static final int STRIP_NAME_X = 45;
    public static final int STRIP_NAME_Y = 10;
    public static final int STRIP_BAR_Y = 25;
    public static final int STRIP_BAR_W = 84;
    public static final int STRIP_BAR_H = 2;

    /** Droidix's: the droid, the word under it, and the house at the foot. */
    public static final int DROID_W = 48;
    public static final int DROID_H = 36;
    public static final int DROID_Y = HEIGHT / 2 - 25 - DROID_H / 2;
    public static final int WORD_W = 121;
    public static final int WORD_H = 28;
    public static final int WORD_Y = HEIGHT / 2 + 16;
    public static final int HOUSE_W = 61;
    public static final int HOUSE_H = 14;
    public static final int HOUSE_Y = HEIGHT - 28;
    public static final int POWERED_Y = HEIGHT - 24;

    /** ChromoOS's: the round mark, the name large under it, and the small word under that. */
    public static final int CHROMO_MARK = 42;
    public static final int CHROMO_MARK_Y = HEIGHT / 2 - 40;
    public static final int CHROMO_NAME_Y = HEIGHT / 2 + 10;
    public static final float CHROMO_NAME_SCALE = 1.5F;
    public static final int CHROMO_SMALL_Y = HEIGHT / 2 + 26;
    /** Its line of Verified Boot, where the name stands otherwise. */
    public static final int CHROMO_LINE_Y = HEIGHT / 2 + 22;
    /** Its sign-in: a white card, the player's face on a pale ground, the name, the machine and the bar under it. */
    public static final int CHROMO_CARD_W = 150;
    public static final int CHROMO_CARD_H = 108;
    public static final int CHROMO_CARD_X = (WIDTH - CHROMO_CARD_W) / 2;
    public static final int CHROMO_CARD_Y = 58;
    public static final int CHROMO_FACE = 32;
    public static final int CHROMO_FACE_EDGE = 3;
    public static final int CHROMO_FACE_Y = 14;
    public static final int CHROMO_WHO_Y = 56;
    public static final int CHROMO_MACHINE_Y = 68;
    public static final int CHROMO_SIGNING_Y = 82;
    public static final int CHROMO_BAR_Y = 94;
    public static final int CHROMO_BAR_W = 76;
    public static final int CHROMO_BAR_H = 2;

    /** OpenWindows' banner: Sun's mark, the name, the version and the copyright; and the busy pointer under it. */
    public static final int BANNER_W = 250;
    public static final int BANNER_H = 160;
    public static final int BANNER_X = (WIDTH - BANNER_W) / 2;
    public static final int BANNER_Y = (HEIGHT - BANNER_H) / 2;
    public static final int SUN_W = 141;
    public static final int SUN_H = 33;
    public static final int SUN_Y = 22;
    public static final int BANNER_NAME_Y = 73;
    public static final int BANNER_VERSION_Y = 96;
    public static final int BANNER_SMALL_Y = 122;
    public static final int BANNER_SMALL_STEP = 9;
    public static final int BUSY_X = WIDTH / 2 + 30;
    public static final int BUSY_Y = HEIGHT / 2 + 95;
    public static final int BUSY = 13;

    /** A player's desktop's card: the picture its menu wears, its name, its version and author, and the bar. */
    public static final int CARD_W = 170;
    public static final int CARD_H = 110;
    public static final int CARD_X = (WIDTH - CARD_W) / 2;
    public static final int CARD_Y = HEIGHT / 2 - 10 - CARD_H / 2;
    public static final int CARD_PICTURE = 42;
    public static final int CARD_PICTURE_Y = 9;
    public static final int CARD_NAME_Y = 59;
    public static final int CARD_LINE_Y = 79;
    public static final int CARD_BAR_X = 30;
    public static final int CARD_BAR_Y = 94;
    public static final int CARD_BAR_H = 2;

    /** Frames 12's mark, four panes a gap apart, the ring of dots under it, and its sign-in. */
    public static final int PANE = 21;
    public static final int PANE_GAP = 4;
    public static final int MARK_Y = HEIGHT / 2 - 43;
    public static final int MARK_RING_Y = HEIGHT / 2 + 36;
    public static final int MARK_LINE_Y = HEIGHT / 2 + 54;
    public static final int SIGN_PICTURE = 48;
    public static final int SIGN_PICTURE_Y = HEIGHT / 2 - 49;
    public static final int SIGN_NAME_Y = HEIGHT / 2 + 7;
    public static final int SIGN_WORD_Y = HEIGHT / 2 + 25;
    public static final int SIGN_RING_Y = HEIGHT / 2 + 48;

    private StartScreenLayout() {
    }

    /** The Quince System's welcome box, as wide as its words run. */
    public static GuiLayout welcome() {
        final GuiLayout l = new GuiLayout(WELCOME_W, WELCOME_H);
        l.box("russet", RUSSET_X, RUSSET_Y, RUSSET_W, RUSSET_H);
        l.textBox("words", WELCOME_TEXT_X, WELCOME_TEXT_Y, WELCOME_TEXT_W, 9);
        return l;
    }

    /** Quince OS 9's window, every part of it. */
    public static GuiLayout platinum() {
        final GuiLayout l = new GuiLayout(PLATINUM_W, PLATINUM_H);
        l.box("faces", FACES_X, FACES_Y, FACES, FACES);
        l.text("name", NAME_X, NAME_Y, 6, 2.0F);
        l.text("edition", NAME_X, NAME_Y + NAME_STEP, 4, 2.0F);
        l.text("version", NAME_X, VERSION_Y, 14, 0.75F);
        l.text("status", PLATINUM_W / 2 - 66, STATUS_Y, 22, 1.0F);
        l.box("bar", BAR_X, BAR_Y, BAR_W, BAR_H);
        return l;
    }

    /** The whole glass under Quince OS 9's start: its window and every extension it can show. */
    public static GuiLayout platinumScreen() {
        final GuiLayout l = new GuiLayout(WIDTH, HEIGHT);
        l.box("window", PLATINUM_X, PLATINUM_Y, PLATINUM_W, PLATINUM_H);
        for (int n = 0; n < EXTENSIONS; n++) {
            l.box("extension" + n, EXTENSION_X + n * EXTENSION_STEP, EXTENSION_Y, EXTENSION, EXTENSION);
        }
        return l;
    }

    /** Quince OS X's panel. */
    public static GuiLayout pulp() {
        final GuiLayout l = new GuiLayout(PULP_W, PULP_H);
        l.box("letter", (PULP_W - LETTER_W) / 2, LETTER_Y, LETTER_W, LETTER_H);
        l.box("name", 33, PULP_NAME_Y, 143, PULP_NAME_H);
        l.box("gel", GEL_X, GEL_Y, GEL_W, GEL_H);
        l.text("words", 12, PULP_WORDS_Y, 40, 0.75F);
        return l;
    }

    /** The login window, and quinceOS 30's, with a host's name as long as one may be read whole. */
    public static GuiLayout login() {
        final GuiLayout l = new GuiLayout(WIDTH, HEIGHT);
        l.box("picture", (WIDTH - LOGIN_PICTURE) / 2, LOGIN_PICTURE_Y, LOGIN_PICTURE, LOGIN_PICTURE);
        l.text("name", WIDTH / 2 - 90, LOGIN_NAME_Y, 30, 1.0F);
        l.box("spinner", WIDTH / 2 - 8, LOGIN_SPINNER_Y - 8, 16, 16);
        l.text("clock", WIDTH - LOGIN_CLOCK_RIGHT - 36, LOGIN_CLOCK_Y, 8, 0.75F);
        return l;
    }

    /** quinceOS 30's login, the strip as one box. */
    public static GuiLayout glassLogin() {
        final GuiLayout l = new GuiLayout(WIDTH, HEIGHT);
        l.text("day", WIDTH / 2 - 30, GLASS_DAY_Y, 10, 1.0F);
        l.textBox("clock", WIDTH / 2 - 70, GLASS_CLOCK_Y, 140, 9 * GLASS_CLOCK_SCALE);
        l.box("strip", STRIP_X, STRIP_Y, STRIP_W, STRIP_H);
        return l;
    }

    /** The inside of quinceOS 30's strip. */
    public static GuiLayout strip() {
        final GuiLayout l = new GuiLayout(STRIP_W, STRIP_H);
        l.box("picture", STRIP_PICTURE_X, (STRIP_H - STRIP_PICTURE) / 2, STRIP_PICTURE, STRIP_PICTURE);
        l.textBox("name", STRIP_NAME_X, STRIP_NAME_Y, STRIP_BAR_W, 9);
        l.box("bar", STRIP_NAME_X, STRIP_BAR_Y, STRIP_BAR_W, STRIP_BAR_H);
        return l;
    }

    /** Droidix's start. */
    public static GuiLayout droidix() {
        final GuiLayout l = new GuiLayout(WIDTH, HEIGHT);
        l.box("droid", (WIDTH - DROID_W) / 2, DROID_Y, DROID_W, DROID_H);
        l.box("word", (WIDTH - WORD_W) / 2, WORD_Y, WORD_W, WORD_H);
        l.box("house", WIDTH / 2, HOUSE_Y, HOUSE_W, HOUSE_H);
        l.text("powered", WIDTH / 2 - 60, POWERED_Y, 12, 0.75F);
        return l;
    }

    /** ChromoOS's start. */
    public static GuiLayout chromo() {
        final GuiLayout l = new GuiLayout(WIDTH, HEIGHT);
        l.box("mark", (WIDTH - CHROMO_MARK) / 2, CHROMO_MARK_Y, CHROMO_MARK, CHROMO_MARK);
        l.box("name", WIDTH / 2 - 27, CHROMO_NAME_Y, 54, 14);
        l.box("small", WIDTH / 2 - 6, CHROMO_SMALL_Y, 12, 9);
        return l;
    }

    /** ChromoOS putting its own files right: the mark and the one line under it. */
    public static GuiLayout chromoRepair() {
        final GuiLayout l = new GuiLayout(WIDTH, HEIGHT);
        l.box("mark", (WIDTH - CHROMO_MARK) / 2, CHROMO_MARK_Y, CHROMO_MARK, CHROMO_MARK);
        l.textBox("line", 20, CHROMO_LINE_Y, WIDTH - 40, 9);
        return l;
    }

    /** The inside of ChromoOS's sign-in card. */
    public static GuiLayout chromoSignIn() {
        final GuiLayout l = new GuiLayout(CHROMO_CARD_W, CHROMO_CARD_H);
        l.box("face", (CHROMO_CARD_W - CHROMO_FACE) / 2 - CHROMO_FACE_EDGE, CHROMO_FACE_Y - CHROMO_FACE_EDGE,
                CHROMO_FACE + 2 * CHROMO_FACE_EDGE, CHROMO_FACE + 2 * CHROMO_FACE_EDGE);
        l.textBox("who", 6, CHROMO_WHO_Y, CHROMO_CARD_W - 12, 9);
        l.textBox("machine", 6, CHROMO_MACHINE_Y, CHROMO_CARD_W - 12, 7);
        l.textBox("signing", 6, CHROMO_SIGNING_Y, CHROMO_CARD_W - 12, 7);
        l.box("bar", (CHROMO_CARD_W - CHROMO_BAR_W) / 2, CHROMO_BAR_Y, CHROMO_BAR_W, CHROMO_BAR_H);
        return l;
    }

    /** OpenWindows' banner. */
    public static GuiLayout banner() {
        final GuiLayout l = new GuiLayout(BANNER_W, BANNER_H);
        l.box("sun", (BANNER_W - SUN_W) / 2, SUN_Y, SUN_W, SUN_H);
        l.text("name", BANNER_W / 2 - 66, BANNER_NAME_Y, 11, 2.0F);
        l.text("version", BANNER_W / 2 - 42, BANNER_VERSION_Y, 14, 1.0F);
        l.text("copyright", 17, BANNER_SMALL_Y, 48, 0.75F);
        l.text("rights", 80, BANNER_SMALL_Y + BANNER_SMALL_STEP, 20, 0.75F);
        return l;
    }

    /** A player's desktop's card. */
    public static GuiLayout card() {
        final GuiLayout l = new GuiLayout(CARD_W, CARD_H);
        l.box("picture", (CARD_W - CARD_PICTURE) / 2, CARD_PICTURE_Y, CARD_PICTURE, CARD_PICTURE);
        l.textBox("name", 5, CARD_NAME_Y, CARD_W - 10, 18);
        l.textBox("line", 5, CARD_LINE_Y, CARD_W - 10, 7);
        l.box("bar", CARD_BAR_X, CARD_BAR_Y, CARD_W - 2 * CARD_BAR_X, CARD_BAR_H);
        return l;
    }

    /** Frames 12's mark and its ring. */
    public static GuiLayout frames12Mark() {
        final GuiLayout l = new GuiLayout(WIDTH, HEIGHT);
        final int side = 2 * PANE + PANE_GAP;
        l.box("mark", (WIDTH - side) / 2, MARK_Y, side, side);
        l.box("ring", WIDTH / 2 - 9, MARK_RING_Y - 9, 18, 18);
        l.text("line", WIDTH / 2 - 60, MARK_LINE_Y, 20, 1.0F);
        return l;
    }

    /** Frames 12's sign-in. */
    public static GuiLayout frames12SignIn() {
        final GuiLayout l = new GuiLayout(WIDTH, HEIGHT);
        l.box("picture", (WIDTH - SIGN_PICTURE) / 2, SIGN_PICTURE_Y, SIGN_PICTURE, SIGN_PICTURE);
        l.text("name", WIDTH / 2 - 135, SIGN_NAME_Y, 30, 1.5F);
        l.text("welcome", WIDTH / 2 - 30, SIGN_WORD_Y, 10, 1.0F);
        l.box("ring", WIDTH / 2 - 9, SIGN_RING_Y - 9, 18, 18);
        return l;
    }
}
