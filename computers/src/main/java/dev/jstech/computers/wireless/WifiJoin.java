/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.wireless;

/** What came of joining a Wi-Fi network: joined, its password not the one given, or no access point of it in reach. */
public enum WifiJoin {
    JOINED,
    REFUSED,
    OUT_OF_REACH
}
