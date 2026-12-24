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
import dev.jstech.computers.identity.MachineIdentities;
import dev.jstech.computers.portable.CarriedStacks;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.core.persistence.IIdentified;
import dev.jstech.core.persistence.Identity;
import dev.jstech.core.persistence.IdentityLedger;
import dev.jstech.core.util.Loaded;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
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
 * kept, as a world loaded again keeps a computer's windows. It is let go only when its item is destroyed. An item
 * copied with its identity, by a creative player or a command, is a notebook of its own, with all the other had.
 */
public final class NotebookMachines {

    /* The machines of the notebooks on a desk or carried now, on the server and on this client. */
    private static final Map<NotebookId, NotebookBlockEntity> SERVER = new HashMap<>();
    private static final Map<NotebookId, NotebookBlockEntity> CLIENT = new HashMap<>();
    /* The stack each notebook carried on the server is, which tells it from a copy of its item. */
    private static final CarriedStacks CARRIED = new CarriedStacks(
            stack -> stack.get(ComputingComponents.NOTEBOOK_ID.get()));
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
        NeoForge.EVENT_BUS.addListener(ServerStoppedEvent.class, event -> {
            SERVER.clear();
            CARRIED.clear();
        });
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

    /**
     * A notebook's block entity came into its level: it is its notebook's machine there. On the server, one that comes
     * while another goes by its identity already is a copy, or the other is; the first keeps being found until the two
     * are told apart, as each one's first tick does.
     */
    public static void placed(final NotebookBlockEntity machine) {
        final NotebookId id = machine.notebookId();
        if (id == null || machine.getLevel() == null) {
            return;
        }
        if (machine.getLevel().isClientSide()) {
            // Told of another identity than it went by, it is found by the new one alone.
            if (CLIENT.get(id) != machine) {
                CLIENT.values().remove(machine);
                CLIENT.put(id, machine);
            }
        } else if (!anotherGoesBy(id, machine)) {
            SERVER.put(id, machine);
        }
    }

    /** Whether a machine that is not {@code machine}, on a desk or carried, goes by {@code id} on the server now. */
    public static boolean anotherGoesBy(final NotebookId id, final NotebookBlockEntity machine) {
        final NotebookBlockEntity known = SERVER.get(id);
        return known != null && known != machine && !known.isRemoved();
    }

