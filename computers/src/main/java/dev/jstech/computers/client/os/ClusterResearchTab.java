/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.JOBS_BAR_W;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.JOBS_HEADER;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.JOBS_ROW0;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.LEFT;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.RESEARCH_COLUMNS;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.ROW_PITCH;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.TITLE_Y;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.columns;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.len;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.researchRows;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.right;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.row;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.under;

import dev.jstech.computers.operation.payload.SupercomputerAppReplyPayload;
import dev.jstech.computers.operation.payload.supercomputer.ClusterAnswers;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * The Research tab, there only with J's Industrial installed and a research group of its on the network: its Research
 * Router's groups, the discovery each works on, and the supercomputer that simulates its experiments.
 */
final class ClusterResearchTab implements IClusterTab {

    private final ClusterSections window;
    @Nullable
    private SupercomputerAppReplyPayload reply;
    private int scroll;

    private static final List<TextKey> HEADERS = List.of(ClusterSectionTexts.GROUP, ClusterSectionTexts.DISCOVERY,
            ClusterSectionTexts.CENTRES, ClusterSectionTexts.SIMULATED_BY, ClusterSectionTexts.LEFT,
            ClusterSectionTexts.DONE);
    /* The paragraphs' width and line pitch, as the window sets them. */
    private static final int WRAP = len(520);
    private static final int LINE = len(18);

    ClusterResearchTab(final ClusterSections window) {
        this.window = window;
    }

    @Override
    public TextKey name() {
        return ClusterSectionTexts.RESEARCH;
    }

    @Override
    public void ask() {
        window.ask(ClusterAnswers.RESEARCH, "");
    }

    @Override
    public boolean takes(final int action) {
        return action == ClusterAnswers.RESEARCH;
    }

    @Override
    public void accept(final SupercomputerAppReplyPayload answer) {
        this.reply = answer;
    }

    @Override
    public void render(final ClusterKit kit, final int width, final int height) {
        final ClusterKit.Colours c = kit.c();
        final int r = right(width);
        kit.title(GameText.resolve(ClusterSectionTexts.RESEARCH), LEFT, TITLE_Y);
        final int[] col = columns(RESEARCH_COLUMNS, LEFT, width);
        kit.header(LEFT, r, JOBS_HEADER, col, HEADERS);
        final List<String[]> groups = ClusterRows.of(reply, "R");
        final int fits = researchRows(height);
        scroll = Math.max(0, Math.min(scroll, groups.size() - fits));
        final int shown = Math.min(fits, groups.size() - scroll);
        kit.grip(r, row(JOBS_ROW0, ROW_PITCH, 0) - 4, fits * ROW_PITCH, scroll, shown, groups.size(),
                to -> scroll = to);
        if (groups.isEmpty()) {
            kit.text(ClusterSectionTexts.NO_RESEARCH, col[0], row(JOBS_ROW0, ROW_PITCH, 0), c.dim());
        }
        for (int i = 0; i < shown; i++) {
            final String[] g = groups.get(scroll + i);
            final int y = row(JOBS_ROW0, ROW_PITCH, i);
            for (int k = 0; k < 5; k++) {
                kit.words(ClusterRows.word(g, 1 + k), col[k], y, col[k + 1] - col[k] - len(6),
                        k == 3 ? c.blue() : c.ink());
            }
            kit.bar(col[5], y + len(2), JOBS_BAR_W, ClusterRows.number(g, 6), c.green());
        }
        final int top = under(JOBS_ROW0, ROW_PITCH, Math.max(shown, 1), 16);
        final int lines = kit.paragraph(GameText.resolve(ClusterSectionTexts.RESEARCH_WHY), LEFT, top, WRAP, LINE,
                c.ink());
        kit.paragraph(GameText.resolve(ClusterSectionTexts.RESEARCH_ONLY), LEFT, top + lines * LINE + len(10), WRAP,
                LINE, c.dim());
    }

    @Override
    public boolean scroll(final double delta) {
        scroll = Math.max(0, scroll + (delta > 0 ? -1 : 1));
        return true;
    }

    /** Whether the last answer had a group to show. */
    boolean hasGroups() {
        return !ClusterRows.of(reply, "R").isEmpty();
    }

    @Override
    public String statusLeft() {
        return GameText.resolve(ClusterSectionTexts.RESEARCH_STATUS);
    }

    @Override
    public String statusRight() {
        return "";
    }
}
