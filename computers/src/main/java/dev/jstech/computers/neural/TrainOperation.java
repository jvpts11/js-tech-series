/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.neural;

import dev.jstech.computers.advancement.JscEvents;
import dev.jstech.computers.ai.CheckpointFile;
import dev.jstech.computers.ai.CheckpointInterval;
import dev.jstech.computers.ai.DatasetFile;
import dev.jstech.computers.ai.ModelFile;
import dev.jstech.computers.ai.TokenShares;
import dev.jstech.computers.ai.TrainWork;
import dev.jstech.computers.ai.WeightWriting;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.RackUnitHost;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.operation.ComputingOperations;
import dev.jstech.computers.operation.IMachineWork;
import dev.jstech.computers.operation.IPersistentOperation;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.jstechseries.operation.OperationFailure;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.util.ShortId;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

/**
 * TRAIN (computers/docs/design/ai.md): teaches a model a dataset's item on an AI Server or on a computer with an AI
 * framework. The work is the samples times the item's tokens times three (training goes forward and back); each tick
 * the machine's graphics and compute cards take their tokens off it (neural processors do not train), shared by
 * priority with whatever else the machine works on. It only moves with its machine loaded and on. At every interval the
 * player chose it writes a checkpoint beside the model, which stops training for the time the disk takes; a sudden
 * power loss goes back to the last checkpoint, a heat trip can corrupt it, and a clean shutdown writes one first and
 * loses nothing. At the end the model is written as its next generation, every item's accuracy worked out again; while
 * its file cannot be written, the training waits with all of its work done.
 */
public final class TrainOperation implements IMachineWork, IPersistentOperation {

    private final UUID operationId;
    private final ServerLevel level;
    private final NetworkUuid network;
    private final NodeUuid machine;
    private final String machineName;
    private final NeuralState.ModelEntry model;
    private final NeuralState.DatasetEntry dataset;
    private final long workTotal;
    private final long checkpointEvery;
    private final String label;
    private OperationPriority priority = OperationPriority.DEFAULT;
    private long workDone;
    private long checkpointWork;
    private long sinceCheckpoint;
    private long writingLeft;
    private long ticks;
    /* The tokens it had of its machine the last tick it worked; 0 before it has worked. */
    private long rate;
    @Nullable
    private NeuralMachines.Found found;
    private boolean off;
    private boolean paused;
    private boolean waiting;
    private boolean done;
    private byte status = OperationRecord.STATUS_PENDING;
    private OperationFailure cause = OperationFailure.NONE;
    private Text causeText = Text.EMPTY;

    public static final String KIND = "train";

    /* How often it looks whether its machine is still there and on. */
    private static final int LOOK_EVERY = 20;
    /* The thermal cut at or below which a checkpoint written is corrupted: a machine at its heat floor. */
    private static final int TRIP_MILLI = 250;

    private TrainOperation(final UUID operationId, final ServerLevel level, final NetworkUuid network,
                           final NodeUuid machine, final String machineName, final NeuralState.ModelEntry model,
                           final NeuralState.DatasetEntry dataset, final long workTotal, final long checkpointEvery,
                           final String label) {
        this.operationId = operationId;
        this.level = level;
        this.network = network;
        this.machine = machine;
        this.machineName = machineName;
        this.model = model;
        this.dataset = dataset;
        this.workTotal = Math.max(1L, workTotal);
        this.checkpointEvery = CheckpointInterval.clamp(checkpointEvery);
        this.label = label;
    }

    /**
     * A training of {@code model} on {@code dataset} on {@code machine}, checkpointing every {@code checkpointEvery}
     * ticks; it picks up from a sound checkpoint of the same training left beside the model.
     */
    public static TrainOperation start(final ServerLevel level, final NetworkUuid network, final NodeUuid machine,
                                       final String machineName, final NeuralState.ModelEntry model,
                                       final NeuralState.DatasetEntry dataset, final long workTotal,
                                       final long checkpointEvery, final String label) {
        final TrainOperation training = new TrainOperation(UUID.randomUUID(), level, network, machine, machineName,
                model, dataset, workTotal, checkpointEvery, label);
        NeuralFiles.read(level, network, model.via(), training.checkpointPath()).map(CheckpointFile::read)
                .filter(saved -> saved.model().equals(model.model().id()) && saved.workTotal() == training.workTotal
                        && !saved.corrupt())
                .ifPresent(saved -> {
                    training.workDone = Math.min(saved.workDone(), training.workTotal);
                    training.checkpointWork = training.workDone;
                });
        return training;
    }

