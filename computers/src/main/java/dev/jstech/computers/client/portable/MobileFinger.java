/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.portable.MobileApp;
import dev.jstech.computers.portable.MobileSystem;
import dev.jstech.computers.portable.PortableModel;
import dev.jstech.core.client.motion.MotionClock;
import java.util.List;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * The finger on a portable's screen (computers/docs/design/wireless.md): what a tap, a slide, a swipe or a long press
 * does on the page it is on. A slide or a swipe lets its lock go; a drag scrolls a page, or turns the home's; a pull
 * from the top brings the alerts, one from the control centre's edge that; a swipe up from the foot of a device with no
 * home button goes home, or, held a moment, shows the apps last open, which two presses of the home button do on the
 * others; one from the left edge goes back a page inside an app; and a long press on the home sets its icons shaking.
 */
final class MobileFinger {

    private final PortableModel model;
    private final PortableFace face;
    /* Where the finger went down, in the screen's own pixels, NaN while it is up; and where it last was, and when. */
    private double downX = Double.NaN;
    private double downY = Double.NaN;
    private double lastX;
    private double lastY;
    private double movedAt;
    /* What follows the finger, from where it went down; whether it has left its place, and which way it went. */
    @Nullable
    private MobileCanvas.Press following;
    private Way way = Way.STILL;
    private boolean longPressed;
    private double homePressedAt = Double.NEGATIVE_INFINITY;

    /* A press that moves less than this is a tap, more a slide, a swipe or a pull. */
    private static final double TAP_SLOP = 4.0;
    /* How far a slide or a swipe goes, of the screen's width or height, before the lock lets go. */
    private static final float LETS_GO = 0.85F;
    private static final float SLIDE_SPAN = 0.7F;
    private static final float SWIPE_SPAN = 0.35F;
    private static final float PULL = 0.2F;
    private static final int EDGE = 16;
    /* How near the left edge a swipe back starts, how far across it goes, and the first systems that have it. */
    private static final int SIDE = 10;
    private static final float ACROSS_SPAN = 0.3F;
    private static final int SWIPES_BACK_QOS = 2013;
    private static final int SWIPES_BACK_DROIDIX = 2019;
    /* Where the control centre's end of the top starts, of the screen's width. */
    private static final float RIGHT_END = 0.6F;
    /* How long a finger is still to be a long press, or held at the end of a swipe; and between two presses. */
    private static final double LONG = 450.0;
    private static final double HELD = 180.0;
    private static final double TWICE = 350.0;

    MobileFinger(final PortableModel model, final PortableFace face) {
        this.model = model;
        this.face = face;
    }

    /** A button round the screen does {@code what}; the home button twice shows the apps last open. */
    void button(final MobileSession session, final IMobileLook look, final MobileTap what) {
        final double now = MotionClock.now();
        final boolean twice = MobileTap.HOME.equals(what) && look.switches() && now - homePressedAt < TWICE
                && session.page() != MobilePage.LOCK;
        homePressedAt = MobileTap.HOME.equals(what) && !twice ? now : Double.NEGATIVE_INFINITY;
        session.tap(twice ? MobileTap.SWITCHER : what, PacketDistributor::sendToServer);
    }

    /** The finger goes down at {@code (x, y)}, on a screen whose places are {@code presses}. */
    void down(final MobileSession session, final List<MobileCanvas.Press> presses, final double x, final double y) {
        downX = x;
        downY = y;
        lastX = x;
        lastY = y;
        movedAt = MotionClock.now();
        way = Way.STILL;
        longPressed = false;
        following = null;
        session.overlay().touch(x, y);
        for (final MobileCanvas.Press press : presses) {
            if (press.has(x, y)) {
                following = press.tap().action() == MobileTap.Action.DRAG ? press : null;
                break;
            }
        }
        if (following != null) {
            follow(x, y, false);
            return;
        }
        if (session.page() == MobilePage.HOME) {
            session.home().pager().hold(x / model.screenWidth(), movedAt);
        } else if (session.page() == MobilePage.SWITCHER) {
            // Its cards go the way the finger does: drawn to the right, those opened before come in from the left.
            session.scrolling().hold(-x, movedAt);
        } else if (session.page() != MobilePage.LOCK && !edge(y)) {
            session.scrolling().hold(y, movedAt);
        }
    }

