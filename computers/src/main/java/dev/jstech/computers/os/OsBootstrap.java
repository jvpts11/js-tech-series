/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os;

import dev.jstech.computers.hardware.IsaTranslators;
import dev.jstech.computers.hardware.Isas;
import dev.jstech.computers.os.boot.BootSplash;
import dev.jstech.computers.os.install.InstallerStyle;
import dev.jstech.computers.os.player.PlayerSystem;
import dev.jstech.computers.sigma.blazar.ReadySite;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;

import static dev.jstech.core.jstechseries.tier.HardwareEra.ADVANCED;
import static dev.jstech.core.jstechseries.tier.HardwareEra.LEGACY;
import static dev.jstech.core.jstechseries.tier.HardwareEra.STANDARD;
import static dev.jstech.core.jstechseries.tier.HardwareEra.TRANSITION;
import static dev.jstech.core.jstechseries.tier.HardwareEra.VINTAGE;
import dev.jstech.computers.api.ComputersRegisterEvent;
import dev.jstech.computers.api.JsComputersApi;
import dev.jstech.computers.engine.NetworkEngines;
import dev.jstech.computers.engine.YourIqlEngine;
import dev.jstech.computers.engine.nextgre.NextgreEngine;
import dev.jstech.computers.engine.prophet.ProphetEngine;

import java.util.Optional;

/**
 * The kernels, operating systems, desktops and programs the mod brings of its own.
 *
 * <p>Every one of them is added the way an addon adds one, by listening for the same event, so the way in
 * is the one that is tried every time the game starts rather than a path only addons take.
 */
public final class OsBootstrap {

    private OsBootstrap() {}

    /** Hands the mod's bus what this adds, once, from the mod's constructor. */
    public static void listen(final IEventBus modBus) {
        modBus.addListener(ComputersRegisterEvent.class, OsBootstrap::onRegister);
    }

    public static void onRegister(final ComputersRegisterEvent event) {
        registerBuiltins();
    }

    // Built-in registrations

    static void registerBuiltins() {
        registerKernels();
        registerOses();
        registerDesktops();
        registerSpaces();
        registerPrograms();
        // The engine every Mainframe ships with, whose package is the Midsoft IQL Server program above.
        JsComputersApi.registerEngine(NetworkEngines.MIDSOFT_IQL_SERVER);
        // NextgreIQL, which plans with a planner of its own; Prophet YourIQL, the light one, its features by version;
        // the Prophet Database, which holds declared states.
        NetworkEngines.register(new NextgreEngine());
        NetworkEngines.register(new YourIqlEngine());
        NetworkEngines.register(new ProphetEngine());
    }

    /**
     * The built-in kernels. A static list (built eagerly) so both the runtime registration and datagen read
     * from one source. dos = MS-DOS 2.0+ (real directories); win9x = cooperative; nt = preemptive (XP to 11);
     * net_min = the minimal network kernel with no scheduler or filesystem.
     */
    private static final List<KernelDef> BUILTIN_KERNELS = List.of(
            new KernelDef(rl("dos"), SchedulerKind.NONE, FilesystemKind.HIERARCHICAL, ShellFamily.DOS),
            new KernelDef(rl("win9x"), SchedulerKind.COOPERATIVE, FilesystemKind.HIERARCHICAL, ShellFamily.DOS),
            new KernelDef(rl("nt"), SchedulerKind.PREEMPTIVE, FilesystemKind.HIERARCHICAL, ShellFamily.DOS),
            /*
             * The network kernel: one task at a time, and a flat store of files with no folders in it. Flat
             * rather than none, because a network appliance that cannot keep a file cannot keep the pattern
             * that teaches its network a recipe, nor the file that starts itself. Flat rather than a tree,
             * because a bag of files beside a GUI that is the whole network is what this machine is, where
             * MC-DOS of the same age is a personal computer with folders.
             */
            new KernelDef(rl("net_min"), SchedulerKind.NONE, FilesystemKind.FLAT, ShellFamily.NET),
            /*
             * The Linux kernel: preemptive, a single rooted hierarchical filesystem, and POSIX shell syntax.
             * Public through the addon API, so any add-on distribution built on it speaks bash for free.
             */
            new KernelDef(rl("linux"), SchedulerKind.PREEMPTIVE, FilesystemKind.HIERARCHICAL, ShellFamily.POSIX),
            /*
             * FreeBSD's own kernel. To a player at a prompt it reads the same as the one above, and that is
             * the whole of what they share: nothing built for one runs on the other.
             */
            new KernelDef(rl("freebsd"), SchedulerKind.PREEMPTIVE, FilesystemKind.HIERARCHICAL, ShellFamily.POSIX),
            // OpenBSD's own, as FreeBSD's is: alike at a prompt, and nothing built for another runs on it.
            new KernelDef(rl("openbsd"), SchedulerKind.PREEMPTIVE, FilesystemKind.HIERARCHICAL, ShellFamily.POSIX),
            // NetBSD's, built for every instruction set the mod has, and alike at a prompt as the other BSDs'.
            new KernelDef(rl("netbsd"), SchedulerKind.PREEMPTIVE, FilesystemKind.HIERARCHICAL, ShellFamily.POSIX),
            // SolOS, the kernel under Solarix, Sun Mesosystems' own and Prophet's after it.
            new KernelDef(rl("solos"), SchedulerKind.PREEMPTIVE, FilesystemKind.HIERARCHICAL, ShellFamily.POSIX),
            // PK-UX's kernel, vmunix on the Itanic.
            new KernelDef(rl("pkux"), SchedulerKind.PREEMPTIVE, FilesystemKind.HIERARCHICAL, ShellFamily.POSIX),
            // NonStop OS's kernel, whose open-systems side keeps its files under one root.
            new KernelDef(rl("nsk"), SchedulerKind.PREEMPTIVE, FilesystemKind.HIERARCHICAL, ShellFamily.POSIX),
            /*
             * System V's kernel: the one here that ran several programs at once on a machine of the first age,
             * and the oldest thing in this list that a Unix prompt is met on.
             */
            new KernelDef(rl("unix"), SchedulerKind.PREEMPTIVE, FilesystemKind.HIERARCHICAL, ShellFamily.POSIX),
            /*
             * Quince's classic kernel: each program hands the machine to the next when it is done with it, and there
             * is no command line at all, so it always comes up at its desktop. Its folders hang from one root, which
             * is all its shell family says, since nothing is ever typed at it.
             */
            new KernelDef(rl("quince_classic"), SchedulerKind.COOPERATIVE, FilesystemKind.HIERARCHICAL,
                    ShellFamily.POSIX),
            // Wallace, Quince's kernel from Quince OS X on: preemptive, and POSIX under the desktop, with zsh.
            new KernelDef(rl("wallace"), SchedulerKind.PREEMPTIVE, FilesystemKind.HIERARCHICAL, ShellFamily.POSIX),
            /*
             * What a player's system with a kernel of its own stands on (computers/docs/design/player-systems.md):
             * its scheduler, its file system and its shell are the system's own choices, read from what it declared,
             * so this kernel only says what such a system is to everything that asks the registry.
             */
            new KernelDef(PlayerSystem.OWN_KERNEL, SchedulerKind.PREEMPTIVE, FilesystemKind.HIERARCHICAL,
                    ShellFamily.POSIX));

