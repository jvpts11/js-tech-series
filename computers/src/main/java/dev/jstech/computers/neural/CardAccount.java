/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.neural;

import dev.jstech.computers.ai.CardRoom;
import dev.jstech.computers.ai.Offload;
import dev.jstech.computers.ai.SpokenWindow;
import dev.jstech.computers.monitor.VideoMemory;
import dev.jstech.computers.os.VramLedger;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;

/**
 * The one account of a machine's video memory (computers/docs/design/ai.md): its monitors and graphics windows first,
 * then its models' weights, then the conversations with them. It is worked out again whenever a model is loaded or let
 * go or a conversation grows or ends, and once a second for the windows opened since; everything that shows where a
 * model sits reads what it left.
 */
final class CardAccount {

    private CardAccount() {
    }

    /** The video memory {@code found} has for its models: all of it but what its monitors and windows hold. */
    static long cardsOf(final ServerLevel level, final NeuralMachines.Found found) {
        long bytes = found.machine().vramBytes();
        for (final NeuralMachines.Found each : NeuralMachines.pooledWith(level, found)) {
            bytes -= screensOf(each);
        }
        return Math.max(0L, bytes);
    }

    /** What the monitors and the graphics windows of {@code found} take of its cards' memory. */
    static long screensOf(final NeuralMachines.Found found) {
        // Its own dimension, where its monitors stand, whichever one the network is asked from.
        if (!(found.os().block().getLevel() instanceof ServerLevel level)) {
            return 0L;
        }
        final VideoMemory.State state = VideoMemory.of(level, found.os());
        if (state.shared()) {
            return 0L;
        }
        // A server board's console draws from memory of its own, which the cards' figure does not count.
        final long own = Math.max(0L, state.ledger().totalKb()
                - (long) found.os().totalVramMb() * VramLedger.KB_PER_MB);
        return Math.max(0L, state.ledger().usedKb() - own) * VramLedger.KB_PER_MB;
    }

    /** What a loaded model takes for itself: its weights, and the window one of the network's own keeps ready. */
    static long weightsOf(final NeuralState.Loaded loaded) {
        return loaded.model().speaks() ? loaded.model().bytes()
                : SpokenWindow.bytes(loaded.model(), loaded.model().window());
    }

    /** Puts everything on {@code found}, and on the machines its cards are joined with, where it goes now. */
    static void settle(final NeuralState state, final ServerLevel level, final NetworkUuid network,
                       final NeuralMachines.Found found) {
        final List<NeuralMachines.Found> pool = NeuralMachines.pooledWith(level, found);
        final long[] memory = new long[pool.size()];
        final List<CardRoom.Weights> weights = new ArrayList<>();
        final List<CardRoom.Talk> talks = new ArrayList<>();
        for (int i = 0; i < pool.size(); i++) {
            final NodeUuid node = pool.get(i).machine().node();
            memory[i] = pool.get(i).machine().memoryBytes();
            final List<NeuralState.Loaded> loaded = state.loadedOn(node, network);
            for (final NeuralState.Loaded each : loaded) {
                weights.add(new CardRoom.Weights(i, weightsOf(each)));
            }
            final Set<UUID> answering = TokenLeases.answeringOn(node);
            for (final ModelTalks.Talk talk : state.talks().on(node)) {
                final long bytes = loaded.stream().filter(each -> each.model().id().equals(talk.model())).findFirst()
                        .map(each -> talk.bytes(each.model())).orElse(0L);
                talks.add(new CardRoom.Talk(i, bytes, answering.contains(talk.id()), talk.spokenAt()));
            }
        }
        if (weights.isEmpty()) {
            return;
        }
        final CardRoom room = CardRoom.of(cardsOf(level, found), memory, weights, talks);
        int model = 0;
        int talk = 0;
        for (final NeuralMachines.Found each : pool) {
            final NodeUuid node = each.machine().node();
            final int models = state.loaded(node).size();
            state.placed(node, List.copyOf(room.weights().subList(model, model + models)));
            model += models;
            final int held = state.talks().on(node).size();
            state.talks().seat(node, room.talks().subList(talk, talk + held));
            talk += held;
        }
    }

    /** What a machine has left for one model more: conversations give their place up to weights. */
    static Offload freeFor(final NeuralState state, final ServerLevel level, final NeuralMachines.Found found,
                           final UUID loading) {
        long vram = cardsOf(level, found);
        long memory = found.machine().memoryBytes();
        for (final NeuralMachines.Found each : NeuralMachines.pooledWith(level, found)) {
            final boolean here = each.machine().node().equals(found.machine().node());
            for (final NeuralState.Loaded loaded : state.loaded(each.machine().node())) {
                if (here && loaded.model().id().equals(loading)) {
                    continue;
                }
                vram -= loaded.offload().vramBytes();
                memory -= here ? loaded.offload().memoryBytes() : 0L;
            }
        }
        return new Offload(Math.max(0L, vram), Math.max(0L, memory));
    }
}
