/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.proc;

import dev.jstech.computers.os.GreeterSessions;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.SolarixFamily;
import dev.jstech.computers.os.SystemProcesses;
import dev.jstech.computers.os.proc.ProcessDef.Group;
import dev.jstech.computers.os.proc.ProcessDef.Role;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * The crowd of background processes each family of systems runs of its own, as the real ones do: Frames' services and
 * its own processes, a systemd distribution's daemons under systemd, Gentoo's under OpenRC, the BSDs' daemons and
 * FreeBSD's kernel threads, Solarix's under SMF, PK-UX's, NonStop OS's under its monitor. Frames' own programs take
 * Frames' names where Windows' carry Windows' (framesinit.exe, frameslogon.exe); the generic ones keep their real
 * names (csrss.exe, svchost.exe). Every figure is an estimate.
 */
public final class ProcessRosters {

    private static final String SYSTEM = "SYSTEM";
    private static final String ROOT = "root";
    /* Who NonStop OS's own processes run as. */
    private static final String SUPER = "255,255";
    private static final String PLAYER = ProcessDef.PLAYER;
    private static final String SVCHOST = "svchost.exe";
    private static final String SERVICES = "services.exe";
    private static final String SYSTEMD = "systemd";
    private static final String INIT = "init";

    /* Frames 7 to 12: its background processes and its own, as Frames 10's Processes and Details list them. */
    private static final List<ProcessDef> FRAMES_MODERN = List.of(
            p("Frames Explorer", "explorer.exe", PLAYER, "Frames Explorer", Group.APPS, "", 49, 4, 0, Role.SHELL),
            p("Antimalware Service Executable", "MsMpEng.exe", SYSTEM, "Antimalware Service Executable",
                    Group.BACKGROUND, SERVICES, 141, 62, 0, Role.NONE),
            p("Application Frame Host", "ApplicationFrameHost.exe", PLAYER, "Application Frame Host",
                    Group.BACKGROUND, "", 10, 0, 0, Role.NONE),
            p("COM Surrogate", "dllhost.exe", PLAYER, "COM Surrogate", Group.BACKGROUND, "", 3, 0, 0, Role.NONE),
            p("CTF Loader", "ctfmon.exe", PLAYER, "CTF Loader", Group.BACKGROUND, "", 4, 0, 0, Role.NONE),
            p("Frames Audio Device Graph Isolation", "audiodg.exe", "LOCAL SERVICE",
                    "Frames Audio Device Graph Isolation", Group.BACKGROUND, "", 5, 0, 0, Role.NONE),
            p("Frames Search Indexer", "SearchIndexer.exe", SYSTEM, "Frames Search Indexer", Group.BACKGROUND,
                    SERVICES, 39, 34, 0, Role.NONE),
            p("Host Process for Frames Tasks", "taskhostw.exe", PLAYER, "Host Process for Frames Tasks",
                    Group.BACKGROUND, "", 8, 0, 0, Role.NONE),
            p("Runtime Broker", "RuntimeBroker.exe", PLAYER, "Runtime Broker", Group.BACKGROUND, "", 6, 1, 0,
                    Role.NONE),
            p("Shell Infrastructure Host", "sihost.exe", PLAYER, "Shell Infrastructure Host", Group.BACKGROUND, "",
                    7, 0, 0, Role.NONE),
            p("Spooler SubSystem App", "spoolsv.exe", SYSTEM, "Spooler SubSystem App", Group.BACKGROUND, SERVICES,
                    6, 0, 0, Role.NONE),
            p("Update Orchestrator Service", SVCHOST, SYSTEM, "Host Process for Frames Services",
                    Group.BACKGROUND, SERVICES, 22, 11, 0, Role.NONE),
            p("Usermode Font Driver Host", "fontdrvhost.exe", "UMFD-0", "Usermode Font Driver Host",
                    Group.BACKGROUND, "framesinit.exe", 1, 0, 0, Role.NONE),
            p("Client Server Runtime Process", "csrss.exe", SYSTEM, "Client Server Runtime Process", Group.SYSTEM,
                    "", 1, 2, 0, Role.CRITICAL),
            p("Desktop Window Manager", "dwm.exe", "DWM-1", "Desktop Window Manager", Group.SYSTEM,
                    "frameslogon.exe", 61, 16, 0, Role.NONE),
            p("Frames Logon Application", "frameslogon.exe", SYSTEM, "Frames Logon Application", Group.SYSTEM, "",
                    3, 0, 0, Role.CRITICAL),
            p("Frames Start-Up Application", "framesinit.exe", SYSTEM, "Frames Start-Up Application", Group.SYSTEM,
                    "", 1, 0, 0, Role.CRITICAL),
            p("Local Security Authority Process", "lsass.exe", SYSTEM, "Local Security Authority Process",
                    Group.SYSTEM, "framesinit.exe", 7, 1, 0, Role.CRITICAL),
            p("Memory Compression", "Memory Compression", SYSTEM, "", Group.SYSTEM, "", 214, 0, 0, Role.NONE),
            p("Registry", "Registry", SYSTEM, "", Group.SYSTEM, "", 15, 0, 0, Role.NONE),
            p("Service Host: Local System", SVCHOST, SYSTEM, "Host Process for Frames Services", Group.SYSTEM,
                    SERVICES, 97, 43, 0, Role.NONE),
            p("Services and Controller app", SERVICES, SYSTEM, "Services and Controller app", Group.SYSTEM,
                    "framesinit.exe", 5, 0, 0, Role.CRITICAL),
            p("Session Manager Subsystem", "smss.exe", SYSTEM, "Session Manager Subsystem", Group.SYSTEM, "", 1, 0,
                    0, Role.CRITICAL));

