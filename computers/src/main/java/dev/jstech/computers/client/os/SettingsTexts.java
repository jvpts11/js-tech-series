/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/**
 * What the Settings window says: its pages, their headings and captions, and every button and value it shows.
 * The machine's, the systems', the disks', the folders' and the programs' names are data, and so are sizes and
 * paths. Kept apart from the window so the language generator can read it on a server too, where windows do not
 * exist.
 */
@TextHolder
final class SettingsTexts {

    // The pages.
    static final TextKey PERSONALIZE = TextKey.of("jsc.settings.personalize", "Personalize");
    static final TextKey SYSTEM = TextKey.of("jsc.settings.system", "System");
    static final TextKey NETWORK = TextKey.of("jsc.settings.network", "Network");
    static final TextKey STORAGE = TextKey.of("jsc.settings.storage", "Storage");
    static final TextKey DISPLAY = TextKey.of("jsc.settings.display", "Display");
    static final TextKey SOUND = TextKey.of("jsc.settings.sound", "Sound");
    static final TextKey LOADING = TextKey.of("jsc.settings.loading", "Loading...");
    // The home Frames 7 and 10 open on: 7's Control Panel by category, 10's grid of pages.
    static final TextKey HOME = TextKey.of("jsc.settings.home", "Home");
    static final TextKey ADJUST_SETTINGS = TextKey.of("jsc.settings.adjust_settings",
            "Adjust your computer's settings");
    static final TextKey VIEW_BY = TextKey.of("jsc.settings.view_by", "View by:");
    static final TextKey BY_CATEGORY = TextKey.of("jsc.settings.by_category", "Category");
    static final TextKey BY_ICONS = TextKey.of("jsc.settings.by_icons", "Large icons");
    static final TextKey FRAMES_SETTINGS = TextKey.of("jsc.settings.frames_settings", "Frames Settings");
    static final TextKey SYSTEM_ABOUT = TextKey.of("jsc.settings.system_about",
            "Computer name, processor, memory, graphics");
    static final TextKey DISPLAY_ABOUT = TextKey.of("jsc.settings.display_about",
            "Brightness, scale, the linked monitor");
    static final TextKey SOUND_ABOUT = TextKey.of("jsc.settings.sound_about", "Volume and the system sounds");
    static final TextKey NETWORK_ABOUT = TextKey.of("jsc.settings.network_about",
            "Public share, shared folders, remote programs");
    static final TextKey PERSONALIZE_ABOUT = TextKey.of("jsc.settings.personalize_about",
            "Wallpaper, accent, theme, clock, dark mode");
    static final TextKey STORAGE_ABOUT = TextKey.of("jsc.settings.storage_about", "Disks and the system disk");
    static final TextKey PROGRAMS_ABOUT = TextKey.of("jsc.settings.programs_about", "Installed programs, uninstall");
    static final TextKey USERS_ABOUT = TextKey.of("jsc.settings.users_about", "The accounts on this computer");
    static final TextKey ADDRESS_ABOUT = TextKey.of("jsc.settings.address_about", "Its address and its names");
    // What a row of Frames 11's Personalize says under its name.
    static final TextKey BACKGROUND_TOLD = TextKey.of("jsc.settings.background.told", "A picture or a plain color");
    static final TextKey COLOURS_TOLD = TextKey.of("jsc.settings.colours.told", "Accent, light or dark");
    static final TextKey EFFECTS_TOLD = TextKey.of("jsc.settings.effects.told", "Transparency, animations");
    // The menus of the folders of icons.
    static final TextKey UNDO = TextKey.of("jsc.settings.menu.undo", "Undo");
    static final TextKey STATUS_BAR = TextKey.of("jsc.settings.menu.status_bar", "Status Bar");
    static final TextKey ADDRESS_LABEL = TextKey.of("jsc.settings.address_label", "Address");

