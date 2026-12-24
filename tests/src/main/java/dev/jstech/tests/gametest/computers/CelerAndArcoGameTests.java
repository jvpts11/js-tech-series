/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ArcoGraphics;
import dev.jstech.computers.CelerProcessors;
import dev.jstech.computers.HardwareItems;
import dev.jstech.computers.chain.ChipClasses;
import dev.jstech.computers.chain.ChipItem;
import dev.jstech.core.machine.ProcessingRecipe;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.PartSheets;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.registries.DeferredItem;

/** Integra's Celers and Arcos: where each stands among the parts of its years, and that they moved no older recipe. */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class CelerAndArcoGameTests {

    private static final String ARENA = "empty";
    private static final String PUBLISHED = "/dev/jstech/computers/datagen/recipe/chip_classes.txt";

    private CelerAndArcoGameTests() {
    }

    /** Each Celer is the weakest processor of its socket's years, under the cheapest that was there. */
    @GameTest(template = ARENA)
    public static void celers_areTheWeakestOfTheirSockets(final GameTestHelper helper) {
        weaker(helper, CelerProcessors.CPU_INTEGRA_CELER_440, HardwareItems.CPU_INTEGRA_CELER_E1200);
        weaker(helper, CelerProcessors.CPU_INTEGRA_CELER_G1101, HardwareItems.CPU_INTEGRA_PENTIX_G6950);
        weaker(helper, CelerProcessors.CPU_INTEGRA_CELER_G1820, HardwareItems.CPU_INTEGRA_PENTIX_G3258);
        weaker(helper, CelerProcessors.CPU_INTEGRA_CELER_G3930, HardwareItems.CPU_INTEGRA_PENTIX_G4560);
        weaker(helper, CelerProcessors.CPU_INTEGRA_CELER_G4900, HardwareItems.CPU_INTEGRA_CENTRO_C3_8100);
        weaker(helper, CelerProcessors.CPU_INTEGRA_CELER_G5905, HardwareItems.CPU_INTEGRA_CENTRO_C3_10100);
        weaker(helper, CelerProcessors.CPU_INTEGRA_CELER_G6900, CelerProcessors.CPU_INTEGRA_PROCESSOR_300);
        weaker(helper, CelerProcessors.CPU_INTEGRA_PROCESSOR_300, HardwareItems.CPU_INTEGRA_CENTRO_C3_12100);
        helper.succeed();
    }

    /** The Arcos climb line by line, and sit where the real cards do beside the Vertex of their years. */
    @GameTest(template = ARENA)
    public static void arcos_climbAndSitBesideTheVertexOfTheirYears(final GameTestHelper helper) {
        climb(helper, List.of(ArcoGraphics.GPU_ARCO_A310, ArcoGraphics.GPU_ARCO_A380, ArcoGraphics.GPU_ARCO_A580,
                ArcoGraphics.GPU_ARCO_A750, ArcoGraphics.GPU_ARCO_A770, ArcoGraphics.GPU_ARCO_B570,
                ArcoGraphics.GPU_ARCO_B580, ArcoGraphics.GPU_ARCO_C580, ArcoGraphics.GPU_ARCO_D580,
                ArcoGraphics.GPU_ARCO_C770, ArcoGraphics.GPU_ARCO_D770, ArcoGraphics.GPU_ARCO_E770,
                ArcoGraphics.GPU_ARCO_F770));
        climb(helper, List.of(ArcoGraphics.GPU_ARCO_PRO_A40, ArcoGraphics.GPU_ARCO_PRO_A60,
                ArcoGraphics.GPU_ARCO_PRO_B50, ArcoGraphics.GPU_ARCO_PRO_B60, ArcoGraphics.GPU_ARCO_PRO_B70));
        helper.assertTrue(power(ArcoGraphics.GPU_ARCO_A380) < power(HardwareItems.GPU_VERTEX_GTX_1650),
                "an A380 is under a GTX 1650");
        helper.assertTrue(power(ArcoGraphics.GPU_ARCO_A770) > power(HardwareItems.GPU_VERTEX_RTX_3060),
                "an A770 is over an RTX 3060");
        helper.assertTrue(power(ArcoGraphics.GPU_ARCO_B580) > power(HardwareItems.GPU_VERTEX_RTX_4060)
                && power(ArcoGraphics.GPU_ARCO_B580) < power(HardwareItems.GPU_VERTEX_RTX_5060),
                "a B580 is between an RTX 4060 and an RTX 5060");
        helper.succeed();
    }

    /**
     * Every recipe of the last published version still takes the class of chip it took then, so the chips a player
     * stored, and the patterns that ask for them, make what they made.
     */
    @GameTest(template = ARENA)
    public static void publishedRecipes_stillTakeTheChipsTheyTook(final GameTestHelper helper) {
        final List<String> moved = new ArrayList<>();
        for (final String line : published()) {
            final int space = line.indexOf(' ');
            final ResourceLocation id = ResourceLocation.parse(line.substring(0, space));
            final int grade = Integer.parseInt(line.substring(space + 1));
            final boolean takes = helper.getLevel().getRecipeManager().byKey(id)
                    .filter(held -> held.value() instanceof ProcessingRecipe recipe && takes(recipe, grade))
                    .isPresent();
            // A recipe for something another mod is met by is only there with that mod.
            final boolean waits = helper.getLevel().getRecipeManager().byKey(id).isEmpty()
                    && helper.getLevel().getServer().getResourceManager().getResource(id.withPath(path ->
                    "recipe/" + path + ".json")).isPresent();
            if (!takes && !waits) {
                moved.add(line);
            }
        }
        helper.assertTrue(moved.isEmpty(), "these no longer take the chip they took: " + moved);
        helper.succeed();
    }

    /* Whether some chip of {@code recipe} may be of class {@code grade}, 0 for the plain one. */
    private static boolean takes(final ProcessingRecipe recipe, final int grade) {
        for (final SizedIngredient input : recipe.inputs()) {
            for (final ItemStack shown : input.ingredient().getItems()) {
                if (shown.getItem() instanceof ChipItem && input.ingredient().test(
                        ChipClasses.stack(shown.getItem(), grade, 1))) {
                    return true;
                }
            }
        }
        return false;
    }

    private static List<String> published() {
        try (InputStream in = CelerProcessors.class.getResourceAsStream(PUBLISHED);
             BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            return reader.lines().filter(line -> !line.isBlank() && line.charAt(0) != '#').toList();
        } catch (final IOException unreadable) {
            throw new UncheckedIOException(unreadable);
        }
    }

    private static void weaker(final GameTestHelper helper, final DeferredItem<Item> celer,
                               final DeferredItem<Item> above) {
        final long low = PartSheets.cpu(celer.get()).orchestrationCapacity();
        final long high = PartSheets.cpu(above.get()).orchestrationCapacity();
        helper.assertTrue(low <= high, celer.getId() + " (" + low + ") is over " + above.getId() + " (" + high + ")");
    }

    private static void climb(final GameTestHelper helper, final List<DeferredItem<Item>> ladder) {
        for (int i = 1; i < ladder.size(); i++) {
            helper.assertTrue(power(ladder.get(i)) >= power(ladder.get(i - 1)), ladder.get(i).getId() + " ("
                    + power(ladder.get(i)) + ") is under " + ladder.get(i - 1).getId() + " ("
                    + power(ladder.get(i - 1)) + ")");
        }
    }

    private static long power(final DeferredItem<Item> card) {
        return PartSheets.gpu(card.get()).power();
    }
}
