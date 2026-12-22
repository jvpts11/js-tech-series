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
import dev.jstech.computers.client.os.CryptoWalletApp;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.DesktopWindow;
import dev.jstech.computers.client.os.IDesktopApp;
import dev.jstech.computers.item.ColdkeyItem;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.teracoin.ColdkeyData;
import dev.jstech.computers.teracoin.Coldkeys;
import dev.jstech.computers.teracoin.FoundBlock;
import dev.jstech.computers.teracoin.TeracoinState;
import dev.jstech.computers.teracoin.Trc;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import java.util.SplittableRandom;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * The Vaultis Coldkey as a player meets it (computers/docs/design/teracoin.md, "The cold wallet"): plugged into a
 * computer, the Crypto Wallet shows it and asks it to sign a send, drawing the device with what its screen says; and
 * held in the hand, its screen shows its address and the balance it last saw.
 */
public final class ColdkeyClientTests {

    private static final int SETTLE = 4;
    private static final int SCREEN_WAIT = 160;
    private static final int BOOT_WAIT = 1_200;
    private static final int TAB_WAIT = 20;
    private static final int OPENING = 40;
    private static final BlockPos COMPUTER = new BlockPos(5, 2, 2);
    private static final BlockPos MONITOR = COMPUTER.east();
    private static final BlockPos PLAYER_AT_MONITOR = new BlockPos(8, 2, 2);
    private static final String WALLET = "jsc:crypto_wallet";
    private static final String PORT_ONE = Coldkeys.pathOf(1);

    private ColdkeyClientTests() {
    }

    /* The wallet sending from a Coldkey: the device asks to sign, then says it signed. */
    @ClientTest(timeoutTicks = 2400)
    public static void cryptoWallet_sendingFromAColdkey_asksItToSign(final ClientTestContext ctx) {
        final AtomicReference<String> to = new AtomicReference<>("");
        ctx.thenBuild(0, world -> {
                    final PersonalComputerBlockEntity pc = world.placeRunningPersonalComputer(COMPUTER,
                            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "frames_10"));
                    pc.console().install(WALLET);
                    pc.front().insert(CaseFront.BAYS, new ItemStack(ComputingModule.VAULTIS_COLDKEY.get()));
                    world.placeMonitor(MONITOR, Direction.EAST);
                })
                .thenServer(0, level -> to.set(TeracoinState.of(level.getServer()).chain()
                        .createWallet(new SplittableRandom(5)).address()))
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenWaitUntil(() -> !ctx.screen(DesktopScreen.class).launcherLabels().isEmpty(), SCREEN_WAIT,
                        "the desktop to list its programs")
                .then(SETTLE, () -> DesktopScreen.requestOpen(WALLET))
                .thenWaitUntil(() -> window(ctx) != null, SCREEN_WAIT, "the wallet to open")
                .then(OPENING, () -> window(ctx).setMaximized(true))
                .thenWaitUntil(() -> wallet(ctx) != null && wallet(ctx).hasState(), SCREEN_WAIT, "the wallet's state")
                .then(SETTLE, () -> wallet(ctx).openWallet(PORT_ONE))
                .thenWaitUntil(() -> wallet(ctx).address().startsWith("trc1q"), SCREEN_WAIT,
                        "the Coldkey's wallet to show its address")
                .thenServer(SETTLE, level -> credit(level, pc(ctx, level).front().held(CaseFront.BAYS)))
                .then(TAB_WAIT, () -> {
                    wallet(ctx).showTab(1);
                    wallet(ctx).fillSend(to.get(), "Diamonds", "540");
                    wallet(ctx).pressSend();
                })
                .thenWaitUntil(() -> wallet(ctx).coldkeyAsking(), SCREEN_WAIT, "the Coldkey to be asked to sign")
                .then(SETTLE, () -> ctx.mc().getToasts().clear())
                .thenScreenshot(TAB_WAIT, "wallet-coldkey-sign")
                .then(SETTLE, () -> wallet(ctx).signOnColdkey())
                .thenScreenshot(SETTLE, "wallet-coldkey-signed")
                .thenWaitUntil(() -> wallet(ctx).balance() == Trc.of(25_000) - Trc.of(540), SCREEN_WAIT,
                        "the send to leave the Coldkey");
    }

    /* Held in the hand, the Coldkey's screen shows its address and the balance it last saw. */
    @ClientTest(timeoutTicks = 1200)
    public static void coldkey_inTheHand_showsItsAddress(final ClientTestContext ctx) {
        ctx.thenServer(0, level -> {
                    final ItemStack key = new ItemStack(ComputingModule.VAULTIS_COLDKEY.get());
                    final String address = TeracoinState.of(level.getServer()).chain()
                            .createWallet(new SplittableRandom(9)).address();
                    key.set(ComputingComponents.COLDKEY.get(), new ColdkeyData(address, "", Trc.of(25_000)));
                    level.players().getFirst().setItemInHand(InteractionHand.MAIN_HAND, key);
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenScreenshot(OPENING, "coldkey-in-the-hand");
    }

    /* Credits the Coldkey 25,000 TRC, as blocks mined alone pay it. */
    private static void credit(final ServerLevel level, final ItemStack key) {
        final TeracoinState state = TeracoinState.of(level.getServer());
        final String address = ColdkeyItem.data(key).orElseThrow().address();
        state.chain().creditAlone(new FoundBlock(state.chain().height(), level.getGameTime(), 0L, Trc.of(25_000), 1L,
                "test", "test", address, "", false));
        state.setDirty();
    }

    private static PersonalComputerBlockEntity pc(final ClientTestContext ctx, final ServerLevel level) {
        return (PersonalComputerBlockEntity) level.getBlockEntity(ctx.abs(COMPUTER));
    }

    @Nullable
    private static CryptoWalletApp wallet(final ClientTestContext ctx) {
        final DesktopWindow window = window(ctx);
        final IDesktopApp app = window == null ? null : window.app();
        return app instanceof CryptoWalletApp wallet ? wallet : null;
    }

    @Nullable
    private static DesktopWindow window(final ClientTestContext ctx) {
        final DesktopScreen desktop = ctx.openScreen(DesktopScreen.class);
        return desktop == null ? null : desktop.windowFor(WALLET);
    }
}
