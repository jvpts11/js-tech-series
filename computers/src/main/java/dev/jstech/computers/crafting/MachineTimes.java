/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.crafting;

import com.mojang.serialization.Codec;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.state.CoreState;
import dev.jstech.core.state.CoreStates;
import dev.jstech.core.state.ServerState;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * How long the machines of each network really take a run of each recipe, from what they were given to what came back,
 * and how many runs came back lately (computers/docs/design/programs.md): what a plan of production goes by when it is
 * told to use what was measured, and what it shows of itself live. The last {@value #KEPT} runs of a recipe are kept
 * with the world; how many came back in the last ten minutes only while it runs.
 */
public final class MachineTimes {

    private final Map<BlockPos, Long> since = new HashMap<>();
    private final Map<NetworkUuid, Map<String, Deque<Back>>> back = new HashMap<>();
    /* The times as they change, taken from the saved ones when a network is first met, and written back now and then. */
    private final Map<NetworkUuid, Map<String, Deque<Integer>>> took = new HashMap<>();
    private boolean changed;

    /** The last runs whose time is kept. */
    public static final int KEPT = 40;
    /** The spans the last ten minutes are told by, and how long each is, in ticks. */
    public static final int SPANS = 60;
    public static final int SPAN_TICKS = 200;
    /* A machine that gives back later than this was left waiting for something. */
    private static final long LONGEST = 72_000L;
    /* How often what changed is written down with the world. */
    private static final int WRITE_EVERY = 600;

    /* Of each network, the ticks its last runs took of each recipe, by its key. */
    private static final ServerState<Map<NetworkUuid, Map<String, List<Integer>>>> STATE = CoreState.builder(
                    ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "machine_times"),
                    Codec.unboundedMap(UUIDUtil.STRING_CODEC.xmap(NetworkUuid::new, NetworkUuid::value),
                            Codec.unboundedMap(Codec.STRING, Codec.INT.listOf())),
                    Map.<NetworkUuid, Map<String, List<Integer>>>of())
            .fileName("jsc_machine_times")
            .server();
    /* What is going on now, for as long as the server runs. */
    private static final Map<MinecraftServer, MachineTimes> NOW = new WeakHashMap<>();

    private MachineTimes() {
    }

    /* Runs that came back in one span of time. */
    private record Back(long span, double runs) {
    }

    /** Keeps the times with the world, once, from the mod's constructor. */
    public static void register() {
        CoreStates.register(STATE);
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, event -> {
            if (event.getServer().getTickCount() % WRITE_EVERY == 0) {
                now(event.getServer()).write(event.getServer());
            }
        });
    }

    /** The name a recipe goes by here: what it is for, and what goes into it, whatever the amounts. */
    public static String key(final String gives, final Collection<String> takes) {
        return gives + "<" + String.join(",", new TreeSet<>(takes));
    }

    static String key(final ProcessingPattern pattern) {
        final ProcessingPattern.ProcessingOutput first = pattern.primaryOutput();
        return key(first == null ? "" : first.key().id(), pattern.inputs().stream().map(one -> one.key().id())
                .toList());
    }

    /** The machine at {@code machine} was given a run while it had none. */
    static void fed(final MinecraftServer server, final BlockPos machine, final long now) {
        now(server).since.putIfAbsent(machine, now);
    }

    /** The machine at {@code machine} has nothing of its job's left. */
    static void idle(final MinecraftServer server, final BlockPos machine) {
        now(server).since.remove(machine);
    }

    /** {@code runs} of a recipe came back from the machine at {@code machine}. */
    static void back(final MinecraftServer server, final NetworkUuid network, final ProcessingPattern pattern,
                     final BlockPos machine, final double runs, final long now) {
        final String key = key(pattern);
        final MachineTimes times = now(server);
        times.count(network, key, runs, now);
        final Long from = times.since.get(machine);
        if (from == null || runs < 1.0 || now <= from || now - from > LONGEST * runs) {
            return;
        }
        times.since.put(machine, now);
        final Deque<Integer> all = times.tookOf(server, network).computeIfAbsent(key, none -> new ArrayDeque<>());
        final int each = (int) Math.max(1L, Math.round((now - from) / runs));
        for (int i = 0; i < Math.min(KEPT, (int) runs); i++) {
            all.addLast(each);
        }
        while (all.size() > KEPT) {
            all.removeFirst();
        }
        times.changed = true;
    }

    /** {@code runs} of a bench recipe were made. */
    static void benched(final MinecraftServer server, final NetworkUuid network, final CraftingPattern pattern,
                        final double runs, final long now) {
        now(server).count(network, key(StorageKey.of(pattern.result()).id(), pattern.ingredientTotals().keySet()
                .stream().map(StorageKey::id).toList()), runs, now);
    }

    /** What is known of a recipe's runs on a network. */
    public static Told of(final MinecraftServer server, final NetworkUuid network, final String key, final long now) {
        final MachineTimes times = now(server);
        final Deque<Integer> took = times.tookOf(server, network).getOrDefault(key, new ArrayDeque<>());
        final float[] spans = new float[SPANS];
        final long last = now / SPAN_TICKS;
        for (final Back one : times.back.getOrDefault(network, Map.of()).getOrDefault(key, new ArrayDeque<>())) {
            final int place = (int) (SPANS - 1 - (last - one.span()));
            if (place >= 0 && place < SPANS) {
                spans[place] = (float) one.runs();
            }
        }
        return new Told(took.size(), took.stream().mapToInt(Integer::intValue).average().orElse(0.0), spans);
    }

    /** Lets go of what is known of a network that is gone. */
    public static void forget(final MinecraftServer server, final NetworkUuid network) {
        final MachineTimes times = now(server);
        times.back.remove(network);
        times.took.put(network, new HashMap<>());
        times.changed = true;
    }

    private void count(final NetworkUuid network, final String key, final double runs, final long now) {
        final Deque<Back> all = this.back.computeIfAbsent(network, none -> new HashMap<>())
                .computeIfAbsent(key, none -> new ArrayDeque<>());
        final long span = now / SPAN_TICKS;
        final double before = !all.isEmpty() && all.getLast().span() == span ? all.removeLast().runs() : 0.0;
        all.addLast(new Back(span, before + runs));
        while (all.getFirst().span() <= span - SPANS) {
            all.removeFirst();
        }
    }

    private Map<String, Deque<Integer>> tookOf(final MinecraftServer server, final NetworkUuid network) {
        return this.took.computeIfAbsent(network, none -> {
            final Map<String, Deque<Integer>> out = new HashMap<>();
            STATE.get(server).getOrDefault(network, Map.of()).forEach((key, all) ->
                    out.put(key, new ArrayDeque<>(all)));
            return out;
        });
    }

    private void write(final MinecraftServer server) {
        if (!this.changed) {
            return;
        }
        this.changed = false;
        STATE.update(server, all -> {
            final Map<NetworkUuid, Map<String, List<Integer>>> out = new HashMap<>(all);
            this.took.forEach((network, recipes) -> {
                final Map<String, List<Integer>> ours = new HashMap<>();
                recipes.forEach((key, took) -> ours.put(key, List.copyOf(took)));
                if (ours.isEmpty()) {
                    out.remove(network);
                } else {
                    out.put(network, Map.copyOf(ours));
                }
            });
            return Map.copyOf(out);
        });
    }

    private static MachineTimes now(final MinecraftServer server) {
        return NOW.computeIfAbsent(server, none -> new MachineTimes());
    }

    /**
     * What is known of a recipe.
     *
     * @param runs  how many of its last runs were timed
     * @param ticks what they took on the average
     * @param spans the runs that came back in each span of the last ten minutes, the oldest first
     */
    public record Told(int runs, double ticks, float[] spans) {
    }
}
