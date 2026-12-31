/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.nix;

import dev.jstech.core.text.Text;
import java.util.List;

/**
 * What is wrong with a machine's configuration, as nixos-rebuild says it: the sentence, the place it is about, and the
 * names it may have been meant to be.
 *
 * @param also the other places it is about, each with the name of what stands there, for two things asking for one
 */
public record NixFault(Text says, NixSpot at, List<String> meant, List<Other> also) {

    public NixFault {
        meant = List.copyOf(meant);
        also = List.copyOf(also);
    }

    NixFault(final Text says, final NixSpot at) {
        this(says, at, List.of(), List.of());
    }

    NixFault(final Text says, final NixSpot at, final List<String> meant) {
        this(says, at, meant, List.of());
    }

    /** One of several things that cannot all be. */
    public record Other(String name, NixSpot at) {
    }
}
