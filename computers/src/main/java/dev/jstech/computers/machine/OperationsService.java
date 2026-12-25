/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.advancement.Acting;
import dev.jstech.computers.advancement.JscEvents;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.crafting.PatternsByName;
import dev.jstech.computers.engine.CraftRequest;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.engine.EngineVerb;
import dev.jstech.computers.neural.IqlAiRunner;
import dev.jstech.computers.neural.NeuralMachines;
import dev.jstech.computers.neural.NeuralWork;
import dev.jstech.computers.operation.DataHandoff;
import dev.jstech.computers.operation.HandLocks;
import dev.jstech.computers.operation.INetworkOperation;
import dev.jstech.computers.operation.InTransit;
import dev.jstech.computers.operation.IndexUpkeep;
import dev.jstech.computers.operation.ManualLocking;
import dev.jstech.computers.operation.MoveLabels;
import dev.jstech.computers.operation.NetworkInsertOperation;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.operation.payload.terminal.TerminalHosts;
import dev.jstech.computers.program.IqlEngine;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.program.cli.ICliNetwork;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.program.iql.IqlAiStatement;
import dev.jstech.computers.program.iql.IqlLifecycle;
import dev.jstech.computers.program.iql.IqlOperation;
import dev.jstech.computers.program.iql.IqlVerb;
import dev.jstech.computers.storage.LocalStore;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.computers.wan.FederatedSends;
import dev.jstech.computers.wan.FederatedSupply;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.util.ShortId;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

/**
 * Asking a machine's network to move and make things, and seeing what is in flight.
 *
 * <p>This changes the world rather than reading it, and it does so through exactly the doors the Network Interactor
 * and the prompt use, so whatever they check is checked here too. Every ask is signed with who made it, because a
 * base can have a dozen programs and players asking at once. A refusal is an answer, not an error: the network may
 * have no Mainframe running, or nothing that makes the thing.
 */
@TextHolder
public final class OperationsService {

    private final IComputerTerminalHost terminal;
    private final ServerLevel level;
    /** The network as the machine's shell reads it. */
    private final ICliNetwork network;
    /** The short id of the Operation the last ask set going, which a program waits on by it; empty for none. */
    private String lastStarted = "";
    /** The whole id of the same, which a statement asking more of it reads without taking it; null for none. */
    @Nullable
    private UUID lastStartedId;

