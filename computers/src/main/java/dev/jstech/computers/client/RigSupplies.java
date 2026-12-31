/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.registry.OwnHardware;
import dev.jstech.core.client.model.kit.KitModels;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * The supplies as they stand on a Mining Computer's deck, their front with their fan, their watts and their grade
 * turned to the player: {@code geo/rig/supply_<item>.geo.json}, and {@code supply_<item>_slim} on the Transition's
 * narrow frame.
 */
final class RigSupplies {

    private static final String SLIM = "_slim";
    /* The files of each supply, by its item, until the models are read again; none for a supply with no such model. */
    private static final Map<ResourceLocation, Files> WIDE_FILES = new HashMap<>();
    private static final Map<ResourceLocation, Files> SLIM_FILES = new HashMap<>();
    private static long readAt = Long.MIN_VALUE;

    private RigSupplies() {
    }

    /** The supply {@code item} as it stands on a rig's deck, or null for one with no model for it. */
    static PartModels.@Nullable Part of(final ResourceLocation item, final boolean slim) {
        if (readAt != KitModels.reloadedAt()) {
            WIDE_FILES.clear();
            SLIM_FILES.clear();
            readAt = KitModels.reloadedAt();
        }
        final Files files = (slim ? SLIM_FILES : WIDE_FILES).computeIfAbsent(item, id -> Files.of(id, slim));
        return files.there() ? PartModels.from(files.geo(), files.texture()) : null;
    }

    /** Where a supply's model and texture are, and whether they are there at all. */
    private record Files(ResourceLocation geo, ResourceLocation texture, boolean there) {

        static Files of(final ResourceLocation item, final boolean slim) {
            final ResourceLocation drawn = OwnHardware.modelOf(item);
            final String name = "rig/supply_" + drawn.getPath() + (slim ? SLIM : "");
            final ResourceLocation geo = drawn.withPath("geo/" + name + ".geo.json");
            return new Files(geo, drawn.withPath("textures/model/" + name + ".png"),
                    Minecraft.getInstance().getResourceManager().getResource(geo).isPresent());
        }
    }
}
