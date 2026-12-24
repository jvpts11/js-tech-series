/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.rack;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.core.persistence.SaveFiles;
import dev.jstech.core.persistence.SaveLayout;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.Nullable;

/**
 * What every rack server's machine keeps (its console, its installed programs, its services' state and the programs it
 * runs), by the id its Server item carries, in one save-wide store. The machine still moves between racks with its
 * item, as it always did; only its session no longer rides on the item, where it went into the chunk and to every
 * player who opened the rack, past what one packet carries.
 *
 * <p>Lives on the overworld's data storage, so a server finds its machine in any dimension. A Server item that is
 * destroyed leaves its session behind; that leak is small and accepted, as a disk's files' is.
 *
 * <p>A rack writes its machines' sessions here as its chunk is saved, which is after the overworld's data storage was;
 * the Core writes the storage again once a dimension's chunks are, so a world closed at once loses nothing.
 */
public final class ServerConsoles extends SavedData {

    private final Map<UUID, CompoundTag> consoles = new HashMap<>();
    /** The version a newer mod saved the file in, until its copy is kept; 0 when none did. */
    private int newer;

    public static final String DATA_NAME = "jsc_server_consoles";
    /** The layout the file is saved in. */
    public static final SaveLayout LAYOUT = SaveLayout.builder(JsComputers.MODID + ":server_consoles").version(2)
            .build();
    /* The key the disk a machine boots from is kept under in its session, as the rack writes it. */
    private static final String BOOT_DISK = "BootDiskSlot";
    /* And the one its system's name is, as the system writes it. */
    private static final String COMPUTER_NAME = "ComputerName";

    public ServerConsoles() {
    }

    public static SavedData.Factory<ServerConsoles> factory() {
        return new SavedData.Factory<>(ServerConsoles::new, ServerConsoles::load);
    }

    public static ServerConsoles get(final MinecraftServer server) {
        final ServerConsoles store = server.overworld().getDataStorage().computeIfAbsent(factory(), DATA_NAME);
        if (store.newer > 0) {
            SaveFiles.keepNewerCopy(server.overworld(), DATA_NAME, store.newer);
            store.newer = 0;
        }
        return store;
    }

    /**
     * The session the machine of the Server item {@code server} keeps; null for a machine never started, and off the
     * server's thread, where there is none to read. It is read, never changed: {@link #write} replaces it.
     */
    @Nullable
    public static CompoundTag of(final ItemStack server) {
        final ServerConsoles store = store();
        if (store == null || server.isEmpty()) {
            return null;
        }
        // A server saved while its session rode on it hands the session to the world's save the first time it is read.
        final CompoundTag carried = server.get(ComputingComponents.SERVER_CONSOLE.get());
        if (carried != null) {
            write(server, carried);
        }
        final UUID id = server.get(ComputingComponents.SERVER_CONSOLE_ID.get());
        return id == null ? null : store.consoles.get(id);
    }

    /**
     * Keeps {@code console} as the session of the machine of the Server item {@code server}, and the disk it boots from
     * on the item, for the rack's screen. Off the server's thread (a player copying the block) nothing is kept.
     */
    public static void write(final ItemStack server, final CompoundTag console) {
        final ServerConsoles store = store();
        if (store == null || server.isEmpty()) {
            return;
        }
        server.remove(ComputingComponents.SERVER_CONSOLE.get());
        UUID id = server.get(ComputingComponents.SERVER_CONSOLE_ID.get());
        if (id == null) {
            id = UUID.randomUUID();
            server.set(ComputingComponents.SERVER_CONSOLE_ID.get(), id);
        }
        final int boot = console.contains(BOOT_DISK) ? console.getInt(BOOT_DISK) : -1;
        if (!Objects.equals(server.get(ComputingComponents.SERVER_BOOT_DISK.get()), boot)) {
            server.set(ComputingComponents.SERVER_BOOT_DISK.get(), boot);
        }
        // A rack's chunk is saved more than once as the world closes: a session that has not changed is not new.
        if (!console.equals(store.consoles.put(id, console))) {
            store.setDirty();
        }
    }

    /**
     * The machine of the Server item {@code server} was named {@code name} on the bench, or its name taken off: its
     * system goes by the same, or the name it kept would come back with it.
     */
    public static void renamed(final ItemStack server, final String name) {
        final CompoundTag kept = of(server);
        if (kept == null || kept.getString(COMPUTER_NAME).equals(name)) {
            return;
        }
        final CompoundTag session = kept.copy();
        session.putString(COMPUTER_NAME, name);
        write(server, session);
    }

    /**
     * Gives the machine of the Server item {@code server}, a copy of another, a session of its own that starts as the
     * one the two shared is now. Nothing for a machine that keeps none yet.
     */
    public static void separate(final ItemStack server) {
        final ServerConsoles store = store();
        final UUID shared = server.get(ComputingComponents.SERVER_CONSOLE_ID.get());
        if (store == null || shared == null) {
            return;
        }
        final UUID own = UUID.randomUUID();
        final CompoundTag session = store.consoles.get(shared);
        if (session != null) {
            store.consoles.put(own, session.copy());
            store.setDirty();
        }
        server.set(ComputingComponents.SERVER_CONSOLE_ID.get(), own);
    }

    /**
     * The drive among the machine's the Server item {@code server}'s firmware was last told to boot from, -1 for none;
     * on either side, as the item says.
     */
    public static int bootDisk(final ItemStack server) {
        final Integer chosen = server.get(ComputingComponents.SERVER_BOOT_DISK.get());
        if (chosen != null) {
            return chosen;
        }
        final CompoundTag carried = server.get(ComputingComponents.SERVER_CONSOLE.get());
        return carried != null && carried.contains(BOOT_DISK) ? carried.getInt(BOOT_DISK) : -1;
    }

    /** How many machines keep a session here. For tests. */
    public int count() {
        return consoles.size();
    }

    @Override
    public CompoundTag save(final CompoundTag tag, final HolderLookup.Provider registries) {
        final ListTag list = new ListTag();
        for (final Map.Entry<UUID, CompoundTag> console : consoles.entrySet()) {
            final CompoundTag one = new CompoundTag();
            one.putUUID("Id", console.getKey());
            one.put("Console", console.getValue());
            list.add(one);
        }
        tag.put("Consoles", list);
        return LAYOUT.stamp(tag);
    }

    private static ServerConsoles load(final CompoundTag saved, final HolderLookup.Provider registries) {
        final ServerConsoles store = new ServerConsoles();
        final int found = SaveLayout.versionOf(saved);
        if (LAYOUT.isNewer(found)) {
            store.newer = found;
        }
        final CompoundTag tag = LAYOUT.read(saved);
        for (final Tag element : tag.getList("Consoles", Tag.TAG_COMPOUND)) {
            final CompoundTag one = (CompoundTag) element;
            if (one.hasUUID("Id") && one.contains("Console", Tag.TAG_COMPOUND)) {
                store.consoles.put(one.getUUID("Id"), one.getCompound("Console"));
            }
        }
        if (found < LAYOUT.version()) {
            store.setDirty(); // written again at the next save, in today's layout
        }
        return store;
    }

    /* The running server's store, or null off the server's thread. */
    @Nullable
    private static ServerConsoles store() {
        final MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        return server != null && server.isSameThread() ? get(server) : null;
    }
}