    /* The refusals a statement of the network's language can meet as well, so it answers them in the same words. */
    static final TextKey UNKNOWN_ITEM = TextKey.of("jsc.service.operations.unknown_item", "unknown item: %s");
    static final TextKey NO_MAINFRAME =
            TextKey.of("jsc.service.operations.no_mainframe", "the network has no running Mainframe");
    private static final TextKey NO_NETWORK =
            TextKey.of("jsc.service.operations.no_network", "this machine is on no network");
    static final TextKey SELECT_FAILED =
            TextKey.of("jsc.service.operations.select_failed", "could not start the SELECT");
    private static final TextKey SELECT_QUEUED =
            TextKey.of("jsc.service.operations.select_queued", "SELECT queued: %s %s -> local storage");
    private static final TextKey HOLDS_NONE =
            TextKey.of("jsc.service.operations.holds_none", "this computer holds no %s");
    private static final TextKey NOTHING_TO_PUSH =
            TextKey.of("jsc.service.operations.nothing_to_push", "nothing to push");
    private static final TextKey NOTHING_TO_SEND =
            TextKey.of("jsc.service.operations.nothing_to_send", "send at least one");
    private static final TextKey INSERT_QUEUED =
            TextKey.of("jsc.service.operations.insert_queued", "INSERT queued: %s %s -> network");
    private static final TextKey NO_PATTERN = TextKey.of("jsc.service.operations.no_pattern", "no pattern crafts %s");
    private static final TextKey CRAFT_QUEUED =
            TextKey.of("jsc.service.operations.craft_queued", "CRAFT queued: %s %s");
    private static final TextKey NOBODY_HERE = TextKey.of("jsc.service.operations.nobody_here",
            "nobody is at this machine; ask for it '--to local' instead");
    private static final TextKey TO_HAND_QUEUED =
            TextKey.of("jsc.service.operations.to_hand_queued", "SELECT queued: %s %s -> your inventory");
    private static final TextKey NOBODY_TO_TAKE =
            TextKey.of("jsc.service.operations.nobody_to_take", "nobody is at this machine to take anything from");
    private static final TextKey HOLDING_NOTHING =
            TextKey.of("jsc.service.operations.holding_nothing", "you are holding nothing");
    private static final TextKey NO_ROOM_FOR =
            TextKey.of("jsc.service.operations.no_room_for", "the network has no room for %s");
    private static final TextKey NOTHING_IN_HAND =
            TextKey.of("jsc.service.operations.nothing_in_hand", "there is nothing in your hand to store");
    // INSERT ... FROM INVENTORY: what the player typing carries, into the network.
    private static final TextKey CARRYING_NONE =
            TextKey.of("jsc.service.operations.carrying_none", "you carry no %s");
    private static final TextKey NOTHING_TO_INSERT = TextKey.of("jsc.service.operations.nothing_to_insert",
            "nothing in your inventory to put in; * leaves out the hotbar, the armour and the off hand");
    private static final TextKey INSERT_KINDS_QUEUED = TextKey.of("jsc.service.operations.insert_kinds_queued",
            "INSERT queued: %s items of %s kinds from your inventory -> network");
    private static final TextKey INSERT_KINDS_HELD_QUEUED =
            TextKey.of("jsc.service.operations.insert_kinds_held_queued",
                    "INSERT queued: %s items of %s kinds from this computer -> network");
    private static final TextKey NOBODY_TO_HAND = TextKey.of("jsc.service.operations.nobody_to_hand",
            "nobody is at this machine to hand anything to");
    private static final TextKey HOLDS_NOTHING_TO_HAND = TextKey.of("jsc.service.operations.holds_nothing_to_hand",
            "this computer holds nothing to hand you; a SELECT brings things here from the network");
    private static final TextKey NO_ROOM_TO_HAND = TextKey.of("jsc.service.operations.no_room_to_hand",
            "your inventory has no room: it stays in this computer");
    private static final TextKey MOVED_TO_INVENTORY = TextKey.of("jsc.service.operations.moved_to_inventory",
            "MOVE: %s %s from this computer -> your inventory");
    private static final TextKey MOVED_KINDS_TO_INVENTORY =
            TextKey.of("jsc.service.operations.moved_kinds_to_inventory",
                    "MOVE: %s items of %s kinds from this computer -> your inventory");
    private static final TextKey MOVED_SOME_TO_INVENTORY = TextKey.of("jsc.service.operations.moved_some_to_inventory",
            "MOVE: %s %s from this computer -> your inventory; the rest stays here, for want of room");
    private static final TextKey MOVED_KINDS_SOME_TO_INVENTORY =
            TextKey.of("jsc.service.operations.moved_kinds_some_to_inventory",
                    "MOVE: %s items of %s kinds from this computer -> your inventory; the rest stays here, "
                            + "for want of room");
    private static final TextKey NOBODY_TO_FILL =
            TextKey.of("jsc.service.operations.nobody_to_fill", "nobody is at this machine to fill anything for");
    private static final TextKey NOTHING_TO_FILL =
            TextKey.of("jsc.service.operations.nothing_to_fill", "you are holding nothing to fill");
    private static final TextKey NO_FLUID =
            TextKey.of("jsc.service.operations.no_fluid", "the network holds no fluid called \"%s\"");
    private static final TextKey FILLING =
            TextKey.of("jsc.service.operations.filling", "SELECT queued: filling with %s");
    private static final TextKey TAKES_NONE =
            TextKey.of("jsc.service.operations.takes_none", "what you are holding takes none of it");
    private static final TextKey DOES_NOT_HOLD =
            TextKey.of("jsc.service.operations.does_not_hold", "what you are holding does not hold %s");
    private static final TextKey LOCK_HELD = TextKey.of("jsc.service.operations.lock_held",
            "LOCK held %s %s (concurrent operations will wait)");
    private static final TextKey UNLOCKED = TextKey.of("jsc.service.operations.unlocked", "UNLOCK released %s %s");
    private static final TextKey MAINFRAME_ONLY =
            TextKey.of("jsc.service.operations.mainframe_only", "maintenance runs on the Mainframe only");
    private static final TextKey ANALYZED =
            TextKey.of("jsc.service.operations.analyzed", "ANALYZE complete - %s types reconciled");
    private static final TextKey REINDEXING =
            TextKey.of("jsc.service.operations.reindexing", "REINDEX started - rebuilding the catalog from disks");
    private static final TextKey VACUUMED_ONE =
            TextKey.of("jsc.service.operations.vacuumed_one", "VACUUM freed %s ghost entry");
    private static final TextKey VACUUMED_MANY =
            TextKey.of("jsc.service.operations.vacuumed_many", "VACUUM freed %s ghost entries");
    private static final TextKey UNKNOWN_MAINTENANCE =
            TextKey.of("jsc.service.operations.unknown_maintenance", "unknown maintenance action: %s");
    private static final TextKey CANCEL_USAGE =
            TextKey.of("jsc.service.operations.cancel_usage", "usage: cancel <id>   (see 'ops')");
    private static final TextKey ALREADY_SETTLED =
            TextKey.of("jsc.service.operations.already_settled", "operation %s has already settled");
    private static final TextKey CANCELLED = TextKey.of("jsc.service.operations.cancelled", "cancelled %s %s");
    private static final TextKey NOT_IN_FLIGHT =
            TextKey.of("jsc.service.operations.not_in_flight", "no operation %s in flight (see 'ops')");
    private static final TextKey CANCELLED_MANY = TextKey.of("jsc.service.operations.cancelled_many",
            "cancelled %s operations");
    private static final TextKey NOTHING_TO_CANCEL = TextKey.of("jsc.service.operations.nothing_to_cancel",
            "no operation in flight matches; QUERY operations lists them");
    private static final TextKey NO_PRIORITY =
            TextKey.of("jsc.service.operations.no_priority", "no such priority: %s");
    private static final TextKey WHICH_OPERATION =
            TextKey.of("jsc.service.operations.which_operation", "which operation?");
    private static final TextKey NOW_AT = TextKey.of("jsc.service.operations.now_at", "%s is now %s");
    private static final TextKey NOT_RUNNING =
            TextKey.of("jsc.service.operations.not_running", "no operation %s is still running");
    private static final TextKey ALL = TextKey.of("jsc.service.operations.all", "all");

    public OperationsService(final IComputerTerminalHost terminal, final ServerLevel level,
                             final ICliNetwork network) {
        this.terminal = terminal;
        this.level = level;
        this.network = network;
    }

    /** Credits whoever works this machine with a program of theirs having set an Operation going. */
    public void creditProgram() {
        if (this.terminal instanceof BlockEntity machine) {
            JscEvents.awardOperator(machine, JscEvents.SIGMA_OPERATION);
        }
    }

    /** Whether the machine is on a network at all. */
    public boolean onNetwork() {
        return this.network.onNetwork();
    }

    /**
     * The short id of the Operation the last ask on this machine set going, which a program that asked waits on with
     * {@code Operations.OnSettled}; taken once, so an ask that sets nothing going answers with none.
     */
    public String takeLastStarted() {
        final String started = this.lastStarted;
        this.lastStarted = "";
        return started;
    }

    /** The whole id of the Operation the last ask set going, left for the program to take; null for none. */
    @Nullable
    public UUID lastStartedId() {
        return this.lastStartedId;
    }

    /**
     * Asks one of the AI's statements of the network (computers/docs/design/ai.md), a SAMPLE, a TRAIN, an INFER, a
     * LOAD or an UNLOAD, through the AI's door, with a path with no host in it on this machine's own disks.
     */
    public ICliComputer.OpResult ai(final IqlAiStatement statement, final String label) {
        final MainframeBlockEntity mainframe = this.mainframe();
        if (mainframe == null) {
            return ICliComputer.OpResult.fail(NO_MAINFRAME);
        }
        final NodeUuid here = this.terminal instanceof IOsHost machine ? machine.nodeUuid() : null;
        final NeuralWork.Outcome done = IqlAiRunner.run(mainframe, statement, here, label);
        if (done.operation() != null) {
            this.started(done.operation().operationId());
        }
        return done.ok() ? ICliComputer.OpResult.ok(done.said()) : ICliComputer.OpResult.fail(done.said());
    }

