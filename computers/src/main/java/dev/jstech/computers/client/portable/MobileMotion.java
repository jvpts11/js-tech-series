/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.portable.MobileFamily;
import dev.jstech.computers.portable.MobileSetting;
import dev.jstech.core.client.motion.MotionClock;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import java.util.List;

/**
 * What moves on a portable's screen (computers/docs/design/wireless.md), as its real system moved it: an app growing
 * out of its icon and going back into it, a page drawn over the home from the edge it comes from, Frames Pocket's
 * busy wheel while a program opens; and what shows over any page for a moment: a touch's ripple on Droidix, the ring
 * of dots round a stylus held down on Frames Pocket, and a few words said over the foot.
 */
@PaletteHolder
final class MobileMotion {

    /* An app opening: how far a tap's ripple spreads, how far back the home sinks, how dark it goes at most, how
     * solid the app is as it starts to grow, and the square it grows out of when no icon was pressed for it. */
    private static final float RIPPLE = 15.0F;
    private static final float SINK = 0.06F;
    private static final float SHADE = 90.0F;
    private static final float CLEAR_FROM = 0.25F;
    private static final float MIDDLE = 22.0F;
    /* How long a page takes to come over the home, or to go back out, in milliseconds. */
    private static final double PAGE = 260.0;
    /* The busy wheel: its radius and how long a turn takes. */
    private static final float WHEEL = 9.0F;
    private static final double WHEEL_TURN = 700.0;
    /* The ring round a held stylus: when it starts, how long its dots take, how many, and how wide. */
    private static final double RING_FROM = 180.0;
    private static final double RING_TAKES = 420.0;
    private static final int RING_DOTS = 8;
    private static final float RING = 9.0F;
    private static final int RIPPLES_SINCE = 2014;
    /* How hard the processor works, over the screen: how large its words are, and how far down. */
    private static final float CPU = 1.275F;
    private static final float CPU_Y = 13;
    /** The colours of what moves: the tap's ripple, and the dark under a home sinking back: mobile/motion. */
    private static final Palette<Motion> MOTION = Palettes.declare(JsComputers.MODID, "mobile/motion",
            new Motion(0x461A73E8, 0xFF000000, 0xFFE8552C, 0xFF6BB33A, 0xFF2D8FD8, 0xFFF5B92E, 0xFFD83A2E, 0xF03A3A3C,
                    0xFFFFFFFF, 0x66FFFFFF));

    private MobileMotion() {
    }

    /**
     * Draws what moves on {@code f}'s screen now; false when nothing does, and the page is drawn as it is. Nothing is
     * pressed while an app or a page moves.
     */
    static boolean paint(final MobileCanvas c, final IMobileLook look, final MobileFrame f) {
        final MobileSession session = f.session();
        final MobileSession.Transition t = session == null ? null : session.transition();
        if (t == null) {
            return false;
        }
        final double since = MotionClock.now() - t.at();
        if (MotionClock.reduced() || f.on(MobileSetting.LOW_POWER) || since < 0 || since >= lasts(look, t)) {
            session.settled();
            return false;
        }
        return switch (t.kind()) {
            case APP_OPENS, APP_CLOSES -> {
                app(c, look, f, t, since);
                yield true;
            }
            case PAGE_IN -> {
                page(c, look, f, f.page(), since / PAGE);
                yield true;
            }
            case PAGE_OUT -> {
                page(c, look, f, t.page() == null ? MobilePage.HOME : t.page(), 1.0 - since / PAGE);
                yield true;
            }
            // The home's own icons come in as it is drawn.
            case UNLOCKED -> false;
        };
    }

