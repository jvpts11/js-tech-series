/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.benchmark.BenchJob;
import dev.jstech.computers.benchmark.MortonFacts;
import dev.jstech.computers.benchmark.MortonIndex;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.benchmark.BenchActPayload;
import dev.jstech.computers.operation.payload.benchmark.BenchStatePayload;
import dev.jstech.core.gui.TextScreen;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * Morton SysInfo on MC-DOS: what the machine is, how many times an IMB PC XT, and that index run after run, so a clock
 * set in the firmware is seen to hold or to fall with the heat. F2 runs it again, F3 for an hour of the game's clock,
 * F5 prints it, F1 says how it is read and Esc gives the terminal back.
 */
@TextHolder
public final class MortonKeys implements TtyEditor.IKeys, BenchWindows.IBenchView {

    @Nullable
    private IHostAddress machine;
    @Nullable
    private BenchStatePayload state;
    private final Every ask = new Every(ASK_MS);
    private boolean help;
    private String said = "";

    private static final long ASK_MS = 500L;
    private static final TextKey NAME = TextKey.of("jsc.morton.title", "Morton SysInfo 4.0");
    private static final TextKey MAKER = TextKey.of("jsc.morton.maker", "Copyright 1987 Pete Morton Computing");
    private static final TextKey THIS = TextKey.of("jsc.morton.this_computer", "This computer");
    private static final TextKey OVER_TIME = TextKey.of("jsc.morton.over_time", "Heat, clock and time");
    private static final TextKey CLOCK = TextKey.of("jsc.morton.clock", "%s MHz");
    private static final TextKey CLOCK_SET = TextKey.of("jsc.morton.clock_set", "%s MHz, set in the firmware");
    private static final TextKey HOLDS = TextKey.of("jsc.morton.holds", "Index of the last %s runs. It holds. %s C.");
    private static final TextKey FALLS = TextKey.of("jsc.morton.falls",
            "Index of the last %s runs. It falls with the heat. %s C.");
    private static final TextKey RUNNING = TextKey.of("jsc.morton.running", "Run %s of %s. %s C.");
    private static final TextKey NEVER = TextKey.of("jsc.morton.never", "It was never measured. F2 does it.");
    private static final TextKey FELL = TextKey.of("jsc.morton.fell", "The system fell in the middle of the last run.");
    private static final TextKey F1 = TextKey.of("jsc.morton.key.help", "Help");
    private static final TextKey F2 = TextKey.of("jsc.morton.key.run", "Run again");
    private static final TextKey F3 = TextKey.of("jsc.morton.key.hour", "Run for an hour");
    private static final TextKey F5 = TextKey.of("jsc.morton.key.print", "Print");
    private static final TextKey ESC = TextKey.of("jsc.morton.key.leave", "Leave");
    private static final TextKey HELP_TITLE = TextKey.of("jsc.morton.help.title", "How it is read");
    private static final TextKey HELP_INDEX = TextKey.of("jsc.morton.help.index", "The computing index is how many"
            + " times faster than an IMB PC XT the processor is, beside three machines of about its day.");
    private static final TextKey HELP_GRAPH = TextKey.of("jsc.morton.help.graph", "The graph is the index of the last"
            + " hundred runs. It steps up where the clock was raised in the firmware, and sinks where the heat takes"
            + " the clock back.");
    private static final TextKey HELP_HOUR = TextKey.of("jsc.morton.help.hour", "F3 runs it for an hour of the clock"
            + " on the wall with the processor at its hardest: a clock that holds the hour holds.");
    private static final List<TextKey> HELP = List.of(HELP_INDEX, HELP_GRAPH, HELP_HOUR);
    private static final int LEAST_COLUMNS = 78;
    private static final int FACTS_TOP = 2;
    private static final int ROOMY_ROWS = 40;
    private static final int LABEL_W = 13;
    private static final int REFERENCES = 3;
    private static final double TENTHS = 10.0;
    /* How far under the best run of the same clock the last has to be for the heat to be what took it. */
    private static final double SINKS = 0.95;

    @Override
    public byte program() {
        return BenchActPayload.MORTON;
    }

