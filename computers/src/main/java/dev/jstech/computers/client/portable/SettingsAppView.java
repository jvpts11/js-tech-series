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
import dev.jstech.computers.operation.payload.portable.PortableGalleryPayload;
import dev.jstech.computers.operation.payload.portable.PortableViewPayload;
import dev.jstech.computers.portable.MobileApp;
import dev.jstech.computers.portable.MobileFamily;
import dev.jstech.computers.portable.MobileLock;
import dev.jstech.computers.portable.MobileSetting;
import dev.jstech.computers.portable.MobileSystem;
import dev.jstech.computers.portable.PortableModel;
import dev.jstech.computers.portable.PortableStorage;
import dev.jstech.computers.portable.PortableSystem;
import dev.jstech.computers.portable.PortableUse;
import dev.jstech.computers.portable.app.AppCard;
import dev.jstech.computers.portable.app.AppPermission;
import dev.jstech.core.client.motion.MotionClock;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * The settings of every portable (computers/docs/design/wireless.md), in its family's look and under its own names: the
 * Wi-Fi, the notifications and the sounds, the display with its brightness, its dark mode and its words' size, the
 * wallpaper, the lock, the battery and what spent it, the privacy, the storage, the general ones, about the device,
 * erasing it, and Developer options, which seven taps on the build number bring.
 */
@PaletteHolder
final class SettingsAppView implements IMobileAppView {

    /** The colours of the entries' icons, as the approved page of the qPhone X drew them. */
    private static final Palette<Icons> ICONS = Palettes.declare(JsComputers.MODID, "mobile/settings",
            new Icons(0xFF007AFF, 0xFFFF3B30, 0xFFFF2D55, 0xFF34AADC, 0xFF34C759, 0xFF8E8E93, 0xFF5856D6,
                    0xFFFF9500));
    private static final int ASK_EVERY = 100;
    /* The gallery's pictures to choose a wallpaper from: how many to a row, and the room round them. */
    private static final int PHOTOS_ACROSS = 3;
    private static final float PHOTO_X = 7;
    /* The two small screens under Display: how wide and how tall, and how far each is from the middle. */
    private static final float PREVIEW_APART = 11;
    private static final float PREVIEW_W = 27;
    private static final float PREVIEW_H = 36;
    /* The sizes a device's words come in, by their number in the settings. */
    private static final TextKey[] SIZES = {SettingsTexts.SMALLER, SettingsTexts.NORMAL_SIZE, SettingsTexts.LARGER};
    /* A slider goes from nought to this. */
    private static final int HUNDRED = 100;

    @Override
    public int askEvery() {
        return ASK_EVERY;
    }

    /* The battery's page shows what spent it since the last look, and the wallpaper's the gallery. */
    @Override
    @Nullable
    public PortableActionPayload ask(final UUID device, final MobileAppState state) {
        return switch (PortableViews.session(device).settings().page()) {
            case BATTERY, ERASE -> PortableActionPayload.of(device, Action.SETTINGS);
            case WALLPAPER, DISPLAY -> PortableActionPayload.of(device, Action.GALLERY);
            default -> null;
        };
    }

    @Override
    public void paint(final AppPage page) {
        final MobileCanvas c = page.c();
        final IAppKit kit = page.kit();
        final SettingsState at = page.session().settings();
        final SettingsPage shown = at.page();
        if (shown == SettingsPage.LOCK_SECRET) {
            LockPadView.paintChange(page, at);
            return;
        }
        final float top = shown == SettingsPage.ROOT ? kit.heading(c, page.top(), say(SettingsTexts.TITLE))
                : kit.bar(c, MobileApp.SETTINGS, page.top(), titleOf(page, shown), null, true);
        final MobileScroll scroll = page.session().scrolling();
        final float from = scroll.at(MotionClock.now());
        final float[] end = new float[1];
        c.clipped(0, top, c.width(), page.bottom() - top, () -> end[0] = content(page, shown, top + 1 - from));
        scroll.limit(end[0] + from - page.bottom(), family(page) == MobileFamily.QOS && !MotionClock.reduced());
        if (at.erasing() > 0) {
            askErase(page, at);
        }
    }

    /* What {@code shown} says from {@code y}; where it ends. */
    private static float content(final AppPage page, final SettingsPage shown, final float y) {
        return switch (shown) {
            case ROOT -> root(page, y);
            case DISPLAY -> display(page, y);
            case AUTO_LOCK -> autoLock(page, y);
            case TEXT_SIZE -> textSize(page, y);
            case WALLPAPER -> wallpaper(page, y);
            case NOTIFICATIONS -> notifications(page, y);
            case SOUNDS -> sounds(page, y);
            case LOCK -> lock(page, y);
            case BATTERY -> battery(page, y);
            case PRIVACY -> privacy(page, y);
            case STORAGE -> storage(page, y);
            case GENERAL -> general(page, y);
            case ABOUT -> about(page, y);
            case DEVELOPER -> developer(page, y);
            case ERASE -> erase(page, y);
            case LOCK_SECRET -> y;
        };
    }

