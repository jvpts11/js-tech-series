/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.operation.payload.neural.MachineRow;
import dev.jstech.computers.operation.payload.neural.MachineRow.HeldRow;
import dev.jstech.computers.operation.payload.neural.NeuralStatePayload;
import dev.jstech.core.client.gui.component.Draw;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.IntConsumer;

/**
 * The computer's own page: its video memory as one bar of all that shares it, the conversations its models hold the
 * thread of and which of them wait, and how hard it works. A computer with no card shows its system memory instead.
 */
final class NeuralPcPage {

    private static final int GAP = 6;
    private static final int BAR_CARD_H = 66;
    private static final int BAR_H = 26;
    private static final int LIST_W = 246;
    private static final int LIST_H = 142;
    private static final int ROW_H = 22;
    private static final int FIRST_ROW = 19;
    private static final int NOTE_H = 33;
    /* How wide a stretch of the bar must be to be named under it. */
    private static final int NAMED = 24;
    private static final int NAME_GAP = 8;

    private NeuralPcPage() {
    }

    /**
     * Draws the page; {@code unload} is handed the id and the name of a model to let go, {@code load} opens the choice
     * of one to load here.
     */
    static void draw(final PagePen pen, final NeuralManagerApp.Colours c, final NeuralStatePayload.PcRow pc,
                     final BiConsumer<String, String> unload, final Runnable load,
                     final NeuralServerPage.Scroll scroll, final int x, final int y, final int w, final int h) {
        final MachineRow machine = pc.machine();
        pen.headline(PagePen.say(NeuralManagerTexts.THIS_PC), x, y - 1, pen.ink());
        pen.small(pen.cut(facts(pc), w - 4), x, y + 14, pen.dim());
        final List<NeuralServerPage.Part> parts = NeuralServerPage.parts(machine, c.accent());
        bar(pen, c, machine, parts, x, y + 28, w - 4);
        final int top = y + 28 + BAR_CARD_H + GAP;
        final int tall = Math.max(LIST_H, y + h - top - 16);
        final int listW = Math.min(LIST_W, w * 5 / 8);
        talks(pen, c, parts, scroll, x, top, listW, tall);
        final int workX = x + listW + GAP;
        final int workW = w - 4 - listW - GAP;
        NeuralServerPage.work(pen, c, machine, false, workX, top, workW, tall);
        buttons(pen, machine, unload, load, workX + 7, top + tall - 20, workW - 14);
        pen.small(pen.cut(PagePen.say(NeuralManagerTexts.UNLOADING_KEEPS), w), x, top + tall + 6, pen.dim());
    }

    /* What it runs models with: its card and the memory on it, its neural processor, the model cast in its HX1. */
    private static String facts(final NeuralStatePayload.PcRow pc) {
        final List<String> out = new ArrayList<>();
        final MachineRow machine = pc.machine();
        if (machine.own() > 0) {
            out.add(PagePen.say(NeuralManagerTexts.CARDS_ROOM.with(machine.cards(),
                    NeuralLook.size(machine.vram()))));
        } else {
            out.add(PagePen.say(NeuralManagerTexts.NO_CARDS_ROOM.with(NeuralLook.size(machine.memory()))));
        }
        if (pc.npuTops() > 0) {
            out.add(PagePen.say(NeuralManagerTexts.NPU_OF.with(pc.npuTops())));
        }
        if (!pc.hx1().isEmpty()) {
            out.add(PagePen.say(NeuralManagerTexts.HX1_WITH.with(pc.hx1())));
        }
        return String.join("; ", out);
    }

