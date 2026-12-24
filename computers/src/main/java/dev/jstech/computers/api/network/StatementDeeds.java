/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.network;

import dev.jstech.computers.program.iql.IIqlRequest;
import dev.jstech.computers.program.iql.IqlComposed;
import dev.jstech.computers.program.iql.IqlDefinition;
import dev.jstech.computers.program.iql.IqlDefinitionParser;
import dev.jstech.computers.program.iql.IqlFederatedMove;
import dev.jstech.computers.program.iql.IqlLifecycle;
import dev.jstech.computers.program.iql.IqlOperation;
import dev.jstech.computers.program.iql.IqlParseResult;
import dev.jstech.computers.program.iql.IqlParser;
import dev.jstech.computers.program.iql.IqlPlace;
import dev.jstech.computers.program.iql.IqlVerb;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.jetbrains.annotations.ApiStatus;

/**
 * What a statement to a network would do, read by the parser that would run it and run by nobody: for whoever has to
 * say yes or no to a statement before it goes, which no list of words stands in for. Pure logic, no world needed.
 */
@ApiStatus.Experimental
public final class StatementDeeds {

    private StatementDeeds() {
    }

    /**
     * One thing a statement does.
     *
     * @param verb       the language's word for it, in lower case: {@code query}, {@code send}, {@code create}...
     * @param network    the other network it hands things to or takes them from, by the name it gives; empty for none
     * @param everything whether it names no item, and so is about all there is
     */
    public record Deed(String verb, String network, boolean everything) {
    }

    /**
     * All that {@code statement} does, in order: each step of a composed request with the verbs in front of it, and
     * for a procedure or a job that it creates, what those do when they run. Empty for one the network would not
     * take, and for one that keeps something this cannot read, which is then not known to be harmless.
     */
    public static List<Deed> of(final String statement) {
        final IqlParseResult read;
        try {
            read = IqlParser.tryParse(statement);
        } catch (final IllegalArgumentException refused) {
            return List.of();
        }
        if (!read.ok()) {
            return List.of();
        }
        if (read.isDefinition()) {
            return defined(read.definition());
        }
        if (read.isRequest()) {
            return requested(read.request(), statement);
        }
        if (read.isFederated()) {
            final IqlFederatedMove move = read.federated();
            return List.of(new Deed(word(IqlVerb.MOVE), move.network(), move.everything()));
        }
        return List.of(read.operation() == null ? new Deed(first(statement), "", false) : done(read.operation()));
    }

    /* A view only reads. A procedure and a job do later what their body says, which is theirs to be asked about. */
    private static List<Deed> defined(final IqlDefinition definition) {
        final List<Deed> out = new ArrayList<>();
        out.add(new Deed(definition.verb().name().toLowerCase(Locale.ROOT), "", false));
        if (definition.verb() == IqlDefinition.Verb.CREATE) {
            for (final String each : IqlDefinitionParser.splitBody(definition.body())) {
                final List<Deed> inside = of(each);
                if (inside.isEmpty()) {
                    return List.of();
                }
                out.addAll(inside);
            }
        }
        return List.copyOf(out);
    }

    private static List<Deed> requested(final IIqlRequest request, final String statement) {
        if (request instanceof IqlComposed composed) {
            final List<Deed> out = new ArrayList<>();
            for (final IqlComposed.Step step : composed.steps()) {
                step.preps().forEach(prep -> out.add(new Deed(prep.serializedName(), "", false)));
                out.add(done(step.action()));
            }
            return List.copyOf(out);
        }
        if (request instanceof IqlLifecycle lifecycle) {
            return List.of(new Deed(lifecycle.action().name().toLowerCase(Locale.ROOT), "", false));
        }
        return List.of(new Deed(first(statement), "", false));
    }

    private static Deed done(final IqlOperation operation) {
        final IqlPlace beyond = operation.options().place();
        // A place with no name of its own (any network that has it, the ME network) goes by its kind.
        final String network = !beyond.given() ? "" : beyond.name().isEmpty()
                ? beyond.kind().name().toLowerCase(Locale.ROOT) : beyond.name();
        return new Deed(word(operation.verb()), network, operation.pattern().isEmpty() && (operation.item().isEmpty()
                || operation.isAnyItem()));
    }

    private static String word(final IqlVerb verb) {
        return verb.name().toLowerCase(Locale.ROOT);
    }

    /* The word a statement of a kind of its own begins with, which says what it does: SET, RUN, TRAIN, EXPORT. */
    private static String first(final String statement) {
        return statement.strip().split("\\s+", 2)[0].toLowerCase(Locale.ROOT);
    }
}
