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
import dev.jstech.computers.crafting.PatternWorkbench;
import dev.jstech.computers.integration.jei.logic.PatternGridFiller;
import dev.jstech.computers.integration.jei.payload.SetPatternPayload;
import dev.jstech.computers.menu.DesktopMenu;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.text.GameText;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.gui.ingredient.IRecipeSlotView;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.transfer.IRecipeTransferError;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandler;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandlerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

/**
 * Transfers a crafting recipe from the viewer into the Pattern Studio's bench when the player clicks the
 * viewer's transfer button with the Studio in front. Collects the input slots in display order, lays them on
 * the fixed 3x3 grid and sends them to the server, which owns the workbench.
 */
public final class StudioBenchTransferHandler
        implements IRecipeTransferHandler<DesktopMenu, RecipeHolder<CraftingRecipe>> {

    private final IRecipeTransferHandlerHelper helper;

    StudioBenchTransferHandler(final IRecipeTransferHandlerHelper helper) {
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
    public RecipeType<RecipeHolder<CraftingRecipe>> getRecipeType() {
        return RecipeTypes.CRAFTING;
    }

    @Override
    public @Nullable IRecipeTransferError transferRecipe(final DesktopMenu container,
                                                         final RecipeHolder<CraftingRecipe> recipe,
                                                         final IRecipeSlotsView recipeSlotsView, final Player player,
                                                         final boolean maxTransfer, final boolean doTransfer) {
        final ParadoxApp plan = JscJeiPlugin.planInFront(container);
        if (plan != null) {
            if (doTransfer) {
                final ItemStack made = recipe.value().getResultItem(player.level().registryAccess());
                plan.addRecipe(recipe.id().toString(), List.of(), made.isEmpty() ? List.of()
                        : List.of(new PatternWorkbench.DataCell(StorageKey.of(made), made.getCount(), false)),
                        List.of());
            }
            return null;
        }
        final PatternStudioApp studio = PatternStudioApp.active();
        if (studio == null || !JscJeiPlugin.studioInFront(container)) {
            return helper.createUserErrorWithTooltip(GameText.component(JeiTexts.OPEN_STUDIO));
        }
        if (!doTransfer) {
            // A ghost draft has no missing-items error; pointed at, the button marks green what the network crafts.
            return CraftableCells.of(studio, recipeSlotsView);
        }
        final List<IRecipeSlotView> inputSlots = recipeSlotsView.getSlotViews(RecipeIngredientRole.INPUT);
        final List<ItemStack> ingredients = inputSlots.stream()
                .map(slot -> slot.getItemStacks().filter(s -> !s.isEmpty()).findFirst().orElse(ItemStack.EMPTY))
                .toList();
        final List<ItemStack> grid = PatternGridFiller.fillGrid(ingredients, ItemStack.EMPTY);
        // An id past what the payload carries goes as none: the cells still come over, only the tags are not marked.
        final String id = recipe.id().toString();
        PacketDistributor.sendToServer(new SetPatternPayload(studio.host(), studio.monitorPos(), grid,
                id.length() > SetPatternPayload.MAX_ID ? "" : id));
        studio.showTab(PatternStudioApp.TAB_BENCH);
        return null;
    }
}
