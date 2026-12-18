/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.remote;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Whether a computer lets others reach its screen (computers/docs/design/programs.md), as its System Properties'
 * Remote tab sets it and a file of its system keeps it: allowed or not, who may connect (anyone allowed when nobody
 * is named), and whether its screen is shared over VNC as well. A server allows it from the start, a desktop or a
 * notebook does not, as their systems shipped.
 *
 * <p>Pure: no part of the game.
 *
 * @param allow      whether others may connect at all
 * @param users      who may, by player name; anyone when empty
 * @param vncSharing whether VNC may connect too, beside RDP
 */
public record RemoteAccess(boolean allow, List<String> users, boolean vncSharing) {

    /** The file a Unix-like system keeps it in. */
    public static final String UNIX_FILE = "/etc/remote-desktop.conf";
    /** The folder the Frames keep their remote desktop's files in. */
    public static final String FRAMES_FOLDER = "C:\\ProgramData\\RemoteDesktop";
    /** The file the Frames keep it in. */
    public static final String FRAMES_FILE = FRAMES_FOLDER + "\\settings.ini";
    private static final String ALLOW = "allow=";
    private static final String USERS = "users=";
    private static final String VNC = "vnc=";

    public RemoteAccess {
        users = List.copyOf(users);
    }

    /** How a computer stands before anybody set it: a server allows, a desktop or notebook does not. */
    public static RemoteAccess byDefault(final boolean server) {
        return new RemoteAccess(server, List.of(), server);
    }

    /** What {@code text} keeps, over {@code fallback} for anything it does not say. */
    public static RemoteAccess read(final String text, final RemoteAccess fallback) {
        boolean allow = fallback.allow();
        List<String> users = fallback.users();
        boolean vnc = fallback.vncSharing();
        for (final String raw : text.split("\n")) {
            final String line = raw.trim().toLowerCase(Locale.ROOT);
            if (line.startsWith(ALLOW)) {
                allow = yes(line.substring(ALLOW.length()));
            } else if (line.startsWith(USERS)) {
                final List<String> named = new ArrayList<>();
                for (final String name : line.substring(USERS.length()).split(",")) {
                    if (!name.isBlank()) {
                        named.add(name.trim());
                    }
                }
                users = named;
            } else if (line.startsWith(VNC)) {
                vnc = yes(line.substring(VNC.length()));
            }
        }
        return new RemoteAccess(allow, users, vnc);
    }

    /** The file it is written as. */
    public String write() {
        return ALLOW + (allow ? "yes" : "no") + "\n" + USERS + String.join(",", users) + "\n" + VNC
                + (vncSharing ? "yes" : "no") + "\n";
    }

    /** Whether {@code player} may connect over {@code protocol}. */
    public boolean admits(final String player, final RemoteProtocol protocol) {
        if (!allow || protocol == RemoteProtocol.VNC && !vncSharing) {
            return false;
        }
        return users.isEmpty() || users.stream().anyMatch(name -> name.equalsIgnoreCase(player));
    }

    private static boolean yes(final String value) {
        final String trimmed = value.trim();
        return trimmed.equals("yes") || trimmed.equals("true") || trimmed.equals("1");
    }
}
