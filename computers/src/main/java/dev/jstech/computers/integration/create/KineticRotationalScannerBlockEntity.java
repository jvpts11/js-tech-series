/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration.create;

import com.simibubi.create.content.kinetics.KineticNetwork;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import dev.jstech.computers.blockentity.INamedDevice;
import dev.jstech.computers.integration.IntegrationBlocks;
import dev.jstech.core.blockentity.BlockEntityFields;
import dev.jstech.core.jstechseries.peripheral.IPeripheralEndpoint;
import dev.jstech.core.jstechseries.peripheral.PeripheralCableType;
import dev.jstech.core.moving.BlockMove;
import dev.jstech.core.moving.IMovesWithStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * A Rotational Scanner's block entity, Create's kind: a member of its kinetic network that asks nothing of it, and
 * every second, while its computer powers it, reads the network whole into its state: each block with its speed, the
 * stress it asks and the capacity it gives, and the machines that process. Its own fields are kept apart from
 * Create's under {@value #FIELDS}.
 */
final class KineticRotationalScannerBlockEntity extends KineticBlockEntity
        implements RotationalScanner.Holder, IPeripheralEndpoint, INamedDevice, IMovesWithStructures {

    private final BlockEntityFields fields = BlockEntityFields.of(this);
    private final RotationalScanner scanner = new RotationalScanner(fields, this);
    private int clock;

    private static final String FIELDS = "JscDevice";

    KineticRotationalScannerBlockEntity(final BlockPos pos, final BlockState state) {
        super(IntegrationBlocks.ROTATIONAL_SCANNER_BE.get(), pos, state);
    }

    BlockEntityFields fields() {
        return fields;
    }

    @Override
    public RotationalScanner scanner() {
        return scanner;
    }

    @Override
    public void tick() {
        super.tick();
        if (level instanceof ServerLevel server) {
            scanner.peripheral().tick(server, worldPosition);
            if (++clock >= RotationalScanner.SCAN_EVERY) {
                clock = 0;
                scanner.scanned(scanner.peripheral().live() ? read(server) : RotationalScanner.Scan.EMPTY);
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
        return scanner.peripheral().cableType();
    }

    @Override
    public Optional<Long> linkedOwner() {
        return scanner.peripheral().linkedOwner();
    }

    @Override
    public void onOwnerLinked(final long ownerPos) {
        scanner.peripheral().linked(ownerPos);
    }

    @Override
    public void onOwnerUnlinked() {
        scanner.peripheral().unlinked();
    }

    @Override
    public String name() {
        return scanner.peripheral().name();
    }

    /*
     * The network as it stands: every loaded block of it (the unloaded ones Create only counts), nearest first so a
     * network past the most a scan keeps loses its farthest blocks; its machines; its totals as Create works them out.
     */
    private RotationalScanner.Scan read(final ServerLevel server) {
        if (!hasNetwork()) {
            return new RotationalScanner.Scan(Math.round(getSpeed()), 0, 0, false, List.of(), List.of(),
                    server.getGameTime());
        }
        final KineticNetwork network = getOrCreateNetwork();
        final List<KineticBlockEntity> blocks = new ArrayList<>(network.members.keySet());
        blocks.removeIf(block -> block.isRemoved() || block.getLevel() != server);
        blocks.sort((one, other) -> Double.compare(one.getBlockPos().distSqr(worldPosition),
                other.getBlockPos().distSqr(worldPosition)));
        final List<RotationalScanner.Member> members = new ArrayList<>();
        final List<RotationalScanner.Machine> machines = new ArrayList<>();
        final Map<KineticBlockEntity, Float> sources = network.sources;
        for (final KineticBlockEntity block : blocks) {
            if (members.size() == RotationalScanner.MOST_MEMBERS) {
                break;
            }
            final boolean source = sources.containsKey(block);
            final Float impact = network.members.get(block);
            final long stress = Math.round((impact == null ? 0 : impact) * Math.abs(block.getTheoreticalSpeed()));
            final long capacity = source ? Math.round(sources.get(block) * Math.abs(block.getGeneratedSpeed())) : 0;
            final String id = BuiltInRegistries.BLOCK.getKey(block.getBlockState().getBlock()).toString();
            members.add(new RotationalScanner.Member(block.getBlockState().getBlock().getName().getString(),
                    RotationalScanner.markOf(id, source), block.getBlockPos(), Math.round(block.getSpeed()), stress,
                    capacity, source));
            final RotationalScanner.Machine machine = CreateMachines.read(block);
            if (machine != null) {
                machines.add(machine);
            }
        }
        final float capacity = network.calculateCapacity();
        final float stress = network.calculateStress();
        return new RotationalScanner.Scan(Math.round(getSpeed()), Math.round(stress), Math.round(capacity),
                stress > capacity, List.copyOf(members), List.copyOf(machines), server.getGameTime());
    }
}
