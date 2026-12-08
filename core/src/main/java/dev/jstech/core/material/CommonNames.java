/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.material;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import org.jetbrains.annotations.ApiStatus;

/**
 * The names a material's common tags go by: its own, and the spellings other mods file the same thing under, so their
 * recipes and the Core's meet (aluminium is {@code c:ingots/aluminum} to most mods, fluorspar {@code c:ores/fluorite}).
 * A thing of the material is filed under each name, in every form's tag.
 */
@ApiStatus.Internal
public final class CommonNames {

    private static final Map<Material, List<String>> ALSO = new ConcurrentHashMap<>();

    private CommonNames() {
    }

    /** Files {@code material}'s things under {@code names} too, beside its own name. */
    @ApiStatus.Internal
    public static void also(final Material material, final String... names) {
        Objects.requireNonNull(material, "material");
        ALSO.merge(material, List.of(names), (old, more) -> {
            final List<String> all = new ArrayList<>(old);
            more.stream().filter(name -> !all.contains(name)).forEach(all::add);
            return List.copyOf(all);
        });
    }

    /** Every name {@code material}'s common tags go by, its own first. */
    @ApiStatus.Internal
    public static List<String> of(final Material material) {
        final List<String> names = new ArrayList<>();
        names.add(material.id().getPath());
        ALSO.getOrDefault(material, List.of()).stream().filter(name -> !names.contains(name)).forEach(names::add);
        return List.copyOf(names);
    }
}
