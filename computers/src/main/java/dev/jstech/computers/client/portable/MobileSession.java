/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.api.client.PhoneApp;
import dev.jstech.computers.operation.payload.MessengerAct;
import dev.jstech.computers.operation.payload.UiEventPayload;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload;
import dev.jstech.computers.operation.payload.portable.PortableGalleryPayload;
import dev.jstech.computers.operation.payload.portable.PortableTouchPayload;
import dev.jstech.computers.portable.MobileApp;
import dev.jstech.computers.portable.PortableAlert;
import dev.jstech.computers.portable.PortableShown;
import dev.jstech.core.client.motion.MotionClock;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * Where one portable's system is on its player's game: the page it is on and the app open, the tab and the scroll of
 * a list, how far its lock's slider is drawn and the secret it asks for, the apps last open, and the balloon of an
 * alert just come in. Held up, it shows what it was left showing, as its server keeps it: the app last open, or its
 * lock once it was locked by its Lock button, by switching off or by its auto-lock time, as a phone keeps its app
 * until it locks.
 */
public final class MobileSession {

    private final UUID device;
    private final MobileAppState apps = new MobileAppState();
    private final MobileBrowser browser;
    private final SettingsState settings;
    private final ClockState clock = new ClockState();
    private final MessengerState messenger = new MessengerState();
    private final Calculator calculator = new Calculator();
    private final CameraState camera = new CameraState();
    private final GalleryState gallery;
    private final TunerState tuner = new TunerState();
    private final FilesState files = new FilesState();
    private final OwnAppState own;
    private final StoreState store = new StoreState();
    private final LockPad pad = new LockPad();
    private final MobileHome home = new MobileHome();
    private final MobileOverlay overlay = new MobileOverlay();
    private final MobileScroll scroll = new MobileScroll();
    private MobilePage page = MobilePage.LOCK;
    @Nullable
    private OpenApp app;
    /* The app made by a player that opened the camera, which goes back on the glass once a picture is taken. */
    @Nullable
    private OpenApp waits;
    private int newest;
    private int tab = ALL_TAB;
    private float slide;
    @Nullable
    private PortableAlert balloon;
    /* The game time of the newest alert a balloon has come up for, or that was already there when it was held up. */
    private long ballooned = Long.MIN_VALUE;
    /* When the balloon came up, on the motion clock. */
    private double balloonAt;
    /* What moves on the screen now, or null. */
    @Nullable
    private Transition transition;
    /* The place last pressed, which an app opened from it grows out of. */
    @Nullable
    private MobileCanvas.Press lastPress;
    /* Where each app's icon was pressed last, which the app goes back into when it closes. */
    private final Map<OpenApp, MobileCanvas.Press> icons = new HashMap<>();
    /* What its lock lets go onto: the page and the app it showed when it locked. */
    private MobilePage resumePage = MobilePage.HOME;
    @Nullable
    private OpenApp resumeApp;
    /* The apps last open, the last one first, which its switcher shows. */
    private final List<OpenApp> recent = new ArrayList<>();

    /** The tab of the alerts' list that shows them all. */
    public static final int ALL_TAB = 1;
    private static final int TABS = 3;
    private static final int MOST_RECENT = 8;

    MobileSession(final UUID device) {
        // What is done in an app made by a player goes to where it runs, the device on the server.
        this(device, null);
    }

