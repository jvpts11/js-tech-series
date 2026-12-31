/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import org.jetbrains.annotations.Nullable;

/**
 * What a line typed at Megashell, the Frames' second shell, comes to on the machine underneath it.
 *
 * <p>Megashell's cmdlets (Get-ChildItem, Set-Location, Stop-Process) and the short names it answers to (ls, cd, kill)
 * are the Command Prompt's commands by other names, so each is turned into the prompt's own line with its parameters
 * put the prompt's way (-Recurse is /s, -Id is /PID). A batch file and any program on the disk run as they would at
 * the prompt, the way Megashell hands them to cmd; a word shaped like a cmdlet that is none is not recognized, as
 * Megashell says. A Megashell script, a {@code .ms1} file, runs line by line in Megashell itself.
 */
public final class MegashellLine {

    /** What Megashell's own scripts are called after. */
    public static final String SCRIPT_EXTENSION = ".ms1";

    /* Each cmdlet and short name, lower-cased, with the prompt's command it is. */
    private static final Map<String, String> VERBS = Map.ofEntries(
            Map.entry("get-childitem", "dir"), Map.entry("gci", "dir"), Map.entry("ls", "dir"),
            Map.entry("dir", "dir"),
            Map.entry("set-location", "cd"), Map.entry("sl", "cd"), Map.entry("cd", "cd"), Map.entry("chdir", "cd"),
            Map.entry("get-location", "cd"), Map.entry("gl", "cd"), Map.entry("pwd", "cd"),
            Map.entry("get-content", "type"), Map.entry("gc", "type"), Map.entry("cat", "type"),
            Map.entry("type", "type"),
            Map.entry("copy-item", "copy"), Map.entry("cpi", "copy"), Map.entry("cp", "copy"),
            Map.entry("copy", "copy"),
            Map.entry("move-item", "move"), Map.entry("mi", "move"), Map.entry("mv", "move"),
            Map.entry("move", "move"),
            Map.entry("remove-item", "del"), Map.entry("ri", "del"), Map.entry("rm", "del"), Map.entry("del", "del"),
            Map.entry("erase", "del"), Map.entry("rmdir", "rmdir"), Map.entry("rd", "rmdir"),
            Map.entry("rename-item", "ren"), Map.entry("rni", "ren"), Map.entry("ren", "ren"),
            Map.entry("mkdir", "mkdir"), Map.entry("md", "mkdir"),
            Map.entry("get-process", "tasklist"), Map.entry("gps", "tasklist"), Map.entry("ps", "tasklist"),
            Map.entry("stop-process", "taskkill"), Map.entry("spps", "taskkill"), Map.entry("kill", "taskkill"),
            Map.entry("write-output", "echo"), Map.entry("write-host", "echo"), Map.entry("write", "echo"),
            Map.entry("echo", "echo"),
            Map.entry("clear-host", "cls"), Map.entry("cls", "cls"), Map.entry("clear", "cls"),
            Map.entry("get-help", "help"), Map.entry("help", "help"), Map.entry("man", "help"),
            Map.entry("get-command", "help"), Map.entry("gcm", "help"),
            Map.entry("start-process", "start"), Map.entry("saps", "start"), Map.entry("start", "start"),
            Map.entry("get-date", "date"), Map.entry("date", "date"));
    /* The cmdlets as Megashell itself writes them, which is how a half-typed one is finished. */
    private static final List<String> CMDLETS = List.of("Get-ChildItem", "Set-Location", "Get-Location",
            "Get-Content", "Copy-Item", "Move-Item", "Remove-Item", "Rename-Item", "Get-Process", "Stop-Process",
            "Write-Output", "Write-Host", "Clear-Host", "Get-Help", "Get-Command", "Start-Process", "Get-Date");
    /* The parameters each command's cmdlet takes. */
    private static final Map<String, List<String>> PARAMETERS = Map.of(
            "dir", List.of("-Path", "-LiteralPath", "-Recurse", "-Force"),
            "cd", List.of("-Path", "-LiteralPath"),
            "type", List.of("-Path", "-LiteralPath"),
            "copy", List.of("-Path", "-LiteralPath", "-Destination", "-Force"),
            "move", List.of("-Path", "-LiteralPath", "-Destination", "-Force"),
            "del", List.of("-Path", "-LiteralPath", "-Recurse", "-Force"),
            "rmdir", List.of("-Path", "-LiteralPath", "-Recurse", "-Force"),
            "ren", List.of("-Path", "-LiteralPath", "-NewName"),
            "taskkill", List.of("-Id", "-Name"),
            "start", List.of("-FilePath"));
    /* The parameters that only say what the next word is, which the prompt reads from its place instead. */
    private static final Set<String> PLACE_PARAMETERS = Set.of("-path", "-literalpath", "-destination", "-force",
            "-filepath", "-newname");
    /* The commands -Recurse means /s for. */
    private static final Set<String> RECURSIVE = Set.of("dir", "del", "rmdir");
    /* A word shaped like a cmdlet: a verb, a hyphen, a noun. */
    private static final Pattern CMDLET_SHAPE = Pattern.compile("[A-Za-z]+-[A-Za-z]+");

