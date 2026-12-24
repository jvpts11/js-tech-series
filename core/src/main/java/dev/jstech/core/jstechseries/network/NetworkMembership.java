/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.jstechseries.network;

import com.mojang.serialization.Codec;
import dev.jstech.core.JsCore;
import dev.jstech.core.blockentity.SyncedBlockEntity;
import dev.jstech.core.blockentity.ValueField;
import dev.jstech.core.cable.Cables;
import dev.jstech.core.cable.Wire;
import dev.jstech.core.connect.IFaceConnector;
import dev.jstech.core.jstechseries.operation.OperationType;
import dev.jstech.core.persistence.Identity;
import dev.jstech.core.persistence.IdentityLedger;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalLong;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.Nullable;

/**
 * A machine's membership of the data network it touches, kept by the Core ({@link NetworkMembers#keep}): its identity
 * on the network, saved with it, and the network it is on now, if any. The machine reads it; the Core keeps it.
 */
public final class NetworkMembership {

    private final SyncedBlockEntity blockEntity;
    private final INetworkMember member;
    private final ValueField<NodeUuid> node;
    private final List<String> operations;
    private final List<ResourceLocation> tables;
    private @Nullable NetworkUuid network;
    /* The node the world's book has written down as this member's, or null before it was asked. */
    private @Nullable NodeUuid settled;

    private static final Codec<NodeUuid> NODE_CODEC = UUIDUtil.CODEC.xmap(NodeUuid::new, NodeUuid::value);
    private static final String NODE = "NetworkMember";
    /* What the world's book of identities knows a member's node as. */
    private static final ResourceLocation MEMBER = ResourceLocation.fromNamespaceAndPath(JsCore.MODID,
            "network_member");

    NetworkMembership(final SyncedBlockEntity blockEntity, final INetworkMember member) {
        this.blockEntity = blockEntity;
        this.member = member;
        this.node = blockEntity.fields().nullable(NODE, NODE_CODEC).save();
        final List<String> ids = new ArrayList<>();
        for (final OperationType<?> type : member.carriesOut()) {
            ids.add(type.id());
        }
        this.operations = List.copyOf(ids);
        final List<ResourceLocation> names = new ArrayList<>();
        for (final StateTable table : member.tables()) {
            names.add(table.id());
        }
        this.tables = List.copyOf(names);
    }

    /** Its identity on the network, made the first time it is asked on the server and kept from then on. */
    public NodeUuid node() {
        NodeUuid id = this.node.get();
        if (id == null) {
            id = NodeUuid.random();
            this.node.set(id);
        }
        return id;
    }

    /** The network it is on now; none while no data cable of a network touches it. On the server. */
    public Optional<NetworkUuid> network() {
        return Optional.ofNullable(this.network);
    }

    /** The machine whose membership it is. */
    public INetworkMember member() {
        return this.member;
    }

    /* Works out again which network it is on, and puts it on that one, or off any. */
    void resolve(final ServerLevel level) {
        final NetworkSystem system = NetworkSystem.get(level);
        final long pos = this.blockEntity.getBlockPos().asLong();
        if (this.blockEntity.isRemoved()) {
            // Taken from a place that is still loaded, by what carries blocks: it is written down there no more.
            if (system.keptMembers().get(pos) == this && Loaded.at(level, this.blockEntity.getBlockPos())) {
                letGoOfNode(level);
            }
            forget(system, level);
            return;
        }
        ownNode(level);
        final @Nullable NetworkUuid before = this.network;
        this.network = beside(level, system);
        // The network's members are put right first and told after, as when it goes: a listener sees them as they are.
        if (this.network == null) {
            system.unregisterMemberAt(pos);
        } else {
            system.registerMember(new NetworkSystem.MemberNode(node(), this.network, pos, this.member.category(),
                    this.operations, this.tables));
        }
        tellOfChange(level, before);
    }

    /* It is gone: off its network, and no longer kept. */
    void forget(final NetworkSystem system, final ServerLevel level) {
        final long pos = this.blockEntity.getBlockPos().asLong();
        system.unregisterMemberAt(pos);
        if (system.keptMembers().get(pos) == this) {
            system.keptMembers().remove(pos);
        }
        final @Nullable NetworkUuid before = this.network;
        this.network = null;
        tellOfChange(level, before);
    }

    /* Its block was broken: its node is nobody's, and the world's book is told so. */
    void letGoOfNode(final ServerLevel level) {
        if (this.settled != null) {
            IdentityLedger.get(level.getServer()).letGo(identity(this.settled), here(level));
            this.settled = null;
        }
    }

    /*
     * Its node is its own, by the world's book of identities: one copied with its block's data, by a structure block
     * or a world editor, is another member's, so this one takes a node of its own, or the two would take each other's
     * place on the network in turns. The first to stand keeps it; one merely moved finds nobody where it was. Asked
     * once for each node, since a block's data may be read into it after it was placed.
     */
    private void ownNode(final ServerLevel level) {
        final NodeUuid now = node();
        if (now.equals(this.settled)) {
            return;
        }
        final IdentityLedger ledger = IdentityLedger.get(level.getServer());
        final GlobalPos here = here(level);
        if (this.settled != null) {
            ledger.letGo(identity(this.settled), here);
        }
        final IdentityLedger.Holder holder = ledger.holderOf(identity(now));
        if (holder != null && !holder.block().equals(here) && stands(level, holder.block(), now)) {
            this.node.set(NodeUuid.random());
        }
        this.settled = node();
        ledger.hold(identity(this.settled), new IdentityLedger.Holder(here, 0));
    }

