/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.firmware;

import dev.jstech.computers.gui.MonitorGlass;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.List;
import org.lwjgl.glfw.GLFW;

/**
 * A maker's own firmware: one screen, whose pages are its own business, and every key of which belongs to it but
 * Escape, which looks away from the machine and leaves it standing there.
 */
abstract class AbstractHouseFace implements ISetupFace {

    /** The glass these are laid out on, whose points are finer than the monitor's: a screen of 84 letters by 33. */
    static final int W = 512;
    static final int H = 342;

    /** Takes a key that is not Escape. */
    abstract void pressed(int key, Setup setup);

    @Override
    public float scale() {
        return MonitorGlass.WIDTH / (float) W;
    }

    @Override
    public List<SetupPage> pages() {
        return List.of(SetupPage.HOME);
    }

    @Override
    public boolean key(final int key, final Setup setup) {
        if (key == GLFW.GLFW_KEY_ESCAPE) {
            return false;
        }
        pressed(key, setup);
        return true;
    }

    /** Whether that key is one of the two that say yes. */
    static boolean enter(final int key) {
        return key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER;
    }

    /** A text as the player reads it, to be put on the screen. */
    static String words(final TextKey key) {
        return GameText.resolve(key.text());
    }

    static String words(final Text text) {
        return GameText.resolve(text);
    }
}
