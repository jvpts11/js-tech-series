/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.item;

import dev.jstech.computers.hardware.QpuSpec;
import dev.jstech.core.format.UnitFormatter;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

/**
 * What a quantum processor module's tooltip says: the logical qubits and the gates a problem may take, and what it
 * draws, which is mostly its cold.
 */
@TextHolder
final class QuantumModuleTooltip {

    private static final TextKey QUBITS = TextKey.of("jsc.item.qpu.qubits", "%s logical qubits");
    private static final TextKey GATES = TextKey.of("jsc.item.qpu.gates", "%s gates a problem");
    private static final TextKey DRAW = TextKey.of("jsc.item.qpu.draw", "Draws %s %sW, mostly its cold");

    private QuantumModuleTooltip() {
    }

    static void append(final QpuSpec spec, final List<Component> tooltip) {
        final UnitFormatter numbers = UnitFormatter.forCurrentLocale();
        final UnitFormatter.Scaled draw = numbers.si(spec.watts());
        tooltip.add(GameText.component(QUBITS.with(numbers.decimal(spec.logicalQubits())))
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(GameText.component(GATES.with(numbers.decimal(spec.gateBudget()))).withStyle(ChatFormatting.GRAY));
        tooltip.add(GameText.component(DRAW.with(draw.number(), draw.prefix())).withStyle(ChatFormatting.GRAY));
    }
}
