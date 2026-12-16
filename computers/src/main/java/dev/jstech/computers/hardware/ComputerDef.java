/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.hardware;

import dev.jstech.computers.os.HostScope;
import dev.jstech.core.jstechseries.tier.Era;
import java.util.Objects;
import java.util.Set;
import org.jetbrains.annotations.ApiStatus;

/**
 * What a kind of computer is, whichever mod brings it: the entry the computers registry keeps for it, beside the block
 * or the item it is. Its id is that block's or that item's, and its case is the block itself, or the chassis of a
 * server; what the entry says is what each computer reads instead of writing it into its class.
 *
 * <p>A computer whose case cools it (computers/docs/design/temperature.md) has a cooler seat over each processor's
 * socket and the case's fan seats; one cooled from outside it, a server in its rack, has none.
 *
 * @param era         the era of the case: a case takes a board of its own era only, unless it takes later ones too
 * @param formFactors the form factors of the boards the case takes
 * @param machine     the machine it is, which decides the programs made for one machine that install on it
 * @param parts       how many parts of each kind the case counts
 * @param cooling     what the case takes away on its own and its fan seats
 * @param laterEras   whether the case takes the boards of its forms of later eras too, as a maker's cabinet took the
 *                    later boards of its line (a Mainframe's cells); a case of a form any maker's board has takes its
 *                    own era's alone
 */
@ApiStatus.Experimental
public record ComputerDef(Era era, Set<FormFactor> formFactors, HostScope machine, CaseParts parts,
                          CaseCooling cooling, boolean laterEras) {

    public ComputerDef {
        Objects.requireNonNull(era, "era");
        formFactors = Set.copyOf(formFactors);
        if (formFactors.isEmpty()) {
            throw new IllegalArgumentException("a computer takes a board of at least one form factor");
        }
        Objects.requireNonNull(machine, "machine");
        Objects.requireNonNull(parts, "parts");
        Objects.requireNonNull(cooling, "cooling");
    }

    /** A computer whose case takes boards of its own era alone, as nearly every case does. */
    public ComputerDef(final Era era, final Set<FormFactor> formFactors, final HostScope machine,
                       final CaseParts parts, final CaseCooling cooling) {
        this(era, formFactors, machine, parts, cooling, false);
    }

    /** A computer cooled from outside it, as a server is by its rack: no cooler seats and no fan seats. */
    public ComputerDef(final Era era, final Set<FormFactor> formFactors, final HostScope machine,
                       final CaseParts parts) {
        this(era, formFactors, machine, parts, CaseCooling.NONE);
    }

    /** Whether its case cools it, which gives it a cooler seat over each processor. */
    public boolean cooled() {
        return !cooling.equals(CaseCooling.NONE);
    }

    /**
     * Whether {@code board} goes in this computer's case: of a form it takes, and of the case's own era, or of a later
     * one for a case that takes its line's later boards.
     */
    public boolean takesBoard(final MotherboardSpec board) {
        return PartFitting.boardFits(board, formFactors, era, laterEras);
    }
}
