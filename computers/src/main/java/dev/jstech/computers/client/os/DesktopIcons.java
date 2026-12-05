/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.gui.layout.DesktopIconLayout;
import dev.jstech.computers.operation.payload.DiskFilesPayload;
import dev.jstech.computers.operation.payload.SetIconPositionPayload;
import dev.jstech.computers.os.OsMotions;
import dev.jstech.computers.os.PanelStyle;
import dev.jstech.computers.os.WindowKeys;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The icons on the wallpaper: where each one sits, what it looks like, and which ones are picked.
 *
 * <p>The grid is the same one every desktop has used: columns filled top to bottom, then left to right,
 * each cell wide enough for a name on two lines. An icon a player has dragged somewhere keeps that spot
 * for good, and the rest flow around it into whatever cells are still free, so moving one icon never
 * shuffles the others.
 *
 * <p>One method resolves those cells and everything else asks it: the drawing, the hit-test, the drop
 * target and the rubber band. That is deliberate. When the cells were worked out separately for drawing
 * and for clicking, an icon could be drawn in one cell and clicked in another, and the player has no way
 * of knowing which of the two the desktop believes.
 *
 * <p>Names get the same care, for the same reason. A label is wrapped inside its own cell over at most
 * two lines and cut with an ellipsis past that; a name wider than its cell used to run across its
 * neighbour, which is how "Network" and "Command Prompt" came to read as one word.
 */
@PaletteHolder
final class DesktopIcons {

    /**
     * Where a dragged icon stays, as a packed grid cell ({@code col << 16 | row}) under its stable id
     * ({@code app:<label>} for a launcher, {@code file:<name>} for a file or folder). The server sends
     * these and keeps them, so a desktop reopened after a reload shows every icon where it was left. An
     * icon with no entry flows into the next free cell, so a fresh desktop looks as it always did.
     */
    private final Map<String, Integer> pinned = new HashMap<>();

    /** The icons a rubber band has caught, by slot. */
    private final Set<Integer> selected = new LinkedHashSet<>();

    /*
     * The grid. The pitch is wide enough for the labels drawn under it: a narrower one was what let two
     * names read as a single word.
     */
    private static final int PITCH_X = 50;
    private static final int PITCH_Y = 44;

    /** Where the first column starts: far enough in that its cell's highlight clears the screen edge. */
    private static final int ORIGIN_X = 14;

    /** An icon's cell: the box its highlight, its drop outline and its hit-test all use. */
    private static final int CELL_W = 46;
    private static final int CELL_H = 40;

    /** How wide an icon's picture is drawn. */
    private static final int ICON_W = 24;

    /** The cell's top-left corner relative to the icon's own: the icon sits centred in the cell. */
    private static final int CELL_DX = (ICON_W - CELL_W) / 2;
    private static final int CELL_DY = -2;

    /**
     * How wide one line of a label may run before it wraps, how many lines it may take, and how tall a
     * line stands. Names are drawn in the small text a dense panel uses, which is what lets a word like
     * "Calculator" fit its cell whole without the grid spreading across the whole desktop.
     */
    private static final int LABEL_W = CELL_W - 2;
    private static final int LABEL_LINES = 2;
    private static final int LABEL_LINE_H = 8;

    /** The title KDE 4's Folder View writes over the icons it holds. */
    static final int FOLDER_TITLE = 12;

    /** The icons' own colours, {@code jsc:desktop/icons}. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "desktop/icons",
            new Colours(0x804C84F0, 0x66000080, 0x28FFFFFF, 0xFF49E07A, 0xE0000080, 0xFFFFFFFF, 0xFF000000));

    private final DesktopState desktop;
    /** The icon a click has picked, which shows its whole name, or -1. */
    private int picked = -1;

    DesktopIcons(final DesktopState desktop) {
        this.desktop = desktop;
    }

    /** The icon a click has picked, which shows its whole name, or -1 while none is picked. */
    int picked() {
        return picked;
    }

    /** Picks an icon, or none with -1; a fresh file is picked so its name is ready to be typed over. */
    void pick(final int slot) {
        picked = slot;
    }

    /** The file name part of a path: its last segment, or the whole path when it has no separator. */
    static String baseName(final String path) {
        final int slash = path.lastIndexOf('/');
        return slash >= 0 && slash < path.length() - 1 ? path.substring(slash + 1) : path;
    }

