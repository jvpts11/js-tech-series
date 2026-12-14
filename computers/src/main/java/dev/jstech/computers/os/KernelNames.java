/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os;

import dev.jstech.computers.hardware.Isas;
import java.util.List;

/**
 * What the systems met at a Unix prompt call their kernel and the processor under it.
 *
 * <p>Each family has words of its own for the same machine, and they are the first thing that tells one from
 * another at a glance: a Linux says {@code x86_64} where FreeBSD and UNIX name the maker's architecture, which in
 * this world is Velocion's {@code vel64} for a 64-bit processor and the Integra Architecture for the narrower
 * ones, {@code IA-32} and {@code IA-16}. They are gathered here because a boot log, a login banner, {@code uname}
 * and a system report all have to agree, and four places writing them out was how they would stop agreeing.
 */
public final class KernelNames {

    /** The Linux kernel these machines run, named after the mod so it is plainly this world's own. */
    public static final String LINUX_VERSION = "6.8-jsc";

    /** The kernel the by-hand install of Gentoo builds, which the system it installs runs from then on. */
    public static final String GENTOO_KERNEL = "6.11.5";

    /** The kernel package the by-hand install of Arch puts on, which the system it installs runs from then on. */
    public static final String ARCH_RELEASE = "6.11.5-arch1-1";

    /** The FreeBSD release these machines run. */
    public static final String FREEBSD_RELEASE = "14.1-RELEASE";

    /** The kernel configuration these machines are built from, the way FreeBSD names its own build. */
    public static final String FREEBSD_KERNEL_CONFIG = "GENERIC";

    /** The OpenBSD release these machines run, the one version of it there is. */
    public static final String OPENBSD_RELEASE = "7.5";

    /** OpenBSD's kernel configuration and the build of it these machines carry, as its boot names them. */
    public static final String OPENBSD_KERNEL_CONFIG = "GENERIC#79";

    /** The System V release these machines run, and the version of it, which that system reports apart. */
    public static final String SYSTEM_V_RELEASE = "3.2";
    public static final String SYSTEM_V_VERSION = "2";

    /** The release of wallace, Quince's kernel from Quince OS X on (computers/docs/design/quince.md). */
    public static final String WALLACE_RELEASE = "8.0.0";

    private KernelNames() {
    }

    /** The kernel's own name, which is what {@code uname} says with nothing asked of it. */
    public static String name(final Platform platform) {
        return switch (platform) {
            case FREEBSD -> "FreeBSD";
            case OPENBSD -> "OpenBSD";
            case UNIX -> "UNIX";
            case QUINCE -> "Wallace";
            default -> "Linux";
        };
    }

    /** The version of it these machines run. */
    public static String release(final Platform platform) {
        return switch (platform) {
            case FREEBSD -> FREEBSD_RELEASE;
            case OPENBSD -> OPENBSD_RELEASE;
            case UNIX -> SYSTEM_V_RELEASE;
            case QUINCE -> WALLACE_RELEASE;
            default -> LINUX_VERSION;
        };
    }

    /**
     * The kernel line a system report shows: FreeBSD names its build configuration after its release, where
     * a Linux just gives its version. The one place this is spelled out, so {@code uname -a} and a system
     * report can never drift apart on it.
     */
    public static String kernelLine(final Platform platform) {
        return kernelLine(platform, "");
    }

    /** The same, for a system of the distribution {@code distroId}, whose kernel may be one its install built. */
    public static String kernelLine(final Platform platform, final String distroId) {
        final String release = release(platform, distroId);
        return switch (platform) {
            case FREEBSD -> release + " " + FREEBSD_KERNEL_CONFIG;
            case OPENBSD -> release + " " + OPENBSD_KERNEL_CONFIG;
            default -> release;
        };
    }

    /**
     * The version a Frames system gives for itself, which is not a kernel with a name of its own the way a Unix
     * one is: the line a system report shows where a Unix system names its kernel.
     *
     * @param familyRank where the edition sits in the Frames line, counting from one
     */
    public static String frames(final int familyRank) {
        return switch (familyRank) {
            case 1 -> "Frames 4.00.950";
            case 2 -> "Frames NT 5.1";
            case 3 -> "Frames NT 6.1";
            // Frames 10 and Frames 11 report the same kernel version, as the real pair did.
            case 4, 5 -> "Frames NT 10.0";
            default -> "Frames";
        };
    }

