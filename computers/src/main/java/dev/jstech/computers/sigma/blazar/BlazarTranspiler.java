/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.sigma.blazar;

import dev.jstech.core.text.Text;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads a Blazar component (computers/docs/design/internet.md), a {@code .blz} file of the browser's simple HTML mixed
 * with Sigma#, and writes the Sigma# class it stands for: a page of the site that renders its HTML through a writer.
 *
 * <p>What it reads: {@code @page "/path"}, {@code @using Name}, {@code @inject Name} (Network, Operations and the
 * other readers are static, so it asks for nothing), {@code @code { members }}, {@code @if (...) { } else { }},
 * {@code @foreach (...) { }}, {@code @expression} and {@code @(expression)}, {@code @@} for an at sign,
 * {@code @onclick="Method"} or a lambda on a button, and {@code @bind="field"} on an input.
 *
 * <p>The browser runs no script, so a click is a form sent back: the page is one form, a button with {@code @onclick}
 * sends its handler's number, an input with {@code @bind} sends its field's. A lambda cannot yet keep the variable of
 * a loop in Sigma#, so the body of a {@code @foreach} that names its row's type becomes a method of its own that takes
 * the row, which its lambdas keep.
 *
 * <p>Pure: no part of the game.
 */
public final class BlazarTranspiler {

    private final String text;
    private final String file;
    /* Every @code block's members, read before the markup: an input may come before the field it binds. */
    private final String declared;
    private final List<Problem> problems = new ArrayList<>();
    private final List<String> usings = new ArrayList<>();
    private final Deque<Block> blocks = new ArrayDeque<>();
    private final List<Piece> hoisted = new ArrayList<>();
    private final StringBuilder raw = new StringBuilder();
    private final List<Piece> members = new ArrayList<>();
    private String path = "";
    private int at;
    private int rows;
    private int children;
    /* How far lines have been counted and the line there: the cursor only goes on, so each line is counted once. */
    private int counted;
    private int countedLine = 1;

    /** The namespace every page and the runtime share. */
    public static final String NAMESPACE = "Blazar";
    /** What a page's class is called after its file's name. */
    public static final String PAGE_SUFFIX = "Page";
    static final String USINGS = "using System.*; using System.IO.*; using System.Collections.*; "
            + "using System.Network.*; using System.Operations.*; using System.Text.*; using System.Execution.*; ";
    private static final Pattern FIELD = Pattern.compile("\\b(string|int|long)\\s+(\\w+)\\s*[=;]");
    private static final Pattern FOREACH = Pattern.compile("^\\s*(\\w[\\w.<>,\\s]*?)\\s+(\\w+)\\s+in\\s+(.+)$",
            Pattern.DOTALL);
    private static final Pattern IDENTIFIER = Pattern.compile("[A-Za-z_]\\w*");
    private static final Pattern ATTRIBUTE = Pattern.compile("@(onclick|bind)\\s*=\\s*(\"[^\"]*\"|'[^']*')");
    /* A component used as a tag: a capital first letter, as Blazor tells a component from an element. */
    private static final Pattern CHILD = Pattern.compile("<([A-Z]\\w*+)((?:[^>\"']++|\"[^\"]*+\"|'[^']*+')*+)>",
            Pattern.DOTALL);
    private static final Pattern CHILD_END = Pattern.compile("</[A-Z]\\w*\\s*>");
    private static final Pattern PARAMETER = Pattern.compile("(\\w+)\\s*=\\s*(\"[^\"]*\"|'[^']*')");
    private static final String VAR = "var";

    private BlazarTranspiler(final String file, final String text) {
        this.file = file;
        this.text = text.replace("\r", "");
        this.declared = codeBlocks(this.text);
        this.blocks.push(new Block(Kind.PAGE, "", new ArrayList<>(), List.of()));
    }

    /** What reading the component {@code text} of the file {@code file} made of it. */
    public static Translation translate(final String file, final String text) {
        return new BlazarTranspiler(file, text).run();
    }

