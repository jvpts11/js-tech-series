/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.hardware;

import dev.jstech.computers.vm.listing.AsmProgram;
import dev.jstech.computers.vm.listing.Opcode;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IsasTest {

    @Test
    void x86_64_runsWhatWasBuiltForX86() {
        assertTrue(Isas.X86_64.runs(Isas.X86));
    }

    /** An instruction set declared and never added is one no program or saved processor could be read back by. */
    @Test
    void everyIsa_isFoundByItsId() throws IllegalAccessException {
        for (final Field field : Isas.class.getFields()) {
            if (field.getType() == IsaSpec.class) {
                final IsaSpec isa = (IsaSpec) field.get(null);
                assertEquals(Optional.of(isa), Isas.byId(isa.id()), field.getName());
            }
        }
    }

    @Test
    void x86_doesNotRunWhatWasBuiltForX86_64() {
        assertFalse(Isas.X86.runs(Isas.X86_64));
    }

    @Test
    void ia16_runsOnlyItsOwn() {
        assertTrue(Isas.IA_16.runs(Isas.IA_16));
        assertFalse(Isas.IA_16.runs(Isas.X86));
        assertFalse(Isas.IA_16.runs(Isas.X86_64));
    }

    /**
     * Every chip of the line runs what was built for the ones before it, as the real ones did.
     *
     * <p>The newest one reaching the oldest is not written down anywhere: it follows from each one taking on
     * what the one below it ran, which is what keeps a program written for the first machines working on
     * machines two ages later without anybody listing the pairs.
     */
    @Test
    void x86_runsWhatWasBuiltForTheSixteenBitOne() {
        assertTrue(Isas.X86.runs(Isas.IA_16));
        assertTrue(Isas.X86_64.runs(Isas.IA_16));
        assertTrue(Isas.X86_64.runs(Isas.X86));
    }

    /** Quince's three run only what was built for each: a program crosses between them by being built for both. */
    @Test
    void quinceIsas_runOnlyTheirOwn() {
        final List<IsaSpec> quince = List.of(Isas.M68K, Isas.POWERPC, Isas.ARM64);
        for (final IsaSpec one : quince) {
            for (final IsaSpec other : Isas.all()) {
                assertEquals(one.equals(other), one.runs(other), one.name() + " running " + other.name());
            }
        }
        for (final IsaSpec x86 : List.of(Isas.IA_16, Isas.X86, Isas.X86_64)) {
            for (final IsaSpec one : quince) {
                assertFalse(x86.runs(one), x86.name() + " runs nothing built for " + one.name());
            }
        }
    }

    @Test
    void quinceIsas_haveTheirWordSizes() {
        assertEquals(32, Isas.M68K.bits());
        assertEquals(32, Isas.POWERPC.bits());
        assertEquals(64, Isas.ARM64.bits());
    }

    @Test
    void find_takesQuincesByTheNamesTheyAreWrittenUnder() {
        assertEquals(Isas.M68K, Isas.find("68k").orElseThrow());
        assertEquals(Isas.POWERPC, Isas.find("powerpc").orElseThrow());
        assertEquals(Isas.ARM64, Isas.find("jsc:arm64").orElseThrow());
    }

    /** A program of the x86 line never moves to another line, however many bits it has. */
    @Test
    void oldestWith_neverMovesAProgramToAnotherLine() {
        final Map<Opcode, String> addedIn = Map.of(Opcode.CONV_I8, "jsc:x86_64");
        assertEquals(Isas.X86_64, Isas.oldestWith(Isas.X86, EnumSet.of(Opcode.CONV_I8), addedIn));
        assertEquals(Isas.POWERPC, Isas.oldestWith(Isas.POWERPC, EnumSet.of(Opcode.ADD)));
    }

    @Test
    void bits_growWithTheSeries() {
        assertEquals(16, Isas.IA_16.bits());
        assertEquals(32, Isas.X86.bits());
        assertEquals(64, Isas.X86_64.bits());
    }

    @Test
    void of_vintage_isTheSixteenBitOne() {
        assertEquals(Isas.IA_16, Isas.of(HardwareEra.VINTAGE));
    }

    @Test
    void of_legacy_isX86() {
        assertEquals(Isas.X86, Isas.of(HardwareEra.LEGACY));
    }

    @Test
    void of_transitionToTheAdvanced_isX86_64() {
        assertEquals(Isas.X86_64, Isas.of(HardwareEra.TRANSITION));
        assertEquals(Isas.X86_64, Isas.of(HardwareEra.STANDARD));
        assertEquals(Isas.X86_64, Isas.of(HardwareEra.ADVANCED));
    }

    @Test
    void of_exaAndLater_isX86_64Apx() {
        assertEquals(Isas.X86_64_APX, Isas.of(HardwareEra.EXA));
        assertEquals(Isas.X86_64_APX, Isas.of(HardwareEra.SINGULARITY));
    }

    @Test
    void x86_64Apx_runsEveryX86Program() {
        assertTrue(Isas.X86_64_APX.runs(Isas.X86_64));
        assertTrue(Isas.X86_64_APX.runs(Isas.X86));
    }

    @Test
    void byId_findsTheOnesThisModBrings() {
        assertEquals(Isas.IA_16, Isas.byId("jsc:ia_16").orElseThrow());
        assertEquals(Isas.X86, Isas.byId("jsc:x86").orElseThrow());
        assertEquals(Isas.X86_64, Isas.byId("jsc:x86_64").orElseThrow());
    }

    @Test
    void byId_anIdNoModBrought_isEmpty() {
        assertTrue(Isas.byId("other:risc").isEmpty());
    }

    @Test
    void all_holdTheThreeThisModBrings_oldestFirst() {
        final List<IsaSpec> all = Isas.all();
        assertTrue(all.containsAll(List.of(Isas.IA_16, Isas.X86, Isas.X86_64)));
        assertTrue(all.indexOf(Isas.IA_16) < all.indexOf(Isas.X86)
                && all.indexOf(Isas.X86) < all.indexOf(Isas.X86_64),
                "the series is listed in the order it was built: " + all);
    }

    @Test
    void find_takesAnIdOrTheNameItIsWrittenUnder() {
        assertEquals(Isas.X86_64, Isas.find("jsc:x86_64").orElseThrow());
        assertEquals(Isas.X86_64, Isas.find("x86-64").orElseThrow());
        assertEquals(Isas.X86_64, Isas.find("X86-64").orElseThrow());
        assertEquals(Isas.IA_16, Isas.find("IA-16").orElseThrow());
        assertEquals("IA-16", Isas.IA_16.name());
    }

    @Test
    void find_somethingNoModBrought_isEmpty() {
        assertTrue(Isas.find("risc").isEmpty());
    }

    /*
     * The listing format falls back to 32-bit x86 for a program that names no instruction set, and it holds that
     * name itself because the virtual machine is not allowed to know the hardware. This is the seam where the two
     * spellings are held together.
     */
    @Test
    void x86_isWhatAListingFallsBackTo() {
        assertEquals(Isas.X86.id(), AsmProgram.DEFAULT_ISA);
    }

    @Test
    void add_anIdAlreadyTaken_isRefused() {
        final IsaSpec impostor = new IsaSpec("jsc:x86", "x86", 64, Set.of("jsc:x86"));
        assertThrows(IllegalStateException.class, () -> Isas.add(impostor));
    }

    @Test
    void add_theSameIsaTwice_isLetThrough() {
        Isas.add(Isas.X86);
        assertEquals(Isas.X86, Isas.byId("jsc:x86").orElseThrow());
    }

    /**
     * Nothing has been added to a later instruction set yet, so every instruction there is belongs to the oldest.
     *
     * <p>This is the answer being right rather than the question going unasked, and it is what makes a program
     * built today run on the oldest machine of its line instead of only on the newest.
     */
    @Test
    void oldestWith_everyInstructionThereIs_isStillTheOldestOfTheLine() {
        assertEquals(Isas.X86, Isas.oldestWith(Isas.X86, EnumSet.allOf(Opcode.class)));
        assertTrue(Isas.has(Isas.X86, Opcode.ADD));
    }

    /**
     * A program starting at the oldest machine stays there, though newer ones would take it.
     *
     * <p>Both chips above it run its programs, so both are candidates and neither is chosen: choosing the
     * oldest is what makes one program serve all three ages instead of only the age it was compiled on.
     */
    @Test
    void oldestWith_staysAtTheOldestEvenWhereNewerOnesWouldTakeIt() {
        assertTrue(Isas.X86.runs(Isas.IA_16), "the newer ones are candidates");
        assertEquals(Isas.IA_16, Isas.oldestWith(Isas.IA_16, EnumSet.of(Opcode.ADD)));
    }

    /** Going the other way is not offered: a program of a later chip never drifts down to an earlier one. */
    @Test
    void oldestWith_neverMovesAProgramDownToAnEarlierChip() {
        assertEquals(Isas.X86, Isas.oldestWith(Isas.X86, EnumSet.of(Opcode.ADD)));
        assertFalse(Isas.IA_16.runs(Isas.X86), "which is why the oldest of all is not a candidate for it");
    }

    /**
     * A program that reaches for something only a later instruction set has is built for that one, and no further.
     *
     * <p>The table the mod keeps is empty until a later cycle writes in it, so this hands the choosing a table
     * that says something. Both halves matter: a program that stays within the older one has to stay there, or
     * every program would drift up to the newest chip and stop running on the machines it was written for.
     */
    @Test
    void oldestWith_aProgramThatReachesForSomethingNewer_movesUpToIt() {
        final Map<Opcode, String> addedIn = Map.of(Opcode.CONV_I8, "jsc:x86_64");
        assertEquals(Isas.X86_64, Isas.oldestWith(Isas.X86, EnumSet.of(Opcode.ADD, Opcode.CONV_I8), addedIn));
        assertEquals(Isas.X86, Isas.oldestWith(Isas.X86, EnumSet.of(Opcode.ADD, Opcode.SUB), addedIn));
    }
}
