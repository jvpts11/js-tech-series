/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.multiblock.shape;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.jstech.core.moving.BlockAboard;
import dev.jstech.core.multiblock.Orientation;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The shapes of the blocks of one formed model, as its shape file holds them: for each block of its structure that
 * merges into it, the boxes it collides with, is outlined by before the model's own outline is known, and is aimed at
 * through, in sixteenths of the block, as the model stands facing north. Worked out by the data run from the model's
 * faces, since a server has no models, and sent to the players. Each block's shape turned each way a structure can
 * stand is worked out once, the first time a block stands that way, and shared by every block of every structure of
 * the model that stands so. It also holds what a kind of its blocks does aboard a moving structure in place of what it
 * does alone, as its model's declaration says: the same seat a couch in a capsule and a chair in a lander's cabin. And
 * it holds the model's pieces a player takes for one thing ({@link FormedPiece}), a door, a seat, outlined whole from
 * any block they stand in, and a door's leaf, solid in the blocks it stands in while it is shut. And the ports it
 * draws on its blocks' faces ({@link FormedPort}), which alone a pipe meets and a cable's arm ends on.
 *
 * <pre>{@code
 * {"origin": [-0.5, 0.0, -0.5], "apart": [[0, 0, 0]],
 *  "cells": [{"at": [0, 1, 0], "boxes": [0, 0, 0, 16, 2, 16, ...]}, ...],
 *  "aboard": {"mymod:crew_seat": {"seat": {"height": 0.1, "lying": true}}},
 *  "pieces": [{"name": "seat", "solids": [[0.2, 1.0, 0.2, ...], ...]}],
 *  "ports": [{"at": [0.25, 0.8125, -0.4688], "face": "north"}]}
 * }</pre>
 */
public final class FormedShape {

    private final double[] origin;
    private final Set<Long> apart;
    private final Map<Long, int[]> cells;
    private final Map<ResourceLocation, BlockAboard> aboard;
    private final List<FormedPiece> pieces;
    private final List<FormedPort> ports;
    private final Map<Turned, VoxelShape> turned = new ConcurrentHashMap<>();
    /* The ports on each block standing each way, worked out the first time they are asked for. */
    private final Map<Turned, List<FormedPort.Spot>> portsTurned = new ConcurrentHashMap<>();
    /* Each piece's outline, by its place among the pieces, worked out the first time it is drawn. */
    private final Map<Integer, float[]> pieceLines = new ConcurrentHashMap<>();
    /* Each door's leaf shut, by the door's name: its boxes in each block it stands in, as the model faces north. */
    private final Map<String, Map<Long, int[]>> leaves = new ConcurrentHashMap<>();
    /* A door's leaf in a block, as its structure stands, by the door's name, the block and the way it stands. */
    private final Map<Leaf, VoxelShape> leafShapes = new ConcurrentHashMap<>();

    private static final int AXES = 3;
    private static final double SIXTEENTH = 1.0 / MeshVoxels.FINE;
    private static final double HALF = 0.5;
    /* How far a port's ring may stand out of its block's face, in blocks. */
    private static final double PROUD = 2 * SIXTEENTH;
    private static final Codec<List<Integer>> TRIPLE = Codec.INT.listOf().comapFlatMap(list -> list.size() == AXES
            ? DataResult.success(list) : DataResult.error(() -> "a block's place is three numbers: " + list),
            list -> list);
    private static final Codec<Cell> CELL = RecordCodecBuilder.create(instance -> instance.group(
            TRIPLE.fieldOf("at").forGetter(Cell::at),
            Codec.INT.listOf().fieldOf("boxes").forGetter(Cell::boxes)).apply(instance, Cell::new));
    /** How its file is read and written. */
    public static final Codec<FormedShape> CODEC = RecordCodecBuilder.<Raw>create(instance -> instance.group(
                    Codec.DOUBLE.listOf().fieldOf("origin").forGetter(Raw::origin),
                    TRIPLE.listOf().optionalFieldOf("apart", List.of()).forGetter(Raw::apart),
                    CELL.listOf().fieldOf("cells").forGetter(Raw::cells),
                    Codec.unboundedMap(ResourceLocation.CODEC, BlockAboard.CODEC).optionalFieldOf("aboard", Map.of())
                            .forGetter(Raw::aboard),
                    FormedPiece.CODEC.listOf().optionalFieldOf("pieces", List.of()).forGetter(Raw::pieces),
                    FormedPort.CODEC.listOf().optionalFieldOf("ports", List.of()).forGetter(Raw::ports))
                    .apply(instance, Raw::new))
            .comapFlatMap(FormedShape::build, FormedShape::raw);

