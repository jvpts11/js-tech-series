/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.firmware;

import dev.jstech.core.text.CountText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/**
 * What the makers' own firmwares write on the glass: Sun's prompt, Pakard's console and boot manager, IMB's two
 * consoles, and Quince's Open Firmware, Startup Manager and recovery. The words a player types at a prompt are the
 * firmware's own and are the same in every language; only what it answers is here.
 */
@TextHolder
final class HouseTexts {

    // What more than one of them says.
    static final TextKey NO_SUCH_DEVICE = TextKey.of("jsc.firmware.house.no_such_device", "%s: there is no such device");
    static final TextKey NOT_STARTABLE = TextKey.of("jsc.firmware.house.not_startable", "%s: %s");
    static final TextKey FORMAT_AGAIN = TextKey.of("jsc.firmware.house.format_again",
            "Everything on %s will be lost. Say it again to do it.");
    static final TextKey FORMATTED = TextKey.of("jsc.firmware.house.formatted", "%s is being erased.");
    static final TextKey ONLY_DISKS_FIRST = TextKey.of("jsc.firmware.house.only_disks_first",
            "This machine starts by itself from its disks alone.");
    static final TextKey NO_ARRAY = TextKey.of("jsc.firmware.house.no_array", "There is no storage controller here.");
    static final TextKey ARRAY_IS = TextKey.of("jsc.firmware.house.array_is", "The drives are set to %s, %s of them.");
    static final TextKey ARRAY_NEEDS = TextKey.of("jsc.firmware.house.array_needs", "%s needs %s drives; there are %s.");
    static final TextKey ARRAY_AGAIN = TextKey.of("jsc.firmware.house.array_again",
            "The array may lose what it holds. Say it again to do it.");
    static final TextKey ARRAY_SET = TextKey.of("jsc.firmware.house.array_set", "The drives are being set to %s.");
    static final TextKey KIND_DISK = TextKey.of("jsc.firmware.house.kind_disk", "Disk");
    static final TextKey KIND_REMOVABLE = TextKey.of("jsc.firmware.house.kind_removable", "Removable");
    static final TextKey KIND_NETWORK = TextKey.of("jsc.firmware.house.kind_network", "Network");
    static final TextKey EMPTY = TextKey.of("jsc.firmware.house.empty", "empty");
    static final TextKey NOTHING_TO_START = TextKey.of("jsc.firmware.house.nothing_to_start",
            "Nothing on this machine can be started.");
    static final TextKey VARIABLE = TextKey.of("jsc.firmware.house.variable", "Variable Name");
    static final TextKey VALUE = TextKey.of("jsc.firmware.house.value", "Value");
    static final TextKey DEFAULT_VALUE = TextKey.of("jsc.firmware.house.default_value", "Default Value");

    // Sun's OpenBoot.
    static final TextKey OB_BANNER = TextKey.of("jsc.firmware.openboot.banner", "%s (%s), Keyboard Present");
    static final TextKey OB_MEMORY = TextKey.of("jsc.firmware.openboot.memory",
            "OpenBoot %s, %s MB memory installed, Serial #%s.");
    static final TextKey OB_ETHERNET = TextKey.of("jsc.firmware.openboot.ethernet",
            "Ethernet address 8:0:20:%s, Host ID: 80%s.");
    static final TextKey OB_BOOT_DEVICE = TextKey.of("jsc.firmware.openboot.boot_device",
            "Boot device: %s  File and args: %s");
    static final TextKey OB_CANT_OPEN = TextKey.of("jsc.firmware.openboot.cant_open", "Can't open boot device");
    static final TextKey OB_UNKNOWN = TextKey.of("jsc.firmware.openboot.unknown", "%s ?");
    static final TextKey OB_UNKNOWN_OPTION = TextKey.of("jsc.firmware.openboot.unknown_option", "Unknown option: %s");
    static final TextKey OB_TARGET = TextKey.of("jsc.firmware.openboot.target", "Target %s  Unit 0   %s");
    static final TextKey OB_READ_ONLY = TextKey.of("jsc.firmware.openboot.read_only", "Removable Read Only device");
    static final TextKey OB_TESTING = TextKey.of("jsc.firmware.openboot.testing", "Initializing memory: %s MB");
    static final TextKey OB_STOP = TextKey.of("jsc.firmware.openboot.stop", "Any key stops at the ok prompt.");
    static final TextKey OB_HELP_BOOT = TextKey.of("jsc.firmware.openboot.help_boot",
            "boot [device]        start from a device, or from the first that starts");
    static final TextKey OB_HELP_PROBE = TextKey.of("jsc.firmware.openboot.help_probe",
            "probe-scsi, devalias what answers on the buses, and what each is called");
    static final TextKey OB_HELP_ENV = TextKey.of("jsc.firmware.openboot.help_env",
            "printenv, setenv     read a setting, or change one: boot-device, auto-boot?");
    static final TextKey OB_HELP_FORMAT = TextKey.of("jsc.firmware.openboot.help_format",
            "format disk1         erase a disk; it is asked for twice");
    static final TextKey OB_HELP_RAID = TextKey.of("jsc.firmware.openboot.help_raid",
            "raid [mode]          the storage controller's array: none, raid0, raid1, raid5...");
    static final TextKey OB_HELP_RESET = TextKey.of("jsc.firmware.openboot.help_reset",
            "reset-all, power-off start over, or switch the machine off");

