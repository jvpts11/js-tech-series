/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.operation.payload.contraption.ContraptionHullPayload;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.client.gui.viewport.CellLook;
import dev.jstech.core.client.gui.viewport.Viewport3D;
import dev.jstech.core.client.gui.viewport.ViewportLook;
import dev.jstech.core.client.gui.viewport.ViewportScene;
import dev.jstech.core.gui.viewport.Orbit3D;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

/** A contraption's blocks in a view that is turned by hand. */
final class ContraptionView {

    private final ViewportScene scene = new ViewportScene();
    private final Viewport3D view;
    /** Whose blocks they are, and of which part. */
    private String shown = "";
    private boolean toFit;
    private int blocks;
    private static final int EACH = 4;

    ContraptionView() {
        final ViewportLook standard = ViewportLook.standard();
        final ContraptionLook.Colours c = ContraptionLook.PALETTE.get();
        this.view = new Viewport3D(this.scene, new Orbit3D.State(0, 0, 0, 35.0, 22.0, 30.0, 50.0))
                .look(new ViewportLook(ViewportLook.Style.TEXTURED, c.skyTop(), c.skyFoot(), 0, standard.grid(),
                        standard.edge(), standard.picked(), standard.ghostAlpha(), standard.wrong(), c.onDark(), false,
                        false, false))
                .showsHover(false);
    }

    boolean shows(final String key, final int part) {
        return this.shown.equals(key + "#" + part);
    }

    /** Whether there is anything to see yet. */
    boolean filled() {
        return this.blocks > 0;
    }

    void clear() {
        this.scene.clear();
        this.scene.touched();
        this.shown = "";
        this.blocks = 0;
    }

    void take(final ContraptionHullPayload hull) {
        this.scene.clear();
        final List<BlockState> kinds = hull.kinds();
        final int[] all = hull.blocks();
        final Map<Integer, CompoundTag> held = new HashMap<>();
        hull.held().forEach(one -> held.put(one.block(), one.data()));
        for (int i = 0; i + EACH <= all.length; i += EACH) {
            this.scene.put(all[i], all[i + 1], all[i + 2], kinds.get(all[i + 3]), CellLook.NORMAL,
                    held.get(i / EACH));
        }
        this.scene.touched();
        this.blocks = all.length / EACH;
        // Kept until it is drawn: it may be told of again before anybody opens the page it is seen on.
        this.toFit |= !this.shows(hull.key(), hull.part());
        this.shown = hull.key() + "#" + hull.part();
    }

    void draw(final GuiGraphics g, final UiContext ctx, final int x, final int y, final int w, final int h) {
        this.view.setVisible(true);
        this.view.setBounds(x, y, w, h);
        if (this.toFit) {
            this.toFit = false;
            this.view.fit();
        }
        this.view.render(g, ctx);
    }

    /** Where a block of it is in the view, from the view's corner; null for one behind the eye. */
    int @Nullable [] at(final double x, final double y, final double z) {
        final Vector3f there = this.view.camera().project(x + 0.5, y + 0.5, z + 0.5, this.view.width(),
                this.view.height());
        return there.z > 1F ? null : new int[] {this.view.x() + Math.round(there.x), this.view.y()
                + Math.round(there.y)};
    }

    Viewport3D view() {
        return this.view;
    }

    void dispose() {
        this.view.dispose();
    }
}
