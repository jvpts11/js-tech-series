/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation;

import dev.jstech.computers.api.machine.IComputer;
import dev.jstech.computers.api.network.FederatedNetwork;
import dev.jstech.computers.api.network.IAskedOperation;
import dev.jstech.computers.api.network.INetwork;
import dev.jstech.computers.api.network.QueryAnswer;
import dev.jstech.computers.block.DataWires;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.engine.CraftRequest;
import dev.jstech.computers.eventlog.EventLevel;
import dev.jstech.computers.eventlog.NetworkEvents;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.operation.payload.network.NetworkLookup;
import dev.jstech.computers.machine.OpenComputer;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.portable.AlertKind;
import dev.jstech.computers.portable.PortableAlerts;
import dev.jstech.computers.program.IqlEngine;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.storage.IDataSink;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.wan.FederatedSends;
import dev.jstech.computers.wan.FederationPath;
import dev.jstech.computers.wan.WanFederation;
import dev.jstech.computers.wan.WanRight;
import dev.jstech.core.jstechseries.operation.OperationFailure;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.core.jstechseries.operation.OperationStatus;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * A network as another mod sees it (computers/docs/design/api.md), over its Mainframe and the storage view every
 * Operation reads. It holds nothing of its own.
 */
public final class OpenNetwork implements INetwork {

    private final MainframeBlockEntity mainframe;
    private final ServerLevel level;
    private final NetworkUuid network;

    private OpenNetwork(final MainframeBlockEntity mainframe, final ServerLevel level, final NetworkUuid network) {
        this.mainframe = mainframe;
        this.level = level;
        this.network = network;
    }

    /** The network of that id, while its Mainframe is in a loaded chunk of {@code level}. */
    public static Optional<INetwork> of(final ServerLevel level, final NetworkUuid network) {
        final MainframeBlockEntity mainframe = NetworkLookup.resolveMainframe(level, network);
        return mainframe == null ? Optional.empty() : Optional.of(new OpenNetwork(mainframe, level, network));
    }

    @Override
    public NetworkUuid id() {
        return network;
    }

    @Override
    public ServerLevel level() {
        return level;
    }

    @Override
    public boolean running() {
        return !mainframe.isRemoved() && mainframe.isRunning();
    }

    @Override
    public Map<StorageKey, Long> contents() {
        return Map.copyOf(NetworkStorage.of(level, network).query());
    }

    @Override
    public long stored(final StorageKey kind) {
        return NetworkStorage.of(level, network).count(kind);
    }

    @Override
    public long capacityMb() {
        return NetworkStorage.of(level, network).capacityMb();
    }

    @Override
    public long usedMb() {
        return NetworkStorage.of(level, network).usedMb();
    }

    @Override
    public List<IComputer> computers() {
        return NetworkHosts.on(level, network).stream().flatMap(host -> opened(host).stream()).toList();
    }

    @Override
    public Optional<IComputer> computer(final String hostname) {
        return NetworkHosts.on(level, network).stream().filter(host -> host.hostname().equalsIgnoreCase(hostname))
                .findFirst().flatMap(OpenNetwork::opened);
    }

    @Override
    public List<FederatedNetwork> federated() {
        final List<FederatedNetwork> out = new ArrayList<>();
        for (final FederationPath path : WanFederation.of(level).inPortOrder(network, level.getGameTime())) {
            // A network linked from another dimension keeps its Mainframe there.
            of(DataWires.homeOf(level, path.target()), path.target()).ifPresent(far -> out.add(new FederatedNetwork(
                    FederatedSends.nameOf(level, path.target()), far, path.allows(WanRight.CALL))));
        }
        return List.copyOf(out);
    }

    @Override
    public Optional<IAskedOperation> take(final StorageKey kind, final long amount, final ITaker into,
                                          final String askedBy, @Nullable final IWhenOver over) {
        catchUp();
        final IDataSink sink = (key, much, simulate) -> into.take(key, much, simulate);
        final NetworkSelectOperation operation = amount <= 0L || !running() ? null
                : mainframe.networkOperations().pull(kind, amount, sink, askedBy);
        return asked(operation, over, callback -> operation.onSettle(callback));
    }

