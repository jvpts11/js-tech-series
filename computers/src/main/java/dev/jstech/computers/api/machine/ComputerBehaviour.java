/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.machine;

import dev.jstech.core.jstechseries.network.NetworkCategory;
import dev.jstech.core.jstechseries.network.StateRows;
import dev.jstech.core.jstechseries.network.StateTable;
import dev.jstech.core.jstechseries.operation.IOperationArgs;
import dev.jstech.core.jstechseries.operation.OperationType;
import dev.jstech.core.text.Text;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * What a mod's own computer does besides being a computer: one is made for each that stands in the world, and it lives
 * as long as its block is loaded. It is a member of its data network too, so it can carry out Operations of the mod's
 * and write rows of the tables the network's query language reads, as any block that is a member does.
 *
 * <p>State that has to last is declared on {@link IOwnComputer#fields()} in the constructor.
 */
public abstract class ComputerBehaviour {

    private final IOwnComputer computer;

    protected ComputerBehaviour(final IOwnComputer computer) {
        this.computer = computer;
    }

    /** The computer it belongs to. */
    public final IOwnComputer computer() {
        return computer;
    }

    /** One tick on the server, after the computer's own, switched on or not. */
    public void tick(final ServerLevel level) {
    }

    /** How the network deals with it: whether it is only read, or given work too. */
    public NetworkCategory category() {
        return NetworkCategory.C;
    }

    /** The Operations of the mod's it carries out. */
    public List<OperationType<?>> carriesOut() {
        return List.of();
    }

    /** The tables it writes rows of. */
    public List<StateTable> tables() {
        return List.of();
    }

    /** Writes its rows of {@code table}. */
    public void fillRows(final StateTable table, final StateRows rows) {
    }

    /** Why it will not take a request of that type, or null when it will. */
    @Nullable
    public Text refuses(final OperationType<?> type, final IOperationArgs args) {
        return null;
    }
}