    // Pakard's boot console.
    static final TextKey BCH_VERSION = TextKey.of("jsc.firmware.bch.version",
            "Firmware Version  %s   Duplex Console IO Dependent Code (IODC) revision 1");
    static final TextKey BCH_RIGHTS = TextKey.of("jsc.firmware.bch.rights",
            "(c) Copyright 1995-2002, Pakard Company, All rights reserved");
    static final TextKey BCH_CABINET = TextKey.of("jsc.firmware.bch.cabinet", "Cabinet/");
    static final TextKey BCH_PROCESSORS = TextKey.of("jsc.firmware.bch.processors", "Processors");
    static final TextKey BCH_MEMORY = TextKey.of("jsc.firmware.bch.memory", "Memory");
    static final TextKey BCH_CHASSIS = TextKey.of("jsc.firmware.bch.chassis", "I/O chassis");
    static final TextKey BCH_STATE = TextKey.of("jsc.firmware.bch.state", "State");
    static final TextKey BCH_CELL = TextKey.of("jsc.firmware.bch.cell", "cell %s");
    static final TextKey BCH_OF = TextKey.of("jsc.firmware.bch.of", "%s of %s");
    static final TextKey BCH_CORE = TextKey.of("jsc.firmware.bch.core", "active, core");
    static final TextKey BCH_STANDBY = TextKey.of("jsc.firmware.bch.standby", "active, standby");
    static final TextKey BCH_CELL_EMPTY = TextKey.of("jsc.firmware.bch.cell_empty", "empty");
    static final TextKey BCH_BAY = TextKey.of("jsc.firmware.bch.bay", "cab 0 bay 1");
    static final TextKey BCH_MAIN = TextKey.of("jsc.firmware.bch.main", "Main Menu");
    static final TextKey BCH_CONFIGURATION = TextKey.of("jsc.firmware.bch.configuration", "Configuration Menu");
    static final TextKey BCH_INFORMATION = TextKey.of("jsc.firmware.bch.information", "Information Menu");
    static final TextKey BCH_SERVICE = TextKey.of("jsc.firmware.bch.service", "Service Menu");
    static final TextKey BCH_COMMAND = TextKey.of("jsc.firmware.bch.command", "Command");
    static final TextKey BCH_DESCRIPTION = TextKey.of("jsc.firmware.bch.description", "Description");
    static final TextKey BCH_ENTER = TextKey.of("jsc.firmware.bch.enter", "%s: Enter command or menu > ");
    static final TextKey BCH_BOOT = TextKey.of("jsc.firmware.bch.boot", "Boot from specified path");
    static final TextKey BCH_PATH = TextKey.of("jsc.firmware.bch.path", "Display or modify a path");
    static final TextKey BCH_SEARCH = TextKey.of("jsc.firmware.bch.search", "Search for boot devices");
    static final TextKey BCH_MENU_CONFIGURATION = TextKey.of("jsc.firmware.bch.menu_configuration",
            "Whether it starts by itself");
    static final TextKey BCH_MENU_INFORMATION = TextKey.of("jsc.firmware.bch.menu_information",
            "Cells, memory, firmware");
    static final TextKey BCH_MENU_SERVICE = TextKey.of("jsc.firmware.bch.menu_service", "Erase a disk");
    static final TextKey BCH_HELP = TextKey.of("jsc.firmware.bch.help", "Say what a command is for");
    static final TextKey BCH_REBOOT = TextKey.of("jsc.firmware.bch.reboot", "Restart the partition");
    static final TextKey BCH_OFF = TextKey.of("jsc.firmware.bch.off", "Switch the cabinet off");
    static final TextKey BCH_AUTO = TextKey.of("jsc.firmware.bch.auto", "Display or set the automatic boot");
    static final TextKey BCH_TIME = TextKey.of("jsc.firmware.bch.time", "Read the clock");
    static final TextKey BCH_BACK = TextKey.of("jsc.firmware.bch.back", "Return to the Main Menu");
    static final TextKey BCH_CELLS = TextKey.of("jsc.firmware.bch.cells", "What each cell holds");
    static final TextKey BCH_CPUS = TextKey.of("jsc.firmware.bch.cpus", "The processors by name");
    static final TextKey BCH_FANS = TextKey.of("jsc.firmware.bch.fans", "Fans and temperature");
    static final TextKey BCH_FORMAT = TextKey.of("jsc.firmware.bch.format", "Erase the disk at a path");
    static final TextKey BCH_PATH_NUMBER = TextKey.of("jsc.firmware.bch.path_number", "Path#  Device Path (dec)");
    static final TextKey BCH_DEVICE_TYPE = TextKey.of("jsc.firmware.bch.device_type", "Device Type");
    static final TextKey BCH_RANDOM = TextKey.of("jsc.firmware.bch.random", "Random access media");
    static final TextKey BCH_LAN = TextKey.of("jsc.firmware.bch.lan", "LAN Module");
    static final TextKey BCH_PRIMARY = TextKey.of("jsc.firmware.bch.primary", "Primary Boot Path:  %s");
    static final TextKey BCH_AUTO_IS = TextKey.of("jsc.firmware.bch.auto_is", "Auto boot:  %s");
    static final TextKey BCH_CLOCK = TextKey.of("jsc.firmware.bch.clock", "Day %s, %s");
    static final TextKey BCH_FANS_ARE = TextKey.of("jsc.firmware.bch.fans_are", "%s of %s fans turning, %s C");
    static final TextKey BCH_CPUS_ARE = TextKey.of("jsc.firmware.bch.cpus_are", "%s, %s MHz, %s cores in all");
    static final TextKey BCH_CELL_IS = TextKey.of("jsc.firmware.bch.cell_is",
            "Cell %s: %s of %s processors, %s in %s modules");
    static final TextKey BCH_UNKNOWN = TextKey.of("jsc.firmware.bch.unknown", "ERROR: Unknown command %s");
    static final TextKey BCH_HELP_HOW = TextKey.of("jsc.firmware.bch.help_how",
            "Type the capital letters of a command of this menu, or all of it. HElp <command> says what it does.");
    static final TextKey BCH_HELP_ONE = TextKey.of("jsc.firmware.bch.help_one", "%s: %s");
    static final TextKey BCH_NOT_BOOTABLE = TextKey.of("jsc.firmware.bch.not_bootable",
            "ERROR: No bootable device was found.");
    static final TextKey BCH_BOOTING = TextKey.of("jsc.firmware.bch.booting", "Booting from %s ...");
    static final TextKey BCH_TESTING = TextKey.of("jsc.firmware.bch.testing", "Testing the cells ... %s %%");
    static final CountText BCH_DISCONTINUE = new CountText(
            TextKey.of("jsc.firmware.bch.discontinue.one", "To discontinue, press any key within %s second."),
            TextKey.of("jsc.firmware.bch.discontinue", "To discontinue, press any key within %s seconds."));

