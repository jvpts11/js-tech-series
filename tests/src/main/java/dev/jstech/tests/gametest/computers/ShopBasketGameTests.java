/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.block.CryptoShopTerminalBlock;
import dev.jstech.computers.blockentity.CryptoShopTerminalBlockEntity;
import dev.jstech.computers.menu.CryptoShopTerminalMenu;
import dev.jstech.computers.shop.ShopBook;
import dev.jstech.computers.shop.ShopTrade;
import dev.jstech.computers.shop.ShopsState;
import dev.jstech.computers.souk.SoukItems;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.teracoin.FoundBlock;
import dev.jstech.computers.teracoin.TeracoinChain;
import dev.jstech.computers.teracoin.TeracoinState;
import dev.jstech.computers.teracoin.Trc;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import java.util.Set;
import java.util.SplittableRandom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The basket of a Crypto Shop Terminal's window (computers/docs/design/teracoin.md, "The Crypto Shop Terminal") while
 * the shop changes under it: it holds the things the buyer picked, whatever place in the list they have by then, and a
 * price that changed since is paid only once the buyer has seen it.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class ShopBasketGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 4;
    /* The kiosk stands south of the network's Ethernet cable, its back to it. */
    private static final BlockPos KIOSK = new BlockPos(4, 2, 3);
    private static final SplittableRandom RANDOM = new SplittableRandom(47);

    private ShopBasketGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 400, batch = "jsc_shop_basket")
    public static void basket_keepsWhatWasPickedAtThePriceShown(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork network = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        final CryptoShopTerminalBlockEntity terminal = place(helper);
        final TeracoinChain chain = TeracoinState.of(helper.getLevel().getServer()).chain();
        final TeracoinChain.Keys shop = chain.createWallet(RANDOM);
        final List<Item> goods = List.of(Items.COBBLESTONE, Items.DIRT, Items.SAND);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> goods.forEach(item -> network.seed(item, 64)))
                .thenWaitUntil(() -> helper.assertTrue(terminal.network() != null, "the kiosk is on the network"))
                .thenExecute(() -> {
                    final ShopBook book = ShopsState.of(helper.getLevel().getServer())
                            .book(terminal.network().asString());
                    book.setPayout(shop.address(), "shop");
                    goods.forEach(item -> book.offer(false, item(helper, item), Trc.of(2), Set.of()));
                    terminal.stick().setStackInSlot(0, new ItemStack(ComputingModule.VAULTIS_COLDKEY.get()));
                    final String payer = ShopTrade.payer(helper.getLevel(), terminal, null).orElseThrow().address();
                    credit(helper, chain, payer, Trc.of(100));
                    final Player buyer = helper.makeMockPlayer(GameType.SURVIVAL);
                    final CryptoShopTerminalMenu menu = new CryptoShopTerminalMenu(1, buyer.getInventory(), terminal);
                    helper.assertValueEqual(menu.view().rows().size(), goods.size(), "what the window lists");

                    // Two of the second listing, and the first is taken off before the buyer pays.
                    menu.clickMenuButton(buyer, CryptoShopTerminalMenu.BUTTON_ADD + 1);
                    menu.clickMenuButton(buyer, CryptoShopTerminalMenu.BUTTON_ADD + 1);
                    helper.assertTrue(menu.view().basket().equals(List.of(0, 2, 0)),
                            "two of the second are in the basket; " + menu.view().basket());
                    book.remove(false, item(helper, Items.COBBLESTONE));
                    menu.clickMenuButton(buyer, CryptoShopTerminalMenu.BUTTON_SIGN);
                    helper.assertValueEqual(menu.view().note(), ShopTrade.Result.DONE.id(), "the sale is made");
                    helper.assertTrue(terminal.tray().getStackInSlot(0).is(Items.DIRT)
                            && terminal.tray().getStackInSlot(0).getCount() == 2,
                            "of what was picked, not of what took its place; " + terminal.tray().getStackInSlot(0));
                    helper.assertValueEqual(chain.balance(payer), Trc.of(96), "at its price");

                    // One more, and its price goes up before the buyer pays.
                    terminal.tray().setStackInSlot(0, ItemStack.EMPTY);
                    helper.assertValueEqual(menu.view().rows().size(), 2, "the window lists the two that are left");
                    menu.clickMenuButton(buyer, CryptoShopTerminalMenu.BUTTON_ADD);
                    book.offer(false, item(helper, Items.DIRT), Trc.of(50), Set.of());
                    menu.clickMenuButton(buyer, CryptoShopTerminalMenu.BUTTON_SIGN);
                    helper.assertValueEqual(menu.view().note(), ShopTrade.Result.CHANGED.id(), "the buyer is told");
                    helper.assertValueEqual(chain.balance(payer), Trc.of(96), "and pays nothing");
                    helper.assertTrue(terminal.tray().getStackInSlot(0).isEmpty(), "nor is handed anything");
                    helper.assertTrue(menu.view().basket().equals(List.of(1, 0)), "the basket stays as it was");
                    menu.clickMenuButton(buyer, CryptoShopTerminalMenu.BUTTON_SIGN);
                    helper.assertValueEqual(menu.view().note(), ShopTrade.Result.DONE.id(),
                            "paid again, having seen the price, it is sold");
                    helper.assertValueEqual(chain.balance(payer), Trc.of(46), "at the new one");
                })
                .thenSucceed();
    }

    /* A kiosk south of the Ethernet cable, its back to it, both its blocks. */
    private static CryptoShopTerminalBlockEntity place(final GameTestHelper helper) {
        final BlockState lower = ComputingModule.CRYPTO_SHOP_TERMINAL.get().defaultBlockState()
                .setValue(CryptoShopTerminalBlock.FACING, Direction.SOUTH)
                .setValue(CryptoShopTerminalBlock.HALF, DoubleBlockHalf.LOWER);
        helper.setBlock(KIOSK, lower);
        helper.setBlock(KIOSK.above(), lower.setValue(CryptoShopTerminalBlock.HALF, DoubleBlockHalf.UPPER));
        return (CryptoShopTerminalBlockEntity) helper.getBlockEntity(KIOSK);
    }

    private static String item(final GameTestHelper helper, final Item item) {
        return SoukItems.encode(StorageKey.of(item), helper.getLevel().registryAccess());
    }

    private static void credit(final GameTestHelper helper, final TeracoinChain chain, final String address,
                               final long units) {
        chain.creditAlone(new FoundBlock(chain.height(), helper.getLevel().getGameTime(), 0L, units, 1L, "test",
                "test", address, "", false));
        TeracoinState.of(helper.getLevel().getServer()).setDirty();
    }
}
