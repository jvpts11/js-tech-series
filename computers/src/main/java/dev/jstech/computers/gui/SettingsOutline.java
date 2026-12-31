/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui;

import static dev.jstech.computers.gui.SettingsSubject.ABOUT_CHROMO;
import static dev.jstech.computers.gui.SettingsSubject.ADDRESS;
import static dev.jstech.computers.gui.SettingsSubject.AUTOPILOT;
import static dev.jstech.computers.gui.SettingsSubject.BACKGROUND;
import static dev.jstech.computers.gui.SettingsSubject.CLOCK;
import static dev.jstech.computers.gui.SettingsSubject.COLOURS;
import static dev.jstech.computers.gui.SettingsSubject.DESK;
import static dev.jstech.computers.gui.SettingsSubject.DISPLAY;
import static dev.jstech.computers.gui.SettingsSubject.EFFECTS;
import static dev.jstech.computers.gui.SettingsSubject.FIRMWARE;
import static dev.jstech.computers.gui.SettingsSubject.ICONS;
import static dev.jstech.computers.gui.SettingsSubject.LOOK;
import static dev.jstech.computers.gui.SettingsSubject.MEMORY;
import static dev.jstech.computers.gui.SettingsSubject.NETWORK;
import static dev.jstech.computers.gui.SettingsSubject.PANEL;
import static dev.jstech.computers.gui.SettingsSubject.PHONE;
import static dev.jstech.computers.gui.SettingsSubject.POINTER;
import static dev.jstech.computers.gui.SettingsSubject.PROGRAMS;
import static dev.jstech.computers.gui.SettingsSubject.REMOTE;
import static dev.jstech.computers.gui.SettingsSubject.SHARING;
import static dev.jstech.computers.gui.SettingsSubject.SOUND;
import static dev.jstech.computers.gui.SettingsSubject.STORAGE;
import static dev.jstech.computers.gui.SettingsSubject.SYSTEM;
import static dev.jstech.computers.gui.SettingsSubject.TASKBAR;
import static dev.jstech.computers.gui.SettingsSubject.USERS;

import dev.jstech.computers.os.PanelStyle;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import org.jetbrains.annotations.Nullable;

/**
 * How one system groups what there is to set, and what it calls each thing (computers/docs/design/interface.md). Every
 * system has the same subjects; a folder of icons, categories and a list are the same outline drawn by another hand.
 *
 * @param groups the entries, in the groups the system keeps them in
 */
@TextHolder
public record SettingsOutline(List<Group> groups) {

