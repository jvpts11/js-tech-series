/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.os.media.MediaVolume;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextCodecs;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import io.netty.buffer.ByteBuf;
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
 * how much of it is free, in megabytes, which Quince's Seeker writes over its icons; both nought with no disk. It
 * names the machine listed, so a remote session's desktop in a window and the desktop around it each take only their
 * own machine's listings.
 */
@TextHolder
public record DiskFilesPayload(IHostAddress host, String dir, List<WireFile> files, List<WireVolume> volumes,
                               long diskMb, long freeMb, String network) implements CustomPacketPayload {

    /* What a volume is called when nobody has named it, in the player's language. */
    public static final TextKey LOCAL_DISK = TextKey.of("jsc.disk_files.local_disk", "Local Disk");
    /** One of the machine's other volumes, when nobody has named it, as Frames names a volume it made. */
    public static final TextKey NEW_VOLUME = TextKey.of("jsc.disk_files.new_volume", "New Volume");
    /** The startup disk, as Quince's systems name the disk they install on. */
    public static final TextKey QUINCE_DISK = TextKey.of("jsc.quince.disk_name", "Quince HD");
    public static final TextKey SETUP = TextKey.of("jsc.disk_files.setup", "%s Setup");
    public static final TextKey REMOVABLE_DRIVE = TextKey.of("jsc.disk_files.removable_drive", "Removable Drive");
    public static final TextKey NETWORK = TextKey.of("jsc.disk_files.network", "Network");

    public static final int MAX_FILES = 512;
    /**
     * The most volumes a listing names, which is more than anybody builds: twelve docks of three disks, each with the
     * dock's own port, are 48 before a hub is added. A machine with more shows the first ones.
     */
    public static final int MAX_VOLUMES = 256;
    /** The longest name of the machine's network that travels: what This PC calls its storage by. */
    public static final int MOST_NETWORK_NAME = 48;

    public static final CustomPacketPayload.Type<DiskFilesPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "disk_files"));

    private static final StreamCodec<RegistryFriendlyByteBuf, List<WireFile>> FILES =
            WireFile.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_FILES));
    private static final StreamCodec<RegistryFriendlyByteBuf, List<WireVolume>> VOLUMES =
            WireVolume.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_VOLUMES));
    private static final StreamCodec<ByteBuf, String> NETWORK_NAME = ByteBufCodecs.stringUtf8(MOST_NETWORK_NAME);

    public static final StreamCodec<RegistryFriendlyByteBuf, DiskFilesPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> {
                IHostAddress.STREAM_CODEC.encode(buf, p.host());
                PayloadCodecs.PATH.encode(buf, p.dir());
                FILES.encode(buf, p.files());
                VOLUMES.encode(buf, p.volumes());
                ByteBufCodecs.VAR_LONG.encode(buf, p.diskMb());
                ByteBufCodecs.VAR_LONG.encode(buf, p.freeMb());
                NETWORK_NAME.encode(buf, p.network());
            },
            buf -> new DiskFilesPayload(IHostAddress.STREAM_CODEC.decode(buf), PayloadCodecs.PATH.decode(buf),
                    FILES.decode(buf), VOLUMES.decode(buf), ByteBufCodecs.VAR_LONG.decode(buf),
                    ByteBufCodecs.VAR_LONG.decode(buf), NETWORK_NAME.decode(buf)));

    /*
     * Copied on the way in, so what the client is handed cannot change under it after it arrives, and held to what the
     * packet carries: every window that lists files asks for this, and a list past its cap would drop the player.
     */
    public DiskFilesPayload {
        files = PayloadCodecs.first(files, MAX_FILES);
        volumes = PayloadCodecs.first(volumes, MAX_VOLUMES);
        network = network.length() > MOST_NETWORK_NAME ? network.substring(0, MOST_NETWORK_NAME) : network;
    }

    /** A listing with no network to name, as a machine on none has. */
    public DiskFilesPayload(final IHostAddress host, final String dir, final List<WireFile> files,
                            final List<WireVolume> volumes, final long diskMb, final long freeMb) {
        this(host, dir, files, volumes, diskMb, freeMb, "");
    }

    @Override
    public CustomPacketPayload.Type<DiskFilesPayload> type() {
        return TYPE;
    }

    /**
     * One mountable volume for the explorer's drive tree: a {@code key} that addresses it ({@code ""}
     * for the system disk, {@code "media:<readerPos>"} for a removable drive or another of the machine's own volumes)
     * and its display label: the name the player gave it, or what such a volume is called.
     *
     * @param letter  the letter the machine gives it, or empty for one it gives none
     * @param totalMb how large it is, in megabytes, or 0 when that is not known
     * @param freeMb  how much of it is free, in megabytes
     * @param icon    what it is, for its icon: {@code system}, {@code disk}, a drive's type, or {@code network}
     */
    public record WireVolume(String key, Text label, String letter, long totalMb, long freeMb, String icon) {

        /** What a volume of the machine's own disks is drawn as. */
        public static final String SYSTEM = "system";
        public static final String DISK = "disk";
        public static final String NETWORK_ICON = "network";

        public static final StreamCodec<RegistryFriendlyByteBuf, WireVolume> STREAM_CODEC =
                StreamCodec.composite(
                        ByteBufCodecs.stringUtf8(64), WireVolume::key,
                        TextCodecs.STREAM_CODEC, WireVolume::label,
                        ByteBufCodecs.stringUtf8(1), WireVolume::letter,
                        ByteBufCodecs.VAR_LONG, WireVolume::totalMb,
                        ByteBufCodecs.VAR_LONG, WireVolume::freeMb,
                        ByteBufCodecs.stringUtf8(32), WireVolume::icon,
                        WireVolume::new);

        /** A volume with no letter nor figures: the network's shared folders. */
        public WireVolume(final String key, final Text label) {
            this(key, label, "", 0L, 0L, NETWORK_ICON);
        }

        /** Whether this volume is a medium in a linked drive rather than one of the machine's own disks. */
        public boolean removable() {
            final MediaVolume volume = MediaVolume.parse(key);
            return volume != null && !volume.internal();
        }

        /**
         * Whether this is a drive with nothing in it: listed with no size so a Frames My Computer shows the drive, as
         * the real one did, where a Linux file manager, which lists what is mounted, leaves it out.
         */
        public boolean noMedium() {
            return removable() && totalMb == 0L && freeMb == 0L;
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
