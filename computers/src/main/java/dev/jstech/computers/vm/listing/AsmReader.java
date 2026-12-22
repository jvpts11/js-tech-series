/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.vm.listing;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Reads a listing back into a program.
 *
 * <p>The runtime loads this text, not something else the compiler kept to itself, so a player can
 * open a file, follow what it does, and know that is what runs. That only holds if the text can be
 * read back exactly, which is what this does.
 *
 * <p>It never throws: a line it cannot read is reported and the next one is tried, so a file mangled
 * in an editor says everything that is wrong with it at once. The problems are the listing's own, so
 * reading one needs nothing from the language that wrote it.
 */
@TextHolder
public final class AsmReader {

    /** Past this many, further problems are almost always the same mistake echoing. */
    public static final int MAX_PROBLEMS = 100;

    /* What a number in the listing has to be, said in the reader's language inside the problem that quotes it. */
    private static final TextKey WHOLE_NUMBER = TextKey.of("jsc.vm.asm_reader.whole_number", "a whole number");

    private final String[] lines;
    private final List<ListingProblem> problems = new ArrayList<>();

    private AsmType type;
    private AsmMethod.Builder method;

    /** Reads {@code text}, a listing or one packed ({@link PackedListing}). */
    public AsmReader(final String text) {
        this.lines = PackedListing.opened(text).split("\n", -1);
    }

    /**
     * Reads the whole listing, and gives back its first build: the only one, unless it is a universal build. Always
     * gives back a program, even one nothing could be read into.
     */
    public AsmProgram read() {
        return this.readAll().getFirst();
    }

    /**
     * Reads every build the listing carries, in the order it carries them: one, or one for each instruction set of a
     * universal build, which is the listings of its builds one after another, each from its own {@code .asm} line
     * ({@link AsmWriter#universal}). Never empty: a listing nothing could be read into gives back one empty program.
     */
    public List<AsmProgram> readAll() {
        int at = 0;
        while (at < this.lines.length && code(this.lines[at]).isBlank()) {
            at++;
        }
        if (at >= this.lines.length || !isHead(this.lines[at])) {
            this.report(1, ListingError.MISSING_VERSION_LINE);
            return List.of(new AsmProgram());
        }
        final List<AsmProgram> builds = new ArrayList<>();
        AsmProgram program = this.begin(at, builds);
        for (int line = at + 1; program != null && line < this.lines.length; line++) {
            if (isHead(this.lines[line])) {
                this.closeMethod();
                this.type = null;
                program = this.begin(line, builds);
            } else {
                this.readLine(program, this.lines[line], line + 1);
            }
        }
        this.closeMethod();
        return List.copyOf(builds);
    }

    /** Whether the listing read has anything wrong with it; a listing that has does not run. */
    public boolean hasProblems() {
        return !this.problems.isEmpty();
    }

    /** What was wrong with the listing, by position, in the order it was found within one line. */
    public List<ListingProblem> problems() {
        final List<ListingProblem> copy = new ArrayList<>(this.problems);
        copy.sort(Comparator.comparingInt(ListingProblem::line).thenComparingInt(ListingProblem::column));
        return Collections.unmodifiableList(copy);
    }

    /* Whether that line opens a build: the .asm line that names the format it is written in. */
    private static boolean isHead(final String raw) {
        return code(raw).trim().startsWith(".asm ");
    }

    /*
     * Starts the build whose .asm line is at that index, adding it to the builds: the program to read the lines after
     * it into, or null when its version is one this reader cannot read, which ends the reading.
     */
    private AsmProgram begin(final int at, final List<AsmProgram> builds) {
        final String versionText = code(this.lines[at]).trim().substring(".asm ".length()).trim();
        final int version = number(versionText, at + 1, -1);
        if (version > AsmProgram.VERSION) {
            this.report(at + 1, ListingError.VERSION_TOO_NEW, AsmProgram.VERSION, version);
            builds.add(new AsmProgram(version));
            return null;
        }
        if (version >= 0 && version < AsmProgram.OLDEST_VERSION) {
            this.report(at + 1, ListingError.VERSION_TOO_OLD, version, AsmProgram.OLDEST_VERSION);
            builds.add(new AsmProgram(version));
            return null;
        }
        final AsmProgram program = new AsmProgram(version < 0 ? AsmProgram.VERSION : version);
        builds.add(program);
        return program;
    }

