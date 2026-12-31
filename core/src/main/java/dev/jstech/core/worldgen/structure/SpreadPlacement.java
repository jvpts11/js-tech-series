/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.worldgen.structure;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.jstech.core.JsCore;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;

/**
 * The structure placement {@code jscore:spread}: the game's random spread (one tried in each cell of {@code spacing}
 * chunks, never closer than {@code separation}, in that many of the cells as its {@code frequency} says), and besides:
 * none nearer the world's origin than {@code min_distance} blocks, and none within {@code clear_of} chunks of any other
 * structure of any mod, the game's included, so no two overlap: but for one that lies deep under the ground
 * ({@link #LIES_DEEP}), and for one whose place is on land it never stands on. Beside a structure of the Core's kind it
 * keeps as many chunks more as the ground the two are read across needs, so a wide one, a campus or a village, is not
 * built into.
 *
 * <pre>{@code
 * { "type": "jscore:spread", "spacing": 48, "separation": 20, "salt": 482919, "frequency": 0.6,
 *   "min_distance": 2000, "clear_of": 4 }
 * }</pre>
 */
public final class SpreadPlacement extends RandomSpreadStructurePlacement {

    private final int minDistance;
    private final int clearOf;

    /**
     * {@code jscore:lies_deep}, the structures that lie under the ground wherever they are, mineshafts and strongholds:
     * one of these places stands over them, and keeps clear of none.
     */
    public static final TagKey<Structure> LIES_DEEP = TagKey.create(Registries.STRUCTURE,
            ResourceLocation.fromNamespaceAndPath(JsCore.MODID, "lies_deep"));
    /* The height the land's biome is asked at, where none of the caves' own are. */
    private static final int GROUND = 64;
    private static final int FARTHEST = 30_000_000;
    private static final int WIDEST_CLEARANCE = 64;
    /* The game's placement fields, then a spread's, then the Core's own, ten in all: more than its codec joins. */
    public static final MapCodec<SpreadPlacement> CODEC = RecordCodecBuilder.<SpreadPlacement>mapCodec(
            instance -> instance.group(
            Vec3i.offsetCodec(16).optionalFieldOf("locate_offset", Vec3i.ZERO)
                    .forGetter(SpreadPlacement::locateOffset),
            StructurePlacement.FrequencyReductionMethod.CODEC.optionalFieldOf("frequency_reduction_method",
                    StructurePlacement.FrequencyReductionMethod.DEFAULT)
                    .forGetter(SpreadPlacement::frequencyReductionMethod),
            Codec.floatRange(0.0F, 1.0F).optionalFieldOf("frequency", 1.0F).forGetter(SpreadPlacement::frequency),
            ExtraCodecs.NON_NEGATIVE_INT.fieldOf("salt").forGetter(SpreadPlacement::salt),
            StructurePlacement.ExclusionZone.CODEC.optionalFieldOf("exclusion_zone")
                    .forGetter(SpreadPlacement::exclusionZone),
            Codec.intRange(0, 4096).fieldOf("spacing").forGetter(SpreadPlacement::spacing),
            Codec.intRange(0, 4096).fieldOf("separation").forGetter(SpreadPlacement::separation),
            RandomSpreadType.CODEC.optionalFieldOf("spread_type", RandomSpreadType.LINEAR)
                    .forGetter(SpreadPlacement::spreadType),
            Codec.intRange(0, FARTHEST).optionalFieldOf("min_distance", 0).forGetter(SpreadPlacement::minDistance),
            Codec.intRange(0, WIDEST_CLEARANCE).optionalFieldOf("clear_of", 0).forGetter(SpreadPlacement::clearOf))
            .apply(instance, SpreadPlacement::new))
            // As the game's own spread asks, so a file of no spacing is told, not met as the world is made.
            .validate(placement -> placement.spacing() >= 1 && placement.separation() < placement.spacing()
                    ? DataResult.success(placement) : DataResult.error(() -> "a spread's spacing is 1 at least and"
                    + " more than its separation, not " + placement.spacing() + " and " + placement.separation()));

    public SpreadPlacement(final Vec3i locateOffset, final StructurePlacement.FrequencyReductionMethod reduction,
                           final float frequency, final int salt,
                           final Optional<StructurePlacement.ExclusionZone> exclusionZone, final int spacing,
                           final int separation, final RandomSpreadType spreadType, final int minDistance,
                           final int clearOf) {
        super(locateOffset, reduction, frequency, salt, exclusionZone, spacing, separation, spreadType);
        this.minDistance = minDistance;
        this.clearOf = clearOf;
    }

    /** How near the world's origin none lies, in blocks. */
    public int minDistance() {
        return this.minDistance;
    }

    /** How many chunks from any other structure none lies; 0 to let them be near. */
    public int clearOf() {
        return this.clearOf;
    }

