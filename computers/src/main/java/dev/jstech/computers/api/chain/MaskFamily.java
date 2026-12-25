/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.chain;

import org.jetbrains.annotations.ApiStatus;

/** What a mask is the pattern of, the list of the lithography program it stands on. */
@ApiStatus.Experimental
public enum MaskFamily {
    PROCESSORS,
    GRAPHICS,
    /** The memory's chips and the controllers'. */
    MEMORY,
    /** The telephones' and the tablets' chips. */
    PORTABLES,
    HASHING,
    /** The laser diodes and the LEDs. */
    LIGHT
}