    /* Frames XP: the 24 of its Processes tab. */
    private static final List<ProcessDef> FRAMES_XP = List.of(
            p("explorer.exe", "explorer.exe", PLAYER, "Frames Explorer", Group.APPS, "", 24, 4, 0, Role.SHELL),
            p("smss.exe", "smss.exe", SYSTEM, "Session Manager Subsystem", Group.SYSTEM, "", 1, 0, 0,
                    Role.CRITICAL),
            p("csrss.exe", "csrss.exe", SYSTEM, "Client Server Runtime Process", Group.SYSTEM, "smss.exe", 4, 2, 0,
                    Role.CRITICAL),
            p("frameslogon.exe", "frameslogon.exe", SYSTEM, "Frames Logon Application", Group.SYSTEM, "smss.exe", 5,
                    0, 0, Role.CRITICAL),
            p("services.exe", SERVICES, SYSTEM, "Services and Controller app", Group.SYSTEM, "frameslogon.exe", 4,
                    1, 0, Role.CRITICAL),
            p("lsass.exe", "lsass.exe", SYSTEM, "Local Security Authority Process", Group.SYSTEM, "frameslogon.exe",
                    2, 0, 0, Role.CRITICAL),
            p("svchost.exe", SVCHOST, SYSTEM, "Generic Host Process for Frames Services", Group.SYSTEM, SERVICES, 5,
                    0, 0, Role.NONE),
            p("svchost.exe", SVCHOST, "NETWORK SERVICE", "Generic Host Process for Frames Services", Group.SYSTEM,
                    SERVICES, 4, 0, 0, Role.NONE),
            p("svchost.exe", SVCHOST, SYSTEM, "Generic Host Process for Frames Services", Group.SYSTEM, SERVICES, 20,
                    3, 0, Role.NONE),
            p("svchost.exe", SVCHOST, "NETWORK SERVICE", "Generic Host Process for Frames Services", Group.SYSTEM,
                    SERVICES, 3, 0, 0, Role.NONE),
            p("svchost.exe", SVCHOST, "LOCAL SERVICE", "Generic Host Process for Frames Services", Group.SYSTEM,
                    SERVICES, 4, 0, 0, Role.NONE),
            p("spoolsv.exe", "spoolsv.exe", SYSTEM, "Spooler SubSystem App", Group.BACKGROUND, SERVICES, 5, 0, 0,
                    Role.NONE),
            p("alg.exe", "alg.exe", "LOCAL SERVICE", "Application Layer Gateway Service", Group.BACKGROUND,
                    SERVICES, 3, 0, 0, Role.NONE),
            p("ctfmon.exe", "ctfmon.exe", PLAYER, "CTF Loader", Group.BACKGROUND, "explorer.exe", 3, 0, 0,
                    Role.NONE),
            p("wscntfy.exe", "wscntfy.exe", PLAYER, "Frames Security Center Notification App", Group.BACKGROUND,
                    "", 2, 0, 0, Role.NONE),
            p("wuauclt.exe", "wuauclt.exe", PLAYER, "Automatic Updates", Group.BACKGROUND, SVCHOST, 5, 0, 0,
                    Role.NONE));