    static final TextKey ADD_REMOVE = TextKey.of("jsc.settings.entry.add_remove", "Add/Remove Programs");
    static final TextKey DATE_SLASH_TIME = TextKey.of("jsc.settings.entry.date_slash_time", "Date/Time");
    static final TextKey DISK_DRIVES = TextKey.of("jsc.settings.entry.disk_drives", "Disk Drives");
    static final TextKey PASSWORDS = TextKey.of("jsc.settings.entry.passwords", "Passwords");
    static final TextKey SOUNDS = TextKey.of("jsc.settings.entry.sounds", "Sounds");
    static final TextKey SETTINGS = TextKey.of("jsc.settings.entry.settings", "Settings");
    static final TextKey IDENTIFICATION = TextKey.of("jsc.settings.entry.identification", "TCP/IP Address");
    static final TextKey ACCESS_CONTROL = TextKey.of("jsc.settings.entry.access_control", "Access Control");
    static final TextKey APPEARANCE_THEMES = TextKey.of("jsc.settings.entry.appearance_themes",
            "Appearance and Themes");
    static final TextKey PERFORMANCE = TextKey.of("jsc.settings.entry.performance", "Performance and Maintenance");
    static final TextKey CONNECTIONS = TextKey.of("jsc.settings.entry.connections", "Network Connections");
    static final TextKey USER_ACCOUNTS = TextKey.of("jsc.settings.entry.user_accounts", "User Accounts");
    static final TextKey ADD_OR_REMOVE = TextKey.of("jsc.settings.entry.add_or_remove", "Add or Remove Programs");
    static final TextKey DATE_AND_TIME = TextKey.of("jsc.settings.entry.date_and_time", "Date and Time");
    static final TextKey SOUNDS_SPEECH = TextKey.of("jsc.settings.entry.sounds_speech", "Sounds, Speech, Audio");
    static final TextKey SHARED_FOLDERS = TextKey.of("jsc.settings.entry.shared_folders", "Shared Folders");
    static final TextKey SYSTEM_SECURITY = TextKey.of("jsc.settings.entry.system_security", "System and Security");
    static final TextKey NETWORK_INTERNET = TextKey.of("jsc.settings.entry.network_internet", "Network and Internet");
    static final TextKey PERSONALIZATION = TextKey.of("jsc.settings.entry.personalization",
            "Appearance and Personalization");
    static final TextKey HARDWARE_SOUND = TextKey.of("jsc.settings.entry.hardware_sound", "Hardware and Sound");
    static final TextKey EASE = TextKey.of("jsc.settings.entry.ease", "Ease of Access");
    static final TextKey LOOK_AFTER_DISKS = TextKey.of("jsc.settings.link.look_after_disks", "Look after the disks");
    static final TextKey SEE_MEMORY = TextKey.of("jsc.settings.link.see_memory", "See what the memory holds");
    static final TextKey ABOUT_COMPUTER = TextKey.of("jsc.settings.link.about_computer", "About this computer");
    static final TextKey TO_FIRMWARE = TextKey.of("jsc.settings.link.to_firmware", "Restart to firmware");
    static final TextKey THE_ACCOUNTS = TextKey.of("jsc.settings.link.the_accounts", "The accounts on this computer");
    static final TextKey WHO_ELSE = TextKey.of("jsc.settings.link.who_else", "Who else may use it");
    static final TextKey THE_ADDRESS = TextKey.of("jsc.settings.link.the_address", "Address of this computer");
    static final TextKey SHARE_FOLDERS = TextKey.of("jsc.settings.link.share_folders", "Share folders");
    static final TextKey REMOTE_PROGRAMS = TextKey.of("jsc.settings.link.remote_programs", "Allow remote programs");
    static final TextKey CHANGE_THEME = TextKey.of("jsc.settings.link.change_theme", "Change the theme");
    static final TextKey CHANGE_WALLPAPER = TextKey.of("jsc.settings.link.change_wallpaper", "Change the wallpaper");
    static final TextKey ADJUST_DISPLAY = TextKey.of("jsc.settings.link.adjust_display", "Adjust the display");
    static final TextKey VOLUME_SOUNDS = TextKey.of("jsc.settings.link.volume_sounds", "Volume and the system sounds");
    static final TextKey HOURS = TextKey.of("jsc.settings.link.hours", "Choose 12 or 24 hours");
    static final TextKey UNINSTALL = TextKey.of("jsc.settings.link.uninstall", "Uninstall a program");
    static final TextKey OPTIMIZE = TextKey.of("jsc.settings.link.optimize", "Optimize visual display");
    static final TextKey PERSONALIZE = TextKey.of("jsc.settings.entry.personalize", "Personalize");
    static final TextKey ABOUT = TextKey.of("jsc.settings.entry.about", "About");
    static final TextKey ACCOUNTS = TextKey.of("jsc.settings.entry.accounts", "Accounts");
    static final TextKey PRIVACY = TextKey.of("jsc.settings.entry.privacy", "Privacy");
    static final TextKey DISPLAYS = TextKey.of("jsc.settings.entry.displays", "Displays");
    static final TextKey DISKS = TextKey.of("jsc.settings.entry.disks", "Disks");
    static final TextKey APPS = TextKey.of("jsc.settings.entry.apps", "Apps");
    static final TextKey SHARED = TextKey.of("jsc.settings.entry.sharing", "Sharing");
    static final TextKey DATE_AMP_TIME = TextKey.of("jsc.settings.entry.date_amp_time", "Date & Time");
    static final TextKey APPEARANCE_STYLE = TextKey.of("jsc.settings.group.appearance_style", "Appearance and Style");
    static final TextKey INPUT_OUTPUT = TextKey.of("jsc.settings.group.input_output", "Input and Output");
    static final TextKey DEVICES = TextKey.of("jsc.settings.group.devices", "Connected Devices");
    static final TextKey NETWORKING = TextKey.of("jsc.settings.group.networking", "Networking");
    static final TextKey PREFERENCES = TextKey.of("jsc.settings.group.preferences", "Preferences");
    static final TextKey HARDWARE = TextKey.of("jsc.settings.group.hardware", "Hardware");
    static final TextKey ADMINISTRATION = TextKey.of("jsc.settings.group.administration", "Administration");
    static final TextKey PERSONAL = TextKey.of("jsc.settings.group.personal", "Personal");
    static final TextKey INTERNET_NETWORK = TextKey.of("jsc.settings.group.internet_network", "Internet & Network");
    static final TextKey COLOURS_THEMES = TextKey.of("jsc.settings.entry.colours_themes", "Colors & Themes");
    static final TextKey GLOBAL_THEME = TextKey.of("jsc.settings.entry.global_theme", "Global Theme");
    static final TextKey CURSORS = TextKey.of("jsc.settings.entry.cursors", "Cursors");
    static final TextKey WALLPAPER = TextKey.of("jsc.settings.entry.wallpaper", "Wallpaper");
    static final TextKey DISPLAY_MONITOR = TextKey.of("jsc.settings.entry.display_monitor", "Display and Monitor");
    static final TextKey LINKS = TextKey.of("jsc.settings.entry.links", "Connections");
    static final TextKey UPDATES = TextKey.of("jsc.settings.entry.updates", "Updates");
    static final TextKey ABOUT_SYSTEM = TextKey.of("jsc.settings.entry.about_system", "About this System");
    static final TextKey THEMES = TextKey.of("jsc.settings.entry.themes", "Themes");
    static final TextKey BACKGROUNDS = TextKey.of("jsc.settings.entry.backgrounds", "Backgrounds");
    static final TextKey APPLICATIONS = TextKey.of("jsc.settings.entry.applications", "Applications");
    static final TextKey SYSTEM_INFO = TextKey.of("jsc.settings.entry.system_info", "System Info");
    static final TextKey LOGIN = TextKey.of("jsc.settings.entry.login", "Remote Login");
    static final TextKey DESKTOP = TextKey.of("jsc.settings.entry.desktop", "Desktop");
    static final TextKey STARTUP_DISK = TextKey.of("jsc.settings.entry.startup_disk", "Startup Disk");
    static final TextKey FILE_SHARING = TextKey.of("jsc.settings.entry.file_sharing", "File Sharing");
    static final TextKey MONITORS = TextKey.of("jsc.settings.entry.monitors", "Monitors");
    static final TextKey MULTIPLE_USERS = TextKey.of("jsc.settings.entry.multiple_users", "Multiple Users");
    static final TextKey TCP_IP = TextKey.of("jsc.settings.entry.tcp_ip", "TCP/IP");
    static final TextKey EXTENSIONS = TextKey.of("jsc.settings.entry.extensions", "Extensions Manager");
    static final TextKey WEB_SHARING = TextKey.of("jsc.settings.entry.web_sharing", "Web Sharing");
    static final TextKey SOFTWARE_UPDATE = TextKey.of("jsc.settings.entry.software_update", "Software Update");
    static final TextKey GENERAL = TextKey.of("jsc.settings.entry.general", "General");
    static final TextKey NETWORK_AND_INTERNET = TextKey.of("jsc.settings.entry.network_and_internet",
            "Network and internet");
    static final TextKey CONNECTED = TextKey.of("jsc.settings.entry.connected", "Connected devices");

