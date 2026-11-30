/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextCodecs;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

/**
 * Server to client: the listing of directory {@code dir} on a computer's system disk, for the Files
 * app. Each {@link WireFile} carries the file path, its extension, its disk-space weight in
 * mB-equivalents, whether it is read-only (a {@code .dat} storage projection or an installer's files),
 * and, for a {@code .dat}, the item it projects and how many are stored. With it, how big the system disk is and
 * how much of it is free, in megabytes, which Quince's Seeker writes over its icons; both nought with no disk.
 */
@TextHolder
public record DiskFilesPayload(String dir, List<WireFile> files, List<WireVolume> volumes, long diskMb,
                               long freeMb) implements CustomPacketPayload {

    /* What a volume is called when nobody has named it, in the player's language. */
    public static final TextKey LOCAL_DISK = TextKey.of("jsc.disk_files.local_disk", "Local Disk");
    /** The startup disk, as Quince's systems name the disk they install on. */
    public static final TextKey QUINCE_DISK = TextKey.of("jsc.quince.disk_name", "Quince HD");
    public static final TextKey SETUP = TextKey.of("jsc.disk_files.setup", "%s Setup");
    public static final TextKey REMOVABLE_DRIVE = TextKey.of("jsc.disk_files.removable_drive", "Removable Drive");
    public static final TextKey NETWORK = TextKey.of("jsc.disk_files.network", "Network");

    public static final int MAX_FILES = 512;
    public static final int MAX_VOLUMES = 32;

    public static final CustomPacketPayload.Type<DiskFilesPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "disk_files"));

    public static final StreamCodec<RegistryFriendlyByteBuf, DiskFilesPayload> STREAM_CODEC =
            StreamCodec.composite(
                    PayloadCodecs.PATH, DiskFilesPayload::dir,
                    WireFile.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_FILES)), DiskFilesPayload::files,
                    WireVolume.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_VOLUMES)), DiskFilesPayload::volumes,
                    ByteBufCodecs.VAR_LONG, DiskFilesPayload::diskMb,
                    ByteBufCodecs.VAR_LONG, DiskFilesPayload::freeMb,
                    DiskFilesPayload::new);

    /* Copied on the way in, so what the client is handed cannot change under it after it arrives. */
    public DiskFilesPayload {
        files = List.copyOf(files);
        volumes = List.copyOf(volumes);
    }

    @Override
    public CustomPacketPayload.Type<DiskFilesPayload> type() {
        return TYPE;
    }

    /**
     * One mountable volume for the explorer's drive tree: a {@code key} that addresses it ({@code ""}
     * for the system disk, {@code "media:<readerPos>"} for a removable drive) and its display label: the name the
     * player gave it, or what such a volume is called.
     */
    public record WireVolume(String key, Text label) {

        public static final StreamCodec<RegistryFriendlyByteBuf, WireVolume> STREAM_CODEC =
                StreamCodec.composite(
                        ByteBufCodecs.stringUtf8(64), WireVolume::key,
                        TextCodecs.STREAM_CODEC, WireVolume::label,
                        WireVolume::new);

        /** Whether this volume is a medium in a linked drive rather than the system disk. */
        public boolean removable() {
            return key.startsWith("media:");
        }
    }

    /**
     * One listed entry: path, extension (no dot), disk weight in mB-eq, the read-only flag, and the
     * {@code directory} flag; the client renders a directory as a folder that navigates on open. A
     * {@code .dat} entry also names the item it projects and how many of it are stored, so the
     * explorer can show the item itself instead of a file name.
     */
    /**
     * One entry of a listing.
     *
     * @param system whether it is one of the files the system or a program generates on the disk: the player may
     *               delete it, and is warned first that the system or its programs may stop working without it
     */
    public record WireFile(String path, String ext, long weight, boolean readOnly, boolean directory,
                           String itemId, long count, boolean system) {

        /** The plain entry: no projected item. */
        public WireFile(final String path, final String ext, final long weight, final boolean readOnly,
                        final boolean directory) {
            this(path, ext, weight, readOnly, directory, "", 0L, false);
        }

        /** An entry that is not one of the system's own files. */
        public WireFile(final String path, final String ext, final long weight, final boolean readOnly,
                        final boolean directory, final String itemId, final long count) {
            this(path, ext, weight, readOnly, directory, itemId, count, false);
        }

        // Written by hand: composite() tops out at six pairs, and an entry now carries eight fields.
        public static final StreamCodec<RegistryFriendlyByteBuf, WireFile> STREAM_CODEC =
                StreamCodec.of((buf, f) -> {
                    PayloadCodecs.PATH.encode(buf, f.path());
                    buf.writeUtf(f.ext(), 16);
                    buf.writeVarLong(f.weight());
                    buf.writeBoolean(f.readOnly());
                    buf.writeBoolean(f.directory());
                    buf.writeUtf(f.itemId(), 96);
                    buf.writeVarLong(f.count());
                    buf.writeBoolean(f.system());
                }, buf -> new WireFile(PayloadCodecs.PATH.decode(buf), buf.readUtf(16), buf.readVarLong(),
                        buf.readBoolean(), buf.readBoolean(), buf.readUtf(96), buf.readVarLong(), buf.readBoolean()));

        /** Whether this entry projects a stored item. */
        public boolean projectsItem() {
            return !itemId.isEmpty();
        }
    }
}
