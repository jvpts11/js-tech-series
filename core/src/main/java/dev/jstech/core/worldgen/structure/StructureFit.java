/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.worldgen.structure;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import org.jetbrains.annotations.ApiStatus;

/**
 * Where a structure may stand on the land, and how it sits there: the ground under it read at its middle, its corners
 * and the middle of its sides, {@code footprint} blocks out from its middle; none where the ground rises more than
 * {@code slope} across that, lies outside its heights, or, when it wants {@code dry} land, lies under water anywhere it
 * is read; and it is sunk {@code sunk} blocks into the ground, half of its height for one half buried, all of it for
 * one buried whole. One that looks round ({@code search}) tries, where the land at its chunk's middle is not level, the
 * places a footprint away on every side, or as far as its size lets it, nearest first, and stands at the first that
 * is, rising half of what it may at the most, or, where none is, at the flattest of those that suit it: a structure
 * that shares its places with others, as a village of a kind shares the game's, then stands at about as many of them
 * as its share says, not only at the few whose very middle is flat and dry.
 *
 * <pre>{@code
 * { "footprint": 12, "slope": 6, "min_y": 60, "max_y": 160, "dry": true, "sunk": 0, "search": 1 }
 * }</pre>
 *
 * @param footprint how far from its middle the ground is read, in blocks
 * @param slope     how far the ground may rise and fall across it, in blocks; -1 for any land
 * @param minY      the lowest the ground under it may lie
 * @param maxY      the highest
 * @param dry       whether it stands only where there is no water over the ground
 * @param sunk      how many blocks into the ground it sits
 * @param search    how many footprints round its chunk's middle it looks for land that suits it; 0 for the middle
 *                  alone
 */
public record StructureFit(int footprint, int slope, int minY, int maxY, boolean dry, int sunk, int search) {

    /** The furthest a structure looks round, in footprints. */
    public static final int FURTHEST_SEARCH = 2;
    private static final int WIDEST = 128;
    private static final int LOWEST = -2048;
    private static final int HIGHEST = 2048;
    /** Any land, as the game stands its own structures. */
    public static final StructureFit ANYWHERE = new StructureFit(8, -1, LOWEST, HIGHEST, false, 0);
    public static final Codec<StructureFit> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.intRange(0, WIDEST).optionalFieldOf("footprint", 8).forGetter(StructureFit::footprint),
            Codec.intRange(-1, HIGHEST).optionalFieldOf("slope", -1).forGetter(StructureFit::slope),
            Codec.intRange(LOWEST, HIGHEST).optionalFieldOf("min_y", LOWEST).forGetter(StructureFit::minY),
            Codec.intRange(LOWEST, HIGHEST).optionalFieldOf("max_y", HIGHEST).forGetter(StructureFit::maxY),
            Codec.BOOL.optionalFieldOf("dry", false).forGetter(StructureFit::dry),
            Codec.intRange(-WIDEST, WIDEST).optionalFieldOf("sunk", 0).forGetter(StructureFit::sunk),
            Codec.intRange(0, FURTHEST_SEARCH).optionalFieldOf("search", 0).forGetter(StructureFit::search))
            .apply(instance, StructureFit::new));

    /** A fit that stands at its chunk's middle or nowhere. */
    public StructureFit(final int footprint, final int slope, final int minY, final int maxY, final boolean dry,
                        final int sunk) {
        this(footprint, slope, minY, maxY, dry, sunk, 0);
    }

    /** The same fit, looking {@code footprints} round its chunk's middle for land that suits it. */
    @ApiStatus.Experimental
    public StructureFit searching(final int footprints) {
        return new StructureFit(this.footprint, this.slope, this.minY, this.maxY, this.dry, this.sunk,
                Math.clamp(footprints, 0, FURTHEST_SEARCH));
    }

    /** How far from its chunk's middle it may reach, in blocks: its footprint, from the furthest place it tries. */
    @ApiStatus.Experimental
    public int reach() {
        return this.footprint * (1 + this.search);
    }

    /**
     * Whether ground that lies from {@code lowest} to {@code highest} is so level that it looks no further: it rises
     * half of what it may at the most.
     */
    @ApiStatus.Experimental
    public boolean isLevel(final int lowest, final int highest) {
        return this.slope < 0 || (highest - lowest) * 2 <= this.slope;
    }

    /** Whether ground whose corners lie from {@code lowest} to {@code highest} suits it. */
    public boolean suits(final int lowest, final int highest) {
        return (this.slope < 0 || highest - lowest <= this.slope) && lowest >= this.minY && highest <= this.maxY;
    }
}
