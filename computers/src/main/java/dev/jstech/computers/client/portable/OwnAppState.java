/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.UiEventPayload;
import dev.jstech.computers.operation.payload.UiWindowPayload;
import dev.jstech.computers.vm.program.UiWidgets;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * What a player types and draws along in an app made by a player (computers/docs/design/wireless.md), kept here until
 * the server shows it back, so a slow phone never eats a letter; and what they do in it, handed to whoever runs it.
 */
public final class OwnAppState implements IMobileTyping {

    private final Consumer<UiEventPayload> runs;
    private final Map<Long, String> typed = new HashMap<>();
    private final Map<Long, Integer> held = new HashMap<>();
    private long focus;
    private boolean listens;

    /** The state of an app whose touches go to {@code runs}, its window's and its program's numbers left out. */
    public OwnAppState(final Consumer<UiEventPayload> runs) {
        this.runs = runs;
    }

    /** An app was opened: nothing is typed in it yet. */
    public void opened() {
        typed.clear();
        held.clear();
        focus = 0L;
        listens = false;
    }

    /** What the app shows came: a field shows what the app says, unless it is being typed in. */
    public void told(final UiWindowPayload window) {
        listens = true;
        boolean there = false;
        for (final UiWindowPayload.Widget widget : window.widgets()) {
            if (widget.id() == focus) {
                there = true;
            } else {
                typed.remove(widget.id());
            }
            held.remove(widget.id());
        }
        if (!there) {
            focus = 0L;
        }
    }

    /** The app waits for its player, or stopped: Back is not its own to take. */
    void deaf() {
        listens = false;
    }

    /** What is written in the field {@code widget}: what was typed here, or what the app says. */
    String textOf(final UiWindowPayload.Widget widget) {
        return typed.getOrDefault(widget.id(), widget.text());
    }

    /** Whether a field takes what is typed. */
    boolean focused() {
        return focus != 0L;
    }

    boolean focused(final UiWindowPayload.Widget widget) {
        return widget.id() == focus;
    }

    void focus(final UiWindowPayload.Widget widget) {
        focus = widget.id();
        typed.putIfAbsent(widget.id(), widget.text());
    }

    /** What the slider {@code widget} is at: where a finger holds it, or what the app says. */
    int standing(final UiWindowPayload.Widget widget) {
        return held.getOrDefault(widget.id(), widget.number(1));
    }

    /** A finger draws the slider {@code widget} to {@code value}; the app hears of it once it goes up. */
    void slide(final UiWindowPayload.Widget widget, final int value, final boolean done) {
        held.put(widget.id(), value);
        if (done) {
            touch(widget.id(), "number", "", value, 0);
        }
    }

    /** The widget {@code widget} was touched: {@code kind} as a program's window is told it. */
    void touch(final long widget, final String kind, final String said, final int number, final int second) {
        runs.accept(new UiEventPayload(IHostAddress.NOWHERE, 0, 0L, widget, kind, said, number, second));
    }

    @Override
    public boolean type(final char letter) {
        final String now = typed.getOrDefault(focus, "");
        if (focus == 0L || now.length() >= UiWidgets.MOST_TEXT) {
            return false;
        }
        write(now + letter);
        return true;
    }

    @Override
    public boolean erase() {
        if (focus == 0L) {
            return false;
        }
        final String now = typed.getOrDefault(focus, "");
        if (!now.isEmpty()) {
            write(now.substring(0, now.length() - 1));
        }
        return true;
    }

    @Override
    public boolean enter() {
        if (focus == 0L) {
            return false;
        }
        touch(focus, "submit", typed.getOrDefault(focus, ""), 0, 0);
        focus = 0L;
        return true;
    }

    /** Back closes the page the app is on, which the app answers: from its first, by closing itself. */
    @Override
    public boolean back() {
        if (!listens) {
            return false;
        }
        touch(0L, "close", "", 0, 0);
        return true;
    }

    private void write(final String text) {
        typed.put(focus, text);
        touch(focus, "text", text, 0, 0);
    }
}
