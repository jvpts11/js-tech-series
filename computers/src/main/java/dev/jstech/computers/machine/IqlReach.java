/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.advancement.Acting;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.integration.ForeignRequests;
import dev.jstech.computers.operation.HandLocks;
import dev.jstech.computers.operation.ManualLocking;
import dev.jstech.computers.operation.MoveLabels;
import dev.jstech.computers.operation.NetworkStorageSink;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.program.iql.IqlOperation;
import dev.jstech.computers.program.iql.IqlOptions;
import dev.jstech.computers.program.iql.IqlPlace;
import dev.jstech.computers.storage.IDataSink;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.computers.wan.FederatedRequests;
import dev.jstech.computers.wan.FederatedSends;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.UUID;
import java.util.function.Function;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * The statements that reach beyond this network, and a LOCK with its name and time (computers/docs/design/
 * operations.md, "Between networks" and "Concurrency"): SEND and RECEIVE with a federated network or another mod's,
 * CRAFT and LOCK ON a federated network, and LOCK here, for whoever is asking.
 */
@TextHolder
final class IqlReach {

    private final IComputerTerminalHost terminal;
    private final ServerLevel level;
    private final NetworkReadService network;
    private final OperationsService operations;
    private final Function<NodeUuid, IDataSink> serverSink;

    private static final TextKey NO_SERVER = TextKey.of("jsc.iql.reach.no_server",
            "this network has no server called %s to receive into");
    private static final TextKey SERVER_AWAY = TextKey.of("jsc.iql.reach.server_away",
            "the server %s cannot be reached now: the place its rack stands in is not loaded");
    private static final TextKey MEMORY_HERE = TextKey.of("jsc.iql.reach.memory_here",
            "a LOCK IN MEMORY is taken on this network: its copy lies in a machine of the network holding the items");

    IqlReach(final IComputerTerminalHost terminal, final ServerLevel level, final NetworkReadService network,
             final OperationsService operations, final Function<NodeUuid, IDataSink> serverSink) {
        this.terminal = terminal;
        this.level = level;
        this.network = network;
        this.operations = operations;
        this.serverSink = serverSink;
    }

    /** A SEND: to a federated network by its send right, or to another mod's network. */
    ICliComputer.OpResult send(final IqlOperation op) {
        final MainframeBlockEntity mainframe = this.operations.mainframe();
        if (mainframe == null) {
            return ICliComputer.OpResult.fail(OperationsService.NO_MAINFRAME);
        }
        final IqlPlace place = op.options().place();
        final StorageKey key = op.item().isEmpty() ? null : StorageKey.byName(op.item());
        if (!op.item().isEmpty() && key == null) {
            return ICliComputer.OpResult.fail(OperationsService.UNKNOWN_ITEM.with(op.item()));
        }
        final boolean all = op.quantity() == IqlOperation.ALL || op.item().isEmpty();
        if (place.foreign()) {
            return key == null ? ICliComputer.OpResult.fail(OperationsService.UNKNOWN_ITEM.with("*"))
                    : ForeignRequests.send(mainframe, place, key, Math.max(1L, op.quantity()), all);
        }
        return FederatedSends.send(mainframe, place.name(), key, all ? FederatedSends.ALL : Math.max(1L,
                op.quantity()), op.priority());
    }

