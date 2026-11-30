/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.operation.payload.portable.PortableActionPayload;
import dev.jstech.computers.portable.MobileApp;
import dev.jstech.computers.portable.PortableAlert;
import dev.jstech.core.client.motion.MotionClock;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import org.jetbrains.annotations.Nullable;

/**
 * Where one portable's system is on its player's game: the page it is on and the app open, the tab and the scroll of
 * a list, how far its lock's slider is drawn, and the balloon of an alert just come in. The device locks each time it
 * is held up, as a phone locks when it goes to sleep.
 */
public final class MobileSession {

    private final UUID device;
    private final MobileAppState apps = new MobileAppState();
    private MobilePage page = MobilePage.LOCK;
    @Nullable
    private MobileApp app;
    private int tab = ALL_TAB;
    private int scroll;
    private float slide;
    @Nullable
    private PortableAlert balloon;
    /* The game time of the newest alert a balloon has come up for, or that was already there when it was held up. */
    private long ballooned = Long.MIN_VALUE;
    /* When the balloon came up, on the motion clock. */
    private double balloonAt;
    /* The app opening or closing on the screen now, or null. */
    @Nullable
    private Transition transition;
    /* The place last pressed, which an app opened from it grows out of. */
    @Nullable
    private MobileCanvas.Press lastPress;
    /* Where each app's icon was pressed last, which the app goes back into when it closes. */
    private final Map<MobileApp, MobileCanvas.Press> icons = new EnumMap<>(MobileApp.class);

    /** The tab of the alerts' list that shows them all. */
    public static final int ALL_TAB = 1;
    private static final int TABS = 3;

    MobileSession(final UUID device) {
        this.device = device;
    }

    public MobilePage page() {
        return page;
    }

    /** The device it is the system of. */
    public UUID device() {
        return device;
    }

    /** Where its apps are. */
    public MobileAppState apps() {
        return apps;
    }

    @Nullable
    public MobileApp app() {
        return app;
    }

    public int tab() {
        return tab;
    }

    public int scroll() {
        return scroll;
    }

    public float slide() {
        return slide;
    }

    @Nullable
    public PortableAlert balloon() {
        return balloon;
    }

    /** Held up: it shows its lock, and only alerts that come from now on raise a balloon. */
    public void raised(final List<PortableAlert> alerts) {
        page = MobilePage.LOCK;
        slide = 0.0F;
        balloon = null;
        ballooned = alerts.isEmpty() ? Long.MIN_VALUE : alerts.getFirst().at();
    }

    /** An alert newer than any seen so far raises its balloon, on a system that has one. */
    public void alertsCame(final List<PortableAlert> alerts, final boolean balloons) {
        if (alerts.isEmpty() || alerts.getFirst().at() <= ballooned) {
            return;
        }
        ballooned = alerts.getFirst().at();
        if (balloons && !alerts.getFirst().seen()) {
            balloon = alerts.getFirst();
            balloonAt = MotionClock.now();
        }
    }

    /** When the balloon came up, on the motion clock. */
    public double balloonAt() {
        return balloonAt;
    }

    /** The app opening or closing on the screen now, or null when none is. */
    @Nullable
    public Transition transition() {
        return transition;
    }

    /** The app has finished opening or closing. */
    public void settled() {
        transition = null;
    }

    /** The place about to be pressed: an app opened from it grows out of it. */
    public void pressing(final MobileCanvas.Press press) {
        lastPress = press;
    }

    /** Draws the lock's slider to {@code to}, from 0 at rest to 1 across. */
    public void slideTo(final float to) {
        slide = Math.max(0.0F, Math.min(1.0F, to));
    }

    /** Scrolls a list by {@code rows}, never above its top. */
    public void scrollBy(final int rows) {
        scroll = Math.max(0, scroll + rows);
    }

