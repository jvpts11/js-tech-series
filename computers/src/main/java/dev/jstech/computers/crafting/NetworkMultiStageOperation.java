/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.crafting;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.operation.ComputingOperations;
import dev.jstech.computers.operation.INetworkOperation;
import dev.jstech.computers.operation.IPersistentOperation;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.jstechseries.operation.OperationFailure;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.core.persistence.SavedValue;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * Runs a {@link MultiStagePattern} as an ordered pipeline: it submits one stage at a time to the Mainframe (a
 * bench craft via {@code submitNetworkCraft}, a processing step via {@code submitNetworkProcessing}) and only
 * starts the next stage once the current one is done. What a machine stage makes is held in the pipeline's own pool,
 * apart from the network, and the next machine stage takes it from there; a bench stage plans against the network,
 * so the pool goes into the network just before one starts, and the last stage delivers to the network. If a stage
 * fails, the whole craft fails and the pool goes back to the network. The stages themselves are real operations the
 * Mainframe ticks; this sequences them.
 */
@TextHolder
public final class NetworkMultiStageOperation implements IPersistentOperation {

    public static final String KIND = "multi";

    /** A pipeline with nothing in it, which is a pattern that was saved wrong. */
    private static final TextKey NO_STAGES = TextKey.of("jsc.operation.failure.no_stages",
            "the pattern has no stages in it");

    /** A stage that could not be started at all: nothing is set up to carry it out. */
    private static final TextKey STAGE_WOULD_NOT_START = TextKey.of("jsc.operation.failure.stage_would_not_start",
            "stage %s of %s could not be started");

    /** A stage that ran and failed without saying why. */
    private static final TextKey STAGE_FAILED = TextKey.of("jsc.operation.failure.stage_failed",
            "stage %s of %s failed");

    private final MainframeBlockEntity mainframe;
    private final MultiStagePattern pattern;
    private final long requested;
    private final String requesterLabel;
    private final StorageKey resultKey;
    private final UUID operationId;

    private int stageIndex;
    private INetworkOperation currentStage;
    // After a reload: the id of the stage this pipeline was waiting on, until the Mainframe hands it back.
    @Nullable
    private UUID pendingStageId;
    private boolean done;
    /* Whether a stage made less than it was asked: the pipeline goes on with what it made, and ends partial. */
    private boolean cameShort;
    /* What the last stage delivered to the network, the pipeline's own made. */
    private long delivered;
    private byte status = OperationRecord.STATUS_PROCESSING;
    private OperationFailure cause = OperationFailure.NONE;
    private OperationPriority priority = OperationPriority.DEFAULT;
    private Runnable onSettle;
    /* What the machine stages made for the stages after them, kept off the network; null off a server. */
    @Nullable
    private final HeldIo pool;

    public NetworkMultiStageOperation(final MainframeBlockEntity mainframe, final MultiStagePattern pattern,
                                      final long requested, final String requesterLabel) {
        this(mainframe, pattern, requested, requesterLabel, UUID.randomUUID());
    }

    private NetworkMultiStageOperation(final MainframeBlockEntity mainframe, final MultiStagePattern pattern,
                                       final long requested, final String requesterLabel, final UUID operationId) {
        this.mainframe = mainframe;
        this.pattern = pattern;
        this.requested = requested;
        this.requesterLabel = requesterLabel;
        this.resultKey = finalResultKey(pattern);
        this.operationId = operationId;
        this.pool = mainframe.getLevel() instanceof ServerLevel server && mainframe.networkUuid() != null
                ? new HeldIo(server, mainframe.networkUuid()) : null;
        if (pattern.stages().isEmpty()) {
            status = OperationRecord.STATUS_FAILED;
            cause = OperationFailure.of(NO_STAGES);
            finish();
        }
    }

    @Override
    public UUID operationId() {
        return operationId;
    }

    @Override
    public String typeId() {
        return ComputingOperations.MULTI_STAGE;
    }

    @Override
    public CompoundTag saveState(final HolderLookup.Provider registries) {
        final CompoundTag tag = new CompoundTag();
        tag.putString(KIND_KEY, KIND);
        tag.putUUID(ID_KEY, operationId);
        final RegistryOps<Tag> ops = RegistryOps.create(NbtOps.INSTANCE, registries);
        MultiStagePattern.CODEC.encodeStart(ops, pattern).result().ifPresent(t -> tag.put("Pattern", t));
        tag.putLong("Requested", requested);
        tag.putString("Label", requesterLabel);
        tag.putByte(NetworkCraftOperation.PRIORITY_KEY, (byte) priority.id());
        tag.putInt("StageIndex", stageIndex);
        tag.putBoolean("Short", cameShort);
        followStage();
        if (currentStage instanceof IPersistentOperation stage && !currentStage.isDone()) {
            tag.putUUID("StageId", stage.operationId());
        } else if (pendingStageId != null) {
            tag.putUUID("StageId", pendingStageId);
        }
        if (pool != null && !pool.isEmpty()) {
            tag.put("Pool", pool.save(registries));
        }
        return tag;
    }

