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
import dev.jstech.computers.operation.payload.portable.PortableActionPayload.Action;
import dev.jstech.computers.operation.payload.portable.PortableGalleryPayload;
import dev.jstech.computers.portable.MobileSetting;
import dev.jstech.computers.portable.PortableClock;
import dev.jstech.computers.portable.PortablePicture;
import dev.jstech.core.client.audio.media.MediaPictures;
import dev.jstech.core.client.video.VideoPlayer;
import dev.jstech.core.client.video.VideoStrip;
import dev.jstech.core.client.video.VideoTexture;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import java.util.Locale;
import java.util.UUID;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * A picture or a video of the gallery, open out of its album over black (computers/docs/design/wireless.md): when it
 * was taken over it, how it was taken on it; a video's strip under it, which goes to any of it, with how far it is and
 * how long; and what is done with it at the foot: sending it, liking it, playing and pausing it, deleting it, and
 * cutting a video. Touched, it fills the glass, watched with the device on its side.
 */
@PaletteHolder
final class GalleryViewer {

    private static final float HEAD = 16.0F;
    private static final float FOOT = 30.0F;
    private static final float STRIP_H = 22.0F;
    private static final float SIDE = 10.0F;
    /* How wide what is done with a picture is drawn at the foot. */
    private static final float MARK = 14.0F;
    private static final int MILLIS_A_SECOND = 1_000;
    private static final int SECONDS_A_MINUTE = 60;
    private static final String[] HEART = {".XX.XX.", "XXXXXXX", "XXXXXXX", ".XXXXX.", "..XXX..", "...X..."};
    private static final String[] PLAY = {"XX......", "XXXX....", "XXXXXX..", "XXXXXXXX", "XXXXXX..", "XXXX....",
        "XX......"};
    private static final String[] NOT_YET = {".XX.XX.", "X..X..X", "X.....X", ".X...X.", "..X.X..", "...X..."};
    /** The black it is watched on, its words, the blue of what can be touched, the strip's hand, the part cut. */
    private static final Palette<Colours> COLOURS = Palettes.declare(JsComputers.MODID, "mobile/viewer",
            new Colours(0xFF000000, 0xFFFFFFFF, 0xFFA8A8AE, 0xFF0A84FF, 0x8C1C2030, 0xFFFFCC00, 0xB4000000));

    private GalleryViewer() {
    }

    /** Draws the picture open on {@code page}, over the whole of it under the status bar. */
    static void paint(final AppPage page, final PortableGalleryPayload.Picture picture) {
        final Colours k = COLOURS.get();
        final MobileCanvas c = page.c();
        final GalleryState at = page.session().gallery();
        final float w = c.width();
        final float top = page.top();
        final float foot = page.bottom();
        c.rect(0, 0, w, c.height(), k.black());
        head(page, k, at, picture, top);
        final boolean video = picture.take().video();
        final float under = foot - FOOT - (video ? STRIP_H + 14 : 0);
        shown(c, k, at, picture, page.device(), top + HEAD, under);
        c.press(0, top + HEAD, w, under - top - HEAD, MobileTap.run(() -> at.full(true)));
        if (video) {
            strip(c, k, at, picture, under + 4);
        }
        buttons(page, k, at, picture, foot - FOOT / 2 - 3);
        over(page, at, picture);
    }

    /**
     * Draws it filling the glass, however the device is held, with nothing over it but a video's strip along its foot;
     * touched, it plays or pauses, and its corner goes back.
     */
    static void full(final MobileCanvas c, final MobileSession session,
                     final PortableGalleryPayload.Picture picture) {
        final Colours k = COLOURS.get();
        final GalleryState at = session.gallery();
        final float w = c.width();
        final float h = c.height();
        c.rect(0, 0, w, h, k.black());
        shown(c, k, at, picture, session.device(), 0, h);
        c.press(0, 0, w, h, MobileTap.run(picture.take().video() ? at::playOrPause : () -> at.full(false)));
        final VideoPlayer player = at.player();
        if (player != null && !player.playing()) {
            c.disc(w / 2, h / 2, 13, k.shade());
            big(c, PLAY, w / 2 + 1, h / 2, k.white());
            line(c, k, at, player, h - 12);
        }
        c.disc(11, 11, 8, k.shade());
        c.glyph(MobileGlyphs.BACK, 9.5F, 8.5F, k.white(), 1);
        c.press(0, 0, 26, 24, MobileTap.run(() -> at.full(false)));
    }

