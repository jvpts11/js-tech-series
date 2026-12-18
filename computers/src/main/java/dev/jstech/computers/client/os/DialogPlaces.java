/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.client.gui.component.Popup;
import dev.jstech.core.client.gui.component.UiComponent;
import dev.jstech.core.gui.layout.GuiLayout;

/**
 * A dialog's parts placed from its pure layout, the one its test checks, so the places are written once and what is
 * drawn is what was checked.
 */
final class DialogPlaces {

    private DialogPlaces() {
    }

    /** Puts {@code part} where {@code places} has {@code name}, measured from the dialog {@code dialog}'s corner. */
    static void place(final UiComponent part, final GuiLayout places, final String name, final Popup dialog) {
        final GuiLayout.Box box = places.boxAt(name);
        part.setBounds(dialog.x() + box.x(), dialog.y() + box.y(), box.width(), box.height());
    }
}
