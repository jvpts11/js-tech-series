/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.network;

import dev.jstech.computers.api.machine.IComputer;
import dev.jstech.computers.eventlog.EventLevel;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.jstechseries.operation.OperationStatus;
import dev.jstech.core.text.Text;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

/**
 * A data network of computers, on the server.
 *
 * <p>What it stores can be read at once. Anything that moves goes through its Mainframe as an Operation, which takes
 * its time, is seen in the Operations log and can be stopped, as one a player asks for is; a network whose Mainframe
 * is off starts none, and one with no Network Operations Engine running plans no craft.
 */
public interface INetwork {

    /** Which network it is. */
    NetworkUuid id();

    /** The level its Mainframe is in. */
    ServerLevel level();

    /** Whether its Mainframe is on, so it takes Operations. */
    boolean running();

    /** Everything it stores, by kind: items in items, everything else in millibuckets. */
    Map<StorageKey, Long> contents();

    /** How much of that kind it stores. */
    long stored(StorageKey kind);

    /** How much its servers hold when full, in megabytes. */
    long capacityMb();

    /** How much of that is used, in megabytes. */
    long usedMb();

    /** Its computers: the machines of the network, and each server in a rack on its own. */
    List<IComputer> computers();

    /** The computer the network knows by that host name, or empty when none is. */
    Optional<IComputer> computer(String hostname);

    /**
     * The networks it reaches now, over a long-distance line, a telephone or a link between dimensions, in the order
     * of its ports; those whose Mainframe is in no loaded chunk are left out.
     */
    @ApiStatus.Experimental
    List<FederatedNetwork> federated();

    /** Where something taken out of a network goes. */
    @FunctionalInterface
    interface ITaker {

        /**
         * Takes up to {@code amount} of {@code kind} and answers how much it took; with {@code simulate}, how much it
         * would, changing nothing.
         */
        long take(StorageKey kind, long amount, boolean simulate);
    }

    /** What is run once an Operation is over, on the server's thread. */
    @FunctionalInterface
    interface IWhenOver {

        /** It ended in {@code status} having done {@code done} of what was asked. */
        void over(OperationStatus status, long done);
    }

    /**
     * Takes {@code amount} of {@code kind} out of storage, handing it over as it arrives.
     *
     * @param askedBy who asks, as the Operations log names them
     * @param over    run once it is over; null for nobody waiting
     * @return the Operation, or empty when the network took none on
     */
    Optional<IAskedOperation> take(StorageKey kind, long amount, ITaker into, String askedBy, @Nullable IWhenOver over);

    /**
     * Puts {@code amount} of {@code kind} into storage. It is the network's from the moment this answers with an
     * Operation, so take it from wherever it was first; what {@code over} says was not done found no room and is the
     * asker's again. When this answers with nothing, the network took none of it.
     */
    Optional<IAskedOperation> put(StorageKey kind, long amount, String askedBy, @Nullable IWhenOver over);

    /**
     * Makes {@code amount} of {@code kind} from what the network stores, with the patterns its Crafting Computers
     * know, into its storage.
     *
     * @param partial whether making less, when it cannot make it all, is still wanted
     */
    Optional<IAskedOperation> craft(StorageKey kind, long amount, boolean partial, String askedBy,
                                    @Nullable IWhenOver over);

    /**
     * Runs a statement in the query language of the engine the network runs, as its Mainframe: a read answers with
     * its rows, and what a statement asks to be done is done as if typed there.
     *
     * @param rows how many rows a read may bring back when the statement sets no limit of its own
     */
    QueryAnswer query(String statement, int rows);

    /**
     * Writes into the network's event log.
     *
     * @param about the computer it is about, or null for the whole network
     */
    void log(EventLevel level, @Nullable IComputer about, Text message);

    /**
     * Tells every phone, tablet and pocket computer on the network whose player takes the alerts of other systems.
     *
     * @param title  what it is about, with the name of what it is from: "Reactor 2: coolant low"
     * @param detail what happened, in a line
     */
    void alert(Text title, Text detail);
}
