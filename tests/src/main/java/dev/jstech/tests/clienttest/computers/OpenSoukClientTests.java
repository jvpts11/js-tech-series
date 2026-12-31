/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.CaseFront;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.client.os.ActiveDesktop;
import dev.jstech.computers.client.os.CryptoWalletApp;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.DesktopWindow;
import dev.jstech.computers.client.os.IDesktopApp;
import dev.jstech.computers.client.os.web.BrowserApp;
import dev.jstech.computers.client.os.web.SoukPage;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.fs.SystemLayout;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.souk.SoukItems;
import dev.jstech.computers.souk.SoukService;
import dev.jstech.computers.souk.SoukSessions;
import dev.jstech.computers.souk.SoukSite;
import dev.jstech.computers.souk.SoukState;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.teracoin.Coldkeys;
import dev.jstech.computers.teracoin.FoundBlock;
import dev.jstech.computers.teracoin.TeracoinState;
import dev.jstech.computers.teracoin.Trc;
import dev.jstech.computers.teracoin.WalletFiles;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import java.util.Locale;
import java.util.SplittableRandom;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

/**
 * OpenSouk as a player meets it (computers/docs/design/teracoin.md, "OpenSouk"), each page as approved: the home
 * page's cards, a listing with where its items go, the check-out and the Crypto Wallet's Pay window it opens, its
 * Coldkey form, the buyer's orders, Sell something, the account's wallets, Join, and the site's admin.
 */
public final class OpenSoukClientTests {

    private static final int SETTLE = 4;
    private static final int SCREEN_WAIT = 160;
    private static final int BOOT_WAIT = 1_200;
    private static final int PAGE_WAIT = 30;
    private static final int OPENING = 40;
    private static final BlockPos COMPUTER = new BlockPos(5, 2, 2);
    private static final BlockPos MONITOR = COMPUTER.east();
    private static final BlockPos PLAYER_AT_MONITOR = new BlockPos(8, 2, 2);
    private static final BlockPos MAINFRAME = new BlockPos(1, 2, 2);
    private static final BlockPos RACK = new BlockPos(2, 2, 1);
    private static final BlockPos ROUTER = new BlockPos(3, 2, 2);
    private static final int SERVER = 0;
    private static final String BROWSER = "jsc:chromo";
    private static final String WALLET = "jsc:crypto_wallet";
    private static final String PASSWORD = "secret1";
    private static final String PIN = "4821";
    private static final String NETWORK = "Iron Network";

    private OpenSoukClientTests() {
    }

