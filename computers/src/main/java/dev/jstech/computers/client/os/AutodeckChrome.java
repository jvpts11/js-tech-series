/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.autodeck.AdkCommands;
import dev.jstech.computers.autodeck.AdkDrawing;
import dev.jstech.computers.autodeck.AutodeckFace;
import dev.jstech.computers.gui.layout.AutodeckLayout;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.gui.viewport.CellHit;
import dev.jstech.core.gui.viewport.Orbit3D;
import dev.jstech.core.guide.TextTable;
import dev.jstech.core.integration.create.CreateIntegration;
import dev.jstech.core.jstechseries.theme.client.JsTechTheme;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3f;

/**
 * Draws one frame of AutodeckCAD's window in its face, and says where its clicks land: the ribbon's tabs and groups or
 * 2002's menus and toolbars or the Exa's rail; the blocks of the inventory; the properties and the bill of materials;
 * the command line's last lines; the status bar; Assist's panel; and, over them, the Send to projector dialog and the
 * Export menu. Made fresh each frame by the window, which keeps the state.
 */
final class AutodeckChrome {

    private final AutodeckApp app;
    private final AutodeckSession session;
    private final GuiGraphics g;
    private final Font font;
    private final AutodeckPalette.Colours c;
    private final int x;
    private final int y;
    private final int w;
    private final int h;
    private final Map<String, AutodeckLayout.Area> areas;

    private static final int ICON = 12;
    private static final float ICON_SCALE = 0.75F;
    /* The window's pictures: the big tools', the small ones' beside a word, 2002's, the layer's arrows, the mark. */
    private static final int BIG_ICON = 12;
    private static final int SMALL_ICON = 7;
    private static final int CLASSIC_ICON = 10;
    private static final int ARROW = 5;
    private static final int MARK = 10;
    /* A block's item in 2002's toolbar box, small enough for its ten pixels. */
    private static final float BOX_ICON_SCALE = 0.5F;
    private static final int DIALOG_W = 210;
    private static final int DIALOG_H = 132;
    /* The menus: wide enough for a picture and a note's words beside it. */
    private static final int MENU_W = 206;

    AutodeckChrome(final AutodeckApp app, final GuiGraphics g, final Font font, final AutodeckPalette.Colours c,
                   final int x, final int y, final int w, final int h, final Map<String, AutodeckLayout.Area> areas,
                   final List<AutodeckApp.Hit> hits) {
        this.app = app;
        this.session = app.session();
        this.g = g;
        this.font = font;
        this.c = c;
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
        this.areas = areas;
    }

    /**
     * The window's face, every part but the view and the command line's input, which the window draws over it, and
     * what stands over the view, which {@link #overlays} draws after them.
     */
    void draw() {
        switch (this.app.face()) {
            case LEGACY -> this.classic();
            case EXA -> this.exa();
            default -> this.ribbon();
        }
    }

    /** What stands over the view, drawn after it: 2002's crosshair, the Exa's words, Frames 11's command line. */
    void overlays() {
        switch (this.app.face()) {
            case LEGACY -> this.crosshair(this.area("view"));
            case EXA -> this.exaWords();
            case ADVANCED -> this.floatingCommand();
            default -> {
                // The ribbons of 2010 and Frames 10 put nothing over the view.
            }
        }
    }

    /** Where Assist's draft {@code index} is drawn, in the window's coordinates. */
    AutodeckLayout.Area draftArea(final int index) {
        final AutodeckLayout.Area right = this.area("right");
        final int top = this.y + right.y() + 64 + index * AutodeckLayout.DRAFT_H;
        return new AutodeckLayout.Area(this.x + right.x() + 5, top, right.w() - 10, AutodeckLayout.DRAFT_H - 14);
    }

    /* The ribbon faces: tabs, the tab's groups, the blocks, the properties and bill, the command lines, the status. */
    private void ribbon() {
        final AutodeckLayout.Area tabs = this.area("tabs");
        final AutodeckLayout.Area ribbon = this.area("ribbon");
        this.fill(tabs, this.c.panel());
        this.fill(ribbon, this.c.panel());
        this.line(tabs.x(), tabs.y() + tabs.h(), tabs.w());
        this.line(ribbon.x(), ribbon.y() + ribbon.h() - 1, ribbon.w());
        // The program's button, with its mark, in its era's colour.
        this.g.fill(this.x + 1, this.y + 1, this.x + 15, this.y + tabs.h(), this.c.brand());
        this.picture("mark", this.x + 3, this.y + 1, MARK);
        int tx = this.x + 18;
        for (final AutodeckApp.Tab tab : AutodeckApp.Tab.values()) {
            final String name = GameText.resolve(tab.words());
            final int tw = this.font.width(name) + 8;
            if (this.app.tab() == tab) {
                this.g.fill(tx, this.y + 1, tx + tw, this.y + tabs.h() + 1, this.c.window());
                this.g.fill(tx, this.y + 1, tx + tw, this.y + 2, this.c.accent());
            }
            this.text(name, tx + 4, this.y + 2, this.app.tab() == tab ? this.c.text() : this.c.dim());
            this.app.hit(tx, this.y, tw, tabs.h(), () -> this.app.tab(tab));
            tx += tw + 2;
        }
        // The network the computer is on, at the tabs' right end, where there is room for it past the last tab.
        final String network = this.session.network();
        final int nw = this.font.width(network);
        if (!network.isEmpty() && this.x + this.w - 4 - nw > tx + 6) {
            this.text(network, this.x + this.w - 4 - nw, this.y + 2, this.c.dim());
        }
        final int gy = this.y + ribbon.y();
        switch (this.app.tab()) {
            case OUTPUT -> this.outputGroups(gy);
            case VIEW -> this.viewGroups(gy);
            case INSERT -> this.fileGroups(gy);
            case PROJECT -> this.projectGroups(gy);
            default -> this.homeGroups(gy);
        }
        this.blocksPanel(this.area("left"));
        this.rightPanel(this.area("right"));
        // Frames 11's command line floats over the view, so it is drawn with what stands over the view.
        if (this.app.face() != AutodeckFace.ADVANCED) {
            final AutodeckLayout.Area cmd = this.area("command");
            this.fill(cmd, this.c.field());
            this.line(cmd.x(), cmd.y(), cmd.w());
            this.history(cmd, 3);
        }
        this.statusBar(this.area("status"));
    }