    private void report(final int line, final ListingError error, final Object... arguments) {
        if (this.problems.size() < MAX_PROBLEMS) {
            this.problems.add(new ListingProblem(line, 1, error.code(), error.message(arguments)));
        }
    }

    private void readLine(final AsmProgram program, final String raw, final int line) {
        final String code = code(raw).stripTrailing();
        if (code.isBlank()) {
            return;
        }
        final String trimmed = code.trim();
        if (trimmed.startsWith(".")) {
            this.readDirective(program, trimmed, line);
            return;
        }
        this.readInstruction(program, trimmed, comment(raw), line);
    }

    private void readDirective(final AsmProgram program, final String text, final int line) {
        final int space = text.indexOf(' ');
        final String word = space < 0 ? text.substring(1) : text.substring(1, space);
        final String rest = space < 0 ? "" : text.substring(space + 1).trim();
        switch (word) {
            case "arch" -> {
                /*
                 * Only the shape of the name is checked. Whether a name is one anything answers to is a question
                 * about the machines there are, which is not something a listing can be read against.
                 */
                final int colon = rest.indexOf(':');
                if (colon <= 0 || colon == rest.length() - 1) {
                    this.report(line, ListingError.MALFORMED_OPERAND, rest, ".arch");
                    return;
                }
                program.setIsa(rest, line);
            }
            case "start" -> {
                /*
                 * "<Type> <shape>"; a listing that names no shape is a script, which is what the only
                 * kind of program there used to be would have been.
                 */
                final int split = rest.indexOf(' ');
                program.setEntryPoint(split < 0 ? rest : rest.substring(0, split),
                        Shape.of(split < 0 ? "" : rest.substring(split + 1).trim()));
            }
            case "class", "struct", "record", "interface", "enum" -> {
                this.closeMethod();
                this.type = this.readTypeHead(AsmType.Kind.written(word), rest);
                program.addType(this.type);
            }
            case "delegate" -> {
                this.closeMethod();
                this.type = this.readDelegate(rest, line);
                program.addType(this.type);
            }
            /*
             * A line that belongs to the type ends the method being read: an instruction after it is outside any
             * method, and said to be, rather than joining the method before it.
             */
            case "field" -> {
                this.closeMethod();
                this.readField(rest, line);
            }
            case "event" -> {
                this.closeMethod();
                this.readEvent(rest, line);
            }
            case "value" -> {
                this.closeMethod();
                this.readValue(rest, line);
            }
            case "method" -> this.readMethodHead(rest, line);
            case "source", "try", "line", "local" -> this.readNewerDirective(program, word, rest, line);
            default -> this.report(line, ListingError.UNKNOWN_DIRECTIVE, "." + word);
        }
    }

    /*
     * The directives the newest version of the format brought: the file a type was written in, a protected stretch of
     * the method being read, the line (and, for the debugger, the column) of the source what follows came from, and a
     * variable the source named, which only a build for the debugger writes.
     */
    private void readNewerDirective(final AsmProgram program, final String word, final String rest,
                                    final int line) {
        if (program.version() < AsmProgram.VERSION) {
            this.report(line, ListingError.NEEDS_NEWER_FORMAT, "." + word, AsmProgram.VERSION, program.version());
            return;
        }
        if ("source".equals(word)) {
            this.closeMethod();
            if (!this.outsideType(".source", line)) {
                this.type.setSource(rest);
            }
            return;
        }
        if (this.method == null || !this.method.hasBody()) {
            this.report(line, ListingError.DIRECTIVE_OUTSIDE_TYPE, "." + word);
            return;
        }
        if ("line".equals(word)) {
            // "12", or "12 9" in a build for the debugger, which says the column of the statement too.
            final String[] parts = rest.split("\\s+");
            this.method.at(this.number(parts[0], line, 0), parts.length > 1 ? this.number(parts[1], line, 0) : 0);
            return;
        }
        if ("local".equals(word)) {
            this.readLocal(rest, line);
            return;
        }
        // "L1 L2 catch Type L3 L4" or "L1 L2 finally L3 L4".
        final String[] parts = rest.split("\\s+");
        final boolean cleanup = parts.length == 5 && "finally".equals(parts[2]);
        if (!cleanup && (parts.length != 6 || !"catch".equals(parts[2]))) {
            this.report(line, ListingError.MALFORMED_OPERAND, rest, ".try");
            return;
        }
        this.method.addHandler(cleanup ? new AsmMethod.Handler(parts[0], parts[1], null, parts[3], parts[4])
                : new AsmMethod.Handler(parts[0], parts[1], parts[3], parts[4], parts[5]), line);
    }

