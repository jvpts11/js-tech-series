/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.menu;

import dev.jstech.computers.block.HouseWorkstationBlock;
import dev.jstech.computers.block.WorkstationComputerBlock;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.gui.layout.AssemblyGeometry;
import dev.jstech.computers.gui.layout.HouseWorkstationLayout;
import dev.jstech.computers.gui.layout.PersonalComputerLayout;
import dev.jstech.computers.gui.layout.WorkstationComputerLayout;
import dev.jstech.computers.hardware.HouseWorkstation;
import dev.jstech.computers.registry.ComputingMenus;
import dev.jstech.core.menu.MenuOpening;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.Nullable;

/**
 * Menu for the Personal Computer, and for the Workstation Computer, whose role is the PC's: a single hardware-assembly
 * surface (motherboard, PSU, CPU, RAM, GPU, disks, each restricted to its component category and clamped to the count
 * the installed motherboard offers) plus the player inventory, laid out on the machine's own tower.
 */
public class PersonalComputerMenu extends AbstractAssemblyComputerMenu {

    private final PersonalComputerBlockEntity blockEntity;
    private final boolean workstation;
    /* Whether its tower shows a second row it takes no more, as it was when the window opened. */
    private final boolean secondRow;
    /* The house workstation it is, one of Sun's; null for any other machine. */
    @Nullable
    private final HouseWorkstation house;

    public PersonalComputerMenu(final int containerId, final Inventory playerInventory,
                                final PersonalComputerBlockEntity be) {
        super(ComputingMenus.PERSONAL_COMPUTER_MENU.get(), containerId, playerInventory, be, geometryOf(be), "gpu");
        this.blockEntity = be;
        this.house = houseOf(be);
        this.workstation = house != null || isWorkstation(be);
        this.secondRow = be.keepsSecondRow();
    }

    public static PersonalComputerMenu fromNetwork(final int containerId, final Inventory playerInventory,
                                                   final RegistryFriendlyByteBuf buf) {
        return new PersonalComputerMenu(containerId, playerInventory,
                MenuOpening.blockEntity(playerInventory, buf, PersonalComputerBlockEntity.class));
    }

    public int networkServerCount() {
        return blockEntity.assemblyServerCount();
    }

    /** Whether the machine is a Workstation Computer, drawn on its wide tower and named so. */
    public boolean workstation() {
        return workstation;
    }

    /**
     * Whether a Personal Computer's tower shows the second row of a workstation's board: one it was built on in an
     * earlier version, and keeps.
     */
    public boolean secondRow() {
        return secondRow;
    }

    /** The house workstation it is, drawn on its own case with its board's seats; null for any other machine. */
    @Nullable
    public HouseWorkstation house() {
        return house;
    }

    /*
     * The case the machine's slots are seated on: a house workstation's own, the Workstation Computer's wide tower,
     * or the PC's.
     */
    private static AssemblyGeometry geometryOf(final PersonalComputerBlockEntity be) {
        final HouseWorkstation machine = houseOf(be);
        if (machine != null) {
            return HouseWorkstationLayout.geometry(machine);
        }
        return isWorkstation(be) ? WorkstationComputerLayout.geometry(caseEra(be), be.computer().cooling())
                : PersonalComputerLayout.geometry(caseEra(be), be.computer().cooling(), be.keepsSecondRow());
    }

    private static boolean isWorkstation(final PersonalComputerBlockEntity be) {
        return be.getBlockState().getBlock() instanceof WorkstationComputerBlock;
    }

    @Nullable
    private static HouseWorkstation houseOf(final PersonalComputerBlockEntity be) {
        return be.getBlockState().getBlock() instanceof HouseWorkstationBlock block ? block.machine() : null;
    }
}
