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
import dev.jstech.computers.program.cli.MegashellLine;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * How the word at the caret of a line can be finished on a computer: what Tab offers, worked out where the files,
 * the commands and the network are.
 *
 * <p>The first word of a command is one of the commands the computer has here and now, or a program when it is
 * written as a path. What follows it is what the command itself says may stand there ({@link ICliCommand#next}); a
 * word that begins another line, after {@code sudo} or in a scheduled job, is finished as the first word of one. The
 * file of an arrow is a file whatever the command is.
 */
public final class LineCompleter {

    private final CliShell shell;
    private final ICliComputer computer;
    private final LineRules rules;
    private final String line;
    private final int caret;

    /** The most choices handed out at once, far past what anybody goes round. */
    public static final int MOST_CHOICES = 128;
    /** The longest a choice may be, which is past any path worth typing. */
    public static final int LONGEST_CHOICE = 256;

    private static final String CMD = "cmd";
    private static final String RUN_ONE = "/c";
    private static final String BY_NUMBER = "-id";
    private static final Comparator<LineChoice> IN_ORDER =
            Comparator.comparing(LineChoice::word, LineCompleter::compare);

    private LineCompleter(final CliShell shell, final ICliComputer computer, final String line, final int caret) {
        this.shell = shell;
        this.computer = computer;
        this.rules = LineRules.of(computer);
        this.line = line;
        this.caret = caret;
    }

    /** The ways to finish the word at {@code caret} of {@code line}, typed at {@code shell} on {@code computer}. */
    public static LineChoices at(final CliShell shell, final ICliComputer computer, final String line,
                                 final int caret) {
        if (line == null || caret < 0 || caret > line.length()) {
            return LineChoices.NONE;
        }
        return new LineCompleter(shell, computer, line, caret)
                .from(0, computer.liveInstall() == null && computer.megashell());
    }

    /**
     * The ways to finish {@code word} out of {@code names}, which a terminal knows by itself and reads whatever the
     * size of their letters.
     *
     * @param listed whether the system's terminal shows the names that fit
     */
    public static LineChoices among(final List<String> names, final TypedWord word, final boolean listed) {
        return answer(new LineRules('\\', true, listed), word, names.stream().map(LineChoice::new).toList());
    }

    /**
     * What an answer holds, for the word at {@code word}, out of {@code offered}: what fits what is typed, in order,
     * once each, and written so that the shell reads it back as one word.
     */
    static LineChoices answer(final LineRules rules, final TypedWord word, final Collection<LineChoice> offered) {
        final Map<String, LineChoice> fits = new LinkedHashMap<>();
        boolean moreThanSwitches = false;
        for (final LineChoice choice : offered) {
            if (rules.begins(choice.word(), word.text()) && choice.word().length() <= LONGEST_CHOICE
                    && LineQuotes.writable(choice.word())) {
                fits.putIfAbsent(rules.ignoresCase() ? choice.word().toLowerCase(Locale.ROOT) : choice.word(), choice);
                moreThanSwitches |= !isSwitch(rules, choice.word());
            }
        }
        final List<LineChoice> ordered = new ArrayList<>(fits.values());
        if (word.text().isEmpty() && moreThanSwitches) {
            // Asked with nothing typed, a command that takes a file is asked for the file, not for its switches.
            ordered.removeIf(choice -> isSwitch(rules, choice.word()));
        }
        ordered.sort(IN_ORDER);
        if (ordered.isEmpty()) {
            return LineChoices.NONE;
        }
        final String shared = ordered.size() == 1 ? ""
                : rules.shared(ordered.stream().map(LineChoice::word).toList());
        return new LineChoices(word.start(), word.end(), word.quote(),
                shared.length() > word.text().length() ? shared : "",
                ordered.size() > MOST_CHOICES ? ordered.subList(0, MOST_CHOICES) : ordered, ordered.size(),
                rules.listed());
    }

    /* The ways to finish the word at the caret, for the line that begins at from. */
    private LineChoices from(final int from, final boolean megashell) {
        final TypedWord word = TypedWord.at(this.line, from, this.caret);
        if (word.file()) {
            return this.answer(word, Offered.anyFile());
        }
        if (word.before().isEmpty()) {
            return this.answer(word, this.commandWord(word.text(), megashell && !word.piped()));
        }
        final int handedOn = this.handedOn(word);
        if (handedOn > from) {
            return this.from(handedOn, false);
        }
        final Offered offered = megashell && !word.piped() ? this.megashellArgument(word)
                : this.argument(word.words(), word.text());
        if (offered.line() == Offered.NO_LINE) {
            return this.answer(word, offered);
        }
        final int first = offered.line() + 1;
        final int begins = first < word.before().size() ? word.before().get(first).start() : word.start();
        return begins > from ? this.from(begins, false) : LineChoices.NONE;
    }

    private LineChoices answer(final TypedWord word, final Offered offered) {
        final List<LineChoice> all = new ArrayList<>(offered.words());
        for (final Offered.Files files : offered.files()) {
            if (this.rules.begins(word.text(), files.lead())) {
                all.addAll(FileChoices.of(this.computer, this.rules, word.text().substring(files.lead().length()),
                        files));
            } else {
                all.add(new LineChoice(files.lead(), true, files.lead()));
            }
        }
        if (this.computer.liveInstall() != null) {
            // A live medium's shell takes its line apart at the spaces and knows no quotes.
            all.removeIf(choice -> LineQuotes.needed(choice.word()));
        }
        return answer(this.rules, word, all);
    }

    /* The first word of a command: a command, or a program by its path. */
    private Offered commandWord(final String typed, final boolean megashell) {
        final boolean path = typed.indexOf('/') >= 0 || (this.rules.lettered()
                ? typed.indexOf('\\') >= 0 || typed.length() > 1 && typed.charAt(1) == ':' : typed.equals("~"));
        if (path) {
            return this.computer.liveInstall() != null ? Offered.NOTHING : Offered.programs();
        }
        final Offered commands = MachineNames.commands(this.wordAt(List.of(), typed));
        return megashell ? Offered.words(this.megashellWords()).and(commands) : commands;
    }

    /* The words Megashell answers to whose command this system has, its own way back to the Command Prompt too. */
    private List<String> megashellWords() {
        final List<String> out = new ArrayList<>();
        for (final String word : MegashellLine.words()) {
            final ICliCommand command = this.shell.find(MegashellLine.promptVerb(word), this.computer);
            if (command != null && command.available(this.computer)) {
                out.add(word);
            }
        }
        out.add(CMD);
        return out;
    }

    /* A word after a cmdlet: one of its parameters, or what the prompt's command it stands for takes there. */
    private Offered megashellArgument(final TypedWord word) {
        final List<String> words = word.words();
        final String first = words.getFirst();
        if (first.equalsIgnoreCase(CMD)) {
            return words.size() == 1 ? Offered.words(RUN_ONE)
                    : words.get(1).equalsIgnoreCase(RUN_ONE) ? Offered.lineFrom(1) : Offered.NOTHING;
        }
        final String verb = MegashellLine.promptVerb(first);
        if (verb == null) {
            return this.argument(words, word.text());
        }
        if (word.text().startsWith("-")) {
            return Offered.words(MegashellLine.parameters(verb));
        }
        final List<String> typed = words.subList(1, words.size());
        if (verb.equals("taskkill")) {
            final WordAt at = this.wordAt(typed, word.text());
            return !typed.isEmpty() && typed.getLast().equalsIgnoreCase(BY_NUMBER) ? MachineNames.processes(at)
                    : MachineNames.processNames(at);
        }
        final List<String> asPrompt = new ArrayList<>(List.of(verb));
        asPrompt.addAll(MegashellLine.promptArguments(verb, typed));
        return this.argument(asPrompt, word.text());
    }

    /* A word after a command: what the command says may stand there. */
    private Offered argument(final List<String> words, final String typed) {
        final ICliCommand command = this.shell.find(words.getFirst(), this.computer);
        if (command == null || !command.available(this.computer) || command.takesLineAsStatement()) {
            return Offered.NOTHING;
        }
        try {
            return command.next(this.wordAt(words.subList(1, words.size()), typed));
        } catch (final RuntimeException unexpected) {
            // A command that cannot say what comes next, another mod's perhaps, offers nothing; the line stays.
            return Offered.NOTHING;
        }
    }

    /*
     * Where the line begins that the command runs as another one, as sudo runs what is typed after it, or -1 when it
     * runs none or the caret is still at the command's own switches. A word not begun yet stands as a letter, since
     * the command is asked where a line goes on that has not gone on.
     */
    private int handedOn(final TypedWord word) {
        final ICliCommand command = this.shell.find(word.before().getFirst().token().text(), this.computer);
        if (!(command instanceof CliShell.IRunsTheRest runner) || !command.available(this.computer)) {
            return -1;
        }
        final int after = word.before().getFirst().end();
        final String rest = this.line.substring(after, this.caret) + (word.start() == this.caret ? "x" : "");
        final String handed = runner.lineToRun(rest);
        return handed == null || handed.isEmpty() || !rest.endsWith(handed) ? -1
                : after + rest.length() - handed.length();
    }

    private WordAt wordAt(final List<String> before, final String typed) {
        return new WordAt(this.computer, this.shell, before, typed);
    }

    private static boolean isSwitch(final LineRules rules, final String word) {
        return UsageWords.isSwitch(word) && (word.charAt(0) == '-' || rules.lettered());
    }

    /* As a listing is read: capitals and small letters together, and numbers by how much they are. */
    private static int compare(final String one, final String other) {
        if (number(one) && number(other) && one.length() != other.length()) {
            return Integer.compare(one.length(), other.length());
        }
        final int together = String.CASE_INSENSITIVE_ORDER.compare(one, other);
        return together != 0 ? together : one.compareTo(other);
    }

    private static boolean number(final String word) {
        return !word.isEmpty() && word.chars().allMatch(Character::isDigit);
    }
}
