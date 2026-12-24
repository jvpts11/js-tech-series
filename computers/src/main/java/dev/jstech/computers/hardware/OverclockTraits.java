/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.hardware;

import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.Set;
import java.util.regex.Pattern;
import org.jetbrains.annotations.ApiStatus;

/**
 * What a processor's model says of how far it can be pushed (computers/docs/design/temperature.md, "Overclocking"), as
 * the real ones say it by their names: from the Standard on, Integra locks every processor whose number does not end in
 * a K or an X, and leaves the last Pentix G open for its fans; Velocion locks none; and the chips of the houses that
 * build whole machines are theirs alone to set. Before the Standard the bus itself is turned up, which nothing locks.
 */
@ApiStatus.Experimental
public final class OverclockTraits {

    private static final Pattern OPEN = Pattern.compile("cpu_integra_.*\\d(k|ks|kx|x|xe)(_.*)?");
    private static final Set<String> OPEN_BY_NAME = Set.of("cpu_integra_pentix_g3258");
    private static final Set<String> BOTTOM = Set.of("celer", "duro", "semper", "processor_300");
    private static final String INTEGRA = "cpu_integra_";
    private static final String[] HOUSES = {"cpu_sun_", "cpu_prophet_", "cpu_quince_", "cpu_integra_itanic",
        "cpu_motoroller_", "cpu_imb_"};

    private OverclockTraits() {
    }

    /** Whether the processor {@code id}, {@code cpu}, has its clock open to be set as high as it holds. */
    public static boolean unlocked(final String id, final CpuSpec cpu) {
        for (final String house : HOUSES) {
            if (id.startsWith(house)) {
                return false;
            }
        }
        return !id.startsWith(INTEGRA) || cpu.era().isAtMost(HardwareEra.TRANSITION) || OPEN_BY_NAME.contains(id)
                || OPEN.matcher(id).matches();
    }

    /** Whether the processor {@code id} is one of the bottom of its maker's line, the same die sold slow. */
    public static boolean cheapest(final String id) {
        return BOTTOM.stream().anyMatch(id::contains);
    }
}
