/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.gui.viewport;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.jstech.core.client.model.kit.SceneRenderer;
import dev.jstech.core.client.multiblock.FadedConsumer;
import dev.jstech.core.gui.viewport.CellHit;
import dev.jstech.core.gui.viewport.LayerView;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.AABB;

/**
 * Paints a 3D view's scene in its look: the floor and its grid; the blocks as the look draws them (textured, flat,
 * wireframe or hologram), the layers under the worked one as ghosts; the marks of wrong blocks, places to clear and
 * unknown places; the boxes, lines and pulses; and last the picking and the cell under the pointer. Each kind of
 * buffer is filled in a phase of its own and finished before the next, so what is drawn over what never depends on
 * the order the game happens to finish its buffers in.
 */
final class ViewportPainter implements SceneRenderer.IScenePainter, AutoCloseable {

    private final ViewportMeshes meshes = new ViewportMeshes();
    private final ViewportBodies bodies = new ViewportBodies();
    private ViewportScene scene = new ViewportScene();
    private ViewportLook look = ViewportLook.standard();
    private LayerView layers = LayerView.ALL;
    private @Nullable CellHit hover;
    private double seconds;

    /* How far a mark stands off the block it marks, so it is never hidden in the block's own faces. */
    private static final double MARK_OFF = 0.006;
    /* How far a wireframe's filled faces sit inside their cell, so its edges are drawn over them. */
    private static final double WIRE_INSET = 0.004;
    private static final double PULSE_HALF = 0.11;
    private static final int WASH_ALPHA = 0x55;
    private static final int HOLOGRAM_ALPHA = 0x66;

    /** What the next paint draws. */
    void set(final ViewportScene shown, final ViewportLook drawn, final LayerView layered,
             @Nullable final CellHit under, final double clock) {
        this.scene = shown;
        this.look = drawn;
        this.layers = layered;
        this.hover = under;
        this.seconds = clock;
    }

    @Override
    public void paint(final PoseStack pose, final MultiBufferSource.BufferSource buffers) {
        final ViewportLevel level = new ViewportLevel(this.scene, this.layers);
        final Sorted sorted = this.sort();
        this.bodies.ensure(this.scene, this.layers);
        this.floor(pose, buffers);
        switch (this.look.style()) {
            case TEXTURED -> this.textured(pose, buffers, level, sorted);
            case FLAT -> this.flat(pose, buffers, level, sorted);
            case WIRE -> this.wire(pose, buffers, level, sorted);
            case HOLOGRAM -> this.hologram(pose, buffers, level, sorted);
        }
        this.marks(pose, buffers, sorted);
        this.things(pose, buffers);
        this.picking(pose, buffers, level);
    }

    @Override
    public void close() {
        this.meshes.close();
    }

    /* The cells shown, sorted by how each is drawn. */
    private Sorted sort() {
        final Sorted sorted = new Sorted();
        for (final Long2ObjectMap.Entry<ViewportScene.Cell> entry : this.scene.cells().long2ObjectEntrySet()) {
            final BlockPos pos = BlockPos.of(entry.getLongKey());
            final LayerView.Show show = this.layers.show(pos.getY());
            if (show == LayerView.Show.HIDDEN) {
                continue;
            }
            final CellLook cellLook = entry.getValue().look();
            switch (cellLook) {
                case MUST_BE_EMPTY -> sorted.clear.add(pos);
                case UNKNOWN -> sorted.unknown.add(pos);
                default -> {
                    if (show == LayerView.Show.GHOST || cellLook == CellLook.GHOST || cellLook == CellLook.MISSING) {
                        sorted.ghosts.add(pos);
                    } else {
                        sorted.whole.add(pos);
                        if (cellLook == CellLook.WRONG) {
                            sorted.wrong.add(pos);
                        }
                    }
                }
            }
        }
        return sorted;
    }

