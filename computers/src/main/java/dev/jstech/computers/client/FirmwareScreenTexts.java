/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/**
 * What a machine's firmware says on the glass: the boot menus, the self-test, the hardware the setup reads out and the
 * network boot. The setup's own pages say theirs in the package that draws them.
 *
 * <p>Kept apart from the screens that draw it, since the language generator loads every class that declares sentences,
 * on a server as well, where screens do not exist.
 */
@TextHolder
public final class FirmwareScreenTexts {

    public static final TextKey DISK = TextKey.of("jsc.firmware.screen.disk", "Disk %s");
    public static final TextKey DISK_DEVICE = TextKey.of("jsc.firmware.screen.disk_device", "Disk %s %s");
    public static final TextKey BOOT_MENU = TextKey.of("jsc.firmware.screen.boot_menu", "Boot Menu");
    public static final TextKey BOOT_MENU_THIS_BOOT =
            TextKey.of("jsc.firmware.screen.boot_menu_this_boot", "Boot Menu  (this boot only)");
    public static final TextKey THIS_BOOT_ONLY = TextKey.of("jsc.firmware.screen.this_boot_only", "this boot only");
    public static final TextKey KEYS_TUBE =
            TextKey.of("jsc.firmware.screen.keys_tube", "Up/Down  select     Enter  boot");
    public static final TextKey KEYS_BLUE =
            TextKey.of("jsc.firmware.screen.keys_blue", "Up/Down: Select     Enter: Boot");
    public static final TextKey KEYS_DIALOG =
            TextKey.of("jsc.firmware.screen.keys_dialog", "Up/Down Select   Enter Boot");

    // The self-test.
    public static final TextKey ENTERING_SETUP =
            TextKey.of("jsc.firmware.screen.entering_setup", "Entering SETUP ...");
    public static final TextKey KEYS_POST =
            TextKey.of("jsc.firmware.screen.keys_post", "DEL  Setup      F12  Boot Menu");
    /* The hint of the boards that printed it, around the two keys lifted out of it. */
    public static final TextKey HINT_PRESS = TextKey.of("jsc.firmware.screen.hint_press", "Press ");
    public static final TextKey HINT_SETUP = TextKey.of("jsc.firmware.screen.hint_setup", " to enter SETUP, ");
    public static final TextKey HINT_BOOT_MENU = TextKey.of("jsc.firmware.screen.hint_boot_menu", " for Boot Menu");
    public static final TextKey READING_CONFIG =
            TextKey.of("jsc.firmware.screen.reading_config", "Reading system configuration ...");
    public static final TextKey MAIN_PROCESSOR = TextKey.of("jsc.firmware.screen.main_processor", "Main Processor : ");
    public static final TextKey PROCESSOR = TextKey.of("jsc.firmware.screen.processor", "Processor : ");
    public static final TextKey NOT_DETECTED = TextKey.of("jsc.firmware.screen.not_detected", "not detected");
    public static final TextKey BOARD = TextKey.of("jsc.firmware.screen.board", "Board     : %s");
    public static final TextKey VIDEO_ADAPTER = TextKey.of("jsc.firmware.screen.video_adapter", "Video Adapter  : %s");
    public static final TextKey VIDEO = TextKey.of("jsc.firmware.screen.video", "Video     : %s");
    public static final TextKey NONE = TextKey.of("jsc.firmware.screen.none", "none");
    public static final TextKey DETECTING_DRIVES_OLD =
            TextKey.of("jsc.firmware.screen.detecting_drives_old", "Detecting drives ...");
    public static final TextKey DETECTING_DRIVES =
            TextKey.of("jsc.firmware.screen.detecting_drives", "Detecting drives...");
    public static final TextKey BOOTING_FROM = TextKey.of("jsc.firmware.screen.booting_from", "Booting from %s ...");
    public static final TextKey CPU_OLD = TextKey.of("jsc.firmware.screen.cpu_old", "  %s MHz  %s");
    public static final TextKey CPU_ONE_CORE =
            TextKey.of("jsc.firmware.screen.cpu_one_core", "   %s core   %s MHz   %s");
    public static final TextKey CPU_CORES = TextKey.of("jsc.firmware.screen.cpu_cores", "   %s cores   %s MHz   %s");
    public static final TextKey MEMORY_OLD = TextKey.of("jsc.firmware.screen.memory_old", "Memory Testing : %sK OK");
    public static final TextKey MEMORY = TextKey.of("jsc.firmware.screen.memory", "Memory    : %s KB OK");