    /* Frames 95: the shell and the tray its Close Program lists, and the two that keep the network and the messages. */
    private static final List<ProcessDef> FRAMES_95 = List.of(
            p("Explorer", "EXPLORER.EXE", PLAYER, "Frames Explorer", Group.APPS, "", 1, 4, 0, Role.SHELL),
            p("Systray", "SYSTRAY.EXE", PLAYER, "System Tray Applet", Group.BACKGROUND, "", 1, 0, 0, Role.NONE),
            p("Msgsrv32", "MSGSRV32.EXE", SYSTEM, "Frames 32-bit VxD Message Server", Group.SYSTEM, "", 1, 0, 0,
                    Role.CRITICAL),
            p("Mprexe", "MPREXE.EXE", SYSTEM, "WIN32 Network Interface Service Process", Group.SYSTEM, "", 1, 0, 0,
                    Role.NETWORK));

    /* A systemd distribution: the tree under systemd GNOME System Monitor shows, and the user's own systemd. */
    private static final List<ProcessDef> SYSTEMD_LINUX = List.of(
            p(SYSTEMD, "/sbin/init", ROOT, "system and service manager", Group.SYSTEM, "", 12, 2, 0,
                    Role.CRITICAL),
            p("systemd-journald", "/usr/lib/systemd/systemd-journald", ROOT, "journal service", Group.SYSTEM,
                    SYSTEMD, 24, 2, -1, Role.NONE),
            p("systemd-udevd", "/usr/lib/systemd/systemd-udevd", ROOT, "device manager", Group.SYSTEM, SYSTEMD, 8,
                    0, 0, Role.NONE),
            p("systemd-resolved", "/usr/lib/systemd/systemd-resolved", "systemd-resolve", "network name resolution",
                    Group.SYSTEM, SYSTEMD, 9, 0, 0, Role.NONE),
            p("systemd-timesyncd", "/usr/lib/systemd/systemd-timesyncd", "systemd-timesync",
                    "network time synchronisation", Group.SYSTEM, SYSTEMD, 6, 0, 0, Role.NONE),
            p("cron", "/usr/sbin/cron", ROOT, "daemon to execute scheduled commands", Group.BACKGROUND, SYSTEMD, 2, 0,
                    0, Role.NONE),
            p("dbus-daemon", "/usr/bin/dbus-daemon", "messagebus", "message bus", Group.SYSTEM, SYSTEMD, 5, 1, 0,
                    Role.NONE),
            p("NetworkManager", "/usr/sbin/NetworkManager", ROOT, "network management daemon", Group.SYSTEM, SYSTEMD,
                    18, 1, 0, Role.NETWORK),
            p("polkitd", "/usr/lib/polkit-1/polkitd", "polkitd", "authorization manager", Group.SYSTEM, SYSTEMD, 9,
                    0, 0, Role.NONE),
            p("systemd-logind", "/usr/lib/systemd/systemd-logind", ROOT, "user login management", Group.SYSTEM,
                    SYSTEMD, 7, 0, 0, Role.NONE),
            p("cupsd", "/usr/sbin/cupsd", ROOT, "CUPS scheduler", Group.BACKGROUND, SYSTEMD, 10, 0, 0, Role.NONE),
            p("systemd --user", "/usr/lib/systemd/systemd", PLAYER, "the player's service manager", Group.BACKGROUND,
                    SYSTEMD, 10, 0, 0, Role.NONE),
            p("pipewire", "/usr/bin/pipewire", PLAYER, "multimedia service", Group.BACKGROUND, "systemd --user", 14,
                    3, -11, Role.NONE),
            p("wireplumber", "/usr/bin/wireplumber", PLAYER, "session manager for PipeWire", Group.BACKGROUND,
                    "systemd --user", 20, 1, -11, Role.NONE));

