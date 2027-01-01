/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.machine;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.jstech.core.model.ItemPiece;
import dev.jstech.core.model.WorkStages;
import dev.jstech.core.model.WorkStages.Stage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.jetbrains.annotations.ApiStatus;

/**
 * What moves of a machine's face, over the still picture its {@link FacePicture} stands on: layers laid one over the
 * other, each on each frame of each stage of the work a piece of the sheet of them somewhere, or none; in the colour
 * of what the work takes or makes, when a layer names the channel it is painted by; only in one way of working, when
 * it names it; its light added to what is under it, for a glow. A layer may instead say where the very items of the
 * work are, whole or in pieces. Read from the same file as the face, by the player's game alone. Pure.
 *
 * @param fps    how many frames it shows a second
 * @param stages how long each stage is, the same as of the machine's model
 * @param cells  the pieces of the sheet
 * @param layers the layers, the lowest first
 * @param lays   the rows of items the layers of items show, each layer's frame one of them
 * @param job    whether its stages are one job from end to end, a computer put together, rather than a loop
 */
@ApiStatus.Experimental
public record FaceLayers(int fps, WorkStages.Lengths stages, List<Cell> cells, List<Layer> layers,
                         List<List<ItemAt>> lays, boolean job) {

    /* So a time that lands on a frame is that frame, whatever the sum it came from lost. */
    private static final double HAIR = 1.0e-6;
    private static final int COORDINATE = 16;
    private static final int COORDINATE_MASK = 0xFFFF;
    private static final long NONE = -1L;

    public FaceLayers {
        if (fps < 1) {
            throw new IllegalArgumentException("a face shows some frames a second: " + fps);
        }
        cells = List.copyOf(cells);
        layers = List.copyOf(layers);
        lays = lays.stream().map(List::copyOf).toList();
    }

    /** What the file {@code file} of a face says moves on it. */
    public static FaceLayers of(final JsonElement file) {
        final JsonObject face = file.getAsJsonObject();
        final JsonObject stages = face.getAsJsonObject("stages");
        final List<Cell> cells = new ArrayList<>();
        for (final JsonElement cell : face.getAsJsonArray("cells")) {
            final JsonArray at = cell.getAsJsonArray();
            cells.add(new Cell(at.get(0).getAsInt(), at.get(1).getAsInt(), at.get(2).getAsInt(),
                    at.get(3).getAsInt()));
        }
        final List<Layer> layers = new ArrayList<>();
        for (final JsonElement layer : face.getAsJsonArray("layers")) {
            layers.add(layer(layer.getAsJsonObject()));
        }
        final List<List<ItemAt>> lays = new ArrayList<>();
        if (face.has("lays")) {
            for (final JsonElement lay : face.getAsJsonArray("lays")) {
                lays.add(lay(lay.getAsJsonArray()));
            }
        }
        return new FaceLayers(face.get("fps").getAsInt(), new WorkStages.Lengths(stages.get("start").getAsDouble(),
                stages.get("working").getAsDouble(), stages.get("finish").getAsDouble(), List.of()), cells, layers,
                lays, face.has("job") && face.get("job").getAsBoolean());
    }

    /** The cell {@code layer} shows {@code time} seconds into {@code stage}, and where; none for nothing. */
    public Optional<CellAt> cellAt(final Layer layer, final Stage stage, final double time) {
        final long at = layer.at(stage, frame(time));
        return at == NONE ? Optional.empty() : Optional.of(new CellAt(this.cells.get((int) (at >>> 2 * COORDINATE)),
                (int) (at >>> COORDINATE) & COORDINATE_MASK, (int) at & COORDINATE_MASK));
    }

    /** The items a layer of them shows {@code time} seconds into {@code stage}. */
    public List<ItemAt> itemsAt(final Layer layer, final Stage stage, final double time) {
        final long at = layer.at(stage, frame(time));
        return at == NONE ? List.of() : this.lays.get((int) at);
    }

    private int frame(final double time) {
        return (int) Math.floor(time * this.fps + HAIR);
    }

    private static Layer layer(final JsonObject file) {
        final boolean items = file.has("item");
        final Map<Stage, long[]> frames = new EnumMap<>(Stage.class);
        final JsonObject stages = file.getAsJsonObject("frames");
        for (final Stage stage : Stage.values()) {
            if (stages.has(stage.serializedName())) {
                final JsonArray each = stages.getAsJsonArray(stage.serializedName());
                final long[] all = new long[each.size()];
                for (int i = 0; i < all.length; i++) {
                    all[i] = packed(each.get(i));
                }
                frames.put(stage, all);
            }
        }
        return new Layer(items, items ? file.get("item").getAsString() : said(file, "tint"), said(file, "mode"),
                file.has("light") && file.get("light").getAsBoolean(),
                file.has("once") && file.get("once").getAsBoolean(), frames);
    }

    /* What the file says under {@code name}; nothing where it is silent. */
    private static String said(final JsonObject file, final String name) {
        return file.has(name) ? file.get(name).getAsString() : "";
    }

    /* A frame of a layer as one number: none, the row of items it shows, or its cell and where it stands. */
    private static long packed(final JsonElement frame) {
        if (!frame.isJsonArray()) {
            return frame.getAsLong();
        }
        final JsonArray at = frame.getAsJsonArray();
        return at.get(0).getAsLong() << 2 * COORDINATE | at.get(1).getAsLong() << COORDINATE | at.get(2).getAsLong();
    }

    private static List<ItemAt> lay(final JsonArray file) {
        final List<ItemAt> lay = new ArrayList<>();
        for (final JsonElement each : file) {
            final JsonArray at = each.getAsJsonArray();
            lay.add(new ItemAt(at.get(0).getAsInt(), at.get(1).getAsInt(), ItemPiece.numbered(at.get(2).getAsInt())
                    .orElseThrow(() -> new IllegalArgumentException("no piece of an item is counted " + at.get(2))),
                    at.get(3).getAsInt()));
        }
        return lay;
    }

    /** A piece of the sheet: its top left and its size. */
    public record Cell(int x, int y, int w, int h) {
    }

    /** A piece of the sheet where a layer has it on the face, its top left at ({@code x}, {@code y}). */
    public record CellAt(Cell cell, int x, int y) {
    }

    /**
     * An item on the face: the middle of the whole item at ({@code x}, {@code y}), which piece of it is there, and how
     * many quarters of a turn it has made clockwise.
     */
    public record ItemAt(int x, int y, ItemPiece piece, int quarters) {
    }

    /**
     * One layer.
     *
     * @param items   whether it shows the items of its channel rather than pieces of the sheet
     * @param channel the channel whose item it shows, or whose colour it is painted; empty for its own colours
     * @param mode    the way of working it shows only in; empty for every one
     * @param light   whether it is added to what is under it
     * @param once    whether, in a job, it goes through its working frames once as the job goes, not round and round
     * @param frames  what it shows on each frame of each stage
     */
    public record Layer(boolean items, String channel, String mode, boolean light, boolean once,
                        Map<Stage, long[]> frames) {

        public Layer {
            final Map<Stage, long[]> kept = new EnumMap<>(Stage.class);
            frames.forEach((stage, all) -> kept.put(stage, all.clone()));
            frames = kept;
        }

        /* At rest a machine stands as its start begins. */
        private long at(final Stage stage, final int frame) {
            final long[] all = this.frames.get(stage == Stage.REST ? Stage.START : stage);
            return all == null || all.length == 0 ? NONE
                    : all[stage == Stage.REST ? 0 : Math.clamp(frame, 0, all.length - 1)];
        }

        @Override
        public boolean equals(final Object other) {
            return other instanceof Layer layer && this.items == layer.items && this.channel.equals(layer.channel)
                    && this.mode.equals(layer.mode) && this.light == layer.light && this.once == layer.once
                    && this.frames.keySet().equals(layer.frames.keySet())
                    && this.frames.keySet().stream().allMatch(stage -> Arrays.equals(this.frames.get(stage),
                            layer.frames.get(stage)));
        }

        @Override
        public int hashCode() {
            return this.channel.hashCode() * 31 + this.mode.hashCode();
        }
    }
}
