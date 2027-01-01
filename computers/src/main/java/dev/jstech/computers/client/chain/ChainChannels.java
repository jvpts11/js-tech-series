/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.chain;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.chain.machine.ShownWork;
import dev.jstech.core.client.material.ThingColours;
import dev.jstech.core.client.model.kit.ItemPictures;
import dev.jstech.core.machine.ProcessingRecipe;
import dev.jstech.core.machine.WorkChannels;
import dev.jstech.core.material.Material;
import dev.jstech.core.material.Materials;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * What a chain machine's work puts through its model and its screen, by the names they call it by: {@code feed},
 * {@code flux}, {@code third} and {@code fourth} the things it takes, in the recipe's order; {@code batch} the first
 * thing it makes, whatever its state; {@code wafer} the wafer among what it takes; {@code mask} the mask in its slot;
 * {@code bath} the first liquid it takes; {@code liquida} and {@code liquidb} the liquids it makes. Read the same from
 * a machine at work and from a recipe on a page.
 */
@PaletteHolder
public final class ChainChannels {

    private static final List<String> TAKEN = List.of("feed", "flux", "third", "fourth");
    private static final String BATCH = "batch";
    private static final String WAFER = "wafer";
    private static final String MASK = "mask";
    private static final String BATH = "bath";
    private static final String LIQUID_A = "liquida";
    private static final String LIQUID_B = "liquidb";
    private static final String REACTOR = "chemical_reactor";
    private static final String CELL = "electrolytic_cell";
    /* The forms a charge of the reactor falls in, each the bones and the layers of its own. */
    private static final String POWDER = "powder";
    private static final String LUMPS = "lumps";
    private static final String PIECES = "pieces";
    /* What the names of things that fall as powder, and as whole pieces, have in them; any other falls in lumps. */
    private static final List<String> POWDERY = List.of("dust", "powder", "salt", "sand", "bone_meal", "sugar");
    private static final List<String> WHOLE = List.of("plate", "sheet", "ingot", "rod");
    private static final int WHITE = 0xFFFFFF;

    /** The colours of the melts of a cell that takes no liquid, by what comes out of it. */
    public static final Palette<Melts> PALETTE = Palettes.declare(JsComputers.MODID, "machine/cell_melts",
            new Melts(0xFF4AA0D8, 0xFFF0B48A, 0xFF6AA8F0));

    private ChainChannels() {
    }

    /** What {@code work} puts through the machine of the id {@code machine}. */
    public static WorkChannels of(final String machine, final ShownWork work) {
        final Map<String, ItemStack> items = new HashMap<>();
        final Map<String, Integer> colours = new HashMap<>();
        for (int i = 0; i < TAKEN.size() && i < work.takes().size(); i++) {
            put(items, colours, TAKEN.get(i), work.takes().get(i));
        }
        if (work.takes().size() == 1) {
            // What is drawn of a second thing takes the first's colour when there is no second.
            colours.put(TAKEN.get(1), colours.get(TAKEN.getFirst()));
        } else if (work.takes().isEmpty() && !work.tools().isEmpty()) {
            // At rest the tool left in the machine, a mould or a phototool, still stands where the work has it.
            put(items, colours, TAKEN.get(1), work.tools().getFirst());
        }
        if (!work.makes().isEmpty()) {
            put(items, colours, BATCH, work.makes().getFirst());
        } else if (!work.pours().isEmpty()) {
            colours.put(BATCH, liquid(work.pours().getFirst()));
        } else if (!work.vents().isEmpty()) {
            colours.put(BATCH, Materials.byId(work.vents().getFirst()).map(Material::colour)
                    .orElse(ThingColours.GREY));
        }
        work.takes().stream().filter(id -> id.getPath().contains(WAFER)).findFirst()
                .or(() -> work.takes().stream().findFirst()).ifPresent(wafer -> put(items, colours, WAFER, wafer));
        work.takes().stream().filter(ChainChannels::isMask).findFirst()
                .or(() -> work.tools().stream().filter(ChainChannels::isMask).findFirst())
                .ifPresent(mask -> put(items, colours, MASK, mask));
        if (!work.drinks().isEmpty()) {
            colours.put(BATH, liquid(work.drinks().getFirst()));
        } else if (machine.equals(CELL)) {
            colours.put(BATH, melt(work.makes()));
        }
        final List<ResourceLocation> poured = work.pours().isEmpty() ? work.drinks().stream().limit(1).toList()
                : work.pours();
        if (!poured.isEmpty()) {
            colours.put(LIQUID_A, liquid(poured.getFirst()));
        }
        if (poured.size() > 1) {
            colours.put(LIQUID_B, liquid(poured.get(1)));
        }
        return new WorkChannels(items, colours, machine.equals(REACTOR) ? charge(work.takes()) : "");
    }

    /** What {@code recipe} takes and makes, each thing the first of those it may be. */
    public static ShownWork workOf(final ProcessingRecipe recipe) {
        final List<ResourceLocation> takes = Stream.concat(recipe.inputs().stream(), recipe.catalysts().stream())
                .filter(wanted -> wanted.getItems().length > 0)
                .map(wanted -> BuiltInRegistries.ITEM.getKey(wanted.getItems()[0].getItem())).toList();
        return new ShownWork(takes,
                recipe.outputs().stream().map(made -> BuiltInRegistries.ITEM.getKey(made.getItem())).toList(),
                recipe.fluidInputs().stream().filter(wanted -> wanted.getFluids().length > 0)
                        .map(wanted -> BuiltInRegistries.FLUID.getKey(wanted.getFluids()[0].getFluid())).toList(),
                recipe.fluidOutputs().stream().map(made -> BuiltInRegistries.FLUID.getKey(made.getFluid())).toList(),
                recipe.matterOutputs().stream().map(made -> made.material().id()).toList(), List.of());
    }

    /* How the reactor's first thing falls into it; no way at all for a recipe of none. */
    private static String charge(final List<ResourceLocation> takes) {
        if (takes.isEmpty()) {
            return "";
        }
        final String first = takes.getFirst().getPath();
        if (POWDERY.stream().anyMatch(first::contains)) {
            return POWDER;
        }
        return WHOLE.stream().anyMatch(first::contains) ? PIECES : LUMPS;
    }

    private static int melt(final List<ResourceLocation> makes) {
        final Melts melts = PALETTE.get();
        final String made = makes.isEmpty() ? "" : makes.getFirst().getPath();
        return WHITE & (made.contains("copper") ? melts.copper() : made.contains("aluminium") ? melts.aluminium()
                : melts.other());
    }

    private static boolean isMask(final ResourceLocation item) {
        return item.getPath().contains(MASK);
    }

    private static void put(final Map<String, ItemStack> items, final Map<String, Integer> colours,
                            final String channel, final ResourceLocation id) {
        final ItemStack stack = new ItemStack(BuiltInRegistries.ITEM.get(id));
        if (!stack.isEmpty()) {
            items.put(channel, stack);
            colours.put(channel, ItemPictures.of(stack).map(ItemPictures.Drawn::colour)
                    .orElseGet(() -> ThingColours.of(stack)));
        }
    }

    private static int liquid(final ResourceLocation id) {
        return ThingColours.of(BuiltInRegistries.FLUID.get(id));
    }

    /**
     * The colours of a cell's melts, opaque ARGB.
     *
     * @param copper    that copper is refined in
     * @param aluminium that aluminium comes out of
     * @param other     any other
     */
    public record Melts(int copper, int aluminium, int other) {
    }
}
