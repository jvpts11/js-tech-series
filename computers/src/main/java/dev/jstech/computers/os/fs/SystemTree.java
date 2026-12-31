/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.fs;

import dev.jstech.computers.os.Platform;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * What a system's own folders hold, family by family, as full as a real one's
 * (computers/docs/design/operating-systems.md): its folders, its programs, its libraries, its drivers, its settings
 * and its logs, and what each file does.
 *
 * <p>Every file here is the player's to delete, and deleting one takes away what it does: those a family cannot
 * start without stop the start, in the family's own words; a driver takes its device with it, the shell the desktop,
 * a font the type drawn with it; a log comes back at the next start. What a file does is its {@link Role};
 * reinstalling the system puts back whatever is gone. Plain data, read without the game.
 */
public final class SystemTree {

    /** The Frames folder every Frames file sits under. */
    private static final String FR = SystemLayout.SYSTEM_DIR;
    private static final String FR_SYSTEM = FR + "/System";
    private static final String FR_DRIVERS = FR_SYSTEM + "/drivers";
    private static final String FR_CONFIG = FR_SYSTEM + "/config";
    private static final String QX_LIBRARY = "System/Library";
    private static final String QX_CORE = QX_LIBRARY + "/CoreServices";
    private static final String QX_EXTENSIONS = QX_LIBRARY + "/Extensions";
    private static final String CLASSIC = "System Folder";
    /* Where a BSD's ppp reads whom to dial, there from the start: a shell writes no file into a folder that is not. */
    private static final String DIALLER = "etc/ppp";
    /* Each family's tree, laid out the first time it is asked for; Quince's classic systems apart. */
    private static final Map<Platform, List<SystemFile>> TREES = new ConcurrentHashMap<>();
    private static final Map<Platform, List<SystemFile>> CLASSIC_TREES = new ConcurrentHashMap<>();

    private SystemTree() {
    }

    /** What a system file does, and so what deleting it takes away. */
    public enum Role {
        /** The start needs it: without it the machine will not start, and says what it wanted. */
        ESSENTIAL,
        /** The desktop's shell: without it the machine starts to its background, with no taskbar and no icons. */
        SHELL,
        /** Quince's Dock: without it a Quince desktop has none. */
        DOCK,
        /** The network card's driver: without it the machine is off its network. */
        NETWORK,
        /** The display's driver: without it the machine draws a basic picture, low and plain. */
        VIDEO,
        /** The sound driver: without it the machine is silent. */
        AUDIO,
        /** The USB driver: without it no USB drive shows. */
        USB,
        /** The optical drive's driver: without it no CD or DVD drive shows. */
        CDROM,
        /** A font: without the system's fonts its type falls back to the plain one. */
        FONT,
        /** A pointer: without them the pointer is the plain one. */
        CURSOR,
        /** A system sound: without them the system is silent where it would chime. */
        SOUND,
        /** A wallpaper: without them the background is black. */
        WALLPAPER,
        /** MC-DOS's mouse driver: without it DOS programs have no mouse. */
        MOUSE,
        /** MC-DOS's memory manager: without it a DOS machine has less memory. */
        MEMORY,
        /** A log, a temporary file or a prefetch: the system writes it again at the next start. */
        LOG,
        /** Nothing the game takes away with it: deleting it is the player's affair. */
        NONE
    }

    /**
     * One file of a system.
     *
     * @param path   where it is on the disk, from its root
     * @param type   what kind of file it is
     * @param sizeKb how big it is, in kilobytes
     * @param role   what it does
     */
    public record SystemFile(String path, FileType type, long sizeKb, Role role) {

        /** Its name, the last part of its path. */
        public String name() {
            final int slash = path.lastIndexOf('/');
            return slash < 0 ? path : path.substring(slash + 1);
        }
    }

