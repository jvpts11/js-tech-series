/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The tools a system ships that are programs of their own, written in Σ# (computers/docs/design/internet.md): curl and
 * wget run as a real process that calls with the same Http a player's program does, and hold the terminal until they
 * are done, as on any machine. Their source travels inside the mod and is read once.
 */
public final class SystemTools {

    private static final String FOLDER = "/dev/jstech/computers/tools/";
    private static final String SOURCE = ".sgs";
    private static final Map<String, String> READ = new ConcurrentHashMap<>();

    private SystemTools() {
    }

    /** The source of the tool {@code name}, or empty when the mod ships none of that name. */
    public static Optional<String> source(final String name) {
        if (!name.chars().allMatch(c -> Character.isLetterOrDigit(c) || c == '-')) {
            return Optional.empty();
        }
        final String held = READ.get(name);
        if (held != null) {
            return Optional.of(held);
        }
        try (InputStream in = SystemTools.class.getResourceAsStream(FOLDER + name + SOURCE)) {
            if (in == null) {
                return Optional.empty();
            }
            final String text = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            READ.put(name, text);
            return Optional.of(text);
        } catch (final IOException unreadable) {
            throw new UncheckedIOException(unreadable);
        }
    }

    /** The file a tool runs as, which its process is named by. */
    public static String fileOf(final String name) {
        return name + SOURCE;
    }
}
