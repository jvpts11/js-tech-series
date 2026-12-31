/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.fs;

import dev.jstech.computers.internet.NetTools;
import dev.jstech.computers.machine.DiskTools;
import dev.jstech.computers.machine.MachineJournals;
import dev.jstech.computers.os.FileSystemType;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.ProgramVersions;
import dev.jstech.computers.os.ShellKind;
import dev.jstech.computers.os.SystemProcesses;
import dev.jstech.computers.os.boot.BootLines;
import dev.jstech.computers.os.disk.DeviceNames;
import dev.jstech.computers.os.disk.DiskReport;
import dev.jstech.computers.os.disk.PartitionRole;
import dev.jstech.computers.os.install.Installers;
import dev.jstech.computers.os.journal.JournalEntry;
import dev.jstech.computers.os.journal.JournalLines;
import dev.jstech.computers.os.journal.JournalSource;
import dev.jstech.computers.os.journal.MachineJournal;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

/**
 * What the files under {@code /etc} and the logs of a Unix-like system say, which is the machine they are on: its name,
 * its addresses, its disks, its accounts, what its kernel said as it came up
 * (computers/docs/design/operating-systems.md). They are written out as they are read, so none is ever behind the
 * machine; the file that holds its name takes one, too ({@link #holdsHostname}).
 */
public final class SettingsFiles {

    private static final String ETC = "etc/";
    /** The one account a player's computer has beside root's. */
    private static final String USER = "player";
    private static final String MASK = "255.255.0.0";
    /* A row of the table of file systems, its columns as wide as their headings. */
    private static final String FSTAB_ROW = "%-13s %-14s %-7s %-10s %-7s %s\n";
    private static final Set<String> KERNEL_LOGS = Set.of("var/log/kern.log", "var/log/boot.log",
            "var/log/dmesg.today");
    /* Where each system writes everything down, kept from one start to the next. */
    private static final Set<String> SYSTEM_LOGS = Set.of("var/log/syslog", "var/log/messages", "var/log/system.log",
            "var/log/ems.log", "var/adm/messages", "var/adm/syslog/syslog.log");
    private static final String LOGIN_LOG = "var/log/auth.log";
    private static final Set<String> HOSTNAME_FILES = Set.of("etc/hostname", "etc/hostname.hme0");

    private SettingsFiles() {
    }

    /** Whether the file at {@code path} is where a system of {@code platform} keeps the machine's name, alone. */
    public static boolean holdsHostname(final Platform platform, final String path) {
        return platform.unixLike() && HOSTNAME_FILES.contains(path);
    }

    /** What the settings file or the log at {@code path} says on that machine, or empty for any other file. */
    public static Optional<String> text(final IOsHost host, final OsDef os, final String path) {
        if (!os.platform().unixLike()) {
            return Optional.empty();
        }
        if (KERNEL_LOGS.contains(path)) {
            return Optional.of(String.join("\n", BootLines.kernelLog(host)) + "\n");
        }
        final String name = Installers.hostName(host);
        if (SYSTEM_LOGS.contains(path) || path.equals(LOGIN_LOG)) {
            return Optional.of(written(host, os, name, path.equals(LOGIN_LOG)));
        }
        final Optional<NetTools.Self> net = NetTools.self(host);
        final String file = path.startsWith(ETC) ? path.substring(ETC.length())
                : path.equals("system/etc/hosts") ? "hosts" : "";
        return switch (file) {
            case "hostname", "hostname.hme0" -> Optional.of(name + "\n");
            case "hosts" -> Optional.of(hosts(name, net));
            case "resolv.conf" -> Optional.of(net.map(SettingsFiles::resolver).orElse("# no network\n"));
            case "passwd" -> Optional.of(accounts(os));
            case "group" -> Optional.of("root:*:0:\nwheel:*:10:root," + USER + "\n" + USER + ":*:1000:\n");
            case "shadow" -> Optional.of("root:!:20000::::::\n" + USER + ":!:20000:0:99999:7:::\n");
            case "sudoers" -> Optional.of("root ALL=(ALL:ALL) ALL\n%wheel ALL=(ALL:ALL) ALL\n");
            case "profile" -> Optional.of("# /etc/profile: read by every login shell\n"
                    + "PATH=/usr/local/bin:/usr/bin:/bin:/usr/sbin:/sbin\nexport PATH\n");
            case "motd" -> Optional.of("Welcome to " + titled(os) + ".\n");
            case "issue" -> Optional.of(titled(os) + " \\n \\l\n");
            case "release" -> Optional.of("                " + titled(os) + "\n");
            case "fstab", "vfstab" -> Optional.of(table(host, os));
            case "network/interfaces" -> Optional.of("auto lo\niface lo inet loopback\n" + net.map(self ->
                    "\nauto eth0\n" + (self.address().fixed() ? "iface eth0 inet static\n    address "
                            + self.address().ipv4() + "/16\n    gateway " + self.gateway() + "\n"
                            : "iface eth0 inet dhcp\n")).orElse(""));
            case "hostname.em0" -> Optional.of(net.map(self -> self.address().fixed()
                    ? "inet " + self.address().ipv4() + " " + MASK + "\n" : "inet autoconf\n").orElse(""));
            case "rc.config.d/netconf" -> Optional.of("HOSTNAME=\"" + name + "\"\n" + net.map(self ->
                    "INTERFACE_NAME[0]=\"lan0\"\nIP_ADDRESS[0]=\"" + self.address().ipv4() + "\"\nSUBNET_MASK[0]=\""
                            + MASK + "\"\nROUTE_DESTINATION[0]=\"default\"\nROUTE_GATEWAY[0]=\"" + self.gateway()
                            + "\"\n").orElse(""));
            default -> Optional.empty();
        };
    }