    /** The folders of a system of {@code platform}, a folder before what is in it. */
    public static List<String> dirs(final Platform platform, final boolean classicQuince) {
        return switch (platform) {
            case FRAMES -> List.of(FR + "/Boot", FR + "/Cursors", FR + "/Fonts", FR + "/Help", FR + "/INF",
                    FR + "/Logs", FR + "/Media", FR + "/Prefetch", FR_SYSTEM, FR_CONFIG, FR_DRIVERS,
                    FR_SYSTEM + "/spool", FR_SYSTEM + "/wbem", FR + "/Temp", FR + "/Web", FR + "/Web/Wallpaper");
            case LINUX -> List.of("bin", "boot", "boot/grub", "dev", "etc", "etc/network", "home", "lib", "lib64",
                    "media", "mnt", "opt", "proc", "root", "run", "sbin", "srv", "sys", "tmp", "usr", "usr/bin",
                    "usr/lib", "usr/share", "usr/share/fonts", "usr/share/backgrounds", "usr/share/sounds", "var",
                    "var/log");
            case FREEBSD -> List.of("bin", "boot", "dev", "etc", DIALLER, "home", "lib", "libexec", "root", "sbin",
                    "tmp", "usr", "usr/bin", "usr/lib", "usr/share", "var", "var/log");
            case UNIX -> List.of("bin", "boot", "dev", "etc", "lib", "sbin", "tmp", "usr", "usr/bin", "usr/lib",
                    "var", "var/adm");
            case OPENBSD -> List.of("bin", "dev", "etc", DIALLER, "home", "root", "sbin", "tmp", "usr", "usr/bin",
                    "usr/lib", "var", "var/log");
            case NETBSD -> List.of("altroot", "bin", "dev", "etc", DIALLER, "home", "lib", "libexec", "rescue", "root",
                    "sbin", "stand", "tmp", "usr", "usr/bin", "usr/lib", "usr/pkg", "usr/pkgsrc", "var", "var/log");
            case SOLARIX -> List.of("dev", "devices", "etc", "export", "export/home", "kernel", "lib", "mnt", "opt",
                    "platform", "platform/kernel", "sbin", "tmp", "usr", "usr/bin", "usr/lib", "usr/sbin", "var",
                    "var/adm", "var/sadm");
            case PK_UX -> List.of("dev", "etc", "home", "net", "opt", "sbin", "stand", "tmp", "usr", "usr/bin",
                    "usr/lib", "usr/sbin", "var", "var/adm", "var/adm/syslog");
            case DROIDIX -> List.of("data", "data/app", "sdcard", "sdcard/Download", "sdcard/Pictures", "system",
                    "system/app", "system/bin", "system/etc", "system/framework", "system/media");
            // NonStop's open-systems side: a Unix tree, with the Guardian volumes under /G as $SYSTEM.SYSTEM is.
            case NONSTOP -> List.of("bin", "dev", "etc", "G", "G/system", "G/system/system", "G/system/zsysconf",
                    "G/system/ztcpip", "home", "tmp", "usr", "usr/bin", "usr/lib", "var", "var/log");
            case MC_DOS -> List.of("DOS", "TEMP");
            case QUINCE -> classicQuince ? List.of(CLASSIC, CLASSIC + "/Extensions", CLASSIC + "/Control Panels",
                    CLASSIC + "/Fonts", CLASSIC + "/Preferences", CLASSIC + "/Startup Items")
                    : List.of("System", QX_LIBRARY, QX_CORE, QX_EXTENSIONS, QX_LIBRARY + "/Fonts",
                    QX_LIBRARY + "/Frameworks", QX_LIBRARY + "/Kernels", QX_LIBRARY + "/LaunchDaemons",
                    QX_LIBRARY + "/Sounds", QX_LIBRARY + "/Caches", QX_LIBRARY + "/Keychains",
                    QX_LIBRARY + "/Displays", "Library", "Library/Desktop Pictures", "sbin", "usr", "usr/lib",
                    "var", "var/log");
            case MC_NET -> List.of();
        };
    }

    /**
     * The files of a system of {@code platform}, those its start needs first, in the order it looks for them: the
     * first missing is the one it names.
     */
    public static List<SystemFile> files(final Platform platform, final boolean classicQuince) {
        // Asked on every listing and every start, so each tree is laid out once.
        return (classicQuince ? CLASSIC_TREES : TREES).computeIfAbsent(platform,
                family -> layOut(family, classicQuince));
    }

    /* The files of a system of {@code platform}, laid out anew. */
    private static List<SystemFile> layOut(final Platform platform, final boolean classicQuince) {
        final List<SystemFile> out = new ArrayList<>();
        switch (platform) {
            case FRAMES -> frames(out);
            case LINUX -> linux(out);
            case FREEBSD -> freebsd(out);
            case UNIX -> systemV(out);
            case OPENBSD -> openbsd(out);
            case NETBSD -> netbsd(out);
            case SOLARIX -> solarix(out);
            case PK_UX -> pkUx(out);
            case NONSTOP -> nonStop(out);
            case DROIDIX -> droidix(out);
            case MC_DOS -> dos(out);
            case QUINCE -> {
                if (classicQuince) {
                    classicQuince(out);
                } else {
                    quince(out);
                }
            }
            case MC_NET -> {
                // A flat disk with only its loader, which the install writes as a file of its own.
            }
        }
        return List.copyOf(out);
    }

