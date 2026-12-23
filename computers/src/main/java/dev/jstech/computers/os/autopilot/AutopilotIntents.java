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
import java.util.regex.Pattern;

/**
 * What Frames 12's Autopilot reads a request as (computers/docs/design/operating-systems.md): the small model Midsoft
 * runs on the neural processor knows the few things it can do on this computer, and finds them in what was asked,
 * several in one request when it asks for several. Pure, so what a sentence means is decided in one place and tested
 * there.
 */
public final class AutopilotIntents {

    /* The words each thing it can do is asked for by, in the English the model was trained on. */
    private static final List<String> DARK_WORDS = List.of("dark mode", "dark theme", "go dark", "night mode");
    private static final List<String> LIGHT_WORDS = List.of("light mode", "light theme", "dark mode off",
            "turn off dark");
    private static final List<String> SPACE_WORDS = List.of("space", "storage", "disk full", "room left");
    private static final List<String> PC_WORDS = List.of("processor", "cpu", "memory", "ram", "this pc", "specs",
            "neural", "npu");
    private static final List<String> OPEN_WORDS = List.of("open ", "launch ", "start ", "run ");
    private static final List<String> NEGATIONS = List.of("off", "disable", "no", "without", "stop", "exit");
    /* What parts the words of a request: anything not a letter or a digit. */
    private static final Pattern WORD_BREAK = Pattern.compile("[^a-z0-9]+");
    private static final String SCREENSHOT = "screenshot";
    private static final String HELP_WORD = "help";
    private static final String TO = " to ";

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
        /** Say how much room is left on the disk. */
        FREE_SPACE,
        /** Say what the computer is: its processor, its memory and its neural processor. */
        ABOUT_PC,
        /** Open a program; its argument is the program's name as it was asked for. */
        OPEN,
        /** Say what it can do, when it found nothing it can. */
        HELP
    }

    /** One thing found in a request, with what it is about: a folder or a program's name, or nothing. */
    public record Intent(Kind kind, String argument) {
    }

    /** Everything that request asks for, in the order it asks; what it can do, said, when it asks for nothing known. */
    public static List<Intent> parse(final String request) {
        final String said = request.toLowerCase(Locale.ROOT).trim();
        final List<Intent> found = new ArrayList<>();
        // Dark mode asked away ("disable dark mode", "no dark theme") is light mode asked for.
        if (containsAny(said, LIGHT_WORDS) || containsAny(said, DARK_WORDS) && containsAny(said, NEGATIONS)) {
            found.add(new Intent(Kind.DARK_OFF, ""));
        } else if (containsAny(said, DARK_WORDS)) {
            found.add(new Intent(Kind.DARK_ON, ""));
        }
        if (said.contains(SCREENSHOT)) {
            found.add(new Intent(Kind.MOVE_SCREENSHOTS, folderAfterTo(request)));
        }
        if (containsAny(said, SPACE_WORDS)) {
            found.add(new Intent(Kind.FREE_SPACE, ""));
        }
        if (containsAny(said, PC_WORDS)) {
            found.add(new Intent(Kind.ABOUT_PC, ""));
        }
        for (final String open : OPEN_WORDS) {
            if (said.startsWith(open)) {
                found.add(new Intent(Kind.OPEN, request.trim().substring(open.length()).trim()));
                break;
            }
        }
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
     * The folder a request names after its last "to", as it was typed, with the slashes of either way turned to the
     * disk's own and a closing full stop taken off; empty when it names none.
     */
    static String folderAfterTo(final String request) {
        final int at = request.toLowerCase(Locale.ROOT).lastIndexOf(TO);
        if (at < 0) {
            return "";
        }
        String folder = request.substring(at + TO.length()).trim().replace('\\', '/');
        while (folder.endsWith(".") || folder.endsWith("/")) {
            folder = folder.substring(0, folder.length() - 1);
        }
        return folder;
    }

    /* Whether the text says one of {@code words} as a whole word or phrase: "ram" is not in "Framer". */
    private static boolean containsAny(final String text, final List<String> words) {
        final String padded = " " + WORD_BREAK.matcher(text).replaceAll(" ") + " ";
        for (final String word : words) {
            if (padded.contains(" " + word.trim() + " ")) {
                return true;
            }
        }
        return false;
    }
}
