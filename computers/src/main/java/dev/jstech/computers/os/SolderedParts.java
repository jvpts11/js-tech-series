/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os;

import dev.jstech.core.text.Text;

/**
 * What a machine is built with that is no item in its seats, as its firmware and its system name it: a notebook's
 * board, processor, graphics and charger (computers/docs/design/new-parts.md). A name is empty for what the machine
 * has none of, or has as a part that comes out.
 *
 * @param board     its board
 * @param processor its processor
 * @param graphics  its graphics
 * @param supply    what powers it
 */
public record SolderedParts(Text board, Text processor, Text graphics, Text supply) {

    /** A machine with every part of it in a seat. */
    public static final SolderedParts NONE = new SolderedParts(Text.EMPTY, Text.EMPTY, Text.EMPTY, Text.EMPTY);
}
