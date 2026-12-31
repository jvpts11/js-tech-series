/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.light;

import dev.jstech.core.config.ConfigFile;
import dev.jstech.core.config.ConfigKey;
import dev.jstech.core.config.ConfigSide;
import dev.jstech.core.config.ConfigTree;
import dev.jstech.core.config.format.ConfigFormats;
import java.util.List;
import java.util.Map;

/**
 * How light looks on this player's game: one switch for all of the Core's light and, with it on, whether lamps light
 * the world in their colours, whether what is held and what burns light the way, how strong the glow of bright things
 * is, and how far all of it reaches. Read on the player's own game only; nothing of it changes the world.
 */
public final class LightingSettings {

    private static final String SECTION = "lighting";
    private static final double MOST_BLOOM = 2.0;
    private static final int LEAST_REACH = 16;
    private static final int MOST_REACH = 128;
    private static final int DEFAULT_REACH = 48;

    /** Whether the Core's light is drawn at all: off, the game's own light is left as it is and nothing is worked out. */
    public static final ConfigKey<Boolean> ENABLED = ConfigKey.flag(SECTION + ".enabled", false)
            .comment("Whether light is drawn as the Core draws it: lamps light in their colours and in a circle, what "
                    + "shines glows, and a torch held lights the way. Off, the game's own light is left as it is and "
                    + "none of this costs anything. The light that counts in the game stays the same either way.")
            .named("The Core's light");
    /** Whether lamps light the world in their colours. */
    public static final ConfigKey<Boolean> COLOURED = ConfigKey.flag(SECTION + ".coloured", true)
            .comment("Whether light of a colour lights the world in it: a red alarm lamp turns its room red.")
            .named("Coloured light");
    /** Whether what is held, what burns and what glows lights the way. */
    public static final ConfigKey<Boolean> DYNAMIC = ConfigKey.flag(SECTION + ".dynamic", true)
            .comment("Whether a torch held, a mob on fire or a glowing creature lights the way as it moves. It is "
                    + "drawn on this game only, and changes nothing of the world.")
            .named("Dynamic light");
    /** How strong the glow of bright things is. */
    public static final ConfigKey<Double> BLOOM = ConfigKey.number(SECTION + ".bloom", 1.0).range(0.0, MOST_BLOOM)
            .comment("How strong the glow of bright lamps and glowing parts and the shaft of a spotlight are: 0 for "
                    + "none, 1 as made, 2 twice.")
            .named("Glow");
    /** How far coloured light, dynamic light and glow are drawn. */
    public static final ConfigKey<Integer> REACH = ConfigKey.whole(SECTION + ".reach", DEFAULT_REACH)
            .range(LEAST_REACH, MOST_REACH)
            .comment("How far from the player coloured light, dynamic light and glow are drawn, in blocks.")
            .named("Reach of light").unit("blocks");
    /** The player's file. */
    public static final ConfigFile FILE = ConfigFile.builder("jstech-lighting", ConfigSide.CLIENT, ConfigFormats.TOML)
            .version(3)
            // Layout 1 had both lights on by default, so a file of it has them on with nobody having chosen it.
            .upgrade(1, values -> List.of(COLOURED, DYNAMIC).forEach(key -> put(values, key, false)))
            // Layout 2 had no switch for all of it: one that had either light on keeps what it had, and one with
            // both off has the switch off and both ready behind it.
            .upgrade(2, LightingSettings::oneSwitch)
            .comment("How light looks on this game.")
            .sectionComment(SECTION, "The Core's light: coloured and dynamic light, glow and how far they reach.")
            .sectionNamed(SECTION, "Lighting")
            .key(ENABLED, value -> enabled = value)
            .key(COLOURED, value -> coloured = value)
            .key(DYNAMIC, value -> dynamic = value)
            .key(BLOOM, value -> bloom = value)
            .key(REACH, value -> reach = value)
            .build();

    private static volatile boolean enabled;
    private static volatile boolean coloured = true;
    private static volatile boolean dynamic = true;
    private static volatile double bloom = 1.0;
    private static volatile int reach = DEFAULT_REACH;

    private LightingSettings() {
    }

    /** Whether any of the Core's light is drawn. */
    public static boolean enabled() {
        return enabled;
    }

    /** Whether lamps light the world in their colours. */
    public static boolean coloured() {
        return enabled && coloured;
    }

    /** Whether dynamic light is on. */
    public static boolean dynamic() {
        return enabled && dynamic;
    }

    /** How strong the glow is, 0 for none: there is none with the Core's light off. */
    public static double bloom() {
        return enabled ? bloom : 0.0;
    }

    /** How far light is drawn, in blocks. */
    public static int reach() {
        return reach;
    }

    private static void oneSwitch(final Map<String, Object> values) {
        final boolean had = on(values, COLOURED) || on(values, DYNAMIC);
        put(values, ENABLED, had);
        if (!had) {
            put(values, COLOURED, true);
            put(values, DYNAMIC, true);
        }
    }

    private static boolean on(final Map<String, Object> values, final ConfigKey<Boolean> key) {
        return Boolean.TRUE.equals(ConfigTree.get(values, ConfigTree.path(key.dottedPath())));
    }

    private static void put(final Map<String, Object> values, final ConfigKey<Boolean> key, final boolean value) {
        ConfigTree.put(values, ConfigTree.path(key.dottedPath()), value);
    }
}