    // What a machine says when it starts, or will not.
    public static final TextKey THE_MEDIUM = TextKey.of("jsc.firmware.screen.the_medium", "the medium");
    /* A device and what it holds: "Disk 0: Frames XP". */
    public static final TextKey ENTRY = TextKey.of("jsc.firmware.screen.entry", "%s: %s");
    public static final TextKey DISK_NAMED = TextKey.of("jsc.firmware.screen.disk_named", "Disk %s · %s");
    public static final TextKey REPAIR = TextKey.of("jsc.firmware.screen.repair",
            "Put in an installation medium and install over it to repair.");
    public static final TextKey NON_SYSTEM_DISK =
            TextKey.of("jsc.firmware.screen.non_system_disk", "Non-system disk or disk error");
    public static final TextKey REPLACE_DISK =
            TextKey.of("jsc.firmware.screen.replace_disk", "Replace and press any key when ready");
    public static final TextKey DISK_BOOT_FAILURE = TextKey.of("jsc.firmware.screen.disk_boot_failure",
            "DISK BOOT FAILURE, INSERT SYSTEM DISK AND PRESS ENTER");
    public static final TextKey NO_BOOTABLE_FOUND =
            TextKey.of("jsc.firmware.screen.no_bootable_found", "No bootable device found");
    public static final TextKey PRESS_ANY_KEY_SETUP =
            TextKey.of("jsc.firmware.screen.press_any_key_setup", "Press any key to enter Setup");
    public static final TextKey NO_BOOTABLE = TextKey.of("jsc.firmware.screen.no_bootable", "No bootable device");
    public static final TextKey NOTHING_ATTACHED = TextKey.of("jsc.firmware.screen.nothing_attached",
            "No disk and no drive is attached to this computer.");
    public static final TextKey INSERT_MEDIA = TextKey.of("jsc.firmware.screen.insert_media",
            "Insert installation media and press Enter, or DEL for Setup");
    public static final TextKey ENTERING_SETUP_NOW =
            TextKey.of("jsc.firmware.screen.entering_setup_now", "Entering Setup ...");
    /* The two keys along a modern machine's foot, each followed by what it does. */
    public static final TextKey KEY_SETUP = TextKey.of("jsc.firmware.screen.key_setup", " Setup   ");
    public static final TextKey KEY_BOOT_MENU = TextKey.of("jsc.firmware.screen.key_boot_menu", " Boot Menu");
    /* A machine summed up on one line: processor, cores, memory, instruction set. */
    public static final TextKey SUMMARY = TextKey.of("jsc.firmware.screen.summary", "%s · %s · %s · %s");
    public static final TextKey CORE_COUNT_ONE = TextKey.of("jsc.firmware.screen.core_count_one", "%s core");
    public static final TextKey CORE_COUNT_MANY = TextKey.of("jsc.firmware.screen.core_count_many", "%s cores");

    // What the setup, the boot menus and the installer say alike.
    public static final TextKey EXIT = TextKey.of("jsc.firmware.screen.exit", "Exit");
    public static final TextKey NO_INSTALLER_ON_MEDIUM =
            TextKey.of("jsc.firmware.screen.no_installer_on_medium", "There is no installer on that medium.");
    /*
     * A medium's system and the note of its row, which says in a few words of its own why it does not start: "for
     * x86 / IA-64 processors", "Legacy era or later". The note is set after the sentence, whole, since one built round
     * it read wrong for one of the two.
     */
    public static final TextKey NEEDS_HARDWARE =
            TextKey.of("jsc.firmware.screen.needs_hardware", "%s does not start on this machine (%s).");
    public static final TextKey NO_INSTALLABLE =
            TextKey.of("jsc.firmware.screen.no_installable", "No installable system in a linked drive.");
    public static final TextKey AUTOMATIC = TextKey.of("jsc.firmware.screen.automatic", "automatic");
    /* Something and, beside it, what it is or holds: "Disk 0  (Frames XP)". */
    public static final TextKey BESIDE = TextKey.of("jsc.firmware.screen.beside", "%s  (%s)");
    public static final TextKey BOOT = TextKey.of("jsc.firmware.screen.boot", "BOOT");
    public static final TextKey DETECTING_DEVICES =
            TextKey.of("jsc.firmware.screen.detecting_devices", "Detecting devices ...");
    public static final TextKey FIRST = TextKey.of("jsc.firmware.screen.first", "1st");
    public static final TextKey MORE = TextKey.of("jsc.firmware.screen.more", "+%s more");

