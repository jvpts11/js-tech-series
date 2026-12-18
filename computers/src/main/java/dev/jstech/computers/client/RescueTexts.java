/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/**
 * What the Rescue Stick's screen says (computers/docs/design/storage-devices.md): its boot menu, its memory test and
 * its tools. Kept apart from the screen, so the words can be read where no screen can be loaded.
 */
@TextHolder
final class RescueTexts {

    static final TextKey TITLE = TextKey.of("jsc.rescue.title", "Rescue Stick");
    static final TextKey VERSION = TextKey.of("jsc.rescue.version",
            "Version 11.0 for x86-64, from the stick in its USB port");
    static final TextKey START = TextKey.of("jsc.rescue.start", "Start the rescue system");
    static final TextKey START_NOTE = TextKey.of("jsc.rescue.start_note", "the usual choice");
    static final TextKey TO_MEMORY = TextKey.of("jsc.rescue.to_memory", "Start it and copy it into memory");
    static final TextKey TO_MEMORY_NOTE = TextKey.of("jsc.rescue.to_memory_note", "then the stick can come out");
    static final TextKey SAFE = TextKey.of("jsc.rescue.safe", "Start it with safe graphics");
    static final TextKey SAFE_NOTE = TextKey.of("jsc.rescue.safe_note", "when the screen stays black");
    static final TextKey MEMTEST = TextKey.of("jsc.rescue.memtest", "Check the memory");
    static final TextKey MEMTEST_NOTE = TextKey.of("jsc.rescue.memtest_note", "runs until a key is pressed");
    static final TextKey FIRST_DISK = TextKey.of("jsc.rescue.first_disk", "Start the first disk instead");
    static final TextKey FIRST_DISK_NOTE = TextKey.of("jsc.rescue.first_disk_note", "skip the rescue");
    static final TextKey TURN_OFF = TextKey.of("jsc.rescue.turn_off", "Turn the computer off");
    static final TextKey COUNT = TextKey.of("jsc.rescue.count", "Starting the first one in %s s");
    static final TextKey COUNT_STOPPED = TextKey.of("jsc.rescue.count_stopped", "Choose, then press Enter");
    static final TextKey BOOT_KEYS = TextKey.of("jsc.rescue.boot_keys", "Up and down choose    Enter starts");
    static final TextKey MACHINE = TextKey.of("jsc.rescue.machine",
            "This computer: %s GB of memory, %s disks. Nothing on them changes until you ask.");
    static final TextKey STARTING = TextKey.of("jsc.rescue.starting", "Starting the rescue system...");
    static final TextKey MEMTEST_TITLE = TextKey.of("jsc.rescue.memtest_title", "Memory test, %s MB");
    static final TextKey MEMTEST_PASS = TextKey.of("jsc.rescue.memtest_pass", "Pass %s: %s%%   no errors found");
    static final TextKey MEMTEST_KEY = TextKey.of("jsc.rescue.memtest_key", "Press any key to return to the menu.");
    static final TextKey RUNNING = TextKey.of("jsc.rescue.running", "%s - running from %s - %s GB memory");
    static final TextKey FROM_STICK = TextKey.of("jsc.rescue.from_stick", "the stick");
    static final TextKey FROM_MEMORY = TextKey.of("jsc.rescue.from_memory", "memory");
    static final TextKey TOOLS_TITLE = TextKey.of("jsc.rescue.tools_title", "Rescue tools");
    static final TextKey QUESTION = TextKey.of("jsc.rescue.question", "What needs doing?");
    static final TextKey FOUND = TextKey.of("jsc.rescue.found", "Found");
    static final TextKey OK = TextKey.of("jsc.rescue.ok", "OK");
    static final TextKey CANCEL = TextKey.of("jsc.rescue.cancel", "Cancel");
    static final TextKey CLEAN = TextKey.of("jsc.rescue.clean", "ok");
    static final TextKey UNCLEAN = TextKey.of("jsc.rescue.unclean", "needs checking");
    static final TextKey STARTUP_MISSING = TextKey.of("jsc.rescue.startup_missing", "start-up  missing");
    static final TextKey NO_DISKS = TextKey.of("jsc.rescue.no_disks", "No disk found.");
    static final TextKey TOOL_KEYS = TextKey.of("jsc.rescue.tool_keys",
            "Enter Choose   Tab Switch   Esc Leave   F10 Turn off");
    static final TextKey TOOL_REPAIR = TextKey.of("jsc.rescue.tool.repair", "Repair a file system");
    static final TextKey TOOL_RECOVER = TextKey.of("jsc.rescue.tool.recover", "Recover deleted files");
    static final TextKey TOOL_MEND = TextKey.of("jsc.rescue.tool.mend", "Mend the start-up");
    static final TextKey TOOL_PASSWORD = TextKey.of("jsc.rescue.tool.password", "Reset a password");
    static final TextKey TOOL_COPY_DISK = TextKey.of("jsc.rescue.tool.copy_disk", "Copy a disk to another");
    static final TextKey TOOL_COPY_NETWORK = TextKey.of("jsc.rescue.tool.copy_network", "Copy files to the network");
    static final TextKey TOOL_HEALTH = TextKey.of("jsc.rescue.tool.health", "Check a disk's health");
    static final TextKey TOOL_WIPE = TextKey.of("jsc.rescue.tool.wipe", "Wipe a disk");
    static final TextKey TOOL_SHELL = TextKey.of("jsc.rescue.tool.shell", "A shell");
    static final TextKey ABOUT_REPAIR = TextKey.of("jsc.rescue.about.repair",
            "Checks the disk's file systems left unclean and marks them clean.");
    static final TextKey ABOUT_RECOVER = TextKey.of("jsc.rescue.about.recover",
            "Puts back the programs' files deleted from the disk.");
    static final TextKey ABOUT_MEND = TextKey.of("jsc.rescue.about.mend",
            "Puts back the files the start-up needs and starts the machine from this disk.");
    static final TextKey ABOUT_HEALTH = TextKey.of("jsc.rescue.about.health",
            "Reads the disk's bad sectors and damage.");
    static final TextKey ABOUT_WIPE = TextKey.of("jsc.rescue.about.wipe",
            "Erases every partition and file on the disk. It cannot be undone.");
    /* What a greyed tool says: this rescue system has no such tool. */
    static final TextKey ABOUT_NOT_HERE = TextKey.of("jsc.rescue.about.not_here", "Not in this version.");
    /* The tools in the order the dialog lists them, each with what it does; arrays of the keys above. */
    static final TextKey[] TOOL_NAMES = {TOOL_REPAIR, TOOL_RECOVER, TOOL_MEND, TOOL_PASSWORD, TOOL_COPY_DISK,
        TOOL_COPY_NETWORK, TOOL_HEALTH, TOOL_WIPE, TOOL_SHELL};
    static final TextKey[] TOOL_ABOUT = {ABOUT_REPAIR, ABOUT_RECOVER, ABOUT_MEND, ABOUT_NOT_HERE, ABOUT_NOT_HERE,
        ABOUT_NOT_HERE, ABOUT_HEALTH, ABOUT_WIPE, ABOUT_NOT_HERE};

    private RescueTexts() {
    }
}
