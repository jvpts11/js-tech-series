/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration.emi;

import dev.emi.emi.api.recipe.EmiPlayerInventory;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.VanillaEmiRecipeCategories;
import dev.emi.emi.api.recipe.handler.EmiCraftContext;
import dev.emi.emi.api.recipe.handler.EmiRecipeHandler;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.Bounds;
import dev.emi.emi.api.widget.SlotWidget;
import dev.emi.emi.api.widget.Widget;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.NetworkCraftables;
import dev.jstech.computers.client.os.ParadoxApp;
import dev.jstech.computers.client.os.PatternStudioApp;
import dev.jstech.computers.crafting.OutputChance;
import dev.jstech.computers.crafting.PatternWorkbench;
import dev.jstech.computers.integration.jei.JeiTexts;
import dev.jstech.computers.integration.jei.logic.PatternGridFiller;
import dev.jstech.computers.integration.jei.payload.SetPatternPayload;
import dev.jstech.computers.integration.jei.payload.SetProcessingPatternPayload;
import dev.jstech.computers.menu.DesktopMenu;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.chemical.ChemicalBridges;
import dev.jstech.core.material.Material;
import dev.jstech.core.material.MatterState;
import dev.jstech.core.recipeview.RecipeViews;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * EMI's fill button over a desktop whose front window is the Pattern Studio: a crafting recipe lands on the Studio's
 * bench, any other in its machine draft, each input and output a cell with its amount, as the button of the bridge to
 * JEI does. Pointed at, it marks green what the computer's network can craft; with no Studio in front it says to open
 * it. Over a plan of Visual Paradox, the recipe becomes a step of the plan instead.
 */
final class StudioRecipeHandler implements EmiRecipeHandler<DesktopMenu> {

    /* The player's own stacks, read here: EMI's own reading of them asks this handler, and would go round for ever. */
    @Override
    public EmiPlayerInventory getInventory(final AbstractContainerScreen<DesktopMenu> screen) {
        final Player player = Minecraft.getInstance().player;
        if (player == null) {
            return new EmiPlayerInventory(List.of());
        }
        final List<EmiStack> stacks = new ArrayList<>();
        for (final ItemStack stack : player.getInventory().items) {
            stacks.add(EmiStack.of(stack));
        }
        return new EmiPlayerInventory(stacks);
    }

    @Override
    public boolean supportsRecipe(final EmiRecipe recipe) {
        return recipe.getCategory() != VanillaEmiRecipeCategories.INFO && !recipe.getOutputs().isEmpty();
    }

    /* The button is there on every recipe, saying to open the Studio when it is not in front. */
    @Override
    public boolean alwaysDisplaySupport(final EmiRecipe recipe) {
        return true;
    }

    @Override
    public boolean canCraft(final EmiRecipe recipe, final EmiCraftContext<DesktopMenu> context) {
        return studio(context) != null || plan(context) != null;
    }

    @Override
    public boolean craft(final EmiRecipe recipe, final EmiCraftContext<DesktopMenu> context) {
        final ParadoxApp plan = plan(context);
        if (plan != null) {
            toPlan(plan, recipe);
            Minecraft.getInstance().setScreen(context.getScreen());
            return true;
        }
        final PatternStudioApp studio = studio(context);
        if (studio == null) {
            return false;
        }
        if (recipe.getCategory() == VanillaEmiRecipeCategories.CRAFTING) {
            toBench(studio, recipe);
        } else {
            toMachine(studio, recipe);
        }
        Minecraft.getInstance().setScreen(context.getScreen());
        return true;
    }

    @Override
    public List<ClientTooltipComponent> getTooltip(final EmiRecipe recipe,
                                                   final EmiCraftContext<DesktopMenu> context) {
        if (plan(context) != null) {
            return line(JeiTexts.ADD_TO_PLAN);
        }
        final PatternStudioApp studio = studio(context);
        if (studio == null) {
            return line(JeiTexts.OPEN_STUDIO);
        }
        NetworkCraftables.askFor(studio.host(), studio.monitorPos());
        return recipe.getInputs().stream().anyMatch(StudioRecipeHandler::crafted) ? line(JeiTexts.CRAFTABLE_CELLS)
                : List.of();
    }

    /* The mark goes on the cells whose thing the network crafts; nothing is ever missing for a draft. */
    @Override
    public void render(final EmiRecipe recipe, final EmiCraftContext<DesktopMenu> context,
                       final List<Widget> widgets, final GuiGraphics graphics) {
        if (studio(context) == null) {
            return;
        }
        for (final Widget widget : widgets) {
            if (widget instanceof SlotWidget slot && slot.getRecipe() == null && crafted(slot.getStack())) {
                final Bounds at = slot.getBounds();
                graphics.fill(at.x(), at.y(), at.right(), at.bottom(), NetworkCraftables.mark());
            }
        }
    }

    private static List<ClientTooltipComponent> line(final TextKey text) {
        return List.of(ClientTooltipComponent.create(GameText.component(text).getVisualOrderText()));
    }

    /* The Studio of the desktop the recipe is filled over, when it is the front window; or null. */
    @Nullable
    private static PatternStudioApp studio(final EmiCraftContext<DesktopMenu> context) {
        final PatternStudioApp studio = PatternStudioApp.active();
        final AbstractContainerScreen<DesktopMenu> screen = context.getScreen();
        return studio != null && screen instanceof DesktopScreen desktop && desktop.isFront(studio) ? studio : null;
    }

    /* The Visual Paradox in front of that desktop with a plan open in it, or null. */
    @Nullable
    private static ParadoxApp plan(final EmiCraftContext<DesktopMenu> context) {
        final AbstractContainerScreen<DesktopMenu> screen = context.getScreen();
        return screen instanceof DesktopScreen desktop ? ParadoxApp.planning(desktop) : null;
    }

