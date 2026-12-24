/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.splash;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** What the systems' own start screens say. The systems', the houses' and the products' names are data. */
@TextHolder
public final class SplashTexts {

    static final TextKey WELCOME_TO_RUSSET = TextKey.of("jsc.splash.quince.welcome", "Welcome to Russet.");
    static final TextKey SWITCH_OFF = TextKey.of("jsc.splash.quince.switch_off",
            "You may now switch off your Russet safely.");
    static final TextKey VERSION = TextKey.of("jsc.splash.version", "Version %s");
    static final TextKey STARTING_UP = TextKey.of("jsc.splash.quince.starting_up", "Starting Up...");
    static final TextKey WELCOME_TO = TextKey.of("jsc.splash.quince.welcome_to", "Welcome to %s");
    static final TextKey STARTING = TextKey.of("jsc.splash.quince.starting", "Starting %s...");
    static final TextKey WAITING_FOR_DISKS = TextKey.of("jsc.splash.quince.disks", "Waiting for local disks");
    static final TextKey STARTING_NETWORK = TextKey.of("jsc.splash.quince.network", "Starting network");
    static final TextKey STARTING_SHARING = TextKey.of("jsc.splash.quince.sharing", "Starting file sharing");
    static final TextKey STARTING_IQL = TextKey.of("jsc.splash.quince.iql", "Starting IQL Engine");
    static final TextKey STARTING_AUTOMATION = TextKey.of("jsc.splash.quince.automation",
            "Starting Automation Engine");
    static final TextKey STARTING_LOGIN = TextKey.of("jsc.splash.quince.login", "Login window starting");
    static final TextKey POWERED_BY = TextKey.of("jsc.splash.droidix.powered_by", "powered by");
    static final TextKey SHUTTING_DOWN = TextKey.of("jsc.splash.droidix.shutting_down", "Shutting down...");
    static final TextKey SIGNING_IN = TextKey.of("jsc.splash.chromo.signing_in", "Signing in...");
    /** A player's desktop's version and who wrote it. */
    public static final TextKey VERSION_BY = TextKey.of("jsc.splash.player.version_by", "Version %s, by %s");

    private SplashTexts() {
    }
}
