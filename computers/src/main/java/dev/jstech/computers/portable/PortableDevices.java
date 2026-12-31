/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.os.fs.RecordingFile;
import dev.jstech.computers.portable.app.OwnApp;
import dev.jstech.computers.portable.app.OwnApps;
import dev.jstech.computers.storage.SaveCopies;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.audio.media.MediaId;
import dev.jstech.core.persistence.SaveLayout;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.Nullable;

/**
 * What the save keeps of every portable device (computers/docs/design/wireless.md), by the id its item carries: its
 * apps and its alerts, what it watches, its own storage and its gallery. A device's state is made the first time it is
 * carried, with the apps it comes with, and let go when the device is lost: its item destroyed, or out of every
 * inventory too long. What was on one whose item was destroyed is kept aside for as long as a device may go unseen:
 * its item may have been copied, and the one it was copied from be in a chest or with a player who is away.
 */
public final class PortableDevices extends SavedData {

    private final Map<UUID, PortableState> devices = new HashMap<>();
    private final Map<UUID, PortableState> destroyed = new HashMap<>();
    /* The layout version of the file just read, until a copy of it is kept if it needs one; -1 with nothing to do. */
    private int readAt = -1;

    public static final String DATA_NAME = "jsc_portables";
    /** The layout the file is saved in. */
    public static final SaveLayout LAYOUT = SaveLayout.builder(JsComputers.MODID + ":portables").version(2).build();
    private static final String DEVICES = "Devices";
    /* Not in a file an earlier version saved, which reads as none destroyed. */
    private static final String DESTROYED = "Destroyed";
    private static final String ID = "Id";

    public PortableDevices() {
    }

    public static SavedData.Factory<PortableDevices> factory() {
        return new SavedData.Factory<>(PortableDevices::new, PortableDevices::load);
    }

    /** The server's store. */
    public static PortableDevices get(final MinecraftServer server) {
        final PortableDevices store = server.overworld().getDataStorage().computeIfAbsent(factory(), DATA_NAME);
        if (store.readAt >= 0) {
            // Before the first save over it, while the file is still as the other version left it.
            SaveCopies.keep(server.overworld(), DATA_NAME, LAYOUT, store.readAt);
            store.readAt = -1;
        }
        return store;
    }

    /**
     * The state of the device {@code id}, made new for one of {@code model} the first time it is asked for. One whose
     * item was destroyed and is asked for again had another item, and is as it was.
     */
    public PortableState of(final UUID id, final PortableModel model) {
        return devices.computeIfAbsent(id, key -> {
            setDirty();
            final PortableState was = destroyed.remove(key);
            return was != null ? was : new PortableState(model);
        });
    }

    /**
     * The device {@code own} is a copy of the device {@code id}: it starts with all that one has but its items and its
     * wallet, which stay with the one it was copied from.
     */
    public void separate(final UUID id, final UUID own, final HolderLookup.Provider registries) {
        final PortableState state = devices.get(id);
        if (state != null) {
            devices.put(own, state.copied(registries));
            setDirty();
        }
    }

    /** The state of the device {@code id}, or null when it has none yet. */
    @Nullable
    public PortableState find(final UUID id) {
        return devices.get(id);
    }

    /** Installs {@code app} on the device {@code id}; false when it has no state, has the app or cannot have it. */
    public boolean install(final UUID id, final MobileApp app) {
        final PortableState state = devices.get(id);
        return state != null && changed(state.install(app));
    }

    /** Puts the version {@code version} of {@code app} on the device {@code id}, over an older one if it has it. */
    public boolean installFromStore(final UUID id, final MobileApp app, final String version) {
        final PortableState state = devices.get(id);
        return state != null && changed(state.installFromStore(app, version));
    }

    /**
     * Changes what the device {@code id} keeps of its store as {@code change} does, which answers whether anything
     * changed. How far an app has come is told apart from the rest, so nothing else is told again for it.
     */
    public boolean store(final UUID id, final Predicate<PortableStoreKept> change) {
        final PortableState state = devices.get(id);
        return state != null && changed(change.test(state.store()));
    }

    /** How many devices have {@code app} on them, one of the systems' own. */
    public Map<MobileApp, Integer> installs() {
        final Map<MobileApp, Integer> installs = new EnumMap<>(MobileApp.class);
        for (final PortableState state : devices.values()) {
            for (final MobileApp app : state.installed()) {
                installs.merge(app, 1, Integer::sum);
            }
        }
        return installs;
    }

    /** Keeps the wallet {@code address}, spent with {@code key}, on the device {@code id}; false when it has one. */
    public boolean keepWallet(final UUID id, final String address, final String key) {
        final PortableState state = devices.get(id);
        return state != null && changed(state.keepWallet(address, key));
    }

