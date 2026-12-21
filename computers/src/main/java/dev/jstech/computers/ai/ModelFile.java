/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.jetbrains.annotations.Nullable;

/**
 * A model, a file on the network's disks (computers/docs/design/ai.md): its architecture, its parameters and its
 * context window, fixed when it is made; the name and the icon the player gives it, the file keeping its own name; the
 * items it knows, each with its accuracy and the samples it learned from; the synthetic share of all it learned, which
 * passes on to the generation trained from what it makes, and whether that share made it collapse; the generation it
 * was trained from; and, while it is being made, how much of its weights is written. It weighs its parameters times
 * two bytes from the moment it is made, trained or not.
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
 * @param known            the items it knows
 * @param learnedSamples   every sample it learned from
 * @param learnedSynthetic how many of them were synthetic
 * @param parent           the file of the generation it was trained from, or empty
 * @param writtenPermille  how much of its weights is written, a thousand once it is made
 */
public record ModelFile(UUID id, String name, String icon, String tile, Architecture architecture, long parameters,
                        long window, List<Known> known, long learnedSamples, long learnedSynthetic, String parent,
                        int writtenPermille) {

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
        known = List.copyOf(known);
        writtenPermille = Math.max(0, Math.min(WRITTEN, writtenPermille));
    }

    /** A new, untrained model whose weights are still to be written. */
    public static ModelFile create(final UUID id, final String name, final String icon, final String tile,
                                   final Architecture architecture, final long parameters, final long window) {
        return new ModelFile(id, name, icon, tile, architecture, Math.max(1L, parameters),
                ContextWindow.clamp(architecture, window), List.of(), 0L, 0L, "", 0);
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

    /** The synthetic share of all it learned, in basis points. */
    public int syntheticBp() {
        return SyntheticCeiling.shareBp(learnedSynthetic, learnedSamples);
    }

    /** Whether it learned from too many synthetic samples and collapsed. */
    public boolean collapsed() {
        return trained() && SyntheticCeiling.collapsed(syntheticBp());
    }

    /** Its accuracy on {@code item}, in basis points, or 0 for an item it does not know. */
    public int accuracyBp(final String item) {
        for (final Known k : known) {
            if (k.item().equals(item)) {
                return k.accuracyBp();
            }
        }
        return 0;
    }

    /** Whether it learned {@code item}: to generate it, or, on a forecasting model, to forecast its stock. */
    public boolean knows(final String item) {
        for (final Known k : known) {
            if (k.item().equals(item)) {
                return true;
            }
        }
        return false;
    }

    /** The same model with {@code permille} of its weights written. */
    public ModelFile writing(final int permille) {
        return new ModelFile(id, name, icon, tile, architecture, parameters, window, known, learnedSamples,
                learnedSynthetic, parent, permille);
    }

    /** The same model named {@code newName}, its icon {@code newIcon} on tile {@code newTile}; its file unchanged. */
    public ModelFile renamed(final String newName, final String newIcon, final String newTile) {
        return new ModelFile(id, newName, newIcon, newTile, architecture, parameters, window, known, learnedSamples,
                learnedSynthetic, parent, writtenPermille);
    }

    /**
     * The model after a training on {@code dataset}, the next generation, trained from file {@code fromFile}: it
     * learns the dataset's item, its synthetic share joins what it learned before, and every item's accuracy is worked
     * out again, since the capacity is shared among all it knows.
     */
    public ModelFile trainedOn(final DatasetFile dataset, final String fromFile) {
        final long learned = dataset.learnable();
        final long samples = sat(learnedSamples, learned);
        final long synthetic = Math.min(samples, sat(learnedSynthetic, dataset.synthetic()));
        final List<Known> next = new ArrayList<>();
        boolean found = false;
        for (final Known k : known) {
            if (k.item().equals(dataset.item())) {
                next.add(new Known(k.item(), 0, sat(k.samples(), learned)));
                found = true;
            } else {
                next.add(k);
            }
        }
        if (!found) {
            next.add(new Known(dataset.item(), 0, learned));
        }
        final int share = SyntheticCeiling.shareBp(synthetic, samples);
        final List<Known> scored = new ArrayList<>();
        for (final Known k : next) {
            scored.add(new Known(k.item(), ModelCapacity.accuracyBp(architecture, parameters, next.size(), k.samples(),
                    share), k.samples()));
        }
        return new ModelFile(id, name, icon, tile, architecture, parameters, window, scored, samples, synthetic,
                fromFile, writtenPermille);
    }

    /** The file's text. */
    public String write() {
        final StringBuilder out = new StringBuilder(HEADER).append("\nid=").append(id).append("\nname=").append(name)
                .append("\nicon=").append(icon).append("\ntile=").append(tile).append("\narchitecture=")
                .append(architecture.serializedName()).append("\nparameters=").append(parameters).append("\nwindow=")
                .append(window).append("\nlearned=").append(learnedSamples).append("\nsynthetic=")
                .append(learnedSynthetic).append("\nparent=").append(parent).append("\nwritten=")
                .append(writtenPermille).append('\n');
        for (final Known k : known) {
            out.append("knows=").append(k.item()).append(',').append(k.accuracyBp()).append(',').append(k.samples())
                    .append('\n');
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
                    f.known, f.learned, Math.min(f.learned, f.synthetic), f.parent, f.written);
        } catch (final IllegalArgumentException unreadable) {
            return null;
        }
    }

    private static long sat(final long a, final long b) {
        return a > Long.MAX_VALUE - b ? Long.MAX_VALUE : a + b;
    }

    /**
     * An item a model knows.
     *
     * @param item       the item
     * @param accuracyBp how often it comes out right, in basis points
     * @param samples    how many samples of it the model learned from
     */
    public record Known(String item, int accuracyBp, long samples) {
    }

    /* The fields of a model's text as they are read, line by line. */
    private static final class Fields {
        private final List<Known> known = new ArrayList<>();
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
                case "knows" -> {
                    final String[] parts = value.split(",");
                    if (parts.length == 3) {
                        known.add(new Known(parts[0], Integer.parseInt(parts[1]), Long.parseLong(parts[2])));
                    }
                }
                default -> {
                    // A line it does not know is left as it is.
                }
            }
        }
    }
}
