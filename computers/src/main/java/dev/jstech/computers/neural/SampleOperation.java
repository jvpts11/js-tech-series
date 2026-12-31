/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.neural;

import dev.jstech.computers.ai.DatasetFile;
import dev.jstech.computers.ai.StockSeries;
import dev.jstech.computers.operation.ComputingOperations;
import dev.jstech.computers.operation.INetworkOperation;
import dev.jstech.computers.operation.InTransit;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.synthetic.SyntheticFlow;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.jstechseries.operation.OperationFailure;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.LongSupplier;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * SAMPLE (computers/docs/design/ai.md): reads stored items destructively into a dataset, a stored item being already
 * information that reading turns into a sample, at the storage's speed; the dataset records how many of them were
 * synthetic. From one server ({@code FROM srv-store}) or the whole network. The file grows with every SAMPLE of the
 * same item into it. It can also read the network's own data, using up nothing: an item's stock, day by day, from the
 * Operations log ({@code SAMPLE STOCK OF}), or the plans a database timed ({@code SAMPLE PLANS OF}).
 */
public final class SampleOperation implements INetworkOperation {

    private final UUID operationId = UUID.randomUUID();
    private final ServerLevel level;
    private final NetworkUuid network;
    private final DatasetFile.Kind kind;
    private final StorageKey key;
    private final String item;
    private final long demand;
    @Nullable
    private final Set<NodeUuid> from;
    private final String source;
    private final NodeUuid via;
    private final String path;
    private final String label;
    private final LongSupplier stockNow;
    private final Supplier<List<StockSeries.Change>> changes;
    private final LongSupplier plans;
    private OperationPriority priority = OperationPriority.DEFAULT;
    private long sampled;
    private long synthetic;
    private boolean done;
    private boolean cancelled;
    private byte status = OperationRecord.STATUS_PENDING;
    private OperationFailure cause = OperationFailure.NONE;

    /** How many days of stock a SAMPLE STOCK OF reads. */
    public static final int STOCK_DAYS = 30;

    private SampleOperation(final ServerLevel level, final NetworkUuid network, final DatasetFile.Kind kind,
                            final StorageKey key, final String item, final long demand,
                            @Nullable final Set<NodeUuid> from, final String source, final NodeUuid via,
                            final String path, final String label, final LongSupplier stockNow,
                            final Supplier<List<StockSeries.Change>> changes, final LongSupplier plans) {
        this.level = level;
        this.network = network;
        this.kind = kind;
        this.key = key;
        this.item = item;
        this.demand = Math.max(0L, demand);
        this.from = from;
        this.source = source;
        this.via = via;
        this.path = path;
        this.label = label;
        this.stockNow = stockNow;
        this.changes = changes;
        this.plans = plans;
    }

    /** Reads {@code demand} of {@code key} away into the dataset at {@code path}, from {@code from} or anywhere. */
    public static SampleOperation items(final ServerLevel level, final NetworkUuid network, final StorageKey key,
                                        final long demand, @Nullable final Set<NodeUuid> from, final String source,
                                        final NodeUuid via, final String path, final String label) {
        return new SampleOperation(level, network, DatasetFile.Kind.ITEMS, key, SyntheticFlow.nameOf(key), demand,
                from, source, via, path, label, () -> 0L, List::of, () -> 0L);
    }

    /** Reads {@code key}'s stock, day by day, into the dataset at {@code path}, using up nothing. */
    public static SampleOperation stock(final ServerLevel level, final NetworkUuid network, final StorageKey key,
                                        final LongSupplier stockNow,
                                        final Supplier<List<StockSeries.Change>> changes, final NodeUuid via,
                                        final String path, final String label) {
        return new SampleOperation(level, network, DatasetFile.Kind.STOCK, key, SyntheticFlow.nameOf(key),
                STOCK_DAYS, null, "", via, path, label, stockNow, changes, () -> 0L);
    }

    /** Reads the plans {@code database} timed into the dataset at {@code path}. */
    public static SampleOperation plans(final ServerLevel level, final NetworkUuid network, final StorageKey key,
                                        final String database, final LongSupplier plans, final NodeUuid via,
                                        final String path, final String label) {
        return new SampleOperation(level, network, DatasetFile.Kind.PLANS, key, database, 0L, null, database, via,
                path, label, () -> 0L, List::of, plans);
    }

