/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import dev.jstech.core.material.MaterialUses;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.conditions.ICondition;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

/**
 * Writes recipes with materials asked for by their common tags: oak planks as any planks, an iron ingot as any mod's
 * iron ingot, a shared material's form ({@link MaterialUses}) as any mod's own of it. A recipe that names one wood, or
 * one mod's plate, turns away what every other mod calls the same thing. Handed to a mod's recipes in place of the
 * output they are given:
 * <pre>{@code
 * @Override
 * protected void buildRecipes(final RecipeOutput output, final HolderLookup.Provider registries) {
 *     super.buildRecipes(CommonIngredients.over(output, registries), registries);
 * }
 * }</pre>
 * Only what a recipe asks for changes, never what it gives; an item with no common tag of its own stays as it is.
 */
@ApiStatus.Experimental
public final class CommonIngredients implements RecipeOutput {

    private final RecipeOutput out;
    private final DynamicOps<JsonElement> ops;

    private static final String ITEM = "item";
    private static final String TAG = "tag";
    private static final String COUNT = "count";
    /* What a recipe gives, under the names recipes write it by: never read as something asked for. */
    private static final Set<String> GIVEN = Set.of("result", "results", "output", "outputs");
    /* Each of the game's materials other mods have their own of, by its id, and the tag all of them are in. */
    private static final Map<String, TagKey<Item>> TAGS = tags();

    private CommonIngredients(final RecipeOutput out, final DynamicOps<JsonElement> ops) {
        this.out = out;
        this.ops = ops;
    }

    /** {@code output} with every recipe written into it asking for the common tags. */
    public static RecipeOutput over(final RecipeOutput output, final HolderLookup.Provider registries) {
        return new CommonIngredients(output, registries.createSerializationContext(JsonOps.INSTANCE));
    }

    /** The common tag a recipe asks for in place of {@code item}, or null for an item with none of its own. */
    public static @Nullable TagKey<Item> tagOf(final Item item) {
        return tagOf(BuiltInRegistries.ITEM.getKey(item).toString());
    }

    @Override
    public void accept(final ResourceLocation id, final Recipe<?> recipe, @Nullable final AdvancementHolder advancement,
                       final ICondition... conditions) {
        final JsonElement written = Recipe.CODEC.encodeStart(this.ops, recipe).getOrThrow(problem ->
                new IllegalStateException("the recipe " + id + " cannot be written: " + problem));
        final Recipe<?> asked = ask(written) ? Recipe.CODEC.parse(this.ops, written).getOrThrow(problem ->
                new IllegalStateException("the recipe " + id + " does not read back: " + problem)) : recipe;
        this.out.accept(id, asked, advancement, conditions);
    }

    @Override
    public Advancement.Builder advancement() {
        return this.out.advancement();
    }

    /* Has every ingredient under {@code json} ask for its common tag; whether any changed. */
    private static boolean ask(final JsonElement json) {
        boolean changed = false;
        if (json instanceof JsonArray list) {
            for (final JsonElement each : list) {
                changed |= ask(each);
            }
        } else if (json instanceof JsonObject object) {
            changed = askOne(object);
            for (final Map.Entry<String, JsonElement> entry : object.entrySet()) {
                changed |= !GIVEN.contains(entry.getKey()) && ask(entry.getValue());
            }
        }
        return changed;
    }

    /* An ingredient of one item, how many of it or not, asks for the item's tag when it has one. */
    private static boolean askOne(final JsonObject ingredient) {
        if (!ingredient.has(ITEM) || !ingredient.get(ITEM).isJsonPrimitive()
                || ingredient.size() > (ingredient.has(COUNT) ? 2 : 1)) {
            return false;
        }
        final TagKey<Item> tag = tagOf(ingredient.get(ITEM).getAsString());
        if (tag == null) {
            return false;
        }
        ingredient.remove(ITEM);
        ingredient.addProperty(TAG, tag.location().toString());
        return true;
    }

    /* The tag of the item of id {@code id}: a material's form's, or one of the game's own materials'. */
    private static @Nullable TagKey<Item> tagOf(final String id) {
        final TagKey<Item> own = TAGS.get(id);
        return own != null ? own : MaterialUses.thingOf(BuiltInRegistries.ITEM.get(ResourceLocation.parse(id)))
                .map(thing -> thing.form().itemTag(thing.material())).orElse(null);
    }

    private static Map<String, TagKey<Item>> tags() {
        final Map<Item, TagKey<Item>> of = new HashMap<>();
        of.put(Items.OAK_PLANKS, ItemTags.PLANKS);
        of.put(Items.WHITE_WOOL, ItemTags.WOOL);
        of.put(Items.CRAFTING_TABLE, Tags.Items.PLAYER_WORKSTATIONS_CRAFTING_TABLES);
        of.put(Items.STICK, Tags.Items.RODS_WOODEN);
        of.put(Items.GLASS, Tags.Items.GLASS_BLOCKS_COLORLESS);
        of.put(Items.GLASS_PANE, Tags.Items.GLASS_PANES_COLORLESS);
        of.put(Items.SAND, Tags.Items.SANDS_COLORLESS);
        of.put(Items.STONE, Tags.Items.STONES);
        of.put(Items.OBSIDIAN, Tags.Items.OBSIDIANS_NORMAL);
        of.put(Items.BRICK, Tags.Items.BRICKS_NORMAL);
        of.put(Items.IRON_INGOT, Tags.Items.INGOTS_IRON);
        of.put(Items.GOLD_INGOT, Tags.Items.INGOTS_GOLD);
        of.put(Items.COPPER_INGOT, Tags.Items.INGOTS_COPPER);
        of.put(Items.NETHERITE_INGOT, Tags.Items.INGOTS_NETHERITE);
        of.put(Items.IRON_NUGGET, Tags.Items.NUGGETS_IRON);
        of.put(Items.GOLD_NUGGET, Tags.Items.NUGGETS_GOLD);
        of.put(Items.IRON_BLOCK, Tags.Items.STORAGE_BLOCKS_IRON);
        of.put(Items.REDSTONE_BLOCK, Tags.Items.STORAGE_BLOCKS_REDSTONE);
        of.put(Items.REDSTONE, Tags.Items.DUSTS_REDSTONE);
        of.put(Items.DIAMOND, Tags.Items.GEMS_DIAMOND);
        of.put(Items.EMERALD, Tags.Items.GEMS_EMERALD);
        of.put(Items.QUARTZ, Tags.Items.GEMS_QUARTZ);
        of.put(Items.LAPIS_LAZULI, Tags.Items.GEMS_LAPIS);
        of.put(Items.AMETHYST_SHARD, Tags.Items.GEMS_AMETHYST);
        for (final DyeColor colour : DyeColor.values()) {
            of.put(DyeItem.byColor(colour), colour.getTag());
        }
        final Map<String, TagKey<Item>> named = new HashMap<>();
        of.forEach((item, tag) -> named.put(BuiltInRegistries.ITEM.getKey(item).toString(), tag));
        return Map.copyOf(named);
    }
}
