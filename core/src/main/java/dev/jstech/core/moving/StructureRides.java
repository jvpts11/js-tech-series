/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.moving;

import dev.jstech.core.JsCore;
import dev.jstech.core.content.BlockEntry;
import dev.jstech.core.content.Drops;
import dev.jstech.core.content.IBlockLook;
import dev.jstech.core.content.IBlockModel;
import dev.jstech.core.log.CoreLogs;
import dev.jstech.core.region.Box;
import dev.jstech.core.registry.CoreItems;
import dev.jstech.core.state.CoreState;
import dev.jstech.core.state.CoreStates;
import dev.jstech.core.state.DimensionState;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.uuid.StructureUuid;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3d;
import org.joml.Quaterniond;
import org.slf4j.Logger;

/**
 * Structures of the kit riding another mod's moving structure, as Create's contraptions are: the blocks of the mods
 * built on J's Core that such a structure takes go on running as the kit's own structures' blocks do, in a plot of the
 * yard, standing each tick where that mod has them ({@link RideMotion}). A computer carried keeps running, a network
 * aboard works through its cables, and its wireless reaches from where it goes. That mod keeps a placeholder where each
 * block stood among its own ({@link RidePlaceholderBlock}), and its adapter tells this when that mod's structure comes
 * into a level, leaves it, or is set down. A riding structure is kept in its level's ride book, not with the world's
 * chunks, and is made again wherever the structure it rides comes back, in this dimension or another.
 *
 * <pre>{@code
 * Optional<StructureUuid> id = StructureRides.ride(level, contraption, blocks);   // as the other one is made
 * StructureRides.again(level, contraption, id);                                    // as it comes back
 * StructureRides.left(level, id);                                                  // as it goes away
 * StructureRides.setDown(level, id, landing);                                      // as it is set down
 * }</pre>
 */
public final class StructureRides {

    /** Where a block of a riding structure stood among another mod's, kept by that mod in its place. */
    public static final BlockEntry<RidePlaceholderBlock> PLACEHOLDER = CoreItems.CONTENT.block("ride_placeholder",
                    RidePlaceholderBlock::new)
            .properties(properties -> properties.mapColor(MapColor.NONE).replaceable().noCollission().noOcclusion()
                    .strength(-1.0F, 3_600_000.8F).pushReaction(PushReaction.DESTROY))
            .named("Ride placeholder")
            .look(IBlockLook.fixed(new IBlockModel.ParticleOnly("ride_placeholder", "minecraft:block/glass")))
            .drops(Drops.NONE)
            .register();
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RidePlaceholderBlockEntity>>
            PLACEHOLDER_ENTITY = CoreItems.CONTENT.blockEntity("ride_placeholder", RidePlaceholderBlockEntity::new,
            PLACEHOLDER);
    private static final DimensionState<RideBook> BOOK = CoreState.builder(
            ResourceLocation.fromNamespaceAndPath(JsCore.MODID, "rides"), RideBook.CODEC, RideBook.EMPTY).dimension();
    /* What waits for the end of the tick, by level, once the other mod has done its own part of it. */
    private static final Map<ServerLevel, Pending> PENDING = new WeakHashMap<>();
    /* How long a riding structure waits for the one it rides, or for its own plot, in ticks, before it gives up. */
    private static final int WAITS = 200;
    private static final Logger LOGGER = CoreLogs.MOVING.logger();

    private StructureRides() {
    }

    /** Registers the ride book, and hands the game's bus what this answers, once, from the Core's constructor. */
    public static void listen() {
        CoreStates.register(BOOK);
        NeoForge.EVENT_BUS.addListener(LevelTickEvent.Post.class, StructureRides::afterTick);
        NeoForge.EVENT_BUS.addListener(LevelEvent.Save.class, StructureRides::onSave);
        NeoForge.EVENT_BUS.addListener(LevelEvent.Unload.class, event -> PENDING.remove(event.getLevel()));
        NeoForge.EVENT_BUS.addListener(MovingStructureEvent.Removed.class, StructureRides::onRemoved);
    }