    /*
     * "slot 3 logs long", "kept 2 Field total int" (or "kept this ..." inside a lambda) or "memory 4 cell Cell", each
     * with "param " before it for a parameter: where a variable the source named lives, as a build for the debugger
     * writes it. The type comes last, as it may hold spaces.
     */
    private void readLocal(final String written, final int line) {
        final boolean parameter = written.startsWith("param ");
        final String rest = parameter ? written.substring("param ".length()).trim() : written;
        final AsmMethod.Where where = switch (rest.split("\\s+", 2)[0]) {
            case "slot" -> AsmMethod.Where.SLOT;
            case "kept" -> AsmMethod.Where.KEPT;
            case "memory" -> AsmMethod.Where.MEMORY;
            default -> null;
        };
        final boolean kept = where == AsmMethod.Where.KEPT;
        final int words = kept ? 5 : 4;
        final String[] parts = rest.split("\\s+", words);
        if (where == null || parts.length < words) {
            this.report(line, ListingError.MALFORMED_OPERAND, rest, ".local");
            return;
        }
        final boolean own = kept && "this".equals(parts[1]);
        final int slot = own ? -1 : this.number(parts[1], line, 0);
        if (!own && (slot < 0 || slot >= this.method.placeCount())) {
            this.report(line, ListingError.SLOT_OUT_OF_RANGE, slot, this.method.placeCount());
            return;
        }
        this.method.addLocal(new AsmMethod.Local(parameter, where, slot, kept ? parts[2] : "", parts[words - 2],
                parts[words - 1]));
    }

    private AsmType readTypeHead(final AsmType.Kind kind, final String rest) {
        final int colon = rest.indexOf(':');
        final AsmType read = new AsmType(kind, (colon < 0 ? rest : rest.substring(0, colon)).trim());
        if (colon >= 0) {
            for (final String base : splitTypes(rest.substring(colon + 1))) {
                read.addBase(base);
            }
        }
        return read;
    }

    /*
     * ".delegate bool Finder(string, out int)" carries the whole shape on one line, because a
     * delegate is a shape and nothing else.
     */
    private AsmType readDelegate(final String rest, final int line) {
        final int open = rest.indexOf('(');
        final int close = rest.lastIndexOf(')');
        if (open < 0 || close < open) {
            this.report(line, ListingError.MALFORMED_OPERAND, rest, ".delegate");
            return new AsmType(AsmType.Kind.DELEGATE, rest);
        }
        final int nameStart = nameStart(rest, open);
        final AsmType read = new AsmType(AsmType.Kind.DELEGATE, rest.substring(nameStart, open).trim());
        read.setInvoke(new AsmMethod("Invoke", rest.substring(0, nameStart).trim(),
                splitTypes(rest.substring(open + 1, close)), false, 0, null));
        return read;
    }

    private void readField(final String rest, final int line) {
        if (this.outsideType(".field", line)) {
            return;
        }
        final boolean isStatic = rest.startsWith("static ");
        final String body = isStatic ? rest.substring("static ".length()).trim() : rest;
        final int split = body.lastIndexOf(' ');
        if (split < 0) {
            this.report(line, ListingError.MALFORMED_OPERAND, rest, ".field");
            return;
        }
        this.type.addField(new AsmType.Field(body.substring(split + 1).trim(),
                body.substring(0, split).trim(), isStatic));
    }