    /* Gentoo with OpenRC: init first, syslog-ng under its supervise-daemon, and no systemd anywhere. */
    private static final List<ProcessDef> OPENRC = List.of(
            p(INIT, "/sbin/init", ROOT, "process control initialization", Group.SYSTEM, "", 1, 0, 0, Role.CRITICAL),
            p("supervise-daemon", "/sbin/supervise-daemon", ROOT, "OpenRC's supervisor", Group.SYSTEM, INIT, 1, 0, 0,
                    Role.NONE),
            p("syslog-ng", "/usr/sbin/syslog-ng", ROOT, "system logger", Group.SYSTEM, "supervise-daemon", 6, 0, 0,
                    Role.NONE),
            p("udevd", "/sbin/udevd", ROOT, "device manager", Group.SYSTEM, INIT, 4, 0, 0, Role.NONE),
            p("dhcpcd", "/sbin/dhcpcd", ROOT, "DHCP client", Group.SYSTEM, INIT, 2, 0, 0, Role.NETWORK),
            p("crond", "/usr/sbin/crond", ROOT, "cronie", Group.BACKGROUND, INIT, 2, 0, 0, Role.NONE));

    /* FreeBSD as top -S shows it: the kernel's own, then the daemons. */
    private static final List<ProcessDef> FREEBSD = List.of(
            p("kernel", "kernel", ROOT, "the kernel's own threads", Group.SYSTEM, "", 0, 1, -16, Role.CRITICAL),
            p("intr", "intr", ROOT, "interrupt threads", Group.SYSTEM, "", 0, 2, -52, Role.NONE),
            p(INIT, "/sbin/init", ROOT, "process control initialization", Group.SYSTEM, "", 1, 0, 0, Role.CRITICAL),
            p("KTLS", "KTLS", ROOT, "kernel TLS threads", Group.SYSTEM, "", 0, 0, -16, Role.NONE),
            p("cam", "cam", ROOT, "storage subsystem", Group.SYSTEM, "", 0, 0, -16, Role.NONE),
            p("geom", "geom", ROOT, "disk transformation threads", Group.SYSTEM, "", 0, 0, -8, Role.NONE),
            p("rand_harvestq", "rand_harvestq", ROOT, "entropy harvester", Group.SYSTEM, "", 0, 0, -16, Role.NONE),
            p("usb", "usb", ROOT, "USB threads", Group.SYSTEM, "", 0, 0, -68, Role.NONE),
            p("devd", "/sbin/devd", ROOT, "device state change daemon", Group.SYSTEM, INIT, 1, 0, 0, Role.NONE),
            p("dhclient", "/sbin/dhclient", ROOT, "DHCP client", Group.SYSTEM, INIT, 1, 0, 0, Role.NETWORK),
            p("syslogd", "/usr/sbin/syslogd", ROOT, "log systems messages", Group.SYSTEM, INIT, 1, 0, 0, Role.NONE),
            p("ntpd", "/usr/sbin/ntpd", "ntpd", "network time daemon", Group.BACKGROUND, INIT, 2, 0, 0, Role.NONE),
            p("sshd", "/usr/sbin/sshd", ROOT, "OpenSSH daemon", Group.BACKGROUND, INIT, 4, 0, 0, Role.NONE),
            p("cron", "/usr/sbin/cron", ROOT, "daemon to execute scheduled commands", Group.BACKGROUND, INIT, 1, 0,
                    0, Role.NONE),
            p("moused", "/usr/sbin/moused", ROOT, "pass mouse events to the console", Group.BACKGROUND, INIT, 1, 0,
                    0, Role.NONE),
            p("getty", "/usr/libexec/getty", ROOT, "set terminal mode", Group.SYSTEM, INIT, 1, 0, 0, Role.NONE));

