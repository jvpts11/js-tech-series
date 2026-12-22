/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.client.portable.IAppKit.Tone;
import dev.jstech.computers.portable.MobileApp;
import dev.jstech.computers.portable.MobileSetting;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;

/**
 * What an app that goes by where the device is shows while its settings keep that from it
 * (computers/docs/design/wireless.md): that the location is off, and the way to the switch.
 */
@TextHolder
final class LocationOff {

    static final TextKey OFF = TextKey.of("jsc.mobile.location_off", "Location is off");
    static final TextKey WHY = TextKey.of("jsc.mobile.location_off.why", "%s needs to know where this device is.");
    static final TextKey TURN_ON = TextKey.of("jsc.mobile.location_off.turn_on", "Open Settings");

    private static final float BUTTON = 74;

    private LocationOff() {
    }

    /** Draws it in the place of {@code app}'s page; false when the app may know where the device is. */
    static boolean paint(final AppPage page, final MobileApp app) {
        final MobileFrame f = page.frame();
        if (!MobileSetting.LOCATION.on(f.model()) || f.on(MobileSetting.LOCATION)) {
            return false;
        }
        final MobileCanvas c = page.c();
        final IAppKit kit = page.kit();
        kit.ground(c, MobileApp.SETTINGS);
        kit.bar(c, app, page.top(), MobileParts.name(app, f.model().system()), null, false);
        final List<String> why = c.wrap(MobileTexts.say(WHY.with(MobileParts.name(app, f.model().system()))),
                c.width() - 24, kit.style().small());
        float y = c.height() * 0.36F;
        c.text(MobileTexts.say(OFF), c.width() / 2.0F, y, kit.ink(Tone.TEXT), MobileCanvas.NORMAL,
                MobileCanvas.Align.CENTRE, true);
        y += 14;
        for (final String line : why) {
            kit.note(c, y, line, Tone.DIM);
            y += 9;
        }
        kit.button(c, (c.width() - BUTTON) / 2, y + 5, BUTTON, MobileTexts.say(TURN_ON), true, MobileTap.run(() -> {
            page.session().tap(MobileTap.open(MobileApp.SETTINGS), page::send);
            page.session().settings().open(SettingsPage.PRIVACY);
        }));
        return true;
    }
}
