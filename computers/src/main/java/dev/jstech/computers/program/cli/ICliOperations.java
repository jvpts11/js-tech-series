/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.operation.MoveLabels;
import dev.jstech.computers.program.iql.IIqlRequest;
import dev.jstech.computers.program.iql.IqlOperation;
import dev.jstech.computers.program.iql.IqlRedstoneStatement;
import dev.jstech.computers.program.iql.IqlVerb;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;

/**
 * What a command asks of the network's work: moving, crafting and holding items, the Operations in flight and how the
 * network did with them, statements of the network's own language, and the Mainframe's services.
 *
 * <p>Every member answers as a computer that cannot reach the network would: an ask is refused, and there is nothing
 * in flight to list.
 */
public interface ICliOperations {

    /** Pull items from the network into this computer's local storage. */
    default ICliComputer.OpResult select(final String item, final long quantity) {
        return ICliComputer.OpResult.fail(Refusals.UNREACHABLE);
    }

    /** Push items from this computer's local storage into the network. */
    default ICliComputer.OpResult insert(final String item, final long quantity) {
        return ICliComputer.OpResult.fail(Refusals.UNREACHABLE);
    }

    /** Ask the network to craft the named item. */
    default ICliComputer.OpResult craft(final String item, final long quantity) {
        return ICliComputer.OpResult.fail(Refusals.UNREACHABLE);
    }

    /**
     * The same three, saying who asked.
     *
     * <p>Every one of these ends up as a row in the network's log, and the row names where it came
     * from. The prompt says so by default; anything else that submits work says what it is, so a player
     * reading the log can tell a script's pull from one they made themselves.
     *
     * @param origin what to put on the row, from {@link MoveLabels}
     */
    default ICliComputer.OpResult select(final String item, final long quantity, final String origin) {
        return select(item, quantity);
    }

    /** Push, saying who asked. */
    default ICliComputer.OpResult insert(final String item, final long quantity, final String origin) {
        return insert(item, quantity);
    }

    /** Craft, saying who asked. */
    default ICliComputer.OpResult craft(final String item, final long quantity, final String origin) {
        return craft(item, quantity);
    }

    /**
     * Brings items out of the network and into the hands of whoever is typing, through this machine.
     *
     * <p>Only at the machine itself: a session opened on another one has nobody standing in front of it, so
     * there is nowhere to put anything and this says so rather than reaching across the world.
     */
    default ICliComputer.OpResult takeToHand(final String item, final long quantity) {
        return ICliComputer.OpResult.fail(Refusals.UNREACHABLE);
    }

    /**
     * Hands what the player is holding to the network.
     *
     * @param quantity how many of the held stack to hand over; everything held when it is not less
     */
    default ICliComputer.OpResult storeFromHand(final long quantity) {
        return ICliComputer.OpResult.fail(Refusals.UNREACHABLE);
    }

    /** Fills the container the player is holding with a fluid or chemical the network has. */
    default ICliComputer.OpResult fillHeld(final String item) {
        return ICliComputer.OpResult.fail(Refusals.UNREACHABLE);
    }

    /** Place a standing hold on the named item so concurrent operations WAIT on it. */
    default ICliComputer.OpResult lock(final String item, final long quantity) {
        return ICliComputer.OpResult.fail(Refusals.UNREACHABLE);
    }

    /** Release the standing hold on the named item. */
    default ICliComputer.OpResult unlock(final String item) {
        return ICliComputer.OpResult.fail(Refusals.UNREACHABLE);
    }

    /** The item types currently held by a manual lock, and how much each holds. */
    default List<ICliComputer.StoredItem> locks() {
        return List.of();
    }

    /** Every lock taken by hand, each with its name, who took it and the time it has left. */
    default List<ICliComputer.LockRow> lockRows() {
        return List.of();
    }

    /** The operations currently in flight on the network. */
    default List<ICliComputer.ActiveOp> activeOps() {
        return List.of();
    }

    /** Stops the in-flight operation with this short id (as listed by {@code ops}). */
    default ICliComputer.OpResult cancelOperation(final String id) {
        return ICliComputer.OpResult.fail(Refusals.CANNOT_CANCEL);
    }

