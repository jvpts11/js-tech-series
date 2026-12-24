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
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.jetbrains.annotations.Nullable;

/**
 * A model, a file on the network's disks (computers/docs/design/ai.md): its architecture, its parameters and its
 * context window, fixed when it is made; the name and the icon the player gives it, the file keeping its own name; what
 * it knows, each item with what it learned it for (to generate it, to forecast its stock, to cost a database's plans),
 * its accuracy and the samples it learned from; the synthetic share of all it learned, which passes on to the
 * generation trained from what it makes, and whether that share made it collapse; the datasets it learned and how much
 * of each, so a sample is learned once; the generation it was trained from; and, while it is being made, how much of
 * its weights is written. It weighs its parameters times two bytes from the moment it is made, trained or not.
 *
 * <p>Pure: no part of the game.
 *
 * @param id               what the model is, whatever its file is called
 * @param name             the name the player gave it
 * @param icon             its icon: {@code item:<id>} or {@code symbol:<name>}
 * @param tile             the colour of the tile its icon sits on
 * @param architecture     what it is built on
 * @param parameters       how many parameters it has
 * @param window           its context window, in tokens
 * @param known            what it knows
 * @param learnedSamples   every sample it learned from
 * @param learnedSynthetic how many of them were synthetic
 * @param parent           the file of the generation it was trained from, or empty
 * @param writtenPermille  how much of its weights is written, a thousand once it is made
 * @param seen             the datasets it learned, each with how much of it
 * @param language         the language model it is, by the id another mod declared it under, or empty for a model
 *                         trained on the network: one that speaks comes trained, learns no dataset and makes no item
 */
