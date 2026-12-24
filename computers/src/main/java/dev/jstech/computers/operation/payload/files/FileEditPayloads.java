/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.files;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.advancement.JscEvents;
import dev.jstech.computers.client.os.CodeFileReplies;
import dev.jstech.computers.machine.ComputerEvents;
import dev.jstech.computers.machine.DriveTable;
import dev.jstech.computers.machine.FileService;
import dev.jstech.computers.machine.MachineListing;
import dev.jstech.computers.os.ShellFamily;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.operation.payload.DeleteFilePayload;
import dev.jstech.computers.operation.payload.FileSavedPayload;
import dev.jstech.computers.operation.payload.MkdirPayload;
import dev.jstech.computers.operation.payload.RenameFilePayload;
import dev.jstech.computers.operation.payload.SaveFilePayload;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.os.fs.ProgramFilesProjection;
import dev.jstech.computers.os.fs.StoredFile;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.program.cli.SshTerminal;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.computers.host.Hosts;
import dev.jstech.core.text.Text;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import static dev.jstech.computers.operation.payload.files.FileAccess.NET_ROOT;
import static dev.jstech.computers.operation.payload.files.FileAccess.commitMedia;
import static dev.jstech.computers.operation.payload.files.FileAccess.kindOf;
import static dev.jstech.computers.operation.payload.files.FileAccess.mediaFreeWeight;
import static dev.jstech.computers.operation.payload.files.FileAccess.mediaSubPath;
import static dev.jstech.computers.operation.payload.files.FileAccess.netDos;
import static dev.jstech.computers.operation.payload.files.FileAccess.netShell;
import static dev.jstech.computers.operation.payload.files.FileAccess.volumeOf;

/**
 * The payloads that save, delete and rename files and create folders.
 */
public final class FileEditPayloads {

    private FileEditPayloads() {
    }

    /** Registers the payloads this class handles. */
    public static void register(final PayloadRegistrar registrar) {
        ComputerAccess.accept(registrar, SaveFilePayload.TYPE, SaveFilePayload.STREAM_CODEC,
                ComputerAccess.machine(SaveFilePayload::hostPos), FileEditPayloads::handleSaveFile,
                (player, refused) -> notSaved(player));
        registrar.playToClient(FileSavedPayload.TYPE, FileSavedPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread(FileEditPayloads::handleFileSaved));
        ComputerAccess.accept(registrar, DeleteFilePayload.TYPE, DeleteFilePayload.STREAM_CODEC,
                ComputerAccess.machine(DeleteFilePayload::hostPos), FileEditPayloads::handleDeleteFile);
        ComputerAccess.accept(registrar, RenameFilePayload.TYPE, RenameFilePayload.STREAM_CODEC,
                ComputerAccess.machine(RenameFilePayload::hostPos), FileEditPayloads::handleRenameFile);
        ComputerAccess.accept(registrar, MkdirPayload.TYPE, MkdirPayload.STREAM_CODEC,
                ComputerAccess.machine(MkdirPayload::hostPos), FileEditPayloads::handleMkdir);
        ComputerAccess.accept(registrar, SaveBuiltPayload.TYPE, SaveBuiltPayload.STREAM_CODEC,
                ComputerAccess.machine(SaveBuiltPayload::hostPos), FileEditPayloads::handleSaveBuilt,
                (player, refused) -> notSaved(player));
    }

