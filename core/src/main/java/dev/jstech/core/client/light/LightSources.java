/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.light;

import dev.jstech.core.light.BeamLights;
import dev.jstech.core.light.Beams;
import dev.jstech.core.light.FaintLights;
import dev.jstech.core.light.LampBlock;
import dev.jstech.core.light.LampBlockEntity;
import dev.jstech.core.light.LightBlock;
import dev.jstech.core.light.LightColours;
import dev.jstech.core.light.LightFall;
import dev.jstech.core.light.LightFlood;
import dev.jstech.core.light.LightKind;
import dev.jstech.core.light.LightMath;
import dev.jstech.core.light.SkyTints;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import org.jetbrains.annotations.Nullable;

/**
 * What gives light on the player's game, read off its blocks: the sources of a section, the way each one's light goes
 * through the blocks about it, and daylight's colour below what tints it. Reads the world and changes nothing, so it is
 * asked from the main thread or from another.
 */
final class LightSources {

    private static final int SECTION = SectionPos.SECTION_SIZE;
    /*
     * A lake of lava or a wall of lamps gives as much light as a few sources spread over it: past so many of one colour
     * in a section, one is kept for each few blocks a side; and past so many, one closed in on every side is no source.
     */
    private static final int MANY = 12;
    private static final int FEW_BLOCKS = 2;
    private static final int CROWD = 64;
    /* A lone block's glow is seen from this level on: a torch's or a lantern's, not a mushroom's. */
    private static final int GLOWS_FROM = 7;

    private LightSources() {
    }

    /** Whether a block of {@code state} gives light; not the light standing in the air, which lamps lay. */
    static boolean gives(final BlockState state) {
        return (state.getLightEmission() > 0 || state.hasDynamicLightEmission())
                && !(state.getBlock() instanceof LightBlock) && !(state.getBlock() instanceof LampBlock);
    }

    /**
     * Looks at the sources of {@code sections} as they are now, and how their light spreads.
     *
     * @param lamps  the lamps' sources, by section, asked for on the main thread
     * @param known  the light of sources whose way through the world is known not to have changed
     * @param spread whether their light is wanted, or only where they are, for their glow
     */
    static List<Looked> look(final ClientLevel level, final List<Long> sections,
                             final Map<Long, List<LightSource>> lamps, final Map<LightSource.Spot, LightFlood> known,
                             final boolean spread) {
        final LevelPassage passage = new LevelPassage(level);
        final List<Looked> looked = new ArrayList<>(sections.size());
        for (final long section : sections) {
            final List<LightSource> sources = new ArrayList<>(blocks(level, passage, section));
            sources.addAll(thinned(lamps.getOrDefault(section, List.of())));
            looked.add(new Looked(section, List.copyOf(sources), spread ? floods(passage, sources, known) : Map.of(),
                    spread ? shades(level, passage, section) : Map.of()));
        }
        return looked;
    }

    /** The light of each of {@code sources} as it goes through the world. */
    static Map<LightSource.Spot, LightFlood> floods(final ClientLevel level, final List<LightSource> sources) {
        return floods(new LevelPassage(level), sources, Map.of());
    }

    /** The lamps the player's game has, the places their spotlights light and what shines faintly, by section. */
    static Map<Long, List<LightSource>> lamps(final ClientLevel level) {
        final Map<Long, List<LightSource>> out = new HashMap<>();
        for (final LampBlockEntity lamp : LampBlockEntity.seen()) {
            if (lamp.getLevel() != level || !lamp.lit()) {
                continue;
            }
            final LightKind kind = lamp.kind();
            final BlockPos at = lamp.getBlockPos();
            // As bright as its flicker has it now, while how far it lights stays its kind's.
            add(out, new LightSource(at.getX(), at.getY(), at.getZ(), kind.intensity(), kind.colour(),
                    LightFall.strength(lamp.shining()), 0, LightSource.Kind.FIXED));
            if (kind.shape() != LightKind.Shape.POINT) {
                LampBeams.cells(level, lamp, kind).forEach((cell, lit) -> add(out, LightSource.bare(cell, lit.level(),
                        lit.colour(), LightSource.Kind.FIXED)));
            }
        }
        FaintLights.each(level, (at, light, shine) -> add(out, new LightSource(at.getX(), at.getY(), at.getZ(), light,
                shine.colour(), shine.strengthAt(light), 0, LightSource.Kind.FAINT)));
        return out;
    }

    /** Lets go of what the lamps' beams light, as the world is left. */
    static void clear() {
        LampBeams.CACHE.clear();
    }

    private static void add(final Map<Long, List<LightSource>> into, final LightSource source) {
        into.computeIfAbsent(SectionPos.asLong(SectionPos.blockToSectionCoord(source.x()),
                SectionPos.blockToSectionCoord(source.y()), SectionPos.blockToSectionCoord(source.z())),
                key -> new ArrayList<>()).add(source);
    }

