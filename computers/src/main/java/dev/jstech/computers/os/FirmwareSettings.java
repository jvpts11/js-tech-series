/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os;

import java.util.Objects;
import net.minecraft.nbt.CompoundTag;

/**
 * What a maker's firmware keeps of a machine besides the order its disks start in: whether it goes on to its system by
 * itself, or stops at its own prompt every time, and on a Quince chip how strictly it starts.
 *
 * @param autoBoot whether the machine starts its system by itself after its self-test
 * @param security how strictly a Quince chip starts; it says nothing on any other machine
 */
public record FirmwareSettings(boolean autoBoot, StartupSecurity security) {

    /** How a machine comes out of its maker's hands. */
    public static final FirmwareSettings NEW = new FirmwareSettings(true, StartupSecurity.FULL);
    /** What a machine of a world from before there was any of this reads as: it goes on starting whatever it did. */
    private static final FirmwareSettings BEFORE = new FirmwareSettings(true, StartupSecurity.NONE);
    private static final String KEY = "FirmwareSettings";
    private static final String AUTO_BOOT = "AutoBoot";
    private static final String SECURITY = "Security";

    public FirmwareSettings {
        Objects.requireNonNull(security, "security");
    }

    public FirmwareSettings withAutoBoot(final boolean on) {
        return new FirmwareSettings(on, security);
    }

    public FirmwareSettings withSecurity(final StartupSecurity set) {
        return new FirmwareSettings(autoBoot, set);
    }

    /** Writes them into a machine's save. */
    public void save(final CompoundTag tag) {
        final CompoundTag own = new CompoundTag();
        own.putBoolean(AUTO_BOOT, autoBoot);
        own.putInt(SECURITY, security.id());
        tag.put(KEY, own);
    }

    /** Reads them back; a save from before them starts anything by itself. */
    public static FirmwareSettings load(final CompoundTag tag) {
        if (!tag.contains(KEY)) {
            return BEFORE;
        }
        final CompoundTag own = tag.getCompound(KEY);
        return new FirmwareSettings(own.getBoolean(AUTO_BOOT), StartupSecurity.byId(own.getInt(SECURITY)));
    }
}