    /** Takes {@code app} off the device {@code id}; false when it is not on it or came with it from its maker. */
    public boolean uninstall(final UUID id, final MobileApp app) {
        final PortableState state = devices.get(id);
        return state != null && changed(state.uninstall(app));
    }

    /** Takes the app made by a player that goes by {@code app} off the device {@code id}. */
    public boolean uninstallOwn(final UUID id, final String app) {
        final PortableState state = devices.get(id);
        return state != null && changed(state.uninstallOwn(app));
    }

    /** How many devices each app made by a player is on, by its package's name. */
    public Map<String, Integer> installsOfOwn() {
        final Map<String, Integer> installs = new HashMap<>();
        for (final PortableState state : devices.values()) {
            for (final OwnApp app : state.own().all()) {
                installs.merge(app.id(), 1, Integer::sum);
            }
        }
        return installs;
    }

    /**
     * Changes the apps made by players on the device {@code id} as {@code change} does, which answers whether anything
     * changed; its player's game is told of it when {@code told}, which what an app keeps for itself is not.
     */
    public boolean own(final UUID id, final Predicate<OwnApps> change, final boolean told) {
        final PortableState state = devices.get(id);
        if (state == null) {
            return false;
        }
        final Set<String> before = Set.copyOf(state.own().ids());
        final boolean changed = change.test(state.own());
        // An app that is new here goes after the icons that were on its home already.
        for (final String app : state.own().ids()) {
            if (!before.contains(app)) {
                state.comesLast(app);
            }
        }
        return told ? shown(state, changed) : changed(changed);
    }

    /** Gives the device {@code id} an alert; false when it has no state yet or its settings keep that app quiet. */
    public boolean deliver(final UUID id, final PortableAlert alert) {
        final PortableState state = devices.get(id);
        if (state == null || !state.settings().notifies(alert.app())) {
            return false;
        }
        state.deliver(alert);
        return changed(true);
    }

    /** Sets {@code setting} of the device {@code id} to {@code value}; false when its model has none such. */
    public boolean set(final UUID id, final MobileSetting setting, final long value) {
        final PortableState state = devices.get(id);
        return state != null && setting.on(state.model()) && shown(state, state.settings().set(setting, value));
    }

    /** Has the app named {@code app} of the device {@code id} notify, or keep quiet. */
    public boolean notify(final UUID id, final String app, final boolean on) {
        final PortableState state = devices.get(id);
        return state != null && shown(state, state.settings().notify(app, on));
    }

    /** Puts the icons of the home of the device {@code id} in the order {@code names}. */
    public boolean arrange(final UUID id, final List<String> names) {
        final PortableState state = devices.get(id);
        return state != null && shown(state, state.settings().arrange(names));
    }

    /** Has the device {@code id} ask for {@code secret} to let its lock go, or for nothing; false for a bad one. */
    public boolean setLock(final UUID id, final MobileLock kind, final String secret) {
        final PortableState state = devices.get(id);
        return state != null && MobileLock.of(state.model().system()).contains(kind)
                && shown(state, state.lock().set(kind, secret));
    }

    /** Whether {@code secret} lets the lock of the device {@code id} go at {@code now}; a wrong one is counted. */
    public boolean openLock(final UUID id, final String secret, final long now) {
        final PortableState state = devices.get(id);
        if (state == null) {
            return false;
        }
        final boolean open = state.lock().open(secret, now);
        // Right or wrong, whoever tried hears how it went.
        shown(state, true);
        return open;
    }

    /** The device {@code id} is {@code player}'s, called {@code name}, when it is nobody's yet. */
    public boolean claim(final UUID id, final UUID player, final String name) {
        final PortableState state = devices.get(id);
        return state != null && changed(state.claim(player, name));
    }

    /** Erases everything on the device {@code id}, which is then as it came from its maker, and nobody's. */
    public boolean wipe(final UUID id) {
        final PortableState state = devices.get(id);
        if (state == null) {
            return false;
        }
        devices.put(id, state.erased());
        return changed(true);
    }

    /** The app named {@code app} spent {@code millijoules} of the battery of the device {@code id}. */
    public void spend(final UUID id, final String app, final long millijoules) {
        final PortableState state = devices.get(id);
        if (state != null) {
            state.use().spend(app, millijoules);
            // Not told to its player's game each time: its Battery page asks for it.
            setDirty();
        }
    }

    /** The battery of the device {@code id} is full: what spent it is counted anew. */
    public void full(final UUID id) {
        final PortableState state = devices.get(id);
        if (state != null) {
            state.use().full();
            setDirty();
        }
    }

