/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration.jei;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/**
 * What the recipe viewers' transfer buttons tell a player, JEI's and EMI's alike. Kept apart from the handlers and free
 * of the viewers' types, so the language generator can read it whether or not one is installed.
 */
@TextHolder
public final class JeiTexts {

    /** With no Pattern Studio in front, what the button says to do. */
    public static final TextKey OPEN_STUDIO =
            TextKey.of("jsc.jei.open_studio", "Open the Pattern Studio to transfer recipes");
    /** With a plan of Visual Paradox in front, what the button does. */
    public static final TextKey ADD_TO_PLAN = TextKey.of("jsc.jei.add_to_plan", "Add it to the plan as a step");
    /** What the green marks on a recipe's cells mean. */
    public static final TextKey CRAFTABLE_CELLS =
            TextKey.of("jsc.jei.craftable_cells", "The network crafts the ingredients marked green");

    private JeiTexts() {
    }
}
