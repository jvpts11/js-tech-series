/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration.jei;

import dev.jstech.computers.client.os.ParadoxApp;
import dev.jstech.computers.client.os.PatternStudioApp;
import dev.jstech.computers.crafting.OutputChance;
import dev.jstech.computers.crafting.PatternWorkbench;
import dev.jstech.computers.integration.jei.payload.SetProcessingPatternPayload;
import dev.jstech.computers.menu.DesktopMenu;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.chemical.ChemicalBridges;
import dev.jstech.core.chemical.IChemicalBridge;
import dev.jstech.core.material.MatterState;
import dev.jstech.core.matter.MatterStack;
import dev.jstech.core.recipeview.RecipeView;
import dev.jstech.core.recipeview.RecipeViewKind;
import dev.jstech.core.recipeview.RecipeViews;
import dev.jstech.core.text.GameText;
import mezz.jei.api.gui.ingredient.IRecipeSlotView;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.transfer.IRecipeTransferError;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandlerHelper;
import mezz.jei.api.recipe.transfer.IUniversalRecipeTransferHandler;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Sends any recipe shown in the viewer to the Pattern Studio's machine draft: every input and output slot
 * becomes a data cell, an item with its count, a fluid or a chemical with its millibuckets, and an output its
 * recipe gives by chance (a byproduct) keeps that chance, so a plan never counts it as sure. A recipe that
 * meters its chemical per tick shows the per-tick figure, so the transfer multiplies it by the machine's base
 * duration and marks the cell as an estimate the author can confirm or edit.
 */
public final class StudioProcessingTransferHandler implements IUniversalRecipeTransferHandler<DesktopMenu> {

    /** Ticks a per-tick recipe runs without speed upgrades; the same across the machines that meter that way. */
    public static final int PER_TICK_BASE_TICKS = 200;

    private final IRecipeTransferHandlerHelper helper;

    StudioProcessingTransferHandler(final IRecipeTransferHandlerHelper helper) {
        this.helper = helper;
    }

    @Override
    public Class<? extends DesktopMenu> getContainerClass() {
        return DesktopMenu.class;
    }

    @Override
    public Optional<MenuType<DesktopMenu>> getMenuType() {
        return Optional.empty();
    }

    @Override
    public @Nullable IRecipeTransferError transferRecipe(final DesktopMenu container, final Object recipe,
                                                         final IRecipeSlotsView recipeSlotsView, final Player player,
                                                         final boolean maxTransfer, final boolean doTransfer) {
        final ParadoxApp plan = JscJeiPlugin.planInFront(container);
        if (plan != null) {
            if (doTransfer) {
                final boolean perTick = ChemicalBridges.perTickUsage(recipe);
                final List<PatternWorkbench.DataCell> gives = new ArrayList<>();
                final List<Integer> chances = new ArrayList<>();
                outputs(recipeSlotsView, ownPage(recipe, player.level()).map(
                        StudioProcessingTransferHandler::slotChances).orElse(List.of()), gives, chances);
                plan.addRecipe(idOf(recipe, player.level()), cells(recipeSlotsView, RecipeIngredientRole.INPUT,
                        perTick), gives, chances);
            }
            return null;
        }
        final PatternStudioApp studio = PatternStudioApp.active();
        if (studio == null || !JscJeiPlugin.studioInFront(container)) {
            return helper.createUserErrorWithTooltip(GameText.component(JeiTexts.OPEN_STUDIO));
        }
        if (!doTransfer) {
            // Pointed at, the button marks green what the network crafts, as AE2's does.
            return CraftableCells.of(studio, recipeSlotsView);
        }
        final boolean perTick = ChemicalBridges.perTickUsage(recipe);
        final List<PatternWorkbench.DataCell> inputs = cells(recipeSlotsView, RecipeIngredientRole.INPUT, perTick);
        final List<PatternWorkbench.DataCell> outputs = new ArrayList<>();
        final List<Integer> chances = new ArrayList<>();
        final Optional<RecipeView> page = ownPage(recipe, player.level());
        outputs(recipeSlotsView, page.map(StudioProcessingTransferHandler::slotChances).orElse(List.of()), outputs,
                chances);
        /*
         * What the recipe needs in the machine and never uses up, a mask or a mould, comes after its inputs, as a tool
         * each job lends the machine. Only a recipe of the series' own pages has such a slot: another mod's page lists
         * as catalysts the machines and tanks that can run it, as Mekanism lists a chemical tank, which is no input.
         */
        final List<Integer> tools = new ArrayList<>();
        final List<PatternWorkbench.DataCell> lent = page.isPresent()
                ? cells(recipeSlotsView, RecipeIngredientRole.CATALYST, false) : List.of();
        for (final PatternWorkbench.DataCell tool : lent) {
            if (inputs.size() < PatternWorkbench.PROC_GRID) {
                tools.add(inputs.size());
                inputs.add(tool);
            }
        }
        PacketDistributor.sendToServer(new SetProcessingPatternPayload(studio.host(), studio.monitorPos(), inputs,
                outputs, chances, tools));
        studio.showTab(PatternStudioApp.TAB_MACHINE);
        return null;
    }

