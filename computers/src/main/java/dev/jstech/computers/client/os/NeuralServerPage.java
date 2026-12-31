/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.ai.CardReport;
import dev.jstech.computers.operation.payload.neural.MachineRow;
import dev.jstech.computers.operation.payload.neural.MachineRow.HeldRow;
import dev.jstech.computers.operation.payload.neural.NeuralStatePayload;
import dev.jstech.core.client.gui.component.Draw;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntConsumer;
import net.minecraft.Util;

/**
 * One machine that serves models, seen from above its cards: each card's memory filling from the bottom with the
 * models and the conversations with them, its work beside it, the list of what is on them and how hard they work.
 */
final class NeuralServerPage {

    private static final int PITCH = 49;
    private static final int CARD_GAP = 6;
    private static final int LEAST_CARD = 14;
    private static final int CARD_H = 92;
    private static final int LIST_W = 246;
    private static final int LIST_H = 118;
    private static final int ROW_H = 16;
    private static final int FIRST_ROW = 18;
    private static final int GRAPH_H = 50;
    private static final long MB = 1L << 20;

    private NeuralServerPage() {
    }

    /** What stands on the cards of {@code machine}, in the order it is held, with the colour each is drawn in. */
    static List<Part> parts(final MachineRow machine, final int fallback) {
        final List<Part> out = new ArrayList<>();
        final Map<String, Integer> talks = new HashMap<>();
        for (final HeldRow row : machine.held()) {
            final int model = NeuralLook.strong(row.tile(), fallback);
            out.add(new Part(row, switch (row.kind()) {
                case HeldRow.TALK -> NeuralLook.tone(model, talks.merge(row.id(), 1, Integer::sum) - 1);
                case HeldRow.WINDOW -> NeuralLook.tone(model, 1);
                default -> model;
            }));
        }
        return out;
    }

    /**
     * How a page's list scrolls.
     *
     * @param at   how far it went
     * @param most told how far it may
     * @param to   told where its bar was dragged
     */
    record Scroll(int at, IntConsumer most, IntConsumer to) {
    }

    /** Draws the page. */
    static void draw(final PagePen pen, final NeuralManagerApp.Colours c, final NeuralStatePayload.ServerRow server,
                     final Runnable toAll, final Scroll scroll, final int x, final int y, final int w, final int h) {
        final MachineRow machine = server.machine();
        pen.headline(server.name(), x, y - 1, pen.ink());
        final String all = PagePen.say(NeuralManagerTexts.SERVERS);
        pen.smallTo(all, x + w - 4, y, c.accent());
        pen.spot("servers.all", x + w - 8 - pen.smallW(all), y - 3, pen.smallW(all) + 8, 13, toAll);
        final boolean cards = machine.own() > 0;
        final long room = cards ? machine.vram() : machine.memory();
        pen.small(pen.cut(PagePen.say(!cards ? NeuralManagerTexts.NO_CARDS_ROOM.with(NeuralLook.size(room))
                : machine.cardsMb().size() > 1 ? NeuralManagerTexts.CARDS_AS_ONE.with(machine.cards(),
                NeuralLook.size(room)) : NeuralManagerTexts.CARDS_ROOM.with(machine.cards(), NeuralLook.size(room))),
                w - 4), x, y + 14, pen.dim());
        final List<Part> parts = parts(machine, c.accent());
        cards(pen, c, server, parts, x, y + 27, w);
        final int below = y + 27 + CARD_H + 12;
        final int tall = Math.max(LIST_H, Math.min(y + h - below - 16, FIRST_ROW + parts.size() * ROW_H + 6));
        final int listW = Math.min(LIST_W, w * 5 / 8);
        list(pen, c, machine, parts, room, scroll, x, below, listW, tall);
        work(pen, c, machine, true, x + listW + CARD_GAP, below, w - listW - CARD_GAP - 4, tall);
        if (below + tall + 14 <= y + h) {
            pen.small(pen.cut(PagePen.say(NeuralManagerTexts.TALKS_GROW), w), x, below + tall + 6, pen.dim());
        }
    }

