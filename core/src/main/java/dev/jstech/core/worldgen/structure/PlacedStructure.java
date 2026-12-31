/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.worldgen.structure;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import net.minecraft.world.level.levelgen.structure.pools.DimensionPadding;
import net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.pools.alias.PoolAliasLookup;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.jetbrains.annotations.Nullable;

/**
 * The structure type {@code jscore:placed}: the game's jigsaw structures, of one piece or a large layout of many, with
 * what they lack: they stand only where the land suits them ({@link StructureFit}: slope, heights, dry land), sunk
 * into the ground as deep as they say, with foundations reaching down from their lowest blocks to the ground (one on
 * foundations stands level with the highest of its ground, so nothing of it is buried on a slope), and, for
 * a settlement, growing over time to the size it was laid out at ({@link Growth}).
 *
 * <pre>{@code
 * { "type": "jscore:placed", "biomes": "#minecraft:is_overworld", "step": "surface_structures",
 *   "terrain_adaptation": "beard_thin", "start_pool": "mymod:outpost/start", "size": 6,
 *   "max_distance_from_center": 80, "fit": {"slope": 6, "dry": true},
 *   "foundation": {"Name": "minecraft:cobblestone"}, "growth": {"stages": 4, "built": 1, "days": 3},
 *   "use_expansion_hack": true }
 * }</pre>
 */
public final class PlacedStructure extends Structure {

    private final Holder<StructureTemplatePool> startPool;
    private final int size;
    private final int reach;
    private final StructureFit fit;
    private final Optional<BlockState> foundation;
    private final Optional<Growth> growth;
    private final boolean expansionHack;
    private final boolean treeless;

