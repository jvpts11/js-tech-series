/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.diagram.classes;

import dev.jstech.computers.sigma.DiagnosticBag;
import dev.jstech.computers.sigma.SourceFile;
import dev.jstech.computers.sigma.lex.Lexer;
import dev.jstech.computers.sigma.lex.Token;
import dev.jstech.computers.sigma.lex.TokenKind;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.jetbrains.annotations.Nullable;

/**
 * The outline of a source file: its namespace, the types in it and each one's members, with where every piece stands in
 * the text, so one can be changed and nothing around it touched. It goes by the words alone, never by what they mean,
 * so a file somebody is halfway through writing still has an outline. Pure.
 *
 * @param namespace the namespace its types are in, or empty
 * @param types     its types, in order, those inside another left out
 */
public record SourceOutline(String namespace, List<Type> types) {

    /** The words that begin a type. */
    static final Set<String> KINDS = Set.of("class", "interface", "enum", "struct", "record");
    static final Set<String> MODIFIERS = Set.of("public", "private", "protected", "internal", "static", "abstract",
            "virtual", "override", "sealed", "readonly", "const", "partial", "async", "new", "extern", "unsafe",
            "volatile", "required");

    public SourceOutline {
        types = List.copyOf(types);
    }

    /** What a member is. */
    public enum Group {
        FIELD,
        METHOD,
        /** One of an enum's names. */
        CONSTANT,
        /** A type inside the type, which no drawing shows. */
        INSIDE
    }

    /**
     * A type.
     *
     * @param kind      {@code class}, {@code interface}, {@code enum}, {@code struct} or {@code record}
     * @param modifiers the words before it
     * @param name      its name, with the types it is made for
     * @param makes     what a record is made with, between its brackets, or empty
     * @param bases     what it stands on, as written
     * @param where     what it asks of the types it is made for, or empty
     * @param from      where its first word begins
     * @param open      where its body opens, or -1 for one with none
     * @param close     where its body closes
     */
    public record Type(String kind, List<String> modifiers, String name, String makes, List<String> bases,
                       String where, List<Member> members, int from, int open, int close) {

        public Type {
            modifiers = List.copyOf(modifiers);
            bases = List.copyOf(bases);
            members = List.copyOf(members);
        }
    }

    /**
     * A member of a type.
     *
     * @param head    everything before its body or its value, in one line
     * @param from    where the head begins
     * @param headEnd where it ends
     * @param end     where the whole member ends
     * @param body    where its body opens, or -1 for one that has none
     */
    public record Member(Group group, String head, int from, int headEnd, int end, int body) {
    }

    /** Reads the outline of a source. */
    public static SourceOutline of(final String text) {
        return new Reader(text).read();
    }

    /** Goes over the words of a file once. */
    private static final class Reader {

        private final String text;
        private final List<Token> tokens;
        private final int[] lines;
        private int at;
        private String namespace = "";
        private final List<Type> types = new ArrayList<>();

        Reader(final String text) {
            this.text = text;
            this.tokens = new Lexer(new SourceFile("", text), new DiagnosticBag("")).tokenize();
            final List<Integer> starts = new ArrayList<>(List.of(0));
            for (int i = 0; i < text.length(); i++) {
                if (text.charAt(i) == '\n') {
                    starts.add(i + 1);
                }
            }
            this.lines = starts.stream().mapToInt(Integer::intValue).toArray();
        }

        SourceOutline read() {
            while (!this.done()) {
                if (this.is("namespace")) {
                    this.at++;
                    final int from = this.offset();
                    while (!this.done() && !this.is(";") && !this.is("{")) {
                        this.at++;
                    }
                    this.namespace = this.text.substring(from, this.done() ? from : this.offset()).strip();
                    this.at++;
                } else if (this.is("}")) {
                    this.at++;
                } else {
                    final Type type = this.type();
                    if (type != null) {
                        this.types.add(type);
                    }
                }
            }
            return new SourceOutline(this.namespace, this.types);
        }

        /* The type that begins here, or null once whatever else begins here was passed over. */
        @Nullable
        private Type type() {
            this.attributes();
            final int first = this.at;
            final List<String> modifiers = new ArrayList<>();
            while (!this.done() && MODIFIERS.contains(this.word())) {
                modifiers.add(this.word());
                this.at++;
            }
            if (this.done() || !KINDS.contains(this.word())) {
                this.at = first;
                this.pass();
                return null;
            }
            final String kind = this.word();
            this.at++;
            if (kind.equals("record") && (this.is("struct") || this.is("class"))) {
                this.at++;
            }
            final int named = this.at;
            this.at++;
            this.brackets("<", ">");
            final String name = this.line(named, this.at);
            final int made = this.at;
            this.brackets("(", ")");
            final String makes = this.line(made, this.at);
            final List<String> bases = this.bases();
            final int rest = this.at;
            while (!this.done() && !this.is("{") && !this.is(";")) {
                this.at++;
            }
            final String where = this.line(rest, this.at);
            final int from = this.offset(first);
            if (this.done() || this.is(";")) {
                final int end = this.offset();
                this.at++;
                return new Type(kind, modifiers, name, makes, bases, where, List.of(), from, -1, end);
            }
            final int open = this.offset();
            this.at++;
            final List<Member> members = kind.equals("enum") ? this.constants() : this.members();
            final int close = this.done() ? this.text.length() : this.offset();
            this.at++;
            return new Type(kind, modifiers, name, makes, bases, where, members, from, open, close);
        }

