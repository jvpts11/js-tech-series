/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.harbor;

import dev.jstech.core.text.Text;
import java.util.List;

/**
 * What became of a build, a push or a pull of an image: whether it was done, and the lines it says.
 *
 * @param ok    whether it was done
 * @param lines what it says, in order; why not, for one that was not done
 */
public record HarborSaid(boolean ok, List<Text> lines) {

    public HarborSaid {
        lines = List.copyOf(lines);
    }

    /** Done, saying {@code lines}. */
    public static HarborSaid yes(final List<Text> lines) {
        return new HarborSaid(true, lines);
    }

    /** Not done, for {@code why}. */
    public static HarborSaid no(final Text why) {
        return new HarborSaid(false, List.of(why));
    }
}