    /** The pinned cells, for the desktop listing to refill when the server sends them. */
    Map<String, Integer> pinnedCells() {
        return pinned;
    }

    /** Lets every icon go back into the flow, as a Clean Up puts them in their rows, and tells the machine so. */
    void unpinAll() {
        for (final String key : List.copyOf(pinned.keySet())) {
            pinned.remove(key);
            PacketDistributor.sendToServer(new SetIconPositionPayload(desktop.hostPos(), key, -1));
        }
    }

    /** The icons a band has caught, which draw picked and which an action applies to. */
    Set<Integer> selection() {
        return selected;
    }

    /** How many icons a column holds: the work area, which is the screen minus the panel wherever it sits. */
    int perColumn() {
        return Math.max(1, (desktop.view().workAreaBottom() - desktop.view().workAreaTop() - topInset() - 2)
                / PITCH_Y);
    }

    /**
     * KDE 4's Folder View round the icons: the box they stand in, with its title over them, as x, y, width and
     * height; the icons themselves stand where they always do, a title's height lower.
     */
    int[] folderView() {
        final int[] cells = cells(perColumn());
        int left = Integer.MAX_VALUE;
        int top = Integer.MAX_VALUE;
        int right = 0;
        int bottom = 0;
        for (final int cell : cells) {
            left = Math.min(left, xOf(cell) + CELL_DX);
            top = Math.min(top, yOf(cell) + CELL_DY);
            right = Math.max(right, xOf(cell) + CELL_DX + CELL_W);
            bottom = Math.max(bottom, yOf(cell) + CELL_DY + CELL_H);
        }
        if (cells.length == 0) {
            left = ORIGIN_X + CELL_DX;
            top = desktop.view().workAreaTop() + topInset() + CELL_DY;
            right = left + CELL_W;
            bottom = top + CELL_H;
        }
        return new int[] {left - 3, top - FOLDER_TITLE - 3, right - left + 6, bottom - top + FOLDER_TITLE + 6};
    }

    /* How far under the work area's top the first row stands: a title's height lower under KDE 4's Folder View. */
    private int topInset() {
        return desktop.kde4() ? 10 + FOLDER_TITLE : 10;
    }

    /**
     * The stable id of the icon at slot {@code i}: {@code app:<key>} for a program or the trash, by the key its
     * window goes by and not by the name it shows, or {@code file:<name>}.
     */
    String keyOf(final int i) {
        final List<Launcher> launchers = desktop.deskIcons();
        if (i < launchers.size()) {
            return "app:" + launchers.get(i).key();
        }
        return "file:" + baseName(desktop.deskFiles().get(i - launchers.size()).path());
    }

    /**
     * The grid cell of every icon for this layout: a pinned one keeps its stored cell, clamped so it
     * always lands on a real column, and the rest flow top-down then left-to-right into the first cell
     * no pinned icon has claimed.
     */
    int[] cells(final int perCol) {
        final int total = desktop.deskIcons().size() + desktop.deskFiles().size();
        final List<String> keys = new ArrayList<>(total);
        for (int i = 0; i < total; i++) {
            keys.add(keyOf(i));
        }
        // Quince's classic systems keep the Trash at the foot of the right edge until somebody moves it.
        final String trash = "app:" + WindowKeys.TRASH;
        if (desktop.quince() && keys.contains(trash) && !pinned.containsKey(trash)) {
            final Map<String, Integer> withTrash = new HashMap<>(pinned);
            withTrash.put(trash, DesktopIconLayout.pack(0, perCol - 1));
            return DesktopIconLayout.resolve(keys, withTrash, perCol);
        }
        return DesktopIconLayout.resolve(keys, pinned, perCol);
    }

    /**
     * Where a packed cell puts its icon's top-left corner. The columns count from the left edge, or from the
     * right one on a desktop that stands its objects there, where column nought is the one against the edge.
     */
    int xOf(final int packedCell) {
        final int across = ORIGIN_X + DesktopIconLayout.col(packedCell) * PITCH_X;
        return desktop.objectsStandRight() ? desktop.view().width() - across - ICON_W : across;
    }

