/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable;

import dev.jstech.computers.audio.ComputingSounds;
import dev.jstech.computers.audio.MusicPlayer;
import dev.jstech.computers.audio.SongFiles;
import dev.jstech.computers.audio.SoundfoundryCovers;
import dev.jstech.computers.audio.SoundfoundryServers;
import dev.jstech.computers.audio.SoundfoundryTexts;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.ServerServices;
import dev.jstech.computers.operation.payload.SoundfoundryCoverPayload;
import dev.jstech.computers.operation.payload.portable.PortableTunerPayload;
import dev.jstech.computers.operation.payload.portable.PortableTunerPayload.Named;
import dev.jstech.computers.operation.payload.portable.PortableTunerPayload.Now;
import dev.jstech.computers.operation.payload.portable.PortableTunerPayload.Song;
import dev.jstech.computers.os.fs.RecordingFile;
import dev.jstech.computers.portable.TunerLook.Track;
import dev.jstech.computers.program.SongRefs;
import dev.jstech.computers.program.SoundfoundryState;
import dev.jstech.core.audio.media.MediaSessions;
import dev.jstech.core.audio.media.MediaStore;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.random.RandomGenerator;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * Soundfoundry on a portable (computers/docs/design/sound.md): the songs of the Soundfoundry Server its network runs,
 * the catalogue's and the library's, streamed to it as to a computer while it is in reach of the network, and those
 * kept on it, which play anywhere; queued, liked, kept and let go. It is heard where its carrier stands, or out of a
 * computer of the network with speakers, which it then runs from afar.
 */
@TextHolder
public final class PortableSoundfoundry {

    static final TextKey NO_SERVER = TextKey.of("jsc.portable.tuner.no_server",
            "No Soundfoundry Server in reach");
    static final TextKey ONLY_HERE = TextKey.of("jsc.portable.tuner.only_here",
            "This song is only on the phone");
    static final TextKey KEPT = TextKey.of("jsc.portable.tuner.kept", "%s is on the phone now");
    static final TextKey NO_ROOM = TextKey.of("jsc.portable.tuner.no_room", "No room on the phone for %s");
    static final TextKey GONE = TextKey.of("jsc.portable.tuner.gone", "That computer is not in reach any more");
    static final TextKey LIKES_FULL = TextKey.of("jsc.portable.tuner.likes_full",
            "A device remembers at most %s liked songs");

    /** The lists a song is played from, which are queued with it. */
    public static final int FROM_LIBRARY = 0;
    public static final int FROM_LIKED = 1;
    public static final int FROM_PHONE = 2;

    /* The server each device streams from now, by its id; and why its music last stopped by itself. */
    private static final Map<UUID, String> STREAMS = new HashMap<>();
    private static final Map<UUID, Text> TROUBLES = new HashMap<>();
    /* The devices playing out of Soundfoundry rather than their family's own player. */
    private static final Set<UUID> TUNED = new HashSet<>();
    /* How far into a song "previous" goes back to its start rather than to the song before, in milliseconds. */
    private static final long RESTART_AFTER = 3_000L;
    private static final RandomGenerator SHUFFLING = new Random();

    private PortableSoundfoundry() {
    }

    /** Whether what {@code device} plays now, or has paused, is Soundfoundry's, out of its own speaker. */
    public static boolean on(final ServerLevel level, final UUID device) {
        return TUNED.contains(device) && MediaSessions.has(level, PortableMusic.keyOf(device));
    }

    /** What Soundfoundry plays on {@code device} now, or null when it plays nothing there. */
    @Nullable
    static Song now(final ServerLevel level, final UUID device, final PortableState state) {
        if (!on(level, device)) {
            return null;
        }
        final SoundfoundryState queue = state.tuner().queue();
        final TunerLook look = new TunerLook(level, device, state);
        final Track track = queue.current() < 0 ? null : look.track(queue.song(queue.current()));
        return track == null ? null : look.shown(track);
    }

