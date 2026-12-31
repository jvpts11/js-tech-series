/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.nix;

import dev.jstech.computers.program.cli.CliLine;
import dev.jstech.computers.program.cli.CliSpan;
import dev.jstech.computers.program.cli.CliStyle;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import org.jetbrains.annotations.Nullable;

/**
 * What the tools of a NixOS machine print: what is wrong with a configuration and where, what is being fetched and
 * built, what the machine will be, and what is not the same any more. The names, the options and the paths are data and
 * read the same in every language; the sentences are the player's.
 */
@TextHolder
public final class NixVoices {

    private static final TextKey ERROR = TextKey.of("jsc.nix.error", "error:");
    private static final TextKey AT = TextKey.of("jsc.nix.at", "at");
    private static final TextKey IN = TextKey.of("jsc.nix.in", "in %s");
    private static final TextKey MEANT = TextKey.of("jsc.nix.meant", "Did you mean");
    private static final TextKey OR = TextKey.of("jsc.nix.or", "or");
    private static final TextKey NOTHING_CHANGED = TextKey.of("jsc.nix.nothing_changed", "Nothing was changed.");
    private static final TextKey STILL = TextKey.of("jsc.nix.still", "The machine is still generation %s.");
    private static final TextKey SETS_NOTHING =
            TextKey.of("jsc.nix.sets_nothing", "warning: %s sets nothing on this computer");
    private static final TextKey TO_FETCH = TextKey.of("jsc.nix.to_fetch", "%s to fetch");
    private static final TextKey TO_BUILD = TextKey.of("jsc.nix.to_build", "%s to build here:");
    private static final TextKey SIZES = TextKey.of("jsc.nix.sizes", "(%s, %s unpacked)");
    private static final TextKey IN_STORE = TextKey.of("jsc.nix.in_store", "in the store");
    private static final TextKey COPYING = TextKey.of("jsc.nix.copying", "copying");
    private static final TextKey BUILDING = TextKey.of("jsc.nix.building", "building");
    private static final TextKey WAITING = TextKey.of("jsc.nix.waiting", "waiting");
    private static final TextKey FROM_MIRROR = TextKey.of("jsc.nix.from_mirror", "Mirror Server");
    private static final TextKey FROM_DISC = TextKey.of("jsc.nix.from_disc", "this disc");
    private static final TextKey MADE_HERE = TextKey.of("jsc.nix.made_here", "here");
    private static final TextKey MORE = TextKey.of("jsc.nix.more", "%s more");
    private static final TextKey LEFT_SECONDS = TextKey.of("jsc.nix.left_seconds", "%s%%, %s s left");
    private static final TextKey LEFT_MINUTES = TextKey.of("jsc.nix.left_minutes", "%s%%, %s min left");
    private static final TextKey WILL_BE = TextKey.of("jsc.nix.will_be", "What it will be");
    private static final TextKey NAME = TextKey.of("jsc.nix.will_be.name", "name");
    private static final TextKey DESKTOP = TextKey.of("jsc.nix.will_be.desktop", "desktop");
    private static final TextKey SERVICES = TextKey.of("jsc.nix.will_be.services", "services");
    private static final TextKey PEOPLE = TextKey.of("jsc.nix.will_be.people", "people");
    private static final TextKey PROGRAMS = TextKey.of("jsc.nix.will_be.programs", "programs");
    private static final TextKey PORTS = TextKey.of("jsc.nix.will_be.ports", "ports open");
    private static final TextKey BOOTS = TextKey.of("jsc.nix.will_be.boots", "boots with");
    private static final TextKey NONE = TextKey.of("jsc.nix.will_be.none", "none");
    private static final TextKey MEMBER = TextKey.of("jsc.nix.will_be.member", "%s, in %s");
    private static final TextKey ACTIVATING = TextKey.of("jsc.nix.activating", "activating generation %s");
    private static final TextKey CHANGED_FROM = TextKey.of("jsc.nix.changed_from", "what changed from %s:");
    private static final TextKey AS_IT_WAS = TextKey.of("jsc.nix.as_it_was", "as it was on Day %s");
    private static final TextKey DONE_IN = TextKey.of("jsc.nix.done_in", "done in %s s.");
    private static final TextKey STAY_OPEN = TextKey.of("jsc.nix.stay_open", "The programs that are open stay open.");
    private static final TextKey GENERATION = TextKey.of("jsc.nix.list.generation", "Generation");
    private static final TextKey BUILT = TextKey.of("jsc.nix.list.built", "Built");
    private static final TextKey WHAT_CHANGED = TextKey.of("jsc.nix.list.what_changed", "What changed");
    private static final TextKey CURRENT = TextKey.of("jsc.nix.list.current", "current");

