/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui;

import dev.jstech.core.id.IStableName;
import dev.jstech.core.id.StableNames;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import org.jetbrains.annotations.Nullable;

/**
 * What there is to set on a computer, one subject for each thing. The same subjects are on every system; how they are
 * grouped, named and drawn is the system's own ({@link SettingsOutline}).
 */
@TextHolder
public enum SettingsSubject implements IStableName {
    /** The theme, whole: whose windows, icons, panel and pointer the desktop wears. */
    LOOK("look", TextKey.of("jsc.settings.subject.look", "Appearance"), "look"),
    /** The colour of what is chosen, and whether the desktop is light or dark. */
    COLOURS("colours", TextKey.of("jsc.settings.subject.colours", "Colors"), "look"),
    /** Whose icons a Unix desktop has, where they were picked apart from its theme. */
    ICONS("icons", TextKey.of("jsc.settings.subject.icons", "Icons"), "look"),
    /** The same of its panel. */
    PANEL("panel", TextKey.of("jsc.settings.subject.panel", "Panel"), "look"),
    /** And of its pointer. */
    POINTER("pointer", TextKey.of("jsc.settings.subject.pointer", "Pointer"), "look"),
    BACKGROUND("background", TextKey.of("jsc.settings.subject.background", "Background"), "display"),
    TASKBAR("taskbar", TextKey.of("jsc.settings.subject.taskbar", "Taskbar"), "display"),
    CLOCK("clock", TextKey.of("jsc.settings.subject.clock", "Clock"), "clock"),
    EFFECTS("effects", TextKey.of("jsc.settings.subject.effects", "Effects"), "firmware"),
    DISPLAY("display", TextKey.of("jsc.settings.subject.display", "Display"), "display"),
    SOUND("sound", TextKey.of("jsc.settings.subject.sound", "Sound"), "sound"),
    STORAGE("storage", TextKey.of("jsc.settings.subject.storage", "Storage"), "disks"),
    MEMORY("memory", TextKey.of("jsc.settings.subject.memory", "Memory"), "system"),
    /** The link, how much of the system disk the network may use, and the programs others may run here. */
    NETWORK("network", TextKey.of("jsc.settings.subject.network", "Network"), "network"),
    /** The folders the computer shares. */
    SHARING("sharing", TextKey.of("jsc.settings.subject.sharing", "Shared folders"), "share"),
    ADDRESS("address", TextKey.of("jsc.settings.subject.address", "Address"), "address"),
    PROGRAMS("programs", TextKey.of("jsc.settings.subject.programs", "Programs"), "programs"),
    /** What the Mirror has newer alone, on the system that keeps it apart from the programs. */
    UPDATES("updates", TextKey.of("jsc.settings.subject.updates", "Update"), "updates"),
    USERS("users", TextKey.of("jsc.settings.subject.users", "Users"), "users"),
    /** Who may use the computer from another one, and who does now. */
    REMOTE("remote", TextKey.of("jsc.settings.subject.remote", "From other computers"), "users"),
    SYSTEM("system", TextKey.of("jsc.settings.subject.system", "System"), "system"),
    FIRMWARE("firmware", TextKey.of("jsc.settings.subject.firmware", "Firmware"), "firmware"),
    /** Droidix's desk: its bar of tasks and the widgets on it. */
    DESK("desk", TextKey.of("jsc.settings.subject.desk", "Desk"), "display"),
    /** The phone that goes with a Droidix computer. */
    PHONE("phone", TextKey.of("jsc.settings.subject.phone", "Your phone"), "share"),
    /** Frames 12's assistant. */
    AUTOPILOT("autopilot", TextKey.of("jsc.settings.subject.autopilot", "Autopilot"), "autopilot"),
    /** ChromoOS's page about itself, with its Powerwash. */
    ABOUT_CHROMO("about_chromo", TextKey.of("jsc.settings.subject.about_chromo", "About ChromoOS"), "system");

    private final String serializedName;
    private final TextKey title;
    private final String icon;

    private static final StableNames<SettingsSubject> NAMES = StableNames.of(SettingsSubject.class);

    SettingsSubject(final String serializedName, final TextKey title, final String icon) {
        this.serializedName = serializedName;
        this.title = title;
        this.icon = icon;
    }

    /** The subject of that name, or null for none. */
    @Nullable
    public static SettingsSubject byName(final String name) {
        return NAMES.find(name);
    }

    /** What it is called where the system has no name of its own for it. */
    public TextKey title() {
        return this.title;
    }

    /** The picture it goes by, under {@code textures/gui/setting}. */
    public String icon() {
        return this.icon;
    }

    @Override
    public String serializedName() {
        return this.serializedName;
    }
}
