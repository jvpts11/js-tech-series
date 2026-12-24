/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.files;

import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.KernelDef;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.WrittenPaths;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.StorageProjection;
import dev.jstech.computers.machine.DriveTable;
import dev.jstech.computers.os.media.FormattedMediaItem;
import dev.jstech.computers.os.media.IMediaDrive;
import dev.jstech.computers.os.media.MachineMedia;
import dev.jstech.computers.os.media.MediaItem;
import dev.jstech.computers.os.media.MediaVolume;
import dev.jstech.computers.operation.payload.DiskFilesPayload;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.DosPath;
import dev.jstech.computers.program.cli.NetPath;
import dev.jstech.computers.storage.DriveVolumes;
import dev.jstech.computers.storage.ServerStorageContents;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * The drives a computer's files live on (its system disk, a medium in a linked reader, a share on the network) and
 * the paths that name them.
 */
public final class FileAccess {

    /** The explorer's key for the network: the other machines' shares, under their host names. */
    static final String NET_ROOT = "net:";

    private FileAccess() {
    }

    /**
     * The shell of the machine the explorer is on, which is how another machine's shared folder is
     * reached: the path the explorer holds is handed to it in the shell's own spelling. Null on a
     * machine no shell can run on.
     */
    @Nullable
    static ServerCliComputer netShell(
            final ServerLevel level, final IOsHost computer) {
        if (computer instanceof IComputerTerminalHost terminal) {
            return new ServerCliComputer(terminal, level);
        }
        return null;
    }

    /** An explorer path on the network ({@code net:host/share/rest}) as the shell writes it ({@code \\host\share\rest}). */
    static String netDos(final String path) {
        return "\\\\" + path.substring(NET_ROOT.length()).replace('/', '\\');
    }

    /** The other way about: a path on the network as the explorer and the editors ask the machine for it. */
    public static String netName(final NetPath net) {
        return NET_ROOT + String.join("/", Stream.of(net.host(), net.share(), net.rest())
                .filter(part -> !part.isEmpty()).toList());
    }

    /**
     * A place on one of the computer's drives as the file windows and the editors ask the machine for it: the path
     * alone on the system disk, the volume's key before it on any other drive; null when no drive has that letter.
     */
    @Nullable
    public static String nameOf(final ServerLevel level, final IOsHost computer, final DosPath.Location at) {
        if (WrittenPaths.onSystemDisk(at)) {
            return at.storagePath();
        }
        final String letter = String.valueOf(at.drive());
        for (final DiskFilesPayload.WireVolume volume : FilePayloads.driveVolumes(computer, level)) {
            if (volume.letter().equals(letter)) {
                return at.isRoot() ? volume.key() : volume.key() + "/" + at.storagePath();
            }
        }
        return null;
    }

    /** An explorer path on the system disk as the shell writes it. */
    static String localDos(final String path) {
        return "C:\\" + path.replace('/', '\\');
    }

    /**
     * Resolves a {@code media:<readerPos>[/sub]} path to the medium's {@link ItemStack} in a linked drive,
     * or {@link ItemStack#EMPTY} if not reachable.
     */
    public static ItemStack mediaStackFor(final ServerLevel level,
            final IOsHost computer,
            final String mediaPath) {
        // A volume on one of the computer's own disks is reached as a removable one is, by its key.
        if (InternalVolumes.names(mediaPath)) {
            return InternalVolumes.stack(level, computer, mediaPath);
        }
        final IMediaDrive drive = driveOf(level, computer, mediaPath);
        return drive == null ? ItemStack.EMPTY : drive.medium();
    }

    /**
     * The volume a path lives on: the medium for a {@code media:} path (empty when it is not reachable), otherwise the
     * computer's system disk.
     */
    public static ItemStack volumeOf(final ServerLevel level, final IOsHost computer, final String path) {
        return path.startsWith("media:") ? mediaStackFor(level, computer, path) : computer.systemDisk();
    }

    /** The filesystem kind of the volume a path lives on: a medium is always hierarchical. */
    public static FilesystemKind kindOf(final IOsHost computer, final String path) {
        return path.startsWith("media:") ? FilesystemKind.HIERARCHICAL : filesystemKindOf(computer);
    }

    /** Strips the volume's key from a media path, leaving the path within the medium. */
    public static String mediaSubPath(final String mediaPath) {
        return MediaVolume.subPath(mediaPath);
    }

    /** Saves and shows the drive holding a media path's volume after its filesystem changed. */
    public static void commitMedia(final ServerLevel level,
            final IOsHost computer,
            final String mediaPath) {
        if (InternalVolumes.names(mediaPath)) {
            InternalVolumes.commit(level, computer, mediaPath);
            return;
        }
        final IMediaDrive drive = driveOf(level, computer, mediaPath);
        if (drive != null) {
            drive.commit();
        }
    }