    /* Frames 11's floating command line: its frame and its last line, around the input the window draws. */
    private void floatingCommand() {
        final AutodeckLayout.Area cmd = this.area("command");
        final int left = this.x + cmd.x();
        final int top = this.y + cmd.y();
        final int inputTop = top + cmd.h() - AutodeckLayout.ROW_H + 1;
        final int right = left + cmd.w();
        final int bottom = top + cmd.h();
        Draw.outline(this.g, left - 1, top - 1, cmd.w() + 2, cmd.h() + 2, this.c.edge());
        this.g.fill(left, top, right, inputTop, this.c.field());
        // The input stands a pixel in from the frame on three sides; those slivers take the field's colour too.
        this.g.fill(left, inputTop, left + 1, bottom, this.c.field());
        this.g.fill(right - 1, inputTop, right, bottom, this.c.field());
        this.g.fill(left, bottom - 1, right, bottom, this.c.field());
        this.history(cmd, 1);
    }

    private void homeGroups(final int gy) {
        final int top = gy + 2;
        final int captionY = gy + AutodeckLayout.RIBBON_H - AutodeckLayout.GROUP_CAPTION_H;
        final TextKey[] captions = {AutodeckTexts.DRAW, AutodeckTexts.MODIFY, AutodeckTexts.LAYERS,
            AutodeckTexts.PALETTE, AutodeckTexts.PROJECTOR};
        for (int i = 0; i < captions.length; i++) {
            final int gx = this.x + AutodeckLayout.groupX(i);
            this.centred(GameText.resolve(captions[i]), gx + AutodeckLayout.GROUP_W[i] / 2, captionY, this.c.dim());
            this.g.fill(gx + AutodeckLayout.GROUP_W[i] - 1, gy + 2, gx + AutodeckLayout.GROUP_W[i],
                    gy + AutodeckLayout.RIBBON_H - 2, this.c.edge());
        }
        // Draw: three big buttons, the tool in use lit.
        final int dx = this.x + AutodeckLayout.groupX(0) + 2;
        this.bigTool(dx, top, AutodeckTexts.BLOCK, AutodeckSession.Tool.BLOCK, Glyph.BLOCK);
        this.bigTool(dx + 27, top, AutodeckTexts.FILL, AutodeckSession.Tool.FILL, Glyph.FILL);
        this.bigTool(dx + 54, top, AutodeckTexts.WALL, AutodeckSession.Tool.WALL, Glyph.WALL);
        // Modify: small words with their pictures, two columns.
        final int mx = this.x + AutodeckLayout.groupX(1) + 4;
        this.small(mx, top, "move_small", AutodeckTexts.MOVE, () -> this.session.typed("MOVE"));
        this.small(mx, top + 9, "copy_small", AutodeckTexts.COPY, () -> this.session.typed("COPY"));
        this.small(mx, top + 18, "mirror_small", AutodeckTexts.MIRROR, () -> this.session.typed("MIRROR X"));
        this.small(mx + 46, top, "rotate_small", AutodeckTexts.ROTATE, () -> this.session.typed("ROTATE 90"));
        this.small(mx + 46, top + 9, "erase_small", AutodeckTexts.ERASE, () -> this.session.typed("ERASE PICKED"));
        // Layers: which layer, stepped by its arrows; and how the others show.
        final int lx = this.x + AutodeckLayout.groupX(2) + 4;
        final AdkDrawing drawing = this.session.drawing();
        this.text(GameText.resolve(AutodeckTexts.LAYER_OF.with(drawing.layer() + 1, Math.max(drawing.layers(),
                drawing.layer() + 1))), lx, top, this.c.text());
        this.picture("up", lx + 72, top, ARROW);
        this.picture("down", lx + 72, top + 4, ARROW);
        this.app.hit(lx + 70, top - 1, 8, 5, () -> this.session.layer(drawing.layer() + 1));
        this.app.hit(lx + 70, top + 4, 8, 5, () -> this.session.layer(drawing.layer() - 1));
        this.check(lx, top + 10, AutodeckTexts.HIDE_ABOVE, drawing.hideAbove(),
                () -> this.session.hideAbove(!drawing.hideAbove()));
        this.check(lx, top + 19, AutodeckTexts.GHOST_BELOW, drawing.ghostBelow(),
                () -> this.session.ghostBelow(!drawing.ghostBelow()));
        // Palette: the block drawn with.
        final int px = this.x + AutodeckLayout.groupX(3) + 4;
        this.text(GameText.resolve(AutodeckTexts.DRAWING_WITH), px, top, this.c.dim());
        final String block = this.session.block();
        if (block != null) {
            this.icon(block, px, top + 11);
            this.text(this.clip(AutodeckSession.nameOf(block), AutodeckLayout.GROUP_W[3] - 22), px + 15, top + 13,
                    this.c.text());
        } else {
            this.text(GameText.resolve(AutodeckTexts.NO_BLOCK_YET), px, top + 13, this.c.dim());
        }
        // Projector: Send to projector, with the projector, and how many the cable reaches.
        final int sx = this.x + AutodeckLayout.groupX(4) + 3;
        this.sendButton(sx, top, AutodeckLayout.GROUP_W[4] - 8);
        this.text(GameText.resolve(AutodeckTexts.ON_CABLE.with(this.session.projectors().size())), sx + 2, top + 19,
                this.c.dim());
    }

    private void outputGroups(final int gy) {
        final int top = gy + 3;
        this.bigButton(this.x + 4, top, AutodeckTexts.PLOT, Glyph.PLOT, this.app::plot, false);
        this.bigButton(this.x + 34, top, AutodeckTexts.EXPORT, Glyph.EXPORT, this.app::openExport,
                this.app.exporting());
        final List<String> caption = TextTable.wrap(GameText.resolve(AutodeckTexts.BOM_TO_TEXT), 110,
                this.font::width);
        for (int i = 0; i < caption.size(); i++) {
            this.text(caption.get(i), this.x + 70, top + i * 9, i == 0 ? this.c.text() : this.c.dim());
        }
        this.app.hit(this.x + 68, top, 112, 18, this.app::plot);
    }

    private void viewGroups(final int gy) {
        final int top = gy + 3;
        final Orbit3D camera = this.app.view().camera();
        this.small(this.x + 6, top, "fit", AutodeckTexts.FIT, () -> this.app.view().fit());
        this.small(this.x + 6, top + 10, "front", AutodeckTexts.FRONT, () -> camera.preset(Orbit3D.Preset.FRONT));
        this.small(this.x + 66, top, "top", AutodeckTexts.TOP, () -> camera.preset(Orbit3D.Preset.TOP));
        this.small(this.x + 66, top + 10, "isometric", AutodeckTexts.ISOMETRIC,
                () -> camera.preset(Orbit3D.Preset.ISOMETRIC));
        this.check(this.x + 140, top, AutodeckTexts.STRAIGHT_ON, this.app.straightOn(), this.app::toggleOrtho);
        this.centred(GameText.resolve(AutodeckTexts.VIEWS), this.x + 80,
                gy + AutodeckLayout.RIBBON_H - AutodeckLayout.GROUP_CAPTION_H, this.c.dim());
    }