    /** The class name a page of the file {@code file} is given: its name without the extension, and "Page". */
    public static String className(final String file) {
        String name = file.substring(Math.max(file.lastIndexOf('/'), file.lastIndexOf('\\')) + 1);
        final int dot = name.indexOf('.');
        name = dot < 0 ? name : name.substring(0, dot);
        final StringBuilder out = new StringBuilder();
        for (final char c : name.toCharArray()) {
            if (Character.isLetterOrDigit(c) || c == '_') {
                out.append(c);
            }
        }
        if (out.isEmpty() || Character.isDigit(out.charAt(0))) {
            out.insert(0, '_');
        }
        return Character.toUpperCase(out.charAt(0)) + out.substring(1) + PAGE_SUFFIX;
    }

    /** A Sigma# string literal holding {@code text}: quotes, back slashes and line ends escaped. */
    static String literal(final String text) {
        final StringBuilder out = new StringBuilder("\"");
        for (final char c : text.toCharArray()) {
            switch (c) {
                case '\\' -> out.append("\\\\");
                case '"' -> out.append("\\\"");
                case '\n' -> out.append("\\n");
                case '\t' -> out.append("\\t");
                default -> out.append(c);
            }
        }
        return out.append('"').toString();
    }

    /**
     * What came of reading a component.
     *
     * @param className the Sigma# class it became
     * @param path      the address its {@code @page} gave it; empty for a component with none
     * @param source    the Sigma# source of the class
     * @param origins   where each line of that source came from, in order, so that what the compiler says of it is told
     *                  of the file the player wrote
     * @param problems  what could not be read, which make the build fail
     */
    public record Translation(String className, String path, String source, List<Origin> origins,
                              List<Problem> problems) {

        public Translation {
            origins = List.copyOf(origins);
            problems = List.copyOf(problems);
        }
    }

    /**
     * Where a line of the class came from.
     *
     * @param line    the line of the component it was written for, counted from one
     * @param written whether it stands there as it is, a line of {@code @code}, so that a column of it is one of the
     *                component's too
     */
    public record Origin(int line, boolean written) {
    }

    /** One thing that could not be read, where it is. */
    public record Problem(int line, int column, String code, Text message) {
    }

    /* What a block of the markup is: the page itself, an if or an else, a loop. */
    private enum Kind {
        PAGE,
        IF,
        FOREACH
    }

    /*
     * A block being read: what it is, the variable of a loop and its type ("var" when it gives none), where its
     * statements go, and the rows of the loops around it a method made of it takes.
     */
    private record Block(Kind kind, String type, List<Piece> statements, List<String[]> rows) {
    }

    /* A piece of the class: its Sigma#, of one line or more, and where in the component its first line came from. */
    private record Piece(String text, Origin origin) {
    }

    private Translation run() {
        while (at < text.length()) {
            step();
        }
        flush();
        if (blocks.size() > 1) {
            final Kind open = blocks.peek().kind();
            problem(text.length(), "BLZ002", BlazarTexts.NOT_CLOSED.with(open == Kind.IF ? "@if" : "@foreach"));
        }
        final String name = className(file);
        final List<Origin> origins = new ArrayList<>();
        return new Translation(name, path, source(name, origins), origins, problems);
    }

    /* Reads what stands at the cursor: a directive, a block's end, a tag, or text. */
    private void step() {
        final char c = text.charAt(at);
        if (c == '@') {
            atSign();
        } else if (c == '}' && blocks.size() > 1) {
            closeBlock();
        } else if (c == '<' && at + 1 < text.length()
                && (Character.isLetter(text.charAt(at + 1)) || text.charAt(at + 1) == '/')) {
            tag();
        } else {
            raw.append(c);
            at++;
        }
    }

    private void atSign() {
        final String word = wordAfter(at + 1);
        if (at + 1 < text.length() && text.charAt(at + 1) == '@') {
            raw.append('@');
            at += 2;
        } else if (at > 0 && Character.isLetterOrDigit(text.charAt(at - 1))) {
            // An address such as name@host is text, as Razor reads it.
            raw.append('@');
            at++;
        } else if (word.equals("page")) {
            page();
        } else if (word.equals("using")) {
            usings.add(lineAfter(at + 6).trim());
        } else if (word.equals("inject")) {
            lineAfter(at + 7);
        } else if (word.equals("code")) {
            code();
        } else if (word.equals("if")) {
            ifBlock(false);
        } else if (word.equals("foreach")) {
            foreachBlock();
        } else if (at + 1 < text.length() && text.charAt(at + 1) == '(') {
            final int close = balanced(at + 1, '(', ')');
            if (close >= text.length()) {
                // Half written, as it is while somebody types it: said, and nothing after it read as part of it.
                problem(at, "BLZ001", BlazarTexts.NOT_CLOSED.with("@("));
                at = text.length();
                return;
            }
            flush();
            emit("w.Text(\"\" + " + text.substring(at + 1, close + 1) + ");");
            at = close + 1;
        } else if (!word.isEmpty()) {
            final int end = implicitEnd(at + 1);
            flush();
            emit("w.Text(\"\" + (" + text.substring(at + 1, end) + "));");
            at = end;
        } else {
            raw.append('@');
            at++;
        }
    }

