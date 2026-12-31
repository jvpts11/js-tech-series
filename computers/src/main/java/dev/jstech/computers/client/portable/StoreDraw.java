/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.client.portable.MobileCanvas.Align;
import dev.jstech.computers.client.portable.StorePreviews.IPicture;
import dev.jstech.computers.client.portable.StoreShelf.Item;
import dev.jstech.computers.client.portable.StoreState.Tab;
import dev.jstech.core.client.motion.MotionClock;
import java.util.List;
import java.util.UUID;
import org.jetbrains.annotations.Nullable;

/** What every portable's store is drawn with, whichever system's it is: its rows, its paragraphs and its pictures. */
final class StoreDraw {

    /** The smallest print of a store, under the kit's small. */
    static final float TINY = 1.0F;
    /** How far apart the lines of each size stand. */
    static final float TINY_STEP = 6.0F;
    static final float SMALL_STEP = 7.6F;
    /** The marks along the foot of the Quince Store. */
    static final String[] STAR = {"..X..", "XXXXX", ".XXX.", ".X.X."};
    static final String[] PAD = {".X.X.", "XXXXX", "XX.XX", "XXXXX", ".X.X."};
    static final String[] TILES = {"XX.XX", "XX.XX", ".....", "XX.XX", "XX.XX"};
    static final String[] DOWN = {"..X..", "..X..", "XXXXX", ".XXX.", "..X.."};
    /** Droidix's arrow back, long since 2014. */
    static final String[] ARROW = {"...X....", "..X.....", ".XXXXXXX", "..X.....", "...X...."};

    private StoreDraw() {
    }

    /** Writes {@code words} over as many lines as they take, {@code most} at most; returns where they end. */
    static float para(final MobileCanvas c, final String words, final float x, final float y, final float room,
                      final int argb, final float size, final float step, final int most) {
        float at = y;
        final List<String> lines = c.wrap(words, room, size);
        for (int n = 0; n < lines.size() && n < most; n++) {
            c.text(lines.get(n), x, at, argb, size);
            at += step;
        }
        return at;
    }

    /**
     * The pictures of {@code item} in a row from {@code (x, y)}, {@code w} by {@code h} each and framed in
     * {@code edge}, as many as reach the edge of the glass, which the last goes past; nothing for one with none.
     */
    static void pictures(final MobileCanvas c, final Item item, final float x, final float y, final float w,
                         final float h, final float apart, final int edge) {
        final List<IPicture> pictures = item.app() == null ? List.of() : StorePreviews.of(item.app());
        float at = x;
        for (int n = 0; !pictures.isEmpty() && n <= pictures.size() && at < c.width(); n++) {
            // The first again after the last, so the row is seen to go on.
            picture(c, pictures.get(n % pictures.size()), at, y, w, h, edge);
            at += w + apart;
            if (pictures.size() == 1) {
                return;
            }
        }
    }

    /** One picture at {@code (x, y)}, {@code w} by {@code h}, framed in {@code edge}. */
    static void picture(final MobileCanvas c, final IPicture picture, final float x, final float y, final float w,
                        final float h, final int edge) {
        if (h < 12) {
            return;
        }
        c.rect(x, y, w, h, edge);
        c.clipped(x + 0.5F, y + 0.5F, w - 1, h - 1, () -> c.moved(x + 0.5F, y + 0.5F, () ->
                picture.draw(c, w - 1, h - 1)));
    }

    /** The ring an app is given up by while it comes: how much has come round it, a square in its middle. */
    static void ring(final MobileCanvas c, final float cx, final float cy, final float share, final int track,
                     final int argb) {
        c.ring(cx, cy, 7, 1, track);
        c.arc(cx, cy, 7, 1.5F, share, argb);
        c.rect(cx - 2, cy - 2, 4, 4, argb);
    }

    /** Three facts across {@code w} from {@code x}: each its word over what it is, a line between them. */
    static void facts(final MobileCanvas c, final float x, final float y, final float w, final String[][] facts,
                      final int ink, final int soft, final int line) {
        final float each = w / facts.length;
        for (int n = 0; n < facts.length; n++) {
            final float cx = x + each * (n + 0.5F);
            c.text(facts[n][0], cx, y, ink, MobileCanvas.SMALL, Align.CENTRE, false, each - 3);
            c.text(facts[n][1], cx, y + 9, soft, TINY, Align.CENTRE, false, each - 3);
            if (n > 0) {
                c.rect(x + each * n, y + 1, 0.5F, 11, line);
            }
        }
    }

    /** Goes to {@code tab} of the store {@code f} shows. */
    @Nullable
    static MobileTap to(final MobileFrame f, final Tab tab) {
        return changes(f, session -> session.store().tab(tab));
    }

    /** Opens the page of {@code item}. */
    @Nullable
    static MobileTap page(final MobileFrame f, final Item item) {
        return changes(f, session -> session.store().open(item.id()));
    }

    /** Does {@code change} to the store {@code f} shows, from the top of what is shown then; null on another's. */
    @Nullable
    static MobileTap changes(final MobileFrame f, final IChange change) {
        final MobileSession session = f.session();
        return session == null ? null : MobileTap.run(() -> {
            change.to(session);
            session.scrolling().top();
            StoreShelf.ask(session.device());
        });
    }

    /** Where the store {@code f} shows stands; on another player's device, at its first page. */
    static StoreState at(final MobileFrame f) {
        return f.session() == null ? new StoreState() : f.session().store();
    }

    /** The app whose page is open in the store {@code f} shows, or null with a list shown. */
    @Nullable
    static Item open(final MobileFrame f) {
        final String open = at(f).open();
        return open.isEmpty() ? null : StoreShelf.find(f, open);
    }

    /** Marks {@code (x, y)}, {@code w} by {@code h}, as what {@code tap} does; nothing when it does nothing now. */
    static void press(final MobileCanvas c, final float x, final float y, final float w, final float h,
                      @Nullable final MobileTap tap) {
        if (tap != null) {
            c.press(x, y, w, h, tap);
        }
    }

    /**
     * Draws the page {@code drawing} draws from {@code top} to {@code foot}, as far down as it has been scrolled; it
     * says where it ends, which is as far as it goes.
     */
    static void scrolled(final MobileCanvas c, final MobileFrame f, final float top, final float foot,
                         final IPage drawing) {
        final float[] end = {foot};
        final MobileSession session = f.session();
        final float down = session == null ? 0.0F
                : Math.max(0.0F, session.scrolling().at(MotionClock.now()));
        c.clipped(0, top, c.width(), foot - top, () -> c.moved(0, -down, () -> end[0] = drawing.draw(top)));
        if (session != null) {
            session.scrolling().limit(Math.max(0.0F, end[0] - foot), false);
        }
    }

    /** The first of {@code all} rows shown with room for {@code rows}; the list is held to its last. */
    static int firstRow(final MobileFrame f, final int all, final int rows) {
        final int most = Math.max(0, all - rows);
        if (f.session() != null) {
            f.session().scrolling().limit((float) (most * MobileScroll.NOTCH), false);
        }
        return Math.min(f.scroll(), most);
    }

    /** The device {@code f} shows, or null for another player's. */
    @Nullable
    static UUID device(final MobileFrame f) {
        return f.session() == null ? null : f.session().device();
    }

    /** Something done to a device's store. */
    @FunctionalInterface
    interface IChange {

        void to(MobileSession session);
    }

    /** A page drawn from {@code top}, which says where it ends. */
    @FunctionalInterface
    interface IPage {

        float draw(float top);
    }
}
