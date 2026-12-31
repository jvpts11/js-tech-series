/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.operation.payload.UiWindowPayload;
import dev.jstech.computers.operation.payload.portable.PortableAppPayload;
import dev.jstech.computers.operation.payload.portable.PortableAppPayload.Stands;
import dev.jstech.computers.operation.payload.portable.PortableAppPicturePayload;
import dev.jstech.computers.operation.payload.portable.PortableDownloadsPayload;
import dev.jstech.computers.operation.payload.portable.PortableFilesPayload;
import dev.jstech.computers.operation.payload.portable.PortableShelfPayload;
import dev.jstech.computers.operation.payload.portable.PortableViewPayload;
import dev.jstech.computers.portable.MobileApp;
import dev.jstech.computers.portable.app.AppCard;
import dev.jstech.computers.portable.store.AppDownloads;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * What the player's game was last told of the apps made by players on its player's portables
 * (computers/docs/design/wireless.md): what the open one shows, the stores' shelves and the packages among a device's
 * files. All of it is let go when the player leaves the world.
 */
public final class OwnAppViews {

    private static final Map<UUID, PortableAppPayload> OPEN = new HashMap<>();
    private static final Map<UUID, PortableShelfPayload> SHELVES = new HashMap<>();
    private static final Map<UUID, PortableDownloadsPayload> DOWNLOADS = new HashMap<>();
    private static final Map<UUID, PortableFilesPayload> FILES = new HashMap<>();

    private OwnAppViews() {
    }

    /** What an app shows came: what did not change of it stays as it was. */
    public static void take(final PortableAppPayload told) {
        final PortableAppPayload before = OPEN.get(told.device());
        final boolean same = before != null && before.app().equals(told.app());
        OPEN.put(told.device(), told.window().isPresent() || !same ? told
                : new PortableAppPayload(told.device(), told.app(), told.stands(), before.window(), told.asking(),
                        told.said(), told.work()));
        final MobileSession session = PortableViews.session(told.device());
        final OpenApp open = session.opened();
        if (open == null || !open.byPlayer() || !open.own().equals(told.app()) || session.page() != MobilePage.APP) {
            return;
        }
        told.window().ifPresent(session.own()::told);
        if (told.stands() != Stands.RUNNING || told.asking().isPresent()) {
            session.own().deaf();
        }
        if (told.stands() == Stands.CLOSED) {
            session.forget(open);
            session.tap(MobileTap.HOME, PacketDistributor::sendToServer);
        } else if (told.stands() == Stands.IN_CAMERA && session.waits() == null) {
            session.openCamera(PacketDistributor::sendToServer);
        }
    }

    /** The store's shelf of apps made by players came. */
    public static void take(final PortableShelfPayload told) {
        SHELVES.put(told.device(), told);
    }

    /** How far the apps on their way to a device have come. */
    public static void take(final PortableDownloadsPayload told) {
        DOWNLOADS.put(told.device(), told);
    }

    /** How the app {@code id} is coming to {@code device}, or null when it is not on its way. */
    @Nullable
    static AppDownloads.Coming coming(@Nullable final UUID device, final String id) {
        final PortableDownloadsPayload told = device == null ? null : DOWNLOADS.get(device);
        if (told != null) {
            for (final AppDownloads.Coming one : told.coming()) {
                if (one.id().equals(id)) {
                    return one;
                }
            }
        }
        return null;
    }

    /** What is on its way to {@code device}, or null when it was told nothing of it. */
    @Nullable
    static PortableDownloadsPayload downloads(final UUID device) {
        return DOWNLOADS.get(device);
    }

    /** The packages among a device's files came. */
    public static void take(final PortableFilesPayload told) {
        FILES.put(told.device(), told);
    }

    /** A picture of an app came. */
    public static void take(final PortableAppPicturePayload told) {
        OwnPictures.take(told);
    }

    /** What the app {@code id} shows on the device, or null when it was told nothing of it. */
    @Nullable
    static PortableAppPayload of(final UUID device, final String id) {
        final PortableAppPayload told = OPEN.get(device);
        return told != null && told.app().equals(id) ? told : null;
    }

    /** What an emulator's telephone shows, which no server tells of. */
    static void show(final PortableAppPayload told) {
        OPEN.put(told.device(), told);
    }

    /** The emulator's telephone {@code device} shows nothing more. */
    static void forget(final UUID device) {
        OPEN.remove(device);
    }

    /** The app {@code id} is opened again: what it last showed on the device is let go. */
    static void opening(final UUID device, final String id) {
        final PortableAppPayload told = of(device, id);
        if (told != null && told.stands() != Stands.RUNNING && told.stands() != Stands.IN_CAMERA) {
            OPEN.remove(device);
        }
    }

    /** How much of the processor of the device the app on its screen uses, in hundredths; none with none open. */
    static int work(final UUID device) {
        final PortableAppPayload told = OPEN.get(device);
        return told == null || !new OpenApp(MobileApp.PLAYER, told.app()).equals(PortableViews.session(device).opened())
                ? 0 : told.work();
    }

    @Nullable
    static PortableShelfPayload shelf(final UUID device) {
        return SHELVES.get(device);
    }

    @Nullable
    static PortableFilesPayload files(final UUID device) {
        return FILES.get(device);
    }

    /** What the app a player made that is open on {@code frame} goes by: its window's title, else its card's name. */
    static String named(final MobileFrame frame) {
        final PortableAppPayload told = frame.session() == null ? null : of(frame.session().device(), frame.own());
        final String title = told == null ? "" : told.window().map(UiWindowPayload::title).orElse("");
        if (!title.isEmpty()) {
            return title;
        }
        for (final PortableViewPayload.Own own : frame.owned()) {
            if (own.card().id().equals(frame.own())) {
                return own.card().title();
            }
        }
        final AppCard card = card(frame.own());
        return card == null ? MobileParts.name(MobileApp.PLAYER) : card.title();
    }

    /** The card of the app {@code id} on any of the player's devices or in their stores, or null when none has it. */
    @Nullable
    static AppCard card(final String id) {
        for (final PortableViewPayload view : PortableViews.all()) {
            for (final PortableViewPayload.Own own : view.own()) {
                if (own.card().id().equals(id)) {
                    return own.card();
                }
            }
        }
        for (final PortableShelfPayload shelf : SHELVES.values()) {
            for (final AppCard card : shelf.apps()) {
                if (card.id().equals(id)) {
                    return card;
                }
            }
        }
        return null;
    }

    /** Lets everything go, as the player leaves the world. */
    public static void clear() {
        OPEN.clear();
        SHELVES.clear();
        DOWNLOADS.clear();
        FILES.clear();
        OwnPictures.clear();
        BroughtAppView.forget();
    }
}