    private void page() {
        final int start = at;
        final String rest = lineAfter(at + 5).trim();
        if (rest.length() < 3 || rest.charAt(0) != '"' || rest.charAt(rest.length() - 1) != '"'
                || rest.charAt(1) != '/') {
            problem(start, "BLZ006", BlazarTexts.BAD_PAGE.text());
            return;
        }
        path = rest.substring(1, rest.length() - 1);
    }

    private void code() {
        final int open = text.indexOf('{', at);
        if (open < 0) {
            problem(at, "BLZ001", BlazarTexts.NOT_CLOSED.with("@code"));
            at = text.length();
            return;
        }
        final int close = balanced(open, '{', '}');
        if (close >= text.length()) {
            problem(at, "BLZ001", BlazarTexts.NOT_CLOSED.with("@code"));
            members.clear();
            members.add(new Piece(text.substring(open + 1), new Origin(lineOf(open), true)));
            at = text.length();
            return;
        }
        members.add(new Piece(text.substring(open + 1, close), new Origin(lineOf(open), true)));
        at = close + 1;
    }

    private void ifBlock(final boolean otherwise) {
        final int start = at;
        final int open = text.indexOf('(', at);
        final int close = open < 0 ? -1 : balanced(open, '(', ')');
        final int brace = close < 0 ? -1 : nextNonSpace(close + 1);
        if (open < 0 || close >= text.length() || brace >= text.length() || text.charAt(brace) != '{') {
            problem(start, "BLZ007", BlazarTexts.BAD_HEADER.with("@if"));
            at = text.length();
            return;
        }
        flush();
        emit((otherwise ? "else if " : "if ") + text.substring(open, close + 1) + " {");
        push(Kind.IF, "");
        at = brace + 1;
    }

    private void foreachBlock() {
        final int start = at;
        final int open = text.indexOf('(', at);
        final int close = open < 0 ? -1 : balanced(open, '(', ')');
        final int brace = close < 0 ? -1 : nextNonSpace(close + 1);
        if (open < 0 || close >= text.length() || brace >= text.length() || text.charAt(brace) != '{') {
            problem(start, "BLZ007", BlazarTexts.BAD_HEADER.with("@foreach"));
            at = text.length();
            return;
        }
        final String header = text.substring(open + 1, close);
        final Matcher m = FOREACH.matcher(header);
        flush();
        if (!m.matches()) {
            emit("foreach (" + header + ") {");
            push(Kind.FOREACH, VAR);
            at = brace + 1;
            return;
        }
        final String type = m.group(1).trim();
        final String name = m.group(2);
        final String source = m.group(3).trim();
        if (VAR.equals(type) || rowsUnknown()) {
            emit("foreach (" + type + " " + name + " in " + source + ") {");
            pushLoop(type, name, false);
        } else {
            // The row's body becomes a method of its own, so a click's lambda keeps the row as a parameter.
            final List<String[]> around = new ArrayList<>(blocks.peek().rows());
            final String method = "Row" + rows++;
            final StringBuilder call = new StringBuilder(method).append("(w");
            for (final String[] row : around) {
                call.append(", ").append(row[1]);
            }
            call.append(", ").append(name).append(");");
            emit("foreach (" + type + " " + name + " in " + source + ") { " + call + " }");
            around.add(new String[] {type, name});
            blocks.push(new Block(Kind.FOREACH, method, new ArrayList<>(), around));
        }
        at = brace + 1;
    }

