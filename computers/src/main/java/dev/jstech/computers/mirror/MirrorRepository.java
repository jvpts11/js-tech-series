/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mirror;

import dev.jstech.core.id.IStableId;
import dev.jstech.core.id.StableIds;
import java.util.Locale;

/**
 * One repository a Mirror Server can host (computers/docs/design/internet.md): a system's packages, Midsoft's updates
 * and programs, a store, the network's boot images, or a player's own programs. It lives in a folder of its own under
 * the mirror's, at {@code path}, where the package managers that use it ask for it by address.
 *
 * <p>Pure: no part of the game.
 *
 * @param id   its folder's name and how a sources list names it ({@code debian})
 * @param name what it is called in the lists ({@code Debian 12 (main)})
 * @param kind what it holds
 */
public record MirrorRepository(String id, String name, Kind kind) {

    public MirrorRepository {
        id = id.toLowerCase(Locale.ROOT);
    }

    /** The path a sources list writes after the mirror's address: {@code /debian}. */
    public String path() {
        return "/" + id;
    }

    /** What a repository holds, by the id it travels to the Mirror Server's window by. */
    public enum Kind implements IStableId {
        /** A system's packages, which its package manager installs. */
        PACKAGES(0),
        /** Midsoft's updates and programs, which Frames' package manager and Update install. */
        UPDATES(1),
        /** A store's apps. */
        STORE(2),
        /** The systems a machine can boot and install from the network. */
        BOOT_IMAGES(3),
        /** A player's own programs, which others add as a source. */
        PLAYER(4);

        private final int id;

        private static final StableIds<Kind> IDS = StableIds.of(Kind.class);

        Kind(final int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }

        /** The kind of id {@code id}, or packages for one no kind has. */
        public static Kind byId(final int id) {
            return IDS.byId(id, PACKAGES);
        }
    }
}
