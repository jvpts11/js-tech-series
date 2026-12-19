/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.jstechseries.peripheral;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.OptionalLong;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.ApiStatus;

/**
 * Who walks each kind of peripheral cable: the mod that lays the cable's computers says how its cables reach an owner,
 * and a block of the Core that takes the cable (the Structure Projector) links through whatever was said, never
 * importing that mod. With nobody registered for a kind, a peripheral of that kind finds no owner and works alone.
 */
@ApiStatus.Experimental
public final class PeripheralWorlds {

    private static final Map<PeripheralCableType, PeripheralLink.ILinkWorld> WORLDS =
            new EnumMap<>(PeripheralCableType.class);

    private PeripheralWorlds() {
    }

    /** Says who walks cables of {@code type}, once, as the mod sets up. */
    public static synchronized void register(final PeripheralCableType type, final PeripheralLink.ILinkWorld world) {
        WORLDS.put(Objects.requireNonNull(type, "type"), Objects.requireNonNull(world, "world"));
    }

    /**
     * The walker of cables of {@code type}, asked each time it is used, so a block made before the mod registered
     * links all the same; one that finds no owner while nobody is registered.
     */
    public static PeripheralLink.ILinkWorld of(final PeripheralCableType type) {
        return new PeripheralLink.ILinkWorld() {
            @Override
            public OptionalLong discoverOwner(final ServerLevel level, final long endpoint) {
                final PeripheralLink.ILinkWorld world = registered(type);
                return world == null ? OptionalLong.empty() : world.discoverOwner(level, endpoint);
            }

            @Override
            public PeripheralLinkValidator validator(final ServerLevel level) {
                final PeripheralLink.ILinkWorld world = registered(type);
                if (world == null) {
                    // Reached only through an owner found, which nobody registered can find.
                    throw new IllegalStateException("No mod walks the " + type + " peripheral cable");
                }
                return world.validator(level);
            }
        };
    }

    private static synchronized PeripheralLink.ILinkWorld registered(final PeripheralCableType type) {
        return WORLDS.get(type);
    }
}