    /**
     * The built-in operating systems, in install order. A static list (built eagerly) so datagen (lang and the
     * OS install media) reads the same source as the runtime registration.
     */
    /*
     * A system's size is in megabytes, the way its box would print it; what it costs in items depends on the
     * disk it lands on (1 MB an item at 16 bits, 16 MB at 32, 256 MB at 64). MC-DOS fills a fifth of a
     * 20 MB vintage drive; Frames 11 is 80 items of a 64-bit disk and will not fit a vintage one at all.
     */
    private static final List<OsDef> BUILTIN_OSES = List.of(
            /*
             * MC-DOS: terminal-only CLI shell from the Vintage era.
             * Each system also says the RAM it holds for itself while running (withRam): a fifth of a
             * vintage machine's few megabytes for the DOS family, most of a small Legacy machine for XP,
             * more with each Frames after it, up to a good part of a gigabyte for Frames 11. Its bundled programs
             * weigh a quarter of that each.
             */
            OsDef.mediaInstalled(rl("mc_dos"), OsCapability.TERMINAL_ONLY, HardwareEra.VINTAGE, rl("dos"), 4,
                    Platform.MC_DOS, "MC-DOS", Optional.empty(), SoftwareHouse.MIDSOFT).withRam(1)
                    .withInstaller(InstallerStyle.MC_DOS),
            // MC-NET: full-screen network GUI (the rewrapped network interactor), from the Vintage era.
            OsDef.mediaInstalled(rl("mc_net"), OsCapability.NETWORK_GUI, HardwareEra.VINTAGE, rl("net_min"), 8,
                    Platform.MC_NET, "MC-NET", Optional.empty(), SoftwareHouse.NOUVELL).withRam(2)
                    .withInstaller(InstallerStyle.MC_NET),
            /*
             * The Frames editions bundle their own desktop environment (the id doubles as the DE id), and they
             * are the one family here with an order to it: each says where it sits (withRank), so a program can
             * ask for XP or newer without anything but these lines knowing which is newer than which. Each comes
             * from the age it was made for: 95 and XP from Legacy, 7 from Transition, 10 from Standard and 11 from
             * Advanced, and each runs on every machine after its own. What each holds of itself grew with its age:
             * on a typical machine of its era (two sticks of the middle size) it leaves room for about eight programs.
             */
            OsDef.mediaInstalled(rl("frames_95"), OsCapability.FULL_DESKTOP, HardwareEra.LEGACY, rl("win9x"), 48,
                    Platform.FRAMES, "Frames 95", Optional.of(rl("frames_95")), SoftwareHouse.MIDSOFT).withRam(32)
                    .withInstaller(InstallerStyle.FRAMES_95).withRank(1),
            OsDef.mediaInstalled(rl("frames_xp"), OsCapability.FULL_DESKTOP, HardwareEra.LEGACY, rl("nt"), 1_536,
                    Platform.FRAMES, "Frames XP", Optional.of(rl("frames_xp")), SoftwareHouse.MIDSOFT).withRam(128)
                    .withInstaller(InstallerStyle.FRAMES_XP).withRank(2),
            OsDef.mediaInstalled(rl("frames_7"), OsCapability.FULL_DESKTOP, HardwareEra.TRANSITION, rl("nt"),
                    16_384, Platform.FRAMES, "Frames 7", Optional.of(rl("frames_7")), SoftwareHouse.MIDSOFT)
                    .withRam(1_024).withInstaller(InstallerStyle.FRAMES_7).withRank(3),
            OsDef.mediaInstalled(rl("frames_10"), OsCapability.FULL_DESKTOP, HardwareEra.STANDARD, rl("nt"),
                    16_384, Platform.FRAMES, "Frames 10", Optional.of(rl("frames_10")), SoftwareHouse.MIDSOFT)
                    .withRam(3_072).withInstaller(InstallerStyle.FRAMES_10).withRank(4),
            OsDef.mediaInstalled(rl("frames_11"), OsCapability.FULL_DESKTOP, HardwareEra.ADVANCED, rl("nt"), 20_480,
                    Platform.FRAMES, "Frames 11", Optional.of(rl("frames_11")), SoftwareHouse.MIDSOFT).withRam(8_192)
                    .withInstaller(InstallerStyle.FRAMES_11).withRank(5),
            /*
             * Frames 12, the agentic Frames of the Exa (computers/docs/design/operating-systems.md): its own icons,
             * Start, File Explorer and Settings; without a strong neural processor its shell runs its basic look.
             */
            OsDef.mediaInstalled(rl("frames_12"), OsCapability.FULL_DESKTOP, HardwareEra.EXA, rl("nt"), 32_768,
                    Platform.FRAMES, "Frames 12", Optional.of(rl("frames_12")), SoftwareHouse.MIDSOFT)
                    .withRam(16_384).withInstaller(InstallerStyle.FRAMES_12).withRank(6),
            /*
             * Frames' Itanium editions, which run on the Itanic alone: XP's 64-bit edition and Server 2003 with XP's
             * desktop, Server 2008 with Frames 7's. Each sits where its desktop's edition does in the line, so a
             * program that asks for XP or newer runs on them; the Itanic's own x86 unit runs the rest.
             */
            OsDef.mediaInstalled(rl("frames_xp_64"), OsCapability.FULL_DESKTOP, HardwareEra.LEGACY, rl("nt"), 2_048,
                    Platform.FRAMES, "Frames XP 64-Bit Edition", Optional.of(rl("frames_xp")),
                    SoftwareHouse.MIDSOFT).withRam(256).withInstaller(InstallerStyle.FRAMES_XP).withRank(2)
                    .withIsas(Isas.IA_64),
            OsDef.mediaInstalled(rl("frames_server_2003"), OsCapability.FULL_DESKTOP, HardwareEra.LEGACY, rl("nt"),
                    4_096, Platform.FRAMES, "Frames Server 2003", Optional.of(rl("frames_xp")),
                    SoftwareHouse.MIDSOFT).withRam(256).withInstaller(InstallerStyle.FRAMES_XP).withRank(2)
                    .withIsas(Isas.IA_64).withPackages(rl("manage_your_server"))
                    .withSplash(BootSplash.FRAMES_SERVER_2003),
            OsDef.mediaInstalled(rl("frames_server_2008"), OsCapability.FULL_DESKTOP, HardwareEra.TRANSITION,
                    rl("nt"), 16_384, Platform.FRAMES, "Frames Server 2008", Optional.of(rl("frames_7")),
                    SoftwareHouse.MIDSOFT).withRam(1_024).withInstaller(InstallerStyle.FRAMES_7).withRank(3)
                    .withIsas(Isas.IA_64).withPackages(rl("initial_configuration")),

            /*
             * Linux distributions: all on the Linux kernel, all boot to a bash TTY until a desktop environment
             * is installed from the network mirror. Footprints are balancing estimates. The shells and package
             * managers are each distribution's real ones; Arch and Gentoo keep their manual installs. Each is
             * credited to its own house, the way the machines are credited to their makers.
             * A distribution's own share is its base system at the TTY; the desktop package it installs
             * weighs on top of it (the desktop environments below say how much).
             * Each runs on the processors its real one was released for at some time: Debian on nearly all of them,
             * Mint and CachyOS on the x86 alone.
             */
            OsDef.linuxDistro(rl("ubuntu"), 8_192, "Ubuntu", ShellKind.BASH, PackageManagerKind.APT,
                    InstallMode.GUIDED, SoftwareHouse.AXIOMATIC).withRam(48).withInstaller(InstallerStyle.UBUNTU)
                    .withIsas(Isas.X86, Isas.POWERPC, Isas.SPARC_V9, Isas.ARM32, Isas.ARM64),
            OsDef.linuxDistro(rl("debian"), 4_096, "Debian", ShellKind.BASH, PackageManagerKind.APT,
                    InstallMode.GUIDED, SoftwareHouse.DEBIAN_CIRCLE).withRam(24).withInstaller(InstallerStyle.DEBIAN)
                    .withIsas(Isas.X86, Isas.M68K, Isas.POWERPC, Isas.SPARC_V7, Isas.ARM32, Isas.ARM64, Isas.IA_64),
            OsDef.linuxDistro(rl("fedora"), 8_192, "Fedora", ShellKind.BASH, PackageManagerKind.DNF,
                    InstallMode.GUIDED, SoftwareHouse.RED_CAP).withRam(48).withInstaller(InstallerStyle.FEDORA)
                    .withIsas(Isas.X86, Isas.POWERPC, Isas.ARM32, Isas.ARM64, Isas.IA_64),
            /*
             * NixOS (computers/docs/design/operating-systems.md), from the Transition, its real first releases of
             * 2006: immutable and declarative, the whole machine in one file, its generations listed at boot to roll
             * back to. Its medium starts a live GNOME desktop, and Calamares is a window on it.
             */
            OsDef.terminalSystem(rl("nixos"), rl("linux"), Platform.LINUX, TRANSITION, 6_144, "NixOS",
                    ShellKind.BASH, PackageManagerKind.NIX, InstallMode.GUIDED, SoftwareHouse.NIX_COMMONS)
                    .withRam(96).withInstaller(InstallerStyle.CALAMARES_NIXOS)
                    .withPackages(rl("gnome"), rl("vim"))
                    .withIsas(Isas.X86_64, Isas.ARM64),
            /*
             * CachyOS, from the Advanced: Arch's packages built again for the newer x86-64 levels, which run faster on
             * a processor that has them; KDE Plasma laid down with it, and fish for its shell.
             */
            OsDef.terminalSystem(rl("cachyos"), rl("linux"), Platform.LINUX, HardwareEra.ADVANCED, 12_288, "CachyOS",
                    ShellKind.FISH, PackageManagerKind.PACMAN, InstallMode.GUIDED, SoftwareHouse.CACHY_WORKS)
                    .withRam(96).withInstaller(InstallerStyle.CALAMARES_CACHYOS)
                    .withPackages(rl("kde_plasma"), rl("cachyos_hello")),
            OsDef.linuxDistro(rl("arch"), 2_048, "Arch Linux", ShellKind.ZSH, PackageManagerKind.PACMAN,
                    InstallMode.LIVE_MANUAL, SoftwareHouse.ARCH_COLLECTIVE).withRam(12)
                    .withIsas(Isas.X86, Isas.ARM32, Isas.ARM64),
            OsDef.linuxDistro(rl("gentoo"), 4_096, "Gentoo", ShellKind.BASH, PackageManagerKind.EMERGE,
                    InstallMode.SOURCE, SoftwareHouse.GENTOO_FOUNDRY).withRam(12)
                    .withIsas(Isas.X86, Isas.M68K, Isas.POWERPC, Isas.SPARC_V8, Isas.ARM32, Isas.ARM64, Isas.IA_64),
            /*
             * Linux Mint (computers/docs/design/operating-systems.md): the one distribution that comes up at its
             * desktop, from the Standard (the era of Cinnamon) on, because its installer lays Cinnamon down with
             * it, and its own Software Manager and Update Manager. Its medium starts a live desktop, and its
             * installer is a window on that desktop.
             */
            OsDef.terminalSystem(rl("linux_mint"), rl("linux"), Platform.LINUX, STANDARD, 12_288, "Linux Mint",
                    ShellKind.BASH, PackageManagerKind.APT, InstallMode.GUIDED, SoftwareHouse.SPEARMINT)
                    .withRam(64).withInstaller(InstallerStyle.MINT).withSplash(BootSplash.MINT)
                    .withPackages(rl("cinnamon"), rl("software_manager"), rl("update_manager"),
                            rl("software_sources")),
            /*
             * FreeBSD: the solid server and the lean daily driver. It asks for a machine of the Legacy age at
             * least and runs on every one after, it takes less memory than any distribution so the same
             * machine keeps more for its programs, and it comes up at a terminal until a desktop is installed.
             */
            OsDef.terminalSystem(rl("freebsd"), rl("freebsd"), Platform.FREEBSD, HardwareEra.LEGACY, 2_048,
                    "FreeBSD", ShellKind.SH, PackageManagerKind.PKG, InstallMode.GUIDED,
                    SoftwareHouse.DAEMON_FOUNDATION)
                    .withRam(16).withInstaller(InstallerStyle.BSD_INSTALL)
                    .withIsas(Isas.X86, Isas.POWERPC, Isas.SPARC_V9, Isas.ARM32, Isas.ARM64, Isas.IA_64),
            /*
             * OpenBSD (computers/docs/design/operating-systems.md): the proactively secure Unix, at 7.5 and no
             * other, from the Legacy. The smallest of the Unixes that take packages, at its terminal until a
             * desktop is installed and switched on, installed by questions and answers at the terminal.
             */
            OsDef.terminalSystem(rl("openbsd"), rl("openbsd"), Platform.OPENBSD, HardwareEra.LEGACY, 1_024,
                    "OpenBSD", ShellKind.KSH, PackageManagerKind.PKG_ADD, InstallMode.GUIDED,
                    SoftwareHouse.BLOWFISH_PROJECT)
                    .withRam(12).withInstaller(InstallerStyle.OPENBSD)
                    .withIsas(Isas.X86, Isas.M68K, Isas.POWERPC, Isas.SPARC_V7, Isas.ARM32, Isas.ARM64),
            /*
             * NetBSD (computers/docs/design/operating-systems.md): in the Legacy like the other BSDs, and "of course it
             * runs NetBSD": one medium with a port for every instruction set the mod has, the installer finding the
             * machine's, so it brings any old or odd machine to life; pkgsrc builds its packages from source.
             */
            OsDef.terminalSystem(rl("netbsd"), rl("netbsd"), Platform.NETBSD, HardwareEra.LEGACY, 1_024, "NetBSD",
                    ShellKind.SH, PackageManagerKind.PKGSRC, InstallMode.GUIDED, SoftwareHouse.FLAGSTAFF_FOUNDATION)
                    .withRam(8).withInstaller(InstallerStyle.NETBSD)
                    .withIsas(Isas.X86, Isas.M68K, Isas.POWERPC, Isas.SPARC_V7, Isas.ARM32, Isas.ARM64, Isas.IA_64),
            /*
             * Solarix, Sun Mesosystems' Unix, one version an era (computers/docs/design/operating-systems.md), each on
             * the SPARC machines of its date and on the x86 as Solaris x86 was; each comes up at the desktop of its
             * date: OpenWindows on Solarix 2, CDE on 8 and 9, GNOME from 10, which also brought ZFS, DTrace and Zones.
             * From 11 it is Prophet's, after Prophet bought Sun in 2010.
             */
            // Small enough to leave the Prophet Database, its machines' own trade, room on a Vintage disk of 200 MB.
            OsDef.terminalSystem(rl("solarix_2"), rl("solos"), Platform.SOLARIX, VINTAGE, 110, "Solarix 2",
                    ShellKind.SH, PackageManagerKind.PKGADD, InstallMode.GUIDED, SoftwareHouse.SUN_MESOSYSTEMS)
                    .withRam(16).withInstaller(InstallerStyle.SOLARIX).withRank(SolarixFamily.SOLARIX_2)
                    .withIsas(Isas.SPARC_V7, Isas.X86).withPackages(rl("openwindows")),
            OsDef.terminalSystem(rl("solarix_8"), rl("solos"), Platform.SOLARIX, LEGACY, 2_048, "Solarix 8",
                    ShellKind.KSH, PackageManagerKind.PKGADD, InstallMode.GUIDED, SoftwareHouse.SUN_MESOSYSTEMS)
                    .withRam(64).withInstaller(InstallerStyle.SOLARIX).withRank(SolarixFamily.SOLARIX_8)
                    .withIsas(Isas.SPARC_V8, Isas.X86).withPackages(rl("cde")),
            OsDef.terminalSystem(rl("solarix_9"), rl("solos"), Platform.SOLARIX, LEGACY, 3_072, "Solarix 9",
                    ShellKind.KSH, PackageManagerKind.PKGADD, InstallMode.GUIDED, SoftwareHouse.SUN_MESOSYSTEMS)
                    .withRam(96).withInstaller(InstallerStyle.SOLARIX).withRank(SolarixFamily.SOLARIX_9)
                    .withIsas(Isas.SPARC_V9, Isas.X86).withPackages(rl("cde")),
            OsDef.terminalSystem(rl("solarix_10"), rl("solos"), Platform.SOLARIX, TRANSITION, 5_120, "Solarix 10",
                    ShellKind.KSH, PackageManagerKind.PKGADD, InstallMode.GUIDED, SoftwareHouse.SUN_MESOSYSTEMS)
                    .withRam(384).withInstaller(InstallerStyle.SOLARIX).withRank(SolarixFamily.SOLARIX_10)
                    .withIsas(Isas.SPARC_V9, Isas.X86).withPackages(rl("gnome")),
            OsDef.terminalSystem(rl("solarix_11"), rl("solos"), Platform.SOLARIX, STANDARD, 8_192,
                    "Prophet Solarix 11", ShellKind.KSH, PackageManagerKind.IPS, InstallMode.GUIDED,
                    SoftwareHouse.PROPHET).withRam(1_024).withInstaller(InstallerStyle.SOLARIX)
                    .withRank(SolarixFamily.SOLARIX_11).withIsas(Isas.SPARC_V9, Isas.X86_64).withPackages(rl("gnome")),
            OsDef.terminalSystem(rl("solarix_11_4"), rl("solos"), Platform.SOLARIX, HardwareEra.ADVANCED, 12_288,
                    "Prophet Solarix 11.4", ShellKind.KSH, PackageManagerKind.IPS, InstallMode.GUIDED,
                    SoftwareHouse.PROPHET).withRam(2_048).withInstaller(InstallerStyle.SOLARIX)
                    .withRank(SolarixFamily.SOLARIX_11_4).withIsas(Isas.SPARC_V9, Isas.X86_64)
                    .withPackages(rl("gnome")),
            /*
             * PK-UX, Pakard's Unix on the Itanic, one version an era (computers/docs/design/operating-systems.md): 11i
             * v1.5 and v2 in the Legacy, v3 from the Transition, each at CDE in Pakard's palette.
             */
            OsDef.terminalSystem(rl("pk_ux_11i_v1_5"), rl("pkux"), Platform.PK_UX, LEGACY, 4_096, "PK-UX 11i v1.5",
                    ShellKind.SH, PackageManagerKind.SWINSTALL, InstallMode.GUIDED, SoftwareHouse.PAKARD)
                    .withRam(256).withInstaller(InstallerStyle.PK_UX).withRank(1).withIsas(Isas.IA_64)
                    .withPackages(rl("cde")),
            OsDef.terminalSystem(rl("pk_ux_11i_v2"), rl("pkux"), Platform.PK_UX, LEGACY, 6_144, "PK-UX 11i v2",
                    ShellKind.SH, PackageManagerKind.SWINSTALL, InstallMode.GUIDED, SoftwareHouse.PAKARD)
                    .withRam(384).withInstaller(InstallerStyle.PK_UX).withRank(2).withIsas(Isas.IA_64)
                    .withPackages(rl("cde")),
            OsDef.terminalSystem(rl("pk_ux_11i_v3"), rl("pkux"), Platform.PK_UX, TRANSITION, 10_240, "PK-UX 11i v3",
                    ShellKind.SH, PackageManagerKind.SWINSTALL, InstallMode.GUIDED, SoftwareHouse.PAKARD)
                    .withRam(1_024).withInstaller(InstallerStyle.PK_UX).withRank(3).withIsas(Isas.IA_64)
                    .withPackages(rl("cde")),
            /*
             * NonStop OS, Pakard's system for its Neverstop servers (computers/docs/design/servers-and-racks.md): met
             * at TACL, on the NS16200 alone, where two servers in one rack run every process as a pair.
             */
            OsDef.terminalSystem(rl("nonstop_os"), rl("nsk"), Platform.NONSTOP, TRANSITION, 8_192,
                    "NonStop OS J06.14", ShellKind.TACL, PackageManagerKind.NONE, InstallMode.GUIDED,
                    SoftwareHouse.PAKARD).withRam(1_024).withInstaller(InstallerStyle.NONSTOP).withIsas(Isas.IA_64),
            /*
             * UNIX System V: the one system of the first age that runs several programs at once, in ten
             * megabytes of disk and two of memory. It has no Mirror to install from, only media, which is the
             * price of what it can do on a machine that small.
             */
            OsDef.terminalSystem(rl("unix"), rl("unix"), Platform.UNIX, HardwareEra.VINTAGE, 10,
                    "UNIX System V", ShellKind.SH, PackageManagerKind.NONE, InstallMode.GUIDED,
                    SoftwareHouse.BELLWETHER_LABS)
                    .withRam(2).withInstaller(InstallerStyle.SYSTEM_V),
            /*
             * Quince's systems (computers/docs/design/quince.md), each bundling its own desktop under its own id and
             * built for the processors of its machines alone. They are one family with an order, so a program can ask
             * for one no older than another. The classic two take their programs from media only; Quince OS X and
             * what came after it brew them from the Mirror with keg from the Standard on, and carry Champollion
             * across the switch of processors. The shell of the classic two is never met: they have no prompt.
             */
            OsDef.desktopSystem(rl("quince_system"), rl("quince_classic"), Platform.QUINCE, HardwareEra.VINTAGE, 1,
                            "Quince System", ShellKind.SH, PackageManagerKind.NONE, SoftwareHouse.QUINCE)
                    .withRam(1).withInstaller(InstallerStyle.QUINCE_SYSTEM).withRank(QuinceFamily.QUINCE_SYSTEM)
                    .withIsas(Isas.M68K).withSplash(BootSplash.QUINCE_SYSTEM),
            OsDef.desktopSystem(rl("quince_os_9"), rl("quince_classic"), Platform.QUINCE, HardwareEra.LEGACY, 400,
                            "Quince OS 9", ShellKind.SH, PackageManagerKind.NONE, SoftwareHouse.QUINCE)
                    .withRam(32).withInstaller(InstallerStyle.QUINCE_OS_9).withRank(QuinceFamily.OS_9)
                    .withIsas(Isas.POWERPC).withSplash(BootSplash.QUINCE_OS_9),
            OsDef.desktopSystem(rl("quince_os_x"), rl("wallace"), Platform.QUINCE, HardwareEra.LEGACY, 2_048,
                            "Quince OS X", ShellKind.ZSH, PackageManagerKind.KEG, SoftwareHouse.QUINCE)
                    .withRam(128).withInstaller(InstallerStyle.QUINCE_OS_X).withRank(QuinceFamily.OS_X)
                    .withIsas(Isas.POWERPC, Isas.X86_64).withTranslators(IsaTranslators.CHAMPOLLION)
                    .withSplash(BootSplash.QUINCE_OS_X),
            OsDef.desktopSystem(rl("quince_os_x_server"), rl("wallace"), Platform.QUINCE, HardwareEra.TRANSITION,
                            4_096, "Quince OS X Server", ShellKind.ZSH, PackageManagerKind.KEG, SoftwareHouse.QUINCE)
                    .withRam(256).withInstaller(InstallerStyle.QUINCE_OS_X).withRank(QuinceFamily.OS_X)
                    .withIsas(Isas.X86_64, Isas.ARM64).withTranslators(IsaTranslators.CHAMPOLLION_2)
                    .withSplash(BootSplash.QUINCE_OS_X_SERVER),
            OsDef.desktopSystem(rl("quinceos"), rl("wallace"), Platform.QUINCE, HardwareEra.ADVANCED, 16_384,
                            "quinceOS", ShellKind.ZSH, PackageManagerKind.KEG, SoftwareHouse.QUINCE)
                    .withRam(4_096).withInstaller(InstallerStyle.QUINCE_OS_X).withRank(QuinceFamily.QUINCE_OS)
                    .withIsas(Isas.ARM64).withTranslators(IsaTranslators.CHAMPOLLION_2)
                    .withSplash(BootSplash.QUINCE_OS),
            // quinceOS 30, the Quince's system of the Exa (computers/docs/design/quince.md): glass and widgets.
            OsDef.desktopSystem(rl("quinceos_30"), rl("wallace"), Platform.QUINCE, HardwareEra.EXA, 24_576,
                            "quinceOS 30", ShellKind.ZSH, PackageManagerKind.KEG, SoftwareHouse.QUINCE)
                    .withRam(8_192).withInstaller(InstallerStyle.QUINCE_OS_X).withRank(QuinceFamily.QUINCE_OS_30)
                    .withIsas(Isas.ARM64).withTranslators(IsaTranslators.CHAMPOLLION_2)
                    .withSplash(BootSplash.QUINCE_OS_30),
            /*
             * Droidix for PCs, Doodle's desktop system of the Exa (computers/docs/design/operating-systems.md): the
             * same apps as the Droidix phones and tablets, from the one Droidix Store, on the Exa's ARM and x86 alike.
             */
            OsDef.desktopSystem(rl("droidix"), rl("linux"), Platform.DROIDIX, HardwareEra.EXA, 16_384, "Droidix",
                            ShellKind.SH, PackageManagerKind.DROIDIX_STORE, SoftwareHouse.DOODLE)
                    .withRam(4_096).withInstaller(InstallerStyle.DROIDIX).withIsas(Isas.ARM64, Isas.X86_64)
                    .withSplash(BootSplash.DROIDIX)
                    // Its house's browser, the Messenger and the wallet, laid down with it as any phone of it has them.
                    .withPackages(rl("chromo"), rl("messenger"), rl("crypto_wallet")),
            /*
             * ChromoOS, Doodle's light system for small notebooks and, as ChromoOS Flex, for any PC
             * (computers/docs/design/operating-systems.md): from the Standard, on x86-64 and ARM64 alike, a desktop of
             * its own over a Linux kernel with a Debian beside it, so its terminal speaks bash and apt installs from
             * the Mirror. It asks for little memory and little disk, and it puts its own files right at the next start.
             */
            OsDef.desktopSystem(rl("chromo_os"), rl("linux"), Platform.LINUX, STANDARD, 6_144, "ChromoOS",
                            ShellKind.BASH, PackageManagerKind.APT, SoftwareHouse.DOODLE)
                    .withRam(768).withInstaller(InstallerStyle.CHROMO).withIsas(Isas.X86_64, Isas.ARM64)
                    .withSplash(BootSplash.CHROMO).withPackages(rl("chromo"))
            /*
             * OS case (c): PDA/Tablet/Smartphone portables ship with a factory mobile OS. Those item/block
             * types do not exist yet; register the mobile OS here once they do.
             */
    );

    /** The built-in kernels, so datagen and tooling read them from one source. */
    public static List<KernelDef> builtinKernels() {
        return BUILTIN_KERNELS;
    }

    /** The built-in operating systems, so datagen (lang, install media) reads them from one source. */
    public static List<OsDef> builtinOses() {
        return BUILTIN_OSES;
    }

    private static void registerKernels() {
        for (final KernelDef kernel : BUILTIN_KERNELS) {
            JsComputersApi.registerKernel(kernel);
        }
    }

    private static void registerOses() {
        for (final OsDef os : BUILTIN_OSES) {
            JsComputersApi.registerOperatingSystem(os);
        }
    }

    /**
     * Desktop apps that run under any desktop environment: the Frames editions and a Linux desktop alike. On
     * Frames they arrive on install media; on Linux the same programs are packages the Mirror serves.
     */
    /*
     * Droidix is in none of the sets below but the next one's: its programs are the Droidix Store's apps, the same as
     * its phones' (computers/docs/design/operating-systems.md), and the programs of the other systems do not run on it.
     */
    private static final Set<Platform> DESKTOPS = Set.of(Platform.FRAMES, Platform.LINUX, Platform.FREEBSD,
            Platform.OPENBSD, Platform.NETBSD, Platform.UNIX, Platform.SOLARIX, Platform.PK_UX, Platform.QUINCE);
    /** The desktop apps Droidix has too, as apps of its Store: the network, the files, the settings and its own. */
    private static final Set<Platform> DESKTOPS_AND_DROIDIX = Set.of(Platform.FRAMES, Platform.LINUX,
            Platform.FREEBSD, Platform.OPENBSD, Platform.NETBSD, Platform.UNIX, Platform.SOLARIX, Platform.PK_UX,
            Platform.QUINCE, Platform.DROIDIX);
    /**
     * The same without UNIX, for the few desktop programs written for machines later than any UNIX desktop
     * reaches: the automation front-end, which asks for the newest Frames, and the two later code editors.
     */
    private static final Set<Platform> LATER_DESKTOPS = Set.of(Platform.FRAMES, Platform.LINUX, Platform.FREEBSD,
            Platform.OPENBSD, Platform.NETBSD, Platform.SOLARIX, Platform.PK_UX, Platform.QUINCE);
    /** The same with Droidix, whose Store has the player of songs. */
    private static final Set<Platform> LATER_DESKTOPS_AND_DROIDIX = Set.of(Platform.FRAMES, Platform.LINUX,
            Platform.FREEBSD, Platform.OPENBSD, Platform.NETBSD, Platform.SOLARIX, Platform.PK_UX, Platform.QUINCE,
            Platform.DROIDIX);
    private static final Set<Platform> LINUX_ONLY = Set.of(Platform.LINUX);
    /**
     * Where CDE runs: on UNIX, Solarix and PK-UX, the Unix workstations it was written for, and on the BSDs and the
     * Linux distributions beside the desktops they already take, built for them since.
     */
    private static final Set<Platform> CDE_SYSTEMS = Set.of(Platform.UNIX, Platform.SOLARIX, Platform.PK_UX,
            Platform.FREEBSD, Platform.OPENBSD, Platform.NETBSD, Platform.LINUX);
    /**
     * What is made for the systems met at a Unix prompt, whichever of them it is: the desktop environments and
     * the small tools the Mirror serves. The BSDs take all of it from their own packages and ports, Solarix and PK-UX
     * from their own packages.
     */
    private static final Set<Platform> LINUX_AND_BSDS = Set.of(Platform.LINUX, Platform.FREEBSD, Platform.OPENBSD,
            Platform.NETBSD, Platform.SOLARIX, Platform.PK_UX);
    private static final Set<Platform> FRAMES_ONLY = Set.of(Platform.FRAMES);
    /** Where a drafting program of the time ran: MC-DOS's screen, then Frames. */
    private static final Set<Platform> DOS_AND_FRAMES = Set.of(Platform.MC_DOS, Platform.FRAMES);
    /** Where screenfetch installs: the systems at a Unix prompt that take packages, and Frames. */
    private static final Set<Platform> SCREENFETCH_SYSTEMS = Set.of(Platform.LINUX, Platform.FREEBSD,
            Platform.OPENBSD, Platform.NETBSD, Platform.SOLARIX, Platform.PK_UX, Platform.FRAMES);
    /**
     * Where "This PC" runs: the Frames editions, and the BSDs, Solarix, PK-UX and a Linux distribution once one of KDE
     * Plasma, GNOME or Cinnamon is on it (the desktop that bundles it). Not UNIX, whose only desktop is CDE and whose
     * own answer to the question is Workstation Info.
     */
    private static final Set<Platform> THIS_PC_SYSTEMS = Set.of(Platform.FRAMES, Platform.LINUX, Platform.FREEBSD,
            Platform.OPENBSD, Platform.NETBSD, Platform.SOLARIX, Platform.PK_UX, Platform.QUINCE);
    /** Where the disk tool that repairs runs: the Frames' Defrag, and Quince's Disk First Aid and Disk Utility. */
    private static final Set<Platform> FRAMES_AND_QUINCE = Set.of(Platform.FRAMES, Platform.QUINCE);
    /** Where Mosaik is: the Frames, the Quince System, and the X11 desktops it was born on, a Sun's and NetBSD's. */
    private static final Set<Platform> MOSAIK_SYSTEMS = Set.of(Platform.FRAMES, Platform.QUINCE, Platform.SOLARIX,
            Platform.NETBSD);
    /** What only Quince's own systems run: its viewer, its music, its browser, its store and its server tool. */
    private static final Set<Platform> QUINCE_ONLY = Set.of(Platform.QUINCE);
    /** Where Netscope and Fireferret ran: the Frames, the Unix systems, the Linux desktops, the Quince. */
    private static final Set<Platform> BROWSER_SYSTEMS = Set.of(Platform.FRAMES, Platform.LINUX, Platform.FREEBSD,
            Platform.OPENBSD, Platform.NETBSD, Platform.UNIX, Platform.SOLARIX, Platform.PK_UX, Platform.QUINCE);
    /** Where a Mirror Server runs: the systems that serve files to a network. */
    private static final Set<Platform> MIRROR_SERVER_SYSTEMS = Set.of(Platform.LINUX, Platform.FRAMES,
            Platform.FREEBSD, Platform.OPENBSD, Platform.NETBSD, Platform.SOLARIX);
    /** Where a ready-made website's Setup puts it: a Linux or a Frames server, which keep services. */
    private static final Set<Platform> SITE_SYSTEMS = Set.of(Platform.LINUX, Platform.FRAMES);
    /** Where TeamPeeker installs: the Frames, the Linux desktops and the Quince. */
    private static final Set<Platform> TEAMPEEKER_SYSTEMS = Set.of(Platform.FRAMES, Platform.LINUX, Platform.QUINCE);
    /** Where the VNC viewer runs: the Unix workstations whose desktop was CDE. */
    private static final Set<Platform> VNC_VIEWER_SYSTEMS = Set.of(Platform.UNIX, Platform.SOLARIX, Platform.PK_UX);
    /** Where Chromo installs: the Frames, Linux and the Quince, and Droidix, whose house's browser it is. */
    private static final Set<Platform> CHROMO_SYSTEMS = Set.of(Platform.FRAMES, Platform.LINUX, Platform.QUINCE,
            Platform.DROIDIX);

