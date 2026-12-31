/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.guide;

import dev.jstech.computers.chain.machine.ChainMachine;
import dev.jstech.computers.chain.machine.ChainMachines;
import dev.jstech.core.guide.GuideBlock;
import dev.jstech.core.guide.GuideFacts;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;

/**
 * The manual's table of what each machine of the chain takes in and gives out, counted on the shapes themselves as the
 * book is opened, so an entry added to a machine is one more in the book.
 */
@TextHolder
public final class MachineFacts {

    /** How many entries of items, liquids and gases each machine has, in and out. */
    public static final String MACHINE_PORTS = "jsc:machine_ports";

    private static final TextKey BOTH = TextKey.of("jsc.guide.facts.ports.both", "%s in, %s out");
    private static final TextKey IN = TextKey.of("jsc.guide.facts.ports.in", "%s in");
    private static final TextKey OUT = TextKey.of("jsc.guide.facts.ports.out", "%s out");

    private MachineFacts() {
    }

    /** Says where the manual reads this table from: once, as the manual is declared. */
    public static void declare() {
        GuideFacts.rows(MACHINE_PORTS, MachineFacts::portRows);
    }

    /* A row for each machine, in the order they are declared: its name, then its items, its liquids and its gases. */
    private static List<GuideBlock.TableRow> portRows() {
        final List<GuideBlock.TableRow> rows = new ArrayList<>();
        for (final ChainMachine machine : ChainMachines.all()) {
            rows.add(new GuideBlock.TableRow(List.of(new GuideBlock.GuideValue.Said(machine.nameKey().text()),
                    ports(machine, "item"), ports(machine, "liquid"), ports(machine, "gas"))));
        }
        return rows;
    }

    private static GuideBlock.GuideValue ports(final ChainMachine machine, final String kind) {
        final int in = machine.count(kind + "_inlet");
        final int out = machine.count(kind + "_outlet");
        final Text said = in > 0 && out > 0 ? BOTH.with(in, out) : in > 0 ? IN.with(in) : out > 0 ? OUT.with(out)
                : CableFacts.NONE.text();
        return new GuideBlock.GuideValue.Said(said);
    }
}
