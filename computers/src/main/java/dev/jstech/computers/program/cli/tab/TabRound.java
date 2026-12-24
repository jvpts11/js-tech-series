/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli.tab;

import dev.jstech.computers.program.cli.CliTokenizer;
import java.util.List;
import java.util.Optional;
import org.jetbrains.annotations.Nullable;

/**
 * What Tab does to the line being typed, the same at every prompt there is.
 *
 * <p>One press asks the machine how the word at the caret can be finished. One way, and it is written out whole.
 * Several, and what they all begin with is written first; from then on, or at once when they share nothing more, each
 * press writes the next of them in its place and Shift the one before, round and round. Typing anything, or moving
 * the caret, takes the word as it stands and ends the round; Escape takes the line back to what was typed.
 *
 * <p>The round is over the line it was begun on: it knows how it last left the line, and a line that is any other
 * way was changed by somebody else. So nothing has to tell it that a key was typed, and an answer that comes back to
 * a line that has moved on is dropped.
 */
public final class TabRound {

    /* The most characters the line may have; what would be longer is not written. */
    private final int longest;
    /* The line as the player typed it, or null while no round is on. */
    @Nullable
    private TypedLine typed;
    /* The line as the last press left it. */
    private TypedLine left = EMPTY;
    private LineChoices found = LineChoices.NONE;
    /* Which of the choices is on the line, or NONE_YET when only what they share is. */
    private int chosen = NONE_YET;
    /* The question the machine has not answered yet, 0 for none, the line it is about and which way it was asked. */
    private int asked;
    private TypedLine askedOn = EMPTY;
    private boolean askedBack;
    private int questions;

    private static final int NONE_YET = -1;
    private static final TypedLine EMPTY = new TypedLine("", 0);
    private static final Press NOTHING = new Press(null, 0);

    /** @param longest the most characters the line may have */
    public TabRound(final int longest) {
        this.longest = longest;
    }

    /**
     * One press of Tab on {@code line}, {@code back} with Shift held: the line it makes, or the number of a question
     * to put to the machine, or nothing while the last question waits for its answer.
     */
    public Press press(final TypedLine line, final boolean back) {
        this.look(line);
        if (this.typed != null) {
            return new Press(this.next(back), 0);
        }
        if (this.asked != 0) {
            return NOTHING;
        }
        this.asked = ++this.questions;
        this.askedOn = line;
        this.askedBack = back;
        return new Press(null, this.asked);
    }

    /**
     * The machine's answer to {@code question}, on the line as it is now: what the line becomes, or nothing when
     * nothing fits or the line is no longer the one asked about.
     */
    public Optional<TypedLine> answered(final int question, final LineChoices answer, final TypedLine line) {
        if (question != this.asked || this.asked == 0) {
            return Optional.empty();
        }
        this.asked = 0;
        if (!line.equals(this.askedOn) || answer.isEmpty() || answer.start() < 0 || answer.start() > answer.end()
                || answer.end() > line.text().length()) {
            return Optional.empty();
        }
        this.typed = line;
        this.left = line;
        this.found = answer;
        this.chosen = NONE_YET;
        if (answer.choices().size() == 1 && answer.total() <= 1) {
            final TypedLine whole = this.written(answer.choices().getFirst());
            this.end();
            return this.fits(whole) ? Optional.of(whole) : Optional.empty();
        }
        if (!answer.shared().isEmpty()) {
            final TypedLine shared = this.begun(answer.shared());
            if (this.fits(shared) && !shared.equals(line)) {
                this.left = shared;
                return Optional.of(shared);
            }
        }
        return Optional.ofNullable(this.next(this.askedBack));
    }

    /** Looks at the line as it is now, which ends the round when something other than Tab changed it. */
    public void look(final TypedLine line) {
        if (this.typed != null && !line.equals(this.left)) {
            this.end();
        }
        if (this.asked != 0 && !line.equals(this.askedOn)) {
            this.asked = 0;
        }
    }

    /** Lets go of a question that will not be answered, so that another may be asked. */
    public void forget() {
        this.asked = 0;
    }

    /** Ends the round and gives the line back as it was typed, or nothing when no round is on. */
    public Optional<TypedLine> undo() {
        final Optional<TypedLine> was = Optional.ofNullable(this.typed);
        this.end();
        return was;
    }

    /** Whether Tab has changed the line and may go on changing it. */
    public boolean going() {
        return this.typed != null;
    }

    /** The choices to show under the line now: those being gone round, on a system that shows them; else none. */
    public List<LineChoice> listed() {
        return this.typed != null && this.chosen != NONE_YET && this.found.listed() ? this.found.choices() : List.of();
    }

    /** Which of {@link #listed} is on the line. */
    public int chosen() {
        return this.chosen;
    }

    /** How many choices there are in all, which may be more than were sent. */
    public int total() {
        return this.found.total();
    }

    private void end() {
        this.typed = null;
        this.found = LineChoices.NONE;
        this.chosen = NONE_YET;
    }

    /* The line with the next choice on it, or the one before; null when none of them leaves the line short enough. */
    @Nullable
    private TypedLine next(final boolean back) {
        final int count = this.found.choices().size();
        for (int tries = 0; tries < count; tries++) {
            this.chosen = this.chosen == NONE_YET ? back ? count - 1 : 0
                    : Math.floorMod(this.chosen + (back ? -1 : 1), count);
            final TypedLine made = this.written(this.found.choices().get(this.chosen));
            if (this.fits(made)) {
                this.left = made;
                return made;
            }
        }
        this.end();
        return null;
    }

    private boolean fits(final TypedLine line) {
        return line.text().length() <= this.longest;
    }

    /* The line with that choice as the word, and a space after it unless there is one or the word goes on. */
    private TypedLine written(final LineChoice choice) {
        final String before = this.typed.text().substring(0, this.found.start());
        final String after = this.typed.text().substring(this.found.end());
        final char quote = LineQuotes.around(choice.word(), this.found.quote());
        final String word = before + (quote == CliTokenizer.NO_QUOTE ? choice.word() : quote + choice.word() + quote);
        if (choice.goesOn()) {
            return new TypedLine(word + after, word.length());
        }
        final boolean spaced = !after.isEmpty() && Character.isWhitespace(after.charAt(0));
        return new TypedLine(word + (spaced ? "" : " ") + after, word.length() + 1);
    }

    /* The line with a word only begun: a quote it needs stays open for the rest, unless more of the line follows. */
    private TypedLine begun(final String word) {
        final String before = this.typed.text().substring(0, this.found.start());
        final String after = this.typed.text().substring(this.found.end());
        final char quote = LineQuotes.around(word, this.found.quote());
        final String open = before + (quote == CliTokenizer.NO_QUOTE ? word : quote + word);
        final boolean closed = quote != CliTokenizer.NO_QUOTE && !after.isEmpty();
        return new TypedLine(open + (closed ? String.valueOf(quote) : "") + after, open.length());
    }

    /**
     * What a press came to: a line to put in place of the one there, a question for the machine, or neither.
     *
     * @param line     the line, or null
     * @param question the question's number, or 0
     */
    public record Press(@Nullable TypedLine line, int question) {
    }
}
