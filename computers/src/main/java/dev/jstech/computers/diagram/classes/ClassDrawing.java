/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.diagram.classes;

import dev.jstech.computers.diagram.Drawing;
import dev.jstech.computers.diagram.Drawing.Shape;
import dev.jstech.computers.diagram.classes.SourceOutline.Group;
import dev.jstech.computers.diagram.classes.SourceOutline.Member;
import dev.jstech.computers.diagram.classes.SourceOutline.Type;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.jetbrains.annotations.Nullable;

/**
 * A drawing of a program's types, taken from its sources and written back into them (computers/docs/design/
 * programs.md). Writing changes what the drawing shows and nothing else: a type's head, a member's head, the members
 * drawn or taken off. What somebody wrote between a method's braces stays as it is. Pure.
 */
public final class ClassDrawing {

    /** A type of any kind; which one, it says. */
    public static final String TYPE = "type";
    public static final String NOTE = "note";
    public static final String WORDS = "words";
    public static final String NAME = "name";
    /** What kind of type: a source's own word for it. */
    public static final String KIND = "kind";
    /** The words before it, one space apart. */
    public static final String MODIFIERS = "modifiers";
    public static final String BASES = "bases";
    public static final String FIELDS = "fields";
    public static final String METHODS = "methods";
    public static final String CONSTANTS = "constants";
    /** The file it is in, or empty for one no file has yet. */
    public static final String FILE = "file";
    /** What a type was called in its file, for one called otherwise since. */
    public static final String NAME_WAS = "name_was";
    /** What a source file ends with. */
    public static final String SOURCE = ".sgs";
    /* After the name of a list of members: how each stands in the source, and those taken off since. */
    private static final String WAS = "_was";
    private static final String GONE = "_gone";
    private static final String INDENT = "    ";
    private static final Set<String> SETS = Set.of("list", "ilist", "ienumerable", "icollection", "hashset", "queue",
            "stack", "ireadonlylist", "dictionary", "idictionary");

    private ClassDrawing() {
    }

    /**
     * How two types are linked.
     *
     * @param kind what the first is to the second
     */
    public record Tie(int from, int to, Kind kind) {

        public enum Kind {
            /** It is one, with more to it. */
            EXTENDS,
            /** It does what the interface says. */
            DOES,
            /** It holds one. */
            HAS,
            /** It holds any number of them. */
            HAS_MANY
        }
    }

    // reading

    /**
     * Draws the types of a project's sources, those drawn already kept where they stand, those no source has any more
     * taken off; what was drawn by hand and written in no file yet stays.
     *
     * @param files each source by its path
     */
    public static void read(final Drawing drawing, final Map<String, String> files) {
        final Set<Integer> found = new HashSet<>();
        files.forEach((path, text) -> SourceOutline.of(text).types().forEach(type -> {
            final Shape drawn = drawing.of(TYPE).stream().filter(one -> one.says(FILE).equals(path)
                    && (one.says(NAME_WAS).equals(type.name()) || one.says(NAME).equals(type.name()))).findFirst()
                    .or(() -> drawing.of(TYPE).stream().filter(one -> one.says(FILE).isEmpty()
                            && one.says(NAME).equals(type.name())).findFirst())
                    .orElseGet(() -> drawing.add(TYPE, 0, 0));
            found.add(drawn.id());
            take(drawn, type, path);
        }));
        drawing.of(TYPE).stream().filter(one -> !one.says(FILE).isEmpty() && !found.contains(one.id()))
                .forEach(drawing::remove);
    }

    private static void take(final Shape shape, final Type type, final String path) {
        shape.say(NAME, type.name()).say(NAME_WAS, type.name()).say(KIND, type.kind()).say(FILE, path)
                .say(MODIFIERS, String.join(" ", type.modifiers())).list(BASES, type.bases());
        for (final Map.Entry<String, Group> list : Map.of(FIELDS, Group.FIELD, METHODS, Group.METHOD, CONSTANTS,
                Group.CONSTANT).entrySet()) {
            final List<String> heads = type.members().stream().filter(one -> one.group() == list.getValue())
                    .map(Member::head).toList();
            shape.list(list.getKey(), heads).list(list.getKey() + WAS, heads).list(list.getKey() + GONE, List.of());
        }
    }

    // changing

    /** Adds a member to one of a type's lists. */
    public static void add(final Shape shape, final String list, final String head) {
        final List<String> heads = new ArrayList<>(shape.list(list));
        final List<String> was = known(shape, list);
        heads.add(head);
        was.add("");
        shape.list(list, heads).list(list + WAS, was);
    }

    /** Changes the head of a member: what its body holds stays with it. */
    public static void change(final Shape shape, final String list, final int place, final String head) {
        final List<String> heads = new ArrayList<>(shape.list(list));
        if (place >= 0 && place < heads.size()) {
            heads.set(place, head);
            shape.list(list, heads);
        }
    }