    @Override
    public UUID operationId() {
        return operationId;
    }

    @Override
    public String typeId() {
        return ComputingOperations.SAMPLE;
    }

    @Override
    public void tick(final long throughputBudget) {
        if (done) {
            return;
        }
        if (status == OperationRecord.STATUS_PENDING && pathTaken()) {
            // Seen before anything is read: a sampled item is gone, so there would be no way back after it.
            settle(OperationRecord.STATUS_FAILED, OperationFailure.of(NeuralTexts.PATH_TAKEN, path));
            return;
        }
        status = OperationRecord.STATUS_PROCESSING;
        switch (kind) {
            case STOCK -> {
                final DatasetFile read = DatasetFile.ofStock(item, StockSeries.daily(stockNow.getAsLong(),
                        changes.get(), level.getGameTime(), STOCK_DAYS));
                if (read.learnable() <= 0L) {
                    // The network never held any: a history of nothing would teach a model nothing.
                    settle(OperationRecord.STATUS_FAILED, OperationFailure.of(NeuralTexts.NOTHING_TO_SAMPLE, item));
                } else {
                    finishWith(read, STOCK_DAYS);
                }
            }
            case PLANS -> {
                final long timed = plans.getAsLong();
                if (timed <= 0L) {
                    settle(OperationRecord.STATUS_FAILED, OperationFailure.of(NeuralTexts.NO_TRAINING_DATA, item));
                } else {
                    finishWith(DatasetFile.ofPlans(item, timed), timed);
                }
            }
            default -> readItems(throughputBudget);
        }
    }

    @Override
    public boolean isDone() {
        return done;
    }

    @Override
    public void abandon() {
        if (!done) {
            writeWhatWasRead();
        }
    }

    @Override
    public void cancel() {
        cancelled = true;
        if (!done) {
            writeWhatWasRead();
        }
    }

    /*
     * What it has read and written nowhere yet. The synthetic ones among them are kept as plain items too, and the
     * same save has them on the outside balance ({@link SyntheticFlow#held}), so they come back synthetic.
     */
    @Override
    public Map<NetworkUuid, Map<StorageKey, Long>> inHand() {
        return !done && kind == DatasetFile.Kind.ITEMS && sampled > 0L ? Map.of(network, Map.of(key, sampled))
                : Map.of();
    }

    /* Its machine leaving, what was read is written as a dataset, which is where it was going. */
    @Override
    public Map<NetworkUuid, Map<StorageKey, Long>> handOver() {
        abandon();
        return Map.of();
    }

    @Override
    public OperationPriority priority() {
        return priority;
    }

    @Override
    public void setPriority(final OperationPriority priority) {
        this.priority = priority == null ? OperationPriority.DEFAULT : priority;
    }

    @Override
    public String askedBy() {
        return label;
    }

    @Override
    public OperationRecord toRecord() {
        // The days of a stock and the plans of a database are no items: their row says what was read.
        final String about = AiStatements.about(kind, item);
        return new OperationRecord(operationId, OperationRecord.TYPE_SAMPLE, key, Math.max(demand, sampled), sampled,
                status, priority, List.of(new OperationRecord.MoveRow(source.isEmpty() ? "network" : source, sampled,
                path)), List.of(), 0L, 0L, cause, "", "", about)
                .withQuery(AiStatements.sample(kind, item, demand, kind == DatasetFile.Kind.ITEMS ? source : "",
                        path));
    }

    @Override
    public OperationRecord liveRecord() {
        return toRecord().withStatus(done ? status : OperationRecord.STATUS_PROCESSING);
    }

    /** How many samples it has read so far. */
    public long sampled() {
        return sampled;
    }

    /** How many of them were synthetic. */
    public long synthetic() {
        return synthetic;
    }

    /* Reads this tick's share of the items, at most the budget, the reading destroying them. */
    private void readItems(final long budget) {
        final long want = Math.min(Math.max(1L, budget), demand - sampled);
        if (want <= 0L) {
            writeWhatWasRead();
            return;
        }
        final SyntheticFlow.Reading reading = new SyntheticFlow.Reading();
        final long read = SyntheticFlow.reading(reading, () -> NetworkStorage.of(level, network)
                .select(key, want, (k, amount, simulate) -> amount, from));
        sampled += read;
        synthetic += Math.min(read, reading.synthetic());
        SyntheticFlow.held(level.getServer(), operationId, key, synthetic);
        if (sampled >= demand || read <= 0L) {
            writeWhatWasRead();
        }
    }

