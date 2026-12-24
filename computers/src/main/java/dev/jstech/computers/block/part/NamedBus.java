/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.block.part;

import dev.jstech.computers.storage.ExternalDataPort;
import dev.jstech.computers.storage.IDataSink;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.cable.CableBlockEntity;
import dev.jstech.core.cable.Cables;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * Resolves a named bus on a network so a query can address it by name (FROM/TO &lt;name&gt;). A bus name is
 * the external endpoint it exposes: its external port is the inventory its mounted face touches, so a query
 * can pull from or push to that inventory through the bus. Names match case-insensitively; the first match
 * on the network's cabling wins.
 */
public final class NamedBus {

    private NamedBus() {
    }

    /**
     * A located bus: the cable hosting it and the face it is mounted on, enough to reach its external port. What is
     * moved into it finds the inventory again at every delivery, so one broken while the move is under way takes
     * nothing more.
     */
    public record Located(CableBlockEntity cable, Direction face) implements IDataSink {

        /** Whether the bus is there no more: taken off its cable, or gone out of the loaded world with it. */
        public boolean gone() {
            return cable.isRemoved() || !(cable.getPart(face) instanceof AbstractBusPart);
        }

        @Override
        public long insert(final StorageKey key, final long amount, final boolean simulate) {
            return gone() ? 0L : port().insert(key, amount, simulate);
        }

        /** What the bus reaches of the block it faces, as the bus itself does; nothing once the bus has gone. */
        public ExternalDataPort port() {
            return cable.getPart(face) instanceof AbstractBusPart bus ? bus.neighborPort()
                    : new ExternalDataPort(null, null);
        }

        /** The name the bus carries, as the player wrote it on the bus; empty if it has gone meanwhile. */
        public String name() {
            return cable.getPart(face) instanceof AbstractBusPart bus ? bus.name() : "";
        }
    }

    /**
     * Finds the bus named {@code name} anywhere on the given network, or {@code null} if none matches. Scans
     * the network's cabling and checks every mounted bus part's name.
     */
    @Nullable
    public static Located find(final ServerLevel level, @Nullable final NetworkUuid network, final String name) {
        if (network == null || name == null || name.isBlank()) {
            return null;
        }
        final Set<Long> wires = NetworkSystem.get(level).connectivity().positionsOf(network);
        for (final BlockPos pos : Cables.blocksOf(level, wires)) {
            if (!(Loaded.blockEntity(level, pos) instanceof CableBlockEntity cable)) {
                continue;
            }
            for (final Direction face : Direction.values()) {
                if (cable.getPart(face) instanceof AbstractBusPart bus && name.equalsIgnoreCase(bus.name())) {
                    return new Located(cable, face);
                }
            }
        }
        return null;
    }
}
