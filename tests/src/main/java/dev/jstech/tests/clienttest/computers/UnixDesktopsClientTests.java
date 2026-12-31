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
 * GNOME, KDE Plasma and Cinnamon (computers/docs/design/operating-systems.md) at each of their faces and under each
 * distribution's theme: the panel, the menu and what comes out of the panel, each drawn whole as a monitor shows it,
 * the way the manuals' pictures draw a machine. Shot for the side-by-side with their mocks.
 */
public final class UnixDesktopsClientTests {

    /* What a machine somebody uses has beside what comes with its system. */
    private static final String PROGRAMS = "programs:[\"jsc:messenger\",\"jsc:network_manager\",\"jsc:soundfoundry\","
            + "\"jsc:virtual_studio_code\",\"jsc:iqlengine\",\"jsc:chromo\",\"jsc:postie\",\"jsc:exceed\"],";
    private static final String TALK = "notices:[{title:\"Kai\",body:\"64, and the powered ones\","
            + "opens:\"jsc:messenger\"},{title:\"ai-1 is hot\",body:\"88 C for 6 minutes\","
            + "opens:\"jsc:network_manager\"},"
            + "{title:\"Updates\",body:\"3 security updates\",opens:\"\"}],";
    private static final String GNOME_WINDOWS = "windows:[{program:\"jsc:command_prompt\",x:318,y:146,w:182,h:104},"
            + "{program:\"jsc:files\",x:18,y:60,w:288,h:212,example:\"quarry\"}],";
    private static final String PLASMA_WINDOWS = "windows:[{program:\"jsc:fireferret\",x:40,y:60,w:260,h:180},"
            + "{program:\"jsc:files\",x:178,y:20,w:318,h:200,example:\"quarry\"}],";
    private static final String CINNAMON_WINDOWS =
            "windows:[{program:\"jsc:files\",x:194,y:30,w:306,h:216,example:\"quarry\"}],";

    private UnixDesktopsClientTests() {
    }

    /** GNOME by itself at its three ages, as its distributions dress it, and what its bar and its Overview open. */
    @ClientTest(timeoutTicks = 2_400)
    public static void gnome_isItselfAtEveryAgeAndWearsEachTheme(final ClientTestContext ctx) {
        DesktopShots.shoot(ctx, List.of(
                new Shot("standard", of("fedora", "gnome", "standard", "plain", GNOME_WINDOWS)),
                new Shot("advanced", of("fedora", "gnome", "advanced", "plain", GNOME_WINDOWS)),
                new Shot("exa", of("fedora", "gnome", "exa", "plain", GNOME_WINDOWS + TALK + "notice_up:1b,")),
                new Shot("ubuntu", of("ubuntu", "gnome", "standard", "", GNOME_WINDOWS + TALK + "notice_up:1b,")),
                new Shot("ubuntu-exa", of("ubuntu", "gnome", "exa", "", GNOME_WINDOWS)),
                new Shot("overview", of("fedora", "gnome", "advanced", "", GNOME_WINDOWS + "open:\"menu\",")),
                new Shot("overview-exa", of("fedora", "gnome", "exa", "", GNOME_WINDOWS + "open:\"menu\",")),
                new Shot("everything", of("ubuntu", "gnome", "standard", "", GNOME_WINDOWS + "open:\"everything\",")),
                new Shot("found", of("debian", "gnome", "advanced", "", GNOME_WINDOWS
                        + "open:\"menu\",typed:\"net\",")),
                new Shot("calendar", of("debian", "gnome", "advanced", "", GNOME_WINDOWS + TALK
                        + "open:\"calendar\",")),
                new Shot("quick", of("debian", "gnome", "advanced", "", GNOME_WINDOWS + "open:\"quick\",")),
                new Shot("quick-exa", of("arch", "gnome", "exa", "", GNOME_WINDOWS + "open:\"quick\",")),
                new Shot("nixos", of("nixos", "gnome", "advanced", "", GNOME_WINDOWS)),
                new Shot("solarix", of("solarix_11", "gnome", "standard", "", GNOME_WINDOWS))));
    }