    /* One bar of all that shares the memory, from the left: what is on the screen, the models, their conversations. */
    private static void bar(final PagePen pen, final NeuralManagerApp.Colours c, final MachineRow machine,
                            final List<NeuralServerPage.Part> parts, final int x, final int y, final int w) {
        final boolean cards = machine.own() > 0;
        final long room = Math.max(1L, cards ? machine.vram() : machine.memory());
        pen.card(x, y, w, BAR_CARD_H);
        pen.strong(PagePen.say(cards ? NeuralManagerTexts.VIDEO_MEMORY : NeuralManagerTexts.SYSTEM_MEMORY), x + 7, y + 5,
                pen.ink());
        final long used = cards ? machine.screens() + machine.onCards() : machine.inMemory();
        pen.smallTo(PagePen.say(NeuralManagerTexts.OF_LOADED.with(NeuralLook.size(used), NeuralLook.size(room))),
                x + w - 7, y + 5, pen.ink());
        final int left = x + 7;
        final int top = y + 19;
        final int wide = w - 14;
        final List<Named> names = new ArrayList<>();
        pen.fill(left, top, wide, BAR_H, c.cardRoom());
        long at = 0L;
        if (cards && machine.screens() > 0L) {
            at = machine.screens();
            piece(pen, c, left, top, Math.max(1, at(at, room, wide)), c.screens());
            names.add(new Named(left, PagePen.say(NeuralManagerTexts.WINDOWS)));
        }
        int talks = 0;
        long talking = 0L;
        int talksFrom = 0;
        for (final NeuralServerPage.Part part : parts) {
            final HeldRow row = part.row();
            final long bytes = cards ? row.vram() : row.memory();
            if (bytes <= 0L) {
                continue;
            }
            final int from = at(at, room, wide);
            at += bytes;
            final int width = Math.max(1, at(at, room, wide) - from);
            piece(pen, c, left + from, top, width, part.colour());
            if (row.kind() == HeldRow.TALK) {
                for (int k = 0; k < 6 && width > 12; k++) {
                    pen.fill(left + from + 3, top + 4 + k * 3, width - 7 - k * 7 % 11, 1,
                            NeuralLook.tone(part.colour(), 1));
                }
                talksFrom = talks == 0 ? names.size() : talksFrom;
                if (talks == 0) {
                    names.add(new Named(left + from, ""));
                }
                talks++;
                talking += bytes;
            } else if (row.kind() != HeldRow.WINDOW) {
                names.add(new Named(left + from, PagePen.say(NeuralManagerTexts.NAMED_SIZE.with(row.name(),
                        NeuralLook.size(bytes)))));
            }
        }
        if (talks > 0) {
            // The conversations of every model are named once, where the first of them stands.
            final String size = NeuralLook.size(talking);
            names.set(talksFrom, new Named(names.get(talksFrom).x(), PagePen.say(talks == 1
                    ? NeuralManagerTexts.ONE_TALK.with(size) : NeuralManagerTexts.SOME_TALKS.with(talks, size))));
        }
        final String free = PagePen.say(NeuralManagerTexts.SIZE_FREE.with(NeuralLook.size(Math.max(0L, room - used))));
        pen.smallTo(free, left + wide, top + BAR_H + 4, c.green());
        names(pen, names, left + wide - pen.smallW(free) - NAME_GAP, top + BAR_H + 4);
    }

    /* The names under the bar, each where its stretch begins or after the one before it, cut to the room it has. */
    private static void names(final PagePen pen, final List<Named> names, final int right, final int y) {
        int end = 0;
        for (int i = 0; i < names.size(); i++) {
            final int from = Math.max(names.get(i).x(), end);
            final int words = pen.smallW(names.get(i).words());
            // One that needs more than its own stretch takes it from the next, which begins after it.
            final int room = right - from;
            if (room < NAMED) {
                return;
            }
            pen.small(pen.cut(names.get(i).words(), room), from, y, pen.dim());
            end = from + Math.min(words, room) + NAME_GAP;
        }
    }

    private static void piece(final PagePen pen, final NeuralManagerApp.Colours c, final int x, final int y,
                              final int w, final int colour) {
        pen.fill(x, y, w, BAR_H, colour);
        pen.fill(x + w - 1, y, w > 2 ? 1 : 0, BAR_H, c.ground());
    }

    private static int at(final long bytes, final long room, final int wide) {
        return (int) Math.round((double) Math.min(bytes, room) * wide / room);
    }

