/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable.app;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.Nullable;

/**
 * An app made by a player as a portable has it on it (computers/docs/design/wireless.md): its package, what its
 * player let it do of what it asked for, and what the app keeps on the device by name. All of it goes when the app is
 * uninstalled; a newer version put over it keeps what it kept and was let do.
 */
public final class OwnApp {

    private AppPackage installed;
    private final Map<AppPermission, Boolean> said = new EnumMap<>(AppPermission.class);
    private final Map<String, String> kept = new LinkedHashMap<>();

    /** The most an app keeps on a device: how many things, and how many characters of names and values in all. */
    public static final int MOST_KEPT = 256;
    public static final int MOST_KEPT_CHARS = 65_536;

    OwnApp(final AppPackage installed) {
        this.installed = installed;
    }

    /** The app {@code tag} keeps, or null when its package cannot be read any more. */
    @Nullable
    static OwnApp read(final CompoundTag tag) {
        final AppPackage packed = AppPackage.kept(LongTexts.get(tag, "Package")).orElse(null);
        if (packed == null) {
            return null;
        }
        final OwnApp app = new OwnApp(packed);
        final CompoundTag said = tag.getCompound("Said");
        for (final String name : said.getAllKeys()) {
            final AppPermission permission = AppPermission.byName(name);
            if (permission != null) {
                app.said.put(permission, said.getBoolean(name));
            }
        }
        final CompoundTag kept = tag.getCompound("Kept");
        for (final String key : kept.getAllKeys()) {
            app.keep(key, LongTexts.get(kept, key));
        }
        return app;
    }

    /** The name it goes by on the device: its package's. */
    public String id() {
        return installed.id();
    }

    public AppPackage installed() {
        return installed;
    }

    public AppFacts facts() {
        return installed.facts();
    }

    /**
     * Whether {@code newer}, an app of its name, is a newer version of it and not another maker's app: two go by one
     * name when their titles are the same, and what its player let it do and what it kept are for its own maker's
     * alone, as a telephone tells them by their signatures. Another mod's app goes by its id, whoever it says made it.
     */
    public boolean takes(final AppPackage newer) {
        if (installed.brought().isPresent()) {
            return installed.brought().equals(newer.brought());
        }
        final String maker = facts().maker();
        return newer.brought().isEmpty() && (maker.isBlank() || maker.equalsIgnoreCase(newer.facts().maker()));
    }

    /** What its player said to its asking for {@code permission}, or null when it was never asked. */
    @Nullable
    public Boolean said(final AppPermission permission) {
        return said.get(permission);
    }

    /** What the app asked for so far, with what its player said to each. */
    public Map<AppPermission, Boolean> said() {
        return Map.copyOf(said);
    }

    /** What the app keeps under {@code key}, or null for nothing. */
    @Nullable
    public String kept(final String key) {
        return kept.get(key);
    }

    /** Everything it keeps something under. */
    public List<String> keys() {
        return new ArrayList<>(kept.keySet());
    }

    /** How many characters it takes on the device: its package and what it keeps. */
    public int chars() {
        return installed.chars() + keptChars();
    }

    void say(final AppPermission permission, final boolean yes) {
        said.put(permission, yes);
    }

    void updated(final AppPackage newer) {
        installed = newer;
    }

    /* Keeps {@code value} under {@code key}; false when the app has no room for it. */
    boolean keep(final String key, final String value) {
        final String before = kept.get(key);
        final int more = key.length() + value.length() - (before == null ? 0 : key.length() + before.length());
        if (key.isEmpty() || before == null && kept.size() >= MOST_KEPT || keptChars() + more > MOST_KEPT_CHARS) {
            return false;
        }
        kept.put(key, value);
        return true;
    }

    boolean forget(final String key) {
        return kept.remove(key) != null;
    }

    CompoundTag write() {
        final CompoundTag tag = new CompoundTag();
        LongTexts.put(tag, "Package", installed.write());
        final CompoundTag answers = new CompoundTag();
        said.forEach((permission, yes) -> answers.putBoolean(permission.serializedName(), yes));
        tag.put("Said", answers);
        final CompoundTag things = new CompoundTag();
        kept.forEach((key, value) -> LongTexts.put(things, key, value));
        tag.put("Kept", things);
        return tag;
    }

    private int keptChars() {
        int chars = 0;
        for (final Map.Entry<String, String> one : kept.entrySet()) {
            chars += one.getKey().length() + one.getValue().length();
        }
        return chars;
    }
}