    /** KDE Plasma by itself at its three ages, as its distributions dress it, and what its panel opens. */
    @ClientTest(timeoutTicks = 2_400)
    public static void plasma_isItselfAtEveryAgeAndWearsEachTheme(final ClientTestContext ctx) {
        DesktopShots.shoot(ctx, List.of(
                new Shot("standard", of("fedora", "kde_plasma", "standard", "plain", PLASMA_WINDOWS
                        + "open:\"menu\",")),
                new Shot("advanced", of("fedora", "kde_plasma", "advanced", "plain", PLASMA_WINDOWS
                        + "open:\"menu\",")),
                new Shot("exa", of("fedora", "kde_plasma", "exa", "plain", PLASMA_WINDOWS + "open:\"menu\",")),
                new Shot("oxygen", of("fedora", "kde_plasma", "advanced", "oxygen", PLASMA_WINDOWS)),
                new Shot("twilight", of("fedora", "kde_plasma", "advanced", "twilight", PLASMA_WINDOWS)),
                new Shot("nixos", of("nixos", "kde_plasma", "advanced", "", PLASMA_WINDOWS)),
                new Shot("gentoo", of("gentoo", "kde_plasma", "standard", "", PLASMA_WINDOWS)),
                new Shot("cachyos", of("cachyos", "kde_plasma", "advanced", "", PLASMA_WINDOWS
                        + "open:\"menu\",typed:\"net\",")),
                new Shot("arch", of("arch", "kde_plasma", "advanced", "", PLASMA_WINDOWS)),
                new Shot("ubuntu", of("ubuntu", "kde_plasma", "advanced", "", PLASMA_WINDOWS)),
                new Shot("notices", of("debian", "kde_plasma", "advanced", "", PLASMA_WINDOWS + TALK
                        + "open:\"notices\",")),
                new Shot("notice", of("fedora", "kde_plasma", "exa", "", PLASMA_WINDOWS + TALK
                        + "notice_up:1b,")),
                new Shot("calendar", of("openbsd", "kde_plasma", "standard", "", PLASMA_WINDOWS + TALK
                        + "open:\"calendar\",")),
                new Shot("status", of("freebsd", "kde_plasma", "standard", "", PLASMA_WINDOWS
                        + "open:\"status\","))));
    }

    /** Cinnamon by itself on Mint and on the Exa, as the other distributions dress it, and what its panel opens. */
    @ClientTest(timeoutTicks = 2_400)
    public static void cinnamon_isItselfAtEveryAgeAndWearsEachTheme(final ClientTestContext ctx) {
        DesktopShots.shoot(ctx, List.of(
                new Shot("mint", of("linux_mint", "cinnamon", "standard", "", CINNAMON_WINDOWS + "open:\"menu\",")),
                new Shot("mint-desk", of("linux_mint", "cinnamon", "standard", "", CINNAMON_WINDOWS)),
                new Shot("exa", of("linux_mint", "cinnamon", "exa", "", CINNAMON_WINDOWS + "open:\"menu\",")),
                new Shot("exa-desk", of("fedora", "cinnamon", "exa", "plain", CINNAMON_WINDOWS)),
                new Shot("plain", of("fedora", "cinnamon", "standard", "plain", CINNAMON_WINDOWS)),
                new Shot("ubuntu", of("ubuntu", "cinnamon", "standard", "", CINNAMON_WINDOWS)),
                new Shot("debian", of("debian", "cinnamon", "advanced", "", CINNAMON_WINDOWS
                        + "open:\"menu\",typed:\"net\",")),
                new Shot("notices", of("arch", "cinnamon", "standard", "", CINNAMON_WINDOWS + TALK
                        + "open:\"notices\",")),
                new Shot("notice", of("gentoo", "cinnamon", "standard", "", CINNAMON_WINDOWS + TALK
                        + "notice_up:1b,")),
                new Shot("calendar", of("linux_mint", "cinnamon", "standard", "", CINNAMON_WINDOWS + TALK
                        + "open:\"calendar\",")),
                new Shot("droidix-files", of("droidix", "droidix", "exa", "", CINNAMON_WINDOWS))));
    }

    /* A desktop of {@code system} on hardware of {@code era}, in the theme named, its system's own when none is. */
    private static String of(final String system, final String desktop, final String era, final String theme,
                             final String rest) {
        final String look = theme.isEmpty() ? "" : "look:\"" + theme + ";theme;-;-;-;-;-\",";
        return "{" + rest + PROGRAMS + look + "system:\"jsc:" + system + "\",desktop:\"jsc:" + desktop + "\",era:\""
                + era + "\"}";
    }
}
