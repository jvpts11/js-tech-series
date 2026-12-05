/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration.create;

import dev.jstech.computers.menu.NamedDeviceMenu;
import dev.jstech.computers.menu.NamedDeviceOpening;
import dev.jstech.computers.registry.ComputingMenus;
import dev.jstech.core.menu.SyncedValue;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

/**
 * A Station Monitor's screen, with the look of Create's stations: the flap departure board with the station's name,
 * the train at the platform and the next; the train standing there in profile; its schedule as Create's editor shows
 * its cards; the levers that hold it or send it on; and Edit, which opens its schedule in Create's own editor. The
 * report travels with the menu as it changes. The train its levers and Edit act on is the one its schedule shows: the
 * one at the platform, or the next.
 */
public final class StationMonitorMenu extends NamedDeviceMenu {

    private final SyncedValue<StationReport> report;

    /** Holds the train shown at the platform, or lets it go. */
    public static final int BUTTON_HOLD = 0;
    /** Sends the train at the platform on now. */
    public static final int BUTTON_SEND = 1;
    /** Opens the shown train's schedule in Create's editor; the player's hand must be empty to hold it. */
    public static final int BUTTON_EDIT = 2;

    public StationMonitorMenu(final int containerId, final Inventory inventory,
                              final StationMonitorBlockEntity monitor, final NamedDeviceOpening opening) {
        super(ComputingMenus.STATION_MONITOR_MENU.get(), containerId, inventory, monitor, monitor.peripheral(),
                opening);
        this.report = synced("report", StationReport.STREAM_CODEC, StationReport.EMPTY, monitor::report);
        button(BUTTON_HOLD, player -> {
            final StationReport.Train shown = shown(monitor.report());
            if (shown != null) {
                monitor.hold(shown.id(), !shown.held());
            }
        });
        button(BUTTON_SEND, player -> {
            final StationReport.Train standing = monitor.report().atPlatform();
            if (standing != null) {
                monitor.send(standing.id());
            }
        });
        button(BUTTON_EDIT, player -> {
            final StationReport.Train shown = shown(monitor.report());
            if (shown != null && player instanceof ServerPlayer serverPlayer) {
                monitor.edit(serverPlayer, shown.id());
            }
        });
    }

    /** Opens the screen of the monitor at {@code pos} for {@code player}, on the server. */
    public static InteractionResult open(final Level level, final BlockPos pos, final Player player,
                                         final Component title) {
        if (level instanceof ServerLevel server && player instanceof ServerPlayer serverPlayer
                && level.getBlockEntity(pos) instanceof StationMonitorBlockEntity monitor) {
            final NamedDeviceOpening opening = openingOf(server, monitor, monitor.peripheral());
            serverPlayer.openMenu(new SimpleMenuProvider((id, inventory, p) -> new StationMonitorMenu(id, inventory,
                    monitor, opening), title), buf -> opening.write(buf, MAX_NAME));
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    /** The client's menu, on its own copy of the monitor standing at the opening's position. */
    public static StationMonitorMenu fromNetwork(final int containerId, final Inventory inventory,
                                                 final RegistryFriendlyByteBuf buf) {
        final NamedDeviceOpening opening = NamedDeviceOpening.read(buf, MAX_NAME);
        final BlockEntity device = inventory.player.level().getBlockEntity(opening.pos());
        if (!(device instanceof StationMonitorBlockEntity monitor)) {
            throw new IllegalStateException("a menu was opened on a Station Monitor at " + opening.pos()
                    + " the client does not have");
        }
        return new StationMonitorMenu(containerId, inventory, monitor, opening);
    }

    /** What the monitor last read of its station, as the side this menu lives on has it. */
    public StationReport report() {
        return report.get();
    }

    /** The train whose schedule the screen shows: the one at the platform, or the next to come; null for none. */
    public static @Nullable StationReport.Train shown(final StationReport report) {
        final StationReport.Train standing = report.atPlatform();
        return standing != null ? standing : report.next();
    }
}
