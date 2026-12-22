/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.portable.MobileArt.IconStyle;
import dev.jstech.computers.client.portable.MobileCanvas.Align;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload.Action;
import dev.jstech.computers.portable.MobileApp;
import dev.jstech.computers.portable.MobileFamily;
import dev.jstech.computers.portable.MobileSetting;
import dev.jstech.computers.portable.MobileSystem;
import dev.jstech.computers.portable.PortableAlert;
import dev.jstech.computers.portable.PortableModel;
import dev.jstech.core.client.motion.MotionClock;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Quince's qOS on the qPhones and the qPads (computers/docs/design/wireless.md), in three looks as the desktop has
 * them: the black bar, the glossy icons and slide to unlock of 2007; the flat, translucent bars, the Notification
 * Center and the Control Centre of 2013; and from 2017 the bar round the notch, the cards on the lock and the widgets.
 * Its icons come in as the lock lets go, its home's pages are dragged from side to side, a long press sets its icons
 * shaking to be moved, and its apps last open stand side by side as cards. A tablet wears its phone's look of the same
 * year.
 */
@PaletteHolder
public final class QosLook implements IMobileLook {

    private final MobileSystem system;
    private final IconStyle style;
    private final IAppKit kit;

    private static final int ICON = 22;
    private static final int ROW_PITCH = 34;
    private static final int DOCK_H = 30;
    /* An alert's banner: its height, where it stands down from the top, its slide and how long it stays. */
    private static final float BANNER_H = 30;
    private static final float BANNER_TOP = 10;
    private static final double BANNER_SLIDE_MS = 150;
    private static final double BANNER_STAYS_MS = 4000;
    /* The ring of a device just set on its charger: how long it takes to draw, stays, and its radius. */
    private static final double RING_DRAWS = 700.0;
    private static final double RING_STAYS = 2_200.0;
    private static final float RING = 30;
    private static final int RING_STEP = 3;
    /* The Control Centre of 2013: how tall its sheet is, and its round switches. */
    private static final float SHEET = 138;
    private static final float ROUND = 10;
    /* The apps the dock keeps from 2013 on, and the 2007 dock's, by name; the home grid shows the rest. */
    private static final List<String> DOCK = List.of("network", "alerts", "messenger", "camera");
    private static final List<String> DOCK_2007 = List.of("network", "alerts", "camera", "settings");
    /**
     * Its colours, as the K0.11 pages drew them: the lock's bands, slider and alerts, the cards, the docks and the
     * widgets over the wallpaper, the Notification Center, the store's blue, and the Control Centre's grounds.
     */
    private static final Palette<Colours> COLOURS = Palettes.declare(JsComputers.MODID, "mobile/qos",
            new Colours(0xFFFFFFFF, 0xFF000000, 0xFF8E8E93, 0xFF2F7EF0, 0xFF4A4A4E, 0x96000000, 0x3CFFFFFF, 0xAA000000,
                    0x5AFFFFFF, 0xFF2A2A2E, 0xFF5A5A60, 0xFFD8D8DC, 0xFF707078, 0xFF9A9AA0, 0xC8FFFFFF, 0xAAFFFFFF,
                    0xDCFFFFFF, 0x5A000000, 0xBEFFFFFF, 0xA0FFFFFF, 0x6E000000, 0x28FFFFFF, 0x46FFFFFF, 0x14FFFFFF,
                    0x78FFFFFF, 0x32FFFFFF, 0x2DFFFFFF, 0xD2FFFFFF, 0xFFFFCC60, 0xE10C0C10, 0x8CFFFFFF, 0xFFC8C7CC,
                    0xFF101010, 0xFFE8E8ED, 0xFFF0F0F6, 0xFFE8E8EC, 0xFFF7F7F7, 0xFF4CD964, 0x55FFFFFF, 0x55101010,
                    0x3CFFFFFF, 0xE61E1E22, 0xF0E4E6EA, 0x33000000, 0xB4202024, 0xFF34C759));

    QosLook(final MobileSystem system, final MobileStyle style) {
        this.system = system;
        this.style = IconStyle.of(system);
        this.kit = IAppKit.of(system, style);
    }

    @Override
    public void paint(final MobileCanvas c, final MobileFrame f) {
        switch (f.page()) {
            case LOCK -> lock(c, f);
            case ALERTS, CONTROL -> {
                home(c, f);
                c.forgetPresses();
                sheet(c, f);
            }
            case STORE -> store(c, f);
            case APP -> app(c, f);
            case SWITCHER -> {
                MobileParts.blurredWallpaper(c, f);
                SwitcherView.paint(c, f, this, system == MobileSystem.QOS_2017 ? SwitcherView.Style.OVERLAPPED
                        : SwitcherView.Style.NAMED_UNDER, this::icon);
            }
            case HOME, START, PROGRAMS -> home(c, f);
        }
        if (balloons() && f.page() != MobilePage.LOCK && f.balloon() != null && f.session() != null) {
            banner(c, f.balloon(), MotionClock.now() - f.session().balloonAt());
        }
    }

