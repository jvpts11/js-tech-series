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
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.client.os.CryptoWalletApp;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.DesktopWindow;
import dev.jstech.computers.client.os.IDesktopApp;
import dev.jstech.computers.client.os.ShellApp;
import dev.jstech.computers.client.os.StakingPanelApp;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.teracoin.EtheraSettings;
import dev.jstech.computers.teracoin.FoundBlock;
import dev.jstech.computers.teracoin.Staking;
import dev.jstech.computers.teracoin.StakingPool;
import dev.jstech.computers.teracoin.StakingPools;
import dev.jstech.computers.teracoin.TeracoinChain;
import dev.jstech.computers.teracoin.TeracoinState;
import dev.jstech.computers.teracoin.Trc;
import dev.jstech.computers.teracoin.Validator;
import dev.jstech.computers.teracoin.ValidatorKeys;
import dev.jstech.computers.teracoin.WalletFiles;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import java.util.List;
import java.util.SplittableRandom;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * Ethera's windows as a player sees them (computers/docs/design/teracoin.md, "Ethera"): the Crypto Wallet switched to
 * ETA, its Overview with what it stakes and its Staking tab with an active validator, a slashed one and one waiting;
 * the Staking Panel's tabs over a pool on a rack's server; the miner mining Ethera at Frames 7's prompt and what it
 * says after the Merge; and Lightkeep's status at a Linux terminal.
 */
public final class EtheraClientTests {

    private static final int SETTLE = 4;
    private static final int SCREEN_WAIT = 160;
    private static final int BOOT_WAIT = 1_200;
    private static final int TAB_WAIT = 20;
    private static final int OPENING = 40;
    private static final BlockPos COMPUTER = new BlockPos(5, 2, 2);
    private static final BlockPos MONITOR = COMPUTER.east();
    private static final BlockPos PLAYER_AT_MONITOR = new BlockPos(8, 2, 2);
    private static final BlockPos MAINFRAME = new BlockPos(1, 2, 2);
    private static final BlockPos RACK = new BlockPos(2, 2, 1);
    private static final BlockPos ROUTER = new BlockPos(3, 2, 2);
    private static final int SERVER = 0;
    private static final String WALLET = "jsc:crypto_wallet";
    private static final String PANEL = "jsc:staking_panel";
    private static final String PROMPT = "jsc:command_prompt";
    private static final String TERMINAL = PROMPT;
    private static final String[] PANEL_TABS = {"pool", "stakers", "validators"};
    private static final int OVERVIEW = 0;
    private static final int STAKING = 4;

    private EtheraClientTests() {
    }

    /* The wallet switched to ETA: its Overview with what it stakes, its Staking tab and its pools' dialog. */
    @ClientTest(timeoutTicks = 3600)
    public static void cryptoWallet_onEthera_showsItsStakingAndValidators(final ClientTestContext ctx) {
        final AtomicReference<String> eta = new AtomicReference<>("");
        opened(ctx, "frames_10", "", WALLET, WALLET)
                .then(SETTLE, () -> wallet(ctx).makeWallet("main"))
                .thenWaitUntil(() -> app(ctx, WALLET) instanceof CryptoWalletApp wallet && wallet.hasState()
                        && !wallet.address().isEmpty(), SCREEN_WAIT, "the wallet to be made")
                .then(SETTLE, () -> wallet(ctx).showCoin(1))
                .thenWaitUntil(() -> wallet(ctx).shownCoin() == 1 && wallet(ctx).address().startsWith("eta1q"),
                        SCREEN_WAIT, "the wallet to show its Ethera address")
                .then(SETTLE, () -> eta.set(wallet(ctx).address()))
                .thenServer(SETTLE, level -> credit(level, eta.get(), Trc.of(100)))
                .then(TAB_WAIT, () -> wallet(ctx).newValidator())
                .thenWaitUntil(() -> wallet(ctx).validators().size() == 1, SCREEN_WAIT, "the first validator")
                .then(TAB_WAIT, () -> wallet(ctx).newValidator())
                .thenWaitUntil(() -> wallet(ctx).validators().size() == 2, SCREEN_WAIT, "the second validator")
                .thenServer(SETTLE, level -> {
                    final TeracoinState state = TeracoinState.of(level.getServer());
                    activate(level, state);
                    final List<Validator> own = state.staking().of(eta.get());
                    final long now = level.getGameTime();
                    state.staking().sign(state.ethera(), own.get(0).index(), own.get(0).secret(), "m1", "srv-vault",
                            "10.24.0.21", now);
                    // The second's key copied to another machine: two signers in one epoch, slashed.
                    state.staking().sign(state.ethera(), own.get(1).index(), own.get(1).secret(), "m1", "srv-vault",
                            "10.24.0.21", now);
                    state.staking().sign(state.ethera(), own.get(1).index(), own.get(1).secret(), "m2", "node-07",
                            "10.24.0.35", now);
                    state.setDirty();
                })
                .then(TAB_WAIT, () -> wallet(ctx).newValidator())
                .thenWaitUntil(() -> wallet(ctx).validators().size() == 3, SCREEN_WAIT, "the third, waiting")
                .then(TAB_WAIT, () -> {
                    wallet(ctx).showTab(OVERVIEW);
                    ctx.mc().getToasts().clear();
                })
                .thenScreenshot(TAB_WAIT, "wallet-ethera-overview")
                .then(SETTLE, () -> {
                    wallet(ctx).showTab(STAKING);
                    ctx.mc().getToasts().clear();
                })
                .thenScreenshot(TAB_WAIT, "wallet-ethera-staking")
                .then(SETTLE, () -> wallet(ctx).openStakingPools())
                .thenScreenshot(TAB_WAIT, "wallet-ethera-pools");
    }