    /** Changes the Clock of the device {@code id} as {@code change} does, which answers whether anything changed. */
    public boolean clock(final UUID id, final Predicate<PortableTimes> change) {
        final PortableState state = devices.get(id);
        return state != null && shown(state, change.test(state.times()));
    }

    /** Marks every alert of the device {@code id} seen; false when none was new. */
    public boolean seeAll(final UUID id) {
        final PortableState state = devices.get(id);
        return state != null && changed(state.seeAll());
    }

    /** Lets every alert of the device {@code id} go; false when it had none. */
    public boolean clearAlerts(final UUID id) {
        final PortableState state = devices.get(id);
        return state != null && changed(state.clearAlerts());
    }

    /** Has the device {@code id} take the kind {@code kind} of alert, or stop taking it. */
    public void toggle(final UUID id, final AlertKind kind) {
        final PortableState state = devices.get(id);
        if (state != null) {
            state.toggle(kind);
            changed(true);
        }
    }

    /** Has the device {@code id} watch {@code key} at {@code level}; false when it cannot watch another. */
    public boolean watch(final UUID id, final StorageKey key, final long level) {
        final PortableState state = devices.get(id);
        return state != null && changed(state.watch(key, level));
    }

    /** Has the device {@code id} stop watching {@code key}. */
    public boolean unwatch(final UUID id, final StorageKey key) {
        final PortableState state = devices.get(id);
        return state != null && changed(state.unwatch(key));
    }

    /** Whether the network's {@code count} of {@code key} has just gone below the level the device {@code id} set. */
    public boolean wentBelow(final UUID id, final StorageKey key, final long count) {
        final PortableState state = devices.get(id);
        final boolean before = state != null && state.wentBelow(key, count);
        // Coming back up to the level changes what is kept as well, though nobody is told.
        setDirty();
        return before;
    }

    /** Puts up to {@code amount} of {@code key} into the device's storage; answers how much it took. */
    public long insert(final UUID id, final StorageKey key, final long amount) {
        final PortableState state = devices.get(id);
        final long taken = state == null ? 0L : state.insert(key, amount);
        changed(taken > 0L);
        return taken;
    }

    /** Takes up to {@code amount} of {@code key} out of the device's storage; answers how much. */
    public long extract(final UUID id, final StorageKey key, final long amount) {
        final PortableState state = devices.get(id);
        final long taken = state == null ? 0L : state.extract(key, amount);
        changed(taken > 0L);
        return taken;
    }

    /** Keeps a picture or a video the device's camera took; null when its gallery or its storage is full. */
    @Nullable
    public PortablePicture addPicture(final UUID id, final MediaId media, final PortablePicture.Take take,
                                      final byte[] thumbnail) {
        final PortableState state = devices.get(id);
        final PortablePicture picture = state == null ? null : state.addPicture(media, take, thumbnail);
        changed(picture != null);
        return picture;
    }

    /** Marks the device's picture numbered {@code number} as liked, or no longer; false when it has none. */
    public boolean likePicture(final UUID id, final int number) {
        final PortableState state = devices.get(id);
        return state != null && changed(state.likePicture(number));
    }

    /** Deletes the device's picture numbered {@code number}; false when it has none. */
    public boolean deletePicture(final UUID id, final int number) {
        final PortableState state = devices.get(id);
        return state != null && changed(state.deletePicture(number));
    }

    /** Marks the device {@code id} in {@code carrier}'s inventory, or in its dock for none, at {@code now}. */
    public void seen(final UUID id, final long now, @Nullable final UUID carrier) {
        final PortableState state = devices.get(id);
        if (state != null && (state.seenAt() != now || !Objects.equals(state.carrier(), carrier))) {
            state.seen(now, carrier);
            setDirty();
        }
    }

    /**
     * Lets the device {@code id} go, its item destroyed, with everything on it, which is kept aside a while; false
     * when there was nothing to let go.
     */
    public boolean erase(final UUID id) {
        final PortableState state = devices.remove(id);
        if (state != null) {
            destroyed.put(id, state);
        }
        return changed(state != null);
    }

    /**
     * Lets go every device not in an inventory nor a dock since {@code before}, and answers which they were. A device
     * holding a wallet is never let go, nor one last in the inventory of a player who is away, whom {@code online}
     * says is not on the server: it is in their inventory still. What was kept aside of a destroyed one goes by then
     * too, unless it holds a wallet.
     */
    public List<UUID> eraseUnseenSince(final long before, final Predicate<UUID> online) {
        final List<UUID> gone = new ArrayList<>();
        devices.entrySet().removeIf(entry -> {
            final PortableState state = entry.getValue();
            final boolean away = state.carrier() != null && !online.test(state.carrier());
            if (state.seenAt() < before && state.walletKey().isEmpty() && !away) {
                gone.add(entry.getKey());
                return true;
            }
            return false;
        });
        final boolean forgot = destroyed.values()
                .removeIf(state -> state.seenAt() < before && state.walletKey().isEmpty());
        changed(forgot || !gone.isEmpty());
        return gone;
    }

