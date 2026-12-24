/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation;

import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.config.ComputersServerConfig;
import dev.jstech.computers.eventlog.NetworkEvents;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.operation.payload.network.NetworkLookup;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.workshop.UpdateAction;
import dev.jstech.computers.workshop.UpdateDoor;
import dev.jstech.computers.workshop.UpdateDrawer;
import dev.jstech.computers.workshop.UpdateRequest;
import dev.jstech.computers.workshop.Workshop;
import dev.jstech.core.jstechseries.operation.ILatencyScheduler;
import dev.jstech.core.jstechseries.operation.OperationFailure;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * An UPDATE: an item the network holds goes to one of the asking computer's personal-use cards, the card works on
 * it, and what it made goes back to the network, to the server the item came from when that server has room.
 *
 * <p>Three steps, each a row of its own. SUB_SELECT takes the item out of the servers into the card's drawer, as a
 * SELECT does, locks and latency and all. SUB_UPDATE is the card's work: smelting at the card's furnace pace, in the
 * same queue as the Workshop's own smelting; enchanting and the anvil at once, at the card's price, paid in the
 * computer's energy or the asker's levels as the server's settings choose. SUB_INSERT writes the result back, as an
 * INSERT does, trying the item's own server first; what the network then has no room for is left at the card's
 * output. Until it is written it stays in the drawer, which is saved with the computer: whenever the world stops, each
 * thing is either on a server or in the drawer. Smelting more than a stack goes round the three again, a stack at a
 * time; a step that cannot be done sends the item back as it was.
 *
 * <p>The UPDATE belongs to the computer that asked. If that computer stops or loses its card, the UPDATE is
 * discarded and what the card held is left at its output; for the same reason it does not outlive the world being
 * closed, and the drawer hands what it held to the card's output when the computer is next loaded.
 */
@TextHolder
public final class NetworkUpdateOperation implements INetworkOperation {

    private final ServerLevel level;
    private final NetworkUuid network;
    private final UpdateRequest request;
    private final NetworkIndex index;
    @Nullable
    private final ILatencyScheduler scheduler;
    private final UUID operationId = UUID.randomUUID();
    private final long demand;
    private final List<OperationRecord.MoveRow> moves = new ArrayList<>();
    /* What is on its way back to the network, each beside the INSERT writing it. */
    private final List<Returning> returning = new ArrayList<>();
    private Phase phase = Phase.WAITING;
    @Nullable
    private NetworkSelectOperation taking;
    @Nullable
    private NetworkSelectOperation takingSecond;
    @Nullable
    private NodeUuid origin;
    private long selected;
    private long roundTaken;
    private long updatedBefore;
    private long updated;
    private long inserted;
    /* Why the work stopped short, found on the way and said once the item is back. */
    private OperationFailure failure = OperationFailure.NONE;
    private boolean done;
    private boolean cancelled;
    private byte status = OperationRecord.STATUS_PARTIAL;
    private OperationFailure cause = OperationFailure.NONE;
    private OperationPriority priority = OperationPriority.DEFAULT;
    @Nullable
    private Runnable onSettle;

    /** The network had none of the item, or less than was asked for. */
    public static final TextKey NOT_HELD = TextKey.of("jsc.operation.failure.update.not_held",
            "the network was not holding the %s");
    /** A repair found nothing to mend with, or a combine nothing to add. */
    public static final TextKey NO_SECOND = TextKey.of("jsc.operation.failure.update.no_second",
            "the network was not holding the %s to work it with");
    /** Whoever asked has left, and the card works it for them, as they would at the block. */
    public static final TextKey NOBODY_TO_PAY = TextKey.of("jsc.operation.failure.update.nobody_to_pay",
            "whoever asked for it was not here");
    /** The card would not do it: nothing to change, too expensive, or too few levels to pay. */
    public static final TextKey NOT_DONE = TextKey.of("jsc.operation.failure.update.not_done",
            "the card could not do it to the %s: nothing to change, too expensive or too few levels");

    /** The enchantments whoever asked was shown are not the ones the table would give any more. */
    public static final TextKey OFFERS_CHANGED = TextKey.of("jsc.operation.failure.update.offers_changed",
            "the enchantments on offer changed before the %s was worked: look at them again");

