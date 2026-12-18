/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.storage.DiskHealth;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/**
 * What This PC says in words of its own: the machine's card, its sections, each drive's row and tooltip, and the
 * hardware list. The machine's, the disks', the media's, the systems' and the programs' names are data, and so are
 * counts, clocks and drive letters. Kept apart from the window so the language generator can read it on a server
 * too, where windows do not exist.
 */
@TextHolder
final class ThisPcTexts {

    static final TextKey TITLE = TextKey.of("jsc.this_pc.title", "This PC");

    // The machine's card.
    static final TextKey RENAME = TextKey.of("jsc.this_pc.rename", "Rename");
    /** The card's second line on a network: the full name the computer resolves as, and its address. */
    static final TextKey NAME_AND_ADDRESS = TextKey.of("jsc.this_pc.name_and_address", "%s · %s");
    static final TextKey KIND_ERA_SYSTEM = TextKey.of("jsc.this_pc.kind_era_system", "%s · %s era · %s");
    // The Rename this computer dialog: the name people see and the hostname the network knows.
    static final TextKey RENAME_TITLE = TextKey.of("jsc.this_pc.rename.title", "Rename this computer");
    static final TextKey RENAME_NAME = TextKey.of("jsc.this_pc.rename.name", "Name, for people");
    static final TextKey RENAME_NAME_RULE = TextKey.of("jsc.this_pc.rename.name_rule",
            "Shown in lists, on the Map and over the block; may repeat.");
    static final TextKey RENAME_HOST = TextKey.of("jsc.this_pc.rename.host", "Computer name, on the network");
    static final TextKey RENAME_HOST_RULE = TextKey.of("jsc.this_pc.rename.host_rule",
            "Letters, digits and hyphens; unique on this network.");
    static final TextKey RENAME_FULL = TextKey.of("jsc.this_pc.rename.full", "Full name: %s");
    static final TextKey RENAME_DNS = TextKey.of("jsc.this_pc.rename.dns",
            "The DNS updates by itself when you click OK.");
    static final TextKey RENAME_OK = TextKey.of("jsc.this_pc.rename.ok", "OK");
    static final TextKey RENAME_CANCEL = TextKey.of("jsc.this_pc.rename.cancel", "Cancel");
    // The same dialog in the Unix desktops' words, as GNOME's About names the two.
    static final TextKey RENAME_UNIX_NAME_RULE = TextKey.of("jsc.this_pc.rename.unix_name_rule",
            "what people see: spaces and accents, it may repeat");
    static final TextKey RENAME_UNIX_HOST_RULE = TextKey.of("jsc.this_pc.rename.unix_host_rule",
            "letters, digits and hyphens; one per network");
    static final TextKey RENAME_UNIX_FULL = TextKey.of("jsc.this_pc.rename.unix_full", "On the network as %s");
    static final TextKey RENAME_UNIX_OK = TextKey.of("jsc.this_pc.rename.unix_ok", "Rename");
    // Whether the hostname typed is free.
    static final TextKey HOST_FREE = TextKey.of("jsc.this_pc.rename.free", "%s is free.");
    static final TextKey HOST_TAKEN = TextKey.of("jsc.this_pc.rename.taken",
            "%s is another computer's here: both would answer to it.");
    static final TextKey HOST_BAD = TextKey.of("jsc.this_pc.rename.bad", "%s is not a hostname.");
    static final TextKey HOST_AUTOMATIC = TextKey.of("jsc.this_pc.rename.automatic",
            "Left empty, the computer goes by its automatic name.");
    /** The About page's row under the Device Name: the hostname, the network's domain after it. */
    static final TextKey HOSTNAME_ROW = TextKey.of("jsc.this_pc.about.hostname", "Hostname");
    static final TextKey ERA = TextKey.of("jsc.this_pc.era", "%s era");
    static final TextKey KIND_AND_ERA = TextKey.of("jsc.this_pc.kind_and_era", "%s · %s era");
    static final TextKey NO_SYSTEM = TextKey.of("jsc.this_pc.no_system", "No system installed");
    static final TextKey NOT_ON_NETWORK = TextKey.of("jsc.this_pc.not_on_network", "not on a network");
    static final TextKey ON_NETWORK = TextKey.of("jsc.this_pc.on_network", "network %s");

