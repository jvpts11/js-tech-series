/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.integration.curios;

import dev.jstech.core.optional.OptionalMod;
import dev.jstech.core.worn.WornItems;

/**
 * Soft integration with Curios: when the mod is present, what a player wears in its slots counts as worn for every
 * mod that asks {@link WornItems}. Nothing here touches a Curios class unless {@link #isLoaded()} is true. When
 * Accessories is installed as well, it is the one asked: it carries the Curios slots too, and asking both would count
 * each thing twice.
 */
public final class CuriosIntegration {

    public static final String MOD_ID = "curios";
    /** Curios, behind its guard. */
    public static final OptionalMod MOD = OptionalMod.of(MOD_ID);

    private CuriosIntegration() {
    }

    public static boolean isLoaded() {
        return MOD.isLoaded();
    }

    /**
     * Hands the Core Curios as a source of worn things; a no-op when Curios is absent, or when Accessories, which
     * carries Curios' slots, started: {@code accessories} says whether its source was handed over.
     */
    public static void bootstrap(final boolean accessories) {
        if (!accessories) {
            MOD.ifLoaded(() -> CuriosIntegration::useCurios);
        }
    }

    /**
     * On a player's game, has the armour drawn with a model of the Core's drawn in Curios' slots as in its own; a
     * no-op when Curios is absent. Asked once the items are registered and say how they are drawn.
     */
    public static void drawArmour() {
        MOD.ifLoaded(() -> CuriosArmour::start);
    }

    // Kept in its own method so the source class (and the Curios API behind it) is only loaded here.
    private static void useCurios() {
        WornItems.addSource(new CuriosWornSource());
    }
}
