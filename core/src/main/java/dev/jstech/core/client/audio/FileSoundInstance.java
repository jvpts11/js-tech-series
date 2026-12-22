/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.audio;

import java.util.function.DoubleSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractSoundInstance;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.valueproviders.ConstantFloat;

/**
 * One of the game's sound files played by its own name, not by a sound's that picks among several: what a video heard,
 * heard again. It comes from the player's screen, from one side of it or the middle, and as loud as whoever plays it
 * says at each moment.
 */
final class FileSoundInstance extends AbstractSoundInstance implements TickableSoundInstance {

    private final ResourceLocation file;
    private final DoubleSupplier loudness;

    /** @param side from -1, the left, to 1, the right */
    FileSoundInstance(final ResourceLocation file, final SoundSource source, final DoubleSupplier loudness,
                      final float pitch, final float side, final boolean loops) {
        super(file, source, SoundInstance.createUnseededRandom());
        this.file = file;
        this.loudness = loudness;
        this.pitch = pitch;
        this.looping = loops;
        this.relative = true;
        this.attenuation = SoundInstance.Attenuation.NONE;
        this.x = side;
        this.z = -Math.sqrt(1.0 - side * side);
    }

    /** Whether the game, with the resource packs it has now, has a sound file by that name. */
    static boolean has(final ResourceLocation file) {
        return Minecraft.getInstance().getResourceManager().getResource(Sound.SOUND_LISTER.idToFile(file)).isPresent();
    }

    @Override
    public WeighedSoundEvents resolve(final SoundManager manager) {
        sound = new Sound(file, ConstantFloat.of(1.0F), ConstantFloat.of(1.0F), 1, Sound.Type.FILE, false, false, 16);
        final WeighedSoundEvents alone = new WeighedSoundEvents(file, null);
        alone.addSound(sound);
        return alone;
    }

    @Override
    public float getVolume() {
        return (float) Math.max(0.0, Math.min(1.0, loudness.getAsDouble()));
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }

    @Override
    public boolean isStopped() {
        return false;
    }

    @Override
    public void tick() {
        // Asked how loud it is after every tick, which is all that changes in it.
    }
}