    /** Frames 95's Control Panel: a folder of icons, each opening a sheet of tabs. */
    public static final SettingsOutline FRAMES_95 = plain(
            entry("programs", ADD_REMOVE, "programs", part(PROGRAMS)),
            entry("clock", DATE_SLASH_TIME, "clock", part(CLOCK)),
            entry("disks", DISK_DRIVES, "disks", part(STORAGE)),
            entry("display", DISPLAY.title(), "display", part(BACKGROUND), part(LOOK), part(EFFECTS),
                    part(DISPLAY, SETTINGS)),
            entry("firmware", FIRMWARE.title(), "firmware", part(FIRMWARE)),
            entry("network", NETWORK.title(), "network", part(NETWORK), part(ADDRESS, IDENTIFICATION),
                    part(SHARING, ACCESS_CONTROL)),
            entry("users", PASSWORDS, "users", part(USERS), part(REMOTE)),
            entry("sound", SOUNDS, "sound", part(SOUND)),
            entry("system", SYSTEM.title(), "system", part(SYSTEM), part(MEMORY)));

    /** Frames XP's, by category. */
    public static final SettingsOutline FRAMES_XP = plain(
            entry("look", APPEARANCE_THEMES, "look", part(LOOK, THEMES), part(BACKGROUND, DESKTOP), part(EFFECTS),
                    part(DISPLAY, SETTINGS)),
            entry("upkeep", PERFORMANCE, "disks", part(STORAGE), part(MEMORY), part(FIRMWARE)),
            entry("network", CONNECTIONS, "network", part(NETWORK), part(ADDRESS)),
            entry("users", USER_ACCOUNTS, "users", part(USERS), part(REMOTE)),
            entry("programs", ADD_OR_REMOVE, "programs", part(PROGRAMS)),
            entry("clock", DATE_AND_TIME, "clock", part(CLOCK)),
            entry("sound", SOUNDS_SPEECH, "sound", part(SOUND)),
            entry("sharing", SHARED_FOLDERS, "share", part(SHARING)),
            entry("system", SYSTEM.title(), "system", part(SYSTEM)));

