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
 * (computers/docs/design/databases.md): {@code Server=mainframe.ores.com;Database=shop}, the server by hostname, full
 * name or address, an optional port (the engine's own by default), the database (master when none is named), and a
 * user kept for the permissions to come. Keys go in any case and any order; {@code Initial Catalog} names the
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
                    final int colon = value.lastIndexOf(':');
                    final int comma = value.lastIndexOf(',');
                    final int split = Math.max(colon, comma);
                    if (split > 0) {
                        port = portOf(value.substring(split + 1));
                        server = value.substring(0, split);
                    } else {
                        server = value;
                    }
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
