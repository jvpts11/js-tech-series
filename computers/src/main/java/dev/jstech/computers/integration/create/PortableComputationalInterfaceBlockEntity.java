/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration.create;

import dev.jstech.computers.block.DataWires;
import dev.jstech.computers.blockentity.IPeripheralPassage;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.integration.IntegrationBlocks;
import dev.jstech.computers.wan.FederationEdge;
import dev.jstech.computers.wan.ILinePassage;
import dev.jstech.computers.wan.PortSettings;
import dev.jstech.computers.wan.WanFederation;
import dev.jstech.computers.wan.WanLinks;
import dev.jstech.core.blockentity.IntField;
import dev.jstech.core.blockentity.SyncedBlockEntity;
import dev.jstech.core.cable.CableBlockEntity;
import dev.jstech.core.cable.Cables;
import dev.jstech.core.cable.Wire;
import dev.jstech.core.grid.CoreGrids;
import dev.jstech.core.grid.GridKind;
import dev.jstech.core.jstechseries.network.DataLine;
import dev.jstech.core.jstechseries.network.DataLink;
import dev.jstech.core.moving.MovingStructures;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.uuid.NetworkUuid;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.OptionalLong;

/**
 * A Portable Computational Interface's own state: whether it is docked, with which interface and across how many
 * blocks, and how far its connector is out, which its renderer draws.
 *
 * <p>Docking is found where the two stand in the world: one carried by a moving structure (a contraption of Create's
 * rides J's Core's yard) is looked at where the structure has it now. Each tick each interface looks in front of its
 * face for another facing it, one to three blocks off and squarely aligned, while it moves slowly or not at all, with a
 * cable of the same kind at its back; finding one, it docks both, and each keeps the other docked a tick at a time, as
 * Create's Portable Storage Interfaces keep each other alive. Docked with data, each side publishes its network's side
 * of a federation with the other, so the federation stands exactly while they are docked. Docked with long-distance
 * lines that come from WAN Gateway Computers' ports, the two carry one line on along the other, and the gateways at its
 * ends link as if one run were laid between them, under their own ports' settings.
 */
