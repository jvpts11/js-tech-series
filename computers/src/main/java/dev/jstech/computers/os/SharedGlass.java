/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os;

import dev.jstech.computers.menu.MonitorSessionMenu;
import java.util.List;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

/**
 * What is typed and chosen on a screen a computer stands at before its desktop: the boot manager, the firmware's setup,
 * an installer. It is the computer's as what is in a window is: everybody at that screen sees the same, whoever comes
 * to it later finds it as it was left, and its monitor shows it in the world.
 */
public final class SharedGlass {

    private final WindowLog log = new WindowLog();
    private Map<String, String> fields = Map.of();

    /** The number changes on {@code screen} go under, below those of a desktop's windows. */
    public static int numberOf(final MonitorSessionMenu.Phase screen) {
        return -1 - screen.id();
    }

    /** The screen changes numbered {@code number} are on; null for a window's. */
    @Nullable
    public static MonitorSessionMenu.Phase screenOf(final int number) {
        return number < 0 ? MonitorSessionMenu.Phase.byId(-1 - number) : null;
    }

    /** How many changes were made on it. */
    public int revision() {
        return this.log.revision();
    }

    /** Everything it shows, as a change from nothing. */
    public List<WindowChange> whole() {
        return WindowChange.between(Map.of(), this.fields);
    }

    /** What it shows, as it is written of a window. */
    public String state() {
        return this.fields.isEmpty() ? "" : KeptFields.stateOf(this.fields);
    }

    /**
     * Takes {@code changes}, made on revision {@code madeOn}.
     *
     * @return them as they came to be made; null when they were made on what it knows no way from
     */
    @Nullable
    public List<WindowChange> take(final int madeOn, final List<WindowChange> changes) {
        final List<WindowChange> taken = this.log.take(madeOn, changes);
        if (taken != null) {
            this.fields = WindowChange.applied(this.fields, taken);
        }
        return taken;
    }
}
