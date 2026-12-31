/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * The frame round the files in the file manager of a later desktop: GNOME's, Dolphin, Nemo, and Droidix's. Each draws
 * its bars, its list of places and the cells of its icons in its own measures, and says how much of the window they
 * take; the files themselves, their lists and what is done to them stay {@link FilesApp}'s.
 */
abstract class FilesFace {

    protected final IFilesWindow window;
    protected OsSkin skin;
    /** What can be pressed of the bars, as they were drawn last, those on the window's own bar among them. */
    private final List<ShellPen.Hit> hits = new ArrayList<>();
    private final List<ShellPen.Hit> titleHits = new ArrayList<>();

    protected static final ResourceLocation FOLDER = icon("files");
    protected static final ResourceLocation NETWORK = icon("network");
    protected static final ResourceLocation DISK = icon("disks");
    protected static final ResourceLocation TRASH = icon("trash");
    protected static final ResourceLocation TRASH_FULL = icon("trash_full");
    protected static final float SIDE_ICON = 10.67F;
    private static final String[] EJECT = {"..X..", ".XXX.", "XXXXX", ".....", "XXXXX"};

    protected FilesFace(final IFilesWindow window, final OsSkin skin) {
        this.window = window;
        this.skin = skin;
    }

    /** The face of the file manager in a window of {@code skin}, or null where it wears an older one. */
    @Nullable
    static FilesFace of(final IFilesWindow window, final OsSkin skin, final boolean droidix) {
        if (droidix) {
            return new DroidixFiles(window, skin);
        }
        if (skin.twelve()) {
            return new AutopilotFiles(window, skin);
        }
        if (skin.unixInk() == null) {
            return null;
        }
        return switch (skin.unixInk().desk()) {
            case GNOME -> new GnomeFiles(window, skin);
            case PLASMA -> new DolphinFiles(window, skin);
            case CINNAMON -> new NemoFiles(window, skin);
        };
    }

    /** Takes the skin the window is drawn in now, which may be another theme of the same desktop. */
    void wear(final OsSkin now) {
        this.skin = now;
    }

    /** Whether {@code now} is still this face's: another desktop, or an older one, has another. */
    abstract boolean suits(OsSkin now, boolean droidix);

    /** How wide the list of places is, where it starts under the content's top, and how tall a row of it is. */
    abstract int sideW();

    abstract int sideTop();

    abstract int sideRowH();

    /** The first row of the files under the content's top, and what is kept along its foot. */
    abstract int top();

    abstract int foot();

    /** One cell of the icons, and how far the first stands in from the list of places and under {@link #top}. */
    abstract int cellW();

    abstract int cellH();

    abstract int cellsX();

    abstract int cellsY();

    /** How far down a cell the field a name is typed in stands. */
    abstract int nameTop();

    /** Where the field that a path is typed in stands, from the content's corner: left, top, width and height. */
    abstract int[] pathField(int width);

    /**
     * Where the search stands on the bars, from the content's corner: left, top, width and height; or null where it
     * comes out in a strip of its own over the files when it is asked for.
     */
    @Nullable
    int[] searchField(final int width) {
        return null;
    }

    /** How wide the pane that tells of what is chosen is beside the files, where the window has one of its own. */
    int asideW() {
        return 0;
    }

    /** That pane; what is in the window tells it what to say. */
    void drawAside(final ShellPen pen, final int x, final int y, final int w, final int h) {
    }

    /** Where in a cell the picture that is in a file goes, from the cell's corner, or null where none is shown. */
    @Nullable
    float[] pictureBox(final int cellW) {
        return null;
    }

    /** The grounds and the bars, under the files. */
    abstract void draw(ShellPen pen, int x, int y, int width, int height);

    /** What it writes over the files: what is chosen, on the one that has no bar for it. */
    void drawOver(final ShellPen pen, final int x, final int y, final int width, final int height) {
    }

    /** What it has on the window's own bar; answers whether it wrote the window's name there itself. */
    boolean drawTitle(final ShellPen pen, final int x, final int y, final int width, final int end) {
        return false;
    }

    /** One row of the list of places. */
    abstract void place(ShellPen pen, Place place, int x, int y, int w, int h, boolean over);

    /** A cell of the icons: its ground, and where in it the picture and the name go. */
    abstract Cell cell(ShellPen pen, int x, int y, int w, int h, boolean over, boolean picked);

    abstract ShellPen pen(GuiGraphics g, Font font, List<ShellPen.Hit> to, int mouseX, int mouseY);

    final void render(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                      final int height, final int mouseX, final int mouseY) {
        this.hits.clear();
        this.draw(this.pen(g, font, this.hits, mouseX, mouseY), x, y, width, height);
    }

    final boolean renderTitle(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int end, final int mouseX, final int mouseY) {
        this.titleHits.clear();
        return this.drawTitle(this.pen(g, font, this.titleHits, mouseX, mouseY), x, y, width, end);
    }

    /** Presses what is drawn of the bars at a point; answers whether something was. */
    final boolean press(final double mx, final double my) {
        return ShellPen.press(this.titleHits, mx, my) || ShellPen.press(this.hits, mx, my);
    }

    /** Whether something of it is at that point of the window's bar. */
    final boolean onTitle(final double mx, final double my) {
        return this.titleHits.stream().anyMatch(hit -> hit.holds(mx, my));
    }

    /** The middle of what goes by {@code id}, or null while it is not drawn. */
    @Nullable
    final int[] point(final String id) {
        final int[] onTitle = ShellPen.point(this.titleHits, id);
        return onTitle != null ? onTitle : ShellPen.point(this.hits, id);
    }

    /** The picture of a place: a drive, the trash as it is, the network, or a folder. */
    protected static ResourceLocation picture(final Place place) {
        return switch (place.kind()) {
            case DRIVE -> DISK;
            case TRASH -> TRASH;
            case FULL_TRASH -> TRASH_FULL;
            case NETWORK -> NETWORK;
            default -> FOLDER;
        };
    }

    /** The end of a place's row: how full a drive is, in a line under its name, and what puts a medium out. */
    protected static void drive(final ShellPen pen, final Place place, final float left, final int x, final int y,
                                final int w, final int h, final int track, final int full, final int ink) {
        if (place.used() >= 0) {
            final float wide = x + w - left - (place.removable() ? 14 : 6);
            pen.rect(left, y + h - 2.33F, wide, ShellPen.EDGE, track);
            pen.rect(left, y + h - 2.33F, wide * place.used(), ShellPen.EDGE, full);
        }
        if (place.removable()) {
            pen.glyph(EJECT, x + w - 10, y + h / 2.0F - 2.5F, ink);
        }
    }

    private static ResourceLocation icon(final String program) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, program);
    }

    /** What a row of the list of places is. */
    enum Kind {
        HEADING, GAP, RECENT, STARRED, HOME, FOLDER, PICTURES, MUSIC, DOWNLOADS, DOCUMENTS, TRASH, FULL_TRASH, NETWORK,
        DRIVE, COMPUTER
    }

    /**
     * One row of the list of places.
     *
     * @param here      whether it is the folder shown
     * @param removable whether it can be put out of its drive
     * @param used      how full it is, up to one, or below nought for what is no drive
     */
    record Place(Kind kind, String name, boolean here, boolean removable, float used) {
    }

    /** Where a cell's picture stands, its side, and where its name goes and what it is written in. */
    record Cell(float pictureX, float pictureY, float side, float middle, float nameY, float room, int ink) {
    }
}
