/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.engine;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.ExaModules;
import dev.jstech.computers.blockentity.IServerHost;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.database.Database;
import dev.jstech.computers.database.DatabaseStore;
import dev.jstech.computers.database.RowRunner;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.program.IqlEngine;
import dev.jstech.computers.program.iql.IqlTable;
import dev.jstech.computers.program.iql.query.QueryReads;
import dev.jstech.computers.supercomputer.ParallelQueries;
import dev.jstech.computers.supercomputer.Supercomputers;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextLists;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredItem;
import org.jetbrains.annotations.Nullable;

/**
 * Processing near the data, as the game holds it (computers/docs/design/databases.md): which drives of a network's
 * servers are computational, whether a Mainframe's memory is PIM, and a QUERY's plan with where each step ran, as an
 * engine that has it explains it.
 */
public final class NearData {

    /** The column of a plan that says where each step ran: on the drive, in memory, in PIM memory, on the server. */
    public static final String RAN_ON = "ran_on";
    /** The columns of a plan as an EXPLAIN lists it. */
    public static final List<String> PLAN_COLUMNS = List.of("step", "object", "rows", RAN_ON);

    private static final Pattern WHERE = Pattern.compile(
            "(?is)\\bWHERE\\b(.*?)(?=\\bGROUP\\s+BY\\b|\\bORDER\\s+BY\\b|\\bHAVING\\b|\\bFETCH\\b|\\bLIMIT\\b|$)");
    private static final Pattern GROUP = Pattern.compile(
            "(?is)\\bGROUP\\s+BY\\b(.*?)(?=\\bHAVING\\b|\\bORDER\\s+BY\\b|\\bFETCH\\b|\\bLIMIT\\b|$)");
    /* The longest a WHERE or a GROUP BY is written in a step's name. */
    private static final int MOST_WRITTEN = 40;

    private NearData() {
    }

    /**
     * How many computational drives the hosts of {@code network} hold: of the servers {@code servers} names, or of
     * every host when it names none.
     */
    public static int drives(final ServerLevel level, final NetworkUuid network, final Set<UUID> servers) {
        int found = 0;
        for (final NetworkHosts.Host host : HostIndex.hostsOf(level, network)) {
            if (host.guest() != null || !servers.isEmpty() && !servers.contains(host.node().value())) {
                continue;
            }
            final List<ItemStack> stacks = host.block() instanceof IServerHost server
                    ? server.claimedDriveStacks(host.slot())
                    : host.machine().map(machine -> machine.diskStacks()).orElse(List.of());
            for (final ItemStack stack : stacks) {
                if (isOneOf(stack, ComputingModule.COMPUTATIONAL_DRIVES)) {
                    found++;
                }
            }
        }
        return found;
    }

    /** Whether {@code core} has a PIM module among its memory. */
    public static boolean pim(final MainframeBlockEntity core) {
        for (final ItemStack stack : core.seatedRam()) {
            if (isOneOf(stack, ExaModules.PIM_MODULES)) {
                return true;
            }
        }
        return false;
    }

    /**
     * {@code statement}'s plan as {@code engine} runs it on {@code core}, with where each step ran: the plan's table
     * and its line, or why the query did not run.
     *
     * @param nearData whether the engine runs a query's steps near the data
     * @param pruned   the partitions a partitioned catalogue's scan was cut to, or null
     */
    public static IqlEngine.Outcome explain(final MainframeBlockEntity core, final IqlEngine engine,
                                            final String statement, final boolean nearData,
                                            @Nullable final QueryPlan.Pruned pruned) {
        final IqlEngine.Measured measured = engine.measure(statement);
        final QueryReads reads = measured.reads();
        if (reads == null || !(core.getLevel() instanceof ServerLevel level) || core.networkUuid() == null) {
            return measured.outcome();
        }
        final QueryPlan.Plan plan = planOf(level, core, reads, statement, nearData, pruned);
        final List<List<Text>> rows = new ArrayList<>();
        for (final QueryPlan.Step step : plan.steps()) {
            rows.add(List.of(Text.literal(step.step()), Text.literal(step.object()),
                    Text.literal(Long.toString(step.rows())), step.where().said()));
        }
        // A big query says where it would run in parallel, and how long it takes there and on the Mainframe alone.
        final Text parallel = ParallelQueries.plan(level, core.networkUuid(), reads.scannedRows(),
                Supercomputers.aloneRmax(core.currentBuild().cpus()));
        final Text summary = parallel.equals(Text.EMPTY) ? plan.summary()
                : TextLists.join(" ", List.of(parallel, plan.summary()));
        return new IqlEngine.Outcome(true, summary, List.of(), new IqlTable(PLAN_COLUMNS, rows),
                reads.scannedRows());
    }

    /** The plan of a query that read {@code reads} on {@code core}'s network. */
    public static QueryPlan.Plan planOf(final ServerLevel level, final MainframeBlockEntity core,
                                        final QueryReads reads, final String statement, final boolean nearData,
                                        @Nullable final QueryPlan.Pruned pruned) {
        final NetworkUuid network = core.networkUuid();
        final String using = RowRunner.using(network, IqlEngine.actorNow());
        final DatabaseStore store = DatabaseStore.of(level.getServer());
        final Set<UUID> servers = new HashSet<>();
        final Predicate<QueryReads.Scan> onDrives = scan -> {
            final Database database = store.named(network.value(), scan.database() == null ? using : scan.database());
            final boolean found = database != null && database.table(scan.table()) != null;
            if (found) {
                servers.addAll(database.fileServers());
            }
            return found;
        };
        // Each scan is looked at once first, so the servers its tables lie on are known before the drives are counted.
        for (final QueryReads.Scan scan : reads.scans()) {
            onDrives.test(scan);
        }
        final int drives = servers.isEmpty() ? 0 : drives(level, network, servers);
        return QueryPlan.of(reads, onDrives, nearData, drives, pim(core), written(WHERE, statement),
                written(GROUP, statement), pruned);
    }

    private static String written(final Pattern part, final String statement) {
        final Matcher found = part.matcher(statement);
        if (!found.find()) {
            return "";
        }
        final String text = found.group(1).strip().replaceAll("\\s+", " ");
        return text.length() <= MOST_WRITTEN ? text : text.substring(0, MOST_WRITTEN - 3) + "...";
    }

    private static boolean isOneOf(final ItemStack stack, final List<DeferredItem<Item>> items) {
        if (stack.isEmpty()) {
            return false;
        }
        for (final DeferredItem<Item> item : items) {
            if (stack.is(item.get())) {
                return true;
            }
        }
        return false;
    }
}