    /** The rows the three steps are shown under, the words of the network's own log. */
    private static final String SUB_SELECT = "SUB_SELECT";
    private static final String SUB_UPDATE = "SUB_UPDATE";
    private static final String SUB_INSERT = "SUB_INSERT";

    public NetworkUpdateOperation(final ServerLevel level, final NetworkUuid network, final UpdateRequest request,
                                  final NetworkIndex index, @Nullable final ILatencyScheduler scheduler) {
        this.level = level;
        this.network = network;
        this.request = Objects.requireNonNull(request, "request");
        this.index = index;
        this.scheduler = scheduler;
        final int stack = request.key().stack(1).getMaxStackSize();
        final long asked = Math.max(1L, request.quantity());
        this.demand = switch (request.action()) {
            case SMELT -> asked;
            case ENCHANT -> 1L;
            case REPAIR, COMBINE, NAME -> Math.min(asked, stack);
        };
    }

    private enum Phase {
        /** The card is busy: another UPDATE holds its drawer, or the Workshop's own smelting has its furnace. */
        WAITING,
        TAKING,
        WORKING,
        RETURNING
    }

    /** What one of the drawer's slots holds on its way back: the INSERT writing it, and how much left the slot. */
    private static final class Returning {
        private final int slot;
        private final NetworkInsertOperation insert;
        private long gone;

        private Returning(final int slot, final NetworkInsertOperation insert) {
            this.slot = slot;
            this.insert = insert;
        }

        /* One tick of the INSERT, what it wrote taken out of the slot at once, so a save never has it twice. */
        private void tick(final UpdateDrawer drawer, final long budget) {
            tickChild(insert, budget);
            final long written = insert.writtenTotal() - gone;
            if (written > 0L) {
                final ItemStack here = drawer.slot(slot);
                drawer.put(slot, here.copyWithCount((int) Math.max(0L, here.getCount() - written)));
                gone += written;
            }
        }
    }

    /** What was asked for. */
    public UpdateRequest request() {
        return request;
    }

    /** How many have been changed so far. */
    public long updated() {
        return updated;
    }

    /** Runs {@code callback} once the UPDATE has settled, at once when it already has. */
    public NetworkUpdateOperation onSettle(final Runnable callback) {
        this.onSettle = callback;
        if (done) {
            callback.run();
        }
        return this;
    }

    @Override
    public UUID operationId() {
        return operationId;
    }

    @Override
    public String typeId() {
        return ComputingOperations.UPDATE;
    }

    @Override
    public void tick(final long throughputBudget) {
        if (done) {
            return;
        }
        final PersonalComputerBlockEntity computer = computer();
        if (computer != null && !computer.isRunning() && computer.stoppedSuddenly()
                && ComputersServerConfig.loseOnPowerLoss()) {
            // The computer went dark with the card's work in it: what the card held goes with it, and its log says so.
            final NodeUuid node = computer.nodeUuid();
            NetworkEvents.itemsLost(level, network, node, node == null ? ""
                    : NetworkEvents.machineName(computer.customName(), computer.machine(), node), lose());
            return;
        }
        if (computer == null || !computer.isRunning() || !request.action().card().in(computer.workshopCards())) {
            discard(computer);
            return;
        }
        final UpdateDrawer drawer = computer.updateDrawer();
        if (phase != Phase.WAITING && !drawer.heldBy(operationId)) {
            // The computer was loaded again under this UPDATE; its drawer no longer knows it.
            discard(computer);
            return;
        }
        switch (phase) {
            case WAITING -> claim(computer, drawer);
            case TAKING -> take(drawer, throughputBudget);
            case WORKING -> work(computer, drawer);
            case RETURNING -> giveBack(computer, drawer, throughputBudget);
        }
    }

    @Override
    public boolean isDone() {
        return done;
    }

    @Override
    public boolean isWaiting() {
        return !done && (phase == Phase.WAITING || phase == Phase.TAKING && taking != null && taking.isWaiting());
    }

    @Override
    public void abandon() {
        discard(computer());
    }

