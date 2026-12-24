/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import dev.jstech.computers.host.IHostAddress;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

/**
 * Client to server: pack {@code paths} on the machine at {@code hostPos} into the archive at
 * {@code archivePath}.
 *
 * <p>The packing happens on the server because the disk's free space is the server's to judge and the
 * saving has to be real: an archive written by a client could claim any weight it liked.
 *
 * <p>With {@code removeOriginals} the files that went in are deleted once the archive is safely written,
 * which is the whole point of archiving on a disk that is short of room. It is refused rather than done
 * halfway: nothing is deleted unless the archive was written.
 *
 * <p>With {@code replace} a file of that name already there gives way to the archive, the player having been asked.
 * Without it the archive takes the first free name after it, "notes (2).ark", and the other file stays as it was.
 */
public record ArchiveFilesPayload(IHostAddress hostPos, String archivePath, List<String> paths,
                                  boolean removeOriginals, boolean replace) implements CustomPacketPayload {

    public ArchiveFilesPayload {
        paths = List.copyOf(paths);
    }

    /** Packs into a name nobody chose, so nothing gives way to it. */
    public ArchiveFilesPayload(final IHostAddress hostPos, final String archivePath, final List<String> paths,
                               final boolean removeOriginals) {
        this(hostPos, archivePath, paths, removeOriginals, false);
    }

    /** How many files one request may name, which is what the archive format holds anyway. */
    public static final int MAX_PATHS = 512;

    public static final CustomPacketPayload.Type<ArchiveFilesPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "archive_files"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ArchiveFilesPayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, ArchiveFilesPayload::hostPos,
                    PayloadCodecs.PATH, ArchiveFilesPayload::archivePath,
                    PayloadCodecs.PATH.apply(ByteBufCodecs.list(MAX_PATHS)),
                    ArchiveFilesPayload::paths,
                    ByteBufCodecs.BOOL, ArchiveFilesPayload::removeOriginals,
                    ByteBufCodecs.BOOL, ArchiveFilesPayload::replace,
                    ArchiveFilesPayload::new);

    @Override
    public CustomPacketPayload.Type<ArchiveFilesPayload> type() {
        return TYPE;
    }
}
