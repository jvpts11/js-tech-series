/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.ai.CardReport;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.program.tty.ITtyProcess;
import dev.jstech.computers.program.tty.ITtySink;
import dev.jstech.computers.program.tty.TtyQuestion;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import org.jetbrains.annotations.Nullable;

/**
 * {@code envya-smi}, the System Management Interface Envya's driver brings (computers/docs/design/ai.md): every card's
 * heat, watts, memory and work, then what is on them, the models and the conversations with them. {@code -l} and a
 * number of seconds says it again every so many, until Ctrl+C.
 */
@TextHolder
public final class EnvyaSmiCommand implements ICliCommand {

    /** The driver's version, and that of the compute it speaks. */
    static final String DRIVER = "610.42";
    static final String COMPUTE = "Espresso 14.2";
    private static final TextKey SUMMARY = TextKey.of("jsc.cli.envya_smi.summary",
            "the graphics cards: their heat, watts, memory and work");
    private static final TextKey ABOUT = TextKey.of("jsc.cli.envya_smi.about", "Comes with the driver of an Envya card."
            + " Shows how hot each card runs, what it draws, how much of its memory is taken and how hard it works;"
            + " then what is on the cards: the models loaded, each conversation with them by how long it has grown,"
            + " and the monitors and windows.");
    private static final TextKey EXAMPLE = TextKey.of("jsc.cli.envya_smi.example", "the cards, once");
    private static final TextKey EXAMPLE_LOOP = TextKey.of("jsc.cli.envya_smi.example.loop", "again every second");
    private static final TextKey NAME = TextKey.of("jsc.cli.envya_smi.col.name", "Name");
    private static final TextKey HEAT = TextKey.of("jsc.cli.envya_smi.col.temp", "Temp");
    private static final TextKey POWER = TextKey.of("jsc.cli.envya_smi.col.power", "Power");
    private static final TextKey MEMORY = TextKey.of("jsc.cli.envya_smi.col.memory", "Memory");
    private static final TextKey WORK = TextKey.of("jsc.cli.envya_smi.col.work", "Work");
    private static final TextKey ON_THE_CARDS = TextKey.of("jsc.cli.envya_smi.on_the_cards", "On the cards");
    private static final TextKey MODEL = TextKey.of("jsc.cli.envya_smi.kind.model", "model");
    private static final TextKey TALK = TextKey.of("jsc.cli.envya_smi.kind.talk", "talk");
    private static final TextKey SCREEN = TextKey.of("jsc.cli.envya_smi.kind.screen", "screen");
    private static final TextKey WEIGHTS = TextKey.of("jsc.cli.envya_smi.weights", "weights");
    private static final TextKey LOADING = TextKey.of("jsc.cli.envya_smi.loading", "coming off the drive");
    private static final TextKey SCREENS = TextKey.of("jsc.cli.envya_smi.screens", "Monitors and windows");
    private static final TextKey TALK_OF = TextKey.of("jsc.cli.envya_smi.talk_of", "%s, %s tokens");
    private static final TextKey AS_ONE = TextKey.of("jsc.cli.envya_smi.as_one", "as one, %s, %s tokens a second");
    private static final TextKey IN_ALL = TextKey.of("jsc.cli.envya_smi.in_all", "%s, %s tokens a second");
    private static final TextKey KEEPS = TextKey.of("jsc.cli.envya_smi.keeps", "envya-smi -l 1 keeps it on the screen");
    private static final TextKey NOTHING = TextKey.of("jsc.cli.envya_smi.nothing", "nothing on them");
    private static final TextKey USAGE = TextKey.of("jsc.cli.envya_smi.usage", "envya-smi [-l <seconds>]");
    private static final int WIDEST = 80;
    private static final int LEAST = 66;
    private static final int NAME_FROM = 7;
    /* The room the second box's title has before the rule after it, whatever language it is in. */
    private static final int TITLE_W = 17;
    private static final int GREEN_CELLS = 9;
    private static final int MOST_SECONDS = 3_600;
    private static final int HOT = 65;
    private static final long MB_PER_GB = 1_024L;

    @Override
    public CommandScope scope() {
        return CommandScope.on(Platform.FRAMES, Platform.LINUX, Platform.FREEBSD, Platform.SOLARIX)
                .needing(CommandScope.Need.ENVYA_CARD);
    }

    @Override
    public String name() {
        return "envya-smi";
    }

    @Override
    public CommandGroup group() {
        return CommandGroup.MACHINE;
    }

    @Override
    public Text summary() {
        return SUMMARY.text();
    }

    @Override
    public List<Text> description() {
        return List.of(ABOUT.text());
    }

    @Override
    public List<Example> examples() {
        return List.of(new Example("envya-smi", EXAMPLE), new Example("envya-smi -l 1", EXAMPLE_LOOP));
    }

