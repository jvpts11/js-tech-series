/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.notebook;

import java.util.Objects;

/**
 * How a notebook's lid frames its screen held up, taken from the approved art: how wide the lid stands round the
 * glass, in the GUI's pixels, and the word printed under the glass, if any. Its colours are a palette of the client's,
 * which a resource pack may repaint.
 *
 * <p>Pure: no part of the game.
 *
 * @param side   the lid's width beside the glass, either side
 * @param top    its height over the glass
 * @param bottom its height under the glass, where the word is printed
 * @param mark   the maker's word under the glass, empty when it has none
 */
public record NotebookLook(int side, int top, int bottom, String mark) {

    public NotebookLook {
        Objects.requireNonNull(mark, "mark");
        if (side <= 0 || top <= 0 || bottom <= 0) {
            throw new IllegalArgumentException("a lid stands round its glass on every side");
        }
    }
}
