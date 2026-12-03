/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration.create;

import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity;
import dev.jstech.computers.blockentity.INamedDevice;
import dev.jstech.computers.integration.IntegrationBlocks;
import dev.jstech.core.blockentity.BlockEntityFields;
import dev.jstech.core.jstechseries.peripheral.IPeripheralEndpoint;
import dev.jstech.core.jstechseries.peripheral.PeripheralCableType;
import dev.jstech.core.moving.BlockMove;
import dev.jstech.core.moving.IMovesWithStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;

/**
 * A Rotational Interface's block entity, Create's kind of generator: it turns its shaft at what its state asks while it
 * drives and its computer powers it, giving the stress capacity asked, and otherwise is a plain member of its network,
 * asking nothing of it; every tick it writes into its state what it reads of the network.
 *
 * <p>Its own fields are kept apart from Create's under {@value #FIELDS}, since Create already writes a speed, a stress
 * and a capacity of its own into the same save.
 */
final class KineticRotationalInterfaceBlockEntity extends GeneratingKineticBlockEntity
        implements RotationalInterface.Holder, IPeripheralEndpoint, INamedDevice, IMovesWithStructures {

    private final BlockEntityFields fields = BlockEntityFields.of(this);
    private final RotationalInterface rotation = new RotationalInterface(fields, this, this::driveChanged);
    /* What its shaft was last made to turn at and give, so a change of either, or of its power, is passed on. */
    private int lastDriven;
    private long lastGiven;

    /* The key its own fields are saved and sent under. */
    private static final String FIELDS = "JscDevice";

    KineticRotationalInterfaceBlockEntity(final BlockPos pos, final BlockState state) {
        super(IntegrationBlocks.ROTATIONAL_INTERFACE_BE.get(), pos, state);
    }

    /** Its fields, saved and sent apart from Create's. */
    BlockEntityFields fields() {
        return fields;
    }

    @Override
    public RotationalInterface rotation() {
        return rotation;
    }

    @Override
    public float getGeneratedSpeed() {
        return convertToDirection(rotation.drivenSpeed(), getBlockState().getValue(DirectionalKineticBlock.FACING));
    }

    /* Create counts a generator's capacity per RPM it turns at; the interface gives its whole figure at any speed. */
    @Override
    public float calculateAddedStressCapacity() {
        final int rpm = Math.abs(rotation.drivenSpeed());
        final float perRpm = rpm == 0 ? 0 : (float) rotation.drivenCapacity() / rpm;
        this.lastCapacityProvided = perRpm;
        return perRpm;
    }

    @Override
    public void tick() {
        super.tick();
        if (level instanceof ServerLevel server) {
            rotation.peripheral().tick(server, worldPosition);
            rotation.sensed(getSpeed(), stress, capacity, isOverStressed());
            if (rotation.drivenSpeed() != lastDriven || rotation.drivenCapacity() != lastGiven) {
                driveChanged();
            }
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();
        fields.attached(level);
    }

    @Override
    public void invalidate() {
        super.invalidate();
        fields.detached(level);
    }

    @Override
    protected void write(final CompoundTag tag, final HolderLookup.Provider registries, final boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (clientPacket) {
            tag.put(FIELDS, fields.writeClient(registries));
        } else {
            final CompoundTag own = new CompoundTag();
            fields.save(own, registries);
            tag.put(FIELDS, own);
        }
    }

    @Override
    protected void read(final CompoundTag tag, final HolderLookup.Provider registries, final boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        final CompoundTag own = tag.getCompound(FIELDS);
        if (clientPacket) {
            fields.readClient(own, registries);
        } else {
            fields.load(own, registries);
        }
    }

    @Override
    public void moved(final BlockPos was, final BlockMove move) {
        fields.moved(was, move);
    }

    @Override
    public PeripheralCableType cableType() {
        return rotation.peripheral().cableType();
    }

    @Override
    public Optional<Long> linkedOwner() {
        return rotation.peripheral().linkedOwner();
    }

    @Override
    public void onOwnerLinked(final long ownerPos) {
        rotation.peripheral().linked(ownerPos);
    }

    @Override
    public void onOwnerUnlinked() {
        rotation.peripheral().unlinked();
    }

    @Override
    public String name() {
        return rotation.peripheral().name();
    }

    /* On the server only, once it is in a world: its shaft takes the speed and capacity its state asks now. */
    private void driveChanged() {
        if (level instanceof ServerLevel) {
            lastDriven = rotation.drivenSpeed();
            lastGiven = rotation.drivenCapacity();
            updateGeneratedRotation();
        }
    }
}