    @Override
    public void run(final CliContext ctx) {
        final int width = ctx.out().width();
        if (!ctx.hasArgs()) {
            lines(ctx.computer().graphicsCards(), width, true).forEach(ctx.out()::line);
            return;
        }
        final int seconds = ctx.argCount() == 2 && (ctx.arg(0).equals("-l") || ctx.arg(0).equals("--loop"))
                ? seconds(ctx.arg(1)) : ctx.argCount() == 1 && ctx.arg(0).startsWith("--loop=")
                ? seconds(ctx.arg(0).substring("--loop=".length())) : 0;
        if (seconds <= 0) {
            ctx.out().error(USAGE);
            return;
        }
        ctx.out().start(new Loop(() -> lines(ctx.computer().graphicsCards(), width, false), seconds));
    }

    /** What it prints of {@code report} on a terminal {@code width} cells wide. */
    static List<CliLine> lines(final CardReport report, final int width, final boolean once) {
        final int wide = Math.clamp(width <= 0 ? WIDEST : width, LEAST, WIDEST);
        final Columns columns = Columns.of(report.cards(), wide);
        final List<CliLine> out = new ArrayList<>();
        out.add(new Row().put("┌─ ", CliStyle.DIM).put("ENVYA-SMI " + DRIVER + " ", CliStyle.GREEN)
                .rule(wide - COMPUTE.length() - 4).put(" " + COMPUTE + " ─┐", CliStyle.DIM).done());
        out.add(boxed(wide, new Row().at(2).put("GPU", CliStyle.DIM).at(NAME_FROM).put(NAME).at(columns.heat()).put(HEAT)
                .at(columns.power()).put(POWER).at(columns.memory()).put(MEMORY).at(wide - 6).put(WORK)));
        for (int i = 0; i < report.cards().size(); i++) {
            out.add(card(report.cards().get(i), i, wide, columns));
        }
        out.add(boxed(wide, new Row()));
        final String power = report.watts() < 1_000 ? report.watts() + " W"
                : String.format(Locale.ROOT, "%.1f kW", report.watts() / 1_000.0);
        out.add(boxed(wide, new Row().at(2).put(size(report.usedMb(), report.totalMb()), CliStyle.BRIGHT).put("  ",
                CliStyle.PLAIN).put((report.joined() ? AS_ONE : IN_ALL).with(power, CliText.group(report.tokens())))));
        out.add(new Row().put("└", CliStyle.DIM).rule(wide - 1).put("┘", CliStyle.DIM).done());
        out.add(CliLine.plain(""));
        out.add(new Row().put("┌─ ", CliStyle.DIM).put(ON_THE_CARDS.text(), CliStyle.GREEN).at(TITLE_W)
                .rule(wide - 1).put("┐", CliStyle.DIM).done());
        if (report.held().isEmpty()) {
            out.add(boxed(wide, new Row().at(3).put(NOTHING)));
        }
        report.held().forEach(held -> out.add(held(held, wide)));
        if (once) {
            out.add(boxed(wide, new Row().at(3).put(KEEPS)));
        }
        out.add(new Row().put("└", CliStyle.DIM).rule(wide - 1).put("┘", CliStyle.DIM).done());
        return out;
    }

    private static CliLine card(final CardReport.Card card, final int index, final int wide, final Columns columns) {
        final int bar = Math.max(0, wide - 8 - columns.bar());
        final Row row = new Row().at(3).put(Integer.toString(index), CliStyle.PLAIN).at(NAME_FROM)
                .put(CliText.pad(card.name(), columns.heat() - 1 - NAME_FROM), CliStyle.PLAIN).at(columns.heat())
                .put(card.celsius() + " C", card.celsius() > HOT ? CliStyle.YELLOW : CliStyle.PLAIN)
                .at(columns.power()).put(CliText.padLeft(watts(card), columns.memory() - 2 - columns.power()),
                        CliStyle.PLAIN)
                .at(columns.memory()).put(CliText.padLeft(size(card.usedMb(), card.totalMb()),
                        columns.bar() - 2 - columns.memory()), CliStyle.PLAIN);
        final int lit = Math.round(card.percent() * bar / 100.0F);
        final int green = Math.min(lit, GREEN_CELLS * bar / 12);
        if (bar > 0) {
            row.at(columns.bar()).put("■".repeat(green), CliStyle.OK).put("■".repeat(lit - green), CliStyle.YELLOW)
                    .put("─".repeat(bar - lit), CliStyle.DIM);
        }
        return boxed(wide, row.at(wide - 7).put(CliText.padLeft(card.percent() + "%", 5), CliStyle.PLAIN));
    }

    private static CliLine held(final CardReport.Held held, final int wide) {
        final boolean talk = held.kind() == CardReport.Kind.TALK;
        final boolean screen = held.kind() == CardReport.Kind.SCREEN;
        final Row row = new Row().at(3).put(CliText.pad(held.cards().stream().map(String::valueOf)
                .collect(Collectors.joining(",")), 7), CliStyle.PLAIN).at(11).put((talk ? TALK : screen ? SCREEN : MODEL)
                .text(), talk ? CliStyle.PURPLE : screen ? CliStyle.CYAN : CliStyle.BLUE).at(19);
        if (screen) {
            row.put(SCREENS.text(), CliStyle.PLAIN);
        } else {
            row.put(CliText.pad(held.name(), 17), CliStyle.PLAIN).at(37).put(talk ? TALK_OF.with(held.who(),
                    shortly(held.tokens())) : (held.kind() == CardReport.Kind.LOADING ? LOADING : WEIGHTS).text());
        }
        final String size = held.mb() < MB_PER_GB ? held.mb() + " MB" : figure(held.mb()) + " GB";
        return boxed(wide, row.at(wide - 3 - size.length()).put(size, CliStyle.PLAIN));
    }

