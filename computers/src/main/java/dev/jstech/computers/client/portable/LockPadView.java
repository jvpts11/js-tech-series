/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.portable.IAppKit.Tone;
import dev.jstech.computers.client.portable.MobileCanvas.Align;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload.Action;
import dev.jstech.computers.portable.MobileApp;
import dev.jstech.computers.portable.MobileFamily;
import dev.jstech.computers.portable.MobileLock;
import dev.jstech.computers.portable.MobileSystem;
import dev.jstech.computers.portable.PortableLock;
import dev.jstech.core.client.motion.MotionClock;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.TextKey;
import java.util.function.Consumer;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * A portable asking for its lock's secret (computers/docs/design/wireless.md), over its lock and in its settings as it
 * is changed: the round digits over the blurred wallpaper of qOS, the grey keys of its first look, Droidix's plain
 * digits or its nine dots with the pattern drawn over them, and Frames Pocket's password and its push buttons.
 */
@PaletteHolder
final class LockPadView {

    /** The colours of the digits and the dots, as the approved pictures drew them. */
    private static final Palette<Colours> COLOURS = Palettes.declare(JsComputers.MODID, "mobile/lock_pad",
            new Colours(0xFFFFFFFF, 0x3CFFFFFF, 0xFFC8D0DC, 0xFF78B4FF, 0xFF141C2E, 0xFF1E2B40, 0xFF000000, 0xFF2C3542,
                    0xFF5A6678, 0xFFFF6B60, 0xFF20242A, 0xFFE5E5EA, 0xFFB8C0CA, 0xFFF4F6F8, 0xFFD4D0C8, 0xFF404040));
    private static final String[] KEYS = {"1", "2", "3", "4", "5", "6", "7", "8", "9", "", "0", "<"};
    private static final String[] LETTERS = {"", "ABC", "DEF", "GHI", "JKL", "MNO", "PQRS", "TUV", "WXYZ", "", "", ""};
    /* The round digits: how far apart, how large; and the plain ones' rows. */
    private static final float ROUND_PITCH = 33;
    private static final float ROUND = 14;
    private static final float PLAIN_PITCH = 27;
    /* The nine dots: how far apart, how large, and how far round them a finger still draws. */
    private static final float DOTS_PITCH = 32;
    private static final float DOT = 2.5F;
    private static final float DOT_ON = 4.5F;
    private static final float ROUND_DOTS = 18;
    private static final float SHAKE = 6;
    private static final int TICKS_A_SECOND = 20;
    /* The letters under a digit, smaller than the mod's small ones, as the real keys wrote them. */
    private static final float TINY = 1.0F;
    private static final float DIGIT = 2.6F;

    private LockPadView() {
    }

    /** Draws the lock of {@code f} asking for its secret, or whose it is, over the whole screen. */
    static void paint(final MobileCanvas c, final MobileFrame f) {
        final Colours k = COLOURS.get();
        final MobileSession session = f.session();
        if (session == null) {
            return;
        }
        final LockPad pad = session.pad();
        ground(c, f);
        if (pad.emergency()) {
            owner(c, f, pad);
            return;
        }
        final Consumer<PortableActionPayload> send = PacketDistributor::sendToServer;
        final long waits = f.setup().guard().waitsUntil() - f.ticks();
        final String said = waits > 0 ? MobileTexts.say(SettingsTexts.WAIT.with(
                (waits + TICKS_A_SECOND - 1) / TICKS_A_SECOND))
                : pad.entry().shake(MotionClock.now()) != 0.0F ? say(SettingsTexts.WRONG)
                : pad.entry().tooShort() ? say(SettingsTexts.MORE_DOTS)
                : say(titleOf(f.model().system(), pad.asks()));
        final Asking asking = new Asking(said, pad.entry(), k.white(), k.soft(), waits <= 0 && !pad.waiting(),
                digit -> pad.digit(session.device(), digit, send), () -> pad.lift(session.device(), send));
        draw(c, f.model().system(), asking, 0, foot(c));
        // Whose it is, for whoever finds it; putting the asking away; and the way back in for its own player.
        final float y = foot(c) + 4;
        word(c, say(SettingsTexts.EMERGENCY), 9, y, Align.LEFT, k.soft(), MobileTap.run(() -> pad.showOwner(true)));
        word(c, say(SettingsTexts.CANCEL), c.width() - 9, y, Align.RIGHT, k.soft(), MobileTap.BACK);
        if (f.setup().mine() && f.setup().guard().wrong() >= PortableLock.TRIES) {
            word(c, say(SettingsTexts.FORGOT), c.width() / 2.0F, y - 12, Align.CENTRE, k.lit(), MobileTap.run(() ->
                    send.accept(PortableActionPayload.of(session.device(), Action.FORGOT_LOCK))));
        }
    }

