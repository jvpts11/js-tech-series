/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.os.KernelNames;
import dev.jstech.computers.os.devices.DeviceMap;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

/**
 * What fetch shows, as the machine hands it to the terminal that draws it: the system's logo with its colours, who is
 * signed in and the readout, asked for as a file is and read back by {@link #parse}. The labels go as their keys, so
 * the terminal reads them in its player's language.
 *
 * <p>Pure: no part of the game.
 */
@TextHolder
public final class FetchView {

    /** The name the terminal is handed over on, and asks the machine for. */
    public static final String SCREEN = "fetch:info";
    /** What a name the machine answers with fetch's view starts with. */
    public static final String SCHEME = "fetch:";

    static final TextKey OS = TextKey.of("jsc.cli.fetch.label.os", "OS");
    static final TextKey HOST = TextKey.of("jsc.cli.fetch.label.host", "Host");
    static final TextKey KERNEL = TextKey.of("jsc.cli.fetch.label.kernel", "Kernel");
    static final TextKey UPTIME = TextKey.of("jsc.cli.fetch.label.uptime", "Uptime");
    static final TextKey PACKAGES = TextKey.of("jsc.cli.fetch.label.packages", "Packages");
    static final TextKey SHELL = TextKey.of("jsc.cli.fetch.label.shell", "Shell");
    static final TextKey DESKTOP = TextKey.of("jsc.cli.fetch.label.desktop", "DE");
    static final TextKey TERMINAL = TextKey.of("jsc.cli.fetch.label.terminal", "Terminal");
    static final TextKey CPU = TextKey.of("jsc.cli.fetch.label.cpu", "CPU");
    static final TextKey GPU = TextKey.of("jsc.cli.fetch.label.gpu", "GPU");
    static final TextKey MEMORY = TextKey.of("jsc.cli.fetch.label.memory", "Memory");
    static final TextKey DISK = TextKey.of("jsc.cli.fetch.label.disk", "Disk");

    private static final String TAB = "\t";
    private static final String RUN = "\u001F";
    private static final String RUNS = "\u001E";
    private static final List<String> UNITS = List.of("MiB", "GiB", "TiB", "PiB");
    private static final double STEP = 1_024.0;

    private FetchView() {
    }

    /** Whether a name asks for fetch's view. */
    public static boolean names(final String path) {
        return path != null && path.startsWith(SCHEME);
    }

    /** The view of the system {@code info} on the machine {@code computer}, as lines handed to the terminal. */
    public static List<String> screen(final ICliComputer computer, final ICliComputer.SystemInfo info) {
        final ScreenfetchLogos.Logo logo = ScreenfetchLogos.of(info.distroId());
        final List<String> out = new ArrayList<>();
        out.add("T" + TAB + logo.title().id());
        out.add("B" + TAB + logo.label().id());
        out.add("U" + TAB + "player@" + info.hostname());
        for (final List<CliSpan> row : logo.rows()) {
            final List<String> runs = new ArrayList<>();
            for (final CliSpan run : row) {
                runs.add(run.style().id() + RUN + run.english());
            }
            out.add("L" + TAB + String.join(RUNS, runs));
        }
        field(out, OS, info.os() + " " + KernelNames.architecture(computer.platform(), computer.processorBits(),
                computer.processorIsa(), computer.processorDesign()));
        // Who is signed in names the machine already: this says what it is, by its board, as the fetch tools do.
        final DeviceMap map = computer.devices();
        field(out, HOST, map == null || map.board().isEmpty() ? info.hostname() : map.board().english());
        field(out, KERNEL, info.kernel());
        field(out, UPTIME, uptime(info.uptimeTicks()));
        field(out, PACKAGES, info.packages() + " (" + computer.packageManager().command() + ")");
        field(out, SHELL, info.shell());
        if (!info.desktop().isBlank()) {
            field(out, DESKTOP, info.desktop());
        }
        field(out, TERMINAL, info.terminal());
        hardware(out, map, info, computer.cores());
        final ICliComputer.MemoryUse memory = computer.memory();
        field(out, MEMORY, share(memory.usedMb(), memory.totalMb()));
        field(out, DISK, share(info.diskUsedMb(), info.diskTotalMb()));
        return out;
    }

