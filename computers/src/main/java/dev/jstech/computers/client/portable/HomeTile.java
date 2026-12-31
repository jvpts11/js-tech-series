/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.operation.payload.portable.PortableDownloadsPayload;
import dev.jstech.computers.operation.payload.portable.PortableViewPayload;
import dev.jstech.computers.portable.HomeOrder;
import dev.jstech.computers.portable.MobileApp;
import dev.jstech.computers.portable.MobileFamily;
import dev.jstech.computers.portable.MobileSystem;
import dev.jstech.computers.portable.app.AppCard;
import dev.jstech.computers.portable.store.AppDownloads;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * An icon of a portable's home, its dock or its drawer (computers/docs/design/wireless.md).
 *
 * @param id        what it is known by: its app's name, or the store's
 * @param glyph     the name of the picture its icon is
 * @param label     its name, as it stands under it
 * @param tap       what pressing it does
 * @param badge     how many of its alerts are new, which its badge counts; 0 for no badge
 * @param removable whether its app can be taken off the device
 * @param coming    how its app is coming from the store, itself or its newer version; null when it is not on its way
 */
record HomeTile(String id, String glyph, String label, MobileTap tap, int badge, boolean removable,
                @Nullable AppDownloads.Coming coming) {

    /** The store's own name among the icons. */
    static final String STORE = HomeOrder.STORE;

    HomeTile(final String id, final String glyph, final String label, final MobileTap tap, final int badge,
             final boolean removable) {
        this(id, glyph, label, tap, badge, removable, null);
    }

    /** Every icon of {@code f}'s device, in the order its player put them in, those not moved after them. */
    static List<HomeTile> all(final MobileFrame f) {
        final MobileSystem system = f.model().system();
        final List<HomeTile> out = new ArrayList<>();
        for (final MobileApp app : f.apps()) {
            out.add(of(app, f));
        }
        // The apps made by players come after the systems' own, in the order they were installed.
        for (final PortableViewPayload.Own own : f.owned()) {
            out.add(of(OpenApp.own(own.card().id()), f));
        }
        final boolean named = system.family() == MobileFamily.FRAMES_POCKET;
        out.add(new HomeTile(STORE, STORE, MobileTexts.say(named ? MobileTexts.MARKETPLACE : MobileTexts.STORE),
                MobileTap.STORE, 0, false));
        out.add(of(MobileApp.SETTINGS, f));
        // qOS shows an app as soon as it is on its way, after the others, where it stays; the rest say so elsewhere.
        if (system.family() == MobileFamily.QOS && f.session() != null) {
            coming(f, out);
        }
        final List<String> order = f.session() == null ? f.setup().settings().order() : f.session().home().order();
        out.sort(Comparator.comparingInt(tile -> HomeOrder.placeIn(order, tile.id())));
        return out;
    }

    /* The apps on their way that are not on the device yet, and those that are whose newer version is. */
    private static void coming(final MobileFrame f, final List<HomeTile> out) {
        final PortableDownloadsPayload downloads = OwnAppViews.downloads(f.session().device());
        if (downloads == null) {
            return;
        }
        for (final AppDownloads.Coming one : downloads.coming()) {
            final MobileTap page = MobileTap.STORE;
            // The first qOS wrote what it was doing under the icon instead of its name.
            final String says = MobileTexts.say(downloads.going() ? StoreWords.LOADING : StoreWords.WAITING);
            int at = -1;
            for (int n = 0; n < out.size(); n++) {
                if (out.get(n).id().equals(one.id())) {
                    at = n;
                }
            }
            if (at >= 0) {
                final HomeTile here = out.get(at);
                out.set(at, new HomeTile(here.id(), here.glyph(), here.label(), page, 0, false, one));
                continue;
            }
            final MobileApp app = MobileApp.byName(one.id());
            final AppCard card = app == null ? OwnAppViews.card(one.id()) : null;
            final String name = app != null ? MobileParts.label(app, f.model().system()) : card == null ? ""
                    : card.title();
            out.add(new HomeTile(one.id(), app == null ? OwnIcons.glyph(one.id()) : MobileArt.glyph(app),
                    f.model().system() == MobileSystem.QOS_2007 ? says : name, page, 0, false, one));
        }
    }

    /** The icon of {@code app} on {@code f}'s device, whoever made it. */
    static HomeTile of(final OpenApp app, final MobileFrame f) {
        if (!app.byPlayer()) {
            return of(app.app(), f);
        }
        final AppCard card = OwnAppViews.card(app.own());
        return new HomeTile(app.own(), OwnIcons.glyph(app.own()), card == null ? MobileParts.name(app.app())
                : card.title(), MobileTap.open(app), (int) f.unseen().stream().filter(alert ->
                alert.app().equals(app.own())).count(), true);
    }

    /** The icon of {@code app} on {@code f}'s device. */
    static HomeTile of(final MobileApp app, final MobileFrame f) {
        return new HomeTile(app.serializedName(), MobileArt.glyph(app), MobileParts.label(app, f.model().system()),
                MobileTap.open(app), (int) f.unseen().stream().filter(alert ->
                alert.app().equals(app.serializedName())).count(), !app.fromTheFactory() && !app.partOfTheSystem());
    }
}
