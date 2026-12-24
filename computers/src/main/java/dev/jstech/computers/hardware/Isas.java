/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.hardware;

import dev.jstech.computers.sigma.LanguageLevel;
import dev.jstech.computers.vm.listing.Opcode;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.EraTable;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.util.DeclarationError;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * The instruction set architectures (ISAs) this mod brings, and the place a mod adds one of its own.
 *
 * <p>Each of the x86 chips runs what was built for the ones before it, as the real ones did, and none of them
 * runs what was built for the ones after. So a program written for the oldest machine of the line keeps working
 * on every machine that came later, and a Vintage computer stays a machine of its time: it runs the programs of
 * its own age and nothing newer, however slowly a newer one would have run them.
 *
 * <p>ISAs are added while the game is setting up and only read afterwards; when the mod grows a proper
 * registration event, in the API step, this is what moves behind it.
 */
public final class Isas {

    /** IA-16, the 16-bit x86 of the first machines, and the only thing they run. */
    public static final IsaSpec IA_16 = own("ia_16", "IA-16", 16);

    /**
     * The 32-bit x86, which runs what was built for the 16-bit one as well as its own.
     *
     * <p>The real 386 ran what an 8086 ran, and that is the whole character of this family: a program built for
     * the oldest machine of the line keeps working on every machine after it, and never the other way about. It
     * is also what lets one program serve all three ages, since the smaller language builds for the oldest.
     */
    public static final IsaSpec X86 = own("x86", "x86", 32, IA_16);

    /** The 64-bit x86, which runs what was built for the 32-bit one as well as its own. */
    public static final IsaSpec X86_64 = own("x86_64", "x86-64", 64, X86);

    /*
     * Quince's three (computers/docs/design/quince.md): the 68000's of its first machine, the PowerPC of its Legacy
     * ones and the ARM64 of its own chips. Each runs only what was built for it, so a program crosses from one to
     * another by being built for both, or through a translator the system carries (IsaTranslators).
     */
    /** The 68k of the Motoroller 68000, 32-bit from the first. */
    public static final IsaSpec M68K = own("m68k", "68k", 32);

    /** The PowerPC of the PowerQ G3 and G4. */
    public static final IsaSpec POWERPC = own("powerpc", "PowerPC", 32);

    /** The ARM64 of Quince's own chips, the Q1 to the Q3: ARMv8, AArch64. */
    public static final IsaSpec ARM64 = own("arm64", "ARM64", 64);

    /**
     * The x86-64 of the Exa, with the extensions Intel and AMD's x86 group standardised (APX and AVX10), first on
     * Diamond Rapids and Nova Lake (computers/docs/design/eras.md): it runs everything the x86 line built before it,
     * and what is built for it runs on nothing older.
     */
    public static final IsaSpec X86_64_APX = own("x86_64_apx", "x86-64 APX", 64, X86_64);

    /*
     * The other platforms, each born, grown and gone as the real one (computers/docs/design/hardware.md): Sun's SPARC,
     * Integra's Itanic and ARM beyond Quince. None runs another's programs as they are: a program crosses by being
     * built for both, or through a translator, as x86 programs run on an Itanic through its own emulation.
     */
    /** SPARC V7, the first SPARC, the Sun-4c's: the SPARC 25 soldered on the SPARKstation 1's board. */
    public static final IsaSpec SPARC_V7 = own("sparc_v7", "SPARC V7", 32);

    /**
     * SPARC V8, the 32-bit SPARC of the later SPARKstations, the SuperSPARK and the microSPARK, which runs what was
     * built for V7 as well.
     */
    public static final IsaSpec SPARC_V8 = own("sparc_v8", "SPARC V8", 32, SPARC_V7);

    /** SPARC V9, the 64-bit SPARC of the UltraSPARK on, which runs what was built for V8 as well. */
    public static final IsaSpec SPARC_V9 = own("sparc_v9", "SPARC V9", 64, SPARC_V8);

    /** IA-64, the Itanic's own instruction set, which runs nothing of the x86's but through its emulation. */
    public static final IsaSpec IA_64 = own("ia_64", "IA-64", 64);

    /** The 32-bit ARM of the PDAs and the early phones. */
    public static final IsaSpec ARM32 = own("arm32", "ARM32", 32);

    /** ARMv9 (2021), which runs what was built for ARMv8 as well. */
    public static final IsaSpec ARMV9 = own("armv9", "ARMv9", 64, ARM64);

    /**
     * The instructions an ISA brought that the ones before it did not have, by the ISA that brought them.
     *
     * <p>Empty, and meant to be: the 32-bit and the 64-bit x86 have exactly the same instructions today, and
     * whatever a later cycle adds goes into the 64-bit one alone, the way the real extensions did. An entry here
     * is what such a cycle writes, and until one does there is nothing a program can be written with that the
     * oldest of the two lacks.
     */
    private static final Map<Opcode, String> ADDED_IN = Map.of();
    /*
     * The ISA this mod's own processors of each era are built on: x86-64 from the Transition on, x86-64 with APX and
     * AVX10 from the Exa. An add-on's processor names its own.
     */
    private static final EraTable<IsaSpec> OWN = EraTable.of(IA_16)
            .from(HardwareEra.LEGACY, X86)
            .from(HardwareEra.TRANSITION, X86_64)
            .from(HardwareEra.EXA, X86_64_APX);