    private void fileGroups(final int gy) {
        final int top = gy + 3;
        this.small(this.x + 6, top, "open", AutodeckTexts.OPEN, this.app::chooseOpen);
        this.small(this.x + 6, top + 10, "save", AutodeckTexts.SAVE, this.app::save);
        this.centred(GameText.resolve(AutodeckTexts.FILE), this.x + 30,
                gy + AutodeckLayout.RIBBON_H - AutodeckLayout.GROUP_CAPTION_H, this.c.dim());
    }

    private void projectGroups(final int gy) {
        final int top = gy + 3;
        this.sendButton(this.x + 4, top, 84);
        this.button(this.x + 92, top, 110, 16, GameText.resolve(AutodeckTexts.REQUEST), false,
                this.session::requestShort);
    }

    /* 2002's face: menus, toolbars, the left rail, the tool palette and bill on the right, a white command window. */
    private void classic() {
        final AutodeckLayout.Area menu = this.area("menu");
        final AutodeckLayout.Area bar = this.area("toolbar");
        this.fill(menu, this.c.panel());
        this.fill(bar, this.c.window());
        int mx = this.x + 3;
        for (final TextKey key : AutodeckTexts.MENUS) {
            final String name = GameText.resolve(key);
            final int tw = this.font.width(name) + 8;
            this.text(name, mx + 4, this.y + 2, this.c.text());
            if (key == AutodeckTexts.MENU_FILE) {
                this.app.hit(mx, this.y, tw, menu.h(), this.app::openFileMenu);
            } else if (key == AutodeckTexts.MENU_PROJECT) {
                this.app.hit(mx, this.y, tw, menu.h(), this.app::openSend);
            }
            mx += tw;
        }
        final Glyph[] tools = {Glyph.BLOCK, Glyph.FILL, Glyph.WALL, Glyph.COPY, Glyph.MOVE, Glyph.MIRROR,
            Glyph.ROTATE, Glyph.ERASE, Glyph.SEND};
        int bx = this.x + 3;
        for (final Glyph tool : tools) {
            this.toolIcon(bx, this.y + bar.y() + 1, tool);
            bx += 13;
        }
        final AdkDrawing drawing = this.session.drawing();
        // The layer's box with the layer's colour before its name, and the block's with the block, as 2002's had.
        final int boxY = this.y + bar.y() + 2;
        this.box(bx + 6, boxY, 70, 10);
        this.g.fill(bx + 8, boxY + 2, bx + 14, boxY + 8, this.c.edge());
        Draw.outline(this.g, bx + 8, boxY + 2, 6, 6, this.c.text());
        this.text(GameText.resolve(AutodeckTexts.LAYER_CAPS.with(drawing.layer() + 1)), bx + 17, boxY + 1,
                this.c.text());
        this.app.hit(bx + 6, boxY, 70, 10, () -> this.session.layer(drawing.layer() + 1 >= 64 ? 0
                : drawing.layer() + 1));
        final String block = this.session.block();
        this.box(bx + 80, boxY, 80, 10);
        if (block != null) {
            this.icon(block, bx + 82, boxY + 1, BOX_ICON_SCALE);
            this.text(this.clip(AutodeckSession.nameOf(block), 66), bx + 92, boxY + 1, this.c.text());
        }
        final AutodeckLayout.Area rail = this.area("rail");
        this.fill(rail, this.c.window());
        final Glyph[] side = {Glyph.BLOCK, Glyph.FILL, Glyph.WALL, Glyph.COPY, Glyph.MIRROR, Glyph.ROTATE,
            Glyph.ERASE};
        for (int i = 0; i < side.length; i++) {
            this.toolIcon(this.x + rail.x() + 1, this.y + rail.y() + 2 + i * 13, side[i]);
        }
        final AutodeckLayout.Area tabs = this.area("model_tabs");
        this.fill(tabs, this.c.window());
        this.text(GameText.resolve(AutodeckTexts.MODEL), this.x + tabs.x() + 4, this.y + tabs.y() + 1, this.c.text());
        this.text(GameText.resolve(AutodeckTexts.LAYOUT), this.x + tabs.x() + 38, this.y + tabs.y() + 1,
                this.c.dim());
        final AutodeckLayout.Area right = this.area("right");
        this.fill(right, this.c.window());
        this.titleBar(right.x(), right.y(), right.w(), AutodeckTexts.TOOL_PALETTES);
        final int listH = this.inventory(right.x() + 2, right.y() + 12, right.w() - 4, 5);
        final int billY = right.y() + 14 + listH;
        this.titleBar(right.x(), billY, right.w(), AutodeckTexts.BOM_CASE);
        this.bill(right.x() + 3, billY + 12, right.w() - 6);
        final AutodeckLayout.Area cmd = this.area("command");
        this.fill(cmd, this.c.field());
        Draw.outline(this.g, this.x + cmd.x(), this.y + cmd.y(), cmd.w(), cmd.h(), this.c.edge());
        this.history(cmd, 2);
        final AutodeckLayout.Area status = this.area("status");
        this.fill(status, this.c.window());
        final CellHit hover = this.session.hover();
        final String at = hover == null ? "0.0000, 0.0000, 0.0000" : String.format("%d.0000, %d.0000, %d.0000",
                hover.nextX(), hover.nextY(), hover.nextZ());
        this.text(at, this.x + 3, this.y + status.y() + 2, this.c.text());
        final TextKey[] toggles = {AutodeckTexts.SNAP, AutodeckTexts.GRID, AutodeckTexts.ORTHO, AutodeckTexts.POLAR,
            AutodeckTexts.OSNAP, AutodeckTexts.LWT, AutodeckTexts.MODEL_CAPS};
        int sx = this.x + 120;
        for (final TextKey toggle : toggles) {
            final String word = GameText.resolve(toggle);
            final int tw = this.font.width(word) + 6;
            this.box(sx, this.y + status.y() + 1, tw, 9);
            this.text(word, sx + 3, this.y + status.y() + 2, this.c.text());
            if (toggle == AutodeckTexts.ORTHO) {
                this.app.hit(sx, this.y + status.y(), tw, 10, this.app::toggleOrtho);
            }
            sx += tw + 2;
        }
    }

