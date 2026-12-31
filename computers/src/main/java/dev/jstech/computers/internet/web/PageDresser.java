/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet.web;

import dev.jstech.computers.internet.web.css.CssColor;
import dev.jstech.computers.internet.web.css.CssSheet;
import dev.jstech.computers.internet.web.css.Length;
import dev.jstech.computers.internet.web.css.Style;
import dev.jstech.computers.internet.web.css.StyleMaker;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.OptionalInt;
import java.util.Set;
import org.jetbrains.annotations.Nullable;

/**
 * Gives every element of a page its look (computers/docs/design/internet.md): what every browser gives a tag of its
 * kind, over it what the old tags' attributes say, over that the page's sheets, and over all the element's own style;
 * as much of each as the browser knows. The tree comes out as the boxes {@link BoxLayout} sets out, with what only
 * colours words gone into the words themselves.
 */
final class PageDresser {

    private final CssSheet sheet;
    private final WebLook look;
    /* The colour the page gives its links by the old way, or none. */
    private int linkInk;

    /* How a page that says nothing looks: what each tag is, as every browser draws it. */
    private static final CssSheet USUAL = CssSheet.parse("""
            body { display: block; margin: 12px }
            div, section, article, header, footer, nav, main, aside, center, form, dl, dt, address { display: block }
            p { display: block; margin: 8px 0 }
            blockquote { display: block; margin: 8px 40px }
            dd { display: block; margin-left: 36px }
            h1, h2, h3, h4, h5, h6 { display: block; font-weight: bold; margin: 10px 0 }
            h1 { font-size: 2em } h2 { font-size: 1.5em } h3 { font-size: 1.2em } h5, h6 { font-size: .85em }
            ul, ol { display: block; margin: 8px 0; padding-left: 36px }
            li { display: list-item }
            b, strong, th { font-weight: bold }
            i, em, cite { font-style: italic }
            code, tt, kbd, samp, pre { font-family: monospace }
            u, ins { text-decoration: underline }
            small { font-size: .85em } big { font-size: 1.2em }
            pre { display: block; white-space: pre; margin: 8px 0 }
            hr { display: block; margin: 8px auto; height: 4px; border-top: 2px solid #808080;
                 border-bottom: 2px solid #e8e8e8 }
            center { text-align: center }
            table { display: table; text-align: left }
            tr { display: table-row }
            td, th { display: table-cell; padding: 2px; vertical-align: middle }
            th { text-align: center }
            head, title, script, style, meta, link, base, option { display: none }
            """);
    /* The sections of a table, which are seen only by their rows. */
    private static final Set<String> SECTIONS = Set.of("tbody", "thead", "tfoot", "colgroup");
    private static final Set<String> FIELDS = Set.of("input", "button", "textarea", "select");
    private static final String BUTTON = "button";
    private static final String SRC = "src";
    private static final String EDGE = "#808080";
    private static final int TEXT_FIELD_SIZE = 20;

    private PageDresser(final CssSheet sheet, final WebLook look) {
        this.sheet = sheet;
        this.look = look;
    }

    /** The page of {@code tree} as a browser of that {@code look} has it, its sheets' text in {@code sheets}. */
    static WebPage dress(final PageTree tree, final String sheets, final WebLook look) {
        final CssSheet sheet = look == WebLook.STYLES
                ? CssSheet.parse(sheets).and(CssSheet.parse(tree.styles())) : CssSheet.NONE;
        final PageDresser dresser = new PageDresser(sheet, look);
        return new WebPage(tree.title(), List.of(), tree.forms(), dresser.whole(tree.body()));
    }

    private WebBox.Holder whole(final PageNode.Element body) {
        if (look != WebLook.WORDS) {
            linkInk = CssColor.attribute(body.attribute("link")).orElse(0);
        }
        final Style style = styleOf(body, Style.PLAIN, Table.NONE);
        return new WebBox.Holder(style, inside(body, style, "", Table.NONE), null, 1, "");
    }

