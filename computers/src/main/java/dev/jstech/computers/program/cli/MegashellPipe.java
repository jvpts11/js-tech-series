/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.os.service.ServiceReport;
import dev.jstech.computers.os.service.ServiceUnit;
import dev.jstech.core.text.Glob;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Predicate;
import org.jetbrains.annotations.Nullable;

/**
 * A line of Megashell's whose commands hand things on rather than printed words: {@code Get-Process | Sort-Object WS
 * -Descending | Select-Object -First 5}.
 *
 * <p>What begins such a line makes the things ({@code Get-Process}, {@code Get-Service}, {@code Get-ChildItem}), or
 * is any command, whose lines are then things of their own. What follows filters, orders and picks among them; a word
 * that is none of these is one of the prompt's tools, which reads them printed.
 */
@TextHolder
final class MegashellPipe {

    private final CliShell shell;
    private final ICliComputer computer;
    private final CliOutput out;

    private static final TextKey BAD_CONDITION = TextKey.of("jsc.cli.megashell.bad_condition",
            "Where-Object : say what to keep, as in { $_.Name -like \"a*\" }.");
    private static final TextKey NOT_A_COUNT = TextKey.of("jsc.cli.megashell.not_a_count",
            "Select-Object : -First and -Last take a number.");
    private static final String NAME = "Name";
    /* The names each filter answers to, the short ones among them. */
    private static final Map<String, String> FILTERS = Map.ofEntries(Map.entry("where-object", "where"),
            Map.entry("where", "where"), Map.entry("?", "where"), Map.entry("sort-object", "sort"),
            Map.entry("sort", "sort"), Map.entry("select-object", "select"), Map.entry("select", "select"),
            Map.entry("measure-object", "measure"), Map.entry("measure", "measure"),
            Map.entry("select-string", "string"), Map.entry("sls", "string"),
            Map.entry("format-table", "table"), Map.entry("ft", "table"), Map.entry("out-host", "table"),
            Map.entry("foreach-object", "each"), Map.entry("%", "each"));
    /* What makes things of its own at the head of a line; a listing does too, once something is to read it. */
    private static final Map<String, String> SOURCES = Map.of("get-service", "service", "gsv", "service",
            "get-process", "process", "gps", "process", "ps", "process", "get-childitem", "files", "gci", "files",
            "ls", "files", "dir", "files");

    private MegashellPipe(final CliShell shell, final ICliComputer computer, final CliOutput out) {
        this.shell = shell;
        this.computer = computer;
        this.out = out;
    }

    /**
     * Whether a line is this kind of line: one with a pipe on it, a value in quotes, words to be said back, or the
     * list of services, which only this makes.
     */
    static boolean takes(final List<String> stages) {
        if (stages.size() > 1) {
            return true;
        }
        final List<String> words = stages.isEmpty() ? List.of() : MegashellLine.words(stages.getFirst());
        if (words.isEmpty()) {
            return false;
        }
        final String first = words.getFirst();
        return words.size() == 1 && (first.startsWith("\"") || first.startsWith("'")) || says(first)
                || "service".equals(SOURCES.get(first.toLowerCase(Locale.ROOT)));
    }

    /** Runs the commands of a line, each handed what the one before it made, and shows or writes what comes out. */
    static CliShell.Response run(final CliShell shell, final ICliComputer computer, final List<String> stages,
                                 final MegashellLine.Sent sent) {
        final CliOutput out = new CliOutput(shell.width());
        final MegashellPipe pipe = new MegashellPipe(shell, computer, out);
        final List<MegashellItem> items = pipe.items(stages);
        if (items == null) {
            return new CliShell.Response(out.lines(), false);
        }
        if (sent.file() == null) {
            MegashellItem.shown(items, shell.width()).forEach(out::line);
        } else if (!sent.file().isEmpty()) {
            DosPrompt.write(computer, sent.file(), String.join("\n", MegashellItem.shown(items, Integer.MAX_VALUE)),
                    sent.append(), out);
        }
        return new CliShell.Response(out.lines(), false);
    }

    /** The things a line comes to, for one used as a value; none when it could not be run, as {@code out} is told. */
    static List<MegashellItem> itemsOf(final CliShell shell, final ICliComputer computer, final CliOutput out,
                                       final List<String> stages) {
        final List<MegashellItem> items = new MegashellPipe(shell, computer, out).items(stages);
        return items == null ? List.of() : items;
    }

