/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.gui.viewport;

import dev.jstech.core.gui.viewport.CellPicker;
import dev.jstech.core.gui.viewport.PathWalk;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.ApiStatus;

/**
 * What a 3D view shows, as neutral data any program fills: cells of blocks, each shown as it is or as a ghost, a
 * missing block, a wrong one, a place that must stay empty or an unknown one; which cells are picked; boxes standing
 * for machines or parts, moved by their group's offset when drawn out of their seats; lines (cables); labels; pulses
 * running along paths; and the floor the scene stands on. A drawing program, the projector's preview, a map seen as a
 * volume and a seismic image each fill one; the view draws it again when it changes.
 */
@ApiStatus.Experimental
public final class ViewportScene {

    private final Long2ObjectMap<Cell> cells = new Long2ObjectOpenHashMap<>();
    private final LongSet picked = new LongLinkedOpenHashSet();
    private final List<Box> boxes = new ArrayList<>();
    private final List<Line> lines = new ArrayList<>();
    private final List<Label> labels = new ArrayList<>();
    private final List<Pulse> pulses = new ArrayList<>();
    private final Map<String, double[]> offsets = new LinkedHashMap<>();
    private @Nullable Floor floor;
    private int cellRevision;
    private int revision;
    private @Nullable CellPicker.CellBox bounds;

    /** Puts a block in a cell, shown as {@code look} says; air empties the cell. */
    public void put(final int x, final int y, final int z, final BlockState state, final CellLook look) {
        this.put(x, y, z, state, look, null);
    }

    /**
     * Puts a block in a cell with what it holds: {@code data} is its block entity's, as the block keeps it or as a
     * server tells a client of it, so a monitor shows what is on its glass and a case the parts in it; null for a
     * block with nothing to say.
     */
    public void put(final int x, final int y, final int z, final BlockState state, final CellLook look,
                    @Nullable final CompoundTag data) {
        if (state.isAir() && look != CellLook.MUST_BE_EMPTY) {
            this.remove(x, y, z);
            return;
        }
        final Cell now = new Cell(state, look, data);
        if (!now.equals(this.cells.put(BlockPos.asLong(x, y, z), now))) {
            this.cellsChanged();
        }
    }

    /** Empties a cell. */
    public void remove(final int x, final int y, final int z) {
        final long key = BlockPos.asLong(x, y, z);
        if (this.cells.remove(key) != null) {
            this.picked.remove(key);
            this.cellsChanged();
        }
    }

    /** What a cell holds, or nothing. */
    public @Nullable Cell cell(final int x, final int y, final int z) {
        return this.cells.get(BlockPos.asLong(x, y, z));
    }

    /** Every cell that holds something, by its packed place. */
    public Long2ObjectMap<Cell> cells() {
        return this.cells;
    }

    /** Empties every cell and the picking, keeping the boxes, lines, labels, pulses and floor. */
    public void clearCells() {
        if (!this.cells.isEmpty()) {
            this.cells.clear();
            this.picked.clear();
            this.cellsChanged();
        }
    }

    /** Empties everything. */
    public void clear() {
        this.clearCells();
        this.boxes.clear();
        this.lines.clear();
        this.labels.clear();
        this.pulses.clear();
        this.offsets.clear();
        this.floor = null;
        this.revision++;
    }

    /** Picks a cell, or lets it go. */
    public void pick(final int x, final int y, final int z, final boolean on) {
        final boolean changed = on ? this.picked.add(BlockPos.asLong(x, y, z))
                : this.picked.remove(BlockPos.asLong(x, y, z));
        if (changed) {
            this.revision++;
        }
    }

    /** Lets every picked cell go. */
    public void unpickAll() {
        if (!this.picked.isEmpty()) {
            this.picked.clear();
            this.revision++;
        }
    }

    /** The picked cells, by packed place. */
    public LongSet picked() {
        return this.picked;
    }

    /** Adds a box: a machine, a part, a volume. */
    public void box(final Box box) {
        this.boxes.add(Objects.requireNonNull(box, "box"));
        this.revision++;
    }

    public List<Box> boxes() {
        return Collections.unmodifiableList(this.boxes);
    }

    /** Adds a line: a cable, an edge. */
    public void line(final Line line) {
        this.lines.add(Objects.requireNonNull(line, "line"));
        this.revision++;
    }

    public List<Line> lines() {
        return Collections.unmodifiableList(this.lines);
    }

    /** Adds a label floating at a point. */
    public void label(final Label label) {
        this.labels.add(Objects.requireNonNull(label, "label"));
        this.revision++;
    }

    public List<Label> labels() {
        return Collections.unmodifiableList(this.labels);
    }

    /** Adds a pulse running along a path. */
    public void pulse(final Pulse pulse) {
        this.pulses.add(Objects.requireNonNull(pulse, "pulse"));
        this.revision++;
    }

    public List<Pulse> pulses() {
        return Collections.unmodifiableList(this.pulses);
    }

    /** Moves every box of {@code group} by {@code (dx, dy, dz)} blocks, as a part drawn out of its seat. */
    public void offset(final String group, final double dx, final double dy, final double dz) {
        this.offsets.put(group, new double[] {dx, dy, dz});
        this.revision++;
    }