    private void readEvent(final String rest, final int line) {
        if (this.outsideType(".event", line)) {
            return;
        }
        final int split = rest.lastIndexOf(' ');
        if (split < 0) {
            this.report(line, ListingError.MALFORMED_OPERAND, rest, ".event");
            return;
        }
        this.type.addEvent(new AsmType.Event(rest.substring(split + 1).trim(),
                rest.substring(0, split).trim()));
    }

    private void readValue(final String rest, final int line) {
        if (this.outsideType(".value", line)) {
            return;
        }
        final int equals = rest.indexOf('=');
        if (equals < 0) {
            this.report(line, ListingError.MALFORMED_OPERAND, rest, ".value");
            return;
        }
        this.type.addValue(new AsmType.Value(rest.substring(0, equals).trim(),
                this.number(rest.substring(equals + 1).trim(), line, 0)));
    }

    private void readMethodHead(final String rest, final int line) {
        this.closeMethod();
        if (this.outsideType(".method", line)) {
            return;
        }
        final boolean isStatic = rest.startsWith("static ");
        String body = isStatic ? rest.substring("static ".length()).trim() : rest;
        int slots = 0;
        boolean hasBody = false;
        final int slotsAt = body.lastIndexOf(" slots ");
        if (slotsAt >= 0) {
            slots = this.number(body.substring(slotsAt + " slots ".length()).trim(), line, 0);
            if (slots < 0 || slots > AsmMethod.MOST_SLOTS) {
                // Reported rather than built: a method may not need fewer than none, nor more than a frame can hold.
                this.report(line, ListingError.MALFORMED_OPERAND, rest, ".method");
                return;
            }
            body = body.substring(0, slotsAt).trim();
            hasBody = true;
        }
        final int open = body.indexOf('(');
        final int close = body.lastIndexOf(')');
        if (open < 0 || close < open) {
            this.report(line, ListingError.MALFORMED_OPERAND, rest, ".method");
            return;
        }
        final int nameStart = nameStart(body, open);
        this.method = new AsmMethod.Builder(body.substring(nameStart, open).trim(),
                body.substring(0, nameStart).trim(), splitTypes(body.substring(open + 1, close)),
                isStatic, slots, hasBody);
    }

    private void readInstruction(final AsmProgram program, final String text, final String comment, final int line) {
        if (this.method == null) {
            this.report(line, ListingError.INSTRUCTION_OUTSIDE_METHOD);
            return;
        }
        if (!this.method.hasBody()) {
            // Instructions under a header with no slots line would be dropped when the method is built.
            this.report(line, ListingError.NO_BODY_TO_HOLD);
            return;
        }
        String rest = text;
        String label = null;
        final int colon = rest.indexOf(':');
        final int space = rest.indexOf(' ');
        if (colon > 0 && (space < 0 || colon < space)) {
            label = rest.substring(0, colon).trim();
            rest = rest.substring(colon + 1).trim();
        }
        final int split = rest.indexOf(' ');
        final String word = split < 0 ? rest : rest.substring(0, split);
        final String operandText = split < 0 ? "" : rest.substring(split + 1).trim();
        final Opcode opcode = Opcode.written(word);
        if (opcode == null) {
            this.report(line, ListingError.UNKNOWN_INSTRUCTION, word);
            return;
        }
        if (opcode.since() > program.version()) {
            this.report(line, ListingError.NEEDS_NEWER_FORMAT, word, opcode.since(), program.version());
            return;
        }
        if (!opcode.takesOperand() && !operandText.isEmpty()) {
            this.report(line, ListingError.UNEXPECTED_OPERAND, word);
            return;
        }
        if (opcode.takesOperand() && operandText.isEmpty()) {
            this.report(line, ListingError.MISSING_OPERAND, word);
            return;
        }
        final IOperand operand = opcode.takesOperand()
                ? this.readOperand(opcode, operandText, line) : null;
        if (opcode.takesOperand() && operand == null) {
            return;
        }
        this.method.add(new Instruction(label, opcode, operand, comment), line);
    }

