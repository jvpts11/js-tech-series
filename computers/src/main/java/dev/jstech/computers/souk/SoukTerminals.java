/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.souk;

import dev.jstech.core.uuid.NetworkUuid;
import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.server.level.ServerLevel;

/**
 * The Crypto Shop Terminals a site's items may be collected at (computers/docs/design/teracoin.md, "OpenSouk"): those
 * on the site's own network, each by the name Shop Manager gave it. The shop tells OpenSouk which there are.
 */
public final class SoukTerminals {

    private static BiFunction<ServerLevel, NetworkUuid, List<String>> finder = (level, network) -> List.of();

    private SoukTerminals() {
    }

    /** How the terminals of a network are found, set once by the shop as the mod starts. */
    public static void findWith(final BiFunction<ServerLevel, NetworkUuid, List<String>> found) {
        finder = found;
    }

    /** The names of the terminals on {@code network}. */
    public static List<String> names(final ServerLevel level, final NetworkUuid network) {
        return finder.apply(level, network);
    }
}