    /** Asks the network to bring an item into the machine's own storage. */
    public ICliComputer.OpResult pull(final String item, final long amount, final String requester) {
        return this.select(item, amount, requester);
    }

    /** Asks the network to take an item from the machine's own storage. */
    public ICliComputer.OpResult push(final String item, final long amount, final String requester) {
        return this.insert(item, amount, OperationPriority.DEFAULT, requester);
    }

    /**
     * Brings an item out of the network and into this machine's own storage.
     *
     * @param origin what to put on the row of the network's log, from {@link MoveLabels}
     */
    public ICliComputer.OpResult select(final String item, final long quantity, final String origin) {
        final StorageKey key = this.keyNamed(item);
        if (key == null) {
            return ICliComputer.OpResult.fail(UNKNOWN_ITEM.with(item));
        }
        final MainframeBlockEntity mainframe = this.mainframe();
        if (mainframe == null) {
            return ICliComputer.OpResult.fail(NO_MAINFRAME);
        }
        final var op = mainframe.networkOperations().pull(key, demand(quantity), this.terminal.localStorage(),
                this.terminal.originLabel(origin));
        if (op == null) {
            return ICliComputer.OpResult.fail(SELECT_FAILED);
        }
        this.started(op.operationId());
        op.abortWhen(this.hostGone());
        return ICliComputer.OpResult.ok(SELECT_QUEUED.with(qtyLabel(quantity), key.displayName().getString()));
    }

    /**
     * Puts an item this machine holds into the network.
     *
     * <p>What is taken out of the machine's own storage is put back when nothing carries it away: no dispatcher to
     * take it, or an Operation that settled without moving all of it. Nothing is lost on the way.
     */
    public ICliComputer.OpResult insert(final String item, final long quantity, final OperationPriority priority,
                                        final String origin) {
        final StorageKey key = this.keyNamed(item);
        if (key == null) {
            return ICliComputer.OpResult.fail(UNKNOWN_ITEM.with(item));
        }
        final long held = this.terminal.localStore().count(key);
        if (held <= 0L) {
            return ICliComputer.OpResult.fail(HOLDS_NONE.with(key.displayName().getString()));
        }
        if (this.mainframe() == null) {
            return ICliComputer.OpResult.fail(NO_MAINFRAME);
        }
        final long taken = this.pushed(key, Math.min(demand(quantity), held), priority, origin);
        return taken <= 0L ? ICliComputer.OpResult.fail(NOTHING_TO_PUSH)
                : ICliComputer.OpResult.ok(INSERT_QUEUED.with(taken, key.displayName().getString()));
    }

    /**
     * Puts every item of the kinds {@code keys} this machine holds into the network, an Operation a kind, each as
     * {@link #insert} puts one.
     */
    public ICliComputer.OpResult insertKinds(final List<StorageKey> keys, final OperationPriority priority,
                                             final String origin) {
        if (this.mainframe() == null) {
            return ICliComputer.OpResult.fail(NO_MAINFRAME);
        }
        long items = 0L;
        int kinds = 0;
        for (final StorageKey key : keys) {
            final long taken = this.pushed(key, this.terminal.localStore().count(key), priority, origin);
            items += taken;
            kinds += taken > 0L ? 1 : 0;
        }
        return kinds == 0 ? ICliComputer.OpResult.fail(NOTHING_TO_PUSH)
                : ICliComputer.OpResult.ok(INSERT_KINDS_HELD_QUEUED.with(items, kinds));
    }

    /** Asks the network to make an item, at the default priority. */
    public ICliComputer.OpResult craft(final String item, final long quantity, final String origin) {
        return this.craft(item, quantity, OperationPriority.DEFAULT, origin);
    }

    /** Asks the network to make an item, at the priority given. */
    public ICliComputer.OpResult craft(final String item, final long quantity, final OperationPriority priority,
                                       final String origin) {
        final StorageKey key = this.keyNamed(item);
        if (key == null) {
            return ICliComputer.OpResult.fail(UNKNOWN_ITEM.with(item));
        }
        return this.craft(key, quantity, priority, origin);
    }

    /**
     * Asks the network to make what its pattern named {@code pattern} makes, at the priority given: the way to ask for
     * one kind of an item when its id names several (an empty server, and one built and given its firmware). The name
     * is matched whatever its case; refused when no pattern of the network has it, or patterns that make different
     * things share it.
     */
    public ICliComputer.OpResult craftPattern(final String pattern, final long quantity,
                                              final OperationPriority priority, final String origin) {
        final MainframeBlockEntity mainframe = this.mainframe();
        if (mainframe == null) {
            return ICliComputer.OpResult.fail(NO_MAINFRAME);
        }
        final PatternsByName.Found found = PatternsByName.find(mainframe, pattern);
        return found.key() == null ? ICliComputer.OpResult.fail(found.reason())
                : this.craft(found.key(), quantity, priority, origin);
    }

    /* Asks the network to make the item {@code key} names, components and all. */
    private ICliComputer.OpResult craft(final StorageKey key, final long quantity, final OperationPriority priority,
                                        final String origin) {
        final MainframeBlockEntity mainframe = this.mainframe();
        if (mainframe == null) {
            return ICliComputer.OpResult.fail(NO_MAINFRAME);
        }
        final Text unavailable = mainframe.networkOperations().refusal(EngineVerb.CRAFT);
        if (unavailable != null) {
            return ICliComputer.OpResult.fail(unavailable);
        }
        /*
         * Route through the shared entry point so the CLI and IQL craft a machine or multi-stage recipe
         * directly (not only a bench-planned tree), exactly as the terminal and Network Interactor do.
         */
        INetworkOperation op = mainframe.networkOperations().craft(CraftRequest.of(key, demand(quantity), true,
                this.terminal.originLabel(origin), null));
        if (op == null) {
            // Nothing on this network makes it: a federated network that crafts for its orders makes it and sends it.
            op = FederatedSupply.craftThere(mainframe, key, demand(quantity));
        }
        if (op == null) {
            // Nor on a federated one: AE2, Refined Storage or Create's logistics joined to this network makes it.
            op = FederatedSupply.craftForeign(mainframe, key, demand(quantity));
        }
        if (op == null) {
            return ICliComputer.OpResult.fail(NO_PATTERN.with(key.displayName().getString()));
        }
        this.started(op.operationId());
        op.setPriority(priority);
        return ICliComputer.OpResult.ok(CRAFT_QUEUED.with(qtyLabel(quantity), key.displayName().getString()));
    }