    @Override
    public StructurePlacementType<?> type() {
        return CoreStructures.SPREAD.get();
    }

    @Override
    protected boolean isPlacementChunk(final ChunkGeneratorStructureState state, final int x, final int z) {
        if (!spreadChunk(state, x, z)) {
            return false;
        }
        if (this.clearOf > 0) {
            final int wide = ownWidth(state);
            boolean passedSelf = false;
            for (final Holder<StructureSet> other : state.possibleStructureSets()) {
                if (other.value().placement() == this) {
                    passedSelf = true;
                } else if (near(state, other.value(), wide, x, z, !passedSelf)) {
                    return false;
                }
            }
        }
        return true;
    }

    /* How far the widest structure this places reaches from its middle, in blocks; 0 when that is not known. */
    private int ownWidth(final ChunkGeneratorStructureState state) {
        for (final Holder<StructureSet> set : state.possibleStructureSets()) {
            if (set.value().placement() == this) {
                return width(set.value());
            }
        }
        return 0;
    }

    /* How far the widest structure of {@code set} reaches from its middle, in blocks: only the Core's kind says so. */
    private static int width(final StructureSet set) {
        int widest = 0;
        for (final StructureSet.StructureSelectionEntry entry : set.structures()) {
            if (entry.structure().value() instanceof PlacedStructure placed) {
                widest = Math.max(widest, placed.fit().reach());
            }
        }
        return widest;
    }

    /* The chunks that must lie between the starts of two structures reaching {@code blocks} together, not to meet. */
    private static int chunksBetween(final int blocks) {
        return Math.max(0, (blocks + 15) / 16 - 1);
    }

    /* Whether the cell picks this chunk, far enough from the origin, as often as the frequency says. */
    private boolean spreadChunk(final ChunkGeneratorStructureState state, final int x, final int z) {
        if (!super.isPlacementChunk(state, x, z)) {
            return false;
        }
        final long blockX = x * 16L + 8;
        final long blockZ = z * 16L + 8;
        return blockX * blockX + blockZ * blockZ >= (long) this.minDistance * this.minDistance;
    }

    /*
     * Whether the structures of {@code set} stand within the clearance of {@code x, z}. Another spread of the Core's
     * is asked without its own clearance, so two never ask each other round and round; when both keep clear of others,
     * only one yields, so one of the two still stands: the less wide, for many small ones not to leave a great and
     * rare one nowhere to stand, else the one of the greater salt, else the later in the world's list. As only one of
     * the two asks, it keeps the larger clearance of both. Any other placement is asked as the game asks it.
     */
    private boolean near(final ChunkGeneratorStructureState state, final StructureSet set, final int wide, final int x,
                         final int z, final boolean otherFirst) {
        if (set.structures().stream().allMatch(entry -> entry.structure().is(LIES_DEEP))) {
            return false;
        }
        final StructurePlacement other = set.placement();
        final int otherWide = width(set);
        int clear = this.clearOf;
        if (other instanceof SpreadPlacement spread && spread.clearOf() > 0) {
            final boolean yields = otherWide != wide ? otherWide > wide
                    : spread.salt() < salt() || spread.salt() == salt() && otherFirst;
            if (!yields) {
                return false;
            }
            clear = Math.max(clear, spread.clearOf());
        }
        if (otherWide > 0) {
            clear = Math.max(clear, chunksBetween(wide + otherWide));
        }
        for (int i = x - clear; i <= x + clear; i++) {
            for (int j = z - clear; j <= z + clear; j++) {
                final boolean tried = other instanceof SpreadPlacement spread ? spread.spreadChunk(state, i, j)
                        && spread.applyAdditionalChunkRestrictions(i, j, state.getLevelSeed())
                        : other.isStructureChunk(state, i, j);
                if (tried && mayStand(state, set, i, j)) {
                    return true;
                }
            }
        }
        return false;
    }

    /*
     * Whether land of a biome one of the set's structures stands in lies at that chunk or beside it. A set tries its
     * chunks whatever land they are: a pyramid's place in a forest stays empty, and is no reason to stand off from it.
     */
    private static boolean mayStand(final ChunkGeneratorStructureState state, final StructureSet set, final int x,
                                    final int z) {
        for (int i = x - 1; i <= x + 1; i++) {
            for (int j = z - 1; j <= z + 1; j++) {
                final Holder<Biome> biome = state.biomeSource.getNoiseBiome(QuartPos.fromSection(i) + 2,
                        QuartPos.fromBlock(GROUND), QuartPos.fromSection(j) + 2, state.randomState().sampler());
                for (final StructureSet.StructureSelectionEntry entry : set.structures()) {
                    if (entry.structure().value().biomes().contains(biome)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
