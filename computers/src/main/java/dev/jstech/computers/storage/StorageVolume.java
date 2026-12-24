/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.storage;

import dev.jstech.computers.ai.SyntheticLedger;
import dev.jstech.computers.os.fs.FilesystemContents;
import dev.jstech.computers.os.fs.StoredFile;
import dev.jstech.computers.synthetic.SyntheticFlow;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.DoubleSupplier;
import org.jetbrains.annotations.Nullable;

/**
 * The stored items of one drive, kept in the level's volume store rather than on the item: a mutable
 * key → quantity map with its data weight and item count carried alongside, so an insert or extract is
 * one map update however much the drive holds. The drive item itself carries only the volume's id and
 * a small usage summary, which is what keeps a full drive cheap to copy, compare, sync and save.
 *
 * <p>A volume also keeps what corruption did to it (computers/docs/design/storage.md): the items corrupted, out of
 * the contents and waiting for the Defrag, which still take their room; the system files corrupted, out of the disk's
 * file system and waiting the same way; the share of the disk lost to bad sectors; and whether the disk died.
 *
 * <p>And the snapshots btrfs and ZFS took of it (computers/docs/design/storage-devices.md), each the items and files it
 * held then: a snapshot shares what the volume still holds, so it takes room only for what changed since.
 */
public final class StorageVolume {

    /** A blank volume that refuses writes: what a drive without one, or a client, sees. */
    public static final StorageVolume EMPTY = new StorageVolume(new UUID(0L, 0L), () -> { }, true);

    private final UUID id;
    private final Runnable dirty;
    private final boolean readOnly;
    private final Map<StorageKey, Long> items = new LinkedHashMap<>();
    private final Map<StorageKey, Long> corrupted = new LinkedHashMap<>();
    /* How many of each key are synthetic, by the key's full id; nothing of it is written on the items. */
    private final SyntheticLedger synthetic = new SyntheticLedger();
    /* Which of its items its owner's slider shows to the network, on a disk that shares a part of itself. */
    private final PublishedShare<StorageKey> published = new PublishedShare<>(key -> key.weight(1L));
    private long usedWeight;
    /*
     * Running totals per kind, kept alongside the map so the usage summary never walks the contents:
     * a drive holding thousands of types is written to on every insert, and that walk was the cost the
     * volume store exists to avoid.
     */
    private long itemUnits;
    private long fluidUnits;
    private long chemicalUnits;
    private long corruptedWeight;
    private FilesystemContents corruptedFiles = FilesystemContents.EMPTY;
    private int badSectors;
    private boolean dead;
    /* The snapshots taken of it (computers/docs/design/storage-devices.md), oldest first. */
    private final List<VolumeSnapshot> snapshots = new ArrayList<>();
    /*
     * The most any snapshot keeps of each key, and the weight of the good copies they keep of what is corrupted now, by
     * key and in all. Snapshots share what they keep, so a key two of them hold weighs once, and a write moves that
     * weight by its own key alone instead of walking every snapshot.
     */
    private final Map<StorageKey, Long> keptMost = new HashMap<>();
    private final Map<StorageKey, Long> keptWeights = new HashMap<>();
    private long keptWeight;
    /* The snapshot btrfs starts from next, once one is set as its default; null when none is. */
    @Nullable
    private UUID startsFrom;

    StorageVolume(final UUID id, final Runnable dirty, final boolean readOnly) {
        this.id = id;
        this.dirty = dirty;
        this.readOnly = readOnly;
    }

    public UUID id() {
        return id;
    }

