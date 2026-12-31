/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.engine.prophet;

import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.program.iql.query.IqlType;
import dev.jstech.computers.program.iql.query.IqlValue;
import dev.jstech.computers.program.iql.query.QueryTable;
import dev.jstech.computers.storage.StorageKey;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.jetbrains.annotations.Nullable;

/**
 * Flashback Query (computers/docs/design/databases.md): {@code QUERY * FROM items AS OF 10 MINUTES AGO} reads the
 * stock as it was then, worked back from the stock now and the Operations the log keeps as settled since: what came
 * in since is taken off, what went out is put back. Only reading: rewinding the stock itself would make items twice,
 * so there is no flashback of a table or of the database. A moment older than the log reaches is refused.
 */
final class ProphetFlashback {

    /** The name the stock as it was is read by, in place of {@code items AS OF ...}. */
    static final String AS_OF_TABLE = "items$asof";
    private static final Pattern AS_OF = Pattern.compile(
            "(?i)\\bitems\\s+AS\\s+OF\\s+(\\d{1,6})\\s+(SECONDS?|MINUTES?|HOURS?)\\s+AGO\\b");
    private static final List<String> COLUMNS = List.of("item", "qty");
    private static final long TICKS_PER_SECOND = 20L;
    private static final long SECONDS_PER_MINUTE = 60L;
    private static final long SECONDS_PER_HOUR = 3_600L;

    private ProphetFlashback() {
    }

    /** {@code statement} with its {@code items AS OF ...} read as the stock then, or null when it has none. */
    @Nullable
    static Rewritten rewrite(final String statement) {
        final Matcher found = AS_OF.matcher(statement);
        if (!found.find()) {
            return null;
        }
        final long count = Long.parseLong(found.group(1));
        final String unit = found.group(2).toUpperCase(Locale.ROOT);
        final long seconds = unit.startsWith("HOUR") ? count * SECONDS_PER_HOUR
                : unit.startsWith("MINUTE") ? count * SECONDS_PER_MINUTE : count;
        // The table's name holds a dollar sign, which a replacement would read as a group's number.
        return new Rewritten(found.replaceFirst(Matcher.quoteReplacement(AS_OF_TABLE)), seconds * TICKS_PER_SECOND);
    }

    /**
     * How far back {@code core}'s log reaches, in ticks, when {@code ticksAgo} is beyond it; -1 when the moment is
     * within reach. A log not yet full reaches back to the start.
     */
    static long beyondReach(final MainframeBlockEntity core, final long now, final long ticksAgo) {
        final List<OperationRecord> log = core.recentOperations();
        if (log.size() < MainframeBlockEntity.OPERATION_LOG_MAX) {
            return -1L;
        }
        final long oldest = log.getLast().settledAt();
        return now - ticksAgo < oldest ? now - oldest : -1L;
    }

    /** The stock of {@code core}'s network as it was {@code ticksAgo} before {@code now}, a row an item. */
    static QueryTable table(final MainframeBlockEntity core, final long now, final long ticksAgo) {
        // By the item's id, as a query names it, not the index's own key.
        final Map<String, Long> stock = new LinkedHashMap<>();
        for (final Map.Entry<StorageKey, Long> held : core.networkIndex().snapshot().entrySet()) {
            stock.merge(held.getKey().registryId().toString(), held.getValue(), Long::sum);
        }
        final long moment = now - ticksAgo;
        for (final OperationRecord record : core.recentOperations()) {
            if (record.settledAt() <= moment || record.key() == null || record.moved() <= 0
                    // A SAMPLE of a stock reads days, and one of a database plans: neither took the item away.
                    || record.type() == OperationRecord.TYPE_SAMPLE && !record.asked().isEmpty()) {
                continue;
            }
            final long change = switch (record.type()) {
                case OperationRecord.TYPE_INSERT, OperationRecord.TYPE_STORE, OperationRecord.TYPE_CRAFT,
                     OperationRecord.TYPE_FETCH, OperationRecord.TYPE_INFER, OperationRecord.TYPE_RECEIVE,
                     OperationRecord.TYPE_RESTORE -> -record.moved();
                case OperationRecord.TYPE_SELECT, OperationRecord.TYPE_DELETE, OperationRecord.TYPE_DROP,
                     OperationRecord.TYPE_SAMPLE, OperationRecord.TYPE_SEND -> record.moved();
                default -> 0L;
            };
            if (change != 0) {
                stock.merge(record.key().registryId().toString(), change, Long::sum);
            }
        }
        final List<List<IqlValue>> rows = new ArrayList<>();
        stock.forEach((item, qty) -> {
            if (qty > 0) {
                rows.add(List.of(IqlValue.item(item), new IqlValue.Int(qty)));
            }
        });
        return new QueryTable(COLUMNS, List.of(IqlType.ITEM, IqlType.INT), rows);
    }

    /** A statement read for a past moment: the statement to run, and how long ago the moment is, in ticks. */
    record Rewritten(String statement, long ticksAgo) {
    }
}
