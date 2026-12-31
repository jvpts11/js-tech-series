/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.portable.app.OwnApps;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.audio.media.MediaId;
import dev.jstech.core.persistence.SavedValue;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import org.jetbrains.annotations.Nullable;

/**
 * What one portable device keeps on the server (computers/docs/design/wireless.md): the apps installed on it, the
 * alerts it got, the newest first, which kinds of alert it takes and the items it watches, with the level each is
 * watched at; the items requested into its own storage and the pictures its camera took, which share that storage;
 * and when it was last in an inventory, for the lost devices the server lets go. It changes only through
 * {@link PortableDevices}, which saves it; each change its system shows counts up its version, which tells its
 * player's game when to be told again.
 */
public final class PortableState {

    private final PortableModel model;
    private final Set<MobileApp> installed;
    private final List<PortableAlert> alerts = new ArrayList<>();
    private final Set<AlertKind> alertsOn = EnumSet.allOf(AlertKind.class);
    private final Map<StorageKey, Long> watched = new LinkedHashMap<>();
    /* The watched items already below their level, told once each until they come back up to it. */
    private final Set<StorageKey> below = new HashSet<>();
    private final Map<StorageKey, Long> stored = new LinkedHashMap<>();
    private final List<PortablePicture> pictures = new ArrayList<>();
    private int version;
    private int nextPicture = 1;
    private long seenAt;
    /* The player who last had it in their inventory, or null when it was last in its dock. */
    @Nullable
    private UUID carrier;
    /* The Crypto Wallet's one wallet: the address and the key that spends from it, kept on the device itself. */
    private String walletAddress = "";
    private String walletKey = "";
    /* The notes app's notes, the device's clipboard and the note open; the songs its music player plays. */
    private final PortableNotebook notebook = new PortableNotebook();
    private final PortableSongs songs = new PortableSongs();
    private final PortableTuner tuner = new PortableTuner();
    private final OwnApps own = new OwnApps();
    private final PortableStoreKept store = new PortableStoreKept();
    /* Its settings, what its lock asks for, what its apps spent of its battery, and its Clock's alarms and timers. */
    private final PortableSettings settings = new PortableSettings();
    private final PortableLock lock = new PortableLock();
    private final PortableUse use = new PortableUse();
    private final PortableTimes times = new PortableTimes();
    /* Whose it is: who first carried it since it came, or since it was last erased. */
    @Nullable
    private UUID owner;
    private String ownerName = "";

    /** The alerts a device keeps; an older one goes when a new one comes past them. */
    public static final int MOST_ALERTS = 20;
    /** The items a device watches at most. */
    public static final int MOST_WATCHED = 12;
    /** The pictures a gallery keeps at most; a full one takes no more until some are deleted. */
    public static final int MOST_PICTURES = 60;
    /* How many kinds of alert there were once other mods' systems had one. */
    private static final int SYSTEMS_CAME = 6;

    PortableState(final PortableModel model) {
        this.model = model;
        this.installed = EnumSet.copyOf(MobileApp.factory(model));
    }

    public PortableModel model() {
        return model;
    }

    /** The address of the device's wallet, or empty before its Crypto Wallet made one. */
    public String walletAddress() {
        return walletAddress;
    }

    /** The key that spends from the device's wallet, or empty. */
    public String walletKey() {
        return walletKey;
    }

    /** The apps on it, in the order a home screen shows them. */
    public Set<MobileApp> installed() {
        return Collections.unmodifiableSet(installed);
    }

    /** Its alerts, the newest first. */
    public List<PortableAlert> alerts() {
        return Collections.unmodifiableList(alerts);
    }

    /** How many of its alerts its player has not seen: the badge on the alerts' icon. */
    public int unseen() {
        int count = 0;
        for (final PortableAlert alert : alerts) {
            if (!alert.seen()) {
                count++;
            }
        }
        return count;
    }

    /** The kinds of alert it takes; every one of them from the factory. */
    public Set<AlertKind> alertsOn() {
        return Collections.unmodifiableSet(alertsOn);
    }

    /** The items it watches, each with the level below which it is told, in the order they were added. */
    public Map<StorageKey, Long> watched() {
        return Collections.unmodifiableMap(watched);
    }

    /** What its own storage holds, by kind, in the order it came. */
    public Map<StorageKey, Long> stored() {
        return Collections.unmodifiableMap(stored);
    }

    /** The pictures in its gallery, the oldest first. */
    public List<PortablePicture> pictures() {
        return Collections.unmodifiableList(pictures);
    }