    // The sections.
    static final TextKey DEVICES_AND_DRIVES = TextKey.of("jsc.this_pc.devices_and_drives", "Devices and drives");
    static final TextKey NO_DRIVES =
            TextKey.of("jsc.this_pc.no_drives", "No disks installed and no drives linked");
    static final TextKey HARDWARE = TextKey.of("jsc.this_pc.hardware", "Hardware");
    static final TextKey INSTALLED_PROGRAMS = TextKey.of("jsc.this_pc.installed_programs", "Installed programs  %s");
    static final TextKey NO_PROGRAMS =
            TextKey.of("jsc.this_pc.no_programs", "None. Insert an installer, or run a package manager.");

    // A drive's row.
    static final TextKey OPEN = TextKey.of("jsc.this_pc.open", "Open");
    static final TextKey INSTALL = TextKey.of("jsc.this_pc.install", "Install");
    static final TextKey EJECT = TextKey.of("jsc.this_pc.eject", "Eject");
    static final TextKey SYSTEM = TextKey.of("jsc.this_pc.system", "System");
    static final TextKey SYSTEM_IS = TextKey.of("jsc.this_pc.system_is", "System · %s");
    static final TextKey FREE = TextKey.of("jsc.this_pc.free", "%s of %s it free");
    static final TextKey CORRUPTED = TextKey.of("jsc.this_pc.corrupted", "%s%% corrupted");
    static final TextKey BAD = TextKey.of("jsc.this_pc.bad", "%s%% bad");
    static final TextKey CORRUPTED_AND_BAD = TextKey.of("jsc.this_pc.corrupted_and_bad", "%s%% corrupted · %s%% bad");
    static final TextKey DISK_FAILED = TextKey.of("jsc.this_pc.disk_failed", "This disk has failed");
    static final TextKey FLOPPY = TextKey.of("jsc.this_pc.floppy", "Floppy");
    static final TextKey CD = TextKey.of("jsc.this_pc.cd", "CD");
    static final TextKey DVD = TextKey.of("jsc.this_pc.dvd", "DVD");
    static final TextKey BLU_RAY = TextKey.of("jsc.this_pc.blu_ray", "Blu-ray");
    static final TextKey USB = TextKey.of("jsc.this_pc.usb", "USB");
    static final TextKey NO_DISC = TextKey.of("jsc.this_pc.no_disc", "no disc");
    static final TextKey DRIVE_AWAY = TextKey.of("jsc.this_pc.drive_away", "%s drive, %s blocks away");
    static final TextKey INSTALLS = TextKey.of("jsc.this_pc.installs", "Installs %s");
    static final TextKey INSTALLED = TextKey.of("jsc.this_pc.installed", "Installed: %s");
    static final TextKey BOOTABLE = TextKey.of("jsc.this_pc.bootable", "bootable");
    static final TextKey PACKAGE = TextKey.of("jsc.this_pc.package", "package %s");
    static final TextKey DATA_MEDIUM = TextKey.of("jsc.this_pc.data_medium", "Data medium · %s stored");

    // A disk's tooltip.
    static final TextKey SYSTEM_NAMED = TextKey.of("jsc.this_pc.system_named", "System: %s");
    static final TextKey SHARE_SYSTEM = TextKey.of("jsc.this_pc.share_system", "  system   %s it");
    static final TextKey SHARE_ITEMS = TextKey.of("jsc.this_pc.share_items", "  items    %s it");
    static final TextKey SHARE_FILES = TextKey.of("jsc.this_pc.share_files", "  files    %s it");
    static final TextKey SHARE_FREE = TextKey.of("jsc.this_pc.share_free", "  free     %s it");

