/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/**
 * What each desktop calls the programs it bundles, when it calls them something of its own: Dolphin and Konsole on
 * KDE Plasma, the File Manager on CDE. A name that is a product's (Dolphin, Kate, Nemo) reads the same in every
 * language; a plain one (Text Editor, System Settings) is translated like any other word a player reads.
 */
@TextHolder
final class DesktopNames {

    static final TextKey FRAMES_95_SYSTEM = TextKey.of("jsc.desktop.frames_95.device_manager", "System");
    static final TextKey FRAMES_95_PROMPT = TextKey.of("jsc.desktop.frames_95.command_prompt", "MC-DOS Prompt");
    static final TextKey FRAMES_7_COMPUTER = TextKey.of("jsc.desktop.frames_7.this_pc", "Computer");
    static final TextKey MY_COMPUTER = TextKey.of("jsc.desktop.frames_classic.this_pc", "My Computer");
    static final TextKey FRAMES_7_CONTROL_PANEL = TextKey.of("jsc.desktop.frames_7.settings", "Control Panel");
    static final TextKey FILE_EXPLORER = TextKey.of("jsc.desktop.frames_10.files", "File Explorer");
    static final TextKey NOTEPAD = TextKey.of("jsc.desktop.frames.editor", "Notepad");
    static final TextKey FRAMES_95_HELP = TextKey.of("jsc.desktop.frames_95.help_viewer", "Help");
    static final TextKey FRAMES_XP_HELP = TextKey.of("jsc.desktop.frames_xp.help_viewer", "Help and Support");
    static final TextKey FRAMES_7_HELP = TextKey.of("jsc.desktop.frames_7.help_viewer", "Help and Support");
    static final TextKey GET_HELP = TextKey.of("jsc.desktop.frames_10.help_viewer", "Get Help");
    static final TextKey OPTIMIZE_DRIVES = TextKey.of("jsc.desktop.frames_10.defrag", "Optimize Drives");
    static final TextKey KDE_HELP = TextKey.of("jsc.desktop.kde_plasma.help_viewer", "Help Center");
    static final TextKey CDE_HELP = TextKey.of("jsc.desktop.cde.help_viewer", "Help Viewer");

    static final TextKey KDE_FILES = TextKey.of("jsc.desktop.kde_plasma.files", "Dolphin");
    static final TextKey KDE_EDITOR = TextKey.of("jsc.desktop.kde_plasma.editor", "Kate");
    static final TextKey KDE_TERMINAL = TextKey.of("jsc.desktop.kde_plasma.command_prompt", "Konsole");
    static final TextKey KDE_CALCULATOR = TextKey.of("jsc.desktop.kde_plasma.calculator", "KCalc");
    static final TextKey KDE_MONITOR = TextKey.of("jsc.desktop.kde_plasma.system_monitor", "System Monitor");
    static final TextKey KDE_SETTINGS = TextKey.of("jsc.desktop.kde_plasma.settings", "System Settings");
    static final TextKey KDE_THIS_PC = TextKey.of("jsc.desktop.kde_plasma.this_pc", "Info Center");
    static final TextKey KDE_DISKS = TextKey.of("jsc.desktop.kde_plasma.disks", "KDE Partition Manager");
    static final TextKey KDE_PROCESSES = TextKey.of("jsc.desktop.kde_plasma.task_manager", "System Activity");

    /** What GNOME, Cinnamon and CTWM call the list of what runs, which Task Manager is Frames' name for. */
    static final TextKey PROCESSES = TextKey.of("jsc.desktop.unix.task_manager", "Processes");

    static final TextKey GNOME_FILES = TextKey.of("jsc.desktop.gnome.files", "Files");
    static final TextKey GNOME_EDITOR = TextKey.of("jsc.desktop.gnome.editor", "Text Editor");
    static final TextKey GNOME_TERMINAL = TextKey.of("jsc.desktop.gnome.command_prompt", "Terminal");
    static final TextKey GNOME_CALCULATOR = TextKey.of("jsc.desktop.gnome.calculator", "Calculator");
    static final TextKey GNOME_MONITOR = TextKey.of("jsc.desktop.gnome.system_monitor", "System Monitor");
    static final TextKey GNOME_SETTINGS = TextKey.of("jsc.desktop.gnome.settings", "Settings");
    static final TextKey GNOME_THIS_PC = TextKey.of("jsc.desktop.gnome.this_pc", "About");

