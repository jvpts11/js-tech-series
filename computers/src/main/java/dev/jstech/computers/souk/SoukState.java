/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.souk;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * The world's OpenSouk sites, saved with the world as its Teracoin chain is: one for each server that ever ran the
 * OpenSouk service, by its node, kept when the server is off, so its accounts, listings and orders come back with it.
 */
public final class SoukState extends SavedData {

    private final Map<String, SoukSite> sites = new LinkedHashMap<>();
    private final Map<String, Long> versions = new LinkedHashMap<>();

    private static final String FILE = "jsc_opensouk";

    public static SoukState of(final MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(factory(), FILE);
    }

    public static SavedData.Factory<SoukState> factory() {
        return new SavedData.Factory<>(SoukState::new, SoukState::load);
    }

    /** The site of the server {@code id}, made the first time. */
    public SoukSite site(final String id) {
        return sites.computeIfAbsent(id, SoukSite::new);
    }

    /** Every site, in the order they were made. */
    public List<SoukSite> sites() {
        return List.copyOf(sites.values());
    }

    /** Marks the state changed when any site changed since it was last saved. */
    public void noteChanges() {
        for (final SoukSite site : sites.values()) {
            final Long saved = versions.get(site.id());
            if (saved == null || saved != site.version()) {
                versions.put(site.id(), site.version());
                setDirty();
            }
        }
    }

    /* What is on its way lands with no site told of it, so while something is, every save writes how far it got. */
    @Override
    public boolean isDirty() {
        return super.isDirty() || SoukTransfers.any();
    }

    @Override
    public CompoundTag save(final CompoundTag tag, final HolderLookup.Provider registries) {
        final ListTag list = new ListTag();
        for (final SoukSite site : sites.values()) {
            list.add(SoukNbt.save(site));
        }
        tag.put("Sites", list);
        return tag;
    }

    private static SoukState load(final CompoundTag tag, final HolderLookup.Provider registries) {
        final SoukState state = new SoukState();
        for (final Tag one : tag.getList("Sites", Tag.TAG_COMPOUND)) {
            final SoukSite site = SoukNbt.load((CompoundTag) one);
            state.sites.put(site.id(), site);
            state.versions.put(site.id(), site.version());
        }
        return state;
    }
}