    @Override
    public void sheet(final MobileCanvas c, final MobileFrame f) {
        switch (f.page()) {
            case ALERTS -> centre(c, f);
            case CONTROL -> {
                if (system == MobileSystem.QOS_2017) {
                    controlTiles(c, f);
                } else {
                    controlSheet(c, f);
                }
            }
            default -> paint(c, f);
        }
    }

    /** Its start: the fruit, and the bar filling under it. */
    @Override
    public void boot(final MobileCanvas c, final MobileFrame f, final float progress) {
        final Colours k = COLOURS.get();
        final PortableModel model = f.model();
        c.picture(MobileArt.start(model), model.screenWidth() * 2, model.screenHeight() * 2, 0, 0, c.width(),
                c.height());
        final float x = c.width() / 2.0F - 22;
        final float y = c.height() * 0.68F;
        c.rounded(x, y, 44, 3, 1.5F, k.bootTrough(), null);
        c.rounded(x, y, Math.max(3, 44 * progress), 3, 1.5F, k.white(), null);
    }

    /* The ring of its charge drawn round, how full it is in the middle; a large battery before 2017. */
    @Override
    public void charging(final MobileCanvas c, final MobileFrame f, final double since) {
        if (since < 0.0 || since > RING_DRAWS + RING_STAYS || MotionClock.reduced()) {
            return;
        }
        final Colours k = COLOURS.get();
        final float w = c.width();
        final float cy = c.height() * 0.45F;
        c.rect(0, 0, w, c.height(), k.centreGround());
        final double p = Math.min(1.0, since / RING_DRAWS);
        final double eased = 1.0 - Math.pow(1.0 - p, 3);
        final double share = f.battery() / 100.0 * eased;
        if (system == MobileSystem.QOS_2017) {
            c.ring(w / 2, cy, RING, 4, k.widget());
            for (int degrees = 0; degrees < share * 360.0; degrees += RING_STEP) {
                final double turn = Math.toRadians(degrees);
                c.disc(w / 2 + (float) Math.sin(turn) * (RING - 2), cy - (float) Math.cos(turn) * (RING - 2), 2,
                        k.charge());
            }
        } else {
            c.rounded(w / 2 - 26, cy - 13, 48, 26, 4, null, k.white());
            c.rect(w / 2 + 23, cy - 5, 3, 10, k.white());
            c.rect(w / 2 - 23, cy - 10, (float) (42 * share), 20, k.charge());
        }
        c.text(MobileParts.say(MobileTexts.PERCENT.with(f.battery())), w / 2, cy - 4, k.white(), MobileCanvas.NORMAL,
                Align.CENTRE, false);
    }

    @Override
    public Unlock unlock() {
        return system == MobileSystem.QOS_2017 ? Unlock.SWIPE_UP : Unlock.SLIDE;
    }

    /** The Notification Center came with the 2013 look; the first qOS showed its alerts on the lock alone. */
    @Override
    public boolean pullsAlerts() {
        return system != MobileSystem.QOS_2007;
    }

    /** Up from the foot in 2013; down from the battery's corner on the qPhone X, whose foot goes home. */
    @Override
    public Control control() {
        return switch (system) {
            case QOS_2013 -> Control.FROM_THE_FOOT;
            case QOS_2017 -> Control.FROM_THE_TOP_RIGHT;
            default -> Control.NONE;
        };
    }

    @Override
    public boolean rearranges() {
        return true;
    }

    /** The cards came in 2013. */
    @Override
    public boolean switches() {
        return system != MobileSystem.QOS_2007;
    }

    /** From the system that pulls its alerts down, an alert slides a banner down from the top for a moment. */
    @Override
    public boolean balloons() {
        return system != MobileSystem.QOS_2007;
    }

    /** An app grows out of its icon over the home, which sinks back a little, and goes back into it. */
    @Override
    public AppMotion appMotion() {
        return AppMotion.GROW_OVER_SINKING_HOME;
    }

    /*
     * An alert just come in, as a banner sliding down from the top over the page, standing a few seconds and going
     * back up; a tap on it opens the app it is from.
     */
    private void banner(final MobileCanvas c, final PortableAlert alert, final double since) {
        final double shown = BANNER_SLIDE_MS + BANNER_STAYS_MS;
        if (since < 0 || since >= shown + BANNER_SLIDE_MS) {
            return;
        }
        final double t = MotionClock.reduced() ? 1.0
                : since < BANNER_SLIDE_MS ? since / BANNER_SLIDE_MS
                : since < shown ? 1.0 : 1.0 - (since - shown) / BANNER_SLIDE_MS;
        final float eased = (float) (1.0 - Math.pow(1.0 - t, 3));
        final float y = -BANNER_H + (BANNER_H + BANNER_TOP) * eased;
        final Colours k = COLOURS.get();
        final float w = c.width();
        final AlertSource from = AlertSource.of(alert);
        c.rounded(4, y, w - 8, BANNER_H, 6, k.banner(), null);
        icon(c, from.glyph(), 8, y + 4, 12);
        c.text(from.name().toUpperCase(Locale.ROOT), 24, y + 5, k.whenBright(), MobileCanvas.SMALL);
        c.text(c.fit(MobileParts.title(alert), w - 16, MobileCanvas.SMALL), 8, y + 18, k.white(), MobileCanvas.SMALL);
        c.press(4, y, w - 8, BANNER_H, from.tap());
    }