    // Users: the accounts, and who uses the screen from another computer.
    static final TextKey SIGNED_IN = TextKey.of("jsc.settings.users.signed_in", "Signed in");
    static final TextKey ACCOUNT = TextKey.of("jsc.settings.users.account", "Account");
    static final TextKey SYSTEM_ACCOUNT = TextKey.of("jsc.settings.users.system_account", "System's");
    static final TextKey NOBODY_ELSE = TextKey.of("jsc.settings.users.nobody_else",
            "Nobody may use this screen from another computer.");
    static final TextKey ANYONE_ELSE = TextKey.of("jsc.settings.users.anyone_else",
            "Anyone on the network may use this screen.");
    static final TextKey ONLY_THESE = TextKey.of("jsc.settings.users.only_these",
            "Only these may use this screen: %s.");
    static final TextKey VNC_TOO = TextKey.of("jsc.settings.users.vnc_too", "VNC viewers may share it too.");
    static final TextKey USING_NOW = TextKey.of("jsc.settings.users.using_now", "On it now");
    static final TextKey NOBODY_NOW = TextKey.of("jsc.settings.users.nobody_now", "Nobody from another computer.");
    static final TextKey SET_IN = TextKey.of("jsc.settings.users.set_in", "Set in %s.");

    // Personalize.
    static final TextKey WALLPAPER = TextKey.of("jsc.settings.wallpaper", "Wallpaper");
    static final TextKey ACCENT = TextKey.of("jsc.settings.accent", "Accent");
    static final TextKey THEME = TextKey.of("jsc.settings.theme", "Theme");
    static final TextKey CLOCK = TextKey.of("jsc.settings.clock", "Clock");
    static final TextKey HOUR_24 = TextKey.of("jsc.settings.hour_24", "24-hour");
    static final TextKey HOUR_12 = TextKey.of("jsc.settings.hour_12", "12-hour");
    static final TextKey TASKBAR = TextKey.of("jsc.settings.taskbar", "Taskbar");
    static final TextKey CENTER = TextKey.of("jsc.settings.center", "Center");
    static final TextKey LEFT = TextKey.of("jsc.settings.left", "Left");
    static final TextKey LIGHT = TextKey.of("jsc.settings.light", "Light");
    static final TextKey DARK = TextKey.of("jsc.settings.dark", "Dark");

    // System.
    static final TextKey COMPUTER_NAME = TextKey.of("jsc.settings.computer_name", "Computer name");
    static final TextKey UNNAMED = TextKey.of("jsc.settings.unnamed", "(unnamed)");
    static final TextKey ABOUT = TextKey.of("jsc.settings.about", "About");
    static final TextKey PROCESSOR = TextKey.of("jsc.settings.processor", "Processor");
    static final TextKey PROCESSOR_VALUE = TextKey.of("jsc.settings.processor_value", "%s - %s MHz");
    static final TextKey MEMORY = TextKey.of("jsc.settings.memory", "Memory");
    static final TextKey MEGABYTES = TextKey.of("jsc.settings.megabytes", "%s MB");
    static final TextKey GRAPHICS = TextKey.of("jsc.settings.graphics", "Graphics");
    static final TextKey VRAM = TextKey.of("jsc.settings.vram", "%s MB VRAM");
    static final TextKey PLATFORM = TextKey.of("jsc.settings.platform", "Platform");
    // The machine's facts, which This PC's window held before This PC became the explorer's.
    static final TextKey DEVICE_SPECS = TextKey.of("jsc.settings.device_specs", "Device specifications");
    static final TextKey BOARD = TextKey.of("jsc.settings.board", "Board");
    static final TextKey SYSTEM_TYPE = TextKey.of("jsc.settings.system_type", "System type");
    static final TextKey INSTALLED_MEMORY = TextKey.of("jsc.settings.installed_memory", "Installed memory");
    static final TextKey POWER_SUPPLY = TextKey.of("jsc.settings.power_supply", "Power supply");
    static final TextKey PERIPHERALS = TextKey.of("jsc.settings.peripherals", "Peripherals");
    static final TextKey SYSTEM_SPECS = TextKey.of("jsc.settings.system_specs", "%s specifications");
    static final TextKey EDITION = TextKey.of("jsc.settings.edition", "Edition");
    static final TextKey BUILD = TextKey.of("jsc.settings.build", "Build");
    static final TextKey RESTART_TO_FIRMWARE = TextKey.of("jsc.settings.restart_to_firmware", "Restart to firmware");
    // Frames 7's rating of the machine, its base score and the five it is the lowest of.
    static final TextKey RATING = TextKey.of("jsc.settings.rating", "Rating");
    static final TextKey PROCESSOR_SCORE = TextKey.of("jsc.settings.processor_score", "Processor %s");
    static final TextKey MEMORY_SCORE = TextKey.of("jsc.settings.memory_score", "Memory %s");
    static final TextKey DISK_SCORE = TextKey.of("jsc.settings.disk_score", "Disk %s");
    static final TextKey GRAPHICS_SCORE = TextKey.of("jsc.settings.graphics_score", "Graphics %s");
    static final TextKey GAMING_SCORE = TextKey.of("jsc.settings.gaming_score", "Gaming %s");

