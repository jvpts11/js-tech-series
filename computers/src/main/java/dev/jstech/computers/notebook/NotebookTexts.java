/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.notebook;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** What the notebooks and their batteries say of themselves, in their tooltips. */
@TextHolder
public final class NotebookTexts {

    public static final TextKey WHAT_IT_IS = TextKey.of("jsc.notebook.what_it_is", "%s notebook, %s in screen");
    public static final TextKey PROCESSOR = TextKey.of("jsc.notebook.processor", "%s, soldered");
    public static final TextKey GRAPHICS = TextKey.of("jsc.notebook.graphics", "%s, soldered");
    public static final TextKey MEMORY_SOLDERED = TextKey.of("jsc.notebook.memory_soldered",
            "%s of memory, soldered");
    public static final TextKey MEMORY_SEATS = TextKey.of("jsc.notebook.memory_seats",
            "%s of memory in SO-DIMM seats, %s of them");
    public static final TextKey BATTERY = TextKey.of("jsc.notebook.battery", "%s Wh battery, about %s hours");
    public static final TextKey MAINS_ONLY = TextKey.of("jsc.notebook.mains_only", "No battery: it runs plugged in");
    public static final TextKey WEIGHT = TextKey.of("jsc.notebook.weight", "%s kg");
    public static final TextKey TOUCH = TextKey.of("jsc.notebook.touch", "Touch screen");
    public static final TextKey MODULAR = TextKey.of("jsc.notebook.modular", "Every part of it swaps");
    public static final TextKey HOW_TO_USE = TextKey.of("jsc.notebook.how_to_use",
            "Use it to open it in your hand, sneak and use to close its lid; set it on a desk to stand it there");
    public static final TextKey BATTERY_WHAT = TextKey.of("jsc.notebook.battery_what",
            "Fits every %s notebook: it holds as many watt-hours as its notebook's");
    public static final TextKey BATTERY_CHARGE = TextKey.of("jsc.notebook.battery_charge", "Charge: %s%%");
    public static final TextKey BATTERY_HEALTH = TextKey.of("jsc.notebook.battery_health",
            "Holds %s%% of new after %s charges");
    public static final TextKey BATTERY_CHARGED_BY = TextKey.of("jsc.notebook.battery_charged_by",
            "Charged in its notebook by a charger or a dock");
    public static final TextKey CARD_FITS = TextKey.of("jsc.notebook.card_fits",
            "Fits any of a Formwork's four bays: its ports are the cards you choose");
    public static final TextKey CARD_USB_C = TextKey.of("jsc.notebook.card_usb_c",
            "Charges it, links its monitors and USB devices, and joins it to a dock");
    public static final TextKey CARD_USB_A = TextKey.of("jsc.notebook.card_usb_a",
            "Links a USB device, as a Dock Station");
    public static final TextKey CARD_HDMI = TextKey.of("jsc.notebook.card_hdmi", "Drives a monitor");
    public static final TextKey CARD_ETHERNET = TextKey.of("jsc.notebook.card_ethernet", "Takes a network cable");
    /* The assembly screen: its header, its underside's caption, the lid's switch, the battery's lamp and readout. */
    public static final TextKey SCREEN_TITLE = TextKey.of("jsc.notebook.screen_title", "NOTEBOOK");
    public static final TextKey UNDERSIDE = TextKey.of("jsc.notebook.underside", "UNDERSIDE: %s");
    public static final TextKey LID_OPEN = TextKey.of("jsc.notebook.lid_open", "LID OPEN");
    public static final TextKey LAMP_BATTERY = TextKey.of("jsc.notebook.lamp_battery", "BATT");
    public static final TextKey BATTERY_READOUT = TextKey.of("jsc.notebook.battery_readout", "BATTERY");
    public static final TextKey BATTERY_LEFT = TextKey.of("jsc.notebook.battery_left", "%s%% %s");
    public static final TextKey BATTERY_NONE = TextKey.of("jsc.notebook.battery_none", "No battery in its seat");
    public static final TextKey BATTERY_ON_MAINS = TextKey.of("jsc.notebook.battery_on_mains",
            "On its line: the battery charges");
    public static final TextKey BATTERY_ON_ITSELF = TextKey.of("jsc.notebook.battery_on_itself",
            "On its battery: %s left at this draw");
    public static final TextKey DRAW_OF_CHARGER = TextKey.of("jsc.notebook.draw_of_charger", "%s / %s W");
    public static final TextKey SOLDERED = TextKey.of("jsc.notebook.soldered", "Soldered to the board:");
    public static final TextKey CAME_WITH_IT = TextKey.of("jsc.notebook.came_with_it", "it came with the notebook");
    public static final TextKey PROCESSOR_ONE_CORE = TextKey.of("jsc.notebook.processor_one_core",
            "%s, 1 core, %s GHz");
    public static final TextKey PROCESSOR_CORES = TextKey.of("jsc.notebook.processor_cores", "%s, %s cores, %s GHz");
    /* The charger: what it is, its cord taken, plugged in and put back, and why it would not plug in. */
    public static final TextKey CHARGER_WHAT = TextKey.of("jsc.notebook.charger_what",
            "%s W: a power line into its back, its cord to one notebook");
    public static final TextKey CHARGER_HOW = TextKey.of("jsc.notebook.charger_how",
            "Sneak and use it to take its cord, then use a notebook within 3 blocks to plug it in");
    public static final TextKey CORD_TAKEN = TextKey.of("jsc.notebook.cord_taken",
            "Cord in hand: use a notebook within 3 blocks to plug it in");
    public static final TextKey CORD_PLUGGED = TextKey.of("jsc.notebook.cord_plugged", "Plugged into %s");
    public static final TextKey CORD_UNPLUGGED = TextKey.of("jsc.notebook.cord_unplugged", "Cord put back");
    public static final TextKey CORD_TOO_FAR = TextKey.of("jsc.notebook.cord_too_far",
            "The cord reaches 3 blocks from its charger");
    public static final TextKey CORD_NO_PORT = TextKey.of("jsc.notebook.cord_no_port",
            "No port to charge by: this Formwork needs a USB-C card");
    /* The charger's and the dock's windows. */
    public static final TextKey CHARGER_TITLE = TextKey.of("jsc.notebook.charger_title", "NOTEBOOK CHARGER");
    public static final TextKey NOTHING_PLUGGED = TextKey.of("jsc.notebook.nothing_plugged", "Nothing plugged in");
    public static final TextKey ON_THE_DESK = TextKey.of("jsc.notebook.on_the_desk", "%s, on the desk");
    public static final TextKey ON_A_DOCK = TextKey.of("jsc.notebook.on_a_dock", "%s, on a dock");
    public static final TextKey LID_OPEN_STATE = TextKey.of("jsc.notebook.lid_open_state", "%s, lid open");
    public static final TextKey LID_CLOSED_STATE = TextKey.of("jsc.notebook.lid_closed_state", "%s, lid closed");
    public static final TextKey ROW_POWER_LINE = TextKey.of("jsc.notebook.row_power_line", "POWER LINE");
    public static final TextKey ROW_CHARGING = TextKey.of("jsc.notebook.row_charging", "CHARGING");
    public static final TextKey ROW_POWER = TextKey.of("jsc.notebook.row_power", "POWER");
    public static final TextKey ROW_NETWORK = TextKey.of("jsc.notebook.row_network", "NETWORK");
    public static final TextKey ROW_DISPLAY = TextKey.of("jsc.notebook.row_display", "DISPLAY %s");
    public static final TextKey WATTS_IN = TextKey.of("jsc.notebook.watts_in", "%s W in");
    public static final TextKey NO_LINE = TextKey.of("jsc.notebook.no_line", "No energy on its line");
    public static final TextKey CHARGE_OF = TextKey.of("jsc.notebook.charge_of", "%s%% of %s Wh");
    public static final TextKey CHARGING_PERCENT = TextKey.of("jsc.notebook.charging_percent", "Charging %s%%");
    public static final TextKey CHARGED = TextKey.of("jsc.notebook.charged", "Charged %s%%");
    public static final TextKey FULL_IN = TextKey.of("jsc.notebook.full_in", "full in %s");
    public static final TextKey ACCESS_LINE = TextKey.of("jsc.notebook.access_line", "Access line");
    public static final TextKey LINKED = TextKey.of("jsc.notebook.linked", "linked");
    public static final TextKey NOT_LINKED = TextKey.of("jsc.notebook.not_linked", "Not linked");
    public static final TextKey MONITOR_AT = TextKey.of("jsc.notebook.monitor_at", "%s at %s %s %s");
    public static final TextKey NOTHING_LINKED = TextKey.of("jsc.notebook.nothing_linked", "Nothing linked");
    public static final TextKey NO_PORT = TextKey.of("jsc.notebook.no_port", "No port for it");
    public static final TextKey LID_CLOSED_DISPLAYS = TextKey.of("jsc.notebook.lid_closed_displays",
            "LID CLOSED: DISPLAYS");
    public static final TextKey SOLDERED_MEMORY = TextKey.of("jsc.notebook.soldered_memory", "%s, soldered");
    public static final TextKey SOLDERED_STORAGE = TextKey.of("jsc.notebook.soldered_storage",
            "%s of storage, soldered");

    private NotebookTexts() {
    }
}
