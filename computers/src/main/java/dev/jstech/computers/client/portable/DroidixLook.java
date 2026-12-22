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
import dev.jstech.core.client.motion.MotionClock;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Droidix, open, on the Linux kernel, on the other makers' phones and tablets, after Android
 * (computers/docs/design/wireless.md): the dark 2009 with its green slider and the drawer's handle, the 2014 with its
 * translucent bars and round icons, and the light, pastel 2019, which dark mode turns dark. Its alerts wait on the lock
 * and in the shade pulled down from the top, under its quick settings from 2014; its drawer slides up with every app;
 * and its apps last open stand side by side. A tablet wears its phone's look of the same year.
 */
@PaletteHolder
public final class DroidixLook implements IMobileLook {

    private final MobileSystem system;
    private final MobileStyle how;
    private final IconStyle style;
    private final IAppKit kit;

    private static final int ROW_PITCH = 34;
    /* The quick settings: a round switch, how far apart they are across and down, and how many to a row. */
    private static final float ROUND = 9;
    private static final float TILE_H = 33;
    private static final int TILES_ACROSS = 4;
    /* The charging wave of 2019: how long it rises, and stays, how high it stands, and its crests. */
    private static final double WAVE_RISES = 900.0;
    private static final double WAVE_STAYS = 2_400.0;
    private static final float CREST = 5;
    /**
     * Its colours, as the K0.11 pages drew them: the inks of the light look, the shade's, the store's blue, the droid's
     * green, the 2009 lock's slider and foot, the cards, the search bars, the drawer and the dock; and the quick
     * settings' and the charging wave's, as the approved pictures drew them.
     */
    private static final Palette<Colours> COLOURS = Palettes.declare(JsComputers.MODID, "mobile/droidix",
            new Colours(0xFFFFFFFF, 0xFF000000, 0xFF20242A, 0xFF7A8090, 0xFF7FD0FF, 0xFFA0A8B0, 0xFF1A73E8,
                    0xFF3DDC84, 0xFF06100A, 0xFF1F5A38, 0x28FFFFFF, 0xC8000000, 0xFF1A1A1A, 0xFF4A4A4A, 0xFF5A5A5A,
                    0xFF8A8A8A, 0xFF3A9A3A, 0xFFC0C0C0, 0xD7FFFFFF, 0xFF5A6070, 0xDCFFFFFF, 0xFF6A6A6A, 0xAA000000,
                    0xFF2A2C30, 0xFF6A6E76, 0x3CFFFFFF, 0xE6FFFFFF, 0xFF606060, 0xC8FFFFFF, 0xFF6A7080, 0xFF181A1E,
                    0xFF2A3A44, 0xFF2C3036, 0xFFEEF0F4, 0xFFE8F0FE, 0xFF101010, 0x5A000000, 0xFF7FD04A, 0xFFF2F3F5,
                    0xFFDCDDE1, 0xFF5A5A60, 0xFF4A94FF, 0xF01E2126, 0xFF1FA595, 0xC03DA0FF,
                    0x803DA0FF, 0xFFF7F7F8, 0xFF121417));

    DroidixLook(final MobileSystem system, final MobileStyle how) {
        this.system = system;
        this.how = how;
        this.style = IconStyle.of(system);
        this.kit = IAppKit.of(system, how);
    }

    @Override
    public void paint(final MobileCanvas c, final MobileFrame f) {
        switch (f.page()) {
            case LOCK -> lock(c, f);
            case ALERTS, CONTROL -> {
                home(c, f);
                c.forgetPresses();
                shade(c, f);
            }
            case STORE -> store(c, f);
            case APP -> app(c, f);
            case PROGRAMS -> {
                home(c, f);
                c.forgetPresses();
                drawer(c, f);
            }
            case SWITCHER -> {
                MobileParts.wallpaper(c, f);
                SwitcherView.paint(c, f, this, SwitcherView.Style.CLOSED_TOGETHER, this::icon);
            }
            case HOME, START -> home(c, f);
        }
    }