    /**
     * Free space on a medium in mB-equivalents (capacity minus its stored files); a docked disk's as the computer's
     * own disks count it.
     */
    static long mediaFreeWeight(final ItemStack media) {
        /*
         * A DATA medium can also hold a stored item/fluid snapshot (MEDIA_DATA); both consume the medium's capacity,
         * and FormattedMediaItem.freeWeight deducts both. Ignoring MEDIA_DATA let the player write files past the
         * medium's real capacity.
         */
        return DriveVolumes.isDisk(media) ? DriveTable.freeWeightOf(media) : FormattedMediaItem.freeWeight(media);
    }

    /** Resolves the filesystem kind of the computer's installed OS, or NONE when absent. */
    public static FilesystemKind filesystemKindOf(
            final IOsHost computer) {
        final OsDef os = computer.installedOs();
        if (os == null) {
            return FilesystemKind.NONE;
        }
        final KernelDef kernel = OsRegistry.kernelOf(os);
        return kernel != null ? kernel.filesystem()
                : FilesystemKind.NONE;
    }

    /**
     * Moves the stored quantity of {@code key} from a computer's local storage onto a DATA {@code media} stack,
     * bounded by the medium's free capacity. Conservative: it extracts first and inserts only what was
     * extracted, capped by what fits, so the sum across the two stores is invariant, and nothing is created or
     * destroyed. Returns the number of native units actually moved.
     *
     * <p>Exposed so it can be exercised directly by a GameTest with real component stacks, without a
     * player/menu round-trip.
     */
    public static long transferDatToMedium(final IComputerTerminalHost host, final StorageKey key,
                                           final ItemStack media) {
        final long stored = host.localStore().count(key);
        if (stored <= 0L) {
            return 0L;
        }
        // How many native units fit in the medium's remaining capacity (weight budget / per-unit weight).
        final long unitWeight = Math.max(1L, key.weight(1L));
        final long roomUnits = mediaFreeWeight(media) / unitWeight;
        if (roomUnits <= 0L) {
            return 0L;
        }
        final long toMove = Math.min(stored, roomUnits);
        // Extract first; only what was actually extracted is ever inserted, so the two halves stay balanced.
        final long extracted = host.localStore().extract(key, toMove);
        if (extracted <= 0L) {
            return 0L;
        }
        try {
            final Map<StorageKey, Long> next = new LinkedHashMap<>(
                    MediaItem.data(media).items());
            next.merge(key, extracted, Long::sum);
            MediaItem.setData(media,
                    new ServerStorageContents(next));
        } catch (final RuntimeException e) {
            /*
             * The medium write failed after the items already left local storage; put them back so the
             * exceptional path still conserves items (nothing lost), then rethrow.
             */
            host.localStore().insert(key, extracted);
            throw e;
        }
        return extracted;
    }

    /**
     * Resolves a {@code .dat} path back to the {@link StorageKey} it projects, by re-running the deterministic
     * {@link StorageProjection} over the disk's storage volume and matching the requested path. Returns
     * {@code null} when no projected entry matches (e.g. a stale path).
     */
    @Nullable
    public static StorageKey resolveDatKey(final ItemStack disk, final String datPath) {
        return datIndexOf(disk).keys().get(datPath);
    }

    /**
     * Every {@code .dat} path of a disk's storage with the key it projects, read once, so a listing with many
     * {@code .dat} rows projects the storage a single time instead of once per row.
     */
    public static DatIndex datIndexOf(final ItemStack disk) {
        if (disk.isEmpty()) {
            return DatIndex.EMPTY;
        }
        final ServerStorageContents storage = DriveVolumes.contents(disk);
        /*
         * The projection emits one entry per key in iteration order, with a unique path each; pair each emitted
         * path with the storage key at the same position to invert the path back to its key.
         */
        final List<DiskFilesystem.FileEntry> entries = StorageProjection.project(storage);
        final Iterator<StorageKey> keys = storage.items().keySet().iterator();
        final Map<String, StorageKey> byPath = new HashMap<>();
        for (final DiskFilesystem.FileEntry entry : entries) {
            if (keys.hasNext()) {
                byPath.putIfAbsent(entry.path(), keys.next());
            }
        }
        return new DatIndex(storage, byPath);
    }

    /** The volume identity of a path: {@code ""} for the system disk, or the reader pos for a {@code media:} path. */
    static String volumeKey(final String path) {
        if (!path.startsWith("media:")) {
            return "";
        }
        final String rest = path.substring("media:".length());
        final int slash = rest.indexOf('/');
        return slash < 0 ? rest : rest.substring(0, slash);
    }

    /** The drive of this machine a media path's volume is in, or null when the machine has none there. */
    @Nullable
    private static IMediaDrive driveOf(final ServerLevel level, final IOsHost computer, final String mediaPath) {
        final MediaVolume volume = MediaVolume.parse(mediaPath);
        return volume == null ? null : MachineMedia.of(computer, level).find(volume);
    }

    /** The storage of a disk and the key behind each projected {@code .dat} path. */
    public record DatIndex(ServerStorageContents storage, Map<String, StorageKey> keys) {

        static final DatIndex EMPTY = new DatIndex(ServerStorageContents.EMPTY, Map.of());
    }
}