    /** The files of a system its start needs, in the order it looks for them. */
    public static List<SystemFile> essential(final Platform platform, final boolean classicQuince) {
        return files(platform, classicQuince).stream().filter(file -> file.role() == Role.ESSENTIAL).toList();
    }

    /** The file of a system at {@code path}, compared without case; null for a path no system file has. */
    public static SystemFile at(final Platform platform, final boolean classicQuince, final String path) {
        final String wanted = key(path);
        for (final SystemFile file : files(platform, classicQuince)) {
            if (key(file.path()).equals(wanted)) {
                return file;
            }
        }
        return null;
    }

    /** A path as files are compared: forward slashes, no leading one, lower case. */
    public static String key(final String path) {
        String out = path.replace('\\', '/');
        while (out.startsWith("/")) {
            out = out.substring(1);
        }
        return out.toLowerCase(Locale.ROOT);
    }

    private static void frames(final List<SystemFile> out) {
        // What the start reads, in the order it reads it: the loader, its store, the kernel and what it brings up.
        add(out, FR + "/kickmgr.sys", FileType.SYS, 1_024, Role.ESSENTIAL);
        add(out, FR + "/Boot/bcd.dat", FileType.OTHER, 32, Role.ESSENTIAL);
        add(out, FR_SYSTEM + "/kernel.sys", FileType.SYS, 4_096, Role.ESSENTIAL);
        add(out, FR_SYSTEM + "/hal.sys", FileType.SYS, 1_024, Role.ESSENTIAL);
        add(out, FR_DRIVERS + "/disk.sys", FileType.SYS, 96, Role.ESSENTIAL);
        add(out, FR_DRIVERS + "/fs.sys", FileType.SYS, 160, Role.ESSENTIAL);
        add(out, FR_CONFIG + "/system.reg", FileType.OTHER, 8_192, Role.ESSENTIAL);
        add(out, FR_CONFIG + "/software.reg", FileType.OTHER, 24_576, Role.ESSENTIAL);
        add(out, FR_SYSTEM + "/frcore.dll", FileType.DLL, 2_048, Role.ESSENTIAL);
        add(out, FR_SYSTEM + "/sessmgr.exe", FileType.EXE, 128, Role.ESSENTIAL);
        add(out, FR_SYSTEM + "/winlogon.exe", FileType.EXE, 768, Role.ESSENTIAL);
        add(out, FR_SYSTEM + "/services.exe", FileType.EXE, 512, Role.ESSENTIAL);
        // The rest of the Frames folder.
        add(out, FR + "/explorer.exe", FileType.EXE, 4_096, Role.SHELL);
        add(out, FR + "/regedit.exe", FileType.EXE, 512, Role.NONE);
        add(out, FR + "/frames.ini", FileType.INI, 1, Role.NONE);
        add(out, FR + "/win.ini", FileType.INI, 1, Role.NONE);
        add(out, FR + "/system.ini", FileType.INI, 1, Role.NONE);
        add(out, FR + "/desktop.ini", FileType.INI, 1, Role.NONE);
        add(out, FR + "/bootstat.dat", FileType.OTHER, 64, Role.LOG);
        add(out, FR + "/setup.log", FileType.LOG, 12, Role.LOG);
        add(out, FR + "/frames.log", FileType.LOG, 8, Role.LOG);
        add(out, FR + "/lsasetup.log", FileType.LOG, 4, Role.LOG);
        add(out, FR + "/INF/setupapi.inf", FileType.INF, 256, Role.NONE);
        add(out, FR + "/Help/readme.txt", FileType.TXT, 4, Role.NONE);
        add(out, FR + "/Logs/setupact.log", FileType.LOG, 16, Role.LOG);
        add(out, FR + "/Prefetch/EXPLORER.EXE-1A2B.pf", FileType.OTHER, 48, Role.LOG);
        add(out, FR + "/Temp/~df4a.tmp", FileType.OTHER, 4, Role.LOG);
        // Frames\System: its libraries and its own programs, the drivers and the settings.
        add(out, FR_SYSTEM + "/user.dll", FileType.DLL, 1_024, Role.NONE);
        add(out, FR_SYSTEM + "/gdi.dll", FileType.DLL, 1_024, Role.NONE);
        add(out, FR_SYSTEM + "/shell.dll", FileType.DLL, 8_192, Role.NONE);
        add(out, FR_SYSTEM + "/regsvr.exe", FileType.EXE, 64, Role.NONE);
        add(out, FR_SYSTEM + "/boot.log", FileType.LOG, 4, Role.LOG);
        add(out, FR_SYSTEM + "/frames.ini", FileType.INI, 1, Role.NONE);
        add(out, FR_SYSTEM + "/kernel.sys.bak", FileType.BAK, 4_096, Role.NONE);
        add(out, FR_DRIVERS + "/net.sys", FileType.SYS, 224, Role.NETWORK);
        add(out, FR_DRIVERS + "/video.sys", FileType.SYS, 2_048, Role.VIDEO);
        add(out, FR_DRIVERS + "/audio.sys", FileType.SYS, 512, Role.AUDIO);
        add(out, FR_DRIVERS + "/usb.sys", FileType.SYS, 128, Role.USB);
        add(out, FR_DRIVERS + "/cdrom.sys", FileType.SYS, 96, Role.CDROM);
        add(out, FR_CONFIG + "/default.reg", FileType.OTHER, 512, Role.NONE);
        add(out, FR_CONFIG + "/sam.reg", FileType.OTHER, 256, Role.NONE);
        add(out, FR_SYSTEM + "/spool/printers.cfg", FileType.CFG, 1, Role.NONE);
        add(out, FR_SYSTEM + "/wbem/repository.dat", FileType.OTHER, 2_048, Role.NONE);
        add(out, FR + "/Fonts/system.fon", FileType.FON, 64, Role.FONT);
        add(out, FR + "/Fonts/arial.ttf", FileType.OTHER, 320, Role.FONT);
        add(out, FR + "/Fonts/times.ttf", FileType.OTHER, 320, Role.FONT);
        add(out, FR + "/Fonts/cour.ttf", FileType.OTHER, 288, Role.FONT);
        add(out, FR + "/Cursors/arrow.cur", FileType.OTHER, 4, Role.CURSOR);
        add(out, FR + "/Cursors/beam.cur", FileType.OTHER, 4, Role.CURSOR);
        add(out, FR + "/Cursors/busy.ani", FileType.OTHER, 16, Role.CURSOR);
        add(out, FR + "/Media/startup.wav", FileType.WAV, 384, Role.SOUND);
        add(out, FR + "/Media/chimes.wav", FileType.WAV, 96, Role.SOUND);
        add(out, FR + "/Media/ding.wav", FileType.WAV, 64, Role.SOUND);
        add(out, FR + "/Web/Wallpaper/frames.png", FileType.PNG, 1_536, Role.WALLPAPER);
    }