    int yOf(final int packedCell) {
        return desktop.view().workAreaTop() + topInset() + DesktopIconLayout.row(packedCell) * PITCH_Y;
    }

    /** The desktop-local middle of the picture in slot {@code slot}, where a click on it lands. */
    int[] centreOf(final int slot) {
        final int cell = cells(perColumn())[slot];
        return new int[] {xOf(cell) + ICON_W / 2, yOf(cell) + 11};
    }

    /** The icon slot under a desktop-local point, or -1 for the bare wallpaper. */
    int slotAt(final double mx, final double my, final int perCol) {
        final int[] cells = cells(perCol);
        for (int i = 0; i < cells.length; i++) {
            final int ix = xOf(cells[i]);
            final int iy = yOf(cells[i]);
            if (mx >= ix + CELL_DX && mx <= ix + CELL_DX + CELL_W
                    && my >= iy + CELL_DY && my <= iy + CELL_DY + CELL_H) {
                return i;
            }
        }
        return -1;
    }

    /** The packed grid cell under a desktop-local point, clamped to the grid. */
    int cellAt(final double mx, final double my, final int perCol) {
        // Counted from whichever edge the columns start at, so a mirrored grid is the same sum.
        final double across = desktop.objectsStandRight() ? desktop.view().width() - mx : mx;
        final int col = Math.max(0, (int) Math.floor((across - (ORIGIN_X - PITCH_X / 2.0)) / PITCH_X));
        final int row = Math.max(0, Math.min(perCol - 1,
                (int) Math.floor((my - desktop.view().workAreaTop() - (topInset() - PITCH_Y / 2.0)) / PITCH_Y)));
        return DesktopIconLayout.pack(col, row);
    }

    /** Whether another icon already holds that cell, which is what stops two stacking on one spot. */
    boolean cellTaken(final int cell, final int exceptSlot, final int perCol) {
        final int[] cells = cells(perCol);
        for (int i = 0; i < cells.length; i++) {
            if (i != exceptSlot && cells[i] == cell) {
                return true;
            }
        }
        return false;
    }

    /** Keeps an icon on the cell it was dropped on. */
    void pin(final String key, final int cell) {
        pinned.put(key, cell);
    }

    /** Forgets an icon's spot once its file has left the desktop folder. */
    void forget(final String path) {
        pinned.remove("file:" + baseName(path));
    }

    /** Picks every icon whose cell the band rectangle {x, y, w, h} touches. */
    void selectWithin(final int[] band) {
        selected.clear();
        final int perCol = perColumn();
        final int[] cells = cells(perCol);
        final int total = Math.min(cells.length, desktop.deskIcons().size() + desktop.deskFiles().size());
        for (int i = 0; i < total; i++) {
            final int ix = xOf(cells[i]);
            final int iy = yOf(cells[i]);
            // The icon's clickable cell, the same box the hover highlight uses.
            if (ix + CELL_DX < band[0] + band[2] && ix + CELL_DX + CELL_W > band[0]
                    && iy + CELL_DY < band[1] + band[3] && iy + CELL_DY + CELL_H > band[1]) {
                selected.add(i);
            }
        }
    }

    /**
     * Draws every icon: the launchers first, then the desktop folder's own files and folders. The picked
     * icon's full name is drawn after all of them, so it sits over the icon below instead of being
     * clipped by it.
     */
    void render(final GuiGraphics g, final int lmx, final int lmy) {
        final List<Launcher> launchers = desktop.deskIcons();
        final List<DiskFilesPayload.WireFile> files = desktop.deskFiles();
        final int total = launchers.size() + files.size();
        final int perCol = perColumn();
        final int[] cells = cells(perCol);
        final DesktopDrags drags = desktop.drags();
        final boolean dragging = drags.iconDragging();
        final int dropTarget = dragging
                ? slotAt(drags.iconX(), drags.iconY(), perCol)
                : -1;
        String pickedLabel = null;
        int pickedX = 0;
        int pickedY = 0;
        for (int i = 0; i < total; i++) {
            final int ix = xOf(cells[i]);
            final int iy = yOf(cells[i]);
            drawCell(g, i, ix, iy, lmx, lmy, dragging, dropTarget, launchers.size(), files);
            final String label = labelOf(i, launchers, files);
            if (i == picked) {
                // Defer the full name to a pass after every icon so nothing overdraws it.
                pickedLabel = label;
                pickedX = ix;
                pickedY = iy;
            } else {
                drawName(g, label, ix, iy);
            }
        }
        if (pickedLabel != null) {
            drawPickedName(g, pickedLabel, pickedX, pickedY);
        }
    }

