/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.portable.CameraState.Mode;
import dev.jstech.computers.client.portable.MobileCanvas.Align;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload.Action;
import dev.jstech.computers.operation.payload.portable.PortableGalleryPayload;
import dev.jstech.computers.portable.MobileApp;
import dev.jstech.computers.portable.PortableModel;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.Text;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * The camera (computers/docs/design/wireless.md): over the viewfinder, what it takes at, or how long its video has run
 * and how it is being taken; the viewfinder, with the thirds ruled over it, which shows what the player sees; under it
 * what it can take, the shutter, and the last picture taken, which opens the gallery. Touching the viewfinder gives
 * the mouse to the view, to aim with ({@link CameraAim}).
 */
@PaletteHolder
final class CameraAppView implements IMobileAppView {

    private static final int ASK_EVERY = 100;
    private static final float HEAD = 14.0F;
    private static final float FOOT = 40.0F;
    /* Where a camera that takes more than pictures has the names of what it takes, and how tall its foot is then. */
    private static final float MODES = 14.0F;
    private static final int SECONDS_A_MINUTE = 60;
    private static final int MILLIS_A_SECOND = 1_000;
    /** Its colours: the camera's yellow, the thirds, the shutter, a video's red and the pill its time is on. */
    private static final Palette<Colours> COLOURS = Palettes.declare(JsComputers.MODID, "mobile/camera",
            new Colours(0xFFFFCC00, 0xFFFFFFFF, 0xFF000000, 0x3CFFFFFF, 0xFF3A3A3C, 0xFFFF3B30));

    @Override
    public int askEvery() {
        return ASK_EVERY;
    }

    /* The last picture's small copy, and the room for a video, come with the gallery. */
    @Override
    @Nullable
    public PortableActionPayload ask(final UUID device, final MobileAppState state) {
        return PortableActionPayload.of(device, Action.GALLERY);
    }

    @Override
    public void paint(final AppPage page) {
        final Colours k = COLOURS.get();
        final MobileCanvas c = page.c();
        final PortableModel model = page.frame().model();
        final float w = c.width();
        final float top = page.top();
        final float bottom = page.bottom();
        final List<Mode> modes = CameraState.modes(model);
        final float foot = FOOT + (modes.size() > 1 ? MODES - 6 : 0);
        head(page, k, model, top);
        final float viewTop = top + HEAD;
        final float viewH = bottom - foot - viewTop;
        viewfinder(c, viewTop, viewH);
        for (int n = 1; n < 3; n++) {
            c.rect(w * n / 3.0F, viewTop, 0.5F, viewH, k.thirds());
            c.rect(0, viewTop + viewH * n / 3.0F, w, 0.5F, k.thirds());
        }
        final float blinked = page.session().camera().blinked();
        if (blinked > 0.0F) {
            c.rect(0, viewTop, w, viewH, Math.round(blinked * 255.0F) << 24 | k.black() & 0xFFFFFF);
        }
        said(page, k, viewTop + viewH);
        if (!CameraAim.aiming()) {
            c.press(0, viewTop, w, viewH, MobileTap.run(() -> CameraAim.aim(page.device(), model)));
        }
        c.rect(0, bottom - foot, w, foot, k.black());
        modes(page, k, modes, bottom - foot + 3);
        shutter(page, k, model, bottom - 17);
        last(page, k, bottom);
    }

    /** The shutter pressed: the picture taken, or the video started, the device aimed, or ended. */
    static void shutter(final MobileSession session, final PortableModel model) {
        final Mode mode = session.camera().mode();
        if (mode == Mode.PHOTO) {
            CameraShots.take(session.device(), model, session.apps());
            session.camera().blink();
            return;
        }
        if (CameraVideos.of(session.device()) != null) {
            CameraVideos.stop();
            return;
        }
        session.apps().cameraNote(CameraVideos.film(session, model, mode == Mode.SLOW));
        if (!CameraAim.aiming() && CameraVideos.of(session.device()) != null) {
            CameraAim.aim(session.device(), model);
        }
    }

    /** How long a video has run, as a camera counts it: {@code 00:12}. */
    static String clock(final int millis) {
        final int seconds = millis / MILLIS_A_SECOND;
        return String.format(Locale.ROOT, "%02d:%02d", seconds / SECONDS_A_MINUTE, seconds % SECONDS_A_MINUTE);
    }

    private static void head(final AppPage page, final Colours k, final PortableModel model, final float top) {
        final MobileCanvas c = page.c();
        final float w = c.width();
        final Mode mode = page.session().camera().mode();
        c.rect(0, top, w, HEAD, k.black());
        if (mode == Mode.PHOTO) {
            c.text(MobileTexts.say(AppTexts.RESOLUTION.with(model.cameraWidth(), model.cameraHeight())), w / 2,
                    top + 4, k.yellow(), MobileCanvas.SMALL, Align.CENTRE, false);
            return;
        }
        final CameraVideos.Filming filming = CameraVideos.of(page.device());
        final CameraVideos.Pair how = filming == null ? CameraVideos.wouldBe(model, mode) : filming.how();
        c.text(MobileTexts.say(CameraTexts.HOW.with(how.rows(), how.rate())), w - 6, top + 4, k.white(),
                MobileCanvas.SMALL, Align.RIGHT, false);
        final String time = clock(filming == null ? 0 : filming.millis());
        final float wide = c.width(time, MobileCanvas.SMALL) + 6;
        // From the left, not the middle: on a narrow glass the middle is where the video's size begins.
        if (filming != null) {
            c.rounded(4, top + 2.5F, wide, 9, 1, k.red(), null);
        }
        c.text(time, 7, top + 4, k.white(), MobileCanvas.SMALL);
    }

