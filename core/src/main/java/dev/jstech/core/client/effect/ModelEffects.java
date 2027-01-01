/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.effect;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.jstech.core.JsCore;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import org.jetbrains.annotations.ApiStatus;

/**
 * What a machine's model gives off as it works, as the file beside it says ({@code jsmodels/<model>.emitters.json}):
 * each an effect of the Core, where on the machine and which way, in blocks from the middle of its terminal's floor as
 * it stands facing north, and when, in which stage of the work and for how long; the seconds its working loop may be
 * left at; and what it gives off at moments the code tells of. Read once a model, again when the resource packs change.
 *
 * @param lines  what it gives off, each at its own time
 * @param leaves the seconds of its loop it may be left at, none for any whole one
 * @param cues   what it gives off at a moment of each name, played where the code says
 */
@ApiStatus.Experimental
public record ModelEffects(List<Line> lines, List<Double> leaves, Map<String, List<Cue>> cues) {

    /** A model that gives nothing off. */
    public static final ModelEffects NONE = new ModelEffects(List.of(), List.of(), Map.of());

    private static final Map<ResourceLocation, ModelEffects> READ = new ConcurrentHashMap<>();
    private static final String FOLDER = "jsmodels/";
    private static final String FILE = ".emitters.json";
    private static final String EFFECT = "effect";
    /* The stage of a line that says none. */
    private static final String LOOP = "working";

    public ModelEffects {
        lines = List.copyOf(lines);
        leaves = List.copyOf(leaves);
        cues = Map.copyOf(cues);
    }

    /** Hands the mod's bus what forgets what was read whenever the resource packs change. */
    @ApiStatus.Internal
    public static void listen(final IEventBus modBus) {
        modBus.addListener(RegisterClientReloadListenersEvent.class,
                event -> event.registerReloadListener((ResourceManagerReloadListener) manager -> READ.clear()));
    }

    /** What {@code model}, by its place under {@code jsmodels}, gives off; nothing when it has no such file. */
    public static ModelEffects of(final ResourceLocation model) {
        return READ.computeIfAbsent(model, ModelEffects::read);
    }

    private static ModelEffects read(final ResourceLocation model) {
        final Optional<Resource> resource = Minecraft.getInstance().getResourceManager().getResource(
                model.withPath(FOLDER + model.getPath() + FILE));
        if (resource.isEmpty()) {
            return NONE;
        }
        try (Reader reader = resource.get().openAsReader()) {
            final JsonObject file = JsonParser.parseReader(reader).getAsJsonObject();
            final List<Line> lines = new ArrayList<>();
            for (final JsonElement each : file.getAsJsonArray("emitters")) {
                lines.add(line(each.getAsJsonObject()));
            }
            final List<Double> leaves = new ArrayList<>();
            if (file.has("leaves")) {
                file.getAsJsonArray("leaves").forEach(second -> leaves.add(second.getAsDouble()));
            }
            final Map<String, List<Cue>> cues = new HashMap<>();
            if (file.has("cues")) {
                for (final Map.Entry<String, JsonElement> moment : file.getAsJsonObject("cues").entrySet()) {
                    final List<Cue> all = new ArrayList<>();
                    for (final JsonElement each : moment.getValue().getAsJsonArray()) {
                        final JsonObject cue = each.getAsJsonObject();
                        all.add(new Cue(ResourceLocation.parse(cue.get(EFFECT).getAsString()), point(cue, "way"),
                                cue.get("after").getAsDouble(), cue.get("for").getAsDouble()));
                    }
                    cues.put(moment.getKey(), List.copyOf(all));
                }
            }
            return new ModelEffects(lines, leaves, cues);
        } catch (final IOException | RuntimeException broken) {
            JsCore.LOGGER.warn("What the model {} gives off could not be read: {}", model, broken.getMessage());
            return NONE;
        }
    }

    private static Line line(final JsonObject line) {
        return new Line(ResourceLocation.parse(line.get(EFFECT).getAsString()), point(line, "at"), point(line, "way"),
                line.has("in") ? line.get("in").getAsString() : LOOP,
                line.has("from") ? line.get("from").getAsDouble() : 0,
                line.has("for") ? line.get("for").getAsDouble() : Double.MAX_VALUE,
                line.has("tint") ? line.get("tint").getAsString() : "",
                line.has("mode") ? line.get("mode").getAsString() : "");
    }

    private static Vec3 point(final JsonObject line, final String name) {
        final JsonArray at = line.getAsJsonArray(name);
        return new Vec3(at.get(0).getAsDouble(), at.get(1).getAsDouble(), at.get(2).getAsDouble());
    }

    /**
     * Something given off at its own time.
     *
     * @param effect the effect
     * @param at     where on the machine
     * @param way    which way its particles leave
     * @param stage  the stage of the work it is given off in, by its name
     * @param from   how far into the stage it begins, in seconds
     * @param lasts  how long it goes on, in seconds
     * @param tint   the channel whose colour it takes; empty for its own colours
     * @param mode   the way of working it is given off only in; empty for every one
     */
    public record Line(ResourceLocation effect, Vec3 at, Vec3 way, String stage, double from, double lasts,
                       String tint, String mode) {

        public Line {
            Objects.requireNonNull(effect, "effect");
            Objects.requireNonNull(stage, "stage");
        }

        /** Whether it is given off {@code time} seconds into the stage {@code now}. */
        public boolean plays(final String now, final double time) {
            return this.stage.equals(now) && time >= this.from && time - this.from < this.lasts;
        }
    }

    /**
     * Something given off at a moment the code tells of.
     *
     * @param effect the effect
     * @param way    which way its particles leave
     * @param after  how long after the moment it begins, in seconds
     * @param lasts  how long it goes on, in seconds
     */
    public record Cue(ResourceLocation effect, Vec3 way, double after, double lasts) {
    }
}
