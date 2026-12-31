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
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * A page's HTML as a tree (computers/docs/design/internet.md), for one that says how it looks: its elements one inside
 * another, its forms, the style it writes itself and the sheets and pictures it asks for. A tag left open closes where
 * the next one that cannot stand in it begins, and a closing tag that closes nothing is passed over, as in any browser.
 *
 * <p>Pure: one read per instance.
 */
final class PageTree implements HtmlTokens.ISink {

    private PageNode.Element body = new PageNode.Element(HtmlTag.parse(BODY), -1, 0);
    private final Deque<PageNode.Element> open = new ArrayDeque<>();
    private final StringBuilder title = new StringBuilder();
    private final StringBuilder styles = new StringBuilder();
    private final List<String> sheets = new ArrayList<>();
    private final List<WebPage.Form> forms = new ArrayList<>();
    private int form = -1;
    private int elements;
    private boolean inTitle;
    /* Whether something of the page says how it looks: with a style, or with what the old tags have for it. */
    private boolean styled;
    private boolean coloured;

    /** The most elements a page keeps; what comes after stands as words of the last of them. */
    static final int MOST_ELEMENTS = 4000;
    /** How deep elements stand in one another; deeper ones stand beside what they were in. */
    static final int MOST_DEPTH = 48;
    /** The most sheets a page may ask for. */
    static final int MOST_SHEETS = 4;
    private static final String BODY = "body";
    /* The tags that hold nothing. */
    private static final Set<String> EMPTY = Set.of("br", "hr", "img", "input", "meta", "link", "base", "col", "wbr",
            "area", "embed", "param", "source");
    /* The tags a paragraph cannot hold, whose start closes it. */
    private static final Set<String> BLOCKS = Set.of("p", "div", "section", "article", "header", "footer", "nav",
            "main", "aside", "center", "blockquote", "address", "dl", "ul", "ol", "table", "pre", "form", "hr", "h1",
            "h2", "h3", "h4", "h5", "h6");
    /* What an element's start closes, and what it closes nothing past. */
    private static final Map<String, Closing> CLOSES = Map.of(
            "li", new Closing(Set.of("li"), Set.of("ul", "ol")),
            "dt", new Closing(Set.of("dt", "dd"), Set.of("dl")),
            "dd", new Closing(Set.of("dt", "dd"), Set.of("dl")),
            "option", new Closing(Set.of("option"), Set.of("select")),
            "tr", new Closing(Set.of("tr"), Set.of("table")),
            "td", new Closing(Set.of("td", "th"), Set.of("tr", "table")),
            "th", new Closing(Set.of("td", "th"), Set.of("tr", "table")));
    /* What the old tags have for how a page looks. Which of them stand on every page without a look is left out. */
    private static final Set<String> LOOKS = Set.of("bgcolor", "background", "text", "link", "align", "valign",
            "border", "cellpadding", "cellspacing", "bordercolor", "color", "face", "nowrap");

    private PageTree() {
        open.push(body);
    }

    /** The tree of that page. */
    static PageTree read(final String html) {
        final PageTree tree = new PageTree();
        HtmlTokens.walk(html.length() > HtmlReader.MOST_CHARS ? html.substring(0, HtmlReader.MOST_CHARS) : html, tree);
        return tree;
    }

    PageNode.Element body() {
        return body;
    }

    String title() {
        return title.toString().replaceAll("\\s+", " ").strip();
    }

    /** The style the page writes itself, all its pieces one after another. */
    String styles() {
        return styles.toString();
    }

    /** The addresses of the sheets it asks for, as written. */
    List<String> sheets() {
        return List.copyOf(sheets);
    }

    List<WebPage.Form> forms() {
        return List.copyOf(forms);
    }

    /** Whether it says how it looks to a browser that reads styles, or only by the old tags' own colours. */
    boolean dressed(final WebLook look) {
        return coloured || look == WebLook.STYLES && (styled || !sheets.isEmpty());
    }

    @Override
    public void raw(final HtmlTag tag, final String held) {
        if ("style".equals(tag.name())) {
            styles.append(held).append('\n');
            styled = true;
        }
    }

    @Override
    public void text(final String text) {
        if (inTitle) {
            title.append(text);
        } else {
            open.element().add(new PageNode.Words(text));
        }
    }

    @Override
    public void tag(final HtmlTag tag) {
        if (tag.closing()) {
            close(tag.name());
            return;
        }
        styled |= tag.has("style");
        coloured |= tag.attributes().keySet().stream().anyMatch(LOOKS::contains) || "font".equals(tag.name())
                || "center".equals(tag.name());
        switch (tag.name()) {
            case "title" -> inTitle = true;
            case "html", "head", "!doctype" -> {
            }
            case BODY -> body(tag);
            case "link" -> {
                if (tag.attribute("rel").toLowerCase(Locale.ROOT).contains("stylesheet") && !tag.attribute("href")
                        .isBlank() && sheets.size() < MOST_SHEETS) {
                    sheets.add(tag.attribute("href").strip());
                }
            }
            default -> open(tag);
        }
    }

    /* The page's own body, whose attributes are the whole page's wherever its tag was written. */
    private void body(final HtmlTag tag) {
        final PageNode.Element whole = new PageNode.Element(tag, -1, 0);
        body.inside().forEach(whole::add);
        open.removeLast();
        open.addLast(whole);
        body = whole;
    }

    private void open(final HtmlTag tag) {
        if (BLOCKS.contains(tag.name())) {
            closeInner(Set.of("p"), Set.of("table", "td", "th", "div", "li"));
        }
        final Closing closing = CLOSES.get(tag.name());
        if (closing != null) {
            closeInner(closing.closed(), closing.until());
        }
        if ("form".equals(tag.name())) {
            form = forms.size();
            forms.add(new WebPage.Form(tag.attribute("action"), "post".equalsIgnoreCase(tag.attribute("method"))));
        }
        if (elements >= MOST_ELEMENTS) {
            return;
        }
        elements++;
        final PageNode.Element in = open.element();
        final PageNode.Element element = new PageNode.Element(tag, form, in.depth() + 1);
        in.add(element);
        if (!tag.empty() && !EMPTY.contains(tag.name()) && element.depth() < MOST_DEPTH) {
            open.push(element);
        }
    }

    private void close(final String name) {
        switch (name) {
            case "title" -> inTitle = false;
            case BODY, "html", "head" -> {
            }
            default -> {
                if ("form".equals(name)) {
                    form = -1;
                }
                // A cell's own tags close nothing outside its table.
                closeInner(Set.of(name), "table".equals(name) || "form".equals(name) ? Set.of() : Set.of("table"));
            }
        }
    }

    /* Closes the innermost open element of those names with all that stands open in it, looking no further than what
       is named in {@code until}. */
    private void closeInner(final Set<String> names, final Set<String> until) {
        boolean found = false;
        for (final PageNode.Element element : open) {
            if (names.contains(element.tag())) {
                found = true;
                break;
            }
            if (until.contains(element.tag())) {
                return;
            }
        }
        while (found) {
            found = !names.contains(open.pop().tag());
        }
    }

    /** What the start of an element closes, and the elements it looks no further than. */
    private record Closing(Set<String> closed, Set<String> until) {
    }
}