    /** The finger is at {@code (x, y)}. */
    void move(final MobileSession session, final IMobileLook look, final double x, final double y) {
        if (Double.isNaN(downX)) {
            return;
        }
        final double now = MotionClock.now();
        if (Math.hypot(x - lastX, y - lastY) > 0.5) {
            movedAt = now;
        }
        lastX = x;
        lastY = y;
        session.overlay().move(x, y);
        if (following != null) {
            follow(x, y, false);
            return;
        }
        if (way == Way.STILL && Math.hypot(x - downX, y - downY) >= TAP_SLOP) {
            way = Math.abs(x - downX) > Math.abs(y - downY) ? Way.ACROSS : Way.UP_OR_DOWN;
        }
        if (session.page() == MobilePage.LOCK) {
            slideLock(session, look, x, y);
        } else if (way == Way.ACROSS && session.page() == MobilePage.HOME) {
            session.home().pager().drag(x / model.screenWidth(), now);
        } else if (way == Way.ACROSS && session.page() == MobilePage.SWITCHER) {
            session.scrolling().drag(-x, now);
        } else if (way == Way.UP_OR_DOWN && session.page() != MobilePage.HOME
                && session.page() != MobilePage.SWITCHER) {
            session.scrolling().drag(y, now);
        }
    }

    /** The finger goes up at {@code (x, y)}: a tap where it went down, or the slide it made. */
    void up(final MobileSession session, final IMobileLook look, final List<MobileCanvas.Press> presses, final double x,
            final double y) {
        if (Double.isNaN(downX)) {
            return;
        }
        session.overlay().lift();
        final double now = MotionClock.now();
        final boolean moves = !MotionClock.reduced();
        if (following != null) {
            follow(x, y, true);
        } else {
            session.home().pager().letGo(now, moves);
            session.scrolling().letGo(now, moves && way != Way.STILL);
            if (!longPressed && Math.abs(x - downX) < TAP_SLOP && Math.abs(y - downY) < TAP_SLOP) {
                tap(session, presses);
            } else if (!longPressed) {
                swipe(session, look, presses, x - downX, y - downY, now - movedAt >= HELD);
            }
        }
        session.slideTo(0.0F);
        following = null;
        downX = Double.NaN;
        downY = Double.NaN;
    }

    /** The wheel turned over the screen, away from its player or towards them. */
    void wheel(final MobileSession session, final boolean up) {
        // It brings the map nearer or takes it further, moves the browser's page, and elsewhere scrolls a list.
        if (session.page() == MobilePage.APP && session.app() == MobileApp.MAPS) {
            session.apps().zoom(up);
        } else if (session.page() == MobilePage.APP && session.app() == MobileApp.BROWSER) {
            session.browser().scroll(!up);
        } else if (session.page() == MobilePage.HOME) {
            session.home().pager().show(session.home().pager().page() + (up ? -1 : 1));
        } else {
            session.scrollBy(up ? -1 : 1);
        }
    }

    /** A tick with the finger where it is: still long enough on the home, it sets the icons shaking. */
    void tick(final MobileSession session, final IMobileLook look) {
        if (!Double.isNaN(downX) && way == Way.STILL && following == null && !longPressed && look.rearranges()
                && session.page() == MobilePage.HOME && !session.home().rearranging()
                && session.overlay().downFor() >= LONG) {
            longPressed = true;
            session.home().rearrange(true);
        }
    }

    private void tap(final MobileSession session, final List<MobileCanvas.Press> presses) {
        for (final MobileCanvas.Press press : presses) {
            if (press.has(downX, downY)) {
                session.pressing(press);
                session.tap(press.tap(), PacketDistributor::sendToServer);
                return;
            }
        }
    }

