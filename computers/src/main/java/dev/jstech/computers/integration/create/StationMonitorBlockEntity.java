/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration.create;

import dev.jstech.computers.blockentity.INamedDevice;
import dev.jstech.computers.blockentity.NamedPeripheral;
import dev.jstech.computers.integration.IntegrationBlocks;
import dev.jstech.core.blockentity.SyncedBlockEntity;
import dev.jstech.core.blockentity.ValueField;
import dev.jstech.core.jstechseries.peripheral.IPeripheralEndpoint;
import dev.jstech.core.jstechseries.peripheral.PeripheralCableType;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * A Station Monitor's own state: its link to its computer and its name; what it last read of the station its lens
 * looks at; and the trains it holds at the platform. A held train is kept there while it waits at this station, its
 * schedule paused, and let go when it is sent on or no longer held; the monitor remembers which trains it paused
 * itself, so it never lets go of one Create paused.
 */
@TextHolder
public final class StationMonitorBlockEntity extends SyncedBlockEntity implements IPeripheralEndpoint, INamedDevice {

    private final NamedPeripheral peripheral = new NamedPeripheral(fields(), this, DEFAULT_NAME,
            StationMonitorBlockEntity::peripheralOf);
    /** The trains it holds at the platform. */
    private final ValueField<List<UUID>> held = fields().value("HeldTrains", UUIDUtil.CODEC.listOf(), List.of())
            .save();
    /** The trains whose schedule it paused itself, so that only these it lets go of. */
    private final ValueField<List<UUID>> paused = fields().value("PausedTrains", UUIDUtil.CODEC.listOf(), List.of())
            .save();
    /* What it last read of its station; read again every so often on the server. */
    private StationReport report = StationReport.EMPTY;
    private int clock;

    /** How often it reads its station, in ticks. */
    public static final int READ_EVERY = 10;
    /** What a monitor with no name of its own answers to. */
    public static final TextKey DEFAULT_NAME = TextKey.of("jsc.station_monitor.default_name", "Station Monitor");

    public StationMonitorBlockEntity(final BlockPos pos, final BlockState state) {
        super(IntegrationBlocks.STATION_MONITOR_BE.get(), pos, state);
        // Only the monitor that paused a train lets it go, so one broken or carried off lets go of its own first.
        fields().whenBroken((server, at) -> letGo(server));
        fields().whenMoved((was, move) -> {
            if (move.to() instanceof ServerLevel server) {
                letGo(server);
            }
        });
    }

    public static void serverTick(final Level level, final BlockPos pos, final BlockState state,
                                  final StationMonitorBlockEntity monitor) {
        if (level instanceof ServerLevel server) {
            monitor.peripheral.tick(server, pos);
            if (++monitor.clock >= READ_EVERY) {
                monitor.clock = 0;
                monitor.read(server);
            }
        }
    }

    /** The monitor whose block entity {@code there} is, or null. */
    public static @Nullable StationMonitorBlockEntity of(final BlockEntity there) {
        return there instanceof StationMonitorBlockEntity monitor ? monitor : null;
    }

    private static @Nullable NamedPeripheral peripheralOf(final BlockEntity there) {
        return there instanceof StationMonitorBlockEntity monitor ? monitor.peripheral : null;
    }

    /** Its link to its computer and its name. */
    public NamedPeripheral peripheral() {
        return peripheral;
    }

    /** What it last read of its station, each train marked held as it holds it; nothing while it is not powered. */
    public StationReport report() {
        return peripheral.live() ? report : StationReport.EMPTY;
    }

    /** Where the station its lens looks at stands. */
    public BlockPos stationPos() {
        return worldPosition.relative(getBlockState().getValue(StationMonitorBlock.FACING));
    }

    /** The train of the station's that answers to {@code name}, whatever the case of its letters, or null. */
    public @Nullable StationReport.Train train(final String name) {
        for (final StationReport.Train train : report().trains()) {
            if (train.name().equalsIgnoreCase(name)) {
                return train;
            }
        }
        return null;
    }

    /** Holds the train {@code train} at the platform, or lets it go; it is let go at once if it waits there now. */
    public void hold(final UUID train, final boolean holding) {
        final Set<UUID> now = new LinkedHashSet<>(held.get());
        if (holding ? now.add(train) : now.remove(train)) {
            held.set(List.copyOf(now));
            if (level instanceof ServerLevel server) {
                read(server);
            }
        }
    }

    /** Sends the train {@code train} on from the platform now, letting go of it if it was held: whether it went. */
    public boolean send(final UUID train) {
        hold(train, false);
        return level instanceof ServerLevel server && peripheral.live()
                && CreateComputers.stations().send(server, stationPos(), train);
    }

    /** Points the journey of the entry {@code entry} of the train's schedule at {@code station}: whether it did. */
    public boolean setDestination(final UUID train, final int entry, final String station) {
        return level instanceof ServerLevel server && peripheral.live()
                && CreateComputers.stations().setDestination(server, train, entry, station);
    }

    /** Opens the train's schedule in Create's own editor for {@code player}: whether it opened. */
    public boolean edit(final ServerPlayer player, final UUID train) {
        return peripheral.live() && CreateComputers.stations().edit(player, train);
    }

    @Override
    public PeripheralCableType cableType() {
        return peripheral.cableType();
    }

    @Override
    public Optional<Long> linkedOwner() {
        return peripheral.linkedOwner();
    }

    @Override
    public void onOwnerLinked(final long ownerPos) {
        peripheral.linked(ownerPos);
    }

    @Override
    public void onOwnerUnlinked() {
        peripheral.unlinked();
    }

    @Override
    public String name() {
        return peripheral.name();
    }

    /*
     * Reads its station, and keeps its holds: a held train waiting at the platform is paused; one it paused and no
     * longer holds, or that is no longer there, is let go. Unpowered, it reads nothing and lets go of every train.
     */
    private void read(final ServerLevel server) {
        final IStations stations = CreateComputers.stations();
        final boolean live = peripheral.live();
        report = live ? stations.report(server, stationPos()).holding(Set.copyOf(held.get())) : StationReport.EMPTY;
        final Set<UUID> mine = new LinkedHashSet<>(paused.get());
        final Set<UUID> keep = new LinkedHashSet<>();
        final StationReport.Train standing = report.atPlatform();
        if (standing != null && standing.held() && stations.pause(server, stationPos(), standing.id(), true)) {
            keep.add(standing.id());
        }
        for (final UUID train : mine) {
            if (!keep.contains(train)) {
                stations.pause(server, stationPos(), train, false);
            }
        }
        if (!keep.equals(mine)) {
            paused.set(List.copyOf(keep));
        }
    }

    /*
     * Lets go of every train it paused: Create saves the pause with the train, which would stand at the platform for
     * good once the monitor that paused it is gone.
     */
    private void letGo(final ServerLevel server) {
        final IStations stations = CreateComputers.stations();
        for (final UUID train : paused.get()) {
            stations.pause(server, stationPos(), train, false);
        }
        paused.set(List.of());
    }
}