    private static void linux(final List<SystemFile> out) {
        // GRUB reads its settings, then the kernel and its first disk; the kernel then starts init, which needs the
        // loader, the C library and a shell, and reads the disks to mount and the accounts.
        add(out, "boot/grub/grub.cfg", FileType.CFG, 8, Role.ESSENTIAL);
        add(out, "boot/vmlinuz", FileType.OTHER, 7_168, Role.ESSENTIAL);
        add(out, "boot/initrd.img", FileType.OTHER, 30_720, Role.ESSENTIAL);
        add(out, "sbin/init", FileType.BIN, 1_024, Role.ESSENTIAL);
        add(out, "lib/ld-linux.so.2", FileType.OTHER, 192, Role.ESSENTIAL);
        add(out, "lib/libc.so.6", FileType.OTHER, 2_048, Role.ESSENTIAL);
        add(out, "bin/sh", FileType.BIN, 128, Role.ESSENTIAL);
        add(out, "etc/fstab", FileType.CFG, 1, Role.ESSENTIAL);
        add(out, "etc/passwd", FileType.CFG, 2, Role.ESSENTIAL);
        add(out, "boot/config", FileType.CFG, 256, Role.NONE);
        add(out, "boot/System.map", FileType.OTHER, 4_096, Role.NONE);
        add(out, "etc/network/interfaces", FileType.CFG, 1, Role.NETWORK);
        add(out, "etc/hostname", FileType.CFG, 1, Role.NONE);
        add(out, "etc/hosts", FileType.CFG, 1, Role.NONE);
        add(out, "etc/group", FileType.CFG, 1, Role.NONE);
        add(out, "etc/shadow", FileType.CFG, 1, Role.NONE);
        add(out, "etc/profile", FileType.CFG, 1, Role.NONE);
        add(out, "etc/resolv.conf", FileType.CFG, 1, Role.NONE);
        add(out, "etc/sudoers", FileType.CFG, 2, Role.NONE);
        add(out, "etc/motd", FileType.TXT, 1, Role.NONE);
        add(out, "etc/issue", FileType.TXT, 1, Role.NONE);
        add(out, "bin/bash", FileType.BIN, 1_216, Role.NONE);
        add(out, "bin/ls", FileType.BIN, 144, Role.NONE);
        add(out, "usr/bin/Xorg", FileType.BIN, 2_560, Role.SHELL);
        add(out, "usr/lib/xorg/modules/drivers/fbdev_drv.so", FileType.OTHER, 48, Role.VIDEO);
        add(out, "usr/lib/alsa/libasound.so.2", FileType.OTHER, 1_024, Role.AUDIO);
        add(out, "usr/lib/modules/usb-storage.ko", FileType.OTHER, 96, Role.USB);
        add(out, "usr/lib/modules/sr_mod.ko", FileType.OTHER, 32, Role.CDROM);
        add(out, "usr/share/fonts/DejaVuSans.ttf", FileType.OTHER, 704, Role.FONT);
        add(out, "usr/share/icons/default/cursors/left_ptr", FileType.OTHER, 64, Role.CURSOR);
        add(out, "usr/share/sounds/login.ogg", FileType.OGG, 96, Role.SOUND);
        add(out, "usr/share/backgrounds/default.png", FileType.PNG, 1_536, Role.WALLPAPER);
        add(out, "var/log/syslog", FileType.LOG, 64, Role.LOG);
        add(out, "var/log/auth.log", FileType.LOG, 8, Role.LOG);
        add(out, "var/log/kern.log", FileType.LOG, 32, Role.LOG);
        add(out, "var/log/boot.log", FileType.LOG, 8, Role.LOG);
        add(out, "var/log/dpkg.log", FileType.LOG, 128, Role.LOG);
    }

