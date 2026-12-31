/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration.create;

import com.simibubi.create.api.contraption.storage.item.MountedItemStorage;
import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.ControlledContraptionEntity;
import com.simibubi.create.content.contraptions.OrientedContraptionEntity;
import com.simibubi.create.content.contraptions.bearing.BearingContraption;
import com.simibubi.create.content.trains.entity.Carriage;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import com.simibubi.create.content.trains.entity.Train;
import dev.jstech.computers.contraption.BlocksBody;
import dev.jstech.computers.contraption.ContraptionShape;
import dev.jstech.computers.contraption.IContraptionBody;
import dev.jstech.core.moving.LevelMovingStructures;
import dev.jstech.core.moving.MovingStructure;
import dev.jstech.core.moving.MovingStructures;
import dev.jstech.core.moving.RidePlaceholderBlockEntity;
import dev.jstech.core.moving.StructureRides;
import dev.jstech.core.region.Box;
import dev.jstech.core.text.Text;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.uuid.StructureUuid;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

/**
 * A contraption of Create's as the Contraption Manager sees it, its blocks kept by its entity; each car of a train is
 * one, all of them the train's.
 */
final class CreateBody implements IContraptionBody {

    private final AbstractContraptionEntity entity;
    @Nullable
    private final Train train;
    /* The blocks of the series aboard, by their places, once they were looked for. */
    @Nullable
    private Map<BlockPos, BlockPos> aboard;
    private static final double TICKS = 20.0;
    private static final double SECONDS = 60.0;
    private static final double FULL_TURN = 360.0;

    CreateBody(final AbstractContraptionEntity entity) {
        this.entity = entity;
        final Carriage car = entity instanceof CarriageContraptionEntity carriage ? carriage.getCarriage() : null;
        this.train = car == null ? null : car.train;
    }

    /** The contraption {@code mover} is, or null for any other entity. */
    @Nullable
    static IContraptionBody of(final Entity mover) {
        return mover instanceof AbstractContraptionEntity entity && entity.getContraption() != null
                ? new CreateBody(entity) : null;
    }

    @Override
    public Object same() {
        return this.train != null ? this.train.id : this.entity.getUUID();
    }

    @Override
    public String lasting() {
        return this.train != null ? "train:" + this.train.id : "";
    }

    @Override
    public ContraptionShape shape() {
        if (this.train != null) {
            return ContraptionShape.TRAIN;
        }
        if (this.entity instanceof OrientedContraptionEntity) {
            return ContraptionShape.CART;
        }
        return this.entity instanceof ControlledContraptionEntity
                && this.entity.getContraption() instanceof BearingContraption ? ContraptionShape.TURNING
                : ContraptionShape.LIFT;
    }

    @Override
    public String name() {
        return this.train != null ? this.train.name.getString() : "";
    }

    @Override
    public Text doing() {
        if (this.train == null) {
            return Text.EMPTY;
        }
        final int cars = this.train.carriages.size();
        if (this.train.navigation.destination != null) {
            return CreateTexts.TRAIN_TO.with(this.train.navigation.destination.name, cars);
        }
        return this.train.getCurrentStation() != null
                ? CreateTexts.TRAIN_AT.with(this.train.getCurrentStation().name, cars) : CreateTexts.TRAIN_CARS.with(cars);
    }

    @Override
    public Vec3 at() {
        return this.entity.position();
    }

    @Override
    public Vec3 speed() {
        return this.entity.getAnchorVec().subtract(this.entity.getPrevAnchorVec()).scale(TICKS);
    }

    /* A bearing's angle from one tick to the next, the short way round, in turns a minute. */
    @Override
    public double turning() {
        return this.entity instanceof ControlledContraptionEntity turned
                ? Math.abs(Mth.wrapDegrees(turned.getAngle(1F) - turned.getAngle(0F))) * TICKS * SECONDS / FULL_TURN
                : 0.0;
    }