    @Override
    public Optional<IAskedOperation> put(final StorageKey kind, final long amount, final String askedBy,
                                         @Nullable final IWhenOver over) {
        final NetworkInsertOperation operation = amount <= 0L || !running() ? null
                : mainframe.networkOperations().push(kind, amount, askedBy);
        return asked(operation, over, callback -> operation.onSettle(callback));
    }

    @Override
    public Optional<IAskedOperation> craft(final StorageKey kind, final long amount, final boolean partial,
                                           final String askedBy, @Nullable final IWhenOver over) {
        if (amount <= 0L || !running()) {
            return Optional.empty();
        }
        catchUp();
        /*
         * The craft is told whom to call as it is asked for, before there is an Operation to read the end of; one that
         * ended while it was being asked for is told once there is.
         */
        final AtomicReference<INetworkOperation> made = new AtomicReference<>();
        final AtomicBoolean endedEarly = new AtomicBoolean();
        final Runnable settled = over == null ? null : () -> {
            if (made.get() == null) {
                endedEarly.set(true);
            } else {
                tell(over, made.get());
            }
        };
        made.set(mainframe.networkOperations().craft(CraftRequest.of(kind, amount, partial, askedBy, settled)));
        if (endedEarly.get() && made.get() != null) {
            tell(over, made.get());
        }
        return Optional.ofNullable(made.get()).map(Asked::new);
    }

    @Override
    public QueryAnswer query(final String statement, final int rows) {
        final IqlEngine.Outcome outcome = mainframe.networkOperations().query(
                IqlEngine.viewOf(new ServerCliComputer(mainframe, level)), statement, Math.max(1, rows));
        return new QueryAnswer(outcome.ok(), outcome.said(), outcome.table().columns(), outcome.table().rows());
    }

    @Override
    public void log(final EventLevel what, @Nullable final IComputer about, final Text message) {
        final IOsHost host = about == null ? null : OpenComputer.hostOf(about);
        NetworkEvents.record(level, network, what, host == null ? null : host.nodeUuid(),
                about == null ? "" : about.name(), message);
    }

    @Override
    public void alert(final Text title, final Text detail) {
        PortableAlerts.raise(level, network, AlertKind.SYSTEMS, title, detail);
    }

    /*
     * Reads into the network's catalogue what changed on its disks since it last looked, once every few ticks: whoever
     * has just read here that something is stored, or has just put it there, asks for it a moment later.
     */
    private void catchUp() {
        if (running()) {
            mainframe.networkIndex().analyzeIncremental(level, network);
        }
    }

    private static Optional<IComputer> opened(final NetworkHosts.Host host) {
        // A guest runs inside its machine, which is the computer another mod reaches.
        return host.guest() != null ? Optional.empty() : host.machineHost().flatMap(OpenComputer::of);
    }

    private static Optional<IAskedOperation> asked(@Nullable final INetworkOperation operation,
                                                   @Nullable final IWhenOver over, final Consumer<Runnable> settle) {
        if (operation == null) {
            return Optional.empty();
        }
        if (over != null) {
            settle.accept(() -> tell(over, operation));
        }
        return Optional.of(new Asked(operation));
    }

    private static void tell(final IWhenOver over, final INetworkOperation operation) {
        final OperationRecord record = operation.toRecord();
        over.over(OperationStatus.of(record.status()).orElse(OperationStatus.FAILED), record.moved());
    }

    /* One Operation, read from its record each time it is asked. */
    private record Asked(INetworkOperation operation) implements IAskedOperation {

        @Override
        public UUID id() {
            return operation.operationId();
        }

        @Override
        public OperationStatus status() {
            return OperationStatus.of(operation.liveRecord().status()).orElse(OperationStatus.PENDING);
        }

        @Override
        public long requested() {
            return operation.liveRecord().requested();
        }

        @Override
        public long done() {
            return operation.liveRecord().moved();
        }

        @Override
        public boolean over() {
            return operation.isDone();
        }

        @Override
        public Optional<Text> why() {
            final OperationFailure cause = operation.liveRecord().cause();
            return cause.isPresent() ? Optional.of(GameText.of(Component.translatable(cause.key(),
                    cause.arguments().toArray()))) : Optional.empty();
        }

        @Override
        public void prioritize(final OperationPriority priority) {
            operation.setPriority(priority);
        }

        @Override
        public void cancel() {
            operation.cancel();
        }
    }
}