    /**
     * Asks over the page whether {@code picture} is to be deleted, which nothing brings back: kept, only the question
     * goes; deleted, {@code gone} is done too.
     */
    static void askToDelete(final AppPage page, final PortableGalleryPayload.Picture picture, final Runnable gone) {
        final GalleryState at = page.session().gallery();
        page.kit().dialog(page.c(), MobileTexts.say(GalleryTexts.DELETE_IT.with(picture.fileName())),
                MobileTexts.say(GalleryTexts.GONE_FOR_GOOD),
                new IAppKit.Entry(MobileTexts.say(GalleryTexts.CANCEL), MobileTap.run(() -> at.deleting(false))),
                new IAppKit.Entry(MobileTexts.say(AppTexts.DELETE), MobileTap.run(() -> {
                    page.send(PortableActionPayload.numbered(page.device(), Action.DELETE_PICTURE, "",
                            picture.number()));
                    at.deleting(false);
                    gone.run();
                })));
    }

    /** A time in a video as a player says it: {@code 0:07}. */
    static String time(final long millis) {
        final long seconds = Math.max(0L, millis) / MILLIS_A_SECOND;
        return String.format(Locale.ROOT, "%d:%02d", seconds / SECONDS_A_MINUTE, seconds % SECONDS_A_MINUTE);
    }

    private static void head(final AppPage page, final Colours k, final GalleryState at,
                             final PortableGalleryPayload.Picture picture, final float top) {
        final MobileCanvas c = page.c();
        final float w = c.width();
        final String album = MobileTexts.say(GalleryTexts.ALBUM);
        c.glyph(MobileGlyphs.BACK, 6, top + 5, k.blue(), 1);
        final float left = 12 + c.text(album, 12, top + 4.5F, k.blue(), MobileCanvas.SMALL);
        c.press(0, top, left, HEAD, MobileTap.BACK);
        final PortablePicture.Take take = picture.take();
        float right = w - 6;
        if (take.video()) {
            final String edit = MobileTexts.say(at.cutting() ? GalleryTexts.CANCEL : GalleryTexts.EDIT);
            right -= c.text(edit, w - 6, top + 4.5F, k.blue(), MobileCanvas.SMALL, Align.RIGHT, false) + 4;
            c.press(right, top, w - right, HEAD, MobileTap.run(() -> at.cutting(!at.cutting())));
        }
        final String time = PortableClock.time(take.taken(), page.frame().on(MobileSetting.HOURS_24));
        final String when = MobileTexts.say(GalleryTexts.WHEN.with(take.day(), time));
        // Where there is no room for the day too, only the time.
        c.text(c.width(when, MobileCanvas.SMALL) <= right - left - 6 ? when : time, (left + right) / 2, top + 4.5F,
                k.white(), MobileCanvas.SMALL, Align.CENTRE, false);
    }

    /* The picture as large as fits between {@code top} and {@code foot}, and on a video how it was taken. */
    private static void shown(final MobileCanvas c, final Colours k, final GalleryState at,
                              final PortableGalleryPayload.Picture picture, final UUID device, final float top,
                              final float foot) {
        final PortablePicture.Take take = picture.take();
        final float w = c.width();
        final float room = foot - top;
        final float scale = Math.min(w / take.width(), room / take.height());
        final float pw = take.width() * scale;
        final float ph = take.height() * scale;
        final float x = (w - pw) / 2;
        final float y = top + (room - ph) / 2;
        final Texture texture = texture(at, picture);
        if (texture != null) {
            c.picture(texture.name(), texture.width(), texture.height(), 0, 0, texture.width(), texture.height(), x, y,
                    pw, ph);
        } else {
            // Until it has come, the small copy its gallery has, as a photograph that is still loading looks.
            final ResourceLocation small = GalleryTextures.of(device, picture.number());
            if (small != null) {
                final float sw = Math.min(pw, ph * GalleryTextures.WIDTH / GalleryTextures.HEIGHT);
                final float sh = sw * GalleryTextures.HEIGHT / GalleryTextures.WIDTH;
                c.picture(small, GalleryTextures.WIDTH, GalleryTextures.HEIGHT, 0, 0, GalleryTextures.WIDTH,
                        GalleryTextures.HEIGHT, (w - sw) / 2, top + (room - sh) / 2, sw, sh);
            }
            c.text(MobileTexts.say(GalleryTexts.LOADING), w / 2, foot - 11, k.quiet(), MobileCanvas.SMALL,
                    Align.CENTRE, false);
        }
        if (take.video()) {
            final String how = MobileTexts.say(CameraTexts.HOW.with(CameraVideos.rowsName(Math.min(take.width(),
                    take.height())), take.rate()));
            final float wide = c.width(how, MobileCanvas.SMALL) + 6;
            c.rounded(x + pw - wide - 4, y + 4, wide, 9, 1, k.pill(), null);
            c.text(how, x + pw - wide / 2 - 4, y + 5.5F, k.white(), MobileCanvas.SMALL, Align.CENTRE, false);
        }
    }

