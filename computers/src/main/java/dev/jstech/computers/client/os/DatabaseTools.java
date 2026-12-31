/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.operation.payload.IqlResultPayload;
import dev.jstech.computers.operation.payload.IsmsSchemaPayload;

/** Where a network's answers come in for the Nextgre Planner Studio and the YourIQL Workbench. */
public final class DatabaseTools {

    private DatabaseTools() {
    }

    /** What a statement came to, for the window that sent it. */
    public static void accept(final IqlResultPayload payload) {
        DbSession.accept(payload);
    }

    /** A network's databases, for the window that asked after them. */
    public static void acceptSchema(final IsmsSchemaPayload payload) {
        DbSession.acceptSchema(payload);
    }
}