    /**
     * The shapes of a model's blocks.
     *
     * @param origin where the lowest corner of the block {@code (0, 0, 0)} is in the model's space
     * @param apart  the blocks of its structure that stand for themselves, as its terminal does
     * @param cells  each merging block's boxes, by {@link MeshCells#key}, {@link MeshVoxels#BOX} numbers a box
     * @param aboard what a kind of its blocks does aboard in place of what it does alone, by the block's id
     * @param pieces its pieces a player takes for one thing each, outlined whole
     * @param ports  the ports it draws on its blocks' faces
     */
    public FormedShape(final double[] origin, final Set<Long> apart, final Map<Long, int[]> cells,
                       final Map<ResourceLocation, BlockAboard> aboard, final List<FormedPiece> pieces,
                       final List<FormedPort> ports) {
        if (origin.length != AXES) {
            throw new IllegalArgumentException("an origin is three numbers");
        }
        for (final int[] boxes : cells.values()) {
            if (boxes.length % MeshVoxels.BOX != 0) {
                throw new IllegalArgumentException("a block's boxes are six numbers each");
            }
        }
        this.origin = origin.clone();
        this.apart = Collections.unmodifiableSet(new LinkedHashSet<>(apart));
        this.cells = Collections.unmodifiableMap(new TreeMap<>(cells));
        this.aboard = Map.copyOf(aboard);
        this.pieces = List.copyOf(pieces);
        this.ports = List.copyOf(ports);
    }

    /** The shapes of a model's blocks, with no ports drawn on them. */
    public FormedShape(final double[] origin, final Set<Long> apart, final Map<Long, int[]> cells,
                       final Map<ResourceLocation, BlockAboard> aboard, final List<FormedPiece> pieces) {
        this(origin, apart, cells, aboard, pieces, List.of());
    }

    /** The shapes of a model's blocks, with no pieces outlined whole. */
    public FormedShape(final double[] origin, final Set<Long> apart, final Map<Long, int[]> cells,
                       final Map<ResourceLocation, BlockAboard> aboard) {
        this(origin, apart, cells, aboard, List.of());
    }

    /** The shapes of a model's blocks, none of which does anything aboard in place of what it does alone. */
    public FormedShape(final double[] origin, final Set<Long> apart, final Map<Long, int[]> cells) {
        this(origin, apart, cells, Map.of());
    }

    /** Where the lowest corner of the block {@code (0, 0, 0)} is in the model's space. */
    public double[] origin() {
        return this.origin.clone();
    }

    /** The blocks of its structure that stand for themselves, as its terminal does. */
    public Set<Long> apart() {
        return this.apart;
    }

    /** Each merging block's boxes, by its key. */
    public Map<Long, int[]> cells() {
        return this.cells;
    }

    /** What a kind of its blocks does aboard in place of what it does alone, by the block's id. */
    public Map<ResourceLocation, BlockAboard> aboard() {
        return this.aboard;
    }

    /** What the block {@code block} does aboard as a block of the formed model, if the model says. */
    public Optional<BlockAboard> aboard(final Block block) {
        return this.aboard.isEmpty() ? Optional.empty()
                : Optional.ofNullable(this.aboard.get(BuiltInRegistries.BLOCK.getKey(block)));
    }

    /** Its pieces a player takes for one thing each, outlined whole from any block they stand in. */
    public List<FormedPiece> pieces() {
        return this.pieces;
    }

    /** The ports it draws on its blocks' faces, as the model stands facing north. */
    public List<FormedPort> ports() {
        return this.ports;
    }

    /**
     * The ports it draws on the faces of the block {@code place}, as its structure stands: each the face it looks out
     * of and where its middle is on the block. None for a model that declares no ports.
     */
    public List<FormedPort.Spot> portsOn(final FormedPlace place) {
        if (this.ports.isEmpty()) {
            return List.of();
        }
        return this.portsTurned.computeIfAbsent(new Turned(place.cell(), place.orientation()), any -> {
            final List<FormedPort.Spot> out = new ArrayList<>();
            final double[] local = new double[AXES];
            final double[] standing = new double[AXES];
            for (final FormedPort port : this.ports) {
                local[0] = port.x() - this.origin[0] - MeshCells.x(place.cell());
                local[1] = port.y() - this.origin[1] - MeshCells.y(place.cell());
                local[2] = port.z() - this.origin[2] - MeshCells.z(place.cell());
                if (!on(local, port.face())) {
                    continue;
                }
                CellSpace.toWorld(local, place.turn(), standing);
                out.add(new FormedPort.Spot(turned(port.face(), place.turn()), standing[0], standing[1],
                        standing[2]));
            }
            return List.copyOf(out);
        });
    }