    private static void freebsd(final List<SystemFile> out) {
        add(out, "boot/loader", FileType.BIN, 512, Role.ESSENTIAL);
        add(out, "boot/kernel", FileType.SYS, 26_624, Role.ESSENTIAL);
        add(out, "sbin/init", FileType.BIN, 1_024, Role.ESSENTIAL);
        add(out, "lib/libc.so", FileType.OTHER, 1_792, Role.ESSENTIAL);
        add(out, "etc/rc", FileType.CFG, 16, Role.ESSENTIAL);
        add(out, "etc/fstab", FileType.CFG, 1, Role.ESSENTIAL);
        add(out, "boot/loader.conf", FileType.CFG, 1, Role.NONE);
        add(out, "etc/rc.conf", FileType.CFG, 1, Role.NETWORK);
        add(out, "etc/hosts", FileType.CFG, 1, Role.NONE);
        add(out, "etc/passwd", FileType.CFG, 2, Role.NONE);
        add(out, "etc/group", FileType.CFG, 1, Role.NONE);
        add(out, "etc/motd", FileType.TXT, 1, Role.NONE);
        add(out, "bin/sh", FileType.BIN, 160, Role.NONE);
        add(out, "bin/ls", FileType.BIN, 64, Role.NONE);
        add(out, "usr/share/sounds/bell.wav", FileType.WAV, 16, Role.SOUND);
        add(out, "var/log/messages", FileType.LOG, 32, Role.LOG);
        add(out, "var/log/dmesg.today", FileType.LOG, 16, Role.LOG);
    }

    private static void systemV(final List<SystemFile> out) {
        add(out, "boot/kernel", FileType.SYS, 1_024, Role.ESSENTIAL);
        add(out, "sbin/init", FileType.BIN, 64, Role.ESSENTIAL);
        add(out, "etc/inittab", FileType.CFG, 1, Role.ESSENTIAL);
        add(out, "lib/libc.a", FileType.OTHER, 512, Role.ESSENTIAL);
        add(out, "etc/rc2", FileType.CFG, 2, Role.NONE);
        add(out, "etc/passwd", FileType.CFG, 1, Role.NONE);
        add(out, "etc/hosts", FileType.CFG, 1, Role.NETWORK);
        add(out, "bin/sh", FileType.BIN, 96, Role.NONE);
        add(out, "var/adm/messages", FileType.LOG, 16, Role.LOG);
    }

