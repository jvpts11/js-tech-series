/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.machine.ServiceRunner;
import dev.jstech.computers.os.service.ServiceReport;
import dev.jstech.computers.os.service.ServiceRun;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.core.text.Text;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.TerminalAt;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * What a service's own program writes reaches its journal (computers/docs/design/internet.md): the last lines it
 * wrote stand under it while it runs, and its last words stay there once it has fallen, where why it fell is read.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class ServiceJournalGameTests {

    private static final String ARENA = "empty";
    private static final BlockPos WHERE = new BlockPos(2, 2, 2);
    private static final ResourceLocation UBUNTU = ResourceLocation.fromNamespaceAndPath("jsc", "ubuntu");
    private static final String NAME = "mine-status";
    private static final String USINGS = "using System.*; using System.IO.*; using System.Collections.*; "
            + "using System.Network.*; namespace Tests; ";
    /* A server that says it listens and stays up. */
    private static final String STAYS = USINGS + """
            class Status : IScript {
                public void OnInit() {
                    Port.Listen(8080, c => Console.PrintLine("took " + c.Remote));
                    Console.PrintLine("listening on :8080");
                }
                public void OnTick() { }
                public void OnDestroy() { }
            }
            """;
    /* One that says what it is about to do and stops on a mistake. */
    private static final String FALLS = USINGS + """
            class Status : IScript {
                public void OnInit() {
                    Console.PrintLine("reading the ledger");
                    List<string> rows = new List<string>();
                    List<string> also = rows;
                    dispose rows;
                    also.Add("late");
                }
                public void OnTick() { }
                public void OnDestroy() { }
            }
            """;
    /* One that stops on an exception thrown from far down its calls, which its console then lists one by one. */
    private static final String FALLS_DEEP = USINGS + """
            class Status : IScript {
                public void OnInit() { First(); }
                public void OnTick() { }
                public void OnDestroy() { }
                void First() { Second(); }
                void Second() { Third(); }
                void Third() { Fourth(); }
                void Fourth() { Fifth(); }
                void Fifth() { throw new Exception("the ledger is torn"); }
            }
            """;
    private static final String UNIT = """
            [Unit]
            Description=Blazar site: mine-status
            After=network.target

            [Service]
            ExecStart=/srv/status.sgs
            Restart=on-failure
            RestartSec=1

            [Install]
            WantedBy=multi-user.target
            """;

    private ServiceJournalGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 1600)
    public static void journal_ofARunningServiceShowsWhatItsProgramWrote(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(WHERE, UBUNTU);
        helper.startSequence()
                .thenExecuteAfter(1, () -> enable(helper, pc, STAYS))
                .thenWaitUntil(() -> helper.assertTrue(journal(pc).contains("]: listening on :8080"),
                        "the line the program wrote stands in its service's journal; got " + journal(pc)))
                .thenExecute(() -> {
                    final int pid = ServiceRunner.report(pc, NAME).run().pid();
                    final String status = new TerminalAt(pc, helper.getLevel()).type("systemctl status " + NAME);
                    helper.assertTrue(status.contains(NAME + "[" + pid + "]: listening on :8080"),
                            "status shows it under the service, by its process; got " + status);
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 1600)
    public static void journal_keepsTheLastWordsOfAServiceThatFell(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(WHERE, UBUNTU);
        helper.startSequence()
                .thenExecuteAfter(1, () -> enable(helper, pc, FALLS))
                .thenWaitUntil(() -> {
                    final String journal = journal(pc);
                    helper.assertTrue(journal.contains("Main process exited") && journal.contains(
                            "]: reading the ledger"), "fallen, what it wrote before stays in its journal; got "
                            + journal);
                })
                .thenSucceed();
    }

    /*
     * However many calls the console lists after it, the mistake itself is what the journal keeps; and a service that
     * fell again and again, until it is started no more, has left none of its processes on the machine.
     */
    @GameTest(template = ARENA, timeoutTicks = 1600)
    public static void journal_keepsTheMistakeOfAServiceThatFellAndNoneOfItsProcesses(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(WHERE, UBUNTU);
        helper.startSequence()
                .thenExecuteAfter(1, () -> enable(helper, pc, FALLS_DEEP))
                .thenWaitUntil(() -> {
                    final ServiceReport report = ServiceRunner.report(pc, NAME);
                    helper.assertTrue(report != null && report.run().state() == ServiceRun.State.FAILED,
                            "it falls until it is started no more; got " + journal(pc));
                })
                .thenExecute(() -> {
                    helper.assertTrue(journal(pc).contains("]: the ledger is torn"),
                            "why it fell stands in its journal; got " + journal(pc));
                    helper.assertTrue(pc.programs().isEmpty(), "and none of its processes is left on the machine");
                })
                .thenSucceed();
    }

    private static void enable(final GameTestHelper helper, final PersonalComputerBlockEntity pc,
                               final String program) {
        final ServerCliComputer cli = new ServerCliComputer(pc, helper.getLevel());
        helper.assertTrue(cli.writeFile("/srv/status.sgs", program).ok(), "the program is written");
        helper.assertTrue(cli.writeFile("/etc/systemd/system/" + NAME + ".service", UNIT).ok(), "and its unit");
        final String enabled = new TerminalAt(pc, helper.getLevel()).type("systemctl enable " + NAME);
        helper.assertTrue(enabled.contains("Created symlink"), "systemctl enables it; got " + enabled);
    }

    private static String journal(final PersonalComputerBlockEntity pc) {
        final ServiceReport report = ServiceRunner.report(pc, NAME);
        if (report == null) {
            return "";
        }
        final StringBuilder out = new StringBuilder();
        for (final Text line : report.journal()) {
            out.append(line.english()).append(" | ");
        }
        return out.toString();
    }
}
