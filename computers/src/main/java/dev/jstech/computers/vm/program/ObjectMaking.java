/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.vm.program;

import dev.jstech.computers.vm.listing.AsmType;
import dev.jstech.computers.vm.listing.IOperand;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * Making a program's objects: an instance of one of its types, whose constructor then waits its turn, one the runtime
 * brings with it, an array, and the copy a struct makes of itself; and reaching into an array's places.
 */
@TextHolder
final class ObjectMaking {

    private final Process process;
    private final Heap heap;
    private final ProgramImage program;
    private final CallDispatch calls;

    private static final TextKey NEGATIVE_LENGTH = TextKey.of("jsc.vm.object_making.negative_length",
            "an array cannot have %s places");
    private static final TextKey NO_ARRAY = TextKey.of("jsc.vm.object_making.no_array", "there is no array here");

    ObjectMaking(final Process process, final Heap heap, final ProgramImage program, final CallDispatch calls) {
        this.process = process;
        this.heap = heap;
        this.program = program;
        this.calls = calls;
    }

    /** Makes what a {@code new} line names, taking its arguments off the stack, and puts it on. */
    void newObject(final Frame frame, final ProgramImage.Creation creation, final int line) {
        final List<Object> arguments = CallDispatch.take(frame, creation.outs());
        if (creation.handled() != null) {
            frame.push(creation.handled().make(this.process, arguments, line));
            return;
        }
        frame.push(creation.type() == null
                ? this.brought(creation.made().owner().value(), arguments, line)
                : this.instance(creation.type(), creation.constructor(), arguments, line));
    }

    /**
     * A copy of a struct: a new object holding what the old one holds, counted like any other. A value
     * that is not a struct, null included, is handed back as it is, since there is nothing to copy.
     */
    Object copyOf(final Object value, final int line) {
        return this.copyOf(value, line, new IdentityHashMap<>());
    }

    /**
     * An instance of the type named: the program's own, with the constructor taking that many arguments queued, or
     * one the runtime brings.
     */
    Object instance(final String type, final List<Object> arguments, final int line) {
        final TypeImage known = this.program.type(type);
        if (known == null) {
            return this.brought(type, arguments, line);
        }
        return this.instance(known, known.constructor(arguments.size()), arguments, line);
    }

    private Values.Obj instance(final TypeImage type, final MethodImage constructor, final List<Object> arguments,
                                final int line) {
        final Values.Obj made = new Values.Obj(type.name());
        type.start(made);
        this.heap.allocate(made, type.instanceSize(), line);
        if (constructor != null) {
            this.calls.enter(constructor, made, arguments, line);
        }
        return made;
    }

    /**
     * One of the things the runtime brings, made by the name of its type: a window or a widget, one of the core's
     * objects, and anything else a list.
     */
    private Object brought(final String type, final List<Object> arguments, final int line) {
        final String bare = type.contains("<") ? type.substring(0, type.indexOf('<')) : type;
        final IObjectMaker widget = WidgetObjects.find(bare);
        if (widget != null) {
            return widget.make(this.process, arguments, line);
        }
        final IObjectMaker core = CoreObjects.find(bare);
        return (core != null ? core : CoreObjects.find("List")).make(this.process, arguments, line);
    }

    /** Makes an array of the element type, as long as the number on top of the stack says, and puts it on. */
    void newArray(final Frame frame, final IOperand.Type element, final int line) {
        final int length = Numbers.toInt(frame.pop());
        if (length < 0) {
            throw new Halt(Halt.Reason.OUT_OF_RANGE, line, NEGATIVE_LENGTH.with(length));
        }
        final String type = element.name().value();
        final long bytes = Heap.HEADER + (long) Heap.sizeOf(type) * length;
        // The budget is asked first: an array of two billion places would be made in the game's own memory before
        // the budget had a word, and running out of that is no halt the program can be told about.
        this.heap.reserve(bytes, line);
        final TypeImage known = this.program.type(type);
        final Values.Arr made = known != null && known.kind() == AsmType.Kind.ENUM
                ? new Values.Arr(type, length, 0) : new Values.Arr(type, length);
        this.heap.allocate(made, bytes, line);
        this.heap.worked(length, line);
        // A place of structs is never nothing: each starts as an empty one, as a struct field does.
        if (known != null && known.kind() == AsmType.Kind.STRUCT) {
            for (int place = 0; place < length; place++) {
                made.set(place, this.empty(known, line), line);
            }
        }
        frame.push(made);
    }

    /** Reads the place of an array the stack names and puts what it holds on. */
    void loadElement(final Frame frame, final int line) {
        final int index = Numbers.toInt(frame.pop());
        frame.push(this.array(frame.pop(), line).get(index, line));
    }

    /** Writes the value on top of the stack into the place of an array beneath it. */
    void storeElement(final Frame frame, final int line) {
        final Object value = frame.pop();
        final int index = Numbers.toInt(frame.pop());
        final Values.Arr array = this.array(frame.pop(), line);
        if (!array.fits(value)) {
            // Its places turn into references, which the program has to have room for.
            this.heap.resize(array, Heap.HEADER + (long) Heap.REFERENCE * array.length(), line);
        }
        array.set(index, value, line);
    }

    /** The array a value is, or a halt when it is none. */
    Values.Arr array(final Object value, final int line) {
        if (this.heap.alive(value, line) instanceof Values.Arr array) {
            return array;
        }
        throw new Halt(Halt.Reason.NO_OBJECT, line, NO_ARRAY.text());
    }

    /*
     * A struct holding what its fields start as, the structs in it empty too, none of its own values run: what a place
     * of an array holds before the program puts anything in it. The heap ends a listing whose struct holds itself.
     */
    private Values.Obj empty(final TypeImage type, final int line) {
        final Values.Obj made = new Values.Obj(type.name());
        type.start(made);
        this.heap.allocate(made, type.instanceSize(), line);
        this.heap.worked(1, line);
        for (final Map.Entry<String, TypeImage> held : type.structs().entrySet()) {
            made.set(held.getKey(), this.empty(held.getValue(), line));
        }
        return made;
    }

    /*
     * The copy of a struct, keeping the copies already made: a struct met a second time, through a field that points
     * back at one being copied or at one copied before, is the copy made of it, so a cycle ends and what two fields
     * shared they still share.
     */
    private Object copyOf(final Object value, final int line, final Map<Values.Obj, Values.Obj> copies) {
        if (!(value instanceof Values.Obj original)) {
            return value;
        }
        final TypeImage known = this.program.type(original.type());
        if (known == null || known.kind() != AsmType.Kind.STRUCT) {
            return value;
        }
        final Values.Obj already = copies.get(original);
        if (already != null) {
            return already;
        }
        final Values.Obj made = new Values.Obj(original.type());
        this.heap.allocate(made, known.instanceSize(), line);
        copies.put(original, made);
        for (final Map.Entry<String, Object> field : original.all().entrySet()) {
            made.set(field.getKey(), this.copyOf(field.getValue(), line, copies));
        }
        return made;
    }
}
