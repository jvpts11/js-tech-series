/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.datagen.recipe;

import static dev.jstech.computers.datagen.recipe.ChainRecipeItems.dust;
import static dev.jstech.computers.datagen.recipe.ChainRecipeItems.kind;
import static dev.jstech.computers.datagen.recipe.ChainRecipeItems.liquid;
import static dev.jstech.computers.datagen.recipe.ChainRecipeItems.nugget;
import static dev.jstech.computers.datagen.recipe.ChainRecipeItems.of;
import static dev.jstech.computers.datagen.recipe.ChainRecipeItems.recipe;

import dev.jstech.computers.chain.ChainChips;
import dev.jstech.computers.chain.ChainParts;
import dev.jstech.computers.chain.ChipClasses;
import dev.jstech.computers.chain.ChipWafers;
import dev.jstech.computers.chain.machine.ChainMachine;
import dev.jstech.computers.chain.machine.ChainMachines;
import dev.jstech.core.jstechseries.Element;
import dev.jstech.core.jstechseries.Elements;
import dev.jstech.core.jstechseries.SeriesAlloys;
import dev.jstech.core.jstechseries.SeriesChemicals;
import dev.jstech.core.jstechseries.SeriesCompounds;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.machine.ProcessingKind;
import dev.jstech.core.material.Forms;
import java.util.List;
import java.util.function.ToIntFunction;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * A wafer's one pass to chips as recipes of the machines it goes through (computers/docs/design/survival.md, "How a
 * chip is made"), from one of the chip's wafers ({@link ChipWafers}) to the next: exposed at its era's Lithography
 * Station through the chip's mask, the recipe's tool; etched; doped; its wiring laid on in the Deposition Chamber;
 * cut by the Packaging Line into its chips, sorted into the classes the hardware's recipes ask of them. A newer era's
 * chip is more work, finer and with more metal in it: each step takes a whole multiple of what a wafer of light takes,
 * the era's work, and draws that multiple of its machine's power in the same time.
 */
final class WaferRecipes {

    /* How much work a silicon chip of each era is, from the Vintage, as a multiple of a wafer of light's. */
    private static final List<Integer> WORK = List.of(2, 3, 4, 6, 8, 8);
    /* What a wafer of light takes, in millibuckets: the resist, the immersion's water, a laser's gas, the etching's. */
    private static final int PHOTORESIST = 100;
    private static final int IMMERSION = 100;
    private static final int LASER_GAS = 10;
    private static final int ACID = 100;
    private static final int CHLORINE = 100;
    private static final int ETCH_ARGON = 10;
    /* One tin nugget gives the EUV plasma's droplets for this much work. */
    private static final int DROPLETS_A_NUGGET = 4;
    /* What one finished wafer is cut into: memory and controller dies are small, the others big. */
    private static final int SMALL_DIES = 8;
    private static final int BIG_DIES = 4;
    /* One epoxy plate, or one copper foil, packages this many chips. */
    private static final int CHIPS_A_SHARE = 4;
    /* What packages a whole wafer as one engine: its copper plates, its solder and its epoxy. */
    private static final int WHOLE_COPPER = 2;
    private static final int WHOLE_SOLDER = 16;
    private static final int WHOLE_EPOXY = 2;
    /* What a qubit wafer's junctions take: their aluminium, and the oxygen that makes their barrier. */
    private static final int JUNCTION_NUGGETS = 2;
    private static final long JUNCTION_OXYGEN = 100;
    private static final int TICKS_A_SECOND = 20;

    private WaferRecipes() {
    }

    /** Every wafer's lithography, etching, implanting and deposition. */
    static void write(final RecipeOutput output) {
        for (final ChipWafers.Wafers wafers : ChipWafers.all()) {
            lithography(output, wafers);
            if (wafers.evaporated()) {
                evaporate(output, wafers);
                continue;
            }
            etch(output, wafers);
            implant(output, wafers);
            deposit(output, wafers);
        }
    }

