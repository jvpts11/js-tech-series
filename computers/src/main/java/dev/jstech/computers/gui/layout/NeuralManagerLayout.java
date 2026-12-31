/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import dev.jstech.core.gui.layout.GuiLayout;
import java.util.ArrayList;
import java.util.List;

/**
 * Where the Neural Manager draws what it draws (computers/docs/design/ai.md), as the approved pictures lay it out,
 * in its two faces: the rich one of the Standard's desktops on (a sidebar of pages, a command bar, the page), and the
 * classic one of the Legacy's and the Transition's (a tree, a list, the training below, a row of buttons and a status
 * line). Pure: the window draws from these numbers and the tests check them.
 */
public final class NeuralManagerLayout {

    public static final int DEFAULT_W = 720;
    public static final int DEFAULT_H = 440;
    public static final int MIN_W = 560;
    public static final int MIN_H = 300;
    public static final int CLASSIC_W = 440;
    public static final int CLASSIC_H = 260;
    public static final int CLASSIC_MIN_W = 360;
    public static final int CLASSIC_MIN_H = 220;
    public static final int PAD = 10;
    public static final int SIDEBAR_W = 84;
    public static final int SIDE_ROW_H = 17;
    public static final int SIDE_TOP = 4;
    public static final int TITLE_Y = 7;
    public static final int SUBTITLE_Y = 22;
    public static final int BAR_Y = 36;
    public static final int BAR_H = 18;
    public static final int BAR_BUTTON_W = 92;
    public static final int SEARCH_W = 150;
    public static final int CONTENT_Y = 60;
    public static final int CARD_GAP = 8;
    public static final int MODEL_ROW_H = 40;
    public static final int DATASET_ROW_H = 38;
    public static final int CARD_W = 48;
    public static final int CARD_H = 50;
    public static final int SERVER_ROW_H = 72;
    public static final int SERVER_NAME_W = 84;
    public static final int BUTTON_H = 16;
    public static final int DIALOG_W = 560;
    public static final int DIALOG_H = 360;
    /** What the bar of a dialog's window takes of that height. */
    public static final int DIALOG_BAR = 16;
    public static final int FIELD_H = 16;
    public static final int FIELD_PITCH = 24;
    public static final int FIELD_LABEL_W = 90;
    /** The least a dialog's button takes; one with longer words is as wide as they are. */
    public static final int DIALOG_BUTTON_W = 84;
    /** A line of text where words wrap. */
    public static final int LINE_H = 10;
    /** What a model's lineage takes over its panel's buttons: its heading and its boxes. */
    public static final int LINEAGE_H = 36;
    /* The lines the Datasets page's legend takes in the narrowest window. */
    private static final int LEGEND_LINES = 4;
    public static final int CLASSIC_TREE_W = 60;
    public static final int CLASSIC_MENU_H = 12;
    public static final int CLASSIC_STATUS_H = 12;
    public static final int CLASSIC_ROW_H = 10;

    private NeuralManagerLayout() {
    }

    /** The rich face at a {@code w} x {@code h} window, the Overview page on it. */
    public static GuiLayout layout(final int w, final int h) {
        final GuiLayout l = new GuiLayout(w, h);
        l.box("sidebar", 0, 0, SIDEBAR_W, h);
        for (int i = 0; i < 6; i++) {
            l.textBox("page" + i, 22, SIDE_TOP + i * SIDE_ROW_H + 5, SIDEBAR_W - 26, 9);
        }
        l.textBox("title", left(), TITLE_Y, contentW(w), 16);
        l.textBox("subtitle", left(), SUBTITLE_Y, contentW(w), 9);
        for (int i = 0; i < 3; i++) {
            l.box("command" + i, barButtonX(i), BAR_Y, BAR_BUTTON_W, BAR_H);
        }
        l.box("search", searchX(w), BAR_Y, searchW(w), BAR_H);
        final int[] chart = overviewChart(w, h);
        l.box("chart", chart[0], chart[1], chart[2], chart[3]);
        final int[] models = overviewModels(w, h);
        l.box("models", models[0], models[1], models[2], models[3]);
        final int[] trainings = overviewTrainings(w, h);
        l.box("trainings", trainings[0], trainings[1], trainings[2], trainings[3]);
        final int[] synthetic = overviewSynthetic(w, h);
        l.box("synthetic", synthetic[0], synthetic[1], synthetic[2], synthetic[3]);
        final int[] servers = overviewServers(w, h);
        l.box("servers", servers[0], servers[1], servers[2], servers[3]);
        final int[] needs = overviewNeeds(w, h);
        l.textBox("needs", needs[0], needs[1], needs[2], needs[3]);
        return l;
    }

