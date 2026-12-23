/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.splash;

import dev.jstech.computers.api.client.BootSplashes;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/** The pictures the systems of other mods come up behind (computers/docs/design/api.md), by the ids they name. */
public final class BroughtSplashes {

    private static final Map<String, Drawn> DRAWN = new HashMap<>();

    private BroughtSplashes() {
    }

    /** Says what draws the picture of that id, and the colour it is mostly made of. */
    public static void register(final ResourceLocation id, final int ground, final BootSplashes.ISplash splash) {
        DRAWN.put(id.toString(), new Drawn(ground, splash));
    }

    /** The picture a system names, or null when it names none or nothing draws it. */
    @Nullable
    public static Drawn of(final String named) {
        return named.isEmpty() ? null : DRAWN.get(named);
    }

    /** A picture: the colour it is mostly made of, and what draws it. */
    public record Drawn(int ground, BootSplashes.ISplash splash) {
    }
}
