/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.jstechseries.energy;

import dev.jstech.core.energy.CoreEnergy;
import dev.jstech.core.energy.EnergyBlockItem;
import dev.jstech.core.energy.EnergyTexts;
import dev.jstech.core.text.GameText;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

/** The Lead-Acid Battery Bank's item: its port's class, and the charge it kept when it was broken, if any. */
public final class BatteryBankItem extends EnergyBlockItem {

    public BatteryBankItem(final Block block, final Properties properties) {
        super(block, properties, JsEnergy.ENERGY, JsEnergy.LOW);
    }

    @Override
    public void appendHoverText(final ItemStack stack, final TooltipContext context, final List<Component> lines,
                                final TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        final long kept = stack.getOrDefault(CoreEnergy.ENERGY.get(), 0L);
        if (kept > 0) {
            lines.add(GameText.component(EnergyTexts.STORED.with(JsEnergy.ENERGY.amount(kept),
                    JsEnergy.ENERGY.amount(SharedEnergy.BATTERY_CAPACITY))).withStyle(ChatFormatting.GRAY));
        }
    }
}
