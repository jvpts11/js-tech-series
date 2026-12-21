/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.neural;

import dev.jstech.computers.api.ai.IDatasetType;
import dev.jstech.computers.api.ai.IModelType;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.core.util.DeclarationError;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;

/**
 * The dataset and model types add-ons registered (computers/docs/design/ai.md), declared once while the game loads and
 * closed after, as every registry of J's Computers' API is.
 */
public final class AiTypes {

    private static final Map<ResourceLocation, IDatasetType> DATASETS = new LinkedHashMap<>();
    private static final Map<ResourceLocation, IModelType> MODELS = new LinkedHashMap<>();

    private AiTypes() {
    }

    /** Adds a dataset type; a second with the same id, or one after loading, is refused. */
    public static void addDataset(final IDatasetType type) {
        check(type.id(), DATASETS.containsKey(type.id()));
        DATASETS.put(type.id(), type);
    }

    /** Adds a model type; a second with the same id, or one after loading, is refused. */
    public static void addModel(final IModelType type) {
        check(type.id(), MODELS.containsKey(type.id()));
        MODELS.put(type.id(), type);
    }

    /** The dataset type with id {@code id}, written as text. */
    public static Optional<IDatasetType> dataset(final String id) {
        final ResourceLocation location = ResourceLocation.tryParse(id);
        return location == null ? Optional.empty() : Optional.ofNullable(DATASETS.get(location));
    }

    public static Collection<IDatasetType> datasets() {
        return Collections.unmodifiableCollection(DATASETS.values());
    }

    public static Collection<IModelType> models() {
        return Collections.unmodifiableCollection(MODELS.values());
    }

    private static void check(final ResourceLocation id, final boolean taken) {
        if (OsRegistry.isFrozen()) {
            throw DeclarationError.of(id.getNamespace(), "the AI type " + id, "is declared after the game has loaded",
                    "declare it in ComputersRegisterEvent");
        }
        if (taken) {
            throw DeclarationError.of(id.getNamespace(), "the AI type " + id, "is declared twice",
                    "give each type an id of its own");
        }
    }
}
