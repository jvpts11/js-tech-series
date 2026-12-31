/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.integration.jei;

import dev.jstech.core.JsCore;
import dev.jstech.core.client.multiblock.MultiblockShows;
import dev.jstech.core.client.recipeview.IKeepsViewersClear;
import dev.jstech.core.client.recipeview.IRecipeViewer;
import dev.jstech.core.client.recipeview.MultiblockRecipeViews;
import dev.jstech.core.client.recipeview.ProcessingRecipeViews;
import dev.jstech.core.client.recipeview.RecipeViewers;
import dev.jstech.core.client.recipeview.ViewKinds;
import dev.jstech.core.machine.ProcessingKind;
import dev.jstech.core.multipart.CoreSpaces;
import dev.jstech.core.multipart.MicroblockRecipes;
import dev.jstech.core.matter.MatterStack;
import dev.jstech.core.multipart.MicroblockShowcase;
import dev.jstech.core.progression.KnowledgeShapedRecipe;
import dev.jstech.core.progression.KnowledgeShapelessRecipe;
import dev.jstech.core.recipeview.RecipeViewKind;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.ingredients.IIngredientHelper;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.extensions.vanilla.crafting.IExtendableCraftingRecipeCategory;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IModIngredientRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import mezz.jei.api.registration.IVanillaCategoryExtensionRegistration;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * The Core's bridge to JEI, which finds it by its annotation and only when JEI is installed: every kind of recipe from
 * the Core's kit gets a category ({@link ViewKinds}), every mod's processing machines among them, with the blocks that
 * work them beside it and, for a machine, the "+" that moves a recipe into the open machine; every multiblock that can
 * be shown before it is built has its preview and materials; the
 * microblocks' rules are in the crafting category, one entry each going through every block; and every screen that
 * names areas to keep clear has the ingredient list kept off them. A mod that declares its machines, its
 * multiblocks and its screens the Core's way writes nothing for JEI of its own.
 */
@JeiPlugin
public final class CoreJeiPlugin implements IModPlugin {

    /* JEI as the Core's screens ask it, added to the viewers running once JEI is. */
    private static final IRecipeViewer VIEWER = new JeiViewer();

