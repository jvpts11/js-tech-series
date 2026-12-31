/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.jstechseries.energy;

import dev.jstech.core.blockentity.LongField;
import dev.jstech.core.jstechseries.energy.EnergyWay.Role;
import dev.jstech.core.text.Text;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import org.jetbrains.annotations.Nullable;

/**
 * The Portable FE Interface: the one for the game's FE, any mod's. What the block at the back of the one that gives
 * puts in it goes to the other, which pushes it into the block at its own back, as the game's generators do.
 */
public final class PortableFeInterfaceBlockEntity extends AbstractPortableEnergyInterfaceBlockEntity {

    private final LongField held = fields().longInteger("Fe", 0L).save();
    private final Side side = new Side();
    private @Nullable BlockCapabilityCache<IEnergyStorage, Direction> behind;

    /** The most FE it passes a tick; an estimate. */
    public static final int FE_A_TICK = 100_000;
    private static final int TICKS_HELD = 4;
    private static final int ROOM = FE_A_TICK * TICKS_HELD;

    public PortableFeInterfaceBlockEntity(final BlockPos pos, final BlockState state) {
        super(PortableEnergyInterfaces.feEntity(), pos, state);
    }

    /** The FE waiting in it. */
    public long held() {
        return this.held.get();
    }

    @Override
    public @Nullable IEnergyStorage fe(final @Nullable Direction from) {
        return this.isBack(from) ? this.side : null;
    }

    @Override
    protected void readLine(final ServerLevel level) {
        // Every FE line is alike.
    }

    @Override
    protected boolean meets(final AbstractPortableEnergyInterfaceBlockEntity other) {
        return other instanceof PortableFeInterfaceBlockEntity;
    }

    @Override
    protected long handTo(final AbstractPortableEnergyInterfaceBlockEntity other) {
        if (!(other instanceof PortableFeInterfaceBlockEntity fe)) {
            return 0L;
        }
        final long went = Math.min(Math.min(FE_A_TICK, this.held.get()), ROOM - fe.held.get());
        if (went > 0) {
            this.held.set(this.held.get() - went);
            fe.held.set(fe.held.get() + went);
        }
        return Math.max(0L, went);
    }

    /* Gives what it holds to the block at its back, as much as that takes. */
    @Override
    protected void pushOut(final ServerLevel level) {
        if (this.held.get() <= 0) {
            return;
        }
        if (this.behind == null) {
            final Direction back = this.facing().getOpposite();
            this.behind = BlockCapabilityCache.create(Capabilities.EnergyStorage.BLOCK, level,
                    this.worldPosition.relative(back), back.getOpposite());
        }
        final IEnergyStorage target = this.behind.getCapability();
        if (target != null && target.canReceive()) {
            final int taken = target.receiveEnergy((int) Math.min(FE_A_TICK, this.held.get()), false);
            this.held.set(this.held.get() - Math.max(0, taken));
        }
    }

    @Override
    protected Text rate(final long perTick) {
        return PortableEnergyInterfaces.FE_A_TICK.with(perTick);
    }

    /* Its back: it takes FE while it gives, and lets its FE be taken otherwise. */
    private final class Side implements IEnergyStorage {

        @Override
        public int receiveEnergy(final int toReceive, final boolean simulate) {
            final int taken = this.canReceive() ? (int) Math.max(0L, Math.min(Math.min(toReceive, FE_A_TICK),
                    ROOM - held.get())) : 0;
            if (taken > 0 && !simulate) {
                held.set(held.get() + taken);
            }
            return taken;
        }

        @Override
        public int extractEnergy(final int toExtract, final boolean simulate) {
            final int given = this.canExtract() ? (int) Math.max(0L, Math.min(Math.min(toExtract, FE_A_TICK),
                    held.get())) : 0;
            if (given > 0 && !simulate) {
                held.set(held.get() - given);
            }
            return given;
        }

        @Override
        public int getEnergyStored() {
            return (int) held.get();
        }

        @Override
        public int getMaxEnergyStored() {
            return ROOM;
        }

        @Override
        public boolean canExtract() {
            return role() != Role.GIVES;
        }

        @Override
        public boolean canReceive() {
            return role() == Role.GIVES;
        }
    }
}