    @Override
    public void sheet(final MobileCanvas c, final MobileFrame f) {
        switch (f.page()) {
            case ALERTS, CONTROL -> shade(c, f);
            case PROGRAMS -> drawer(c, f);
            default -> paint(c, f);
        }
    }

    /** Its start: the droid over the word, the light running across the word's letters. */
    @Override
    public void boot(final MobileCanvas c, final MobileFrame f, final float progress) {
        final Colours k = COLOURS.get();
        final float w = c.width();
        final float h = c.height();
        c.gradient(0, 0, w, h, k.black(), k.bootBottom());
        c.picture(MobileArt.DROID, MobileArt.DROID_WIDTH, MobileArt.DROID_HEIGHT, w / 2 - 12, h * 0.36F,
                MobileArt.DROID_WIDTH * 2, MobileArt.DROID_HEIGHT * 2);
        final String word = MobileParts.say(MobileFamily.DROIDIX.word().text()).toLowerCase(Locale.ROOT);
        float x = w / 2 - c.width(word, MobileCanvas.BIG) / 2;
        // The light runs over two letters at a time, from the first to the last.
        final int lit = Math.min(word.length() - 2, Math.round(progress * (word.length() - 2)));
        for (int n = 0; n < word.length(); n++) {
            x += c.text(word.substring(n, n + 1), x, h * 0.36F + 26, n == lit || n == lit + 1 ? k.green()
                    : k.wordDark(), MobileCanvas.BIG);
        }
    }

    /* A wave rising from the foot to where its battery is full to, how full it is over it; 2019's alone. */
    @Override
    public void charging(final MobileCanvas c, final MobileFrame f, final double since) {
        if (system != MobileSystem.DROIDIX_2019 || since < 0.0 || since > WAVE_RISES + WAVE_STAYS
                || MotionClock.reduced()) {
            return;
        }
        final Colours k = COLOURS.get();
        final float w = c.width();
        final float h = c.height();
        final double p = Math.min(1.0, since / WAVE_RISES);
        final float level = (float) (h * f.battery() / 100.0 * (1.0 - Math.pow(1.0 - p, 3)));
        c.rect(0, 0, w, h, k.shadeGround());
        for (int wave = 0; wave < 2; wave++) {
            final double shift = since / (wave == 0 ? 340.0 : 460.0) + wave * 1.7;
            for (float x = 0; x < w; x += 1.0F) {
                final float crest = (float) Math.sin(x / w * Math.PI * 3.0 + shift) * CREST;
                final float top = Math.max(0, h - level + crest - wave * 3);
                c.rect(x, top, 1, h - top, wave == 0 ? k.wave() : k.waveBehind());
            }
        }
        c.text(MobileParts.say(MobileTexts.PERCENT.with(f.battery())), w / 2, h * 0.42F, k.white(), MobileCanvas.BIG,
                Align.CENTRE, false);
    }

    /** The slider of 2009, the swipe up from the foot after it. */
    @Override
    public Unlock unlock() {
        return system == MobileSystem.DROIDIX_2009 ? Unlock.SLIDE : Unlock.SWIPE_UP;
    }

    @Override
    public boolean pullsAlerts() {
        return true;
    }

    /** From 2019 the drawer slides up under the finger; before it, it opens from its own button. */
    @Override
    public boolean drawerFromTheFoot() {
        return system == MobileSystem.DROIDIX_2019;
    }

    @Override
    public boolean rearranges() {
        return true;
    }

    @Override
    public boolean switches() {
        return true;
    }

    /** A tap ripples out where it landed, then the app grows out of its icon's card. */
    @Override
    public AppMotion appMotion() {
        return AppMotion.RIPPLE_THEN_GROW;
    }