    /* What stands in an element, those seen only by their words gone into them. */
    private List<WebBox> inside(final PageNode.Element of, final Style style, final String href, final Table table) {
        final List<WebBox> out = new ArrayList<>();
        int number = 1;
        for (final PageNode node : of.inside()) {
            switch (node) {
                case PageNode.Words words -> out.add(words(words.text(), style, href));
                case PageNode.Element element -> {
                    if (SECTIONS.contains(element.tag())) {
                        out.addAll(inside(element, style, href, table));
                    } else {
                        element(element, style, href, table, number, out);
                        number += "li".equals(element.tag()) ? 1 : 0;
                    }
                }
            }
        }
        return out;
    }

    private void element(final PageNode.Element element, final Style round, final String href, final Table table,
                         final int number, final List<WebBox> out) {
        final Style style = styleOf(element, round, table);
        final Style.Display display = style.flow().display();
        if (display == Style.Display.NONE) {
            return;
        }
        switch (element.tag()) {
            case "br" -> out.add(new WebBox.Break(style));
            case "img" -> out.add(new WebBox.Leaf(style, new WebInline.Picture(element.attribute(SRC).strip(),
                    element.attribute("alt"), 0, 0, href)));
            case "input", BUTTON, "textarea", "select" -> out.add(new WebBox.Leaf(style, field(element)));
            default -> {
                final String to = "a".equals(element.tag()) && !element.attribute("href").isBlank()
                        ? element.attribute("href").strip() : href;
                final Table inner = "table".equals(element.tag()) ? Table.of(element, look) : table;
                final List<WebBox> inside = inside(element, style, to, inner);
                if (display == Style.Display.INLINE) {
                    out.addAll(inside);
                } else {
                    out.add(new WebBox.Holder(style, inside, mark(element, style, number),
                            number(element.attribute("colspan"), 1), to));
                }
            }
        }
    }

    /*
     * A list item's mark: the picture it or its list names, as the first pages had it, else its number in a numbered
     * list and a bullet in another; none in a list that has none.
     */
    @Nullable
    private WebInline mark(final PageNode.Element element, final Style style, final int number) {
        if (style.flow().display() != Style.Display.ITEM || !style.words().marks()) {
            return null;
        }
        final PageNode.Element list = element.around();
        final String picture = element.has(SRC) || list == null ? element.attribute(SRC) : list.attribute(SRC);
        if (look != WebLook.WORDS && !picture.isBlank()) {
            return new WebInline.Picture(picture.strip(), "*", 0, 0, "");
        }
        return new WebInline.Span(list != null && "ol".equals(list.tag()) ? number + "." : "", false, false, false,
                "");
    }

    private static WebBox words(final String text, final Style style, final String href) {
        final Style.Words words = style.words();
        // What only colours the ground under words is theirs; the ground of a box round them is the box's.
        final Style own = style.flow().display() == Style.Display.INLINE ? style
                : new Style(words, Style.Box.PLAIN, Style.Flow.PLAIN);
        return new WebBox.Leaf(own, new WebInline.Span(text, words.bold(), words.italic(), words.code(), href));
    }

    // its look

    private Style styleOf(final PageNode.Element element, final Style round, final Table table) {
        final Style.Display around = round.flow().display();
        // A link has its own colour whatever is round it, and a field its browser's, until something says otherwise.
        final Style.Words words = "a".equals(element.tag()) && element.has("href") ? round.words().inked(linkInk)
                : FIELDS.contains(element.tag()) ? round.words().inked(0) : round.words();
        final StyleMaker maker = new StyleMaker(words, Style.Display.INLINE).take(USUAL.of(element));
        maker.take(attributes(element, table));
        if (look == WebLook.STYLES) {
            maker.take(sheet.of(element));
            if (element.has("style")) {
                maker.take(CssSheet.declarations(element.attribute("style")));
            }
        }
        final Style style = maker.done();
        // What stands right inside a row or a grid is a box of its own there, whatever it is elsewhere.
        final boolean boxed = around == Style.Display.ROW || around == Style.Display.GRID;
        final Style.Display own = style.flow().display();
        return boxed && (own == Style.Display.INLINE || own == Style.Display.INLINE_BLOCK)
                ? style.shown(Style.Display.BLOCK) : style;
    }

