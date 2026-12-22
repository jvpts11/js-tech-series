/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.souk;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import dev.jstech.computers.storage.StorageKey;
import java.util.Optional;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.RegistryOps;

/**
 * The items of an OpenSouk listing as the site keeps them: the whole item, its components too (an enchanted book, a
 * mended Elytra), written as text so a listing outlives the world's restarts.
 */
public final class SoukItems {

    private SoukItems() {
    }

    /** {@code key} as the site writes it. */
    public static String encode(final StorageKey key, final HolderLookup.Provider registries) {
        return StorageKey.CODEC.encodeStart(RegistryOps.create(JsonOps.INSTANCE, registries), key).result()
                .map(JsonElement::toString).orElse(key.id());
    }

    /** The item the site wrote as {@code text}, or none when it names nothing known any more. */
    public static Optional<StorageKey> decode(final String text, final HolderLookup.Provider registries) {
        if (text.isBlank()) {
            return Optional.empty();
        }
        if (!text.startsWith("{") && !text.startsWith("\"")) {
            return Optional.ofNullable(StorageKey.byId(text));
        }
        try {
            return StorageKey.CODEC.parse(RegistryOps.create(JsonOps.INSTANCE, registries),
                    JsonParser.parseString(text)).result();
        } catch (final RuntimeException unreadable) {
            return Optional.empty();
        }
    }
}