    // Network.
    static final TextKey PUBLIC_SHARE = TextKey.of("jsc.settings.public_share", "System disk public share");
    static final TextKey READ = TextKey.of("jsc.settings.read", "read");
    static final TextKey WRITE = TextKey.of("jsc.settings.write", "write");
    static final TextKey REMOVE = TextKey.of("jsc.settings.remove", "Remove");
    static final TextKey SHARE_HINT = TextKey.of("jsc.settings.share_hint", "folder to share, as C:\\pub");
    static final TextKey SHARE_READ_ONLY = TextKey.of("jsc.settings.share_read_only", "Share read-only");
    static final TextKey SHARE_FOR_WRITING = TextKey.of("jsc.settings.share_for_writing", "Share for writing");
    static final TextKey REACHED_AS = TextKey.of("jsc.settings.reached_as", "Others reach it as \\\\%s\\<share>,");
    static final TextKey CC_REACHES_AS = TextKey.of("jsc.settings.cc_reaches_as", "CC computers as /jsc/%s/<share>.");
    // The Address page: the computer's addresses, from the Mainframe or fixed by hand.
    static final TextKey KNOWN_AS = TextKey.of("jsc.settings.address.known_as", "On the network as");
    // The System page's names: the full one the network resolves, and the rename of both, as Frames 10 offers it.
    static final TextKey RENAME_PC = TextKey.of("jsc.settings.rename_pc", "Rename this PC");
    static final TextKey NO_ADDRESS = TextKey.of("jsc.settings.address.none", "On no network: no address.");
    static final TextKey IPV4 = TextKey.of("jsc.settings.address.ipv4", "IPv4");
    static final TextKey FROM_MAINFRAME = TextKey.of("jsc.settings.address.from_mainframe", "From the Mainframe");
    static final TextKey FIXED_ADDRESS = TextKey.of("jsc.settings.address.fixed", "Fixed address");
    static final TextKey IP_ADDRESS = TextKey.of("jsc.settings.address.ip", "Address");
    static final TextKey PREFIX = TextKey.of("jsc.settings.address.prefix", "Prefix");
    static final TextKey GATEWAY = TextKey.of("jsc.settings.address.gateway", "Gateway");
    static final TextKey DNS_SERVER = TextKey.of("jsc.settings.address.dns", "DNS");
    static final TextKey RENEWS_DAYS = TextKey.of("jsc.settings.address.renews_days",
            "Leased by the Mainframe, renews in %s days.");
    static final TextKey RENEWS_DAY = TextKey.of("jsc.settings.address.renews_day",
            "Leased by the Mainframe, renews in a day.");
    static final TextKey RENEWS_HOURS = TextKey.of("jsc.settings.address.renews_hours",
            "Leased by the Mainframe, renews in %s hours.");
    static final TextKey RENEWS_SOON = TextKey.of("jsc.settings.address.renews_soon",
            "Leased by the Mainframe, renews within the hour.");
    static final TextKey FIXED_LINE = TextKey.of("jsc.settings.address.fixed_line",
            "Fixed: the Mainframe keeps %s for it.");
    static final TextKey RESERVED_LINE = TextKey.of("jsc.settings.address.reserved", "The network's own address.");
    static final TextKey IPV6 = TextKey.of("jsc.settings.address.ipv6", "IPv6");
    static final TextKey IPV6_SELF = TextKey.of("jsc.settings.address.ipv6_self",
            "made by this computer, reached from anywhere, its firewall permitting");
    static final TextKey NO_IPV6 = TextKey.of("jsc.settings.address.no_ipv6", "This system has no IPv6.");
    static final TextKey APPLY = TextKey.of("jsc.settings.address.apply", "Apply");
    static final TextKey REMOTE_PROGRAMS = TextKey.of("jsc.settings.remote_programs", "Remote programs");
    static final TextKey REMOTE_DESKTOP = TextKey.of("jsc.settings.remote_desktop", "Remote Desktop...");