    private static void toPlan(final ParadoxApp plan, final EmiRecipe recipe) {
        final List<PatternWorkbench.DataCell> gives = new ArrayList<>();
        final List<Integer> chances = new ArrayList<>();
        for (final EmiStack made : recipe.getOutputs()) {
            final PatternWorkbench.DataCell cell = cellOf(made);
            if (cell != null) {
                gives.add(cell);
                chances.add(OutputChance.percentOf(made.getChance()));
            }
        }
        final ResourceLocation id = recipe.getBackingRecipe() == null ? recipe.getId() : recipe.getBackingRecipe().id();
        plan.addRecipe(id == null ? "" : id.toString(), cells(recipe.getInputs()), gives, chances);
    }

    private static boolean crafted(final EmiIngredient ingredient) {
        for (final EmiStack stack : ingredient.getEmiStacks()) {
            final StorageKey key = keyOf(stack);
            if (key != null && NetworkCraftables.crafts(key)) {
                return true;
            }
        }
        return false;
    }

    private static void toBench(final PatternStudioApp studio, final EmiRecipe recipe) {
        final List<ItemStack> ingredients = recipe.getInputs().stream().map(StudioRecipeHandler::item).toList();
        final List<ItemStack> grid = PatternGridFiller.fillGrid(ingredients, ItemStack.EMPTY);
        // An id past what the payload carries goes as none: the cells still come over, only the tags are not marked.
        final String id = recipe.getBackingRecipe() == null ? "" : recipe.getBackingRecipe().id().toString();
        PacketDistributor.sendToServer(new SetPatternPayload(studio.host(), studio.monitorPos(), grid,
                id.length() > SetPatternPayload.MAX_ID ? "" : id));
        studio.showTab(PatternStudioApp.TAB_BENCH);
    }

    private static void toMachine(final PatternStudioApp studio, final EmiRecipe recipe) {
        final List<PatternWorkbench.DataCell> inputs = cells(recipe.getInputs());
        final List<PatternWorkbench.DataCell> outputs = new ArrayList<>();
        final List<Integer> chances = new ArrayList<>();
        for (final EmiStack made : recipe.getOutputs()) {
            final PatternWorkbench.DataCell cell = cellOf(made);
            if (cell != null && outputs.size() < PatternWorkbench.PROC_GRID) {
                outputs.add(cell);
                chances.add(OutputChance.percentOf(made.getChance()));
            }
        }
        /*
         * What the recipe needs in the machine and never uses up, a mask or a mould, comes after its inputs, as a tool
         * each job lends the machine. Only a recipe of the series' own pages has such a thing: another mod's lists as
         * catalysts the machines and tanks that can run it.
         */
        final List<Integer> tools = new ArrayList<>();
        for (final PatternWorkbench.DataCell tool : ownPage(recipe) ? cells(recipe.getCatalysts())
                : List.<PatternWorkbench.DataCell>of()) {
            if (inputs.size() < PatternWorkbench.PROC_GRID) {
                tools.add(inputs.size());
                inputs.add(tool);
            }
        }
        PacketDistributor.sendToServer(new SetProcessingPatternPayload(studio.host(), studio.monitorPos(), inputs,
                outputs, chances, tools));
        studio.showTab(PatternStudioApp.TAB_MACHINE);
    }

    /* Whether {@code recipe} is one of the pages J's Core declares for the series. */
    private static boolean ownPage(final EmiRecipe recipe) {
        return RecipeViews.declared().stream().anyMatch(kind -> kind.id().equals(recipe.getCategory().getId()));
    }

    /* A cell for each ingredient that is something, in order, as many as the Studio's grid holds. */
    private static List<PatternWorkbench.DataCell> cells(final List<EmiIngredient> ingredients) {
        final List<PatternWorkbench.DataCell> cells = new ArrayList<>();
        for (final EmiIngredient ingredient : ingredients) {
            final PatternWorkbench.DataCell cell = cellOf(ingredient);
            if (cell != null && cells.size() < PatternWorkbench.PROC_GRID) {
                cells.add(cell);
            }
        }
        return cells;
    }

    /*
     * The first thing {@code ingredient} stands for that is stored, with the ingredient's amount. A chemical metered by
     * the tick is listed by EMI with what the whole recipe takes of it already.
     */
    @Nullable
    private static PatternWorkbench.DataCell cellOf(final EmiIngredient ingredient) {
        for (final EmiStack stack : ingredient.getEmiStacks()) {
            final StorageKey key = keyOf(stack);
            if (key != null) {
                return new PatternWorkbench.DataCell(key, Math.max(1L, ingredient.getAmount()), false);
            }
        }
        return null;
    }

    /* What {@code stack} is among the things a network stores: an item, a liquid, a gas of the Core's or a chemical. */
    @Nullable
    private static StorageKey keyOf(final EmiStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        return switch (stack.getKey()) {
            case final Item item -> StorageKey.of(stack.getItemStack());
            case final Fluid fluid -> StorageKey.of(new FluidStack(BuiltInRegistries.FLUID.wrapAsHolder(fluid),
                    FluidType.BUCKET_VOLUME, stack.getComponentChanges()));
            case final Material gas -> StorageKey.matter(MatterState.GAS, gas);
            default -> ChemicalBridges.exists(stack.getId()) ? StorageKey.chemical(stack.getId()) : null;
        };
    }

    private static ItemStack item(final EmiIngredient ingredient) {
        for (final EmiStack stack : ingredient.getEmiStacks()) {
            if (!stack.isEmpty() && stack.getKey() instanceof Item) {
                return stack.getItemStack();
            }
        }
        return ItemStack.EMPTY;
    }
}
