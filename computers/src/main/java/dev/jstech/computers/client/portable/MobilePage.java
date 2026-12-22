/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

/**
 * What a portable's screen can show besides its start (computers/docs/design/wireless.md): its lock; its home, the
 * Today of Frames Pocket; its alerts pulled over it, with Droidix's quick settings; its store; an app open, its
 * settings among them; Frames Pocket's Start menu and its Programs, which is Droidix's drawer; qOS's control centre;
 * and the apps last open, side by side, to go back to.
 */
public enum MobilePage {
    LOCK,
    HOME,
    ALERTS,
    STORE,
    APP,
    START,
    PROGRAMS,
    CONTROL,
    SWITCHER
}