    /* OpenBSD and NetBSD: init and a handful of daemons, small by design. */
    private static final List<ProcessDef> OPENBSD = List.of(
            p(INIT, "/sbin/init", ROOT, "process control initialization", Group.SYSTEM, "", 1, 0, 0, Role.CRITICAL),
            p("syslogd", "/usr/sbin/syslogd", "_syslogd", "log systems messages", Group.SYSTEM, INIT, 1, 0, 0,
                    Role.NONE),
            p("pflogd", "/sbin/pflogd", "_pflogd", "packet filter logging daemon", Group.SYSTEM, INIT, 1, 0, 0,
                    Role.NONE),
            p("ntpd", "/usr/sbin/ntpd", "_ntp", "network time daemon", Group.BACKGROUND, INIT, 1, 0, 0, Role.NONE),
            p("dhcpleased", "/sbin/dhcpleased", "_dhcp", "DHCP client daemon", Group.SYSTEM, INIT, 1, 0, 0,
                    Role.NETWORK),
            p("sshd", "/usr/sbin/sshd", ROOT, "OpenSSH daemon", Group.BACKGROUND, INIT, 2, 0, 0, Role.NONE),
            p("smtpd", "/usr/sbin/smtpd", ROOT, "mail delivery daemon", Group.BACKGROUND, INIT, 2, 0, 0, Role.NONE),
            p("cron", "/usr/sbin/cron", ROOT, "clock daemon", Group.BACKGROUND, INIT, 1, 0, 0, Role.NONE),
            p("getty", "/usr/libexec/getty", ROOT, "set terminal modes", Group.SYSTEM, INIT, 1, 0, 0, Role.NONE));
    private static final List<ProcessDef> NETBSD = List.of(
            p(INIT, "/sbin/init", ROOT, "process control initialization", Group.SYSTEM, "", 1, 0, 0, Role.CRITICAL),
            p("syslogd", "/usr/sbin/syslogd", ROOT, "log systems messages", Group.SYSTEM, INIT, 1, 0, 0, Role.NONE),
            p("dhcpcd", "/sbin/dhcpcd", ROOT, "DHCP client", Group.SYSTEM, INIT, 1, 0, 0, Role.NETWORK),
            p("powerd", "/usr/sbin/powerd", ROOT, "power management daemon", Group.SYSTEM, INIT, 1, 0, 0, Role.NONE),
            p("sshd", "/usr/sbin/sshd", ROOT, "OpenSSH daemon", Group.BACKGROUND, INIT, 2, 0, 0, Role.NONE),
            p("master", "/usr/libexec/postfix/master", ROOT, "Postfix master process", Group.BACKGROUND, INIT, 2, 0,
                    0, Role.NONE),
            p("cron", "/usr/sbin/cron", ROOT, "clock daemon", Group.BACKGROUND, INIT, 1, 0, 0, Role.NONE),
            p("getty", "/usr/libexec/getty", ROOT, "set terminal modes", Group.SYSTEM, INIT, 1, 0, 0, Role.NONE));