    /* The home page, a listing, the check-out, the Pay window it opens, and the buyer's orders. */
    @ClientTest(timeoutTicks = 6000)
    public static void opensouk_buyersPages_andThePayWindow(final ClientTestContext ctx) {
        final AtomicReference<String> host = new AtomicReference<>("");
        final int[] listings = new int[2];
        site(ctx, host);
        ctx.thenServer(SETTLE, level -> {
            final SoukSite site = souk(ctx, level);
            final String main = wallet(ctx, level, "main");
            credit(level, address(ctx, level, main), Trc.of(4_120));
            sample(level, site);
            site.join("Noor", SoukSessions.hash(site.id(), "Noor", PASSWORD), new SoukSite.WalletRef(
                    address(ctx, level, main), "main", "computer:" + hostname(ctx, level), true), 1L, false);
            listings[0] = site.browse(SoukSite.Kind.ITEM, "64 Diamonds").getFirst().id();
        });
        opened(ctx, BROWSER)
                .then(SETTLE, () -> browser(ctx).engine().go("http://" + host.get() + "/signin"))
                .thenWaitUntil(() -> page(ctx) != null && page(ctx).view() != null, BOOT_WAIT, "the site to answer")
                .then(SETTLE, () -> signIn(ctx, "Noor"))
                .thenWaitUntil(() -> signedIn(ctx, "Noor"), SCREEN_WAIT, "Noor to be signed in")
                .then(SETTLE, () -> ctx.mc().getToasts().clear())
                .thenScreenshot(PAGE_WAIT, "souk-home")
                .then(SETTLE, () -> go(ctx, host.get(), "/listing/" + listings[0]))
                .thenWaitUntil(() -> shows(ctx, "/listing/" + listings[0]), SCREEN_WAIT, "the listing")
                .then(SETTLE, () -> ctx.mc().getToasts().clear())
                .thenScreenshot(PAGE_WAIT, "souk-listing")
                .then(SETTLE, () -> page(ctx).press("buy"))
                .thenWaitUntil(() -> shows(ctx, "/checkout/" + listings[0]), SCREEN_WAIT, "the check-out")
                .then(SETTLE, () -> ctx.mc().getToasts().clear())
                .thenScreenshot(PAGE_WAIT, "souk-checkout")
                .then(SETTLE, () -> page(ctx).press("pay"))
                .thenWaitUntil(() -> app(ctx, WALLET) instanceof CryptoWalletApp wallet && wallet.paying(),
                        SCREEN_WAIT, "the Crypto Wallet to open on the payment")
                .then(OPENING, () -> window(ctx, WALLET).setMaximized(true))
                .then(SETTLE, () -> ctx.mc().getToasts().clear())
                .thenScreenshot(PAGE_WAIT, "wallet-pay")
                .then(SETTLE, () -> ((CryptoWalletApp) app(ctx, WALLET)).confirmPay(PIN))
                .thenWaitUntilServer(level -> souk(ctx, level).ordersOf("Noor").size() == 1, SCREEN_WAIT,
                        "the order to be paid", level -> "orders " + souk(ctx, level).ordersOf("Noor").size())
                .thenServer(SETTLE, level -> orders(ctx, level))
                .then(SETTLE, () -> {
                    ActiveDesktop.closeWindowFor(app(ctx, WALLET));
                    go(ctx, host.get(), "/orders");
                })
                .thenWaitUntil(() -> shows(ctx, "/orders") && page(ctx).view().orders().size() >= 4, SCREEN_WAIT,
                        "the orders")
                .then(SETTLE, () -> ctx.mc().getToasts().clear())
                .thenScreenshot(PAGE_WAIT, "souk-orders");
    }

    /* Sell something, the account's wallets, Join, and the site's admin. */
    @ClientTest(timeoutTicks = 6000)
    public static void opensouk_sellersPages_andTheAdmin(final ClientTestContext ctx) {
        final AtomicReference<String> host = new AtomicReference<>("");
        site(ctx, host);
        ctx.thenServer(SETTLE, level -> {
            final SoukSite site = souk(ctx, level);
            final String main = wallet(ctx, level, "main");
            final String till = wallet(ctx, level, "shop_till");
            credit(level, address(ctx, level, main), Trc.of(4_120));
            credit(level, address(ctx, level, till), Trc.of(812));
            sample(level, site);
            // Steve sells on the sample's home page; here his account keeps this computer's two wallets.
            final String where = "computer:" + hostname(ctx, level);
            final String sampled = site.account("Steve").payout();
            site.addWallet("Steve", new SoukSite.WalletRef(address(ctx, level, main), "main", where, false));
            site.addWallet("Steve", new SoukSite.WalletRef(address(ctx, level, till), "shop_till", where, false));
            site.setPayout("Steve", address(ctx, level, main));
            site.removeWallet("Steve", sampled);
            site.join("admin", SoukSessions.hash(site.id(), "admin", PASSWORD), new SoukSite.WalletRef(
                    address(ctx, level, till), "shop_till", where, true), 1L, true);
            site.setFee(20, site.feeAddress());
            final PersonalComputerBlockEntity pc = pc(ctx, level);
            final OsDef os = pc.installedOs();
            pc.services().files().write("C:/" + SystemLayout.documentsDirFor(os, OsRegistry.kernelOf(os))
                    + "/sorter.sigma", "sort the room, " + "x".repeat(14_000));
            dispute(site);
        });
        opened(ctx, BROWSER)
                .then(SETTLE, () -> browser(ctx).engine().go("http://" + host.get() + "/signin"))
                .thenWaitUntil(() -> page(ctx) != null && page(ctx).view() != null, BOOT_WAIT, "the site to answer")
                .then(SETTLE, () -> signIn(ctx, "Steve"))
                .thenWaitUntil(() -> signedIn(ctx, "Steve"), SCREEN_WAIT, "Steve to be signed in")
                .then(SETTLE, () -> go(ctx, host.get(), "/sell"))
                .thenWaitUntil(() -> shows(ctx, "/sell"), SCREEN_WAIT, "Sell something")
                .then(SETTLE, () -> {
                    page(ctx).press("kind:1");
                    page(ctx).type("title", "Sorter script for a storage room");
                    page(ctx).type("price", "3");
                })
                .then(SETTLE, () -> page(ctx).press("file"))
                .then(SETTLE, () -> page(ctx).press("pick:0"))
                .then(SETTLE, () -> ctx.mc().getToasts().clear())
                .thenScreenshot(PAGE_WAIT, "souk-sell")
                .then(SETTLE, () -> go(ctx, host.get(), "/account/wallets"))
                .thenWaitUntil(() -> shows(ctx, "/account/wallets"), SCREEN_WAIT, "the wallets")
                .then(SETTLE, () -> ctx.mc().getToasts().clear())
                .thenScreenshot(PAGE_WAIT, "souk-account")
                .then(SETTLE, () -> go(ctx, host.get(), "/account"))
                .thenWaitUntil(() -> shows(ctx, "/account"), SCREEN_WAIT, "the profile")
                .then(PAGE_WAIT, () -> page(ctx).press("signout"))
                .thenWaitUntil(() -> signedIn(ctx, ""), SCREEN_WAIT, "Steve to be signed out")
                .then(PAGE_WAIT, () -> go(ctx, host.get(), "/join"))
                .thenWaitUntil(() -> shows(ctx, "/join"), SCREEN_WAIT, "Join")
                .then(SETTLE, () -> {
                    page(ctx).type("name", "Noor");
                    page(ctx).type("password", "************");
                })
                .then(SETTLE, () -> ctx.mc().getToasts().clear())
                .thenScreenshot(PAGE_WAIT, "souk-join")
                .then(SETTLE, () -> go(ctx, host.get(), "/signin"))
                .thenWaitUntil(() -> shows(ctx, "/signin"), SCREEN_WAIT, "the sign-in page")
                .then(SETTLE, () -> signIn(ctx, "admin"))
                .thenWaitUntil(() -> signedIn(ctx, "admin"), SCREEN_WAIT, "the admin to be signed in")
                .then(SETTLE, () -> go(ctx, host.get(), "/admin"))
                .thenWaitUntil(() -> shows(ctx, "/admin") && !page(ctx).view().orders().isEmpty(), SCREEN_WAIT,
                        "the admin's page with its dispute")
                .then(SETTLE, () -> ctx.mc().getToasts().clear())
                .thenScreenshot(PAGE_WAIT, "souk-admin");
    }

