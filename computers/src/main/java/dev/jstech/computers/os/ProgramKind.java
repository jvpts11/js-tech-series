/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os;

import dev.jstech.core.id.IStableName;
import org.jetbrains.annotations.ApiStatus;

/**
 * Classification of a program by how it runs.
 *
 * <p>This is a description of the program's shape, not a gate: what a program can install and run on
 * is decided by the platforms and hardware minimums it declares (see {@link ProgramSpec} and
 * {@link OsGating}). Typically an {@link #APP} lists only desktop platforms while a {@link #SERVICE}
 * lists every platform, but that is the declaration's job, not this enum's.
 */
@ApiStatus.Experimental
public enum ProgramKind implements IStableName {
    /** Foreground graphical application that opens windows (normally declared for desktop platforms). */
    APP("app"),
    /** Headless background service (normally declared for every platform). */
    SERVICE("service"),
    /** Headless core with an optional graphical panel where the platform provides a desktop. */
    HYBRID("hybrid"),
    /**
     * A desktop environment package (KDE Plasma, GNOME, Cinnamon): installing it turns a TTY-only Linux into
     * a graphical desktop. The matching {@link DesktopEnvironmentDef} describes the chrome it brings.
     */
    DESKTOP_ENVIRONMENT("desktop_environment"),

    /**
     * An operating space package: what a network system shows on the glass instead of a bare prompt.
     *
     * <p>The same relationship a Linux has with its desktop, for a machine that has no desktop. MC-NET ships
     * with one; uninstall it and the machine is a terminal and nothing else; install another and that one
     * draws. The matching {@link OperatingSpaceDef} names it, and the screen itself is registered on the
     * client, so an add-on writes a whole way of working the network rather than a theme over ours.
     */
    OPERATING_SPACE("operating_space"),

    /**
     * A Network Operations Engine: the software a Mainframe runs to plan its network's work. It runs in the
     * background like a service, on the Mainframe, and the matching {@code EngineDef} says what engine it is.
     */
    NETWORK_ENGINE("network_engine");

    private final String serializedName;

    ProgramKind(final String serializedName) {
        this.serializedName = serializedName;
    }

    @Override
    public String serializedName() {
        return serializedName;
    }

    /** Whether it runs headless in the background, with no window of its own: a service or an engine. */
    public boolean runsInBackground() {
        return this == SERVICE || this == NETWORK_ENGINE;
    }

    /**
     * Whether a desktop gives it a launcher: an app, and a hybrid, whose panel would otherwise never open. The server
     * listing a machine's programs and the desktop building its launchers both ask this, so they never disagree.
     */
    public boolean launchedFromDesktop() {
        return this == APP || this == HYBRID;
    }
}