    /**
     * The ten built-in desktop apps the Linux desktops bundle, in rail order, then the Media Player and the disk tool
     * each of them ships (KDE's Partition Manager, GNOME's Disks).
     */
    private static final List<ResourceLocation> BUILTIN_APPS = List.of(
            rl("network"), rl("this_pc"), rl("settings"), rl("files"), rl("editor"), rl("command_prompt"),
            rl("system_monitor"), rl("calculator"), rl("network_manager"), rl("help_viewer"), rl("media_player"),
            rl("disks"), rl("fireferret"));
    /** KDE Plasma's: the same with KRDC, its way to another computer's screen. */
    private static final List<ResourceLocation> KDE_APPS = plus(BUILTIN_APPS, rl("krdc"));
    /** GNOME's: the same with Connections, its way to another computer's screen. */
    private static final List<ResourceLocation> GNOME_APPS = plus(BUILTIN_APPS, rl("connections"));

    /**
     * What Frames XP bundles: the same, its Device Manager, its Defrag, its Media Player and Internet Expedition, the
     * browser that came with it.
     */
    private static final List<ResourceLocation> FRAMES_APPS = List.of(
            rl("network"), rl("this_pc"), rl("settings"), rl("files"), rl("editor"), rl("command_prompt"),
            rl("system_monitor"), rl("calculator"), rl("network_manager"), rl("device_manager"), rl("help_viewer"),
            rl("defrag"), rl("disk_management"), rl("media_player"), rl("frames_services"), rl("event_viewer"),
            rl("dial_up_networking"), rl("internet_expedition"), rl("remote_desktop_connection"));
    /** Frames 95's, with its Printers folder and Netscope Navigator. */
    private static final List<ResourceLocation> FRAMES_95_APPS = List.of(
            rl("network"), rl("this_pc"), rl("settings"), rl("files"), rl("editor"), rl("command_prompt"),
            rl("system_monitor"), rl("calculator"), rl("network_manager"), rl("device_manager"), rl("help_viewer"),
            rl("defrag"), rl("disk_management"), rl("media_player"), rl("printers"), rl("dial_up_networking"),
            rl("netscope"));
    /** The same, with Megashell beside the Command Prompt, as the Frames have it from Frames 7 on. */
    private static final List<ResourceLocation> MEGASHELL_FRAMES_APPS = List.of(
            rl("network"), rl("this_pc"), rl("settings"), rl("files"), rl("editor"), rl("command_prompt"),
            rl("megashell"), rl("system_monitor"), rl("calculator"), rl("network_manager"), rl("device_manager"),
            rl("help_viewer"), rl("defrag"), rl("disk_management"), rl("media_player"), rl("frames_firewall"),
            rl("frames_services"), rl("event_viewer"), rl("remote_desktop_connection"));
    /** Frames 7's, with Fireferret. */
    private static final List<ResourceLocation> FRAMES_7_APPS = plus(MEGASHELL_FRAMES_APPS, rl("fireferret"));
    /** Frames 10's to 12's, with Ledge. */
    private static final List<ResourceLocation> LEDGE_FRAMES_APPS = plus(MEGASHELL_FRAMES_APPS, rl("ledge"));

    /**
     * The Frames' system tools and their Media Player, kept under the Start menu with no icon on the wallpaper, as the
     * real ones are.
     */
    private static final Set<ResourceLocation> FRAMES_TOOLS = Set.of(rl("defrag"), rl("disk_management"),
            rl("media_player"), rl("printers"), rl("frames_firewall"), rl("frames_services"), rl("event_viewer"),
            rl("dial_up_networking"));

    /**
     * The Media Player, and the disk tool where a desktop ships one, which every desktop lists in its menu and puts no
     * icon of on the wallpaper.
     */
    private static final Set<ResourceLocation> MEDIA_IN_MENU = Set.of(rl("media_player"), rl("disks"));

    /**
     * Linux Mint's two programs, which Cinnamon lists in its menu and puts no icon of on the wallpaper, as the real
     * one does; only Mint ships them, so on any other system they are not there to list. Celluloid, its Media
     * Player, and its Disks are kept in the menu with them.
     */
    private static final Set<ResourceLocation> MINT_TOOLS = Set.of(rl("software_manager"), rl("update_manager"),
            rl("software_sources"), rl("media_player"), rl("disks"));

    /** OpenWindows' DeskSet: the File Manager, the Command Tool, the Text Editor, the Calculator and Properties. */
    private static final List<ResourceLocation> OPENWINDOWS_APPS = List.of(rl("files"), rl("command_prompt"),
            rl("editor"), rl("calculator"), rl("settings"), rl("help_viewer"), rl("mosaik"));

    /** What CTWM brings up on NetBSD: xterm, top, xedit, xcalc and xman, X's own clients, and Mosaik. */
    private static final List<ResourceLocation> CTWM_APPS = List.of(rl("command_prompt"), rl("system_monitor"),
            rl("editor"), rl("calculator"), rl("help_viewer"), rl("mosaik"));

    /**
     * What Droidix on the PC comes with: the Store's apps of the network, the files, the settings, its own, and its
     * help, where the manuals are read.
     */
    private static final List<ResourceLocation> DROIDIX_APPS = List.of(rl("network"), rl("files"), rl("settings"),
            rl("calculator"), rl("messenger"), rl("crypto_wallet"), rl("your_phone"), rl("help_viewer"),
            rl("chromo"), rl("editor"), rl("media_player"), rl("droidix_store"), rl("droidix_network"));

    /**
     * What ChromoOS comes with: Chromo, Files, Messenger, the Calculator, the network, the notes, the wallet, Settings,
     * the Terminal, the Gallery, Diagnostics, its help, and the Mainframe's Network Manager. Its own page about itself
     * is in Settings.
     */
    private static final List<ResourceLocation> CHROMO_APPS = List.of(rl("chromo"), rl("files"), rl("messenger"),
            rl("calculator"), rl("network"), rl("editor"), rl("crypto_wallet"), rl("settings"),
            rl("command_prompt"), rl("media_player"), rl("system_monitor"), rl("help_viewer"),
            rl("network_manager"));

    /** What CDE bundles: the same, its Workstation Info, which no other desktop has, its Audio and Netscope. */
    private static final List<ResourceLocation> CDE_APPS = List.of(
            rl("network"), rl("settings"), rl("files"), rl("editor"), rl("command_prompt"),
            rl("system_monitor"), rl("task_manager"), rl("calculator"), rl("network_manager"),
            rl("workstation_info"), rl("help_viewer"), rl("media_player"), rl("netscope"), rl("vnc_viewer"));

    /**
     * What the Quince System bundles: the Seeker, TextPad, the Calculator, its Control Panels, its About box, the
     * Help Center every desktop reads the manuals in, and Mosaik.
     */
    private static final List<ResourceLocation> QUINCE_SYSTEM_APPS = List.of(
            rl("network"), rl("this_pc"), rl("settings"), rl("files"), rl("editor"), rl("calculator"),
            rl("help_viewer"), rl("media_player"), rl("mosaik"));

    /** What Quince OS 9 bundles: the same, qTunes, Netscope, Disk First Aid and the System Profiler. */
    private static final List<ResourceLocation> QUINCE_OS_9_APPS = List.of(
            rl("network"), rl("this_pc"), rl("settings"), rl("files"), rl("editor"), rl("calculator"),
            rl("qtunes"), rl("netscope"), rl("help_viewer"), rl("defrag"), rl("media_player"),
            rl("system_profiler"));

    /**
     * What Quince OS X and quinceOS bundle: the same with the Terminal, Activity Monitor, Preview, Safaro, the Quince
     * Store (from the Standard on, which the store itself says) and the Mainframe's Network Manager.
     */
    private static final List<ResourceLocation> QUINCE_X_APPS = List.of(
            rl("network"), rl("this_pc"), rl("settings"), rl("files"), rl("editor"), rl("command_prompt"),
            rl("system_monitor"), rl("calculator"), rl("network_manager"), rl("preview"), rl("qtunes"),
            rl("safaro"), rl("quince_store"), rl("help_viewer"), rl("defrag"), rl("media_player"),
            rl("system_profiler"), rl("quince_console"), rl("screen_sharing"));

    /** What Quince OS X Server bundles: Quince OS X's, and Server Admin for the services it runs. */
    private static final List<ResourceLocation> QUINCE_SERVER_APPS = List.of(
            rl("network"), rl("this_pc"), rl("settings"), rl("files"), rl("editor"), rl("command_prompt"),
            rl("system_monitor"), rl("calculator"), rl("network_manager"), rl("preview"), rl("qtunes"),
            rl("safaro"), rl("quince_store"), rl("help_viewer"), rl("defrag"), rl("server_admin"),
            rl("media_player"), rl("system_profiler"), rl("quince_console"), rl("screen_sharing"));

    private static final Map<ResourceLocation, TextKey> QUINCE_CLASSIC_NAMES = Map.of(
            rl("files"), DesktopNames.QUINCE_FILES, rl("editor"), DesktopNames.QUINCE_SIMPLE_TEXT,
            rl("settings"), DesktopNames.QUINCE_CONTROL_PANELS, rl("this_pc"), DesktopNames.QUINCE_ABOUT,
            rl("help_viewer"), DesktopNames.QUINCE_HELP_CENTER, rl("media_player"), DesktopNames.QUINCE_MEDIA_PLAYER);

    private static final Map<ResourceLocation, TextKey> QUINCE_OS_9_NAMES = Map.of(
            rl("files"), DesktopNames.QUINCE_FILES, rl("editor"), DesktopNames.QUINCE_SIMPLE_TEXT,
            rl("settings"), DesktopNames.QUINCE_CONTROL_PANELS, rl("this_pc"), DesktopNames.QUINCE_ABOUT,
            rl("help_viewer"), DesktopNames.QUINCE_HELP_CENTER, rl("defrag"), DesktopNames.QUINCE_DISK_FIRST_AID,
            rl("media_player"), DesktopNames.QUINCE_MEDIA_PLAYER);

    private static final Map<ResourceLocation, TextKey> QUINCE_X_NAMES = Map.of(
            rl("files"), DesktopNames.QUINCE_FILES, rl("editor"), DesktopNames.QUINCE_EDITOR,
            rl("settings"), DesktopNames.QUINCE_PREFERENCES, rl("command_prompt"), DesktopNames.QUINCE_TERMINAL,
            rl("this_pc"), DesktopNames.QUINCE_ABOUT, rl("system_monitor"), DesktopNames.QUINCE_MONITOR,
            rl("task_manager"), DesktopNames.QUINCE_FORCE_QUIT, rl("help_viewer"), DesktopNames.QUINCE_HELP_VIEWER,
            rl("defrag"), DesktopNames.QUINCE_DISK_UTILITY, rl("media_player"), DesktopNames.QUINCE_MEDIA_PLAYER);

    /**
     * The built-in desktop environments. The Frames editions bundle their own (the id equals the OS id, so the
     * existing skins and icon sets keep their keys); KDE Plasma, GNOME and Cinnamon are Linux packages, each
     * with its chrome and the native names its bundled apps show.
     */
    private static final List<DesktopEnvironmentDef> BUILTIN_DESKTOPS = List.of(
            /*
             * Frames 95 keeps its Device Manager in System Properties, which its Control Panel calls System, and
             * its help is plain Help on the Start menu.
             */
            // Frames 95 and XP call the machine My Computer.
            new DesktopEnvironmentDef(rl("frames_95"), "Frames 95", PanelStyle.FRAMES_95, FRAMES_95_APPS,
                    Map.of(rl("device_manager"), DesktopNames.FRAMES_95_SYSTEM, rl("help_viewer"),
                            DesktopNames.FRAMES_95_HELP, rl("this_pc"), DesktopNames.MY_COMPUTER, rl("editor"),
                            DesktopNames.NOTEPAD, rl("command_prompt"), DesktopNames.FRAMES_95_PROMPT, rl("settings"),
                            DesktopNames.FRAMES_7_CONTROL_PANEL), SoftwareHouse.MIDSOFT, FRAMES_TOOLS),
            new DesktopEnvironmentDef(rl("frames_xp"), "Frames XP", PanelStyle.FRAMES_XP, FRAMES_APPS, Map.of(
                    rl("help_viewer"), DesktopNames.FRAMES_XP_HELP, rl("media_player"),
                    DesktopNames.FRAMES_MEDIA_PLAYER, rl("this_pc"), DesktopNames.MY_COMPUTER, rl("editor"),
                    DesktopNames.NOTEPAD, rl("settings"), DesktopNames.FRAMES_7_CONTROL_PANEL), SoftwareHouse.MIDSOFT,
                    FRAMES_TOOLS),
            // Frames 7 calls the machine Computer, and keeps its settings in a Control Panel of categories.
            new DesktopEnvironmentDef(rl("frames_7"), "Frames 7", PanelStyle.FRAMES_7, FRAMES_7_APPS, Map.of(
                    rl("this_pc"), DesktopNames.FRAMES_7_COMPUTER, rl("settings"), DesktopNames.FRAMES_7_CONTROL_PANEL,
                    rl("help_viewer"), DesktopNames.FRAMES_7_HELP, rl("media_player"),
                    DesktopNames.FRAMES_MEDIA_PLAYER, rl("editor"), DesktopNames.NOTEPAD), SoftwareHouse.MIDSOFT,
                    FRAMES_TOOLS),
            /*
             * Frames 10 named its file manager after what it explores, and the machine This PC, as 11 still does; both
             * call their Defrag Optimize Drives.
             */
            new DesktopEnvironmentDef(rl("frames_10"), "Frames 10", PanelStyle.FRAMES_10, LEDGE_FRAMES_APPS, Map.of(
                    rl("files"), DesktopNames.FILE_EXPLORER, rl("help_viewer"), DesktopNames.GET_HELP,
                    rl("defrag"), DesktopNames.OPTIMIZE_DRIVES, rl("media_player"), DesktopNames.FRAMES_MEDIA_PLAYER,
                    rl("editor"), DesktopNames.NOTEPAD), SoftwareHouse.MIDSOFT, FRAMES_TOOLS),
            new DesktopEnvironmentDef(rl("frames_11"), "Frames 11", PanelStyle.FRAMES_11, LEDGE_FRAMES_APPS, Map.of(
                    rl("files"), DesktopNames.FILE_EXPLORER, rl("help_viewer"), DesktopNames.GET_HELP,
                    rl("defrag"), DesktopNames.OPTIMIZE_DRIVES, rl("editor"), DesktopNames.NOTEPAD),
                    SoftwareHouse.MIDSOFT, FRAMES_TOOLS),
            // Frames 12 is drawn in the shell of 11, which it keeps; Autopilot in its taskbar is its own.
            new DesktopEnvironmentDef(rl("frames_12"), "Frames 12", PanelStyle.FRAMES_11, LEDGE_FRAMES_APPS, Map.of(
                    rl("files"), DesktopNames.FILE_EXPLORER, rl("help_viewer"), DesktopNames.GET_HELP,
                    rl("defrag"), DesktopNames.OPTIMIZE_DRIVES, rl("editor"), DesktopNames.NOTEPAD),
                    SoftwareHouse.MIDSOFT, FRAMES_TOOLS),
            new DesktopEnvironmentDef(rl("kde_plasma"), "KDE Plasma", PanelStyle.KDE, KDE_APPS, Map.ofEntries(
                    Map.entry(rl("files"), DesktopNames.KDE_FILES), Map.entry(rl("editor"), DesktopNames.KDE_EDITOR),
                    Map.entry(rl("command_prompt"), DesktopNames.KDE_TERMINAL),
                    Map.entry(rl("calculator"), DesktopNames.KDE_CALCULATOR),
                    Map.entry(rl("system_monitor"), DesktopNames.KDE_MONITOR),
                    Map.entry(rl("task_manager"), DesktopNames.KDE_PROCESSES),
                    Map.entry(rl("settings"), DesktopNames.KDE_SETTINGS),
                    Map.entry(rl("this_pc"), DesktopNames.KDE_THIS_PC),
                    Map.entry(rl("help_viewer"), DesktopNames.KDE_HELP),
                    Map.entry(rl("media_player"), DesktopNames.KDE_MEDIA_PLAYER),
                    Map.entry(rl("disks"), DesktopNames.KDE_DISKS)),
                    SoftwareHouse.KDE_GUILD, MEDIA_IN_MENU),
            new DesktopEnvironmentDef(rl("gnome"), "GNOME", PanelStyle.GNOME, GNOME_APPS, Map.of(
                    rl("files"), DesktopNames.GNOME_FILES, rl("editor"), DesktopNames.GNOME_EDITOR,
                    rl("command_prompt"), DesktopNames.GNOME_TERMINAL, rl("calculator"), DesktopNames.GNOME_CALCULATOR,
                    rl("system_monitor"), DesktopNames.GNOME_MONITOR, rl("settings"), DesktopNames.GNOME_SETTINGS,
                    rl("this_pc"), DesktopNames.GNOME_THIS_PC, rl("media_player"), DesktopNames.GNOME_MEDIA_PLAYER,
                    rl("task_manager"), DesktopNames.PROCESSES),
                    SoftwareHouse.GNOME_TRUST, MEDIA_IN_MENU),
            new DesktopEnvironmentDef(rl("cinnamon"), "Cinnamon", PanelStyle.CINNAMON, BUILTIN_APPS, Map.of(
                    rl("files"), DesktopNames.CINNAMON_FILES, rl("editor"), DesktopNames.CINNAMON_EDITOR,
                    rl("command_prompt"), DesktopNames.CINNAMON_TERMINAL,
                    rl("calculator"), DesktopNames.CINNAMON_CALCULATOR,
                    rl("system_monitor"), DesktopNames.CINNAMON_MONITOR, rl("task_manager"), DesktopNames.PROCESSES,
                    rl("settings"), DesktopNames.CINNAMON_SETTINGS, rl("this_pc"), DesktopNames.CINNAMON_THIS_PC,
                    rl("media_player"), DesktopNames.CINNAMON_MEDIA_PLAYER),
                    SoftwareHouse.SPEARMINT, MINT_TOOLS),
            /*
             * CDE keeps its own names for what it bundles, which are plainer than anybody else's: it called a
             * file manager the File Manager. Its settings are the Style Manager, as they were, and its help the
             * Help Viewer.
             */
            new DesktopEnvironmentDef(rl("cde"), "CDE", PanelStyle.CDE, CDE_APPS, Map.of(
                    rl("files"), DesktopNames.CDE_FILES, rl("editor"), DesktopNames.CDE_EDITOR,
                    rl("command_prompt"), DesktopNames.CDE_TERMINAL, rl("calculator"), DesktopNames.CDE_CALCULATOR,
                    rl("system_monitor"), DesktopNames.CDE_MONITOR, rl("task_manager"), DesktopNames.CDE_PROCESSES,
                    rl("settings"), DesktopNames.CDE_SETTINGS,
                    rl("help_viewer"), DesktopNames.CDE_HELP, rl("media_player"), DesktopNames.CDE_MEDIA_PLAYER),
                    SoftwareHouse.OPEN_DESK_CONSORTIUM, MEDIA_IN_MENU),
            // OpenWindows on Solarix 2: OPEN LOOK's desk, its DeskSet named as Sun named it.
            new DesktopEnvironmentDef(rl("openwindows"), "OpenWindows", PanelStyle.OPEN_LOOK, OPENWINDOWS_APPS,
                    Map.of(rl("files"), DesktopNames.OW_FILES, rl("command_prompt"), DesktopNames.OW_TERMINAL,
                            rl("editor"), DesktopNames.OW_EDITOR, rl("calculator"), DesktopNames.OW_CALCULATOR,
                            rl("settings"), DesktopNames.OW_SETTINGS, rl("help_viewer"), DesktopNames.OW_HELP,
                            rl("task_manager"), DesktopNames.OW_PROCESSES),
                    SoftwareHouse.SUN_MESOSYSTEMS, Set.copyOf(OPENWINDOWS_APPS)),
            // CTWM on NetBSD: X's clients under its window manager.
            new DesktopEnvironmentDef(rl("ctwm"), "CTWM", PanelStyle.CTWM, CTWM_APPS,
                    Map.of(rl("command_prompt"), DesktopNames.CTWM_TERMINAL, rl("system_monitor"),
                            DesktopNames.CTWM_MONITOR, rl("editor"), DesktopNames.CTWM_EDITOR, rl("calculator"),
                            DesktopNames.CTWM_CALCULATOR, rl("help_viewer"), DesktopNames.CTWM_HELP,
                            rl("task_manager"), DesktopNames.PROCESSES),
                    SoftwareHouse.FLAGSTAFF_FOUNDATION, Set.copyOf(CTWM_APPS)),
            // Droidix on the PC: its shelf and launcher, with the Droidix Store's apps a PC has.
            new DesktopEnvironmentDef(rl("droidix"), "Droidix", PanelStyle.DROIDIX, DROIDIX_APPS,
                    Map.of(rl("help_viewer"), DesktopNames.DROIDIX_HELP, rl("editor"), DesktopNames.DROIDIX_EDITOR,
                            rl("media_player"), DesktopNames.DROIDIX_MEDIA_PLAYER, rl("network"),
                            DesktopNames.DROIDIX_ITEMS, rl("crypto_wallet"), DesktopNames.DROIDIX_WALLET,
                            rl("messenger"), DesktopNames.DROIDIX_MESSENGER, rl("chromo"),
                            DesktopNames.DROIDIX_CHROMO, rl("droidix_store"), DesktopNames.DROIDIX_STORE,
                            rl("droidix_network"), DesktopNames.DROIDIX_NETWORK),
                    SoftwareHouse.DOODLE, Set.copyOf(DROIDIX_APPS)),
            // ChromoOS keeps no app on its wallpaper: they are on the shelf and in the launcher.
            new DesktopEnvironmentDef(rl("chromo_os"), "ChromoOS", PanelStyle.CHROMO, CHROMO_APPS, Map.of(
                    rl("help_viewer"), DesktopNames.CHROMO_HELP, rl("editor"), DesktopNames.CHROMO_EDITOR,
                    rl("command_prompt"), DesktopNames.CHROMO_TERMINAL,
                    rl("system_monitor"), DesktopNames.CHROMO_MONITOR,
                    rl("media_player"), DesktopNames.CHROMO_MEDIA_PLAYER),
                    SoftwareHouse.DOODLE, Set.copyOf(CHROMO_APPS)),
            /*
             * Quince's desktops, one per system under the system's id. Nothing of theirs lies on the desktop but the
             * disks and the Trash: their programs are opened from the Seeker, the fruit's menu and, from Quince OS X,
             * the Dock.
             */
            quinceDesktop("quince_system", "Quince System", PanelStyle.QUINCE_CLASSIC, QUINCE_SYSTEM_APPS,
                    QUINCE_CLASSIC_NAMES),
            quinceDesktop("quince_os_9", "Quince OS 9", PanelStyle.QUINCE_CLASSIC, QUINCE_OS_9_APPS,
                    QUINCE_OS_9_NAMES),
            quinceDesktop("quince_os_x", "Quince OS X", PanelStyle.QUINCE_X, QUINCE_X_APPS, QUINCE_X_NAMES),
            quinceDesktop("quince_os_x_server", "Quince OS X Server", PanelStyle.QUINCE_X, QUINCE_SERVER_APPS,
                    QUINCE_X_NAMES),
            quinceDesktop("quinceos", "quinceOS", PanelStyle.QUINCE_X, QUINCE_X_APPS, QUINCE_X_NAMES),
            quinceDesktop("quinceos_30", "quinceOS 30", PanelStyle.QUINCE_X, QUINCE_X_APPS, QUINCE_X_NAMES)
    );

