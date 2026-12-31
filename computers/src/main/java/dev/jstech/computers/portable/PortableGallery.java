/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable;

import dev.jstech.computers.advancement.JscEvents;
import dev.jstech.computers.operation.payload.NetworkNodeInfo;
import dev.jstech.computers.operation.payload.files.FileAccess;
import dev.jstech.computers.operation.payload.network.NetworkPayloads;
import dev.jstech.computers.operation.payload.portable.PortableGalleryPayload;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.KernelDef;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.os.fs.FsPaths;
import dev.jstech.computers.os.fs.RecordingFile;
import dev.jstech.computers.os.fs.SystemLayout;
import dev.jstech.core.audio.media.MediaId;
import dev.jstech.core.audio.media.MediaInfo;
import dev.jstech.core.audio.media.MediaStore;
import dev.jstech.core.audio.media.MediaTags;
import dev.jstech.core.audio.media.MediaUploads;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.log.CoreLogs;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.util.ShortId;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import dev.jstech.core.video.VideoFile;
import dev.jstech.core.video.VideoIndex;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

/**
 * A portable's gallery on the server (computers/docs/design/wireless.md): the pictures and the videos its camera took,
 * kept with a small copy of each in the device's own storage, which they fill by their bytes. One is marked as liked,
 * deleted, or sent to a personal computer of the network, as a file in its pictures or its videos folder naming what
 * the store keeps, as a song's file does; and a video is cut into a new one.
 */
@TextHolder
public final class PortableGallery {

    /* The picture's file, the computer. */
    static final TextKey SENT = TextKey.of("jsc.portable.gallery.sent", "%s sent to %s");
    static final TextKey NOT_SENT = TextKey.of("jsc.portable.gallery.not_sent", "%s could not be written on %s");
    static final TextKey NO_DISK = TextKey.of("jsc.portable.gallery.no_disk",
            "%s has no system disk with folders to keep it on");
    static final TextKey DISK_FULL = TextKey.of("jsc.portable.gallery.disk_full", "%s has no room for it");
    static final TextKey GONE = TextKey.of("jsc.portable.gallery.gone",
            "That computer is not on the network any more");
    static final TextKey NOT_CUT = TextKey.of("jsc.portable.gallery.not_cut", "The video could not be cut");

    private static final Logger LOGGER = CoreLogs.MEDIA.logger();
    /* The shortest a video is cut to, in milliseconds. */
    private static final int SHORTEST_CUT = 200;

    private PortableGallery() {
    }

    /** Sends {@code player} what the gallery of the device {@code device} shows, with {@code note} under it. */
    public static void view(final ServerPlayer player, final ServerLevel level, final UUID device,
                            final PortableState state, final Text note) {
        view(player, level, device, state, note, "");
    }

    /**
     * As {@link #view(ServerPlayer, ServerLevel, UUID, PortableState, Text)}, naming the computer a picture was just
     * sent to, which the phone says over its gallery as a phone says a picture went.
     */
    private static void view(final ServerPlayer player, final ServerLevel level, final UUID device,
                             final PortableState state, final Text note, final String sentTo) {
        final List<PortableGalleryPayload.Picture> pictures = new ArrayList<>();
        for (final PortablePicture picture : state.pictures()) {
            pictures.add(PortableGalleryPayload.Picture.of(picture));
        }
        PacketDistributor.sendToPlayer(player, new PortableGalleryPayload(device, pictures, targets(level, device),
                note, sentTo, room(player, state)));
    }

    /** Sends {@code player} only the picture behind the device's lock, which is all a locked one shows. */
    static void wallpaper(final ServerPlayer player, final UUID device, final PortableState state) {
        final PortablePicture picture = state.picture(state.settings().value(MobileSetting.WALLPAPER));
        PacketDistributor.sendToPlayer(player, new PortableGalleryPayload(device, picture == null ? List.of()
                : List.of(PortableGalleryPayload.Picture.of(picture)), List.of(), Text.EMPTY, "", 0L));
    }

    /*
     * How large a video its camera may take now, in bytes: what its storage and its gallery have room for, and what the
     * server still takes of the player's.
     */
    private static long room(final ServerPlayer player, final PortableState state) {
        return state.model().videoRows() <= 0 || state.pictures().size() >= PortableState.MOST_PICTURES ? 0L
                : Math.min(PortableStorage.bytesIn(state.model(), state.free()),
                        MediaUploads.room(player, VideoIndex.FORMAT));
    }

    /** The personal computers of the device's network, as its apps list them to send to or take from. */
    public static List<PortableGalleryPayload.Target> targets(final ServerLevel level, final UUID device) {
        final List<PortableGalleryPayload.Target> targets = new ArrayList<>();
        final NetworkUuid network = networkOf(level, device);
        if (network != null) {
            for (final Map.Entry<NodeUuid, NetworkNodeInfo> pc
                    : NetworkPayloads.personalComputers(level, network).entrySet()) {
                targets.add(new PortableGalleryPayload.Target(pc.getKey().asString(), nameOf(pc.getKey(),
                        pc.getValue()), pc.getValue().link().wifi() != null ? PortableGalleryPayload.Target.WIFI
                        : pc.getValue().link().link()));
            }
        }
        return targets;
    }

