/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.guide;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import dev.jstech.core.text.Text;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class GuideLayoutTest {

    private static final GuideStyle STYLE = new GuideStyle("", Map.of(), new GuideStyle.Pages(true, 166, 201, 10, 1),
            GuideStyle.Decor.binder(true), "", "", GuideStyle.Folios.CHAPTER_PAGE, "",
            new GuideStyle.Cover(GuideStyle.CoverKind.BINDER, true, false), GuideStyle.HoldBar.PLAIN);
    private static final GuideStyle DRAWINGS = new GuideStyle("", Map.of(),
            new GuideStyle.Pages(false, 340, 201, 15, 2), GuideStyle.Decor.drawing(), "", "",
            GuideStyle.Folios.DRAWING, "JI", new GuideStyle.Cover(GuideStyle.CoverKind.FOLDER, true, true),
            GuideStyle.HoldBar.HAZARD);
    /** A book made as a mission's documents were: boxed heads, headed notices, short figures, by section. */
    private static final GuideStyle MISSION = new GuideStyle("", Map.of(), new GuideStyle.Pages(true, 166, 201, 10, 1),
            GuideStyle.Decor.missionDocument(), "", "", GuideStyle.Folios.SECTION_PAGE, "",
            new GuideStyle.Cover(GuideStyle.CoverKind.BINDER, true, false), GuideStyle.HoldBar.PLAIN);
    private static final GuideManual MANUAL = new GuideManual("test:manual", "manual.title", List.of(), "", "",
            "test:style", List.of(GuideManual.EVERY_CHAPTER), List.of("about.one"), 0, "");
    /** A command as its mod would answer for it: what it is for, how it is typed, an option, an example, systems. */
    private static final GuideCommand DIR = new GuideCommand("dir", Text.literal("list the files in a folder"),
            Text.literal("[path] [/w]"), List.of(Text.literal("Lists what the folder holds.")),
            List.of(new GuideCommand.Option("/w", Text.literal("Names only."))),
            List.of(new GuideCommand.Example("dir C:\\GAMES", Text.literal("What the games folder holds."))),
            List.of(Text.literal("MC-DOS 6.22"), Text.literal("Frames 95")), List.of("copy", "tree"));
    /** Short heads for a table of properties, so its columns stand side by side at six pixels a letter. */
    private static final Map<String, String> HEADS = Map.of(GuideTexts.PROPERTY.key(), "Part",
            GuideTexts.VALUE.key(), "Value");

    @Test
    void lay_numbersChaptersSectionsAndEntries() {
        final GuideBook book = lay(contents());

        assertEquals("1.1", book.numbers().get("alpha:parts"));
        assertEquals("1.1.2", book.numbers().get("alpha:second"));
        assertEquals("2.1.1", book.numbers().get("beta:only"));
    }

    @Test
    void lay_startsEveryEntryOnAPageOfItsOwn() {
        final GuideBook book = lay(contents());

        final int first = book.pageOf("alpha:first").orElseThrow();
        final int second = book.pageOf("alpha:second").orElseThrow();
        assertNotEquals(first, second);
        final GuidePiece opening = book.pages().get(second).pieces().getFirst();
        assertTrue(opening instanceof GuidePiece.Text text && text.text().startsWith("1.1.2"),
                () -> "the entry's page opens with " + opening);
    }

    @Test
    void lay_runsALongParagraphOnToTheNextPage() {
        final String words = "word ".repeat(600);
        final GuideBook book = lay(new GuideContents(List.of(chapter("alpha", entry("alpha:long",
                new GuideBlock.Paragraph(words))))), new FixedText(Map.of("long.words", words)));

        final int start = book.pageOf("alpha:long").orElseThrow();
        assertTrue(book.pages().get(start + 1).chapter().equals("alpha"), "the paragraph runs on to a second page");
    }

    @Test
    void lay_placesNothingBelowTheFootOfAPage() {
        final String words = "word ".repeat(600);
        final GuideBook book = lay(new GuideContents(List.of(chapter("alpha", entry("alpha:long",
                new GuideBlock.Paragraph(words), table(30), new GuideBlock.Steps(List.of(words, words)))))),
                new FixedText(Map.of()));

        final int bottom = STYLE.pageHeight() - GuideLayout.FOOTER_ROOM;
        for (final GuideBook.Page page : book.pages()) {
            for (final GuidePiece piece : page.pieces()) {
                assertTrue(piece.y() <= bottom, () -> page.folio() + " has " + piece + " below " + bottom);
            }
        }
    }

    @Test
    void lay_numbersPagesWithinTheirChapter() {
        final GuideBook book = lay(contents());

        assertEquals("1-1", book.pages().get(book.pageOf("alpha").orElseThrow()).folio());
        assertEquals("2-1", book.pages().get(book.pageOf("beta").orElseThrow()).folio());
    }

    @Test
    void lay_numbersAChapterByItsPlaceInEachBook() {
        final List<GuideContents.Chapter> chapters = contents().chapters();
        final GuideBook second = lay(new GuideContents(List.of(chapters.get(1), chapters.get(0))));

        assertEquals("1-1", second.pages().get(second.pageOf("beta").orElseThrow()).folio(),
                "the chapter bound first in this book is its chapter 1");
        assertEquals("2-1", second.pages().get(second.pageOf("alpha").orElseThrow()).folio());
    }

    @Test
    void lay_numbersTheFrontMatterInRomanAndTheIndexAfterIt() {
        final GuideBook book = lay(contents());

        assertEquals("i", book.pages().getFirst().folio());
        assertEquals("ii", book.pages().get(1).folio());
        assertEquals("X-1", book.pages().get(book.indexAt()).folio());
        assertEquals(book.pages().size() - 1, book.indexAt());
    }

    @Test
    void lay_carriesALongAboutOnToAsManyPagesAsItNeeds() {
        final int words = 900;
        final GuideBook book = lay(contents(), new FixedText(Map.of("about.one", "about ".repeat(words).trim())));

        final int chapter = book.pageOf("alpha").orElseThrow();
        final List<GuideBook.Page> about = book.pages().subList(0, chapter).stream()
                .filter(page -> page.header().equals(GuideTexts.ABOUT.key())).toList();
        assertTrue(about.size() > 1, () -> "it goes on past its first page; got " + about.size());
        assertEquals(words, about.stream().flatMap(page -> page.pieces().stream())
                .filter(piece -> piece instanceof GuidePiece.Text text && text.size() == TextSize.BODY)
                .mapToInt(piece -> ((GuidePiece.Text) piece).text().split(" ").length).sum(),
                "every word of it is there");
        for (int i = 0; i < chapter; i++) {
            assertEquals(GuideLayout.roman(i + 1), book.pages().get(i).folio(), "the front matter counts on");
        }
        assertEquals(0, chapter % 2, "and the first chapter still opens on a left page");
        assertEquals("1-1", book.pages().get(chapter).folio());
    }

    @Test
    void lay_listsEntriesAndExplainedWordsInTheIndexAlphabetically() {
        final GuideBook book = lay(contents());

        final List<String> lines = book.index().stream().map(GuideBook.IndexLine::text).toList();
        final List<String> sorted = new ArrayList<>(lines);
        sorted.sort(String.CASE_INSENSITIVE_ORDER);
        assertEquals(sorted, lines);
        assertTrue(book.index().stream().anyMatch(line -> line.term() && line.text().equals("term.fe")));
        assertTrue(book.index().stream().anyMatch(line -> !line.term() && line.target().equals("beta:only")));
    }

    @Test
    void lay_numbersFiguresAndTablesWithinTheirChapter() {
        final GuideBook book = lay(contents());

        final List<String> labels = new ArrayList<>();
        for (final GuideBook.Page page : book.pages()) {
            for (final GuidePiece piece : page.pieces()) {
                if (piece instanceof GuidePiece.Text text && text.size() == TextSize.SMALL_BOLD
                        && (text.text().startsWith("jscore.guide.figure[")
                        || text.text().startsWith("jscore.guide.table["))) {
                    labels.add(text.text());
                }
            }
        }
        assertEquals(List.of("jscore.guide.figure[1-1]", "jscore.guide.figure[1-2]", "jscore.guide.table[1-1]",
                "jscore.guide.figure[2-1]"), labels);
    }

    @Test
    void lay_writesTheNumberOfEachEntryALinkLeadsTo() {
        final GuideBook book = lay(contents());

        final GuideBook.Page page = book.pages().get(book.pageOf("beta:only").orElseThrow());
        assertTrue(page.pieces().stream().anyMatch(piece -> piece instanceof GuidePiece.Text text
                && text.text().equals("1.1.2") && text.link().equals("alpha:second")), () -> "" + page.pieces());
    }

    @Test
    void lay_leadsTheContentsToEveryChapterAndSection() {
        final GuideBook book = lay(contents());

        final List<String> links = book.pages().get(book.contents()).pieces().stream()
                .filter(piece -> piece instanceof GuidePiece.Leader)
                .map(piece -> ((GuidePiece.Leader) piece).link()).toList();
        assertEquals(List.of("alpha", "alpha:parts", "beta", "beta:things", GuideLayout.GLOSSARY, ""), links);
    }

    @Test
    void lay_leavesAKindWithNoRecipesASentenceSayingSo() {
        final GuideBook book = lay(new GuideContents(List.of(chapter("alpha", entry("alpha:machine",
                new GuideBlock.Recipes("none:kind", ""))))), new FixedText(Map.of()));

        final GuideBook.Page page = book.pages().get(book.pageOf("alpha:machine").orElseThrow());
        assertTrue(page.pieces().stream().anyMatch(piece -> piece instanceof GuidePiece.Text text
                && text.text().equals(GuideTexts.NO_RECIPES.key())));
        assertFalse(page.pieces().stream().anyMatch(piece -> piece instanceof GuidePiece.Recipes));
    }

    @Test
    void lay_opensEveryChapterOnALeftPageLeavingAPageBlankBeforeIt() {
        final GuideBook book = lay(new GuideContents(List.of(chapter("alpha", entry("alpha:one",
                new GuideBlock.Paragraph("one.text"))), chapter("beta", entry("beta:two",
                new GuideBlock.Paragraph("two.text"))))));

        final int alpha = book.pageOf("alpha").orElseThrow();
        final int beta = book.pageOf("beta").orElseThrow();
        assertEquals(0, alpha % 2, "the first chapter opens on a left page");
        assertEquals(0, beta % 2, "the second chapter opens on a left page");
        assertTrue(book.pages().get(beta - 1).pieces().stream().anyMatch(piece -> piece instanceof GuidePiece.Text
                text && text.text().equals(GuideTexts.BLANK.key())), "the page before it says it is left blank");
    }

    @Test
    void lay_listsAChaptersSectionsAndTheirPagesOnItsOpeningSpread() {
        final GuideBook book = lay(contents());

        final GuideBook.Page facing = book.pages().get(book.pageOf("alpha").orElseThrow() + 1);
        final GuideBook.Page first = book.pages().get(book.pageOf("alpha:first").orElseThrow());
        assertEquals(GuideTexts.IN_THIS_CHAPTER.key(), facing.header());
        assertTrue(facing.pieces().stream().anyMatch(piece -> piece instanceof GuidePiece.Leader leader
                && leader.lead().equals("1.1") && leader.link().equals("alpha:parts")
                && leader.right().equals(first.folio())), () -> "" + facing.pieces());
    }

    @Test
    void lay_runsALongTitleOnInTheContentsTheChaptersOpeningAndTheIndexAndNeverCutsIt() {
        final String title = "a title long enough to run over more than one line";
        final GuideBook book = lay(contents(), new FixedText(Map.of("parts.title", title, "only.title", title)));

        final List<GuidePiece> contentsPage = book.pages().get(book.contents()).pieces();
        assertTrue(read(contentsPage).contains("1.1  " + title), () -> "every word in the contents: "
                + read(contentsPage));
        final List<GuidePiece> facing = book.pages().get(book.pageOf("alpha").orElseThrow() + 1).pieces();
        assertTrue(read(facing).contains("1.1 " + title), () -> "and on the chapter's opening: " + read(facing));
        final List<GuidePiece> index = book.pages().subList(book.indexAt(), book.pages().size()).stream()
                .flatMap(page -> page.pieces().stream()).toList();
        assertTrue(read(index).contains(title), () -> "and in the index: " + read(index));
        for (final List<GuidePiece> pieces : List.of(contentsPage, facing, index)) {
            assertFalse(read(pieces).contains("..."), "nothing is cut short");
            assertTrue(pieces.stream().anyMatch(piece -> piece instanceof GuidePiece.Leader leader
                    && title.endsWith(leader.left()) && !leader.right().isEmpty()),
                    "the page it leads to stands beside its last words");
        }
    }

    @Test
    void lay_carriesAHeadingOnWithTheTableItHeadsWhenTheTableMovesOn() {
        // Room enough under the filler for the heading and a few lines, not for the five rows, too few to part, that
        // move on whole.
        final GuideBook book = lay(new GuideContents(List.of(chapter("alpha", entry("alpha:t",
                new GuideBlock.Custom("mod:filler", 80, ""), new GuideBlock.Heading("table.heading"), table(5))))));

        final int first = book.pageOf("alpha:t").orElseThrow();
        assertFalse(book.pages().get(first).pieces().stream().anyMatch(piece -> piece instanceof GuidePiece.Text
                text && text.text().equalsIgnoreCase("table.heading")), "the heading is not left alone at the foot");
        final GuidePiece.Text heading = book.pages().get(first + 1).pieces().stream()
                .filter(piece -> piece instanceof GuidePiece.Text text
                        && text.text().equalsIgnoreCase("table.heading"))
                .map(piece -> (GuidePiece.Text) piece).findFirst().orElseThrow();
        assertEquals(GuideLayout.top(STYLE), heading.y(), "it heads its table at the top of the next page");
    }

    @Test
    void lay_partsATableRatherThanLeaveMoreThanHalfAPageEmpty() {
        final GuideBook book = lay(new GuideContents(List.of(chapter("alpha", entry("alpha:t",
                new GuideBlock.Custom("mod:filler", 30, ""), table(10))))));

        final GuideBook.Page first = book.pages().get(book.pageOf("alpha:t").orElseThrow());
        assertTrue(rules(first) >= 3, "the table starts under the filler, three rows at least, not on the next page");
    }

    @Test
    void lay_partsATableAtTheFootWhenThreeRowsFitHereAndThreeGoOn() {
        // Less than half the page is left, room for a few rows: the table starts here rather than leave it empty.
        final GuideBook book = lay(new GuideContents(List.of(chapter("alpha", entry("alpha:t",
                new GuideBlock.Custom("mod:filler", 40, ""), table(10))))), new FixedText(HEADS));

        final int first = book.pageOf("alpha:t").orElseThrow();
        assertTrue(rules(book.pages().get(first)) >= 3, "three rows at least stand under the filler");
        assertTrue(rules(book.pages().get(first + 1)) >= 3, "and three at least go on");
        assertTrue(read(book.pages().get(first + 1).pieces()).contains("continued"),
                () -> "the rest is captioned as the table continued: " + read(book.pages().get(first + 1).pieces()));
    }

    @Test
    void lay_letsTheTextAfterAShortTableFillTheRoomTheTableLeft() {
        final GuideBook book = lay(new GuideContents(List.of(chapter("alpha", entry("alpha:t",
                new GuideBlock.Custom("mod:filler", 110, ""), table(4), new GuideBlock.Paragraph("after.text"))))),
                new FixedText(Map.of("after.text", "Words after the table.")));

        final int first = book.pageOf("alpha:t").orElseThrow();
        final GuideBook.Page here = book.pages().get(first);
        assertEquals(0, rules(here), "four rows are too few to part: the table moves on whole");
        assertTrue(read(here.pieces()).contains("Words after the"),
                () -> "the words after it fill the room it left: " + read(here.pieces()));
        assertEquals("jscore.guide.table[1-1]", firstText(book.pages().get(first + 1)).text(),
                "the table opens the next page");
        assertEquals(GuideLayout.top(STYLE), firstText(book.pages().get(first + 1)).y());
    }

    @Test
    void lay_neverCutsTheTextAfterATableRoundIt() {
        final String after = "Words that run on after the table, line after line, too many for the room it left at "
                + "the foot of the page, so none of them stand there without the rest.";
        final GuideBook book = lay(new GuideContents(List.of(chapter("alpha", entry("alpha:t",
                new GuideBlock.Custom("mod:filler", 110, ""), table(4), new GuideBlock.Heading("after.heading"),
                new GuideBlock.Paragraph("after.text"))))), new FixedText(headed("after.text", after)));

        final int first = book.pageOf("alpha:t").orElseThrow();
        assertFalse(read(book.pages().get(first).pieces()).contains("Words that"),
                () -> "nothing of them stands before the table: " + read(book.pages().get(first).pieces()));
        final GuideBook.Page next = book.pages().get(first + 1);
        assertEquals("jscore.guide.table[1-1]", firstText(next).text(),
                "the table opens the next page, and no heading of what comes after it stands over it");
        assertTrue(read(next.pieces()).indexOf("table.caption") < read(next.pieces()).indexOf("after.heading"),
                () -> "then the heading and its words: " + read(next.pieces()));
    }

    /** Where much of the page would stand empty, the sentences that fit stand before the table, the rest after it. */
    @Test
    void lay_partsTheTextRoundATableOnlyBetweenTwoSentences() {
        final String after = "One short sentence here. " + "Then a long one that runs on and on over many lines, far "
                + "more of them than the room left at the foot of this page could ever hold in one piece, so all of it "
                + "goes after the table and no reader has to look for its end on the far side of anything at all.";
        final GuideBook book = lay(new GuideContents(List.of(chapter("alpha", entry("alpha:t",
                new GuideBlock.Custom("mod:filler", 70, ""), new GuideBlock.Custom("mod:tall", 90, ""),
                new GuideBlock.Paragraph("after.text"))))), new FixedText(Map.of("after.text", after)));

        final int first = book.pageOf("alpha:t").orElseThrow();
        final String here = read(book.pages().get(first).pieces());
        assertTrue(here.contains("sentence here.") && !here.contains("Then a"), () -> "the first page: " + here);
        assertTrue(read(book.pages().get(first + 1).pieces()).contains("Then a"), "the long one goes on after it");
    }

    @Test
    void lay_neverLeavesALineOfAParagraphAlone() {
        final String words = "Words that run on, line after line, to fill whatever room is left at the foot of it.";
        for (int filler = 60; filler <= 140; filler++) {
            final GuideBook book = lay(new GuideContents(List.of(chapter("alpha", entry("alpha:t",
                    new GuideBlock.Custom("mod:filler", filler, ""), new GuideBlock.Paragraph("one.text"))))),
                    new FixedText(Map.of("one.text", words)));
            final int first = book.pageOf("alpha:t").orElseThrow();
            final long here = body(book.pages().get(first));
            final long next = first + 1 < book.pages().size() ? body(book.pages().get(first + 1)) : 0;
            final int at = filler;
            assertTrue(here != 1 && next != 1, () -> here + " lines here and " + next + " there, under a filler of "
                    + at);
        }
    }

    @Test
    void lay_letsTwoTablesOneAfterTheOtherWaitTogether() {
        final GuideBook book = lay(new GuideContents(List.of(chapter("alpha", entry("alpha:t",
                new GuideBlock.Custom("mod:filler", 110, ""), table(2), table(2),
                new GuideBlock.Paragraph("after.text"))))), new FixedText(headed("after.text", "Words after both.")));

        final int first = book.pageOf("alpha:t").orElseThrow();
        assertTrue(read(book.pages().get(first).pieces()).contains("Words after both."),
                "the words after the two tables fill the room they left");
        final String next = read(book.pages().get(first + 1).pieces());
        assertTrue(next.indexOf("jscore.guide.table[1-1]") < next.indexOf("jscore.guide.table[1-2]"),
                () -> "and the two tables open the next page in their order: " + next);
    }

    @Test
    void lay_laysEveryTableOnceAndInItsOrderWhateverWaits() {
        final String words = "Words that run on, line after line, to fill whatever room a table left at the foot.";
        for (int filler = 60; filler <= 140; filler += 5) {
            final GuideBook book = lay(new GuideContents(List.of(chapter("alpha", entry("alpha:t",
                    new GuideBlock.Custom("mod:filler", filler, ""), new GuideBlock.Paragraph("one.text"), table(6),
                    new GuideBlock.Paragraph("two.text"), table(8), new GuideBlock.Paragraph("three.text"),
                    new GuideBlock.Define("term.word", "term.means"), new GuideBlock.Paragraph("four.text"))))),
                    new FixedText(Map.of("one.text", words, "two.text", words, "three.text", words,
                            "four.text", words)));
            // A table that parts says its number again over the rest of it, right after its own.
            final List<String> captions = new ArrayList<>();
            texts(book, "alpha:t").stream().map(GuidePiece.Text::text)
                    .filter(text -> text.startsWith("jscore.guide.table[")).forEach(text -> {
                        if (captions.isEmpty() || !captions.getLast().equals(text)) {
                            captions.add(text);
                        }
                    });
            final int at = filler;
            assertEquals(List.of("jscore.guide.table[1-1]", "jscore.guide.table[1-2]"), captions,
                    () -> "each table once, in its order, under a filler of " + at + ": " + captions);
        }
    }

    @Test
    void lay_keepsATableWithTheSentenceThatIntroducesIt() {
        final GuideBook book = lay(new GuideContents(List.of(chapter("alpha", entry("alpha:t",
                new GuideBlock.Custom("mod:filler", 110, ""), new GuideBlock.Paragraph("intro.text"), table(4),
                new GuideBlock.Paragraph("after.text"))))),
                new FixedText(Map.of("intro.text", "Its numbers:", "after.text", "Words after it.")));

        final GuideBook.Page here = book.pages().get(book.pageOf("alpha:t").orElseThrow());
        assertTrue(read(here.pieces()).contains("Its numbers:"));
        assertFalse(read(here.pieces()).contains("Words after it."),
                "a sentence that reads on into the table is never followed by what comes after it");
    }

    @Test
    void lay_writesTheTablesASentenceNamesAsTheirNumbers() {
        final GuideBook book = lay(new GuideContents(List.of(chapter("alpha", entry("alpha:t",
                new GuideBlock.Paragraph("before.text"), table(2), new GuideBlock.Paragraph("between.text"), table(2),
                new GuideBlock.Paragraph("after.text"))))), new FixedText(Map.of("jscore.guide.table_ref", "T",
                "before.text", "See {{table}}, {{table:+2}}.", "between.text", "{{table:-1}} or {{table}}.",
                "after.text", "As {{table:-2}}, {{table:-1}}.")));

        final String words = read(texts(book, "alpha:t").stream().map(GuidePiece.class::cast).toList());
        assertTrue(words.contains("See T[1-1], T[1-2]."), words);
        assertTrue(words.contains("T[1-1] or T[1-2]."), words);
        assertTrue(words.contains("As T[1-1], T[1-2]."), words);
    }

    @Test
    void lay_breaksAWordWiderThanTheLineWhereItsNameBreaks() {
        final GuideBook book = lay(new GuideContents(List.of(chapter("alpha", entry("alpha:t",
                new GuideBlock.Paragraph("long.text"))))), new FixedText(Map.of("long.text",
                "Turn on install_by_hand.gentoo_every_step in the config.")));

        final List<GuidePiece.Text> texts = texts(book, "alpha:t");
        final int right = STYLE.margin() + 146;
        assertTrue(texts.stream().allMatch(text -> text.x() + 6 * text.text().length() <= right),
                () -> "no line runs past the page: " + texts);
        assertTrue(String.join("", texts.stream().map(GuidePiece.Text::text).toList())
                .contains("install_by_hand.gentoo_every_step"), "every character of the name is still there");
    }

    @Test
    void pieces_breaksATypeAfterTheAngleBracketOfItsArguments() {
        final String word = "Action<NetworkEvent>)";
        final List<String> pieces = GuideLayout.pieces(word, 6 * 12, TextSize.CODE, new FixedText(Map.of()));

        assertEquals(List.of("Action<", "Network", "Event>)"), pieces);
        assertTrue(GuideLayout.breaksBefore(word, "Action<".length()), "a type breaks after its angle bracket");
    }

    @Test
    void lay_numbersDrawingsBySectionInHundreds() {
        final GuideBook book = drawings();

        assertEquals("JI-001", book.numbers().get("alpha:intro"));
        assertEquals("JI-101", book.numbers().get("alpha:press"));
        assertEquals("JI-102", book.numbers().get("alpha:mill"));
        assertEquals("JI-101", book.pages().get(book.pageOf("alpha:press").orElseThrow()).folio());
    }

    @Test
    void lay_opensASetOfDrawingsWithItsDrawingListAndNoIndex() {
        final GuideBook book = drawings();

        final GuideBook.Page list = book.pages().getFirst();
        assertEquals("JI-000", list.folio());
        assertEquals(GuideTexts.DRAWING_LIST.key(), list.title());
        for (final String target : List.of("alpha:intro", "alpha:press", "alpha:mill")) {
            assertTrue(list.pieces().stream().anyMatch(piece -> piece instanceof GuidePiece.Text text
                    && text.link().equals(target)), () -> "the list leads to " + target);
        }
        assertEquals(book.pages().size(), book.indexAt(), "a set of drawings has no index pages");
        assertFalse(book.index().isEmpty(), "but the search still has its index");
    }

    @Test
    void lay_countsTheSheetsOfEachDrawing() {
        final GuideBook book = drawings();

        final int press = book.pageOf("alpha:press").orElseThrow();
        assertEquals(1, book.pages().get(press).sheet());
        assertEquals(2, book.pages().get(press).sheets());
        assertEquals(2, book.pages().get(press + 1).sheet());
        assertEquals("JI-101", book.pages().get(press + 1).folio());
        assertEquals(1, book.pages().get(book.pageOf("alpha:mill").orElseThrow()).sheets());
    }

    @Test
    void lay_numbersASectionsDrawingsByItsLettersWhenItHasThem() {
        final GuideBook book = drawings("GN", "MC");

        assertEquals("JI-GN-001", book.numbers().get("alpha:intro"));
        assertEquals("JI-MC-001", book.numbers().get("alpha:press"));
        assertEquals("JI-MC-002", book.numbers().get("alpha:mill"));
        assertEquals("JI-GN-000", book.pages().getFirst().folio(), "the list is sheet zero of the first section");
    }

    @Test
    void lay_headsEachSectionsDrawingsWithItsTitleInTheList() {
        final GuideBook book = drawings();

        final List<GuidePiece> list = book.pages().getFirst().pieces();
        final GuidePiece.Text head = list.stream().filter(piece -> piece instanceof GuidePiece.Text text
                && text.text().equals("MACHINES.TITLE")).map(GuidePiece.Text.class::cast).findFirst().orElseThrow();
        final GuidePiece.Text press = list.stream().filter(piece -> piece instanceof GuidePiece.Text text
                && text.text().equals("press.title")).map(GuidePiece.Text.class::cast).findFirst().orElseThrow();
        assertEquals(GuideStyle.ACCENT, head.colour(), "a section's title stands out from its drawings");
        assertEquals("alpha:machines", head.link(), "and leads to its first drawing");
        assertTrue(head.y() < press.y(), "over its drawings");
    }

    @Test
    void lay_drawsAFigureMoreThanOneWayInOneRoomUnderItsSwitch() {
        final GuideBlock.Modes modes = new GuideBlock.Modes(List.of("way.one", "way.two"), List.of(
                new GuideBlock.Picture("a:short", "", "{}", 0, 40, "short.caption"),
                new GuideBlock.Picture("a:tall", "", "{}", 0, 60, "tall.caption")));
        final GuideBook book = lay(new GuideContents(List.of(chapter("alpha", entry("alpha:t", modes,
                new GuideBlock.Paragraph("after.text"), new GuideBlock.Figure("minecraft:stone", "next.caption"))))));

        final List<GuidePiece> pieces = book.pages().get(book.pageOf("alpha:t").orElseThrow()).pieces();
        final GuidePiece.Switch toggle = pieces.stream().filter(GuidePiece.Switch.class::isInstance)
                .map(GuidePiece.Switch.class::cast).findFirst().orElseThrow();
        assertEquals(List.of("way.one", "way.two"), toggle.labels());
        final List<GuidePiece.Way> ways = pieces.stream().filter(GuidePiece.Way.class::isInstance)
                .map(GuidePiece.Way.class::cast).filter(way -> way.piece() instanceof GuidePiece.Picture).toList();
        assertEquals(2, ways.size(), "each way's picture is there, marked with its way");
        assertEquals(ways.get(0).y(), ways.get(1).y(), "both ways stand where the first does");
        assertTrue(ways.get(0).y() >= toggle.y() + toggle.height(), "under the switch");
        assertTrue(ways.stream().allMatch(way -> way.group().equals(toggle.group())), "named by the switch");
        final GuidePiece.Text after = texts(book, "alpha:t").stream().filter(text -> text.text().equals("after.text"))
                .findFirst().orElseThrow();
        assertTrue(after.y() >= ways.get(1).y() + 60, "what follows comes after the tallest way: " + after.y());
        assertTrue(texts(book, "alpha:t").stream().anyMatch(text -> text.text().equals(GuideTexts.FIGURE.key()
                + "[1-2]")), "and the figure took one number, the next figure being the second");
    }

    @Test
    void lay_runsTextOnInTheSecondColumnAndKeepsItAboveTheTitleBlock() {
        final String words = "word ".repeat(300);
        final GuideBook book = GuideLayout.lay(MANUAL, DRAWINGS, new GuideContents(List.of(chapter("alpha",
                entry("alpha:long", new GuideBlock.Paragraph(words))))), new FixedText(Map.of()));

        final GuideBook.Page sheet = book.pages().get(book.pageOf("alpha:long").orElseThrow());
        final int second = GuideLayout.columnX(DRAWINGS, 1);
        assertTrue(sheet.pieces().stream().anyMatch(piece -> piece.x() == second), "the text runs on in column 2");
        for (final GuidePiece piece : sheet.pieces()) {
            final int bottom = GuideLayout.bottom(DRAWINGS, piece.x() >= second ? 1 : 0);
            assertTrue(piece.y() <= bottom, () -> piece + " stands below " + bottom);
        }
        assertTrue(GuideLayout.bottom(DRAWINGS, 1) < GuideLayout.bottom(DRAWINGS, 0),
                "the column over the title block ends above it");
    }

    @Test
    void lay_writesADrawingsHeadingsInCapitalsAndItsStepsWithPlainNumbers() {
        final GuideBook book = GuideLayout.lay(MANUAL, DRAWINGS, new GuideContents(List.of(chapter("alpha",
                entry("alpha:one", new GuideBlock.Heading("what"), new GuideBlock.Steps(List.of("a", "b")))))),
                new FixedText(Map.of()));

        final List<String> words = book.pages().get(book.pageOf("alpha:one").orElseThrow()).pieces().stream()
                .filter(piece -> piece instanceof GuidePiece.Text).map(piece -> ((GuidePiece.Text) piece).text())
                .toList();
        assertEquals(List.of("WHAT", "1", "a", "2", "b"), words);
    }

    @Test
    void lay_putsThePlateOfAnEntrysItemsUnderItsTitle() {
        final GuideEntry pressed = new GuideEntry("alpha:press", "alpha:section", 0, "press.title", "",
                List.of("alpha:press_block"), List.of("alpha:gear", "alpha:plate"),
                List.of(new GuideBlock.Paragraph("press.text")));
        final GuideBook book = GuideLayout.lay(MANUAL, STYLE, new GuideContents(List.of(chapter("alpha", pressed))),
                new FixedText(Map.of()));

        final List<GuidePiece> pieces = book.pages().get(book.pageOf("alpha:press").orElseThrow()).pieces();
        final GuidePiece.Plate plate = pieces.stream().filter(piece -> piece instanceof GuidePiece.Plate)
                .map(piece -> (GuidePiece.Plate) piece).findFirst().orElseThrow();
        assertEquals(List.of("alpha:gear", "alpha:plate"), plate.items(), "the plate shows what the entry names");
        assertEquals("alpha:press", plate.entry());
        final GuidePiece.Text words = pieces.stream().filter(piece -> piece instanceof GuidePiece.Text text
                && text.text().equals("press.text")).map(piece -> (GuidePiece.Text) piece).findFirst().orElseThrow();
        assertTrue(words.y() >= plate.y() + GuideLayout.PLATE_HEIGHT, "the text starts under the plate");
    }

    @Test
    void lay_showsNoPlateOnADrawingNorForAnEntryWithNoItems() {
        final GuideEntry pressed = new GuideEntry("alpha:press", "alpha:section", 0, "press.title", "",
                List.of("alpha:press_block"), List.of(new GuideBlock.Paragraph("press.text")));
        final GuideContents contents = new GuideContents(List.of(chapter("alpha", pressed)));

        assertTrue(GuideLayout.lay(MANUAL, DRAWINGS, contents, new FixedText(Map.of())).pages().stream()
                .flatMap(page -> page.pieces().stream()).noneMatch(piece -> piece instanceof GuidePiece.Plate),
                "a drawing shows its machine in its views instead");
        assertTrue(lay(contents()).pages().stream().flatMap(page -> page.pieces().stream())
                .noneMatch(piece -> piece instanceof GuidePiece.Plate), "an entry with no items has no plate");
    }

    @Test
    void lay_countsAPictureWithTheFigures() {
        final GuideBook book = GuideLayout.lay(MANUAL, STYLE, new GuideContents(List.of(chapter("alpha", entry(
                "alpha:one", new GuideBlock.Figure("minecraft:stone", "one.figure"),
                new GuideBlock.Picture("", "alpha:screen", "{}", 0, 40, "one.picture"))))),
                new FixedText(Map.of()));

        final List<GuidePiece> pieces = book.pages().stream().flatMap(page -> page.pieces().stream()).toList();
        final GuidePiece.Picture picture = pieces.stream().filter(piece -> piece instanceof GuidePiece.Picture)
                .map(piece -> (GuidePiece.Picture) piece).findFirst().orElseThrow();
        assertEquals("alpha:screen", picture.drawing());
        assertEquals(40, picture.height());
        assertTrue(pieces.stream().anyMatch(piece -> piece instanceof GuidePiece.Text text
                && text.text().equals("jscore.guide.figure[1-2]")), "the picture is the chapter's second figure");
    }

    @Test
    void lay_drawsALinkInASentenceInTheLinksColourWithItsNumber() {
        final FixedText text = new FixedText(Map.of("first.text", "read [the second](alpha:second), then go"));
        final GuideBook book = lay(contents(), text);

        final List<GuidePiece.Text> words = book.pages().get(book.pageOf("alpha:first").orElseThrow()).pieces()
                .stream().filter(piece -> piece instanceof GuidePiece.Text).map(piece -> (GuidePiece.Text) piece)
                .toList();
        final GuidePiece.Text link = words.stream().filter(piece -> piece.link().equals("alpha:second")).findFirst()
                .orElseThrow();
        assertEquals("the second (1.1.2)", link.text(), "the link reads its words and the number it leads to");
        assertEquals(GuideStyle.LINK, link.colour());
        final GuidePiece.Text before = words.stream().filter(piece -> piece.text().equals("read ")).findFirst()
                .orElseThrow();
        assertEquals(before.x() + 6 * "read ".length(), link.x(), "the link goes on where the words before it end");
    }

    @Test
    void lay_namesTheBookHoldingALinksTargetThisManualDoesNot() {
        final FixedText text = new FixedText(Map.of("first.text", "read [the mill](gamma:mill) now"),
                Map.of("gamma:mill", "Mill Book"));
        final GuideBook book = lay(contents(), text);

        /*
         * The link is long enough to run over lines, its last word wider than a line and so broken where its
         * underscore is; its pieces read on from one to the next, whatever lines they part at.
         */
        final List<GuidePiece.Text> link = book.pages().get(book.pageOf("alpha:first").orElseThrow()).pieces()
                .stream().filter(piece -> piece instanceof GuidePiece.Text candidate
                        && candidate.link().equals("gamma:mill")).map(piece -> (GuidePiece.Text) piece).toList();
        assertEquals("themill(jscore.guide.in_book[MillBook])",
                String.join("", link.stream().map(GuidePiece.Text::text).toList()).replace(" ", ""),
                "the link names the book it opens");
        assertTrue(link.stream().allMatch(piece -> piece.colour().equals(GuideStyle.LINK)));
    }

    @Test
    void lay_keepsALinksNumberAndTheCommaAfterItOnOneLine() {
        final FixedText text = new FixedText(Map.of("first.text", "aaaaaaaaaaaaaaaaaa [](alpha:second), b"));
        final GuideBook book = lay(contents(), text);

        final GuidePiece.Text link = book.pages().get(book.pageOf("alpha:first").orElseThrow()).pieces().stream()
                .filter(piece -> piece instanceof GuidePiece.Text candidate && candidate.link().equals("alpha:second"))
                .map(piece -> (GuidePiece.Text) piece).findFirst().orElseThrow();
        assertEquals("1.1.2", link.text(), "a link with no words reads its number");
        assertTrue(book.pages().get(book.pageOf("alpha:first").orElseThrow()).pieces().stream()
                .anyMatch(piece -> piece instanceof GuidePiece.Text plain && plain.text().startsWith(",")
                        && plain.y() == link.y()), "the comma stays on the link's line");
    }

    @Test
    void lay_foldsAReferenceToALongTitleInsideItsColumn() {
        final String title = "The fab, from the ore to a whole computer";
        final GuideBook book = lay(new GuideContents(List.of(chapter("alpha", entry("alpha:one",
                new GuideBlock.SeeAlso(List.of("gamma:bench", "gamma:fab")))))),
                new FixedText(Map.of(), Map.of("title of gamma:bench", "The bench", "title of gamma:fab", title)));

        final List<GuidePiece.Text> words = book.pages().get(book.pageOf("alpha:one").orElseThrow()).pieces().stream()
                .filter(piece -> piece instanceof GuidePiece.Text).map(piece -> (GuidePiece.Text) piece).toList();
        final List<GuidePiece.Text> link = words.stream().filter(piece -> piece.link().equals("gamma:fab")).toList();
        assertEquals(title, String.join(" ", link.stream().map(GuidePiece.Text::text).toList()));
        assertTrue(link.size() > 1, "a title longer than the column takes more than one line");
        final int right = GuideLayout.columnX(STYLE, 0) + GuideLayout.columnWidth(STYLE);
        assertTrue(link.stream().allMatch(piece -> piece.x() + 6 * piece.text().length() <= right),
                () -> "no line of it runs past " + right + ": " + link);
    }

    @Test
    void lay_cutsASpecialBlockTallerThanThePageToThePage() {
        final GuideEntry tall = entry("alpha:tall", new GuideBlock.Custom("test:thing", 5000, "{}"));
        final GuideBook book = lay(new GuideContents(List.of(chapter("alpha", tall))));

        final GuidePiece.Custom custom = book.pages().stream().flatMap(page -> page.pieces().stream())
                .filter(piece -> piece instanceof GuidePiece.Custom).map(piece -> (GuidePiece.Custom) piece)
                .findFirst().orElseThrow();
        assertTrue(custom.height() < 201, "the block is cut to the text area, not left at 5000");
        assertTrue(custom.y() + custom.height() <= 201, "the block ends before the page foot");
    }

    @Test
    void lay_wrapsATableCellBetweenWordsOnly() {
        final String sentence = "Shows the folder you are in, or moves to another folder you name after it.";
        final GuideBook book = lay(new GuideContents(List.of(chapter("alpha", entry("alpha:t", commands(
                List.of("cd", sentence)))))));

        final List<String> lines = texts(book, "alpha:t").stream().filter(text -> text.size() == TextSize.SMALL
                && !text.text().startsWith("table")).map(GuidePiece.Text::text).toList();
        final List<String> words = List.of(sentence.split(" "));
        for (final String line : lines) {
            for (final String word : line.split(" ")) {
                assertTrue(words.contains(word), () -> "'" + word + "' is not a whole word of the cell");
            }
        }
        assertTrue(lines.size() > 1, "the cell wraps");
        assertEquals(sentence, String.join(" ", lines));
    }

    @Test
    void lay_writesAColumnOfDataInTheCodeFontOnTheWordsBaseline() {
        final GuideBook book = lay(new GuideContents(List.of(chapter("alpha", entry("alpha:t", commands(
                List.of("dir", "Lists files.")))))));

        final List<GuidePiece.Text> texts = texts(book, "alpha:t");
        final GuidePiece.Text command = texts.stream().filter(text -> text.text().equals("dir")).findFirst()
                .orElseThrow();
        final GuidePiece.Text words = texts.stream().filter(text -> text.text().equals("Lists files.")).findFirst()
                .orElseThrow();
        assertEquals(TextSize.CODE, command.size());
        assertEquals(TextSize.SMALL, words.size());
        assertEquals(words.y() - GuideTable.CODE_RISE, command.y(), "code stands higher, on the words' baseline");
        assertTrue(command.x() < words.x(), "the columns stand side by side");
    }

    @Test
    void lay_stacksATableWhoseColumnsCannotStandSideBySide() {
        final GuideBlock.Table errors = new GuideBlock.Table("errors.caption",
                List.of("Code", "Message", "Means", "Fix"), List.of(new GuideBlock.TableRow(List.of(
                        new GuideBlock.GuideValue.Literal("S1001"),
                        new GuideBlock.GuideValue.Words("unterminated string"),
                        new GuideBlock.GuideValue.Words("A string was opened with a quote and the line ended."),
                        new GuideBlock.GuideValue.Words("Close the string with a quote on the same line.")))));
        final GuideBook book = lay(new GuideContents(List.of(chapter("alpha", entry("alpha:t", errors)))));

        final List<GuidePiece.Text> texts = texts(book, "alpha:t");
        assertFalse(book.pages().get(book.pageOf("alpha:t").orElseThrow()).pieces().stream()
                .anyMatch(piece -> piece instanceof GuidePiece.Box), "a stacked table has no head band");
        final GuidePiece.Text code = texts.stream().filter(text -> text.text().equals("S1001")).findFirst()
                .orElseThrow();
        assertEquals(GuideStyle.HEADING, code.colour(), "each row opens with its first cell, in the heading's colour");
        final GuidePiece.Text means = texts.stream().filter(text -> text.text().equals("Means")).findFirst()
                .orElseThrow();
        assertEquals(TextSize.SMALL_BOLD, means.size());
        assertEquals(GuideStyle.FAINT, means.colour());
        assertTrue(texts.stream().anyMatch(text -> text.y() == means.y() && text.x() > means.x()
                && text.text().startsWith("A string")), "the cell stands beside its column's head");
        assertTrue(means.x() > code.x() && means.y() > code.y(), "set in under the row's name");
        final GuidePiece.Text message = texts.stream().filter(text -> text.text().equals("Message")).findFirst()
                .orElseThrow();
        assertEquals(means.x(), message.x(), "every cell after the name says its head, the first of them too");
        assertEquals(1, texts.stream().filter(text -> text.y() < message.y() && text.y() >= code.y()).count(),
                "the name has its line to itself");
    }

    @Test
    void lay_setsShortCellsInColumnsUnderANameTooLongToStandBesideThem() {
        final List<GuideBlock.TableRow> supplies = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            supplies.add(new GuideBlock.TableRow(List.of(new GuideBlock.GuideValue.Words("ServerSupply 33000T"),
                    new GuideBlock.GuideValue.Words("Era" + i), new GuideBlock.GuideValue.Words("200 W"),
                    new GuideBlock.GuideValue.Words("80%"))));
        }
        final GuideBook book = lay(new GuideContents(List.of(chapter("alpha", entry("alpha:t",
                new GuideBlock.Table("t.caption", List.of("Supply", "Era", "Power", "Gives"), supplies))))));

        final List<GuidePiece.Text> texts = texts(book, "alpha:t");
        final GuidePiece.Text name = texts.stream().filter(text -> text.text().equals("ServerSupply 33000T"))
                .findFirst().orElseThrow();
        final GuidePiece.Text era = texts.stream().filter(text -> text.text().equals("Era0")).findFirst()
                .orElseThrow();
        assertEquals(GuideStyle.HEADING, name.colour());
        assertEquals(name.y() + TextSize.SMALL.lineHeight(), era.y(), "the cells stand right under the name");
        assertTrue(texts.stream().anyMatch(text -> text.y() == era.y() && text.text().equals("80%")),
                "beside one another");
        assertEquals(1, texts.stream().filter(text -> text.text().equals("Power")).count(),
                "their heads are said once, over them all");
    }

    @Test
    void lay_runsAHeadIntoLongWordsRatherThanLeaveThemHalfTheTable() {
        final String means = "The program asked for a page of the memory and none was free, so it stopped there.";
        final String fix = "Close another program, or give the computer more memory than it has now, and start it"
                + " again from the beginning.";
        final GuideBook book = lay(new GuideContents(List.of(chapter("alpha", entry("alpha:t", new GuideBlock.Table(
                "errors.caption", List.of("Code", "Said by the kernel", "What to do", "Where"),
                List.of(new GuideBlock.TableRow(List.of(new GuideBlock.GuideValue.Literal("S1001"),
                        new GuideBlock.GuideValue.Words(means), new GuideBlock.GuideValue.Words(fix),
                        new GuideBlock.GuideValue.Words("everywhere/on/the/computer"))))))))));

        final List<GuidePiece.Text> texts = texts(book, "alpha:t");
        final GuidePiece.Text head = texts.stream().filter(text -> text.text().equals("What to do")).findFirst()
                .orElseThrow();
        assertTrue(texts.stream().anyMatch(text -> text.y() == head.y() && text.x() > head.x()
                && fix.startsWith(text.text())), "its words begin beside the head");
        assertTrue(texts.stream().anyMatch(text -> text.y() == head.y() + TextSize.SMALL.lineHeight()
                && text.x() == head.x()), "and go on under it");
    }

    @Test
    void lay_givesAColumnOfNamesTheRoomAColumnOfNumbersDoesNotUse() {
        final List<GuideBlock.TableRow> rows = List.of(printer("Pakard C4280", 100), printer("Pakard P1102", 70),
                printer("Epsilon ET-27", 110));
        final GuideBook book = lay(new GuideContents(List.of(chapter("alpha", entry("alpha:t",
                new GuideBlock.Table("t.caption", List.of("Printer", "Ticks for a page"), rows))))));

        final List<GuidePiece> pieces = book.pages().get(book.pageOf("alpha:t").orElseThrow()).pieces();
        final List<Integer> rules = pieces.stream().filter(piece -> piece instanceof GuidePiece.Rule)
                .map(GuidePiece::y).sorted().toList();
        assertEquals(rules.get(1) - rules.get(0), rules.get(2) - rules.get(1));
        assertTrue(rules.get(1) - rules.get(0) < 2 * TextSize.SMALL.lineHeight() + 7, "each name on one line: "
                + read(pieces));
    }

    @Test
    void lay_neverLeavesAHeadingAPageOfItsOwn() {
        for (int rows = 1; rows <= 12; rows++) {
            for (int filler = 1; filler <= 160; filler += 7) {
                final GuideBook book = lay(new GuideContents(List.of(chapter("alpha", entry("alpha:t",
                        new GuideBlock.Custom("mod:filler", filler, ""), new GuideBlock.Heading("t.heading"),
                        table(rows))))), new FixedText(HEADS));
                final int count = rows;
                final int at = filler;
                for (final GuideBook.Page page : book.pages()) {
                    final List<GuidePiece> body = page.pieces().stream().filter(piece -> piece.y() >= GuideLayout
                            .top(STYLE) && piece.y() < GuideLayout.bottom(STYLE, 0)).toList();
                    assertFalse(!body.isEmpty() && body.stream().allMatch(piece -> piece instanceof GuidePiece.Text text
                                    && text.text().equals("t.heading")),
                            () -> "the heading stands alone, over " + count + " rows under a filler of " + at);
                }
            }
        }
    }

    @Test
    void lay_partsAStackedRowBetweenTwoOfItsCells() {
        final List<GuideBlock.TableRow> rows = new ArrayList<>();
        final List<String> heads = List.of("Code", "Message", "Means", "Fix");
        for (int i = 0; i < 4; i++) {
            rows.add(new GuideBlock.TableRow(List.of(new GuideBlock.GuideValue.Literal("S100" + i),
                    new GuideBlock.GuideValue.Words("unterminated string"),
                    new GuideBlock.GuideValue.Words("A string was opened with a quote and the line ended."),
                    new GuideBlock.GuideValue.Words("Close the string with a quote on the same line."))));
        }
        for (int filler = 1; filler <= 120; filler += 3) {
            final GuideBook book = lay(new GuideContents(List.of(chapter("alpha", entry("alpha:t",
                    new GuideBlock.Custom("mod:filler", filler, ""), new GuideBlock.Table("t.caption", heads,
                            rows))))));
            for (final GuideBook.Page page : book.pages()) {
                final List<GuidePiece.Text> texts = page.pieces().stream()
                        .filter(piece -> piece instanceof GuidePiece.Text).map(piece -> (GuidePiece.Text) piece)
                        .toList();
                final int caption = texts.stream().filter(text -> text.text().contains("continued"))
                        .mapToInt(GuidePiece.Text::y).max().orElse(Integer.MAX_VALUE);
                final int top = texts.stream().mapToInt(GuidePiece.Text::y).filter(y -> y > caption).min().orElse(0);
                final int at = filler;
                assertTrue(top == 0 || texts.stream().filter(text -> text.y() == top)
                                .anyMatch(text -> heads.contains(text.text())
                                        || text.colour().equals(GuideStyle.HEADING)),
                        () -> "the part that goes on opens with a row's name or a cell's head, under a filler of "
                                + at + ": " + read(page.pieces()));
            }
        }
    }

    @Test
    void lay_setsATablesWordsAsFarFromTheRuleOverThemAsFromTheOneUnder() {
        final GuideBook book = lay(new GuideContents(List.of(chapter("alpha", entry("alpha:t", table(4))))),
                new FixedText(HEADS));

        final List<GuidePiece> pieces = book.pages().get(book.pageOf("alpha:t").orElseThrow()).pieces();
        final List<Integer> rules = pieces.stream().filter(piece -> piece instanceof GuidePiece.Rule)
                .map(GuidePiece::y).sorted().toList();
        final int over = pieces.stream().filter(piece -> piece instanceof GuidePiece.Text text
                && text.text().equals("row1")).mapToInt(GuidePiece::y).findFirst().orElseThrow() - rules.get(0) - 1;
        // Small letters stand on the sixth dot of their line.
        final int under = rules.get(1) - (rules.get(0) + 1 + over + 6);
        assertTrue(over >= 4 && Math.abs(over - under) <= 1, over + " dots over the words and " + under + " under");
    }

    @Test
    void lay_breaksALongNameOfCodeAfterItsDotRatherThanStackTheTable() {
        // Whole, the name leaves the words beside it no room; broken after its dot, both columns stand side by side.
        final GuideBook book = lay(new GuideContents(List.of(chapter("alpha", entry("alpha:t", commands(
                List.of("CraftRouter.Named(name)", "The router with that name, or null when there is none.")))))));

        assertTrue(book.pages().get(book.pageOf("alpha:t").orElseThrow()).pieces().stream()
                .anyMatch(piece -> piece instanceof GuidePiece.Box), "the columns stand side by side under their head");
        final List<String> code = texts(book, "alpha:t").stream().filter(text -> text.size() == TextSize.CODE)
                .map(GuidePiece.Text::text).toList();
        assertEquals(List.of("CraftRouter.", "Named(name)"), code, "the name breaks after its dot, its words whole");
    }

    @Test
    void lay_keepsATableStackedWhenBreakingItsCodeLeavesItsWordsTooNarrow() {
        // Broken after its dot, the name would leave its words a column of about seven letters: they read better stacked.
        final GuideBlock.Table members = new GuideBlock.Table("members.caption", List.of("Member", "What it gives",
                "Held"), List.of(new GuideBlock.TableRow(List.of(
                        new GuideBlock.GuideValue.Literal("CraftRouter.Named(name)"),
                        new GuideBlock.GuideValue.Words("The router with that name, or null when there is none."),
                        new GuideBlock.GuideValue.Words("Yes or no")))));
        final GuideBook book = lay(new GuideContents(List.of(chapter("alpha", entry("alpha:t", members)))));

        assertFalse(book.pages().get(book.pageOf("alpha:t").orElseThrow()).pieces().stream()
                .anyMatch(piece -> piece instanceof GuidePiece.Box), "the rows stay stacked, with no head band");
    }

    @Test
    void wrap_breaksAPathOrCodeWhereItBreaksRatherThanBetweenTwoLetters() {
        // Six pixels a character: a line of 12 characters.
        final List<String> path = GuideLayout.wrap("/usr/ports/sysutils/screenfetch", 72, TextSize.CODE,
                new FixedText(Map.of()));
        assertEquals(List.of("/usr/ports/", "sysutils/", "screenfetch"), path);
        assertEquals(List.of("Statement", "Starting"), GuideLayout.wrap("StatementStarting", 60, TextSize.CODE,
                new FixedText(Map.of())), "a name in two words breaks before its capital");
        assertEquals(List.of("abcdefghij", "klm"), GuideLayout.wrap("abcdefghijklm", 60, TextSize.CODE,
                new FixedText(Map.of())), "and a word with nowhere to break is cut where the line ends");
    }

    @Test
    void lay_movesATableThatFitsOnAPageOnWhole() {
        final GuideBook book = lay(new GuideContents(List.of(chapter("alpha", entry("alpha:t",
                new GuideBlock.Custom("mod:filler", 100, ""), table(5))))), new FixedText(HEADS));

        final int first = book.pageOf("alpha:t").orElseThrow();
        assertEquals(0, rules(book.pages().get(first)), "the room under the filler is too little for the table");
        assertEquals(5, rules(book.pages().get(first + 1)), "so all of it stands on the next page");
    }

    @Test
    void lay_leavesAtLeastThreeRowsOnEachSideOfWhereATableParts() {
        final GuideBook book = lay(new GuideContents(List.of(chapter("alpha", entry("alpha:t", table(11))))),
                new FixedText(HEADS));

        final int first = book.pageOf("alpha:t").orElseThrow();
        final GuideBook.Page next = book.pages().get(first + 1);
        assertTrue(rules(book.pages().get(first)) >= 3 && rules(next) >= 3, () -> rules(book.pages().get(first))
                + " rows here and " + rules(next) + " there");
        assertEquals(11, rules(book.pages().get(first)) + rules(next), "every row once");
        assertTrue(next.pieces().stream().anyMatch(piece -> piece instanceof GuidePiece.Box),
                "the head is said again over the part that runs on");
        // The caption's key stands for its words here, too long for a line, so it is broken after one of its dots.
        assertTrue(next.pieces().stream().filter(piece -> piece instanceof GuidePiece.Text)
                .map(piece -> ((GuidePiece.Text) piece).text()).reduce("", String::concat)
                .contains("jscore.guide.table_continued"), "and the caption, continued");
    }

    @Test
    void lay_cutsATableRowTallerThanAPageBetweenItsLines() {
        final String words = "word ".repeat(600).strip();
        final GuideBook book = lay(new GuideContents(List.of(chapter("alpha", entry("alpha:t", commands(
                List.of("x", words)))))));

        final int bottom = STYLE.pageHeight() - GuideLayout.FOOTER_ROOM;
        final List<GuidePiece.Text> lines = new ArrayList<>();
        int pages = 0;
        for (final GuideBook.Page page : book.pages()) {
            boolean holds = false;
            for (final GuidePiece piece : page.pieces()) {
                assertTrue(piece.y() <= bottom, () -> page.folio() + " has " + piece + " below " + bottom);
                if (piece instanceof GuidePiece.Text text && text.text().startsWith("word")) {
                    lines.add(text);
                    holds = true;
                }
            }
            pages += holds ? 1 : 0;
        }
        assertTrue(pages > 1, "the row runs on over pages");
        assertEquals(words, String.join(" ", lines.stream().map(GuidePiece.Text::text).toList()),
                "every word is still there, in order");
    }

    @Test
    void lay_readsATablesRowsFromItsSourceAsItIsLaidOut() {
        final GuideBlock.Table read = new GuideBlock.Table("table.caption", List.of("Era", "Reach"), List.of(),
                "alpha:reach");
        final GuideBook book = lay(new GuideContents(List.of(chapter("alpha", entry("alpha:t", read)))),
                new FixedText(Map.of(), Map.of(), Map.of("alpha:reach", List.of(
                        new GuideBlock.TableRow(List.of(new GuideBlock.GuideValue.Words("Vintage"),
                                new GuideBlock.GuideValue.Amount(16, "m"))),
                        new GuideBlock.TableRow(List.of(new GuideBlock.GuideValue.Words("Legacy"),
                                new GuideBlock.GuideValue.Amount(32, "m")))))));

        final List<String> words = texts(book, "alpha:t").stream().map(GuidePiece.Text::text).toList();
        assertTrue(words.containsAll(List.of("Vintage", "16 m", "Legacy", "32 m")), () -> "" + words);
        assertEquals(2, rules(book.pages().get(book.pageOf("alpha:t").orElseThrow())));
    }

    @Test
    void lay_numbersAListingAndRunsALongOneOnUnderItsStripAgain() {
        final List<String> lines = new ArrayList<>();
        for (int i = 0; i < 40; i++) {
            lines.add("line " + i + ";");
        }
        final GuideBook book = lay(new GuideContents(List.of(chapter("alpha", entry("alpha:t",
                new GuideBlock.Listing("Long.sgs", "", lines))))));

        final List<GuidePiece.Listing> parts = book.pages().stream().flatMap(page -> page.pieces().stream())
                .filter(piece -> piece instanceof GuidePiece.Listing).map(piece -> (GuidePiece.Listing) piece)
                .toList();
        assertTrue(parts.size() > 1, "forty lines run on past a page");
        assertEquals("jscore.guide.listing[1-1]", parts.getFirst().label());
        assertEquals("Long.sgs", parts.getFirst().name());
        assertEquals("jscore.guide.table_continued[]", parts.get(1).name(),
                "the strip says it goes on, leaving the name to its label where both do not fit beside Copy");
        assertEquals("sgs", parts.getFirst().language(), "the file's extension names its language");
        final List<String> numbers = texts(book, "alpha:t").stream().filter(text -> text.size() == TextSize.CODE
                && text.colour().equals(GuideStyle.FAINT)).map(GuidePiece.Text::text).toList();
        assertEquals(40, numbers.size(), "every line is numbered once");
    }

    /** A listing a row or two too long for the half page left starts there, and takes three rows at least with it. */
    @Test
    void lay_startsAListingThatHardlyMissesTheRoomLeftInHalfAPage() {
        final int bottom = STYLE.pageHeight() - GuideLayout.FOOTER_ROOM;
        for (int rows = 8; rows <= 24; rows++) {
            final List<String> lines = new ArrayList<>();
            for (int i = 0; i < rows; i++) {
                lines.add("line " + i + ";");
            }
            final GuideBook book = lay(new GuideContents(List.of(chapter("alpha", entry("alpha:t",
                    new GuideBlock.Listing("First.sgs", "", List.of("a;", "b;", "c;", "d;")),
                    new GuideBlock.Listing("Second.sgs", "", lines))))));
            final GuideBook.Page page = book.pages().get(book.pageOf("alpha:t").orElseThrow());
            final List<GuidePiece.Listing> here = page.pieces().stream()
                    .filter(piece -> piece instanceof GuidePiece.Listing).map(piece -> (GuidePiece.Listing) piece)
                    .toList();
            final GuidePiece.Listing first = here.getFirst();
            assertTrue(bottom - first.y() - first.height() > (bottom - GuideLayout.top(STYLE)) / 2,
                    "the first leaves half the page for the second");
            final int length = rows;
            assertEquals(2, here.size(), () -> length + " rows leave more than half the page empty");
        }
    }

    @Test
    void lay_runsALongSessionOnWithNoPartOverThePagesFoot() {
        final List<GuideBlock.SessionLine> session = new ArrayList<>();
        for (int i = 0; i < 80; i++) {
            session.add(new GuideBlock.SessionLine("$ ", "echo " + i, true));
        }
        final int bottom = STYLE.pageHeight() - GuideLayout.FOOTER_ROOM;
        // Whatever stands before it, the session's first part starts where some of its rows fit.
        for (int filler = 1; filler <= 30; filler++) {
            final List<String> lines = new ArrayList<>();
            for (int i = 0; i < filler; i++) {
                lines.add("line " + i + ";");
            }
            final GuideBook book = lay(new GuideContents(List.of(chapter("alpha", entry("alpha:t",
                    new GuideBlock.Listing("Fill.sgs", "", lines),
                    new GuideBlock.Session("mymod:guide/terminal/dos", "Shell", session))))));
            for (final GuideBook.Page page : book.pages()) {
                for (final GuidePiece piece : page.pieces()) {
                    if (piece instanceof GuidePiece.Session part) {
                        final int before = filler;
                        assertTrue(part.y() + part.height() <= bottom, () -> "after " + before + " lines, "
                                + page.folio() + " has a part of the session down to " + (part.y() + part.height())
                                + ", below " + bottom);
                    }
                }
            }
        }
    }

    @Test
    void lay_drawsAKeyInASentenceAsOnePieceNeverBroken() {
        final FixedText text = new FixedText(Map.of("first.text", "to scroll, press [[Page Up]] or [[Page Down]] now"));
        final GuideBook book = lay(contents(), text);

        final List<GuidePiece.Key> keys = book.pages().get(book.pageOf("alpha:first").orElseThrow()).pieces()
                .stream().filter(piece -> piece instanceof GuidePiece.Key).map(piece -> (GuidePiece.Key) piece)
                .toList();
        assertEquals(List.of("Page Up", "Page Down"), keys.stream().map(GuidePiece.Key::name).toList());
        assertFalse(book.pages().stream().flatMap(page -> page.pieces().stream()).anyMatch(piece ->
                piece instanceof GuidePiece.Text words && words.text().contains("[[")), "no bracket is left showing");
    }

    @Test
    void lay_printsAGlossaryOfEveryWordExplainedBeforeTheIndex() {
        final GuideBook book = lay(contents());

        final int glossary = book.pageOf(GuideLayout.GLOSSARY).orElseThrow();
        assertEquals(book.indexAt() - 1, glossary, "the glossary stands just before the index");
        assertEquals("GL-1", book.pages().get(glossary).folio());
        final List<GuidePiece> pieces = book.pages().get(glossary).pieces();
        assertTrue(pieces.stream().anyMatch(piece -> piece instanceof GuidePiece.Leader leader
                && leader.left().equals("term.fe") && leader.link().equals("alpha:first")
                && leader.right().equals(book.pages().get(book.pageOf("alpha:first").orElseThrow()).folio())),
                () -> "the word, with the page that explains it: " + pieces);
        assertTrue(pieces.stream().anyMatch(piece -> piece instanceof GuidePiece.Text text
                && text.text().equals("term.def")), "and what it means under it");
    }

    @Test
    void lay_runsALongGlossaryWordOnUnderItselfWithItsPageOnTheLastLine() {
        final String term = "ANALYZE, REINDEX, VACUUM, CHECKPOINT, CLUSTER AND EVERY OTHER CARE";
        final GuideBook book = lay(contents(), new FixedText(Map.of("term.fe", term)));

        final List<GuidePiece> pieces = book.pages().get(book.pageOf(GuideLayout.GLOSSARY).orElseThrow()).pieces();
        final List<String> words = pieces.stream().filter(piece -> piece instanceof GuidePiece.Text text
                && text.size() == TextSize.BOLD).map(piece -> ((GuidePiece.Text) piece).text()).toList();
        final GuidePiece.Leader leader = pieces.stream().filter(piece -> piece instanceof GuidePiece.Leader)
                .map(piece -> (GuidePiece.Leader) piece).findFirst().orElseThrow();
        assertFalse(words.isEmpty(), "the word runs on to more than one line");
        assertEquals(term, String.join(" ", words) + " " + leader.left(), "whole, nothing cut short");
        assertFalse(leader.right().isEmpty(), "its page on the last line");
    }

    @Test
    void lay_neverLeavesOneLineOfWhatAGlossaryWordMeansAloneOnAPage() {
        final Map<String, String> words = new HashMap<>();
        final List<GuideBlock> blocks = new ArrayList<>();
        for (int i = 0; i < 40; i++) {
            words.put("term." + i, "Word " + (100 + i));
            words.put("def." + i, "meaning ".repeat(2 + i * 7 % 30).strip());
            blocks.add(new GuideBlock.Define("term." + i, "def." + i));
        }
        final GuideEntry many = new GuideEntry("alpha:many", "alpha:parts", 0, "many.title", "", List.of(), blocks);
        final GuideBook book = lay(new GuideContents(List.of(new GuideContents.Chapter(new GuideChapter("alpha", 0,
                "alpha.title", "", ""), List.of(new GuideContents.Section(new GuideSection("alpha:parts", 0,
                "parts.title", ""), List.of(many)))))), new FixedText(words));

        final List<GuideBook.Page> glossary = book.pages().stream().filter(page -> page.folio().startsWith("GL-"))
                .toList();
        assertTrue(glossary.size() > 2, "enough words for several pages");
        for (int p = 1; p < glossary.size(); p++) {
            final int top = meaningLines(glossary.get(p).pieces());
            final int foot = meaningLines(glossary.get(p - 1).pieces().reversed());
            assertTrue(top == 0 || top >= 2 && foot >= 2,
                    "page " + p + " runs on with " + foot + " lines over " + top);
        }
    }

    @Test
    void lay_leadsAWordsFirstUseInAnotherEntryToWhereItIsExplained() {
        final FixedText text = new FixedText(Map.of("term.fe", "FE",
                "only.text", "Give it FE: more FE than it uses."));
        final GuideEntry only = new GuideEntry("beta:only", "beta:things", 0, "only.title", "", List.of(),
                List.of(new GuideBlock.Paragraph("only.text")));
        final List<GuideContents.Chapter> chapters = contents().chapters();
        final GuideBook book = lay(new GuideContents(List.of(chapters.get(0), new GuideContents.Chapter(
                chapters.get(1).chapter(), List.of(new GuideContents.Section(
                        chapters.get(1).sections().getFirst().section(), List.of(only)))))), text);

        final List<GuidePiece.Text> uses = book.pages().get(book.pageOf("beta:only").orElseThrow()).pieces().stream()
                .filter(piece -> piece instanceof GuidePiece.Text words && words.text().contains("FE"))
                .map(piece -> (GuidePiece.Text) piece).toList();
        assertEquals("alpha:first", uses.getFirst().link(), "the first FE leads to the entry that explains it");
        assertTrue(uses.stream().skip(1).allMatch(piece -> piece.link().isEmpty()), "and only the first");
    }

    @Test
    void lay_printsACommandsPageFromWhatTheCommandSaysAboutItself() {
        final GuideBook book = lay(commandBook(), new FixedText(Map.of(GuideTexts.HOW_TO_TYPE_IT.key(), "Typing",
                GuideTexts.OPTION.key(), "Option", GuideTexts.EXAMPLE.key(), "Example",
                GuideTexts.WHAT_IT_DOES.key(), "Does"), Map.of(), Map.of(), Map.of("mod:command/dir", DIR,
                "mod:command/copy", new GuideCommand("copy", Text.literal("copy a file"), Text.EMPTY, List.of(),
                        List.of(), List.of(), List.of(), List.of()))));

        final List<GuidePiece.Text> texts = texts(book, "mod:dir");
        final List<String> words = texts.stream().map(GuidePiece.Text::text).toList();
        final String page = String.join(" ", words);
        assertTrue(page.contains("List the files in a folder."), () -> "what it is for, as a sentence: " + words);
        assertTrue(words.contains("Typing"), "how it is typed, under its heading");
        assertTrue(texts.stream().anyMatch(text -> text.size() == TextSize.CODE
                && text.text().equals("dir [path] [/w]")), "in the code font");
        assertTrue(page.contains("Lists what the folder holds."), "what it does");
        assertTrue(words.contains("Option") && words.contains("Example"), "its options and examples under heads");
        assertTrue(texts.stream().anyMatch(text -> text.size() == TextSize.CODE && text.text().equals("/w")),
                "an option as typed");
        assertTrue(words.contains("Names only."), "beside what it does");
        assertFalse(words.stream().anyMatch(word -> word.startsWith(GuideTexts.TABLE.key())),
                "a command's tables are parts of its page, not numbered tables of the chapter");
        assertTrue(texts.stream().anyMatch(text -> text.link().equals("mod:copy")),
                "the command to read next leads to its page");
        assertFalse(texts.stream().anyMatch(text -> text.link().contains("tree")), "one with no page leads nowhere");
        assertTrue(String.join("", words).contains("MC-DOS 6.22"), "and the systems it runs on are named");
    }

    @Test
    void lay_saysACommandsPageIsMissingWhenNoModAnswersForIt() {
        final GuideBook book = lay(commandBook());

        assertTrue(String.join("", texts(book, "mod:dir").stream().map(GuidePiece.Text::text).toList())
                .contains(GuideTexts.NO_COMMAND.key()), "the gap is printed where the page would be");
    }

    @Test
    void lay_framesASceneWithItsStripThenItsCaptionAndAShortLegendInTwoColumns() {
        final GuideBook book = lay(sceneBook("one", "two", "six"), new FixedText(Map.of(
                "one", "Fan", "two", "Tray", "six", "Vent")));

        final List<GuidePiece> first = book.pages().get(book.pageOf("mod:case").orElseThrow()).pieces();
        final GuidePiece.Scene scene = first.stream().filter(piece -> piece instanceof GuidePiece.Scene)
                .map(piece -> (GuidePiece.Scene) piece).findFirst().orElseThrow();
        assertTrue(scene.height() <= 90 + GuideLayout.SCENE_STRIP && scene.height() > 60, "the frame holds the scene"
                + " and its strip, no taller than asked: " + scene.height());
        assertEquals(3, first.stream().filter(piece -> piece instanceof GuidePiece.SceneKey).count(),
                "the legend stands on the scene's page");
        assertEquals("mod:case#1", scene.id());
        assertTrue(first.stream().anyMatch(piece -> piece instanceof GuidePiece.Text text
                && text.text().startsWith(GuideTexts.FIGURE.key() + "[1-1]") && text.y() > scene.y()
                + scene.height()), "its caption under it, numbered with the figures");
        final List<GuidePiece.SceneKey> keys = keys(book, "mod:case");
        assertEquals(List.of(1, 2, 6), keys.stream().map(GuidePiece.SceneKey::number).toList());
        assertEquals(2, keys.stream().map(GuidePiece.SceneKey::x).distinct().count(), "two columns");
    }

    @Test
    void lay_framesALowSceneInAFrameAsLowAsItNeeds() {
        final List<GuideBlock.SceneBlock> row = new ArrayList<>();
        for (int x = 0; x < 8; x++) {
            row.add(new GuideBlock.SceneBlock(x, 0, 0, "mod:cable", ""));
        }
        final GuideBook book = lay(new GuideContents(List.of(chapter("mod", entry("mod:row", new GuideBlock.Scene(row,
                GuideBlock.SceneView.CORNER, List.of(), false, 140, "row.caption"))))));

        final GuidePiece.Scene scene = book.pages().stream().flatMap(page -> page.pieces().stream())
                .filter(piece -> piece instanceof GuidePiece.Scene).map(piece -> (GuidePiece.Scene) piece)
                .findFirst().orElseThrow();
        assertTrue(scene.height() < 110 + GuideLayout.SCENE_STRIP, "eight blocks in a row leave no empty frame over "
                + "and under them: " + scene.height());
    }

    @Test
    void lay_shortensASceneUnderTheHeadingItCarriesOnSoItsCaptionEndsAboveTheFoot() {
        // Room under the filler for the heading, not for the tallest scene, which moves on with its heading.
        final GuideBook book = lay(new GuideContents(List.of(chapter("mod", entry("mod:hall",
                new GuideBlock.Custom("mod:filler", 80, ""), new GuideBlock.Heading("hall.heading"),
                new GuideBlock.Scene(List.of(new GuideBlock.SceneBlock(0, 0, 0, "mod:wall", "")),
                        GuideBlock.SceneView.CORNER, List.of(), true, GuideBlock.Scene.MAX_HEIGHT,
                        "hall.caption"))))));

        final GuideBook.Page page = book.pages().stream().filter(each -> each.pieces().stream()
                .anyMatch(piece -> piece instanceof GuidePiece.Scene)).findFirst().orElseThrow();
        final GuidePiece.Scene scene = page.pieces().stream().filter(piece -> piece instanceof GuidePiece.Scene)
                .map(piece -> (GuidePiece.Scene) piece).findFirst().orElseThrow();
        assertTrue(page.pieces().stream().anyMatch(piece -> piece instanceof GuidePiece.Text text
                && text.text().equalsIgnoreCase("hall.heading") && text.y() < scene.y()), "its heading came with it");
        final int lowest = page.pieces().stream().filter(piece -> piece instanceof GuidePiece.Text)
                .mapToInt(piece -> piece.y() + ((GuidePiece.Text) piece).size().lineHeight()).max().orElseThrow();
        assertTrue(lowest <= GuideLayout.bottom(STYLE, 0), "its caption ends at " + lowest + ", above the foot at "
                + GuideLayout.bottom(STYLE, 0));
    }

    @Test
    void lay_listsALegendTooLongForTwoColumnsInOne() {
        final GuideBook book = lay(sceneBook("one", "two"), new FixedText(Map.of(
                "one", "The power button, which starts the computer", "two", "Tray")));

        final List<GuidePiece.SceneKey> keys = keys(book, "mod:case");
        assertEquals(2, keys.size());
        assertEquals(1, keys.stream().map(GuidePiece.SceneKey::x).distinct().count());
        assertTrue(keys.getFirst().height() > GuideLayout.SCENE_KEY_ROW, "the long line wraps under itself");
    }

    @Test
    void lay_notesAWordATableHadToCutAndNoneWhenEveryWordFits() {
        final GuideBlock.Table wide = new GuideBlock.Table("table.caption", List.of("one", "two", "three"), List.of(
                new GuideBlock.TableRow(List.of(new GuideBlock.GuideValue.Literal("short"),
                        new GuideBlock.GuideValue.Words("Pneumonoultramicroscopicsilicovolcanoconiosis"),
                        new GuideBlock.GuideValue.Words("words")))));

        assertEquals(List.of("Pneumonoultramicroscopicsilicovolcanoconiosis"),
                lay(new GuideContents(List.of(chapter("mod", entry("mod:wide", wide))))).cut());
        assertEquals(List.of(), lay(contents()).cut(), "a book whose words all fit cuts none");
    }

    @Test
    void roman_writesSmallRomanNumerals() {
        assertEquals("i", GuideLayout.roman(1));
        assertEquals("iv", GuideLayout.roman(4));
        assertEquals("xiv", GuideLayout.roman(14));
    }

    @Test
    void wrap_breaksBetweenWordsAndBreaksAWordTooLongForTheLine() {
        final FixedText text = new FixedText(Map.of());

        assertEquals(List.of("one two", "three"), GuideLayout.wrap("one two three", 42, TextSize.BODY, text));
        assertEquals(List.of("abcde", "fghij"), GuideLayout.wrap("abcdefghij", 30, TextSize.BODY, text));
    }

    @Test
    void leaderLines_neverCutAWordThatFitsTheWholeLine() {
        final FixedText text = new FixedText(Map.of());

        assertEquals(List.of("Supercomputers", "at work"), GuideLayout.leaderLines("Supercomputers at work", 90, 60,
                TextSize.BODY, text));
        assertEquals(List.of("Supercomputers", ""), GuideLayout.leaderLines("Supercomputers", 90, 60, TextSize.BODY,
                text), "its page alone on the line after");
        assertEquals(List.of("at", "work"), GuideLayout.leaderLines("at work", 90, 30, TextSize.BODY, text));
    }

    @Test
    void leaderLines_leaveTheLastLineRoomForItsPage() {
        final FixedText text = new FixedText(Map.of());

        for (final String title : List.of("How Supercomputers work at night", "Supercomputers",
                "A long Interoperability of many machines")) {
            final List<String> lines = GuideLayout.leaderLines(title, 108, 60, TextSize.BODY, text);
            assertTrue(lines.getLast().length() * 6 <= 60, lines::toString);
            assertEquals(title, String.join(" ", lines).strip(), "every word whole and in its order");
        }
    }

    @Test
    void lay_drawsAMultiblockThatIsThereAsAPeeledSceneAndLeavesOutOneThatIsNot() {
        final GuideBlock.Multiblock gone = new GuideBlock.Multiblock("mod:gone", GuideBlock.SceneView.CORNER, 90,
                "gone.caption");
        final GuideBlock.Multiblock oven = new GuideBlock.Multiblock("mod:oven", GuideBlock.SceneView.CORNER, 90,
                "oven.caption");
        final GuideContents contents = new GuideContents(List.of(chapter("mod", entry("mod:oven", gone, oven))));
        final IGuideText text = new MultiblockText(new FixedText(Map.of()), Map.of("mod:oven", List.of(
                new GuideBlock.SceneBlock(0, 0, 0, "mod:brick", ""), new GuideBlock.SceneBlock(0, 1, 0, "mod:brick",
                        ""))));

        final GuideBook book = GuideLayout.lay(MANUAL, STYLE, contents, text);

        final List<GuidePiece> pieces = book.pages().stream().flatMap(page -> page.pieces().stream()).toList();
        final List<GuidePiece.Scene> scenes = pieces.stream().filter(piece -> piece instanceof GuidePiece.Scene)
                .map(piece -> (GuidePiece.Scene) piece).toList();
        assertEquals(1, scenes.size(), "a multiblock that is not installed leaves no scene");
        assertTrue(scenes.getFirst().scene().layers(), "a multiblock is peeled layer by layer");
        assertEquals(2, scenes.getFirst().scene().tall());
        assertTrue(pieces.stream().anyMatch(piece -> piece instanceof GuidePiece.Text line
                && line.text().startsWith(GuideTexts.FIGURE.key() + "[1-1]")), "it is the first figure, the one"
                + " left out not counted");
    }

    @Test
    void lay_numbersBySectionThroughTheBookWhenItsFoliosAreBySection() {
        final GuideBook book = mission(new GuideBlock.Paragraph("launch.text"));

        assertEquals("1", book.numbers().get("space:launch"));
        assertEquals("1.1", book.numbers().get("space:panel"));
        assertEquals("2", book.numbers().get("space:worlds"));
        assertEquals("2.1", book.numbers().get("space:moon"));
    }

    @Test
    void lay_writesASectionsFoliosAfterItsLetters() {
        final GuideBook book = mission(new GuideBlock.Paragraph("launch.text"));

        assertEquals("LO 1-1", book.pages().get(book.pageOf("space:panel").orElseThrow()).folio());
        assertEquals("WD 2-1", book.pages().get(book.pageOf("space:moon").orElseThrow()).folio());
    }

    @Test
    void lay_headsABoxedSectionWithItsTitleAlone() {
        // A checklist long enough to run over three pages, so the section has a right page of its own.
        final List<GuideBlock.Check> lines = new ArrayList<>();
        for (int i = 0; i < 40; i++) {
            lines.add(new GuideBlock.Check("item" + i, "state", false));
        }
        final GuideBook book = mission(new GuideBlock.Checklist(lines));

        final int from = book.pageOf("space:panel").orElseThrow();
        final int to = book.pageOf("space:moon").orElseThrow();
        final List<String> rightHeads = new ArrayList<>();
        for (int page = from; page < to; page++) {
            if (page % 2 == 1) {
                rightHeads.add(book.pages().get(page).header());
            }
        }
        assertTrue(!rightHeads.isEmpty() && rightHeads.stream().allMatch("launch.title"::equals),
                () -> "the right pages of the launch section are headed " + rightHeads);
    }

    @Test
    void lay_headsANoticeWithABarOfItsColourWhereTheStyleHeadsThem() {
        final List<GuidePiece> pieces = missionPieces(new GuideBlock.Caution("careful"));

        assertTrue(pieces.stream().anyMatch(piece -> piece instanceof GuidePiece.Box box
                && box.fill().equals(GuideStyle.CAUTION_PAPER) && box.edge().equals(GuideStyle.CAUTION)), () -> "the "
                + "caution's ground: " + pieces);
        assertTrue(pieces.stream().anyMatch(piece -> piece instanceof GuidePiece.Box box
                && box.fill().equals(GuideStyle.CAUTION) && box.edge().equals(GuideStyle.CAUTION)), () -> "its bar");
        assertTrue(pieces.stream().anyMatch(piece -> piece instanceof GuidePiece.Text text
                && text.colour().equals(GuideStyle.PAPER) && text.text().equals("JSCORE.GUIDE.CAUTION")),
                () -> "its word in the bar: " + pieces);
    }

    @Test
    void lay_drawsAWarningAsBeforeWhereTheStyleDoesNotHeadNotices() {
        final GuideBook book = lay(new GuideContents(List.of(chapter("mod", entry("mod:careful",
                new GuideBlock.Warning("warned"), new GuideBlock.Caution("cautioned"))))));

        final List<GuidePiece> pieces = book.pages().get(book.pageOf("mod:careful").orElseThrow()).pieces();
        assertTrue(pieces.stream().anyMatch(piece -> piece instanceof GuidePiece.Box box
                && box.fill().equals(GuideStyle.HIGHLIGHT) && box.edge().equals(GuideStyle.WARNING)));
        assertTrue(pieces.stream().anyMatch(piece -> piece instanceof GuidePiece.Box box
                && box.fill().equals(GuideStyle.HIGHLIGHT) && box.edge().equals(GuideStyle.CAUTION)));
        assertTrue(pieces.stream().anyMatch(piece -> piece instanceof GuidePiece.Text text
                && text.colour().equals(GuideStyle.WARNING) && text.text().equals(GuideTexts.WARNING.key())));
    }

    @Test
    void lay_setsAChecklistLineAsItsBoxNumberWordsAndStateBehindDots() {
        final List<GuidePiece> pieces = missionPieces(new GuideBlock.Checklist(List.of(
                new GuideBlock.Check("rocket", "on.pad", false), new GuideBlock.Check("tanks", "venting", true),
                new GuideBlock.Check("climb", "", false))));

        final List<GuidePiece.Leader> leaders = pieces.stream().filter(GuidePiece.Leader.class::isInstance)
                .map(GuidePiece.Leader.class::cast).toList();
        assertEquals(List.of("ROCKET", "TANKS"), leaders.stream().map(GuidePiece.Leader::left).toList());
        assertEquals(List.of("ON.PAD", "VENTING"), leaders.stream().map(GuidePiece.Leader::right).toList());
        assertTrue(pieces.stream().anyMatch(piece -> piece instanceof GuidePiece.Text text
                && text.text().equals("CLIMB")), "a line with no state has its words alone");
        assertTrue(pieces.stream().anyMatch(piece -> piece instanceof GuidePiece.Text text
                && text.text().equals("3")), "every line is numbered");
        final int columnEnd = GuideLayout.columnX(MISSION, 0) + MISSION.pages().width() - 2 * MISSION.margin();
        assertEquals(1, pieces.stream().filter(piece -> piece instanceof GuidePiece.Box box
                && box.fill().equals(GuideStyle.INK) && box.x() > columnEnd).count(),
                "the changed line has a bar beside it in the margin, and no other line does");
    }

    @Test
    void lay_numbersACardsStepsOnFromTheCardsBeforeIt() {
        final List<GuidePiece> pieces = missionPieces(new GuideBlock.Card("leaving", 4, List.of(
                new GuideBlock.CardStep("staging", "jolt", false), new GuideBlock.CardStep("space", "black", true))));

        final String words = read(pieces);
        assertTrue(words.contains("LEAVING") && words.contains("4  STAGING") && words.contains("5  SPACE"),
                () -> "the card reads " + words);
        assertTrue(pieces.stream().anyMatch(piece -> piece instanceof GuidePiece.Box box
                && box.fill().equals(GuideStyle.CARD)), "its title bar");
        assertTrue(pieces.stream().filter(piece -> piece instanceof GuidePiece.Box box
                && box.fill().equals(GuideStyle.RING)).count() > 2, "its rings");
        assertEquals(2, pieces.stream().filter(piece -> piece instanceof GuidePiece.Box box
                && box.fill().equals(GuideStyle.MARK)).count(), "the rule under its bar and the changed step's clip");
    }

    @Test
    void lay_writesAFiguresNumberShortWhereTheStyleDoes() {
        final List<GuidePiece> pieces = missionPieces(new GuideBlock.Figure("minecraft:stone", "orbit"));

        assertTrue(pieces.stream().anyMatch(piece -> piece instanceof GuidePiece.Text text
                && text.text().startsWith(GuideTexts.FIGURE_SHORT.key())), () -> "the caption: " + read(pieces));
    }

    /*
     * A book made as a mission's documents were: numbered and tabbed by section, its notices headed, a section of
     * launch operations whose entry holds {@code blocks}, then one of world data.
     */
    private static GuideBook mission(final GuideBlock... blocks) {
        final GuideEntry panel = new GuideEntry("space:panel", "space:launch", 0, "panel.title", "", List.of(),
                List.of(blocks));
        final GuideEntry moon = new GuideEntry("space:moon", "space:worlds", 0, "moon.title", "", List.of(),
                List.of(new GuideBlock.Paragraph("moon.text")));
        return GuideLayout.lay(MANUAL, MISSION, new GuideContents(List.of(new GuideContents.Chapter(
                new GuideChapter("space", 0, "space.title", "", ""), List.of(
                        new GuideContents.Section(new GuideSection("space:launch", 0, "launch.title", "", "space",
                                "LO", "#FFD52B23"), List.of(panel)),
                        new GuideContents.Section(new GuideSection("space:worlds", 1, "worlds.title", "", "space",
                                "WD", ""), List.of(moon)))))), new FixedText(Map.of()));
    }

    /* The pieces of the first page of the mission book's launch entry, which holds {@code blocks}. */
    private static List<GuidePiece> missionPieces(final GuideBlock... blocks) {
        final GuideBook book = mission(blocks);
        return book.pages().get(book.pageOf("space:panel").orElseThrow()).pieces();
    }

    private static GuideBook lay(final GuideContents contents) {
        return lay(contents, new FixedText(Map.of()));
    }

    private static GuideBook lay(final GuideContents contents, final FixedText text) {
        return GuideLayout.lay(MANUAL, STYLE, contents, text);
    }

    /** How many lines of what a glossary's word means a page's pieces start with, before any word or letter. */
    private static int meaningLines(final List<GuidePiece> pieces) {
        int lines = 0;
        while (lines < pieces.size() && pieces.get(lines) instanceof GuidePiece.Text text
                && text.size() == TextSize.BODY) {
            lines++;
        }
        return lines;
    }

    private static GuideContents contents() {
        final GuideEntry first = entry("alpha:first", new GuideBlock.Paragraph("first.text"),
                new GuideBlock.Figure("minecraft:stone", "first.figure"), new GuideBlock.Define("term.fe", "term.def"));
        final GuideEntry second = entry("alpha:second", new GuideBlock.Figure("minecraft:dirt", "second.figure"),
                table(2));
        final GuideEntry only = new GuideEntry("beta:only", "beta:things", 0, "only.title", "minecraft:sand",
                List.of(), List.of(new GuideBlock.Figure("minecraft:sand", "only.figure"),
                new GuideBlock.SeeAlso(List.of("alpha:second"))));
        return new GuideContents(List.of(
                new GuideContents.Chapter(new GuideChapter("alpha", 0, "alpha.title", "", "alpha.about"), List.of(
                        new GuideContents.Section(new GuideSection("alpha:parts", 0, "parts.title", ""),
                                List.of(first, second)))),
                new GuideContents.Chapter(new GuideChapter("beta", 1, "beta.title", "", ""), List.of(
                        new GuideContents.Section(new GuideSection("beta:things", 0, "things.title", ""),
                                List.of(only))))));
    }

    /**
     * A chapter of one entry holding a scene of a block, 90 pixels tall, with a balloon for each of the keys given,
     * numbered 1, 2 and then 6.
     */
    private static GuideContents sceneBook(final String... keys) {
        final List<GuideBlock.SceneBalloon> list = new ArrayList<>();
        for (int i = 0; i < keys.length; i++) {
            list.add(new GuideBlock.SceneBalloon(i < 2 ? i + 1 : 6, GuideBlock.ScenePart.of(0, 0, 0), keys[i], ""));
        }
        final GuideEntry entry = entry("mod:case", new GuideBlock.Scene(List.of(new GuideBlock.SceneBlock(0, 0, 0,
                "mod:case", "")), GuideBlock.SceneView.CORNER, list, false, 90, "case.caption"));
        return new GuideContents(List.of(chapter("mod", entry)));
    }

    /** A chapter of two commands' pages, dir's and copy's. */
    private static GuideContents commandBook() {
        final GuideEntry dir = entry("mod:dir", new GuideBlock.Command("mod:command/dir"));
        final GuideEntry copy = entry("mod:copy", new GuideBlock.Command("mod:command/copy"));
        return new GuideContents(List.of(new GuideContents.Chapter(new GuideChapter("mod", 0, "mod.title", "", ""),
                List.of(new GuideContents.Section(new GuideSection("mod:section", 0, "section.title", ""),
                        List.of(dir, copy))))));
    }

    /** A set of drawings: a first section of one drawing, a second of two, the first of them two sheets long. */
    private static GuideBook drawings() {
        return drawings("", "");
    }

    /** The same set, its two sections numbered by the letters given, or by their place for none. */
    private static GuideBook drawings(final String readingCode, final String machinesCode) {
        final GuideEntry intro = new GuideEntry("alpha:intro", "alpha:reading", 0, "intro.title", "", List.of(),
                List.of(new GuideBlock.Paragraph("intro.text")));
        final GuideEntry press = new GuideEntry("alpha:press", "alpha:machines", 0, "press.title", "", List.of(),
                List.of(new GuideBlock.Paragraph("press.text"), new GuideBlock.Break(GuideBlock.BreakKind.PAGE),
                        new GuideBlock.Paragraph("press.more")));
        final GuideEntry mill = new GuideEntry("alpha:mill", "alpha:machines", 1, "mill.title", "", List.of(),
                List.of(new GuideBlock.Paragraph("mill.text")));
        return GuideLayout.lay(MANUAL, DRAWINGS, new GuideContents(List.of(new GuideContents.Chapter(
                new GuideChapter("alpha", 0, "alpha.title", "", ""), List.of(
                        new GuideContents.Section(new GuideSection("alpha:reading", 0, "reading.title", "", "alpha",
                                readingCode), List.of(intro)),
                        new GuideContents.Section(new GuideSection("alpha:machines", 1, "machines.title", "", "alpha",
                                machinesCode), List.of(press, mill)))))), new FixedText(Map.of()));
    }

    private static GuideContents.Chapter chapter(final String namespace, final GuideEntry entry) {
        return new GuideContents.Chapter(new GuideChapter(namespace, 0, namespace + ".title", "", ""), List.of(
                new GuideContents.Section(new GuideSection(namespace + ":section", 0, "section.title", ""),
                        List.of(entry))));
    }

    private static GuideEntry entry(final String id, final GuideBlock... blocks) {
        return new GuideEntry(id, GuideIds.namespace(id) + ":section", 0, id + ".title", "", List.of(),
                List.of(blocks));
    }

    private static GuideBlock.Table table(final int rows) {
        final List<GuideBlock.TableRow> list = new ArrayList<>();
        for (int i = 0; i < rows; i++) {
            list.add(new GuideBlock.TableRow("row" + i, new GuideBlock.GuideValue.Amount(1000L * i, "FE")));
        }
        return new GuideBlock.Table("table.caption", list);
    }

    /** A printer and the ticks a page takes it. */
    private static GuideBlock.TableRow printer(final String name, final int ticks) {
        return new GuideBlock.TableRow(List.of(new GuideBlock.GuideValue.Words(name),
                new GuideBlock.GuideValue.Words(ticks + " ticks")));
    }

    /** One key's words, beside the short heads. */
    private static Map<String, String> headed(final String key, final String words) {
        final Map<String, String> all = new HashMap<>(HEADS);
        all.put(key, words);
        return all;
    }

    /** The highest text of a page. */
    private static GuidePiece.Text firstText(final GuideBook.Page page) {
        return page.pieces().stream().filter(piece -> piece instanceof GuidePiece.Text)
                .map(piece -> (GuidePiece.Text) piece).min(Comparator.comparingInt(GuidePiece.Text::y)).orElseThrow();
    }

    /** How many lines of running text a page holds. */
    private static long body(final GuideBook.Page page) {
        return page.pieces().stream().filter(piece -> piece instanceof GuidePiece.Text text
                && text.size() == TextSize.BODY).mapToInt(GuidePiece::y).distinct().count();
    }

    /** A table of commands, each row a command and what it does. */
    @SafeVarargs
    private static GuideBlock.Table commands(final List<String>... rows) {
        final List<GuideBlock.TableRow> list = new ArrayList<>();
        for (final List<String> row : rows) {
            list.add(new GuideBlock.TableRow(List.of(new GuideBlock.GuideValue.Literal(row.get(0)),
                    new GuideBlock.GuideValue.Words(row.get(1)))));
        }
        return new GuideBlock.Table("table.caption", List.of("Command", "What it does"), list);
    }

    /** The lines of scenes' legends on the pages of an entry, from its first page to the end of the chapters. */
    private static List<GuidePiece.SceneKey> keys(final GuideBook book, final String entry) {
        return book.pages().subList(book.pageOf(entry).orElseThrow(), book.indexAt()).stream()
                .flatMap(page -> page.pieces().stream()).filter(piece -> piece instanceof GuidePiece.SceneKey)
                .map(piece -> (GuidePiece.SceneKey) piece).toList();
    }

    /** The text on the pages of an entry, from its first page to the end of the manual's chapters. */
    private static List<GuidePiece.Text> texts(final GuideBook book, final String entry) {
        return book.pages().subList(book.pageOf(entry).orElseThrow(), book.indexAt()).stream()
                .flatMap(page -> page.pieces().stream()).filter(piece -> piece instanceof GuidePiece.Text)
                .map(piece -> (GuidePiece.Text) piece).toList();
    }

    /** The words of pieces in the order they were laid, a line's words and a leader's title, a space between. */
    private static String read(final List<GuidePiece> pieces) {
        final List<String> words = new ArrayList<>();
        for (final GuidePiece piece : pieces) {
            if (piece instanceof GuidePiece.Text text) {
                words.add(text.text());
            } else if (piece instanceof GuidePiece.Leader leader) {
                if (!leader.lead().isEmpty()) {
                    words.add(leader.lead());
                }
                words.add(leader.left().strip());
            }
        }
        return String.join(" ", words);
    }

    /** How many rows of tables end on a page: a rule under each. */
    private static long rules(final GuideBook.Page page) {
        return page.pieces().stream().filter(piece -> piece instanceof GuidePiece.Rule).count();
    }

    /**
     * Words that are their own keys, with any arguments after them in brackets, six pixels to a character at every
     * size, no recipes but those of one kind, the books holding the targets this manual does not, the rows of the
     * tables read from a source, and the commands' pages.
     */
    private record FixedText(Map<String, String> words, Map<String, String> books,
                             Map<String, List<GuideBlock.TableRow>> sources, Map<String, GuideCommand> commands)
            implements IGuideText {

        FixedText(final Map<String, String> words) {
            this(words, Map.of(), Map.of(), Map.of());
        }

        FixedText(final Map<String, String> words, final Map<String, String> books) {
            this(words, books, Map.of(), Map.of());
        }

        FixedText(final Map<String, String> words, final Map<String, String> books,
                  final Map<String, List<GuideBlock.TableRow>> sources) {
            this(words, books, sources, Map.of());
        }

        @Override
        public String elsewhere(final String target) {
            return this.books.getOrDefault(target, "");
        }

        @Override
        public String titleOf(final String target) {
            return this.books.getOrDefault("title of " + target, "");
        }

        @Override
        public Optional<GuideCommand> command(final String source) {
            return Optional.ofNullable(this.commands.get(source));
        }

        @Override
        public List<GuideBlock.TableRow> rows(final String source, final int columns) {
            return this.sources.getOrDefault(source, List.of());
        }

        @Override
        public String text(final String key, final Object... args) {
            final String found = this.words.getOrDefault(key, key);
            if (args.length == 0) {
                return found;
            }
            final List<String> written = new ArrayList<>();
            for (final Object arg : args) {
                written.add(String.valueOf(arg));
            }
            return found + "[" + String.join(",", written) + "]";
        }

        @Override
        public int width(final String text, final TextSize size) {
            return text.length() * 6;
        }

        @Override
        public int recipeCount(final String type, final String output) {
            return "some:kind".equals(type) ? 3 : 0;
        }

        @Override
        public String amount(final long value, final String unit) {
            return value + " " + unit;
        }
    }

    /** The words of {@code words}, and the multiblocks installed, each as its scene's blocks. */
    private record MultiblockText(FixedText words, Map<String, List<GuideBlock.SceneBlock>> multiblocks)
            implements IGuideText {

        @Override
        public String text(final String key, final Object... args) {
            return this.words.text(key, args);
        }

        @Override
        public int width(final String text, final TextSize size) {
            return this.words.width(text, size);
        }

        @Override
        public int recipeCount(final String type, final String output) {
            return this.words.recipeCount(type, output);
        }

        @Override
        public String amount(final long value, final String unit) {
            return this.words.amount(value, unit);
        }

        @Override
        public List<GuideBlock.SceneBlock> multiblock(final String id) {
            return this.multiblocks.getOrDefault(id, List.of());
        }
    }
}
