/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.NamedPeripheral;
import dev.jstech.computers.integration.create.LogisticsUplinkBlockEntity;
import dev.jstech.computers.integration.create.LogisticsUplinks;
import dev.jstech.computers.integration.create.RotationalInterface;
import dev.jstech.computers.integration.create.RotationalScanner;
import dev.jstech.computers.integration.create.StationMonitorBlockEntity;
import dev.jstech.computers.integration.create.StationReport;
import dev.jstech.core.uuid.NetworkUuid;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * J's Computers' blocks for other mods as what runs on a computer reaches them
 * (computers/docs/design/implementation.md, "Create"): its Rotational Interfaces and Scanners, the trains its Station
 * Monitors watch, by the names they answer to among those of the computer, and the Logistics Uplinks of its network,
 * by theirs.
 */
public final class DeviceService {

    private final AbstractComputerBlockEntity machine;
    private final ServerLevel level;

    public DeviceService(final AbstractComputerBlockEntity machine, final ServerLevel level) {
        this.machine = machine;
        this.level = level;
    }

    /** The machine's Rotational Interface that answers to {@code name}, or null. */
    public @Nullable RotationalInterface rotation(final String name) {
        return NamedPeripheral.linkedTo(level, machine, name, RotationalInterface::of, RotationalInterface::peripheral);
    }

    /** The machine's Rotational Scanner that answers to {@code name}, or null. */
    public @Nullable RotationalScanner scanner(final String name) {
        return NamedPeripheral.linkedTo(level, machine, name, RotationalScanner::of, RotationalScanner::peripheral);
    }

    /** The train called {@code name} that a Station Monitor of the machine watches, with that monitor; or null. */
    public @Nullable Watched train(final String name) {
        for (final StationMonitorBlockEntity monitor : NamedPeripheral.allLinkedTo(level, machine,
                StationMonitorBlockEntity::of)) {
            final StationReport.Train train = monitor.train(name);
            if (train != null) {
                return new Watched(monitor, train);
            }
        }
        return null;
    }

    /** The Logistics Uplink of the machine's network that answers to {@code name}, or null. */
    public @Nullable LogisticsUplinkBlockEntity uplink(final String name) {
        final NetworkUuid network = machine.networkUuid();
        return network == null ? null : LogisticsUplinks.of(level).named(network, name);
    }

    /** A train, and the Station Monitor of the machine that watches it. */
    public record Watched(StationMonitorBlockEntity monitor, StationReport.Train train) {
    }
}