    /*
     * The machine's journal as its log file has it: the runs before this one, then what the kernel said as it came up
     * and what was written since. Only who came in over the network, for the log that keeps that apart.
     */
    private static String written(final IOsHost host, final OsDef os, final String name, final boolean logins) {
        final MachineJournal journal = MachineJournals.of(host);
        final boolean systemd = os.platform() == Platform.LINUX
                && !SystemProcesses.openRc(os.platform(), os.packageManager());
        final StringBuilder before = new StringBuilder();
        final StringBuilder now = new StringBuilder();
        if (journal != null) {
            for (final JournalEntry entry : journal.entries()) {
                if (!logins || entry.source() == JournalSource.LOGIN) {
                    (journal.open() && entry.boot() == journal.boot() ? now : before)
                            .append(JournalLines.line(entry, name, systemd).english()).append('\n');
                }
            }
        }
        if (!logins) {
            BootLines.kernelLog(host).forEach(line -> before.append(line).append('\n'));
        }
        return before.append(now).toString();
    }

    private static String titled(final OsDef os) {
        return os.displayName() + " " + ProgramVersions.of(os.id());
    }

    private static String hosts(final String name, final Optional<NetTools.Self> net) {
        final StringBuilder out = new StringBuilder("127.0.0.1\tlocalhost\n::1\t\tlocalhost\n");
        if (net.isEmpty()) {
            return out.append("127.0.1.1\t").append(name).append('\n').toString();
        }
        return out.append(net.get().address().ipv4()).append('\t').append(name).append('.').append(net.get().zone())
                .append(' ').append(name).append('\n').toString();
    }

    private static String resolver(final NetTools.Self self) {
        return "search " + self.zone() + "\nnameserver " + self.dns().ipv4() + "\n";
    }

    /* The two accounts, each with the shell its system gives it. */
    private static String accounts(final OsDef os) {
        final ShellKind shell = os.shell();
        final String at = shell == ShellKind.SH || shell == ShellKind.KSH ? "/bin/" : "/usr/bin/";
        return "root:x:0:0:root:/root:/bin/sh\n" + USER + ":x:1000:1000:Player:/home:" + at + shell.serializedName()
                + "\n";
    }

    /* The file systems the start mounts, from the disk the system is on. */
    private static String table(final IOsHost host, final OsDef os) {
        final boolean solarix = os.platform() == Platform.SOLARIX;
        final StringBuilder out = new StringBuilder(solarix
                ? "#device\t\tdevice\t\tmount\tFS\tfsck\tmount\tmount\n#to mount\tto fsck\t\tpoint\ttype\tpass\tat boot"
                + "\toptions\n" : String.format(Locale.ROOT, FSTAB_ROW, "# <device>", "<mount point>", "<type>",
                "<options>", "<dump>", "<pass>"));
        for (final DiskReport.Disk disk : DiskTools.report(host, null).disks()) {
            for (final DiskReport.Part part : disk.parts()) {
                final FileSystemType kind = part.fileSystem();
                final boolean efi = part.role() == PartitionRole.EFI;
                if (kind == null || !part.mounted() && !efi) {
                    continue;
                }
                final String device = "/dev/" + (DeviceNames.onLinux(os.platform()) ? disk.linux(part.number())
                        : DeviceNames.partition(os.platform(), disk.index(), part.number()));
                final String point = part.swap() ? solarix ? "-" : "none" : efi ? "/boot/efi" : "/";
                final String type = kind.serializedName();
                out.append(solarix
                        ? device + "\t-\t\t" + point + "\t" + type + "\t1\tno\t-\n"
                        : String.format(Locale.ROOT, FSTAB_ROW, device, point, type, part.swap() ? "sw" : "defaults",
                        "0", point.equals("/") ? "1" : "0"));
            }
        }
        return out.toString();
    }
}
