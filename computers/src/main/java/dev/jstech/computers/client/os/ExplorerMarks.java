/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.operation.payload.DiskFilesPayload;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import net.minecraft.client.gui.GuiGraphics;

/**
 * The pictures This PC draws its places with: a person's folders, each a folder with what it keeps on it (the desktop's
 * screen, the downloads' arrow, the music's note), and the drives, each the kind of drive it is. Drawn a few pixels at
 * a time, as the explorers of the time drew them small.
 */
@PaletteHolder
final class ExplorerMarks {

    /** {@code jsc:app/explorer_marks}: the marks' inks, then the drives' cases, faces and lights. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/explorer_marks",
            new Colours(0xFF2F78D6, 0xFF2E8B2E, 0xFF6A3FB5, 0xFFE8F2FF, 0xFF5D6670, 0xFFB9BEC6, 0xFFE3E6EA,
                    0xFF3C4148, 0xFF9C3FB0, 0xFF2F9E44, 0xFFE0A030));

    private ExplorerMarks() {
    }

    /** What a folder keeps, which its picture shows on it. */
    enum FolderMark {
        PLAIN, DESKTOP, DOCUMENTS, DOWNLOADS, MUSIC, PICTURES, VIDEOS, STORAGE;

        /** Draws a folder with this mark at {@code (x, y)}, at the explorer's icon size. */
        static void draw(final GuiGraphics g, final int x, final int y, final FolderMark mark,
                         final ExplorerHome.IconSet icons) {
            if (mark == STORAGE) {
                FileIcons.draw(g, x, y, FileIcons.Kind.DAT, icons.name());
                return;
            }
            FileIcons.draw(g, x, y, FileIcons.Kind.FOLDER, icons.name());
            final Colours c = PALETTE.get();
            final int mx = x + 5;
            final int my = y + 7;
            switch (mark) {
                case DESKTOP -> {
                    g.fill(mx, my, mx + 7, my + 5, c.blue());
                    g.fill(mx + 1, my + 1, mx + 6, my + 4, c.pale());
                    g.fill(mx + 3, my + 5, mx + 4, my + 6, c.blue());
                }
                case DOCUMENTS -> {
                    g.fill(mx + 1, my, mx + 6, my + 6, c.pale());
                    g.fill(mx + 2, my + 2, mx + 5, my + 3, c.blue());
                    g.fill(mx + 2, my + 4, mx + 5, my + 5, c.blue());
                }
                case DOWNLOADS -> {
                    g.fill(mx + 3, my, mx + 4, my + 4, c.green());
                    g.fill(mx + 1, my + 3, mx + 6, my + 4, c.green());
                    g.fill(mx + 2, my + 4, mx + 5, my + 5, c.green());
                    g.fill(mx + 1, my + 6, mx + 6, my + 7, c.green());
                }
                case MUSIC -> {
                    g.fill(mx + 4, my, mx + 5, my + 5, c.purple());
                    g.fill(mx + 4, my, mx + 7, my + 1, c.purple());
                    g.fill(mx + 2, my + 4, mx + 5, my + 6, c.purple());
                }
                case PICTURES -> {
                    g.fill(mx, my, mx + 7, my + 6, c.green());
                    g.fill(mx + 1, my + 1, mx + 6, my + 5, c.pale());
                    g.fill(mx + 2, my + 3, mx + 5, my + 5, c.green());
                }
                case VIDEOS -> {
                    g.fill(mx, my, mx + 7, my + 6, c.purple());
                    g.fill(mx + 1, my + 1, mx + 3, my + 3, c.amber());
                    g.fill(mx + 4, my + 1, mx + 6, my + 3, c.amber());
                    g.fill(mx + 1, my + 4, mx + 3, my + 5, c.amber());
                    g.fill(mx + 4, my + 4, mx + 6, my + 5, c.amber());
                }
                default -> {
                }
            }
        }
    }

    /** What a drive of that kind looks like, at {@code (x, y)} in a sixteen-pixel square. */
    static void drawDrive(final GuiGraphics g, final int x, final int y, final String icon) {
        final Colours c = PALETTE.get();
        switch (icon) {
            case DiskFilesPayload.WireVolume.SYSTEM, DiskFilesPayload.WireVolume.DISK -> {
                // A disk's case and the platter seen through it; the system's carries the system's four squares.
                g.fill(x + 1, y, x + 15, y + 16, c.caseEdge());
                g.fill(x + 2, y + 1, x + 14, y + 15, c.caseFace());
                g.fill(x + 4, y + 4, x + 12, y + 12, c.light());
                g.fill(x + 6, y + 6, x + 10, y + 10, c.caseEdge());
                if (icon.equals(DiskFilesPayload.WireVolume.SYSTEM)) {
                    g.fill(x + 3, y + 2, x + 5, y + 4, c.blue());
                    g.fill(x + 5, y + 2, x + 7, y + 4, c.green());
                    g.fill(x + 3, y + 4, x + 5, y + 6, c.amber());
                    g.fill(x + 5, y + 4, x + 7, y + 6, c.purple());
                }
                g.fill(x + 12, y + 13, x + 13, y + 14, c.green());
            }
            case "cd_drive", "dvd_drive", "blu_ray_drive" -> {
                // An optical drive's tray, a disc on it.
                g.fill(x, y + 9, x + 16, y + 15, c.dark());
                g.fill(x + 1, y + 10, x + 15, y + 12, c.caseEdge());
                g.fill(x + 4, y + 1, x + 12, y + 9, c.disc());
                g.fill(x + 7, y + 4, x + 9, y + 6, c.light());
            }
            case "dock_station", "usb_port" -> {
                // A stick, its plug at the top.
                g.fill(x + 5, y, x + 11, y + 4, c.caseFace());
                g.fill(x + 3, y + 4, x + 13, y + 15, c.dark());
                g.fill(x + 5, y + 7, x + 11, y + 11, c.blue());
            }
            case "floppy_drive" -> {
                g.fill(x + 1, y + 1, x + 15, y + 15, c.dark());
                g.fill(x + 4, y + 1, x + 12, y + 6, c.caseFace());
                g.fill(x + 3, y + 9, x + 13, y + 15, c.light());
            }
            default -> {
                // The network's storage: a box of drives behind a plug.
                g.fill(x + 1, y + 1, x + 15, y + 15, c.caseEdge());
                g.fill(x + 2, y + 2, x + 14, y + 14, c.caseFace());
                g.fill(x + 4, y + 4, x + 12, y + 7, c.amber());
                g.fill(x + 4, y + 9, x + 12, y + 12, c.dark());
            }
        }
    }

    /**
     * The marks' inks (the blue, the green and the purple a folder's mark is drawn in, and the pale behind them), then
     * a drive's case, its face, the light parts, the dark parts, a disc, a lamp and the amber.
     */
    private record Colours(int blue, int green, int purple, int pale, int caseEdge, int caseFace, int light, int dark,
                           int disc, int lamp, int amber) {
    }
}