    private IOperand readOperand(final Opcode opcode, final String text, final int line) {
        try {
            return switch (opcode.shape()) {
                case I4, SLOT -> {
                    final int value = Integer.parseInt(text);
                    yield opcode.shape() == Opcode.OperandShape.SLOT
                            ? new IOperand.Slot(value) : new IOperand.I4(value);
                }
                case I8 -> new IOperand.I8(Long.parseLong(text));
                case R4 -> new IOperand.R4(Float.parseFloat(text));
                case R8 -> new IOperand.R8(Double.parseDouble(text));
                case TEXT -> this.readText(text, line, opcode);
                case LABEL -> new IOperand.Label(text);
                case FIELD -> {
                    final int dot = text.lastIndexOf('.');
                    yield dot < 0 ? new IOperand.Field((String) null, text)
                            : new IOperand.Field(text.substring(0, dot), text.substring(dot + 1));
                }
                case METHOD -> this.readMethodOperand(text, line);
                case CONSTRUCTOR -> this.readConstructorOperand(text, line);
                case REGION -> new IOperand.Region(text);
                case REGION_JUMP -> {
                    final int space = text.indexOf(' ');
                    if (space <= 0) {
                        throw new IllegalArgumentException(text);
                    }
                    yield new IOperand.RegionJump(text.substring(0, space), text.substring(space + 1).trim());
                }
                default -> new IOperand.Type(text);
            };
        } catch (final IllegalArgumentException notReadable) {
            // Covers a bad number and a type name left blank, such as an owner missing before a dot.
            this.report(line, ListingError.MALFORMED_OPERAND, text, opcode.text());
            return null;
        }
    }

    private IOperand readText(final String text, final int line, final Opcode opcode) {
        if (!quoted(text)) {
            this.report(line, ListingError.MALFORMED_OPERAND, text, opcode.text());
            return null;
        }
        return new IOperand.Text(unquote(text));
    }

    private IOperand readMethodOperand(final String text, final int line) {
        final int open = text.indexOf('(');
        final int close = text.indexOf(')', open + 1);
        final int arrow = text.indexOf("->", close < 0 ? 0 : close);
        if (open < 0 || close < 0 || arrow < 0) {
            this.report(line, ListingError.MALFORMED_OPERAND, text, "call");
            return null;
        }
        final String head = text.substring(0, open);
        int dot = head.lastIndexOf('.');
        // A constructor's name starts with a dot of its own, so its owner ends at the dot before that one.
        if (dot > 0 && head.charAt(dot - 1) == '.') {
            dot--;
        }
        if (dot < 0) {
            this.report(line, ListingError.MALFORMED_OPERAND, text, "call");
            return null;
        }
        return new IOperand.Method(head.substring(0, dot).trim(), head.substring(dot + 1).trim(),
                splitTypes(text.substring(open + 1, close)), text.substring(arrow + 2).trim());
    }

    private IOperand readConstructorOperand(final String text, final int line) {
        final int open = text.indexOf('(');
        final int close = text.lastIndexOf(')');
        if (open < 0 || close < open) {
            this.report(line, ListingError.MALFORMED_OPERAND, text, "newobj");
            return null;
        }
        return new IOperand.Constructor(text.substring(0, open).trim(),
                splitTypes(text.substring(open + 1, close)));
    }

    private boolean outsideType(final String directive, final int line) {
        if (this.type == null) {
            this.report(line, ListingError.DIRECTIVE_OUTSIDE_TYPE, directive);
            return true;
        }
        return false;
    }

    private void closeMethod() {
        if (this.method != null && this.type != null) {
            this.checkLabels(this.method);
            this.type.addMethod(this.method.build());
        }
        this.method = null;
    }

