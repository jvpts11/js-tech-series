/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.audio.ComputingSounds;
import dev.jstech.computers.operation.payload.portable.PortableViewPayload;
import dev.jstech.computers.portable.MobileApp;
import dev.jstech.computers.portable.MobileSetting;
import dev.jstech.computers.portable.PortableAlert;
import dev.jstech.core.audio.SoundKey;
import dev.jstech.core.client.audio.AudioEngine;
import java.util.UUID;
import org.jetbrains.annotations.Nullable;

/**
 * What a portable's speaker plays to its player (computers/docs/design/wireless.md): its alerts and its clock's
 * alarm as they come in, the clicks of its keys and its camera, as loud as its own volume is set. Its alerts and its
 * keys can each be silenced in its settings; its clock is heard all the same, as a real telephone's is.
 */
final class PhoneSounds {

    private static final float FULL = 100.0F;
    /* The keys are heard under everything else, as they come with every letter. */
    private static final float KEYS = 0.5F;

    private PhoneSounds() {
    }

    /**
     * What a device keeps came, after {@code before}, or null when it is told for the first time: the newest alert
     * come in since is heard, the clock's before any other.
     */
    static void cameIn(@Nullable final PortableViewPayload before, final PortableViewPayload now) {
        if (before == null) {
            return;
        }
        final long known = before.alerts().isEmpty() ? Long.MIN_VALUE : before.alerts().getFirst().at();
        boolean rang = false;
        boolean alerted = false;
        for (final PortableAlert alert : now.alerts()) {
            if (!alert.seen() && alert.at() > known) {
                rang |= MobileApp.CLOCK.serializedName().equals(alert.app());
                alerted = true;
            }
        }
        if (rang) {
            play(now.device(), ComputingSounds.PHONE_ALARM, 1.0F);
        } else if (alerted && PortableViews.setup(now.device()).on(MobileSetting.ALERT_SOUNDS)) {
            play(now.device(), ComputingSounds.PHONE_ALERT, 1.0F);
        }
    }

    /** A key of the keyboard of {@code device} was pressed. */
    static void key(final UUID device) {
        if (PortableViews.setup(device).on(MobileSetting.KEY_CLICKS)) {
            play(device, ComputingSounds.PHONE_KEY, KEYS);
        }
    }

    /** The camera of {@code device} took a picture. */
    static void shutter(final UUID device) {
        play(device, ComputingSounds.PHONE_SHUTTER, 1.0F);
    }

    /** {@code device} began filming, or stopped. */
    static void filming(final UUID device) {
        play(device, ComputingSounds.PHONE_RECORD, 1.0F);
    }

    /** A telephone being looked for rings, as loud as it goes though its player had it silent. */
    static void find() {
        AudioEngine.playOnScreen(ComputingSounds.PHONE_ALARM, 1.0F, 1.0F);
    }

    private static void play(final UUID device, final SoundKey sound, final float share) {
        final int volume = PortableViews.setup(device).value(MobileSetting.VOLUME);
        if (volume > 0) {
            AudioEngine.playOnScreen(sound, volume / FULL * share, 1.0F);
        }
    }
}