    /* The first page: qOS searches over its groups; Frames Pocket's are tabs of icons. */
    private static float root(final AppPage page, final float top) {
        final MobileCanvas c = page.c();
        final IAppKit kit = page.kit();
        final SettingsState at = page.session().settings();
        float y = top;
        final List<IAppKit.Group> groups = groups(page);
        if (family(page) != MobileFamily.QOS) {
            return kit.directory(c, y, new IAppKit.Directory(groups, at.tab(), at::tab));
        }
        y = kit.field(c, 6, y, c.width() - 12, at.search(), say(SettingsTexts.SEARCH), at.searching(),
                MobileTap.run(at::startSearch)) + 5;
        final String wanted = at.search().strip().toLowerCase(Locale.ROOT);
        if (wanted.isEmpty()) {
            return kit.directory(c, y, new IAppKit.Directory(groups, 0, any -> {
            }));
        }
        final List<IAppKit.Setting> found = groups.stream().flatMap(group -> group.entries().stream())
                .filter(entry -> entry.label().toLowerCase(Locale.ROOT).contains(wanted)).toList();
        if (found.isEmpty()) {
            kit.note(c, y + 6, say(SettingsTexts.NOTHING_FOUND), Tone.DIM);
            return y + 20;
        }
        return kit.directory(c, y, new IAppKit.Directory(List.of(new IAppKit.Group("", found)), 0, any -> {
        }));
    }

    /* The groups of the first page, each family's own way of parting the same settings. */
    private static List<IAppKit.Group> groups(final AppPage page) {
        final MobileFrame f = page.frame();
        final Icons k = ICONS.get();
        final boolean photos = MobileSetting.WALLPAPER.on(f.model());
        final IAppKit.Setting wifi = new IAppKit.Setting(MobileGlyphs.WIFI, k.blue(),
                say(family(page) == MobileFamily.DROIDIX ? SettingsTexts.CONNECTIONS : SettingsTexts.WIFI),
                MobileParts.accessPoint(f), MobileTap.open(MobileApp.WIFI));
        final IAppKit.Setting notes = entry(page, SettingsPage.NOTIFICATIONS, MobileGlyphs.BELL, k.red(), "");
        final IAppKit.Setting sounds = entry(page, SettingsPage.SOUNDS, MobileGlyphs.SPEAKER, k.pink(), "");
        final IAppKit.Setting display = entry(page, SettingsPage.DISPLAY, MobileGlyphs.SUN, k.blue(), "");
        final IAppKit.Setting wallpaper = entry(page, SettingsPage.WALLPAPER, MobileGlyphs.IMAGE, k.sky(), "");
        final IAppKit.Setting lock = entry(page, SettingsPage.LOCK, MobileGlyphs.LOCK, k.red(), "");
        final IAppKit.Setting battery = entry(page, SettingsPage.BATTERY, MobileGlyphs.BATTERY, k.green(),
                family(page) == MobileFamily.DROIDIX ? MobileParts.say(MobileTexts.BATTERY_LEFT.with(f.battery(),
                        MobileParts.timeLeft(f))) : "");
        final IAppKit.Setting privacy = entry(page, SettingsPage.PRIVACY, MobileGlyphs.HAND, k.blue(), "");
        final IAppKit.Setting storage = entry(page, SettingsPage.STORAGE, MobileGlyphs.DRIVE, k.grey(),
                family(page) == MobileFamily.DROIDIX ? MobileParts.storage(f) : "");
        final IAppKit.Setting general = entry(page, SettingsPage.GENERAL, MobileGlyphs.GEAR, k.grey(), "");
        final IAppKit.Setting about = entry(page, SettingsPage.ABOUT, MobileGlyphs.INFO, k.grey(),
                family(page) == MobileFamily.DROIDIX ? MobileParts.deviceName(f.model()) : "");
        final IAppKit.Setting developer = entry(page, SettingsPage.DEVELOPER, MobileGlyphs.HAMMER, k.violet(), "");
        final boolean unlocked = f.on(MobileSetting.DEVELOPER);
        return switch (family(page)) {
            case FRAMES_POCKET -> List.of(
                    group(SettingsTexts.PERSONAL, lock, sounds, notes),
                    group(SettingsTexts.SYSTEM, display, new IAppKit.Setting(MobileGlyphs.CLOCK, k.orange(),
                            say(SettingsTexts.POWER), "", opens(page, SettingsPage.AUTO_LOCK)), battery, storage,
                            general, about),
                    group(SettingsTexts.LINKS, wifi, new IAppKit.Setting(MobileGlyphs.SHARE, k.green(),
                            say(MobileTexts.MARKETPLACE), "", MobileTap.STORE)));
            case QOS -> {
                final List<IAppKit.Setting> own = new ArrayList<>(List.of(display));
                if (photos) {
                    own.add(wallpaper);
                }
                own.addAll(List.of(lock, battery, privacy));
                final List<IAppKit.Setting> last = new ArrayList<>(List.of(storage, general));
                if (unlocked) {
                    last.add(developer);
                }
                yield List.of(new IAppKit.Group("", List.of(wifi)), new IAppKit.Group("", List.of(notes, sounds)),
                        new IAppKit.Group("", own), new IAppKit.Group("", last));
            }
            case DROIDIX -> {
                final List<IAppKit.Setting> last = new ArrayList<>(List.of(general, about));
                if (unlocked) {
                    last.add(developer);
                }
                yield List.of(new IAppKit.Group("", List.of(wifi, sounds, notes)),
                        new IAppKit.Group("", List.of(display, wallpaper, lock)),
                        new IAppKit.Group("", List.of(battery, storage, privacy)), new IAppKit.Group("", last));
            }
        };
    }

