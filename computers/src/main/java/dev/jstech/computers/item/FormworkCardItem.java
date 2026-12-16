/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.item;

import dev.jstech.computers.notebook.FormworkPort;
import dev.jstech.computers.notebook.NotebookTexts;
import dev.jstech.core.text.GameText;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * One of the Formwork's expansion cards (computers/docs/design/computers.md): a port in one of its four bays, which
 * gives the notebook what that port does and nothing more.
 */
public class FormworkCardItem extends Item {

    private final FormworkPort port;

    public FormworkCardItem(final Properties properties, final FormworkPort port) {
        super(properties);
        this.port = port;
    }

    /** The port it is. */
    public FormworkPort port() {
        return port;
    }

    @Override
    public void appendHoverText(final ItemStack stack, final TooltipContext context, final List<Component> tooltip,
                                final TooltipFlag flag) {
        tooltip.add(GameText.component(port.gives()).copy().withStyle(ChatFormatting.AQUA));
        tooltip.add(GameText.component(NotebookTexts.CARD_FITS).copy().withStyle(ChatFormatting.GRAY));
    }
}
