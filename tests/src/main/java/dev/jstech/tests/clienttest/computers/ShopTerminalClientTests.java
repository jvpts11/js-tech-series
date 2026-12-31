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
import dev.jstech.computers.block.CryptoShopTerminalBlock;
import dev.jstech.computers.blockentity.CryptoShopTerminalBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.client.CryptoShopTerminalScreen;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.DesktopWindow;
import dev.jstech.computers.client.os.ShopManagerApp;
import dev.jstech.computers.menu.CryptoShopTerminalMenu;
import dev.jstech.computers.shop.ShopBook;
import dev.jstech.computers.shop.ShopTrade;
import dev.jstech.computers.shop.ShopsState;
import dev.jstech.computers.souk.SoukItems;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.teracoin.FoundBlock;
import dev.jstech.computers.teracoin.TeracoinState;
import dev.jstech.computers.teracoin.Trc;
import dev.jstech.computers.teracoin.WalletFiles;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import java.util.Set;
import java.util.SplittableRandom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import org.jetbrains.annotations.Nullable;

/**
 * The Crypto Shop Terminal and Shop Manager as a player meets them (computers/docs/design/teracoin.md, "The Crypto
 * Shop Terminal"), as approved: the kiosk standing in the world, its window with a basket and a Coldkey on its stick,
 * and Shop Manager's Listings, Sales and Terminals.
 */
public final class ShopTerminalClientTests {

    private static final int SETTLE = 4;
    private static final int SCREEN_WAIT = 160;
    private static final int BOOT_WAIT = 1_200;
    private static final int OPENING = 40;
    private static final int PAGE_WAIT = 20;
    private static final BlockPos MAINFRAME = new BlockPos(1, 2, 2);
    private static final BlockPos RACK = new BlockPos(2, 2, 1);
    private static final BlockPos ROUTER = new BlockPos(3, 2, 2);
    private static final BlockPos CABLE = ROUTER.east();
    /* The kiosks stand along the cable, south of it, their backs to it. */
    private static final BlockPos[] KIOSKS = {new BlockPos(4, 2, 3), new BlockPos(5, 2, 3), new BlockPos(6, 2, 3)};
    private static final BlockPos PLAYER_AT_KIOSK = new BlockPos(4, 2, 6);
    private static final BlockPos COMPUTER = new BlockPos(7, 2, 2);
    private static final BlockPos MONITOR = COMPUTER.east();
    private static final BlockPos PLAYER_AT_MONITOR = new BlockPos(10, 2, 2);
    private static final String MANAGER = "jsc:shop_manager";
    private static final String[] NAMES = {"lobby", "market", "gate"};
    private static final String NETWORK = "Iron Network";

    private ShopTerminalClientTests() {
    }

    /* The kiosk in the world, then its window with two diamonds and an ender pearl in the basket. */
    @ClientTest(timeoutTicks = 3000)
    public static void shopTerminal_inTheWorld_andItsWindow(final ClientTestContext ctx) {
        shop(ctx);
        ctx.thenTeleport(SETTLE, PLAYER_AT_KIOSK, Direction.NORTH)
                .thenScreenshot(PAGE_WAIT, "shop-terminal-world")
                .thenRightClick(SETTLE, KIOSKS[0])
                .thenAwaitScreen(CryptoShopTerminalScreen.class, SCREEN_WAIT)
                .thenWaitUntil(() -> ctx.screen(CryptoShopTerminalScreen.class).getMenu().view().rows().size() >= 6,
                        SCREEN_WAIT, "the terminal to list what it sells")
                .then(SETTLE, () -> {
                    final CryptoShopTerminalScreen screen = ctx.screen(CryptoShopTerminalScreen.class);
                    screen.press(CryptoShopTerminalMenu.BUTTON_ADD);
                    screen.press(CryptoShopTerminalMenu.BUTTON_ADD);
                    screen.press(CryptoShopTerminalMenu.BUTTON_ADD + 2);
                })
                .thenWaitUntil(() -> ctx.screen(CryptoShopTerminalScreen.class).getMenu().view().basket().size() > 2
                        && ctx.screen(CryptoShopTerminalScreen.class).getMenu().view().basket().get(2) == 1,
                        SCREEN_WAIT, "the basket to fill")
                .thenScreenshot(PAGE_WAIT, "shop-terminal");
    }