    /** Takes a member off. */
    public static void remove(final Shape shape, final String list, final int place) {
        final List<String> heads = new ArrayList<>(shape.list(list));
        final List<String> was = known(shape, list);
        if (place < 0 || place >= heads.size()) {
            return;
        }
        heads.remove(place);
        final String before = was.remove(place);
        if (!before.isEmpty()) {
            final List<String> gone = new ArrayList<>(shape.list(list + GONE));
            gone.add(before);
            shape.list(list + GONE, gone);
        }
        shape.list(list, heads).list(list + WAS, was);
    }

    /* How each member of a list stands in the source, as many as the list has. */
    private static List<String> known(final Shape shape, final String list) {
        final List<String> out = new ArrayList<>(shape.list(list + WAS));
        while (out.size() < shape.list(list).size()) {
            out.add("");
        }
        return out;
    }

    // what is drawn of it

    /** The mark a member is drawn with, by who may use it. */
    public static char sign(final Shape type, final String head) {
        final List<String> words = List.of(head.split(" "));
        if (words.contains("public") || type.says(KIND).equals("interface")) {
            return '+';
        }
        return words.contains("protected") ? '#' : words.contains("internal") ? '~' : '-';
    }

    /** A member without the words before it that its mark or its type tells. */
    public static String bare(final String head) {
        String out = head;
        for (int space = out.indexOf(' '); space > 0 && SourceOutline.MODIFIERS.contains(out.substring(0, space));
                space = out.indexOf(' ')) {
            out = out.substring(space + 1);
        }
        return out;
    }

    public static boolean has(final Shape type, final String modifier) {
        return List.of(type.says(MODIFIERS).split(" ")).contains(modifier);
    }

    /** Every link between the types drawn: what each stands on, and which others its fields hold. */
    public static List<Tie> ties(final Drawing drawing) {
        final Map<String, Shape> byName = new LinkedHashMap<>();
        drawing.of(TYPE).forEach(one -> byName.putIfAbsent(plain(one.says(NAME)), one));
        final List<Tie> out = new ArrayList<>();
        for (final Shape type : drawing.of(TYPE)) {
            for (final String base : type.list(BASES)) {
                final Shape on = byName.get(plain(base));
                if (on != null && on != type) {
                    out.add(new Tie(type.id(), on.id(), on.says(KIND).equals("interface")
                            && !type.says(KIND).equals("interface") ? Tie.Kind.DOES : Tie.Kind.EXTENDS));
                }
            }
            final Set<Integer> held = new HashSet<>();
            for (final String field : type.list(FIELDS)) {
                final String of = bare(field);
                final String kind = of.contains(" ") ? of.substring(0, of.lastIndexOf(' ')) : of;
                final boolean many = kind.endsWith("]")
                        || kind.contains("<") && SETS.contains(plain(kind).toLowerCase(Locale.ROOT));
                for (final String word : kind.split("[^A-Za-z0-9_]+")) {
                    final Shape other = byName.get(word);
                    if (other != null && other != type && held.add(other.id())) {
                        out.add(new Tie(type.id(), other.id(), many ? Tie.Kind.HAS_MANY : Tie.Kind.HAS));
                    }
                }
            }
        }
        return out;
    }

    private static String plain(final String type) {
        final int open = type.indexOf('<');
        final String bare = (open < 0 ? type : type.substring(0, open)).strip();
        return bare.substring(bare.lastIndexOf('.') + 1);
    }

    /** Has one type be another, do what it says, or hold one or many of it. */
    public static void tie(final Shape from, final Shape to, final Tie.Kind kind) {
        final String name = to.says(NAME);
        if (kind == Tie.Kind.EXTENDS || kind == Tie.Kind.DOES) {
            final List<String> bases = new ArrayList<>(from.list(BASES));
            if (bases.stream().noneMatch(one -> plain(one).equals(name))) {
                // What a class extends comes before the interfaces it does.
                bases.add(to.says(KIND).equals("interface") ? bases.size() : 0, name);
                from.list(BASES, bases);
            }
            return;
        }
        final String field = name.isEmpty() ? "other" : Character.toLowerCase(name.charAt(0)) + name.substring(1);
        add(from, FIELDS, kind == Tie.Kind.HAS ? "private " + name + " " + field
                : "private List<" + name + "> " + field + "s = new List<" + name + ">()");
    }

    // writing

