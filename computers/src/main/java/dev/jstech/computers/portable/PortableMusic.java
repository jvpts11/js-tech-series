/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.audio.ComputingSounds;
import dev.jstech.computers.audio.SongFiles;
import dev.jstech.computers.audio.SongName;
import dev.jstech.computers.audio.SongSources;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload.Action;
import dev.jstech.computers.operation.payload.portable.PortableMusicPayload;
import dev.jstech.computers.operation.payload.portable.PortableTunerPayload;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.fs.RecordingFile;
import dev.jstech.computers.os.fs.SystemLayout;
import dev.jstech.core.audio.FrequencyResponse;
import dev.jstech.core.audio.StereoSide;
import dev.jstech.core.audio.media.MediaPlace;
import dev.jstech.core.audio.media.MediaSessions;
import dev.jstech.core.audio.media.MediaStore;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.CountText;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * The music player of every portable (computers/docs/design/wireless.md): qTunes on qOS, Soundfoundry on Droidix, the
 * Media Player on Frames Pocket. It plays the songs copied onto the device from a computer's music folder, out of the
 * device's own speaker where its carrier stands, and stops when the device is put away from its carrier.
 */
@TextHolder
public final class PortableMusic {

    static final CountText FETCHED = new CountText(TextKey.of("jsc.portable.music.fetched.one",
            "%s song copied from %s"), TextKey.of("jsc.portable.music.fetched.many", "%s songs copied from %s"));
    static final TextKey NONE_NEW = TextKey.of("jsc.portable.music.none_new", "No new songs on %s");
    static final CountText NO_ROOM = new CountText(TextKey.of("jsc.portable.music.no_room.one",
            "%s song copied from %s; the rest did not fit"), TextKey.of("jsc.portable.music.no_room.many",
            "%s songs copied from %s; the rest did not fit"));
    static final TextKey NOT_KEPT = TextKey.of("jsc.portable.music.not_kept", "This song's recording is gone");

    /* The devices playing now: each one's world, and the game time its carrier last had it. */
    private static final Map<UUID, Playing> PLAYING = new HashMap<>();
    private static final String KEY = JsComputers.MODID + ":portable_music/";
    /* How often a song playing is looked at to follow its carrier, in ticks. */
    private static final int FOLLOW_EVERY = 10;
    /* How far its carrier goes from where a song was last heard from before it is moved to them, in blocks. */
    private static final double FOLLOW_STEP = 0.5;
    /* How long a song plays on with nobody carrying its device, in ticks: a moment, for a device changing hands. */
    private static final long PUT_DOWN_TICKS = 40L;
    /** How loud a phone's speaker plays, next to a computer's. */
    static final float VOLUME = 0.6F;
    /* How far into a song "previous" goes back to its start rather than to the song before, in milliseconds. */
    private static final long RESTART_AFTER = 3_000L;

    private PortableMusic() {
    }

    /** What the music of the device {@code device} plays under. */
    public static String keyOf(final UUID device) {
        return KEY + device;
    }

    /** Tells the player what the music player shows, with what the last thing done came to. */
    public static void view(final ServerPlayer player, final ServerLevel level, final UUID device,
                            final PortableState state, final Text note) {
        final List<PortableMusicPayload.Song> songs = new ArrayList<>();
        for (final PortableSongs.Song song : state.songs().songs()) {
            final RecordingFile file = song.file();
            final SongName name = file == null ? SongName.of(SongFiles.nameOf(song.fileName()), "")
                    : SongSources.nameOf(file, song.fileName());
            songs.add(new PortableMusicPayload.Song(name.title(), name.artist(),
                    file == null ? 0L : file.info().millis()));
        }
        final String key = keyOf(device);
        final boolean playing = MediaSessions.has(level, key) && !MediaSessions.paused(level, key);
        final PortableTunerPayload.Song tuned = PortableSoundfoundry.now(level, device, state);
        PacketDistributor.sendToPlayer(player, new PortableMusicPayload(device, songs, tuned != null ? -1
                : state.songs().current(), playing, Math.max(0L, MediaSessions.position(level, key)),
                PortableGallery.targets(level, device), note, tuned == null ? Optional.empty()
                : Optional.of(new PortableMusicPayload.Song(tuned.title(), tuned.artist(), tuned.millis()))));
    }

    /**
     * One of the player's buttons, or of the control centre's: on what Soundfoundry plays when it plays, else on the
     * songs of the device's own player.
     */
    static void act(final ServerPlayer player, final ServerLevel level, final UUID device,
                    final PortableState state, final Action action, final int index) {
        if (PortableSoundfoundry.on(level, device) && (action != Action.MUSIC_PLAY || index < 0)) {
            PortableSoundfoundry.act(player, level, device, state, switch (action) {
                case MUSIC_NEXT -> TunerAction.NEXT;
                case MUSIC_PREVIOUS -> TunerAction.PREVIOUS;
                default -> TunerAction.PAUSE;
            }, "", 0L);
            return;
        }
        switch (action) {
            case MUSIC_PLAY -> play(player, level, device, state, index);
            case MUSIC_NEXT -> next(player, level, device, state);
            case MUSIC_PREVIOUS -> previous(player, level, device, state);
            default -> pause(level, device);
        }
    }