    // Storage, Display and Programs.
    static final TextKey SYSTEM_DISK = TextKey.of("jsc.settings.system_disk", "%s  [sys]");
    static final TextKey NO_DISKS = TextKey.of("jsc.settings.no_disks", "No disks installed");
    static final TextKey BRIGHTNESS = TextKey.of("jsc.settings.brightness", "Brightness");
    static final TextKey SCALE = TextKey.of("jsc.settings.scale", "Scale");
    static final TextKey PERCENT = TextKey.of("jsc.settings.percent", "%s%%");
    static final TextKey NO_PROGRAMS = TextKey.of("jsc.settings.no_programs", "No programs installed");
    static final TextKey UNINSTALL = TextKey.of("jsc.settings.uninstall", "Uninstall");
    // A program the Mirror has newer: the button that installs it, the line under its name, and the count above.
    static final TextKey UPDATE = TextKey.of("jsc.settings.update", "Update");
    static final TextKey UPDATE_AVAILABLE = TextKey.of("jsc.settings.update_available",
            "update available: %s (installed %s)");
    static final TextKey UPDATES_ONE = TextKey.of("jsc.settings.updates_one", "%s update on the Mirror");
    static final TextKey UPDATES_MANY = TextKey.of("jsc.settings.updates_many", "%s updates on the Mirror");

    // Sound.
    static final TextKey VOLUME = TextKey.of("jsc.settings.volume", "Volume");
    static final TextKey MUTE = TextKey.of("jsc.settings.mute", "Mute");
    static final TextKey ON = TextKey.of("jsc.settings.on", "On");
    static final TextKey OFF = TextKey.of("jsc.settings.off", "Off");
    static final TextKey OUTPUT = TextKey.of("jsc.settings.output", "Output");
    static final TextKey OUTPUT_MONITOR = TextKey.of("jsc.settings.output_monitor", "Monitor");
    static final TextKey OUTPUT_SPEAKERS = TextKey.of("jsc.settings.output_speakers", "Speakers");
    static final TextKey OUTPUT_BOTH = TextKey.of("jsc.settings.output_both", "Both");
    static final TextKey SOUND_HARDWARE = TextKey.of("jsc.settings.sound_hardware", "Sound hardware");
    static final TextKey NO_SOUND_HARDWARE = TextKey.of("jsc.settings.no_sound_hardware", "No sound hardware");
    static final TextKey SPEAKERS = TextKey.of("jsc.settings.speakers", "Speakers");
    static final TextKey NO_SPEAKERS = TextKey.of("jsc.settings.no_speakers", "No speakers linked");
    /** A speaker nobody has named yet, the way its own screen calls it. */
    static final TextKey UNNAMED_SPEAKER = TextKey.of("jsc.settings.unnamed_speaker", "Speaker");
    static final TextKey SIDE_LEFT = TextKey.of("jsc.settings.side_left", "Left");
    static final TextKey SIDE_RIGHT = TextKey.of("jsc.settings.side_right", "Right");
    static final TextKey SIDE_BOTH = TextKey.of("jsc.settings.side_both", "Both sides");
    static final TextKey TEST = TextKey.of("jsc.settings.test", "Test");
    static final TextKey TEST_NAME = TextKey.of("jsc.settings.test_name", "Play the system's sound");

