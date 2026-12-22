/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql;

import dev.jstech.core.jstechseries.operation.OperationPriority;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

/**
 * A MIGRATE (computers/docs/design/operations.md, "Upkeep of the storage"): items moved between the network's servers
 * by the kind of their disks, an amount of one item, or the items most or least asked for in the last hour:
 * <pre>
 * MIGRATE 512 cobblestone TO TIER hdd
 * MIGRATE HOT 50 TO TIER nvme
 * MIGRATE COLD 200 TO TIER hdd PRIORITY LOW
 * </pre>
 * Pure: no part of the game.
 *
 * @param rank     which items: one named, the hot ones, or the cold ones
 * @param count    how many of the item, {@link IqlOperation#ALL} for all of it; how many kinds, for the hot or cold
 * @param item     the item, for {@link Rank#ITEM}; empty otherwise
 * @param tier     the kind of disk they go to: {@code hdd}, {@code ssd} or {@code nvme}
 * @param priority the level its Operations are queued at
 */
public record IqlMigrate(Rank rank, long count, String item, String tier, OperationPriority priority)
        implements IIqlRequest {

    /** The kinds of disk items may go to, as written after TIER. */
    public static final Set<String> TIERS = Set.of("hdd", "ssd", "nvme");

    public IqlMigrate {
        Objects.requireNonNull(rank, "rank must not be null");
        item = item == null ? "" : item;
        tier = tier == null ? "" : tier.toLowerCase(Locale.ROOT);
        priority = priority == null ? OperationPriority.DEFAULT : priority;
    }

    static IqlMigrate parse(final IqlCursor words) {
        words.expect("MIGRATE");
        final Rank rank = words.take("HOT") ? Rank.HOT : words.take("COLD") ? Rank.COLD : Rank.ITEM;
        final long count = words.count();
        final String item = rank == Rank.ITEM ? words.name(IqlError.AN_ITEM) : "";
        if (rank != Rank.ITEM && count <= 0L) {
            throw IqlError.of(IqlError.EXPECTED, IqlError.A_QUANTITY);
        }
        words.expect("TO");
        words.expect("TIER");
        final String tier = words.name(IqlError.A_TIER).toLowerCase(Locale.ROOT);
        if (!TIERS.contains(tier)) {
            throw IqlError.of(IqlError.UNKNOWN_TIER, tier);
        }
        final OperationPriority priority = words.priority();
        words.end();
        return new IqlMigrate(rank, count, item, tier, priority);
    }

    /** Which items a MIGRATE moves. */
    public enum Rank {
        /** An amount of one item. */
        ITEM,
        /** The kinds most asked for in the last hour of the Operations log. */
        HOT,
        /** The kinds least asked for. */
        COLD
    }
}
