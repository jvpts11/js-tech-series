/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.catalogue;

import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;

/**
 * A parcel from the software catalogue (computers/docs/design/survival.md): the disks of one order in a cardboard box.
 * Used, it is opened, and what it holds goes to whoever opened it.
 */
public final class ParcelItem extends Item {

    /* How many of the disks its tooltip names. */
    private static final int NAMED = 6;

    public ParcelItem(final Properties properties) {
        super(properties);
    }

    /** A parcel of {@code disks}. */
    public static ItemStack of(final List<ItemStack> disks) {
        final ItemStack parcel = new ItemStack(CatalogueContent.PARCEL.get());
        parcel.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(disks));
        return parcel;
    }

    /** What {@code parcel} holds. */
    public static List<ItemStack> disks(final ItemStack parcel) {
        return parcel.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).nonEmptyStream().toList();
    }

    @Override
    public InteractionResultHolder<ItemStack> use(final Level level, final Player player, final InteractionHand hand) {
        final ItemStack parcel = player.getItemInHand(hand);
        if (player instanceof ServerPlayer server) {
            final List<ItemStack> disks = disks(parcel);
            parcel.shrink(1);
            disks.forEach(disk -> server.getInventory().placeItemBackInInventory(disk));
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BOOK_PAGE_TURN,
                    SoundSource.PLAYERS, 1.0F, 0.6F);
        }
        // The first disk may be in the hand the box left: the game keeps there what it is handed back, so not the box.
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide());
    }

    @Override
    public void appendHoverText(final ItemStack stack, final TooltipContext context, final List<Component> tooltip,
                                final TooltipFlag flag) {
        final List<ItemStack> disks = disks(stack);
        final TextKey says = disks.isEmpty() ? CatalogueTexts.PARCEL_EMPTY : CatalogueTexts.PARCEL_HOLDS;
        tooltip.add(GameText.component(says).withStyle(ChatFormatting.GRAY));
        for (final ItemStack disk : disks.subList(0, Math.min(NAMED, disks.size()))) {
            tooltip.add(disk.getHoverName().copy().withStyle(ChatFormatting.DARK_GRAY));
        }
        if (disks.size() > NAMED) {
            tooltip.add(GameText.component(CatalogueTexts.PARCEL_MORE.with(disks.size() - NAMED))
                    .withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}
