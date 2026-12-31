/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.gui.TaskbarGroups;
import dev.jstech.computers.os.PanelStyle;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * The flyout that lists one program's windows over its button on the panel.
 *
 * <p>It is what a taskbar gives a player who has the same program open several times: the row of buttons
 * says a program is running, and this says which of its windows is which. A modern panel draws them as
 * cards with each window's live picture, because that is the only way of telling two documents apart at a
 * glance; a period one draws a list of titles with a Close all at the foot, because that is what such a
 * panel did and a thumbnail on it would be an anachronism.
 *
 * <p>Most of this class is timing, and the timing is the whole reason it is not simply drawn. It rises
 * after the cursor has rested on a program for a moment, so brushing past a button does not make menus
 * jump out; it follows the cursor straight across to the next program once it is up, because waiting
 * again for each neighbour reads as lag; and it goes away a moment after the cursor has left both it and
 * its program, so the trip from the button down to a card does not dismiss it halfway. One opened by a
 * click ignores all of that and stays until something puts it away, which is what a click should mean.
 *
 * <p>It holds that state itself rather than leaving it on the screen: what is showing, whether a click
 * pinned it, which program the cursor is over and since when. Every rectangle it draws is the rectangle
 * the clicks are tested against, so the card a player sees and the card they hit are the same box.
 */
@PaletteHolder
final class TaskPopup {

    /** The program whose windows are showing, or null while nothing is. */
    @Nullable
    private String key;

    /** Whether a click opened it, in which case the cursor leaving does not close it. */
    private boolean sticky;

    /** The program the cursor is over and when it arrived, which is what the opening delay is measured on. */
    @Nullable
    private String hoverKey;
    private long hoverSince;

    /** Where the cursor was at the last look, and whether the bar moved a program under it while it stood still. */
    private int cursorX;
    private int cursorY;
    private boolean carriedUnder;

    /** When the cursor left both the popup and its program, or 0 while it has not. */
    private long leftAt;

    /*
     * A card carries a title line and a picture of the window under it; a list row carries an icon and a
     * title. The card is as large as leaves room for six of them side by side on a desktop.
     */
    private static final int CARD_W = 78;
    private static final int CARD_TITLE_H = 15;
    private static final int THUMB_H = 46;
    /* Plasma's cards are larger, with the whole of most titles, and the picture as much taller. */
    private static final int PLASMA_CARD_W = 112;
    private static final int PLASMA_THUMB_H = 64;
    private static final int CARD_ICON = 11;
    private static final int CLOSE = 11;
    private static final int POPUP_PAD = 4;
    private static final int LIST_W = 120;
    private static final int LIST_ROW_H = 11;

    /** How long the cursor rests on a program before it opens, and how long it may be away before it shuts. */
    private static final long HOVER_MS = 350L;
    private static final long LEAVE_MS = 300L;

