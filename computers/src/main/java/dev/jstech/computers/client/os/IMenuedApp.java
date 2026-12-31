/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

/**
 * A program with a menu bar of its own along its top. The menu that is open has the clicks, the arrows and Escape
 * before the rest of the window: a program that answers those itself asks {@link #menus} first.
 */
interface IMenuedApp extends IDesktopApp {

    /** Its menus. */
    ProgramMenus menus();

    @Override
    default void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        this.menus().clicked(mouseX, mouseY, button);
    }

    @Override
    default boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        return this.menus().keyPressed(key, scanCode, modifiers);
    }

    @Override
    default boolean wantsEscape() {
        return this.menus().isOpen();
    }
}
