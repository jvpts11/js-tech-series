/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.operation.payload.portable.PortableViewPayload;
import dev.jstech.computers.portable.MobileApp;
import dev.jstech.computers.portable.MobileFamily;
import dev.jstech.computers.portable.MobileSystem;
import dev.jstech.computers.portable.app.AppCard;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * An icon of a portable's home, its dock or its drawer (computers/docs/design/wireless.md).
 *
 * @param id        what it is known by: its app's name, or the store's
 * @param glyph     the name of the picture its icon is
 * @param label     its name, as it stands under it
 * @param tap       what pressing it does
 * @param badge     how many of its alerts are new, which its badge counts; 0 for no badge
 * @param removable whether its app can be taken off the device
 */
record HomeTile(String id, String glyph, String label, MobileTap tap, int badge, boolean removable) {

    /** The store's own name among the icons. */
    static final String STORE = "store";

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
        final List<String> order = f.session() == null ? f.setup().settings().order() : f.session().home().order();
        if (!order.isEmpty()) {
            out.sort(Comparator.comparingInt(tile -> order.contains(tile.id()) ? order.indexOf(tile.id())
                    : order.size()));
        }
        return out;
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
