/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.ExaModules;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.blockentity.QuantumComputerBlockEntity;
import dev.jstech.computers.config.ComputersServerConfig;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.operation.payload.teracoin.WalletPayloads;
import dev.jstech.computers.operation.payload.teracoin.WalletRequestPayload;
import dev.jstech.computers.operation.payload.teracoin.WalletStatePayload;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.teracoin.LedgerEntry;
import dev.jstech.computers.teracoin.TeracoinChain;
import dev.jstech.computers.teracoin.TeracoinSettings;
import dev.jstech.computers.teracoin.TeracoinState;
import dev.jstech.computers.teracoin.Trc;
import dev.jstech.computers.teracoin.WalletFiles;
import dev.jstech.computers.teracoin.WalletKey;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.AiFixtures;
import dev.jstech.tests.testkit.computers.QuantumSite;
import dev.jstech.tests.testkit.computers.TestShell;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import java.util.SplittableRandom;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * GameTests for the wallets against a quantum computer (computers/docs/design/quantum.md): Quizkit finding the key of
 * a wallet that spent, on a processor of enough logical qubits, and saving it as a wallet's file; what stands in its
 * way; and the wallets an Exa computer makes, which sign with ML-DSA.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class WalletCrackGameTests {

    private static final String ARENA = "empty";
    /* Beside the network's Ethernet cable, clear of the quantum computer. */
    private static final BlockPos DESK = new BlockPos(4, 2, 3);
    private static final SplittableRandom RANDOM = new SplittableRandom();
    /* An Albatross is three minutes on a key; the rest is for the machines to come up. */
    private static final int A_SEARCH = 6_000;

    private WalletCrackGameTests() {
    }

    /** A wallet that spent has its key found and saved on the computer that asked, which spends from it then. */
    @GameTest(template = ARENA, timeoutTicks = A_SEARCH)
    public static void shor_findsTheKeyOfAWalletThatSpent(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        final QuantumComputerBlockEntity computer = QuantumSite.ready(helper, new boolean[] {true},
                ExaModules.QPU_ALBATROSS.get());
        final PersonalComputerBlockEntity desk = desk(helper);
        final TeracoinState state = TeracoinState.of(helper.getLevel().getServer());
        final TeracoinChain.Keys victim = funded(helper);
        helper.startSequence()
                .thenWaitUntil(() -> up(helper, desk, computer))
                .thenExecute(() -> {
                    says(helper, desk, "quizkit backends", "ALBATROSS-01");
                    says(helper, desk, "quizkit jobs", "No job on the network's quantum computers");
                    says(helper, desk, "quizkit shor " + victim.address(), "never spent anything");
                    spend(helper, victim);
                    says(helper, desk, "quizkit shor " + victim.address(), "It is saved as "
                            + victim.address().substring(5, 13) + ".wallet once it is found");
                    says(helper, desk, "quizkit shor " + victim.address(), "is searching for the key of");
                })
                .thenWaitUntil(() -> helper.assertTrue(computer.solving(), "the search is on the processor"))
                .thenExecute(() -> {
                    says(helper, desk, "quizkit jobs", "ecc-256-key trc1q");
                    final OperationRecord live = net.mainframe().activeOperationRecords().stream()
                            .filter(each -> each.type() == OperationRecord.TYPE_CRACK).findFirst().orElseThrow();
                    helper.assertTrue(live.moves().getFirst().qty() == 2_330
                            && live.moves().getFirst().to().equals("ALBATROSS-01"), "a CRACK in flight: " + live);
                    helper.assertTrue(wallets(desk).isEmpty(), "and no key before it is done");
                })
                .thenWaitUntil(() -> helper.assertTrue(wallets(desk).size() == 1, "the key is found and saved"))
                .thenExecute(() -> {
                    final WalletFiles.Wallet found = wallets(desk).getFirst();
                    helper.assertTrue(found.address().equals(victim.address())
                                    && state.chain().owns(found.address(), found.key()),
                            "it opens the wallet: " + found.path());
                })
                .thenWaitUntil(() -> helper.assertTrue(net.mainframe().recentOperations().stream().anyMatch(each ->
                        each.type() == OperationRecord.TYPE_CRACK
                                && each.status() == OperationRecord.STATUS_COMPLETED), "and is in the log"))
                .thenSucceed();
    }

    /** What stands in a search's way: too small a processor, a wallet of ML-DSA, an address of none, the server. */
    @GameTest(template = ARENA, timeoutTicks = 1_200, batch = "jsc_quantum_attacks")
    public static void shor_saysWhatStandsInItsWay(final GameTestHelper helper) {
        TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        final QuantumComputerBlockEntity computer = QuantumSite.ready(helper, new boolean[] {true},
                ExaModules.QPU_BLUE_JAY.get());
        final PersonalComputerBlockEntity desk = desk(helper);
        final TeracoinChain chain = TeracoinState.of(helper.getLevel().getServer()).chain();
        final TeracoinChain.Keys victim = funded(helper);
        final TeracoinChain.Keys safe = chain.createWallet(RANDOM, true);
        helper.startSequence()
                .thenWaitUntil(() -> up(helper, desk, computer))
                .thenExecute(() -> {
                    spend(helper, victim);
                    says(helper, desk, "quizkit shor " + victim.address(), "It takes 2,330 logical qubits");
                    says(helper, desk, "quizkit shor " + safe.address(), "signs with ML-DSA");
                    says(helper, desk, "quizkit shor trc1qnobody", "is no wallet's address");
                    says(helper, desk, "quizkit shor", "quizkit backends | jobs | shor ADDRESS");
                    ComputersServerConfig.FILE.set(TeracoinSettings.QUANTUM_ATTACKS, false);
                    try {
                        says(helper, desk, "quizkit shor " + victim.address(), "keeps every wallet safe");
                    } finally {
                        ComputersServerConfig.FILE.set(TeracoinSettings.QUANTUM_ATTACKS, true);
                    }
                })
                .thenSucceed();
    }

    /** The computer that asked switched off, the search is let go of. */
    @GameTest(template = ARENA, timeoutTicks = 1_200)
    public static void shor_isLetGoOfWithTheComputerThatAsked(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        final QuantumComputerBlockEntity computer = QuantumSite.ready(helper, new boolean[] {true},
                ExaModules.QPU_PEREGRINE.get());
        final PersonalComputerBlockEntity desk = desk(helper);
        final TeracoinChain.Keys victim = funded(helper);
        helper.startSequence()
                .thenWaitUntil(() -> up(helper, desk, computer))
                .thenExecute(() -> {
                    spend(helper, victim);
                    TestShell.shell(helper, desk, "quizkit shor " + victim.address());
                })
                .thenWaitUntil(() -> helper.assertTrue(computer.queued() == 1, "the search is the computer's"))
                .thenExecute(desk::togglePower)
                .thenWaitUntil(() -> helper.assertTrue(computer.queued() == 0
                        && net.mainframe().recentOperations().stream().anyMatch(each ->
                        each.type() == OperationRecord.TYPE_CRACK
                                && each.status() == OperationRecord.STATUS_DISCARDED), "it is let go of"))
                .thenSucceed();
    }

    /** An Exa computer makes wallets that sign with ML-DSA when asked; one of before makes none, whatever is asked. */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void cryptoWallet_makesMlDsaWalletsOnAnExaComputerAlone(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        world.setBlock(new BlockPos(4, 2, 2), ComputingModule.ETHERNET_CABLE);
        final PersonalComputerBlockEntity exa = desk(helper);
        final PersonalComputerBlockEntity before = world.placeRunningPersonalComputer(new BlockPos(6, 2, 6));
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(exa.isRunning() && before.isRunning(), "both run"))
                .thenExecute(() -> {
                    final WalletStatePayload safe = make(helper, exa, "safe", WalletPayloads.QUANTUM_SAFE);
                    helper.assertTrue(safe.current().offersQuantumSafe()
                                    && safe.current().address().startsWith("trc1z")
                                    && safe.wallets().getFirst().key() == WalletKey.QUANTUM_SAFE,
                            "an ML-DSA wallet: " + safe.current().address());
                    final WalletStatePayload classical = make(helper, exa, "old", 0);
                    helper.assertTrue(classical.current().address().startsWith("trc1q"),
                            "and the other kind, asked so");
                    final WalletStatePayload older = make(helper, before, "main", WalletPayloads.QUANTUM_SAFE);
                    helper.assertTrue(!older.current().offersQuantumSafe()
                                    && older.current().address().startsWith("trc1q")
                                    && older.wallets().getFirst().key() == WalletKey.HIDDEN,
                            "a computer of before makes the kind it knows: " + older.current().address());
                })
                .thenSucceed();
    }

    private static PersonalComputerBlockEntity desk(final GameTestHelper helper) {
        return AiFixtures.exaComputer(TestWorldBuilder.forGameTest(helper), DESK, ItemStack.EMPTY, Programs.QUIZKIT);
    }

    private static void up(final GameTestHelper helper, final PersonalComputerBlockEntity desk,
                           final QuantumComputerBlockEntity computer) {
        helper.assertTrue(desk.isRunning() && !desk.booting() && computer.ready() && desk.networkUuid() != null
                        && desk.networkUuid().equals(computer.network()),
                "the computer and the quantum computer are up on one network; " + computer.shown());
    }

    /* A wallet that holds 50 TRC it was paid, and never spent any. */
    private static TeracoinChain.Keys funded(final GameTestHelper helper) {
        final TeracoinState state = TeracoinState.of(helper.getLevel().getServer());
        final TeracoinChain.Keys keys = state.chain().createWallet(RANDOM);
        state.chain().creditStaking(keys.address(), Trc.of(50), LedgerEntry.Kind.REWARD, "", 0L, 0L);
        return keys;
    }

    private static void spend(final GameTestHelper helper, final TeracoinChain.Keys from) {
        final TeracoinChain chain = TeracoinState.of(helper.getLevel().getServer()).chain();
        helper.assertTrue(chain.pay(from.address(), from.key(), Trc.of(1), "test", 0L, 0L), "it spends");
    }

    private static void says(final GameTestHelper helper, final PersonalComputerBlockEntity desk, final String typed,
                             final String wanted) {
        final List<String> lines = TestShell.shell(helper, desk, typed);
        helper.assertTrue(TestShell.says(lines, wanted), typed + " says \"" + wanted + "\"; it said " + lines);
    }

    private static List<WalletFiles.Wallet> wallets(final PersonalComputerBlockEntity desk) {
        return WalletFiles.all(desk.services().files(), desk);
    }

    private static WalletStatePayload make(final GameTestHelper helper, final PersonalComputerBlockEntity desk,
                                           final String name, final int kind) {
        final WalletStatePayload answered = WalletPayloads.answer(new WalletRequestPayload(desk.hostAddress(),
                        WalletRequestPayload.CREATE, "", name, "", 0L, 0L, kind),
                FakePlayerFactory.getMinecraft(helper.getLevel()), helper.getLevel());
        helper.assertTrue(answered != null, "the computer answers");
        return answered;
    }
}
