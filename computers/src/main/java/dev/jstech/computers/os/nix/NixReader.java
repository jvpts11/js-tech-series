/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.nix;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Reads a .nix file that sets options, as a NixOS machine's configuration does (computers/docs/design/nixos.md): a
 * set in braces, with or without the function's head before it, whose settings may be written out whole or in braces
 * inside one another. It is the part of the language a configuration is written in and no more: what else a file may
 * hold, a {@code let} or a function of its own, is refused where it stands rather than passed over.
 */
@TextHolder
public final class NixReader {

    private final List<NixWords.Word> words;
    private final List<NixSetting> settings = new ArrayList<>();
    /* Where each group of braces is named, for what is wrong with the name itself. */
    private final Map<String, NixSpot> groups = new LinkedHashMap<>();
    /* Where each option was set, since an option is set once in a file. */
    private final Map<String, NixSpot> set = new HashMap<>();
    private int at;

    private static final TextKey UNEXPECTED =
            TextKey.of("jsc.nix.unexpected", "syntax error, unexpected %s, expecting %s");
    private static final TextKey END_OF_FILE = TextKey.of("jsc.nix.end_of_file", "end of file");
    private static final TextKey A_NAME = TextKey.of("jsc.nix.a_name", "a name");
    private static final TextKey A_VALUE = TextKey.of("jsc.nix.a_value", "a value");
    private static final TextKey TWICE = TextKey.of("jsc.nix.twice", "attribute '%s' already defined at line %s");
    private static final TextKey NOT_READ = TextKey.of("jsc.nix.not_read",
            "'%s' is not read here: a configuration sets options, and nothing else");

    private NixReader(final List<NixWords.Word> words) {
        this.words = words;
    }

    /** The settings of that file, with what is wrong with it when it could not be read to its end. */
    public static NixFile read(final String file, final String text) {
        final NixWords.Read read = NixWords.of(file, text);
        final NixReader reader = new NixReader(read.words());
        try {
            reader.whole();
        } catch (final Unread unread) {
            // What cannot be told apart into words is why the reading stopped short of it.
            return new NixFile(reader.settings, reader.groups, read.fault() != null ? read.fault() : unread.fault);
        }
        return new NixFile(reader.settings, reader.groups, read.fault());
    }

    private void whole() {
        if (this.headStarts()) {
            while (!this.now().is(":")) {
                this.at++;
            }
            this.at++;
        }
        this.set("");
        if (this.now().kind() != NixWords.Kind.END) {
            throw this.unexpected(END_OF_FILE);
        }
    }

    /* Whether the file opens with a function's head, { config, pkgs, ... }: or config:, rather than with its set. */
    private boolean headStarts() {
        if (this.now().kind() == NixWords.Kind.NAME && this.next(1).is(":")) {
            return true;
        }
        if (!this.now().is("{")) {
            return false;
        }
        for (int i = 1; this.next(i).kind() != NixWords.Kind.END; i++) {
            if (this.next(i).is("}")) {
                return this.next(i + 1).is(":") || this.next(i + 1).is("@");
            }
            if (this.next(i).is("=") || this.next(i).is(";") || this.next(i).is("{")) {
                return false;
            }
        }
        return false;
    }

    /* The settings between two braces, each named after the ones round it. */
    private void set(final String under) {
        this.take("{");
        while (!this.now().is("}")) {
            this.setting(under);
        }
        this.at++;
    }

    private void setting(final String under) {
        final NixWords.Word first = this.now();
        if (first.names("inherit") || first.names("let")) {
            throw new Unread(new NixFault(NOT_READ.with(first.says()), first.at()));
        }
        final StringBuilder option = new StringBuilder(under);
        NixWords.Word last = first;
        do {
            last = this.now();
            if (last.kind() != NixWords.Kind.NAME && last.kind() != NixWords.Kind.TEXT) {
                throw this.unexpected(A_NAME);
            }
            option.append(option.isEmpty() ? "" : ".").append(last.says());
            this.at++;
        } while (this.took("."));
        this.take("=");
        final NixSpot name = first.at().upTo(last.at());
        final NixWords.Word opens = this.now();
        if (opens.names("rec") && this.next(1).is("{")) {
            this.at++;
        }
        if (this.now().is("{")) {
            this.groups.putIfAbsent(option.toString(), name);
            final int before = this.settings.size();
            this.set(option.toString());
            if (this.settings.size() == before) {
                this.keep(option.toString(), new INixValue.Nothing(), name, opens.at());
            }
        } else {
            this.keep(option.toString(), this.value(), name, opens.at());
        }
        this.take(";");
    }