    /* The brightness, dark mode, when it locks, whether it wakes in the hand, its words, and the wallpaper. */
    private static float display(final AppPage page, final float top) {
        final MobileCanvas c = page.c();
        final IAppKit kit = page.kit();
        final MobileFrame f = page.frame();
        final PortableModel model = f.model();
        final boolean qos = family(page) == MobileFamily.QOS;
        float y = kit.section(c, top + 2, say(SettingsTexts.BRIGHTNESS));
        y = kit.panel(c, y, List.of(slider(page, MobileSetting.BRIGHTNESS, MobileGlyphs.SMALL_SUN, MobileGlyphs.SUN)));
        y = kit.words(c, y, say(SettingsTexts.BRIGHTNESS_NOTE));
        final List<IAppKit.IRow> own = new ArrayList<>();
        if (MobileSetting.DARK_MODE.on(model)) {
            own.add(toggle(page, MobileSetting.DARK_MODE, SettingsTexts.DARK_MODE, ""));
        }
        own.add(new IAppKit.Link(say(qos ? MobileTexts.AUTO_LOCK : MobileTexts.SCREEN_TIMEOUT),
                MobileTexts.lockTime(f.autoLock(), qos), opens(page, SettingsPage.AUTO_LOCK)));
        if (MobileSetting.RAISE_TO_WAKE.on(model)) {
            own.add(toggle(page, MobileSetting.RAISE_TO_WAKE, qos ? SettingsTexts.RAISE_TO_WAKE
                    : SettingsTexts.LIFT_TO_WAKE, ""));
        }
        y = kit.panel(c, y, own);
        final List<IAppKit.IRow> words = new ArrayList<>();
        if (MobileSetting.TEXT_SIZE.on(model)) {
            words.add(new IAppKit.Link(say(qos ? SettingsTexts.TEXT_SIZE : SettingsTexts.FONT_SIZE),
                    say(SIZES[f.setup().value(MobileSetting.TEXT_SIZE)]), opens(page, SettingsPage.TEXT_SIZE)));
        }
        if (MobileSetting.BOLD_TEXT.on(model)) {
            words.add(toggle(page, MobileSetting.BOLD_TEXT, SettingsTexts.BOLD_TEXT, ""));
        }
        if (!words.isEmpty()) {
            y = kit.panel(c, y, words);
        }
        return qos ? previews(page, y) : y;
    }

    /* The lock as it looks, and the gallery's newest photo to put behind it, each opening the wallpaper's page. */
    private static float previews(final AppPage page, final float top) {
        final MobileCanvas c = page.c();
        final IAppKit kit = page.kit();
        final float w = c.width();
        final float y = kit.section(c, top, say(SettingsTexts.WALLPAPER).toUpperCase(Locale.ROOT));
        c.rect(0, y, w, PREVIEW_H + 14, kit.ink(Tone.SURFACE));
        final float left = w / 2 - PREVIEW_W - PREVIEW_APART;
        c.into(left, y + 2, PREVIEW_W, PREVIEW_H, () -> MobileParts.wallpaper(c, page.frame()));
        c.text(page.frame().clock(), left + PREVIEW_W / 2, y + 7, MobileParts.colours().white(), MobileCanvas.SMALL,
                Align.CENTRE, false);
        c.text(say(SettingsTexts.LOCK_AND_HOME), left + PREVIEW_W / 2, y + PREVIEW_H + 5, kit.ink(Tone.DIM),
                MobileCanvas.SMALL, Align.CENTRE, false);
        final PortableGalleryPayload gallery = PortableApps.gallery(page.device());
        final ResourceLocation newest = gallery == null || gallery.pictures().isEmpty() ? null
                : GalleryTextures.of(page.device(), gallery.pictures().getLast().number());
        final float right = w / 2 + PREVIEW_APART;
        if (newest != null) {
            photo(c, newest, right, y + 2, PREVIEW_W, PREVIEW_H);
        } else {
            c.rect(right, y + 2, PREVIEW_W, PREVIEW_H, kit.ink(Tone.LINE));
            c.glyph(MobileGlyphs.IMAGE, right + PREVIEW_W / 2 - 3.5F, y + PREVIEW_H / 2, kit.ink(Tone.DIM), 1);
        }
        c.text(say(SettingsTexts.A_PHOTO), right + PREVIEW_W / 2, y + PREVIEW_H + 5, kit.ink(Tone.DIM),
                MobileCanvas.SMALL, Align.CENTRE, false);
        c.press(0, y, w, PREVIEW_H + 14, opens(page, SettingsPage.WALLPAPER));
        return y + PREVIEW_H + 20;
    }