    /**
     * Brings items out of the network and into the hands of whoever is typing, through this machine.
     *
     * <p>The same road the graphical program takes: the network hands them to the computer and the computer
     * hands them to the player, so a full inventory leaves them here rather than losing them. With nobody at
     * the machine there is nowhere to put anything, and that is said plainly instead of guessed at.
     */
    public ICliComputer.OpResult takeToHand(@Nullable final ServerPlayer player, final String item,
                                            final long quantity, final String origin) {
        if (player == null) {
            return ICliComputer.OpResult.fail(NOBODY_HERE);
        }
        final StorageKey key = StorageKey.byName(item);
        final NetworkUuid net = this.terminal.networkUuid();
        if (key == null || net == null) {
            return ICliComputer.OpResult.fail(key == null ? UNKNOWN_ITEM.with(item) : NO_NETWORK.text());
        }
        final MainframeBlockEntity mainframe = this.mainframe();
        if (mainframe == null) {
            return ICliComputer.OpResult.fail(NO_MAINFRAME);
        }
        final DataHandoff.Outcome outcome = DataHandoff.toPlayer(mainframe, this.level, net, player,
                this.terminal.localStore(), key, demand(quantity), this.terminal.originLabel(origin), () -> { });
        if (outcome != DataHandoff.Outcome.PULLED) {
            return ICliComputer.OpResult.fail(SELECT_FAILED);
        }
        return ICliComputer.OpResult.ok(TO_HAND_QUEUED.with(qtyLabel(quantity), key.displayName().getString()));
    }

    /**
     * Hands what the player is holding to the network.
     *
     * <p>What the network cannot take comes back to the hand it left, which is the same promise every other
     * way of handing something over makes.
     */
    public ICliComputer.OpResult storeFromHand(@Nullable final ServerPlayer player, final long quantity,
                                               final String origin) {
        if (player == null) {
            return ICliComputer.OpResult.fail(NOBODY_TO_TAKE);
        }
        final ItemStack held = player.getMainHandItem();
        if (held.isEmpty()) {
            return ICliComputer.OpResult.fail(HOLDING_NOTHING);
        }
        final NetworkUuid net = this.terminal.networkUuid();
        final MainframeBlockEntity mainframe = this.mainframe();
        if (net == null || mainframe == null) {
            return ICliComputer.OpResult.fail(NO_MAINFRAME);
        }
        final int count = quantity <= 0L ? held.getCount() : (int) Math.min(quantity, held.getCount());
        final String name = held.getHoverName().getString();
        final DataHandoff.Outcome outcome = DataHandoff.intoNetwork(mainframe, this.level, net, player,
                DataHandoff.inventory(player, player.getInventory().selected), count, false,
                this.terminal.originLabel(origin), () -> { });
        if (outcome == DataHandoff.Outcome.DEPOSITED) {
            showInventory(player);
        }
        return switch (outcome) {
            case DEPOSITED -> ICliComputer.OpResult.ok(INSERT_QUEUED.with(count, name));
            case NO_ROOM -> ICliComputer.OpResult.fail(NO_ROOM_FOR.with(name));
            case NO_DISPATCHER -> ICliComputer.OpResult.fail(NO_MAINFRAME);
            default -> ICliComputer.OpResult.fail(NOTHING_IN_HAND);
        };
    }

    /**
     * {@code INSERT [qty] item FROM INVENTORY}: what {@code player}, the one typing it, carries into the network, as
     * many as asked for or all of it, the stacks {@code op}'s WHERE keeps. An item is named by its id or by the name it
     * shows, and taken from wherever it is carried; {@code *} takes everything but the hotbar, the armour and the off
     * hand, which a player keeps to hand. Nobody's inventory is taken for a script or a service: there is no player.
     */
    public ICliComputer.OpResult insertFromInventory(@Nullable final ServerPlayer player, final IqlOperation op,
                                                     final String origin) {
        if (player == null) {
            return ICliComputer.OpResult.fail(NOBODY_TO_TAKE);
        }
        final NetworkUuid net = this.terminal.networkUuid();
        final MainframeBlockEntity mainframe = this.mainframe();
        if (net == null || mainframe == null) {
            return ICliComputer.OpResult.fail(NO_MAINFRAME);
        }
        final boolean every = op.isAnyItem();
        long wanted = op.quantity() > 0L ? op.quantity() : Long.MAX_VALUE;
        final List<ItemStack> carried = player.getInventory().items;
        long moved = 0L;
        final Set<Item> kinds = new HashSet<>();
        String named = "";
        for (int slot = every ? Inventory.getSelectionSize() : 0; slot < carried.size() && wanted > 0L; slot++) {
            final ItemStack stack = carried.get(slot);
            if (stack.isEmpty() || !every && !isNamed(stack, op.item())
                    || !IqlTables.keeps(op.where(), IqlTables.inventoryRow(stack))) {
                continue;
            }
            final int count = (int) Math.min(wanted, stack.getCount());
            final Item kind = stack.getItem();
            final String name = stack.getHoverName().getString();
            final DataHandoff.Outcome outcome = DataHandoff.intoNetwork(mainframe, this.level, net, player,
                    DataHandoff.inventory(player, slot), count, false, this.terminal.originLabel(origin), () -> { });
            if (outcome == DataHandoff.Outcome.NO_DISPATCHER) {
                // The Mainframe went mid-way: what already left is on its way, and is said, rather than a failure.
                if (moved > 0L) {
                    break;
                }
                return ICliComputer.OpResult.fail(NO_MAINFRAME);
            }
            if (outcome == DataHandoff.Outcome.DEPOSITED) {
                moved += count;
                wanted -= count;
                kinds.add(kind);
                named = name;
            }
        }
        if (moved <= 0L) {
            return ICliComputer.OpResult.fail(every ? NOTHING_TO_INSERT.text() : CARRYING_NONE.with(op.item()));
        }
        showInventory(player);
        return ICliComputer.OpResult.ok(kinds.size() == 1 ? INSERT_QUEUED.with(moved, named)
                : INSERT_KINDS_QUEUED.with(moved, kinds.size()));
    }

