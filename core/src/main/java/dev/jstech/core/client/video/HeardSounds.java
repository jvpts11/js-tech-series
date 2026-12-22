/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.video;

import dev.jstech.core.video.VideoSound;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.client.sounds.SoundEventListener;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.ApiStatus;
import org.joml.Vector3f;

/**
 * Hears what the player's game plays while a video is taken, and writes down each sound as it came to where the video
 * is taken from: how loud, how high, from which side, and for how long. What runs on, as a machine's hum, is heard
 * from the start too, as it was already running then. Nothing is recorded: whoever watches has the same sounds.
 */
public final class HeardSounds {

    private final Map<SoundInstance, VideoSound> running = new LinkedHashMap<>();
    private final List<VideoSound> heard = new ArrayList<>();
    private final long began;
    private boolean ended;

    /* What is being played that goes on by itself; and who is hearing now. */
    private static final Set<SoundInstance> GOING_ON = Collections.newSetFromMap(new WeakHashMap<>());
    private static final List<HeardSounds> HEARING = new ArrayList<>();
    private static final long MILLISECOND = 1_000_000L;
    /* Quieter than this a sound is not worth keeping. */
    private static final float UNHEARD = 0.01F;
    /* A sound not said to go on may still outlast its video: how long it is heard is asked for this long at most. */
    private static final int LONGEST = 600_000;

    private HeardSounds(final long began) {
        this.began = began;
    }

    /** Hears what the game plays, from the game's start on; once, on the player's game. */
    @ApiStatus.Internal
    public static void listen() {
        final SoundEventListener listener = HeardSounds::played;
        Minecraft.getInstance().getSoundManager().addListener(listener);
    }

    /** Starts hearing for a video begun at {@code now}, by {@link System#nanoTime()}. */
    public static HeardSounds begin(final long now) {
        final HeardSounds hears = new HeardSounds(now);
        for (final SoundInstance sound : GOING_ON) {
            if (Minecraft.getInstance().getSoundManager().isActive(sound)) {
                hears.hear(sound, now);
            }
        }
        HEARING.add(hears);
        return hears;
    }

    /** Looks at what stopped since it last did; once a tick, for everyone hearing. */
    @ApiStatus.Internal
    public static void tick(final long now) {
        for (final HeardSounds hears : HEARING) {
            hears.settle(now, false);
        }
        GOING_ON.removeIf(sound -> !Minecraft.getInstance().getSoundManager().isActive(sound));
    }

    /** Stops hearing: everything heard, at its time, with what still ran cut there. */
    public List<VideoSound> end(final long now) {
        if (!ended) {
            ended = true;
            HEARING.remove(this);
            settle(now, true);
        }
        return List.copyOf(heard);
    }

    private static void played(final SoundInstance sound, final WeighedSoundEvents events, final float range) {
        if (sound.isLooping() || sound instanceof TickableSoundInstance) {
            GOING_ON.add(sound);
        }
        final long now = System.nanoTime();
        for (final HeardSounds hears : HEARING) {
            hears.hear(sound, now);
        }
    }

    /* The game's music is in the player's ears, not in the world, so no video has it. */
    private void hear(final SoundInstance sound, final long now) {
        if (sound.getSound() == null || sound.getSource() == SoundSource.MUSIC) {
            return;
        }
        final Vector3f at = new Vector3f();
        final float volume = heardAt(sound, at);
        if (volume < UNHEARD) {
            return;
        }
        running.put(sound, new VideoSound((int) ((now - began) / MILLISECOND),
                sound.getSound().getLocation().toString(), volume, sound.getPitch(), at.x, 1, sound.isLooping()));
    }

    /* Writes down what stopped, and, when {@code all}, what has not. */
    private void settle(final long now, final boolean all) {
        final Iterator<Map.Entry<SoundInstance, VideoSound>> each = running.entrySet().iterator();
        while (each.hasNext()) {
            final Map.Entry<SoundInstance, VideoSound> entry = each.next();
            final boolean on = Minecraft.getInstance().getSoundManager().isActive(entry.getKey());
            if (on && !all) {
                continue;
            }
            final VideoSound sound = entry.getValue();
            final int lasted = Math.min(LONGEST, (int) ((now - began) / MILLISECOND) - sound.at());
            heard.add(sound.heard(sound.at(), lasted));
            each.remove();
        }
    }

    /* How loud it comes to the player, and in {@code side} where from: its x is -1 at the left and 1 at the right. */
    private static float heardAt(final SoundInstance sound, final Vector3f side) {
        final float volume = Mth.clamp(sound.getVolume(), 0.0F, 1.0F);
        if (sound.isRelative() || sound.getAttenuation() == SoundInstance.Attenuation.NONE) {
            return volume;
        }
        final Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
        final Vec3 from = new Vec3(sound.getX(), sound.getY(), sound.getZ()).subtract(camera.getPosition());
        final double away = from.length();
        final double range = Math.max(1.0F, sound.getVolume()) * sound.getSound().getAttenuationDistance();
        if (away > 0.01) {
            side.x = (float) -(from.x * camera.getLeftVector().x() + from.y * camera.getLeftVector().y()
                    + from.z * camera.getLeftVector().z()) / (float) away;
        }
        return volume * (float) Mth.clamp(1.0 - away / range, 0.0, 1.0);
    }
}
