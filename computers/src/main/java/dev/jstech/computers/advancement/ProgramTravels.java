/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.advancement;

import com.mojang.serialization.Codec;
import dev.jstech.computers.JsComputers;
import dev.jstech.core.persistence.SaveLayout;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Where each of a player's programs was first run, so running one on a second computer can be told apart from
 * running it again on the first. Kept on the player, by program name, for as many programs as a player plausibly
 * carries between machines; past that the one run longest ago is forgotten for each new one. A save keeps the
 * programs and not their order, so of those read back from one any may be forgotten first.
 */
public final class ProgramTravels {

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, JsComputers.MODID);

    private static final int REMEMBERED = 64;

    /** The layout a player's first runs are saved in; a player saved before it had one holds the bare map. */
    public static final SaveLayout LAYOUT = SaveLayout.of(JsComputers.MODID + ":program_first_run");

    public static final Supplier<AttachmentType<Map<String, Long>>> FIRST_RUN = ATTACHMENT_TYPES.register(
            "program_first_run", () -> AttachmentType.<Map<String, Long>>builder(() -> new LinkedHashMap<>())
                    .serialize(LAYOUT.codec(Codec.unboundedMap(Codec.STRING, Codec.LONG)
                                    .<Map<String, Long>>xmap(LinkedHashMap::new, map -> map)),
                            map -> !map.isEmpty())
                    .copyOnDeath()
                    .build());

    private ProgramTravels() {
    }

    public static void register(final IEventBus modEventBus) {
        ATTACHMENT_TYPES.register(modEventBus);
    }

    /** Notes that {@code player} ran the program called {@code name} on the machine at {@code machine}. */
    public static void ran(final ServerPlayer player, final String name, final long machine) {
        final Map<String, Long> first = player.getData(FIRST_RUN);
        // Taken out and put back last, which keeps the programs in the order they were last run.
        final Long where = first.remove(name);
        while (first.size() >= REMEMBERED) {
            first.remove(first.keySet().iterator().next());
        }
        first.put(name, where == null ? machine : where);
        player.setData(FIRST_RUN, first);
        if (where != null && where != machine) {
            JscEvents.award(player, JscEvents.SIGMA_TWO_MACHINES);
        }
    }
}
