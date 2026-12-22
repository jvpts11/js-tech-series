/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.client.portable.MobileCanvas.Align;
import dev.jstech.computers.operation.payload.portable.PortableGalleryPayload;
import dev.jstech.computers.operation.payload.portable.PortableViewPayload;
import dev.jstech.computers.portable.MobileApp;
import dev.jstech.computers.portable.MobileSetting;
import dev.jstech.computers.portable.PortableBattery;
import dev.jstech.computers.portable.PortableBoot;
import dev.jstech.computers.portable.PortableClock;
import dev.jstech.computers.portable.PortableModel;
import dev.jstech.computers.portable.PortableShown;
import dev.jstech.computers.portable.PortableStorage;
import dev.jstech.computers.portable.PortableTexts;
import dev.jstech.computers.portable.Portables;
import dev.jstech.computers.registry.ComputingComponents;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * What a portable's screen shows, wherever it is seen: held up, glanced at in the hand, standing in its dock. Off, it
 * is dark; switched on, it plays its start from the same moment everywhere; then it shows its system, at the page its
 * session is on when it is held up, and at the page it was left on when it is only glanced at, live, as bright as its
 * settings have it.
 */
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
    /* The dark laid over a screen turned all the way down, out of 255; from half way up there is none. */
    private static final float DARKEST = 150.0F;
    private static final double TICK_MS = 50.0;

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
        final MobileSetup setup = PortableViews.setup(Portables.id(stack));
        // One that does not wake in the hand stays dark until it is held up.
        if (session == null && !setup.on(MobileSetting.RAISE_TO_WAKE)
                && Portables.shown(stack).closedAt() != PortableShown.HELD_UP) {
            canvas.rect(0, 0, canvas.width(), canvas.height(), MobileParts.colours().black());
            return List.of();
        }
        final IMobileLook look = IMobileLook.of(model.system(), setup.style());
        switch (stage) {
            case OFF -> canvas.rect(0, 0, canvas.width(), canvas.height(), MobileParts.colours().black());
            case MARK -> canvas.picture(MobileArt.start(model), model.screenWidth() * 2, model.screenHeight() * 2,
                    0, 0, canvas.width(), canvas.height());
            case SYSTEM -> look.boot(canvas, frame(stack, model, session, mouseX, mouseY, now), PortableBoot.progress(
                    onSince, now));
            // Cut to the glass: what comes in from its sides, and the cards of the apps last open, go past them.
            case READY -> canvas.clipped(0, 0, canvas.width(), canvas.height(), () -> {
                final MobileFrame frame = frame(stack, model, session, mouseX, mouseY, now);
                // What moves is drawn only where the finger that moved it is: a glance sees where it ends.
                if (session == null || !MobileMotion.paint(canvas, look, frame)) {
                    look.paint(canvas, frame);
                }
                if (session != null) {
                    MobileMotion.over(canvas, frame);
                }
                dim(canvas, frame);
            });
        }
        return canvas.presses();
    }

    /**
     * Paints the picture or the video that fills the glass of a device held on its side, as wide as the screen is tall;
     * returns the places that can be pressed. {@link MobileSession#wide()} says there is one.
     */
    static List<MobileCanvas.Press> wide(final GuiGraphics graphics, final ItemStack stack,
                                         final PortableModel model, final MobileSession session,
                                         final double mouseX, final double mouseY) {
        final Minecraft minecraft = Minecraft.getInstance();
        final MobileCanvas canvas = new MobileCanvas(graphics, minecraft.font, model.screenHeight(),
                model.screenWidth());
        final PortableGalleryPayload.Picture open = GalleryAppView.open(session);
        final long now = minecraft.level == null ? 0L : minecraft.level.getGameTime();
        if (open != null && PortableBoot.stage(Portables.onSince(stack), now) == PortableBoot.Stage.READY) {
            canvas.clipped(0, 0, canvas.width(), canvas.height(), () -> {
                GalleryViewer.full(canvas, session, open);
                dim(canvas, frame(stack, model, session, mouseX, mouseY, now));
            });
        }
        return canvas.presses();
    }

    /**
     * Paints a device standing in its dock: off, its battery filling, as {@link #charging} paints it; on, what it was
     * left showing, and over its lock how full it is with a bolt while it charges, as a phone on its charger shows; and
     * for a moment after it is set down, what its system shows as it starts to charge.
     */
    public static void docked(final GuiGraphics graphics, final ItemStack stack, final PortableModel model,
                              final int percent, final boolean filling) {
        if (!Portables.isOn(stack)) {
            charging(graphics, model, percent, filling);
            return;
        }
        paint(graphics, stack, model, null, -1.0, -1.0);
        final PortableShown shown = Portables.shown(stack);
        final MobileCanvas c = new MobileCanvas(graphics, Minecraft.getInstance().font, model.screenWidth(),
                model.screenHeight());
        final Minecraft minecraft = Minecraft.getInstance();
        if (filling && shown.closedAt() >= 0L && minecraft.level != null) {
            final long now = minecraft.level.getGameTime();
            final double since = (now - shown.closedAt() + minecraft.getTimer().getGameTimeDeltaPartialTick(true))
                    * TICK_MS;
            IMobileLook.of(model.system(), PortableViews.setup(Portables.id(stack)).style())
                    .charging(c, frame(stack, model, null, -1.0, -1.0, now), since);
        }
        if (shownPage(shown) != MobilePage.LOCK) {
            return;
        }
        final MobileParts.Colours k = MobileParts.colours();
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

    /* The screen turned down: dark laid over it, more of it the lower it is, none from half way up. */
    private static void dim(final MobileCanvas c, final MobileFrame f) {
        final int bright = f.session() == null ? f.setup().value(MobileSetting.BRIGHTNESS)
                : f.session().settings().value(f.setup(), MobileSetting.BRIGHTNESS);
        if (bright < PortableBattery.EASY_BRIGHTNESS) {
            final int dark = Math.round(DARKEST * (PortableBattery.EASY_BRIGHTNESS - bright)
                    / PortableBattery.EASY_BRIGHTNESS);
            c.rect(0, 0, c.width(), c.height(), dark << 24 | MobileParts.colours().black() & 0xFFFFFF);
        }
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
        final MobileSetup setup = PortableViews.setup(id);
        final long dayTime = minecraft.level == null ? 0L : minecraft.level.getDayTime();
        final int percent = PortableBattery.percent(Portables.battery(stack, model), PortableBattery.capacity(model));
        // Whose it is, as its server says; the player's own name for one it has said nothing of yet.
        final String player = minecraft.player == null ? "" : minecraft.player.getName().getString();
        // Only glanced at, in a hand or its dock, it shows what its server keeps: the page and the app last open.
        final PortableShown shown = Portables.shown(stack);
        final MobileApp app = session == null ? shown.app().orElse(null) : session.app();
        return new MobileFrame(model, session == null ? shownPage(shown) : session.page(), app,
                view == null ? MobileApp.factory(model) : view.installed(),
                view == null ? List.of() : view.alerts(), view != null && view.mirror(), percent,
                stack.get(ComputingComponents.PORTABLE_LINK.get()),
                PortableClock.time(dayTime, setup.on(MobileSetting.HOURS_24)), PortableClock.day(dayTime),
                setup.owner().isEmpty() ? player : setup.owner(), mouseX, mouseY,
                session == null ? null : session.balloon(), session == null ? 0.0F : session.slide(),
                session == null ? MobileSession.ALL_TAB : session.tab(), session == null ? 0 : session.scroll(), now,
                session == null ? glanced(id, view, app) : session,
                view == null ? PortableStorage.Room.EMPTY : view.room(), shown.lockAfter(model), setup,
                session == null ? shown.own() : session.opened() == null ? "" : session.opened().own(),
                view == null ? List.of() : view.own());
    }

    /*
     * Where the system of this player's own device is, so a glance at it shows its app live; null for another
     * player's, and for the camera, which looks only while it is held up.
     */
    @Nullable
    private static MobileSession glanced(@Nullable final UUID id, @Nullable final PortableViewPayload view,
                                         @Nullable final MobileApp app) {
        return id == null || view == null || app == MobileApp.CAMERA ? null : PortableViews.session(id);
    }

    /* Where a battery was painted, in the screen's pixels: its corner, its size and its outline's thickness. */
    private record Battery(float x, float y, float w, float h, float t) {
    }
}