    /* The floor's slab and its grid; a wireframe and a hologram keep only the grid. */
    private void floor(final PoseStack pose, final MultiBufferSource.BufferSource buffers) {
        final ViewportScene.Floor floor = this.scene.floor();
        if (floor == null) {
            return;
        }
        final double x0 = floor.minX();
        final double z0 = floor.minZ();
        final double x1 = floor.maxX() + 1.0;
        final double z1 = floor.maxZ() + 1.0;
        final boolean slab = (this.look.floor() >>> 24) != 0 && this.look.style() != ViewportLook.Style.WIRE
                && this.look.style() != ViewportLook.Style.HOLOGRAM;
        if (slab) {
            final VertexConsumer quads = buffers.getBuffer(RenderType.debugQuads());
            ViewportShapes.faces(quads, pose.last(), x0, floor.top() - 1.0, z0, x1, floor.top(), z1,
                    this.look.floor(), false, ViewportShapes.IFaceSkip.NONE);
            buffers.endBatch(RenderType.debugQuads());
        }
        final VertexConsumer lines = buffers.getBuffer(RenderType.lines());
        final float top = floor.top() + 0.003F;
        for (int x = floor.minX(); x <= floor.maxX() + 1; x++) {
            ViewportShapes.line(lines, pose.last(), x, top, (float) z0, x, top, (float) z1, this.look.grid());
        }
        for (int z = floor.minZ(); z <= floor.maxZ() + 1; z++) {
            ViewportShapes.line(lines, pose.last(), (float) x0, top, z, (float) x1, top, z, this.look.grid());
        }
        buffers.endBatch(RenderType.lines());
    }

    /*
     * Blocks as the game draws them: those with a model of their own from it, those a renderer draws through their
     * renderer, and only what neither draws as its outline in one colour. A block drawn by another beside it, a piece
     * of a machine larger than a block, draws nothing. The ghosts come last, pale and see-through, so they lie over
     * what is behind.
     */
    private void textured(final PoseStack pose, final MultiBufferSource.BufferSource buffers,
                          final ViewportLevel level, final Sorted sorted) {
        final List<BlockPos> models = new ArrayList<>();
        final List<BlockPos> bodied = new ArrayList<>();
        final List<BlockPos> plain = new ArrayList<>();
        for (final BlockPos pos : sorted.whole) {
            final RenderShape shape = level.getBlockState(pos).getRenderShape();
            if (shape == RenderShape.MODEL) {
                models.add(pos);
            }
            if (this.bodies.draws(pos)) {
                bodied.add(pos);
            } else if (shape == RenderShape.ENTITYBLOCK_ANIMATED) {
                plain.add(pos);
            }
        }
        final long key = ((long) this.scene.cellRevision() << 32) ^ this.layers.hashCode();
        this.meshes.ensure(key, level, models);
        this.meshes.draw(pose, level, buffers::getBuffer);
        this.bodies.draw(bodied, pose, buffers);
        buffers.endBatch();
        if (!plain.isEmpty()) {
            final VertexConsumer quads = buffers.getBuffer(RenderType.debugQuads());
            plain.forEach(pos -> this.solid(quads, pose, level, pos, this.flatColour(level, pos), false));
            buffers.endBatch(RenderType.debugQuads());
        }
        final VertexConsumer translucent = buffers.getBuffer(RenderType.translucent());
        final VertexConsumer faded = new FadedConsumer(translucent, this.look.ghostAlpha());
        ViewportMeshes.blocks(level, sorted.ghosts, pose, type -> faded, type -> true);
        buffers.endBatch(RenderType.translucent());
        final VertexConsumer pale = buffers.getBuffer(RenderType.debugQuads());
        final int ghostAlpha = Math.round(this.look.ghostAlpha() * 255);
        for (final BlockPos pos : sorted.ghosts) {
            if (level.getBlockState(pos).getRenderShape() != RenderShape.MODEL) {
                this.solid(pale, pose, level, pos, ViewportShapes.withAlpha(this.flatColour(level, pos), ghostAlpha),
                        true);
            }
        }
        buffers.endBatch(RenderType.debugQuads());
    }

