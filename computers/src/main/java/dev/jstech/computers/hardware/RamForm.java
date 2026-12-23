/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.hardware;

import org.jetbrains.annotations.ApiStatus;

/**
 * The shape a memory module is made in (computers/docs/design/hardware.md): the long DIMM of a desk's board, or the
 * short SO-DIMM of a notebook's, its edge keyed apart so neither goes in the other's slot; or the E3.S drive of memory
 * a CXL Memory Pool's tray takes, which goes on no board.
 */
@ApiStatus.Experimental
public enum RamForm {
    DIMM,
    SO_DIMM,
    E3_S
}
