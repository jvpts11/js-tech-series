/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable.app;

import dev.jstech.computers.portable.PortableModel;
import dev.jstech.computers.portable.PortableStorage;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import org.jetbrains.annotations.Nullable;

/**
 * The apps made by players on one portable (computers/docs/design/wireless.md), and the packages it was sent and has
 * not installed, which its Files lists on Droidix.
 */
public final class OwnApps {

    private final Map<String, OwnApp> apps = new LinkedHashMap<>();
    private final Map<String, String> downloads = new LinkedHashMap<>();

    /** The most a device has of each. */
    public static final int MOST_APPS = 24;
    public static final int MOST_DOWNLOADS = 16;

    /** Every app on the device, in the order they came. */
    public List<OwnApp> all() {
        return new ArrayList<>(apps.values());
    }

    /** What every app on the device goes by, in the order they came. */
    public List<String> ids() {
        return List.copyOf(apps.keySet());
    }

    /** The app that goes by {@code id}, or null when none does. */
    @Nullable
    public OwnApp find(final String id) {
        return apps.get(id);
    }

    /** The packages it was sent, by their files' names. */
    public Map<String, String> downloads() {
        return new LinkedHashMap<>(downloads);
    }

    /** What the apps and the packages take in the room of a device of {@code model}. */
    public long weight(final PortableModel model) {
        long chars = 0L;
        for (final OwnApp app : apps.values()) {
            chars += app.chars();
        }
        for (final String text : downloads.values()) {
            chars += text.length();
        }
        return weightOf(model, chars);
    }

    /** What {@code chars} characters of apps weigh in the room of a device of {@code model}. */
    public static long weightOf(final PortableModel model, final long chars) {
        return chars <= 0L ? 0L : PortableStorage.pictureWeight(model, chars);
    }

    /**
     * Puts {@code app} on the device, or over an older version of it; false when it has as many as it can, or when
     * another maker's app of the same name is on it ({@link OwnApp#takes}).
     */
    public boolean install(final AppPackage app) {
        final OwnApp older = apps.get(app.id());
        if (older != null) {
            if (!older.takes(app)) {
                return false;
            }
            older.updated(app);
            return true;
        }
        if (apps.size() >= MOST_APPS) {
            return false;
        }
        apps.put(app.id(), new OwnApp(app));
        return true;
    }

    /** Takes the app off with everything it kept. */
    public boolean remove(final String id) {
        return apps.remove(id) != null;
    }

    /** Its player said to the app {@code id} asking for {@code permission}, or changed it in the settings. */
    public boolean say(final String id, final AppPermission permission, final boolean yes) {
        final OwnApp app = apps.get(id);
        if (app == null || Boolean.valueOf(yes).equals(app.said(permission))) {
            return false;
        }
        app.say(permission, yes);
        return true;
    }

    /** The app {@code id} keeps {@code value} under {@code key}; false when it has no room for it. */
    boolean keep(final String id, final String key, final String value) {
        final OwnApp app = apps.get(id);
        return app != null && app.keep(key, value);
    }

    boolean forget(final String id, final String key) {
        final OwnApp app = apps.get(id);
        return app != null && app.forget(key);
    }

    /** Keeps the package {@code text} as the file {@code name}, over one of that name. */
    public boolean download(final String name, final String text) {
        if (!downloads.containsKey(name) && downloads.size() >= MOST_DOWNLOADS) {
            return false;
        }
        downloads.put(name, text);
        return true;
    }

    public boolean discard(final String name) {
        return downloads.remove(name) != null;
    }

    public void load(final CompoundTag tag) {
        apps.clear();
        downloads.clear();
        for (final Tag one : tag.getList("Apps", Tag.TAG_COMPOUND)) {
            final OwnApp app = OwnApp.read((CompoundTag) one);
            if (app != null && apps.size() < MOST_APPS) {
                apps.put(app.id(), app);
            }
        }
        final CompoundTag files = tag.getCompound("Downloads");
        for (final String name : files.getAllKeys()) {
            download(name, LongTexts.get(files, name));
        }
    }

    public CompoundTag write() {
        final CompoundTag tag = new CompoundTag();
        final ListTag list = new ListTag();
        apps.values().forEach(app -> list.add(app.write()));
        tag.put("Apps", list);
        final CompoundTag files = new CompoundTag();
        downloads.forEach((name, text) -> LongTexts.put(files, name, text));
        tag.put("Downloads", files);
        return tag;
    }
}
