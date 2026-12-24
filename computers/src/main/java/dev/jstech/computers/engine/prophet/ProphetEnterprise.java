/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.engine.prophet;

import dev.jstech.computers.database.BlockchainRows;
import dev.jstech.computers.database.Database;
import dev.jstech.computers.database.DatabaseStore;
import dev.jstech.computers.database.DbTable;
import dev.jstech.computers.database.RowRunner;
import dev.jstech.computers.database.TableSeal;
import dev.jstech.computers.engine.NearData;
import dev.jstech.computers.engine.QueryPlan;
import dev.jstech.computers.program.IqlEngine;
import dev.jstech.computers.program.iql.IqlTable;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.teracoin.TeracoinState;
import dev.jstech.core.format.Unit;
import dev.jstech.core.format.UnitFormatter;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.jetbrains.annotations.Nullable;

/**
 * Runs the Prophet Database's own statements beyond its states, each at the version it came in
 * (computers/docs/design/databases.md), and does on every tick of its Mainframe what they keep going: refreshing the
 * materialized views, tuning itself, bringing the standby up to date and copying the catalogue to other networks.
 */
final class ProphetEnterprise {

    /** What one item held in memory takes of it, in bytes: its rows kept by column. */
    static final long HOT_BYTES = 65_536L;
    private static final Pattern BLOCKCHAIN = Pattern.compile("(?is)TABLE\\s+([A-Za-z_][A-Za-z0-9_$#.]*)\\s*\\((.*)\\)"
            + "\\s*;?");
    private static final Pattern MOD_FILTER = Pattern.compile("(?i)\\bitem\\s+LIKE\\s+'([a-z0-9_.-]+):%'");
    private static final List<String> FEATURE_COLUMNS = List.of("feature", "since", "here");
    private static final List<String> HOT_COLUMNS = List.of("item", "qty");
    private static final long TUNE_TICKS = 200L;
    private static final long TICKS_PER_SECOND = 20L;

    private ProphetEnterprise() {
    }

    static IqlEngine.Outcome run(final ProphetContext ctx, final IProphetCommand command) {
        final ProphetFeature needed = featureOf(command);
        if (needed != null && !ctx.has(needed)) {
            return ctx.notEnabled(needed);
        }
        return switch (command) {
            case IProphetCommand.CreatePluggable create -> ProphetCatalogues.create(ctx, create);
            case IProphetCommand.AlterPluggable alter -> ProphetCatalogues.alter(ctx, alter);
            case IProphetCommand.DropPluggable drop -> ProphetCatalogues.drop(ctx, drop);
            case IProphetCommand.SetContainer set -> ProphetCatalogues.setContainer(ctx, set);
            case IProphetCommand.ShowPluggables show -> ProphetCatalogues.show(ctx);
            case IProphetCommand.Queue queue -> ProphetQueues.queue(ctx, queue);
            case IProphetCommand.Enqueue enqueue -> ProphetQueues.enqueue(ctx, enqueue);
            case IProphetCommand.Dequeue dequeue -> ProphetQueues.dequeue(ctx, dequeue);
            case IProphetCommand.ShowQueues show -> ProphetQueues.show(ctx);
            case IProphetCommand.CreateView create -> ProphetViews.create(ctx, create);
            case IProphetCommand.View view -> ProphetViews.view(ctx, view);
            case IProphetCommand.Partition partition -> partition(ctx, partition.on());
            case IProphetCommand.InMemory hot -> inMemory(ctx, hot);
            case IProphetCommand.ShowInMemory show -> showInMemory(ctx);
            case IProphetCommand.Autonomous autonomous -> autonomous(ctx, autonomous.on());
            case IProphetCommand.Backup backup -> ProphetBackups.backup(ctx, backup);
            case IProphetCommand.ListBackups list -> ProphetBackups.list(ctx);
            case IProphetCommand.Replication replication -> ProphetCopies.replication(ctx, replication);
            case IProphetCommand.DataGuard guard -> ProphetDataGuard.run(ctx, guard);
            case IProphetCommand.ShowFeatures show -> features(ctx);
            case IProphetCommand.ExplainPlan explain -> explain(ctx, explain.query());
            case IProphetCommand.BlockchainTable table -> blockchain(ctx, table.createTable());
            case IProphetCommand.Malformed bad -> ProphetContext.fail(usageOf(bad));
        };
    }

