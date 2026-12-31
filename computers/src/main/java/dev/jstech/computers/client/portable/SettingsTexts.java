/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** The words of the portables' settings and locks, in each system's own way of putting them. */
@TextHolder
final class SettingsTexts {

    static final TextKey TITLE = TextKey.of("jsc.mobile.settings.title", "Settings");
    static final TextKey SEARCH = TextKey.of("jsc.mobile.settings.search", "Search");
    static final TextKey NOTHING_FOUND = TextKey.of("jsc.mobile.settings.nothing_found", "No results");
    /* The entries of the first page. */
    static final TextKey WIFI = TextKey.of("jsc.mobile.settings.wifi", "Wi-Fi");
    static final TextKey CONNECTIONS = TextKey.of("jsc.mobile.settings.connections", "Connections");
    static final TextKey NOTIFICATIONS = TextKey.of("jsc.mobile.settings.notifications", "Notifications");
    static final TextKey SOUNDS = TextKey.of("jsc.mobile.settings.sounds", "Sounds");
    static final TextKey DISPLAY_AND_BRIGHTNESS = TextKey.of("jsc.mobile.settings.display_and_brightness",
            "Display & Brightness");
    static final TextKey DISPLAY = TextKey.of("jsc.mobile.settings.display", "Display");
    static final TextKey BACKLIGHT = TextKey.of("jsc.mobile.settings.backlight", "Backlight");
    static final TextKey WALLPAPER = TextKey.of("jsc.mobile.settings.wallpaper", "Wallpaper");
    static final TextKey PASSCODE = TextKey.of("jsc.mobile.settings.passcode", "Passcode");
    static final TextKey LOCK_SCREEN = TextKey.of("jsc.mobile.settings.lock_screen", "Lock screen");
    static final TextKey LOCK = TextKey.of("jsc.mobile.settings.lock", "Lock");
    static final TextKey BATTERY = TextKey.of("jsc.mobile.settings.battery", "Battery");
    static final TextKey POWER = TextKey.of("jsc.mobile.settings.power", "Power");
    static final TextKey PRIVACY = TextKey.of("jsc.mobile.settings.privacy", "Privacy");
    static final TextKey STORAGE = TextKey.of("jsc.mobile.settings.storage", "Storage");
    static final TextKey MEMORY = TextKey.of("jsc.mobile.settings.memory", "Memory");
    static final TextKey GENERAL = TextKey.of("jsc.mobile.settings.general", "General");
    static final TextKey GENERAL_MANAGEMENT = TextKey.of("jsc.mobile.settings.general_management",
            "General management");
    static final TextKey SYSTEM = TextKey.of("jsc.mobile.settings.system", "System");
    static final TextKey PERSONAL = TextKey.of("jsc.mobile.settings.personal", "Personal");
    static final TextKey LINKS = TextKey.of("jsc.mobile.settings.links", "Links");
    static final TextKey ABOUT = TextKey.of("jsc.mobile.settings.about", "About");
    static final TextKey ABOUT_DEVICE = TextKey.of("jsc.mobile.settings.about_device", "About device");
    static final TextKey DEVELOPER = TextKey.of("jsc.mobile.settings.developer", "Developer");
    static final TextKey DEVELOPER_OPTIONS = TextKey.of("jsc.mobile.settings.developer_options", "Developer options");
    /* Display. */
    static final TextKey BRIGHTNESS = TextKey.of("jsc.mobile.settings.brightness", "BRIGHTNESS");
    static final TextKey BRIGHTNESS_NOTE = TextKey.of("jsc.mobile.settings.brightness_note",
            "At full brightness the battery lasts about a fifth less.");
    static final TextKey DARK_MODE = TextKey.of("jsc.mobile.settings.dark_mode", "Dark mode");
    static final TextKey RAISE_TO_WAKE = TextKey.of("jsc.mobile.settings.raise_to_wake", "Raise to Wake");
    static final TextKey LIFT_TO_WAKE = TextKey.of("jsc.mobile.settings.lift_to_wake", "Lift to wake");
    static final TextKey TEXT_SIZE = TextKey.of("jsc.mobile.settings.text_size", "Text Size");
    static final TextKey FONT_SIZE = TextKey.of("jsc.mobile.settings.font_size", "Font size");
    static final TextKey BOLD_TEXT = TextKey.of("jsc.mobile.settings.bold_text", "Bold Text");
    static final TextKey SMALLER = TextKey.of("jsc.mobile.settings.smaller", "Smaller");
    static final TextKey NORMAL_SIZE = TextKey.of("jsc.mobile.settings.normal_size", "Normal");
    static final TextKey LARGER = TextKey.of("jsc.mobile.settings.larger", "Larger");
    static final TextKey SIZE_SAMPLE = TextKey.of("jsc.mobile.settings.size_sample",
            "Lists and pages read at this size.");
    static final TextKey THE_MAKERS = TextKey.of("jsc.mobile.settings.the_makers", "As it came");
    static final TextKey LOCK_AND_HOME = TextKey.of("jsc.mobile.settings.lock_and_home", "Lock Screen");
    static final TextKey A_PHOTO = TextKey.of("jsc.mobile.settings.a_photo", "A photo");
    static final TextKey CHOOSE_A_PHOTO = TextKey.of("jsc.mobile.settings.choose_a_photo", "CHOOSE A PHOTO");
    static final TextKey NO_PHOTOS = TextKey.of("jsc.mobile.settings.no_photos",
            "The gallery is empty: take a photo first.");
    /* Notifications and sounds. */
    static final TextKey FROM_THE_NETWORK = TextKey.of("jsc.mobile.settings.from_the_network", "Network alerts");
    static final TextKey NOTIFICATIONS_NOTE = TextKey.of("jsc.mobile.settings.notifications_note",
            "Which of the network's alerts reach this device is chosen in Alerts.");
    static final TextKey VOLUME = TextKey.of("jsc.mobile.settings.volume", "VOLUME");
    static final TextKey ALERT_SOUNDS = TextKey.of("jsc.mobile.settings.alert_sounds", "Alert sounds");
    static final TextKey KEY_CLICKS = TextKey.of("jsc.mobile.settings.key_clicks", "Keyboard clicks");
    /* The lock. */
    static final TextKey LOCK_NONE = TextKey.of("jsc.mobile.settings.lock_none", "None");
    static final TextKey LOCK_DIGITS_4 = TextKey.of("jsc.mobile.settings.lock_digits_4", "4 digits");
    static final TextKey LOCK_DIGITS_6 = TextKey.of("jsc.mobile.settings.lock_digits_6", "6 digits");
    static final TextKey LOCK_PATTERN = TextKey.of("jsc.mobile.settings.lock_pattern", "Pattern");
    static final TextKey LOCK_CHANGE = TextKey.of("jsc.mobile.settings.lock_change", "Change it");
    static final TextKey LOCK_NOTE = TextKey.of("jsc.mobile.settings.lock_note",
            "Whoever does not know it stays out, wherever the device is found.");
    static final TextKey ENTER_PASSCODE = TextKey.of("jsc.mobile.lock.enter_passcode", "Enter Passcode");
    static final TextKey ENTER_PIN = TextKey.of("jsc.mobile.lock.enter_pin", "Enter PIN");
    static final TextKey DRAW_PATTERN = TextKey.of("jsc.mobile.lock.draw_pattern", "Draw your pattern");
    static final TextKey PASSWORD = TextKey.of("jsc.mobile.lock.password", "Password:");
    static final TextKey ENTER_NEW = TextKey.of("jsc.mobile.lock.enter_new", "Enter the new one");
    static final TextKey ENTER_AGAIN = TextKey.of("jsc.mobile.lock.enter_again", "Enter it again");
    static final TextKey DID_NOT_MATCH = TextKey.of("jsc.mobile.lock.did_not_match", "They did not match");
    static final TextKey WRONG = TextKey.of("jsc.mobile.lock.wrong", "Wrong, try again");
    static final TextKey MORE_DOTS = TextKey.of("jsc.mobile.lock.more_dots", "Connect at least 4 dots");
    static final TextKey WAIT = TextKey.of("jsc.mobile.lock.wait", "Try again in %s s");
    static final TextKey EMERGENCY = TextKey.of("jsc.mobile.lock.emergency", "Emergency");
    static final TextKey BELONGS_TO = TextKey.of("jsc.mobile.lock.belongs_to", "This device belongs to");
    static final TextKey GIVE_IT_BACK = TextKey.of("jsc.mobile.lock.give_it_back", "Found it? Give it back to them.");
    static final TextKey CANCEL = TextKey.of("jsc.mobile.lock.cancel", "Cancel");
    static final TextKey FORGOT = TextKey.of("jsc.mobile.lock.forgot", "Forgot it?");
    static final TextKey CLEAR = TextKey.of("jsc.mobile.lock.clear", "Clear");
    /* Battery. */
    static final TextKey TIME_LEFT = TextKey.of("jsc.mobile.settings.time_left", "About %s left");
    static final TextKey LOW_POWER_MODE = TextKey.of("jsc.mobile.settings.low_power_mode", "Low Power Mode");
    static final TextKey POWER_SAVING = TextKey.of("jsc.mobile.settings.power_saving", "Power saving");
    static final TextKey LOW_POWER_NOTE = TextKey.of("jsc.mobile.settings.low_power_note",
            "The battery lasts longer: nothing moves and no app works in the background.");
    static final TextKey USED_SINCE_FULL = TextKey.of("jsc.mobile.settings.used_since_full", "SINCE IT WAS LAST FULL");
    static final TextKey NOTHING_USED = TextKey.of("jsc.mobile.settings.nothing_used", "Nothing yet");
    /* Privacy. */
    static final TextKey LOCATION = TextKey.of("jsc.mobile.settings.location", "Location");
    static final TextKey LOCATION_NOTE = TextKey.of("jsc.mobile.settings.location_note",
            "Without it Maps, Prospecting and Weather do not know where the device is.");
    static final TextKey WHAT_APPS_MAY = TextKey.of("jsc.mobile.settings.what_apps_may", "WHAT APPS MAY USE");
    static final TextKey NO_APP_ASKED = TextKey.of("jsc.mobile.settings.no_app_asked",
            "No app made by a player is on this device.");
    static final TextKey ASKED_NOTHING = TextKey.of("jsc.mobile.settings.asked_nothing",
            "It has not asked for anything.");
    static final TextKey CAMERA = TextKey.of("jsc.mobile.settings.camera", "Camera");
    /* Storage. */
    static final TextKey USED_OF = TextKey.of("jsc.mobile.settings.used_of", "%s of %s used");
    static final TextKey PHOTOS_AND_VIDEOS = TextKey.of("jsc.mobile.settings.photos_and_videos", "Photos and videos");
    static final TextKey SONGS = TextKey.of("jsc.mobile.settings.songs", "Songs");
    static final TextKey ITEMS = TextKey.of("jsc.mobile.settings.items", "Items");
    static final TextKey APPS = TextKey.of("jsc.mobile.settings.apps", "Apps");
    /* General. */
    static final TextKey HOURS_24 = TextKey.of("jsc.mobile.settings.hours_24", "24-Hour Time");
    static final TextKey HOURS_24_FORMAT = TextKey.of("jsc.mobile.settings.hours_24_format", "Use 24-hour format");
    static final TextKey ROTATE = TextKey.of("jsc.mobile.settings.rotate", "Turn with the picture");
    static final TextKey ERASE = TextKey.of("jsc.mobile.settings.erase", "Erase all content");
    static final TextKey ERASE_NOW = TextKey.of("jsc.mobile.settings.erase_now", "Erase");
    static final TextKey ERASE_NOTE = TextKey.of("jsc.mobile.settings.erase_note",
            "Its photos, notes, songs, apps, alarms and settings go, its lock with them, and it is whoever carries it "
                    + "next.");
    static final TextKey ERASE_ASK = TextKey.of("jsc.mobile.settings.erase_ask", "Erase everything on this device?");
    static final TextKey ERASE_SURE = TextKey.of("jsc.mobile.settings.erase_sure",
            "Are you sure? What is erased does not come back.");
    static final TextKey HOLDS_ITEMS = TextKey.of("jsc.mobile.settings.holds_items",
            "It keeps items from the network: take them out first.");
    static final TextKey HOLDS_COINS = TextKey.of("jsc.mobile.settings.holds_coins",
            "Its wallet holds coins, and its key is only here: send them on first.");
    /* About. */
    static final TextKey MODEL = TextKey.of("jsc.mobile.settings.model", "Model");
    static final TextKey OWNER = TextKey.of("jsc.mobile.settings.owner", "Owner");
    static final TextKey VERSION = TextKey.of("jsc.mobile.settings.version", "Version");
    static final TextKey DROIDIX_VERSION = TextKey.of("jsc.mobile.settings.droidix_version", "Droidix version");
    static final TextKey KERNEL_VERSION = TextKey.of("jsc.mobile.settings.kernel_version", "Kernel version");
    static final TextKey BUILD_NUMBER = TextKey.of("jsc.mobile.settings.build_number", "Build number");
    static final TextKey PROCESSOR = TextKey.of("jsc.mobile.settings.processor", "Processor");
    static final TextKey INSTRUCTIONS = TextKey.of("jsc.mobile.settings.instructions", "Instructions");
    static final TextKey WIFI_STANDARD = TextKey.of("jsc.mobile.settings.wifi_standard", "Wi-Fi standard");
    /* Developer options. */
    static final TextKey STEPS_AWAY = TextKey.of("jsc.mobile.settings.steps_away",
            "You are %s taps away from being a developer.");
    static final TextKey NOW_DEVELOPER = TextKey.of("jsc.mobile.settings.now_developer",
            "Developer mode has been turned on.");
    static final TextKey ALREADY_DEVELOPER = TextKey.of("jsc.mobile.settings.already_developer",
            "Developer mode is already on.");
    static final TextKey ON = TextKey.of("jsc.mobile.settings.on", "On");
    static final TextKey FROM_STUDIO = TextKey.of("jsc.mobile.settings.from_studio", "From Virtual Studio");
    static final TextKey FROM_STUDIO_NOTE = TextKey.of("jsc.mobile.settings.from_studio_note", "Install over Wi-Fi");
    static final TextKey UNKNOWN_APPS = TextKey.of("jsc.mobile.settings.unknown_apps", "Unknown apps");
    static final TextKey UNKNOWN_APPS_NOTE = TextKey.of("jsc.mobile.settings.unknown_apps_note",
            "Install .apk files");
    static final TextKey SHOW_TOUCHES = TextKey.of("jsc.mobile.settings.show_touches", "Show touches");
    static final TextKey STAY_AWAKE = TextKey.of("jsc.mobile.settings.stay_awake", "Stay awake");
    static final TextKey STAY_AWAKE_NOTE = TextKey.of("jsc.mobile.settings.stay_awake_note", "While charging");
    static final TextKey SHOW_CPU = TextKey.of("jsc.mobile.settings.show_cpu", "Show CPU use");
    static final TextKey SHOW_CPU_NOTE = TextKey.of("jsc.mobile.settings.show_cpu_note", "Over the screen");

    private SettingsTexts() {
    }
}
