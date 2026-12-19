/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.engine.prophet;

import dev.jstech.computers.database.Database;
import dev.jstech.computers.database.DatabaseStore;
import dev.jstech.computers.database.DbColumn;
import dev.jstech.computers.database.DbTable;
import dev.jstech.computers.database.RowRunner;
import dev.jstech.computers.database.TableSeal;
import dev.jstech.computers.program.IqlEngine;
import dev.jstech.computers.program.iql.query.QueryParser;
import dev.jstech.computers.program.iql.query.QueryTable;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

/**
 * Materialized Views (computers/docs/design/databases.md): a query's rows kept as a table of the database in use, read
 * as any table is and written by no statement, refreshed by the engine on a schedule or when asked. Reading it costs
 * nothing of the query it came from.
 */
final class ProphetViews {

    /** The most rows a materialized view keeps. */
    static final int MOST_ROWS = 4_096;
    private static final long TICKS_PER_MINUTE = 1_200L;

    private ProphetViews() {
    }

    static IqlEngine.Outcome create(final ProphetContext ctx, final IProphetCommand.CreateView create) {
        if (!QueryParser.isFull(create.query())) {
            return ProphetContext.fail(ProphetDbTexts.VIEW_NOT_A_QUERY.text());
        }
        final Map<String, ProphetEstate.Refreshed> views = ctx.estate().views();
        final String key = create.name().toLowerCase(Locale.ROOT);
        if (views.size() >= ProphetEstate.MOST_VIEWS) {
            return ProphetContext.fail(ProphetDbTexts.VIEW_TOO_MANY.with(ProphetEstate.MOST_VIEWS));
        }
        final DatabaseStore store = DatabaseStore.of(ctx.level().getServer());
        final String using = RowRunner.using(ctx.core().networkUuid(), ctx.actor());
        final Database database = RowRunner.orMaster(store, ctx.core().networkUuid().value(), using);
        if (database == null) {
            return ProphetContext.fail(ProphetDbTexts.VIEW_NO_DATABASE.with(using, create.name()));
        }
        if (views.containsKey(key) || database.table(create.name()) != null) {
            return ProphetContext.fail(ProphetDbTexts.VIEW_EXISTS.with(create.name()));
        }
        final IqlEngine.Measured run = measured(ctx, create.query());
        if (run.answer() == null) {
            return ProphetContext.fail(ProphetDbTexts.VIEW_QUERY_FAILED.with(create.name(), run.outcome().said()));
        }
        final QueryTable answer = run.answer();
        final List<DbColumn> columns = new ArrayList<>();
        for (int i = 0; i < answer.columns().size(); i++) {
            columns.add(new DbColumn(answer.columns().get(i), answer.types().get(i), false, false, null));
        }
        final DbTable table = new DbTable(create.name(), false, columns, List.of());
        table.rows().addAll(answer.rows());
        table.seal(TableSeal.MATERIALIZED);
        database.putTable(table);
        store.changed();
        final long now = ctx.level().getGameTime();
        views.put(key, new ProphetEstate.Refreshed(create.name(), database.id(), create.query(),
                create.minutes() * TICKS_PER_MINUTE, now));
        ctx.save();
        return ProphetContext.ok(ProphetDbTexts.VIEW_CREATED.with(create.name(), answer.rows().size()));
    }

    static IqlEngine.Outcome view(final ProphetContext ctx, final IProphetCommand.View view) {
        final String key = view.name().toLowerCase(Locale.ROOT);
        final ProphetEstate.Refreshed kept = ctx.estate().views().get(key);
        if (kept == null) {
            return ProphetContext.fail(ProphetDbTexts.VIEW_MISSING.with(view.name()));
        }
        if (view.drop()) {
            final DatabaseStore store = DatabaseStore.of(ctx.level().getServer());
            final Database database = store.byId(kept.database());
            if (database != null) {
                database.removeTable(kept.name());
                store.changed();
            }
            ctx.estate().views().remove(key);
            ctx.save();
            return ProphetContext.ok(ProphetDbTexts.VIEW_DROPPED.with(kept.name()));
        }
        final Text refreshed = refresh(ctx, kept);
        ctx.save();
        return refreshed == null ? ProphetContext.fail(ProphetDbTexts.VIEW_MISSING.with(view.name()))
                : ProphetContext.ok(refreshed);
    }

    /** Refreshes every materialized view whose time has come at {@code now}; whether any was. */
    static boolean refreshDue(final ProphetContext ctx, final long now) {
        boolean any = false;
        for (final ProphetEstate.Refreshed view : List.copyOf(ctx.estate().views().values())) {
            if (view.every() > 0 && now - view.last() >= view.every()) {
                final Text said = refresh(ctx, view);
                ctx.mind().reacted(now, "", said == null ? ProphetDbTexts.VIEW_MISSING.with(view.name())
                        : ProphetDbTexts.VIEW_REFRESH_TOLD.with(view.name(), rowsOf(ctx, view)));
                any = true;
            }
        }
        return any;
    }

    /*
     * Runs a view's query again and puts its rows in place of the old ones: what is said of it, or null when its
     * table is gone. A query that fails keeps the rows it had and says why.
     */
    @Nullable
    private static Text refresh(final ProphetContext ctx, final ProphetEstate.Refreshed view) {
        final DatabaseStore store = DatabaseStore.of(ctx.level().getServer());
        final Database database = store.byId(view.database());
        final DbTable table = database == null ? null : database.table(view.name());
        ctx.estate().views().put(view.name().toLowerCase(Locale.ROOT), view.at(ctx.level().getGameTime()));
        if (table == null) {
            return null;
        }
        final IqlEngine.Measured run = measured(ctx, view.query());
        if (run.answer() == null) {
            return ProphetDbTexts.VIEW_QUERY_FAILED.with(view.name(), run.outcome().said());
        }
        table.rows().clear();
        table.rows().addAll(run.answer().rows());
        store.changed();
        return ProphetDbTexts.VIEW_REFRESHED.with(view.name(), table.rows().size());
    }

    private static int rowsOf(final ProphetContext ctx, final ProphetEstate.Refreshed view) {
        final Database database = DatabaseStore.of(ctx.level().getServer()).byId(view.database());
        final DbTable table = database == null ? null : database.table(view.name());
        return table == null ? 0 : table.rows().size();
    }

    private static IqlEngine.Measured measured(final ProphetContext ctx, final String query) {
        return new IqlEngine(ctx.core(), ctx.caller(), MOST_ROWS, true).withTables(ctx.engine().tablesOf(ctx))
                .measure(query);
    }
}
