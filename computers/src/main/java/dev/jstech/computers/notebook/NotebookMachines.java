/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.notebook;

import dev.jstech.computers.block.NotebookBlock;
import dev.jstech.computers.blockentity.NotebookBlockEntity;
import dev.jstech.computers.host.NotebookId;
import dev.jstech.computers.registry.ComputingComponents;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.item.ItemExpireEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * The notebooks' machines (computers/docs/design/computers.md), each by its notebook's identity: one machine for a
 * notebook, the same whether it stands on a desk or is carried. Carried, it runs while whoever carries it is on the
 * server; set down in a chest, dropped or left in the inventory of a player who went away, it is put away in the save
 * as it was and rests untouched; placed or picked up, it is handed over to the block or the hand, everything open
 * kept, as a world loaded again keeps a computer's windows. It is let go only when its item is destroyed.
 */
public final class NotebookMachines {

    /* The machines of the notebooks on a desk or carried now, on the server and on this client. */
    private static final Map<NotebookId, NotebookBlockEntity> SERVER = new HashMap<>();
    private static final Map<NotebookId, NotebookBlockEntity> CLIENT = new HashMap<>();
    /* A carried machine not ticked for this long was set down somewhere: it is put away. */
    private static final long PUT_AWAY_AFTER = 40L;
    private static final int SWEEP_EVERY = 20;
    /* How often a carried notebook's player is told what it is, in ticks. */
    private static final long MIRROR_EVERY = 5L;

    private NotebookMachines() {
    }