    /* Solarix 10 and later, under SMF; the older ones start their daemons from init's scripts. */
    private static final List<ProcessDef> SOLARIX_SMF = List.of(
            p("sched", "sched", ROOT, "the scheduler", Group.SYSTEM, "", 0, 0, 0, Role.CRITICAL),
            p(INIT, "/sbin/init", ROOT, "process control initialization", Group.SYSTEM, "", 2, 0, 0, Role.CRITICAL),
            p("svc.startd", "/lib/svc/bin/svc.startd", ROOT, "Service Management Facility master restarter",
                    Group.SYSTEM, INIT, 8, 0, 0, Role.CRITICAL),
            p("svc.configd", "/lib/svc/bin/svc.configd", ROOT, "Service Management Facility repository daemon",
                    Group.SYSTEM, INIT, 10, 0, 0, Role.CRITICAL),
            p("syslogd", "/usr/sbin/syslogd", ROOT, "log system messages", Group.SYSTEM, "svc.startd", 3, 0, 0,
                    Role.NONE),
            p("nscd", "/usr/sbin/nscd", ROOT, "name service cache daemon", Group.SYSTEM, "svc.startd", 4, 0, 0,
                    Role.NONE),
            p("inetd", "/usr/lib/inet/inetd", ROOT, "Internet services daemon", Group.BACKGROUND, "svc.startd", 3, 0,
                    0, Role.NONE),
            p("sshd", "/usr/lib/ssh/sshd", ROOT, "Secure Shell daemon", Group.BACKGROUND, "svc.startd", 4, 0, 0,
                    Role.NONE),
            p("cron", "/usr/sbin/cron", ROOT, "clock daemon", Group.BACKGROUND, "svc.startd", 2, 0, 0, Role.NONE));
    private static final List<ProcessDef> SOLARIX_OLD = List.of(
            p("sched", "sched", ROOT, "the scheduler", Group.SYSTEM, "", 0, 0, 0, Role.CRITICAL),
            p(INIT, "/etc/init", ROOT, "process control initialization", Group.SYSTEM, "", 1, 0, 0, Role.CRITICAL),
            p("pageout", "pageout", ROOT, "the pageout daemon", Group.SYSTEM, "", 0, 0, 0, Role.NONE),
            p("syslogd", "/usr/sbin/syslogd", ROOT, "log system messages", Group.SYSTEM, INIT, 1, 0, 0, Role.NONE),
            p("inetd", "/usr/sbin/inetd", ROOT, "Internet services daemon", Group.BACKGROUND, INIT, 1, 0, 0,
                    Role.NONE),
            p("cron", "/usr/sbin/cron", ROOT, "clock daemon", Group.BACKGROUND, INIT, 1, 0, 0, Role.NONE));

    /* PK-UX: init, the swapper and the memory daemons, then its services. */
    private static final List<ProcessDef> PK_UX = List.of(
            p("swapper", "swapper", ROOT, "the swapper", Group.SYSTEM, "", 0, 0, -32, Role.CRITICAL),
            p(INIT, "/sbin/init", ROOT, "process control initialization", Group.SYSTEM, "", 1, 0, 0, Role.CRITICAL),
            p("vhand", "vhand", ROOT, "the page daemon", Group.SYSTEM, "", 0, 0, -32, Role.NONE),
            p("statdaemon", "statdaemon", ROOT, "statistics daemon", Group.SYSTEM, "", 0, 0, -32, Role.NONE),
            p("syslogd", "/usr/sbin/syslogd", ROOT, "log system messages", Group.SYSTEM, INIT, 1, 0, 0, Role.NONE),
            p("inetd", "/usr/sbin/inetd", ROOT, "Internet services daemon", Group.BACKGROUND, INIT, 1, 0, 0,
                    Role.NONE),
            p("sshd", "/opt/ssh/sbin/sshd", ROOT, "Secure Shell daemon", Group.BACKGROUND, INIT, 2, 0, 0, Role.NONE),
            p("cron", "/usr/sbin/cron", ROOT, "clock daemon", Group.BACKGROUND, INIT, 1, 0, 0, Role.NONE));

