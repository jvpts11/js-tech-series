/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.os.PackageManagerKind;
import dev.jstech.computers.program.cli.man.ManCommands;
import java.util.ArrayList;
import java.util.List;

/**
 * The POSIX command set: what a shell on a {@code ShellFamily.POSIX} kernel (Linux) speaks. Every file verb
 * converts its path arguments through {@link PosixPath#toDos} and then calls the same filesystem facade the
 * DOS shell uses, so the two families share one storage model and differ only in syntax and presentation.
 * The network and program verbs are shared with the DOS set (see {@link BuiltinCommands#shared()}).
 */
public final class PosixCommands {

    private PosixCommands() {
    }

    /** The POSIX-only commands (the shared verbs are added by {@link CliCommands}). */
    public static List<ICliCommand> all() {
        final List<ICliCommand> out = new ArrayList<>(files());
        // The tools that work on lines, which are what a pipe is for.
        out.addAll(PipeCommands.posix());
        out.addAll(PosixTestCommands.all());
        // And the ways of finding out what a machine can do at all.
        out.addAll(ManCommands.posix());
        // The small tools a person reaches for without thinking.
        out.addAll(MachineToolCommands.posix());
        // And the work a machine is left with when nobody is at it.
        out.addAll(JobCommands.posix());
        // Printing a file, and seeing what waits at the printers.
        out.addAll(PrintCommands.posix());
        // What the machine is built of and what is plugged into its ports.
        out.addAll(DeviceCommands.posix());
        // This family's own words for giving a name a value and taking it away again.
        out.addAll(VariableCommands.posix());
        // What repairs a corrupted disk here, the Defrag of these systems.
        out.add(new FsckCommand());
        // Each system's own tools for its disks' partitions: fdisk, lsblk, mkfs, gpart and disklabel.
        out.addAll(DiskToolCommands.posix());
        // And the snapshots and mirrors of the copy-on-write ones: btrfs on Linux, zfs and zpool on FreeBSD.
        out.addAll(SnapshotCommands.posix());
        // OpenBSD's own tools for keeping the machine: its daemons, its patches, its firewall and doas.
        out.addAll(OpenBsdCommands.all());
        // And the Linux distributions' systemd, which keeps their services, and OpenRC, which keeps Gentoo's.
        out.addAll(SystemdCommands.all());
        out.addAll(JournalCommands.all());
        out.addAll(OpenRcCommands.all());
        // NixOS's, which make the machine what its one file says.
        out.addAll(NixCommands.all());
        // What is typed first by whoever has just put a desktop on a system with none.
        out.add(new StartxCommand());
        // A folder or a file opened on that desktop from here: xdg-open, open and each file manager by its name.
        out.addAll(OpenerCommands.posix());
        // And the Wi-Fi card's: Linux's of each age, FreeBSD's interfaces and its netif service.
        out.addAll(WifiLinuxCommands.all());
        out.addAll(WifiBsdCommands.all());
        return List.copyOf(out);
    }

    private static List<ICliCommand> files() {
        return List.of(
                new PosixFileCommands.Ls(),
                new PosixFileCommands.Pwd(),
                new PosixFileCommands.Cd(),
                new PosixFileCommands.Cat(),
                new PosixFileCommands.Rm(),
                new PosixFileCommands.Mkdir(),
                new PosixFileCommands.Rmdir(),
                new PosixFileCommands.Cp(),
                new PosixFileCommands.Mv(),
                new PosixFileCommands.Touch(),
                new PosixFileCommands.Write(),
                new PosixFileCommands.Run(),
                new PosixFileCommands.Clear(),
                new PosixFileCommands.Man(),
                new PosixSystemCommands.Uname(),
                new PosixSystemCommands.Uptime(),
                new PosixSystemCommands.Hostname(),
                new PosixFileCommands.Df(),
                new ScreenfetchCommand(),
                new FetchCommand(),
                // One package manager per distribution family; each is only available on the OS that ships it.
                new PackageCommands.PackageManagerCommand(PackageManagerKind.APT),
                new DpkgCommand(),
                new PackageCommands.PackageManagerCommand(PackageManagerKind.DNF),
                new PackageCommands.PackageManagerCommand(PackageManagerKind.PACMAN),
                new PackageCommands.PackageManagerCommand(PackageManagerKind.EMERGE),
                new PackageCommands.PackageManagerCommand(PackageManagerKind.PKG),
                // OpenBSD's, which is three tools rather than one word with verbs.
                new PackageCommands.PackageManagerCommand(PackageManagerKind.PKG_ADD),
                new PackageCommands.PackageManagerCommand(PackageManagerKind.PKG_ADD, "pkg_delete"),
                new PackageCommands.PackageManagerCommand(PackageManagerKind.PKG_ADD, "pkg_info"),
                // Quince's keg, from the Standard on, which brews only what the Mirror serves.
                new PackageCommands.PackageManagerCommand(PackageManagerKind.KEG),
                // Solarix's SVR4 tools up to Solarix 10, and Prophet's pkg from 11.
                new PackageCommands.PackageManagerCommand(PackageManagerKind.PKGADD),
                new PackageCommands.PackageManagerCommand(PackageManagerKind.PKGADD, "pkgrm"),
                new PackageCommands.PackageManagerCommand(PackageManagerKind.PKGADD, "pkginfo"),
                new PackageCommands.PackageManagerCommand(PackageManagerKind.IPS),
                // PK-UX's Software Distributor, three tools over one depot.
                new PackageCommands.PackageManagerCommand(PackageManagerKind.SWINSTALL),
                new PackageCommands.PackageManagerCommand(PackageManagerKind.SWINSTALL, "swremove"),
                new PackageCommands.PackageManagerCommand(PackageManagerKind.SWINSTALL, "swlist"),
                // NixOS's nix-env; the tools that make its machine are beside it (NixCommands).
                new PackageCommands.PackageManagerCommand(PackageManagerKind.NIX),
                // The BSDs' other way of installing: the ports tree and the builds made from it.
                new PortsCommands.Portsnap(),
                new PortsCommands.Cvs(),
                new PortsCommands.Make());
    }

}