    // The hardware page.
    public static final TextKey DETECTING = TextKey.of("jsc.firmware.screen.detecting", "detecting ...");
    public static final TextKey ARCH_BITS = TextKey.of("jsc.firmware.screen.arch_bits", "%s  (%s-bit)");
    public static final TextKey CORES_AT = TextKey.of("jsc.firmware.screen.cores_at", "%s @ %s MHz");
    public static final TextKey RAM_SOLDERED = TextKey.of("jsc.firmware.screen.ram_soldered", "%s MB  (soldered)");
    public static final TextKey RAM_SLOTS = TextKey.of("jsc.firmware.screen.ram_slots", "%s MB  (%s of %s slots)");
    public static final TextKey MONITORS_PORTS = TextKey.of("jsc.firmware.screen.monitors_ports",
            "%s of %s video outputs in use");
    public static final TextKey LABEL_PROCESSOR = TextKey.of("jsc.firmware.screen.label_processor", "Processor");
    public static final TextKey LABEL_ISA = TextKey.of("jsc.firmware.screen.label_isa", "Instruction Set");
    public static final TextKey LABEL_CORES = TextKey.of("jsc.firmware.screen.label_cores", "Cores");
    public static final TextKey LABEL_MEMORY = TextKey.of("jsc.firmware.screen.label_memory", "Memory");
    public static final TextKey LABEL_GRAPHICS = TextKey.of("jsc.firmware.screen.label_graphics", "Graphics");
    public static final TextKey LABEL_VIDEO = TextKey.of("jsc.firmware.screen.label_video", "Video");
    public static final TextKey LABEL_BOARD = TextKey.of("jsc.firmware.screen.label_board", "Board");
    public static final TextKey LABEL_MONITORS = TextKey.of("jsc.firmware.screen.label_monitors", "Monitors");
    public static final TextKey LABEL_HARDWARE_ERA =
            TextKey.of("jsc.firmware.screen.label_hardware_era", "Hardware Era");
    public static final TextKey LABEL_BOOT_DISK = TextKey.of("jsc.firmware.screen.label_boot_disk", "Boot Disk");
    public static final TextKey LABEL_POWER_SUPPLY =
            TextKey.of("jsc.firmware.screen.label_power_supply", "Power Supply");
    /** The processor's temperature. */
    public static final TextKey LABEL_CPU_TEMPERATURE = TextKey.of("jsc.firmware.screen.label_cpu_temperature",
            "CPU Temperature");
    public static final TextKey CPU_TEMPERATURE = TextKey.of("jsc.firmware.screen.cpu_temperature", "%s °C");
    /** The power supply's wear. */
    public static final TextKey PSU_WORN = TextKey.of("jsc.firmware.screen.psu_worn", "%s%% worn");
    public static final TextKey LABEL_INSTALL_TARGET =
            TextKey.of("jsc.firmware.screen.label_install_target", "Install Target");
    public static final TextKey NO_DISK = TextKey.of("jsc.firmware.screen.no_disk", "no disk");

    // The storage page.
    public static final TextKey NO_CONTROLLER =
            TextKey.of("jsc.firmware.screen.no_controller", "No storage controller fitted.");
    public static final TextKey MOUNT_CONTROLLER = TextKey.of("jsc.firmware.screen.mount_controller",
            "Seat a Vaultis Array card in one of this machine's expansion slots.");
    public static final TextKey UNCONFIGURED = TextKey.of("jsc.firmware.screen.unconfigured", "unconfigured");
    public static final TextKey DEGRADED = TextKey.of("jsc.firmware.screen.degraded", "degraded");
    public static final TextKey HEALTHY = TextKey.of("jsc.firmware.screen.healthy", "healthy");
    public static final TextKey LABEL_CONTROLLER = TextKey.of("jsc.firmware.screen.label_controller", "Controller");
    public static final TextKey RAID_CONTROLLER = TextKey.of("jsc.firmware.screen.raid_controller", "RAID Controller");
    public static final TextKey LABEL_MEMBER_DRIVES =
            TextKey.of("jsc.firmware.screen.label_member_drives", "Member drives");
    public static final TextKey COUNT_OF = TextKey.of("jsc.firmware.screen.count_of", "%s of %s");
    public static final TextKey LABEL_ARRAY_STATE = TextKey.of("jsc.firmware.screen.label_array_state", "Array state");
    public static final TextKey NONE_INDEPENDENT =
            TextKey.of("jsc.firmware.screen.none_independent", "NONE (independent)");
    public static final TextKey RAID0_STRENGTH = TextKey.of("jsc.firmware.screen.raid0_strength", "+25%% throughput");
    public static final TextKey RAID1_STRENGTH =
            TextKey.of("jsc.firmware.screen.raid1_strength", "survives to 1 drive");
    public static final TextKey RAID5_STRENGTH = TextKey.of("jsc.firmware.screen.raid5_strength", "survives 1 loss");
    public static final TextKey NEEDS_DRIVES = TextKey.of("jsc.firmware.screen.needs_drives", "needs %s drives");
    public static final TextKey CAPACITY_ITEMS = TextKey.of("jsc.firmware.screen.capacity_items", "%s items");

