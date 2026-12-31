/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.engine;

import dev.jstech.computers.program.iql.query.QueryReads;
import dev.jstech.core.id.IStableName;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import org.jetbrains.annotations.Nullable;

/**
 * A QUERY's plan as an engine's EXPLAIN shows it, root first, with where each step ran
 * (computers/docs/design/databases.md): a table of the player's lies on its servers' drives, the network's catalog in
 * the Mainframe's memory. With processing near the data and computational drives under a single table, its scan, its
 * filter and its sums run on the drives and only what comes out of them crosses the cable; otherwise every row
 * scanned crosses it to be worked on the server. The steps in memory run in PIM memory when the Mainframe has it.
 *
 * <p>Pure: no part of the game.
 */
@TextHolder
public final class QueryPlan {

    /** What a row weighs crossing the cable, in bytes, as the index weighs one. */
    public static final long ROW_BYTES = 128L;

    private static final TextKey ON_DRIVE = TextKey.of("jsc.engine.plan.on_drive", "on the drive");
    private static final TextKey IN_MEMORY = TextKey.of("jsc.engine.plan.in_memory", "in memory");
    private static final TextKey IN_PIM = TextKey.of("jsc.engine.plan.in_pim", "in memory (PIM)");
    private static final TextKey ON_SERVER = TextKey.of("jsc.engine.plan.on_server", "on the server");
    private static final TextKey SMART_SCAN = TextKey.of("jsc.engine.plan.smart_scan",
            "Smart Scan: %s rows read on %s drives; only the %s of the result crossed the cable.");
    private static final TextKey CROSSED = TextKey.of("jsc.engine.plan.crossed",
            "%s rows crossed the cable to be worked on the server.");
    private static final TextKey IN_MEMORY_ONLY = TextKey.of("jsc.engine.plan.memory_only",
            "Read from the Mainframe's memory: nothing crossed the cable.");
    private static final TextKey PARTITIONS = TextKey.of("jsc.engine.plan.partitions", "%s of %s");
    private static final TextKey STATUS = TextKey.of("jsc.engine.plan.status", "Plan: %s steps, %s on the drives");
    private static final String RETURN = "RETURN";
    private static final String SORT = "SORT";
    private static final String GROUP = "GROUP BY";
    private static final String JOIN = "JOIN";
    private static final String FILTER = "FILTER";
    private static final String PARTITION = "PARTITION";
    /** What a step that reads a table begins with; every other takes its rows from the ones under it. */
    public static final String SCAN = "SCAN";
    private static final String RESULT = "result";

    private QueryPlan() {
    }