    /** How many things being got together are shown at once. */
    static final int ROWS = 7;
    private static final int BAR = 22;
    private static final int WHOLE_BAR = 58;
    /* The columns of what is being got together, and of the list of generations. */
    private static final int STATE_AT = 28;
    private static final int BAR_AT = 42;
    private static final int SOURCE_AT = 66;
    private static final int[] LIST = {13, 30, 39, 48};
    private static final int NOTE_AT = 40;
    private static final int SAYS_AT = 16;
    private static final int TICKS_PER_SECOND = 20;
    private static final int SECONDS_PER_MINUTE = 60;
    private static final int MB_PER_GB = 1_000;
    /* How much bigger a thing is once it is out of what it came in. */
    private static final double UNPACKED = 3.2;
    private static final String FOLDER = "/etc/nixos/";

    private NixVoices() {
    }

    /**
     * What is wrong with a configuration: the sentence, the lines round it with what it is about underlined, and what
     * may have been meant.
     *
     * @param files what each file says by its name
     */
    public static List<CliLine> wrong(final NixFault fault, final Function<String, String> files) {
        final List<CliLine> out = new ArrayList<>();
        out.add(CliLine.build().add(ERROR, CliStyle.ERROR).plain(" ").plain(fault.says()).done());
        out.add(CliLine.plain(""));
        if (!fault.also().isEmpty()) {
            for (final NixFault.Other other : fault.also()) {
                out.add(CliLine.build().add("       - ", CliStyle.DIM).add(other.name(), CliStyle.CYAN).plain("  ")
                        .add(IN.with(FOLDER + other.at().file() + ":" + other.at().line()), CliStyle.DIM).done());
            }
            out.add(CliLine.plain(""));
            return out;
        }
        final NixSpot at = fault.at();
        out.add(CliLine.build().plain("       ").add(AT, CliStyle.DIM).plain(" ")
                .add(FOLDER + at.file() + ":" + at.line() + ":" + at.column(), CliStyle.CYAN).add(":", CliStyle.DIM)
                .done());
        out.add(CliLine.plain(""));
        out.addAll(shown(at, files.apply(at.file())));
        if (!fault.meant().isEmpty()) {
            out.add(CliLine.plain(""));
            out.add(CliLine.build().plain("       ").add(meant(fault.meant())).done());
        }
        out.add(CliLine.plain(""));
        return out;
    }

    /** That a configuration with something wrong in it left the machine as it was. */
    public static CliLine stillIs(final int generation) {
        final CliLine.Builder line = CliLine.build().add(NOTHING_CHANGED, CliStyle.WARN);
        return generation > 0 ? line.plain(" ").plain(STILL.with(generation)).done() : line.done();
    }

    /** The options that set nothing here, a line each. */
    public static List<CliLine> idle(final List<String> options) {
        return options.stream().map(option -> new CliLine(SETS_NOTHING.with(option), CliStyle.DIM)).toList();
    }

    /** What there is to get together, in one line. */
    public static CliLine toGet(final NixWork work) {
        final double fetched = work.sizeMb(NixWork.Source.MIRROR) + work.sizeMb(NixWork.Source.DISC);
        final CliLine.Builder line = CliLine.build();
        if (work.fetched() > 0) {
            line.add(TO_FETCH.with(work.fetched()), CliStyle.WARN).plain(" ")
                    .plain(SIZES.with(size(fetched), size(fetched * UNPACKED)));
        }
        if (work.built() > 0) {
            line.plain(work.fetched() > 0 ? ", " : "").add(TO_BUILD.with(work.built()), CliStyle.WARN);
        }
        return line.done();
    }

