/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.block.DataLinkNames;
import dev.jstech.computers.client.portable.IAppKit.Tone;
import dev.jstech.computers.client.portable.MobileCanvas.Align;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload.Action;
import dev.jstech.computers.operation.payload.portable.PortableGalleryPayload;
import dev.jstech.computers.portable.MobileApp;
import dev.jstech.computers.portable.PortablePicture;
import dev.jstech.core.jstechseries.network.DataLink;
import java.util.List;
import java.util.UUID;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * The gallery (computers/docs/design/wireless.md): the pictures
 * and the videos taken, three to a row, a video with how long it is and a liked one with its heart; the one chosen
 * framed and ticked, its file's name, its size and the day it was taken, and the personal computers of the network it
 * is sent to as a file, each with how it is on the network. The chosen one, touched again, opens out of the album
 * ({@link GalleryViewer}).
 */
final class GalleryAppView implements IMobileAppView {

    private static final int ASK_EVERY = 100;
    private static final int COLUMNS = 3;
    private static final int MOST_LISTED = 3;
    private static final float ROW = 15.0F;
    private static final float TOAST_LINE = 9.0F;
    private static final String[] TICK = {"....X", "...X.", "X.X..", ".X..."};
    private static final String[] HEART = {"XX.XX", "XXXXX", ".XXX.", "..X.."};

    @Override
    public int askEvery() {
        return ASK_EVERY;
    }

    @Override
    @Nullable
    public PortableActionPayload ask(final UUID device, final MobileAppState state) {
        return PortableActionPayload.of(device, Action.GALLERY);
    }

    @Override
    public void paint(final AppPage page) {
        final PortableGalleryPayload view = PortableApps.gallery(page.device());
        final List<PortableGalleryPayload.Picture> pictures = view == null ? List.of() : view.pictures();
        final PortableGalleryPayload.Picture open = numbered(pictures, page.session().gallery().open());
        if (open == null) {
            album(page, view, pictures);
        } else if (page.session().gallery().full()) {
            GalleryViewer.full(page.c(), page.session(), open);
        } else {
            GalleryViewer.paint(page, open);
        }
    }

    /** The picture or the video open in the gallery of {@code session}, or null with its album shown. */
    @Nullable
    static PortableGalleryPayload.Picture open(final MobileSession session) {
        final PortableGalleryPayload view = PortableApps.gallery(session.device());
        return view == null ? null : numbered(view.pictures(), session.gallery().open());
    }

    /** The computers {@code picture} can be sent to, over the foot of the page; one touched, {@code done}. */
    static void sheet(final AppPage page, final PortableGalleryPayload.Picture picture, final Runnable done) {
        final PortableGalleryPayload view = PortableApps.gallery(page.device());
        if (view == null) {
            return;
        }
        final MobileCanvas c = page.c();
        final float top = page.bottom() - 18 - listed(view) * ROW;
        c.press(0, 0, c.width(), top, MobileTap.run(done));
        send(page, view, picture, top, done);
    }

    /**
     * What the last picture sent out of the viewer came to, over it: where it went, or why it did not, as the album
     * says it.
     */
    static void cameTo(final AppPage page) {
        final PortableGalleryPayload view = PortableApps.gallery(page.device());
        if (view == null) {
            return;
        }
        if (!view.sentTo().isEmpty()) {
            sentToast(page, view.sentTo());
        } else if (!view.note().isEmpty()) {
            final MobileCanvas c = page.c();
            final List<String> lines = c.wrap(MobileTexts.say(view.note()), c.width() - 24, MobileCanvas.SMALL);
            final float h = lines.size() * TOAST_LINE + 8;
            final float y = (page.top() + page.bottom() - h) / 2;
            c.rect(6, y, c.width() - 12, h, page.kit().ink(Tone.TEXT));
            for (int n = 0; n < lines.size(); n++) {
                c.text(lines.get(n), c.width() / 2, y + 4 + n * TOAST_LINE, page.kit().ink(Tone.SURFACE),
                        MobileCanvas.SMALL, Align.CENTRE, false);
            }
        }
    }