    static final TextKey CINNAMON_FILES = TextKey.of("jsc.desktop.cinnamon.files", "Nemo");
    static final TextKey CINNAMON_EDITOR = TextKey.of("jsc.desktop.cinnamon.editor", "xed");
    static final TextKey CINNAMON_TERMINAL = TextKey.of("jsc.desktop.cinnamon.command_prompt", "Terminal");
    static final TextKey CINNAMON_CALCULATOR = TextKey.of("jsc.desktop.cinnamon.calculator", "Calculator");
    static final TextKey CINNAMON_MONITOR = TextKey.of("jsc.desktop.cinnamon.system_monitor", "System Monitor");
    static final TextKey CINNAMON_SETTINGS = TextKey.of("jsc.desktop.cinnamon.settings", "System Settings");
    static final TextKey CINNAMON_THIS_PC = TextKey.of("jsc.desktop.cinnamon.this_pc", "System Info");

    static final TextKey CDE_FILES = TextKey.of("jsc.desktop.cde.files", "File Manager");
    static final TextKey CDE_EDITOR = TextKey.of("jsc.desktop.cde.editor", "Text Editor");
    static final TextKey CDE_TERMINAL = TextKey.of("jsc.desktop.cde.command_prompt", "Terminal");
    static final TextKey CDE_CALCULATOR = TextKey.of("jsc.desktop.cde.calculator", "Calculator");
    static final TextKey CDE_MONITOR = TextKey.of("jsc.desktop.cde.system_monitor", "Performance Meter");
    static final TextKey CDE_PROCESSES = TextKey.of("jsc.desktop.cde.task_manager", "Process Manager");
    static final TextKey CDE_SETTINGS = TextKey.of("jsc.desktop.cde.settings", "Style Manager");

    // OpenWindows' DeskSet, Solarix 2's: its File Manager, its cmdtool, its Text Editor, its Calculator, Properties.
    static final TextKey OW_FILES = TextKey.of("jsc.desktop.openwindows.files", "File Manager");
    static final TextKey OW_TERMINAL = TextKey.of("jsc.desktop.openwindows.command_prompt", "Command Tool");
    static final TextKey OW_EDITOR = TextKey.of("jsc.desktop.openwindows.editor", "Text Editor");
    static final TextKey OW_CALCULATOR = TextKey.of("jsc.desktop.openwindows.calculator", "Calculator");
    static final TextKey OW_SETTINGS = TextKey.of("jsc.desktop.openwindows.settings", "Properties");
    static final TextKey OW_HELP = TextKey.of("jsc.desktop.openwindows.help_viewer", "Help Viewer");
    static final TextKey OW_PROCESSES = TextKey.of("jsc.desktop.openwindows.task_manager", "Process Tool");

    // CTWM's on NetBSD: X's own clients, named as they are typed; xman is X's reader of manual pages.
    static final TextKey CTWM_TERMINAL = TextKey.of("jsc.desktop.ctwm.command_prompt", "xterm");
    static final TextKey CTWM_MONITOR = TextKey.of("jsc.desktop.ctwm.system_monitor", "top");
    static final TextKey CTWM_EDITOR = TextKey.of("jsc.desktop.ctwm.editor", "xedit");
    static final TextKey CTWM_CALCULATOR = TextKey.of("jsc.desktop.ctwm.calculator", "xcalc");
    static final TextKey CTWM_HELP = TextKey.of("jsc.desktop.ctwm.help_viewer", "xman");

    // Droidix on the PC: each app by the short name its phones have it under.
    static final TextKey DROIDIX_HELP = TextKey.of("jsc.desktop.droidix.help_viewer", "Tips");
    static final TextKey DROIDIX_EDITOR = TextKey.of("jsc.desktop.droidix.editor", "Notes");
    static final TextKey DROIDIX_MEDIA_PLAYER = TextKey.of("jsc.desktop.droidix.media_player", "Music");
    static final TextKey DROIDIX_ITEMS = TextKey.of("jsc.desktop.droidix.network", "Items");
    static final TextKey DROIDIX_NETWORK = TextKey.of("jsc.desktop.droidix.droidix_network", "Network");
    static final TextKey DROIDIX_WALLET = TextKey.of("jsc.desktop.droidix.crypto_wallet", "Wallet");
    static final TextKey DROIDIX_MESSENGER = TextKey.of("jsc.desktop.droidix.messenger", "Messenger");
    static final TextKey DROIDIX_CHROMO = TextKey.of("jsc.desktop.droidix.chromo", "Chromo");
    static final TextKey DROIDIX_STORE = TextKey.of("jsc.desktop.droidix.droidix_store", "Store");