    /* Each face one flat colour, the block's own, shaded by the way it looks; the ghosts see-through. */
    private void flat(final PoseStack pose, final MultiBufferSource.BufferSource buffers, final ViewportLevel level,
                      final Sorted sorted) {
        final VertexConsumer quads = buffers.getBuffer(RenderType.debugQuads());
        for (final BlockPos pos : sorted.whole) {
            this.solid(quads, pose, level, pos, this.flatColour(level, pos), false);
        }
        final int ghostAlpha = Math.round(this.look.ghostAlpha() * 255);
        for (final BlockPos pos : sorted.ghosts) {
            this.solid(quads, pose, level, pos, ViewportShapes.withAlpha(this.flatColour(level, pos), ghostAlpha),
                    true);
        }
        buffers.endBatch(RenderType.debugQuads());
    }

    /* A block as the boxes of its outline in one colour; one that fills its cell leaves out what its neighbours hide. */
    private void solid(final VertexConsumer quads, final PoseStack pose, final ViewportLevel level,
                       final BlockPos pos, final int colour, final boolean ghost) {
        final boolean fills = this.bodies.fills(level, pos);
        for (final AABB box : this.bodies.outline(level, pos)) {
            ViewportShapes.faces(quads, pose.last(), pos.getX() + box.minX, pos.getY() + box.minY,
                    pos.getZ() + box.minZ, pos.getX() + box.maxX, pos.getY() + box.maxY, pos.getZ() + box.maxZ,
                    colour, false, fills ? side -> this.hides(level, pos, side, ghost)
                            : ViewportShapes.IFaceSkip.NONE);
        }
    }

    /*
     * Only the edges, the hidden ones removed: each block's faces filled in the ground's colour a hair inside its
     * cell, so they cover the edges behind them, and its edges drawn over them; a picked block filled in the edges'
     * colour, darkened; the ghosts edges only, faint.
     */
    private void wire(final PoseStack pose, final MultiBufferSource.BufferSource buffers, final ViewportLevel level,
                      final Sorted sorted) {
        final int fill = ViewportShapes.withAlpha(this.look.groundFoot(), 255);
        final int pickedFill = ViewportShapes.shaded(ViewportShapes.withAlpha(this.look.edge(), 255), 0.35F);
        final VertexConsumer quads = buffers.getBuffer(RenderType.debugQuads());
        for (final BlockPos pos : sorted.whole) {
            final boolean picked = this.scene.picked().contains(pos.asLong());
            final boolean fills = this.bodies.fills(level, pos);
            for (final AABB box : this.bodies.outline(level, pos)) {
                ViewportShapes.faces(quads, pose.last(), pos.getX() + box.minX + WIRE_INSET,
                        pos.getY() + box.minY + WIRE_INSET, pos.getZ() + box.minZ + WIRE_INSET,
                        pos.getX() + box.maxX - WIRE_INSET, pos.getY() + box.maxY - WIRE_INSET,
                        pos.getZ() + box.maxZ - WIRE_INSET, picked ? pickedFill : fill, true,
                        fills ? side -> this.hides(level, pos, side, false) : ViewportShapes.IFaceSkip.NONE);
            }
        }
        buffers.endBatch(RenderType.debugQuads());
        final VertexConsumer lines = buffers.getBuffer(RenderType.lines());
        for (final BlockPos pos : sorted.whole) {
            this.framed(lines, pose, level, pos, 0, this.look.edge());
        }
        final int faint = ViewportShapes.withAlpha(this.look.edge(), Math.round(this.look.ghostAlpha() * 255));
        for (final BlockPos pos : sorted.ghosts) {
            this.framed(lines, pose, level, pos, 0, faint);
        }
        buffers.endBatch(RenderType.lines());
    }