    /* The Exa's face: the rail of tools, the volume's words, the bill as a strip, and Assist. */
    private void exa() {
        final AutodeckLayout.Area rail = this.area("rail");
        this.fill(rail, this.c.panel());
        final Glyph[] tools = {Glyph.BLOCK, Glyph.FILL, Glyph.WALL, Glyph.COPY, Glyph.MIRROR, Glyph.ROTATE,
            Glyph.ERASE, Glyph.SEND};
        for (int i = 0; i < tools.length; i++) {
            final int ty = this.y + rail.y() + 6 + i * (AutodeckLayout.RAIL_TOOL + 2);
            final boolean lit = tools[i].tool() == this.session.tool() && tools[i].tool() != null;
            if (lit) {
                this.g.fill(this.x + rail.x(), ty - 1, this.x + rail.x() + 2, ty + AutodeckLayout.RAIL_TOOL - 1,
                        this.c.accent());
            }
            this.picture(tools[i].picture(), this.x + rail.x() + 6, ty + 3, BIG_ICON);
            final Glyph tool = tools[i];
            this.app.hit(this.x + rail.x(), ty, rail.w(), AutodeckLayout.RAIL_TOOL, () -> this.act(tool));
        }
        final AdkDrawing drawing = this.session.drawing();
        final AutodeckLayout.Area strip = this.area("strip");
        this.fill(strip, this.c.panel());
        int sx = this.x + strip.x() + 4;
        for (final Map.Entry<String, Integer> material : drawing.materials().entrySet()) {
            final long have = this.session.stock().getOrDefault(material.getKey(), 0L);
            final String words = GameText.resolve(AutodeckTexts.OF_STOCK.with(JsTechTheme.fmt(material.getValue()),
                    JsTechTheme.fmt(have)));
            if (sx + 14 + this.font.width(words) > this.x + strip.x() + strip.w()) {
                break;
            }
            this.icon(material.getKey(), sx, this.y + strip.y());
            this.text(words, sx + 13, this.y + strip.y() + 2, have >= material.getValue() ? this.c.good()
                    : this.c.bad());
            sx += 20 + this.font.width(words);
        }
        this.assist(this.area("right"));
    }

    /* The Exa's words over its volume: the layer worked on, and how many blocks the drawing holds and its size. */
    private void exaWords() {
        final AutodeckLayout.Area view = this.area("view");
        final AdkDrawing drawing = this.session.drawing();
        final int[] box = drawing.bounds();
        this.text(GameText.resolve(AutodeckTexts.EXA_LAYER.with(drawing.layer() + 1, Math.max(drawing.layers(),
                drawing.layer() + 1))), this.x + view.x() + 12, this.y + view.y() + 10, this.c.accent());
        this.text(GameText.resolve(AutodeckTexts.EXA_SIZE.with(drawing.count(), box[3] - box[0] + 1,
                box[4] - box[1] + 1, box[5] - box[2] + 1)), this.x + view.x() + 12, this.y + view.y() + 20,
                this.c.dim());
    }

    private void assist(final AutodeckLayout.Area right) {
        this.fill(right, this.c.panel());
        final int ax = this.x + right.x() + 5;
        int ay = this.y + right.y() + 5;
        this.text(GameText.resolve(AutodeckTexts.ASSIST), ax, ay, this.c.accent());
        ay += 11;
        this.g.fill(ax - 1, ay - 1, ax + right.w() - 9, ay + 30, this.c.edge());
        this.g.fill(ax, ay, ax + right.w() - 10, ay + 29, this.c.field());
        final String said = this.app.sentence().isEmpty() ? GameText.resolve(AutodeckTexts.ASSIST_HINT)
                : this.app.sentence();
        final List<String> lines = TextTable.wrap(said, right.w() - 14, this.font::width);
        for (int i = 0; i < Math.min(3, lines.size()); i++) {
            this.text(lines.get(i), ax + 2, ay + 2 + i * 9, this.app.sentence().isEmpty() ? this.c.dim()
                    : this.c.text());
        }
        ay += 36;
        this.text(GameText.resolve(AutodeckTexts.THREE_DRAFTS), ax, ay, this.c.dim());
        for (int i = 0; i < this.session.drafts().size(); i++) {
            final AutodeckLayout.Area slot = this.draftArea(i);
            final boolean chosen = i == this.app.chosenDraft();
            Draw.outline(this.g, slot.x() - 1, slot.y() - 1, slot.w() + 2, slot.h() + 12, chosen ? this.c.accent()
                    : this.c.edge());
            final AdkDrawing draft = this.session.drafts().get(i);
            final String stone = draft.materials().keySet().stream().findFirst()
                    .map(AutodeckSession::nameOf).orElse("");
            this.text(this.clip(stone, slot.w() / 2), slot.x() + 2, slot.y() + slot.h() + 1, this.c.text());
            final long lacking = i < this.session.draftShort().size() ? this.session.draftShort().get(i) : 0L;
            final String price = GameText.resolve(lacking == 0 ? AutodeckTexts.IN_STOCK.text()
                    : AutodeckTexts.DRAFT_SHORT.with(lacking));
            this.text(price, slot.x() + slot.w() - this.font.width(price) - 2, slot.y() + slot.h() + 1,
                    lacking == 0 ? this.c.good() : this.c.bad());
            final int index = i;
            this.app.hit(slot.x(), slot.y() + slot.h(), slot.w(), 11, () -> this.app.chooseDraft(index));
        }
        final int by = this.y + right.y() + right.h() - 30;
        if (!this.session.drafts().isEmpty()) {
            this.button(ax, by, right.w() - 10, 12, GameText.resolve(AutodeckTexts.USE_DRAFT), true,
                    this.app::useDraft);
        }
        this.text(GameText.resolve(AutodeckTexts.THEN_SEND), ax, by + 16, this.c.dim());
        this.app.hit(ax, by + 15, right.w() - 10, 10, this.app::openSend);
    }

