/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.identity;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.cluster.ClusterBook;
import dev.jstech.computers.item.ServerItem;
import dev.jstech.computers.os.disk.DiskPartitions;
import dev.jstech.computers.os.disk.PartitionTable;
import dev.jstech.computers.os.fs.DiskFileStore;
import dev.jstech.computers.rack.ServerConsoles;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.storage.StorageVolumes;
import dev.jstech.core.persistence.IIdentified;
import dev.jstech.core.persistence.Identity;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.Nullable;

/**
 * What in a computer has an identity that only one thing in the world may have
 * (computers/docs/design/implementation.md): a rack server's node on the network and its session, a disk's volumes
 * and files, a computer's own node and a Mainframe's network. A server or a disk copied with a creative player's
 * middle click carries the ids of the one it was copied from; told apart, the copy keeps everything it holds, under
 * ids of its own.
 */
public final class MachineIdentities {

    /** A machine's node on the network: a rack server's, or a computer's that stands on its own. */
    public static final ResourceLocation NODE = kind("node");
    /** The network a Mainframe lays down. */
    public static final ResourceLocation NETWORK = kind("network");
    /** The notebook a notebook's machine is, on a desk; one carried is in no block, and in no book. */
    public static final ResourceLocation NOTEBOOK = kind("notebook");
    private static final ResourceLocation SESSION = kind("server_session");
    private static final ResourceLocation VOLUME = kind("disk_volume");
    private static final ResourceLocation FILES = kind("disk_files");
    /** The first place a holder numbers its disks from, its machines' places all below it. */
    public static final int DISKS = 1_000;
    /** The first place a computer numbers the discs and sticks in its front from, past any disk's. */
    public static final int FRONT_MEDIA = 2_000;

    private MachineIdentities() {
    }

    /**
     * What a block that is one node of its network and nothing else holds: the node {@code node} gives, drawn anew by
     * {@code another} when the block turns out to be a copy; nothing while it gives null, having drawn none.
     */
    public static Map<Integer, IIdentified> node(final Supplier<NodeUuid> node, final Runnable another) {
        return node.get() == null ? Map.of() : Map.of(0, new Node(node, another));
    }

    /** The rack server in {@code stack}, {@code changed} told once it has become a server of its own. */
    public static IIdentified server(final ItemStack stack, final Runnable changed) {
        return new Server(stack, changed);
    }

    /**
     * The disk, disc or stick in {@code stack}, {@code changed} told once it has become a disk of its own: its open
     * volume and files, and those of each partition that is not open.
     */
    public static IIdentified disk(final ItemStack stack, final Runnable changed) {
        return new Disk(stack, changed);
    }

    /** Whether {@code stack} is a disk, a disc or a stick something was written to, which its ids tell. */
    public static boolean isWrittenDisk(final ItemStack stack) {
        return stack.has(ComputingComponents.DISK_VOLUME.get()) || stack.has(ComputingComponents.FILES_ID.get())
                || stack.has(ComputingComponents.PARTITION_TABLE.get());
    }

    /**
     * Puts each written disk of {@code disks} in {@code into}, its place its number in the list counted from {@code
     * first}.
     */
    public static void disks(final Map<Integer, IIdentified> into, final List<ItemStack> disks, final int first,
                             final Runnable changed) {
        for (int i = 0; i < disks.size(); i++) {
            if (isWrittenDisk(disks.get(i))) {
                into.put(first + i, disk(disks.get(i), changed));
            }
        }
    }

    /**
     * Makes the written medium {@code stack} one of its own when {@code carrier} has another of the same ids before
     * it, as a creative player's middle click leaves two of one stick side by side: from then on what is written on
     * one, or wiped off it, stays off the other.
     */
    public static void tellApart(final Container carrier, final ItemStack stack) {
        if (!isWrittenDisk(stack)) {
            return;
        }
        final IIdentified own = disk(stack, carrier::setChanged);
        final List<Identity> ids = own.identities();
        for (int slot = 0; slot < carrier.getContainerSize(); slot++) {
            final ItemStack other = carrier.getItem(slot);
            if (other == stack) {
                return;
            }
            if (isWrittenDisk(other) && !Collections.disjoint(ids, disk(other, carrier::setChanged).identities())) {
                own.becomeItsOwn();
                return;
            }
        }
    }

