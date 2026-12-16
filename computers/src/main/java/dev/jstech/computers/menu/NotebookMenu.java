/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.menu;

import dev.jstech.computers.blockentity.NotebookBlockEntity;
import dev.jstech.computers.gui.layout.AssemblyGeometry;
import dev.jstech.computers.gui.layout.NotebookSeats;
import dev.jstech.computers.notebook.NotebookModel;
import dev.jstech.computers.notebook.NotebookParts;
import dev.jstech.computers.registry.ComputingMenus;
import dev.jstech.core.gui.layout.GuiLayout;
import dev.jstech.core.menu.MenuOpening;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.SlotItemHandler;

/**
 * The assembly of a notebook standing on a desk (computers/docs/design/computers.md): its underside with its bottom
 * cover off, a seat for each part that swaps (its SO-DIMMs, its drives, its Wi-Fi card, a Formwork's expansion cards,
 * its battery), what is soldered drawn on its board with no seat, its front panel's readouts, and its lid's switch.
 */
public class NotebookMenu extends AbstractAssemblyComputerMenu {

    private final NotebookBlockEntity notebook;

    /** The switch that opens and closes its lid. */
    public static final int BUTTON_LID = 5;
    /** How many readouts its front panel shows: its capacity, its battery, its draw and its heat. */
    public static final int READOUTS = 4;

    public NotebookMenu(final int containerId, final Inventory inventory, final NotebookBlockEntity notebook) {
        super(ComputingMenus.NOTEBOOK_MENU.get(), containerId, inventory, notebook, geometry(notebook.model()), "gpu",
                (into, layout, onBoard) -> seatOwn(into, layout, onBoard, notebook));
        this.notebook = notebook;
        button(BUTTON_LID, p -> notebook.setLidOpen(!notebook.lidOpen()));
    }

    public static NotebookMenu fromNetwork(final int containerId, final Inventory inventory,
                                           final RegistryFriendlyByteBuf buf) {
        return new NotebookMenu(containerId, inventory,
                MenuOpening.blockEntity(inventory, buf, NotebookBlockEntity.class));
    }

    /** Where everything stands on the screen of a notebook of {@code model}. */
    public static AssemblyGeometry geometry(final NotebookModel model) {
        return AssemblyGeometry.notebook(NotebookSeats.of(model), READOUTS);
    }

    /** Which notebook it is. */
    public NotebookModel model() {
        return notebook.model();
    }

    /** Whether its lid is open. */
    public boolean lidOpen() {
        return notebook.lidOpen();
    }

    /** The battery in its seat, or an empty stack. */
    public ItemStack battery() {
        return notebook.battery();
    }

    /** Its battery's charge, from nothing to all. */
    public double batteryShare() {
        return notebook.batteryShare();
    }

    /** Whether its line brings it energy, so it runs on the line and its battery charges. */
    public boolean onLine() {
        return notebook.onLine();
    }

    /** What its charger gives, in watts: what its parts may draw at most. */
    public int chargerWatts() {
        return NotebookParts.chargerWatts(model().era());
    }

    /* The seats only a notebook has: its battery's, and a Formwork's expansion bays, each where the layout has it. */
    private static void seatOwn(final List<Slot> into, final GuiLayout layout, final BooleanSupplier onBoard,
                                final NotebookBlockEntity notebook) {
        if (layout.hasSlot("battery")) {
            final GuiLayout.SlotPosition at = layout.slotAt("battery");
            into.add(new SlotItemHandler(notebook.batterySeat(), 0, at.x(), at.y()));
        }
        for (int i = 0; layout.hasSlot("expansion_" + i); i++) {
            final GuiLayout.SlotPosition at = layout.slotAt("expansion_" + i);
            into.add(new SlotItemHandler(notebook.bays(), i, at.x(), at.y()));
        }
    }
}