    private static void album(final AppPage page, @Nullable final PortableGalleryPayload view,
                              final List<PortableGalleryPayload.Picture> pictures) {
        final MobileCanvas c = page.c();
        final IAppKit kit = page.kit();
        final float top = kit.bar(c, MobileApp.GALLERY, page.top(), MobileParts.name(MobileApp.GALLERY),
                count(pictures.size()), false);
        if (view == null || pictures.isEmpty()) {
            kit.note(c, top + 20, MobileTexts.say(AppTexts.NO_PICTURES), Tone.DIM);
            note(page, view, top + 32);
            return;
        }
        final PortableGalleryPayload.Picture picked = numbered(pictures, page.state().picture());
        final PortableGalleryPayload.Picture chosen = picked == null ? pictures.getLast() : picked;
        final float w = c.width();
        final float cell = (w - 4) / COLUMNS;
        final float sendTop = page.bottom() - 18 - listed(view) * ROW;
        final int rows = Math.max(1, (int) ((sendTop - top - 26) / (cell + 1)));
        final int firstRow = page.firstRow((pictures.size() - 1) / COLUMNS + 1, rows);
        for (int n = firstRow * COLUMNS; n < pictures.size() && n < (firstRow + rows) * COLUMNS; n++) {
            final PortableGalleryPayload.Picture picture = pictures.get(n);
            final float x = 1 + (n % COLUMNS) * (cell + 1);
            final float y = top + 1 + (n / COLUMNS - firstRow) * (cell + 1);
            cell(page, picture, x, y, cell);
            final boolean its = picture.number() == chosen.number();
            if (its) {
                chosen(c, kit, x, y, cell);
            }
            c.press(x, y, cell, cell, its ? open(page, picture)
                    : MobileTap.run(() -> page.state().picture(picture.number())));
        }
        about(page, chosen, top + 2 + rows * (cell + 1));
        send(page, view, chosen, sendTop, () -> {
        });
        note(page, view, page.bottom() - 8);
        if (!view.sentTo().isEmpty()) {
            sentToast(page, view.sentTo());
        }
        if (page.session().gallery().deleting()) {
            GalleryViewer.askToDelete(page, chosen, () -> page.state().picture(-1));
        }
    }

    /* A picture of the album: its small copy, a video's length over its foot, a liked one's heart over its head. */
    private static void cell(final AppPage page, final PortableGalleryPayload.Picture picture, final float x,
                             final float y, final float cell) {
        final MobileCanvas c = page.c();
        final MobileParts.Colours k = MobileParts.colours();
        final ResourceLocation texture = GalleryTextures.of(page.device(), picture.number());
        if (texture != null) {
            c.picture(texture, GalleryTextures.WIDTH, GalleryTextures.HEIGHT, GalleryTextures.SQUARE_U, 0,
                    GalleryTextures.HEIGHT, GalleryTextures.HEIGHT, x, y, cell, cell);
        } else {
            c.rect(x, y, cell, cell, page.kit().ink(Tone.SURFACE));
        }
        if (picture.take().video()) {
            c.rect(x, y + cell - 9, cell, 9, k.shade());
            c.glyph(MobileGlyphs.PLAY, x + 3, y + cell - 7, k.white(), 1);
            c.text(GalleryViewer.time(picture.take().millis()), x + cell - 2, y + cell - 7.5F, k.white(),
                    MobileCanvas.SMALL, Align.RIGHT, false);
        }
        if (picture.liked()) {
            c.glyph(HEART, x + 3, y + 3, k.white(), 1);
        }
    }

    private static void chosen(final MobileCanvas c, final IAppKit kit, final float x, final float y,
                               final float cell) {
        final int good = kit.ink(Tone.GOOD);
        c.rect(x, y, cell, 2, good);
        c.rect(x, y + cell - 2, cell, 2, good);
        c.rect(x, y, 2, cell, good);
        c.rect(x + cell - 2, y, 2, cell, good);
        c.disc(x + cell - 7, y + 7, 4.5F, good);
        c.glyph(TICK, x + cell - 9.5F, y + 5, kit.ink(Tone.SURFACE), 1);
    }

    /* The chosen one's file, what it is, and what opens it and what deletes it. */
    private static void about(final AppPage page, final PortableGalleryPayload.Picture chosen, final float y) {
        final MobileCanvas c = page.c();
        final IAppKit kit = page.kit();
        final float w = c.width();
        final PortablePicture.Take take = chosen.take();
        final String delete = MobileTexts.say(AppTexts.DELETE);
        final String open = MobileTexts.say(GalleryTexts.OPEN);
        final float deleteW = c.width(delete, MobileCanvas.SMALL) + 4;
        final float openW = c.width(open, MobileCanvas.SMALL) + 6;
        final float room = w - deleteW - openW - 12;
        c.text(c.fit(chosen.fileName(), room, MobileCanvas.SMALL), 5, y, kit.ink(Tone.TEXT), MobileCanvas.SMALL);
        final String what = MobileTexts.say(take.video() ? GalleryTexts.FILMED_ON.with(CameraVideos.rowsName(
                Math.min(take.width(), take.height())), GalleryViewer.time(take.millis()), take.day())
                : AppTexts.TAKEN_ON.with(take.width(), take.height(), take.day()));
        c.text(c.fit(what, room, MobileCanvas.SMALL), 5, y + 9, kit.ink(Tone.DIM), MobileCanvas.SMALL);
        c.text(delete, w - 5, y + 4, kit.ink(Tone.BAD), MobileCanvas.SMALL, Align.RIGHT, false);
        c.press(w - deleteW - 5, y, deleteW + 5, 14, MobileTap.run(() -> {
            // Picked now, so a newer picture that comes while it asks is never the one deleted.
            page.state().picture(chosen.number());
            page.session().gallery().deleting(true);
        }));
        c.text(open, w - deleteW - 8, y + 4, kit.ink(Tone.ACCENT), MobileCanvas.SMALL, Align.RIGHT, false);
        c.press(w - deleteW - openW - 8, y, openW + 2, 14, open(page, chosen));
    }