    /** How the statement that begins as {@code bad} does is written. */
    static Text usageOf(final IProphetCommand.Malformed bad) {
        return (switch (bad.what()) {
            case IProphetCommand.BAD_QUEUE -> ProphetDbTexts.USAGE_QUEUE;
            case IProphetCommand.BAD_VIEW -> ProphetDbTexts.USAGE_VIEW;
            case IProphetCommand.BAD_INMEMORY -> ProphetDbTexts.USAGE_INMEMORY;
            case IProphetCommand.BAD_BACKUP -> ProphetDbTexts.USAGE_BACKUP;
            case IProphetCommand.BAD_REPLICATION -> ProphetDbTexts.USAGE_REPLICATION;
            default -> ProphetDbTexts.USAGE_PLUGGABLE;
        }).text();
    }

    /** What the engine keeps going on {@code ctx}'s Mainframe at {@code now}; whether anything it keeps changed. */
    static boolean tick(final ProphetContext ctx, final long now) {
        boolean changed = false;
        if (ctx.has(ProphetFeature.MATERIALIZED_VIEWS) && !ctx.estate().views().isEmpty()) {
            changed |= ProphetViews.refreshDue(ctx, now);
        }
        if (ctx.has(ProphetFeature.AUTONOMOUS) && ctx.estate().autonomous() && now % TUNE_TICKS == 0L) {
            changed |= tune(ctx, now);
        }
        if (ctx.has(ProphetFeature.DATA_GUARD)) {
            ProphetDataGuard.applyDue(ctx, now);
        }
        if (ctx.has(ProphetFeature.GOLDENGATE)) {
            changed |= ProphetCopies.copyDue(ctx, now);
        }
        return changed;
    }

    /** The plan of {@code query}, with where each step ran, as EXPLAIN PLAN FOR shows it. */
    static IqlEngine.Outcome explain(final ProphetContext ctx, final String query) {
        final ProphetFlashback.Rewritten past = ProphetFlashback.rewrite(query);
        final String statement = past == null ? query : past.statement();
        final IqlEngine engine = new IqlEngine(ctx.core(), ctx.caller(), ctx.rowLimit(), true)
                .withTables(ctx.engine().tablesOf(ctx, past == null ? -1L : past.ticksAgo()));
        return NearData.explain(ctx.core(), engine, statement, ctx.has(ProphetFeature.SMART_SCAN),
                pruned(ctx, statement));
    }

    /* The feature a command needs, or null for one every version has. */
    @Nullable
    private static ProphetFeature featureOf(final IProphetCommand command) {
        return switch (command) {
            case IProphetCommand.CreatePluggable c -> ProphetFeature.MULTITENANT;
            case IProphetCommand.AlterPluggable c -> ProphetFeature.MULTITENANT;
            case IProphetCommand.DropPluggable c -> ProphetFeature.MULTITENANT;
            case IProphetCommand.SetContainer c -> ProphetFeature.MULTITENANT;
            case IProphetCommand.ShowPluggables c -> ProphetFeature.MULTITENANT;
            case IProphetCommand.Queue c -> ProphetFeature.ADVANCED_QUEUING;
            case IProphetCommand.Enqueue c -> ProphetFeature.ADVANCED_QUEUING;
            case IProphetCommand.Dequeue c -> ProphetFeature.ADVANCED_QUEUING;
            case IProphetCommand.ShowQueues c -> ProphetFeature.ADVANCED_QUEUING;
            case IProphetCommand.CreateView c -> ProphetFeature.MATERIALIZED_VIEWS;
            case IProphetCommand.View c -> ProphetFeature.MATERIALIZED_VIEWS;
            case IProphetCommand.Partition c -> ProphetFeature.PARTITIONING;
            case IProphetCommand.InMemory c -> ProphetFeature.IN_MEMORY;
            case IProphetCommand.ShowInMemory c -> ProphetFeature.IN_MEMORY;
            case IProphetCommand.Autonomous c -> ProphetFeature.AUTONOMOUS;
            case IProphetCommand.Backup c -> ProphetFeature.RMAN;
            case IProphetCommand.ListBackups c -> ProphetFeature.RMAN;
            case IProphetCommand.Replication c -> ProphetFeature.GOLDENGATE;
            case IProphetCommand.DataGuard c -> ProphetFeature.DATA_GUARD;
            case IProphetCommand.BlockchainTable c -> ProphetFeature.BLOCKCHAIN_TABLES;
            case IProphetCommand.ShowFeatures c -> null;
            case IProphetCommand.ExplainPlan c -> null;
            case IProphetCommand.Malformed c -> null;
        };
    }