    /**
     * Tells a player that what they sent to be saved or packed was not, there being no machine they are at. Saves are
     * answered in the order they were sent, so one left with no answer would take the next one's.
     */
    static void notSaved(final ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, new FileSavedPayload(false, FileSavedPayload.NO_COMPUTER.text()));
    }

    /*
     * A studio's build, written as the machine's own build writes one: its folders made, the program written as a
     * program's file, and the .config beside it.
     */
    private static void handleSaveBuilt(final SaveBuiltPayload payload, final ServerPlayer player,
                                        final ServerLevel level) {
        if (!(Hosts.at(level, payload.hostPos()) instanceof IComputerTerminalHost host)) {
            notSaved(player);
            return;
        }
        final ServerCliComputer shell = new ServerCliComputer(host, level);
        final boolean dos = shell.shellFamily() == ShellFamily.DOS;
        final String separator = dos ? "\\" : "/";
        final String[] parts = payload.path().replace('\\', '/').split("/");
        final StringBuilder folder = new StringBuilder();
        for (int i = 0; i < parts.length - 1; i++) {
            if (!parts[i].isEmpty()) {
                folder.append(separator).append(parts[i]);
                shell.makeDir(folder.toString());
            }
        }
        final String built = folder + separator + parts[parts.length - 1];
        final ICliComputer.FsResult written = shell.writeMade(built, payload.listing());
        if (written.ok()) {
            shell.writeMade(built + MachineListing.CONFIG, MachineListing.config(shell.platform(),
                    payload.builtFor(), Math.max(1, payload.heapMb())));
        }
        PacketDistributor.sendToPlayer(player, new FileSavedPayload(written.ok(),
                written.ok() ? FileSavedPayload.SAVED.with(payload.path()) : written.message()));
    }

    private static void handleSaveFile(final SaveFilePayload payload, final ServerPlayer player,
                                       final ServerLevel level) {
        PacketDistributor.sendToPlayer(player, Hosts.at(level, payload.hostPos()) instanceof IOsHost computer
                ? save(level, computer, player, payload.path(), payload.content())
                : new FileSavedPayload(false, FileSavedPayload.NO_COMPUTER.text()));
    }

    /**
     * Saves {@code content} as the file {@code path} for {@code player}, who is at {@code computer}, and gives back
     * what they are answered. A file of the machine an ssh session reaches ({@link SshFiles}) is written there, or
     * nowhere once the session is closed.
     */
    public static FileSavedPayload save(final ServerLevel level, final IOsHost computer, final ServerPlayer player,
                                        final String path, final String content) {
        if (!SshFiles.names(path)) {
            return write(level, computer, player, path, content);
        }
        final SshTerminal.Session session = SshFiles.sessionOf(computer, level, path);
        final String own = SshFiles.own(path);
        return session == null || !(session.terminal() instanceof IOsHost far)
                ? new FileSavedPayload(false, SshFiles.CLOSED.text())
                : session.run(() -> write(SshFiles.levelOf(far, level), far, player, own, content));
    }

    /* Writes {@code content} as the file {@code path} of {@code computer} itself; what its player is answered. */
    private static FileSavedPayload write(final ServerLevel level, final IOsHost computer, final ServerPlayer player,
                                          final String path, final String content) {
        if (LiveSessionFiles.names(path)) {
            // A file of a by-hand install: what is written is what the steps after it read.
            final Text refused = LiveSessionFiles.write(computer, path, content);
            return new FileSavedPayload(refused == null,
                    refused == null ? FileSavedPayload.SAVED.with(path) : refused);
        }
        if (path.startsWith(NET_ROOT)) {
            // Another machine's share: its own shell says whether the write may happen.
            final ServerCliComputer shell = netShell(level, computer);
            final ICliComputer.FsResult written = shell == null ? null : shell.writeFile(netDos(path), content);
            return new FileSavedPayload(written != null && written.ok(),
                    written == null ? FileSavedPayload.NO_SHELL.text()
                            : written.ok() ? FileSavedPayload.SAVED.with(path) : written.message());
        }
        final boolean media = path.startsWith("media:");
        final ItemStack vol = volumeOf(level, computer, path);
        final String real = media ? mediaSubPath(path) : path;
        final FilesystemKind kind = kindOf(computer, path);
        final FileType type = FileType.ofPath(real);
        if (vol.isEmpty() || kind == FilesystemKind.NONE) {
            return new FileSavedPayload(false,
                    (media ? FileSavedPayload.NO_MEDIUM : FileSavedPayload.NO_SYSTEM_DISK).text());
        }
        if (!type.userEditable() && !type.writtenByPrograms()) {
            return new FileSavedPayload(false, FileSavedPayload.TYPE_READ_ONLY.with(type.extension()));
        }
        final long oldWeight = DiskFilesystem.weightOf(vol, real);
        final long free = media ? mediaFreeWeight(vol) + oldWeight : computer.systemDiskFreeWeight() + oldWeight;
        return switch (DiskFilesystem.write(vol, real, type, content, free, kind, level.getDayTime())) {
            case OK -> {
                if (media) {
                    if (vol.is(ComputingModule.FLOPPY_DISK.get())) {
                        JscEvents.award(player, JscEvents.FLOPPY_SAVED);
                    }
                    commitMedia(level, computer, path);
                } else {
                    computer.setChanged();
                }
                ComputerEvents.file(computer, path, false);
                yield new FileSavedPayload(true,
                        FileSavedPayload.SAVED.with(shownPath(level, computer, path, vol, real)));
            }
            case INVALID_PATH -> new FileSavedPayload(false, FileSavedPayload.INVALID_NAME.text());
            case DISK_FULL -> new FileSavedPayload(false, FileSavedPayload.NO_ROOM.text());
            case TOO_LARGE -> new FileSavedPayload(false, FileSavedPayload.TOO_LARGE.with(StoredFile.MOST_CHARS));
            case READ_ONLY -> new FileSavedPayload(false, FileSavedPayload.READ_ONLY.text());
        };
    }

    private static void handleFileSaved(final FileSavedPayload payload, final Player player) {
        // Whoever asked for the save said so first; a result nobody is waiting for has no window left.
        CodeFileReplies.saved(payload.ok(), payload.message());
    }

    private static void handleDeleteFile(final DeleteFilePayload payload, final ServerPlayer player,
                                         final ServerLevel level) {
        if (!(Hosts.at(level, payload.hostPos()) instanceof IOsHost computer)) {
            return;
        }
        final String path = payload.path();
        if (path.startsWith(NET_ROOT)) {
            final ServerCliComputer shell = netShell(level, computer);
            if (shell != null && shell.deleteFile(netDos(path)).ok()) {
                computer.setChanged();
            }
            return;
        }
        final boolean media = path.startsWith("media:");
        final ItemStack vol = volumeOf(level, computer, path);
        if (vol.isEmpty()) {
            return;
        }
        final String real = media ? mediaSubPath(path) : path;
        if (real.isEmpty()) {
            // A volume's root, a whole medium among them, is not an entry that can be deleted.
            return;
        }
        final FilesystemKind kind = kindOf(computer, path);
        // Try removing a real file first; if the path is a folder, remove it recursively.
        final boolean stored = DiskFilesystem.delete(vol, real) || DiskFilesystem.rmdir(vol, real, kind);
        // A file the system or a program generates on the system disk goes too, after its warning on the client.
        final boolean generated = !media && ProgramFilesProjection.remove(computer, vol, real);
        if (stored || generated) {
            if (media) {
                commitMedia(level, computer, path);
            } else {
                computer.setChanged();
            }
            ComputerEvents.file(computer, path, true);
        }
    }

    private static void handleMkdir(final MkdirPayload payload, final ServerPlayer player, final ServerLevel level) {
        if (!(Hosts.at(level, payload.hostPos()) instanceof IOsHost computer)) {
            return;
        }
        final String path = payload.path();
        if (path.startsWith(NET_ROOT)) {
            final ServerCliComputer shell = netShell(level, computer);
            if (shell != null && shell.makeDir(netDos(path)).ok()) {
                computer.setChanged();
            }
            return;
        }
        final boolean media = path.startsWith("media:");
        final ItemStack vol = volumeOf(level, computer, path);
        if (vol.isEmpty()) {
            return;
        }
        final String real = media ? mediaSubPath(path) : path;
        final FilesystemKind kind = kindOf(computer, path);
        if (DiskFilesystem.mkdir(vol, real, kind)) {
            if (media) {
                commitMedia(level, computer, path);
            } else {
                computer.setChanged();
            }
        }
    }

    private static void handleRenameFile(final RenameFilePayload payload, final ServerPlayer player,
                                         final ServerLevel level) {
        if (!(Hosts.at(level, payload.hostPos()) instanceof IOsHost computer)) {
            return;
        }
        final String oldPath = payload.oldPath();
        final String newPath = payload.newPath();
        if (oldPath.startsWith(NET_ROOT)) {
            // Another machine's files keep the names their owner gave them.
            return;
        }
        final boolean media = oldPath.startsWith("media:");
        // A name is changed within its own place: a file on a medium keeps to that medium, a disk's file to the disk.
        if (media != newPath.startsWith("media:")) {
            return;
        }
        final ItemStack vol = volumeOf(level, computer, oldPath);
        if (vol.isEmpty()) {
            return;
        }
        final FilesystemKind kind = kindOf(computer, oldPath);
        // rename() re-keys a real file or directory in place (rejecting .dat projections).
        if (DiskFilesystem.rename(vol,
                media ? mediaSubPath(oldPath) : oldPath,
                media ? mediaSubPath(newPath) : newPath, kind)) {
            if (media) {
                commitMedia(level, computer, oldPath);
            } else {
                computer.setChanged();
            }
        }
    }

    /*
     * A saved file's path the way the machine's system writes it: C:\Users\... on a Frames, and a removable drive's
     * file at that drive's letter, E:\picture.pix, never at the drive's inner name.
     */
    private static String shownPath(final ServerLevel level, final IOsHost computer, final String path,
                                    final ItemStack volume, final String real) {
        if (path.startsWith("media:") && computer instanceof BlockEntity block) {
            final List<DriveTable.Drive> drives = DriveTable.of(block, level).all();
            // The very stack first, so of two media alike the one written to is named, not the first in the drives.
            for (final DriveTable.Drive drive : drives) {
                if (drive.disk() == volume) {
                    return FileService.shown(computer, drive.drive() + ":/" + real);
                }
            }
            for (final DriveTable.Drive drive : drives) {
                // A partition is handed out as a fresh view each time it is asked for: the same volume, another stack.
                if (ItemStack.isSameItemSameComponents(drive.disk(), volume)) {
                    return FileService.shown(computer, drive.drive() + ":/" + real);
                }
            }
        }
        return FileService.shown(computer, real);
    }
}
