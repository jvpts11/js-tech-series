/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.engine;

import dev.jstech.computers.os.SoftwareHouse;
import dev.jstech.computers.program.Programs;
import net.minecraft.resources.ResourceLocation;

/**
 * Who made each version of an engine, as its house changed hands (computers/docs/design/databases.md): Prophet
 * YourIQL was its own house's up to 5.0, Sun Mesosystems' from 5.1 (2008) and Prophet's from 5.5 (2010), as the
 * engine it parodies changed owners. Every other engine keeps the house its package names.
 */
public final class EngineOwners {

    /** The first version of YourIQL Sun Mesosystems sold. */
    public static final String SUN_SINCE = "5.1";
    /** The first version of YourIQL Prophet sold. */
    public static final String PROPHET_SINCE = "5.5";

    private EngineOwners() {
    }

    /** The house that made version {@code version} of the engine {@code program}, whose package names {@code house}. */
    public static SoftwareHouse ownerOf(final ResourceLocation program, final String version,
                                        final SoftwareHouse house) {
        if (!Programs.YOURIQL.equals(program) || version.isEmpty()) {
            return house;
        }
        if (EngineVersions.atLeast(version, PROPHET_SINCE)) {
            return SoftwareHouse.PROPHET;
        }
        return EngineVersions.atLeast(version, SUN_SINCE) ? SoftwareHouse.SUN_MESOSYSTEMS : SoftwareHouse.YOURIQL_AB;
    }
}
