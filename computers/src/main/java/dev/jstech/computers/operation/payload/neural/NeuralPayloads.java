/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.neural;

import dev.jstech.computers.ai.Architecture;
import dev.jstech.computers.ai.ModelFile;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.client.os.NeuralKeys;
import dev.jstech.computers.client.os.NeuralManagerApp;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.neural.IqlAiRunner;
import dev.jstech.computers.neural.NeuralFiles;
import dev.jstech.computers.neural.NeuralState;
import dev.jstech.computers.neural.NeuralTexts;
import dev.jstech.computers.neural.NeuralWork;
import dev.jstech.computers.operation.INetworkOperation;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.operation.payload.network.NetworkLookup;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.program.iql.IqlParseResult;
import dev.jstech.computers.program.iql.IqlParser;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.util.ShortId;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.jetbrains.annotations.Nullable;

/**
 * The Neural Manager's messages (computers/docs/design/ai.md): a look at the network's AI, or an action, each answered
 * with the whole state and what came of it, for the window and for the MC-DOS screen alike.
 */
@TextHolder
public final class NeuralPayloads {

    public static final TextKey NOT_ON_NETWORK = TextKey.of("jsc.neural_manager.not_on_network",
            "This computer is not on a network");
    public static final TextKey RENAMED = TextKey.of("jsc.neural_manager.renamed", "%s is called %s now");
    public static final TextKey DELETED = TextKey.of("jsc.neural_manager.deleted", "Deleted %s");
    public static final TextKey PAUSED = TextKey.of("jsc.neural_manager.paused", "Training %s paused");
    public static final TextKey RESUMED = TextKey.of("jsc.neural_manager.resumed", "Training %s goes on");
    public static final TextKey STOPPED = TextKey.of("jsc.neural_manager.stopped",
            "Training %s stopped, a checkpoint written first");
    public static final TextKey NO_TRAINING = TextKey.of("jsc.neural_manager.no_training", "No training %s");

    private NeuralPayloads() {
    }