    /** Draws the page of the settings that asks for the secret as the lock is changed. */
    static void paintChange(final AppPage page, final SettingsState at) {
        final MobileCanvas c = page.c();
        final IAppKit kit = page.kit();
        final MobileSystem system = page.frame().model().system();
        final float top = kit.bar(c, MobileApp.SETTINGS, page.top(), say(system.family() == MobileFamily.QOS
                ? SettingsTexts.PASSCODE : SettingsTexts.LOCK_SCREEN), null, true);
        final boolean wrong = at.entry().shake(MotionClock.now()) != 0.0F;
        final TextKey title = at.entry().tooShort() ? SettingsTexts.MORE_DOTS : switch (at.asked()) {
            case KNOWN -> wrong ? SettingsTexts.WRONG : titleOf(system, at.entry().kind());
            case FRESH -> at.differed() ? SettingsTexts.DID_NOT_MATCH : SettingsTexts.ENTER_NEW;
            case AGAIN -> SettingsTexts.ENTER_AGAIN;
        };
        final Consumer<PortableActionPayload> send = PacketDistributor::sendToServer;
        draw(c, system, new Asking(say(title), at.entry(), kit.ink(Tone.TEXT), kit.ink(Tone.DIM), true,
                digit -> at.digit(digit, send), () -> at.lift(send)), top - 14, page.bottom() - 6);
    }

    /* The secret asked for between {@code top} and {@code bottom}: digits, or a pattern over its dots. */
    private static void draw(final MobileCanvas c, final MobileSystem system, final Asking a, final float top,
                             final float bottom) {
        if (a.entry().kind() == MobileLock.PATTERN) {
            pattern(c, a, top, bottom);
            return;
        }
        final float w = c.width();
        final float shake = a.entry().shake(MotionClock.now()) * SHAKE;
        final boolean roundKeys = system.family() == MobileFamily.QOS && system != MobileSystem.QOS_2007;
        final float pitch = roundKeys ? Math.min(ROUND_PITCH, (bottom - top - 62) / 4) : PLAIN_PITCH;
        final float keysTop = Math.max(top + 58, (top + bottom - 4 * pitch) / 2 + 12);
        c.text(a.title(), w / 2, keysTop - 26, a.ink(), MobileCanvas.SMALL, Align.CENTRE, false);
        final int most = a.entry().kind().most();
        final int typed = a.entry().typed().length();
        for (int n = 0; n < most; n++) {
            final float cx = w / 2 + (n - (most - 1) / 2.0F) * 10 + shake;
            if (n < typed) {
                c.disc(cx, keysTop - 11, 2.5F, a.ink());
            } else {
                c.ring(cx, keysTop - 11, 2.5F, 0.5F, a.ink());
            }
        }
        for (int n = 0; n < KEYS.length; n++) {
            if (KEYS[n].isEmpty()) {
                continue;
            }
            final float cx = w / 2 + (n % 3 - 1) * (roundKeys ? ROUND_PITCH : Math.min(36, w / 3.2F));
            final float cy = keysTop + (n / 3 + 0.5F) * pitch;
            key(c, system, n, cx, cy, Math.min(ROUND, pitch / 2 - 1), a);
        }
    }

