/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.operation.payload.portable.PortableSettingsPayload;
import dev.jstech.computers.portable.MobileLock;
import dev.jstech.computers.portable.MobileSetting;
import dev.jstech.computers.portable.PortableSettings;
import dev.jstech.computers.portable.PortableSystem;
import dev.jstech.computers.portable.PortableTimes;
import dev.jstech.computers.portable.PortableUse;
import java.util.List;
import java.util.Optional;
import net.minecraft.nbt.CompoundTag;

/**
 * How one portable is set up, as the player's game was last told it: its settings, its Clock, what its lock asks for
 * and how the last tries went, whose it is, and what spent its battery.
 *
 * @param settings its settings
 * @param times    its Clock's alarms, timer and stopwatch
 * @param guard    what its lock asks for, and how the last tries went
 * @param owner    the name of whose it is, empty when it is not known
 * @param mine     whether it is this player's own
 * @param use      what spent its battery since it was last full, the one that spent most first
 * @param keeps    what keeps it from being erased, if anything does
 */
public record MobileSetup(PortableSettings settings, PortableTimes times, PortableSettingsPayload.Guard guard,
                          String owner, boolean mine, List<PortableUse.Share> use,
                          Optional<PortableSystem.Keeps> keeps) {

    /** A device nothing is known of: as it comes from its maker. */
    public static final MobileSetup AS_IT_COMES = new MobileSetup(PortableSettings.read(new CompoundTag()),
            PortableTimes.read(new CompoundTag()), new PortableSettingsPayload.Guard(MobileLock.NONE, 0, 0L, 0), "",
            true, List.of(), Optional.empty());

    /** What {@code told} says. */
    public static MobileSetup of(final PortableSettingsPayload told) {
        return new MobileSetup(PortableSettings.read(told.settings()), PortableTimes.read(told.times()), told.guard(),
                told.owner(), told.mine(), told.use(), told.keeps());
    }

    /** What its lock asks for. */
    public MobileLock lock() {
        return guard.kind();
    }

    /** Whether the switch {@code setting} is on. */
    public boolean on(final MobileSetting setting) {
        return settings.on(setting);
    }

    /** What {@code setting} is set to. */
    public int value(final MobileSetting setting) {
        return settings.value(setting);
    }

    /** How its settings have its system drawn. */
    public MobileStyle style() {
        return MobileStyle.of(settings);
    }
}