    /** The personal computer of node {@code node} on the device's network, with the name its list shows; or null. */
    @Nullable
    public static Named computerNamed(final ServerLevel level, final UUID device, final String node) {
        final NetworkUuid network = networkOf(level, device);
        if (network == null) {
            return null;
        }
        final IOsHost computer = computerOf(level, network, node);
        final NetworkNodeInfo info;
        try {
            info = computer == null ? null
                    : NetworkPayloads.personalComputers(level, network).get(new NodeUuid(UUID.fromString(node)));
        } catch (final IllegalArgumentException malformed) {
            return null;
        }
        return info == null ? null : new Named(computer, nameOf(new NodeUuid(UUID.fromString(node)), info));
    }

    /** A computer of the device's network and the name its apps list it by. */
    public record Named(IOsHost computer, String name) {
    }

    /** Sends the picture or the video numbered {@code number} to the personal computer of node {@code node}. */
    public static void send(final ServerPlayer player, final ServerLevel level, final UUID device,
                            final PortableState state, final int number, final String node) {
        final PortablePicture picture = state.picture(number);
        if (picture == null || networkOf(level, device) == null) {
            return;
        }
        final Named computer = computerNamed(level, device, node);
        if (computer == null) {
            view(player, level, device, state, GONE.text());
            return;
        }
        final Text note = write(level, player, computer.computer(), computer.name(), picture);
        final boolean sent = note instanceof Text.Translated said && said.key().equals(SENT);
        view(player, level, device, state, note, sent ? computer.name() : "");
    }

    /** Keeps the picture or the video numbered {@code number} on {@code computer}, whose Your phone shows it. */
    public static Text keepOn(final ServerPlayer player, final ServerLevel level, final Named computer,
                              final PortableState state, final int number) {
        final PortablePicture picture = state.picture(number);
        return picture == null ? Text.EMPTY : write(level, player, computer.computer(), computer.name(), picture);
    }

    /** Deletes the picture numbered {@code number}, which gives its room back. */
    public static void delete(final ServerPlayer player, final ServerLevel level, final UUID device,
                              final int number) {
        PortableDevices.get(level.getServer()).deletePicture(device, number);
        again(player, level, device, Text.EMPTY);
    }

    /** Marks the picture numbered {@code number} as liked, or no longer. */
    static void like(final ServerPlayer player, final ServerLevel level, final UUID device, final int number) {
        PortableDevices.get(level.getServer()).likePicture(device, number);
        again(player, level, device, Text.EMPTY);
    }

    /**
     * Cuts the video numbered {@code number} into a new one of its part {@code span} says, as {@code "from to"} in
     * milliseconds: off the game's thread, as it goes over the whole file.
     */
    static void cut(final ServerPlayer player, final ServerLevel level, final UUID device, final PortableState state,
                    final int number, final String span) {
        final PortablePicture video = state.picture(number);
        final MediaStore store = MediaStore.current().orElse(null);
        final int space = span.indexOf(' ');
        if (video == null || !video.take().video() || store == null || space < 0) {
            return;
        }
        final long from;
        final long to;
        try {
            from = Math.max(0L, Long.parseLong(span.substring(0, space)));
            to = Math.min(video.take().millis(), Long.parseLong(span.substring(space + 1)));
        } catch (final NumberFormatException malformed) {
            return;
        }
        if (to - from < SHORTEST_CUT) {
            again(player, level, device, NOT_CUT.text());
            return;
        }
        // Said before the whole video is gone over: a full gallery takes no cut, however short.
        if (state.pictures().size() >= PortableState.MOST_PICTURES) {
            again(player, level, device, PortableCamera.FULL.text());
            return;
        }
        if (state.free() <= 0L) {
            again(player, level, device, PortableCamera.NO_ROOM.text());
            return;
        }
        CompletableFuture.supplyAsync(() -> cut(store, video.media(), from, to), Util.ioPool())
                .thenAcceptAsync(cut -> {
                    final PortablePicture.Take was = video.take();
                    if (cut != null && !fits(level, device, cut.media())) {
                        // What it weighs is known only now: it goes before the store keeps what no device has.
                        discard(cut);
                        again(player, level, device, PortableCamera.NO_ROOM.text());
                        return;
                    }
                    if (cut == null || !kept(store, cut)) {
                        again(player, level, device, NOT_CUT.text());
                        return;
                    }
                    store.broughtBy(cut.media(), player.getUUID());
                    PortableCamera.keep(player, level, device, cut.media(), new PortablePicture.Take(was.width(),
                            was.height(), (int) (to - from), was.rate(), was.taken()));
                }, level.getServer());
    }