    /** The built-in desktop environments, so tooling reads them from one source. */
    public static List<DesktopEnvironmentDef> builtinDesktops() {
        return BUILTIN_DESKTOPS;
    }

    /** One of Quince's desktops: its own house's, with none of what it bundles lying on the desktop. */
    private static DesktopEnvironmentDef quinceDesktop(final String id, final String name, final PanelStyle style,
                                                       final List<ResourceLocation> apps,
                                                       final Map<ResourceLocation, TextKey> names) {
        return new DesktopEnvironmentDef(rl(id), name, style, apps, names, SoftwareHouse.QUINCE, Set.copyOf(apps));
    }

    private static void registerDesktops() {
        for (final DesktopEnvironmentDef desktop : BUILTIN_DESKTOPS) {
            JsComputersApi.registerDesktop(desktop);
        }
    }

    /**
     * The built-in operating spaces: the one MC-NET ships with, and BorderLink's on a WAN Gateway Computer.
     *
     * <p>The first's name is the Network Interactor's, because it is the same thing that runs as a window on a
     * desktop and at the prompt: one way of working a network, drawn wherever the machine can draw it.
     */
    private static final List<OperatingSpaceDef> BUILTIN_SPACES = List.of(
            new OperatingSpaceDef(rl("interactor"), "Interactor", SoftwareHouse.NOUVELL),
            // BorderLink's panel on a gateway that runs MC-NET, which has no desktop to put a window on.
            new OperatingSpaceDef(rl("borderlink"), "BorderLink", SoftwareHouse.NOUVELL)
    );

    /** The built-in operating spaces, so tooling reads them from one source. */
    public static List<OperatingSpaceDef> builtinSpaces() {
        return BUILTIN_SPACES;
    }

    private static void registerSpaces() {
        for (final OperatingSpaceDef space : BUILTIN_SPACES) {
            JsComputersApi.registerSpace(space);
        }
    }

    /** Where an operating space runs: on a network system, which is the only kind that has one. */
    private static final Set<Platform> NET_ONLY = Set.of(Platform.MC_NET);

    /* What runs on every system, at a terminal as well as on a desktop; Droidix keeps to its own Store's apps. */
    private static final Set<Platform> ALL_PLATFORMS = Set.of(Platform.MC_DOS, Platform.MC_NET, Platform.FRAMES,
            Platform.LINUX, Platform.FREEBSD, Platform.OPENBSD, Platform.NETBSD, Platform.UNIX, Platform.SOLARIX,
            Platform.PK_UX, Platform.QUINCE);

    /** Every system whose prompt is a thing that can be opened: every one but the network's and Droidix. */
    private static final Set<Platform> PROMPT_PLATFORMS = Set.of(Platform.MC_DOS, Platform.FRAMES, Platform.LINUX,
            Platform.FREEBSD, Platform.OPENBSD, Platform.NETBSD, Platform.UNIX, Platform.SOLARIX, Platform.PK_UX,
            Platform.QUINCE);

    /** Where {@code vi} comes bundled: the systems that have their own, the BSDs and the Unixes, and nowhere else. */
    private static final Set<Platform> BSDS_AND_UNIX = Set.of(Platform.FREEBSD, Platform.OPENBSD, Platform.NETBSD,
            Platform.UNIX, Platform.SOLARIX, Platform.PK_UX);

    /** Where {@code ee} comes bundled: FreeBSD alone. */
    private static final Set<Platform> FREEBSD_ONLY = Set.of(Platform.FREEBSD);

