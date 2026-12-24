/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.backup.BackupService;
import dev.jstech.computers.backup.ITapeHost;
import dev.jstech.computers.block.ServerRackBlock;
import dev.jstech.computers.block.ServerRackStructure;
import dev.jstech.computers.item.RackUnitItem;
import dev.jstech.computers.rack.RackChassis;
import dev.jstech.computers.rack.RackLayout;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * A Server Rack, the Supercomputer Rack and the AI Rack: the 2 x 3 x 2 cabinet whose rack units seat servers and the
 * rack's own equipment (KVM switch, UPS, cooling, PDU, Tape Libraries). Its block decides its era and which chassis it
 * seats; the server machinery it shares with the Floor Server lives in {@link AbstractServerHostBlockEntity}.
 */
public class ServerRackBlockEntity extends AbstractServerHostBlockEntity implements ITapeHost {

    /* The HBW Interface that runs this cabinet's nodes, and when it last said so; not saved, it says so every tick. */
    private long runBy;
    private long runBySeenAt = Long.MIN_VALUE;

    /* How long, in ticks, an interface that has said nothing still has the cabinet's nodes. */
    private static final long RUN_BY_FOR = 2L;

    public ServerRackBlockEntity(final BlockPos pos, final BlockState state) {
        super(ComputingModule.SERVER_RACK_BE.get(), pos, state);
    }

    /** A cabinet of a shape of its own, as the immersion tank is, with its own block entity type. */
    protected ServerRackBlockEntity(final BlockEntityType<?> type, final BlockPos pos, final BlockState state) {
        super(type, pos, state);
    }

    /**
     * Whether the HBW Interface at {@code hub}, which found this cabinet on its fabric this tick, is the one that runs
     * its nodes: of several that find it, the one at the lowest position, so a node is one supercomputer's however
     * many interfaces stand on its cable. One that is gone, or has come off the fabric, gives it up a moment later.
     */
    public boolean ranBy(final long hub, final long gameTime) {
        final boolean stands = runBySeenAt != Long.MIN_VALUE && gameTime >= runBySeenAt
                && gameTime - runBySeenAt <= RUN_BY_FOR;
        if (stands && runBy < hub) {
            return false;
        }
        runBy = hub;
        runBySeenAt = gameTime;
        return true;
    }

    /** The era of this cabinet, read from its block. */
    public Era rackEra() {
        return getBlockState().getBlock() instanceof ServerRackBlock rack ? rack.era() : HardwareEra.STANDARD;
    }

    /** The era of the rack's cabinet, which the block decides. */
    @Override
    public Era hostEra() {
        return rackEra();
    }

    /** The kind of cabinet this rack is: which computers it takes. One block entity class serves every type. */
    @Override
    public RackChassis.RackType rackType() {
        return getBlockState().getBlock() instanceof ServerRackBlock rack
                ? rack.rackType() : RackChassis.RackType.SERVER;
    }

    @Override
    @Nullable
    public Level tapeLevel() {
        return level;
    }

    @Override
    public BlockPos tapeHostPos() {
        return getBlockPos();
    }

    /** The era of the Tape Library topped at {@code row}, the 2U unit there, or none when no library is. */
    @Override
    @Nullable
    public Era libraryEra(final int row) {
        final RackLayout.Unit unit = RackLayout.unitAt(row, mountedUnits());
        return unit != null && unit.role() == RackLayout.Role.LIBRARY && unit.topU() == row
                && getServers().getStackInSlot(row).getItem() instanceof RackUnitItem item ? item.era() : null;
    }

    /** The front slots the library topped at {@code row} keeps its tapes in, row by row of its height. */
    @Override
    public List<Integer> tapeSlots(final int row) {
        final List<RackLayout.Unit> mounted = mountedUnits();
        final RackLayout.Unit here = RackLayout.unitAt(row, mounted);
        final List<Integer> out = new ArrayList<>();
        for (int r = row; here != null && r < row + here.heightU(); r++) {
            for (int column = 0; column < RackLayout.SLOTS_PER_U; column++) {
                if (layout().roleAt(r, column, mounted) == RackLayout.SlotRole.TAPE) {
                    out.add(r * RackLayout.SLOTS_PER_U + column);
                }
            }
        }
        return out;
    }

    @Override
    public IItemHandlerModifiable tapes() {
        return getFrontSlots();
    }

    @Override
    public void tapesWritten() {
        setChanged();
    }

    @Override
    protected List<BlockPos> footprint(final BlockPos origin, final Direction facing) {
        return ServerRackStructure.allPositions(origin, facing);
    }

    @Override
    protected void tickTapeWork(final ServerLevel level) {
        BackupService.tick(level, this, CAPACITY_U);
    }
}
