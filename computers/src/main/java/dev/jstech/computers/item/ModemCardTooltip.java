/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.item;

import dev.jstech.computers.hardware.ModemCardSpec;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** A PC modem's tooltip: its slot, its speed, the telephone number it answers at, and what it goes in. */
@TextHolder
final class ModemCardTooltip {

    private static final TextKey SLOT = TextKey.of("jsc.item.modem_card.slot", "%s · telephone line in, phone out");
    private static final TextKey SPEED = TextKey.of("jsc.item.modem_card.speed",
            "%s bps: about one item every %s ticks over a call; the slower modem sets the speed");
    private static final TextKey NUMBER = TextKey.of("jsc.item.modem_card.number", "Answers at %s");
    private static final TextKey NO_NUMBER = TextKey.of("jsc.item.modem_card.no_number",
            "Given a telephone number when first put in a computer");
    private static final TextKey TAKEN_BY = TextKey.of("jsc.item.modem_card.taken_by", "Personal Computers");

    private ModemCardTooltip() {
    }

    static void append(final ModemCardSpec spec, final ItemStack stack, final List<Component> tooltip) {
        tooltip.add(GameText.component(SLOT.with(spec.bus().label())).withStyle(ChatFormatting.GRAY));
        tooltip.add(GameText.component(SPEED.with(String.format(Locale.ROOT, "%,d", spec.model().bitsPerSecond()),
                spec.model().ticksPerItem())).withStyle(ChatFormatting.AQUA));
        final String number = stack.getOrDefault(ComputingComponents.MODEM_NUMBER.get(), "");
        tooltip.add(GameText.component(number.isEmpty() ? NO_NUMBER.text() : NUMBER.with(number))
                .withStyle(ChatFormatting.YELLOW));
        tooltip.add(GameText.component(TAKEN_BY).withStyle(ChatFormatting.GRAY));
    }
}