    /** Says what the notebooks' machines answer, once, from the mod's constructor. */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, event -> sweep(event.getServer()));
        NeoForge.EVENT_BUS.addListener(ServerStoppedEvent.class, event -> SERVER.clear());
        // Last of all, so a mod that gives the item longer to lie there is heard first.
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, ItemExpireEvent.class, event -> {
            if (event.getExtraLife() <= 0) {
                lost(event.getEntity());
            }
        });
        NeoForge.EVENT_BUS.addListener(EntityLeaveLevelEvent.class, event -> {
            if (event.getEntity() instanceof ItemEntity item
                    && item.getRemovalReason() == Entity.RemovalReason.KILLED) {
                lost(item);
            }
        });
    }

    /** The client left its world: the pictures it kept of carried notebooks go, with the level they stood in. */
    public static void clearClient() {
        CLIENT.clear();
    }

    /** The machine of notebook {@code id} when it is in {@code level} now, on a desk or carried; null otherwise. */
    @Nullable
    public static BlockEntity find(final Level level, final NotebookId id) {
        final NotebookBlockEntity machine = (level.isClientSide() ? CLIENT : SERVER).get(id);
        return machine != null && machine.getLevel() == level ? machine : null;
    }

    /** A notebook's block entity came into its level: it is its notebook's machine there. */
    public static void placed(final NotebookBlockEntity machine) {
        final NotebookId id = machine.notebookId();
        if (id != null && machine.getLevel() != null) {
            (machine.getLevel().isClientSide() ? CLIENT : SERVER).put(id, machine);
        }
    }

    /** A notebook's block entity left its level: it is no longer its notebook's machine. */
    public static void removed(final NotebookBlockEntity machine) {
        final NotebookId id = machine.notebookId();
        if (id != null) {
            SERVER.remove(id, machine);
            CLIENT.remove(id, machine);
        }
    }

    /** A carried machine changed: the save writes it next time. */
    public static void changed(final NotebookBlockEntity machine) {
        if (machine.getLevel() instanceof ServerLevel level) {
            store(level.getServer()).setDirty();
        }
    }

    /** The client's picture of a notebook carried by its player, as the server last told it. */
    public static void mirrored(final NotebookBlockEntity machine) {
        final NotebookId id = machine.notebookId();
        if (id != null) {
            CLIENT.put(id, machine);
        }
    }

    /** The client's picture of notebook {@code id}, or null when it has none. */
    @Nullable
    public static NotebookBlockEntity mirror(final NotebookId id) {
        return CLIENT.get(id);
    }

    /**
     * The notebook in {@code stack}, of {@code block}, carried by {@code player} this tick: given its identity the
     * first time, its machine taken out of the save or made as it comes from the factory, then run once this tick.
     * A notebook whose identity a machine on a desk goes by already is a copy, and gets an identity of its own.
     */
    public static NotebookBlockEntity carried(final ServerPlayer player, final ItemStack stack,
                                              final NotebookBlock block) {
        final ServerLevel level = player.serverLevel();
        NotebookId id = NotebookCarry.idOf(stack);
        final NotebookBlockEntity known = id == null ? null : SERVER.get(id);
        if (id == null || known != null && !known.isCarried() && !known.isRemoved()) {
            id = NotebookId.random();
            stack.set(ComputingComponents.NOTEBOOK_ID.get(), id.value());
        }
        NotebookBlockEntity machine = SERVER.get(id);
        if (machine == null) {
            machine = NotebookBlockEntity.carried(block.defaultBlockState(), level);
            bring(machine, id, level);
            SERVER.put(id, machine);
        }
        if (machine.carriedBy(player)) {
            machine.tickCarried(level);
            // Its player's client draws its desktop from what it is told of it, a few times a second.
            if (level.getGameTime() % MIRROR_EVERY == 0L) {
                PacketDistributor.sendToPlayer(player, new NotebookMirrorPayload(id.value(), block.model().id(),
                        machine.getUpdateTag(level.registryAccess())));
            }
        }
        return machine;
    }

    /**
     * The notebook in {@code stack} was set on a desk as {@code placed}: its machine, carried or put away, is handed
     * over to the block, or made as it comes from the factory for a notebook never used. A notebook whose identity a
     * machine on a desk goes by already is a copy, and gets an identity of its own, as one carried does.
     */
    public static void placedFrom(final NotebookBlockEntity placed, final ItemStack stack) {
        if (!(placed.getLevel() instanceof ServerLevel level)) {
            return;
        }
        NotebookId id = NotebookCarry.idOf(stack);
        final NotebookBlockEntity known = id == null ? null : SERVER.get(id);
        if (id == null || known != null && known != placed && !known.isCarried() && !known.isRemoved()) {
            id = NotebookId.random();
        }
        final NotebookBlockEntity carried = SERVER.get(id);
        if (carried != null && carried.isCarried()) {
            // The hand's machine leaves the network it was on; the block's joins it on its first tick.
            carried.leaveNetwork(level);
            placed.loadCustomOnly(carried.saveCustomOnly(level.registryAccess()), level.registryAccess());
            placed.identify(id);
        } else {
            bring(placed, id, level);
        }
        SERVER.put(id, placed);
        placed.setChanged();
    }

    /** The notebook on a desk as {@code machine} was picked up: its machine is put away until it is carried. */
    public static void pickedUp(final NotebookBlockEntity machine) {
        final NotebookId id = machine.notebookId();
        if (id != null && machine.getLevel() instanceof ServerLevel level) {
            store(level.getServer()).keep(id.value(), machine.saveCustomOnly(level.registryAccess()));
            SERVER.remove(id, machine);
        }
    }

    /** The notebook on a desk as {@code machine} was taken with no item left of it, as creative takes it: it goes. */
    public static void takenWhole(final NotebookBlockEntity machine) {
        final NotebookId id = machine.notebookId();
        if (id != null && machine.getLevel() instanceof ServerLevel level) {
            store(level.getServer()).forget(id.value());
            SERVER.remove(id, machine);
        }
    }

    /** A notebook lying in the world as {@code item} is gone for good: its machine is let go. */
    public static void lost(final ItemEntity item) {
        if (item.level() instanceof ServerLevel level) {
            final NotebookId id = NotebookCarry.idOf(item.getItem());
            if (id != null) {
                store(level.getServer()).forget(id.value());
                SERVER.remove(id);
            }
        }
    }

    /*
     * Puts into {@code machine} what the save keeps of notebook {@code id}, or the parts it comes with from the
     * factory when the save keeps nothing, and gives it its identity.
     */
    private static void bring(final NotebookBlockEntity machine, final NotebookId id, final ServerLevel level) {
        final CompoundTag saved = store(level.getServer()).take(id.value());
        if (saved != null) {
            machine.loadCustomOnly(saved, level.registryAccess());
        } else {
            machine.fitAtFactory();
        }
        machine.identify(id);
    }

    /*
     * Every second, the carried machines no one ticked for a while are put away in the save, off the network they
     * were on: set down, put in a chest or gone with a player who left.
     */
    private static void sweep(final MinecraftServer server) {
        if (server.getTickCount() % SWEEP_EVERY != 0 || SERVER.isEmpty()) {
            return;
        }
        final NotebookSaves saves = store(server);
        SERVER.entrySet().removeIf(entry -> {
            final NotebookBlockEntity machine = entry.getValue();
            if (!machine.isCarried() || !(machine.getLevel() instanceof ServerLevel level)
                    || level.getGameTime() - machine.carriedTick() <= PUT_AWAY_AFTER) {
                return false;
            }
            machine.leaveNetwork(level);
            saves.keep(entry.getKey().value(), machine.saveCustomOnly(level.registryAccess()));
            return true;
        });
    }

    /* The save's store, told where the carried machines come from when the world is saved. */
    private static NotebookSaves store(final MinecraftServer server) {
        final NotebookSaves saves = NotebookSaves.get(server);
        saves.carriedFrom(NotebookMachines::carriedNow);
        return saves;
    }

    /* The machines carried now, each as it stands. */
    private static Map<UUID, CompoundTag> carriedNow(final HolderLookup.Provider registries) {
        final Map<UUID, CompoundTag> out = new HashMap<>();
        SERVER.forEach((id, machine) -> {
            if (machine.isCarried()) {
                out.put(id.value(), machine.saveCustomOnly(registries));
            }
        });
        return out;
    }
}