        private List<String> bases() {
            final List<String> out = new ArrayList<>();
            if (!this.is(":")) {
                return out;
            }
            this.at++;
            int from = this.at;
            int deep = 0;
            while (!this.done() && !this.is("{") && !this.is(";") && !this.is("where")) {
                deep += this.turn("<", ">");
                if (this.is(",") && deep == 0) {
                    out.add(this.line(from, this.at));
                    from = this.at + 1;
                }
                this.at++;
            }
            if (this.at > from) {
                out.add(this.line(from, this.at));
            }
            return out;
        }

        private List<Member> constants() {
            final List<Member> out = new ArrayList<>();
            while (!this.done() && !this.is("}")) {
                this.attributes();
                final int from = this.at;
                int deep = 0;
                while (!this.done() && !(deep == 0 && (this.is(",") || this.is("}")))) {
                    deep += this.turn("(", ")");
                    this.at++;
                }
                if (this.at > from) {
                    final int end = this.end(this.at - 1);
                    out.add(new Member(Group.CONSTANT, this.line(from, this.at), this.offset(from), end, end, -1));
                }
                if (this.is(",")) {
                    this.at++;
                }
            }
            return out;
        }

        private List<Member> members() {
            final List<Member> out = new ArrayList<>();
            while (!this.done() && !this.is("}")) {
                this.attributes();
                if (this.done() || this.is("}")) {
                    break;
                }
                out.add(this.member());
            }
            return out;
        }

        private Member member() {
            final int first = this.at;
            boolean inside = false;
            boolean called = false;
            int deep = 0;
            while (!this.done() && !(deep == 0 && (this.is("{") || this.is("}") || this.is(";") || this.is("=")
                    || this.is("=>")))) {
                inside |= KINDS.contains(this.word()) && this.at + 1 < this.tokens.size()
                        && this.tokens.get(this.at + 1).is(TokenKind.IDENTIFIER);
                called |= this.is("(");
                deep += this.turn("(", ")") + this.turn("[", "]");
                this.at++;
            }
            final int headEnd = this.at == first ? this.offset(first) : this.end(this.at - 1);
            final String head = this.line(first, this.at);
            int body = -1;
            if (this.is("{")) {
                body = this.offset();
                this.brackets("{", "}");
                if (this.is("=")) {
                    this.toSemicolon();
                }
            } else if (this.is("=>")) {
                body = this.offset();
                this.toSemicolon();
            } else if (this.is("=")) {
                this.toSemicolon();
            } else if (!this.done() && !this.is("}")) {
                this.at++;
            }
            final int last = Math.max(first, Math.min(this.at, this.tokens.size() - 1) - 1);
            return new Member(inside ? Group.INSIDE : called ? Group.METHOD : Group.FIELD, head, this.offset(first),
                    headEnd, this.end(last), body);
        }

        /* Past whatever begins here that is no type: a using, a statement, or a block. */
        private void pass() {
            final int first = this.at;
            while (!this.done() && !this.is(";") && !this.is("{") && !this.is("}")) {
                this.at++;
            }
            if (this.is("{")) {
                this.brackets("{", "}");
            } else if (!this.done()) {
                this.at++;
            }
            if (this.at == first) {
                this.at++;
            }
        }

        private void toSemicolon() {
            int deep = 0;
            while (!this.done()) {
                deep += this.turn("(", ")") + this.turn("[", "]") + this.turn("{", "}");
                if (deep < 0) {
                    return;
                }
                this.at++;
                if (deep == 0 && this.tokens.get(this.at - 1).text().equals(";")) {
                    return;
                }
            }
        }

        private void attributes() {
            while (this.is("[")) {
                this.brackets("[", "]");
            }
        }

        /* Past a pair of brackets and all between them, when one opens here. */
        private void brackets(final String open, final String close) {
            if (!this.is(open)) {
                return;
            }
            int deep = 0;
            while (!this.done()) {
                deep += this.turn(open, close);
                this.at++;
                if (deep <= 0) {
                    return;
                }
            }
        }

        /* How the word here changes how deep in those brackets it is: two closing in one word are two. */
        private int turn(final String open, final String close) {
            final String word = this.word();
            if (word.equals(open)) {
                return 1;
            }
            return !word.isEmpty() && word.replace(close, "").isEmpty() ? -word.length() : 0;
        }

        private boolean done() {
            return this.at >= this.tokens.size() || this.tokens.get(this.at).is(TokenKind.END_OF_FILE);
        }

        private boolean is(final String word) {
            return !this.done() && this.word().equals(word);
        }

        private String word() {
            return this.at < this.tokens.size() ? this.tokens.get(this.at).text() : "";
        }

        private int offset() {
            return this.offset(this.at);
        }

        private int offset(final int token) {
            final Token one = this.tokens.get(Math.min(token, this.tokens.size() - 1));
            final int line = Math.min(one.line(), this.lines.length) - 1;
            return Math.min(this.text.length(), this.lines[line] + one.column() - 1);
        }

        private int end(final int token) {
            return Math.min(this.text.length(), this.offset(token) + this.tokens.get(token).text().length());
        }

        /* The words from one token to before another, in one line. */
        private String line(final int from, final int to) {
            return to <= from ? "" : this.text.substring(this.offset(from), this.end(to - 1)).strip()
                    .replaceAll("\\s+", " ");
        }
    }
}
