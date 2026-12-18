/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.service;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * A program installed as a service (computers/docs/design/internet.md): what it is called, the program it runs and with
 * what, whether it starts with the system, and whether it is started again when it falls. Linux reads one from a
 * systemd unit file, the BSDs from an rc.d script, and Frames keeps it in its own list, as {@code sc create} puts it.
 *
 * @param name         its name, as its tools take it
 * @param description  the line the lists show beside it, its name when it gives none
 * @param path         the program it runs, by its path on the machine
 * @param args         what the program is given
 * @param restart      when it is started again after it ends
 * @param restartTicks how long after it ends it is started again, in ticks
 * @param startup      whether it starts with the system
 * @param memoryMaxMb  the memory it is held to, as systemd's MemoryMax sets it; 0 when nothing holds it
 */
public record ServiceUnit(String name, String description, String path, List<String> args, Restart restart,
                          int restartTicks, Startup startup, int memoryMaxMb) {

    /** The longest name a service is given. */
    public static final int MOST_NAME = 32;
    /** The longest description and path kept. */
    public static final int MOST_TEXT = 128;
    /** The most words a program is given. */
    public static final int MOST_ARGS = 16;
    /** The longest wait before a start again: a minute, as Frames' recovery offers. */
    public static final int MOST_RESTART_TICKS = 1200;

    public ServiceUnit {
        name = name == null ? "" : name;
        description = description == null || description.isBlank() ? name : clip(description.strip());
        path = path == null ? "" : clip(path.strip());
        args = args == null ? List.of() : List.copyOf(args.size() > MOST_ARGS ? args.subList(0, MOST_ARGS) : args);
        restart = restart == null ? Restart.NO : restart;
        restartTicks = Math.clamp(restartTicks, 1, MOST_RESTART_TICKS);
        startup = startup == null ? Startup.MANUAL : startup;
        memoryMaxMb = Math.max(0, memoryMaxMb);
    }

    /** A service nothing holds to a memory limit. */
    public ServiceUnit(final String name, final String description, final String path, final List<String> args,
                       final Restart restart, final int restartTicks, final Startup startup) {
        this(name, description, path, args, restart, restartTicks, startup, 0);
    }

    /** Whether {@code typed} can name a service: letters, digits, dots, dashes and underscores, not too long. */
    public static boolean validName(final String typed) {
        if (typed == null || typed.isEmpty() || typed.length() > MOST_NAME) {
            return false;
        }
        for (int i = 0; i < typed.length(); i++) {
            final char c = typed.charAt(i);
            if (!(Character.isLetterOrDigit(c) && c < 128) && c != '-' && c != '_' && c != '.') {
                return false;
            }
        }
        return true;
    }

    /** The same service, starting with the system or not. */
    public ServiceUnit withStartup(final Startup now) {
        return new ServiceUnit(name, description, path, args, restart, restartTicks, now, memoryMaxMb);
    }

    /** The same service, started again when it falls or not. */
    public ServiceUnit withRestart(final Restart now) {
        return new ServiceUnit(name, description, path, args, now, restartTicks, startup, memoryMaxMb);
    }

    /** The program and what it is given, as one line. */
    public String commandLine() {
        return args.isEmpty() ? path : path + " " + String.join(" ", args);
    }

    private static String clip(final String text) {
        return text.length() > MOST_TEXT ? text.substring(0, MOST_TEXT) : text;
    }

    /** When a service is started again after its program ends, as systemd's {@code Restart=} says it. */
    public enum Restart {
        /** Never: it stays down. */
        NO("no"),
        /** When its program failed: an uncaught error, an exit code that is not zero, or killed. */
        ON_FAILURE("on-failure"),
        /** Whenever it ends, however it ended. */
        ALWAYS("always");

        private final String id;

        Restart(final String id) {
            this.id = id;
        }

        /** The word systemd writes for it. */
        public String id() {
            return id;
        }

        /** Whether a program that ended that way is started again. */
        public boolean after(final boolean failed) {
            return this == ALWAYS || this == ON_FAILURE && failed;
        }

        /** The policy of that word; systemd's on-abnormal and on-abort read as on-failure. */
        public static Optional<Restart> byId(final String typed) {
            final String word = typed == null ? "" : typed.strip().toLowerCase(Locale.ROOT);
            for (final Restart one : values()) {
                if (one.id.equals(word)) {
                    return Optional.of(one);
                }
            }
            return "on-abnormal".equals(word) || "on-abort".equals(word) || "on-watchdog".equals(word)
                    ? Optional.of(ON_FAILURE) : Optional.empty();
        }
    }

    /** Whether a service starts with the system, as Frames' Services window names the three. */
    public enum Startup {
        /** It starts with the system: systemd's enabled, an rc.d script's YES, Frames' Automatic. */
        AUTOMATIC("auto"),
        /** It starts only when asked: disabled in systemd, Frames' Manual. */
        MANUAL("demand"),
        /** It is not started at all, even when asked, as Frames' Disabled. */
        DISABLED("disabled");

        private final String id;

        Startup(final String id) {
            this.id = id;
        }

        /** The word {@code sc} takes for it. */
        public String id() {
            return id;
        }

        /** The startup type of that {@code sc} word; Frames' delayed-auto starts with the system too. */
        public static Optional<Startup> byId(final String typed) {
            final String word = typed == null ? "" : typed.strip().toLowerCase(Locale.ROOT);
            for (final Startup one : values()) {
                if (one.id.equals(word)) {
                    return Optional.of(one);
                }
            }
            return "delayed-auto".equals(word) ? Optional.of(AUTOMATIC) : Optional.empty();
        }
    }
}
