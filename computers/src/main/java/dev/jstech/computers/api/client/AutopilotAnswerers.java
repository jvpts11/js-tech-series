/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.client;

import dev.jstech.computers.host.IHostAddress;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import org.jetbrains.annotations.ApiStatus;

/** What answers the questions Autopilot cannot, registered from client setup and asked in the order registered. */
@ApiStatus.Experimental
public final class AutopilotAnswerers {

    private static final List<IAutopilotAnswerer> ALL = new CopyOnWriteArrayList<>();

    private AutopilotAnswerers() {
    }

    /** Adds {@code answerer}, asked after those already there. */
    public static void register(final IAutopilotAnswerer answerer) {
        ALL.add(Objects.requireNonNull(answerer, "answerer"));
    }

    /** The first that can answer this player on {@code computer} now, if any can. */
    public static Optional<IAutopilotAnswerer> readyOn(final IHostAddress computer) {
        return ALL.stream().filter(answerer -> answerer.ready(computer)).findFirst();
    }
}