    /** The outline of the cell a dragged icon would snap to, drawn while it is over bare wallpaper. */
    void drawDropCell(final GuiGraphics g, final int cell) {
        final int gx = xOf(cell) + CELL_DX;
        final int gy = yOf(cell) + CELL_DY;
        final int edge = PALETTE.get().dropCell();
        g.fill(gx, gy, gx + CELL_W, gy + 1, edge);
        g.fill(gx, gy + CELL_H - 1, gx + CELL_W, gy + CELL_H, edge);
        g.fill(gx, gy, gx + 1, gy + CELL_H, edge);
        g.fill(gx + CELL_W - 1, gy, gx + CELL_W, gy + CELL_H, edge);
    }

    /** What an icon is called: a launcher's own name, or the file's, or what is being typed over it. */
    private String labelOf(final int i, final List<Launcher> launchers,
                           final List<DiskFilesPayload.WireFile> files) {
        if (i < launchers.size()) {
            return launchers.get(i).label();
        }
        final int di = i - launchers.size();
        return di == desktop.renamingIcon() ? desktop.renameText() + "_" : baseName(files.get(di).path());
    }

    /** One icon's cell and its picture: the highlight behind it, the drop outline, then the icon itself. */
    private void drawCell(final GuiGraphics g, final int i, final int ix, final int iy,
                          final int lmx, final int lmy, final boolean dragging, final int dropTarget,
                          final int launcherCount, final List<DiskFilesPayload.WireFile> files) {
        final int cellX = ix + CELL_DX;
        final int cellY = iy + CELL_DY;
        final Colours c = PALETTE.get();
        if (i == picked || selected.contains(i)) {
            g.fill(cellX, cellY, cellX + CELL_W, cellY + CELL_H, c.picked());
        } else if (lmx >= cellX && lmx < cellX + CELL_W && lmy >= cellY && lmy < cellY + CELL_H && !dragging) {
            // Hover feedback so the player sees which icon the cursor is over.
            g.fill(cellX, cellY, cellX + CELL_W, cellY + CELL_H, c.hover());
        }
        /*
         * A green outline on the folder, or the trash, under the cursor while a real file or folder is being
         * dragged. A launcher has no file to move into a folder, so dragging one lights nothing.
         */
        if (dragging && desktop.drags().iconSlot() >= launcherCount
                && i == dropTarget && i != desktop.drags().iconSlot()
                && (i >= launcherCount ? files.get(i - launcherCount).directory() : desktop.isTrashIcon(i))) {
            g.fill(cellX, cellY, cellX + CELL_W, cellY + 1, c.dropTarget());
            g.fill(cellX, cellY + CELL_H - 1, cellX + CELL_W, cellY + CELL_H, c.dropTarget());
            g.fill(cellX, cellY, cellX + 1, cellY + CELL_H, c.dropTarget());
            g.fill(cellX + CELL_W - 1, cellY, cellX + CELL_W, cellY + CELL_H, c.dropTarget());
        }
        if (i < launcherCount) {
            ProgramIcons.draw(g, ix, iy, 24, 22, desktop.deskIcons().get(i).programId(), desktop.icons());
        } else {
            // A file or folder wears the picture the explorer gives it, centred where a program's icon sits.
            final DiskFilesPayload.WireFile file = files.get(i - launcherCount);
            FileIcons.draw(g, ix + (ICON_W - FileIcons.SIZE) / 2, iy + 3,
                    FileIcons.kindOfPath(file.path(), file.directory()), desktop.icons());
        }
    }