    @Nullable
    private static IJeiRuntime runtime;

    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath(JsCore.MODID, "jei_plugin");
    }

    /*
     * A microblock is one item for every shape, thickness and material: the list shows each one the creative tab does,
     * and a rule looked up is the same for them all.
     */
    @Override
    public void registerItemSubtypes(final ISubtypeRegistration registration) {
        registration.registerSubtypeInterpreter(CoreSpaces.MICROBLOCK.get(), new ISubtypeInterpreter<>() {
            @Override
            public @Nullable Object getSubtypeData(final ItemStack stack, final UidContext context) {
                return context == UidContext.Recipe ? null : MicroblockRecipes.pieceOf(stack);
            }

            @Override
            public String getLegacyStringSubtypeInfo(final ItemStack stack, final UidContext context) {
                final Object piece = getSubtypeData(stack, context);
                return piece == null ? "" : piece.toString();
            }
        });
    }

    /* The Core's gases among JEI's ingredients, each drawn as the Gas Cylinder painted for it. */
    @Override
    public void registerIngredients(final IModIngredientRegistration registration) {
        registration.register(GasIngredients.TYPE, GasIngredients.all(), new GasIngredients.Helper(),
                new GasIngredients.Renderer(), MatterStack.CODEC);
    }

    @Override
    public void registerCategories(final IRecipeCategoryRegistration registration) {
        final IGuiHelper gui = registration.getJeiHelpers().getGuiHelper();
        for (final RecipeViewKind<?> kind : ViewKinds.all()) {
            registration.addRecipeCategories(category(kind, gui));
        }
        registration.addRecipeCategories(new MultiblockCategory(gui));
    }

    /* The microblocks' rules in the crafting category, each one entry going through every block. */
    @Override
    public void registerVanillaCategoryExtensions(final IVanillaCategoryExtensionRegistration registration) {
        MicroblockShowcase.forget();
        final IExtendableCraftingRecipeCategory crafting = registration.getCraftingCategory();
        crafting.addExtension(MicroblockRecipes.SawCut.class,
                new MicroblockCraftingExtension<>(MicroblockShowcase.Rule.CUT));
        crafting.addExtension(MicroblockRecipes.Join.class,
                new MicroblockCraftingExtension<>(MicroblockShowcase.Rule.JOIN));
        crafting.addExtension(MicroblockRecipes.Facade.class,
                new MicroblockCraftingExtension<>(MicroblockShowcase.Rule.FACADE));
        // The crafting recipes that ask for knowledge, with a padlock while the player's team lacks it.
        crafting.addExtension(KnowledgeShapedRecipe.class, new KnowledgeCraftingExtension<>());
        crafting.addExtension(KnowledgeShapelessRecipe.class, new KnowledgeCraftingExtension<>());
    }

    @Override
    public void registerRecipes(final IRecipeRegistration registration) {
        final ClientLevel level = Minecraft.getInstance().level;
        if (level != null) {
            for (final RecipeViewKind<?> kind : ViewKinds.all()) {
                addRecipes(registration, kind, level);
            }
        }
        registration.addRecipes(MultiblockCategory.TYPE, MultiblockRecipeViews.entries());
    }

    @Override
    public void registerRecipeCatalysts(final IRecipeCatalystRegistration registration) {
        for (final RecipeViewKind<?> kind : ViewKinds.all()) {
            for (final ItemStack station : kind.workstations()) {
                registration.addRecipeCatalyst(station, DeclaredCategory.typeOf(kind));
            }
        }
        for (final ItemStack tool : MultiblockShows.tools()) {
            registration.addRecipeCatalyst(tool, MultiblockCategory.TYPE);
        }
    }

    /** The "+" that moves a recipe into the open machine, for every kind of machine. */
    @Override
    public void registerRecipeTransferHandlers(final IRecipeTransferRegistration registration) {
        for (final ProcessingKind kind : ProcessingRecipeViews.kinds()) {
            registration.addRecipeTransferHandler(new MachineTransferHandler(kind, registration.getTransferHelper()),
                    DeclaredCategory.holderType(kind.id()));
        }
    }

    @Override
    public void registerGuiHandlers(final IGuiHandlerRegistration registration) {
        registration.addGenericGuiContainerHandler(AbstractContainerScreen.class,
                new IGuiContainerHandler<AbstractContainerScreen<?>>() {
                    @Override
                    public List<Rect2i> getGuiExtraAreas(final AbstractContainerScreen<?> screen) {
                        return screen instanceof IKeepsViewersClear keeps ? keeps.areasKeptClear() : List.of();
                    }
                });
    }

    @Override
    public void onRuntimeAvailable(final IJeiRuntime jeiRuntime) {
        runtime = jeiRuntime;
        RecipeViewers.add(VIEWER);
    }

    @Override
    public void onRuntimeUnavailable() {
        runtime = null;
        RecipeViewers.remove(VIEWER);
    }

    /** How many recipes JEI shows under that kind of machine, or nothing while JEI is not running. */
    public static OptionalInt recipesShown(final ProcessingKind kind) {
        return recipesShown(kind.id());
    }

    /** How many of the Core's gases JEI lists among its ingredients, or nothing while it is not on. */
    public static OptionalInt gasesListed() {
        final IJeiRuntime running = runtime;
        return running == null ? OptionalInt.empty()
                : OptionalInt.of(running.getIngredientManager().getAllIngredients(GasIngredients.TYPE).size());
    }

    /** What JEI's search field holds, or nothing while JEI is not on. */
    public static Optional<String> searchText() {
        final IJeiRuntime running = runtime;
        return running == null ? Optional.empty() : Optional.of(running.getIngredientFilter().getFilterText());
    }

    /** How many recipes JEI shows under the kind of recipe whose id is {@code id}, or nothing while it is not on. */
    public static OptionalInt recipesShown(final ResourceLocation id) {
        final IJeiRuntime running = runtime;
        if (running == null) {
            return OptionalInt.empty();
        }
        final Optional<RecipeType<?>> type = running.getJeiHelpers().getRecipeType(id);
        if (type.isEmpty()) {
            return OptionalInt.of(0);
        }
        final long count = running.getRecipeManager().createRecipeLookup(type.get()).get().count();
        return OptionalInt.of((int) Math.min(count, Integer.MAX_VALUE));
    }

    /** Opens JEI's recipe screen on the recipes of that kind of machine; false while JEI is not running. */
    public static boolean showRecipes(final ProcessingKind kind) {
        return showRecipes(kind.id());
    }

    /** Opens JEI's recipe screen on the kind of recipe whose id is {@code id}; false while JEI has none of it. */
    public static boolean showRecipes(final ResourceLocation id) {
        final IJeiRuntime running = runtime;
        if (running == null) {
            return false;
        }
        final Optional<RecipeType<?>> type = running.getJeiHelpers().getRecipeType(id);
        type.ifPresent(found -> running.getRecipesGui().showTypes(List.of(found)));
        return type.isPresent();
    }

    /** How many multiblocks JEI shows, or nothing while JEI is not running. */
    public static OptionalInt multiblocksShown() {
        final IJeiRuntime running = runtime;
        if (running == null) {
            return OptionalInt.empty();
        }
        final long count = running.getRecipeManager().createRecipeLookup(MultiblockCategory.TYPE).get().count();
        return OptionalInt.of((int) Math.min(count, Integer.MAX_VALUE));
    }

    /** Opens JEI's recipe screen on the multiblocks; false while JEI is not running. */
    public static boolean showMultiblocks() {
        final IJeiRuntime running = runtime;
        if (running == null) {
            return false;
        }
        running.getRecipesGui().showTypes(List.of(MultiblockCategory.TYPE));
        return true;
    }

    /** Opens JEI's recipe screen on what makes {@code stack}; false before JEI is running. */
    public static boolean showRecipesOf(final ItemStack stack) {
        final IJeiRuntime running = runtime;
        if (running == null) {
            return false;
        }
        running.getRecipesGui().show(running.getJeiHelpers().getFocusFactory()
                .createFocus(RecipeIngredientRole.OUTPUT, VanillaTypes.ITEM_STACK, stack));
        return true;
    }

    /** Opens JEI on the recipes of the processing machines of {@code kind}; whether JEI was there to open. */
    public static boolean showRecipesOf(final ProcessingKind kind) {
        return showRecipes(kind.id());
    }

    /** Opens JEI's recipe screen on what {@code stack} goes into; false before JEI is running. */
    public static boolean showUsesOf(final ItemStack stack) {
        final IJeiRuntime running = runtime;
        if (running == null) {
            return false;
        }
        running.getRecipesGui().show(running.getJeiHelpers().getFocusFactory()
                .createFocus(RecipeIngredientRole.INPUT, VanillaTypes.ITEM_STACK, stack));
        return true;
    }

    /**
     * What JEI lists under {@code id} that is neither an item nor a fluid, a gas of the Core or another mod's
     * chemical, for a mod's own screen to say what is under the pointer; none for one it does not list. Asked of
     * JEI's own lists, so whichever mod keeps chemicals is never named here.
     */
    public static Optional<ITypedIngredient<?>> substance(final ResourceLocation id) {
        final IJeiRuntime running = runtime;
        if (running == null) {
            return Optional.empty();
        }
        final IIngredientManager all = running.getIngredientManager();
        for (final IIngredientType<?> type : all.getRegisteredIngredientTypes()) {
            if (type != VanillaTypes.ITEM_STACK && type != NeoForgeTypes.FLUID_STACK) {
                final ITypedIngredient<?> found = listed(all, type, id);
                if (found != null) {
                    return Optional.of(found);
                }
            }
        }
        return Optional.empty();
    }

    /** Narrows JEI's ingredient list to what the words find, as typing them in its search does (client tests do). */
    public static boolean search(final String words) {
        final IJeiRuntime running = runtime;
        if (running == null) {
            return false;
        }
        running.getIngredientFilter().setFilterText(words);
        return true;
    }

    /* The one of a type of ingredient JEI lists under that id, or null. */
    @Nullable
    private static <V> ITypedIngredient<V> listed(final IIngredientManager all, final IIngredientType<V> type,
                                                  final ResourceLocation id) {
        final IIngredientHelper<V> helper = all.getIngredientHelper(type);
        for (final ITypedIngredient<V> one : all.getAllTypedIngredients(type)) {
            if (id.equals(helper.getResourceLocation(one.getIngredient()))) {
                return one;
            }
        }
        return null;
    }

    /* A kind's category, each page as large as the kind says for the recipes the player's game was sent. */
    private static <T> DeclaredCategory<T> category(final RecipeViewKind<T> kind, final IGuiHelper gui) {
        final ClientLevel level = Minecraft.getInstance().level;
        final List<T> recipes = level == null ? List.of() : kind.recipes(level);
        return new DeclaredCategory<>(kind, gui, kind.size(recipes));
    }

    private static <T> void addRecipes(final IRecipeRegistration registration, final RecipeViewKind<T> kind,
                                       final ClientLevel level) {
        registration.addRecipes(DeclaredCategory.typeOf(kind), kind.recipes(level));
    }

    /* JEI as the Core's screens ask it: its recipe screen first, then its ingredient list and its bookmarks. */
    private static final class JeiViewer implements IRecipeViewer {

        @Override
        public boolean showRecipesOf(final ItemStack stack) {
            return CoreJeiPlugin.showRecipesOf(stack);
        }

        @Override
        public boolean showUsesOf(final ItemStack stack) {
            return CoreJeiPlugin.showUsesOf(stack);
        }

        /* The kinds of recipe the machine is the catalyst of, which JEI shows for a catalyst's focus. */
        @Override
        public boolean showRecipesMadeIn(final ItemStack machine) {
            final IJeiRuntime running = runtime;
            if (running == null) {
                return false;
            }
            running.getRecipesGui().show(running.getJeiHelpers().getFocusFactory()
                    .createFocus(RecipeIngredientRole.CATALYST, VanillaTypes.ITEM_STACK, machine));
            return true;
        }

        @Override
        public ItemStack hovered() {
            final IJeiRuntime running = runtime;
            if (running == null) {
                return ItemStack.EMPTY;
            }
            final Optional<ItemStack> inRecipe = running.getRecipesGui().getIngredientUnderMouse(
                    VanillaTypes.ITEM_STACK);
            if (inRecipe.isPresent()) {
                return inRecipe.get();
            }
            final ItemStack listed = running.getIngredientListOverlay().getIngredientUnderMouse(
                    VanillaTypes.ITEM_STACK);
            if (listed != null) {
                return listed;
            }
            final ItemStack bookmarked = running.getBookmarkOverlay().getIngredientUnderMouse(VanillaTypes.ITEM_STACK);
            return bookmarked == null ? ItemStack.EMPTY : bookmarked;
        }

        /* The ingredient list's search box has the keyboard. */
        @Override
        public boolean typing() {
            final IJeiRuntime running = runtime;
            return running != null && running.getIngredientListOverlay().hasKeyboardFocus();
        }
    }
}
