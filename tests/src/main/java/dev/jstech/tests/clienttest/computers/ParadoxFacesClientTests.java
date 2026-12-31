/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.clienttest.computers.DesktopShots.Shot;
import java.util.List;

/**
 * Every kind of diagram of Visual Paradox (computers/docs/design/programs.md), on the system its mock was drawn on,
 * shot for the side-by-side with it.
 */
public final class ParadoxFacesClientTests {

    private static final String PARADOX = "jsc:visual_paradox";

    private ParadoxFacesClientTests() {
    }

    /** The first page, and plans of production drawn, picked, at work and compared. */
    @ClientTest(timeoutTicks = 2_400)
    public static void paradox_drawsPlansOfProduction(final ClientTestContext ctx) {
        DesktopShots.shoot(ctx, List.of(
                new Shot("start", of("frames_11", "advanced", whole("start"))),
                new Shot("bookshop", of("frames_xp", "transition", window("bookshop", 4, 3, 504, 307))),
                new Shot("plan", of("frames_11", "advanced", whole("shop,railway"))),
                new Shot("step", of("frames_11", "advanced", whole("shop,railway,have,pick.1"))),
                new Shot("live", of("fedora", "kde_plasma", "standard", whole("railway,live"))),
                new Shot("ways", of("linux_mint", "cinnamon", "standard", whole("railway,ways")))));
    }

    /** A database, automation, a program's classes, a network with a cable cut and a server room. */
    @ClientTest(timeoutTicks = 2_400)
    public static void paradox_drawsTheOtherDiagrams(final ClientTestContext ctx) {
        DesktopShots.shoot(ctx, List.of(
                new Shot("tables", of("frames_10", "standard", whole("railway,shop,pick.4,column.2"))),
                new Shot("automation", of("frames_10", "standard", whole("railway,night,try"))),
                new Shot("classes", of("linux_mint", "cinnamon", "standard", whole("night,greenhouse,files,pick.2"))),
                new Shot("network", of("frames_11", "advanced", whole("railway,network,cut"))),
                new Shot("network-whole", of("frames_11", "advanced", whole("network"))),
                new Shot("hall", of("quince_os_x", "transition", window("network,hall", 4, 16, 504, 292)))));
    }

    private static String whole(final String shown) {
        return window(shown, 4, 3, 504, 311);
    }

    private static String window(final String shown, final int x, final int y, final int w, final int h) {
        return "{program:\"" + PARADOX + "\",x:" + x + ",y:" + y + ",w:" + w + ",h:" + h + ",example:\"" + shown
                + "\"}";
    }

    /* The desktop of a system that comes with one, which goes by the system's own name. */
    private static String of(final String system, final String era, final String window) {
        return of(system, system, era, window);
    }

    private static String of(final String system, final String desktop, final String era, final String window) {
        return "{programs:[\"" + PARADOX + "\"],windows:[" + window + "],system:\"jsc:" + system
                + "\",desktop:\"jsc:" + desktop + "\",era:\"" + era + "\"}";
    }
}
