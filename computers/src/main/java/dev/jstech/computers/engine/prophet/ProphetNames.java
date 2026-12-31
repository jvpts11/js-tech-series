/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.engine.prophet;

import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.material.Material;
import dev.jstech.core.material.Materials;
import dev.jstech.core.text.GameText;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

/**
 * What a YourIQL statement's name stands for: an id, as {@code jscore:tin_ingot}; the end of an id, as
 * {@code tin_ingot}, Minecraft's first and otherwise the one mod's that has a thing of that name; or the name the game
 * shows, as {@code Tin Ingot}, in any case. When several things go by the name, as a tin ingot of the series and one
 * of Mekanism do, the one the network prefers is taken: given in order, such as what it can make and then what it
 * holds. A name still left to several is answered with their ids, for the player to write one, rather than one
 * picked for them.
 */
final class ProphetNames {

    /** The most ids an answer to a name of several things lists. */
    private static final int MOST_LISTED = 6;

    private ProphetNames() {
    }

    /**
     * The thing {@code name} stands for, or why none: {@code key} when it is one thing, {@code could} the ids when it
     * could be several, both empty when it is nothing known.
     */
    record Found(@Nullable StorageKey key, List<String> could) {

        static final Found NOTHING = new Found(null, List.of());
    }

    /** The same, with nothing preferred when several things go by the name. */
    static Found find(final String name) {
        return find(name, List.of());
    }

    static Found find(final String name, final List<Predicate<StorageKey>> preferred) {
        final String written = name.strip();
        if (written.isEmpty()) {
            return Found.NOTHING;
        }
        // An id, the end of a Minecraft id, a liquid or a material as the language's core reads them.
        final StorageKey exact = StorageKey.byName(written);
        if (exact != null) {
            return new Found(exact, List.of());
        }
        final boolean idLike = written.indexOf(':') >= 0 || written.indexOf('|') >= 0;
        final String lower = written.toLowerCase(Locale.ROOT);
        if (!idLike && ResourceLocation.isValidPath(lower)) {
            final Found ending = of(byEnding(lower), preferred);
            if (ending.key() != null || !ending.could().isEmpty()) {
                return ending;
            }
        }
        return idLike ? Found.NOTHING : of(byShownName(written), preferred);
    }

    /* Everything whose id ends in {@code path}, by its id. */
    private static Map<String, StorageKey> byEnding(final String path) {
        final Map<String, StorageKey> out = new LinkedHashMap<>();
        for (final ResourceLocation id : BuiltInRegistries.ITEM.keySet()) {
            if (id.getPath().equals(path)) {
                put(out, BuiltInRegistries.ITEM.get(id));
            }
        }
        for (final ResourceLocation id : BuiltInRegistries.FLUID.keySet()) {
            final Fluid fluid = BuiltInRegistries.FLUID.get(id);
            if (id.getPath().equals(path) && fluid.isSource(fluid.defaultFluidState())) {
                out.putIfAbsent(id.toString(), StorageKey.of(new FluidStack(fluid, 1)));
            }
        }
        return out;
    }

    /*
     * Everything the game shows by {@code shown}, whatever its case, by its id: items, liquids and the materials kept
     * as matter. The names are in the language this side has loaded: English on a server of its own, the player's in
     * a world of one. An item's name is read from a stack, as the series' ingots and dusts make theirs there.
     */
    private static Map<String, StorageKey> byShownName(final String shown) {
        final Map<String, StorageKey> out = new LinkedHashMap<>();
        for (final Item item : BuiltInRegistries.ITEM) {
            if (item != Items.AIR && item.getName(item.getDefaultInstance()).getString().equalsIgnoreCase(shown)) {
                put(out, item);
            }
        }
        for (final Fluid fluid : BuiltInRegistries.FLUID) {
            if (fluid.isSource(fluid.defaultFluidState())) {
                final FluidStack stack = new FluidStack(fluid, 1);
                if (stack.getHoverName().getString().equalsIgnoreCase(shown)) {
                    out.putIfAbsent(BuiltInRegistries.FLUID.getKey(fluid).toString(), StorageKey.of(stack));
                }
            }
        }
        for (final Material material : Materials.all()) {
            final StorageKey matter = StorageKey.byName(material.id().toString());
            if (matter != null && GameText.resolve(material.name()).equalsIgnoreCase(shown)) {
                out.putIfAbsent(material.id().toString(), matter);
            }
        }
        return out;
    }

    /* The item under the id of what the network keeps it as, so copies of one thing are one answer and no question. */
    private static void put(final Map<String, StorageKey> out, final Item item) {
        final Item kept = StorageKey.kept(item);
        out.put(BuiltInRegistries.ITEM.getKey(kept).toString(), StorageKey.of(kept));
    }

    /* The one thing found, after each preference in turn narrowed several down to those it holds for, if any. */
    private static Found of(final Map<String, StorageKey> found, final List<Predicate<StorageKey>> preferred) {
        Map<String, StorageKey> left = found;
        for (final Predicate<StorageKey> prefer : preferred) {
            if (left.size() <= 1) {
                break;
            }
            final Map<String, StorageKey> kept = new LinkedHashMap<>();
            left.forEach((id, key) -> {
                if (prefer.test(key)) {
                    kept.put(id, key);
                }
            });
            if (!kept.isEmpty()) {
                left = kept;
            }
        }
        if (left.size() == 1) {
            return new Found(left.values().iterator().next(), List.of());
        }
        final List<String> ids = new ArrayList<>(left.keySet());
        return new Found(null, ids.subList(0, Math.min(ids.size(), MOST_LISTED)));
    }
}
