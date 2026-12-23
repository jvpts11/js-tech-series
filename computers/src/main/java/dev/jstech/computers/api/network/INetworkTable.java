/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.network;

import dev.jstech.core.jstechseries.network.StateRow;
import java.util.List;

/**
 * Where the rows of a mod's table of the query language come from. The table itself, its name and its columns, is
 * declared with J's Core's {@code StateTables}; registered with this through {@code ComputersRegisterEvent.table}, a
 * player reads it from any network: {@code QUERY * FROM mymod:reactors WHERE heat > 900}.
 */
@FunctionalInterface
public interface INetworkTable {

    /** The rows of the table on {@code network} as they are now; asked on the server when a statement reads it. */
    List<StateRow> rows(INetwork network);
}