public record ModelFile(UUID id, String name, String icon, String tile, Architecture architecture, long parameters,
                        long window, List<Known> known, long learnedSamples, long learnedSynthetic, String parent,
                        int writtenPermille, List<Seen> seen, String language) {

    /** The extension a model is written with. */
    public static final String EXTENSION = "mdl";
    /** A model's weights, written whole. */
    public static final int WRITTEN = 1_000;
    /* The first line of every model, which tells one from any other text. */
    private static final String HEADER = "-- J's Computers model";

    public ModelFile {
        if (parameters < 1L || window < 0L || learnedSamples < 0L || learnedSynthetic < 0L
                || learnedSynthetic > learnedSamples) {
            throw new IllegalArgumentException("a model has parameters, a window and what it learned");
        }
        // Each is a line of the file: a name with a line of its own in it could write down what the model knows.
        name = oneLine(name);
        icon = oneLine(icon);
        tile = oneLine(tile);
        parent = oneLine(parent);
        known = List.copyOf(known);
        seen = List.copyOf(seen);
        writtenPermille = Math.max(0, Math.min(WRITTEN, writtenPermille));
        language = language == null ? "" : language;
    }

    /** A model of the network's own, which learns and generates items and is no language model. */
    public ModelFile(final UUID id, final String name, final String icon, final String tile,
                     final Architecture architecture, final long parameters, final long window,
                     final List<Known> known, final long learnedSamples, final long learnedSynthetic,
                     final String parent, final int writtenPermille, final List<Seen> seen) {
        this(id, name, icon, tile, architecture, parameters, window, known, learnedSamples, learnedSynthetic, parent,
                writtenPermille, seen, "");
    }

    /** The language model {@code language}, made and whole, with a context window of {@code window} tokens. */
    public static ModelFile speaking(final UUID id, final String name, final String icon, final String tile,
                                     final long parameters, final long window, final String language) {
        return new ModelFile(id, name, icon, tile, Architecture.TRANSFORMER, parameters, Math.max(1L, window),
                List.of(), 0L, 0L, "", WRITTEN, List.of(), language);
    }

    /** A new, untrained model whose weights are still to be written. */
    public static ModelFile create(final UUID id, final String name, final String icon, final String tile,
                                   final Architecture architecture, final long parameters, final long window) {
        return new ModelFile(id, name, icon, tile, architecture, Math.max(1L, parameters),
                ContextWindow.clamp(architecture, window), List.of(), 0L, 0L, "", 0, List.of());
    }

    /** What it weighs on its disk. */
    public long bytes() {
        return WeightWriting.bytes(parameters);
    }

    /** Whether its weights are all written, so it can be trained and loaded. */
    public boolean made() {
        return writtenPermille >= WRITTEN;
    }

    public boolean trained() {
        return !known.isEmpty();
    }

    /**
     * The synthetic share of the samples it learned to generate from, in basis points. What it learned for anything
     * else, a stock to forecast or plans to cost, says nothing of making items: it neither adds to it nor dilutes it.
     */
    public int syntheticBp() {
        return SyntheticCeiling.shareBp(learnedSynthetic, generatingSamples(known));
    }

    /** Whether it learned from too many synthetic samples and collapsed. */
    public boolean collapsed() {
        return trained() && SyntheticCeiling.collapsed(syntheticBp());
    }

    /** Its accuracy at {@code use} on {@code item}, in basis points, or 0 when it did not learn it for that. */
    public int accuracyBp(final String item, final Use use) {
        for (final Known k : known) {
            if (k.item().equals(item) && k.use() == use) {
                return k.accuracyBp();
            }
        }
        return 0;
    }

    /** Whether it learned {@code item} for anything: to generate it, to forecast its stock or to cost its plans. */
    public boolean knows(final String item) {
        for (final Known k : known) {
            if (k.item().equals(item)) {
                return true;
            }
        }
        return false;
    }

    /** Whether it learned to generate {@code item}, from samples of it; a stock series teaches no making. */
    public boolean generates(final String item) {
        return learned(item, Use.GENERATES);
    }

    /** Whether it learned {@code item}'s stock, to forecast it. */
    public boolean forecasts(final String item) {
        return learned(item, Use.FORECASTS);
    }

    /** Whether it learned the timed plans of {@code database}, to cost them. */
    public boolean costs(final String database) {
        return learned(database, Use.COSTS);
    }

    /** What of {@code dataset} it has not learned yet: all of a dataset it never saw, the growth of one it did. */
    public long unseen(final DatasetFile dataset) {
        return Math.max(0L, dataset.learnable() - seenOf(dataset.id()).samples());
    }

    /** The same model with {@code permille} of its weights written. */
    public ModelFile writing(final int permille) {
        return new ModelFile(id, name, icon, tile, architecture, parameters, window, known, learnedSamples,
                learnedSynthetic, parent, permille, seen, language);
    }

    /** The same model with a context window of {@code tokens}, as a machine with no memory for all of it loads one. */
    public ModelFile windowed(final long tokens) {
        return new ModelFile(id, name, icon, tile, architecture, parameters, tokens, known, learnedSamples,
                learnedSynthetic, parent, writtenPermille, seen, language);
    }

    /** Whether it is a language model, which comes trained and makes no item. */
    public boolean speaks() {
        return !language.isEmpty();
    }

    /** The same model named {@code newName}, its icon {@code newIcon} on tile {@code newTile}; its file unchanged. */
    public ModelFile renamed(final String newName, final String newIcon, final String newTile) {
        return new ModelFile(id, newName, newIcon, newTile, architecture, parameters, window, known, learnedSamples,
                learnedSynthetic, parent, writtenPermille, seen, language);
    }

    /**
     * The model after a training on {@code dataset}, the next generation, trained from file {@code fromFile}: it learns
     * what of the dataset it had not learned yet, for what the dataset teaches; its synthetic share joins what it
     * learned before; and every item's accuracy is worked out again, since the capacity is shared among all it knows.
     * A dataset it learned whole teaches it nothing more.
     */
    public ModelFile trainedOn(final DatasetFile dataset, final String fromFile) {
        final Seen before = seenOf(dataset.id());
        final long learned = unseen(dataset);
        if (learned <= 0L) {
            return this;
        }
        final long newSynthetic = Math.min(learned, Math.max(0L, dataset.synthetic() - before.synthetic()));
        final long samples = sat(learnedSamples, learned);
        final long synthetic = Math.min(samples, sat(learnedSynthetic, newSynthetic));
        final Use use = Use.of(dataset.kind());
        final List<Known> next = new ArrayList<>();
        boolean found = false;
        for (final Known k : known) {
            if (k.item().equals(dataset.item()) && k.use() == use) {
                next.add(new Known(k.item(), 0, sat(k.samples(), learned), use));
                found = true;
            } else {
                next.add(k);
            }
        }
        if (!found) {
            next.add(new Known(dataset.item(), 0, learned, use));
        }
        final int share = SyntheticCeiling.shareBp(synthetic, generatingSamples(next));
        final List<Known> scored = new ArrayList<>();
        for (final Known k : next) {
            scored.add(new Known(k.item(), ModelCapacity.accuracyBp(architecture, parameters, next.size(), k.samples(),
                    share), k.samples(), k.use()));
        }
        final List<Seen> nowSeen = new ArrayList<>();
        for (final Seen each : seen) {
            if (!each.dataset().equals(dataset.id())) {
                nowSeen.add(each);
            }
        }
        nowSeen.add(new Seen(dataset.id(), dataset.learnable(), Math.max(before.synthetic(), dataset.synthetic())));
        return new ModelFile(id, name, icon, tile, architecture, parameters, window, scored, samples, synthetic,
                fromFile, writtenPermille, nowSeen);
    }

    /** The file's text. */
    public String write() {
        final StringBuilder out = new StringBuilder(HEADER).append("\nid=").append(id).append("\nname=").append(name)
                .append("\nicon=").append(icon).append("\ntile=").append(tile).append("\narchitecture=")
                .append(architecture.serializedName()).append("\nparameters=").append(parameters).append("\nwindow=")
                .append(window).append("\nlearned=").append(learnedSamples).append("\nsynthetic=")
                .append(learnedSynthetic).append("\nparent=").append(parent).append("\nwritten=")
                .append(writtenPermille).append('\n');
        if (speaks()) {
            out.append("language=").append(language).append('\n');
        }
        for (final Known k : known) {
            out.append("knows=").append(k.item()).append(',').append(k.accuracyBp()).append(',').append(k.samples())
                    .append(',').append(k.use().serializedName()).append('\n');
        }
        for (final Seen each : seen) {
            out.append("seen=").append(each.dataset()).append(',').append(each.samples()).append(',')
                    .append(each.synthetic()).append('\n');
        }
        return out.toString();
    }

    /** A model read back from its text; null for any other text. */
    @Nullable
    public static ModelFile read(@Nullable final String content) {
        if (content == null || !content.startsWith(HEADER)) {
            return null;
        }
        final Fields f = new Fields();
        try {
            for (final String line : content.split("\n")) {
                final int equals = line.indexOf('=');
                if (equals >= 0) {
                    f.take(line.substring(0, equals).trim(), line.substring(equals + 1).trim());
                }
            }
            if (f.id == null || f.architecture == null) {
                return null;
            }
            return new ModelFile(f.id, f.name, f.icon, f.tile, f.architecture, Math.max(1L, f.parameters), f.window,
                    f.known, f.learned, Math.min(f.learned, f.synthetic), f.parent, f.written, f.seen, f.language);
        } catch (final IllegalArgumentException unreadable) {
            return null;
        }
    }

    /* Whether it learned {@code item} for {@code use}. */
    private boolean learned(final String item, final Use use) {
        for (final Known k : known) {
            if (k.item().equals(item) && k.use() == use) {
                return true;
            }
        }
        return false;
    }

    /* The samples of {@code known} that taught to make an item, which the synthetic share is a share of. */
    private static long generatingSamples(final List<Known> known) {
        long samples = 0L;
        for (final Known k : known) {
            if (k.use() == Use.GENERATES) {
                samples = sat(samples, k.samples());
            }
        }
        return samples;
    }

    /* How much of the dataset {@code dataset} it learned; nothing of one it never saw. */
    private Seen seenOf(final UUID dataset) {
        for (final Seen each : seen) {
            if (each.dataset().equals(dataset)) {
                return each;
            }
        }
        return new Seen(dataset, 0L, 0L);
    }

    private static long sat(final long a, final long b) {
        return a > Long.MAX_VALUE - b ? Long.MAX_VALUE : a + b;
    }

    private static String oneLine(@Nullable final String text) {
        return text == null ? "" : text.replace('\n', ' ').replace('\r', ' ');
    }

    /**
     * What a model learned an item for, which the kind of dataset it learned from decides: samples of an item teach it
     * to make the item, a stock series to forecast it, timed plans to cost a database's, an add-on's dataset its own.
     */
    public enum Use implements IStableName {
        GENERATES("generates"),
        FORECASTS("forecasts"),
        COSTS("costs"),
        CUSTOM("custom");

        private final String name;

        private static final StableNames<Use> NAMES = StableNames.of(Use.class);

        Use(final String name) {
            this.name = name;
        }

        /** What a dataset of {@code kind} teaches. */
        public static Use of(final DatasetFile.Kind kind) {
            return switch (kind) {
                case ITEMS -> GENERATES;
                case STOCK -> FORECASTS;
                case PLANS -> COSTS;
                case CUSTOM -> CUSTOM;
            };
        }

        @Override
        public String serializedName() {
            return name;
        }
    }

    /**
     * An item a model knows.
     *
     * @param item       the item, or the database whose plans it learned
     * @param accuracyBp how often it comes out right, in basis points
     * @param samples    how many samples of it the model learned from
     * @param use        what it learned the item for
     */
    public record Known(String item, int accuracyBp, long samples, Use use) {
    }

    /**
     * A dataset a model learned.
     *
     * @param dataset   the dataset's id
     * @param samples   how much of it the model learned
     * @param synthetic how many of those were synthetic
     */
    public record Seen(UUID dataset, long samples, long synthetic) {
    }

    /* The fields of a model's text as they are read, line by line. */
    private static final class Fields {
        private final List<Known> known = new ArrayList<>();
        private final List<Seen> seen = new ArrayList<>();
        private UUID id;
        private String name = "";
        private String icon = "";
        private String tile = "";
        private Architecture architecture;
        private long parameters = 1L;
        private long window;
        private long learned;
        private long synthetic;
        private String parent = "";
        private int written = WRITTEN;
        private String language = "";

        private void take(final String key, final String value) {
            switch (key) {
                case "id" -> id = UUID.fromString(value);
                case "name" -> name = value;
                case "icon" -> icon = value;
                case "tile" -> tile = value;
                case "architecture" -> architecture = Architecture.named(value);
                case "parameters" -> parameters = Long.parseLong(value);
                case "window" -> window = Math.max(0L, Long.parseLong(value));
                case "learned" -> learned = Math.max(0L, Long.parseLong(value));
                case "synthetic" -> synthetic = Math.max(0L, Long.parseLong(value));
                case "parent" -> parent = value;
                case "written" -> written = Integer.parseInt(value);
                case "language" -> language = value;
                case "knows" -> {
                    // A model written before knowledge had its use learned only to make what it knows.
                    final String[] parts = value.split(",");
                    if (parts.length == 3 || parts.length == 4) {
                        known.add(new Known(parts[0], Integer.parseInt(parts[1]), Long.parseLong(parts[2]),
                                parts.length == 4 ? Use.NAMES.byName(parts[3], Use.GENERATES) : Use.GENERATES));
                    }
                }
                case "seen" -> {
                    final String[] parts = value.split(",");
                    if (parts.length == 3) {
                        seen.add(new Seen(UUID.fromString(parts[0]), Math.max(0L, Long.parseLong(parts[1])),
                                Math.max(0L, Long.parseLong(parts[2]))));
                    }
                }
                default -> {
                    // A line it does not know is left as it is.
                }
            }
        }
    }
}
