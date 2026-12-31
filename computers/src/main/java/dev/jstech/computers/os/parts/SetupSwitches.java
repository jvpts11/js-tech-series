/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.parts;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * What a setup run at the prompt was told: {@code /S} puts in the usual parts and asks nothing, {@code /ALL} puts in
 * every part, {@code /ADD:} and {@code /REMOVE:} name parts to put in and to take out, and {@code /?} lists them.
 *
 * @param quiet   whether it was told to ask nothing
 * @param all     whether it was told to put in every part
 * @param list    whether it was asked for the parts
 * @param add     the parts named to put in
 * @param remove  the parts named to take out
 * @param unknown the first word it does not know, or empty
 */
public record SetupSwitches(boolean quiet, boolean all, boolean list, Set<String> add, Set<String> remove,
                            String unknown) {

    private static final String ADD = "/ADD:";
    private static final String REMOVE = "/REMOVE:";

    public SetupSwitches {
        add = Set.copyOf(add);
        remove = Set.copyOf(remove);
    }

    /** Reads the words typed after a setup's name. */
    public static SetupSwitches read(final List<String> words) {
        boolean quiet = false;
        boolean all = false;
        boolean list = false;
        final Set<String> add = new LinkedHashSet<>();
        final Set<String> remove = new LinkedHashSet<>();
        String unknown = "";
        for (final String word : words) {
            final String said = word.toUpperCase(Locale.ROOT);
            if (said.equals("/S") || said.equals("/Q")) {
                quiet = true;
            } else if (said.equals("/ALL")) {
                all = true;
            } else if (said.equals("/?")) {
                list = true;
            } else if (said.startsWith(ADD)) {
                add.addAll(names(word.substring(ADD.length())));
            } else if (said.startsWith(REMOVE)) {
                remove.addAll(names(word.substring(REMOVE.length())));
            } else if (unknown.isEmpty()) {
                unknown = word;
            }
        }
        return new SetupSwitches(quiet, all, list, add, remove, unknown);
    }

    /** Whether nothing was said, so a setup with a window to ask in asks. */
    public boolean asks() {
        return !this.quiet && !this.all && !this.list && this.add.isEmpty() && this.remove.isEmpty()
                && this.unknown.isEmpty();
    }

    /**
     * The parts to put in: every one, or the ones the program has already ({@code there}), else the usual ones, with
     * the named ones added and taken out.
     */
    public Set<String> parts(final String programId, final Set<String> there) {
        final Set<String> out = new LinkedHashSet<>(this.all ? ProgramParts.whole(programId)
                : there.isEmpty() ? ProgramParts.usual(programId) : there);
        for (final String part : this.add) {
            // A part named brings the one it stands under.
            for (ProgramPart at = ProgramParts.part(programId, part); at != null;
                    at = ProgramParts.part(programId, at.parent())) {
                out.add(at.id());
            }
        }
        out.removeAll(this.remove);
        return ProgramParts.settled(programId, out);
    }

    /** The first part named that the program has none by, or empty. */
    public String stranger(final String programId) {
        for (final Set<String> named : List.of(this.add, this.remove)) {
            for (final String part : named) {
                if (ProgramParts.part(programId, part) == null) {
                    return part;
                }
            }
        }
        return "";
    }

    private static List<String> names(final String listed) {
        return List.of(listed.toLowerCase(Locale.ROOT).split(",")).stream().map(String::strip)
                .filter(name -> !name.isEmpty()).toList();
    }
}
