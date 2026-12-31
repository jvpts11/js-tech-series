/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.neural;

import dev.jstech.computers.ai.Architecture;
import dev.jstech.computers.ai.ModelFile;
import dev.jstech.computers.ai.Offload;
import dev.jstech.computers.ai.WeightWriting;
import dev.jstech.computers.api.ai.ITokenLease;
import dev.jstech.computers.api.ai.LanguageModelDef;
import dev.jstech.computers.api.ai.LanguageModels;
import dev.jstech.computers.api.ai.LoadedLanguageModel;
import dev.jstech.computers.api.ai.ModelConversation;
import dev.jstech.computers.api.machine.IComputer;
import dev.jstech.computers.api.network.FederatedNetwork;
import dev.jstech.computers.api.network.INetwork;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.machine.OpenComputer;
import dev.jstech.computers.operation.payload.network.NetworkLookup;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.os.fs.MachineSeal;
import dev.jstech.core.util.DeclarationError;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;

/**
 * The language models other mods bring (computers/docs/design/ai.md), kept, loaded and counted by the same machinery
 * as the network's own models: a file like theirs, the same memory, the same LOAD, the same tokens.
 */
public final class SpokenModels {

    private static final Map<ResourceLocation, LanguageModelDef> MODELS = new LinkedHashMap<>();
    private static final long MB = 1L << 20;

    private SpokenModels() {
    }

    /** Declares one, while the game loads. */
    public static void declare(final LanguageModelDef model) {
        final String mod = model.id().getNamespace();
        if (OsRegistry.isFrozen()) {
            throw DeclarationError.of(mod, "the language model " + model.id(),
                    "is declared after the game has loaded", "declare it from the register event");
        }
        if (MODELS.putIfAbsent(model.id(), model) != null) {
            throw DeclarationError.of(mod, "the language model " + model.id(), "is declared twice",
                    "give one of the two another id");
        }
    }

    /** The language model of that id. */
    public static Optional<LanguageModelDef> get(final ResourceLocation id) {
        return Optional.ofNullable(MODELS.get(id));
    }

    /** Every one, in the order declared. */
    public static List<LanguageModelDef> all() {
        return List.copyOf(MODELS.values());
    }

    /** What the file of a copy of {@code model} holds. */
    public static String file(final LanguageModelDef model, final long window) {
        return MachineSeal.sealed(FileType.MDL, ModelFile.speaking(UUID.randomUUID(), model.name(), model.icon(),
                model.tile(), model.parameters(), held(model, window), model.id().toString()).write());
    }

    /** That medium with such a copy of {@code model} on it. */
    public static ItemStack on(final ItemStack medium, final LanguageModelDef model, final long window) {
        return PretrainedModelFunction.carrying(medium, model.id().getPath(), file(model, window));
    }

    /** The memory it takes loaded with that window. */
    public static long memoryMb(final LanguageModelDef model, final long window) {
        return bytes(model, held(model, window)) / MB;
    }

    /** The longest window it can be loaded with on that computer beside what is loaded there. */
    public static long windowOn(final IComputer computer, final LanguageModelDef model) {
        final ServerLevel level = computer.level();
        final NodeUuid node = OpenComputer.hostOf(computer).nodeUuid();
        final NeuralMachines.Found found = node == null ? null : computer.network()
                .flatMap(network -> NeuralMachines.at(level, network, node))
                .filter(each -> each.machine().serves()).orElse(null);
        if (found == null) {
            return 0L;
        }
        final NeuralState state = NeuralState.of(level.getServer());
        long fits = 0L;
        long past = model.largestWindow() + 1L;
        // What it takes grows with the window, so the longest that fits is found by halving.
        while (past - fits > 1L) {
            final long middle = fits + (past - fits) / 2L;
            if (NeuralMachines.placing(state, level, computer.network().get(), found, bytes(model, middle)) != null) {
                fits = middle;
            } else {
                past = middle;
            }
        }
        return fits;
    }

    /** LOADs the model that file names on that computer. */
    public static LanguageModels.Answer load(final INetwork network, final String file, final IComputer computer,
                                             final String askedBy) {
        return asked(network, computer, (mainframe, host) -> NeuralWork.load(mainframe, file, host, askedBy));
    }

    /** UNLOADs it from there. */
    public static LanguageModels.Answer unload(final INetwork network, final String file, final IComputer computer) {
        return asked(network, computer, (mainframe, host) -> NeuralWork.unload(mainframe, file, host));
    }

    /** Every one loaded on the machines of the network. */
    public static List<LoadedLanguageModel> loaded(final INetwork network) {
        final List<LoadedLanguageModel> out = new ArrayList<>();
        final NeuralState state = NeuralState.of(network.level().getServer());
        for (final NeuralMachines.Found found : NeuralMachines.on(network.level(), network.id())) {
            final IComputer computer = found.machine().running() ? OpenComputer.of(found.os()).orElse(null) : null;
            if (computer == null) {
                continue;
            }
            for (final NeuralState.Loaded loaded : state.loadedOn(found.machine().node(), network.id())) {
                definition(loaded).ifPresent(model -> out.add(as(model, computer, found, loaded)));
            }
        }
        return List.copyOf(out);
    }