    /* Each family's crowd; one missing here runs nothing behind its programs that a list shows. */
    private static final Map<Roster, List<ProcessDef>> BY_ROSTER = new EnumMap<>(Map.ofEntries(
            Map.entry(Roster.FRAMES_MODERN, FRAMES_MODERN), Map.entry(Roster.FRAMES_XP, FRAMES_XP),
            Map.entry(Roster.FRAMES_95, FRAMES_95), Map.entry(Roster.SYSTEMD, SYSTEMD_LINUX),
            Map.entry(Roster.OPENRC, OPENRC), Map.entry(Roster.FREEBSD, FREEBSD), Map.entry(Roster.OPENBSD, OPENBSD),
            Map.entry(Roster.NETBSD, NETBSD), Map.entry(Roster.SOLARIX_SMF, SOLARIX_SMF),
            Map.entry(Roster.SOLARIX_OLD, SOLARIX_OLD), Map.entry(Roster.PK_UX, PK_UX)));
    /* NonStop OS: its monitor and memory manager, then the servers every node runs, as STATUS lists them at TACL. */
    private static final List<ProcessDef> NONSTOP = List.of(
            p(SystemProcesses.NONSTOP_MONITOR, "/G/system/system/monitor", SUPER, "the processor's monitor",
                    Group.SYSTEM, "", 6, 2, 0, Role.CRITICAL),
            p("memman", "/G/system/system/memman", SUPER, "memory manager", Group.SYSTEM, "", 4, 1, 0, Role.CRITICAL),
            p("emsacoll", "/G/system/system/emsacoll", SUPER, "event management service's collector", Group.SYSTEM,
                    SystemProcesses.NONSTOP_MONITOR, 8, 1, 0, Role.NONE),
            p("ncpobj", "/G/system/system/ncpobj", SUPER, "network control", Group.SYSTEM,
                    SystemProcesses.NONSTOP_MONITOR, 5, 1, 0, Role.NETWORK),
            p("tmfmon", "/G/system/system/tmfmon", SUPER, "transaction management", Group.SYSTEM,
                    SystemProcesses.NONSTOP_MONITOR, 24, 3, 0, Role.NONE),
            p("telserv", "/G/system/system/telserv", SUPER, "terminal server", Group.BACKGROUND,
                    SystemProcesses.NONSTOP_MONITOR, 4, 0, 0, Role.NONE),
            p("spool", "/G/system/system/spool", SUPER, "the spooler's supervisor", Group.BACKGROUND,
                    SystemProcesses.NONSTOP_MONITOR, 6, 0, 0, Role.NONE),
            p("tacl", "/G/system/system/tacl", SUPER, "command interpreter", Group.BACKGROUND,
                    SystemProcesses.NONSTOP_MONITOR, 5, 1, 0, Role.NONE));
    /* What one system runs that the others of its roster do not: Ubuntu's snapd, and NonStop OS all it has. */
    private static final Map<String, List<ProcessDef>> BY_SYSTEM = Map.of("jsc:nonstop_os", NONSTOP,
            "jsc:ubuntu", List.of(p("snapd", "/usr/lib/snapd/snapd", ROOT, "snap daemon", Group.BACKGROUND, SYSTEMD,
                    30, 1, 0, Role.NONE)));
    /* The display manager a greeter's distribution runs, under systemd. */
    private static final Map<GreeterSessions.Greeter, ProcessDef> DISPLAY_MANAGERS =
            new EnumMap<>(Map.of(GreeterSessions.Greeter.GDM,
                    p("gdm", "/usr/sbin/gdm3", ROOT, "GNOME Display Manager", Group.SYSTEM, SYSTEMD, 9, 0, 0,
                            Role.NONE),
                    GreeterSessions.Greeter.LIGHTDM,
                    p("lightdm", "/usr/sbin/lightdm", ROOT, "light display manager", Group.SYSTEM, SYSTEMD, 6, 0, 0,
                            Role.NONE),
                    GreeterSessions.Greeter.SDDM,
                    p("sddm", "/usr/bin/sddm", ROOT, "Simple Desktop Display Manager", Group.SYSTEM, SYSTEMD, 8, 0,
                            0, Role.NONE)));
    /* The first Frames with the modern crowd, Frames 7. */
    private static final int FRAMES_MODERN_RANK = 3;
    private static final int FRAMES_XP_RANK = 2;
    private static final int FRAMES_95_RANK = 1;
    /* Which roster each family runs, by its rank in the family and its id; a family missing here runs none. */
    private static final Map<Platform, IRosterRule> RULES = new EnumMap<>(Map.of(
            Platform.FRAMES, (rank, id) -> rank >= FRAMES_MODERN_RANK ? Roster.FRAMES_MODERN
                    : rank == FRAMES_XP_RANK ? Roster.FRAMES_XP : rank == FRAMES_95_RANK ? Roster.FRAMES_95
                    : Roster.NONE,
            Platform.LINUX, (rank, id) -> id.equals("jsc:gentoo") ? Roster.OPENRC : Roster.SYSTEMD,
            Platform.FREEBSD, (rank, id) -> Roster.FREEBSD,
            Platform.OPENBSD, (rank, id) -> Roster.OPENBSD,
            Platform.NETBSD, (rank, id) -> Roster.NETBSD,
            Platform.SOLARIX, (rank, id) -> rank >= SolarixFamily.SOLARIX_10 ? Roster.SOLARIX_SMF : Roster.SOLARIX_OLD,
            Platform.PK_UX, (rank, id) -> Roster.PK_UX));

