/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.abandoned;

import dev.jstech.computers.block.ServerRackBlock;
import dev.jstech.computers.blockentity.ImmersionTankBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.chain.machine.ComputerKit;
import dev.jstech.computers.item.RackUnitItem;
import dev.jstech.computers.plant.ImmersionFluids;
import dev.jstech.computers.power.UpsRating;
import dev.jstech.computers.rack.RackLayout;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * What the racks of an abandoned building hold as it is placed (computers/docs/design/survival.md, "Abandoned
 * buildings"), by the role their mark names: servers between a supply unit at the foot and a switch at the top; storage
 * servers with their disks; a backup row's Tape Libraries, some with a tape left in; an AI Rack its AI Servers and
 * their units; a supercomputer's rack its nodes, each with its co-processor; and an immersion tank its servers standing
 * in their fluid. A ruin's rows a third empty, its servers half there, their disks gone and its tanks drained.
 */
final class AbandonedRacks {

    private static final int LAST_ROW = ServerRackBlockEntity.CAPACITY_U - 1;
    /* The rows a unit two high stands on in a rack with a supply at its foot: each other one from the second. */
    private static final int[] TALL_ROWS = {1, 3, 5};
    /* A supercomputer's rack's: every other one, a node standing two high. */
    private static final int NODE_ROWS = 2;
    /* The share of a ruined rack's rows that stand empty. */
    private static final float EMPTY_ROW = 1.0F / 3.0F;
    /* One of so many of the Exa's server racks lends its servers memory over CXL. */
    private static final int CXL_RACKS = 4;
    private static final int CXL_POOL_ROW = 4;
    private static final int CXL_SWITCH_ROW = 6;
    private static final String CXL_SWITCH = "cxl_switch";
    private static final String CXL_POOL = "cxl_memory_pool";
    /* The disks a storage server was left with, and one of so many Tape Libraries with a tape in it. */
    private static final int STORAGE_DISKS = 2;
    private static final int TAPED_LIBRARIES = 3;
    private static final String PHI_STANDARD = "phi_5100";
    private static final String PHI_ADVANCED = "phi_9000";

    private AbandonedRacks() {
    }

    /**
     * The rack marked at {@code placed}, filled as its mark says, its servers' bays with {@code drives} of its era;
     * nothing when no rack stands there.
     */
    static @Nullable CompoundTag fill(final LevelReader level, final StructureTemplate.StructureBlockInfo placed,
                                      final CompoundTag mark, final Era era, final boolean working,
                                      final Function<Era, ItemStack> drives, final RandomSource random) {
        if (!(placed.state().getBlock() instanceof ServerRackBlock block)
                || !(block.newBlockEntity(placed.pos(), placed.state()) instanceof ServerRackBlockEntity rack)) {
            return null;
        }
        final Era own = AbandonedFills.eraOf(mark, era);
        final boolean broken = mark.getBoolean("broken") || !working;
        final Rows rows = new Rows(rack, own, broken, drives, random);
        switch (mark.getString("role")) {
            case "supercomputer" -> supercomputer(rows);
            case "storage" -> storage(rows);
            case "tape" -> tapes(rows);
            case "ai" -> ai(rows);
            case "tank" -> tank(rows);
            default -> servers(rows);
        }
        // A working building's racks stand with their UPS charged, as its battery banks are.
        final UpsRating ups = RackUnitItem.rackUps(ServerRackBlockEntity.CAPACITY_U,
                rack.getServers()::getStackInSlot);
        if (working && ups != null) {
            rack.setUpsCharge(ups.batteryJoules());
        }
        return rack.saveWithFullMetadata(level.registryAccess());
    }

    private static void servers(final Rows rows) {
        rows.unit(0, AbandonedLoadouts.rackUps(rows.era));
        // Drawn before the rows, so a rack of any other era draws its own as it always did.
        final boolean lends = rows.era.isAtLeast(HardwareEra.EXA) && rows.random.nextInt(CXL_RACKS) == 0;
        for (int row = 1; row < LAST_ROW; row++) {
            if (!lends || row < CXL_POOL_ROW) {
                rows.server(row, AbandonedLoadouts.server(rows.era), 1);
            }
        }
        if (lends) {
            rows.unit(CXL_POOL_ROW, AbandonedLoadouts.named(CXL_POOL));
            rows.unit(CXL_SWITCH_ROW, AbandonedLoadouts.named(CXL_SWITCH));
        }
        rows.unit(LAST_ROW, AbandonedLoadouts.kvmSwitch(rows.era));
    }

    private static void storage(final Rows rows) {
        rows.unit(0, AbandonedLoadouts.rackUps(rows.era));
        for (final int row : TALL_ROWS) {
            rows.server(row, AbandonedLoadouts.storageServer(rows.era), STORAGE_DISKS);
        }
        rows.unit(LAST_ROW, AbandonedLoadouts.kvmSwitch(rows.era));
    }

    private static void tapes(final Rows rows) {
        rows.unit(0, AbandonedLoadouts.rackUps(rows.era));
        int left = 0;
        for (final int row : TALL_ROWS) {
            if (rows.unit(row, AbandonedLoadouts.unit(rows.era, "tape_library"))
                    && rows.random.nextInt(TAPED_LIBRARIES) == 0) {
                left++;
            }
        }
        rows.unit(LAST_ROW, AbandonedLoadouts.kvmSwitch(rows.era));
        for (final int slot : rows.rack.frontSlotsOf(RackLayout.SlotRole.TAPE)) {
            final ItemStack tape = AbandonedLoadouts.tape(rows.era);
            if (left > 0 && rows.rack.getFrontSlots().insertItem(slot, tape, false).isEmpty()) {
                left--;
            }
        }
    }

    /* An AI Rack as its era's stands: its two AI Servers, the switches that join their cards and the racks, and its
     * Power Shelf or its own CDU. */
    private static void ai(final Rows rows) {
        final Era era = rows.era;
        if (era.isAtLeast(HardwareEra.EXA)) {
            rows.unit(0, AbandonedLoadouts.unit(era, "ai_power_shelf"));
            rows.aiServer(1);
            rows.unit(3, AbandonedLoadouts.unit(era, "gpu_interconnect_switch"));
            rows.aiServer(4);
            rows.unit(6, AbandonedLoadouts.unit(era, "high_compute_switch"));
            rows.unit(LAST_ROW, AbandonedLoadouts.named(CXL_SWITCH));
        } else if (era.isAtLeast(HardwareEra.ADVANCED)) {
            rows.unit(0, AbandonedLoadouts.unit(era, "high_compute_switch"));
            rows.aiServer(1);
            rows.unit(3, AbandonedLoadouts.unit(era, "gpu_interconnect_switch"));
            rows.aiServer(4);
            rows.unit(6, AbandonedLoadouts.unit(era, "rack_cdu"));
        } else {
            rows.unit(0, AbandonedLoadouts.unit(era, "high_compute_switch"));
            rows.unit(1, AbandonedLoadouts.unit(era, "gpu_interconnect_switch"));
            rows.aiServer(2);
            rows.aiServer(4);
            rows.unit(6, AbandonedLoadouts.unit(era, "ai_power_shelf"));
            rows.unit(LAST_ROW, AbandonedLoadouts.named("vent_panel"));
        }
    }

    private static void supercomputer(final Rows rows) {
        for (int row = 0; row <= LAST_ROW; row += NODE_ROWS) {
            if (rows.empty()) {
                continue;
            }
            final List<ItemStack> parts = new ArrayList<>(AbandonedLoadouts.serverParts(rows.era));
            parts.add(AbandonedLoadouts.named(HardwareEra.withParts(rows.era) == HardwareEra.ADVANCED ? PHI_ADVANCED
                    : PHI_STANDARD));
            rows.seat(row, AbandonedLoadouts.node(rows.era), parts, 1);
        }
    }

    private static void tank(final Rows rows) {
        for (int seat = 0; seat <= LAST_ROW; seat++) {
            rows.server(seat, AbandonedLoadouts.server(rows.era), 0);
        }
        if (!rows.broken && rows.rack instanceof ImmersionTankBlockEntity tank) {
            tank.immersionFluid().setFluid(new FluidStack(ImmersionFluids.TWO_PHASE_FLUID.get(),
                    ImmersionTankBlockEntity.CAPACITY));
        }
    }

    /**
     * A rack being filled, row by row.
     *
     * @param rack   the rack, standing nowhere yet
     * @param era    the era of what it holds
     * @param broken whether it stands in ruin
     * @param drives a drive of an era, for a server's bay
     * @param random what decides what a ruin has lost
     */
    private record Rows(ServerRackBlockEntity rack, Era era, boolean broken, Function<Era, ItemStack> drives,
                        RandomSource random) {

        /* Whether the next row of a ruin stands empty. */
        boolean empty() {
            return broken && random.nextFloat() < EMPTY_ROW;
        }

        /* A unit in its row, unless the ruin lost it; whether it is there. */
        boolean unit(final int row, final ItemStack unit) {
            return !empty() && rack.getServers().insertItem(row, unit, false).isEmpty();
        }

        /* A server of the era in its row with {@code disks} of its era's disks, or what a ruin left of it. */
        void server(final int row, final ItemStack shell, final int disks) {
            if (!empty()) {
                seat(row, shell, AbandonedLoadouts.serverParts(era), disks);
            }
        }

        /* An AI Server of the era with the accelerators left on its baseboard. */
        void aiServer(final int row) {
            if (!empty()) {
                seat(row, AbandonedLoadouts.unit(era, "ai_server"), AbandonedLoadouts.aiServerParts(era), 1);
            }
        }

        void seat(final int row, final ItemStack shell, final List<ItemStack> parts, final int disks) {
            final ComputerKit.Built built = ComputerKit.assemble(shell,
                    broken ? AbandonedFills.leftIn(parts, random) : parts);
            final ItemStackHandler servers = rack.getServers();
            if (servers.insertItem(row, built.computer().isEmpty() ? shell : built.computer(), false).isEmpty()
                    && !broken) {
                for (int disk = 0; disk < disks; disk++) {
                    rack.insertDrive(row, drives.apply(era));
                }
            }
        }
    }
}
