/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.press;

import dev.jstech.computers.os.fs.BookFile;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A QuartzPress publication as its .qxd file holds it (computers/docs/design/programs.md): the masthead and the line
 * under it, the style of each kind of text box, and the pages, each laid out from master A (a picture over a headline
 * and two columns) or master B (a headline over the text alone). Printed on a Large Scale Printer it becomes a book,
 * a page of the publication on each page of the book, the masthead its title.
 *
 * <p>Pure: no Minecraft in it, so a test reads and writes it as the program does.
 *
 * @param masthead the publication's name, across the top of the first page
 * @param subtitle the line under it
 * @param styles   each text box's weight, by its id: {@code b}, {@code i} and {@code u} in any order
 * @param pages    the pages, at least one
 */
public record PressDocument(String masthead, String subtitle, Map<String, String> styles, List<Page> pages) {

    /** The most pages a publication holds, as many as a printed book does. */
    public static final int MOST_PAGES = BookFile.MOST_PAGES;
    /** The most characters of a text box. */
    public static final int MOST_TEXT = 900;
    /** The pictures a picture box can hold, by number; 0 is an empty box. */
    public static final int PICTURES = 4;
    /** The ids of the text boxes, as {@link #styles()} keys them. */
    public static final String MASTHEAD = "masthead";
    public static final String SUBTITLE = "subtitle";
    public static final String HEADLINE = "headline";
    public static final String BODY = "body";

    /* The first line of a .qxd, and the marks between its fields and in place of a line break. */
    private static final String HEADER = "QXD1";
    private static final char FIELD = '\u001F';
    private static final char BREAK = '\u001E';

    public PressDocument {
        styles = Map.copyOf(styles);
        pages = pages.isEmpty() ? List.of(Page.blank(Master.A)) : List.copyOf(pages.subList(0,
                Math.min(MOST_PAGES, pages.size())));
    }

    /** A new publication: its masthead, the line under it and one page from master A. */
    public static PressDocument blank() {
        return new PressDocument("OVERWORLD", "QUARTERLY  No. 1", Map.of(MASTHEAD, "b", HEADLINE, "b"),
                List.of(Page.blank(Master.A)));
    }

    /** The publication a .qxd holds; a text that is not one is a publication of one page holding the text. */
    public static PressDocument read(final String content) {
        final String[] lines = content.split("\n", -1);
        if (lines.length < 3 || !HEADER.equals(lines[0])) {
            final PressDocument blank = blank();
            return blank.withPage(0, blank.pages().getFirst().withBody(clip(content)));
        }
        final String[] head = lines[1].split(String.valueOf(FIELD), -1);
        final Map<String, String> styles = new LinkedHashMap<>();
        for (final String pair : lines[2].split(";")) {
            final int eq = pair.indexOf('=');
            if (eq > 0) {
                styles.put(pair.substring(0, eq), pair.substring(eq + 1));
            }
        }
        final List<Page> pages = new ArrayList<>();
        for (int i = 3; i < lines.length; i++) {
            if (!lines[i].isEmpty()) {
                pages.add(Page.parse(lines[i]));
            }
        }
        // The masthead and subtitle come back as written: what write flattened is unflattened, and kept to size.
        return new PressDocument(clip(unflat(head[0])), head.length > 1 ? clip(unflat(head[1])) : "", styles, pages);
    }

    /** The .qxd text. */
    public String write() {
        final StringBuilder out = new StringBuilder(HEADER).append('\n')
                .append(flat(masthead)).append(FIELD).append(flat(subtitle)).append('\n');
        final List<String> pairs = new ArrayList<>();
        styles.forEach((id, flags) -> pairs.add(id + "=" + flags));
        out.append(String.join(";", pairs.stream().sorted().toList()));
        for (final Page page : pages) {
            out.append('\n').append(page.serialised());
        }
        return out.toString();
    }

    /** Whether the text box {@code id} is drawn with the weight {@code flag} ({@code b}, {@code i} or {@code u}). */
    public boolean styled(final String id, final char flag) {
        return styles.getOrDefault(id, "").indexOf(flag) >= 0;
    }

    /** The same with the weight {@code flag} of the text box {@code id} turned over. */
    public PressDocument toggled(final String id, final char flag) {
        final Map<String, String> next = new LinkedHashMap<>(styles);
        final String flags = next.getOrDefault(id, "");
        next.put(id, flags.indexOf(flag) >= 0 ? flags.replace(String.valueOf(flag), "") : flags + flag);
        return new PressDocument(masthead, subtitle, next, pages);
    }

    public PressDocument withMasthead(final String value) {
        return new PressDocument(clip(value), subtitle, styles, pages);
    }

    public PressDocument withSubtitle(final String value) {
        return new PressDocument(masthead, clip(value), styles, pages);
    }