    private void closeBlock() {
        flush();
        final Block block = blocks.pop();
        if (block.kind() == Kind.FOREACH && !block.type().equals(VAR) && block.type().startsWith("Row")) {
            final StringBuilder method = new StringBuilder("    void ").append(block.type()).append("(Writer w");
            for (final String[] row : block.rows()) {
                method.append(", ").append(row[0]).append(' ').append(row[1]);
            }
            final Origin here = new Origin(lineOf(at), false);
            hoisted.add(new Piece(method.append(") {").toString(), here));
            for (final Piece statement : block.statements()) {
                hoisted.add(new Piece("        " + statement.text(), statement.origin()));
            }
            hoisted.add(new Piece("    }", here));
        } else {
            emit("}");
        }
        at++;
        // An else, or an else if, goes on from the block just closed.
        final int next = nextNonSpace(at);
        if (block.kind() == Kind.IF && text.startsWith("else", next) && !isWordChar(next + 4)) {
            final int after = nextNonSpace(next + 4);
            if (text.startsWith("if", after) && !isWordChar(after + 2)) {
                at = after;
                ifBlock(true);
            } else if (after < text.length() && text.charAt(after) == '{') {
                emit("else {");
                push(Kind.IF, "");
                at = after + 1;
            }
        }
    }

    /* A tag, with its @onclick and @bind turned into the names a form sends; its other @ expressions written. */
    private void tag() {
        final int end = tagEnd(at);
        final String tag = text.substring(at, end);
        at = end;
        final Matcher child = CHILD.matcher(tag);
        if (child.matches()) {
            child(child.group(1), child.group(2));
            return;
        }
        if (CHILD_END.matcher(tag).matches()) {
            // A component's closing tag: it was rendered whole where it opened.
            return;
        }
        int from = 0;
        final Matcher attribute = ATTRIBUTE.matcher(tag);
        while (attribute.find()) {
            text(tag.substring(from, attribute.start()));
            final String value = attribute.group(2).substring(1, attribute.group(2).length() - 1).trim();
            flush();
            if (attribute.group(1).equals("onclick")) {
                emit("w.Raw(\"name=\\\"_e\" + w.On(" + handler(value) + ") + \"\\\"\");");
            } else {
                bind(value);
            }
            from = attribute.end();
        }
        text(tag.substring(from));
    }

    /*
     * A component used inside this one, as Blazor writes it: kept in a field of its own, so it keeps its state between
     * renders, its attributes set on its fields before it renders into the same writer, its clicks with it.
     */
    private void child(final String component, final String attributes) {
        final String field = "_child" + children++;
        final String type = className(component);
        members.add(new Piece("    " + type + " " + field + " = new " + type + "();", new Origin(lineOf(at), false)));
        flush();
        final Matcher attribute = PARAMETER.matcher(attributes);
        while (attribute.find()) {
            emit(field + "." + attribute.group(1) + " = " + parameter(attribute.group(2)) + ";");
        }
        emit(field + ".Render(w);");
    }

    /* What a component's attribute sets its field to: an expression after @, a number, or the text written. */
    private static String parameter(final String quoted) {
        final String value = quoted.substring(1, quoted.length() - 1);
        if (value.startsWith("@")) {
            return value.substring(1);
        }
        return value.matches("-?\\d+") ? value : literal(value);
    }

    /* The handler a click runs: a method of the page called, or the lambda written. */
    private String handler(final String value) {
        if (IDENTIFIER.matcher(value).matches()) {
            return "() => { " + value + "(); }";
        }
        final int arrow = value.indexOf("=>");
        final String body = arrow < 0 ? value : value.substring(arrow + 2).trim();
        if (rowsUnknown()) {
            problem(at, "BLZ003", BlazarTexts.ROW_TYPE.text());
        }
        return body.startsWith("{") ? "() => " + body : "() => { " + body + "; }";
    }

    /* An input bound to a field: its name and the field's value; the value sent back put in the field. */
    private void bind(final String field) {
        if (!IDENTIFIER.matcher(field).matches()) {
            problem(at, "BLZ004", BlazarTexts.BIND_FIELD.text());
            return;
        }
        final String conversion = switch (fieldType(field)) {
            case "int" -> "Read.Int(v)";
            case "long" -> "Read.Long(v)";
            default -> "v";
        };
        emit("w.Raw(\"name=\\\"_b\" + w.Bind(v => { " + field + " = " + conversion + "; }) + \"\\\" value=\\\"\""
                + " + Html.Escape(\"\" + " + field + ") + \"\\\"\");");
    }

