/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.block.DataLinkNames;
import dev.jstech.computers.database.IndexWeight;
import dev.jstech.computers.operation.payload.NetworkManagerPayload;
import dev.jstech.computers.operation.payload.NetworkManagerPayload.IndexFrame;
import dev.jstech.computers.operation.payload.NetworkNodeInfo;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.jstechseries.network.DataLink;
import dev.jstech.core.text.GameText;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.jetbrains.annotations.Nullable;

/**
 * The Map's view of the index: what the network knows of its items as one shelf from the first letter to the last, cut
 * where one frame's part ends and the next begins, each part with the frame that holds it, how full its memory is and
 * how long a lookup waits on it; under them the last things asked for and what is slow, if anything is.
 */
final class NetMapIndex {

    private final NetManagerModel model;
    private final NetMapPage map;

    private static final int CARD_H = 58;
    private static final int SHELF_H = 34;
    private static final int PAD = 14;
    private static final int MS_PER_TICK = 50;
    private static final int LETTERS = 26;
    private static final int LOOKUP_H = 15;
    private static final int MOST_ON_SHELF = 14;

    NetMapIndex(final NetManagerModel model, final NetMapPage map) {
        this.model = model;
        this.map = map;
    }

    /** The line beside the views: how many kinds, in how many parts. */
    String said() {
        final List<IndexFrame> frames = this.frames();
        final long rows = frames.stream().mapToLong(IndexFrame::rows).sum();
        return frames.size() < 2 ? "" : PagePen.say(NetManagerTexts.KINDS_IN_PARTS.with(NetOverviewPage.number(rows),
                frames.size()));
    }

    void render(final PagePen pen, final int x, final int y, final int w, final int h) {
        final List<IndexFrame> frames = this.frames();
        if (frames.size() < 2) {
            pen.wrap(PagePen.say(NetworkManagerTexts.INDEX_ALONE), x + PAD, y + 10, w - 2 * PAD, pen.dim());
            return;
        }
        pen.small(pen.cut(PagePen.say(NetManagerTexts.INDEX_ABOUT), w - 2 * PAD), x + 10, y + 6, pen.dim());
        final int shown = Math.min(frames.size(), Math.max(1, (w - 2 * PAD) / 96));
        final int each = (w - 2 * PAD - (shown - 1) * 8) / shown;
        final int cardsY = y + 20;
        final int shelfY = y + 104;
        final int shelfW = w - 2 * PAD;
        for (int i = 0; i < frames.size(); i++) {
            final IndexFrame frame = frames.get(i);
            final int colour = colour(i);
            final int from = x + PAD + shelfW * Math.max(0, frame.first()) / LETTERS;
            final int to = x + PAD + shelfW * Math.min(LETTERS, frame.last() + 1) / LETTERS;
            final int wide = Math.max(4, to - from - 2);
            pen.fill(from, shelfY - 6, wide, 6, colour);
            pen.fill(from, shelfY, wide, SHELF_H, PagePen.mix(colour, pen.page(), 0.84));
            pen.outline(from, shelfY, wide, SHELF_H, PagePen.mix(colour, pen.page(), 0.4));
            pen.small(pen.cut(PagePen.say(NetManagerTexts.LETTERS.with(letter(frame.first()), letter(frame.last()))),
                    wide), from + 2, shelfY + SHELF_H + 3, colour);
            if (i >= shown) {
                continue;
            }
            final int cardX = x + PAD + i * (each + 8);
            final int[][] run = {{cardX + each / 2, cardsY + CARD_H}, {cardX + each / 2, shelfY - 14},
                {from + wide / 2, shelfY - 14}, {from + wide / 2, shelfY - 6}};
            final NetMapPage.Cable hold = new NetMapPage.Cable(colour, 2, false);
            NetMapPage.run(pen, run, hold);
            NetMapPage.flow(pen, run, hold, 2);
            this.card(pen, cardX, cardsY, each, frame, colour);
        }
        this.shelf(pen, x + PAD, shelfY, shelfW);
        final int footY = shelfY + SHELF_H + 18;
        final int footH = y + h - 8 - footY;
        if (footH > 36) {
            final int left = shelfW * 60 / 100;
            this.lookups(pen, x + PAD, footY, left, footH, frames);
            this.slow(pen, x + PAD + left + 8, footY, shelfW - left - 8, footH, frames);
        }
    }