    /**
     * A machine went dark with this UPDATE under way, the Mainframe or the computer with the card: what the drawer
     * holds, worked on or on its way back, is lost rather than left at the card's output.
     */
    @Override
    public Map<StorageKey, Long> lose() {
        final Map<StorageKey, Long> lost = new LinkedHashMap<>();
        stop(computer(), lost);
        return lost;
    }

    /* Nothing: what it works on and what is on its way back are in the drawer, saved with the computer it is in. */
    @Override
    public Map<NetworkUuid, Map<StorageKey, Long>> inHand() {
        return Map.of();
    }

    /* The card keeps what the drawer held, at its output, or in the drawer while the computer is out of reach. */
    @Override
    public Map<NetworkUuid, Map<StorageKey, Long>> handOver() {
        abandon();
        return Map.of();
    }

    @Override
    public void cancel() {
        cancelled = true;
        discard(computer());
    }

    @Override
    public OperationPriority priority() {
        return priority;
    }

    @Override
    public void setPriority(final OperationPriority priority) {
        this.priority = Objects.requireNonNull(priority, "priority");
    }

    /** How it settled, or how it stands while it runs. */
    public byte status() {
        return status;
    }

    /** Why it did not go as asked, or nothing where there is nothing to say. */
    public OperationFailure cause() {
        return cause;
    }

    @Override
    public OperationRecord toRecord() {
        return rowOf(status);
    }

    @Override
    public OperationRecord liveRecord() {
        return rowOf(done ? status : isWaiting() ? OperationRecord.STATUS_WAITING
                : OperationRecord.STATUS_PROCESSING);
    }

    /*
     * The card is free and, for smelting, the Workshop is not smelting: the UPDATE takes the drawer. A furnace the
     * Workshop left blocked, its output full or of another kind, is not smelting and could stand so for ever; the
     * network's smelting has an output of its own in the drawer, so it goes ahead.
     */
    private void claim(final PersonalComputerBlockEntity computer, final UpdateDrawer drawer) {
        final boolean smelt = request.action() == UpdateAction.SMELT;
        if (!drawer.free() || smelt && smelting(computer.workshop())) {
            return;
        }
        drawer.hold(operationId, request.action().card(), smelt);
        startRound(drawer);
    }

    /* Whether the Workshop's own furnace has something to smelt and somewhere to put it. */
    private boolean smelting(final Workshop workshop) {
        final ItemStack input = workshop.slot(Workshop.FURNACE_IN);
        final Workshop.Smelt smelt = input.isEmpty() ? null : workshop.smeltCached(level, input);
        return smelt != null && Workshop.hasRoomFor(workshop.slot(Workshop.FURNACE_OUT), smelt.result());
    }

    /* SUB_SELECT: as much of the item as one round takes, and the second item a repair or a combine needs. */
    private void startRound(final UpdateDrawer drawer) {
        final Set<NodeUuid> from = request.from() == null ? null : Set.of(request.from());
        taking = new NetworkSelectOperation(level, network, request.key(), roundSize(), drawer.sink(UpdateDrawer.WORK),
                request.label(), OperationRecord.TYPE_SELECT, UUID.randomUUID(), index, scheduler, from);
        if (request.action().takesSecond() && request.with() != null) {
            takingSecond = new NetworkSelectOperation(level, network, request.with(), secondAmount(),
                    drawer.sink(UpdateDrawer.SECOND), request.label(), OperationRecord.TYPE_SELECT, UUID.randomUUID(),
                    index, scheduler, null);
        }
        phase = Phase.TAKING;
    }