    /* The lock: the clock and the day, the newest alerts, and how it lets go; or its asking for its secret. */
    private void lock(final MobileCanvas c, final MobileFrame f) {
        final Colours k = COLOURS.get();
        if (f.session() != null && f.session().pad().open()) {
            LockPadView.paint(c, f);
            status(c, f, true);
            return;
        }
        MobileParts.wallpaper(c, f);
        final float top = status(c, f, true);
        final List<PortableAlert> unseen = f.unseen();
        final float w = c.width();
        final float h = c.height();
        if (system == MobileSystem.QOS_2007) {
            c.rect(0, top, w, 42, k.lockBand());
            c.rect(0, top + 42, w, 1, k.lockBandLine());
            c.text(f.clock(), w / 2, top + 4, k.white(), MobileCanvas.HUGE, Align.CENTRE, false);
            c.text(day(f), w / 2, top + 31, k.white(), MobileCanvas.SMALL, Align.CENTRE, false);
            if (!unseen.isEmpty()) {
                c.rounded(8, top + 56, w - 16, 30, 6, k.alertBox(), k.alertBoxEdge());
                c.text(AlertSource.of(unseen.getFirst()).name(), 14, top + 60, k.white(), MobileCanvas.SMALL,
                        Align.LEFT, true);
                c.text(c.fit(MobileParts.title(unseen.getFirst()), w - 28, MobileCanvas.SMALL), 14, top + 71,
                        k.white(), MobileCanvas.SMALL);
            }
            c.rect(0, h - 34, w, 34, k.lockBand());
            c.rounded(8, h - 26, w - 16, 18, 5, k.sliderTrack(), k.sliderEdge());
            final float knob = 10 + f.slide() * (w - 46);
            c.rounded(knob, h - 24, 26, 14, 4, k.knob(), null);
            c.glyph(MobileArt.SLIDER_ARROW, knob + 11, h - 20, k.knobArrow(), 1);
            if (f.slide() < 0.2F) {
                c.text(MobileTexts.say(MobileTexts.SLIDE_TO_UNLOCK), 40, h - 21, k.sliderWords(), MobileCanvas.SMALL);
            }
            return;
        }
        final boolean cards = system == MobileSystem.QOS_2017;
        c.text(f.clock(), w / 2, top + (cards ? 14 : 10), k.white(), MobileCanvas.HUGE, Align.CENTRE, false);
        c.text(day(f), w / 2, top + (cards ? 41 : 37), k.white(), MobileCanvas.SMALL, Align.CENTRE, false);
        float y = top + (cards ? 60 : 54);
        for (final PortableAlert alert : MobileParts.first(unseen, cards ? 3 : 2)) {
            final String when = f.justNow(alert) ? MobileTexts.say(MobileTexts.NOW) : f.clock();
            final AlertSource from = AlertSource.of(alert);
            final String caps = from.name().toUpperCase(Locale.ROOT);
            if (cards) {
                c.rounded(5, y, w - 10, 34, 7, k.card(), null);
                icon(c, from.glyph(), 9, y + 4, 10);
                c.text(caps, 22, y + 5, k.capsBright(), MobileCanvas.SMALL);
                c.text(when, w - 9, y + 5, k.whenBright(), MobileCanvas.SMALL, Align.RIGHT, false);
                c.text(c.fit(MobileParts.title(alert), w - 18, MobileCanvas.SMALL), 9, y + 16, k.white(),
                        MobileCanvas.SMALL, Align.LEFT, true);
                c.text(c.fit(MobileParts.detail(alert), w - 18, MobileCanvas.SMALL), 9, y + 25, k.detailBright(),
                        MobileCanvas.SMALL);
                y += 38;
            } else {
                c.rect(0, y, w, 30, k.row());
                icon(c, from.glyph(), 4, y + 4, 10);
                c.text(caps, 17, y + 5, k.caps(), MobileCanvas.SMALL);
                c.text(when, w - 4, y + 5, k.when(), MobileCanvas.SMALL, Align.RIGHT, false);
                c.text(c.fit(MobileParts.title(alert), w - 8, MobileCanvas.SMALL), 4, y + 17, k.white(),
                        MobileCanvas.SMALL);
                y += 32;
            }
        }
        if (cards) {
            // The torch and the camera, and the home bar to swipe up from.
            for (final float x : new float[] {12, w - 24}) {
                c.disc(x + 6, h - 20, 8, k.torch());
            }
            c.glyph(MobileArt.TORCH, 16, h - 23, k.white(), 1);
            c.glyph(MobileArt.CAMERA, w - 24, h - 24, k.white(), 1);
            c.rounded(w / 2 - 18, h - 4, 36, 2, 1, k.white(), null);
        } else {
            c.text(MobileTexts.say(MobileTexts.SLIDE_TO_UNLOCK_ARROW), w / 2 + f.slide() * w / 2, h - 14, k.white(),
                    MobileCanvas.SMALL, Align.CENTRE, false);
        }
    }