    // The boot manager's help under its list; its first two lines read as one sentence.
    public static final TextKey LOADER_HELP_FIRST = TextKey.of("jsc.firmware.screen.loader_help_first",
            "   Use the Up and Down keys to select which entry is");
    public static final TextKey LOADER_HELP_SECOND = TextKey.of("jsc.firmware.screen.loader_help_second",
            "   highlighted. Press Enter to boot the selected entry.");
    public static final TextKey LOADER_HELD = TextKey.of("jsc.firmware.screen.loader_held",
            "The highlighted entry will be executed when you press Enter.");
    public static final TextKey LOADER_COUNTDOWN = TextKey.of("jsc.firmware.screen.loader_countdown",
            "The highlighted entry will be executed automatically in %ss.");
    /* systemd-boot's own count, under its list of NixOS's generations, and what a generation is for. */
    public static final TextKey SYSTEMD_BOOT_IN = TextKey.of("jsc.firmware.screen.systemd_boot_in", "Boot in %s s.");
    public static final TextKey SYSTEMD_KEEPS =
            TextKey.of("jsc.firmware.screen.systemd_keeps", "d keeps it as the one it starts");
    public static final TextKey SYSTEMD_KEPT =
            TextKey.of("jsc.firmware.screen.systemd_kept", "this is the one it starts");
    public static final TextKey NIX_AGAINST = TextKey.of("jsc.firmware.screen.nix_against",
            "Generation %s against the newest one");
    public static final TextKey NIX_YOUR_FILES = TextKey.of("jsc.firmware.screen.nix_your_files",
            "Your files are the same in every one of them.");

    // The network boot: the PXE agent's screen, and the UEFI's HTTP Boot list.
    public static final TextKey PXE_AGENT = TextKey.of("jsc.firmware.screen.pxe_agent", "%s PXE Boot Agent v2.1");
    public static final TextKey PXE_CARD = TextKey.of("jsc.firmware.screen.pxe_card", "CLIENT MAC ADDR: %s");
    public static final TextKey PXE_ADDRESSES = TextKey.of("jsc.firmware.screen.pxe_addresses",
            "CLIENT IP: %s  MASK: %s  DHCP IP: %s");
    public static final TextKey PXE_MIRROR = TextKey.of("jsc.firmware.screen.pxe_mirror", "Mirror: %s (%s)");
    public static final TextKey PXE_TITLE =
            TextKey.of("jsc.firmware.screen.pxe_title", "Network boot - the Mirror on %s");
    public static final TextKey NET_INSTALLER = TextKey.of("jsc.firmware.screen.net_installer", "%s installer");
    public static final TextKey PXE_COMMUNITY = TextKey.of("jsc.firmware.screen.pxe_community", "%s, community");
    public static final TextKey LOCAL_DISK = TextKey.of("jsc.firmware.screen.local_disk", "Boot from the local disk");
    public static final TextKey ONLY_RUNS = TextKey.of("jsc.firmware.screen.only_runs",
            "Only what this computer can run is listed.");
    public static final TextKey PXE_ENTER = TextKey.of("jsc.firmware.screen.pxe_enter", "Enter: boot");
    public static final TextKey PXE_CHOOSE = TextKey.of("jsc.firmware.screen.pxe_choose", "Up/Down: choose");
    public static final TextKey PXE_BACK = TextKey.of("jsc.firmware.screen.pxe_back", "Esc: back to the firmware");
    public static final TextKey HTTP_TITLE =
            TextKey.of("jsc.firmware.screen.http_title", "HTTP Boot - the Mirror on %s");
    public static final TextKey HTTP_WHERE = TextKey.of("jsc.firmware.screen.http_where", "%s - %s");
    public static final TextKey HTTP_COMMUNITY = TextKey.of("jsc.firmware.screen.http_community", "%s - community");
    public static final TextKey HTTP_MORE = TextKey.of("jsc.firmware.screen.http_more", "%s more");
    public static final TextKey HTTP_SCROLL = TextKey.of("jsc.firmware.screen.http_scroll", "scroll");
    public static final TextKey HTTP_STARTED = TextKey.of("jsc.firmware.screen.http_started",
            "Start HTTP Boot over IPv4 ... the list came from %s.");
    public static final TextKey HTTP_INSTALL = TextKey.of("jsc.firmware.screen.http_install", "INSTALL");
    public static final TextKey HTTP_BACK = TextKey.of("jsc.firmware.screen.http_back", "BACK");

    private FirmwareScreenTexts() {
    }

    /** A sentence as the player reads it. */
    static String of(final TextKey key) {
        return GameText.resolve(key.text());
    }

    /** A text as the player reads it. */
    static String of(final Text text) {
        return GameText.resolve(text);
    }
}
