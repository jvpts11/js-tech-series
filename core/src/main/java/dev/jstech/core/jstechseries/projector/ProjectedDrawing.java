/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.jstechseries.projector;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.jstech.core.multiblock.ShapePreview;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.IntStream;
import net.minecraft.resources.ResourceLocation;

/**
 * A drawing sent to a Structure Projector over its peripheral cable, which it shows as its building guide until another
 * is sent or it is switched off: a name, the program that made it, the blocks it uses, and each block's cell. It is
 * the projection source the Core defines on the projector's link; a program on the computer at the cable's other end
 * fills it (J's Computers' AutodeckCAD does), and the Core never knows which.
 *
 * <p>A cell is packed in one number: its place across, up and in depth from the drawing's low corner, a byte each, and
 * the index of its block in the list, a byte, so a drawing is at most {@value #LARGEST_SIDE} blocks a side, of
 * {@value #MOST_KINDS} kinds of block, and {@value #MOST_CELLS} blocks in all: what a projector keeps and sends to the
 * players who see it.
 *
 * @param name   what the drawing is called
 * @param origin the program it was drawn in
 * @param blocks the blocks it uses, by id
 * @param cells  its blocks, packed
 */
public record ProjectedDrawing(String name, String origin, List<String> blocks, int[] cells) {

    /** What a projector's list shows a sent drawing under, in place of a multiblock's id. */
    public static final ResourceLocation CHOSEN = ResourceLocation.fromNamespaceAndPath("jscore", "sent_drawing");
    public static final int LARGEST_SIDE = 255;
    public static final int MOST_KINDS = 255;
    public static final int MOST_CELLS = 32_768;
    public static final int LONGEST_NAME = 64;
    /** The longest id of a block a drawing may use, in characters. */
    public static final int LONGEST_ID = 256;

    public static final Codec<ProjectedDrawing> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.STRING.fieldOf("Name").forGetter(ProjectedDrawing::name),
            Codec.STRING.fieldOf("Origin").forGetter(ProjectedDrawing::origin),
            Codec.STRING.listOf().fieldOf("Blocks").forGetter(ProjectedDrawing::blocks),
            Codec.INT_STREAM.xmap(IntStream::toArray, IntStream::of).fieldOf("Cells")
                    .forGetter(ProjectedDrawing::cells)).apply(i, ProjectedDrawing::new));

    /**
     * A drawing kept within what a projector holds: names cut short, blocks past the last kind or count left out, and
     * so is every cell of a block whose id is none a block could have, or is longer than {@link #LONGEST_ID}.
     */
    public ProjectedDrawing {
        name = clip(Objects.requireNonNull(name, "name"));
        origin = clip(Objects.requireNonNull(origin, "origin"));
        // Each kind keeps its place in the list, which the cells name it by: one left out keeps it empty.
        final List<String> kinds = blocks.stream().limit(MOST_KINDS).map(id -> id.length() <= LONGEST_ID
                && ResourceLocation.tryParse(id) != null ? id : "").toList();
        blocks = List.copyOf(kinds);
        cells = Arrays.stream(cells).filter(cell -> kindOf(cell) < kinds.size() && !kinds.get(kindOf(cell)).isEmpty())
                .limit(MOST_CELLS).toArray();
    }

    /** One cell packed: its place from the low corner and its block's index in the list. */
    public static int pack(final int x, final int y, final int z, final int kind) {
        if (x < 0 || y < 0 || z < 0 || x > LARGEST_SIDE || y > LARGEST_SIDE || z > LARGEST_SIDE || kind < 0
                || kind >= MOST_KINDS) {
            throw new IllegalArgumentException("A projected cell lies within 255 blocks a side and 255 kinds");
        }
        return x | (y << 8) | (z << 16) | (kind << 24);
    }

    public static int xOf(final int cell) {
        return cell & 0xFF;
    }

    public static int yOf(final int cell) {
        return (cell >>> 8) & 0xFF;
    }

    public static int zOf(final int cell) {
        return (cell >>> 16) & 0xFF;
    }

    public static int kindOf(final int cell) {
        return (cell >>> 24) & 0xFF;
    }

    /** How many blocks it holds. */
    public int size() {
        return this.cells.length;
    }

    /** Its blocks laid out as a projector shows a shape, its bottom layer on the ground, with no terminal. */
    public ShapePreview preview() {
        final List<ShapePreview.Ghost> ghosts = new ArrayList<>(this.cells.length);
        for (final int cell : this.cells) {
            ghosts.add(new ShapePreview.Ghost(xOf(cell), yOf(cell), zOf(cell), yOf(cell),
                    List.of(this.blocks.get(kindOf(cell))), List.of(), false));
        }
        return ShapePreview.of(ghosts);
    }

    @Override
    public boolean equals(final Object other) {
        return other instanceof ProjectedDrawing that && this.name.equals(that.name)
                && this.origin.equals(that.origin) && this.blocks.equals(that.blocks)
                && Arrays.equals(this.cells, that.cells);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.name, this.origin, this.blocks, Arrays.hashCode(this.cells));
    }

    private static String clip(final String text) {
        return text.length() > LONGEST_NAME ? text.substring(0, LONGEST_NAME) : text;
    }
}