    /*
     * A branch that names a label nothing carries would send the runtime nowhere, so it is caught
     * here, where the line it was written on is still known.
     */
    private void checkLabels(final AsmMethod.Builder built) {
        final Set<String> marked = new HashSet<>();
        final List<Instruction> instructions = built.instructions();
        for (int i = 0; i < instructions.size(); i++) {
            final String label = instructions.get(i).label();
            // Branches resolve by name, so a second line with the same label would silently take them all.
            if (label != null && !marked.add(label)) {
                this.report(built.lineOf(i), ListingError.DUPLICATE_LABEL, label);
            }
        }
        for (int i = 0; i < instructions.size(); i++) {
            if (instructions.get(i).operand() instanceof IOperand.Slot slot
                    && (slot.index() < 0 || slot.index() >= built.placeCount())) {
                this.report(built.lineOf(i), ListingError.SLOT_OUT_OF_RANGE, slot.index(), built.placeCount());
            }
            if (instructions.get(i).operand() instanceof IOperand.Label target
                    && !marked.contains(target.name())) {
                this.report(built.lineOf(i), ListingError.UNKNOWN_LABEL, target.name());
            }
            if (instructions.get(i).operand() instanceof IOperand.RegionJump target
                    && !marked.contains(target.label())) {
                this.report(built.lineOf(i), ListingError.UNKNOWN_LABEL, target.label());
            }
        }
        final List<AsmMethod.Handler> handlers = built.handlers();
        for (int i = 0; i < handlers.size(); i++) {
            final AsmMethod.Handler handler = handlers.get(i);
            for (final String label : List.of(handler.start(), handler.end(), handler.handler(), handler.through())) {
                if (!marked.contains(label)) {
                    this.report(built.handlerLineOf(i), ListingError.UNKNOWN_LABEL, label);
                }
            }
        }
    }

    private int number(final String text, final int line, final int fallback) {
        try {
            return Integer.parseInt(text.trim());
        } catch (final NumberFormatException notANumber) {
            this.report(line, ListingError.MALFORMED_OPERAND, text, WHOLE_NUMBER);
            return fallback;
        }
    }

    // Everything after a semicolon is for the reader, unless the semicolon is inside a piece of text.
    private static String code(final String line) {
        final int end = commentStart(line);
        return end < 0 ? line : line.substring(0, end);
    }

    private static String comment(final String line) {
        final int start = commentStart(line);
        return start < 0 ? null : line.substring(start + 1).trim();
    }

    private static int commentStart(final String line) {
        boolean inText = false;
        for (int i = 0; i < line.length(); i++) {
            final char c = line.charAt(i);
            if (c == '\\' && inText) {
                i++;
            } else if (c == '"') {
                inText = !inText;
            } else if (c == ';' && !inText) {
                return i;
            }
        }
        return -1;
    }

    // A comma inside angle brackets belongs to the type it is in, not to the list around it.
    private static List<String> splitTypes(final String text) {
        final List<String> types = new ArrayList<>();
        int depth = 0;
        int start = 0;
        for (int i = 0; i < text.length(); i++) {
            final char c = text.charAt(i);
            if (c == '<') {
                depth++;
            } else if (c == '>') {
                depth--;
            } else if (c == ',' && depth == 0) {
                add(types, text.substring(start, i));
                start = i + 1;
            }
        }
        add(types, text.substring(start));
        return types;
    }

    private static void add(final List<String> types, final String value) {
        if (!value.isBlank()) {
            types.add(value.trim());
        }
    }

    // The name of a method or a delegate is the word just before its brackets.
    /*
     * A constructor is named after its type, namespace and all, so a dot is part of a method's name as
     * much as a letter is; reading back to the last one would have cut Farm.Counter down to Counter.
     */
    private static int nameStart(final String text, final int open) {
        int at = open - 1;
        while (at >= 0 && (Character.isLetterOrDigit(text.charAt(at)) || text.charAt(at) == '_'
                || text.charAt(at) == '.')) {
            at--;
        }
        return at + 1;
    }

    // A closing quote preceded by an odd run of backslashes is escaped, so it closes nothing.
    private static boolean quoted(final String text) {
        if (text.length() < 2 || text.charAt(0) != '"' || text.charAt(text.length() - 1) != '"') {
            return false;
        }
        int backslashes = 0;
        for (int i = text.length() - 2; i > 0 && text.charAt(i) == '\\'; i--) {
            backslashes++;
        }
        return backslashes % 2 == 0;
    }

    private static String unquote(final String text) {
        final StringBuilder value = new StringBuilder();
        for (int i = 1; i < text.length() - 1; i++) {
            final char c = text.charAt(i);
            if (c != '\\' || i + 1 >= text.length() - 1) {
                value.append(c);
                continue;
            }
            i++;
            value.append(switch (text.charAt(i)) {
                case 'n' -> '\n';
                case 't' -> '\t';
                case 'r' -> '\r';
                case '0' -> '\0';
                default -> text.charAt(i);
            });
        }
        return value.toString();
    }
}
