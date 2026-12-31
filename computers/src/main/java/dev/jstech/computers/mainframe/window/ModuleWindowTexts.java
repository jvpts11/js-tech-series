/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mainframe.window;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** What the windows of a Mainframe's modules say. */
@TextHolder
public final class ModuleWindowTexts {

    public static final TextKey TITLE = TextKey.of("jsc.module_window.title", "%s MODULE");
    static final TextKey IN_THE_ROW = TextKey.of("jsc.module_window.in_the_row", "IN THE ROW");
    static final TextKey LOOSE = TextKey.of("jsc.module_window.loose", "LOOSE");
    static final TextKey MAINFRAME_OFF = TextKey.of("jsc.module_window.mainframe_off", "MAINFRAME OFF");
    static final TextKey ON_BATTERY = TextKey.of("jsc.module_window.on_battery", "ON BATTERY");
    static final TextKey BYPASS = TextKey.of("jsc.module_window.bypass", "BYPASS");
    static final TextKey WORKING = TextKey.of("jsc.module_window.working", "WORKING");

    /** The rows' short names, one to a kind. */
    public static final TextKey ROW_IO = TextKey.of("jsc.module_window.row.io", "IO");
    public static final TextKey ROW_CONSOLE = TextKey.of("jsc.module_window.row.console", "KVM");
    public static final TextKey ROW_STORAGE = TextKey.of("jsc.module_window.row.storage", "DISK");
    public static final TextKey ROW_CARDS = TextKey.of("jsc.module_window.row.cards", "CARD");
    public static final TextKey ROW_POWER = TextKey.of("jsc.module_window.row.power", "UPS");
    public static final TextKey ROW_TAPE = TextKey.of("jsc.module_window.row.tape", "TAPE");
    public static final TextKey ROW_COOLING = TextKey.of("jsc.module_window.row.cooling", "COOL");
    public static final TextKey ROW_MEMORY = TextKey.of("jsc.module_window.row.memory", "MEM");
    public static final TextKey ROW_OTHER = TextKey.of("jsc.module_window.row.other", "MOD");
    public static final TextKey ROW_MAINFRAME = TextKey.of("jsc.module_window.row.mainframe", "M");
    public static final TextKey OPEN_MAINFRAME = TextKey.of("jsc.module_window.open_mainframe", "The computer");
    public static final TextKey NO_MAINFRAME = TextKey.of("jsc.module_window.no_mainframe",
            "It stands at no computer.");
    public static final TextKey TOO_FAR = TextKey.of("jsc.module_window.too_far", "That one is too far to reach.");

    static final TextKey IN_IT = TextKey.of("jsc.module_window.in_it", "IN IT");
    static final TextKey OF = TextKey.of("jsc.module_window.of", "%s of %s");
    public static final TextKey NONE = TextKey.of("jsc.module_window.none", "none");
    static final TextKey WATTS = TextKey.of("jsc.module_window.watts", "%s W");
    static final TextKey KILOWATTS = TextKey.of("jsc.module_window.kilowatts", "%s kW");
    public static final TextKey PERCENT = TextKey.of("jsc.module_window.percent", "%s%%");
    static final TextKey DRAWS = TextKey.of("jsc.module_window.draws", "DRAWS");

    /* A module docked on nothing. */
    static final TextKey SEEN_BY = TextKey.of("jsc.module_window.seen_by", "SEEN BY");
    static final TextKey NOTHING = TextKey.of("jsc.module_window.nothing", "nothing");
    static final TextKey THIS_SIDE = TextKey.of("jsc.module_window.this_side", "THIS SIDE");
    static final TextKey OTHER_SIDE = TextKey.of("jsc.module_window.other_side", "OTHER SIDE");
    static final TextKey SAFE = TextKey.of("jsc.module_window.safe", "SAFE");
    static final TextKey SAFE_AS_THEY_ARE = TextKey.of("jsc.module_window.safe_as_they_are", "yes, as they are");
    static final TextKey SIDE_IS_FULL = TextKey.of("jsc.module_window.side_is_full", "THE SIDE IS FULL");
    static final TextKey SIDE_IS_FULL_NOTE = TextKey.of("jsc.module_window.side_is_full_note",
            "A side takes %s modules, and this is one too many. The other side has %s free.");
    static final TextKey BOTH_FULL_NOTE = TextKey.of("jsc.module_window.both_full_note",
            "A side takes %s modules, and both sides have all of theirs.");
    static final TextKey AT_NOTHING = TextKey.of("jsc.module_window.at_nothing", "NO COMPUTER HERE");
    static final TextKey AT_NOTHING_NOTE = TextKey.of("jsc.module_window.at_nothing_note",
            "Stand it against the side of a Mainframe or a WAN Gateway Computer of its own style, %s, or the last"
                    + " module of its row, facing the same way.");

