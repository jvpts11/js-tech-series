/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.unify;

import java.util.Optional;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.jetbrains.annotations.ApiStatus;

/**
 * Turns the copies unification replaces into the item that stands for them wherever a player comes by one: lying on
 * the ground, in a container as it is opened, in what a villager buys and sells, and in the player's own inventory
 * however it came there, a command's gift among them. What each holds goes with it. A world that turns none
 * ({@link UnificationSettings#CONVERT_COPIES}) costs a look at an empty table.
 */
@ApiStatus.Internal
public final class UnifiedCopies {

    /*
     * How often an inventory is gone through, in ticks: a look in a table for each of its slots, whether it changed or
     * not, since the game does not count what a command or another mod puts straight in it as a change.
     */
    private static final int EVERY = 10;

    private UnifiedCopies() {
    }

    /** Hands the game's bus what this answers, once, from the Core's constructor. */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(EntityJoinLevelEvent.class, UnifiedCopies::onEntityJoin);
        NeoForge.EVENT_BUS.addListener(PlayerContainerEvent.Open.class, UnifiedCopies::onOpen);
        NeoForge.EVENT_BUS.addListener(PlayerTickEvent.Post.class, UnifiedCopies::onPlayerTick);
    }

    private static void onEntityJoin(final EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide && Unification.converts() && event.getEntity() instanceof ItemEntity lying) {
            final ItemStack was = lying.getItem();
            final ItemStack now = Unification.converted(was);
            if (now != was) {
                lying.setItem(now);
            }
        }
    }

    private static void onOpen(final PlayerContainerEvent.Open event) {
        if (event.getEntity().level().isClientSide || !Unification.converts()) {
            return;
        }
        final AbstractContainerMenu menu = event.getContainer();
        if (menu instanceof MerchantMenu trades) {
            trade(trades.getOffers());
        }
        for (final Slot slot : menu.slots) {
            final ItemStack was = slot.getItem();
            if (was.isEmpty()) {
                continue;
            }
            final ItemStack now = Unification.converted(was);
            // A slot that takes none of its own item, a machine's output, keeps it until the player takes it out.
            if (now != was && slot.mayPlace(now)) {
                slot.set(now);
            }
        }
    }

    private static void onPlayerTick(final PlayerTickEvent.Post event) {
        final Player player = event.getEntity();
        if (player.level().isClientSide || player.tickCount % EVERY != 0 || !Unification.converts()) {
            return;
        }
        final Inventory inventory = player.getInventory();
        for (int at = 0; at < inventory.getContainerSize(); at++) {
            final ItemStack was = inventory.getItem(at);
            final ItemStack now = was.isEmpty() ? was : Unification.converted(was);
            if (now != was) {
                inventory.setItem(at, now);
            }
        }
    }

    /* A trader's offers in the items kept: what is bought is asked for as one, and what is sold comes out as one. */
    private static void trade(final MerchantOffers offers) {
        for (int at = 0; at < offers.size(); at++) {
            final MerchantOffer offer = offers.get(at);
            final ItemCost first = asked(offer.getItemCostA());
            final Optional<ItemCost> second = offer.getItemCostB().map(UnifiedCopies::asked);
            final ItemStack sold = Unification.converted(offer.getResult());
            if (first == offer.getItemCostA() && second.equals(offer.getItemCostB()) && sold == offer.getResult()) {
                continue;
            }
            final MerchantOffer now = new MerchantOffer(first, second, sold, offer.getUses(), offer.getMaxUses(),
                    offer.getXp(), offer.getPriceMultiplier(), offer.getDemand());
            now.setSpecialPriceDiff(offer.getSpecialPriceDiff());
            offers.set(at, now);
        }
    }

    private static ItemCost asked(final ItemCost cost) {
        final ItemStack now = Unification.converted(cost.itemStack());
        return now == cost.itemStack() ? cost
                : new ItemCost(now.getItemHolder(), cost.count(), cost.components());
    }
}
