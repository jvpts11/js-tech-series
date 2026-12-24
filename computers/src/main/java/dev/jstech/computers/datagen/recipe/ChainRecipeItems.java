/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.datagen.recipe;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.chain.MouldedParts;
import dev.jstech.computers.chain.machine.ChainMachine;
import dev.jstech.computers.chain.machine.ChainMachines;
import dev.jstech.computers.os.BoardFirmware;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.core.jstechseries.Element;
import dev.jstech.core.jstechseries.Elements;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.machine.ProcessingKind;
import dev.jstech.core.machine.ProcessingRecipeBuilder;
import dev.jstech.core.material.Form;
import dev.jstech.core.material.Forms;
import dev.jstech.core.material.Material;
import dev.jstech.core.material.MaterialLiquids;
import dev.jstech.core.material.MaterialUses;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.material.Fluid;

/**
 * What the chain's recipes are written with (computers/docs/design/recipes.md, survival.md): the material forms of J's
 * Core by element or material, their liquids, and each chain machine's kind of recipe, each recipe saved under the
 * machine that works it.
 */
final class ChainRecipeItems {

    private static final int TICKS_A_SECOND = 20;

    private ChainRecipeItems() {
    }

    /** {@code element} in {@code form}: an iron ingot, a tin nugget, copper foil. */
    static Item of(final Element element, final Form form) {
        return of(Elements.of(element), form);
    }

    /** {@code material} in {@code form}. */
    static Item of(final Material material, final Form form) {
        return MaterialUses.item(material, form).get();
    }

    static Item ingot(final Element element) {
        return of(element, Forms.INGOT);
    }

    static Item nugget(final Element element) {
        return of(element, Forms.NUGGET);
    }

    static Item dust(final Element element) {
        return of(element, Forms.DUST);
    }

    /** The id {@code item} is registered under. */
    static ResourceLocation idOf(final ItemLike item) {
        return BuiltInRegistries.ITEM.getKey(item.asItem());
    }

    /** The liquid of {@code material}, in a tank. */
    static Fluid liquid(final Material material) {
        return MaterialLiquids.fluid(material).get();
    }

    /** The kind of recipe the chain machine {@code id} works; a station's of {@code era}. */
    static ProcessingKind kind(final String id, final Era era) {
        for (final ChainMachines.Worked worked : ChainMachines.workedBy(machine(id))) {
            if (worked.era() == era || worked.era() == null) {
                return worked.kind();
            }
        }
        throw new IllegalArgumentException("the machine " + id + " works no recipes of " + era);
    }

    /** The kind of recipe of the chain machine {@code id}, which serves no single era. */
    static ProcessingKind kind(final String id) {
        return ChainMachines.workedBy(machine(id)).getFirst().kind();
    }

    /**
     * What a chain recipe makes of {@code item}: {@code count} of it, and a motherboard blank, since a board leaves the
     * chain with no firmware and the Preinstaller writes it (computers/docs/design/survival.md).
     */
    static ItemStack product(final ItemLike item, final int count) {
        final ItemStack made = new ItemStack(item, count);
        return HardwareRegistry.board(made) == null ? made : BoardFirmware.blanked(made);
    }

    /**
     * A recipe of {@code kind}, to be saved as {@code name} under the machine that works it: as long as a step of that
     * machine takes, unless the recipe says a time of its own after.
     */
    static Saved recipe(final ProcessingKind kind, final String name) {
        final ProcessingRecipeBuilder builder = ProcessingRecipeBuilder.of(kind);
        final int seconds = secondsOf(kind);
        if (seconds > 0) {
            builder.ticks(seconds * TICKS_A_SECOND);
        }
        return new Saved(builder, ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
                kind.id().getPath() + "/" + name));
    }

    /**
     * Saves the Injection Moulder's recipe of {@code part}: {@code sheets} of {@code plastic} moulded in {@code mould},
     * which the job lends the moulder and never uses up, into {@code made} parts.
     */
    static void moulded(final RecipeOutput output, final Item part, final Item mould, final Item plastic,
                        final int sheets, final int made) {
        final Saved moulded = recipe(kind("injection_moulder"), BuiltInRegistries.ITEM.getKey(part).getPath());
        moulded.builder().input(plastic, sheets).catalyst(Ingredient.of(mould), 1).output(part, made);
        moulded.save(output);
    }

    /**
     * The part moulded for {@code product}, its bezel, its cover or a cable's jacket, with its Injection Moulder recipe
     * saved: {@code sheets} of {@code plastic} in the part's own mould or, for a jacket, through its own die.
     */
    static Item mouldedFor(final RecipeOutput output, final ItemLike product, final Item plastic, final int sheets) {
        final MouldedParts.Part part = MouldedParts.of(idOf(product).getPath());
        moulded(output, part.item().get(), part.tool().get(), plastic, sheets, 1);
        return part.item().get();
    }

    private static ChainMachine machine(final String id) {
        return ChainMachines.byId(id).orElseThrow(() -> new IllegalArgumentException("no chain machine " + id));
    }

    /* The seconds a step of the machine that works {@code kind} takes; 0 for a bench's kind, which no step times. */
    private static int secondsOf(final ProcessingKind kind) {
        for (final ChainMachine machine : ChainMachines.all()) {
            if (machine.seconds() > 0 && ChainMachines.workedBy(machine).stream()
                    .anyMatch(worked -> worked.kind() == kind)) {
                return machine.seconds();
            }
        }
        return 0;
    }

    /**
     * A recipe being written, and the id it is saved under.
     *
     * @param builder what it takes and makes
     * @param id      its id
     */
    record Saved(ProcessingRecipeBuilder builder, ResourceLocation id) {

        /** Takes {@code count} of {@code item}, more of it than a stack in as many slots as it fills; how many. */
        int lay(final ItemLike item, final int count) {
            final int stack = item.asItem().getDefaultMaxStackSize();
            for (int left = count; left > 0; left -= stack) {
                builder.input(item, Math.min(left, stack));
            }
            return Math.ceilDiv(count, stack);
        }

        void save(final RecipeOutput output) {
            builder.save(output, id);
        }
    }
}
