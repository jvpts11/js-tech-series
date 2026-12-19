/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class OperationPlacesTest {

    private static final String HERE = "this computer";

    @Test
    void of_aSelectComesFromItsTableToThisComputer() {
        assertEquals("shop.ores -> this computer", OperationPlaces.of("SELECT 8 iron_ore FROM shop.ores", HERE));
        assertEquals("master.items -> this computer", OperationPlaces.of("SELECT 64 diamond", HERE));
    }

    @Test
    void of_aMoveGoesFromOneTableToAnother() {
        assertEquals("items -> shop.ores", OperationPlaces.of("MOVE 64 iron_ore FROM items TO shop.ores", HERE));
        assertEquals("shop -> master.items", OperationPlaces.of("MOVE * FROM shop TO master.items;", HERE));
    }

    @Test
    void of_anInsertGoesIntoItsTable() {
        assertEquals(" -> shop.ores", OperationPlaces.of("INSERT 64 diamond INTO shop.ores", HERE));
        assertEquals(" -> master.items", OperationPlaces.of("INSERT 64 diamond", HERE));
    }

    @Test
    void of_aCraftOrADeleteNamesWhereItTook() {
        assertEquals("master.items", OperationPlaces.of("CRAFT 64 torch", HERE));
        assertEquals("master.items -> bus-3", OperationPlaces.of("DELETE 512 coal TO bus-3", HERE));
    }

    @Test
    void of_aStatementNamingNoPlaceShowsNone() {
        assertEquals("", OperationPlaces.of("QUERY items", HERE));
        assertEquals("", OperationPlaces.of("  ", HERE));
        assertEquals("", OperationPlaces.of(null, HERE));
    }
}
