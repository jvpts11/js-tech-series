/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.sigma.blazar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.api.language.IProgrammingLanguage.SourceText;
import java.util.List;
import org.junit.jupiter.api.Test;

class BlazarPreviewTest {

    @Test
    void html_leavesTheSigmaOut() {
        assertEquals("<h1>Shop</h1>\n<button>Buy</button>", BlazarPreview.html("""
                @page "/"
                @using Mine
                <h1>Shop</h1>
                <button @onclick="Buy">Buy</button>
                @code {
                    int visits = 0;
                    void Buy() { if (visits > 0) { visits++; } }
                }
                """).strip());
    }

    @Test
    void html_putsAWordWhereAValueStands() {
        assertEquals("Item, Amount: 60% count a@b", BlazarPreview.html(
                "@row.Item, @Lot(row.Amount): @Supply.Share(row.Amount)% @(count) a@@b"));
        assertEquals("Titles", BlazarPreview.html("@Read.At(Blog.Titles, Number())"));
    }

    @Test
    void html_showsALoopAFewTimesWithAnItemForEach() {
        final String shelf = BlazarPreview.html("""
                @foreach (StockInfo row in Network.Stock()) {<img src="item:@row.Id">@if (row.Amount > 0) {<b>in</b>}
                else {<i>out</i>}}""");
        assertEquals(BlazarPreview.ROUNDS, shelf.split("<img").length - 1);
        assertTrue(shelf.contains("item:minecraft:iron_ingot") && shelf.contains("item:minecraft:diamond"), shelf);
        assertTrue(shelf.contains("<b>in</b>"), shelf);
        assertFalse(shelf.contains("out"), "the other way of a condition is not shown: " + shelf);
    }

    @Test
    void html_ofAComponentHalfWrittenComesOut() {
        for (final String half : new String[] {"@", "@if", "@if (a", "@foreach (x in y) {", "<p>@row.", "@code", "@(a",
                "@code {", "@foreach", "a @if (b) { c } else"}) {
            BlazarPreview.html(half);
        }
        assertEquals("<p>text", BlazarPreview.html("<p>@("));
    }

    @Test
    void address_isThePagesOwn() {
        assertEquals("/stock", BlazarPreview.address("@using A\n@page \"/stock\"\n<p>"));
        assertEquals("", BlazarPreview.address("<p>a part</p>"));
    }

    @Test
    void assemble_buildsInWhatTheSiteServesAsItIs() {
        final SourceText page = new SourceText("Pages/Index.blz", "@page \"/\"\n<p>Hi</p>");
        final SourceText sheet = new SourceText("C:\\Sites\\shop\\Site.css", "p { color: \"red\" }\r\n");
        final BlazarBuild.Built built = BlazarBuild.assemble(List.of(page, sheet));
        assertTrue(built.complaints().isEmpty());
        final String pages = built.files().stream().filter(file -> file.name().equals(BlazarBuild.PAGES_FILE))
                .findFirst().orElseThrow().text();
        assertTrue(pages.contains("paths.Add(\"/Site.css\");"), pages);
        assertTrue(pages.contains("return \"p { color: \\\"red\\\" }\\n\";") && pages.contains("text/css"), pages);
        assertTrue(built.files().stream().anyMatch(file -> file.name().equals(BlazarBuild.ENTRY_FILE)),
                "a sheet is no Sigma# of the player's: the site is given its entry");
        assertEquals("BLZ010", BlazarBuild.assemble(List.of(page, sheet, new SourceText("old/Site.css", "")))
                .complaints().getFirst().code());
    }
}