    private ProcessRosters() {
    }

    /**
     * The crowd {@code systemId} runs, a system of {@code platform} at {@code familyRank} in its family: its roster,
     * what the distribution adds, and the display manager of a desktop distribution.
     */
    public static List<ProcessDef> of(final Platform platform, final int familyRank, final String systemId,
                                      final boolean desktop) {
        final Roster roster = rosterOf(platform, familyRank, systemId);
        final List<ProcessDef> out = new ArrayList<>(BY_ROSTER.getOrDefault(roster, List.of()));
        out.addAll(BY_SYSTEM.getOrDefault(systemId, List.of()));
        if (roster == Roster.SYSTEMD && desktop) {
            out.add(DISPLAY_MANAGERS.get(GreeterSessions.greeterOf(systemId, List.of())));
        }
        return out;
    }

    /** Which roster a system runs. */
    public static Roster rosterOf(final Platform platform, final int familyRank, final String systemId) {
        final IRosterRule rule = RULES.get(platform);
        return rule == null ? Roster.NONE : rule.roster(familyRank, systemId);
    }

    private static ProcessDef p(final String name, final String image, final String user, final String description,
                                final Group group, final String parent, final int memMb, final int cpuPermille,
                                final int nice, final Role role) {
        return new ProcessDef(name, image, user, description, group, parent, memMb, cpuPermille, nice, role);
    }

    /** The families' rosters. */
    public enum Roster {
        NONE, FRAMES_MODERN, FRAMES_XP, FRAMES_95, SYSTEMD, OPENRC, FREEBSD, OPENBSD, NETBSD, SOLARIX_SMF,
        SOLARIX_OLD, PK_UX
    }

    /** Which roster a family's system runs, by its rank in the family and its id. */
    @FunctionalInterface
    private interface IRosterRule {
        Roster roster(int familyRank, String systemId);
    }
}
