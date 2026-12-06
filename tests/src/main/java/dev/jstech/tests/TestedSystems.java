/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests;

import dev.jstech.core.audio.AudioSettings;
import dev.jstech.core.config.ConfigFile;
import dev.jstech.core.config.ConfigKey;
import dev.jstech.core.config.CoreConfigKeys;
import dev.jstech.core.effect.EffectSettings;
import dev.jstech.core.light.LightingSettings;
import java.util.List;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * The Core's systems that change the world and what a player's game shows, turned on for the test runs as a modpack
 * that wants them turns them on. A player's game has them off until somebody chooses them; the tests of each system
 * watch it at work.
 */
public final class TestedSystems {

    /** The world's systems, in the server's balance file, turned on as each world of the tests starts. */
    public static final List<ConfigKey<Boolean>> WORLD = List.of(CoreConfigKeys.HAZARDS_RADIATION,
            CoreConfigKeys.HAZARDS_NATURAL_RADIOACTIVITY, CoreConfigKeys.HAZARDS_MOBS_SUFFER,
            CoreConfigKeys.HAZARDS_LUNGS, CoreConfigKeys.HAZARDS_BODY_TEMPERATURE, CoreConfigKeys.HAZARDS_ITEM_HAZARDS,
            CoreConfigKeys.HAZARDS_DISSONANCE, CoreConfigKeys.HAZARDS_POLLUTION, CoreConfigKeys.HAZARDS_WITHERING,
            CoreConfigKeys.EXPLOSIONS_GAME_SHOWN, CoreConfigKeys.FIRE_REMAINS, CoreConfigKeys.FIRE_WIND,
            CoreConfigKeys.FIRE_SMOKE, CoreConfigKeys.HEAT_IGNITES, CoreConfigKeys.HEAT_HOT_SURFACES_BURN,
            CoreConfigKeys.ROOMS_DECOMPRESSION_PULL, CoreConfigKeys.ROOMS_FIRE_IN_PURE_OXYGEN,
            CoreConfigKeys.ROOMS_FIRE_NEEDS_OXYGEN, CoreConfigKeys.ROOMS_MOBS_BREATHE,
            CoreConfigKeys.ROOMS_PLANTS_NEED_AIR, CoreConfigKeys.ROOMS_BLOCKS_BURST, CoreConfigKeys.VEINS_ENABLED,
            CoreConfigKeys.WORLD_EVENTS_ENABLED);
    /** The lights a player's game draws. */
    public static final List<ConfigKey<Boolean>> LIGHTING = List.of(LightingSettings.COLOURED,
            LightingSettings.DYNAMIC);
    /** The effects a player's game draws. */
    public static final List<ConfigKey<Boolean>> EFFECTS = List.of(EffectSettings.DISTORTION);
    /** What a player's game does to the sounds it plays. */
    public static final List<ConfigKey<Boolean>> AUDIO = List.of(AudioSettings.OCCLUSION, AudioSettings.ACOUSTICS,
            AudioSettings.RINGING_EARS);

    private TestedSystems() {
    }

    /** Turns them on in the test runs: the world's as each world starts, the player's once the game is set up. */
    static void register(final IEventBus modEventBus) {
        NeoForge.EVENT_BUS.addListener(ServerStartedEvent.class, event -> turnOn(CoreConfigKeys.FILE, WORLD));
        if (FMLEnvironment.dist.isClient()) {
            // The player's files are read while the game loads, so they are set once it has read them.
            modEventBus.addListener(FMLClientSetupEvent.class, event -> event.enqueueWork(() -> {
                turnOn(LightingSettings.FILE, LIGHTING);
                turnOn(EffectSettings.FILE, EFFECTS);
                turnOn(AudioSettings.FILE, AUDIO);
            }));
        }
    }

    private static void turnOn(final ConfigFile file, final List<ConfigKey<Boolean>> keys) {
        for (final ConfigKey<Boolean> key : keys) {
            file.set(key, true);
        }
    }
}
