/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;

/**
 * What spent a portable's battery since it was last full (computers/docs/design/wireless.md), by the app that was on
 * its screen, for the Battery page of its settings; what it spent with its screen closed is its system's own.
 */
public final class PortableUse {

    private final Map<String, Long> spent = new HashMap<>();

    /** The name the system's own share goes by. */
    public static final String SYSTEM = "system";
    /* More apps than any device holds: past them a new one is counted with the system. */
    private static final int MOST_APPS = 64;

    /** What each spent, in hundredths of all that was spent, the one that spent most first; none at nought. */
    public List<Share> shares() {
        final long all = spent.values().stream().mapToLong(Long::longValue).sum();
        final List<Share> out = new ArrayList<>();
        if (all <= 0L) {
            return out;
        }
        spent.forEach((app, one) -> {
            final int percent = (int) Math.round(100.0 * one / all);
            if (percent > 0) {
                out.add(new Share(app, percent));
            }
        });
        out.sort(Comparator.comparingInt(Share::percent).reversed().thenComparing(Share::app));
        return out;
    }

    /** {@code app} spent {@code millijoules} more. */
    void spend(final String app, final long millijoules) {
        if (millijoules > 0L) {
            spent.merge(spent.containsKey(app) || spent.size() < MOST_APPS ? app : SYSTEM, millijoules, Long::sum);
        }
    }

    /** Full again: the counting starts anew. */
    void full() {
        spent.clear();
    }

    /** The app named {@code app} was taken off the device: what it spent is the system's now. */
    void forget(final String app) {
        final Long gone = spent.remove(app);
        if (gone != null) {
            spent.merge(SYSTEM, gone, Long::sum);
        }
    }

    void load(final CompoundTag tag) {
        spent.clear();
        for (final String app : tag.getAllKeys()) {
            spend(app, tag.getLong(app));
        }
    }

    void save(final CompoundTag tag) {
        spent.forEach(tag::putLong);
    }

    /**
     * What one app spent.
     *
     * @param app     its name, {@link #SYSTEM} for the system
     * @param percent its share of all that was spent, in hundredths
     */
    public record Share(String app, int percent) {
    }
}