    // Pakard's EFI Boot Manager.
    static final TextKey EFI_MAKER = TextKey.of("jsc.firmware.efi.maker", "pakard server  %s");
    static final TextKey EFI_MANAGER = TextKey.of("jsc.firmware.efi.manager", "EFI Boot Manager ver 1.10");
    static final TextKey EFI_OVERVIEW = TextKey.of("jsc.firmware.efi.overview", "System Overview");
    static final TextKey EFI_BOOT_MENU = TextKey.of("jsc.firmware.efi.boot_menu", "Boot Menu");
    static final TextKey EFI_ORDER = TextKey.of("jsc.firmware.efi.order", "Boot Configuration");
    static final TextKey EFI_STORAGE = TextKey.of("jsc.firmware.efi.storage", "Storage Configuration");
    static final TextKey EFI_RESTART = TextKey.of("jsc.firmware.efi.restart", "Restart");
    static final TextKey EFI_OFF = TextKey.of("jsc.firmware.efi.off", "Switch off");
    static final TextKey EFI_MODEL = TextKey.of("jsc.firmware.efi.model", "Model");
    static final TextKey EFI_BOARD = TextKey.of("jsc.firmware.efi.board", "Board");
    static final TextKey EFI_SERIAL = TextKey.of("jsc.firmware.efi.serial", "Serial");
    static final TextKey EFI_FIRMWARE = TextKey.of("jsc.firmware.efi.firmware", "Firmware");
    static final TextKey EFI_PROCESSOR = TextKey.of("jsc.firmware.efi.processor", "CPU");
    static final TextKey EFI_CLOCK = TextKey.of("jsc.firmware.efi.clock", "Clock");
    static final TextKey EFI_MEMORY = TextKey.of("jsc.firmware.efi.memory", "Memory");
    static final TextKey EFI_FANS = TextKey.of("jsc.firmware.efi.fans", "Fans");
    static final TextKey EFI_CONSOLE = TextKey.of("jsc.firmware.efi.console", "Console");
    static final TextKey EFI_VIDEO = TextKey.of("jsc.firmware.efi.video", "video");
    static final TextKey EFI_MODULES = TextKey.of("jsc.firmware.efi.modules", "%s MB, %s DIMMs");
    static final TextKey EFI_TURNING = TextKey.of("jsc.firmware.efi.turning", "%s of %s, %s C");
    static final TextKey EFI_PATH = TextKey.of("jsc.firmware.efi.path", "Path");
    static final TextKey EFI_HOLDS = TextKey.of("jsc.firmware.efi.holds", "Holds");
    static final TextKey EFI_DEVICE = TextKey.of("jsc.firmware.efi.device", "Device");
    static final TextKey EFI_COUNTS = TextKey.of("jsc.firmware.efi.counts", "It starts by itself in ");
    static final CountText EFI_SECONDS = new CountText(TextKey.of("jsc.firmware.efi.seconds.one", "%s second"),
            TextKey.of("jsc.firmware.efi.seconds", "%s seconds"));
    static final TextKey EFI_WAITS = TextKey.of("jsc.firmware.efi.waits", "It waits for you.");
    static final TextKey EFI_BOOTING = TextKey.of("jsc.firmware.efi.booting", "Booting %s");
    static final TextKey EFI_CHOOSE = TextKey.of("jsc.firmware.efi.choose", "choose");
    static final TextKey EFI_START = TextKey.of("jsc.firmware.efi.start", "start");
    static final TextKey EFI_TO_ORDER = TextKey.of("jsc.firmware.efi.to_order", "order");
    static final TextKey EFI_TO_STORAGE = TextKey.of("jsc.firmware.efi.to_storage", "storage");
    static final TextKey EFI_ERASE = TextKey.of("jsc.firmware.efi.erase", "erase");
    static final TextKey EFI_BACK = TextKey.of("jsc.firmware.efi.back", "back");
    static final TextKey EFI_STOPS = TextKey.of("jsc.firmware.efi.stops", "waits");
    static final TextKey EFI_KEY_ARROWS = TextKey.of("jsc.firmware.efi.key_arrows", "Up, Down");
    static final TextKey EFI_KEY_ENTER = TextKey.of("jsc.firmware.efi.key_enter", "Enter");
    static final TextKey EFI_KEY_ANY = TextKey.of("jsc.firmware.efi.key_any", "Any key");
    static final TextKey EFI_KEY_BACK = TextKey.of("jsc.firmware.efi.key_back", "Backspace");
    static final TextKey EFI_BY_ITSELF = TextKey.of("jsc.firmware.efi.by_itself", "Starts by itself: %s");
    static final TextKey EFI_YES = TextKey.of("jsc.firmware.efi.yes", "yes");
    static final TextKey EFI_NO = TextKey.of("jsc.firmware.efi.no", "no");
    static final TextKey EFI_AUTO_ABOUT = TextKey.of("jsc.firmware.efi.auto_about",
            "Enter changes it. Set to no, the machine stops here every time it is switched on.");
    static final TextKey EFI_FIRST_ABOUT = TextKey.of("jsc.firmware.efi.first_about",
            "Enter puts it first: it is what the machine starts by itself.");
    static final TextKey EFI_ARRAY_ABOUT = TextKey.of("jsc.firmware.efi.array_about",
            "Enter sets the drives to it. An array set to something else may lose what it holds.");
    static final TextKey EFI_RESTART_ABOUT = TextKey.of("jsc.firmware.efi.restart_about",
            "Tests the machine again, from the beginning.");
    static final TextKey EFI_OFF_ABOUT = TextKey.of("jsc.firmware.efi.off_about", "Cuts the power.");

