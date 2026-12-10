/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.operation.payload.program.TerminalTools;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.CliCommands;
import dev.jstech.computers.program.cli.CliShell;
import dev.jstech.computers.teracoin.MinerSettings;
import dev.jstech.computers.teracoin.TeracoinAddress;
import dev.jstech.computers.teracoin.TeracoinState;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.random.RandomGenerator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static dev.jstech.tests.testkit.computers.TestShell.text;

/**
 * A computer's miner as a player runs it at the prompt: the payout address it was given stays the machine's, and a
 * miner left mining keeps mining when the world is saved and loaded again, as a machine left on keeps running.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class MinerGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 4;
    private static final BlockPos AT = new BlockPos(2, 2, 2);

    private MinerGameTests() {
    }

    /* Run again with no address, the miner pays the one it was given, and says so in full. */
    @GameTest(template = ARENA)
    public static void miner_runAgainWithNoAddress_paysTheOneItWasGiven(final GameTestHelper helper) {
        final PersonalComputerBlockEntity computer = TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(AT);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    computer.console().install(Programs.MINER.toString());
                    final String address = wallet(helper);
                    final ServerCliComputer cli = new ServerCliComputer(computer, helper.getLevel());
                    final String shown = TeracoinAddress.shortForm(address);
                    final String first = said(cli, "miner --address " + address);
                    helper.assertTrue(first.contains(shown), "the first run names the address it pays; got " + first);
                    computer.console().miner().toolStopped();
                    final String again = said(cli, "miner");
                    helper.assertTrue(again.contains(address),
                            "run again with no address, it says in full that it pays the one given before; got "
                                    + again);
                    helper.assertValueEqual(computer.console().miner().address(), address, "the address kept");
                })
                .thenSucceed();
    }

    /* A miner mining in front of a terminal when the world is saved goes on mining when it is loaded again. */
    @GameTest(template = ARENA)
    public static void miner_inFrontOfATerminal_keepsMiningAfterTheWorldIsLoadedAgain(final GameTestHelper helper) {
        final PersonalComputerBlockEntity computer = TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(AT);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final MinerSettings miner = computer.console().miner();
                    miner.setAddress(wallet(helper));
                    final long now = helper.getLevel().getGameTime();
                    // What the miner's tool does each tick while it runs in front of a terminal.
                    miner.toolRan(now);
                    reload(helper, computer);
                    helper.assertTrue(computer.console().miner().running(now + MinerSettings.TOOL_HOLD * 4),
                            "after the world is loaded again it still mines");
                })
                .thenSucceed();
    }

    /* A miner stopped at its terminal stays stopped when the world is loaded again. */
    @GameTest(template = ARENA)
    public static void miner_stoppedAtItsTerminal_staysStoppedAfterTheWorldIsLoadedAgain(final GameTestHelper helper) {
        final PersonalComputerBlockEntity computer = TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(AT);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final MinerSettings miner = computer.console().miner();
                    miner.setAddress(wallet(helper));
                    final long now = helper.getLevel().getGameTime();
                    miner.toolRan(now);
                    miner.toolStopped();
                    reload(helper, computer);
                    helper.assertFalse(computer.console().miner().running(now),
                            "a miner stopped with Q is not started by a reload");
                })
                .thenSucceed();
    }

    /*
     * In front of a terminal the miner asks for a key, so the terminal sends each key as it is pressed and shows
     * nothing typed after "Press Q to stop.": Q alone stops it, and any other key does nothing.
     */
    @GameTest(template = ARENA)
    public static void miner_inFrontOfATerminal_takesQAloneAndNoLine(final GameTestHelper helper) {
        final PersonalComputerBlockEntity computer = TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(AT);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    computer.console().install(Programs.MINER.toString());
                    final ServerCliComputer cli = new ServerCliComputer(computer, helper.getLevel());
                    final String line = "miner --address " + wallet(helper);
                    final CliShell.Response ran = CliCommands.shellFor(cli, 120).run(line, cli);
                    helper.assertTrue(ran.started() != null, "the miner takes the terminal");
                    TerminalTools.started(computer, helper.getLevel(), line, ran.started(), 0);
                    helper.assertTrue(TerminalTools.keyboardOf(computer.console()).asksForAKey(),
                            "it asks for a key, which the terminal sends as it is pressed");
                    TerminalTools.typed(computer, helper.getLevel(), "x");
                    helper.assertTrue(computer.console().foreground().running(), "another key leaves it mining");
                    TerminalTools.typed(computer, helper.getLevel(), "q");
                    helper.assertFalse(computer.console().foreground().running(), "Q alone stops it");
                })
                .thenSucceed();
    }

    /* The computer saved and read back, as leaving the world and coming back does. */
    private static void reload(final GameTestHelper helper, final PersonalComputerBlockEntity computer) {
        final HolderLookup.Provider registries = helper.getLevel().registryAccess();
        final CompoundTag saved = computer.saveWithFullMetadata(registries);
        computer.loadWithComponents(saved, registries);
    }

    private static String wallet(final GameTestHelper helper) {
        final String address = TeracoinState.of(helper.getLevel().getServer()).chain()
                .createWallet(RandomGenerator.getDefault()).address();
        helper.assertTrue(TeracoinAddress.valid(address), "a wallet's address");
        return address;
    }

    /* What the prompt of {@code cli} printed for {@code line}. */
    private static String said(final ServerCliComputer cli, final String line) {
        return text(CliCommands.shellFor(cli, 120).run(line, cli));
    }
}