    /**
     * What is being got together, with the whole that far along: some of the things with a bar each, how many more
     * there are, and the whole's own. As many lines whatever it is at.
     *
     * @param system the name of what is being made
     * @param ticks  how long all of it takes
     */
    public static List<CliLine> getting(final NixWork work, final String system, final int ticks,
                                        final double progress) {
        final List<CliLine> out = new ArrayList<>();
        final int size = work.things().size();
        final int rows = Math.min(ROWS, size);
        int first = 0;
        // What is done goes up out of sight, but for two of them, so there is always something moving.
        while (first + rows < size && work.done(first + 2, progress) >= 1.0) {
            first++;
        }
        for (int i = first; i < first + rows; i++) {
            out.add(thing(work.things().get(i), work.done(i, progress)));
        }
        out.add(CliLine.plain(""));
        out.add(size > first + rows ? CliLine.build().plain("    ")
                .add(MORE.with(size - first - rows), CliStyle.DIM).done() : CliLine.plain(""));
        out.add(CliLine.plain(""));
        out.add(CliLine.build().add("/nix/store/" + hash(system) + "-", CliStyle.DIM).add(system, CliStyle.CYAN)
                .done());
        final int seconds = (int) Math.ceil(ticks * (1.0 - progress) / TICKS_PER_SECOND);
        final int percent = (int) Math.floor(progress * 100);
        final int filled = (int) Math.round(progress * WHOLE_BAR);
        out.add(CliLine.build().add("■".repeat(filled), CliStyle.CYAN)
                .add("─".repeat(WHOLE_BAR - filled), CliStyle.DIM).plain("  ")
                .plain(seconds > SECONDS_PER_MINUTE
                        ? LEFT_MINUTES.with(percent, (seconds + SECONDS_PER_MINUTE - 1) / SECONDS_PER_MINUTE)
                        : LEFT_SECONDS.with(percent, seconds)).done());
        return out;
    }

    /** What the machine is to be, one thing on a line. */
    public static List<CliLine> willBe(final NixConfig config, final String hostName, final List<String> desktops) {
        final List<CliLine> out = new ArrayList<>();
        out.add(new CliLine(WILL_BE.text(), CliStyle.CYAN));
        out.add(row(NAME, Text.literal(hostName)));
        out.add(row(DESKTOP, desktops.isEmpty() ? NONE.text() : Text.literal(String.join("  ", desktops))));
        final List<String> services = new ArrayList<>();
        if (config.ssh()) {
            services.add("openssh");
        }
        if (config.cron()) {
            services.add("cron");
        }
        for (final NixConfig.Service service : config.services()) {
            services.add(service.entry().name() + (service.databases().isEmpty() ? ""
                    : " (" + String.join(", ", service.databases()) + ")"));
        }
        out.add(row(SERVICES, services.isEmpty() ? NONE.text() : Text.literal(String.join("  ", services))));
        for (final NixConfig.Person person : config.people()) {
            out.add(row(PEOPLE, person.groups().isEmpty() ? Text.literal(person.name())
                    : MEMBER.with(person.name(), String.join(", ", person.groups()))));
        }
        out.add(row(PROGRAMS, config.programs().isEmpty() ? NONE.text() : Text.literal(String.join("  ",
                config.programs().stream().map(INixShelf.Entry::name).toList()))));
        if (Boolean.TRUE.equals(config.firewall())) {
            final List<String> ports = new ArrayList<>();
            config.tcp().forEach(port -> ports.add(port.toString()));
            config.udp().forEach(port -> ports.add(port + "/udp"));
            out.add(row(PORTS, ports.isEmpty() ? NONE.text() : Text.literal(String.join("  ", ports))));
        }
        out.add(row(BOOTS, Text.literal("systemd-boot")));
        return out;
    }

