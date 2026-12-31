/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.CARD_BAR_W;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.CARD_BAR_X;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.CARD_H;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.CARD_HEAT_Y;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.CARD_HOT_Y;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.CARD_NAME_Y;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.CARD_PAD;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.CARD_STEP_Y;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.CARD_TOP;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.CARD_W;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.LEFT;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.TITLE_SCALE;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.TITLE_Y;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.card;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.cardColumns;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.cardRows;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.len;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.right;

import dev.jstech.computers.operation.payload.SupercomputerAppReplyPayload;
import dev.jstech.computers.operation.payload.supercomputer.ClusterAnswers;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * The Monitoring tab: a card for each managed machine, its processor, memory, video memory and disk in use, its heat
 * and draw, red when it throttles.
 */
final class ClusterMonitoringTab implements IClusterTab {

    private final ClusterSections window;
    @Nullable
    private SupercomputerAppReplyPayload reply;
    private int scroll;

    private static final TextKey[] BARS = {ClusterSectionTexts.CPU, ClusterSectionTexts.MEMORY,
        ClusterSectionTexts.VRAM, ClusterSectionTexts.DISK};
    /* A share past this is amber, past the next red, as a gauge reads. */
    private static final int AMBER_PAST = 75;
    private static final int RED_PAST = 90;
    private static final int BAR_PITCH = 20;

    ClusterMonitoringTab(final ClusterSections window) {
        this.window = window;
    }

    @Override
    public TextKey name() {
        return ClusterSectionTexts.MONITORING;
    }

    @Override
    public void ask() {
        window.ask(ClusterAnswers.MONITOR, "");
    }

    @Override
    public boolean takes(final int action) {
        return action == ClusterAnswers.MONITOR;
    }

    @Override
    public void accept(final SupercomputerAppReplyPayload answer) {
        this.reply = answer;
    }

    @Override
    public void render(final ClusterKit kit, final int width, final int height) {
        final ClusterKit.Colours c = kit.c();
        final List<String[]> cards = ClusterRows.of(reply, "C");
        final String[] groups = ClusterRows.first(reply, "W");
        final List<String> names = new ArrayList<>();
        if (groups != null && !ClusterRows.word(groups, 1).isEmpty()) {
            for (final String name : ClusterRows.word(groups, 1).split(",", -1)) {
                names.add(name.isEmpty() ? GameText.resolve(ClusterSectionTexts.STANDALONE_TITLE) : name);
            }
        }
        if (cards.isEmpty()) {
            kit.title(GameText.resolve(ClusterSectionTexts.MONITORING), LEFT, TITLE_Y);
            kit.text(ClusterSectionTexts.NONE_MANAGED, LEFT, CARD_TOP, c.dim());
            return;
        }
        kit.title(kit.clip(GameText.resolve(ClusterSectionTexts.MONITORING_OF.with(ClusterKit.list(names,
                ClusterSectionTexts.AND))), Math.round((right(width) - LEFT) / TITLE_SCALE)), LEFT, TITLE_Y);
        final int across = cardColumns(width);
        final int down = cardRows(height);
        final int rows = (cards.size() + across - 1) / across;
        scroll = Math.max(0, Math.min(scroll, rows - down));
        final int first = scroll * across;
        kit.grip(right(width), CARD_TOP, down * CARD_STEP_Y, scroll, Math.min(down, rows), rows, to -> scroll = to);
        for (int i = first; i < Math.min(cards.size(), first + across * down); i++) {
            drawCard(kit, cards.get(i), card(i - first, across));
        }
    }

    @Override
    public String statusLeft() {
        return GameText.resolve(ClusterSectionTexts.LOADS);
    }

    @Override
    public String statusRight() {
        return GameText.resolve(ClusterSectionTexts.EACH_SECOND);
    }

    @Override
    public boolean scroll(final double delta) {
        scroll = Math.max(0, scroll + (delta > 0 ? -1 : 1));
        return true;
    }

    /* One machine's card: its name, four bars, its heat and draw, and "throttling" when it is. */
    private static void drawCard(final ClusterKit kit, final String[] m, final int[] at) {
        final ClusterKit.Colours c = kit.c();
        final boolean hot = ClusterRows.yes(m, 8);
        kit.fill(at[0], at[1], CARD_W, CARD_H, hot ? c.hot() : c.side());
        kit.outline(at[0], at[1], CARD_W, CARD_H, hot ? c.red() : c.line());
        kit.words(ClusterRows.word(m, 1), at[0] + CARD_PAD, at[1] + CARD_NAME_Y, CARD_W - 2 * CARD_PAD, c.ink());
        for (int j = 0; j < BARS.length; j++) {
            final int share = ClusterRows.number(m, 2 + j);
            final int y = at[1] + len(28 + j * BAR_PITCH);
            kit.text(BARS[j], at[0] + CARD_PAD, y, c.dim());
            kit.bar(at[0] + CARD_BAR_X, y + len(2), CARD_BAR_W, share * 10,
                    share > RED_PAST ? c.red() : share > AMBER_PAST ? c.amber() : c.green());
        }
        kit.text(GameText.resolve(ClusterSectionTexts.HEAT.with(ClusterRows.word(m, 6), ClusterRows.word(m, 7))),
                at[0] + CARD_PAD, at[1] + CARD_HEAT_Y, hot ? c.red() : c.ink());
        if (hot) {
            kit.text(ClusterSectionTexts.THROTTLING, at[0] + CARD_PAD, at[1] + CARD_HOT_Y, c.red());
        }
    }
}
