/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

import dev.jstech.core.id.IStableName;
import dev.jstech.core.id.StableNames;
import dev.jstech.core.util.Sizes;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.jetbrains.annotations.Nullable;

/**
 * A dataset, a file on the network's disks (computers/docs/design/ai.md): the samples a SAMPLE read of an item, and how
 * many of them were synthetic, made by models, so a training knows what it learns from; or an item's stock, one
 * reading a day from the logs, which a forecasting model learns. The file grows with what it holds: each sample weighs
 * {@link #BYTES_PER_SAMPLE}, each day's reading {@link #BYTES_PER_READING}.
 *
 * <p>Pure: no part of the game.
 *
 * @param kind      what it holds
 * @param item      the item it is of
 * @param samples   how many samples it holds (none for a stock series)
 * @param synthetic how many of them were synthetic
 * @param source    where it was read: a server's name, or empty for every server
 * @param series    the stock, one reading a day, for a stock series
 * @param id        the dataset's own identity, kept as the file grows, so a model learns each sample of it once
 */
public record DatasetFile(Kind kind, String item, long samples, long synthetic, String source, List<Long> series,
                          UUID id) {

    /** What each sample weighs in the file. */
    public static final long BYTES_PER_SAMPLE = 4_096L;
    /** What each day's reading weighs. */
    public static final long BYTES_PER_READING = 16L;
    /** The extension a dataset is written with. */
    public static final String EXTENSION = "ds";
    /* The first line of every dataset, which tells one from any other text. */
    private static final String HEADER = "-- J's Computers dataset";

    public DatasetFile {
        if (samples < 0L || synthetic < 0L || synthetic > samples || id == null) {
            throw new IllegalArgumentException("a dataset holds samples, synthetic ones among them, and has an id");
        }
        series = List.copyOf(series);
    }

    /** A new dataset of {@code samples} samples of {@code item}, {@code synthetic} of them made by models. */
    public static DatasetFile ofItems(final String item, final long samples, final long synthetic,
                                      final String source) {
        return new DatasetFile(Kind.ITEMS, item, samples, synthetic, source, List.of(), UUID.randomUUID());
    }

    /** A new stock series of {@code item}, one reading a day. */
    public static DatasetFile ofStock(final String item, final List<Long> series) {
        return new DatasetFile(Kind.STOCK, item, 0L, 0L, "", series, UUID.randomUUID());
    }

    /** {@code plans} timed plans of database {@code database}, which a model learns to cost. */
    public static DatasetFile ofPlans(final String database, final long plans) {
        return new DatasetFile(Kind.PLANS, database, plans, 0L, "", List.of(), UUID.randomUUID());
    }

    /** {@code samples} samples of {@code label}, of the dataset type an add-on registered as {@code type}. */
    public static DatasetFile ofCustom(final String type, final String label, final long samples) {
        return new DatasetFile(Kind.CUSTOM, label, samples, 0L, type, List.of(), UUID.randomUUID());
    }

    /**
     * The same data under {@code earlier}'s identity: what a dataset that grows, or is read again into the same file,
     * becomes, so the samples a model already learned from it stay learned once.
     */
    public DatasetFile asGrowthOf(final DatasetFile earlier) {
        return new DatasetFile(kind, item, samples, synthetic, source, series, earlier.id());
    }

    /**
     * What a model learns from it: its samples, or a stock series' readings. A series that never saw one of its item
     * says nothing of how its stock goes, and teaches nothing.
     */
    public long learnable() {
        if (kind != Kind.STOCK) {
            return samples;
        }
        for (final long reading : series) {
            if (reading > 0L) {
                return series.size();
            }
        }
        return 0L;
    }

    /** Its synthetic share, in basis points. */
    public int syntheticBp() {
        return SyntheticCeiling.shareBp(synthetic, samples);
    }

    /** What it weighs on its disk. */
    public long bytes() {
        return kind == Kind.STOCK ? series.size() * BYTES_PER_READING : Sizes.times(samples, BYTES_PER_SAMPLE);
    }

    /** The file's text. */
    public String write() {
        final StringBuilder out = new StringBuilder(HEADER).append("\nid=").append(id).append("\nkind=")
                .append(kind.serializedName()).append("\nitem=").append(item).append("\nsamples=").append(samples)
                .append("\nsynthetic=").append(synthetic).append("\nsource=").append(source).append('\n');
        if (!series.isEmpty()) {
            out.append("series=");
            for (int i = 0; i < series.size(); i++) {
                out.append(i == 0 ? "" : ",").append(series.get(i));
            }
            out.append('\n');
        }
        return out.toString();
    }

    /** A dataset read back from its text; null for any other text. */
    @Nullable
    public static DatasetFile read(@Nullable final String content) {
        if (content == null || !content.startsWith(HEADER)) {
            return null;
        }
        Kind kind = Kind.ITEMS;
        String item = "";
        long samples = 0L;
        long synthetic = 0L;
        String source = "";
        UUID id = null;
        final List<Long> series = new ArrayList<>();
        try {
            for (final String line : content.split("\n")) {
                final int equals = line.indexOf('=');
                if (equals < 0) {
                    continue;
                }
                final String value = line.substring(equals + 1).trim();
                switch (line.substring(0, equals).trim()) {
                    case "id" -> id = UUID.fromString(value);
                    case "kind" -> kind = Kind.NAMES.byName(value, Kind.ITEMS);
                    case "item" -> item = value;
                    case "samples" -> samples = Math.max(0L, Long.parseLong(value));
                    case "synthetic" -> synthetic = Math.max(0L, Long.parseLong(value));
                    case "source" -> source = value;
                    case "series" -> {
                        for (final String reading : value.split(",")) {
                            if (!reading.isBlank()) {
                                series.add(Long.parseLong(reading.trim()));
                            }
                        }
                    }
                    default -> {
                        // A line it does not know is left as it is.
                    }
                }
            }
        } catch (final IllegalArgumentException unreadable) {
            return null;
        }
        if (item.isEmpty()) {
            return null;
        }
        // A file written before datasets had ids takes one from what it is, the same every time it is read.
        final UUID identity = id != null ? id : UUID.nameUUIDFromBytes((kind.serializedName() + "|" + item + "|"
                + source).getBytes(StandardCharsets.UTF_8));
        return new DatasetFile(kind, item, samples, Math.min(samples, synthetic), source, series, identity);
    }

    /** What a dataset holds. */
    public enum Kind implements IStableName {
        /** Samples of an item, read from storage. */
        ITEMS("items"),
        /** An item's stock, one reading a day, from the logs. */
        STOCK("stock"),
        /** A database's plans and how long each took, from NextgreIQL's log; {@code item} names the database. */
        PLANS("plans"),
        /**
         * A dataset of a kind an add-on registered through the API: {@code source} names its type and {@code item}
         * what it is of (a robot's behaviour, say), and the type says what each sample costs to learn.
         */
        CUSTOM("custom");

        private final String name;

        private static final StableNames<Kind> NAMES = StableNames.of(Kind.class);

        Kind(final String name) {
            this.name = name;
        }

        @Override
        public String serializedName() {
            return name;
        }
    }
}
