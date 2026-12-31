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
 * What a dialog of the Cluster Manager holds, in the window every dialog has: a list to choose from (one, or several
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
    private String refusal = "";
    private int scroll;

    /** How wide it is inside. */
    static final int WIDTH = len(360);
    private static final int PAD = len(9);
    private static final int CHOICE_H = len(20);
    private static final int LABEL_W = len(130);
    private static final int NOTE_PITCH = len(16);

    ClusterDialog(final String title, final Runnable close) {
        this.title = title;
        this.close = close;
    }

    String title() {
        return title;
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

    /** Why what it asked for last was refused, said over its buttons; empty for nothing refused. */
    ClusterDialog refused(final String why) {
        this.refusal = why;
        return this;
    }

    /** How tall it is inside with every choice shown, or as many as {@code most} has room for. */
    int height(final ClusterKit kit, final int most) {
        return Math.min(most, around(kit) + Math.max(1, choices.size()) * CHOICE_H);
    }

    void render(final ClusterKit kit, final int height) {
        final ClusterKit.Colours c = kit.c();
        // As many of the choices as it has room for; the wheel moves over the rest.
        final int shown = Math.min(choices.size(), Math.max(1, (height - around(kit)) / CHOICE_H));
        scroll = Math.max(0, Math.min(scroll, choices.size() - shown));
        int at = PAD;
        for (int i = scroll; i < scroll + shown; i++) {
            final int index = i;
            final boolean on = checked.test(i);
            final String mark = ticks ? (on ? "[x] " : "[ ] ") : (on ? "(o) " : "( ) ");
            if (on && !ticks) {
                kit.chosen(1, WIDTH - 1, at);
            }
            final int marked = kit.width(mark);
            kit.text(mark, PAD, at, c.ink());
            kit.words(choices.get(i), PAD + marked, at, WIDTH - 2 * PAD - marked, c.ink());
            kit.row(1, WIDTH - 1, at, () -> onChoice.accept(index));
            at += CHOICE_H;
        }
        kit.grip(WIDTH - PAD, PAD, shown * CHOICE_H, scroll, shown, choices.size(), to -> scroll = to);
        for (int i = 0; i < fields.size(); i++) {
            kit.words(labels.get(i), PAD, at + len(4), LABEL_W - len(4), c.dim());
            kit.field(fields.get(i), PAD + LABEL_W, at, WIDTH - 2 * PAD - LABEL_W);
            at += FIELD_H + len(6);
        }
        if (!refusal.isEmpty()) {
            kit.paragraph(refusal, PAD, at + len(4), WIDTH - 2 * PAD, NOTE_PITCH, c.red());
        }
        final int by = height - PAD - BUTTON_H;
        if (okLabel != null) {
            final int before = kit.buttonTo(WIDTH - PAD, by, GameText.resolve(ClusterSectionTexts.CANCEL), false, true,
                    close);
            kit.buttonTo(before, by, okLabel, true, true, this::accept);
        } else {
            kit.buttonTo(WIDTH - PAD, by, GameText.resolve(ClusterSectionTexts.CLOSE), false, true, close);
        }
    }

    /** What OK does, by the button or by Enter; a dialog with only Close closes. */
    void accept() {
        // Closed first: what it does may open it again, to say why it was refused.
        close.run();
        if (okLabel != null) {
            onOk.run();
        }
    }

    /** Moves over the choices past the ones shown. */
    void scroll(final int step) {
        scroll = Math.max(0, scroll + step);
    }

    /** The fields it shows. */
    List<TextField> fields() {
        return fields;
    }

    /* What stands round the choices: the fields, the refusal and the buttons, each with its room. */
    private int around(final ClusterKit kit) {
        final int noteLines = refusal.isEmpty() ? 0 : kit.lines(refusal, WIDTH - 2 * PAD);
        return PAD + fields.size() * (FIELD_H + len(6)) + noteLines * NOTE_PITCH + PAD + BUTTON_H + PAD;
    }
}