    /** The view read back from the lines {@code content} holds; an empty one from a reply that is no view. */
    public static Parsed parse(final String content) {
        CliStyle title = CliStyle.ACCENT;
        CliStyle label = CliStyle.ACCENT;
        String user = "";
        final List<List<CliSpan>> rows = new ArrayList<>();
        final List<Field> fields = new ArrayList<>();
        for (final String line : content.split("\n", -1)) {
            final String[] parts = line.split(TAB, 3);
            if (parts.length < 2) {
                continue;
            }
            switch (parts[0]) {
                case "T" -> title = style(parts[1]);
                case "B" -> label = style(parts[1]);
                case "U" -> user = parts[1];
                case "L" -> rows.add(runs(parts[1]));
                case "F" -> fields.add(new Field(parts[1], parts.length > 2 ? parts[2] : ""));
                default -> {
                    // A kind of line this terminal does not know is passed over.
                }
            }
        }
        return new Parsed(title, label, user, List.copyOf(rows), List.copyOf(fields));
    }

    /* The processors by name, with their cores and their clock, and each kind of graphics card, with how many. */
    private static void hardware(final List<String> out, @Nullable final DeviceMap map,
                                 final ICliComputer.SystemInfo info, final int cores) {
        final List<String> processors = map == null ? List.of() : counted(map.processors());
        field(out, CPU, processors.isEmpty() ? info.cpu()
                : String.join(", ", processors) + " (" + cores + ") @ " + info.cpu());
        if (map != null) {
            // A server board's console output is no card: it draws nothing but the text it shows.
            counted(map.video().stream().map(DeviceMap.VideoCard::name)
                    .filter(name -> !name.equals(DeviceMap.boardConsole())).toList())
                    .forEach(card -> field(out, GPU, card));
        }
    }

    /* Each different name of {@code parts} once, in order, one there are more of with how many: "2x RX 480". */
    private static List<String> counted(final List<Text> parts) {
        final Map<String, Integer> times = new LinkedHashMap<>();
        parts.forEach(part -> times.merge(part.english(), 1, Integer::sum));
        final List<String> out = new ArrayList<>(times.size());
        times.forEach((name, count) -> out.add(count == 1 ? name : count + "x " + name));
        return out;
    }

    /* How much of a size is taken, as fetch says it: "98.57 GiB / 62.00 TiB (0%)". */
    private static String share(final long usedMb, final long totalMb) {
        final long percent = totalMb <= 0L ? 0L : usedMb * 100L / totalMb;
        return size(usedMb) + " / " + size(totalMb) + " (" + percent + "%)";
    }

    /* Megabytes in the largest unit they fill, to two places above the megabyte. */
    private static String size(final long mb) {
        double value = mb;
        int unit = 0;
        while (value >= STEP && unit < UNITS.size() - 1) {
            value /= STEP;
            unit++;
        }
        return unit == 0 ? mb + " " + UNITS.getFirst()
                : String.format(Locale.ROOT, "%.2f %s", value, UNITS.get(unit));
    }

    private static void field(final List<String> out, final TextKey label, final String value) {
        out.add("F" + TAB + label.key() + TAB + value.replace('\t', ' ').replace('\n', ' '));
    }

    private static List<CliSpan> runs(final String written) {
        final List<CliSpan> out = new ArrayList<>();
        for (final String run : written.split(RUNS, -1)) {
            final int cut = run.indexOf(RUN);
            if (cut > 0) {
                out.add(new CliSpan(run.substring(cut + 1), style(run.substring(0, cut))));
            }
        }
        return List.copyOf(out);
    }

    /* The style a view names by its id; the accent for what is no number. */
    private static CliStyle style(final String id) {
        try {
            return CliStyle.byId(Integer.parseInt(id));
        } catch (final NumberFormatException unknown) {
            return CliStyle.ACCENT;
        }
    }

    /* How long the system has been up, as fetch says it: days, hours and minutes, the leading zeros left out. */
    private static String uptime(final long ticks) {
        final long minutes = ticks / (20L * 60L);
        final long days = minutes / (60L * 24L);
        final long hours = minutes / 60L % 24L;
        final StringBuilder out = new StringBuilder();
        if (days > 0L) {
            out.append(days).append(days == 1L ? " day, " : " days, ");
        }
        if (days > 0L || hours > 0L) {
            out.append(hours).append(hours == 1L ? " hour, " : " hours, ");
        }
        return out.append(minutes % 60L).append(minutes % 60L == 1L ? " min" : " mins").toString();
    }

    /**
     * One line of the readout.
     *
     * @param labelKey the key of its label, read in the terminal's language
     * @param value    what it says
     */
    public record Field(String labelKey, String value) {
    }

    /**
     * fetch's view, read back.
     *
     * @param title  the colour of who is signed in
     * @param label  the colour of the labels
     * @param user   who is signed in, at the machine's name
     * @param logo   the system's logo, rows of coloured runs
     * @param fields the readout
     */
    public record Parsed(CliStyle title, CliStyle label, String user, List<List<CliSpan>> logo, List<Field> fields) {
    }
}