    /* Adds what was read to the dataset at the path, growing a dataset of the same item already there. */
    private void writeWhatWasRead() {
        if (sampled <= 0L) {
            settle(cancelled ? OperationRecord.STATUS_DISCARDED : OperationRecord.STATUS_FAILED,
                    OperationFailure.of(NeuralTexts.NOTHING_TO_SAMPLE, item));
            return;
        }
        final Optional<DatasetFile> before = sameAtPath();
        final DatasetFile now = before.map(file -> DatasetFile.ofItems(item, file.samples() + sampled,
                file.synthetic() + synthetic, file.source().equals(source) ? source : "").asGrowthOf(file))
                .orElse(DatasetFile.ofItems(item, sampled, synthetic, source));
        // Looked at again, as another item's SAMPLE into the same path may have written its own while this one read.
        if (before.isEmpty() && pathTaken() || !NeuralFiles.write(level, network, via, path, now.write())) {
            // Read into nothing, the items would be gone for no sample: they go back where they were read from.
            final long waits = giveBack();
            final String back = Long.toString(sampled - waits);
            settle(OperationRecord.STATUS_FAILED, waits <= 0L
                    ? OperationFailure.of(NeuralTexts.NOT_WRITTEN_GIVEN_BACK, path, back)
                    : OperationFailure.of(NeuralTexts.NOT_WRITTEN_SOME_WAIT, path, back, Long.toString(waits)));
            sampled = 0L;
            synthetic = 0L;
            return;
        }
        NeuralState.of(level.getServer()).seeDataset(network, via, path, now);
        settle(sampled >= demand ? OperationRecord.STATUS_COMPLETED : OperationRecord.STATUS_PARTIAL,
                OperationFailure.NONE);
    }

    /*
     * Puts the items read back into storage, the synthetic ones as synthetic. The room they left may be taken by now:
     * the network is owed what finds none, which the world saves and puts in as soon as there is some. How many wait.
     */
    private long giveBack() {
        final NetworkStorage storage = NetworkStorage.of(level, network);
        final long plain = sampled - synthetic;
        final long plainBack = plain > 0L ? storage.insert(key, plain) : 0L;
        final long syntheticBack = synthetic > 0L
                ? SyntheticFlow.generating(() -> storage.insert(key, synthetic)) : 0L;
        final long waits = sampled - plainBack - syntheticBack;
        SyntheticFlow.owed(level.getServer(), key, synthetic - syntheticBack);
        InTransit.of(level.getServer()).owe(network, key, waits);
        return waits;
    }

    /* The dataset already at the path when it is of the same kind and item, which a new read grows. */
    private Optional<DatasetFile> sameAtPath() {
        return NeuralFiles.read(level, network, via, path).map(DatasetFile::read)
                .filter(file -> file.kind() == kind && file.item().equals(item));
    }

    /*
     * Whether the path holds something else than a dataset of the same kind and item: another item's samples, or any
     * other file, which writing there would wipe.
     */
    private boolean pathTaken() {
        return sameAtPath().isEmpty() && (NeuralFiles.sizeOf(level, network, via, path) > 0L
                || NeuralFiles.read(level, network, via, path).isPresent());
    }

    private void finishWith(final DatasetFile read, final long count) {
        sampled = count;
        // Read again into the same file, it stays the same dataset, so a model learns only what is new in it.
        final DatasetFile dataset = sameAtPath().map(read::asGrowthOf).orElse(read);
        if (!NeuralFiles.write(level, network, via, path, dataset.write())) {
            settle(OperationRecord.STATUS_FAILED, OperationFailure.of(NeuralTexts.NOT_WRITTEN, path));
            return;
        }
        NeuralState.of(level.getServer()).seeDataset(network, via, path, dataset);
        settle(OperationRecord.STATUS_COMPLETED, OperationFailure.NONE);
    }

    private void settle(final byte how, final OperationFailure why) {
        status = how;
        cause = why;
        done = true;
        // Written, or given back: a save counts nothing of it as held any more.
        SyntheticFlow.held(level.getServer(), operationId, key, 0L);
    }
}