    /*
     * The home: the apps on a grid, page beside page, the dock under them, the network's widget from 2017; and Done at
     * its top while the icons shake.
     */
    private void home(final MobileCanvas c, final MobileFrame f) {
        final Colours k = COLOURS.get();
        MobileParts.wallpaper(c, f);
        final float top = status(c, f, true);
        final float w = c.width();
        final float h = c.height();
        final boolean tablet = w >= 150;
        final int cols = tablet ? 5 : 4;
        final List<HomeTile> all = HomeTile.all(f);
        if (f.session() != null) {
            f.session().home().shown(all);
        }
        final List<HomeTile> grid = new ArrayList<>();
        final List<HomeTile> dock = new ArrayList<>();
        final List<String> docked = system == MobileSystem.QOS_2007 ? DOCK_2007 : DOCK;
        for (final HomeTile tile : all) {
            if (docked.contains(tile.id()) && dock.size() < docked.size()) {
                dock.add(tile);
                // The first qOS kept its docked apps on the grid too.
                if (system != MobileSystem.QOS_2007) {
                    continue;
                }
            }
            grid.add(tile);
        }
        final boolean x = system == MobileSystem.QOS_2017;
        final float dy = h - DOCK_H - (x ? 6 : 0);
        float y = top + 8;
        if (x && !tablet) {
            widget(c, f, y, 34);
            y += 42;
        }
        HomeGrid.paint(c, f, new HomeGrid.Grid(y, dy - 8, cols, ROW_PITCH, ICON, k.white(), true, true), grid,
                this::icon);
        switch (system) {
            case QOS_2007 -> {
                c.gradient(0, dy, w, DOCK_H, k.dockTop(), k.dockBottom());
                c.rect(0, dy, w, 1, k.dockLine());
            }
            case QOS_2013 -> c.rect(0, dy, w, DOCK_H, k.card());
            default -> c.rounded(4, dy, w - 8, DOCK_H, 9, k.dock(), null);
        }
        HomeGrid.row(c, f, new HomeGrid.Grid(dy + 4, h, 4, DOCK_H, ICON, k.white(), false, true), dock, this::icon);
        if (x && tablet) {
            // The tablet's widget, wider, under the apps.
            widget(c, f, y + ((grid.size() + cols - 1) / cols) * ROW_PITCH + 6, 22);
        }
        if (x) {
            c.rounded(w / 2 - 18, h - 4, 36, 2, 1, k.white(), null);
        }
        rearranging(c, f, w);
    }

    /* While its icons shake: Done, which stills them, and the question about an app whose cross was pressed. */
    private void rearranging(final MobileCanvas c, final MobileFrame f, final float w) {
        if (f.session() == null || !f.session().home().rearranging()) {
            return;
        }
        final MobileHome home = f.session().home();
        final float y = system == MobileSystem.QOS_2017 ? 13 : 11;
        c.text(MobileTexts.say(MobileTexts.DONE), w - 7, y, COLOURS.get().white(), MobileCanvas.SMALL, Align.RIGHT,
                true);
        c.press(w - 34, y - 4, 34, 13, MobileTap.run(() -> home.rearrange(false)));
        final HomeTile leaving = home.leaving();
        if (leaving != null) {
            kit.dialog(c, MobileTexts.say(MobileTexts.DELETE_APP.with(leaving.label())),
                    MobileTexts.say(MobileTexts.DELETE_APP_NOTE),
                    new IAppKit.Entry(MobileTexts.say(MobileTexts.CANCEL), MobileTap.run(() -> home.remove(null))),
                    new IAppKit.Entry(MobileTexts.say(AppTexts.DELETE), MobileTap.run(() -> {
                        home.remove(null);
                        PacketDistributor.sendToServer(PortableActionPayload.named(f.session().device(),
                                Action.UNINSTALL, leaving.id()));
                    })));
        }
    }

