/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable;

import dev.jstech.computers.portable.store.AppDownloads;
import dev.jstech.computers.portable.store.StoreListing;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

/**
 * What a portable keeps of its store (computers/docs/design/wireless.md): the apps on their way to it, the version of
 * each of the systems' own on it, and which of its apps are on its memory card, where it has one.
 */
public final class PortableStoreKept {

    private final AppDownloads downloads = new AppDownloads();
    private final Map<MobileApp, String> versions = new EnumMap<>(MobileApp.class);
    private final Set<String> onCard = new LinkedHashSet<>();

    /** The apps on their way to it. */
    public AppDownloads downloads() {
        return downloads;
    }

    /** The version of {@code app} on it, or empty for one it never said, which is the first. */
    public String version(final MobileApp app) {
        return versions.getOrDefault(app, "");
    }

    /** The versions of the systems' own apps on it, those it knows. */
    public Map<MobileApp, String> versions() {
        return Collections.unmodifiableMap(versions);
    }

    /** Whether the app {@code id} is on the memory card, or goes there once it is here. */
    public boolean onCard(final String id) {
        return onCard.contains(id);
    }

    /** What the systems' own apps got from the store weigh in the room of a device of {@code model}. */
    long weight(final PortableModel model, final Set<MobileApp> installed) {
        long weight = 0L;
        for (final MobileApp app : installed) {
            weight += weightOf(model, app);
        }
        return weight;
    }

    /**
     * What {@code app} weighs in the room of a device of {@code model}: nothing for one it came with, which is part of
     * its system's own room.
     */
    public static long weightOf(final PortableModel model, final MobileApp app) {
        final StoreListing listing = app.fromTheFactory() ? null : StoreListing.of(app);
        return listing == null ? 0L : PortableStorage.pictureWeight(model, listing.kilobytes() * 1_024L);
    }

    void version(final MobileApp app, final String version) {
        versions.put(app, version);
    }

    void onCard(final String id, final boolean there) {
        if (there) {
            onCard.add(id);
        } else {
            onCard.remove(id);
        }
    }

    /* The app {@code id} is off the device: nothing of it is kept. */
    void forget(final String id) {
        final MobileApp app = MobileApp.byName(id);
        if (app != null) {
            versions.remove(app);
        }
        onCard.remove(id);
    }

    CompoundTag write() {
        final CompoundTag tag = new CompoundTag();
        final ListTag coming = new ListTag();
        for (final AppDownloads.Coming one : downloads.all()) {
            final CompoundTag row = new CompoundTag();
            row.putString("App", one.id());
            row.putInt("Kilobytes", one.kilobytes());
            row.putInt("Got", one.got());
            coming.add(row);
        }
        tag.put("Coming", coming);
        final CompoundTag kept = new CompoundTag();
        versions.forEach((app, version) -> kept.putString(app.serializedName(), version));
        tag.put("Versions", kept);
        final CompoundTag card = new CompoundTag();
        onCard.forEach(id -> card.putBoolean(id, true));
        tag.put("OnCard", card);
        return tag;
    }

    void read(final CompoundTag tag) {
        for (final Tag row : tag.getList("Coming", Tag.TAG_COMPOUND)) {
            final CompoundTag one = (CompoundTag) row;
            downloads.restore(new AppDownloads.Coming(one.getString("App"), one.getInt("Kilobytes"),
                    one.getInt("Got")));
        }
        final CompoundTag kept = tag.getCompound("Versions");
        for (final String name : kept.getAllKeys()) {
            final MobileApp app = MobileApp.byName(name);
            if (app != null) {
                versions.put(app, kept.getString(name));
            }
        }
        onCard.addAll(tag.getCompound("OnCard").getAllKeys());
    }
}