    @Override
    public void take(final BenchStatePayload now) {
        this.state = now;
        if (!now.said().isEmpty()) {
            this.said = GameText.resolve(now.said());
        }
    }

    @Override
    public String status(final TtyEditor editor) {
        return "";
    }

    @Override
    public void opened(final TtyEditor editor, final boolean existed) {
        this.machine = editor.machine();
        this.send(BenchActPayload.LOOK, 0);
    }

    @Override
    public void closed(final TtyEditor editor) {
        if (this.machine != null) {
            BenchWindows.closed(this.machine, this);
        }
    }

    private void send(final byte action, final int number) {
        if (this.machine != null) {
            BenchWindows.ask(this.machine, this, action, number);
        }
    }

    @Override
    public boolean typed(final TtyEditor editor, final char c) {
        return true;
    }

    @Override
    public boolean key(final TtyEditor editor, final int key, final int modifiers) {
        this.said = "";
        if (this.help) {
            this.help = false;
            return true;
        }
        switch (key) {
            case GLFW.GLFW_KEY_F1 -> this.help = true;
            case GLFW.GLFW_KEY_F2 -> this.send(BenchActPayload.RUN, 0);
            case GLFW.GLFW_KEY_F3 -> this.send(BenchActPayload.RUN, 1);
            case GLFW.GLFW_KEY_F5 -> this.send(BenchActPayload.PRINT, 0);
            case GLFW.GLFW_KEY_ESCAPE -> {
                this.send(BenchActPayload.STOP, 0);
                editor.quit();
            }
            default -> {
                // Any other key is not one of this program's.
            }
        }
        return true;
    }

    @Override
    public TextScreen screen(final TtyEditor editor, final int columns, final int rows) {
        if (this.ask.due()) {
            this.send(BenchActPayload.LOOK, 0);
        }
        final int wide = Math.max(LEAST_COLUMNS, columns);
        final TextScreen screen = new TextScreen(columns, rows, TextScreen.WHITE, TextScreen.BLUE);
        screen.fill(0, 0, wide, 1, TextScreen.BLACK, TextScreen.CYAN);
        screen.put(1, 0, say(NAME), TextScreen.BLACK, TextScreen.CYAN);
        final String maker = say(MAKER);
        screen.put(wide - maker.length() - 1, 0, maker, TextScreen.BLACK, TextScreen.CYAN);
        final int half = wide / 2;
        // On a glass of many rows each fact has one of its own to breathe in.
        final int each = rows >= ROOMY_ROWS ? 2 : 1;
        final int facts = MortonFacts.LABELS.size() * each + 2;
        box(screen, 1, FACTS_TOP, half - 2, facts, say(THIS));
        box(screen, half, FACTS_TOP, wide - half - 1, facts, say(MortonFacts.INDEX));
        final int graph = FACTS_TOP + facts + each - 1;
        final int tall = Math.max(5, rows - 3 - graph);
        box(screen, 1, graph, wide - 2, tall, say(OVER_TIME));
        if (this.state != null) {
            this.facts(screen, half - 4, each);
            this.index(screen, half + 2, wide - half - 5, each);
            this.graph(screen, 2, graph + 1, wide - 4, tall - 2);
        }
        keys(screen, rows - 2);
        screen.put(1, rows - 1, this.said.isEmpty() ? "C:\\MORTON> si" : this.said, TextScreen.GREY, TextScreen.BLUE);
        if (this.help) {
            help(screen, wide, rows);
        }
        return screen;
    }

    private static void box(final TextScreen screen, final int x, final int y, final int w, final int h,
                            final String title) {
        screen.box(x, y, w, h, TextScreen.GREY, TextScreen.BLUE, true);
        final String framed = " " + title + " ";
        screen.put(x + (w - framed.length()) / 2, y, framed, TextScreen.WHITE, TextScreen.BLUE);
    }