    /**
     * Makes a structure of {@code blocks}, taken by {@code mover}, another mod's moving structure, as it came into
     * {@code level}: they go on in a plot of the yard from the end of this tick, riding it. The other mod keeps a
     * placeholder in place of each, naming the structure by the id answered; none when the yard has no plot left, or
     * when they are more than a structure may have, and the other mod carries them as its own.
     */
    public static Optional<StructureUuid> ride(final ServerLevel level, final Entity mover,
                                               final List<Carried> blocks) {
        if (blocks.isEmpty()) {
            return Optional.empty();
        }
        if (blocks.size() > StructureBalance.mostBlocks()) {
            LOGGER.warn("{} blocks on {} at {} are more than a structure may have ({}); it carries them itself",
                    blocks.size(), mover.getName().getString(), mover.blockPosition(), StructureBalance.mostBlocks());
            return Optional.empty();
        }
        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;
        int minZ = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int maxY = Integer.MIN_VALUE;
        int maxZ = Integer.MIN_VALUE;
        int lowest = Integer.MAX_VALUE;
        for (final Carried block : blocks) {
            minX = Math.min(minX, block.place().getX());
            minY = Math.min(minY, block.place().getY());
            minZ = Math.min(minZ, block.place().getZ());
            maxX = Math.max(maxX, block.place().getX());
            maxY = Math.max(maxY, block.place().getY());
            maxZ = Math.max(maxZ, block.place().getZ());
            lowest = Math.min(lowest, block.was().getY());
        }
        final StructureUuid id = StructureUuid.random();
        final int plot;
        try {
            plot = StructureYard.take(level, id);
        } catch (final IllegalStateException full) {
            LOGGER.warn("the yard has no plot left for the blocks on {} at {}; it carries them itself",
                    mover.getName().getString(), mover.blockPosition());
            return Optional.empty();
        }
        final int sizeX = maxX - minX + 1;
        final int sizeY = maxY - minY + 1;
        final int sizeZ = maxZ - minZ + 1;
        // In the yard they stand as high as they stood in the world, which held them.
        final int bottom = Math.max(level.getMinBuildHeight(), Math.min(lowest, level.getMaxBuildHeight() - sizeY));
        final BlockPos corner = new BlockPos(YardLayout.centreX(plot) - sizeX / 2, bottom,
                YardLayout.centreZ(plot) - sizeZ / 2);
        final Box bounds = new Box(corner.getX(), corner.getY(), corner.getZ(), corner.getX() + sizeX - 1,
                corner.getY() + sizeY - 1, corner.getZ() + sizeZ - 1);
        final List<BlockMover.Lifted> laid = new ArrayList<>(blocks.size());
        for (final Carried block : blocks) {
            laid.add(new BlockMover.Lifted(block.was().immutable(), corner.offset(block.place().getX() - minX,
                    block.place().getY() - minY, block.place().getZ() - minZ), block.state(), block.kept()));
        }
        // Its pivot is the yard's place of the origin of the other one's own places, where that one's pose stands.
        final Vec3 pivot = new Vec3(corner.getX() - minX, corner.getY() - minY, corner.getZ() - minZ);
        pending(level).births.add(new Birth(id, plot, bounds, pivot, laid, mover.getUUID()));
        return Optional.of(id);
    }

    /**
     * {@code mover}, which a structure of the kit rides, came into {@code level} again, carrying the placeholders of
     * the structure {@code id}: at the end of the tick the structure rides it again, made again from the ride book
     * where that one stands now, or brought from the dimension it was in.
     */
    public static void again(final ServerLevel level, final Entity mover, final StructureUuid id) {
        final Pending waiting = pending(level);
        waiting.binds.put(id, new Bind(mover.getUUID(), level.getGameTime() + WAITS));
    }