    /** Every device kept, by id. */
    public Map<UUID, PortableState> all() {
        return Collections.unmodifiableMap(devices);
    }

    @Override
    public CompoundTag save(final CompoundTag tag, final HolderLookup.Provider registries) {
        tag.put(DEVICES, written(devices, registries));
        tag.put(DESTROYED, written(destroyed, registries));
        return LAYOUT.stamp(tag);
    }

    private static PortableDevices load(final CompoundTag saved, final HolderLookup.Provider registries) {
        final PortableDevices store = new PortableDevices();
        store.readAt = SaveLayout.versionOf(saved);
        final CompoundTag tag = LAYOUT.read(saved);
        read(tag.getList(DEVICES, Tag.TAG_COMPOUND), store.devices, registries);
        read(tag.getList(DESTROYED, Tag.TAG_COMPOUND), store.destroyed, registries);
        return store;
    }

    /**
     * Writes the note numbered {@code number} of the device {@code id}, or a new one for -1; the number it is kept
     * under, or -1 when the device holds no more or there is no such device.
     */
    public int saveNote(final UUID id, final int number, final String title, final String text, final long day) {
        final PortableState state = devices.get(id);
        final int kept = state == null ? -1 : state.notebook().save(number, title, text, day);
        if (kept >= 0) {
            state.changed();
            setDirty();
        }
        return kept;
    }

    /** Deletes the note numbered {@code number} of the device {@code id}. */
    public boolean deleteNote(final UUID id, final int number) {
        final PortableState state = devices.get(id);
        return state != null && shown(state, state.notebook().delete(number));
    }

    /** The note numbered {@code number} is open on the device {@code id}, or none for -1, at {@code now}. */
    public boolean openNote(final UUID id, final int number, final long now) {
        final PortableState state = devices.get(id);
        return state != null && shown(state, state.notebook().open(number, now));
    }

    /** Copies {@code text} to the clipboard of the device {@code id} at {@code now}. */
    public boolean copy(final UUID id, final String text, final long now) {
        final PortableState state = devices.get(id);
        return state != null && shown(state, state.notebook().copy(text, now));
    }

    /** Puts a song on the device {@code id}, as long as its storage takes it; false when it does not. */
    public boolean addSong(final UUID id, final String fileName, final RecordingFile file) {
        final PortableState state = devices.get(id);
        return state != null && state.fitsSong(file.bytes())
                && shown(state, state.songs().add(fileName, file));
    }

    /** Deletes the song at {@code index} of the device {@code id}. */
    public boolean deleteSong(final UUID id, final int index) {
        final PortableState state = devices.get(id);
        return state != null && shown(state, state.songs().delete(index));
    }

    /** The music player of the device {@code id} is on the song at {@code index}, or none for -1. */
    public boolean selectSong(final UUID id, final int index) {
        final PortableState state = devices.get(id);
        return state != null && shown(state, state.songs().select(index));
    }

    /* A change its system shows, to a device's notebook, songs, settings, lock or clock: told and saved, if any. */
    private boolean shown(final PortableState state, final boolean changed) {
        if (changed) {
            state.changed();
        }
        return changed(changed);
    }

    /* The devices of {@code from} as a list of the file has them, each with its id. */
    private static ListTag written(final Map<UUID, PortableState> from, final HolderLookup.Provider registries) {
        final ListTag list = new ListTag();
        for (final Map.Entry<UUID, PortableState> entry : from.entrySet()) {
            final CompoundTag one = entry.getValue().write(registries);
            one.putUUID(ID, entry.getKey());
            list.add(one);
        }
        return list;
    }

    /* The devices {@link #written} wrote in {@code list}, into {@code into}, less those this mod no longer makes. */
    private static void read(final ListTag list, final Map<UUID, PortableState> into,
                             final HolderLookup.Provider registries) {
        for (final Tag element : list) {
            final CompoundTag one = (CompoundTag) element;
            final PortableState state = one.hasUUID(ID) ? PortableState.read(one, registries) : null;
            if (state != null) {
                into.put(one.getUUID(ID), state);
            }
        }
    }

    /* Marks the store to be saved when {@code changed}, and says so. */
    private boolean changed(final boolean changed) {
        if (changed) {
            setDirty();
        }
        return changed;
    }
}
