/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.neural;

import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.operation.payload.IqlResultPayload;
import dev.jstech.computers.operation.payload.network.NetworkLookup;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.core.text.Text;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;

/**
 * The Predictive Cache's forecast model (computers/docs/design/ai.md): one of the network's trained forecasting
 * models, loaded on the cache's own machine, which then stages more of what will be asked for right. Its properties
 * dialog lists the models and chooses one; choosing one loads it there in place of the one before.
 */
public final class PredictiveForecasts {

    private PredictiveForecasts() {
    }

    /** The network's trained forecasting models, by name, that {@code machine}'s cache can load. */
    public static List<String> models(final ServerLevel level, final IOsHost machine) {
        final List<String> out = new ArrayList<>();
        final NetworkUuid network = machine.networkUuid();
        if (network == null) {
            return out;
        }
        for (final NeuralState.ModelEntry entry : NeuralState.of(level.getServer()).models(network)) {
            if (entry.model().architecture().forecasts() && entry.model().trained() && entry.model().made()) {
                out.add(entry.model().name());
            }
        }
        return out;
    }

    /** The forecasting model {@code machine} has loaded, or empty for none. */
    public static String current(final ServerLevel level, final IOsHost machine) {
        if (machine.nodeUuid() == null) {
            return "";
        }
        for (final NeuralState.Loaded loaded : NeuralState.of(level.getServer()).loaded(machine.nodeUuid())) {
            if (loaded.model().architecture().forecasts()) {
                return loaded.model().name();
            }
        }
        return "";
    }

    /**
     * Loads the model called {@code name} on {@code machine} for its cache, the one before let go; none for empty. One
     * that is refused leaves the one before where it was. Answers why it was refused, empty when it was not.
     */
    public static Text choose(final ServerLevel level, final IOsHost machine, final String name) {
        final NetworkUuid network = machine.networkUuid();
        final NodeUuid node = machine.nodeUuid();
        if (network == null || node == null) {
            return Text.EMPTY;
        }
        final NeuralState state = NeuralState.of(level.getServer());
        if (name.isBlank()) {
            letGo(state, node);
            return Text.EMPTY;
        }
        // The name comes from a player's screen: only what the dialog offers is loaded, never another kind of model.
        if (!models(level, machine).contains(name)) {
            return NeuralTexts.NO_SUCH_MODEL.with(name);
        }
        final MainframeBlockEntity mainframe = NetworkLookup.resolveMainframe(level, network);
        if (mainframe == null) {
            return IqlResultPayload.NO_MAINFRAME.text();
        }
        final Optional<NeuralMachines.Found> found = NeuralMachines.at(level, network, node);
        if (found.isEmpty()) {
            return NeuralTexts.NO_MACHINE.text();
        }
        // The one before makes room for the new one, and is put back when the new one is refused.
        final List<NeuralState.Loaded> before = letGo(state, node);
        final NeuralWork.Outcome load = NeuralWork.load(mainframe, name, found.get().name(), found.get().name());
        if (load.ok()) {
            return Text.EMPTY;
        }
        for (final NeuralState.Loaded one : before) {
            state.load(node, one);
        }
        return load.said();
    }

    /* Unloads the forecasting models {@code node} has loaded, and answers them. */
    private static List<NeuralState.Loaded> letGo(final NeuralState state, final NodeUuid node) {
        final List<NeuralState.Loaded> gone = new ArrayList<>();
        for (final NeuralState.Loaded loaded : List.copyOf(state.loaded(node))) {
            if (loaded.model().architecture().forecasts()) {
                state.unload(node, loaded.model().id());
                gone.add(loaded);
            }
        }
        return gone;
    }
}
