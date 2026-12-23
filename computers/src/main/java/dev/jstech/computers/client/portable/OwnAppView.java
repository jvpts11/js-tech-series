/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.api.client.PhoneApp;
import dev.jstech.computers.client.portable.IAppKit.Tone;
import dev.jstech.computers.client.portable.MobileArt.IconStyle;
import dev.jstech.computers.client.portable.MobileCanvas.Align;
import dev.jstech.computers.operation.payload.UiWindowPayload;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload.Action;
import dev.jstech.computers.operation.payload.portable.PortableAppPayload;
import dev.jstech.computers.operation.payload.portable.PortableAppPayload.Stands;
import dev.jstech.computers.portable.MobileApp;
import dev.jstech.computers.portable.MobileFamily;
import dev.jstech.computers.portable.app.AppCard;
import dev.jstech.computers.portable.app.AppPermission;
import dev.jstech.core.client.motion.MotionClock;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.UUID;
import org.jetbrains.annotations.Nullable;

/**
 * An app made by a player, on the screen of the portable it is open on (computers/docs/design/wireless.md): the parts
 * its program put in its window, each drawn as the device's own system draws one, by {@link OwnAppParts}; the
 * question its device asks when the app first wants the camera, the location or the notifications; and, when it stops
 * on a mistake, what went wrong.
 */
@TextHolder
final class OwnAppView implements IMobileAppView {

    static final TextKey ALLOW = TextKey.of("jsc.mobile.own.allow", "Allow");
    static final TextKey DENY = TextKey.of("jsc.mobile.own.deny", "Deny");
    static final TextKey OK = TextKey.of("jsc.mobile.own.ok", "OK");
    static final TextKey DONT_ALLOW = TextKey.of("jsc.mobile.own.dont_allow", "Don't Allow");
    static final TextKey HAS_STOPPED = TextKey.of("jsc.mobile.own.has_stopped", "%s has stopped");
    static final TextKey OPEN_AGAIN = TextKey.of("jsc.mobile.own.open_again", "Open again");
    static final TextKey CLOSE = TextKey.of("jsc.mobile.own.close", "Close");

    private static final int ASK_EVERY = 20;
    private static final float ICON = 34;

    @Override
    public int askEvery() {
        return ASK_EVERY;
    }

    /* Its server tells it what the app shows as it changes; it is asked only while nothing came. */
    @Override
    @Nullable
    public PortableActionPayload ask(final UUID device, final MobileAppState state) {
        final OpenApp open = PortableViews.session(device).opened();
        return open == null || !open.byPlayer() || OwnAppViews.of(device, open.own()) != null
                || BroughtAppView.on(device, open.own()) != null ? null
                : PortableActionPayload.named(device, Action.OWN_OPEN, open.own());
    }

    @Override
    public void paint(final AppPage page) {
        final String id = page.frame().own();
        final PhoneApp brought = BroughtAppView.on(page.device(), id);
        if (brought != null) {
            BroughtAppView.paint(page, brought);
            return;
        }
        final PortableAppPayload told = OwnAppViews.of(page.device(), id);
        final AppCard card = OwnAppViews.card(id);
        final String name = card == null ? MobileParts.name(MobileApp.PLAYER) : card.title();
        final MobileCanvas c = page.c();
        final IAppKit kit = page.kit();
        if (told != null && told.stands() == Stands.FAILED) {
            splash(page, card, name);
            kit.dialog(c, MobileTexts.say(HAS_STOPPED.with(name)), MobileTexts.say(told.said()),
                    new IAppKit.Entry(MobileTexts.say(CLOSE), MobileTap.HOME),
                    new IAppKit.Entry(MobileTexts.say(OPEN_AGAIN), MobileTap.run(() -> {
                        OwnAppViews.opening(page.device(), id);
                        page.send(PortableActionPayload.named(page.device(), Action.OWN_OPEN, id));
                    })));
            return;
        }
        if (told == null || told.window().isEmpty()) {
            splash(page, card, name);
        } else {
            window(page, id, told.window().get(), name);
        }
        if (told != null) {
            told.asking().ifPresent(permission -> asks(page, told, permission, name));
        }
    }

    /* What its program put in its window, under its title, on a page as long as it needs. */
    private static void window(final AppPage page, final String id, final UiWindowPayload window, final String name) {
        final MobileCanvas c = page.c();
        final float top = page.kit().heading(c, page.top(), window.title().isEmpty() ? name : window.title());
        final MobileScroll scroll = page.session().scrolling();
        final float down = scroll.at(MotionClock.now());
        final UUID device = page.device();
        final OwnAppParts parts = new OwnAppParts(c, page.kit(), page.frame().model().system(), page.session().own(),
                (canvas, path, x, y, w, h) -> OwnPictures.draw(canvas, device, id, path, x, y, w, h), window);
        final float[] end = new float[1];
        c.clipped(0, top, c.width(), page.bottom() - top, () -> end[0] = parts.paint(top + 2 - down));
        scroll.limit(end[0] + down - page.bottom() + 4, page.frame().model().system().family() == MobileFamily.QOS
                && !MotionClock.reduced());
    }

    /* What its device asks its player for the app, over the page, which waits for the answer. */
    private static void asks(final AppPage page, final PortableAppPayload told, final AppPermission permission,
                             final String name) {
        final boolean qos = page.frame().model().system().family() == MobileFamily.QOS;
        page.kit().dialog(page.c(), MobileTexts.say(permission.question().with(name)), MobileTexts.say(told.said()),
                answer(page, told.app(), permission, false, qos ? DONT_ALLOW : DENY),
                answer(page, told.app(), permission, true, qos ? OK : ALLOW));
    }

    private static IAppKit.Entry answer(final AppPage page, final String id, final AppPermission permission,
                                        final boolean yes, final TextKey word) {
        return new IAppKit.Entry(MobileTexts.say(word), MobileTap.run(() -> page.send(PortableActionPayload.texted(
                page.device(), Action.OWN_ALLOW, id, permission.serializedName(), yes ? 1L : 0L))));
    }

    /* Before it shows anything: its icon and its name, as a phone's app shows while it starts. */
    private static void splash(final AppPage page, @Nullable final AppCard card, final String name) {
        final MobileCanvas c = page.c();
        final float middle = c.height() * 0.4F;
        OwnIcons.draw(c, IconStyle.of(page.frame().model().system()), card, (c.width() - ICON) / 2.0F,
                middle - ICON / 2, ICON);
        c.text(c.fit(name, c.width() - 12, MobileCanvas.NORMAL), c.width() / 2.0F, middle + ICON / 2 + 6,
                page.kit().ink(Tone.TEXT), MobileCanvas.NORMAL, Align.CENTRE, false);
    }
}
