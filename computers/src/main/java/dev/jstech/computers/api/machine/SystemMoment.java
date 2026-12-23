/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.machine;

import dev.jstech.computers.audio.SystemSound;
import org.jetbrains.annotations.ApiStatus;

/** The moments a system has a sound of its own for, out of its computer's monitors and speakers. */
public enum SystemMoment {

    /** It comes up to its desktop; up to six seconds of sound. */
    STARTUP(SystemSound.STARTUP),
    /** It goes down; up to six seconds. */
    SHUTDOWN(SystemSound.SHUTDOWN),
    /** An error box comes up; up to two seconds. */
    ERROR(SystemSound.ERROR),
    /** A notice comes up; up to a second and a half. */
    NOTIFY(SystemSound.NOTIFY),
    /** The bell of an action that goes nowhere; up to a second. */
    BEEP(SystemSound.BEEP),
    /** A device is plugged in; up to a second. */
    DEVICE_CONNECT(SystemSound.DEVICE_CONNECT),
    /** A device is pulled out; up to a second. */
    DEVICE_DISCONNECT(SystemSound.DEVICE_DISCONNECT);

    private final SystemSound sound;

    SystemMoment(final SystemSound sound) {
        this.sound = sound;
    }

    /** The sound of this mod's own at that moment. */
    @ApiStatus.Internal
    public SystemSound sound() {
        return sound;
    }
}