    /**
     * Plays the song at {@code index} from its start for {@code player}, who carries the device; given -1 it takes a
     * paused song up again, or plays the one it is on, or the first.
     */
    public static void play(final ServerPlayer player, final ServerLevel level, final UUID device,
                            final PortableState state, final int index) {
        final String key = keyOf(device);
        if (index < 0 && MediaSessions.paused(level, key)) {
            // Its carrier may have gone anywhere while it was paused: it is taken up where they are now.
            MediaSessions.replace(level, key, places(player), VOLUME);
            MediaSessions.resume(level, key);
            remember(device, player, level);
            return;
        }
        final int at = index >= 0 ? index : Math.max(0, state.songs().current());
        start(player, level, device, state, at, 0L);
    }

    /** Pauses the song playing. */
    public static void pause(final ServerLevel level, final UUID device) {
        final String key = keyOf(device);
        if (MediaSessions.has(level, key) && !MediaSessions.paused(level, key)) {
            MediaSessions.pause(level, key);
        }
    }

    /** Goes to the next song, or stops after the last. */
    public static void next(final ServerPlayer player, final ServerLevel level, final UUID device,
                            final PortableState state) {
        final int next = state.songs().current() + 1;
        if (next >= state.songs().songs().size()) {
            stop(level, device);
            return;
        }
        start(player, level, device, state, next, 0L);
    }

    /** Goes back to the start of the song, or to the song before when it has only begun. */
    public static void previous(final ServerPlayer player, final ServerLevel level, final UUID device,
                                final PortableState state) {
        final int current = Math.max(0, state.songs().current());
        final boolean began = MediaSessions.position(level, keyOf(device)) > RESTART_AFTER;
        start(player, level, device, state, began ? current : Math.max(0, current - 1), 0L);
    }

    /** Stops the device's music. */
    public static void stop(final ServerLevel level, final UUID device) {
        MediaSessions.stop(level, keyOf(device));
        PLAYING.remove(device);
        PortableSoundfoundry.left(level, device);
    }

    /** How far into the song playing the device is, and which song, or null when it plays none. */
    @Nullable
    public static Position position(final ServerLevel level, final UUID device, final PortableState state) {
        final String key = keyOf(device);
        final int current = state.songs().current();
        if (!MediaSessions.has(level, key) || current < 0 || PortableSoundfoundry.on(level, device)) {
            return null;
        }
        return new Position(current, MediaSessions.position(level, key), MediaSessions.paused(level, key));
    }

    /** Copies onto the device the songs of the music folder of the computer of node {@code node}, as many as fit. */
    public static void fetch(final ServerPlayer player, final ServerLevel level, final UUID device,
                             final PortableState state, final String node) {
        view(player, level, device, state, copy(level, device, state, node));
    }

    /** The same, and what it came to. */
    static Text copy(final ServerLevel level, final UUID device, final PortableState state, final String node) {
        final PortableGallery.Named from = PortableGallery.computerNamed(level, device, node);
        if (from == null) {
            return PortableGallery.GONE.text();
        }
        final IOsHost computer = from.computer();
        final OsDef os = computer.installedOs();
        final String folder = SystemLayout.musicDirFor(os, os == null ? null : OsRegistry.kernelOf(os));
        final PortableDevices devices = PortableDevices.get(level.getServer());
        int copied = 0;
        boolean full = false;
        for (final String path : SongFiles.under(level, computer, folder)) {
            final RecordingFile file = SongFiles.read(level, computer, path);
            if (file == null || state.songs().holds(file)) {
                continue;
            }
            if (devices.addSong(device, SongFiles.nameOf(path), file)) {
                copied++;
                MediaStore.current().ifPresent(store -> store.used(file.media()));
            } else {
                full = true;
            }
        }
        return full ? NO_ROOM.of(copied, copied, from.name())
                : copied == 0 ? NONE_NEW.with(from.name()) : FETCHED.of(copied, copied, from.name());
    }

    /** Deletes the song at {@code index}, stopping it when it is the one playing. */
    public static void delete(final ServerLevel level, final UUID device, final PortableState state,
                              final int index) {
        if (index == state.songs().current()) {
            stop(level, device);
        }
        PortableDevices.get(level.getServer()).deleteSong(device, index);
    }

