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
 * The settings of every system (computers/docs/design/interface.md), each found its own way: a folder of icons and its
 * windows of tabs, categories, a list beside the page. Shot for the side-by-side with their mocks.
 */
public final class SettingsFacesClientTests {

    private static final String SETTINGS = "settings";

    private SettingsFacesClientTests() {
    }

    /** Frames from 95 to 12, and the windows the oldest open each thing in. */
    @ClientTest(timeoutTicks = 2_400)
    public static void frames_eachHasItsOwnWayToTheSameSettings(final ClientTestContext ctx) {
        DesktopShots.shoot(ctx, List.of(
                new Shot("95", of("frames_95", "legacy", window(SETTINGS, "", 14, 10, 300, 196)
                        + window("settings/display", "background", 238, 44, 250, 264))),
                new Shot("95-effects", of("frames_95", "legacy",
                        window("settings/display", "effects", 14, 30, 236, 250)
                                + window("system_properties", "", 256, 30, 250, 228))),
                new Shot("xp", of("frames_xp", "transition", window(SETTINGS, "", 8, 8, 400, 280)
                        + window("system_properties", "", 226, 56, 270, 246))),
                new Shot("xp-look", of("frames_xp", "transition",
                        window("settings/look", "background", 8, 20, 250, 270)
                                + window("system_properties", "remote", 262, 40, 246, 240))),
                new Shot("7", of("frames_7", "standard", window(SETTINGS, "", 14, 10, 388, 266))),
                new Shot("7-system", of("frames_7", "standard", window(SETTINGS, "system", 40, 20, 388, 266))),
                new Shot("10", of("frames_10", "standard", window(SETTINGS, "", 26, 12, 460, 294))),
                new Shot("10-display", of("frames_10", "standard", window(SETTINGS, "display", 26, 12, 460, 294))),
                new Shot("11", of("frames_11", "advanced", window(SETTINGS, "look", 26, 8, 460, 302))),
                new Shot("11-sound", of("frames_11", "advanced", window(SETTINGS, "sound", 26, 8, 460, 302))),
                new Shot("12", of("frames_12", "exa", window(SETTINGS, "", 26, 8, 460, 302))),
                new Shot("12-system", of("frames_12", "exa", window(SETTINGS, "system", 26, 8, 460, 302)))));
    }

    /** GNOME, KDE and Cinnamon, the page their themes are picked on among theirs, and Droidix and ChromoOS. */
    @ClientTest(timeoutTicks = 2_400)
    public static void unix_eachHasItsOwnWayToTheSameSettings(final ClientTestContext ctx) {
        final String gnome = window(SETTINGS, "look", 20, 24, 472, 306);
        DesktopShots.shoot(ctx, List.of(
                new Shot("gnome", of("fedora", "gnome", "advanced", gnome)),
                new Shot("gnome-sound", of("fedora", "gnome", "standard",
                        window(SETTINGS, "sound", 20, 24, 472, 306))),
                new Shot("gnome-exa", of("fedora", "gnome", "exa", gnome)),
                new Shot("kde", of("fedora", "kde_plasma", "standard", window(SETTINGS, "look", 12, 5, 488, 304))),
                new Shot("kde-colours", of("fedora", "kde_plasma", "advanced",
                        window(SETTINGS, "colours", 12, 5, 488, 304))),
                new Shot("kde-display", of("fedora", "kde_plasma", "exa",
                        window(SETTINGS, "display", 12, 5, 488, 304))),
                new Shot("cinnamon", of("linux_mint", "cinnamon", "standard",
                        window(SETTINGS, "", 56, 10, 400, 298))),
                new Shot("cinnamon-themes", of("linux_mint", "cinnamon", "standard",
                        window(SETTINGS, "look", 34, 8, 444, 302))),
                new Shot("cinnamon-exa", of("linux_mint", "cinnamon", "exa", window(SETTINGS, "", 56, 10, 400, 298))),
                new Shot("droidix", of("droidix", "exa", window(SETTINGS, "background", 36, 20, 440, 282))),
                new Shot("chromo", of("chromo_os", "standard", window(SETTINGS, "about_chromo", 70, 20, 356, 250))),
                new Shot("gnome-legacy", of("debian", "gnome", "legacy",
                        window(SETTINGS, "sound", 20, 10, 460, 290))),
                new Shot("kde-transition", of("debian", "kde_plasma", "transition",
                        window(SETTINGS, "display", 12, 5, 488, 304)))));
    }

    /**
     * Quince OS 9's control panels, System Preferences and quinceOS's System Settings. Quince's desktops open a third
     * larger than the others, so their glass holds fewer units and their windows are cut to it.
     */
    @ClientTest(timeoutTicks = 2_400)
    public static void quince_eachHasItsOwnWayToTheSameSettings(final ClientTestContext ctx) {
        DesktopShots.shoot(ctx, List.of(
                new Shot("os9", of("quince_os_9", "legacy", window(SETTINGS, "", 6, 20, 214, 206)
                        + window("settings/look", "background", 84, 40, 294, 200))),
                new Shot("osx", of("quince_os_x", "transition", window(SETTINGS, "", 8, 18, 366, 200))),
                new Shot("osx-sound", of("quince_os_x", "transition", window(SETTINGS, "sound", 8, 18, 366, 200))),
                new Shot("quinceos", of("quinceos", "advanced", window(SETTINGS, "sound", 14, 18, 356, 200))),
                new Shot("quinceos-30", of("quinceos_30", "exa", window(SETTINGS, "system", 14, 18, 356, 200)))));
    }

    /* A window of the settings on a page of them, filled with what the example machine of the era says. */
    private static String window(final String program, final String page, final int x, final int y, final int w,
                                 final int h) {
        return "{program:\"jsc:" + program + "\",x:" + x + ",y:" + y + ",w:" + w + ",h:" + h
                + ",example:\"machine\"" + (page.isEmpty() ? "" : ",page:\"" + page + "\"") + "},";
    }

    /* The desktop of a system that comes with one, which goes by the system's own name. */
    private static String of(final String system, final String era, final String windows) {
        return of(system, system, era, windows);
    }

    private static String of(final String system, final String desktop, final String era, final String windows) {
        return "{programs:[\"jsc:messenger\",\"jsc:network_manager\",\"jsc:paint\",\"jsc:postie\"],windows:["
                + windows.substring(0, windows.length() - 1) + "],system:\"jsc:" + system + "\",desktop:\"jsc:"
                + desktop + "\",era:\"" + era + "\"}";
    }
}