    /* What the old tags say of how things look, in the words a sheet says it with. */
    private Map<String, String> attributes(final PageNode.Element element, final Table table) {
        final Map<String, String> out = new LinkedHashMap<>();
        final String tag = element.tag();
        final boolean cell = "td".equals(tag) || "th".equals(tag);
        if ("table".equals(tag)) {
            table(element, out);
        }
        if (cell) {
            if (table.border()) {
                out.put("border", "1px solid " + table.edge());
            }
            if (table.padding() >= 0) {
                out.put("padding", points(table.padding()));
            }
            // Where a row says its cells' things stand counts for each of them that says nothing.
            if (element.around() != null && element.around().has("valign")) {
                out.put("vertical-align", element.around().attribute("valign").toLowerCase(Locale.ROOT));
            }
        }
        element.attributes().forEach((name, value) -> {
            switch (name) {
                case "bgcolor" -> colour(out, "background-color", value);
                case "background" -> {
                    if (look != WebLook.WORDS) {
                        out.put("background-image", "url(" + value + ")");
                    }
                }
                case "text" -> {
                    if ("body".equals(tag)) {
                        colour(out, "color", value);
                    }
                }
                case "color" -> colour(out, "hr".equals(tag) ? "border-color" : "color", value);
                case "face" -> out.put("font-family", value);
                case "size" -> {
                    if ("font".equals(tag)) {
                        out.put("font-size", StyleMaker.fontSize(value) + "rem");
                    } else if ("hr".equals(tag)) {
                        out.put("height", points(number(value, 2)));
                    }
                }
                case SRC -> {
                    // A rule drawn with a picture, as the first pages had it: the picture along the whole of it.
                    if ("hr".equals(tag) && look != WebLook.WORDS) {
                        out.put("border", "none");
                        out.put("background-image", "url(" + value + ")");
                    }
                }
                case "border" -> {
                    if ("img".equals(tag) && number(value, 0) > 0) {
                        final String edge = Table.edgeOf(element, look);
                        out.put("border", points(number(value, 0)) + " solid" + (edge.isEmpty() ? "" : " " + edge));
                    }
                }
                case "align" -> align(tag, value.toLowerCase(Locale.ROOT), out);
                case "valign" -> out.put("vertical-align", value.toLowerCase(Locale.ROOT));
                case "nowrap" -> out.put("white-space", "nowrap");
                case "width" -> out.put("width", Length.attribute(value));
                case "height" -> out.put("img".equals(tag) ? "height" : "min-height", Length.attribute(value));
                default -> {
                }
            }
        });
        // What stands in the middle of an old page stands there whole, a table with it.
        if ("table".equals(tag) && element.around() != null && "center".equals(element.around().tag())
                && !element.has("align")) {
            align(tag, "center", out);
        }
        return out;
    }

    private void table(final PageNode.Element element, final Map<String, String> out) {
        final int border = number(element.attribute("border"), 0);
        if (border > 0) {
            out.put("border", points(border) + " solid " + Table.of(element, look).edge());
        }
        if (element.has("cellspacing")) {
            out.put("gap", points(number(element.attribute("cellspacing"), 0)));
        }
    }

    private static void align(final String tag, final String where, final Map<String, String> out) {
        if ("img".equals(tag)) {
            out.put("vertical-align", "absmiddle".equals(where) || "center".equals(where) ? "middle" : where);
            return;
        }
        if (!"table".equals(tag) && !"hr".equals(tag)) {
            out.put("text-align", where);
            return;
        }
        if ("center".equals(where) || "right".equals(where)) {
            out.put("margin-left", "auto");
        }
        if ("center".equals(where)) {
            out.put("margin-right", "auto");
        }
    }

