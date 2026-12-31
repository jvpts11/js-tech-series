/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.integration.emi;

import dev.emi.emi.api.widget.Bounds;
import dev.emi.emi.api.widget.SlotWidget;
import dev.jstech.core.client.recipeview.RecipeFaces;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/**
 * A gas in a sight glass of a machine's face, on that machine's recipe page: a slot of EMI's over the glass, which the
 * face draws. Hovered it names the gas and how much of it the recipe takes or gives; clicked, it finds the gas's
 * recipes and its uses, as a fluid's slot does.
 */
final class GasGlassWidget extends SlotWidget {

    private final Bounds glass;

    GasGlassWidget(final RecipeFaces.Note over) {
        super(new GasEmiStack(over.matter().material(), over.matter().amount()), over.x(), over.y());
        this.glass = new Bounds(over.x(), over.y(), over.width(), over.height());
        this.drawBack(false);
        for (final Component line : over.lines()) {
            this.appendTooltip(line);
        }
    }

    @Override
    public Bounds getBounds() {
        return this.glass;
    }

    /* The gas stands in the glass as the face draws it, as full as the machine's own. */
    @Override
    public void drawStack(final GuiGraphics draw, final int mouseX, final int mouseY, final float delta) {
    }
}
