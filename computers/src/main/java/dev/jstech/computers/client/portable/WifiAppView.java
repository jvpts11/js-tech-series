/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.operation.payload.portable.PortableActionPayload;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload.Action;
import dev.jstech.computers.operation.payload.portable.PortableWifiPayload;
import dev.jstech.computers.portable.MobileApp;
import dev.jstech.computers.portable.MobileSetting;
import dev.jstech.computers.wireless.WifiInReach;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.jetbrains.annotations.Nullable;

/**
 * A device's Wi-Fi page (computers/docs/design/wireless.md), in its family's look: the networks in reach by the
 * names their Network Managers gave them, the strongest first, a lock on those that ask for a password, the one it is
 * on marked. A tap joins a network: one it knows or an open one at once, one that asks for a password once it is
 * typed. A network it joined it joins again by itself.
 */
@TextHolder
final class WifiAppView implements IMobileAppView {

    private static final TextKey IN_REACH = TextKey.of("jsc.portable.wifi.in_reach", "Networks in reach");
    private static final TextKey NONE = TextKey.of("jsc.portable.wifi.none", "No Wi-Fi in reach");
    private static final TextKey TURNED_OFF = TextKey.of("jsc.portable.wifi.turned_off",
            "Wi-Fi is off: the device is on no network until it is turned on.");
    private static final TextKey CONNECTED = TextKey.of("jsc.portable.wifi.connected", "Connected");
    private static final TextKey SECURED = TextKey.of("jsc.portable.wifi.secured", "Secured");
    private static final TextKey OPEN = TextKey.of("jsc.portable.wifi.open", "Open");
    private static final TextKey KNOWN = TextKey.of("jsc.portable.wifi.known",
            "Known networks are joined by themselves.");
    private static final TextKey PASSWORD_FOR = TextKey.of("jsc.portable.wifi.password_for", "Password for \"%s\"");
    private static final TextKey PASSWORD = TextKey.of("jsc.portable.wifi.password", "Password");
    private static final TextKey JOIN = TextKey.of("jsc.portable.wifi.join", "Join");
    private static final TextKey CANCEL = TextKey.of("jsc.portable.wifi.cancel", "Cancel");
    private static final TextKey WRONG = TextKey.of("jsc.portable.wifi.wrong", "The password is not right.");
    /* How often it asks for what is in reach while it is open, in ticks. */
    private static final int ASK_EVERY = 40;
    /* A typed password is shown as dots, one a letter. */
    private static final char DOT = '•';
    /* How far apart the note's lines stand. */
    private static final float NOTE_LINE = 9;
    /* What is written for the signal's bars, and for the tick before them, to be drawn over. */
    private static final String BARS_ROOM = "    ";
    private static final String TICK_ROOM = "   ";
    /* What a row takes round a network's name and the word after it. */
    private static final float NAME_ROOM = 14;
    /* How much of its ink a bar the signal does not reach keeps. */
    private static final int UNLIT = 0x50;

    @Override
    public int askEvery() {
        return ASK_EVERY;
    }

    @Override
    @Nullable
    public PortableActionPayload ask(final UUID device, final MobileAppState state) {
        return PortableActionPayload.of(device, Action.WIFI);
    }

