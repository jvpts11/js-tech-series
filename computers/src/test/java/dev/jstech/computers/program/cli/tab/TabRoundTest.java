/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli.tab;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.program.cli.CliTokenizer;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TabRoundTest {

    private static final int LONGEST = 40;

    private TabRound round;
    private TypedLine line;

    @BeforeEach
    void setUp() {
        this.round = new TabRound(LONGEST);
        this.line = new TypedLine("", 0);
    }

    @Test
    void press_oneFitIsWrittenWholeWithASpaceAndEndsTheRound() {
        this.type("he");
        this.tab(words(0, 2, "", "help"));
        assertEquals(new TypedLine("help ", 5), this.line);
        assertFalse(this.round.going());
    }

    @Test
    void press_aFolderIsWrittenWithNoSpaceSoThePathGoesOn() {
        this.type("cd wo");
        this.tab(new LineChoices(3, 5, CliTokenizer.NO_QUOTE, "", List.of(folder("work\\")), 1, false));
        assertEquals(new TypedLine("cd work\\", 8), this.line);
    }

    @Test
    void press_severalWriteWhatTheyShareFirstAndThenGoRound() {
        this.type("cd n");
        this.tab(words(3, 4, "note", "noted", "notes"));
        assertEquals("cd note", this.line.text());
        assertTrue(this.round.listed().isEmpty());
        this.tab(null);
        assertEquals("cd noted ", this.line.text());
        assertEquals(0, this.round.chosen());
        assertEquals(2, this.round.listed().size());
        this.tab(null);
        assertEquals("cd notes ", this.line.text());
        this.tab(null);
        assertEquals("cd noted ", this.line.text());
    }

    @Test
    void press_withNothingMoreSharedGoesRoundAtOnce() {
        this.type("cd ");
        this.tab(words(3, 3, "", "alpha", "beta"));
        assertEquals("cd alpha ", this.line.text());
    }

    @Test
    void press_backwardsStartsFromTheLast() {
        this.type("cd ");
        this.backTab(words(3, 3, "", "alpha", "beta", "gamma"));
        assertEquals("cd gamma ", this.line.text());
        this.backTab(null);
        assertEquals("cd beta ", this.line.text());
        this.tab(null);
        assertEquals("cd gamma ", this.line.text());
        this.tab(null);
        assertEquals("cd alpha ", this.line.text());
    }

    @Test
    void press_goingRoundAsksNothingMore() {
        this.type("cd ");
        this.tab(words(3, 3, "", "alpha", "beta"));
        assertEquals(0, this.round.press(this.line, false).question());
    }

    @Test
    void press_whileAskedAlreadyAsksNothing() {
        this.type("cd ");
        assertEquals(1, this.round.press(this.line, false).question());
        final TabRound.Press again = this.round.press(this.line, false);
        assertEquals(0, again.question());
        assertNull(again.line());
    }

    @Test
    void answered_forALineThatIsNoLongerThereDoesNothing() {
        this.type("cd ");
        final int question = this.round.press(this.line, false).question();
        this.type("cd x");
        assertEquals(Optional.empty(), this.round.answered(question, words(3, 3, "", "alpha"), this.line));
        assertFalse(this.round.going());
    }

    @Test
    void answered_withNothingLeavesTheLineAndLetsTabAskAgain() {
        this.type("cd ");
        final int question = this.round.press(this.line, false).question();
        assertEquals(Optional.empty(), this.round.answered(question, LineChoices.NONE, this.line));
        assertEquals(question + 1, this.round.press(this.line, false).question());
    }

    @Test
    void look_typingAfterAChoiceEndsTheRoundAndGoesOnFromIt() {
        this.type("cd ");
        this.tab(words(3, 3, "", "alpha", "beta"));
        this.type("cd alpha x");
        this.round.look(this.line);
        assertFalse(this.round.going());
        assertTrue(this.round.listed().isEmpty());
        assertTrue(this.round.press(this.line, false).question() > 0);
    }

    @Test
    void undo_takesTheLineBackToWhatWasTyped() {
        this.type("cd n");
        this.tab(words(3, 4, "note", "noted", "notes"));
        this.tab(null);
        assertEquals(Optional.of(new TypedLine("cd n", 4)), this.round.undo());
        assertEquals(Optional.empty(), this.round.undo());
    }

    @Test
    void press_aWordInTheMiddleKeepsWhatFollowsIt() {
        this.line = new TypedLine("copy no other.txt", 7);
        this.tab(words(5, 7, "", "notes.txt"));
        assertEquals(new TypedLine("copy notes.txt other.txt", 15), this.line);
    }

    @Test
    void press_aNameWithASpaceIsQuotedAndASharedBeginningLeavesTheQuoteOpen() {
        this.type("cd My");
        this.tab(words(3, 5, "My ", "My Docs", "My Games"));
        assertEquals("cd \"My ", this.line.text());
        this.tab(null);
        assertEquals("cd \"My Docs\" ", this.line.text());
    }

    @Test
    void press_aWordBegunInAQuoteKeepsIt() {
        this.type("cd 'My");
        this.tab(new LineChoices(3, 6, '\'', "", List.of(new LineChoice("My Docs")), 1, true));
        assertEquals("cd 'My Docs' ", this.line.text());
    }

    @Test
    void press_whatWouldNotFitTheLineIsPassedOver() {
        this.type("cd ");
        final String tooLong = "x".repeat(LONGEST);
        this.tab(words(3, 3, "", "alpha", tooLong, "beta"));
        assertEquals("cd alpha ", this.line.text());
        this.tab(null);
        assertEquals("cd beta ", this.line.text());
    }

    @Test
    void listed_isEmptyOnASystemThatDoesNotShowTheChoices() {
        this.type("cd ");
        this.tab(new LineChoices(3, 3, CliTokenizer.NO_QUOTE, "", List.of(new LineChoice("alpha"),
                new LineChoice("beta")), 2, false));
        assertEquals("cd alpha ", this.line.text());
        assertTrue(this.round.listed().isEmpty());
    }

    /* Presses Tab, answering the question it asks with {@code answer} when it asks one. */
    private void tab(final LineChoices answer) {
        this.press(answer, false);
    }

    private void backTab(final LineChoices answer) {
        this.press(answer, true);
    }

    private void press(final LineChoices answer, final boolean back) {
        final TabRound.Press press = this.round.press(this.line, back);
        if (press.line() != null) {
            this.line = press.line();
        } else if (press.question() > 0) {
            this.round.answered(press.question(), answer, this.line).ifPresent(made -> this.line = made);
        }
    }

    private void type(final String text) {
        this.line = new TypedLine(text, text.length());
    }

    private static LineChoices words(final int start, final int end, final String shared, final String... words) {
        return new LineChoices(start, end, CliTokenizer.NO_QUOTE, shared,
                List.of(words).stream().map(LineChoice::new).toList(), words.length, true);
    }

    private static LineChoice folder(final String name) {
        return new LineChoice(name, true, name);
    }
}
