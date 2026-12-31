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

/**
 * The packages a line typed to a package manager names. A package goes by the one word the manager knows it by, and
 * also by the name it is shown under, which may be several: {@code virtual studio} is one package and not two. Words
 * that together name a package are taken together, the longest name first; what is left names no package. Pure.
 */
public final class PackageNames {

    /* Under this many letters a word is too short to guess what was meant by it. */
    private static final int LEAST_GUESSED = 3;

    private PackageNames() {
    }

    /** A package there is: the word the manager knows it by, and the name it is shown under. */
    public record Known(String name, String shown) {
    }

    /**
     * What a line named.
     *
     * @param packages the packages it names, each once and in its order
     * @param unknown  the words that name none
     */
    public record Named(List<String> packages, List<String> unknown) {

        public Named {
            packages = List.copyOf(packages);
            unknown = List.copyOf(unknown);
        }
    }

    /** The packages {@code words} name among {@code known}. */
    public static Named among(final List<String> words, final List<Known> known) {
        final List<String> packages = new ArrayList<>();
        final List<String> unknown = new ArrayList<>();
        int at = 0;
        while (at < words.size()) {
            String found = null;
            int end = words.size();
            for (; end > at && found == null; end--) {
                found = called(String.join("", words.subList(at, end)), known);
            }
            if (found == null) {
                unknown.add(words.get(at));
                at++;
                continue;
            }
            if (!packages.contains(found)) {
                packages.add(found);
            }
            // The search stops one past the last word the name took.
            at = end + 1;
        }
        return new Named(packages, unknown);
    }

    /**
     * What somebody who typed {@code word} may have meant: the packages whose word or shown name has it in it, the
     * shortest first, {@code most} at the most.
     */
    public static List<String> like(final String word, final List<Known> known, final int most) {
        final String asked = plain(word);
        if (asked.length() < LEAST_GUESSED) {
            return List.of();
        }
        return known.stream().filter(one -> plain(one.name()).contains(asked) || plain(one.shown()).contains(asked))
                .map(Known::name).distinct().sorted((a, b) -> a.length() != b.length()
                        ? Integer.compare(a.length(), b.length()) : a.compareTo(b)).limit(most).toList();
    }

    /* The package that goes by {@code typed}, its own word before any shown name, or null for none. */
    private static String called(final String typed, final List<Known> known) {
        for (final Known one : known) {
            if (one.name().equalsIgnoreCase(typed)) {
                return one.name();
            }
        }
        final String asked = plain(typed);
        if (asked.isEmpty()) {
            return null;
        }
        for (final Known one : known) {
            if (plain(one.name()).equals(asked) || plain(one.shown()).equals(asked)) {
                return one.name();
            }
        }
        return null;
    }

    /* A name by its letters and digits alone, so spaces, dashes and capitals tell no two apart. */
    private static String plain(final String name) {
        final StringBuilder out = new StringBuilder(name.length());
        for (final char c : name.toLowerCase(Locale.ROOT).toCharArray()) {
            if (Character.isLetterOrDigit(c)) {
                out.append(c);
            }
        }
        return out.toString();
    }
}