    /**
     * {@code MOVE [qty] item TO INVENTORY}: what this computer holds in its own storage, handed to {@code player}, the
     * one typing it, as many as asked for or all of it, the kinds {@code op}'s WHERE keeps. An item is named by its id
     * or by the name it shows, and {@code *} hands everything.
     *
     * <p>Only as much as the inventory has room for leaves the computer, so nothing is dropped, and it is done at once,
     * as the terminal's own window does it. The network is not asked: its items come here by a SELECT first. A fluid
     * stays, since an inventory holds stacks.
     */
    public ICliComputer.OpResult moveToInventory(@Nullable final ServerPlayer player, final IqlOperation op) {
        if (player == null) {
            return ICliComputer.OpResult.fail(NOBODY_TO_HAND);
        }
        final LocalStore store = this.terminal.localStore();
        final boolean every = op.isAnyItem();
        long wanted = op.quantity() > 0L ? op.quantity() : Long.MAX_VALUE;
        long moved = 0L;
        int kinds = 0;
        boolean matched = false;
        boolean cutShort = false;
        String named = "";
        // view() is a copy, so taking from the store while walking it is safe.
        for (final Map.Entry<StorageKey, Long> entry : store.view().entrySet()) {
            final StorageKey key = entry.getKey();
            if (wanted <= 0L) {
                break;
            }
            if (!key.isItem() || !every && !isNamed(key.stack(1), op.item())
                    || !IqlTables.keeps(op.where(), IqlTables.storedRow(key, entry.getValue()))) {
                continue;
            }
            matched = true;
            final long asked = Math.min(wanted, entry.getValue());
            final long handed = handOver(store, player, key, asked);
            if (handed < asked) {
                cutShort = true;
            }
            if (handed > 0L) {
                moved += handed;
                wanted -= handed;
                kinds++;
                named = key.displayName().getString();
            }
        }
        if (moved <= 0L) {
            if (matched) {
                return ICliComputer.OpResult.fail(NO_ROOM_TO_HAND);
            }
            return ICliComputer.OpResult.fail(every ? HOLDS_NOTHING_TO_HAND.text() : HOLDS_NONE.with(op.item()));
        }
        if (this.terminal instanceof AbstractComputerBlockEntity machine) {
            machine.reportLoad(1.0); // the computer reads its disks out to the player, as its window would
        }
        showInventory(player);
        if (kinds == 1) {
            return ICliComputer.OpResult.ok((cutShort ? MOVED_SOME_TO_INVENTORY : MOVED_TO_INVENTORY)
                    .with(moved, named));
        }
        return ICliComputer.OpResult.ok((cutShort ? MOVED_KINDS_SOME_TO_INVENTORY : MOVED_KINDS_TO_INVENTORY)
                .with(moved, kinds));
    }

    /** Fills the container the player is holding with a fluid or chemical the network has. */
    public ICliComputer.OpResult fillHeld(@Nullable final ServerPlayer player, final String item,
                                          final String origin) {
        if (player == null) {
            return ICliComputer.OpResult.fail(NOBODY_TO_FILL);
        }
        if (player.getMainHandItem().isEmpty()) {
            return ICliComputer.OpResult.fail(NOTHING_TO_FILL);
        }
        final StorageKey key = this.fluidNamed(item);
        final NetworkUuid net = this.terminal.networkUuid();
        final MainframeBlockEntity mainframe = this.mainframe();
        if (key == null) {
            return ICliComputer.OpResult.fail(NO_FLUID.with(item));
        }
        if (net == null || mainframe == null) {
            return ICliComputer.OpResult.fail(NO_MAINFRAME);
        }
        final DataHandoff.Outcome outcome = DataHandoff.fillFromNetwork(mainframe, this.level, net, player,
                DataHandoff.inventory(player, player.getInventory().selected), key,
                this.terminal.originLabel(origin), () -> { });
        return switch (outcome) {
            case FILLED -> ICliComputer.OpResult.ok(FILLING.with(key.displayName().getString()));
            case NO_ROOM -> ICliComputer.OpResult.fail(TAKES_NONE);
            case NO_DISPATCHER -> ICliComputer.OpResult.fail(NO_MAINFRAME);
            default -> ICliComputer.OpResult.fail(DOES_NOT_HOLD.with(item));
        };
    }

    /** The fluid or chemical of that name the network is holding, or null when it holds none of it. */
    @Nullable
    private StorageKey fluidNamed(final String item) {
        final NetworkUuid net = this.terminal.networkUuid();
        if (net == null || item.isBlank()) {
            return null;
        }
        for (final StorageKey key : NetworkStorage.of(this.level, net).query().keySet()) {
            if (!key.isItem()
                    && (key.registryId().toString().equalsIgnoreCase(item)
                        || key.registryId().getPath().equalsIgnoreCase(item)
                        || key.displayName().getString().equalsIgnoreCase(item))) {
                return key;
            }
        }
        return null;
    }

    /**
     * Holds an item where it is, so that whatever else asks for it waits instead of taking it.
     *
     * @param quantity how much to hold; none given holds everything the network has free of it
     */
    public ICliComputer.OpResult lock(final String item, final long quantity) {
        return lock(item, quantity, "", HandLocks.FOREVER);
    }

    /**
     * The same, the hold named {@code name} (empty for none) and letting go by itself after {@code forTicks} ticks
     * ({@link HandLocks#FOREVER} for none), for whoever is asking.
     */
    public ICliComputer.OpResult lock(final String item, final long quantity, final String name, final long forTicks) {
        return lock(item, quantity, name, forTicks, "", "");
    }