    /** A generation being made the machine, and all that is not as it was. */
    public static List<CliLine> activating(@Nullable final NixGeneration before, final NixGeneration now) {
        final List<CliLine> out = new ArrayList<>();
        final CliLine.Builder head = CliLine.build().add(ACTIVATING.with(now.number()), CliStyle.CYAN);
        final List<NixChange> changes = before == null ? List.of() : NixChange.between(before, now);
        if (!changes.isEmpty()) {
            head.plain("  ").add(CHANGED_FROM.with(before.number()), CliStyle.DIM);
        }
        out.add(head.done());
        out.addAll(changes(changes));
        return out;
    }

    /** What is not the same, a line each with its sign. */
    public static List<CliLine> changes(final List<NixChange> changes) {
        final List<CliLine> out = new ArrayList<>();
        for (final NixChange change : changes) {
            final CliLine.Builder line = CliLine.build().add("  " + change.how().mark(), styleOf(change.how()))
                    .plain(" " + change.what());
            if (!change.note().isEmpty()) {
                line.add(CliLine.of(CliSpan.pad(Math.max(NOTE_AT, change.what().length() + 6)),
                        new CliSpan(change.note(), CliStyle.DIM)));
            }
            out.add(line.done());
        }
        return out;
    }

    /** That an older generation is the machine again. */
    public static CliLine back(final NixGeneration to) {
        return CliLine.build().add(ACTIVATING.with(to.number()), CliStyle.CYAN).plain("  ")
                .add(AS_IT_WAS.with(to.day()), CliStyle.DIM).done();
    }

    /** That it is done, and how long it took. */
    public static CliLine done(final int ticks) {
        return CliLine.build().plain(DONE_IN.with(Math.max(1, ticks / TICKS_PER_SECOND))).plain(" ")
                .plain(STAY_OPEN.text()).done();
    }

    /**
     * The generations of a machine, the newest first, each with what was not the same in it.
     *
     * @param current which one the machine is
     */
    public static List<CliLine> list(final List<NixGeneration> newestFirst, final int current, final String release,
                                     final String kernel) {
        final List<CliLine> out = new ArrayList<>();
        out.add(CliLine.of(new CliSpan(GENERATION.text(), CliStyle.DIM), CliSpan.pad(LIST[0]),
                new CliSpan(BUILT.text(), CliStyle.DIM), CliSpan.pad(LIST[1]), new CliSpan("NixOS", CliStyle.DIM),
                CliSpan.pad(LIST[2]), new CliSpan("Kernel", CliStyle.DIM), CliSpan.pad(LIST[3]),
                new CliSpan(WHAT_CHANGED.text(), CliStyle.DIM)));
        for (int i = 0; i < newestFirst.size(); i++) {
            final NixGeneration one = newestFirst.get(i);
            final boolean is = one.number() == current;
            final CliLine.Builder line = CliLine.build();
            if (is) {
                line.add(one.number() + " ", CliStyle.OK).add(CURRENT, CliStyle.OK);
            } else {
                line.plain(Integer.toString(one.number()));
            }
            out.add(line.add(CliLine.of(CliSpan.pad(LIST[0]), CliSpan.plain(one.when()), CliSpan.pad(LIST[1]),
                    new CliSpan(release, CliStyle.DIM), CliSpan.pad(LIST[2]), new CliSpan(kernel, CliStyle.DIM),
                    CliSpan.pad(LIST[3]), CliSpan.plain(NixChange.shortly(
                            i + 1 < newestFirst.size() ? newestFirst.get(i + 1) : null, one)))).done());
        }
        return out;
    }

    /** That many megabytes, as the tools say them: 212 MB, 4.7 GB. */
    public static String size(final double megabytes) {
        return megabytes >= MB_PER_GB ? String.format(Locale.ROOT, "%.1f GB", megabytes / MB_PER_GB)
                : Math.max(1L, Math.round(megabytes)) + " MB";
    }