    private MegashellLine() {
    }

    /** What the typed line comes to. */
    public static Turn of(final String typed) {
        final String line = typed == null ? "" : typed.strip();
        final List<String> words = words(line);
        if (words.isEmpty()) {
            return new Turn(Kind.NOTHING, "");
        }
        final String first = words.get(0);
        final String name = first.toLowerCase(Locale.ROOT);
        if (name.equals("exit")) {
            return new Turn(Kind.EXIT, "");
        }
        if (name.equals("cmd")) {
            // cmd /c runs one line at the prompt and comes back; cmd alone stays at the prompt until exit.
            return words.size() > 2 && words.get(1).equalsIgnoreCase("/c")
                    ? new Turn(Kind.COMMAND, String.join(" ", words.subList(2, words.size())))
                    : new Turn(Kind.CMD, "");
        }
        final String bare = withoutHere(first);
        if (bare.toLowerCase(Locale.ROOT).endsWith(SCRIPT_EXTENSION)) {
            return new Turn(Kind.SCRIPT, bare);
        }
        final String verb = VERBS.get(name);
        if (verb != null) {
            return new Turn(Kind.COMMAND, joined(verb, arguments(verb, words.subList(1, words.size()))));
        }
        if (CMDLET_SHAPE.matcher(first).matches()) {
            return new Turn(Kind.UNKNOWN, first);
        }
        // A batch file or a program: Megashell runs it as the prompt would.
        final List<String> rest = new ArrayList<>(words);
        rest.set(0, bare);
        return new Turn(Kind.COMMAND, String.join(" ", rest));
    }

    /** Every word Megashell has a command for, the cmdlets written as it writes them and the short names after them. */
    public static List<String> words() {
        final List<String> out = new ArrayList<>(CMDLETS);
        VERBS.keySet().stream().filter(word -> word.indexOf('-') < 0).sorted().forEach(out::add);
        return out;
    }

    /** The prompt's command a cmdlet or a short name is, or null for a word that is neither. */
    @Nullable
    public static String promptVerb(final String word) {
        return VERBS.get(word.toLowerCase(Locale.ROOT));
    }

    /** The parameters the cmdlets of the prompt's command {@code verb} take, or none. */
    public static List<String> parameters(final String verb) {
        return PARAMETERS.getOrDefault(verb, List.of());
    }

    /** The words after a cmdlet as the prompt's command {@code verb} is given them. */
    public static List<String> promptArguments(final String verb, final List<String> words) {
        return arguments(verb, words);
    }