    /** Draws over {@code f}'s page what shows there for a moment. */
    static void over(final MobileCanvas c, final MobileFrame f) {
        if (f.session() == null) {
            return;
        }
        final MobileOverlay overlay = f.session().overlay();
        final Motion k = MOTION.get();
        final MobileFamily family = f.model().system().family();
        if (family == MobileFamily.DROIDIX && f.model().system().year() >= RIPPLES_SINCE && !MotionClock.reduced()) {
            for (final MobileOverlay.Touch touch : overlay.touches()) {
                final double p = (MotionClock.now() - touch.at()) / MobileOverlay.RIPPLES;
                final int alpha = (int) ((k.ripple() >>> 24) * (1.0 - p));
                c.disc(touch.x(), touch.y(), (float) (4 + RIPPLE * p), alpha << 24 | k.ripple() & 0xFFFFFF);
            }
        }
        if (family == MobileFamily.FRAMES_POCKET && overlay.down()) {
            stylus(c, overlay, k);
        }
        // Both are the developer options', and stop with them.
        if (f.on(MobileSetting.DEVELOPER) && f.on(MobileSetting.SHOW_TOUCHES) && overlay.down()) {
            c.ring(overlay.fingerX(), overlay.fingerY(), 6, 1, k.touch());
            c.disc(overlay.fingerX(), overlay.fingerY(), 4, k.touch());
        }
        if (f.on(MobileSetting.DEVELOPER) && f.on(MobileSetting.SHOW_CPU)) {
            final String cpu = MobileTexts.say(MobileTexts.CPU.with(OwnAppViews.work(f.session().device())));
            final float wide = c.width(cpu, CPU) + 4;
            c.rect(c.width() - wide - 2, CPU_Y, wide, 7, k.pill());
            c.text(cpu, c.width() - wide, CPU_Y + 1, k.said(), CPU);
        }
        final String said = overlay.words();
        if (!said.isEmpty()) {
            words(c, said, k);
        }
    }

    /* An app opening or closing over the home, which sinks back and darkens a little on qOS. */
    private static void app(final MobileCanvas c, final IMobileLook look, final MobileFrame f,
                            final MobileSession.Transition t, final double since) {
        final IMobileLook.AppMotion motion = look.appMotion();
        final boolean opening = t.kind() == MobileSession.Kind.APP_OPENS;
        final int waits = opening ? motion.waitsMs() : 0;
        final MobileFrame home = f.on(MobilePage.HOME, null);
        final float w = c.width();
        final float h = c.height();
        final float[] from = from(t, w, h);
        final Motion k = MOTION.get();
        if (since < waits) {
            look.paint(c, home);
            if (motion == IMobileLook.AppMotion.WAIT_ON_WHEEL) {
                wheel(c, k, since);
            } else {
                c.disc(from[0] + from[2] / 2, from[1] + from[3] / 2, (float) (RIPPLE * since / waits), k.ripple());
            }
            c.forgetPresses();
            return;
        }
        final double grown = (since - waits) / motion.growMs();
        final float p = (float) (opening ? grown : 1.0 - grown);
        final float e = eased(p);
        if (motion.sinks()) {
            c.rect(0, 0, w, h, k.under());
            final float sunk = 1.0F - SINK * p;
            c.into(w * (1.0F - sunk) / 2, h * (1.0F - sunk) / 2, w * sunk, h * sunk, () -> look.paint(c, home));
            c.rect(0, 0, w, h, ((int) (SHADE * p) << 24) | (k.under() & 0xFFFFFF));
        } else {
            look.paint(c, home);
        }
        final float x0 = from[0] * (1.0F - e);
        final float y0 = from[1] * (1.0F - e);
        final float x1 = from[0] + from[2] + (w - from[0] - from[2]) * e;
        final float y1 = from[1] + from[3] + (h - from[1] - from[3]) * e;
        final MobileFrame app = f.on(MobilePage.APP, t.app());
        c.faded(Math.min(1.0F, CLEAR_FROM + p), () -> c.into(x0, y0, x1 - x0, y1 - y0, () -> look.paint(c, app)));
        c.forgetPresses();
    }

    /* A page {@code p} of the way over the home, from the edge it comes from. */
    private static void page(final MobileCanvas c, final IMobileLook look, final MobileFrame f, final MobilePage page,
                             final double p) {
        look.paint(c, f.on(MobilePage.HOME, null));
        final float away = (1.0F - eased((float) Math.max(0.0, Math.min(1.0, p)))) * c.height();
        c.clipped(0, 0, c.width(), c.height(), () -> c.moved(0, look.fromTheFoot(page) ? away : -away,
                () -> look.sheet(c, f.on(page, null))));
        c.forgetPresses();
    }

