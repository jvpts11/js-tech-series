/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

/**
 * The pages of a portable's settings (computers/docs/design/wireless.md), each opened from the one before it. Every
 * family has the ones its real system had, under its own names.
 */
public enum SettingsPage {
    /** The first page, where the others are listed. */
    ROOT,
    DISPLAY,
    AUTO_LOCK,
    TEXT_SIZE,
    WALLPAPER,
    NOTIFICATIONS,
    SOUNDS,
    LOCK,
    /** Giving the lock's secret: the one it asks for now, the new one, and the new one again. */
    LOCK_SECRET,
    BATTERY,
    PRIVACY,
    STORAGE,
    GENERAL,
    ABOUT,
    DEVELOPER,
    ERASE
}
