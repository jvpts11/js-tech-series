/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.operation.SwitchedOff.Seen;
import dev.jstech.core.uuid.NodeUuid;
import java.util.List;
import org.junit.jupiter.api.Test;

class SwitchedOffTest {

    private static final Seen DESK = machine("desk");
    private static final Seen SHOP = machine("shop");

    @Test
    void now_keepsOneThatWentOffWhileItStandsThere() {
        final SwitchedOff off = new SwitchedOff();
        off.now(List.of(DESK, SHOP), one -> true);
        assertTrue(off.all().isEmpty(), "both are on");

        off.now(List.of(SHOP), one -> true);

        assertEquals(List.of(DESK), off.all());
    }

    @Test
    void now_forgetsOneThatIsNoLongerThere() {
        final SwitchedOff off = new SwitchedOff();
        off.now(List.of(DESK, SHOP), one -> true);
        off.now(List.of(SHOP), one -> true);

        off.now(List.of(SHOP), one -> false);

        assertTrue(off.all().isEmpty(), "the desk was taken away");
    }

    @Test
    void now_listsNoneThatCameBack() {
        final SwitchedOff off = new SwitchedOff();
        off.now(List.of(DESK), one -> true);
        off.now(List.of(), one -> true);

        off.now(List.of(DESK), one -> true);

        assertTrue(off.all().isEmpty(), "the desk is on again");
    }

    private static Seen machine(final String hostname) {
        return new Seen(NodeUuid.random(), 0L, 0, hostname, "", "", "");
    }
}
