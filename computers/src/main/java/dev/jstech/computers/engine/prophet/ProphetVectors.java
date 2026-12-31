/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.engine.prophet;

import dev.jstech.computers.ai.ItemVectors;
import dev.jstech.computers.database.Database;
import dev.jstech.computers.database.DatabaseStore;
import dev.jstech.computers.database.DbTable;
import dev.jstech.computers.database.RowRunner;
import dev.jstech.computers.database.VectorIndexes;
import dev.jstech.computers.machine.IqlTables;
import dev.jstech.computers.neural.NeuralFiles;
import dev.jstech.computers.neural.NeuralMachines;
import dev.jstech.computers.neural.NeuralState;
import dev.jstech.computers.program.IqlEngine;
import dev.jstech.computers.program.iql.IqlTable;
import dev.jstech.core.format.Unit;
import dev.jstech.core.format.UnitFormatter;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * The Prophet Database's vector indexes as its studio lists them (computers/docs/design/ai.md): {@code SHOW VECTOR
 * INDEXES} answers each index of the database in use with its table and column, its embedding model and the machine it
 * is loaded on, what it reads, how many items it holds, what it weighs and when it was built.
 */
@TextHolder
final class ProphetVectors {

    static final TextKey LISTED = TextKey.of("jsc.prophet.vector.listed", "Vector indexes: %s");
    static final TextKey READS = TextKey.of("jsc.prophet.vector.reads", "recipes and tags");
    static final TextKey NOT_LOADED = TextKey.of("jsc.prophet.vector.not_loaded",
            "not loaded: no query reads it");
    static final TextKey LOADED_ON = TextKey.of("jsc.prophet.vector.loaded_on", "%s, %s of video memory");
    static final TextKey MODEL = TextKey.of("jsc.prophet.vector.model", "%s (%s, %s)");
    static final TextKey ITEMS = TextKey.of("jsc.prophet.vector.items", "%s, a new one added as it is stored");
    static final TextKey SIZE = TextKey.of("jsc.prophet.vector.size", "%s on %s");
    static final TextKey COLUMN = TextKey.of("jsc.prophet.vector.column", "%s  VECTOR(%s)");
    static final TextKey BUILT = TextKey.of("jsc.prophet.vector.built", "%s min ago");

    /**
     * The columns SHOW VECTOR INDEXES answers, as the studio reads them; the last three bare, for its status bar: how
     * many items, the model's name and the machine it is loaded on.
     */
    static final List<String> COLUMNS = List.of("name", "table", "column", "model", "loaded on", "reads", "items",
            "size", "built", "count", "embedder", "machine");
    private static final String SHOW = "SHOW VECTOR INDEXES";
    private static final long TICKS_A_MINUTE = 1_200L;

    private ProphetVectors() {
    }

    /** Whether {@code statement} is SHOW VECTOR INDEXES. */
    static boolean isShow(final String statement) {
        String text = statement.strip();
        while (text.endsWith(";")) {
            text = text.substring(0, text.length() - 1).strip();
        }
        return text.replaceAll("\\s+", " ").equalsIgnoreCase(SHOW);
    }

    /** The vector indexes of the database {@code ctx}'s actor uses. */
    static IqlEngine.Outcome show(final ProphetContext ctx) {
        final NetworkUuid network = ctx.core().networkUuid();
        final List<List<Text>> rows = new ArrayList<>();
        if (network != null) {
            final Database database = DatabaseStore.of(ctx.level().getServer()).named(network.value(),
                    RowRunner.using(network, ctx.actor()));
            if (database != null) {
                for (final Map.Entry<String, Database.Index> entry : database.indexes().entrySet()) {
                    if (entry.getValue().vector()) {
                        rows.add(row(ctx, network, database, entry.getKey(), entry.getValue()));
                    }
                }
            }
        }
        return new IqlEngine.Outcome(true, LISTED.with(rows.size()), List.of(), new IqlTable(COLUMNS, rows));
    }

    private static List<Text> row(final ProphetContext ctx, final NetworkUuid network, final Database database,
                                  final String name, final Database.Index index) {
        final UnitFormatter numbers = UnitFormatter.forCurrentLocale();
        final Optional<NeuralState.Loaded> loaded = VectorIndexes.loadedModel(ctx.level(), network, index.model());
        final Optional<NeuralState.ModelEntry> file = NeuralState.of(ctx.level().getServer()).model(network,
                index.model());
        final Text model = file.map(entry -> MODEL.with(index.model(),
                entry.model().architecture().serializedName(), numbers.compact(entry.model().parameters())))
                .orElse(Text.literal(index.model()));
        final String machine = loaded.map(one -> NeuralMachines.at(ctx.level(), network, one.via())
                .map(NeuralMachines.Found::name).orElse(one.via().value().toString().substring(0, 8))).orElse("");
        final Text on = loaded.map(one -> LOADED_ON.with(machine, numbers.compact(one.offload().vramBytes(),
                Unit.BYTES))).orElse(NOT_LOADED.text());
        final DbTable table = database.table(index.table());
        // A row a vector, of whatever the rows are: a player's own table holds no items, and read as none of them.
        final long items = table == null ? IqlTables.count(ctx.level(), network, index.table()) : table.rowCount();
        final String weight = numbers.compact(items * ItemVectors.DIMENSIONS * Float.BYTES, Unit.BYTES);
        // One that shares the network's disks is on no server of its own to name.
        final Text size = database.servers().isEmpty() ? Text.literal(weight)
                : SIZE.with(weight, hostOf(ctx, network, database.servers().getFirst()));
        final long minutes = Math.max(0L, (ctx.level().getGameTime() - index.builtAt()) / TICKS_A_MINUTE);
        return List.of(Text.literal(name), Text.literal(index.table()), COLUMN.with(String.join(", ",
                index.columns()).toLowerCase(Locale.ROOT), ItemVectors.DIMENSIONS), model, on, READS.text(),
                ITEMS.with(numbers.compact(items)), size, BUILT.with(minutes), Text.literal(Long.toString(items)),
                Text.literal(index.model()), Text.literal(machine));
    }

    private static String hostOf(final ProphetContext ctx, final NetworkUuid network, final UUID server) {
        return NeuralFiles.host(ctx.level(), network, new NodeUuid(server)).map(host -> host.hostname())
                .orElse(server.toString().substring(0, 8));
    }
}
