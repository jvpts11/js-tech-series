/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.menu;

import dev.jstech.computers.block.SeismicStationBlock;
import dev.jstech.computers.blockentity.SeismicStationBlockEntity;
import dev.jstech.computers.registry.ComputingMenus;
import dev.jstech.computers.seismic.SeismicReach;
import dev.jstech.core.menu.CoreMenu;
import dev.jstech.core.menu.MenuOpening;
import dev.jstech.core.menu.MenuValidity;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;

/**
 * A Seismic Survey Station's window: the side it surveys, the supercomputer it images on, and its survey started or
 * stopped. What it shows comes with the station's own fields.
 */
public class SeismicStationMenu extends CoreMenu {

    private final SeismicStationBlockEntity station;

    /** The first side's button: one per side of {@link SeismicReach#SIDES}, in order. */
    public static final int BUTTON_SIDE = 0;
    /** The first supercomputer's button: one per machine the window lists, in order. */
    public static final int BUTTON_MACHINE = 10;
    /** Start or stop. */
    public static final int BUTTON_START = 20;
    private static final int MOST_MACHINES = 3;

    public SeismicStationMenu(final int containerId, final Inventory playerInventory,
                              final SeismicStationBlockEntity station) {
        super(ComputingMenus.SEISMIC_STATION_MENU.get(), containerId, playerInventory,
                MenuValidity.block(station.getLevel(), station.getBlockPos(), SeismicStationBlock.class));
        this.station = station;
        for (int i = 0; i < SeismicReach.SIDES.size(); i++) {
            final int index = i;
            button(BUTTON_SIDE + i, player -> station.chooseSide(index));
        }
        for (int i = 0; i < MOST_MACHINES; i++) {
            final int index = i;
            button(BUTTON_MACHINE + i, player -> {
                final List<String[]> rows = station.machines();
                if (index < rows.size()) {
                    station.chooseMachine(rows.get(index)[0]);
                }
            });
        }
        button(BUTTON_START, player -> {
            if (player.level() instanceof ServerLevel level) {
                station.startOrStop(level);
            }
        });
    }

    public static SeismicStationMenu fromNetwork(final int containerId, final Inventory playerInventory,
                                                 final RegistryFriendlyByteBuf buf) {
        return new SeismicStationMenu(containerId, playerInventory,
                MenuOpening.blockEntity(playerInventory, buf, SeismicStationBlockEntity.class));
    }

    public SeismicStationBlockEntity station() {
        return station;
    }
}