    static final TextKey HOLDS = TextKey.of("jsc.module_window.storage.holds", "HOLDS");
    static final TextKey USED = TextKey.of("jsc.module_window.storage.used", "USED");
    static final TextKey ARRAY = TextKey.of("jsc.module_window.storage.array", "ARRAY");
    static final TextKey FULLEST = TextKey.of("jsc.module_window.storage.fullest", "FULLEST");
    static final TextKey BAY_AT = TextKey.of("jsc.module_window.storage.bay_at", "bay %s, %s%%");
    public static final TextKey BAY = TextKey.of("jsc.module_window.storage.bay", "BAY %s");
    public static final TextKey EMPTY = TextKey.of("jsc.module_window.storage.empty", "empty");
    static final TextKey NO_DISK = TextKey.of("jsc.module_window.storage.no_disk", "EVERY BAY IS EMPTY");
    static final TextKey NO_DISK_NOTE = TextKey.of("jsc.module_window.storage.no_disk_note",
            "Put a disk in a bay, and the computer has it as one more of its own.");
    static final TextKey BAY_FULL = TextKey.of("jsc.module_window.storage.bay_full", "BAY %s IS %s%% FULL");
    static final TextKey BAY_FULL_NOTE = TextKey.of("jsc.module_window.storage.bay_full_note",
            "What is stored goes on the computer's own disks first, and then on these, bay by bay. Another disk gives"
                    + " it room.");
    static final TextKey BAYS_FREE = TextKey.of("jsc.module_window.storage.bays_free", "%s OF %s BAYS FREE");
    static final TextKey BAYS_TAKEN = TextKey.of("jsc.module_window.storage.bays_taken", "EVERY BAY IS TAKEN");
    static final TextKey BAYS_NOTE = TextKey.of("jsc.module_window.storage.bays_note",
            "A disk goes in and comes out while the computer runs, and takes what is on it along.");

    static final TextKey GRAPHICS = TextKey.of("jsc.module_window.cards.graphics", "GRAPHICS");
    static final TextKey QUEUES = TextKey.of("jsc.module_window.cards.queues", "QUEUES");
    static final TextKey MORE = TextKey.of("jsc.module_window.cards.more", "+%s");
    static final TextKey COVER = TextKey.of("jsc.module_window.cards.cover", "COVER");
    static final TextKey COVER_ON = TextKey.of("jsc.module_window.cards.cover_on", "shut");
    static final TextKey COVER_OFF = TextKey.of("jsc.module_window.cards.cover_off", "open");
    public static final TextKey SWITCH = TextKey.of("jsc.module_window.cards.switch", "PCIe SWITCH");
    public static final TextKey CARD_AT = TextKey.of("jsc.module_window.cards.card_at", "%s x%s");
    public static final TextKey TAKE_COVER_OFF = TextKey.of("jsc.module_window.cards.take_cover_off",
            "Open the cover");
    public static final TextKey PUT_COVER_ON = TextKey.of("jsc.module_window.cards.put_cover_on", "Shut the cover");
    static final TextKey COVERED = TextKey.of("jsc.module_window.cards.covered", "THE COVER IS SHUT");
    static final TextKey COVERED_NOTE = TextKey.of("jsc.module_window.cards.covered_note",
            "The cards work behind it. Open it to put one in or take one out.");
    static final TextKey NO_CARD = TextKey.of("jsc.module_window.cards.no_card", "NO CARD IN IT");
    static final TextKey CARDS = TextKey.of("jsc.module_window.cards.cards", "BEHIND A SWITCH");
    static final TextKey CARDS_NOTE = TextKey.of("jsc.module_window.cards.cards_note",
            "A card here works as one on the computer's own board. In a Mainframe's, each graphics card gives it one"
                    + " more queue.");
    static final TextKey REFUSED = TextKey.of("jsc.module_window.refused", "IT DOES NOT GO HERE");
    static final TextKey NOT_NOW = TextKey.of("jsc.module_window.not_now", "NOT NOW");

