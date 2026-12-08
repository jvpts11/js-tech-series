/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.unify;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import dev.jstech.core.JsCore;
import dev.jstech.core.config.ConfigFiles;
import dev.jstech.core.material.CommonNames;
import dev.jstech.core.material.Form;
import dev.jstech.core.material.Forms;
import dev.jstech.core.material.Material;
import dev.jstech.core.material.MaterialUses;
import dev.jstech.core.material.Materials;
import dev.jstech.core.optional.OptionalMod;
import dev.jstech.core.resource.IRuntimeFiles;
import dev.jstech.core.resource.RuntimePacks;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.worldgen.vein.OreTable;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;

/**
 * The recipes the Core adds to other mods' machines for the series' materials those mods have none for, each mod's own
 * way, so a player with Mekanism or Create can work the series' ores in them, as their makers do for the metals they
 * know: Mekanism's Enrichment Chamber makes two crushed ores of one ore and four of three raw ores, its Crusher a dust
 * of an ingot; Create's crushing wheels make a crushed ore, three in four times another, of an ore, and of a raw ore,
 * and its washing nine nuggets of a crushed tin, lead, nickel or silver ore where the series has nuggets of it, never
 * of aluminium, which the series makes only by electrolysis; Create's own crushed ores of those metals and of
 * aluminium are filed beside the Core's in their common tags, so they go on as the series' do and Create's crushing
 * makes the Core's. The crushed ores then go on as the series' own do. The metals a
 * mod already works (Mekanism's tin and lead, Create's nickel) are left to it; a mod
 * the world's settings name ({@link UnificationSettings#INTEGRATION_OFF}) gets none. Made as the world's data loads.
 */
@TextHolder
public final class IntegrationRecipes implements IRuntimeFiles {

    public static final TextKey TITLE = TextKey.of("jscore.pack.integration_recipes",
            "J's Core: the series' materials in other mods' machines");

    /** The mods it adds recipes to. */
    public static final String MEKANISM = "mekanism";
    public static final String CREATE = "create";

    /* What each mod's own recipes already take, by the names of the common tags they read (Mekanism 10.7, Create 6). */
    private static final Set<String> MEKANISM_ORES = Set.of("iron", "gold", "copper", "tin", "lead", "osmium",
            "uranium", "fluorite");
    private static final Set<String> MEKANISM_RAW = Set.of("iron", "gold", "copper", "tin", "lead", "osmium",
            "uranium");
    private static final Set<String> MEKANISM_INGOTS = Set.of("iron", "gold", "copper", "tin", "lead", "osmium",
            "uranium", "bronze", "steel", "netherite", "refined_obsidian", "refined_glowstone");
    private static final Set<String> CREATE_ORES = Set.of("iron", "gold", "copper", "tin", "lead", "nickel",
            "silver", "aluminum", "osmium", "uranium", "platinum", "quicksilver");
    private static final Set<String> CREATE_RAW = Set.of("iron", "gold", "copper", "zinc", "tin", "lead", "nickel",
            "silver", "aluminum", "osmium", "uranium", "platinum", "quicksilver");
    /* Create's crushed ores no other mod is sure to wash, and the names they stand for. */
    private static final Map<String, String> CREATE_CRUSHED = Map.of("tin", "create:crushed_raw_tin", "lead",
            "create:crushed_raw_lead", "nickel", "create:crushed_raw_nickel", "silver", "create:crushed_raw_silver",
            "aluminum", "create:crushed_raw_aluminum");
    /* Those never washed into nuggets: aluminium is the series' by electrolysis only, never from a crushed ore. */
    private static final Set<String> NOT_WASHED = Set.of("aluminum", "aluminium");
    private static final String XP = "create:experience_nugget";
    private static final String COMMON = "c:";
    private static final int ENRICHED = 2;
    private static final int RAW_IN = 3;
    private static final int RAW_OUT = 4;
    private static final int CRUSHING_TICKS = 400;
    private static final double EXTRA = 0.75;
    private static final int NUGGETS = 9;

    private IntegrationRecipes() {
    }

    /** Declares the pack, from the Core's constructor. */
    public static void declare() {
        RuntimePacks.declare(ResourceLocation.fromNamespaceAndPath(JsCore.MODID, "integration_recipes"),
                PackType.SERVER_DATA, TITLE, new IntegrationRecipes());
    }