    /** The device is in {@code player}'s inventory this tick: its song follows them, into another world too. */
    public static void carried(final ServerPlayer player, final UUID device) {
        final Playing playing = PLAYING.get(device);
        if (playing == null) {
            return;
        }
        final ServerLevel level = player.serverLevel();
        if (playing.level() != level) {
            cross(player, playing.level(), level, device);
            return;
        }
        final boolean look = level.getGameTime() % FOLLOW_EVERY == 0 && MediaSessions.has(level, keyOf(device));
        final boolean moved = look
                && player.position().distanceToSqr(playing.heardFrom()) >= FOLLOW_STEP * FOLLOW_STEP;
        PLAYING.put(device, new Playing(level, level.getGameTime(), moved ? player.position() : playing.heardFrom()));
        if (moved) {
            MediaSessions.follow(level, keyOf(device), places(player));
        }
        if (look) {
            final PortableState state = PortableDevices.get(level.getServer()).find(device);
            if (state != null) {
                PortableSoundfoundry.listening(level, device, state);
            }
        }
    }

    /** Once a tick: a song whose device nobody has carried for a moment stops, as a phone put down would. */
    public static void tick(final MinecraftServer server) {
        final Iterator<Map.Entry<UUID, Playing>> it = PLAYING.entrySet().iterator();
        while (it.hasNext()) {
            final Map.Entry<UUID, Playing> entry = it.next();
            final ServerLevel level = entry.getValue().level();
            final String key = keyOf(entry.getKey());
            if (!MediaSessions.has(level, key)) {
                it.remove();
            } else if (level.getGameTime() - entry.getValue().carriedAt() > PUT_DOWN_TICKS) {
                MediaSessions.stop(level, key);
                it.remove();
                PortableSoundfoundry.left(level, entry.getKey());
            }
        }
    }

    /**
     * Where a device's song is.
     *
     * @param index    the song it is on
     * @param millis   how far into it
     * @param paused   whether it is paused
     */
    public record Position(int index, long millis, boolean paused) {
    }

    /* The song at {@code index} played from {@code fromMillis}, out of the device in {@code player}'s inventory. */
    private static void start(final ServerPlayer player, final ServerLevel level, final UUID device,
                              final PortableState state, final int index, final long fromMillis) {
        if (index < 0 || index >= state.songs().songs().size()) {
            return;
        }
        PortableSoundfoundry.left(level, device);
        PortableDevices.get(level.getServer()).selectSong(device, index);
        final RecordingFile file = state.songs().songs().get(index).file();
        if (file == null || MediaStore.current().map(store -> !store.has(file.media())).orElse(true)) {
            stop(level, device);
            view(player, level, device, state, NOT_KEPT.text());
            return;
        }
        MediaSessions.play(level, keyOf(device), ComputingSounds.MUSIC, file.media(), places(player), VOLUME,
                fromMillis, () -> ended(level, device));
        remember(device, player, level);
    }

    /*
     * {@code player} carried the device out of {@code left} into {@code level}: its song stops in the one and goes on
     * in the other, from where it had got to and paused if it was.
     */
    private static void cross(final ServerPlayer player, final ServerLevel left, final ServerLevel level,
                              final UUID device) {
        final String key = keyOf(device);
        final PortableState state = PortableDevices.get(level.getServer()).find(device);
        PLAYING.remove(device);
        if (state == null || !MediaSessions.has(left, key)) {
            return;
        }
        final long at = Math.max(0L, MediaSessions.position(left, key));
        final boolean paused = MediaSessions.paused(left, key);
        final boolean tuned = PortableSoundfoundry.on(left, device);
        MediaSessions.stop(left, key);
        if (tuned) {
            PortableSoundfoundry.goOn(player, level, device, state, at);
        } else {
            start(player, level, device, state, state.songs().current(), at);
        }
        if (paused) {
            pause(level, device);
        }
    }

    /* A song played to its end: the next one, for the device's carrier, or silence after the last. */
    private static void ended(final ServerLevel level, final UUID device) {
        final PortableState state = PortableDevices.get(level.getServer()).find(device);
        final UUID carrier = state == null ? null : state.carrier();
        final ServerPlayer player = carrier == null ? null : level.getServer().getPlayerList().getPlayer(carrier);
        if (state == null || player == null) {
            PLAYING.remove(device);
            return;
        }
        next(player, level, device, state);
    }

    /** The device plays now, where {@code player} stands: its song follows them, and stops once nobody has it. */
    static void remember(final UUID device, final ServerPlayer player, final ServerLevel level) {
        PLAYING.put(device, new Playing(level, level.getGameTime(), player.position()));
    }

    /** The device's speaker, where its carrier stands, playing both sides of a song through its small cone. */
    static List<MediaPlace> places(final ServerPlayer player) {
        return List.of(new MediaPlace(player.getX(), player.getEyeY() - 0.4, player.getZ(), StereoSide.BOTH,
                FrequencyResponse.FULL));
    }

    /* A device playing: its world, the game time its carrier last had it, and where its song is heard from. */
    private record Playing(ServerLevel level, long carriedAt, Vec3 heardFrom) {
    }
}