    /* Paying from a Coldkey: the Pay window shows the device and waits for its button. */
    @ClientTest(timeoutTicks = 6000)
    public static void opensouk_payWindow_withAColdkey(final ClientTestContext ctx) {
        final AtomicReference<String> host = new AtomicReference<>("");
        final int[] listing = new int[1];
        site(ctx, host);
        ctx.thenServer(SETTLE, level -> {
            final PersonalComputerBlockEntity pc = pc(ctx, level);
            pc.front().insert(CaseFront.BAYS, new ItemStack(ComputingModule.VAULTIS_COLDKEY.get()));
            final SoukSite site = souk(ctx, level);
            final WalletFiles.Wallet cold = Coldkeys.walletOf(pc.front().held(CaseFront.BAYS), Coldkeys.pathOf(1),
                    TeracoinState.of(level.getServer()).chain(), new SplittableRandom(5));
            credit(level, cold.address(), Trc.of(25_000));
            sample(level, site);
            site.join("Noor", SoukSessions.hash(site.id(), "Noor", PASSWORD), new SoukSite.WalletRef(
                    cold.address(), "cold", "coldkey", true), 1L, false);
            listing[0] = site.browse(SoukSite.Kind.ITEM, "64 Diamonds").getFirst().id();
        });
        opened(ctx, BROWSER)
                .then(SETTLE, () -> browser(ctx).engine().go("http://" + host.get() + "/signin"))
                .thenWaitUntil(() -> page(ctx) != null && page(ctx).view() != null, BOOT_WAIT, "the site to answer")
                .then(SETTLE, () -> signIn(ctx, "Noor"))
                .thenWaitUntil(() -> signedIn(ctx, "Noor"), SCREEN_WAIT, "Noor to be signed in")
                .then(SETTLE, () -> go(ctx, host.get(), "/checkout/" + listing[0]))
                .thenWaitUntil(() -> shows(ctx, "/checkout/" + listing[0]), SCREEN_WAIT, "the check-out")
                .then(PAGE_WAIT, () -> page(ctx).press("pay"))
                .thenWaitUntil(() -> app(ctx, WALLET) instanceof CryptoWalletApp wallet && wallet.paying(),
                        SCREEN_WAIT, "the Crypto Wallet to open on the payment")
                .then(OPENING, () -> window(ctx, WALLET).setMaximized(true))
                .then(SETTLE, () -> ctx.mc().getToasts().clear())
                .thenScreenshot(PAGE_WAIT, "wallet-pay-coldkey")
                .then(SETTLE, () -> ((CryptoWalletApp) app(ctx, WALLET)).confirmPay(""))
                .thenWaitUntilServer(level -> souk(ctx, level).ordersOf("Noor").size() == 1, SCREEN_WAIT,
                        "the Coldkey's button to pay", level -> "orders " + souk(ctx, level).ordersOf("Noor").size());
    }