    // The ways to the pages, each system's.
    static final TextKey TITLE = TextKey.of("jsc.settings.title", "Settings");
    static final TextKey FIND = TextKey.of("jsc.settings.find", "Find a setting");
    static final TextKey LOCAL_ACCOUNT = TextKey.of("jsc.settings.local_account", "Local account");
    static final TextKey PICK_THEME = TextKey.of("jsc.settings.pick_theme", "Pick a theme");
    static final TextKey SOME = TextKey.of("jsc.settings.some", "Some off");
    static final TextKey PICTURE = TextKey.of("jsc.settings.picture", "Picture");
    static final TextKey UP_TO_DATE = TextKey.of("jsc.settings.up_to_date", "Every program is up to date");
    static final TextKey RENAME = TextKey.of("jsc.settings.rename", "Rename");
    static final TextKey RESET = TextKey.of("jsc.settings.reset", "Reset");
    static final TextKey OK = TextKey.of("jsc.settings.ok", "OK");
    static final TextKey CANCEL = TextKey.of("jsc.settings.cancel", "Cancel");
    static final TextKey SHOW_ALL = TextKey.of("jsc.settings.show_all", "Show All");
    static final TextKey NAME_AND_SYSTEM = TextKey.of("jsc.settings.name_and_system", "%s, %s");
    static final TextKey CONTROL_PANEL_TITLE = TextKey.of("jsc.settings.control_panel", "Control Panel");
    static final TextKey CONTROL_HOME = TextKey.of("jsc.settings.control_home", "Control Panel Home");
    static final TextKey CONTROL_PANELS = TextKey.of("jsc.settings.control_panels", "Control Panels");
    static final TextKey CONTROL_PANEL = TextKey.of("jsc.settings.a_control_panel", "control panel");
    static final TextKey COLUMN_NAME = TextKey.of("jsc.settings.column.name", "Name");
    static final TextKey COLUMN_KIND = TextKey.of("jsc.settings.column.kind", "Kind");
    static final TextKey OBJECTS = TextKey.of("jsc.settings.objects", "%s object(s)");
    static final TextKey CHANGES = TextKey.of("jsc.settings.changes", "Changes settings for: %s");
    static final TextKey PROPERTIES_OF = TextKey.of("jsc.settings.properties_of", "%s Properties");
    static final TextKey CATEGORY_VIEW = TextKey.of("jsc.settings.category_view", "Switch to Category View");
    static final TextKey CLASSIC_VIEW = TextKey.of("jsc.settings.classic_view", "Switch to Classic View");
    static final TextKey SEE_ALSO = TextKey.of("jsc.settings.see_also", "See Also");
    static final TextKey FRAMES_UPDATE = TextKey.of("jsc.settings.frames_update", "Frames Update");
    static final TextKey HELP = TextKey.of("jsc.settings.help", "Help and Support");
    static final TextKey OTHER_OPTIONS = TextKey.of("jsc.settings.other_options", "Other Options");
    static final TextKey PICK_CATEGORY = TextKey.of("jsc.settings.pick_category", "Pick a category");
    static final TextKey PATTERN = TextKey.of("jsc.settings.pattern", "Pattern");
    static final TextKey PATTERNS = TextKey.of("jsc.settings.patterns", "Patterns");
    static final TextKey PICTURES = TextKey.of("jsc.settings.pictures", "Pictures");
    static final TextKey BACKGROUND_PICTURE = TextKey.of("jsc.settings.background_picture", "Background picture");
    static final TextKey NO_WALL = TextKey.of("jsc.settings.no_wall", "(None)");