    /* What to draw it by: the picture its video is at, or the picture itself; null while it has not come. */
    @Nullable
    private static Texture texture(final GalleryState at, final PortableGalleryPayload.Picture picture) {
        if (picture.take().video()) {
            final VideoPlayer player = at.player();
            final VideoTexture video = player == null || player.closed() ? null : player.picture();
            return video == null || !video.ready() ? null : new Texture(video.name(), video.width(), video.height());
        }
        final MediaPictures.Shown shown = MediaPictures.of(picture.media());
        return shown == null ? null : new Texture(shown.texture(), shown.width(), shown.height());
    }

    /* The video from end to end, a white hand where it is; while it is cut, the part kept framed in yellow. */
    private static void strip(final MobileCanvas c, final Colours k, final GalleryState at,
                              final PortableGalleryPayload.Picture picture, final float y) {
        final float w = c.width() - 2 * SIDE;
        final VideoStrip strip = at.strip();
        final ResourceLocation texture = strip == null ? null : strip.texture();
        if (texture != null) {
            c.picture(texture, strip.width(), strip.height(), 0, 0, strip.width(), strip.height(), SIDE, y, w,
                    STRIP_H);
        } else {
            c.rect(SIDE, y, w, STRIP_H, k.shade());
        }
        for (int n = 1; n < GalleryState.STRIP_PICTURES; n++) {
            c.rect(SIDE + w * n / GalleryState.STRIP_PICTURES - 0.5F, y, 1, STRIP_H, k.black());
        }
        final VideoPlayer player = at.player();
        final int millis = picture.take().millis();
        final int position = player == null ? 0 : player.position();
        if (at.cutting()) {
            final float from = SIDE + w * at.cutFrom();
            final float to = SIDE + w * at.cutTo();
            c.rect(SIDE, y, from - SIDE, STRIP_H, k.dimmed());
            c.rect(to, y, SIDE + w - to, STRIP_H, k.dimmed());
            c.rect(from, y - 1, to - from, 1, k.yellow());
            c.rect(from, y + STRIP_H, to - from, 1, k.yellow());
            c.rounded(from - 3, y - 1, 3, STRIP_H + 2, 1, k.yellow(), null);
            c.rounded(to, y - 1, 3, STRIP_H + 2, 1, k.yellow(), null);
            c.press(SIDE - 4, y - 2, w + 8, STRIP_H + 4, MobileTap.slide((along, done) -> at.cut(along)));
        } else {
            c.rect(SIDE + w * position / Math.max(1, millis) - 0.5F, y - 2, 1.5F, STRIP_H + 4, k.white());
            c.press(SIDE, y - 2, w, STRIP_H + 4, MobileTap.slide((along, done) -> at.seek(along)));
        }
        final int from = at.cutting() ? Math.round(at.cutFrom() * millis) : position;
        final int to = at.cutting() ? Math.round(at.cutTo() * millis) : millis;
        c.text(time(from), SIDE, y + STRIP_H + 4, k.white(), MobileCanvas.SMALL);
        c.text(time(to), SIDE + w, y + STRIP_H + 4, k.white(), MobileCanvas.SMALL, Align.RIGHT, false);
    }