    /* The edges of a block's outline, {@code off} outside it. */
    private void framed(final VertexConsumer lines, final PoseStack pose, final ViewportLevel level,
                        final BlockPos pos, final double off, final int colour) {
        for (final AABB box : this.bodies.outline(level, pos)) {
            ViewportShapes.edges(lines, pose.last(), pos.getX() + box.minX - off, pos.getY() + box.minY - off,
                    pos.getZ() + box.minZ - off, pos.getX() + box.maxX + off, pos.getY() + box.maxY + off,
                    pos.getZ() + box.maxZ + off, colour);
        }
    }

    /* Every block in the hologram's cast, the faces it shares with a neighbour left out so the volume reads. */
    private void hologram(final PoseStack pose, final MultiBufferSource.BufferSource buffers,
                          final ViewportLevel level, final Sorted sorted) {
        final int cast = ViewportShapes.withAlpha(this.look.edge(), HOLOGRAM_ALPHA);
        final int ghost = ViewportShapes.withAlpha(this.look.edge(), Math.round(HOLOGRAM_ALPHA
                * this.look.ghostAlpha()));
        final VertexConsumer quads = buffers.getBuffer(RenderType.debugQuads());
        sorted.whole.forEach(pos -> this.cast(quads, pose, level, pos, cast));
        sorted.ghosts.forEach(pos -> this.cast(quads, pose, level, pos, ghost));
        buffers.endBatch(RenderType.debugQuads());
    }

    private void cast(final VertexConsumer quads, final PoseStack pose, final ViewportLevel level, final BlockPos pos,
                      final int colour) {
        final boolean fills = this.bodies.fills(level, pos);
        for (final AABB box : this.bodies.outline(level, pos)) {
            ViewportShapes.hologram(quads, pose.last(), pos.getX() + box.minX, pos.getY() + box.minY,
                    pos.getZ() + box.minZ, pos.getX() + box.maxX, pos.getY() + box.maxY, pos.getZ() + box.maxZ, colour,
                    fills ? side -> this.neighbour(pos, side) : ViewportShapes.IFaceSkip.NONE);
        }
    }

    /* A wrong block washed red; a place to clear outlined red; an unknown place grey with a cross on each side. */
    private void marks(final PoseStack pose, final MultiBufferSource.BufferSource buffers, final Sorted sorted) {
        if (sorted.wrong.isEmpty() && sorted.clear.isEmpty() && sorted.unknown.isEmpty()) {
            return;
        }
        final VertexConsumer quads = buffers.getBuffer(RenderType.debugQuads());
        final int wash = ViewportShapes.withAlpha(this.look.wrong(), WASH_ALPHA);
        for (final BlockPos pos : sorted.wrong) {
            ViewportShapes.faces(quads, pose.last(), pos.getX() - MARK_OFF, pos.getY() - MARK_OFF,
                    pos.getZ() - MARK_OFF, pos.getX() + 1 + MARK_OFF, pos.getY() + 1 + MARK_OFF,
                    pos.getZ() + 1 + MARK_OFF, wash, true, ViewportShapes.IFaceSkip.NONE);
        }
        final int grey = ViewportShapes.withAlpha(this.look.grid(), WASH_ALPHA);
        for (final BlockPos pos : sorted.unknown) {
            ViewportShapes.faces(quads, pose.last(), pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1,
                    pos.getY() + 1, pos.getZ() + 1, grey, false, ViewportShapes.IFaceSkip.NONE);
        }
        buffers.endBatch(RenderType.debugQuads());
        final VertexConsumer lines = buffers.getBuffer(RenderType.lines());
        for (final BlockPos pos : sorted.clear) {
            ViewportShapes.edges(lines, pose.last(), pos.getX() - MARK_OFF, pos.getY() - MARK_OFF,
                    pos.getZ() - MARK_OFF, pos.getX() + 1 + MARK_OFF, pos.getY() + 1 + MARK_OFF,
                    pos.getZ() + 1 + MARK_OFF, this.look.wrong());
        }
        for (final BlockPos pos : sorted.unknown) {
            final float x = pos.getX();
            final float y = pos.getY() + 1.001F;
            final float z = pos.getZ();
            ViewportShapes.line(lines, pose.last(), x, y, z, x + 1, y, z + 1, this.look.grid());
            ViewportShapes.line(lines, pose.last(), x + 1, y, z, x, y, z + 1, this.look.grid());
        }
        buffers.endBatch(RenderType.lines());
    }