    /** The Send to projector dialog over the view, as it stands. */
    void sendDialog(final int turn, final boolean mirrored, final boolean layerByLayer, final boolean missingOnly,
                    final int chosen) {
        final AutodeckLayout.Area view = this.area("view");
        final int dx = this.x + view.x() + Math.max(4, (view.w() - DIALOG_W) / 2);
        final int dy = this.y + view.y() + Math.max(4, (view.h() - DIALOG_H) / 2);
        this.app.hit(this.x, this.y, this.w, this.h, () -> { });
        this.g.fill(dx - 1, dy - 1, dx + DIALOG_W + 1, dy + DIALOG_H + 1, this.c.edge());
        this.g.fill(dx, dy, dx + DIALOG_W, dy + DIALOG_H, this.c.panel());
        this.text(GameText.resolve(AutodeckTexts.SEND_TITLE), dx + 4, dy + 3, this.c.text());
        this.text("x", dx + DIALOG_W - 8, dy + 3, this.c.dim());
        this.app.hit(dx + DIALOG_W - 10, dy, 10, 11, this.app::closeDialogs);
        this.line(dx - this.x, dy + 12 - this.y, DIALOG_W);
        int ly = dy + 15;
        this.text(GameText.resolve(AutodeckTexts.ON_THIS_CABLE), dx + 4, ly, this.c.dim());
        ly += 10;
        if (this.session.projectors().isEmpty()) {
            final List<String> none = TextTable.wrap(GameText.resolve(AutodeckTexts.NONE_ON_CABLE), DIALOG_W - 10,
                    this.font::width);
            for (final String part : none) {
                this.text(part, dx + 4, ly, this.c.bad());
                ly += 9;
            }
        }
        for (int i = 0; i < Math.min(2, this.session.projectors().size()); i++) {
            final int index = i;
            if (i == chosen) {
                this.g.fill(dx + 2, ly - 1, dx + DIALOG_W - 2, ly + 18, this.c.select());
                this.g.fill(dx + 2, ly - 1, dx + 3, ly + 18, this.c.accent());
            }
            final int side = this.app.face() == AutodeckFace.LEGACY ? CLASSIC_ICON : BIG_ICON;
            this.picture(Glyph.SEND.picture(), dx + 4 + (BIG_ICON - side) / 2, ly + 2 + (BIG_ICON - side) / 2, side);
            this.text(GameText.resolve(AutodeckTexts.STRUCTURE_PROJECTOR), dx + 20, ly, this.c.text());
            this.text(GameText.resolve(where(this.session.projectorWhere().get(i))), dx + 20, ly + 9, this.c.dim());
            this.app.hit(dx + 2, ly - 1, DIALOG_W - 4, 19, () -> this.app.chooseProjector(index));
            ly += 20;
        }
        ly = Math.max(ly, dy + 47) + 2;
        this.text(GameText.resolve(AutodeckTexts.TURN), dx + 4, ly, this.c.dim());
        final String[] degrees = {"0", "90", "180", "270"};
        for (int i = 0; i < degrees.length; i++) {
            final int value = i;
            this.radio(dx + 44 + i * 38, ly, degrees[i], turn == i, () -> this.app.toggleTurn(value));
        }
        ly += 10;
        this.text(GameText.resolve(AutodeckTexts.MIRROR_LABEL), dx + 4, ly, this.c.dim());
        this.check(dx + 44, ly, AutodeckTexts.MIRRORED, mirrored, this.app::toggleMirrored);
        ly += 10;
        this.text(GameText.resolve(AutodeckTexts.SHOW), dx + 4, ly, this.c.dim());
        this.radio(dx + 44, ly, GameText.resolve(AutodeckTexts.EVERY_LAYER), !layerByLayer,
                () -> this.app.showEvery(true));
        this.radio(dx + 122, ly, GameText.resolve(AutodeckTexts.LAYER_BY_LAYER), layerByLayer,
                () -> this.app.showEvery(false));
        ly += 10;
        this.check(dx + 44, ly, AutodeckTexts.ONLY_MISSING, missingOnly, this.app::toggleMissingOnly);
        ly += 11;
        final List<String> note = TextTable.wrap(GameText.resolve(AutodeckTexts.SEND_NOTE), DIALOG_W - 10,
                this.font::width);
        for (int i = 0; i < Math.min(2, note.size()); i++) {
            this.text(note.get(i), dx + 4, ly + i * 9, this.c.dim());
        }
        final int by = dy + DIALOG_H - 15;
        this.button(dx + DIALOG_W - 104, by, 48, 12, GameText.resolve(AutodeckTexts.SEND_BUTTON), true,
                this.app::send);
        this.button(dx + DIALOG_W - 52, by, 48, 12, GameText.resolve(AutodeckTexts.CANCEL), false,
                this.app::closeDialogs);
    }

    /** The Export menu, under the Output tab's Export button, or under 2002's File menu. */
    void exportMenu() {
        final int mx = this.x + (this.app.face() == AutodeckFace.LEGACY ? 4 : 34);
        final int my = this.y + (this.app.face() == AutodeckFace.LEGACY ? AutodeckLayout.MENU_H
                : AutodeckLayout.TABS_H + AutodeckLayout.RIBBON_H - 4);
        this.menuRows(mx, my, List.of(
                new Row("adk", AutodeckTexts.EXPORT_ADK, AutodeckTexts.EXPORT_ADK_NOTE, true,
                        () -> this.app.export(AutodeckApp.Export.DRAWING)),
                new Row("schematic", AutodeckTexts.EXPORT_PRINTED, AutodeckTexts.EXPORT_PRINTED_NOTE,
                        CreateIntegration.isLoaded(), () -> this.app.export(AutodeckApp.Export.PRINTED)),
                new Row("schematic", AutodeckTexts.EXPORT_SAVED, AutodeckTexts.EXPORT_SAVED_NOTE,
                        CreateIntegration.isLoaded(), () -> this.app.export(AutodeckApp.Export.SAVED))), true);
    }

    /** 2002's File menu: open, save, and the exports. */
    void fileMenu() {
        this.menuRows(this.x + 4, this.y + AutodeckLayout.MENU_H, List.of(
                new Row(null, AutodeckTexts.OPEN, null, true, () -> {
                    this.app.closeDialogs();
                    this.app.chooseOpen();
                }),
                new Row(null, AutodeckTexts.SAVE, null, true, () -> {
                    this.app.closeDialogs();
                    this.app.save();
                }),
                new Row(null, AutodeckTexts.EXPORT, null, true, () -> {
                    this.app.closeDialogs();
                    this.app.openExport();
                })), false);
    }

    private void menuRows(final int mx, final int my, final List<Row> rows, final boolean createNote) {
        int height = 0;
        for (final Row row : rows) {
            height += row.note() == null ? 11 : 21;
        }
        height += createNote ? 11 : 0;
        this.app.hit(this.x, this.y, this.w, this.h, this.app::closeDialogs);
        this.g.fill(mx - 1, my - 1, mx + MENU_W + 1, my + height + 1, this.c.edge());
        this.g.fill(mx, my, mx + MENU_W, my + height, this.c.panel());
        int ry = my;
        for (final Row row : rows) {
            final int rh = row.note() == null ? 11 : 21;
            final int ink = row.enabled() ? this.c.text() : this.c.dim();
            // A row with a picture has it on the left, its words beside it.
            int wx = mx + 4;
            if (row.picture() != null) {
                final int side = this.app.face() == AutodeckFace.LEGACY ? CLASSIC_ICON : BIG_ICON;
                this.picture(row.picture(), mx + 3, ry + 3, side);
                wx = mx + 6 + BIG_ICON;
            }
            this.text(GameText.resolve(row.title()), wx, ry + 2, ink);
            if (row.note() != null) {
                this.text(this.clip(GameText.resolve(row.note()), MENU_W - 4 - (wx - mx)), wx, ry + 11, this.c.dim());
            }
            if (row.enabled()) {
                this.app.hit(mx, ry, MENU_W, rh, row.action());
            }
            ry += rh;
        }
        if (createNote) {
            this.line(mx - this.x, ry - this.y, MENU_W);
            this.text(this.clip(GameText.resolve(AutodeckTexts.CREATE_ONLY), MENU_W - 8), mx + 4, ry + 2,
                    this.c.warn());
        }
    }

