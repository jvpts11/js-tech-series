/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * What a computer's Start menu has learned: how many times each person started each program and the files they opened
 * last, and which programs were installed and nobody has started since, which the menu marks as new.
 *
 * <p>Each person's is their own, as each account's was, while a program is new to the computer: whoever starts it
 * first takes the mark off for everybody. A program is known by the key its launcher goes by, and a new one by its id.
 */
public final class StartUse {

    private final Map<UUID, Person> people = new LinkedHashMap<>();
    private final Set<String> unopened = new LinkedHashSet<>();

    /** How many files a person's recent documents go back, as many as the menu they are read in kept. */
    public static final int MOST_RECENT = 15;

    /** One more start of the program known by {@code key}, by {@code who}; it is new no longer. */
    public void started(final UUID who, final String key) {
        this.person(who).started.merge(key, 1, Integer::sum);
        this.unopened.remove(key);
    }

    /** {@code who} opened the file at {@code path}, which goes to the head of their recent documents. */
    public void opened(final UUID who, final String path) {
        final List<String> recent = this.person(who).recent;
        recent.remove(path);
        recent.addFirst(path);
        while (recent.size() > MOST_RECENT) {
            recent.removeLast();
        }
    }

    /** The program of that id was just installed, and is new until somebody starts it. */
    public void installed(final String program) {
        this.unopened.add(program);
    }

    /**
     * The program of that id was taken off the computer, and is no longer new. How often it was started stays known: an
     * update takes a program off and puts it back, and the menu lists only what the computer has.
     */
    public void removed(final String program) {
        this.unopened.remove(program);
    }

    /** How many times {@code who} started each program, by its launcher's key. */
    public Map<String, Integer> startedBy(final UUID who) {
        final Person person = this.people.get(who);
        return person == null ? Map.of() : Map.copyOf(person.started);
    }

    /** The files {@code who} opened last, the latest first. */
    public List<String> recentOf(final UUID who) {
        final Person person = this.people.get(who);
        return person == null ? List.of() : List.copyOf(person.recent);
    }

    /** The programs installed that nobody has started since, by id, in the order they came. */
    public List<String> unopened() {
        return List.copyOf(this.unopened);
    }

    /** Everybody the menu has learned something of. */
    public Set<UUID> known() {
        return Set.copyOf(this.people.keySet());
    }

    /** Puts back what a saved computer remembered of {@code who}. */
    public void restore(final UUID who, final Map<String, Integer> started, final Collection<String> recent) {
        final Person person = this.person(who);
        person.started.clear();
        started.forEach((key, times) -> {
            if (times > 0) {
                person.started.put(key, times);
            }
        });
        person.recent.clear();
        person.recent.addAll(new ArrayList<>(recent).subList(0, Math.min(recent.size(), MOST_RECENT)));
    }

    /** Puts back the programs a saved computer had as new. */
    public void restoreUnopened(final Collection<String> programs) {
        this.unopened.clear();
        this.unopened.addAll(programs);
    }

    private Person person(final UUID who) {
        return this.people.computeIfAbsent(who, id -> new Person());
    }

    /* What one person started, how often, and opened, the latest first. */
    private static final class Person {

        private final Map<String, Integer> started = new LinkedHashMap<>();
        private final List<String> recent = new ArrayList<>();
    }
}
