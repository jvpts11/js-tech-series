/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program;

import java.util.List;

/**
 * What a Logistics Uplink's window shows under SOFTWARE: the address a program reaches it by, and the lines that do
 * what the window does, written the two ways software writes them: IQL statements and Sigma calls. Pure, so it is
 * tested without the game.
 */
public final class UplinkScript {

    /* The item the lines order while the window has none to show: an iron ingot, by its id. */
    private static final String SOME_ITEM = "minecraft:iron_ingot";
    /* How many the lines order. */
    private static final int ORDERED = 64;

    private UplinkScript() {
    }

    /** The address a program reaches the uplink by: {@code uplink://Depot uplink}. */
    public static String address(final String name) {
        return "uplink://" + name;
    }

    /**
     * The IQL lines: Create's stock of {@code item} read, an order of it through this uplink, and its keep set; an
     * empty {@code item} stands for an iron ingot.
     */
    public static List<String> iql(final String name, final String item, final long keep) {
        final String shown = quoted(item.isEmpty() ? SOME_ITEM : item);
        return List.of("QUERY create_stock WHERE item = " + shown,
                "ORDER " + ORDERED + " " + shown + " FROM CREATE VIA " + quoted(name),
                "SET UPLINK " + quoted(name) + " KEEP " + keep);
    }

    /** The Sigma calls: an order of {@code item} through this uplink, and its keep set. */
    public static List<String> sigma(final String name, final String item, final long keep) {
        final String shown = text(item.isEmpty() ? SOME_ITEM : item);
        return List.of("uplink(" + text(name) + ").Order(" + shown + ", " + ORDERED + ");",
                "uplink(" + text(name) + ").Keep(" + keep + ");");
    }

    /* A name in IQL's single quotes, a quote in it doubled. */
    private static String quoted(final String name) {
        return "'" + name.replace("'", "''") + "'";
    }

    /* A string in Sigma's double quotes, a quote or a backslash in it escaped. */
    private static String text(final String value) {
        return "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }
}