    /**
     * Every finished wafer cut into its chips, a bin of plain ones and one of each class {@code classes} says its chip
     * is sorted into; written once every hardware recipe is, which is what gives each chip its classes.
     */
    static void packaging(final RecipeOutput output, final ToIntFunction<Item> classes) {
        final ProcessingKind line = kind("packaging_line");
        for (final ChipWafers.Wafers wafers : ChipWafers.all()) {
            final ChainRecipeItems.Saved cut = recipe(line, wafers.path());
            cut.builder().input(wafers.at(ChipWafers.Step.FINISHED).get(), 1);
            final Item chip = wafers.made().get();
            if (wafers.light()) {
                cut.builder().output(chip, wafers.cut());
                cut.save(output);
                continue;
            }
            // A wafer-scale engine is the whole wafer, never cut: one engine on its copper, soldered and sealed.
            if (ChainChips.dieOf(chip).map(ChainChips.Die::whole).orElse(false)) {
                cut.builder().input(of(Element.COPPER, Forms.PLATE), WHOLE_COPPER)
                        .input(of(SeriesAlloys.LEAD_FREE_SOLDER, Forms.NUGGET), WHOLE_SOLDER)
                        .input(of(SeriesCompounds.EPOXY_RESIN, Forms.PLATE), WHOLE_EPOXY)
                        .output(chip, 1);
                cut.save(output);
                continue;
            }
            final int dies = small(wafers) ? SMALL_DIES : BIG_DIES;
            final Era era = wafers.era();
            if (wafers.evaporated()) {
                // A qubit's die is wired in gold and sits on copper, which stays cold: solder would not.
                cut.builder().input(ChainParts.GOLD_BONDING_WIRE.get(), 2 * dies)
                        .input(of(Element.COPPER, Forms.PLATE), dies / CHIPS_A_SHARE);
            } else if (era == HardwareEra.VINTAGE) {
                cut.builder().input(ChainParts.CERAMIC_PACKAGE.get(), dies)
                        .input(ChainParts.ALUMINIUM_BONDING_WIRE.get(), 2 * dies);
            } else if (era == HardwareEra.LEGACY) {
                cut.builder().input(of(Element.COPPER, Forms.FOIL), dies / CHIPS_A_SHARE)
                        .input(ChainParts.GOLD_BONDING_WIRE.get(), 2 * dies)
                        .input(of(SeriesCompounds.EPOXY_RESIN, Forms.PLATE), dies / CHIPS_A_SHARE);
            } else {
                cut.builder().input(of(SeriesAlloys.LEAD_FREE_SOLDER, Forms.NUGGET), dies)
                        .input(of(SeriesCompounds.EPOXY_RESIN, Forms.PLATE), dies / CHIPS_A_SHARE);
            }
            cut.builder().output(chip, dies);
            for (int grade = 1; grade <= classes.applyAsInt(chip); grade++) {
                cut.builder().output(ChipClasses.stack(chip, grade, dies));
            }
            cut.save(output);
        }
    }

    /*
     * The wafer exposed through its chip's mask, kept by the station: the resist, and by the era's light its gas, its
     * immersion's water or the EUV source's tin.
     */
    private static void lithography(final RecipeOutput output, final ChipWafers.Wafers wafers) {
        final Era era = wafers.era();
        final int work = workOf(wafers);
        final String station = station(era);
        final ChainRecipeItems.Saved exposed = recipe(kind(station, era), "exposed_wafer_" + wafers.path());
        final Item wafer = wafers.light() ? of(wafers.material(), Forms.WAFER) : of(Element.SILICON, Forms.WAFER);
        exposed.builder().input(wafer, 1);
        if (era.isAtLeast(HardwareEra.ADVANCED)) {
            exposed.builder().input(nugget(Element.TIN), Math.max(1, work / DROPLETS_A_NUGGET));
        }
        exposed.builder().catalyst(Ingredient.of(wafers.mask().get()), 1)
                .fluidInput(liquid(SeriesChemicals.PHOTORESIST), PHOTORESIST * work);
        if (era == HardwareEra.LEGACY) {
            exposed.builder().matterInput(Elements.of(Element.KRYPTON), (long) LASER_GAS * work);
        } else if (era == HardwareEra.TRANSITION || era == HardwareEra.STANDARD) {
            exposed.builder().fluidInput(liquid(SeriesChemicals.ULTRAPURE_WATER), IMMERSION * work)
                    .matterInput(Elements.of(Element.ARGON), (long) LASER_GAS * work);
        }
        exposed.builder().output(wafers.at(ChipWafers.Step.EXPOSED).get(), 1)
                .energyPerTick(stationJoules(station, era) * work);
        exposed.save(output);
    }

    /* The exposed wafer etched: by acid up to the Legacy, by a chlorine plasma with argon after. */
    private static void etch(final RecipeOutput output, final ChipWafers.Wafers wafers) {
        final int work = workOf(wafers);
        final ChainRecipeItems.Saved etched = recipe(kind("plasma_etcher"), "etched_wafer_" + wafers.path());
        etched.builder().input(wafers.at(ChipWafers.Step.EXPOSED).get(), 1);
        if (wafers.era().isAtMost(HardwareEra.LEGACY)) {
            etched.builder().fluidInput(liquid(SeriesChemicals.HYDROFLUORIC_ACID), ACID * work);
        } else {
            etched.builder().matterInput(Elements.of(Element.CHLORINE), (long) CHLORINE * work)
                    .matterInput(Elements.of(Element.ARGON), (long) ETCH_ARGON * work);
        }
        etched.builder().output(wafers.at(ChipWafers.Step.ETCHED).get(), 1)
                .energyPerTick(joules("plasma_etcher") * work);
        etched.save(output);
    }