    @Override
    public void paint(final AppPage page) {
        final MobileCanvas c = page.c();
        final IAppKit kit = page.kit();
        final MobileAppState state = page.state();
        // Its arrow goes back to the settings, as it was opened out of them.
        float y = kit.bar(c, MobileApp.WIFI, page.top(), MobileParts.name(MobileApp.WIFI), null, true);
        final PortableWifiPayload wifi = PortableApps.wifi(page.device());
        if (!state.wifiAsked().isEmpty() && wifi != null) {
            password(page, wifi, y);
            return;
        }
        // The switch over the list: off, it joins none and looks for none.
        final boolean on = page.frame().on(MobileSetting.WIFI);
        y = kit.panel(c, y + 1, List.of(new IAppKit.Switch(MobileParts.name(MobileApp.WIFI), "", on,
                MobileTap.run(() -> page.send(PortableActionPayload.numbered(page.device(), Action.SET,
                        MobileSetting.WIFI.serializedName(), on ? 0L : 1L))))));
        if (!on) {
            kit.words(c, y, MobileTexts.say(TURNED_OFF));
            return;
        }
        if (wifi == null || wifi.networks().isEmpty()) {
            kit.note(c, y + 12, MobileTexts.say(NONE), IAppKit.Tone.DIM);
            return;
        }
        float row = kit.section(c, y + 2, MobileTexts.say(IN_REACH));
        // The note under the list, over as many lines as it takes, which the list leaves the room for.
        final List<String> lines = c.wrap(MobileTexts.say(KNOWN), c.width() - 16, MobileCanvas.SMALL);
        final float listEnd = page.bottom() - 4 - lines.size() * NOTE_LINE;
        final List<WifiInReach> networks = wifi.networks();
        final int rows = Math.max(1, (int) ((listEnd - row) / kit.rowPitch()));
        // As many as fit, from where the list has been scrolled to.
        final int from = page.firstRow(networks.size(), rows);
        for (int n = from; n < networks.size() && n < from + rows; n++) {
            final WifiInReach network = networks.get(n);
            final IAppKit.Tone tone = network.connected() ? IAppKit.Tone.GOOD : IAppKit.Tone.DIM;
            final float top = row;
            /*
             * Its name; what it is, the one it is on said so; and its signal, drawn over the room left for it. The
             * word gives way to a tick where the network's whole name would not fit beside it.
             */
            final String word = MobileTexts.say(network.connected() ? CONNECTED : network.secured() ? SECURED : OPEN);
            final boolean ticked = network.connected() && c.width(network.name() + word + BARS_ROOM, MobileCanvas.SMALL)
                    > c.width() - NAME_ROOM;
            row = kit.row(c, row, null, network.name(), (ticked ? TICK_ROOM : word) + BARS_ROOM, tone,
                    MobileTap.run(() -> pick(page, network)), network.connected());
            if (ticked) {
                c.glyph(MobileGlyphs.TICK, c.width() - 20, top + 4, kit.ink(tone), 1);
            }
            signal(c, c.width() - 12, top + 9, network.bars(), kit.ink(tone));
        }
        for (int i = 0; i < lines.size(); i++) {
            c.text(lines.get(i), 8, row + 4 + i * NOTE_LINE, kit.ink(IAppKit.Tone.DIM), MobileCanvas.SMALL);
        }
    }

    /* The four bars of a signal, each a little taller than the one before it, as many lit as it has. */
    private static void signal(final MobileCanvas c, final float x, final float foot, final int bars,
                               final int argb) {
        final int dim = (argb & 0xFFFFFF) | UNLIT << 24;
        for (int k = 0; k < 4; k++) {
            final int tall = 2 + k;
            c.rect(x + k * 2, foot - tall, 1, tall, k < bars ? argb : dim);
        }
    }

    /* A tap on a network: joined at once when it is open or known, its password asked otherwise. */
    private static void pick(final AppPage page, final WifiInReach network) {
        if (network.connected()) {
            return;
        }
        if (network.secured() && !network.known()) {
            page.state().askWifi(network.network());
            return;
        }
        page.send(new PortableActionPayload(page.device(), Action.WIFI_JOIN, network.network(), "",
                Optional.empty(), 0L));
        page.state().askSoon();
    }

    /* The password asked of a network that asks for one: its name, the field, Join and Cancel. */
    private static void password(final AppPage page, final PortableWifiPayload wifi, final float top) {
        final MobileCanvas c = page.c();
        final IAppKit kit = page.kit();
        final MobileAppState state = page.state();
        final float w = c.width();
        String name = state.wifiAsked();
        for (final WifiInReach network : wifi.networks()) {
            if (network.network().equals(state.wifiAsked())) {
                name = network.name();
            }
        }
        float y = kit.section(c, top + 2, MobileTexts.say(PASSWORD_FOR.with(name)));
        y = kit.field(c, 6, y, w - 12, String.valueOf(DOT).repeat(state.wifiPassword().length()),
                MobileTexts.say(PASSWORD), state.typing() == MobileAppState.Field.WIFI_PASSWORD,
                MobileTap.run(() -> state.typeInto(MobileAppState.Field.WIFI_PASSWORD)));
        if (state.wifiAsked().equals(wifi.refused())) {
            c.text(MobileTexts.say(WRONG), 8, y + 3, kit.ink(IAppKit.Tone.BAD), MobileCanvas.SMALL);
        }
        final float half = (w - 16) / 2;
        kit.button(c, 6, y + 14, half, MobileTexts.say(CANCEL), false, MobileTap.run(state::closeWifi));
        kit.button(c, 10 + half, y + 14, half, MobileTexts.say(JOIN), true, MobileTap.run(() -> {
            page.send(new PortableActionPayload(page.device(), Action.WIFI_JOIN, state.wifiAsked(),
                    state.wifiPassword(), Optional.empty(), 0L));
            state.closeWifi();
            state.askSoon();
        }));
    }
}
