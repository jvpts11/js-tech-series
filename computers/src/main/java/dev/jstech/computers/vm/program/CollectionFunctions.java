/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.vm.program;

import dev.jstech.computers.vm.system.IPureContext;
import dev.jstech.computers.vm.system.IPureFunction;
import dev.jstech.computers.vm.system.IntrinsicRegistry;
import dev.jstech.computers.vm.system.IntrinsicTypes;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;

/**
 * What the language does with its collections: a list and a map, and the third version's queue, stack and set.
 *
 * <p>Every call is made on the collection itself, and whatever it did, the collection weighs afterwards what it then
 * holds, so a list that grows is paid for as it grows.
 */
@TextHolder
final class CollectionFunctions {

    private static final String LIST = IntrinsicTypes.LIST;
    private static final String MAP = IntrinsicTypes.MAP;
    private static final String NOTHING = "void";
    private static final String FLAG = "bool";
    private static final String WHOLE = "int";
    private static final TextKey NO_LIST = TextKey.of("jsc.vm.collection_functions.no_list", "there is no list here");
    private static final TextKey NO_MAP = TextKey.of("jsc.vm.collection_functions.no_map", "there is no map here");
    private static final TextKey EMPTY_QUEUE = TextKey.of("jsc.vm.collection_functions.empty_queue",
            "the queue is empty");
    private static final TextKey EMPTY_STACK = TextKey.of("jsc.vm.collection_functions.empty_stack",
            "the stack is empty");
    private static final String QUEUE = "Queue";
    private static final String STACK = "Stack";
    private static final String SET = "Set";
    /* How many places of a queue move along, when its front is taken, for the work of reading one letter. */
    private static final int MOVED_A_LOOK = 8;

    private CollectionFunctions() {
    }

    static void register(final IntrinsicRegistry.Builder registry) {
        registry.onObject(LIST, "Add", NOTHING, onList((context, held, arguments, line) -> {
            held.items().add(arguments[0]);
            return null;
        }), "T");
        registry.onObject(LIST, "Insert", NOTHING, onList((context, held, arguments, line) -> {
            context.worked(held.size(), line);
            held.insert(Numbers.toInt(arguments[0]), arguments[1], line);
            return null;
        }), WHOLE, "T");
        registry.onObject(LIST, "RemoveAt", NOTHING, onList((context, held, arguments, line) -> {
            context.worked(held.size(), line);
            held.removeAt(Numbers.toInt(arguments[0]), line);
            return null;
        }), WHOLE);
        registry.onObject(LIST, "Remove", FLAG, onList((context, held, arguments, line) -> {
            final int at = placeOf(context, held, arguments[0], line);
            if (at >= 0) {
                held.items().remove(at);
            }
            return at >= 0;
        }), "T");
        registry.onObject(LIST, "Clear", NOTHING, onList((context, held, arguments, line) -> {
            held.items().clear();
            return null;
        }));
        registry.onObject(LIST, "Contains", FLAG, onList((context, held, arguments, line) ->
                placeOf(context, held, arguments[0], line) >= 0), "T");
        registry.onObject(LIST, "IndexOf", WHOLE, onList((context, held, arguments, line) ->
                placeOf(context, held, arguments[0], line)), "T");
        registry.onObject(LIST, "Get", "T", onList((context, held, arguments, line) ->
                held.get(Numbers.toInt(arguments[0]), line)), WHOLE);
        registry.onObject(LIST, "Set", NOTHING, onList((context, held, arguments, line) -> {
            held.set(Numbers.toInt(arguments[0]), arguments[1], line);
            return null;
        }), WHOLE, "T");
        registry.onObject(LIST, "Sort", NOTHING, onList((context, held, arguments, line) -> {
            context.worked(held.size(), line);
            held.items().sort((left, right) -> {
                context.worked(left instanceof String one && right instanceof String other
                        ? Math.min(one.length(), other.length()) + 1L : 1L, line);
                return compare(left, right);
            });
            return null;
        }));

        registry.onObject(MAP, "Put", NOTHING, onMap((context, held, arguments, line) -> {
            held.entries().put(arguments[0], arguments[1]);
            return null;
        }), "K", "V");
        registry.onObject(MAP, "Get", "V", onMap((context, held, arguments, line) ->
                held.entries().get(arguments[0])), "K");
        registry.onObject(MAP, "ContainsKey", FLAG, onMap((context, held, arguments, line) ->
                held.entries().containsKey(arguments[0])), "K");
        /*
         * A key can hold nothing and still be there, so these answer whether the key is there. A missing key leaves
         * the value empty, and the call fills it in with what a variable of its type starts with.
         */
        registry.onObject(MAP, "TryGet", FLAG, onMap((context, held, arguments, line) -> {
            final boolean there = held.entries().containsKey(arguments[0]);
            arguments[1] = there ? held.entries().get(arguments[0]) : null;
            return there;
        }), "K", "out V");
        registry.onObject(MAP, "Remove", FLAG, onMap((context, held, arguments, line) -> {
            final boolean there = held.entries().containsKey(arguments[0]);
            held.entries().remove(arguments[0]);
            return there;
        }), "K");
        registry.onObject(MAP, "Keys", "List<K>", onMap((context, held, arguments, line) ->
                listOf(context, held.entries().keySet(), line)));
        registry.onObject(MAP, "Values", "List<V>", onMap((context, held, arguments, line) ->
                listOf(context, held.entries().values(), line)));
        queuesAndStacks(registry);
        sets(registry);
    }

