/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.PortableItems;
import dev.jstech.computers.hardware.EraStorage;
import dev.jstech.computers.operation.payload.portable.PortableGalleryPayload;
import dev.jstech.computers.operation.payload.portable.PortableWifiPayload;
import dev.jstech.computers.portable.MobileApp;
import dev.jstech.computers.portable.MobileSetting;
import dev.jstech.computers.portable.MobileSystem;
import dev.jstech.computers.portable.PortableAlert;
import dev.jstech.computers.portable.PortableBattery;
import dev.jstech.computers.portable.PortableModel;
import dev.jstech.computers.portable.PortableStorage;
import dev.jstech.core.client.audio.media.MediaPictures;
import dev.jstech.core.format.Unit;
import dev.jstech.core.format.UnitFormatter;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * What every family's screens draw alike: the battery's and the Wi-Fi's glyphs on a status bar, the signal's bars, the
 * badge on an app's icon, and the words of a count, a link and a battery's time left.
 */
@PaletteHolder
final class MobileParts {

    /*
     * What every family draws alike: white and black, the red of an icon's badge, and the battery a device shows on its
     * charger, its outline and its green.
     */
    private static final Palette<Colours> COLOURS = Palettes.declare(JsComputers.MODID, "mobile/shared",
            new Colours(0xFFFFFFFF, 0xFF000000, 0xFFFF3B30, 0xFFEBEBEB, 0xFF4CD964, 0xFFFF3B30, 0x6E000000));
    /* How dim a glyph without a link is: its colour at this alpha. */
    private static final int DIM_ALPHA = 0x66;
    /* A game hour, in the ticks a battery's time left is counted in, and the hours of a day. */
    private static final int TICKS_AN_HOUR = 1_000;
    private static final int HOURS_A_DAY = 24;
    private static final int TICKS_A_SECOND = 20;
    private static final long BYTES_A_MB = 1_048_576L;

    private MobileParts() {
    }

    /** The shared colours. */
    static Colours colours() {
        return COLOURS.get();
    }

    /** A battery eleven pixels by six, its level filled in {@code fill} (or its own colour), its tip on the right. */
    static void battery(final MobileCanvas c, final float x, final float y, final int argb, final int percent,
                        @Nullable final Integer fill) {
        c.rect(x, y, 11, 1, argb);
        c.rect(x, y + 5, 11, 1, argb);
        c.rect(x, y, 1, 6, argb);
        c.rect(x + 10, y, 1, 6, argb);
        c.rect(x + 2, y + 2, Math.max(1, Math.round(7 * percent / 100.0F)), 2, fill == null ? argb : fill);
        c.rect(x + 11, y + 2, 1, 2, argb);
    }

    /** The Wi-Fi's arcs, while the device has a link; nothing without one. */
    static void wifi(final MobileCanvas c, final MobileFrame f, final float x, final float y, final int argb) {
        if (f.link() != null) {
            c.glyph(MobileArt.WIFI, x, y, argb, 1);
        }
    }

    /** The signal's four bars, all lit while the device has a link, all dim without one. */
    static void bars(final MobileCanvas c, final MobileFrame f, final float x, final float y, final int argb) {
        final int dim = (argb & 0xFFFFFF) | (DIM_ALPHA << 24);
        for (int k = 0; k < 4; k++) {
            final int tall = 2 + k;
            c.rect(x + k * 2, y + 6 - tall, 1, tall, f.link() != null ? argb : dim);
        }
    }

    /**
     * {@code f}'s wallpaper across the screen: the gallery's picture its settings chose, cut about its middle to the
     * screen's shape, or its maker's own.
     */
    static void wallpaper(final MobileCanvas c, final MobileFrame f) {
        final PortableModel model = f.model();
        final MediaPictures.Shown whole = whole(f);
        if (whole != null) {
            across(c, whole.texture(), whole.width(), whole.height());
            return;
        }
        final ResourceLocation photo = photo(f);
        if (photo == null) {
            c.picture(MobileArt.wallpaper(model), model.screenWidth() * 2, model.screenHeight() * 2, 0, 0, c.width(),
                    c.height());
            return;
        }
        across(c, photo, GalleryTextures.WIDTH, GalleryTextures.HEIGHT);
    }

