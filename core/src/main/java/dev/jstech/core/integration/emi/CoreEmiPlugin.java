/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.integration.emi;

import com.mojang.blaze3d.platform.Window;
import dev.emi.emi.api.EmiApi;
import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.render.EmiRenderable;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.stack.EmiStackInteraction;
import dev.emi.emi.api.widget.Bounds;
import dev.jstech.core.JsCore;
import dev.jstech.core.client.multiblock.MultiblockShows;
import dev.jstech.core.client.recipeview.IKeepsViewersClear;
import dev.jstech.core.client.recipeview.IRecipeViewer;
import dev.jstech.core.client.recipeview.MultiblockEntry;
import dev.jstech.core.client.recipeview.MultiblockRecipeViews;
import dev.jstech.core.client.recipeview.RecipeViewers;
import dev.jstech.core.client.recipeview.ViewKinds;
import dev.jstech.core.machine.Machines;
import dev.jstech.core.machine.ProcessingKind;
import dev.jstech.core.multiblock.MultiblockViewTexts;
import dev.jstech.core.multipart.MicroblockShowcase;
import dev.jstech.core.jstechseries.cylinder.GasMarking;
import dev.jstech.core.material.Material;
import dev.jstech.core.progression.IKnowledgeGated;
import dev.jstech.core.recipeview.RecipeViewKind;
import dev.jstech.core.text.GameText;
import java.util.List;
import java.util.OptionalInt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import org.jetbrains.annotations.Nullable;

/**
 * The Core's bridge to EMI, which finds it by its annotation and only when EMI is installed: the same as the bridge to
 * JEI, a category for every kind of recipe from the Core's kit ({@link ViewKinds}), every mod's processing machines
 * among them, with the blocks that work them as its workstations, the fill button that
 * moves a recipe into the open machine, one for every multiblock that can be shown before it is built, the
 * microblocks' rules as one crafting recipe each going through every block, and the areas screens name kept clear of
 * EMI's lists.
 */
@EmiEntrypoint
public final class CoreEmiPlugin implements EmiPlugin {

    /* The id of the multiblocks' category, the same as JEI's. */
    private static final ResourceLocation MULTIBLOCKS = ResourceLocation.fromNamespaceAndPath(JsCore.MODID,
            "multiblocks");
    /* EMI as the Core's screens ask it, added to the viewers running once EMI reads its plugins. */
    private static final IRecipeViewer VIEWER = new EmiViewer();
    /* How much of a gas the list shows, a bucket's worth. */
    private static final long GAS_LISTED = 1_000L;

