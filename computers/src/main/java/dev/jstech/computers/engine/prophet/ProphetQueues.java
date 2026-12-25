/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.engine.prophet;

import dev.jstech.computers.database.SystemTables;
import dev.jstech.computers.program.IqlEngine;
import dev.jstech.computers.program.iql.IqlTable;
import dev.jstech.core.text.Text;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Advanced Queuing, the Prophet Database's message queues between programs (computers/docs/design/databases.md): a
 * program puts a message on a queue and another takes the oldest off, through the studio, a job or a Sigma# script's
 * connection, each message kept until it is taken, with when and by whom it came.
 */
final class ProphetQueues {

    private static final List<String> COLUMNS = List.of("queue", "waiting", "oldest");
    private static final List<String> MESSAGE_COLUMNS = List.of("message", "from", "at");
    private static final long TICKS_PER_SECOND = 20L;

    private ProphetQueues() {
    }

    static IqlEngine.Outcome queue(final ProphetContext ctx, final IProphetCommand.Queue queue) {
        final Map<String, Deque<ProphetEstate.Message>> queues = ctx.estate().queues();
        final String name = key(queue.name());
        if (!queue.create()) {
            if (queues.remove(name) == null) {
                return ProphetContext.fail(ProphetDbTexts.QUEUE_MISSING.with(name));
            }
            ctx.save();
            return ProphetContext.ok(ProphetDbTexts.QUEUE_DROPPED.with(name));
        }
        if (queues.containsKey(name)) {
            return ProphetContext.fail(ProphetDbTexts.QUEUE_EXISTS.with(name));
        }
        if (queues.size() >= ProphetEstate.MOST_QUEUES) {
            return ProphetContext.fail(ProphetDbTexts.QUEUES_TOO_MANY.with(ProphetEstate.MOST_QUEUES));
        }
        queues.put(name, new ArrayDeque<>());
        ctx.save();
        return ProphetContext.ok(ProphetDbTexts.QUEUE_CREATED.with(name));
    }

    static IqlEngine.Outcome enqueue(final ProphetContext ctx, final IProphetCommand.Enqueue enqueue) {
        final String name = key(enqueue.name());
        final Deque<ProphetEstate.Message> messages = ctx.estate().queues().get(name);
        if (messages == null) {
            return ProphetContext.fail(ProphetDbTexts.QUEUE_MISSING.with(name));
        }
        if (enqueue.message().length() > ProphetEstate.MOST_MESSAGE_CHARS) {
            return ProphetContext.fail(ProphetDbTexts.MESSAGE_TOO_LONG.with(ProphetEstate.MOST_MESSAGE_CHARS));
        }
        if (messages.size() >= ProphetEstate.MOST_MESSAGES) {
            return ProphetContext.fail(ProphetDbTexts.QUEUE_FULL.with(name, messages.size()));
        }
        // Signed by name, as whoever takes it reads it, when the one who sent it may have left the server.
        messages.addLast(new ProphetEstate.Message(ctx.level().getGameTime(),
                SystemTables.whoIs(ctx.level(), ctx.actor()).english(), enqueue.message()));
        ctx.save();
        return ProphetContext.ok(ProphetDbTexts.ENQUEUED.with(name, messages.size()));
    }

    static IqlEngine.Outcome dequeue(final ProphetContext ctx, final IProphetCommand.Dequeue dequeue) {
        final String name = key(dequeue.name());
        final Deque<ProphetEstate.Message> messages = ctx.estate().queues().get(name);
        if (messages == null) {
            return ProphetContext.fail(ProphetDbTexts.QUEUE_MISSING.with(name));
        }
        final ProphetEstate.Message taken = messages.pollFirst();
        if (taken == null) {
            return ProphetContext.fail(ProphetDbTexts.QUEUE_EMPTY.with(name));
        }
        ctx.save();
        final List<List<Text>> rows = List.of(List.of(Text.literal(taken.body()), Text.literal(taken.from()),
                Text.literal(Long.toString(taken.at()))));
        return new IqlEngine.Outcome(true, ProphetDbTexts.DEQUEUED.with(name, taken.body()), List.of(),
                new IqlTable(MESSAGE_COLUMNS, rows));
    }

    static IqlEngine.Outcome show(final ProphetContext ctx) {
        final List<List<Text>> rows = new ArrayList<>();
        final long now = ctx.level().getGameTime();
        ctx.estate().queues().forEach((name, messages) -> {
            final ProphetEstate.Message oldest = messages.peekFirst();
            rows.add(List.of(Text.literal(name), Text.literal(Integer.toString(messages.size())),
                    oldest == null ? Text.EMPTY : ProphetDbTexts.SECONDS.with((now - oldest.at()) / TICKS_PER_SECOND)));
        });
        return new IqlEngine.Outcome(true, ProphetDbTexts.QUEUES_LISTED.with(rows.size()), List.of(),
                new IqlTable(COLUMNS, rows));
    }

    private static String key(final String name) {
        return name.toLowerCase(Locale.ROOT);
    }
}
