/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable;

import dev.jstech.computers.operation.payload.files.FileAccess;
import dev.jstech.computers.operation.payload.portable.PortableNotesPayload;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.os.fs.FsPaths;
import dev.jstech.computers.os.fs.SystemLayout;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The notes app of every portable (computers/docs/design/wireless.md): notes written on the device and kept on it,
 * its clipboard, and a note shared to a computer of its network as a text file in its documents.
 */
@TextHolder
public final class PortableNotes {

    static final TextKey SAVED = TextKey.of("jsc.portable.notes.saved", "Saved");
    static final TextKey FULL = TextKey.of("jsc.portable.notes.full",
            "This device holds %s notes, its most: delete one first");
    static final TextKey SHARED = TextKey.of("jsc.portable.notes.shared", "%s sent to %s");
    static final TextKey COPIED = TextKey.of("jsc.portable.notes.copied", "Copied");

    private PortableNotes() {
    }

    /** Tells the player what the notes app shows, with what the last thing done came to. */
    public static void view(final ServerPlayer player, final ServerLevel level, final UUID device,
                            final PortableState state, final Text note) {
        view(player, level, device, state, note, PortableNotesPayload.Fresh.NONE);
    }

    /**
     * Writes the note numbered {@code number}, or a new one for a number below zero, and says how; the player's game is
     * told which number a new one was given, so that the rest of it goes to the same note.
     */
    public static void save(final ServerPlayer player, final ServerLevel level, final UUID device,
                            final PortableState state, final int number, final String title, final String text) {
        final int kept = PortableDevices.get(level.getServer()).saveNote(device, number, title, text,
                PortableClock.day(level.getDayTime()));
        if (kept >= 0) {
            PortableDevices.get(level.getServer()).openNote(device, kept, level.getGameTime());
        }
        view(player, level, device, state, kept < 0 ? FULL.with(PortableNotebook.MOST_NOTES) : SAVED.text(),
                number < 0 ? new PortableNotesPayload.Fresh(number, kept) : PortableNotesPayload.Fresh.NONE);
    }

    /** Copies {@code text} to the device's clipboard. */
    public static void copy(final ServerPlayer player, final ServerLevel level, final UUID device,
                            final PortableState state, final String text) {
        PortableDevices.get(level.getServer()).copy(device, text, level.getGameTime());
        view(player, level, device, state, COPIED.text());
    }

    /** Writes the note numbered {@code number} on the computer of node {@code node}, in its documents, as text. */
    public static void share(final ServerPlayer player, final ServerLevel level, final UUID device,
                             final PortableState state, final int number, final String node) {
        final PortableNotebook.Note note = state.notebook().note(number);
        final PortableGallery.Named to = PortableGallery.computerNamed(level, device, node);
        if (note == null || to == null) {
            view(player, level, device, state, PortableGallery.GONE.text());
            return;
        }
        view(player, level, device, state, write(level, to.computer(), to.name(), note));
    }

    private static void view(final ServerPlayer player, final ServerLevel level, final UUID device,
                             final PortableState state, final Text note, final PortableNotesPayload.Fresh fresh) {
        final List<PortableNotesPayload.Note> notes = new ArrayList<>();
        for (final PortableNotebook.Note one : state.notebook().notes()) {
            notes.add(PortableNotesPayload.Note.of(one));
        }
        PacketDistributor.sendToPlayer(player, new PortableNotesPayload(device, notes, state.notebook().clipboard(),
                PortableGallery.targets(level, device), note, fresh));
    }

    /* The note written as a text file in the documents of {@code computer}; says how. */
    private static Text write(final ServerLevel level, final IOsHost computer, final String computerName,
                              final PortableNotebook.Note note) {
        final ItemStack disk = computer.systemDisk();
        final FilesystemKind kind = FileAccess.filesystemKindOf(computer);
        if (disk.isEmpty() || kind != FilesystemKind.HIERARCHICAL) {
            return PortableGallery.NO_DISK.with(computerName);
        }
        final OsDef os = computer.installedOs();
        final String dir = SystemLayout.documentsDirFor(os, os == null ? null : OsRegistry.kernelOf(os));
        final String name = fileStem(note.title());
        if (!DiskFilesystem.mkdirs(disk, dir, kind)) {
            return PortableGallery.NOT_SENT.with(name, computerName);
        }
        final String content = note.title() + "\n\n" + note.text();
        final String path = DiskFilesystem.uniquePath(disk, FsPaths.join(dir, name), "." + FileType.TXT.extension(),
                content);
        final DiskFilesystem.WriteResult result = DiskFilesystem.write(disk, path, FileType.TXT, content,
                computer.systemDiskFreeWeight() + DiskFilesystem.weightOf(disk, path), kind, level.getDayTime());
        computer.setChanged();
        if (result == DiskFilesystem.WriteResult.OK) {
            return SHARED.with(FsPaths.fileName(path), computerName);
        }
        return result == DiskFilesystem.WriteResult.DISK_FULL ? PortableGallery.DISK_FULL.with(computerName)
                : PortableGallery.NOT_SENT.with(name, computerName);
    }

    /* A file's name made of a note's title: its letters, digits and spaces, or "Note" for none. */
    private static String fileStem(final String title) {
        final String kept = title.replaceAll("[^A-Za-z0-9 _-]", "").strip();
        final String stem = kept.isEmpty() ? "Note" : kept;
        return stem.length() <= 40 ? stem : stem.substring(0, 40).strip();
    }
}
