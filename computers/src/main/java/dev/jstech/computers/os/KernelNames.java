/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os;

import dev.jstech.computers.hardware.Isas;
import dev.jstech.computers.os.nix.NixGenerations;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * What the systems met at a Unix prompt call their kernel and the processor under it.
 *
 * <p>Each family has words of its own for the same machine, and they are the first thing that tells one from
 * another at a glance: a Linux says {@code x86_64} where FreeBSD and UNIX name the maker's architecture, which in
 * this world is Velocion's {@code vel64} for a 64-bit processor and the Integra Architecture for the narrower
 * ones, {@code IA-32} and {@code IA-16}; Solarix names Sun's machine classes, NetBSD the port it was built for.
 * They are gathered here because a boot log, a login banner, {@code uname} and a system report all have to agree,
 * and four places writing them out was how they would stop agreeing. Each family is one row of a table.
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

    /** The NetBSD release these machines run, on whichever port the machine needs. */
    public static final String NETBSD_RELEASE = "10.1";

    /** NetBSD's kernel configuration, as its boot names it. */
    public static final String NETBSD_KERNEL_CONFIG = "GENERIC";

    /** The System V release these machines run, and the version of it, which that system reports apart. */
    public static final String SYSTEM_V_RELEASE = "3.2";
    public static final String SYSTEM_V_VERSION = "2";

    /** The release of wallace, Quince's kernel from Quince OS X on (computers/docs/design/quince.md). */
    public static final String WALLACE_RELEASE = "8.0.0";

    /** What Solarix's kernel calls itself, Sun's own name for the system under Solarix. */
    public static final String SOLARIX_KERNEL = "SolOS";

    /**
     * The release each system of a family whose kernel moved with the system runs, by the system's id: a Gentoo or an
     * Arch installed by hand runs the kernel its install built; CachyOS and NixOS a newer one than the rest; each
     * Solarix its SolOS; each PK-UX its own release.
     */
    private static final Map<String, String> SYSTEM_RELEASES = Map.ofEntries(
            Map.entry("gentoo", GENTOO_KERNEL + "-gentoo"), Map.entry("arch", ARCH_RELEASE),
            Map.entry("cachyos", NixGenerations.LINUX + "-cachyos"), Map.entry("nixos", NixGenerations.LINUX),
            Map.entry("solarix_2", "5.5.1"), Map.entry("solarix_8", "5.8"), Map.entry("solarix_9", "5.9"),
            Map.entry("solarix_10", "5.10"), Map.entry("solarix_11", "5.11"), Map.entry("solarix_11_4", "5.11"),
            Map.entry("pk_ux_11i_v1_5", "B.11.20"), Map.entry("pk_ux_11i_v2", "B.11.23"),
            Map.entry("pk_ux_11i_v3", "B.11.31"));

    /** The version each Solarix gives beside its release, the kernel's patch level, as {@code uname -v} says it. */
    private static final Map<String, String> SYSTEM_VERSIONS = Map.of(
            "solarix_2", "Generic", "solarix_8", "Generic_108528-29", "solarix_9", "Generic_118558-39",
            "solarix_10", "Generic_147147-26", "solarix_11", "11.0", "solarix_11_4", "11.4.0.15.0");

    /** The port NetBSD built for each instruction set, which is what it calls the machine. */
    private static final Map<String, String> NETBSD_PORTS = Map.ofEntries(
            Map.entry(Isas.X86.id(), "i386"), Map.entry(Isas.X86_64.id(), "amd64"),
            Map.entry(Isas.X86_64_APX.id(), "amd64"), Map.entry(Isas.M68K.id(), "mac68k"),
            Map.entry(Isas.POWERPC.id(), "macppc"), Map.entry(Isas.SPARC_V7.id(), "sparc"),
            Map.entry(Isas.SPARC_V8.id(), "sparc"), Map.entry(Isas.SPARC_V9.id(), "sparc64"),
            Map.entry(Isas.ARM32.id(), "evbarm"), Map.entry(Isas.ARM64.id(), "evbarm64"),
            Map.entry(Isas.ARMV9.id(), "evbarm64"), Map.entry(Isas.IA_64.id(), "ia64"));

    /* The kind of processor each NetBSD port is for, which counts the machines NetBSD has run on. */
    private static final Map<String, String> NETBSD_FAMILIES = Map.of("i386", "x86", "amd64", "x86", "mac68k",
            "m68k", "macppc", "powerpc", "sparc", "sparc", "sparc64", "sparc", "evbarm", "arm", "evbarm64", "arm",
            "ia64", "ia64");

    /** Sun's machine classes for a 64-bit SPARK: the UltraSPARKs, and the chip-multithreading designs after them. */
    private static final String SUN4U = "sun4u";
    private static final String SUN4V = "sun4v";
    private static final Set<String> SUN4V_DESIGNS = Set.of("niagara", "niagara_2", "s3", "s3_plus", "s4", "s5");

    /** A Linux that runs on another instruction set than the x86 says so in its own words. */
    private static final Map<String, String> LINUX_ARCHES = Map.of(
            Isas.IA_64.id(), "ia64", Isas.ARM64.id(), "aarch64", Isas.ARMV9.id(), "aarch64", Isas.ARM32.id(),
            "armv7l", Isas.SPARC_V7.id(), "sparc", Isas.SPARC_V8.id(), "sparc", Isas.SPARC_V9.id(), "sparc64",
            Isas.POWERPC.id(), "ppc", Isas.M68K.id(), "m68k");
    /** What FreeBSD calls the machine off the x86, and OpenBSD, which names each port after the machines it is for. */
    private static final Map<String, String> FREEBSD_ARCHES = Map.of(
            Isas.IA_64.id(), "ia64", Isas.ARM64.id(), "arm64", Isas.ARMV9.id(), "arm64", Isas.ARM32.id(), "armv7",
            Isas.SPARC_V9.id(), "sparc64", Isas.POWERPC.id(), "powerpc");
    private static final Map<String, String> OPENBSD_PORTS = Map.of(
            Isas.ARM64.id(), "arm64", Isas.ARMV9.id(), "arm64", Isas.ARM32.id(), "armv7", Isas.SPARC_V7.id(), "sparc",
            Isas.SPARC_V8.id(), "sparc", Isas.SPARC_V9.id(), "sparc64", Isas.POWERPC.id(), "macppc",
            Isas.M68K.id(), "mac68k");

    private static final Family LINUX = new Family("Linux", LINUX_VERSION, "", "tty1",
            rank -> List.of("boot/vmlinuz", "boot/initrd.img"), KernelNames::linuxArchitecture,
            (host, release, version, arch) -> "Linux " + host + " " + release + " #1 SMP " + arch + " GNU/Linux");

    private static final Map<Platform, Family> FAMILIES = new EnumMap<>(Map.of(
            Platform.LINUX, LINUX,
            Platform.FREEBSD, new Family("FreeBSD", FREEBSD_RELEASE, FREEBSD_KERNEL_CONFIG, "ttyv0",
                    rank -> List.of("boot/loader", "boot/kernel/kernel"),
                    (bits, isa) -> FREEBSD_ARCHES.getOrDefault(isa, bsdArchitecture(bits)),
                    (host, release, version, arch) -> "FreeBSD " + host + " " + release + " FreeBSD " + release + " "
                            + version + " " + arch),
            // OpenBSD's second-stage boot and its kernel, both at the root as the real one keeps them; it gives the
            // system, the node, the release, the build and the machine.
            Platform.OPENBSD, new Family("OpenBSD", OPENBSD_RELEASE, OPENBSD_KERNEL_CONFIG, "ttyC0",
                    rank -> List.of("boot", "bsd"),
                    (bits, isa) -> OPENBSD_PORTS.getOrDefault(isa, bsdArchitecture(bits)),
                    (host, release, version, arch) -> "OpenBSD " + host + " " + release + " " + version + " " + arch),
            // NetBSD keeps its kernel at the root as OpenBSD does, and names the port it was built for.
            Platform.NETBSD, new Family("NetBSD", NETBSD_RELEASE, NETBSD_KERNEL_CONFIG, "constty",
                    rank -> List.of("boot", "netbsd"), KernelNames::netBsdArchitecture,
                    (host, release, version, arch) -> "NetBSD " + host + " " + release + " NetBSD " + release + " ("
                            + version + ") " + arch),
            // System V gives the system, the node, the release, the version and the machine, and no more.
            Platform.UNIX, new Family("UNIX", SYSTEM_V_RELEASE, "", "console", rank -> List.of("unix"),
                    KernelNames::velocionArchitecture,
                    (host, release, version, arch) -> "UNIX " + host + " " + release + " " + SYSTEM_V_VERSION + " "
                            + arch),
            // Solarix gives its kernel, the node, the release, the patch level, the machine class and the processor.
            Platform.SOLARIX, new Family(SOLARIX_KERNEL, "5.11", "Generic", "console",
                    rank -> List.of("platform/kernel/unix", "kernel/genunix"), KernelNames::solarixMachine,
                    (host, release, version, arch) -> SOLARIX_KERNEL + " " + host + " " + release + " " + version
                            + " " + arch + " " + (arch.startsWith("sun4") ? "sparc" : "i386")),
            Platform.PK_UX, new Family("PK-UX", "B.11.31", "U", "console", rank -> List.of("stand/vmunix"),
                    (bits, isa) -> "ia64",
                    (host, release, version, arch) -> "PK-UX " + host + " " + release + " " + version + " " + arch
                            + " 2834567890"),
            // Quince's classic systems start from the System Folder; the later ones from their EFI loader.
            Platform.QUINCE, new Family("Wallace", WALLACE_RELEASE, "", "ttys000",
                    rank -> QuinceFamily.classic(rank) ? List.of("System Folder/System", "System Folder/Seeker")
                            : List.of("System/Library/CoreServices/boot.efi"), KernelNames::quinceArchitecture,
                    (host, release, version, arch) -> "Wallace " + host + " " + release + " Wallace Kernel Version "
                            + release + ": " + arch)));

    private KernelNames() {
    }

    /** The kernel's own name, which is what {@code uname} says with nothing asked of it. */
    public static String name(final Platform platform) {
        return family(platform).name();
    }

    /** The version of it these machines run. */
    public static String release(final Platform platform) {
        return family(platform).release();
    }

    /**
     * The version a system of {@code systemId} runs: a Gentoo or an Arch installed by hand runs the kernel its install
     * built, which its build and its boot loader named; each Solarix and each PK-UX its own; every other one its
     * family's release.
     */
    public static String release(final Platform platform, final String systemId) {
        return SYSTEM_RELEASES.getOrDefault(systemId, release(platform));
    }

    /**
     * The kernel line a system report shows: FreeBSD names its build configuration after its release, where a Linux
     * just gives its version. The one place this is spelled out, so {@code uname -a} and a system report can never
     * drift apart on it.
     */
    public static String kernelLine(final Platform platform) {
        return kernelLine(platform, "");
    }

    /** The same, for a system of {@code systemId}, whose kernel may be one its install built. */
    public static String kernelLine(final Platform platform, final String systemId) {
        final String version = version(platform, systemId);
        final String release = release(platform, systemId);
        return version.isEmpty() ? release : release + " " + version;
    }

    /** The patch level or build a system of {@code systemId} gives beside its release, as {@code uname -v} says. */
    public static String version(final Platform platform, final String systemId) {
        return SYSTEM_VERSIONS.getOrDefault(systemId, family(platform).config());
    }

    /**
     * The version a Frames system gives for itself, which is not a kernel with a name of its own the way a Unix one
     * is: the line a system report shows where a Unix system names its kernel.
     *
     * @param familyRank where the edition sits in the Frames line, counting from one
     */
    public static String frames(final int familyRank) {
        return switch (familyRank) {
            case 1 -> "Frames 4.00.950";
            case 2 -> "Frames NT 5.1";
            case 3 -> "Frames NT 6.1";
            // Frames 10, 11 and 12 report the same kernel version, as the real line did.
            case 4, 5, 6 -> "Frames NT 10.0";
            default -> "Frames";
        };
    }

    /**
     * The kind of processor NetBSD runs on a machine of instruction set {@code isa}: {@code x86}, {@code m68k},
     * {@code powerpc}, {@code sparc}, {@code arm} or {@code ia64}; the x86 for one it has no port for.
     */
    public static String netBsdFamily(final String isa) {
        return NETBSD_FAMILIES.getOrDefault(NETBSD_PORTS.getOrDefault(isa, "amd64"), "x86");
    }

    /** What a system of that family calls the architecture of the processor of instruction set {@code isa}. */
    public static String architecture(final Platform platform, final int bits, final String isa) {
        return family(platform).architecture().of(bits, isa);
    }

    /**
     * The same for a processor of the design {@code design}, a microarchitecture's id: Solarix puts Sun's
     * chip-multithreading processors, the Niagaras and the SPARK T line after them, in a machine class of their own,
     * sun4v, where every other UltraSPARK is sun4u. No other family tells two designs of one instruction set apart.
     */
    public static String architecture(final Platform platform, final int bits, final String isa,
                                      final String design) {
        final String named = architecture(platform, bits, isa);
        return platform == Platform.SOLARIX && SUN4U.equals(named) && SUN4V_DESIGNS.contains(design) ? SUN4V
                : named;
    }

    /** What a system of that family calls the architecture of a processor that many bits wide, on the x86 line. */
    public static String architecture(final Platform platform, final int bits) {
        return family(platform).architecture().of(bits, bits >= 64 ? Isas.X86_64.id() : Isas.X86.id());
    }

    /** What a system of that family calls the first terminal on the machine's own screen. */
    public static String terminal(final Platform platform) {
        return family(platform).terminal();
    }

    /**
     * What a medium of that family starts a machine from, by the names that family gives them: a kernel and its first
     * filesystem on a Linux, the loader and the kernel on FreeBSD, the one file System V keeps at its root.
     */
    public static List<String> bootFiles(final Platform platform, final int familyRank) {
        return family(platform).bootFiles().of(familyRank);
    }

    /** The three together, as a system report gives them: the name, the release, the architecture. */
    public static String kernel(final Platform platform, final int bits, final String isa) {
        return name(platform) + " " + release(platform) + " " + architecture(platform, bits, isa);
    }

    /** The same, for a system of {@code systemId}, whose release may be one it built. */
    public static String kernel(final Platform platform, final int bits, final String isa, final String systemId) {
        return name(platform) + " " + release(platform, systemId) + " " + architecture(platform, bits, isa);
    }

    /**
     * Everything {@code uname -a} says, in that family's own order.
     *
     * @param host the name the machine answers to
     */
    public static String everything(final Platform platform, final String host, final int bits, final String isa) {
        return everything(platform, host, bits, isa, "");
    }

    /** The same on a system of {@code systemId}, whose kernel may be one it built. */
    public static String everything(final Platform platform, final String host, final int bits, final String isa,
                                    final String systemId) {
        return everything(platform, host, bits, isa, systemId, "");
    }

    /** The same for a processor of the design {@code design}, which is what Solarix names its machine class by. */
    public static String everything(final Platform platform, final String host, final int bits, final String isa,
                                    final String systemId, final String design) {
        return family(platform).all().line(host, release(platform, systemId), version(platform, systemId),
                architecture(platform, bits, isa, design));
    }

    private static Family family(final Platform platform) {
        return FAMILIES.getOrDefault(platform, LINUX);
    }

    private static String linuxArchitecture(final int bits, final String isa) {
        final String own = LINUX_ARCHES.get(isa);
        return own != null ? own : bits >= 64 ? "x86_64" : "i686";
    }

    /** UNIX names Velocion's 64-bit architecture and the Integra Architecture for the narrower ones. */
    private static String velocionArchitecture(final int bits, final String isa) {
        if (bits >= 64) {
            return "vel64";
        }
        return bits >= 32 ? "IA-32" : "IA-16";
    }

    /** The BSDs' x86 never was narrower than 32 bits, so that is the narrowest they have a word for. */
    private static String bsdArchitecture(final int bits) {
        return bits >= 64 ? "vel64" : "IA-32";
    }

    private static String netBsdArchitecture(final int bits, final String isa) {
        final String port = NETBSD_PORTS.get(isa);
        return port != null ? port : bits >= 64 ? "amd64" : "i386";
    }

    /** Sun's machine class: sun4m for the SPARC V7 and V8 machines, sun4u for UltraSPARC, i86pc on the x86. */
    private static String solarixMachine(final int bits, final String isa) {
        if (Isas.SPARC_V9.id().equals(isa)) {
            return SUN4U;
        }
        if (Isas.SPARC_V8.id().equals(isa) || Isas.SPARC_V7.id().equals(isa)) {
            return "sun4m";
        }
        return "i86pc";
    }

    /**
     * Quince's systems name theirs after the instruction set, as the real ones did, and call an Integra processor
     * i386 whatever its width, as the first of them on Intel did.
     */
    private static String quinceArchitecture(final int bits, final String isa) {
        if (Isas.M68K.id().equals(isa)) {
            return "m68k";
        }
        if (Isas.POWERPC.id().equals(isa)) {
            return "ppc";
        }
        return Isas.ARM64.id().equals(isa) ? "arm64" : "i386";
    }

    /** How a family names a machine's processor from its width and instruction set. */
    @FunctionalInterface
    private interface IArchitecture {
        String of(int bits, String isa);
    }

    /** What a family starts a machine from, by where the system sits in its line. */
    @FunctionalInterface
    private interface IBootFiles {
        List<String> of(int familyRank);
    }

    /** The whole of {@code uname -a} in a family's own order. */
    @FunctionalInterface
    private interface IUnameAll {
        String line(String host, String release, String version, String arch);
    }

    /** One family's words for its kernel and its machine. */
    private record Family(String name, String release, String config, String terminal, IBootFiles bootFiles,
                          IArchitecture architecture, IUnameAll all) {
    }
}
