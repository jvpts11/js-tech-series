/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

/**
 * The pages of a portable's system: the lock, the home (Frames Pocket's Today), the alerts pulled over it (qOS's
 * Notification Center, Droidix's shade), the settings and their auto-lock times, the store, an app, and Frames
 * Pocket's Start menu and its list of programs.
 */
public enum MobilePage {
    LOCK,
    HOME,
    ALERTS,
    SETTINGS,
    AUTO_LOCK,
    STORE,
    APP,
    START,
    PROGRAMS
}
