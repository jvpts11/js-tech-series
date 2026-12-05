/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration.create;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.NamedPeripheral;
import dev.jstech.computers.machine.IqlStateTables;
import dev.jstech.core.jstechseries.network.StateRow;
import dev.jstech.core.jstechseries.network.StateTable;
import dev.jstech.core.jstechseries.network.StateTables;
import dev.jstech.core.uuid.NetworkUuid;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Create's machines that process, as a table of the network's language (computers/docs/design/implementation.md,
 * "Create"): a row for every press, mixer, deployer, belt, saw, millstone and fan in a kinetic network a Rotational
 * Scanner of a computer of the network stands in, with what it is doing, how far along it is and what it holds.
 */
public final class MachineTable {

    /** The table's id's path, how a query names it. */
    public static final String NAME = "create_machines";
    public static final String BLOCK = "block";
    public static final String STATE = "state";
    public static final String PROGRESS = "progress";
    public static final String HOLDS = "holds";

    private static volatile @Nullable StateTable table;

    private MachineTable() {
    }

    /** Declares the table and where its rows come from, while the game loads, when Create is met. */
    static void declare() {
        final StateTable declared = StateTables.declare(StateTable.builder(
                        ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, NAME), CreateTexts.MACHINES)
                .text(BLOCK, CreateTexts.COLUMN_BLOCK)
                .text(STATE, CreateTexts.COLUMN_STATE)
                .number(PROGRESS, CreateTexts.COLUMN_PROGRESS, "%")
                .text(HOLDS, CreateTexts.COLUMN_HOLDS)
                .build());
        table = declared;
        IqlStateTables.rowsFrom(declared, MachineTable::rows);
    }

    /* Each machine a scanner of the network's computers read, by that computer, once. */
    private static List<StateRow> rows(final ServerLevel level, final NetworkUuid network) {
        final List<StateRow> rows = new ArrayList<>();
        final StateTable declared = table;
        if (declared == null) {
            return rows;
        }
        final Set<Long> listed = new HashSet<>();
        for (final AbstractComputerBlockEntity computer : KineticTable.computers(level, network)) {
            for (final RotationalScanner scanner : NamedPeripheral.allLinkedTo(level, computer,
                    RotationalScanner::of)) {
                for (final RotationalScanner.Machine machine : scanner.scan().machines()) {
                    if (listed.add(machine.pos().asLong())) {
                        rows.add(new StateRow.Writer(declared)
                                .set(BLOCK, machine.block())
                                .set(STATE, machine.state())
                                .set(PROGRESS, machine.progress())
                                .set(HOLDS, machine.holds())
                                .done(computer.nodeUuid(), machine.pos().asLong()));
                    }
                }
            }
        }
        return rows;
    }
}
