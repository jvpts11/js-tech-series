/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.desktop;

import dev.jstech.computers.host.IHostAddress;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * A virtual machine manager's ask of its server: a verb on a guest (create, start, stop, remove, resize, by the verb's
 * name), or none, which only asks for the table again.
 *
 * @param hostPos the server
 * @param verb    the verb's name, lower case; empty to only read the table
 * @param name    the guest
 * @param system  the system a new guest runs
 * @param vcpus   the cores it is given
 * @param mb      the memory it is given
 */
public record VmCommandPayload(IHostAddress hostPos, String verb, String name, String system, int vcpus, int mb)
        implements CustomPacketPayload {

    private static final int TEXT_MAX = 64;

    public static final CustomPacketPayload.Type<VmCommandPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "vm_command"));

    public static final StreamCodec<RegistryFriendlyByteBuf, VmCommandPayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, VmCommandPayload::hostPos,
                    ByteBufCodecs.stringUtf8(TEXT_MAX), VmCommandPayload::verb,
                    ByteBufCodecs.stringUtf8(TEXT_MAX), VmCommandPayload::name,
                    ByteBufCodecs.stringUtf8(TEXT_MAX), VmCommandPayload::system,
                    ByteBufCodecs.VAR_INT, VmCommandPayload::vcpus,
                    ByteBufCodecs.VAR_INT, VmCommandPayload::mb,
                    VmCommandPayload::new);

    /** Only the table, again. */
    public static VmCommandPayload read(final IHostAddress hostPos) {
        return new VmCommandPayload(hostPos, "", "", "", 0, 0);
    }

    @Override
    public CustomPacketPayload.Type<VmCommandPayload> type() {
        return TYPE;
    }
}
