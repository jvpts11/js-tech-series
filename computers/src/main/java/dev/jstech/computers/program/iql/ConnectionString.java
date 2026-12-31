/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql;

import java.util.Locale;

/**
 * A connection string, as a program connects to a network's databases with it
 * (computers/docs/design/databases.md): {@code Server=srv-3.iron-works.com;Database=shop}, the server by hostname,
 * full name or address, an optional port (the engine's own by default), the database (master when none is named), and a
 * user kept for the permissions to come. An IPv6 address names its port in brackets or after a comma,
 * {@code [fe80::1]:1433} or {@code fe80::1,1433}. Keys go in any case and any order; {@code Initial Catalog} names the
 * database and {@code User Id} the user, as the originals write them.
 *
 * <p>Pure: no part of the game.
 *
 * @param server   the server it connects to
 * @param port     the port, or 0 for the engine's own
 * @param database the database it uses
 * @param user     the user it names, or empty
 */
public record ConnectionString(String server, int port, String database, String user) {

    private static final int MOST_PORT = 65_535;

    /** {@code text} read as a connection string; an error says what is wrong with it. */
    public static ConnectionString parse(final String text) {
        String server = "";
        int port = 0;
        String database = "master";
        String user = "";
        for (final String piece : text.split(";")) {
            if (piece.isBlank()) {
                continue;
            }
            final int equals = piece.indexOf('=');
            if (equals <= 0) {
                throw IqlError.of(IqlError.CONNECTION_PIECE, piece.strip());
            }
            final String key = piece.substring(0, equals).strip().toLowerCase(Locale.ROOT);
            final String value = piece.substring(equals + 1).strip();
            switch (key) {
                case "server", "data source", "host" -> {
                    final int split = portMark(value);
                    if (split > 0) {
                        port = portOf(value.substring(split + 1));
                    }
                    server = withoutBrackets(split > 0 ? value.substring(0, split).strip() : value);
                }
                case "port" -> port = portOf(value);
                case "database", "initial catalog" -> database = value.isEmpty() ? "master" : value;
                case "user", "user id", "uid" -> user = value;
                default -> throw IqlError.of(IqlError.CONNECTION_KEY, piece.substring(0, equals).strip());
            }
        }
        if (server.isEmpty()) {
            throw IqlError.of(IqlError.CONNECTION_SERVER);
        }
        return new ConnectionString(server, port, database, user);
    }

    /*
     * Where a server's port starts: at its comma or its colon, or -1 when it names none. The colons of an IPv6
     * address are part of it, so one in brackets names its port after them, and one without names it after a comma.
     */
    private static int portMark(final String server) {
        final int comma = server.lastIndexOf(',');
        if (comma >= 0) {
            return comma;
        }
        final int colon = server.lastIndexOf(':');
        if (server.startsWith("[")) {
            return colon > server.lastIndexOf(']') ? colon : -1;
        }
        return colon == server.indexOf(':') ? colon : -1;
    }

    /* An IPv6 address written in brackets, as an address with a port is, without them. */
    private static String withoutBrackets(final String server) {
        return server.startsWith("[") && server.endsWith("]") ? server.substring(1, server.length() - 1) : server;
    }

    private static int portOf(final String text) {
        try {
            final int port = Integer.parseInt(text.strip());
            if (port > 0 && port <= MOST_PORT) {
                return port;
            }
        } catch (final NumberFormatException notANumber) {
            // Said below, as any port no server listens on.
        }
        throw IqlError.of(IqlError.CONNECTION_PORT, text.strip());
    }
}