    /**
     * The same, keeping a hot copy of what it holds in the memory of the machine {@code memoryOn} ({@link
     * HandLocks#MAINFRAME} for the Mainframe's, empty for none), and set aside for the federated network
     * {@code forNetwork} (empty for none).
     */
    public ICliComputer.OpResult lock(final String item, final long quantity, final String name, final long forTicks,
                                      final String memoryOn, final String forNetwork) {
        final StorageKey key = this.keyNamed(item);
        if (key == null) {
            return ICliComputer.OpResult.fail(UNKNOWN_ITEM.with(item));
        }
        final MainframeBlockEntity mainframe = this.mainframe();
        if (mainframe == null) {
            return ICliComputer.OpResult.fail(NO_MAINFRAME);
        }
        final long demand = quantity > 0L ? quantity : Long.MAX_VALUE; // 0 locks everything available
        final UUID owner = Acting.current().orElse(null);
        final String by = this.terminal.originLabel(MoveLabels.IQL);
        final long expires = forTicks > 0L ? this.level.getGameTime() + forTicks : HandLocks.FOREVER;
        if (!memoryOn.isBlank() && LockWarming.machine(mainframe, this.level, memoryOn).isEmpty()) {
            return ICliComputer.OpResult.fail(LockWarming.NO_MACHINE.with(memoryOn));
        }
        final HandLocks.Taken taken = ManualLocking.lock(mainframe, new HandLocks.Request(name, key, demand, null,
                owner, ManualLocking.ownerName(this.level, owner, by), expires, memoryOn, forNetwork), by);
        final String shown = key.displayName().getString();
        if (taken.lock() == null) {
            return ICliComputer.OpResult.fail(taken.refusal() == HandLocks.Refusal.ALREADY
                    ? ManualLocking.ALREADY_LOCKED.with(name.isBlank() ? shown : name)
                    : ManualLocking.NOTHING_TO_LOCK.with(shown));
        }
        // Kept in memory, it warms its copy from the disks at their speed, a timed Operation of its own.
        return taken.lock().inMemory() ? LockWarming.start(mainframe, taken, by)
                : ICliComputer.OpResult.ok(LOCK_HELD.with(taken.held(), shown));
    }

    /**
     * Sends what the network keeps to the network it is federated with called {@code network}: {@code amount} of
     * {@code item}, or every item the network keeps, all of each, when {@code item} is null.
     */
    public ICliComputer.OpResult sendAcross(final String network, @Nullable final String item, final long amount) {
        final StorageKey key = item == null ? null : this.keyNamed(item);
        if (item != null && key == null) {
            return ICliComputer.OpResult.fail(UNKNOWN_ITEM.with(item));
        }
        if (item != null && amount <= 0L) {
            return ICliComputer.OpResult.fail(NOTHING_TO_SEND);
        }
        final MainframeBlockEntity mainframe = this.mainframe();
        if (mainframe == null) {
            return ICliComputer.OpResult.fail(NO_MAINFRAME);
        }
        return FederatedSends.send(mainframe, network, key, item == null ? FederatedSends.ALL : amount,
                OperationPriority.DEFAULT);
    }

    /**
     * Lets go of the hold named {@code what}, or of every hold on the item {@code what} names when no hold has that
     * name, so that what was waiting on it can have it.
     */
    public ICliComputer.OpResult unlock(final String what) {
        final MainframeBlockEntity mainframe = this.mainframe();
        if (mainframe == null) {
            return ICliComputer.OpResult.fail(NO_MAINFRAME);
        }
        final String by = this.terminal.originLabel(MoveLabels.IQL);
        final HandLocks.HandLock named = mainframe.networkIndex().handLocks().named(what);
        if (named != null) {
            ManualLocking.unlockNamed(mainframe, what, by);
            return ICliComputer.OpResult.ok(UNLOCKED.with(named.amount(), named.key().displayName().getString()));
        }
        final StorageKey key = StorageKey.byName(what);
        if (key == null) {
            // Neither a lock's name nor an item's: it may have been meant as either.
            return ICliComputer.OpResult.fail(ManualLocking.NOT_LOCKED.with(what));
        }
        long released = 0L;
        for (final HandLocks.Released one : ManualLocking.unlockItem(mainframe, key, by)) {
            released += one.lock().amount();
        }
        if (released <= 0L) {
            return ICliComputer.OpResult.fail(ManualLocking.NOT_LOCKED.with(key.displayName().getString()));
        }
        return ICliComputer.OpResult.ok(UNLOCKED.with(released, key.displayName().getString()));
    }

    /**
     * Runs one of the Mainframe's own jobs on its index: {@code analyze} reconciles the catalog against the disks,
     * {@code reindex} rebuilds it from them, and {@code vacuum} clears the entries nothing stands behind any more.
     *
     * <p>Only the Mainframe runs these, because they are what it keeps.
     */
    public ICliComputer.OpResult maintenance(final IqlVerb action) {
        if (!this.terminal.isMainframeHost()) {
            return ICliComputer.OpResult.fail(MAINFRAME_ONLY);
        }
        final NetworkUuid net = this.terminal.networkUuid();
        final MainframeBlockEntity mainframe = this.mainframe();
        if (mainframe == null || net == null) {
            return ICliComputer.OpResult.fail(NO_MAINFRAME);
        }
        final String by = this.terminal.originLabel(MoveLabels.IQL);
        return switch (action) {
            case ANALYZE -> ICliComputer.OpResult.ok(ANALYZED.with(IndexUpkeep.analyze(mainframe, this.level, by)));
            case REINDEX -> {
                // The disks are read now; the catalog is built off the tick and swapped in a tick or two later.
                IndexUpkeep.reindex(mainframe, by, null);
                yield ICliComputer.OpResult.ok(REINDEXING);
            }
            case VACUUM -> {
                final int freed = IndexUpkeep.vacuum(mainframe, this.level, by);
                yield ICliComputer.OpResult.ok((freed == 1 ? VACUUMED_ONE : VACUUMED_MANY).with(freed));
            }
            default -> ICliComputer.OpResult.fail(UNKNOWN_MAINTENANCE.with(action.toString()));
        };
    }

