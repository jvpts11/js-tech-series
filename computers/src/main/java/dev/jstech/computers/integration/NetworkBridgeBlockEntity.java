/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration;

import com.mojang.serialization.Codec;
import dev.jstech.computers.block.DataWires;
import dev.jstech.computers.identity.MachineIdentities;
import dev.jstech.computers.integration.ae2.Ae2Computers;
import dev.jstech.computers.integration.refined.RefinedComputers;
import dev.jstech.computers.operation.ForeignStores;
import dev.jstech.computers.wan.ForeignSupplies;
import dev.jstech.core.blockentity.IFieldPart;
import dev.jstech.core.blockentity.PartField;
import dev.jstech.core.blockentity.SyncedBlockEntity;
import dev.jstech.core.blockentity.ValueField;
import dev.jstech.core.cable.CableBlockEntity;
import dev.jstech.core.persistence.HeldIdentities;
import dev.jstech.core.persistence.IIdentified;
import dev.jstech.core.persistence.IIdentityHolder;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.UUID;

/**
 * A network bridge's own state (computers/docs/AE2_AND_REFINED_STORAGE.md): the node it lends
 * the other mod's storage under in our network, the network at its back, and its adapter, the side that names the
 * other mod's classes, made once that mod is met. The adapter's own save is kept under {@value #FOREIGN}, read back
 * into it as it is made.
 */
public final class NetworkBridgeBlockEntity extends SyncedBlockEntity implements IIdentityHolder {

    /** The node our network keeps the other mod's storage under. */
    private final ValueField<UUID> node = fields().value("Node", UUIDUtil.CODEC, UUID.randomUUID()).save();
    /* Whether that node is its own, and not one it was copied with, by the world's book. */
    private final HeldIdentities<NetworkBridgeBlockEntity> identities = new HeldIdentities<>(this);
    /* The adapter's own save, written by it while it is made, kept as it was read while it is not yet. */
    private final PartField kept = fields().part(FOREIGN, IFieldPart.of(this::saveForeign, this::loadForeign))
            .save();
    /* The adapter, made on the server once the other mod is met; null before, and without the mod. */
    private @Nullable IBridgeAdapter adapter;
    private boolean triedAdapter;
    /* What the adapter keeps, read before it was made, handed to it as it is. */
    private @Nullable CompoundTag foreign;
    private @Nullable NetworkUuid network;

    /* The key the adapter's own save is kept under. */
    private static final String FOREIGN = "Foreign";

    public NetworkBridgeBlockEntity(final BlockPos pos, final BlockState state) {
        super(IntegrationBlocks.BRIDGE_BE.get(), pos, state);
    }

    public static void serverTick(final Level level, final BlockPos pos, final BlockState state,
                                  final NetworkBridgeBlockEntity bridge) {
        if (level instanceof ServerLevel server) {
            bridge.tick(server);
        }
    }

    /** The bridge whose block entity {@code there} is, or null. */
    public static @Nullable NetworkBridgeBlockEntity of(final Object there) {
        return there instanceof NetworkBridgeBlockEntity bridge ? bridge : null;
    }

    /** Whose network its face joins. */
    public Kind kind() {
        return getBlockState().getBlock() instanceof NetworkBridgeBlock block ? block.kind() : Kind.ME;
    }

    /** The way its face looks, where the other mod's cable meets it. */
    public Direction face() {
        return getBlockState().getValue(NetworkBridgeBlock.FACING);
    }

    /** The node our network keeps the other mod's storage under. */
    public NodeUuid node() {
        return new NodeUuid(node.get());
    }

    /** The network of ours at its back, as of its last tick; null without one. */
    public @Nullable NetworkUuid network() {
        return network;
    }

    /** Its adapter, once made; null before it is, and without the other mod. */
    public @Nullable IBridgeAdapter adapter() {
        return adapter;
    }

    /** Its level on the server, or null. */
    public @Nullable ServerLevel serverLevel() {
        return level instanceof ServerLevel server ? server : null;
    }

    /** What it holds with an identity: the node the other mod's storage is lent under. */
    @Override
    public Map<Integer, IIdentified> identified() {
        return MachineIdentities.node(this::node, () -> node.set(UUID.randomUUID()));
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        identities.removed();
        gone();
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        identities.unloading();
        gone();
    }

    /* The adapter's save under its own key: written by the adapter while it is made, else as it was read. */
    private void saveForeign(final CompoundTag tag, final HolderLookup.Provider registries) {
        final CompoundTag own = new CompoundTag();
        if (adapter != null) {
            adapter.save(own, registries);
        } else if (foreign != null) {
            own.merge(foreign);
        }
        tag.put(FOREIGN, own);
    }

    /* Read back, to hand the adapter as it is made, or at once when it already is. */
    private void loadForeign(final CompoundTag tag, final HolderLookup.Provider registries) {
        final CompoundTag own = tag.getCompound(FOREIGN);
        if (adapter != null) {
            adapter.load(own, registries);
        } else {
            foreign = own;
        }
    }

    private void tick(final ServerLevel server) {
        // Before anything is lent under its node: two bridges of one node would take each other's storage off.
        identities.tick(server);
        final BlockPos back = worldPosition.relative(face().getOpposite());
        network = Loaded.blockEntity(server, back) instanceof CableBlockEntity cable ? DataWires.networkOf(cable)
                : null;
        if (!triedAdapter) {
            triedAdapter = true;
            adapter = kind() == Kind.ME ? Ae2Computers.adapter(this) : RefinedComputers.adapter(this);
            if (adapter != null && foreign != null) {
                adapter.load(foreign, server.registryAccess());
                foreign = null;
            }
        }
        if (adapter != null) {
            adapter.tick(server, network);
            // Programs on our network reach the other mod's network through the bridge (computers/docs/SIGMA.md).
            if (network != null && adapter instanceof IForeignGrid grid) {
                ForeignGrids.of(server).publish(worldPosition, network, grid, server.getGameTime());
            }
        }
    }

    private void gone() {
        if (adapter != null) {
            adapter.removed();
            adapter = null;
            triedAdapter = false;
        }
        if (level instanceof ServerLevel server) {
            ForeignGrids.of(server).forget(worldPosition);
            ForeignStores.of(server).forget(node());
            ForeignSupplies.of(server).forget(worldPosition.asLong());
        }
    }

    /** Whose network a bridge joins ours to. */
    public enum Kind implements StringRepresentable {
        /** Applied Energistics 2's ME network. */
        ME("me"),
        /** Refined Storage's network. */
        REFINED("refined");

        public static final Codec<Kind> CODEC = StringRepresentable.fromEnum(Kind::values);

        private final String name;

        Kind(final String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }
}