    /* The Staking Panel's tabs over a pool on the network's rack server, with two stakers and their validator. */
    @ClientTest(timeoutTicks = 4800)
    public static void stakingPanel_showsEachTab(final ClientTestContext ctx) {
        pooled(ctx);
        ctx.thenServer(SETTLE, level -> {
            final TeracoinState state = TeracoinState.of(level.getServer());
            final StakingPool pool = StakingPools.of(level, rack(ctx, level).networkUuid()).getFirst();
            pool.rename("ores-stake");
            for (final long eta : new long[]{24, 16}) {
                final TeracoinChain.Keys keys = state.ethera().createWallet(new SplittableRandom(eta));
                credit(level, keys.address(), Trc.of(eta));
                state.staking().join(state.ethera(), pool.id(), keys.address(), keys.key(), Trc.of(eta),
                        level.getGameTime(), 0L, new SplittableRandom());
            }
            activate(level, state);
        });
        opened(ctx, "frames_10", "", PANEL, PANEL)
                .thenWaitUntil(() -> app(ctx, PANEL) instanceof StakingPanelApp panel && panel.pool().any()
                        && !panel.pool().stakers().isEmpty(), BOOT_WAIT,
                        "the Staking Panel to find the pool and its stakers");
        for (int tab = 0; tab < PANEL_TABS.length; tab++) {
            final int shown = tab;
            ctx.then(SETTLE, () -> {
                ((StakingPanelApp) app(ctx, PANEL)).showTab(shown);
                ctx.mc().getToasts().clear();
            }).thenScreenshot(TAB_WAIT, "staking-panel-" + PANEL_TABS[tab]);
        }
    }