    private void card(final PagePen pen, final int x, final int y, final int w, final IndexFrame frame,
                      final int colour) {
        final NetManagerModel.Machine machine = this.model.machine(frame.node());
        final boolean slow = frame.hopTicks() >= IndexWeight.SLOW_HOP;
        pen.card(x, y, w, CARD_H);
        pen.fill(x, y, w, 2, colour);
        MachinePictures.draw(pen.graphics(), x + 5, y + 7, machine == null ? NetworkNodeInfo.KIND_MAINFRAME
                : machine.node().kind(), machine == null ? this.model.era() : machine.era(), pen.skin());
        pen.strong(pen.cut(nameOf(frame, machine), (w - 60) * 85 / 100), x + 25, y + 7, pen.ink());
        pen.small(PagePen.say(NetManagerTexts.KINDS.with(NetOverviewPage.number(frame.rows()))), x + 25, y + 16,
                pen.dim());
        pen.smallTo(PagePen.say(NetManagerTexts.PERCENT.with(frame.share() / 10)), x + w - 6, y + 7, colour);
        final String lookups = PagePen.say(NetManagerTexts.LOOKUPS);
        if (pen.smallW(lookups) < w - 90) {
            pen.smallTo(lookups, x + w - 6, y + 16, pen.dim());
        }
        pen.strong(PagePen.say(NetManagerTexts.MILLISECONDS.with(frame.hopTicks() * MS_PER_TICK)), x + 6, y + 28,
                slow ? NetManagerPalette.get().warn() : pen.ink());
        pen.smallTo(pen.cut(frame.hopTicks() <= 0 ? PagePen.say(NetManagerTexts.OWN_MEMORY) : linkOf(frame), w - 50),
                x + w - 6, y + 28, pen.dim());
        pen.load(x + 6, y + 39, w - 12, frame.capacity() <= 0L ? 0
                : (int) Math.min(100L, frame.used() * 100L / frame.capacity()));
        pen.small(pen.cut(PagePen.say(NetManagerTexts.USED_OF.with(NetManagerModel.bytes(frame.used()),
                NetManagerModel.bytes(frame.capacity()))), w - 12), x + 6, y + 46, pen.dim());
        pen.spot("index." + frame.node(), x, y, w, CARD_H, () -> this.map.press(frame.node()));
    }

    /* What was asked for lately, each thing standing on the shelf where its first letter does. */
    private void shelf(final PagePen pen, final int x, final int y, final int w) {
        final Set<StorageKey> keys = new LinkedHashSet<>();
        for (final OperationRecord one : this.model.logged()) {
            if (!one.ofAnotherMod() && keys.size() < MOST_ON_SHELF) {
                keys.add(one.key());
            }
        }
        final boolean[] taken = new boolean[Math.max(1, w / 18)];
        for (final StorageKey key : keys) {
            final int place = Math.min(taken.length - 1, letterOf(key) * taken.length / LETTERS);
            if (!taken[place]) {
                taken[place] = true;
                DesktopItems.data(pen.graphics(), pen.font(), key, x + place * 18 + 1, y + 9, null);
            }
        }
    }

    private void lookups(final PagePen pen, final int x, final int y, final int w, final int h,
                         final List<IndexFrame> frames) {
        pen.card(x, y, w, h);
        pen.strong(PagePen.say(NetManagerTexts.LAST_LOOKUPS), x + 6, y + 5, pen.ink());
        final List<OperationRecord> last = this.model.logged().stream().filter(one -> !one.ofAnotherMod()).toList();
        for (int i = 0; i < Math.min(last.size(), (h - 17) / LOOKUP_H); i++) {
            final OperationRecord one = last.get(i);
            final int at = y + 17 + i * LOOKUP_H;
            final int part = partOf(one.key(), frames);
            final IndexFrame frame = frames.get(part);
            pen.graphics().pose().pushPose();
            pen.graphics().pose().translate(x + 6, at - 2, 0);
            pen.graphics().pose().scale(0.75F, 0.75F, 1.0F);
            DesktopItems.data(pen.graphics(), pen.font(), one.key(), 0, 0, null);
            pen.graphics().pose().popPose();
            pen.small(pen.cut(one.name().getString(), w * 34 / 100), x + 22, at, pen.ink());
            pen.small(pen.cut(NetManagerModel.asker(one), w * 20 / 100), x + w * 45 / 100, at, pen.dim());
            pen.fill(x + w * 66 / 100, at + 1, 5, 5, colour(part));
            pen.small(pen.cut(nameOf(frame, this.model.machine(frame.node())), w * 18 / 100), x + w * 66 / 100 + 8, at,
                    pen.ink());
            pen.smallTo(PagePen.say(NetManagerTexts.MILLISECONDS.with(frame.hopTicks() * MS_PER_TICK)), x + w - 6, at,
                    pen.dim());
        }
    }

