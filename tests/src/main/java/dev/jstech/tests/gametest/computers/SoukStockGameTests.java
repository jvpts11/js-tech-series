/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.operation.payload.souk.SoukActions;
import dev.jstech.computers.operation.payload.souk.SoukPayload;
import dev.jstech.computers.operation.payload.souk.SoukPayloads;
import dev.jstech.computers.operation.payload.teracoin.WalletPayloads;
import dev.jstech.computers.operation.payload.teracoin.WalletRequestPayload;
import dev.jstech.computers.operation.payload.teracoin.WalletStatePayload;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.souk.SoukPayments;
import dev.jstech.computers.souk.SoukService;
import dev.jstech.computers.souk.SoukState;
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
import java.util.SplittableRandom;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Nobody pays OpenSouk for items that are gone (computers/docs/design/teracoin.md, "OpenSouk"): a listing whose items
 * were taken out of the site's storage since is not paid for, whether they went before the check-out or while the
 * wallet waited for its PIN, and the buyer keeps every TRC.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class SoukStockGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 4;
    private static final SplittableRandom RANDOM = new SplittableRandom(41);
    private static final StorageKey DIAMOND = StorageKey.of(Items.DIAMOND);
    private static final int LISTED = 8;
    private static final long PRICE = 40;

    private SoukStockGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 1_200, batch = "jsc_opensouk_stock")
    public static void buyer_paysNothingForItemsTakenOutOfTheSitesStorage(final GameTestHelper helper) {
        final Shop shop = new Shop(helper, TestWorldBuilder.forGameTest(helper).buildCraftingNetwork());
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> helper.assertTrue(shop.server().installOs(
                        ResourceLocation.fromNamespaceAndPath("jsc", "debian")), "Debian installs on the server"))
                .thenWaitUntil(() -> helper.assertTrue(shop.server().isRunning() && !shop.server().booting()
                        && !shop.server().needsPost(), "the server comes up"))
                .thenExecute(() -> shop.network().rack().consoleOf(0).install(Programs.OPENSOUK.toString()))
                .thenWaitUntil(() -> helper.assertTrue(SoukService.of(helper.getLevel(), shop.network().rack(), 0)
                        .isPresent(), "OpenSouk runs on it"))
                .thenExecute(() -> {
                    shop.network().seed(Items.DIAMOND, LISTED);
                    final String buyer = shop.wallet("buyer");
                    final String steve = shop.ask("/join", SoukActions.JOIN, "", Optional.empty(), "Steve", "secret1",
                            shop.wallet("seller")).token();
                    final SoukPayload.View listed = shop.ask("/sell", SoukActions.SELL, steve, Optional.of(DIAMOND),
                            "0", "8 Diamonds", "", Long.toString(PRICE), Integer.toString(LISTED), "0");
                    helper.assertValueEqual(listed.note(), SoukActions.NOTE_LISTED, "the diamonds are listed");
                    final String alex = shop.ask("/join", SoukActions.JOIN, "", Optional.empty(), "Alex", "secret2",
                            buyer).token();
                    shop.credit(shop.addressOf(buyer), Trc.of(PRICE));

                    shop.takeOut();
                    helper.assertValueEqual(shop.checkOut(listed.noteText(), alex, buyer).note(),
                            SoukActions.NOTE_NOT_THERE, "with them gone, the check-out says so");
                    helper.assertTrue(SoukPayments.on(shop.browser().hostAddress()) == null, "and asks for nothing");

                    shop.network().seed(Items.DIAMOND, LISTED);
                    helper.assertValueEqual(shop.checkOut(listed.noteText(), alex, buyer).note(),
                            SoukActions.NOTE_PAYING, "there again, it is paid for in the wallet");
                    shop.takeOut();
                    final WalletStatePayload paid = WalletPayloads.answer(new WalletRequestPayload(
                            shop.browser().hostAddress(), WalletRequestPayload.PAY, buyer, "4821", "",
                            SoukPayments.on(shop.browser().hostAddress()).id(), 0L, 0, 0), shop.player(),
                            helper.getLevel());
                    helper.assertTrue(paid != null && paid.current().note() == WalletStatePayload.NOTE_PAY_GONE,
                            "gone while the wallet waited, nothing is paid");
                    helper.assertValueEqual(shop.chain().balance(shop.addressOf(buyer)), Trc.of(PRICE),
                            "the buyer's TRC");
                    helper.assertTrue(SoukState.of(helper.getLevel().getServer()).site(shop.server().nodeUuid().value()
                            .toString()).ordersOf("Alex").isEmpty(), "and no order is made");
                })
                .thenSucceed();
    }

    /** A network with a rack's server, and the Crafting Computer that browses its site. */
    private record Shop(GameTestHelper helper, TestWorldBuilder.CraftingNetwork network) {

        IOsHost server() {
            return network.rack().unitHost(0);
        }

        AbstractComputerBlockEntity browser() {
            return network.cc();
        }

        ServerPlayer player() {
            return FakePlayerFactory.getMinecraft(helper.getLevel());
        }

        TeracoinChain chain() {
            return TeracoinState.of(helper.getLevel().getServer()).chain();
        }

        /* A new wallet's file on the browsing computer: its path. */
        String wallet(final String name) {
            final String path = WalletFiles.write(browser().services().files(), WalletFiles.folder(browser()), name,
                    chain().createWallet(RANDOM), (char) 0);
            helper.assertTrue(path != null, "the wallet " + name + " is written");
            return path;
        }

        String addressOf(final String path) {
            return WalletFiles.read(browser().services().files(), path).map(WalletFiles.Wallet::address).orElse("");
        }

        void credit(final String address, final long units) {
            chain().creditAlone(new FoundBlock(chain().height(), helper.getLevel().getGameTime(), 0L, units, 1L, "test",
                    "test", address, "", false));
            TeracoinState.of(helper.getLevel().getServer()).setDirty();
        }

        /* Takes every diamond out of the network, as anybody on it may. */
        void takeOut() {
            final long out = network.storage(helper.getLevel()).select(DIAMOND, LISTED,
                    (key, amount, simulate) -> amount);
            helper.assertTrue(out == LISTED, "the diamonds are taken out; " + out);
        }

        SoukPayload.View checkOut(final String listing, final String token, final String wallet) {
            return ask("/checkout/" + listing, SoukActions.PAY, token, Optional.empty(), listing, wallet, "0");
        }

        SoukPayload.View ask(final String target, final int action, final String token,
                             final Optional<StorageKey> item, final String... args) {
            final String hostname = HostIndex.nodeOf(helper.getLevel(), server().networkUuid(), server().nodeUuid())
                    .map(NetworkHosts.Host::hostname).orElse("");
            final SoukPayload.View view = SoukPayloads.answer(new SoukPayload.Ask(browser().hostAddress(), hostname,
                    false, target, action, List.of(args), token, item), player(), helper.getLevel());
            helper.assertTrue(view != null && view.note() != SoukActions.NOTE_SITE_DOWN, "the site answers " + target);
            return view;
        }
    }
}
