/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.portable.MobileApp;
import java.util.Objects;
import java.util.Optional;
import org.jetbrains.annotations.Nullable;

/**
 * An app open on a portable, or opened from an icon: one of the systems' own, or one made by a player, which goes by
 * its package's name.
 *
 * @param app the app; {@link MobileApp#PLAYER} for one made by a player
 * @param own the package's name of one made by a player; empty for the others
 */
record OpenApp(MobileApp app, String own) {

    /* What stands before the name of one made by a player where an app is named to the server. */
    private static final String PLAYER = MobileApp.PLAYER.serializedName() + "/";

    OpenApp {
        Objects.requireNonNull(app, "app");
        Objects.requireNonNull(own, "own");
    }

    /** One of the systems' own apps. */
    static OpenApp of(final MobileApp app) {
        return new OpenApp(app, "");
    }

    /** The same, or null for none. */
    @Nullable
    static OpenApp ofNullable(@Nullable final MobileApp app) {
        return app == null ? null : of(app);
    }

    /** The app made by a player whose package goes by {@code id}. */
    static OpenApp own(final String id) {
        return new OpenApp(MobileApp.PLAYER, id);
    }

    /** What a device keeps as open: {@code app}, which goes by {@code own} when a player made it. */
    @Nullable
    static OpenApp kept(final Optional<MobileApp> app, final String own) {
        return app.map(one -> new OpenApp(one, one == MobileApp.PLAYER ? own : "")).orElse(null);
    }

    /** Whether a player made it. */
    boolean byPlayer() {
        return app == MobileApp.PLAYER;
    }

    /** How it is named to the server. */
    String shownName() {
        return byPlayer() ? PLAYER + own : app.serializedName();
    }

    /** What its settings, its alerts and what it spends go by. */
    String id() {
        return byPlayer() ? own : app.serializedName();
    }
}