    /** A RECEIVE: from a federated network by its take right, from the first that holds it, or another mod's. */
    ICliComputer.OpResult receive(final IqlOperation op) {
        final MainframeBlockEntity mainframe = this.operations.mainframe();
        final NetworkUuid net = this.terminal.networkUuid();
        if (mainframe == null || net == null) {
            return ICliComputer.OpResult.fail(OperationsService.NO_MAINFRAME);
        }
        final IqlPlace place = op.options().place();
        final boolean all = op.quantity() == IqlOperation.ALL;
        if (place.foreign()) {
            return ForeignRequests.receive(mainframe, place, op.item(), Math.max(1L, op.quantity()), all, op.to());
        }
        final StorageKey key = StorageKey.byName(op.item());
        if (key == null) {
            return ICliComputer.OpResult.fail(OperationsService.UNKNOWN_ITEM.with(op.item()));
        }
        IDataSink into = new NetworkStorageSink(this.level, net);
        if (op.hasTo()) {
            final NodeUuid server = this.network.serverNamed(net, op.to());
            if (server == null) {
                return ICliComputer.OpResult.fail(NO_SERVER.with(op.to()));
            }
            // Said before anything leaves the other network, which would only take the whole trip to come back.
            if (this.serverSink.apply(server) == null) {
                return ICliComputer.OpResult.fail(SERVER_AWAY.with(op.to()));
            }
            // Found again at every delivery: a server pulled from its rack part way takes nothing more.
            into = (kind, amount, simulate) -> {
                final IDataSink now = this.serverSink.apply(server);
                return now == null ? 0L : now.insert(kind, amount, simulate);
            };
        }
        return FederatedRequests.receive(mainframe, place.kind() == IqlPlace.Kind.ANY_NETWORK ? null : place.name(),
                key, all ? FederatedSends.ALL : Math.max(1L, op.quantity()), into, op.options().usingLock(),
                op.priority());
    }

    /** A CRAFT ON a federated network, by its craft right; what it makes stays there. */
    ICliComputer.OpResult craftThere(final IqlOperation op) {
        final MainframeBlockEntity mainframe = this.operations.mainframe();
        if (mainframe == null) {
            return ICliComputer.OpResult.fail(OperationsService.NO_MAINFRAME);
        }
        final StorageKey key = StorageKey.byName(op.item());
        if (key == null) {
            return ICliComputer.OpResult.fail(OperationsService.UNKNOWN_ITEM.with(op.item()));
        }
        final IqlPlace place = op.options().place();
        return FederatedRequests.craftThere(mainframe, place.kind() == IqlPlace.Kind.ANY_NETWORK ? null : place.name(),
                key, Math.max(1L, op.quantity()), op.priority());
    }

    /** A LOCK, with its name and time when given: here, or ON a federated network by its take right. */
    ICliComputer.OpResult lock(final IqlOperation op) {
        final IqlPlace place = op.options().place();
        final IqlOptions options = op.options();
        final String memoryOn = !options.inMemory() ? "" : options.memoryOn().isBlank() ? HandLocks.MAINFRAME
                : options.memoryOn();
        if (!place.given()) {
            return this.operations.lock(op.item(), op.quantity(), options.lockName(), options.lockTicks(), memoryOn,
                    options.forNetwork());
        }
        if (options.inMemory()) {
            // The copy lies in a machine of the network that holds the items, which this one cannot reach into.
            return ICliComputer.OpResult.fail(MEMORY_HERE.text());
        }
        final MainframeBlockEntity mainframe = this.operations.mainframe();
        if (mainframe == null) {
            return ICliComputer.OpResult.fail(OperationsService.NO_MAINFRAME);
        }
        final StorageKey key = StorageKey.byName(op.item());
        if (key == null) {
            return ICliComputer.OpResult.fail(OperationsService.UNKNOWN_ITEM.with(op.item()));
        }
        final String by = this.terminal.originLabel(MoveLabels.IQL);
        final UUID owner = Acting.current().orElse(null);
        final long ticks = op.options().lockTicks();
        final HandLocks.Request request = new HandLocks.Request(op.options().lockName(), key,
                op.quantity() > 0L ? op.quantity() : Long.MAX_VALUE, null, owner,
                ManualLocking.ownerName(this.level, owner, by),
                ticks > 0L ? this.level.getGameTime() + ticks : HandLocks.FOREVER);
        return FederatedRequests.lockThere(mainframe, place.name(), request, by);
    }

    /** The hold named {@code name} on this network, or null for none. */
    @Nullable
    HandLocks.HandLock lockNamed(final String name) {
        final MainframeBlockEntity mainframe = this.operations.mainframe();
        return mainframe == null ? null : mainframe.networkIndex().handLocks().named(name);
    }
}
