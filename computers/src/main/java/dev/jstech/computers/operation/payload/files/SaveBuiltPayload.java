/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.files;

import dev.jstech.computers.operation.payload.PayloadCodecs;
import dev.jstech.computers.operation.payload.SaveFilePayload;
import dev.jstech.computers.host.IHostAddress;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client to server: a studio built a program, and it is written where the machine's own build writes one
 * ({@code bin\Debug\name.exe} on the Frames), with the {@code .config} beside it saying the memory it asks for. A
 * file the player cannot write by hand is written here as a program's, which is what a build is.
 *
 * @param hostPos the machine
 * @param path    where the program goes, from the disk's root, with forward slashes
 * @param listing what was built
 * @param heapMb  the memory it asks for, in megabytes
 * @param builtFor the instruction sets it was built for, as a person reads them
 */
public record SaveBuiltPayload(IHostAddress hostPos, String path, String listing, int heapMb, String builtFor)
        implements CustomPacketPayload {

    /** The longest instruction-set line that travels. */
    public static final int MOST_BUILT_FOR = 64;

    public static final CustomPacketPayload.Type<SaveBuiltPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "save_built"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SaveBuiltPayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, SaveBuiltPayload::hostPos,
                    PayloadCodecs.PATH, SaveBuiltPayload::path,
                    ByteBufCodecs.stringUtf8(SaveFilePayload.MAX_CONTENT), SaveBuiltPayload::listing,
                    ByteBufCodecs.VAR_INT, SaveBuiltPayload::heapMb,
                    ByteBufCodecs.stringUtf8(MOST_BUILT_FOR), SaveBuiltPayload::builtFor,
                    SaveBuiltPayload::new);

    @Override
    public CustomPacketPayload.Type<SaveBuiltPayload> type() {
        return TYPE;
    }
}
