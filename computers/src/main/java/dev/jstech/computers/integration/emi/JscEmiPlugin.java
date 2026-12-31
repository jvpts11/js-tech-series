/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration.emi;

import dev.emi.emi.api.EmiDragDropHandler;
import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.neoforge.NeoForgeEmiStack;
import dev.emi.emi.api.recipe.EmiInfoRecipe;
import dev.emi.emi.api.stack.Comparison;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.stack.EmiStackInteraction;
import dev.emi.emi.api.widget.Bounds;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.PatternStudioApp;
import dev.jstech.computers.hardware.PsuTexts;
import dev.jstech.computers.integration.IntegrationBlocks;
import dev.jstech.computers.integration.ItemVariants;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.media.InstallerStacks;
import dev.jstech.computers.registry.ComputingMenus;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.villager.SoftwareSources;
import dev.jstech.core.integration.emi.CoreEmiPlugin;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.fluids.FluidType;

/**
 * The mod's bridge to EMI, which finds it by its annotation and only when EMI is installed: the same as the bridge to
 * JEI. A chip's class and what an installer holds tell one from another, so each is listed and looked up apart; an
 * installer's page says where it is sold and found; a recipe filled from EMI lands in the Pattern Studio, and a thing
 * dragged out of EMI's list drops onto one of its cells; and EMI knows the thing under the pointer on a desktop. The
 * recipes themselves, and the room the monitors keep clear, come through J's Core's own bridge.
 */
@EmiEntrypoint
public final class JscEmiPlugin implements EmiPlugin {

    @Override
    public void register(final EmiRegistry registry) {
        tellApart(registry);
        // The blocks for another mod are shown only with that mod, as in the creative tab.
        final Set<Item> hidden = new HashSet<>();
        IntegrationBlocks.hidden().forEach(block -> hidden.add(block.asItem()));
        if (!hidden.isEmpty()) {
            registry.removeEmiStacks(stack -> stack.getKey() instanceof Item item && hidden.contains(item));
        }
        // With JEI installed too: EMI keeps JEI from calling the bridge of a mod that has one to EMI, as this one does.
        sources(registry);
        registry.addRecipeHandler(ComputingMenus.DESKTOP_MENU.get(), new StudioRecipeHandler());
        registry.addDragDropHandler(DesktopScreen.class, new EmiDragDropHandler.BoundsBased<>(JscEmiPlugin::cells));
        registry.addStackProvider(DesktopScreen.class, (screen, x, y) -> under(screen, x, y));
    }

    /* EMI lists every version a tab shows by itself, and compares them only to find what each is made by and for. */
    private static void tellApart(final EmiRegistry registry) {
        for (final ItemVariants.Variants each : ItemVariants.all()) {
            registry.setDefaultComparison(each.item(),
                    Comparison.compareData(stack -> each.lookedUp().apply(stack.getItemStack())));
        }
    }

    /* Where each system and program is sold and found, on its installer. */
    private static void sources(final EmiRegistry registry) {
        for (final ProgramSpec program : OsRegistry.programs()) {
            soldAt(registry, "program", program.id().toString(), InstallerStacks.forProgram(program.id()),
                    SoftwareSources.of(program));
        }
        for (final OsDef system : OsRegistry.oses()) {
            soldAt(registry, "system", system.id().toString(), InstallerStacks.forSystem(system),
                    SoftwareSources.of(system));
        }
        // What to do with a power supply once it has failed.
        for (final ItemStack supply : HardwareRegistry.supplies()) {
            soldAt(registry, "supply", BuiltInRegistries.ITEM.getKey(supply.getItem()).toString(), supply,
                    List.of(PsuTexts.ONCE_FAILED.text(), PsuTexts.ONCE_FAILED_SCRAP.text()));
        }
    }

    /* The page of {@code stack} saying {@code lines}; its id is told by what it is or holds, kind and id. */
    private static void soldAt(final EmiRegistry registry, final String kind, final String id, final ItemStack stack,
                               final List<Text> lines) {
        if (stack.isEmpty() || stack.is(Items.AIR) || lines.isEmpty()) {
            return;
        }
        registry.addRecipe(new EmiInfoRecipe(List.of(EmiStack.of(stack)),
                lines.stream().<Component>map(GameText::component).toList(),
                ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
                        "/sources/" + kind + "/" + id.replace(':', '/'))));
    }

    /* The cells the front Pattern Studio drew in its last frame, where a thing dragged out of the list drops. */
    private static void cells(final DesktopScreen screen,
                              final BiConsumer<Bounds, Consumer<EmiIngredient>> targets) {
        final PatternStudioApp studio = PatternStudioApp.active();
        if (studio == null || !screen.isFront(studio)) {
            return;
        }
        for (final PatternStudioApp.GhostCell cell : studio.ghostCells()) {
            // Where the cell is on the screen: the desktop is drawn at a scale of its own.
            final Rect2i area = screen.onScreen(cell.x(), cell.y(), cell.w(), cell.h());
            targets.accept(new Bounds(area.getX(), area.getY(), area.getWidth(), area.getHeight()), dropped -> {
                final ItemStack carried = carried(dropped);
                if (!carried.isEmpty()) {
                    studio.dropInto(cell.kind(), cell.index(), carried);
                }
            });
        }
    }

    /* What a dragged ingredient is as an item, a gas its cylinder: the first of those it stands for that is one. */
    private static ItemStack carried(final EmiIngredient dropped) {
        for (final EmiStack stack : dropped.getEmiStacks()) {
            final ItemStack item = stack.getItemStack();
            if (!item.isEmpty()) {
                return item;
            }
        }
        return ItemStack.EMPTY;
    }

    /* The stored thing a program shows under the pointer: the desktop draws its own grids, whose cells are no slots. */
    private static EmiStackInteraction under(final DesktopScreen screen, final int x, final int y) {
        final StorageKey key = screen.keyUnderMouse(x, y);
        if (key == null) {
            return EmiStackInteraction.EMPTY;
        }
        if (key.isItem()) {
            return new EmiStackInteraction(EmiStack.of(key.stack(1)), null, false);
        }
        if (key.isFluid()) {
            return new EmiStackInteraction(NeoForgeEmiStack.of(key.fluidStack(FluidType.BUCKET_VOLUME)), null, false);
        }
        final EmiStack substance = CoreEmiPlugin.substance(key.registryId());
        return substance.isEmpty() ? EmiStackInteraction.EMPTY : new EmiStackInteraction(substance, null, false);
    }
}
