/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.integration.akashictome;

import dev.jstech.core.guide.ManualItem;
import net.minecraft.world.item.Item;

/*
 * Makes the marked manuals. A class of its own, reached only once Akashic Tome is known to be installed: checking what
 * it makes loads Akashic Tome's marker, which is not there without the mod.
 */
final class AkashicManuals {

    private AkashicManuals() {
    }

    static ManualItem make(final Item.Properties properties, final String manual) {
        return new AkashicManualItem(properties, manual);
    }
}
