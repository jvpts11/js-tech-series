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
import java.util.List;
import net.minecraft.core.Direction;

/**
 * A port a formed model draws on a face of one of its blocks: where the port's middle is, in the model's space as it
 * stands facing north, in blocks, and the face it looks out of. A program making the model writes them out beside the
 * model's file, {@code <file>.ports.json}, since it is the one that knows where it drew them; a pipe then meets the
 * port on that face alone, and a cable's arm ends on the port drawn, not at the face's middle beside it.
 *
 * <pre>{@code
 * {"ports": [{"at": [0.25, 0.8125, -0.4688], "face": "north"}, ...]}
 * }</pre>
 *
 * @param x    where its middle is along x, in the model's space
 * @param y    where its middle is along y
 * @param z    where its middle is along z
 * @param face the face it looks out of, as the model stands facing north
 */
public record FormedPort(double x, double y, double z, Direction face) {

    private static final int AXES = 3;
    private static final Codec<List<Double>> TRIPLE = Codec.DOUBLE.listOf().comapFlatMap(list -> list.size() == AXES
            ? DataResult.success(list) : DataResult.error(() -> "a port's middle is three numbers: " + list),
            list -> list);
    /** How a port reads in a model's shape file and in the ports file beside a model. */
    public static final Codec<FormedPort> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            TRIPLE.fieldOf("at").forGetter(port -> List.of(port.x(), port.y(), port.z())),
            Direction.CODEC.fieldOf("face").forGetter(FormedPort::face))
            .apply(instance, (at, face) -> new FormedPort(at.get(0), at.get(1), at.get(2), face)));

    /** The port with its middle scaled by {@code scale} about the model's origin, as a model drawn scaled stands. */
    public FormedPort scaled(final double scale) {
        return new FormedPort(this.x * scale, this.y * scale, this.z * scale, this.face);
    }

    /**
     * A port as it stands on one block of a structure: the face of the block it looks out of, and where its middle is
     * on the block, from 0 to 1 along each axis, as the structure stands.
     *
     * @param face the face of the block it looks out of
     * @param x    where its middle is in the block along x
     * @param y    where its middle is in the block along y
     * @param z    where its middle is in the block along z
     */
    public record Spot(Direction face, double x, double y, double z) {
    }
}