    /*
     * The third version's queue and stack, each a list underneath: a queue gives back its first element, a stack its
     * last. Taking from an empty one halts, as C#'s do.
     */
    private static void queuesAndStacks(final IntrinsicRegistry.Builder registry) {
        registry.onObject(QUEUE, "Enqueue", NOTHING, onList((context, held, arguments, line) -> {
            held.items().add(arguments[0]);
            return null;
        }), "T");
        registry.onObject(QUEUE, "Dequeue", "T", onList((context, held, arguments, line) -> {
            context.worked(held.size() / MOVED_A_LOOK, line);
            return held.items().remove(first(held, EMPTY_QUEUE, line));
        }));
        registry.onObject(QUEUE, "Peek", "T", onList((context, held, arguments, line) ->
                held.items().get(first(held, EMPTY_QUEUE, line))));
        registry.onObject(STACK, "Push", NOTHING, onList((context, held, arguments, line) -> {
            held.items().add(arguments[0]);
            return null;
        }), "T");
        registry.onObject(STACK, "Pop", "T", onList((context, held, arguments, line) ->
                held.items().remove(last(held, line))));
        registry.onObject(STACK, "Peek", "T", onList((context, held, arguments, line) ->
                held.items().get(last(held, line))));
        for (final String type : List.of(QUEUE, STACK)) {
            registry.onObject(type, "Clear", NOTHING, onList((context, held, arguments, line) -> {
                held.items().clear();
                return null;
            }));
            registry.onObject(type, "Contains", FLAG, onList((context, held, arguments, line) ->
                    placeOf(context, held, arguments[0], line) >= 0), "T");
        }
    }

    /* The third version's set, a map whose keys are its members. */
    private static void sets(final IntrinsicRegistry.Builder registry) {
        registry.onObject(SET, "Add", FLAG, onMap((context, held, arguments, line) ->
                held.entries().putIfAbsent(arguments[0], Boolean.TRUE) == null), "T");
        registry.onObject(SET, "Remove", FLAG, onMap((context, held, arguments, line) ->
                held.entries().remove(arguments[0]) != null), "T");
        registry.onObject(SET, "Contains", FLAG, onMap((context, held, arguments, line) ->
                held.entries().containsKey(arguments[0])), "T");
        registry.onObject(SET, "Clear", NOTHING, onMap((context, held, arguments, line) -> {
            held.entries().clear();
            return null;
        }));
        registry.onObject(SET, "Items", "List<T>", onMap((context, held, arguments, line) ->
                listOf(context, held.entries().keySet(), line)));
    }