    /**
     * The sources as the drawing has them, those it leaves as they are left out.
     *
     * @param files     each source of the project by its path
     * @param folder    where a type of no file yet gets one
     * @param namespace the namespace that one is in
     */
    public static Map<String, String> write(final Drawing drawing, final Map<String, String> files,
                                            final String folder, final String namespace) {
        final Map<String, String> out = new LinkedHashMap<>();
        for (final Shape type : drawing.of(TYPE)) {
            final String path = type.says(FILE).isEmpty() ? folder + type.says(NAME) + SOURCE : type.says(FILE);
            final String before = out.getOrDefault(path, files.getOrDefault(path, ""));
            final String after = written(type, before, namespace);
            if (!after.equals(before)) {
                out.put(path, after);
            }
        }
        return out;
    }

    /** A source with that one type as the drawing has it; written whole where the source has no such type. */
    public static String written(final Shape type, final String source, final String namespace) {
        final Type there = find(type, source);
        if (there == null) {
            return source.isBlank() ? "using System;\n"
                    + (needsLists(type) ? "using System.Collections.Generic;\n" : "") + "\nnamespace "
                    + (namespace.isEmpty() ? "App" : namespace) + ";\n\n" + whole(type)
                    : source.stripTrailing() + "\n\n" + whole(type);
        }
        if (there.open() < 0) {
            return source.substring(0, there.from()) + head(type, there.makes(), there.where())
                    + source.substring(there.close());
        }
        final StringBuilder out = new StringBuilder(source);
        final List<Change> changes = new ArrayList<>();
        for (final String list : lists(type)) {
            changes.addAll(changes(type, list, there, source));
        }
        if (changed(type, there)) {
            changes.add(new Change(there.from(), there.open(), head(type, there.makes(), there.where()) + " "));
        }
        changes.sort((one, other) -> other.from() == one.from() ? other.to() - one.to() : other.from() - one.from());
        changes.forEach(change -> out.replace(change.from(), change.to(), change.words()));
        return out.toString();
    }

    /** The lines of a source between the braces of its methods, counted from 0: what the drawing never changes. */
    public static Set<Integer> written(final String source) {
        final Set<Integer> out = new HashSet<>();
        for (final Type type : SourceOutline.of(source).types()) {
            for (final Member member : type.members()) {
                if (member.body() >= 0 && member.group() == Group.METHOD) {
                    final int last = lineOf(source, member.end());
                    for (int line = lineOf(source, member.body()) + 1; line < last; line++) {
                        out.add(line);
                    }
                }
            }
        }
        return out;
    }

    private record Change(int from, int to, String words) {
    }

    private static Collection<Change> changes(final Shape type, final String list, final Type there,
                                              final String source) {
        final List<Change> out = new ArrayList<>();
        final Group group = list.equals(FIELDS) ? Group.FIELD : list.equals(METHODS) ? Group.METHOD : Group.CONSTANT;
        final List<Member> members = there.members().stream().filter(one -> one.group() == group).toList();
        final List<String> heads = type.list(list);
        final List<String> was = known(type, list);
        final List<String> fresh = new ArrayList<>();
        for (int i = 0; i < heads.size(); i++) {
            final String stood = was.get(i);
            final Member member = members.stream().filter(one -> !stood.isEmpty() && one.head().equals(stood))
                    .findFirst().orElse(null);
            final String now = heads.get(i);
            if (member == null) {
                // One written in the file meanwhile, just as it was drawn, is that one.
                if (members.stream().noneMatch(one -> one.head().equals(now))) {
                    fresh.add(now);
                }
            } else if (!member.head().equals(now)) {
                final boolean opens = group == Group.METHOD && member.body() < 0 && !bodiless(type, now);
                out.add(new Change(member.from(), opens ? member.end() : member.headEnd(),
                        opens ? now + body(now) : now));
            }
        }
        for (final String gone : type.list(list + GONE)) {
            members.stream().filter(one -> one.head().equals(gone)).findFirst().ifPresent(one ->
                    out.add(without(source, one, there)));
        }
        if (!fresh.isEmpty()) {
            out.add(group == Group.CONSTANT ? moreConstants(source, there, members, fresh)
                    : moreMembers(type, source, there, group, fresh));
        }
        return out;
    }

    /* A member off the source: its whole lines, and for one of an enum the comma it had. */
    private static Change without(final String source, final Member member, final Type there) {
        int from = member.from();
        while (from > 0 && (source.charAt(from - 1) == ' ' || source.charAt(from - 1) == '\t')) {
            from--;
        }
        int to = member.end();
        while (to < there.close() && ", \t\r".indexOf(source.charAt(to)) >= 0) {
            to++;
        }
        return new Change(from, to < there.close() && source.charAt(to) == '\n' ? to + 1 : to, "");
    }

    private static Change moreConstants(final String source, final Type there, final List<Member> members,
                                        final List<String> fresh) {
        if (members.isEmpty()) {
            return new Change(there.open() + 1, there.close(), "\n" + INDENT + String.join(",\n" + INDENT, fresh)
                    + "\n");
        }
        final int end = members.getLast().end();
        return new Change(end, end, ",\n" + INDENT + String.join(",\n" + INDENT, fresh));
    }

