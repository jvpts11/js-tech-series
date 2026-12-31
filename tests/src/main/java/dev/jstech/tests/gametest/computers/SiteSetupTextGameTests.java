/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.machine.ServiceRunner;
import dev.jstech.computers.operation.payload.program.TerminalTools;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.sigma.blazar.ReadySite;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.TerminalAt;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * A ready-made site set up at the terminal of a server with no desktop to show its Setup in: the same questions, asked
 * a line at a time, the site up at the end of them, and a port another program already answers at refused by its name.
 * And what help says of a program that is no command, and rc of a service that does not start.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class SiteSetupTextGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 10;
    /* The most questions a Setup asks: the port, the folder, the service and the sample content. */
    private static final int QUESTIONS = 4;
    private static final BlockPos MAINFRAME = new BlockPos(1, 2, 2);
    private static final BlockPos SERVER = new BlockPos(5, 2, 2);
    private static final ResourceLocation DEBIAN = jsc("debian");
    private static final ResourceLocation FREEBSD = jsc("freebsd");
    private static final String WIKI = ReadySite.WIKI.pack();
    private static final String STATUS = ReadySite.STATUS.pack();
    /* A service of rc's whose program is not there. */
    private static final String RC_SCRIPT = """
            #!/bin/sh
            # PROVIDE: lost
            . /etc/rc.subr
            name="lost"
            rcvar="${name}_enable"
            command="/usr/sbin/daemon"
            command_args="-r -P /var/run/${name}.pid /srv/lost.sgs"
            load_rc_config $name
            run_rc_command "$1"
            """;

    private SiteSetupTextGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 800)
    public static void setup_asksItsQuestionsAtTheTerminalOfAServerWithNoDesktop(final GameTestHelper helper) {
        final PersonalComputerBlockEntity server = server(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final TerminalAt term = new TerminalAt(server, helper.getLevel());
                    final String opened = term.type(WIKI);
                    helper.assertTrue(opened.contains("BlockWiki Setup"), "the Setup opens in text; got " + opened);
                    helper.assertTrue(term.asking().contains("Port"), "and asks the port; asks " + term.asking());
                    final String wrong = term.type("eighty");
                    helper.assertTrue(wrong.contains("eighty is not a port"), "a word is no port; got " + wrong);
                    term.type("8081");
                    helper.assertTrue(term.asking().contains("/srv/blockwiki"),
                            "then the folder, the usual one offered; asks " + term.asking());
                    term.type(TerminalTools.ENTER);
                    term.type(TerminalTools.ENTER);
                    final String done = term.type(TerminalTools.ENTER);
                    helper.assertTrue(ServiceRunner.report(server, WIKI) != null, "the site is a service; got " + done);
                    helper.assertTrue(term.asking().isEmpty(), "and nothing more is asked; asks " + term.asking());
                })
                .thenWaitUntil(() -> helper.assertFalse(new TerminalAt(server, helper.getLevel()).busy(),
                        "the prompt is back"))
                .thenWaitUntil(() -> helper.assertTrue(ServiceRunner.report(server, WIKI).ports().contains(8081),
                        "it answers at the port typed"))
                .thenSucceed();
    }

    /** The second site at one port is refused by the name of the program that answers there. */
    @GameTest(template = ARENA, timeoutTicks = 800)
    public static void setup_refusesAPortAnotherProgramAnswersAt(final GameTestHelper helper) {
        final PersonalComputerBlockEntity server = server(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> answerAll(new TerminalAt(server, helper.getLevel()), WIKI))
                .thenWaitUntil(() -> helper.assertTrue(ServiceRunner.report(server, WIKI) != null
                        && ServiceRunner.report(server, WIKI).ports().contains(80)
                        && !new TerminalAt(server, helper.getLevel()).busy(), "the first site is up at port 80"))
                .thenExecute(() -> {
                    final String said = answerAll(new TerminalAt(server, helper.getLevel()), STATUS);
                    helper.assertTrue(said.contains(WIKI), "the second is told who has the port; got " + said);
                    helper.assertTrue(ServiceRunner.report(server, STATUS) == null, "and is not made a service");
                })
                .thenSucceed();
    }

    /** help says what a program with no command of its own is, and refuses a word that names nothing. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void help_tellsWhatAProgramOfTheMachineIs(final GameTestHelper helper) {
        final PersonalComputerBlockEntity server = server(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final TerminalAt term = new TerminalAt(server, helper.getLevel());
                    final String told = term.type("help " + WIKI);
                    helper.assertTrue(told.contains("BlockWiki:") && told.contains("type " + WIKI + " to start it"),
                            "its name, what it does and how to start it; got " + told);
                    final String nothing = term.type("help no-such-thing");
                    helper.assertTrue(nothing.contains("no such command"), "a word of nothing; got " + nothing);
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void service_thatDoesNotStartSaysWhy(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc =
                TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(SERVER, FREEBSD);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final ServerCliComputer cli = new ServerCliComputer(pc, helper.getLevel());
                    helper.assertTrue(cli.writeFile("/usr/local/etc/rc.d/lost", RC_SCRIPT).ok(), "its script is there");
                    final String said = new TerminalAt(pc, helper.getLevel()).type("service lost onestart");
                    helper.assertTrue(said.contains("failed to start lost"), "it does not start; got " + said);
                    helper.assertTrue(said.contains("Failed to start") && said.contains("lost.sgs"),
                            "and the reason names the program that is not there; got " + said);
                })
                .thenSucceed();
    }

    /* Opens a site's Setup and takes what it offers to every question; everything it printed. */
    private static String answerAll(final TerminalAt term, final String site) {
        final StringBuilder said = new StringBuilder(term.type(site));
        // It lets the terminal go on the machine's next tick, so what counts here is whether it still asks.
        for (int asked = 0; asked < QUESTIONS && !term.asking().isEmpty(); asked++) {
            said.append(term.type(TerminalTools.ENTER));
        }
        return said.toString();
    }

    /* A Mainframe and, through a router, a Debian server with no desktop and the two sites installed. */
    private static PersonalComputerBlockEntity server(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        world.placeRunningMainframe(MAINFRAME);
        TestCables.lay(helper, new BlockPos(2, 2, 2), ComputingModule.HBW_CABLE);
        helper.setBlock(new BlockPos(3, 2, 2), ComputingModule.PERSONAL_ROUTER.get());
        TestCables.lay(helper, new BlockPos(4, 2, 2), ComputingModule.ETHERNET_CABLE);
        final PersonalComputerBlockEntity server = world.placeRunningPersonalComputer(SERVER, DEBIAN);
        server.console().install(jsc(ReadySite.WIKI.program()).toString());
        server.console().install(jsc(ReadySite.STATUS.program()).toString());
        return server;
    }

    private static ResourceLocation jsc(final String path) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, path);
    }
}