    /* The blocks of the player's inventory, the one drawn with picked, a click choosing another. */
    private void blocksPanel(final AutodeckLayout.Area left) {
        this.fill(left, this.c.panel());
        this.text(GameText.resolve(AutodeckTexts.BLOCKS), this.x + left.x() + 4, this.y + left.y() + 4,
                this.c.text());
        this.text(GameText.resolve(AutodeckTexts.YOUR_INVENTORY), this.x + left.x() + 4, this.y + left.y() + 13,
                this.c.dim());
        final int rows = Math.max(0, (left.h() - 48) / AutodeckLayout.ROW_H);
        this.inventory(left.x() + 1, left.y() + 25, left.w() - 2, rows);
        final List<String> note = TextTable.wrap(GameText.resolve(AutodeckTexts.CLICK_COPY), left.w() - 8,
                this.font::width);
        for (int i = 0; i < Math.min(2, note.size()); i++) {
            this.text(note.get(i), this.x + left.x() + 4, this.y + left.y() + left.h() - 20 + i * 9, this.c.dim());
        }
    }

    /* Rows of the inventory's blocks from {@code (ax, ay)}, at most {@code rows}; the room they took. */
    private int inventory(final int ax, final int ay, final int aw, final int rows) {
        int ry = this.y + ay;
        int shown = 0;
        for (final Map.Entry<String, Integer> block : AutodeckSession.inventoryBlocks().entrySet()) {
            if (shown >= rows) {
                break;
            }
            final boolean chosen = block.getKey().equals(this.session.block());
            if (chosen) {
                this.g.fill(this.x + ax, ry, this.x + ax + aw, ry + AutodeckLayout.ROW_H, this.c.select());
                this.g.fill(this.x + ax, ry, this.x + ax + 1, ry + AutodeckLayout.ROW_H, this.c.accent());
            }
            this.icon(block.getKey(), this.x + ax + 3, ry);
            final String count = Integer.toString(block.getValue());
            this.text(this.clip(AutodeckSession.nameOf(block.getKey()), aw - 22 - this.font.width(count)),
                    this.x + ax + 17, ry + 3, this.c.text());
            this.text(count, this.x + ax + aw - 3 - this.font.width(count), ry + 3, this.c.dim());
            final String id = block.getKey();
            this.app.hit(this.x + ax, ry, aw, AutodeckLayout.ROW_H, () -> this.session.use(id));
            ry += AutodeckLayout.ROW_H;
            shown++;
        }
        return shown * AutodeckLayout.ROW_H;
    }

    /* The properties of what is drawn, then its bill of materials against the stock. */
    private void rightPanel(final AutodeckLayout.Area right) {
        this.fill(right, this.c.panel());
        final int rx = this.x + right.x() + 4;
        int ry = this.y + right.y() + 4;
        final AdkDrawing drawing = this.session.drawing();
        final int[] box = drawing.bounds();
        this.text(GameText.resolve(AutodeckTexts.PROPERTIES), rx, ry, this.c.text());
        ry += 10;
        ry = this.fact(rx, ry, AutodeckTexts.SELECTION, GameText.resolve(AutodeckTexts.SELECTION_OF.with(
                this.session.picked().size())));
        ry = this.fact(rx, ry, AutodeckTexts.BLOCK_LABEL, this.session.block() == null ? "-"
                : AutodeckSession.nameOf(this.session.block()));
        ry = this.fact(rx, ry, AutodeckTexts.LAYER, GameText.resolve(AutodeckTexts.LAYER_VALUE.with(
                drawing.layer() + 1, Math.max(drawing.layers(), drawing.layer() + 1))));
        ry = this.fact(rx, ry, AutodeckTexts.SIZE, GameText.resolve(AutodeckTexts.SIZE_VALUE.with(
                box[3] - box[0] + 1, box[4] - box[1] + 1, box[5] - box[2] + 1)));
        ry = this.fact(rx, ry, AutodeckTexts.COUNT, Integer.toString(drawing.count()));
        this.g.fill(rx - 2, ry + 1, rx + right.w() - 6, ry + 2, this.c.edge());
        ry += 5;
        this.text(GameText.resolve(AutodeckTexts.BOM), rx, ry, this.c.text());
        this.text(GameText.resolve(AutodeckTexts.AGAINST), rx, ry + 9, this.c.dim());
        this.bill(right.x() + 4, ry + 20 - this.y, right.w() - 8);
    }

    /* The bill of materials from {@code (bx, by)}: each block's need and the stock, what is short, the request. */
    private void bill(final int bx, final int by, final int bw) {
        int ry = this.y + by;
        final int stockX = this.x + bx + bw - 2;
        final int needX = stockX - 34;
        final String need = GameText.resolve(AutodeckTexts.NEED);
        final String stock = GameText.resolve(AutodeckTexts.STOCK);
        this.text(need, needX - this.font.width(need), ry, this.c.dim());
        this.text(stock, stockX - this.font.width(stock), ry, this.c.dim());
        ry += 10;
        int rows = 0;
        for (final Map.Entry<String, Integer> material : this.session.drawing().materials().entrySet()) {
            if (rows++ >= 6) {
                break;
            }
            final Long have = this.session.stock().get(material.getKey());
            this.icon(material.getKey(), this.x + bx, ry - 2);
            this.text(this.clip(AutodeckSession.nameOf(material.getKey()), needX - this.x - bx - 40), this.x + bx + 14,
                    ry, this.c.text());
            final String needWords = JsTechTheme.fmt(material.getValue());
            this.text(needWords, needX - this.font.width(needWords), ry, this.c.text());
            final String haveWords = have == null ? "-" : JsTechTheme.fmt(have);
            this.text(haveWords, stockX - this.font.width(haveWords), ry, have != null && have >= material.getValue()
                    ? this.c.good() : this.c.bad());
            ry += 11;
        }
        final Map<String, Long> missing = this.session.shortOf();
        ry += 3;
        if (this.session.drawing().count() > 0) {
            if (missing.isEmpty()) {
                this.text(GameText.resolve(AutodeckTexts.ALL_IN), this.x + bx, ry, this.c.good());
            } else {
                final Map.Entry<String, Long> first = missing.entrySet().iterator().next();
                this.text(this.clip(GameText.resolve(AutodeckTexts.SHORT.with(first.getValue(),
                        AutodeckSession.nameOf(first.getKey()))), bw), this.x + bx, ry, this.c.bad());
            }
        }
        ry += 11;
        this.button(this.x + bx, ry, bw, 12, GameText.resolve(AutodeckTexts.REQUEST), true,
                this.session::requestShort);
        ry += 15;
        if (this.app.face() != AutodeckFace.LEGACY) {
            final List<String> note = TextTable.wrap(GameText.resolve(AutodeckTexts.OPERATION_NOTE), bw,
                    this.font::width);
            for (int i = 0; i < Math.min(2, note.size()); i++) {
                this.text(note.get(i), this.x + bx, ry + i * 9, this.c.dim());
            }
        }
    }