    /* The network's widget: its name and how many alerts wait, one line on a tablet. */
    private void widget(final MobileCanvas c, final MobileFrame f, final float y, final float tall) {
        final Colours k = COLOURS.get();
        final float w = c.width();
        final String name = MobileParts.say(MobileTexts.NETWORK_HEADER.with(MobileParts.network(f)));
        final String count = MobileParts.count(f.unseen().size());
        if (tall < 30) {
            c.rounded(6, y, w - 12, tall, 9, k.tabletWidget(), null);
            icon(c, "network", 11, y + 5, 12);
            c.text(name, 26, y + 7, k.tabletCaps(), MobileCanvas.SMALL);
            c.text(count, w - 12, y + 7, k.widgetAlerts(), MobileCanvas.SMALL, Align.RIGHT, false);
        } else {
            c.rounded(6, y, w - 12, tall, 7, k.widget(), null);
            icon(c, "network", 10, y + 4, 12);
            c.text(name, 25, y + 6, k.capsBright(), MobileCanvas.SMALL);
            c.text(count, 10, y + 18, k.white(), MobileCanvas.SMALL);
        }
        if (f.session() == null || !f.session().home().rearranging()) {
            c.press(6, y, w - 12, tall, MobileTap.open(MobileApp.NETWORK));
        }
    }

    /* The Notification Center pulled down over the home: its tabs, the alerts, the handle to put it away. */
    private void centre(final MobileCanvas c, final MobileFrame f) {
        final Colours k = COLOURS.get();
        final float w = c.width();
        c.rect(0, 0, w, c.height(), k.centreGround());
        status(c, f, true);
        final float tx = (w - 96) / 2;
        c.rounded(tx, 13, 96, 12, 3, null, k.white());
        final String[] tabs = {MobileTexts.say(MobileTexts.TODAY), MobileTexts.say(MobileTexts.ALL),
            MobileTexts.say(MobileTexts.MISSED)};
        for (int n = 0; n < tabs.length; n++) {
            if (n == f.tab()) {
                c.rect(tx + n * 32, 13, 32, 12, k.white());
            }
            c.text(tabs[n], tx + 16 + n * 32, 15.5F, n == f.tab() ? k.black() : k.white(), MobileCanvas.SMALL,
                    Align.CENTRE, false);
            c.press(tx + n * 32, 13, 32, 12, MobileTap.tab(n));
        }
        c.text(MobileParts.say(MobileTexts.NETWORK_HEADER.with(MobileParts.network(f))), 4, 32, k.whenBright(),
                MobileCanvas.SMALL);
        float y = 42;
        final List<PortableAlert> listed = f.listed();
        final int rows = (int) ((c.height() - 50) / 24);
        for (int n = f.scroll(); n < listed.size() && n < f.scroll() + rows; n++) {
            final PortableAlert alert = listed.get(n);
            final AlertSource from = AlertSource.of(alert);
            icon(c, from.glyph(), 4, y + 2, 10);
            c.text(c.fit(MobileParts.title(alert), w - 22, MobileCanvas.SMALL), 17, y + 2, k.white(),
                    MobileCanvas.SMALL, Align.LEFT, true);
            c.text(c.fit(MobileParts.detail(alert), w - 22, MobileCanvas.SMALL), 17, y + 11, k.caps(),
                    MobileCanvas.SMALL);
            c.press(0, y, w, 22, from.tap());
            y += 24;
            c.rect(17, y - 3, w - 17, 1, k.widget());
        }
        c.rounded(w / 2 - 10, c.height() - 6, 20, 2, 1, k.handle(), null);
        c.press(0, c.height() - 12, w, 12, MobileTap.BACK);
    }

    /* The Control Centre of 2013, a pale sheet from the foot: round switches, two sliders, the song, and its apps. */
    private void controlSheet(final MobileCanvas c, final MobileFrame f) {
        final Colours k = COLOURS.get();
        final float w = c.width();
        final float h = c.height();
        final float top = h - SHEET;
        c.press(0, 0, w, top, MobileTap.BACK);
        c.rect(0, top, w, h - top, k.pale());
        c.rounded(w / 2 - 10, top + 3, 20, 2, 1, k.grey(), null);
        final List<MobileControls.Toggle> toggles = MobileControls.toggles(f);
        final int round = Math.min(5, toggles.size() - 1);
        final float cell = w / round;
        float y = top + 20;
        for (int n = 0; n < round; n++) {
            circle(c, toggles.get(n), cell * n + cell / 2, y, k.darkInk(), k.white());
        }
        y += 18;
        c.rect(0, y, w, 0.5F, k.hair());
        y = slider(c, f, MobileSetting.BRIGHTNESS, MobileGlyphs.SMALL_SUN, MobileGlyphs.SUN, y + 3);
        c.rect(0, y, w, 0.5F, k.hair());
        song(c, f, y + 5, k.darkInk());
        y += 34;
        y = slider(c, f, MobileSetting.VOLUME, MobileGlyphs.MUTED, MobileGlyphs.SPEAKER, y);
        c.rect(0, y, w, 0.5F, k.hair());
        final List<MobileControls.Toggle> ways = MobileControls.shortcuts(f);
        final float each = w / ways.size();
        for (int n = 0; n < ways.size(); n++) {
            final MobileControls.Toggle way = ways.get(n);
            final float cx = each * n + each / 2;
            c.rounded(cx - 9, y + 4, 18, 16, 3, k.white(), null);
            c.glyph(way.glyph(), cx - MobileGlyphs.width(way.glyph()) / 2.0F, y + 12 - way.glyph().length / 2.0F,
                    k.darkInk(), 1);
            c.press(cx - each / 2, y + 2, each, 20, way.tap());
        }
    }

