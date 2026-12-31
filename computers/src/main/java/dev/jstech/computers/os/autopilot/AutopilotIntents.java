/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.autopilot;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.jetbrains.annotations.Nullable;

/**
 * What Frames 12's Autopilot reads a request as (computers/docs/design/operating-systems.md): the small model Midsoft
 * runs on the neural processor knows the few things it can do on this computer, and finds them in what was asked,
 * several in one request when it asks for several. Pure, so what a sentence means is decided in one place and tested
 * there.
 */
public final class AutopilotIntents {

    /* The words each thing it can do is asked for by, in the English the model was trained on. */
    private static final List<String> DARK_WORDS = List.of("dark mode", "dark theme", "go dark", "night mode",
            "turn off dark");
    private static final List<String> LIGHT_WORDS = List.of("light mode", "light theme");
    private static final List<String> SPACE_WORDS = List.of("space", "storage", "disk full", "room left");
    private static final List<String> PC_WORDS = List.of("processor", "cpu", "memory", "ram", "this pc", "specs",
            "neural", "npu");
    private static final List<String> OPEN_WORDS = List.of("open ", "launch ", "start ", "run ");
    private static final List<String> INSTALL_WORDS = List.of("install ", "download ");
    private static final List<String> TIME_WORDS = List.of("what time", "the time", "what day", "the date",
            "today s date");
    /* What is only said to be civil before a request and after one: "hey Autopilot, could you ... for me, please?". */
    private static final Pattern CIVIL_BEFORE = Pattern.compile("^(?:(?:hey|hi|hello|ok|okay)\\b[,!]?\\s*)?"
            + "(?:autopilot\\b[,:!]?\\s*)?(?:(?:please|kindly)\\s+)?(?:(?:can|could|would|will) you\\s+"
            + "|i(?:'d| would) like (?:you )?to\\s+|i (?:want|need) (?:you )?to\\s+|let(?:'s| me)\\s+)?"
            + "(?:(?:please|just)\\s+)*", Pattern.CASE_INSENSITIVE);
    private static final Pattern CIVIL_AFTER = Pattern.compile(
            "(?:[\\s,]+(?:please|for me|right now|now|thanks|thank you))*[\\s.!?]*$", Pattern.CASE_INSENSITIVE);
    /* Where a request goes on to ask for a program: "dark mode on and open Paint". */
    private static final Pattern CLAUSES = Pattern.compile(
            "\\s*(?:,|\\band\\b|\\bthen\\b)\\s*(?:then\\s+)?(?=(?:open|launch|start|run|install|download)\\s)",
            Pattern.CASE_INSENSITIVE);
    /* What is said round a program's name: "the calculator app", "up my Paint window". */
    private static final Pattern ROUND_A_NAME = Pattern.compile(
            "^(?:(?:up|the|my|an?)\\s+)+|\\s+(?:app|application|program|window)$", Pattern.CASE_INSENSITIVE);
    private static final List<String> NEGATIONS = List.of("off", "disable", "no", "without", "stop", "exit");
    /* What turns a request around, "don't turn off dark mode", as its words read once the marks are taken out. */
    private static final List<String> REFUSALS = List.of("don t", "dont", "do not", "never");
    /* What parts the words of a request: anything not a letter or a digit. */
    private static final Pattern WORD_BREAK = Pattern.compile("[^a-z0-9]+");
    /* What asks about a file: "what is notes.txt?", "tell me about C:\Users\Dev\Pictures". A name has a dot or a slash. */
    private static final Pattern OF_A_FILE = Pattern.compile("^(?:what(?:'s|\\s+is|\\s+are)?(?:\\s+(?:in|inside))?"
            + "|tell me (?:about|what is in)|describe|explain|summari[sz]e|about)\\s+(?:the\\s+)?(?:file\\s+|folder\\s+)?"
            + "[\"']?((?:[^\"]*[\\\\/][^\"]*)|(?:[^\"\\\\/]*\\.[A-Za-z0-9]{1,8}))[\"']?$", Pattern.CASE_INSENSITIVE);
    /* A folder to be made: "make a folder called tools on the desktop", "create a new folder in Documents". */
    private static final Pattern NEW_FOLDER = Pattern.compile("^(?:make|create|add)\\s+(?:me\\s+)?(?:an?\\s+|the\\s+)?"
            + "(?:new\\s+)?(?:folder|directory)(?:\\s+(?:called|named)?\\s*[\"']?(?!(?:on|in|inside|into|under)\\s)"
            + "(.+?)[\"']?)?(?:\\s+(?:on|in|inside|into|under)\\s+(?:the\\s+|my\\s+)?(.+?))?[.\\s]*$",
            Pattern.CASE_INSENSITIVE);
    private static final String SCREENSHOT = "screenshot";
    private static final String HELP_WORD = "help";
    /* What comes before a folder: "move them to Pictures", "put them in Pictures". */
    private static final List<String> TOWARDS = List.of(" to ", " into ");
    private static final List<String> INSIDE = List.of(" in ", " inside ");

