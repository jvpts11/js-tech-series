/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.block.NotebookBlock;
import dev.jstech.computers.blockentity.NotebookBlockEntity;
import dev.jstech.computers.blockentity.NotebookChargerBlockEntity;
import dev.jstech.computers.menu.NotebookChargerMenu;
import dev.jstech.computers.notebook.NotebookTexts;
import dev.jstech.core.jstechseries.theme.client.JsTechTheme;
import dev.jstech.core.text.GameText;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * A notebook charger's window (computers/docs/design/power.md): the notebook its cord is plugged into and where it
 * stands, its power line and the watts it takes in, and the charge going into the notebook's battery with the time to
 * full.
 */
public class NotebookChargerScreen extends AbstractNotebookPowerScreen<NotebookChargerMenu> {

    private static final int PERCENT = 100;

    public NotebookChargerScreen(final NotebookChargerMenu menu, final Inventory inventory, final Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected String heading() {
        return GameText.resolve(NotebookTexts.CHARGER_TITLE);
    }

    @Override
    @Nullable
    protected NotebookBlockEntity host() {
        return menu.charger().notebook();
    }

    @Override
    protected String hostName() {
        final NotebookBlockEntity notebook = host();
        return notebook == null ? GameText.resolve(NotebookTexts.NOTHING_PLUGGED) : notebook.model().name();
    }

    @Override
    protected String hostState() {
        final NotebookBlockEntity notebook = host();
        if (notebook == null) {
            return "";
        }
        return GameText.resolve((NotebookBlock.docked(notebook.getBlockState()) ? NotebookTexts.ON_A_DOCK
                : NotebookTexts.ON_THE_DESK).with(nameOf(notebook)));
    }

    @Override
    protected List<Row> rows() {
        final NotebookChargerBlockEntity charger = menu.charger();
        final Row line = new Row(GameText.resolve(NotebookTexts.ROW_POWER_LINE), GameText.resolve(charger.lineLive()
                ? NotebookTexts.WATTS_IN.with(charger.watts()) : NotebookTexts.NO_LINE.with()), "",
                charger.lineLive() ? JsTechTheme.green() : null, new ItemStack(charger.getBlockState().getBlock()));
        return List.of(line, charging(charger));
    }

    /* The charge going into the plugged notebook's battery: how full, of how many watt-hours, and the time to full. */
    private Row charging(final NotebookChargerBlockEntity charger) {
        final String label = GameText.resolve(NotebookTexts.ROW_CHARGING);
        final NotebookBlockEntity notebook = host();
        if (notebook == null || notebook.battery().isEmpty()) {
            return new Row(label, "--", "", null, ItemStack.EMPTY);
        }
        final double share = notebook.batteryShare();
        final String value = GameText.resolve(NotebookTexts.CHARGE_OF.with(Math.round(share * PERCENT),
                Math.round(notebook.model().batteryWh())));
        final String detail = charger.charging() && share < 1.0
                ? GameText.resolve(NotebookTexts.FULL_IN.with(NotebookDockScreen.timeToFull(notebook, share))) : "";
        return new Row(label, value, detail, charger.charging() ? JsTechTheme.amber() : null, ItemStack.EMPTY);
    }
}