    /** Frames 7's: a category with a link to each thing in it. */
    public static final SettingsOutline FRAMES_7 = plain(
            entry("system", SYSTEM_SECURITY, "system", part(SYSTEM, ABOUT_COMPUTER), part(STORAGE, LOOK_AFTER_DISKS),
                    part(MEMORY, SEE_MEMORY), part(FIRMWARE, TO_FIRMWARE)),
            entry("users", USER_ACCOUNTS, "users", part(USERS, THE_ACCOUNTS), part(REMOTE, WHO_ELSE)),
            entry("network", NETWORK_INTERNET, "network", part(ADDRESS, THE_ADDRESS), part(SHARING, SHARE_FOLDERS),
                    part(NETWORK, REMOTE_PROGRAMS)),
            entry("look", PERSONALIZATION, "look", part(LOOK, CHANGE_THEME), part(BACKGROUND, CHANGE_WALLPAPER)),
            entry("sound", HARDWARE_SOUND, "sound", part(DISPLAY, ADJUST_DISPLAY), part(SOUND, VOLUME_SOUNDS)),
            entry("clock", CLOCK.title(), "clock", part(CLOCK, HOURS)),
            entry("programs", PROGRAMS.title(), "programs", part(PROGRAMS, UNINSTALL)),
            entry("ease", EASE, "firmware", part(EFFECTS, OPTIMIZE)));

    /** Frames 10's: a list beside the page. */
    public static final SettingsOutline FRAMES_10 = plain(
            entry("display", DISPLAY.title(), "display", part(DISPLAY)),
            entry("sound", SOUND.title(), "sound", part(SOUND)),
            entry("storage", STORAGE.title(), "disks", part(STORAGE)),
            entry("address", ADDRESS.title(), "address", part(ADDRESS)),
            entry("network", NETWORK.title(), "network", part(NETWORK), part(SHARING)),
            entry("personalize", PERSONALIZE, "look", part(BACKGROUND), part(LOOK), part(EFFECTS), part(CLOCK)),
            entry("programs", PROGRAMS.title(), "programs", part(PROGRAMS)),
            entry("users", USERS.title(), "users", part(USERS), part(REMOTE)),
            entry("system", ABOUT, "system", part(SYSTEM), part(MEMORY), part(FIRMWARE)));

