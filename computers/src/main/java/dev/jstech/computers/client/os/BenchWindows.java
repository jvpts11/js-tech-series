/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.benchmark.BenchActPayload;
import dev.jstech.computers.operation.payload.benchmark.BenchStatePayload;

/** The windows and the screens the benchmarks are up in, and what their machines answer them. */
public final class BenchWindows {

    private static final ProgramWindows<IBenchView> UP = new ProgramWindows<>();

    private BenchWindows() {
    }

    /** One of a benchmark's windows, or its screen on a terminal. */
    interface IBenchView {

        /** Which benchmark it is, one of {@link BenchActPayload}'s. */
        byte program();

        void take(BenchStatePayload state);
    }

    /** What a machine said of its benchmarks. */
    public static void accept(final BenchStatePayload payload) {
        UP.each(payload.host(), view -> {
            if (view.program() == payload.program()) {
                view.take(payload);
            }
        });
    }

    static void ask(final IHostAddress host, final IBenchView view, final byte action, final int number) {
        UP.ask(host, view, new BenchActPayload(host, view.program(), action, number));
    }

    static void closed(final IHostAddress host, final IBenchView view) {
        UP.closed(host, view);
    }
}
