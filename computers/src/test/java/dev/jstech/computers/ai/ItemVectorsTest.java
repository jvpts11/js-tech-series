/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ItemVectorsTest {

    private static final String DIAMOND = "minecraft:diamond";
    private static final String STICK = "minecraft:stick";
    private static final String TOOLS = "c:tools";
    private static final ItemVectors.Facts PICKAXE = new ItemVectors.Facts(Set.of(DIAMOND, STICK), Set.of(TOOLS),
            "AAA_.B._.B.", Set.of("minecraft:netherite_pickaxe"));
    private static final ItemVectors.Facts AXE = new ItemVectors.Facts(Set.of(DIAMOND, STICK), Set.of(TOOLS),
            "AA._AB._.B.", Set.of());
    private static final ItemVectors.Facts IRON = new ItemVectors.Facts(Set.of("minecraft:iron_ingot", STICK),
            Set.of(TOOLS), "AAA_.B._.B.", Set.of());
    private static final ItemVectors.Facts CAKE = new ItemVectors.Facts(Set.of("minecraft:milk_bucket",
            "minecraft:sugar"), Set.of(), "AAA_BCB_DDD", Set.of());

    @Test
    void vector_isOfUnitLength() {
        final float[] vector = ItemVectors.vector("minecraft:diamond_pickaxe", PICKAXE);
        double length = 0.0;
        for (final float value : vector) {
            length += value * value;
        }
        assertEquals(ItemVectors.DIMENSIONS, vector.length);
        assertEquals(1.0, length, 1e-4);
    }

    @Test
    void vector_isTheSameEveryTime() {
        assertArrayEquals(ItemVectors.vector("minecraft:diamond_axe", AXE),
                ItemVectors.vector("minecraft:diamond_axe", AXE));
    }

    @Test
    void vector_pointsItemsMadeAlikeCloser() {
        final float[] pickaxe = ItemVectors.vector("minecraft:diamond_pickaxe", PICKAXE);
        final double axe = dot(pickaxe, ItemVectors.vector("minecraft:diamond_axe", AXE));
        final double cake = dot(pickaxe, ItemVectors.vector("minecraft:cake", CAKE));
        assertTrue(axe > cake, "a diamond axe is nearer a diamond pickaxe than a cake: " + axe + " vs " + cake);
    }

    @Test
    void alike_namesSharedIngredientsAndTags() {
        assertEquals(List.of("diamond", "stick", "tools"),
                ItemVectors.alike("minecraft:diamond_axe", AXE, "minecraft:diamond_pickaxe", PICKAXE));
    }

    @Test
    void alike_namesTheSameShape() {
        assertEquals(List.of("stick", ItemVectors.ITS_SHAPE, "tools"),
                ItemVectors.alike("minecraft:iron_pickaxe", IRON, "minecraft:diamond_pickaxe", PICKAXE));
    }

    @Test
    void alike_saysOneMadeOfTheOther() {
        final ItemVectors.Facts netherite = new ItemVectors.Facts(Set.of("minecraft:diamond_pickaxe"), Set.of(), "",
                Set.of());
        assertEquals(List.of(ItemVectors.MADE_FROM),
                ItemVectors.alike("minecraft:netherite_pickaxe", netherite, "minecraft:diamond_pickaxe", PICKAXE));
        assertEquals(List.of(ItemVectors.ITS_INGREDIENT),
                ItemVectors.alike(DIAMOND, ItemVectors.Facts.NONE, "minecraft:diamond_pickaxe", PICKAXE));
    }

    private static double dot(final float[] a, final float[] b) {
        double sum = 0.0;
        for (int i = 0; i < a.length; i++) {
            sum += a[i] * b[i];
        }
        return sum;
    }
}
