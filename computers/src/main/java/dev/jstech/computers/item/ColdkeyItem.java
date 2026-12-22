/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.item;

import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.teracoin.ColdkeyData;
import dev.jstech.computers.teracoin.TeracoinAddress;
import dev.jstech.computers.teracoin.Trc;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * The Vaultis Coldkey (computers/docs/design/teracoin.md, "The cold wallet"): a cold wallet the size of a USB stick,
 * plugged into a computer's USB port as a stick is. Its Teracoin key never leaves it: the computer that first sees it
 * gives it its address, the Crypto Wallet lists it with the computer's wallets, and a payment from it is signed by
 * pressing its two buttons. In the hand its screen shows its address and the balance it last saw.
 */
@TextHolder
public class ColdkeyItem extends Item {

    private static final TextKey UNSET = TextKey.of("jsc.coldkey.unset",
            "No address yet: plug it into a computer's USB port and open the Crypto Wallet");
    private static final TextKey ADDRESS = TextKey.of("jsc.coldkey.address", "Address %s");
    private static final TextKey SEEN = TextKey.of("jsc.coldkey.seen", "Last seen %s TRC");
    private static final TextKey NEVER = TextKey.of("jsc.coldkey.never", "Its key never leaves it.");
    /** What its screen says before it has an address. */
    public static final TextKey SCREEN_UNSET = TextKey.of("jsc.coldkey.screen_unset", "no address yet");

    public ColdkeyItem(final Properties properties) {
        super(properties.stacksTo(1));
    }

    /** What {@code stack} keeps, once a computer gave it its address. */
    public static Optional<ColdkeyData> data(final ItemStack stack) {
        return Optional.ofNullable(stack.get(ComputingComponents.COLDKEY.get()));
    }

    @Override
    public void appendHoverText(final ItemStack stack, final TooltipContext context, final List<Component> tooltip,
                                final TooltipFlag flag) {
        final Optional<ColdkeyData> data = data(stack);
        if (data.isEmpty()) {
            tooltip.add(GameText.component(UNSET).withStyle(ChatFormatting.GRAY));
            return;
        }
        tooltip.add(GameText.component(ADDRESS.with(TeracoinAddress.shortForm(data.get().address())))
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(GameText.component(SEEN.with(Trc.format(data.get().lastSeen(), 2)))
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(GameText.component(NEVER).withStyle(ChatFormatting.DARK_GRAY));
    }
}