    /** Its notes, its clipboard and the note open on it. */
    public PortableNotebook notebook() {
        return notebook;
    }

    /** The songs on it. */
    public PortableSongs songs() {
        return songs;
    }

    /** What its Soundfoundry plays and likes. */
    public PortableTuner tuner() {
        return tuner;
    }

    /** The apps made by players on it. */
    public OwnApps own() {
        return own;
    }

    /** Takes the app made by a player that goes by {@code id} off it, with everything the app kept. */
    boolean uninstallOwn(final String id) {
        if (!own.remove(id)) {
            return false;
        }
        settings.forget(id);
        use.forget(id);
        store.forget(id);
        version++;
        return true;
    }

    /** What it keeps of its store: the apps on their way, their versions and which are on its memory card. */
    public PortableStoreKept store() {
        return store;
    }

    /** What its settings are set to. */
    public PortableSettings settings() {
        return settings;
    }

    /** What its lock asks for. */
    public PortableLock lock() {
        return lock;
    }

    /** What its apps spent of its battery since it was last full. */
    public PortableUse use() {
        return use;
    }

    /** Its Clock's alarms, timer and stopwatch. */
    public PortableTimes times() {
        return times;
    }

    /** Whether it is {@code player}'s: they first carried it since it came, or since it was last erased. */
    public boolean belongsTo(final UUID player) {
        return player.equals(owner);
    }

    /** The name of whose it is, empty before anybody carried it. */
    public String ownerName() {
        return ownerName;
    }

    /** Whether a song of {@code bytes} still fits in its storage. */
    public boolean fitsSong(final long bytes) {
        return PortableStorage.pictureWeight(model, bytes) <= free();
    }

    /** Marks a change its system shows, made to what it keeps: its notebook, its songs, its settings, its clock. */
    void changed() {
        version++;
    }

    /** What fills its room: its items, its pictures and its songs, each file weighing as one of its size does. */
    public PortableStorage.Room room() {
        long items = 0L;
        for (final long count : stored.values()) {
            items += count * PortableStorage.ITEM_WEIGHT;
        }
        long taken = 0L;
        for (final PortablePicture picture : pictures) {
            taken += PortableStorage.pictureWeight(model, picture.media().bytes());
        }
        return new PortableStorage.Room(items, taken, PortableStorage.pictureWeight(model, songs.bytes()),
                own.weight(model) + store.weight(model, installed));
    }

    /** How much of its room is taken, in thousandths of an item. */
    public long used() {
        return room().all();
    }

    /** How much of its room is free, in thousandths of an item. */
    public long free() {
        return Math.max(0L, PortableStorage.capacity(model) - used());
    }

    /** How many whole items more its storage takes. */
    public long freeItems() {
        return free() / PortableStorage.ITEM_WEIGHT;
    }

    /** The game time it was last in an inventory or in its dock. */
    public long seenAt() {
        return seenAt;
    }

    /** The player who last had it in their inventory, or null when it was last in its dock. */
    @Nullable
    public UUID carrier() {
        return carrier;
    }

    /** Counts up with every change its system shows. */
    public int version() {
        return version;
    }

