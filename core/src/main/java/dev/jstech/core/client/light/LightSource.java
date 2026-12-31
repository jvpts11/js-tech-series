/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.light;

import dev.jstech.core.light.LightFall;
import net.minecraft.core.BlockPos;

/**
 * A source of light on the player's game.
 *
 * @param x        where it is, across
 * @param y        up
 * @param z        and along
 * @param level    its level, from 1 to 15, which says how far it lights
 * @param colour   its colour, {@code 0xRRGGBB}; white for none
 * @param strength how strong it is beside itself, 1 for the brightest lamp
 * @param glow     how big its glow is against its shape's, 0 for a source with none: a spotlight's lit place, a lamp,
 *                 whose glow flickers with it, or what dynamic light lays
 * @param kind     what it is to the game's own light
 */
record LightSource(int x, int y, int z, int level, int colour, double strength, double glow, Kind kind) {

    /** A source at {@code at} with no glow of its own, as strong as its level. */
    static LightSource bare(final BlockPos at, final int level, final int colour, final Kind kind) {
        return new LightSource(at.getX(), at.getY(), at.getZ(), level, colour, LightFall.strength(level), 0, kind);
    }

    /** What its light's way through the world depends on: everything but how strong it is. */
    Spot spot() {
        return new Spot(this.x, this.y, this.z, this.level, this.colour, this.kind);
    }

    /** What a source is to the game's own light. */
    enum Kind {
        /** A block or a lamp, which lights the game's world too. */
        FIXED,
        /** One of dynamic light's, which lights this game's copy of the world while it is there. */
        MOVING,
        /** One that shines a little and lights nothing the game counts. */
        FAINT
    }

    /** Where a source is, how far it lights and in what colour. */
    record Spot(int x, int y, int z, int level, int colour, Kind kind) {
    }
}
