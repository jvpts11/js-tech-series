/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.integration.create;

import com.simibubi.create.Create;
import com.simibubi.create.api.contraption.transformable.MovedBlockTransformerRegistries;
import com.simibubi.create.api.contraption.transformable.MovedBlockTransformerRegistries.BlockEntityTransformer;
import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.content.contraptions.StructureTransform;
import com.simibubi.create.content.trains.entity.Carriage;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import dev.jstech.core.JsCore;
import dev.jstech.core.moving.RidePlaceholderBlock;
import dev.jstech.core.moving.RidePlaceholderBlockEntity;
import dev.jstech.core.moving.StructureAssembly;
import dev.jstech.core.moving.StructureRides;
import dev.jstech.core.uuid.StructureUuid;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.jetbrains.annotations.Nullable;

/**
 * The blocks of J's Core and of the mods built on it that a contraption of Create's takes ride it running, in a
 * structure of the kit's ({@link StructureRides}), as if they were not carried at all: a computer goes on running, a
 * network aboard works through its own cables and power, and a machine goes on with its work. As the contraption comes
 * into a level, its blocks of those mods go into a plot of the yard, and the contraption keeps an invisible placeholder
 * in place of each; as it leaves without being set down, the structure goes away with it, to come back wherever it
 * comes back; as Create sets it down, each block is laid exactly where and as Create lays its own. It names Create's
 * classes, so it is loaded only when Create is met.
 */
final class CreateRiding {

    /* Whether each namespace is J's Core's or a mod's built on it, found once for each. */
    private static final Map<String, Boolean> BUILT_ON_CORE = new ConcurrentHashMap<>();
    /* For each structure riding a contraption in a level now, how many placeholders the contraption keeps of it. */
    private static final Map<StructureUuid, Integer> PLACEHOLDERS = new ConcurrentHashMap<>();
    /* For each structure whose contraption Create is setting down, how and how many of its placeholders it laid. */
    private static final Map<StructureUuid, Laying> LAYING = new ConcurrentHashMap<>();
    /* How far under its dimension's lowest block a contraption that fell is gone with all it carries. */
    private static final int BELOW_THE_WORLD = 64;
    /* Create's names in a contraption's save: its blocks, their palette and list, a block's place, state and data. */
    private static final String BLOCKS = "Blocks";
    private static final String PALETTE = "Palette";
    private static final String BLOCK_LIST = "BlockList";
    private static final String POS = "Pos";
    private static final String STATE = "State";
    private static final String DATA = "Data";
    private static final String UPDATE_TAG = "UpdateTag";
    private static final String ACTORS = "Actors";
    private static final String INTERACTORS = "Interactors";
    /* Create's names for the storages it mounts from the blocks it carries, and where each one is. */
    private static final List<String> STORAGES = List.of("items", "fluids");
    private static final String STORAGE_POS = "pos";

    /* A placeholder Create laid in the world as it sets its contraption down says how it sets them down. */
    private static final BlockEntityTransformer SET_DOWN = (entity, transform) -> {
        if (entity instanceof RidePlaceholderBlockEntity placeholder && placeholder.structure() != null
                && entity.getLevel() instanceof ServerLevel level) {
            laid(level, placeholder.structure(), transform);
        }
    };

    private CreateRiding() {
    }