    /**
     * The structure the structure {@code id} rides left {@code level} without being set down, unloaded with its chunk,
     * gone out of reach or to another dimension: the structure goes with it, its save kept in the ride book, its plot
     * kept for it, its blocks still while it is away, as a machine is while its chunk is not loaded.
     */
    public static void left(final ServerLevel level, final StructureUuid id) {
        final Pending waiting = PENDING.get(level);
        if (waiting != null) {
            waiting.binds.remove(id);
            if (waiting.settling(id)) {
                // Set down as it went, it is laid in the world at the end of the tick.
                return;
            }
        }
        if (MovingStructures.byId(level, id) instanceof MovingStructure structure && structure.rides()) {
            keep(level, structure);
            structure.entity().remove(Entity.RemovalReason.UNLOADED_TO_CHUNK);
        }
    }

    /**
     * The structure the structure {@code id} rides was set down in {@code level}, the other mod's own blocks laid: the
     * structure's blocks are laid where {@code landing} says, each as it says, and the structure is taken away; at
     * once, or, while the structure is not ready, as soon as it is.
     */
    public static void setDown(final ServerLevel level, final StructureUuid id, final Landing landing) {
        final Pending waiting = pending(level);
        waiting.binds.remove(id);
        waiting.falls.remove(id);
        final Wait wait = new Wait(landing, level.getGameTime() + WAITS);
        if (!land(level, id, wait)) {
            waiting.landings.put(id, wait);
        }
    }

    /**
     * The structure the structure {@code id} rides was taken out of {@code level} for good, with nothing set down, as
     * a contraption killed: at the end of the tick the structure is set down on the world's grid where it stands, or,
     * where it cannot be, its blocks drop as they would broken there.
     */
    public static void fall(final ServerLevel level, final StructureUuid id) {
        final Pending waiting = pending(level);
        waiting.binds.remove(id);
        if (!waiting.landings.containsKey(id)) {
            waiting.falls.put(id, level.getGameTime() + WAITS);
        }
    }

    /** Whether {@code level}'s ride book keeps the structure {@code id}, riding a structure there or away. */
    public static boolean kept(final ServerLevel level, final StructureUuid id) {
        return BOOK.get(level).riders().containsKey(id);
    }

    /* The riding structures of {@code level} are written in its ride book, as the level is saved. */
    private static void onSave(final LevelEvent.Save event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        for (final IStructureBody body : LevelMovingStructures.of(level).all()) {
            if (body instanceof MovingStructure structure && structure.rides()) {
                keep(level, structure);
            }
        }
    }

    /* A riding structure taken away, its blocks all gone or set down, is struck from its level's ride book. */
    private static void onRemoved(final MovingStructureEvent.Removed event) {
        final MovingStructure structure = event.structure();
        if (structure.level() instanceof ServerLevel level && BOOK.get(level).riders().containsKey(structure.id())) {
            BOOK.update(level, book -> book.without(structure.id()));
        }
    }

    /* At the end of the tick: riders made, made again and set down, now the other mods have done their part. */
    private static void afterTick(final LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        final Pending waiting = PENDING.get(level);
        if (waiting == null || waiting.idle()) {
            return;
        }
        final List<Birth> births = List.copyOf(waiting.births);
        waiting.births.clear();
        for (final Birth birth : births) {
            born(level, birth);
        }
        for (final Map.Entry<StructureUuid, Bind> each : List.copyOf(waiting.binds.entrySet())) {
            if (bind(level, each.getKey(), each.getValue())) {
                waiting.binds.remove(each.getKey(), each.getValue());
            }
        }
        for (final Map.Entry<StructureUuid, Wait> each : List.copyOf(waiting.landings.entrySet())) {
            if (land(level, each.getKey(), each.getValue())) {
                waiting.landings.remove(each.getKey(), each.getValue());
            }
        }
        for (final Map.Entry<StructureUuid, Long> each : List.copyOf(waiting.falls.entrySet())) {
            if (fall(level, each.getKey(), each.getValue())) {
                waiting.falls.remove(each.getKey(), each.getValue());
            }
        }
    }