    private void keep(final String option, final INixValue value, final NixSpot name, final NixSpot given) {
        final NixSpot before = this.set.putIfAbsent(option, name);
        if (before != null) {
            throw new Unread(new NixFault(TWICE.with(option, before.line()), name));
        }
        this.settings.add(new NixSetting(option, value, name, given));
    }

    private INixValue value() {
        final INixValue first = this.one();
        if (!this.now().is("++")) {
            return first;
        }
        final List<INixValue.Item> all = new ArrayList<>(this.items(first));
        while (this.took("++")) {
            all.addAll(this.items(this.one()));
        }
        return new INixValue.Items(all);
    }

    private List<INixValue.Item> items(final INixValue value) {
        if (value instanceof INixValue.Items list) {
            return list.items();
        }
        throw this.unexpected(A_VALUE);
    }

    private INixValue one() {
        final NixWords.Word word = this.now();
        if (word.names("with")) {
            // The names of the list after it are read as that set's anyhow.
            this.at++;
            this.one();
            this.take(";");
            return this.value();
        }
        if (word.is("(")) {
            this.at++;
            final INixValue inside = this.value();
            this.take(")");
            return inside;
        }
        if (word.is("[")) {
            return this.list();
        }
        this.at++;
        return switch (word.kind()) {
            case TEXT -> new INixValue.Words(word.says());
            case PATH -> new INixValue.File(word.says());
            case NUMBER -> new INixValue.Whole(this.number(word));
            case NAME -> this.named(word);
            default -> {
                this.at--;
                throw this.unexpected(A_VALUE);
            }
        };
    }

    private INixValue list() {
        this.take("[");
        final List<INixValue.Item> items = new ArrayList<>();
        while (!this.now().is("]")) {
            if (this.now().kind() == NixWords.Kind.END) {
                throw this.unexpected("']'");
            }
            final NixSpot from = this.now().at();
            final INixValue one = this.one();
            items.add(new INixValue.Item(one, from.upTo(this.next(-1).at())));
        }
        this.at++;
        return new INixValue.Items(items);
    }

    /* A bare name: true, false or null, a package with the set it is of, or a wish of lib's before what it is for. */
    private INixValue named(final NixWords.Word first) {
        final StringBuilder name = new StringBuilder(first.says());
        while (this.now().is(".") && this.next(1).kind() == NixWords.Kind.NAME) {
            name.append('.').append(this.next(1).says());
            this.at += 2;
        }
        final String whole = name.toString();
        return switch (whole) {
            case "true" -> new INixValue.Flag(true);
            case "false" -> new INixValue.Flag(false);
            case "null" -> new INixValue.Nothing();
            // How strongly an option is meant matters only among several modules, so what it wraps is the value.
            case "lib.mkDefault", "lib.mkForce", "mkDefault", "mkForce" -> this.one();
            case "let", "if", "import", "rec", "assert" ->
                    throw new Unread(new NixFault(NOT_READ.with(whole), first.at()));
            default -> new INixValue.Named(whole.startsWith("pkgs.") ? whole.substring("pkgs.".length()) : whole);
        };
    }

    private long number(final NixWords.Word word) {
        try {
            return Long.parseLong(word.says());
        } catch (final NumberFormatException tooLong) {
            this.at--;
            throw this.unexpected(A_VALUE);
        }
    }

    private NixWords.Word now() {
        return this.next(0);
    }

    private NixWords.Word next(final int ahead) {
        return this.words.get(Math.max(0, Math.min(this.at + ahead, this.words.size() - 1)));
    }

    private boolean took(final String mark) {
        if (this.now().is(mark)) {
            this.at++;
            return true;
        }
        return false;
    }

    private void take(final String mark) {
        if (!this.took(mark)) {
            throw this.unexpected("'" + mark + "'");
        }
    }

    private Unread unexpected(final Object expected) {
        final NixWords.Word word = this.now();
        final Object wanted = expected instanceof TextKey key ? key.text() : expected;
        final Object met = word.kind() == NixWords.Kind.END ? END_OF_FILE.text() : "'" + word.says() + "'";
        return new Unread(new NixFault(UNEXPECTED.with(met, wanted), word.at()));
    }

    /* Ends the reading where the file stops making sense; it is caught by the one that began it. */
    private static final class Unread extends RuntimeException {

        private static final long serialVersionUID = 1L;

        private final transient NixFault fault;

        Unread(final NixFault fault) {
            super(null, null, false, false);
            this.fault = fault;
        }
    }
}