    /*
     * Where a value first is in a list, or -1. Every look is paid for, and a text as long as the one looked for by its
     * length too, before the two are compared: the same long text may be in a list any number of times.
     */
    private static int placeOf(final IPureContext context, final Values.ListValue held, final Object wanted,
                               final int line) {
        final List<Object> items = held.items();
        context.worked(items.size(), line);
        for (int at = 0; at < items.size(); at++) {
            final Object one = items.get(at);
            if (one == wanted) {
                return at;
            }
            if (one instanceof String text && wanted instanceof String other) {
                if (text.length() != other.length()) {
                    continue;
                }
                context.worked(text.length(), line);
            }
            if (one != null && one.equals(wanted)) {
                return at;
            }
        }
        return -1;
    }

    /* Where the front of a queue is, or a halt when there is nothing in it. */
    private static int first(final Values.ListValue held, final TextKey empty, final int line) {
        if (held.items().isEmpty()) {
            throw new Halt(Halt.Reason.REFUSED, line, empty.text());
        }
        return 0;
    }

    /* Where the top of a stack is, or a halt when there is nothing on it. */
    private static int last(final Values.ListValue held, final int line) {
        if (held.items().isEmpty()) {
            throw new Halt(Halt.Reason.REFUSED, line, EMPTY_STACK.text());
        }
        return held.items().size() - 1;
    }

    /** A call on a list: made on anything that is not one, it halts. */
    private static IPureFunction onList(final IListCall call) {
        return (context, target, arguments, line) -> {
            if (!(target instanceof Values.ListValue held)) {
                throw new Halt(Halt.Reason.NO_OBJECT, line, NO_LIST.text());
            }
            final Object answer = call.call(context, held, arguments, line);
            context.resize(held, held.bytes(), line);
            return answer;
        };
    }

    /** A call on a map: made on anything that is not one, it halts. */
    private static IPureFunction onMap(final IMapCall call) {
        return (context, target, arguments, line) -> {
            if (!(target instanceof Values.MapValue held)) {
                throw new Halt(Halt.Reason.NO_OBJECT, line, NO_MAP.text());
            }
            final Object answer = call.call(context, held, arguments, line);
            context.resize(held, held.bytes(), line);
            return answer;
        };
    }

    private static Object listOf(final IPureContext context, final Iterable<Object> values, final int line) {
        final Values.ListValue made = new Values.ListValue();
        context.allocate(made, made.bytes(), line);
        for (final Object value : values) {
            made.items().add(value);
        }
        context.worked(made.size(), line);
        context.resize(made, made.bytes(), line);
        return made;
    }

    /*
     * One order over everything a list can hold, or the sort gives up part way through: numbers by value
     * come first, then text in order, then anything else, which keeps the place it had.
     */
    private static int compare(final Object left, final Object right) {
        final int kinds = Integer.compare(rank(left), rank(right));
        if (kinds != 0) {
            return kinds;
        }
        return switch (rank(left)) {
            case 0 -> Numbers.compare(left, right);
            case 1 -> ((String) left).compareTo((String) right);
            default -> 0;
        };
    }

    /** Where a kind of value falls in a sort: 0 for a number, 1 for text, 2 for anything else. */
    private static int rank(final Object value) {
        if (value instanceof Number || value instanceof Character) {
            return 0;
        }
        return value instanceof String ? 1 : 2;
    }

    @FunctionalInterface
    private interface IListCall {
        Object call(IPureContext context, Values.ListValue held, Object[] arguments, int line);
    }

    @FunctionalInterface
    private interface IMapCall {
        Object call(IPureContext context, Values.MapValue held, Object[] arguments, int line);
    }
}
