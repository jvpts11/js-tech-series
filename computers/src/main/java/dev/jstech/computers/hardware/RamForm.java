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
 * short SO-DIMM of a notebook's, its edge keyed apart so neither goes in the other's slot.
 */
@ApiStatus.Experimental
public enum RamForm {
    DIMM,
    SO_DIMM
}
