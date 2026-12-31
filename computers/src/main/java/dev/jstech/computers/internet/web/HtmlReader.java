/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet.web;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads the simple HTML the servers' programs write into a {@link WebPage} (computers/docs/design/internet.md):
 * headings, paragraphs, links, pictures, lists, tables, rules, text kept as written, and forms with their fields. As
 * every browser does, it forgives what it does not know: an unknown tag is passed over and its text kept, a tag left
 * open is closed where the next block starts, and a script or a style is never shown.
 *
 * <p>Pure: one read per instance, nothing of the game.
 */
public final class HtmlReader implements HtmlTokens.ISink {

    private final List<WebBlock> blocks = new ArrayList<>();
    private final List<WebPage.Form> forms = new ArrayList<>();
    private final List<WebInline> inlines = new ArrayList<>();
    private final StringBuilder text = new StringBuilder();
    private final StringBuilder title = new StringBuilder();
    private final ArrayDeque<String> links = new ArrayDeque<>();
    private final ArrayDeque<int[]> lists = new ArrayDeque<>();
    private int bold;
    private int italic;
    private int code;
    private boolean spaced = true;
    private Mode mode = Mode.PARAGRAPH;
    private int level;
    private int itemNumber;
    private int form = -1;
    private boolean inTitle;
    private StringBuilder pre;
    private List<WebBlock.Table.Row> rows;
    private List<List<WebInline>> cells;
    private boolean headerRow;
    /* Whether the row being read goes on after a table that stood in the middle of it, its first cells kept empty. */
    private boolean continued;
    /* The tables the one being read stands inside, the nearest first. */
    private final ArrayDeque<Outer> outer = new ArrayDeque<>();
    private Capture capture;

    /** The most of a page read; the rest is cut, as a slow line would cut it. */
    public static final int MOST_CHARS = 65_536;
    /** The most blocks a page keeps. */
    public static final int MOST_BLOCKS = 600;
    /** The most cells a row of a table keeps: more would be too narrow to read at any width. */
    public static final int MOST_COLUMNS = 64;
    private static final int TEXT_FIELD_SIZE = 20;
    /* The space that is never collapsed, kept as it is until its block is done and then drawn as any other. */
    private static final char HARD_SPACE = '\u00a0';

    private HtmlReader() {
    }

    /** The page that HTML writes, whatever it says of how it looks. */
    public static WebPage read(final String html) {
        final HtmlReader reader = new HtmlReader();
        final String source = html == null ? "" : html.length() > MOST_CHARS ? html.substring(0, MOST_CHARS) : html;
        HtmlTokens.walk(source, reader);
        reader.finish();
        return new WebPage(collapse(reader.title.toString()).strip(), reader.blocks, reader.forms, null);
    }

    /**
     * The page that HTML writes as a browser that knows {@code look} has it: with the look the page gives itself, or as
     * the browser draws any other when it gives itself none that the browser knows.
     *
     * @param sheets the text of the sheets the page asks for, one after another
     */
    public static WebPage read(final String html, final String sheets, final WebLook look) {
        final PageTree tree = PageTree.read(html);
        return tree.dressed(look) ? PageDresser.dress(tree, sheets, look) : read(html);
    }

    /** The addresses of the style sheets that HTML asks for, as it writes them. */
    public static List<String> sheets(final String html) {
        return PageTree.read(html).sheets();
    }

    /** Text with its character references written out: {@code &amp;}, {@code &lt;}, {@code &#38;} and the rest. */
    public static String decode(final String raw) {
        if (raw.indexOf('&') < 0) {
            return raw;
        }
        final StringBuilder out = new StringBuilder(raw.length());
        int i = 0;
        while (i < raw.length()) {
            final char c = raw.charAt(i);
            final int semi = c == '&' ? raw.indexOf(';', i) : -1;
            if (semi > i && semi - i <= 10) {
                final String named = reference(raw.substring(i + 1, semi));
                if (named != null) {
                    out.append(named);
                    i = semi + 1;
                    continue;
                }
            }
            out.append(c);
            i++;
        }
        return out.toString();
    }

    // reading

    /** A script or a style: never shown on a page without a look. */
    @Override
    public void raw(final HtmlTag tag, final String held) {
    }

    @Override
    public void text(final String chars) {
        if (inTitle) {
            title.append(chars);
        } else if (capture != null) {
            capture.text.append(chars);
        } else if (pre != null) {
            pre.append(chars);
        } else {
            flow(chars);
        }
    }

    /* Text as a browser flows it: any run of white space is one space, none at the start of a block. */
    private void flow(final String chars) {
        for (int i = 0; i < chars.length(); i++) {
            final char c = chars.charAt(i);
            if (Character.isWhitespace(c)) {
                if (!spaced) {
                    text.append(' ');
                    spaced = true;
                }
            } else {
                text.append(c);
                spaced = false;
            }
        }
    }