    // How it looks.
    static final TextKey THEME_SYSTEM = TextKey.of("jsc.settings.theme.system", "System");
    static final TextKey THEME_OCEAN = TextKey.of("jsc.settings.theme.ocean", "Ocean");
    static final TextKey THEME_SLATE = TextKey.of("jsc.settings.theme.slate", "Slate");
    static final TextKey THEME_TOLD = TextKey.of("jsc.settings.theme.told",
            "An accent and a wallpaper that go together");
    static final TextKey DARK_MODE = TextKey.of("jsc.settings.dark_mode", "Dark mode");
    static final TextKey DARK_TOLD = TextKey.of("jsc.settings.dark_mode.told", "Windows and the taskbar go dark");
    static final TextKey TASKBAR_TOLD = TextKey.of("jsc.settings.taskbar.told", "Where its buttons stand");
    static final TextKey CLOCK_TOLD = TextKey.of("jsc.settings.clock.told", "How the hour is written");
    static final TextKey POWER_MODE = TextKey.of("jsc.settings.power_mode", "Power mode");
    static final TextKey POWER_MODE_TOLD = TextKey.of("jsc.settings.power_mode.told",
            "How fast the notebook works, and so how long its battery lasts");
    static final TextKey STYLE = TextKey.of("jsc.settings.style", "Style");
    static final TextKey AS_IT_CAME = TextKey.of("jsc.settings.as_it_came", "As it came");
    static final TextKey AS_THE_THEME = TextKey.of("jsc.settings.as_the_theme", "As the theme is");
    static final TextKey WITH_THE_THEME = TextKey.of("jsc.settings.with_the_theme", "With the theme");
    static final TextKey UNIX_THEME_TOLD = TextKey.of("jsc.settings.unix_theme.told",
            "Whose windows, icons and pointer");
    static final TextKey THEMES_NOTE = TextKey.of("jsc.settings.themes_note",
            "A theme brings its windows, icons, panel, pointer and wallpaper. The system's own look is one of them.");
    static final TextKey ICONS_TOLD = TextKey.of("jsc.settings.icons.told", "Icons");
    static final TextKey PANEL_TOLD = TextKey.of("jsc.settings.panel.told", "Panel and menu");
    static final TextKey POINTER_TOLD = TextKey.of("jsc.settings.pointer.told", "Pointer");
    static final TextKey GLASS_IS_DARK = TextKey.of("jsc.settings.glass_is_dark",
            "On this hardware the windows are glass, which is dark by day and by night.");
    static final TextKey FOLLOW_SUN = TextKey.of("jsc.settings.follow_sun", "Follow the sun");
    static final TextKey FOLLOW_SUN_TOLD = TextKey.of("jsc.settings.follow_sun.told", "Light by day, dark at dusk");
    static final TextKey WARM_TOLD = TextKey.of("jsc.settings.warm.told", "Takes the blue out of the screen's light");
    static final TextKey DARK_THEME = TextKey.of("jsc.settings.dark_theme", "Dark theme");
    static final TextKey DARK_THEME_TOLD = TextKey.of("jsc.settings.dark_theme.told", "On, off, or from dusk to dawn");
    static final TextKey AT_DUSK = TextKey.of("jsc.settings.at_dusk", "At dusk");
    static final TextKey BAR_OF_TASKS = TextKey.of("jsc.settings.bar_of_tasks", "Bar of tasks");
    static final TextKey BAR_TOLD = TextKey.of("jsc.settings.bar_of_tasks.told",
            "Off, it comes up when the pointer goes to the foot of the screen");
    static final TextKey WIDGETS = TextKey.of("jsc.settings.widgets", "Widgets on the desk");
    static final TextKey WIDGETS_TOLD = TextKey.of("jsc.settings.widgets.told",
            "The clock, the network, the crafting and the heat");
    static final TextKey OWN_PICTURES = TextKey.of("jsc.settings.own_pictures",
            "A picture drawn in Paint can hang there too.");
    static final TextKey ADD_PICTURE = TextKey.of("jsc.settings.add_picture", "Add Picture...");
    static final TextKey BROWSE = TextKey.of("jsc.settings.browse", "Browse...");
    static final TextKey PLACE_PICTURE = TextKey.of("jsc.settings.place_picture", "Place Picture...");
    static final TextKey REMOVE_PICTURE = TextKey.of("jsc.settings.remove_picture", "Remove Picture");
    static final TextKey YOUR_PICTURES = TextKey.of("jsc.settings.your_pictures", "Your pictures");
    static final TextKey DRAWINGS = TextKey.of("jsc.settings.drawings", "Pictures");
    static final TextKey ALL_WALLPAPERS = TextKey.of("jsc.settings.all_wallpapers", "All wallpapers");
    static final TextKey FIRST_LIGHT = TextKey.of("jsc.settings.first_light", "First light");
    static final TextKey MIDDAY = TextKey.of("jsc.settings.midday", "Midday");
    // Cinnamon's Themes.
    static final TextKey MIXED = TextKey.of("jsc.settings.mixed", "Mixed");
    static final TextKey COLOUR = TextKey.of("jsc.settings.colour", "Color");
    static final TextKey PART_AT_A_TIME = TextKey.of("jsc.settings.part_at_a_time", "Or one part at a time");
    static final TextKey PART_WINDOWS = TextKey.of("jsc.settings.part.windows", "Windows and apps");
    static final TextKey PART_PANEL = TextKey.of("jsc.settings.part.panel", "Panel and menu");
    static final TextKey CHANGES_AT_ONCE = TextKey.of("jsc.settings.changes_at_once",
            "Changes at once. The system's own look is one of them.");
    // Frames 10's Display.
    static final TextKey CHANGE_BRIGHTNESS = TextKey.of("jsc.settings.change_brightness", "Change brightness");
    static final TextKey SCALE_AND_LAYOUT = TextKey.of("jsc.settings.scale_and_layout", "Scale and layout");
    static final TextKey RELATED = TextKey.of("jsc.settings.related", "Related settings");
    static final TextKey GRAPHICS_CARD = TextKey.of("jsc.settings.graphics_card", "Graphics card");

