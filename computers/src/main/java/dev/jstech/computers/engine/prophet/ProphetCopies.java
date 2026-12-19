/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.engine.prophet;

import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.operation.payload.network.NetworkLookup;
import dev.jstech.computers.program.IqlEngine;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.program.iql.query.IqlType;
import dev.jstech.computers.program.iql.query.IqlValue;
import dev.jstech.computers.program.iql.query.QueryTable;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.wan.WanFederation;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import org.jetbrains.annotations.Nullable;

/**
 * GoldenGate (computers/docs/design/databases.md): the catalogue of this network copied to another network of the
 * federation that runs the Prophet Database, every so often, and read there as a table of its own
 * ({@code items$<this network>}) without crossing the WAN. The copy is of the counts, never of the items, and it is
 * as old as the last time it came.
 */
final class ProphetCopies {

    /** How often the catalogue is copied, in ticks. */
    static final long COPY_TICKS = 200L;
    /** What a copy is read as on the network it went to, before the sending network's name. */
    static final String COPY_PREFIX = "items$";
    private static final List<String> COLUMNS = List.of("item", "qty", "copied");
    private static final long TICKS_PER_SECOND = 20L;

    private ProphetCopies() {
    }

    static IqlEngine.Outcome replication(final ProphetContext ctx, final IProphetCommand.Replication replication) {
        final String name = replication.network().toLowerCase(Locale.ROOT);
        final Map<String, Long> replicas = ctx.estate().replicas();
        if (!replication.start()) {
            if (replicas.remove(name) == null) {
                return ProphetContext.fail(ProphetDbTexts.NOT_REPLICATING.with(replication.network()));
            }
            ctx.save();
            return ProphetContext.ok(ProphetDbTexts.REPLICATION_STOPPED.with(replication.network()));
        }
        final String own = NetworkNames.of(ctx.level().getServer(), ctx.core().networkUuid()).orElse("");
        if (own.isEmpty()) {
            return ProphetContext.fail(ProphetDbTexts.UNNAMED.text());
        }
        if (target(ctx, name) == null) {
            return ProphetContext.fail(ProphetDbTexts.NO_SUCH_NETWORK.with(replication.network()));
        }
        if (!replicas.containsKey(name) && replicas.size() >= ProphetEstate.MOST_REPLICAS) {
            return ProphetContext.fail(ProphetDbTexts.REPLICAS_TOO_MANY.with(ProphetEstate.MOST_REPLICAS));
        }
        replicas.put(name, -1L);
        ctx.save();
        return ProphetContext.ok(ProphetDbTexts.REPLICATING.with(replication.network(), COPY_TICKS / TICKS_PER_SECOND,
                COPY_PREFIX + own.toLowerCase(Locale.ROOT)));
    }

    /**
     * Sends the catalogue to each network it replicates to whose time has come at {@code now}, where the Prophet
     * Database runs and the federation still reaches; whether any was sent.
     */
    static boolean copyDue(final ProphetContext ctx, final long now) {
        final Map<String, Long> replicas = ctx.estate().replicas();
        if (replicas.isEmpty()) {
            return false;
        }
        final String own = NetworkNames.of(ctx.level().getServer(), ctx.core().networkUuid()).orElse("")
                .toLowerCase(Locale.ROOT);
        boolean any = false;
        for (final Map.Entry<String, Long> replica : List.copyOf(replicas.entrySet())) {
            if (own.isEmpty() || replica.getValue() >= 0 && now - replica.getValue() < COPY_TICKS) {
                continue;
            }
            replicas.put(replica.getKey(), now);
            any = true;
            final MainframeBlockEntity there = target(ctx, replica.getKey());
            if (there == null || !Programs.PROPHET_DATABASE.equals(there.activeEngine())) {
                continue;
            }
            final Map<String, Long> rows = new LinkedHashMap<>();
            for (final Map.Entry<StorageKey, Long> held : ctx.core().networkIndex().snapshot().entrySet()) {
                if (rows.size() >= ProphetEstate.MOST_COPY_ROWS) {
                    break;
                }
                // By the item's id, as a query names it, not the index's own key.
                rows.merge(held.getKey().registryId().toString(), held.getValue(), Long::sum);
            }
            ctx.engine().received(there, own, new ProphetEstate.Copy(now, rows));
        }
        return any;
    }

    /** The copy named {@code table} ({@code items$<network>}) as a table, or null when none came by that name. */
    @Nullable
    static QueryTable table(final ProphetEstate estate, final String table, final long now) {
        final String lower = table.toLowerCase(Locale.ROOT);
        if (!lower.startsWith(COPY_PREFIX)) {
            return null;
        }
        final ProphetEstate.Copy copy = estate.copies().get(lower.substring(COPY_PREFIX.length()));
        if (copy == null) {
            return null;
        }
        final List<List<IqlValue>> rows = new ArrayList<>();
        final IqlValue age = new IqlValue.Int((now - copy.at()) / TICKS_PER_SECOND);
        copy.rows().forEach((item, qty) -> rows.add(List.of(new IqlValue.Item(item), new IqlValue.Int(qty), age)));
        return new QueryTable(COLUMNS, List.of(IqlType.ITEM, IqlType.INT, IqlType.INT), rows);
    }

    /* The Mainframe running the network named {@code name}, if the federation reaches it from here. */
    @Nullable
    private static MainframeBlockEntity target(final ProphetContext ctx, final String name) {
        final Optional<NetworkUuid> network = NetworkNames.holder(ctx.level().getServer(), name);
        if (network.isEmpty() || network.get().equals(ctx.core().networkUuid())
                || WanFederation.of(ctx.level()).path(ctx.core().networkUuid(), network.get(),
                ctx.level().getGameTime()).isEmpty()) {
            return null;
        }
        return NetworkLookup.resolveMainframe(ctx.level(), network.get());
    }
}
