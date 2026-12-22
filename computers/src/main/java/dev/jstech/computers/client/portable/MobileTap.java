/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.portable.MobileApp;
import org.jetbrains.annotations.Nullable;

/**
 * What pressing a place on a portable's screen does: unlock it, go home or back, open a page or an app, install an
 * app from the store, choose a tab of the alerts' list, let the alerts go, put away the balloon an alert came in,
 * something an app does on its own page, or following the finger as it is drawn over the place, a slider or a pattern.
 *
 * @param action what it does
 * @param app    the app it opens or installs; null for the rest
 * @param tab    the tab it chooses, for {@link Action#TAB}
 * @param run    what an app does, for {@link Action#RUN}; null for the rest
 * @param drag   what is told where the finger is, for {@link Action#DRAG}; null for the rest
 * @param own    which app made by a player it opens, by its package's name; empty for the rest
 */
public record MobileTap(Action action, @Nullable MobileApp app, int tab, @Nullable Runnable run,
                        @Nullable IDrag drag, String own) {

    public static final MobileTap UNLOCK = of(Action.UNLOCK);
    public static final MobileTap HOME = of(Action.HOME);
    public static final MobileTap BACK = of(Action.BACK);
    public static final MobileTap STORE = of(Action.STORE);
    public static final MobileTap SETTINGS = open(MobileApp.SETTINGS);
    public static final MobileTap ALERTS = of(Action.ALERTS);
    public static final MobileTap START = of(Action.START);
    public static final MobileTap PROGRAMS = of(Action.PROGRAMS);
    public static final MobileTap CONTROL = of(Action.CONTROL);
    public static final MobileTap SWITCHER = of(Action.SWITCHER);
    public static final MobileTap CLEAR_ALERTS = of(Action.CLEAR_ALERTS);
    public static final MobileTap DISMISS = of(Action.DISMISS);

    /** Opens {@code app}. */
    public static MobileTap open(final MobileApp app) {
        return new MobileTap(Action.OPEN, app, 0, null, null, "");
    }

    /** Opens the app made by a player whose package goes by {@code id}. */
    public static MobileTap openOwn(final String id) {
        return open(OpenApp.own(id));
    }

    /** Opens {@code app}, whoever made it. */
    static MobileTap open(final OpenApp app) {
        return new MobileTap(Action.OPEN, app.app(), 0, null, null, app.own());
    }

    /** Installs {@code app} from the store. */
    public static MobileTap install(final MobileApp app) {
        return new MobileTap(Action.INSTALL, app, 0, null, null, "");
    }

    /** Chooses the tab {@code tab} of the alerts' list. */
    public static MobileTap tab(final int tab) {
        return new MobileTap(Action.TAB, null, tab, null, null, "");
    }

    /** Does {@code what}, something an app does on its own page. */
    public static MobileTap run(final Runnable what) {
        return new MobileTap(Action.RUN, null, 0, what, null, "");
    }

    /** Draws a slider along: {@code what} is told how far along the place the finger is. */
    public static MobileTap slide(final ISlide what) {
        return drag((x, y, done) -> what.to(Math.max(0.0F, Math.min(1.0F, x)), done));
    }

    /** Follows the finger from where it goes down on the place until it goes up, wherever that is. */
    public static MobileTap drag(final IDrag what) {
        return new MobileTap(Action.DRAG, null, 0, null, what, "");
    }

    private static MobileTap of(final Action action) {
        return new MobileTap(action, null, 0, null, null, "");
    }

    /** The app it opens, or null for the rest. */
    @Nullable
    OpenApp opens() {
        return action == Action.OPEN && app != null ? new OpenApp(app, own) : null;
    }

    /** What a press can do. */
    public enum Action {
        UNLOCK,
        HOME,
        BACK,
        OPEN,
        STORE,
        ALERTS,
        START,
        PROGRAMS,
        CONTROL,
        SWITCHER,
        INSTALL,
        TAB,
        CLEAR_ALERTS,
        DISMISS,
        RUN,
        /** Follows the finger, from where it goes down on the place to where it goes up. */
        DRAG
    }

    /** What drawing a slider along does. */
    @FunctionalInterface
    public interface ISlide {

        /** The finger is {@code along} it, from 0 at its start to 1 at its end; {@code done} once it goes up. */
        void to(float along, boolean done);
    }

    /** What is told where the finger is as it is drawn over a place. */
    @FunctionalInterface
    public interface IDrag {

        /**
         * The finger is {@code x} across the place and {@code y} down it, from 0 to 1 while it is on it; {@code done}
         * once it goes up.
         */
        void to(float x, float y, boolean done);
    }
}