    /**
     * The built-in program descriptors, in desktop launcher order (the built-in apps first, then the
     * installables). Built eagerly as a static list so both the runtime registration and datagen (which does
     * not run common setup) read from the same single source. Hardware minimums are conservative balancing
     * estimates; {@code hostScope} replaces the old per-program install special cases.
     */
    private static final List<ProgramSpec> BUILTIN_PROGRAMS = List.of(
            /*
             * Built-in Frames apps: pre-installed, no install disc, always present on a Frames desktop (subject
             * to host scope and OS rank). These used to be a hardcoded launcher list.
             * The built-in apps carry no house of their own: Files is Midsoft's on Frames and the KDE Guild's on
             * Plasma. The network tools are the exception: they are the hardware house's wherever they run.
             */
            ProgramSpec.of(rl("network"), "network", true, DESKTOPS_AND_DROIDIX, 0, ProgramKind.APP, 0, HostScope.ANY)
                    .named("Network").described("Browse the storage and machines on this computer's network.")
                    .withHouse(SoftwareHouse.JSC),
            /*
             * "This PC" is a Frames idea: the machine itself, its disks and what fills them. KDE Plasma,
             * GNOME and Cinnamon bundle it too, under their own names (Info Center, About, System Info),
             * where it shows a plainer page instead: the system and the hardware it runs on, nothing to
             * browse. Linux keeps its device list in the file manager and the detail in a disks utility,
             * which is what the Disks program below is.
             */
            ProgramSpec.of(rl("this_pc"), "thispc", true, THIS_PC_SYSTEMS, 0, ProgramKind.APP, 0, HostScope.ANY)
                    .named("This PC").described("The machine itself: its hardware, its disks and what fills them."),
            /*
             * The Linux desktops' disk tool (computers/docs/design/storage-devices.md): GNOME's Disks, which Cinnamon
             * ships too, and the KDE Partition Manager on KDE Plasma; each lists the disks' partitions and makes,
             * formats, resizes and deletes them.
             */
            ProgramSpec.of(rl("disks"), "disks", true, LINUX_ONLY, 0, ProgramKind.APP, 0, HostScope.ANY)
                    .named("Disks").described("The disks and their partitions: make, format, resize and delete"
                            + " them, or give a disk a new table."),
            // Frames' Disk Management, from XP on, which Computer Management opens: the volumes and the disks' map.
            ProgramSpec.of(rl("disk_management"), "diskmgmt", true, FRAMES_ONLY, 0, ProgramKind.APP, 2, HostScope.ANY)
                    .named("Disk Management").described("The disks and their volumes: format, shrink, extend,"
                            + " delete or make one, and turn an empty disk from MBR to GPT or back."),
            // Frames' firewall console, from Frames 7 on, as wf.msc opens it (computers/docs/design/internet.md).
            ProgramSpec.of(rl("frames_firewall"), "wf", true, FRAMES_ONLY, 0, ProgramKind.APP, 3, HostScope.ANY)
                    .named("Frames Firewall with Advanced Security").described("The firewall's rules for what"
                            + " comes in and what goes out, by port and profile, and whether it is on.")
                    .withHouse(SoftwareHouse.MIDSOFT),
            // Frames' Services console, from Frames XP on, as services.msc opens it.
            ProgramSpec.of(rl("frames_services"), "services", true, FRAMES_ONLY, 0, ProgramKind.APP, 2,
                            HostScope.ANY)
                    .named("Services").described("The services the computer runs, the system's and those installed"
                            + " with sc: start, stop and restart them, and set how each starts.")
                    .withHouse(SoftwareHouse.MIDSOFT),
            // Frames' Event Viewer, from Frames XP on, as eventvwr opens it.
            ProgramSpec.of(rl("event_viewer"), "eventvwr", true, FRAMES_ONLY, 0, ProgramKind.APP, 2, HostScope.ANY)
                    .named("Event Viewer").described("What the system wrote down: each start, why the computer went"
                            + " down, its services, the programs installed and who came in over the network.")
                    .withHouse(SoftwareHouse.MIDSOFT),
            /*
             * CDE's own answer to "what is this machine": who is at it, the system and the hardware. Only CDE
             * bundles it, on every system CDE stands on; the command is named the way CDE named its tools.
             */
            ProgramSpec.of(rl("workstation_info"), "dtwsinfo", true, CDE_SYSTEMS, 0, ProgramKind.APP, 0, HostScope.ANY)
                    .named("Workstation Info")
                    .described("Who is at this workstation, the system it runs and the hardware it runs on.")
                    .withHouse(SoftwareHouse.OPEN_DESK_CONSORTIUM),
            /*
             * Help, which every desktop has in its own form and under its own name: Frames 95's Help Topics, the
             * Help and Support of XP and 7, Get Help on 10 and 11, KDE's Help Center, GNOME's and Cinnamon's Help,
             * and CDE's Help Viewer. What it shows is the manuals of the series and the machine's own manual
             * pages beside them, so it ships with the desktop rather than being installed.
             */
            ProgramSpec.of(rl("help_viewer"), "helpview", true, DESKTOPS_AND_DROIDIX, 0, ProgramKind.APP, 0,
                    HostScope.ANY)
                    .named("Help")
                    .described("The manuals of the series and this machine's own manual pages, read in a window."),
            ProgramSpec.of(rl("settings"), "settings", true, DESKTOPS_AND_DROIDIX, 0, ProgramKind.APP, 0,
                            HostScope.ANY)
                    .named("Settings").described("Change how this computer looks and behaves."),
            ProgramSpec.of(rl("files"), "files", true, DESKTOPS_AND_DROIDIX, 0, ProgramKind.APP, 0, HostScope.ANY)
                    .named("Files").described("Browse, open and organise the files on this computer's disks."),
            ProgramSpec.of(rl("editor"), "editor", true, DESKTOPS_AND_DROIDIX, 0, ProgramKind.APP, 0, HostScope.ANY)
                    .named("Editor").described("Write and edit text files."),
            /*
             * The Command Prompt ships with every computer that has somewhere to put it: a terminal on MC-DOS,
             * a window on a desktop. Not on a network system, whose interface is the whole screen and whose
             * prompt is a heading inside it: a window opened there would be the machine drawing a window onto
             * itself, which is the one thing that interface does not do.
             */
            ProgramSpec.of(rl("command_prompt"), "cmd", true, PROMPT_PLATFORMS, 0, ProgramKind.APP, 0, HostScope.ANY)
                    .named("Command Prompt").described("A shell: everything the machine can do, typed."),
            // Frames 95's Printers folder, every printer cabled to the machine.
            ProgramSpec.of(rl("printers"), "printers", true, FRAMES_ONLY, 0, ProgramKind.APP, 0, HostScope.ANY)
                    .named("Printers").described("The printers cabled to this computer, and the one it prints on.")
                    .withHouse(SoftwareHouse.MIDSOFT),
            // Dial-Up Networking, Frames 95's and XP's, which dials another network's modem and answers calls.
            ProgramSpec.of(rl("dial_up_networking"), "rasphone", true, FRAMES_ONLY, 0, ProgramKind.APP, 0,
                            HostScope.PERSONAL_COMPUTER)
                    .named("Dial-Up Networking").described("Dials another network's modem over the telephone, and"
                            + " answers the calls of others: the cheap, slow federation before the WAN Gateways.")
                    .withHouse(SoftwareHouse.MIDSOFT),
            // Integrity VM's manager on PK-UX, and a guest's console, which hpvmconsole and virsh console open.
            ProgramSpec.of(rl("integrity_vm_manager"), "vmmgr", true, Set.of(Platform.PK_UX), 24, ProgramKind.APP, 0,
                            HostScope.ANY)
                    .named("Integrity VM Manager")
                    .described("This server's virtual machines: what each is given, how busy it is, and its console.")
                    .withMinEra(LEGACY).withEra(STANDARD).withHouse(SoftwareHouse.PAKARD).withRam(48),
            // Ignis-UX, PK-UX's install server's window: its clients and how far each has got.
            ProgramSpec.of(rl("ignis_ux"), "ignis", true, Set.of(Platform.PK_UX), 16, ProgramKind.APP, 0,
                            HostScope.ANY)
                    .named("Ignis-UX")
                    .described("Installs PK-UX over the network on every client it names; how far each has got.")
                    .withMinEra(LEGACY).withEra(LEGACY).withHouse(SoftwareHouse.PAKARD).withRam(32),
            // OverView, Pakard's network monitoring, and Serviceward, its cluster's manager, on PK-UX.
            ProgramSpec.of(rl("overview"), "ovw", false, Set.of(Platform.PK_UX), 60, ProgramKind.APP, 0,
                            HostScope.ANY)
                    .named("OverView Network Node Manager")
                    .described("The network as a map, each node coloured by how it stands, and its alarms.")
                    .withMinEra(LEGACY).withEra(LEGACY).withHouse(SoftwareHouse.PAKARD).withRam(64),
            ProgramSpec.of(rl("serviceward"), "cmcld", false, Set.of(Platform.PK_UX), 40, ProgramKind.APP, 0,
                            HostScope.ANY)
                    .named("Serviceward Manager")
                    .described("A cluster's nodes and packages: each package runs on the first node that answers.")
                    .withMinEra(LEGACY).withEra(LEGACY).withHouse(SoftwareHouse.PAKARD).withRam(48),
            // HyperDeck, Quince's stacks of cards, on the Quince systems.
            ProgramSpec.of(rl("hyperdeck"), "hyperdeck", false, Set.of(Platform.QUINCE), 4, ProgramKind.APP, 0,
                            HostScope.ANY)
                    .named("HyperDeck")
                    .described("Stacks of cards with fields and buttons whose scripts read the network and craft.")
                    .withMinEra(VINTAGE).withEra(VINTAGE).withHouse(SoftwareHouse.QUINCE).withRam(1),
            // QuartzPress, page layout on the Quince systems of the PowerPC years; it prints books.
            ProgramSpec.of(rl("quartzpress"), "quartzpress", false, Set.of(Platform.QUINCE), 24, ProgramKind.APP, 0,
                            HostScope.ANY)
                    .named("QuartzPress")
                    .described("Lays out a publication on master pages and prints it as bound books.")
                    .withMinEra(LEGACY).withEra(LEGACY).withHouse(SoftwareHouse.QUINCE).withRam(8),
            // Harborer's engine and its desktop window, on Linux: containers that share the machine's system.
            ProgramSpec.of(rl("harborer"), "harborer", false, LINUX_ONLY, 160, ProgramKind.SERVICE, 0, HostScope.ANY)
                    .named("Harborer")
                    .described("Runs programs from images in containers that share this system.")
                    .withMinEra(TRANSITION).withEra(TRANSITION).withRam(64),
            ProgramSpec.of(rl("harborer_desktop"), "harborer-desktop", false, LINUX_ONLY, 220, ProgramKind.APP, 0,
                            HostScope.ANY)
                    .named("Harborer Desktop")
                    .described("The containers, images and logs of Harborer in a window.")
                    .withMinEra(TRANSITION).withEra(TRANSITION).withRam(256),
            // Helmsman and its dashboard, on Linux: deployments spread over the network's machines.
            ProgramSpec.of(rl("helmsman"), "helmsman", false, LINUX_ONLY, 180, ProgramKind.SERVICE, 0, HostScope.ANY)
                    .named("Helmsman")
                    .described("Keeps deployments running over a cluster of the network's machines.")
                    .withMinEra(TRANSITION).withEra(TRANSITION).withRam(256),
            ProgramSpec.of(rl("helmsman_dashboard"), "helmsman-dashboard", false, LINUX_ONLY, 40, ProgramKind.APP,
                            0, HostScope.ANY)
                    .named("Helmsman Dashboard")
                    .described("A Helmsman cluster's nodes, deployments, pods and events in a window.")
                    .withMinEra(TRANSITION).withEra(TRANSITION).withRam(128),
            // Framer, on Linux: Frames programs run without Frames, each drawn as the Frames it is told it runs on.
            ProgramSpec.of(rl("framer"), "framer", false, LINUX_ONLY, 140, ProgramKind.APP, 0, HostScope.ANY)
                    .named("Framer")
                    .described("Runs Frames programs on Linux, each seeing the Frames it asks for.")
                    .withMinEra(LEGACY).withEra(LEGACY).withRam(64),
            // Courier and Courier Tower, on Linux: playbooks run over the network's machines.
            ProgramSpec.of(rl("courier"), "courier-play", false, LINUX_ONLY, 60, ProgramKind.SERVICE, 0,
                            HostScope.ANY)
                    .named("Courier")
                    .described("Runs playbooks over the machines of an inventory, all at once.")
                    .withMinEra(TRANSITION).withEra(TRANSITION).withRam(64),
            ProgramSpec.of(rl("courier_tower"), "courier-tower", false, LINUX_ONLY, 90, ProgramKind.APP, 0,
                            HostScope.ANY)
                    .named("Courier Tower")
                    .described("Courier's jobs, their machines and their output, and templates to run again.")
                    .withMinEra(TRANSITION).withEra(TRANSITION).withRam(128),
            // Beacon, on Linux: the network's machines, items, power and alerts on a dashboard.
            ProgramSpec.of(rl("beacon"), "beacon", false, LINUX_ONLY, 96, ProgramKind.APP, 0, HostScope.ANY)
                    .named("Beacon")
                    .described("Scrapes the network every fifteen seconds and draws it on a dashboard, with alerts.")
                    .withMinEra(TRANSITION).withEra(TRANSITION).withRam(240),
            // Droidix for PCs' Your Phone: the Droidix phone the player carries.
            ProgramSpec.of(rl("your_phone"), "yourphone", true, Set.of(Platform.DROIDIX), 8, ProgramKind.APP, 0,
                            HostScope.ANY)
                    .named("Your phone")
                    .described("The Droidix phone you carry: its battery, its network, and its apps opened here.")
                    .withHouse(SoftwareHouse.DOODLE).withRam(48),
            // SAM, PK-UX's System Administration Manager.
            ProgramSpec.of(rl("sam"), "sam", true, Set.of(Platform.PK_UX), 12, ProgramKind.APP, 0, HostScope.ANY)
                    .named("System Administration Manager")
                    .described("PK-UX's administration, area by area: each opens its program or says its command.")
                    .withMinEra(LEGACY).withEra(LEGACY).withHouse(SoftwareHouse.PAKARD).withRam(32),
            // GlancePlus, Glimpse's window on PK-UX (gpm), beside the glance command.
            ProgramSpec.of(rl("glanceplus"), "gpm", true, Set.of(Platform.PK_UX), 12, ProgramKind.APP, 0,
                            HostScope.ANY)
                    .named("GlancePlus")
                    .described("The processors, the memory, the disk and the network as graphs, and what runs.")
                    .withMinEra(LEGACY).withEra(LEGACY).withHouse(SoftwareHouse.PAKARD).withRam(32),
            // Chime, DTrace's window, on Solarix 10 and later, beside the dtrace command.
            ProgramSpec.of(rl("chime"), "chime", true, Set.of(Platform.SOLARIX), 12, ProgramKind.APP,
                            SolarixFamily.SOLARIX_10, HostScope.ANY)
                    .named("Chime")
                    .described("What each program does, live: its system calls, its disk, its network, its time.")
                    .withMinEra(TRANSITION).withEra(TRANSITION).withHouse(SoftwareHouse.SUN_MESOSYSTEMS).withRam(64),
            // ZFS Administration in the Sun Java Web Console, on Solarix 10 and later.
            ProgramSpec.of(rl("zfs_admin"), "zfsadm", true, Set.of(Platform.SOLARIX), 16, ProgramKind.APP,
                            SolarixFamily.SOLARIX_10, HostScope.ANY)
                    .named("ZFS Administration")
                    .described("The storage pools, their health and their snapshots, in the Sun Java Web Console.")
                    .withMinEra(TRANSITION).withEra(TRANSITION).withHouse(SoftwareHouse.SUN_MESOSYSTEMS).withRam(96),
            // The Solaris Container Manager in the Sun Java Web Console, on Solarix 10 and later.
            ProgramSpec.of(rl("container_manager"), "scm", true, Set.of(Platform.SOLARIX), 16, ProgramKind.APP,
                            SolarixFamily.SOLARIX_10, HostScope.ANY)
                    .named("Solaris Container Manager")
                    .described("The zones of this server: their state, their CPU shares and memory, and their use.")
                    .withMinEra(TRANSITION).withEra(TRANSITION).withHouse(SoftwareHouse.SUN_MESOSYSTEMS).withRam(96),
            // The Solaris Management Console's Mounts and Shares, from Solarix 8 on.
            ProgramSpec.of(rl("smc"), "smc", true, Set.of(Platform.SOLARIX), 24, ProgramKind.APP,
                            SolarixFamily.SOLARIX_8, HostScope.ANY)
                    .named("Solaris Management Console")
                    .described("The folders this computer shares over NFS, who has them mounted, and what it reaches.")
                    .withMinEra(LEGACY).withEra(LEGACY).withHouse(SoftwareHouse.SUN_MESOSYSTEMS).withRam(64),
            // Sun Ray Server Software, which serves the Sun Ray units of its network, and its administration.
            ProgramSpec.of(rl("srss"), "utadm", false, Set.of(Platform.SOLARIX), 120, ProgramKind.SERVICE,
                            SolarixFamily.SOLARIX_8, HostScope.ANY)
                    .named("Sun Ray Server Software")
                    .described("Serves the Sun Ray units of the network: each card's session lives here.")
                    .withMinEra(LEGACY).withEra(LEGACY).withHouse(SoftwareHouse.SUN_MESOSYSTEMS).withRam(96),
            ProgramSpec.of(rl("sun_ray_admin"), "utadmin", true, Set.of(Platform.SOLARIX), 8, ProgramKind.APP,
                            SolarixFamily.SOLARIX_8, HostScope.ANY)
                    .named("Sun Ray Administration")
                    .described("The Sun Ray units that use this server, their cards and their sessions.")
                    .withMinEra(LEGACY).withEra(LEGACY).withHouse(SoftwareHouse.SUN_MESOSYSTEMS).withRam(32),
            // StellarOffice, Sun's office suite on Solarix: its Writer, from Solarix 8 on.
            ProgramSpec.of(rl("stellaroffice"), "soffice", false, Set.of(Platform.SOLARIX), 180, ProgramKind.APP,
                            SolarixFamily.SOLARIX_8, HostScope.ANY)
                    .named("StellarOffice Writer")
                    .described("Sun's word processor: styled paragraphs on a page, saved as a .sdw document.")
                    .withMinEra(LEGACY).withEra(LEGACY).withHouse(SoftwareHouse.SUN_MESOSYSTEMS).withRam(48),
            ProgramSpec.of(rl("vm_console"), "vmconsole", true, Set.of(Platform.PK_UX, Platform.LINUX,
                            Platform.SOLARIX), 4, ProgramKind.APP, 0, HostScope.ANY)
                    .named("Virtual Machine Console")
                    .described("A virtual machine's console, as the guest's own monitor would show it.")
                    .withHouse(SoftwareHouse.PAKARD).withRam(8),
            // Megashell, the Frames' second shell beside the Command Prompt, from Frames 7 on.
            ProgramSpec.of(rl("megashell"), "megashell", true, FRAMES_ONLY, 0, ProgramKind.APP, 0, HostScope.ANY)
                    .named("Megashell")
                    .described("The Frames' second shell: cmdlets and scripts of its own, the prompt's commands too.")
                    .withMinEra(TRANSITION).withEra(TRANSITION).withHouse(SoftwareHouse.MIDSOFT),
            ProgramSpec.of(rl("system_monitor"), "sysmon", true, DESKTOPS, 0, ProgramKind.APP, 0, HostScope.ANY)
                    .named("System Monitor").described("Live load, memory and running work on this machine."),
            ProgramSpec.of(rl("calculator"), "calc", true, DESKTOPS_AND_DROIDIX, 0, ProgramKind.APP, 0, HostScope.ANY)
                    .named("Calculator").described("A calculator."),
            // The Network Manager comes with every desktop, and only on the Mainframe.
            ProgramSpec.of(rl("network_manager"), "netmgr", true, DESKTOPS, 0, ProgramKind.APP, 0, HostScope.MAINFRAME)
                    .named("Network Manager")
                    .described("The Mainframe's control room: nodes, storage and operations across the network.")
                    .withHouse(SoftwareHouse.JSC),
            /*
             * The Task Manager ships with every desktop but keeps off the desktop and the Start menu: it is
             * reached by right-clicking the panel, the way it always was, so it is not in the bundled list.
             */
            ProgramSpec.of(rl("task_manager"), "taskmgr", true, DESKTOPS, 0, ProgramKind.APP, 0, HostScope.ANY)
                    .named("Task Manager")
                    .described("What this machine is running, what it is spending, and how to end it."),
            // The Frames editions' Device Manager: the machine's hardware and its ports, and a device disabled.
            ProgramSpec.of(rl("device_manager"), "devmgmt", true, FRAMES_ONLY, 0, ProgramKind.APP, 0, HostScope.ANY)
                    .named("Device Manager")
                    .described("The machine's hardware and every port it has: what is plugged into each, what is"
                            + " free, and a device disabled or enabled again."),
            /*
             * The Frames editions' Defrag: the Disk Defragmenter, Optimize Drives on 10 and 11. It repairs the
             * corrupted items on a disk and mends its bad sectors; MC-DOS has its DEFRAG and the Unix systems fsck at
             * the prompt.
             */
            ProgramSpec.of(rl("defrag"), "dfrgui", true, FRAMES_AND_QUINCE, 0, ProgramKind.APP, 0, HostScope.ANY)
                    .named("Disk Defragmenter")
                    .described("Repairs the corrupted items on a disk, gives back what it can and mends a quarter of"
                            + " its bad sectors on every pass."),
            /*
             * The Media Player comes with every desktop, under each one's own name, and plays the machine's songs and
             * its image sequences, the mod's video: a folder of pictures shown in the order of their names
             * (computers/docs/design/programs.md).
             */
            ProgramSpec.of(rl("media_player"), "media", true, DESKTOPS_AND_DROIDIX, 0, ProgramKind.APP, 0,
                            HostScope.ANY)
                    .named("Media Player")
                    .described("Plays the songs on this computer, and a folder of pictures as a film.")
                    .withRam(8),
            /*
             * Quince's own programs, which come with its systems and run on nothing else (computers/docs/design/
             * quince.md): Preview shows a picture, qTunes plays the machine's songs, Expedition is the browser
             * waiting for a web, the Quince Store serves the Mirror's programs from the Standard on, and Server Admin
             * runs the Mainframe's services on Quince OS X Server.
             */
            ProgramSpec.of(rl("preview"), "preview", true, QUINCE_ONLY, 0, ProgramKind.APP, 0, HostScope.ANY)
                    .named("Preview").described("Look at a picture on this computer.")
                    .withHouse(SoftwareHouse.QUINCE),
            ProgramSpec.of(rl("qtunes"), "qtunes", true, QUINCE_ONLY, 0, ProgramKind.APP, 0, HostScope.ANY)
                    .named("qTunes").described("Play the songs on this computer, and keep them in lists.")
                    .withHouse(SoftwareHouse.QUINCE),
            ProgramSpec.of(rl("system_profiler"), "system_profiler", true, QUINCE_ONLY, 0, ProgramKind.APP, 0,
                            HostScope.ANY)
                    .named("Quince System Profiler")
                    .described("The computer, its processor and speed, AltiVec and its memory.")
                    .withHouse(SoftwareHouse.QUINCE),
            ProgramSpec.of(rl("quince_console"), "console", true, QUINCE_ONLY, 0, ProgramKind.APP, 0, HostScope.ANY)
                    .named("Console").described("What the system wrote down, from this startup and the ones before"
                            + " it: why the computer went down, its services and its programs.")
                    .withHouse(SoftwareHouse.QUINCE),
            // The browsers of the eras, each bundled where its real one shipped (computers/docs/design/internet.md).
            ProgramSpec.of(rl("mosaik"), "mosaik", true, MOSAIK_SYSTEMS, 2, ProgramKind.APP, 0, HostScope.ANY)
                    .named("Mosaik").described("Browse the World Wide Web: pages of words and links, on a grey page.")
                    .withEra(VINTAGE).withHouse(SoftwareHouse.SUPERCRAFTING_CENTER).withRam(2),
            ProgramSpec.of(rl("netscope"), "netscape", true, BROWSER_SYSTEMS, 8, ProgramKind.APP, 0, HostScope.ANY)
                    .named("Netscope Navigator").described("Browse the web, its sites and its secure pages.")
                    .withEra(LEGACY).withHouse(SoftwareHouse.NETSCOPE).withRam(12),
            ProgramSpec.of(rl("internet_expedition"), "expedition", true, FRAMES_ONLY, 10, ProgramKind.APP,
                            0, HostScope.ANY)
                    .named("Internet Expedition").described("Browse the web, the Midsoft Network its start.")
                    .withEra(LEGACY).withHouse(SoftwareHouse.MIDSOFT).withRam(16),
            ProgramSpec.of(rl("fireferret"), "fireferret", true, BROWSER_SYSTEMS, 30, ProgramKind.APP, 0,
                            HostScope.ANY)
                    .named("Fireferret").described("Browse the web in tabs.")
                    .withEra(TRANSITION).withHouse(SoftwareHouse.FIREFERRET_FOUNDATION).withRam(48),
            ProgramSpec.of(rl("chromo"), "chromo", false, CHROMO_SYSTEMS, 120, ProgramKind.APP, 0, HostScope.ANY)
                    .named("Chromo").described("Browse the web, fast, a tab to each site.")
                    .withMinEra(STANDARD).withEra(STANDARD).withHouse(SoftwareHouse.DOODLE).withRam(96),
            ProgramSpec.of(rl("safaro"), "safaro", true, QUINCE_ONLY, 40, ProgramKind.APP, 0, HostScope.ANY)
                    .named("Safaro").described("Browse the web, the address in the middle of the toolbar.")
                    .withEra(TRANSITION).withHouse(SoftwareHouse.QUINCE).withRam(40),
            ProgramSpec.of(rl("ledge"), "ledge", true, FRAMES_ONLY, 150, ProgramKind.APP, 0, HostScope.ANY)
                    .named("Ledge").described("Browse the web, Midsoft's browser of today.")
                    .withEra(STANDARD).withHouse(SoftwareHouse.MIDSOFT).withRam(96),
            /*
             * Remote Desktop Connection (computers/docs/design/programs.md): the Frames' own way to another
             * computer's screen over RDP, from XP on.
             */
            ProgramSpec.of(rl("remote_desktop_connection"), "mstsc", true, FRAMES_ONLY, 0, ProgramKind.APP, 0,
                            HostScope.ANY)
                    .named("Remote Desktop Connection")
                    .described("Use another computer's desktop from this one, by its name or address.")
                    .withMinEra(LEGACY).withEra(LEGACY).withHouse(SoftwareHouse.MIDSOFT).withRam(8),
            /*
             * The other systems' ways to another computer's screen (computers/docs/design/programs.md): PC Elsewhere
             * of the Frames 95 days, sold on its own; GNOME's Connections and KDE's KRDC; the VNC viewer the Unix
             * workstations ran under CDE; and the Quince's Screen Sharing.
             */
            ProgramSpec.of(rl("pc_elsewhere"), "awrem32", false, FRAMES_ONLY, 8, ProgramKind.APP, 0, HostScope.ANY)
                    .named("PC Elsewhere")
                    .described("Call a host over the network or the telephone line and use its screen; a computer"
                            + " with it waits for calls.")
                    .withEra(LEGACY).withHouse(SoftwareHouse.SEMANTIC).withRam(8),
            ProgramSpec.of(rl("connections"), "gnome-connections", true, LINUX_ONLY, 0, ProgramKind.APP, 0,
                            HostScope.ANY)
                    .named("Connections").described("Use another computer's screen over VNC or RDP.")
                    .withMinEra(STANDARD).withEra(STANDARD).withHouse(SoftwareHouse.GNOME_TRUST).withRam(32),
            ProgramSpec.of(rl("krdc"), "krdc", true, LINUX_ONLY, 0, ProgramKind.APP, 0, HostScope.ANY)
                    .named("KRDC").described("Use another computer's screen over VNC or RDP.")
                    .withEra(TRANSITION).withHouse(SoftwareHouse.KDE_GUILD).withRam(32),
            ProgramSpec.of(rl("vnc_viewer"), "vncviewer", true, VNC_VIEWER_SYSTEMS, 0, ProgramKind.APP, 0,
                            HostScope.ANY)
                    .named("VNC Viewer").described("Use another computer's screen over VNC; F8 for its menu.")
                    .withEra(LEGACY).withHouse(SoftwareHouse.OLIVINE_LAB).withRam(4),
            ProgramSpec.of(rl("screen_sharing"), "screensharing", true, QUINCE_ONLY, 0, ProgramKind.APP, 0,
                            HostScope.ANY)
                    .named("Screen Sharing").described("See and use another Quince's screen, the two of you at once.")
                    .withEra(TRANSITION).withHouse(SoftwareHouse.QUINCE).withRam(24),
            // TeamPeeker: any system, any federated network, by a name and a one-time code; free for personal use.
            ProgramSpec.of(rl("teampeeker"), "teampeeker", false, TEAMPEEKER_SYSTEMS, 40, ProgramKind.APP, 0,
                            HostScope.ANY)
                    .named("TeamPeeker")
                    .described("Peek at a partner's computer by its name and code, or let someone peek at this one.")
                    .withMinEra(LEGACY).withEra(LEGACY).withHouse(SoftwareHouse.TEAMPEEKER).withRam(48),
            ProgramSpec.of(rl("postie"), "postie", false, DESKTOPS, 90, ProgramKind.APP, 0, HostScope.ANY)
                    .named("Postie").described("Try a server's routes: send a request by hand and read the answer.")
                    .withMinEra(STANDARD).withEra(STANDARD).withHouse(SoftwareHouse.POSTIE_LABS).withRam(64),
            ProgramSpec.of(rl("quince_store"), "store", true, QUINCE_ONLY, 0, ProgramKind.APP, 0, HostScope.ANY)
                    .named("Quince Store").described("Get the programs the network's Mirror serves, all for free.")
                    .withMinEra(STANDARD).withEra(STANDARD).withHouse(SoftwareHouse.QUINCE),
            // The Droidix Store on a PC: the apps the network's Mirror serves it, as its phones' store does theirs.
            ProgramSpec.of(rl("droidix_store"), "droidix-store", true, Set.of(Platform.DROIDIX), 0, ProgramKind.APP, 0,
                            HostScope.ANY)
                    .named("Droidix Store").described("Get the apps the network's Mirror serves, all for free.")
                    .withMinEra(HardwareEra.EXA).withEra(HardwareEra.EXA).withHouse(SoftwareHouse.DOODLE),
            // And its Network: every machine of the network and how busy it is, from any PC on it.
            ProgramSpec.of(rl("droidix_network"), "droidix-network", true, Set.of(Platform.DROIDIX), 0,
                            ProgramKind.APP, 0, HostScope.ANY)
                    .named("Droidix Network").described("Every machine of the network: which are up, and how busy.")
                    .withMinEra(HardwareEra.EXA).withEra(HardwareEra.EXA).withHouse(SoftwareHouse.DOODLE),
            ProgramSpec.of(rl("server_admin"), "serveradmin", true, QUINCE_ONLY, 0, ProgramKind.APP, 0,
                            HostScope.MAINFRAME)
                    .named("Server Admin").described("Start and stop the services this Mainframe runs.")
                    .withHouse(SoftwareHouse.QUINCE),
            /*
             * Linux Mint's own two (computers/docs/design/operating-systems.md), which its installer lays down and no
             * other distribution has: the Software Manager, Mint's store over the Mirror's catalogue, and the Update
             * Manager. And the live medium's Install Linux Mint, which only its live desktop shows.
             */
            ProgramSpec.of(rl("software_manager"), "mintinstall", true, LINUX_ONLY, 0, ProgramKind.APP, 0,
                            HostScope.ANY)
                    .named("Software Manager").described("Find and install the programs the network's Mirror serves.")
                    .withMinEra(STANDARD).withEra(STANDARD).withHouse(SoftwareHouse.SPEARMINT).withRam(64),
            ProgramSpec.of(rl("update_manager"), "mintupdate", true, LINUX_ONLY, 0, ProgramKind.APP, 0,
                            HostScope.ANY)
                    .named("Update Manager")
                    .described("Bring the programs and the desktop up to the Mirror's versions.")
                    .withMinEra(STANDARD).withEra(STANDARD).withHouse(SoftwareHouse.SPEARMINT).withRam(32),
            ProgramSpec.of(rl("software_sources"), "mintsources", true, LINUX_ONLY, 0, ProgramKind.APP, 0,
                            HostScope.ANY)
                    .named("Software Sources")
                    .described("Choose the mirrors the package manager installs from, here or across the federation.")
                    .withMinEra(STANDARD).withEra(STANDARD).withHouse(SoftwareHouse.SPEARMINT).withRam(16),
            ProgramSpec.of(rl("live_installer"), "ubiquity", true, LINUX_ONLY, 0, ProgramKind.APP, 0, HostScope.ANY)
                    .named("Install Linux Mint").described("Install the system on this computer's disk.")
                    .withMinEra(STANDARD).withEra(STANDARD).withHouse(SoftwareHouse.SPEARMINT),
            // CachyOS Hello, which CachyOS lays down with it and opens on its first start; of CachyOS's own era.
            ProgramSpec.of(rl("cachyos_hello"), "cachyos-hello", false, LINUX_ONLY, 4, ProgramKind.APP, 0,
                            HostScope.ANY)
                    .named("CachyOS Hello").described("Keep CachyOS up to date, and find your way around it.")
                    .withEra(ADVANCED).withHouse(SoftwareHouse.CACHY_WORKS),
            // What the two Frames servers open on, each laid down with its own.
            ProgramSpec.of(rl("manage_your_server"), "mys", true, FRAMES_ONLY, 2, ProgramKind.APP, 0, HostScope.ANY)
                    .named("Manage Your Server")
                    .described("What this server does for the network, and the way to look after each of it.")
                    .withMinEra(LEGACY).withEra(LEGACY).withHouse(SoftwareHouse.MIDSOFT),
            ProgramSpec.of(rl("initial_configuration"), "oobe", true, FRAMES_ONLY, 2, ProgramKind.APP, 0,
                            HostScope.ANY)
                    .named("Initial Configuration Tasks")
                    .described("What to set on a new server, beside how it is set now.")
                    .withMinEra(TRANSITION).withEra(TRANSITION).withHouse(SoftwareHouse.MIDSOFT),
            // Calamares, the installer NixOS's and CachyOS's live desktops offer, opening over the session as Mint's.
            ProgramSpec.of(rl("calamares"), "calamares", true, LINUX_ONLY, 0, ProgramKind.APP, 0, HostScope.ANY)
                    .named("Installer").described("Install the system on this computer's disk.")
                    .withMinEra(TRANSITION).withEra(TRANSITION),
            // ChromoOS Flex's own, on the desktop it is tried on from its medium.
            ProgramSpec.of(rl("chromo_installer"), "chromo-install", true, LINUX_ONLY, 0, ProgramKind.APP, 0,
                            HostScope.ANY)
                    .named("Install ChromoOS Flex").described("Install the system on this computer's disk.")
                    .withMinEra(STANDARD).withEra(STANDARD).withHouse(SoftwareHouse.DOODLE),

            /*
             * Installables. The OS rank only gates the Frames editions (a Linux distribution ranks 0, so any
             * desktop program the Mirror serves installs on it once a desktop environment is present).
             * IQL Server Management Studio: a professional network tool -> Frames XP or newer (rank 2).
             * Every installable also says the generation it was WRITTEN in (withEra): that decides the
             * medium it ships on and the year on its banner, and never where it may install. The OS rank
             * stays the gate. A modern tool that still runs on XP is Standard-era software on a DVD.
             * Each installable also names its house (withHouse): the maker on its disc and its banner.
             * And each says the RAM it holds while it runs (withRam): the balancing estimates follow the
             * generation the tool was written in, so a modern tool is the heavier one.
             */
            /*
             * The Midsoft IQL Server's studio: it opens on a network running that engine, from its 2000 version on.
             * A Vintage machine has no studio; its Midsoft is worked from the prompt's iql, as the command line of
             * the time was.
             */
            ProgramSpec.of(rl("isms"), "isms", false, DESKTOPS, 128, ProgramKind.APP, 2, HostScope.ANY)
                    .named("IQL Server Management Studio")
                    .described("Query the network in IQL, trace its work, look after the index and the locks, and"
                            + " run its jobs from one console.")
                    .withMinEra(LEGACY).withEra(STANDARD).withHouse(SoftwareHouse.MIDSOFT).withRam(128)
                    .requiring(ProgramRequirement.engine(rl("iqlengine"), "2000")),
            /*
             * The Midsoft IQL Server is the Network Operations Engine every Mainframe ships with (the ISMS is its
             * studio): every platform and every system, lives on the Mainframe, in a version for each age.
             */
            ProgramSpec.of(rl("iqlengine"), "iqlengine", false, ALL_PLATFORMS, 32, ProgramKind.NETWORK_ENGINE, 0,
                            HostScope.MAINFRAME)
                    .named("Midsoft IQL Server")
                    .described("The engine that plans the network's work and answers it in IQL. The ISMS is its"
                            + " studio.")
                    .withEra(LEGACY).withHouse(SoftwareHouse.MIDSOFT).withRam(24),
            /*
             * NextgreIQL, the explicit engine, from the Legacy on: it keeps more of what it measured than the Midsoft
             * IQL Server does, and weighs more plans, so it asks for more memory. Its studio needs it running.
             */
            ProgramSpec.of(rl("nextgreiql"), "nextgreiql", false, ALL_PLATFORMS, 32, ProgramKind.NETWORK_ENGINE, 0,
                            HostScope.MAINFRAME)
                    .named("NextgreIQL")
                    .described("The engine that shows how it plans the network's work, and lets you take part in"
                            + " the planning.")
                    .withMinEra(LEGACY).withEra(LEGACY).withHouse(SoftwareHouse.NEXTGRE).withRam(48),
            /*
             * Prophet YourIQL, the light and popular engine, from the Legacy on: plain IQL, fast and light on memory,
             * its features by version (views and procedures from 5.0).
             */
            ProgramSpec.of(rl("youriql"), "youriql", false, ALL_PLATFORMS, 32, ProgramKind.NETWORK_ENGINE, 0,
                            HostScope.MAINFRAME)
                    .named("Prophet YourIQL")
                    .described("The light and popular engine: plain IQL, fast and light on memory.")
                    .withMinEra(LEGACY).withEra(LEGACY).withHouse(SoftwareHouse.PROPHET).withRam(24),
            /*
             * The Prophet Database, the enterprise engine, in every age: it keeps states, catalogues, a standby and
             * statistics of its own, and is the heaviest engine on a Mainframe's memory. Its studio and its console
             * need it running.
             */
            ProgramSpec.of(rl("prophetdb"), "prophetdb", false, ALL_PLATFORMS, 64, ProgramKind.NETWORK_ENGINE, 0,
                            HostScope.MAINFRAME)
                    .named("Prophet Database")
                    .described("The enterprise engine: told what state the network is to keep, it gets there and"
                            + " stays there; pluggable catalogues, a standby, PL/IQL.")
                    .withEra(VINTAGE).withHouse(SoftwareHouse.PROPHET).withRam(96),
            ProgramSpec.of(rl("prophet_developer"), "sqldev", false, DESKTOPS, 128, ProgramKind.APP, 2,
                            HostScope.ANY)
                    .named("Prophet IQL Developer")
                    .described("The Prophet Database's studio: its catalogues, worksheets with their plans, and its"
                            + " standby.")
                    .withMinEra(LEGACY).withEra(STANDARD).withHouse(SoftwareHouse.PROPHET).withRam(128)
                    .requiring(ProgramRequirement.engine(rl("prophetdb"), "7")),
            ProgramSpec.of(rl("prophet_console"), "prophet", false, DESKTOPS, 96, ProgramKind.APP, 2,
                            HostScope.ANY)
                    .named("Prophet Reactive Console")
                    .described("Declare the states your network keeps, watch how it holds them and what it does"
                            + " for them.")
                    .withMinEra(LEGACY).withEra(STANDARD).withHouse(SoftwareHouse.PROPHET).withRam(64)
                    .requiring(ProgramRequirement.engine(rl("prophetdb"), "7")),
            ProgramSpec.of(rl("nextgre_studio"), "nextgre", false, DESKTOPS, 96, ProgramKind.APP, 2, HostScope.ANY)
                    .named("Nextgre Planner Studio")
                    .described("Explain NextgreIQL's plans, watch what each step takes, and tune its planner.")
                    .withMinEra(LEGACY).withEra(STANDARD).withHouse(SoftwareHouse.NEXTGRE).withRam(96)
                    .requiring(ProgramRequirement.engine(rl("nextgreiql"), "7.0")),
            ProgramSpec.of(rl("youriql_workbench"), "youriql-workbench", false, DESKTOPS, 112, ProgramKind.APP, 2,
                            HostScope.ANY)
                    .named("YourIQL Workbench")
                    .described("Query YourIQL, change its rows in the grid, and draw a schema's tables as a model to"
                            + " send to the server.")
                    .withMinEra(TRANSITION).withEra(STANDARD).withHouse(SoftwareHouse.PROPHET).withRam(128)
                    .requiring(ProgramRequirement.engine(rl("youriql"), "5.0")),
            // The program of diagrams: what a factory makes, a database, a network, a server room, jobs and classes.
            ProgramSpec.of(rl("visual_paradox"), "paradox", false, DESKTOPS, 96, ProgramKind.APP, 2, HostScope.ANY)
                    .named("Visual Paradox")
                    .described("Draw what you want made and how fast, and have the machines counted and loaded; draw"
                            + " databases, networks, server rooms, automation and programs too.")
                    .withMinEra(LEGACY).withEra(STANDARD).withHouse(SoftwareHouse.JSC).withRam(96),
            // What moves in the world: Create's contraptions and trains, Create Aeronautics' ships, the Core's own.
            ProgramSpec.of(rl("contraption_manager"), "contraptions", false, DESKTOPS, 72, ProgramKind.APP, 2,
                            HostScope.ANY)
                    .named("Contraption Manager")
                    .described("Find every ship, train and crane your network reaches, see what is aboard, and work"
                            + " it from a panel with rules of its own.")
                    .withMinEra(LEGACY).withEra(STANDARD).withHouse(SoftwareHouse.JSC).withRam(64),
            // The benchmarks, one for each age: MC-DOS's index, Frames' four games, and every desktop's scores after.
            ProgramSpec.of(rl("morton_sysinfo"), "si", false, DOS_AND_FRAMES, 2, ProgramKind.APP, 0, HostScope.ANY)
                    .named("Morton SysInfo")
                    .described("Shows what the machine is and how many times an IMB PC XT, and whether its clock"
                            + " holds.")
                    .withMinEra(VINTAGE).withEra(VINTAGE).withHouse(SoftwareHouse.MORTON).withRam(1),
            ProgramSpec.of(rl("threedmarc"), "3dmarc", false, FRAMES_ONLY, 90, ProgramKind.APP, 1, HostScope.ANY)
                    .named("3DMarc 2001")
                    .described("Plays four games as fast as the graphics card draws them, and scores it.")
                    .withMinEra(LEGACY).withEra(LEGACY).withHouse(SoftwareHouse.FUTUREMARC).withRam(48),
            ProgramSpec.of(rl("nerdbench"), "nerdbench", false, DESKTOPS, 140, ProgramKind.APP, 2, HostScope.ANY)
                    .named("Nerdbench 6")
                    .described("Scores the processor and the graphics against the same machine at its own settings,"
                            + " and tells with a stress test whether an overclock holds.")
                    .withMinEra(TRANSITION).withEra(STANDARD).withHouse(SoftwareHouse.GIBBON_LABS).withRam(96),
            // The Crafting Manager installs only on a Crafting Computer -> Frames XP or newer.
            ProgramSpec.of(rl("crafting_manager"), "craftmgr", false, DESKTOPS, 128, ProgramKind.APP, 2,
                            HostScope.CRAFTING_COMPUTER)
                    .named("Crafting Manager")
                    .described("Load crafting patterns and watch the jobs the network is working through.")
                    .withEra(LEGACY).withHouse(SoftwareHouse.AUTODECK).withRam(32),
            // The Pattern Studio authors recipe files on any desktop and hands them to a linked encoder.
            ProgramSpec.of(rl("pattern_studio"), "studio", false, DESKTOPS, 96, ProgramKind.APP, 2, HostScope.ANY)
                    .named("Pattern Studio")
                    .described("Author bench, machine and multi-stage recipes, then burn them onto media at a"
                            + " linked encoder.")
                    .withEra(LEGACY).withHouse(SoftwareHouse.AUTODECK).withRam(24),
            /*
             * The Workshop works the personal-use cards with the player's own items: every windowed system from the
             * Legacy on but Frames 95 (Frames XP or newer), on a Personal Computer only.
             */
            ProgramSpec.of(rl("workshop"), "workshop", false, DESKTOPS, 64, ProgramKind.APP, 2,
                            HostScope.PERSONAL_COMPUTER)
                    .named("Workshop")
                    .described("Craft, smelt, enchant and repair with the personal-use cards in this computer.")
                    .withMinEra(LEGACY).withEra(LEGACY).withHouse(SoftwareHouse.AUTODECK).withRam(16),
            // The Cluster Manager installs only on a Cluster Management Computer -> Frames XP or newer.
            ProgramSpec.of(rl("cluster_manager"), "clustermgr", false, DESKTOPS, 96, ProgramKind.APP, 2,
                            HostScope.CLUSTER_MANAGEMENT_COMPUTER)
                    .named("Cluster Manager")
                    .described("Run every supercomputer and datacenter section on the network as one machine.")
                    .withEra(STANDARD).withHouse(SoftwareHouse.JSC).withRam(96),
            // The supercomputer's uses (servers-and-racks.md): the world's weather worked out ahead, on any desktop of
            // Frames 7 and later; the Seismic Viewer the same; Slurry, the job queue a supercomputer's nodes run.
            ProgramSpec.of(rl("weather"), "weather", false, DESKTOPS_AND_DROIDIX, 24, ProgramKind.APP, 3,
                            HostScope.ANY)
                    .named("Weather")
                    .described("The world's weather days ahead, each spell with how sure it is: as far as the"
                            + " computer that works it out sees.")
                    .withEra(STANDARD).withHouse(SoftwareHouse.JSC).withRam(48),
            ProgramSpec.of(rl("seismic_viewer"), "seisview", false, DESKTOPS, 64, ProgramKind.APP, 3, HostScope.ANY)
                    .named("Seismic Viewer")
                    .described("Opens a Seismic Survey Station's survey: the ore bodies under the ground in 3D, the"
                            + " ground in slices, each body found, and a map of it.")
                    .withEra(STANDARD).withHouse(SoftwareHouse.JSC).withRam(128),
            ProgramSpec.of(rl("slurry"), "slurry", false, LINUX_ONLY, 12, ProgramKind.SERVICE, 0, HostScope.ANY)
                    .named("Slurry")
                    .described("The supercomputers' job queue: sbatch sends a job, squeue lists them, scancel"
                            + " cancels one.")
                    .withEra(STANDARD).withHouse(SoftwareHouse.JSC).withRam(16),
            // The Gateway Manager runs on whichever computer has Network Gateways on its ports -> Frames XP or newer.
            ProgramSpec.of(rl("gateway_manager"), "gatewaymgr", false, DESKTOPS, 96, ProgramKind.APP, 2, HostScope.ANY)
                    .named("Gateway Manager")
                    .described("Manage the Network Gateways on this computer's ports, and what ComputerCraft may"
                            + " do through them.")
                    .withEra(LEGACY).withHouse(SoftwareHouse.JSC).withRam(32),
            /*
             * Nouvell BorderLink, what a WAN Gateway Computer carries its long-distance lines with: a service on the
             * gateway alone, its panel a window where the system has a desktop and the gateway's operating space on
             * MC-NET, one version for each era (computers/docs/design/network.md). Size and memory are estimates.
             */
            ProgramSpec.of(rl("borderlink"), "borderlink", false, ALL_PLATFORMS, 24, ProgramKind.HYBRID, 0,
                            HostScope.WAN_GATEWAY_COMPUTER)
                    .named("Nouvell BorderLink")
                    .described("Carries this gateway's long-distance lines: extends the network over a place with no"
                            + " Mainframe, or federates it with a network that has one, and says what each may do.")
                    .withMinEra(VINTAGE).withEra(VINTAGE).withHouse(SoftwareHouse.NOUVELL).withRam(4),
            // Lithography: the program of a computer linked to a Lithography Station from the Legacy on, which writes
            // its masks; a Vintage computer runs a Legacy station, so it comes from MC-DOS on.
            ProgramSpec.of(rl("lithography"), "litho", false, ALL_PLATFORMS, 2, ProgramKind.HYBRID, 0, HostScope.ANY)
                    .named("Midsoft Lithography")
                    .described("Shows the Lithography Stations linked to this computer and writes the mask each"
                            + " exposes through, on the Mask Blank in its slot.")
                    .withMinEra(VINTAGE).withEra(VINTAGE).withHouse(SoftwareHouse.MIDSOFT).withRam(1),
            // AutodeckCAD: Autodeck's drafting program, a professional one (two processors, as a Workstation
            // Computer has, by its workload), from MC-DOS's screen in the Vintage to the Exa's Frames 12.
            ProgramSpec.of(rl("autodeck"), "adk", false, DOS_AND_FRAMES, 8, ProgramKind.HYBRID, 0, HostScope.ANY)
                    .named("AutodeckCAD")
                    .described("Draws a structure block by block, prices it against the network's stock, requests"
                            + " what is short and sends the drawing to a Structure Projector.")
                    .withMinEra(VINTAGE).withEra(VINTAGE).withHouse(SoftwareHouse.AUTODECK).withRam(16),
            // Minesweeper: a small game available on any desktop (rank 0 = Frames 95 and newer).
            ProgramSpec.of(rl("minesweeper"), "mines", false, DESKTOPS, 16, ProgramKind.APP, 0, HostScope.ANY)
                    .named("Minesweeper").described("Minesweeper.")
                    .withEra(VINTAGE).withHouse(SoftwareHouse.MIDSOFT).withRam(1),
            // Solitaire: the card game the desktops of the Legacy on shipped with, as light as Minesweeper.
            ProgramSpec.of(rl("solitaire"), "solitaire", false, DESKTOPS, 16, ProgramKind.APP, 0, HostScope.ANY)
                    .named("Solitaire").described("Klondike solitaire, drawing one card at a time.")
                    .withEra(LEGACY).withHouse(SoftwareHouse.MIDSOFT).withRam(1),
            // Snake: the game a machine with almost nothing in it could still run.
            ProgramSpec.of(rl("snake"), "snake", false, DESKTOPS, 8, ProgramKind.APP, 0, HostScope.ANY)
                    .named("Snake").described("Snake. Eat, grow, and do not run into yourself.")
                    .withEra(VINTAGE).withHouse(SoftwareHouse.MIDSOFT).withRam(1),
            // Kubiki: the falling blocks, from the Vintage on, with its tune when the machine can play one.
            ProgramSpec.of(rl("kubiki"), "kubiki", false, DESKTOPS, 8, ProgramKind.APP, 0, HostScope.ANY)
                    .named("Kubiki").described("Turn and drop the falling blocks to fill rows and clear them.")
                    .withEra(VINTAGE).withHouse(SoftwareHouse.MIDSOFT).withRam(1),
            // 67ark: packs files into one that weighs less, which is how a small disk is made to stretch.
            ProgramSpec.of(rl("ark"), "ark", false, DESKTOPS, 24, ProgramKind.APP, 0, HostScope.ANY)
                    .named("67ark").described("Pack many files into one that weighs less, and take them back out.")
                    .withEra(LEGACY).withHouse(SoftwareHouse.VAULTIS).withRam(16),
            // Paint: a real picture in an indexed palette, which also becomes the desktop's wallpaper.
            ProgramSpec.of(rl("paint"), "paint", false, DESKTOPS, 48, ProgramKind.APP, 0, HostScope.ANY)
                    .named("Paint").described("Draw a picture, and hang it on the desktop.")
                    .withEra(LEGACY).withHouse(SoftwareHouse.BELLWETHER_LABS).withRam(32),
            // Soundfoundry: the music player, in a skin of its own that looks the same on any desktop of its age.
            ProgramSpec.of(rl("soundfoundry"), "soundfoundry", false, LATER_DESKTOPS_AND_DROIDIX, 4, ProgramKind.APP, 0,
                            HostScope.ANY)
                    .named("Soundfoundry")
                    .described("Play the songs on this computer, and bring more from your own.")
                    .withMinEra(LEGACY).withEra(LEGACY).withHouse(SoftwareHouse.VOIDSOFT).withRam(16),
            // Exceed: a sheet whose cells can ask the network what it is holding.
            ProgramSpec.of(rl("exceed"), "exceed", false, DESKTOPS, 64, ProgramKind.APP, 2, HostScope.ANY)
                    .named("Exceed").described("A sheet of cells that can ask the network what it is holding.")
                    .withEra(STANDARD).withHouse(SoftwareHouse.MIDSOFT).withRam(64),
            /*
             * The Messenger: a service on a server in a rack and a client on every computer. Its declared
             * memory is only its floor; what it really costs grows with the conversations it keeps and with
             * how many people have the messenger open, which is the whole point of it. It belongs on a
             * server rather than on the Mainframe because that is what a server is for: the Mainframe
             * orchestrates the network, the servers run the things it serves.
             */
            ProgramSpec.of(rl("messenger_service"), "msgsvc", false, ALL_PLATFORMS, 48, ProgramKind.SERVICE, 2,
                            HostScope.SERVER)
                    .named("Messenger Service")
                    .described("Keeps the network's accounts, rooms and conversations. It grows on the disk as it"
                            + " keeps them, and in memory as more people have the messenger open.")
                    .withEra(STANDARD).withHouse(SoftwareHouse.MIDSOFT).withRam(8),
            ProgramSpec.of(rl("messenger"), "messenger", false, DESKTOPS_AND_DROIDIX, 48, ProgramKind.APP, 0,
                            HostScope.ANY)
                    .named("Midsoft Messenger")
                    .described("Talk to your friends and in rooms, on this network and on the ones it trusts.")
                    .withEra(STANDARD).withHouse(SoftwareHouse.MIDSOFT).withRam(32),
            // Teracoin's software, by Blockwright: the wallet, the panel of the pools, the miner and the pool.
            ProgramSpec.of(rl("crypto_wallet"), "wallet", false, DESKTOPS_AND_DROIDIX, 32, ProgramKind.APP, 2,
                            HostScope.ANY)
                    .named("Crypto Wallet")
                    .described("Makes Teracoin wallets, sends from them, shows what they hold and prints with them.")
                    .withMinEra(TRANSITION).withEra(TRANSITION).withHouse(SoftwareHouse.BLOCKWRIGHT).withRam(64),
            ProgramSpec.of(rl("mining_panel"), "miningpanel", false, DESKTOPS, 48, ProgramKind.APP, 2,
                            HostScope.ANY)
                    .named("Mining Panel")
                    .described("Watches this network's Mining Pools: their hashrate, their blocks and their miners.")
                    .withMinEra(TRANSITION).withEra(TRANSITION).withHouse(SoftwareHouse.BLOCKWRIGHT).withRam(48),
            ProgramSpec.of(rl("miner"), "miner", false, ALL_PLATFORMS, 16, ProgramKind.APP, 2, HostScope.ANY)
                    .named("Blockwright miner")
                    .described("Spends this computer's processors and graphics cards on Teracoin, at the prompt.")
                    .withMinEra(TRANSITION).withEra(TRANSITION).withHouse(SoftwareHouse.BLOCKWRIGHT).withRam(8),
            ProgramSpec.of(rl("mining_pool"), "miningpool", false, ALL_PLATFORMS, 32, ProgramKind.SERVICE, 2,
                            HostScope.SERVER)
                    .named("Mining Pool")
                    .described("Mines with this network's miners together and shares each block it finds by the"
                            + " work each gave.")
                    .withMinEra(TRANSITION).withEra(TRANSITION).withHouse(SoftwareHouse.BLOCKWRIGHT).withRam(32),
            // Ethera's staking: Blockwright's pool and its panel, and Lightkeep, the validator client.
            ProgramSpec.of(rl("staking_pool"), "stakingpool", false, ALL_PLATFORMS, 32, ProgramKind.SERVICE, 2,
                            HostScope.SERVER)
                    .named("Staking Pool")
                    .described("Stakes Ethera for those with less than 32 ETA: every 32 ETA pooled becomes a"
                            + " validator this server signs for, its rewards shared by stake.")
                    .withMinEra(TRANSITION).withEra(TRANSITION).withHouse(SoftwareHouse.BLOCKWRIGHT).withRam(32),
            ProgramSpec.of(rl("staking_panel"), "stakingpanel", false, DESKTOPS, 48, ProgramKind.APP, 2,
                            HostScope.ANY)
                    .named("Staking Panel")
                    .described("Watches this network's Staking Pools: their stakers, their validators and their"
                            + " rewards.")
                    .withMinEra(TRANSITION).withEra(TRANSITION).withHouse(SoftwareHouse.BLOCKWRIGHT).withRam(48),
            ProgramSpec.of(rl("lightkeep"), "lightkeep", false, ALL_PLATFORMS, 24, ProgramKind.APP, 2, HostScope.ANY)
                    .named("Lightkeep")
                    .described("Ethera's validator client: signs, every epoch, for the validator keys this computer"
                            + " holds, at the prompt.")
                    .withMinEra(TRANSITION).withEra(TRANSITION).withRam(16),
            // The shop of a network's Crypto Shop Terminals, and OpenSouk, the marketplace site a server keeps.
            ProgramSpec.of(rl("shop_manager"), "shopmgr", false, DESKTOPS, 40, ProgramKind.APP, 2, HostScope.ANY)
                    .named("Shop Manager")
                    .described("What this network's Crypto Shop Terminals sell and buy, at what prices in TRC, and"
                            + " what they sold.")
                    .withMinEra(STANDARD).withEra(STANDARD).withHouse(SoftwareHouse.BLOCKWRIGHT).withRam(32),
            ProgramSpec.of(rl("opensouk"), "opensouk", false, ALL_PLATFORMS, 96, ProgramKind.SERVICE, 2,
                            HostScope.SERVER)
                    .named("OpenSouk")
                    .described("A marketplace website on this server: items, files and anything else, sold for TRC"
                            + " and held by the site until delivered.")
                    .withMinEra(STANDARD).withEra(STANDARD).withRam(64),
            // KnotHub keeps the source a network is still arguing over; Knot is what a computer reads it with.
            ProgramSpec.of(rl("knothub"), "knothub", false, ALL_PLATFORMS, 64, ProgramKind.SERVICE, 2, HostScope.SERVER)
                    .named("KnotHub")
                    .described("Keeps the source this network is still working on, revision by revision.")
                    .withEra(STANDARD).withHouse(SoftwareHouse.DAYLIGHT_FOUNDATION).withRam(16),
            ProgramSpec.of(rl("knot"), "knot", false, DESKTOPS, 48, ProgramKind.APP, 2, HostScope.ANY)
                    .named("Knot").described("Push a file to the network's repository, and see who changed what.")
                    .withEra(STANDARD).withHouse(SoftwareHouse.DAYLIGHT_FOUNDATION).withRam(32),
            /*
             * Soundfoundry Server: what a Standard Soundfoundry streams from. Its library is the songs in the
             * server's own music folder, so its disk grows with what the network sends it; its memory grows with
             * the computers listening to it, past the floor declared here.
             */
            ProgramSpec.of(rl("soundfoundry_server"), "sfserver", false, ALL_PLATFORMS, 32, ProgramKind.SERVICE, 0,
                            HostScope.SERVER)
                    .named("Soundfoundry Server")
                    .described("Streams the music catalogue and the songs this network sends it to every"
                            + " Soundfoundry on the network.")
                    .withEra(STANDARD).withHouse(SoftwareHouse.VOIDSOFT).withRam(16),
            // Storage Insights: a network dashboard -> Frames XP or newer.
            ProgramSpec.of(rl("storage_insights"), "insights", false, DESKTOPS, 64, ProgramKind.APP, 2, HostScope.ANY)
                    .named("Storage Insights")
                    .described("Where the network's storage went: biggest types, what is running low, how full"
                            + " each server is.")
                    .withEra(STANDARD).withHouse(SoftwareHouse.VAULTIS).withRam(64),
            // Craft Planner: a network planning tool -> Frames XP or newer.
            ProgramSpec.of(rl("craft_planner"), "planner", false, DESKTOPS, 64, ProgramKind.APP, 2, HostScope.ANY)
                    .named("Craft Planner")
                    .described("Plan a craft before committing it: what it needs, what is missing and what it will"
                            + " cost.")
                    .withEra(STANDARD).withHouse(SoftwareHouse.AUTODECK).withRam(64),
            /*
             * The Automation Engine is a headless Mainframe service, and the only one that keeps and fires the jobs;
             * it reaches back to Frames XP (rank 2), so a Legacy network keeps its jobs.
             */
            ProgramSpec.of(rl("automation_engine"), "autoeng", false, ALL_PLATFORMS, 32, ProgramKind.SERVICE, 2,
                            HostScope.MAINFRAME)
                    .named("Automation Engine")
                    .described("The service that keeps the network's jobs and fires them on time.")
                    .withEra(LEGACY).withHouse(SoftwareHouse.RED_CAP).withRam(64),
            // The Automation Manager is the Automation Engine's front-end -> Frames XP or newer (rank 2).
            ProgramSpec.of(rl("automation_manager"), "automgr", false, LATER_DESKTOPS, 64, ProgramKind.APP, 2,
                            HostScope.ANY)
                    .named("Automation Manager").described("Write and supervise the jobs the Automation Engine runs.")
                    .withEra(LEGACY).withHouse(SoftwareHouse.RED_CAP).withRam(96),
            /*
             * The AI (computers/docs/design/ai.md). The Neural Manager, the AI management program of every era: a
             * screen of its own on MC-DOS, a window on the desktops.
             */
            ProgramSpec.of(rl("neural_manager"), "neuralmgr", false, ALL_PLATFORMS, 16, ProgramKind.HYBRID, 0,
                            HostScope.ANY)
                    .named("Neural Manager")
                    .described("Makes, trains, loads and runs the network's models: datasets, trainings, the models"
                            + " loaded on each machine, and the synthetic share of what is stored.")
                    .withMinEra(VINTAGE).withEra(VINTAGE).withHouse(SoftwareHouse.JSC).withRam(16),
            // Each era's AI framework, which brings SAMPLE, TRAIN and INFER to the machine: no window of its own.
            ProgramSpec.of(rl("neurosim"), "neurosim", false, ALL_PLATFORMS, 2, ProgramKind.APP, 0, HostScope.ANY)
                    .named("NeuroSim")
                    .described("A neural network simulator: trains and runs small models on the processor.")
                    .withMinEra(VINTAGE).withEra(VINTAGE).withHouse(SoftwareHouse.STUTTGARD_LAB).withRam(2),
            ProgramSpec.of(rl("lantern"), "lantern", false, ALL_PLATFORMS, 8, ProgramKind.APP, 0, HostScope.ANY)
                    .named("Lantern")
                    .described("An AI framework: trains and runs models on the processors.")
                    .withMinEra(LEGACY).withEra(LEGACY).withHouse(SoftwareHouse.STUTTGARD_LAB).withRam(16),
            ProgramSpec.of(rl("theia"), "theia", false, ALL_PLATFORMS, 32, ProgramKind.APP, 0, HostScope.ANY)
                    .named("Theia")
                    .described("An AI framework of the first deep models: trains and runs them, on the graphics"
                            + " cards with a GPU toolkit.")
                    .withMinEra(TRANSITION).withEra(TRANSITION).withHouse(SoftwareHouse.STUTTGARD_LAB).withRam(64),
            ProgramSpec.of(rl("espresso"), "espresso", false, ALL_PLATFORMS, 128, ProgramKind.APP, 0, HostScope.ANY)
                    .named("Espresso")
                    .described("An AI framework that drives the graphics and compute cards itself.")
                    .withMinEra(STANDARD).withEra(STANDARD).withHouse(SoftwareHouse.STUTTGARD_LAB).withRam(256),
            // The GPU toolkit for every maker's cards, which puts them to AI work.
            ProgramSpec.of(rl("opencompute"), "opencompute", false, ALL_PLATFORMS, 64, ProgramKind.APP, 0,
                            HostScope.ANY)
                    .named("OpenCompute")
                    .described("The compute toolkit that puts any maker's graphics cards to AI work.")
                    .withMinEra(TRANSITION).withEra(TRANSITION).withHouse(SoftwareHouse.CHRONOS_GROUP).withRam(32),
            ProgramSpec.of(rl("tensorstream"), "tensorstream", false, ALL_PLATFORMS, 512, ProgramKind.APP, 0,
                            HostScope.ANY)
                    .named("TensorStream")
                    .described("An AI framework that trains and runs models across the graphics and compute cards.")
                    .withMinEra(STANDARD).withEra(STANDARD).withHouse(SoftwareHouse.DOODLE).withRam(512),
            ProgramSpec.of(rl("pylantern"), "pylantern", false, ALL_PLATFORMS, 1024, ProgramKind.APP, 0,
                            HostScope.ANY)
                    .named("PyLantern")
                    .described("Lantern's heir: the AI framework of the modern architectures.")
                    .withMinEra(ADVANCED).withEra(ADVANCED).withHouse(SoftwareHouse.METTA).withRam(1024),
            // The inference services, which load models into video memory and serve them.
            ProgramSpec.of(rl("tensorserve"), "tensorserve", false, ALL_PLATFORMS, 256, ProgramKind.SERVICE, 0,
                            HostScope.ANY)
                    .named("TensorServe")
                    .described("Loads models into video memory and serves them to the network's INFERs.")
                    .withMinEra(STANDARD).withEra(STANDARD).withHouse(SoftwareHouse.DOODLE).withRam(256),
            ProgramSpec.of(rl("vserve"), "vserve", false, ALL_PLATFORMS, 256, ProgramKind.SERVICE, 0, HostScope.ANY)
                    .named("vServe")
                    .described("An inference service that packs many models into video memory and serves them fast.")
                    .withMinEra(ADVANCED).withEra(ADVANCED).withHouse(SoftwareHouse.VSERVE_PROJECT).withRam(512),
            // The quantum computers of a network at the prompt, from their maker (computers/docs/design/quantum.md).
            ProgramSpec.of(rl("quizkit"), "quizkit", false, ALL_PLATFORMS, 512, ProgramKind.APP, 0, HostScope.ANY)
                    .named("Quizkit")
                    .described("IMB's toolkit for quantum computers, at the prompt: lists the network's and their"
                            + " jobs, and runs Shor's algorithm on a wallet's public key.")
                    .withMinEra(HardwareEra.EXA).withEra(HardwareEra.EXA).withHouse(SoftwareHouse.IMB).withRam(1024),
            /*
             * Server services: headless daemons that only make sense on a machine mounted in a rack,
             * which is what gives a server its ROLE: hardware decides capacity, software decides job.
             * Predictive Cache keeps the hot items staged, so queries this bay serves come back sooner.
             */
            ProgramSpec.of(rl("predictive_cache"), "predcache", false, ALL_PLATFORMS, 32, ProgramKind.SERVICE, 0,
                            HostScope.SERVER)
                    .named("Predictive Cache")
                    .described("Keeps this bay's most-wanted items staged in memory, cutting read latency by 15%, or"
                            + " 20% with a forecasting model loaded. Stacks with a read cache card.")
                    .withEra(STANDARD).withHouse(SoftwareHouse.VAULTIS).withRam(128),
            // Load Balancer spreads writes across the bay's drives instead of filling them in order.
            ProgramSpec.of(rl("load_balancer"), "loadbal", false, ALL_PLATFORMS, 32, ProgramKind.SERVICE, 0,
                            HostScope.SERVER)
                    .named("Load Balancer")
                    .described("Spreads writes across the bay's drives instead of filling them one after another.")
                    .withEra(LEGACY).withHouse(SoftwareHouse.JSC).withRam(16),
            /*
             * Integrity Monitor re-reads what a hot event left in doubt, so light index maintenance
             * stops being a chore (a fragmented index still wants a vacuum by hand).
             */
            ProgramSpec.of(rl("integrity_monitor"), "integrity", false, ALL_PLATFORMS, 32, ProgramKind.SERVICE, 0,
                            HostScope.SERVER)
                    .named("Integrity Monitor")
                    .described("Re-reads this bay after a hot swap, so the network index never has to doubt it.")
                    .withEra(STANDARD).withHouse(SoftwareHouse.VAULTIS).withRam(32),
            /*
             * Data Compressor packs a bay's items tighter, for more room at a slower read: a trade the player weighs
             * against the drives, worth it on a hard disk and poor on NVMe (computers/docs/design/programs.md).
             */
            ProgramSpec.of(rl("data_compressor"), "datacomp", false, ALL_PLATFORMS, 32, ProgramKind.SERVICE, 0,
                            HostScope.SERVER)
                    .named("Data Compressor")
                    .described("Packs this bay's items tighter: its drives hold a fifth more, and every read waits"
                            + " two ticks longer. Worth it on a hard disk, a poor trade on NVMe.")
                    .withEra(STANDARD).withHouse(SoftwareHouse.VAULTIS).withRam(64),
            /*
             * The Backup Service backs the network up to a Tape Library or another server's drive and puts it back:
             * its items through the network's book of losses, so a restore never makes an item twice. The Backup
             * Console is its window, the same pair as the Messenger and its service
             * (computers/docs/design/programs.md).
             */
            ProgramSpec.of(rl("backup_service"), "backupsvc", false, ALL_PLATFORMS, 48, ProgramKind.SERVICE, 0,
                            HostScope.SERVER)
                    .named("Backup Service")
                    .described("Backs this network up to a Tape Library or another server's drive, by hand or on a"
                            + " schedule, and puts it back without making an item twice.")
                    .withEra(LEGACY).withHouse(SoftwareHouse.VAULTIS).withRam(32),
            ProgramSpec.of(rl("backup_console"), "backup", false, DESKTOPS, 48, ProgramKind.APP, 0, HostScope.ANY)
                    .named("Backup Console")
                    .described("Set the network's backups, watch them run and restore them.")
                    .withEra(LEGACY).withHouse(SoftwareHouse.VAULTIS).withRam(32),
            /*
             * Easy Disc Creator copies a medium onto a blank one of the same format or a larger one, and a music disc
             * through the Vinyl RW Drive; never the network's storage (computers/docs/design/peripherals.md). On a
             * CD, from Frames 95 on.
             */
            ProgramSpec.of(rl("easy_disc_creator"), "edc", false, FRAMES_ONLY, 32, ProgramKind.APP, 0, HostScope.ANY)
                    .named("Easy Disc Creator")
                    .described("Copy a floppy disk, a disc, a USB stick or a vinyl onto a blank one.")
                    .withEra(LEGACY).withHouse(SoftwareHouse.ROXA).withRam(16),
            /*
             * Remote Control: the graphical way into the network's other machines (a headless rack server
             * above all). Any desktop, Frames XP or newer, the point-and-click twin of ssh.
             */
            ProgramSpec.of(rl("remote_control"), "remotectl", false, DESKTOPS, 48, ProgramKind.APP, 2, HostScope.ANY)
                    .named("Remote Control")
                    .described("Take over another machine on the network and use it on this screen.")
                    .withEra(STANDARD).withHouse(SoftwareHouse.MIDSOFT).withRam(48),
            /*
             * The Mirror Server (computers/docs/design/internet.md): a server that hosts repositories, a system's
             * packages, Midsoft's updates, a store, boot images or a player's programs, filled from media, from
             * other mirrors and from tape; the package managers of its network install from what it holds.
             */
            new ProgramSpec(rl("mirror_server"), "mirror-server", "", "", false, MIRROR_SERVER_SYSTEMS, 0, 0, 128,
                    ProgramKind.HYBRID, 0, HostScope.ANY, rl("mirror"), VINTAGE, null, SoftwareHouse.BUNDLED, 0,
                    ProgramRequirement.NONE)
                    .named("Mirror Server")
                    .described("Hosts repositories of packages for the network, filled from media and other mirrors.")
                    .withEra(LEGACY).withHouse(SoftwareHouse.JSC).withRam(64),
            /*
             * screenfetch: the little system-identity tool, a package the Mirror serves to any Linux, to FreeBSD
             * and to Frames, where it runs at the Command Prompt (its absence teaching the package manager:
             * 'command not found' until it is installed).
             */
            ProgramSpec.of(rl("screenfetch"), "screenfetch", false, SCREENFETCH_SYSTEMS, 4, ProgramKind.APP, 0,
                            HostScope.ANY)
                    .named("screenfetch").described("Prints the system's identity, with its distribution's logo.")
                    .withEra(LEGACY).withHouse(SoftwareHouse.ARCH_COLLECTIVE).withRam(1),
            /*
             * The Σ# toolchain: the compiler and the runtime, two packages the Mirror serves to any
             * machine of the Legacy generation or later running Frames XP or a Linux. Neither has a window
             * of its own; both are verbs at the prompt, which is where a program is written and run from.
             */
            ProgramSpec.of(rl("sgsc"), "sgsc", false, ALL_PLATFORMS, 8, ProgramKind.APP, 2, HostScope.ANY)
                    .named("Σ# Compiler").described("Compiles a Σ# program into the assembly the runtime reads.")
                    .withMinEra(LEGACY).withEra(LEGACY).withHouse(SoftwareHouse.SIGMA_FOUNDATION).withRam(16),
            /*
             * The Sigma Compiler Collection, which is the whole toolchain of the earliest machines: it writes the
             * assembly the machine already runs, so there is no runtime to install beside it. Small enough to sit
             * on a Vintage disk, and useful long past that, since a program built with it runs everywhere.
             */
            ProgramSpec.of(rl("scc"), "scc", false, ALL_PLATFORMS, 4, ProgramKind.APP, 1, HostScope.ANY)
                    .named("Σ Compiler")
                    .described("Compiles a Σ program into the assembly a machine runs. Small enough for the oldest"
                            + " of them, and the whole toolchain there, since nothing else has to be installed to"
                            + " run what it writes.")
                    .withMinEra(VINTAGE).withEra(VINTAGE).withHouse(SoftwareHouse.SIGMA_FOUNDATION).withRam(2),
            ProgramSpec.of(rl("sigma"), "sigma", false, ALL_PLATFORMS, 12, ProgramKind.SERVICE, 2, HostScope.ANY)
                    .named("Sigma Runtime")
                    .described("Runs compiled Σ# programs, and brings the 'sigma' command to the prompt.")
                    .withMinEra(LEGACY).withEra(LEGACY).withHouse(SoftwareHouse.SIGMA_FOUNDATION).withRam(24),
            /*
             * Virtual Studio: the whole workshop in one window, and the only editor that says what a call
             * will cost the program before the line is written. Frames only, and it asks the machine to
             * prove it: a quarter of a gigabyte held while it is open, which is what a program of the
             * generation after this one weighs.
             */
            ProgramSpec.of(rl("virtual_studio"), "virtualstudio", false, FRAMES_ONLY, 512, ProgramKind.APP, 2,
                            HostScope.ANY)
                    .named("Virtual Studio")
                    .described("The whole Σ# workshop in one window, and the one editor that says what a call will"
                            + " cost before it is written.")
                    .withMinEra(LEGACY).withEra(STANDARD).withHouse(SoftwareHouse.MIDSOFT).withRam(256),
            /*
             * Virtual Studio Code: the light editor for Σ#, with the machine's programs down the side
             * and its console welded into the bottom of the window, so a program is written, compiled and
             * run without leaving it. Frames XP or newer, and any Linux desktop.
             */
            ProgramSpec.of(rl("virtual_studio_code"), "virtualcode", false, LATER_DESKTOPS, 128, ProgramKind.APP, 2,
                            HostScope.ANY)
                    .named("Virtual Studio Code")
                    .described("A light editor for Σ# with the console built in: write, compile and run without"
                            + " leaving it.")
                    .withMinEra(LEGACY).withEra(STANDARD).withHouse(SoftwareHouse.MIDSOFT).withRam(48),
            /*
             * Exposure: the editor that compiles every program on the disk instead of the one in front
             * of you, so changing something shared shows which of the others stopped building. It offers
             * nothing as you type, which is the trade.
             */
            ProgramSpec.of(rl("exposure"), "exposure", false, LATER_DESKTOPS, 192, ProgramKind.APP, 2, HostScope.ANY)
                    .named("Exposure")
                    .described("An editor that compiles every program on the disk at once, so a change shows what"
                            + " else it broke.")
                    .withMinEra(LEGACY).withEra(LEGACY).withHouse(SoftwareHouse.DAYLIGHT_FOUNDATION).withRam(64),
            /*
             * Vim takes over the terminal it was started from instead of opening a window of its own,
             * which is the only reason a rack server with no graphics can be programmed at all, and why
             * it runs on every platform there is a prompt on. Four megabytes, and it shows.
             */
            ProgramSpec.of(rl("vim"), "vim", false, ALL_PLATFORMS, 8, ProgramKind.APP, 0, HostScope.ANY)
                    .named("Vim")
                    .described("A text editor that takes over the terminal it was started from, so it works where"
                            + " there is no desktop.")
                    .withMinEra(VINTAGE).withEra(VINTAGE).withHouse(SoftwareHouse.VIM_VOLUNTEERS).withRam(4),
            /*
             * Emacs is also a terminal editor and also the answer to a different question: it splits the
             * glass, so the source and what the compiler said about it are readable at once. Three times
             * the memory of Vim, which is the trade.
             */
            ProgramSpec.of(rl("emacs"), "emacs", false, ALL_PLATFORMS, 24, ProgramKind.APP, 0, HostScope.ANY)
                    .named("Emacs")
                    .described("A text editor that splits the terminal, so the source and what the compiler said"
                            + " about it are read together.")
                    .withMinEra(VINTAGE).withEra(VINTAGE).withHouse(SoftwareHouse.EMACS_COMMONS).withRam(12),
            /*
             * vi comes bundled with both systems that have their own, so it is never installed and never
             * takes a drive: FreeBSD's is nvi, UNIX System V's is the original, one engine behind both.
             */
            ProgramSpec.of(rl("vi"), "vi", true, BSDS_AND_UNIX, 2, ProgramKind.APP, 0, HostScope.ANY)
                    .named("vi")
                    .described("The text editor that comes with the system: no colour, no ruler, just the file.")
                    .withMinEra(VINTAGE).withEra(VINTAGE).withHouse(SoftwareHouse.BUNDLED).withRam(2),
            /*
             * ee is FreeBSD's own gift to newcomers: its shortcuts are written on the glass, so nobody has
             * to have met a terminal editor before to leave it again.
             */
            ProgramSpec.of(rl("ee"), "ee", true, FREEBSD_ONLY, 2, ProgramKind.APP, 0, HostScope.ANY)
                    .named("ee")
                    .described("The easy editor: its keys are written on the screen, so nothing has to be learned"
                            + " before it can be left again.")
                    .withMinEra(LEGACY).withEra(LEGACY).withHouse(SoftwareHouse.DAEMON_FOUNDATION).withRam(2),
            /*
             * The Linux desktop environments: packages that turn a TTY distribution into a graphical desktop.
             * Footprints are balancing estimates (Plasma is the heaviest, Cinnamon the lightest), and so is
             * the RAM each holds once it is up, on top of the distribution's own share: on a Legacy machine a little
             * more than one program, grown on the later eras as every program's is.
             * Each one requires the hardware generation it belongs to. KDE and GNOME are old enough to
             * run on Legacy machines; Cinnamon is a much later desktop and needs Standard hardware. A
             * Vintage computer therefore has no graphical desktop at all and lives at the TTY.
             */
            ProgramSpec.of(rl("kde_plasma"), "kde-plasma", false, LINUX_AND_BSDS, 256,
                            ProgramKind.DESKTOP_ENVIRONMENT, 0, HostScope.ANY)
                    .named("KDE Plasma").described("The KDE Plasma desktop environment.")
                    .withMinEra(LEGACY).withEra(LEGACY).withHouse(SoftwareHouse.KDE_GUILD).withRam(80),
            ProgramSpec.of(rl("gnome"), "gnome", false, LINUX_AND_BSDS, 192, ProgramKind.DESKTOP_ENVIRONMENT, 0,
                            HostScope.ANY)
                    .named("GNOME").described("The GNOME desktop environment.")
                    .withMinEra(LEGACY).withEra(LEGACY).withHouse(SoftwareHouse.GNOME_TRUST).withRam(72),
            ProgramSpec.of(rl("cinnamon"), "cinnamon", false, LINUX_AND_BSDS, 160, ProgramKind.DESKTOP_ENVIRONMENT,
                            0, HostScope.ANY)
                    .named("Cinnamon").described("The Cinnamon desktop environment.")
                    .withMinEra(STANDARD).withEra(STANDARD).withHouse(SoftwareHouse.SPEARMINT).withRam(56),
            /*
             * CDE: the desktop of the Unix workstations, and the only one UNIX has. A fraction of what the
             * later desktops weigh, which is how a Legacy machine with a few megabytes to spare runs one. UNIX
             * takes it from a medium like everything else it installs; FreeBSD takes it from its packages, and
             * a Linux distribution from the Mirror by its own package manager, as one still can.
             */
            // CTWM, the window manager NetBSD's X starts, from its pkgsrc and the Mirror.
            ProgramSpec.of(rl("ctwm"), "ctwm", false, Set.of(Platform.NETBSD), 4, ProgramKind.DESKTOP_ENVIRONMENT, 0,
                            HostScope.ANY)
                    .named("CTWM").described("The window manager NetBSD's X starts, with its workspaces.")
                    .withMinEra(LEGACY).withEra(LEGACY).withHouse(SoftwareHouse.FLAGSTAFF_FOUNDATION).withRam(2),
            // OpenWindows, Sun's OPEN LOOK desktop, which Solarix 2 lays down with it in the Vintage.
            ProgramSpec.of(rl("openwindows"), "openwin", false, Set.of(Platform.SOLARIX), 12,
                            ProgramKind.DESKTOP_ENVIRONMENT, 0, HostScope.ANY)
                    .named("OpenWindows").described("Sun's OPEN LOOK desktop.")
                    .withMinEra(VINTAGE).withEra(VINTAGE).withHouse(SoftwareHouse.SUN_MESOSYSTEMS).withRam(4),
            ProgramSpec.of(rl("cde"), "cde", false, CDE_SYSTEMS, 32, ProgramKind.DESKTOP_ENVIRONMENT, 0, HostScope.ANY)
                    .named("CDE").described("The Common Desktop Environment.")
                    .withMinEra(LEGACY).withEra(LEGACY).withHouse(SoftwareHouse.OPEN_DESK_CONSORTIUM).withRam(8),
            /*
             * The operating space MC-NET ships with, and what makes the machine more than a prompt. It goes on
             * with the system rather than being bought from the Mirror, but it is a package like any other, so
             * a player who wants nothing but the prompt takes it off and a machine that has lost it puts it
             * back. Two megabytes and a Vintage minimum, because the system it belongs to is a Vintage system.
             */
            ProgramSpec.of(rl("interactor"), "interactor", false, NET_ONLY, 2, ProgramKind.OPERATING_SPACE, 0,
                            HostScope.ANY)
                    .named("Interactor")
                    .described("The operating space a network system draws: its store, its work and its prompt, on"
                            + " the whole screen. Take it off and the machine is a prompt and nothing else.")
                    .withMinEra(VINTAGE).withEra(VINTAGE).withHouse(SoftwareHouse.NOUVELL).withRam(1)
    );