    /* The part of the video {@code media} from {@code from} to {@code to}, in a file of its own; or null. */
    @Nullable
    private static Cut cut(final MediaStore store, final MediaId media, final long from, final long to) {
        try (VideoFile video = VideoFile.open(store.path(media))) {
            final Path file = store.newIncoming(media);
            try (OutputStream out = Files.newOutputStream(file)) {
                video.cut(from, to, out);
            }
            return new Cut(file, MediaId.of(file, VideoIndex.FORMAT));
        } catch (final IOException unreadable) {
            LOGGER.warn("Could not cut a video: {}", unreadable.getMessage());
            return null;
        }
    }

    /* Whether the device {@code device} has room for {@code media} now. */
    private static boolean fits(final ServerLevel level, final UUID device, final MediaId media) {
        final PortableState now = PortableDevices.get(level.getServer()).find(device);
        return now != null && now.pictures().size() < PortableState.MOST_PICTURES
                && PortableStorage.pictureWeight(now.model(), media.bytes()) <= now.free();
    }

    /* Deletes a cut video no device has room for. */
    private static void discard(final Cut cut) {
        try {
            Files.deleteIfExists(cut.file());
        } catch (final IOException stays) {
            LOGGER.warn("Could not delete a cut video: {}", stays.getMessage());
        }
    }

    /* Has the store keep a cut video; whether it did. */
    private static boolean kept(final MediaStore store, final Cut cut) {
        try {
            store.adopt(cut.file(), cut.media());
            return true;
        } catch (final IOException unwritten) {
            LOGGER.warn("Could not keep a cut video: {}", unwritten.getMessage());
            return false;
        }
    }

    /* A video cut from another, on its way into the store, and what it is called there. */
    private record Cut(Path file, MediaId media) {
    }

    /* Shows the gallery again, as it is now, unless the device or the player is gone. */
    private static void again(final ServerPlayer player, final ServerLevel level, final UUID device,
                              final Text note) {
        final PortableState state = PortableDevices.get(level.getServer()).find(device);
        if (state != null && !player.hasDisconnected()) {
            view(player, level, device, state, note);
        }
    }

    /*
     * Writes the picture {@code sender} sent as a file on the computer called {@code computerName}, in its pictures
     * folder, or its videos one for a video; says how.
     */
    private static Text write(final ServerLevel level, final ServerPlayer sender, final IOsHost computer,
                              final String computerName, final PortablePicture picture) {
        final ItemStack disk = computer.systemDisk();
        final FilesystemKind kind = FileAccess.filesystemKindOf(computer);
        if (disk.isEmpty() || kind != FilesystemKind.HIERARCHICAL) {
            return NO_DISK.with(computerName);
        }
        final PortablePicture.Take take = picture.take();
        final OsDef os = computer.installedOs();
        final KernelDef kernel = os == null ? null : OsRegistry.kernelOf(os);
        final String dir = take.video() ? SystemLayout.videosDirFor(os, kernel)
                : SystemLayout.picturesDirFor(os, kernel);
        if (!DiskFilesystem.mkdirs(disk, dir, kind)) {
            return NOT_SENT.with(picture.fileName(), computerName);
        }
        final FileType type = take.video() ? FileType.MP4 : FileType.PNG;
        final String content = new RecordingFile(picture.media(), take.video()
                ? new MediaInfo(take.millis(), 0, 0, 0, MediaTags.EMPTY) : MediaInfo.STILL).write();
        final String path = DiskFilesystem.uniquePath(disk, FsPaths.join(dir,
                RecordingFile.stemOf(picture.fileName(), "picture")), "." + type.extension(), content);
        final DiskFilesystem.WriteResult result = DiskFilesystem.write(disk, path, type, content,
                computer.systemDiskFreeWeight() + DiskFilesystem.weightOf(disk, path), kind, level.getDayTime());
        computer.setChanged();
        if (result == DiskFilesystem.WriteResult.OK) {
            MediaStore.current().ifPresent(store -> store.used(picture.media()));
            JscEvents.award(sender, JscEvents.PHOTO_SENT);
            return SENT.with(FsPaths.fileName(path), computerName);
        }
        return result == DiskFilesystem.WriteResult.DISK_FULL ? DISK_FULL.with(computerName)
                : NOT_SENT.with(picture.fileName(), computerName);
    }

    /* The personal computer of node {@code node} on {@code network}, loaded, or null. */
    @Nullable
    private static IOsHost computerOf(final ServerLevel level, final NetworkUuid network, final String node) {
        for (final NetworkSystem.PersonalComputerNode pc : NetworkSystem.get(level).personalComputersOf(network)) {
            if (pc.nodeUuid().asString().equals(node)
                    && level.getBlockEntity(BlockPos.of(pc.pos())) instanceof IOsHost computer) {
                return computer;
            }
        }
        return null;
    }

    /* What a computer is called in the list: the name it was given, or PC and its short id. */
    private static String nameOf(final NodeUuid node, final NetworkNodeInfo info) {
        return info.name().isEmpty() ? "PC-" + ShortId.of(node.asString()) : info.name();
    }

    @Nullable
    private static NetworkUuid networkOf(final ServerLevel level, final UUID device) {
        final PortableLinks.Joined joined = PortableLinks.of(level, device);
        return joined == null ? null : joined.network();
    }
}
