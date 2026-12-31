/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.term;

import dev.jstech.computers.gui.term.ChoiceRows;
import dev.jstech.computers.gui.term.TermRow;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.program.CompleteLinePayload;
import dev.jstech.computers.operation.payload.program.LineChoicesPayload;
import dev.jstech.computers.program.cli.tab.LineChoice;
import dev.jstech.computers.program.cli.tab.LineChoices;
import dev.jstech.computers.program.cli.tab.TabRound;
import dev.jstech.computers.program.cli.tab.TypedLine;
import dev.jstech.core.text.GameText;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * Tab at one prompt: it asks the machine how the word at the caret can be finished and puts what comes of it on the
 * line. Every prompt has one of these, so Tab does the same at each; what the prompt lends it is the line it is typing
 * and a way to put another in its place.
 *
 * <p>One press asks once, and nothing is asked again until the line is another one.
 */
public final class PromptCompletion {

    private final IHostAddress host;
    private int session;
    private final Supplier<TypedLine> line;
    private final Consumer<TypedLine> put;
    /* What the prompt answers by itself, for a line that never reaches the machine; null for one that does. */
    private final Function<TypedLine, LineChoices> own;
    private final TabRound round;
    /* The virtual machine whose console the prompt is, empty for a prompt of the machine itself. */
    private String guest = "";
    /* The question of the round's that the last thing sent asks. */
    private int asked;
    /* The rows last laid out, and what for: they are drawn every frame and change once a press. */
    private List<TermRow> rows = List.of();
    private List<LineChoice> laidOut = List.of();
    private int laidChosen;
    private int laidColumns;
    private int laidMost;

    /** The most rows the choices take under the line. */
    public static final int MOST_ROWS = 4;

    /* The prompt whose question the machine has not answered yet, and the number that question was sent under. */
    @Nullable
    private static PromptCompletion waiting;
    private static int sent;

    /**
     * @param session the prompt's shell on the machine, 0 for the machine's own prompt
     * @param longest the most characters its line may have
     * @param line    what is typed now
     * @param put     puts a line in place of the one typed
     */
    public PromptCompletion(final IHostAddress host, final int session, final int longest,
                            final Supplier<TypedLine> line, final Consumer<TypedLine> put) {
        this(host, session, longest, line, put, typed -> null);
    }

    /** The same, for a prompt that runs some lines itself: {@code own} answers for those, and null for the rest. */
    public PromptCompletion(final IHostAddress host, final int session, final int longest,
                            final Supplier<TypedLine> line, final Consumer<TypedLine> put,
                            final Function<TypedLine, LineChoices> own) {
        this.host = host;
        this.session = session;
        this.line = line;
        this.put = put;
        this.own = own;
        this.round = new TabRound(longest);
    }

    /** From here on the prompt is that of the machine's terminal {@code terminal}. */
    public void atTerminal(final int terminal) {
        this.session = terminal;
    }

    /** The same, for the prompt at the console of the virtual machine {@code name}; empty for the machine's own. */
    public PromptCompletion atGuest(final String name) {
        this.guest = name;
        return this;
    }

    /** Takes a machine's answer to the prompt that asked, unless another question has been asked since. */
    public static void accept(final LineChoicesPayload answer) {
        final PromptCompletion asker = waiting;
        if (asker != null && answer.question() == sent) {
            waiting = null;
            asker.answered(answer.choices());
        }
    }

    /** The player left the world: a question nobody will answer any more is let go. */
    public static void forgetClientState() {
        waiting = null;
    }

    /** One press of Tab, {@code back} with Shift held. */
    public void tab(final boolean back) {
        final TypedLine now = this.line.get();
        final TabRound.Press press = this.round.press(now, back);
        if (press.line() != null) {
            this.put.accept(press.line());
            return;
        }
        if (press.question() == 0) {
            return;
        }
        this.asked = press.question();
        final LineChoices here = this.own.apply(now);
        if (here != null) {
            this.answered(here);
            return;
        }
        if (waiting != null && waiting != this) {
            waiting.round.forget();
        }
        waiting = this;
        sent++;
        PacketDistributor.sendToServer(new CompleteLinePayload(this.host, this.session, now.text(), now.caret(),
                sent, this.guest));
    }

    /** Puts the line back as it was typed; whether there was anything to take back. */
    public boolean undo() {
        this.look();
        final Optional<TypedLine> was = this.round.undo();
        was.ifPresent(this.put);
        return was.isPresent();
    }

    /** Looks at the line as it is now, which ends the round once something else has changed it. */
    public void look() {
        this.round.look(this.line.get());
    }

    /** Whether Tab is part way round, so that Escape is this prompt's to take the line back with. */
    public boolean going() {
        this.look();
        return this.round.going();
    }

    /** The rows of choices to draw under the line now, on a glass of that many columns, {@code most} at most. */
    public List<TermRow> rows(final int columns, final int most) {
        this.look();
        final List<LineChoice> listed = this.round.listed();
        if (listed != this.laidOut || this.round.chosen() != this.laidChosen || columns != this.laidColumns
                || most != this.laidMost) {
            this.laidOut = listed;
            this.laidChosen = this.round.chosen();
            this.laidColumns = columns;
            this.laidMost = most;
            this.rows = ChoiceRows.of(listed, this.laidChosen, this.round.total(), columns, most,
                    left -> GameText.resolve(PromptTexts.AND_MORE.with(left)));
        }
        return this.rows;
    }

    private void answered(final LineChoices choices) {
        this.round.answered(this.asked, choices, this.line.get()).ifPresent(this.put);
    }
}
