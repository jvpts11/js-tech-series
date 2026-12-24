/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.fs;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.DataResult;
import dev.jstech.computers.JsComputers;
import dev.jstech.core.persistence.SaveFiles;
import dev.jstech.core.persistence.SaveLayout;
import dev.jstech.core.persistence.SavedValue;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import org.slf4j.Logger;

/**
 * Every disk's files, by the id its item carries, in one save-wide store: the files of a disk, a medium or a volume
 * live here, never on the item, so a disk of thousands of files is a small item in a chunk and on the way to a player.
 * Read through {@link DiskFiles}.
 *
 * <p>Lives on the overworld's data storage, so a disk finds its files in any dimension. A disk that is destroyed
 * leaves its files behind; that leak is small and accepted, as a drive's volume's is.
 *
 * <p>A save encodes only the disks written since the last one; an unchanged disk hands its last encoding on as it is.
 */
public final class DiskFileStore extends SavedData {

    public static final String DATA_NAME = "jsc_disk_files";
    /** The layout the file is saved in; the second holds what the first did and more, so no step reads the first. */
    public static final SaveLayout LAYOUT = SaveLayout.builder(JsComputers.MODID + ":disk_files").version(2).build();
    private static final Logger LOGGER = LogUtils.getLogger();

    private final Map<UUID, FilesystemContents> disks = new HashMap<>();
    /** Each disk's files as last encoded, dropped the moment the disk is written. */
    private final Map<UUID, Tag> encoded = new HashMap<>();
    /** The version a newer mod saved the file in, until its copy is kept; 0 when none did. */
    private int newer;

    public DiskFileStore() {
    }

    public static SavedData.Factory<DiskFileStore> factory() {
        return new SavedData.Factory<>(DiskFileStore::new, DiskFileStore::load);
    }

    public static DiskFileStore get(final MinecraftServer server) {
        final DiskFileStore store = server.overworld().getDataStorage().computeIfAbsent(factory(), DATA_NAME);
        if (store.newer > 0) {
            SaveFiles.keepNewerCopy(server.overworld(), DATA_NAME, store.newer);
            store.newer = 0;
        }
        return store;
    }

    /** The files of the disk {@code id}; none for a disk nothing was written to yet. */
    public FilesystemContents files(final UUID id) {
        return disks.getOrDefault(id, FilesystemContents.EMPTY);
    }

    /** Writes the disk {@code id}'s files; none at all drops it. */
    public void put(final UUID id, final FilesystemContents files) {
        encoded.remove(id);
        if (files.files().isEmpty() && files.directories().isEmpty()) {
            disks.remove(id);
        } else {
            disks.put(id, files);
        }
        setDirty();
    }

    /** An id of its own for a disk that was copied from the disk {@code from}, holding the files that one holds now. */
    public UUID copyOf(final UUID from) {
        final UUID id = UUID.randomUUID();
        final FilesystemContents files = disks.get(from);
        if (files != null) {
            put(id, files);
        }
        return id;
    }

    /** How many disks have files here. For tests. */
    public int count() {
        return disks.size();
    }

    @Override
    public CompoundTag save(final CompoundTag tag, final HolderLookup.Provider registries) {
        final RegistryOps<Tag> ops = RegistryOps.create(NbtOps.INSTANCE, registries);
        final ListTag list = new ListTag();
        for (final Map.Entry<UUID, FilesystemContents> disk : disks.entrySet()) {
            final UUID id = disk.getKey();
            Tag files = encoded.get(id);
            if (files == null) {
                final DataResult<Tag> fresh = FilesystemContents.CODEC.encodeStart(ops, disk.getValue());
                files = SavedValue.written(fresh, LOGGER, "the files of a disk (" + id + ")").orElse(null);
                if (files != null && fresh.result().isPresent()) {
                    encoded.put(id, files); // a whole encoding stands until the disk is written again
                }
            }
            if (files != null) {
                final CompoundTag one = new CompoundTag();
                one.putUUID("Id", id);
                one.put("Files", files);
                list.add(one);
            }
        }
        tag.put("Disks", list);
        return LAYOUT.stamp(tag);
    }

    private static DiskFileStore load(final CompoundTag saved, final HolderLookup.Provider registries) {
        final DiskFileStore store = new DiskFileStore();
        final int found = SaveLayout.versionOf(saved);
        if (LAYOUT.isNewer(found)) {
            store.newer = found;
        }
        final CompoundTag tag = LAYOUT.read(saved);
        final RegistryOps<Tag> ops = RegistryOps.create(NbtOps.INSTANCE, registries);
        for (final Tag element : tag.getList("Disks", Tag.TAG_COMPOUND)) {
            final CompoundTag one = (CompoundTag) element;
            final Tag files = one.get("Files");
            if (!one.hasUUID("Id") || files == null) {
                continue;
            }
            final UUID id = one.getUUID("Id");
            final DataResult<FilesystemContents> parsed = FilesystemContents.CODEC.parse(ops, files);
            SavedValue.read(parsed, LOGGER, "the files of a disk (" + id + ")")
                    .ifPresent(contents -> store.disks.put(id, contents));
            if (parsed.result().isPresent()) {
                store.encoded.put(id, files); // what was read is what would be written
            }
        }
        if (found < LAYOUT.version()) {
            store.setDirty(); // written again at the next save, in today's layout
        }
        return store;
    }
}