    private int fact(final int fx, final int fy, final TextKey label, final String value) {
        this.text(GameText.resolve(label), fx, fy, this.c.dim());
        this.text(this.clip(value, 80), fx + 52, fy, this.c.text());
        return fy + 9;
    }

    /* The command line's last lines over its input. */
    private void history(final AutodeckLayout.Area cmd, final int lines) {
        final List<String> said = this.session.said();
        final int from = Math.max(0, said.size() - lines);
        int ly = this.y + cmd.y() + 2;
        for (int i = from; i < said.size(); i++) {
            this.text(this.clip(said.get(i), cmd.w() - 6), this.x + cmd.x() + 3, ly, this.c.text());
            ly += AutodeckLayout.LINE_H + 1;
        }
    }

    /* The ribbons' status bar: the model tabs, the cell under the pointer, and the toggles. */
    private void statusBar(final AutodeckLayout.Area status) {
        this.fill(status, this.c.panel());
        this.line(status.x(), status.y(), status.w());
        this.text(GameText.resolve(AutodeckTexts.MODEL), this.x + 4, this.y + status.y() + 2, this.c.text());
        this.text(GameText.resolve(AutodeckTexts.LAYOUT), this.x + 40, this.y + status.y() + 2, this.c.dim());
        final CellHit hover = this.session.hover();
        if (hover != null) {
            this.text(GameText.resolve(AutodeckTexts.XYZ.with(hover.nextX(), hover.nextY(), hover.nextZ())),
                    this.x + 110, this.y + status.y() + 2, this.c.dim());
        }
        int sx = this.x + this.w - 4;
        final TextKey[] toggles = {AutodeckTexts.ORTHO, AutodeckTexts.SNAP, AutodeckTexts.GRID};
        for (final TextKey toggle : toggles) {
            final String word = GameText.resolve(toggle);
            sx -= this.font.width(word) + 6;
            final boolean lit = toggle != AutodeckTexts.ORTHO || this.app.straightOn();
            if (lit) {
                this.g.fill(sx - 2, this.y + status.y() + 1, sx + this.font.width(word) + 2,
                        this.y + status.y() + status.h() - 1, this.c.select());
            }
            this.text(word, sx, this.y + status.y() + 2, lit ? this.c.accent() : this.c.dim());
            if (toggle == AutodeckTexts.ORTHO) {
                this.app.hit(sx - 2, this.y + status.y(), this.font.width(word) + 4, status.h(),
                        this.app::toggleOrtho);
            }
        }
    }

    /* 2002's crosshair, across the view where the pointer is. */
    private void crosshair(final AutodeckLayout.Area view) {
        final CellHit hover = this.session.hover();
        if (hover == null) {
            return;
        }
        final Vector3f at = this.app.view().camera().project(hover.nextX() + 0.5, hover.nextY(),
                hover.nextZ() + 0.5, view.w(), view.h());
        final int cx = this.x + view.x() + Math.round(at.x);
        final int cy = this.y + view.y() + Math.round(at.y);
        this.g.fill(this.x + view.x(), cy, this.x + view.x() + view.w(), cy + 1, this.c.onAccent());
        this.g.fill(cx, this.y + view.y(), cx + 1, this.y + view.y() + view.h(), this.c.onAccent());
        Draw.outline(this.g, cx - 3, cy - 3, 7, 7, this.c.onAccent());
    }

    private void act(final Glyph tool) {
        switch (tool) {
            case BLOCK -> this.session.tool(AutodeckSession.Tool.BLOCK);
            case FILL -> this.session.tool(AutodeckSession.Tool.FILL);
            case WALL -> this.session.tool(AutodeckSession.Tool.WALL);
            case COPY -> this.session.typed("COPY");
            case MOVE -> this.session.typed("MOVE");
            case MIRROR -> this.session.typed("MIRROR X");
            case ROTATE -> this.session.typed("ROTATE 90");
            case ERASE -> this.session.typed("ERASE PICKED");
            case SEND -> this.app.openSend();
            default -> {
            }
        }
    }

    private void bigTool(final int bx, final int by, final TextKey label, final AutodeckSession.Tool tool,
                         final Glyph glyph) {
        this.bigButton(bx, by, label, glyph, () -> this.session.tool(tool), this.session.tool() == tool);
    }

    private void bigButton(final int bx, final int by, final TextKey label, final Glyph glyph, final Runnable action,
                           final boolean lit) {
        if (lit) {
            this.g.fill(bx, by - 1, bx + 26, by + 25, this.c.select());
            Draw.outline(this.g, bx, by - 1, 26, 26, this.c.accent());
        }
        this.picture(glyph.picture(), bx + 7, by + 1, BIG_ICON);
        this.centred(GameText.resolve(label), bx + 13, by + 15, this.c.text());
        this.app.hit(bx, by - 1, 26, 26, action);
    }

    /* 2002's raised tool button: its picture, ten pixels in XP's colours, on the button, lit when it is in use. */
    private void toolIcon(final int ix, final int iy, final Glyph glyph) {
        final boolean lit = glyph.tool() != null && glyph.tool() == this.session.tool();
        this.g.fill(ix, iy, ix + 12, iy + 12, lit ? this.c.select() : this.c.window());
        Draw.outline(this.g, ix, iy, 12, 12, this.c.edge());
        this.picture(glyph.picture(), ix + 1, iy + 1, CLASSIC_ICON);
        this.app.hit(ix, iy, 12, 12, () -> this.act(glyph));
    }

    /*
     * One of the window's pictures (textures/gui/app/autodeck/<name>/<look>.png), drawn at its size from (px, py):
     * the face's own, as the desktop the program wears draws it.
     */
    private void picture(final String name, final int px, final int py, final int size) {
        this.app.icons().draw(this.g, name, this.app.face().look(), px, py, size);
    }

    /* A tool's word with its small picture before it. */
    private void small(final int sx, final int sy, final String picture, final TextKey label, final Runnable action) {
        this.picture(picture, sx, sy, SMALL_ICON);
        final String word = GameText.resolve(label);
        this.text(word, sx + SMALL_ICON + 3, sy, this.c.text());
        this.app.hit(sx - 1, sy - 1, this.font.width(word) + SMALL_ICON + 5, 9, action);
    }

