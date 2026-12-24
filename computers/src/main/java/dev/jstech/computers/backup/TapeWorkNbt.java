/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.backup;

import dev.jstech.core.id.StableNames;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import org.jetbrains.annotations.Nullable;

/**
 * What waits at a Tape Library's drive as the block holding the library saves it, so a backup or a restore goes on
 * where it was after its chunk or the world was away. A backup still to be written is named by its id alone: what it
 * keeps is the world's, parked in its {@link BackupArchive}, or a chunk would carry whole computers' disks.
 */
public final class TapeWorkNbt {

    private static final String BACKUP = "Backup";
    /* What a write keeps. */
    private static final String SIZE = "Size";
    private static final String SERVICE_RACK = "ServiceRack";
    private static final String SERVICE_ROW = "ServiceRow";
    private static final String WRITTEN = "Written";
    private static final String PART = "Part";
    private static final String PARTS = "Parts";
    /* What a read keeps; its network is what tells it from a write. */
    private static final String JOB = "Job";
    private static final String NETWORK = "Network";
    private static final String RESTORED = "Restored";
    private static final String IMAGES = "Images";
    private static final String PIECE = "Piece";
    private static final StableNames<BackupPart> BACKUP_PARTS = StableNames.of(BackupPart.class);

    private TapeWorkNbt() {
    }

    /** {@code queue} as it is saved, the work at the drive first. */
    public static ListTag save(final Collection<TapeWork> queue) {
        final ListTag list = new ListTag();
        for (final TapeWork work : queue) {
            list.add(switch (work) {
                case TapeWork.Write write -> save(write);
                case TapeWork.Read read -> save(read);
            });
        }
        return list;
    }

    /**
     * The queue {@code list} was saved from, in its order. A backup {@code archive} no longer keeps parked is left out:
     * there is nothing left to write.
     */
    public static List<TapeWork> load(final ListTag list, final BackupArchive archive) {
        final List<TapeWork> out = new ArrayList<>();
        for (final Tag one : list) {
            final TapeWork work = one instanceof CompoundTag tag && tag.hasUUID(BACKUP) ? read(tag, archive) : null;
            if (work != null) {
                out.add(work);
            }
        }
        return out;
    }

    private static CompoundTag save(final TapeWork.Write write) {
        final CompoundTag tag = new CompoundTag();
        tag.putUUID(BACKUP, write.backup().id());
        tag.putLong(SIZE, write.size());
        tag.putLong(SERVICE_RACK, write.serviceRack());
        tag.putInt(SERVICE_ROW, write.serviceRow());
        tag.putLong(WRITTEN, write.written());
        tag.putInt(PART, write.part());
        tag.putInt(PARTS, write.parts());
        return tag;
    }

    private static CompoundTag save(final TapeWork.Read read) {
        final CompoundTag tag = new CompoundTag();
        tag.putUUID(BACKUP, read.backup());
        tag.putString(JOB, read.job());
        tag.putUUID(NETWORK, read.network().value());
        final ListTag parts = new ListTag();
        read.parts().forEach(part -> parts.add(StringTag.valueOf(part.serializedName())));
        tag.put(RESTORED, parts);
        final ListTag images = new ListTag();
        read.images().forEach(image -> images.add(NbtUtils.createUUID(image)));
        tag.put(IMAGES, images);
        tag.putInt(PIECE, read.piece());
        return tag;
    }

    @Nullable
    private static TapeWork read(final CompoundTag tag, final BackupArchive archive) {
        final UUID backup = tag.getUUID(BACKUP);
        if (!tag.hasUUID(NETWORK)) {
            final BackupArchive.Backup parked = archive.parked(backup);
            return parked == null ? null : new TapeWork.Write(parked, Math.max(1L, tag.getLong(SIZE)),
                    tag.getLong(SERVICE_RACK), tag.getInt(SERVICE_ROW), Math.max(0L, tag.getLong(WRITTEN)),
                    Math.max(1, tag.getInt(PART)), Math.max(1, tag.getInt(PARTS)));
        }
        final Set<BackupPart> parts = EnumSet.noneOf(BackupPart.class);
        final ListTag names = tag.getList(RESTORED, Tag.TAG_STRING);
        for (int i = 0; i < names.size(); i++) {
            final BackupPart part = BACKUP_PARTS.find(names.getString(i));
            if (part != null) {
                parts.add(part);
            }
        }
        final Set<UUID> images = new HashSet<>();
        for (final Tag image : tag.getList(IMAGES, Tag.TAG_INT_ARRAY)) {
            images.add(NbtUtils.loadUUID(image));
        }
        return new TapeWork.Read(backup, tag.getString(JOB), new NetworkUuid(tag.getUUID(NETWORK)), parts, images,
                Math.max(1, tag.getInt(PIECE)));
    }
}
