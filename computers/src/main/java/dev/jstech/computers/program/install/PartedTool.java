/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.install;

import dev.jstech.computers.program.cli.CliLine;
import dev.jstech.computers.program.cli.CliStyle;
import dev.jstech.computers.program.tty.TtyScript;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * {@code parted}, the other partition editor the media carry: one that is told everything on its line, as the NixOS
 * handbook does ({@code parted /dev/nvme0n1 -- mkpart ESP fat32 1MB 512MB}), and changes the disk at once.
 */
@TextHolder
final class PartedTool {

    private final LiveDisks disks;

    private static final TextKey USAGE = TextKey.of("jsc.install.parted.usage",
            "Usage: parted [-s] /dev/<disk> -- <command>...");
    private static final TextKey COMMANDS = TextKey.of("jsc.install.parted.commands",
            "  mklabel gpt | mkpart <name> <type> <start> <end> | set <number> esp on | rm <number> | print");
    private static final TextKey NO_DISK =
            TextKey.of("jsc.install.parted.no_disk", "Error: Could not stat device /dev/%s - No such file or directory.");
    private static final TextKey IN_USE =
            TextKey.of("jsc.install.parted.in_use", "Error: Partition(s) on /dev/%s are being used.");
    private static final TextKey NO_LABEL =
            TextKey.of("jsc.install.parted.no_label", "Error: /dev/%s: unrecognised disk label");
    private static final TextKey MAKE_ONE =
            TextKey.of("jsc.install.parted.make_one", "       (make one first: parted /dev/%s -- mklabel gpt)");
    private static final TextKey NOT_A_PLACE =
            TextKey.of("jsc.install.parted.not_a_place", "parted: invalid token: %s");
    private static final TextKey OUTSIDE =
            TextKey.of("jsc.install.parted.outside", "Error: The location %s is outside of the device /dev/%s.");
    private static final TextKey TAKEN = TextKey.of("jsc.install.parted.taken",
            "Error: You requested a partition from %sMB to %sMB. The closest location we can manage is %sMB to %sMB.");
    private static final TextKey NO_PARTITION =
            TextKey.of("jsc.install.parted.no_partition", "Error: Partition doesn't exist.");
    private static final TextKey LOSES = TextKey.of("jsc.install.parted.loses",
            "Warning: The existing disk label on /dev/%s will be destroyed and all data on this disk will be lost."
                    + " Do you want to continue?");
    private static final Pattern PLACE = Pattern.compile("(-?)([0-9]+(?:\\.[0-9]+)?)(%|[A-Za-z]*)");
    private static final int WHOLE = 100;
    /* The least a partition keeps from where the disk begins, which is the table's own room. */
    private static final long FIRST_MB = 1L;

    PartedTool(final LiveDisks disks) {
        this.disks = disks;
    }

    /** Runs what was typed after the command's name. */
    LiveTurn run(final List<String> typed, final LiveInstallState.Env env) {
        final List<String> words = new ArrayList<>(typed);
        final boolean script = words.remove("-s") | words.remove("--script");
        words.remove("--");
        words.removeIf(word -> word.equals("-a") || word.equals("optimal"));
        if (words.isEmpty()) {
            return LiveTurn.refused(USAGE.text(), COMMANDS.text());
        }
        final String dev = LiveDisks.deviceName(words.removeFirst());
        words.remove("--");
        final LiveInstallState.Device disk = env.find(dev);
        if (disk == null) {
            return LiveTurn.refused(NO_DISK.with(dev));
        }
        final String command = words.isEmpty() ? "" : words.removeFirst().toLowerCase(Locale.ROOT);
        if (command.equals("print")) {
            return LiveTurn.said(new FdiskProcess(this.disks, dev, disk.sizeMb()).printed());
        }
        if (this.disks.inUse(dev)) {
            return LiveTurn.refused(IN_USE.with(dev));
        }
        return switch (command) {
            case "mklabel", "mktable" -> this.label(words, dev, script);
            case "mkpart" -> this.make(words, disk);
            case "set" -> this.set(words, dev);
            case "rm" -> this.remove(words, dev);
            default -> LiveTurn.refused(USAGE.text(), COMMANDS.text());
        };
    }

    private LiveTurn label(final List<String> words, final String dev, final boolean script) {
        final String kind = words.isEmpty() ? "" : words.getFirst().toLowerCase(Locale.ROOT);
        if (!kind.equals("gpt") && !kind.equals("msdos")) {
            return LiveTurn.refused(NOT_A_PLACE.with(kind));
        }
        final Runnable write = () -> this.disks.writeTable(dev, List.of(), kind.equals("gpt"));
        if (script || this.disks.signature(dev).isEmpty()) {
            write.run();
            return LiveTurn.silent();
        }
        final CliLine question = CliLine.build().add(LOSES.with(dev), CliStyle.WARN).plain(" Yes/No? ").done();
        return LiveTurn.running(TtyScript.script().ask(question, answer -> answer.strip().toLowerCase(Locale.ROOT)
                .startsWith("y") ? TtyScript.script().effect(write).done() : TtyScript.script().stop().done()).done());
    }

