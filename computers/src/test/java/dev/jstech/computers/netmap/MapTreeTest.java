/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.netmap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class MapTreeTest {

    private static final List<MapTree.Item> NETWORK = List.of(
            new MapTree.Item("mf", "", false, true, 0, 0),
            new MapTree.Item("dc", "mf", true, true, 10, 0),
            new MapTree.Item("srv1", "dc", false, true, 12, 1),
            new MapTree.Item("srv2", "dc", false, true, 12, 2),
            new MapTree.Item("pc", "mf", false, true, -4, 3),
            new MapTree.Item("lost", "nowhere", false, false, 0, 0));

    @Test
    void hierarchy_putsTheRootOnTopAndWhatHangsFromItBelow() {
        final Map<String, double[]> places = MapTree.hierarchy(NETWORK, Set.of("dc"));
        assertEquals(0.0, places.get("mf")[1]);
        assertEquals(MapTree.LEVEL_GAP, places.get("dc")[1]);
        assertEquals(2 * MapTree.LEVEL_GAP, places.get("srv1")[1]);
        // A parent stands over the middle of its children.
        assertEquals((places.get("srv1")[0] + places.get("srv2")[0]) / 2.0, places.get("dc")[0], 1.0E-9);
        // A thing whose parent is not on the Map hangs from the root.
        assertEquals(MapTree.LEVEL_GAP, places.get("lost")[1]);
    }

    @Test
    void hierarchy_hidesWhatAClosedGroupHolds() {
        final Map<String, double[]> places = MapTree.hierarchy(NETWORK, Set.of());
        assertTrue(places.containsKey("dc"));
        assertFalse(places.containsKey("srv1"));
    }

    @Test
    void floorPlan_putsEachThingWhereItStands() {
        final Map<String, double[]> places = MapTree.floorPlan(NETWORK, Set.of("dc"));
        assertEquals(12.0, places.get("srv2")[0]);
        assertEquals(2.0, places.get("srv2")[1]);
        assertEquals(-4.0, places.get("pc")[0]);
    }

    @Test
    void fit_shrinksAWideMapIntoASmallView() {
        final List<double[]> wide = List.of(new double[] {0, 0}, new double[] {500, 0}, new double[] {250, 300});
        final double[] fit = MapTree.fit(wide, 64, 40, 3);
        for (final double[] at : wide) {
            final double x = fit[1] + at[0] * fit[0];
            final double y = fit[2] + at[1] * fit[0];
            assertTrue(x >= 2.9 && x <= 61.1 && y >= 2.9 && y <= 37.1, "off the small view: " + x + "," + y);
        }
    }

    @Test
    void fit_bringsThePlacesInsideTheView() {
        final Map<String, double[]> places = MapTree.floorPlan(NETWORK, Set.of("dc"));
        final double[] fit = MapTree.fit(places.values(), 300, 200, 20);
        for (final double[] at : places.values()) {
            final double x = fit[1] + at[0] * fit[0];
            final double y = fit[2] + at[1] * fit[0];
            assertTrue(x >= 19 && x <= 281 && y >= 0 && y <= 200, "off the view: " + x + "," + y);
        }
    }
}
