/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class RunDialogLayoutTest {

    /** With a caption as long as any language's word for "open" and a colon after it. */
    @Test
    void layout_keepsEveryPartApartAtItsSmallest() {
        assertTrue(RunDialogLayout.layout(RunDialogLayout.W, RunDialogLayout.H, 44).isClean());
    }
}
