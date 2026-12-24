/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.shop;

import dev.jstech.computers.blockentity.CryptoShopTerminalBlockEntity;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.uuid.NetworkUuid;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * Where each network's Crypto Shop Terminals stand, in one level, so Shop Manager and OpenSouk find them by name
 * without walking the network's cables: each says so every second, and one that stops (broken, its chunk gone) drops
 * out. Nothing of it is saved: the terminals keep their own names.
 */
public final class ShopTerminals {

    private static final Map<ServerLevel, ShopTerminals> BY_LEVEL = new WeakHashMap<>();
    /* How long a terminal stands without saying so again, in ticks. */
    private static final long STANDS_FOR = 40L;

    private final Map<Long, Said> said = new LinkedHashMap<>();
    /* Held weakly: this is kept under the level itself, which would never be let go once it closed. */
    private final WeakReference<ServerLevel> kept;

    private ShopTerminals(final ServerLevel level) {
        this.kept = new WeakReference<>(level);
    }

    /** The terminals of {@code level}. */
    public static ShopTerminals of(final ServerLevel level) {
        return BY_LEVEL.computeIfAbsent(level, ShopTerminals::new);
    }

    /** The names of the terminals on {@code network} in {@code level}, for OpenSouk. */
    public static List<String> names(final ServerLevel level, final NetworkUuid network) {
        final List<String> out = new ArrayList<>();
        for (final CryptoShopTerminalBlockEntity terminal : of(level).on(network)) {
            out.add(terminal.terminalName());
        }
        return out;
    }

    /** The terminal at {@code pos} is on {@code network} at {@code now}. */
    public void publish(final long pos, final NetworkUuid network, final long now) {
        said.put(pos, new Said(network, now));
    }

    /** The terminals on {@code network} now, in the order they first said so. */
    public List<CryptoShopTerminalBlockEntity> on(final NetworkUuid network) {
        final List<CryptoShopTerminalBlockEntity> found = new ArrayList<>();
        final ServerLevel level = kept.get();
        if (level == null) {
            return found;
        }
        final long now = level.getGameTime();
        said.values().removeIf(entry -> entry.at() < now - STANDS_FOR);
        for (final Map.Entry<Long, Said> entry : said.entrySet()) {
            if (entry.getValue().network().equals(network) && Loaded.blockEntity(level, BlockPos.of(entry.getKey()))
                    instanceof CryptoShopTerminalBlockEntity terminal) {
                found.add(terminal);
            }
        }
        return found;
    }

    /** The terminal on {@code network} called {@code name}, whatever the case of its letters, or null. */
    @Nullable
    public CryptoShopTerminalBlockEntity named(final NetworkUuid network, final String name) {
        for (final CryptoShopTerminalBlockEntity terminal : on(network)) {
            if (terminal.terminalName().equalsIgnoreCase(name.trim())) {
                return terminal;
            }
        }
        return null;
    }

    private record Said(NetworkUuid network, long at) {
    }
}
