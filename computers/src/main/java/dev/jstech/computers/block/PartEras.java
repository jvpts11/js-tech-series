/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.block;

import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * The era a part of a Mainframe or of a rack cabinet keeps in its state, stamped by the origin as it raises the part:
 * the parts are one shared block, and the age of the whole is what sets the cables the part takes. It is the era's
 * place among the series' seven, from the Vintage (0) to the Exa (5), the eras these machines exist in: they are the
 * series' own, so no era an add-on brings moves the number a world has saved.
 *
 * <p>The era a machine is is not the era it is drawn as: the Exa wears the Advanced's looks until it has its own, but
 * takes the Exa's cables all the same. A block whose state only picks its looks keeps the {@link #drawnProperty}.
 */
public final class PartEras {

    /** The value of the latest era a machine's part can keep, the Exa's. */
    public static final int LAST = HardwareEra.seriesIndex(HardwareEra.EXA);
    /** The value of the latest era a block is drawn as, the Advanced's, whose looks the eras after it wear. */
    public static final int LAST_DRAWN = HardwareEra.seriesIndex(HardwareEra.ADVANCED);

    private PartEras() {
    }

    /** The era property of a machine's part block. */
    public static IntegerProperty property() {
        return IntegerProperty.create("era", 0, LAST);
    }

    /** The era property of a block that only picks its looks by it. */
    public static IntegerProperty drawnProperty() {
        return IntegerProperty.create("era", 0, LAST_DRAWN);
    }

    /** The value a part of a machine of {@code era} keeps: its own era's, an add-on's the series' era before it. */
    public static int valueFor(final Era era) {
        return Math.min(HardwareEra.seriesLevel(era), LAST);
    }

    /** The value a block drawn as {@code era} keeps: an era after the Advanced is drawn as the Advanced. */
    public static int drawnValueFor(final Era era) {
        return HardwareEra.seriesIndex(HardwareEra.withParts(era));
    }

    /** The era a part's {@code value} names. */
    public static Era eraOf(final int value) {
        return HardwareEra.ofSeriesIndex(value);
    }
}