    /** What is being held by hand, and how much of each. */
    public List<ICliComputer.StoredItem> locks() {
        final MainframeBlockEntity mainframe = this.mainframe();
        if (mainframe == null) {
            return List.of();
        }
        final List<ICliComputer.StoredItem> rows = new ArrayList<>();
        mainframe.lockedTypes().forEach((key, amount) ->
                rows.add(new ICliComputer.StoredItem(GameText.of(key.displayName()), amount, Text.EMPTY,
                        key.registryId().toString())));
        return rows;
    }

    /** Every lock taken by hand, oldest first, with its name, who took it and the time it has left. */
    public List<ICliComputer.LockRow> lockRows() {
        final MainframeBlockEntity mainframe = this.mainframe();
        if (mainframe == null) {
            return List.of();
        }
        final long now = this.level.getGameTime();
        final List<ICliComputer.LockRow> rows = new ArrayList<>();
        for (final HandLocks.HandLock lock : mainframe.networkIndex().handLocks().all()) {
            final long left = lock.ticksLeft(now);
            rows.add(new ICliComputer.LockRow(GameText.of(lock.key().displayName()), lock.amount(), lock.name(),
                    lock.ownerName(), left == HandLocks.FOREVER ? "" : NeuralMachines.duration(left),
                    lock.key().registryId().toString()));
        }
        return rows;
    }

    /**
     * Asks the network to stop an Operation in flight, named by its id.
     *
     * <p>The id is the short one everything shows, or any longer prefix of the full one, so whoever reads a list can
     * name what they see.
     */
    public ICliComputer.OpResult cancel(final String id) {
        final MainframeBlockEntity mainframe = this.mainframe();
        if (mainframe == null) {
            return ICliComputer.OpResult.fail(NO_MAINFRAME);
        }
        final String wanted = id.trim().toLowerCase(Locale.ROOT);
        if (wanted.isEmpty()) {
            return ICliComputer.OpResult.fail(CANCEL_USAGE);
        }
        for (final INetworkOperation operation : mainframe.liveOperations()) {
            final String full = operation.operationId().toString();
            if (full.startsWith(wanted) && wanted.length() >= ShortId.of(full).length()) {
                final OperationRecord record = operation.liveRecord();
                if (!mainframe.cancelOperation(operation.operationId())) {
                    return ICliComputer.OpResult.fail(ALREADY_SETTLED.with(ShortId.of(full)));
                }
                return ICliComputer.OpResult.ok(CANCELLED.with(OperationRecord.typeName(record.type()),
                        record.name().getString()));
            }
        }
        return ICliComputer.OpResult.fail(NOT_IN_FLIGHT.with(wanted));
    }

    /**
     * {@code CANCEL id} cancels the Operation in flight with that id, {@code CANCEL @last} the last one whoever asks
     * started; {@code CANCEL *} every one in flight that {@code op}'s WHERE keeps, read by the columns of the
     * operations table, at most its LIMIT of them. One that settles meanwhile is left as it ended, so it is not
     * counted.
     */
    public ICliComputer.OpResult cancel(final IqlOperation op) {
        final MainframeBlockEntity mainframe = this.mainframe();
        if (mainframe == null) {
            return ICliComputer.OpResult.fail(NO_MAINFRAME);
        }
        if (IqlLifecycle.LAST.equalsIgnoreCase(op.item())) {
            final UUID last = lastId(mainframe);
            return last == null ? ICliComputer.OpResult.fail(IqlRequests.NOTHING_STARTED)
                    : this.cancel(ShortId.of(last.toString()));
        }
        if (!op.isAnyItem()) {
            return this.cancel(op.item());
        }
        int cancelled = 0;
        for (final ICliComputer.ActiveOp live : this.list()) {
            if (op.limit() > 0 && cancelled >= op.limit()) {
                break;
            }
            if (IqlTables.keeps(op.where(), IqlTables.operationRow(live)) && this.cancel(live.id()).ok()) {
                cancelled++;
            }
        }
        return cancelled == 0 ? ICliComputer.OpResult.fail(NOTHING_TO_CANCEL)
                : ICliComputer.OpResult.ok(CANCELLED_MANY.with(cancelled));
    }

    /** What this computer holds in its own storage: every kind, with how many. */
    public Map<StorageKey, Long> heldHere() {
        return this.terminal.localStore().view();
    }

    /** Asks the network to move an Operation in flight to another priority; one that has settled cannot be hurried. */
    public ICliComputer.OpResult reprioritise(final String id, final String priority) {
        final MainframeBlockEntity mainframe = this.mainframe();
        if (mainframe == null) {
            return ICliComputer.OpResult.fail(NO_MAINFRAME);
        }
        final OperationPriority wanted = OperationPriority.fromKeyword(priority).orElse(null);
        if (wanted == null) {
            return ICliComputer.OpResult.fail(NO_PRIORITY.with(priority));
        }
        final String prefix = id.trim().toLowerCase(Locale.ROOT);
        if (prefix.isEmpty()) {
            return ICliComputer.OpResult.fail(WHICH_OPERATION);
        }
        for (final INetworkOperation operation : mainframe.liveOperations()) {
            final String full = operation.operationId().toString();
            if (full.startsWith(prefix) && prefix.length() >= ShortId.of(full).length()) {
                operation.setPriority(wanted);
                return ICliComputer.OpResult.ok(NOW_AT.with(ShortId.of(full), wanted.serializedName()));
            }
        }
        return ICliComputer.OpResult.fail(NOT_RUNNING.with(id));
    }

    /** The Operation in flight with that id, or null when none is, which includes one that has settled. */
    @Nullable
    public ICliComputer.ActiveOp get(final String id) {
        for (final ICliComputer.ActiveOp op : this.list()) {
            if (op.id().equalsIgnoreCase(id)) {
                return op;
            }
        }
        return null;
    }

