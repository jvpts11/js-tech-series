/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.menu;

import java.util.function.BooleanSupplier;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

/**
 * A supply beside the first on the assembly screen of a machine that takes more than one, a Mining Computer
 * (computers/docs/design/teracoin.md) or a Subframe, shown on the board's face: it takes what the first takes.
 */
final class SupplySlot extends SlotItemHandler {

    private final BooleanSupplier shown;

    SupplySlot(final IItemHandler supplies, final int index, final int x, final int y, final BooleanSupplier shown) {
        super(supplies, index, x, y);
        this.shown = shown;
    }

    @Override
    public boolean isActive() {
        return shown.getAsBoolean();
    }
}
