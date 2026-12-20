/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.BUTTON_H;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.FIELD_H;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.len;

import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.text.GameText;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import java.util.function.IntPredicate;
import org.jetbrains.annotations.Nullable;

/**
 * A small dialog over the Cluster Manager's tab, in its window's look: a title, a list to choose from (one, or several
 * ticked), fields with their labels, and OK and Cancel, or only Close.
 */
final class ClusterDialog {

    private final String title;
    private final Runnable close;
    private final List<String> choices = new ArrayList<>();
    private final List<String> labels = new ArrayList<>();
    private final List<TextField> fields = new ArrayList<>();
    private IntPredicate checked = i -> false;
    private IntConsumer onChoice = i -> { };
    private boolean ticks;
    @Nullable
    private String okLabel;
    private Runnable onOk = () -> { };

    private static final int W = len(360);
    private static final int PAD = len(9);
    private static final int TOP = len(90);
    private static final int CHOICE_H = len(20);
    private static final int LABEL_W = len(130);
    private static final int BUTTON_W = len(100);

    ClusterDialog(final String title, final Runnable close) {
        this.title = title;
        this.close = close;
    }

    /** A list to choose one from: {@code checked} says which, {@code onChoice} takes a click. */
    ClusterDialog choices(final List<String> list, final IntPredicate isChosen, final IntConsumer pick) {
        choices.addAll(list);
        this.checked = isChosen;
        this.onChoice = pick;
        return this;
    }

    /** A list of things each ticked or not: {@code checked} says which, {@code onChoice} turns one. */
    ClusterDialog ticks(final List<String> list, final IntPredicate isTicked, final IntConsumer turn) {
        choices(list, isTicked, turn);
        this.ticks = true;
        return this;
    }

    ClusterDialog field(final String label, final TextField field) {
        labels.add(label);
        fields.add(field);
        return this;
    }

    /** OK under {@code label}, doing {@code action} and closing; without it only Close shows. */
    ClusterDialog ok(final String label, final Runnable action) {
        this.okLabel = label;
        this.onOk = action;
        return this;
    }

    void render(final ClusterKit kit, final int width, final int height) {
        final ClusterKit.Colours c = kit.c();
        final int h = PAD + len(22) + choices.size() * CHOICE_H + fields.size() * (FIELD_H + len(6)) + PAD + BUTTON_H
                + PAD;
        final int x = (width - W) / 2;
        final int y = Math.min(TOP, Math.max(0, (height - h) / 2));
        kit.fill(x, y, W, h, c.white());
        kit.outline(x, y, W, h, c.line());
        kit.text(title, x + PAD, y + PAD, c.ink());
        int at = y + PAD + len(22);
        for (int i = 0; i < choices.size(); i++) {
            final int index = i;
            final boolean on = checked.test(i);
            final String mark = ticks ? (on ? "[x] " : "[ ] ") : (on ? "(o) " : "( ) ");
            if (on && !ticks) {
                kit.chosen(x + 1, x + W - 1, at);
            }
            kit.text(mark + kit.clip(choices.get(i), W - 2 * PAD - kit.width(mark)), x + PAD, at, c.ink());
            kit.row(x + 1, x + W - 1, at, () -> onChoice.accept(index));
            at += CHOICE_H;
        }
        for (int i = 0; i < fields.size(); i++) {
            kit.text(labels.get(i), x + PAD, at + len(4), c.dim());
            kit.field(fields.get(i), x + PAD + LABEL_W, at, W - 2 * PAD - LABEL_W);
            at += FIELD_H + len(6);
        }
        final int by = y + h - PAD - BUTTON_H;
        if (okLabel != null) {
            kit.button(x + W - PAD - BUTTON_W, by, BUTTON_W, GameText.resolve(ClusterSectionTexts.CANCEL), false,
                    true, close);
            kit.button(x + W - PAD - 2 * BUTTON_W - len(8), by, BUTTON_W, okLabel, true, true, () -> {
                onOk.run();
                close.run();
            });
        } else {
            kit.button(x + W - PAD - BUTTON_W, by, BUTTON_W, GameText.resolve(ClusterSectionTexts.CLOSE), false,
                    true, close);
        }
    }

    /** The fields it shows. */
    List<TextField> fields() {
        return fields;
    }
}
