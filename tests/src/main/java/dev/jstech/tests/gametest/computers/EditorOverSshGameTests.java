/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import com.mojang.authlib.GameProfile;
import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.gui.help.HelpViews;
import dev.jstech.computers.operation.payload.FileSavedPayload;
import dev.jstech.computers.operation.payload.WireLine;
import dev.jstech.computers.operation.payload.files.FileEditPayloads;
import dev.jstech.computers.operation.payload.files.FilePayloads;
import dev.jstech.computers.operation.payload.files.SshFiles;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.CliCommands;
import dev.jstech.computers.program.cli.CliShell;
import dev.jstech.computers.program.cli.FetchView;
import dev.jstech.computers.program.cli.SshTerminal;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.TestShell;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * An editor opened over ssh works on the far computer's file: it is read there and saved there, the file of that name
 * on the computer the player is at stays as it was, and with the session closed nothing is written anywhere.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class EditorOverSshGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 10;
    private static final BlockPos MAINFRAME = new BlockPos(1, 2, 2);
    private static final BlockPos CABLE = new BlockPos(2, 2, 2);
    private static final ResourceLocation FRAMES_XP = ResourceLocation.fromNamespaceAndPath("jsc", "frames_xp");
    private static final String FAR = "far";
    private static final String NOTES = "C:\\work\\notes.txt";
    private static final String MINE = "mine";
    private static final String THEIRS = "theirs";

    private EditorOverSshGameTests() {
    }

    /** A file opened from a remote shell is read and saved on the far computer, never on the one in front. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void editor_savesTheFarComputersFile(final GameTestHelper helper) {
        final Pair pair = pair(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final ServerCliComputer here = new ServerCliComputer(pair.local(), helper.getLevel());
                    final ServerCliComputer there = connected(helper, pair, here);
                    final CliShell.HandOver given = typed(helper, pair, there, "more " + NOTES, new ArrayList<>());
                    helper.assertTrue(given != null, "the file takes the terminal");
                    final String read = FilePayloads.readFarFile(helper.getLevel(), pair.local(), given.path())
                            .orElse("nothing");
                    helper.assertTrue(read.equals(THEIRS), "the far computer's file is on the glass; got " + read);

                    final FileSavedPayload saved = save(helper, pair, given.path(), "changed");
                    helper.assertTrue(saved.ok(), "it is saved; said " + saved.message().english());
                    helper.assertTrue(contents(there).equals("changed"), "on the far computer; got "
                            + contents(there));
                    helper.assertTrue(contents(here).equals(MINE), "and this one's file of that name is as it was; got "
                            + contents(here));

                    here.sshDisconnect();
                    final FileSavedPayload late = save(helper, pair, given.path(), "late");
                    helper.assertFalse(late.ok(), "with the session closed the save is refused");
                    helper.assertTrue(contents(there).equals("changed") && contents(here).equals(MINE),
                            "and neither file changed; got " + contents(there) + " there and " + contents(here)
                                    + " here");
                    helper.assertTrue(FilePayloads.readFarFile(helper.getLevel(), pair.local(), given.path()).isEmpty(),
                            "nor is there a file to read");
                })
                .thenSucceed();
    }

    /** What draws the far computer's own screen stays there, and the terminal says why; a manual page comes across. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void ownScreens_stayWithTheFarComputer(final GameTestHelper helper) {
        final Pair pair = pair(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    connected(helper, pair, new ServerCliComputer(pair.local(), helper.getLevel()));
                    final SshTerminal.Session session = SshTerminal.targetOf(pair.local(), helper.getLevel(), "dir");
                    helper.assertTrue(session != null, "the session is open");
                    final List<WireLine> wire = new ArrayList<>();
                    helper.assertTrue(SshFiles.across(session, new CliShell.HandOver(CliShell.HandOver.WINDOW,
                            "task_manager"), wire) == null && wire.size() == 1,
                            "no window is opened here, and a line says so; got " + wire);
                    helper.assertTrue(SshFiles.across(session, new CliShell.HandOver("fetch", FetchView.SCREEN),
                            wire) == null && wire.size() == 2, "nor this computer's readout shown for the far one's");
                    final CliShell.HandOver page = new CliShell.HandOver("man", HelpViews.manual("jsc:graphics_cards"));
                    helper.assertTrue(page.equals(SshFiles.across(session, page, wire)) && wire.size() == 2,
                            "a page of the manual is the same on both, and is read");
                })
                .thenSucceed();
    }

    /* Signs {@code here} in to the far computer, each of the two with notes of its own; the far one's shell. */
    private static ServerCliComputer connected(final GameTestHelper helper, final Pair pair,
                                               final ServerCliComputer here) {
        pair.far().console().setChosenHostname(FAR);
        final ServerCliComputer there = new ServerCliComputer(pair.far(), helper.getLevel());
        helper.assertTrue(here.makeDir("C:\\work").ok() && here.writeFile(NOTES, MINE).ok()
                && there.makeDir("C:\\work").ok() && there.writeFile(NOTES, THEIRS).ok(),
                "each computer has notes of its own");
        helper.assertTrue(here.sshConnect(FAR).ok(), "ssh connects");
        return there;
    }

    /* What a line typed at the local terminal gives that terminal once it ran on the far computer. */
    private static CliShell.HandOver typed(final GameTestHelper helper, final Pair pair,
                                           final ServerCliComputer there, final String line,
                                           final List<WireLine> wire) {
        final SshTerminal.Session session = SshTerminal.targetOf(pair.local(), helper.getLevel(), line);
        helper.assertTrue(session != null, "the line goes to the far computer");
        final CliShell.Response response = session.run(
                () -> CliCommands.shellFor(there, TestShell.WIDTH).run(line, there));
        helper.assertTrue(response.handOver() != null, "it hands something over; said " + TestShell.text(response));
        return SshFiles.across(session, response.handOver(), wire);
    }

    private static FileSavedPayload save(final GameTestHelper helper, final Pair pair, final String path,
                                         final String content) {
        final ServerPlayer player =
                FakePlayerFactory.get(helper.getLevel(), new GameProfile(UUID.randomUUID(), "writer"));
        return FileEditPayloads.save(helper.getLevel(), pair.local(), player, path, content);
    }

    private static String contents(final ServerCliComputer computer) {
        return computer.readFile(NOTES).message().english();
    }

    /* Two computers on one network, a Mainframe at its head. */
    private static Pair pair(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        world.placeRunningMainframe(MAINFRAME);
        TestCables.lay(helper, CABLE, ComputingModule.HBW_CABLE);
        helper.setBlock(new BlockPos(3, 2, 2), ComputingModule.PERSONAL_ROUTER.get());
        TestCables.lay(helper, new BlockPos(4, 2, 2), ComputingModule.ETHERNET_CABLE);
        TestCables.lay(helper, new BlockPos(4, 2, 3), ComputingModule.ETHERNET_CABLE);
        return new Pair(world.placeRunningPersonalComputer(new BlockPos(5, 2, 2), FRAMES_XP),
                world.placeRunningPersonalComputer(new BlockPos(5, 2, 3), FRAMES_XP));
    }

    /* The computer the player is at, and the one the session reaches. */
    private record Pair(PersonalComputerBlockEntity local, PersonalComputerBlockEntity far) {
    }
}
