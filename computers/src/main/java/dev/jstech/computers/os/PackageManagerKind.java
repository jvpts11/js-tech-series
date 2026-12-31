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
 * The package manager an operating system ships with: the command the player uses to install programs
 * and desktop environments from the network's mirror. {@link #NONE} means the OS installs programs from
 * physical install media instead (MC-DOS, the Frames editions).
 */
@ApiStatus.Experimental
public enum PackageManagerKind implements IStableName {

    /** No package manager: programs come from install media in a linked drive. */
    NONE("none", "", ""),

    /** Debian/Ubuntu-style {@code apt}. */
    APT("apt", "apt", "install"),

    /** Fedora-style {@code dnf}. */
    DNF("dnf", "dnf", "install"),

    /** Arch-style {@code pacman} ({@code pacman -S}). */
    PACMAN("pacman", "pacman", "-S"),

    /** Gentoo-style {@code emerge}, which compiles what it installs. */
    EMERGE("emerge", "emerge", ""),

    /** FreeBSD's {@code pkg}, which installs what the Mirror has already built. */
    PKG("pkg", "pkg", "install"),

    /**
     * OpenBSD's {@code pkg_add}, which installs what it is named with no verb before it; {@code pkg_info} lists
     * what is installed and {@code pkg_delete} takes a package off (computers/docs/design/operating-systems.md).
     */
    PKG_ADD("pkg_add", "pkg_add", ""),

    /**
     * The Frames package manager: every edition ships with it, so a player who never touches a Linux
     * distribution still installs software from the network Mirror instead of hunting install discs.
     */
    PCKMGR("pckmgr", "pckmgr", "install"),

    /**
     * Quince's {@code keg}, after Homebrew, from the Standard on: it brews what the network's Mirror serves into the
     * machine, and takes from nowhere else (computers/docs/design/quince.md).
     */
    KEG("keg", "keg", "install"),

    /**
     * NetBSD's pkgsrc, which builds a package from its source on whatever instruction set the machine has: {@code make
     * install} in the package's folder under {@code /usr/pkgsrc}, slower than a ready package
     * (computers/docs/design/operating-systems.md).
     */
    PKGSRC("pkgsrc", "make", "install"),

    /** Solarix's {@code pkgadd} up to Solarix 10, which adds a package from a device or a folder: {@code pkgadd -d}. */
    PKGADD("pkgadd", "pkgadd", "-d"),

    /** Prophet Solarix's Image Packaging System from Solarix 11: {@code pkg install}, with its boot environments. */
    IPS("ips", "pkg", "install"),

    /** PK-UX's Software Distributor: {@code swinstall -s} from a depot. */
    SWINSTALL("swinstall", "swinstall", "-s"),

    /** NixOS's Nix, which installs into a new generation of the system: {@code nix-env -iA}. */
    NIX("nix", "nix-env", "-iA"),

    /** The Droidix Store on a PC, met in its window alone: Droidix has no prompt to type a command at. */
    DROIDIX_STORE("droidix_store", "droidix-store", "install");

    private final String serializedName;
    private final String command;
    private final String installVerb;

    PackageManagerKind(final String serializedName, final String command, final String installVerb) {
        this.serializedName = serializedName;
        this.command = command;
        this.installVerb = installVerb;
    }

    @Override
    public String serializedName() {
        return serializedName;
    }

    /** The command word the player types ({@code apt}, {@code dnf}, ...), or {@code ""} for none. */
    public String command() {
        return command;
    }

    /** The install sub-verb ({@code install}, {@code -S}), or {@code ""} when the command installs directly. */
    public String installVerb() {
        return installVerb;
    }

    /** Whether this manager compiles packages from source (a real wait that scales with the CPU). */
    public boolean compilesFromSource() {
        return this == EMERGE;
    }
}
