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

/**
 * A Rotational Scanner's screen: the phosphor scope with the network drawn as its blocks are joined, the block picked
 * on its LCD, the stress meter of the whole network and its lamps. The scan travels with the menu as it changes; which
 * block is picked is the screen's own.
 */
public final class RotationalScannerMenu extends NamedDeviceMenu {

    private final SyncedValue<RotationalScanner.Scan> scan;

    public RotationalScannerMenu(final int containerId, final Inventory inventory, final BlockEntity device,
                                 final RotationalScanner scanner, final NamedDeviceOpening opening) {
        super(ComputingMenus.ROTATIONAL_SCANNER_MENU.get(), containerId, inventory, device, scanner.peripheral(),
                opening);
        this.scan = synced("scan", RotationalScanner.Scan.STREAM_CODEC, RotationalScanner.Scan.EMPTY, scanner::scan);
    }

    /** Opens the screen of the scanner at {@code pos} for {@code player}, on the server. */
    public static InteractionResult open(final Level level, final BlockPos pos, final Player player,
                                         final Component title) {
        if (level instanceof ServerLevel server && player instanceof ServerPlayer serverPlayer) {
            final BlockEntity device = level.getBlockEntity(pos);
            final RotationalScanner scanner = device == null ? null : RotationalScanner.of(device);
            if (scanner != null) {
                final NamedDeviceOpening opening = openingOf(server, device, scanner.peripheral());
                serverPlayer.openMenu(new SimpleMenuProvider((id, inventory, p) -> new RotationalScannerMenu(id,
                        inventory, device, scanner, opening), title), buf -> opening.write(buf, MAX_NAME));
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    /** The client's menu, on its own copy of the scanner standing at the opening's position. */
    public static RotationalScannerMenu fromNetwork(final int containerId, final Inventory inventory,
                                                    final RegistryFriendlyByteBuf buf) {
        final NamedDeviceOpening opening = NamedDeviceOpening.read(buf, MAX_NAME);
        final BlockEntity device = inventory.player.level().getBlockEntity(opening.pos());
        final RotationalScanner scanner = device == null ? null : RotationalScanner.of(device);
        if (scanner == null) {
            throw new IllegalStateException("a menu was opened on a Rotational Scanner at " + opening.pos()
                    + " the client does not have");
        }
        return new RotationalScannerMenu(containerId, inventory, device, scanner, opening);
    }

    /** Its last scan, as the side this menu lives on has it. */
    public RotationalScanner.Scan scan() {
        return scan.get();
    }
}
