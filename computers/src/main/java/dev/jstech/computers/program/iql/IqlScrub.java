/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql;

import dev.jstech.core.jstechseries.operation.OperationPriority;

/**
 * A SCRUB (computers/docs/design/operations.md, "Upkeep of the storage"): every disk of the network's servers read at
 * its speed, and what a copy or parity can mend, mended. {@code SCRUB}, or {@code SCRUB PRIORITY LOW}. Pure: no part of
 * the game.
 *
 * @param priority the level its Operation is queued at
 */
public record IqlScrub(OperationPriority priority) implements IIqlRequest {

    public IqlScrub {
        priority = priority == null ? OperationPriority.DEFAULT : priority;
    }

    static IqlScrub parse(final IqlCursor words) {
        words.expect("SCRUB");
        final OperationPriority priority = words.priority();
        words.end();
        return new IqlScrub(priority);
    }
}
