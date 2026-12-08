/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.chain.machine;

import com.mojang.serialization.Codec;
import dev.jstech.core.blockentity.BlockEntityFields;
import dev.jstech.core.blockentity.IntField;
import dev.jstech.core.blockentity.ValueField;
import dev.jstech.core.machine.MachineMenu;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Optional;

/**
 * What a machine's own tab picks from by hand, kept on the machine so whoever opens its screen sees the same: the
 * family shown, which its arrows step through; the first row shown, as its list scrolls; the row picked; and why the
 * machine last refused to work on it. The Injection Moulder's Pantograph tab and the Vintage Lithography Station's
 * Masks tab pick the Vintage's tools and masks this way, with no computer (computers/docs/design/survival.md).
 */
public final class HandPicks {

    private final IntField family;
    private final IntField top;
    private final IntField picked;
    private final ValueField<String> refusal;

    /** The machine's own buttons for it, from the first ({@link MachineMenu#FIRST_OWN}). */
    public static final int PREVIOUS = 0;
    public static final int NEXT = 1;
    public static final int UP = 2;
    public static final int DOWN = 3;
    public static final int FIRST_ROW = 4;
    /** How many rows its tab shows at once. */
    public static final int ROWS = 5;
    /** The button that sets the machine to work on the row picked, which the machine answers itself. */
    public static final int ACT = FIRST_ROW + ROWS;

    /** Declares its values among {@code fields}, kept in the save and sent to whoever sees the machine. */
    public HandPicks(final BlockEntityFields fields) {
        this.family = fields.integer("PickFamily", 0).save().toClient();
        this.top = fields.integer("PickTop", 0).save().toClient();
        this.picked = fields.integer("Picked", 0).save().toClient();
        this.refusal = fields.value("PickRefused", Codec.STRING, "").toClient();
    }

    /** The family shown, among {@code lists}, a list a family. */
    public int family(final List<? extends List<?>> lists) {
        return lists.isEmpty() ? 0 : Math.clamp(family.get(), 0, lists.size() - 1);
    }

    /** The first row shown of the family shown. */
    public int top(final List<? extends List<?>> lists) {
        return lists.isEmpty() ? 0 : Math.clamp(top.get(), 0, Math.max(0, lists.get(family(lists)).size() - ROWS));
    }

    /** The row picked of the family shown. */
    public int picked(final List<? extends List<?>> lists) {
        return lists.isEmpty() ? 0 : Math.clamp(picked.get(), 0, lists.get(family(lists)).size() - 1);
    }

    /** The key of why the machine last refused to work on the row picked; empty when it did not. */
    public String refusal() {
        return refusal.get();
    }

    /**
     * Answers {@code button} over {@code lists}, a list a family: steps the family, scrolls its rows, or picks one
     * shown; whether it was one of these, the machine answering {@link #ACT} itself.
     */
    public boolean press(final int button, final List<? extends List<?>> lists) {
        if (lists.isEmpty()) {
            return false;
        }
        final int families = lists.size();
        final int rows = lists.get(family(lists)).size();
        if (button == PREVIOUS || button == NEXT) {
            family.set((family(lists) + (button == NEXT ? 1 : families - 1)) % families);
            top.set(0);
            picked.set(0);
        } else if (button == UP || button == DOWN) {
            top.set(Math.clamp(top(lists) + (button == DOWN ? 1 : -1), 0, Math.max(0, rows - ROWS)));
        } else if (button >= FIRST_ROW && button < FIRST_ROW + ROWS) {
            final int row = top(lists) + button - FIRST_ROW;
            if (row >= rows) {
                return true;
            }
            picked.set(row);
        } else {
            return false;
        }
        refusal.set("");
        return true;
    }

    /** The row picked among {@code lists}, as they stand; none when there is none. */
    public <T> Optional<T> chosen(final List<List<T>> lists) {
        if (lists.isEmpty() || lists.get(family(lists)).isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(lists.get(family(lists)).get(picked(lists)));
    }

    /** Keeps why the machine refused to work on the row picked, or clears it. */
    public void refused(final Optional<TextKey> why) {
        refusal.set(why.map(TextKey::key).orElse(""));
    }
}