    /**
     * The piece the point {@code at} of the block {@code place} is on, and its outline in that block's own space as
     * the model stands facing north; none where no piece holds it.
     *
     * @param at a point of the block in its own space, as the model stands facing north, from 0 to 1 along each axis
     * @return its {@link MeshOutline#LINE} numbers to a line, reaching out of the block where the piece does
     */
    public Optional<float[]> pieceLines(final FormedPlace place, final double[] at) {
        final Optional<FormedPiece> found = pieceAt(place, at);
        if (found.isEmpty()) {
            return Optional.empty();
        }
        final FormedPiece piece = found.get();
        final float[] lines = this.pieceLines.computeIfAbsent(this.pieces.indexOf(piece), any -> piece.lines())
                .clone();
        for (int k = 0; k < lines.length; k += 3) {
            lines[k] -= (float) (this.origin[0] + MeshCells.x(place.cell()));
            lines[k + 1] -= (float) (this.origin[1] + MeshCells.y(place.cell()));
            lines[k + 2] -= (float) (this.origin[2] + MeshCells.z(place.cell()));
        }
        return Optional.of(lines);
    }

    /**
     * The box round {@code piece} in the space of the block {@code place}, as the model stands facing north: its
     * lowest corner's three numbers, then its highest's, reaching out of the block where the piece does.
     */
    public double[] pieceBox(final FormedPlace place, final FormedPiece piece) {
        final double[] box = {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE,
            -Double.MAX_VALUE, -Double.MAX_VALUE};
        final double[] block = {this.origin[0] + MeshCells.x(place.cell()), this.origin[1]
            + MeshCells.y(place.cell()), this.origin[2] + MeshCells.z(place.cell())};
        for (final float[] solid : piece.solids()) {
            for (int k = 0; k < solid.length; k++) {
                final double value = solid[k] - block[k % 3];
                box[k % 3] = Math.min(box[k % 3], value);
                box[3 + k % 3] = Math.max(box[3 + k % 3], value);
            }
        }
        return box;
    }

    /**
     * The piece the point {@code at} of the block {@code place} is on; none where no piece holds it.
     *
     * @param at a point of the block in its own space, as the model stands facing north, from 0 to 1 along each axis
     */
    public Optional<FormedPiece> pieceAt(final FormedPlace place, final double[] at) {
        if (this.pieces.isEmpty()) {
            return Optional.empty();
        }
        final double[] inModel = {at[0] + this.origin[0] + MeshCells.x(place.cell()),
            at[1] + this.origin[1] + MeshCells.y(place.cell()), at[2] + this.origin[2] + MeshCells.z(place.cell())};
        return Optional.ofNullable(FormedPiece.at(this.pieces, inModel));
    }

    /** Its piece called {@code name}, if it has one. */
    public Optional<FormedPiece> piece(final String name) {
        for (final FormedPiece piece : this.pieces) {
            if (piece.name().equals(name)) {
                return Optional.of(piece);
            }
        }
        return Optional.empty();
    }

    /**
     * The blocks the leaf of its door {@code door} stands in while it is shut, and its boxes in each, in sixteenths as
     * the model stands facing north: the sixteenths of its blocks whose middles the leaf holds. None for no such door.
     */
    public Map<Long, int[]> leaf(final String door) {
        return this.leaves.computeIfAbsent(door, name -> piece(name).filter(FormedPiece::door)
                .map(this::leafBoxes).orElse(Map.of()));
    }

    /**
     * The shape the leaf of its door {@code door}, shut, adds to the block {@code place}, as its structure stands;
     * none where the leaf stands in no part of it.
     */
    public Optional<VoxelShape> leafShape(final FormedPlace place, final String door) {
        final int[] boxes = leaf(door).get(place.cell());
        if (boxes == null || boxes.length == 0) {
            return Optional.empty();
        }
        return Optional.of(this.leafShapes.computeIfAbsent(new Leaf(door, place.cell(), place.orientation()),
                any -> voxels(CellSpace.boxes(boxes, place.turn()))));
    }