    /** Frames 11's: the same, whose Personalize is a preview, the themes and a row for each subject. */
    public static final SettingsOutline FRAMES_11 = plain(
            entry("system", SYSTEM.title(), "system", part(SYSTEM), part(MEMORY), part(FIRMWARE)),
            entry("network", NETWORK.title(), "network", part(NETWORK), part(SHARING)),
            entry("personalize", PERSONALIZE, "look", part(BACKGROUND), part(LOOK, COLOURS.title()), part(TASKBAR),
                    part(CLOCK), part(EFFECTS)),
            entry("programs", PROGRAMS.title(), "programs", part(PROGRAMS)),
            entry("users", USERS.title(), "users", part(USERS), part(REMOTE)),
            entry("display", DISPLAY.title(), "display", part(DISPLAY)),
            entry("sound", SOUND.title(), "sound", part(SOUND)),
            entry("storage", STORAGE.title(), "disks", part(STORAGE)),
            entry("address", ADDRESS.title(), "address", part(ADDRESS)));

    /** Frames 12's: under a home of cards, with the Autopilot's own page. */
    public static final SettingsOutline FRAMES_12 = plain(
            entry("system", SYSTEM.title(), "system", part(SYSTEM), part(DISPLAY), part(SOUND), part(STORAGE),
                    part(MEMORY), part(FIRMWARE)),
            entry("network", NETWORK.title(), "network", part(NETWORK), part(ADDRESS), part(SHARING)),
            entry("personalize", PERSONALIZE, "look", part(BACKGROUND), part(LOOK, COLOURS.title()), part(TASKBAR),
                    part(CLOCK), part(EFFECTS)),
            entry("programs", PROGRAMS.title(), "programs", part(PROGRAMS)),
            entry("users", ACCOUNTS, "users", part(USERS)),
            entry("autopilot", AUTOPILOT.title(), "autopilot", part(AUTOPILOT)),
            entry("privacy", PRIVACY, "privacy", part(REMOTE)),
            entry("updates", SettingsSubject.UPDATES.title(), "updates", part(SettingsSubject.UPDATES)));

    /** GNOME's: a plain list and the page in groups. */
    public static final SettingsOutline GNOME = plain(
            entry("network", NETWORK.title(), "network", part(NETWORK)),
            entry("address", ADDRESS.title(), "address", part(ADDRESS)),
            entry("display", DISPLAYS, "display", part(DISPLAY)),
            entry("look", LOOK.title(), "look", part(LOOK), part(COLOURS), part(BACKGROUND), part(EFFECTS)),
            entry("sound", SOUND.title(), "sound", part(SOUND)),
            entry("disks", DISKS, "disks", part(STORAGE)),
            entry("programs", APPS, "programs", part(PROGRAMS)),
            entry("sharing", SHARED, "share", part(SHARING), part(REMOTE)),
            entry("clock", DATE_AMP_TIME, "clock", part(CLOCK)),
            entry("users", USERS.title(), "users", part(USERS)),
            entry("system", SYSTEM.title(), "system", part(SYSTEM), part(MEMORY), part(FIRMWARE)));

    /** KDE's: subjects in groups, their parts in tabs, and Apply at the foot. */
    public static final SettingsOutline KDE = new SettingsOutline(List.of(
            group(APPEARANCE_STYLE,
                    entry("look", COLOURS_THEMES, "look", part(LOOK, GLOBAL_THEME), part(COLOURS), part(ICONS),
                            part(POINTER, CURSORS), part(PANEL), part(CLOCK)),
                    entry("background", WALLPAPER, "display", part(BACKGROUND))),
            group(INPUT_OUTPUT,
                    entry("display", DISPLAY_MONITOR, "display", part(DISPLAY), part(EFFECTS)),
                    entry("sound", SOUND.title(), "sound", part(SOUND))),
            group(DEVICES,
                    entry("disks", DISKS, "disks", part(STORAGE)),
                    entry("sharing", SHARED_FOLDERS, "share", part(SHARING))),
            group(NETWORKING,
                    entry("network", LINKS, "network", part(NETWORK)),
                    entry("address", ADDRESS.title(), "address", part(ADDRESS))),
            group(SYSTEM.title(),
                    entry("programs", UPDATES, "programs", part(PROGRAMS)),
                    entry("users", USERS.title(), "users", part(USERS), part(REMOTE)),
                    entry("system", ABOUT_SYSTEM, "system", part(SYSTEM), part(MEMORY), part(FIRMWARE)))));