    private static void openbsd(final List<SystemFile> out) {
        add(out, "bsd", FileType.SYS, 22_528, Role.ESSENTIAL);
        add(out, "sbin/init", FileType.BIN, 512, Role.ESSENTIAL);
        add(out, "usr/lib/libc.so", FileType.OTHER, 1_536, Role.ESSENTIAL);
        add(out, "etc/rc", FileType.CFG, 16, Role.ESSENTIAL);
        add(out, "etc/fstab", FileType.CFG, 1, Role.ESSENTIAL);
        add(out, "etc/hostname.em0", FileType.CFG, 1, Role.NETWORK);
        add(out, "etc/hosts", FileType.CFG, 1, Role.NONE);
        add(out, "etc/passwd", FileType.CFG, 2, Role.NONE);
        add(out, "etc/motd", FileType.TXT, 1, Role.NONE);
        add(out, "bin/ksh", FileType.BIN, 384, Role.NONE);
        add(out, "var/log/messages", FileType.LOG, 32, Role.LOG);
    }

    private static void netbsd(final List<SystemFile> out) {
        add(out, "boot", FileType.BIN, 96, Role.ESSENTIAL);
        add(out, "netbsd", FileType.SYS, 24_576, Role.ESSENTIAL);
        add(out, "sbin/init", FileType.BIN, 512, Role.ESSENTIAL);
        add(out, "lib/libc.so", FileType.OTHER, 1_664, Role.ESSENTIAL);
        add(out, "etc/rc", FileType.CFG, 16, Role.ESSENTIAL);
        add(out, "etc/fstab", FileType.CFG, 1, Role.ESSENTIAL);
        add(out, "etc/rc.conf", FileType.CFG, 1, Role.NETWORK);
        add(out, "etc/hosts", FileType.CFG, 1, Role.NONE);
        add(out, "etc/passwd", FileType.CFG, 2, Role.NONE);
        add(out, "etc/motd", FileType.TXT, 1, Role.NONE);
        add(out, "bin/sh", FileType.BIN, 192, Role.NONE);
        add(out, "var/log/messages", FileType.LOG, 32, Role.LOG);
    }

    private static void solarix(final List<SystemFile> out) {
        add(out, "platform/kernel/unix", FileType.SYS, 2_048, Role.ESSENTIAL);
        add(out, "kernel/genunix", FileType.SYS, 4_096, Role.ESSENTIAL);
        add(out, "sbin/init", FileType.BIN, 64, Role.ESSENTIAL);
        add(out, "usr/lib/libc.so.1", FileType.OTHER, 1_536, Role.ESSENTIAL);
        add(out, "etc/inittab", FileType.CFG, 1, Role.ESSENTIAL);
        add(out, "etc/vfstab", FileType.CFG, 1, Role.ESSENTIAL);
        add(out, "etc/hostname.hme0", FileType.CFG, 1, Role.NETWORK);
        add(out, "etc/hosts", FileType.CFG, 1, Role.NONE);
        add(out, "etc/passwd", FileType.CFG, 2, Role.NONE);
        add(out, "etc/release", FileType.TXT, 1, Role.NONE);
        add(out, "etc/motd", FileType.TXT, 1, Role.NONE);
        add(out, "usr/bin/ksh", FileType.BIN, 192, Role.NONE);
        add(out, "var/adm/messages", FileType.LOG, 32, Role.LOG);
    }

    private static void pkUx(final List<SystemFile> out) {
        add(out, "stand/vmunix", FileType.SYS, 32_768, Role.ESSENTIAL);
        add(out, "sbin/init", FileType.BIN, 128, Role.ESSENTIAL);
        add(out, "usr/lib/hpux64/libc.so.1", FileType.OTHER, 2_048, Role.ESSENTIAL);
        add(out, "etc/inittab", FileType.CFG, 1, Role.ESSENTIAL);
        add(out, "etc/fstab", FileType.CFG, 1, Role.ESSENTIAL);
        add(out, "etc/rc.config.d/netconf", FileType.CFG, 1, Role.NETWORK);
        add(out, "etc/hosts", FileType.CFG, 1, Role.NONE);
        add(out, "etc/passwd", FileType.CFG, 2, Role.NONE);
        add(out, "etc/motd", FileType.TXT, 1, Role.NONE);
        add(out, "usr/bin/sh", FileType.BIN, 384, Role.NONE);
        add(out, "var/adm/syslog/syslog.log", FileType.LOG, 32, Role.LOG);
    }