    private static IqlEngine.Outcome partition(final ProphetContext ctx, final boolean on) {
        ctx.estate().partitioned(on);
        ctx.save();
        return ProphetContext.ok(on ? ProphetDbTexts.PARTITIONED.with(mods(ctx).size())
                : ProphetDbTexts.UNPARTITIONED.text());
    }

    /*
     * The partitions a partitioned catalogue's scan is cut to when the query names one mod's items
     * ({@code item LIKE 'create:%'}): how many partitions there are and the rows of the one read; null otherwise.
     */
    @Nullable
    private static QueryPlan.Pruned pruned(final ProphetContext ctx, final String statement) {
        final Matcher found = MOD_FILTER.matcher(statement);
        if (!ctx.estate().partitioned() || !ctx.has(ProphetFeature.PARTITIONING) || !found.find()) {
            return null;
        }
        final String mod = found.group(1).toLowerCase(Locale.ROOT);
        long rows = 0L;
        for (final StorageKey key : ctx.core().networkIndex().snapshot().keySet()) {
            if (key.id().substring(key.id().indexOf('|') + 1).startsWith(mod + ":")) {
                rows++;
            }
        }
        return new QueryPlan.Pruned(Math.max(1, mods(ctx).size()), rows);
    }

    /* The mods whose items the network holds: the catalogue's partitions. */
    private static Set<String> mods(final ProphetContext ctx) {
        final Set<String> mods = new HashSet<>();
        for (final StorageKey key : ctx.core().networkIndex().snapshot().keySet()) {
            final String id = key.id().substring(key.id().indexOf('|') + 1);
            final int colon = id.indexOf(':');
            mods.add(colon < 0 ? "minecraft" : id.substring(0, colon));
        }
        return mods;
    }

    private static IqlEngine.Outcome inMemory(final ProphetContext ctx, final IProphetCommand.InMemory hot) {
        final ProphetNames.Found found = ProphetNames.find(hot.item(), ProphetEngine.preferred(ctx.core()));
        final StorageKey key = found.key();
        if (key == null) {
            return ProphetContext.fail(found.could().isEmpty() ? ProphetTexts.UNKNOWN_ITEM.with(hot.item())
                    : ProphetTexts.SEVERAL_ITEMS.with(hot.item(), String.join(", ", found.could())));
        }
        final Set<String> held = ctx.estate().hot();
        final Text name = GameText.of(key.displayName());
        if (!hot.on()) {
            if (!held.remove(key.id())) {
                return ProphetContext.fail(ProphetDbTexts.INMEMORY_NOT.with(name));
            }
            ctx.save();
            return ProphetContext.ok(ProphetDbTexts.INMEMORY_OFF.with(name));
        }
        if (!held.contains(key.id()) && held.size() >= ProphetEstate.MOST_HOT) {
            return ProphetContext.fail(ProphetDbTexts.INMEMORY_FULL.with(ProphetEstate.MOST_HOT));
        }
        held.add(key.id());
        ctx.save();
        return ProphetContext.ok(ProphetDbTexts.INMEMORY_ON.with(name));
    }

    private static IqlEngine.Outcome showInMemory(final ProphetContext ctx) {
        final List<List<Text>> rows = new ArrayList<>();
        for (final String item : ctx.estate().hot()) {
            final StorageKey key = ctx.mind().key(item);
            final long qty = key == null ? 0L : ctx.core().networkIndex().grossAvailable(key, null);
            rows.add(List.of(key == null ? Text.literal(item) : GameText.of(key.displayName()),
                    Text.literal(Long.toString(qty))));
        }
        final String bytes = UnitFormatter.forCurrentLocale().compact(rows.size() * HOT_BYTES, Unit.BYTES);
        return new IqlEngine.Outcome(true, ProphetDbTexts.INMEMORY_LISTED.with(rows.size(), bytes), List.of(),
                new IqlTable(HOT_COLUMNS, rows));
    }