    private AutopilotIntents() {
    }

    /** Something Autopilot can do. */
    public enum Kind {
        /** Turn dark mode on. */
        DARK_ON,
        /** Turn dark mode off. */
        DARK_OFF,
        /** Move the screenshots from the Desktop and Downloads into a folder; its argument is the folder. */
        MOVE_SCREENSHOTS,
        /** Make a folder; its argument is where, a slash, and what it is called, either of them empty when unsaid. */
        MAKE_FOLDER,
        /** Say how much room is left on the disk. */
        FREE_SPACE,
        /** Say what the computer is: its processor, its memory and its neural processor. */
        ABOUT_PC,
        /** Say what a file is, or a folder; its argument is where it is, or its name alone. */
        ABOUT_FILE,
        /** Say what hour and what day it is in the world. */
        TIME,
        /** Open a program; its argument is the program's name as it was asked for. */
        OPEN,
        /** Install a program from the network, once told yes; its argument is the program's name as asked for. */
        INSTALL,
        /** Say what it can do, when it found nothing it can. */
        HELP
    }

    /** One thing found in a request, with what it is about: a folder or a program's name, or nothing. */
    public record Intent(Kind kind, String argument) {
    }

    /** Everything that request asks for, in the order it asks; what it can do, said, when it asks for nothing known. */
    public static List<Intent> parse(final String request) {
        // Where a file is may hold any word there is, so one asked about is asked about alone.
        final Matcher file = OF_A_FILE.matcher(plainly(request));
        if (file.matches()) {
            return List.of(new Intent(Kind.ABOUT_FILE, file.group(1).trim().replace('\\', '/')));
        }
        final List<Intent> byName = new ArrayList<>();
        final StringBuilder rest = new StringBuilder();
        for (final String clause : CLAUSES.split(plainly(request))) {
            // What a folder or a program is called is read for nothing else: "open Memory" asks nothing of the memory.
            final Intent folder = folderAsked(plainly(clause));
            final Intent named = folder == null ? programAsked(plainly(clause)) : folder;
            if (named == null) {
                rest.append(rest.isEmpty() ? "" : " and ").append(clause);
            } else {
                byName.add(named);
            }
        }
        final String asked = rest.toString();
        final String said = asked.toLowerCase(Locale.ROOT).trim();
        final List<Intent> found = new ArrayList<>();
        final Kind mode = modeAsked(said);
        if (mode != null) {
            found.add(new Intent(mode, ""));
        }
        if (said.contains(SCREENSHOT)) {
            found.add(new Intent(Kind.MOVE_SCREENSHOTS, folderAfterTo(asked)));
        }
        if (containsAny(said, SPACE_WORDS)) {
            found.add(new Intent(Kind.FREE_SPACE, ""));
        }
        if (containsAny(said, PC_WORDS)) {
            found.add(new Intent(Kind.ABOUT_PC, ""));
        }
        if (containsAny(said, TIME_WORDS)) {
            found.add(new Intent(Kind.TIME, ""));
        }
        found.addAll(byName);
        if (found.isEmpty()) {
            found.add(new Intent(Kind.HELP, ""));
        }
        return found;
    }

    /** Whether that request asks for nothing it can do, and does not ask what it can do either. */
    public static boolean asksNothingKnown(final String request) {
        final List<Intent> found = parse(request);
        return found.size() == 1 && found.getFirst().kind() == Kind.HELP
                && !request.toLowerCase(Locale.ROOT).contains(HELP_WORD);
    }

