/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.client.gui.component.UiContext;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import org.jetbrains.annotations.Nullable;

/**
 * The fields a page drawn whole each frame has a line typed in, each known by a name: one drawn this frame is there,
 * and one that was not is out of reach. What a field holds is kept when Enter is pressed or a click goes elsewhere.
 */
final class PageFields {

    private final Panel root = new Panel();
    private final Map<String, TextField> fields = new HashMap<>();
    private final Map<String, Consumer<String>> keeps = new HashMap<>();
    /* Those that filter as they are typed in, and what somebody else had typed in one yet to be drawn here. */
    private final Map<String, TextField> live = new HashMap<>();
    private final Map<String, String> awaited = new HashMap<>();
    static final int HEIGHT = 12;
    private static final int LONGEST = 240;

    /** Begins a frame: the fields drawn from here on are the ones there are. */
    void begin() {
        this.fields.values().forEach(one -> one.setVisible(false));
    }

    /** A field holding {@code value}, handed what was typed when it is kept. */
    void draw(final PagePen pen, final UiContext ctx, final String id, final String value, final int x, final int y,
              final int w, final Consumer<String> kept) {
        final TextField field = this.field(id);
        this.keeps.put(id, kept);
        field.sync(value);
        this.place(field, pen, ctx, x, y, w);
    }

    /** A field each line typed in is added from: it is empty again once the line is taken. */
    void drawAdding(final PagePen pen, final UiContext ctx, final String id, final int x, final int y, final int w,
                    final Consumer<String> added) {
        final TextField field = this.field(id);
        this.keeps.put(id, typed -> {
            field.set("");
            added.accept(typed);
        });
        this.place(field, pen, ctx, x, y, w);
    }

    /** A field that filters as it is typed in; what it holds now. */
    String drawLive(final PagePen pen, final UiContext ctx, final String id, final String hint, final int x,
                    final int y, final int w) {
        final TextField field = this.field(id).setPlaceholder(hint);
        if (this.live.put(id, field) == null && this.awaited.containsKey(id)) {
            field.showState(this.awaited.remove(id));
        }
        this.place(field, pen, ctx, x, y, w);
        return field.edit();
    }

    /** What the fields that filter hold; one whose words are kept on Enter is told of once they are. */
    void shares(final SharedFields shared, final String name) {
        shared.typed(name, this.live, this.awaited);
    }

    private void place(final TextField field, final PagePen pen, final UiContext ctx, final int x, final int y,
                       final int w) {
        field.setVisible(true);
        field.setBounds(x, y, w, HEIGHT);
        field.render(pen.graphics(), ctx);
    }

    private TextField field(final String id) {
        return this.fields.computeIfAbsent(id, made -> {
            final TextField one = new TextField(LONGEST).setOnCommit(typed -> this.keeps.getOrDefault(id,
                    words -> { }).accept(typed));
            this.root.add(one);
            return one;
        });
    }

    /** Has the field {@code id} typed in, its words chosen. */
    void enter(final String id) {
        final TextField field = this.field(id);
        this.root.focus(field);
        field.selectAll();
    }

    /** Whether a field is typed in now. */
    boolean typing() {
        final TextField field = this.typed();
        return field != null && field.visible();
    }

    @Nullable
    private TextField typed() {
        return this.root.focusedChild() instanceof TextField field ? field : null;
    }

    /** Leaves whatever is typed in, which keeps it. */
    void leave() {
        this.root.focus(null);
    }

    /** A press: true when it went in a field; one anywhere else leaves the field typed in. */
    boolean press(final double mx, final double my, final int button) {
        if (this.fields.values().stream().anyMatch(one -> one.visible() && one.contains(mx, my))) {
            this.root.mouseClicked(mx, my, button);
            return true;
        }
        this.leave();
        return false;
    }

    boolean charTyped(final char c) {
        return this.typing() && this.root.charTyped(c);
    }

    boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        return this.typing() && this.root.keyPressed(key, scanCode, modifiers);
    }
}