    /* That of 2017, dark tiles over the wallpaper out of focus: its switches, the song, two tall sliders, its apps. */
    private void controlTiles(final MobileCanvas c, final MobileFrame f) {
        final Colours k = COLOURS.get();
        MobileParts.blurredWallpaper(c, f);
        c.press(0, 0, c.width(), c.height(), MobileTap.BACK);
        status(c, f, true);
        final float unit = Math.min((c.width() - 25) / 4.0F, 30);
        final float x0 = (c.width() - 4 * unit - 9) / 2;
        final float pitch = unit + 3;
        final float y0 = 34;
        final List<MobileControls.Toggle> toggles = MobileControls.toggles(f);
        c.rounded(x0, y0, 2 * unit + 3, 2 * unit + 3, 7, k.tile(), null);
        for (int n = 0; n < 4; n++) {
            circle(c, toggles.get(n), x0 + unit / 2 + n % 2 * pitch, y0 + unit / 2 + (n / 2) * pitch, k.white(),
                    k.tile());
        }
        // The song, in the other square of four.
        final float mx = x0 + 2 * pitch;
        c.rounded(mx, y0, 2 * unit + 3, 2 * unit + 3, 7, k.tile(), null);
        final MobileControls.Song song = MobileControls.song(f);
        final float mid = mx + unit + 1.5F;
        c.text(c.fit(song.title(), 2 * unit - 4, MobileCanvas.SMALL), mid, y0 + 8, k.white(), MobileCanvas.SMALL,
                Align.CENTRE, true);
        c.text(c.fit(song.artist(), 2 * unit - 4, MobileCanvas.SMALL), mid, y0 + 17, k.detailBright(),
                MobileCanvas.SMALL, Align.CENTRE, false);
        buttons(c, song, mid, y0 + 2 * unit - 14, 15, k.white());
        // The two sliders stand on end, drawn up to fill.
        final float sy = y0 + 2 * pitch;
        tall(c, f, MobileSetting.BRIGHTNESS, MobileGlyphs.SUN, x0 + 2 * pitch, sy, unit);
        tall(c, f, MobileSetting.VOLUME, MobileGlyphs.SPEAKER, x0 + 3 * pitch, sy, unit);
        final List<MobileControls.Toggle> small = new ArrayList<>(toggles.subList(4, toggles.size() - 1));
        small.addAll(MobileControls.shortcuts(f));
        for (int n = 0; n < small.size(); n++) {
            // Two beside the sliders for each of their two rows, then four to a row under them.
            final int row = n < 4 ? n / 2 : 2 + (n - 4) / 4;
            final int column = n < 4 ? n % 2 : (n - 4) % 4;
            final MobileControls.Toggle tile = small.get(n);
            final float x = x0 + column * pitch;
            final float y = sy + row * pitch;
            c.rounded(x, y, unit, unit, 7, tile.on() ? k.white() : k.tile(), null);
            c.glyph(tile.glyph(), x + unit / 2 - MobileGlyphs.width(tile.glyph()) / 2.0F,
                    y + unit / 2 - tile.glyph().length / 2.0F, tile.on() ? k.darkInk() : k.white(), 1);
            c.press(x, y, unit, unit, tile.tap());
        }
    }

    /* A slider standing on end, two tiles tall, filled from its foot. */
    private static void tall(final MobileCanvas c, final MobileFrame f, final MobileSetting setting,
                             final String[] glyph, final float x, final float y, final float unit) {
        final Colours k = COLOURS.get();
        final float h = 2 * unit + 3;
        final float share = MobileControls.share(f, setting);
        c.rounded(x, y, unit, h, 7, k.tile(), null);
        final float filled = Math.max(0.0F, h * share);
        c.clipped(x, y + h - filled, unit, filled, () -> c.rounded(x, y, unit, h, 7, k.white(), null));
        c.glyph(glyph, x + unit / 2 - MobileGlyphs.width(glyph) / 2.0F, y + h - 11, k.knobArrow(), 1);
        final MobileTap along = MobileControls.slider(f, setting);
        if (along.drag() != null) {
            c.press(x, y, unit, h, MobileTap.drag((ax, ay, done) -> along.drag().to(1.0F - ay, 0.0F, done)));
        }
    }

    /* A round switch, filled in {@code on} while it is on, ringed in it while it is not. */
    private static void circle(final MobileCanvas c, final MobileControls.Toggle toggle, final float cx, final float cy,
                               final int on, final int mark) {
        if (toggle.on()) {
            c.disc(cx, cy, ROUND, on);
        } else {
            c.ring(cx, cy, ROUND, 0.5F, on);
        }
        c.glyph(toggle.glyph(), cx - MobileGlyphs.width(toggle.glyph()) / 2.0F, cy - toggle.glyph().length / 2.0F,
                toggle.on() ? mark : on, 1);
        c.press(cx - ROUND - 1, cy - ROUND - 1, 2 * ROUND + 2, 2 * ROUND + 2, toggle.tap());
    }