    /* The lock: the clock and the day, the alerts waiting, and how it lets go; or its asking for its secret. */
    private void lock(final MobileCanvas c, final MobileFrame f) {
        final Colours k = COLOURS.get();
        if (f.session() != null && f.session().pad().open()) {
            LockPadView.paint(c, f);
            status(c, f, true);
            return;
        }
        MobileParts.wallpaper(c, f);
        final boolean dark = darkHome();
        final float top = status(c, f, dark);
        final int ink = dark ? k.white() : k.darkInk();
        final float w = c.width();
        final float h = c.height();
        final List<PortableAlert> unseen = f.unseen();
        if (system == MobileSystem.DROIDIX_2009) {
            c.text(f.clock(), w / 2, top + 22, k.white(), MobileCanvas.HUGE, Align.CENTRE, false);
            c.text(day(f), w / 2, top + 49, k.dayGrey(), MobileCanvas.SMALL, Align.CENTRE, false);
            if (!unseen.isEmpty()) {
                c.rounded(6, top + 68, w - 12, 22, 3, k.alertsBox(), null);
                icon(c, AlertSource.of(unseen.getFirst()).glyph(), 9, top + 72, 12);
                c.text(MobileParts.say(MobileTexts.NEW_ALERTS.with(unseen.size())), 25, top + 75, k.white(),
                        MobileCanvas.SMALL);
            }
            c.rect(0, h - 32, w, 32, k.dimGround());
            c.rounded(4, h - 24, w - 8, 16, 2, k.track(), k.trackEdge());
            final float tab = 5 + f.slide() * (w - 40);
            c.rounded(w - 35, h - 23, 30, 14, 2, k.endTab(), null);
            c.text(MobileTexts.say(MobileTexts.UNLOCK_WORD), w / 2, h - 19.5F, k.unlockWord(), MobileCanvas.SMALL,
                    Align.CENTRE, false);
            c.rounded(tab, h - 23, 30, 14, 2, k.unlockTab(), null);
            c.glyph(MobileArt.UNLOCK_TAB, tab + 11, h - 20, k.white(), 1);
            return;
        }
        c.text(f.clock(), w / 2, top + 30, ink, MobileCanvas.HUGE, Align.CENTRE, false);
        c.text(day(f), w / 2, top + 57, ink, MobileCanvas.SMALL, Align.CENTRE, false);
        float y = top + 74;
        for (final PortableAlert alert : MobileParts.first(unseen, 2)) {
            final AlertSource from = AlertSource.of(alert);
            c.rounded(6, y, w - 12, 30, 8, how.night() ? k.nightCard() : k.card(), null);
            icon(c, from.glyph(), 10, y + 4, 10);
            c.text(from.name(), 23, y + 5, how.night() ? k.shadeGrey() : k.cardWords(), MobileCanvas.SMALL);
            c.text(c.fit(MobileParts.title(alert), w - 22, MobileCanvas.SMALL), 10, y + 17,
                    how.night() ? k.white() : k.darkInk(), MobileCanvas.SMALL, Align.LEFT, true);
            y += 34;
        }
        c.text(MobileTexts.say(MobileTexts.SWIPE_TO_UNLOCK), w / 2, h - 16 - f.slide() * h / 3, ink,
                MobileCanvas.SMALL, Align.CENTRE, false);
    }