    /* The times its system offers to lock after, the one set marked. */
    private static float autoLock(final AppPage page, final float top) {
        final MobileFrame f = page.frame();
        final boolean qos = family(page) == MobileFamily.QOS;
        final List<IAppKit.IRow> rows = new ArrayList<>();
        for (final int seconds : f.model().system().lockTimes()) {
            rows.add(new IAppKit.Choice(MobileTexts.lockTime(seconds, qos), seconds == f.autoLock(), MobileTap.run(() ->
                    page.send(PortableActionPayload.numbered(page.device(), Action.AUTO_LOCK, "", seconds)))));
        }
        float y = top;
        if (family(page) == MobileFamily.FRAMES_POCKET) {
            y = page.kit().words(page.c(), y + 2, say(MobileTexts.LOCK_AFTER));
        }
        y = page.kit().panel(page.c(), y, rows);
        return page.kit().words(page.c(), y, say(MobileTexts.AUTO_LOCK_NOTE));
    }

    private static float textSize(final AppPage page, final float top) {
        final int now = page.frame().setup().value(MobileSetting.TEXT_SIZE);
        final List<IAppKit.IRow> rows = new ArrayList<>();
        for (int n = 0; n < SIZES.length; n++) {
            final int size = n;
            rows.add(new IAppKit.Choice(say(SIZES[n]), n == now, MobileTap.run(() -> set(page,
                    MobileSetting.TEXT_SIZE, size))));
        }
        final float y = page.kit().panel(page.c(), top, rows);
        final float size = page.kit().style().small();
        page.c().text(say(SettingsTexts.SIZE_SAMPLE), 8, y, page.kit().ink(Tone.TEXT), size);
        return y + 14;
    }

    /* The maker's own, and the gallery's photos under it, the one chosen ringed. */
    private static float wallpaper(final AppPage page, final float top) {
        final MobileCanvas c = page.c();
        final IAppKit kit = page.kit();
        final int now = page.frame().setup().value(MobileSetting.WALLPAPER);
        float y = kit.panel(c, top, List.of(new IAppKit.Choice(say(SettingsTexts.THE_MAKERS), now == 0,
                MobileTap.run(() -> set(page, MobileSetting.WALLPAPER, 0)))));
        y = kit.section(c, y, say(SettingsTexts.CHOOSE_A_PHOTO));
        final PortableGalleryPayload gallery = PortableApps.gallery(page.device());
        final List<PortableGalleryPayload.Picture> pictures = gallery == null ? List.of()
                : gallery.pictures().reversed();
        if (pictures.isEmpty()) {
            return kit.words(c, y + 6, say(SettingsTexts.NO_PHOTOS));
        }
        final float cell = (c.width() - 2 * PHOTO_X - (PHOTOS_ACROSS - 1) * 3) / PHOTOS_ACROSS;
        final float tall = cell * 4 / 3;
        for (int n = 0; n < pictures.size(); n++) {
            final int number = pictures.get(n).number();
            final float x = PHOTO_X + n % PHOTOS_ACROSS * (cell + 3);
            final float at = y + 2 + (float) (n / PHOTOS_ACROSS) * (tall + 3);
            final ResourceLocation texture = GalleryTextures.of(page.device(), number);
            if (number == now) {
                c.rounded(x - 1.5F, at - 1.5F, cell + 3, tall + 3, 2, kit.ink(Tone.ACCENT), null);
            }
            if (texture != null) {
                photo(c, texture, x, at, cell, tall);
            } else {
                c.rect(x, at, cell, tall, kit.ink(Tone.LINE));
            }
            c.press(x, at, cell, tall, MobileTap.run(() -> set(page, MobileSetting.WALLPAPER, number)));
        }
        return y + 6 + (float) ((pictures.size() + PHOTOS_ACROSS - 1) / PHOTOS_ACROSS) * (tall + 3);
    }

    /* The apps that notify, each on or off: the network's alerts, the Clock, and those made by players. */
    private static float notifications(final AppPage page, final float top) {
        final MobileFrame f = page.frame();
        final List<IAppKit.IRow> rows = new ArrayList<>();
        rows.add(notifies(page, MobileApp.ALERTS.serializedName(), say(SettingsTexts.FROM_THE_NETWORK)));
        for (final MobileApp app : List.of(MobileApp.CLOCK, MobileApp.MESSENGER)) {
            if (f.installed().contains(app)) {
                rows.add(notifies(page, app.serializedName(), MobileParts.name(app, f.model().system())));
            }
        }
        // One made by a player notifies once its player let it.
        for (final PortableViewPayload.Own own : f.owned()) {
            if (Boolean.TRUE.equals(own.said().get(AppPermission.NOTIFICATIONS))) {
                rows.add(notifies(page, own.card().id(), own.card().title()));
            }
        }
        final float y = page.kit().panel(page.c(), top, rows);
        return page.kit().words(page.c(), y, say(SettingsTexts.NOTIFICATIONS_NOTE));
    }

