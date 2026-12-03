/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration.refined;

import dev.jstech.computers.integration.IBridgeAdapter;
import dev.jstech.computers.integration.NetworkBridgeBlockEntity;
import dev.jstech.core.optional.OptionalMod;
import net.neoforged.bus.api.IEventBus;
import org.jetbrains.annotations.Nullable;

/**
 * J's Computers with Refined Storage (computers/docs/AE2_AND_REFINED_STORAGE.md), behind its guard:
 * the Refined Computational Interface joins a Refined Storage network to ours, each able to take, store and have made
 * what the other holds and makes. Without Refined Storage the interface is registered all the same, so worlds and
 * servers agree, and does nothing.
 */
public final class RefinedComputers {

    /** Refined Storage. */
    public static final OptionalMod MOD = OptionalMod.of("refinedstorage");

    private static volatile boolean on;

    private RefinedComputers() {
    }

    /** Whether J's Computers works with Refined Storage: it is installed. */
    public static boolean on() {
        return on;
    }

    /** Starts the work with Refined Storage from the mod's constructor; a no-op without it. */
    public static void bootstrap(final IEventBus modBus) {
        if (MOD.isLoaded()) {
            on = MOD.ifLoaded(() -> () -> RefinedHooks.start(modBus));
        }
    }

    /** The side of a Refined Computational Interface that names Refined Storage's classes; null without it. */
    public static @Nullable IBridgeAdapter adapter(final NetworkBridgeBlockEntity bridge) {
        return on ? RefinedHooks.adapter(bridge) : null;
    }
}
