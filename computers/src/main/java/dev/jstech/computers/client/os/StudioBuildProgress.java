/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.CountText;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.Nullable;

/**
 * How far a build of the studio has come, for its window to show while it goes on: the project it is at, which of the
 * sources the compiler has been through and which it is on, marked beside them in the Solution Explorer, and how much
 * of the time the computer takes over it has gone by, which the bar at the foot is filled with.
 */
@TextHolder
@PaletteHolder
final class StudioBuildProgress {

    /* The projects and the sources, by their paths, that are done with. */
    private final Set<String> through = new HashSet<>();
    /* Where on the disk each of the sources being compiled is, by the name the compiler has it under. */
    private final Map<String, String> paths = new HashMap<>();
    /* The compile the time is told by, or null between two of them. */
    @Nullable
    private VirtualStudioCompile compile;
    @Nullable
    private String now;
    private String what = "";
    private int files;
    private int reached;
    private boolean going;

    private static final int BAR_W = 130;
    private static final int LEAST_BAR = 24;
    private static final int BAR_H = 4;
    private static final int PAD = 5;
    private static final int WHOLE = 100;
    private static final int MARK = 5;
    /* A tick, a pixel to a letter. */
    private static final String[] TICK = {"......X", ".....XX", "X...XX.", "XX.XX..", ".XXX...", "..X...."};
    /* The square of what stops, beside the words of the button that does. */
    private static final int SQUARE = 5;

