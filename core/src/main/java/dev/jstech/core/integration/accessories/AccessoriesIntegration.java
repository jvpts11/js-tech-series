/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.integration.accessories;

import dev.jstech.core.optional.OptionalMod;
import dev.jstech.core.worn.WornItems;

/**
 * Soft integration with Accessories: when the mod is present, what a player wears in its slots counts as worn for
 * every mod that asks {@link WornItems}, and so do the Curios slots it carries. Nothing here touches an Accessories
 * class unless {@link #isLoaded()} is true.
 */
public final class AccessoriesIntegration {

    public static final String MOD_ID = "accessories";
    /** Accessories, behind its guard. */
    public static final OptionalMod MOD = OptionalMod.of(MOD_ID);

    private AccessoriesIntegration() {
    }

    public static boolean isLoaded() {
        return MOD.isLoaded();
    }

    /**
     * Hands the Core Accessories as a source of worn things; a no-op when Accessories is absent.
     *
     * @return whether its source was handed over: false when it is absent or its adapter did not start
     */
    public static boolean bootstrap() {
        return MOD.ifLoaded(() -> AccessoriesIntegration::useAccessories);
    }

    /**
     * On a player's game, has the armour drawn with a model of the Core's drawn in Accessories' slots as in its own;
     * a no-op when Accessories is absent. Asked once the items are registered and say how they are drawn.
     */
    public static void drawArmour() {
        MOD.ifLoaded(() -> AccessoriesArmour::start);
    }

    // Kept in its own method so the source class (and the Accessories API behind it) is only loaded here.
    private static void useAccessories() {
        WornItems.addSource(new AccessoriesWornSource());
    }
}
