/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.operation.payload.NetworkNodeInfo;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

/**
 * The Network Manager's places down its left side, in the way each system lists a program's places: a tree on Frames
 * 95 and CDE, Frames XP's blue pane with its folding boxes, the source list of Quince OS X, GNOME's grey sidebar, and
 * the plain list with its mark on the rest. In a narrow window it keeps the pictures alone.
 */
@PaletteHolder
final class NetManagerRail {

    private final Consumer<NetPage> go;

    /** How wide it is, and in a window too narrow for the names. */
    static final int WIDTH = 92;
    static final int NARROW = 22;
    /** The room the page keeps before the rail gives up its names. */
    private static final int PAGE_LEAST = 270;
    private static final int ITEM_H = 14;
    private static final int XP_ITEM_H = 13;
    private static final int TREE_ITEM_H = 12;

    /** What the systems' own ways of listing are drawn in: app/net_manager_rail. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/net_manager_rail",
            new Colours(0xFF7BA2E7, 0xFF6375D6, 0xFFFFFFFF, 0xFFC6D3F7, 0xFFD6DFF7, 0xFF215DC6, 0xFF0A2F8C,
                    0xFF5A94E8, 0xFF2A62C0, 0xFFFFFFFF, 0xFFA0A0A0));

    NetManagerRail(final Consumer<NetPage> go) {
        this.go = go;
    }

    /** The little picture of the network as a whole, for what happened to no one machine of it. */
    static void network(final PagePen pen, final int x, final int y) {
        pen.glyph(NetPage.MAP.glyph(), x, y, pen.accent());
    }

    /** How wide it is in a window whose content is {@code w} wide. */
    static int widthIn(final int w) {
        return w - WIDTH >= PAGE_LEAST ? WIDTH : NARROW;
    }

    void render(final PagePen pen, final int x, final int y, final int w, final int h, final NetPage on,
                final String network, final String era, final String count) {
        if (w <= NARROW) {
            this.pictures(pen, x, y, w, h, on);
            return;
        }
        switch (pen.skin().form()) {
            case LUNA -> this.boxes(pen, x, y, w, h, on);
            case BEVEL, MOTIF, CTWM, OPEN_LOOK, ONE_BIT -> this.tree(pen, x, y, w, h, on, network, era);
            default -> this.list(pen, x, y, w, h, on, network, era, count);
        }
    }

    /* The pictures alone, down a narrow strip. */
    private void pictures(final PagePen pen, final int x, final int y, final int w, final int h, final NetPage on) {
        pen.fill(x, y, w, h, pen.soft());
        pen.fill(x + w - 1, y, 1, h, pen.line());
        int at = y + 5;
        for (final NetPage page : NetPage.values()) {
            if (page == on) {
                pen.fill(x + 2, at - 3, w - 5, ITEM_H, pen.skin().listSelect());
            }
            pen.glyph(page.glyph(), x + 6, at, page == on ? pen.skin().listRowText(true) : pen.accent());
            pen.spot("page." + page.id(), x, at - 3, w, ITEM_H, () -> this.go.accept(page));
            at += ITEM_H + 2;
        }
    }

    /* Frames XP: a pane shaded from light to dark blue, its places in white boxes that name what they are for. */
    private void boxes(final PagePen pen, final int x, final int y, final int w, final int h, final NetPage on) {
        final Colours c = PALETTE.get();
        pen.graphics().fillGradient(x, y, x + w, y + h, c.paneTop(), c.paneFoot());
        int at = y + 6;
        final List<NetPage> first = new ArrayList<>(NetPage.Group.TOP.pages());
        first.addAll(NetPage.Group.NETWORK.pages());
        at = this.box(pen, x + 5, at, w - 10, NetPage.Group.NETWORK, first, on, c);
        at = this.box(pen, x + 5, at, w - 10, NetPage.Group.WORK, NetPage.Group.WORK.pages(), on, c);
        this.box(pen, x + 5, at, w - 10, NetPage.Group.SETUP, NetPage.Group.SETUP.pages(), on, c);
    }

    private int box(final PagePen pen, final int x, final int y, final int w, final NetPage.Group group,
                    final List<NetPage> pages, final NetPage on, final Colours c) {
        final int bodyH = pages.size() * XP_ITEM_H + 5;
        for (int i = 0; i < w; i++) {
            pen.fill(x + i, y, 1, 13, PagePen.mix(c.boxHead(), c.boxHeadFar(), (double) i / w));
        }
        pen.strong(PagePen.say(group.xpTitle()), x + 5, y + 3, c.boxInk());
        pen.fill(x, y + 13, w, bodyH, c.boxBody());
        pen.outline(x, y + 13, w, bodyH, c.boxHead());
        int at = y + 17;
        for (final NetPage page : pages) {
            final int ink = page == on ? c.boxInkOn() : c.boxInk();
            pen.glyph(page.glyph(), x + 5, at, ink);
            final String title = PagePen.say(page.title());
            pen.small(title, x + 18, at + 1, ink);
            if (page == on || pen.over(x, at - 2, w, XP_ITEM_H)) {
                pen.fill(x + 18, at + 9, pen.smallW(title), 1, ink);
            }
            pen.spot("page." + page.id(), x, at - 2, w, XP_ITEM_H, () -> this.go.accept(page));
            at += XP_ITEM_H;
        }
        return y + 13 + bodyH + 7;
    }

