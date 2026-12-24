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
import dev.jstech.computers.os.service.ServiceUnit;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.core.text.Text;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.TerminalAt;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * A program installed as a service (computers/docs/design/internet.md) starts with the system, is started again when it
 * falls and stays down when stopped: from a systemd unit on Linux, from a script of OpenRC's on Gentoo, from an rc.d
 * script switched on in rc.conf on FreeBSD, through rcctl on OpenBSD, and from {@code sc create} on Frames; and the
 * services come back with their system.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class ServiceGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 10;
    private static final BlockPos WHERE = new BlockPos(2, 2, 2);
    private static final ResourceLocation UBUNTU = ResourceLocation.fromNamespaceAndPath("jsc", "ubuntu");
    private static final ResourceLocation GENTOO = ResourceLocation.fromNamespaceAndPath("jsc", "gentoo");
    private static final ResourceLocation FREEBSD = ResourceLocation.fromNamespaceAndPath("jsc", "freebsd");
    private static final ResourceLocation OPENBSD = ResourceLocation.fromNamespaceAndPath("jsc", "openbsd");
    private static final ResourceLocation FRAMES_10 = ResourceLocation.fromNamespaceAndPath("jsc", "frames_10");
    /** A server that listens on port 8080 and stays up, with its namespaces on its first line. */
    private static final String PROGRAM = "using System.*; using System.IO.*; using System.Network.*; "
            + "namespace Tests; " + """
            class Status : IScript {
                public void OnInit() {
                    Port.Listen(8080, c => Console.PrintLine("took " + c.Remote));
                    Console.PrintLine("listening on :8080");
                }
                public void OnTick() { }
                public void OnDestroy() { }
            }
            """;
    private static final String UNIT = """
            [Unit]
            Description=Blazar site: ores-status
            After=network.target

            [Service]
            ExecStart=/srv/status.sgs
            Restart=on-failure
            RestartSec=1

            [Install]
            WantedBy=multi-user.target
            """;
    private static final String OPENRC_SCRIPT = """
            #!/sbin/openrc-run
            description="Blazar site: ores-status"
            command="/srv/status.sgs"
            supervisor="supervise-daemon"
            respawn_delay=1
            """;
    private static final String RC_SCRIPT = """
            #!/bin/sh
            # PROVIDE: ores_board
            . /etc/rc.subr
            name="ores_board"
            rcvar="${name}_enable"
            desc="Ores board"
            command="/usr/sbin/daemon"
            command_args="-r -P /var/run/${name}.pid /srv/board.sgs"
            load_rc_config $name
            run_rc_command "$1"
            """;

    private ServiceGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 1600)
    public static void systemd_enabledUnitStartsAtBootComesBackWhenItFallsAndStaysDownStopped(
            final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(WHERE, UBUNTU);
        final int[] first = new int[1];
        helper.startSequence()
                .thenExecuteAfter(1, () -> {
                    final ServerCliComputer cli = new ServerCliComputer(pc, helper.getLevel());
                    helper.assertTrue(cli.writeFile("/srv/status.sgs", PROGRAM).ok(), "the program is written");
                    helper.assertTrue(cli.writeFile("/etc/systemd/system/ores-status.service", UNIT).ok(),
                            "and its unit");
                    final String enabled = new TerminalAt(pc, helper.getLevel()).type("systemctl enable ores-status");
                    helper.assertTrue(enabled.contains("Created symlink"), "systemctl enables it; got " + enabled);
                })
                .thenWaitUntil(() -> helper.assertTrue(active(pc, "ores-status"),
                        "the unit starts as the system comes up; it stands " + state(pc, "ores-status")))
                // Active is as soon as its process is there: the program opens its port once it has run that far.
                .thenWaitUntil(() -> helper.assertTrue(ServiceRunner.report(pc, "ores-status").ports().contains(8080),
                        "its process listens on its port; got "
                                + ServiceRunner.report(pc, "ores-status").ports()))
                .thenExecute(() -> {
                    first[0] = ServiceRunner.report(pc, "ores-status").run().pid();
                    final String status = new TerminalAt(pc, helper.getLevel()).type("systemctl status ores-status");
                    helper.assertTrue(status.contains("active (running)") && status.contains("Main PID: " + first[0])
                                    && status.contains("Started Blazar site: ores-status."),
                            "status shows it running, its process and its journal; got " + status);
                    // It falls: its process is killed under it at once, as kill -9 or an error would end it.
                    pc.programs().stop(first[0], false);
                })
                .thenWaitUntil(() -> helper.assertTrue(active(pc, "ores-status")
                                && ServiceRunner.report(pc, "ores-status").run().pid() != first[0],
                        "fallen, it is started again a second later; it stands " + state(pc, "ores-status")))
                .thenExecute(() -> {
                    helper.assertTrue(journal(pc, "ores-status").contains("Scheduled restart job, restart counter is "
                            + "at 1."), "and its journal says so; got " + journal(pc, "ores-status"));
                    new TerminalAt(pc, helper.getLevel()).type("systemctl stop ores-status");
                })
                .thenExecuteAfter(SETTLE * 4, () -> {
                    final String active = new TerminalAt(pc, helper.getLevel()).type("systemctl is-active ores-status");
                    helper.assertTrue(active.strip().equals("inactive"), "stopped, it stays down; got " + active);
                })
                .thenSucceed();
    }

    /** Gentoo's init is OpenRC: its services are scripts of /etc/init.d, and it has no systemctl to run them by. */
    @GameTest(template = ARENA, timeoutTicks = 1600)
    public static void gentoo_openRcScriptIsAddedStartedAndWatched(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(WHERE, GENTOO);
        final int[] first = new int[1];
        helper.startSequence()
                .thenExecuteAfter(1, () -> {
                    final ServerCliComputer cli = new ServerCliComputer(pc, helper.getLevel());
                    helper.assertTrue(cli.writeFile("/srv/status.sgs", PROGRAM).ok(), "the program is written");
                    helper.assertTrue(cli.writeFile("/etc/init.d/ores-status", OPENRC_SCRIPT).ok(), "and its script");
                    final TerminalAt term = new TerminalAt(pc, helper.getLevel());
                    helper.assertTrue(term.type("systemctl status ores-status").contains("not found"),
                            "there is no systemctl; got " + term.type("systemctl status ores-status"));
                    helper.assertTrue(term.type("rc-service nosuch start").contains("does not exist"),
                            "a service there is not is said to be");
                    helper.assertTrue(term.type("rc-service ores-status status").contains("stopped"),
                            "it is not running yet; got " + term.type("rc-service ores-status status"));
                    final String added = term.type("rc-update add ores-status default");
                    helper.assertTrue(added.contains("ores-status added to runlevel default"),
                            "rc-update has it start with the system; got " + added);
                    helper.assertTrue(term.type("rc-update").contains("ores-status"), "and lists it there");
                })
                .thenWaitUntil(() -> helper.assertTrue(active(pc, "ores-status"),
                        "it starts as the system comes up; it stands " + state(pc, "ores-status")))
                .thenExecute(() -> {
                    first[0] = ServiceRunner.report(pc, "ores-status").run().pid();
                    final TerminalAt term = new TerminalAt(pc, helper.getLevel());
                    helper.assertTrue(term.type("rc-service ores-status status").contains("started"), "it says so");
                    final String all = term.type("rc-status");
                    helper.assertTrue(all.contains("ores-status") && all.contains("started"),
                            "and so does rc-status; got " + all);
                    // It falls: its process is killed under it at once, as kill -9 or an error would end it.
                    pc.programs().stop(first[0], false);
                })
                .thenWaitUntil(() -> helper.assertTrue(active(pc, "ores-status")
                                && ServiceRunner.report(pc, "ores-status").run().pid() != first[0],
                        "its supervisor starts it again; it stands " + state(pc, "ores-status")))
                .thenExecute(() -> {
                    final TerminalAt term = new TerminalAt(pc, helper.getLevel());
                    final String stopped = term.type("rc-service ores-status stop");
                    helper.assertTrue(stopped.contains("Stopping ores-status"), "it is stopped; got " + stopped);
                    final String gone = term.type("rc-update del ores-status default");
                    helper.assertTrue(gone.contains("removed from runlevel default"), "and taken out; got " + gone);
                })
                .thenExecuteAfter(SETTLE * 4, () -> helper.assertFalse(active(pc, "ores-status"),
                        "stopped, it stays down; it stands " + state(pc, "ores-status")))
                .thenSucceed();
    }

    /**
     * A world saved while Gentoo took systemd units keeps the services it has: a unit written there then is still read,
     * and goes by OpenRC's own commands now.
     */
    @GameTest(template = ARENA, timeoutTicks = 1600)
    public static void gentoo_aUnitOfAnOlderWorldGoesOnAsAService(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(WHERE, GENTOO);
        helper.startSequence()
                .thenExecuteAfter(1, () -> {
                    final ServerCliComputer cli = new ServerCliComputer(pc, helper.getLevel());
                    helper.assertTrue(cli.writeFile("/srv/status.sgs", PROGRAM).ok()
                            && cli.writeFile("/etc/systemd/system/ores-status.service", UNIT).ok(), "as it was left");
                    final String started = new TerminalAt(pc, helper.getLevel()).type("rc-service ores-status start");
                    helper.assertTrue(started.contains("Starting ores-status"), "it starts; got " + started);
                })
                .thenWaitUntil(() -> helper.assertTrue(active(pc, "ores-status"),
                        "and runs; it stands " + state(pc, "ores-status")))
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 1600)
    public static void freebsd_rcScriptSwitchedOnInRcConfStartsAndComesBackThroughDaemon(
            final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(WHERE, FREEBSD);
        final int[] first = new int[1];
        helper.startSequence()
                .thenExecuteAfter(1, () -> {
                    final ServerCliComputer cli = new ServerCliComputer(pc, helper.getLevel());
                    helper.assertTrue(cli.writeFile("/srv/board.sgs", PROGRAM).ok(), "the program is written");
                    helper.assertTrue(cli.writeFile("/usr/local/etc/rc.d/ores_board", RC_SCRIPT).ok(),
                            "and its rc.d script");
                    final TerminalAt term = new TerminalAt(pc, helper.getLevel());
                    final String refused = term.type("service ores_board start");
                    helper.assertTrue(refused.contains("Set ores_board_enable to YES"),
                            "a script not switched on is not started; got " + refused);
                    final String enabled = term.type("service ores_board enable");
                    helper.assertTrue(enabled.contains("ores_board enabled in /etc/rc.conf"),
                            "enable switches it on; got " + enabled);
                    final String conf = cli.readFile("/etc/rc.conf").message().english();
                    helper.assertTrue(conf.contains("ores_board_enable=\"YES\""), "in rc.conf; got " + conf);
                })
                .thenWaitUntil(() -> helper.assertTrue(active(pc, "ores_board"),
                        "the script starts as the system comes up; it stands " + state(pc, "ores_board")))
                // The process runs before its program opens its port, a tick or more on a slow machine: status
                // names the port only once it listens.
                .thenWaitUntil(() -> helper.assertTrue(!ServiceRunner.report(pc, "ores_board").ports().isEmpty(),
                        "the program listens on its port"))
                .thenExecute(() -> {
                    first[0] = ServiceRunner.report(pc, "ores_board").run().pid();
                    final TerminalAt term = new TerminalAt(pc, helper.getLevel());
                    final String status = term.type("service ores_board status");
                    helper.assertTrue(status.contains("ores_board is running as pid " + first[0]
                            + ", listening on :8080."), "status names its process and port; got " + status);
                    final String enabled = term.type("service -e");
                    helper.assertTrue(enabled.contains("/usr/local/etc/rc.d/ores_board"),
                            "service -e lists it with what starts with the system; got " + enabled);
                    pc.programs().stop(first[0], false);
                })
                .thenWaitUntil(() -> helper.assertTrue(active(pc, "ores_board")
                                && ServiceRunner.report(pc, "ores_board").run().pid() != first[0],
                        "daemon -r starts it again; it stands " + state(pc, "ores_board")))
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void openbsd_rcctlEnablesStartsAndChecksAScriptOfThePlayers(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(WHERE, OPENBSD);
        helper.startSequence()
                .thenExecuteAfter(1, () -> {
                    final ServerCliComputer cli = new ServerCliComputer(pc, helper.getLevel());
                    helper.assertTrue(cli.writeFile("/srv/board.sgs", PROGRAM).ok(), "the program is written");
                    helper.assertTrue(cli.writeFile("/etc/rc.d/board", "#!/bin/ksh\ndaemon=\"/srv/board.sgs\"\n"
                            + ". /etc/rc.d/rc.subr\nrc_cmd $1\n").ok(), "and its rc.d script");
                    final TerminalAt term = new TerminalAt(pc, helper.getLevel());
                    term.type("rcctl enable board");
                    final String local = cli.readFile("/etc/rc.conf.local").message().english();
                    helper.assertTrue(local.contains("pkg_scripts=board"), "rcctl lists it in pkg_scripts; got "
                            + local);
                    helper.assertTrue(term.type("rcctl ls on").contains("board"), "and among those switched on");
                    final String started = term.type("rcctl start board");
                    helper.assertTrue(started.contains("board(ok)"), "start starts it; got " + started);
                    helper.assertTrue(term.type("rcctl check board").contains("board(ok)"), "check finds it up");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void frames_scCreatesStartsStopsDisablesAndDeletesAService(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(WHERE, FRAMES_10);
        helper.startSequence()
                .thenExecuteAfter(1, () -> {
                    final ServerCliComputer cli = new ServerCliComputer(pc, helper.getLevel());
                    helper.assertTrue(cli.writeFile("C:\\Services\\shop.sgs", PROGRAM).ok(), "the program is written");
                    final TerminalAt term = new TerminalAt(pc, helper.getLevel());
                    final String made = term.type("sc create shop binPath= C:\\Services\\shop.sgs start= demand "
                            + "DisplayName= Shop");
                    helper.assertTrue(made.contains("[SC] CreateService SUCCESS"), "sc creates it; got " + made);
                    final String config = term.type("sc qc shop");
                    helper.assertTrue(config.contains("DEMAND_START") && config.contains("C:\\Services\\shop.sgs"),
                            "qc shows how it starts and its program; got " + config);
                    final String started = term.type("sc start shop");
                    helper.assertTrue(started.contains("RUNNING") && started.contains("PID"),
                            "start runs it; got " + started);
                    helper.assertTrue(active(pc, "shop"), "as a process of its own");
                    final String stopped = term.type("sc stop shop");
                    helper.assertTrue(stopped.contains("STOPPED") && !active(pc, "shop"), "stop ends it; got "
                            + stopped);
                    term.type("sc config shop start= disabled");
                    final String refused = term.type("sc start shop");
                    helper.assertTrue(refused.contains("1058"), "disabled, it is not started; got " + refused);
                    helper.assertTrue(term.type("sc delete shop").contains("DeleteService SUCCESS"), "sc deletes it");
                    helper.assertTrue(term.type("sc query shop").contains("1060"), "and it is gone");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void services_comeBackWithTheirSystem(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(WHERE, UBUNTU);
        helper.startSequence()
                .thenExecuteAfter(2, () -> {
                    final ServiceUnit unit = new ServiceUnit("ores-status", "Ores status", "/srv/status.sgs",
                            List.of("--port", "80"), ServiceUnit.Restart.ALWAYS, 20, ServiceUnit.Startup.AUTOMATIC);
                    pc.console().services().put(unit);
                    pc.console().services().setRun("ores-status", ServiceRun.DOWN.startedByHand(1042, 5L));
                    final CompoundTag saved = new CompoundTag();
                    pc.console().save(saved);
                    pc.console().clear();
                    helper.assertTrue(pc.console().services().isEmpty(), "cleared, the system has none");
                    pc.console().load(saved);
                    helper.assertValueEqual(pc.console().services().unit("ores-status"), unit,
                            "and read back, the service is as it was put");
                    helper.assertValueEqual(pc.console().services().run("ores-status").pid(), 1042,
                            "with where it stood");
                })
                .thenSucceed();
    }

    // helpers

    private static boolean active(final PersonalComputerBlockEntity pc, final String name) {
        final ServiceReport report = ServiceRunner.report(pc, name);
        return report != null && report.run().active();
    }

    private static String state(final PersonalComputerBlockEntity pc, final String name) {
        final ServiceReport report = ServiceRunner.report(pc, name);
        return report == null ? "unknown" : report.run().state().id() + " " + journal(pc, name);
    }

    private static String journal(final PersonalComputerBlockEntity pc, final String name) {
        final ServiceReport report = ServiceRunner.report(pc, name);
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
