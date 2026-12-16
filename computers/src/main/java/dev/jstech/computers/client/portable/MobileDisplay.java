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
import dev.jstech.computers.operation.payload.portable.PortableViewPayload;
import dev.jstech.computers.portable.MobileApp;
import dev.jstech.computers.portable.PortableBattery;
import dev.jstech.computers.portable.PortableBoot;
import dev.jstech.computers.portable.PortableClock;
import dev.jstech.computers.portable.PortableModel;
import dev.jstech.computers.portable.PortableShown;
import dev.jstech.computers.portable.PortableTexts;
import dev.jstech.computers.portable.Portables;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.core.client.motion.MotionClock;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * What a portable's screen shows, wherever it is seen: held up, glanced at in the hand, standing in its dock. Off, it
 * is dark; switched on, it plays its start from the same moment everywhere; then it shows its system, at the page its
 * session is on when it is held up, at its lock when it is only glanced at. An app opens and closes as its system
 * moved one.
 */
@PaletteHolder
public final class MobileDisplay {

    /* The bolt drawn over a battery while it charges, and the plug under a flat one, mark by mark. */
    private static final String[] BOLT = {"...XX", "..XX.", ".XXXX", "..XX.", ".XX..", "XX..."};
    private static final String[] PLUG = {"..X.X..", "..X.X..", "XXXXXXX", "XXXXXXX", ".XXXXX.", "..XXX..", "...X...",
        "...X...", "...X..."};
    /* How much of a flat battery shows red: a sliver, as a phone's own shows. */
    private static final float SLIVER = 0.07F;
    /* A docked device's charge over its lock: how far down its screen, and the room its bolt takes before the words. */
    private static final float CHARGED_AT = 0.8F;
    private static final float BOLT_ROOM = 6.0F;
    /* An app opening: how far a tap's ripple spreads, how far back the home sinks, how dark it goes at most, how
     * solid the app is as it starts to grow, and the square it grows out of when no icon was pressed for it. */
    private static final float RIPPLE = 15.0F;
    private static final float SINK = 0.06F;
    private static final float SHADE = 90.0F;
    private static final float CLEAR_FROM = 0.25F;
    private static final float MIDDLE = 22.0F;
    /** The colours of an app opening: the tap's ripple, and the dark under a home sinking back: mobile/motion. */
    private static final Palette<Motion> MOTION = Palettes.declare(JsComputers.MODID, "mobile/motion",
            new Motion(0x461A73E8, 0xFF000000));

    private MobileDisplay() {
    }

    /**
     * Paints what the device in {@code stack} shows on its screen, at the origin of {@code graphics}, and returns the
     * places that can be pressed. {@code session} is null for a device only glanced at; the pointer is in the screen's
     * own pixels, negative when it is off it.
     */
    public static List<MobileCanvas.Press> paint(final GuiGraphics graphics, final ItemStack stack,
                                                 final PortableModel model, @Nullable final MobileSession session,
                                                 final double mouseX, final double mouseY) {
        final Minecraft minecraft = Minecraft.getInstance();
        final MobileCanvas canvas = new MobileCanvas(graphics, minecraft.font, model.screenWidth(),
                model.screenHeight());
        final long now = minecraft.level == null ? 0L : minecraft.level.getGameTime();
        final long onSince = Portables.onSince(stack);
        final PortableBoot.Stage stage = PortableBoot.stage(onSince, now);
        final IMobileLook look = IMobileLook.of(model.system());
        switch (stage) {
            case OFF -> canvas.rect(0, 0, canvas.width(), canvas.height(), MobileParts.colours().black());
            case MARK -> canvas.picture(MobileArt.start(model), model.screenWidth() * 2, model.screenHeight() * 2,
                    0, 0, canvas.width(), canvas.height());
            case SYSTEM -> look.boot(canvas, frame(stack, model, session, mouseX, mouseY, now), PortableBoot.progress(
                    onSince, now));
            case READY -> {
                final MobileFrame frame = frame(stack, model, session, mouseX, mouseY, now);
                if (!moving(canvas, look, frame)) {
                    look.paint(canvas, frame);
                }
            }
        }
        return canvas.presses();
    }