    /** What {@code player} did in Soundfoundry on {@code device}: {@code named} a song, a server, a computer. */
    static void act(final ServerPlayer player, final ServerLevel level, final UUID device,
                    final PortableState state, final TunerAction action, final String named, final long amount) {
        if (action == TunerAction.COVER) {
            cover(player, level.getServer(), named);
            return;
        }
        final PortableTuner tuner = state.tuner();
        final TunerLook look = new TunerLook(level, device, state);
        final MusicPlayer away = look.away();
        Text note = Text.EMPTY;
        switch (action) {
            case LOOK, COVER -> {
            }
            case PLAY -> note = play(player, look, away, named, (int) Math.max(0, Math.min(FROM_PHONE, amount)));
            case GO -> note = go(player, look, away, (int) Math.max(-1, Math.min(Integer.MAX_VALUE, amount)));
            case PAUSE -> note = pause(player, look, away);
            case NEXT -> note = step(player, look, away, true);
            case PREVIOUS -> note = step(player, look, away, false);
            case SEEK -> {
                if (away != null) {
                    away.seek(level, Math.max(0L, amount));
                } else if (on(level, device)) {
                    note = start(player, look, tuner.queue().current(), Math.max(0L, amount));
                }
            }
            case SHUFFLE -> {
                tuner.queue().setShuffle(!tuner.queue().shuffle());
                alike(look, tuner);
            }
            case REPEAT -> {
                tuner.queue().setRepeat(!tuner.queue().repeat());
                alike(look, tuner);
            }
            case LIKE -> note = tuner.like(named) ? Text.EMPTY : LIKES_FULL.with(PortableTuner.MOST_LIKED);
            case KEEP -> note = keep(look, named);
            case FORGET -> forget(look, named);
            case COPY -> note = PortableMusic.copy(level, device, state, named);
            case SERVER -> tuner.queue().setServer(named);
            case OUTPUT -> note = output(player, look, away, named);
        }
        PortableDevices.get(level.getServer()).setDirty();
        // Looked at again: the songs on the device, the server and the computer it is heard out of may be others now.
        view(player, action == TunerAction.LOOK ? look : new TunerLook(level, device, state), note);
    }

    /**
     * Once in a while as its carrier has it: a song streamed to {@code device} goes on only while its server still
     * streams to it, which takes the network in reach and the server's memory; else it stops, and the app says why.
     */
    static void listening(final ServerLevel level, final UUID device, final PortableState state) {
        final String key = PortableMusic.keyOf(device);
        final String server = STREAMS.get(device);
        if (server == null || !MediaSessions.has(level, key) || MediaSessions.paused(level, key)) {
            return;
        }
        final ServerServices.Host host = new TunerLook(level, device, state).hostOf(server);
        final Text why = host == null ? NO_SERVER.text()
                : SoundfoundryServers.listen(level, host, listener(device)) ? Text.EMPTY
                : SoundfoundryTexts.SERVER_FULL.with(host.hostname());
        if (!why.isEmpty()) {
            PortableMusic.stop(level, device);
            TROUBLES.put(device, why);
        }
    }

    /**
     * {@code player} carried {@code device} into {@code level}: the song it was on goes on there from {@code from}
     * milliseconds, or the app says why it does not, as one streamed from a server out of reach.
     */
    static void goOn(final ServerPlayer player, final ServerLevel level, final UUID device,
                     final PortableState state, final long from) {
        final Text why = start(player, new TunerLook(level, device, state), state.tuner().queue().current(), from);
        if (!why.isEmpty()) {
            TROUBLES.put(device, why);
        }
    }

    /** Whatever {@code device} played is over, or something else plays on it: its server lets its stream go. */
    static void left(final ServerLevel level, final UUID device) {
        TUNED.remove(device);
        final String server = STREAMS.remove(device);
        final PortableState state = server == null ? null : PortableDevices.get(level.getServer()).find(device);
        final ServerServices.Host host = state == null ? null : new TunerLook(level, device, state).hostOf(server);
        if (host != null) {
            SoundfoundryServers.leave(host, listener(device));
        }
    }

    /* Plays the song named, everything of the list it was picked from queued with it. */
    private static Text play(final ServerPlayer player, final TunerLook look, @Nullable final MusicPlayer away,
                             final String ref, final int from) {
        final List<String> refs = new ArrayList<>();
        for (final Track track : look.listOf(from)) {
            // A computer plays only what it reaches itself.
            if (away == null || PortableTuner.streamed(track.ref())) {
                refs.add(track.ref());
            }
        }
        final int at = refs.indexOf(ref);
        if (at < 0) {
            return away == null ? SoundfoundryTexts.MISSING.with(SongFiles.nameOf(SongRefs.pathOf(ref)))
                    : ONLY_HERE.text();
        }
        look.tuner().queue().replace(refs, at);
        if (away == null) {
            return start(player, look, at, 0L);
        }
        away.stop(look.level());
        final SoundfoundryState theirs = look.machine().console().soundfoundry();
        theirs.setServer(look.tuner().queue().server());
        theirs.replace(refs, at);
        alike(look, look.tuner());
        away.play(look.level(), at);
        look.machine().setChanged();
        return away.trouble();
    }

