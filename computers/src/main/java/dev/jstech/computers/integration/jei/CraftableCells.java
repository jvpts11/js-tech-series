/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration.jei;

import dev.jstech.computers.client.os.NetworkCraftables;
import dev.jstech.computers.client.os.PatternStudioApp;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.text.GameText;
import java.util.ArrayList;
import java.util.List;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotView;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.transfer.IRecipeTransferError;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/**
 * The cells of a recipe whose thing the network of the computer on screen can craft, marked green while the player
 * points at the viewer's transfer button, as AE2's terminals mark what their network crafts. It only marks: the recipe
 * still goes to the Pattern Studio when the button is pressed.
 */
final class CraftableCells implements IRecipeTransferError {

    private final List<IRecipeSlotView> cells;

    private CraftableCells(final List<IRecipeSlotView> cells) {
        this.cells = List.copyOf(cells);
    }

    /**
     * The mark for {@code view}'s inputs the network of the computer {@code studio} runs on crafts, or null when it
     * crafts none of them; the computer is asked for its catalogue as the viewer asks, so what is marked stays fresh.
     */
    @Nullable
    static IRecipeTransferError of(final PatternStudioApp studio, final IRecipeSlotsView view) {
        NetworkCraftables.askFor(studio.host(), studio.monitorPos());
        final List<IRecipeSlotView> crafted = new ArrayList<>();
        for (final IRecipeSlotView cell : view.getSlotViews(RecipeIngredientRole.INPUT)) {
            final boolean item = cell.getItemStacks().anyMatch(stack -> !stack.isEmpty()
                    && NetworkCraftables.crafts(StorageKey.of(stack)));
            final boolean fluid = cell.getIngredients(NeoForgeTypes.FLUID_STACK).anyMatch(stack -> !stack.isEmpty()
                    && NetworkCraftables.crafts(StorageKey.of(stack)));
            if (item || fluid) {
                crafted.add(cell);
            }
        }
        return crafted.isEmpty() ? null : new CraftableCells(crafted);
    }

    /** A mark, never a refusal: the button stays pressable. */
    @Override
    public Type getType() {
        return Type.COSMETIC;
    }

    /* The button keeps its own look: the mark is on the cells, not an orange wash over the button. */
    @Override
    public int getButtonHighlightColor() {
        return 0;
    }

    /* The button's own words, which a mark would otherwise empty, and a line saying what the green means. */
    @Override
    public void getTooltip(final ITooltipBuilder tooltip) {
        tooltip.add(Component.translatable("jei.tooltip.transfer"));
        tooltip.add(Component.literal(GameText.resolve(JeiTexts.CRAFTABLE_CELLS)));
    }

    /* Nothing is missing for the mark's sake, so the recipes are sorted as though there were no mark at all. */
    @Override
    public int getMissingCountHint() {
        return 0;
    }

    @Override
    public void showError(final GuiGraphics graphics, final int mouseX, final int mouseY,
                          final IRecipeSlotsView recipeSlotsView, final int recipeX, final int recipeY) {
        graphics.pose().pushPose();
        graphics.pose().translate(recipeX, recipeY, 0.0F);
        for (final IRecipeSlotView cell : this.cells) {
            cell.drawHighlight(graphics, NetworkCraftables.mark());
        }
        graphics.pose().popPose();
    }
}
