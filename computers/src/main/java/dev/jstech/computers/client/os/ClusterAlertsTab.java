/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.ALERTS_COLUMNS;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.ALERTS_ROWS;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.ALERT_ON_W;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.ALERT_ON_X;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.LEFT;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.ROW_PITCH;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.SERVERS_HEADER;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.SERVERS_ROW0;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.SMALL_BUTTON_W;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.TITLE_Y;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.len;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.right;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.row;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.under;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import dev.jstech.computers.cluster.ClusterBook;
import dev.jstech.computers.operation.payload.SupercomputerAppReplyPayload;
import dev.jstech.computers.operation.payload.supercomputer.ClusterAnswers;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextCodecs;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.jetbrains.annotations.Nullable;

/**
 * The Alerts tab: what needs a look on the network, newest first, an alert settled, and what the network alerts on.
 */
final class ClusterAlertsTab implements IClusterTab {

    private final ClusterSections window;
    @Nullable
    private SupercomputerAppReplyPayload reply;
    private long chosen = -1L;
    private int scroll;

    private static final List<TextKey> HEADERS = List.of(ClusterSectionTexts.WHEN, ClusterSectionTexts.MACHINE,
            ClusterSectionTexts.WHAT, ClusterSectionTexts.LEVEL);
    private static final List<String> KINDS = List.of(ClusterBook.Alerts.HEAT, ClusterBook.Alerts.DISK,
            ClusterBook.Alerts.REFUSED, ClusterBook.Alerts.INSTALL, ClusterBook.Alerts.JOB, ClusterBook.Alerts.CALL);
    private static final List<TextKey> KIND_WORDS = List.of(ClusterSectionTexts.ON_HEAT, ClusterSectionTexts.ON_DISK,
            ClusterSectionTexts.ON_REFUSED, ClusterSectionTexts.ON_INSTALL, ClusterSectionTexts.ON_JOB,
            ClusterSectionTexts.ON_CALL);
    /* A game day, and the hour its tick 0 is: six in the morning. */
    private static final int DAY = 24000;
    private static final int FIRST_HOUR = 6;

    ClusterAlertsTab(final ClusterSections window) {
        this.window = window;
    }

    @Override
    public TextKey name() {
        return ClusterSectionTexts.ALERTS;
    }

    @Override
    public void ask() {
        window.ask(ClusterAnswers.ALERTS, "");
    }

    @Override
    public boolean takes(final int action) {
        return action == ClusterAnswers.ALERTS || action == ClusterAnswers.SETTLE
                || action == ClusterAnswers.ALERT_ON;
    }

    @Override
    public void accept(final SupercomputerAppReplyPayload answer) {
        this.reply = answer;
    }

    @Override
    public void render(final ClusterKit kit, final int width, final int height) {
        final ClusterKit.Colours c = kit.c();
        final int r = right(width);
        kit.title(GameText.resolve(ClusterSectionTexts.ALERTS), LEFT, TITLE_Y);
        kit.header(LEFT, r, SERVERS_HEADER, ALERTS_COLUMNS, HEADERS);
        final List<String[]> alerts = ClusterRows.of(reply, "A");
        scroll = Math.max(0, Math.min(scroll, alerts.size() - ALERTS_ROWS));
        final int shown = Math.min(ALERTS_ROWS, alerts.size() - scroll);
        if (alerts.isEmpty()) {
            kit.text(ClusterSectionTexts.NO_ALERTS, ALERTS_COLUMNS[0], row(SERVERS_ROW0, ROW_PITCH, 0), c.dim());
        }
        String[] picked = null;
        for (int i = 0; i < shown; i++) {
            final String[] a = alerts.get(scroll + i);
            final int y = row(SERVERS_ROW0, ROW_PITCH, i);
            final long time = ClusterRows.longNumber(a, 1);
            if (time == chosen) {
                kit.chosen(LEFT, r, y);
                picked = a;
            }
            kit.row(LEFT, r, y, () -> chosen = time);
            final boolean settled = ClusterRows.yes(a, 5);
            final int ink = settled ? c.dim() : c.ink();
            final int[] col = ALERTS_COLUMNS;
            kit.text(clock(ClusterRows.longNumber(a, 2)), col[0], y, ink);
            kit.text(kit.clip(ClusterRows.word(a, 3), col[2] - col[1] - len(6)), col[1], y, ink);
            kit.text(kit.clip(words(ClusterRows.word(a, 6)), col[3] - col[2] - len(6)), col[2], y, ink);
            final String level = ClusterRows.word(a, 4);
            kit.text(GameText.resolve(levelWord(level)), col[3], y, settled ? c.dim() : levelColor(c, level));
        }
        final int rows = Math.max(shown, 1);
        final int by = under(SERVERS_ROW0, ROW_PITCH, rows, 10);
        final String[] a = picked;
        kit.button(LEFT, by, SMALL_BUTTON_W, GameText.resolve(ClusterSectionTexts.SETTLE), false,
                a != null && !ClusterRows.yes(a, 5), () -> window.ask(ClusterAnswers.SETTLE, ClusterRows.word(a, 1)));
        kit.button(ALERT_ON_X, by, ALERT_ON_W, GameText.resolve(ClusterSectionTexts.ALERT_ON), false, true,
                this::openAlertOn);
        kit.text(kit.clip(alertOnLine(), r - LEFT), LEFT, under(SERVERS_ROW0, ROW_PITCH, rows, 46), c.dim());
    }