    /** The same, out of focus and darkened, as what is behind a lock asking for its secret. */
    static void blurredWallpaper(final MobileCanvas c, final MobileFrame f) {
        final PortableModel model = f.model();
        if (photo(f) != null) {
            wallpaper(c, f);
        } else {
            c.picture(MobileArt.blurredWallpaper(model), MobileArt.BLURRED_WIDTH, MobileArt.BLURRED_HEIGHT, 0, 0,
                    c.width(), c.height());
        }
        c.rect(0, 0, c.width(), c.height(), COLOURS.get().dimmed());
    }

    /* A picture across the whole screen, cut to its shape: a tall screen shows the middle of its width. */
    private static void across(final MobileCanvas c, final ResourceLocation picture, final int texW,
                               final int texH) {
        final float shape = (float) c.width() / c.height();
        final int u = Math.min(texW, Math.round(texH * shape));
        final int v = Math.min(texH, Math.round(texW / shape));
        c.picture(picture, texW, texH, (texW - u) / 2, (texH - v) / 2, u, v, 0, 0, c.width(), c.height());
    }

    /* The gallery's picture chosen as the wallpaper as it was taken, once it has come; its small copy until then. */
    @Nullable
    private static MediaPictures.Shown whole(final MobileFrame f) {
        final int chosen = f.setup().value(MobileSetting.WALLPAPER);
        final PortableGalleryPayload gallery = chosen <= 0 || f.session() == null ? null
                : PortableApps.gallery(f.session().device());
        if (gallery == null) {
            return null;
        }
        for (final PortableGalleryPayload.Picture picture : gallery.pictures()) {
            if (picture.number() == chosen && !picture.take().video()) {
                return MediaPictures.of(picture.media());
            }
        }
        return null;
    }

    /* The small copy of the gallery's picture chosen as the wallpaper, while the player's game has it; else null. */
    @Nullable
    private static ResourceLocation photo(final MobileFrame f) {
        final int chosen = f.setup().value(MobileSetting.WALLPAPER);
        return chosen <= 0 || f.session() == null ? null : GalleryTextures.of(f.session().device(), chosen);
    }

    /** The badge counting {@code count} on an icon whose top right is at {@code (x, y)}; none for none. */
    static void badge(final MobileCanvas c, final float x, final float y, final int count) {
        if (count <= 0) {
            return;
        }
        c.disc(x, y, 4.5F, COLOURS.get().badge());
        c.text(Integer.toString(count), x, y - 3, COLOURS.get().white(), MobileCanvas.SMALL,
                MobileCanvas.Align.CENTRE, false);
    }

    /** Whether the screen of {@code f}'s device is being recorded. */
    static boolean filmed(final MobileFrame f) {
        final CameraVideos.Filming filming = f.session() == null ? null : CameraVideos.of(f.session().device());
        return filming != null && filming.screen();
    }

    /** How many alerts, in words: none, one, or the count. */
    static String count(final int alerts) {
        return switch (alerts) {
            case 0 -> MobileTexts.say(MobileTexts.NO_ALERTS);
            case 1 -> MobileTexts.say(MobileTexts.ONE_ALERT);
            default -> MobileTexts.say(MobileTexts.ALERT_COUNT.with(alerts));
        };
    }

    /** The Wi-Fi the device is on, by its name, or the words for none. */
    static String accessPoint(final MobileFrame f) {
        return f.link() == null ? MobileTexts.say(MobileTexts.NOT_CONNECTED) : f.link().shownName();
    }

    /** Why {@code device} is on no network: one of the Wi-Fi in reach is still to be chosen, or none is in reach. */
    static TextKey unlinked(@Nullable final UUID device) {
        final PortableWifiPayload wifi = device == null ? null : PortableApps.wifi(device);
        return wifi == null || wifi.networks().isEmpty() ? AppTexts.OUT_OF_REACH : AppTexts.CHOOSE_WIFI;
    }

