/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable.app;

import dev.jstech.computers.operation.payload.portable.PortableProspectPayload;
import dev.jstech.computers.portable.PortableMaps;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

/**
 * The veins round a place as an app is told them (computers/docs/design/wireless.md): what the Prospecting app is
 * told, J's Core's world kit giving which way each lies and how strongly it shows and never where it is; the distance
 * is read off its strength, as a person holding the instrument would guess it.
 */
public final class NearVeins {

    private static final List<String> POINTS = List.of("N", "NE", "E", "SE", "S", "SW", "W", "NW");
    private static final float EIGHTH = 45.0F;
    private static final int BARS = 5;

    private NearVeins() {
    }

    /** The veins that read within {@code range} blocks of {@code at}, the nearest first. */
    public static List<IHandset.Vein> around(final ServerLevel level, final BlockPos at, final int range) {
        final List<IHandset.Vein> out = new ArrayList<>();
        for (final PortableProspectPayload.Vein vein : PortableMaps.veins(level, at)) {
            final int far = Math.max(1, Math.round((1.0F - vein.strength()) * PortableMaps.PROSPECT_RADIUS));
            if (far <= range) {
                out.add(new IHandset.Vein(vein.name().english(), far,
                        POINTS.get(Math.round(vein.bearing() / EIGHTH) % POINTS.size()),
                        Math.max(1, Math.min(BARS, Math.round(vein.strength() * BARS)))));
            }
        }
        out.sort(Comparator.comparingInt(IHandset.Vein::distance));
        return out;
    }
}
