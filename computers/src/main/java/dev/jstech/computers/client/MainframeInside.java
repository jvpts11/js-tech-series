/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.blockentity.AbstractCabinetComputerBlockEntity;
import dev.jstech.core.client.model.kit.IKitDriver;
import dev.jstech.core.model.ModelAnimator;
import dev.jstech.core.model.ModelPose;

import static dev.jstech.computers.blockentity.AbstractCabinetComputerBlockEntity.DISK_SLOTS;
import static dev.jstech.computers.blockentity.AbstractCabinetComputerBlockEntity.DISK_SLOTS_START;
import static dev.jstech.computers.blockentity.AbstractCabinetComputerBlockEntity.GPU_SLOTS;
import static dev.jstech.computers.blockentity.AbstractCabinetComputerBlockEntity.GPU_SLOTS_START;
import static dev.jstech.computers.blockentity.AbstractCabinetComputerBlockEntity.MOTHERBOARD_SLOT;
import static dev.jstech.computers.blockentity.AbstractCabinetComputerBlockEntity.PSU_SLOT;

/**
 * What the inside of a Mainframe's or a WAN Gateway's cabinet ({@link CabinetInside}) shows of the parts in it: a
 * numbered cover over each slot with no card, the supply's front while there is one, a coloured latch on the sled of
 * each disk, and the cables only between parts that are both in: the power from the supply to the board and up to each
 * card, each disk's lead to the board, or on the older ones the one ribbon they share.
 */
final class MainframeInside implements IKitDriver<AbstractCabinetComputerBlockEntity> {

    static final MainframeInside SHOWN = new MainframeInside();

    private static final String POWER = "power";
    private static final String SUPPLY = "psu_face";
    private static final String RIBBON = "ribbon";
    private static final String DATA_PLUG = "data_plug";
    private static final String[] BLANKS = DeviceLamps.numbered("blank_", GPU_SLOTS);
    private static final String[] RISERS = DeviceLamps.numbered("riser_", GPU_SLOTS);
    private static final String[] CARD_POWER = DeviceLamps.numbered("card_power_", GPU_SLOTS);
    private static final String[] DATA = DeviceLamps.numbered("data_", DISK_SLOTS);
    private static final String[] DISKS_IN = DeviceLamps.numbered("disk_in_", DISK_SLOTS);
    private static final String[] DISKS_OUT = DeviceLamps.numbered("disk_out_", DISK_SLOTS);

    private MainframeInside() {
    }

    @Override
    public void drive(final AbstractCabinetComputerBlockEntity cabinet, final ModelAnimator animator,
                      final double seconds) {
    }

    @Override
    public void move(final AbstractCabinetComputerBlockEntity cabinet, final ModelPose pose, final double seconds) {
        final boolean board = cabinet.hardwareInstalled(MOTHERBOARD_SLOT);
        final boolean supply = cabinet.hardwareInstalled(PSU_SLOT);
        final boolean powered = board && supply;
        DeviceLamps.show(pose, SUPPLY, supply);
        DeviceLamps.show(pose, POWER, powered);
        int highest = -1;
        for (int slot = 0; slot < GPU_SLOTS; slot++) {
            final boolean card = cabinet.hardwareInstalled(GPU_SLOTS_START + slot);
            DeviceLamps.show(pose, BLANKS[slot], !card);
            DeviceLamps.show(pose, CARD_POWER[slot], card && powered);
            if (card) {
                highest = slot;
            }
        }
        for (int slot = 0; slot < GPU_SLOTS; slot++) {
            DeviceLamps.show(pose, RISERS[slot], powered && slot == highest);
        }
        boolean disks = false;
        for (int bay = 0; bay < DISK_SLOTS; bay++) {
            final boolean disk = cabinet.hardwareInstalled(DISK_SLOTS_START + bay);
            DeviceLamps.show(pose, DISKS_IN[bay], disk);
            DeviceLamps.show(pose, DISKS_OUT[bay], !disk);
            DeviceLamps.show(pose, DATA[bay], disk && board);
            disks |= disk;
        }
        DeviceLamps.show(pose, DATA_PLUG, disks && board);
        DeviceLamps.show(pose, RIBBON, disks && board);
    }

    @Override
    public boolean movesBones() {
        return true;
    }
}