    /** Cinnamon's: every icon on one page. */
    public static final SettingsOutline CINNAMON = new SettingsOutline(List.of(
            group(LOOK.title(),
                    entry("look", THEMES, "look", part(LOOK, THEMES), part(COLOURS, SETTINGS)),
                    entry("background", BACKGROUNDS, "display", part(BACKGROUND)),
                    entry("effects", EFFECTS.title(), "firmware", part(EFFECTS)),
                    entry("clock", DATE_AND_TIME, "clock", part(CLOCK))),
            group(PREFERENCES,
                    entry("users", ACCOUNTS, "users", part(USERS)),
                    entry("programs", APPLICATIONS, "programs", part(PROGRAMS)),
                    entry("sharing", SHARED_FOLDERS, "share", part(SHARING)),
                    entry("address", ADDRESS.title(), "address", part(ADDRESS))),
            group(HARDWARE,
                    entry("display", DISPLAY.title(), "display", part(DISPLAY)),
                    entry("sound", SOUND.title(), "sound", part(SOUND)),
                    entry("network", NETWORK.title(), "network", part(NETWORK)),
                    entry("disks", DISKS, "disks", part(STORAGE)),
                    entry("system", SYSTEM_INFO, "system", part(SYSTEM), part(MEMORY))),
            group(ADMINISTRATION,
                    entry("remote", LOGIN, "users", part(REMOTE)),
                    entry("firmware", FIRMWARE.title(), "firmware", part(FIRMWARE)))));

    /** Quince OS 9's control panels, each its own window. */
    public static final SettingsOutline QUINCE_9 = plain(
            entry("look", LOOK.title(), "look", part(LOOK), part(BACKGROUND, DESKTOP)),
            entry("clock", DATE_AMP_TIME, "clock", part(CLOCK)),
            entry("disks", STARTUP_DISK, "disks", part(STORAGE), part(FIRMWARE)),
            entry("sharing", FILE_SHARING, "share", part(SHARING)),
            entry("memory", MEMORY.title(), "system", part(MEMORY), part(SYSTEM)),
            entry("display", MONITORS, "display", part(DISPLAY)),
            entry("users", MULTIPLE_USERS, "users", part(USERS), part(REMOTE)),
            entry("address", TCP_IP, "address", part(ADDRESS)),
            entry("sound", SOUND.title(), "sound", part(SOUND)),
            entry("programs", EXTENSIONS, "programs", part(PROGRAMS)),
            entry("network", WEB_SHARING, "network", part(NETWORK)));

    /** Quince OS X's: the icons in their rows. */
    public static final SettingsOutline QUINCE_X = new SettingsOutline(List.of(
            group(PERSONAL,
                    entry("look", LOOK.title(), "look", part(LOOK)),
                    entry("background", DESKTOP, "display", part(BACKGROUND)),
                    entry("clock", DATE_AMP_TIME, "clock", part(CLOCK))),
            group(HARDWARE,
                    entry("display", DISPLAYS, "display", part(DISPLAY)),
                    entry("sound", SOUND.title(), "sound", part(SOUND)),
                    entry("disks", DISKS, "disks", part(STORAGE)),
                    entry("memory", MEMORY.title(), "firmware", part(MEMORY))),
            group(INTERNET_NETWORK,
                    entry("network", NETWORK.title(), "network", part(NETWORK)),
                    entry("address", TCP_IP, "address", part(ADDRESS)),
                    entry("sharing", SHARED, "share", part(SHARING), part(REMOTE))),
            group(SYSTEM.title(),
                    entry("users", ACCOUNTS, "users", part(USERS)),
                    entry("programs", SOFTWARE_UPDATE, "programs", part(PROGRAMS)),
                    entry("system", STARTUP_DISK, "system", part(SYSTEM), part(FIRMWARE)))));

