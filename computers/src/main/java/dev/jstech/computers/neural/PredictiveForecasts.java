/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.neural;

import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.operation.payload.network.NetworkLookup;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.List;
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

    /** Loads the model called {@code name} on {@code machine} for its cache, the one before let go; none for empty. */
    public static void choose(final ServerLevel level, final IOsHost machine, final String name) {
        final NetworkUuid network = machine.networkUuid();
        if (network == null || machine.nodeUuid() == null) {
            return;
        }
        final NeuralState state = NeuralState.of(level.getServer());
        for (final NeuralState.Loaded loaded : List.copyOf(state.loaded(machine.nodeUuid()))) {
            if (loaded.model().architecture().forecasts()) {
                state.unload(machine.nodeUuid(), loaded.model().id());
            }
        }
        final MainframeBlockEntity mainframe = NetworkLookup.resolveMainframe(level, network);
        if (name.isBlank() || mainframe == null) {
            return;
        }
        NeuralMachines.at(level, network, machine.nodeUuid()).ifPresent(found ->
                NeuralWork.load(mainframe, name, found.name(), found.name()));
    }
}