    /*
     * The ready-made websites (computers/docs/design/internet.md), found in the world on their era's media: each a
     * Setup that puts its site on a Linux or Frames server, as a service, with sample content to edit.
     */
    private static final List<ProgramSpec> READY_SITES = List.of(
            site(ReadySite.HOMEPAGE).named("Steve's Home Page")
                    .described("Website · animated pictures, a hit counter, a guestbook"),
            site(ReadySite.PORTAL).named("Overworld Portal")
                    .described("Website · news, weather, links, a search box"),
            site(ReadySite.BOARD).named("Miners Board").described("Website · forums, threads, members"),
            site(ReadySite.BLOG).named("Mining Log").described("Website · posts, comments, archives"),
            site(ReadySite.WIKI).named("BlockWiki").described("Website · pages, history, a talk page"),
            site(ReadySite.SUPPLY).named("Overworld Supply")
                    .described("Website · a shop on the network's stock"),
            site(ReadySite.STATUS).named("Factory Status")
                    .described("Website · a dashboard of machines and Operations"),
            site(ReadySite.MIRROR_PAGE).named("Mirror Front Page")
                    .described("Website · what a mirror serves, how full"),
            site(ReadySite.TOP500).named("TOP500")
                    .described("Website · the server's supercomputers, ranked by LINPACK"));
    private static final List<ProgramSpec> ALL_PROGRAMS = joined(BUILTIN_PROGRAMS, READY_SITES);

