/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.firmware;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/**
 * What the firmware setups write on the glass, in every age's face: the menus' lines, the pages' and the keys along
 * the foot. A name two faces share is one sentence here, and the oldest face writes it in capitals itself.
 */
@TextHolder
final class SetupTexts {

    // The home menus.
    static final TextKey SETUP_UTILITY = TextKey.of("jsc.firmware.setup.setup_utility", "CMOS Setup Utility");
    static final TextKey STANDARD_SETUP = TextKey.of("jsc.firmware.setup.standard_setup", "Standard CMOS Setup");
    static final TextKey BOOT_SEQUENCE = TextKey.of("jsc.firmware.setup.boot_sequence", "Boot Sequence");
    static final TextKey FREQUENCY_SETUP = TextKey.of("jsc.firmware.setup.frequency_setup", "Frequency Setup");
    static final TextKey STORAGE_SETUP = TextKey.of("jsc.firmware.setup.storage_setup", "Storage Controller");
    static final TextKey HARDWARE_MONITOR = TextKey.of("jsc.firmware.setup.hardware_monitor", "Hardware Monitor");
    static final TextKey LOAD_DEFAULTS = TextKey.of("jsc.firmware.setup.load_defaults", "Load Setup Defaults");
    static final TextKey INSTALL = TextKey.of("jsc.firmware.setup.install", "Install a System");
    static final TextKey INSTALL_SHORT = TextKey.of("jsc.firmware.setup.install_short", "Install");
    static final TextKey FORMAT = TextKey.of("jsc.firmware.setup.format", "Format a Disk");
    static final TextKey FORMAT_SHORT = TextKey.of("jsc.firmware.setup.format_short", "Format");
    static final TextKey SAVE_EXIT = TextKey.of("jsc.firmware.setup.save_exit", "Save & Exit Setup");
    static final TextKey SAVE_EXIT_SHORT = TextKey.of("jsc.firmware.setup.save_exit_short", "Save & Exit");
    static final TextKey EXIT_UNSAVED = TextKey.of("jsc.firmware.setup.exit_unsaved", "Exit Without Saving");
    static final TextKey STANDARD_FEATURES = TextKey.of("jsc.firmware.setup.standard_features",
            "Standard CMOS Features");
    static final TextKey BOOT_DEVICES = TextKey.of("jsc.firmware.setup.boot_devices", "Boot Devices");
    static final TextKey INTEGRATED_STORAGE = TextKey.of("jsc.firmware.setup.integrated_storage",
            "Integrated Storage (RAID)");
    static final TextKey CARDS = TextKey.of("jsc.firmware.setup.cards", "PnP / Cards");
    static final TextKey PC_HEALTH = TextKey.of("jsc.firmware.setup.pc_health", "PC Health Status");
    static final TextKey FREQUENCY_CONTROL = TextKey.of("jsc.firmware.setup.frequency_control",
            "Frequency / Voltage Control");
    static final TextKey OPTIMIZED_DEFAULTS = TextKey.of("jsc.firmware.setup.optimized_defaults",
            "Load Optimized Defaults");
    static final TextKey NETWORK_BOOT = TextKey.of("jsc.firmware.setup.network_boot", "Boot From the Network");

