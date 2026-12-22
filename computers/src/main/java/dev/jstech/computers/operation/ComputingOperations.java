/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation;

import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.crafting.MultiStagePattern;
import dev.jstech.computers.crafting.ProcessingPattern;
import dev.jstech.computers.engine.CraftRequest;
import dev.jstech.computers.neural.NeuralWork;
import dev.jstech.computers.quantum.OptimizeOperation;
import dev.jstech.computers.quantum.QuantumProblem;
import dev.jstech.computers.quantum.QuantumTarget;
import dev.jstech.computers.quantum.WalletSearches;
import dev.jstech.computers.storage.IDataSink;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.workshop.UpdateRequest;
import dev.jstech.core.jstechseries.network.NetworkCategory;
import dev.jstech.core.jstechseries.operation.IOperationArgs;
import dev.jstech.core.jstechseries.operation.OperationCategory;
import dev.jstech.core.jstechseries.operation.OperationTypeRegistry;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.core.jstechseries.operation.OperationStatus;
import dev.jstech.core.jstechseries.operation.OperationType;
import dev.jstech.core.jstechseries.tier.IndustrialTier;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.uuid.NodeUuid;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * The Operation types the computing mod declares in the core registry, one per verb the network runs,
 * with a typed argument record and a handler that hands the request to the Mainframe. Every live
 * {@link INetworkOperation} names one of these ids, the lifecycle events on {@link JsCore#events()} carry
 * it, and another mod can look a type up (or submit through its handler) without a class dependency on
 * the computing mod's internals.
 *
 * <p>The handlers return the status the request settled or was accepted at: a timed Operation is accepted
 * as PENDING and finishes on its own ticks; an instant one runs to COMPLETED on the spot.
 */
@TextHolder
public final class ComputingOperations {

    private static final String NAMESPACE = OperationTypeId.NAMESPACE;

    /*
     * The ones a log has a kind for name it rather than spelling their id again, so that the id an Operation
     * is registered under and the number its rows are written with cannot drift apart.
     */
    public static final String SELECT = OperationTypeId.SELECT.registryId();
    public static final String INSERT = OperationTypeId.INSERT.registryId();
    public static final String DELETE = OperationTypeId.DELETE.registryId();
    public static final String MOVE = OperationTypeId.MOVE.registryId();
    public static final String CRAFT = OperationTypeId.CRAFT.registryId();
    public static final String ANALYZE = OperationTypeId.ANALYZE.registryId();
    public static final String REINDEX = OperationTypeId.REINDEX.registryId();
    public static final String VACUUM = OperationTypeId.VACUUM.registryId();
    public static final String DROP = OperationTypeId.DROP.registryId();
    public static final String UPDATE = OperationTypeId.UPDATE.registryId();
    public static final String SAMPLE = OperationTypeId.SAMPLE.registryId();
    public static final String TRAIN = OperationTypeId.TRAIN.registryId();
    public static final String INFER = OperationTypeId.INFER.registryId();
    public static final String LOAD = OperationTypeId.LOAD.registryId();
    public static final String OPTIMIZE = OperationTypeId.OPTIMIZE.registryId();
    public static final String CRACK = OperationTypeId.CRACK.registryId();

    /* The rest read as a kind the log already has: a craft, however the network goes about it. */
    public static final String PROCESSING = NAMESPACE + ":processing";
    public static final String MULTI_STAGE = NAMESPACE + ":multi_stage";

    /*
     * A lock taken and let go is a row of the log like any other, its servers its SubOperations
     * (computers/docs/design/operations.md).
     */
    public static final String LOCK = OperationTypeId.LOCK.registryId();
    public static final String UNLOCK = OperationTypeId.UNLOCK.registryId();

    private static final EnumSet<NetworkCategory> ORCHESTRATED = EnumSet.of(NetworkCategory.C);

    /* What each kind is called where a player reads it: the language's own word, in every language alike. */
    public static final TextKey SELECT_NAME = TextKey.of("jsc.operation.kind.select", "SELECT");
    public static final TextKey INSERT_NAME = TextKey.of("jsc.operation.kind.insert", "INSERT");
    public static final TextKey DELETE_NAME = TextKey.of("jsc.operation.kind.delete", "DELETE");
    public static final TextKey MOVE_NAME = TextKey.of("jsc.operation.kind.move", "MOVE");
    public static final TextKey CRAFT_NAME = TextKey.of("jsc.operation.kind.craft", "CRAFT");
    public static final TextKey PROCESSING_NAME = TextKey.of("jsc.operation.kind.processing", "CRAFT by machine");
    public static final TextKey MULTI_STAGE_NAME = TextKey.of("jsc.operation.kind.multi_stage", "CRAFT in stages");
    public static final TextKey UPDATE_NAME = TextKey.of("jsc.operation.kind.update", "UPDATE");
    public static final TextKey ANALYZE_NAME = TextKey.of("jsc.operation.kind.analyze", "ANALYZE");
    public static final TextKey REINDEX_NAME = TextKey.of("jsc.operation.kind.reindex", "REINDEX");
    public static final TextKey VACUUM_NAME = TextKey.of("jsc.operation.kind.vacuum", "VACUUM");
    public static final TextKey DROP_NAME = TextKey.of("jsc.operation.kind.drop", "DROP");
    public static final TextKey LOCK_NAME = TextKey.of("jsc.operation.kind.lock", "LOCK");
    public static final TextKey UNLOCK_NAME = TextKey.of("jsc.operation.kind.unlock", "UNLOCK");
    public static final TextKey SAMPLE_NAME = TextKey.of("jsc.operation.kind.sample", "SAMPLE");
    public static final TextKey TRAIN_NAME = TextKey.of("jsc.operation.kind.train", "TRAIN");
    public static final TextKey INFER_NAME = TextKey.of("jsc.operation.kind.infer", "INFER");
    public static final TextKey LOAD_NAME = TextKey.of("jsc.operation.kind.load", "LOAD");
    public static final TextKey OPTIMIZE_NAME = TextKey.of("jsc.operation.kind.optimize", "OPTIMIZE");
    public static final TextKey CRACK_NAME = TextKey.of("jsc.operation.kind.crack", "CRACK");

    private ComputingOperations() {
    }

    /** A pull out of the network into {@code destination}; {@code sources} narrows the Servers it draws from. */
    public record PullArgs(MainframeBlockEntity mainframe, StorageKey key, long demand, IDataSink destination,
                           String label, @Nullable Set<NodeUuid> sources, OperationPriority priority)
            implements IOperationArgs {
    }

    /** A write into the network of items the caller already holds. */
    public record InsertArgs(MainframeBlockEntity mainframe, StorageKey key, long amount, String label,
                             OperationPriority priority) implements IOperationArgs {
    }

    /** A craft of {@code demand} of {@code key} through whatever recipes the network holds. */
    public record CraftArgs(MainframeBlockEntity mainframe, StorageKey key, long demand, boolean partial,
                            String label, OperationPriority priority) implements IOperationArgs {
    }

    /** One machine recipe run for {@code demand} of its primary output. */
    public record ProcessingArgs(MainframeBlockEntity mainframe, ProcessingPattern pattern, long demand,
                                 String label, OperationPriority priority) implements IOperationArgs {
    }

    /** One multi-stage pipeline run for {@code demand} of its final result. */
    public record MultiStageArgs(MainframeBlockEntity mainframe, MultiStagePattern pattern, long demand,
                                 String label, OperationPriority priority) implements IOperationArgs {
    }

    /** An instant index maintenance run (ANALYZE, REINDEX, VACUUM) on a network. */
    public record IndexArgs(MainframeBlockEntity mainframe, ServerLevel level) implements IOperationArgs {
    }

    /** An instant DROP: destroys {@code key} on the network, or everything when {@code key} is null. */
    public record DropArgs(MainframeBlockEntity mainframe, ServerLevel level, @Nullable StorageKey key)
            implements IOperationArgs {
    }

    /** A change to an item the network holds by a personal-use card of the computer the request names. */
    public record UpdateArgs(MainframeBlockEntity mainframe, UpdateRequest request, OperationPriority priority)
            implements IOperationArgs {
    }

    /** A manual reservation of {@code demand} of {@code key}, or its release. */
    public record LockArgs(MainframeBlockEntity mainframe, StorageKey key, long demand,
                           @Nullable Set<NodeUuid> sources) implements IOperationArgs {
    }

    /**
     * A SAMPLE of {@code demand} of {@code key} into the dataset at {@code path}, as node {@code via} reaches it, from
     * the server called {@code from} or, when it is empty, the whole network (computers/docs/design/ai.md).
     */
    public record SampleArgs(MainframeBlockEntity mainframe, StorageKey key, long demand, String from, NodeUuid via,
                             String path, String label, OperationPriority priority) implements IOperationArgs {
    }

    /** A TRAIN of the model called {@code model} on the dataset at {@code dataset}, on {@code on} or the fastest. */
    public record TrainArgs(MainframeBlockEntity mainframe, String model, String dataset, NodeUuid via, String on,
                            long checkpointTicks, String label, OperationPriority priority) implements IOperationArgs {
    }

    /** An INFER of {@code demand} of {@code key}, with {@code model} when given, into {@code into} when given. */
    public record InferArgs(MainframeBlockEntity mainframe, StorageKey key, long demand, @Nullable String model,
                            String into, String label, OperationPriority priority) implements IOperationArgs {
    }

    /** A LOAD of the model called {@code model} on the machine called {@code on}. */
    public record LoadArgs(MainframeBlockEntity mainframe, String model, String on, String label,
                           OperationPriority priority) implements IOperationArgs {
    }

    /**
     * An OPTIMIZE of {@code problem} on a quantum computer of the network, about {@code key} when it is about an item;
     * {@code answered} hears whether it was answered as it settles (computers/docs/design/quantum.md).
     */
    public record OptimizeArgs(MainframeBlockEntity mainframe, QuantumProblem problem, @Nullable StorageKey key,
                               String label, Consumer<Boolean> answered, OperationPriority priority)
            implements IOperationArgs {
    }

    /**
     * A CRACK of the wallet {@code target} on a quantum computer of the network; {@code found} hears its key as it
     * settles, or nothing (computers/docs/design/quantum.md).
     */
    public record CrackArgs(MainframeBlockEntity mainframe, QuantumTarget target, String label,
                            Consumer<String> found, OperationPriority priority) implements IOperationArgs {
    }

    /** Declares every type once; safe to call again (a second registration is refused by the registry). */
    public static void register(final OperationTypeRegistry registry) {
        if (registry.contains(SELECT)) {
            return;
        }
        // Every kind that asks for work goes in through the network's door, to whichever engine runs there.
        registry.register(timed(SELECT, SELECT_NAME, PullArgs.class, OperationCategory.STORAGE, a -> accepted(
                a.mainframe().networkOperations().pull(a.key(), a.demand(), a.destination(), a.label(), a.sources()),
                a.priority())));
        registry.register(timed(MOVE, MOVE_NAME, PullArgs.class, OperationCategory.STORAGE, a -> accepted(
                a.mainframe().networkOperations().move(a.key(), a.demand(), a.destination(), a.label(), a.sources()),
                a.priority())));
        registry.register(timed(DELETE, DELETE_NAME, PullArgs.class, OperationCategory.STORAGE, a -> accepted(
                a.mainframe().networkOperations().export(a.key(), a.demand(), a.destination(), a.label()),
                a.priority())));
        registry.register(timed(INSERT, INSERT_NAME, InsertArgs.class, OperationCategory.STORAGE, a -> accepted(
                a.mainframe().networkOperations().push(a.key(), a.amount(), a.label()), a.priority())));
        registry.register(timed(CRAFT, CRAFT_NAME, CraftArgs.class, OperationCategory.CRAFTING, a -> accepted(
                a.mainframe().networkOperations().craft(CraftRequest.of(a.key(), a.demand(), a.partial(), a.label(),
                        null)), a.priority())));
        registry.register(timed(PROCESSING, PROCESSING_NAME, ProcessingArgs.class, OperationCategory.CRAFTING,
                a -> accepted(a.mainframe().networkOperations().process(a.pattern(), a.demand(), a.label()),
                        a.priority())));
        registry.register(timed(MULTI_STAGE, MULTI_STAGE_NAME, MultiStageArgs.class, OperationCategory.CRAFTING,
                a -> accepted(a.mainframe().networkOperations().pipeline(a.pattern(), a.demand(), a.label()),
                        a.priority())));
        // An UPDATE changes what is stored and never makes anything: it is storage work, never a craft's.
        registry.register(timed(UPDATE, UPDATE_NAME, UpdateArgs.class, OperationCategory.STORAGE, a -> accepted(
                a.mainframe().networkOperations().update(a.request()), a.priority())));
        registry.register(instant(ANALYZE, ANALYZE_NAME, IndexArgs.class, OperationCategory.NETWORK, a -> {
            a.mainframe().networkIndex().analyzeIncremental(a.level(), a.mainframe().networkUuid());
            return OperationStatus.COMPLETED;
        }));
        // The AI's: a SAMPLE reads stored items away; a TRAIN, an INFER and a LOAD are the machines' work.
        registry.register(timed(SAMPLE, SAMPLE_NAME, SampleArgs.class, OperationCategory.STORAGE, a -> accepted(
                NeuralWork.sample(a.mainframe(), a.key(), a.demand(), a.from(), a.via(), a.path(), a.label())
                        .operation(), a.priority())));
        registry.register(timed(TRAIN, TRAIN_NAME, TrainArgs.class, OperationCategory.NETWORK, a -> accepted(
                NeuralWork.train(a.mainframe(), a.model(), a.dataset(), a.via(), a.on(), a.checkpointTicks(),
                        a.label()).operation(), a.priority())));
        registry.register(timed(INFER, INFER_NAME, InferArgs.class, OperationCategory.STORAGE, a -> accepted(
                NeuralWork.infer(a.mainframe(), a.key(), a.demand(), a.model(), a.into(), a.label()).operation(),
                a.priority())));
        registry.register(timed(LOAD, LOAD_NAME, LoadArgs.class, OperationCategory.NETWORK, a -> accepted(
                NeuralWork.load(a.mainframe(), a.model(), a.on(), a.label()).operation(), a.priority())));
        // A planner's search, on a quantum computer's processor.
        registry.register(timed(OPTIMIZE, OPTIMIZE_NAME, OptimizeArgs.class, OperationCategory.CRAFTING,
                a -> accepted(a.mainframe().submitNeural((level, network) -> new OptimizeOperation(level, network,
                        a.problem(), a.key(), a.label(), () -> true, a.answered())), a.priority())));
        registry.register(timed(CRACK, CRACK_NAME, CrackArgs.class, OperationCategory.NETWORK,
                a -> accepted(WalletSearches.search(a.mainframe(), a.target(), a.label(), () -> true, a.found()),
                        a.priority())));
        registry.register(instant(REINDEX, REINDEX_NAME, IndexArgs.class, OperationCategory.NETWORK, a -> {
            a.mainframe().networkIndex().rebuild(a.level(), a.mainframe().networkUuid());
            return OperationStatus.COMPLETED;
        }));
        registry.register(instant(VACUUM, VACUUM_NAME, IndexArgs.class, OperationCategory.NETWORK, a -> {
            a.mainframe().networkIndex().vacuum(a.level(), a.mainframe().networkUuid());
            return OperationStatus.COMPLETED;
        }));
        registry.register(instant(DROP, DROP_NAME, DropArgs.class, OperationCategory.STORAGE, a -> {
            if (a.key() == null) {
                a.mainframe().networkIndex().dropAll(a.level(), a.mainframe().networkUuid(), a.mainframe().hostname());
            } else {
                a.mainframe().networkIndex().dropType(a.level(), a.mainframe().networkUuid(), a.key(), null,
                        a.mainframe().hostname());
            }
            return OperationStatus.COMPLETED;
        }));
        registry.register(instant(LOCK, LOCK_NAME, LockArgs.class, OperationCategory.CONCURRENCY, a ->
                a.mainframe().lockType(a.key(), a.demand(), a.sources()) > 0L
                        ? OperationStatus.COMPLETED : OperationStatus.RESOURCE_LOCKED));
        registry.register(instant(UNLOCK, UNLOCK_NAME, LockArgs.class, OperationCategory.CONCURRENCY, a -> {
            a.mainframe().unlockType(a.key());
            return OperationStatus.COMPLETED;
        }));
    }

    /*
     * These kinds are the Mainframe's own work, never a machine's: their arguments name the Mainframe, so each is
     * written on what its request carries alone.
     */
    private static <T extends IOperationArgs> OperationType<T> timed(final String id, final TextKey name,
                                                                   final Class<T> args,
                                                                   final OperationCategory category,
                                                                   final Function<T, OperationStatus> work) {
        return new OperationType<>(id, name, args, category, IndustrialTier.T1, ORCHESTRATED,
                request -> work.apply(request.args()));
    }

    /**
     * An Operation whose handler settles at once. It is the same type as a timed one: the difference lives
     * in what the handler returns, not in the type, so this only names the intent at the call site.
     */
    private static <T extends IOperationArgs> OperationType<T> instant(final String id, final TextKey name,
                                                                     final Class<T> args,
                                                                     final OperationCategory category,
                                                                     final Function<T, OperationStatus> work) {
        return timed(id, name, args, category, work);
    }

    /** A submitted timed Operation is PENDING until the Mainframe ticks it; a refused one is FAILED. */
    private static OperationStatus accepted(@Nullable final INetworkOperation operation,
                                            final OperationPriority priority) {
        if (operation == null) {
            return OperationStatus.FAILED;
        }
        operation.setPriority(priority);
        return OperationStatus.PENDING;
    }
}