    // The hardware.
    static final TextKey BOARD = TextKey.of("jsc.this_pc.board", "Board");
    static final TextKey PROCESSOR = TextKey.of("jsc.this_pc.processor", "Processor");
    static final TextKey ARCHITECTURE = TextKey.of("jsc.this_pc.architecture", "Architecture");
    static final TextKey MEMORY = TextKey.of("jsc.this_pc.memory", "Memory");
    static final TextKey GRAPHICS = TextKey.of("jsc.this_pc.graphics", "Graphics");
    static final TextKey POWER = TextKey.of("jsc.this_pc.power", "Power");
    static final TextKey PERIPHERALS = TextKey.of("jsc.this_pc.peripherals", "Peripherals");
    static final TextKey BUILD = TextKey.of("jsc.this_pc.build", "Build");
    static final TextKey NONE = TextKey.of("jsc.this_pc.none", "none");
    static final TextKey MEMORY_VALUE = TextKey.of("jsc.this_pc.memory_value", "%s it");
    static final TextKey GRAPHICS_VALUE = TextKey.of("jsc.this_pc.graphics_value", "%s × %s MB VRAM");
    static final TextKey NONE_LINKED = TextKey.of("jsc.this_pc.none_linked", "none linked");
    static final TextKey COMES_UP = TextKey.of("jsc.this_pc.comes_up", "OK, the machine comes up");
    static final TextKey NOT_VALID = TextKey.of("jsc.this_pc.not_valid", "not valid");

    /*
     * The About-style page KDE's Info Center, GNOME's About and Cinnamon's System Info draw instead of the
     * drives explorer above: a hero (the system's mark, its name and its maker) over sections or lists of
     * facts, each a plain key and value.
     */
    static final TextKey OPERATING_SYSTEM = TextKey.of("jsc.this_pc.about.operating_system", "Operating System");
    static final TextKey KERNEL = TextKey.of("jsc.this_pc.about.kernel", "Kernel");
    static final TextKey LINUX_KERNEL = TextKey.of("jsc.this_pc.about.linux_kernel", "Linux Kernel");
    static final TextKey DESKTOP = TextKey.of("jsc.this_pc.about.desktop", "Desktop");
    static final TextKey CINNAMON_VERSION = TextKey.of("jsc.this_pc.about.cinnamon_version", "Cinnamon Version");
    static final TextKey SYSTEM_DISK = TextKey.of("jsc.this_pc.about.system_disk", "System Disk");
    static final TextKey HOST_NAME = TextKey.of("jsc.this_pc.about.host_name", "Host Name");
    static final TextKey SOFTWARE_SECTION = TextKey.of("jsc.this_pc.about.software", "Software");
    static final TextKey COMPUTER_SECTION = TextKey.of("jsc.this_pc.about.computer", "Computer");
    static final TextKey DEVICE_NAME = TextKey.of("jsc.this_pc.about.device_name", "Device Name");
    static final TextKey DISK_CAPACITY = TextKey.of("jsc.this_pc.about.disk_capacity", "Disk Capacity");
    static final TextKey OS_NAME = TextKey.of("jsc.this_pc.about.os_name", "OS Name");
    static final TextKey OS_TYPE = TextKey.of("jsc.this_pc.about.os_type", "OS Type");
    static final TextKey HARD_DRIVES = TextKey.of("jsc.this_pc.about.hard_drives", "Hard Drives");
    static final TextKey GRAPHICS_CARD = TextKey.of("jsc.this_pc.about.graphics_card", "Graphics Card");
    static final TextKey ABOUT_DISK_USE = TextKey.of("jsc.this_pc.about.disk_use", "%s, %s used");
    static final TextKey ABOUT_MEMORY_VALUE = TextKey.of("jsc.this_pc.about.memory_value", "%s MB");
    static final TextKey ABOUT_GRAPHICS_VALUE = TextKey.of("jsc.this_pc.about.graphics_value", "%s MB VRAM");
    static final TextKey BITS_64 = TextKey.of("jsc.this_pc.about.bits_64", "64-bit");
    static final TextKey BITS_32 = TextKey.of("jsc.this_pc.about.bits_32", "32-bit");
    static final TextKey OS_TYPE_VALUE = TextKey.of("jsc.this_pc.about.os_type_value", "%s (%s)");
    static final TextKey OS_WITH_ARCHITECTURE = TextKey.of("jsc.this_pc.about.os_with_arch", "%s %s");

    private ThisPcTexts() {
    }

    /** What corruption did to a disk, in the words its row says it in: corrupted, bad, or both, in whole percents. */
    static Text corruption(final DiskHealth health) {
        final int corrupted = (health.damage() + 5) / 10;
        final int bad = (health.badSectors() + 5) / 10;
        if (health.badSectors() <= 0) {
            return CORRUPTED.with(Math.max(1, corrupted));
        }
        return health.corruptedItems() <= 0L ? BAD.with(Math.max(1, bad))
                : CORRUPTED_AND_BAD.with(Math.max(1, corrupted), Math.max(1, bad));
    }
}