    private static final Map<String, IsaSpec> KNOWN = new LinkedHashMap<>();

    static {
        add(IA_16);
        add(X86);
        add(X86_64);
        add(M68K);
        add(POWERPC);
        add(ARM64);
        add(X86_64_APX);
        add(SPARC_V7);
        add(SPARC_V8);
        add(SPARC_V9);
        add(IA_64);
        add(ARM32);
        add(ARMV9);
    }

    private Isas() {
    }

    /** Adds an ISA. An id that is already taken is refused rather than quietly replacing the other. */
    public static void add(final IsaSpec isa) {
        final IsaSpec taken = KNOWN.putIfAbsent(isa.id(), isa);
        if (taken != null && !taken.equals(isa)) {
            throw DeclarationError.of(null, "the ISA " + isa.id(), "takes an id another ISA already has",
                    "give it an id of its own");
        }
    }

    /** The ISA of that id, or nothing when no mod has brought one under it. */
    public static Optional<IsaSpec> byId(final String id) {
        return Optional.ofNullable(KNOWN.get(id));
    }

    /** Every ISA there is, oldest of the series first, then whatever a mod added after. */
    public static List<IsaSpec> all() {
        return List.copyOf(KNOWN.values());
    }

    /**
     * The ISA a person meant, by its id or by the name it is written under.
     *
     * <p>A player types x86-64 rather than jsc:x86_64, and both are the same thing said twice, so both are taken.
     */
    public static Optional<IsaSpec> find(final String idOrName) {
        final Optional<IsaSpec> byId = byId(idOrName);
        if (byId.isPresent()) {
            return byId;
        }
        for (final IsaSpec one : KNOWN.values()) {
            if (one.name().equalsIgnoreCase(idOrName)) {
                return Optional.of(one);
            }
        }
        return Optional.empty();
    }

    /** Whether {@code isa} has that instruction: it brought it, or something it runs did. */
    public static boolean has(final IsaSpec isa, final Opcode opcode) {
        return has(isa, opcode, ADDED_IN);
    }

    private static boolean has(final IsaSpec isa, final Opcode opcode, final Map<Opcode, String> addedIn) {
        final String brought = addedIn.get(opcode);
        return brought == null || isa.runs(brought);
    }

    /**
     * The oldest ISA that has every one of those instructions, starting from {@code baseline}.
     *
     * <p>A program should run on the oldest machine it could have run on, so this only ever moves up, and only
     * because the program reached for something the machine below did not have. What counts as a candidate is
     * what runs the baseline's programs: a newer chip of the same line will take them, and a chip of another
     * line is another machine entirely, however many bits it has.
     *
     * <p>Today it always answers the baseline, because nothing has been added to a later ISA yet. That is the
     * right answer rather than a missing one, and the day something is added this is where it is felt.
     */
    public static IsaSpec oldestWith(final IsaSpec baseline, final Set<Opcode> used) {
        return oldestWith(baseline, used, ADDED_IN);
    }

    /*
     * The same, against a table handed in. The one above reads the table this class keeps, which is empty until
     * a later cycle writes in it; this is how the choosing itself is put to the question in the meantime, with a
     * table that says something, rather than being taken on trust until the day it first matters.
     */
    static IsaSpec oldestWith(final IsaSpec baseline, final Set<Opcode> used, final Map<Opcode, String> addedIn) {
        IsaSpec chosen = null;
        for (final IsaSpec candidate : KNOWN.values()) {
            if (!candidate.runs(baseline) || !hasAll(candidate, used, addedIn)) {
                continue;
            }
            if (chosen == null || candidate.bits() < chosen.bits()) {
                chosen = candidate;
            }
        }
        return chosen == null ? baseline : chosen;
    }

    private static boolean hasAll(final IsaSpec isa, final Set<Opcode> used, final Map<Opcode, String> addedIn) {
        for (final Opcode opcode : used) {
            if (!has(isa, opcode, addedIn)) {
                return false;
            }
        }
        return true;
    }

    /** The ISA this mod's own processors of that era are built on; x86-64 from the Transition on. */
    public static IsaSpec of(final Era era) {
        return OWN.get(era);
    }

    /**
     * The oldest machine a program of that language starts out built for, before what it turned out to use is
     * allowed to push it up.
     *
     * <p>The smaller language exists for the oldest machines of all, so its programs begin there and run on
     * everything after. The full one begins where its own library does, on the 32-bit machines.
     */
    public static IsaSpec oldestFor(final LanguageLevel level) {
        return level.full() ? X86 : IA_16;
    }

    /*
     * One of this mod's own ISAs, which runs its own programs and everything the ISAs it succeeds run. The mod id
     * is a constant the compiler writes in here as the text itself, so naming it does not drag the mod class, and
     * Minecraft with it, into hardware that is tested without the game.
     */
    private static IsaSpec own(final String path, final String name, final int bits, final IsaSpec... succeeds) {
        final String id = HardwareIds.own(path);
        final Set<String> runs = new HashSet<>();
        runs.add(id);
        for (final IsaSpec older : succeeds) {
            runs.addAll(older.runs());
        }
        return new IsaSpec(id, name, bits, runs);
    }
}
