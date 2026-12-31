/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql;

import dev.jstech.computers.program.iql.IqlLexer.Token;
import dev.jstech.computers.program.iql.IqlLexer.Type;
import dev.jstech.core.id.IStableName;
import dev.jstech.core.id.StableNames;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.jetbrains.annotations.Nullable;

/**
 * A composed Operation (computers/docs/design/operations.md, "Composed Operations"): one Operation made of steps run in
 * order. In each step the verbs in front prepare what the last one uses, in the order written: LOCK holds it, FETCH
 * brings what is missing from the federated networks, CRAFT makes what is still missing; for a final CRAFT what is
 * prepared is its ingredients, for any other the item itself. Steps of different items chain with THEN.
 * <pre>
 * LOCK CRAFT 64 torch
 * FETCH CRAFT 64 torch FROM NETWORK 'Base B'
 * CRAFT SELECT 64 torch TO 'Lab terminal'
 * LOCK 128 coal THEN CRAFT 64 torch THEN SEND 64 torch TO NETWORK 'Base B'
 * </pre>
 * Pure: no part of the game.
 *
 * @param steps its steps, in order
 * @param text  the statement as it was written
 */
public record IqlComposed(List<Step> steps, String text) implements IIqlRequest {

    /** The most steps one composed Operation takes. */
    public static final int MOST_STEPS = 8;
    /* The verbs that act at the end of a step that has verbs in front. */
    private static final Set<IqlVerb> ACTING = EnumSet.of(IqlVerb.CRAFT, IqlVerb.SELECT, IqlVerb.MOVE, IqlVerb.SEND,
            IqlVerb.DELETE);
    /* The verbs a step may end with: those, a LOCK, and a RECEIVE. */
    private static final Set<IqlVerb> STEPS = EnumSet.of(IqlVerb.CRAFT, IqlVerb.SELECT, IqlVerb.MOVE, IqlVerb.SEND,
            IqlVerb.DELETE, IqlVerb.LOCK, IqlVerb.RECEIVE);
    private static final String THEN = "THEN";

    public IqlComposed {
        steps = List.copyOf(steps);
        text = text == null ? "" : text;
    }

    /** Whether {@code input} is a composed Operation: steps chained with THEN, or verbs in front of the one acting. */
    static boolean isComposed(final String input) {
        final List<Token> tokens;
        try {
            tokens = IqlLexer.lex(input);
        } catch (final IqlError broken) {
            return false; // the statement's own reader says what is wrong with it
        }
        // Only a request opens one, so a query's CASE WHEN ... THEN is never taken for a chain of steps.
        if (tokens.isEmpty() || !Prep.named(tokens.getFirst()) && !followsInFront(tokens.getFirst())
                && !isWord(tokens.getFirst(), "RECEIVE")) {
            return false;
        }
        for (final Token token : tokens) {
            if (isWord(token, THEN)) {
                return true;
            }
        }
        // A FETCH with no request after it is read here too, so that it is told what it stands in front of.
        return inFront(tokens) > 0 || Prep.of(tokens.getFirst()) == Prep.FETCH;
    }

    /**
     * Reads {@code input} as a composed Operation.
     *
     * @throws IqlError when a step is not one a composed Operation takes, with what was expected
     */
    static IqlComposed parse(final String input) {
        final List<Token> tokens = IqlLexer.lex(input);
        final List<int[]> spans = IqlLexer.spans(input);
        final List<Step> steps = new ArrayList<>();
        int from = 0;
        for (int i = 0; i <= tokens.size(); i++) {
            if (i == tokens.size() || isWord(tokens.get(i), THEN)) {
                final int start = from < spans.size() ? spans.get(from)[0] : input.length();
                final int end = i < spans.size() ? spans.get(i)[0] : input.length();
                if (start >= end) {
                    throw IqlError.of(IqlError.EXPECTED, IqlError.A_STEP);
                }
                steps.add(step(input.substring(start, end).strip()));
                from = i + 1;
            }
        }
        if (steps.size() > MOST_STEPS) {
            throw IqlError.of(IqlError.TOO_MANY_STEPS, MOST_STEPS);
        }
        return new IqlComposed(steps, input.strip());
    }