    /* The boxes, moved by their group's offset; then the lines; then the pulses where the clock has them. */
    private void things(final PoseStack pose, final MultiBufferSource.BufferSource buffers) {
        final boolean hologram = this.look.style() == ViewportLook.Style.HOLOGRAM;
        if (!this.scene.boxes().isEmpty() || !this.scene.pulses().isEmpty()) {
            final VertexConsumer quads = buffers.getBuffer(RenderType.debugQuads());
            for (final ViewportScene.Box box : this.scene.boxes()) {
                final double[] off = this.scene.offsetOf(box.group());
                if (hologram) {
                    ViewportShapes.hologram(quads, pose.last(), box.minX() + off[0], box.minY() + off[1],
                            box.minZ() + off[2], box.maxX() + off[0], box.maxY() + off[1], box.maxZ() + off[2],
                            box.colour(), ViewportShapes.IFaceSkip.NONE);
                } else if (box.filled()) {
                    ViewportShapes.faces(quads, pose.last(), box.minX() + off[0], box.minY() + off[1],
                            box.minZ() + off[2], box.maxX() + off[0], box.maxY() + off[1], box.maxZ() + off[2],
                            box.colour(), false, ViewportShapes.IFaceSkip.NONE);
                }
            }
            for (final ViewportScene.Pulse pulse : this.scene.pulses()) {
                final double[] at = pulse.at(this.seconds);
                ViewportShapes.faces(quads, pose.last(), at[0] - PULSE_HALF, at[1] - PULSE_HALF, at[2] - PULSE_HALF,
                        at[0] + PULSE_HALF, at[1] + PULSE_HALF, at[2] + PULSE_HALF, pulse.colour(), true,
                        ViewportShapes.IFaceSkip.NONE);
            }
            buffers.endBatch(RenderType.debugQuads());
        }
        if (this.scene.boxes().isEmpty() && this.scene.lines().isEmpty()) {
            return;
        }
        final VertexConsumer lines = buffers.getBuffer(RenderType.lines());
        for (final ViewportScene.Box box : this.scene.boxes()) {
            final double[] off = this.scene.offsetOf(box.group());
            final int ink = box.filled() && !hologram ? ViewportShapes.shaded(box.colour(), 0.6F)
                    : ViewportShapes.withAlpha(box.colour(), 255);
            ViewportShapes.edges(lines, pose.last(), box.minX() + off[0], box.minY() + off[1], box.minZ() + off[2],
                    box.maxX() + off[0], box.maxY() + off[1], box.maxZ() + off[2], ink);
        }
        for (final ViewportScene.Line line : this.scene.lines()) {
            ViewportShapes.line(lines, pose.last(), (float) line.x1(), (float) line.y1(), (float) line.z1(),
                    (float) line.x2(), (float) line.y2(), (float) line.z2(), line.colour());
        }
        buffers.endBatch(RenderType.lines());
    }