    /* The riders' births, as their structure is made: made where the one they ride stands, riding it. */
    private static void born(final ServerLevel level, final Birth birth) {
        final Entity mover = level.getEntity(birth.mover());
        final StructurePose there = mover == null ? null : ForeignMovers.poseOf(mover, 1f);
        final BlockPos first = birth.laid().getFirst().from();
        StructureYard.hold(level, birth.bounds());
        final MovingStructure structure = MovingStructures.make(level, birth.id(), birth.plot(), birth.bounds(),
                birth.laid().size(), birth.pivot().x, birth.pivot().y, birth.pivot().z,
                there != null ? there : StructurePose.at(first.getX(), first.getY(), first.getZ()), null);
        structure.born(new StructureBirth(birth.laid()));
        structure.rideOn(birth.mover(), mover == null ? -1 : mover.getId());
        keep(level, structure);
        if (mover == null || mover.isRemoved()) {
            // The one it rides went within the tick it came: the structure goes with it, to come back with it.
            left(level, birth.id());
        }
    }

    /*
     * Rides the structure {@code id} on the one {@code bind} names, made again from the ride book where that one is
     * now, or brought from another dimension; whether it is done, or given up.
     */
    private static boolean bind(final ServerLevel level, final StructureUuid id, final Bind bind) {
        final Entity mover = level.getEntity(bind.mover());
        if (mover == null || mover.isRemoved()) {
            return true;
        }
        final StructurePose there = ForeignMovers.poseOf(mover, 1f);
        MovingStructure structure = MovingStructures.byId(level, id);
        if (structure == null) {
            final CompoundTag saved = BOOK.get(level).riders().get(id);
            if (saved == null) {
                return fetch(level, id, mover, there, bind);
            }
            structure = remade(level, id, saved, there);
            if (structure == null) {
                return true;
            }
        }
        structure.rideOn(mover.getUUID(), mover.getId());
        if (there != null) {
            structure.teleport(there);
        }
        keep(level, structure);
        return true;
    }

    /*
     * Brings the structure {@code id} from the dimension whose ride book keeps it, once it stands ready there, to
     * where {@code mover} came into {@code level}; it is ridden as it arrives, found here then by its id. Whether it
     * is done, or given up: no book keeps it, or it waited too long.
     */
    private static boolean fetch(final ServerLevel level, final StructureUuid id, final Entity mover,
                                 @Nullable final StructurePose there, final Bind bind) {
        for (final ServerLevel other : level.getServer().getAllLevels()) {
            if (other == level) {
                continue;
            }
            MovingStructure away = MovingStructures.byId(other, id);
            final CompoundTag saved = BOOK.get(other).riders().get(id);
            if (away == null && saved == null) {
                continue;
            }
            if (away == null) {
                away = remade(other, id, saved, null);
                if (away == null) {
                    return true;
                }
            }
            if (away.ready() && !away.departing()) {
                final Vec3 at = there != null ? new Vec3(there.x(), there.y(), there.z()) : mover.position();
                final StructureResult going = MovingStructures.travel(away, level, at);
                if (!going.ok()) {
                    LOGGER.warn("the structure riding {} could not follow it to {}", mover.getName().getString(),
                            level.dimension().location());
                    return true;
                }
                BOOK.update(other, book -> book.without(id));
            }
            return level.getGameTime() > bind.until();
        }
        return true;
    }

    /* Makes the structure {@code id} again from its save, standing at {@code there} when given; null when it cannot. */
    private static @Nullable MovingStructure remade(final ServerLevel level, final StructureUuid id,
                                                    final CompoundTag saved, @Nullable final StructurePose there) {
        final MovingStructureEntity entity = MovingStructures.ENTITY.get().create(level);
        final MovingStructure read = entity == null ? null : MovingStructure.read(entity, saved);
        if (entity == null || read == null) {
            LOGGER.warn("the ride book of {} keeps a structure it cannot make again, {}", level.dimension().location(),
                    id);
            BOOK.update(level, book -> book.without(id));
            return null;
        }
        entity.hold(read);
        if (there != null) {
            read.standAt(there);
        }
        level.addFreshEntity(entity);
        return read;
    }