    /** A training saved by {@link #saveState}, or null when what was saved no longer reads. */
    @Nullable
    public static TrainOperation restore(final CompoundTag tag, final ServerLevel level, final NetworkUuid network) {
        final ModelFile model = ModelFile.read(tag.getString("Model"));
        final DatasetFile dataset = DatasetFile.read(tag.getString("Dataset"));
        if (model == null || dataset == null || !tag.hasUUID("Machine") || !tag.hasUUID("ModelVia")
                || !tag.hasUUID("DatasetVia")) {
            return null;
        }
        final TrainOperation training = new TrainOperation(
                tag.hasUUID(ID_KEY) ? tag.getUUID(ID_KEY) : UUID.randomUUID(), level, network,
                new NodeUuid(tag.getUUID("Machine")), tag.getString("MachineName"),
                new NeuralState.ModelEntry(new NodeUuid(tag.getUUID("ModelVia")), tag.getString("ModelPath"), model),
                new NeuralState.DatasetEntry(new NodeUuid(tag.getUUID("DatasetVia")), tag.getString("DatasetPath"),
                        dataset),
                tag.getLong("Total"), tag.getLong("Every"), tag.getString("Label"));
        training.workDone = Math.max(0L, Math.min(training.workTotal, tag.getLong("Done")));
        training.checkpointWork = Math.max(0L, Math.min(training.workDone, tag.getLong("Checkpoint")));
        training.sinceCheckpoint = Math.max(0L, tag.getLong("Since"));
        training.priority = OperationPriority.byId(tag.getByte("Priority"));
        training.paused = tag.getBoolean("Paused");
        return training;
    }

    @Override
    public CompoundTag saveState(final HolderLookup.Provider registries) {
        final CompoundTag tag = new CompoundTag();
        tag.putString(KIND_KEY, KIND);
        tag.putUUID(ID_KEY, operationId);
        tag.putUUID("Machine", machine.value());
        tag.putString("MachineName", machineName);
        tag.putUUID("ModelVia", model.via().value());
        tag.putString("ModelPath", model.path());
        tag.putString("Model", model.model().write());
        tag.putUUID("DatasetVia", dataset.via().value());
        tag.putString("DatasetPath", dataset.path());
        tag.putString("Dataset", dataset.dataset().write());
        tag.putLong("Total", workTotal);
        tag.putLong("Every", checkpointEvery);
        tag.putString("Label", label);
        // A save is a clean stop: the work done so far is kept, as a checkpoint written before stopping keeps it.
        tag.putLong("Done", workDone);
        tag.putLong("Checkpoint", workDone);
        tag.putLong("Since", sinceCheckpoint);
        tag.putByte("Priority", (byte) priority.id());
        tag.putBoolean("Paused", paused);
        return tag;
    }

    @Override
    public UUID operationId() {
        return operationId;
    }

    @Override
    public String typeId() {
        return ComputingOperations.TRAIN;
    }

    @Override
    public void tick(final long throughputBudget) {
        if (done) {
            return;
        }
        status = OperationRecord.STATUS_PROCESSING;
        if (workDone >= workTotal) {
            // All of it is done and only the file is left to write, which needs the machine no more.
            if (ticks++ % LOOK_EVERY == 0) {
                finish();
            }
            return;
        }
        if (ticks++ % LOOK_EVERY == 0) {
            final NeuralMachines.Found now = NeuralMachines.at(level, network, machine).orElse(null);
            // Gone from the network still in the world and no longer running: its power lost, not merely unloaded.
            if (now == null && found != null && found.host().present() && !found.os().isRunning()) {
                stoppedSuddenly();
            }
            found = now;
        }
        if (found == null) {
            waiting = true; // its machine is not loaded, or is off: training waits for it
            return;
        }
        if (!found.machine().running()) {
            stoppedSuddenly();
            waiting = true;
            found = null;
            return;
        }
        off = false;
        waiting = false;
        if (paused) {
            return;
        }
        if (shuttingDown(found)) {
            writeCheckpoint(false); // a clean shutdown keeps everything
            return;
        }
        // Its accelerators at full, and nothing generated: what it trains with is no token of an answer.
        NeuralMachines.worked(found, level.getGameTime(), 0L, 0L);
        if (writingLeft > 0L) {
            if (--writingLeft == 0L) {
                writeCheckpoint(found.machine().thermalMilli() <= TRIP_MILLI);
            }
            return;
        }
        final long full = found.machine().trainTokens(model.model().bytes());
        if (full <= 0L) {
            waiting = true;
            note(NeuralTexts.NO_MACHINE);
            return;
        }
        // The machine's accelerators are shared with the other TRAINs and the INFERs on it, after its conversations.
        final long now = level.getGameTime();
        NeuralMachines.SHARES.ask(machine, this, priority.id(), now);
        final long tokens = BigInteger.valueOf(Math.max(0L, full - TokenLeases.heldOn(machine)))
                .multiply(BigInteger.valueOf(NeuralMachines.SHARES.shareOf(machine, this, now)))
                .divide(BigInteger.valueOf(TokenShares.WHOLE)).longValue();
        if (tokens <= 0L) {
            return; // the tick it asks on, before its share, or a machine its conversations hold whole
        }
        rate = tokens;
        workDone = workDone > Long.MAX_VALUE - tokens ? Long.MAX_VALUE : workDone + tokens;
        if (workDone >= workTotal) {
            finish();
        } else if (++sinceCheckpoint >= checkpointEvery) {
            sinceCheckpoint = 0L;
            // Beside the model, so at the pace of the drive the model is on, whichever machine trains it.
            writingLeft = Math.max(1L, WeightWriting.ticks(model.model().bytes(), NeuralFiles.tierOf(level, network,
                    model.via(), model.path())));
        }
    }

