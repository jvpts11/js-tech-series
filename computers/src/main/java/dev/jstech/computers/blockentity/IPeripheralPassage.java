/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import java.util.List;

/**
 * A block a peripheral cable's run passes through as if it were more of that cable, while it carries one: two Portable
 * Computational Interfaces docked carry the peripheral cable at the back of one to the cable at the back of the other.
 * The search for a peripheral's computer enters it as a cable, and leaves it where it leads.
 */
public interface IPeripheralPassage {

    /** Where it leads, as packed positions, while it carries a peripheral cable; none while it does not. */
    List<Long> passesTo();

    /** How far a run through it reaches, as the peripheral cable it carries does; 0 while it carries none. */
    int reach();
}
