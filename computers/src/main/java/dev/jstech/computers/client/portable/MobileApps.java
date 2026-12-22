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
import dev.jstech.computers.portable.PortableModel;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * The portables' apps on the player's game (computers/docs/design/wireless.md): which view draws each, drawing the
 * open one in its family's look, asking the server again while it is open, and the keys typed into it.
 */
public final class MobileApps {

    private static final NetworkAppView NETWORK = new NetworkAppView();
    private static final AlertsAppView ALERTS = new AlertsAppView();
    private static final BrowserAppView BROWSER = new BrowserAppView();
    private static final MessengerAppView MESSENGER = new MessengerAppView();
    private static final CameraAppView CAMERA = new CameraAppView();
    private static final GalleryAppView GALLERY = new GalleryAppView();
    private static final MapsAppView MAPS = new MapsAppView();
    private static final ProspectingAppView PROSPECTING = new ProspectingAppView();
    private static final WalletAppView WALLET = new WalletAppView();
    private static final WifiAppView WIFI = new WifiAppView();
    private static final NotesAppView NOTES = new NotesAppView();
    private static final MusicAppView MUSIC = new MusicAppView();
    private static final SoundfoundryAppView SOUNDFOUNDRY = new SoundfoundryAppView();
    private static final SettingsAppView SETTINGS = new SettingsAppView();
    private static final ClockAppView CLOCK = new ClockAppView();
    private static final CalculatorAppView CALCULATOR = new CalculatorAppView();
    private static final WeatherAppView WEATHER = new WeatherAppView();
    private static final FilesAppView FILES = new FilesAppView();
    private static final OwnAppView PLAYER = new OwnAppView();
    /* How often the store asks again for what players published, in ticks. */
    private static final int STORE_EVERY = 100;

    private MobileApps() {
    }

    /** The view of {@code app} on a {@code model}: Droidix's music player is Soundfoundry, the others' their own. */
    @Nullable
    public static IMobileAppView of(final MobileApp app, final PortableModel model) {
        if (app.isSoundfoundry(model.system().family())) {
            return SOUNDFOUNDRY;
        }
        return switch (app) {
            case NETWORK -> NETWORK;
            case ALERTS -> ALERTS;
            case BROWSER -> BROWSER;
            case MESSENGER -> MESSENGER;
            case CAMERA -> CAMERA;
            case GALLERY -> GALLERY;
            case MAPS -> MAPS;
            case PROSPECTING -> PROSPECTING;
            case CRYPTO_WALLET -> WALLET;
            case WIFI -> WIFI;
            case NOTES -> NOTES;
            case MUSIC -> MUSIC;
            case SOUNDFOUNDRY -> SOUNDFOUNDRY;
            case FILES -> FILES;
            case PLAYER -> PLAYER;
            case SETTINGS -> SETTINGS;
            case CLOCK -> CLOCK;
            case CALCULATOR -> CALCULATOR;
            case WEATHER -> WEATHER;
        };
    }

    /**
     * Draws the app open in {@code frame} with {@code kit}, its page from {@code top}; false when it has no view and
     * the look draws its own shell.
     */
    public static boolean paint(final MobileCanvas c, final MobileFrame frame, final IAppKit kit, final float top) {
        final MobileSession session = frame.session();
        final IMobileAppView view = frame.app() == null ? null : of(frame.app(), frame.model());
        if (session == null || view == null) {
            return false;
        }
        final AppPage page = new AppPage(c, frame, kit, session, top);
        view.paint(page);
        page.finish();
        return true;
    }

    /** Whether {@code app}'s page in {@code f} is dark in {@code kit}'s look: as it is, or with a picture open. */
    static boolean dark(final IAppKit kit, final MobileFrame f, final MobileApp app) {
        return kit.dark(app) || app == MobileApp.GALLERY && f.session() != null
                && GalleryAppView.open(f.session()) != null;
    }

    /** Whether the app open fills the glass, the status bar too: a picture or a video seen whole. */
    static boolean fills(final MobileFrame f) {
        return f.session() != null && f.session().wide();
    }

    /** Asks the server again for what the app open on a {@code model} shows, when it is due, at the game time. */
    public static void tick(final MobileSession session, final PortableModel model, final long now) {
        // A note closed with changes goes to the device whatever the screen shows now.
        NotesAppView.flush(session.device(), session.apps());
        if (session.page() == MobilePage.STORE && session.apps().dueToAsk(now, STORE_EVERY)) {
            StoreShelf.ask(session.device());
        }
        if (session.page() != MobilePage.APP || session.app() == null) {
            return;
        }
        final IMobileAppView view = of(session.app(), model);
        if (view != null && session.apps().dueToAsk(now, view.askEvery())) {
            final PortableActionPayload ask = view.ask(session.device(), session.apps());
            if (ask != null) {
                PacketDistributor.sendToServer(ask);
            }
        }
    }

    /** Types {@code letter} into the open app's field; false when none takes it. */
    public static boolean typed(final MobileSession session, final char letter) {
        return types(session) && session.typing().type(letter);
    }

    /** Takes the last letter of what the open app is typing; false when it types nothing. */
    public static boolean erased(final MobileSession session) {
        return types(session) && session.typing().erase();
    }

    /** The open app's Enter: sends what was typed, where a field sends; false when none does. */
    public static boolean entered(final MobileSession session) {
        if (session.page() != MobilePage.APP) {
            return false;
        }
        // In a note, Enter starts a new line, as a phone's keyboard does there.
        if (session.app() == MobileApp.NOTES) {
            return session.apps().newLine();
        }
        if (session.app() == MobileApp.MESSENGER) {
            MESSENGER.send(session.device(), session.apps());
            return true;
        }
        return session.typing().enter();
    }

    /* Whether what is typed goes in what the device shows: an app open, or the store with its search. */
    private static boolean types(final MobileSession session) {
        return session.page() == MobilePage.APP || session.page() == MobilePage.STORE;
    }
}
