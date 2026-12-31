/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.neural;

import dev.jstech.computers.ai.CheckpointInterval;
import dev.jstech.computers.ai.DatasetFile;
import dev.jstech.computers.program.iql.IqlAiStatement;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import org.jetbrains.annotations.Nullable;

/**
 * The AI's Operations as the network's language says them (computers/docs/design/ai.md), for the log's row of one a
 * window or an automation started, which nobody typed: {@code TRAIN MODEL 'forge' ON 'iron.ds' AT ai-1}. One that was
 * typed keeps the words it was typed in.
 */
final class AiStatements {

    /* The game's own items go by the end of their id in a statement, as a player types them. */
    private static final String VANILLA = "minecraft:";

    private AiStatements() {
    }

    static String sample(final DatasetFile.Kind kind, final String item, final long demand, final String from,
                         final String path) {
        final IqlAiStatement.Source source = switch (kind) {
            case STOCK -> IqlAiStatement.Source.STOCK;
            case PLANS -> IqlAiStatement.Source.PLANS;
            case ITEMS, CUSTOM -> IqlAiStatement.Source.ITEMS;
        };
        return statement(IqlAiStatement.Verb.SAMPLE, source, demand, item, from, "", path, "", "");
    }

    static String train(final String model, final String dataset, final String machine) {
        return statement(IqlAiStatement.Verb.TRAIN, IqlAiStatement.Source.ITEMS, 0L, "", "", "", dataset, model,
                machine);
    }

    static String infer(final String item, final long demand, final String into, @Nullable final String model) {
        return statement(IqlAiStatement.Verb.INFER, IqlAiStatement.Source.ITEMS, demand, item, "", into, "",
                model == null ? "" : model, "");
    }

    static String load(final String model, final String machine) {
        return statement(IqlAiStatement.Verb.LOAD, IqlAiStatement.Source.ITEMS, 0L, "", "", "", "", model, machine);
    }

    /**
     * What a dataset of {@code kind} is of, for a row that reads or teaches no item: the days of the stock of
     * {@code item}, or the plans of the database it names. Empty for one of items, whose row says the item.
     */
    static String about(final DatasetFile.Kind kind, final String item) {
        return switch (kind) {
            case STOCK -> "STOCK OF " + itemWord(item);
            case PLANS -> "PLANS OF " + item;
            case ITEMS, CUSTOM -> "";
        };
    }

    /** What a statement calls the item {@code id}. */
    static String itemWord(final String id) {
        return id.startsWith(VANILLA) ? id.substring(VANILLA.length()) : id;
    }

    private static String statement(final IqlAiStatement.Verb verb, final IqlAiStatement.Source source,
                                    final long quantity, final String item, final String from, final String into,
                                    final String path, final String model, final String machine) {
        return new IqlAiStatement(verb, source, quantity, itemWord(item), from, into, path, model, machine,
                CheckpointInterval.DEFAULT_TICKS, OperationPriority.DEFAULT).said();
    }
}
