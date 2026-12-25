/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.chain;

import org.jetbrains.annotations.ApiStatus;

/** What a mould shapes, the list of the lithography program it stands on. */
@ApiStatus.Experimental
public enum MouldFamily {
    /** The bodies of the processors' sockets. */
    SOCKETS,
    /** The bodies of the memory's and the cards' slots. */
    SLOTS,
    /** The bodies of the boards' connectors. */
    CONNECTORS,
    /** The frames of the fans. */
    FANS,
    /** The fronts and the covers of the cases and the coolers. */
    BEZELS,
    /** The dies the cables' jackets are pushed through. */
    CABLES,
    /** The board jigs, which boards are assembled on and which shape nothing. */
    JIGS
}
