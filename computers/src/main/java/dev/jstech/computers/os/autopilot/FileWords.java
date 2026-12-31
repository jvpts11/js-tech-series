/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.autopilot;

import dev.jstech.computers.os.fs.ColourPicture;
import dev.jstech.core.text.CountText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.text.TextLists;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * What Frames 12's Autopilot says of a file from what is in it: a picture by its size and its colours, a table by its
 * columns, a query by the tables it names, a page by its title, a program by what it declares, any other text by how it
 * begins. It says only what it read, and of what it cannot read, that it cannot.
 *
 * <p>Pure: no game types.
 */
@TextHolder
public final class FileWords {

    /* How much of a name, and how many of them, a sentence quotes. */
    private static final int QUOTED = 44;
    private static final int NAMED = 3;
    /* A colour is named second when it covers at least this share of what the first does. */
    private static final double SECOND = 0.45;
    private static final Set<String> CODE = Set.of("sgs", "sg", "cs", "cmd", "sh", "bat", "ps1", "blz");
    private static final Set<String> PAGES = Set.of("html", "htm", "blz");
    private static final Set<String> SETTINGS = Set.of("cfg", "ini", "inf", "conf", "toml");
    private static final Pattern DECLARED = Pattern.compile(
            "\\b(?:class|struct|interface|enum|record)\\s+([A-Za-z_][A-Za-z0-9_]*)");
    private static final Pattern MADE = Pattern.compile(
            "\\b(?:void|int|long|double|bool|string|fn|function|Task)\\s+([A-Za-z_][A-Za-z0-9_]*)\\s*\\(");
    private static final Pattern TABLES = Pattern.compile(
            "\\b(?:from|into|update|table|join)\\s+([A-Za-z_][A-Za-z0-9_]*)", Pattern.CASE_INSENSITIVE);
    private static final Pattern TITLE = Pattern.compile("<(title|h1|h2)[^>]*>([^<]+)<", Pattern.CASE_INSENSITIVE);
    private static final Pattern LETTER = Pattern.compile("[\\p{L}\\p{N}]");

    /** What it says of a file none of whose content it understands, and of one too long to be read. */
    public static final TextKey CANNOT_READ = TextKey.of("jsc.autopilot.file.cannot_read",
            "I can't read this kind of file.");
    public static final TextKey TOO_LARGE = TextKey.of("jsc.autopilot.file.too_large",
            "This file is too long for me to read.");
    private static final TextKey EMPTY = TextKey.of("jsc.autopilot.file.empty", "An empty file.");
    private static final TextKey PICTURE= TextKey.of("jsc.autopilot.file.picture", "A picture, %s by %s, mostly %s.");
    private static final TextKey PICTURE_TWO = TextKey.of("jsc.autopilot.file.picture_two",
            "A picture, %s by %s, mostly %s and %s.");
    private static final CountText TABLE = new CountText(
            TextKey.of("jsc.autopilot.file.table.one", "A table of one row, with %s."),
            TextKey.of("jsc.autopilot.file.table", "A table of %s rows, with %s."));
    private static final CountText QUERY = new CountText(
            TextKey.of("jsc.autopilot.file.query.one", "An IQL script with one statement, on %s."),
            TextKey.of("jsc.autopilot.file.query", "An IQL script with %s statements, on %s."));
    private static final CountText QUERY_ON_NONE = new CountText(
            TextKey.of("jsc.autopilot.file.query_on_none.one", "An IQL script with one statement."),
            TextKey.of("jsc.autopilot.file.query_on_none", "An IQL script with %s statements."));
    private static final TextKey PAGE = TextKey.of("jsc.autopilot.file.page", "A web page: \"%s\".");
    private static final CountText SHEET = new CountText(
            TextKey.of("jsc.autopilot.file.sheet.one", "A style sheet with one rule."),
            TextKey.of("jsc.autopilot.file.sheet", "A style sheet with %s rules."));
    private static final CountText OPTIONS = new CountText(
            TextKey.of("jsc.autopilot.file.settings.one", "Settings, one of them."),
            TextKey.of("jsc.autopilot.file.settings", "Settings, %s of them."));
    private static final TextKey PROGRAM = TextKey.of("jsc.autopilot.file.program",
            "A program of %s lines. In it: %s.");
    private static final CountText PROGRAM_PLAIN = new CountText(
            TextKey.of("jsc.autopilot.file.program_plain.one", "A program of one line."),
            TextKey.of("jsc.autopilot.file.program_plain", "A program of %s lines."));
    private static final CountText WORDS = new CountText(
            TextKey.of("jsc.autopilot.file.text.one", "One line of text: \"%s\"."),
            TextKey.of("jsc.autopilot.file.text", "Text in %s lines. It begins: \"%s\"."));
    private static final CountText FOLDER = new CountText(
            TextKey.of("jsc.autopilot.file.folder.one", "A folder with one thing in it."),
            TextKey.of("jsc.autopilot.file.folder", "A folder with %s things in it."));
    private static final TextKey FOLDER_MOSTLY = TextKey.of("jsc.autopilot.file.folder_mostly",
            "A folder with %s things in it, most of them .%s files.");
    private static final TextKey FOLDER_EMPTY = TextKey.of("jsc.autopilot.file.folder_empty", "An empty folder.");

    private FileWords() {
    }

