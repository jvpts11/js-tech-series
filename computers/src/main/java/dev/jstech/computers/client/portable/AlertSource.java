/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.portable.MobileApp;
import dev.jstech.computers.portable.PortableAlert;
import dev.jstech.computers.portable.app.AppCard;

/**
 * Where an alert is from, as a portable's lock, its banner and its list of alerts show it: the network, or one of the
 * device's apps.
 *
 * @param glyph the icon beside it
 * @param name  the name over it
 * @param tap   what touching it opens
 */
record AlertSource(String glyph, String name, MobileTap tap) {

    /** Where {@code alert} is from. */
    static AlertSource of(final PortableAlert alert) {
        final MobileApp app = alert.fromNetwork() ? null : MobileApp.byName(alert.app());
        final AppCard own = alert.fromNetwork() || app != null ? null : OwnAppViews.card(alert.app());
        if (own != null) {
            return new AlertSource(OwnIcons.glyph(own.id()), own.title(), MobileTap.open(OpenApp.own(own.id())));
        }
        return app == null ? new AlertSource(MobileArt.glyph(MobileApp.NETWORK), MobileParts.name(MobileApp.NETWORK),
                MobileTap.open(MobileApp.ALERTS))
                : new AlertSource(MobileArt.glyph(app), MobileParts.name(app), MobileTap.open(app));
    }
}
