/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.database;

import dev.jstech.computers.ai.ItemVectors;
import dev.jstech.computers.neural.NeuralState;
import dev.jstech.computers.program.iql.query.IVectorSearch;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.SmithingTransformRecipe;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import org.jetbrains.annotations.Nullable;

/**
 * The Prophet Database's vector indexes at work (computers/docs/design/ai.md): what the game's recipes and tags say of
 * each item, read once from the server's recipes and kept until an index is rebuilt or the recipes change, turned into
 * vectors by {@link ItemVectors} while the index's embedding model is loaded on one of the network's machines. With no
 * such model loaded no item has a vector, and a query that orders by one waits.
 */
public final class VectorIndexes {

    /* What the recipes and tags say of each item, by id: read once, kept till forgotten. */
    private static volatile Map<String, ItemVectors.Facts> facts;
    /* The items' vectors, made as they are first asked for. */
    private static final Map<String, float[]> VECTORS = new ConcurrentHashMap<>();
    private static final char EMPTY_CELL = '.';
    private static final char ROW_BREAK = '_';

    private VectorIndexes() {
    }

    /**
     * The search a statement on {@code database} of {@code network} runs with: items' vectors while one of its vector
     * indexes has its model loaded on the network; none otherwise.
     */
    public static IVectorSearch of(final ServerLevel level, @Nullable final NetworkUuid network,
                                   @Nullable final Database database) {
        if (network == null || database == null || database.indexes().values().stream()
                .noneMatch(index -> index.vector() && loadedModel(level, network, index.model()).isPresent())) {
            return IVectorSearch.NONE;
        }
        final Map<String, ItemVectors.Facts> known = factsOf(level.getServer());
        return new IVectorSearch() {
            @Override
            public float[] vectorOf(final String item) {
                final ItemVectors.Facts read = known.get(item);
                // A query may ask for any text: only the vectors of the items there are stay in memory.
                return read == null ? ItemVectors.vector(item, ItemVectors.Facts.NONE)
                        : VECTORS.computeIfAbsent(item, id -> ItemVectors.vector(id, read)).clone();
            }

            @Override
            public String alikeIn(final String item, final String like) {
                return String.join(", ", ItemVectors.alike(item, known.getOrDefault(item, ItemVectors.Facts.NONE),
                        like, known.getOrDefault(like, ItemVectors.Facts.NONE)));
            }
        };
    }

    /** The model {@code model} loaded on a machine of {@code network}, by the name its file gives it, if one is. */
    public static Optional<NeuralState.Loaded> loadedModel(final ServerLevel level, final NetworkUuid network,
                                                           final String model) {
        for (final List<NeuralState.Loaded> machine : NeuralState.of(level.getServer()).allLoaded().values()) {
            for (final NeuralState.Loaded loaded : machine) {
                if (loaded.network().equals(network) && loaded.model().name().equalsIgnoreCase(model)) {
                    return Optional.of(loaded);
                }
            }
        }
        return Optional.empty();
    }

    /** Forgets what was read of the recipes and every vector made when the recipes are reloaded or the server stops. */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(OnDatapackSyncEvent.class, event -> {
            if (event.getPlayer() == null) {
                forget();
            }
        });
        NeoForge.EVENT_BUS.addListener(ServerStoppedEvent.class, event -> forget());
    }

    /** Forgets what was read of the recipes and every vector made: a rebuild, or recipes reloaded, reads them again. */
    public static void forget() {
        facts = null;
        VECTORS.clear();
    }

    /* What the recipes and tags say of every item, read from {@code server}'s recipes the first time it is asked. */
    private static Map<String, ItemVectors.Facts> factsOf(final MinecraftServer server) {
        Map<String, ItemVectors.Facts> read = facts;
        if (read == null) {
            read = readFacts(server);
            facts = read;
        }
        return read;
    }

    private static Map<String, ItemVectors.Facts> readFacts(final MinecraftServer server) {
        final Map<String, Set<String>> ingredients = new HashMap<>();
        final Map<String, Set<String>> madeFrom = new HashMap<>();
        final Map<String, String> shapes = new HashMap<>();
        for (final RecipeHolder<?> holder : server.getRecipeManager().getRecipes()) {
            final Recipe<?> recipe = holder.value();
            final ItemStack result = recipe.getResultItem(server.registryAccess());
            if (result.isEmpty()) {
                continue;
            }
            final String out = idOf(result.getItem());
            final Set<String> into = ingredients.computeIfAbsent(out, any -> new HashSet<>());
            for (final Ingredient ingredient : recipe.getIngredients()) {
                final ItemStack[] options = ingredient.getItems();
                if (options.length > 0) {
                    into.add(idOf(options[0].getItem()));
                }
            }
            // A smithing recipe names no ingredients: what it is made from is the item its base takes.
            if (recipe instanceof SmithingTransformRecipe smithing) {
                for (final Item item : BuiltInRegistries.ITEM) {
                    if (smithing.isBaseIngredient(new ItemStack(item))) {
                        into.add(idOf(item));
                    }
                }
            }
            if (recipe instanceof ShapedRecipe shaped && !shapes.containsKey(out)) {
                shapes.put(out, shapeOf(shaped));
            }
            into.forEach(one -> madeFrom.computeIfAbsent(one, any -> new HashSet<>()).add(out));
        }
        final Map<String, ItemVectors.Facts> out = new HashMap<>();
        for (final Item item : BuiltInRegistries.ITEM) {
            final String id = idOf(item);
            final Set<String> tags = new HashSet<>();
            item.builtInRegistryHolder().tags().forEach(tag -> tags.add(tag.location().toString()));
            out.put(id, new ItemVectors.Facts(ingredients.getOrDefault(id, Set.of()), tags,
                    shapes.getOrDefault(id, ""), madeFrom.getOrDefault(id, Set.of())));
        }
        return Map.copyOf(out);
    }

    /* A shaped recipe's grid, each ingredient a letter by its first place, an empty cell a dot, rows apart. */
    private static String shapeOf(final ShapedRecipe recipe) {
        final List<Ingredient> cells = recipe.getIngredients();
        final List<Ingredient> seen = new ArrayList<>();
        final StringBuilder out = new StringBuilder();
        for (int row = 0; row < recipe.getHeight(); row++) {
            if (row > 0) {
                out.append(ROW_BREAK);
            }
            for (int column = 0; column < recipe.getWidth(); column++) {
                final int at = row * recipe.getWidth() + column;
                final Ingredient cell = at < cells.size() ? cells.get(at) : Ingredient.EMPTY;
                if (cell.isEmpty()) {
                    out.append(EMPTY_CELL);
                    continue;
                }
                int letter = seen.indexOf(cell);
                if (letter < 0) {
                    seen.add(cell);
                    letter = seen.size() - 1;
                }
                out.append((char) ('A' + letter));
            }
        }
        return out.toString();
    }

    private static String idOf(final Item item) {
        return BuiltInRegistries.ITEM.getKey(item).toString();
    }
}