    /** The same with page {@code index} (from 0) laid out as {@code page}. */
    public PressDocument withPage(final int index, final Page page) {
        final List<Page> next = new ArrayList<>(pages);
        next.set(index, page);
        return new PressDocument(masthead, subtitle, styles, next);
    }

    /** The same with a new page from {@code master} after page {@code index}; as it was when it holds the most. */
    public PressDocument withPageAfter(final int index, final Master master) {
        if (pages.size() >= MOST_PAGES) {
            return this;
        }
        final List<Page> next = new ArrayList<>(pages);
        next.add(Math.min(next.size(), index + 1), Page.blank(master));
        return new PressDocument(masthead, subtitle, styles, next);
    }

    /** The same without page {@code index}; a publication keeps its last page. */
    public PressDocument withoutPage(final int index) {
        if (pages.size() <= 1) {
            return this;
        }
        final List<Page> next = new ArrayList<>(pages);
        next.remove(index);
        return new PressDocument(masthead, subtitle, styles, next);
    }

    /**
     * The book a Large Scale Printer prints of it, signed by {@code author}: the masthead its title, the first page
     * opening with the masthead and the line under it, each page its headline over its text.
     */
    public BookFile toBook(final String author) {
        final List<String> bookPages = new ArrayList<>();
        for (int i = 0; i < pages.size(); i++) {
            final Page page = pages.get(i);
            final StringBuilder text = new StringBuilder();
            if (i == 0) {
                text.append(masthead).append('\n').append(subtitle).append("\n\n");
            }
            if (!page.headline().isEmpty()) {
                text.append(page.headline()).append("\n\n");
            }
            text.append(page.body());
            bookPages.add(text.length() > BookFile.MOST_PAGE_CHARS ? text.substring(0, BookFile.MOST_PAGE_CHARS)
                    : text.toString());
        }
        final String title = masthead.isBlank() ? "Untitled" : masthead.strip();
        return new BookFile(title.length() > BookFile.MOST_TITLE ? title.substring(0, BookFile.MOST_TITLE) : title,
                author.length() > BookFile.MOST_AUTHOR ? author.substring(0, BookFile.MOST_AUTHOR) : author,
                bookPages);
    }

    /** The words of every page one after another, as a printer of pages prints them. */
    public String plainText() {
        final StringBuilder out = new StringBuilder(masthead).append('\n').append(subtitle);
        for (final Page page : pages) {
            out.append("\n\n").append(page.headline()).append("\n\n").append(page.body());
        }
        return out.toString();
    }

    private static String clip(final String text) {
        return text.length() > MOST_TEXT ? text.substring(0, MOST_TEXT) : text;
    }

    private static String flat(final String text) {
        return text.replace(FIELD, ' ').replace('\n', BREAK);
    }

    private static String unflat(final String text) {
        return text.replace(BREAK, '\n');
    }

    /** The master pages: A, a picture over a headline and two columns; B, a headline over the text alone. */
    public enum Master {
        A("A"), B("B");

        /** The letter a .qxd and the Layout palette name it by. */
        private final String letter;

        Master(final String letter) {
            this.letter = letter;
        }

        public String letter() {
            return letter;
        }

        static Master of(final String letter) {
            return B.letter.equals(letter) ? B : A;
        }
    }

    /**
     * One page: its master, its headline, its text and the picture in its picture box.
     *
     * @param master   the master page it is laid out from
     * @param headline the headline
     * @param body     the text, in two columns on master A
     * @param picture  the picture's number, 0 for an empty box; master B has no picture box
     */
    public record Page(Master master, String headline, String body, int picture) {

        public Page {
            headline = clip(headline);
            body = clip(body);
            picture = Math.floorMod(picture, PICTURES);
        }

        static Page blank(final Master master) {
            return new Page(master, "", "", master == Master.A ? 1 : 0);
        }

        public Page withHeadline(final String value) {
            return new Page(master, value, body, picture);
        }

        public Page withBody(final String value) {
            return new Page(master, headline, value, picture);
        }

        public Page withMaster(final Master value) {
            return new Page(value, headline, body, picture);
        }

        /** The same with the next picture in its box. */
        public Page withNextPicture() {
            return new Page(master, headline, body, picture + 1);
        }

        static Page parse(final String line) {
            final String[] parts = line.split(String.valueOf(FIELD), -1);
            final Master master = Master.of(parts.length > 0 ? parts[0] : "");
            int picture = 0;
            try {
                picture = parts.length > 3 ? Integer.parseInt(parts[3]) : 0;
            } catch (final NumberFormatException e) {
                picture = 0;
            }
            return new Page(master, parts.length > 1 ? unflat(parts[1]) : "", parts.length > 2 ? unflat(parts[2]) : "",
                    picture);
        }

        String serialised() {
            return master.letter() + FIELD + flat(headline) + FIELD + flat(body) + FIELD + picture;
        }
    }
}