    /*
     * Sets the structure {@code id} down as its landing says, once it stands ready: made again where it stood when it
     * is not loaded. Whether it is done, or given up.
     */
    private static boolean land(final ServerLevel level, final StructureUuid id, final Wait wait) {
        final MovingStructure structure = MovingStructures.byId(level, id);
        if (structure == null) {
            final CompoundTag saved = BOOK.get(level).riders().get(id);
            return saved == null || remade(level, id, saved, null) == null;
        }
        if (!structure.ready()) {
            return level.getGameTime() > wait.until();
        }
        final Landing landing = wait.landing();
        final BlockPos origin = BlockPos.containing(structure.pivotX(), structure.pivotY(), structure.pivotZ());
        final Box bounds = structure.bounds();
        final Map<BlockPos, BlockPos> moves = new LinkedHashMap<>();
        final BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        for (int x = bounds.minX(); x <= bounds.maxX(); x++) {
            for (int z = bounds.minZ(); z <= bounds.maxZ(); z++) {
                for (int y = bounds.minY(); y <= bounds.maxY(); y++) {
                    at.set(x, y, z);
                    final BlockState state = level.getBlockState(at);
                    if (state.isAir()) {
                        continue;
                    }
                    final BlockPos to = landing.where(at.subtract(origin));
                    if (level.isOutsideBuildHeight(to) || !Loaded.at(level, to)) {
                        dropAboard(level, at.immutable(), state);
                        continue;
                    }
                    final BlockState taken = level.getBlockState(to);
                    if (!taken.isAir() && !taken.canBeReplaced()) {
                        // As the other mod drops a block of its own whose place is taken, this one drops there.
                        drop(level, at.immutable(), to, state);
                        continue;
                    }
                    moves.put(at.immutable(), to);
                }
            }
        }
        for (final MovingStructure child : StructureMounts.children(structure)) {
            StructureMounts.unmount(child, true);
        }
        StructureSync.landing(structure, level, landed(landing), moves.values());
        // Each block entity follows as on any move: the places it keeps follow the blocks they name, wherever they go.
        BlockMover.move(level, level, moves, landing.rotation(), (to, state) -> landing.turned(state), false, true);
        StructureSeatEntity.moved(level, moves, null);
        MovingStructures.remove(structure, false);
        return true;
    }

    /*
     * Sets the structure {@code id} down on the world's grid where it stands, once it stands ready; where it cannot be,
     * its blocks drop where they are. Whether it is done, or given up.
     */
    private static boolean fall(final ServerLevel level, final StructureUuid id, final long until) {
        final MovingStructure structure = MovingStructures.byId(level, id);
        if (structure == null) {
            final CompoundTag saved = BOOK.get(level).riders().get(id);
            return saved == null || remade(level, id, saved, null) == null;
        }
        if (!structure.ready()) {
            return level.getGameTime() > until;
        }
        if (StructureDisassembly.setDown(structure).ok()) {
            return true;
        }
        final Box bounds = structure.bounds();
        final BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        for (int x = bounds.minX(); x <= bounds.maxX(); x++) {
            for (int z = bounds.minZ(); z <= bounds.maxZ(); z++) {
                for (int y = bounds.minY(); y <= bounds.maxY(); y++) {
                    at.set(x, y, z);
                    final BlockState state = level.getBlockState(at);
                    if (!state.isAir()) {
                        dropAboard(level, at.immutable(), state);
                    }
                }
            }
        }
        MovingStructures.remove(structure, true);
        return true;
    }