    /* The home: the clock, the apps on a grid, and the year's foot: the drawer, the dock or the search bar. */
    private void home(final MobileCanvas c, final MobileFrame f) {
        final Colours k = COLOURS.get();
        MobileParts.wallpaper(c, f);
        final boolean dark = darkHome();
        final float top = status(c, f, dark);
        final int ink = dark ? k.white() : k.darkInk();
        final float w = c.width();
        final float h = c.height();
        float y = top + 6;
        final float foot;
        switch (system) {
            case DROIDIX_2009 -> {
                c.rounded(4, y, w - 8, 13, 2, k.searchBar(), null);
                c.text(MobileTexts.say(MobileTexts.SEARCH), 9, y + 3, k.searchWords(), MobileCanvas.SMALL);
                c.text(f.clock(), w / 2, y + 20, k.white(), MobileCanvas.BIG, Align.CENTRE, false);
                y += 46;
                foot = h - 30;
            }
            case DROIDIX_2014 -> {
                c.text(f.clock(), w / 2, y + 2, k.white(), MobileCanvas.BIG, Align.CENTRE, false);
                c.text(MobileParts.say(MobileTexts.DAY_AND_ALERTS.with(f.day(), f.unseen().size())), w / 2, y + 20,
                        k.white(), MobileCanvas.SMALL, Align.CENTRE, false);
                y += 34;
                foot = h - 42;
            }
            default -> {
                c.text(f.clock(), 8, y + 4, ink, MobileCanvas.BIG);
                c.text(day(f), 8, y + 22, ink, MobileCanvas.SMALL);
                y += 38;
                foot = h - 25;
            }
        }
        final List<HomeTile> tiles = homeTiles(f);
        if (f.session() != null) {
            f.session().home().shown(tiles);
        }
        HomeGrid.paint(c, f, grid(c, y, foot, ink), tiles, this::icon);
        switch (system) {
            case DROIDIX_2009 -> {
                c.rect(0, h - 22, w, 22, k.drawerFoot());
                c.rounded(w / 2 - 12, h - 19, 24, 16, 4, k.drawerButton(), k.drawerEdge());
                c.glyph(MobileArt.DRAWER, w / 2 - 3, h - 14, k.white(), 1);
                c.press(w / 2 - 12, h - 19, 24, 16, MobileTap.PROGRAMS);
            }
            case DROIDIX_2014 -> dock(c, f);
            default -> {
                c.rounded(6, h - 17, w - 12, 11, 5, how.night() ? k.nightCard() : k.lightBar(), null);
                c.text(MobileTexts.say(MobileTexts.SEARCH), 12, h - 14.5F, k.lightBarWords(), MobileCanvas.SMALL);
                c.press(6, h - 17, w - 12, 11, MobileTap.PROGRAMS);
            }
        }
        rearranging(c, f, w, top, ink);
    }

    /* The dock of 2014: two apps, the drawer's button in the middle, and two more. */
    private void dock(final MobileCanvas c, final MobileFrame f) {
        final Colours k = COLOURS.get();
        final float w = c.width();
        final float h = c.height();
        c.rect(0, h - 34, w, 1, k.dockLine());
        final MobileApp[] dock = {MobileApp.NETWORK, MobileApp.CAMERA, null, MobileApp.GALLERY, MobileApp.SETTINGS};
        for (int n = 0; n < dock.length; n++) {
            final float cx = w / 5.0F * n + w / 10.0F;
            final MobileApp app = dock[n];
            if (app == null) {
                c.disc(cx, h - 17, 9, k.drawerDisc());
                c.glyph(MobileArt.DRAWER, cx - 2.5F, h - 19.5F, k.drawerDots(), 1);
                c.press(cx - 10, h - 27, 20, 20, MobileTap.PROGRAMS);
            } else if (app.partOfTheSystem() || f.installed().contains(app)) {
                icon(c, MobileArt.glyph(app), cx - 10, h - 27, style.size());
                c.press(cx - 10, h - 27, 20, 20, MobileTap.open(app));
            }
        }
    }

    /* While its icons are moved: Done, and the question about an app whose cross was pressed. */
    private void rearranging(final MobileCanvas c, final MobileFrame f, final float w, final float top, final int ink) {
        if (f.session() == null || !f.session().home().rearranging()) {
            return;
        }
        final MobileHome home = f.session().home();
        // On the first look a search bar takes the top: Done stands at its foot, beside the drawer's button.
        final float y = system == MobileSystem.DROIDIX_2009 ? c.height() - 14 : top + 4;
        c.text(MobileTexts.say(MobileTexts.DONE), w - 8, y, ink, MobileCanvas.SMALL, Align.RIGHT, true);
        c.press(w - 36, y - 4, 36, 14, MobileTap.run(() -> home.rearrange(false)));
        final HomeTile leaving = home.leaving();
        if (leaving != null) {
            kit.dialog(c, MobileTexts.say(MobileTexts.UNINSTALL_APP.with(leaving.label())),
                    MobileTexts.say(MobileTexts.DELETE_APP_NOTE),
                    new IAppKit.Entry(MobileTexts.say(MobileTexts.CANCEL), MobileTap.run(() -> home.remove(null))),
                    new IAppKit.Entry(MobileTexts.say(MobileTexts.UNINSTALL), MobileTap.run(() -> {
                        home.remove(null);
                        PacketDistributor.sendToServer(PortableActionPayload.named(f.session().device(),
                                Action.UNINSTALL, leaving.id()));
                    })));
        }
    }