    /** How far the boxes of {@code group} are moved: nothing for a group not moved. */
    public double[] offsetOf(@Nullable final String group) {
        final double[] offset = group == null ? null : this.offsets.get(group);
        return offset == null ? new double[3] : offset;
    }

    /** Sets the floor the scene stands on, or none. */
    public void floor(@Nullable final Floor floor) {
        this.floor = floor;
        this.revision++;
    }

    public @Nullable Floor floor() {
        return this.floor;
    }

    /** The cells the scene's blocks fill, both corners included; a single cell at the origin when empty. */
    public CellPicker.CellBox bounds() {
        if (this.bounds == null) {
            int minX = Integer.MAX_VALUE;
            int minY = Integer.MAX_VALUE;
            int minZ = Integer.MAX_VALUE;
            int maxX = Integer.MIN_VALUE;
            int maxY = Integer.MIN_VALUE;
            int maxZ = Integer.MIN_VALUE;
            for (final long key : this.cells.keySet()) {
                minX = Math.min(minX, BlockPos.getX(key));
                minY = Math.min(minY, BlockPos.getY(key));
                minZ = Math.min(minZ, BlockPos.getZ(key));
                maxX = Math.max(maxX, BlockPos.getX(key));
                maxY = Math.max(maxY, BlockPos.getY(key));
                maxZ = Math.max(maxZ, BlockPos.getZ(key));
            }
            this.bounds = this.cells.isEmpty() ? new CellPicker.CellBox(0, 0, 0, 0, 0, 0)
                    : new CellPicker.CellBox(minX, minY, minZ, maxX, maxY, maxZ);
        }
        return this.bounds;
    }

    /** Changes each time a cell changes: what kept meshes are built for. */
    public int cellRevision() {
        return this.cellRevision;
    }

    /** Changes each time anything changes: when the view has to draw it again. */
    public int revision() {
        return this.revision;
    }

    /** Tells the view something it shows changed outside these calls (a pulse's time, say). */
    public void touched() {
        this.revision++;
    }

    private void cellsChanged() {
        this.cellRevision++;
        this.revision++;
        this.bounds = null;
    }

    /**
     * A cell's block and how it shows.
     *
     * @param state the block
     * @param look  how it shows
     * @param data  what its block entity holds, or null for nothing said
     */
    public record Cell(BlockState state, CellLook look, @Nullable CompoundTag data) {

        /** A block with nothing said of what it holds. */
        public Cell(final BlockState state, final CellLook look) {
            this(state, look, null);
        }
    }

    /**
     * A box standing for something: its corners, in blocks; its colour; whether filled or only outlined; the group it
     * moves with, or none.
     *
     * @param minX   the low corner
     * @param minY   the low corner's height
     * @param minZ   the low corner's depth
     * @param maxX   the high corner
     * @param maxY   the high corner's height
     * @param maxZ   the high corner's depth
     * @param colour its colour, alpha included
     * @param filled whether its faces are filled, else only its edges drawn
     * @param group  the group it moves with
     */
    public record Box(double minX, double minY, double minZ, double maxX, double maxY, double maxZ, int colour,
                      boolean filled, @Nullable String group) {
    }

    /**
     * A straight line between two points, in blocks.
     *
     * @param x1     the start
     * @param y1     the start's height
     * @param z1     the start's depth
     * @param x2     the end
     * @param y2     the end's height
     * @param z2     the end's depth
     * @param colour its colour, alpha included
     */
    public record Line(double x1, double y1, double z1, double x2, double y2, double z2, int colour) {
    }

    /**
     * Words floating at a point, in blocks, drawn over the scene where the point shows.
     *
     * @param x      the point
     * @param y      its height
     * @param z      its depth
     * @param text   the words
     * @param colour their colour
     */
    public record Label(double x, double y, double z, Component text, int colour) {
    }

    /**
     * A small cube running along a path of points, as an Operation along a cable: it starts at {@code start} seconds of
     * the clock and moves {@code speed} blocks a second, round and round.
     *
     * @param path   the points, three numbers each
     * @param speed  blocks a second
     * @param start  where on the clock it starts, in seconds
     * @param colour its colour
     */
    public record Pulse(double[] path, double speed, double start, int colour) {

        public Pulse {
            if (path.length < 6 || path.length % 3 != 0) {
                throw new IllegalArgumentException("a pulse runs along two points or more");
            }
            path = path.clone();
        }

        /** Where it is at {@code seconds} on the clock, three numbers. */
        public double[] at(final double seconds) {
            return PathWalk.at(this.path, (seconds - this.start) * this.speed);
        }
    }

    /**
     * The floor a scene stands on: the cells it spans across and in depth, and the height of its top.
     *
     * @param minX the lowest cell across
     * @param minZ the lowest cell in depth
     * @param maxX the highest cell across
     * @param maxZ the highest cell in depth
     * @param top  the height of its top, where the lowest blocks stand
     */
    public record Floor(int minX, int minZ, int maxX, int maxZ, int top) {
    }
}
