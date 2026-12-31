/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.benchmark;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.jstech.computers.JsComputers;
import dev.jstech.core.state.CoreState;
import dev.jstech.core.state.CoreStates;
import dev.jstech.core.state.ServerState;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/**
 * The lists the server's players send their scores to, one for each benchmark, a place each: only who sent theirs is
 * there, and sending another replaces it.
 */
public final class BenchBoard {

    /** Nerdbench's list and 3DMarc's. */
    public static final String NERDBENCH = "nerdbench";
    public static final String THREEDMARC = "threedmarc";
    private static final Codec<Place> PLACE = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf("player").forGetter(Place::player),
            Codec.INT.fieldOf("one").forGetter(Place::one),
            Codec.INT.fieldOf("every").forGetter(Place::every),
            Codec.INT.fieldOf("graphics").forGetter(Place::graphics),
            BenchSetting.CODEC.fieldOf("setting").forGetter(Place::setting)
    ).apply(instance, Place::new));
    private static final ServerState<Map<String, Map<UUID, Place>>> LISTS = CoreState.builder(
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "benchmarks"), Codec.unboundedMap(Codec.STRING,
                    Codec.unboundedMap(UUIDUtil.STRING_CODEC, PLACE)), Map.<String, Map<UUID, Place>>of())
            .fileName("jsc_benchmarks").server();

    private BenchBoard() {
    }

    /**
     * A player's place.
     *
     * @param every what every core made, or 3DMarc's score, which is what the list is first shown by
     */
    public record Place(String player, int one, int every, int graphics, BenchSetting setting) {

        public static final Codec<Place> CODEC = PLACE;
    }

    /** Registers the lists, once, from the mod's constructor. */
    public static void listen() {
        CoreStates.register(LISTS);
    }

    /** Puts {@code player}'s place on a list, in place of the one they had. */
    public static void send(final ServerPlayer player, final String list, final Place place) {
        final Map<String, Map<UUID, Place>> all = new HashMap<>(LISTS.get(player.server));
        final Map<UUID, Place> there = new HashMap<>(all.getOrDefault(list, Map.of()));
        there.put(player.getUUID(), place);
        all.put(list, Map.copyOf(there));
        LISTS.set(player.server, Map.copyOf(all));
    }

    /** A list, by what every core made. */
    public static List<Place> of(final MinecraftServer server, final String list) {
        return LISTS.get(server).getOrDefault(list, Map.of()).values().stream().sorted(Comparator.comparingInt(
                Place::every).reversed().thenComparing(Place::player)).toList();
    }
}
