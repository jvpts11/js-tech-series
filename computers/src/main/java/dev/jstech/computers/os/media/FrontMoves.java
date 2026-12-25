/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.media;

import dev.jstech.computers.audio.ComputingSounds;
import dev.jstech.computers.audio.MediaBaySounds;
import dev.jstech.computers.hardware.BayDriveSpec;
import dev.jstech.core.audio.Audio;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * What goes in and out of a front's bays and ports, told and heard: a stick in its port, and a disk slid into the
 * hot-swap bay or out of it, are heard and are devices coming or going for the system; a disc only lies on its tray,
 * whose ride is heard. Written to in place, a medium swaps the stack in its slot for another and moves nothing.
 */
public final class FrontMoves {

    private final IDriveFront front;
    /* What each slot sounds like taking a medium in and giving it back. */
    private final MediaBaySounds[] sounds;
    /* Whether each bay held anything a moment ago. */
    private final boolean[] in = new boolean[IDriveFront.BAYS];

    /** What moves in {@code front}'s slots, {@code slots} of them. */
    public FrontMoves(final IDriveFront front, final int slots) {
        this.front = front;
        this.sounds = new MediaBaySounds[slots];
        for (int slot = 0; slot < slots; slot++) {
            sounds[slot] = new MediaBaySounds();
        }
    }

    /** Takes every slot as it now is, with no sound: after they were loaded rather than moved. */
    public void settle() {
        for (int slot = 0; slot < sounds.length; slot++) {
            settle(slot, front.held(slot));
        }
    }

    /**
     * Slot {@code slot} changed: what moved is heard in {@code level}, and is told so the machine can tell its system.
     *
     * @param level where it is heard, or null for a change nobody hears, as the front of a machine being broken
     * @return the device that came or went, or null when none did
     */
    @Nullable
    public Move changed(final int slot, @Nullable final ServerLevel level) {
        final ItemStack now = front.held(slot);
        final boolean hotSwap = slot < IDriveFront.BAYS && front.kind(slot) == BayDriveSpec.Kind.HOT_SWAP;
        if (level != null && !hotSwap) {
            final MediaBaySounds.Move moved = sounds[slot].changed(level, front.at(), now);
            return moved != null && moved.format() == MediaFormat.USB ? new Move(false, moved.in()) : null;
        }
        final boolean was = hotSwap && in[slot];
        settle(slot, now);
        if (level == null || was == in[slot]) {
            return null;
        }
        Audio.at(level, front.at(), was ? ComputingSounds.RACK_SLIDE_OUT : ComputingSounds.RACK_SLIDE_IN);
        return new Move(true, !was);
    }

    private void settle(final int slot, final ItemStack now) {
        sounds[slot].settle(now);
        if (slot < IDriveFront.BAYS) {
            in[slot] = !now.isEmpty();
        }
    }

    /**
     * A device that came or went.
     *
     * @param disk whether it is a disk of the hot-swap bay, one of the machine's own, rather than a stick
     * @param in   whether it came, rather than went
     */
    public record Move(boolean disk, boolean in) {
    }
}