    /* The pinwheel of four colours that turned in the middle of a Pocket PC's screen while it worked. */
    private static void wheel(final MobileCanvas c, final Motion k, final double since) {
        final float cx = c.width() / 2.0F;
        final float cy = c.height() / 2.0F;
        final int[] colours = {k.red(), k.green(), k.blue(), k.yellow()};
        final double turned = since / WHEEL_TURN * Math.PI * 2.0;
        for (float y = -WHEEL; y < WHEEL; y += 0.5F) {
            for (float x = -WHEEL; x < WHEEL; x += 0.5F) {
                final double r = Math.hypot(x + 0.25, y + 0.25);
                if (r > WHEEL) {
                    continue;
                }
                // Each blade bends back as it goes out, as the real wheel's did.
                final double angle = Math.atan2(y + 0.25, x + 0.25) - turned + r / WHEEL * 0.9;
                final int blade = (int) Math.floor((angle / (Math.PI * 2.0) + 2.0) % 1.0 * colours.length);
                c.rect(cx + x, cy + y, 0.5F, 0.5F, colours[blade]);
            }
        }
    }

    /* The red dots that go round a stylus held down, one after the other. */
    private static void stylus(final MobileCanvas c, final MobileOverlay overlay, final Motion k) {
        final double held = overlay.downFor() - RING_FROM;
        if (held <= 0.0 || held > RING_TAKES * 2) {
            return;
        }
        final int lit = (int) Math.min(RING_DOTS, 1 + held / RING_TAKES * RING_DOTS);
        for (int n = 0; n < lit; n++) {
            final double turn = Math.PI * 2.0 * n / RING_DOTS;
            c.disc(overlay.fingerX() + (float) Math.sin(turn) * RING, overlay.fingerY() - (float) Math.cos(turn) * RING,
                    1.5F, k.ring());
        }
    }

    /* A few words on a dark pill over the page's foot. */
    private static void words(final MobileCanvas c, final String said, final Motion k) {
        final float most = c.width() - 24;
        final List<String> lines = c.wrap(said, most, MobileCanvas.SMALL);
        final float tall = lines.size() * 8 + 7;
        final float y = c.height() - 24 - tall;
        c.rounded(6, y, c.width() - 12, tall, Math.min(8, tall / 2), k.pill(), null);
        for (int n = 0; n < lines.size(); n++) {
            c.text(lines.get(n), c.width() / 2.0F, y + 4 + n * 8, k.said(), MobileCanvas.SMALL,
                    MobileCanvas.Align.CENTRE, false);
        }
    }

    /* How long {@code t} takes on {@code look}, in milliseconds. */
    private static double lasts(final IMobileLook look, final MobileSession.Transition t) {
        final IMobileLook.AppMotion motion = look.appMotion();
        return switch (t.kind()) {
            case APP_OPENS -> motion.waitsMs() + motion.growMs();
            case APP_CLOSES -> motion.growMs();
            case UNLOCKED -> HomeGrid.COMES_IN;
            case PAGE_IN, PAGE_OUT -> motion.growMs() == 0 ? 0.0 : PAGE;
        };
    }

    private static float eased(final float p) {
        return (float) (1.0 - Math.pow(1.0 - p, 3));
    }

    /* The place an app grows out of: the icon pressed for it, or a small square in the middle of the screen. */
    private static float[] from(final MobileSession.Transition t, final float w, final float h) {
        final MobileCanvas.Press press = t.from();
        if (press != null) {
            return new float[] {press.x(), press.y(), press.w(), press.h()};
        }
        return new float[] {w / 2 - MIDDLE / 2, h / 2 - MIDDLE / 2, MIDDLE, MIDDLE};
    }

    /** The colours of what moves, as the palette above names them. */
    private record Motion(int ripple, int under, int red, int green, int blue, int yellow, int ring, int pill, int said,
                          int touch) {
    }
}
