/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class HomeOrderTest {

    @Test
    void of_putsTheIconsWhereTheyWereLeftAndNewOnesAfterThem() {
        final List<MobileApp> installed = List.of(MobileApp.CLOCK, MobileApp.NOTES);
        assertEquals(List.of("clock", "notes", "doom", HomeOrder.STORE, "settings"),
                HomeOrder.of(installed, List.of("doom"), List.of()), "with nothing kept, the order they are named in");
        assertEquals(List.of("notes", HomeOrder.STORE, "clock", "doom", "settings"),
                HomeOrder.of(installed, List.of("doom"), List.of("notes", HomeOrder.STORE)));
    }

    @Test
    void with_putsAnAppJustInstalledLast() {
        assertEquals(List.of("notes", "store", "doom"), HomeOrder.with(List.of("notes", "store"), "doom"));
        assertEquals(List.of("store", "notes"), HomeOrder.with(List.of("notes", "store"), "notes"));
    }
}
