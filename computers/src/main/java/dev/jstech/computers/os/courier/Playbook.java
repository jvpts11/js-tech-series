/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.courier;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * A Courier playbook and its inventory (computers/docs/design/programs.md), read from the plain YAML Courier takes:
 * each play names itself, the group of machines it is for, its tasks and its handlers. A task installs a program
 * ({@code install: NAME}) or writes a file ({@code file: PATH} with {@code content: TEXT}), and may notify a handler
 * that runs once on every machine the task changed. The inventory lists machines under {@code [group]} headings.
 *
 * <p>Pure: no Minecraft in it.
 */
public final class Playbook {

    /* Where the words of a play itself stand, before its tasks and its handlers. */
    private static final String PLAY = "play";
    /* The machines a play that says none is for. */
    private static final String EVERY_HOST = "all";

    private Playbook() {
    }

    /** What a task does. */
    public enum Action {
        INSTALL, FILE, NONE
    }

    /** A task: its name, what it does and to what, the file's words, and the handler it notifies. */
    public record Task(String name, Action action, String target, String content, String handler) {
    }

    /** A play: its name, the group it is for, its tasks and its handlers. */
    public record Play(String name, String hosts, List<Task> tasks, List<String> handlers) {

        public Play {
            tasks = List.copyOf(tasks);
            handlers = List.copyOf(handlers);
        }
    }

    /** The plays of a playbook's text, in their order; lines it does not know are left out. */
    public static List<Play> parse(final String text) {
        final List<Play> plays = new ArrayList<>();
        String name = "";
        String hosts = "";
        List<Task> tasks = new ArrayList<>();
        List<String> handlers = new ArrayList<>();
        String section = "";
        Task task = null;
        for (final String raw : text.split("\n")) {
            if (raw.isBlank() || raw.strip().startsWith("#")) {
                continue;
            }
            final boolean top = !raw.startsWith(" ") && raw.startsWith("- ");
            final String line = raw.strip().startsWith("- ") ? raw.strip().substring(2).strip() : raw.strip();
            final int colon = line.indexOf(':');
            if (colon <= 0) {
                continue;
            }
            final String key = line.substring(0, colon).strip().toLowerCase(Locale.ROOT);
            final String value = unquote(line.substring(colon + 1).strip());
            if (top) {
                // Every item of the list is a play of its own, whichever of its words it is written with first.
                if (task != null) {
                    tasks.add(task);
                }
                keep(plays, name, hosts, tasks, handlers);
                name = "";
                hosts = "";
                tasks = new ArrayList<>();
                handlers = new ArrayList<>();
                section = PLAY;
                task = null;
            }
            if (section.isEmpty()) {
                // Words before the first item of the list belong to no play.
                continue;
            }
            if (section.equals(PLAY) && key.equals("name")) {
                name = value;
                continue;
            }
            switch (key) {
                case "hosts" -> hosts = value;
                case "tasks", "handlers" -> {
                    if (task != null) {
                        tasks.add(task);
                        task = null;
                    }
                    section = key;
                }
                case "name" -> {
                    if (section.equals("handlers")) {
                        handlers.add(value);
                    } else {
                        if (task != null) {
                            tasks.add(task);
                        }
                        task = new Task(value, Action.NONE, "", "", "");
                    }
                }
                case "install" -> task = task == null ? null
                        : new Task(task.name(), Action.INSTALL, value, task.content(), task.handler());
                case "file" -> task = task == null ? null
                        : new Task(task.name(), Action.FILE, value, task.content(), task.handler());
                case "content" -> task = task == null ? null
                        : new Task(task.name(), task.action(), task.target(), value, task.handler());
                case "notify" -> task = task == null ? null
                        : new Task(task.name(), task.action(), task.target(), task.content(), value);
                default -> {
                }
            }
        }
        if (task != null) {
            tasks.add(task);
        }
        keep(plays, name, hosts, tasks, handlers);
        return plays;
    }

    /** The groups of an inventory's text and their machines; machines before any heading are in "ungrouped". */
    public static Map<String, List<String>> inventory(final String text) {
        final Map<String, List<String>> groups = new LinkedHashMap<>();
        String group = "ungrouped";
        for (final String raw : text.split("\n")) {
            final String line = raw.strip();
            if (line.isEmpty() || line.startsWith("#") || line.startsWith(";")) {
                continue;
            }
            if (line.startsWith("[") && line.endsWith("]")) {
                group = line.substring(1, line.length() - 1).strip();
                groups.computeIfAbsent(group, key -> new ArrayList<>());
                continue;
            }
            groups.computeIfAbsent(group, key -> new ArrayList<>()).add(line.split("\\s+")[0]);
        }
        return groups;
    }

    /** The machines a play's {@code hosts} names in {@code inventory}: a group, "all", or one machine. */
    public static List<String> hostsOf(final String hosts, final Map<String, List<String>> inventory) {
        final List<String> out = new ArrayList<>();
        if (hosts.equals(EVERY_HOST)) {
            inventory.values().forEach(machines -> machines.stream().filter(m -> !out.contains(m)).forEach(out::add));
            return out;
        }
        final List<String> group = inventory.get(hosts);
        if (group != null) {
            return List.copyOf(group);
        }
        out.add(hosts);
        return out;
    }

    /*
     * Adds the play read so far, when there is one: a play with no name goes by the machines it is for, as Ansible
     * names it, and one that says no machines is for them all.
     */
    private static void keep(final List<Play> plays, final String name, final String hosts, final List<Task> tasks,
                             final List<String> handlers) {
        if (name.isEmpty() && hosts.isEmpty() && tasks.isEmpty()) {
            return;
        }
        final String machines = hosts.isEmpty() ? EVERY_HOST : hosts;
        plays.add(new Play(name.isEmpty() ? machines : name, machines, tasks, handlers));
    }

    private static String unquote(final String value) {
        if (value.length() >= 2 && (value.startsWith("\"") && value.endsWith("\"")
                || value.startsWith("'") && value.endsWith("'"))) {
            return value.substring(1, value.length() - 1);
        }
        return value;
    }
}
