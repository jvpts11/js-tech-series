/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.autopilot;

import static org.junit.jupiter.api.Assertions.assertEquals;

import dev.jstech.computers.os.fs.PixImage;
import java.util.List;
import org.junit.jupiter.api.Test;

class FileWordsTest {

    @Test
    void of_saysWhatAPictureIsMadeOf() {
        final PixImage image = new PixImage(32, 16);
        image.fillAll(PixImage.nearest(0xFF2040E0));
        assertEquals("A picture, 32 by 16, mostly blue.", said("sea.png", image.encode()));

        image.rectangle(0, 0, 31, 6, PixImage.nearest(0xFFE02020));
        for (int row = 1; row < 7; row++) {
            image.line(0, row, 31, row, PixImage.nearest(0xFFE02020));
        }
        assertEquals("A picture, 32 by 16, mostly blue and red.", said("sea.png", image.encode()));
    }

    @Test
    void of_quotesHowATextBegins() {
        assertEquals("Text in 3 lines. It begins: \"Diamonds for the pickaxe\".",
                said("notes.txt", "Diamonds for the pickaxe\n\nIron\nCoal\n"));
        assertEquals("One line of text: \"It's 'done'\".", said("notes.txt", "It's \"done\""));
        assertEquals("An empty file.", said("notes.txt", "  \n"));
    }

    @Test
    void of_tellsATableByItsColumns() {
        assertEquals("A table of 2 rows, with item, count, price.",
                said("stock.csv", "item,count,price,shelf\niron,3,1,2\ngold,4,2,2"));
        assertEquals("A table of one row, with item.", said("stock.csv", "item\niron"));
    }

    @Test
    void of_tellsAQueryByTheTablesItNames() {
        assertEquals("An IQL script with 2 statements, on orders, stock.", said("orders.iql",
                "-- the week's\nSELECT * FROM orders;\nUPDATE stock SET n = 1;\n"));
        assertEquals("An IQL script with one statement, on orders.", said("orders.iql", "SELECT * FROM orders"));
    }

    @Test
    void of_tellsAPageAndASheet() {
        assertEquals("A web page: \"The Ore Shop\".",
                said("index.html", "<html><head><title>The Ore Shop</title></head></html>"));
        assertEquals("A style sheet with 2 rules.", said("site.css", "p { color: red }\nh1 { color: blue }"));
    }

    @Test
    void of_tellsAProgramByWhatItDeclares() {
        assertEquals("A program of 3 lines. In it: Farm, Main.",
                said("Farm.sgs", "class Farm {\n  static void Main() { }\n}"));
        assertEquals("A program of 2 lines.", said("go.sh", "echo a\necho b"));
    }

    @Test
    void of_saysWhenItCannotReadOne() {
        assertEquals("I can't read this kind of file.", said("a.mdl", "QUJD".repeat(300)));
    }

    @Test
    void folder_countsWhatIsInIt() {
        assertEquals("An empty folder.", FileWords.folder(List.of()).english());
        assertEquals("A folder with one thing in it.", FileWords.folder(List.of("a.txt")).english());
        assertEquals("A folder with 3 things in it, most of them .png files.",
                FileWords.folder(List.of("a.png", "b.png", "notes.txt")).english());
        assertEquals("A folder with 4 things in it.",
                FileWords.folder(List.of("a.png", "b.png", "notes.txt", "sub")).english());
    }

    private static String said(final String name, final String content) {
        return FileWords.of(name, content).english();
    }
}
