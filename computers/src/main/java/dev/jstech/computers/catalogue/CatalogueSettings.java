/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.catalogue;

import dev.jstech.computers.config.ComputersServerConfig;
import dev.jstech.core.config.ConfigFile;
import dev.jstech.core.config.ConfigKey;

/**
 * The settings of the software catalogue (computers/docs/design/survival.md): whether it takes orders, what it asks for
 * them, and how long they take to come down.
 */
public final class CatalogueSettings {

    public static final ConfigKey<Boolean> ORDERS = ConfigKey.flag("catalogue.orders", true)
            .comment("Whether the software catalogue takes orders. Off, it can still be read.")
            .named("Orders");
    public static final ConfigKey<Double> PRICES = ConfigKey.number("catalogue.prices", 1.0)
            .range(0.1, 100.0)
            .comment("What the catalogue asks, times this: 2 for twice as dear.")
            .named("Prices");
    public static final ConfigKey<Integer> MINUTES = ConfigKey.whole("catalogue.minutes", 3)
            .range(0, 1_440)
            .comment("How many minutes an order takes to come down.")
            .named("Minutes to deliver");
    private static final String SECTION = "catalogue";
    private static final long TICKS_A_MINUTE = 1_200L;

    private CatalogueSettings() {
    }

    /** The settings added to {@code builder}, their section named. */
    public static ConfigFile.Builder addTo(final ConfigFile.Builder builder) {
        return builder.key(ORDERS).key(PRICES).key(MINUTES)
                .sectionNamed(SECTION, "Software catalogue")
                .sectionComment(SECTION, "The mail-order catalogue of systems and programs, whose orders come down "
                        + "from space.");
    }

    /** Whether it takes orders, as the world's settings say. */
    public static boolean orders() {
        return ComputersServerConfig.FILE.get(ORDERS);
    }

    /** What its prices are multiplied by, as the world's settings say. */
    public static double prices() {
        return ComputersServerConfig.FILE.get(PRICES);
    }

    /** How many minutes an order takes, as the world's settings say. */
    public static int minutes() {
        return ComputersServerConfig.FILE.get(MINUTES);
    }

    /** How many ticks an order takes, as the world's settings say. */
    public static long ticks() {
        return minutes() * TICKS_A_MINUTE;
    }
}
