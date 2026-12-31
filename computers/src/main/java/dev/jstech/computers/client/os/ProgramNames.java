/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.core.text.GameText;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Every name a program of the desktop answers to, wherever a player asks for it by typing one: the Start menu's
 * search, the Run box and {@code run} at the prompt.
 *
 * <p>A desktop calls a program what it likes, and often shorter than its name: the icon of the Network Interactor
 * reads only "Network". A player types the name they know it by, so the label is one of its names and not the only
 * one: its whole name, the word its command goes by, the name of its file, and the words the Frames have always
 * opened it by ({@code explorer} for the file manager) are the others.
 */
final class ProgramNames {

    /* The names the Frames' own programs go by at Run and at the prompt, beside the ones their files give them. */
    private static final Map<String, List<String>> OF_FRAMES = Map.ofEntries(
            Map.entry("files", List.of("explorer", "File Explorer")), Map.entry("editor", List.of("notepad", "Notepad")),
            Map.entry("calculator", List.of("calc")), Map.entry("paint", List.of("mspaint")),
            Map.entry("task_manager", List.of("taskmgr")), Map.entry("disk_management", List.of("diskmgmt.msc")),
            Map.entry("device_manager", List.of("devmgmt.msc")), Map.entry("frames_services", List.of("services.msc")),
            Map.entry("frames_firewall", List.of("wf.msc", "firewall.cpl")),
            Map.entry("event_viewer", List.of("eventvwr", "eventvwr.msc")),
            Map.entry("settings", List.of("control", "Control Panel")));
    private static final String EXECUTABLE = ".exe";
    private static final String INTERACTOR = "network";

    private ProgramNames() {
    }

    /** Whether one of the program's names has {@code typed} in it, as a search that is still being typed asks. */
    static boolean holds(final Launcher launcher, final String typed) {
        final String sought = typed.strip().toLowerCase(Locale.ROOT);
        return namesOf(launcher).stream().anyMatch(name -> name.toLowerCase(Locale.ROOT).contains(sought));
    }

    /** Whether {@code typed} is one of the program's names, its spaces, its capitals and an .exe after it aside. */
    static boolean answers(final Launcher launcher, final String typed) {
        final String asked = plain(typed);
        return !asked.isEmpty() && namesOf(launcher).stream().anyMatch(name -> plain(name).equals(asked));
    }

    private static List<String> namesOf(final Launcher launcher) {
        final List<String> names = new ArrayList<>();
        names.add(launcher.label());
        final ProgramSpec spec = launcher.programId() == null ? null : OsRegistry.getProgram(launcher.programId());
        if (spec != null) {
            names.add(spec.displayName());
            names.add(spec.commandName());
            names.add(spec.id().getPath());
            names.addAll(OF_FRAMES.getOrDefault(spec.id().getPath(), List.of()));
            if (INTERACTOR.equals(spec.id().getPath())) {
                // Its icon and its program both read "Network": its window and its manual say the whole name.
                names.add(GameText.resolve(NetworkInteractorAppTexts.TITLE));
            }
        }
        return names;
    }

    private static String plain(final String name) {
        final String small = name.strip().toLowerCase(Locale.ROOT).replace(" ", "");
        return small.endsWith(EXECUTABLE) ? small.substring(0, small.length() - EXECUTABLE.length()) : small;
    }
}