    /** quinceOS's: the coloured list and the white groups. */
    public static final SettingsOutline QUINCE_OS = new SettingsOutline(List.of(
            group(null,
                    entry("network", NETWORK.title(), "network", part(NETWORK)),
                    entry("address", ADDRESS.title(), "address", part(ADDRESS)),
                    entry("sharing", SHARED, "share", part(SHARING), part(REMOTE))),
            group(null,
                    entry("sound", SOUND.title(), "sound", part(SOUND))),
            group(null,
                    entry("system", GENERAL, "system", part(SYSTEM), part(CLOCK), part(FIRMWARE)),
                    entry("look", LOOK.title(), "look", part(LOOK), part(BACKGROUND)),
                    entry("display", DISPLAYS, "display", part(DISPLAY))),
            group(null,
                    entry("programs", SOFTWARE_UPDATE, "programs", part(PROGRAMS)),
                    entry("disks", STORAGE.title(), "disks", part(STORAGE), part(MEMORY)),
                    entry("users", USERS.title(), "users", part(USERS)))));

    /** Droidix's: what each entry holds told under its name. */
    public static final SettingsOutline DROIDIX = plain(
            entry("network", NETWORK_AND_INTERNET, "network", part(NETWORK), part(ADDRESS), part(SHARING)),
            entry("devices", CONNECTED, "share", part(PHONE)),
            entry("programs", APPS, "programs", part(PROGRAMS)),
            entry("display", DISPLAY.title(), "display", part(BACKGROUND), part(COLOURS), part(DESK), part(DISPLAY)),
            entry("sound", SOUND.title(), "sound", part(SOUND)),
            entry("storage", STORAGE.title(), "disks", part(STORAGE), part(MEMORY)),
            entry("users", ACCOUNTS, "users", part(USERS), part(REMOTE)),
            entry("system", SYSTEM.title(), "system", part(SYSTEM), part(CLOCK), part(FIRMWARE)));

    /** ChromoOS's, its own page last. */
    public static final SettingsOutline CHROMO = plain(
            entry("network", NETWORK.title(), "network", part(NETWORK), part(ADDRESS), part(SHARING)),
            entry("devices", CONNECTED, "display", part(DISPLAY), part(SOUND), part(STORAGE)),
            entry("personalize", PERSONALIZE, "look", part(BACKGROUND), part(LOOK), part(CLOCK)),
            entry("programs", APPS, "programs", part(PROGRAMS)),
            entry("users", ACCOUNTS, "users", part(USERS), part(REMOTE)),
            entry("system", SYSTEM.title(), "system", part(SYSTEM), part(MEMORY), part(FIRMWARE)),
            entry("about", ABOUT_CHROMO.title(), "system", part(ABOUT_CHROMO)));

    /** What a desktop somebody wrote, or an X one with nothing of its own, has. */
    public static final SettingsOutline PLAIN = plain(
            entry("look", PERSONALIZE, "look", part(BACKGROUND), part(LOOK), part(CLOCK)),
            entry("display", DISPLAY.title(), "display", part(DISPLAY)),
            entry("sound", SOUND.title(), "sound", part(SOUND)),
            entry("network", NETWORK.title(), "network", part(NETWORK), part(SHARING)),
            entry("address", ADDRESS.title(), "address", part(ADDRESS)),
            entry("disks", STORAGE.title(), "disks", part(STORAGE)),
            entry("programs", PROGRAMS.title(), "programs", part(PROGRAMS)),
            entry("users", USERS.title(), "users", part(USERS), part(REMOTE)),
            entry("system", SYSTEM.title(), "system", part(SYSTEM), part(MEMORY), part(FIRMWARE)));

