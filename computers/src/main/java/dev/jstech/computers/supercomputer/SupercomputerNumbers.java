/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.supercomputer;

import com.mojang.serialization.Codec;
import dev.jstech.computers.JsComputers;
import dev.jstech.core.state.CoreState;
import dev.jstech.core.state.CoreStates;
import dev.jstech.core.state.ServerState;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;

/**
 * The numbers each network's supercomputers go by while unnamed (SC-1, SC-2 ...), those in chunks that are not loaded
 * with the rest: a machine out of reach is off the network's list, and read from that list alone its number was given
 * to another. A machine's number goes with it once it is broken.
 */
public final class SupercomputerNumbers {

    /* By the network's id, the number of each of its supercomputers by the machine's id. */
    private static final ServerState<Map<String, Map<String, Integer>>> NUMBERS = CoreState.builder(
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "supercomputer_numbers"),
            Codec.unboundedMap(Codec.STRING, Codec.unboundedMap(Codec.STRING, Codec.INT)),
            Map.<String, Map<String, Integer>>of()).server();

    private SupercomputerNumbers() {
    }

    /** Registers the numbers, once, from the mod's constructor. */
    public static void listen() {
        CoreStates.register(NUMBERS);
    }

    /** The highest number a supercomputer of {@code network} goes by, loaded or not, or 0 when it has none. */
    public static int highest(final MinecraftServer server, final NetworkUuid network) {
        int highest = 0;
        for (final int number : NUMBERS.get(server).getOrDefault(key(network), Map.of()).values()) {
            highest = Math.max(highest, number);
        }
        return highest;
    }

    /** Notes that {@code machine} goes by {@code number} on {@code network}, and on no other. */
    public static void note(final MinecraftServer server, final NetworkUuid network, final NodeUuid machine,
                            final int number) {
        final String id = machine.value().toString();
        final Integer known = NUMBERS.get(server).getOrDefault(key(network), Map.of()).get(id);
        if (known != null && known == number) {
            return;
        }
        final Map<String, Map<String, Integer>> next = without(NUMBERS.get(server), id);
        final Map<String, Integer> here = new HashMap<>(next.getOrDefault(key(network), Map.of()));
        here.put(id, number);
        next.put(key(network), Map.copyOf(here));
        NUMBERS.set(server, Map.copyOf(next));
    }

    /** {@code machine}'s interface was broken: placed again it is another machine, and its number is free. */
    public static void gone(final MinecraftServer server, final NodeUuid machine) {
        final String id = machine.value().toString();
        if (NUMBERS.get(server).values().stream().anyMatch(numbers -> numbers.containsKey(id))) {
            NUMBERS.set(server, Map.copyOf(without(NUMBERS.get(server), id)));
        }
    }

    private static Map<String, Map<String, Integer>> without(final Map<String, Map<String, Integer>> all,
                                                             final String machine) {
        final Map<String, Map<String, Integer>> next = new HashMap<>();
        all.forEach((network, numbers) -> {
            final Map<String, Integer> rest = new HashMap<>(numbers);
            rest.remove(machine);
            if (!rest.isEmpty()) {
                next.put(network, Map.copyOf(rest));
            }
        });
        return next;
    }

    private static String key(final NetworkUuid network) {
        return network.value().toString();
    }
}
