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
 * What a system has to tell its owner, in the way of each (computers/docs/design/interface.md): the same notice on every
 * one of them, shot for the side-by-side with their mocks, and one with nothing to take up beside the one that has.
 */
public final class NoticeFacesClientTests {

    private static final String ASKS = """
            {from: "Network Manager", title: "Two computers have one name", body: "desk-main is also in the library.",
             opens: "jsc:network_manager", action: "Rename"}""";
    private static final String TELLS = """
            {title: "Low on memory", body: "Something may have to be closed. The Editor holds the most of it."}""";

    private NoticeFacesClientTests() {
    }

    /** The box of 95, the balloons of XP and 7, the cards of 10 and 11 and the pane of 12. */
    @ClientTest(timeoutTicks = 2_400)
    public static void frames_eachTellsANoticeInItsOwnWay(final ClientTestContext ctx) {
        DesktopShots.shoot(ctx, List.of(
                new Shot("95", of("frames_95", "", "legacy", ASKS)),
                new Shot("95-tells", of("frames_95", "", "legacy", TELLS)),
                new Shot("xp", of("frames_xp", "", "transition", ASKS)),
                new Shot("7", of("frames_7", "", "standard", ASKS)),
                new Shot("10", of("frames_10", "", "standard", ASKS)),
                new Shot("10-tells", of("frames_10", "", "standard", TELLS)),
                new Shot("11", of("frames_11", "", "advanced", ASKS)),
                new Shot("12", of("frames_12", "", "exa", ASKS)),
                new Shot("12-tells", of("frames_12", "", "exa", TELLS))));
    }

    /** CDE's box, GNOME 2's slip, the cards of GNOME, Plasma and Cinnamon, and Quince OS X's dark one. */
    @ClientTest(timeoutTicks = 2_400)
    public static void unix_eachTellsANoticeInItsOwnWay(final ClientTestContext ctx) {
        DesktopShots.shoot(ctx, List.of(
                new Shot("cde", of("solarix_9", "cde", "transition", ASKS)),
                new Shot("gnome2", of("solarix_9", "gnome", "transition", ASKS)),
                new Shot("gnome", of("fedora", "gnome", "advanced", ASKS)),
                new Shot("kde", of("fedora", "kde_plasma", "advanced", ASKS)),
                new Shot("cinnamon", of("linux_mint", "cinnamon", "standard", ASKS)),
                new Shot("cinnamon-exa", of("linux_mint", "cinnamon", "exa", ASKS)),
                new Shot("osx", of("quince_os_x", "", "transition", ASKS)),
                new Shot("os9", of("quince_os_9", "", "legacy", TELLS)),
                new Shot("droidix", of("droidix", "", "exa", ASKS)),
                new Shot("chromo", of("chromo_os", "", "standard", ASKS))));
    }

    private static String of(final String system, final String desktop, final String era, final String notice) {
        return "{system: \"jsc:" + system + "\"" + (desktop.isEmpty() ? "" : ", desktop: \"jsc:" + desktop + "\"")
                + ", era: \"" + era + "\", notices: [" + notice.replace("\n", " ") + "], notice_up: true}";
    }
}