    @Override
    public void tag(final HtmlTag tag) {
        if (tag.closing()) {
            close(tag.name());
        } else {
            open(tag);
        }
    }

    private void open(final HtmlTag tag) {
        switch (tag.name()) {
            case "title" -> inTitle = true;
            case "h1", "h2", "h3", "h4", "h5", "h6" -> {
                closeBlock();
                mode = Mode.HEADING;
                level = tag.name().charAt(1) - '0';
            }
            case "p", "div", "section", "article", "header", "footer", "nav", "main", "aside", "center",
                 "blockquote", "address", "dl", "dt", "dd" -> closeBlock();
            case "br" -> lineBreak();
            case "hr" -> {
                closeBlock();
                add(new WebBlock.Rule());
            }
            case "ul", "ol" -> {
                closeBlock();
                // a numbered list counts from one; a list of bullets keeps zero
                lists.push(new int[] {"ol".equals(tag.name()) ? 1 : 0});
            }
            case "li" -> openItem();
            case "b", "strong" -> styled(() -> bold++);
            case "i", "em", "cite" -> styled(() -> italic++);
            case "code", "tt", "kbd", "samp" -> styled(() -> code++);
            case "a" -> styled(() -> links.push(tag.attribute("href")));
            case "img" -> picture(tag);
            case "pre" -> {
                closeBlock();
                pre = new StringBuilder();
            }
            case "table" -> openTable();
            case "tr" -> {
                finishRow();
                cells = new ArrayList<>();
                headerRow = false;
            }
            case "td", "th" -> openCell("th".equals(tag.name()));
            case "form" -> {
                closeBlock();
                form = forms.size();
                forms.add(new WebPage.Form(tag.attribute("action"),
                        "post".equalsIgnoreCase(tag.attribute("method"))));
            }
            case "input" -> input(tag);
            case "button", "textarea", "select" -> capture = new Capture(tag);
            case "option" -> option(tag);
            default -> {
            }
        }
    }

    private void close(final String name) {
        switch (name) {
            case "title" -> inTitle = false;
            case "h1", "h2", "h3", "h4", "h5", "h6", "p", "div", "section", "article", "header", "footer", "nav",
                 "main", "aside", "center", "blockquote", "address", "dl", "dt", "dd", "li" -> closeBlock();
            case "ul", "ol" -> {
                closeBlock();
                lists.poll();
            }
            case "b", "strong" -> styled(() -> bold = Math.max(0, bold - 1));
            case "i", "em", "cite" -> styled(() -> italic = Math.max(0, italic - 1));
            case "code", "tt", "kbd", "samp" -> styled(() -> code = Math.max(0, code - 1));
            case "a" -> styled(links::poll);
            case "pre" -> finishPre();
            case "td", "th" -> finishCell();
            case "tr" -> finishRow();
            case "table" -> finishTable();
            case "form" -> {
                closeBlock();
                form = -1;
            }
            case "button", "textarea", "select" -> finishCapture(name);
            default -> {
            }
        }
    }

    // blocks

    private void openItem() {
        closeBlock();
        mode = Mode.ITEM;
        final int[] list = lists.peek();
        itemNumber = list == null || list[0] == 0 ? 0 : list[0]++;
    }

    /*
     * A table begins. One inside another's cell is a block of its own between what the outer one has so far and the
     * rest of it, so the page reads in the order it was written and nothing of either is lost.
     */
    private void openTable() {
        final boolean inCell = mode == Mode.CELL;
        closeBlock();
        if (rows != null) {
            final int written = cells == null ? 0 : cells.size();
            outer.push(new Outer(inCell ? Math.max(0, written - 1) : written, inCell, headerRow));
            continued = true;
            finishRow();
            if (!rows.isEmpty()) {
                add(new WebBlock.Table(rows));
            }
        }
        rows = new ArrayList<>();
        cells = null;
        headerRow = false;
    }

    private void openCell(final boolean header) {
        if (rows == null) {
            return;
        }
        if (cells == null) {
            cells = new ArrayList<>();
        }
        finishCell();
        mode = Mode.CELL;
        headerRow |= header;
    }

    private void lineBreak() {
        if (pre != null) {
            pre.append('\n');
            return;
        }
        final Mode kept = mode;
        final int keptLevel = level;
        if (kept == Mode.CELL) {
            flow(" ");
            return;
        }
        closeBlock();
        mode = kept == Mode.ITEM ? Mode.PARAGRAPH : kept;
        level = keptLevel;
    }