    @Override
    public boolean isDone() {
        return done;
    }

    @Override
    public boolean isWaiting() {
        return waiting && !done;
    }

    @Override
    public void abandon() {
        settle(OperationRecord.STATUS_DISCARDED, OperationFailure.NONE);
    }

    /** Stops it, writing a checkpoint first so a TRAIN of the same picks up where it stopped. */
    @Override
    public void cancel() {
        if (!done && workDone > checkpointWork) {
            writeCheckpoint(false);
        }
        settle(OperationRecord.STATUS_DISCARDED, OperationFailure.NONE);
    }

    @Override
    public boolean pause(final boolean paused) {
        this.paused = paused;
        return true;
    }

    @Override
    public boolean paused() {
        return paused;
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

    /* The log's row is of what it teaches, counted in samples: its dataset's item, whatever the model's icon. */
    @Override
    public OperationRecord toRecord() {
        final DatasetFile data = dataset.dataset();
        final Item taught = data.kind() == DatasetFile.Kind.ITEMS || data.kind() == DatasetFile.Kind.STOCK
                ? ModelIcons.itemOf(data.item()) : Items.AIR;
        final long samples = Math.max(1L, model.model().unseen(data));
        final String about = AiStatements.about(data.kind(), data.item());
        return new OperationRecord(operationId, OperationRecord.TYPE_TRAIN, taught == Items.AIR
                ? ModelIcons.keyOf(model.model()) : StorageKey.of(taught), samples, BigInteger.valueOf(samples)
                .multiply(BigInteger.valueOf(permille())).divide(BigInteger.valueOf(1_000L)).longValue(), status,
                priority, List.of(new OperationRecord.MoveRow(dataset.path(), data.samples(), machineName)),
                List.of(), 0L, 0L, cause, "", "", about.isEmpty() && taught == Items.AIR ? model.model().name()
                : about).withQuery(AiStatements.train(model.model().name(), dataset.path(), machineName));
    }

    @Override
    public OperationRecord liveRecord() {
        if (done) {
            return toRecord();
        }
        final OperationRecord live = toRecord().withStatus(waiting ? OperationRecord.STATUS_WAITING
                : OperationRecord.STATUS_PROCESSING);
        return paused ? live.withHold(OperationRecord.HOLD_PAUSED) : live;
    }

    /** The dataset it learns from. */
    public NeuralState.DatasetEntry dataset() {
        return dataset;
    }

    /** How often it writes a checkpoint, in ticks. */
    public long checkpointEvery() {
        return checkpointEvery;
    }

    /** How long it has to go at the share of its machine it has now, in ticks; -1 while its machine is off or away. */
    public long ticksLeft() {
        final long full = found == null ? 0L : found.machine().trainTokens(model.model().bytes());
        return full <= 0L ? -1L : TrainWork.ticks(workLeft(), rate > 0L ? rate : full);
    }

    /** Why it waits or what went wrong last, or none. */
    public OperationFailure cause() {
        return cause;
    }

    /** The same, as a line a player reads, empty for none. */
    public Text causeText() {
        return causeText;
    }

    /** Whether it waits for its machine. */
    public boolean waiting() {
        return waiting;
    }

    /** How much of the work is done, in thousandths. */
    public long permille() {
        return Math.min(1_000L, BigInteger.valueOf(workDone).multiply(BigInteger.valueOf(1_000L))
                .divide(BigInteger.valueOf(workTotal)).longValue());
    }

    /** The work left, in tokens. */
    public long workLeft() {
        return Math.max(0L, workTotal - workDone);
    }

    /** The model it trains. */
    public NeuralState.ModelEntry model() {
        return model;
    }

    /** The machine it trains on, by name. */
    public String machineName() {
        return machineName;
    }

    /** The work done at its last checkpoint, in tokens. */
    public long checkpointWork() {
        return checkpointWork;
    }

    private String checkpointPath() {
        return NeuralFiles.beside(model.path(), NeuralFiles.stem(model.path()) + "." + CheckpointFile.EXTENSION);
    }

    /* Its machine stopped at once: what it did since its last checkpoint is lost, once for each stop. */
    private void stoppedSuddenly() {
        if (off) {
            return;
        }
        workDone = checkpointWork;
        sinceCheckpoint = 0L;
        writingLeft = 0L;
        off = true;
        note(NeuralTexts.INTERRUPTED, machineName);
    }

    private boolean shuttingDown(final NeuralMachines.Found at) {
        if (at.os() instanceof RackUnitHost unit) {
            return unit.goingDown();
        }
        return at.host().block() instanceof AbstractComputerBlockEntity computer && computer.goingDown();
    }

    /* Writes a checkpoint beside the model; one written at the heat floor is corrupted, and worth nothing. */
    private void writeCheckpoint(final boolean corrupt) {
        final CheckpointFile checkpoint = new CheckpointFile(model.model().id(), operationId, workDone, workTotal,
                model.model().bytes(), corrupt);
        if (NeuralFiles.write(level, network, model.via(), checkpointPath(), checkpoint.write())) {
            checkpointWork = corrupt ? 0L : workDone;
            if (corrupt) {
                note(NeuralTexts.CORRUPT_CHECKPOINT, machineName);
            }
        } else {
            note(NeuralTexts.NOT_WRITTEN, checkpointPath());
        }
    }

    /* Writes the model's next generation, as its file holds it now with the dataset's item learned. */
    private void finish() {
        final Optional<ModelFile> there = NeuralFiles.read(level, network, model.via(), model.path())
                .map(ModelFile::read);
        if (there.isEmpty() && !NeuralFiles.answers(level, network, model.via(), model.path())) {
            waitToWrite(); // the computer that keeps it is off or away, which says nothing of the file
            return;
        }
        final ModelFile now = there.filter(read -> read.id().equals(model.model().id())).orElse(null);
        if (now == null) {
            // Deleted, or another model written in its place, while it was trained: there is nothing to teach.
            settle(OperationRecord.STATUS_FAILED, OperationFailure.of(NeuralTexts.FILE_GONE, model.path()));
            return;
        }
        final ModelFile trained = now.trainedOn(dataset.dataset(), now.parent());
        if (!NeuralFiles.write(level, network, model.via(), model.path(), trained.write())) {
            waitToWrite();
            return;
        }
        NeuralState.of(level.getServer()).seeModel(network, model.via(), model.path(), trained);
        NeuralFiles.delete(level, network, model.via(), checkpointPath());
        if (trained.collapsed()) {
            // Whoever runs the machine that trained it watched it collapse.
            if (found != null) {
                JscEvents.awardOperator(found.host().block(), JscEvents.MODEL_COLLAPSE);
            } else {
                JscEvents.awardActing(level, JscEvents.MODEL_COLLAPSE, null);
            }
            settle(OperationRecord.STATUS_COMPLETED, OperationFailure.of(NeuralTexts.COLLAPSED, trained.name(),
                    Integer.toString(trained.syntheticBp() / 100)));
            return;
        }
        // A machine serves what it loaded until it loads again, as a real one: said, or the training looks wasted.
        final String stale = servedAsItWas();
        settle(OperationRecord.STATUS_COMPLETED, stale.isEmpty() ? OperationFailure.NONE
                : OperationFailure.of(NeuralTexts.SERVES_AS_LOADED, trained.name(), stale));
    }

    /*
     * The machines of this network with the model in their memory as it was before this training, by name; empty for
     * none. A copy of the file taken to another network is that network's own, whatever happens to this one.
     */
    private String servedAsItWas() {
        final List<String> names = new ArrayList<>();
        NeuralState.of(level.getServer()).allLoaded().forEach((node, models) -> {
            if (models.stream().anyMatch(loaded -> loaded.network().equals(network)
                    && loaded.model().id().equals(model.model().id()))) {
                names.add(NeuralFiles.host(level, network, node).map(NetworkHosts.Host::hostname)
                        .orElse(ShortId.of(node.value().toString())));
            }
        });
        return String.join(", ", names);
    }

    /*
     * Keeps what it learned until the model's file can be written: hours of work are not thrown away because a computer
     * is off or its disk is full for now. Whoever does not want to wait stops it.
     */
    private void waitToWrite() {
        waiting = true;
        note(NeuralTexts.WAITS_TO_WRITE, model.path());
    }

    /* Notes why it waits or what went wrong, for the log and for a player alike. */
    private void note(final TextKey why, final String... args) {
        cause = OperationFailure.of(why, args);
        causeText = why.with((Object[]) args);
    }

    private void settle(final byte how, final OperationFailure why) {
        if (done) {
            return;
        }
        status = how;
        cause = why;
        done = true;
        waiting = false;
    }
}
