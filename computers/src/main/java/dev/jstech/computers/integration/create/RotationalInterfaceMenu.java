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
 * A Rotational Interface's screen: its steel panel, with the bakelite switch between DRIVE and READ, the knob of its
 * speed and the thumbwheels of the capacity it gives. A setting made here is a player's, so it clears the mark a
 * program left. Its buttons: {@link #BUTTON_DRIVE}, {@link #BUTTON_READ}, the knob's steps, and a step up or down of
 * each thumbwheel.
 */
public final class RotationalInterfaceMenu extends NamedDeviceMenu {

    private final RotationalInterface rotation;

    /** Makes it drive, at the speed and capacity it holds. */
    public static final int BUTTON_DRIVE = 0;
    /** Makes it read. */
    public static final int BUTTON_READ = 1;
    /** Turns its knob a notch down, or up: 8 RPM each. */
    public static final int BUTTON_SLOWER = 2;
    public static final int BUTTON_FASTER = 3;
    /** Turns its knob a single RPM down, or up. */
    public static final int BUTTON_SLOWER_FINE = 4;
    public static final int BUTTON_FASTER_FINE = 5;
    /** Turns a thumbwheel a digit up, the first counting from the left; then the same, down. */
    public static final int BUTTON_WHEEL_UP = 10;
    public static final int BUTTON_WHEEL_DOWN = 20;
    /** How many thumbwheels its capacity has, and so the most a player sets on them. */
    public static final int WHEELS = 4;
    /** A notch of its knob, in RPM. */
    public static final int NOTCH = 8;

    public RotationalInterfaceMenu(final int containerId, final Inventory inventory, final BlockEntity device,
                                   final RotationalInterface rotation, final NamedDeviceOpening opening) {
        super(ComputingMenus.ROTATIONAL_INTERFACE_MENU.get(), containerId, inventory, device,
                rotation.peripheral(), opening);
        this.rotation = rotation;
        button(BUTTON_DRIVE, player -> rotation.drive(rotation.targetSpeed(), rotation.capacity(), ""));
        button(BUTTON_READ, player -> rotation.read(""));
        button(BUTTON_SLOWER, player -> rotation.setSpeed(rotation.targetSpeed() - NOTCH, ""));
        button(BUTTON_FASTER, player -> rotation.setSpeed(rotation.targetSpeed() + NOTCH, ""));
        button(BUTTON_SLOWER_FINE, player -> rotation.setSpeed(rotation.targetSpeed() - 1, ""));
        button(BUTTON_FASTER_FINE, player -> rotation.setSpeed(rotation.targetSpeed() + 1, ""));
        for (int wheel = 0; wheel < WHEELS; wheel++) {
            final long step = place(wheel);
            button(BUTTON_WHEEL_UP + wheel, player -> rotation.setCapacity(turned(rotation.capacity(), step, 1), ""));
            button(BUTTON_WHEEL_DOWN + wheel, player -> rotation.setCapacity(turned(rotation.capacity(), step, -1),
                    ""));
        }
    }

    /** Opens the screen of the interface at {@code pos} for {@code player}, on the server. */
    public static InteractionResult open(final Level level, final BlockPos pos, final Player player,
                                         final Component title) {
        if (level instanceof ServerLevel server && player instanceof ServerPlayer serverPlayer) {
            final BlockEntity device = level.getBlockEntity(pos);
            final RotationalInterface rotation = device == null ? null : RotationalInterface.of(device);
            if (rotation != null) {
                final NamedDeviceOpening opening = openingOf(server, device, rotation.peripheral());
                serverPlayer.openMenu(new SimpleMenuProvider((id, inventory, p) -> new RotationalInterfaceMenu(id,
                        inventory, device, rotation, opening), title),
                        buf -> opening.write(buf, MAX_NAME));
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    /** The client's menu, on its own copy of the interface standing at the opening's position. */
    public static RotationalInterfaceMenu fromNetwork(final int containerId, final Inventory inventory,
                                                      final RegistryFriendlyByteBuf buf) {
        final NamedDeviceOpening opening = NamedDeviceOpening.read(buf, MAX_NAME);
        final BlockEntity device = inventory.player.level().getBlockEntity(opening.pos());
        final RotationalInterface rotation = device == null ? null : RotationalInterface.of(device);
        if (rotation == null) {
            throw new IllegalStateException("a menu was opened on a Rotational Interface at " + opening.pos()
                    + " the client does not have");
        }
        return new RotationalInterfaceMenu(containerId, inventory, device, rotation, opening);
    }

    /** The interface as the side this menu lives on sees it. */
    public RotationalInterface rotation() {
        return rotation;
    }

    /** What a thumbwheel counts: 1000, 100, 10, 1 from the left. */
    public static long place(final int wheel) {
        long step = 1;
        for (int i = wheel; i < WHEELS - 1; i++) {
            step *= 10;
        }
        return step;
    }

    /*
     * The capacity with one thumbwheel turned a digit: within what the wheels show, so turning one past 9 or below 0
     * rolls it round as a real thumbwheel does, leaving the others where they are.
     */
    private static long turned(final long capacity, final long step, final int by) {
        final long shown = Math.min(capacity, place(0) * 10 - 1);
        final long digit = shown / step % 10;
        final long next = (digit + by + 10) % 10;
        return shown + (next - digit) * step;
    }
}
