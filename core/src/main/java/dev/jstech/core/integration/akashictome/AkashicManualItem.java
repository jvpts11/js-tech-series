/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.integration.akashictome;

import dev.jstech.core.guide.ManualItem;
import vazkii.akashictome.IModdedBook;

/* A manual marked as a book of a mod, which Akashic Tome takes whatever its id says. */
final class AkashicManualItem extends ManualItem implements IModdedBook {

    AkashicManualItem(final Properties properties, final String manual) {
        super(properties, manual);
    }
}
