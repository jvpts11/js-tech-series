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
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.operation.payload.shop.ShopManagerPayload;
import dev.jstech.computers.operation.payload.shop.ShopManagerPayloads;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.shop.ShopBook;
import dev.jstech.computers.shop.ShopTrade;
import dev.jstech.computers.shop.ShopsState;
import dev.jstech.computers.souk.SoukItems;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.teracoin.FoundBlock;
import dev.jstech.computers.teracoin.TeracoinChain;
import dev.jstech.computers.teracoin.TeracoinState;
import dev.jstech.computers.teracoin.Trc;
import dev.jstech.computers.teracoin.WalletFiles;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.SplittableRandom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The Crypto Shop Terminal in a world (computers/docs/design/teracoin.md, "The Crypto Shop Terminal"): a kiosk on its
 * network's data cable takes a name of its own; it sells the shop's listing out of the network's storage into its
 * tray, paid from a Coldkey in its stick slot once its button signs; it buys what is put in its tray, paid from the
 * shop's buying wallet; Shop Manager lists, renames and names the shop; a kiosk broken at its head goes whole.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class ShopTerminalGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 4;
    /* The kiosk stands south of the network's Ethernet cable, its back to it. */
    private static final BlockPos KIOSK = new BlockPos(4, 2, 3);
    private static final SplittableRandom RANDOM = new SplittableRandom(31);

    private ShopTerminalGameTests() {
    }

    /* It sells two diamonds to a Coldkey, buys eight logs for the shop, and goes whole when its head is broken. */
    @GameTest(template = ARENA, timeoutTicks = 400, batch = "jsc_shop_terminal")
    public static void terminal_sellsIntoItsTray_buysIntoStorage_andGoesWhole(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork network = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        final CryptoShopTerminalBlockEntity terminal = place(helper);
        final TeracoinChain chain = TeracoinState.of(helper.getLevel().getServer()).chain();
        final TeracoinChain.Keys shop = chain.createWallet(RANDOM);
        final TeracoinChain.Keys till = chain.createWallet(RANDOM);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> network.seed(Items.DIAMOND, 64))
                .thenWaitUntil(() -> helper.assertTrue(terminal.network() != null,
                        "the kiosk finds its network through the cable on its back"))
                .thenExecute(() -> {
                    helper.assertValueEqual(terminal.terminalName(), CryptoShopTerminalBlockEntity.FIRST_NAME,
                            "it takes the network's first free name");
                    final ShopBook book = ShopsState.of(helper.getLevel().getServer())
                            .book(terminal.network().asString());
                    book.setPayout(shop.address(), "shop");
                    book.offer(false, item(helper, Items.DIAMOND), Trc.of(10), Set.of());
                    terminal.stick().setStackInSlot(0, new ItemStack(ComputingModule.VAULTIS_COLDKEY.get()));
                    final Optional<WalletFiles.Wallet> payer = ShopTrade.payer(helper.getLevel(), terminal, null);
                    helper.assertTrue(payer.isPresent(), "the Coldkey in the stick slot is the buyer's wallet");
                    credit(helper, chain, payer.get().address(), Trc.of(100));
                    helper.assertValueEqual(ShopTrade.buy(helper.getLevel(), terminal, null, List.of(2), false),
                            ShopTrade.Result.SIGN_ON_COLDKEY, "a Coldkey signs on its button first");
                    helper.assertValueEqual(ShopTrade.buy(helper.getLevel(), terminal, null, List.of(2), true),
                            ShopTrade.Result.DONE, "signed, it pays");
                    helper.assertTrue(terminal.tray().getStackInSlot(0).is(Items.DIAMOND)
                            && terminal.tray().getStackInSlot(0).getCount() == 2, "two diamonds in the tray");
                    helper.assertValueEqual(NetworkStorage.of(helper.getLevel(), terminal.network())
                            .count(StorageKey.of(Items.DIAMOND)), 62L, "out of the network's storage");
                    helper.assertValueEqual(chain.balance(payer.get().address()), Trc.of(80), "20 TRC paid");
                    helper.assertValueEqual(terminal.stick().getStackInSlot(0).get(ComputingComponents.COLDKEY.get())
                            .lastSeen(), Trc.of(80), "and the Coldkey's own screen shows what is left");
                    helper.assertValueEqual(book.log().getFirst().items(), 2, "the sale is in the shop's log");
                    helper.assertValueEqual(ShopTrade.buy(helper.getLevel(), terminal, null, List.of(9), true),
                            ShopTrade.Result.TOO_LITTLE, "nine more cost more than the wallet holds");
                    terminal.tray().setStackInSlot(0, ItemStack.EMPTY);
                    credit(helper, chain, till.address(), Trc.of(50));
                    book.setBuyWallet(till.address(), till.key(), "till");
                    book.offer(true, item(helper, Items.OAK_LOG), Trc.of(1), Set.of());
                    terminal.tray().setStackInSlot(0, new ItemStack(Items.OAK_LOG, 8));
                    terminal.tray().setStackInSlot(1, new ItemStack(Items.DIRT, 4));
                    helper.assertValueEqual(ShopTrade.sell(helper.getLevel(), terminal, null), ShopTrade.Result.DONE,
                            "the shop buys the logs");
                    helper.assertTrue(terminal.tray().getStackInSlot(0).isEmpty()
                            && terminal.tray().getStackInSlot(1).is(Items.DIRT), "the logs went, the dirt stayed");
                    helper.assertValueEqual(NetworkStorage.of(helper.getLevel(), terminal.network())
                            .count(StorageKey.of(Items.OAK_LOG)), 8L, "into the network's storage");
                    helper.assertValueEqual(chain.balance(till.address()), Trc.of(42), "paid from the till");
                    helper.destroyBlock(KIOSK.above());
                })
                .thenExecuteAfter(2, () -> helper.assertBlockPresent(Blocks.AIR, KIOSK))
                .thenSucceed();
    }

    /* A basket the three-slot tray has no room for costs nothing, and one that fits comes whole. */
    @GameTest(template = ARENA, timeoutTicks = 400, batch = "jsc_shop_tray")
    public static void basketTooBigForTheTray_isNotPaidFor(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork network = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        final CryptoShopTerminalBlockEntity terminal = place(helper);
        final TeracoinChain chain = TeracoinState.of(helper.getLevel().getServer()).chain();
        final TeracoinChain.Keys shop = chain.createWallet(RANDOM);
        final List<Item> goods = List.of(Items.COBBLESTONE, Items.DIRT, Items.SAND, Items.GRAVEL);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> goods.forEach(item -> network.seed(item, 64)))
                .thenWaitUntil(() -> helper.assertTrue(terminal.network() != null, "the kiosk is on the network"))
                .thenExecute(() -> {
                    final ShopBook book = ShopsState.of(helper.getLevel().getServer())
                            .book(terminal.network().asString());
                    book.setPayout(shop.address(), "shop");
                    goods.forEach(item -> book.offer(false, item(helper, item), Trc.of(1), Set.of()));
                    terminal.stick().setStackInSlot(0, new ItemStack(ComputingModule.VAULTIS_COLDKEY.get()));
                    final String payer = ShopTrade.payer(helper.getLevel(), terminal, null).orElseThrow().address();
                    credit(helper, chain, payer, Trc.of(1_000));
                    helper.assertValueEqual(ShopTrade.buy(helper.getLevel(), terminal, null, List.of(64, 64, 64, 64),
                            true), ShopTrade.Result.TRAY_FULL, "four stacks do not go into three slots");
                    helper.assertValueEqual(chain.balance(payer), Trc.of(1_000), "and nothing was paid");
                    helper.assertTrue(terminal.tray().getStackInSlot(0).isEmpty(), "nor handed out");
                    helper.assertValueEqual(ShopTrade.buy(helper.getLevel(), terminal, null, List.of(64, 64, 64, 0),
                            true), ShopTrade.Result.DONE, "three do");
                    int out = 0;
                    for (int slot = 0; slot < terminal.tray().getSlots(); slot++) {
                        out += terminal.tray().getStackInSlot(slot).getCount();
                    }
                    helper.assertValueEqual(out, 192, "every item paid for is in the tray");
                    helper.assertValueEqual(chain.balance(payer), Trc.of(808), "for 192 TRC");
                })
                .thenSucceed();
    }

    /* A shop whose buying wallet's key is not that address' takes nothing, as it could pay nothing. */
    @GameTest(template = ARENA, timeoutTicks = 400, batch = "jsc_shop_key")
    public static void shopWithAWalletItCannotSpendFrom_keepsNobodysItems(final GameTestHelper helper) {
        TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        final CryptoShopTerminalBlockEntity terminal = place(helper);
        final TeracoinChain chain = TeracoinState.of(helper.getLevel().getServer()).chain();
        final TeracoinChain.Keys rich = chain.createWallet(RANDOM);
        final TeracoinChain.Keys other = chain.createWallet(RANDOM);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(terminal.network() != null, "the kiosk is on the network"))
                .thenExecute(() -> {
                    final ShopBook book = ShopsState.of(helper.getLevel().getServer())
                            .book(terminal.network().asString());
                    credit(helper, chain, rich.address(), Trc.of(500));
                    book.setBuyWallet(rich.address(), other.key(), "not mine");
                    book.offer(true, item(helper, Items.OAK_LOG), Trc.of(1), Set.of());
                    terminal.stick().setStackInSlot(0, new ItemStack(ComputingModule.VAULTIS_COLDKEY.get()));
                    terminal.tray().setStackInSlot(0, new ItemStack(Items.OAK_LOG, 8));
                    helper.assertValueEqual(ShopTrade.sell(helper.getLevel(), terminal, null),
                            ShopTrade.Result.SHOP_CANNOT_PAY, "the shop cannot pay");
                    helper.assertValueEqual(terminal.tray().getStackInSlot(0).getCount(), 8, "and takes nothing");
                    helper.assertValueEqual(chain.balance(rich.address()), Trc.of(500), "from nobody's wallet");
                })
                .thenSucceed();
    }

    /* Shop Manager lists an item, renames a terminal (a taken name refused) and names the shop. */
    @GameTest(template = ARENA, timeoutTicks = 400, batch = "jsc_shop_manager")
    public static void shopManager_listsRenamesAndNamesTheShop(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork network = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        final CryptoShopTerminalBlockEntity terminal = place(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> network.seed(Items.EMERALD, 12))
                .thenWaitUntil(() -> helper.assertTrue(terminal.network() != null, "the kiosk is on the network"))
                .thenExecute(() -> {
                    final ShopManagerPayload.State listed = ask(helper, network, ShopManagerPayload.ADD_SELL,
                            List.of("5", ""), Optional.of(StorageKey.of(Items.EMERALD)));
                    helper.assertValueEqual(listed.note(), ShopManagerPayload.NOTE_DONE, "the emerald is listed");
                    helper.assertValueEqual(listed.sells().getFirst().inStorage(), 12L, "12 in storage");
                    helper.assertValueEqual(listed.terminals().size(), 1, "the shop sees its terminal");
                    final ShopManagerPayload.State renamed = ask(helper, network, ShopManagerPayload.RENAME,
                            List.of(CryptoShopTerminalBlockEntity.FIRST_NAME, "lobby"), Optional.empty());
                    helper.assertValueEqual(renamed.note(), ShopManagerPayload.NOTE_DONE, "renamed");
                    helper.assertValueEqual(terminal.terminalName(), "lobby", "the kiosk is the lobby now");
                    helper.assertValueEqual(ask(helper, network, ShopManagerPayload.SET_NAME,
                            List.of("Overworld Supply"), Optional.empty()).name(), "Overworld Supply",
                            "and the shop has its name");
                    helper.assertValueEqual(ask(helper, network, ShopManagerPayload.ADD_SELL, List.of("0", ""),
                            Optional.of(StorageKey.of(Items.EMERALD))).note(), ShopManagerPayload.NOTE_NO_PRICE,
                            "a listing needs a price");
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

    private static ShopManagerPayload.State ask(final GameTestHelper helper,
                                                final TestWorldBuilder.CraftingNetwork network, final int action,
                                                final List<String> args, final Optional<StorageKey> item) {
        final ShopManagerPayload.State state = ShopManagerPayloads.answer(new ShopManagerPayload.Ask(
                network.cc().hostAddress(), action, args, item), helper.getLevel());
        helper.assertTrue(state != null && state.linked(), "the shop answers");
        return state;
    }
}
