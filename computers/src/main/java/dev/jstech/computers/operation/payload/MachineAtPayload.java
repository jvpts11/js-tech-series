/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.core.uuid.NodeUuid;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Server to client: which machine stands at an address now. A computer of its own is always the same one, but every
 * server of a rack answers at the rack's address, whichever the rack's screen is turned to, and what the player's game
 * keeps for one of them (the lines typed at its prompt, its open programs) is none of the next one's.
 *
 * @param hostPos the address
 * @param machine the machine there, by its node
 */
public record MachineAtPayload(IHostAddress hostPos, NodeUuid machine) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MachineAtPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "machine_at"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MachineAtPayload> STREAM_CODEC = StreamCodec.composite(
            IHostAddress.STREAM_CODEC, MachineAtPayload::hostPos,
            UUIDUtil.STREAM_CODEC.map(NodeUuid::new, NodeUuid::value), MachineAtPayload::machine,
            MachineAtPayload::new);

    /**
     * Tells {@code player}'s game which machine stands at {@code host} now. Said as a screen of the machine is made,
     * so it is there before the screen is; on the player's own game, or for a machine that is gone, it says nothing.
     */
    public static void tell(final Player player, final IHostAddress host) {
        if (player instanceof ServerPlayer listener && listener.connection != null
                && Hosts.at(listener.level(), host) instanceof IOsHost machine) {
            PacketDistributor.sendToPlayer(listener, new MachineAtPayload(host, machine.nodeUuid()));
        }
    }

    @Override
    public CustomPacketPayload.Type<MachineAtPayload> type() {
        return TYPE;
    }
}
