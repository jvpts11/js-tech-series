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
import org.jetbrains.annotations.Nullable;

/** What the bars of a file manager read of its window, and what they do to it: see {@link FilesFace}. */
interface IFilesWindow {

    /** What the folder shown is called, and its path as it is typed. */
    String place();

    String path();

    /** The folders on the way to it, itself last. */
    List<Step> road();

    boolean canGoBack();

    boolean canGoForward();

    void goBack();

    void goForward();

    void goUp();

    void goHome();

    void go(String folder);

    /** Brings the search out, or puts it away; and whether it is out. */
    void search();

    boolean searching();

    /** Shows the folder as icons, or as a list with its columns. */
    void showIcons(boolean icons);

    boolean icons();

    /** Opens what the window can do, or the folders on the way to this one, at a point. */
    void openMenu(int x, int y);

    void openRoad(int x, int y);

    /** Opens what can be made here, how the files are put in order, or how they are shown, at a point. */
    void openNew(int x, int y);

    void openSort(int x, int y);

    void openView(int x, int y);

    /** Turns the path into a field to type another in, and whether it is one now. */
    void typePath();

    boolean typingPath();

    /** How many things the folder holds, what is chosen in it, empty when nothing is, and the room left on its disk. */
    String items();

    String chosen();

    String free();

    /** Whether Autopilot is on this machine to be asked of what is chosen here; and asks it. */
    boolean autopilot();

    void ask();

    /** What the pane beside the files tells of: the one thing chosen, or the folder itself. */
    About about();

    /** One folder on the way: what it is called and where it is. */
    record Step(String name, String target) {
    }

    /**
     * What is told of the one thing chosen, or of the folder.
     *
     * @param name    its name
     * @param line    its size, or how many things are in it
     * @param words   what Autopilot says of it, empty while it is not known or nobody is there to say
     * @param peek    what is in it, or null while it has not been read
     * @param picture draws its icon where it has no picture in it, a square of the side given at a point
     */
    record About(String name, String line, String words, @Nullable FilePeeks.Peek peek, IDrawn picture) {
    }

    /** Something drawn in a square. */
    @FunctionalInterface
    interface IDrawn {
        void draw(GuiGraphics g, float x, float y, float side);
    }
}