    static final TextKey ADDS = TextKey.of("jsc.module_window.memory.adds", "ADDS");
    static final TextKey KIND = TextKey.of("jsc.module_window.memory.kind", "KIND");
    static final TextKey INDEX = TextKey.of("jsc.module_window.memory.index", "INDEX");
    static final TextKey INDEX_WHOLE = TextKey.of("jsc.module_window.memory.index_whole", "all in memory");
    static final TextKey INDEX_PART = TextKey.of("jsc.module_window.memory.index_part", "%s%% in memory");
    public static final TextKey DRAWER = TextKey.of("jsc.module_window.memory.drawer", "DRAWER %s");
    static final TextKey NO_MEMORY = TextKey.of("jsc.module_window.memory.no_memory", "NO MEMORY IN IT");
    static final TextKey INDEX_FITS = TextKey.of("jsc.module_window.memory.index_fits", "THE INDEX FITS");
    static final TextKey INDEX_SPILLS = TextKey.of("jsc.module_window.memory.index_spills",
            "PART OF THE INDEX IS ON DISK");
    static final TextKey MEMORY_NOTE = TextKey.of("jsc.module_window.memory.note",
            "The network's index lives in this memory. What does not fit in it lies on a disk, and asking for it takes"
                    + " longer.");

    static final TextKey RATED = TextKey.of("jsc.module_window.power.rated", "RATED");
    static final TextKey LOAD = TextKey.of("jsc.module_window.power.load", "LOAD");
    static final TextKey BATTERY = TextKey.of("jsc.module_window.power.battery", "BATTERY");
    static final TextKey LASTS = TextKey.of("jsc.module_window.power.lasts", "LASTS");
    static final TextKey MINUTES = TextKey.of("jsc.module_window.power.minutes", "%s min");
    static final TextKey KEEPS = TextKey.of("jsc.module_window.power.keeps", "KEEPS");
    static final TextKey MEGAJOULES = TextKey.of("jsc.module_window.power.megajoules", "%s MJ");
    public static final TextKey LINE = TextKey.of("jsc.module_window.power.line", "LINE");
    public static final TextKey BATTERIES = TextKey.of("jsc.module_window.power.batteries", "BATTERIES");
    public static final TextKey MAINFRAME = TextKey.of("jsc.module_window.power.mainframe", "COMPUTER");
    public static final TextKey PACK = TextKey.of("jsc.module_window.power.pack", "PACK %s");
    static final TextKey LINE_CUT = TextKey.of("jsc.module_window.power.line_cut", "cut");
    static final TextKey LINE_THERE = TextKey.of("jsc.module_window.power.line_there", "carries it all");
    static final TextKey OFF = TextKey.of("jsc.module_window.power.off", "off");
    static final TextKey LEFT = TextKey.of("jsc.module_window.power.left", "%s%%, %s min");
    static final TextKey WHEN_CUT = TextKey.of("jsc.module_window.power.when_cut", "IF THE LINE IS CUT");
    static final TextKey WHEN_CUT_NOTE = TextKey.of("jsc.module_window.power.when_cut_note",
            "The batteries carry the computer for %s minutes. At %s%% it shuts itself down in order.");
    static final TextKey RUNS_OUT = TextKey.of("jsc.module_window.power.runs_out", "THE LINE IS CUT");
    static final TextKey RUNS_OUT_NOTE = TextKey.of("jsc.module_window.power.runs_out_note",
            "At %s%% the computer is told to shut down by itself, before the batteries end.");
    static final TextKey TOO_MUCH = TextKey.of("jsc.module_window.power.too_much", "MORE THAN IT CARRIES");
    static final TextKey TOO_MUCH_NOTE = TextKey.of("jsc.module_window.power.too_much_note",
            "The computer runs straight from the line, and stops with it. It would have to draw less than %s kW.");