    // What each line of a menu is for, and the help beside a page.
    static final TextKey BOOT_ABOUT = TextKey.of("jsc.firmware.setup.boot_about",
            "Which disk or drive starts first, and starting one now ...");
    static final TextKey TUNING_ABOUT = TextKey.of("jsc.firmware.setup.tuning_about",
            "The processor's clock and voltage ...");
    static final TextKey STORAGE_ABOUT = TextKey.of("jsc.firmware.setup.storage_about",
            "The array the storage controller makes of its drives. Up and Down choose a mode, Enter applies it.");
    static final TextKey SYSTEM_ABOUT = TextKey.of("jsc.firmware.setup.system_about",
            "The hardware this firmware found when the machine was switched on.");
    static final TextKey CARDS_ABOUT = TextKey.of("jsc.firmware.setup.cards_about",
            "The cards in the machine and what is plugged into them.");
    static final TextKey HEALTH_ABOUT = TextKey.of("jsc.firmware.setup.health_about",
            "How warm the machine is, its fans and its power supply.");
    static final TextKey DEFAULTS_ABOUT = TextKey.of("jsc.firmware.setup.defaults_about",
            "Puts the pages back to the board's own settings; nothing is kept until you save ...");
    static final TextKey INSTALL_ABOUT = TextKey.of("jsc.firmware.setup.install_about",
            "Installs a system from an installer in one of the drives ...");
    static final TextKey FORMAT_ABOUT = TextKey.of("jsc.firmware.setup.format_about",
            "Erases a disk: its system, its files and what it stores ...");
    static final TextKey NETWORK_ABOUT = TextKey.of("jsc.firmware.setup.network_about",
            "Asks the network's Mirror for the systems it serves, and starts the installer of the one you choose.");
    static final TextKey SAVE_ABOUT = TextKey.of("jsc.firmware.setup.save_about",
            "Keeps what you changed and leaves. New settings of the processor start the machine over.");
    static final TextKey LEAVE_ABOUT = TextKey.of("jsc.firmware.setup.leave_about", "Leaves the setup as it was ...");
    static final TextKey BOOT_HELP = TextKey.of("jsc.firmware.setup.boot_help",
            "Enter starts the one chosen now. + puts a disk first in the order, which is kept. F formats a "
                    + "disk, asked twice.");
    static final TextKey TUNING_HELP = TextKey.of("jsc.firmware.setup.tuning_help",
            "Past what the processor holds, the system crashes. If it cannot start, the board goes back to "
                    + "its own clock.");
    static final TextKey BUS_HELP = TextKey.of("jsc.firmware.setup.bus_help",
            "Min = %s Standard = %s Max = %s. The faster the bus, the faster the CPU.");
    static final TextKey RATIO_HELP = TextKey.of("jsc.firmware.setup.ratio_help",
            "The clock is 100 MHz times this ratio. This processor is unlocked. The system crashes past what "
                    + "it holds; if it does not start, the board loads its own settings.");
    static final TextKey BASE_CLOCK_HELP = TextKey.of("jsc.firmware.setup.base_clock_help",
            "This processor is locked, so only the base clock can be pushed, and not far. The system crashes "
                    + "past what it holds.");
    static final TextKey RAID_HELP = TextKey.of("jsc.firmware.setup.raid_help",
            "The mode in force has a star. Enter applies the chosen one; the drives keep what they hold.");
    static final TextKey FIXED = TextKey.of("jsc.firmware.setup.fixed",
            "This machine's maker set its processor for good.");
    static final TextKey ITEM_HELP = TextKey.of("jsc.firmware.setup.item_help", "Item Help");
    static final TextKey MENU_LEVEL = TextKey.of("jsc.firmware.setup.menu_level", "Menu Level   >");

    // The boot devices.
    static final TextKey DEVICE = TextKey.of("jsc.firmware.setup.device", "Device");
    static final TextKey WHAT_IS_ON_IT = TextKey.of("jsc.firmware.setup.what_is_on_it", "What Is On It");
    static final TextKey SIZE = TextKey.of("jsc.firmware.setup.size", "Size");
    static final TextKey INSTALL_GOES_TO = TextKey.of("jsc.firmware.setup.install_goes_to", "Install goes to");
    static final TextKey INSTALL_ONTO = TextKey.of("jsc.firmware.setup.install_onto", "Install onto");
    static final TextKey FIRST = TextKey.of("jsc.firmware.setup.first", "1st");
    static final TextKey SECOND = TextKey.of("jsc.firmware.setup.second", "2nd");
    static final TextKey THIRD = TextKey.of("jsc.firmware.setup.third", "3rd");
    static final TextKey NTH = TextKey.of("jsc.firmware.setup.nth", "%sth");
    static final TextKey DEVICE_NUMBER = TextKey.of("jsc.firmware.setup.device_number", "%s Boot Device");
    static final TextKey NOT_STARTED = TextKey.of("jsc.firmware.setup.not_started", "Not in the order");
    static final TextKey BOOT_PRIORITY = TextKey.of("jsc.firmware.setup.boot_priority", "Boot Priority");
    static final TextKey BOOT_PRIORITY_LONG = TextKey.of("jsc.firmware.setup.boot_priority_long",
            "Boot Device Priority");
    static final TextKey DRAG_HINT = TextKey.of("jsc.firmware.setup.drag_hint", "drag one to the front, or press +");
    static final TextKey PUT_THIS_FIRST = TextKey.of("jsc.firmware.setup.put_this_first", "Put This One First");
    static final TextKey DISK_OF_SIZE = TextKey.of("jsc.firmware.setup.disk_of_size", "%s, %s");
    static final TextKey CHOOSE_A_DISK = TextKey.of("jsc.firmware.setup.choose_a_disk", "Choose a disk and press F.");
    static final TextKey NOTHING_ON_IT = TextKey.of("jsc.firmware.setup.nothing_on_it", "no system on it");
    static final TextKey FORMAT_AGAIN = TextKey.of("jsc.firmware.setup.format_again",
            "F again formats the disk with %s and erases everything on it.");
    static final TextKey RAID_AGAIN = TextKey.of("jsc.firmware.setup.raid_again",
            "Enter again changes the array and keeps what it holds.");
    static final TextKey NO_NETWORK_BOOT = TextKey.of("jsc.firmware.setup.no_network_boot",
            "This machine does not start from the network.");
    static final TextKey DEFAULTS_LOADED = TextKey.of("jsc.firmware.setup.defaults_loaded",
            "The defaults are loaded. Save to keep them.");