    private static float slider(final MobileCanvas c, final MobileFrame f, final MobileSetting setting,
                                final String[] less, final String[] more, final float y) {
        final Colours k = COLOURS.get();
        final float x = 16;
        final float wide = c.width() - 2 * x;
        final float knob = x + wide * MobileControls.share(f, setting);
        c.glyph(less, 5, y + 8 - less.length / 2.0F, k.darkInk(), 1);
        c.glyph(more, c.width() - 5 - MobileGlyphs.width(more), y + 8 - more.length / 2.0F, k.darkInk(), 1);
        c.rect(x, y + 7.5F, wide, 1, k.hair());
        c.rect(x, y + 7.5F, knob - x, 1, k.darkInk());
        c.disc(knob, y + 8, 4.5F, k.grey());
        c.disc(knob, y + 8, 4, k.white());
        c.press(x, y, wide, 16, MobileControls.slider(f, setting));
        return y + 16;
    }

    /* The song playing and its three buttons, across the sheet. */
    private static void song(final MobileCanvas c, final MobileFrame f, final float y, final int ink) {
        final MobileControls.Song song = MobileControls.song(f);
        final String words = song.artist().isEmpty() ? song.title() : song.title() + " - " + song.artist();
        c.text(c.fit(words, c.width() - 16, MobileCanvas.SMALL), c.width() / 2.0F, y, ink, MobileCanvas.SMALL,
                Align.CENTRE, false);
        buttons(c, song, c.width() / 2.0F, y + 13, 24, ink);
    }

    private static void buttons(final MobileCanvas c, final MobileControls.Song song, final float cx, final float y,
                                final float apart, final int ink) {
        c.glyph(MobileGlyphs.PREVIOUS, cx - apart - 2, y, ink, 1);
        c.press(cx - apart - 8, y - 5, 16, 15, song.previous());
        final String[] middle = song.playing() ? MobileGlyphs.PAUSE : MobileGlyphs.PLAY;
        c.glyph(middle, cx - MobileGlyphs.width(middle) / 2.0F, y, ink, 1);
        c.press(cx - 8, y - 5, 16, 15, song.playOrPause());
        c.glyph(MobileGlyphs.NEXT, cx + apart - 2, y, ink, 1);
        c.press(cx + apart - 8, y - 5, 16, 15, song.next());
    }

    /*
     * The Quince Store: what the Mirror serves for the qOS, its own and those players made, to get or, when on the
     * device, to open. That of 2017 has its tabs.
     */
    private void store(final MobileCanvas c, final MobileFrame f) {
        final Colours k = COLOURS.get();
        final float w = c.width();
        c.rect(0, 0, w, c.height(), k.white());
        final float top = status(c, f, false);
        if (system == MobileSystem.QOS_2017) {
            StorePages.quince(c, f, top, this::icon);
            return;
        }
        c.text(MobileParts.say(MobileFamily.QOS.store().text()), 6, 13, k.black(), MobileCanvas.NORMAL, Align.LEFT,
                true);
        c.rounded(4, 24, w - 8, 11, 3, k.search(), null);
        final String note = StoreShelf.note(f);
        c.text(c.fit(!note.isEmpty() ? note : MobileTexts.say(f.mirror() ? MobileTexts.SEARCH_THE_MIRROR
                : MobileTexts.MIRROR_OUT_OF_REACH), w - 18, MobileCanvas.SMALL), 9, 26.5F, k.grey(),
                MobileCanvas.SMALL);
        final List<StoreShelf.Item> items = StoreShelf.all(f);
        float y = 40;
        for (int n = f.scroll(); n < items.size() && y + 25 <= c.height(); n++) {
            final StoreShelf.Item item = items.get(n);
            final String word = MobileTexts.say(StoreShelf.word(item.does())).toUpperCase(Locale.ROOT);
            final float bw = c.width(word, MobileCanvas.SMALL) + 8;
            icon(c, item.glyph(), 4, y, ICON);
            c.text(c.fit(item.name(), w - bw - 36, MobileCanvas.SMALL), 29, y + 3, k.black(), MobileCanvas.SMALL);
            c.text(c.fit(item.maker(), w - bw - 36, MobileCanvas.SMALL), 29, y + 12, k.grey(), MobileCanvas.SMALL);
            if (item.tap() != null) {
                c.rounded(w - bw - 4, y + 6, bw, 10, 3, item.does() == StoreShelf.Does.OPEN ? k.openFill() : null,
                        k.storeBlue());
                c.text(word, w - bw / 2 - 4, y + 8.5F, k.storeBlue(), MobileCanvas.SMALL, Align.CENTRE, false);
                c.press(w - bw - 4, y + 6, bw, 10, item.tap());
            }
            y += 25;
            c.rect(29, y - 2, w - 29, 1, k.storeLine());
        }
    }

