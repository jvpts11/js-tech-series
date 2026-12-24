/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.audio;

import dev.jstech.core.audio.AmbientClusters;
import dev.jstech.core.audio.AmbientField;
import dev.jstech.core.audio.AmbientFields;
import dev.jstech.core.audio.IAudible;
import dev.jstech.core.audio.LoopRequest;
import dev.jstech.core.audio.Occlusion;
import dev.jstech.core.audio.SoundKey;
import dev.jstech.core.audio.VoiceBudget;
import dev.jstech.core.client.audio.acoustics.SoundShaper;
import dev.jstech.core.moving.MovingStructures;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Keeps the world's running sounds: every source in the world says what it wants heard, and the director starts,
 * keeps, retunes, fades and stops the sounds to match, a few times a second and never on the server.
 *
 * <p>Along the way it makes a room of many machines one bed of their field, keeps inside a budget of the game's
 * channels (the sounds that matter most and are nearest first), muffles what is behind walls, and leaves out what the
 * player turned off. A source is known by itself, so the same sound of two machines is two sounds.
 */
public final class SoundDirector {

    /** How many ticks apart the director looks again: often enough to follow a machine, and cheap. */
    private static final int EVERY_TICKS = 4;
    /** How many ticks apart the walls are looked at again, which is the dearest part of looking. */
    private static final int WALLS_EVERY_TICKS = 20;
    /** A little past a sound's own range, so one at its edge fades out rather than stopping as the player steps. */
    private static final double RANGE_SLACK = 4.0;
    /** How long a game tick lasts. */
    private static final long MS_A_TICK = 50L;
    /** The share of the game's channels the series' running sounds keep to: many short ones, few streamed. */
    private static final VoiceBudget BUDGET = new VoiceBudget(24, 2);

    private static final Set<IAudible> SOURCES = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Map<String, LoopSoundInstance> PLAYING = new HashMap<>();
    /** The rooms made at the last look, for the debug screen. */
    private static final List<AudioStats.Room> ROOMS = new ArrayList<>();
    private static long ticks;

    private SoundDirector() {
    }

    /** Starts listening to a source; a block entity calls it when it loads on the client. */
    public static synchronized void track(final IAudible source) {
        SOURCES.add(source);
    }

    /** Stops listening to a source, whose sounds fade out; a block entity calls it when it is removed. */
    public static synchronized void untrack(final IAudible source) {
        SOURCES.remove(source);
    }

    /** What the director keeps now, for the game's debug screen: its budget, its rooms and what is muffled. */
    public static synchronized AudioStats stats() {
        int shorts = 0;
        int longs = 0;
        final List<Integer> walls = new ArrayList<>();
        for (final LoopSoundInstance sound : PLAYING.values()) {
            if (sound.leaving()) {
                continue;
            }
            if (sound.sound().spec().stream()) {
                longs++;
            } else {
                shorts++;
            }
            if (sound.muffled() < 1.0F) {
                walls.add(Occlusion.walls(sound.muffled()));
            }
        }
        walls.sort(null);
        return new AudioStats(shorts, BUDGET.maxStatic(), longs, BUDGET.maxStreaming(), List.copyOf(ROOMS), walls);
    }

    /** The running sounds the director is keeping, by what it knows each one as, for a test to look at. */
    public static synchronized Set<String> playing() {
        final Set<String> out = new HashSet<>();
        PLAYING.forEach((id, sound) -> {
            if (!sound.leaving()) {
                out.add(id);
            }
        });
        return out;
    }

    /**
     * Whether the director quiets {@code sound} itself for the walls in the way, as it does every running sound it
     * keeps, so nothing quiets it for them again.
     */
    public static boolean muffles(final SoundInstance sound) {
        final SoundInstance own = sound instanceof ScaledSoundInstance scaled ? scaled.original() : sound;
        return own instanceof LoopSoundInstance;
    }

    /** Looks at every source now rather than at the next turn, for a test that cannot wait. */
    public static synchronized void updateNow() {
        update(true);
    }

