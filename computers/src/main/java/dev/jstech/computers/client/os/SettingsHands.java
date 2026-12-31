/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.os.KeptFields;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.client.gui.component.UiContext;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.IntConsumer;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.Nullable;

/**
 * What a settings window keeps of its pages from one frame to the next: the fields being typed in, the slider being
 * dragged, the list that is down, and how far each page is scrolled.
 */
final class SettingsHands {

    private final Panel fields = new Panel();
    private final Map<String, TextField> byName = new HashMap<>();
    /* What somebody else typed in a field that has yet to be drawn here. */
    private final Map<String, String> awaited = new HashMap<>();
    private final Set<String> seen = new HashSet<>();
    private final Map<String, Integer> scrolled = new HashMap<>();
    private final Map<String, Integer> tall = new HashMap<>();
    private final ContextMenu list = new ContextMenu(LIST_W, LIST_ROW);
    /** The slider that is held, by its name, and what letting go of it where the pointer is does. */
    @Nullable
    private String held;
    @Nullable
    private Runnable letGo;
    private double pressedX;

    private static final int LIST_W = 110;
    private static final int LIST_ROW = 11;
    /** How far a turn of the wheel goes. */
    private static final int STEP = 22;

    /** A page begins: the fields it does not draw are gone when it ends. */
    void begin() {
        this.seen.clear();
    }

    void end() {
        for (final Map.Entry<String, TextField> one : this.byName.entrySet()) {
            one.getValue().setVisible(this.seen.contains(one.getKey()));
        }
    }

    /** The field of that name, made when it is first drawn, with what somebody else had typed in it by then. */
    TextField field(final String name, final int most) {
        this.seen.add(name);
        return this.byName.computeIfAbsent(name, made -> {
            final TextField field = this.fields.add(new TextField(most));
            final String typed = this.awaited.remove(name);
            if (typed != null) {
                field.showState(typed);
            }
            return field;
        });
    }

    /** How far each page is turned and what is typed in its fields, but for one whose letters are hidden. */
    void shares(final SharedFields fields) {
        fields.typed("typed", this.byName, this.awaited)
                .text("turned", () -> KeptFields.stateOf(this.turned()), told -> {
                    final KeptFields turned = KeptFields.read(told);
                    KeptFields.of(told).keySet().forEach(
                            page -> this.scrolled.put(page, Math.max(0, turned.number(page, 0))));
                });
    }

    /** A field drawn already, or null. */
    @Nullable
    TextField field(final String name) {
        return this.byName.get(name);
    }

    /** Whether a slider is held. */
    boolean holds(final String name) {
        return name.equals(this.held);
    }

    /** Takes hold of a slider; let go before it is drawn again, it is set where it was pressed. */
    void hold(final String name, final Runnable release) {
        this.held = name;
        this.letGo = release;
    }

    /** Where the last press was, across the window. */
    double pressedX() {
        return this.pressedX;
    }

    void pressed(final double mx) {
        this.pressedX = mx;
    }

    /** What letting go now would do, told anew each frame while it is held. */
    void holding(final Runnable release) {
        this.letGo = release;
    }

    void released() {
        final Runnable last = this.letGo;
        this.held = null;
        this.letGo = null;
        if (last != null) {
            last.run();
        }
    }

    /** Drops the list of what can be chosen, at a point of the window. */
    void drop(final List<String> options, final int chosen, final IntConsumer pick, final int x, final int y,
              final int width, final int height) {
        final List<ContextMenu.Item> items = new ArrayList<>();
        for (int i = 0; i < options.size(); i++) {
            final int at = i;
            items.add(ContextMenu.Item.ticked(options.get(i), "", i == chosen, true, () -> pick.accept(at)));
        }
        this.list.open(items, x, y, 0, 0, width, height);
    }

    ContextMenu list() {
        return this.list;
    }

    Panel fields() {
        return this.fields;
    }

    void render(final GuiGraphics g, final UiContext ctx) {
        this.fields.render(g, ctx);
    }

    int scrolled(final String page) {
        return this.scrolled.getOrDefault(page, 0);
    }

    /** A page is drawn {@code height} tall in {@code room} of it. */
    void measured(final String page, final int height, final int room) {
        final int most = Math.max(0, height - room);
        this.tall.put(page, most);
        this.scrolled.computeIfPresent(page, (name, at) -> Math.min(at, most));
    }

    /** Turns a page by the wheel; whether it had anywhere to go. */
    boolean scroll(final String page, final double by) {
        final int most = this.tall.getOrDefault(page, 0);
        if (most == 0 || by == 0) {
            return false;
        }
        this.scrolled.put(page, Math.max(0, Math.min(most, this.scrolled(page) + (by > 0 ? -STEP : STEP))));
        return true;
    }

    /** Puts a page at a height of it, as far as it goes. */
    void scrollTo(final String page, final int at) {
        this.scrolled.put(page, Math.max(0, Math.min(this.tall.getOrDefault(page, 0), at)));
    }

    private Map<String, String> turned() {
        final Map<String, String> out = new TreeMap<>();
        this.scrolled.forEach((page, at) -> out.put(page, Integer.toString(at)));
        return out;
    }
}
