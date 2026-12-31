/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.catalogue;

import static dev.jstech.computers.registry.ComputingContent.CONTENT;

import dev.jstech.core.audio.SoundKey;
import net.minecraft.resources.ResourceLocation;

/**
 * What a delivery rocket is heard doing (computers/docs/design/survival.md). Each is one of the game's own recordings
 * under a name of its own, so its subtitle says what it is here.
 */
final class RocketSounds {

    static final SoundKey FALLS = CONTENT.sound("delivery_rocket/falls").range(96)
            .file(game("fireworks/launch1")).subtitle("Something falls from the sky").register();
    static final SoundKey LIGHTS = CONTENT.sound("delivery_rocket/lights").range(128)
            .file(game("fireworks/largeblast_far1")).subtitle("Rocket engine lights").register();
    static final SoundKey BURNS = CONTENT.sound("delivery_rocket/burns").range(48)
            .file(game("mob/ghast/fireball4")).subtitle("Rocket engine roars").register();
    static final SoundKey LANDS = CONTENT.sound("delivery_rocket/lands").range(32)
            .file(game("random/anvil_land")).subtitle("Rocket lands").register();
    static final SoundKey OPENS = CONTENT.sound("delivery_rocket/opens")
            .file(game("block/iron_door/open1")).file(game("block/iron_door/open2"))
            .file(game("block/iron_door/open3")).file(game("block/iron_door/open4"))
            .subtitle("Rocket doors open").register();
    static final SoundKey SHUTS = CONTENT.sound("delivery_rocket/shuts")
            .file(game("block/iron_door/close1")).file(game("block/iron_door/close2"))
            .file(game("block/iron_door/close3")).file(game("block/iron_door/close4"))
            .subtitle("Rocket doors shut").register();
    static final SoundKey TRAY = CONTENT.sound("delivery_rocket/tray")
            .file(game("tile/piston/out")).subtitle("Rocket tray slides").register();
    static final SoundKey LIFTS = CONTENT.sound("delivery_rocket/lifts").range(64)
            .file(game("fireworks/launch1")).subtitle("Rocket lifts off").register();

    private RocketSounds() {
    }

    static void init() {
        // Referencing the class runs the declarations above.
    }

    /* One of the game's own recordings, by its file. */
    private static ResourceLocation game(final String file) {
        return ResourceLocation.withDefaultNamespace(file);
    }
}