public final class PortableComputationalInterfaceBlockEntity extends SyncedBlockEntity
        implements IPeripheralPassage, ILinePassage {

    /** How far its connector is out, in sixteenths of a block: half the gap to its partner. */
    private final IntField reach = fields().integer("Reach", 0).toClient();
    /** The kind of cable it carries while docked, which colours its connector's key; {@link #NONE} undocked. */
    private final IntField kind = fields().integer("Kind", NONE).toClient();
    /* Its partner, as a packed position, until the game time {@code dockedUntil}; and the blocks between them. */
    private long partner;
    private long dockedUntil = -1;
    private int gap;
    /* Whether it was docked last tick, so a dock made or broken is told to the lines that may cross it. */
    private boolean wasDocked;
    /* Where it stood in the world last tick, to tell how fast it moves. */
    private @Nullable Vec3 lastPlace;
    /* How far the connector is drawn out on the client, chasing {@link #reach}, and how far it was a frame ago. */
    private float drawn;
    private float drawnBefore;

    /** No cable carried: undocked. */
    public static final int NONE = 0;
    /** The kinds of cable a connector's key shows: the four data lines, then the peripheral cable. */
    public static final int ACCESS = 1;
    public static final int BACKBONE = 2;
    public static final int LONG_DISTANCE = 3;
    public static final int HPC = 4;
    public static final int PERIPHERAL = 5;
    /* The farthest apart two dock face to face: two blocks between them. */
    private static final int MOST_GAP = 2;
    /* How far a place may be off the line between two faces and still meet: about a quarter of a block. */
    private static final double SQUARE = 0.3;
    /* How fast, in blocks a tick, a carried interface may still dock, as a train rolling into a station. */
    private static final double SLOW = 0.15;
    /* How closely its face must look along a world axis to meet another: within some fifteen degrees. */
    private static final double ALIGNED = 0.96;
    /* The federation two docked networks stand in: everything each may ask of the other, passed on to the rest. */
    private static final PortSettings DOCKED = new PortSettings(true, true, true, true, true, true, true, true, true,
            true);
    /* The port number a docked interface publishes its side of a federation under. */
    private static final int PORT = 1;
    /* How quickly the client's connector chases where it should be, a share of the way each tick. */
    private static final float CHASE = 0.35F;

    public PortableComputationalInterfaceBlockEntity(final BlockPos pos, final BlockState state) {
        super(IntegrationBlocks.PCI_BE.get(), pos, state);
    }

    public static void serverTick(final Level level, final BlockPos pos, final BlockState state,
                                  final PortableComputationalInterfaceBlockEntity face) {
        if (level instanceof ServerLevel server) {
            face.dock(server);
        }
    }

    public static void clientTick(final Level level, final BlockPos pos, final BlockState state,
                                  final PortableComputationalInterfaceBlockEntity face) {
        face.drawnBefore = face.drawn;
        face.drawn += (face.reach.get() - face.drawn) * CHASE;
    }

    /** How far its connector is drawn out, in sixteenths of a block, {@code partialTick} into the frame. */
    public float drawnReach(final float partialTick) {
        return drawnBefore + (drawn - drawnBefore) * partialTick;
    }

    /** The kind of cable it carries while docked, {@link #NONE} undocked. */
    public int kind() {
        return kind.get();
    }

    /**
     * Whether it is docked with another at this moment. The client is never told how long a dock lasts, only the kind
     * of cable a docked connector carries, which is none undocked: by that it draws the clip over the joint.
     */
    public boolean docked() {
        if (level == null) {
            return false;
        }
        return level.isClientSide() ? kind.get() != NONE : level.getGameTime() <= dockedUntil;
    }

    @Override
    public List<Long> passesTo() {
        if (!docked() || !(level instanceof ServerLevel server)) {
            return List.of();
        }
        final Wire wire = back(server);
        return wire != null && wire.type().grid() == GridKind.PERIPHERAL
                ? List.of(worldPosition.relative(facing().getOpposite()).asLong(), partner) : List.of();
    }

    @Override
    public int reach() {
        final Wire wire = level instanceof ServerLevel server ? back(server) : null;
        return wire == null || !docked() ? 0 : wire.type().range();
    }

    /* Gone while docked, broken or carried off with its chunk: a line across it breaks with it. */
    @Override
    public void setRemoved() {
        super.setRemoved();
        if (wasDocked && level instanceof ServerLevel server) {
            wasDocked = false;
            WanLinks.docksChanged(server);
            CoreGrids.tapsChanged(server, GridKind.PERIPHERAL);
        }
    }

    @Override
    public OptionalLong passesOn(final ServerLevel level, final long wire) {
        if (!docked() || !longLinesBehind(level).contains(wire)
                || !(Loaded.blockEntity(level, BlockPos.of(partner))
                instanceof PortableComputationalInterfaceBlockEntity other)) {
            return OptionalLong.empty();
        }
        final List<Long> theirs = other.longLinesBehind(level);
        return theirs.isEmpty() ? OptionalLong.empty() : OptionalLong.of(theirs.getFirst());
    }

    /* Docked by its partner, which found it: it stays so a tick, unless the partner keeps it. */
    private void dockedBy(final long other, final int between, final long now) {
        partner = other;
        gap = between;
        dockedUntil = now + 1;
    }

    /*
     * Looks for its partner and keeps their dock; publishes its side of their federation while docked with data; and
     * puts its connector out half the gap while docked, in when not.
     */
    private void dock(final ServerLevel level) {
        final long now = level.getGameTime();
        final Wire wire = back(level);
        final PortableComputationalInterfaceBlockEntity found = wire == null ? null : find(level, wire);
        if (found != null) {
            dockedBy(found.worldPosition.asLong(), gap, now);
            found.dockedBy(worldPosition.asLong(), gap, now);
        }
        final boolean docked = wire != null && now <= dockedUntil;
        if (docked != wasDocked) {
            wasDocked = docked;
            WanLinks.docksChanged(level);
            CoreGrids.tapsChanged(level, GridKind.PERIPHERAL);
        }
        reach.set(docked ? gap * 16 / 2 : 0);
        kind.set(docked ? kindOf(wire) : NONE);
        if (docked && DataWires.linkOf(wire) != null) {
            federate(level, wire, now);
        }
    }

    /*
     * The interface facing this one's face from one to three blocks off in the world, squarely, with a cable of the
     * same kind at its back, while this one moves slowly; null when none does. {@link #gap} is set to the blocks
     * between them.
     */
    private @Nullable PortableComputationalInterfaceBlockEntity find(final ServerLevel level, final Wire wire) {
        final Vec3 centre = Vec3.atCenterOf(worldPosition);
        final Vec3 place = MovingStructures.inWorld(level, centre);
        final Vec3 was = lastPlace;
        lastPlace = place;
        if (was != null && place.distanceTo(was) > SLOW) {
            return null;
        }
        final Direction way = worldWay(level, centre, place);
        if (way == null) {
            return null;
        }
        for (int apart = 1; apart <= MOST_GAP + 1; apart++) {
            final Vec3 there = place.add(Vec3.atLowerCornerOf(way.getNormal()).scale(apart));
            final BlockPos at = BlockPos.containing(there);
            if (at.equals(worldPosition) || Vec3.atCenterOf(at).distanceTo(there) > SQUARE) {
                continue;
            }
            if (Loaded.blockEntity(level, at) instanceof PortableComputationalInterfaceBlockEntity other
                    && other.facing() == way.getOpposite()) {
                final Wire theirs = other.back(level);
                if (theirs == null || theirs.type() != wire.type()) {
                    return null;
                }
                gap = apart - 1;
                return other;
            }
        }
        return null;
    }

    /* The world's way its face looks, from where its structure carries it; null when it looks along no axis. */
    private @Nullable Direction worldWay(final ServerLevel level, final Vec3 centre, final Vec3 place) {
        final Vec3 ahead = MovingStructures.inWorld(level, centre.add(Vec3.atLowerCornerOf(facing().getNormal())
                .scale(0.5))).subtract(place).normalize();
        final Direction nearest = Direction.getNearest(ahead.x, ahead.y, ahead.z);
        return ahead.dot(Vec3.atLowerCornerOf(nearest.getNormal())) >= ALIGNED ? nearest : null;
    }

    /*
     * Publishes its network's side of a federation with its partner's network, when both run under a Mainframe of
     * their own, as a WAN Gateway's port does; unpublished, it lapses within a tick.
     */
    private void federate(final ServerLevel level, final Wire wire, final long now) {
        final NetworkUuid mine = networkAt(level, worldPosition.relative(facing().getOpposite()));
        if (!(Loaded.blockEntity(level, BlockPos.of(partner))
                instanceof PortableComputationalInterfaceBlockEntity other)) {
            return;
        }
        final NetworkUuid theirs = networkAt(level, other.worldPosition.relative(other.facing().getOpposite()));
        final DataLink line = DataWires.linkOf(wire);
        if (mine == null || theirs == null || mine.equals(theirs) || line == null
                || !owned(level, mine) || !owned(level, theirs)) {
            return;
        }
        WanFederation.of(level).publish(new FederationEdge(mine, theirs, worldPosition.asLong(), PORT, partner, PORT,
                line, line.throughput(), DOCKED), now);
    }

    private static @Nullable NetworkUuid networkAt(final ServerLevel level, final BlockPos cable) {
        return Loaded.blockEntity(level, cable) instanceof CableBlockEntity block ? DataWires.networkOf(block) : null;
    }

    private static boolean owned(final ServerLevel level, final NetworkUuid network) {
        final MainframeBlockEntity mainframe = DataWires.mainframeOf(level, network);
        return mainframe != null && mainframe.ownsANetwork();
    }

    /* The first of J's Computers' cables reaching its back: a data cable of the network, or a peripheral cable. */
    private @Nullable Wire back(final ServerLevel level) {
        final BlockPos behind = worldPosition.relative(facing().getOpposite());
        if (!Loaded.at(level, behind)) {
            return null;
        }
        for (final Wire wire : Cables.reaching(level, worldPosition, facing().getOpposite())) {
            if (DataWires.isNetwork(wire) || wire.type().grid() == GridKind.PERIPHERAL) {
                return wire;
            }
        }
        return null;
    }

    /* The long-distance cables reaching its back, as the grid numbers them. */
    private List<Long> longLinesBehind(final ServerLevel level) {
        return DataWires.numbersReaching(level, worldPosition, facing().getOpposite(),
                DataWires.of(DataLine.LONG_DISTANCE));
    }

    private Direction facing() {
        return getBlockState().getValue(PortableComputationalInterfaceBlock.FACING);
    }

    private static int kindOf(final Wire wire) {
        final DataLink link = DataWires.linkOf(wire);
        if (link == null) {
            return PERIPHERAL;
        }
        return switch (link.line()) {
            case ACCESS -> ACCESS;
            case BACKBONE -> BACKBONE;
            case LONG_DISTANCE -> LONG_DISTANCE;
            default -> HPC;
        };
    }
}
