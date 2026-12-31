/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os;

import dev.jstech.computers.os.fs.SystemLayout;
import org.jetbrains.annotations.Nullable;

/**
 * The processes a system starts for itself before any program a player runs, and the numbers it gives them.
 *
 * <p>On a Unix the first process is the system's init, number 1 on every Unix there has been: systemd on the
 * distributions that use it, and plain init on Gentoo, which comes up under OpenRC, on FreeBSD and on UNIX. On Frames
 * it is the System process, number 4 as on the real system, which the rest of the system cannot run without. The
 * services come after it, each at a number of its own that does not move while the machine runs, whatever else is
 * installed or stopped, the way a service started at boot keeps the number it started under. The programs a player
 * starts are numbered after all of them.
 */
public final class SystemProcesses {

    /** The number of the first process. */
    public static final int INIT_PID = 1;
    /** Where the first process's file is, on every Unix. */
    public static final String INIT_FILE = "/sbin/init";
    /** The number of Frames' System process. */
    public static final int FRAMES_SYSTEM_PID = 4;
    /** What Frames' System process is called. */
    public static final String FRAMES_SYSTEM_NAME = "System";
    /** What NonStop OS's first process is called: the monitor each processor runs. */
    public static final String NONSTOP_MONITOR = "monitor";

    /** Where the services are numbered from: past the kernel's own threads, as on a machine that has just come up. */
    private static final int FIRST_SERVICE_PID = 300;
    /** How far apart two services' numbers are, for the helpers each starts of its own. */
    private static final int SERVICE_STEP = 11;
    private static final String SERVICE_DIR = "/usr/sbin/";
    /* Where Frames keeps its own programs, its services among them. */
    private static final String FRAMES_DIR = "C:\\" + SystemLayout.SYSTEM_DIR + "\\System32\\";

    private SystemProcesses() {
    }

    /** The number of the service at {@code index} among every program that runs in the background. */
    public static int servicePid(final int index) {
        return FIRST_SERVICE_PID + Math.max(0, index) * SERVICE_STEP;
    }

    /** The place among the programs that run in the background of the service numbered {@code pid}, or -1. */
    public static int serviceIndex(final int pid) {
        final int past = pid - FIRST_SERVICE_PID;
        return past >= 0 && past % SERVICE_STEP == 0 ? past / SERVICE_STEP : -1;
    }

    /** The number of the first process of a {@code platform} system: Frames' System, or a Unix's init. */
    public static int firstPid(final Platform platform) {
        return platform == Platform.FRAMES ? FRAMES_SYSTEM_PID : INIT_PID;
    }

    /** What the first process is called on a {@code platform} system installing with {@code packages}. */
    public static String initName(final Platform platform, final PackageManagerKind packages) {
        if (platform == Platform.FRAMES) {
            return FRAMES_SYSTEM_NAME;
        }
        if (platform == Platform.NONSTOP) {
            return NONSTOP_MONITOR;
        }
        return platform == Platform.LINUX && !openRc(platform, packages) ? "systemd" : "init";
    }

    /**
     * Whether a {@code platform} system installing with {@code packages} comes up under OpenRC, as Gentoo does: its
     * services are OpenRC's to keep, by its own tools, and nothing of systemd is on it.
     */
    public static boolean openRc(@Nullable final Platform platform, final PackageManagerKind packages) {
        return platform == Platform.LINUX && packages == PackageManagerKind.EMERGE;
    }

    /** Where the first process's file is on a {@code platform} system: Frames' kernel, or a Unix's init. */
    public static String initFile(final Platform platform) {
        if (platform == Platform.NONSTOP) {
            return "/G/system/system/" + NONSTOP_MONITOR;
        }
        return platform == Platform.FRAMES ? FRAMES_DIR + "kernel.exe" : INIT_FILE;
    }

    /** Where a service run by {@code command} is installed. */
    public static String serviceFile(final String command) {
        return SERVICE_DIR + command;
    }

    /** Where a service run by {@code command} is installed on a {@code platform} system. */
    public static String serviceFile(final Platform platform, final String command) {
        return platform == Platform.FRAMES ? FRAMES_DIR + command + ".exe" : serviceFile(command);
    }
}