    @Nullable
    private List<MegashellItem> items(final List<String> stages) {
        if (stages.isEmpty()) {
            return List.of();
        }
        List<MegashellItem> items = source(stages.getFirst());
        for (int i = 1; i < stages.size() && items != null; i++) {
            items = filtered(stages.get(i), items);
        }
        return items;
    }

    /* What the first command of the line makes. */
    @Nullable
    private List<MegashellItem> source(final String stage) {
        final List<String> words = MegashellLine.words(stage);
        if (!words.isEmpty() && says(words.getFirst())) {
            // What is said back is its words, the quotes that kept them together off.
            return List.of(MegashellItem.line(String.join(" ", words.stream().skip(1)
                    .filter(word -> !word.equalsIgnoreCase("-object")).map(MegashellPipe::bare).toList())));
        }
        final String kind = words.isEmpty() ? "" : SOURCES.getOrDefault(words.getFirst().toLowerCase(Locale.ROOT), "");
        final List<String> named = new ArrayList<>();
        words.stream().skip(1).filter(word -> !word.startsWith("-")).forEach(word -> named.add(bare(word)));
        return switch (kind) {
            case "service" -> services(named);
            case "process" -> processes(named);
            case "files" -> files(named.isEmpty() ? "" : named.getFirst(),
                    words.stream().anyMatch(word -> word.equalsIgnoreCase("-recurse")));
            default -> lines(stage);
        };
    }

    private List<MegashellItem> services(final List<String> named) {
        final List<MegashellItem> items = new ArrayList<>();
        for (final ServiceReport one : this.computer.serviceReports()) {
            final String name = one.unit().name();
            if (named.isEmpty() || Glob.matches(named.getFirst(), name, true)) {
                items.add(item(name, "Status", one.run().active() ? "Running" : "Stopped", NAME, name, "StartType",
                        startType(one.unit().startup()), "DisplayName", one.unit().description()));
            }
        }
        return items;
    }

    private List<MegashellItem> processes(final List<String> named) {
        final List<ICliComputer.SigmaProcess> running = new ArrayList<>(this.computer.systemProcesses());
        running.addAll(this.computer.sigmaProcesses());
        final List<MegashellItem> items = new ArrayList<>();
        for (final ICliComputer.SigmaProcess one : running) {
            final String file = one.file() == null || one.file().isBlank() ? one.name() : one.file();
            final String leaf = file.substring(Math.max(file.lastIndexOf('\\'), file.lastIndexOf('/')) + 1);
            final String name = leaf.toLowerCase(Locale.ROOT).endsWith(".exe") ? leaf.substring(0, leaf.length() - 4)
                    : leaf;
            if (named.isEmpty() || Glob.matches(named.getFirst(), name, true)) {
                items.add(item(name, "Id", String.valueOf(one.id()), "WS", String.valueOf(one.heldBytes()),
                        "ProcessName", name));
            }
        }
        return items;
    }

    @Nullable
    private List<MegashellItem> files(final String folder, final boolean deep) {
        final ICliComputer.FsResult listed = this.computer.listDisk(folder);
        if (!listed.ok()) {
            this.out.error(listed.message());
            return null;
        }
        final List<MegashellItem> items = new ArrayList<>();
        final String at = DosPath.resolve(this.computer.currentLocation(), folder).dosPath();
        for (final ICliComputer.FsEntry entry : listed.entries()) {
            items.add(item(entry.name(), "Mode", entry.isDir() ? "d-----" : entry.readOnly() ? "-ar---" : "-a----",
                    "LastWriteTime", Stamps.of(entry.modified()), "Length",
                    entry.isDir() ? "" : String.valueOf(entry.weightMbEq()), NAME, entry.name()));
            if (deep && entry.isDir()) {
                final List<MegashellItem> inside = files(DosCarrying.inside(at, entry.name()), true);
                items.addAll(inside == null ? List.of() : inside);
            }
        }
        return items;
    }