    /**
     * The folder a request names after its last "to", or its last "in" when it has none, as it was typed, with the
     * slashes of either way turned to the disk's own and a closing full stop taken off; empty when it names none.
     */
    static String folderAfterTo(final String request) {
        // Looked for in the request itself: a letter can take more room in lower case, which would move every place.
        final int towards = lastAfter(request, TOWARDS);
        // "The screenshots in Downloads" says where they are, so what a request moves them to comes first.
        final int from = towards >= 0 ? towards : lastAfter(request, INSIDE);
        if (from < 0) {
            return "";
        }
        String folder = request.substring(from).trim().replace('\\', '/');
        while (folder.endsWith(".") || folder.endsWith("/")) {
            folder = folder.substring(0, folder.length() - 1);
        }
        return folder;
    }

    /* The request without what is only said to be civil. */
    private static String plainly(final String request) {
        return CIVIL_AFTER.matcher(CIVIL_BEFORE.matcher(request.trim()).replaceFirst("")).replaceFirst("");
    }

    /* The folder a part of a request asks to be made, or null when it asks for none. */
    @Nullable
    private static Intent folderAsked(final String clause) {
        final Matcher asked = NEW_FOLDER.matcher(clause);
        if (!asked.matches()) {
            return null;
        }
        final String name = asked.group(1) == null ? "" : asked.group(1).trim();
        final String where = asked.group(2) == null ? "" : asked.group(2).trim().replace('\\', '/');
        return new Intent(Kind.MAKE_FOLDER, where + "/" + name);
    }

    /* The program a part of a request asks to be opened or installed, or null when it asks for something else. */
    @Nullable
    private static Intent programAsked(final String clause) {
        final String said = clause.toLowerCase(Locale.ROOT);
        for (final Kind kind : List.of(Kind.OPEN, Kind.INSTALL)) {
            for (final String word : kind == Kind.OPEN ? OPEN_WORDS : INSTALL_WORDS) {
                // "Start dark mode" is about the mode, and is read with the rest.
                if (said.startsWith(word) && modeAsked(said) == null) {
                    return new Intent(kind, ROUND_A_NAME.matcher(clause.substring(word.length()).trim())
                            .replaceAll("").trim());
                }
            }
        }
        return null;
    }

    /* Where what follows the last of those words in a request starts, or -1 when it has none of them. */
    private static int lastAfter(final String request, final List<String> words) {
        int from = -1;
        for (final String word : words) {
            for (int at = request.length() - word.length(); at >= 0; at--) {
                if (request.regionMatches(true, at, word, 0, word.length())) {
                    from = Math.max(from, at + word.length());
                    break;
                }
            }
        }
        return from;
    }

    /*
     * Which way a request asks dark mode to go, or null when it speaks of neither: by the mode it names last, "from
     * light mode to dark mode" asking for the dark one, and the other way when it asks that one away, "disable dark
     * mode". What is said of the mode it names first is of no matter to the last.
     */
    @Nullable
    private static Kind modeAsked(final String said) {
        final String words = padded(said);
        final int dark = endOfLast(words, DARK_WORDS);
        final int light = endOfLast(words, LIGHT_WORDS);
        if (dark < 0 && light < 0) {
            return null;
        }
        String about = words.substring(Math.max(0, Math.min(dark, light)));
        for (final String set : List.of(" on ", " off ")) {
            // "Light mode off, dark mode on": the word right after a mode is about that one.
            if (Math.min(dark, light) >= 0 && about.startsWith(set)) {
                about = about.substring(set.length() - 1);
                break;
            }
        }
        final boolean away = containsAny(about, NEGATIONS) != containsAny(about, REFUSALS);
        return dark > light != away ? Kind.DARK_ON : Kind.DARK_OFF;
    }

    /* Where the last of {@code words} said in {@code padded} ends, or -1 when none is. */
    private static int endOfLast(final String padded, final List<String> words) {
        int end = -1;
        for (final String word : words) {
            final int at = padded.lastIndexOf(" " + word + " ");
            end = at < 0 ? end : Math.max(end, at + word.length() + 1);
        }
        return end;
    }

    /* The words of the text alone, a space between two and at either end, so a whole word is found by its spaces. */
    private static String padded(final String text) {
        return " " + WORD_BREAK.matcher(text).replaceAll(" ") + " ";
    }

    /* Whether the text says one of {@code words} as a whole word or phrase: "ram" is not in "Framer". */
    private static boolean containsAny(final String text, final List<String> words) {
        final String padded = padded(text);
        for (final String word : words) {
            if (padded.contains(" " + word.trim() + " ")) {
                return true;
            }
        }
        return false;
    }
}
