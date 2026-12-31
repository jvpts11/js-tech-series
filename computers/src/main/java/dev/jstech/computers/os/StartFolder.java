/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os;

import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

/**
 * The folder a Frames' Start menu keeps a program in, under All Programs.
 *
 * <p>What comes with the system goes where Frames has always kept it: Accessories, with its own folders for
 * communications, entertainment and the system's tools, Administrative Tools, and Games. What a player installs goes to
 * the folder its setup made, named after whoever wrote it, or after the product where that is the better known name; a
 * program of another mod gets its house's the same way. The browser, the mail and the messenger stand outside every
 * folder, where a hand finds them.
 *
 * @param id     what the folder is known by, one to each
 * @param name   what it is called: the system's own in the player's language, a house's as the house writes it
 * @param within the folder it stands in, or null for one that stands in All Programs itself
 */
@TextHolder
public record StartFolder(String id, Text name, @Nullable StartFolder within) {

    private static final TextKey ACCESSORIES_NAME = TextKey.of("jsc.start_folder.accessories", "Accessories");
    private static final TextKey COMMUNICATIONS_NAME = TextKey.of("jsc.start_folder.communications",
            "Communications");
    private static final TextKey ENTERTAINMENT_NAME = TextKey.of("jsc.start_folder.entertainment", "Entertainment");
    private static final TextKey SYSTEM_TOOLS_NAME = TextKey.of("jsc.start_folder.system_tools", "System Tools");
    private static final TextKey ADMINISTRATIVE_TOOLS_NAME = TextKey.of("jsc.start_folder.administrative_tools",
            "Administrative Tools");
    private static final TextKey GAMES_NAME = TextKey.of("jsc.start_folder.games", "Games");

    /** Outside every folder, in All Programs itself. */
    public static final StartFolder NONE = new StartFolder("", Text.EMPTY, null);
    public static final StartFolder ACCESSORIES = new StartFolder("accessories", ACCESSORIES_NAME.text(), null);
    public static final StartFolder COMMUNICATIONS =
            new StartFolder("communications", COMMUNICATIONS_NAME.text(), ACCESSORIES);
    public static final StartFolder ENTERTAINMENT =
            new StartFolder("entertainment", ENTERTAINMENT_NAME.text(), ACCESSORIES);
    public static final StartFolder SYSTEM_TOOLS =
            new StartFolder("system_tools", SYSTEM_TOOLS_NAME.text(), ACCESSORIES);
    public static final StartFolder ADMINISTRATIVE_TOOLS =
            new StartFolder("administrative_tools", ADMINISTRATIVE_TOOLS_NAME.text(), null);
    public static final StartFolder GAMES = new StartFolder("games", GAMES_NAME.text(), null);

    /* The folders of the products better known by their own name than by their house's. */
    private static final StartFolder IQL_SERVER = made("Midsoft IQL Server");
    private static final StartFolder VIRTUAL_STUDIO = made("Midsoft Virtual Studio");
    private static final StartFolder BACKUP = made("Vaultis Backup");
    private static final StartFolder PC_ELSEWHERE = made("Semantic PC Elsewhere");

    /* The folder of each program that does not go where its house would put it, by its id's path. */
    private static final Map<String, StartFolder> FILED = filed();

    /** The folder of {@code spec}, or none for a program nobody declared. */
    public static StartFolder of(@Nullable final ProgramSpec spec) {
        if (spec == null) {
            return NONE;
        }
        final StartFolder filed = FILED.get(spec.id().getPath());
        if (filed != null) {
            return filed;
        }
        if (spec.preinstalled()) {
            return ACCESSORIES;
        }
        final String house = spec.house().name();
        return house.isBlank() ? NONE : made(house);
    }

    /* A folder a setup made, which reads the same in every language. */
    private static StartFolder made(final String name) {
        return new StartFolder("made:" + name, Text.literal(name), null);
    }

    private static Map<String, StartFolder> filed() {
        final Map<String, StartFolder> out = new HashMap<>();
        put(out, NONE, "internet_expedition", "ledge", "postie", "messenger", "media_player", "remote_control",
                "your_phone");
        put(out, COMMUNICATIONS, "dial_up_networking", "remote_desktop_connection");
        put(out, SYSTEM_TOOLS, "device_manager", "defrag", "disk_management", "frames_services", "system_monitor",
                "task_manager");
        put(out, ADMINISTRATIVE_TOOLS, "frames_firewall", "network_manager", "event_viewer");
        put(out, GAMES, "minesweeper", "solitaire", "snake", "kubiki");
        // Paint came with every Frames there was, whoever wrote this one.
        put(out, ACCESSORIES, "paint");
        put(out, IQL_SERVER, "isms", "iqlengine");
        put(out, VIRTUAL_STUDIO, "virtual_studio", "virtual_studio_code");
        put(out, BACKUP, "backup_console", "backup_service");
        put(out, PC_ELSEWHERE, "pc_elsewhere");
        return Map.copyOf(out);
    }

    private static void put(final Map<String, StartFolder> to, final StartFolder folder, final String... programs) {
        List.of(programs).forEach(program -> to.put(program, folder));
    }
}