    /** The classic face at a {@code w} x {@code h} window. */
    public static GuiLayout classic(final int w, final int h) {
        final GuiLayout l = new GuiLayout(w, h);
        l.box("menu", 0, 0, w, CLASSIC_MENU_H);
        final int[] tree = classicTree(w, h);
        l.box("tree", tree[0], tree[1], tree[2], tree[3]);
        final int[] list = classicList(w, h);
        l.box("list", list[0], list[1], list[2], list[3]);
        final int[] training = classicTraining(w, h);
        l.box("training", training[0], training[1], training[2], training[3]);
        for (int i = 0; i < 5; i++) {
            final int[] button = classicButton(i, h);
            l.box("button" + i, button[0], button[1], button[2], button[3]);
        }
        l.box("status", 0, h - CLASSIC_STATUS_H, w, CLASSIC_STATUS_H);
        return l;
    }

    /** A dialog over the rich face, centred in a {@code w} x {@code h} window. */
    public static GuiLayout dialog(final int w, final int h, final int fields) {
        final GuiLayout l = new GuiLayout(w, h);
        final int[] box = dialogBox(w, h);
        l.box("dialog", box[0], box[1], box[2], box[3]);
        final GuiLayout inner = new GuiLayout(box[2], box[3]);
        for (int i = 0; i < fields; i++) {
            inner.textBox("label" + i, PAD, dialogFieldY(i), FIELD_LABEL_W - 4, 9);
            inner.box("field" + i, PAD + FIELD_LABEL_W, dialogFieldY(i), dialogFieldW(box[2]), FIELD_H);
        }
        inner.box("ok", box[2] - PAD - 2 * DIALOG_BUTTON_W - 6, box[3] - PAD - BUTTON_H, DIALOG_BUTTON_W, BUTTON_H);
        inner.box("cancel", box[2] - PAD - DIALOG_BUTTON_W, box[3] - PAD - BUTTON_H, DIALOG_BUTTON_W, BUTTON_H);
        return inner;
    }

    /** Where the page starts, right of the sidebar. */
    public static int left() {
        return SIDEBAR_W + PAD;
    }

    /** How wide the page is in a window {@code w} wide. */
    public static int contentW(final int w) {
        return Math.max(0, w - SIDEBAR_W - 2 * PAD);
    }

    /** The x of command bar button {@code index}: Generate, Train, Sample. */
    public static int barButtonX(final int index) {
        return left() + index * (BAR_BUTTON_W + 6);
    }

    public static int searchX(final int w) {
        return w - PAD - searchW(w);
    }

    /* The search box keeps its width while it fits beside the three commands, and narrows in a narrow window. */
    public static int searchW(final int w) {
        return Math.min(SEARCH_W, w - PAD - barButtonX(3));
    }

    /** The sidebar row a click at {@code y} lands on, or -1. */
    public static int sidebarRowAt(final int y, final int rows) {
        final int row = (y - SIDE_TOP) / SIDE_ROW_H;
        return y >= SIDE_TOP && row < rows ? row : -1;
    }

    /** The Overview's tokens chart: x, y, w, h. */
    public static int[] overviewChart(final int w, final int h) {
        final int right = rightColumnW(w);
        return new int[] {left(), CONTENT_Y, contentW(w) - right - CARD_GAP, overviewTopH(h)};
    }

    /** The Overview's Models card. */
    public static int[] overviewModels(final int w, final int h) {
        final int half = (overviewTopH(h) - CARD_GAP) / 2;
        return new int[] {w - PAD - rightColumnW(w), CONTENT_Y, rightColumnW(w), half};
    }

    /** The Overview's Trainings card. */
    public static int[] overviewTrainings(final int w, final int h) {
        final int half = (overviewTopH(h) - CARD_GAP) / 2;
        return new int[] {w - PAD - rightColumnW(w), CONTENT_Y + half + CARD_GAP, rightColumnW(w),
            overviewTopH(h) - half - CARD_GAP};
    }

    /** The Overview's Synthetic in storage card. */
    public static int[] overviewSynthetic(final int w, final int h) {
        final int y = CONTENT_Y + overviewTopH(h) + CARD_GAP;
        return new int[] {left(), y, (contentW(w) - CARD_GAP) / 2 + 30, overviewMiddleH(h)};
    }

    /** The Overview's AI Servers card. */
    public static int[] overviewServers(final int w, final int h) {
        final int[] synthetic = overviewSynthetic(w, h);
        final int x = synthetic[0] + synthetic[2] + CARD_GAP;
        return new int[] {x, synthetic[1], w - PAD - x, synthetic[3]};
    }

    /** The Overview's Needs a look lines. */
    public static int[] overviewNeeds(final int w, final int h) {
        final int[] synthetic = overviewSynthetic(w, h);
        final int y = synthetic[1] + synthetic[3] + CARD_GAP;
        return new int[] {left(), y, contentW(w), Math.max(9, h - PAD - y)};
    }

    /** The Models page's list: x, y, w, h. */
    public static int[] modelsList(final int w, final int h) {
        return new int[] {left(), CONTENT_Y, (contentW(w) - CARD_GAP) * 3 / 5, h - CONTENT_Y - PAD};
    }

    /** The Models page's panel of the chosen model. */
    public static int[] modelPanel(final int w, final int h) {
        final int[] list = modelsList(w, h);
        final int x = list[0] + list[2] + CARD_GAP;
        return new int[] {x, CONTENT_Y, w - PAD - x, Math.min(h - CONTENT_Y - PAD, 260)};
    }

