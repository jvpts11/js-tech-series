/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.notebook;

import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.List;

/**
 * The size of an era's charger brick, in sixteenths of a block, as its model is made: where its cord leaves it, what
 * is aimed at to use it, and how large its item stands in a slot all go by it.
 *
 * @param halfWide half its width
 * @param halfLong half its length, from its middle to its front, where the cord leaves, and to its back
 * @param tall     its height
 */
public record ChargerBrick(double halfWide, double halfLong, double tall) {

    /** How far the inlet of the power line stands out of its back. */
    public static final double INLET = 3.0;
    /* Vintage to Exa. */
    private static final List<ChargerBrick> BRICKS = List.of(new ChargerBrick(2.0, 3.0, 2.0),
            new ChargerBrick(1.75, 3.0, 1.75), new ChargerBrick(1.625, 2.75, 1.5), new ChargerBrick(1.5, 2.25, 1.25),
            new ChargerBrick(1.25, 1.25, 2.5), new ChargerBrick(1.25, 1.25, 2.0));

    /** The brick of {@code era}'s charger, the Exa's for one after it. */
    public static ChargerBrick of(final Era era) {
        return BRICKS.get(Math.min(HardwareEra.seriesLevel(era), BRICKS.size() - 1));
    }
}