    /** The device's state read back from what {@link #write} wrote; null for a device this mod no longer makes. */
    @Nullable
    static PortableState read(final CompoundTag tag, final HolderLookup.Provider registries) {
        final PortableModel model = PortableModel.byName(tag.getString("Model"));
        if (model == null) {
            return null;
        }
        final RegistryOps<Tag> ops = registries.createSerializationContext(NbtOps.INSTANCE);
        final PortableState state = new PortableState(model);
        for (final Tag app : tag.getList("Apps", Tag.TAG_STRING)) {
            final MobileApp found = MobileApp.byName(app.getAsString());
            if (found != null && found.runsOn(model)) {
                state.installed.add(found);
            }
        }
        for (final Tag alert : tag.getList("Alerts", Tag.TAG_COMPOUND)) {
            if (state.alerts.size() < MOST_ALERTS) {
                state.alerts.add(PortableAlert.read((CompoundTag) alert));
            }
        }
        if (tag.contains("AlertsOn", Tag.TAG_LIST)) {
            state.alertsOn.clear();
            for (final Tag kind : tag.getList("AlertsOn", Tag.TAG_STRING)) {
                state.alertsOn.add(AlertKind.byName(kind.getAsString()));
            }
            // A kind there was no switch for when it was saved is on, as it is on a new device.
            if (tag.getInt("AlertKinds") < SYSTEMS_CAME) {
                state.alertsOn.add(AlertKind.SYSTEMS);
            }
        }
        for (final Tag one : tag.getList("Watched", Tag.TAG_COMPOUND)) {
            final CompoundTag row = (CompoundTag) one;
            final StorageKey key = key(ops, row);
            if (key != null && state.watched.size() < MOST_WATCHED) {
                state.watched.put(key, Math.max(1L, row.getLong("Level")));
                if (row.getBoolean("Below")) {
                    state.below.add(key);
                }
            }
        }
        for (final Tag one : tag.getList("Stored", Tag.TAG_COMPOUND)) {
            final CompoundTag row = (CompoundTag) one;
            final StorageKey key = key(ops, row);
            if (key != null && row.getLong("Count") > 0L) {
                state.stored.merge(key, row.getLong("Count"), Long::sum);
            }
        }
        for (final Tag one : tag.getList("Pictures", Tag.TAG_COMPOUND)) {
            final PortablePicture picture = PortablePicture.read((CompoundTag) one);
            if (picture != null && state.pictures.size() < MOST_PICTURES) {
                state.pictures.add(picture);
            }
        }
        state.nextPicture = Math.max(1, tag.getInt("NextPicture"));
        state.seenAt = tag.getLong("SeenAt");
        state.carrier = tag.hasUUID("Carrier") ? tag.getUUID("Carrier") : null;
        state.walletAddress = tag.getString("WalletAddress");
        state.walletKey = tag.getString("WalletKey");
        state.notebook.load(tag.getCompound("Notebook"));
        state.songs.load(tag.getCompound("Music"));
        state.tuner.read(tag.getCompound("Tuner"));
        state.own.load(tag.getCompound("Own"));
        state.store.read(tag.getCompound("Store"));
        state.settings.load(tag.getCompound("Settings"));
        state.lock.load(tag.getCompound("Lock"));
        state.use.load(tag.getCompound("Use"));
        state.times.load(tag.getCompound("Times"));
        state.owner = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
        state.ownerName = tag.getString("OwnerName");
        return state;
    }

    /** It is {@code player}'s, called {@code name}, when it is nobody's yet; false when it is somebody's. */
    boolean claim(final UUID player, final String name) {
        if (owner != null) {
            return false;
        }
        owner = player;
        ownerName = name;
        version++;
        return true;
    }

    /** The state it has once erased: as it came from its maker, telling its player's game so. */
    PortableState erased() {
        final PortableState fresh = new PortableState(model);
        fresh.version = version + 1;
        fresh.seenAt = seenAt;
        fresh.carrier = carrier;
        return fresh;
    }

    /**
     * What a copy of this device's item starts with: its apps, settings, notes, pictures and songs, but neither the
     * items in its storage nor its wallet, which there is one of; and nobody's, as a device never carried is.
     */
    PortableState copied(final HolderLookup.Provider registries) {
        final PortableState again = read(write(registries), registries);
        final PortableState copy = again == null ? new PortableState(model) : again;
        copy.stored.clear();
        copy.walletAddress = "";
        copy.walletKey = "";
        copy.owner = null;
        copy.ownerName = "";
        copy.carrier = null;
        copy.seenAt = 0L;
        return copy;
    }

    /** Takes {@code app} off it; false when it is not on it, or came with it from its maker. */
    boolean uninstall(final MobileApp app) {
        if (app.fromTheFactory() || !installed.remove(app)) {
            return false;
        }
        settings.forget(app.serializedName());
        use.forget(app.serializedName());
        store.forget(app.serializedName());
        version++;
        return true;
    }

    /** Keeps the wallet {@code address}, spent with {@code key}, as the device's own; false when it has one. */
    boolean keepWallet(final String address, final String key) {
        if (!walletAddress.isEmpty()) {
            return false;
        }
        walletAddress = address;
        walletKey = key;
        version++;
        return true;
    }

    /** Puts {@code app} on it; false when it already has it or cannot have it. */
    boolean install(final MobileApp app) {
        if (!app.runsOn(model) || !installed.add(app)) {
            return false;
        }
        this.comesLast(app.serializedName());
        version++;
        return true;
    }

    /**
     * Gives the app that goes by {@code id}, new on the device, the last place on its home, every other icon keeping
     * the one it has.
     */
    void comesLast(final String id) {
        settings.arrange(HomeOrder.with(HomeOrder.of(installed, own.ids(), settings.order()), id));
    }

