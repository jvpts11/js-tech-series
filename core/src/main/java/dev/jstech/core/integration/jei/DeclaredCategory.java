/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.integration.jei;

import dev.jstech.core.client.recipeview.RecipeFaces;
import dev.jstech.core.client.recipeview.ViewKinds;
import dev.jstech.core.material.MatterState;
import dev.jstech.core.matter.MatterStack;
import dev.jstech.core.recipeview.RecipeView;
import dev.jstech.core.recipeview.RecipeViewKind;
import dev.jstech.core.text.GameText;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.ingredients.IIngredientRenderer;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.jetbrains.annotations.Nullable;

/**
 * A kind of recipe from the Core's kit, in JEI: under the kind's title, with its workstations beside it, each page
 * laid out by the kind ({@link RecipeView}) and drawn with JEI's own slots, arrow and text.
 *
 * @param <T> what one recipe is
 */
final class DeclaredCategory<T> implements IRecipeCategory<T> {

    private final RecipeViewKind<T> kind;
    private final RecipeType<T> type;
    private final IDrawable icon;
    private final RecipeViewKind.Size size;
    /* Each recipe's page as JEI last laid it, for its sprites to be drawn without laying it every frame. */
    private final Map<T, RecipeView> pages = Collections.synchronizedMap(new WeakHashMap<>());

    /* A slot's picture is drawn a pixel outside the 16 pixels of what it holds. */
    private static final int SLOT_INSET = 1;
    private static final int ITEM_SIZE = 16;
    private static final int LINE_HEIGHT = 10;

    DeclaredCategory(final RecipeViewKind<T> kind, final IGuiHelper gui, final RecipeViewKind.Size size) {
        this.kind = kind;
        this.type = typeOf(kind);
        final ItemStack shown = kind.icon();
        this.icon = shown.isEmpty() ? gui.createBlankDrawable(ITEM_SIZE, ITEM_SIZE)
                : gui.createDrawableItemStack(shown);
        this.size = size;
    }

    /** The JEI recipe type of {@code kind}: its own id, so a bookmark names the kind it came from. */
    @SuppressWarnings("unchecked")
    static <T> RecipeType<T> typeOf(final RecipeViewKind<T> kind) {
        if (kind.holders()) {
            return (RecipeType<T>) RecipeType.createRecipeHolderType(kind.id());
        }
        return new RecipeType<>(kind.id(), (Class<? extends T>) kind.type());
    }

    /** The JEI recipe type of a kind of the game's recipes whose id is {@code id}. */
    static <R extends Recipe<?>> RecipeType<RecipeHolder<R>> holderType(final ResourceLocation id) {
        return RecipeType.createRecipeHolderType(id);
    }

    @Override
    public RecipeType<T> getRecipeType() {
        return this.type;
    }

    @Override
    public Component getTitle() {
        return GameText.component(this.kind.title());
    }

    @Override
    public IDrawable getIcon() {
        return this.icon;
    }

    @Override
    public int getWidth() {
        return this.size.width();
    }

    @Override
    public int getHeight() {
        return this.size.height();
    }

    @Override
    public void setRecipe(final IRecipeLayoutBuilder builder, final T recipe, final IFocusGroup focuses) {
        final RecipeView page = this.kind.view(recipe);
        this.pages.put(recipe, page);
        for (final RecipeView.Slot slot : page.slots()) {
            final int x = slot.x() + SLOT_INSET;
            final int y = slot.y() + SLOT_INSET;
            // What the machine needs and never uses up is the viewer's catalyst, so a pattern made from the page knows
            // it for a tool to lend each job.
            final IRecipeSlotBuilder made = slot.role() == RecipeView.Role.OUTPUT ? builder.addOutputSlot(x, y)
                    : slot.role() == RecipeView.Role.CATALYST ? builder.addSlot(RecipeIngredientRole.CATALYST, x, y)
                    : builder.addInputSlot(x, y);
            // A page on a machine's face has its slots in the face's own ports and glasses; an icon has no frame.
            if (page.face().isEmpty() && slot.framed()) {
                made.setStandardSlotBackground();
            }
            // A slot of what is never used up wears a ring in its corner; an icon beside a line of text does not.
            if (slot.role() == RecipeView.Role.CATALYST && slot.framed()) {
                made.setOverlay(LastingRing.INSTANCE, 0, 0);
            }
            if (slot.holdsFluid()) {
                made.setFluidRenderer(slot.capacity(), false, slot.width(), slot.height())
                        .addIngredients(NeoForgeTypes.FLUID_STACK, slot.fluids());
            } else {
                made.addItemStacks(slot.items());
            }
            final List<Component> lines = ViewKinds.tooltipOf(slot);
            if (!lines.isEmpty()) {
                made.addRichTooltipCallback((view, tooltip) -> lines.forEach(tooltip::add));
            }
        }
        /*
         * A gas in one of its sight glasses is a slot over the glass, which the face draws: hovered, it names the gas
         * and finds its recipes and its uses, as a fluid's slot does.
         */
        final Set<ResourceLocation> inGlasses = new HashSet<>();
        for (final RecipeFaces.Note note : RecipeFaces.notes(page)) {
            if (isGas(note.matter())) {
                builder.addSlot(note.taking() ? RecipeIngredientRole.INPUT : RecipeIngredientRole.OUTPUT, note.x(),
                                note.y()).addIngredient(GasIngredients.TYPE, note.matter())
                        .setCustomRenderer(GasIngredients.TYPE, new GlassRenderer(note.width(), note.height()))
                        .addRichTooltipCallback((view, tooltip) -> tooltip.addAll(note.lines()));
                inGlasses.add(note.matter().material().id());
            }
        }
        // The gases written in its lines are found as JEI's own too.
        for (final RecipeView.Matter matter : page.matter()) {
            if (isGas(matter.stack()) && !inGlasses.contains(matter.stack().material().id())) {
                builder.addInvisibleIngredients(matter.role() == RecipeView.Role.OUTPUT ? RecipeIngredientRole.OUTPUT
                        : RecipeIngredientRole.INPUT).addIngredient(GasIngredients.TYPE, matter.stack());
            }
        }
    }

