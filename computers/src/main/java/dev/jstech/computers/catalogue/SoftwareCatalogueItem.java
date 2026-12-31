/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.catalogue;

import dev.jstech.computers.registry.ClientHook;
import dev.jstech.core.text.GameText;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * The software catalogue (computers/docs/design/survival.md): a magazine that sells systems and programs by mail. Used,
 * it opens to be read and ordered from; it is kept, and orders as often as its player pays.
 */
public final class SoftwareCatalogueItem extends Item {

    private static final ClientHook<Runnable> READER = new ClientHook<>();

    public SoftwareCatalogueItem(final Properties properties) {
        super(properties);
    }

    /** Sets what opens it to be read, on the client. */
    public static void reader(final Runnable reader) {
        READER.set(reader);
    }

    /** Whether {@code player} has one with them to order from. */
    static boolean with(final Player player) {
        return player.getInventory().contains(stack -> stack.getItem() instanceof SoftwareCatalogueItem);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(final Level level, final Player player, final InteractionHand hand) {
        if (level.isClientSide()) {
            READER.ifPresent(Runnable::run);
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide());
    }

    @Override
    public void appendHoverText(final ItemStack stack, final TooltipContext context, final List<Component> tooltip,
                                final TooltipFlag flag) {
        tooltip.add(GameText.component(CatalogueTexts.OPEN_IT).withStyle(ChatFormatting.GRAY));
    }
}
