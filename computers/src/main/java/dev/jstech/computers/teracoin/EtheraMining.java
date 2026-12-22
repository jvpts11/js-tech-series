/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.teracoin;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.function.Consumer;
import java.util.random.RandomGenerator;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.jetbrains.annotations.Nullable;

/**
 * Ethera's second (computers/docs/design/teracoin.md, "Ethera"): before the Merge, the graphics cards mining it offer
 * their hashrate and the chain weighs them once a second, as Teracoin's does; at the Merge's height mining stops for
 * good, and from then on its validators make its blocks, slot by slot. Staking's slots and epochs run all along, as
 * the real beacon chain ran beside the mined one before their Merge.
 */
public final class EtheraMining {

    /* This second's miners, by the machine each runs on. */
    private static final Map<String, Offer> OFFERS = new LinkedHashMap<>();
    /* The weighings' chance, on the server's thread alone; a generator of java.base, as Teracoin's. */
    private static final RandomGenerator RANDOM = new SplittableRandom();

    private EtheraMining() {
    }

    /** Hands the game's bus what this answers, once, from the mod's constructor. */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, EtheraMining::onServerTick);
        NeoForge.EVENT_BUS.addListener(ServerStoppingEvent.class, event -> OFFERS.clear());
    }

    /** A miner hashed Ethera this second: it is weighed at the second's end. */
    public static void offer(final Offer offer) {
        OFFERS.put(offer.data().machine(), offer);
    }

    /**
     * Whether Ethera has merged to proof of stake on {@code server}: the chain at the Merge's height is merged, noted
     * here when the weighing has not noted it yet. A miner asks every second, and the second the chain reached the
     * height came before the weighing: by the DAG of the Merge's epoch, which no small card holds, it told its player
     * to buy a bigger card, and the Merge's own lines read block 0 of day 0.
     */
    public static boolean merged(final MinecraftServer server) {
        final TeracoinState state = TeracoinState.of(server);
        if (!state.staking().merged() && state.ethera().height() >= EtheraSettings.mergeHeight()) {
            state.staking().merge(server.overworld().getGameTime(), server.overworld().getDayTime(),
                    state.ethera().height());
            state.setDirty();
        }
        return state.staking().merged();
    }

    /**
     * Weighs the miners that offered since the last second and moves staking on, now: what the server's tick does once
     * a second. The block mined, or null.
     */
    @Nullable
    public static FoundBlock weigh(final MinecraftServer server) {
        final TeracoinState state = TeracoinState.of(server);
        final TeracoinChain chain = state.ethera();
        final Staking staking = state.staking();
        final long chainBefore = chain.version();
        final long stakingBefore = staking.version();
        final ServerLevel overworld = server.overworld();
        final long now = overworld.getGameTime();
        final long dayTime = overworld.getDayTime();
        final List<Offer> offers = new ArrayList<>(OFFERS.values());
        OFFERS.clear();
        final int mergeHeight = EtheraSettings.mergeHeight();
        if (!staking.merged() && chain.height() >= mergeHeight) {
            staking.merge(now, dayTime, chain.height());
        }
        FoundBlock found = null;
        if (!staking.merged()) {
            final List<MinerOffer> miners = new ArrayList<>(offers.size());
            for (final Offer offer : offers) {
                miners.add(offer.data());
            }
            found = chain.resolve(now, dayTime, dayTime / 24_000L, miners, RANDOM);
            if (found != null) {
                chain.creditAlone(found);
                for (final Offer offer : offers) {
                    if (offer.data().machine().equals(found.machine())) {
                        offer.found().accept(found);
                    }
                }
                if (chain.height() >= mergeHeight) {
                    staking.merge(now, dayTime, chain.height());
                }
            }
        }
        // The pools' servers sign before the slot and the epoch are judged, so a server up this second counts.
        StakingPools.signAll(server);
        staking.advance(chain, now, dayTime);
        if (chain.version() != chainBefore || staking.version() != stakingBefore) {
            state.setDirty();
        }
        return found;
    }

    private static void onServerTick(final ServerTickEvent.Post event) {
        if (event.getServer().getTickCount() % TeracoinMining.SECOND == 0) {
            weigh(event.getServer());
        }
    }

    /**
     * A miner's second on Ethera: what it offers the chain, and what it does when its work finds a block.
     *
     * @param data  its hashrate and the address it pays
     * @param found what it does when its work finds a block
     */
    public record Offer(MinerOffer data, Consumer<FoundBlock> found) {
    }
}