    /** Does what {@code tap} says; what the server keeps is sent through {@code send}. */
    public void tap(final MobileTap tap, final Consumer<PortableActionPayload> send) {
        switch (tap.action()) {
            case UNLOCK -> {
                go(MobilePage.HOME);
                send.accept(action(PortableActionPayload.Action.UNLOCK, ""));
            }
            case HOME -> {
                if (page != MobilePage.LOCK) {
                    closing();
                    leaveApp(send);
                    go(MobilePage.HOME);
                }
            }
            case BACK -> {
                // An app goes back inside itself first, and only then to the home.
                if (page == MobilePage.APP && apps.back()) {
                    apps.askSoon();
                } else if (page != MobilePage.LOCK && page != MobilePage.HOME) {
                    closing();
                    leaveApp(send);
                    go(MobilePage.HOME);
                }
                balloon = null;
            }
            case OPEN -> {
                leaveApp(send);
                app = tap.app();
                // It grows out of the place pressed for it, which it goes back into when it closes.
                final MobileCanvas.Press from = lastPress != null && lastPress.tap() == tap ? lastPress : null;
                if (from != null) {
                    icons.put(tap.app(), from);
                }
                transition = new Transition(true, tap.app(), from, MotionClock.now());
                go(MobilePage.APP);
                balloon = null;
                apps.askSoon();
                if (tap.app() == MobileApp.ALERTS) {
                    send.accept(action(PortableActionPayload.Action.SEE_ALERTS, ""));
                }
            }
            case RUN -> {
                if (tap.run() != null) {
                    tap.run().run();
                }
            }
            // Each of these leaves the app open, as the home does: the Messenger hears the player has gone.
            case ALERTS -> {
                leaveTo(MobilePage.ALERTS, send);
                send.accept(action(PortableActionPayload.Action.SEE_ALERTS, ""));
            }
            case STORE -> leaveTo(MobilePage.STORE, send);
            case SETTINGS -> leaveTo(MobilePage.SETTINGS, send);
            case START -> leaveTo(page == MobilePage.START ? MobilePage.HOME : MobilePage.START, send);
            case PROGRAMS -> leaveTo(MobilePage.PROGRAMS, send);
            case INSTALL -> {
                if (tap.app() != null) {
                    send.accept(action(PortableActionPayload.Action.INSTALL, tap.app().serializedName()));
                }
            }
            case TAB -> {
                tab = Math.floorMod(tap.tab(), TABS);
                scroll = 0;
            }
            case CLEAR_ALERTS -> send.accept(action(PortableActionPayload.Action.CLEAR_ALERTS, ""));
            case DISMISS -> {
                balloon = null;
                send.accept(action(PortableActionPayload.Action.SEE_ALERTS, ""));
            }
        }
    }

    /** The device was put down with an app open: the Messenger lets its room know the player has gone. */
    public void putDown(final Consumer<PortableActionPayload> send) {
        leaveApp(send);
    }

    /* Leaves the app open, if any: the Messenger is told the player left it. */
    private void leaveApp(final Consumer<PortableActionPayload> send) {
        if (page == MobilePage.APP && app == MobileApp.MESSENGER) {
            send.accept(action(PortableActionPayload.Action.LEAVE, ""));
        }
        apps.typeInto(MobileAppState.Field.NONE);
        // A Menu left open is shut with the app, so the next one does not open on it and lose a Back to it.
        apps.closeMenu();
    }

    /* Leaves the app open, if any, for the page {@code to}. */
    private void leaveTo(final MobilePage to, final Consumer<PortableActionPayload> send) {
        leaveApp(send);
        go(to);
    }

    /* An app open on the screen closes back into the place it was opened from. */
    private void closing() {
        if (page == MobilePage.APP && app != null) {
            transition = new Transition(false, app, icons.get(app), MotionClock.now());
        }
    }

    /* Goes to {@code to}, at the top of it. */
    private void go(final MobilePage to) {
        page = to;
        scroll = 0;
        slide = 0.0F;
    }

    private PortableActionPayload action(final PortableActionPayload.Action action, final String named) {
        return PortableActionPayload.named(device, action, named);
    }

    /**
     * An app opening, or closing back to the home, on the screen now.
     *
     * @param opening whether it opens; it closes otherwise
     * @param app     the app
     * @param from    the place it grows out of and goes back into, or null to grow out of the screen's middle
     * @param at      when it began, on the motion clock
     */
    public record Transition(boolean opening, MobileApp app, @Nullable MobileCanvas.Press from, double at) {
    }
}