    /** Hands the game's bus what this answers, and Create's how its placeholders are set down, once. */
    static void start() {
        // Last of all, so a contraption whose coming is called off by another mod takes nothing out of it.
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, EntityJoinLevelEvent.class, CreateRiding::came);
        NeoForge.EVENT_BUS.addListener(EntityLeaveLevelEvent.class, CreateRiding::went);
        NeoForge.EVENT_BUS.addListener(LevelTickEvent.Post.class, CreateRiding::afterTick);
        MovedBlockTransformerRegistries.BLOCK_ENTITY_TRANSFORMERS.registerProvider(kind ->
                kind == StructureRides.PLACEHOLDER_ENTITY.get() ? SET_DOWN : null);
    }

    /*
     * A contraption came into a level, just made, loaded with its chunk, or back from the region round the players:
     * the structures its placeholders name ride it again, and the blocks of J's Core's mods it took ride it from now.
     */
    private static void came(final EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof AbstractContraptionEntity mover)
                || !(event.getLevel() instanceof ServerLevel level) || mover.getContraption() == null) {
            return;
        }
        final Contraption contraption = mover.getContraption();
        final List<StructureRides.Carried> carried = new ArrayList<>();
        final Set<BlockPos> places = new HashSet<>();
        final Map<StructureUuid, Integer> counted = new HashMap<>();
        for (final StructureBlockInfo info : contraption.getBlocks().values()) {
            if (info.state().getBlock() instanceof RidePlaceholderBlock) {
                final StructureUuid id = structureOf(info.nbt());
                if (id != null) {
                    counted.merge(id, 1, Integer::sum);
                }
            } else if (rides(info.state())) {
                carried.add(new StructureRides.Carried(contraption.anchor.offset(info.pos()), info.pos(),
                        info.state(), info.nbt()));
                places.add(info.pos());
            }
        }
        PLACEHOLDERS.putAll(counted);
        for (final StructureUuid id : counted.keySet()) {
            StructureRides.again(level, mover, id);
        }
        if (!carried.isEmpty()) {
            StructureRides.ride(level, mover, carried).ifPresent(id -> {
                holdPlaces(level, contraption, places, id);
                PLACEHOLDERS.put(id, places.size());
            });
        }
    }

    /*
     * A contraption left its level. One set down has its structures laid at the end of the tick; one killed, or whose
     * train is gone, or that fell out of the world, takes them with it, set down where they are; any other, unloaded
     * with its chunk, gone out of the players' reach or to another dimension, comes back with them.
     */
    private static void went(final EntityLeaveLevelEvent event) {
        if (!(event.getEntity() instanceof AbstractContraptionEntity mover)
                || !(event.getLevel() instanceof ServerLevel level) || mover.getContraption() == null) {
            return;
        }
        final boolean gone = mover.getRemovalReason() == Entity.RemovalReason.KILLED || trainGone(level, mover)
                || mover.getY() < level.getMinBuildHeight() - BELOW_THE_WORLD;
        for (final StructureUuid id : ridersOf(mover.getContraption())) {
            PLACEHOLDERS.remove(id);
            final Laying laying = LAYING.remove(id);
            if (laying != null) {
                // Set down with a placeholder Create could not lay, its place taken: the rest is laid now.
                StructureRides.setDown(level, id, laying.landing());
            } else if (gone) {
                StructureRides.fall(level, id);
            } else {
                StructureRides.left(level, id);
            }
        }
    }

    /*
     * Create laid a placeholder of the structure {@code id} as it sets its contraption down, as {@code transform}
     * says: once it has laid them all, the structure is set down at once, so what comes next in the same tick, as a
     * ship assembled round the contraption, finds its blocks there.
     */
    private static void laid(final ServerLevel level, final StructureUuid id, final StructureTransform transform) {
        final Laying laying = LAYING.computeIfAbsent(id, first -> new Laying(level, new Landing(transform)));
        if (laying.placed().incrementAndGet() >= PLACEHOLDERS.getOrDefault(id, Integer.MAX_VALUE)) {
            LAYING.remove(id);
            PLACEHOLDERS.remove(id);
            StructureRides.setDown(level, id, laying.landing());
        }
    }

    /* At the end of a tick, a structure Create set down without laying all its placeholders is laid. */
    private static void afterTick(final LevelTickEvent.Post event) {
        if (LAYING.isEmpty() || !(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        for (final Map.Entry<StructureUuid, Laying> each : List.copyOf(LAYING.entrySet())) {
            if (each.getValue().level() == level && LAYING.remove(each.getKey(), each.getValue())) {
                PLACEHOLDERS.remove(each.getKey());
                StructureRides.setDown(level, each.getKey(), each.getValue().landing());
            }
        }
    }

    /* The structures riding {@code contraption}, as its placeholders name them. */
    private static Set<StructureUuid> ridersOf(final Contraption contraption) {
        final Set<StructureUuid> riders = new LinkedHashSet<>();
        for (final StructureBlockInfo info : contraption.getBlocks().values()) {
            if (info.state().getBlock() instanceof RidePlaceholderBlock) {
                final StructureUuid id = structureOf(info.nbt());
                if (id != null) {
                    riders.add(id);
                }
            }
        }
        return riders;
    }

    /* Whether {@code mover} is a train's carriage whose train is gone, its blocks with it. */
    private static boolean trainGone(final ServerLevel level, final AbstractContraptionEntity mover) {
        if (!(mover instanceof CarriageContraptionEntity carriageEntity)) {
            return false;
        }
        final Carriage carriage = carriageEntity.getCarriage();
        return carriage == null || carriage.train == null
                || !Create.RAILWAYS.sided(level).trains.containsKey(carriage.train.id);
    }

    /*
     * Whether a block rides running: one of J's Core or of a mod built on it, but for one that must stay put and the
     * placeholder itself.
     */
    private static boolean rides(final BlockState state) {
        if (state.getBlock() instanceof RidePlaceholderBlock || state.is(StructureAssembly.STAYS_PUT)) {
            return false;
        }
        final String namespace = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getNamespace();
        return BUILT_ON_CORE.computeIfAbsent(namespace, CreateRiding::builtOnCore);
    }

    private static boolean builtOnCore(final String namespace) {
        return JsCore.MODID.equals(namespace) || ModList.get().getModContainerById(namespace)
                .map(mod -> mod.getModInfo().getDependencies().stream()
                        .anyMatch(dependency -> JsCore.MODID.equals(dependency.getModId())))
                .orElse(false);
    }

    /* The structure a placeholder's data names, or null. */
    private static @Nullable StructureUuid structureOf(@Nullable final CompoundTag data) {
        return data != null && data.hasUUID(RidePlaceholderBlockEntity.STRUCTURE)
                ? new StructureUuid(data.getUUID(RidePlaceholderBlockEntity.STRUCTURE)) : null;
    }

    /*
     * Puts a placeholder of the structure {@code id} in each of {@code places} of the contraption, and takes what
     * Create mounted from those blocks out of the storage it shares: the blocks run in the yard with what they hold,
     * and the contraption carries nothing of them but where they stand. Done through the contraption's own save, read
     * back into it as a world's loading reads it, before any player is sent it.
     */
    private static void holdPlaces(final ServerLevel level, final Contraption contraption, final Set<BlockPos> places,
                                   final StructureUuid id) {
        final CompoundTag saved = contraption.writeNBT(level.registryAccess(), false);
        final CompoundTag blocks = saved.getCompound(BLOCKS);
        final ListTag palette = blocks.getList(PALETTE, Tag.TAG_COMPOUND);
        final int placeholder = palette.size();
        palette.add(NbtUtils.writeBlockState(StructureRides.PLACEHOLDER.get().defaultBlockState()));
        final CompoundTag keeping = RidePlaceholderBlockEntity.keeping(id);
        keeping.putString("id", BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(StructureRides.PLACEHOLDER_ENTITY.get())
                .toString());
        for (final Tag one : blocks.getList(BLOCK_LIST, Tag.TAG_COMPOUND)) {
            final CompoundTag block = (CompoundTag) one;
            if (places.contains(BlockPos.of(block.getLong(POS)))) {
                block.putInt(STATE, placeholder);
                block.put(DATA, keeping.copy());
                block.put(UPDATE_TAG, keeping.copy());
            }
        }
        blocks.put(PALETTE, palette);
        for (final String list : List.of(ACTORS, INTERACTORS)) {
            saved.getList(list, Tag.TAG_COMPOUND).removeIf(each -> NbtUtils.readBlockPos((CompoundTag) each, POS)
                    .map(places::contains).orElse(false));
        }
        for (final String list : STORAGES) {
            saved.getList(list, Tag.TAG_COMPOUND).removeIf(each -> NbtUtils.readBlockPos((CompoundTag) each,
                    STORAGE_POS).map(places::contains).orElse(false));
        }
        contraption.readNBT(level, saved, false);
    }

    /* A structure being set down: its level, how Create sets it down, and how many of its placeholders it laid. */
    private record Laying(ServerLevel level, Landing landing, AtomicInteger placed) {

        Laying(final ServerLevel level, final Landing landing) {
            this(level, landing, new AtomicInteger());
        }
    }

    /* How Create sets a contraption's blocks down, as it sets down a structure riding it. */
    private record Landing(StructureTransform transform) implements StructureRides.Landing {

        @Override
        public BlockPos where(final BlockPos place) {
            return transform.apply(place);
        }

        @Override
        public BlockState turned(final BlockState state) {
            return transform.apply(state);
        }

        @Override
        public Rotation rotation() {
            return transform.rotationAxis == Direction.Axis.Y && transform.rotation != null ? transform.rotation
                    : Rotation.NONE;
        }
    }
}