    /** A name under its icon: centred, wrapped inside its own cell, and cut with an ellipsis past two lines. */
    private void drawName(final GuiGraphics g, final String label, final int ix, final int iy) {
        int ly = iy + 23;
        // The shadow under a name is the system's own effect, which its performance settings can switch off.
        final boolean shadow = desktop.themeColours().textShadow() && desktop.motion().on(OsMotions.ICON_SHADOWS);
        // Quince's systems wrote a volume's or a file's whole name on one line, however long, kept on the screen.
        if (desktop.quince()) {
            drawLine(g, label, ix + 12, ly, desktop.themeColours().iconText(), shadow);
            return;
        }
        final List<String> lines = wrap(label, labelWidth());
        for (int li = 0; li < lines.size() && li < LABEL_LINES; li++) {
            final String line = li == LABEL_LINES - 1 && lines.size() > LABEL_LINES
                    ? fit(lines.get(li) + "...")
                    : fit(lines.get(li));
            drawLine(g, line, ix + 12, ly, desktop.themeColours().iconText(), shadow);
            ly += LABEL_LINE_H;
        }
    }

    /** The picked icon reveals its whole name, wrapped, on a selection background, as a desktop always has. */
    private void drawPickedName(final GuiGraphics g, final String label, final int ix, final int iy) {
        int ly = iy + 23;
        for (final String line : wrap(label, labelWidth())) {
            final int lw = Texts.smallWidth(desktop.textFont(), line);
            final int lcx = Math.max(2, Math.min(ix + 12 - lw / 2, desktop.view().width() - lw - 2));
            g.fill(lcx - 2, ly - 1, lcx + lw + 2, ly + LABEL_LINE_H, PALETTE.get().pickedLabel());
            Texts.small(g, desktop.textFont(), line, lcx, ly, PALETTE.get().pickedInk());
            ly += LABEL_LINE_H;
        }
    }

    /** One label line, centred under the icon and drawn in the small text, with the theme's shadow. */
    private void drawLine(final GuiGraphics g, final String line, final int cx, final int y,
                          final int color, final boolean shadow) {
        // A name under an icon at the screen's edge stands back from the edge rather than run off it.
        final int lineW = Texts.smallWidth(desktop.textFont(), line);
        final int lx = Math.max(1, Math.min(cx - lineW / 2, desktop.view().width() - lineW - 1));
        // Quince's classic systems wrote an icon's name on a ground of its own, white over the desktop's pattern.
        if (desktop.panelStyle() == PanelStyle.QUINCE_CLASSIC) {
            final int lw = Texts.smallWidth(desktop.textFont(), line);
            g.fill(lx - 1, y - 1, lx + lw + 1, y + LABEL_LINE_H - 1, desktop.themeColours().menuBg());
        }
        if (shadow) {
            Texts.small(g, desktop.textFont(), line, lx + 1, y + 1, PALETTE.get().shadow());
        }
        Texts.small(g, desktop.textFont(), line, lx, y, color);
    }

    private int labelWidth() {
        return Texts.smallFits(LABEL_W);
    }

    /**
     * One line, cut with an ellipsis when a single unbreakable word is wider than its cell. The test is the
     * width the line is actually drawn at, not the width it would have at full size, or a name that fits
     * its cell by a pixel gets cut for no reason.
     */
    private String fit(final String s) {
        if (Texts.smallWidth(desktop.textFont(), s) <= LABEL_W) {
            return s;
        }
        final int units = Math.max(1, labelWidth() - desktop.textFont().width("..."));
        return desktop.textFont().plainSubstrByWidth(s, units) + "...";
    }

    /** Breaks a name on its spaces, keeping at most three lines; the drawing takes the first two. */
    private List<String> wrap(final String s, final int maxW) {
        final List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        for (final String word : s.split(" ")) {
            final String cand = cur.length() == 0 ? word : cur + " " + word;
            if (cur.length() == 0 || desktop.textFont().width(cand) <= maxW) {
                cur = new StringBuilder(cand);
            } else {
                out.add(cur.toString());
                cur = new StringBuilder(word);
            }
        }
        if (cur.length() > 0) {
            out.add(cur.toString());
        }
        while (out.size() > 3) {
            out.remove(out.size() - 1);
        }
        return out;
    }

    /**
     * The icons' own colours: the cell a dragged icon would snap to, a picked icon's cell, a hovered one, the
     * folder a file would drop into, a picked icon's name and its ink, and the shadow under a name.
     */
    private record Colours(int dropCell, int picked, int hover, int dropTarget, int pickedLabel, int pickedInk,
                           int shadow) {
    }
}