    /* The app drawer, slid up over the home: a search bar from 2019, then every app, the store and the settings. */
    private void drawer(final MobileCanvas c, final MobileFrame f) {
        final Colours k = COLOURS.get();
        final boolean round = system == MobileSystem.DROIDIX_2019;
        final boolean night = !round || how.night();
        final float w = c.width();
        final float top;
        if (round) {
            c.rect(0, 0, w, c.height(), night ? k.drawerNight() : k.drawerLight());
            top = status(c, f, night);
            c.rounded(6, top + 4, w - 12, 12, 6, night ? k.shadeRow() : k.tileOff(), null);
            c.text(MobileTexts.say(MobileTexts.SEARCH), 13, top + 7, k.softInk(), MobileCanvas.SMALL);
        } else {
            MobileParts.wallpaper(c, f);
            top = status(c, f, true);
            c.rect(0, top, w, c.height() - top, k.dimGround());
        }
        final float from = top + (round ? 23 : 8);
        final List<HomeTile> tiles = HomeTile.all(f);
        final HomeGrid.Grid grid = grid(c, from, c.height() - 4, night ? k.white() : k.darkInk());
        final int rows = Math.max(1, (int) ((grid.bottom() - from) / grid.pitch()));
        final int all = (tiles.size() + grid.columns() - 1) / grid.columns();
        final int first = Math.max(0, Math.min(f.scroll(), all - rows));
        // The drawer goes on down rather than from side to side, a row at a time.
        final List<HomeTile> seen = tiles.subList(Math.min(tiles.size(), first * grid.columns()),
                Math.min(tiles.size(), (first + rows) * grid.columns()));
        for (int n = 0; n < seen.size(); n += grid.columns()) {
            HomeGrid.row(c, f, new HomeGrid.Grid(from + (float) (n / grid.columns()) * grid.pitch(), grid.bottom(),
                    grid.columns(), grid.pitch(), grid.icon(), grid.ink(), true, false),
                    seen.subList(n, Math.min(seen.size(), n + grid.columns())), this::icon);
        }
    }

    /*
     * The shade pulled over the home: the time, the quick settings from 2014 on, with the brightness and the song, the
     * alerts, and CLEAR ALL.
     */
    private void shade(final MobileCanvas c, final MobileFrame f) {
        final Colours k = COLOURS.get();
        final float w = c.width();
        final boolean pale = system == MobileSystem.DROIDIX_2019 && !how.night();
        final int ink = pale ? k.darkInk() : k.white();
        final int soft = pale ? k.softInk() : k.shadeGrey();
        c.rect(0, 0, w, c.height(), pale ? k.shadePale() : k.shadeGround());
        final float top = status(c, f, !pale);
        float y = top + 3;
        c.text(f.clock(), 9, y, ink, 2.6F);
        c.text(day(f), 9, y + 13, soft, MobileCanvas.SMALL);
        y += 27;
        if (system != MobileSystem.DROIDIX_2009) {
            y = quick(c, f, y, ink, soft, pale);
        }
        final List<PortableAlert> alerts = f.alerts();
        final int rows = Math.max(1, (int) ((c.height() - y - 14) / 30));
        for (int n = f.scroll(); n < alerts.size() && n < f.scroll() + rows; n++) {
            final PortableAlert alert = alerts.get(n);
            final AlertSource from = AlertSource.of(alert);
            final boolean round = system == MobileSystem.DROIDIX_2019;
            if (round) {
                c.rounded(6, y, w - 12, 28, 7, pale ? k.white() : k.shadeRow(), null);
            } else {
                c.rect(0, y, w, 28, k.shadeRow());
            }
            icon(c, from.glyph(), round ? 11 : 5, y + 8, 12);
            final float x = round ? 27 : 22;
            c.text(c.fit(MobileParts.title(alert), w - x - 10, MobileCanvas.SMALL), x, y + 6, ink,
                    MobileCanvas.SMALL, Align.LEFT, true);
            c.text(c.fit(MobileParts.detail(alert), w - x - 10, MobileCanvas.SMALL), x, y + 15, soft,
                    MobileCanvas.SMALL);
            c.press(0, y, w, 28, from.tap());
            y += 30;
        }
        if (alerts.isEmpty()) {
            c.text(MobileTexts.say(MobileTexts.NO_ALERTS), w / 2, y + 4, soft, MobileCanvas.SMALL,
                    Align.CENTRE, false);
        } else {
            final String clear = MobileTexts.say(MobileTexts.CLEAR_ALL);
            final float wide = c.width(clear, MobileCanvas.SMALL);
            c.text(clear, w - 8, y + 3, pale ? k.storeBlue() : k.shadeBlue(), MobileCanvas.SMALL, Align.RIGHT, false);
            c.press(w - 12 - wide, y, wide + 12, 12, MobileTap.CLEAR_ALERTS);
        }
    }

