/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.block.NotebookBlock;
import dev.jstech.computers.blockentity.MonitorBlockEntity;
import dev.jstech.computers.blockentity.NotebookBlockEntity;
import dev.jstech.computers.menu.NotebookDockMenu;
import dev.jstech.computers.notebook.NotebookBatteryWear;
import dev.jstech.computers.notebook.NotebookParts;
import dev.jstech.computers.notebook.NotebookTexts;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.core.jstechseries.peripheral.PeripheralLine;
import dev.jstech.core.jstechseries.theme.client.JsTechTheme;
import dev.jstech.core.text.GameText;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * The window of the dock a notebook stands on (computers/docs/design/peripherals.md): the notebook and its lid, then
 * its power (charging and the time to full), its network over the access line, its two monitors, and the switch that
 * keeps it running with its lid closed on the dock.
 */
public class NotebookDockScreen extends AbstractNotebookPowerScreen<NotebookDockMenu> {

    /* The monitors it drives, read again once a second while the window is open. */
    private List<MonitorBlockEntity> displays = List.of();
    private int sinceRead = READ_EVERY;

    /* How many monitors a dock drives, how often they are read again, and the time's units. */
    private static final int DISPLAYS = 2;
    private static final int READ_EVERY = 20;
    private static final int PERCENT = 100;
    private static final double SECONDS_PER_MINUTE = 60.0;
    private static final int MINUTES_PER_HOUR = 60;

    public NotebookDockScreen(final NotebookDockMenu menu, final Inventory inventory, final Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        if (++sinceRead >= READ_EVERY && minecraft != null && minecraft.level != null) {
            sinceRead = 0;
            final NotebookBlockEntity notebook = menu.notebook();
            displays = NotebookDisplays.linked(minecraft.level, notebook.getBlockPos(),
                    PeripheralLine.range(notebook.model().era()));
        }
    }

    @Override
    protected String heading() {
        return title.getString().toUpperCase(Locale.ROOT);
    }

    @Override
    protected NotebookBlockEntity host() {
        return menu.notebook();
    }

    @Override
    protected String hostName() {
        return menu.notebook().model().name();
    }

    @Override
    protected String hostState() {
        final NotebookBlockEntity notebook = menu.notebook();
        return GameText.resolve((notebook.lidOpen() ? NotebookTexts.LID_OPEN_STATE : NotebookTexts.LID_CLOSED_STATE)
                .with(nameOf(notebook)));
    }

    @Override
    protected List<Row> rows() {
        final NotebookBlockEntity notebook = menu.notebook();
        final BlockState state = notebook.getBlockState();
        final List<Row> rows = new ArrayList<>();
        rows.add(power(notebook));
        final boolean network = state.getValue(NotebookBlock.NETWORK);
        final boolean linked = notebook.assemblyOnNetwork();
        rows.add(new Row(GameText.resolve(NotebookTexts.ROW_NETWORK), GameText.resolve(network
                ? NotebookTexts.ACCESS_LINE : NotebookTexts.NO_PORT), network ? GameText.resolve(linked
                ? NotebookTexts.LINKED : NotebookTexts.NOT_LINKED) : "", linked ? JsTechTheme.green() : null,
                ItemStack.EMPTY));
        final boolean peripherals = state.getValue(NotebookBlock.PERIPHERALS);
        for (int i = 0; i < DISPLAYS; i++) {
            final String label = GameText.resolve(NotebookTexts.ROW_DISPLAY.with(i + 1));
            if (!peripherals) {
                rows.add(new Row(label, GameText.resolve(NotebookTexts.NO_PORT), "", null, ItemStack.EMPTY));
            } else if (i < displays.size()) {
                final MonitorBlockEntity monitor = displays.get(i);
                final BlockPos at = monitor.getBlockPos();
                rows.add(new Row(label, GameText.resolve(NotebookTexts.MONITOR_AT.with(
                        monitor.getBlockState().getBlock().getName().getString(), at.getX(), at.getY(), at.getZ())),
                        "", JsTechTheme.green(), ItemStack.EMPTY));
            } else {
                rows.add(new Row(label, GameText.resolve(NotebookTexts.NOTHING_LINKED), "", null, ItemStack.EMPTY));
            }
        }
        return rows;
    }

    @Override
    @Nullable
    protected Switch switchRow() {
        return new Switch(GameText.resolve(NotebookTexts.LID_CLOSED_DISPLAYS), menu.notebook().drivesDisplaysClosed(),
                NotebookDockMenu.BUTTON_LID_CLOSED_DISPLAYS);
    }

    /* Its power through the dock: charging and the time to full, charged, or no battery. */
    private static Row power(final NotebookBlockEntity notebook) {
        final String label = GameText.resolve(NotebookTexts.ROW_POWER);
        if (notebook.battery().isEmpty()) {
            return new Row(label, "--", "", notebook.onLine() ? JsTechTheme.green() : null, ItemStack.EMPTY);
        }
        final double share = notebook.batteryShare();
        final long percent = Math.round(share * PERCENT);
        final boolean charging = notebook.onLine() && share < 1.0;
        if (!charging) {
            return new Row(label, GameText.resolve(NotebookTexts.CHARGED.with(percent)), "",
                    notebook.onLine() ? JsTechTheme.green() : null, ItemStack.EMPTY);
        }
        return new Row(label, GameText.resolve(NotebookTexts.CHARGING_PERCENT.with(percent)),
                GameText.resolve(NotebookTexts.FULL_IN.with(timeToFull(notebook, share))), JsTechTheme.green(),
                ItemStack.EMPTY);
    }

    /*
     * How long its battery takes to fill from {@code share} at its charger's watts, hours and minutes: what is left
     * of what the battery holds after its wear.
     */
    static String timeToFull(final NotebookBlockEntity notebook, final double share) {
        final long capacity = NotebookBatteryWear.capacityJoules(notebook.model().batteryWh(),
                notebook.battery().getOrDefault(ComputingComponents.NOTEBOOK_BATTERY_CYCLES.get(), 0));
        final int watts = Math.max(1, NotebookParts.chargerWatts(notebook.model().era()));
        final long minutes = Math.round(capacity * (1.0 - share) / watts / SECONDS_PER_MINUTE);
        return String.format(Locale.ROOT, "%d:%02d", minutes / MINUTES_PER_HOUR, minutes % MINUTES_PER_HOUR);
    }
}