    private static IAppKit.IRow notifies(final AppPage page, final String app, final String name) {
        final boolean on = page.frame().setup().settings().notifies(app);
        return new IAppKit.Switch(name, "", on, MobileTap.run(() -> page.send(PortableActionPayload.numbered(
                page.device(), Action.NOTIFY, app, on ? 0L : 1L))));
    }

    private static float sounds(final AppPage page, final float top) {
        final MobileCanvas c = page.c();
        final IAppKit kit = page.kit();
        final float y = kit.panel(c, kit.section(c, top + 2, say(SettingsTexts.VOLUME)),
                List.of(slider(page, MobileSetting.VOLUME, MobileGlyphs.MUTED, MobileGlyphs.SPEAKER)));
        return kit.panel(c, y, List.of(toggle(page, MobileSetting.ALERT_SOUNDS, SettingsTexts.ALERT_SOUNDS, ""),
                toggle(page, MobileSetting.KEY_CLICKS, SettingsTexts.KEY_CLICKS, "")));
    }

    /* What the lock asks for: one of the kinds its system has; choosing one asks its secret. */
    private static float lock(final AppPage page, final float top) {
        final MobileSetup setup = page.frame().setup();
        final MobileLock now = setup.lock();
        final SettingsState at = page.session().settings();
        final List<IAppKit.IRow> rows = new ArrayList<>();
        for (final MobileLock kind : MobileLock.of(page.frame().model().system())) {
            rows.add(new IAppKit.Choice(say(nameOf(kind)), kind == now, MobileTap.run(() -> {
                if (kind != now) {
                    at.setLock(kind, now);
                }
            })));
        }
        float y = page.kit().panel(page.c(), top, rows);
        if (now.asks()) {
            y = page.kit().panel(page.c(), y, List.of(new IAppKit.Act(say(SettingsTexts.LOCK_CHANGE), Tone.ACCENT,
                    MobileTap.run(() -> at.setLock(now, now)))));
        }
        return page.kit().words(page.c(), y, say(SettingsTexts.LOCK_NOTE));
    }

    /* How full it is and how long that lasts, saving power, and what each app spent since it was last full. */
    private static float battery(final AppPage page, final float top) {
        final MobileCanvas c = page.c();
        final IAppKit kit = page.kit();
        final MobileFrame f = page.frame();
        c.text(MobileParts.say(MobileTexts.PERCENT.with(f.battery())), c.width() / 2.0F, top + 4, kit.ink(Tone.TEXT),
                MobileCanvas.BIG, Align.CENTRE, false);
        kit.note(c, top + 23, MobileParts.say(SettingsTexts.TIME_LEFT.with(MobileParts.timeLeft(f))), Tone.DIM);
        float y = top + 35;
        if (MobileSetting.LOW_POWER.on(f.model())) {
            y = kit.panel(c, y, List.of(toggle(page, MobileSetting.LOW_POWER, family(page) == MobileFamily.QOS
                    ? SettingsTexts.LOW_POWER_MODE : SettingsTexts.POWER_SAVING, "")));
            y = kit.words(c, y, say(SettingsTexts.LOW_POWER_NOTE));
        }
        y = kit.section(c, y, say(SettingsTexts.USED_SINCE_FULL));
        final List<IAppKit.IRow> rows = new ArrayList<>();
        for (final PortableUse.Share share : f.setup().use()) {
            rows.add(new IAppKit.Link(nameOf(share.app(), f.model().system()),
                    MobileParts.say(MobileTexts.PERCENT.with(share.percent())), null));
        }
        if (rows.isEmpty()) {
            kit.note(c, y + 4, say(SettingsTexts.NOTHING_USED), Tone.DIM);
            return y + 16;
        }
        return kit.panel(c, y, rows);
    }

    /* Whether apps may learn where it is, and what those made by players were let use. */
    private static float privacy(final AppPage page, final float top) {
        final MobileCanvas c = page.c();
        final IAppKit kit = page.kit();
        float y = top;
        if (MobileSetting.LOCATION.on(page.frame().model())) {
            y = kit.panel(c, y, List.of(toggle(page, MobileSetting.LOCATION, SettingsTexts.LOCATION, "")));
            y = kit.words(c, y, say(SettingsTexts.LOCATION_NOTE));
        }
        if (page.frame().owned().isEmpty()) {
            y = kit.section(c, y, say(SettingsTexts.WHAT_APPS_MAY));
            return kit.words(c, y + 5, say(SettingsTexts.NO_APP_ASKED));
        }
        // Each app made by a player, with what it asked for and what its player said, which they may take back.
        for (final PortableViewPayload.Own own : page.frame().owned()) {
            y = kit.section(c, y, own.card().title());
            final List<IAppKit.IRow> rows = new ArrayList<>();
            for (final AppPermission permission : AppPermission.values()) {
                final Boolean said = own.said().get(permission);
                if (said != null) {
                    rows.add(new IAppKit.Switch(say(permission.word()), "", said, MobileTap.run(() ->
                            page.send(PortableActionPayload.texted(page.device(), Action.OWN_ALLOW, own.card().id(),
                                    permission.serializedName(), said ? 0L : 1L)))));
                }
            }
            y = rows.isEmpty() ? kit.words(c, y + 5, say(SettingsTexts.ASKED_NOTHING)) : kit.panel(c, y, rows);
        }
        return y;
    }

