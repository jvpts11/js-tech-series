/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql;

import dev.jstech.computers.ai.CheckpointInterval;
import dev.jstech.computers.program.iql.IqlLexer.Token;
import dev.jstech.computers.program.iql.IqlLexer.Type;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.jetbrains.annotations.Nullable;

/**
 * The AI's statements (computers/docs/design/ai.md), read apart from the item verbs because each has clauses of its
 * own:
 *
 * <pre>
 * SAMPLE 1024 gold_ingot FROM srv-store INTO '\\data\datasets\gold.ds'
 * SAMPLE STOCK OF iron_ingot INTO '\\data\datasets\iron-stock.ds'
 * SAMPLE PLANS OF production INTO 'plans.ds'
 * TRAIN MODEL 'gold-gan-v5' ON '\\data\datasets\gold.ds' AT ai-4 CHECKPOINT EVERY 10m
 * INFER 2000 gold_ingot INTO srv-ai USING MODEL 'gold-gan-v3' PRIORITY HIGH
 * LOAD MODEL 'gold-gan-v3' ON ai-4 WINDOW 600000
 * UNLOAD MODEL 'gold-gan-v3' FROM ai-4
 * </pre>
 *
 * The word MODEL may be left out, as an old prompt with short names does ({@code TRAIN COALNET ON COAL.DS}).
 *
 * @param verb            what is asked
 * @param source          for a SAMPLE, what is read: items, an item's stock, or the plans of a database
 * @param quantity        how many, for a SAMPLE of items and an INFER; the context window a LOAD asks for, in tokens, 0
 *                        when it leaves that to the network
 * @param item            the item, or the database a SAMPLE PLANS OF reads
 * @param from            the server a SAMPLE reads, empty for the whole network
 * @param into            the server an INFER delivers into, empty for the network
 * @param path            the dataset's path: where a SAMPLE writes, what a TRAIN reads
 * @param model           the model's name, empty when an INFER leaves the choice to the network
 * @param machine         the machine a TRAIN runs on, a LOAD loads on or an UNLOAD unloads from
 * @param checkpointTicks how often a TRAIN writes a checkpoint, in ticks
 * @param priority        the level the Operation is scheduled at
 */
