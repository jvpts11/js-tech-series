/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.neural;

import dev.jstech.computers.ai.Forecast;
import dev.jstech.computers.ai.StockSeries;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.synthetic.SyntheticFlow;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.List;
import java.util.Map;
import java.util.OptionalLong;
import net.minecraft.server.level.ServerLevel;

/**
 * Forecasting (computers/docs/design/ai.md): a forecasting model loaded on the network that knows an item predicts
 * its stock some days ahead, from the series of stock the Operations log keeps. An Automation Engine job reads it as
 * {@code forecast(iron_ingot, 3)} and crafts before the stock runs out (predictive autocrafting). With no such model
 * loaded there is no forecast, and the job waits.
 */
public final class NeuralForecasts {

    /** How many days of stock a forecast reads. */
    public static final int DAYS_READ = 30;

    private NeuralForecasts() {
    }

    /** {@code key}'s stock {@code days} days ahead on {@code mainframe}'s network, or empty with no model to tell. */
    public static OptionalLong ahead(final ServerLevel level, final MainframeBlockEntity mainframe,
                                     final StorageKey key, final int days) {
        final NetworkUuid network = mainframe.networkUuid();
        if (network == null) {
            return OptionalLong.empty();
        }
        final String item = SyntheticFlow.nameOf(key);
        NeuralState.Loaded forecaster = null;
        for (final Map.Entry<?, List<NeuralState.Loaded>> machine
                : NeuralState.of(level.getServer()).allLoaded().entrySet()) {
            for (final NeuralState.Loaded loaded : machine.getValue()) {
                if (loaded.network().equals(network) && loaded.model().architecture().forecasts()
                        && loaded.model().forecasts(item)) {
                    forecaster = loaded;
                }
            }
        }
        if (forecaster == null) {
            return OptionalLong.empty();
        }
        final int horizon = Forecast.horizon(forecaster.model().architecture(), days);
        final List<Long> series = StockSeries.daily(NetworkStorage.of(level, network).count(key),
                NeuralWork.changes(mainframe, key), level.getGameTime(), DAYS_READ);
        return OptionalLong.of(Forecast.ahead(series, horizon));
    }
}