    /* How full it is, with a bar, and what each thing on it takes; a row opens the app it is in. */
    private static float storage(final AppPage page, final float top) {
        final MobileCanvas c = page.c();
        final IAppKit kit = page.kit();
        final MobileFrame f = page.frame();
        final PortableModel model = f.model();
        final PortableStorage.Room room = f.room();
        c.text(MobileParts.storage(f), 7, top + 3, kit.ink(Tone.TEXT), MobileCanvas.SMALL);
        kit.meter(c, 7, top + 13, c.width() - 14, MobileParts.storageShare(f), Tone.TEXT);
        final List<IAppKit.IRow> rows = new ArrayList<>();
        rows.add(new IAppKit.Link(say(SettingsTexts.SYSTEM),
                MobileParts.say(PortableModel.size(model.system().footprintMb())), null));
        if (f.installed().contains(MobileApp.GALLERY)) {
            rows.add(new IAppKit.Link(say(SettingsTexts.PHOTOS_AND_VIDEOS), MobileParts.size(model, room.pictures()),
                    MobileTap.open(MobileApp.GALLERY)));
        }
        rows.add(new IAppKit.Link(say(SettingsTexts.SONGS), MobileParts.size(model, room.songs()),
                MobileTap.open(MobileApp.MUSIC)));
        rows.add(new IAppKit.Link(say(SettingsTexts.ITEMS), MobileParts.number(room.items()
                / PortableStorage.ITEM_WEIGHT), MobileTap.open(MobileApp.NETWORK)));
        rows.add(new IAppKit.Link(say(SettingsTexts.APPS), MobileParts.size(model, room.apps()), null));
        float y = kit.panel(c, top + 22, rows);
        // Those made by players one by one, each opened by a tap; the home takes one off.
        final List<IAppKit.IRow> own = new ArrayList<>();
        for (final PortableViewPayload.Own app : f.owned()) {
            own.add(new IAppKit.Link(app.card().title(), MobileParts.size(model, PortableStorage.pictureWeight(model,
                    app.card().chars())), MobileTap.open(OpenApp.own(app.card().id()))));
        }
        if (!own.isEmpty()) {
            y = kit.panel(c, kit.section(c, y, say(StoreShelf.MADE_BY_PLAYERS)), own);
        }
        return y;
    }

    private static float general(final AppPage page, final float top) {
        final MobileFamily family = family(page);
        final List<IAppKit.IRow> rows = new ArrayList<>();
        if (family == MobileFamily.QOS) {
            rows.add(new IAppKit.Link(say(SettingsTexts.ABOUT), "", opens(page, SettingsPage.ABOUT)));
        }
        rows.add(toggle(page, MobileSetting.HOURS_24, family == MobileFamily.QOS ? SettingsTexts.HOURS_24
                : SettingsTexts.HOURS_24_FORMAT, ""));
        if (MobileSetting.ROTATE.on(page.frame().model())) {
            rows.add(toggle(page, MobileSetting.ROTATE, SettingsTexts.ROTATE, ""));
        }
        final float y = page.kit().panel(page.c(), top, rows);
        return page.kit().panel(page.c(), y, List.of(new IAppKit.Link(say(SettingsTexts.ERASE), "",
                opens(page, SettingsPage.ERASE))));
    }

    /* What the device is; seven taps on its build number bring Developer options. */
    private static float about(final AppPage page, final float top) {
        final MobileFrame f = page.frame();
        final PortableModel model = f.model();
        final MobileSystem system = model.system();
        final List<IAppKit.IRow> what = new ArrayList<>();
        what.add(new IAppKit.Link(say(SettingsTexts.MODEL), MobileParts.deviceName(model), null));
        what.add(new IAppKit.Link(say(SettingsTexts.OWNER), f.owner(), null));
        what.add(new IAppKit.Link(say(SettingsTexts.PROCESSOR), MobileParts.say(model.chip()), null));
        what.add(new IAppKit.Link(say(SettingsTexts.INSTRUCTIONS), model.isa().name(), null));
        what.add(new IAppKit.Link(say(SettingsTexts.MEMORY), MobileParts.say(PortableModel.size(model.memoryMb())),
                null));
        what.add(new IAppKit.Link(say(SettingsTexts.STORAGE), MobileParts.say(PortableModel.size(
                model.totalStorageMb())), null));
        what.add(new IAppKit.Link(say(SettingsTexts.WIFI_STANDARD), model.wifi().accessPointName(), null));
        final List<IAppKit.IRow> software = new ArrayList<>();
        software.add(new IAppKit.Link(say(system.family() == MobileFamily.DROIDIX ? SettingsTexts.DROIDIX_VERSION
                : SettingsTexts.VERSION), system.version(), null));
        if (!system.kernel().isEmpty()) {
            software.add(new IAppKit.Link(say(SettingsTexts.KERNEL_VERSION), system.kernel(), null));
        }
        software.add(new IAppKit.Link(say(SettingsTexts.BUILD_NUMBER), system.build(),
                MobileSetting.DEVELOPER.on(model) ? MobileTap.run(() -> tapBuild(page)) : null));
        final float y = page.kit().panel(page.c(), top, what);
        return page.kit().panel(page.c(), y, software);
    }

