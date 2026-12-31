/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable;

import dev.jstech.computers.audio.MusicPlayer;
import dev.jstech.computers.audio.SongFiles;
import dev.jstech.computers.audio.SongName;
import dev.jstech.computers.audio.SongSources;
import dev.jstech.computers.audio.SoundfoundryCovers;
import dev.jstech.computers.audio.SoundfoundryServers;
import dev.jstech.computers.audio.SoundfoundryShare;
import dev.jstech.computers.audio.catalog.CatalogAlbum;
import dev.jstech.computers.audio.catalog.CatalogTrack;
import dev.jstech.computers.audio.catalog.SoundfoundryCatalog;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.ServerServices;
import dev.jstech.computers.operation.payload.portable.PortableGalleryPayload;
import dev.jstech.computers.operation.payload.portable.PortableTunerPayload;
import dev.jstech.computers.operation.payload.portable.PortableTunerPayload.Named;
import dev.jstech.computers.operation.payload.portable.PortableTunerPayload.Now;
import dev.jstech.computers.operation.payload.portable.PortableTunerPayload.Song;
import dev.jstech.computers.os.fs.RecordingFile;
import dev.jstech.computers.program.SongRefs;
import dev.jstech.computers.program.SoundfoundryState;
import dev.jstech.core.audio.media.MediaId;
import dev.jstech.core.audio.media.MediaInfo;
import dev.jstech.core.audio.media.MediaSessions;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * One look at what Soundfoundry reaches from a portable and what the device keeps (computers/docs/design/sound.md):
 * the servers of its network and the one it listens to, their songs and those on the device, the computers it can be
 * heard out of, and what plays now. Each thing is read once, however many songs ask about it.
 */
final class TunerLook {

    private final ServerLevel level;
    private final UUID device;
    private final PortableState state;
    private final List<ServerServices.Host> hosts;
    @Nullable
    private final ServerServices.Host host;
    @Nullable
    private Map<String, Track> tracks;

    /* The most of a server's songs a device lists. */
    private static final int MOST_LISTED = 256;

    TunerLook(final ServerLevel level, final UUID device, final PortableState state) {
        this.level = level;
        this.device = device;
        this.state = state;
        final PortableLinks.Joined joined = PortableLinks.of(level, device);
        this.hosts = joined == null ? List.of() : SoundfoundryServers.of(level, joined.network());
        final ServerServices.Host picked = hostOf(state.tuner().queue().server());
        this.host = picked != null || hosts.isEmpty() ? picked : hosts.getFirst();
    }

    ServerLevel level() {
        return level;
    }

    UUID device() {
        return device;
    }

    PortableState state() {
        return state;
    }

    PortableTuner tuner() {
        return state.tuner();
    }

    List<ServerServices.Host> hosts() {
        return hosts;
    }

    /* The server listened to: the one picked, else the first the network lists; null with none in reach. */
    @Nullable
    ServerServices.Host host() {
        return host;
    }

    @Nullable
    ServerServices.Host hostOf(final String id) {
        for (final ServerServices.Host one : hosts) {
            if (one.id().equals(id)) {
                return one;
            }
        }
        return null;
    }

    /* The computer it is heard out of, or null for the device's own speaker or one no longer there. */
    @Nullable
    AbstractComputerBlockEntity machine() {
        final PortableGallery.Named named = tuner().output().isEmpty() ? null
                : PortableGallery.computerNamed(level, device, tuner().output());
        return named != null && named.computer() instanceof AbstractComputerBlockEntity machine
                && machine.isRunning() && machine.playsRecordings() ? machine : null;
    }

    @Nullable
    MusicPlayer away() {
        final AbstractComputerBlockEntity machine = machine();
        return machine == null ? null : machine.musicPlayer();
    }

    List<Named> outputs() {
        final List<Named> out = new ArrayList<>();
        for (final PortableGalleryPayload.Target target : PortableGallery.targets(level, device)) {
            final PortableGallery.Named named = PortableGallery.computerNamed(level, device, target.node());
            if (named != null && named.computer() instanceof AbstractComputerBlockEntity machine
                    && machine.isRunning() && machine.playsRecordings()) {
                out.add(new Named(target.node(), target.name()));
            }
        }
        return out;
    }

    /* The computers of the network whose music folder songs are copied from. */
    List<Named> folders() {
        final List<Named> out = new ArrayList<>();
        PortableGallery.targets(level, device).forEach(target -> out.add(new Named(target.node(), target.name())));
        return out;
    }

