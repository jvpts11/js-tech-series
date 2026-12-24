/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.datagen.advancement;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.HardwareItems;
import dev.jstech.computers.advancement.JscEvents;
import net.minecraft.advancements.Criterion;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Stream;

/**
 * The operating systems: each one's first install, the things done at their prompts and desktops, and the
 * challenges of the hard ways in. A first install is the first time an installed system comes up in front of
 * somebody, which is marked on the disk, so erasing it and installing again counts again.
 */
public final class SystemAdvancements extends JscAdvancementTab {

    private static final List<String> DISTRIBUTIONS = List.of("ubuntu", "debian", "fedora", "arch", "gentoo");
    private static final List<String> FRAMES_EDITIONS = List.of("frames_95", "frames_xp", "frames_7", "frames_10",
            "frames_11", "frames_12");
    /*
     * Where screenfetch installs: every distribution, Linux Mint, NixOS, CachyOS, ChromoOS, the three BSDs and the
     * Frames of the desk. UNIX has no package for it, and the workstation Unixes, Solarix in six releases and PK-UX in
     * three, are left to their own tasks rather than made a grind of nine machines. Built from the lists above so a
     * distribution or an edition added to one cannot be left out of the challenge.
     */
    private static final List<String> SCREENFETCH_SYSTEMS = Stream.of(DISTRIBUTIONS,
            List.of("linux_mint", "nixos", "cachyos", "chromo_os", "freebsd", "openbsd", "netbsd"), FRAMES_EDITIONS)
            .flatMap(List::stream).toList();
    /*
     * Where fetch runs: every system of the Transition era and after that has a shell, Droidix aside, which keeps to
     * its Store's apps. Frames from 7 and its server, the later Linux systems, Solarix from 10, PK-UX's last release,
     * NonStop OS, and Quince's from the Server on.
     */
    private static final List<String> FETCH_SYSTEMS = List.of("frames_7", "frames_server_2008", "frames_10",
            "frames_11", "frames_12", "nixos", "linux_mint", "cachyos", "chromo_os", "solarix_10", "solarix_11",
            "solarix_11_4", "pk_ux_11i_v3", "nonstop_os", "quince_os_x_server", "quinceos", "quinceos_30");
    /* The five kinds of processor NetBSD has to come up on: its port to each of them is the point of it. */
    private static final List<String> NETBSD_FAMILIES = List.of("x86", "m68k", "powerpc", "sparc", "arm");