    /** Six letters that are always the same for that name, as the store files things under. */
    static String hash(final String name) {
        final String letters = "0123456789abcdfghijklmnpqrsvwxyz";
        long mixed = 0xcbf29ce484222325L;
        for (int i = 0; i < name.length(); i++) {
            mixed = (mixed ^ name.charAt(i)) * 0x100000001b3L;
        }
        final StringBuilder out = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            out.append(letters.charAt((int) (mixed >>> i * 5 & 31)));
        }
        return out.toString();
    }

    private static CliStyle styleOf(final NixChange.How how) {
        return switch (how) {
            case CAME -> CliStyle.OK;
            case CHANGED -> CliStyle.WARN;
            case WENT -> CliStyle.ERROR;
        };
    }

    private static CliLine row(final TextKey what, final Text says) {
        return CliLine.of(new CliSpan("  ", CliStyle.DIM), new CliSpan(what.text(), CliStyle.DIM),
                CliSpan.pad(SAYS_AT), CliSpan.plain(says));
    }

    private static CliLine thing(final NixWork.Thing thing, final double done) {
        final boolean here = thing.source() == NixWork.Source.HERE;
        final boolean over = done >= 1.0;
        final boolean going = done > 0.0 && !over;
        final TextKey state = over ? IN_STORE : !going ? WAITING : here ? BUILDING : COPYING;
        final int filled = (int) Math.round(done * BAR);
        final CliStyle bar = over ? CliStyle.OK : CliStyle.BLUE;
        final TextKey source = switch (thing.source()) {
            case MIRROR -> FROM_MIRROR;
            case DISC -> FROM_DISC;
            case HERE -> MADE_HERE;
        };
        final String name = thing.name().length() > STATE_AT - 6 ? thing.name().substring(0, STATE_AT - 6)
                : thing.name();
        return CliLine.of(new CliSpan(over ? "  √ " : going ? "  > " : "    ", over ? CliStyle.OK : CliStyle.CYAN),
                CliSpan.plain(name), CliSpan.pad(STATE_AT),
                new CliSpan(state.text(), going ? CliStyle.CYAN : CliStyle.DIM),
                CliSpan.pad(BAR_AT), new CliSpan("■".repeat(filled), bar),
                new CliSpan("─".repeat(BAR - filled), CliStyle.DIM), CliSpan.pad(SOURCE_AT),
                new CliSpan(source.text(), CliStyle.DIM));
    }

    /* The line a fault is on between the ones round it, and what it is about marked under it. */
    private static List<CliLine> shown(final NixSpot at, @Nullable final String text) {
        final List<CliLine> out = new ArrayList<>();
        if (text == null) {
            return out;
        }
        final String[] lines = text.split("\n", -1);
        for (int number = Math.max(1, at.line() - 1); number <= Math.min(lines.length, at.line() + 1); number++) {
            final boolean about = number == at.line();
            final String line = lines[number - 1];
            out.add(CliLine.build().add(String.format(Locale.ROOT, "%10d|", number),
                    about ? CliStyle.ERROR : CliStyle.DIM).add(" " + line,
                    about ? CliStyle.PLAIN : CliStyle.DIM).done());
            if (about) {
                final int length = Math.clamp(at.length(), 1, Math.max(1, line.length() - at.column() + 1));
                out.add(CliLine.build().add("          |", CliStyle.ERROR)
                        .plain(" ".repeat(at.column())).add("^" + "~".repeat(length - 1), CliStyle.ERROR).done());
            }
        }
        return out;
    }

    /* Did you mean this, that or the other?, the names in the colour of what is right. */
    private static CliLine meant(final List<String> names) {
        final CliLine.Builder line = CliLine.build().plain(MEANT.text()).plain(" ");
        for (int i = 0; i < names.size(); i++) {
            if (i > 0 && i == names.size() - 1) {
                line.plain(" ").plain(OR.text()).plain(" ");
            } else if (i > 0) {
                line.plain(", ");
            }
            line.add(names.get(i), CliStyle.OK);
        }
        return line.plain("?").done();
    }
}
