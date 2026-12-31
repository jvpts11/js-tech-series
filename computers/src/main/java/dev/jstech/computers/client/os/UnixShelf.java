/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The groups the menus of KDE Plasma and Cinnamon file the programs under. Both file them alike, as the real ones read
 * the same line of each program's; Cinnamon calls some of the groups otherwise, and keeps what sets the system up in
 * one of its own.
 */
enum UnixShelf {
    DEVELOPMENT(UnixTexts.DEVELOPMENT, UnixTexts.PROGRAMMING),
    GAMES(UnixTexts.GAMES, UnixTexts.GAMES),
    GRAPHICS(UnixTexts.GRAPHICS, UnixTexts.GRAPHICS),
    INTERNET(UnixTexts.INTERNET, UnixTexts.INTERNET),
    MULTIMEDIA(UnixTexts.MULTIMEDIA, UnixTexts.SOUND_AND_VIDEO),
    OFFICE(UnixTexts.OFFICE, UnixTexts.OFFICE),
    SYSTEM(UnixTexts.SYSTEM, UnixTexts.ADMINISTRATION),
    PREFERENCES(UnixTexts.SYSTEM, UnixTexts.PREFERENCES),
    UTILITIES(UnixTexts.UTILITIES, UnixTexts.ACCESSORIES);

    private final TextKey onPlasma;
    private final TextKey onCinnamon;

    /* Where each program is filed, by the path of its id; one named nowhere is a utility. */
    private static final Map<String, UnixShelf> FILED = filed();

    UnixShelf(final TextKey onPlasma, final TextKey onCinnamon) {
        this.onPlasma = onPlasma;
        this.onCinnamon = onCinnamon;
    }

    /** The group a program of that id's path is filed under. */
    static UnixShelf of(final String program) {
        return FILED.getOrDefault(program, UTILITIES);
    }

    /** The programs of {@code all} filed under one of {@code shelves}, by name. */
    static List<Launcher> on(final List<Launcher> all, final List<UnixShelf> shelves) {
        final List<Launcher> out = new ArrayList<>();
        for (final Launcher one : all) {
            if (one.programId() != null && shelves.contains(of(one.programId().getPath()))) {
                out.add(one);
            }
        }
        return byName(out);
    }

    /** {@code some} in the order of their names. */
    static List<Launcher> byName(final List<Launcher> some) {
        final List<Launcher> out = new ArrayList<>(some);
        out.sort(Comparator.comparing(one -> one.label().toLowerCase(Locale.ROOT)));
        return out;
    }

    TextKey onPlasma() {
        return this.onPlasma;
    }

    TextKey onCinnamon() {
        return this.onCinnamon;
    }

    private static Map<String, UnixShelf> filed() {
        final Map<String, UnixShelf> out = new HashMap<>();
        put(out, DEVELOPMENT, "virtual_studio", "virtual_studio_code", "isms", "nextgre_studio", "prophet_developer",
                "prophet_console", "youriql_workbench", "framer", "harborer_desktop", "helmsman_dashboard",
                "container_manager", "theia", "vi", "vim", "ee", "emacs", "megashell", "neurosim", "lithography",
                "knothub", "sigma", "pylantern", "visual_paradox");
        put(out, GAMES, "minesweeper", "solitaire", "snake", "kubiki");
        put(out, GRAPHICS, "paint", "preview", "exposure", "autodeck", "quartzpress");
        put(out, INTERNET, "fireferret", "chromo", "chromo_installer", "netscope", "internet_expedition", "ledge",
                "safaro", "mosaik", "postie", "messenger", "messenger_service", "remote_control", "borderlink",
                "interactor", "network", "network_manager", "connections", "dial_up_networking", "krdc", "lantern",
                "pc_elsewhere", "remote_desktop_connection", "screen_sharing", "vnc_viewer", "your_phone",
                "opensouk", "weather", "youriql", "crypto_wallet", "courier", "knot", "mining_panel",
                "staking_panel");
        put(out, MULTIMEDIA, "media_player", "qtunes", "soundfoundry", "soundfoundry_server", "easy_disc_creator");
        put(out, OFFICE, "exceed", "stellaroffice", "workshop", "crafting_manager", "pattern_studio",
                "craft_planner", "storage_insights", "automation_manager", "shop_manager", "quizkit");
        put(out, SYSTEM, "files", "this_pc", "disks", "workstation_info", "system_monitor", "task_manager",
                "device_manager", "command_prompt", "help_viewer", "cluster_manager", "gateway_manager",
                "backup_console", "backup_service", "software_manager", "update_manager", "server_admin",
                "serviceward", "zfs_admin", "vm_console", "vserve", "integrity_monitor", "integrity_vm_manager",
                "hyperdeck", "glanceplus", "smc", "defrag", "disk_management", "live_installer", "calamares",
                "cachyos_hello", "iqlengine", "nextgreiql", "prophetdb", "load_balancer", "mirror_server",
                "seismic_viewer", "sun_ray_admin", "system_profiler", "neural_manager", "beacon", "lightkeep",
                "contraption_manager", "nerdbench");
        put(out, PREFERENCES, "settings", "printers", "software_sources");
        return Map.copyOf(out);
    }

    private static void put(final Map<String, UnixShelf> to, final UnixShelf shelf, final String... programs) {
        for (final String program : programs) {
            to.put(program, shelf);
        }
    }
}
