/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import java.util.List;
import net.minecraft.client.gui.GuiGraphics;

/**
 * The little pictures a file manager's command bar draws its commands with, as the Frames 11 one does instead of
 * words: scissors for Cut, two pages for Copy, a clipboard for Paste, and so on. Each is a few rows of pixels, drawn a
 * pixel at a time in the ink it is given.
 */
public enum CommandGlyphs {
    PLUS("..#..", "..#..", "#####", "..#..", "..#.."),
    CUT("#...#", ".#.#.", "..#..", "##.##", "##.##"),
    COPY("####.", "#..##", "#..##", "####.", ".####"),
    PASTE(".##..", "####.", "#..#.", "#.###", "###.#", "..###"),
    RENAME("#####", "#...#", "#####", "..#..", "..#.."),
    SHARE("...##", "..###", ".#.##", "#....", "#####"),
    DELETE("#####", ".###.", ".#.#.", ".#.#.", ".###."),
    SORT("#..#.", "##.#.", "#..#.", "#.###", "#..#."),
    VIEW("#.###", ".....", "#.###", ".....", "#.###"),
    FILTER("#####", ".###.", "..#..", "..#..", "..#.."),
    MORE("#.#.#"),
    PANE("#####", "#..##", "#..##", "#..##", "#####"),
    DOWN("#...#", "##.##", ".###."),
    BACK("..#..", ".##..", "#####", ".##..", "..#.."),
    FORWARD("..#..", "..##.", "#####", "..##.", "..#.."),
    UP("..#..", ".###.", "#####", "..#..", "..#.."),
    SEARCH(".##..", "#..#.", "#..#.", ".##..", "...##"),
    FOLDERS("##...", "#####", "#.#.#", "#####", "#####"),
    PROPERTIES("#####", "#...#", "#.#.#", "#...#", "#####"),
    GRID("##.##", "##.##", ".....", "##.##", "##.##"),
    REFRESH(".###.", "#...#", "#..##", "#...#", ".###."),
    EXPORT("..#..", "..#..", "#####", ".###.", "..#.."),
    SAVE("#####", "#...#", "#####", "#.#.#", "#####");

    private final List<String> rows;

    CommandGlyphs(final String... rows) {
        this.rows = List.of(rows);
    }

    /** How wide the picture is, in pixels. */
    public int width() {
        return rows.get(0).length();
    }

    /** How tall the picture is, in pixels. */
    public int height() {
        return rows.size();
    }

    /** Draws the picture with its top left at {@code (x, y)}. */
    public void draw(final GuiGraphics g, final int x, final int y, final int ink) {
        for (int row = 0; row < rows.size(); row++) {
            final String line = rows.get(row);
            for (int col = 0; col < line.length(); col++) {
                if (line.charAt(col) == '#') {
                    g.fill(x + col, y + row, x + col + 1, y + row + 1, ink);
                }
            }
        }
    }
}
