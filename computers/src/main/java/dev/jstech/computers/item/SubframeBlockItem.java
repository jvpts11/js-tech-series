/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.item;

import dev.jstech.computers.ComputingLooks;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

/** Block item for the Subframe: the cabinet's own model in the slot, its door shut, plus the machine's tooltip. */
@TextHolder
public class SubframeBlockItem extends CabinetBlockItem {

    /**
     * How a Subframe sits in an item slot: two blocks tall is its longest side, and its model spans x -0.5..0.5,
     * y 0..2, z -0.5..1.5 blocks around the origin, the bottom of its front.
     */
    private static final Fit SUBFRAME_FIT = new Fit(32.0F, 0.0F, -1.0F, -0.5F);
    /** What is shown only when it is in or lit: the fronts of its disks and supplies, and its lamps. */
    private static final List<String> FITTED = List.of("disk_", "psu_face", "spare_face", "lamp_", "inside_lamp");

    private static final TextKey TOOLTIP =
            TextKey.of("item.jsc.subframe.tooltip", "Forms a 1x2x2 structure when placed");
    private static final TextKey LENDS =
            TextKey.of("item.jsc.subframe.lends", "Lends its processors to the network's Mainframe");

    public SubframeBlockItem(final Block block, final Item.Properties properties, final String model) {
        super(block, properties, ComputingLooks.SUBFRAME, model, SUBFRAME_FIT, FITTED);
    }

    @Override
    public void appendHoverText(final ItemStack stack, final Item.TooltipContext context,
                                final List<Component> tooltip, final TooltipFlag flag) {
        tooltip.add(GameText.component(LENDS).withStyle(ChatFormatting.GRAY));
        tooltip.add(GameText.component(TOOLTIP).withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