public record IqlAiStatement(Verb verb, Source source, long quantity, String item, String from, String into,
                             String path, String model, String machine, long checkpointTicks,
                             OperationPriority priority) {

    private static final Set<String> VERBS = Set.of("SAMPLE", "TRAIN", "INFER", "LOAD", "UNLOAD");

    /** Whether {@code input} is one of the AI's statements, which this reads rather than the action parser. */
    public static boolean isAi(final String input) {
        final List<Token> tokens = IqlLexer.lex(input == null ? "" : input);
        return !tokens.isEmpty() && tokens.getFirst().type() == Type.WORD
                && VERBS.contains(tokens.getFirst().text().toUpperCase(Locale.ROOT));
    }

    /** Reads one of the AI's statements. */
    public static IqlAiStatement parse(final String input) {
        final List<Token> tokens = withoutEnd(IqlLexer.lex(input == null ? "" : input));
        final String word = tokens.isEmpty() ? "" : tokens.getFirst().text();
        return switch (word.toUpperCase(Locale.ROOT)) {
            case "SAMPLE" -> sample(tokens);
            case "TRAIN" -> train(tokens);
            case "INFER" -> infer(tokens);
            case "LOAD" -> load(Verb.LOAD, tokens);
            case "UNLOAD" -> load(Verb.UNLOAD, tokens);
            default -> throw IqlError.of(IqlError.UNKNOWN_VERB, word);
        };
    }

    /** The statement as the Operations log keeps it. */
    public String said() {
        return switch (verb) {
            case SAMPLE -> "SAMPLE " + switch (source) {
                case STOCK -> "STOCK OF " + item;
                case PLANS -> "PLANS OF " + item;
                case ITEMS -> quantity + " " + item + (from.isEmpty() ? "" : " FROM " + from);
            } + " INTO '" + path + "'";
            case TRAIN -> "TRAIN MODEL '" + model + "' ON '" + path + "'" + (machine.isEmpty() ? "" : " AT " + machine);
            case INFER -> "INFER " + quantity + " " + item + (into.isEmpty() ? "" : " INTO " + into)
                    + (model.isEmpty() ? "" : " USING MODEL '" + model + "'");
            case LOAD -> "LOAD MODEL '" + model + "' ON " + machine + (quantity > 0L ? " WINDOW " + quantity : "");
            case UNLOAD -> "UNLOAD MODEL '" + model + "' FROM " + machine;
        };
    }

    private static IqlAiStatement sample(final List<Token> tokens) {
        int at = 1;
        Source source = Source.ITEMS;
        long quantity = 0L;
        final String item;
        if (at < tokens.size() && (word(tokens.get(at), "STOCK") || word(tokens.get(at), "PLANS"))) {
            source = word(tokens.get(at), "STOCK") ? Source.STOCK : Source.PLANS;
            at++;
            if (at >= tokens.size() || !word(tokens.get(at), "OF")) {
                throw IqlError.of(IqlError.SAMPLE_NEEDS_INTO);
            }
            at++;
            item = textAt(tokens, at++, IqlError.SAMPLE_NEEDS_INTO);
        } else {
            quantity = countAt(tokens, at++, IqlError.SAMPLE_NEEDS_INTO);
            item = textAt(tokens, at++, IqlError.SAMPLE_NEEDS_INTO);
        }
        String from = "";
        String path = null;
        OperationPriority priority = OperationPriority.DEFAULT;
        while (at < tokens.size()) {
            final Token clause = tokens.get(at++);
            if (word(clause, "FROM") && source == Source.ITEMS) {
                from = textAt(tokens, at++, IqlError.SAMPLE_NEEDS_INTO);
            } else if (word(clause, "INTO")) {
                path = textAt(tokens, at++, IqlError.SAMPLE_NEEDS_INTO);
            } else if (word(clause, "PRIORITY")) {
                priority = priorityAt(tokens, at++);
            } else {
                throw IqlError.of(IqlError.SAMPLE_NEEDS_INTO);
            }
        }
        if (path == null) {
            throw IqlError.of(IqlError.SAMPLE_NEEDS_INTO);
        }
        return new IqlAiStatement(Verb.SAMPLE, source, quantity, item, from, "", path, "", "",
                CheckpointInterval.DEFAULT_TICKS, priority);
    }

    private static IqlAiStatement train(final List<Token> tokens) {
        int at = 1;
        if (at < tokens.size() && word(tokens.get(at), "MODEL")) {
            at++;
        }
        final String model = textAt(tokens, at++, IqlError.TRAIN_NEEDS_ON);
        String path = null;
        String machine = "";
        long checkpoint = CheckpointInterval.DEFAULT_TICKS;
        OperationPriority priority = OperationPriority.DEFAULT;
        while (at < tokens.size()) {
            final Token clause = tokens.get(at++);
            if (word(clause, "ON")) {
                path = textAt(tokens, at++, IqlError.TRAIN_NEEDS_ON);
            } else if (word(clause, "AT")) {
                machine = textAt(tokens, at++, IqlError.TRAIN_NEEDS_ON);
            } else if (word(clause, "CHECKPOINT")) {
                if (at < tokens.size() && word(tokens.get(at), "EVERY")) {
                    at++;
                }
                final String every = textAt(tokens, at++, IqlError.TRAIN_NEEDS_ON);
                checkpoint = IqlDuration.toTicks(every);
                if (!CheckpointInterval.inRange(checkpoint)) {
                    throw IqlError.of(IqlError.CHECKPOINT_RANGE, every);
                }
            } else if (word(clause, "PRIORITY")) {
                priority = priorityAt(tokens, at++);
            } else {
                throw IqlError.of(IqlError.TRAIN_NEEDS_ON);
            }
        }
        if (path == null) {
            throw IqlError.of(IqlError.TRAIN_NEEDS_ON);
        }
        return new IqlAiStatement(Verb.TRAIN, Source.ITEMS, 0L, "", "", "", path, model, machine, checkpoint,
                priority);
    }

    private static IqlAiStatement infer(final List<Token> tokens) {
        int at = 1;
        final long quantity = countAt(tokens, at++, IqlError.INFER_NEEDS_ITEM);
        final String item = textAt(tokens, at++, IqlError.INFER_NEEDS_ITEM);
        String into = "";
        String model = "";
        OperationPriority priority = OperationPriority.DEFAULT;
        while (at < tokens.size()) {
            final Token clause = tokens.get(at++);
            if (word(clause, "INTO")) {
                into = textAt(tokens, at++, IqlError.INFER_NEEDS_ITEM);
            } else if (word(clause, "USING")) {
                if (at < tokens.size() && word(tokens.get(at), "MODEL")) {
                    at++;
                }
                model = textAt(tokens, at++, IqlError.INFER_NEEDS_ITEM);
            } else if (word(clause, "PRIORITY")) {
                priority = priorityAt(tokens, at++);
            } else {
                throw IqlError.of(IqlError.INFER_NEEDS_ITEM);
            }
        }
        return new IqlAiStatement(Verb.INFER, Source.ITEMS, quantity, item, "", into, "", model, "",
                CheckpointInterval.DEFAULT_TICKS, priority);
    }

    private static IqlAiStatement load(final Verb verb, final List<Token> tokens) {
        final String joint = verb == Verb.LOAD ? "ON" : "FROM";
        int at = 1;
        if (at < tokens.size() && word(tokens.get(at), "MODEL")) {
            at++;
        }
        final String model = textAt(tokens, at++, IqlError.LOAD_NEEDS_MACHINE, verb.name(), joint);
        if (at >= tokens.size() || !word(tokens.get(at), joint)) {
            throw IqlError.of(IqlError.LOAD_NEEDS_MACHINE, verb.name(), joint);
        }
        at++;
        final String machine = textAt(tokens, at++, IqlError.LOAD_NEEDS_MACHINE, verb.name(), joint);
        long window = 0L;
        if (verb == Verb.LOAD && at < tokens.size() && word(tokens.get(at), "WINDOW")) {
            window = windowAt(tokens, at + 1);
            at += 2;
        }
        if (at < tokens.size()) {
            throw IqlError.of(IqlError.LOAD_NEEDS_MACHINE, verb.name(), joint);
        }
        return new IqlAiStatement(verb, Source.ITEMS, window, "", "", "", "", model, machine,
                CheckpointInterval.DEFAULT_TICKS, OperationPriority.DEFAULT);
    }

    /* The window a LOAD asks for, in tokens. */
    private static long windowAt(final List<Token> tokens, final int at) {
        final String asked = textAt(tokens, at, IqlError.EXPECTED, IqlError.A_COUNT);
        try {
            final long window = Long.parseLong(asked);
            if (window > 0L) {
                return window;
            }
        } catch (final NumberFormatException notANumber) {
            // Said below, as a window of nothing is.
        }
        throw IqlError.of(IqlError.NOT_A_NUMBER, asked);
    }

    /* The tokens without the semicolon that may end a statement. */
    private static List<Token> withoutEnd(final List<Token> tokens) {
        if (tokens.isEmpty()) {
            return tokens;
        }
        final List<Token> out = new ArrayList<>(tokens);
        final Token last = out.getLast();
        if (last.type() != Type.STRING && last.text().endsWith(";")) {
            final String text = last.text().substring(0, last.text().length() - 1);
            out.removeLast();
            if (!text.isEmpty()) {
                out.add(new Token(last.type(), text));
            }
        }
        return out;
    }

    private static String textAt(final List<Token> tokens, final int at, final TextKey why, final Object... args) {
        if (at >= tokens.size()) {
            throw IqlError.of(why, args);
        }
        final Token token = tokens.get(at);
        if (token.type() != Type.STRING && token.type() != Type.WORD && token.type() != Type.NUMBER) {
            throw IqlError.of(why, args);
        }
        return token.text();
    }

    private static long countAt(final List<Token> tokens, final int at, final TextKey why) {
        if (at >= tokens.size() || tokens.get(at).type() != Type.NUMBER) {
            throw IqlError.of(why);
        }
        try {
            final long count = Long.parseLong(tokens.get(at).text());
            if (count <= 0L) {
                throw IqlError.of(IqlError.NOT_A_NUMBER, tokens.get(at).text());
            }
            return count;
        } catch (final NumberFormatException tooBig) {
            throw IqlError.of(IqlError.NOT_A_NUMBER, tokens.get(at).text());
        }
    }

    private static OperationPriority priorityAt(final List<Token> tokens, final int at) {
        if (at >= tokens.size()) {
            throw IqlError.of(IqlError.EXPECTED, IqlError.A_LEVEL);
        }
        final Token level = tokens.get(at);
        return OperationPriority.fromKeyword(level.text())
                .orElseThrow(() -> IqlError.of(IqlError.UNKNOWN_PRIORITY, level.text()));
    }

    private static boolean word(@Nullable final Token token, final String keyword) {
        return token != null && token.type() == Type.WORD && token.text().equalsIgnoreCase(keyword);
    }

    /** What an AI statement asks for. */
    public enum Verb {
        SAMPLE, TRAIN, INFER, LOAD, UNLOAD
    }

    /** What a SAMPLE reads: stored items, an item's stock from the log, or the plans a database timed. */
    public enum Source {
        ITEMS, STOCK, PLANS
    }
}
