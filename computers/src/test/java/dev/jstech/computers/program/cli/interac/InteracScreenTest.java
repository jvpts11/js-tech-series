/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli.interac;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.core.text.ITextLanguage;
import dev.jstech.core.text.Text;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

class InteracScreenTest {

    private static final int WIDE = 80;
    private static final int TALL = 19;

    /** The view as it opens, on the glass these tests read. */
    private static final InteracState OPENING = InteracState.OPENING.on(WIDE, TALL);

    /** pt_br as the mod ships it, so the screen is held to the words a player really reads. */
    private static final ITextLanguage PT_BR = shipped("pt_br.json");

    @Test
    void render_drawsEveryRowToTheWidthItWasGiven() {
        final List<String> screen = render(OPENING, 4);

        for (final String line : screen) {
            assertEquals(WIDE, line.length(), "a row is the width of the glass: [" + line + "]");
        }
    }

    @Test
    void render_drawsAsManyRowsAsTheGlassHolds() {
        assertEquals(TALL, render(OPENING, 4).size());
        assertEquals(30, render(OPENING.on(WIDE, 30), 4).size(),
                "a taller glass shows more of the list, not a taller list");
        assertEquals(InteracScreen.HEAD_ROWS + InteracScreen.LEAST_BODY + InteracScreen.FOOT_ROWS,
                render(OPENING.on(WIDE, 6), 4).size(),
                "and a glass too short for a list still gets the few rows that make one");
    }

    @Test
    void render_hasTheBarTheTabsTheListAndTheKeys() {
        final List<String> screen = render(OPENING, 4);

        assertTrue(says(screen, "Network Interactor"), "the bar names the program");
        assertTrue(says(screen, "4f1c9b2e  Mainframe ok"), "and says how the network is");
        assertTrue(says(screen, "[Network]"), "the tab that is up is marked");
        assertTrue(says(screen, "Starred"), "and the others are there to go to");
        assertTrue(says(screen, "Item 0") && says(screen, "storage-1"), "the rows are drawn");
        assertTrue(says(screen, "minecraft:cobblestone"), "the panel beside them says what is picked");
        assertTrue(says(screen, "2Get") && says(screen, "10Quit"), "and the keys are along the foot");
    }

    @Test
    void render_putsTheScreenInTheReadersLanguage() {
        final List<String> screen = InteracScreen.render(OPENING, data(OPENING, 4), PT_BR);

        assertTrue(says(screen, "[Rede]") && says(screen, "Servidores"), "the headings are translated:\n"
                + String.join("\n", screen));
        assertTrue(says(screen, "Buscar: _") && says(screen, "4 linhas"), "so are the search and the count");
        assertTrue(says(screen, "Quantidade"), "and the columns");
        assertTrue(says(screen, "1Ajuda") && says(screen, "10Sair"), "and all ten keys still fit along the foot");
        assertFalse(says(screen, "Search") || says(screen, "Help"), "and nothing of the English is left");
        for (final String line : screen) {
            assertEquals(WIDE, line.length(), "a row is the width of the glass: [" + line + "]");
        }
    }

    @Test
    void render_marksThePickedRow() {
        final List<String> screen = render(OPENING.picking(2), 4);
        final String picked = screen.stream().filter(line -> line.contains("Item 2")).findFirst().orElse("");

        assertTrue(picked.startsWith(">"), "the picked row is marked: [" + picked + "]");
        assertFalse(screen.stream().filter(line -> line.contains("Item 1")).findFirst().orElse("")
                .startsWith(">"), "and no other row is");
    }

    @Test
    void render_scrollsSoThePickedRowIsAlwaysOnTheGlass() {
        final List<String> screen = render(OPENING.picking(40), 60);
        final String picked = screen.stream().filter(line -> line.contains("Item 40")).findFirst().orElse("");

        assertTrue(picked.startsWith(">"), "the picked row is shown even far down a long list: [" + picked + "]");
        assertFalse(says(screen, "Item 0"), "and the top of the list has scrolled away");
        assertTrue(says(screen, "60 rows"), "while the count is of the whole list");
    }

