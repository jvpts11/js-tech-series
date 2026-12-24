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
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.Nullable;

/**
 * Every backup a world's Backup Services made, kept with the world by its id. What holds a backup carries only its id:
 * a tape knows where on it each backup lies, a backup file on a server's drive names its backup, so a tape or a drive
 * stays a small item however much it keeps, as a drive's stored items are kept by the save (computers/docs/design/
 * programs.md). A backup no holder of which is in sight may still be on a tape or a stick put away, so it stays; only
 * the oldest of its job go, past how many are kept, when the job runs again or a tape is erased
 * ({@link BackupHolders#prune}).
 */
public final class BackupArchive extends SavedData {

    private final Map<UUID, Backup> backups = new HashMap<>();
    /* Those taken and not written yet, which wait for a library's drive: none is a backup until it is on its tape. */
    private final Map<UUID, Backup> parked = new HashMap<>();

    private static final String FILE = "jsc_backups";
    private static final String BACKUPS = "backups";
    private static final String PARKED = "parked";
    private static final StableNames<BackupPart> PARTS = StableNames.of(BackupPart.class);

    /** The archive of the world {@code level} is in, kept with its overworld. */
    public static BackupArchive of(final ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(factory(), FILE);
    }

    /** How a world makes the archive afresh and reads it back from its save. */
    public static SavedData.Factory<BackupArchive> factory() {
        return new SavedData.Factory<>(BackupArchive::new, BackupArchive::load);
    }

    /** Keeps {@code backup}, parked no longer when it was. */
    public void put(final Backup backup) {
        backups.put(backup.id(), backup);
        parked.remove(backup.id());
        setDirty();
    }

    /**
     * Parks {@code backup} until its library's drive writes it, for the drive to find it after the world was away. One
     * its job had parked before is let go: a job takes a new one only when the last is under way no more.
     */
    public void park(final Backup backup) {
        parked.values().removeIf(old -> Objects.equals(old.network(), backup.network())
                && old.job().equalsIgnoreCase(backup.job()));
        parked.put(backup.id(), backup);
        setDirty();
    }

    /** The backup with that id still waiting for its tape, or null when none is. */
    @Nullable
    public Backup parked(final UUID id) {
        return parked.get(id);
    }

    /** Lets the backup with that id go before it was written: its work was cut short. */
    public void unpark(final UUID id) {
        if (parked.remove(id) != null) {
            setDirty();
        }
    }

    /** The backup with that id, or null when none is kept. */
    @Nullable
    public Backup get(final UUID id) {
        return backups.get(id);
    }

    /**
     * The backups the job called {@code job} of {@code network} made, the newest first. One from before a backup said
     * whose it is belongs to none.
     */
    public List<Backup> madeBy(final NetworkUuid network, final String job) {
        final List<Backup> out = new ArrayList<>();
        for (final Backup backup : backups.values()) {
            if (network.value().equals(backup.network()) && backup.job().equalsIgnoreCase(job)) {
                out.add(backup);
            }
        }
        out.sort(Comparator.comparingLong(Backup::madeAt).reversed());
        return out;
    }

    /** Lets the backup with that id go, for good: no tape or file naming it restores it any more. */
    public void remove(final UUID id) {
        if (backups.remove(id) != null) {
            setDirty();
        }
    }

    @Override
    public CompoundTag save(final CompoundTag tag, final HolderLookup.Provider registries) {
        tag.put(BACKUPS, listOf(backups));
        if (!parked.isEmpty()) {
            tag.put(PARKED, listOf(parked));
        }
        return tag;
    }

    private static ListTag listOf(final Map<UUID, Backup> kept) {
        final ListTag list = new ListTag();
        for (final Backup backup : kept.values()) {
            list.add(backup.save());
        }
        return list;
    }

    private static BackupArchive load(final CompoundTag tag, final HolderLookup.Provider registries) {
        final BackupArchive archive = new BackupArchive();
        read(tag.getList(BACKUPS, Tag.TAG_COMPOUND), archive.backups);
        read(tag.getList(PARKED, Tag.TAG_COMPOUND), archive.parked);
        return archive;
    }

    private static void read(final ListTag list, final Map<UUID, Backup> into) {
        for (final Tag one : list) {
            final Backup backup = Backup.load((CompoundTag) one);
            into.put(backup.id(), backup);
        }
    }

    /**
     * One backup: what made it and when, what it keeps and what that weighs.
     *
     * @param id      its id, which its holders carry
     * @param job     the job that made it
     * @param madeAt  the game time it was made, which a restore of items counts losses from
     * @param clock   the world's clock when it was made, as the console shows it
     * @param parts   what it keeps
     * @param weight  what it weighs, in thousandths of an item of its holder's era, as a stored item does
     * @param items   how many of the network's items it keeps
     * @param content what it keeps, a compound for each part
     * @param network the network it is of, or null for one made before a backup said so
     */
    public record Backup(UUID id, String job, long madeAt, long clock, Set<BackupPart> parts, long weight,
                         long items, CompoundTag content, @Nullable UUID network) {

        public Backup {
            parts = parts.isEmpty() ? EnumSet.noneOf(BackupPart.class) : EnumSet.copyOf(parts);
        }

        CompoundTag save() {
            final CompoundTag tag = new CompoundTag();
            tag.putUUID("id", id);
            tag.putString("job", job);
            tag.putLong("made", madeAt);
            tag.putLong("clock", clock);
            final ListTag names = new ListTag();
            for (final BackupPart part : parts) {
                names.add(StringTag.valueOf(part.serializedName()));
            }
            tag.put("parts", names);
            tag.putLong("weight", weight);
            tag.putLong("items", items);
            tag.put("content", content);
            if (network != null) {
                tag.putUUID("network", network);
            }
            return tag;
        }

        static Backup load(final CompoundTag tag) {
            final Set<BackupPart> parts = EnumSet.noneOf(BackupPart.class);
            final ListTag names = tag.getList("parts", Tag.TAG_STRING);
            for (int i = 0; i < names.size(); i++) {
                final BackupPart part = PARTS.find(names.getString(i));
                if (part != null) {
                    parts.add(part);
                }
            }
            return new Backup(tag.getUUID("id"), tag.getString("job"), tag.getLong("made"), tag.getLong("clock"),
                    parts, tag.getLong("weight"), tag.getLong("items"), tag.getCompound("content"),
                    tag.hasUUID("network") ? tag.getUUID("network") : null);
        }
    }
}