    private static void tapBuild(final AppPage page) {
        if (page.frame().on(MobileSetting.DEVELOPER)) {
            page.session().overlay().say(say(SettingsTexts.ALREADY_DEVELOPER));
            return;
        }
        final int left = page.session().settings().tapBuild();
        if (left == 0) {
            set(page, MobileSetting.DEVELOPER, 1);
            page.session().overlay().say(say(SettingsTexts.NOW_DEVELOPER));
        } else if (left < SettingsState.DEVELOPER_TAPS / 2 + 1) {
            page.session().overlay().say(MobileTexts.say(SettingsTexts.STEPS_AWAY.with(left)));
        }
    }

    private static float developer(final AppPage page, final float top) {
        final MobileCanvas c = page.c();
        final IAppKit kit = page.kit();
        final PortableModel model = page.frame().model();
        final float y = kit.panel(c, top, List.of(toggle(page, MobileSetting.DEVELOPER, SettingsTexts.ON, "")));
        final List<IAppKit.IRow> rows = new ArrayList<>();
        rows.add(toggle(page, MobileSetting.FROM_STUDIO, SettingsTexts.FROM_STUDIO,
                say(SettingsTexts.FROM_STUDIO_NOTE)));
        if (MobileSetting.UNKNOWN_APPS.on(model)) {
            rows.add(toggle(page, MobileSetting.UNKNOWN_APPS, SettingsTexts.UNKNOWN_APPS,
                    say(SettingsTexts.UNKNOWN_APPS_NOTE)));
            rows.add(toggle(page, MobileSetting.SHOW_TOUCHES, SettingsTexts.SHOW_TOUCHES, ""));
            rows.add(toggle(page, MobileSetting.STAY_AWAKE, SettingsTexts.STAY_AWAKE,
                    say(SettingsTexts.STAY_AWAKE_NOTE)));
            rows.add(toggle(page, MobileSetting.SHOW_CPU, SettingsTexts.SHOW_CPU, say(SettingsTexts.SHOW_CPU_NOTE)));
        }
        return kit.panel(c, y, rows);
    }

    /* What erasing it takes away, and what keeps it from being erased now; asked twice before it is done. */
    private static float erase(final AppPage page, final float top) {
        final PortableSystem.Keeps keeps = page.frame().setup().keeps().orElse(null);
        final SettingsState at = page.session().settings();
        final float y = page.kit().words(page.c(), top + 8, say(SettingsTexts.ERASE_NOTE));
        if (keeps != null) {
            return page.kit().words(page.c(), y + 4, say(keeps == PortableSystem.Keeps.ITEMS
                    ? SettingsTexts.HOLDS_ITEMS : SettingsTexts.HOLDS_COINS));
        }
        return page.kit().panel(page.c(), y, List.of(new IAppKit.Act(say(SettingsTexts.ERASE), Tone.BAD,
                MobileTap.run(() -> at.erasing(true)))));
    }

    private static void askErase(final AppPage page, final SettingsState at) {
        final boolean sure = at.erasing() > 1;
        page.kit().dialog(page.c(), say(sure ? SettingsTexts.ERASE_SURE : SettingsTexts.ERASE_ASK), "",
                new IAppKit.Entry(say(SettingsTexts.CANCEL), MobileTap.run(() -> at.erasing(false))),
                new IAppKit.Entry(say(SettingsTexts.ERASE_NOW), MobileTap.run(() -> {
                    at.erasing(true);
                    if (sure) {
                        page.send(PortableActionPayload.of(page.device(), Action.ERASE));
                        page.session().erased();
                    }
                })));
    }

    /* A switch of the settings, which turns the other way when tapped. */
    private static IAppKit.IRow toggle(final AppPage page, final MobileSetting setting, final TextKey name,
                                       final String under) {
        final boolean on = page.frame().on(setting);
        return new IAppKit.Switch(say(name), under, on, MobileTap.run(() -> set(page, setting, on ? 0 : 1)));
    }

    /* A slider from nought to a hundred, heard by the server where the finger goes up. */
    private static IAppKit.IRow slider(final AppPage page, final MobileSetting setting, final String[] less,
                                       final String[] more) {
        final SettingsState at = page.session().settings();
        return new IAppKit.Slider(at.value(page.frame().setup(), setting) / (float) HUNDRED, less, more,
                slide(at, page.device(), setting));
    }