    /** The boxes of the block {@code cell}, as the model stands facing north, in sixteenths. */
    public Optional<int[]> boxes(final long cell) {
        return Optional.ofNullable(this.cells.get(cell)).map(int[]::clone);
    }

    /** The shape of the block {@code place}, as its structure stands; a whole block for one the file has not. */
    public VoxelShape shape(final FormedPlace place) {
        final int[] boxes = this.cells.get(place.cell());
        if (boxes == null) {
            return Shapes.block();
        }
        return this.turned.computeIfAbsent(new Turned(place.cell(), place.orientation()),
                any -> voxels(CellSpace.boxes(boxes, place.turn())));
    }

    /**
     * The shape of a block of {@code boxes}, in sixteenths as the model stands facing north, as it stands turned
     * {@code turn}: the boxes of a block worked out anew, as damage re-shapes one.
     */
    public static VoxelShape shapeOf(final int[] boxes, final Orientation turn) {
        return voxels(CellSpace.boxes(boxes, turn));
    }

    /* The boxes of {@code door}'s leaf in each block of the model it reaches, by the middles of their sixteenths. */
    private Map<Long, int[]> leafBoxes(final FormedPiece door) {
        final double[] bounds = door.leafBounds();
        final int[] low = new int[AXES];
        final int[] high = new int[AXES];
        for (int axis = 0; axis < AXES; axis++) {
            low[axis] = (int) Math.floor(bounds[axis] - this.origin[axis]);
            high[axis] = (int) Math.floor(bounds[axis + AXES] - this.origin[axis]);
        }
        final Map<Long, int[]> out = new TreeMap<>();
        final double[] at = new double[AXES];
        for (int x = low[0]; x <= high[0]; x++) {
            for (int y = low[1]; y <= high[1]; y++) {
                for (int z = low[2]; z <= high[2]; z++) {
                    final long cell = MeshCells.key(x, y, z);
                    if (!this.cells.containsKey(cell)) {
                        continue;
                    }
                    final boolean[] within = new boolean[MeshVoxels.FINE * MeshVoxels.FINE * MeshVoxels.FINE];
                    boolean any = false;
                    for (int i = 0; i < MeshVoxels.FINE; i++) {
                        for (int j = 0; j < MeshVoxels.FINE; j++) {
                            for (int k = 0; k < MeshVoxels.FINE; k++) {
                                at[0] = this.origin[0] + x + (i + HALF) * SIXTEENTH;
                                at[1] = this.origin[1] + y + (j + HALF) * SIXTEENTH;
                                at[2] = this.origin[2] + z + (k + HALF) * SIXTEENTH;
                                if (door.leafHolds(at)) {
                                    within[(i * MeshVoxels.FINE + j) * MeshVoxels.FINE + k] = true;
                                    any = true;
                                }
                            }
                        }
                    }
                    if (any) {
                        out.put(cell, MeshVoxels.boxes(new float[0], grid -> coarser(within, grid)));
                    }
                }
            }
        }
        return out;
    }

    /* The sixteenths {@code within} in a grid of {@code grid} to a side: a cell full where any sixteenth of it is. */
    private static boolean[] coarser(final boolean[] within, final int grid) {
        if (grid == MeshVoxels.FINE) {
            return within;
        }
        final int step = MeshVoxels.FINE / grid;
        final boolean[] out = new boolean[grid * grid * grid];
        for (int i = 0; i < MeshVoxels.FINE; i++) {
            for (int j = 0; j < MeshVoxels.FINE; j++) {
                for (int k = 0; k < MeshVoxels.FINE; k++) {
                    if (within[(i * MeshVoxels.FINE + j) * MeshVoxels.FINE + k]) {
                        out[(i / step * grid + j / step) * grid + k / step] = true;
                    }
                }
            }
        }
        return out;
    }

    /*
     * Whether a port at {@code local} of a block, from 0 to 1 along each axis, is on it, looking out of its
     * {@code face}: looked for a little way in, since its ring may stand proud of the block. Such a one is brought back
     * to the face, where what joins it ends.
     */
    private static boolean on(final double[] local, final Direction face) {
        final int[] out = {face.getStepX(), face.getStepY(), face.getStepZ()};
        for (int i = 0; i < AXES; i++) {
            final double inside = local[i] - out[i] * PROUD;
            if (inside < 0.0 || inside > 1.0) {
                return false;
            }
        }
        for (int i = 0; i < AXES; i++) {
            local[i] = Math.clamp(local[i], 0.0, 1.0);
        }
        return true;
    }