    /* Frames 95 and the Unix desktops of its time: a sunken white tree with the network at its root. */
    private void tree(final PagePen pen, final int x, final int y, final int w, final int h, final NetPage on,
                      final String network, final String era) {
        final int left = x + 3;
        pen.fill(x, y, w, h, pen.soft());
        pen.skin().field(pen.graphics(), x + 2, y + 2, w - 4, h - 4, false);
        int at = y + 7;
        MachinePictures.large(pen.graphics(), left + 2, at - 2, NetworkNodeInfo.KIND_MAINFRAME, era, pen.skin(), 0.67F);
        pen.small(pen.cut(network, w - 22), left + 15, at, pen.ink());
        at += TREE_ITEM_H;
        final int branch = left + 7;
        for (final NetPage.Group group : NetPage.Group.values()) {
            if (group.title() != null) {
                pen.fill(branch - 3, at, 7, 7, pen.page());
                pen.outline(branch - 3, at, 7, 7, pen.line());
                pen.fill(branch - 1, at + 3, 3, 1, pen.ink());
                pen.small(PagePen.say(group.title()), left + 15, at, pen.ink());
                at += TREE_ITEM_H;
            }
            for (final NetPage page : group.pages()) {
                final int from = group.title() == null ? left + 8 : left + 16;
                for (int dot = branch; dot < from; dot += 2) {
                    pen.fill(dot, at + 4, 1, 1, PALETTE.get().branch());
                }
                for (int dot = at - 5; dot < at + 4; dot += 2) {
                    pen.fill(branch, dot, 1, 1, PALETTE.get().branch());
                }
                final String title = PagePen.say(page.title());
                if (page == on) {
                    pen.fill(from + 12, at - 1, pen.smallW(title) + 4, 10, pen.skin().listSelect());
                }
                pen.glyph(page.glyph(), from, at, pen.accent());
                pen.small(title, from + 14, at + 1, pen.skin().listRowText(page == on));
                pen.spot("page." + page.id(), x + 2, at - 2, w - 4, TREE_ITEM_H, () -> this.go.accept(page));
                at += TREE_ITEM_H;
            }
        }
    }

    /* The rest: the network at the head, then its places in groups, the one open marked as the system marks a row. */
    private void list(final PagePen pen, final int x, final int y, final int w, final int h, final NetPage on,
                      final String network, final String era, final String count) {
        final Colours c = PALETTE.get();
        final boolean source = pen.skin().quince();
        final boolean kde = pen.skin().form() == OsSkin.Form.KDE2 || pen.skin().form() == OsSkin.Form.OXYGEN
                || pen.skin().iconSet().startsWith("kde");
        pen.fill(x, y, w, h, pen.soft());
        pen.fill(x + w - 1, y, 1, h, pen.line());
        int at = y + 6;
        MachinePictures.draw(pen.graphics(), x + 6, at + 1, NetworkNodeInfo.KIND_MAINFRAME, era, pen.skin());
        pen.small(pen.cut(network, w - 30), x + 26, at + 1, pen.ink());
        pen.small(pen.cut(count, w - 30), x + 26, at + 10, pen.dim());
        at += 24;
        pen.fill(x + 6, at - 1, w - 13, 1, pen.line());
        at += 3;
        for (final NetPage.Group group : NetPage.Group.values()) {
            if (group.title() != null) {
                final String title = PagePen.say(group.title());
                if (source) {
                    pen.strong(title.toUpperCase(Locale.ROOT), x + 9, at + 2, pen.dim());
                } else {
                    pen.small(kde ? title : title.toUpperCase(Locale.ROOT), x + 9, at + 2, pen.dim());
                }
                at += 12;
            }
            for (final NetPage page : group.pages()) {
                final boolean open = page == on;
                int ink = pen.ink();
                if (open && source) {
                    pen.graphics().fillGradient(x, at - 2, x + w, at + 11, c.sourceTop(), c.sourceFoot());
                    ink = c.sourceInk();
                } else if (open) {
                    pen.fill(x + 3, at - 2, w - 7, 13, pen.skin().listSelect());
                    if (kde) {
                        Draw.outline(pen.graphics(), x + 3, at - 2, w - 7, 13, pen.accent());
                    } else if (pen.skin().frames()) {
                        pen.fill(x + 3, at + 1, 2, 7, pen.accent());
                    }
                    ink = pen.skin().listRowText(true);
                } else if (pen.over(x, at - 2, w, ITEM_H)) {
                    pen.fill(x + 3, at - 2, w - 7, 13, pen.skin().listHover());
                }
                pen.glyph(page.glyph(), x + 11, at, open && source ? ink : open || kde ? pen.accent() : pen.dim());
                pen.small(PagePen.say(page.title()), x + 25, at + 1, ink);
                pen.spot("page." + page.id(), x, at - 2, w, ITEM_H, () -> this.go.accept(page));
                at += ITEM_H;
            }
            at += 4;
        }
    }

    /**
     * Frames XP's pane from its top to its foot, the heads of its boxes from left to right, their bodies, their words
     * and the words of the place open; the source list's mark from its top to its foot with the words on it; and the
     * dotted lines of a tree.
     */
    private record Colours(int paneTop, int paneFoot, int boxHead, int boxHeadFar, int boxBody, int boxInk,
                           int boxInkOn, int sourceTop, int sourceFoot, int sourceInk, int branch) {
    }
}