    private static Map<LightSource.Spot, LightFlood> floods(final LevelPassage passage,
                                                            final List<LightSource> sources,
                                                            final Map<LightSource.Spot, LightFlood> known) {
        final Map<LightSource.Spot, LightFlood> out = new HashMap<>();
        for (final LightSource source : sources) {
            final LightSource.Spot spot = source.spot();
            if (!out.containsKey(spot)) {
                final LightFlood had = known.get(spot);
                out.put(spot, had != null ? had : LightFlood.spread(spot.x(), spot.y(), spot.z(), spot.level(),
                        spot.colour(), passage));
            }
        }
        return out;
    }

    /* A section's blocks that give light. */
    private static List<LightSource> blocks(final ClientLevel level, final LevelPassage passage, final long section) {
        final LevelChunkSection blocks = section(level, section);
        if (blocks == null || blocks.hasOnlyAir() || !blocks.maybeHas(LightSources::gives)) {
            return List.of();
        }
        final int bx = SectionPos.sectionToBlockCoord(SectionPos.x(section));
        final int by = SectionPos.sectionToBlockCoord(SectionPos.y(section));
        final int bz = SectionPos.sectionToBlockCoord(SectionPos.z(section));
        final BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        final List<LightSource> out = new ArrayList<>();
        for (int y = 0; y < SECTION; y++) {
            for (int z = 0; z < SECTION; z++) {
                for (int x = 0; x < SECTION; x++) {
                    final BlockState state = blocks.getBlockState(x, y, z);
                    if (!gives(state)) {
                        continue;
                    }
                    final int light = state.hasDynamicLightEmission() ? state.getLightEmission(level,
                            at.set(bx + x, by + y, bz + z)) : state.getLightEmission();
                    if (light <= 0) {
                        continue;
                    }
                    final LightColours.Shine shine = LightColours.shine(state);
                    out.add(new LightSource(bx + x, by + y, bz + z, light, shine.colour(), shine.strengthAt(light),
                            light >= GLOWS_FROM ? shine.glow() : 0, LightSource.Kind.FIXED));
                }
            }
        }
        if (out.size() > CROWD) {
            out.removeIf(source -> closedIn(passage, source));
        }
        return thinned(out);
    }

    /* Whether a source's light can leave it no way: what stands on every side stops light or is as it is. */
    private static boolean closedIn(final LevelPassage passage, final LightSource source) {
        final BlockState own = passage.state(source.x(), source.y(), source.z());
        for (final Direction side : Direction.values()) {
            final int x = source.x() + side.getStepX();
            final int y = source.y() + side.getStepY();
            final int z = source.z() + side.getStepZ();
            if (passage.state(x, y, z).getBlock() != own.getBlock() && passage.dims(x, y, z) < LightFlood.OPAQUE) {
                return false;
            }
        }
        return true;
    }

    /* The sources, one for each few blocks a side where there are many of one colour, the brightest there. */
    private static List<LightSource> thinned(final List<LightSource> sources) {
        if (sources.size() <= MANY) {
            return sources;
        }
        final Map<Integer, Integer> ofColour = new HashMap<>();
        sources.forEach(source -> ofColour.merge(source.colour(), 1, Integer::sum));
        final Map<Few, LightSource> kept = new LinkedHashMap<>();
        final List<LightSource> out = new ArrayList<>();
        for (final LightSource source : sources) {
            if (ofColour.get(source.colour()) <= MANY) {
                out.add(source);
            } else {
                kept.merge(new Few(source.x() >> FEW_BLOCKS, source.y() >> FEW_BLOCKS, source.z() >> FEW_BLOCKS,
                        source.colour()), source, (a, b) -> middle(a) <= middle(b) && a.level() >= b.level() ? a : b);
            }
        }
        out.addAll(kept.values());
        return out;
    }

    /* How far a source is from the middle of the few blocks it is kept for, by steps. */
    private static int middle(final LightSource source) {
        final int half = 1 << FEW_BLOCKS - 1;
        final int low = (1 << FEW_BLOCKS) - 1;
        return Math.abs((source.x() & low) - half) + Math.abs((source.y() & low) - half)
                + Math.abs((source.z() & low) - half);
    }

    /* The places below the section's tinting blocks open to the sky, and daylight's colour there. */
    private static Map<Long, Integer> shades(final ClientLevel level, final LevelPassage passage,
                                             final long section) {
        final LevelChunkSection blocks = section(level, section);
        if (blocks == null || blocks.hasOnlyAir() || !blocks.maybeHas(LightColours::tints)) {
            return Map.of();
        }
        final Map<Long, Integer> out = new HashMap<>();
        final int bx = SectionPos.sectionToBlockCoord(SectionPos.x(section));
        final int by = SectionPos.sectionToBlockCoord(SectionPos.y(section));
        final int bz = SectionPos.sectionToBlockCoord(SectionPos.z(section));
        final BlockPos.MutableBlockPos above = new BlockPos.MutableBlockPos();
        for (int y = 0; y < SECTION; y++) {
            for (int z = 0; z < SECTION; z++) {
                for (int x = 0; x < SECTION; x++) {
                    if (!LightColours.tints(blocks.getBlockState(x, y, z))
                            || level.getBrightness(LightLayer.SKY, above.set(bx + x, by + y + 1, bz + z))
                            < LightMath.BRIGHTEST) {
                        continue;
                    }
                    SkyTints.below(bx + x, by + y, bz + z, passage, (px, py, pz, colour) ->
                            out.put(BlockPos.asLong(px, py, pz), colour));
                }
            }
        }
        return out;
    }