    @Override
    public void createRecipeExtras(final IRecipeExtrasBuilder builder, final T recipe, final IFocusGroup focuses) {
        final RecipeView page = pageOf(recipe);
        page.arrow().ifPresent(arrow -> {
            if (arrow.ticks() > 0) {
                builder.addAnimatedRecipeArrow(arrow.ticks()).setPosition(arrow.x(), arrow.y());
            } else {
                builder.addRecipeArrow().setPosition(arrow.x(), arrow.y());
            }
        });
        for (final RecipeView.Line line : page.lines()) {
            builder.addText(line.text(), Math.max(1, line.width()), LINE_HEIGHT).setPosition(line.x(), line.y())
                    .setColor(line.colour());
        }
    }

    @Override
    public void draw(final T recipe, final IRecipeSlotsView slots, final GuiGraphics graphics, final double mouseX,
                     final double mouseY) {
        final RecipeView page = pageOf(recipe);
        RecipeFaces.draw(graphics, page, 0, 0);
        for (final RecipeView.Sprite sprite : page.sprites()) {
            graphics.blitSprite(sprite.sprite(), sprite.x(), sprite.y(), sprite.width(), sprite.height());
        }
        for (final RecipeView.Rule rule : page.rules()) {
            graphics.fill(rule.x(), rule.y(), rule.x() + rule.width(), rule.y() + rule.height(), rule.colour());
        }
    }

    @Override
    public void getTooltip(final ITooltipBuilder tooltip, final T recipe, final IRecipeSlotsView slots,
                           final double mouseX, final double mouseY) {
        // A gas's glass is a slot that says it; the other states of matter have no ingredient in JEI.
        for (final RecipeFaces.Note note : RecipeFaces.notes(pageOf(recipe))) {
            if (!isGas(note.matter()) && note.covers(mouseX, mouseY)) {
                tooltip.addAll(note.lines());
            }
        }
    }

    @Override
    public @Nullable ResourceLocation getRegistryName(final T recipe) {
        return this.kind.idOf(recipe);
    }

    private RecipeView pageOf(final T recipe) {
        return this.pages.computeIfAbsent(recipe, this.kind::view);
    }

    private static boolean isGas(final MatterStack matter) {
        return matter.material().roomState() == MatterState.GAS;
    }

    /**
     * A gas in a machine face's sight glass, the size of the glass: the face draws it, and JEI names it as it names the
     * gas anywhere.
     */
    private record GlassRenderer(int width, int height) implements IIngredientRenderer<MatterStack> {

        /* How JEI names a gas of the Core everywhere else. */
        private static final GasIngredients.Renderer NAMED = new GasIngredients.Renderer();

        @Override
        public void render(final GuiGraphics graphics, final MatterStack gas) {
            // The face has drawn the glass, filled as a working machine's stands.
        }

        @Override
        public List<Component> getTooltip(final MatterStack gas, final TooltipFlag flag) {
            return NAMED.getTooltip(gas, flag);
        }

        @Override
        public int getWidth() {
            return this.width;
        }

        @Override
        public int getHeight() {
            return this.height;
        }
    }
}
