/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

import java.util.List;

/**
 * A forecasting model's answer (computers/docs/design/ai.md): from an item's stock, one reading a day as
 * {@code SAMPLE STOCK OF} takes it from the logs, the trend of its recent days carried ahead, as far as the model's
 * architecture looks (an RNN a week, an LSTM, a Transformer or an SSM a month). It tells the Predictive Cache what will
 * be asked for and a Forecast job when the stock will fall under its threshold.
 *
 * <p>Pure: no part of the game.
 */
public final class Forecast {

    /** How many of the latest days the trend is drawn from. */
    public static final int RECENT_DAYS = 14;

    private Forecast() {
    }

    /** The stock {@code daysAhead} days after the last reading of {@code series}, never below none. */
    public static long ahead(final List<Long> series, final int daysAhead) {
        if (series.isEmpty()) {
            return 0L;
        }
        final int from = Math.max(0, series.size() - RECENT_DAYS);
        final int n = series.size() - from;
        final long last = series.get(series.size() - 1);
        if (n < 2) {
            return Math.max(0L, last);
        }
        double sumX = 0.0;
        double sumY = 0.0;
        double sumXy = 0.0;
        double sumXx = 0.0;
        for (int i = 0; i < n; i++) {
            final double y = series.get(from + i);
            sumX += i;
            sumY += y;
            sumXy += i * y;
            sumXx += (double) i * i;
        }
        final double slope = (n * sumXy - sumX * sumY) / (n * sumXx - sumX * sumX);
        final double intercept = (sumY - slope * sumX) / n;
        final double predicted = intercept + slope * (n - 1 + Math.max(0, daysAhead));
        return Math.max(0L, Math.round(predicted));
    }

    /**
     * The first day, within {@code horizon} days, on which the stock is forecast under {@code threshold}, or -1 when
     * it stays at or above it.
     */
    public static int daysUntilBelow(final List<Long> series, final long threshold, final int horizon) {
        for (int day = 1; day <= Math.max(0, horizon); day++) {
            if (ahead(series, day) < threshold) {
                return day;
            }
        }
        return -1;
    }

    /** How far ahead {@code architecture} looks, in days: nothing for one that does not forecast. */
    public static int horizon(final Architecture architecture, final int askedDays) {
        return Math.max(0, Math.min(architecture.forecastDays(), askedDays));
    }
}
