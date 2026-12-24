/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.hardware.AnchorCardSpec;
import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.ExpansionCardKind;
import dev.jstech.computers.hardware.IExpansionCardSpec;
import dev.jstech.core.region.ChunkLoaders;
import dev.jstech.core.region.ChunkLoadingBalance;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * What a Network Anchor Card does for the machine it sits in: while the machine runs, the chunks round it stay loaded
 * through J's Core's chunk loading, under the name of whoever works the machine and within their quota; when it stops,
 * loses its card or has nobody working it, they are let go (computers/docs/design/network.md).
 *
 * <p>It asks once a second and holds no record of its own: what is kept is read back from J's Core every time, so a
 * machine that comes back after a restart, switched off meanwhile, lets go of what it kept before.
 */
@TextHolder
public final class ChunkAnchor {

    private int checkIn;
    /* Whether it may still hold chunks: what it last kept, or a first look after the machine loaded. */
    private boolean mayHold = true;
    // Whether the last refusal was written down, so it is told once and not every second.
    private boolean told;
    /* While the card is refused chunks: the chunks the owner (or the server) has loaded and the most it may; 0 else. */
    private int shortUsed;
    private int shortLimit;

    /** Why the chunks are kept, as an operator who finds the world held open reads it beside the owner's name. */
    public static final TextKey REASON = TextKey.of("jsc.chunk_anchor.reason",
            "A computer's Network Anchor Card keeps the chunks round it loaded");
    /** What a machine's desktop says when its card is refused chunks, and what its case's panel shows. */
    public static final TextKey CARD = TextKey.of("jsc.chunk_anchor.card", "Network Anchor Card");
    public static final TextKey QUOTA_FULL = TextKey.of("jsc.chunk_anchor.quota_full",
            "Your chunk quota is full (%s of %s): this %s is not kept loaded while nobody is near it.");
    public static final TextKey SERVER_FULL = TextKey.of("jsc.chunk_anchor.server_full",
            "The server keeps as many chunks loaded as it allows (%s of %s): this %s is not kept loaded while"
                    + " nobody is near it.");
    public static final TextKey PANEL = TextKey.of("jsc.chunk_anchor.panel", "ANCHOR CARD");
    public static final TextKey PANEL_QUOTA = TextKey.of("jsc.chunk_anchor.panel_quota", "quota full %s/%s");
    private static final int CHECK_EVERY = 20;

    /**
     * How many chunks the anchor cards of {@code build} keep on each side of the machine's own: the farthest of them,
     * or -1 when it has none.
     */
    public static int reachOf(@Nullable final ComputerBuild build) {
        int reach = -1;
        if (build != null) {
            for (final IExpansionCardSpec card : build.cardsOfKind(ExpansionCardKind.ANCHOR)) {
                if (card instanceof AnchorCardSpec anchor) {
                    reach = Math.max(reach, anchor.reach());
                }
            }
        }
        return reach;
    }

    /** Lets go of every chunk the machine at {@code source} kept, as a machine taken down does. */
    public static void letGo(final ServerLevel level, final BlockPos source) {
        ChunkLoaders.releaseAll(level, source);
    }

    /**
     * Lets go of every chunk the machine at {@code source} kept as its block, {@code was}, gives its place to
     * {@code next}, however it goes: broken, blown up, or lifted whole by a moving structure or a contraption, which
     * takes its block entity away first and breaks nothing. Set down somewhere else, it asks for its chunks from there.
     */
    public static void leaving(final Level level, final BlockPos source, final BlockState was, final BlockState next) {
        if (level instanceof ServerLevel server && !was.is(next.getBlock())) {
            letGo(server, source);
        }
    }

