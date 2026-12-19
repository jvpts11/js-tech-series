/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.gui.viewport;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ViewStateTest {

    @Test
    void read_givesBackWhatWriteKept() {
        final ViewState state = new ViewState(new Orbit3D.State(4.5, 3.0, 3.5, 215.0, 30.0, 21.0, 50.0),
                LayerView.at(4, true, false));
        assertEquals(state, ViewState.read(state.write()).orElseThrow());
    }

    @Test
    void read_refusesALineThatIsNoView() {
        assertTrue(ViewState.read("").isEmpty());
        assertTrue(ViewState.read("1,2,3;4").isEmpty());
        assertTrue(ViewState.read("a,b,c,d,e,f,g;1,0,0,0,0").isEmpty());
        assertTrue(ViewState.read("1,2,3,4,5,NaN,7;1,0,0,0,0").isEmpty());
    }
}