    // The keys along the foot.
    static final TextKey QUIT = TextKey.of("jsc.firmware.setup.quit", "Quit");
    static final TextKey LEAVE = TextKey.of("jsc.firmware.setup.leave", "Leave");
    static final TextKey BACK = TextKey.of("jsc.firmware.setup.back", "Back");
    static final TextKey SELECT_ITEM = TextKey.of("jsc.firmware.setup.select_item", "Select Item");
    static final TextKey SELECT_SCREEN = TextKey.of("jsc.firmware.setup.select_screen", "Select Screen");
    static final TextKey OPEN_IT = TextKey.of("jsc.firmware.setup.open_it", "Open");
    static final TextKey START_IT = TextKey.of("jsc.firmware.setup.start_it", "Start It");
    static final TextKey PUT_FIRST = TextKey.of("jsc.firmware.setup.put_first", "Put It First");
    static final TextKey FORMAT_TWICE = TextKey.of("jsc.firmware.setup.format_twice", "Format, Asked Twice");
    static final TextKey CHANGE_VALUE = TextKey.of("jsc.firmware.setup.change_value", "Change the Value");
    static final TextKey CHANGE = TextKey.of("jsc.firmware.setup.change", "Change");
    static final TextKey NEXT_PAGE = TextKey.of("jsc.firmware.setup.next_page", "Next Page");
    static final TextKey PAGES = TextKey.of("jsc.firmware.setup.pages", "Pages");
    static final TextKey MAIN_MENU = TextKey.of("jsc.firmware.setup.main_menu", "Main Menu");
    static final TextKey DEFAULTS = TextKey.of("jsc.firmware.setup.defaults", "Defaults");
    static final TextKey BOOT_MENU = TextKey.of("jsc.firmware.setup.boot_menu", "Boot Menu");
    static final TextKey MODE = TextKey.of("jsc.firmware.setup.mode", "Mode");
    static final TextKey SAVE = TextKey.of("jsc.firmware.setup.save", "Save");
    static final TextKey SAVE_RESTART = TextKey.of("jsc.firmware.setup.save_restart", "Save & Restart");
    static final TextKey ARROWS_MOVE = TextKey.of("jsc.firmware.setup.arrows_move", "< > moves it");

