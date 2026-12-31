/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.harbor;

import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * One Harborer container on a Linux machine (computers/docs/design/virtual-machines.md): a program from an image that
 * shares the machine's own system, held to the memory it was given, reached on the ports it publishes. It keeps what it
 * holds while it runs and gives it back when it stops; one that asks more than its limit is stopped by the system, with
 * the code a killed program ends with.
 *
 * <p>Pure: a line of the machine's settings holds it.
 *
 * @param id       its short number, six hexadecimal digits
 * @param name     the name it was given
 * @param image    the image it runs, {@code name:tag}
 * @param memoryMb the memory it may hold, in megabytes
 * @param ports    the port published on the machine and the container's own, {@code 8080:80}, or empty
 * @param running  whether it runs
 * @param since    the game tick it started or stopped at
 * @param exitCode how it ended, once stopped: 0 asked to stop, {@link #KILLED} stopped for asking too much
 * @param pid      the number its program runs under on the machine, for one of a player's own images; 0 for none
 * @param own      whether its image is one a player built, whose program really runs
 */
public record Container(String id, String name, String image, int memoryMb, String ports, boolean running, long since,
                        int exitCode, int pid, boolean own) {

    /** The code a container ends with when the system stops it for asking more than its limit. */
    public static final int KILLED = 137;
    /** The memory a container may hold when none is given, in megabytes. */
    public static final int DEFAULT_MB = 512;

    /* The field mark of a settings line. */
    private static final char FIELD = '\u001F';
    private static final Pattern NAME = Pattern.compile("[a-z0-9][a-z0-9_.-]{0,31}");
    private static final Pattern PORTS = Pattern.compile("\\d{1,5}:\\d{1,5}");
    private static final int MOST_PORT = 65_535;
    /* The fields of a line, and those of one written before containers ran programs. */
    private static final int FIELDS = 10;
    private static final int EARLIER_FIELDS = 8;

    /** One of the network registry's images. */
    public Container(final String id, final String name, final String image, final int memoryMb, final String ports,
                     final boolean running, final long since, final int exitCode) {
        this(id, name, image, memoryMb, ports, running, since, exitCode, 0, false);
    }

    /** Whether {@code name} is one a container can take: lower case letters, digits, dots, dashes and underscores. */
    public static boolean validName(final String name) {
        return NAME.matcher(name).matches();
    }

    /** Whether {@code ports} is a publishing Harborer takes ({@code host:container}), or empty for none. */
    public static boolean validPorts(final String ports) {
        if (ports.isEmpty()) {
            return true;
        }
        if (!PORTS.matcher(ports).matches()) {
            return false;
        }
        // Each side a port there can be: from 1 to 65535.
        for (final String side : ports.split(":")) {
            final int port = Integer.parseInt(side);
            if (port < 1 || port > MOST_PORT) {
                return false;
            }
        }
        return true;
    }

    /** The short number of the {@code number}th container named {@code name}. */
    public static String idFor(final String name, final int number) {
        final int hash = (name + "#" + number).hashCode() & 0xFFFFFF;
        return String.format(Locale.ROOT, "%06x", hash);
    }

    /** The same, its program started at {@code now} under the number {@code program}, 0 for a registry's image. */
    public Container started(final long now, final int program) {
        return new Container(id, name, image, memoryMb, ports, true, now, 0, program, own);
    }

    /** The same, stopped at {@code now} with {@code code}. */
    public Container stopped(final long now, final int code) {
        return new Container(id, name, image, memoryMb, ports, false, now, code, 0, own);
    }

    /** The same, held to {@code mb} of memory. */
    public Container limited(final int mb) {
        return new Container(id, name, image, mb, ports, running, since, exitCode, pid, own);
    }

    /** Its line in the machine's settings. */
    public String serialised() {
        return id + FIELD + name + FIELD + image + FIELD + memoryMb + FIELD + ports + FIELD + running + FIELD + since
                + FIELD + exitCode + FIELD + pid + FIELD + own;
    }

    /** The container a settings line holds, or nothing for a line that is not one. */
    public static Optional<Container> parse(final String line) {
        final String[] parts = line.split(String.valueOf(FIELD), -1);
        if (parts.length != FIELDS && parts.length != EARLIER_FIELDS) {
            return Optional.empty();
        }
        try {
            final boolean whole = parts.length == FIELDS;
            return Optional.of(new Container(parts[0], parts[1], parts[2], Integer.parseInt(parts[3]), parts[4],
                    Boolean.parseBoolean(parts[5]), Long.parseLong(parts[6]), Integer.parseInt(parts[7]),
                    whole ? Integer.parseInt(parts[8]) : 0, whole && Boolean.parseBoolean(parts[9])));
        } catch (final NumberFormatException e) {
            return Optional.empty();
        }
    }
}
