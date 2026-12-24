/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers;

import dev.jstech.computers.blockentity.IPeripheralPassage;
import dev.jstech.core.cable.CableBlockEntity;
import dev.jstech.core.cable.Wire;
import dev.jstech.core.grid.CoreGrids;
import dev.jstech.core.grid.GridKind;
import dev.jstech.core.bigblock.BigBlockPartBlockEntity;
import dev.jstech.core.jstechseries.peripheral.IPeripheralEndpoint;
import dev.jstech.core.jstechseries.peripheral.IPeripheralHub;
import dev.jstech.core.jstechseries.peripheral.IPeripheralOwner;
import dev.jstech.core.jstechseries.peripheral.PeripheralCableType;
import dev.jstech.core.jstechseries.peripheral.PeripheralLink;
import dev.jstech.core.jstechseries.peripheral.PeripheralLinkValidator;
import dev.jstech.core.jstechseries.peripheral.PortKind;
import dev.jstech.core.util.Loaded;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

/**
 * Wires the pure {@link PeripheralLinkValidator} to the world, and finds the computer a peripheral hangs from.
 *
 * <p>A peripheral reaches its computer by standing against it, or along the peripheral wires of the Core's cable
 * blocks. A wire leads only where it crosses: to the cables of its own era it joins and to the blocks it plugs into,
 * and it plugs into a peripheral or a computer only where that block's port takes its era's cable: a device's port takes
 * every era's, a computer's its own era's and the earlier ones, so a newer cable never reaches an older computer. A run
 * reaches as far as its era's cable does.
 */
public final class PeripheralLinks {

    /**
     * How a peripheral declared with a {@link PeripheralLink} finds its computer: against it, or along the peripheral
     * wires that plug into it.
     */
    public static final PeripheralLink.ILinkWorld COMPUTING = new PeripheralLink.ILinkWorld() {
        @Override
        public OptionalLong discoverOwner(final ServerLevel level, final long endpoint) {
            return PeripheralLinks.discoverOwner(level, endpoint);
        }

        @Override
        public PeripheralLinkValidator validator(final ServerLevel level) {
            return PeripheralLinks.validator(level);
        }

        @Override
        public long version(final ServerLevel level) {
            return CoreGrids.version(level, GridKind.PERIPHERAL);
        }

        @Override
        public void wayChanged(final ServerLevel level) {
            CoreGrids.tapsChanged(level, GridKind.PERIPHERAL);
        }
    };

    private PeripheralLinks() {
    }

    public static PeripheralLinkValidator validator(final ServerLevel level) {
        return new PeripheralLinkValidator(
                pos -> cableTypeAt(level, pos),
                pos -> ownerAt(level, pos),
                pos -> endpointAt(level, pos),
                pos -> neighbors(level, pos),
                pos -> reachAt(level, pos));
    }

    /**
     * Finds the computer reachable from {@code endpointPos}, one against any of its faces or along its cables: for a
     * peripheral the nearest with a port free for it, and the nearest of all when none has.
     */
    public static OptionalLong discoverOwner(final ServerLevel level, final long endpointPos) {
        return discoverFrom(level, endpointPos, sixAround(endpointPos));
    }

    /**
     * Finds the computer reachable through one face only: {@code socketPos} is the neighbour on that face.
     * For devices with a single cable socket, so a cable against another face is not a link.
     */
    public static OptionalLong discoverOwnerThrough(final ServerLevel level, final long endpointPos,
                                                    final long socketPos) {
        return discoverFrom(level, endpointPos, List.of(socketPos));
    }

    /**
     * Whether the block at {@code socketPos} carries a link of {@code type} to {@code ownerPos}: a peripheral cable,
     * or the owner itself (or one of its parts) standing there.
     */
    public static boolean socketReaches(final ServerLevel level, final long socketPos, final long ownerPos,
                                        final PeripheralCableType type) {
        if (cableTypeAt(level, socketPos).filter(t -> t == type).isPresent()) {
            return true;
        }
        final OptionalLong owner = resolveOwnerPos(level, socketPos, type);
        return owner.isPresent() && owner.getAsLong() == ownerPos;
    }

    private static Optional<PeripheralCableType> cableTypeAt(final ServerLevel level, final long pos) {
        return peripheralWire(level, pos) != null || passage(level, pos) != null
                ? Optional.of(PeripheralCableType.COMPUTING) : Optional.empty();
    }