    // IMB's operator console.
    static final TextKey OC_TITLE = TextKey.of("jsc.firmware.operator.title", "OPERATOR CONSOLE");
    static final TextKey OC_DAY = TextKey.of("jsc.firmware.operator.day", "DAY %s");
    static final TextKey OC_PROCESSOR = TextKey.of("jsc.firmware.operator.processor", "PROCESSOR");
    static final TextKey OC_STORAGE = TextKey.of("jsc.firmware.operator.storage", "STORAGE");
    static final TextKey OC_CHANNELS = TextKey.of("jsc.firmware.operator.channels", "CHANNELS");
    static final TextKey OC_POWER = TextKey.of("jsc.firmware.operator.power", "POWER");
    static final TextKey OC_STOPPED = TextKey.of("jsc.firmware.operator.stopped", "STOPPED");
    static final TextKey OC_TESTING = TextKey.of("jsc.firmware.operator.testing", "TESTING");
    static final TextKey OC_CLEARED = TextKey.of("jsc.firmware.operator.cleared", "CLEARED");
    static final TextKey OC_CLEARING = TextKey.of("jsc.firmware.operator.clearing", "CLEARING");
    static final TextKey OC_ON_LINE = TextKey.of("jsc.firmware.operator.on_line", "%s ON LINE");
    static final TextKey OC_COMPLETE = TextKey.of("jsc.firmware.operator.complete", "COMPLETE");
    static final TextKey OC_WATTS = TextKey.of("jsc.firmware.operator.watts", "%s W");
    static final TextKey OC_LOAD = TextKey.of("jsc.firmware.operator.load", "LOAD");
    static final TextKey OC_ADDRESS = TextKey.of("jsc.firmware.operator.address", "LOAD UNIT ADDRESS");
    static final TextKey OC_ADDRESS_ABOUT = TextKey.of("jsc.firmware.operator.address_about",
            "THE DISK OR THE DRIVE TO START FROM");
    static final TextKey OC_TYPE = TextKey.of("jsc.firmware.operator.type", "LOAD TYPE");
    static final TextKey OC_TYPE_ABOUT = TextKey.of("jsc.firmware.operator.type_about",
            "NORMAL, OR CLEAR TO TEST IT ALL FIRST");
    static final TextKey OC_NORMAL = TextKey.of("jsc.firmware.operator.normal", "NORMAL");
    static final TextKey OC_CLEAR = TextKey.of("jsc.firmware.operator.clear", "CLEAR");
    static final TextKey OC_PARAMETER = TextKey.of("jsc.firmware.operator.parameter", "LOAD PARAMETER");
    static final TextKey OC_PARAMETER_ABOUT = TextKey.of("jsc.firmware.operator.parameter_about",
            "WHICH SYSTEM OF THE DISK, BY NUMBER");
    static final TextKey OC_AUTOMATIC = TextKey.of("jsc.firmware.operator.automatic", "AUTOMATIC LOAD");
    static final TextKey OC_AUTOMATIC_ABOUT = TextKey.of("jsc.firmware.operator.automatic_about",
            "WHETHER IT LOADS BY ITSELF WHEN SWITCHED ON");
    static final TextKey OC_YES = TextKey.of("jsc.firmware.operator.yes", "YES");
    static final TextKey OC_NO = TextKey.of("jsc.firmware.operator.no", "NO");
    static final TextKey OC_DEVICES = TextKey.of("jsc.firmware.operator.devices", "DEVICES THAT ANSWERED");
    static final TextKey OC_MORE = TextKey.of("jsc.firmware.operator.more", "%s MORE");
    static final TextKey OC_DISK = TextKey.of("jsc.firmware.operator.disk", "DISK");
    static final TextKey OC_DRIVE = TextKey.of("jsc.firmware.operator.drive", "DRIVE");
    static final TextKey OC_LINE = TextKey.of("jsc.firmware.operator.line", "LINE");
    static final TextKey OC_HELP = TextKey.of("jsc.firmware.operator.help", "HELP");
    static final TextKey OC_EXIT = TextKey.of("jsc.firmware.operator.exit", "EXIT");
    static final TextKey OC_KEEP = TextKey.of("jsc.firmware.operator.keep", "KEEP");
    static final TextKey OC_RESTART = TextKey.of("jsc.firmware.operator.restart", "RESTART");
    static final TextKey OC_ERASE = TextKey.of("jsc.firmware.operator.erase", "ERASE");
    static final TextKey OC_CANCEL = TextKey.of("jsc.firmware.operator.cancel", "CANCEL");
    static final TextKey OC_ENTER = TextKey.of("jsc.firmware.operator.enter", "ENTER THE ADDRESS AND PRESS PF5");
    static final TextKey OC_ABOUT = TextKey.of("jsc.firmware.operator.about",
            "ARROWS PICK A DEVICE, TAB CHANGES FIELD, PF5 LOADS, PF6 KEEPS THE ADDRESS");
    static final TextKey OC_NO_DEVICE = TextKey.of("jsc.firmware.operator.no_device", "NOTHING ANSWERS AT %s");
    static final TextKey OC_NOT_LOADABLE = TextKey.of("jsc.firmware.operator.not_loadable", "%s CANNOT BE LOADED: %s");
    static final TextKey OC_KEPT = TextKey.of("jsc.firmware.operator.kept", "KEPT: %s IS WHAT IT LOADS BY ITSELF");
    static final TextKey OC_KEPT_ONLY_DISK = TextKey.of("jsc.firmware.operator.kept_only_disk",
            "ONLY A DISK CAN BE LOADED BY ITSELF");
    static final TextKey OC_ERASE_AGAIN = TextKey.of("jsc.firmware.operator.erase_again",
            "ALL THAT %s HOLDS WILL BE LOST: PF10 AGAIN TO ERASE IT");
    static final TextKey OC_ERASED = TextKey.of("jsc.firmware.operator.erased", "%s IS BEING ERASED");
    static final TextKey OC_FAILED = TextKey.of("jsc.firmware.operator.failed", "THE LOAD FAILED: NOTHING TO START");
    static final TextKey OC_FAILED_FOR = TextKey.of("jsc.firmware.operator.failed_for", "THE LOAD FAILED: %s");
    static final TextKey OC_LOADS_IN = TextKey.of("jsc.firmware.operator.loads_in",
            "IT LOADS FROM %s IN %s SECONDS, ANY KEY STOPS IT HERE");

