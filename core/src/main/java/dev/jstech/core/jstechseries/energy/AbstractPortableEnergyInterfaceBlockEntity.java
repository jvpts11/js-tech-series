/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.jstechseries.energy;

import dev.jstech.core.blockentity.BoolField;
import dev.jstech.core.blockentity.IntField;
import dev.jstech.core.blockentity.SyncedBlockEntity;
import dev.jstech.core.jstechseries.energy.EnergyWay.Role;
import dev.jstech.core.look.IDescribed;
import dev.jstech.core.moving.FaceDocking;
import dev.jstech.core.moving.MovingStructures;
import dev.jstech.core.text.Text;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;
import org.jetbrains.annotations.Nullable;

/**
 * A portable energy interface: it docks with another of its kind face to face, one on a contraption, a train or a ship
 * and one standing, or both standing, and passes energy from the line at the back of one to the line at the back of the
 * other. Which way is its player's to set ({@link EnergyWay}). What is on its way waits in it a few ticks at most.
 *
 * <p>To its line it is one thing at a time: what draws energy while it gives, what makes energy while it takes, so what
 * a train brings charges the batteries behind the interface it meets, which one battery would not do for another.
 */
public abstract class AbstractPortableEnergyInterfaceBlockEntity extends SyncedBlockEntity implements IDescribed {

    /* How far its connector is out, in sixteenths of a block: half the gap to its partner. */
    private final IntField reach = fields().integer("Reach", 0).toClient();
    private final BoolField docked = fields().flag("Docked", false).toClient();
    private final IntField way = fields().integer("Way", EnergyWay.BY_ITSELF.id()).save();
    private final FaceDocking<AbstractPortableEnergyInterfaceBlockEntity> docking = new FaceDocking<>(this,
            AbstractPortableEnergyInterfaceBlockEntity.class, AbstractPortableEnergyInterfaceBlockEntity::facing);
    private Role role = Role.RESTS;
    private Text standing = PortableEnergyInterfaces.ALONE.text();
    private long passed;
    /* Its partner, until the game time {@code dockedUntil}, and the blocks between them. */
    private @Nullable AbstractPortableEnergyInterfaceBlockEntity partner;
    private long dockedUntil = -1;
    private int gap;
    /* How far the connector is drawn out on the client, chasing {@link #reach}, and how far it was a frame ago. */
    private float drawn;
    private float drawnBefore;

    /* How quickly the client's connector chases where it should be, a share of the way each tick. */
    private static final float CHASE = 0.35F;

    protected AbstractPortableEnergyInterfaceBlockEntity(final BlockEntityType<?> type, final BlockPos pos,
                                                         final BlockState state) {
        super(type, pos, state);
    }

    public static void serverTick(final Level level, final BlockPos pos, final BlockState state,
                                  final AbstractPortableEnergyInterfaceBlockEntity face) {
        if (level instanceof ServerLevel server) {
            face.work(server);
        }
    }

    public static void clientTick(final Level level, final BlockPos pos, final BlockState state,
                                  final AbstractPortableEnergyInterfaceBlockEntity face) {
        face.drawnBefore = face.drawn;
        face.drawn += (face.reach.get() - face.drawn) * CHASE;
    }

    /** How far its connector is drawn out, in sixteenths of a block, {@code partialTick} into the frame. */
    public final float drawnReach(final float partialTick) {
        return this.drawnBefore + (this.drawn - this.drawnBefore) * partialTick;
    }

    /** Whether it is docked with another, on either side. */
    public final boolean docked() {
        return this.docked.get();
    }

    /** How its player set it. */
    public final EnergyWay way() {
        return EnergyWay.byId(this.way.get());
    }

    /** Turns it to the next way, and answers it. */
    public final EnergyWay turn() {
        final EnergyWay to = this.way().next();
        this.way.set(to.id());
        setChanged();
        return to;
    }

    /** What it does now. */
    public final Role role() {
        return this.role;
    }

    /** What passed through it in the last tick, in its own energy. */
    public final long passed() {
        return this.passed;
    }

    @Override
    public void describe(final List<Text> lines, final boolean details) {
        lines.add(PortableEnergyInterfaces.said(this.way()).text());
        lines.add(this.standing);
        if (this.docked()) {
            lines.add(PortableEnergyInterfaces.PASSING.with(this.rate(this.passed)));
        }
    }

    /** The way its face looks. */
    public final Direction facing() {
        return getBlockState().getValue(DirectionalBlock.FACING);
    }

    /** Works out what its line is, before it looks for another. */
    protected abstract void readLine(ServerLevel level);

    /** Whether it may dock with {@code other}: one of its own kind, on a line of the same class. */
    protected abstract boolean meets(AbstractPortableEnergyInterfaceBlockEntity other);

    /** Hands {@code other}, which takes, as much of what it holds as that has room for; how much went. */
    protected abstract long handTo(AbstractPortableEnergyInterfaceBlockEntity other);

    /** Pushes what it holds into the block at its back, for an energy whose lines do not ask for it. */
    protected void pushOut(final ServerLevel level) {
    }

    /** {@code perTick} of its energy as a rate a player reads. */
    protected abstract Text rate(long perTick);

    /** What the game's FE capability sees of it on {@code side}: nothing but at its back, if it speaks FE at all. */
    public abstract @Nullable IEnergyStorage fe(@Nullable Direction side);

    /** Whether {@code side} is its back, where its line comes in. */
    protected final boolean isBack(final @Nullable Direction side) {
        return side == this.facing().getOpposite();
    }

    /* Its line looks at it again, as what gave now takes. */
    protected final void sidesChanged() {
        if (this.level != null) {
            this.level.invalidateCapabilities(this.worldPosition);
        }
    }

    private void work(final ServerLevel server) {
        final long now = server.getGameTime();
        this.readLine(server);
        final FaceDocking.Met<AbstractPortableEnergyInterfaceBlockEntity> met = this.docking.look(server);
        final boolean same = met != null && this.meets(met.other());
        if (same) {
            this.dockedBy(met.other(), met.gap(), now);
            met.other().dockedBy(this, met.gap(), now);
        }
        final AbstractPortableEnergyInterfaceBlockEntity with = this.partner != null && !this.partner.isRemoved()
                && now <= this.dockedUntil ? this.partner : null;
        final Role was = this.role;
        this.role = with == null ? Role.RESTS : this.way().meeting(this.aboard(server), with.way(),
                with.aboard(server), this.worldPosition.asLong() < with.worldPosition.asLong());
        if (this.role != was) {
            this.sidesChanged();
        }
        this.standing = (with == null ? met == null ? PortableEnergyInterfaces.ALONE
                : PortableEnergyInterfaces.ANOTHER_KIND : PortableEnergyInterfaces.said(this.role)).text();
        if (this.role == Role.GIVES) {
            this.passed = this.handTo(with);
            with.passed = this.passed;
        } else {
            this.passed = this.role == Role.TAKES ? this.passed : 0L;
            this.pushOut(server);
        }
        this.reach.set(with == null ? 0 : this.gap * 16 / 2);
        this.docked.set(with != null);
    }

    /* Docked by its partner, which found it: it stays so a tick, unless the partner keeps it. */
    private void dockedBy(final AbstractPortableEnergyInterfaceBlockEntity other, final int between, final long now) {
        this.partner = other;
        this.gap = between;
        this.dockedUntil = now + 1;
    }

    private boolean aboard(final ServerLevel server) {
        return MovingStructures.at(server, this.worldPosition) != null;
    }
}