    private static IqlEngine.Outcome autonomous(final ProphetContext ctx, final boolean on) {
        ctx.estate().autonomous(on);
        ctx.save();
        return ProphetContext.ok((on ? ProphetDbTexts.AUTONOMOUS_ON : ProphetDbTexts.AUTONOMOUS_OFF).text());
    }

    /*
     * Tunes how often it looks and how much it asks for by how its states stand: a state at work or failing to hold
     * has it look as often as it can and ask for more at once; every state holding lets it look less often. One above
     * its band asks for nothing, so it counts as holding. Whether either changed.
     */
    private static boolean tune(final ProphetContext ctx, final long now) {
        boolean struggling = false;
        for (final ProphetStates.KeepState keep : ctx.mind().states().keeps()) {
            if (keep.status() == ProphetStates.Status.WORKING
                    || keep.status() == ProphetStates.Status.CANNOT_HOLD) {
                struggling = true;
                break;
            }
        }
        final List<Integer> intervals = ProphetMind.INTERVALS;
        final List<Long> batches = ProphetMind.BATCHES;
        final int interval = struggling ? intervals.getFirst()
                : intervals.get(Math.min(intervals.size() - 1, intervals.indexOf(ctx.mind().interval()) + 1));
        final long batch = struggling
                ? batches.get(Math.min(batches.size() - 1, batches.indexOf(ctx.mind().maxBatch()) + 1))
                : ProphetMind.DEFAULT_BATCH;
        if (interval == ctx.mind().interval() && batch == ctx.mind().maxBatch()) {
            return false;
        }
        ctx.mind().interval(interval);
        ctx.mind().maxBatch(batch);
        ctx.mind().reacted(now, "", ProphetDbTexts.AUTONOMOUS_TUNED.with(interval / TICKS_PER_SECOND, batch));
        return true;
    }

    private static IqlEngine.Outcome features(final ProphetContext ctx) {
        final List<List<Text>> rows = new ArrayList<>();
        int here = 0;
        for (final ProphetFeature feature : ProphetFeature.values()) {
            final boolean has = ctx.has(feature);
            if (has) {
                here++;
            }
            rows.add(List.of(Text.literal(feature.productName()), Text.literal(feature.since()),
                    has ? ProphetDbTexts.FEATURE_HERE.text() : ProphetDbTexts.FEATURE_LATER.with(feature.since())));
        }
        return new IqlEngine.Outcome(true, ProphetDbTexts.FEATURES_LISTED.with(ctx.version(), here,
                ProphetFeature.values().length), List.of(), new IqlTable(FEATURE_COLUMNS, rows));
    }

    /*
     * CREATE BLOCKCHAIN TABLE: the table made as CREATE TABLE makes it, with the chain's columns after its own, and
     * sealed so its rows are only ever added.
     */
    private static IqlEngine.Outcome blockchain(final ProphetContext ctx, final String createTable) {
        final Matcher found = BLOCKCHAIN.matcher(createTable);
        if (!found.matches()) {
            return ctx.run("CREATE " + createTable);
        }
        final String name = found.group(1);
        final IqlEngine.Outcome made = ctx.run("CREATE TABLE " + name + " (" + found.group(2) + ", "
                + BlockchainRows.CHAIN_COLUMNS.get(0) + " INT, " + BlockchainRows.CHAIN_COLUMNS.get(1) + " INT, "
                + BlockchainRows.CHAIN_COLUMNS.get(2) + " TEXT)");
        if (!made.ok()) {
            return made;
        }
        final int dot = name.indexOf('.');
        final String database = dot < 0 ? RowRunner.using(ctx.core().networkUuid(), ctx.actor())
                : name.substring(0, dot);
        final String table = dot < 0 ? name : name.substring(dot + 1);
        final DatabaseStore store = DatabaseStore.of(ctx.level().getServer());
        final Database in = store.named(ctx.core().networkUuid().value(), database);
        final DbTable sealed = in == null ? null : in.table(table);
        if (sealed != null) {
            sealed.seal(TableSeal.BLOCKCHAIN);
            store.changed();
        }
        return ProphetContext.ok(ProphetDbTexts.BLOCKCHAIN_CREATED.with(table,
                TeracoinState.of(ctx.level().getServer()).chain().height()));
    }
}
