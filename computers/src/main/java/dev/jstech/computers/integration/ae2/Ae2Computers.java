/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration.ae2;

import dev.jstech.computers.integration.IBridgeAdapter;
import dev.jstech.computers.integration.NetworkBridgeBlockEntity;
import dev.jstech.core.optional.OptionalMod;
import net.neoforged.bus.api.IEventBus;
import org.jetbrains.annotations.Nullable;

/**
 * J's Computers with Applied Energistics 2 (computers/docs/AE2_AND_REFINED_STORAGE.md), behind its guard: the ME
 * Computational Interface joins an ME network to ours, each able to take, store and have made what the other holds
 * and makes. Without AE2 the interface is registered all the same, so worlds and servers agree, and does nothing.
 */
public final class Ae2Computers {

    /** Applied Energistics 2. */
    public static final OptionalMod MOD = OptionalMod.of("ae2");

    private static volatile boolean on;

    private Ae2Computers() {
    }

    /** Whether J's Computers works with AE2: AE2 is installed. */
    public static boolean on() {
        return on;
    }

    /** Starts the work with AE2 from the mod's constructor; a no-op without AE2. */
    public static void bootstrap(final IEventBus modBus) {
        if (MOD.isLoaded()) {
            on = MOD.ifLoaded(() -> () -> Ae2Hooks.start(modBus));
        }
    }

    /** The side of an ME Computational Interface that names AE2's classes; null without AE2. */
    public static @Nullable IBridgeAdapter adapter(final NetworkBridgeBlockEntity bridge) {
        return on ? Ae2Hooks.adapter(bridge) : null;
    }
}