    /*
     * Whether a member with {@code node} stands at {@code at}: as the book says, while its chunk is not loaded. One
     * lifted away in this very tick is still kept until the next look, and stands there no more.
     */
    private static boolean stands(final ServerLevel level, final GlobalPos at, final NodeUuid node) {
        final ServerLevel there = level.getServer().getLevel(at.dimension());
        if (there == null) {
            return false;
        }
        if (!Loaded.at(there, at.pos())) {
            return true;
        }
        final NetworkMembership other = NetworkSystem.get(there).keptMembers().get(at.pos().asLong());
        return other != null && !other.blockEntity.isRemoved() && node.equals(other.node.get());
    }

    private GlobalPos here(final ServerLevel level) {
        return GlobalPos.of(level.dimension(), this.blockEntity.getBlockPos().immutable());
    }

    private static Identity identity(final NodeUuid node) {
        return new Identity(MEMBER, node.value());
    }

    /* Tells the game's bus that it left the network it was on and joined the one it is on, where they differ. */
    private void tellOfChange(final ServerLevel level, final @Nullable NetworkUuid before) {
        if (Objects.equals(before, this.network)) {
            return;
        }
        final BlockPos at = this.blockEntity.getBlockPos();
        if (before != null) {
            NeoForge.EVENT_BUS.post(new NetworkMemberEvent.Left(level, at, node(), before));
        }
        if (this.network != null) {
            NeoForge.EVENT_BUS.post(new NetworkMemberEvent.Joined(level, at, node(), this.network));
        }
    }

    /*
     * The network that reaches it by any of the blocks it says a data cable may reach it by, the first found. One in
     * a chunk that is not loaded, as the back of a structure across a chunk's edge may be, is never read, which would
     * load it again and again: while there is one, the machine stays on the network it is on unless another is found.
     */
    private @Nullable NetworkUuid beside(final ServerLevel level, final NetworkSystem system) {
        boolean unread = false;
        for (final BlockPos at : this.member.reachedBy(this.blockEntity.getBlockPos())) {
            if (!loaded(level, at)) {
                unread = true;
                continue;
            }
            final NetworkUuid there = beside(level, system, at);
            if (there != null) {
                return there;
            }
            for (final Direction face : Direction.Plane.HORIZONTAL) {
                unread |= !loaded(level, at.relative(face));
            }
        }
        return unread ? this.network : null;
    }

    /*
     * The network of a data wire crossing into its block at {@code at} from a cable block beside it, through a face
     * that takes the wire, for a machine that says which of its faces take which lines; any face, for one that does
     * not. The crafting line runs apart from the network and joins no member to it.
     */
    private @Nullable NetworkUuid beside(final ServerLevel level, final NetworkSystem system, final BlockPos at) {
        final ConnectivityIndex connectivity = system.connectivity();
        for (final Direction face : Direction.values()) {
            final BlockPos cable = at.relative(face);
            if (!loaded(level, cable)) {
                continue;
            }
            // The cable block says which of its wires cross into the machine, from what the machine takes there.
            for (final Wire wire : Cables.reaching(level, at, face)) {
                final DataLink link = wire.type().grid().carriesNetwork() ? DataLines.linkOf(wire.type().line())
                        : null;
                if (link == null || link.line() == DataLine.CRAFTING) {
                    continue;
                }
                // The network is kept by the number the wire is known by in its grid, never by where it stands.
                final OptionalLong number = Cables.number(level, cable, wire.type());
                final Optional<NetworkUuid> there = number.isEmpty() ? Optional.empty()
                        : connectivity.networkOf(number.getAsLong());
                if (there.isPresent()) {
                    return there.get();
                }
            }
            final Optional<NetworkUuid> scene = standIn(connectivity, cable.asLong(), level, at, face);
            if (scene.isPresent()) {
                return scene.get();
            }
        }
        return null;
    }

    /* Whether the chunk of {@code pos} is loaded now, whatever its height. */
    private static boolean loaded(final ServerLevel level, final BlockPos pos) {
        return Loaded.chunk(level, pos.getX() >> 4, pos.getZ() >> 4);
    }

    /*
     * The network of a test scene's cable standing at {@code pos}, when the face of the machine's block at {@code at}
     * there takes its line.
     */
    private static Optional<NetworkUuid> standIn(final ConnectivityIndex connectivity, final long pos,
                                                 final ServerLevel level, final BlockPos at, final Direction face) {
        final OptionalLong number = connectivity.standInAt(pos);
        if (number.isEmpty()) {
            return Optional.empty();
        }
        final BlockState state = level.getBlockState(at);
        final Optional<DataLink> link = connectivity.linkOf(number.getAsLong());
        if (state.getBlock() instanceof IFaceConnector connector && link.isPresent()
                && !connector.accepts(state, face, DataLines.of(link.get()))) {
            return Optional.empty();
        }
        return connectivity.networkOf(number.getAsLong());
    }
}
