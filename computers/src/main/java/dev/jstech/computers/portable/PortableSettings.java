/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;

/**
 * What a portable's settings are set to (computers/docs/design/wireless.md): each {@link MobileSetting} that was ever
 * changed, the apps whose notifications are off, and the order its home's icons were put in. A setting never changed
 * goes by its default, so a device's saved settings are only what its player chose.
 */
public final class PortableSettings {

    private final Map<MobileSetting, Integer> chosen = new EnumMap<>(MobileSetting.class);
    /* The apps told to keep quiet, by name; an app made by a player goes by its package's. */
    private final Set<String> muted = new HashSet<>();
    /* The icons of its home by name, in the order its player put them in; empty for the order they come in. */
    private final List<String> order = new ArrayList<>();

    /** The most apps kept quiet, and icons put in an order, which is more than any device holds. */
    static final int MOST_APPS = 64;

    /** The settings read back from what {@link #written} wrote, as the player's game is told them. */
    public static PortableSettings read(final CompoundTag tag) {
        final PortableSettings out = new PortableSettings();
        out.load(tag);
        return out;
    }

    /** The settings, written. */
    public CompoundTag written() {
        final CompoundTag tag = new CompoundTag();
        save(tag);
        return tag;
    }

    /** What {@code setting} is set to, or its default. */
    public int value(final MobileSetting setting) {
        return chosen.getOrDefault(setting, setting.factory());
    }

    /** Whether the switch {@code setting} is on. */
    public boolean on(final MobileSetting setting) {
        return value(setting) != 0;
    }

    /** Every setting changed from its default, with what it is set to. */
    public Map<MobileSetting, Integer> chosen() {
        return Collections.unmodifiableMap(chosen);
    }

    /** The apps whose notifications are off, by name. */
    public Set<String> muted() {
        return Collections.unmodifiableSet(muted);
    }

    /** Whether the app named {@code app} may notify. */
    public boolean notifies(final String app) {
        return !muted.contains(app);
    }

    /** The icons of its home by name, in the order its player put them in; empty for the order they come in. */
    public List<String> order() {
        return Collections.unmodifiableList(order);
    }

    /** Sets {@code setting} to {@code value}, brought between its ends; false when that is what it was. */
    boolean set(final MobileSetting setting, final long value) {
        final int to = setting.within(value);
        if (to == value(setting)) {
            return false;
        }
        if (to == setting.factory()) {
            chosen.remove(setting);
        } else {
            chosen.put(setting, to);
        }
        return true;
    }

    /** Turns the notifications of the app named {@code app} on, or off; false when they were, or no more are kept. */
    boolean notify(final String app, final boolean on) {
        return on ? muted.remove(app) : muted.size() < MOST_APPS && muted.add(app);
    }

    /** Puts its home's icons in the order {@code names}, each once; false when they were in it. */
    boolean arrange(final Collection<String> names) {
        final List<String> to = new LinkedHashSet<>(names).stream().filter(name -> !name.isBlank()
                && name.length() <= PortableAlert.MOST_APP).limit(MOST_APPS).toList();
        if (to.equals(order)) {
            return false;
        }
        order.clear();
        order.addAll(to);
        return true;
    }

    /** Forgets what was chosen for the app named {@code app}, taken off the device. */
    void forget(final String app) {
        muted.remove(app);
        order.remove(app);
    }

    /** Puts everything back as it came. */
    void reset() {
        chosen.clear();
        muted.clear();
        order.clear();
    }

    void load(final CompoundTag tag) {
        reset();
        final CompoundTag values = tag.getCompound("Values");
        for (final String name : values.getAllKeys()) {
            final MobileSetting setting = MobileSetting.byName(name);
            if (setting != null) {
                set(setting, values.getInt(name));
            }
        }
        for (final Tag app : tag.getList("Muted", Tag.TAG_STRING)) {
            notify(app.getAsString(), false);
        }
        arrange(tag.getList("Order", Tag.TAG_STRING).stream().map(Tag::getAsString).toList());
    }

    void save(final CompoundTag tag) {
        final CompoundTag values = new CompoundTag();
        chosen.forEach((setting, value) -> values.putInt(setting.serializedName(), value));
        tag.put("Values", values);
        tag.put("Muted", names(muted));
        tag.put("Order", names(order));
    }

    /** A list of names as it is saved. */
    static ListTag names(final Collection<String> names) {
        final ListTag list = new ListTag();
        names.forEach(name -> list.add(StringTag.valueOf(name)));
        return list;
    }
}