    /* Shop Manager's Listings, Sales and Terminals over the shop of three kiosks. */
    @ClientTest(timeoutTicks = 3600)
    public static void shopManager_showsItsTabs(final ClientTestContext ctx) {
        shop(ctx);
        ctx.thenServer(SETTLE, level -> {
            // The approved Sales tab is on the world's 41st day, the day before in it too.
            if (level.getDayTime() < ShopTrade.DAY_TICKS) {
                level.setDayTime(level.getDayTime() + 41 * ShopTrade.DAY_TICKS);
            }
            final ShopBook book = book(ctx, level);
            final long day = level.getDayTime() / ShopTrade.DAY_TICKS;
            // The log keeps what happened in order, the oldest first; the tab shows the newest on top.
            book.log(new ShopBook.Sale(day - 1, 14033L, "gate", true, "12 Leather", 12, Trc.of(6),
                    "trc1qh7xkm3e3d1"));
            book.log(new ShopBook.Sale(day - 1, 15500L, "lobby", false, "1 Blaze Rod", 1, Trc.of(8),
                    "trc1qk2vxa7p0aa"));
            book.log(new ShopBook.Sale(day, 2916L, "market", true, "32 Oak Log", 32, Trc.of(16), "trc1q0fzp4n7mme"));
            book.log(new ShopBook.Sale(day, 3200L, "market", false, "64 Iron Ingot", 64, Trc.of(256),
                    "trc1q0fzp4n7mme"));
            book.log(new ShopBook.Sale(day, 3667L, "lobby", false, "2 Diamond, 1 Ender Pearl", 3, Trc.of(26),
                    "trc1qqsjr8w2x7l3k9t2w"));
            // What each listing sold before, as the approved tab counts it.
            sold(level, book, Items.DIAMOND, 1_204);
            sold(level, book, Items.IRON_INGOT, 9_880);
            sold(level, book, Items.ENDER_PEARL, 410);
            sold(level, book, Items.BLAZE_ROD, 96);
            sold(level, book, Items.REDSTONE, 22_016);
            sold(level, book, Items.EMERALD, 77);
            ShopsState.of(level.getServer()).noteChanges();
        })
                .thenBuild(0, world -> {
                    final PersonalComputerBlockEntity pc = world.placeRunningPersonalComputer(COMPUTER,
                            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "frames_10"));
                    pc.console().install(MANAGER);
                    world.placeMonitor(MONITOR, Direction.EAST);
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenWaitUntil(() -> !ctx.screen(DesktopScreen.class).launcherLabels().isEmpty(), SCREEN_WAIT,
                        "the desktop to list its programs")
                .then(SETTLE, () -> DesktopScreen.requestOpen(MANAGER))
                .thenWaitUntil(() -> window(ctx) != null, SCREEN_WAIT, "Shop Manager to open")
                .then(OPENING, () -> window(ctx).setMaximized(true))
                .thenWaitUntil(() -> manager(ctx) != null && manager(ctx).shop() != null
                        && manager(ctx).shop().terminals().size() == 3, BOOT_WAIT, "the shop and its three terminals")
                .thenScreenshot(PAGE_WAIT, "shop-manager-listings")
                .then(SETTLE, () -> manager(ctx).showTab(2))
                .thenScreenshot(PAGE_WAIT, "shop-manager-sales")
                .then(SETTLE, () -> manager(ctx).showTab(3))
                .thenScreenshot(PAGE_WAIT, "shop-manager-terminals");
    }

    /*
     * The shop's network: its storage seeded with what the kiosks sell, three kiosks named lobby, market and gate on
     * its cable, Overworld Supply's listings, and a Coldkey with TRC on the lobby's stick.
     */
    private static void shop(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
                    world.placeRunningMainframe(MAINFRAME);
                    world.setBlock(MAINFRAME.east(), ComputingModule.HBW_CABLE);
                    final ServerRackBlockEntity rack = world.placeSeededRack(RACK);
                    world.setBlock(ROUTER, ComputingModule.PERSONAL_ROUTER.get());
                    // The cable runs to the computer Shop Manager opens on, at its east end.
                    for (int x = 4; x < COMPUTER.getX(); x++) {
                        world.setBlock(new BlockPos(x, 2, 2), ComputingModule.ETHERNET_CABLE);
                    }
                    // What the approved window lists, within the 8,192 items a seeded rack's server keeps.
                    seed(rack, Items.DIAMOND, 214);
                    seed(rack, Items.IRON_INGOT, 4_608);
                    seed(rack, Items.ENDER_PEARL, 96);
                    seed(rack, Items.BLAZE_ROD, 40);
                    seed(rack, Items.REDSTONE, 2_980);
                    seed(rack, Items.EMERALD, 12);
                })
                .thenServer(SETTLE, level -> {
                    for (final BlockPos kiosk : KIOSKS) {
                        final BlockState lower = ComputingModule.CRYPTO_SHOP_TERMINAL.get().defaultBlockState()
                                .setValue(CryptoShopTerminalBlock.FACING, Direction.SOUTH)
                                .setValue(CryptoShopTerminalBlock.HALF, DoubleBlockHalf.LOWER);
                        level.setBlock(ctx.abs(kiosk), lower, 3);
                        level.setBlock(ctx.abs(kiosk).above(), lower.setValue(CryptoShopTerminalBlock.HALF,
                                DoubleBlockHalf.UPPER), 3);
                    }
                })
                .thenWaitUntilServer(level -> terminal(ctx, level, 0) != null && terminal(ctx, level, 0).network()
                        != null && terminal(ctx, level, 2).network() != null, SCREEN_WAIT,
                        "the kiosks to find their network", level -> "no network")
                .thenServer(SETTLE, level -> {
                    for (int i = 0; i < KIOSKS.length; i++) {
                        terminal(ctx, level, i).rename(NAMES[i]);
                    }
                    // A name is the world's one network's: an earlier test's network gives it up.
                    NetworkNames.holder(level.getServer(), NETWORK).ifPresent(old -> NetworkNames.forget(
                            level.getServer(), old));
                    NetworkNames.name(level.getServer(), terminal(ctx, level, 0).network(), NETWORK);
                    final ShopBook book = book(ctx, level);
                    book.setName("Overworld Supply");
                    final TeracoinState chain = TeracoinState.of(level.getServer());
                    book.setPayout(chain.chain().createWallet(new SplittableRandom(3)).address(),
                            "shop" + WalletFiles.EXTENSION);
                    offer(level, book, Items.DIAMOND, 10, Set.of());
                    offer(level, book, Items.IRON_INGOT, 4, Set.of());
                    offer(level, book, Items.ENDER_PEARL, 6, Set.of());
                    offer(level, book, Items.BLAZE_ROD, 8, Set.of("lobby", "market"));
                    offer(level, book, Items.REDSTONE, 1, Set.of());
                    offer(level, book, Items.EMERALD, 5, Set.of("lobby"));
                    final CryptoShopTerminalBlockEntity lobby = terminal(ctx, level, 0);
                    lobby.stick().setStackInSlot(0, new ItemStack(ComputingModule.VAULTIS_COLDKEY.get()));
                    final String payer = ShopTrade.payer(level, lobby, null).orElseThrow().address();
                    chain.chain().creditAlone(new FoundBlock(chain.chain().height(), level.getGameTime(), 0L,
                            Trc.parse("41.20"), 1L, "test", "test", payer, "", false));
                    chain.setDirty();
                    ShopsState.of(level.getServer()).noteChanges();
                });
    }

    private static void seed(final ServerRackBlockEntity rack, final Item item, final int count) {
        rack.getServerStorage(0).insert(item, count);
    }

    private static void offer(final ServerLevel level, final ShopBook book, final Item item, final long trc,
                              final Set<String> terminals) {
        book.offer(false, SoukItems.encode(StorageKey.of(item), level.registryAccess()), Trc.of(trc), terminals);
    }

    private static void sold(final ServerLevel level, final ShopBook book, final Item item, final int count) {
        book.count(false, SoukItems.encode(StorageKey.of(item), level.registryAccess()), count);
    }

    private static ShopBook book(final ClientTestContext ctx, final ServerLevel level) {
        return ShopsState.of(level.getServer()).book(terminal(ctx, level, 0).network().asString());
    }

    @Nullable
    private static CryptoShopTerminalBlockEntity terminal(final ClientTestContext ctx, final ServerLevel level,
                                                          final int index) {
        return level.getBlockEntity(ctx.abs(KIOSKS[index])) instanceof CryptoShopTerminalBlockEntity terminal
                ? terminal : null;
    }

    @Nullable
    private static ShopManagerApp manager(final ClientTestContext ctx) {
        final DesktopWindow window = window(ctx);
        return window != null && window.app() instanceof ShopManagerApp app ? app : null;
    }

    @Nullable
    private static DesktopWindow window(final ClientTestContext ctx) {
        final DesktopScreen desktop = ctx.openScreen(DesktopScreen.class);
        return desktop == null ? null : desktop.windowFor(MANAGER);
    }
}