    /* Text of the markup, its @ expressions written as they come. */
    private void text(final String piece) {
        int i = 0;
        while (i < piece.length()) {
            final char c = piece.charAt(i);
            if (c == '@' && i + 1 < piece.length() && piece.charAt(i + 1) == '@') {
                raw.append('@');
                i += 2;
            } else if (c == '@' && i + 1 < piece.length() && piece.charAt(i + 1) == '(') {
                final int close = balancedIn(piece, i + 1, '(', ')');
                flush();
                emit("w.Text(\"\" + " + piece.substring(i + 1, Math.min(close + 1, piece.length())) + ");");
                i = close + 1;
            } else if (c == '@' && i + 1 < piece.length() && Character.isLetter(piece.charAt(i + 1))
                    && (i == 0 || !Character.isLetterOrDigit(piece.charAt(i - 1)))) {
                final int end = implicitEndIn(piece, i + 1);
                flush();
                emit("w.Text(\"\" + (" + piece.substring(i + 1, end) + "));");
                i = end;
            } else {
                raw.append(c);
                i++;
            }
        }
    }

    // the class written

    /* The class as Sigma#, with where each of its lines came from put in {@code origins}, one for every line. */
    private String source(final String name, final List<Origin> origins) {
        final StringBuilder head = new StringBuilder(USINGS);
        for (final String using : usings) {
            final String plain = using.endsWith(";") ? using.substring(0, using.length() - 1).trim() : using;
            head.append("using ").append(plain.endsWith("*") ? plain : plain + ".*").append("; ");
        }
        head.append("\nnamespace ").append(NAMESPACE).append(";\nclass ").append(name).append(" : Component {");
        final Origin top = new Origin(1, false);
        final StringBuilder out = new StringBuilder();
        // Nothing of the first three lines stands in the component: all three are said of its top.
        head.toString().lines().forEach(line -> write(out, origins, new Piece(line, top)));
        members.forEach(member -> write(out, origins, member));
        write(out, origins, new Piece("    public override void Render(Writer w) {", top));
        for (final Piece statement : blocks.getLast().statements()) {
            write(out, origins, new Piece("        " + statement.text(), statement.origin()));
        }
        write(out, origins, new Piece("    }", top));
        hoisted.forEach(piece -> write(out, origins, piece));
        write(out, origins, new Piece("}", top));
        return out.toString();
    }

    /* Writes a piece and ends its line, each of its lines coming from the one after the last. */
    private static void write(final StringBuilder out, final List<Origin> origins, final Piece piece) {
        out.append(piece.text()).append('\n');
        int line = piece.origin().line();
        origins.add(piece.origin());
        for (int i = piece.text().indexOf('\n'); i >= 0; i = piece.text().indexOf('\n', i + 1)) {
            line++;
            origins.add(new Origin(line, piece.origin().written()));
        }
    }

    // helpers

    /* The line of the component the character at {@code index} is on, counted from one. */
    private int lineOf(final int index) {
        final int to = Math.min(index, text.length());
        if (to < counted) {
            counted = 0;
            countedLine = 1;
        }
        for (; counted < to; counted++) {
            if (text.charAt(counted) == '\n') {
                countedLine++;
            }
        }
        return countedLine;
    }

    private void flush() {
        if (!raw.isEmpty()) {
            emit("w.Raw(" + literal(raw.toString()) + ");");
            raw.setLength(0);
        }
    }

    private void emit(final String statement) {
        blocks.peek().statements().add(new Piece(statement, new Origin(lineOf(at), false)));
    }

    private void push(final Kind kind, final String type) {
        blocks.push(new Block(kind, type, blocks.peek().statements(), blocks.peek().rows()));
    }

    /* A loop read in place, its statements in the block around it; a var loop's row cannot be kept. */
    private void pushLoop(final String type, final String name, final boolean kept) {
        final List<String[]> rowsAround = new ArrayList<>(blocks.peek().rows());
        if (kept) {
            rowsAround.add(new String[] {type, name});
        }
        blocks.push(new Block(Kind.FOREACH, VAR.equals(type) ? VAR : "", blocks.peek().statements(), rowsAround));
    }