    /* The face {@code face} of a block as the model has it, as the block stands turned {@code turn}. */
    private static Direction turned(final Direction face, final Orientation turn) {
        final double[] out = new double[AXES];
        CellSpace.toWorld(new double[] {HALF + HALF * face.getStepX(), HALF + HALF * face.getStepY(),
            HALF + HALF * face.getStepZ()}, turn, out);
        return Direction.getNearest(out[0] - HALF, out[1] - HALF, out[2] - HALF);
    }

    private static VoxelShape voxels(final int[] boxes) {
        VoxelShape out = Shapes.empty();
        for (int b = 0; b + MeshVoxels.BOX <= boxes.length; b += MeshVoxels.BOX) {
            out = Shapes.joinUnoptimized(out, Shapes.box(boxes[b] * SIXTEENTH, boxes[b + 1] * SIXTEENTH,
                    boxes[b + 2] * SIXTEENTH, boxes[b + 3] * SIXTEENTH, boxes[b + 4] * SIXTEENTH,
                    boxes[b + 5] * SIXTEENTH), BooleanOp.OR);
        }
        return out.optimize();
    }

    private static DataResult<FormedShape> build(final Raw raw) {
        if (raw.origin().size() != AXES) {
            return DataResult.error(() -> "an origin is three numbers: " + raw.origin());
        }
        final Set<Long> apart = new LinkedHashSet<>();
        raw.apart().forEach(at -> apart.add(MeshCells.key(at.get(0), at.get(1), at.get(2))));
        final Map<Long, int[]> cells = new TreeMap<>();
        for (final Cell cell : raw.cells()) {
            if (cell.boxes().size() % MeshVoxels.BOX != 0) {
                return DataResult.error(() -> "a block's boxes are six numbers each: " + cell.at());
            }
            for (final int value : cell.boxes()) {
                if (value < 0 || value > MeshVoxels.FINE) {
                    return DataResult.error(() -> "a box is within its block, 0 to 16: " + cell.at());
                }
            }
            cells.put(MeshCells.key(cell.at().get(0), cell.at().get(1), cell.at().get(2)),
                    cell.boxes().stream().mapToInt(Integer::intValue).toArray());
        }
        return DataResult.success(new FormedShape(new double[] {raw.origin().get(0), raw.origin().get(1),
            raw.origin().get(2)}, apart, cells, raw.aboard(), raw.pieces(), raw.ports()));
    }

    private static Raw raw(final FormedShape shape) {
        final List<List<Integer>> apart = new ArrayList<>();
        shape.apart.forEach(key -> apart.add(List.of(MeshCells.x(key), MeshCells.y(key), MeshCells.z(key))));
        final List<Cell> cells = new ArrayList<>();
        shape.cells.forEach((key, boxes) -> cells.add(new Cell(List.of(MeshCells.x(key), MeshCells.y(key),
                MeshCells.z(key)), Arrays.stream(boxes).boxed().toList())));
        return new Raw(List.of(shape.origin[0], shape.origin[1], shape.origin[2]), apart, cells,
                new TreeMap<>(shape.aboard), shape.pieces, shape.ports);
    }

    /* A block's shape standing one way. */
    private record Turned(long cell, int orientation) {
    }

    /* A door's leaf in a block standing one way. */
    private record Leaf(String door, long cell, int orientation) {
    }

    /* A block's boxes, as its file holds them. */
    private record Cell(List<Integer> at, List<Integer> boxes) {

        Cell {
            at = List.copyOf(at);
            boxes = List.copyOf(boxes);
        }
    }

    /* A shape file as it reads. */
    private record Raw(List<Double> origin, List<List<Integer>> apart, List<Cell> cells,
                       Map<ResourceLocation, BlockAboard> aboard, List<FormedPiece> pieces, List<FormedPort> ports) {

        Raw {
            origin = List.copyOf(origin);
            apart = List.copyOf(apart);
            cells = List.copyOf(cells);
            pieces = List.copyOf(pieces);
            ports = List.copyOf(ports);
        }
    }
}
