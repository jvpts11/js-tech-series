/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation;

import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

/**
 * The upkeep of a network's index, ANALYZE, VACUUM and REINDEX, run and written in the Operations log in one place, so
 * the one typed at a prompt leaves the same row as the one clicked in a terminal's Upkeep (computers/docs/design/
 * operations.md, "What the log shows"). Each settles at once but REINDEX, whose new catalog is built off the tick and
 * logged when it is swapped in.
 */
@TextHolder
public final class IndexUpkeep {

    /** What an ANALYZE's and a REINDEX's row name what they worked on: the index. */
    public static final TextKey INDEX = TextKey.of("jsc.terminal.maintenance.index", "index");
    /** What a VACUUM's row names what it cleared. */
    public static final TextKey GHOST_ROWS = TextKey.of("jsc.terminal.maintenance.ghost_rows", "ghost rows");

    private IndexUpkeep() {
    }

    /**
     * Reconciles the index of {@code mainframe}'s network with its disks now and logs it as asked by {@code by}.
     *
     * @return how many kinds of thing the catalog holds after it
     */
    public static long analyze(final MainframeBlockEntity mainframe, final ServerLevel level, final String by) {
        final NetworkIndex index = mainframe.networkIndex();
        index.analyzeIncremental(level, mainframe.networkUuid());
        final long kinds = index.catalogSize();
        record(mainframe, OperationRecord.TYPE_ANALYZE, icon(Items.SPYGLASS, INDEX), kinds, by,
                OperationStatements.current());
        return kinds;
    }

    /**
     * Clears the entries of the index nothing stands behind any more, now, and logs it as asked by {@code by}.
     *
     * @return how many entries it cleared
     */
    public static int vacuum(final MainframeBlockEntity mainframe, final ServerLevel level, final String by) {
        final int freed = mainframe.networkIndex().vacuum(level, mainframe.networkUuid());
        record(mainframe, OperationRecord.TYPE_VACUUM, icon(Items.HOPPER, GHOST_ROWS), freed, by,
                OperationStatements.current());
        return freed;
    }

    /**
     * Rebuilds the index from the disks off the tick; once the new catalog is in, logs it as asked by {@code by} and
     * runs {@code whenDone}.
     */
    public static void reindex(final MainframeBlockEntity mainframe, final String by,
                               @Nullable final Runnable whenDone) {
        // Taken now: the swap comes on a later tick, when no statement is being run any more.
        final String statement = OperationStatements.current();
        mainframe.reindexAsync(() -> {
            final long kinds = mainframe.networkIndex().catalogSize();
            record(mainframe, OperationRecord.TYPE_REINDEX, icon(Items.COMPASS, INDEX), kinds, by, statement);
            if (whenDone != null) {
                whenDone.run();
            }
        });
    }

    /** An item standing on a log row for what is not one: {@code item}, named {@code label}. */
    public static ItemStack icon(final Item item, final Component label) {
        final ItemStack stack = new ItemStack(item);
        stack.set(DataComponents.CUSTOM_NAME, label);
        return stack;
    }

    private static ItemStack icon(final Item item, final TextKey label) {
        return icon(item, GameText.component(label));
    }

    private static void record(final MainframeBlockEntity mainframe, final byte type, final ItemStack icon,
                               final long count, final String by, @Nullable final String statement) {
        final OperationRecord made = new OperationRecord(type, StorageKey.of(icon), count, count,
                OperationRecord.STATUS_COMPLETED, List.of()).withBy(by);
        mainframe.recordOperation(statement == null ? made : made.withQuery(statement));
    }
}
