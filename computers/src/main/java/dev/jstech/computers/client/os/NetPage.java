/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.text.TextKey;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/** The places of the Network Manager, as its rail lists them, each with the little picture beside its name. */
enum NetPage {

    OVERVIEW("overview", Group.TOP, NetManagerTexts.OVERVIEW, "XXXX.XXXX", "X..X.X..X", "X..X.XXXX", "XXXX.....",
            ".....XXXX", "XXXX.X..X", "X..X.X..X", "XXXX.XXXX"),
    DEVICES("devices", Group.NETWORK, NetManagerTexts.DEVICES, "XXXXXXXXX", "X.......X", "X.......X", "X.......X",
            "XXXXXXXXX", "...XXX...", "..XXXXX.."),
    MAP("map", Group.NETWORK, NetManagerTexts.MAP, "...XXX...", "...XXX...", "....X....", ".XXXXXXX.", ".X..X..X.",
            "XXX.X.XXX", "XXXXXXXXX", "...XXX..."),
    OPERATIONS("processes", Group.WORK, NetManagerTexts.OPERATIONS, "X........", "XXX......", "XXXXX....", "XXXXXXX..",
            "XXXXX....", "XXX......", "X........"),
    SERVICES("services", Group.WORK, NetManagerTexts.SERVICES, "...XXX...", ".X.XXX.X.", ".XXXXXXX.", "XXX...XXX",
            "XXX...XXX", ".XXXXXXX.", ".X.XXX.X.", "...XXX..."),
    LOG("log", Group.WORK, NetManagerTexts.LOG, "X.XXXXXXX", ".........", "X.XXXXX..", ".........", "X.XXXXXXX",
            ".........", "X.XXXX..."),
    STATS("stats", Group.WORK, NetManagerTexts.STATS, "........X", "......X.X", "......X.X", "..X...X.X", "..X.X.X.X",
            "X.X.X.X.X", "X.X.X.X.X", "XXXXXXXXX"),
    ADDRESSING("addressing", Group.SETUP, NetManagerTexts.ADDRESSING, "..X...X..", "..X...X..", "XXXXXXXXX",
            "..X...X..", "..X...X..", "XXXXXXXXX", "..X...X..", "..X...X.."),
    WIRELESS("wireless", Group.SETUP, NetManagerTexts.WIRELESS, "..XXXXX..", ".X.....X.", "X..XXX..X", "..X...X..",
            "....X....", "...XXX...", "....X...."),
    HARDWARE("hardware", Group.SETUP, NetManagerTexts.HARDWARE, "..X.X.X..", ".XXXXXXX.", "XX.....XX", ".X.XXX.X.",
            "XX.XXX.XX", ".X.....X.", ".XXXXXXX.", "..X.X.X..");

    private final String id;
    private final Group group;
    private final TextKey title;
    private final String[] glyph;

    NetPage(final String id, final Group group, final TextKey title, final String... glyph) {
        this.id = id;
        this.group = group;
        this.title = title;
        this.glyph = glyph;
    }

    /** What a test and a saved window know it by. */
    String id() {
        return this.id;
    }

    Group group() {
        return this.group;
    }

    TextKey title() {
        return this.title;
    }

    String[] glyph() {
        return this.glyph;
    }

    /** The page known by {@code id}, or null for none. */
    @Nullable
    static NetPage byId(final String id) {
        for (final NetPage page : values()) {
            if (page.id.equals(id)) {
                return page;
            }
        }
        return null;
    }

    /** What the rail heads its places with: nothing over the first page, and Frames XP words of its own. */
    enum Group {

        TOP(null, NetManagerTexts.XP_NETWORK),
        NETWORK(NetManagerTexts.GROUP_NETWORK, NetManagerTexts.XP_NETWORK),
        WORK(NetManagerTexts.GROUP_WORK, NetManagerTexts.XP_WORK),
        SETUP(NetManagerTexts.GROUP_SETUP, NetManagerTexts.XP_SETUP);

        private final TextKey title;
        private final TextKey xpTitle;

        Group(@Nullable final TextKey title, final TextKey xpTitle) {
            this.title = title;
            this.xpTitle = xpTitle;
        }

        @Nullable
        TextKey title() {
            return this.title;
        }

        TextKey xpTitle() {
            return this.xpTitle;
        }

        List<NetPage> pages() {
            return List.of(NetPage.values()).stream().filter(page -> page.group == this).toList();
        }
    }
}