    /** The network's own, then those of the networks it reaches that let it call their servers. */
    public static List<LoadedLanguageModel> reachable(final INetwork network) {
        final List<LoadedLanguageModel> out = new ArrayList<>(loaded(network));
        for (final FederatedNetwork far : network.federated()) {
            if (far.calls() && !far.network().id().equals(network.id())) {
                out.addAll(loaded(far.network()));
            }
        }
        return List.copyOf(out);
    }

    /** Holds the tokens of one conversation with it. */
    public static Optional<ITokenLease> hold(final LoadedLanguageModel wanted, final String holder) {
        return hold(wanted, (level, network, node, loaded) -> TokenLeases.take(network, node, loaded.model().id(),
                wanted.model().tokens(), holder, level.getGameTime()));
    }

    /** Holds the tokens of an answer to {@code talk}, and keeps it on the machine's cards. */
    public static Optional<ITokenLease> hold(final LoadedLanguageModel wanted, final ModelConversation talk) {
        return hold(wanted, (level, network, node, loaded) -> TokenLeases.take(level, network, node,
                wanted.model().tokens(), new ModelTalks.Talk(talk.id(), loaded.model().id(), talk.title(),
                        talk.holder(), talk.tokens(), level.getGameTime(), Offload.NONE)));
    }

    /** Gives back what that conversation takes, on whatever machine. */
    public static void forget(final INetwork network, final UUID talk) {
        NeuralState.of(network.level().getServer()).talks().forget(talk);
    }

    private static Optional<ITokenLease> hold(final LoadedLanguageModel wanted, final ITake take) {
        final ServerLevel level = wanted.computer().level();
        final NodeUuid node = OpenComputer.hostOf(wanted.computer()).nodeUuid();
        final NetworkUuid network = wanted.computer().network().orElse(null);
        final NeuralMachines.Found found = node == null || network == null ? null
                : NeuralMachines.at(level, network, node).filter(each -> each.machine().running()).orElse(null);
        if (found == null) {
            return Optional.empty();
        }
        for (final NeuralState.Loaded loaded : NeuralState.of(level.getServer()).loadedOn(node, network)) {
            if (loaded.model().language().equals(wanted.model().id().toString())
                    && loaded.model().window() == wanted.window()
                    && as(wanted.model(), wanted.computer(), found, loaded).roomFor() > 0) {
                return Optional.of(new Lease(take.on(level, loaded.network(), node, loaded), level));
            }
        }
        return Optional.empty();
    }

    private static LoadedLanguageModel as(final LanguageModelDef model, final IComputer computer,
                                          final NeuralMachines.Found found, final NeuralState.Loaded loaded) {
        final long tokens = found.machine().tokensFor(loaded.model().bytes(), loaded.offload().memoryBp());
        return new LoadedLanguageModel(model, computer, loaded.model().window(), tokens,
                Math.max(0L, tokens - TokenLeases.heldOn(found.machine().node())));
    }

    private static Optional<LanguageModelDef> definition(final NeuralState.Loaded loaded) {
        final ResourceLocation id = loaded.model().speaks() ? ResourceLocation.tryParse(loaded.model().language())
                : null;
        return id == null ? Optional.empty() : get(id);
    }

    private static long held(final LanguageModelDef model, final long window) {
        return Math.max(1L, Math.min(model.largestWindow(), window));
    }

    private static long bytes(final LanguageModelDef model, final long window) {
        return WeightWriting.bytes(model.parameters())
                + Architecture.TRANSFORMER.windowBytes(window, model.parameters());
    }

    /* How a conversation takes its tokens of the machine it was found room on. */
    @FunctionalInterface
    private interface ITake {
        TokenLeases.Held on(ServerLevel level, NetworkUuid network, NodeUuid machine, NeuralState.Loaded loaded);
    }

    /* A LOAD or an UNLOAD, asked of the network's Mainframe for the machine as the network calls it. */
    @FunctionalInterface
    private interface IAsk {
        NeuralWork.Outcome of(MainframeBlockEntity mainframe, String host);
    }

    private static LanguageModels.Answer asked(final INetwork network, final IComputer computer, final IAsk ask) {
        final MainframeBlockEntity mainframe = NetworkLookup.resolveMainframe(network.level(), network.id());
        final NodeUuid node = OpenComputer.hostOf(computer).nodeUuid();
        if (mainframe == null || node == null) {
            return new LanguageModels.Answer(false, NeuralTexts.NO_MACHINE.text());
        }
        // By the name the network knows it by, which is what the answer says, unless another machine has it too.
        final String name = NeuralMachines.at(network.level(), network.id(), node).map(NeuralMachines.Found::name)
                .filter(host -> NeuralMachines.named(network.level(), network.id(), host)
                        .filter(found -> found.machine().node().equals(node)).isPresent())
                .orElse(node.value().toString());
        final NeuralWork.Outcome outcome = ask.of(mainframe, name);
        return new LanguageModels.Answer(outcome.ok(), outcome.said());
    }

    /* A conversation's tokens, as another mod holds them. */
    private record Lease(TokenLeases.Held held, ServerLevel level) implements ITokenLease {

        @Override
        public long tokens() {
            return held.tokens();
        }

        @Override
        public boolean stands() {
            return held.stands();
        }

        @Override
        public void renew() {
            held.renew(level.getGameTime());
        }

        @Override
        public void reaches(final long tokens) {
            held.reaches(level, tokens);
        }

        @Override
        public void release() {
            held.release();
        }
    }
}