    /** Installs {@code app} as the store has it now, or puts that version over the one on it; false when it cannot. */
    boolean installFromStore(final MobileApp app, final String its) {
        if (!app.runsOn(model) || installed.contains(app) && store.version(app).equals(its)) {
            return false;
        }
        if (installed.add(app)) {
            this.comesLast(app.serializedName());
        }
        store.version(app, its);
        version++;
        return true;
    }

    /** Takes {@code alert} in, the newest, the oldest going past {@link #MOST_ALERTS}. */
    void deliver(final PortableAlert alert) {
        alerts.addFirst(alert);
        while (alerts.size() > MOST_ALERTS) {
            alerts.removeLast();
        }
        version++;
    }

    /** Marks every alert seen; false when none was new. */
    boolean seeAll() {
        boolean changed = false;
        for (int i = 0; i < alerts.size(); i++) {
            final PortableAlert alert = alerts.get(i);
            if (!alert.seen()) {
                alerts.set(i, alert.asSeen());
                changed = true;
            }
        }
        if (changed) {
            version++;
        }
        return changed;
    }

    /** Lets every alert go; false when there were none. */
    boolean clearAlerts() {
        if (alerts.isEmpty()) {
            return false;
        }
        alerts.clear();
        version++;
        return true;
    }

    /** Takes the kind {@code kind} of alert, or stops taking it. */
    void toggle(final AlertKind kind) {
        if (!alertsOn.remove(kind)) {
            alertsOn.add(kind);
        }
        version++;
    }

    /** Watches {@code key} at {@code level}, or moves its level; false when it watches as many as it can already. */
    boolean watch(final StorageKey key, final long level) {
        if (!watched.containsKey(key) && watched.size() >= MOST_WATCHED) {
            return false;
        }
        watched.put(key, Math.max(1L, level));
        below.remove(key);
        version++;
        return true;
    }

    /** Stops watching {@code key}; false when it did not. */
    boolean unwatch(final StorageKey key) {
        if (watched.remove(key) == null) {
            return false;
        }
        below.remove(key);
        version++;
        return true;
    }

    /**
     * Whether the network's {@code count} of the watched {@code key} has just gone below its level: true once, when
     * it goes down past it, and again only after it has come back up to it.
     */
    boolean wentBelow(final StorageKey key, final long count) {
        final Long level = watched.get(key);
        if (level == null) {
            return false;
        }
        if (count >= level) {
            below.remove(key);
            return false;
        }
        return below.add(key);
    }

    /** Puts up to {@code amount} of {@code key} into its storage, as much as its room takes; answers how much. */
    long insert(final StorageKey key, final long amount) {
        if (amount <= 0L || !key.isItem()) {
            return 0L;
        }
        final long taken = Math.min(amount, freeItems());
        if (taken > 0L) {
            stored.merge(key, taken, Long::sum);
            // What it keeps is part of what its settings say fills its room.
            version++;
        }
        return taken;
    }

    /** Takes up to {@code amount} of {@code key} out of its storage; answers how much. */
    long extract(final StorageKey key, final long amount) {
        final long held = stored.getOrDefault(key, 0L);
        final long taken = Math.max(0L, Math.min(amount, held));
        if (taken == held) {
            stored.remove(key);
        } else if (taken > 0L) {
            stored.put(key, held - taken);
        }
        if (taken > 0L) {
            version++;
        }
        return taken;
    }

    /**
     * Keeps a picture or a video its camera took, which {@code media} is, numbered after the last; null when the
     * gallery is full or its storage has no room for it.
     */
    @Nullable
    PortablePicture addPicture(final MediaId media, final PortablePicture.Take take, final byte[] thumbnail) {
        if (pictures.size() >= MOST_PICTURES || PortableStorage.pictureWeight(model, media.bytes()) > free()) {
            return null;
        }
        final PortablePicture picture = new PortablePicture(nextPicture++, media, take, false, thumbnail);
        pictures.add(picture);
        // Its settings say what fills its room, and a picture is part of that.
        version++;
        return picture;
    }

    /** The picture numbered {@code number}, or null when the gallery has none. */
    @Nullable
    PortablePicture picture(final int number) {
        for (final PortablePicture picture : pictures) {
            if (picture.number() == number) {
                return picture;
            }
        }
        return null;
    }