    /** What drawing a slider of {@code setting} along does, from nought to a hundred, wherever it is drawn. */
    static MobileTap.ISlide slide(final SettingsState at, final UUID device, final MobileSetting setting) {
        return (along, done) -> {
            final int value = Math.round(along * HUNDRED);
            at.draw(setting, value);
            if (done) {
                PacketDistributor.sendToServer(PortableActionPayload.numbered(device, Action.SET,
                        setting.serializedName(), value));
            }
        };
    }

    private static void set(final AppPage page, final MobileSetting setting, final long value) {
        page.send(PortableActionPayload.numbered(page.device(), Action.SET, setting.serializedName(), value));
    }

    private static IAppKit.Setting entry(final AppPage page, final SettingsPage to, final String[] glyph,
                                         final int colour, final String value) {
        return new IAppKit.Setting(glyph, colour, titleOf(page, to), value, opens(page, to));
    }

    private static MobileTap opens(final AppPage page, final SettingsPage to) {
        return MobileTap.run(() -> {
            page.session().settings().open(to);
            page.session().scrolling().top();
            page.state().askSoon();
        });
    }

    private static IAppKit.Group group(final TextKey name, final IAppKit.Setting... entries) {
        return new IAppKit.Group(say(name), List.of(entries));
    }

    /* A photo cut about its middle to the shape of {@code w} by {@code h}. */
    private static void photo(final MobileCanvas c, final ResourceLocation texture, final float x, final float y,
                              final float w, final float h) {
        final int texW = GalleryTextures.WIDTH;
        final int texH = GalleryTextures.HEIGHT;
        final int u = Math.min(texW, Math.round(texH * w / h));
        c.picture(texture, texW, texH, (texW - u) / 2, 0, u, texH, x, y, w, h);
    }

    /* What a page is called on the family's systems. */
    private static String titleOf(final AppPage page, final SettingsPage shown) {
        final MobileFamily family = family(page);
        final boolean qos = family == MobileFamily.QOS;
        final boolean pocket = family == MobileFamily.FRAMES_POCKET;
        return say(switch (shown) {
            case ROOT -> SettingsTexts.TITLE;
            case DISPLAY -> qos ? SettingsTexts.DISPLAY_AND_BRIGHTNESS : pocket ? SettingsTexts.BACKLIGHT
                    : SettingsTexts.DISPLAY;
            case AUTO_LOCK -> qos ? MobileTexts.AUTO_LOCK : pocket ? SettingsTexts.POWER : MobileTexts.SCREEN_TIMEOUT;
            case TEXT_SIZE -> qos ? SettingsTexts.TEXT_SIZE : SettingsTexts.FONT_SIZE;
            case WALLPAPER -> SettingsTexts.WALLPAPER;
            case NOTIFICATIONS -> SettingsTexts.NOTIFICATIONS;
            case SOUNDS -> SettingsTexts.SOUNDS;
            case LOCK, LOCK_SECRET -> qos ? SettingsTexts.PASSCODE : pocket ? SettingsTexts.LOCK
                    : SettingsTexts.LOCK_SCREEN;
            case BATTERY -> SettingsTexts.BATTERY;
            case PRIVACY -> SettingsTexts.PRIVACY;
            case STORAGE -> pocket ? SettingsTexts.MEMORY : SettingsTexts.STORAGE;
            case GENERAL -> family == MobileFamily.DROIDIX ? SettingsTexts.GENERAL_MANAGEMENT : SettingsTexts.GENERAL;
            case ABOUT -> family == MobileFamily.DROIDIX ? SettingsTexts.ABOUT_DEVICE : SettingsTexts.ABOUT;
            case DEVELOPER -> qos ? SettingsTexts.DEVELOPER : SettingsTexts.DEVELOPER_OPTIONS;
            case ERASE -> SettingsTexts.ERASE;
        });
    }

    private static TextKey nameOf(final MobileLock kind) {
        return switch (kind) {
            case NONE -> SettingsTexts.LOCK_NONE;
            case DIGITS_4 -> SettingsTexts.LOCK_DIGITS_4;
            case DIGITS_6 -> SettingsTexts.LOCK_DIGITS_6;
            case PATTERN -> SettingsTexts.LOCK_PATTERN;
        };
    }

    /* The app of that name, as the battery's page calls it: the system's own, or a player's by its package's name. */
    private static String nameOf(final String app, final MobileSystem system) {
        final MobileApp own = MobileApp.byName(app);
        if (own != null || PortableUse.SYSTEM.equals(app)) {
            return own == null ? say(SettingsTexts.SYSTEM) : MobileParts.name(own, system);
        }
        final AppCard card = OwnAppViews.card(app);
        return card == null ? app : card.title();
    }

    private static MobileFamily family(final AppPage page) {
        return page.frame().model().system().family();
    }

    private static String say(final TextKey key) {
        return MobileTexts.say(key);
    }

    /** The colours of the entries' icons, as the palette above names them. */
    private record Icons(int blue, int red, int pink, int sky, int green, int grey, int violet, int orange) {
    }
}