    /** The session of a telephone in an emulator, whose app {@code runs} is told what is done in. */
    MobileSession(final UUID device, @Nullable final Consumer<UiEventPayload> runs) {
        this.device = device;
        this.browser = new MobileBrowser(device);
        this.settings = new SettingsState(device);
        this.gallery = new GalleryState(device);
        this.own = new OwnAppState(runs != null ? runs : event -> {
            if (app != null && app.byPlayer()) {
                PacketDistributor.sendToServer(new PortableTouchPayload(device, app.own(), event));
            }
        });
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

    /** Its browser, and the page it shows. */
    public MobileBrowser browser() {
        return browser;
    }

    /** Where its settings are. */
    public SettingsState settings() {
        return settings;
    }

    /** Where its Clock is. */
    public ClockState clock() {
        return clock;
    }

    /** Where its Messenger is. */
    public MessengerState messenger() {
        return messenger;
    }

    /** Its Calculator. */
    public Calculator calculator() {
        return calculator;
    }

    /** Where its store is. */
    public StoreState store() {
        return store;
    }

    /** What its camera is set to. */
    CameraState camera() {
        return camera;
    }

    /** Where its gallery is. */
    GalleryState gallery() {
        return gallery;
    }

    /** Where its Soundfoundry is. */
    TunerState tuner() {
        return tuner;
    }

    /** Where its Files is. */
    FilesState files() {
        return files;
    }

    /** What is typed and drawn along in the app made by a player open on it. */
    OwnAppState own() {
        return own;
    }

    /** Whether it shows a picture or a video filling its glass, which is watched with the device on its side. */
    boolean wide() {
        return page == MobilePage.APP && app() == MobileApp.GALLERY && gallery.full()
                && GalleryAppView.open(this) != null;
    }

    /** Its lock, while it asks for a secret. */
    public LockPad pad() {
        return pad;
    }

    /** Its home's pages, and its icons being put in another order. */
    public MobileHome home() {
        return home;
    }

    /** What shows over its pages for a moment. */
    public MobileOverlay overlay() {
        return overlay;
    }

    /** The app open, {@link MobileApp#PLAYER} for one made by a player, or null for none. */
    @Nullable
    public MobileApp app() {
        return app == null ? null : app.app();
    }

    /** The app open, whoever made it, or null for none. */
    @Nullable
    OpenApp opened() {
        return app;
    }

    /** {@code opened} is on its screen at once, as the one app of an emulator is. */
    void opens(final OpenApp opened) {
        app = opened;
        page = MobilePage.APP;
        own.opened();
        scroll.top();
    }

    /** The app made by a player that opened the camera and waits for it, or null for none. */
    @Nullable
    OpenApp waits() {
        return waits;
    }

    public int tab() {
        return tab;
    }

    /** How many rows down a list drawn a row at a time is. */
    public int scroll() {
        return scroll.rows(MotionClock.now());
    }

    /** How far down the page is, to the pixel. */
    public MobileScroll scrolling() {
        return scroll;
    }

    public float slide() {
        return slide;
    }

    @Nullable
    public PortableAlert balloon() {
        return balloon;
    }

    /** The apps last open, the last one first. */
    List<OpenApp> recent() {
        return List.copyOf(recent);
    }

    /** What the open app, or the store, types into and goes back in, which its device's screen hands the letters to. */
    IMobileTyping typing() {
        return page == MobilePage.STORE ? store : switch (app()) {
            case BROWSER -> browser;
            case SETTINGS -> settings;
            case CLOCK -> clock;
            case MESSENGER -> messenger;
            case CALCULATOR -> calculator;
            case GALLERY -> gallery;
            // On Droidix the music player is Soundfoundry, and goes back as it does; the others' has no pages.
            case MUSIC, SOUNDFOUNDRY -> tuner;
            case FILES -> files;
            case PLAYER -> {
                final PhoneApp brought = BroughtAppView.on(device, app.own());
                yield brought == null ? own : BroughtAppView.typing(brought);
            }
            case null, default -> apps;
        };
    }

    /**
     * Held up: it shows what it was left showing, as its server keeps it, the app last open with it; locked, its lock,
     * which lets go onto that app. Only alerts that come from now on raise a balloon.
     */
    public void raised(final List<PortableAlert> alerts, final PortableShown shown) {
        // The page it was left on, whether it is locked or not.
        final MobilePage was = MobileDisplay.shownPage(shown.unlock());
        resumePage = was == MobilePage.LOCK ? MobilePage.HOME : was;
        resumeApp = OpenApp.kept(shown.app(), shown.own());
        page = shown.locked() ? MobilePage.LOCK : resumePage;
        app = resumeApp;
        if (page == MobilePage.APP && app == null) {
            page = MobilePage.HOME;
        }
        slide = 0.0F;
        balloon = null;
        transition = null;
        pad.close();
        home.rearrange(false);
        ballooned = alerts.isEmpty() ? Long.MIN_VALUE : alerts.getFirst().at();
    }

    /** Locks it by its Lock button: its lock, which lets go onto what it showed. */
    public void lock(final Consumer<PortableActionPayload> send) {
        if (page != MobilePage.LOCK) {
            restApps();
            resumePage = page;
            resumeApp = app;
            page = MobilePage.LOCK;
            slide = 0.0F;
            transition = null;
            home.rearrange(false);
        }
        pad.close();
        send.accept(PortableActionPayload.of(device, PortableActionPayload.Action.LOCK));
    }

    /** The server said how the device is set up: a try at its lock that was right lets it go. */
    void told(final MobileSetup setup, final Consumer<PortableActionPayload> send) {
        settings.told(setup, send);
        home.told(setup.settings().order());
        if (pad.told(setup)) {
            unlocked(send);
        }
    }

    /** What it shows now, as its server is told it: "PAGE", or "PAGE:app" with an app open. */
    public String shownName() {
        return page == MobilePage.APP && app != null ? page.name() + ":" + app.shownName() : page.name();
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

    /** What moves on the screen now, or null when nothing does. */
    @Nullable
    Transition transition() {
        return transition;
    }

    /** What moved has come to rest. */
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

    /** Scrolls a list by {@code rows} turns of the wheel. */
    public void scrollBy(final int rows) {
        scroll.turn(rows);
    }

    /** Does what {@code tap} says; what the server keeps is sent through {@code send}. */
    public void tap(final MobileTap tap, final Consumer<PortableActionPayload> send) {
        switch (tap.action()) {
            case UNLOCK -> {
                if (!pad.ask()) {
                    send.accept(action(PortableActionPayload.Action.UNLOCK, ""));
                    unlocked(send);
                }
            }
            case HOME -> goHome(send);
            case BACK -> back(send);
            case OPEN -> open(tap, send);
            case RUN -> {
                if (tap.run() != null) {
                    tap.run().run();
                }
            }
            // Each of these leaves the app open, as the home does: the Messenger hears the player has gone.
            case ALERTS -> {
                pullOver(MobilePage.ALERTS, send);
                send.accept(action(PortableActionPayload.Action.SEE_ALERTS, ""));
            }
            case STORE -> {
                store.tab(StoreState.Tab.OWN_APPS);
                leaveTo(MobilePage.STORE, send);
                send.accept(action(PortableActionPayload.Action.SHELF, ""));
            }
            case START -> leaveTo(page == MobilePage.START ? MobilePage.HOME : MobilePage.START, send);
            case PROGRAMS -> pullOver(MobilePage.PROGRAMS, send);
            case CONTROL -> pullOver(MobilePage.CONTROL, send);
            case SWITCHER -> leaveTo(MobilePage.SWITCHER, send);
            case TAB -> {
                tab = Math.floorMod(tap.tab(), TABS);
                scroll.top();
            }
            case CLEAR_ALERTS -> send.accept(action(PortableActionPayload.Action.CLEAR_ALERTS, ""));
            case DISMISS -> {
                balloon = null;
                send.accept(action(PortableActionPayload.Action.SEE_ALERTS, ""));
            }
            case DRAG -> {
                // Its screen tells it where the finger is, as it goes.
            }
        }
    }

    /** Takes {@code gone} off the apps last open, as throwing its card away does; one made by a player ends. */
    void forget(final OpenApp gone) {
        recent.remove(gone);
        if (gone.byPlayer()) {
            PacketDistributor.sendToServer(action(PortableActionPayload.Action.OWN_END, gone.own()));
        }
    }

    /** Takes them all off. */
    void forgetAll() {
        List.copyOf(recent).forEach(this::forget);
    }

    /** It was erased: it starts again, as it came from its maker. */
    public void erased() {
        settings.first();
        recent.clear();
        icons.clear();
        app = null;
        resumeApp = null;
        resumePage = MobilePage.HOME;
        transition = null;
        balloon = null;
        go(MobilePage.LOCK);
    }

    /** The device was put down with an app open: the Messenger lets its room know the player has gone. */
    public void putDown(final Consumer<PortableActionPayload> send) {
        leaveApp(send);
        pad.close();
        home.rearrange(false);
        transition = null;
    }

    /* Its lock lets go onto what it showed when it locked: the app open then, or its home, whose icons come in. */
    private void unlocked(final Consumer<PortableActionPayload> send) {
        app = resumeApp;
        go(resumePage == MobilePage.APP && app == null ? MobilePage.HOME : resumePage);
        if (page == MobilePage.HOME) {
            transition = new Transition(Kind.UNLOCKED, null, null, MotionClock.now());
        } else if (app != null) {
            apps.askSoon();
            startOwn(send);
        }
        // Its server hears at once what it shows, for whatever is done on it next.
        send.accept(action(PortableActionPayload.Action.SHOWN, shownName()));
        if (PortableApps.gallery(device) != null) {
            // Locked, it was told only of the picture behind its lock.
            send.accept(action(PortableActionPayload.Action.GALLERY, ""));
        }
    }

    private void goHome(final Consumer<PortableActionPayload> send) {
        if (page == MobilePage.LOCK) {
            return;
        }
        if (page == MobilePage.HOME) {
            // At home already, it stops the icons being moved, then goes to the first page.
            if (!home.rearranging()) {
                home.pager().show(0);
            }
            home.rearrange(false);
            return;
        }
        closing();
        leaveApp(send);
        go(MobilePage.HOME);
    }

    private void back(final Consumer<PortableActionPayload> send) {
        balloon = null;
        if (page == MobilePage.LOCK) {
            pad.close();
            return;
        }
        if (page == MobilePage.HOME) {
            home.rearrange(false);
            return;
        }
        // The camera an app opened goes back to that app.
        if (page == MobilePage.APP && app() == MobileApp.CAMERA && waits != null) {
            cameraDone(send);
            return;
        }
        // An app goes back inside itself first, the browser through the pages it saw, and only then home.
        if ((page == MobilePage.APP || page == MobilePage.STORE) && typing().back()) {
            scroll.top();
            apps.askSoon();
            return;
        }
        // The Wi-Fi page is one of the settings, which it was opened out of.
        if (page == MobilePage.APP && app() == MobileApp.WIFI) {
            open(MobileTap.SETTINGS, send);
            return;
        }
        closing();
        leaveApp(send);
        go(MobilePage.HOME);
    }

    private void open(final MobileTap tap, final Consumer<PortableActionPayload> send) {
        leaveApp(send);
        app = tap.opens();
        if (app == null) {
            return;
        }
        waits = null;
        // It grows out of the place pressed for it, which it goes back into when it closes.
        final MobileCanvas.Press from = lastPress != null && lastPress.tap() == tap ? lastPress : null;
        if (from != null) {
            icons.put(app, from);
        }
        transition = new Transition(Kind.APP_OPENS, app, from, MotionClock.now());
        go(MobilePage.APP);
        balloon = null;
        apps.askSoon();
        if (app() == MobileApp.SETTINGS) {
            settings.first();
        }
        remember(app);
        if (app() == MobileApp.ALERTS) {
            send.accept(action(PortableActionPayload.Action.SEE_ALERTS, ""));
        }
        startOwn(send);
    }

    /** The app made by a player on the glass opened the camera: it comes up over it, until a picture is taken. */
    void openCamera(final Consumer<PortableActionPayload> send) {
        final OpenApp from = app;
        if (from == null || !from.byPlayer()) {
            return;
        }
        open(MobileTap.open(MobileApp.CAMERA), send);
        waits = from;
        newest = newest(PortableApps.gallery(device));
        send.accept(action(PortableActionPayload.Action.SHOWN, shownName()));
    }

    /** The device's gallery came: a picture newer than when an app opened the camera is the one it waits for. */
    void galleryCame(final PortableGalleryPayload gallery, final Consumer<PortableActionPayload> send) {
        // Under its lock the camera waits on, but nothing opens over the lock.
        if (waits == null || page != MobilePage.APP || app() != MobileApp.CAMERA) {
            return;
        }
        if (newest < 0) {
            newest = newest(gallery);
        } else if (newest(gallery) > newest) {
            cameraDone(send);
        }
    }

    /* The number of the newest picture of a gallery, or less than nought for one never told. */
    private static int newest(@Nullable final PortableGalleryPayload gallery) {
        return gallery == null ? -1 : gallery.pictures().isEmpty() ? 0 : gallery.pictures().getLast().number();
    }

    /** The camera an app opened is done with, a picture taken or not: that app is on the glass again. */
    void cameraDone(final Consumer<PortableActionPayload> send) {
        final OpenApp back = waits;
        if (back != null) {
            open(MobileTap.open(back), send);
            send.accept(action(PortableActionPayload.Action.SHOWN, shownName()));
        }
    }

    /* An app made by a player runs on the server, which starts it, or goes on with it, as it is opened. */
    private void startOwn(final Consumer<PortableActionPayload> send) {
        if (page == MobilePage.APP && app != null && app.byPlayer()) {
            own.opened();
            send.accept(action(PortableActionPayload.Action.OWN_OPEN, app.own()));
        }
    }

    /* The app opened is the first of those last open; the system's own Wi-Fi page is no app of its own. */
    private void remember(final OpenApp opened) {
        if (opened.app() == MobileApp.WIFI) {
            return;
        }
        recent.remove(opened);
        recent.addFirst(opened);
        while (recent.size() > MOST_RECENT) {
            recent.removeLast();
        }
    }

    /* Leaves the app open, if any: the Messenger is told the player left it. */
    private void leaveApp(final Consumer<PortableActionPayload> send) {
        restApps();
        if (page == MobilePage.APP && app() == MobileApp.MESSENGER) {
            send.accept(MessengerAppView.action(device, MessengerAct.CLOSE, "", List.of()));
        }
        apps.typeInto(MobileAppState.Field.NONE);
        browser.engine().escaped();
        // A Menu left open is shut with the app, so the next one does not open on it and lose a Back to it.
        apps.closeMenu();
    }

    /* What an app does only while it is on the glass stops: a video playing pauses, one its camera takes ends. */
    private void restApps() {
        gallery.rest();
        final CameraVideos.Filming filming = CameraVideos.of(device);
        if (filming != null && !filming.screen()) {
            CameraVideos.stop();
        }
    }

    /* Leaves the app open, if any, for the page {@code to}. */
    private void leaveTo(final MobilePage to, final Consumer<PortableActionPayload> send) {
        leaveApp(send);
        home.rearrange(false);
        go(to);
    }

    /* The page {@code to} is drawn over the one shown, from its edge of the screen. */
    private void pullOver(final MobilePage to, final Consumer<PortableActionPayload> send) {
        leaveTo(to, send);
        if (to != MobilePage.PROGRAMS) {
            // The song playing shows among its alerts and its controls.
            send.accept(action(PortableActionPayload.Action.MUSIC, ""));
        }
        transition = new Transition(Kind.PAGE_IN, null, null, MotionClock.now());
    }

    /* An app open closes back into the place it was opened from; a page drawn over the home goes back out. */
    private void closing() {
        if (page == MobilePage.APP && app != null) {
            transition = new Transition(Kind.APP_CLOSES, app, icons.get(app), MotionClock.now());
        } else if (page == MobilePage.ALERTS || page == MobilePage.PROGRAMS || page == MobilePage.CONTROL) {
            transition = new Transition(Kind.PAGE_OUT, null, null, MotionClock.now(), page);
        }
    }

    /* Goes to {@code to}, at the top of it; away from the camera an app opened, that app waits for it no more. */
    private void go(final MobilePage to) {
        if (to != MobilePage.APP) {
            waits = null;
        }
        page = to;
        scroll.top();
        slide = 0.0F;
    }

    private PortableActionPayload action(final PortableActionPayload.Action action, final String named) {
        return PortableActionPayload.named(device, action, named);
    }

    /** What moves on a portable's screen. */
    public enum Kind {
        /** An app grows out of its icon. */
        APP_OPENS,
        /** An app goes back into it. */
        APP_CLOSES,
        /** The lock let go: the home's icons come in. */
        UNLOCKED,
        /** A page is drawn over the home from an edge of the screen. */
        PAGE_IN,
        /** It goes back out. */
        PAGE_OUT
    }

    /**
     * Something moving on the screen now.
     *
     * @param kind what moves
     * @param app  the app opening or closing; null for the rest
     * @param from the place it grows out of and goes back into, or null to grow out of the screen's middle
     * @param at   when it began, on the motion clock
     * @param page the page going back out, for {@link Kind#PAGE_OUT}; null for the rest
     */
    record Transition(Kind kind, @Nullable OpenApp app, @Nullable MobileCanvas.Press from, double at,
                      @Nullable MobilePage page) {

        Transition(final Kind kind, @Nullable final OpenApp app, @Nullable final MobileCanvas.Press from,
                   final double at) {
            this(kind, app, from, at, null);
        }
    }
}
