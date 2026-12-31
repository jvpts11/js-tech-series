/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mainframe;

import org.jetbrains.annotations.Nullable;

/**
 * The origin block of a cabinet modules dock on along its sides: a Mainframe's, a Subframe's or a WAN Gateway
 * Computer's (computers/docs/design/computers.md).
 */
public interface IModuleCabinet {

    /** The widest any cabinet stands out on one side of its origin, in blocks: the WAN Gateway Computer's left. */
    int WIDEST = 2;

    /** The style of the modules that dock on its sides, or null for one that takes none. */
    @Nullable
    MainframeStyle moduleStyle();

    /** How many blocks it stands out on {@code side} of its origin: the row of modules there starts past them. */
    int blocksOut(MainframeSide side);
}