    /* The picked cells, outlined and washed; and the cell under the pointer, outlined. */
    private void picking(final PoseStack pose, final MultiBufferSource.BufferSource buffers,
                         final ViewportLevel level) {
        final CellHit under = this.hover;
        if (this.scene.picked().isEmpty() && under == null) {
            return;
        }
        if (!this.scene.picked().isEmpty() && this.look.style() != ViewportLook.Style.WIRE) {
            final VertexConsumer quads = buffers.getBuffer(RenderType.debugQuads());
            final int wash = ViewportShapes.withAlpha(this.look.picked(), WASH_ALPHA);
            for (final long key : this.scene.picked()) {
                final BlockPos pos = BlockPos.of(key);
                for (final AABB box : this.bodies.outline(level, pos)) {
                    ViewportShapes.faces(quads, pose.last(), pos.getX() + box.minX - MARK_OFF,
                            pos.getY() + box.minY - MARK_OFF, pos.getZ() + box.minZ - MARK_OFF,
                            pos.getX() + box.maxX + MARK_OFF, pos.getY() + box.maxY + MARK_OFF,
                            pos.getZ() + box.maxZ + MARK_OFF, wash, true, ViewportShapes.IFaceSkip.NONE);
                }
            }
            buffers.endBatch(RenderType.debugQuads());
        }
        final VertexConsumer lines = buffers.getBuffer(RenderType.lines());
        for (final long key : this.scene.picked()) {
            this.framed(lines, pose, level, BlockPos.of(key), MARK_OFF, this.look.picked());
        }
        if (under != null) {
            // An empty cell of the floor has no outline of its own: air reads as a whole cell.
            this.framed(lines, pose, level, under.floor()
                    ? new BlockPos(under.nextX(), under.nextY(), under.nextZ())
                    : new BlockPos(under.x(), under.y(), under.z()), MARK_OFF * 2,
                    ViewportShapes.withAlpha(this.look.picked(), 0xB0));
        }
        buffers.endBatch(RenderType.lines());
    }

    /* A block's own flat colour: what a map shows it as, or the look's edge colour for one a map leaves clear. */
    private int flatColour(final ViewportLevel level, final BlockPos pos) {
        final BlockState state = level.getBlockState(pos);
        final MapColor colour = state.getMapColor(level, pos);
        return ViewportShapes.withAlpha(colour == MapColor.NONE ? this.look.edge() : colour.col, 255);
    }

    /* Whether a face of a cell is hidden by its neighbour, a ghost only by another ghost. */
    private boolean hides(final ViewportLevel level, final BlockPos pos, final Direction side, final boolean ghost) {
        final BlockPos next = pos.relative(side);
        final ViewportScene.Cell cell = this.scene.cell(next.getX(), next.getY(), next.getZ());
        if (cell == null || cell.look() == CellLook.MUST_BE_EMPTY || cell.look() == CellLook.UNKNOWN) {
            return false;
        }
        final LayerView.Show show = this.layers.show(next.getY());
        if (show == LayerView.Show.HIDDEN) {
            return false;
        }
        final boolean nextGhost = show == LayerView.Show.GHOST || cell.look() == CellLook.GHOST
                || cell.look() == CellLook.MISSING;
        return nextGhost == ghost && level.getBlockState(next).canOcclude();
    }

    /* Whether a neighbour shown in the same way stands against a face, for the hologram's volume. */
    private boolean neighbour(final BlockPos pos, final Direction side) {
        final BlockPos next = pos.relative(side);
        final ViewportScene.Cell cell = this.scene.cell(next.getX(), next.getY(), next.getZ());
        return cell != null && cell.look() != CellLook.MUST_BE_EMPTY && cell.look() != CellLook.UNKNOWN
                && this.layers.show(next.getY()) == this.layers.show(pos.getY());
    }

    /* The cells shown, by how each is drawn. */
    private static final class Sorted {

        private final List<BlockPos> whole = new ArrayList<>();
        private final List<BlockPos> ghosts = new ArrayList<>();
        private final List<BlockPos> wrong = new ArrayList<>();
        private final List<BlockPos> clear = new ArrayList<>();
        private final List<BlockPos> unknown = new ArrayList<>();
    }
}