    private static final int DEEPEST_FOUNDATION = 64;
    private static final int MOST_PIECES_DEEP = 20;
    private static final int WIDEST = 128;
    private static final int UPDATE = 2;
    /*
     * Where round its middle the ground is read, in footprints: the middle, then the corners, which lie furthest
     * apart and so say soonest that the land is too steep, then the middle of each side.
     */
    private static final int[][] READ_AT = {{0, 0}, {-1, -1}, {1, 1}, {1, -1}, {-1, 1}, {0, -1}, {0, 1}, {-1, 0},
            {1, 0}};
    /* The places it may stand at, in steps from its chunk's middle, nearest first, as far as its fit looks. */
    private static final int[][] AROUND = {{0, 0}, {1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {-1, -1}, {1, -1},
            {-1, 1}, {2, 0}, {-2, 0}, {0, 2}, {0, -2}, {2, 1}, {-2, -1}, {1, 2}, {-1, -2}, {2, -1}, {-2, 1}, {1, -2},
            {-1, 2}, {2, 2}, {-2, -2}, {2, -2}, {-2, 2}};
    /* Sunk no deeper than this, a structure stands in the biome of the land over it. */
    private static final int SHALLOW = 8;
    /* Where a spot's reading keeps the top of its land, and where the bed under its water. */
    private static final int TOP = 0;
    private static final int BED = 1;
    public static final MapCodec<PlacedStructure> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            settingsCodec(instance),
            StructureTemplatePool.CODEC.fieldOf("start_pool").forGetter(PlacedStructure::startPool),
            Codec.intRange(0, MOST_PIECES_DEEP).optionalFieldOf("size", 1).forGetter(PlacedStructure::size),
            Codec.intRange(1, WIDEST).optionalFieldOf("max_distance_from_center", 80).forGetter(PlacedStructure::reach),
            StructureFit.CODEC.optionalFieldOf("fit", StructureFit.ANYWHERE).forGetter(PlacedStructure::fit),
            BlockState.CODEC.optionalFieldOf("foundation").forGetter(PlacedStructure::foundation),
            Growth.CODEC.optionalFieldOf("growth").forGetter(PlacedStructure::growth),
            Codec.BOOL.optionalFieldOf("use_expansion_hack", false).forGetter(PlacedStructure::expansionHack),
            Codec.BOOL.optionalFieldOf("treeless", false).forGetter(PlacedStructure::treeless))
            .apply(instance, PlacedStructure::new));

    public PlacedStructure(final Structure.StructureSettings settings, final Holder<StructureTemplatePool> startPool,
                           final int size, final int reach, final StructureFit fit,
                           final Optional<BlockState> foundation, final Optional<Growth> growth,
                           final boolean expansionHack, final boolean treeless) {
        super(settings);
        this.startPool = startPool;
        this.size = size;
        this.reach = reach;
        this.fit = fit;
        this.foundation = foundation;
        this.growth = growth;
        this.expansionHack = expansionHack;
        this.treeless = treeless;
    }

    public Holder<StructureTemplatePool> startPool() {
        return this.startPool;
    }

    /** How many pieces deep its jigsaw lays out from its start. */
    public int size() {
        return this.size;
    }

    /** How far from its start its pieces may reach, in blocks. */
    public int reach() {
        return this.reach;
    }

    public StructureFit fit() {
        return this.fit;
    }

    public Optional<BlockState> foundation() {
        return this.foundation;
    }

    public Optional<Growth> growth() {
        return this.growth;
    }

    /**
     * Whether its low pieces make room above them for the taller pieces their jigsaws face inward to, as the game's
     * villages do: a street of a village holds its houses within its own box, and without the room they never fit.
     */
    public boolean expansionHack() {
        return this.expansionHack;
    }

    /**
     * Whether no tree of the world's stands in it: the game grows its trees after its structures, through a
     * structure's yards and rooms and over its roofs, and those of this one are cleared again ({@link TreeClearing}).
     */
    public boolean treeless() {
        return this.treeless;
    }

    @Override
    public StructureType<?> type() {
        return CoreStructures.PLACED.get();
    }

    /**
     * Its start in the chunk {@code at}. Asked for in a level already made and not as a chunk is, it is somebody
     * placing it by hand, as the game's {@code /place structure} does: whoever chose the place chose its land too, as
     * with every structure of the game's own, so it stands there however the land lies. {@link StructurePlacer}, which
     * places one as the world would, goes by the land still.
     */
    @Override
    public StructureStart generate(final RegistryAccess registries, final ChunkGenerator generator,
                                   final BiomeSource biomes, final RandomState random,
                                   final StructureTemplateManager templates, final long seed, final ChunkPos at,
                                   final int references, final LevelHeightAccessor height,
                                   final Predicate<Holder<Biome>> validBiome) {
        if (!(height instanceof Level) || validBiome == StructurePlacer.ANY_BIOME) {
            return super.generate(registries, generator, biomes, random, templates, seed, at, references, height,
                    validBiome);
        }
        final Structure.GenerationContext context = new Structure.GenerationContext(registries, generator, biomes,
                random, templates, seed, at, height, validBiome);
        final StructureFit anywhere = new StructureFit(this.fit.footprint(), StructureFit.ANYWHERE.slope(),
                StructureFit.ANYWHERE.minY(), StructureFit.ANYWHERE.maxY(), false, this.fit.sunk());
        final int x = at.getMiddleBlockX();
        final int z = at.getMiddleBlockZ();
        final Stand stand = new Ground(context, anywhere).stand(x, z);
        return stand == null ? StructureStart.INVALID_START : layAt(context, x, z, stand)
                .map(stub -> new StructureStart(this, at, references, stub.getPiecesBuilder().build()))
                .filter(StructureStart::isValid).orElse(StructureStart.INVALID_START);
    }

    @Override
    public void afterPlace(final WorldGenLevel level, final StructureManager structures,
                           final ChunkGenerator generator, final RandomSource random, final BoundingBox chunkBox,
                           final ChunkPos chunk, final PiecesContainer pieces) {
        this.foundation.ifPresent(block -> {
            for (final StructurePiece piece : pieces.pieces()) {
                if (!(piece instanceof SettlementPlan)) {
                    found(level, piece.getBoundingBox(), chunkBox, block);
                }
            }
        });
    }

    /**
     * Lays foundations under {@code box} within {@code chunkBox}: under each block of its lowest layer that stands, a
     * column of {@code block} down to the ground.
     */
    public static void found(final WorldGenLevel level, final BoundingBox box, final BoundingBox chunkBox,
                             final BlockState block) {
        final BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        for (int x = Math.max(box.minX(), chunkBox.minX()); x <= Math.min(box.maxX(), chunkBox.maxX()); x++) {
            for (int z = Math.max(box.minZ(), chunkBox.minZ()); z <= Math.min(box.maxZ(), chunkBox.maxZ()); z++) {
                if (level.getBlockState(at.set(x, box.minY(), z)).canBeReplaced()) {
                    continue;
                }
                for (int y = box.minY() - 1; y > Math.max(level.getMinBuildHeight(), box.minY() - DEEPEST_FOUNDATION)
                        && level.getBlockState(at.set(x, y, z)).canBeReplaced(); y--) {
                    level.setBlock(at, block, UPDATE);
                }
            }
        }
    }

    /*
     * Asked of every chunk a structure might start in, by the world as it is made and by everything that looks for
     * one (a map, an eye, a command), so what is asked goes from the cheapest to the dearest and stops at the first
     * that says no: the biome, a few noises; then the ground, a column of the land for each place it is read; and
     * only on ground that suits, the jigsaw.
     */
    @Override
    protected Optional<Structure.GenerationStub> findGenerationPoint(final Structure.GenerationContext context) {
        final ChunkPos chunk = context.chunkPos();
        final int x = chunk.getMiddleBlockX();
        final int z = chunk.getMiddleBlockZ();
        final LevelHeightAccessor height = context.heightAccessor();
        /*
         * The biome over the ground is the biome on it, so it is asked before the ground is known. One sunk deep
         * may stand in a biome of the caves, which lies under another, and is asked only once its ground is read.
         */
        if (this.fit.sunk() <= SHALLOW && !biomeSuits(context, x,
                Math.min(this.fit.maxY(), height.getMaxBuildHeight() - 1), z)) {
            return Optional.empty();
        }
        final Ground ground = new Ground(context, this.fit);
        // Nor so far that its pieces reach past the chunks the game asks for them, where they would be cut off: one too
        // wide to look whole footprints away looks nearer.
        final int out = this.fit.search() == 0 ? 0 : Math.min(this.fit.footprint(),
                Math.max(0, WIDEST - this.reach) / this.fit.search());
        // The nearest place on level ground, or, where there is none, the flattest of those that suit it.
        Stand best = null;
        int bestX = x;
        int bestZ = z;
        for (final int[] from : AROUND) {
            final int steps = Math.max(Math.abs(from[0]), Math.abs(from[1]));
            if (steps > this.fit.search() || steps > 0 && out == 0) {
                continue;
            }
            final int px = x + from[0] * out;
            final int pz = z + from[1] * out;
            final Stand stand = ground.stand(px, pz);
            if (stand == null || this.fit.sunk() <= SHALLOW && !biomeSuits(context, px, stand.middle(), pz)) {
                continue;
            }
            if (best == null || stand.rise() < best.rise()) {
                best = stand;
                bestX = px;
                bestZ = pz;
            }
            if (this.fit.isLevel(stand.lowest(), stand.highest())) {
                break;
            }
        }
        // A layout that cannot be laid here cannot a footprint away either, and its random is spent.
        return best == null ? Optional.empty() : layAt(context, bestX, bestZ, best);
    }

    /* Its layout laid out with its first piece's middle at {@code x}, {@code z}, on the ground {@code stand} read. */
    private Optional<Structure.GenerationStub> layAt(final Structure.GenerationContext context, final int x,
                                                     final int z, final Stand stand) {
        final int middle = stand.middle();
        // The jigsaw lays its first piece out from the start, turned as it turns it, and says where that piece's
        // middle falls. Laid first on a context of the same seed, it falls the same way; so the start is moved for
        // that middle to stand where the ground was read, and the whole layout laid out from there.
        final Optional<Structure.GenerationStub> first = lay(sameSeed(context), new BlockPos(x, middle, z));
        if (first.isEmpty()) {
            return first;
        }
        // On foundations it stands level with the highest of its ground, nothing of it buried, the foundations
        // reaching down to the rest; without, on the ground at its middle, as the game's own structures do.
        final BlockPos firstMiddle = first.get().position();
        final BlockPos start = new BlockPos(2 * x - firstMiddle.getX(),
                (this.foundation.isPresent() ? stand.highest() : middle) - this.fit.sunk(),
                2 * z - firstMiddle.getZ());
        final Optional<Structure.GenerationStub> laid = lay(context, start);
        if (laid.isEmpty() || this.growth.isEmpty()) {
            return laid;
        }
        final Growth grows = this.growth.get();
        return Optional.of(new Structure.GenerationStub(laid.get().position(), builder -> {
            // The whole layout is laid out now; only its first stages are built, the rest kept in the plan.
            final List<StructurePiece> all = laid.get().getPiecesBuilder().build().pieces();
            final List<SettlementPlan.Planned> later = new ArrayList<>();
            for (int i = 0; i < all.size(); i++) {
                final int stage = grows.stageOf(i, all.size());
                if (stage <= grows.built()) {
                    builder.addPiece(all.get(i));
                } else {
                    later.add(new SettlementPlan.Planned(stage, all.get(i)));
                }
            }
            if (!later.isEmpty() && !all.isEmpty()) {
                builder.addPiece(new SettlementPlan(all.getFirst().getBoundingBox(), later));
            }
        }));
    }

    /* Its layout laid out by the game's jigsaw from {@code start}, drawing on {@code context}'s random. */
    private Optional<Structure.GenerationStub> lay(final Structure.GenerationContext context, final BlockPos start) {
        return JigsawPlacement.addPieces(context, this.startPool, Optional.empty(), this.size, start,
                this.expansionHack, Optional.empty(), this.reach, PoolAliasLookup.EMPTY, DimensionPadding.ZERO,
                LiquidSettings.APPLY_WATERLOGGING);
    }

    /* A context like {@code context}, its random started afresh from the same seed, as the game starts its own. */
    private static Structure.GenerationContext sameSeed(final Structure.GenerationContext context) {
        return new Structure.GenerationContext(context.registryAccess(), context.chunkGenerator(),
                context.biomeSource(), context.randomState(), context.structureTemplateManager(), context.seed(),
                context.chunkPos(), context.heightAccessor(), context.validBiome());
    }

    /* Whether the biome at that block is one it stands in, asked as the game asks it of where a structure starts. */
    private static boolean biomeSuits(final Structure.GenerationContext context, final int x, final int y,
                                      final int z) {
        return context.validBiome().test(context.biomeSource().getNoiseBiome(QuartPos.fromBlock(x),
                QuartPos.fromBlock(y), QuartPos.fromBlock(z), context.randomState().sampler()));
    }

    /*
     * The ground a place stands on: how high it lies at the middle, and the lowest and the highest it lies anywhere it
     * was read.
     */
    private record Stand(int middle, int lowest, int highest) {

        /* How much it rises from its lowest to its highest. */
        int rise() {
            return this.highest - this.lowest;
        }
    }

    /*
     * The land round a chunk as one look for a place reads it: a column of the land for each spot, read once
     * however many places share it (two places a footprint apart share six of their nine), and both the top of
     * the land and the bed under its water taken from that one column.
     */
    private static final class Ground {

        private final Map<Long, int[]> read = new HashMap<>();
        private final ChunkGenerator generator;
        private final LevelHeightAccessor height;
        private final RandomState random;
        private final StructureFit fit;

        Ground(final Structure.GenerationContext context, final StructureFit fit) {
            this.generator = context.chunkGenerator();
            this.height = context.heightAccessor();
            this.random = context.randomState();
            this.fit = fit;
        }

        /*
         * The ground round {@code x}, {@code z}, or null where it does not suit the fit. Wanting dry land, none of
         * the spots may lie under water, as a building on a shore would stand half in the sea; and the reading
         * stops at the first spot that makes the land too steep, too low or too high, since more spots only
         * widen what was read.
         */
        @Nullable
        Stand stand(final int x, final int z) {
            final int out = this.fit.footprint();
            int middle = 0;
            int lowest = Integer.MAX_VALUE;
            int highest = Integer.MIN_VALUE;
            for (int spot = 0; spot < READ_AT.length; spot++) {
                final int[] ground = at(x + READ_AT[spot][0] * out, z + READ_AT[spot][1] * out);
                if (this.fit.dry() && ground[BED] < ground[TOP]) {
                    return null;
                }
                if (spot == 0) {
                    middle = ground[TOP];
                }
                lowest = Math.min(lowest, ground[TOP]);
                highest = Math.max(highest, ground[TOP]);
                if (!this.fit.suits(lowest, highest)) {
                    return null;
                }
            }
            return new Stand(middle, lowest, highest);
        }

        /* The highest block of the land at that spot and the highest that is no water, as the heightmaps count. */
        private int[] at(final int x, final int z) {
            return this.read.computeIfAbsent(ChunkPos.asLong(x, z), spot -> {
                final NoiseColumn column = this.generator.getBaseColumn(x, z, this.height, this.random);
                final int none = this.height.getMinBuildHeight() - 1;
                int top = none;
                for (int y = this.height.getMaxBuildHeight() - 1; y > none; y--) {
                    final BlockState state = column.getBlock(y);
                    if (top == none && Heightmap.Types.WORLD_SURFACE_WG.isOpaque().test(state)) {
                        top = y;
                        if (!this.fit.dry()) {
                            return new int[] {top, top};
                        }
                    }
                    if (Heightmap.Types.OCEAN_FLOOR_WG.isOpaque().test(state)) {
                        return new int[] {top, y};
                    }
                }
                return new int[] {top, none};
            });
        }
    }
}