    /* The network, its rack's server running OpenSouk, and its name kept for the browser. */
    private static void site(final ClientTestContext ctx, final AtomicReference<String> host) {
        ctx.thenBuild(0, world -> {
                    world.placeRunningMainframe(MAINFRAME);
                    world.setBlock(MAINFRAME.east(), ComputingModule.HBW_CABLE);
                    world.placeSeededRack(RACK);
                    world.setBlock(ROUTER, ComputingModule.PERSONAL_ROUTER.get());
                    world.setBlock(ROUTER.east(), ComputingModule.ETHERNET_CABLE);
                    final PersonalComputerBlockEntity pc = world.placeRunningPersonalComputer(COMPUTER,
                            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "frames_10"));
                    pc.console().install(BROWSER);
                    pc.console().install(WALLET);
                    world.placeMonitor(MONITOR, Direction.EAST);
                })
                .thenServer(SETTLE, level -> rack(ctx, level).unitHost(SERVER).installOs(
                        ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "debian")))
                .thenWaitUntilServer(level -> up(rack(ctx, level).unitHost(SERVER)), BOOT_WAIT,
                        "the rack's server to come up", level -> "running=" + rack(ctx, level).unitHost(SERVER)
                                .isRunning())
                .thenServer(SETTLE, level -> {
                    rack(ctx, level).consoleOf(SERVER).install(Programs.OPENSOUK.toString());
                    // What the sample's sellers list is in the site's storage: nothing is paid for otherwise.
                    rack(ctx, level).getServerStorage(SERVER).insert(Items.DIAMOND, 64);
                    rack(ctx, level).getServerStorage(SERVER).insert(Items.GOLDEN_APPLE, 32);
                    rack(ctx, level).getServerStorage(SERVER).insert(Items.NETHERITE_INGOT, 8);
                })
                .thenWaitUntilServer(level -> SoukService.of(level, rack(ctx, level), SERVER).isPresent(),
                        SCREEN_WAIT, "OpenSouk to run on the server", level -> "no site")
                .thenServer(SETTLE, level -> {
                    final IOsHost server = rack(ctx, level).unitHost(SERVER);
                    // A name is the world's one network's: an earlier test's network gives it up.
                    NetworkNames.holder(level.getServer(), NETWORK).ifPresent(old -> NetworkNames.forget(
                            level.getServer(), old));
                    NetworkNames.name(level.getServer(), server.networkUuid(), NETWORK);
                    host.set(HostIndex.nodeOf(level, server.networkUuid(), server.nodeUuid())
                            .map(NetworkHosts.Host::hostname).orElse(""));
                });
    }

    /*
     * The sellers of the approved home page, each rated by a sale of their own, and their eight listings, newest last
     * so the first shows first.
     */
    private static void sample(final ServerLevel level, final SoukSite site) {
        final String[][] sellers = {{"Steve", "5"}, {"Alex", "4"}, {"Kai", "5"}, {"Mira", "4"}, {"Lena", "3"},
            {"Ravi", "4"}};
        site.join("Rater", "x", "trc1qraterpayoutaddress0000000", 1L);
        for (final String[] seller : sellers) {
            site.join(seller[0], SoukSessions.hash(site.id(), seller[0], PASSWORD), "trc1q"
                    + seller[0].toLowerCase(Locale.ROOT) + "payoutaddress00000", 3L);
            final SoukSite.Listing job = site.list(seller[0], SoukSite.Kind.OTHER, "A job done", "", Trc.of(1),
                    SoukSite.Goods.WORDS, 2L, new SoukSite.Origin("", ""));
            final SoukSite.Order order = site.buy(job.id(), "Rater", "", "trc1qrater", 0L, 2L);
            site.confirm(order.id(), "Rater");
            site.rate(order.id(), "Rater", Integer.parseInt(seller[1]));
        }
        list(level, site, "Alex", SoukSite.Kind.ITEM, "32 Golden Apples", 96, Items.GOLDEN_APPLE, 32);
        list(level, site, "Ravi", SoukSite.Kind.OTHER, "Escort to the End", 150, null, 0);
        list(level, site, "Lena", SoukSite.Kind.ITEM, "8 Netherite Ingots", 610, Items.NETHERITE_INGOT, 8);
        list(level, site, "Steve", SoukSite.Kind.FILE, "Sorter script .sigma", 3, null, 0);
        list(level, site, "Mira", SoukSite.Kind.ITEM, "Elytra, mended", 900, Items.ELYTRA, 1);
        list(level, site, "Kai", SoukSite.Kind.OTHER, "I build your house", 300, null, 0);
        list(level, site, "Alex", SoukSite.Kind.FILE, "Blast furnace plans .blz", 12, null, 0);
        final SoukSite.Listing diamonds = list(level, site, "Steve", SoukSite.Kind.ITEM, "64 Diamonds", 540,
                Items.DIAMOND, 64);
        SoukState.of(level.getServer()).noteChanges();
        if (diamonds == null) {
            throw new IllegalStateException("the sample's listing was refused");
        }
    }

    @Nullable
    private static SoukSite.Listing list(final ServerLevel level, final SoukSite site, final String seller,
                                         final SoukSite.Kind kind, final String title, final long trc,
                                         @Nullable final Item item, final int count) {
        final String encoded = item == null ? "" : SoukItems.encode(StorageKey.of(item), level.registryAccess());
        final String text = kind == SoukSite.Kind.ITEM ? "From the mesa mine, clean. 3 stacks more on request." : "";
        return site.list(seller, kind, title, text, Trc.of(trc), new SoukSite.Goods(encoded, count,
                kind == SoukSite.Kind.FILE ? "plans.blz" : "", kind == SoukSite.Kind.FILE ? "text" : "", 0), 3L,
                new SoukSite.Origin("", "Overworld Supply"));
    }

    /* Noor's other orders, as the approved page shows them: delivered, a file, held, and waiting at a terminal. */
    private static void orders(final ClientTestContext ctx, final ServerLevel level) {
        final SoukSite site = souk(ctx, level);
        final SoukSite.Order diamonds = site.ordersOf("Noor").getFirst();
        site.delivered(diamonds.id(), "Mesa Works");
        for (final String title : new String[]{"Blast furnace plans .blz", "I build your house",
            "8 Netherite Ingots"}) {
            final SoukSite.Listing listing = site.browse(null, title).getFirst();
            final SoukSite.Order order = site.buy(listing.id(), "Noor", "", "trc1qnoor", level.getGameTime(), 4L);
            if (listing.kind() == SoukSite.Kind.FILE) {
                site.filePaid(order.id());
            } else if (listing.kind() == SoukSite.Kind.ITEM) {
                site.atTerminal(order.id(), "Overworld Supply, lobby");
            }
        }
        SoukState.of(level.getServer()).noteChanges();
    }

    /* Two orders of anything else in dispute, for the admin's page. */
    private static void dispute(final SoukSite site) {
        site.join("Buyer", "x", "trc1qbuyerpayoutaddress0000000", 3L);
        for (final String[] one : new String[][]{{"I build your house", "half built"},
            {"Escort to the End", "never came"}}) {
            final SoukSite.Listing listing = site.browse(SoukSite.Kind.OTHER, one[0]).getFirst();
            final SoukSite.Order order = site.buy(listing.id(), "Buyer", "", "trc1qbuyer", 0L, 4L);
            site.dispute(order.id(), "Buyer", one[1]);
        }
    }

    /* Signs {@code name} in on the sign-in page the browser shows, as typing and pressing Sign in does. */
    private static void signIn(final ClientTestContext ctx, final String name) {
        page(ctx).type("name", name);
        page(ctx).type("password", PASSWORD);
        page(ctx).press("signin-button");
    }

    private static void go(final ClientTestContext ctx, final String host, final String path) {
        browser(ctx).engine().go("http://" + host + path);
    }

    /*
     * Whether the page shows {@code name} signed in, or no one for an empty name; the page is gone a moment while the
     * browser loads the next.
     */
    private static boolean signedIn(final ClientTestContext ctx, final String name) {
        final SoukPage page = page(ctx);
        return page != null && page.view() != null && name.equals(page.view().account());
    }

    private static boolean shows(final ClientTestContext ctx, final String target) {
        final SoukPage page = page(ctx);
        return page != null && target.equals(page.target()) && page.view() != null
                && target.equals(page.view().target());
    }

    /* The computer the site's network built, its desktop opened and {@code program} maximized on it. */
    private static ClientTestContext opened(final ClientTestContext ctx, final String program) {
        return ctx.thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenWaitUntil(() -> !ctx.screen(DesktopScreen.class).launcherLabels().isEmpty(), SCREEN_WAIT,
                        "the desktop to list its programs")
                .then(SETTLE, () -> DesktopScreen.requestOpen(program))
                .thenWaitUntil(() -> window(ctx, program) != null, SCREEN_WAIT, program + " to open in a window")
                .then(OPENING, () -> window(ctx, program).setMaximized(true))
                .thenWaitUntil(() -> window(ctx, program).maximized(), SCREEN_WAIT, program + " to be maximized");
    }

    private static String wallet(final ClientTestContext ctx, final ServerLevel level, final String name) {
        final PersonalComputerBlockEntity pc = pc(ctx, level);
        return WalletFiles.write(pc.services().files(), WalletFiles.folder(pc), name,
                TeracoinState.of(level.getServer()).chain().createWallet(new SplittableRandom(name.hashCode())),
                (char) 0);
    }

    private static String address(final ClientTestContext ctx, final ServerLevel level, final String path) {
        return WalletFiles.read(pc(ctx, level).services().files(), path).map(WalletFiles.Wallet::address)
                .orElse("");
    }

    private static void credit(final ServerLevel level, final String address, final long units) {
        final TeracoinState state = TeracoinState.of(level.getServer());
        state.chain().creditAlone(new FoundBlock(state.chain().height(), level.getGameTime(), level.getDayTime(),
                units, 1L, "test", "test", address, "", false));
        state.setDirty();
    }

    private static String hostname(final ClientTestContext ctx, final ServerLevel level) {
        final PersonalComputerBlockEntity pc = pc(ctx, level);
        return HostIndex.nodeOf(level, pc.networkUuid(), pc.nodeUuid()).map(NetworkHosts.Host::hostname)
                .orElse("pc");
    }

    private static SoukSite souk(final ClientTestContext ctx, final ServerLevel level) {
        return SoukService.state(level.getServer(), SoukService.of(level, rack(ctx, level), SERVER).orElseThrow());
    }

    private static ServerRackBlockEntity rack(final ClientTestContext ctx, final ServerLevel level) {
        return (ServerRackBlockEntity) level.getBlockEntity(ctx.abs(RACK));
    }

    private static PersonalComputerBlockEntity pc(final ClientTestContext ctx, final ServerLevel level) {
        return (PersonalComputerBlockEntity) level.getBlockEntity(ctx.abs(COMPUTER));
    }

    private static boolean up(final IOsHost server) {
        return server.isRunning() && !server.booting() && !server.needsPost();
    }

    @Nullable
    private static BrowserApp browser(final ClientTestContext ctx) {
        final IDesktopApp app = app(ctx, BROWSER);
        return app instanceof BrowserApp browser ? browser : null;
    }

    @Nullable
    private static SoukPage page(final ClientTestContext ctx) {
        final BrowserApp browser = browser(ctx);
        return browser == null ? null : browser.soukPage();
    }

    @Nullable
    private static IDesktopApp app(final ClientTestContext ctx, final String program) {
        final DesktopWindow window = window(ctx, program);
        return window == null ? null : window.app();
    }

    @Nullable
    private static DesktopWindow window(final ClientTestContext ctx, final String program) {
        final DesktopScreen desktop = ctx.openScreen(DesktopScreen.class);
        return desktop == null ? null : desktop.windowFor(program);
    }
}