    /**
     * Moves a running operation up or down the queue.
     *
     * <p>Only one that is still going: what has already settled cannot be hurried.
     *
     * @param id       the short id, or any longer prefix of the full one
     * @param priority the name of an {@code OperationPriority}
     */
    default ICliComputer.OpResult repriorityOperation(final String id, final String priority) {
        return ICliComputer.OpResult.fail(Refusals.UNREACHABLE);
    }

    /** The network's operation statistics for the last hour, empty off a network. */
    default List<ICliComputer.OperationStat> operationStats() {
        return List.of();
    }

    /** The most operations the network had in flight at once today. */
    default int peakOperationsToday() {
        return 0;
    }

    /**
     * Run an index-maintenance action ({@link IqlVerb#ANALYZE}, {@link IqlVerb#REINDEX} or {@link IqlVerb#VACUUM})
     * on the Mainframe.
     *
     * @return a result whose message describes the outcome, or a failure when this computer is not a Mainframe
     */
    default ICliComputer.OpResult maintenance(final IqlVerb action) {
        return ICliComputer.OpResult.fail(Refusals.UNREACHABLE);
    }

    /** Runs a parsed effecting IQL statement (SELECT/INSERT/MOVE/CRAFT/DELETE/DROP/LOCK/...) against the network. */
    default ICliComputer.OpResult execute(final IqlOperation operation) {
        return ICliComputer.OpResult.fail(Refusals.UNREACHABLE);
    }

    /**
     * Runs a request about the network's Operations or the upkeep of its storage (an Operation's life, MIGRATE, SCRUB,
     * RESTORE, EXPORT, CHECK CRAFT, a composed Operation) against the network.
     */
    default ICliComputer.OpResult request(final IIqlRequest request) {
        return ICliComputer.OpResult.fail(Refusals.UNREACHABLE);
    }

    /**
     * Makes one of this computer's own Redstone Interfaces read or emit, marked with {@code by}: a {@code SET
     * REDSTONE} statement, which names an interface of the computer that runs it rather than of the network.
     */
    default ICliComputer.OpResult setRedstone(final IqlRedstoneStatement statement, final String by) {
        return ICliComputer.OpResult.fail(Refusals.UNREACHABLE);
    }

    /**
     * Runs a whole statement of the network's language through the network's door, in the dialect of the engine
     * running there: a read, an action or a definition alike.
     *
     * @param rowLimit how many rows a read may bring back when the statement sets no limit of its own
     */
    default ICliComputer.StatementResult runStatement(final String statement, final int rowLimit) {
        return new ICliComputer.StatementResult(false, Refusals.UNREACHABLE.text(), List.of());
    }

    /**
     * Runs {@code text}, however many statements of the language it holds, each read as {@link #runStatement} reads one
     * and answered in order, up to the first that is refused; empty for a text with no statement in it.
     */
    default List<ICliComputer.StatementResult> runStatements(final String text, final int rowLimit) {
        return List.of(runStatement(text, rowLimit));
    }

    /** Controls the network's IQL Engine service: {@code start}/{@code stop}/{@code status}. */
    default ICliComputer.OpResult engineControl(final String action) {
        return ICliComputer.OpResult.fail(Refusals.ENGINE_OFF_NETWORK);
    }

    /**
     * Gives this machine's network engine the part it plays, {@code orchestrator} or {@code subframe}, or says which
     * it plays when {@code word} is empty; only a Mainframe's engine plays one.
     */
    default ICliComputer.OpResult engineRole(final String word) {
        return ICliComputer.OpResult.fail(Refusals.ENGINE_OFF_NETWORK);
    }

    /** The services the network exposes (the IQL Engine, and any future service) with their current state. */
    default List<ICliComputer.ServiceStatus> services() {
        return List.of();
    }

    /** Whether the network's IQL Engine is installed, which gates the Engine's own commands in the prompt. */
    default boolean iqlEngineInstalled() {
        return false;
    }

    /** What a computer that cannot reach the network answers, kept apart since an interface has no private words. */
    @TextHolder
    final class Refusals {

        static final TextKey UNREACHABLE =
                TextKey.of("jsc.cli.operations.unreachable", "this machine cannot reach the network");
        static final TextKey CANNOT_CANCEL =
                TextKey.of("jsc.cli.operations.cannot_cancel", "this computer cannot cancel network operations");
        static final TextKey ENGINE_OFF_NETWORK = TextKey.of("jsc.cli.operations.engine_off_network",
                "the Midsoft IQL Server can only be controlled from a networked computer");

        private Refusals() {
        }
    }
}