    private void take(final UpdateDrawer drawer, final long budget) {
        tickChild(taking, budget);
        tickChild(takingSecond, budget);
        if (taking != null && !taking.isDone() || takingSecond != null && !takingSecond.isDone()) {
            return;
        }
        final ItemStack work = drawer.slot(UpdateDrawer.WORK);
        if (taking != null) {
            final List<Map.Entry<NodeUuid, Long>> sources = taking.perNode();
            if (origin == null && !sources.isEmpty()) {
                origin = sources.get(0).getKey();
            }
            for (final Map.Entry<NodeUuid, Long> source : sources) {
                moves.add(new OperationRecord.MoveRow(NetworkLookup.serverLabel(level, source.getKey()),
                        source.getValue(), request.label()));
            }
        }
        taking = null;
        takingSecond = null;
        roundTaken = work.getCount();
        selected += roundTaken;
        if (work.isEmpty()) {
            if (selected == 0L) {
                failure = OperationFailure.of(NOT_HELD, request.key().displayName().getString());
            }
            phase = Phase.RETURNING;
            return;
        }
        if (request.action().takesSecond() && drawer.slot(UpdateDrawer.SECOND).isEmpty()) {
            failure = OperationFailure.of(NO_SECOND, request.with() == null ? request.key().displayName().getString()
                    : request.with().displayName().getString());
            phase = Phase.RETURNING;
            return;
        }
        phase = Phase.WORKING;
    }

    /*
     * SUB_UPDATE: the furnace smelts on the computer's own ticks; the enchanting table and the anvil work at once,
     * once the computer has paid the energy it owes for earlier work.
     */
    private void work(final PersonalComputerBlockEntity computer, final UpdateDrawer drawer) {
        switch (request.action()) {
            case SMELT -> {
                updated = updatedBefore + roundTaken - drawer.slot(UpdateDrawer.WORK).getCount();
                if (drawer.slot(UpdateDrawer.WORK).isEmpty()) {
                    updatedBefore = updated;
                    noteChange(request.key().stack((int) roundTaken), drawer.slot(UpdateDrawer.MADE));
                    phase = Phase.RETURNING;
                }
            }
            case ENCHANT -> {
                if (!computer.owesEnergy()) {
                    enchant(computer, drawer);
                }
            }
            case REPAIR, COMBINE, NAME -> {
                if (!computer.owesEnergy()) {
                    anvil(computer, drawer);
                }
            }
        }
    }

    private void enchant(final PersonalComputerBlockEntity computer, final UpdateDrawer drawer) {
        final ServerPlayer payer = payer();
        phase = Phase.RETURNING;
        if (payer == null) {
            failure = OperationFailure.of(NOBODY_TO_PAY);
            return;
        }
        final ItemStack before = drawer.slot(UpdateDrawer.WORK).copy();
        if (request.offersSeed() != null && request.offersSeed() != payer.getEnchantmentSeed()) {
            // They enchanted something else meanwhile, and what they were shown is on offer no more.
            failure = OperationFailure.of(OFFERS_CHANGED, before.getHoverName().getString());
            return;
        }
        final ItemStack enchanted = Workshop.enchanted(payer, drawer.slot(UpdateDrawer.WORK).copy(), request.offer(),
                computer);
        if (enchanted.isEmpty()) {
            failure = OperationFailure.of(NOT_DONE, before.getHoverName().getString());
            return;
        }
        drawer.take(UpdateDrawer.WORK);
        drawer.put(UpdateDrawer.MADE, enchanted);
        updated += 1L;
        noteChange(before, enchanted);
    }

    private void anvil(final PersonalComputerBlockEntity computer, final UpdateDrawer drawer) {
        final ServerPlayer payer = payer();
        phase = Phase.RETURNING;
        if (payer == null) {
            failure = OperationFailure.of(NOBODY_TO_PAY);
            return;
        }
        final ItemStack left = drawer.slot(UpdateDrawer.WORK).copy();
        final ItemStack right = drawer.slot(UpdateDrawer.SECOND).copy();
        // A repair or a combine with no name asked for keeps the name the item has.
        final String name = request.name().isEmpty() ? left.getHoverName().getString() : request.name();
        final Workshop.AnvilTake took = Workshop.takeAnvilFor(payer, left, right, name, computer);
        if (took == null) {
            failure = OperationFailure.of(NOT_DONE, left.getHoverName().getString());
            return;
        }
        drawer.put(UpdateDrawer.WORK, took.left());
        drawer.put(UpdateDrawer.SECOND, took.right());
        drawer.put(UpdateDrawer.MADE, took.made());
        updated += took.made().getCount();
        noteChange(left, took.made());
    }

