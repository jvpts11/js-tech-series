/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.host.IHostAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import org.jetbrains.annotations.Nullable;

/**
 * The remote sessions' desktops drawn in windows now (computers/docs/design/programs.md), so what a far machine
 * answers reaches its own desktop and not the one around it.
 */
public final class EmbeddedDesktops {

    private static final List<EmbeddedDesktop> OPEN = new ArrayList<>();

    private EmbeddedDesktops() {
    }

    static void add(final EmbeddedDesktop desktop) {
        OPEN.add(desktop);
    }

    static void remove(final EmbeddedDesktop desktop) {
        OPEN.remove(desktop);
    }

    /** The desktop in a window of the machine at {@code host}, if one is open. */
    @Nullable
    static EmbeddedDesktop forHost(final IHostAddress host) {
        for (final EmbeddedDesktop desktop : OPEN) {
            if (desktop.host().equals(host)) {
                return desktop;
            }
        }
        return null;
    }

    /**
     * Hands what the machine at {@code host} answered to its desktop in a window, with that desktop up; false when no
     * such desktop is open, for the answer to go to the desktop that is up as before.
     */
    static boolean deliver(final IHostAddress host, final Consumer<DesktopState> delivery) {
        final EmbeddedDesktop desktop = forHost(host);
        if (desktop == null) {
            return false;
        }
        desktop.asActive(() -> delivery.accept(desktop.state()));
        return true;
    }

    /** The machines whose desktops are up: {@code shown}'s, and every one in a window. */
    static List<IHostAddress> shownWith(final IHostAddress shown) {
        final List<IHostAddress> out = new ArrayList<>();
        out.add(shown);
        for (final EmbeddedDesktop desktop : OPEN) {
            out.add(desktop.host());
        }
        return out;
    }

    /** Puts away every desktop in a window, as the player leaves a world. */
    public static void forgetAll() {
        for (final EmbeddedDesktop desktop : List.copyOf(OPEN)) {
            desktop.close();
        }
    }
}
