/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.item;

import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * A Sun Ray smart card (computers/docs/design/operating-systems.md): put into a Sun Ray desktop unit it shows its
 * session on the network's Sun Ray server, and carried to another unit it brings the session there. Its number and
 * its owner are written the first time it goes into a unit.
 */
@TextHolder
public class SmartCardItem extends Item {

    private static final TextKey OWNER = TextKey.of("jsc.smart_card.owner", "%s's card");
    private static final TextKey NUMBER = TextKey.of("jsc.smart_card.number", "Payflex.%s");
    private static final TextKey BLANK = TextKey.of("jsc.smart_card.blank",
            "Put it into a Sun Ray unit to start a session on its server.");

    public SmartCardItem(final Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public void appendHoverText(final ItemStack stack, final TooltipContext context, final List<Component> lines,
                                final TooltipFlag flag) {
        final UUID id = stack.get(ComputingComponents.SMART_CARD_ID.get());
        final String owner = stack.get(ComputingComponents.SMART_CARD_OWNER.get());
        if (id == null) {
            lines.add(GameText.component(BLANK.text()).copy().withStyle(ChatFormatting.GRAY));
            return;
        }
        lines.add(GameText.component(NUMBER.with(cardNumber(id))).copy().withStyle(ChatFormatting.GRAY));
        if (owner != null && !owner.isEmpty()) {
            lines.add(GameText.component(OWNER.with(owner)).copy().withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    /** A card's number as Sun Ray's administration shows it: eight hexadecimal digits. */
    public static String cardNumber(final UUID id) {
        return String.format("%08x", (int) (id.getMostSignificantBits() >>> 32));
    }
}
