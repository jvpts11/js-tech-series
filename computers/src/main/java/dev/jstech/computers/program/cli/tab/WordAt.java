/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli.tab;

import dev.jstech.computers.program.cli.CliShell;
import dev.jstech.computers.program.cli.ICliCommand;
import dev.jstech.computers.program.cli.ICliComputer;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.regex.Pattern;

/**
 * A word being typed after a command, which the command is asked to say what may stand at.
 *
 * @param computer the computer whose prompt the line is at
 * @param shell    the shell that reads the line, with the commands it knows
 * @param before   the words typed after the command's own and before this one, their quotes taken off
 * @param typed    what is typed of this one so far, or empty
 */
public record WordAt(ICliComputer computer, CliShell shell, List<String> before, String typed) {

    /* What a command whose words in brackets are all of the usual kind says of them. */
    private static final Map<String, Function<WordAt, Offered>> NONE = Map.of();
    /* What a usage may hold that is typed as it stands: a switch, a verb, a verb with a value after an equals sign. */
    private static final Pattern AS_IT_STANDS =
            Pattern.compile("/|(?:--?|/)?@?[A-Za-z0-9][A-Za-z0-9._=@+/-]*");
    /* A word all in capitals, or one in quotes, is how a manual writes what the reader puts in its place. */
    private static final Pattern FILLED_IN = Pattern.compile("[A-Z][A-Z0-9_]*(?:=.*)?|[\"'].*");
    /* The beginning of a word whose value cannot be listed, worth writing all the same: "name=", "user:". */
    private static final Pattern WORTH_BEGINNING = Pattern.compile("-{0,2}[A-Za-z][A-Za-z-]*[=:]");
    /*
     * The bare words the usages stand for something with that nobody can list. A usage written for a player to read
     * puts them in brackets or not as its own tool's manual does.
     */
    private static final Set<String> UNLISTED = Set.of("address", "arg", "arguments", "computer", "copies", "count",
            "data", "days", "device", "disk", "header", "id", "interface", "key", "label", "line", "message", "method",
            "name", "node", "number", "partition", "port", "program", "quantity", "repository", "revision", "root",
            "script", "section", "socket", "term", "text", "url", "value", "word");

    public WordAt {
        before = List.copyOf(before);
    }

    /** The word typed at {@code index} after the command, or an empty one. */
    public String word(final int index) {
        return index >= 0 && index < this.before.size() ? this.before.get(index) : "";
    }

    /** Whether any of {@code words} was typed before this one. */
    public boolean has(final Set<String> words) {
        return this.before.stream().anyMatch(words::contains);
    }

    /**
     * What a usage written for the command's own page says may stand here: its verbs and switches as they are typed,
     * and what its words in brackets stand for where the machine can list it. A word nobody can list offers nothing.
     */
    public Offered following(final String usage, final List<ICliCommand.Option> options) {
        return this.following(usage, options, NONE);
    }

    /** The same, where {@code named} says what some of the words in angle brackets stand for in this command. */
    public Offered following(final String usage, final List<ICliCommand.Option> options,
                             final Map<String, Function<WordAt, Offered>> named) {
        Offered offered = this.read(usage, WordAt::stands, named);
        for (final ICliCommand.Option option : options) {
            final String flag = option.flag().split("\\s+", 2)[0];
            if (UsageWords.isSwitch(flag)) {
                final int colon = flag.indexOf(':');
                offered = offered.and(colon > 0 ? Offered.goingOn(flag.substring(0, colon + 1))
                        : Offered.words(flag));
            }
        }
        return offered;
    }

    /**
     * What a line written like {@code grammar} says may stand here. It is written as a usage is, except that only a
     * word in angle brackets stands for something: every other word is typed as it is.
     */
    public Offered following(final String grammar) {
        return this.following(grammar, NONE);
    }

    /** The same, where {@code named} says what some of the words in angle brackets stand for in this command. */
    public Offered following(final String grammar, final Map<String, Function<WordAt, Offered>> named) {
        return this.read(grammar, word -> false, named);
    }

    private Offered read(final String usage, final Predicate<String> stands,
                         final Map<String, Function<WordAt, Offered>> named) {
        final UsageWords read = UsageWords.of(usage, stands);
        final boolean strokes = LineRules.of(this.computer).lettered();
        Offered offered = Offered.NOTHING;
        for (final String expected : read.expected(this.before, strokes)) {
            offered = offered.and(this.offeredFor(expected, stands, named));
        }
        if (UsageWords.isSwitch(this.typed + "-")) {
            for (final String flag : read.switches()) {
                if (!this.before.contains(flag)) {
                    offered = offered.and(Offered.words(flag));
                }
            }
        }
        return offered;
    }

    /* What one word of a usage comes to here. */
    private Offered offeredFor(final String expected, final Predicate<String> stands,
                               final Map<String, Function<WordAt, Offered>> named) {
        final int open = expected.indexOf('<');
        if (open < 0) {
            if (stands.test(expected)) {
                return this.thing(expected, named);
            }
            return AS_IT_STANDS.matcher(expected).matches() ? Offered.words(expected) : Offered.NOTHING;
        }
        final int close = expected.indexOf('>', open);
        final String lead = expected.substring(0, open);
        if (close < 0 || expected.indexOf('<', close) >= 0) {
            return Offered.NOTHING;
        }
        final Offered thing = this.thing(expected.substring(open + 1, close), named);
        if (thing.isNothing() && WORTH_BEGINNING.matcher(lead).matches()) {
            return Offered.goingOn(lead);
        }
        return thing.after(lead);
    }

    private Offered thing(final String name, final Map<String, Function<WordAt, Offered>> named) {
        final Function<WordAt, Offered> own = named.get(name);
        return own != null ? own.apply(this) : MachineNames.called(name, this);
    }

    /* Whether a bare word of a page's usage stands for something rather than being typed as it is. */
    private static boolean stands(final String word) {
        return UNLISTED.contains(word) || MachineNames.knows(word) || FILLED_IN.matcher(word).matches();
    }
}