    /** The words of a line, a quoted stretch kept whole with its quotes. */
    static List<String> words(final String line) {
        final List<String> out = new ArrayList<>();
        final StringBuilder word = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            final char c = line.charAt(i);
            if (c == '"') {
                quoted = !quoted;
                word.append(c);
            } else if (Character.isWhitespace(c) && !quoted) {
                if (!word.isEmpty()) {
                    out.add(word.toString());
                    word.setLength(0);
                }
            } else {
                word.append(c);
            }
        }
        if (!word.isEmpty()) {
            out.add(word.toString());
        }
        return out;
    }

    /** The statements of a line, those between its semicolons; one inside quotes or braces is part of its statement. */
    static List<String> statements(final String line) {
        return parts(line, ';');
    }

    /** The commands of a statement that has pipes on it, the one alone of a statement that has none. */
    static List<String> stages(final String statement) {
        return parts(statement, '|');
    }

    /** A statement taken apart from the file an arrow on it sends what it makes to. */
    static Sent sent(final String statement) {
        int depth = 0;
        char quote = 0;
        for (int i = 0; i < statement.length(); i++) {
            final char c = statement.charAt(i);
            quote = quoteAfter(quote, c);
            if (quote != 0) {
                continue;
            }
            depth += c == '{' || c == '(' ? 1 : c == '}' || c == ')' ? -1 : 0;
            if (c == '>' && depth <= 0) {
                final boolean append = statement.startsWith(">>", i);
                return new Sent(statement.substring(0, i).strip(),
                        MegashellPipe.bare(statement.substring(i + (append ? 2 : 1)).strip()), append);
            }
        }
        return new Sent(statement.strip(), null, false);
    }

    /** How many braces a line leaves open, less than none for one that closes more, those in quotes left out. */
    static int bracesLeftOpen(final String line) {
        int open = 0;
        char quote = 0;
        for (int i = 0; i < line.length(); i++) {
            final char c = line.charAt(i);
            quote = quoteAfter(quote, c);
            open += quote != 0 ? 0 : c == '{' ? 1 : c == '}' ? -1 : 0;
        }
        return open;
    }

    /* A line cut at every {@code mark} that stands outside quotes, braces and brackets; what is empty is left out. */
    private static List<String> parts(final String line, final char mark) {
        final List<String> out = new ArrayList<>();
        int depth = 0;
        char quote = 0;
        int from = 0;
        for (int i = 0; i <= line.length(); i++) {
            final char c = i < line.length() ? line.charAt(i) : mark;
            quote = i < line.length() ? quoteAfter(quote, c) : 0;
            if (quote == 0 && i < line.length()) {
                depth += c == '{' || c == '(' ? 1 : c == '}' || c == ')' ? -1 : 0;
            }
            if (i == line.length() || c == mark && quote == 0 && depth <= 0) {
                final String part = line.substring(from, i).strip();
                if (!part.isEmpty()) {
                    out.add(part);
                }
                from = i + 1;
            }
        }
        return out;
    }

    /* The quote a letter leaves the line inside of, or none: either kind closes only itself. */
    private static char quoteAfter(final char quote, final char c) {
        if (quote == 0) {
            return c == '"' || c == '\'' ? c : 0;
        }
        return c == quote ? 0 : quote;
    }

    /* A name run from where the shell stands, .\name, is the name. */
    private static String withoutHere(final String word) {
        return word.startsWith(".\\") || word.startsWith("./") ? word.substring(2) : word;
    }

    /* The parameters put the prompt's way: echo keeps every word as it is written. */
    private static List<String> arguments(final String verb, final List<String> words) {
        if (verb.equals("echo")) {
            return words;
        }
        final List<String> out = new ArrayList<>();
        for (int i = 0; i < words.size(); i++) {
            final String word = words.get(i);
            final String lower = word.toLowerCase(Locale.ROOT);
            if (verb.equals("taskkill")) {
                if ((lower.equals("-id") || lower.equals("-name")) && i + 1 < words.size()) {
                    out.add(lower.equals("-id") ? "/PID" : "/IM");
                    out.add(words.get(++i));
                } else if (!lower.startsWith("-")) {
                    out.add(word.chars().allMatch(Character::isDigit) ? "/PID" : "/IM");
                    out.add(word);
                }
            } else if (lower.equals("-recurse")) {
                if (RECURSIVE.contains(verb)) {
                    out.add("/s");
                }
            } else if (lower.equals("-itemtype") && i + 1 < words.size()) {
                i++;
            } else if (!PLACE_PARAMETERS.contains(lower)) {
                out.add(word);
            }
        }
        // Copy-Item writes over what is there without a word, and Move-Item does when told to with -Force.
        if (verb.equals("copy") || verb.equals("move") && words.stream().anyMatch("-force"::equalsIgnoreCase)) {
            out.addFirst("/Y");
        }
        return out;
    }

    private static String joined(final String verb, final List<String> arguments) {
        return arguments.isEmpty() ? verb : verb + " " + String.join(" ", arguments);
    }

    /** What a line comes to: run at the prompt, not recognized, leave, the prompt itself, or a script. */
    public enum Kind {
        /** An empty line. */
        NOTHING,
        /** A line for the prompt underneath, given in {@link Turn#line}. */
        COMMAND,
        /** A cmdlet Megashell has not got, named in {@link Turn#line}. */
        UNKNOWN,
        /** {@code exit}: leaves Megashell. */
        EXIT,
        /** {@code cmd}: the Command Prompt, inside Megashell, until its own {@code exit}. */
        CMD,
        /** A Megashell script to run line by line, its path in {@link Turn#line}. */
        SCRIPT
    }

    /**
     * A statement and where what it makes goes.
     *
     * @param command the statement without its arrow
     * @param file    the file it is written to, empty for nowhere at all ({@code $null}), or null for the glass
     * @param append  whether writing adds to the file rather than replacing it
     */
    record Sent(String command, @Nullable String file, boolean append) {
    }

    /** What a line comes to, and the line or name it carries. */
    public record Turn(Kind kind, String line) {
    }
}