    /**
     * Paints a device standing in its dock: off, its battery filling, as {@link #charging} paints it; on, what it was
     * left showing, and over its lock how full it is with a bolt while it charges, as a phone on its charger shows.
     */
    public static void docked(final GuiGraphics graphics, final ItemStack stack, final PortableModel model,
                              final int percent, final boolean filling) {
        if (!Portables.isOn(stack)) {
            charging(graphics, model, percent, filling);
            return;
        }
        paint(graphics, stack, model, null, -1.0, -1.0);
        if (shownPage(Portables.shown(stack)) != MobilePage.LOCK) {
            return;
        }
        final MobileParts.Colours k = MobileParts.colours();
        final MobileCanvas c = new MobileCanvas(graphics, Minecraft.getInstance().font, model.screenWidth(),
                model.screenHeight());
        final String words = MobileTexts.say(PortableTexts.CHARGED.with(percent));
        final float wide = BOLT_ROOM + c.width(words, MobileCanvas.SMALL);
        final float x = (c.width() - wide) / 2;
        final float y = c.height() * CHARGED_AT;
        if (filling) {
            c.glyph(MobileArt.BOLT, x, y, k.batteryGreen(), 1);
        }
        c.text(words, x + BOLT_ROOM, y, k.white(), MobileCanvas.SMALL);
    }

    /** The page a device shows as its server keeps it: its lock while it is locked, else its page last shown. */
    public static MobilePage shownPage(final PortableShown shown) {
        if (shown.locked()) {
            return MobilePage.LOCK;
        }
        for (final MobilePage page : MobilePage.values()) {
            if (page.name().equals(shown.page())) {
                return page;
            }
        }
        return MobilePage.HOME;
    }

    /*
     * An app opening or closing, on a system that moves it: the home under it (sunk back and darkened a little on
     * qOS), a ripple where it was tapped first on Droidix, and the app growing out of the place it was opened from and
     * coming clear, or going back into it. Nothing is pressed while it moves. False when nothing moves, and the page
     * is painted as it is.
     */
    private static boolean moving(final MobileCanvas c, final IMobileLook look, final MobileFrame f) {
        final MobileSession session = f.session();
        final MobileSession.Transition t = session == null ? null : session.transition();
        if (t == null) {
            return false;
        }
        final IMobileLook.AppMotion motion = look.appMotion();
        final int ripple = t.opening() ? motion.rippleMs() : 0;
        final double since = MotionClock.now() - t.at();
        if (motion == IMobileLook.AppMotion.NONE || MotionClock.reduced() || since < 0
                || since >= ripple + motion.growMs()) {
            session.settled();
            return false;
        }
        final MobileFrame home = f.on(MobilePage.HOME, null);
        final float w = c.width();
        final float h = c.height();
        final float[] from = from(t, w, h);
        final Motion k = MOTION.get();
        if (since < ripple) {
            look.paint(c, home);
            final float r = (float) (RIPPLE * since / ripple);
            c.disc(from[0] + from[2] / 2, from[1] + from[3] / 2, r, k.ripple());
            c.forgetPresses();
            return true;
        }
        final double grown = (since - ripple) / motion.growMs();
        final float p = (float) (t.opening() ? grown : 1.0 - grown);
        final float e = (float) (1.0 - Math.pow(1.0 - p, 3));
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
        return true;
    }

    /* The place an app grows out of: the icon pressed for it, or a small square in the middle of the screen. */
    private static float[] from(final MobileSession.Transition t, final float w, final float h) {
        final MobileCanvas.Press press = t.from();
        if (press != null) {
            return new float[] {press.x(), press.y(), press.w(), press.h()};
        }
        return new float[] {w / 2 - MIDDLE / 2, h / 2 - MIDDLE / 2, MIDDLE, MIDDLE};
    }

    /**
     * Paints a device standing in its dock: switched off on its charger, it shows its battery filling, the bolt over
     * it while it charges and the share under it.
     */
    public static void charging(final GuiGraphics graphics, final PortableModel model, final int percent,
                                final boolean filling) {
        final MobileCanvas c = new MobileCanvas(graphics, Minecraft.getInstance().font, model.screenWidth(),
                model.screenHeight());
        final MobileParts.Colours k = MobileParts.colours();
        final Battery b = battery(c, k, percent / 100.0F, k.batteryGreen());
        if (filling) {
            final float mark = Math.max(1.0F, b.h() / 10);
            c.glyph(BOLT, b.x() + b.w() / 2 - 2.5F * mark, b.y() + b.h() / 2 - 3 * mark, k.white(), mark);
        }
        c.text(MobileParts.say(MobileTexts.PERCENT.with(percent)), c.width() / 2, b.y() + b.h() + 2 * b.t() + 4,
                k.batteryLine(), MobileCanvas.BIG, Align.CENTRE, false);
    }