    /** The contents, read-only and live: a snapshot must be taken to keep it across a write. */
    public Map<StorageKey, Long> items() {
        return Collections.unmodifiableMap(items);
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    /** How many distinct keys the volume holds. */
    public int types() {
        return items.size();
    }

    /** How many units (items, or millibuckets) the volume holds in all. */
    public long total() {
        return itemUnits + fluidUnits + chemicalUnits;
    }

    /** How many items the volume holds, by the piece. */
    public long itemUnits() {
        return itemUnits;
    }

    /** How much fluid the volume holds, in millibuckets. */
    public long fluidUnits() {
        return fluidUnits;
    }

    /** How much chemical the volume holds, in millibuckets. */
    public long chemicalUnits() {
        return chemicalUnits;
    }

    /**
     * The data weight of everything stored, in the same units a disk's capacity is measured in. Corrupted items count:
     * they are still on the disk, taking their room, until a Defrag gives them back or loses them. So do the good
     * copies the snapshots keep of them.
     */
    public long usedWeight() {
        return usedWeight + corruptedWeight + keptWeight;
    }

    private void tally(final StorageKey key, final long delta) {
        usedWeight += key.weight(delta);
        // Gases and the other states of matter are counted with the chemicals, in millibuckets of other matter.
        switch (key.kind()) {
            case ITEM -> itemUnits += delta;
            case FLUID -> fluidUnits += delta;
            default -> chemicalUnits += delta;
        }
    }

    public long count(final StorageKey key) {
        return items.getOrDefault(key, 0L);
    }

    /** Adds {@code amount} of {@code key}; returns the key's new count. The caller checks the room. */
    public long add(final StorageKey key, final long amount) {
        if (readOnly || amount <= 0L) {
            return count(key);
        }
        final long now = items.merge(key, amount, Long::sum);
        tally(key, amount);
        reweigh(key);
        SyntheticFlow.added(this, key, amount);
        dirty.run();
        return now;
    }

    /** How many of the volume's {@code key} are synthetic, made by models (computers/docs/design/ai.md). */
    public long synthetic(final StorageKey key) {
        return Math.min(count(key), synthetic.synthetic(key.fullId()));
    }

    /** Every key of the volume with synthetic ones, and how many. */
    public Map<StorageKey, Long> syntheticItems() {
        final Map<StorageKey, Long> out = new LinkedHashMap<>();
        if (synthetic.isEmpty()) {
            return out;
        }
        for (final StorageKey key : items.keySet()) {
            final long count = synthetic(key);
            if (count > 0L) {
                out.put(key, count);
            }
        }
        return out;
    }

    /** The fraction a take of {@code key} carries to the next, as the volume saves it. */
    public long syntheticCarried(final StorageKey key) {
        return synthetic.carriedMicro(key.fullId());
    }

    /** Counts {@code amount} more of the volume's {@code key} as synthetic, never more than it holds. */
    public void creditSynthetic(final StorageKey key, final long amount) {
        if (readOnly || amount <= 0L) {
            return;
        }
        final long room = count(key) - synthetic(key);
        if (room > 0L) {
            synthetic.add(key.fullId(), Math.min(room, amount));
            dirty.run();
        }
    }

    /** Puts back a key's synthetic count as the volume saved it. */
    void restoreSynthetic(final StorageKey key, final long amount, final long carriedMicro) {
        synthetic.restore(key.fullId(), Math.min(count(key), amount), carriedMicro);
    }

    /** Takes up to {@code amount} of {@code key}; returns how many came out. */
    public long take(final StorageKey key, final long amount) {
        if (readOnly || amount <= 0L) {
            return 0L;
        }
        final long have = count(key);
        if (have <= 0L) {
            return 0L;
        }
        final long taken = Math.min(have, amount);
        if (taken == have) {
            items.remove(key);
        } else {
            items.put(key, have - taken);
        }
        tally(key, -taken);
        reweigh(key);
        SyntheticFlow.taken(key, taken, synthetic.take(key.fullId(), taken, have));
        dirty.run();
        return taken;
    }

    /** Whether its owner's slider shows a part of it to the network, neither all nor nothing. */
    public boolean sharesPart() {
        return published.partial();
    }

    /**
     * What of the volume the network may read, on a disk of {@code capacityWeight} whose slider shares {@code permille}
     * thousandths of it: the same items from one ask to the next, less what the network took of them, until the
     * slider moves or the owner puts more in.
     */
    public Map<StorageKey, Long> publicItems(final long capacityWeight, final int permille) {
        return readOnly ? new LinkedHashMap<>() : published.of(items, capacityWeight, permille);
    }

    /** Has {@code amount} of {@code key} its owner just put in fill the public share, as far as it has room. */
    public void publish(final StorageKey key, final long amount, final long capacityWeight, final int permille) {
        if (!readOnly && amount > 0L) {
            published.added(items, key, amount, capacityWeight, permille);
        }
    }

    /**
     * Takes up to {@code amount} of {@code key} out of what the network may read; returns how many came out. What it
     * takes is gone from the public share, which nothing private fills.
     */
    public long takePublic(final StorageKey key, final long amount, final long capacityWeight, final int permille) {
        final long open = publicItems(capacityWeight, permille).getOrDefault(key, 0L);
        final long held = count(key);
        final long taken = take(key, Math.min(amount, open));
        if (taken > 0L) {
            published.taken(key, taken, held);
        }
        return taken;
    }

    /** Which of its items the slider shows, as the volume saves them. */
    PublishedShare<StorageKey> published() {
        return published;
    }

    /** Empties the volume. */
    public void clear() {
        if (readOnly || items.isEmpty()) {
            return;
        }
        items.clear();
        dropSyntheticBeyondContents();
        resetTallies();
        reweighAll();
        dirty.run();
    }

    private void resetTallies() {
        usedWeight = 0L;
        itemUnits = 0L;
        fluidUnits = 0L;
        chemicalUnits = 0L;
    }

    /** Replaces the whole contents; entries that are not positive are dropped. */
    public void replaceAll(final Map<StorageKey, Long> contents) {
        if (readOnly) {
            return;
        }
        items.clear();
        resetTallies();
        for (final Map.Entry<StorageKey, Long> entry : contents.entrySet()) {
            final Long count = entry.getValue();
            if (count != null && count > 0L) {
                items.put(entry.getKey(), count);
                tally(entry.getKey(), count);
            }
        }
        dropSyntheticBeyondContents();
        reweighAll();
        dirty.run();
    }

    /** An immutable copy of the contents, for code that reads a whole drive at once. */
    public ServerStorageContents snapshot() {
        return new ServerStorageContents(items);
    }

    /** Whether the volume holds nothing at all and nothing ever happened to it: it need not be kept. */
    public boolean blank() {
        return items.isEmpty() && corrupted.isEmpty() && corruptedFiles.files().isEmpty() && badSectors == 0 && !dead
                && snapshots.isEmpty();
    }

    /** The snapshots taken of the volume, oldest first. */
    public List<VolumeSnapshot> snapshots() {
        return Collections.unmodifiableList(snapshots);
    }

    /** What the good copies the snapshots keep of what is corrupted weigh: room on the disk as the contents take. */
    public long keptWeight() {
        return keptWeight;
    }

    /** What only {@code snapshot} keeps a good copy of: what neither the contents nor another snapshot hold of it. */
    public long heldOnlyBy(final VolumeSnapshot snapshot) {
        long weight = 0L;
        for (final Map.Entry<StorageKey, Long> kept : snapshot.items().entrySet()) {
            long elsewhere = count(kept.getKey());
            for (final VolumeSnapshot other : snapshots) {
                if (!other.id().equals(snapshot.id())) {
                    elsewhere = Math.max(elsewhere, other.items().getOrDefault(kept.getKey(), 0L));
                }
            }
            weight += kept.getKey().weight(Math.min(Math.max(0L, kept.getValue() - elsewhere),
                    corrupted.getOrDefault(kept.getKey(), 0L)));
        }
        return weight;
    }

    /** Keeps a snapshot, which weighs nothing until the contents move away from it. */
    public void keep(final VolumeSnapshot snapshot) {
        if (readOnly || dead) {
            return;
        }
        snapshots.add(snapshot);
        reweighAll();
        dirty.run();
    }

    /** Lets a snapshot go, and with it the weight only it kept. */
    public void forget(final UUID snapshot) {
        if (!readOnly && snapshots.removeIf(kept -> kept.id().equals(snapshot))) {
            if (snapshot.equals(startsFrom)) {
                startsFrom = null;
            }
            reweighAll();
            dirty.run();
        }
    }

    /**
     * Gives back what corruption took since {@code snapshot} was taken: the items it kept come back good, as many as
     * it held, and the corrupted system files go, the snapshot's own taking their place. What was taken out of the
     * partition since stays out, since it is somewhere else now, and what was put in stays in. The snapshot stays, as
     * it does on btrfs and ZFS.
     */
    public void rollBack(final VolumeSnapshot snapshot) {
        if (readOnly || dead) {
            return;
        }
        for (final Map.Entry<StorageKey, Long> kept : snapshot.items().entrySet()) {
            recover(kept.getKey(), givesBack(kept.getKey(), kept.getValue()));
        }
        corruptedFiles = FilesystemContents.EMPTY;
        dirty.run();
    }

    /** The snapshot btrfs starts from next, set as its default, or null for none. */
    @Nullable
    public UUID startsFrom() {
        return startsFrom;
    }

    /** Sets the snapshot btrfs starts from next, or none. */
    public void startFrom(@Nullable final UUID snapshot) {
        if (!readOnly && !Objects.equals(startsFrom, snapshot)) {
            startsFrom = snapshot;
            dirty.run();
        }
    }

    /** The items corrupted, out of the contents and waiting for the Defrag, read-only and live. */
    public Map<StorageKey, Long> corrupted() {
        return Collections.unmodifiableMap(corrupted);
    }

    /** What the corrupted items weigh, which they still take of the disk. */
    public long corruptedWeight() {
        return corruptedWeight;
    }

    /** The system files corrupted, out of the disk's file system and waiting for the Defrag. */
    public FilesystemContents corruptedFiles() {
        return corruptedFiles;
    }

    /** How much of what the disk stores is corrupted, in permille. */
    public int damage() {
        return Corruption.damage(corruptedWeight, usedWeight + corruptedWeight);
    }

    /** How much of the disk's capacity is lost to bad sectors, in permille. */
    public int badSectors() {
        return badSectors;
    }

    /** Whether the disk died of its corruption: it holds nothing and takes nothing. */
    public boolean dead() {
        return dead;
    }

    /**
     * Corrupts {@code share} of each key {@code exposed} holds (never more than the volume holds of it): those items
     * leave the contents for the corrupted ones. The damage that leaves can hurt the disk itself: past half, bad
     * sectors take the capacity it goes over half by, and past nine tenths the disk dies.
     *
     * @param exposed what corruption can reach, which for a Personal Computer is its public part alone
     * @return the weight corrupted
     */
    public long corrupt(final Map<StorageKey, Long> exposed, final double share, final DoubleSupplier random) {
        if (readOnly || dead) {
            return 0L;
        }
        long weight = 0L;
        for (final Map.Entry<StorageKey, Long> entry : new ArrayList<>(exposed.entrySet())) {
            final StorageKey key = entry.getKey();
            final long reached = Math.min(count(key), entry.getValue() == null ? 0L : entry.getValue());
            final long hit = Corruption.share(reached, share, random);
            if (hit <= 0L) {
                continue;
            }
            corrupted.merge(key, hit, Long::sum);
            corruptedWeight += key.weight(hit);
            // Corruption reaches the public items alone, so those are the ones the share is short of.
            published.taken(key, hit, count(key));
            removeIntact(key, hit);
            weight += key.weight(hit);
        }
        if (weight > 0L) {
            hurt();
            dirty.run();
        }
        return weight;
    }

    /** Puts a corrupted system file aside, out of the disk's file system, to wait for the Defrag. */
    public void corruptFile(final StoredFile file) {
        if (readOnly || dead) {
            return;
        }
        corruptedFiles = corruptedFiles.with(file);
        dirty.run();
    }

    /** Gives back {@code amount} of a corrupted key: it is part of the contents again. Returns how many came back. */
    public long recover(final StorageKey key, final long amount) {
        final long back = settleCorrupted(key, amount);
        if (back > 0L) {
            items.merge(key, back, Long::sum);
            tally(key, back);
            reweigh(key);
            dirty.run();
        }
        return back;
    }

    /** Loses {@code amount} of a corrupted key for good. Returns how many were lost. */
    public long lose(final StorageKey key, final long amount) {
        final long gone = settleCorrupted(key, amount);
        if (gone > 0L) {
            reweigh(key);
            dirty.run();
        }
        return gone;
    }

    /** Takes a corrupted system file off the list, whether it is given back to the disk or lost. */
    public void settleFile(final String path) {
        if (corruptedFiles.files().containsKey(path)) {
            corruptedFiles = corruptedFiles.without(path);
            dirty.run();
        }
    }

    /** Sets the share of the disk lost to bad sectors, in permille: a pass mends some of them. */
    public void badSectors(final int permille) {
        final int now = Math.max(0, Math.min(Corruption.WHOLE, permille));
        if (!readOnly && now != badSectors) {
            badSectors = now;
            dirty.run();
        }
    }

    /** Puts back what was saved of the corruption: the corrupted items and files, the bad sectors, a death. */
    void restore(final Map<StorageKey, Long> wasCorrupted, final FilesystemContents files, final int bad,
                 final boolean died) {
        corrupted.clear();
        corruptedWeight = 0L;
        for (final Map.Entry<StorageKey, Long> entry : wasCorrupted.entrySet()) {
            if (entry.getValue() != null && entry.getValue() > 0L) {
                corrupted.put(entry.getKey(), entry.getValue());
                corruptedWeight += entry.getKey().weight(entry.getValue());
            }
        }
        corruptedFiles = files == null ? FilesystemContents.EMPTY : files;
        badSectors = Math.max(0, Math.min(Corruption.WHOLE, bad));
        dead = died;
    }

    /** Puts back the snapshots that were saved, and the one btrfs was to start from. */
    void restoreSnapshots(final List<VolumeSnapshot> saved, @Nullable final UUID starts) {
        snapshots.clear();
        snapshots.addAll(saved);
        startsFrom = starts;
        reweighAll();
    }

    /* Takes up to {@code amount} of a key off the corrupted ones; returns how many came off. */
    private long settleCorrupted(final StorageKey key, final long amount) {
        final long have = corrupted.getOrDefault(key, 0L);
        if (readOnly || amount <= 0L || have <= 0L) {
            return 0L;
        }
        final long off = Math.min(have, amount);
        if (off == have) {
            corrupted.remove(key);
        } else {
            corrupted.put(key, have - off);
        }
        corruptedWeight -= key.weight(off);
        return off;
    }

    /*
     * Keeps the synthetic counts within the contents after they were replaced or cleared: a key that is gone takes its
     * count along, and one with fewer than its count is cut to what it holds.
     */
    private void dropSyntheticBeyondContents() {
        if (synthetic.isEmpty()) {
            return;
        }
        final Map<String, StorageKey> byId = new HashMap<>();
        for (final StorageKey key : items.keySet()) {
            byId.put(key.fullId(), key);
        }
        for (final Map.Entry<String, Long> entry : new ArrayList<>(synthetic.all().entrySet())) {
            final StorageKey key = byId.get(entry.getKey());
            final long held = key == null ? 0L : count(key);
            if (entry.getValue() > held) {
                synthetic.restore(entry.getKey(), held, synthetic.carriedMicro(entry.getKey()));
            }
        }
    }

    /* Takes {@code amount} of a key out of the contents, which hold at least that much. */
    private void removeIntact(final StorageKey key, final long amount) {
        final long have = count(key);
        synthetic.take(key.fullId(), Math.min(amount, have), have); // corrupted ones are no longer counted
        if (amount >= have) {
            items.remove(key);
        } else {
            items.put(key, have - amount);
        }
        tally(key, -amount);
        reweigh(key);
    }

    /* Works out again what the snapshots keep of one key, after its contents or its corrupted ones changed. */
    private void reweigh(final StorageKey key) {
        final Long most = keptMost.get(key);
        if (most != null) {
            final long now = key.weight(givesBack(key, most));
            final Long before = keptWeights.put(key, now);
            keptWeight += now - (before == null ? 0L : before);
        }
    }

    /*
     * How many of {@code key} a snapshot holding {@code kept} of it gives back: the good copies of the ones corrupted
     * since, up to what it held. What was taken out of the volume left it for somewhere else, and no snapshot has it
     * twice.
     */
    private long givesBack(final StorageKey key, final long kept) {
        return Math.min(Math.max(0L, kept - count(key)), corrupted.getOrDefault(key, 0L));
    }

    /* Works the kept weight out afresh, after the snapshots or the whole contents changed. */
    private void reweighAll() {
        keptMost.clear();
        for (final VolumeSnapshot snapshot : snapshots) {
            for (final Map.Entry<StorageKey, Long> kept : snapshot.items().entrySet()) {
                keptMost.merge(kept.getKey(), kept.getValue(), Math::max);
            }
        }
        keptWeight = 0L;
        keptWeights.clear();
        keptMost.keySet().forEach(this::reweigh);
    }

    /*
     * What the damage now does to the disk itself: bad sectors past half (they never shrink here, only a pass mends
     * them), and past nine tenths the end of it, taking all it held.
     */
    private void hurt() {
        final int damage = damage();
        if (Corruption.dies(damage)) {
            items.clear();
            corrupted.clear();
            resetTallies();
            corruptedWeight = 0L;
            corruptedFiles = FilesystemContents.EMPTY;
            badSectors = Corruption.WHOLE;
            dead = true;
            // A dead disk holds nothing, its snapshots included.
            snapshots.clear();
            startsFrom = null;
            reweighAll();
            return;
        }
        badSectors = Math.max(badSectors, Corruption.badSectors(damage));
    }
}