    @Override
    public String statusLeft() {
        final String[] u = ClusterRows.first(reply, "U");
        return u == null ? "" : GameText.resolve(ClusterSectionTexts.OPEN_SETTLED.with(ClusterRows.word(u, 1),
                ClusterRows.word(u, 2)));
    }

    @Override
    public String statusRight() {
        return GameText.resolve(ClusterSectionTexts.TO_LOG);
    }

    @Override
    public boolean scroll(final double delta) {
        scroll = Math.max(0, scroll + (delta > 0 ? -1 : 1));
        return true;
    }

    private void openAlertOn() {
        window.open(new ClusterDialog(GameText.resolve(ClusterSectionTexts.ALERT_ON_TITLE), window::closeDialog)
                .ticks(KIND_WORDS.stream().map(GameText::resolve).toList(), i -> on().contains(KINDS.get(i)),
                        i -> window.ask(ClusterAnswers.ALERT_ON, KINDS.get(i) + "|"
                                + (on().contains(KINDS.get(i)) ? "0" : "1"))));
    }

    /* The kinds the network alerts on now. */
    private List<String> on() {
        final String[] o = ClusterRows.first(reply, "O");
        return o == null || ClusterRows.word(o, 1).isEmpty() ? List.of()
                : List.of(ClusterRows.word(o, 1).split(",", -1));
    }

    private String alertOnLine() {
        final List<String> words = new ArrayList<>();
        final List<String> on = on();
        for (int i = 0; i < KINDS.size(); i++) {
            if (on.contains(KINDS.get(i))) {
                words.add(GameText.resolve(KIND_WORDS.get(i)));
            }
        }
        return words.isEmpty() ? GameText.resolve(ClusterSectionTexts.ALERT_ON_NOTHING)
                : GameText.resolve(ClusterSectionTexts.ALERT_ON_LINE.with(ClusterKit.list(words,
                        ClusterSectionTexts.OR)));
    }

    /* The time of day of a game day's tick, as a clock shows it. */
    private static String clock(final long dayTime) {
        final long tick = Math.floorMod(dayTime, DAY);
        final long hour = (tick / 1000 + FIRST_HOUR) % 24;
        final long minute = tick % 1000 * 60 / 1000;
        return String.format(Locale.ROOT, "%02d:%02d", hour, minute);
    }

    /* An alert's words, from the text the computer wrote. */
    private static String words(final String json) {
        try {
            return TextCodecs.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).result()
                    .map(GameText::resolve).orElse("");
        } catch (final RuntimeException e) {
            return "";
        }
    }

    private static TextKey levelWord(final String level) {
        return switch (level) {
            case "ERROR" -> ClusterSectionTexts.HIGH;
            case "WARN" -> ClusterSectionTexts.MEDIUM;
            default -> ClusterSectionTexts.INFO;
        };
    }

    private static int levelColor(final ClusterKit.Colours c, final String level) {
        return switch (level) {
            case "ERROR" -> c.red();
            case "WARN" -> c.amber();
            default -> c.dim();
        };
    }
}