    /* The conversations, a line each: the one being answered lit, then how long each was left alone, or waits. */
    private static void talks(final PagePen pen, final NeuralManagerApp.Colours c,
                              final List<NeuralServerPage.Part> parts, final NeuralServerPage.Scroll scroll,
                              final int x, final int y, final int w, final int h) {
        pen.card(x, y, w, h);
        pen.strong(PagePen.say(NeuralManagerTexts.CONVERSATIONS), x + 7, y + 5, pen.ink());
        final List<NeuralServerPage.Part> talks = parts.stream().filter(part -> part.row().kind() == HeldRow.TALK)
                .toList();
        final int noteY = y + h - NOTE_H;
        pen.fill(x + 7, noteY, w - 14, 1, pen.line());
        pen.wrap(PagePen.say(NeuralManagerTexts.WHEN_FULL), x + 7, noteY + 5, w - 12, pen.dim());
        if (talks.isEmpty()) {
            pen.wrap(PagePen.say(NeuralManagerTexts.NO_TALKS), x + 7, y + FIRST_ROW, w - 14, pen.dim());
            scroll.most().accept(0);
            return;
        }
        final int shown = noteY - y - FIRST_ROW;
        final int whole = talks.size() * ROW_H;
        scroll.most().accept(Math.max(0, whole - shown));
        Draw.pushScissor(pen.graphics(), x + 1, y + FIRST_ROW - 2, x + w - 1, noteY - 1);
        int at = y + FIRST_ROW - scroll.at();
        for (final NeuralServerPage.Part part : talks) {
            final HeldRow row = part.row();
            final boolean now = row.ticks() == 0L && !row.waits();
            if (now) {
                pen.fill(x + 1, at - 2, w - 2, ROW_H - 1, c.tint());
            }
            pen.fill(x + 7, at + 1, 11, 14, row.waits() ? c.quiet() : part.colour());
            pen.glyph(NeuralLook.TALK, x + 9, at + 5, c.ground());
            final String when = NeuralLook.when(row);
            final int whenX = x + w * 3 / 4;
            pen.small(pen.cut(row.name(), row.waits() ? w - 90 : whenX - pen.smallW(when) - x - 30), x + 24, at,
                    pen.ink());
            pen.small(NeuralLook.tokens(row.tokens()), x + 24, at + 9, pen.dim());
            pen.smallTo(when, whenX, at + (row.waits() ? 9 : 5), row.waits() ? c.amber() : now ? c.green() : pen.dim());
            pen.smallTo(NeuralLook.size(row.vram() + row.memory()), x + w - 7, at + 5, pen.ink());
            at += ROW_H;
        }
        Draw.popScissor(pen.graphics());
        if (whole > shown) {
            pen.scrolled(x + w - 4, y + FIRST_ROW, shown, scroll.at(), whole, shown, scroll.to());
        }
    }

    /* Unload for the model loaded last, by its name, and Load. */
    private static void buttons(final PagePen pen, final MachineRow machine, final BiConsumer<String, String> unload,
                                final Runnable load, final int x, final int y, final int w) {
        HeldRow last = null;
        for (final HeldRow row : machine.held()) {
            last = row.kind() == HeldRow.WEIGHTS ? row : last;
        }
        final String open = PagePen.say(NeuralManagerTexts.LOAD_ASK);
        if (last == null) {
            pen.button("pc.load", x, y, w, open, false, load);
            return;
        }
        final HeldRow model = last;
        final int half = Math.max(w / 2, Math.min(w - pen.smallW(open) - 14, pen.smallW(PagePen.say(
                NeuralManagerTexts.UNLOAD_ONE.with(model.name()))) + 10));
        pen.button("pc.unload", x, y, half - 2, PagePen.say(NeuralManagerTexts.UNLOAD_ONE.with(model.name())), false,
                () -> unload.accept(model.id(), model.name()));
        pen.button("pc.load", x + half + 3, y, w - half - 3, open, false, load);
    }

    /** What a stretch of the bar is called, and where the stretch begins. */
    private record Named(int x, String words) {
    }
}