    // ChromoOS's: its help is Explore, its editor Notes, its monitor Diagnostics and its player the Gallery.
    static final TextKey CHROMO_HELP = TextKey.of("jsc.desktop.chromo_os.help_viewer", "Explore");
    static final TextKey CHROMO_EDITOR = TextKey.of("jsc.desktop.chromo_os.editor", "Notes");
    static final TextKey CHROMO_TERMINAL = TextKey.of("jsc.desktop.chromo_os.command_prompt", "Terminal");
    static final TextKey CHROMO_MONITOR = TextKey.of("jsc.desktop.chromo_os.system_monitor", "Diagnostics");
    static final TextKey CHROMO_MEDIA_PLAYER = TextKey.of("jsc.desktop.chromo_os.media_player", "Gallery");

    /*
     * Quince's names, the same on each of its systems where the program is there at all: the Seeker on every one,
     * SimpleText and Control Panels on the classic two, TextPad and System Preferences from Quince OS X on.
     */
    static final TextKey QUINCE_SIMPLE_TEXT = TextKey.of("jsc.desktop.quince.simple_text", "SimpleText");
    static final TextKey QUINCE_FILES = TextKey.of("jsc.desktop.quince.files", "Seeker");
    static final TextKey QUINCE_EDITOR = TextKey.of("jsc.desktop.quince.editor", "TextPad");
    static final TextKey QUINCE_TERMINAL = TextKey.of("jsc.desktop.quince.command_prompt", "Terminal");
    static final TextKey QUINCE_CONTROL_PANELS = TextKey.of("jsc.desktop.quince.control_panels", "Control Panels");
    static final TextKey QUINCE_PREFERENCES = TextKey.of("jsc.desktop.quince.settings", "System Preferences");
    static final TextKey QUINCE_ABOUT = TextKey.of("jsc.desktop.quince.this_pc", "About This Computer");
    static final TextKey QUINCE_MONITOR = TextKey.of("jsc.desktop.quince.system_monitor", "Activity Monitor");
    static final TextKey QUINCE_FORCE_QUIT = TextKey.of("jsc.desktop.quince.task_manager", "Force Quit");
    static final TextKey QUINCE_HELP_CENTER = TextKey.of("jsc.desktop.quince.help_center", "Help Center");
    static final TextKey QUINCE_HELP_VIEWER = TextKey.of("jsc.desktop.quince.help_viewer", "Help Viewer");
    static final TextKey QUINCE_DISK_FIRST_AID = TextKey.of("jsc.desktop.quince.disk_first_aid", "Disk First Aid");
    static final TextKey QUINCE_DISK_UTILITY = TextKey.of("jsc.desktop.quince.defrag", "Disk Utility");
    // The Media Player under each desktop's own name for it; Frames 95 and 11 call it plain Media Player.
    static final TextKey FRAMES_MEDIA_PLAYER = TextKey.of("jsc.desktop.frames.media_player", "Frames Media Player");
    static final TextKey KDE_MEDIA_PLAYER = TextKey.of("jsc.desktop.kde_plasma.media_player", "Dragon Player");
    static final TextKey GNOME_MEDIA_PLAYER = TextKey.of("jsc.desktop.gnome.media_player", "Videos");
    static final TextKey CINNAMON_MEDIA_PLAYER = TextKey.of("jsc.desktop.cinnamon.media_player", "Celluloid");
    static final TextKey CDE_MEDIA_PLAYER = TextKey.of("jsc.desktop.cde.media_player", "Audio");
    static final TextKey QUINCE_MEDIA_PLAYER = TextKey.of("jsc.desktop.quince.media_player", "QuinceTime Player");

    private DesktopNames() {
    }
}