    // What it is made of, and who uses it.
    static final TextKey SCALE_TOLD = TextKey.of("jsc.settings.scale.told", "How large text, windows and icons are");
    static final TextKey NO_VIDEO_DRIVER = TextKey.of("jsc.settings.no_video_driver",
            "The display driver is missing from the system's disk, so the desktop stays at its basic size and look. "
                    + "Installing the system over itself brings it back.");
    static final TextKey MONITOR_NAME = TextKey.of("jsc.settings.monitor_name", "Monitor");
    static final TextKey MONITOR_LINKED = TextKey.of("jsc.settings.monitor_linked", "Linked");
    static final TextKey USED_OF = TextKey.of("jsc.settings.used_of", "%s of %s");
    static final TextKey LINK_NAME = TextKey.of("jsc.settings.link_name", "Link");
    static final TextKey LINKED = TextKey.of("jsc.settings.linked", "On the network");
    static final TextKey UNLINKED = TextKey.of("jsc.settings.unlinked", "On no network");
    static final TextKey REMOTE_TOLD = TextKey.of("jsc.settings.remote_programs.told",
            "The network's other computers may start programs here");
    static final TextKey SHARE_ANOTHER = TextKey.of("jsc.settings.share_another", "Share a folder");
    static final TextKey NO_SHARES = TextKey.of("jsc.settings.no_shares", "No folder is shared.");
    static final TextKey FULL_NAME = TextKey.of("jsc.settings.full_name", "Full name");
    static final TextKey SET_BY = TextKey.of("jsc.settings.set_by", "%s, set by %s");
    static final TextKey UPDATE_ALL = TextKey.of("jsc.settings.update_all", "Update all");
    static final TextKey INSTALLED = TextKey.of("jsc.settings.installed", "%s installed");
    static final TextKey FIRMWARE_NAME = TextKey.of("jsc.settings.firmware_name", "Firmware setup");
    static final TextKey FIRMWARE_TOLD = TextKey.of("jsc.settings.firmware.told",
            "What the computer starts from, its clock and its parts");
    static final TextKey RESTART = TextKey.of("jsc.settings.restart", "Restart there");
    static final TextKey OPEN = TextKey.of("jsc.settings.open", "Open");
    static final TextKey PHONE_NAME = TextKey.of("jsc.settings.phone_name", "Your phone");
    static final TextKey PHONE_TOLD = TextKey.of("jsc.settings.phone.told",
            "Its messages, pictures and apps, here on the screen");
    static final TextKey PHONE_SHORT = TextKey.of("jsc.settings.phone.short", "Your phone");
    static final TextKey DISPLAY_SHORT = TextKey.of("jsc.settings.display.short", "Theme, wallpaper");
    static final TextKey AUTOPILOT_NPU = TextKey.of("jsc.settings.autopilot.npu", "Neural processor");
    static final TextKey TOPS = TextKey.of("jsc.settings.autopilot.tops", "%s TOPS");
    static final TextKey FULL_LOOK = TextKey.of("jsc.settings.autopilot.full_look", "Full look: NPU %s TOPS");
    static final TextKey NEEDS_TOPS = TextKey.of("jsc.settings.autopilot.needs_tops", "It needs an NPU of %s TOPS");
    static final TextKey AUTOPILOT_TOLD = TextKey.of("jsc.settings.autopilot.told",
            "Its box on the taskbar, and its answers");
    static final TextKey AUTOPILOT_NEEDS = TextKey.of("jsc.settings.autopilot.needs",
            "Autopilot needs a neural processor of %s TOPS or more, and this computer's gives fewer.");

    private SettingsTexts() {
    }
}