    private void facts(final TextScreen screen, final int w, final int each) {
        for (int i = 0; i < Math.min(MortonFacts.LABELS.size(), this.state.facts().size()); i++) {
            final int y = FACTS_TOP + each + i * each;
            screen.put(3, y, say(MortonFacts.LABELS.get(i)), TextScreen.GREY, TextScreen.BLUE);
            screen.put(3 + LABEL_W, y, clip(GameText.resolve(this.state.facts().get(i)), w - LABEL_W),
                    TextScreen.YELLOW, TextScreen.BLUE);
        }
    }

    /* This computer's index and those of three of its day, a bar each, the longest across the whole box. */
    private void index(final TextScreen screen, final int x, final int w, final int each) {
        final List<Integer> runs = this.state.index();
        final int mine = runs.isEmpty() ? 0 : runs.getLast();
        final List<MortonIndex.Reference> all = new ArrayList<>();
        all.add(new MortonIndex.Reference(say(THIS), mine));
        all.addAll(MortonIndex.beside(Math.max(1, mine), REFERENCES));
        final int most = all.stream().mapToInt(MortonIndex.Reference::tenths).max().orElse(1);
        for (int i = 0; i < all.size(); i++) {
            final MortonIndex.Reference one = all.get(i);
            final int y = each > 1 ? FACTS_TOP + 2 + i * 4 : FACTS_TOP + 1 + i * 2 + (i > 0 ? 1 : 0);
            final int ink = i == 0 ? TextScreen.YELLOW : TextScreen.WHITE;
            final String figure = one.tenths() == 0 ? "-" : String.format(Locale.ROOT, "%.1f", one.tenths() / TENTHS);
            screen.put(x, y, clip(one.name(), w - figure.length() - 1), ink, TextScreen.BLUE);
            screen.put(x + w - figure.length(), y, figure, ink, TextScreen.BLUE);
            final int full = one.tenths() == 0 ? 0 : Math.max(1, (int) Math.round((double) one.tenths() * w / most));
            screen.put(x, y + 1, "█".repeat(full), i == 0 ? TextScreen.YELLOW : TextScreen.LIGHT_CYAN, TextScreen.BLUE);
            screen.put(x + full, y + 1, "░".repeat(w - full), TextScreen.LIGHT_BLUE, TextScreen.BLUE);
        }
    }

    /* The index run after run, two steps to a row, each stretch of one clock named under its line. */
    private void graph(final TextScreen screen, final int x, final int y, final int w, final int h) {
        final List<Integer> runs = this.state.index();
        final int rows = h - 1;
        final int left = x + 6;
        final int room = w - 8;
        final int most = round(runs.stream().mapToInt(Integer::intValue).max().orElse(400) * 5 / 4);
        for (int i = 0; i < rows; i++) {
            screen.put(left, y + i, "─".repeat(room), TextScreen.LIGHT_BLUE, TextScreen.BLUE);
            if (i % 2 == 0) {
                final String mark = BenchTexts.number(Math.round(most / TENTHS * (rows - i) / rows));
                screen.put(left - 1 - mark.length(), y + i, mark, TextScreen.GREY, TextScreen.BLUE);
            }
        }
        for (int i = 0; i < room && !runs.isEmpty(); i++) {
            final int value = runs.get(Math.min(runs.size() - 1, i * runs.size() / room));
            final int step = Math.clamp(Math.round((float) value * rows * 2 / most), 1, rows * 2);
            screen.put(left + i, y + rows - (step + 1) / 2, step % 2 == 0 ? "▀" : "▄", TextScreen.YELLOW,
                    TextScreen.BLUE);
        }
        this.clocks(screen, left, y, room, rows, most);
        final String words = this.words();
        screen.put(x + (w - words.length()) / 2, y + rows, clip(words, w), TextScreen.WHITE, TextScreen.BLUE);
    }

