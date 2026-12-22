/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.blockentity.ServerServices;
import dev.jstech.computers.machine.FileService;
import dev.jstech.computers.operation.payload.teracoin.WalletPayloads;
import dev.jstech.computers.operation.payload.teracoin.WalletStatePayload;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.CliCommands;
import dev.jstech.computers.teracoin.Coin;
import dev.jstech.computers.teracoin.EtheraDag;
import dev.jstech.computers.teracoin.EtheraSettings;
import dev.jstech.computers.teracoin.FoundBlock;
import dev.jstech.computers.teracoin.MinerSettings;
import dev.jstech.computers.teracoin.Staking;
import dev.jstech.computers.teracoin.StakingPool;
import dev.jstech.computers.teracoin.StakingPools;
import dev.jstech.computers.teracoin.TeracoinChain;
import dev.jstech.computers.teracoin.TeracoinState;
import dev.jstech.computers.teracoin.Trc;
import dev.jstech.computers.teracoin.Validator;
import dev.jstech.computers.teracoin.ValidatorKeys;
import dev.jstech.computers.teracoin.WalletFiles;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.Optional;
import java.util.SplittableRandom;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static dev.jstech.tests.testkit.computers.TestShell.text;

/**
 * Ethera in a world (computers/docs/design/teracoin.md, "Ethera"): a computer's graphics card mines it while its memory
 * holds the DAG and stops when the DAG outgrows it; mining stops for good at the Merge; a wallet first shown on Ethera
 * gets its eta1q address in its file; Lightkeep signs for the validator keys its computer holds, and the same key on a
 * second computer is slashed; a Staking Pool's server signs for the pool's validators. Each test has its batch to
 * itself, as they all move the server's one Ethera chain.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class EtheraGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 4;
    private static final BlockPos AT = new BlockPos(2, 2, 2);
    private static final BlockPos OTHER = new BlockPos(5, 2, 2);
    private static final SplittableRandom RANDOM = new SplittableRandom(11);

    private EtheraGameTests() {
    }

    /*
     * The miner on Ethera mines with the computer's card, stops when the DAG outgrows it, and for good at the Merge.
     * Its block is a matter of luck: at the difficulty's floor this card finds one about every hundred seconds. The
     * time given is some twenty times that, so only a card that does not mine runs out of it; alone in its batch, the
     * wait is short.
     */
    @GameTest(template = ARENA, timeoutTicks = 40_000, batch = "jsc_ethera_mine")
    public static void miner_minesEtheraUntilTheDagOutgrowsItsCardAndStopsAtTheMerge(final GameTestHelper helper) {
        final PersonalComputerBlockEntity computer = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(AT);
        final TeracoinState state = TeracoinState.of(helper.getLevel().getServer());
        final TeracoinChain.Saved chainBefore = state.ethera().saved();
        final Staking.Saved stakingBefore = state.staking().saved();
        final String address = state.ethera().createWallet(RANDOM).address();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    unmerge(state, stakingBefore);
                    chainAt(helper, state, 0);
                    computer.console().install(Programs.MINER.toString());
                    final MinerSettings miner = computer.console().miner();
                    miner.setCoin(Coin.ETA);
                    miner.setPaying(address);
                    miner.setBackground(true);
                })
                .thenWaitUntil(() -> helper.assertTrue(state.ethera().balance(address) > 0L,
                        "the card mines Ethera and a block pays its address; status "
                                + computer.console().miner().status()))
                .thenExecute(() -> {
                    final String said = said(computer, helper, "miner status");
                    helper.assertTrue(said.contains("MH/s"), "its status counts in megahashes; got " + said);
                    // The HD 7970 has 3 GB: the DAG outgrows it at epoch 158.
                    chainAt(helper, state, EtheraDag.outgrowsAt(3_072) * EtheraDag.EPOCH_BLOCKS);
                })
                .thenWaitUntil(() -> helper.assertTrue(
                        computer.console().miner().status() == MinerSettings.Status.DAG_TOO_BIG,
                        "the DAG outgrew the card's memory and it stops; status "
                                + computer.console().miner().status()))
                .thenExecute(() -> chainAt(helper, state, EtheraSettings.mergeHeight()))
                .thenWaitUntil(() -> helper.assertTrue(state.staking().merged()
                        && computer.console().miner().status() == MinerSettings.Status.MERGED,
                        "at the Merge's height Ethera merges, and the miner has nothing left to mine; status "
                                + computer.console().miner().status()))
                .thenExecute(() -> {
                    final String said = said(computer, helper, "miner --coin eta");
                    helper.assertTrue(said.contains("merged to proof of stake") && said.contains("miner --coin trc"),
                            "asked for Ethera after the Merge, the miner says so and points at Teracoin; got " + said);
                    state.ethera().restore(chainBefore);
                    state.staking().restore(stakingBefore);
                    state.setDirty();
                })
                .thenSucceed();
    }

    /* A wallet first shown on Ethera gets an eta1q address, written into its file beside its Teracoin one. */
    @GameTest(template = ARENA, timeoutTicks = 200, batch = "jsc_ethera_wallet")
    public static void wallet_shownOnEthera_getsItsEtheraAddressInItsFile(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(AT);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final TeracoinState state = TeracoinState.of(helper.getLevel().getServer());
                    final FileService files = pc.services().files();
                    final String path = WalletFiles.write(files, WalletFiles.folder(pc), "main",
                            state.chain().createWallet(RANDOM), (char) 0);
                    helper.assertTrue(path != null, "the wallet's file is written");
                    final WalletStatePayload shown = WalletPayloads.state(helper.getLevel(), pc.hostAddress(), pc,
                            files, path, 0, Coin.ETA);
                    helper.assertTrue(shown.current().address().startsWith("eta1q") && shown.coin() == 1,
                            "on Ethera it shows an eta1q address; got " + shown.current().address());
                    final Optional<WalletFiles.Wallet> read = WalletFiles.read(files, path);
                    helper.assertTrue(read.isPresent() && read.get().etaAddress().equals(shown.current().address())
                                    && TeracoinState.of(helper.getLevel().getServer()).ethera().owns(
                                    read.get().etaAddress(), read.get().etaKey()),
                            "and the file now keeps it with the key that spends from it");
                    final WalletStatePayload again = WalletPayloads.state(helper.getLevel(), pc.hostAddress(), pc,
                            files, path, 0, Coin.ETA);
                    helper.assertValueEqual(again.current().address(), shown.current().address(),
                            "shown on Ethera again, the same address");
                })
                .thenSucceed();
    }

    /* Lightkeep signs for the key file its computer holds; the same key on a second computer is slashed. */
    @GameTest(template = ARENA, timeoutTicks = 600, batch = "jsc_ethera_stake")
    public static void lightkeep_signsForItsKey_andASecondMachineWithItIsSlashed(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final PersonalComputerBlockEntity first = world.placeRunningPersonalComputer(AT);
        final PersonalComputerBlockEntity second = world.placeRunningPersonalComputer(OTHER);
        final TeracoinState state = TeracoinState.of(helper.getLevel().getServer());
        final TeracoinChain.Keys keys = state.ethera().createWallet(RANDOM);
        final Validator[] made = new Validator[1];
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    credit(helper, state, keys.address(), Trc.of(40));
                    made[0] = state.staking().deposit(state.ethera(), keys.address(), keys.key(), 1,
                            helper.getLevel().getGameTime(), 0L, RANDOM);
                    helper.assertTrue(made[0] != null, "40 ETA stake a validator");
                    activate(helper, state);
                    helper.assertValueEqual(made[0].status(), Validator.Status.ACTIVE, "the validator is active");
                    for (final PersonalComputerBlockEntity pc : new PersonalComputerBlockEntity[]{first, second}) {
                        pc.console().install(Programs.LIGHTKEEP.toString());
                        helper.assertTrue(ValidatorKeys.write(pc.services().files(), WalletFiles.folder(pc), 1,
                                made[0].index(), made[0].secret()) != null, "the key file is written");
                    }
                    final String said = said(first, helper, "lightkeep validator start");
                    helper.assertTrue(said.contains("1 validator"), "it starts for the one key; got " + said);
                })
                .thenWaitUntil(() -> helper.assertTrue(made[0].seen() >= 0L && !made[0].signer().isEmpty(),
                        "the first computer's Lightkeep signs for the key"))
                .thenExecute(() -> {
                    final String said = said(first, helper, "lightkeep validator status");
                    helper.assertTrue(said.contains("validator_1.key") && said.contains("active")
                            && said.contains("slashing"), "its status lists the key, active, and warns; got " + said);
                    helper.assertValueEqual(made[0].status(), Validator.Status.ACTIVE, "one machine signing is fine");
                    said(second, helper, "lightkeep validator start");
                })
                .thenWaitUntil(() -> helper.assertTrue(made[0].status() == Validator.Status.SLASHED,
                        "the same key signing from a second machine is slashed; status " + made[0].status()))
                .thenExecute(() -> {
                    helper.assertValueEqual(made[0].balance(), Staking.STAKE - Staking.SLASH_PENALTY,
                            "one ETA burnt");
                    helper.assertTrue(made[0].leavesAt() > helper.getLevel().getGameTime(),
                            "and it leaves the chain later, with what is left");
                    said(first, helper, "lightkeep validator stop");
                    said(second, helper, "lightkeep validator stop");
                })
                .thenSucceed();
    }

    /* A Staking Pool's server signs for every validator its pooled stakes made. */
    @GameTest(template = ARENA, timeoutTicks = 1_600, batch = "jsc_ethera_pool")
    public static void stakingPool_server_signsForThePoolsValidators(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork().rack();
        final IOsHost server = rack.unitHost(0);
        final TeracoinState state = TeracoinState.of(helper.getLevel().getServer());
        final TeracoinChain.Keys keys = state.ethera().createWallet(RANDOM);
        final StakingPool[] pool = new StakingPool[1];
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> helper.assertTrue(server.installOs(
                        ResourceLocation.fromNamespaceAndPath("jsc", "debian")), "Debian installs on the server"))
                .thenWaitUntil(() -> helper.assertTrue(server.isRunning() && !server.booting() && !server.needsPost(),
                        "the server comes up"))
                .thenExecute(() -> rack.consoleOf(0).install(Programs.STAKING_POOL.toString()))
                .thenWaitUntil(() -> helper.assertTrue(!StakingPools.on(helper.getLevel(), rack.networkUuid())
                        .isEmpty(), "the network finds the Staking Pool on its server"))
                .thenExecute(() -> {
                    final ServerServices.Host host = StakingPools.on(helper.getLevel(), rack.networkUuid()).getFirst();
                    pool[0] = StakingPools.state(helper.getLevel(), host);
                    credit(helper, state, keys.address(), Trc.of(40));
                    helper.assertTrue(state.staking().join(state.ethera(), pool[0].id(), keys.address(), keys.key(),
                            Trc.of(40), helper.getLevel().getGameTime(), 0L, RANDOM), "40 ETA join the pool");
                    helper.assertValueEqual(pool[0].validators().size(), 1, "32 of them make one validator");
                    helper.assertValueEqual(pool[0].pooled(), Trc.of(8), "and 8 wait for more");
                })
                .thenWaitUntil(() -> {
                    final Validator one = state.staking().validator(pool[0].validators().getFirst());
                    helper.assertTrue(one != null && one.seen() >= 0L && one.signer().equals(pool[0].server()),
                            "the pool's server signs for its validator");
                })
                .thenExecute(() -> helper.assertTrue(state.staking().leave(state.ethera(), pool[0].id(),
                        keys.address(), helper.getLevel().getGameTime(), 0L), "the staker asks for the stake back"))
                .thenSucceed();
    }

    /* Ethera at block {@code height}, its difficulty down to its floor, the lowest it goes. */
    private static void chainAt(final GameTestHelper helper, final TeracoinState state, final int height) {
        final TeracoinChain.Saved saved = state.ethera().saved();
        state.ethera().restore(new TeracoinChain.Saved(height, 1L, helper.getLevel().getGameTime(),
                saved.halvingFrom(), saved.issued(), saved.burned(), saved.nextId(), saved.balances(), saved.keys(),
                saved.ledger(), saved.blocks(), height));
        state.setDirty();
    }

    /* Staking as it was, the Merge not yet come. */
    private static void unmerge(final TeracoinState state, final Staking.Saved saved) {
        state.staking().restore(new Staking.Saved(saved.validators(), saved.pools(), saved.epochDone(),
                saved.slotDone(), -1L, 0L, 0));
    }

    /* Judges the epoch now ends early, so the validators waiting are let in at once. */
    private static void activate(final GameTestHelper helper, final TeracoinState state) {
        final long now = helper.getLevel().getGameTime();
        state.staking().advance(state.ethera(), now, 0L);
        // One epoch past the last judged, which an earlier test may have ended early already.
        final long next = Math.max(Staking.epochOf(now), state.staking().saved().epochDone()) + 1L;
        state.staking().advance(state.ethera(), next * Staking.EPOCH_TICKS, 0L);
        state.setDirty();
    }

    /* Credits {@code units} to {@code address}, as a block mined alone pays it. */
    private static void credit(final GameTestHelper helper, final TeracoinState state, final String address,
                               final long units) {
        state.ethera().creditAlone(new FoundBlock(state.ethera().height(), helper.getLevel().getGameTime(), 0L, units,
                1L, "test", "test", address, "", false));
        state.setDirty();
    }

    private static String said(final PersonalComputerBlockEntity computer, final GameTestHelper helper,
                               final String line) {
        final ServerCliComputer cli = new ServerCliComputer(computer, helper.getLevel());
        return text(CliCommands.shellFor(cli, 120).run(line, cli));
    }
}