    private static MobileTap open(final AppPage page, final PortableGalleryPayload.Picture picture) {
        return MobileTap.run(() -> page.session().gallery().show(picture));
    }

    /*
     * A picture just went: a tick and where it went, over the middle of the gallery, as a phone says it. Gone with the
     * gallery's next look, a few seconds on.
     */
    private static void sentToast(final AppPage page, final String to) {
        final MobileCanvas c = page.c();
        final IAppKit kit = page.kit();
        final float w = c.width();
        final String said = MobileTexts.say(AppTexts.SENT_TO);
        final String where = c.fit(to, w - 24, MobileCanvas.SMALL);
        final float boxW = Math.max(c.width(said, MobileCanvas.SMALL), c.width(where, MobileCanvas.SMALL)) + 16;
        final float boxH = 32;
        final float x = (w - boxW) / 2;
        final float y = (page.top() + page.bottom()) / 2 - boxH / 2;
        c.rect(x, y, boxW, boxH, kit.ink(Tone.TEXT));
        c.glyph(TICK, w / 2 - 2.5F, y + 4, kit.ink(Tone.SURFACE), 1);
        c.text(said, w / 2, y + 12, kit.ink(Tone.SURFACE), MobileCanvas.SMALL, Align.CENTRE, false);
        c.text(where, w / 2, y + 21, kit.ink(Tone.SURFACE), MobileCanvas.SMALL, Align.CENTRE, false);
    }

    /* The computers the picture goes to, each touched to send it, which ends with {@code done}. */
    private static void send(final AppPage page, final PortableGalleryPayload view,
                             final PortableGalleryPayload.Picture picture, final float top, final Runnable done) {
        final MobileCanvas c = page.c();
        final IAppKit kit = page.kit();
        c.rect(0, top - 2, c.width(), page.bottom() - top + 2, kit.ink(Tone.SURFACE));
        float y = kit.section(c, top, MobileTexts.say(AppTexts.SEND_TO_A_COMPUTER));
        if (view.targets().isEmpty()) {
            kit.note(c, y + 2, MobileTexts.say(AppTexts.NO_COMPUTERS), Tone.DIM);
        }
        for (final PortableGalleryPayload.Target target : view.targets()) {
            if (y + kit.rowPitch() > page.bottom() - 8) {
                break;
            }
            y = kit.row(c, y, null, target.name(), linkName(target.link()), Tone.DIM, MobileTap.run(() -> {
                page.send(PortableActionPayload.numbered(page.device(), Action.SEND_PICTURE, target.node(),
                        picture.number()));
                done.run();
            }), false);
        }
    }

    /* What the last picture kept or sent came to, at the page's foot. */
    private static void note(final AppPage page, @Nullable final PortableGalleryPayload view, final float y) {
        final int bringing = CameraVideos.bringing(page.device());
        if (bringing >= 0) {
            page.kit().note(page.c(), y, MobileTexts.say(CameraTexts.PROCESSING.with(bringing)), Tone.ACCENT);
        } else if (view != null && !view.note().isEmpty()) {
            page.kit().note(page.c(), y, MobileTexts.say(view.note()), Tone.ACCENT);
        }
    }

    @Nullable
    private static PortableGalleryPayload.Picture numbered(final List<PortableGalleryPayload.Picture> pictures,
                                                           final int number) {
        for (final PortableGalleryPayload.Picture picture : pictures) {
            if (picture.number() == number) {
                return picture;
            }
        }
        return null;
    }

    /* How many computers there is room to list. */
    private static int listed(final PortableGalleryPayload view) {
        return Math.min(MOST_LISTED, Math.max(1, view.targets().size()));
    }

    /* How a computer is on the network: by Wi-Fi, or by its cable's name. */
    private static String linkName(final String link) {
        if (PortableGalleryPayload.Target.WIFI.equals(link)) {
            return MobileTexts.say(MobileTexts.WIFI);
        }
        final DataLink cable = link.isEmpty() ? null : DataLink.byName(link);
        return cable == null ? "" : MobileTexts.say(DataLinkNames.of(cable).text());
    }

    private static String count(final int pictures) {
        return pictures == 1 ? MobileTexts.say(AppTexts.ONE_PICTURE)
                : MobileTexts.say(AppTexts.PICTURES.with(pictures));
    }
}