    /** The network the device is on, by its short id, or the words for none. */
    static String network(final MobileFrame f) {
        return f.link() == null ? MobileTexts.say(MobileTexts.NO_NETWORK) : f.link().network();
    }

    /** How long the battery keeps the device on as it is set up, in game days and hours. */
    static String timeLeft(final MobileFrame f) {
        final int millijoules = Math.round(f.battery() / 100.0F * PortableBattery.capacity(f.model()));
        final double drawn = PortableBattery.drawnATick(f.setup().value(MobileSetting.BRIGHTNESS), 0.0,
                f.on(MobileSetting.LOW_POWER));
        final int hours = PortableBattery.secondsLeft(millijoules, drawn) * TICKS_A_SECOND / TICKS_AN_HOUR;
        return hours >= HOURS_A_DAY ? MobileTexts.say(MobileTexts.DAYS_HOURS.with(hours / HOURS_A_DAY,
                hours % HOURS_A_DAY)) : MobileTexts.say(MobileTexts.HOURS.with(hours));
    }

    /** The device's storage as its settings put it: what its system, its pictures and its items take of all of it. */
    static String storage(final MobileFrame f) {
        final PortableModel model = f.model();
        return MobileTexts.say(MobileTexts.OF.with(PortableModel.size(usedMb(f)),
                PortableModel.size(model.totalStorageMb())));
    }

    /** The share of the device's room taken, from 0 to 1, for the bar under its storage. */
    static float storageShare(final MobileFrame f) {
        final int total = f.model().totalStorageMb();
        return total <= 0 ? 0F : Math.min(1F, (float) usedMb(f) / total);
    }

    /** How large {@code weight} thousandths of an item are on {@code model}, as files are written: "12.4 MB". */
    static String size(final PortableModel model, final long weight) {
        final long bytes = weight * EraStorage.mbPerItem(model.era()) * BYTES_A_MB / PortableStorage.ITEM_WEIGHT;
        return UnitFormatter.forCurrentLocale().compact(bytes, Unit.BYTES);
    }

    /* Its system's footprint and what it keeps, in megabytes, as a disk of its era measures them. */
    private static int usedMb(final MobileFrame f) {
        final long kept = f.room().all() * EraStorage.mbPerItem(f.model().era()) / PortableStorage.ITEM_WEIGHT;
        return (int) Math.min(Integer.MAX_VALUE, f.model().system().footprintMb() + kept);
    }

    /** What {@code alert} says, in the player's language. */
    static String title(final PortableAlert alert) {
        return MobileTexts.say(alert.title());
    }

    /** The line under what {@code alert} says. */
    static String detail(final PortableAlert alert) {
        return MobileTexts.say(alert.detail());
    }

    /** The device's own name, its item's. */
    static String deviceName(final PortableModel model) {
        return PortableItems.item(model).getDescription().getString();
    }

    /** {@code app}'s name. */
    static String name(final MobileApp app) {
        return MobileTexts.say(app.word());
    }

    /** {@code app}'s name under its icon, where there is little room. */
    static String label(final MobileApp app) {
        return MobileTexts.say(app.label());
    }

    /** {@code app}'s name on {@code system}: the browser goes by its family's own. */
    static String name(final MobileApp app, final MobileSystem system) {
        return MobileTexts.say(app.word(system.family()));
    }

    /** {@code app}'s name under its icon on {@code system}. */
    static String label(final MobileApp app, final MobileSystem system) {
        return MobileTexts.say(app.label(system.family()));
    }

    /** The first {@code most} of {@code alerts}. */
    static List<PortableAlert> first(final List<PortableAlert> alerts, final int most) {
        return alerts.subList(0, Math.min(most, alerts.size()));
    }

    /** What {@code text} says. */
    static String say(final Text text) {
        return MobileTexts.say(text);
    }

    /** A count as the apps write it, its thousands grouped. */
    static String number(final long count) {
        return String.format(Locale.ROOT, "%,d", count);
    }

    /** The shared colours, as the palette above names them. */
    record Colours(int white, int black, int badge, int batteryLine, int batteryGreen, int batteryRed, int dimmed) {

        /* What lies under words written over a picture. */
        int shade() {
            return dimmed;
        }
    }
}