    private static final TextKey BUILDING = TextKey.of("jsc.virtual_studio.building_named", "Building %s");
    private static final TextKey PERCENT = TextKey.of("jsc.virtual_studio.percent", "%s%%");
    private static final TextKey CANCEL = TextKey.of("jsc.virtual_studio.cancel_build_button", "Cancel build");
    /* How many of the sources it has come to, of how many, and the seconds it has been at it. */
    private static final CountText SO_FAR = new CountText(
            TextKey.of("jsc.virtual_studio.so_far_one", "%s of 1 file, %s s so far"),
            TextKey.of("jsc.virtual_studio.so_far", "%s of %s files, %s s so far"));
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "editor/studio_build",
            new Colours(0xFF7A4AD8, 0xFFFFFFFF, 0x40FFFFFF, 0xFF2A9A4A, 0xFFF0A030, 0xFFC84A3A, 0xFFDA5C4C, 0xFFFFFFFF));

    /** What stands beside a source or a project in the Solution Explorer while a build goes on. */
    enum Mark { NONE, NOW, DONE }

    /** A build begins: nothing of it has been gone through. */
    void begins() {
        this.ends();
        this.going = true;
    }

    /** The compiler is given the sources of {@code project}, each path to the name it knows it by. */
    void compiles(final String project, final Map<String, String> names, final int count) {
        this.what = project;
        this.paths.clear();
        names.forEach((path, name) -> this.paths.put(name, path));
        this.files = count;
        this.reached = 0;
        this.now = null;
    }

    /** The compile that has just been started, which tells the time. */
    void follows(final VirtualStudioCompile compiling) {
        this.compile = compiling;
    }

    /** The compiler reaches the source it calls {@code name}: it is through with the one before. */
    void reaches(final String name) {
        this.pastNow();
        this.now = this.paths.get(name);
        this.reached++;
    }

    /** A project the compiler is done with, or that had nothing to compile, with the sources in it. */
    void through(final String project, final Collection<String> sources) {
        this.through.add(project);
        this.through.addAll(sources);
    }

    /** The compiler is through with what it was given. */
    void compiled() {
        this.pastNow();
        this.compile = null;
    }

    /** The build is over, however it went: nothing is marked any more. */
    void ends() {
        this.through.clear();
        this.paths.clear();
        this.compile = null;
        this.now = null;
        this.what = "";
        this.files = 0;
        this.reached = 0;
        this.going = false;
    }

    /** Whether a build goes on. */
    boolean going() {
        return this.going;
    }

    /** How the source at {@code path}, or the project of that name, stands. */
    Mark of(final String path) {
        return !this.going ? Mark.NONE : path.equals(this.now) ? Mark.NOW
                : this.through.contains(path) ? Mark.DONE : Mark.NONE;
    }

    /** What the Output pane ends with while the compiler works, or null while it does not. */
    @Nullable
    Text soFar() {
        if (!this.going || this.compile == null || this.files == 0) {
            return null;
        }
        final String seconds = String.format(Locale.ROOT, "%.1f", this.compile.seconds());
        return this.files == 1 ? SO_FAR.one().with(this.reached, seconds)
                : SO_FAR.many().with(this.reached, this.files, seconds);
    }

    /** How much of what is being compiled is done, of a hundred. */
    int percent() {
        return this.compile == null ? 0 : Math.min(WHOLE, (int) (this.compile.share() * WHOLE));
    }

    /** Draws the bar at the foot of the window in the build's colour, with {@code where} the text stands at its end. */
    void drawFoot(final GuiGraphics g, final Font font, final int x, final int y, final int width, final int height,
                  final String where) {
        final Colours c = PALETTE.get();
        final ShellPen pen = new ShellPen(g, font, null, -1, -1);
        final float line = y + (height - 6) / 2.0F;
        g.fill(x, y, x + width, y + height, c.foot());
        pen.textTo(where, x + width - PAD, line, c.words(), ShellPen.SMALL);
        final float right = x + width - PAD - pen.wide(where, ShellPen.SMALL) - PAD;
        final String done = GameText.resolve(PERCENT.with(this.percent()));
        final float room = right - x - 3 * PAD - pen.wide(done, ShellPen.SMALL);
        final float bar = Math.max(LEAST_BAR, Math.min(BAR_W, room - pen.wide(this.what, ShellPen.SMALL)));
        final String said = pen.cut(GameText.resolve(BUILDING.with(this.what)), Math.max(0, room - LEAST_BAR),
                ShellPen.SMALL);
        final float from = x + PAD + pen.text(said, x + PAD, line, c.words(), ShellPen.SMALL) + PAD;
        final float wide = Math.max(0, Math.min(bar, right - from - PAD - pen.wide(done, ShellPen.SMALL)));
        final float top = y + (height - BAR_H) / 2.0F;
        pen.rect(from, top, wide, BAR_H, c.trough());
        pen.rect(from, top, wide * this.percent() / WHOLE, BAR_H, c.words());
        pen.text(done, from + wide + PAD, line, c.words(), ShellPen.SMALL);
    }

    /** Draws how a row of the tree stands, its middle at {@code (cx, cy)}: a tick, a square on the one it is at. */
    static void drawMark(final GuiGraphics g, final Font font, final Mark mark, final float cx, final float cy) {
        final Colours c = PALETTE.get();
        if (mark == Mark.DONE) {
            new ShellPen(g, font, null, -1, -1).glyphMid(TICK, cx, cy, c.done());
        } else if (mark == Mark.NOW) {
            new ShellPen(g, font, null, -1, -1).rect(cx - MARK / 2.0F, cy - MARK / 2.0F, MARK, MARK, c.now());
        }
    }

    /** How wide the button that stops a build is. */
    static int cancelWidth(final Font font) {
        return Math.round(font.width(GameText.resolve(CANCEL)) * ShellPen.SMALL) + SQUARE + 3 * MARK;
    }

    /** The button that stops a build, red with a square and its words. */
    static void drawCancel(final GuiGraphics g, final UiContext ctx, final int x, final int y, final int width,
                           final int height, final boolean lit) {
        final Colours c = PALETTE.get();
        final ShellPen pen = new ShellPen(g, ctx.font(), null, -1, -1);
        g.fill(x, y, x + width, y + height, lit ? c.stopLit() : c.stop());
        pen.rect(x + MARK, y + (height - SQUARE) / 2.0F, SQUARE, SQUARE, c.onStop());
        pen.text(GameText.resolve(CANCEL), x + 2 * MARK + SQUARE - 2, y + (height - 6) / 2.0F, c.onStop(),
                ShellPen.SMALL);
    }

    /** What the last line of the Output pane is written in while the compiler works. */
    static int liveInk() {
        return PALETTE.get().foot();
    }

    private void pastNow() {
        if (this.now != null) {
            this.through.add(this.now);
            this.now = null;
        }
    }

    /**
     * The foot of the window while a build goes on, its words and the trough of its bar; the tick and the square beside
     * the sources; and the button that stops it, plain and under the cursor, and what is written on it.
     */
    private record Colours(int foot, int words, int trough, int done, int now, int stop, int stopLit, int onStop) {
    }
}
