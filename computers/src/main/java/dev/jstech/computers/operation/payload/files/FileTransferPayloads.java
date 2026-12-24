/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.files;

import dev.jstech.computers.client.os.DesktopCopies;
import dev.jstech.computers.machine.FileCopyJobs;
import dev.jstech.computers.operation.payload.CancelCopyPayload;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.operation.payload.CopyFilePayload;
import dev.jstech.computers.operation.payload.CopyProgressPayload;
import dev.jstech.computers.operation.payload.DesktopBalloonPayload;
import dev.jstech.computers.operation.payload.FileSavedPayload;
import dev.jstech.computers.operation.payload.MediumTransferPayload;
import dev.jstech.computers.operation.payload.MoveFilePayload;
import dev.jstech.computers.operation.payload.PauseCopyPayload;
import dev.jstech.computers.operation.payload.RenameVolumePayload;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.VolumeLabel;
import dev.jstech.computers.os.fs.CopyTiming;
import dev.jstech.computers.os.fs.DiskFiles;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FilesystemContents;
import dev.jstech.computers.os.fs.FsPaths;
import dev.jstech.computers.os.fs.StoredFile;
import dev.jstech.computers.os.media.MediaItem;
import dev.jstech.computers.os.media.MediaKind;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.jetbrains.annotations.Nullable;

import static dev.jstech.computers.operation.payload.files.FileAccess.NET_ROOT;
import static dev.jstech.computers.operation.payload.files.FileAccess.commitMedia;
import static dev.jstech.computers.operation.payload.files.FileAccess.kindOf;
import static dev.jstech.computers.operation.payload.files.FileAccess.localDos;
import static dev.jstech.computers.operation.payload.files.FileAccess.mediaFreeWeight;
import static dev.jstech.computers.operation.payload.files.FileAccess.mediaStackFor;
import static dev.jstech.computers.operation.payload.files.FileAccess.mediaSubPath;
import static dev.jstech.computers.operation.payload.files.FileAccess.netDos;
import static dev.jstech.computers.operation.payload.files.FileAccess.netShell;
import static dev.jstech.computers.operation.payload.files.FileAccess.resolveDatKey;
import static dev.jstech.computers.operation.payload.files.FileAccess.transferDatToMedium;
import static dev.jstech.computers.operation.payload.files.FileAccess.volumeKey;
import static dev.jstech.computers.operation.payload.files.FileAccess.volumeOf;
import static dev.jstech.computers.operation.payload.interactor.NetworkInteractorPayloads.sendNetworkInteractor;
import static dev.jstech.computers.operation.payload.terminal.TerminalHosts.niHost;

/**
 * The payloads that copy and move files between drives, move a data file onto a medium and rename a volume.
 */
public final class FileTransferPayloads {

    /** How many names a copy tries ("name", "name - Copy", "name - Copy (2)" and on) before it gives up. */
    private static final int MAX_COPY_NAMES = 100;

    private FileTransferPayloads() {
    }

