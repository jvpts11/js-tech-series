/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable;

import dev.jstech.computers.audio.SongFiles;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.os.fs.FsPaths;
import dev.jstech.computers.os.fs.RecordingFile;
import dev.jstech.computers.portable.app.AppPackage;
import dev.jstech.computers.portable.app.OwnApps;
import dev.jstech.core.audio.media.MediaStore;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/**
 * A computer's file handed to a telephone from its Your phone (computers/docs/design/operating-systems.md): a song
 * joins its music, a picture or a video its gallery, an app's package its files, and a text becomes a note.
 */
@TextHolder
public final class PortableHandover {

    /* The file. */
    static final TextKey SENT = TextKey.of("jsc.portable.handover.sent", "%s is on the phone");
    static final TextKey ON_ITS_WAY = TextKey.of("jsc.portable.handover.on_its_way", "%s is on its way to the phone");
    static final TextKey HAS_IT = TextKey.of("jsc.portable.handover.has_it", "%s is on the phone already");
    static final TextKey NO_ROOM = TextKey.of("jsc.portable.handover.no_room", "The phone has no room for %s");
    static final TextKey NOT_ITS_KIND = TextKey.of("jsc.portable.handover.not_its_kind",
            "The phone opens no file such as %s");
    static final TextKey GONE = TextKey.of("jsc.portable.handover.gone", "%s could not be read");
    /** The phone is locked and nothing reaches it, nor leaves it. */
    public static final TextKey LOCKED = TextKey.of("jsc.portable.handover.locked", "Unlock the phone first");

    private PortableHandover() {
    }

    /** Hands the file at {@code path} of {@code computer} to the device {@code device}; says what came of it. */
    public static Text give(final ServerPlayer player, final ServerLevel level, final IOsHost computer,
                            final UUID device, final PortableState state, final String path) {
        final String name = FsPaths.fileName(path);
        final String content = SongFiles.content(level, computer, path).orElse(null);
        if (content == null) {
            return GONE.with(name);
        }
        final FileType type = FileType.ofPath(path);
        final RecordingFile recording = RecordingFile.read(content);
        if (recording != null) {
            return switch (type) {
                case PNG, MP4 -> picture(player, level, device, state, name, recording);
                default -> song(level, device, state, path, recording);
            };
        }
        if (type == FileType.APK) {
            return app(level, device, state, name, content);
        }
        if (type != FileType.TXT && type != FileType.CSV && type != FileType.IQL) {
            return NOT_ITS_KIND.with(name);
        }
        final int kept = PortableDevices.get(level.getServer()).saveNote(device, -1, name, content,
                PortableClock.day(level.getDayTime()));
        return (kept < 0 ? NO_ROOM : SENT).with(name);
    }

    private static Text song(final ServerLevel level, final UUID device, final PortableState state,
                             final String path, final RecordingFile file) {
        final String name = FsPaths.fileName(path);
        if (state.songs().holds(file)) {
            return HAS_IT.with(name);
        }
        if (!PortableDevices.get(level.getServer()).addSong(device, SongFiles.nameOf(path), file)) {
            return NO_ROOM.with(name);
        }
        MediaStore.current().ifPresent(store -> store.used(file.media()));
        return SENT.with(name);
    }

    /* Its small copy is made off the game's thread: the gallery shows it a moment later. */
    private static Text picture(final ServerPlayer player, final ServerLevel level, final UUID device,
                                final PortableState state, final String name, final RecordingFile file) {
        if (state.pictures().stream().anyMatch(kept -> kept.media().equals(file.media()))) {
            return HAS_IT.with(name);
        }
        if (state.pictures().size() >= PortableState.MOST_PICTURES
                || PortableStorage.pictureWeight(state.model(), file.bytes()) > state.free()) {
            return NO_ROOM.with(name);
        }
        PortableCamera.bring(player, level, device, file.media(), FileType.ofPath(name) == FileType.MP4);
        return ON_ITS_WAY.with(name);
    }

    private static Text app(final ServerLevel level, final UUID device, final PortableState state, final String name,
                            final String content) {
        final boolean fits = content.length() <= AppPackage.MOST_CHARS
                && state.free() >= OwnApps.weightOf(state.model(), content.length());
        return (fits && PortableDevices.get(level.getServer()).own(device, own -> own.download(name, content), true)
                ? SENT : NO_ROOM).with(name);
    }
}
