/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.dimension;

import dev.jstech.core.JsCore;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;
import org.jetbrains.annotations.ApiStatus;

/**
 * Tags a dimension's type carries for what may or may not reach it. A mod tags its own dimensions, a modpack may tag
 * others, and a mod that links dimensions reads the tag, so neither depends on the other.
 *
 * <pre>{@code
 * // data/jscore/tags/dimension_type/no_interdimensional_link.json, in the mod whose dimensions they are
 * {"values": ["mymod:moon", "mymod:mars"]}
 * }</pre>
 */
@ApiStatus.Experimental
public final class DimensionTags {

    /** No link between dimensions reaches a dimension of this type, nor leaves it. */
    public static final TagKey<DimensionType> NO_INTERDIMENSIONAL_LINK = TagKey.create(Registries.DIMENSION_TYPE,
            ResourceLocation.fromNamespaceAndPath(JsCore.MODID, "no_interdimensional_link"));

    private DimensionTags() {
    }

    /** Whether {@code level} is marked against links between dimensions. */
    public static boolean barsInterdimensionalLinks(final Level level) {
        return level.dimensionTypeRegistration().is(NO_INTERDIMENSIONAL_LINK);
    }
}
