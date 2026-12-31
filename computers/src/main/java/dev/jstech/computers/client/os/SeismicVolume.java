/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.operation.payload.SupercomputerAppReplyPayload;
import dev.jstech.computers.seismic.SurveyView;
import dev.jstech.core.client.gui.viewport.CellLook;
import dev.jstech.core.client.gui.viewport.Viewport3D;
import dev.jstech.core.client.gui.viewport.ViewportLook;
import dev.jstech.core.client.gui.viewport.ViewportScene;
import dev.jstech.core.gui.viewport.Orbit3D;
import dev.jstech.core.gui.viewport.ViewState;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * The Seismic Viewer's volume in 3D (computers/docs/design/servers-and-racks.md): once a survey is imaged whole, its
 * ore bodies in the box of ground they lie in, its edges named by their coordinates and north marked; while it is
 * imaged, the ground's outside as the survey found it, top down, a yellow line at the layer reached and the ground
 * below it hatched, not known yet.
 */
@PaletteHolder
final class SeismicVolume {

    private final ViewportScene scene = new ViewportScene();
    private final Viewport3D view;
    private String built = "";
    private String camera = "";
    /* Whether a survey just shown waits for the view to be placed to be fitted in it, and the box it lies in. */
    private boolean toFit;
    private boolean dark;
    private int scale = 1;
    private double boxSide = 1.0;
    private double boxLayers = 1.0;

    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "program/seismic_volume",
            new Colours(0xFFF7F8FA, 0xFFA08A66, 0x80E3D6BF, 0xFF5A6470, 0xFFFFCC33));
    /* The same on a system in the dark. */
    private static final Palette<Colours> DARK = Palettes.declare(JsComputers.MODID, "program/seismic_volume_dark",
            new Colours(0xFF17191D, 0xFFB79F78, 0x80443A28, 0xFFB4BCC8, 0xFFFFCC33));
    private static final double TOP_PLANE = 0.02;
    private static final int NORTH_ABOVE = 4;
    private static final double LABEL_OUT = 3.0;

    SeismicVolume() {
        this.view = new Viewport3D(scene, new Orbit3D.State(32, 70, 32, 35.0, 30.0, 140.0, 50.0)).look(lookOf(false))
                .showsHover(false);
    }

    /** The 3D view, which the window places and hands its presses to. */
    Viewport3D view() {
        return view;
    }

    /**
     * Fills the scene again when what it shows changed: the survey's ores while it is whole, or the ground's outside
     * ({@code shell}, the computer's answer) while it is imaged; the ores of {@code hidden} left out, and in the dark
     * when the system is.
     */
    void update(final SurveyView survey, @Nullable final SupercomputerAppReplyPayload shell, final Set<String> hidden,
                final boolean darkNow) {
        final String key = survey.id() + ":" + survey.imaged() + ":" + survey.reached() + ":" + hidden
                + ":" + (shell == null ? 0 : shell.numbers().size()) + ":" + darkNow;
        if (key.equals(built)) {
            return;
        }
        if (dark != darkNow) {
            dark = darkNow;
            view.look(lookOf(darkNow));
        }
        final boolean first = built.isEmpty();
        built = key;
        scene.clear();
        if (survey.whole() || shell == null) {
            ores(survey, hidden);
        } else {
            shell(survey, shell);
        }
        // A wide square's outside is read every few blocks, and drawn that much smaller than its ore is.
        final int step = survey.whole() || shell == null ? 1 : step(shell);
        edges(survey, step);
        scene.touched();
        if (first || step != scale) {
            this.scale = step;
            this.boxSide = (double) survey.side() / step;
            this.boxLayers = (double) survey.layers() / step;
            this.toFit = true;
        }
    }

    /**
     * Places the view at {@code x, y}, {@code width} by {@code height}, and, the first time a survey is shown, puts the
     * whole box of its ground in it, its top with its names and north too: fitted to the ore alone the camera would
     * stand as low as the ore lies.
     */
    void place(final int x, final int y, final int width, final int height) {
        view.setBounds(x, y, width, height);
        if (toFit) {
            toFit = false;
            view.camera().fit(-LABEL_OUT, 0, -LABEL_OUT, boxSide + LABEL_OUT, boxLayers + NORTH_ABOVE + LABEL_OUT,
                    boxSide + LABEL_OUT, width / (double) Math.max(1, height));
            ViewState.read(camera).ifPresent(view::restore);
        }
    }

    /** Puts the camera where a view file left it, once the scene it looks at is filled. */
    void restoreLater(final String written) {
        this.camera = written;
        this.built = "";
    }

    /** Where the camera stands. */
    String camera() {
        return view.state().write();
    }

    /** Stands the camera where somebody else at the machine turned it, now and once the scene is filled. */
    void look(final String written) {
        this.camera = written;
        ViewState.read(written).ifPresent(view::restore);
    }

    /** Points the camera at the ore body {@code body}, close. */
    void showBody(final SurveyView survey, final SurveyView.Body body) {
        // Never shown yet, it would be fitted to the whole box as it is placed, and the body asked for lost.
        toFit = false;
        final Orbit3D.State now = view.camera().state();
        view.camera().restore(new Orbit3D.State(body.x() - survey.x0() + 0.5, body.y() - SurveyView.BOTTOM + 0.5,
                body.z() - survey.z0() + 0.5, now.yaw(), now.pitch(), Math.max(12.0, body.spanX() * 3.0), now.fov()));
    }

    /** Lets the view's surface on the graphics card go, as the window closes. */
    void dispose() {
        view.dispose();
    }

    /* The ore blocks imaged, each as the block that reads as its ore. */
    private void ores(final SurveyView survey, final Set<String> hidden) {
        final List<BlockState> shown = new ArrayList<>();
        for (final String kind : survey.kinds()) {
            shown.add(SeismicOres.shown(kind));
        }
        for (final SurveyView.Cell cell : survey.cells()) {
            final String kind = survey.kindId(cell.kind());
            if (cell.kind() < shown.size() && !hidden.contains(kind)) {
                scene.put(cell.x() - survey.x0(), cell.y() - SurveyView.BOTTOM, cell.z() - survey.z0(),
                        shown.get(cell.kind()), CellLook.NORMAL);
            }
        }
        final int layers = survey.layers();
        scene.box(new ViewportScene.Box(0, layers - TOP_PLANE, 0, survey.side(), layers, survey.side(),
                inks(dark).plane(), true, null));
    }

    /*
     * The ground's outside: each column's surface, its skirt down to its lowest neighbour so no gap shows, and the
     * four sides; what lies below the layer reached hatched.
     */
    private void shell(final SurveyView survey, final SupercomputerAppReplyPayload shell) {
        final String[] head = shell.cells(0);
        final int columns = ClusterRows.number(head, 0);
        final int step = Math.max(1, ClusterRows.number(head, 1));
        final int layers = ClusterRows.number(head, 2);
        final List<String> palette = new ArrayList<>();
        for (final String[] row : ClusterRows.of(shell, "P")) {
            palette.add(ClusterRows.word(row, 1));
        }
        final List<Integer> numbers = shell.numbers();
        if (columns <= 0 || numbers.size() < columns * columns + 4 * columns * layers) {
            return;
        }
        final int[][] surface = new int[columns][columns];
        final BlockState[][] tops = new BlockState[columns][columns];
        final boolean[][] known = new boolean[columns][columns];
        for (int j = 0; j < columns; j++) {
            for (int i = 0; i < columns; i++) {
                final int packed = numbers.get(j * columns + i);
                final String id = word(palette, packed & 0xFFFF);
                surface[i][j] = (packed >>> 16) / step;
                known[i][j] = !id.isEmpty();
                tops[i][j] = state(id);
            }
        }
        for (int j = 0; j < columns; j++) {
            for (int i = 0; i < columns; i++) {
                final int low = Math.min(Math.min(at(surface, i - 1, j), at(surface, i + 1, j)),
                        Math.min(at(surface, i, j - 1), at(surface, i, j + 1)));
                final BlockState skirt = skirt(tops[i][j]);
                for (int y = Math.max(0, Math.min(low, surface[i][j] - 1)); y <= surface[i][j]; y++) {
                    scene.put(i, y, j, y == surface[i][j] ? tops[i][j] : skirt,
                            known[i][j] ? CellLook.NORMAL : CellLook.UNKNOWN);
                }
            }
        }
        int at = columns * columns;
        for (int side = 0; side < 4; side++) {
            for (int c = 0; c < columns; c++) {
                final int x = side < 2 ? c : side == 2 ? 0 : columns - 1;
                final int z = side < 2 ? (side == 0 ? 0 : columns - 1) : c;
                for (int layer = 0; layer < layers; layer++) {
                    final String id = word(palette, numbers.get(at + layer));
                    final int y = (layers - 1 - layer) / step;
                    if (layer % step == 0 && y <= surface[x][z] && !air(id)) {
                        scene.put(x, y, z, state(id), id.isEmpty() ? CellLook.UNKNOWN : CellLook.NORMAL);
                    }
                }
                at += layers;
            }
        }
        final int reached = (survey.reached() - SurveyView.BOTTOM) / step;
        final int size = columns;
        final int line = inks(dark).layer();
        scene.line(new ViewportScene.Line(0, reached, 0, size, reached, 0, line));
        scene.line(new ViewportScene.Line(size, reached, 0, size, reached, size, line));
        scene.line(new ViewportScene.Line(size, reached, size, 0, reached, size, line));
        scene.line(new ViewportScene.Line(0, reached, size, 0, reached, 0, line));
    }

    /* The view's look: its ground and its labels, on a light system or a dark one. */
    private static ViewportLook lookOf(final boolean dark) {
        final ViewportLook standard = ViewportLook.standard();
        final Colours c = inks(dark);
        return new ViewportLook(ViewportLook.Style.TEXTURED, c.ground(), c.ground(), 0, standard.grid(),
                standard.edge(), standard.picked(), standard.ghostAlpha(), standard.wrong(), c.label(), false, false,
                false);
    }

    private static Colours inks(final boolean dark) {
        return dark ? DARK.get() : PALETTE.get();
    }

    /* The box's edges, the coordinates on them and north, in the scene's blocks of {@code step} world blocks. */
    private void edges(final SurveyView survey, final int step) {
        final Colours c = inks(dark);
        final double side = (double) survey.side() / step;
        final double layers = (double) survey.layers() / step;
        final double[][] corners = {{0, 0}, {side, 0}, {side, side}, {0, side}};
        for (int i = 0; i < 4; i++) {
            final double[] a = corners[i];
            final double[] b = corners[(i + 1) % 4];
            scene.line(new ViewportScene.Line(a[0], 0, a[1], b[0], 0, b[1], c.edge()));
            scene.line(new ViewportScene.Line(a[0], layers, a[1], b[0], layers, b[1], c.edge()));
            scene.line(new ViewportScene.Line(a[0], 0, a[1], a[0], layers, a[1], c.edge()));
        }
        final int x1 = survey.x0() + survey.side() - 1;
        final int z1 = survey.z0() + survey.side() - 1;
        // x along the south edge, z along the east edge, each a little out from the box.
        label(0, layers, side + LABEL_OUT, SeismicViewerTexts.EDGE_X, grouped(survey.x0()), c.label());
        label(side, layers, side + LABEL_OUT, SeismicViewerTexts.EDGE_X, grouped(x1), c.label());
        label(side + LABEL_OUT, layers, 0, SeismicViewerTexts.EDGE_Z, Integer.toString(survey.z0()), c.label());
        label(side + LABEL_OUT, layers, side, SeismicViewerTexts.EDGE_Z, Integer.toString(z1), c.label());
        for (final int y : new int[] {survey.top(), 0, SurveyView.BOTTOM}) {
            if (y <= survey.top()) {
                label(0, (double) (y - SurveyView.BOTTOM) / step, side, SeismicViewerTexts.EDGE_Y,
                        Integer.toString(y), c.label());
            }
        }
        scene.label(new ViewportScene.Label(side / 2, layers + NORTH_ABOVE, -2,
                Component.literal(GameText.resolve(SeismicViewerTexts.NORTH)), c.label()));
    }

    private void label(final double x, final double y, final double z, final TextKey key, final String value,
                       final int colour) {
        scene.label(new ViewportScene.Label(x, y, z, Component.literal(GameText.resolve(key.with(value))), colour));
    }

    private static int step(final SupercomputerAppReplyPayload shell) {
        return Math.max(1, ClusterRows.number(shell.cells(0), 1));
    }

    private static int at(final int[][] surface, final int i, final int j) {
        if (i < 0 || j < 0 || i >= surface.length || j >= surface.length) {
            return 0;
        }
        return surface[i][j];
    }

    private static String word(final List<String> palette, final int index) {
        return index >= 0 && index < palette.size() ? palette.get(index) : "";
    }

    private static boolean air(final String id) {
        return id.endsWith(":air") || id.endsWith(":cave_air") || id.endsWith(":void_air");
    }

    /* The block a ground's id names; stone for one not known yet, which shows hatched. */
    private static BlockState state(final String id) {
        final Block block = id.isEmpty() ? null : SeismicOres.block(id);
        return block == null ? Blocks.STONE.defaultBlockState() : block.defaultBlockState();
    }

    /* What shows under a column's surface where it stands over its neighbour: dirt under grass, else the same. */
    private static BlockState skirt(final BlockState top) {
        return top.is(Blocks.GRASS_BLOCK) || top.is(Blocks.PODZOL) || top.is(Blocks.MYCELIUM)
                ? Blocks.DIRT.defaultBlockState() : top;
    }

    private static String grouped(final int n) {
        return String.format(Locale.ROOT, "%,d", n);
    }

    /* The volume's colours: its ground, the box's edges, its top's plane, the labels and the layer's line. */
    private record Colours(int ground, int edge, int plane, int label, int layer) {
    }
}