    /** Rebuilds a pipeline saved by {@link #saveState}; the stage it waited on is handed back via {@link #adoptStage}. */
    @Nullable
    public static NetworkMultiStageOperation restore(final CompoundTag tag, final MainframeBlockEntity mainframe,
                                                     final HolderLookup.Provider registries) {
        final RegistryOps<Tag> ops = RegistryOps.create(NbtOps.INSTANCE, registries);
        final MultiStagePattern pattern = tag.contains("Pattern")
                ? SavedValue.readOr(MultiStagePattern.CODEC.parse(ops, tag.get("Pattern")),
                        JsComputers.LOGGER, "the pattern a saved pipeline was following", null)
                : null;
        if (pattern == null) {
            if (mainframe.getLevel() instanceof ServerLevel server && mainframe.networkUuid() != null) {
                HeldIo.handBack(server, mainframe.networkUuid(), tag.getList("Pool", Tag.TAG_COMPOUND), registries,
                        mainframe.getBlockPos());
            }
            return null;
        }
        final NetworkMultiStageOperation op = new NetworkMultiStageOperation(mainframe, pattern,
                tag.getLong("Requested"), tag.getString("Label"),
                tag.hasUUID(ID_KEY) ? tag.getUUID(ID_KEY) : UUID.randomUUID());
        op.stageIndex = tag.getInt("StageIndex");
        op.cameShort = tag.getBoolean("Short");
        op.pendingStageId = tag.hasUUID("StageId") ? tag.getUUID("StageId") : null;
        op.priority = NetworkCraftOperation.savedPriority(tag);
        if (op.pool != null) {
            op.pool.load(tag.getList("Pool", Tag.TAG_COMPOUND), registries);
        }
        return op;
    }

    @Override
    public OperationPriority priority() {
        return priority;
    }

    @Override
    public void setPriority(final OperationPriority priority) {
        this.priority = Objects.requireNonNull(priority, "priority");
        followStage();
        if (currentStage != null && !currentStage.isDone()) {
            currentStage.setPriority(priority); // the stage in flight is the operation holding the queue
        }
    }

    /** Whether one of its stages runs on a machine: a finished pipeline then passed through one. */
    public boolean hasMachineStage() {
        return pattern.stages().stream().anyMatch(stage -> stage.proc().isPresent());
    }

    /** The id of the stage this restored pipeline was waiting on, or null when it starts its next stage fresh. */
    @Nullable
    public UUID pendingStageId() {
        return pendingStageId;
    }

    /**
     * Hands a restored pipeline the stage operation it was waiting on, running or waiting itself to be planned again
     * (or null when that stage could not be restored, and the pipeline then simply starts the same stage again, which
     * is safe because a stage only moves items once it runs).
     */
    public void adoptStage(@Nullable final INetworkOperation stage) {
        this.currentStage = stage;
        this.pendingStageId = null;
        if (stage instanceof NetworkProcessingOperation proc && proc.isNested() && pool != null) {
            proc.adoptIo(pool); // a machine stage between others hands what it makes to the pool again
        }
    }

    /** The stage this restored pipeline waited on was fully delivered during the restore: move on to the next. */
    public void skipCompletedStage() {
        if (this.stageIndex == this.pattern.stages().size() - 1) {
            this.delivered = this.pattern.stageDemands(this.requested)[this.stageIndex];
        }
        this.currentStage = null;
        this.pendingStageId = null;
        this.stageIndex++;
    }

    @Override
    public void tick(final long throughputBudget) {
        if (done) {
            return;
        }
        followStage();
        if (currentStage == null) {
            if (stageIndex >= pattern.stages().size()) {
                status = cameShort ? OperationRecord.STATUS_PARTIAL : OperationRecord.STATUS_COMPLETED;
                finish();
                return;
            }
            currentStage = startStage(pattern.stages().get(stageIndex));
            if (currentStage == null) {
                status = OperationRecord.STATUS_FAILED;
                cause = OperationFailure.of(STAGE_WOULD_NOT_START, String.valueOf(stageIndex + 1),
                        String.valueOf(pattern.stages().size()));
                finish();
                return;
            }
            currentStage.setPriority(priority); // a stage competes for the queue at the pipeline's level
            return;
        }
        if (currentStage.isDone()) {
            /*
             * Take whatever status the finished stage carried: one that made its share, or part of it, lets the next
             * go on with what it made; one that failed, timed out or was stopped fails the whole pipeline, as the
             * pattern promises.
             */
            final OperationRecord stageRecord = currentStage.toRecord();
            if (stageRecord.status() != OperationRecord.STATUS_COMPLETED
                    && stageRecord.status() != OperationRecord.STATUS_PARTIAL) {
                status = OperationRecord.STATUS_FAILED;
                /*
                 * The stage's own reason, where it gave one: a pipeline that failed because its third stage ran
                 * out of something says that, rather than saying only that a stage failed.
                 */
                cause = stageRecord.cause().isPresent() ? stageRecord.cause()
                        : OperationFailure.of(STAGE_FAILED, String.valueOf(stageIndex + 1),
                                String.valueOf(pattern.stages().size()));
                finish();
                return;
            }
            cameShort |= stageRecord.status() == OperationRecord.STATUS_PARTIAL;
            if (stageIndex == pattern.stages().size() - 1) {
                delivered = stageRecord.moved();
            }
            stageIndex++;
            currentStage = null;
        }
        // Otherwise the Mainframe is ticking the current stage; just wait for it.
    }