    /* Any other command, whose printed lines are what it hands on. */
    @Nullable
    private List<MegashellItem> lines(final String stage) {
        if (stage.startsWith("\"") && stage.endsWith("\"") || stage.startsWith("'") && stage.endsWith("'")) {
            // Words in quotes are a value of their own here, handed on as they are, a line of them at a time.
            return linesOf(List.of(bare(stage).split("\n", -1)));
        }
        final CliShell.Response said = MegashellShell.command(this.shell, stage, this.computer);
        if (said.lines().stream().anyMatch(line -> line.style() == CliStyle.ERROR)) {
            said.lines().forEach(this.out::line);
            return null;
        }
        return linesOf(DosPrompt.textOf(said.lines()));
    }

    @Nullable
    private List<MegashellItem> filtered(final String stage, final List<MegashellItem> items) {
        final String verb = CliContext.firstWord(stage);
        final String rest = stage.substring(Math.min(stage.length(), verb.length())).strip();
        return switch (FILTERS.getOrDefault(verb.toLowerCase(Locale.ROOT), "")) {
            case "where" -> kept(rest, items);
            case "sort" -> sorted(MegashellLine.words(rest), items);
            case "select" -> picked(MegashellLine.words(rest), items);
            case "measure" -> List.of(item("", "Count", String.valueOf(items.size())));
            case "string" -> held(MegashellLine.words(rest), items);
            case "each" -> each(rest, items);
            case "table" -> items;
            default -> tool(verb, rest, items);
        };
    }

    /* { $_.Name -like "a*" -and $_.WS -gt 1MB }, or the short form of one condition, Name -like a*. */
    @Nullable
    private List<MegashellItem> kept(final String typed, final List<MegashellItem> items) {
        final String condition = unbraced(typed);
        final List<String> words = MegashellLine.words(condition);
        Predicate<MegashellItem> all = null;
        boolean either = false;
        int at = 0;
        while (at + 2 < words.size()) {
            final Predicate<MegashellItem> one = condition(words.get(at), words.get(at + 1), bare(words.get(at + 2)));
            if (one == null) {
                this.out.error(BAD_CONDITION);
                return null;
            }
            all = all == null ? one : either ? all.or(one) : all.and(one);
            at += 3;
            if (at < words.size()) {
                either = words.get(at).equalsIgnoreCase("-or");
                if (!either && !words.get(at).equalsIgnoreCase("-and")) {
                    all = null;
                    break;
                }
                at++;
            }
        }
        if (all == null) {
            this.out.error(BAD_CONDITION);
            return null;
        }
        return items.stream().filter(all).toList();
    }

    @Nullable
    private static Predicate<MegashellItem> condition(final String left, final String operator, final String right) {
        final Predicate<Integer> order = switch (operator.toLowerCase(Locale.ROOT)) {
            case "-eq" -> found -> found == 0;
            case "-ne" -> found -> found != 0;
            case "-gt" -> found -> found > 0;
            case "-ge" -> found -> found >= 0;
            case "-lt" -> found -> found < 0;
            case "-le" -> found -> found <= 0;
            default -> null;
        };
        if (order != null) {
            return item -> order.test(MegashellItem.compare(value(item, left), right));
        }
        return switch (operator.toLowerCase(Locale.ROOT)) {
            case "-like" -> item -> Glob.matches(right, value(item, left), true);
            case "-notlike" -> item -> !Glob.matches(right, value(item, left), true);
            case "-match" -> item -> value(item, left).toLowerCase(Locale.ROOT)
                    .contains(right.toLowerCase(Locale.ROOT));
            case "-notmatch" -> item -> !value(item, left).toLowerCase(Locale.ROOT)
                    .contains(right.toLowerCase(Locale.ROOT));
            default -> null;
        };
    }

    private static List<MegashellItem> sorted(final List<String> words, final List<MegashellItem> items) {
        boolean down = false;
        String by = "";
        for (final String word : words) {
            if (word.toLowerCase(Locale.ROOT).startsWith("-desc")) {
                down = true;
            } else if (!word.startsWith("-") && by.isEmpty()) {
                by = bare(word).split(",")[0];
            }
        }
        final String property = by;
        final List<MegashellItem> out = new ArrayList<>(items);
        out.sort((left, right) -> property.isEmpty() ? MegashellItem.compare(left.text(), right.text())
                : MegashellItem.compare(left.get(property), right.get(property)));
        if (down) {
            Collections.reverse(out);
        }
        return out;
    }