    @Test
    void render_putsAQuestionWhereTheMessageGoes() {
        final InteracScreen.Data shown = data(OPENING, 2);
        final InteracScreen.Data asking = new InteracScreen.Data(shown.glance(), shown.rows(), 0, 2, 0, shown.aside(),
                Text.literal("42 Cobblestone queued"), Text.literal("Get how many Cobblestone? 42_"));
        final List<String> screen = InteracScreen.render(OPENING, asking, ITextLanguage.ENGLISH);

        assertTrue(says(screen, "Get how many Cobblestone? 42_"), "the question stands at the foot");
        assertFalse(says(screen, "42 Cobblestone queued"), "and takes the place of what was said before");
    }

    @Test
    void render_showsTheSearchBeingTyped() {
        assertTrue(says(render(OPENING.searchingFor("stone"), 3), "Search: stone_"),
                "what is being looked for is on the glass");
    }

    @Test
    void render_saysHowManyRowsThereAre() {
        assertTrue(says(render(OPENING, 4), "4 rows"));
        assertTrue(says(render(OPENING, 1), "1 row "), "one row is a row, not rows");
        assertTrue(says(render(OPENING, 0), "0 rows"));
    }

    @Test
    void tabAt_findsTheHeadingAColumnFallsOn() {
        for (final ITextLanguage language : List.of(ITextLanguage.ENGLISH, PT_BR)) {
            final String tabs = InteracScreen.render(OPENING, data(OPENING, 1), language).get(InteracScreen.TAB_ROW);
            assertEquals(0, InteracScreen.tabAt(2, language), "a column on the first heading is the first heading");
            for (int i = 0; i < InteracState.TABS.size(); i++) {
                assertEquals(i, InteracScreen.tabAt(
                                tabs.indexOf(InteracState.TABS.get(i).text().resolve(language)), language),
                        "each heading is found where it is drawn: [" + tabs + "]");
            }
            assertEquals(-1, InteracScreen.tabAt(WIDE - 1, language), "past them all there is no heading");
        }
    }

    @Test
    void keyAt_findsTheKeyAlongTheFootAColumnFallsOn() {
        for (final ITextLanguage language : List.of(ITextLanguage.ENGLISH, PT_BR)) {
            final String foot = InteracScreen.render(OPENING, data(OPENING, 1), language)
                    .get(InteracScreen.screenRows(OPENING) - 1);
            for (int i = 0; i < InteracScreen.KEYS.size(); i++) {
                final String key = (i + 1) + InteracScreen.KEYS.get(i).text().resolve(language);
                assertEquals(i, InteracScreen.keyAt(foot.indexOf(key), language),
                        "each key is found where it is drawn: [" + foot + "]");
            }
            assertEquals(-1, InteracScreen.keyAt(WIDE - 1, language), "past them all there is no key");
        }
    }

    @Test
    void render_holdsUpOnANarrowGlassToo() {
        for (final String line : render(OPENING.on(40, TALL), 3)) {
            assertEquals(40, line.length(), "[" + line + "]");
        }
    }

    private static List<String> render(final InteracState state, final int rows) {
        return InteracScreen.render(state, data(state, rows), ITextLanguage.ENGLISH);
    }

    /* A list of so many rows, of which those on that state's glass are handed over, as the machine does. */
    private static InteracScreen.Data data(final InteracState state, final int rows) {
        final List<InteracScreen.Row> list = new ArrayList<>();
        for (int i = 0; i < rows; i++) {
            list.add(new InteracScreen.Row("Item " + i, String.valueOf(i * 10), Text.literal("storage-1")));
        }
        final int first = InteracScreen.firstShown(state);
        return new InteracScreen.Data(List.of(Text.literal("4f1c9b2e"), Text.literal("Mainframe ok")),
                list.subList(first, Math.min(rows, first + InteracScreen.bodyRows(state))), first, rows,
                state.selected(),
                List.of(new InteracScreen.Line(Text.literal("Cobblestone")),
                        new InteracScreen.Line(Text.literal("minecraft:cobblestone")),
                        new InteracScreen.Line(Text.literal("storage-1"), Text.literal("8,000"), true)),
                Text.EMPTY, Text.EMPTY);
    }

    private static boolean says(final List<String> screen, final String text) {
        return screen.stream().anyMatch(line -> line.contains(text));
    }

    private static ITextLanguage shipped(final String file) {
        final String json;
        try {
            json = Files.readString(Path.of("src/main/resources/assets/jsc/lang", file), StandardCharsets.UTF_8);
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
        return key -> {
            final Matcher found = Pattern.compile("\"" + Pattern.quote(key) + "\": \"([^\"]*)\"").matcher(json);
            return found.find() ? found.group(1) : null;
        };
    }
}