    /** Hands the game's bus what this answers, once, from the mod's constructor on a player's game. */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, SoundDirector::onClientTick);
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, SoundDirector::onLoggingOut);
    }

    public static void onClientTick(final ClientTickEvent.Post event) {
        ticks++;
        if (ticks % EVERY_TICKS == 0) {
            synchronized (SoundDirector.class) {
                update(ticks % WALLS_EVERY_TICKS == 0);
            }
        }
    }

    /* A player leaving a world takes nothing of it into the next. */
    public static void onLoggingOut(final ClientPlayerNetworkEvent.LoggingOut event) {
        synchronized (SoundDirector.class) {
            PLAYING.values().forEach(LoopSoundInstance::leave);
            PLAYING.clear();
            SOURCES.clear();
            ROOMS.clear();
        }
    }

    private static void update(final boolean lookAtWalls) {
        final Minecraft mc = Minecraft.getInstance();
        ROOMS.clear();
        if (mc.level == null || mc.player == null) {
            PLAYING.values().forEach(LoopSoundInstance::leave);
            PLAYING.clear();
            return;
        }
        final Vec3 listener = mc.gameRenderer.getMainCamera().getPosition();
        final Map<String, Wanted> wanted = gather(listener);
        final List<VoiceBudget.Candidate> candidates = new ArrayList<>(wanted.size());
        wanted.forEach((id, one) -> candidates.add(new VoiceBudget.Candidate(id, one.sound.spec().priority(),
                one.distance, one.sound.spec().stream())));
        final Set<String> chosen = new HashSet<>();
        for (final VoiceBudget.Candidate candidate : BUDGET.choose(candidates)) {
            chosen.add(candidate.id());
        }
        /*
         * One no longer chosen fades out where it is and is let go once it has: chosen again while it fades, it fades
         * back up rather than a second copy starting beside it.
         *
         * The game lets every sound go without a word when its resources are reloaded or the audio device changes, and
         * starts none while its volume is at nothing or no channel is free. One it no longer has never says that it
         * finished, so it is asked for now and then, and one still wanted starts again below.
         */
        PLAYING.entrySet().removeIf(entry -> {
            final LoopSoundInstance sound = entry.getValue();
            if (!chosen.contains(entry.getKey())) {
                sound.leave();
            }
            return sound.finished() || lookAtWalls && !AudioEngine.isPlaying(sound);
        });
        final boolean muffle = AudioPrefsStore.prefs().occlusion();
        for (final String id : chosen) {
            final Wanted one = wanted.get(id);
            LoopSoundInstance sound = PLAYING.get(id);
            final boolean fresh = sound == null;
            if (fresh && !SoundShaper.reaches(one.distance)) {
                // Through a vacuum it would never start, and never be started again once there is air: looked at anew.
                continue;
            }
            if (fresh) {
                sound = new LoopSoundInstance(one.sound, one.place, one.volume, one.pitch, one.around, one.startMs);
                PLAYING.put(id, sound);
            } else {
                sound.retarget(one.place, one.volume, one.pitch);
            }
            if (lookAtWalls || fresh) {
                sound.muffle(muffle ? OcclusionProbe.through(mc.level, listener, new Vec3(one.x, one.y, one.z)) : 1F);
            }
            if (fresh) {
                AudioEngine.play(sound);
            }
        }
    }

    /* What every source wants heard and is near enough to be, with the rooms many of them make already made. */
    private static Map<String, Wanted> gather(final Vec3 listener) {
        final Map<String, Wanted> wanted = new HashMap<>();
        final List<AmbientClusters.Source> fielded = new ArrayList<>();
        final Level level = Minecraft.getInstance().level;
        for (final IAudible source : SOURCES) {
            final String who = Integer.toHexString(System.identityHashCode(source));
            final List<LoopRequest> loops = source.loops();
            if (loops.isEmpty()) {
                continue;
            }
            // A source among a moving structure's blocks is heard where the structure carries it now.
            final Vec3 place = new Vec3(source.audioX(), source.audioY(), source.audioZ());
            final Vec3 at = MovingStructures.inWorld(level, place);
            for (final LoopRequest request : loops) {
                // Heard all round or from its place, it is a sound of its own: asked the other way, it starts anew.
                final String id = who + (request.around() ? "|around|" : "|") + request.sound().id();
                if (AudioPrefsStore.prefs().isMuted(request.sound().id().toString())) {
                    continue;
                }
                final Wanted one = new Wanted(request.sound(), place, at, request.volume(), request.pitch(),
                        listener, request.around());
                // A piece of music with a place to be in is joined there: where it has got to since it began.
                if (request.startedAt() != LoopRequest.FROM_THE_TOP && level != null) {
                    one.startMs = Math.max(0L, (level.getGameTime() - request.startedAt()) * MS_A_TICK);
                }
                if (one.distance > request.sound().spec().range() + RANGE_SLACK) {
                    continue;
                }
                wanted.put(id, one);
                if (request.field() != null) {
                    fielded.add(new AmbientClusters.Source(id, request.field().toString(), one.x, one.y, one.z));
                }
            }
        }
        if (fielded.isEmpty()) {
            return wanted;
        }
        final Map<String, AmbientClusters.Rule> rules = new HashMap<>();
        final Map<String, AmbientField> fields = new HashMap<>();
        for (final AmbientField field : AmbientFields.all()) {
            rules.put(field.id().toString(), new AmbientClusters.Rule(field.threshold(), field.radius()));
            fields.put(field.id().toString(), field);
        }
        final AmbientClusters.Result rooms = AmbientClusters.group(fielded, rules);
        rooms.absorbed().forEach(wanted::remove);
        for (final AmbientClusters.Bed bed : rooms.beds()) {
            final SoundKey sound = fields.get(bed.field()).bed();
            ROOMS.add(new AudioStats.Room(bed.field(), bed.members().size(), bed.volume()));
            if (!AudioPrefsStore.prefs().isMuted(sound.id().toString())) {
                final Vec3 middle = new Vec3(bed.x(), bed.y(), bed.z());
                wanted.put("bed|" + bed.field() + "|" + bed.members().getFirst(),
                        new Wanted(sound, middle, middle, (float) bed.volume(), 1.0F, listener, false));
            }
        }
        return wanted;
    }

    /**
     * One sound wanted now: the place its source gives, where that is in the world now, how loud and how high, how
     * far from the listener, and whether it is heard all round them rather than from there.
     */
    private static final class Wanted {

        private final SoundKey sound;
        private final Vec3 place;
        private final double x;
        private final double y;
        private final double z;
        private final float volume;
        private final float pitch;
        private final double distance;
        private final boolean around;
        /* Where in it a sound starting now starts, in milliseconds from its beginning. */
        private long startMs;

        Wanted(final SoundKey sound, final Vec3 place, final Vec3 at, final float volume, final float pitch,
               final Vec3 listener, final boolean around) {
            this.sound = sound;
            this.place = place;
            this.x = at.x;
            this.y = at.y;
            this.z = at.z;
            this.volume = volume;
            this.pitch = pitch;
            this.distance = listener.distanceTo(at);
            this.around = around;
        }
    }
}