    /* NonStop OS: the system image, TACL and the node's configuration on $SYSTEM, then its open-systems side. */
    private static void nonStop(final List<SystemFile> out) {
        add(out, "G/system/system/osimage", FileType.SYS, 49_152, Role.ESSENTIAL);
        add(out, "G/system/system/tacl", FileType.BIN, 512, Role.ESSENTIAL);
        add(out, "G/system/zsysconf/config", FileType.CFG, 2, Role.ESSENTIAL);
        add(out, "G/system/ztcpip/profile", FileType.CFG, 1, Role.NETWORK);
        add(out, "etc/hosts", FileType.CFG, 1, Role.NONE);
        add(out, "etc/passwd", FileType.CFG, 2, Role.NONE);
        add(out, "etc/motd", FileType.TXT, 1, Role.NONE);
        add(out, "bin/sh", FileType.BIN, 384, Role.NONE);
        add(out, "var/log/ems.log", FileType.LOG, 32, Role.LOG);
    }

    private static void droidix(final List<SystemFile> out) {
        add(out, "init", FileType.BIN, 2_048, Role.ESSENTIAL);
        add(out, "system/framework/framework.jar", FileType.OTHER, 24_576, Role.ESSENTIAL);
        add(out, "system/bin/app_process", FileType.BIN, 64, Role.ESSENTIAL);
        add(out, "system/build.prop", FileType.CFG, 4, Role.ESSENTIAL);
        add(out, "system/app/Launcher.apk", FileType.OTHER, 8_192, Role.SHELL);
        add(out, "system/media/bootanimation.zip", FileType.OTHER, 4_096, Role.NONE);
        add(out, "system/etc/hosts", FileType.CFG, 1, Role.NETWORK);
    }

    private static void dos(final List<SystemFile> out) {
        add(out, "IO.SYS", FileType.SYS, 40, Role.ESSENTIAL);
        add(out, "MCDOS.SYS", FileType.SYS, 38, Role.ESSENTIAL);
        add(out, "COMMAND.COM", FileType.OTHER, 54, Role.ESSENTIAL);
        add(out, "CONFIG.SYS", FileType.CFG, 1, Role.NONE);
        add(out, "AUTOEXEC.BAT", FileType.CMD, 1, Role.NONE);
        add(out, "DOS/EDIT.COM", FileType.OTHER, 70, Role.NONE);
        add(out, "DOS/FORMAT.COM", FileType.OTHER, 23, Role.NONE);
        add(out, "DOS/MEM.EXE", FileType.EXE, 32, Role.NONE);
        add(out, "DOS/FDISK.EXE", FileType.EXE, 29, Role.NONE);
        add(out, "DOS/SCANDISK.EXE", FileType.EXE, 124, Role.NONE);
        add(out, "DOS/CHKDSK.EXE", FileType.EXE, 12, Role.NONE);
        add(out, "DOS/DELTREE.EXE", FileType.EXE, 11, Role.NONE);
        add(out, "DOS/XCOPY.EXE", FileType.EXE, 16, Role.NONE);
        add(out, "DOS/MOUSE.COM", FileType.OTHER, 56, Role.MOUSE);
        add(out, "DOS/HIMEM.SYS", FileType.SYS, 29, Role.MEMORY);
        add(out, "DOS/EMM386.EXE", FileType.EXE, 120, Role.NONE);
    }