    /*
     * How far a run of the peripheral cable at {@code pos} reaches, its era's reach; a block a run passes through as a
     * cable, the reach of the cable it carries; 0 where there is none.
     */
    private static int reachAt(final ServerLevel level, final long pos) {
        final Wire wire = peripheralWire(level, pos);
        if (wire != null) {
            return wire.type().range();
        }
        final IPeripheralPassage passage = passage(level, pos);
        return passage == null ? 0 : passage.reach();
    }

    /* The block at {@code pos} a run passes through as a cable, while it carries one; null otherwise. */
    private static @Nullable IPeripheralPassage passage(final ServerLevel level, final long pos) {
        return Loaded.blockEntity(level, BlockPos.of(pos)) instanceof IPeripheralPassage passage
                && !passage.passesTo().isEmpty() ? passage : null;
    }

    private static Optional<IPeripheralOwner> ownerAt(final ServerLevel level, final long pos) {
        return Loaded.blockEntity(level, BlockPos.of(pos)) instanceof IPeripheralOwner owner
                ? Optional.of(owner) : Optional.empty();
    }

    private static Optional<IPeripheralEndpoint> endpointAt(final ServerLevel level, final long pos) {
        return Loaded.blockEntity(level, BlockPos.of(pos)) instanceof IPeripheralEndpoint endpoint
                ? Optional.of(endpoint) : Optional.empty();
    }

    /*
     * Where {@code pos} leads: a cable block with a peripheral wire only across the faces that wire crosses, to the
     * cables it joins and the blocks it plugs into; a block a run passes through, where it leads; any other block to
     * the six beside it.
     */
    private static List<Long> neighbors(final ServerLevel level, final long pos) {
        final IPeripheralPassage passage = passage(level, pos);
        if (passage != null) {
            return passage.passesTo();
        }
        final BlockPos at = BlockPos.of(pos);
        if (level.isLoaded(at) && level.getBlockEntity(at) instanceof CableBlockEntity cable) {
            final Wire wire = peripheralWireOf(cable);
            if (wire != null) {
                final int crossed = cable.links(wire.slot());
                final List<Long> result = new ArrayList<>(Direction.values().length);
                for (final Direction face : Direction.values()) {
                    if ((crossed & 1 << face.get3DDataValue()) != 0) {
                        result.add(at.relative(face).asLong());
                    }
                }
                return result;
            }
        }
        return sixAround(pos);
    }

    private static List<Long> sixAround(final long pos) {
        final BlockPos p = BlockPos.of(pos);
        final List<Long> result = new ArrayList<>(Direction.values().length);
        for (final Direction direction : Direction.values()) {
            result.add(p.relative(direction).asLong());
        }
        return result;
    }

    /* The peripheral wire of the cable block at {@code pos}, or null when there is none or the block is away. */
    private static @Nullable Wire peripheralWire(final ServerLevel level, final long pos) {
        final BlockPos at = BlockPos.of(pos);
        return level.isLoaded(at) && level.getBlockEntity(at) instanceof CableBlockEntity cable
                ? peripheralWireOf(cable) : null;
    }

    private static @Nullable Wire peripheralWireOf(final CableBlockEntity cable) {
        for (final Wire wire : cable.wires()) {
            if (wire.type().grid() == GridKind.PERIPHERAL) {
                return wire;
            }
        }
        return null;
    }

    private static OptionalLong resolveOwnerPos(final ServerLevel level, final long pos,
                                                final PeripheralCableType type) {
        final BlockEntity be = Loaded.blockEntity(level, BlockPos.of(pos));
        if (be instanceof IPeripheralOwner owner && owner.linksOver(type)) {
            return OptionalLong.of(pos);
        }
        // A cabinet (a Mainframe, a gateway, a rack) spans several blocks; a cable at any part links to its origin.
        if (be instanceof BigBlockPartBlockEntity part) {
            final BlockPos origin = part.originPos();
            if (origin != null && Loaded.blockEntity(level, origin) instanceof IPeripheralOwner owner
                    && owner.linksOver(type)) {
                return OptionalLong.of(origin.asLong());
            }
        }
        return OptionalLong.empty();
    }

    /*
     * The computer a linked hub at {@code pos} hangs from, when it passes a peripheral taking a port of {@code kind}:
     * a peripheral reaching that hub hangs from the same computer, on one of the hub's ports.
     */
    private static OptionalLong ownerThroughHub(final ServerLevel level, final long pos, final PortKind kind) {
        if (Loaded.blockEntity(level, BlockPos.of(pos)) instanceof IPeripheralHub hub && hub.passes(kind)) {
            final Optional<Long> owner = hub.linkedOwner();
            if (owner.isPresent()) {
                return OptionalLong.of(owner.get());
            }
        }
        return OptionalLong.empty();
    }

