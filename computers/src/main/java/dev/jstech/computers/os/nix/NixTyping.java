/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.nix;

import dev.jstech.computers.os.edit.CodeRuns;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Set;

/**
 * What an editor open on one of a machine's .nix files knows of it: what each word is, for its colour, and how a name
 * half typed goes on.
 */
public final class NixTyping {

    private static final Set<String> KEYWORDS = Set.of("true", "false", "null", "with", "rec", "let", "in", "inherit",
            "if", "then", "else", "import");
    private static final String FOLDER = "/etc/nixos/";
    private static final String NIX = ".nix";
    /* Marks an option whose value begins with "with pkgs;", whose own semicolon does not end it. */
    private static final String WITH = "\u0000";

    private NixTyping() {
    }

    /**
     * How a name goes on: what is typed for the player, and the ways it may go on when there is more than one.
     */
    public record Ending(String add, List<String> choices) {

        /** Nothing begins as what is typed does. */
        public static final Ending NONE = new Ending("", List.of());

        public Ending {
            choices = List.copyOf(choices);
        }
    }

    /** Whether that path is of one of a machine's .nix files, on its disk or on one being installed. */
    public static boolean is(final String path) {
        final String whole = path.replace('\\', '/');
        return whole.endsWith(NIX) && whole.contains(FOLDER);
    }

    /** The colour of each word of a file. */
    public static List<CodeRuns.Span> colours(final String text) {
        final NixWords.Read read = NixWords.of("", text);
        final List<CodeRuns.Span> out = new ArrayList<>();
        for (final NixSpot comment : read.comments()) {
            out.add(span(comment, CodeRuns.Ink.COMMENT));
        }
        int lists = 0;
        for (final NixWords.Word word : read.words()) {
            lists += word.is("[") ? 1 : word.is("]") ? -1 : 0;
            final CodeRuns.Ink ink = switch (word.kind()) {
                case TEXT, PATH -> CodeRuns.Ink.TEXT;
                case NUMBER -> CodeRuns.Ink.NUMBER;
                // What a list of programs names is what stands out in it.
                case NAME -> KEYWORDS.contains(word.says()) ? CodeRuns.Ink.KEYWORD : lists > 0 ? CodeRuns.Ink.NAME
                        : null;
                case MARK, END -> null;
            };
            if (ink != null) {
                out.add(span(word.at(), ink));
            }
        }
        return out;
    }

    /**
     * How the name before the caret goes on: an option's, with the braces it stands in, or a program's in a list of
     * them.
     *
     * @param before what the file says up to the caret
     */
    public static Ending ending(final NixOptions options, final String before) {
        int from = before.length();
        while (from > 0 && (Character.isLetterOrDigit(before.charAt(from - 1))
                || "._-".indexOf(before.charAt(from - 1)) >= 0)) {
            from--;
        }
        final String typed = before.substring(from);
        final Place place = placeOf(before.substring(0, from));
        final List<String> on;
        if (place.inList()) {
            on = place.option().endsWith(NixOptions.PACKAGES) || place.option().endsWith(NixOptions.THEIR_PACKAGES)
                    ? options.programsGoingOn(typed) : List.of();
        } else if (place.valued()) {
            on = List.of("true", "false").stream().filter(word -> word.startsWith(typed)).toList();
        } else {
            final String under = place.under();
            on = options.goingOn(under + typed).stream().map(name -> name.substring(under.length())).toList();
        }
        if (on.isEmpty()) {
            return Ending.NONE;
        }
        String shared = on.getFirst();
        for (final String one : on) {
            int same = 0;
            while (same < Math.min(shared.length(), one.length()) && shared.charAt(same) == one.charAt(same)) {
                same++;
            }
            shared = shared.substring(0, same);
        }
        return new Ending(shared.substring(Math.min(typed.length(), shared.length())), on.size() == 1 ? List.of() : on);
    }

    /*
     * Where in the file what is typed next stands: under which braces, after which option's equals sign, and whether
     * in a list.
     */
    private static Place placeOf(final String before) {
        final Deque<String> braces = new ArrayDeque<>();
        final StringBuilder option = new StringBuilder();
        boolean valued = false;
        int lists = 0;
        for (final NixWords.Word word : NixWords.of("", before).words()) {
            if (word.is("{")) {
                braces.push(valued ? option.toString() : "");
                option.setLength(0);
                valued = false;
            } else if (word.is("}")) {
                option.setLength(0);
                option.append(braces.isEmpty() ? "" : braces.pop());
                valued = true;
            } else if (word.is(";") && lists == 0 && !isWith(option, valued)) {
                option.setLength(0);
                valued = false;
            } else if (word.is(":")) {
                // The head of the function is over, and the set begins afresh.
                option.setLength(0);
                valued = false;
            } else if (word.is("=")) {
                valued = true;
            } else if (word.is("[") || word.is("]")) {
                lists += word.is("[") ? 1 : -1;
            } else if (word.names("with") && valued) {
                option.append(WITH);
            } else if (!valued && (word.kind() == NixWords.Kind.NAME || word.kind() == NixWords.Kind.TEXT
                    || word.is("."))) {
                option.append(word.says());
            }
        }
        final StringBuilder under = new StringBuilder();
        braces.descendingIterator().forEachRemaining(name -> under.append(name).append(name.isEmpty() ? "" : "."));
        final String said = option.toString().replace(WITH, "");
        return new Place(under.toString(), under + said, valued, lists > 0);
    }

    private static boolean isWith(final StringBuilder option, final boolean valued) {
        final int mark = option.indexOf(WITH);
        if (!valued || mark < 0) {
            return false;
        }
        option.deleteCharAt(mark);
        return true;
    }

    private static CodeRuns.Span span(final NixSpot at, final CodeRuns.Ink ink) {
        return new CodeRuns.Span(at.line(), at.column(), at.length(), ink);
    }

    /* Under which braces, which option, whether after its equals sign, and whether in a list. */
    private record Place(String under, String option, boolean valued, boolean inList) {
    }
}