    @Override
    public Map<String, Supplier<byte[]>> files() {
        final Set<String> off = Set.copyOf(ConfigFiles.forData(UnificationSettings.FILE)
                .get(UnificationSettings.INTEGRATION_OFF));
        return files(off, modid -> OptionalMod.of(modid).isLoaded());
    }

    /** The recipe files for the mods {@code installed} says are there, less those {@code off} names. */
    public static Map<String, Supplier<byte[]>> files(final Set<String> off, final Predicate<String> installed) {
        final Map<String, Supplier<byte[]>> out = new LinkedHashMap<>();
        final boolean mekanism = installed.test(MEKANISM) && !off.contains(MEKANISM);
        final boolean create = installed.test(CREATE) && !off.contains(CREATE);
        if (!mekanism && !create) {
            return out;
        }
        for (final Material material : Materials.all()) {
            if (OreTable.gameOwn(material.id())) {
                continue;
            }
            final List<String> names = CommonNames.of(material);
            final String name = material.id().getPath();
            final Optional<String> crushed = item(material, Forms.CRUSHED).or(() -> item(material, Forms.DUST));
            if (mekanism) {
                mekanism(out, material, names, name, crushed);
            }
            if (create) {
                create(out, material, names, name, crushed);
            }
        }
        return out;
    }

    /* Mekanism: an ore into two crushed ores, three raw ores into four, an ingot into its dust. */
    private static void mekanism(final Map<String, Supplier<byte[]>> out, final Material material,
                                 final List<String> names, final String name, final Optional<String> crushed) {
        if (crushed.isPresent() && used(material, Forms.ORE) && none(names, MEKANISM_ORES)) {
            put(out, MEKANISM, name + "_from_ore", mekanismOne("mekanism:enriching", Forms.ORE, name, 1,
                    crushed.get(), ENRICHED));
        }
        if (crushed.isPresent() && used(material, Forms.RAW) && none(names, MEKANISM_RAW)) {
            put(out, MEKANISM, name + "_from_raw", mekanismOne("mekanism:enriching", Forms.RAW, name, RAW_IN,
                    crushed.get(), RAW_OUT));
        }
        final Optional<String> dust = item(material, Forms.DUST);
        if (dust.isPresent() && used(material, Forms.INGOT) && none(names, MEKANISM_INGOTS)) {
            put(out, MEKANISM, name + "_dust_from_ingot", mekanismOne("mekanism:crushing", Forms.INGOT, name, 1,
                    dust.get(), 1));
        }
    }

    /* Create: an ore into a crushed ore and three in four times another, a raw ore into one; a crushed ore washed. */
    private static void create(final Map<String, Supplier<byte[]>> out, final Material material,
                               final List<String> names, final String name, final Optional<String> crushed) {
        if (crushed.isPresent() && used(material, Forms.ORE) && none(names, CREATE_ORES)) {
            final JsonArray results = new JsonArray();
            results.add(result(crushed.get(), 1, 1.0));
            results.add(result(crushed.get(), 1, EXTRA));
            results.add(result(XP, 1, EXTRA));
            put(out, CREATE, name + "_from_ore", crushing(tag(Forms.ORE, name), results));
        }
        if (crushed.isPresent() && used(material, Forms.RAW) && none(names, CREATE_RAW)) {
            final JsonArray results = new JsonArray();
            results.add(result(crushed.get(), 1, 1.0));
            results.add(result(XP, 1, EXTRA));
            put(out, CREATE, name + "_from_raw", crushing(tag(Forms.RAW, name), results));
        }
        // Create's own crushed ore of a metal the series has a crushed ore of is filed beside the Core's, so it smelts
        // as the series' does and Create's crushing makes the Core's, whether or not anything washes it.
        final Optional<String> ours = item(material, Forms.CRUSHED);
        for (final String known : names) {
            final String theirs = CREATE_CRUSHED.get(known);
            if (theirs != null && ours.isPresent()) {
                final byte[] tag = crushedTag(theirs).toString().getBytes(StandardCharsets.UTF_8);
                out.put("data/c/tags/item/" + Forms.CRUSHED.tagFolder() + "/" + known + ".json", () -> tag);
            }
        }
        final Optional<String> nugget = item(material, Forms.NUGGET);
        if (nugget.isEmpty() || names.stream().anyMatch(NOT_WASHED::contains)) {
            return;
        }
        for (final String known : names) {
            final String theirs = CREATE_CRUSHED.get(known);
            if (theirs == null) {
                continue;
            }
            put(out, CREATE, name + "_nuggets_from_washing_" + known, washing(theirs, nugget.get()));
            ours.ifPresent(crushedOre -> put(out, CREATE, name + "_nuggets_from_washing",
                    washing(crushedOre, nugget.get())));
        }
    }