    private void check(final int cx, final int cy, final TextKey label, final boolean on, final Runnable action) {
        Draw.outline(this.g, cx, cy + 1, 6, 6, this.c.dim());
        if (on) {
            this.g.fill(cx + 1, cy + 2, cx + 5, cy + 6, this.c.accent());
        }
        final String word = GameText.resolve(label);
        this.text(word, cx + 9, cy, on ? this.c.text() : this.c.dim());
        this.app.hit(cx - 1, cy - 1, this.font.width(word) + 12, 9, action);
    }

    private void radio(final int rx, final int ry, final String word, final boolean on, final Runnable action) {
        Draw.outline(this.g, rx, ry + 1, 6, 6, this.c.dim());
        if (on) {
            this.g.fill(rx + 1, ry + 2, rx + 5, ry + 6, this.c.accent());
        }
        this.text(word, rx + 9, ry, on ? this.c.text() : this.c.dim());
        this.app.hit(rx - 1, ry - 1, this.font.width(word) + 12, 9, action);
    }

    /* Send to projector, in the accent: the projector's picture and the words on two small lines beside it. */
    private void sendButton(final int bx, final int by, final int bw) {
        final int bh = 16;
        this.g.fill(bx, by, bx + bw, by + bh, this.c.accent());
        this.picture("projector_button", bx + 3, by + 2, BIG_ICON);
        final int wordsX = bx + BIG_ICON + 6;
        final List<String> lines = TextTable.wrap(GameText.resolve(AutodeckTexts.SEND),
                Texts.smallFits(bx + bw - 2 - wordsX), this.font::width);
        for (int i = 0; i < Math.min(2, lines.size()); i++) {
            Texts.small(this.g, this.font, lines.get(i), wordsX, by + 1 + i * 7, this.c.onAccent());
        }
        this.app.hit(bx, by, bw, bh, this.app::openSend);
    }

    private void button(final int bx, final int by, final int bw, final int bh, final String label,
                        final boolean primary, final Runnable action) {
        this.g.fill(bx, by, bx + bw, by + bh, primary ? this.c.accent() : this.c.window());
        Draw.outline(this.g, bx, by, bw, bh, primary ? this.c.accent() : this.c.edge());
        final String clipped = this.clip(label, bw - 4);
        this.text(clipped, bx + (bw - this.font.width(clipped)) / 2, by + (bh - 8) / 2,
                primary ? this.c.onAccent() : this.c.text());
        this.app.hit(bx, by, bw, bh, action);
    }

    private void titleBar(final int tx, final int ty, final int tw, final TextKey title) {
        this.g.fill(this.x + tx, this.y + ty, this.x + tx + tw, this.y + ty + 10, this.c.accent());
        this.text(GameText.resolve(title), this.x + tx + 3, this.y + ty + 1, this.c.onAccent());
    }

    private void box(final int bx, final int by, final int bw, final int bh) {
        this.g.fill(bx, by, bx + bw, by + bh, this.c.field());
        Draw.outline(this.g, bx, by, bw, bh, this.c.edge());
    }

    /* A block's item, drawn small enough for a row. */
    private void icon(final String block, final int ix, final int iy) {
        this.icon(block, ix, iy, ICON_SCALE);
    }

    private void icon(final String block, final int ix, final int iy, final float scale) {
        final ItemStack stack = new ItemStack(AutodeckSession.blockOf(block).asItem());
        if (stack.isEmpty()) {
            return;
        }
        this.g.pose().pushPose();
        this.g.pose().translate(ix, iy, 0.0F);
        this.g.pose().scale(scale, scale, 1.0F);
        DesktopItems.item(this.g, stack, 0, 0);
        this.g.pose().popPose();
    }

    private void fill(final AutodeckLayout.Area area, final int colour) {
        this.g.fill(this.x + area.x(), this.y + area.y(), this.x + area.x() + area.w(), this.y + area.y() + area.h(),
                colour);
    }

    private void line(final int lx, final int ly, final int lw) {
        this.g.fill(this.x + lx, this.y + ly, this.x + lx + lw, this.y + ly + 1, this.c.edge());
    }

    private void text(final String words, final int tx, final int ty, final int ink) {
        Draw.text(this.g, this.font, words, tx, ty, ink);
    }

    private void centred(final String words, final int cx, final int ty, final int ink) {
        this.text(words, cx - this.font.width(words) / 2, ty, ink);
    }

    private String clip(final String words, final int room) {
        if (this.font.width(words) <= room) {
            return words;
        }
        return this.font.plainSubstrByWidth(words, Math.max(0, room - this.font.width(".."))) + "..";
    }

    private AutodeckLayout.Area area(final String name) {
        return this.areas.get(name);
    }

    /** Where a projector stands from the computer, in words: so many blocks south, so many east. */
    static Text where(final String across) {
        final String[] parts = across.split(",");
        final Integer dx = parts.length == 2 ? AdkCommands.number(parts[0]) : null;
        final Integer dz = parts.length == 2 ? AdkCommands.number(parts[1]) : null;
        if (dx == null || dz == null || dx == 0 && dz == 0) {
            return AutodeckTexts.HERE.text();
        }
        final Text along = (dz >= 0 ? AutodeckTexts.SOUTH : AutodeckTexts.NORTH).text();
        final Text aside = (dx >= 0 ? AutodeckTexts.EAST : AutodeckTexts.WEST).text();
        return Math.abs(dz) == 1 ? AutodeckTexts.WHERE_ONE.with(along, Math.abs(dx), aside)
                : AutodeckTexts.WHERE.with(Math.abs(dz), along, Math.abs(dx), aside);
    }

    /* A row of a dropdown menu. */
    private record Row(@Nullable String picture, TextKey title, @Nullable TextKey note, boolean enabled,
                       Runnable action) {
    }

    /** The little pictures of the tools, and the tool each picks, if any. */
    private enum Glyph {
        BLOCK(AutodeckSession.Tool.BLOCK, "block"),
        FILL(AutodeckSession.Tool.FILL, "fill"),
        WALL(AutodeckSession.Tool.WALL, "wall"),
        COPY(null, "copy"),
        MOVE(null, "move"),
        MIRROR(null, "mirror"),
        ROTATE(null, "rotate"),
        ERASE(null, "erase"),
        SEND(null, "projector"),
        PLOT(null, "plot"),
        EXPORT(null, "export");

        private final AutodeckSession.Tool tool;
        private final String picture;

        Glyph(final AutodeckSession.Tool tool, final String picture) {
            this.tool = tool;
            this.picture = picture;
        }

        AutodeckSession.Tool tool() {
            return this.tool;
        }

        /** Its picture, under textures/gui/app/autodeck. */
        String picture() {
            return this.picture;
        }
    }
}