    @Override
    public void register(final EmiRegistry registry) {
        RecipeViewers.add(VIEWER);
        // The Core's gases among EMI's stacks, each drawn as the Gas Cylinder painted for it.
        for (final Material gas : GasMarking.gases()) {
            registry.addEmiStack(new GasEmiStack(gas, GAS_LISTED));
        }
        final Level level = Minecraft.getInstance().level;
        for (final RecipeViewKind<?> kind : ViewKinds.all()) {
            addKind(registry, kind, level);
        }
        final List<ItemStack> tools = MultiblockShows.tools();
        final EmiRecipeCategory multiblocks = new NamedCategory(MULTIBLOCKS,
                tools.isEmpty() ? EmiStack.of(Items.BRICKS) : EmiStack.of(tools.getFirst()));
        registry.addCategory(multiblocks);
        for (final ItemStack tool : tools) {
            registry.addWorkstation(multiblocks, EmiStack.of(tool));
        }
        for (final MultiblockEntry entry : MultiblockRecipeViews.entries()) {
            registry.addRecipe(new MultiblockEmiRecipe(multiblocks, entry));
        }
        // The microblocks' rules, each one crafting recipe going through every block.
        MicroblockShowcase.forget();
        for (final MicroblockShowcase.Rule rule : MicroblockShowcase.Rule.values()) {
            if (!MicroblockShowcase.frames(rule).isEmpty()) {
                registry.addRecipe(new MicroblockEmiRecipe(rule));
            }
        }
        // The crafting recipes that ask for knowledge, with a padlock while the player's team lacks it, in place of the
        // plain crafting recipe EMI may make of them.
        final RegistryAccess registries = Minecraft.getInstance().level == null ? RegistryAccess.EMPTY
                : Minecraft.getInstance().level.registryAccess();
        for (final RecipeHolder<CraftingRecipe> holder
                : registry.getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING)) {
            if (holder.value() instanceof IKnowledgeGated) {
                registry.removeRecipes(holder.id());
                registry.addRecipe(new KnowledgeEmiRecipe(holder, registries));
            }
        }
        registry.addRecipeHandler(Machines.MENU.get(), new MachineRecipeHandler());
        registry.addGenericExclusionArea((screen, areas) -> {
            if (screen instanceof IKeepsViewersClear keeps) {
                for (final Rect2i area : keeps.areasKeptClear()) {
                    areas.accept(new Bounds(area.getX(), area.getY(), area.getWidth(), area.getHeight()));
                }
            }
        });
    }

    /** How many recipes EMI shows under that kind of machine, or nothing before EMI has read them. */
    public static OptionalInt recipesShown(final ProcessingKind kind) {
        return recipesShown(kind.id());
    }

    /** How many recipes EMI shows under the kind of recipe whose id is {@code id}, or nothing before it read them. */
    public static OptionalInt recipesShown(final ResourceLocation id) {
        final EmiRecipeCategory category = categoryOf(id);
        return category == null ? OptionalInt.empty()
                : OptionalInt.of(EmiApi.getRecipeManager().getRecipes(category).size());
    }

    /** Opens EMI's recipe screen on the recipes of that kind of machine; false before EMI has read them. */
    public static boolean showRecipes(final ProcessingKind kind) {
        return showRecipes(kind.id());
    }

    /** Opens EMI's recipe screen on the kind of recipe whose id is {@code id}; false before EMI has read it. */
    public static boolean showRecipes(final ResourceLocation id) {
        final EmiRecipeCategory category = categoryOf(id);
        if (category == null) {
            return false;
        }
        EmiApi.displayRecipeCategory(category);
        return true;
    }

    /** How many multiblocks EMI shows, or nothing before EMI has read them. */
    public static OptionalInt multiblocksShown() {
        final EmiRecipeCategory category = categoryOf(MULTIBLOCKS);
        return category == null ? OptionalInt.empty()
                : OptionalInt.of(EmiApi.getRecipeManager().getRecipes(category).size());
    }

    /** Opens EMI's recipe screen on the multiblocks; false before EMI has read them. */
    public static boolean showMultiblocks() {
        final EmiRecipeCategory category = categoryOf(MULTIBLOCKS);
        if (category == null) {
            return false;
        }
        EmiApi.displayRecipeCategory(category);
        return true;
    }

    /** Opens EMI's recipe screen on what makes {@code stack}. */
    public static boolean showRecipesOf(final ItemStack stack) {
        EmiApi.displayRecipes(EmiStack.of(stack));
        return true;
    }

    /** Opens EMI's recipe screen on what {@code stack} goes into. */
    public static boolean showUsesOf(final ItemStack stack) {
        EmiApi.displayUses(EmiStack.of(stack));
        return true;
    }

    /**
     * What EMI lists under {@code id} that is neither an item nor a fluid, a gas of the Core or another mod's
     * chemical, for a mod's own screen to say what is under the pointer; empty for one it does not list. Asked of
     * EMI's own list, so whichever mod keeps chemicals is never named here.
     */
    public static EmiStack substance(final ResourceLocation id) {
        for (final EmiStack stack : EmiApi.getIndexStacks()) {
            if (!(stack.getKey() instanceof Item) && !(stack.getKey() instanceof Fluid) && id.equals(stack.getId())) {
                return stack.copy();
            }
        }
        return EmiStack.EMPTY;
    }

    /** Narrows EMI's list to what the words find, as typing them in its search does (client tests do). */
    public static boolean search(final String words) {
        EmiApi.setSearchText(words);
        return true;
    }

    /** Opens EMI on the recipes of the processing machines of {@code kind}; whether it has a category for them. */
    public static boolean showRecipesOf(final ProcessingKind kind) {
        return showRecipes(kind.id());
    }

    @Nullable
    private static EmiRecipeCategory categoryOf(final ResourceLocation id) {
        for (final EmiRecipeCategory category : EmiApi.getRecipeManager().getCategories()) {
            if (category.getId().equals(id)) {
                return category;
            }
        }
        return null;
    }

    /* EMI as the Core's screens ask it: what the pointer is over in its own lists and screens, never a game slot. */
    private static final class EmiViewer implements IRecipeViewer {

        /* Whether a failure of EMI's was written to the log already: it would repeat every frame. */
        private boolean toldFailure;

        @Override
        public boolean showRecipesOf(final ItemStack stack) {
            return CoreEmiPlugin.showRecipesOf(stack);
        }

        @Override
        public boolean showUsesOf(final ItemStack stack) {
            return CoreEmiPlugin.showUsesOf(stack);
        }

        /*
         * Where the pointer is now, in the screen's scaled pixels, rather than where EMI last drew it. EMI asks the
         * other viewers' bridges too, and its bridge to JEI throws while JEI's runtime is down (as a resource reload
         * takes it down): this is asked every frame a screen is drawn, so that reads as nothing under the pointer, not
         * as a crash.
         */
        @Override
        public ItemStack hovered() {
            final Minecraft minecraft = Minecraft.getInstance();
            final Window window = minecraft.getWindow();
            final int x = (int) (minecraft.mouseHandler.xpos() * window.getGuiScaledWidth() / window.getScreenWidth());
            final int y = (int) (minecraft.mouseHandler.ypos() * window.getGuiScaledHeight()
                    / window.getScreenHeight());
            final EmiStackInteraction under;
            try {
                under = EmiApi.getHoveredStack(x, y, false);
            } catch (final RuntimeException failed) {
                if (!toldFailure) {
                    toldFailure = true;
                    JsCore.LOGGER.warn("EMI could not say what is under the pointer; read as nothing", failed);
                }
                return ItemStack.EMPTY;
            }
            if (under.isEmpty()) {
                return ItemStack.EMPTY;
            }
            for (final EmiStack stack : under.getStack().getEmiStacks()) {
                final ItemStack item = stack.getItemStack();
                if (!item.isEmpty()) {
                    return item;
                }
            }
            return ItemStack.EMPTY;
        }
    }

    /* A kind's category with its workstations and its recipes, each page as large as the kind says. */
    private static <T> void addKind(final EmiRegistry registry, final RecipeViewKind<T> kind,
                                    @Nullable final Level level) {
        final ItemStack shown = kind.icon();
        final EmiRecipeCategory category = new KindCategory(kind, shown.isEmpty() ? EmiStack.EMPTY
                : EmiStack.of(shown));
        registry.addCategory(category);
        for (final ItemStack station : kind.workstations()) {
            registry.addWorkstation(category, EmiStack.of(station));
        }
        if (level == null) {
            return;
        }
        final List<T> recipes = kind.recipes(level);
        final RecipeViewKind.Size size = kind.size(recipes);
        for (final T recipe : recipes) {
            registry.addRecipe(new DeclaredEmiRecipe<>(category, kind, recipe, size,
                    pageId(kind.idOf(recipe), level)));
        }
    }

    /*
     * The id EMI knows a page by: its recipe's own, or, for a page no recipe of the game holds, one that opens with a
     * slash, as EMI asks of a page made up by a mod.
     */
    private static @Nullable ResourceLocation pageId(final @Nullable ResourceLocation id, final Level level) {
        return id == null || level.getRecipeManager().byKey(id).isPresent() ? id : id.withPrefix("/");
    }

    /* A kind's category, named as the kind is rather than by EMI's own key for it. */
    private static final class KindCategory extends EmiRecipeCategory {

        private final RecipeViewKind<?> kind;

        private KindCategory(final RecipeViewKind<?> kind, final EmiRenderable icon) {
            super(kind.id(), icon);
            this.kind = kind;
        }

        @Override
        public Component getName() {
            return GameText.component(kind.title());
        }
    }

    /* The multiblocks' category, named by the Core's own words rather than by EMI's key for it. */
    private static final class NamedCategory extends EmiRecipeCategory {

        private NamedCategory(final ResourceLocation id, final EmiRenderable icon) {
            super(id, icon);
        }

        @Override
        public Component getName() {
            return GameText.component(MultiblockViewTexts.CATEGORY);
        }
    }
}