    /*
     * An app, drawn by its own view in the qOS's kit under the status bar, which is drawn again over a page that fills
     * the screen, as the maps do; one whose inside comes later shows its name on its bar and its icon in its window.
     */
    private void app(final MobileCanvas c, final MobileFrame f) {
        final Colours k = COLOURS.get();
        final MobileApp app = f.app() == null ? MobileApp.NETWORK : f.app();
        if (MobileApps.of(app, f.model()) != null) {
            kit.ground(c, app);
            final boolean onDark = MobileApps.dark(kit, f, app);
            MobileApps.paint(c, f, kit, status(c, f, onDark));
            if (!MobileApps.fills(f)) {
                status(c, f, onDark);
            }
            return;
        }
        final float w = c.width();
        c.rect(0, 0, w, c.height(), k.white());
        final float top = status(c, f, false);
        c.rect(0, top, w, 16, k.appBar());
        c.rect(0, top + 16, w, 1, k.settingsLine());
        c.text(MobileParts.name(app), w / 2, top + 4, k.black(), MobileCanvas.NORMAL, Align.CENTRE, true);
        icon(c, MobileArt.glyph(app), w / 2 - ICON / 2.0F, c.height() / 2.0F - 24, ICON);
        c.text(MobileParts.name(app), w / 2, c.height() / 2.0F + 2, k.grey(), MobileCanvas.SMALL, Align.CENTRE,
                false);
    }

    /* The status bar of the look's year across the top; returns where the page under it starts. */
    private float status(final MobileCanvas c, final MobileFrame f, final boolean dark) {
        final Colours k = COLOURS.get();
        final float w = c.width();
        final int ink = dark ? k.white() : k.darkInk();
        // The battery is yellow while its device saves power, as a qPhone's is.
        final Integer saving = f.on(MobileSetting.LOW_POWER) ? k.widgetAlerts() : null;
        switch (system) {
            case QOS_2007 -> {
                c.rect(0, 0, w, 10, k.black());
                MobileParts.bars(c, f, 2, 2, k.white());
                c.text(MobileParts.deviceName(f.model()), 13, 1.5F, k.white(), MobileCanvas.SMALL);
                c.text(f.clock(), w / 2, 1.5F, k.white(), MobileCanvas.SMALL, Align.CENTRE, false);
                MobileParts.battery(c, w - 14, 2, k.white(), f.battery(), k.batteryFill());
                return 10;
            }
            case QOS_2013 -> {
                for (int n = 0; n < 5; n++) {
                    c.disc(3 + n * 3.2F, 5, 1.2F, f.link() != null ? ink : dark ? k.dimWhite() : k.dimDark());
                }
                c.text(f.clock(), w / 2, 1.5F, ink, MobileCanvas.SMALL, Align.CENTRE, false);
                MobileParts.battery(c, w - 14, 2, ink, f.battery(), null);
                MobileParts.wifi(c, f, w - 27, 2, ink);
                return 10;
            }
            default -> {
                final boolean filmed = MobileParts.filmed(f);
                if (filmed) {
                    // The clock on red while the screen is recorded, touched to end it, as a qPhone X's.
                    final float wide = c.width(f.clock(), MobileCanvas.SMALL) + 8;
                    c.rounded(5, 1, wide, 9, 4, MobileParts.colours().badge(), null);
                    c.press(0, 0, wide + 8, 12, MobileTap.run(CameraVideos::stop));
                }
                c.text(f.clock(), 9, 2.5F, filmed ? k.white() : ink, MobileCanvas.SMALL);
                MobileParts.battery(c, w - 15, 3, ink, f.battery(), saving);
                MobileParts.wifi(c, f, w - 28, 3, ink);
                return 12;
            }
        }
    }

    /* An icon of the look's style, drawn {@code size} pixels square. */
    private void icon(final MobileCanvas c, final String glyph, final float x, final float y, final float size) {
        if (OwnIcons.draw(c, style, glyph, x, y, size)) {
            return;
        }
        final int texels = style.size() * 2;
        c.picture(MobileArt.icon(style, glyph), texels, texels, x, y, size, size);
    }

    private static String day(final MobileFrame f) {
        return MobileTexts.say(MobileTexts.DAY.with(f.day()));
    }

    /** The qOS's colours, as the palette above names them. */
    private record Colours(int white, int black, int grey, int storeBlue, int bootTrough, int lockBand,
                           int lockBandLine, int alertBox, int alertBoxEdge, int sliderTrack, int sliderEdge, int knob,
                           int knobArrow, int sliderWords, int capsBright, int whenBright, int detailBright, int row,
                           int caps, int when, int torch, int widget, int dockTop, int dockBottom, int dockLine,
                           int dock, int tabletWidget, int tabletCaps, int widgetAlerts, int centreGround, int handle,
                           int settingsLine, int darkInk, int search, int openFill, int storeLine, int appBar,
                           int batteryFill, int dimWhite, int dimDark, int card, int banner, int pale, int hair,
                           int tile, int charge) {
    }
}
