/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.emi.emi.api.EmiApi;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.handler.EmiCraftContext;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.Bounds;
import dev.emi.emi.api.widget.SlotWidget;
import dev.emi.emi.registry.EmiDragDropHandlers;
import dev.emi.emi.registry.EmiRecipeFiller;
import dev.emi.emi.screen.RecipeScreen;
import dev.emi.emi.screen.WidgetGroup;
import dev.jstech.computers.chain.ChipClasses;
import dev.jstech.computers.chain.ChipItem;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.PatternStudioApp;
import dev.jstech.computers.crafting.PatternWorkbench;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.media.InstallerStacks;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.villager.SoftwareSources;
import dev.jstech.core.material.Material;
import dev.jstech.testkit.client.ClientTestFailure;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.fml.ModList;
import org.lwjgl.glfw.GLFW;

/**
 * J's Computers in EMI, when it is installed (-PwithEmi): each class of a chip and each installer is a thing of its
 * own; an installer's page says where it is sold, once; and a recipe filled from EMI, or a thing dragged out of its
 * list, lands in the Pattern Studio in front.
 */
public final class EmiBridgeClientTests {

    private static final int SETTLE = 4;
    private static final int WAIT = 100;
    private static final int LOADING = 400;

    private EmiBridgeClientTests() {
    }

    @ClientTest(timeoutTicks = 900)
    public static void emi_keepsChipClassesAndInstallersApart(final ClientTestContext ctx) {
        if (!installed()) {
            ctx.then(0, () -> { });
            return;
        }
        ctx.thenWaitUntil(Emi::ready, LOADING, "EMI to read its recipes").then(0, () -> Emi.apart(ctx));
    }

    @ClientTest(timeoutTicks = 1800)
    public static void emi_fillsThePatternStudioAndDropsOntoItsCells(final ClientTestContext ctx) {
        if (!installed()) {
            ctx.then(0, () -> { });
            return;
        }
        CraftingChainClientTests.openStudio(ctx)
                .thenWaitUntil(Emi::ready, LOADING, "EMI to read its recipes")
                .then(0, () -> Emi.show(Items.IRON_INGOT))
                .thenWaitUntil(() -> !(ctx.mc().screen instanceof DesktopScreen), WAIT, "EMI's recipe screen")
                .thenScreenshot(SETTLE * 2, "emi-over-the-studio")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenAwaitScreen(DesktopScreen.class, WAIT)
                .then(SETTLE, () -> Emi.fill(ctx, "iron_ingot_from_smelting_raw_iron"))
                .thenWaitUntil(() -> CraftingChainClientTests.studio(ctx) != null && CraftingChainClientTests
                        .studio(ctx).activeTab() == PatternStudioApp.TAB_MACHINE, WAIT, "the Studio's machine draft")
                .thenWaitUntilServer(level -> CraftingChainClientTests.cc(ctx, level).studio().procInput(0) != null,
                        WAIT, "the smelt to reach the workbench", level -> "nothing came")
                .thenServer(0, level -> {
                    final PatternWorkbench bench = CraftingChainClientTests.cc(ctx, level).studio();
                    ctx.assertTrue(bench.procInput(0).key().equals(StorageKey.of(Items.RAW_IRON)),
                            "raw iron goes in: " + bench.procInput(0));
                    ctx.assertTrue(bench.procOutput(0) != null && bench.procOutput(0).key().equals(StorageKey.of(
                            Items.IRON_INGOT)), "an ingot comes out: " + bench.procOutput(0));
                })
                .thenScreenshot(SETTLE, "emi-filled-machine")
                .then(SETTLE, () -> Emi.drop(ctx, Items.DIAMOND))
                .thenWaitUntilServer(level -> CraftingChainClientTests.cc(ctx, level).studio().procInput(1) != null
                        && CraftingChainClientTests.cc(ctx, level).studio().procInput(1).key().equals(StorageKey.of(
                                Items.DIAMOND)), WAIT, "the diamond dropped onto the draft's second cell",
                        level -> "it holds " + CraftingChainClientTests.cc(ctx, level).studio().procInput(1))
                .then(SETTLE, () -> Emi.fill(ctx, "chest"))
                .thenWaitUntil(() -> CraftingChainClientTests.studio(ctx) != null && CraftingChainClientTests
                        .studio(ctx).activeTab() == PatternStudioApp.TAB_BENCH, WAIT, "the Studio's bench")
                .thenWaitUntilServer(level -> CraftingChainClientTests.cc(ctx, level).studio().grid().stream()
                        .filter(stack -> !stack.isEmpty()).count() == 8, WAIT, "the chest's eight planks on the bench",
                        level -> "the bench holds " + CraftingChainClientTests.cc(ctx, level).studio().grid())
                .thenScreenshot(SETTLE, "emi-filled-bench")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenAwaitNoScreen(WAIT);
    }

    /** A gas in a machine's glass is a thing EMI knows: pressing it opens what makes that gas, and it says its name. */
    @ClientTest(timeoutTicks = 900)
    public static void emi_opensAGasFromTheGlassItStandsIn(final ClientTestContext ctx) {
        if (!installed()) {
            ctx.then(0, () -> { });
            return;
        }
        ctx.thenWaitUntil(Emi::ready, LOADING, "EMI to read its recipes")
                .then(0, () -> Emi.pressGas(ctx))
                .thenWaitUntil(() -> ctx.mc().screen instanceof RecipeScreen, WAIT, "EMI's page of the gas")
                .thenScreenshot(SETTLE * 2, "emi-gas-page")
                .then(0, () -> ctx.mc().setScreen(null));
    }