    /** The card of how hard the machine works: the last two minutes drawn, and what it makes, draws and runs at. */
    static int work(final PagePen pen, final NeuralManagerApp.Colours c, final MachineRow machine, final boolean server,
                    final int x, final int y, final int w, final int h) {
        pen.card(x, y, w, h);
        pen.strong(PagePen.say(NeuralManagerTexts.WORK), x + 7, y + 5, pen.ink());
        final String load = machine.load() + "%";
        pen.figure(load, x + w - 7 - Math.round(pen.font().width(load) * 1.5F), y + 4, 1.5F, c.accent());
        final int graph = y + 22;
        for (int i = 0; i < 3; i++) {
            pen.fill(x + 7, graph + GRAPH_H * i / 3, w - 14, 1, c.tint());
        }
        pen.area(x + 7, graph, w - 14, GRAPH_H, machine.work().stream().mapToInt(Integer::intValue).toArray(), 100,
                c.accent());
        final String[][] lines = {
            {PagePen.say(NeuralManagerTexts.TOKENS_A_SECOND), NeuralLook.count(machine.tokens())},
            {PagePen.say(NeuralManagerTexts.POWER), NeuralLook.power(machine.watts())},
            {PagePen.say(server ? NeuralManagerTexts.HOTTEST : NeuralManagerTexts.CARD),
                machine.celsius() < 0 ? "-" : machine.celsius() + " C"}};
        for (int i = 0; i < lines.length; i++) {
            pen.small(lines[i][0], x + 7, y + 79 + i * 12, pen.dim());
            pen.smallTo(lines[i][1], x + w - 7, y + 79 + i * 12, pen.ink());
        }
        return y + 79 + lines.length * 12;
    }

    /* Its cards in a row, one after another in the pool their memory is; a machine with none, its memory as one. */
    private static void cards(final PagePen pen, final NeuralManagerApp.Colours c,
                              final NeuralStatePayload.ServerRow server, final List<Part> parts, final int x,
                              final int y, final int w) {
        final MachineRow machine = server.machine();
        final boolean none = machine.own() == 0;
        final int count = none ? 1 : machine.own();
        final int pitch = none ? w : Math.min(PITCH, (w - 4 + CARD_GAP) / count);
        final int wide = Math.max(LEAST_CARD, pitch - CARD_GAP);
        long before = 0L;
        for (int i = 0; i < machine.first(); i++) {
            before += machine.cardsMb().get(i) * MB;
        }
        for (int i = 0; i < count; i++) {
            final long room = none ? Math.max(1L, machine.memory()) : machine.cardsMb().get(machine.first() + i) * MB;
            final int cx = x + i * pitch;
            final boolean held = holds(parts, none, before, room);
            card(pen, c, parts, none, before, room, held ? busy(machine, i) : 0, cx, y, wide);
            if (!none) {
                pen.smallMid(Integer.toString(i), cx + wide / 2, y + CARD_H + 2, pen.dim());
            }
            before += room;
        }
    }

    /* One card: its memory filling from the bottom, and its work as a row of lights at its side. */
    private static void card(final PagePen pen, final NeuralManagerApp.Colours c, final List<Part> parts,
                             final boolean memory, final long from, final long room, final int busy, final int x,
                             final int y, final int w) {
        pen.fill(x, y, w, CARD_H, c.cardEdge());
        pen.fill(x + 1, y + 1, w - 2, CARD_H - 2, c.cardBack());
        final int left = x + 3;
        final int top = y + 3;
        final int wide = w - 11;
        final int tall = CARD_H - 6;
        pen.fill(left, top, wide, tall, c.cardRoom());
        for (int i = 1; i < 4; i++) {
            pen.fill(left, top + tall * i / 4, wide, 1, c.cardLine());
        }
        long at = 0L;
        for (final Part part : parts) {
            final long bytes = memory ? part.row().memory() : part.row().vram();
            final long start = Math.max(at, from) - from;
            final long end = Math.min(at + bytes, from + room) - from;
            at += bytes;
            if (end <= start) {
                continue;
            }
            final int high = top + tall - (int) Math.round((double) end * tall / room);
            final int low = top + tall - (int) Math.round((double) start * tall / room);
            final int deep = Math.max(1, low - high);
            pen.fill(left, high, wide, deep, part.colour());
            if (part.row().kind() == HeldRow.TALK) {
                pen.fill(left, high, wide, 1, c.ground());
                for (int k = 0; k < deep / 3 && wide > 12; k++) {
                    pen.fill(left + 2, high + 2 + k * 3, wide - 4 - k * 5 % 9, 1, NeuralLook.tone(part.colour(), 1));
                }
            } else if (part.row().kind() == HeldRow.LOADING) {
                pen.fill(left, high, wide, Math.min(deep, 2), c.ground());
            }
        }
        pen.fill(x + w - 6, top, 3, tall, c.cardEdge());
        for (int k = 0; k < Math.round(busy * tall / 300.0F); k++) {
            pen.fill(x + w - 6, top + tall - 2 - k * 3, 3, 2, k * 3 < tall * 7 / 10 ? c.lit() : c.warm());
        }
    }