    /**
     * This popup's own colours, {@code jsc:desktop/task_popup}: a close mark under the cursor and its ink, and the
     * dark pane it is on the bars of Frames 10 and later.
     */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "desktop/task_popup",
            new Colours(0xFFC04A3E, 0xFFFFFFFF, 0xFF2A2E36, 0xFF454B56, 0xFF3A404A, 0xFFFFFFFF));

    private final DesktopState desktop;

    TaskPopup(final DesktopState desktop) {
        this.desktop = desktop;
    }

    /** The program whose windows are showing, or null while nothing is. */
    @Nullable
    String key() {
        return key;
    }

    /** Whether the popup is actually up, which needs both a program and a window of its own to list. */
    boolean isOpen() {
        return key != null && !windows().isEmpty();
    }

    /** The titles it lists, in order, empty when it is not up. */
    List<String> titles() {
        final List<String> out = new ArrayList<>();
        for (final DesktopWindow w : windows()) {
            out.add(desktop.titleOf(w));
        }
        return out;
    }

    /** The desktop-local centre of the {@code index}-th card or row, where a click lands on it. */
    @Nullable
    int[] itemPoint(final int index) {
        final int[] r = itemRect(index);
        return r == null ? null : new int[] {r[0] + r[2] / 2, r[1] + r[3] / 2};
    }

    /** The desktop-local centre of the close box for the {@code index}-th window. */
    @Nullable
    int[] closePoint(final int index) {
        final int[] r = closeRect(index);
        return r == null ? null : new int[] {r[0] + r[2] / 2, r[1] + r[3] / 2};
    }

    /** Opens it on a program and pins it there: a click asked for it, so the cursor leaving must not shut it. */
    void openFor(final String program) {
        key = program;
        sticky = true;
        leftAt = 0;
    }

    /** Puts it away, whatever opened it. */
    void dismiss() {
        key = null;
        sticky = false;
    }

    /**
     * A press landed somewhere: the program the cursor rests on was chosen or let be, and its windows do not come up
     * again under the cursor until it goes to another and back.
     */
    void pressed() {
        hoverSince = Long.MAX_VALUE;
        carriedUnder = false;
    }

    /**
     * Keeps it in step with the cursor, once a frame: it rises after the cursor has rested on an open
     * program for a moment, moves to the program the cursor moves to, and goes away a moment after the
     * cursor has left both it and its program. One opened by a click stays put instead.
     */
    void update(final int lmx, final int lmy, final int sw, final int tbY) {
        if (desktop.menuOrDialogOpen()) {
            if (!sticky) {
                key = null;
            }
            return;
        }
        if (key != null && desktop.wm().group(key).isEmpty()) {
            dismiss();
        }
        if (desktop.view().panelOnTop()) {
            return; // the top bar lists no programs
        }
        final TaskStrip strip = desktop.taskbar().strip(sw);
        final int idx = lmy >= tbY ? strip.indexAt(lmx) : -1;
        final String under = idx >= 0 && strip.entries().get(idx).open() ? strip.entries().get(idx).key() : null;
        final long now = System.currentTimeMillis();
        final boolean moved = lmx != cursorX || lmy != cursorY;
        cursorX = lmx;
        cursorY = lmy;
        if (under != null) {
            if (!under.equals(hoverKey)) {
                hoverKey = under;
                /*
                 * The bar moves its programs along as windows open and close, and may put another under a cursor
                 * nobody moved: nobody rested on that one, so its windows wait for the cursor to move there.
                 */
                hoverSince = moved ? now : Long.MAX_VALUE;
                carriedUnder = !moved;
            } else if (carriedUnder && moved) {
                hoverSince = now;
                carriedUnder = false;
            }
            /*
             * Once one is up, the cursor moving to a neighbouring program switches straight to it. Waiting
             * out the delay again at every button reads as the panel lagging behind the cursor.
             */
            final boolean switching = key != null && !sticky;
            if (thumbnails() && !under.equals(key) && (switching || now - hoverSince >= HOVER_MS)) {
                key = under;
                sticky = false;
                leftAt = 0;
            }
        } else {
            hoverKey = null;
        }
        if (key != null && !sticky) {
            final boolean over = key.equals(under) || inRect(lmx, lmy, rect(sw, tbY));
            if (over) {
                leftAt = 0;
            } else if (leftAt == 0) {
                leftAt = now;
            } else if (now - leftAt > LEAVE_MS) {
                key = null;
                leftAt = 0;
            }
        }
    }

    /** Draws it: cards with the windows' live pictures on a modern panel, a list of titles on a period one. */
    void render(final GuiGraphics g, final int tbY, final int sw, final int sh, final int lmx, final int lmy) {
        final int[] r = rect(sw, tbY);
        if (r == null) {
            return;
        }
        final OsSkin skin = desktop.prefs().skin();
        skin.windowShadow(g, r[0], r[1], r[2], r[3]);
        if (dark()) {
            g.fill(r[0], r[1], r[0] + r[2], r[1] + r[3], PALETTE.get().ground());
            ChromeShapes.outline(g, r[0], r[1], r[2], r[3], PALETTE.get().edge());
        } else {
            skin.panel(g, r[0], r[1], r[2], r[3]);
        }
        final List<DesktopWindow> list = windows();
        final ResourceLocation icon = desktop.programIdFor(key);
        if (thumbnails()) {
            drawCards(g, list, icon, skin, sw, sh, lmx, lmy);
            return;
        }
        drawRows(g, list, icon, skin, lmx, lmy);
    }

    /**
     * A click while it is up. On one of its windows it brings that window forward; on a close box it ends
     * that window; anywhere else it puts the popup away, and a click on the program's own entry that
     * opened it is that and nothing more.
     */
    boolean click(final double mx, final double my, final int button) {
        final int tbY = panelTop();
        final int[] r = rect(desktop.view().width(), tbY);
        final List<DesktopWindow> list = windows();
        if (r == null) {
            dismiss();
            return false;
        }
        if (inRect(mx, my, r)) {
            return clickInside(mx, my, button, list);
        }
        final String was = key;
        final boolean pinned = sticky;
        dismiss();
        if (pinned && button == 0 && my >= tbY) {
            final TaskStrip strip = desktop.taskbar().strip(desktop.view().width());
            final int idx = strip.indexAt(mx);
            if (idx >= 0 && strip.entries().get(idx).key().equals(was)) {
                return true; // the entry that opened it closes it; nothing more
            }
        }
        return false;
    }

    /** The windows it lists, back to front: the program's, as many as the desktop has room for. */
    private List<DesktopWindow> windows() {
        if (key == null) {
            return List.of();
        }
        final List<DesktopWindow> mine = desktop.wm().tasks(key);
        if (thumbnails()) {
            final int most = Math.max(1, (desktop.view().width() - 4 - POPUP_PAD) / (cardW() + POPUP_PAD));
            return mine.size() > most ? mine.subList(0, most) : mine;
        }
        return mine;
    }

    /* Whether it is a dark pane, as over the dark bars of Frames 10 and later whatever colour the windows are. */
    private boolean dark() {
        final PanelStyle style = this.desktop.panelStyle();
        return this.thumbnails() && (style == PanelStyle.FRAMES_10 || style == PanelStyle.FRAMES_11);
    }

    /** Whether this panel shows the windows' live pictures rather than their titles. */
    private boolean thumbnails() {
        return desktop.taskbar().thumbnails();
    }

    /** Its box, desktop-local {x, y, w, h}, or null while it is not up. */
    @Nullable
    private int[] rect(final int sw, final int tbY) {
        final List<DesktopWindow> list = windows();
        if (list.isEmpty()) {
            return null;
        }
        final TaskStrip strip = desktop.taskbar().strip(sw);
        final int index = TaskbarGroups.indexOf(strip.entries(), key);
        if (index < 0) {
            return null;
        }
        final int center = strip.x()[index] + strip.w()[index] / 2;
        final int n = list.size();
        final int w;
        final int h;
        if (thumbnails()) {
            w = n * cardW() + (n + 1) * POPUP_PAD;
            h = cardH() + 2 * POPUP_PAD;
        } else {
            w = LIST_W;
            h = 2 + n * LIST_ROW_H + 5 + LIST_ROW_H + 2;
        }
        final int x = Math.max(2, Math.min(center - w / 2, sw - w - 2));
        final int y = desktop.view().panelOnTop() ? DesktopScreen.TASKBAR_H + 3 : tbY - 3 - h;
        return new int[] {x, y, w, h};
    }

    /** Its {@code index}-th card or row, desktop-local {x, y, w, h}, or null. */
    @Nullable
    private int[] itemRect(final int index) {
        final int[] r = rect(desktop.view().width(), panelTop());
        if (r == null || index < 0 || index >= windows().size()) {
            return null;
        }
        if (thumbnails()) {
            return new int[] {r[0] + POPUP_PAD + index * (cardW() + POPUP_PAD), r[1] + POPUP_PAD, cardW(), cardH()};
        }
        return new int[] {r[0] + 2, r[1] + 2 + index * LIST_ROW_H, r[2] - 4, LIST_ROW_H};
    }

    /** The close box of the {@code index}-th window: on a card its corner, on a list the Close all row. */
    @Nullable
    private int[] closeRect(final int index) {
        final int[] item = itemRect(index);
        if (item == null) {
            return null;
        }
        if (thumbnails()) {
            return new int[] {item[0] + cardW() - CLOSE - 2, item[1] + 2, CLOSE, CLOSE};
        }
        return closeAllRect();
    }

    /* Where the panel begins, which is where the popup stands on it: every panel is as tall as its system has it. */
    private int panelTop() {
        return desktop.view().height() - desktop.view().panelBand();
    }

    private boolean plasma() {
        return desktop.panelStyle() == PanelStyle.KDE;
    }

    private int cardW() {
        return plasma() ? PLASMA_CARD_W : CARD_W;
    }

    private int thumbH() {
        return plasma() ? PLASMA_THUMB_H : THUMB_H;
    }

    private int cardH() {
        return CARD_TITLE_H + thumbH() + 4;
    }

    /** The "Close all" row of a list popup, or null on a modern panel. */
    @Nullable
    private int[] closeAllRect() {
        final int[] r = rect(desktop.view().width(), panelTop());
        if (r == null || thumbnails()) {
            return null;
        }
        return new int[] {r[0] + 2, r[1] + 2 + windows().size() * LIST_ROW_H + 5, r[2] - 4, LIST_ROW_H};
    }

    /** The cards of a modern panel: an icon and a shortened title over a live picture of the window. */
    private void drawCards(final GuiGraphics g, final List<DesktopWindow> list, final ResourceLocation icon,
                           final OsSkin skin, final int sw, final int sh, final int lmx, final int lmy) {
        for (int i = 0; i < list.size(); i++) {
            final DesktopWindow w = list.get(i);
            final int[] card = itemRect(i);
            if (card == null) {
                continue;
            }
            final boolean hot = inRect(lmx, lmy, card);
            final int ink = dark() ? PALETTE.get().ink() : skin.text();
            if (hot) {
                g.fill(card[0], card[1], card[0] + card[2], card[1] + card[3], dark() ? PALETTE.get().hover()
                        : skin.listHover());
            }
            ProgramIcons.draw(g, card[0] + 2, card[1] + 2, CARD_ICON, CARD_ICON, icon, desktop.icons());
            // The title gives up room for the close box, on Plasma always there and else on the card under the cursor.
            final boolean closes = hot || plasma();
            final int titleW = card[2] - CARD_ICON - 5 - (closes ? CLOSE + 2 : 2);
            Texts.small(g, desktop.textFont(), Texts.clip(desktop.textFont(), desktop.titleOf(w),
                    Texts.smallFits(titleW)), card[0] + CARD_ICON + 5, card[1] + 5, ink);
            if (closes) {
                drawCardClose(g, ink, i, lmx, lmy);
            }
            final int tx = card[0] + 2;
            final int ty = card[1] + CARD_TITLE_H + 1;
            final int tw = card[2] - 4;
            final int th = thumbH();
            if (!dark()) {
                ChromeShapes.outline(g, tx - 1, ty - 1, tw + 2, th + 2, skin.edge());
            }
            g.fill(tx, ty, tx + tw, ty + th, skin.fieldBg());
            w.renderThumbnail(g, desktop.textFont(), skin, tx, ty, tw, th, sw, sh, desktop.view().panelReserve(),
                    desktop.view().workAreaTop());
        }
    }

    /** The close box in a card's corner, red under the cursor so it is clear what the click will do. */
    private void drawCardClose(final GuiGraphics g, final int ink, final int index, final int lmx, final int lmy) {
        final int[] close = closeRect(index);
        if (close == null) {
            return;
        }
        final boolean over = inRect(lmx, lmy, close);
        if (over) {
            g.fill(close[0], close[1], close[0] + close[2], close[1] + close[3], PALETTE.get().closeHover());
        }
        new ShellPen(g, desktop.textFont(), null, lmx, lmy).glyphMid(DroidixMarks.CROSS,
                close[0] + close[2] / 2.0F, close[1] + close[3] / 2.0F,
                over ? PALETTE.get().closeHoverInk() : ink);
    }

    /** The rows of a period panel: an icon and the window's title, dimmed while that window is put away. */
    private void drawRows(final GuiGraphics g, final List<DesktopWindow> list, final ResourceLocation icon,
                          final OsSkin skin, final int lmx, final int lmy) {
        for (int i = 0; i < list.size(); i++) {
            final DesktopWindow w = list.get(i);
            final int[] row = itemRect(i);
            if (row == null) {
                continue;
            }
            if (inRect(lmx, lmy, row)) {
                g.fill(row[0], row[1], row[0] + row[2], row[1] + row[3], skin.listHover());
            }
            ProgramIcons.draw(g, row[0] + 2, row[1] + 1, 9, 9, icon, desktop.icons());
            Draw.text(g, desktop.textFont(),
                    Texts.clip(desktop.textFont(), desktop.titleOf(w), row[2] - 16),
                    row[0] + 14, row[1] + 2, w.minimized() ? skin.dim() : skin.text());
        }
        final int[] all = closeAllRect();
        if (all == null) {
            return;
        }
        g.fill(all[0] + 2, all[1] - 3, all[0] + all[2] - 2, all[1] - 2, skin.edge());
        if (inRect(lmx, lmy, all)) {
            g.fill(all[0], all[1], all[0] + all[2], all[1] + all[3], skin.listHover());
        }
        Draw.text(g, desktop.textFont(), GameText.resolve(PanelTexts.CLOSE_ALL), all[0] + 14, all[1] + 2,
                PALETTE.get().closeHover());
    }

    /** A click landing inside the popup: a close box, a window, the Close all row, or nothing at all. */
    private boolean clickInside(final double mx, final double my, final int button,
                                final List<DesktopWindow> list) {
        if (button != 0) {
            return true;
        }
        for (int i = 0; i < list.size(); i++) {
            if (thumbnails() && inRect(mx, my, closeRect(i))) {
                desktop.wm().askClose(list.get(i));
                if (key != null && desktop.wm().group(key).isEmpty()) {
                    dismiss();
                }
                return true;
            }
            if (inRect(mx, my, itemRect(i))) {
                desktop.wm().focus(list.get(i));
                dismiss();
                return true;
            }
        }
        if (inRect(mx, my, closeAllRect()) && key != null) {
            desktop.wm().closeGroup(key);
            dismiss();
        }
        return true;
    }

    private static boolean inRect(final double mx, final double my, @Nullable final int[] r) {
        return r != null && mx >= r[0] && mx < r[0] + r[2] && my >= r[1] && my < r[1] + r[3];
    }

    /**
     * This popup's colours: a close mark's hovered fill, and the ink drawn over that fill; and the dark pane's ground,
     * edge, card under the cursor and ink.
     */
    private record Colours(int closeHover, int closeHoverInk, int ground, int edge, int hover, int ink) {
    }
}