    /* mkpart <name> [<type>] <start> <end>: the two places are the last two words, whatever is said before them. */
    private LiveTurn make(final List<String> words, final LiveInstallState.Device disk) {
        final String dev = disk.name();
        if (this.disks.label(dev).isEmpty()) {
            return LiveTurn.refused(NO_LABEL.with(dev), MAKE_ONE.with(dev));
        }
        if (words.size() < 2) {
            return LiveTurn.refused(USAGE.text(), COMMANDS.text());
        }
        final String from = words.get(words.size() - 2);
        final String to = words.getLast();
        final long start = Math.max(FIRST_MB, place(from, disk.sizeMb()));
        final long end = Math.min(place(to, disk.sizeMb()), disk.sizeMb());
        if (place(from, disk.sizeMb()) < 0L || end < 0L) {
            return LiveTurn.refused(NOT_A_PLACE.with(place(from, disk.sizeMb()) < 0L ? from : to));
        }
        if (start >= disk.sizeMb() || end <= start) {
            return LiveTurn.refused(OUTSIDE.with(start >= disk.sizeMb() ? from : to, dev));
        }
        final List<LiveDisks.Partition> table = new ArrayList<>(this.disks.placed(dev, disk.sizeMb()));
        long free = start;
        for (final LiveDisks.Partition part : table) {
            if (part.startMb() < end && part.startMb() + part.sizeMb() > start) {
                free = Math.max(free, part.startMb() + part.sizeMb());
            }
        }
        if (free > start) {
            return LiveTurn.refused(TAKEN.with(start, end, Math.min(free, disk.sizeMb()),
                    Math.max(Math.min(free, disk.sizeMb()), end)));
        }
        int number = 1;
        while (numbered(table, number) != null) {
            number++;
        }
        table.add(new LiveDisks.Partition(number, (int) (end - start), false).from(start));
        table.sort(Comparator.comparingLong(LiveDisks.Partition::startMb));
        this.write(dev, table);
        return LiveTurn.silent();
    }

    private LiveTurn set(final List<String> words, final String dev) {
        final List<LiveDisks.Partition> table = new ArrayList<>(this.disks.table(dev));
        final LiveDisks.Partition part = words.isEmpty() ? null : numbered(table, number(words.getFirst()));
        if (part == null) {
            return LiveTurn.refused(NO_PARTITION.text());
        }
        final String flag = words.size() > 1 ? words.get(1).toLowerCase(Locale.ROOT) : "";
        if (words.size() < 3 || !flag.equals("esp") && !flag.equals("boot")) {
            return LiveTurn.refused(NOT_A_PLACE.with(flag));
        }
        table.set(table.indexOf(part), part.as(words.get(2).equalsIgnoreCase("on")));
        this.write(dev, table);
        return LiveTurn.silent();
    }

    private LiveTurn remove(final List<String> words, final String dev) {
        final List<LiveDisks.Partition> table = new ArrayList<>(this.disks.table(dev));
        final LiveDisks.Partition part = words.isEmpty() ? null : numbered(table, number(words.getFirst()));
        if (part == null) {
            return LiveTurn.refused(NO_PARTITION.text());
        }
        table.remove(part);
        this.write(dev, table);
        return LiveTurn.silent();
    }

    private void write(final String dev, final List<LiveDisks.Partition> table) {
        this.disks.writeTable(dev, table, this.disks.label(dev).equals("gpt"));
    }

    private static LiveDisks.Partition numbered(final List<LiveDisks.Partition> table, final int number) {
        return table.stream().filter(part -> part.number() == number).findFirst().orElse(null);
    }

    private static int number(final String typed) {
        return typed.matches("[0-9]{1,3}") ? Integer.parseInt(typed) : 0;
    }

    /* Where on the disk that is, in megabytes: 512MB, 1GiB, 100%, or -8GB from its end; negative when it is no place. */
    private static long place(final String typed, final long diskMb) {
        final Matcher place = PLACE.matcher(typed);
        if (!place.matches()) {
            return -1L;
        }
        final double number = Double.parseDouble(place.group(2));
        final double megabytes;
        switch (place.group(3).toLowerCase(Locale.ROOT)) {
            case "%" -> megabytes = diskMb * number / WHOLE;
            case "", "mb", "mib", "m" -> megabytes = number;
            case "gb", "g" -> megabytes = number * 1_000;
            case "gib" -> megabytes = number * 1_024;
            case "tb", "t" -> megabytes = number * 1_000_000;
            case "tib" -> megabytes = number * 1_048_576;
            default -> {
                return -1L;
            }
        }
        return Math.max(0L, Math.round(place.group(1).isEmpty() ? megabytes : diskMb - megabytes));
    }
}