    /* The quick settings: round switches with their names under them, the brightness, and the song playing. */
    private float quick(final MobileCanvas c, final MobileFrame f, final float top, final int ink, final int soft,
                        final boolean pale) {
        final Colours k = COLOURS.get();
        final float w = c.width();
        final boolean round = system == MobileSystem.DROIDIX_2019;
        final int lit = round ? k.tileOn() : k.teal();
        final int off = pale ? k.tileOff() : k.toggle();
        final List<MobileControls.Toggle> toggles = MobileControls.toggles(f);
        final float across = Math.min(w - 10, 170);
        final float cell = across / TILES_ACROSS;
        final float x0 = (w - across) / 2;
        for (int n = 0; n < toggles.size(); n++) {
            final MobileControls.Toggle toggle = toggles.get(n);
            final float cx = x0 + cell * (n % TILES_ACROSS) + cell / 2;
            final float cy = top + (float) (n / TILES_ACROSS) * TILE_H + ROUND;
            c.disc(cx, cy, ROUND, toggle.on() ? lit : off);
            final int mark = toggle.on() ? k.white() : pale ? k.tileMark() : k.shadeGrey();
            c.glyph(toggle.glyph(), cx - MobileGlyphs.width(toggle.glyph()) / 2.0F,
                    cy - toggle.glyph().length / 2.0F, mark, 1);
            final List<String> name = c.wrap(MobileTexts.say(toggle.label()), cell - 1, 1.0F);
            for (int line = 0; line < Math.min(2, name.size()); line++) {
                c.text(name.get(line), cx, cy + ROUND + 3 + line * 5.5F, ink, 1.0F, Align.CENTRE, false);
            }
            c.press(cx - cell / 2, cy - ROUND, cell, TILE_H - 2, toggle.tap());
        }
        float y = top + (float) ((toggles.size() + TILES_ACROSS - 1) / TILES_ACROSS) * TILE_H + 3;
        c.glyph(MobileGlyphs.SMALL_SUN, 8, y + 1, soft, 1);
        final float wide = w - 27;
        final float share = MobileControls.share(f, MobileSetting.BRIGHTNESS);
        c.rounded(17, y, wide, 7, 3.5F, off, null);
        c.rounded(17, y, Math.max(7, wide * share), 7, 3.5F, lit, null);
        c.disc(Math.max(20.5F, 17 + wide * share - 3.5F), y + 3.5F, 2.5F, k.white());
        c.press(17, y - 4, wide, 15, MobileControls.slider(f, MobileSetting.BRIGHTNESS));
        y += 14;
        final MobileControls.Song song = MobileControls.song(f);
        if (!song.artist().isEmpty() || song.playing()) {
            c.rounded(6, y, w - 12, 26, round ? 7 : 2, pale ? k.white() : k.shadeRow(), null);
            icon(c, "music", 11, y + 5, 16);
            c.text(c.fit(song.title(), w - 72, MobileCanvas.SMALL), 32, y + 6, ink, MobileCanvas.SMALL);
            c.text(c.fit(song.artist(), w - 72, MobileCanvas.SMALL), 32, y + 15, soft, MobileCanvas.SMALL);
            final String[] middle = song.playing() ? MobileGlyphs.PAUSE : MobileGlyphs.PLAY;
            c.glyph(middle, w - 30, y + 10, ink, 1);
            c.press(w - 36, y + 3, 16, 20, song.playOrPause());
            c.glyph(MobileGlyphs.NEXT, w - 16, y + 10, ink, 1);
            c.press(w - 20, y + 3, 14, 20, song.next());
            y += 30;
        }
        return y;
    }