    /** Marks the picture numbered {@code number} as liked, or no longer; false when the gallery has none. */
    boolean likePicture(final int number) {
        for (int n = 0; n < pictures.size(); n++) {
            final PortablePicture picture = pictures.get(n);
            if (picture.number() == number) {
                pictures.set(n, picture.liked(!picture.liked()));
                return true;
            }
        }
        return false;
    }

    /** Deletes the picture numbered {@code number}; false when the gallery has none. */
    boolean deletePicture(final int number) {
        final boolean gone = pictures.removeIf(picture -> picture.number() == number);
        if (gone) {
            version++;
        }
        return gone;
    }

    /** Marks it in {@code carrier}'s inventory, or in its dock for none, at {@code now}. */
    void seen(final long now, @Nullable final UUID carrier) {
        seenAt = now;
        this.carrier = carrier;
    }

    /** The device's state as it is saved. */
    CompoundTag write(final HolderLookup.Provider registries) {
        final RegistryOps<Tag> ops = registries.createSerializationContext(NbtOps.INSTANCE);
        final CompoundTag tag = new CompoundTag();
        tag.putString("Model", model.serializedName());
        final ListTag apps = new ListTag();
        for (final MobileApp app : installed) {
            apps.add(StringTag.valueOf(app.serializedName()));
        }
        tag.put("Apps", apps);
        final ListTag saved = new ListTag();
        for (final PortableAlert alert : alerts) {
            saved.add(alert.write());
        }
        tag.put("Alerts", saved);
        final ListTag kinds = new ListTag();
        for (final AlertKind kind : alertsOn) {
            kinds.add(StringTag.valueOf(kind.serializedName()));
        }
        tag.put("AlertsOn", kinds);
        tag.putInt("AlertKinds", AlertKind.values().length);
        final ListTag watchedRows = new ListTag();
        for (final Map.Entry<StorageKey, Long> entry : watched.entrySet()) {
            final CompoundTag row = keyed(ops, entry.getKey());
            row.putLong("Level", entry.getValue());
            row.putBoolean("Below", below.contains(entry.getKey()));
            watchedRows.add(row);
        }
        tag.put("Watched", watchedRows);
        final ListTag storedRows = new ListTag();
        for (final Map.Entry<StorageKey, Long> entry : stored.entrySet()) {
            final CompoundTag row = keyed(ops, entry.getKey());
            row.putLong("Count", entry.getValue());
            storedRows.add(row);
        }
        tag.put("Stored", storedRows);
        final ListTag gallery = new ListTag();
        for (final PortablePicture picture : pictures) {
            gallery.add(picture.write());
        }
        tag.put("Pictures", gallery);
        tag.putInt("NextPicture", nextPicture);
        tag.putLong("SeenAt", seenAt);
        if (carrier != null) {
            tag.putUUID("Carrier", carrier);
        }
        if (!walletAddress.isEmpty()) {
            tag.putString("WalletAddress", walletAddress);
            tag.putString("WalletKey", walletKey);
        }
        final CompoundTag notes = new CompoundTag();
        notebook.save(notes);
        tag.put("Notebook", notes);
        final CompoundTag music = new CompoundTag();
        songs.save(music);
        tag.put("Music", music);
        tag.put("Tuner", tuner.write());
        tag.put("Own", own.write());
        tag.put("Store", store.write());
        final CompoundTag set = new CompoundTag();
        settings.save(set);
        tag.put("Settings", set);
        final CompoundTag locked = new CompoundTag();
        lock.save(locked);
        tag.put("Lock", locked);
        final CompoundTag spent = new CompoundTag();
        use.save(spent);
        tag.put("Use", spent);
        final CompoundTag clock = new CompoundTag();
        times.save(clock);
        tag.put("Times", clock);
        if (owner != null) {
            tag.putUUID("Owner", owner);
            tag.putString("OwnerName", ownerName);
        }
        return tag;
    }

    /* A row of a saved list, with the key it is about. */
    private static CompoundTag keyed(final RegistryOps<Tag> ops, final StorageKey key) {
        final CompoundTag row = new CompoundTag();
        SavedValue.written(StorageKey.CODEC.encodeStart(ops, key), JsComputers.LOGGER, "a portable's item")
                .ifPresent(written -> row.put("Key", written));
        return row;
    }

    /* The key a saved row is about, or null for one that no longer reads. */
    @Nullable
    private static StorageKey key(final RegistryOps<Tag> ops, final CompoundTag row) {
        return row.contains("Key") ? SavedValue.readOr(StorageKey.CODEC.parse(ops, row.get("Key")),
                JsComputers.LOGGER, "a portable's item", null) : null;
    }
}