    /**
     * The plan of a query that read {@code reads}.
     *
     * @param reads     what it read
     * @param onDrives  which of the tables it scanned lie on drives (a player's), not in the Mainframe's memory
     * @param nearData  whether the engine runs a query's steps near the data
     * @param drives    how many computational drives the tables' servers hold
     * @param pim       whether the Mainframe has PIM memory
     * @param filter    the WHERE as written, for its step's name, or empty
     * @param group     the GROUP BY as written, or empty
     * @param pruned    the partitions a partitioned catalogue's scan was cut to, or null
     */
    public static Plan of(final QueryReads reads, final Predicate<QueryReads.Scan> onDrives, final boolean nearData,
                          final int drives, final boolean pim, final String filter, final String group,
                          @Nullable final Pruned pruned) {
        final List<QueryReads.Scan> scans = reads.scans();
        final QueryReads.Scan first = scans.isEmpty() ? null : scans.getFirst();
        final boolean firstOnDrive = first != null && onDrives.test(first);
        final boolean pushed = nearData && drives > 0 && scans.size() == 1 && firstOnDrive;
        final Where memory = pim ? Where.PIM : Where.MEMORY;
        final String object = first == null ? "" : first.table();
        final List<Step> steps = new ArrayList<>();
        steps.add(new Step(RETURN, "", reads.answered(), Where.SERVER));
        if (reads.sorted() >= 0) {
            steps.add(new Step(SORT, RESULT, reads.sorted(), memory));
        }
        if (reads.grouped() >= 0) {
            steps.add(new Step(group.isEmpty() ? GROUP : GROUP + " " + group, object, reads.grouped(),
                    pushed ? Where.DRIVE : memory));
        }
        if (reads.joined() >= 0) {
            steps.add(new Step(JOIN, joinedNames(scans), reads.joined(), memory));
        }
        if (reads.filtered() >= 0) {
            steps.add(new Step(filter.isEmpty() ? FILTER : FILTER + " " + filter, object, reads.filtered(),
                    pushed ? Where.DRIVE : firstOnDrive ? Where.SERVER : memory));
        }
        if (pruned != null) {
            steps.add(new Step(PARTITION, PARTITIONS.with(1, pruned.partitions()).english(), pruned.rows(), memory));
        }
        long crossing = 0L;
        for (int i = scans.size() - 1; i >= 0; i--) {
            final QueryReads.Scan scan = scans.get(i);
            final boolean drive = onDrives.test(scan);
            final long rows = pruned != null && i == 0 ? pruned.rows() : scan.rows();
            steps.add(new Step(SCAN, scan.table(), rows, drive ? (pushed ? Where.DRIVE : Where.SERVER) : memory));
            if (drive && !pushed) {
                crossing += rows;
            }
        }
        if (pushed) {
            crossing = reads.grouped() >= 0 ? reads.grouped() : reads.filtered() >= 0 ? reads.filtered()
                    : first.rows();
        }
        int onDrive = 0;
        for (final Step step : steps) {
            if (step.where() == Where.DRIVE) {
                onDrive++;
            }
        }
        final Text summary = pushed ? SMART_SCAN.with(reads.scannedRows(), drives, crossing)
                : crossing > 0 ? CROSSED.with(crossing) : IN_MEMORY_ONLY.text();
        return new Plan(List.copyOf(steps), crossing, onDrive, pushed, summary);
    }

    private static String joinedNames(final List<QueryReads.Scan> scans) {
        final List<String> names = new ArrayList<>();
        for (final QueryReads.Scan scan : scans) {
            names.add(scan.table());
        }
        return String.join(", ", names);
    }

    /** Where a step ran. */
    public enum Where implements IStableName {
        /** On a computational drive, beside the rows. */
        DRIVE("drive", ON_DRIVE),
        /** In the Mainframe's memory. */
        MEMORY("memory", IN_MEMORY),
        /** In the Mainframe's PIM memory, in the modules themselves. */
        PIM("pim", IN_PIM),
        /** On the server running the engine, after crossing the cable. */
        SERVER("server", ON_SERVER);

        private final String name;
        private final TextKey said;

        Where(final String name, final TextKey said) {
            this.name = name;
            this.said = said;
        }

        @Override
        public String serializedName() {
            return name;
        }

        /** Where it ran, as the plan's last column says it. */
        public Text said() {
            return said.text();
        }

        /**
         * Where a step ran, from what the plan's last column says; null for anything else. It is told by which word it
         * is, so it is the same whatever language the reader has it in.
         */
        @Nullable
        public static Where of(final Text cell) {
            for (final Where where : values()) {
                if (cell instanceof Text.Translated word && word.key().key().equals(where.said.key())) {
                    return where;
                }
            }
            return null;
        }
    }

    /**
     * One step of a plan.
     *
     * @param step   what it did, as the engine names it
     * @param object what it did it to
     * @param rows   how many rows came out of it
     * @param where  where it ran
     */
    public record Step(String step, String object, long rows, Where where) {
    }

    /**
     * The partitions a partitioned catalogue's scan was cut to.
     *
     * @param partitions how many there are
     * @param rows       how many rows the one read holds
     */
    public record Pruned(int partitions, long rows) {
    }

    /**
     * A plan: its steps root first, the rows that crossed the cable, how many steps ran on the drives, whether its
     * filtering ran there, and the line said under it.
     */
    public record Plan(List<Step> steps, long crossed, int onDrive, boolean smartScan, Text summary) {

        /** The plan's line in a status bar. */
        public Text status() {
            return STATUS.with(steps.size(), onDrive);
        }
    }
}
