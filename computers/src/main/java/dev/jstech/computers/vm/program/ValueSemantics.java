/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.vm.program;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.IdentityHashMap;
import java.util.Map;

/**
 * What two values being the same means to a program, and what counts as true where a branch asks.
 *
 * <p>Two values are the same when they say the same thing, which for a bool and the number that stands for it means
 * comparing what they both mean rather than what they are. Two structs or two records are the same when everything
 * they hold is, field by field, however far down that goes. The fields are read where they are, never copied, so
 * comparing two values makes nothing the program holds.
 */
final class ValueSemantics {

    private final ProgramImage program;
    private final Heap heap;

    /* How many letters' work comparing the fields of two objects counts as. */
    private static final long OBJECT_LOOKS = 32L;

    ValueSemantics(final ProgramImage program, final Heap heap) {
        this.program = program;
        this.heap = heap;
    }

    /**
     * Whether a value counts as true where a branch asks.
     *
     * <p>The assembly has no constant for a bool: true and false are written as a one and a zero, so a number stands
     * for a bool wherever one was meant, and zero is the false one.
     */
    static boolean truth(final Object value) {
        if (value instanceof Boolean flag) {
            return flag;
        }
        if (value instanceof Number number) {
            return number.longValue() != 0;
        }
        return value != null;
    }

    /** Whether two values are the same, as an equality test or a branch on one at {@code line} asks. */
    boolean same(final Object left, final Object right, final int line) {
        return this.byFields(left, right) ? this.sameFields((Values.Obj) left, (Values.Obj) right, line)
                : this.alike(left, right, line);
    }

    /* Whether both are of one type that is the value of its fields, a struct or a record. */
    private boolean byFields(final Object left, final Object right) {
        if (!(left instanceof Values.Obj one) || !(right instanceof Values.Obj other)
                || !one.type().equals(other.type())) {
            return false;
        }
        final TypeImage kind = this.program.type(one.type());
        return kind != null && kind.kind().byValue();
    }

    /*
     * Two of them compared field by field, the ones their fields hold after them, by a list rather than by this
     * calling itself: a chain of records may be as long as the program has room for. Two already taken as the same are
     * joined in one group and never compared again, which is what ends it for records that lead back to themselves.
     */
    private boolean sameFields(final Values.Obj left, final Values.Obj right, final int line) {
        final Deque<Values.Obj> lefts = new ArrayDeque<>();
        final Deque<Values.Obj> rights = new ArrayDeque<>();
        final Map<Values.Obj, Values.Obj> groups = new IdentityHashMap<>();
        lefts.push(left);
        rights.push(right);
        while (!lefts.isEmpty()) {
            final Values.Obj one = groupOf(lefts.peek(), groups);
            final Values.Obj other = groupOf(rights.peek(), groups);
            final Map<String, Object> mine = lefts.pop().fields();
            final Map<String, Object> theirs = rights.pop().fields();
            if (one == other) {
                continue;
            }
            groups.put(one, other);
            this.heap.worked(OBJECT_LOOKS, line);
            if (!mine.keySet().equals(theirs.keySet())) {
                return false;
            }
            for (final Map.Entry<String, Object> field : mine.entrySet()) {
                final Object held = field.getValue();
                final Object with = theirs.get(field.getKey());
                if (this.byFields(held, with)) {
                    lefts.push((Values.Obj) held);
                    rights.push((Values.Obj) with);
                } else if (!this.alike(held, with, line) && !(isNaN(held) && isNaN(with))) {
                    // Two fields that are no number at all are the same field, though no such number equals another.
                    return false;
                }
            }
        }
        return true;
    }

    /* The one that stands for the group an object is in, each looked past on the way pointed nearer to it. */
    private static Values.Obj groupOf(final Values.Obj object, final Map<Values.Obj, Values.Obj> groups) {
        Values.Obj at = object;
        for (Values.Obj next = groups.get(at); next != null; next = groups.get(at)) {
            final Values.Obj after = groups.get(next);
            if (after != null) {
                groups.put(at, after);
            }
            at = next;
        }
        return at;
    }

    /* Whether two values that are not both structs or records of one type are the same. */
    private boolean alike(final Object left, final Object right, final int line) {
        if (isNumber(left) && isNumber(right)) {
            return Numbers.equal(left, right);
        }
        if (left == right) {
            return true;
        }
        if (left == null || right == null) {
            return false;
        }
        if (left instanceof Boolean || right instanceof Boolean) {
            return truth(left) == truth(right);
        }
        if (left instanceof String one && right instanceof String other) {
            if (one.length() != other.length()) {
                return false;
            }
            this.heap.worked(one.length(), line);
            return one.equals(other);
        }
        return left.equals(right);
    }

    private static boolean isNaN(final Object value) {
        return value instanceof Double real && real.isNaN() || value instanceof Float small && small.isNaN();
    }

    /* A letter is its number, whichever of the two it is held as. */
    private static boolean isNumber(final Object value) {
        return value instanceof Number || value instanceof Character;
    }
}