    /** The y of model row {@code index} on the Models page. */
    public static int modelRowY(final int index) {
        return CONTENT_Y + index * (MODEL_ROW_H + 4);
    }

    /** The y of dataset row {@code index} on the Datasets page. */
    public static int datasetRowY(final int index) {
        return BAR_Y + index * (DATASET_ROW_H + 4);
    }

    /** The Datasets page's list, over its buttons: x, y, w, h. */
    public static int[] datasetsList(final int w, final int h) {
        return new int[] {left(), BAR_Y, contentW(w), Math.max(DATASET_ROW_H, datasetButtonsY(h) - 6 - BAR_Y)};
    }

    /** The y of the Datasets page's buttons, over its legend. */
    public static int datasetButtonsY(final int h) {
        return h - 4 - LEGEND_LINES * LINE_H - 5 - BUTTON_H;
    }

    /** The Servers page's list, over the legend of its cards: x, y, w, h. */
    public static int[] serversList(final int w, final int h) {
        return new int[] {left(), BAR_Y, contentW(w), Math.max(CARD_H, h - 20 - BAR_Y)};
    }

    /** How tall the accuracy chart of the training shown stands, its buttons under it. */
    public static int trainingChartH(final int h) {
        return Math.max(60, Math.min(150, h - CONTENT_Y - 38 - 40));
    }

    /**
     * Where things {@code widths} wide stand one after another in {@code room} pixels, {@code gap} between them, going
     * on to the next row where the one they are on has no room left: each one's x and its row, the first 0.
     */
    public static List<int[]> rowsOf(final int[] widths, final int room, final int gap) {
        final List<int[]> out = new ArrayList<>();
        int x = 0;
        int row = 0;
        for (final int width : widths) {
            if (x > 0 && x + width > room) {
                x = 0;
                row++;
            }
            out.add(new int[] {x, row});
            x += width + gap;
        }
        return out;
    }

    /**
     * The height a server takes on the Servers page with its cards on {@code lines} lines, the gap after it included:
     * at least its name, temperature and clock.
     */
    public static int serverH(final int lines) {
        return Math.max(lines * (CARD_H + 4) - 4, 40) + SERVER_ROW_H - CARD_H;
    }

    /** The x of card {@code index} of a server row. */
    public static int cardX(final int index) {
        return left() + SERVER_NAME_W + index * (CARD_W + 4);
    }

    /** How many cards a row shows in a window {@code w} wide. */
    public static int cardsAcross(final int w) {
        return Math.max(1, (contentW(w) - SERVER_NAME_W + 4) / (CARD_W + 4));
    }

    /** A dialog's box in a {@code w} x {@code h} window: x, y, w, h. */
    public static int[] dialogBox(final int w, final int h) {
        final int dw = Math.min(DIALOG_W, w - 2 * PAD);
        final int dh = Math.min(DIALOG_H, h - 2 * PAD);
        return new int[] {(w - dw) / 2, (h - dh) / 2, dw, dh};
    }

    /** The y of field {@code index} of a dialog, inside the dialog. */
    public static int dialogFieldY(final int index) {
        return 24 + index * FIELD_PITCH;
    }

    /** How wide a dialog's field is in a dialog {@code dw} wide. */
    public static int dialogFieldW(final int dw) {
        return Math.max(40, Math.min(240, dw - 2 * PAD - FIELD_LABEL_W - 30));
    }

    /** The classic face's tree. */
    public static int[] classicTree(final int w, final int h) {
        return new int[] {2, CLASSIC_MENU_H + 2, CLASSIC_TREE_W, classicBodyH(h)};
    }

    /** The classic face's list. */
    public static int[] classicList(final int w, final int h) {
        final int x = CLASSIC_TREE_W + 6;
        return new int[] {x, CLASSIC_MENU_H + 2, w - x - 2, classicBodyH(h) - 52};
    }

    /** The classic face's training panel. */
    public static int[] classicTraining(final int w, final int h) {
        final int[] list = classicList(w, h);
        return new int[] {list[0], list[1] + list[3] + 4, list[2], 48};
    }

    /** The classic face's button {@code index}: Generate, Train, Sample, Load, Unload. */
    public static int[] classicButton(final int index, final int h) {
        return new int[] {4 + index * 56, h - CLASSIC_STATUS_H - BUTTON_H - 4, 52, BUTTON_H};
    }

    private static int classicBodyH(final int h) {
        return Math.max(40, h - CLASSIC_MENU_H - CLASSIC_STATUS_H - BUTTON_H - 12);
    }

    private static int rightColumnW(final int w) {
        return Math.max(120, contentW(w) * 2 / 7);
    }

    private static int overviewTopH(final int h) {
        return Math.max(60, (h - CONTENT_Y - PAD) * 2 / 5);
    }

    private static int overviewMiddleH(final int h) {
        return Math.max(60, (h - CONTENT_Y - PAD) * 2 / 5 - 4);
    }
}
