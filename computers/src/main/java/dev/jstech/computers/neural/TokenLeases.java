/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.neural;

import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * The tokens of the network's machines held by conversations with language models (computers/docs/design/ai.md): each
 * holds so many tokens a tick of the machine its model is loaded on while it works, the machine heats and draws for
 * them, and the INFERs share what is left. A hold nobody renews goes by itself, so one whose player left does not
 * keep a machine busy.
 */
public final class TokenLeases {

    /** How long a hold lasts without being renewed, in ticks. */
    public static final long LASTS = 200L;

    /* How often a hold looks again whether its machine is still on, in ticks. */
    private static final long LOOK_EVERY = 20L;

    private static final Map<NodeUuid, List<Held>> HELD = new HashMap<>();

    private TokenLeases() {
    }

    /** One hold: who has it, on which machine and for which model, how much, and until when. */
    public static final class Held {

        private final NetworkUuid network;
        private final NodeUuid machine;
        private final UUID model;
        private final long tokens;
        private final String holder;
        private long until;
        private boolean over;
        /* Its machine as last looked for, which walks the network, so it is looked for again only now and then. */
        @Nullable
        private NeuralMachines.Found found;
        private long lookedAt;

        private Held(final NetworkUuid network, final NodeUuid machine, final UUID model, final long tokens,
                     final String holder, final long until) {
            this.network = network;
            this.machine = machine;
            this.model = model;
            this.tokens = tokens;
            this.holder = holder;
            this.until = until;
        }

        /** The tokens a tick it holds. */
        public long tokens() {
            return tokens;
        }

        /** Whether it still stands: renewed in time, not let go, its machine on with the model loaded. */
        public boolean stands() {
            return !over;
        }

        /** Holds on for {@link TokenLeases#LASTS} ticks more from {@code now}. */
        public void renew(final long now) {
            until = now + LASTS;
        }

        /** Lets the tokens go. */
        public void release() {
            over = true;
        }
    }

    /** Holds {@code tokens} a tick of {@code machine} for the model {@code model} loaded there. */
    public static Held take(final NetworkUuid network, final NodeUuid machine, final UUID model, final long tokens,
                            final String holder, final long now) {
        final Held held = new Held(network, machine, model, Math.max(1L, tokens), holder, now + LASTS);
        HELD.computeIfAbsent(machine, any -> new ArrayList<>()).add(held);
        return held;
    }

    /** The tokens a tick held of that machine now. */
    public static long heldOn(final NodeUuid machine) {
        long total = 0L;
        for (final Held held : HELD.getOrDefault(machine, List.of())) {
            total += held.over ? 0L : held.tokens;
        }
        return total;
    }

    /** Who holds tokens of that machine now, in the order they took them. */
    public static List<String> holdersOn(final NodeUuid machine) {
        return HELD.getOrDefault(machine, List.of()).stream().filter(Held::stands).map(held -> held.holder).toList();
    }

    /** One tick: every hold that stands works its machine, and those whose time or machine is gone end. */
    static void tick(final MinecraftServer server) {
        if (HELD.isEmpty()) {
            return;
        }
        final ServerLevel level = server.overworld();
        final long now = level.getGameTime();
        final NeuralState state = NeuralState.of(server);
        HELD.values().forEach(all -> {
            for (final Held held : all) {
                if (held.over) {
                    continue;
                }
                if (held.found == null || now - held.lookedAt >= LOOK_EVERY) {
                    held.found = NeuralMachines.at(level, held.network, held.machine).orElse(null);
                    held.lookedAt = now;
                }
                if (now >= held.until || held.found == null || !held.found.machine().running()
                        || state.loaded(held.machine).stream()
                        .noneMatch(loaded -> loaded.model().id().equals(held.model))) {
                    held.over = true;
                    continue;
                }
                NeuralMachines.worked(held.found);
                state.countMachineTokens(held.machine, now, held.tokens);
                state.countTokens(held.network, now, held.tokens);
            }
            all.removeIf(held -> held.over);
        });
        HELD.values().removeIf(List::isEmpty);
    }

    /** Lets everything go, as the server stops. */
    static void clear() {
        HELD.clear();
    }
}