    /** The built-in program descriptors, so datagen (lang, install media) reads them from one source. */
    public static List<ProgramSpec> builtinPrograms() {
        return ALL_PROGRAMS;
    }

    private static void registerPrograms() {
        for (final ProgramSpec program : ALL_PROGRAMS) {
            JsComputersApi.registerProgram(program);
        }
        // Paint draws a picture and holds video memory while its window is open.
        GraphicsPrograms.register(rl("paint"));
    }

    private static ResourceLocation rl(String path) {
        return ResourceLocation.fromNamespaceAndPath("jsc", path);
    }

    /* A desktop's programs with more after them. */
    private static List<ResourceLocation> plus(final List<ResourceLocation> base, final ResourceLocation... more) {
        final List<ResourceLocation> out = new ArrayList<>(base);
        out.addAll(List.of(more));
        return List.copyOf(out);
    }

    /*
     * A ready-made website's Setup: on its era's medium, for a Linux or Frames server, its package its site's, and
     * wearing the box with a disc every setup wears.
     */
    private static ProgramSpec site(final ReadySite site) {
        return new ProgramSpec(rl(site.program()), site.pack(), "", "", false, SITE_SYSTEMS, 0, 0, 4,
                ProgramKind.APP, 0, HostScope.ANY, rl("setup"), VINTAGE, null, SoftwareHouse.BUNDLED, 0,
                ProgramRequirement.NONE).withEra(site.era()).withHouse(SoftwareHouse.NETSMITH).withRam(16);
    }

    private static List<ProgramSpec> joined(final List<ProgramSpec> first, final List<ProgramSpec> second) {
        final List<ProgramSpec> out = new ArrayList<>(first);
        out.addAll(second);
        return List.copyOf(out);
    }
}
