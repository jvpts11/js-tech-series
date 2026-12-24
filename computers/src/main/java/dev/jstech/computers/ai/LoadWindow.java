/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

import java.util.function.ToLongFunction;

/**
 * The context window a model of the network's own is loaded with when nobody says (computers/docs/design/ai.md): its
 * whole window where a machine has the memory for it; where it has not, only as much as the model works with, the
 * tokens of the dearest item it makes that does fit. A window longer than its items take gives it nothing, and a model
 * whose weights fit would otherwise be turned away for room it never uses.
 *
 * <p>Pure: no part of the game.
 */
public final class LoadWindow {

    private LoadWindow() {
    }

    /**
     * The window {@code model} is loaded with where {@code freeVram} bytes of video memory and {@code freeMemory} of
     * system memory are free, {@code tokens} saying what each item costs, 0 for one that cannot be made. Where not even
     * the cheapest item it makes would fit, the window that item takes, which is the least worth loading it with.
     */
    public static long of(final ModelFile model, final ToLongFunction<String> tokens, final long freeVram,
                          final long freeMemory) {
        if (fits(model, model.window(), freeVram, freeMemory)) {
            return model.window();
        }
        long dearest = 0L;
        long cheapest = Long.MAX_VALUE;
        for (final ModelFile.Known known : model.known()) {
            final long cost = known.use() == ModelFile.Use.GENERATES ? tokens.applyAsLong(known.item()) : 0L;
            if (!ContextWindow.fits(cost, model.window())) {
                continue;
            }
            cheapest = Math.min(cheapest, cost);
            if (cost > dearest && fits(model, cost, freeVram, freeMemory)) {
                dearest = cost;
            }
        }
        if (dearest > 0L) {
            return dearest;
        }
        // One that makes nothing, only forecasts or not trained yet, needs no more than the shortest worth having.
        return cheapest < Long.MAX_VALUE ? cheapest : Math.min(SpokenWindow.LEAST, model.window());
    }

    private static boolean fits(final ModelFile model, final long window, final long freeVram,
                                final long freeMemory) {
        return Offload.place(SpokenWindow.bytes(model, window), freeVram, freeMemory) != null;
    }
}