    @Override
    public double heading() {
        final Vec3 from = this.entity.toGlobalVector(Vec3.ZERO, 1F);
        final Vec3 north = this.entity.toGlobalVector(new Vec3(0, 0, -1), 1F).subtract(from);
        return BlocksBody.headingOf(this.speed(), north.x, north.z);
    }

    /* The block is of J's Core's yard, where the series' own aboard run; the world says where it stands aboard. */
    @Override
    public Vec3 local(final BlockPos pos) {
        final Vec3 world = MovingStructures.inWorld(this.entity.level(), Vec3.atCenterOf(pos));
        final Vec3 mine = this.entity.toLocalVector(world, 1F);
        return new Vec3(Math.floor(mine.x), Math.floor(mine.y), Math.floor(mine.z));
    }

    @Override
    public void hull(final IHullTaker out) {
        final Map<BlockPos, BlockPos> riding = this.riding();
        this.entity.getContraption().getBlocks().forEach((at, info) -> {
            final BlockPos yard = riding.get(at);
            out.block(at.getX(), at.getY(), at.getZ(), yard == null ? info.state()
                    : this.entity.level().getBlockState(yard));
        });
    }

    /* As the block was when the contraption was put together, which is what Create itself draws of it; or is now. */
    @Override
    public CompoundTag shown(final int x, final int y, final int z) {
        final BlockPos at = new BlockPos(x, y, z);
        final BlockPos yard = this.riding().get(at);
        if (yard != null) {
            final BlockEntity one = Loaded.blockEntity(this.entity.level(), yard);
            return one == null ? new CompoundTag() : one.getUpdateTag(this.entity.level().registryAccess());
        }
        final StructureTemplate.StructureBlockInfo info = this.entity.getContraption().getBlocks().get(at);
        return info == null || info.nbt() == null ? new CompoundTag() : info.nbt().copy();
    }

    /*
     * Where in J's Core's yard each block of the series aboard runs, by where it stands among the contraption's own:
     * the contraption keeps only something unseen in its place, which says of what structure the block is.
     */
    private Map<BlockPos, BlockPos> riding() {
        if (this.aboard != null) {
            return this.aboard;
        }
        final Map<BlockPos, BlockPos> found = new HashMap<>();
        final Set<BlockPos> places = new HashSet<>();
        final Set<StructureUuid> structures = new HashSet<>();
        this.entity.getContraption().getBlocks().forEach((at, info) -> {
            if (info.state().is(StructureRides.PLACEHOLDER.get()) && info.nbt() != null
                    && info.nbt().hasUUID(RidePlaceholderBlockEntity.STRUCTURE)) {
                places.add(at);
                structures.add(new StructureUuid(info.nbt().getUUID(RidePlaceholderBlockEntity.STRUCTURE)));
            }
        });
        for (final StructureUuid id : structures) {
            if (LevelMovingStructures.of(this.entity.level()).byId(id) instanceof MovingStructure structure) {
                final Box box = structure.bounds();
                BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())
                        .forEach(pos -> {
                            final BlockPos local = BlockPos.containing(this.local(pos));
                            if (places.contains(local) && !this.entity.level().getBlockState(pos).isAir()) {
                                found.put(local, pos.immutable());
                            }
                        });
            }
        }
        this.aboard = found;
        return found;
    }

    @Override
    public Cargo cargo() {
        Cargo all = Cargo.NONE;
        for (final Map.Entry<BlockPos, MountedItemStorage> one : this.entity.getContraption().getStorage()
                .getAllItemStorages().entrySet()) {
            final IItemHandler store = one.getValue();
            long items = 0L;
            long room = 0L;
            for (int i = 0; i < store.getSlots(); i++) {
                items += store.getStackInSlot(i).getCount();
                room += Math.min(Item.DEFAULT_MAX_STACK_SIZE, store.getSlotLimit(i));
            }
            all = all.and(new Cargo(1, items, room, Vec3.atLowerCornerOf(one.getKey())));
        }
        return all;
    }
}