    /** Every Operation in flight, as whoever reads a list of them sees it. */
    public List<ICliComputer.ActiveOp> list() {
        final MainframeBlockEntity mainframe = this.mainframe();
        if (mainframe == null) {
            return List.of();
        }
        final List<ICliComputer.ActiveOp> rows = new ArrayList<>();
        for (final OperationRecord record : mainframe.activeOperationRecords()) {
            rows.add(new ICliComputer.ActiveOp(ShortId.of(record.id().toString()),
                    OperationRecord.typeName(record.type()), record.name().getString(), record.moved(),
                    record.requested(), OperationRecord.statusName(record.status()), record.priority().label(),
                    record.failureText().map(Component::getString).orElse(""), record.waitedTicks(),
                    record.ranTicks(), -1L, record.by()));
        }
        return rows;
    }

    /** A parsed quantity as a concrete demand: ALL, or none given, means "as much as possible". */
    public static long demand(final long quantity) {
        return quantity <= 0L ? Long.MAX_VALUE : quantity;
    }

    /** How a quantity reads back to whoever asked: a real count, or the word for all, for ALL and none given. */
    public static Text qtyLabel(final long quantity) {
        return quantity <= 0L ? ALL.text() : Text.literal(Long.toString(quantity));
    }

    /** True once the machine has left the world: a pull into its storage stops there instead of feeding a ghost. */
    public BooleanSupplier hostGone() {
        return this.terminal instanceof BlockEntity be ? be::isRemoved : () -> false;
    }

    /**
     * The id {@code @last} names on {@code mainframe}'s network: the last Operation the body running now started, or,
     * asked outside one, the last that whoever is asking started, from whichever of its computers; null for none.
     */
    @Nullable
    static UUID lastId(final MainframeBlockEntity mainframe) {
        final String inBody = IqlEngine.bodyLast();
        if (inBody == null) {
            return mainframe.lastStartedBy(IqlEngine.actorNow());
        }
        return inBody.isEmpty() ? null : mainframe.runningAs(UUID.fromString(inBody));
    }

    /** The Mainframe of the machine's network, or null when it is on none, or none is running. */
    @Nullable
    MainframeBlockEntity mainframe() {
        final NetworkUuid net = this.terminal.networkUuid();
        if (net == null) {
            return null;
        }
        return NetworkSystem.get(this.level).mainframePositionOf(net)
                .map(pos -> Loaded.blockEntity(this.level, BlockPos.of(pos)) instanceof MainframeBlockEntity mf
                        ? mf : null)
                .orElse(null);
    }

    /*
     * Up to {@code asked} of {@code key} out of the computer's storage into the player's inventory, never more than it
     * has room for; whatever did not fit after all goes back to the storage it came from. How many were handed over.
     */
    private static long handOver(final LocalStore store, final ServerPlayer player, final StorageKey key,
                                 final long asked) {
        final int maxStack = Math.max(1, key.stack(1).getMaxStackSize());
        final long fits = Math.min(asked, TerminalHosts.inventoryRoomFor(player, key, maxStack));
        if (fits <= 0L) {
            return 0L;
        }
        final long taken = store.extract(key, fits);
        long left = taken;
        while (left > 0L) {
            final int batch = (int) Math.min(left, maxStack);
            final ItemStack out = key.stack(batch);
            player.getInventory().add(out); // leaves in out what did not fit
            final int placed = batch - out.getCount();
            left -= placed;
            if (placed <= 0) {
                break;
            }
        }
        if (left > 0L) {
            // Back where it came from; what the store will not take back after all goes at the player's feet.
            long dropped = left - store.insert(key, left);
            while (dropped > 0L) {
                final int batch = (int) Math.min(dropped, maxStack);
                player.drop(key.stack(batch), false);
                dropped -= batch;
            }
        }
        return taken - left;
    }

    /*
     * Tells the typist's game what their inventory now holds. The screen they type at holds none of their slots, so
     * the game would only hear of the change once it was closed, and the hotbar under the glass would show the old
     * counts until then.
     */
    private static void showInventory(final ServerPlayer player) {
        player.inventoryMenu.broadcastChanges();
    }

    /*
     * Whether {@code name} names what {@code stack} is: its id whole or without its namespace, or the name the game
     * shows for it, in any case.
     */
    private static boolean isNamed(final ItemStack stack, final String name) {
        final String asked = name.strip();
        final ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return asked.equalsIgnoreCase(id.toString()) || asked.equalsIgnoreCase(id.getPath())
                || asked.equalsIgnoreCase(stack.getHoverName().getString());
    }

    /*
     * The item a call names: by its id, or by the name the game shows, what the network holds first, as a statement
     * names one; null for nothing of that name.
     */
    @Nullable
    private StorageKey keyNamed(final String item) {
        final StorageKey byId = StorageKey.byName(item);
        if (byId != null || item == null || item.isBlank()) {
            return byId;
        }
        final NetworkUuid net = this.terminal.networkUuid();
        return ItemNames.exactly(item, net == null ? Map.of() : NetworkStorage.of(this.level, net).query());
    }

    /*
     * Takes {@code amount} of {@code key} out of the machine's own storage and puts it on its way into the network: how
     * many went, 0 when none did. What nothing carries away is put back.
     */
    private long pushed(final StorageKey key, final long amount, final OperationPriority priority,
                        final String origin) {
        final MainframeBlockEntity mainframe = this.mainframe();
        final long taken = mainframe == null ? 0L : this.terminal.localStore().extract(key, amount);
        if (taken <= 0L) {
            return 0L;
        }
        final NetworkInsertOperation op = mainframe.networkOperations().push(key, taken,
                this.terminal.originLabel(origin));
        if (op == null) {
            this.terminal.localStore().insert(key, taken); // no dispatcher: put it straight back, never lose it
            return 0L;
        }
        this.started(op.operationId());
        op.setPriority(priority);
        op.onSettle(() -> {
            // A machine broken or filled up meanwhile takes back none of it, or less: the network keeps the rest.
            final long leftover = op.leftover();
            final long back = leftover <= 0L || this.hostGone().getAsBoolean() ? 0L
                    : this.terminal.localStore().insert(key, leftover);
            if (mainframe.networkUuid() != null) {
                InTransit.giveBack(this.level, mainframe.networkUuid(), key, leftover - back);
            }
        });
        return taken;
    }

    /* Notes the Operation an ask set going, by its short id for a program and its whole id for a statement. */
    private void started(final UUID operation) {
        this.lastStarted = ShortId.of(operation.toString());
        this.lastStartedId = operation;
    }
}