    /* What a slide, a swipe or a pull {@code dx} across and {@code dy} down does on the page it was made on. */
    private void swipe(final MobileSession session, final IMobileLook look, final List<MobileCanvas.Press> presses,
                       final double dx, final double dy, final boolean held) {
        final double pull = model.screenHeight() * PULL;
        final boolean upwards = dy < -pull && Math.abs(dy) > Math.abs(dx);
        final boolean downwards = dy > pull && Math.abs(dy) > Math.abs(dx);
        final boolean fromFoot = downY > model.screenHeight() - EDGE;
        final boolean fromTop = downY < EDGE;
        final MobileTap does;
        if (session.page() == MobilePage.LOCK) {
            does = session.slide() >= LETS_GO && !session.pad().open() ? MobileTap.UNLOCK : null;
        } else if (downwards && fromTop && look.control() == IMobileLook.Control.FROM_THE_TOP_RIGHT
                && downX > model.screenWidth() * RIGHT_END) {
            does = MobileTap.CONTROL;
        } else if (downwards && fromTop && look.pullsAlerts()) {
            does = MobileTap.ALERTS;
        } else if (upwards && fromFoot && look.control() == IMobileLook.Control.FROM_THE_FOOT) {
            does = MobileTap.CONTROL;
        } else if (upwards && fromFoot && !face.hasHomeButton()) {
            // A swipe up from the foot is the way home of a device with no home button, as the qPhone X's.
            does = held && look.switches() ? MobileTap.SWITCHER : session.page() == MobilePage.HOME
                    && look.drawerFromTheFoot() ? MobileTap.PROGRAMS : MobileTap.HOME;
        } else if (upwards && session.page() == MobilePage.HOME && look.drawerFromTheFoot()) {
            does = MobileTap.PROGRAMS;
        } else if (closes(session, look, upwards, downwards) || goesBack(session, dx, dy)) {
            does = MobileTap.BACK;
        } else {
            does = null;
            if (upwards && session.page() == MobilePage.SWITCHER) {
                throwAway(session, presses);
            }
        }
        if (does != null) {
            session.tap(does, PacketDistributor::sendToServer);
        }
    }

    /*
     * Whether the swipe goes back a page inside an app: from the left edge to the right, as qOS has it since 2013 and
     * Droidix since 2019, which had a key for it until then.
     */
    private boolean goesBack(final MobileSession session, final double dx, final double dy) {
        final MobileSystem system = model.system();
        final boolean swipes = switch (system.family()) {
            case QOS -> system.year() >= SWIPES_BACK_QOS;
            case DROIDIX -> system.year() >= SWIPES_BACK_DROIDIX;
            case FRAMES_POCKET -> false;
        };
        return swipes && (session.page() == MobilePage.APP || session.page() == MobilePage.STORE)
                && downX < SIDE && dx > model.screenWidth() * ACROSS_SPAN && Math.abs(dx) > Math.abs(dy);
    }

    /* Whether the swipe puts a page drawn over the home back out by the edge it came from. */
    private static boolean closes(final MobileSession session, final IMobileLook look, final boolean upwards,
                                  final boolean downwards) {
        final MobilePage page = session.page();
        if (page == MobilePage.ALERTS || page == MobilePage.CONTROL && !look.fromTheFoot(page)) {
            return upwards && session.scrolling().at(MotionClock.now()) <= 0.0F;
        }
        return downwards && look.fromTheFoot(page) && session.scrolling().at(MotionClock.now()) <= 0.0F;
    }

    /* The card under the finger is thrown off the top of the screen: its app is closed. */
    private void throwAway(final MobileSession session, final List<MobileCanvas.Press> presses) {
        for (final MobileCanvas.Press press : presses) {
            if (press.has(downX, downY) && press.tap().opens() != null) {
                session.forget(press.tap().opens());
                return;
            }
        }
    }

    private void slideLock(final MobileSession session, final IMobileLook look, final double x, final double y) {
        if (session.pad().open()) {
            return;
        }
        switch (look.unlock()) {
            case SLIDE -> session.slideTo((float) ((x - downX) / (model.screenWidth() * SLIDE_SPAN)));
            case SWIPE_UP -> session.slideTo((float) ((downY - y) / (model.screenHeight() * SWIPE_SPAN)));
            case TAP -> {
            }
        }
    }

    private void follow(final double x, final double y, final boolean done) {
        if (following != null && following.tap().drag() != null) {
            following.tap().drag().to((float) ((x - following.x()) / following.w()),
                    (float) ((y - following.y()) / following.h()), done);
        }
    }

    /* Whether {@code y} is at an edge a pull or a swipe starts from, where a page is not dragged. */
    private boolean edge(final double y) {
        return y < EDGE || !face.hasHomeButton() && y > model.screenHeight() - EDGE;
    }

    /* Which way a finger went from where it went down. */
    private enum Way {
        STILL,
        ACROSS,
        UP_OR_DOWN
    }
}
