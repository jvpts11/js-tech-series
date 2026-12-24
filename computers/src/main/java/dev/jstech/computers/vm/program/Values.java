/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.vm.program;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * What a running program holds.
 *
 * <p>Numbers, bools and characters are the boxed ones Java already has, because they are values and
 * two of them that are equal are the same. Everything else is one of the kinds here, and every one
 * of those is a thing on the heap with a size and a life the program controls.
 */
@TextHolder
public final class Values {

    private static final TextKey NO_PLACE_IN_ARRAY = TextKey.of("jsc.vm.values.no_place_in_array",
            "there is no place %s in an array of %s");
    private static final TextKey NO_PLACE_TO_INSERT = TextKey.of("jsc.vm.values.no_place_to_insert",
            "there is no place %s to insert at in a list of %s");
    private static final TextKey NO_PLACE_IN_LIST = TextKey.of("jsc.vm.values.no_place_in_list",
            "there is no place %s in a list of %s");

    private Values() {
    }

    /** An instance of a class the program declared, or of the object a lambda keeps things in. */
    public static final class Obj {

        private final String type;
        private final Map<String, Object> fields = new LinkedHashMap<>();
        /** The fields INTERCAL's ignore made every write to vanish from, or null while there are none. */
        private Set<String> ignored;

        public Obj(final String type) {
            this.type = type;
        }

        /** Makes every later write the program makes to that field vanish, or count again. */
        public void ignore(final String name, final boolean on) {
            if (on) {
                if (this.ignored == null) {
                    this.ignored = new LinkedHashSet<>();
                }
                this.ignored.add(name);
            } else if (this.ignored != null) {
                this.ignored.remove(name);
                if (this.ignored.isEmpty()) {
                    this.ignored = null;
                }
            }
        }

        /** Whether a write the program makes to that field vanishes. */
        public boolean ignores(final String name) {
            return this.ignored != null && this.ignored.contains(name);
        }

        /** The fields ignored, for writing the object down. */
        public List<String> ignoredFields() {
            return this.ignored == null ? List.of() : List.copyOf(this.ignored);
        }

        /** The name of the class this is one of. */
        public String type() {
            return this.type;
        }

        /** What that field holds. */
        public Object get(final String name) {
            return this.fields.get(name);
        }

        /** Puts something in that field. */
        public void set(final String name, final Object value) {
            this.fields.put(name, value);
        }

        /** Everything it holds, for writing the object down. */
        public Map<String, Object> all() {
            return new LinkedHashMap<>(this.fields);
        }

        /** The fields where they are, for the runtime's own reading without a copy; nothing is changed through it. */
        Map<String, Object> fields() {
            return this.fields;
        }

        @Override
        public String toString() {
            return this.type;
        }
    }

    /** A fixed run of values, all of the same type. */
    public static final class Arr {

        private final String element;
        private final int length;
        /* The places of an array of numbers or letters; null for any other, or once one holds something else. */
        private PackedPlaces packed;
        private Object[] values;

        /** An array whose places start as its type does: zero for a number, false for a bool, nothing for the rest. */
        public Arr(final String element, final int length) {
            this(element, length, "bool".equals(element) ? Boolean.FALSE : null);
        }

        /** An array whose places start holding {@code start}, unless its type is a number's. */
        Arr(final String element, final int length, final Object start) {
            this.element = element;
            this.length = length;
            this.packed = PackedPlaces.of(element, length);
            if (this.packed == null) {
                this.values = new Object[length];
                if (start != null) {
                    Arrays.fill(this.values, start);
                }
            }
        }

        /** The array a save wrote down packed. */
        Arr(final PackedPlaces places) {
            this.element = places.element();
            this.length = places.length();
            this.packed = places.copy();
        }

        /** The type of what it holds. */
        public String element() {
            return this.element;
        }

        /** How many it holds. */
        public int length() {
            return this.length;
        }

        /** What is at that place. */
        public Object get(final int index, final int line) {
            this.check(index, line);
            return this.packed == null ? this.values[index] : this.packed.get(index);
        }

        /** Puts something at that place. */
        public void set(final int index, final Object value, final int line) {
            this.check(index, line);
            if (this.packed != null && this.packed.holds(value)) {
                this.packed.set(index, value);
                return;
            }
            this.loosen();
            this.values[index] = value;
        }

        /**
         * Whether that value can be put in the array as the array is kept now. One that can't, as a number past 255 in
         * an array of bytes, makes every place a reference, which weighs more on the program's heap.
         */
        boolean fits(final Object value) {
            return this.packed == null || this.packed.holds(value);
        }

