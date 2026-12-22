/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable.app;

import java.nio.charset.StandardCharsets;
import net.minecraft.nbt.CompoundTag;

/** Texts longer than a save writes as text, which holds no more than sixty-five thousand bytes of one: as bytes. */
final class LongTexts {

    private LongTexts() {
    }

    static void put(final CompoundTag tag, final String key, final String text) {
        tag.putByteArray(key, text.getBytes(StandardCharsets.UTF_8));
    }

    static String get(final CompoundTag tag, final String key) {
        return new String(tag.getByteArray(key), StandardCharsets.UTF_8);
    }
}