    /* Ends the block being written: its runs, trimmed, become the block its mode says. */
    private void closeBlock() {
        flushText();
        final List<WebInline> done = trimmed(inlines);
        inlines.clear();
        spaced = true;
        if (mode == Mode.CELL) {
            if (cells != null && cells.size() < MOST_COLUMNS) {
                cells.add(done);
            }
        } else if (!done.isEmpty()) {
            add(switch (mode) {
                case HEADING -> new WebBlock.Heading(level, done);
                case ITEM -> new WebBlock.Item(Math.max(1, lists.size()), itemNumber, done);
                default -> new WebBlock.Paragraph(done);
            });
        }
        mode = Mode.PARAGRAPH;
    }

    private void finishCell() {
        if (mode == Mode.CELL) {
            closeBlock();
        }
    }

    private void finishRow() {
        finishCell();
        // The part of a row above or below a table that stands in it is a row only when something is written there.
        if (rows != null && cells != null && !cells.isEmpty()
                && (!continued || cells.stream().anyMatch(cell -> !cell.isEmpty()))) {
            rows.add(new WebBlock.Table.Row(headerRow, cells));
        }
        cells = null;
        continued = false;
    }

    private void finishTable() {
        finishRow();
        if (rows != null && !rows.isEmpty()) {
            add(new WebBlock.Table(rows));
        }
        rows = null;
        final Outer around = outer.poll();
        if (around != null) {
            // The table it stood in goes on in the cell it was in, under the same columns.
            rows = new ArrayList<>();
            cells = new ArrayList<>();
            for (int cell = 0; cell < around.before(); cell++) {
                cells.add(List.of());
            }
            continued = true;
            headerRow = around.header();
            mode = around.inCell() ? Mode.CELL : Mode.PARAGRAPH;
        }
    }

    private void finishPre() {
        if (pre == null) {
            return;
        }
        String kept = pre.toString().replace("\r", "").replace(HARD_SPACE, ' ');
        if (kept.startsWith("\n")) {
            kept = kept.substring(1);
        }
        if (kept.endsWith("\n")) {
            kept = kept.substring(0, kept.length() - 1);
        }
        add(new WebBlock.Preformatted(List.of(kept.split("\n", -1))));
        pre = null;
    }

    private void finish() {
        finishPre();
        finishCapture("");
        do {
            finishTable();
        } while (rows != null);
        closeBlock();
    }

    private void add(final WebBlock block) {
        if (blocks.size() < MOST_BLOCKS) {
            blocks.add(block);
        }
    }

    // inline runs

    private void styled(final Runnable change) {
        flushText();
        change.run();
    }

    private void flushText() {
        if (text.isEmpty()) {
            return;
        }
        final String href = links.isEmpty() ? "" : links.peek();
        inlines.add(new WebInline.Span(text.toString(), bold > 0, italic > 0, code > 0, href));
        text.setLength(0);
    }

    private void picture(final HtmlTag tag) {
        flushText();
        inlines.add(new WebInline.Picture(tag.attribute("src"), tag.attribute("alt"), number(tag.attribute("width")),
                number(tag.attribute("height")), links.isEmpty() ? "" : links.peek()));
        spaced = false;
    }

    private void input(final HtmlTag tag) {
        final WebInline.Field.Kind kind = WebInline.Field.Kind.ofInput(tag.attribute("type"));
        String value = tag.attribute("value");
        if (kind == WebInline.Field.Kind.SUBMIT && value.isEmpty()) {
            value = "Submit";
        } else if (kind == WebInline.Field.Kind.CHECKBOX && value.isEmpty()) {
            value = "on";
        }
        field(kind, tag.attribute("name"), value, tag.has("checked"), List.of(), size(tag));
    }

    private void option(final HtmlTag tag) {
        if (capture == null || !"select".equals(capture.tag.name())) {
            return;
        }
        capture.closeOption();
        capture.option = tag;
        capture.text.setLength(0);
    }

    private void finishCapture(final String name) {
        if (capture == null || !name.isEmpty() && !capture.tag.name().equals(name)) {
            return;
        }
        final Capture done = capture;
        capture = null;
        final String words = collapse(done.text.toString()).strip();
        switch (done.tag.name()) {
            case "button" -> field(WebInline.Field.Kind.SUBMIT, done.tag.attribute("name"),
                    words.isEmpty() ? done.tag.attribute("value") : words, false, List.of(), 0);
            // A text area and a list a page binds to one of its values say it as an input does, in a value.
            case "textarea" -> field(WebInline.Field.Kind.TEXTAREA, done.tag.attribute("name"),
                    done.tag.has("value") ? done.tag.attribute("value") : done.text.toString(), false, List.of(),
                    size(done.tag));
            default -> {
                done.closeOption();
                final String bound = done.tag.attribute("value");
                final String chosen = done.tag.has("value") && done.labels.contains(bound) ? bound
                        : done.chosen.isEmpty() && !done.labels.isEmpty() ? done.labels.getFirst() : done.chosen;
                field(WebInline.Field.Kind.SELECT, done.tag.attribute("name"), chosen, false, done.labels, 0);
            }
        }
    }

