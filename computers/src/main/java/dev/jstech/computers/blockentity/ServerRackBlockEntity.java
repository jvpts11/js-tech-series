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
import dev.jstech.computers.block.ServerRackBlock;
import dev.jstech.computers.block.ServerRackStructure;
import dev.jstech.computers.rack.RackChassis;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/**
 * A Server Rack, the Supercomputer Rack and the AI Rack: the 2 x 3 x 2 cabinet whose rack units seat servers and the
 * rack's own equipment (KVM switch, UPS, cooling, PDU, Tape Libraries). Its block decides its era and which chassis it
 * seats; the server machinery it shares with the Floor Server lives in {@link AbstractServerHostBlockEntity}.
 */
public class ServerRackBlockEntity extends AbstractServerHostBlockEntity {

    public ServerRackBlockEntity(final BlockPos pos, final BlockState state) {
        super(ComputingModule.SERVER_RACK_BE.get(), pos, state);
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
    protected List<BlockPos> footprint(final BlockPos origin, final Direction facing) {
        return ServerRackStructure.allPositions(origin, facing);
    }

    @Override
    protected void tickTapeWork(final ServerLevel level) {
        BackupService.tick(level, this);
    }
}
