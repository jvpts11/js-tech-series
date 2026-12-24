/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.vm.program;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.sigma.SigmaCompiler;
import dev.jstech.computers.sigma.SourceFile;
import dev.jstech.computers.vm.listing.AsmProgram;
import dev.jstech.computers.vm.listing.AsmReader;
import dev.jstech.computers.vm.listing.ListingProblem;
import java.util.List;
import org.junit.jupiter.api.Test;

class ValueSemanticsTest {

    private static final String SOURCE = "using System.*; namespace Tests; "
            + "struct Point { public int X; public int Y; }\n"
            + "struct Line { public Point A; public Point B; }\n"
            + "class Box { public int X; }\n"
            + "class Monitor : IScript {\n"
            + "    public void OnInit() { }\n"
            + "    public void OnTick() { }\n"
            + "    public void OnDestroy() { }\n}\n";

    private static final ProgramImage PROGRAM = load();

    private static ProgramImage load() {
        final SigmaCompiler.Result built = SigmaCompiler.compile(List.of(new SourceFile("Monitor.sgs", SOURCE)));
        assertTrue(built.ok(), () -> String.join("\n", built.lines()));
        final AsmReader reader = new AsmReader(built.assembly());
        final AsmProgram listing = reader.read();
        assertFalse(reader.hasProblems(), () -> String.join("\n",
                reader.problems().stream().map(ListingProblem::format).toList()));
        return ProgramImage.of(listing);
    }

    /** The name a type goes by in the loaded program, whatever its namespace makes of it. */
    private static String typeNamed(final String simple) {
        for (final TypeImage type : PROGRAM.types()) {
            if (type.name().equals(simple) || type.name().endsWith("." + simple)) {
                return type.name();
            }
        }
        throw new AssertionError("no type " + simple + " in the program");
    }

    private static Values.Obj point(final int x, final int y) {
        final Values.Obj made = new Values.Obj(typeNamed("Point"));
        made.set("X", x);
        made.set("Y", y);
        return made;
    }

    private static Values.Obj line(final Values.Obj a, final Values.Obj b) {
        final Values.Obj made = new Values.Obj(typeNamed("Line"));
        made.set("A", a);
        made.set("B", b);
        return made;
    }

    private static Values.Obj box(final int x) {
        final Values.Obj made = new Values.Obj(typeNamed("Box"));
        made.set("X", x);
        return made;
    }

    private static boolean same(final ValueSemantics values, final Object left, final Object right) {
        return values.same(left, right, 1);
    }

    @Test
    void truth_takesAOneForTrueAndAZeroForFalse() {
        assertTrue(ValueSemantics.truth(true));
        assertTrue(ValueSemantics.truth(1));
        assertTrue(ValueSemantics.truth("iron"), "anything that is there counts as true");
        assertFalse(ValueSemantics.truth(false));
        assertFalse(ValueSemantics.truth(0));
        assertFalse(ValueSemantics.truth(0L));
        assertFalse(ValueSemantics.truth(null));
    }

    @Test
    void same_holdsNothingTheSameOnlyAsNothing() {
        final ValueSemantics values = new ValueSemantics(PROGRAM, new Heap(1L << 20));

        assertTrue(same(values, null, null));
        assertFalse(same(values, null, 0));
        assertFalse(same(values, box(1), null));
    }

    @Test
    void same_readsABoolAndTheNumberStandingForIt() {
        final ValueSemantics values = new ValueSemantics(PROGRAM, new Heap(1L << 20));

        assertTrue(same(values, true, 1));
        assertTrue(same(values, 0, false));
        assertFalse(same(values, true, 0));
    }

    @Test
    void same_comparesTextByWhatItSaysAndNumbersByValueWhateverTheirKind() {
        final ValueSemantics values = new ValueSemantics(PROGRAM, new Heap(1L << 20));

        assertTrue(same(values, "iron", new String("iron")));
        assertFalse(same(values, "iron", "copper"));
        assertTrue(same(values, 1, 1L));
        assertTrue(same(values, 2.0, 2));
        assertFalse(same(values, 1, 2));
    }

    @Test
    void same_comparesTwoStructsFieldByField() {
        final ValueSemantics values = new ValueSemantics(PROGRAM, new Heap(1L << 20));

        assertTrue(same(values, point(1, 2), point(1, 2)));
        assertFalse(same(values, point(1, 2), point(1, 3)));
    }

    @Test
    void same_comparesStructsHoldingStructsAllTheWayDown() {
        final ValueSemantics values = new ValueSemantics(PROGRAM, new Heap(1L << 20));

        assertTrue(same(values, line(point(0, 0), point(4, 5)), line(point(0, 0), point(4, 5))));
        assertFalse(same(values, line(point(0, 0), point(4, 5)), line(point(0, 0), point(4, 6))));
    }

    @Test
    void same_holdsTwoClassObjectsTheSameOnlyWhenTheyAreOne() {
        final ValueSemantics values = new ValueSemantics(PROGRAM, new Heap(1L << 20));
        final Values.Obj one = box(7);

        assertTrue(same(values, one, one));
        assertFalse(same(values, one, box(7)), "a class is compared by which object it is, not by what it holds");
    }

    @Test
    void same_neverHoldsValuesOfDifferentStructTypesTheSame() {
        final ValueSemantics values = new ValueSemantics(PROGRAM, new Heap(1L << 20));

        assertFalse(same(values, point(0, 0), line(null, null)));
    }

    @Test
    void same_leavesTheFieldsItComparesAsTheyWere() {
        final ValueSemantics values = new ValueSemantics(PROGRAM, new Heap(1L << 20));
        final Values.Obj left = point(1, 2);
        final Values.Obj right = point(1, 2);

        same(values, left, right);

        assertTrue(left.all().equals(point(1, 2).all()) && right.all().equals(point(1, 2).all()));
    }

    @Test
    void same_comparesFloatingNumbersAsTheLanguageDoes() {
        final ValueSemantics values = new ValueSemantics(PROGRAM, new Heap(1L << 20));

        assertFalse(same(values, Double.NaN, Double.NaN), "no number at all is not even itself");
        assertTrue(same(values, 0.0, -0.0));
        assertTrue(same(values, 'a', 97), "a letter is its number");
    }

    @Test
    void same_comparesALongChainWithoutCallingItself() {
        final ValueSemantics values = new ValueSemantics(PROGRAM, new Heap(1L << 20));
        Values.Obj left = line(null, null);
        Values.Obj right = line(null, null);
        for (int i = 0; i < 200_000; i++) {
            left = line(left, null);
            right = line(right, null);
        }

        assertTrue(same(values, left, right));
        assertFalse(same(values, left, line(right, null)), "one link longer is another chain");
    }

    @Test
    void same_endsForValuesThatLeadBackToThemselves() {
        final ValueSemantics values = new ValueSemantics(PROGRAM, new Heap(1L << 20));
        final Values.Obj one = line(null, null);
        one.set("A", one);
        final Values.Obj other = line(null, null);
        other.set("A", line(other, null));

        assertTrue(same(values, one, one));
        assertTrue(same(values, one, other), "both are the same line all the way down");
    }

    @Test
    void same_chargesTheProgramForWhatItReads() {
        final Heap heap = new Heap(1L << 20);
        final ValueSemantics values = new ValueSemantics(PROGRAM, heap);

        assertTrue(same(values, "a".repeat(6_400), "a".repeat(6_400)));

        assertEquals(6_400 / Heap.LOOKS_AN_INSTRUCTION, heap.takeWork());
    }
}
