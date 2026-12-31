/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet.web.css;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import org.jetbrains.annotations.Nullable;

/**
 * What a rule of a style sheet is for (computers/docs/design/internet.md): the last of its steps names the element, and
 * the ones before it what it stands inside, right inside after a {@code >}. A step is a tag, an id and classes, all
 * together, or {@code *}; {@code :first-child}, {@code :nth-child(odd)} and {@code :nth-child(even)} are known too.
 *
 * @param steps  from the outermost to the element itself
 * @param weight how much it counts against another rule for the same thing: ids first, then classes, then tags
 */
public record CssSelector(List<Step> steps, int weight) {

    private static final int ID = 10_000;
    private static final int CLASS = 100;

    public CssSelector {
        steps = List.copyOf(steps);
    }

    /** The selector {@code text} writes; empty for one that asks for something no browser here knows. */
    public static Optional<CssSelector> parse(final String text) {
        final List<Step> steps = new ArrayList<>();
        int weight = 0;
        boolean child = false;
        for (final String word : text.replace(">", " > ").strip().split("\\s+")) {
            if (">".equals(word)) {
                child = true;
                continue;
            }
            final Step step = Step.parse(word, child);
            if (step == null) {
                return Optional.empty();
            }
            child = false;
            weight += (step.id().isEmpty() ? 0 : ID) + step.classes().size() * CLASS
                    + (step.tag().isEmpty() ? 0 : 1) + (step.place() == Place.ANY ? 0 : CLASS);
            steps.add(step);
        }
        return steps.isEmpty() || child ? Optional.empty() : Optional.of(new CssSelector(steps, weight));
    }

    /** Whether the rule is for {@code element}. */
    public boolean matches(final IStyled element) {
        return matches(steps.size() - 1, element);
    }

    private boolean matches(final int at, final IStyled element) {
        if (!steps.get(at).matches(element)) {
            return false;
        }
        if (at == 0) {
            return true;
        }
        IStyled around = element.around();
        if (steps.get(at).child()) {
            return around != null && matches(at - 1, around);
        }
        while (around != null) {
            if (matches(at - 1, around)) {
                return true;
            }
            around = around.around();
        }
        return false;
    }

    /** An element as a selector sees it. */
    public interface IStyled {

        String tag();

        String id();

        Set<String> classes();

        /** Which of its parent's elements it is, from one. */
        int place();

        /** The element it stands in, or null for the outermost. */
        @Nullable
        IStyled around();
    }

    /** Which of its parent's elements a step asks for. */
    public enum Place {
        ANY,
        FIRST,
        ODD,
        EVEN
    }

    /**
     * One step of it.
     *
     * @param tag     the element's name, empty for any
     * @param id      its id, empty for any
     * @param classes the classes it has all of
     * @param place   which of its parent's elements it is
     * @param child   whether it stands right inside the step before it
     */
    public record Step(String tag, String id, Set<String> classes, Place place, boolean child) {

        public Step {
            classes = Set.copyOf(classes);
        }

        boolean matches(final IStyled element) {
            return (tag.isEmpty() || tag.equals(element.tag())) && (id.isEmpty() || id.equals(element.id()))
                    && element.classes().containsAll(classes) && switch (place) {
                        case ANY -> true;
                        case FIRST -> element.place() == 1;
                        case ODD -> element.place() % 2 == 1;
                        case EVEN -> element.place() % 2 == 0;
                    };
        }

        @Nullable
        private static Step parse(final String word, final boolean child) {
            final int colon = word.indexOf(':');
            Place place = Place.ANY;
            if (colon >= 0) {
                switch (word.substring(colon + 1).toLowerCase(Locale.ROOT)) {
                    case "first-child" -> place = Place.FIRST;
                    case "nth-child(odd)", "nth-child(2n+1)" -> place = Place.ODD;
                    case "nth-child(even)", "nth-child(2n)" -> place = Place.EVEN;
                    // What only answers the pointer, and what is not known, leaves its rule out.
                    default -> {
                        return null;
                    }
                }
            }
            final String body = colon < 0 ? word : word.substring(0, colon);
            String tag = "";
            String id = "";
            final Set<String> classes = new LinkedHashSet<>();
            int i = 0;
            while (i < body.length()) {
                final char kind = body.charAt(i);
                final int from = kind == '.' || kind == '#' ? i + 1 : i;
                int to = from;
                while (to < body.length() && body.charAt(to) != '.' && body.charAt(to) != '#') {
                    to++;
                }
                final String name = body.substring(from, to);
                if (name.isEmpty() || name.indexOf('[') >= 0 || name.indexOf('+') >= 0 || name.indexOf('~') >= 0) {
                    return null;
                }
                if (kind == '.') {
                    classes.add(name);
                } else if (kind == '#') {
                    id = name;
                } else {
                    tag = "*".equals(name) ? "" : name.toLowerCase(Locale.ROOT);
                }
                i = to;
            }
            return new Step(tag, id, classes, place, child);
        }
    }
}