    /*
     * The Droidix Store: what the Mirror serves for Droidix, the systems' own and those players made, each free, to
     * install or to open. That of 2019 has its tabs.
     */
    private void store(final MobileCanvas c, final MobileFrame f) {
        final Colours k = COLOURS.get();
        final float w = c.width();
        final boolean night = how.night();
        final int ink = night ? k.white() : k.darkInk();
        c.rect(0, 0, w, c.height(), night ? k.shadeGround() : k.white());
        final float top = status(c, f, night);
        if (system == MobileSystem.DROIDIX_2019) {
            StorePages.droidix(c, f, top, night, this::icon);
            return;
        }
        c.rounded(5, 15, w - 10, 13, 6, night ? k.shadeRow() : k.storeSearch(), null);
        c.text(MobileParts.say(MobileFamily.DROIDIX.store().text()), 12, 18, k.cardWords(), MobileCanvas.SMALL);
        final String note = StoreShelf.note(f);
        c.text(c.fit(!note.isEmpty() ? note : MobileTexts.say(f.mirror() ? MobileTexts.FROM_THE_MIRROR
                : MobileTexts.MIRROR_OUT_OF_REACH), w - 12, MobileCanvas.NORMAL), 6, 34, f.mirror() ? ink : k.softInk(),
                MobileCanvas.NORMAL, Align.LEFT, f.mirror());
        final List<StoreShelf.Item> items = StoreShelf.all(f);
        float y = 48;
        for (int n = f.scroll(); n < items.size() && y + 29 <= c.height(); n++) {
            final StoreShelf.Item item = items.get(n);
            final boolean installed = item.does() == StoreShelf.Does.OPEN;
            final String word = MobileTexts.say(StoreShelf.word(item.does()));
            final float bw = c.width(word, MobileCanvas.SMALL) + 8;
            icon(c, item.glyph(), 6, y, style.size());
            c.text(c.fit(item.name(), w - bw - 40, MobileCanvas.SMALL), 32, y + 3, ink, MobileCanvas.SMALL, Align.LEFT,
                    true);
            c.text(c.fit(item.byPlayer() ? item.maker() : MobileTexts.say(MobileTexts.FREE), w - bw - 40,
                    MobileCanvas.SMALL), 32, y + 12, k.softInk(), MobileCanvas.SMALL);
            if (item.tap() != null) {
                c.rounded(w - bw - 5, y + 6, bw, 11, 5, installed ? k.openFill() : k.storeBlue(), null);
                c.text(word, w - bw / 2 - 5, y + 8.5F, installed ? k.storeBlue() : k.white(), MobileCanvas.SMALL,
                        Align.CENTRE, false);
                c.press(w - bw - 5, y + 6, bw, 11, item.tap());
            }
            y += 29;
        }
    }

