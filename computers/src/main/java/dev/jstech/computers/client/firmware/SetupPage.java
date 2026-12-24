/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.firmware;

/** The pages a firmware setup may have; each age's firmware opens its own few of them, under its own names. */
public enum SetupPage {
    /** Where the setup opens: a menu of the others on a text firmware, a panel of the whole machine on a later one. */
    HOME,
    /** What the machine starts from, and in what order. */
    BOOT,
    /** The processor's clock and voltage. */
    TUNING,
    /** The storage controller's array. */
    STORAGE,
    /** What the machine is made of. */
    SYSTEM,
    /** The cards in it and what is plugged into them. */
    CARDS,
    /** How warm it is, its fans and its power supply. */
    HEALTH,
    /** The ways out of the setup. */
    EXIT
}