    private static ResourceLocation kind(final String path) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, path);
    }

    private static void add(final List<Identity> into, final ResourceLocation kind, final ItemStack stack,
                            final Supplier<? extends DataComponentType<UUID>> component) {
        final UUID id = stack.get(component.get());
        if (id != null) {
            into.add(new Identity(kind, id));
        }
    }

    /* The same of what a closed partition's components say: null when they do not name it, empty when they unset it. */
    private static void add(final List<Identity> into, final ResourceLocation kind,
                            final @Nullable Optional<? extends UUID> id) {
        if (id != null && id.isPresent()) {
            into.add(new Identity(kind, id.get()));
        }
    }

    private record Node(Supplier<NodeUuid> node, Runnable another) implements IIdentified {

        @Override
        public List<Identity> identities() {
            final NodeUuid now = node.get();
            return now == null ? List.of() : List.of(new Identity(NODE, now.value()));
        }

        @Override
        public void becomeItsOwn() {
            another.run();
        }
    }

    private record Server(ItemStack stack, Runnable changed) implements IIdentified {

        @Override
        public List<Identity> identities() {
            final List<Identity> out = new ArrayList<>(2);
            if (stack.getItem() instanceof ServerItem) {
                add(out, NODE, stack, ComputingComponents.SERVER_NODE_UUID);
                add(out, SESSION, stack, ComputingComponents.SERVER_CONSOLE_ID);
            }
            return out;
        }

        @Override
        public void becomeItsOwn() {
            final UUID was = stack.get(ComputingComponents.SERVER_NODE_UUID.get());
            if (was != null) {
                final UUID now = UUID.randomUUID();
                stack.set(ComputingComponents.SERVER_NODE_UUID.get(), now);
                final MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
                if (server != null) {
                    ClusterBook.renewed(server, new NodeUuid(was), new NodeUuid(now));
                }
            }
            ServerConsoles.separate(stack);
            changed.run();
        }
    }

    private record Disk(ItemStack stack, Runnable changed) implements IIdentified {

        @Override
        public List<Identity> identities() {
            final List<Identity> out = new ArrayList<>(2);
            add(out, VOLUME, stack, ComputingComponents.DISK_VOLUME);
            add(out, FILES, stack, ComputingComponents.FILES_ID);
            // What its closed partitions hold is kept with its table, each in components of its own.
            final PartitionTable table = stack.get(ComputingComponents.PARTITION_TABLE.get());
            if (table != null) {
                for (final PartitionTable.Held closed : table.held()) {
                    add(out, VOLUME, closed.data().get(ComputingComponents.DISK_VOLUME.get()));
                    add(out, FILES, closed.data().get(ComputingComponents.FILES_ID.get()));
                }
            }
            return out;
        }

        @Override
        public void becomeItsOwn() {
            final MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
            if (server == null) {
                return;
            }
            final StorageVolumes volumes = StorageVolumes.get(server);
            final DiskFileStore files = DiskFileStore.get(server);
            separate(stack, volumes, files, server);
            final PartitionTable table = stack.get(ComputingComponents.PARTITION_TABLE.get());
            if (table != null) {
                for (final PartitionTable.Held closed : table.held()) {
                    final ItemStack volume = DiskPartitions.view(stack, closed.number());
                    separate(volume, volumes, files, server);
                    DiskPartitions.commit(stack, volume);
                }
            }
            changed.run();
        }

        /* Gives one volume, the disk itself or a closed partition's view, ids of its own over copies of what it has. */
        private static void separate(final ItemStack volume, final StorageVolumes volumes, final DiskFileStore files,
                                     final MinecraftServer server) {
            final UUID items = volume.get(ComputingComponents.DISK_VOLUME.get());
            if (items != null) {
                volume.set(ComputingComponents.DISK_VOLUME.get(), volumes.copyOf(items, server.registryAccess()));
            }
            final UUID written = volume.get(ComputingComponents.FILES_ID.get());
            if (written != null) {
                volume.set(ComputingComponents.FILES_ID.get(), files.copyOf(written));
            }
        }
    }
}
