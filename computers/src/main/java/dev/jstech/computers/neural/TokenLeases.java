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
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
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
        /* The conversation being answered, for one that takes room on the cards as it grows. */
        @Nullable
        private final UUID talk;
        private long until;
        private boolean over;
        /* Its machine as last looked for, which walks the network, so it is looked for again only now and then. */
        @Nullable
        private NeuralMachines.Found found;
        private long lookedAt;

        private Held(final NetworkUuid network, final NodeUuid machine, final UUID model, final long tokens,
                     final String holder, @Nullable final UUID talk, final long until) {
            this.network = network;
            this.machine = machine;
            this.model = model;
            this.tokens = tokens;
            this.holder = holder;
            this.talk = talk;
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

        /** Its conversation is {@code length} tokens long now: what it takes on the cards grows, or shrinks, to that. */
        public void reaches(final ServerLevel level, final long length) {
            if (over || talk == null) {
                return;
            }
            final NeuralState state = NeuralState.of(level.getServer());
            final ModelTalks.Talk before = state.talks().find(machine, talk).orElse(null);
            if (before == null || before.tokens() == length) {
                return;
            }
            state.talks().put(machine, before.grown(length, level.getGameTime()));
            settle(level, state);
        }

        /** Lets the tokens go. */
        public void release() {
            over = true;
        }

        private void settle(final ServerLevel level, final NeuralState state) {
            if (found == null) {
                found = NeuralMachines.at(level, network, machine).orElse(null);
                lookedAt = level.getGameTime();
            }
            if (found != null && found.machine().running()) {
                CardAccount.settle(state, level, network, found);
            }
        }
    }

    /** Holds {@code tokens} a tick of {@code machine} for the model {@code model} loaded there. */
    public static Held take(final NetworkUuid network, final NodeUuid machine, final UUID model, final long tokens,
                            final String holder, final long now) {
        return take(network, machine, model, tokens, holder, null, now);
    }

    /**
     * Holds them for an answer to {@code talk}, a conversation the machine then has on its cards, whatever was there
     * and was left alone longer making room for it.
     */
    static Held take(final ServerLevel level, final NetworkUuid network, final NodeUuid machine, final long tokens,
                     final ModelTalks.Talk talk) {
        final Held held = take(network, machine, talk.model(), tokens, talk.holder(), talk.id(), level.getGameTime());
        final NeuralState state = NeuralState.of(level.getServer());
        state.talks().put(machine, talk);
        held.settle(level, state);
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

    /** The conversations being answered on that machine now. */
    public static Set<UUID> answeringOn(final NodeUuid machine) {
        final Set<UUID> out = new HashSet<>();
        for (final Held held : HELD.getOrDefault(machine, List.of())) {
            if (!held.over && held.talk != null) {
                out.add(held.talk);
            }
        }
        return out;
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
            long working = 0L;
            NeuralMachines.Found at = null;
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
                at = held.found;
                working += held.tokens;
                state.countMachineTokens(held.machine, now, held.tokens);
                state.countTokens(held.network, now, held.tokens);
            }
            if (at != null) {
                // All the conversations of a machine are one share of its work, however many they are.
                NeuralMachines.worked(at, now, working, at.machine().inferTokens());
            }
            // An answer that ended is the last time its conversation was spoken in.
            all.stream().filter(held -> held.over && held.talk != null).forEach(held -> state.talks()
                    .find(held.machine, held.talk).ifPresent(talk -> state.talks().put(held.machine,
                            talk.grown(talk.tokens(), now))));
            all.removeIf(held -> held.over);
        });
        HELD.values().removeIf(List::isEmpty);
    }

    /** Lets everything go, as the server stops. */
    static void clear() {
        HELD.clear();
    }

    private static Held take(final NetworkUuid network, final NodeUuid machine, final UUID model, final long tokens,
                             final String holder, @Nullable final UUID talk, final long now) {
        final Held held = new Held(network, machine, model, Math.max(1L, tokens), holder, talk, now + LASTS);
        HELD.computeIfAbsent(machine, any -> new ArrayList<>()).add(held);
        return held;
    }
}
