/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable;

import dev.jstech.core.id.IStableName;
import dev.jstech.core.id.StableNames;
import org.jetbrains.annotations.Nullable;

/** What is done in Soundfoundry on a portable, by the name it travels by. */
public enum TunerAction implements IStableName {

    /** Asks what it shows. */
    LOOK("look"),
    /** Plays the song named, everything listed with it queued after it. */
    PLAY("play"),
    /** Plays the song at a place of the queue. */
    GO("go"),
    /** Pauses what plays, or takes it up again. */
    PAUSE("pause"),
    NEXT("next"),
    PREVIOUS("previous"),
    /** Goes to so many milliseconds into the song. */
    SEEK("seek"),
    SHUFFLE("shuffle"),
    REPEAT("repeat"),
    /** Likes the song named, or no longer. */
    LIKE("like"),
    /** Keeps the song named on the device. */
    KEEP("keep"),
    /** Takes the song named off the device. */
    FORGET("forget"),
    /** Copies onto the device the songs of the music folder of the computer named. */
    COPY("copy"),
    /** Listens to the server named. */
    SERVER("server"),
    /** Has the music come out of the computer named, or of the device itself for none. */
    OUTPUT("output"),
    /** Asks for the cover named. */
    COVER("cover");

    private final String serializedName;

    private static final StableNames<TunerAction> NAMES = StableNames.of(TunerAction.class);

    TunerAction(final String serializedName) {
        this.serializedName = serializedName;
    }

    /** The action of that name, or null when none is. */
    @Nullable
    public static TunerAction byName(@Nullable final String name) {
        return NAMES.find(name);
    }

    @Override
    public String serializedName() {
        return serializedName;
    }
}