    private static boolean installed() {
        return ModList.get().isLoaded("emi");
    }

    /* What asks EMI itself, in a class of its own so none of EMI's is loaded when it is not installed. */
    private static final class Emi {

        private static boolean ready() {
            return !EmiApi.getRecipeManager().getRecipes().isEmpty();
        }

        private static void show(final Item item) {
            EmiApi.displayRecipes(EmiStack.of(item));
        }

        /* Lays out the first recipe that makes a gas as EMI does, and presses the glass the gas stands in. */
        private static void pressGas(final ClientTestContext ctx) {
            final EmiRecipe recipe = EmiApi.getRecipeManager().getRecipes().stream()
                    .filter(each -> each.getOutputs().stream().anyMatch(Emi::gas)).findFirst()
                    .orElseThrow(() -> new ClientTestFailure("no recipe in EMI makes a gas"));
            final WidgetGroup page = new WidgetGroup(recipe, 0, 0, recipe.getDisplayWidth(),
                    recipe.getDisplayHeight());
            recipe.addWidgets(page);
            final SlotWidget glass = page.widgets.stream().filter(SlotWidget.class::isInstance)
                    .map(SlotWidget.class::cast).filter(slot -> slot.getStack().getEmiStacks().stream()
                            .anyMatch(Emi::gas)).findFirst()
                    .orElseThrow(() -> new ClientTestFailure(recipe.getId() + " has no gas to press on its page"));
            final Bounds at = glass.getBounds();
            ctx.assertTrue(at.width() > 0 && at.height() > 0, "the glass has room to be pressed: " + at);
            ctx.assertTrue(!glass.getStack().getTooltip().isEmpty(), "the gas says its name in EMI's list");
            ctx.assertTrue(glass.mouseClicked(at.x() + at.width() / 2, at.y() + at.height() / 2, 0),
                    "pressing the glass is taken");
        }

        private static boolean gas(final EmiStack stack) {
            return stack.getKey() instanceof Material;
        }

        private static void apart(final ClientTestContext ctx) {
            final Item chip = BuiltInRegistries.ITEM.stream().filter(ChipItem.class::isInstance).findFirst()
                    .orElseThrow();
            ctx.assertTrue(!EmiStack.of(ChipClasses.stack(chip, 1, 1)).isEqual(EmiStack.of(ChipClasses.stack(chip, 2,
                    1))), chip + "'s classes A and B are two things to EMI");
            ctx.assertTrue(EmiStack.of(ChipClasses.stack(chip, 1, 1)).isEqual(EmiStack.of(ChipClasses.stack(chip, 1,
                    1))), "and two of one class are the same thing");
            final List<String> wrong = new ArrayList<>();
            int told = 0;
            for (final ProgramSpec program : OsRegistry.programs()) {
                final ItemStack installer = InstallerStacks.forProgram(program.id());
                if (installer.isEmpty() || installer.is(Items.AIR) || SoftwareSources.of(program).isEmpty()) {
                    continue;
                }
                told++;
                final long pages = EmiApi.getRecipeManager().getRecipesByInput(EmiStack.of(installer)).stream()
                        .filter(recipe -> recipe.getCategory().getId().getPath().contains("info")).count();
                if (pages != 1) {
                    wrong.add(program.id() + " has " + pages);
                }
            }
            ctx.assertTrue(told > 0, "some program is sold");
            ctx.assertTrue(wrong.isEmpty(), "each installer has its one page of where it is sold: " + wrong);
        }

        /* Presses the fill button of the game's recipe {@code path} over the desktop. */
        private static void fill(final ClientTestContext ctx, final String path) {
            final EmiRecipe recipe = EmiApi.getRecipeManager().getRecipe(ResourceLocation.withDefaultNamespace(path));
            ctx.assertTrue(recipe != null, "EMI knows " + path);
            ctx.assertTrue(EmiRecipeFiller.performFill(recipe, ctx.screen(DesktopScreen.class),
                    EmiCraftContext.Type.FILL_BUTTON, EmiCraftContext.Destination.NONE, 1), path + " is filled");
        }

        /* Lets go of {@code item}, dragged out of EMI's list, over the second cell of the Studio's draft. */
        private static void drop(final ClientTestContext ctx, final Item item) {
            final PatternStudioApp studio = CraftingChainClientTests.studio(ctx);
            // The first of the second cells the Studio told of is an input's: the outputs come after.
            final PatternStudioApp.GhostCell cell = studio.ghostCells().stream().filter(each -> each.index() == 1)
                    .findFirst().orElseThrow(() -> new ClientTestFailure("the Studio drew no second cell"));
            final DesktopScreen screen = ctx.screen(DesktopScreen.class);
            final Rect2i area = screen.onScreen(cell.x(), cell.y(), cell.w(), cell.h());
            ctx.assertTrue(EmiDragDropHandlers.dropStack(screen, EmiStack.of(item),
                    area.getX() + area.getWidth() / 2, area.getY() + area.getHeight() / 2), "the cell takes the drop");
        }
    }
}