    /** Whether notebook {@code id} is carried by a player now. */
    public static boolean isCarried(final NotebookId id) {
        final NotebookBlockEntity known = SERVER.get(id);
        return known != null && known.isCarried();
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
     * A copy of the item of a notebook that is on a desk, or in a player's inventory as another stack, is a notebook
     * of its own from now on, all the other has copied into it.
     */
    public static NotebookBlockEntity carried(final ServerPlayer player, final ItemStack stack,
                                              final NotebookBlock block) {
        final ServerLevel level = player.serverLevel();
        final NotebookId named = NotebookCarry.idOf(stack);
        final boolean copy = named != null && isCopy(level, named, stack, null);
        NotebookBlockEntity machine = named == null || copy ? null : SERVER.get(named);
        if (machine == null) {
            machine = NotebookBlockEntity.carried(block.defaultBlockState(), level);
            if (copy) {
                copyInto(machine, named, level);
            } else {
                bring(machine, named == null ? NotebookId.random() : named, level);
            }
        }
        final NotebookId id = Objects.requireNonNull(machine.notebookId());
        if (!id.equals(named)) {
            stack.set(ComputingComponents.NOTEBOOK_ID.get(), id.value());
        }
        SERVER.put(id, machine);
        CARRIED.carry(id.value(), player, stack);
        if (machine.isCarried() && machine.getLevel() instanceof ServerLevel left && left != level) {
            // Its song is the world's it is carried out of, where nobody would hear it end.
            hush(machine, left);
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
     * over to the block, or made as it comes from the factory for a notebook never used. A copy of another's item is a
     * notebook of its own, with all the other has, as one carried is.
     */
    public static void placedFrom(final NotebookBlockEntity placed, final ItemStack stack) {
        if (!(placed.getLevel() instanceof ServerLevel level)) {
            return;
        }
        final NotebookId named = NotebookCarry.idOf(stack);
        if (named != null && isCopy(level, named, stack, placed)) {
            copyInto(placed, named, level);
        } else {
            final NotebookId id = named == null ? NotebookId.random() : named;
            final NotebookBlockEntity carried = SERVER.get(id);
            if (carried != null && carried.isCarried()) {
                // The hand's machine leaves the network it was on; the block's joins it on its first tick.
                carried.leaveNetwork(level);
                placed.loadCustomOnly(carried.saveCustomOnly(level.registryAccess()), level.registryAccess());
                placed.identify(id);
            } else {
                bring(placed, id, level);
            }
            CARRIED.forget(id.value());
            if (named != null) {
                // Its block saves it from now on; as it was here is what a copy of its item is, far from this desk.
                store(level.getServer()).setAside(id.value(), written(placed, level), now(level));
            }
        }
        SERVER.put(Objects.requireNonNull(placed.notebookId()), placed);
        placed.setChanged();
    }

    /** The notebook on a desk as {@code machine} was picked up: its machine is put away until it is carried. */
    public static void pickedUp(final NotebookBlockEntity machine) {
        final NotebookId id = machine.notebookId();
        if (id != null && machine.getLevel() instanceof ServerLevel level) {
            // One not told yet from the notebook it was copied from never takes that one's place in the save.
            if (!anotherGoesBy(id, machine)) {
                store(level.getServer()).keep(id.value(), written(machine, level));
            }
            SERVER.remove(id, machine);
        }
    }

    /**
     * The notebook on a desk as {@code machine} was taken with no item left of it, as creative takes it: it goes, kept
     * aside a while for an item of it that is still about, in a chest or with a player who is away.
     */
    public static void takenWhole(final NotebookBlockEntity machine) {
        final NotebookId id = machine.notebookId();
        if (id != null && machine.getLevel() instanceof ServerLevel level) {
            if (!anotherGoesBy(id, machine)) {
                store(level.getServer()).setAside(id.value(), written(machine, level), now(level));
            }
            SERVER.remove(id, machine);
        }
    }

    /**
     * A notebook lying in the world as {@code item} is gone for good: its machine is let go, kept aside a while for a
     * copy of its item. When the notebook is on a desk, or in a player's inventory, what went was a copy.
     */
    public static void lost(final ItemEntity item) {
        final NotebookId id = NotebookCarry.idOf(item.getItem());
        if (id == null || !(item.level() instanceof ServerLevel level) || isCopy(level, id, item.getItem(), null)) {
            return;
        }
        final NotebookSaves saves = store(level.getServer());
        final NotebookBlockEntity known = SERVER.get(id);
        if (known != null) {
            // Dropped only a moment ago, its machine was not put away yet.
            putAway(known);
            saves.setAside(id.value(), written(known, level), now(level));
            SERVER.remove(id, known);
            CARRIED.forget(id.value());
        } else {
            saves.letGo(id.value(), now(level));
        }
    }

    /*
     * Puts into {@code machine} what the save keeps of notebook {@code id}, what was put aside of it when an item of
     * it was destroyed, or the parts it comes with from the factory when nothing is kept, and gives it its identity.
     */
    private static void bring(final NotebookBlockEntity machine, final NotebookId id, final ServerLevel level) {
        final NotebookSaves saves = store(level.getServer());
        final CompoundTag kept = saves.take(id.value());
        final CompoundTag saved = kept != null ? kept : saves.takeBack(id.value());
        if (saved != null) {
            machine.loadCustomOnly(saved, level.registryAccess());
        } else {
            machine.fitAtFactory();
        }
        machine.identify(id);
    }

    /*
     * Whether {@code stack}, which names notebook {@code id}, is a copy of its item: that notebook is on a desk, one in
     * a chunk not loaded now too, or is another stack, in a player's inventory now. {@code here} is the block it was
     * just set down as, if it was.
     */
    private static boolean isCopy(final ServerLevel level, final NotebookId id, final ItemStack stack,
                                  @Nullable final NotebookBlockEntity here) {
        final NotebookBlockEntity known = SERVER.get(id);
        if (known == null || known.isRemoved()) {
            return onAnUnloadedDesk(level, id);
        }
        return known != here && (!known.isCarried()
                || CARRIED.otherCarrier(level.getServer(), id.value(), stack) != null);
    }

    /*
     * Puts into {@code machine} all that notebook {@code of} has, as it is now or as it was when it was last seen, with
     * what its disks hold copied too, under identities of its own, so neither loses anything by the other. Of one
     * nothing is known of, it is a notebook as it comes from the factory.
     */
    private static void copyInto(final NotebookBlockEntity machine, final NotebookId of, final ServerLevel level) {
        final NotebookBlockEntity known = SERVER.get(of);
        final CompoundTag was = known != null ? written(known, level) : store(level.getServer()).asideOf(of.value());
        if (was == null) {
            machine.fitAtFactory();
            machine.identify(NotebookId.random());
            return;
        }
        machine.loadCustomOnly(was, level.registryAccess());
        machine.identify(of);
        machine.identified().values().forEach(IIdentified::becomeItsOwn);
    }

    /* {@code machine} as it is saved, sharing nothing with it, so what is kept does not change with it. */
    private static CompoundTag written(final NotebookBlockEntity machine, final ServerLevel level) {
        return machine.saveCustomOnly(level.registryAccess()).copy();
    }

    /* The game time what is put aside is dated by, the same in every world of the server. */
    private static long now(final ServerLevel level) {
        return level.getServer().overworld().getGameTime();
    }

    /* A machine no longer carried leaves its network and falls silent, as one whose block goes does. */
    private static void putAway(final NotebookBlockEntity machine) {
        if (machine.getLevel() instanceof ServerLevel level) {
            machine.leaveNetwork(level);
            hush(machine, level);
        }
    }

    /* What {@code machine} plays in {@code level} stops. */
    private static void hush(final NotebookBlockEntity machine, final ServerLevel level) {
        machine.musicPlayer().removed(level);
        machine.voices().silence(level);
    }

    /* Whether notebook {@code id} was last on a desk that is not loaded now, so an item that names it is a copy. */
    private static boolean onAnUnloadedDesk(final ServerLevel level, final NotebookId id) {
        final MinecraftServer server = level.getServer();
        final IdentityLedger.Holder desk = IdentityLedger.get(server)
                .holderOf(new Identity(MachineIdentities.NOTEBOOK, id.value()));
        final ServerLevel there = desk == null ? null : server.getLevel(desk.block().dimension());
        return there != null && !Loaded.at(there, desk.block().pos());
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
            putAway(machine);
            saves.keep(entry.getKey().value(), written(machine, level));
            CARRIED.forget(entry.getKey().value());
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