    /* One step: the verbs in front of it, and the request that acts, read as a request is with its FROM left. */
    private static Step step(final String text) {
        final List<Token> tokens = IqlLexer.lex(text);
        final int front = inFront(tokens);
        final List<Prep> preps = new ArrayList<>();
        for (int i = 0; i < front; i++) {
            final Prep prep = Prep.of(tokens.get(i));
            if (preps.contains(prep) || !preps.isEmpty() && preps.getLast().compareTo(prep) > 0) {
                throw IqlError.of(IqlError.PREP_ORDER);
            }
            preps.add(prep);
        }
        /*
         * FETCH is no request of its own: it brings what the request after it lacks. Left as the verb that acts, it was
         * answered as a verb nobody knows, which it is not.
         */
        if (front < tokens.size() && Prep.of(tokens.get(front)) == Prep.FETCH) {
            throw IqlError.of(IqlError.FETCH_NEEDS_REQUEST);
        }
        final String acting = front == 0 ? text : text.substring(IqlLexer.spans(text).get(front)[0]);
        final IqlOperation action = IqlParser.parseStep(acting);
        if (!STEPS.contains(action.verb()) || !preps.isEmpty() && !ACTING.contains(action.verb())) {
            throw IqlError.of(IqlError.NOT_A_STEP, action.verb().name());
        }
        if (action.verb() == IqlVerb.CRAFT && preps.contains(Prep.CRAFT)) {
            throw IqlError.of(IqlError.PREP_ORDER);
        }
        return new Step(List.copyOf(preps), action, text);
    }

    /* How many of the first tokens are verbs that prepare, each followed by another verb. */
    private static int inFront(final List<Token> tokens) {
        int n = 0;
        while (n + 1 < tokens.size() && Prep.named(tokens.get(n)) && followsInFront(tokens.get(n + 1))) {
            n++;
        }
        return n;
    }

    private static boolean followsInFront(final Token token) {
        if (token.type() != Type.WORD) {
            return false;
        }
        final String word = token.text().toUpperCase(Locale.ROOT);
        return word.equals("FETCH") || word.equals("CRAFT") || word.equals("SELECT") || word.equals("MOVE")
                || word.equals("SEND") || word.equals("DELETE");
    }

    private static boolean isWord(final Token token, final String word) {
        return token.type() == Type.WORD && token.text().equalsIgnoreCase(word);
    }

    /** What a verb in front of a step prepares, in the order they may be written, each with the word it is. */
    public enum Prep implements IStableName {
        /** Holds what the step uses, before anything starts. */
        LOCK("lock"),
        /** Brings what is missing from the federated networks, and the other mods' networks joined to this one. */
        FETCH("fetch"),
        /** Makes what is still missing. */
        CRAFT("craft");

        private final String serializedName;

        private static final StableNames<Prep> NAMES = StableNames.of(Prep.class);

        Prep(final String serializedName) {
            this.serializedName = serializedName;
        }

        @Override
        public String serializedName() {
            return serializedName;
        }

        static boolean named(final Token token) {
            return of(token) != null;
        }

        /* The verb {@code token} writes, in any case, or null for a token that is none of them. */
        @Nullable
        static Prep of(final Token token) {
            return token.type() == Type.WORD ? NAMES.find(token.text().toLowerCase(Locale.ROOT)) : null;
        }
    }

    /**
     * One step of a composed Operation.
     *
     * @param preps  the verbs in front of it, in order
     * @param action the request that acts
     * @param text   the step as it was written
     */
    public record Step(List<Prep> preps, IqlOperation action, String text) {

        public Step {
            preps = List.copyOf(preps);
        }

        /** Whether {@code prep} is in front of it. */
        public boolean has(final Prep prep) {
            return preps.contains(prep);
        }
    }
}