    /* SUB_INSERT: what the card made, and anything it did not use, back to the network; the rest to its output. */
    private void giveBack(final PersonalComputerBlockEntity computer, final UpdateDrawer drawer, final long budget) {
        if (returning.isEmpty()) {
            for (final int slot : new int[] {UpdateDrawer.MADE, UpdateDrawer.WORK, UpdateDrawer.SECOND}) {
                final ItemStack stack = drawer.slot(slot);
                if (!stack.isEmpty()) {
                    returning.add(new Returning(slot, new NetworkInsertOperation(level, network,
                            StorageKey.of(stack), stack.getCount(), request.label(), index, scheduler, origin)));
                }
            }
        }
        boolean all = true;
        for (final Returning back : returning) {
            back.tick(drawer, budget);
            all &= back.insert.isDone();
        }
        if (!all) {
            return;
        }
        for (final Returning back : returning) {
            final NetworkInsertOperation insert = back.insert;
            inserted += insert.writtenTotal();
            for (final Map.Entry<NodeUuid, Long> written : insert.perNode()) {
                moves.add(new OperationRecord.MoveRow(request.label(), written.getValue(),
                        NetworkLookup.serverLabel(level, written.getKey())));
            }
            // What the network had no room for is still in its slot.
            leave(computer, back.slot == UpdateDrawer.SECOND, drawer.take(back.slot));
        }
        returning.clear();
        if (!failure.isPresent() && request.action() == UpdateAction.SMELT && selected < demand && roundTaken > 0L) {
            startRound(drawer);
            return;
        }
        drawer.release(operationId);
        if (failure.isPresent()) {
            settle(updated > 0L ? OperationRecord.STATUS_PARTIAL : OperationRecord.STATUS_FAILED, failure);
        } else if (updated >= demand) {
            settle(OperationRecord.STATUS_COMPLETED, OperationFailure.NONE);
        } else {
            settle(updated > 0L ? OperationRecord.STATUS_PARTIAL : OperationRecord.STATUS_FAILED,
                    OperationFailure.of(NOT_HELD, request.key().displayName().getString()));
        }
    }

    private void discard(@Nullable final PersonalComputerBlockEntity computer) {
        stop(computer, null);
    }

    /*
     * Stops here: what is on its way is stopped where it is, and everything the drawer still holds, worked on or on
     * its way back, is left at the card's output. With the computer out of reach it stays in the drawer, which hands
     * it to the card's output when the computer is next loaded. With {@code lost}, a machine went dark with it, and it
     * is counted there and lost instead.
     */
    private void stop(@Nullable final PersonalComputerBlockEntity computer,
                      @Nullable final Map<StorageKey, Long> lost) {
        if (done) {
            return;
        }
        abandonChild(taking);
        abandonChild(takingSecond);
        returning.forEach(back -> abandonChild(back.insert));
        returning.clear();
        if (computer != null && computer.updateDrawer().heldBy(operationId)) {
            final UpdateDrawer drawer = computer.updateDrawer();
            for (final int slot : new int[] {UpdateDrawer.MADE, UpdateDrawer.WORK, UpdateDrawer.SECOND}) {
                final ItemStack stack = drawer.take(slot);
                if (lost == null) {
                    leave(computer, slot == UpdateDrawer.SECOND, stack);
                } else if (!stack.isEmpty()) {
                    lost.merge(StorageKey.of(stack), (long) stack.getCount(), Long::sum);
                }
            }
            drawer.release(operationId);
        }
        settle(OperationRecord.STATUS_DISCARDED, OperationFailure.NONE);
    }

    /*
     * Leaves {@code stack} at the card's output on {@code computer}; what finds no place there falls out where the
     * computer stands, so nothing is ever lost.
     */
    private void leave(final PersonalComputerBlockEntity computer, final boolean second, final ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        final ItemStack left = computer.updateDrawer().park(computer.workshop(), request.action().card(), second,
                stack);
        if (!left.isEmpty()) {
            final BlockPos at = request.computer();
            Containers.dropItemStack(level, at.getX() + 0.5, at.getY() + 1.0, at.getZ() + 0.5, left);
        }
    }

    private void settle(final byte finalStatus, final OperationFailure why) {
        if (done) {
            return;
        }
        done = true;
        status = cancelled && finalStatus != OperationRecord.STATUS_COMPLETED ? OperationRecord.STATUS_DISCARDED
                : finalStatus;
        cause = status == OperationRecord.STATUS_COMPLETED || status == OperationRecord.STATUS_DISCARDED
                ? OperationFailure.NONE : why;
        if (onSettle != null) {
            onSettle.run();
        }
    }

