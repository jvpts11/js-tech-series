/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.video;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.jetbrains.annotations.Nullable;

/**
 * Hands working on a picture's slices: whoever asks and as many more of {@code executor}'s as there are, each taking
 * the next slice left until there is none.
 */
final class SliceHands {

    @Nullable
    private final Executor executor;
    private final int hands;

    /** @param executor who lends the hands past the asker's own, or null for none */
    SliceHands(@Nullable final Executor executor, final int hands) {
        this.executor = executor;
        this.hands = executor == null ? 1 : Math.max(1, hands);
    }

    int count() {
        return hands;
    }

    /** Works on every slice from 0 to {@code slices}, and comes back when the last is done. */
    void each(final int slices, final ISliceWork work) throws VideoException {
        final AtomicInteger next = new AtomicInteger();
        final AtomicReference<Throwable> failed = new AtomicReference<>();
        final int more = Math.min(hands, slices) - 1;
        final CountDownLatch done = new CountDownLatch(Math.max(0, more));
        for (int hand = 1; hand <= more; hand++) {
            final int its = hand;
            executor.execute(() -> {
                try {
                    take(next, slices, its, work, failed);
                } finally {
                    done.countDown();
                }
            });
        }
        take(next, slices, 0, work, failed);
        boolean interrupted = false;
        while (true) {
            try {
                done.await();
                break;
            } catch (final InterruptedException asked) {
                // The others still hold the picture's arrays: it waits for them, then says it was asked to stop.
                interrupted = true;
            }
        }
        if (interrupted) {
            Thread.currentThread().interrupt();
        }
        final Throwable what = failed.get();
        if (what instanceof VideoException broken) {
            throw broken;
        }
        if (what != null) {
            throw new IllegalStateException("a slice of a video's picture failed", what);
        }
    }

    private static void take(final AtomicInteger next, final int slices, final int hand, final ISliceWork work,
                             final AtomicReference<Throwable> failed) {
        try {
            for (int slice = next.getAndIncrement(); slice < slices && failed.get() == null;
                    slice = next.getAndIncrement()) {
                work.on(slice, hand);
            }
        } catch (final VideoException | RuntimeException what) {
            failed.compareAndSet(null, what);
        }
    }

    /** What is done to one slice, by the hand numbered {@code hand}, which works on one at a time. */
    interface ISliceWork {

        void on(int slice, int hand) throws VideoException;
    }
}