    // IMB's Hardware Management Console.
    static final TextKey HMC_TITLE = TextKey.of("jsc.firmware.hmc.title", "Hardware Management Console");
    static final TextKey HMC_SERIAL = TextKey.of("jsc.firmware.hmc.serial", "%s, serial %s");
    static final TextKey HMC_SYSTEMS = TextKey.of("jsc.firmware.hmc.systems", "Systems");
    static final TextKey HMC_TASKS = TextKey.of("jsc.firmware.hmc.tasks", "Tasks");
    static final TextKey HMC_LOAD = TextKey.of("jsc.firmware.hmc.load", "Load");
    static final TextKey HMC_DISKS = TextKey.of("jsc.firmware.hmc.disks", "Disks");
    static final TextKey HMC_MESSAGES = TextKey.of("jsc.firmware.hmc.messages", "Messages");
    static final CountText HMC_ABOUT = new CountText(
            TextKey.of("jsc.firmware.hmc.about.one", "%s, %s processor, %s, %s C"),
            TextKey.of("jsc.firmware.hmc.about", "%s, %s processors, %s, %s C"));
    static final TextKey HMC_NOT_OPERATING = TextKey.of("jsc.firmware.hmc.not_operating", "Not operating");
    static final TextKey HMC_ACTIVATING = TextKey.of("jsc.firmware.hmc.activating", "Activating");
    static final TextKey HMC_PARTITION = TextKey.of("jsc.firmware.hmc.partition", "Partition");
    static final TextKey HMC_STATUS = TextKey.of("jsc.firmware.hmc.status", "Status");
    static final TextKey HMC_SYSTEM = TextKey.of("jsc.firmware.hmc.system", "System");
    static final TextKey HMC_PROCESSORS = TextKey.of("jsc.firmware.hmc.processors", "Processors");
    static final TextKey HMC_MEMORY = TextKey.of("jsc.firmware.hmc.memory", "Memory");
    static final TextKey HMC_USES = TextKey.of("jsc.firmware.hmc.uses", "Uses");
    static final TextKey HMC_NOTHING_LOADED = TextKey.of("jsc.firmware.hmc.nothing_loaded", "nothing loaded");
    static final TextKey HMC_ACTIVATE = TextKey.of("jsc.firmware.hmc.activate", "Activate");
    static final TextKey HMC_STOP = TextKey.of("jsc.firmware.hmc.stop", "Stop");
    static final TextKey HMC_RESET = TextKey.of("jsc.firmware.hmc.reset", "Reset");
    static final TextKey HMC_LOAD_PARTITION = TextKey.of("jsc.firmware.hmc.load_partition", "Load %s");
    static final TextKey HMC_LOAD_FROM = TextKey.of("jsc.firmware.hmc.load_from", "Load from");
    static final TextKey HMC_LOAD_TYPE = TextKey.of("jsc.firmware.hmc.load_type", "Load type");
    static final TextKey HMC_FIRST = TextKey.of("jsc.firmware.hmc.first", "By itself");
    static final TextKey HMC_NORMAL = TextKey.of("jsc.firmware.hmc.normal", "Normal");
    static final TextKey HMC_CLEAR = TextKey.of("jsc.firmware.hmc.clear", "Clear, through the self-test");
    static final TextKey HMC_CLEAR_MEMORY = TextKey.of("jsc.firmware.hmc.clear_memory", "Clear the memory first");
    static final TextKey HMC_BY_ITSELF = TextKey.of("jsc.firmware.hmc.by_itself", "Load by itself when switched on");
    static final TextKey HMC_KEEP_FIRST = TextKey.of("jsc.firmware.hmc.keep_first", "Always load from it");
    static final TextKey HMC_ERASE = TextKey.of("jsc.firmware.hmc.erase", "Erase");
    static final TextKey HMC_ERASE_SURE = TextKey.of("jsc.firmware.hmc.erase_sure", "Sure?");
    static final TextKey HMC_FIRST_IS = TextKey.of("jsc.firmware.hmc.first_is", "loads by itself");
    static final TextKey HMC_HARDWARE = TextKey.of("jsc.firmware.hmc.hardware", "Hardware messages");
    static final TextKey HMC_NO_MESSAGES = TextKey.of("jsc.firmware.hmc.no_messages", "Nothing to report");
    static final TextKey HMC_NO_DISK = TextKey.of("jsc.firmware.hmc.no_disk", "Bay D%s has no disk");
    static final TextKey HMC_NO_DISKS = TextKey.of("jsc.firmware.hmc.no_disks", "%s bays have no disk");
    static final TextKey HMC_SUPPLY_WORN = TextKey.of("jsc.firmware.hmc.supply_worn", "The supply is worn");
    static final TextKey HMC_TRIPPED = TextKey.of("jsc.firmware.hmc.tripped", "It switched off for heat");
    static final TextKey HMC_TRIPPED_AT = TextKey.of("jsc.firmware.hmc.tripped_at", "at %s C");
    static final TextKey HMC_LOAD_FAILED = TextKey.of("jsc.firmware.hmc.load_failed", "The last load failed");
    static final TextKey HMC_SEE_BAYS = TextKey.of("jsc.firmware.hmc.see_bays", "cabinet and modules");
    static final TextKey HMC_POWER = TextKey.of("jsc.firmware.hmc.power", "Power");
    static final TextKey HMC_POWER_IS = TextKey.of("jsc.firmware.hmc.power_is", "%s of %s kW");
    static final TextKey HMC_TEMPERATURE = TextKey.of("jsc.firmware.hmc.temperature", "Temperature");
    static final TextKey HMC_CELSIUS = TextKey.of("jsc.firmware.hmc.celsius", "%s C");
    static final TextKey HMC_FANS = TextKey.of("jsc.firmware.hmc.fans", "Fans");
    static final TextKey HMC_FANS_ARE = TextKey.of("jsc.firmware.hmc.fans_are", "%s of %s");
    static final TextKey HMC_FIRMWARE = TextKey.of("jsc.firmware.hmc.firmware", "Firmware");
    static final CountText HMC_COUNTS = new CountText(
            TextKey.of("jsc.firmware.hmc.counts.one", "It loads by itself in %s second. Any key stops it here."),
            TextKey.of("jsc.firmware.hmc.counts", "It loads by itself in %s seconds. Any key stops it here."));

