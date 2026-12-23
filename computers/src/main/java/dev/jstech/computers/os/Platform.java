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
import java.util.Set;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

/**
 * The OS platform (family) a computer runs, and the axis a program is gated on.
 *
 * <p>A program declares the set of platforms it supports; an OS declares the single platform it is.
 * A program installs and runs only on an OS whose platform is in that set. This is independent of the
 * hardware era: it is about binary/API compatibility (a program built for one platform family does not
 * run on another), not about how advanced the hardware is.
 *
 * <p>A program that runs on several lists them all, which is most of them: what a desktop program needs is a
 * desktop, and every family that has one can hold it.
 */
@ApiStatus.Experimental
public enum Platform implements IStableName {

    /** The MC-DOS command-line platform. */
    MC_DOS("mc_dos", "MC-DOS", false, false, MemoryShortfall.REFUSE),

    /** The MC-NET single-screen network platform. */
    MC_NET("mc_net", "MC-NET", false, false, MemoryShortfall.REFUSE),

    /** The Frames graphical desktop platform (Frames 95 to 12, and its Itanium editions). */
    FRAMES("frames", "Frames", false, false, MemoryShortfall.CRASH_PAGE),

    /** The Linux platform: every distribution on the Linux kernel (TTY, or a desktop environment on top). */
    LINUX("linux", "Linux", true, false, MemoryShortfall.END_HEAVIEST),

    /**
     * FreeBSD, which is a system and a platform both: one kernel, one base system and one ports tree, made in
     * one place. What is built for it is not what is built for Linux, however alike the two look at a prompt.
     */
    FREEBSD("freebsd", "FreeBSD", true, true, MemoryShortfall.END_HEAVIEST),

    /**
     * OpenBSD, the proactively secure Unix (computers/docs/design/operating-systems.md): like FreeBSD, a system and
     * a platform both, with a kernel, a base system and a ports tree of its own. What is built for FreeBSD is not
     * built for it, though the two take the same desktops.
     */
    OPENBSD("openbsd", "OpenBSD", true, true, MemoryShortfall.END_HEAVIEST),

    /**
     * NetBSD (computers/docs/design/operating-systems.md), the BSD that runs on every instruction set the mod has:
     * a kernel, a base system and pkgsrc of its own, the Flagstaff Foundation's. It takes the BSDs' desktops.
     */
    NETBSD("netbsd", "NetBSD", true, true, MemoryShortfall.END_HEAVIEST, true),

    /**
     * UNIX System V, the oldest of the families met at a Unix prompt and the only one a machine of the first age
     * runs. It takes its programs from media and from nowhere else, so what is built for it is its own.
     */
    UNIX("unix", "UNIX", true, false, MemoryShortfall.END_HEAVIEST),

    /**
     * Solarix, Sun Mesosystems' Unix and Prophet's after it bought Sun (computers/docs/design/operating-systems.md),
     * one version an era, on SPARC and on x86. What is built for it is its own: its packages, its desktops of each
     * date (OpenWindows, CDE, GNOME), its ZFS and its Zones.
     */
    SOLARIX("solarix", "Solarix", true, false, MemoryShortfall.END_HEAVIEST),

    /**
     * PK-UX, Pakard's Unix on the Itanic (computers/docs/design/operating-systems.md), one version an era, with CDE
     * in Pakard's palette; what is built for it is its own, installed with swinstall.
     */
    PK_UX("pk_ux", "PK-UX", true, false, MemoryShortfall.END_HEAVIEST),

    /**
     * Quince's systems (computers/docs/design/quince.md), from the Quince System of the first age to quinceOS: one
     * family, made in one place, whose programs are its own. The classic ones have no command line at all; the later
     * ones are met at a zsh prompt on a POSIX kernel, and still are not Unix to what is built for the others. Their
     * files hang from one root, which is what counts here.
     */
    QUINCE("quince", "Quince", true, false, MemoryShortfall.ASK_OR_REFUSE),

    /**
     * Droidix for PCs, Doodle's desktop system (computers/docs/design/operating-systems.md): the same apps as the
     * Droidix phones and tablets, from the one Droidix Store, on a Linux kernel the player never meets at a prompt.
     * What is built for the other families does not run on it, nor its apps on them. Its files hang from one root,
     * and its kernel ends the heaviest app in the background when memory runs short, as Android's does.
     */
    DROIDIX("droidix", "Droidix", true, false, MemoryShortfall.END_HEAVIEST),

    /**
     * NonStop OS, Pakard's fault-tolerant system for its Neverstop servers
     * (computers/docs/design/servers-and-racks.md): met at TACL, with an open-systems side whose files hang from one
     * root. It runs on the NS16200 and on nothing else, and nothing built for the other families runs on it.
     */
    NONSTOP("nonstop", "NonStop", true, false, MemoryShortfall.END_HEAVIEST);

    private final String serializedName;
    private final String label;
    /**
     * Whether this is one of the families met at a Unix prompt, whose media carry a shell script where the others
     * carry a setup program, and whose files sit under one root rather than on lettered drives.
     */
    private final boolean unixLike;
    /** Whether this is one of the BSDs, which format UFS or FFS and take the same desktops. */
    private final boolean bsd;
    /** What the family does when a program asks for more memory than is free. */
    private final MemoryShortfall shortfall;
    /**
     * Whether the family runs on machines of every era its instruction sets reach, past its own era's minimum: NetBSD,
     * the one system that brings any old or odd machine to life.
     */
    private final boolean everyEra;

    private static final StableNames<Platform> NAMES = StableNames.of(Platform.class);

    Platform(final String serializedName, final String label, final boolean unixLike, final boolean bsd,
             final MemoryShortfall shortfall) {
        this(serializedName, label, unixLike, bsd, shortfall, false);
    }

    Platform(final String serializedName, final String label, final boolean unixLike, final boolean bsd,
             final MemoryShortfall shortfall, final boolean everyEra) {
        this.serializedName = serializedName;
        this.label = label;
        this.unixLike = unixLike;
        this.bsd = bsd;
        this.shortfall = shortfall;
        this.everyEra = everyEra;
    }

    /** The family named {@code name}, or null when no family is. */
    public static @Nullable Platform byName(final @Nullable String name) {
        return NAMES.find(name);
    }

    /** Whether everything in that set is of those families, so what is made for it is made for them alone. */
    public static boolean onlyUnixLike(final Set<Platform> platforms) {
        return !platforms.isEmpty() && platforms.stream().allMatch(Platform::unixLike);
    }

    @Override
    public String serializedName() {
        return serializedName;
    }

    /** A human-readable name for tooltips and UI. */
    public String label() {
        return label;
    }

    /**
     * Whether this is one of the families met at a Unix prompt, whose media carry a shell script where the
     * others carry a setup program, and whose files sit under one root rather than on lettered drives.
     */
    public boolean unixLike() {
        return unixLike;
    }

    /** Whether this is one of the BSDs (FreeBSD, OpenBSD, NetBSD), which take the same desktops. */
    public boolean bsd() {
        return bsd;
    }

    /** What the family does when a program asks for more memory than is free. */
    public MemoryShortfall shortfall() {
        return shortfall;
    }

    /** Whether the family runs on machines of every era its instruction sets reach, as NetBSD does. */
    public boolean everyEra() {
        return everyEra;
    }
}