    /* What plays, wherever it is heard: a computer's song is found in the queue by its name. */
    Now playing(@Nullable final MusicPlayer away) {
        final SoundfoundryState queue = tuner().queue();
        if (away != null) {
            final AbstractComputerBlockEntity machine = machine();
            final SoundfoundryState theirs = machine.console().soundfoundry();
            final int at = theirs.current() < 0 || !(away.playing(level) || away.paused(level)) ? -1
                    : queue.songs().indexOf(theirs.song(theirs.current()));
            return new Now(at, away.playing(level), away.position(level), theirs.shuffle(), theirs.repeat());
        }
        final String key = PortableMusic.keyOf(device);
        final boolean mine = PortableSoundfoundry.on(level, device);
        return new Now(mine ? queue.current() : -1, mine && !MediaSessions.paused(level, key),
                mine ? MediaSessions.position(level, key) : 0L, queue.shuffle(), queue.repeat());
    }

    /* Every song it can play, by what it is named by: the server's, then those the device keeps. */
    Iterable<Track> all() {
        return tracks().values();
    }

    @Nullable
    Track track(final String ref) {
        return tracks().get(ref);
    }

    List<Track> listOf(final int from) {
        final List<Track> out = new ArrayList<>();
        for (final Track track : all()) {
            if (switch (from) {
                case PortableSoundfoundry.FROM_LIKED -> tuner().liked().contains(track.ref());
                case PortableSoundfoundry.FROM_PHONE -> track.ref().startsWith(PortableTuner.KEPT);
                default -> PortableTuner.streamed(track.ref());
            }) {
                out.add(track);
            }
        }
        return out;
    }

    Song shown(final Track track) {
        return new Song(track.ref(), track.title(), track.artist(), track.info().millis(), track.cover(),
                tuner().liked().contains(track.ref()), keeps(track.media()));
    }

    /* Whether the device keeps the same recording, which then plays from it whatever it is named by. */
    boolean keeps(final MediaId media) {
        for (final PortableSongs.Song song : state.songs().songs()) {
            final RecordingFile file = song.file();
            if (file != null && file.media().equals(media)) {
                return true;
            }
        }
        return false;
    }

    private Map<String, Track> tracks() {
        if (tracks == null) {
            tracks = new LinkedHashMap<>();
            if (host != null) {
                catalogue();
                library(host);
            }
            kept();
        }
        return tracks;
    }

    private void catalogue() {
        if (!SoundfoundryShare.storeOpen()) {
            return;
        }
        for (final CatalogAlbum album : SoundfoundryCatalog.current().albums()) {
            for (final CatalogTrack track : album.tracks()) {
                add(new Track(SongRefs.catalog(album.id(), track.file()), track.media(), track.info(),
                        track.title(), track.artist().isEmpty() ? album.artist() : track.artist(),
                        SoundfoundryCovers.catalogKey(album.id(), track.media())));
            }
        }
    }

    private void library(final ServerServices.Host from) {
        for (final String path : SoundfoundryServers.library(level, from)) {
            final RecordingFile song = tracks.size() >= MOST_LISTED ? null
                    : SoundfoundryServers.song(level, from, path);
            if (song != null) {
                final SongName name = SongSources.nameOf(song, path);
                add(new Track(SongRefs.network(path), song.media(), song.info(), name.title(), name.artist(),
                        SoundfoundryCovers.mediaKey(song.media())));
            }
        }
    }

    private void kept() {
        for (final PortableSongs.Song song : state.songs().songs()) {
            final RecordingFile file = song.file();
            if (file != null) {
                final String title = file.info().tags().title();
                tracks.put(PortableTuner.kept(file.media()), new Track(PortableTuner.kept(file.media()),
                        file.media(), file.info(), title.isEmpty() ? SongFiles.nameOf(song.fileName()) : title,
                        file.info().tags().artist(), SoundfoundryCovers.mediaKey(file.media())));
            }
        }
    }

    private void add(final Track track) {
        if (tracks.size() < MOST_LISTED && track.ref().length() <= PortableTunerPayload.MOST_REF) {
            tracks.put(track.ref(), track);
        }
    }

    /** A song as it is played: what it is named by, the recording, what it is, and what its cover is asked for by. */
    record Track(String ref, MediaId media, MediaInfo info, String title, String artist, String cover) {
    }
}