    /**
     * Paints a flat device held up to be switched on: the battery its dock shows, a red sliver in it and a plug under
     * it, as a phone with nothing left shows for a moment before its screen goes dark again.
     */
    public static void flat(final GuiGraphics graphics, final PortableModel model) {
        final MobileCanvas c = new MobileCanvas(graphics, Minecraft.getInstance().font, model.screenWidth(),
                model.screenHeight());
        final MobileParts.Colours k = MobileParts.colours();
        final Battery b = battery(c, k, SLIVER, k.batteryRed());
        final float mark = Math.max(1.0F, b.h() / 10);
        c.glyph(PLUG, c.width() / 2 - 3.5F * mark, b.y() + b.h() + 3 * b.t() + 2, k.batteryLine(), mark);
    }

    /* Darkens the screen and paints a battery in the middle of it, {@code share} of it filled with {@code fill}. */
    private static Battery battery(final MobileCanvas c, final MobileParts.Colours k, final float share,
                                   final int fill) {
        final float w = c.width();
        final float h = c.height();
        c.rect(0, 0, w, h, k.black());
        final float bw = Math.min(w, h * 0.66F) * 0.5F;
        final float bh = bw * 0.5F;
        final float x0 = (w - bw) / 2;
        final float y0 = h * 0.42F - bh / 2;
        final float t = Math.max(1.0F, bw / 28);
        c.rect(x0, y0, bw, t, k.batteryLine());
        c.rect(x0, y0 + bh - t, bw, t, k.batteryLine());
        c.rect(x0, y0, t, bh, k.batteryLine());
        c.rect(x0 + bw - t, y0, t, bh, k.batteryLine());
        c.rect(x0 + bw, y0 + bh / 3, t * 2, bh / 3, k.batteryLine());
        c.rect(x0 + 2 * t, y0 + 2 * t, (bw - 4 * t) * share, bh - 4 * t, fill);
        return new Battery(x0, y0, bw, bh, t);
    }

    /* Everything the screen of the device in {@code stack} shows this frame. */
    private static MobileFrame frame(final ItemStack stack, final PortableModel model,
                                     @Nullable final MobileSession session, final double mouseX,
                                     final double mouseY, final long now) {
        final Minecraft minecraft = Minecraft.getInstance();
        final UUID id = Portables.id(stack);
        final PortableViewPayload view = id == null ? null : PortableViews.of(id);
        final long dayTime = minecraft.level == null ? 0L : minecraft.level.getDayTime();
        final int percent = PortableBattery.percent(Portables.battery(stack, model), PortableBattery.capacity(model));
        final String owner = minecraft.player == null ? "" : minecraft.player.getName().getString();
        // Only glanced at, in a hand or its dock, it shows what its server keeps: the page and the app last open.
        final PortableShown shown = Portables.shown(stack);
        return new MobileFrame(model, session == null ? shownPage(shown) : session.page(),
                session == null ? shown.app().orElse(null) : session.app(),
                view == null ? MobileApp.factory(model) : view.installed(),
                view == null ? List.of() : view.alerts(), view != null && view.mirror(), percent,
                stack.get(ComputingComponents.PORTABLE_LINK.get()), PortableClock.time(dayTime),
                PortableClock.day(dayTime), owner, mouseX, mouseY, session == null ? null : session.balloon(),
                session == null ? 0.0F : session.slide(), session == null ? MobileSession.ALL_TAB : session.tab(),
                session == null ? 0 : session.scroll(), now, session, view == null ? 0L : view.items(),
                view == null ? 0L : view.pictures(), shown.lockAfter(model));
    }

    /* Where a battery was painted, in the screen's pixels: its corner, its size and its outline's thickness. */
    private record Battery(float x, float y, float w, float h, float t) {
    }

    /** The colours of an app opening: a tap's ripple, and what is under a home sinking back. */
    private record Motion(int ripple, int under) {
    }
}