    /* What the last picture or video came to, over the foot of the viewfinder. */
    private static void said(final AppPage page, final Colours k, final float foot) {
        final MobileCanvas c = page.c();
        final int bringing = CameraVideos.bringing(page.device());
        final String note = bringing >= 0 ? MobileTexts.say(CameraTexts.PROCESSING.with(bringing))
                : MobileTexts.say(page.state().cameraNote());
        if (!note.isEmpty()) {
            c.text(c.fit(note, c.width() - 8, MobileCanvas.SMALL), c.width() / 2, foot - 10, k.white(),
                    MobileCanvas.SMALL, Align.CENTRE, false);
        }
    }

    /* What it can take, the one it is set to in yellow: touched to set it to another, but not while it films. */
    private static void modes(final AppPage page, final Colours k, final List<Mode> modes, final float y) {
        final MobileCanvas c = page.c();
        final Mode on = page.session().camera().mode();
        final float cell = c.width() / 3.0F;
        final boolean filming = CameraVideos.of(page.device()) != null;
        for (int n = 0; n < modes.size(); n++) {
            final Mode mode = modes.get(n);
            // The one between the others is under the shutter's own middle, the last to its right.
            final float x = c.width() / 2 + (modes.size() == 1 ? 0 : (n - (modes.size() - 2)) * cell);
            c.text(MobileTexts.say(switch (mode) {
                case SLOW -> CameraTexts.SLOW;
                case VIDEO -> CameraTexts.VIDEO;
                case PHOTO -> AppTexts.PHOTO;
            }), x, y, mode == on ? k.yellow() : k.white(), MobileCanvas.SMALL, Align.CENTRE, false);
            if (!filming && modes.size() > 1) {
                c.press(x - cell / 2, y - 3, cell, 12, MobileTap.run(() -> {
                    page.session().camera().mode(mode);
                    // What the last picture came to is not said of the video about to be taken.
                    page.state().cameraNote(Text.EMPTY);
                }));
            }
        }
    }

    /* The shutter: white for a picture, a red disc for a video, which is a red square while it runs. */
    private static void shutter(final AppPage page, final Colours k, final PortableModel model, final float y) {
        final MobileCanvas c = page.c();
        final float x = c.width() / 2;
        if (page.session().camera().mode() == Mode.PHOTO) {
            c.disc(x, y, 11, k.white());
            c.ring(x, y, 9, 1, k.black());
        } else {
            c.ring(x, y, 11, 1.5F, k.white());
            if (CameraVideos.of(page.device()) == null) {
                c.disc(x, y, 8.5F, k.red());
            } else {
                c.rounded(x - 5, y - 5, 10, 10, 1.5F, k.red(), null);
            }
        }
        c.press(x - 11, y - 11, 22, 22, MobileTap.run(() -> shutter(page.session(), model)));
    }

    /* The world as the camera sees it, the middle of the frame cut to the viewfinder's shape. */
    private static void viewfinder(final MobileCanvas c, final float top, final float h) {
        CameraShots.viewing();
        final int texW = CameraShots.width();
        final int texH = CameraShots.height();
        if (texW <= 0 || texH <= 0 || h <= 0) {
            return;
        }
        final float w = c.width();
        // The part of the frame of the viewfinder's own shape, about its middle.
        final int cutH = (int) Math.min(texH, texW * h / w);
        final int cutW = (int) (cutH * w / h);
        final int u = (texW - cutW) / 2;
        final int v = (texH - cutH) / 2;
        // A frame is stored from its foot up: read from the top of the cut downwards.
        c.picture(CameraShots.VIEWFINDER, texW, texH, u, texH - v, cutW, -cutH, 0, top, w, h);
    }

    /* The last picture taken, at the foot's left, opening the gallery. */
    private static void last(final AppPage page, final Colours k, final float bottom) {
        final MobileCanvas c = page.c();
        c.rounded(8, bottom - 25, 16, 16, 3, k.frame(), null);
        final PortableGalleryPayload gallery = PortableApps.gallery(page.device());
        if (gallery != null && !gallery.pictures().isEmpty()) {
            final PortableGalleryPayload.Picture picture = gallery.pictures().getLast();
            final ResourceLocation texture = GalleryTextures.of(page.device(), picture.number());
            if (texture != null) {
                c.picture(texture, GalleryTextures.WIDTH, GalleryTextures.HEIGHT, GalleryTextures.SQUARE_U, 0,
                        GalleryTextures.HEIGHT, GalleryTextures.HEIGHT, 9, bottom - 24, 14, 14);
            }
        }
        if (page.frame().installed().contains(MobileApp.GALLERY) && CameraVideos.of(page.device()) == null) {
            c.press(8, bottom - 25, 16, 16, MobileTap.open(MobileApp.GALLERY));
        }
    }

    /** The camera's colours, as the palette above names them. */
    private record Colours(int yellow, int white, int black, int thirds, int frame, int red) {
    }
}