    private void field(final WebInline.Field.Kind kind, final String name, final String value, final boolean checked,
                       final List<String> options, final int size) {
        flushText();
        inlines.add(new WebInline.Field(kind, form, name, value, checked, options, size));
        spaced = false;
    }

    private static int size(final HtmlTag tag) {
        final int given = number(tag.attribute("size"));
        final int cols = number(tag.attribute("cols"));
        return given > 0 ? given : cols > 0 ? cols : TEXT_FIELD_SIZE;
    }

    private static int number(final String digits) {
        try {
            return Math.max(0, Integer.parseInt(digits.strip().replace("px", "")));
        } catch (final NumberFormatException notANumber) {
            return 0;
        }
    }

    /* A block's runs without the space at its start and its end, and with no empty run left. */
    private static List<WebInline> trimmed(final List<WebInline> runs) {
        final List<WebInline> out = new ArrayList<>(runs);
        while (!out.isEmpty() && out.getFirst() instanceof WebInline.Span first && first.text().isBlank()) {
            out.removeFirst();
        }
        while (!out.isEmpty() && out.getLast() instanceof WebInline.Span last && last.text().isBlank()) {
            out.removeLast();
        }
        if (!out.isEmpty() && out.getFirst() instanceof WebInline.Span first) {
            out.set(0, new WebInline.Span(first.text().stripLeading(), first.bold(), first.italic(), first.code(),
                    first.href()));
        }
        if (!out.isEmpty() && out.getLast() instanceof WebInline.Span last) {
            out.set(out.size() - 1, new WebInline.Span(last.text().stripTrailing(), last.bold(), last.italic(),
                    last.code(), last.href()));
        }
        // Nothing is left to collapse or to trim, so a space that never is becomes one the fonts draw.
        for (int i = 0; i < out.size(); i++) {
            if (out.get(i) instanceof WebInline.Span span && span.text().indexOf(HARD_SPACE) >= 0) {
                out.set(i, new WebInline.Span(span.text().replace(HARD_SPACE, ' '), span.bold(), span.italic(),
                        span.code(), span.href()));
            }
        }
        return out;
    }

    private static String collapse(final String words) {
        return words.replaceAll("\\s+", " ").replace(HARD_SPACE, ' ');
    }

    private static String reference(final String name) {
        if (name.startsWith("#")) {
            try {
                final int point = name.length() > 1 && (name.charAt(1) == 'x' || name.charAt(1) == 'X')
                        ? Integer.parseInt(name.substring(2), 16) : Integer.parseInt(name.substring(1));
                return character(point);
            } catch (final NumberFormatException notANumber) {
                return null;
            }
        }
        return switch (name) {
            case "amp" -> "&";
            case "lt" -> "<";
            case "gt" -> ">";
            case "quot" -> "\"";
            case "apos" -> "'";
            case "nbsp" -> String.valueOf(HARD_SPACE);
            case "copy" -> "(c)";
            case "reg" -> "(R)";
            case "mdash", "ndash" -> "-";
            case "hellip" -> "...";
            case "middot" -> "\u00b7";
            default -> null;
        };
    }

    /* The character numbered {@code point}: the ones Unicode keeps for no character, and the controls, are "?". */
    private static String character(final int point) {
        final boolean space = point == '\t' || point == '\n' || point == '\r';
        final boolean surrogate = point >= Character.MIN_SURROGATE && point <= Character.MAX_SURROGATE;
        return space || point >= ' ' && Character.isValidCodePoint(point) && !surrogate ? Character.toString(point)
                : "?";
    }

    /*
     * A table that another stands inside, while that one is read: how many cells of the row it was in come before the
     * one it goes on in, whether it was inside a cell, and whether the row is a heading one.
     */
    private record Outer(int before, boolean inCell, boolean header) {
    }

    /* What block the runs being written close into. */
    private enum Mode {
        PARAGRAPH,
        HEADING,
        ITEM,
        CELL
    }

    /*
     * A field whose words come between its tags: a button's label, a text area's text, a list's options (each sent by
     * its words, as the simple pages write them).
     */
    private static final class Capture {

        private final HtmlTag tag;
        private final StringBuilder text = new StringBuilder();
        private final List<String> labels = new ArrayList<>();
        private HtmlTag option;
        private String chosen = "";

        private Capture(final HtmlTag tag) {
            this.tag = tag;
        }

        private void closeOption() {
            if (option == null) {
                return;
            }
            final String label = collapse(text.toString()).strip();
            labels.add(label);
            if (option.has("selected")) {
                chosen = label;
            }
            option = null;
            text.setLength(0);
        }
    }
}