    // The processor's clock and voltage.
    static final TextKey CPU = TextKey.of("jsc.firmware.setup.cpu", "CPU");
    static final TextKey CPU_TYPE = TextKey.of("jsc.firmware.setup.cpu_type", "CPU Type");
    static final TextKey EXTERNAL_BUS = TextKey.of("jsc.firmware.setup.external_bus", "External Bus");
    static final TextKey CLOCK_RATIO = TextKey.of("jsc.firmware.setup.clock_ratio", "Clock Ratio");
    static final TextKey CPU_SPEED = TextKey.of("jsc.firmware.setup.cpu_speed", "CPU Speed");
    static final TextKey CPU_VOLTAGE = TextKey.of("jsc.firmware.setup.cpu_voltage", "CPU Voltage");
    static final TextKey CPU_CLOCK_RATIO = TextKey.of("jsc.firmware.setup.cpu_clock_ratio", "CPU Clock Ratio");
    static final TextKey HOST_CLOCK = TextKey.of("jsc.firmware.setup.host_clock", "CPU Host Clock (FSB)");
    static final TextKey RESULTING_CLOCK = TextKey.of("jsc.firmware.setup.resulting_clock", "Resulting CPU Clock");
    static final TextKey CPU_VCORE = TextKey.of("jsc.firmware.setup.cpu_vcore", "CPU Vcore");
    static final TextKey CPU_POWER = TextKey.of("jsc.firmware.setup.cpu_power", "CPU Power");
    static final TextKey CPU_TEMPERATURE = TextKey.of("jsc.firmware.setup.cpu_temperature", "CPU Temperature");
    static final TextKey CPU_FAN = TextKey.of("jsc.firmware.setup.cpu_fan", "CPU Fan");
    static final TextKey CASE_FAN = TextKey.of("jsc.firmware.setup.case_fan", "Case Fan %s");
    static final TextKey RPM = TextKey.of("jsc.firmware.setup.rpm", "%s RPM");
    static final TextKey NITROGEN_POT = TextKey.of("jsc.firmware.setup.nitrogen_pot", "Nitrogen Pot");
    static final TextKey POT_HOLDS = TextKey.of("jsc.firmware.setup.pot_holds", "%s mB, %s min");
    static final TextKey EMPTY = TextKey.of("jsc.firmware.setup.empty", "Empty");
    static final TextKey UNLOCKED = TextKey.of("jsc.firmware.setup.unlocked", "unlocked");
    static final TextKey LOCKED = TextKey.of("jsc.firmware.setup.locked", "locked");
    static final TextKey SYSTEM_PERFORMANCE = TextKey.of("jsc.firmware.setup.system_performance",
            "Configure System Performance Settings");
    static final TextKey OVERCLOCK_TUNER = TextKey.of("jsc.firmware.setup.overclock_tuner", "Ai Overclock Tuner");
    static final TextKey AUTO = TextKey.of("jsc.firmware.setup.auto", "Auto");
    static final TextKey MANUAL = TextKey.of("jsc.firmware.setup.manual", "Manual");
    static final TextKey CPU_RATIO = TextKey.of("jsc.firmware.setup.cpu_ratio", "CPU Ratio");
    static final TextKey FSB_FREQUENCY = TextKey.of("jsc.firmware.setup.fsb_frequency", "FSB Frequency");
    static final TextKey TARGET_SPEED = TextKey.of("jsc.firmware.setup.target_speed", "Target CPU Speed");
    static final TextKey CPU_COOLER = TextKey.of("jsc.firmware.setup.cpu_cooler", "CPU Cooler");
    static final TextKey CORE_RATIO = TextKey.of("jsc.firmware.setup.core_ratio", "CPU Core Ratio");
    static final TextKey BASE_CLOCK = TextKey.of("jsc.firmware.setup.base_clock", "Base Clock");
    static final TextKey CORE_VOLTAGE = TextKey.of("jsc.firmware.setup.core_voltage", "CPU Core Voltage");
    static final TextKey VOLTAGE_OFFSET = TextKey.of("jsc.firmware.setup.voltage_offset", "Voltage Offset");
    static final TextKey FREQUENCY = TextKey.of("jsc.firmware.setup.frequency", "Frequency");
    static final TextKey OVER_ITS_OWN = TextKey.of("jsc.firmware.setup.over_its_own", "Over its own");
    static final TextKey POWER = TextKey.of("jsc.firmware.setup.power", "Power");
    static final TextKey COOLER_TAKES = TextKey.of("jsc.firmware.setup.cooler_takes", "Cooler takes");
    static final TextKey COOLING_LEFT = TextKey.of("jsc.firmware.setup.cooling_left", "Cooling left");
    static final TextKey UNDO = TextKey.of("jsc.firmware.setup.undo", "Undo");
    static final TextKey CPU_CLOCK = TextKey.of("jsc.firmware.setup.cpu_clock", "CPU Clock");
    static final TextKey OWN_RATIO = TextKey.of("jsc.firmware.setup.own_ratio", "own x %s");
    static final TextKey PROFILE = TextKey.of("jsc.firmware.setup.profile", "Profile");
    static final TextKey PROFILE_OWN = TextKey.of("jsc.firmware.setup.profile_own", "own");
    static final TextKey PROFILE_ONE = TextKey.of("jsc.firmware.setup.profile_one", "1");
    static final TextKey PROFILE_NONE = TextKey.of("jsc.firmware.setup.profile_none", "new");
    static final TextKey KEEP_PROFILE = TextKey.of("jsc.firmware.setup.keep_profile", "Keep as Profile 1");
    static final TextKey PROFILE_KEPT = TextKey.of("jsc.firmware.setup.profile_kept", "Kept as Profile 1.");
    static final TextKey LIVE = TextKey.of("jsc.firmware.setup.live", "Live");
    static final TextKey BOILING_OFF = TextKey.of("jsc.firmware.setup.boiling_off", "Boiling off");
    static final TextKey WHAT_IT_ASKS = TextKey.of("jsc.firmware.setup.what_it_asks",
            "What each clock asks of the chip, in watts");
    static final TextKey YOU_ARE_HERE = TextKey.of("jsc.firmware.setup.you_are_here", "you are here");
    static final TextKey HOLDS_HELP = TextKey.of("jsc.firmware.setup.holds_help",
            "It holds, as warm as it is now. Past that it crashes, and goes back to its own if it does not start.");
    static final TextKey SHAKES_HELP = TextKey.of("jsc.firmware.setup.shakes_help",
            "Past what it holds: it starts, and the system crashes sooner or later. More voltage or more cold helps.");
    static final TextKey DEAD_HELP = TextKey.of("jsc.firmware.setup.dead_help",
            "Far past what it holds: it will not start, and the board goes back to its own settings.");
    static final TextKey CLOCK = TextKey.of("jsc.firmware.setup.clock", "Clock");
    static final TextKey VOLT = TextKey.of("jsc.firmware.setup.volt", "Volt");
    static final TextKey VOLTAGE = TextKey.of("jsc.firmware.setup.voltage", "Voltage");
    static final TextKey CLOCK_AGAINST_VOLTAGE = TextKey.of("jsc.firmware.setup.clock_against_voltage",
            "Clock against voltage, in GHz");
    static final TextKey CLOCK_AT = TextKey.of("jsc.firmware.setup.clock_at", "%s GHz at %s V");
    static final TextKey IT_HOLDS = TextKey.of("jsc.firmware.setup.it_holds", "it holds");
    static final TextKey IT_SHAKES = TextKey.of("jsc.firmware.setup.it_shakes", "it will crash");
    static final TextKey IT_IS_DEAD = TextKey.of("jsc.firmware.setup.it_is_dead", "it will not start");
    static final TextKey ITS_OWN = TextKey.of("jsc.firmware.setup.its_own", "Its own settings");
    static final TextKey FIND_BEST = TextKey.of("jsc.firmware.setup.find_best", "Find the best for me");