    private void colour(final Map<String, String> out, final String property, final String value) {
        final OptionalInt said = CssColor.attribute(value);
        if (look != WebLook.WORDS && said.isPresent()) {
            out.put(property, String.format(Locale.ROOT, "#%06x", said.getAsInt() & 0xFFFFFF));
        }
    }

    private static String points(final int many) {
        return Length.attribute(Integer.toString(many));
    }

    // its fields

    private static WebInline.Field field(final PageNode.Element element) {
        final String name = element.attribute("name");
        final String value = element.attribute("value");
        return switch (element.tag()) {
            case BUTTON -> new WebInline.Field(WebInline.Field.Kind.SUBMIT, element.form(), name,
                    element.words().isEmpty() ? value : element.words(), false, List.of(), 0);
            case "textarea" -> new WebInline.Field(WebInline.Field.Kind.TEXTAREA, element.form(), name,
                    element.has("value") ? value : element.text().replace("\r", ""), false, List.of(), size(element));
            case "select" -> list(element, name, value);
            default -> input(element, name, value);
        };
    }

    private static WebInline.Field list(final PageNode.Element element, final String name, final String value) {
        final List<String> labels = new ArrayList<>();
        String chosen = "";
        for (final PageNode node : element.inside()) {
            if (node instanceof PageNode.Element option && "option".equals(option.tag())) {
                labels.add(option.words());
                chosen = option.has("selected") ? option.words() : chosen;
            }
        }
        final boolean bound = element.has("value") && labels.contains(value);
        return new WebInline.Field(WebInline.Field.Kind.SELECT, element.form(), name, bound ? value
                : chosen.isEmpty() && !labels.isEmpty() ? labels.getFirst() : chosen, false, labels, 0);
    }

    private static WebInline.Field input(final PageNode.Element element, final String name, final String value) {
        final WebInline.Field.Kind kind = WebInline.Field.Kind.ofInput(element.attribute("type"));
        final String held = !value.isEmpty() ? value : switch (kind) {
            case SUBMIT -> "Submit";
            case CHECKBOX -> "on";
            default -> "";
        };
        return new WebInline.Field(kind, element.form(), name, held, element.has("checked"), List.of(), size(element));
    }

    private static int size(final PageNode.Element element) {
        final int given = number(element.attribute("size"), 0);
        return given > 0 ? given : number(element.attribute("cols"), TEXT_FIELD_SIZE);
    }

    private static int number(final String digits, final int otherwise) {
        try {
            return Math.max(0, Integer.parseInt(digits.strip().replace("px", "")));
        } catch (final NumberFormatException notANumber) {
            return otherwise;
        }
    }

    /**
     * What a table's own tag says of its cells.
     *
     * @param border  whether each has an edge
     * @param edge    the edge's colour, as a sheet writes it
     * @param padding the room in each, -1 when it says none
     */
    private record Table(boolean border, String edge, int padding) {

        private static final Table NONE = new Table(false, EDGE, -1);

        private static Table of(final PageNode.Element element, final WebLook look) {
            final String edge = edgeOf(element, look);
            return new Table(number(element.attribute("border"), 0) > 0, edge.isEmpty() ? EDGE : edge,
                    element.has("cellpadding") ? number(element.attribute("cellpadding"), 0) : -1);
        }

        /* The colour an element's own tag gives its edges, as a sheet writes it; empty for none the browser knows. */
        private static String edgeOf(final PageNode.Element element, final WebLook look) {
            final OptionalInt edge = CssColor.attribute(element.attribute("bordercolor"));
            return look != WebLook.WORDS && edge.isPresent()
                    ? String.format(Locale.ROOT, "#%06x", edge.getAsInt() & 0xFFFFFF) : "";
        }
    }
}