    /* The part whose lookups wait longest, why, and the way to it; or that none waits. */
    private void slow(final PagePen pen, final int x, final int y, final int w, final int h,
                      final List<IndexFrame> frames) {
        IndexFrame slowest = null;
        for (final IndexFrame frame : frames) {
            if (frame.hopTicks() >= IndexWeight.SLOW_HOP && (slowest == null
                    || frame.hopTicks() > slowest.hopTicks())) {
                slowest = frame;
            }
        }
        final NetManagerPalette.Colours c = NetManagerPalette.get();
        final int tone = slowest == null ? c.good() : c.warn();
        pen.fill(x, y, w, h, PagePen.mix(tone, pen.page(), 0.88));
        pen.outline(x, y, w, h, PagePen.mix(tone, pen.page(), 0.5));
        if (slowest == null) {
            final int after = pen.wrap(PagePen.say(NetManagerTexts.INDEX_WELL), x + 7, y + 6, w - 14, pen.ink());
            pen.wrap(PagePen.say(NetManagerTexts.INDEX_WELL_ABOUT), x + 7, after + 3, w - 14, pen.dim());
            return;
        }
        final NetManagerModel.Machine machine = this.model.machine(slowest.node());
        pen.strong(pen.cut(PagePen.say(NetManagerTexts.IS_SLOW.with(nameOf(slowest, machine))), w - 14), x + 7, y + 6,
                pen.ink());
        pen.wrap(PagePen.say(NetManagerTexts.WHY_SLOW.with(linkOf(slowest), slowest.hopTicks() * MS_PER_TICK)), x + 7,
                y + 17, w - 14, pen.ink());
        if (machine != null) {
            pen.button("show_slow", x + 7, y + h - 18, w - 14, PagePen.say(NetManagerTexts.SHOW_ON_FLOOR), false,
                    () -> this.map.showOnFloor(machine.id()));
        }
    }

    private List<IndexFrame> frames() {
        final NetworkManagerPayload network = this.model.network();
        return network == null ? List.of() : new ArrayList<>(network.index());
    }

    private String nameOf(final IndexFrame frame, @Nullable final NetManagerModel.Machine machine) {
        return machine != null ? machine.hostname().isEmpty() ? machine.name() : machine.hostname()
                : frame.hopTicks() <= 0 ? PagePen.say(NetManagerTexts.ONE_MAINFRAME) : frame.node();
    }

    private static String linkOf(final IndexFrame frame) {
        final DataLink link = DataLink.byName(frame.link());
        return GameText.resolve(link == null ? NetworkManagerTexts.INDEX_CABLE : DataLinkNames.of(link));
    }

    /* The part a thing's lookup lands on: the one whose letters hold its first. */
    private static int partOf(final StorageKey key, final List<IndexFrame> frames) {
        final int letter = letterOf(key);
        for (int i = 0; i < frames.size(); i++) {
            if (letter >= frames.get(i).first() && letter <= frames.get(i).last()) {
                return i;
            }
        }
        return 0;
    }

    private static int letterOf(final StorageKey key) {
        final String path = key.registryId().getPath();
        return path.isEmpty() ? 0 : Math.max(0, Math.min(LETTERS - 1, path.charAt(0) - 'a'));
    }

    private static String letter(final int index) {
        return String.valueOf((char) ('a' + Math.max(0, Math.min(LETTERS - 1, index)))).toUpperCase(Locale.ROOT);
    }

    private static int colour(final int part) {
        final NetManagerPalette.Colours c = NetManagerPalette.get();
        final int[] colours = {c.orchestration(), c.memory(), c.power(), c.files(), c.graphics(), c.traffic()};
        return colours[part % colours.length];
    }
}