    /* The computer standing at {@code pos}, or the one a hub standing there hangs from. */
    private static OptionalLong ownerAtOrBehind(final ServerLevel level, final long pos, final PortKind kind) {
        final OptionalLong owner = resolveOwnerPos(level, pos, PeripheralCableType.COMPUTING);
        return owner.isPresent() ? owner : ownerThroughHub(level, pos, kind);
    }

    /*
     * Whether the computer at {@code ownerPos}, met at {@code pos} or through the hub there, has a port of
     * {@code kind} for the peripheral at {@code endpointPos}: a free one, or the one it is on already.
     */
    private static boolean hasPort(final ServerLevel level, final long endpointPos, final long pos,
                                   final long ownerPos, final PortKind kind) {
        final IPeripheralOwner owner = ownerAt(level, ownerPos).orElse(null);
        if (owner == null) {
            return false;
        }
        if (owner.isLinked(endpointPos)) {
            return true;
        }
        // Met through a hub, it is one of the hub's own ports the peripheral takes.
        if (resolveOwnerPos(level, pos, PeripheralCableType.COMPUTING).isEmpty()
                && Loaded.blockEntity(level, BlockPos.of(pos)) instanceof IPeripheralHub hub) {
            return owner.portsInUseThrough(pos) < hub.hubPorts();
        }
        return owner.portsInUse(kind) < owner.ports(kind);
    }

    /*
     * The nearest computer from the peripheral at {@code endpointPos} with a port free for it: one on a seed place,
     * against it, or one a peripheral wire leads to, entering each wire only where it plugs back into the place before
     * it, or the one a linked hub so reached hangs from. A run stops at the reach of the shortest-reaching cable on
     * it. With no port free on any of them it is the nearest, which is the one that says why there is no link; and a
     * block that is no peripheral takes no port, so it is told the nearest too.
     */
    private static OptionalLong discoverFrom(final ServerLevel level, final long endpointPos,
                                             final List<Long> seeds) {
        final Optional<IPeripheralEndpoint> endpoint = endpointAt(level, endpointPos);
        final PortKind kind = endpoint.map(IPeripheralEndpoint::portKind).orElse(PortKind.DEVICE);
        OptionalLong full = OptionalLong.empty();
        // The cables entered, and the places looked at for a computer: a cable seen beside one it does not plug into is
        // not entered there, and may still be entered from one it does.
        final Set<Long> entered = new HashSet<>();
        final Set<Long> looked = new HashSet<>();
        // Each queued cable: its position, how many cables from the peripheral, and the shortest reach on the way.
        final Deque<long[]> queue = new ArrayDeque<>();
        entered.add(endpointPos);
        looked.add(endpointPos);
        for (final long neighbor : seeds) {
            if (entered.contains(neighbor)) {
                continue;
            }
            if (looked.add(neighbor)) {
                final OptionalLong owner = ownerAtOrBehind(level, neighbor, kind);
                if (owner.isPresent()) {
                    if (endpoint.isEmpty() || hasPort(level, endpointPos, neighbor, owner.getAsLong(), kind)) {
                        return owner;
                    }
                    full = full.isPresent() ? full : owner;
                }
            }
            final int reach = reachAt(level, neighbor);
            if (reach > 0 && neighbors(level, neighbor).contains(endpointPos)) {
                entered.add(neighbor);
                queue.addLast(new long[]{neighbor, 1L, reach});
            }
        }
        while (!queue.isEmpty()) {
            final long[] current = queue.pollFirst();
            final int distance = (int) current[1];
            final int limit = (int) current[2];
            for (final long neighbor : neighbors(level, current[0])) {
                if (entered.contains(neighbor)) {
                    continue;
                }
                if (looked.add(neighbor)) {
                    final OptionalLong owner = ownerAtOrBehind(level, neighbor, kind);
                    if (owner.isPresent()) {
                        if (endpoint.isEmpty() || hasPort(level, endpointPos, neighbor, owner.getAsLong(), kind)) {
                            return owner;
                        }
                        full = full.isPresent() ? full : owner;
                    }
                }
                final int reach = reachAt(level, neighbor);
                if (distance < limit && reach > 0 && neighbors(level, neighbor).contains(current[0])) {
                    entered.add(neighbor);
                    queue.addLast(new long[]{neighbor, distance + 1L, Math.min(limit, reach)});
                }
            }
        }
        return full;
    }
}