    public SystemAdvancements() {
        super("systems", ResourceLocation.withDefaultNamespace("textures/block/deepslate_tiles.png"));
        this.root(ComputingModule.CD_ROM.get(), "Operating Systems", "Boot a computer into an operating system",
                bootedAny());

        this.task("abort_retry_fail", "root", ComputingModule.FLOPPY_DISK.get(), "Abort, Retry, Fail?",
                "Install MC-DOS and boot it", booted("mc_dos"));
        this.task("feels_like_the_old_days", "abort_retry_fail", ComputingModule.ETHERNET_CABLE.item(),
                "Feels like the old days", "Install MC-NET and boot it", booted("mc_net"));

        this.task("start_me_up", "root", ComputingModule.CD_ROM.get(), "Start Me Up",
                "Install Frames 95 and boot it", booted("frames_95"));
        this.task("the_goat", "start_me_up", ComputingModule.DVD_ROM.get(), "The goat",
                "Install Frames XP and boot it", booted("frames_xp"));
        // The editions follow one another in the order they came, each install opening the next.
        this.task("never_upgrading", "the_goat", ComputingModule.DVD_ROM.get(), "Never Upgrading",
                "Install Frames 7 and boot it", booted("frames_7"));
        this.task("what_happened_to_frames_9", "never_upgrading", ComputingModule.USB_FLASH_DRIVE.get(),
                "What Happened to Frames 9?", "Install Frames 10 and boot it", booted("frames_10"));
        this.task("bloat_11", "what_happened_to_frames_9", ComputingModule.USB_FLASH_DRIVE.get(),
                "More like, Bloat 11", "Install Frames 11 and boot it", booted("frames_11"));

        this.task("where_it_all_started", "root", ComputingModule.VINTAGE_PERSONAL_COMPUTER.item(),
                "Where it all started long ago...", "Install UNIX and boot it", booted("unix"));
        this.task("not_linux", "where_it_all_started", ComputingModule.LEGACY_PERSONAL_COMPUTER.item(),
                "It's Not Linux, Stop Asking", "Install FreeBSD and boot it", booted("freebsd"));
        this.challenge("built_from_ports", "not_linux", Items.CRAFTING_TABLE, "Built from Ports",
                "Build a program from a BSD's ports tree and install it", on(JscEvents.BUILT_FROM_PORTS));
        this.challenge("clockwork", "where_it_all_started", Items.CLOCK, "Clockwork",
                "Have cron run a job on UNIX on Vintage hardware", on(JscEvents.CLOCKWORK));

        this.task("bloat_everywhere", "root", ComputingModule.DVD_ROM.get(), "Bloat everywhere, but linux",
                "Install Ubuntu and boot it", booted("ubuntu"));
        this.task("universal", "bloat_everywhere", ComputingModule.DVD_ROM.get(),
                "The Universal Operating System", "Install Debian and boot it", booted("debian"));
        this.task("freedom", "universal", ComputingModule.DVD_ROM.get(), "Freedom, Friends, Features, First",
                "Install Fedora and boot it", booted("fedora"));
        this.challenge("i_use_arch_btw", "freedom", ComputingModule.USB_FLASH_DRIVE.get(), "I Use Arch BTW",
                "Install Arch Linux by hand from the live medium and boot it", booted("arch"));
        this.challenge("recompile", "i_use_arch_btw", ComputingModule.CD_ROM.get(), "Didn't Like It? Recompile!",
                "Build Gentoo from source and boot it", booted("gentoo"));
        final Map<String, Supplier<Criterion<?>>> everyDistribution = new LinkedHashMap<>();
        for (final String distribution : DISTRIBUTIONS) {
            everyDistribution.put(distribution, booted(distribution));
        }
        this.challengeOfAll("distro_hopper", "recompile", Items.RABBIT_FOOT, "Distro Hopper",
                "Install and boot all five distributions", everyDistribution);
        final Map<String, Supplier<Criterion<?>>> everyScreenfetch = new LinkedHashMap<>();
        for (final String system : SCREENFETCH_SYSTEMS) {
            everyScreenfetch.put(system, on(JscEvents.SCREENFETCH, system));
        }
        this.challengeOfAll("professional_larper", "distro_hopper", Items.PAINTING, "Professional Larper",
                "Run screenfetch on every system it installs on", everyScreenfetch);
        final Map<String, Supplier<Criterion<?>>> everyFetch = new LinkedHashMap<>();
        for (final String system : FETCH_SYSTEMS) {
            everyFetch.put(system, on(JscEvents.FETCH, system));
        }
        this.challengeOfAll("the_gigalarper", "professional_larper", Items.ITEM_FRAME, "The Gigalarper",
                "Run fetch on every system from the Transition era on", everyFetch);

        this.task("press_del", "root", HardwareItems.MOTHERBOARD_ATX_TRANSITION_AM3.get(), "Press DEL to Enter Setup",
                "Open a computer's firmware setup", on(JscEvents.FIRMWARE_SETUP));
        this.goal("best_of_both_worlds", "press_del", HardwareItems.DISK_TRENCH_20M.get(),
                "The Best of Both Worlds", "Boot one of two systems sharing a disk from the boot menu",
                on(JscEvents.DUAL_BOOT));
        this.secret("format_c", "press_del", Items.LAVA_BUCKET, "Format C:",
                "Erase a disk that held an installed system", on(JscEvents.SYSTEM_ERASED));

        this.task("rtfm", "root", Items.BOOK, "RTFM", "Open a manual page", on(JscEvents.MAN_PAGE));
        this.task("sudo_make_me_a_sandwich", "rtfm", Items.BREAD, "sudo make me a sandwich",
                "Install a package from the Mirror", on(JscEvents.MIRROR_INSTALL));
        this.task("not_responding", "root", Items.BARRIER, "Not Responding",
                "End a program from the Task Manager", on(JscEvents.TASK_ENDED));
        this.challenge("professional_procrastinator", "not_responding", Items.TNT, "Professional Procrastinator",
                "Win Minesweeper on the Expert board", on(JscEvents.MINESWEEPER_EXPERT));
        this.task("im_in", "root", Items.ENDER_EYE, "I'm In",
                "Take control of another computer through Remote Control", on(JscEvents.REMOTE_CONTROL));

        this.task("hello", "root", item("jsc:russet_128k"), "hello", "Start Quince System on a Russet 128K",
                booted("quince_system"));
        this.task("good_enough_to_lick", "hello", Items.PRISMARINE_CRYSTALS, "Good Enough to Lick",
                "Install Quince OS X", booted("quince_os_x"));
        this.task("only_two_remote_holes", "not_linux", Items.PUFFERFISH, "Only Two Remote Holes",
                "Install OpenBSD", booted("openbsd"));
        this.task("of_course_it_runs_netbsd", "not_linux", Items.WHITE_BANNER, "Of Course It Runs NetBSD",
                "Install NetBSD and boot it", booted("netbsd"));
        final Map<String, Supplier<Criterion<?>>> everyPort = new LinkedHashMap<>();
        for (final String family : NETBSD_FAMILIES) {
            everyPort.put(family, on(JscEvents.NETBSD_BOOTED, family));
        }
        this.challengeOfAll("even_the_toaster", "of_course_it_runs_netbsd", Items.BREAD, "Even the Toaster",
                "Boot NetBSD on an x86, a 68k, a PowerPC, a SPARC and an ARM machine", everyPort);
        this.task("here_comes_the_sun", "where_it_all_started", Items.SUNFLOWER, "Here Comes the Sun",
                "Install Solarix and boot it", on(JscEvents.FAMILY_BOOTED, "solarix"));
        this.task("big_iron", "where_it_all_started", Items.IRON_BLOCK, "Big Iron",
                "Install PK-UX on an Itanic and boot it", on(JscEvents.FAMILY_BOOTED, "pk_ux"));
        this.task("works_on_every_machine", "universal", Items.SNOWBALL, "It Works on Every Machine",
                "Install NixOS and boot it", booted("nixos"));
        this.task("every_cycle_counts", "freedom", Items.SUGAR, "Every Cycle Counts",
                "Install CachyOS and boot it", booted("cachyos"));
        this.task("just_one_more_edition", "bloat_11", ComputingModule.USB_FLASH_DRIVE.get(),
                "Just One More Edition", "Install Frames 12 and boot it", booted("frames_12"));
        this.task("glass_all_the_way_down", "good_enough_to_lick", Items.GLASS, "Glass All the Way Down",
                "Install quinceOS 30 and boot it", booted("quinceos_30"));
        this.task("sideloaded", "root", Items.LIME_DYE, "Sideloaded", "Install Droidix on a computer and boot it",
                booted("droidix"));
        this.task("light_as_a_browser", "root", Items.FEATHER, "Light as a Browser",
                "Install ChromoOS on a computer and boot it", booted("chromo_os"));
        this.task("mint_condition", "universal", item("jsc:dvd_rw"), "Mint Condition", "Install Linux Mint",
                booted("linux_mint"));
        this.task("slide_to_unlock", "root", item("jsc:qphone"), "Slide to Unlock",
                "Unlock a portable for the first time", on(JscEvents.PORTABLE_UNLOCKED));
        this.secret("not_properly_shut_down", "press_del", HardwareItems.DISK_TRENCH_20M.get(),
                "Not Properly Shut Down",
                "Watch a system check its disk after a sudden shutdown", on(JscEvents.DISK_CHECKED));
        this.task("abandonware", "root", Items.COBWEB, "Abandonware",
                "Install a system found in an abandoned building", on(JscEvents.FOUND_SYSTEM));
        this.task("shrink_wrapped", "root", Items.EMERALD, "Shrink-Wrapped",
                "Buy a system or a program from a Programmer", on(JscEvents.PROGRAMMER_TRADE));
        this.task("just_a_backup", "shrink_wrapped", item("jsc:cd_rw"), "Just a Backup",
                "Copy an installer disc onto a blank one", on(JscEvents.INSTALLER_COPIED));
    }
}
