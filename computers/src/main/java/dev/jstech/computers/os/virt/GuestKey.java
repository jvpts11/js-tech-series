/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.virt;

import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.Nullable;

/**
 * Which guest of its machine a computer of the network is (computers/docs/design/virtual-machines.md): a virtual
 * machine or a Solarix zone, by its number among its machine's guests or zones.
 *
 * @param zone   whether it is a Solarix zone rather than a virtual machine
 * @param number its number among its machine's guests, or among its zones
 */
public record GuestKey(boolean zone, int number) {

    private static final String ZONE = "Zone";
    private static final String NUMBER = "Number";

    /** The virtual machine numbered {@code number}. */
    public static GuestKey vm(final int number) {
        return new GuestKey(false, number);
    }

    /** The zone numbered {@code number}. */
    public static GuestKey zone(final int number) {
        return new GuestKey(true, number);
    }

    /** This key written into a tag. */
    public CompoundTag save() {
        final CompoundTag tag = new CompoundTag();
        tag.putBoolean(ZONE, zone);
        tag.putInt(NUMBER, number);
        return tag;
    }

    /** A key read back from {@code tag}, null when it holds none. */
    @Nullable
    public static GuestKey load(@Nullable final CompoundTag tag) {
        return tag == null || !tag.contains(NUMBER) ? null : new GuestKey(tag.getBoolean(ZONE), tag.getInt(NUMBER));
    }
}
