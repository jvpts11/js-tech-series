/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.shell;

import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * A command's page of the manual. Each part may be left out: a page says what it has.
 *
 * @param usage       what may follow the command's word: {@code [-n <count>] <file>}
 * @param description what it does, a paragraph to an entry
 * @param options     its switches
 * @param examples    lines worth trying
 * @param seeAlso     the names of the commands worth reading next
 */
public record ShellManual(Text usage, List<Text> description, List<Entry> options, List<Entry> examples,
                          List<String> seeAlso) {

    /** A page that says nothing beyond the command's summary. */
    public static final ShellManual EMPTY = new ShellManual(Text.EMPTY, List.of(), List.of(), List.of(), List.of());

    public ShellManual {
        Objects.requireNonNull(usage, "usage");
        description = List.copyOf(description);
        options = List.copyOf(options);
        examples = List.copyOf(examples);
        seeAlso = List.copyOf(seeAlso);
    }

    /**
     * A switch and what it does, or a line to try and what comes of it.
     *
     * @param typed what is typed
     * @param what  what it does, in one line
     */
    public record Entry(String typed, Text what) {

        public Entry {
            Objects.requireNonNull(typed, "typed");
            Objects.requireNonNull(what, "what");
        }
    }

    /** Starts a page whose command takes {@code usage} after its word. */
    public static Builder usage(final Text usage) {
        return new Builder(usage);
    }

    /** Writes a page a part at a time. */
    public static final class Builder {

        private final Text usage;
        private final List<Text> description = new ArrayList<>();
        private final List<Entry> options = new ArrayList<>();
        private final List<Entry> examples = new ArrayList<>();
        private final List<String> seeAlso = new ArrayList<>();

        private Builder(final Text usage) {
            this.usage = Objects.requireNonNull(usage, "usage");
        }

        /** Adds a paragraph to what the command does. */
        public Builder says(final TextKey paragraph) {
            description.add(paragraph.text());
            return this;
        }

        /** Adds a switch and what it does. */
        public Builder option(final String flag, final TextKey what) {
            options.add(new Entry(flag, what.text()));
            return this;
        }

        /** Adds a line worth trying and what comes of it. */
        public Builder example(final String line, final TextKey what) {
            examples.add(new Entry(line, what.text()));
            return this;
        }

        /** Adds commands worth reading next. */
        public Builder seeAlso(final String... commands) {
            seeAlso.addAll(List.of(commands));
            return this;
        }

        /** The page. */
        public ShellManual build() {
            return new ShellManual(usage, description, options, examples, seeAlso);
        }
    }
}