    /* One key: a digit in its family's own shape, or the one that takes the last back. */
    private static void key(final MobileCanvas c, final MobileSystem system, final int n, final float cx,
                            final float cy, final float r, final Asking a) {
        final Colours k = COLOURS.get();
        final boolean rub = "<".equals(KEYS[n]);
        final float half = Math.min(17, c.width() / 6.4F - 1);
        int ink = a.ink();
        switch (system) {
            case QOS_2013 -> {
                if (!rub) {
                    c.ring(cx, cy, r, 0.5F, a.ink());
                }
            }
            case QOS_2017 -> {
                if (!rub) {
                    c.disc(cx, cy, r, a.ink() == k.white() ? k.key() : k.paleKey());
                }
            }
            case QOS_2007 -> {
                c.gradient(cx - half, cy - 11, 2 * half, 22, k.paleKeyTop(), k.greyKey());
                c.rounded(cx - half, cy - 11, 2 * half, 22, 2, null, k.edge());
                ink = k.darkInk();
            }
            case DROIDIX_2009 -> {
                c.gradient(cx - half, cy - 11, 2 * half, 22, k.edge(), k.darkKey());
                c.rounded(cx - half, cy - 11, 2 * half, 22, 2, null, k.black());
                ink = k.white();
            }
            case FRAMES_POCKET_2002, FRAMES_POCKET_2007 -> {
                c.rect(cx - half, cy - 11, 2 * half, 22, k.pushEdge());
                c.rect(cx - half, cy - 11, 2 * half - 1, 21, k.white());
                c.rect(cx - half + 1, cy - 10, 2 * half - 2, 20, k.push());
                ink = k.darkInk();
            }
            case DROIDIX_2014, DROIDIX_2019 -> {
                // Plain digits on the lock, as Droidix wrote them once its keys lost their frames.
            }
        }
        final boolean letters = !LETTERS[n].isEmpty() && system.family() != MobileFamily.FRAMES_POCKET;
        if (rub) {
            c.glyph(MobileGlyphs.RUB, cx - 4, cy - 2.5F, ink, 1);
        } else {
            c.text(KEYS[n], cx, cy - (letters ? 8 : 5), ink, DIGIT, Align.CENTRE, false);
        }
        if (letters) {
            c.text(LETTERS[n], cx, cy + 3.5F, system == MobileSystem.DROIDIX_2019 || system == MobileSystem.DROIDIX_2014
                    ? a.soft() : ink, TINY, Align.CENTRE, false);
        }
        if (a.takes()) {
            c.press(cx - half, cy - Math.max(11, r), 2 * half, 2 * Math.max(11, r), MobileTap.run(() -> {
                if (rub) {
                    a.entry().rub();
                } else {
                    a.digit().accept(KEYS[n].charAt(0));
                }
            }));
        }
    }

    /* The nine dots, the pattern through those drawn over so far, and on to the finger. */
    private static void pattern(final MobileCanvas c, final Asking a, final float top, final float bottom) {
        final Colours k = COLOURS.get();
        final LockEntry entry = a.entry();
        final float side = 2 * DOTS_PITCH;
        final float x0 = (c.width() - side) / 2 + entry.shake(MotionClock.now()) * SHAKE;
        final float y0 = Math.max(top + 74, (top + bottom - side) / 2 + 8);
        c.text(a.title(), c.width() / 2.0F, y0 - 32, a.ink(), MobileCanvas.SMALL, Align.CENTRE, false);
        final String typed = entry.typed();
        final int lit = entry.shake(MotionClock.now()) != 0.0F ? k.wrong() : k.lit();
        for (int n = 0; n + 1 < typed.length(); n++) {
            line(c, typed.charAt(n), x0 + LockEntry.dotX(typed.charAt(n + 1)) * side,
                    y0 + LockEntry.dotY(typed.charAt(n + 1)) * side, x0, y0, lit);
        }
        if (entry.drawing() && !typed.isEmpty()) {
            line(c, typed.charAt(typed.length() - 1), x0 + entry.fingerX() * side, y0 + entry.fingerY() * side, x0, y0,
                    lit);
        }
        for (char dot = '1'; dot <= '9'; dot++) {
            final boolean on = typed.indexOf(dot) >= 0;
            c.disc(x0 + LockEntry.dotX(dot) * side, y0 + LockEntry.dotY(dot) * side, on ? DOT_ON : DOT,
                    on ? lit : a.ink());
        }
        if (a.takes()) {
            final float whole = side + 2 * ROUND_DOTS;
            c.press(x0 - ROUND_DOTS, y0 - ROUND_DOTS, whole, whole, MobileTap.drag((x, y, done) -> {
                entry.draw((x * whole - ROUND_DOTS) / side, (y * whole - ROUND_DOTS) / side);
                if (done) {
                    a.lift().run();
                }
            }));
        }
    }

