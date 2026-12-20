/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import static dev.jstech.computers.gui.layout.SeismicViewerLayout.ABOVE_SIZE;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.ABOVE_X;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.ABOVE_Y;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.DEPTH_BOTTOM;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.DEPTH_TOP;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.PANEL_TITLE_Y;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.SHOW_PITCH;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.SHOW_Y;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.SIDE_H;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.SIDE_W;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.SIDE_X;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.SIDE_Y;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.SLICES_PANEL_X;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.SLIDER_W;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.SWATCH;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.len;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.operation.payload.SupercomputerAppReplyPayload;
import dev.jstech.computers.operation.payload.supercomputer.SeismicAnswers;
import dev.jstech.computers.seismic.SurveyView;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.IntConsumer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

/**
 * The Seismic Viewer's slices (computers/docs/design/servers-and-racks.md): the ground as the survey found it, the
 * blocks shrunk, from the side through one z and from above at one height, the yellow line on the second showing where
 * the first cuts; the depth on its slider, and the ores to show ticked. A click on a slice moves the other's cut there.
 */
@PaletteHolder
final class SeismicSlices {

    private final SeismicSliceImage side = new SeismicSliceImage("side");
    private final SeismicSliceImage above = new SeismicSliceImage("above");
    private final Map<String, Integer> colours = new HashMap<>();
    @Nullable
    private SupercomputerAppReplyPayload sideReply;
    @Nullable
    private SupercomputerAppReplyPayload aboveReply;
    private String paintedSide = "";
    private String paintedAbove = "";
    private boolean dragging;
    private int dragDepth = Integer.MIN_VALUE;

    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "program/seismic_slices",
            new Colours(0xFF000000, 0xFF0078D7, 0xFFE6E6E6, 0xFFDADBDC, 0xFFFFCC33, 0xFFD9D9D9, 0xFFF7F8FA,
                    0xFFFFFFFF, 0xFF161616, 0xFF7A7A7A, 0xFF4E4E54));
    /* The top of the deep rock: below it the stone is deepslate. */
    private static final int DEEP = 0;
    private static final int TICK = 4;
    private static final int[] TICKS = {0, 1, 2};

    /** Takes a slice the computer answered: the side or the view from above, by its axis. */
    void accept(final SupercomputerAppReplyPayload reply) {
        if (reply.rows().isEmpty() || !reply.ok()) {
            return;
        }
        if (SeismicAnswers.ABOVE.equals(ClusterRows.word(reply.cells(0), 2))) {
            aboveReply = reply;
        } else {
            sideReply = reply;
        }
    }

    /** Forgets the slices, for another survey. */
    void clear() {
        sideReply = null;
        aboveReply = null;
        paintedSide = "";
        paintedAbove = "";
    }

    /** The height the view from above cuts at, as the slider is being moved, or {@code depth} when it is not. */
    int shownDepth(final int depth) {
        return dragging && dragDepth != Integer.MIN_VALUE ? dragDepth : depth;
    }

    void render(final GuiGraphics g, final Font font, final int x, final int y, final SurveyView survey,
                final int depth, final int sideAt, final Set<String> hidden, final OsSkin skin) {
        final Colours c = PALETTE.get();
        paint(survey, hidden);
        final int shownDepth = shownDepth(depth);
        // The side, through one z: its heights on the left, its x under it.
        final int sx = x + SIDE_X;
        final int sy = y + SIDE_Y;
        side.draw(g, sx, sy, SIDE_W, SIDE_H);
        g.renderOutline(sx - 1, sy - 1, SIDE_W + 2, SIDE_H + 2, c.frame());
        final int depthRow = sy + (survey.top() - shownDepth) * SIDE_H / survey.layers();
        g.fill(sx, depthRow, sx + SIDE_W, depthRow + 1, c.blue());
        for (final int y0 : new int[] {survey.top(), 0, SurveyView.BOTTOM}) {
            final int row = sy + (survey.top() - y0) * SIDE_H / survey.layers();
            final String label = GameText.resolve(SeismicViewerTexts.EDGE_Y.with(y0));
            g.fill(sx - TICK, row, sx, row + 1, c.frame());
            Draw.text(g, font, label, sx - TICK - 2 - font.width(label), row - 4, skin.dim());
        }
        xTicks(g, font, survey, sx, sy + SIDE_H, SIDE_W, skin);
        Draw.text(g, font, GameText.resolve(SeismicViewerTexts.SIDE_CAPTION.with(sideAt)), sx + SIDE_W + 4,
                sy + SIDE_H - 8, skin.text());
        // From above, at one height: its z on the right, its x under it, the side's cut in yellow.
        final int ax = x + ABOVE_X;
        final int ay = y + ABOVE_Y;
        above.draw(g, ax, ay, ABOVE_SIZE, ABOVE_SIZE);
        g.renderOutline(ax - 1, ay - 1, ABOVE_SIZE + 2, ABOVE_SIZE + 2, c.frame());
        final int cut = ay + (sideAt - survey.z0()) * ABOVE_SIZE / survey.side();
        g.fill(ax, cut, ax + ABOVE_SIZE, cut + 1, c.yellow());
        for (final int t : TICKS) {
            final int z = survey.z0() + t * (survey.side() - 1) / 2;
            final int row = ay + t * ABOVE_SIZE / 2;
            g.fill(ax + ABOVE_SIZE, row, ax + ABOVE_SIZE + TICK, row + 1, c.frame());
            Draw.text(g, font, Integer.toString(z), ax + ABOVE_SIZE + TICK + 2, row - 4, skin.dim());
        }
        xTicks(g, font, survey, ax, ay + ABOVE_SIZE, ABOVE_SIZE, skin);
        TabbedWindowLook.heading(g, font, GameText.resolve(SeismicViewerTexts.ABOVE_CAPTION.with(shownDepth)), ax,
                ay + ABOVE_SIZE + len(22), skin.text());
        Texts.small(g, font, GameText.resolve(SeismicViewerTexts.YELLOW_LINE), ax, ay + ABOVE_SIZE + len(38),
                skin.dim());
        depthSlider(g, font, x, y, survey, shownDepth, skin);
        filters(g, font, x, y, survey, hidden, skin);
    }

    /**
     * A press on the slices: the slider moves the depth, a slice moves the other's cut, a tick shows or hides an ore;
     * whether it took the press. {@code toDepth} and {@code toSide} take the new cuts, {@code toggle} an ore's place.
     */
    boolean click(final double mx, final double my, final int x, final int y, final SurveyView survey,
                  final IntConsumer toDepth, final IntConsumer toSide, final IntConsumer toggle) {
        if (inSlider(mx, my, x, y)) {
            dragging = true;
            dragDepth = depthAt(my, y, survey);
            return true;
        }
        if (in(mx, my, x + SIDE_X, y + SIDE_Y, SIDE_W, SIDE_H)) {
            toDepth.accept(survey.top() - (int) ((my - y - SIDE_Y) * survey.layers() / SIDE_H));
            return true;
        }
        if (in(mx, my, x + ABOVE_X, y + ABOVE_Y, ABOVE_SIZE, ABOVE_SIZE)) {
            toSide.accept(survey.z0() + (int) ((my - y - ABOVE_Y) * survey.side() / ABOVE_SIZE));
            return true;
        }
        for (int i = 0; i < Math.min(6, survey.kinds().size()); i++) {
            final int rowY = y + SHOW_Y + len(26) + i * SHOW_PITCH;
            if (in(mx, my, x + SLICES_PANEL_X, rowY - 2, len(150), SHOW_PITCH)) {
                toggle.accept(i);
                return true;
            }
        }
        return false;
    }

    /** The slider dragged: the depth follows the pointer. */
    void drag(final double my, final int y, final SurveyView survey) {
        if (dragging) {
            dragDepth = depthAt(my, y, survey);
        }
    }

    /** The slider let go: the depth it ended at, or none when it was not being dragged. */
    @Nullable
    Integer release() {
        if (!dragging) {
            return null;
        }
        dragging = false;
        final int ended = dragDepth;
        dragDepth = Integer.MIN_VALUE;
        return ended;
    }

    /**
     * What lies under the pointer, as the status says it: its place and its block, an ore with how sure; or null off
     * the slices.
     */
    @Nullable
    String under(final double mx, final double my, final int x, final int y, final SurveyView survey,
                 final int depth, final int sideAt) {
        int wx;
        int wy;
        int wz;
        String id;
        if (in(mx, my, x + ABOVE_X, y + ABOVE_Y, ABOVE_SIZE, ABOVE_SIZE) && aboveReply != null) {
            final int col = (int) ((mx - x - ABOVE_X) * survey.side() / ABOVE_SIZE);
            final int row = (int) ((my - y - ABOVE_Y) * survey.side() / ABOVE_SIZE);
            wx = survey.x0() + col;
            wy = depth;
            wz = survey.z0() + row;
            id = idAt(aboveReply, col, row);
        } else if (in(mx, my, x + SIDE_X, y + SIDE_Y, SIDE_W, SIDE_H) && sideReply != null) {
            final int col = (int) ((mx - x - SIDE_X) * survey.side() / SIDE_W);
            final int row = (int) ((my - y - SIDE_Y) * survey.layers() / SIDE_H);
            wx = survey.x0() + col;
            wy = survey.top() - row;
            wz = sideAt;
            id = idAt(sideReply, col, row);
        } else {
            return null;
        }
        final String what;
        if (id.isEmpty()) {
            what = GameText.resolve(SeismicViewerTexts.NOT_KNOWN);
        } else if (survey.kinds().contains(id)) {
            what = GameText.resolve(SeismicViewerTexts.ORE_SURE.with(SeismicOres.name(id).toLowerCase(Locale.ROOT),
                    sureAt(survey, survey.kinds().indexOf(id), wx, wy, wz) / 10));
        } else {
            final Block block = SeismicOres.block(id);
            what = block == null ? id : block.getName().getString();
        }
        return GameText.resolve(SeismicViewerTexts.UNDER_CURSOR.with(grouped(wx), wy, wz, what));
    }

    /** Lets the pictures go, as the window closes. */
    void close() {
        side.close();
        above.close();
    }

    /* The slices' pictures painted again when their answers or the ores shown changed. */
    private void paint(final SurveyView survey, final Set<String> hidden) {
        // Each answer is painted once, by its identity, and again only when the ores shown change.
        if (sideReply != null) {
            final String key = System.identityHashCode(sideReply) + ":" + hidden;
            if (!key.equals(paintedSide)) {
                paintedSide = key;
                paintSlice(side, sideReply, survey, hidden, true);
            }
        }
        if (aboveReply != null) {
            final String key = System.identityHashCode(aboveReply) + ":" + hidden;
            if (!key.equals(paintedAbove)) {
                paintedAbove = key;
                paintSlice(above, aboveReply, survey, hidden, false);
            }
        }
    }

    /* A slice's colours, block by block: an ore shown in its colour, one hidden as the rock round it, the unknown
     * hatched, the air white above the ground and dark in it. */
    private void paintSlice(final SeismicSliceImage image, final SupercomputerAppReplyPayload reply,
                            final SurveyView survey, final Set<String> hidden, final boolean fromSide) {
        final Colours c = PALETTE.get();
        final String[] head = reply.cells(0);
        final int w = ClusterRows.number(head, 0);
        final int h = ClusterRows.number(head, 1);
        final int at = ClusterRows.number(head, 3);
        final List<String> palette = palette(reply);
        final List<Integer> numbers = reply.numbers();
        if (w <= 0 || h <= 0 || numbers.size() < w * h) {
            return;
        }
        final int[] out = new int[w * h];
        final boolean[] grounded = new boolean[w];
        for (int row = 0; row < h; row++) {
            final int worldY = fromSide ? survey.top() - row : at;
            for (int col = 0; col < w; col++) {
                final String id = word(palette, numbers.get(row * w + col));
                final int colour;
                if (id.isEmpty()) {
                    colour = (col + row) % 4 < 2 ? c.hatchA() : c.hatchB();
                } else if (air(id)) {
                    colour = fromSide && !grounded[col] ? c.sky() : c.cave();
                } else if (survey.kinds().contains(id)) {
                    colour = hidden.contains(id) ? (worldY < DEEP ? c.deepslate() : c.stone()) : SeismicOres.colour(id);
                } else {
                    colour = colours.computeIfAbsent(id, SeismicOres::blockColour);
                }
                if (!id.isEmpty() && !air(id)) {
                    grounded[col] = true;
                }
                out[row * w + col] = colour;
            }
        }
        image.paint(w, h, out);
    }

    /* The depth slider: its track, the heights along it, and the depth on its knob. */
    private void depthSlider(final GuiGraphics g, final Font font, final int x, final int y, final SurveyView survey,
                             final int depth, final OsSkin skin) {
        final Colours c = PALETTE.get();
        final int px = x + SLICES_PANEL_X;
        TabbedWindowLook.heading(g, font, GameText.resolve(SeismicViewerTexts.DEPTH), px, y + PANEL_TITLE_Y,
                skin.text());
        final int top = y + DEPTH_TOP;
        final int bottom = y + DEPTH_BOTTOM;
        g.fill(px, top, px + SLIDER_W, bottom, c.track());
        g.renderOutline(px, top, SLIDER_W, bottom - top, c.line());
        for (final int y0 : new int[] {survey.top(), 0, SurveyView.BOTTOM}) {
            final int row = top + (survey.top() - y0) * (bottom - top) / survey.layers();
            Draw.text(g, font, GameText.resolve(SeismicViewerTexts.EDGE_Y.with(y0)), px + SLIDER_W + 6, row - 4,
                    skin.dim());
        }
        final int knob = top + (survey.top() - depth) * (bottom - top) / survey.layers();
        g.fill(px - 3, knob - 2, px + SLIDER_W + 3, knob + 2, c.blue());
        Draw.text(g, font, GameText.resolve(SeismicViewerTexts.EDGE_Y.with(depth)), px + SLIDER_W + 6, knob - 4,
                c.blue());
    }

    /* The ores to show, each ticked or not, its colour and its name. */
    private static void filters(final GuiGraphics g, final Font font, final int x, final int y,
                                final SurveyView survey, final Set<String> hidden, final OsSkin skin) {
        final Colours c = PALETTE.get();
        final int px = x + SLICES_PANEL_X;
        TabbedWindowLook.heading(g, font, GameText.resolve(SeismicViewerTexts.SHOW), px, y + SHOW_Y, skin.text());
        for (int i = 0; i < Math.min(6, survey.kinds().size()); i++) {
            final String kind = survey.kinds().get(i);
            final int rowY = y + SHOW_Y + len(26) + i * SHOW_PITCH;
            g.renderOutline(px, rowY, SWATCH, SWATCH, skin.dim());
            if (!hidden.contains(kind)) {
                g.fill(px + 2, rowY + 2, px + SWATCH - 2, rowY + SWATCH - 2, c.blue());
            }
            g.fill(px + SWATCH + 4, rowY, px + 2 * SWATCH + 4, rowY + SWATCH, SeismicOres.colour(kind));
            Draw.text(g, font, SeismicOres.name(kind), px + 2 * SWATCH + 9, rowY, skin.text());
        }
    }

    /* The x of a slice's left edge, middle and right edge, under it. */
    private static void xTicks(final GuiGraphics g, final Font font, final SurveyView survey, final int left,
                               final int bottom, final int width, final OsSkin skin) {
        final Colours c = PALETTE.get();
        for (final int t : TICKS) {
            final int xx = left + t * width / 2;
            final String label = grouped(survey.x0() + t * (survey.side() - 1) / 2);
            g.fill(xx, bottom, xx + 1, bottom + TICK, c.frame());
            Texts.small(g, font, label, xx - Texts.smallWidth(font, label) / 2, bottom + TICK + 1, skin.dim());
        }
    }

    private boolean inSlider(final double mx, final double my, final int x, final int y) {
        return in(mx, my, x + SLICES_PANEL_X - 4, y + DEPTH_TOP - 3, SLIDER_W + 8, DEPTH_BOTTOM - DEPTH_TOP + 6);
    }

    private static int depthAt(final double my, final int y, final SurveyView survey) {
        final double share = (my - y - DEPTH_TOP) / (double) (DEPTH_BOTTOM - DEPTH_TOP);
        return Math.max(SurveyView.BOTTOM, Math.min(survey.top(),
                survey.top() - (int) Math.round(Math.max(0.0, Math.min(1.0, share)) * (survey.layers() - 1))));
    }

    /* How sure the survey is of an ore block: the body of its kind that holds it, or none. */
    private static int sureAt(final SurveyView survey, final int kind, final int x, final int y, final int z) {
        for (final SurveyView.Body body : survey.bodies()) {
            if (body.kind() == kind && Math.abs(body.x() - x) * 2 <= body.spanX() + 1
                    && Math.abs(body.z() - z) * 2 <= body.spanZ() + 1 && y >= body.lowY() && y <= body.highY()) {
                return body.sure();
            }
        }
        return 0;
    }

    private static String idAt(final SupercomputerAppReplyPayload reply, final int col, final int row) {
        final String[] head = reply.cells(0);
        final int w = ClusterRows.number(head, 0);
        final int index = row * w + col;
        return col < 0 || col >= w || index < 0 || index >= reply.numbers().size() ? ""
                : word(palette(reply), reply.numbers().get(index));
    }

    private static List<String> palette(final SupercomputerAppReplyPayload reply) {
        final List<String> out = new ArrayList<>();
        for (final String[] row : ClusterRows.of(reply, "P")) {
            out.add(ClusterRows.word(row, 1));
        }
        return out;
    }

    private static String word(final List<String> palette, final int index) {
        return index >= 0 && index < palette.size() ? palette.get(index) : "";
    }

    private static boolean air(final String id) {
        return id.endsWith(":air") || id.endsWith(":cave_air") || id.endsWith(":void_air");
    }

    private static boolean in(final double mx, final double my, final int x, final int y, final int w, final int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private static String grouped(final int n) {
        return String.format(Locale.ROOT, "%,d", n);
    }

    /* The slices' colours: the frames, the slider, the side's cut, the unknown's hatching and the rock and air. */
    private record Colours(int frame, int blue, int track, int line, int yellow, int hatchA, int hatchB, int sky,
                           int cave, int stone, int deepslate) {
    }
}