    private static String watts(final CardReport.Card card) {
        return card.watts() + " of " + card.rated() + " W";
    }

    /**
     * Where each column of the cards begins: each is as wide as the widest thing in it, the bar of the work has what is
     * left, and the names give way first where a terminal is too narrow for it all.
     */
    private record Columns(int heat, int power, int memory, int bar) {

        private static final int HEAT_W = 6;

        static Columns of(final List<CardReport.Card> cards, final int wide) {
            int name = 4;
            int power = 5;
            int memory = 6;
            for (final CardReport.Card card : cards) {
                name = Math.max(name, card.name().length());
                power = Math.max(power, watts(card).length());
                memory = Math.max(memory, size(card.usedMb(), card.totalMb()).length());
            }
            // The figures are told whole, and the work's own beside them, whatever that leaves the names.
            final int rest = wide - 8 - NAME_FROM - 1 - HEAT_W - power - 2 - memory - 2;
            final int heat = NAME_FROM + Math.max(4, Math.min(name, rest)) + 1;
            return new Columns(heat, heat + HEAT_W, heat + HEAT_W + power + 2,
                    heat + HEAT_W + power + 2 + memory + 2);
        }
    }

    /* A line inside the box: its two sides round what {@code row} holds. */
    private static CliLine boxed(final int wide, final Row row) {
        return row.at(wide - 1).put("│", CliStyle.DIM).within("│").done();
    }

    /* "288 of 288 GB", both in gigabytes from the first whole one. */
    private static String size(final long usedMb, final long totalMb) {
        return totalMb < MB_PER_GB ? usedMb + " of " + totalMb + " MB" : figure(usedMb) + " of " + figure(totalMb)
                + " GB";
    }

    private static String figure(final long mb) {
        final double giga = mb / (double) MB_PER_GB;
        return giga >= 10.0 || giga == Math.rint(giga) ? String.format(Locale.ROOT, "%.0f", giga)
                : String.format(Locale.ROOT, "%.1f", giga);
    }

    private static String shortly(final long tokens) {
        return tokens < 1_000L ? Long.toString(tokens) : tokens / 1_000L + "K";
    }

    private static int seconds(final String word) {
        try {
            return Math.clamp(Integer.parseInt(word), 0, MOST_SECONDS);
        } catch (final NumberFormatException notANumber) {
            return 0;
        }
    }

    /** One line being laid out on the terminal's grid: each piece at the column it is put at. */
    private static final class Row {

        private final List<CliSpan> spans = new ArrayList<>();
        private String side = "";
        /* How far the line goes, while what is on it is the same in every language or stood at a column since. */
        private int length;

        Row at(final int column) {
            spans.add(CliSpan.pad(column));
            length = column;
            return this;
        }

        Row put(final String words, final CliStyle style) {
            if (!words.isEmpty()) {
                spans.add(new CliSpan(words, style));
                length += words.length();
            }
            return this;
        }

        Row put(final Text words, final CliStyle style) {
            spans.add(new CliSpan(words, style));
            return this;
        }

        Row put(final TextKey words) {
            return put(words.text(), CliStyle.DIM);
        }

        Row put(final Text words) {
            return put(words, CliStyle.DIM);
        }

        /* The box's line on to {@code column}. */
        Row rule(final int column) {
            return put("─".repeat(Math.max(0, column - length)), CliStyle.DIM);
        }

        /* Opens the line with the box's left side, which stands in its first cell. */
        Row within(final String left) {
            side = left;
            return this;
        }

        CliLine done() {
            if (side.isEmpty()) {
                return new CliLine(spans);
            }
            final List<CliSpan> all = new ArrayList<>();
            all.add(new CliSpan(side, CliStyle.DIM));
            all.addAll(spans);
            return new CliLine(all);
        }
    }

    /** The same again every so many seconds, until Ctrl+C. */
    private static final class Loop implements ITtyProcess {

        private final Supplier<List<CliLine>> say;
        private final long every;
        private long next;
        private boolean over;

        private static final long TICKS = 20L;

        Loop(final Supplier<List<CliLine>> say, final int seconds) {
            this.say = say;
            this.every = seconds * TICKS;
        }

        @Override
        public void begin(final long now) {
            next = now;
        }

        @Override
        public void advance(final long now, @Nullable final ITtySink out) {
            if (over || now < next) {
                return;
            }
            next = now + every;
            if (out != null) {
                say.get().forEach(out::line);
            }
        }

        @Nullable
        @Override
        public TtyQuestion asking() {
            return null;
        }

        @Override
        public void answer(final String line, final long now, @Nullable final ITtySink out) {
        }

        @Override
        public void interrupt(final long now, @Nullable final ITtySink out) {
            over = true;
        }

        @Override
        public boolean over() {
            return over;
        }
    }
}
