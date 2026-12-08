/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.core;

import dev.jstech.core.jstechseries.Element;
import dev.jstech.core.jstechseries.Elements;
import dev.jstech.core.jstechseries.SeriesMaterials;
import dev.jstech.core.jstechseries.SeriesMinerals;
import dev.jstech.core.material.Forms;
import dev.jstech.core.material.HostRocks;
import dev.jstech.core.material.MaterialThing;
import dev.jstech.core.material.MaterialUses;
import dev.jstech.core.material.Materials;
import dev.jstech.core.unify.IntegrationRecipes;
import dev.jstech.core.unify.TaggedMaterials;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.TestItems;
import dev.jstech.tests.testkit.NeedsMods;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The series' materials beside other mods': another mod's thing is known by the common tag it is in, and shows its
 * material as the Core's own do; the materials other mods spell their own way are filed under those spellings too; and
 * the Core adds to Mekanism's and Create's machines what they make of the series' metals they have no recipe for, each
 * mod left out when the world's settings say so.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class IntegrationGameTests {

    private static final String ARENA = "empty";
    private static final String RECIPES = "data/jscore/recipe/integration/";

    private IntegrationGameTests() {
    }

    @GameTest(template = ARENA)
    public static void taggedMaterials_knowAnotherModsThingByItsCommonTag(final GameTestHelper helper) {
        final Item copy = TestItems.FOREIGN_TIN.get();
        helper.assertTrue(Materials.of(copy).isEmpty(), "the copy is no thing of the Core's own");
        final Optional<MaterialThing> known = TaggedMaterials.of(copy);
        helper.assertTrue(known.isPresent() && known.get().material() == SeriesMaterials.TIN
                && known.get().form() == Forms.INGOT, "filed under c:ingots/tin, it is tin's ingot, not " + known);
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void commonNames_fileAluminiumAndFluorsparUnderOtherModsSpellings(final GameTestHelper helper) {
        final Item aluminium = MaterialUses.oreBlock(Elements.of(Element.ALUMINIUM), HostRocks.STONE).get().asItem();
        helper.assertTrue(in(aluminium, "ores/aluminium") && in(aluminium, "ores/aluminum"),
                "aluminium's ore is in c:ores/aluminium and in c:ores/aluminum, as other mods spell it");
        final Item fluorspar = MaterialUses.oreBlock(SeriesMinerals.FLUORSPAR, HostRocks.STONE).get().asItem();
        helper.assertTrue(in(fluorspar, "ores/fluorspar") && in(fluorspar, "ores/fluorite"),
                "fluorspar's ore is in c:ores/fluorspar and in c:ores/fluorite, as Mekanism calls it");
        final Optional<MaterialThing> known = TaggedMaterials.of(aluminium);
        helper.assertTrue(known.isPresent() && known.get().material() == Elements.of(Element.ALUMINIUM),
                "and either tag knows it as aluminium, not " + known);
        helper.succeed();
    }

    /*
     * With both mods there, each gets what it has no recipe for: cobalt, which neither knows, in both; tin, which both
     * work already, in neither; nickel, which Create crushes but no installed mod washes, washed into the Core's
     * nuggets. A mod the settings name gets none.
     */
    @GameTest(template = ARENA)
    public static void integrationRecipes_coverWhatEachModLacksAndLeaveOutTheModsTheSettingsName(
            final GameTestHelper helper) {
        final Map<String, Supplier<byte[]>> both = IntegrationRecipes.files(Set.of(), modid -> true);
        helper.assertTrue(both.containsKey(RECIPES + "mekanism/cobalt_from_ore.json")
                && both.containsKey(RECIPES + "create/cobalt_from_ore.json"),
                "cobalt's ore gets Mekanism's enriching and Create's crushing");
        helper.assertTrue(both.containsKey(RECIPES + "mekanism/cobalt_dust_from_ingot.json"),
                "and its ingot Mekanism's crushing into its dust");
        helper.assertFalse(both.containsKey(RECIPES + "mekanism/tin_from_ore.json")
                || both.containsKey(RECIPES + "create/tin_from_ore.json"),
                "tin, which both mods work already, is left to them");
        if (MaterialUses.used(Elements.of(Element.NICKEL), Forms.NUGGET)) {
            helper.assertTrue(both.containsKey(RECIPES + "create/nickel_nuggets_from_washing_nickel.json"),
                    "Create's crushed nickel washes into the Core's nickel nuggets");
        }
        helper.assertTrue(both.keySet().stream().noneMatch(path -> path.contains("aluminium_nuggets_from_washing")),
                "no crushed aluminium ore washes into nuggets: the series makes aluminium by electrolysis only");
        helper.assertTrue(both.containsKey("data/c/tags/item/crushed_raw_materials/aluminum.json"),
                "while Create's crushed aluminium is filed beside the Core's, to go on as the series' does");
        final String crushedNickel = "data/c/tags/item/crushed_raw_materials/nickel.json";
        helper.assertTrue(both.containsKey(crushedNickel) && new String(both.get(crushedNickel).get())
                .contains("create:crushed_raw_nickel"), "Create's crushed nickel is filed beside the Core's, so it "
                + "smelts as the series' does and Create's crushing makes the Core's");
        final String crushed = new String(both.get(RECIPES + "mekanism/cobalt_from_ore.json").get());
        helper.assertTrue(crushed.contains("\"tag\":\"c:ores/cobalt\"") && crushed.contains("\"count\":2"),
                "one cobalt ore enriches into two crushed ores: " + crushed);
        final Map<String, Supplier<byte[]>> noCreate = IntegrationRecipes.files(Set.of(IntegrationRecipes.CREATE),
                modid -> true);
        helper.assertTrue(noCreate.keySet().stream().noneMatch(path -> path.startsWith(RECIPES + "create/"))
                && noCreate.containsKey(RECIPES + "mekanism/cobalt_from_ore.json"),
                "with Create named in the settings, Create gets none and Mekanism keeps its own");
        helper.assertTrue(IntegrationRecipes.files(Set.of(), modid -> false).isEmpty(),
                "and with neither mod installed there is nothing to add");
        helper.succeed();
    }

    @GameTest(template = ARENA)
    @NeedsMods("mekanism")
    public static void integrationRecipes_loadInMekanismsMachines(final GameTestHelper helper) {
        final var recipes = helper.getLevel().getServer().getRecipeManager();
        helper.assertTrue(recipes.byKey(ResourceLocation.fromNamespaceAndPath("jscore",
                "integration/mekanism/cobalt_from_ore")).isPresent(),
                "the Enrichment Chamber's recipe for cobalt's ore loads with the world's data");
        helper.assertFalse(recipes.byKey(ResourceLocation.fromNamespaceAndPath("jscore",
                "integration/mekanism/tin_from_ore")).isPresent(), "and none for tin, which Mekanism works itself");
        helper.succeed();
    }

    private static boolean in(final Item item, final String path) {
        return new ItemStack(item).is(TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", path)));
    }
}
