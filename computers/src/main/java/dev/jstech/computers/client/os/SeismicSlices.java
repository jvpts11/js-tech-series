/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import static dev.jstech.computers.gui.layout.SeismicViewerLayout.ABOVE_X;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.ABOVE_Y;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.CAPTION_DY;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.DEPTH_TOP;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.PANEL_TITLE_Y;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.SHOW_PITCH;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.SHOW_ROW0;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.SIDE_W;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.SIDE_X;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.SIDE_Y;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.SLIDER_W;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.SWATCH;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.YELLOW_DY;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.aboveSize;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.depthBottom;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.len;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.right;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.showRows;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.showY;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.sideH;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.slicesPanelX;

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
    /* The ore the list of those to show starts at. */
    private int firstKind;
    /* Where the last frame put things, which a press on it is measured against. */
    private int sideTall = 1;
    private int aboveWide = 1;
    private int panelX;
    private int depthEnd;
    private int showTop;
    private int showFits = 1;

    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "program/seismic_slices",
            new Colours(0xFFFFCC33, 0xFFD9D9D9, 0xFFF7F8FA, 0xFFFFFFFF, 0xFF161616, 0xFF7A7A7A, 0xFF4E4E54));
    /* The top of the deep rock: below it the stone is deepslate. */
    private static final int DEEP = 0;
    private static final int TICK = 4;
    private static final int LABEL_H = 9;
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
        firstKind = 0;
    }

    /** The height the view from above cuts at, as the slider is being moved, or {@code depth} when it is not. */
    int shownDepth(final int depth) {
        return dragging && dragDepth != Integer.MIN_VALUE ? dragDepth : depth;
    }

    /**
     * Draws them in the window's content at {@code x, y}, {@code width} by {@code height}; what a name has no room to
     * say goes into {@code cut}.
     */
    void render(final GuiGraphics g, final Font font, final int x, final int y, final int width, final int height,
                final SurveyView survey, final int depth, final int sideAt, final Set<String> hidden,
                final OsSkin skin, final CutWords cut) {
        final int accent = Tones.of(skin).accent();
        paint(survey, hidden);
        sideTall = sideH(height);
        aboveWide = aboveSize(width, height);
        panelX = slicesPanelX(width, height);
        depthEnd = depthBottom(height);
        showTop = showY(height);
        showFits = showRows(height);
        final int shownDepth = shownDepth(depth);
        // The side, through one z: its heights on the left, its x and what it is under it.
        final int sx = x + SIDE_X;
        final int sy = y + SIDE_Y;
        side.draw(g, sx, sy, SIDE_W, sideTall);
        g.renderOutline(sx - 1, sy - 1, SIDE_W + 2, sideTall + 2, skin.dim());
        final int depthRow = sy + (survey.top() - shownDepth) * sideTall / survey.layers();
        g.fill(sx, depthRow, sx + SIDE_W, depthRow + 1, accent);
        for (final int y0 : new int[] {survey.top(), 0, SurveyView.BOTTOM}) {
            final int row = sy + (survey.top() - y0) * sideTall / survey.layers();
            final String label = GameText.resolve(SeismicViewerTexts.EDGE_Y.with(y0));
            g.fill(sx - TICK, row, sx, row + 1, skin.dim());
            Draw.text(g, font, label, sx - TICK - 2 - font.width(label), row - 4, skin.dim());
        }
        xTicks(g, font, survey, sx, sy + sideTall, SIDE_W, skin);
        cut.draw(g, font, GameText.resolve(SeismicViewerTexts.SIDE_CAPTION.with(sideAt)), sx,
                sy + sideTall + CAPTION_DY, ABOVE_X - SIDE_X - 6, skin.text());
        // From above, at one height: its z on the right, its x under it, the side's cut in yellow.
        final int ax = x + ABOVE_X;
        final int ay = y + ABOVE_Y;
        above.draw(g, ax, ay, aboveWide, aboveWide);
        g.renderOutline(ax - 1, ay - 1, aboveWide + 2, aboveWide + 2, skin.dim());
        final int line = ay + (sideAt - survey.z0()) * aboveWide / survey.side();
        g.fill(ax, line, ax + aboveWide, line + 1, PALETTE.get().yellow());
        for (final int t : TICKS) {
            final int z = survey.z0() + t * (survey.side() - 1) / 2;
            final int row = ay + t * aboveWide / 2;
            g.fill(ax + aboveWide, row, ax + aboveWide + TICK, row + 1, skin.dim());
            // Small, as the x under the pictures: far from the world's middle a z has six signs of its own.
            Texts.small(g, font, Integer.toString(z), ax + aboveWide + TICK + 2, row - 3, skin.dim());
        }
        xTicks(g, font, survey, ax, ay + aboveWide, aboveWide, skin);
        TabbedWindowLook.heading(g, font, GameText.resolve(SeismicViewerTexts.ABOVE_CAPTION.with(shownDepth)), ax,
                ay + aboveWide + CAPTION_DY, skin.text());
        Texts.small(g, font, GameText.resolve(SeismicViewerTexts.YELLOW_LINE), ax, ay + aboveWide + YELLOW_DY,
                skin.dim());
        depthSlider(g, font, x, y, survey, shownDepth, skin);
        filters(g, font, x, y, right(width), survey, hidden, skin, cut);
    }

    /** Whether the pointer is over the ores to show, whose list the wheel moves. */
    boolean overFilters(final double mx, final double my, final int x, final int y) {
        return mx >= x + panelX && my >= y + showTop;
    }

    /** Moves the ores to show by {@code step}. */
    void scrollFilters(final int step) {
        firstKind = Math.max(0, firstKind + step);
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
        if (in(mx, my, x + SIDE_X, y + SIDE_Y, SIDE_W, sideTall)) {
            toDepth.accept(survey.top() - (int) ((my - y - SIDE_Y) * survey.layers() / sideTall));
            return true;
        }
        if (in(mx, my, x + ABOVE_X, y + ABOVE_Y, aboveWide, aboveWide)) {
            toSide.accept(survey.z0() + (int) ((my - y - ABOVE_Y) * survey.side() / aboveWide));
            return true;
        }
        for (int i = 0; i < Math.min(showFits, survey.kinds().size() - firstKind); i++) {
            final int rowY = y + showTop + SHOW_ROW0 + i * SHOW_PITCH;
            if (in(mx, my, x + panelX, rowY - 2, len(150), SHOW_PITCH)) {
                toggle.accept(firstKind + i);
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
        if (in(mx, my, x + ABOVE_X, y + ABOVE_Y, aboveWide, aboveWide) && aboveReply != null) {
            final int col = (int) ((mx - x - ABOVE_X) * survey.side() / aboveWide);
            final int row = (int) ((my - y - ABOVE_Y) * survey.side() / aboveWide);
            wx = survey.x0() + col;
            wy = depth;
            wz = survey.z0() + row;
            id = idAt(aboveReply, col, row);
        } else if (in(mx, my, x + SIDE_X, y + SIDE_Y, SIDE_W, sideTall) && sideReply != null) {
            final int col = (int) ((mx - x - SIDE_X) * survey.side() / SIDE_W);
            final int row = (int) ((my - y - SIDE_Y) * survey.layers() / sideTall);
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
        final Tones c = Tones.of(skin);
        final int px = x + panelX;
        TabbedWindowLook.heading(g, font, GameText.resolve(SeismicViewerTexts.DEPTH), px, y + PANEL_TITLE_Y,
                skin.text());
        final int top = y + DEPTH_TOP;
        final int bottom = y + depthEnd;
        g.fill(px, top, px + SLIDER_W, bottom, c.track());
        g.renderOutline(px, top, SLIDER_W, bottom - top, c.line());
        final int knob = top + (survey.top() - depth) * (bottom - top) / survey.layers();
        for (final int y0 : new int[] {survey.top(), 0, SurveyView.BOTTOM}) {
            final int row = top + (survey.top() - y0) * (bottom - top) / survey.layers();
            // The depth's own number stands in for a mark it lies over.
            if (Math.abs(row - knob) > LABEL_H) {
                Draw.text(g, font, GameText.resolve(SeismicViewerTexts.EDGE_Y.with(y0)), px + SLIDER_W + 6, row - 4,
                        skin.dim());
            }
        }
        g.fill(px - 3, knob - 2, px + SLIDER_W + 3, knob + 2, c.accent());
        Draw.text(g, font, GameText.resolve(SeismicViewerTexts.EDGE_Y.with(depth)), px + SLIDER_W + 6, knob - 4,
                skin.text());
    }

    /* The ores to show, each ticked or not, its colour and its name; as many as fit, the wheel over them for more. */
    private void filters(final GuiGraphics g, final Font font, final int x, final int y, final int right,
                         final SurveyView survey, final Set<String> hidden, final OsSkin skin, final CutWords cut) {
        final Tones c = Tones.of(skin);
        final int px = x + panelX;
        final int kinds = survey.kinds().size();
        firstKind = Math.max(0, Math.min(firstKind, kinds - showFits));
        TabbedWindowLook.heading(g, font, GameText.resolve(SeismicViewerTexts.SHOW), px, y + showTop, skin.text());
        final int nameX = px + 2 * SWATCH + 9;
        final int nameW = x + right - nameX - (kinds > showFits ? SeismicListBar.ROOM : 0);
        SeismicListBar.draw(g, x + right, y + showTop + SHOW_ROW0, showFits * SHOW_PITCH, kinds, showFits, firstKind,
                c.track(), c.accent());
        for (int i = 0; i < Math.min(showFits, kinds - firstKind); i++) {
            final String kind = survey.kinds().get(firstKind + i);
            final int rowY = y + showTop + SHOW_ROW0 + i * SHOW_PITCH;
            g.renderOutline(px, rowY, SWATCH, SWATCH, skin.dim());
            if (!hidden.contains(kind)) {
                g.fill(px + 2, rowY + 2, px + SWATCH - 2, rowY + SWATCH - 2, c.accent());
            }
            g.fill(px + SWATCH + 4, rowY, px + 2 * SWATCH + 4, rowY + SWATCH, SeismicOres.colour(kind));
            cut.draw(g, font, SeismicOres.name(kind), nameX, rowY, nameW, skin.text());
        }
    }

    /* The x of a slice's left edge, middle and right edge, under it. */
    private static void xTicks(final GuiGraphics g, final Font font, final SurveyView survey, final int left,
                               final int bottom, final int width, final OsSkin skin) {
        for (final int t : TICKS) {
            final int xx = left + t * width / 2;
            final String label = grouped(survey.x0() + t * (survey.side() - 1) / 2);
            g.fill(xx, bottom, xx + 1, bottom + TICK, skin.dim());
            Texts.small(g, font, label, xx - Texts.smallWidth(font, label) / 2, bottom + TICK + 1, skin.dim());
        }
    }

    private boolean inSlider(final double mx, final double my, final int x, final int y) {
        return in(mx, my, x + panelX - 4, y + DEPTH_TOP - 3, SLIDER_W + 8, depthEnd - DEPTH_TOP + 6);
    }

    private int depthAt(final double my, final int y, final SurveyView survey) {
        final double share = (my - y - DEPTH_TOP) / Math.max(1, depthEnd - DEPTH_TOP);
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

    /* The slices' own colours: the side's cut, the unknown's hatching and the rock and the air. */
    private record Colours(int yellow, int hatchA, int hatchB, int sky, int cave, int stone, int deepslate) {
    }
}