    @Nullable
    private List<MegashellItem> picked(final List<String> words, final List<MegashellItem> items) {
        final List<String> names = new ArrayList<>();
        List<MegashellItem> out = items;
        for (int i = 0; i < words.size(); i++) {
            final String word = words.get(i).toLowerCase(Locale.ROOT);
            if (word.equals("-first") || word.equals("-last")) {
                final int many = i + 1 < words.size() ? MachineFacts.whole(words.get(++i)) : -1;
                if (many < 0) {
                    this.out.error(NOT_A_COUNT);
                    return null;
                }
                final int kept = Math.min(many, out.size());
                out = word.equals("-first") ? out.subList(0, kept) : out.subList(out.size() - kept, out.size());
            } else if (!word.startsWith("-")) {
                List.of(words.get(i).split(",")).stream().map(MegashellPipe::bare).filter(name -> !name.isEmpty())
                        .forEach(names::add);
            }
        }
        return names.isEmpty() ? out : out.stream().map(item -> item.only(names)).toList();
    }

    private static List<MegashellItem> held(final List<String> words, final List<MegashellItem> items) {
        final String sought = words.stream().filter(word -> !word.startsWith("-")).map(MegashellPipe::bare).findFirst()
                .orElse("").toLowerCase(Locale.ROOT);
        return items.stream().filter(item -> item.text().toLowerCase(Locale.ROOT).contains(sought)).toList();
    }

    /* ForEach-Object: its block run once for each thing, which it names $_. */
    private List<MegashellItem> each(final String typed, final List<MegashellItem> items) {
        final List<MegashellItem> made = new ArrayList<>();
        for (final MegashellItem item : items) {
            for (final String statement : MegashellLine.statements(unbraced(typed))) {
                final String line = MegashellNames.withItem(statement, item);
                final CliShell.Response said = MegashellShell.statement(this.shell, line, this.computer);
                made.addAll(linesOf(DosPrompt.textOf(said.lines())));
            }
        }
        return made;
    }

    /* One of the prompt's own tools, handed what came before it as it would have been printed. */
    @Nullable
    private List<MegashellItem> tool(final String verb, final String rest, final List<MegashellItem> items) {
        final String prompts = MegashellLine.promptVerb(verb);
        final ICliCommand command = this.shell.find(prompts == null ? verb : prompts, this.computer);
        if (command == null || !command.available(this.computer)) {
            MegashellShell.notRecognized(this.out, verb);
            return null;
        }
        final CliOutput page = new CliOutput(this.out.width());
        command.run(new CliContext(CliTokenizer.tokenize(rest), this.computer, page, this.shell,
                MegashellItem.shown(items, Integer.MAX_VALUE), rest));
        return linesOf(DosPrompt.textOf(page.lines()));
    }

    private static List<MegashellItem> linesOf(final List<String> lines) {
        return lines.stream().map(MegashellItem::line).toList();
    }

    /* Whether a word is one of those that only say the rest of the line back. */
    private static boolean says(final String word) {
        return "echo".equals(MegashellLine.promptVerb(word));
    }

    /* What the left of a condition stands for in one thing: $_ is all of it, and $_.Name or Name that property. */
    private static String value(final MegashellItem item, final String left) {
        if (left.equals("$_")) {
            return item.text();
        }
        return item.get(left.startsWith("$_.") ? left.substring(3) : left);
    }

    private static MegashellItem item(final String text, final String... pairs) {
        final Map<String, String> properties = new LinkedHashMap<>();
        for (int i = 0; i + 1 < pairs.length; i += 2) {
            properties.put(pairs[i], pairs[i + 1]);
        }
        return new MegashellItem(properties, text);
    }

    private static String startType(final ServiceUnit.Startup startup) {
        return switch (startup) {
            case AUTOMATIC -> "Automatic";
            case MANUAL -> "Manual";
            case DISABLED -> "Disabled";
        };
    }

    /** A word without the quotes round it. */
    static String bare(final String word) {
        final boolean quoted = word.length() > 1 && (word.charAt(0) == '"' || word.charAt(0) == '\'')
                && word.charAt(word.length() - 1) == word.charAt(0);
        return quoted ? word.substring(1, word.length() - 1) : word;
    }

    private static String unbraced(final String block) {
        final String text = block.strip();
        return text.startsWith("{") && text.endsWith("}") ? text.substring(1, text.length() - 1).strip() : text;
    }
}
