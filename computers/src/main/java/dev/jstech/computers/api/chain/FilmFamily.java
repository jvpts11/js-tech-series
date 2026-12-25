/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.chain;

import org.jetbrains.annotations.ApiStatus;

/** What a film holds, the list of the lithography program it stands on. */
@ApiStatus.Experimental
public enum FilmFamily {
    /** The drawing of a Vintage chip, which its Lithography Station writes a mask from. */
    LAYOUTS,
    /** The layers of a board, which the Board Etcher is lent. */
    PHOTOTOOLS
}