    /** Registers the payloads this class handles. */
    public static void register(final PayloadRegistrar registrar) {
        // A face in the world may read what is known; the look over every disk is for whoever opens the window.
        ComputerAccess.accept(registrar, NeuralRequestPayload.TYPE, NeuralRequestPayload.STREAM_CODEC,
                ComputerAccess.machineOrFaceWhen(NeuralRequestPayload::host,
                        asked -> asked.action() == NeuralRequestPayload.LOOK
                                && !NeuralRequestPayload.OPENED.equals(asked.arg(0))), NeuralPayloads::handle);
        registrar.playToClient(LoadPlacesPayload.TYPE, LoadPlacesPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> NeuralManagerApp.accept(payload)));
        registrar.playToClient(NeuralStatePayload.TYPE, NeuralStatePayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> {
                    NeuralManagerApp.accept(payload);
                    NeuralKeys.accept(payload);
                }));
    }

    private static void handle(final NeuralRequestPayload payload, final ServerPlayer player,
                               final ServerLevel level) {
        final BlockEntity block = Hosts.at(level, payload.host());
        if (!(block instanceof IOsHost computer)) {
            return;
        }
        final NetworkUuid network = computer.networkUuid();
        if (network == null) {
            PacketDistributor.sendToPlayer(player,
                    NeuralStatePayload.empty("", NOT_ON_NETWORK.text()).answering(payload.host()));
            return;
        }
        if (payload.action() == NeuralRequestPayload.PLACES) {
            byId(level, network, payload.arg(0)).ifPresent(model -> PacketDistributor.sendToPlayer(player,
                    MachineRows.places(level, network, model, payload.host())));
            return;
        }
        final MainframeBlockEntity mainframe = NetworkLookup.resolveMainframe(level, network);
        if (payload.action() == NeuralRequestPayload.LOOK && NeuralRequestPayload.OPENED.equals(payload.arg(0))) {
            // Once, as the window opens: a file copied by hand is on no list until somebody looks for it.
            NeuralWork.lookOverDisks(level, network);
        }
        final NeuralWork.Outcome came = payload.action() == NeuralRequestPayload.LOOK
                ? NeuralWork.Outcome.done(Text.EMPTY)
                : mainframe == null ? NeuralWork.Outcome.refused(NeuralTexts.NO_MACHINE.text())
                : act(level, mainframe, network, computer, payload);
        PacketDistributor.sendToPlayer(player, NeuralStates.build(level, mainframe, network, computer, !came.ok(),
                came.said()).answering(payload.host()));
    }

    /* Does what {@code payload} asks, as the computer {@code computer}; what came of it, to tell the player. */
    private static NeuralWork.Outcome act(final ServerLevel level, final MainframeBlockEntity mainframe,
                                          final NetworkUuid network, final IOsHost computer,
                                          final NeuralRequestPayload payload) {
        final NodeUuid via = computer.nodeUuid() == null ? mainframe.nodeUuid() : computer.nodeUuid();
        final String label = computer instanceof IComputerTerminalHost terminal ? terminal.hostname()
                : "Neural Manager";
        return switch (payload.action()) {
            case NeuralRequestPayload.GENERATE -> {
                final StorageKey key = StorageKey.byName(payload.arg(1));
                if (key == null) {
                    yield NeuralWork.Outcome.refused(NeuralTexts.NOT_ON_LIST.with(payload.arg(1)));
                }
                final NeuralWork.Outcome done = NeuralWork.infer(mainframe, key, number(payload.arg(2), 1L),
                        payload.arg(0).isEmpty() ? null : payload.arg(0), payload.arg(3), label);
                prioritise(done.operation(), payload.arg(4));
                yield done;
            }
            case NeuralRequestPayload.TRAIN -> NeuralWork.train(mainframe, payload.arg(0), payload.arg(1), via,
                    payload.arg(2), Math.max(1L, number(payload.arg(3), 10L)) * 1_200L, label);
            case NeuralRequestPayload.SAMPLE -> {
                final StorageKey key = StorageKey.byName(payload.arg(0));
                yield key == null
                        ? NeuralWork.Outcome.refused(NeuralTexts.NOTHING_TO_SAMPLE.with(payload.arg(0)))
                        : NeuralWork.sample(mainframe, key, number(payload.arg(1), 1L), payload.arg(2), via,
                                payload.arg(3), label);
            }
            case NeuralRequestPayload.CREATE -> NeuralWork.create(mainframe, via, payload.arg(6), payload.arg(0),
                    payload.arg(1), payload.arg(2), Architecture.named(payload.arg(3)),
                    number(payload.arg(4), 1_000_000L), number(payload.arg(5), 4_096L));
            case NeuralRequestPayload.RENAME -> rename(level, network, payload);
            case NeuralRequestPayload.DELETE -> delete(level, network, payload.arg(0));
            case NeuralRequestPayload.LOAD -> byId(level, network, payload.arg(0))
                    // By its file, as every generation fine-tuned from a model goes by the same name.
                    .map(model -> NeuralWork.load(mainframe, model.path(), payload.arg(1), number(payload.arg(2), 0L),
                            label))
                    .orElse(noSuchModel(payload.arg(0)));
            case NeuralRequestPayload.UNLOAD -> byId(level, network, payload.arg(0))
                    .map(model -> NeuralWork.unload(mainframe, model.path(), payload.arg(1)))
                    .orElse(noSuchModel(payload.arg(0)));
            case NeuralRequestPayload.FINE_TUNE -> byId(level, network, payload.arg(0))
                    .map(model -> NeuralWork.fineTune(mainframe, model)).orElse(noSuchModel(payload.arg(0)));
            case NeuralRequestPayload.PAUSE, NeuralRequestPayload.STOP -> training(mainframe, payload);
            case NeuralRequestPayload.STATEMENT -> {
                final IqlParseResult parsed = IqlParser.tryParse(payload.arg(0));
                yield !parsed.ok() ? NeuralWork.Outcome.refused(parsed.error())
                        : !parsed.isAi() ? NeuralWork.Outcome.refused(NeuralTexts.NOT_AN_AI_STATEMENT.text())
                        : IqlAiRunner.run(mainframe, parsed.ai(), via, label);
            }
            default -> NeuralWork.Outcome.done(Text.EMPTY);
        };
    }

    private static NeuralWork.Outcome noSuchModel(final String name) {
        return NeuralWork.Outcome.refused(NeuralTexts.NO_SUCH_MODEL.with(name));
    }

    private static NeuralWork.Outcome rename(final ServerLevel level, final NetworkUuid network,
                                             final NeuralRequestPayload payload) {
        // As its file is now: writing the new name into one that was deleted would bring the model back.
        final Optional<NeuralState.ModelEntry> model = byId(level, network, payload.arg(0))
                .flatMap(entry -> NeuralWork.asItsFileIs(level, network, entry));
        if (model.isEmpty()) {
            return noSuchModel(payload.arg(0));
        }
        final String name = payload.arg(1).isBlank() ? model.get().model().name() : payload.arg(1).strip();
        final ModelFile renamed = model.get().model().renamed(name, payload.arg(2), payload.arg(3));
        if (!NeuralFiles.write(level, network, model.get().via(), model.get().path(), renamed.write())) {
            return NeuralWork.Outcome.refused(NeuralTexts.NOT_WRITTEN.with(model.get().path()));
        }
        NeuralState.of(level.getServer()).seeModel(network, model.get().via(), model.get().path(), renamed);
        return NeuralWork.Outcome.done(RENAMED.with(NeuralFiles.stem(model.get().path()), name));
    }

    private static NeuralWork.Outcome delete(final ServerLevel level, final NetworkUuid network, final String id) {
        final Optional<NeuralState.ModelEntry> model = byId(level, network, id);
        if (model.isEmpty()) {
            return noSuchModel(id);
        }
        final NeuralState state = NeuralState.of(level.getServer());
        unloadEverywhere(state, model.get());
        NeuralFiles.delete(level, network, model.get().via(), model.get().path());
        state.forgetModel(network, model.get().via(), model.get().path());
        return NeuralWork.Outcome.done(DELETED.with(NeuralFiles.stem(model.get().path())));
    }

    /* Lets the model go from every machine it was loaded on out of that file, as deleting one stops it being served. */
    private static void unloadEverywhere(final NeuralState state, final NeuralState.ModelEntry model) {
        for (final Map.Entry<NodeUuid, List<NeuralState.Loaded>> machine : Map.copyOf(state.allLoaded()).entrySet()) {
            for (final NeuralState.Loaded one : List.copyOf(machine.getValue())) {
                if (one.via().equals(model.via()) && one.path().equals(model.path())) {
                    state.unload(machine.getKey(), one.model().id());
                }
            }
        }
    }

    private static NeuralWork.Outcome training(final MainframeBlockEntity mainframe,
                                               final NeuralRequestPayload payload) {
        for (final INetworkOperation operation : mainframe.liveOperations()) {
            if (!ShortId.of(operation.operationId().toString()).equalsIgnoreCase(payload.arg(0))) {
                continue;
            }
            if (payload.action() == NeuralRequestPayload.STOP) {
                operation.cancel();
                return NeuralWork.Outcome.done(STOPPED.with(payload.arg(0)));
            }
            final boolean pause = !operation.paused();
            operation.pause(pause);
            return NeuralWork.Outcome.done((pause ? PAUSED : RESUMED).with(payload.arg(0)));
        }
        return NeuralWork.Outcome.refused(NO_TRAINING.with(payload.arg(0)));
    }

    private static Optional<NeuralState.ModelEntry> byId(final ServerLevel level, final NetworkUuid network,
                                                         final String id) {
        try {
            return NeuralState.of(level.getServer()).model(network, UUID.fromString(id));
        } catch (final IllegalArgumentException notAnId) {
            return NeuralState.of(level.getServer()).model(network, id);
        }
    }

    private static void prioritise(@Nullable final INetworkOperation operation, final String level) {
        if (operation != null) {
            OperationPriority.fromKeyword(level).ifPresent(operation::setPriority);
        }
    }

    private static long number(final String words, final long otherwise) {
        try {
            final long read = Long.parseLong(words.replace(",", "").strip());
            return read > 0L ? read : otherwise;
        } catch (final NumberFormatException unreadable) {
            return otherwise;
        }
    }
}