    @Nullable
    private static LevelChunkSection section(final ClientLevel level, final long section) {
        final LevelChunk chunk = level.getChunkSource().getChunk(SectionPos.x(section), SectionPos.z(section),
                ChunkStatus.FULL, false);
        if (chunk == null) {
            return null;
        }
        final int index = chunk.getSectionIndexFromSectionY(SectionPos.y(section));
        return index < 0 || index >= chunk.getSectionsCount() ? null : chunk.getSection(index);
    }

    /**
     * A section looked at.
     *
     * @param section the section
     * @param sources what gives light in it
     * @param floods  each one's light as it goes through the world
     * @param shades  daylight's colour at each place below its tinting blocks
     */
    record Looked(long section, List<LightSource> sources, Map<LightSource.Spot, LightFlood> floods,
                  Map<Long, Integer> shades) {
    }

    /* A few blocks a side of a section, and the colour of the light there. */
    private record Few(int x, int y, int z, int colour) {
    }

    /* The world's blocks as light goes through them, read away from the main thread, one chunk kept at a time. */
    private static final class LevelPassage implements LightFlood.IPassage {

        private final ClientLevel level;
        private final BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        @Nullable
        private LevelChunk chunk;
        private int chunkX = Integer.MIN_VALUE;
        private int chunkZ = Integer.MIN_VALUE;

        LevelPassage(final ClientLevel level) {
            this.level = level;
        }

        @Override
        public int dims(final int x, final int y, final int z) {
            final BlockState state = state(x, y, z);
            return state.isAir() ? 0 : state.getLightBlock(this.level, this.at.set(x, y, z));
        }

        @Override
        public int tint(final int x, final int y, final int z) {
            final BlockState state = state(x, y, z);
            return state.isAir() ? LightMath.WHITE : LightColours.tint(state);
        }

        private BlockState state(final int x, final int y, final int z) {
            if (this.level.isOutsideBuildHeight(y)) {
                return Blocks.AIR.defaultBlockState();
            }
            final int cx = SectionPos.blockToSectionCoord(x);
            final int cz = SectionPos.blockToSectionCoord(z);
            if (cx != this.chunkX || cz != this.chunkZ) {
                this.chunk = this.level.getChunkSource().getChunk(cx, cz, ChunkStatus.FULL, false);
                this.chunkX = cx;
                this.chunkZ = cz;
            }
            return this.chunk == null ? Blocks.AIR.defaultBlockState() : this.chunk.getBlockState(this.at.set(x, y,
                    z));
        }
    }

    /* The places a lamp's spotlight lights, worked out as the server does, at most once a second each. */
    private static final class LampBeams {

        private static final Map<BlockPos, Cached> CACHE = new ConcurrentHashMap<>();
        private static final long KEEP_TICKS = 20;
        /* How long what a lamp lights is kept once it no longer lights, in ticks. */
        private static final long FORGET_TICKS = 200;

        /* When what the lamps no longer lighting lit was last let go of. */
        private static volatile long swept;

        static Map<BlockPos, BeamLights.Lit> cells(final ClientLevel level, final LampBlockEntity lamp,
                                                   final LightKind kind) {
            final long now = level.getGameTime();
            final Cached cached = CACHE.get(lamp.getBlockPos());
            // A lamp aboard a structure going sweeps the world: what it lights is worked out again each tick.
            final long keep = Beams.goingAboard(level, lamp.getBlockPos()) ? 1 : KEEP_TICKS;
            if (cached != null && now - cached.at() < keep && now >= cached.at()) {
                return cached.cells();
            }
            final Map<BlockPos, BeamLights.Lit> cells = Beams.lamp(level, lamp.getBlockPos(), lamp.facing(), kind,
                    kind.intensity());
            CACHE.put(lamp.getBlockPos(), new Cached(now, cells));
            // A lamp that lights has what it lights worked out again every second, so one not worked out for long
            // is gone, out or broken, or of another world.
            if (now - swept >= KEEP_TICKS || now < swept) {
                swept = now;
                CACHE.values().removeIf(old -> now - old.at() > FORGET_TICKS || now < old.at());
            }
            return cells;
        }

        private record Cached(long at, Map<BlockPos, BeamLights.Lit> cells) {

            Cached {
                cells = Map.copyOf(cells);
            }
        }
    }
}
