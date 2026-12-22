/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.testkit.computers;

import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.tests.JsTests;
import java.util.Iterator;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Keeps a machine at full load in a GameTest (computers/docs/design/temperature.md), as programs using all its
 * processors would: every tick it is said to work all it can, so it draws, and heats by, all of its parts' watts. A
 * machine left alone works at rest and draws only its parts' resting share.
 */
@EventBusSubscriber(modid = JsTests.MODID)
public final class TestComputerLoad {

    /* The racks a client test keeps working, each with how many server ticks it has left. */
    private static final Map<ServerRackBlockEntity, Integer> KEPT = new WeakHashMap<>();

    private TestComputerLoad() {
    }

    /**
     * Keeps every server mounted in {@code rack} working all it can for {@code ticks} server ticks, for a client test,
     * which has no GameTest helper to tick it. Called on the server's thread.
     */
    public static void fullFor(final ServerRackBlockEntity rack, final int ticks) {
        KEPT.put(rack, ticks);
    }

    @SubscribeEvent
    public static void onServerTick(final ServerTickEvent.Post event) {
        final Iterator<Map.Entry<ServerRackBlockEntity, Integer>> kept = KEPT.entrySet().iterator();
        while (kept.hasNext()) {
            final Map.Entry<ServerRackBlockEntity, Integer> one = kept.next();
            if (one.getValue() <= 0 || one.getKey().isRemoved()) {
                kept.remove();
                continue;
            }
            working(one.getKey());
            one.setValue(one.getValue() - 1);
        }
    }

    /** Keeps {@code computer} working all it can for the rest of the test. */
    public static void full(final GameTestHelper helper, final AbstractComputerBlockEntity computer) {
        helper.onEachTick(() -> computer.reportLoad(1.0));
    }

    /** Keeps every server mounted in {@code rack} working all it can for the rest of the test. */
    public static void full(final GameTestHelper helper, final ServerRackBlockEntity rack) {
        helper.onEachTick(() -> working(rack));
    }

    /* One tick of every server in {@code rack} working all it can. */
    private static void working(final ServerRackBlockEntity rack) {
        for (int slot = 0; slot < ServerRackBlockEntity.CAPACITY_U; slot++) {
            if (rack.buildIn(slot) != null) {
                rack.reportLoad(slot, 1.0);
            }
        }
    }
}
