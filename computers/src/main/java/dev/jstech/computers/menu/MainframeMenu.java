/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.menu;

import dev.jstech.computers.block.HouseMainframeBlock;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.SubframeBlockEntity;
import dev.jstech.computers.gui.layout.MainframeLayout;
import dev.jstech.computers.registry.ComputingMenus;
import dev.jstech.core.gui.layout.GuiLayout;
import dev.jstech.core.jstechseries.network.FailoverRole;
import dev.jstech.core.menu.MenuOpening;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

/**
 * Menu for the Mainframe and the Subframe: a cabinet's slots and buttons ({@link AbstractCabinetMenu}), with its
 * failover switch and what only a Mainframe shows synced for the screen: its queues and their speeds, its RAM buffer,
 * its network's state and its operations. A Subframe has a slot more, its second supply's.
 */
public class MainframeMenu extends AbstractCabinetMenu<MainframeBlockEntity> {

    public static final int BUTTON_FAILOVER = 2;

    public MainframeMenu(final int containerId, final Inventory playerInventory, final MainframeBlockEntity be) {
        super(ComputingMenus.MAINFRAME_MENU.get(), containerId, playerInventory, be,
                be.madeToLend() ? MainframeLayout.subframe() : MainframeLayout.geometry(),
                (into, layout, onBoard) -> {
                    if (be instanceof SubframeBlockEntity subframe) {
                        final GuiLayout.SlotPosition at = layout.slotAt("psu_1");
                        into.add(new SupplySlot(subframe.spare(), 0, at.x(), at.y(), onBoard));
                    }
                });
        // A Subframe has no failover to throw: its switch there is its door's.
        button(BUTTON_FAILOVER, p -> {
            if (be.madeToLend()) {
                be.toggleServicePanel();
            } else {
                be.toggleFailover();
            }
        });
        if (!playerInventory.player.level().isClientSide()) {
            be.windowOpened();
        }
    }

    public static MainframeMenu fromNetwork(final int containerId, final Inventory playerInventory,
                                            final RegistryFriendlyByteBuf buf) {
        return new MainframeMenu(containerId, playerInventory,
                MenuOpening.blockEntity(playerInventory, buf, MainframeBlockEntity.class));
    }

    /** Whether the machine is a Subframe, made to lend: it has no failover switch and runs no operations of its own. */
    public boolean madeToLend() {
        return blockEntity().madeToLend();
    }

    /** The Subframe the window is of, which says what it adds to its Mainframe; null for a Mainframe. */
    @Nullable
    public SubframeBlockEntity subframe() {
        return blockEntity() instanceof SubframeBlockEntity subframe ? subframe : null;
    }

    public int parallelQueues() {
        return blockEntity().assemblyParallelQueues();
    }

    /** How fast one of its queues runs, in items per tick: 0 the processor's, then a graphics card's each. */
    public int queueSpeed(final int queue) {
        return blockEntity().assemblyQueueSpeed(queue);
    }

    public long ramBuffer() {
        return blockEntity().assemblyRamBuffer();
    }

    public int networkState() {
        return blockEntity().assemblyNetworkState();
    }

    public int pendingOps() {
        return blockEntity().assemblyPendingOps();
    }

    public int runningOps() {
        return blockEntity().assemblyRunningOps();
    }

    public long completedOps() {
        return blockEntity().assemblyCompletedOps();
    }

    public boolean failoverEnabled() {
        return blockEntity().assemblyFailoverEnabled();
    }

    public FailoverRole failoverRole() {
        return blockEntity().assemblyFailoverRole();
    }

    /** The pictures a maker's own Mainframe's case is drawn with, its cabinet's; null for an era's Mainframe. */
    @Nullable
    public String cabinetPicture() {
        return blockEntity().getBlockState().getBlock() instanceof HouseMainframeBlock house
                ? house.cabinetModel() : null;
    }

    @Override
    public void removed(final Player player) {
        super.removed(player);
        if (!player.level().isClientSide()) {
            blockEntity().windowClosed();
        }
    }
}