    static final TextKey TAPES = TextKey.of("jsc.module_window.tape.tapes", "TAPES");
    static final TextKey TAPES_IN = TextKey.of("jsc.module_window.tape.tapes_in", "%s of %s, %s");
    static final TextKey NEXT = TextKey.of("jsc.module_window.tape.next", "NEXT");
    static final TextKey NEXT_JOB = TextKey.of("jsc.module_window.tape.next_job", "%s, %s waiting");
    public static final TextKey DRIVE = TextKey.of("jsc.module_window.tape.drive", "%s DRIVE");
    public static final TextKey FREE = TextKey.of("jsc.module_window.tape.free", "free");
    static final TextKey BLANK = TextKey.of("jsc.module_window.tape.blank", "blank");
    public static final TextKey IN_THE_DRIVE = TextKey.of("jsc.module_window.tape.in_the_drive", "%s is in the drive");
    static final TextKey WINDING = TextKey.of("jsc.module_window.tape.winding", "WINDING");
    static final TextKey READING = TextKey.of("jsc.module_window.tape.reading", "READING");
    static final TextKey WRITING = TextKey.of("jsc.module_window.tape.writing", "WRITING");
    static final TextKey IDLE = TextKey.of("jsc.module_window.tape.idle", "IDLE");
    public static final TextKey MINUTES_LEFT = TextKey.of("jsc.module_window.tape.minutes_left", "%s min left");
    public static final TextKey SECONDS_LEFT = TextKey.of("jsc.module_window.tape.seconds_left", "%s s left");
    static final TextKey DRIVE_HAS = TextKey.of("jsc.module_window.tape.drive_has", "%s IS IN THE DRIVE");
    static final TextKey DRIVE_HAS_NOTE = TextKey.of("jsc.module_window.tape.drive_has_note",
            "It goes back to its shelf when the work ends, and is not taken out before.");
    static final TextKey NO_TAPE = TextKey.of("jsc.module_window.tape.no_tape", "NO TAPE IN IT");
    static final TextKey NO_TAPE_NOTE = TextKey.of("jsc.module_window.tape.no_tape_note",
            "It takes %s tapes, and writes a backup job that goes to tape on the first one with room.");
    static final TextKey ROOM_LEFT = TextKey.of("jsc.module_window.tape.room_left", "ROOM FOR %s ITEMS");

    static final TextKey CARRIES = TextKey.of("jsc.module_window.cooling.carries", "CARRIES");
    static final TextKey AT_MOST = TextKey.of("jsc.module_window.cooling.at_most", "AT MOST");
    static final TextKey COLD_WATER = TextKey.of("jsc.module_window.cooling.cold_water", "COLD WATER");
    static final TextKey HOT_WATER = TextKey.of("jsc.module_window.cooling.hot_water", "HOT WATER");
    static final TextKey CLOCK = TextKey.of("jsc.module_window.cooling.clock", "CLOCK");
    public static final TextKey PLATES = TextKey.of("jsc.module_window.cooling.plates", "PLATES");
    public static final TextKey PUMP = TextKey.of("jsc.module_window.cooling.pump", "PUMP");
    public static final TextKey BUILDING = TextKey.of("jsc.module_window.cooling.building", "BUILDING");
    static final TextKey DEGREES = TextKey.of("jsc.module_window.cooling.degrees", "%s C");
    static final TextKey MILLIBUCKETS = TextKey.of("jsc.module_window.cooling.millibuckets", "%s mB");
    static final TextKey A_SECOND = TextKey.of("jsc.module_window.cooling.a_second", "%s mB/s");
    static final TextKey CARRIES_ALL = TextKey.of("jsc.module_window.cooling.carries_all", "THE HEAT GOES OUT");
    static final TextKey CARRIES_ALL_NOTE = TextKey.of("jsc.module_window.cooling.carries_all_note",
            "Its pumps take the computer's heat into the water, and the Hot Water goes to be cooled again.");
    static final TextKey NO_COLD = TextKey.of("jsc.module_window.cooling.no_cold", "NO COLD WATER");
    static final TextKey NO_COLD_NOTE = TextKey.of("jsc.module_window.cooling.no_cold_note",
            "Cold Water comes in on its roof, at the front. A bucket of water used on it fills it for a first time.");
    static final TextKey HOT_FULL = TextKey.of("jsc.module_window.cooling.hot_full", "THE HOT WATER HAS NOWHERE TO GO");
    static final TextKey HOT_FULL_NOTE = TextKey.of("jsc.module_window.cooling.hot_full_note",
            "It leaves on its roof, at the back. Pipe it to a cooling tower or a dry cooler.");
    static final TextKey STANDS_STILL = TextKey.of("jsc.module_window.cooling.stands_still", "ITS PUMPS STAND STILL");
    static final TextKey STANDS_STILL_NOTE = TextKey.of("jsc.module_window.cooling.stands_still_note",
            "There is no heat to carry, or no energy to run them. Its cable goes in its back, at the foot.");
    public static final TextKey CONTROLS = TextKey.of("jsc.module_window.cooling.controls",
            "Switch, redstone, fuse and battery");