    /**
     * What a system of that family calls the architecture of the processor of instruction set {@code isa}, that many
     * bits wide. Quince's name theirs after the instruction set, as the real ones did, and call an Integra processor
     * i386 whatever its width, as the first of them on Intel did; the others go by the width alone.
     */
    public static String architecture(final Platform platform, final int bits, final String isa) {
        if (platform != Platform.QUINCE) {
            return architecture(platform, bits);
        }
        if (Isas.M68K.id().equals(isa)) {
            return "m68k";
        }
        if (Isas.POWERPC.id().equals(isa)) {
            return "ppc";
        }
        return Isas.ARM64.id().equals(isa) ? "arm64" : "i386";
    }

    /** What a system of that family calls the architecture of a processor that many bits wide. */
    public static String architecture(final Platform platform, final int bits) {
        if (!platform.bsd() && platform != Platform.UNIX) {
            return bits >= 64 ? "x86_64" : "i686";
        }
        if (bits >= 64) {
            return "vel64";
        }
        // The BSDs never ran on anything narrower than 32 bits, so that is the narrowest they have a word for.
        return bits >= 32 || platform.bsd() ? "IA-32" : "IA-16";
    }

    /** What a system of that family calls the first terminal on the machine's own screen. */
    public static String terminal(final Platform platform) {
        return switch (platform) {
            case FREEBSD -> "ttyv0";
            case OPENBSD -> "ttyC0";
            case UNIX -> "console";
            case QUINCE -> "ttys000";
            default -> "tty1";
        };
    }

    /**
     * What a medium of that family starts a machine from, by the names that family gives them: a kernel and its
     * first filesystem on a Linux, the loader and the kernel on FreeBSD, the one file System V keeps at its root.
     */
    public static List<String> bootFiles(final Platform platform, final int familyRank) {
        return switch (platform) {
            case FREEBSD -> List.of("boot/loader", "boot/kernel/kernel");
            // OpenBSD's second-stage boot and its kernel, both at the root as the real one keeps them.
            case OPENBSD -> List.of("boot", "bsd");
            case UNIX -> List.of("unix");
            // Quince's classic systems start from the System Folder; the later ones from their EFI loader.
            case QUINCE -> QuinceFamily.classic(familyRank) ? List.of("System Folder/System", "System Folder/Seeker")
                    : List.of("System/Library/CoreServices/boot.efi");
            default -> List.of("boot/vmlinuz", "boot/initrd.img");
        };
    }

    /**
     * The version a system of the distribution {@code distroId} runs: a Gentoo or an Arch installed by hand runs the
     * kernel its install built, which its build and its boot loader named; every other one the release above.
     */
    public static String release(final Platform platform, final String distroId) {
        if (platform == Platform.LINUX) {
            switch (distroId) {
                case "gentoo" -> {
                    return GENTOO_KERNEL + "-gentoo";
                }
                case "arch" -> {
                    return ARCH_RELEASE;
                }
                default -> {
                    // The mod's own kernel, below.
                }
            }
        }
        return release(platform);
    }

    /** The three together, as a system report gives them: the name, the release, the architecture. */
    public static String kernel(final Platform platform, final int bits, final String isa) {
        return name(platform) + " " + release(platform) + " " + architecture(platform, bits, isa);
    }

    /** The same, for a system of the distribution {@code distroId}, whose release may be one it built. */
    public static String kernel(final Platform platform, final int bits, final String isa, final String distroId) {
        return name(platform) + " " + release(platform, distroId) + " " + architecture(platform, bits, isa);
    }

    /**
     * Everything {@code uname -a} says, in that family's own order.
     *
     * @param host the name the machine answers to
     */
    public static String everything(final Platform platform, final String host, final int bits, final String isa) {
        return everything(platform, host, bits, isa, "");
    }

    /** The same on a system of the distribution {@code distroId}, whose kernel may be one it built. */
    public static String everything(final Platform platform, final String host, final int bits, final String isa,
                                    final String distroId) {
        final String arch = architecture(platform, bits, isa);
        return switch (platform) {
            case QUINCE -> "Wallace " + host + " " + WALLACE_RELEASE + " Wallace Kernel Version " + WALLACE_RELEASE
                    + ": " + arch;
            case FREEBSD -> "FreeBSD " + host + " " + FREEBSD_RELEASE + " FreeBSD " + kernelLine(platform)
                    + " " + arch;
            // OpenBSD gives the system, the node, the release, the build and the machine.
            case OPENBSD -> "OpenBSD " + host + " " + OPENBSD_RELEASE + " " + OPENBSD_KERNEL_CONFIG + " " + arch;
            // System V gives the system, the node, the release, the version and the machine, and no more.
            case UNIX -> "UNIX " + host + " " + SYSTEM_V_RELEASE + " " + SYSTEM_V_VERSION + " " + arch;
            default -> "Linux " + host + " " + release(platform, distroId) + " #1 SMP " + arch + " GNU/Linux";
        };
    }
}