    /*
     * The stage in flight, as it stands now: a craft that came back with the world waiting on its machine steps steps
     * aside for the one that plans the rest, which is the stage from then on.
     */
    private void followStage() {
        if (currentStage != null) {
            currentStage = PendingCraftOperation.following(currentStage);
        }
    }

    @Nullable
    private INetworkOperation startStage(final MultiStagePattern.Stage stage) {
        /*
         * Each stage is sized by what the stage after it consumes, never by the final quantity: nine nuggets
         * (one ingot makes nine) smelt one ingot; one iron block (nine ingots) smelts nine.
         */
        final long demand = pattern.stageDemands(requested)[stageIndex];
        final boolean last = stageIndex == pattern.stages().size() - 1;
        if (stage.proc().isPresent()) {
            // A machine stage before the last makes into the pool; the last delivers to the network.
            return mainframe.submitNetworkProcessing(stage.proc().get(), demand, requesterLabel,
                    last || pool == null ? null : pool);
        }
        if (stage.bench().isPresent()) {
            /*
             * The stage carries its own pattern: plan with it so the pipeline runs even when the bench recipe was
             * never loaded into a card's ROM on its own. It plans against the network, so what the machine stages
             * made goes there first.
             */
            if (pool != null) {
                pool.flush();
            }
            final CraftingPattern bench = stage.bench().get();
            return mainframe.submitNetworkCraft(
                    StorageKey.of(bench.result()), demand, true, requesterLabel, bench);
        }
        return null;
    }

    @Nullable
    private static StorageKey finalResultKey(final MultiStagePattern pattern) {
        final MultiStagePattern.Stage last = pattern.finalStage();
        if (last == null) {
            return null;
        }
        if (last.bench().isPresent()) {
            return StorageKey.of(last.bench().get().result());
        }
        if (last.proc().isPresent()) {
            final ProcessingPattern.ProcessingOutput out = last.proc().get().primaryOutput();
            return out == null ? null : out.key();
        }
        return null;
    }

    private void finish() {
        if (done) {
            return;
        }
        done = true;
        followStage();
        if (currentStage != null && !currentStage.isDone()) {
            currentStage.abandon(); // settle the in-flight stage so it returns its ingredients
        }
        if (pool != null) {
            pool.flush(); // whatever the stages made and nothing took goes back to the network
        }
        if (onSettle != null) {
            onSettle.run();
        }
    }

    public NetworkMultiStageOperation onSettle(final Runnable callback) {
        this.onSettle = callback;
        if (done && callback != null) {
            callback.run();
        }
        return this;
    }

    @Override
    public boolean isDone() {
        return done;
    }

    @Override
    public boolean isWaiting() {
        /*
         * While a stage is in flight the pipeline is only waiting on it: the stage is the live operation.
         * Claiming a queue slot here would starve the stage on a single-queue Mainframe, since the pipeline
         * holds the slot to idle while the stage behind it in the list never gets ticked.
         */
        return !done && currentStage != null;
    }

    @Override
    public void abandon() {
        status = OperationRecord.STATUS_DISCARDED;
        finish();
    }

    /**
     * The machine running it went dark suddenly: the stage in flight loses what it carries, and what the pipeline
     * held between its stages is lost with it.
     */
    @Override
    public Map<StorageKey, Long> lose() {
        if (done) {
            return Map.of();
        }
        followStage();
        final Map<StorageKey, Long> carried = new HashMap<>();
        if (currentStage != null && !currentStage.isDone()) {
            currentStage.lose().forEach((key, amount) -> carried.merge(key, amount, Long::sum));
        }
        if (pool != null) {
            pool.drop().forEach((key, amount) -> carried.merge(key, amount, Long::sum));
        }
        abandon();
        return carried;
    }

    @Override
    public void cancel() {
        if (done) {
            return;
        }
        status = OperationRecord.STATUS_DISCARDED;
        followStage();
        if (currentStage != null && !currentStage.isDone()) {
            currentStage.cancel(); // the stage is a logged operation of its own: it reads DISCARDED too
        }
        finish();
    }

    @Override
    public String askedBy() {
        return requesterLabel;
    }

    @Override
    public OperationRecord toRecord() {
        return buildRecord(status);
    }

    @Override
    public OperationRecord liveRecord() {
        return buildRecord(done ? status : OperationRecord.STATUS_PROCESSING);
    }

    /* What it made is what its last stage delivered, nothing until that stage is done: never which stage it is on. */
    private OperationRecord buildRecord(final byte recordStatus) {
        return new OperationRecord(operationId, OperationRecord.TYPE_CRAFT, resultKey, requested, delivered,
                recordStatus, priority, List.of(), List.of()).withCause(cause);
    }
}