    // The graphic firmwares' panels.
    static final TextKey EZ = TextKey.of("jsc.firmware.setup.ez", "EZ");
    static final TextKey EZ_MODE = TextKey.of("jsc.firmware.setup.ez_mode", "EZ Mode");
    static final TextKey ADVANCED = TextKey.of("jsc.firmware.setup.advanced", "Advanced");
    static final TextKey ADVANCED_MODE = TextKey.of("jsc.firmware.setup.advanced_mode", "Advanced Mode");
    static final TextKey DAY_AND_TIME = TextKey.of("jsc.firmware.setup.day_and_time", "Day %s   %s");
    static final TextKey TEMPERATURE = TextKey.of("jsc.firmware.setup.temperature", "Temperature");
    static final TextKey BOARD_TEMPERATURE = TextKey.of("jsc.firmware.setup.board_temperature", "Board Temperature");
    static final TextKey BOARD = TextKey.of("jsc.firmware.setup.board", "Board");
    static final TextKey FANS = TextKey.of("jsc.firmware.setup.fans", "Fans");
    static final TextKey PERFORMANCE = TextKey.of("jsc.firmware.setup.performance", "System Performance");
    static final TextKey QUIET = TextKey.of("jsc.firmware.setup.quiet", "Quiet");
    static final TextKey NORMAL = TextKey.of("jsc.firmware.setup.normal", "Normal");
    static final TextKey FASTER = TextKey.of("jsc.firmware.setup.faster", "Faster");
    static final TextKey OVERCLOCK = TextKey.of("jsc.firmware.setup.overclock", "Overclock");
    static final TextKey OFF = TextKey.of("jsc.firmware.setup.off", "off");
    static final TextKey ON = TextKey.of("jsc.firmware.setup.on", "ON");
    static final TextKey NOT_SAVED = TextKey.of("jsc.firmware.setup.not_saved", "not saved");
    static final TextKey SET_IT = TextKey.of("jsc.firmware.setup.set_it", "Set it");
    static final TextKey START = TextKey.of("jsc.firmware.setup.start", "Start");
    static final TextKey MEMORY = TextKey.of("jsc.firmware.setup.memory", "Memory");
    static final TextKey SLOTS = TextKey.of("jsc.firmware.setup.slots", "%s of %s slots");
    static final TextKey SOLDERED = TextKey.of("jsc.firmware.setup.soldered", "soldered");
    static final TextKey MEMORY_SOLDERED = TextKey.of("jsc.firmware.setup.memory_soldered", "Memory, soldered");
    static final TextKey GRAPHICS = TextKey.of("jsc.firmware.setup.graphics", "Graphics");
    static final TextKey CORE_TEMPERATURE = TextKey.of("jsc.firmware.setup.core_temperature", "Core Temp");
    static final TextKey CORE = TextKey.of("jsc.firmware.setup.core", "Core");
    static final TextKey GAME_BOOST = TextKey.of("jsc.firmware.setup.game_boost", "Game Boost");
    static final TextKey BY_ITSELF = TextKey.of("jsc.firmware.setup.by_itself", "%s%% by itself");
    static final TextKey OC_EXPLORER = TextKey.of("jsc.firmware.setup.oc_explorer", "OC Explorer");
    static final TextKey EXPLORER = TextKey.of("jsc.firmware.setup.explorer", "Explorer");
    static final TextKey TAB_MAIN = TextKey.of("jsc.firmware.setup.tab_main", "Main");
    static final TextKey TAB_TWEAKER = TextKey.of("jsc.firmware.setup.tab_tweaker", "Ai Tweaker");
    static final TextKey TAB_STORAGE = TextKey.of("jsc.firmware.setup.tab_storage", "Storage");
    static final TextKey TAB_BOOT = TextKey.of("jsc.firmware.setup.tab_boot", "Boot");
    static final TextKey TAB_HARDWARE = TextKey.of("jsc.firmware.setup.tab_hardware", "Hardware");
    static final TextKey TAB_MONITOR = TextKey.of("jsc.firmware.setup.tab_monitor", "Monitor");
    static final TextKey TAB_EXIT = TextKey.of("jsc.firmware.setup.tab_exit", "Exit");
    static final TextKey TAB_START = TextKey.of("jsc.firmware.setup.tab_start", "Start");
    static final TextKey TAB_MACHINE = TextKey.of("jsc.firmware.setup.tab_machine", "Machine");
    static final TextKey TAB_TUNE = TextKey.of("jsc.firmware.setup.tab_tune", "Tune");
    static final TextKey FIRMWARE = TextKey.of("jsc.firmware.setup.firmware", "firmware");
    static final TextKey GOOD_MORNING = TextKey.of("jsc.firmware.setup.good_morning", "Good morning.");
    static final TextKey GOOD_AFTERNOON = TextKey.of("jsc.firmware.setup.good_afternoon", "Good afternoon.");
    static final TextKey GOOD_EVENING = TextKey.of("jsc.firmware.setup.good_evening", "Good evening.");
    static final TextKey START_WHAT = TextKey.of("jsc.firmware.setup.start_what", "Start what?");
    static final TextKey STARTS_FIRST = TextKey.of("jsc.firmware.setup.starts_first", "starts first");
    static final TextKey ENTER_STARTS = TextKey.of("jsc.firmware.setup.enter_starts", "Enter starts it");
    static final TextKey THIS_MACHINE = TextKey.of("jsc.firmware.setup.this_machine", "This machine");
    static final TextKey MEMORY_IN = TextKey.of("jsc.firmware.setup.memory_in", "Memory, %s of %s");
    static final TextKey ALL_IS_WELL = TextKey.of("jsc.firmware.setup.all_is_well", "Everything is as it should be.");
    static final TextKey LOOK_AT_IT = TextKey.of("jsc.firmware.setup.look_at_it",
            "Something in it needs looking at: see Machine.");

    // The pages that read the machine.
    static final TextKey SYSTEM_OVERVIEW = TextKey.of("jsc.firmware.setup.system_overview", "System Overview");
    static final TextKey WAYS_OUT = TextKey.of("jsc.firmware.setup.ways_out", "Exit Options");
    static final TextKey LAST_TRIP = TextKey.of("jsc.firmware.setup.last_trip", "Shut Down at");
    static final TextKey SUPPLY_WEAR = TextKey.of("jsc.firmware.setup.supply_wear", "Supply Wear");

    private SetupTexts() {
    }
}
