/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.portable.MobileSystem;

/**
 * How a portable's system draws its screens (computers/docs/design/wireless.md), one for each family, each as the
 * K0.11 pages drew it: Frames Pocket's ({@link FramesPocketLook}), qOS's ({@link QosLook}), Droidix's
 * ({@link DroidixLook}). A look draws the page a frame is on and marks what can be pressed as it draws; how its lock
 * lets go and whether its alerts are pulled down from the top are its own too.
 */
public sealed interface IMobileLook permits FramesPocketLook, QosLook, DroidixLook {

    /** The look of {@code system}, as its settings have it drawn. */
    static IMobileLook of(final MobileSystem system, final MobileStyle style) {
        return switch (system.family()) {
            case FRAMES_POCKET -> new FramesPocketLook(system, style);
            case QOS -> new QosLook(system, style);
            case DROIDIX -> new DroidixLook(system, style);
        };
    }

    /** Draws the page {@code frame} is on. */
    void paint(MobileCanvas canvas, MobileFrame frame);

    /** Draws the page {@code frame} is on alone, without the home it is drawn over. */
    default void sheet(final MobileCanvas canvas, final MobileFrame frame) {
        paint(canvas, frame);
    }

    /** Draws the system's own start, after its maker's mark, {@code progress} of the way through, from 0 to 1. */
    void boot(MobileCanvas canvas, MobileFrame frame, float progress);

    /**
     * Draws over the lock of a device just set on its charger what its system shows for a moment, {@code since}
     * milliseconds after; nothing on one that shows nothing.
     */
    default void charging(final MobileCanvas canvas, final MobileFrame frame, final double since) {
    }

    /** How its lock lets go. */
    Unlock unlock();

    /** Whether a pull down from the top of the screen brings its alerts over the page. */
    boolean pullsAlerts();

    /** Which edge a pull brings its control centre from; it has none on the ones that never had it. */
    default Control control() {
        return Control.NONE;
    }

    /** Whether {@code page} comes over the home from the foot of the screen, rather than from its top. */
    default boolean fromTheFoot(final MobilePage page) {
        return page == MobilePage.PROGRAMS || page == MobilePage.CONTROL && control() == Control.FROM_THE_FOOT;
    }

    /** Whether a swipe up on its home brings every app on the device. */
    default boolean drawerFromTheFoot() {
        return false;
    }

    /** Whether a long press on its home puts its icons in another order, and a drag turns its pages. */
    default boolean rearranges() {
        return false;
    }

    /** Whether it shows the apps last open side by side, to go back to one. */
    default boolean switches() {
        return false;
    }

    /** Whether an alert coming in raises a balloon or a banner over the page. */
    default boolean balloons() {
        return false;
    }

    /** How an app opens and closes on it: at once, or growing out of its icon as the real system's did. */
    default AppMotion appMotion() {
        return AppMotion.NONE;
    }

    /**
     * How an app opens and closes: at once; growing out of its icon over the home sinking back a little (qOS); a
     * ripple where it was tapped and then growing out of its icon (Droidix); or after a moment under the busy wheel
     * (Frames Pocket). The times are in milliseconds.
     */
    enum AppMotion {
        NONE(0, 0, false),
        GROW_OVER_SINKING_HOME(0, 250, true),
        RIPPLE_THEN_GROW(100, 300, false),
        WAIT_ON_WHEEL(350, 0, false);

        private final int waitsMs;
        private final int growMs;
        private final boolean sinks;

        AppMotion(final int waitsMs, final int growMs, final boolean sinks) {
            this.waitsMs = waitsMs;
            this.growMs = growMs;
            this.sinks = sinks;
        }

        /** How long the ripple where it was tapped, or the busy wheel, lasts before the app shows, on opening. */
        public int waitsMs() {
            return waitsMs;
        }

        /** How long the app takes to grow out of its icon, or to go back into it. */
        public int growMs() {
            return growMs;
        }

        /** Whether the home sinks back and darkens a little under the app. */
        public boolean sinks() {
            return sinks;
        }
    }

    /** How a lock lets go: a slider drawn across, a swipe up from the foot, or a tap on its soft key. */
    enum Unlock {
        SLIDE,
        SWIPE_UP,
        TAP
    }

    /** Where a control centre is pulled in from. */
    enum Control {
        NONE,
        FROM_THE_FOOT,
        /** Down from the top, at its right end, where the qPhone X's battery is. */
        FROM_THE_TOP_RIGHT
    }
}
