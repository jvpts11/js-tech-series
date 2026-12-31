/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os;

import dev.jstech.core.id.IStableName;
import dev.jstech.core.id.StableNames;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * The sessions a Linux greeter offers when more than one desktop is installed, and which greeter it is. A session is a
 * desktop and one of its ways of running ({@code jsc:kde_plasma|1}, Plasma on Wayland), and the greeter remembers the
 * last one logged into. Linux Mint greets with LightDM, Ubuntu, Debian and Fedora with GDM, and a system on KDE with
 * SDDM (computers/docs/design/operating-systems.md).
 */
public final class GreeterSessions {

    /** What stands between a session's desktop and its way of running. */
    public static final char SEPARATOR = '|';

    /* The greeter each system greets with, by its id; one missing here greets as its desktops say. */
    private static final Map<String, Greeter> BY_SYSTEM = Map.of("jsc:linux_mint", Greeter.LIGHTDM,
            "jsc:ubuntu", Greeter.GDM, "jsc:debian", Greeter.GDM, "jsc:fedora", Greeter.GDM,
            "jsc:nixos", Greeter.GDM, "jsc:cachyos", Greeter.SDDM, "jsc:droidix", Greeter.DROIDIX);
    /* The desktops with more than one way of running, and how many: Plasma and GNOME on X11 and on Wayland. */
    private static final Map<String, Integer> WAYS = Map.of("jsc:kde_plasma", 2, "jsc:gnome", 2);
    private static final String KDE = "jsc:kde_plasma";
    private static final StableNames<Greeter> NAMES = StableNames.of(Greeter.class);

    private GreeterSessions() {
    }

    /** The session of {@code desktopId} run its {@code way}. */
    public static String key(final String desktopId, final int way) {
        return desktopId + SEPARATOR + way;
    }

    /** The desktop a session runs, or empty for none. */
    public static String desktopIdOf(final String session) {
        if (session == null || session.isEmpty()) {
            return "";
        }
        final int at = session.indexOf(SEPARATOR);
        return at < 0 ? session : session.substring(0, at);
    }

    /** The way a session runs its desktop, 0 for its first. */
    public static int wayOf(final String session) {
        final int at = session == null ? -1 : session.indexOf(SEPARATOR);
        if (at < 0) {
            return 0;
        }
        try {
            return Math.max(0, Integer.parseInt(session.substring(at + 1)));
        } catch (final NumberFormatException e) {
            return 0;
        }
    }

    /** How many ways that desktop runs. */
    public static int waysOf(final String desktopId) {
        return WAYS.getOrDefault(desktopId, 1);
    }

    /** Every session the installed desktops give, desktop by desktop, each way in order. */
    public static List<String> sessionsOf(final List<String> desktopIds) {
        final List<String> out = new ArrayList<>();
        for (final String desktop : desktopIds) {
            for (int way = 0; way < waysOf(desktop); way++) {
                out.add(key(desktop, way));
            }
        }
        return out;
    }

    /** Whether a greeter comes up at all: only when there is more than one desktop to choose between. */
    public static boolean greets(final List<String> desktopIds) {
        return desktopIds.size() > 1;
    }

    /**
     * Whether that system has whoever comes sign in at every start, though it has the one desktop, its own: Droidix,
     * as its phones have them unlock.
     */
    public static boolean asksAlways(final String systemId) {
        return BY_SYSTEM.get(systemId) == Greeter.DROIDIX;
    }

    /** The greeter of that name; GDM for a name none has. */
    public static Greeter greeterNamed(final String name) {
        return NAMES.byName(name, Greeter.GDM);
    }

    /** The greeter {@code systemId} greets with, among those desktops. */
    public static Greeter greeterOf(final String systemId, final List<String> desktopIds) {
        final Greeter own = BY_SYSTEM.get(systemId);
        if (own != null) {
            return own;
        }
        return desktopIds.contains(KDE) ? Greeter.SDDM : Greeter.GDM;
    }

    /** The greeters, each as its system drew it. */
    public enum Greeter implements IStableName {
        /** LightDM with Mint's slick greeter: the user's box over the wallpaper, the session behind a button. */
        LIGHTDM("lightdm"),
        /** GDM: the user in the middle of a dark ground, the session behind the gear. */
        GDM("gdm"),
        /** SDDM in Breeze: the clock, the user, the power buttons, the session at the foot. */
        SDDM("sddm"),
        /** Droidix's own on the PC: the hour large over the wallpaper, and a pane of glass to sign in on. */
        DROIDIX("droidix");

        private final String serializedName;

        Greeter(final String serializedName) {
            this.serializedName = serializedName;
        }

        @Override
        public String serializedName() {
            return serializedName;
        }
    }
}