    static final TextKey BAY_ONE = TextKey.of("jsc.module_window.io.bay_one", "BAY 1");
    static final TextKey BAY_TWO = TextKey.of("jsc.module_window.io.bay_two", "BAY 2");
    public static final TextKey BAY_KIND = TextKey.of("jsc.module_window.io.bay_kind", "BAY %s, %s");
    public static final TextKey CD = TextKey.of("jsc.module_window.io.cd", "CD");
    public static final TextKey DVD = TextKey.of("jsc.module_window.io.dvd", "DVD");
    public static final TextKey BLU_RAY = TextKey.of("jsc.module_window.io.blu_ray", "BLU-RAY");
    public static final TextKey HOT_SWAP = TextKey.of("jsc.module_window.io.hot_swap", "DISK");
    static final TextKey TRAY_OPEN = TextKey.of("jsc.module_window.io.tray_open", "open");
    public static final TextKey BLANK_BAY = TextKey.of("jsc.module_window.io.blank_bay", "no drive");
    public static final TextKey USB = TextKey.of("jsc.module_window.io.usb", "USB");
    public static final TextKey PORT_FREE = TextKey.of("jsc.module_window.io.port_free", "free");
    public static final TextKey PORT_SYSTEM = TextKey.of("jsc.module_window.io.port_system", "system");
    public static final TextKey PORT_FILES = TextKey.of("jsc.module_window.io.port_files", "files");
    public static final TextKey PORT_KEY = TextKey.of("jsc.module_window.io.port_key", "key");
    public static final TextKey PERIPHERALS = TextKey.of("jsc.module_window.io.peripherals", "PERIPHERALS");
    public static final TextKey TO_THE_CONSOLE = TextKey.of("jsc.module_window.io.to_the_console", "to the Console");
    static final TextKey CONSOLE = TextKey.of("jsc.module_window.io.console", "CONSOLE");
    static final TextKey CONSOLE_WIRED = TextKey.of("jsc.module_window.io.console_wired", "wired");
    static final TextKey CONSOLE_NOT = TextKey.of("jsc.module_window.io.console_not", "not wired");
    static final TextKey INSTALLING = TextKey.of("jsc.module_window.io.installing", "INSTALLING");
    static final TextKey SOMETHING = TextKey.of("jsc.module_window.io.something", "a system");
    public static final TextKey OPEN_TRAY = TextKey.of("jsc.module_window.io.open_tray", "Open the tray");
    public static final TextKey CLOSE_TRAY = TextKey.of("jsc.module_window.io.close_tray", "Close the tray");
    public static final TextKey BOOT_FROM_IT = TextKey.of("jsc.module_window.io.boot_from_it", "Start from it");
    static final TextKey READY = TextKey.of("jsc.module_window.io.ready", "READY TO INSTALL");
    static final TextKey READY_NOTE = TextKey.of("jsc.module_window.io.ready_note",
            "Start from it and the computer comes up at the installer. While it installs, the tray stays shut.");
    static final TextKey NOTHING_IN = TextKey.of("jsc.module_window.io.nothing_in", "NOTHING TO START FROM");
    static final TextKey NOTHING_IN_NOTE = TextKey.of("jsc.module_window.io.nothing_in_note",
            "Put a system's disc in a bay, with its tray out, or its stick in a port.");
    static final TextKey WORKS = TextKey.of("jsc.module_window.io.works", "IT IS BEING READ");
    static final TextKey WORKS_NOTE = TextKey.of("jsc.module_window.io.works_note",
            "What the computer is reading stays in until it is done.");
    public static final TextKey BEING_READ = TextKey.of("jsc.module_window.io.being_read",
            "The computer is reading the disc: the tray stays in until it is done.");
    public static final TextKey WILL_NOT = TextKey.of("jsc.module_window.io.will_not",
            "The computer cannot start from what is there.");

    private ModuleWindowTexts() {
    }
}
