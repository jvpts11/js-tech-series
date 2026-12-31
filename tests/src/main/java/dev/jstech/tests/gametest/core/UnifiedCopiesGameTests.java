/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.core;

import dev.jstech.core.jstechseries.SeriesMaterials;
import dev.jstech.core.material.Forms;
import dev.jstech.core.material.MaterialUses;
import dev.jstech.core.unify.RemovedCopies;
import dev.jstech.testkit.gametest.GameTestPlayers;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.TestItems;
import dev.jstech.tests.TestRemovedCopy;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The copies of an item kept: one becomes the item that stands for it wherever a player meets it, and one a modpack
 * took out of the game is not made at all, with every stack of it read as the item kept.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class UnifiedCopiesGameTests {

    private static final String ARENA = "empty";
    private static final BlockPos AT = new BlockPos(2, 2, 2);

    private UnifiedCopiesGameTests() {
    }

    @GameTest(template = ARENA)
    public static void copy_droppedOnTheGroundLiesThereAsTheItemKept(final GameTestHelper helper) {
        final ItemEntity lying = helper.spawnItem(TestItems.FOREIGN_TIN.get(), AT);
        helper.assertTrue(lying.getItem().is(tin()), "it lies there as the Core's ingot; got " + lying.getItem());
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void copy_inAChestTurnsAsTheChestIsOpened(final GameTestHelper helper) {
        helper.setBlock(AT, Blocks.CHEST);
        final ChestBlockEntity chest = helper.getBlockEntity(AT);
        chest.setItem(3, new ItemStack(TestItems.FOREIGN_TIN.get(), 7));
        final ServerPlayer player = GameTestPlayers.connected(helper, "opens_a_chest");
        try {
            player.openMenu(chest);
            helper.assertTrue(chest.getItem(3).is(tin()) && chest.getItem(3).getCount() == 7,
                    "the seven are the Core's; got " + chest.getItem(3));
        } finally {
            GameTestPlayers.leave(player);
        }
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void copy_givenToAPlayerTurnsInTheirInventory(final GameTestHelper helper) {
        final ServerPlayer player = GameTestPlayers.connected(helper, "holds_a_copy");
        try {
            player.getInventory().setItem(5, new ItemStack(TestItems.FOREIGN_TIN.get(), 12));
            player.tickCount = 10;
            player.doTick();
            final ItemStack held = player.getInventory().getItem(5);
            helper.assertTrue(held.is(tin()) && held.getCount() == 12, "the twelve are the Core's; got " + held);
        } finally {
            GameTestPlayers.leave(player);
        }
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void copy_inATradersOffersIsAskedForAndSoldAsTheItemKept(final GameTestHelper helper) {
        final WanderingTrader trader = helper.spawn(EntityType.WANDERING_TRADER, AT);
        trader.getOffers().clear();
        trader.getOffers().add(new MerchantOffer(new ItemCost(TestItems.FOREIGN_TIN.get(), 4),
                new ItemStack(Items.EMERALD), 8, 1, 0.05F));
        trader.getOffers().add(new MerchantOffer(new ItemCost(Items.EMERALD), Optional.empty(),
                new ItemStack(TestItems.FOREIGN_TIN.get(), 2), 8, 1, 0.05F));
        final ServerPlayer player = GameTestPlayers.connected(helper, "trades");
        try {
            trader.setTradingPlayer(player);
            trader.openTradingScreen(player, Component.empty(), 1);
            final MerchantOffer buys = trader.getOffers().get(0);
            final MerchantOffer sells = trader.getOffers().get(1);
            helper.assertTrue(buys.getItemCostA().itemStack().is(tin()) && buys.getItemCostA().count() == 4,
                    "it asks for four of the Core's; got " + buys.getItemCostA());
            helper.assertTrue(sells.getResult().is(tin()) && sells.getResult().getCount() == 2,
                    "and sells two of them; got " + sells.getResult());
        } finally {
            GameTestPlayers.leave(player);
        }
        helper.succeed();
    }

    /** What the list takes out is never made, and a stack of it saved before is read as the item it leads to. */
    @GameTest(template = ARENA)
    public static void copy_takenOutOfTheGameIsNeverMadeAndItsStacksAreTheItemKept(final GameTestHelper helper) {
        final ResourceLocation gone = ResourceLocation.parse(TestRemovedCopy.ID);
        final Item stands = BuiltInRegistries.ITEM.get(ResourceLocation.parse(TestRemovedCopy.STANDS));
        helper.assertTrue(BuiltInRegistries.ITEM.keySet().stream().noneMatch(gone::equals), "no item goes by its id");
        helper.assertTrue(BuiltInRegistries.ITEM.get(gone) == stands, "the id leads to the item kept; got "
                + BuiltInRegistries.ITEM.get(gone));
        final CompoundTag saved = new CompoundTag();
        saved.putString("id", TestRemovedCopy.ID);
        saved.putInt("count", 5);
        final ItemStack read = ItemStack.parseOptional(helper.getLevel().registryAccess(), saved);
        helper.assertTrue(read.is(stands) && read.getCount() == 5, "five of it saved are five of the item kept; got "
                + read);
        helper.assertTrue(!RemovedCopies.stayed().contains(TestRemovedCopy.ID), "and it is not said to have stayed");
        helper.succeed();
    }

    private static Item tin() {
        return MaterialUses.item(SeriesMaterials.TIN, Forms.INGOT).get();
    }
}