    /*
     * An app, drawn by its own view in Droidix's kit under the status bar, which is drawn again over a page that fills
     * the screen; one whose inside comes later shows its bar in its colour with its name and its icon in its window.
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
        final float top = status(c, f, system != MobileSystem.DROIDIX_2019);
        c.rect(0, top, w, 18, MobileArt.colour(app));
        c.text(MobileParts.name(app), 6, top + 5, k.white(), MobileCanvas.NORMAL);
        icon(c, MobileArt.glyph(app), w / 2 - style.size() / 2.0F, c.height() / 2.0F - 24, style.size());
        c.text(MobileParts.name(app), w / 2, c.height() / 2.0F + 2, k.softInk(), MobileCanvas.SMALL, Align.CENTRE,
                false);
    }

    /* Icons in rows of four, more across a tablet, each with its name. */
    private HomeGrid.Grid grid(final MobileCanvas c, final float top, final float bottom, final int ink) {
        final float w = c.width();
        final int columns = w < 150 ? 4 : w < 250 ? 5 : 6;
        return new HomeGrid.Grid(top, bottom, columns, ROW_PITCH, style.size(), ink, true, false);
    }

    /* The apps the home's grid shows in the look's year: those of 2014 keep the settings on their dock. */
    private List<HomeTile> homeTiles(final MobileFrame f) {
        final List<HomeTile> tiles = new ArrayList<>(HomeTile.all(f));
        if (system != MobileSystem.DROIDIX_2009) {
            tiles.removeIf(tile -> tile.id().equals(MobileApp.SETTINGS.serializedName()));
        }
        if (system == MobileSystem.DROIDIX_2014) {
            tiles.removeIf(tile -> tile.id().equals(HomeTile.STORE));
        }
        return tiles;
    }

    /* The status bar of the look's year; returns where the page under it starts. */
    private float status(final MobileCanvas c, final MobileFrame f, final boolean dark) {
        final Colours k = COLOURS.get();
        final float w = c.width();
        final int ink = dark ? k.white() : k.statusInk();
        if (system == MobileSystem.DROIDIX_2019) {
            // Clear of the camera's hole in the glass, where a device has one.
            final float right = w - PortableFace.of(f.model()).cutout();
            final float after = 7 + c.text(f.clock(), 7, 2.5F, ink, MobileCanvas.SMALL);
            if (MobileParts.filmed(f)) {
                // A red dot by the clock while the screen is recorded, touched to end it.
                c.disc(after + 6, 5.5F, 3, MobileParts.colours().badge());
                c.press(0, 0, after + 12, 12, MobileTap.run(CameraVideos::stop));
            }
            MobileParts.battery(c, right - 15, 3, ink, f.battery(), null);
            MobileParts.wifi(c, f, right - 28, 3, ink);
            return 12;
        }
        c.rect(0, 0, w, 10, system == MobileSystem.DROIDIX_2009 ? k.black() : k.statusBand());
        // The battery stands clear of the clock, however wide the hour is.
        final float right = w - 5 - c.text(f.clock(), w - 2, 1.5F, k.white(), MobileCanvas.SMALL, Align.RIGHT, false);
        MobileParts.battery(c, right - 12, 2, k.white(), f.battery(),
                system == MobileSystem.DROIDIX_2009 ? k.batteryFill() : null);
        MobileParts.wifi(c, f, right - 25, 2, k.white());
        return 10;
    }

    /* Whether the words over its wallpaper are light: on the dark ones of its first two looks, and with dark mode. */
    private boolean darkHome() {
        return system != MobileSystem.DROIDIX_2019 || how.night();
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

    /** Droidix's colours, as the palette above names them. */
    private record Colours(int white, int black, int darkInk, int softInk, int shadeBlue, int shadeGrey,
                           int storeBlue, int green, int bootBottom, int wordDark, int alertsBox, int dimGround,
                           int track, int trackEdge, int endTab, int unlockWord, int unlockTab, int dayGrey, int card,
                           int cardWords, int searchBar, int searchWords, int drawerFoot, int drawerButton,
                           int drawerEdge, int dockLine, int drawerDisc, int drawerDots, int lightBar,
                           int lightBarWords, int shadeGround, int toggle, int shadeRow, int storeSearch, int openFill,
                           int statusInk, int statusBand, int batteryFill, int shadePale, int tileOff, int tileMark,
                           int tileOn, int nightCard, int teal, int wave, int waveBehind, int drawerLight,
                           int drawerNight) {
    }
}