    /** Every one there is, for whatever checks them all. */
    public static final List<SettingsOutline> ALL = List.of(FRAMES_95, FRAMES_XP, FRAMES_7, FRAMES_10, FRAMES_11,
            FRAMES_12, GNOME, KDE, CINNAMON, QUINCE_9, QUINCE_X, QUINCE_OS, DROIDIX, CHROMO, PLAIN);

    /* What only some systems have to set: the pieces of a Unix theme, a taskbar's place, a phone, an assistant. */
    private static final Set<SettingsSubject> OWN_TO_SOME = EnumSet.of(COLOURS, ICONS, PANEL, POINTER, TASKBAR, EFFECTS,
            DESK, PHONE, AUTOPILOT, SettingsSubject.UPDATES, ABOUT_CHROMO, LOOK);

    public SettingsOutline {
        groups = List.copyOf(groups);
    }

    /** What every system lets its owner set, whatever it looks like. */
    public static Set<SettingsSubject> everywhere() {
        return EnumSet.complementOf(EnumSet.copyOf(OWN_TO_SOME));
    }

    /** The outline of a desktop: of its panel's kind, or of its own where two share one. */
    public static SettingsOutline of(final String desktopPath, final PanelStyle style) {
        return switch (style) {
            case FRAMES_95 -> FRAMES_95;
            case FRAMES_XP -> FRAMES_XP;
            case FRAMES_7 -> FRAMES_7;
            case FRAMES_10 -> FRAMES_10;
            case FRAMES_11 -> desktopPath.equals("frames_12") ? FRAMES_12 : FRAMES_11;
            case GNOME -> GNOME;
            case KDE -> KDE;
            case CINNAMON -> CINNAMON;
            case QUINCE_CLASSIC -> QUINCE_9;
            case QUINCE_X -> desktopPath.startsWith("quinceos") ? QUINCE_OS : QUINCE_X;
            case DROIDIX -> DROIDIX;
            case CHROMO -> CHROMO;
            case CDE, OPEN_LOOK, CTWM, PLAYER -> PLAIN;
        };
    }

    /** Every entry, group after group. */
    public List<Entry> entries() {
        return this.groups.stream().flatMap(one -> one.entries().stream()).toList();
    }

    /** The entry a subject is under, or null where the system has none of it. */
    @Nullable
    public Entry holding(final SettingsSubject subject) {
        for (final Entry entry : this.entries()) {
            if (entry.indexOf(subject) >= 0) {
                return entry;
            }
        }
        return null;
    }

    private static SettingsOutline plain(final Entry... entries) {
        return new SettingsOutline(List.of(group(null, entries)));
    }

    private static Group group(@Nullable final TextKey name, final Entry... entries) {
        return new Group(name, List.of(entries));
    }

    private static Entry entry(final String id, final TextKey name, final String icon, final Part... parts) {
        return new Entry(id, name, icon, List.of(parts));
    }

    private static Part part(final SettingsSubject subject) {
        return new Part(subject, subject.title());
    }

    private static Part part(final SettingsSubject subject, final TextKey name) {
        return new Part(subject, name);
    }

    /** Some entries under a name, or under none. */
    public record Group(@Nullable TextKey name, List<Entry> entries) {

        public Group {
            entries = List.copyOf(entries);
        }
    }

    /**
     * One thing to open.
     *
     * @param id    what it is known by
     * @param name  what the system calls it
     * @param icon  its picture, under {@code textures/gui/setting}
     * @param parts what is set in it, each a tab, a section or a link of it by the system's hand
     */
    public record Entry(String id, TextKey name, String icon, List<Part> parts) {

        public Entry {
            parts = List.copyOf(parts);
        }

        /** Which of its parts a subject is, or -1. */
        public int indexOf(final SettingsSubject subject) {
            for (int i = 0; i < this.parts.size(); i++) {
                if (this.parts.get(i).subject() == subject) {
                    return i;
                }
            }
            return -1;
        }
    }

    /** One subject as an entry names it. */
    public record Part(SettingsSubject subject, TextKey name) {
    }
}
