/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.firmware;

import dev.jstech.computers.host.IHostAddress;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client: a folder of one of the machine's disks, which Open Firmware's {@code dir} lists.
 *
 * @param host  the machine
 * @param files what is in it, folders first; empty for an empty one
 */
public record FirmwareListingPayload(IHostAddress host, List<Line> files) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<FirmwareListingPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "firmware_listing"));
    public static final StreamCodec<RegistryFriendlyByteBuf, FirmwareListingPayload> STREAM_CODEC =
            StreamCodec.of(FirmwareListingPayload::write, FirmwareListingPayload::read);

    public FirmwareListingPayload {
        files = List.copyOf(files);
    }

    @Override
    public CustomPacketPayload.Type<FirmwareListingPayload> type() {
        return TYPE;
    }

    private static void write(final RegistryFriendlyByteBuf buf, final FirmwareListingPayload payload) {
        IHostAddress.write(buf, payload.host);
        buf.writeVarInt(payload.files.size());
        for (final Line line : payload.files) {
            buf.writeUtf(line.name());
            buf.writeBoolean(line.folder());
            buf.writeVarLong(line.size());
            buf.writeVarLong(line.changed());
        }
    }

    private static FirmwareListingPayload read(final RegistryFriendlyByteBuf buf) {
        final IHostAddress host = IHostAddress.read(buf);
        final int count = buf.readVarInt();
        final List<Line> files = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            files.add(new Line(buf.readUtf(), buf.readBoolean(), buf.readVarLong(), buf.readVarLong()));
        }
        return new FirmwareListingPayload(host, files);
    }

    /**
     * A file of it.
     *
     * @param name    its name, with no path
     * @param folder  whether it is a folder
     * @param size    how much of the disk it takes
     * @param changed the world's day time it was last changed at; 0 when nobody knows
     */
    public record Line(String name, boolean folder, long size, long changed) {
    }
}