    private static void quince(final List<SystemFile> out) {
        // The firmware's loader, the kernel it loads, the first process, the linker every program needs, and the
        // file that says which system this is.
        add(out, QX_CORE + "/boot.efi", FileType.OTHER, 640, Role.ESSENTIAL);
        add(out, QX_LIBRARY + "/Kernels/kernel", FileType.SYS, 16_384, Role.ESSENTIAL);
        add(out, "sbin/launchd", FileType.BIN, 384, Role.ESSENTIAL);
        add(out, "usr/lib/dyld", FileType.OTHER, 1_024, Role.ESSENTIAL);
        add(out, QX_CORE + "/SystemVersion.plist", FileType.OTHER, 1, Role.ESSENTIAL);
        add(out, QX_CORE + "/Seeker.app", FileType.OTHER, 24_576, Role.SHELL);
        add(out, QX_CORE + "/Dock.app", FileType.OTHER, 8_192, Role.DOCK);
        add(out, QX_EXTENSIONS + "/QuinceNetwork.kext", FileType.OTHER, 384, Role.NETWORK);
        add(out, QX_EXTENSIONS + "/QuinceGraphics.kext", FileType.OTHER, 4_096, Role.VIDEO);
        add(out, QX_EXTENSIONS + "/QuinceAudio.kext", FileType.OTHER, 768, Role.AUDIO);
        add(out, QX_EXTENSIONS + "/QuinceUSB.kext", FileType.OTHER, 512, Role.USB);
        add(out, QX_EXTENSIONS + "/QuinceDVD.kext", FileType.OTHER, 256, Role.CDROM);
        add(out, QX_LIBRARY + "/Fonts/Lucida Grande.ttc", FileType.OTHER, 2_048, Role.FONT);
        add(out, QX_LIBRARY + "/Sounds/Funk.aiff", FileType.OTHER, 64, Role.SOUND);
        add(out, QX_LIBRARY + "/Sounds/Glass.aiff", FileType.OTHER, 64, Role.SOUND);
        add(out, QX_LIBRARY + "/LaunchDaemons/com.quince.syslogd.plist", FileType.OTHER, 1, Role.NONE);
        add(out, QX_LIBRARY + "/Frameworks/QuinceKit.framework", FileType.OTHER, 12_288, Role.NONE);
        add(out, QX_LIBRARY + "/Displays/Overrides.plist", FileType.OTHER, 1, Role.NONE);
        add(out, QX_LIBRARY + "/Keychains/SystemRootCertificates.keychain", FileType.OTHER, 256, Role.NONE);
        add(out, QX_LIBRARY + "/Caches/com.quince.kext.caches", FileType.OTHER, 2_048, Role.LOG);
        add(out, QX_CORE + "/Cursors/arrow.cur", FileType.OTHER, 4, Role.CURSOR);
        add(out, "Library/Desktop Pictures/Aqua Blue.png", FileType.PNG, 2_048, Role.WALLPAPER);
        add(out, "var/log/system.log", FileType.LOG, 64, Role.LOG);
    }

    private static void classicQuince(final List<SystemFile> out) {
        add(out, CLASSIC + "/System", FileType.OTHER, 4_096, Role.ESSENTIAL);
        add(out, CLASSIC + "/Seeker", FileType.OTHER, 1_536, Role.ESSENTIAL);
        add(out, CLASSIC + "/Extensions/Network Extension", FileType.OTHER, 256, Role.NETWORK);
        add(out, CLASSIC + "/Extensions/Display Extension", FileType.OTHER, 512, Role.VIDEO);
        add(out, CLASSIC + "/Extensions/Sound Manager", FileType.OTHER, 256, Role.AUDIO);
        add(out, CLASSIC + "/Extensions/USB Support", FileType.OTHER, 192, Role.USB);
        add(out, CLASSIC + "/Extensions/CD-ROM Driver", FileType.OTHER, 64, Role.CDROM);
        add(out, CLASSIC + "/Control Panels/Monitors", FileType.OTHER, 64, Role.NONE);
        add(out, CLASSIC + "/Control Panels/Sound", FileType.OTHER, 64, Role.NONE);
        add(out, CLASSIC + "/Fonts/Chicago", FileType.OTHER, 64, Role.FONT);
        add(out, CLASSIC + "/Fonts/Geneva", FileType.OTHER, 64, Role.FONT);
        add(out, CLASSIC + "/Preferences/Seeker Preferences", FileType.OTHER, 4, Role.NONE);
        add(out, CLASSIC + "/Startup Items/Read Me", FileType.TXT, 2, Role.NONE);
        add(out, CLASSIC + "/Clipboard", FileType.OTHER, 4, Role.LOG);
    }

    private static void add(final List<SystemFile> out, final String path, final FileType type, final long sizeKb,
                            final Role role) {
        out.add(new SystemFile(path, type, sizeKb, role));
    }
}
