/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.audio;

import dev.jstech.core.audio.SoundKey;
import dev.jstech.core.audio.pcm.IPcmOpener;
import net.minecraft.client.resources.sounds.TickableSoundInstance;

/**
 * A made sound of the world that may be carried about while it plays: a song on a phone in somebody's hand. The game
 * follows only a ticking sound's place, so this one ticks. It is told where it is now and then, and glides there in
 * between, since a sound that jumped from step to step would waver in pitch at each of them.
 */
final class CarriedSoundInstance extends MadeSoundInstance implements TickableSoundInstance {

    private double toX;
    private double toY;
    private double toZ;
    private int ticksLeft;

    /* How long it takes to a new place, in ticks: as far apart as its places are told. */
    private static final int GLIDE_TICKS = 10;
    /* Farther than anybody walks in that time, in blocks: it was taken there, and is there at once. */
    private static final double JUMP = 16.0;

    CarriedSoundInstance(final SoundKey key, final IPcmOpener samples, final float volume, final double x,
                         final double y, final double z) {
        super(key, samples, volume, false, x, y, z);
        this.toX = x;
        this.toY = y;
        this.toZ = z;
    }

    /** It is at that point of the world now. */
    void moveTo(final double newX, final double newY, final double newZ) {
        toX = newX;
        toY = newY;
        toZ = newZ;
        final double dx = newX - x;
        final double dy = newY - y;
        final double dz = newZ - z;
        ticksLeft = dx * dx + dy * dy + dz * dz > JUMP * JUMP ? 1 : GLIDE_TICKS;
    }

    @Override
    public boolean isStopped() {
        return toldToStop();
    }

    @Override
    public void tick() {
        if (ticksLeft > 0) {
            x += (toX - x) / ticksLeft;
            y += (toY - y) / ticksLeft;
            z += (toZ - z) / ticksLeft;
            ticksLeft--;
        }
    }
}
