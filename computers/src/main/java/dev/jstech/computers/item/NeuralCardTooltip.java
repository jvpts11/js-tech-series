/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.item;

import dev.jstech.computers.hardware.NpuCardSpec;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

/** What a neural processor card's tooltip says: its operations a second, its memory, what it does and what it draws. */
@TextHolder
final class NeuralCardTooltip {

    private static final TextKey POWER = TextKey.of("jsc.item.npu.power", "%s TOPS  -  %s GB of memory");
    private static final TextKey GENERATES = TextKey.of("jsc.item.npu.generates",
            "Runs AI models, and never trains one");
    private static final int MB_IN_GB = 1024;

    private NeuralCardTooltip() {
    }

    static void append(final NpuCardSpec spec, final List<Component> tooltip) {
        tooltip.add(GameText.component(POWER.with(String.format(Locale.ROOT, "%,d", spec.tops()),
                spec.memoryMb() / MB_IN_GB)).withStyle(ChatFormatting.GRAY));
        tooltip.add(GameText.component(GENERATES).withStyle(ChatFormatting.GRAY));
        tooltip.add(GameText.component(HardwareTooltip.WATTS.with(spec.tdpWatts()))
                .withStyle(ChatFormatting.DARK_GRAY));
        HardwareTooltip.appendSlot(tooltip, spec.bus());
        HardwareTooltip.appendEra(tooltip, spec.era());
    }
}