    /* A plain line along the foot of a video that fills the glass, for how far it is; drawn along to go elsewhere. */
    private static void line(final MobileCanvas c, final Colours k, final GalleryState at, final VideoPlayer player,
                             final float y) {
        final float w = c.width() - 56;
        final float share = (float) player.position() / Math.max(1, player.millis());
        c.text(time(player.position()), 24, y - 3, k.white(), MobileCanvas.SMALL, Align.RIGHT, false);
        c.text(time(player.millis()), c.width() - 24, y - 3, k.white(), MobileCanvas.SMALL);
        c.rounded(28, y - 1, w, 2, 1, k.shade(), null);
        c.rounded(28, y - 1, w * share, 2, 1, k.white(), null);
        c.disc(28 + w * share, y, 2.5F, k.white());
        c.press(28, y - 6, w, 12, MobileTap.slide((along, done) -> at.seek(along)));
    }

    /* What is done with it, along the foot; while its video is cut, only keeping what was cut. */
    private static void buttons(final AppPage page, final Colours k, final GalleryState at,
                                final PortableGalleryPayload.Picture picture, final float y) {
        final MobileCanvas c = page.c();
        final float w = c.width();
        final UUID device = page.device();
        if (at.cutting()) {
            if (!at.measured()) {
                // Until its file has come nobody knows how long it is, so there is no part of it to keep yet.
                c.text(MobileTexts.say(GalleryTexts.LOADING), w / 2, y - 3, k.quiet(), MobileCanvas.NORMAL,
                        Align.CENTRE, true);
                return;
            }
            c.text(MobileTexts.say(GalleryTexts.SAVE_AS_NEW), w / 2, y - 3, k.yellow(), MobileCanvas.NORMAL,
                    Align.CENTRE, true);
            c.press(0, y - 10, w, 20, MobileTap.run(() -> {
                page.send(PortableActionPayload.texted(device, Action.CUT_VIDEO, "", at.span(), picture.number()));
                at.close();
            }));
            return;
        }
        button(c, MobileGlyphs.SHARE, w * 0.11F, y, k.blue(), MobileTap.run(() -> at.sending(true)));
        button(c, picture.liked() ? HEART : NOT_YET, w * 0.28F, y, k.blue(), MobileTap.run(() ->
                PacketDistributor.sendToServer(PortableActionPayload.numbered(device, Action.LIKE_PICTURE, "",
                        picture.number()))));
        final VideoPlayer player = at.player();
        if (player != null) {
            button(c, player.playing() ? MobileGlyphs.PAUSE : PLAY, w * 0.5F, y, k.white(),
                    MobileTap.run(at::playOrPause));
        }
        button(c, MobileGlyphs.TRASH, w * 0.88F, y, k.blue(), MobileTap.run(() -> at.deleting(true)));
    }

    private static void button(final MobileCanvas c, final String[] glyph, final float x, final float y,
                               final int colour, final MobileTap tap) {
        big(c, glyph, x, y, colour);
        c.press(x - 11, y - 11, 22, 22, tap);
    }

    /* A glyph as large as a mark at the foot is, about its middle. */
    private static void big(final MobileCanvas c, final String[] glyph, final float x, final float y,
                            final int colour) {
        final int times = Math.max(2, Math.round(MARK / MobileGlyphs.width(glyph)));
        c.glyph(glyph, x - MobileGlyphs.width(glyph) * times / 2.0F, y - glyph.length * times / 2.0F, colour, times);
    }

    /* What is asked over it: which computer it is sent to, or whether it is deleted. */
    private static void over(final AppPage page, final GalleryState at,
                             final PortableGalleryPayload.Picture picture) {
        if (at.deleting()) {
            askToDelete(page, picture, at::close);
        } else if (at.sending()) {
            GalleryAppView.sheet(page, picture, () -> at.sending(false));
        } else {
            GalleryAppView.cameTo(page);
        }
    }

    /* A texture and its size. */
    private record Texture(ResourceLocation name, int width, int height) {
    }

    /** The viewer's colours, as the palette above names them. */
    private record Colours(int black, int white, int quiet, int blue, int pill, int yellow, int dimmed) {

        /* What lies under a button over a picture. */
        int shade() {
            return dimmed;
        }
    }
}