    private static void line(final MobileCanvas c, final char from, final float x, final float y, final float x0,
                             final float y0, final int argb) {
        final float side = 2 * DOTS_PITCH;
        c.line(x0 + LockEntry.dotX(from) * side, y0 + LockEntry.dotY(from) * side, x, y, 2.5F, argb);
    }

    /* Whose the device is, for whoever found it, and the way back to asking. */
    private static void owner(final MobileCanvas c, final MobileFrame f, final LockPad pad) {
        final Colours k = COLOURS.get();
        final float w = c.width();
        final float y = c.height() * 0.36F;
        c.text(say(SettingsTexts.BELONGS_TO), w / 2, y, k.soft(), MobileCanvas.SMALL, Align.CENTRE, false);
        c.text(c.fit(f.owner(), w - 12, MobileCanvas.NORMAL), w / 2, y + 12, k.white(), MobileCanvas.NORMAL,
                Align.CENTRE, true);
        float line = y + 28;
        for (final String words : c.wrap(say(SettingsTexts.GIVE_IT_BACK), w - 20, MobileCanvas.SMALL)) {
            c.text(words, w / 2, line, k.soft(), MobileCanvas.SMALL, Align.CENTRE, false);
            line += 9;
        }
        word(c, say(SettingsTexts.CANCEL), w - 9, foot(c) + 4, Align.RIGHT, k.soft(),
                MobileTap.run(() -> pad.showOwner(false)));
    }

    /* What is behind the lock while it asks: qOS's wallpaper out of focus, Droidix's night, the first ones' black. */
    private static void ground(final MobileCanvas c, final MobileFrame f) {
        final Colours k = COLOURS.get();
        switch (f.model().system()) {
            case QOS_2013, QOS_2017 -> MobileParts.blurredWallpaper(c, f);
            case DROIDIX_2014, DROIDIX_2019 -> c.gradient(0, 0, c.width(), c.height(), k.night(), k.nightFoot());
            case QOS_2007, DROIDIX_2009, FRAMES_POCKET_2002, FRAMES_POCKET_2007 ->
                    c.gradient(0, 0, c.width(), c.height(), k.black(), k.darkKey());
        }
    }

    private static void word(final MobileCanvas c, final String said, final float x, final float y, final Align align,
                             final int argb, final MobileTap tap) {
        final float w = c.text(said, x, y, argb, MobileCanvas.SMALL, align, false);
        final float left = align == Align.LEFT ? x : align == Align.RIGHT ? x - w : x - w / 2;
        c.press(left - 4, y - 4, w + 8, 14, tap);
    }

    /* Where the asking ends, above the words at the foot. */
    private static float foot(final MobileCanvas c) {
        return c.height() - 22;
    }

    private static TextKey titleOf(final MobileSystem system, final MobileLock kind) {
        if (kind == MobileLock.PATTERN) {
            return SettingsTexts.DRAW_PATTERN;
        }
        return switch (system.family()) {
            case QOS -> SettingsTexts.ENTER_PASSCODE;
            case DROIDIX -> SettingsTexts.ENTER_PIN;
            case FRAMES_POCKET -> SettingsTexts.PASSWORD;
        };
    }

    private static String say(final TextKey key) {
        return MobileTexts.say(key);
    }

    /** What is asked: the words over it, what is given so far, its inks, whether it takes more, and what it tells. */
    private record Asking(String title, LockEntry entry, int ink, int soft, boolean takes, Consumer<Character> digit,
                          Runnable lift) {
    }

    /** The pad's colours, as the palette above names them. */
    private record Colours(int white, int key, int soft, int lit, int night, int nightFoot, int black, int darkKey,
                           int edge, int wrong, int darkInk, int paleKey, int greyKey, int paleKeyTop, int push,
                           int pushEdge) {
    }
}