    /**
     * Once a second, keeps the square {@code reach} chunks on each side of {@code source}'s chunk loaded for
     * {@code owner}, nearest first, or lets go of it all when {@code reach} is negative or nobody works the machine.
     *
     * @return the chunks it keeps now and how many it wants, while the owner's quota or the server's budget refuses
     *         it some and that has not been told yet ({@link #told()}); null otherwise
     */
    @Nullable
    public Refusal tick(final ServerLevel level, final BlockPos source, @Nullable final UUID owner, final int reach) {
        if (--checkIn > 0) {
            return null;
        }
        checkIn = CHECK_EVERY;
        if (reach < 0 || owner == null) {
            if (mayHold) {
                ChunkLoaders.releaseAll(level, source);
                mayHold = false;
            }
            told = false;
            shortUsed = 0;
            shortLimit = 0;
            return null;
        }
        mayHold = true;
        final List<ChunkPos> wanted = square(new ChunkPos(source), reach);
        final Set<ChunkPos> held = ChunkLoaders.loadedFrom(level, source);
        final Set<ChunkPos> covered = new LinkedHashSet<>(wanted);
        for (final ChunkPos chunk : held) {
            if (!covered.contains(chunk)) {
                ChunkLoaders.release(level, source, chunk);
            }
        }
        ChunkLoaders.LoadOutcome refused = null;
        for (final ChunkPos chunk : wanted) {
            if (held.contains(chunk)) {
                continue;
            }
            final ChunkLoaders.LoadOutcome outcome = ChunkLoaders.load(level, source, owner, REASON, chunk, true);
            if (outcome == ChunkLoaders.LoadOutcome.LIMIT_REACHED
                    || outcome == ChunkLoaders.LoadOutcome.SERVER_FULL) {
                refused = outcome;
                break;
            }
        }
        if (refused == null) {
            told = false;
            shortUsed = 0;
            shortLimit = 0;
            return null;
        }
        // The owner's quota, or the server's budget when that is what ran out first.
        final boolean server = refused == ChunkLoaders.LoadOutcome.SERVER_FULL;
        shortUsed = server ? ChunkLoaders.loadedOnServer(level.getServer())
                : ChunkLoaders.loadedBy(level.getServer(), owner);
        shortLimit = server ? ChunkLoadingBalance.serverBudget() : ChunkLoadingBalance.limit();
        return told ? null : new Refusal(ChunkLoaders.loadedFrom(level, source).size(), wanted.size(), shortUsed,
                shortLimit, server);
    }

    /** The chunks the owner has loaded while the card is refused more, or 0 while it keeps all it wants. */
    public int shortUsed() {
        return shortUsed;
    }

    /** The most chunks the owner may load while the card is refused more, or 0 while it keeps all it wants. */
    public int shortLimit() {
        return shortLimit;
    }

    /**
     * The refusal {@link #tick} returned is written down: it is not returned again until the quota has had room once
     * more. A machine off any network, whose log there is none to write in, does not call this, and is told again.
     */
    public void told() {
        told = true;
    }

    /* The chunks {@code reach} on each side of {@code centre}, the centre first and then ring by ring outwards. */
    private static List<ChunkPos> square(final ChunkPos centre, final int reach) {
        final List<ChunkPos> out = new ArrayList<>();
        for (int dx = -reach; dx <= reach; dx++) {
            for (int dz = -reach; dz <= reach; dz++) {
                out.add(new ChunkPos(centre.x + dx, centre.z + dz));
            }
        }
        out.sort(Comparator.comparingInt(chunk -> Math.max(Math.abs(chunk.x - centre.x),
                Math.abs(chunk.z - centre.z))));
        return out;
    }

    /**
     * A refusal: the owner keeps as many chunks loaded as they may, or the server as many as it allows.
     *
     * @param kept   the chunks the card keeps now
     * @param wanted the chunks it would keep
     * @param used   the chunks the owner has loaded, or the server when its budget ran out
     * @param limit  the most the owner may load, or the server's budget
     * @param server whether it was the server's budget that ran out, not the owner's quota
     */
    public record Refusal(int kept, int wanted, int used, int limit, boolean server) {
    }
}
