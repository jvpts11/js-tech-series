/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.proc;

import java.util.Locale;
import java.util.Map;

/**
 * The file a program of the system's runs from on a Frames, as its task managers list it: each by the name its real
 * counterpart had, and any other program by the word its prompt starts it with.
 */
public final class FramesImages {

    private static final Map<String, String> NAMED = Map.ofEntries(Map.entry("files", "explorer"),
            Map.entry("task_manager", "taskmgr"), Map.entry("command_prompt", "cmd"), Map.entry("editor", "notepad"),
            Map.entry("calculator", "calc"), Map.entry("internet_expedition", "iexped"), Map.entry("ledge", "msledge"),
            Map.entry("media_player", "wmplayer"), Map.entry("settings", "control"), Map.entry("this_pc", "explorer"),
            Map.entry("network", "explorer"), Map.entry("printers", "explorer"), Map.entry("device_manager", "mmc"),
            Map.entry("disk_management", "mmc"), Map.entry("frames_services", "mmc"),
            Map.entry("frames_firewall", "mmc"), Map.entry("event_viewer", "mmc"),
            Map.entry("system_monitor", "perfmon"),
            Map.entry("help_viewer", "helpctr"), Map.entry("messenger", "msmsgs"), Map.entry("minesweeper", "winmine"),
            Map.entry("solitaire", "sol"), Map.entry("paint", "mspaint"), Map.entry("defrag", "dfrgui"),
            Map.entry("remote_desktop_connection", "mstsc"), Map.entry("megashell", "megashell"),
            Map.entry("virtual_studio", "devenv"), Map.entry("virtual_studio_code", "code"),
            Map.entry("dial_up_networking", "rasphone"), Map.entry("isms", "ssms"));

    private FramesImages() {
    }

    /**
     * The file {@code image} is listed by: itself when it is a file already, and for a window's program, known by the
     * whole id of what it is, the file that program runs from.
     */
    public static String of(final String image) {
        final int colon = image.indexOf(':');
        if (colon <= 0 || !image.matches("[a-z0-9_.-]+:[a-z0-9_./-]+")) {
            return image;
        }
        final String program = image.substring(colon + 1).toLowerCase(Locale.ROOT);
        final int part = program.indexOf('/');
        final String path = part < 0 ? program : program.substring(0, part);
        return NAMED.getOrDefault(path, path.replace("_", "")) + ".exe";
    }
}
