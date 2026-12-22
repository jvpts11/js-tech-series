/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.portable.MobileCanvas.Align;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload;
import dev.jstech.computers.portable.MobileApp;
import dev.jstech.computers.portable.MobileFamily;
import dev.jstech.computers.portable.MobileSystem;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import java.util.UUID;
import org.jetbrains.annotations.Nullable;

/**
 * The Calculator of every portable (computers/docs/design/wireless.md): what it shows over its keys, black with round
 * keys on qOS, the operations in orange; on Droidix its digits plain on the page and its operations in the look's own
 * colour; on Frames Pocket a window of push buttons.
 */
@PaletteHolder
final class CalculatorAppView implements IMobileAppView {

    /** The qPhones' own keys, as the approved picture drew them, and the plain ones' grounds. */
    private static final Palette<Colours> COLOURS = Palettes.declare(JsComputers.MODID, "mobile/calculator",
            new Colours(0xFFFF9500, 0xFFA5A5A5, 0xFF333333, 0xFFFFFFFF, 0xFF000000, 0xFFD4D4D2, 0xFFD4D0C8,
                    0xFF404040));
    /* The keys, by what they press; '_' is the room the nought takes beside it. */
    private static final String[] KEYS = {"cs%/", "789x", "456-", "123+", "0_.="};
    private static final float GAP = 3;
    private static final float DIGIT = 2.6F;
    private static final float SHOWN = 6.0F;
    private static final float WIDE_KEY = 1.8F;

    @Override
    public int askEvery() {
        return Integer.MAX_VALUE;
    }

    @Override
    @Nullable
    public PortableActionPayload ask(final UUID device, final MobileAppState state) {
        return null;
    }

    @Override
    public void paint(final AppPage page) {
        final MobileCanvas c = page.c();
        final MobileSystem system = page.frame().model().system();
        final Calculator calculator = page.session().calculator();
        final boolean qos = system.family() == MobileFamily.QOS;
        final float top = qos ? page.top() : page.kit().bar(c, MobileApp.CALCULATOR, page.top(),
                MobileParts.name(MobileApp.CALCULATOR), null, false);
        final float w = c.width();
        // A tablet's keys keep a phone's size, in the middle of its screen.
        final float across = Math.min(w - 14, 130);
        final float cell = (across - (KEYS[0].length() - 1) * GAP) / KEYS[0].length();
        final float down = Math.min(cell, (page.bottom() - top - 46) / KEYS.length - GAP);
        final float x0 = (w - across) / 2;
        final float y0 = page.bottom() - 6 - KEYS.length * (down + GAP) + GAP;
        final String shown = calculator.broken() ? MobileTexts.say(DailyTexts.NOT_A_NUMBER) : calculator.display();
        final int ink = qos ? COLOURS.get().white() : page.kit().ink(IAppKit.Tone.TEXT);
        // A long number is written smaller, so all of it is read.
        float size = SHOWN;
        while (size > MobileCanvas.SMALL && c.width(shown, size) > w - 14) {
            size -= 0.25F;
        }
        c.text(shown, w - 8, y0 - 6 - 4 * size, ink, size, Align.RIGHT, false);
        for (int row = 0; row < KEYS.length; row++) {
            for (int n = 0; n < KEYS[row].length(); n++) {
                final char key = KEYS[row].charAt(n);
                if (key == '_') {
                    continue;
                }
                final float wide = key == '0' ? 2 * cell + GAP : cell;
                key(page, system, calculator, key, new Place(x0 + n * (cell + GAP), y0 + row * (down + GAP), wide,
                        down));
            }
        }
    }

    private static void key(final AppPage page, final MobileSystem system, final Calculator calculator, final char key,
                            final Place at) {
        final MobileCanvas c = page.c();
        final Colours k = COLOURS.get();
        final boolean operation = "/x-+=".indexOf(key) >= 0;
        final boolean top = "cs%".indexOf(key) >= 0;
        final boolean lit = calculator.pressed() != null && calculator.pressed() == key;
        final String face = switch (key) {
            case 'c' -> calculator.clearsAll() ? "AC" : "C";
            case 's' -> "+/-";
            default -> String.valueOf(key);
        };
        int ink = page.kit().ink(IAppKit.Tone.TEXT);
        switch (system) {
            case QOS_2017 -> {
                c.rounded(at.x(), at.y(), at.w(), at.h(), at.h() / 2, lit ? k.white() : operation ? k.orange()
                        : top ? k.pale() : k.dark(), null);
                ink = lit ? k.orange() : top ? k.black() : k.white();
            }
            case QOS_2013, QOS_2007 -> {
                c.rect(at.x(), at.y(), at.w(), at.h(), operation ? k.orange() : k.light());
                ink = operation ? k.white() : k.black();
            }
            case FRAMES_POCKET_2002, FRAMES_POCKET_2007 -> {
                c.rect(at.x(), at.y(), at.w(), at.h(), k.pushEdge());
                c.rect(at.x(), at.y(), at.w() - 1, at.h() - 1, k.white());
                c.rect(at.x() + 1, at.y() + 1, at.w() - 2, at.h() - 2, k.push());
            }
            case DROIDIX_2009, DROIDIX_2014, DROIDIX_2019 -> {
                if (key == '=') {
                    c.rounded(at.x(), at.y(), at.w(), at.h(), system == MobileSystem.DROIDIX_2019 ? at.h() / 2 : 2,
                            page.kit().ink(IAppKit.Tone.ACCENT), null);
                    ink = page.kit().dark(MobileApp.CALCULATOR) ? k.black() : k.white();
                } else if (operation || top) {
                    ink = page.kit().ink(IAppKit.Tone.ACCENT);
                }
            }
        }
        final float size = face.length() > 1 ? WIDE_KEY : DIGIT;
        c.text(face, key == '0' ? at.x() + (at.w() - GAP) / 4 : at.x() + at.w() / 2, at.y() + at.h() / 2 - 2 * size,
                ink, size, Align.CENTRE, false);
        c.press(at.x() - GAP / 2, at.y() - GAP / 2, at.w() + GAP, at.h() + GAP,
                MobileTap.run(() -> calculator.press(key)));
    }

    /** Where a key is. */
    private record Place(float x, float y, float w, float h) {
    }

    /** The Calculator's colours, as the palette above names them. */
    private record Colours(int orange, int pale, int dark, int white, int black, int light, int push, int pushEdge) {
    }
}