    /* Whether a loop around the cursor is one whose row a method cannot take: a var loop read in place. */
    private boolean rowsUnknown() {
        for (final Block block : blocks) {
            if (block.kind() == Kind.FOREACH && VAR.equals(block.type())) {
                return true;
            }
        }
        return false;
    }

    /* The type @code gives a field, as it declares it; "string" when it does not say. */
    private String fieldType(final String field) {
        final Matcher m = FIELD.matcher(declared);
        while (m.find()) {
            if (m.group(2).equals(field)) {
                return m.group(1);
            }
        }
        return "string";
    }

    private String wordAfter(final int from) {
        int end = from;
        while (end < text.length() && isWordChar(end)) {
            end++;
        }
        return text.substring(Math.min(from, text.length()), end);
    }

    /* The rest of the line from {@code from}, the cursor moved past its end. */
    private String lineAfter(final int from) {
        final int end = text.indexOf('\n', Math.min(from, text.length()));
        final String line = text.substring(Math.min(from, text.length()), end < 0 ? text.length() : end);
        at = end < 0 ? text.length() : end + 1;
        return line;
    }

    private boolean isWordChar(final int i) {
        return i < text.length() && (Character.isLetterOrDigit(text.charAt(i)) || text.charAt(i) == '_');
    }

    private int nextNonSpace(final int from) {
        int i = from;
        while (i < text.length() && Character.isWhitespace(text.charAt(i))) {
            i++;
        }
        return i;
    }

    private int balanced(final int open, final char opening, final char closing) {
        return balancedIn(text, open, opening, closing);
    }

    private int implicitEnd(final int from) {
        return implicitEndIn(text, from);
    }

    /* Where a tag ends: past its '>', quotes read through. */
    private int tagEnd(final int from) {
        char quote = 0;
        for (int i = from; i < text.length(); i++) {
            final char c = text.charAt(i);
            if (quote != 0) {
                quote = c == quote ? 0 : quote;
            } else if (c == '"' || c == '\'') {
                quote = c;
            } else if (c == '>') {
                return i + 1;
            }
        }
        return text.length();
    }

    private void problem(final int index, final String code, final Text message) {
        int line = 1;
        int column = 1;
        for (int i = 0; i < Math.min(index, text.length()); i++) {
            if (text.charAt(i) == '\n') {
                line++;
                column = 1;
            } else {
                column++;
            }
        }
        problems.add(new Problem(line, column, code, message));
    }

    /* What every @code block of {@code s} holds, joined. */
    private static String codeBlocks(final String s) {
        final StringBuilder found = new StringBuilder();
        int from = s.indexOf("@code");
        while (from >= 0) {
            final int open = s.indexOf('{', from);
            if (open < 0) {
                break;
            }
            final int close = balancedIn(s, open, '{', '}');
            found.append(s, open + 1, Math.min(close, s.length())).append('\n');
            from = s.indexOf("@code", close);
        }
        return found.toString();
    }

    /* The place of the bracket that closes the one at {@code open}, quotes and nesting read through. */
    private static int balancedIn(final String s, final int open, final char opening, final char closing) {
        int depth = 0;
        char quote = 0;
        for (int i = open; i < s.length(); i++) {
            final char c = s.charAt(i);
            if (quote != 0) {
                if (c == '\\') {
                    i++;
                } else if (c == quote) {
                    quote = 0;
                }
            } else if (c == '"' || c == '\'') {
                quote = c;
            } else if (c == opening) {
                depth++;
            } else if (c == closing && --depth == 0) {
                return i;
            }
        }
        return s.length();
    }

    /* Where an implicit expression ends: names joined by dots, with calls and indexes, a trailing dot left as text. */
    private static int implicitEndIn(final String s, final int from) {
        int i = from;
        while (i < s.length()) {
            final char c = s.charAt(i);
            if (Character.isLetterOrDigit(c) || c == '_') {
                i++;
            } else if (c == '(') {
                i = balancedIn(s, i, '(', ')') + 1;
            } else if (c == '[') {
                i = balancedIn(s, i, '[', ']') + 1;
            } else if (c == '.' && i + 1 < s.length() && Character.isLetter(s.charAt(i + 1))) {
                i++;
            } else {
                break;
            }
        }
        return Math.min(i, s.length());
    }
}