    /* The etched wafer doped with a phosphorus or a boron dust. */
    private static void implant(final RecipeOutput output, final ChipWafers.Wafers wafers) {
        final ChainRecipeItems.Saved doped = recipe(kind("ion_implanter"), "doped_wafer_" + wafers.path());
        doped.builder().input(Ingredient.of(dust(Element.PHOSPHORUS), dust(Element.BORON)), 1)
                .input(wafers.at(ChipWafers.Step.ETCHED).get(), 1)
                .output(wafers.at(ChipWafers.Step.DOPED).get(), 1)
                .energyPerTick(joules("ion_implanter") * workOf(wafers));
        doped.save(output);
    }

    /*
     * The doped wafer's wiring laid on, which finishes it: aluminium in the Vintage and the Legacy, refined copper in
     * the Transition, copper and tungsten in the Standard with the hafnium of its high-k gate, cobalt and ruthenium
     * from the Advanced on, as many nuggets as the era's work, the two metals of an era taking turns; a wafer of light,
     * its era's first metal alone.
     */
    private static void deposit(final RecipeOutput output, final ChipWafers.Wafers wafers) {
        final Era era = wafers.era();
        final int work = workOf(wafers);
        final int first = (work + 1) / 2;
        final int second = work / 2;
        final Item wafer = wafers.at(ChipWafers.Step.DOPED).get();
        final ChainRecipeItems.Saved finished = recipe(kind("deposition_chamber"), "finished_wafer_" + wafers.path());
        if (era.isAtMost(HardwareEra.LEGACY)) {
            finished.builder().input(nugget(Element.ALUMINIUM), work).input(wafer, 1);
        } else if (era == HardwareEra.TRANSITION) {
            finished.builder().input(of(SeriesAlloys.REFINED_COPPER, Forms.NUGGET), work).input(wafer, 1);
        } else if (era == HardwareEra.STANDARD) {
            finished.builder().input(nugget(Element.COPPER), first).input(wafer, 1);
            if (second > 0) {
                finished.builder().input(nugget(Element.TUNGSTEN), second);
            }
            if (!wafers.light()) {
                finished.builder().input(nugget(Element.HAFNIUM), 1);
            }
        } else {
            finished.builder().input(nugget(Element.COBALT), first).input(wafer, 1)
                    .input(nugget(Element.RUTHENIUM), second);
        }
        finished.builder().output(wafers.at(ChipWafers.Step.FINISHED).get(), 1)
                .energyPerTick(joules("deposition_chamber") * work);
        finished.save(output);
    }

    /*
     * A qubit's exposed wafer finished in one step: its Josephson junctions, aluminium evaporated over the pattern with
     * a breath of oxygen between the two layers for their barrier.
     */
    private static void evaporate(final RecipeOutput output, final ChipWafers.Wafers wafers) {
        final ChainRecipeItems.Saved finished = recipe(kind("deposition_chamber"), "finished_wafer_" + wafers.path());
        finished.builder().input(wafers.at(ChipWafers.Step.EXPOSED).get(), 1)
                .input(nugget(Element.ALUMINIUM), JUNCTION_NUGGETS)
                .matterInput(Elements.of(Element.OXYGEN), JUNCTION_OXYGEN)
                .output(wafers.at(ChipWafers.Step.FINISHED).get(), 1)
                .energyPerTick(joules("deposition_chamber") * workOf(wafers));
        finished.save(output);
    }

    /* How much work {@code wafers}' chip is: its era's, or one for a wafer of light. */
    private static int workOf(final ChipWafers.Wafers wafers) {
        return wafers.light() ? 1 : WORK.get(ChainParts.ERAS.indexOf(wafers.era()));
    }

    /* Whether {@code wafers}' chip has small dies: a memory or a controller chip. */
    private static boolean small(final ChipWafers.Wafers wafers) {
        final int at = ChainParts.ERAS.indexOf(wafers.era());
        final Item chip = wafers.made().get();
        return ChainParts.MEMORY_CHIPS.get(at).get() == chip || ChainParts.CONTROLLER_CHIPS.get(at).get() == chip;
    }

    /* The station that exposes {@code era}'s wafers. */
    private static String station(final Era era) {
        if (era == HardwareEra.TRANSITION || era == HardwareEra.STANDARD) {
            return "lithography_arf";
        }
        return "lithography_" + era.path();
    }

    /* What {@code station} draws a tick for a wafer of light of {@code era}. */
    private static int stationJoules(final String station, final Era era) {
        return ChainMachines.workedBy(machine(station)).stream().filter(worked -> worked.era() == era)
                .mapToInt(ChainMachines.Worked::joulesATick).findFirst().orElseThrow();
    }

    /* What the machine {@code id} draws a tick for a wafer of light. */
    private static int joules(final String id) {
        return machine(id).watts() / TICKS_A_SECOND;
    }

    private static ChainMachine machine(final String id) {
        return ChainMachines.byId(id).orElseThrow(() -> new IllegalStateException("no chain machine " + id));
    }
}