    /* The clock each stretch of runs was made at, under its line; a clock the heat is taking away goes unnamed. */
    private void clocks(final TextScreen screen, final int left, final int y, final int room, final int rows,
                        final int most) {
        final List<Integer> mhz = this.state.indexMhz();
        final int own = this.state.machine().setting().ownMhz();
        int from = 0;
        for (int i = 1; i <= mhz.size(); i++) {
            if (i < mhz.size() && Math.abs(mhz.get(i) - mhz.get(from)) * 50 <= mhz.get(from)) {
                continue;
            }
            final int clock = mhz.get(from);
            final String words = say(clock > own * 101 / 100 ? CLOCK_SET : CLOCK, clock);
            final int start = left + from * room / mhz.size();
            final int wide = left + i * room / mhz.size() - start;
            if (words.length() + 4 < wide) {
                final int value = this.state.index().get((from + i) / 2);
                final int under = Math.min(rows - 1, rows - value * rows / most + 1);
                screen.put(start + (wide - words.length()) / 2, y + under, words, TextScreen.LIGHT_CYAN,
                        TextScreen.BLUE);
            }
            from = i;
        }
    }

    private String words() {
        final int celsius = this.state.machine().setting().celsius();
        final BenchJob job = this.state.job();
        final List<Integer> runs = this.state.index();
        if (job.at(BenchJob.INDEX)) {
            return GameText.resolve(RUNNING.with(job.step() + 1, job.steps(), celsius));
        }
        if (this.state.fell()) {
            return say(FELL);
        }
        if (runs.isEmpty()) {
            return say(NEVER);
        }
        final boolean sinks = this.state.machine().clockPercent() < 100 || runs.getLast() < runs.stream().skip(
                Math.max(0, runs.size() - 10)).mapToInt(Integer::intValue).max().orElse(0) * SINKS;
        return GameText.resolve((sinks ? FALLS : HOLDS).with(runs.size(), celsius));
    }

    private static void keys(final TextScreen screen, final int y) {
        int at = 1;
        final String[] keys = {"F1", "F2", "F3", "F5", "Esc"};
        final TextKey[] words = {F1, F2, F3, F5, ESC};
        for (int i = 0; i < keys.length; i++) {
            final String said = say(words[i]);
            screen.put(at, y, keys[i], TextScreen.YELLOW, TextScreen.BLUE);
            screen.put(at + keys[i].length() + 1, y, said, TextScreen.WHITE, TextScreen.BLUE);
            at += keys[i].length() + said.length() + 5;
        }
    }

    private static void help(final TextScreen screen, final int columns, final int rows) {
        final int w = 60;
        final List<String> lines = new ArrayList<>();
        for (final TextKey one : HELP) {
            wrap(say(one), w - 4, lines);
            lines.add("");
        }
        final int h = lines.size() + 2;
        final int x = (columns - w) / 2;
        final int y = Math.max(1, (rows - h) / 2);
        screen.shadow(x, y, w, h, TextScreen.DARK_GREY, TextScreen.BLACK);
        screen.fill(x, y, w, h, TextScreen.BLACK, TextScreen.GREY);
        screen.box(x, y, w, h, TextScreen.BLACK, TextScreen.GREY, true);
        final String title = " " + say(HELP_TITLE) + " ";
        screen.put(x + (w - title.length()) / 2, y, title, TextScreen.BLACK, TextScreen.GREY);
        for (int i = 0; i < lines.size() - 1; i++) {
            screen.put(x + 2, y + 1 + i, lines.get(i), TextScreen.BLACK, TextScreen.GREY);
        }
    }

    private static void wrap(final String words, final int w, final List<String> out) {
        final StringBuilder line = new StringBuilder();
        for (final String word : words.split(" ")) {
            if (!line.isEmpty() && line.length() + 1 + word.length() > w) {
                out.add(line.toString());
                line.setLength(0);
            }
            line.append(line.isEmpty() ? "" : " ").append(word);
        }
        out.add(line.toString());
    }

    /* The next round figure over a value in tenths, for the top of the graph. */
    private static int round(final int tenths) {
        int step = 50;
        while (step * 8 < tenths) {
            step *= 2;
        }
        return Math.max(step, (tenths + step - 1) / step * step);
    }

    private static String say(final TextKey key, final Object... args) {
        return GameText.resolve(key.with(args));
    }

    private static String clip(final String words, final int room) {
        return words.length() <= room ? words : words.substring(0, Math.max(0, room - 2)) + "..";
    }
}
