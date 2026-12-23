/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.chain.machine;

import dev.jstech.computers.chain.ChipWafers;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/**
 * What a wafer on its way to chips says of itself (computers/docs/design/survival.md, "How a chip is made"): the
 * machine it goes to next. Its chip is in its name.
 */
@TextHolder
public final class WaferTooltip {

    public static final TextKey NEXT = TextKey.of("jsc.wafer.next", "Next: %s");
    public static final TextKey ETCH = TextKey.of("jsc.wafer.step.etch", "the Plasma Etcher");
    public static final TextKey IMPLANT = TextKey.of("jsc.wafer.step.implant", "the Ion Implanter");
    public static final TextKey DEPOSITION = TextKey.of("jsc.wafer.step.deposition", "the Deposition Chamber");
    public static final TextKey PACKAGING = TextKey.of("jsc.wafer.step.packaging", "the Packaging Line");

    private WaferTooltip() {
    }

    /** Adds a wafer's line under its name; the mod's listener on the game's event. */
    public static void onTooltip(final ItemTooltipEvent event) {
        final Optional<ChipWafers.Stage> stage = ChipWafers.stageOf(event.getItemStack().getItem());
        if (stage.isEmpty()) {
            return;
        }
        final List<Component> tooltip = event.getToolTip();
        tooltip.add(Math.min(1, tooltip.size()), GameText.component(NEXT.with(next(stage.get()).text()))
                .withStyle(ChatFormatting.GRAY));
    }

    /* The machine the wafer at {@code stage} goes to: a qubit's, exposed, straight to where it is evaporated. */
    private static TextKey next(final ChipWafers.Stage stage) {
        return switch (stage.step()) {
            case EXPOSED -> stage.wafers().evaporated() ? DEPOSITION : ETCH;
            case ETCHED -> IMPLANT;
            case DOPED -> DEPOSITION;
            case FINISHED -> PACKAGING;
        };
    }
}