    /* A common tag Create's crushed ore joins, beside what other packs put in it; not needed to load. */
    private static JsonObject crushedTag(final String item) {
        final JsonObject tag = new JsonObject();
        tag.addProperty("replace", false);
        final JsonArray values = new JsonArray();
        final JsonObject value = new JsonObject();
        value.addProperty("id", item);
        value.addProperty("required", false);
        values.add(value);
        tag.add("values", values);
        return tag;
    }

    private static JsonObject mekanismOne(final String type, final Form from, final String name, final int count,
                                          final String output, final int made) {
        final JsonObject recipe = conditioned(MEKANISM);
        recipe.addProperty("type", type);
        final JsonObject input = new JsonObject();
        input.addProperty("count", count);
        input.addProperty("tag", tag(from, name));
        recipe.add("input", input);
        final JsonObject result = new JsonObject();
        result.addProperty("count", made);
        result.addProperty("id", output);
        recipe.add("output", result);
        return recipe;
    }

    private static JsonObject crushing(final String tag, final JsonArray results) {
        final JsonObject recipe = conditioned(CREATE);
        recipe.addProperty("type", "create:crushing");
        final JsonArray ingredients = new JsonArray();
        final JsonObject ingredient = new JsonObject();
        ingredient.addProperty("tag", tag);
        ingredients.add(ingredient);
        recipe.add("ingredients", ingredients);
        recipe.addProperty("processing_time", CRUSHING_TICKS);
        recipe.add("results", results);
        return recipe;
    }

    private static JsonObject washing(final String crushed, final String nugget) {
        final JsonObject recipe = conditioned(CREATE);
        recipe.addProperty("type", "create:splashing");
        final JsonArray ingredients = new JsonArray();
        final JsonObject ingredient = new JsonObject();
        ingredient.addProperty("item", crushed);
        ingredients.add(ingredient);
        recipe.add("ingredients", ingredients);
        final JsonArray results = new JsonArray();
        results.add(result(nugget, NUGGETS, 1.0));
        recipe.add("results", results);
        return recipe;
    }

    private static JsonObject result(final String id, final int count, final double chance) {
        final JsonObject result = new JsonObject();
        if (count > 1) {
            result.addProperty("count", count);
        }
        if (chance < 1.0) {
            result.addProperty("chance", chance);
        }
        result.addProperty("id", id);
        return result;
    }

    /* A recipe that loads only while its mod does, as a mod's own optional recipes are written. */
    private static JsonObject conditioned(final String modid) {
        final JsonObject recipe = new JsonObject();
        final JsonArray conditions = new JsonArray();
        final JsonObject loaded = new JsonObject();
        loaded.addProperty("type", "neoforge:mod_loaded");
        loaded.addProperty("modid", modid);
        conditions.add(loaded);
        recipe.add("neoforge:conditions", conditions);
        return recipe;
    }

    private static String tag(final Form form, final String name) {
        return COMMON + form.tagFolder() + "/" + name;
    }

    private static boolean used(final Material material, final Form form) {
        return MaterialUses.used(material, form);
    }

    /* Whether none of the names a material goes by is one {@code known} takes already. */
    private static boolean none(final List<String> names, final Set<String> known) {
        return names.stream().noneMatch(known::contains);
    }

    /* The id of {@code material}'s item in {@code form}, when some installed mod uses it. */
    private static Optional<String> item(final Material material, final Form form) {
        if (!MaterialUses.used(material, form)) {
            return Optional.empty();
        }
        return Optional.of(BuiltInRegistries.ITEM.getKey(MaterialUses.item(material, form).get()).toString());
    }

    private static void put(final Map<String, Supplier<byte[]>> out, final String modid, final String name,
                            final JsonObject recipe) {
        final byte[] bytes = recipe.toString().getBytes(StandardCharsets.UTF_8);
        out.put("data/" + JsCore.MODID + "/recipe/integration/" + modid + "/" + name + ".json", () -> bytes);
    }
}
