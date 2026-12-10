/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/**
 * The words of Kubiki, in its window and on a terminal: the toolbar, the line it waits on, the panel beside the well,
 * the end of a game and, at a terminal, the keys written on the glass.
 */
@TextHolder
final class KubikiTexts {

    static final TextKey NEW = TextKey.of("jsc.kubiki.new", "New");
    static final TextKey MUSIC = TextKey.of("jsc.kubiki.music", "Music");
    static final TextKey GHOST = TextKey.of("jsc.kubiki.ghost", "Shadow");
    /* The game's name in Cyrillic, over the well, where the original's home is remembered. */
    static final TextKey BANNER = TextKey.of("jsc.kubiki.banner", "КУБИКИ");
    static final TextKey START_HINT = TextKey.of("jsc.kubiki.start_hint", "Arrows to play");
    static final TextKey PAUSED = TextKey.of("jsc.kubiki.paused", "Paused");
    static final TextKey GAME_OVER = TextKey.of("jsc.kubiki.game_over", "Game over");
    static final TextKey AGAIN = TextKey.of("jsc.kubiki.again", "N for another");
    static final TextKey NEXT = TextKey.of("jsc.kubiki.next", "Next");
    static final TextKey SCORE = TextKey.of("jsc.kubiki.score", "Score");
    static final TextKey LINES = TextKey.of("jsc.kubiki.lines", "Lines");
    static final TextKey LEVEL = TextKey.of("jsc.kubiki.level", "Level");
    static final TextKey BEST = TextKey.of("jsc.kubiki.best", "Best");
    // The terminal's Kubiki, which has no buttons: its keys are written on the glass, within 80 columns.
    static final TextKey TTY_KEYS = TextKey.of("jsc.kubiki.tty_keys",
            "Arrows: move, turn   Space: drop   P: pause   M: music   N: new   Q: quit");

    private KubikiTexts() {
    }
}