    /* The miner on Ethera at Frames 7's prompt, its cards and the DAG, then what it says once Ethera has merged. */
    @ClientTest(timeoutTicks = 2400)
    public static void miner_onEthera_minesUntilTheMerge(final ClientTestContext ctx) {
        final AtomicReference<String> address = new AtomicReference<>("");
        final AtomicReference<Staking.Saved> before = new AtomicReference<>();
        final AtomicReference<TeracoinChain.Saved> chainBefore = new AtomicReference<>();
        ctx.thenBuild(0, world -> {
                    final PersonalComputerBlockEntity pc = world.placeRunningPersonalComputer(COMPUTER,
                            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "frames_7"));
                    pc.console().install(Programs.MINER.toString());
                    world.placeMonitor(MONITOR, Direction.EAST);
                })
                .thenServer(0, level -> {
                    final TeracoinState state = TeracoinState.of(level.getServer());
                    address.set(state.ethera().createWallet(new SplittableRandom()).address());
                    before.set(state.staking().saved());
                    chainBefore.set(state.ethera().saved());
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenWaitUntil(() -> !ctx.screen(DesktopScreen.class).launcherLabels().isEmpty(), SCREEN_WAIT,
                        "the desktop to list its programs")
                .then(SETTLE, () -> DesktopScreen.requestOpen(PROMPT))
                .thenWaitUntil(() -> app(ctx, PROMPT) instanceof ShellApp, SCREEN_WAIT, "the Command Prompt to open")
                .then(OPENING, () -> ((ShellApp) app(ctx, PROMPT)).typeLines(List.of("miner --coin eta --address "
                        + address.get())))
                .thenWaitUntil(() -> app(ctx, PROMPT) instanceof ShellApp shell
                        && shell.scrollbackText().contains("ASICs cannot mine Ethera"), BOOT_WAIT,
                        "the miner to say what its cards hash on Ethera")
                .then(SETTLE, () -> ctx.mc().getToasts().clear())
                .thenScreenshot(TAB_WAIT, "miner-ethera-frames-7")
                .thenServer(SETTLE, level -> {
                    final TeracoinState state = TeracoinState.of(level.getServer());
                    final TeracoinChain.Saved saved = state.ethera().saved();
                    state.ethera().restore(new TeracoinChain.Saved(EtheraSettings.mergeHeight(), saved.difficulty(),
                            level.getGameTime(), saved.halvingFrom(), saved.issued(), saved.burned(), saved.nextId(),
                            saved.balances(), saved.keys(), saved.ledger(), saved.blocks(),
                            EtheraSettings.mergeHeight()));
                    state.setDirty();
                })
                .thenWaitUntil(() -> app(ctx, PROMPT) instanceof ShellApp shell
                        && shell.scrollbackText().contains("merged to proof of stake"), BOOT_WAIT,
                        "the miner to say Ethera merged and stop")
                .then(SETTLE, () -> ctx.mc().getToasts().clear())
                .thenScreenshot(TAB_WAIT, "miner-ethera-merged")
                .thenServer(SETTLE, level -> {
                    // Ethera as it was before, so the shard's next tests find it mined still.
                    TeracoinState.of(level.getServer()).ethera().restore(chainBefore.get());
                    TeracoinState.of(level.getServer()).staking().restore(before.get());
                    TeracoinState.of(level.getServer()).setDirty();
                });
    }

    /* Lightkeep's status at an Ubuntu terminal under KDE Plasma, signing for the key beside its wallet. */
    @ClientTest(timeoutTicks = 2400)
    public static void lightkeep_status_listsItsValidatorKeys(final ClientTestContext ctx) {
        opened(ctx, "ubuntu", "jsc:kde_plasma", TERMINAL, Programs.LIGHTKEEP.toString())
                .thenServer(SETTLE, level -> {
                    final TeracoinState state = TeracoinState.of(level.getServer());
                    final PersonalComputerBlockEntity pc = pc(ctx, level);
                    final TeracoinChain.Keys keys = state.ethera().createWallet(new SplittableRandom(3));
                    credit(level, keys.address(), Trc.of(70));
                    for (int number = 1; number <= 2; number++) {
                        final Validator made = state.staking().deposit(state.ethera(), keys.address(), keys.key(),
                                number, level.getGameTime(), 0L, new SplittableRandom(number));
                        ValidatorKeys.write(pc.services().files(), WalletFiles.folder(pc), number, made.index(),
                                made.secret());
                        if (number == 1) {
                            activate(level, state);
                        }
                    }
                })
                .thenWaitUntil(() -> app(ctx, TERMINAL) instanceof ShellApp, SCREEN_WAIT, "the terminal to open")
                .then(SETTLE, () -> ((ShellApp) app(ctx, TERMINAL)).typeLines(List.of("lightkeep validator start")))
                .then(OPENING, () -> ((ShellApp) app(ctx, TERMINAL)).typeLines(List.of("lightkeep validator status")))
                .thenWaitUntil(() -> app(ctx, TERMINAL) instanceof ShellApp shell
                        && shell.scrollbackText().contains("UPTIME"), BOOT_WAIT, "Lightkeep's status")
                .then(SETTLE, () -> ctx.mc().getToasts().clear())
                .thenScreenshot(TAB_WAIT, "lightkeep-status");
    }

    /* The crafting fixture's network and a Staking Pool on its rack's Debian server, up and found on the network. */
    private static void pooled(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
                    world.placeRunningMainframe(MAINFRAME);
                    world.setBlock(MAINFRAME.east(), ComputingModule.HBW_CABLE);
                    world.placeSeededRack(RACK);
                    world.setBlock(ROUTER, ComputingModule.PERSONAL_ROUTER.get());
                    world.setBlock(ROUTER.east(), ComputingModule.ETHERNET_CABLE);
                })
                .thenServer(SETTLE, level -> rack(ctx, level).unitHost(SERVER).installOs(
                        ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "debian")))
                .thenWaitUntilServer(level -> up(rack(ctx, level).unitHost(SERVER)), BOOT_WAIT,
                        "the rack's server to come up", level -> "running=" + rack(ctx, level).unitHost(SERVER)
                                .isRunning())
                .thenServer(SETTLE, level -> rack(ctx, level).consoleOf(SERVER)
                        .install(Programs.STAKING_POOL.toString()))
                .thenWaitUntilServer(level -> !StakingPools.on(level, rack(ctx, level).networkUuid()).isEmpty(),
                        SCREEN_WAIT, "the rack's server to run the Staking Pool on the network",
                        level -> "up=" + rack(ctx, level).serviceUp(SERVER, Programs.STAKING_POOL));
    }

    /*
     * A running computer of {@code system}, with {@code desktop} over it when one is named and {@code installed} on
     * it, {@code program} opened and maximized.
     */
    private static ClientTestContext opened(final ClientTestContext ctx, final String system, final String desktop,
                                            final String program, final String installed) {
        return ctx.thenBuild(0, world -> {
                    final PersonalComputerBlockEntity pc = world.placeRunningPersonalComputer(COMPUTER,
                            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, system));
                    if (!desktop.isEmpty()) {
                        pc.console().install(desktop);
                    }
                    pc.console().install(installed);
                    world.placeMonitor(MONITOR, Direction.EAST);
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenWaitUntil(() -> !ctx.screen(DesktopScreen.class).launcherLabels().isEmpty(), SCREEN_WAIT,
                        "the desktop to list its programs")
                .then(SETTLE, () -> DesktopScreen.requestOpen(program))
                .thenWaitUntil(() -> window(ctx, program) != null, SCREEN_WAIT, program + " to open in a window")
                .then(OPENING, () -> window(ctx, program).setMaximized(true))
                .thenWaitUntil(() -> window(ctx, program).maximized(), SCREEN_WAIT, program + " to be maximized");
    }

    /* Judges the epoch now ends early, so the validators waiting are let in at once. */
    private static void activate(final ServerLevel level, final TeracoinState state) {
        final long now = level.getGameTime();
        state.staking().advance(state.ethera(), now, 0L);
        // One epoch past the last judged, which an earlier test of the shard may have ended early already.
        final long next = Math.max(Staking.epochOf(now), state.staking().saved().epochDone()) + 1L;
        state.staking().advance(state.ethera(), next * Staking.EPOCH_TICKS, 0L);
        state.setDirty();
    }

    /* Credits {@code units} to {@code address}, as a block mined alone pays it. */
    private static void credit(final ServerLevel level, final String address, final long units) {
        final TeracoinState state = TeracoinState.of(level.getServer());
        state.ethera().creditAlone(new FoundBlock(state.ethera().height(), level.getGameTime(), level.getDayTime(),
                units, 1L, "test", "test", address, "", false));
        state.setDirty();
    }

    private static CryptoWalletApp wallet(final ClientTestContext ctx) {
        return (CryptoWalletApp) app(ctx, WALLET);
    }

    private static ServerRackBlockEntity rack(final ClientTestContext ctx, final ServerLevel level) {
        return (ServerRackBlockEntity) level.getBlockEntity(ctx.abs(RACK));
    }

    private static PersonalComputerBlockEntity pc(final ClientTestContext ctx, final ServerLevel level) {
        return (PersonalComputerBlockEntity) level.getBlockEntity(ctx.abs(COMPUTER));
    }

    private static boolean up(final IOsHost server) {
        return server.isRunning() && !server.needsPost() && !server.booting() && !server.atBootMenu()
                && server.crashPage() == null;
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