    /* The pose a structure lands at: where its landing puts the middles of its own places, turned as it turns them. */
    private static StructurePose landed(final Landing landing) {
        final Vec3 origin = Vec3.atCenterOf(landing.where(BlockPos.ZERO));
        final Vec3 east = Vec3.atCenterOf(landing.where(new BlockPos(1, 0, 0))).subtract(origin);
        final Vec3 up = Vec3.atCenterOf(landing.where(new BlockPos(0, 1, 0))).subtract(origin);
        final Vec3 south = Vec3.atCenterOf(landing.where(new BlockPos(0, 0, 1))).subtract(origin);
        final Quaterniond turn = new Matrix3d(east.x, east.y, east.z, up.x, up.y, up.z, south.x, south.y, south.z)
                .getNormalizedRotation(new Quaterniond());
        // The pose stands at the origin's corner: the middle of the origin's place, less its half block turned.
        final Vec3 half = east.add(up).add(south).scale(0.5);
        return new StructurePose(origin.x - half.x, origin.y - half.y, origin.z - half.z, turn.x, turn.y, turn.z,
                turn.w);
    }

    /* Drops the yard's block at {@code at} where the world has it now, aboard its structure, and clears it. */
    private static void dropAboard(final ServerLevel level, final BlockPos at, final BlockState state) {
        drop(level, at, MovingStructures.inWorld(level, at), state);
    }

    /* Drops the yard's block at {@code at} at the world's {@code to} as it would drop broken there, and clears it. */
    private static void drop(final ServerLevel level, final BlockPos at, final BlockPos to, final BlockState state) {
        if (Loaded.at(level, to)) {
            Block.dropResources(state, level, to, level.getBlockEntity(at));
        }
        StructureYard.setQuietly(level, at, Blocks.AIR.defaultBlockState());
    }

    /* Writes {@code structure} in its level's ride book, in place of what the book kept for it. */
    private static void keep(final ServerLevel level, final MovingStructure structure) {
        final CompoundTag save = new CompoundTag();
        structure.write(save);
        BOOK.update(level, book -> book.kept(structure.id(), save));
    }

    private static Pending pending(final ServerLevel level) {
        return PENDING.computeIfAbsent(level, made -> new Pending());
    }

    /**
     * A block another mod's moving structure took, to ride it in a structure of the kit.
     *
     * @param was   where it stood in the world as that one took it, where the places it kept are counted from
     * @param place where it stands among that one's own places
     * @param state its state
     * @param kept  what its block entity kept, as the game writes it, or null for a block with none
     */
    public record Carried(BlockPos was, BlockPos place, BlockState state, @Nullable CompoundTag kept) {
    }

    /** How another mod sets down the blocks of a structure riding its own, as it sets its own down. */
    public interface Landing {

        /** Where the block standing at {@code place} among that mod's own places lands in the world. */
        BlockPos where(BlockPos place);

        /** The state a block lands as. */
        BlockState turned(BlockState state);

        /** The turn about the up axis the blocks land with, which the block entities that keep places are told of. */
        Rotation rotation();
    }

    /* What waits for the end of a level's tick. */
    private static final class Pending {

        private final List<Birth> births = new ArrayList<>();
        private final Map<StructureUuid, Bind> binds = new LinkedHashMap<>();
        private final Map<StructureUuid, Wait> landings = new LinkedHashMap<>();
        private final Map<StructureUuid, Long> falls = new LinkedHashMap<>();

        boolean idle() {
            return births.isEmpty() && binds.isEmpty() && landings.isEmpty() && falls.isEmpty();
        }

        /* Whether the structure {@code id} is to be set down at the end of the tick, as it rode or where it stands. */
        boolean settling(final StructureUuid id) {
            return landings.containsKey(id) || falls.containsKey(id);
        }
    }

    /* A riding structure to be made: its plot and box, its pivot, its blocks, and what it rides. */
    private record Birth(StructureUuid id, int plot, Box bounds, Vec3 pivot, List<BlockMover.Lifted> laid,
                         UUID mover) {
    }

    /* A structure to ride {@code mover} again, waiting for it until the game's tick {@code until}. */
    private record Bind(UUID mover, long until) {
    }

    /* A set-down waiting for its structure to be ready, until the game's tick {@code until}. */
    private record Wait(Landing landing, long until) {
    }
}
