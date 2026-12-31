/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.machine.FileService;
import dev.jstech.computers.machine.HttpAnswer;
import dev.jstech.computers.operation.payload.souk.SoukActions;
import dev.jstech.computers.operation.payload.souk.SoukPayload;
import dev.jstech.computers.operation.payload.souk.SoukPayloads;
import dev.jstech.computers.operation.payload.teracoin.WalletPayloads;
import dev.jstech.computers.operation.payload.teracoin.WalletRequestPayload;
import dev.jstech.computers.operation.payload.teracoin.WalletStatePayload;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.fs.SystemLayout;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.souk.SoukPayments;
import dev.jstech.computers.souk.SoukService;
import dev.jstech.computers.souk.SoukSite;
import dev.jstech.computers.souk.SoukState;
import dev.jstech.computers.souk.SoukTicks;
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
 * OpenSouk in a world (computers/docs/design/teracoin.md, "OpenSouk"): a server running the service answers its web
 * ports as OpenSouk; accounts are made and signed in to; a listing of anything else is paid for from a wallet, its
 * PIN chosen at its first payment, into the site's escrow, and paid out to the seller once the buyer confirms and the
 * escrow has the TRC; a file bought is written into the buyer's Downloads; the admin's account is made from the site's
 * own network and decides a dispute, the refund going back to the wallet that paid; items kept on the site's own
 * network are delivered as soon as they are paid for.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class OpenSoukGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 4;
    private static final SplittableRandom RANDOM = new SplittableRandom(23);
    private static final String PIN = "4821";
    /* A send's ten minutes for a block, and a tick past them. */
    private static final long LATE = 12_001L;

    private OpenSoukGameTests() {
    }

    /* Its web port answers as OpenSouk; an order of anything else is paid into escrow, then out to its seller. */
    @GameTest(template = ARENA, timeoutTicks = 1_200, batch = "jsc_opensouk_pay")
    public static void opensouk_answersAsTheSite_andAPaymentGoesThroughEscrowToTheSeller(final GameTestHelper helper) {
        final Shop shop = Shop.build(helper);
        final HttpAnswer[] answered = new HttpAnswer[1];
        helper.startSequence()
                .thenExecuteAfter(SETTLE, shop::installServer)
                .thenWaitUntil(shop::serverUp)
                .thenExecute(shop::installSouk)
                .thenWaitUntil(shop::soukUp)
                .thenExecute(() -> shop.browser().services().http().requestFor(answer -> answered[0] = answer, "GET",
                        "http://" + shop.hostname() + "/", "", List.of(), false))
                .thenWaitUntil(() -> helper.assertTrue(answered[0] != null, "the site answers"))
                .thenExecute(() -> {
                    helper.assertTrue(answered[0].headers().stream().anyMatch(h -> h.startsWith(SoukService.HEADER)),
                            "its answer says it is OpenSouk's; headers " + answered[0].headers());
                    helper.assertTrue(answered[0].body().contains("OpenSouk"), "and its page is the site's");
                    final String seller = shop.wallet("seller");
                    final String buyer = shop.wallet("buyer");
                    final SoukPayload.View joined = shop.ask("/join", SoukActions.JOIN, "", "Steve", "secret1",
                            seller);
                    helper.assertValueEqual(joined.note(), SoukActions.NOTE_JOINED, "Steve's account is made");
                    final SoukPayload.View listed = shop.ask("/sell", SoukActions.SELL, joined.token(), "2",
                            "I build your house", "Two floors, stone.", "300", "", "0");
                    helper.assertValueEqual(listed.note(), SoukActions.NOTE_LISTED, "the listing goes up");
                    final int listing = Integer.parseInt(listed.noteText());
                    final SoukPayload.View alex = shop.ask("/join", SoukActions.JOIN, "", "Alex", "secret2", buyer);
                    shop.credit(shop.addressOf(buyer), Trc.of(500));
                    final SoukPayload.View paying = shop.ask("/checkout/" + listing, SoukActions.PAY, alex.token(),
                            Integer.toString(listing), buyer, "0");
                    helper.assertValueEqual(paying.note(), SoukActions.NOTE_PAYING, "the Crypto Wallet is asked");
                    final SoukPayments.Request request = SoukPayments.on(shop.browser().hostAddress());
                    helper.assertTrue(request != null && request.amount() == Trc.of(300), "it waits, for 300 TRC");
                    helper.assertValueEqual(shop.pay(buyer, request.id(), "12").current().note(),
                            WalletStatePayload.NOTE_NO_PIN, "a PIN of two letters is too short");
                    helper.assertValueEqual(shop.pay(buyer, request.id(), PIN).current().note(),
                            WalletStatePayload.NOTE_PAID, "the first PIN typed becomes the wallet's, and it pays");
                    final SoukSite site = shop.site();
                    helper.assertValueEqual(site.ordersOf("Alex").size(), 1, "Alex has the order");
                    helper.assertValueEqual(shop.chain().balance(shop.addressOf(buyer)), Trc.of(200),
                            "300 TRC left Alex's wallet at once");
                    helper.assertValueEqual(site.ordersOf("Alex").getFirst().state(), SoukSite.OrderState.PAID,
                            "held until confirmed");
                    final int order = site.ordersOf("Alex").getFirst().id();
                    helper.assertValueEqual(shop.ask("/orders", SoukActions.CONFIRM, alex.token(),
                            Integer.toString(order)).note(), SoukActions.NOTE_CONFIRMED, "Alex confirms");
                    helper.assertValueEqual(site.owed().size(), 1, "the site owes Steve, the fee unset");
                    SoukTicks.second(helper.getLevel().getServer(), false);
                    helper.assertValueEqual(site.owed().size(), 1, "the escrow has not received the TRC yet");
                    shop.chain().confirmLate(helper.getLevel().getGameTime() + LATE);
                    SoukTicks.second(helper.getLevel().getServer(), false);
                    helper.assertTrue(site.owed().isEmpty(), "with the TRC in escrow, Steve is paid");
                    shop.chain().confirmLate(helper.getLevel().getGameTime() + 2 * LATE);
                    helper.assertValueEqual(shop.chain().balance(shop.addressOf(seller)), Trc.of(300),
                            "Steve's wallet has the 300 TRC");
                })
                .thenSucceed();
    }

    /* A file bought is written into the buyer's Downloads; a wrong PIN pays nothing. */
    @GameTest(template = ARENA, timeoutTicks = 1_200, batch = "jsc_opensouk_file")
    public static void opensouk_file_isWrittenIntoTheBuyersDownloads(final GameTestHelper helper) {
        final Shop shop = Shop.build(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, shop::installServer)
                .thenWaitUntil(shop::serverUp)
                .thenExecute(shop::installSouk)
                .thenWaitUntil(shop::soukUp)
                .thenExecute(() -> {
                    final FileService files = shop.browser().services().files();
                    final OsDef os = shop.browser().installedOs();
                    final String documents = "C:/" + SystemLayout.documentsDirFor(os, OsRegistry.kernelOf(os));
                    helper.assertTrue(files.write(documents + "/sorter.sigma", "sort the room"),
                            "the seller's file is written");
                    final String seller = shop.wallet("seller");
                    final String buyer = shop.wallet("buyer");
                    final SoukPayload.View steve = shop.ask("/join", SoukActions.JOIN, "", "Steve", "secret1", seller);
                    final SoukPayload.View listed = shop.ask("/sell", SoukActions.SELL, steve.token(), "1",
                            "Sorter script", "", "3", "sorter.sigma", "2");
                    helper.assertValueEqual(listed.note(), SoukActions.NOTE_LISTED, "the file is listed; note "
                            + listed.noteText());
                    final int listing = Integer.parseInt(listed.noteText());
                    final SoukPayload.View alex = shop.ask("/join", SoukActions.JOIN, "", "Alex", "secret2", buyer);
                    shop.credit(shop.addressOf(buyer), Trc.of(10));
                    shop.ask("/checkout/" + listing, SoukActions.PAY, alex.token(), Integer.toString(listing), buyer,
                            "0");
                    final long id = SoukPayments.on(shop.browser().hostAddress()).id();
                    helper.assertValueEqual(shop.pay(buyer, id, PIN).current().note(), WalletStatePayload.NOTE_PAID,
                            "paid");
                    final String downloads = "C:/" + SystemLayout.downloadsDirFor(os, OsRegistry.kernelOf(os));
                    helper.assertTrue(files.exists(downloads + "/sorter.sigma"), "the copy is in Downloads");
                    shop.ask("/checkout/" + listing, SoukActions.PAY, alex.token(), Integer.toString(listing), buyer,
                            "0");
                    final long again = SoukPayments.on(shop.browser().hostAddress()).id();
                    helper.assertValueEqual(shop.pay(buyer, again, "9999").current().note(),
                            WalletStatePayload.NOTE_WRONG_PIN, "a wrong PIN pays nothing");
                    helper.assertValueEqual(shop.chain().balance(shop.addressOf(buyer)), Trc.of(7),
                            "only the first copy was paid for");
                    final SoukPayload.View download = shop.ask("/orders", SoukActions.DOWNLOAD, alex.token(),
                            Integer.toString(shop.site().ordersOf("Alex").getFirst().id()));
                    helper.assertValueEqual(download.note(), SoukActions.NOTE_DOWNLOADED, "and downloaded again");
                })
                .thenSucceed();
    }

    /* The admin is made from the site's network, sets the fee, and refunds a disputed order to the wallet that paid. */
    @GameTest(template = ARENA, timeoutTicks = 1_200, batch = "jsc_opensouk_admin")
    public static void opensouk_admin_setsTheFeeAndRefundsADispute(final GameTestHelper helper) {
        final Shop shop = Shop.build(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, shop::installServer)
                .thenWaitUntil(shop::serverUp)
                .thenExecute(shop::installSouk)
                .thenWaitUntil(shop::soukUp)
                .thenExecute(() -> {
                    final String owner = shop.wallet("owner");
                    final String seller = shop.wallet("seller");
                    final String buyer = shop.wallet("buyer");
                    final SoukPayload.View admin = shop.ask("/join", SoukActions.JOIN, "", "admin", "secret0", owner);
                    helper.assertValueEqual(admin.note(), SoukActions.NOTE_JOINED,
                            "the admin's account is made from the site's own network");
                    helper.assertValueEqual(shop.ask("/admin", SoukActions.SET_FEE, admin.token(), "50").note(),
                            SoukActions.NOTE_FEE_SET, "the admin sets the fee to 5%");
                    final SoukPayload.View steve = shop.ask("/join", SoukActions.JOIN, "", "Steve", "secret1", seller);
                    helper.assertValueEqual(shop.ask("/admin", SoukActions.SET_FEE, steve.token(), "900").note(),
                            SoukActions.NOTE_ADMIN_ONLY, "Steve may not");
                    final int listing = Integer.parseInt(shop.ask("/sell", SoukActions.SELL, steve.token(), "2",
                            "Escort to the End", "", "150", "", "0").noteText());
                    final SoukPayload.View alex = shop.ask("/join", SoukActions.JOIN, "", "Alex", "secret2", buyer);
                    shop.credit(shop.addressOf(buyer), Trc.of(150));
                    shop.ask("/checkout/" + listing, SoukActions.PAY, alex.token(), Integer.toString(listing), buyer,
                            "0");
                    shop.pay(buyer, SoukPayments.on(shop.browser().hostAddress()).id(), PIN);
                    final SoukSite.Order order = shop.site().ordersOf("Alex").getFirst();
                    helper.assertValueEqual(order.fee(), Trc.of(150) * 50 / 1000, "the order owes the 5% fee");
                    helper.assertValueEqual(shop.ask("/orders", SoukActions.DISPUTE, alex.token(),
                            Integer.toString(order.id()), "never came").note(), SoukActions.NOTE_DISPUTED,
                            "Alex disputes it");
                    final SoukPayload.View disputes = shop.ask("/admin", SoukActions.VIEW, admin.token());
                    helper.assertValueEqual(disputes.orders().size(), 1, "the admin sees the dispute");
                    final SoukPayload.View decided = shop.ask("/admin", SoukActions.DECIDE, admin.token(),
                            Integer.toString(order.id()), "0");
                    helper.assertValueEqual(decided.note(), SoukActions.NOTE_REFUNDED, "and refunds");
                    helper.assertValueEqual(decided.noteText(), Trc.money(Trc.of(150)) + SoukActions.NOTE_PARTS
                            + "Alex", "saying how much, and to whom");
                    helper.assertValueEqual(shop.site().owed().getFirst().address(), shop.addressOf(buyer),
                            "the refund goes back to the wallet that paid");
                })
                .thenSucceed();
    }

    /* Items kept on the site's own network are delivered as soon as they are paid for. */
    @GameTest(template = ARENA, timeoutTicks = 1_200, batch = "jsc_opensouk_items")
    public static void opensouk_items_onTheSitesNetwork_areDeliveredAtOnce(final GameTestHelper helper) {
        final Shop shop = Shop.build(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, shop::installServer)
                .thenWaitUntil(shop::serverUp)
                .thenExecute(shop::installSouk)
                .thenWaitUntil(shop::soukUp)
                .thenExecute(() -> {
                    shop.network().seed(Items.DIAMOND, 64);
                    final String seller = shop.wallet("seller");
                    final String buyer = shop.wallet("buyer");
                    final SoukPayload.View steve = shop.ask("/join", SoukActions.JOIN, "", "Steve", "secret1", seller);
                    final SoukPayload.View listed = SoukPayloads.answer(new SoukPayload.Ask(
                            shop.browser().hostAddress(), shop.hostname(), false, "/sell", SoukActions.SELL,
                            List.of("0", "8 Diamonds", "", "40", "8", "0"), steve.token(),
                            Optional.of(StorageKey.of(Items.DIAMOND))), shop.player(), helper.getLevel());
                    helper.assertValueEqual(listed.note(), SoukActions.NOTE_LISTED, "8 of the network's diamonds");
                    final int listing = Integer.parseInt(listed.noteText());
                    final SoukPayload.View tooMany = SoukPayloads.answer(new SoukPayload.Ask(
                            shop.browser().hostAddress(), shop.hostname(), false, "/sell", SoukActions.SELL,
                            List.of("0", "All the diamonds", "", "40", "60", "0"), steve.token(),
                            Optional.of(StorageKey.of(Items.DIAMOND))), shop.player(), helper.getLevel());
                    helper.assertValueEqual(tooMany.note(), SoukActions.NOTE_TOO_FEW,
                            "the 8 listed are held: 56 are left to list");
                    final SoukPayload.View alex = shop.ask("/join", SoukActions.JOIN, "", "Alex", "secret2", buyer);
                    shop.credit(shop.addressOf(buyer), Trc.of(40));
                    final SoukPayload.View way = shop.ask("/listing/" + listing, SoukActions.VIEW, alex.token());
                    helper.assertTrue(!way.deliver().isEmpty() && way.deliver().getFirst().allowed(),
                            "the buyer's own network takes them");
                    shop.ask("/checkout/" + listing, SoukActions.PAY, alex.token(), Integer.toString(listing), buyer,
                            "0");
                    shop.pay(buyer, SoukPayments.on(shop.browser().hostAddress()).id(), PIN);
                    helper.assertValueEqual(shop.site().ordersOf("Alex").getFirst().state(),
                            SoukSite.OrderState.DELIVERED, "on the site's own network they are delivered at once");
                    helper.assertTrue(!shop.site().owed().isEmpty(), "and the seller is owed");
                })
                .thenSucceed();
    }

    /** A network with a rack's server, and the Crafting Computer that browses its site, for one test. */
    private record Shop(GameTestHelper helper, TestWorldBuilder.CraftingNetwork network) {

        static Shop build(final GameTestHelper helper) {
            return new Shop(helper, TestWorldBuilder.forGameTest(helper).buildCraftingNetwork());
        }

        ServerRackBlockEntity rack() {
            return network.rack();
        }

        IOsHost server() {
            return rack().unitHost(0);
        }

        AbstractComputerBlockEntity browser() {
            return network.cc();
        }

        ServerPlayer player() {
            return FakePlayerFactory.getMinecraft(helper.getLevel());
        }

        void installServer() {
            helper.assertTrue(server().installOs(ResourceLocation.fromNamespaceAndPath("jsc", "debian")),
                    "Debian installs on the server");
        }

        void serverUp() {
            helper.assertTrue(server().isRunning() && !server().booting() && !server().needsPost(),
                    "the server comes up");
        }

        void installSouk() {
            rack().consoleOf(0).install(Programs.OPENSOUK.toString());
        }

        void soukUp() {
            helper.assertTrue(SoukService.of(helper.getLevel(), rack(), 0).isPresent(), "OpenSouk runs on it");
        }

        String hostname() {
            return HostIndex.nodeOf(helper.getLevel(), server().networkUuid(), server().nodeUuid())
                    .map(NetworkHosts.Host::hostname).orElse("");
        }

        SoukSite site() {
            return SoukState.of(helper.getLevel().getServer()).site(server().nodeUuid().value().toString());
        }

        TeracoinChain chain() {
            return TeracoinState.of(helper.getLevel().getServer()).chain();
        }

        /* A new wallet's file on the browsing computer: its path. */
        String wallet(final String name) {
            final FileService files = browser().services().files();
            final String path = WalletFiles.write(files, WalletFiles.folder(browser()), name,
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

        SoukPayload.View ask(final String target, final int action, final String token, final String... args) {
            final SoukPayload.View view = SoukPayloads.answer(new SoukPayload.Ask(browser().hostAddress(), hostname(),
                    false, target, action, List.of(args), token, Optional.empty()), player(), helper.getLevel());
            helper.assertTrue(view != null && view.note() != SoukActions.NOTE_SITE_DOWN,
                    "the site answers " + target);
            return view;
        }

        WalletStatePayload pay(final String wallet, final long request, final String pin) {
            final WalletStatePayload state = WalletPayloads.answer(new WalletRequestPayload(browser().hostAddress(),
                    WalletRequestPayload.PAY, wallet, pin, "", request, 0L, 0, 0), player(), helper.getLevel());
            helper.assertTrue(state != null, "the wallet answers");
            return state;
        }
    }
}