    /* Plays the song at {@code place} of the queue, which stays as it is. */
    private static Text go(final ServerPlayer player, final TunerLook look, @Nullable final MusicPlayer away,
                           final int place) {
        final SoundfoundryState queue = look.tuner().queue();
        if (place < 0 || place >= queue.size()) {
            return Text.EMPTY;
        }
        if (away == null) {
            return start(player, look, place, 0L);
        }
        away.play(look.level(), look.machine().console().soundfoundry().songs().indexOf(queue.song(place)));
        return away.trouble();
    }

    private static Text pause(final ServerPlayer player, final TunerLook look, @Nullable final MusicPlayer away) {
        final ServerLevel level = look.level();
        if (away != null) {
            if (away.playing(level) || away.paused(level)) {
                away.pause(level);
            } else {
                away.play(level, -1);
            }
            return away.trouble();
        }
        final String key = PortableMusic.keyOf(look.device());
        if (!on(level, look.device())) {
            return start(player, look, Math.max(0, look.tuner().queue().current()), 0L);
        }
        if (!MediaSessions.paused(level, key)) {
            MediaSessions.pause(level, key);
            return Text.EMPTY;
        }
        // Its server forgot it while it was paused: it is asked again, and the song goes on from where it was.
        return start(player, look, look.tuner().queue().current(), Math.max(0L, MediaSessions.position(level, key)));
    }

    private static Text step(final ServerPlayer player, final TunerLook look, @Nullable final MusicPlayer away,
                             final boolean ahead) {
        final ServerLevel level = look.level();
        if (away != null) {
            if (ahead) {
                away.next(level);
            } else {
                away.previous(level);
            }
            return away.trouble();
        }
        final SoundfoundryState queue = look.tuner().queue();
        final boolean began = MediaSessions.position(level, PortableMusic.keyOf(look.device())) > RESTART_AFTER;
        return start(player, look, ahead ? queue.next(true, SHUFFLING) : began ? queue.current()
                : queue.previous(SHUFFLING), 0L);
    }

    /* Moves the music to the computer of node {@code node}, or back to the device, from where it had got to. */
    private static Text output(final ServerPlayer player, final TunerLook look, @Nullable final MusicPlayer away,
                               final String node) {
        final ServerLevel level = look.level();
        final PortableTuner tuner = look.tuner();
        if (node.equals(tuner.output())) {
            return Text.EMPTY;
        }
        final Now was = look.playing(away);
        if (away != null) {
            away.stop(level);
        } else if (on(level, look.device())) {
            PortableMusic.stop(level, look.device());
        }
        tuner.output(node);
        final MusicPlayer to = look.away();
        if (to == null && !node.isEmpty()) {
            tuner.output("");
            return GONE.text();
        }
        if (was.at() < 0) {
            return Text.EMPTY;
        }
        if (to == null) {
            final Text why = start(player, look, was.at(), was.position());
            if (!was.playing() && why.isEmpty()) {
                MediaSessions.pause(level, PortableMusic.keyOf(look.device()));
            }
            return why;
        }
        final Text why = play(player, look, to, tuner.queue().song(was.at()), FROM_LIBRARY);
        if (why.isEmpty()) {
            to.seek(level, was.position());
        }
        return why;
    }

    /* The computer it is heard out of plays its queue in the same order as the device would. */
    private static void alike(final TunerLook look, final PortableTuner tuner) {
        final AbstractComputerBlockEntity machine = look.machine();
        if (machine != null) {
            machine.console().soundfoundry().setShuffle(tuner.queue().shuffle());
            machine.console().soundfoundry().setRepeat(tuner.queue().repeat());
            machine.setChanged();
        }
    }

    /* Keeps the song named on the device, as many as it has room for. */
    private static Text keep(final TunerLook look, final String ref) {
        final Track track = look.track(ref);
        if (track == null) {
            return NO_SERVER.text();
        }
        final RecordingFile file = new RecordingFile(track.media(), track.info());
        if (look.state().songs().holds(file)) {
            return Text.EMPTY;
        }
        final boolean kept = PortableDevices.get(look.level().getServer()).addSong(look.device(), track.title(), file);
        if (kept) {
            MediaStore.current().ifPresent(store -> store.used(track.media()));
        }
        return (kept ? KEPT : NO_ROOM).with(track.title());
    }