    /** What it says of a file called {@code name} with {@code content} in it. */
    public static Text of(final String name, final String content) {
        if (ColourPicture.is(content)) {
            final ColourPicture picture = ColourPicture.decode(content);
            return picture == null ? CANNOT_READ.text() : picture(picture);
        }
        if (content.isBlank()) {
            return EMPTY.text();
        }
        if (!readable(content)) {
            return CANNOT_READ.text();
        }
        final String kind = extension(name);
        final List<String> lines = content.lines().filter(line -> !line.isBlank()).toList();
        final Matcher title = TITLE.matcher(content);
        if (PAGES.contains(kind) && title.find()) {
            return PAGE.with(quoted(title.group(2)));
        }
        if (kind.equals("csv")) {
            return TABLE.of(lines.size() - 1L, lines.size() == 2 ? new Object[] {columns(lines.getFirst())}
                    : new Object[] {lines.size() - 1, columns(lines.getFirst())});
        }
        if (kind.equals("iql")) {
            return query(content);
        }
        if (kind.equals("css")) {
            return SHEET.of(content.chars().filter(letter -> letter == '{').count());
        }
        if (SETTINGS.contains(kind)) {
            return OPTIONS.of(lines.stream().filter(line -> line.indexOf('=') > 0 || line.indexOf(':') > 0).count());
        }
        if (CODE.contains(kind)) {
            return program(content, lines.size());
        }
        final String first = quoted(lines.stream().filter(line -> LETTER.matcher(line).find()).findFirst()
                .orElse(lines.getFirst()));
        return lines.size() == 1 ? WORDS.one().with(first) : WORDS.many().with(lines.size(), first);
    }

    /** What it says of a folder with things of those names in it. */
    public static Text folder(final Collection<String> names) {
        if (names.isEmpty()) {
            return FOLDER_EMPTY.text();
        }
        final Map<String, Integer> kinds = new TreeMap<>();
        for (final String name : names) {
            final String kind = extension(name);
            if (!kind.isEmpty()) {
                kinds.merge(kind, 1, Integer::sum);
            }
        }
        for (final Map.Entry<String, Integer> kind : kinds.entrySet()) {
            if (names.size() > 2 && kind.getValue() * 2 > names.size()) {
                return FOLDER_MOSTLY.with(names.size(), kind.getKey());
            }
        }
        return FOLDER.of(names.size());
    }

    private static Text picture(final ColourPicture picture) {
        final Map<NamedHue, Integer> seen = new EnumMap<>(NamedHue.class);
        for (final int argb : picture.argb()) {
            if (argb >>> 24 != 0) {
                seen.merge(NamedHue.of(argb), 1, Integer::sum);
            }
        }
        final List<Map.Entry<NamedHue, Integer>> most = new ArrayList<>(seen.entrySet());
        most.sort(Map.Entry.<NamedHue, Integer>comparingByValue().reversed());
        if (most.isEmpty()) {
            return EMPTY.text();
        }
        final boolean two = most.size() > 1 && most.get(1).getValue() >= most.getFirst().getValue() * SECOND;
        final Text first = most.getFirst().getKey().said().text();
        return two ? PICTURE_TWO.with(picture.width(), picture.height(), first, most.get(1).getKey().said().text())
                : PICTURE.with(picture.width(), picture.height(), first);
    }

    private static Text query(final String content) {
        final String plain = content.replaceAll("--[^\\n]*", "");
        long statements = 0;
        for (final String statement : plain.split(";")) {
            statements += statement.isBlank() ? 0 : 1;
        }
        final Set<String> tables = found(TABLES, plain);
        if (tables.isEmpty()) {
            return QUERY_ON_NONE.of(statements);
        }
        final Text named = Text.literal(String.join(", ", tables));
        return statements == 1L ? QUERY.one().with(named) : QUERY.many().with(statements, named);
    }

    private static Text program(final String content, final int lines) {
        final Set<String> named = found(DECLARED, content);
        for (final String made : found(MADE, content)) {
            if (named.size() < NAMED) {
                named.add(made);
            }
        }
        return named.isEmpty() || lines == 1 ? PROGRAM_PLAIN.of(lines)
                : PROGRAM.with(lines, Text.literal(String.join(", ", named)));
    }

    /* The names a pattern finds, the first few, each once. */
    private static Set<String> found(final Pattern pattern, final String content) {
        final Set<String> out = new LinkedHashSet<>();
        final Matcher matcher = pattern.matcher(content);
        while (out.size() < NAMED && matcher.find()) {
            out.add(matcher.group(1));
        }
        return out;
    }

    private static Text columns(final String head) {
        final List<Text> out = new ArrayList<>();
        for (final String column : head.split("[,;\\t]")) {
            if (!column.isBlank() && out.size() < NAMED) {
                out.add(Text.literal(quoted(column)));
            }
        }
        return TextLists.join(", ", out);
    }

    private static String quoted(final String words) {
        final String plain = words.strip().replaceAll("\\s+", " ").replace("\"", "'");
        return plain.length() <= QUOTED ? plain : plain.substring(0, QUOTED).strip() + "..";
    }

    private static String extension(final String name) {
        final int dot = name.lastIndexOf('.');
        return dot <= 0 ? "" : name.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    /* Whether it is words, rather than the bytes of something only its own program reads. */
    private static boolean readable(final String content) {
        final int looked = Math.min(content.length(), 512);
        int odd = 0;
        int longest = 0;
        int run = 0;
        for (int i = 0; i < looked; i++) {
            final char letter = content.charAt(i);
            odd += letter < ' ' && letter != '\n' && letter != '\r' && letter != '\t' || letter == '\uFFFD' ? 1 : 0;
            run = Character.isWhitespace(letter) ? 0 : run + 1;
            longest = Math.max(longest, run);
        }
        // A run of hundreds of letters with no space is packed data, whatever its letters are.
        return odd * 20 < looked && longest < 200;
    }
}