    // Quince's Open Firmware.
    static final TextKey OF_BANNER = TextKey.of("jsc.firmware.open_firmware.banner",
            "Quince %s 4.6.0f1 BootROM built on 09/12/2002 at 14:25:12");
    static final TextKey OF_COPYRIGHT = TextKey.of("jsc.firmware.open_firmware.copyright",
            "Copyright 1994-2002 Quince Computer, Inc.");
    static final TextKey OF_RIGHTS = TextKey.of("jsc.firmware.open_firmware.rights", "All Rights Reserved");
    static final TextKey OF_WELCOME = TextKey.of("jsc.firmware.open_firmware.welcome",
            "Welcome to Open Firmware, the system time and date is: day %s %s");
    static final TextKey OF_TO_BOOT = TextKey.of("jsc.firmware.open_firmware.to_boot",
            "To continue booting, type \"%s\" and press return.");
    static final TextKey OF_TO_SHUT_DOWN = TextKey.of("jsc.firmware.open_firmware.to_shut_down",
            "To shut down, type \"%s\" and press return.");
    static final TextKey OF_OTHERS = TextKey.of("jsc.firmware.open_firmware.others",
            "Also: printenv, setenv, devalias, dir, boot, format, set-defaults, reset-all.");
    static final TextKey OF_PARTITION = TextKey.of("jsc.firmware.open_firmware.partition",
            "-------------- Partition: common -------- Signature: 0x70 ---------------");
    static final TextKey OF_SIZE = TextKey.of("jsc.firmware.open_firmware.size", "Size/");
    static final TextKey OF_BYTES = TextKey.of("jsc.firmware.open_firmware.bytes", "bytes");
    static final TextKey OF_CHANGED = TextKey.of("jsc.firmware.open_firmware.changed", "changed");
    static final TextKey OF_FILE = TextKey.of("jsc.firmware.open_firmware.file", "File/Dir");
    static final TextKey OF_NAME = TextKey.of("jsc.firmware.open_firmware.name", "Name");
    static final TextKey OF_NOTHING_THERE = TextKey.of("jsc.firmware.open_firmware.nothing_there", "Nothing there.");
    static final TextKey OF_CANT_OPEN = TextKey.of("jsc.firmware.open_firmware.cant_open", "can't OPEN: %s");
    static final TextKey OF_CANT_LOAD = TextKey.of("jsc.firmware.open_firmware.cant_load",
            "load-size=0 can't open what the machine starts from");
    static final TextKey OF_UNKNOWN = TextKey.of("jsc.firmware.open_firmware.unknown", "%s, unknown word");
    static final TextKey OF_DAY = TextKey.of("jsc.firmware.open_firmware.day", "day %s %s");