    /**
     * One cell per slot with the given role, in display order, as many as the Studio's grid holds; slots showing
     * nothing are skipped. A recipe of more slots than that brings its first ones, as the grid could not take more.
     */
    private static List<PatternWorkbench.DataCell> cells(final IRecipeSlotsView view, final RecipeIngredientRole role,
                                                         final boolean perTick) {
        final List<PatternWorkbench.DataCell> cells = new ArrayList<>();
        for (final IRecipeSlotView slot : view.getSlotViews(role)) {
            final PatternWorkbench.DataCell cell = cellOf(slot, perTick);
            if (cell != null && cells.size() < PatternWorkbench.PROC_GRID) {
                cells.add(cell);
            }
        }
        return cells;
    }

    /*
     * The output cells, as {@link #cells} makes them, each with the chance it comes in percent beside it: a slot's
     * share in {@code slotChances} at its place among the output slots, or every run past its end.
     */
    private static void outputs(final IRecipeSlotsView view, final List<Float> slotChances,
                                final List<PatternWorkbench.DataCell> cells, final List<Integer> chances) {
        final List<IRecipeSlotView> slots = view.getSlotViews(RecipeIngredientRole.OUTPUT);
        for (int i = 0; i < slots.size() && cells.size() < PatternWorkbench.PROC_GRID; i++) {
            final PatternWorkbench.DataCell cell = cellOf(slots.get(i), false);
            if (cell != null) {
                cells.add(cell);
                chances.add(i < slotChances.size() ? OutputChance.percentOf(slotChances.get(i)) : OutputChance.ALWAYS);
            }
        }
    }

    /*
     * How likely each output slot of a recipe comes, in the order the viewer shows them: from its page in J's Core,
     * which lays the viewer's slots out in that order and knows a byproduct's chance. A recipe no page of the Core's
     * shows has none, and its outputs come every run.
     */
    private static List<Float> slotChances(final RecipeView page) {
        return page.slots(RecipeView.Role.OUTPUT).stream().map(RecipeView.Slot::chance).toList();
    }

    /* {@code recipe}'s page among those J's Core declares, when it is one of theirs; empty for another mod's. */
    private static Optional<RecipeView> ownPage(final Object recipe, final Level level) {
        for (final RecipeViewKind<?> kind : RecipeViews.declared()) {
            final Optional<RecipeView> page = pageOf(kind, recipe, level);
            if (page.isPresent()) {
                return page;
            }
        }
        return Optional.empty();
    }

    /* The id a recipe is known by to the game or to the series' own pages, or empty for one only its viewer knows. */
    private static String idOf(final Object recipe, final Level level) {
        if (recipe instanceof RecipeHolder<?> holder) {
            return holder.id().toString();
        }
        for (final RecipeViewKind<?> kind : RecipeViews.declared()) {
            final String id = idIn(kind, recipe, level);
            if (!id.isEmpty()) {
                return id;
            }
        }
        return "";
    }

    private static <T> String idIn(final RecipeViewKind<T> kind, final Object recipe, final Level level) {
        if (kind.type().isInstance(recipe)) {
            for (final T own : kind.recipes(level)) {
                if (own.equals(recipe)) {
                    return String.valueOf(kind.idOf(own));
                }
            }
        }
        return "";
    }

    /* {@code recipe}'s page in {@code kind}, when it is one of that kind's recipes. */
    private static <T> Optional<RecipeView> pageOf(final RecipeViewKind<T> kind, final Object recipe,
                                                   final Level level) {
        if (!kind.type().isInstance(recipe)) {
            return Optional.empty();
        }
        for (final T own : kind.recipes(level)) {
            if (own.equals(recipe)) {
                return Optional.of(kind.view(own));
            }
        }
        return Optional.empty();
    }

    /** The first displayed ingredient of a slot as a cell: an item, else a fluid, else a chemical a bridge knows. */
    @Nullable
    private static PatternWorkbench.DataCell cellOf(final IRecipeSlotView slot, final boolean perTick) {
        final Optional<ItemStack> item = slot.getItemStacks().filter(s -> !s.isEmpty()).findFirst();
        if (item.isPresent()) {
            return new PatternWorkbench.DataCell(StorageKey.of(item.get()), item.get().getCount(), false);
        }
        final Optional<FluidStack> fluid = slot.getIngredients(NeoForgeTypes.FLUID_STACK).filter(f -> !f.isEmpty()).findFirst();
        if (fluid.isPresent()) {
            return new PatternWorkbench.DataCell(StorageKey.of(fluid.get()), fluid.get().getAmount(), false);
        }
        for (final ITypedIngredient<?> typed : slot.getAllIngredients().toList()) {
            // A gas of the Core, which a page lists in its sight glasses or its lines.
            if (typed.getIngredient() instanceof MatterStack gas) {
                return new PatternWorkbench.DataCell(StorageKey.matter(MatterState.GAS, gas.material()), gas.amount(),
                        false);
            }
            final Optional<IChemicalBridge.ChemicalAmount> chemical = ChemicalBridges.chemicalIngredient(typed.getIngredient());
            if (chemical.isPresent()) {
                final long amount = perTick ? chemical.get().amount() * PER_TICK_BASE_TICKS : chemical.get().amount();
                return new PatternWorkbench.DataCell(StorageKey.chemical(chemical.get().chemical()), amount, perTick);
            }
        }
        return null;
    }
}