    private static void forget(final TunerLook look, final String ref) {
        final Track track = look.track(ref);
        final List<PortableSongs.Song> songs = look.state().songs().songs();
        for (int n = 0; track != null && n < songs.size(); n++) {
            final RecordingFile file = songs.get(n).file();
            if (file != null && file.media().equals(track.media())) {
                PortableMusic.delete(look.level(), look.device(), look.state(), n);
                return;
            }
        }
    }

    /* The song queued at {@code index}, from {@code from} milliseconds, out of the device's own speaker. */
    private static Text start(final ServerPlayer player, final TunerLook look, final int index, final long from) {
        final ServerLevel level = look.level();
        final UUID device = look.device();
        final SoundfoundryState queue = look.tuner().queue();
        if (index < 0 || index >= queue.size()) {
            PortableMusic.stop(level, device);
            return Text.EMPTY;
        }
        final Track track = look.track(queue.song(index));
        left(level, device);
        if (track == null || MediaStore.current().map(store -> !store.has(track.media())).orElse(true)) {
            PortableMusic.stop(level, device);
            return track == null ? NO_SERVER.text() : SoundfoundryTexts.NOT_KEPT.with(track.title());
        }
        if (!look.keeps(track.media())) {
            final ServerServices.Host host = look.host();
            final Text why = host == null ? NO_SERVER.text()
                    : SoundfoundryServers.listen(level, host, listener(device)) ? Text.EMPTY
                    : SoundfoundryTexts.SERVER_FULL.with(host.hostname());
            if (!why.isEmpty()) {
                PortableMusic.stop(level, device);
                return why;
            }
            STREAMS.put(device, host.id());
        }
        queue.select(index);
        TUNED.add(device);
        TROUBLES.remove(device);
        MediaSessions.play(level, PortableMusic.keyOf(device), ComputingSounds.MUSIC, track.media(),
                PortableMusic.places(player), PortableMusic.VOLUME, from, () -> ended(level, device));
        PortableMusic.remember(device, player, level);
        return Text.EMPTY;
    }

    /* A song played to its end: the next, as the queue's order and repeat say, for the device's carrier. */
    private static void ended(final ServerLevel level, final UUID device) {
        final PortableState state = PortableDevices.get(level.getServer()).find(device);
        final UUID carrier = state == null ? null : state.carrier();
        final ServerPlayer player = carrier == null ? null : level.getServer().getPlayerList().getPlayer(carrier);
        if (player == null) {
            left(level, device);
            return;
        }
        final SoundfoundryState queue = state.tuner().queue();
        final Text why = start(player, new TunerLook(level, device, state), queue.next(queue.repeat(), SHUFFLING), 0L);
        if (!why.isEmpty()) {
            TROUBLES.put(device, why);
        }
    }

    private static void view(final ServerPlayer player, final TunerLook look, final Text said) {
        final PortableTuner tuner = look.tuner();
        final Map<String, Integer> places = new HashMap<>();
        final List<Song> songs = new ArrayList<>();
        for (final Track track : look.all()) {
            places.put(track.ref(), songs.size());
            songs.add(look.shown(track));
        }
        final List<Integer> queue = new ArrayList<>();
        for (final String ref : tuner.queue().songs()) {
            queue.add(places.getOrDefault(ref, -1));
        }
        final List<Named> servers = new ArrayList<>();
        look.hosts().forEach(host -> servers.add(new Named(host.id(), host.hostname())));
        final ServerServices.Host host = look.host();
        final Text trouble = TROUBLES.remove(look.device());
        PacketDistributor.sendToPlayer(player, new PortableTunerPayload(look.device(), servers,
                host == null ? "" : host.id(), songs, queue, look.playing(look.away()), look.outputs(),
                look.machine() == null ? "" : tuner.output(), look.folders(),
                !said.isEmpty() || trouble == null ? said : trouble));
    }

    private static void cover(final ServerPlayer player, final MinecraftServer server, final String key) {
        SoundfoundryCovers.coverLater(key).thenAcceptAsync(image -> {
            if (!player.hasDisconnected()) {
                PacketDistributor.sendToPlayer(player, new SoundfoundryCoverPayload(key, image));
            }
        }, server);
    }

    /* What a device goes by among a server's listeners, where a computer goes by where it stands. */
    private static long listener(final UUID device) {
        return device.getMostSignificantBits() ^ device.getLeastSignificantBits();
    }
}
