/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.client;

import org.jetbrains.annotations.ApiStatus;

/**
 * What an app a mod brings to the portables shows and does, on its player's game: one is made for each device it is
 * opened on and kept until the player leaves the world, so an app left and opened again is where it was. What it needs
 * of the server it asks for with payloads of its mod's own.
 */
@ApiStatus.Experimental
public abstract class PhoneApp {

    /** Draws it, every frame it is on the screen: in the hand, on a dock, in another player's sight. */
    public abstract void draw(IPhoneScreen screen);

    /** A letter was typed while it is open; whether it took it. */
    public boolean typed(final char letter) {
        return false;
    }

    /** Backspace was pressed; whether it did something. */
    public boolean erased() {
        return false;
    }

    /** Enter was pressed; whether it did something. */
    public boolean entered() {
        return false;
    }

    /** The way back was pressed: whether it went back a page of its own, or the system goes home instead. */
    public boolean back() {
        return false;
    }
}