    /* What is on them, a line each: its colour, what it is, whose it is or how it comes, and how much it takes. */
    private static void list(final PagePen pen, final NeuralManagerApp.Colours c, final MachineRow machine,
                             final List<Part> parts, final long room, final Scroll scroll, final int x, final int y,
                             final int w, final int h) {
        pen.card(x, y, w, h);
        pen.strong(PagePen.say(machine.own() > 0 ? NeuralManagerTexts.ON_THE_CARDS : NeuralManagerTexts.IN_ITS_MEMORY),
                x + 7, y + 5, pen.ink());
        final long used = (machine.own() > 0 ? machine.onCards() : machine.inMemory()) + machine.screens();
        pen.smallTo(PagePen.say(NeuralManagerTexts.OF_LOADED.with(NeuralLook.size(used), NeuralLook.size(room))),
                x + w - 7, y + 5, pen.dim());
        if (parts.isEmpty()) {
            pen.wrap(PagePen.say(NeuralManagerTexts.NOTHING_ON_CARDS), x + 7, y + FIRST_ROW, w - 14, pen.dim());
            scroll.most().accept(0);
            return;
        }
        int whole = 0;
        for (final Part part : parts) {
            whole += part.row().kind() == HeldRow.LOADING ? 2 * ROW_H : ROW_H;
        }
        final int shown = h - FIRST_ROW - 4;
        scroll.most().accept(Math.max(0, whole - shown));
        Draw.pushScissor(pen.graphics(), x + 1, y + FIRST_ROW - 2, x + w - 1, y + FIRST_ROW + shown + 2);
        int at = y + FIRST_ROW - scroll.at();
        for (final Part part : parts) {
            row(pen, c, part, x, at, w);
            at += part.row().kind() == HeldRow.LOADING ? 2 * ROW_H : ROW_H;
        }
        Draw.popScissor(pen.graphics());
        if (whole > shown) {
            pen.scrolled(x + w - 4, y + FIRST_ROW, shown, scroll.at(), whole, shown, scroll.to());
        }
    }

    private static void row(final PagePen pen, final NeuralManagerApp.Colours c, final Part part, final int x,
                            final int y, final int w) {
        final HeldRow row = part.row();
        final boolean talk = row.kind() == HeldRow.TALK;
        pen.fill(x + 7, y, 9, 9, row.waits() ? c.quiet() : part.colour());
        if (talk) {
            pen.glyph(NeuralLook.TALK, x + 8, y + 1, c.ground());
        }
        final String size = row.kind() == HeldRow.CAST ? NeuralLook.count(row.tokens())
                : NeuralLook.size(row.vram() + row.memory());
        final int names = Math.min(w * 2 / 5, 84);
        pen.small(pen.cut(row.name(), names - 21), x + 21, y + 1, pen.ink());
        pen.small(pen.cut(PagePen.say(switch (row.kind()) {
            case HeldRow.TALK -> row.waits() ? NeuralManagerTexts.TALK_WAITS.with(NeuralLook.tokens(row.tokens()))
                    : NeuralManagerTexts.TALK_OF.with(NeuralLook.tokens(row.tokens()), row.holder());
            case HeldRow.WINDOW -> NeuralManagerTexts.READY_WINDOW.text();
            case HeldRow.LOADING -> NeuralManagerTexts.COMING.text();
            case HeldRow.CAST -> NeuralManagerTexts.CAST_IN.text();
            default -> row.memory() > 0L ? NeuralManagerTexts.WEIGHTS_SPILLED.with(NeuralLook.size(row.memory()))
                    : NeuralManagerTexts.WEIGHTS.text();
        }), w - names - 16 - pen.smallW(size)), x + names, y + 1, row.waits() || row.memory() > 0L ? c.amber()
                : pen.dim());
        pen.smallTo(size, x + w - 7, y + 1, pen.ink());
        if (row.kind() == HeldRow.LOADING) {
            final int bar = w - 28;
            pen.fill(x + 21, y + ROW_H, bar, 4, c.tint());
            pen.fill(x + 21, y + ROW_H, (int) (bar * (row.vram() + row.memory()) / Math.max(1L, row.full())), 4,
                    part.colour());
            final String left = PagePen.say(NeuralManagerTexts.TO_GO.with(NeuralLook.lasts(row.ticks())));
            pen.small(pen.cut(PagePen.say(NeuralManagerTexts.READ_AT.with(NeuralLook.size(row.tokens() * MB),
                    row.holder())), bar - pen.smallW(left) - 6), x + 21, y + ROW_H + 7, pen.dim());
            pen.smallTo(left, x + w - 7, y + ROW_H + 7, pen.ink());
        }
    }

    private static boolean holds(final List<Part> parts, final boolean memory, final long from, final long room) {
        long at = 0L;
        for (final Part part : parts) {
            final long bytes = memory ? part.row().memory() : part.row().vram();
            if (bytes > 0L && at < from + room && at + bytes > from) {
                return true;
            }
            at += bytes;
        }
        return false;
    }

    /* How hard one card works, a little off the machine's own figure as its driver says it. */
    private static int busy(final MachineRow machine, final int card) {
        return CardReport.workOf(machine.load(), card, Util.getMillis() / 700L);
    }

    /** One thing on the cards and the colour it is drawn in. */
    record Part(HeldRow row, int colour) {
    }
}