    // Quince's Startup Manager and the Quince chip's recovery.
    static final TextKey SM_DISC = TextKey.of("jsc.firmware.startup_manager.disc", "disc");
    static final TextKey SM_NETWORK = TextKey.of("jsc.firmware.startup_manager.network", "Network");
    static final TextKey SM_ALWAYS = TextKey.of("jsc.firmware.startup_manager.always",
            "Hold Control and press the arrow to always start from it");
    static final TextKey SM_NOTHING = TextKey.of("jsc.firmware.startup_manager.nothing",
            "There is nothing to start from. Put a disc in, or a disk.");
    static final TextKey CHIP_SECURITY = TextKey.of("jsc.firmware.chip.security", "Startup Security Utility");
    static final TextKey CHIP_DISK = TextKey.of("jsc.firmware.chip.disk", "Startup Disk");
    static final TextKey CHIP_RECOVERY = TextKey.of("jsc.firmware.chip.recovery", "Recovery");
    static final TextKey CHIP_NO_DISK = TextKey.of("jsc.firmware.chip.no_disk", "No startup disk");
    static final TextKey CHIP_HOLDS = TextKey.of("jsc.firmware.chip.holds", "%s, %s");
    static final TextKey CHIP_FULL = TextKey.of("jsc.firmware.chip.full", "Full Security");
    static final TextKey CHIP_FULL_1 = TextKey.of("jsc.firmware.chip.full_1", "Only starts what Quince made,");
    static final TextKey CHIP_FULL_2 = TextKey.of("jsc.firmware.chip.full_2", "and only the newest there is.");
    static final TextKey CHIP_REDUCED = TextKey.of("jsc.firmware.chip.reduced", "Reduced Security");
    static final TextKey CHIP_REDUCED_1 = TextKey.of("jsc.firmware.chip.reduced_1",
            "Also starts the older systems that Quince made,");
    static final TextKey CHIP_REDUCED_2 = TextKey.of("jsc.firmware.chip.reduced_2", "whatever their age.");
    static final TextKey CHIP_NONE = TextKey.of("jsc.firmware.chip.none", "No Security");
    static final TextKey CHIP_NONE_1 = TextKey.of("jsc.firmware.chip.none_1",
            "Starts anything: Linux, and what you write yourself.");
    static final TextKey CHIP_NONE_2 = TextKey.of("jsc.firmware.chip.none_2",
            "Whoever touches the machine can start their own.");
    static final TextKey CHIP_ABOUT = TextKey.of("jsc.firmware.chip.about",
            "This is the setup of a Quince with its own chip.");
    static final TextKey CHIP_DISK_ABOUT = TextKey.of("jsc.firmware.chip.disk_about",
            "The machine starts from the one picked.");
    static final TextKey CHIP_AUTO = TextKey.of("jsc.firmware.chip.auto", "Start by itself when switched on");
    static final TextKey CHIP_CANCEL = TextKey.of("jsc.firmware.chip.cancel", "Cancel");
    static final TextKey CHIP_OK = TextKey.of("jsc.firmware.chip.ok", "OK");
    static final TextKey CHIP_RESTART = TextKey.of("jsc.firmware.chip.restart", "Restart");

    private HouseTexts() {
    }
}