    /** Registers the payloads this class handles. */
    public static void register(final PayloadRegistrar registrar) {
        ComputerAccess.accept(registrar, CopyFilePayload.TYPE, CopyFilePayload.STREAM_CODEC,
                ComputerAccess.machine(CopyFilePayload::hostPos), FileTransferPayloads::handleCopyFile);
        ComputerAccess.accept(registrar, MoveFilePayload.TYPE, MoveFilePayload.STREAM_CODEC,
                ComputerAccess.machine(MoveFilePayload::hostPos), FileTransferPayloads::handleMoveFile);
        ComputerAccess.accept(registrar, MediumTransferPayload.TYPE, MediumTransferPayload.STREAM_CODEC,
                ComputerAccess.machine(MediumTransferPayload::hostPos), FileTransferPayloads::handleMediumTransfer);
        ComputerAccess.accept(registrar, RenameVolumePayload.TYPE, RenameVolumePayload.STREAM_CODEC,
                ComputerAccess.machine(RenameVolumePayload::host), FileTransferPayloads::handleRenameVolume);
        ComputerAccess.accept(registrar, CancelCopyPayload.TYPE, CancelCopyPayload.STREAM_CODEC,
                ComputerAccess.machine(CancelCopyPayload::hostPos),
                (payload, player, level) -> FileCopyJobs.cancel(level, payload.hostPos(), payload.job()));
        ComputerAccess.accept(registrar, PauseCopyPayload.TYPE, PauseCopyPayload.STREAM_CODEC,
                ComputerAccess.machine(PauseCopyPayload::hostPos),
                (payload, player, level) -> FileCopyJobs.pauseBy(level, payload.hostPos(), player,
                        payload.pause()));
        registrar.playToClient(CopyProgressPayload.TYPE, CopyProgressPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> DesktopCopies.accept(payload)));
    }

    /**
     * Copies a file within a volume or across to another one; the source stays. The copy takes the time its size
     * and the slower of the two volumes say, or the slowest cable on the way to another machine, and the file arrives
     * when that time is up.
     */
    private static void handleCopyFile(final CopyFilePayload payload, final ServerPlayer player,
                                       final ServerLevel level) {
        copy(level, player, payload.hostPos(), payload.src(), payload.destDir());
    }

    /**
     * Starts copying the file at {@code src} into {@code destDir} on the machine at {@code host} for {@code player},
     * which is what pasting a copy in the explorer does: the file arrives when the copy's time is up.
     */
    public static void copy(final ServerLevel level, final ServerPlayer player, final IHostAddress host,
                            final String src, final String destDir) {
        if (!(Hosts.at(level, host) instanceof IOsHost computer)) {
            return;
        }
        // Each folder made inside the one being copied would be one more folder to copy, down to the longest path.
        if (intoItself(src, destDir)) {
            refuse(player, host, FileTransferTexts.NOT_COPIED, src, FileTransferTexts.INTO_ITSELF.text());
            return;
        }
        final FileCopyJobs.Copy copy = CopyPlans.plan(level, computer, CopyProgressPayload.COPY, src, destDir);
        FileCopyJobs.start(level, host, player, copy, CopyTiming.ticks(copy.sizeMb(), copy.mbPerSecond()),
                () -> copyNow(level, player, host, src, destDir));
    }

    /**
     * The copy carried out: a projected file has no bytes and is refused by the read; a name already taken gets a
     * numbered copy rather than overwriting. Whoever asked is told when it did not go.
     */
    private static void copyNow(final ServerLevel level, final ServerPlayer player, final IHostAddress host,
                                final String src, final String destDir) {
        if (!(Hosts.at(level, host) instanceof IOsHost computer)) {
            return;
        }
        final Text refusal = src.startsWith(NET_ROOT) || destDir.startsWith(NET_ROOT)
                ? copyAcrossNetwork(level, computer, src, destDir) : transfer(level, computer, src, destDir, true);
        if (!refusal.isEmpty()) {
            refuse(player, host, FileTransferTexts.NOT_COPIED, src, refusal);
        }
    }

    /*
     * A copy to or from another machine's share goes through the shell, which reads where the file is and writes where
     * it goes; a medium is not on that road. Returns why it did not go, empty when it did.
     */
    private static Text copyAcrossNetwork(final ServerLevel level, final IOsHost computer, final String src,
                                          final String destDir) {
        if (src.startsWith("media:") || destDir.startsWith("media:")) {
            return FileTransferTexts.THROUGH_THE_DISK.text();
        }
        final ServerCliComputer shell = netShell(level, computer);
        if (shell == null) {
            return FileSavedPayload.NO_SHELL.text();
        }
        final ICliComputer.FsResult copied = shell.copyPath(src.startsWith(NET_ROOT) ? netDos(src) : localDos(src),
                destDir.startsWith(NET_ROOT) ? netDos(destDir) : localDos(destDir));
        if (!copied.ok()) {
            return copied.message();
        }
        computer.setChanged();
        return Text.EMPTY;
    }

    /**
     * Moves a file. Within one volume it is only renamed, at once; across to another it is copied there and taken
     * away here, which takes the time a copy between those two volumes does.
     */
    private static void handleMoveFile(final MoveFilePayload payload, final ServerPlayer player,
                                       final ServerLevel level) {
        move(level, player, payload.hostPos(), payload.srcPath(), payload.destDir(), payload.replace());
    }

    /** Moves a file on the computer at {@code host}, for {@code player}, as a cut and paste in its window does. */
    public static void move(final ServerLevel level, final ServerPlayer player, final IHostAddress host,
                            final String src, final String destDir) {
        move(level, player, host, src, destDir, false);
    }

    /**
     * The same, where {@code replace} says whether a file of the same name already in {@code destDir} gives way to
     * the one moved: the player was asked and chose to replace it. Without it a name taken there leaves the file
     * where it was.
     */
    public static void move(final ServerLevel level, final ServerPlayer player, final IHostAddress host,
                            final String src, final String destDir, final boolean replace) {
        if (!(Hosts.at(level, host) instanceof IOsHost computer)) {
            return;
        }
        if (volumeKey(src).equals(volumeKey(destDir)) || src.startsWith(NET_ROOT) || destDir.startsWith(NET_ROOT)) {
            moveNow(level, player, host, src, destDir, replace);
            return;
        }
        final FileCopyJobs.Copy move = CopyPlans.plan(level, computer, CopyProgressPayload.MOVE, src, destDir);
        FileCopyJobs.start(level, host, player, move, CopyTiming.ticks(move.sizeMb(), move.mbPerSecond()),
                () -> moveNow(level, player, host, src, destDir, replace));
    }

    private static void moveNow(final ServerLevel level, final ServerPlayer player, final IHostAddress host,
                                final String src, final String destDir, final boolean replace) {
        if (!(Hosts.at(level, host) instanceof IOsHost computer)) {
            return;
        }
        if (src.startsWith(NET_ROOT) || destDir.startsWith(NET_ROOT)) {
            // A file on another machine is copied, not moved: the copy is what the explorer offers.
            return;
        }
        final Text refusal = volumeKey(src).equals(volumeKey(destDir))
                ? moveWithin(level, computer, src, destDir, replace)
                : moveAcross(level, computer, src, destDir, replace);
        if (!refusal.isEmpty()) {
            refuse(player, host, FileTransferTexts.NOT_MOVED, src, refusal);
        }
    }

    /*
     * A move within one volume, in place. When the player chose to replace, what stands there gives way first, and the
     * volume is put back as it was if the move does not go through. Returns why it did not, empty when it did.
     */
    private static Text moveWithin(final ServerLevel level, final IOsHost computer, final String src,
                                   final String destDir, final boolean replace) {
        final ItemStack volume = volumeOf(level, computer, src);
        if (volume.isEmpty()) {
            return FileSavedPayload.NO_MEDIUM.text();
        }
        final String realSrc = within(src);
        final String target = joined(within(destDir), FsPaths.fileName(realSrc));
        // A file put back where it already is takes nothing's place, least of all its own.
        if (target.equals(realSrc)) {
            return Text.EMPTY;
        }
        if (intoItself(src, destDir)) {
            return FileTransferTexts.INTO_ITSELF.text();
        }
        final FilesystemKind kind = kindOf(computer, src);
        final FilesystemContents before = DiskFiles.of(volume);
        if (replace) {
            if (DiskFilesystem.isFolder(volume, target) && FsPaths.isUnder(target, realSrc)) {
                return FileTransferTexts.HOLDS_THE_SOURCE.text();
            }
            makeWay(volume, target, DiskFilesystem.isFolder(volume, realSrc), kind);
        }
        if (DiskFilesystem.move(volume, realSrc, within(destDir), kind)) {
            saved(level, computer, src);
            return Text.EMPTY;
        }
        if (replace) {
            DiskFiles.set(volume, before);
        }
        return taken(volume, target) ? FileTransferTexts.NAME_TAKEN.text() : FileTransferTexts.NOT_READ.text();
    }

    /*
     * A move from one volume to another (disk <-> media): the file or the folder is copied, then the source deleted. A
     * name already taken at the destination is not moved over, because the source is deleted after the write and the
     * file written over would be lost; when the player chose to replace it, it gives way first, and the volume is put
     * back exactly as it was if the write does not go through. Returns why it did not, empty when it did.
     */
    private static Text moveAcross(final ServerLevel level, final IOsHost computer, final String src,
                                   final String destDir, final boolean replace) {
        final ItemStack srcVol = volumeOf(level, computer, src);
        final ItemStack dstVol = volumeOf(level, computer, destDir);
        if (srcVol.isEmpty() || dstVol.isEmpty()) {
            return FileSavedPayload.NO_MEDIUM.text();
        }
        final String realSrc = within(src);
        final boolean folder = DiskFilesystem.isFolder(srcVol, realSrc);
        final FilesystemContents before = DiskFiles.of(dstVol);
        if (replace && makeWay(dstVol, joined(within(destDir), FsPaths.fileName(realSrc)), folder,
                kindOf(computer, destDir))) {
            saved(level, computer, destDir);
        }
        final Text refusal = transfer(level, computer, src, destDir, false);
        if (!refusal.isEmpty()) {
            if (replace) {
                DiskFiles.set(volumeOf(level, computer, destDir), before);
                saved(level, computer, destDir);
            }
            return refusal;
        }
        final ItemStack left = volumeOf(level, computer, src);
        if (folder) {
            DiskFilesystem.rmdir(left, realSrc, kindOf(computer, src));
        } else {
            DiskFilesystem.delete(left, realSrc);
        }
        saved(level, computer, src);
        return Text.EMPTY;
    }

    /**
     * Writes the file at {@code src} into the folder {@code destDir}, which may be on another volume, and saves the
     * volume it was written to.
     *
     * @param uniqueName whether a name already taken gets a numbered copy ("name - Copy.ext", then
     *                   "name - Copy (2).ext") rather than being refused
     * @return why nothing was written (the file could not be read, the volume is not reachable, the name was taken,
     *         the disk was full), empty when it was
     */
    private static Text transfer(final ServerLevel level, final IOsHost computer, final String src,
                                 final String destDir, final boolean uniqueName) {
        final ItemStack srcVol = volumeOf(level, computer, src);
        final ItemStack dstVol = volumeOf(level, computer, destDir);
        if (srcVol.isEmpty() || dstVol.isEmpty()) {
            return FileSavedPayload.NO_MEDIUM.text();
        }
        final String realSrc = within(src);
        final String realDstDir = within(destDir);
        if (DiskFilesystem.isFolder(srcVol, realSrc)) {
            return transferFolder(level, computer, src, destDir, uniqueName);
        }
        final StoredFile file = DiskFilesystem.stored(srcVol, realSrc).orElse(null);
        final String read = DiskFilesystem.read(srcVol, realSrc).orElse(null);
        if (file == null || read == null) {
            return FileTransferTexts.NOT_READ.text();
        }
        final String name = FsPaths.fileName(realSrc);
        final String destPath = uniqueName ? freeCopyPath(dstVol, realDstDir, name) : joined(realDstDir, name);
        if (destPath == null || !uniqueName && taken(dstVol, destPath)) {
            return FileTransferTexts.NAME_TAKEN.text();
        }
        final long free = destDir.startsWith("media:") ? mediaFreeWeight(dstVol) : computer.systemDiskFreeWeight();
        // The kind it is stored as goes with it: a built program's .exe is kept as its listing, not as what .exe names.
        final DiskFilesystem.WriteResult wrote = DiskFilesystem.write(dstVol, destPath, file.type(), read, free,
                kindOf(computer, destDir), level.getDayTime());
        if (wrote != DiskFilesystem.WriteResult.OK) {
            return whyNot(wrote);
        }
        saved(level, computer, destDir);
        return Text.EMPTY;
    }

    /* Why a write was refused, in the words a save that is refused uses. */
    private static Text whyNot(final DiskFilesystem.WriteResult result) {
        return switch (result) {
            case OK -> Text.EMPTY;
            case INVALID_PATH -> FileSavedPayload.INVALID_NAME.text();
            case DISK_FULL -> FileSavedPayload.NO_ROOM.text();
            case TOO_LARGE -> FileSavedPayload.TOO_LARGE.with(StoredFile.MOST_CHARS);
            case READ_ONLY -> FileSavedPayload.READ_ONLY.text();
        };
    }

    /*
     * A folder goes across with all it holds: made again in {@code destDir} (a numbered copy when its name is taken
     * there and {@code uniqueName} says so), then each file and each folder in it put into the new one the same way.
     * What fitted stays when a file does not go, but only a whole copy counts, so a move then leaves the folder where
     * it was. Returns why it did not go whole, empty when it did.
     */
    private static Text transferFolder(final ServerLevel level, final IOsHost computer, final String src,
                                       final String destDir, final boolean uniqueName) {
        final ItemStack srcVol = volumeOf(level, computer, src);
        final ItemStack dstVol = volumeOf(level, computer, destDir);
        final String realSrc = within(src);
        final String name = FsPaths.fileName(realSrc);
        final String destPath = uniqueName ? freeFolderPath(dstVol, within(destDir), name)
                : joined(within(destDir), name);
        if (destPath == null || !uniqueName && taken(dstVol, destPath)) {
            return FileTransferTexts.NAME_TAKEN.text();
        }
        final FilesystemKind dstKind = kindOf(computer, destDir);
        if (!DiskFilesystem.mkdir(dstVol, destPath, dstKind)) {
            return FileTransferTexts.NO_FOLDER.text();
        }
        final boolean whole = copyTree(level, computer, srcVol, realSrc, kindOf(computer, src), dstVol, destPath,
                dstKind, destDir.startsWith("media:"));
        saved(level, computer, destDir);
        return whole ? Text.EMPTY : FileTransferTexts.NOT_WHOLE.text();
    }

    /* Writes every file of the folder {@code from} into {@code to}, and every folder in it the same way. */
    private static boolean copyTree(final ServerLevel level, final IOsHost computer, final ItemStack srcVol,
                                    final String from, final FilesystemKind srcKind, final ItemStack dstVol,
                                    final String to, final FilesystemKind dstKind, final boolean dstMedia) {
        for (final DiskFilesystem.FileEntry file : DiskFilesystem.list(srcVol, from, srcKind)) {
            final Optional<String> content = DiskFilesystem.read(srcVol, file.path());
            if (file.readOnly() || content.isEmpty()) {
                continue; // a projection of what the machine holds has no bytes to carry
            }
            final long free = dstMedia ? mediaFreeWeight(dstVol) : computer.systemDiskFreeWeight();
            if (DiskFilesystem.write(dstVol, joined(to, file.path().substring(file.path().lastIndexOf('/') + 1)),
                    file.type(), content.get(), free, dstKind, level.getDayTime()) != DiskFilesystem.WriteResult.OK) {
                return false;
            }
        }
        for (final String dir : DiskFilesystem.listDirs(srcVol, from, srcKind)) {
            final String made = joined(to, dir.substring(dir.lastIndexOf('/') + 1));
            if (!DiskFilesystem.mkdir(dstVol, made, dstKind)
                    || !copyTree(level, computer, srcVol, dir, srcKind, dstVol, made, dstKind, dstMedia)) {
                return false;
            }
        }
        return true;
    }

    /* The first folder name free in {@code dir}: the name, then "name - Copy", then "name - Copy (2)" and on. */
    @Nullable
    private static String freeFolderPath(final ItemStack volume, final String dir, final String name) {
        String candidate = name;
        for (int n = 0; n < MAX_COPY_NAMES; n++) {
            final String path = joined(dir, candidate);
            if (!taken(volume, path)) {
                return path;
            }
            candidate = name + (n == 0 ? " - Copy" : " - Copy (" + (n + 1) + ")");
        }
        return null;
    }

    /**
     * The first path free in {@code dir}: the name itself, then "name - Copy.ext", then "name - Copy (2).ext" and on,
     * the way a desktop names a duplicate. Every candidate is tested before it is used, and null comes back when
     * none of them is free, so a copy never writes over a file.
     */
    @Nullable
    private static String freeCopyPath(final ItemStack volume, final String dir, final String name) {
        final int dot = name.lastIndexOf('.');
        final String stem = dot > 0 ? name.substring(0, dot) : name;
        final String suffix = dot > 0 ? name.substring(dot) : "";
        String candidate = name;
        for (int n = 0; n < MAX_COPY_NAMES; n++) {
            final String path = joined(dir, candidate);
            if (!taken(volume, path)) {
                return path;
            }
            candidate = stem + (n == 0 ? " - Copy" : " - Copy (" + (n + 1) + ")") + suffix;
        }
        return null;
    }

    /* Whether a file or a folder of that name is on the volume. */
    private static boolean taken(final ItemStack volume, final String path) {
        return DiskFilesystem.exists(volume, path) || DiskFilesystem.isFolder(volume, path);
    }

    /* The part of an explorer path that is a path on its own volume. */
    private static String within(final String path) {
        return path.startsWith("media:") ? mediaSubPath(path) : path;
    }

    /*
     * Whether {@code destDir} is the folder at {@code src} or one somewhere inside it. A folder copied there would
     * hold a copy of itself, and one moved there would be nowhere.
     */
    private static boolean intoItself(final String src, final String destDir) {
        if (src.startsWith(NET_ROOT) || destDir.startsWith(NET_ROOT)
                || !volumeKey(src).equals(volumeKey(destDir))) {
            return false;
        }
        final String realSrc = within(src);
        final String realDir = within(destDir);
        return realDir.equals(realSrc) || FsPaths.isUnder(realSrc, realDir);
    }

    /* Tells whoever asked for the copy or the move of {@code path} why it did not go, from the machine's corner. */
    private static void refuse(final ServerPlayer player, final IHostAddress host, final TextKey title,
                               final String path, final Text why) {
        if (!player.hasDisconnected()) {
            PacketDistributor.sendToPlayer(player,
                    new DesktopBalloonPayload(host, title.with(FsPaths.fileName(within(path))), why, ""));
        }
    }

    private static String joined(final String dir, final String name) {
        return dir.isEmpty() ? name : dir + "/" + name;
    }

    /**
     * Sanctioned {@code .dat}-onto-medium item transfer (the one manual {@code .dat} operation that is allowed).
     *
     * <p>A {@code .dat} is a read-only projection of an item kept in the computer's disks. Dragging it onto a
     * removable medium does not copy a file; it moves the stored item. The flow is conservative end to end so
     * an item is never lost or duplicated:
     * <ol>
     *   <li>Resolve {@code datPath} back to its {@link StorageKey} by re-projecting the system disk (the
     *       projection is deterministic, so the same path maps back to the same key).</li>
     *   <li>Extract the full stored quantity of that key from the computer's local storage.</li>
     *   <li>Insert as much as the medium's free capacity allows into its {@code MEDIA_DATA} snapshot; whatever
     *       does not fit is returned to the computer's storage.</li>
     * </ol>
     * The source {@code .dat} vanishes on its own once the key leaves the disk's volume, and the item then
     * shows up under the medium's projection, with no second item-movement path, no byte copy.
     */
    private static void handleMediumTransfer(final MediumTransferPayload payload, final ServerPlayer player,
                                             final ServerLevel level) {
        final var host = niHost(player, level, payload.hostPos(), payload.monitorPos());
        if (host == null
                || !(host instanceof IOsHost computer)) {
            return;
        }
        // The destination must be a DATA medium in a linked drive; anything else cannot hold a snapshot.
        final String mediaKey = payload.mediaVolumeKey();
        if (!mediaKey.startsWith("media:")) {
            return;
        }
        final ItemStack media = mediaStackFor(level, computer, mediaKey);
        if (media.isEmpty()
                || MediaItem.kind(media)
                        != MediaKind.DATA) {
            return;
        }
        // Resolve the .dat path back to the StorageKey it projects from the system disk.
        final StorageKey key = resolveDatKey(computer.systemDisk(), payload.datPath());
        if (key == null) {
            return;
        }
        if (transferDatToMedium(host, key, media) > 0L) {
            commitMedia(level, computer, mediaKey);
            computer.setChanged();
            sendNetworkInteractor(player, level, computer);
        }
    }

    private static void handleRenameVolume(final RenameVolumePayload payload, final ServerPlayer player,
                                           final ServerLevel level) {
        if (!(Hosts.at(level, payload.host()) instanceof IOsHost computer)) {
            return;
        }
        final String key = payload.volumeKey();
        final boolean media = key.startsWith("media:");
        final ItemStack vol;
        if (media) {
            vol = mediaStackFor(level, computer, key);
        } else if (key.startsWith("disk:")) {
            // Rename a specific installed disk by its slot (not just the system disk).
            int slot = -1;
            try {
                slot = Integer.parseInt(key.substring("disk:".length()));
            } catch (final NumberFormatException ignored) {
                // leaves slot = -1, which diskInSlot rejects
            }
            vol = computer.diskInSlot(slot);
        } else {
            vol = computer.systemDisk();
        }
        if (vol.isEmpty()) {
            return;
        }
        VolumeLabel.set(vol, payload.label());
        if (media) {
            commitMedia(level, computer, key);
        } else {
            computer.setChanged();
        }
    }

    /*
     * Clears what stands at {@code path} for a move the player chose to let replace it: a file, or, when what comes is
     * a folder too, a folder with all it holds. A folder never gives way to a file of its name. Returns whether
     * anything was cleared.
     */
    private static boolean makeWay(final ItemStack volume, final String path, final boolean forFolder,
                                   final FilesystemKind kind) {
        if (DiskFilesystem.isFolder(volume, path)) {
            return forFolder && DiskFilesystem.rmdir(volume, path, kind);
        }
        return DiskFilesystem.delete(volume, path);
    }

    /* Saves the volume a path lives on after its files changed: a medium in its drive, else the machine. */
    private static void saved(final ServerLevel level, final IOsHost computer, final String path) {
        if (path.startsWith("media:")) {
            commitMedia(level, computer, path);
        } else {
            computer.setChanged();
        }
    }
}
