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
import dev.jstech.computers.machine.IqlStateTables;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.jstechseries.network.StateRow;
import dev.jstech.core.jstechseries.network.StateTable;
import dev.jstech.core.jstechseries.network.StateTables;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.uuid.NetworkUuid;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Create's logistics stock as a table of the network's language (computers/docs/design/implementation.md, "Create"):
 * a row for every kind of item a logistics network a Logistics Uplink of the network is joined to holds, besides the
 * network's own, with how many and through which uplink. {@code ORDER ... FROM CREATE} orders from it.
 */
@TextHolder
public final class StockTable {

    /** The table's id's path, how a query names it. */
    public static final String NAME = "create_stock";
    public static final String ITEM = "item";
    public static final String COUNT = "count";
    public static final String UPLINK = "uplink";

    static final TextKey TITLE = TextKey.of("jsc.create.table.stock", "Create's logistics stock");
    static final TextKey COLUMN_ITEM = TextKey.of("jsc.create.column.item", "Item");
    static final TextKey COLUMN_COUNT = TextKey.of("jsc.create.column.count", "Count");
    static final TextKey COLUMN_UPLINK = TextKey.of("jsc.create.column.uplink", "Uplink");

    private static volatile @Nullable StateTable table;

    private StockTable() {
    }

    /** Declares the table and where its rows come from, while the game loads, when Create is met. */
    static void declare() {
        final StateTable declared = StateTables.declare(StateTable.builder(
                        ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, NAME), TITLE)
                .text(ITEM, COLUMN_ITEM)
                .number(COUNT, COLUMN_COUNT, "")
                .text(UPLINK, COLUMN_UPLINK)
                .build());
        table = declared;
        IqlStateTables.rowsFrom(declared, StockTable::rows);
    }

    /* Each kind each uplink of the network sees in Create's stock, by the network's first computer. */
    private static List<StateRow> rows(final ServerLevel level, final NetworkUuid network) {
        final List<StateRow> rows = new ArrayList<>();
        final StateTable declared = table;
        final List<AbstractComputerBlockEntity> computers = KineticTable.computers(level, network);
        if (declared == null || computers.isEmpty()) {
            return rows;
        }
        final AbstractComputerBlockEntity by = computers.getFirst();
        for (final LogisticsUplinkBlockEntity uplink : LogisticsUplinks.of(level).on(network)) {
            for (final Map.Entry<StorageKey, Long> held : uplink.createStock().entrySet()) {
                rows.add(new StateRow.Writer(declared)
                        .set(ITEM, held.getKey().displayName().getString())
                        .set(COUNT, held.getValue())
                        .set(UPLINK, uplink.answersTo())
                        .done(by.nodeUuid(), uplink.getBlockPos().asLong()));
            }
        }
        return rows;
    }
}