    /* The before and after of what the card changed, as the log shows it: the item it was, how many, what it is. */
    private void noteChange(final ItemStack before, final ItemStack after) {
        if (!after.isEmpty()) {
            moves.add(new OperationRecord.MoveRow(before.getHoverName().getString(), after.getCount(),
                    after.getHoverName().getString()));
        }
    }

    /* How much one round takes: a smelt as much as the drawer and what it makes have room for; the rest all of it. */
    private long roundSize() {
        final long left = Math.max(1L, demand - selected);
        if (request.action() != UpdateAction.SMELT) {
            return left;
        }
        final ItemStack one = request.key().stack(1);
        final Workshop.Smelt smelt = Workshop.smelt(level, one);
        final int each = smelt == null ? 1 : Math.max(1, smelt.result().getCount());
        final int outputRoom = smelt == null ? one.getMaxStackSize() : smelt.result().getMaxStackSize() / each;
        return Math.max(1L, Math.min(left, Math.min(one.getMaxStackSize(), outputRoom)));
    }

    /* How much of the second item to take: one to combine or to mend with a second of the same, else the material. */
    private long secondAmount() {
        if (request.action() == UpdateAction.COMBINE || request.with() != null
                && request.with().item() == request.key().item()) {
            return 1L;
        }
        return UpdateDoor.materialNeeded(request.key().stack(1));
    }

    @Nullable
    private PersonalComputerBlockEntity computer() {
        return Loaded.blockEntity(level, request.computer()) instanceof PersonalComputerBlockEntity computer
                ? computer : null;
    }

    @Nullable
    private ServerPlayer payer() {
        return request.payer() == null || level.getServer() == null ? null
                : level.getServer().getPlayerList().getPlayer(request.payer());
    }

    private static void tickChild(@Nullable final INetworkOperation child, final long budget) {
        if (child != null && !child.isDone()) {
            child.tick(budget);
        }
    }

    private static void abandonChild(@Nullable final INetworkOperation child) {
        if (child != null && !child.isDone()) {
            child.abandon();
        }
    }

    private OperationRecord rowOf(final byte recordStatus) {
        return new OperationRecord(operationId, OperationRecord.TYPE_UPDATE, request.key(), demand, updated,
                recordStatus, priority, List.copyOf(moves.subList(Math.max(0, moves.size() - OperationRecord.MAX_MOVES),
                moves.size())), subRows()).withCause(cause);
    }

    /* SUB_SELECT, SUB_UPDATE and SUB_INSERT, each with how far it got. */
    private List<OperationRecord.SubRow> subRows() {
        final long taken = selected + (taking == null ? 0L : taking.moved());
        final boolean takingNow = phase == Phase.TAKING && !done;
        final boolean working = phase == Phase.WORKING && !done;
        final boolean returningNow = phase == Phase.RETURNING && !done;
        long writing = inserted;
        for (final Returning back : returning) {
            writing += back.insert.writtenTotal();
        }
        return List.of(
                new OperationRecord.SubRow(SUB_SELECT, demand, taken, done || taken >= demand
                        ? OperationRecord.SubRow.SUB_COMPLETED : takingNow ? (taking != null && taking.isWaiting()
                        ? OperationRecord.SubRow.SUB_READING : OperationRecord.SubRow.SUB_STREAMING)
                        : OperationRecord.SubRow.SUB_PENDING),
                new OperationRecord.SubRow(SUB_UPDATE, demand, updated, done || updated >= demand
                        ? OperationRecord.SubRow.SUB_COMPLETED : working ? OperationRecord.SubRow.SUB_STREAMING
                        : OperationRecord.SubRow.SUB_PENDING),
                new OperationRecord.SubRow(SUB_INSERT, updated, writing, done
                        ? OperationRecord.SubRow.SUB_COMPLETED : returningNow ? OperationRecord.SubRow.SUB_STREAMING
                        : OperationRecord.SubRow.SUB_PENDING));
    }
}