        /** The places of an array kept packed, or null for one that is not. */
        PackedPlaces packed() {
            return this.packed;
        }

        /** Everything it holds, in order, read off the array as it is asked for. */
        public List<Object> all() {
            return new AbstractList<>() {

                @Override
                public Object get(final int index) {
                    return Arr.this.get(index, 0);
                }

                @Override
                public int size() {
                    return Arr.this.length;
                }
            };
        }

        /** What it reads as in a text: its type, as an object reads as its own. */
        @Override
        public String toString() {
            return this.element + "[]";
        }

        private void check(final int index, final int line) {
            if (index < 0 || index >= this.length) {
                throw new Halt(Halt.Reason.OUT_OF_RANGE, line, NO_PLACE_IN_ARRAY.with(index, this.length),
                        Halt.Thrown.INDEX_OUT_OF_RANGE);
            }
        }

        /* Every place made a reference of its own, once one holds what the packed run has no room for. */
        private void loosen() {
            if (this.packed == null) {
                return;
            }
            this.values = new Object[this.length];
            for (int i = 0; i < this.length; i++) {
                this.values[i] = this.packed.get(i);
            }
            this.packed = null;
        }
    }

    /** A run of values that grows. */
    public static final class ListValue {

        private final List<Object> items = new ArrayList<>();

        /** What it holds, in order. */
        public List<Object> items() {
            return this.items;
        }

        /** How many it holds. */
        public int size() {
            return this.items.size();
        }

        /** What is at that place. */
        public Object get(final int index, final int line) {
            this.check(index, line);
            return this.items.get(index);
        }

        /** Puts something at that place. */
        public void set(final int index, final Object value, final int line) {
            this.check(index, line);
            this.items.set(index, value);
        }

        /** Puts something in at that place, moving what was there one along; the end is a place too. */
        public void insert(final int index, final Object value, final int line) {
            if (index < 0 || index > this.items.size()) {
                throw new Halt(Halt.Reason.OUT_OF_RANGE, line, NO_PLACE_TO_INSERT.with(index, this.items.size()));
            }
            this.items.add(index, value);
        }

        /** Takes out what is at that place, moving what came after it one back. */
        public void removeAt(final int index, final int line) {
            this.check(index, line);
            this.items.remove(index);
        }

        private void check(final int index, final int line) {
            if (index < 0 || index >= this.items.size()) {
                throw new Halt(Halt.Reason.OUT_OF_RANGE, line, NO_PLACE_IN_LIST.with(index, this.items.size()));
            }
        }

        /** What the list costs: its own header and a reference for each thing in it. */
        public long bytes() {
            return Heap.HEADER + (long) Heap.REFERENCE * this.items.size();
        }

        /** What it reads as in a text: the type it is, which keeps no note of what it holds. */
        @Override
        public String toString() {
            return "List";
        }
    }

    /** Values reached by a key. */
    public static final class MapValue {

        private final Map<Object, Object> entries = new LinkedHashMap<>();

        /** What it holds, by key. */
        public Map<Object, Object> entries() {
            return this.entries;
        }

        /** What the map costs: its own header and a pair of references for each entry. */
        public long bytes() {
            return Heap.HEADER + 2L * Heap.REFERENCE * this.entries.size();
        }

        /** What it reads as in a text: the type it is, which keeps no note of what it holds. */
        @Override
        public String toString() {
            return "Map";
        }
    }

    /** One method bound to the object it belongs to. */
    public record Bound(Object target, String owner, String method, List<String> parameters,
                        String returns) {

        public Bound {
            parameters = List.copyOf(parameters);
        }
    }

    /**
     * A handler, or a run of them.
     *
     * <p>Joining two delegates makes a third that calls both in turn, which is what lets an event
     * have more than one listener without the event itself knowing how many.
     */
    public static final class DelegateValue {

        private final String type;
        private final List<Bound> chain;

        public DelegateValue(final String type, final List<Bound> chain) {
            this.type = type;
            this.chain = List.copyOf(chain);
        }

        /** The delegate type this is one of. */
        public String type() {
            return this.type;
        }

        /** The methods it calls, in order. */
        public List<Bound> chain() {
            return this.chain;
        }

        /** What it costs: its header, and a target and a method for each one in the run. */
        public long bytes() {
            return Heap.HEADER + 2L * Heap.REFERENCE * this.chain.size();
        }

        /** What it reads as in a text: its type. */
        @Override
        public String toString() {
            return this.type;
        }
    }
}
