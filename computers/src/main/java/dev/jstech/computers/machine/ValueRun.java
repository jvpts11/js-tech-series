/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.vm.program.Snapshot;
import dev.jstech.computers.vm.program.SnapshotException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.nbt.CompoundTag;

/**
 * A run of a program's values in its save, as two runs of numbers rather than a tag a value: what kind each value is,
 * said once when they are all of one, and its bits. A program with a list of a hundred thousand numbers would
 * otherwise have as many tags made every time the world is saved.
 */
final class ValueRun {

    private static final String KINDS = "kinds";
    private static final String BITS = "bits";
    private static final byte NOTHING = 0;
    private static final byte I4 = 1;
    private static final byte I8 = 2;
    private static final byte R4 = 3;
    private static final byte R8 = 4;
    private static final byte BOOL = 5;
    private static final byte LETTER = 6;
    private static final byte REFERENCE = 7;

    private ValueRun() {
    }

    /** The run as it goes into the save. */
    static CompoundTag write(final List<Snapshot.IValue> values) {
        final byte[] kinds = new byte[values.size()];
        final long[] bits = new long[values.size()];
        boolean alike = true;
        int at = 0;
        for (final Snapshot.IValue value : values) {
            kinds[at] = kindOf(value);
            bits[at] = bitsOf(value);
            alike &= kinds[at] == kinds[0];
            at++;
        }
        final CompoundTag tag = new CompoundTag();
        tag.putByteArray(KINDS, alike && kinds.length > 1 ? Arrays.copyOf(kinds, 1) : kinds);
        tag.putLongArray(BITS, bits);
        return tag;
    }

    /**
     * The run a save holds.
     *
     * @throws SnapshotException for a kind no snapshot writes, or kinds that are not as many as the values
     */
    static List<Snapshot.IValue> read(final CompoundTag tag) {
        final byte[] kinds = tag.getByteArray(KINDS);
        final long[] bits = tag.getLongArray(BITS);
        if (kinds.length != bits.length && kinds.length != 1) {
            throw new SnapshotException("a run of " + bits.length + " values has " + kinds.length + " kinds");
        }
        final List<Snapshot.IValue> values = new ArrayList<>(bits.length);
        for (int i = 0; i < bits.length; i++) {
            values.add(valueFrom(kinds[kinds.length == 1 ? 0 : i], bits[i]));
        }
        return values;
    }

    private static byte kindOf(final Snapshot.IValue value) {
        return switch (value) {
            case Snapshot.IValue.Nothing ignored -> NOTHING;
            case Snapshot.IValue.I4 ignored -> I4;
            case Snapshot.IValue.I8 ignored -> I8;
            case Snapshot.IValue.R4 ignored -> R4;
            case Snapshot.IValue.R8 ignored -> R8;
            case Snapshot.IValue.Bool ignored -> BOOL;
            case Snapshot.IValue.Ch ignored -> LETTER;
            case Snapshot.IValue.Ref ignored -> REFERENCE;
        };
    }

    private static long bitsOf(final Snapshot.IValue value) {
        return switch (value) {
            case Snapshot.IValue.Nothing ignored -> 0L;
            case Snapshot.IValue.I4 number -> number.value();
            case Snapshot.IValue.I8 number -> number.value();
            case Snapshot.IValue.R4 number -> Float.floatToRawIntBits(number.value());
            case Snapshot.IValue.R8 number -> Double.doubleToRawLongBits(number.value());
            case Snapshot.IValue.Bool flag -> flag.value() ? 1L : 0L;
            case Snapshot.IValue.Ch letter -> letter.value();
            case Snapshot.IValue.Ref reference -> reference.id();
        };
    }

    private static Snapshot.IValue valueFrom(final byte kind, final long bits) {
        return switch (kind) {
            case NOTHING -> new Snapshot.IValue.Nothing();
            case I4 -> new Snapshot.IValue.I4((int) bits);
            case I8 -> new Snapshot.IValue.I8(bits);
            case R4 -> new Snapshot.IValue.R4(Float.intBitsToFloat((int) bits));
            case R8 -> new Snapshot.IValue.R8(Double.longBitsToDouble(bits));
            case BOOL -> new Snapshot.IValue.Bool(bits != 0L);
            case LETTER -> new Snapshot.IValue.Ch((char) bits);
            case REFERENCE -> new Snapshot.IValue.Ref((int) bits);
            default -> throw new SnapshotException("no snapshot writes a value of kind " + kind);
        };
    }
}
