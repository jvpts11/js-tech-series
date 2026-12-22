/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mirror;

import dev.jstech.computers.os.PackageManagerKind;
import dev.jstech.computers.os.Platform;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Where each system's package manager keeps its sources (computers/docs/design/internet.md), the mirrors it asks in
 * order, each by address or DNS name and the repository's path: apt's {@code /etc/apt/sources.list}, pacman's
 * {@code Server =} lines, FreeBSD's {@code pkg} repository file, dnf's {@code .repo} file, OpenBSD's
 * {@code /etc/installurl}, Portage's {@code GENTOO_MIRRORS} in {@code make.conf}, the Frames' {@code pckmgr} sources,
 * and one plain list for the rest. Each is read the same way: the address on a line that is not a comment is a source.
 *
 * <p>Pure: no part of the game.
 */
public final class SourcesLists {

    /** The Frames' pckmgr sources, a name and an address on each line. */
    public static final String PCKMGR = "C:\\ProgramData\\pckmgr\\sources.txt";
    private static final String SCHEME = "://";
    private static final String COMMENT = "#";

    private SourcesLists() {
    }

    /** The file {@code manager} on {@code platform} keeps its sources in, as the system's own shell writes it. */
    public static String fileOf(final PackageManagerKind manager, final Platform platform) {
        if (platform == Platform.FRAMES) {
            return PCKMGR;
        }
        return switch (manager) {
            case APT -> "/etc/apt/sources.list";
            case PACMAN -> "/etc/pacman.d/mirrorlist";
            case PKG -> "/usr/local/etc/pkg/repos/mirror.conf";
            case DNF -> "/etc/yum.repos.d/mirror.repo";
            case PKG_ADD -> "/etc/installurl";
            case EMERGE -> "/etc/portage/make.conf";
            default -> "/etc/mirrors";
        };
    }

    /** The sources {@code text} lists, in its order; a commented line and a line with no address are skipped. */
    public static List<Source> read(final String text) {
        final List<Source> out = new ArrayList<>();
        for (final String raw : text.split("\n")) {
            final String line = raw.trim();
            if (line.isEmpty() || line.startsWith(COMMENT) || line.startsWith(";")) {
                continue;
            }
            final int scheme = line.indexOf(SCHEME);
            if (scheme < 0) {
                continue;
            }
            int end = scheme + SCHEME.length();
            while (end < line.length() && !Character.isWhitespace(line.charAt(end)) && line.charAt(end) != '"') {
                end++;
            }
            final String address = line.substring(scheme + SCHEME.length(), end);
            final int slash = address.indexOf('/');
            final String host = (slash < 0 ? address : address.substring(0, slash)).toLowerCase(Locale.ROOT);
            final String path = slash < 0 ? "" : address.substring(slash + 1);
            final int next = path.indexOf('/');
            final String repository = (next < 0 ? path : path.substring(0, next)).toLowerCase(Locale.ROOT);
            if (!host.isEmpty()) {
                out.add(new Source(host, repository));
            }
        }
        return out;
    }

    /** The line {@code manager} on {@code platform} writes for a source, in its file's own form. */
    public static String lineOf(final PackageManagerKind manager, final Platform platform, final String name,
                                final Source source) {
        final String url = "http://" + source.host() + "/" + source.repository();
        if (platform == Platform.FRAMES) {
            return name + " " + url;
        }
        return switch (manager) {
            case APT -> "deb " + url + " stable main";
            case PACMAN -> "Server = " + url + "/$repo/os/$arch";
            case PKG -> name + ": { url: \"pkg+" + url + "/${ABI}/quarterly\", enabled: yes }";
            case DNF -> "baseurl=" + url + "/$releasever/";
            case EMERGE -> "GENTOO_MIRRORS=\"" + url + "\"";
            default -> url;
        };
    }

    /**
     * One source: the mirror's address or name, and the repository's path on it.
     *
     * @param host       the mirror, by hostname, DNS name or address
     * @param repository the repository's folder on it ({@code debian}), empty when the line names none
     */
    public record Source(String host, String repository) {
    }
}