    /* New fields after the last field, or first in the type; new methods at its end. */
    private static Change moreMembers(final Shape type, final String source, final Type there, final Group group,
                                      final List<String> fresh) {
        final String words = fresh.stream().map(head -> INDENT + member(type, head, group) + "\n")
                .collect(Collectors.joining(group == Group.METHOD ? "\n" : ""));
        if (group == Group.FIELD) {
            final int last = there.members().stream().filter(one -> one.group() == Group.FIELD)
                    .mapToInt(Member::end).max().orElse(there.open() + 1);
            final int line = source.indexOf('\n', last);
            // At the end of the line, so words beside the last field stay beside it.
            final int after = line >= 0 && line < there.close() ? line : last;
            return new Change(after, after, "\n" + words.stripTrailing());
        }
        int at = there.close();
        while (at > there.open() + 1 && Character.isWhitespace(source.charAt(at - 1))) {
            at--;
        }
        return new Change(at, there.close(), (at == there.open() + 1 ? "\n" : "\n\n") + words);
    }

    /* A type no file has yet, whole. */
    private static String whole(final Shape type) {
        final StringBuilder out = new StringBuilder(head(type, "", "")).append(" {\n");
        if (type.says(KIND).equals("enum")) {
            return out.append(INDENT).append(String.join(",\n" + INDENT, type.list(CONSTANTS))).append("\n}\n")
                    .toString();
        }
        type.list(FIELDS).forEach(one -> out.append(INDENT).append(member(type, one, Group.FIELD)).append('\n'));
        for (int i = 0; i < type.list(METHODS).size(); i++) {
            out.append(i > 0 || !type.list(FIELDS).isEmpty() ? "\n" : "").append(INDENT)
                    .append(member(type, type.list(METHODS).get(i), Group.METHOD)).append('\n');
        }
        return out.append("}\n").toString();
    }

    private static String member(final Shape type, final String head, final Group group) {
        return head + (group == Group.FIELD || bodiless(type, head) ? ";" : body(head));
    }

    /* A method no braces come after: an interface's, or one that is left for others to do. */
    private static boolean bodiless(final Shape type, final String head) {
        return type.says(KIND).equals("interface") || List.of(head.split(" ")).contains("abstract");
    }

    /* A body that does nothing yet and gives nothing back, so the program builds. */
    private static String body(final String head) {
        final String bare = bare(head);
        final int space = bare.indexOf(' ');
        final int open = bare.indexOf('(');
        final String gives = space < 0 || space > open ? "void" : bare.substring(0, space);
        final String nothing = switch (gives) {
            case "void", "Task" -> "";
            case "bool" -> "false";
            case "string" -> "\"\"";
            case "int", "long", "short", "byte", "float", "double", "decimal", "uint", "ulong" -> "0";
            default -> "null";
        };
        return nothing.isEmpty() ? " {\n" + INDENT + "}"
                : " {\n" + INDENT + INDENT + "return " + nothing + ";\n" + INDENT + "}";
    }

    /* A type's own line, as a source has it. */
    private static String head(final Shape type, final String makes, final String where) {
        final String modifiers = type.says(MODIFIERS);
        return (modifiers.isEmpty() ? "" : modifiers + " ") + type.says(KIND) + " " + type.says(NAME) + makes
                + (type.list(BASES).isEmpty() ? "" : " : " + String.join(", ", type.list(BASES)))
                + (where.isEmpty() ? "" : " " + where);
    }

    private static boolean changed(final Shape type, final Type there) {
        return !there.name().equals(type.says(NAME)) || !there.bases().equals(type.list(BASES))
                || !String.join(" ", there.modifiers()).equals(type.says(MODIFIERS));
    }

    private static List<String> lists(final Shape type) {
        return type.says(KIND).equals("enum") ? List.of(CONSTANTS) : List.of(FIELDS, METHODS);
    }

    private static boolean needsLists(final Shape type) {
        return type.list(FIELDS).stream().anyMatch(one -> one.contains("<"));
    }

    @Nullable
    private static Type find(final Shape type, final String source) {
        final List<Type> there = SourceOutline.of(source).types();
        return there.stream().filter(one -> one.name().equals(type.says(NAME_WAS))).findFirst()
                .or(() -> there.stream().filter(one -> one.name().equals(type.says(NAME))).findFirst()).orElse(null);
    }

    private static int lineOf(final String text, final int offset) {
        int line = 0;
        for (int i = 0; i < offset && i < text.length(); i++) {
            line += text.charAt(i) == '\n' ? 1 : 0;
        }
        return line;
    }
}
