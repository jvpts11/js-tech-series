/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.integration.akashictome;

import dev.jstech.core.guide.ManualItem;
import dev.jstech.core.optional.OptionalMod;
import net.minecraft.world.item.Item;

/**
 * Soft integration with Akashic Tome, the book that holds the other books. It takes an item whose id names a book
 * (book, guide, manual and the like) or one marked as a book of a mod; most manuals of the series are named for what
 * they are, a reference or a resource kit, so with Akashic Tome installed every manual is made marked. Nothing here
 * touches an Akashic Tome class unless {@link #isLoaded()} is true.
 */
public final class AkashicTomeIntegration {

    public static final String MOD_ID = "akashictome";
    /** Akashic Tome, behind its guard. */
    public static final OptionalMod MOD = OptionalMod.of(MOD_ID);

    private AkashicTomeIntegration() {
    }

    public static boolean isLoaded() {
        return MOD.isLoaded();
    }

    /** The item of the manual {@code manual}: one Akashic Tome takes when it is installed, a plain one otherwise. */
    public static ManualItem manual(final Item.Properties properties, final String manual) {
        return isLoaded() ? AkashicManuals.make(properties, manual) : new ManualItem(properties, manual);
    }
}
