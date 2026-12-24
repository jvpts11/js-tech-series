/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.gui.style;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.mojang.serialization.JsonOps;
import dev.jstech.core.gui.style.StyleFile;
import dev.jstech.core.gui.style.StyleFiles;
import dev.jstech.core.log.CoreLogs;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

/**
 * Reads the styles from the resource packs as they load, {@code assets/<namespace>/jstech/styles/*.json}: a pack higher
 * in the list replaces a style of the same name, and a style it adds joins the others.
 */
public final class StyleLoader extends SimpleJsonResourceReloadListener {

    private static final Gson GSON = new GsonBuilder().create();
    private static final Logger LOGGER = CoreLogs.INTERFACE.logger();
    private static final StyleLoader INSTANCE = new StyleLoader();

    private StyleLoader() {
        super(GSON, StyleFile.FOLDER);
    }

    /** Hands the game the reader, once, from the Core's client constructor. */
    @ApiStatus.Internal
    public static void listen(final IEventBus modBus) {
        modBus.addListener(RegisterClientReloadListenersEvent.class, event -> event.registerReloadListener(INSTANCE));
    }

    @Override
    protected void apply(final Map<ResourceLocation, JsonElement> read, final ResourceManager resources,
                         final ProfilerFiller profiler) {
        final Map<ResourceLocation, StyleFile> files = new LinkedHashMap<>();
        read.forEach((id, json) -> StyleFile.CODEC.parse(JsonOps.INSTANCE, json)
                .resultOrPartial(problem -> LOGGER.warn("the style {} cannot be read: {}", id, problem))
                .ifPresent(file -> files.put(id, file)));
        Styles.load(files, own(resources));
    }

    /* The game's style as the Core itself brings it, under whatever a pack puts over it; null when it has none. */
    @Nullable
    private static StyleFile own(final ResourceManager resources) {
        final List<Resource> stack = resources.getResourceStack(StyleFiles.GAME.withPath(path -> StyleFile.FOLDER
                + "/" + path + ".json"));
        if (stack.isEmpty()) {
            return null;
        }
        try (BufferedReader reader = stack.getFirst().openAsReader()) {
            return StyleFile.CODEC.parse(JsonOps.INSTANCE, GSON.fromJson(reader, JsonElement.class)).result()
                    .orElse(null);
        } catch (final IOException | JsonParseException e) {
            LOGGER.warn("the Core's own style of the game cannot be read: {}", e.getMessage());
            return null;
        }
    }
}
