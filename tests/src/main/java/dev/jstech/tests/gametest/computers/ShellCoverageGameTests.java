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
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.os.ProgramVersions;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.CliCommands;
import dev.jstech.computers.program.cli.CliLine;
import dev.jstech.computers.program.cli.CliShell;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.program.cli.SigmaCommands;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.TestMirrors;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static dev.jstech.tests.testkit.computers.TestShell.fullShell;
import static dev.jstech.tests.testkit.computers.TestShell.says;
import static dev.jstech.tests.testkit.computers.TestShell.text;

/**
 * The shell commands whose machine side nothing else exercised, run on a real network the way a player types them:
 * finding and holding stock, describing the machine and the network, the Mainframe's services, the other machines
 * a remote shell reaches, and the Frames package manager's update; and the machine's shell answering every member of
 * what a command reaches itself.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class ShellCoverageGameTests {

    private ShellCoverageGameTests() {
    }

    private static final String ARENA = "empty";
    private static final int SETTLE = 8;
    /** A program that names Sound, which came in the second version of Σ#. */
    private static final String BEEPER = "using System.IO.*; using System.Sound.*; namespace T; "
            + "class Beeper { static void Main() { Sound.Beep(880, 200); } }";

    /** The Mainframe with a rack holding 640 oak logs, and two personal computers off one router. */
    private record Fleet(MainframeBlockEntity mainframe, PersonalComputerBlockEntity lab,
                         PersonalComputerBlockEntity desk) {
    }

    private static Fleet wire(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final MainframeBlockEntity mainframe = world.placeRunningMainframe(new BlockPos(1, 2, 2));
        world.setBlock(new BlockPos(2, 2, 2), ComputingModule.HBW_CABLE);
        final ServerRackBlockEntity rack = world.placeSeededRack(new BlockPos(2, 2, 1));
        rack.getServerStorage(0).insert(Items.OAK_LOG, 640);
        world.setBlock(new BlockPos(3, 2, 2), ComputingModule.PERSONAL_ROUTER.get());
        world.setBlock(new BlockPos(4, 2, 2), ComputingModule.ETHERNET_CABLE);
        final PersonalComputerBlockEntity lab = world.placeRunningPersonalComputer(new BlockPos(5, 2, 2));
        world.setBlock(new BlockPos(4, 2, 3), ComputingModule.ETHERNET_CABLE);
        final PersonalComputerBlockEntity desk = world.placeRunningPersonalComputer(new BlockPos(5, 2, 3));
        // Their systems' hostnames, the names the network knows them by and ssh is typed with.
        lab.console().setChosenHostname("lab");
        desk.console().setChosenHostname("desk");
        return new Fleet(mainframe, lab, desk);
    }

    /*
     * Every member of what a command reaches has a default that answers as a computer without that part would, so a
     * computer made for a test writes only what its commands use. The machine's own shell must never be one that
     * leans on such a default, or a command would quietly be told the machine has nothing.
     */
    @GameTest(template = ARENA)
    public static void serverShell_answersEveryMemberOfWhatACommandReachesItself(final GameTestHelper helper) {
        final List<String> leaning = new ArrayList<>();
        for (final Method member : ICliComputer.class.getMethods()) {
            if (Modifier.isStatic(member.getModifiers())) {
                continue;
            }
            try {
                final Method answered = ServerCliComputer.class.getMethod(member.getName(), member.getParameterTypes());
                if (answered.getDeclaringClass() != ServerCliComputer.class) {
                    leaning.add(member.getName());
                }
            } catch (final NoSuchMethodException missing) {
                leaning.add(member.getName());
            }
        }
        helper.assertTrue(leaning.isEmpty(), "the machine's shell answers every member itself; it leans on " + leaning);
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void storage_findLockAndUnlockThroughTheShell(final GameTestHelper helper) {
        final Fleet fleet = wire(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final List<String> found = fullShell(helper, fleet.lab(), "interac where minecraft:oak_log");
                    helper.assertTrue(says(found, "640"), "it names where the 640 logs are; got " + found);

                    final List<String> locked = fullShell(helper, fleet.lab(), "interac lock minecraft:oak_log");
                    helper.assertTrue(says(locked, "LOCK held") && says(locked, "Oak Log"),
                            "lock holds the logs; got " + locked);
                    final List<String> held = fullShell(helper, fleet.lab(), "interac locks");
                    helper.assertTrue(says(held, "Oak Log"), "locks lists them; got " + held);

                    final List<String> released = fullShell(helper, fleet.lab(), "interac unlock minecraft:oak_log");
                    helper.assertTrue(says(released, "UNLOCK released"), "unlock lets them go; got " + released);
                    final List<String> none = fullShell(helper, fleet.lab(), "interac locks");
                    helper.assertTrue(says(none, "no items are locked"), "and nothing is held after; got " + none);
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void machine_netProgramsAndDevicesDescribeIt(final GameTestHelper helper) {
        final Fleet fleet = wire(helper);
        // A monitor against the lab computer, which links to it as a peripheral.
        TestWorldBuilder.forGameTest(helper).placeMonitor(new BlockPos(6, 2, 2), Direction.EAST);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final List<String> net = fullShell(helper, fleet.lab(), "net");
                    helper.assertTrue(says(net, "mainframe") && says(net, "present") && says(net, "servers"),
                            "net summarises the network with its Mainframe; got " + net);
                    final List<String> programs = fullShell(helper, fleet.lab(), "programs");
                    helper.assertTrue(says(programs, "cmd"), "programs lists what the system ships; got " + programs);
                })
                .thenWaitUntil(() -> helper.assertTrue(says(fullShell(helper, fleet.lab(), "devices"), " @ "),
                        "devices lists the linked monitor"))
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void services_iqlEngineAndMirrorAnswerThroughTheShell(final GameTestHelper helper) {
        final Fleet fleet = wire(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    // The engine comes with the Mainframe; the Mirror Server is any computer's.
                    TestMirrors.whole(fleet.desk());

                    final List<String> elsewhere = fullShell(helper, fleet.lab(), "iqlengine status");
                    // The lab runs Frames, whose cmd says the word is not recognized, as the real one does.
                    helper.assertTrue(says(elsewhere, "is not recognized as an internal or external command"),
                            "a service of the network is worked from the machine that runs it; got " + elsewhere);

                    final List<String> status = fullShell(helper, fleet.mainframe(), "iqlengine status");
                    helper.assertTrue(says(status, "Midsoft IQL Server: running"), "the engine runs; got " + status);
                    final List<String> stopped = fullShell(helper, fleet.mainframe(), "iqlengine stop");
                    helper.assertTrue(says(stopped, "Midsoft IQL Server stopped"), "it stops; got " + stopped);
                    final List<String> started = fullShell(helper, fleet.mainframe(), "iqlengine start");
                    helper.assertTrue(says(started, "Midsoft IQL Server started"), "and starts again; got " + started);

                    final List<String> services = fullShell(helper, fleet.mainframe(), "services");
                    helper.assertTrue(says(services, "Midsoft IQL Server") && says(services, "running")
                                    && says(services, "Mirror") && says(services, "serving"),
                            "services lists both with their state; got " + services);
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void remote_sshListsTheOtherMachinesAndHostnameIsTheName(final GameTestHelper helper) {
        final Fleet fleet = wire(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final List<String> hosts = fullShell(helper, fleet.lab(), "ssh");
                    helper.assertTrue(says(hosts, "Reachable hosts:") && says(hosts, "desk"),
                            "ssh with no host lists the other machines; got " + hosts);
                    final String hostname = new ServerCliComputer(fleet.lab(), helper.getLevel()).hostname();
                    helper.assertTrue("lab".equals(hostname), "the hostname is the one set in its system; got "
                            + hostname);
                })
                .thenSucceed();
    }

    /**
     * Off a network the package manager is still the system's: it says it cannot reach the Mirror, where the prompt
     * used to answer that it found no such command.
     */
    @GameTest(template = ARENA)
    public static void packages_pckmgrOffANetworkSaysItCannotReachTheMirror(final GameTestHelper helper) {
        final PersonalComputerBlockEntity alone = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(new BlockPos(2, 2, 2));
        final List<String> install = fullShell(helper, alone, "pckmgr install screenfetch");
        helper.assertTrue(says(install, "could not resolve mirror://") && !says(install, "not found"),
                "pckmgr answers, and says why it cannot install; got " + install);
        helper.succeed();
    }

    /**
     * A program with a window of its own opens beside the terminal by its command, on a desktop that shows it; with no
     * desktop the prompt says there is none, and one the machine lacks stays a word it does not know.
     */
    @GameTest(template = ARENA)
    public static void programs_openTheirWindowByTheirCommandOnADesktop(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(
                new BlockPos(2, 2, 2), ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "ubuntu"));
        final ServerCliComputer cli = new ServerCliComputer(pc, helper.getLevel());
        final CliShell shell = CliCommands.shellFor(cli, 80);
        pc.console().install("jsc:minesweeper");
        final CliShell.Response bare = shell.run("mines", cli);
        helper.assertTrue(bare.handOver() == null && bare.lines().stream()
                        .anyMatch(line -> line.text().contains("cannot open display")),
                "with no desktop nothing opens; got " + bare.lines());
        pc.console().install("jsc:gnome");
        final CliShell.HandOver opened = shell.run("mines", cli).handOver();
        helper.assertTrue(opened != null && CliShell.HandOver.WINDOW.equals(opened.editor())
                && "minesweeper".equals(opened.path()), "on a desktop its window opens; got " + opened);
        final CliShell.Response unknown = shell.run("exposure", cli);
        helper.assertTrue(unknown.handOver() == null, "a program that is not there opens nothing");
        helper.succeed();
    }

    /** Each family of Linux has its own names for the services of the scheduled lines and of ssh. */
    @GameTest(template = ARENA)
    public static void systemctl_namesTheServicesAsTheDistributionDoes(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final Map<String, List<String>> names = Map.of("ubuntu", List.of("cron.service", "ssh.service"), "fedora",
                List.of("crond.service", "sshd.service"), "cachyos", List.of("cronie.service", "sshd.service"),
                "nixos", List.of("cron.service", "sshd.service"));
        // A Mainframe is machine enough for each of them, the newest too.
        final Map<String, MainframeBlockEntity> machines = new HashMap<>();
        for (final String system : names.keySet()) {
            machines.put(system, world.placeMainframeWithSystem(new BlockPos(1 + 2 * machines.size(), 2, 2),
                    ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, system)));
        }
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> names.forEach((system, units) -> {
                    final ServerCliComputer cli = new ServerCliComputer(machines.get(system), helper.getLevel());
                    final String said = text(CliCommands.shellFor(cli, 80).run("systemctl", cli));
                    helper.assertTrue(units.stream().allMatch(said::contains),
                            system + " lists " + units + "; got " + said);
                }))
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void packages_pckmgrUpdateAnswersThroughTheMirror(final GameTestHelper helper) {
        final Fleet fleet = wire(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    TestMirrors.whole(fleet.desk());
                    final List<String> updated = fullShell(helper, fleet.lab(), "pckmgr update");
                    helper.assertTrue(!says(updated, "could not resolve")
                                    && (says(updated, "up to date") || says(updated, "Updated")),
                            "pckmgr update reaches the Mirror and reports; got " + updated);
                })
                .thenSucceed();
    }

    /**
     * The version of the language lives in the compiler's package: a machine whose sgsc is still 1.0 knows Σ# 1 and
     * is refused what came in 2, and an upgrade through the Mirror brings the compiler, and with it the language, up.
     */
    @GameTest(template = ARENA)
    public static void packages_upgradeBringsTheCompilerUpToTheNewerLanguage(final GameTestHelper helper) {
        final Fleet fleet = wire(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    fleet.lab().console().install(SigmaCommands.COMPILER);
                    fleet.lab().console().setInstalledVersion(SigmaCommands.COMPILER, "1.0");
                    new ServerCliComputer(fleet.lab(), helper.getLevel()).writeFile("Beeper.sgs", BEEPER);
                    final List<String> old = fullShell(helper, fleet.lab(), "sgsc Beeper.sgs");
                    helper.assertTrue(says(old, "Σ# Compiler 1.0") && says(old, "'Sound' needs Σ# 2"),
                            "an sgsc of 1.0 knows Σ# 1; got " + old);
                    TestMirrors.whole(fleet.desk());
                    final String newest = ProgramVersions.of(SigmaCommands.COMPILER);
                    final List<String> upgraded = fullShell(helper, fleet.lab(), "pckmgr upgrade");
                    helper.assertTrue(says(upgraded, "Setting up sgsc (" + newest + ")"),
                            "the upgrade brings the compiler to " + newest + "; got " + upgraded);
                    final List<String> built = fullShell(helper, fleet.lab(), "sgsc Beeper.sgs");
                    helper.assertTrue(says(built, "Σ# Compiler " + newest) && says(built, "wrote Beeper.asm"),
                            "and the program builds with the newer language; got " + built);
                })
                .thenSucceed();
    }

    /** The upgrade verb of a distribution's own manager does the same, where its update verb only reads the lists. */
    @GameTest(template = ARENA)
    public static void packages_aptUpgradeBringsPackagesUpAndAptUpdateOnlyReads(final GameTestHelper helper) {
        final Fleet fleet = wire(helper);
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        world.setBlock(new BlockPos(4, 2, 4), ComputingModule.ETHERNET_CABLE);
        final PersonalComputerBlockEntity linux = world.placeRunningPersonalComputer(new BlockPos(5, 2, 4),
                ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "ubuntu"));
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    TestMirrors.whole(fleet.desk());
                    linux.console().install(SigmaCommands.COMPILER);
                    linux.console().setInstalledVersion(SigmaCommands.COMPILER, "1.0");
                    final ServerCliComputer cli = new ServerCliComputer(linux, helper.getLevel());
                    final CliShell posix = CliCommands.shellFor(cli, 80);
                    posix.run("apt update", cli);
                    helper.assertTrue("1.0".equals(linux.console().installedVersion(SigmaCommands.COMPILER)),
                            "apt update reads the lists and installs nothing");
                    final List<CliLine> upgraded = posix.run("apt upgrade", cli).lines();
                    helper.assertTrue(ProgramVersions.of(SigmaCommands.COMPILER)
                                    .equals(linux.console().installedVersion(SigmaCommands.COMPILER)),
                            "apt upgrade brings sgsc up; got " + upgraded.stream().map(CliLine::text).toList());
                })
                .thenSucceed();
    }

    /**
     * What a machine prints fits the glass it was told it is writing for.
     *
     * <p>A terminal window on a desktop is narrower than a monitor, and it tells the machine so. A listing
     * laid out for a monitor and read in such a window folds every line in half, which is what a directory
     * listing looked like until the width travelled with the line. So each of these is asked for on a narrow
     * glass and has to come back fitting it.
     */
    @GameTest(template = ARENA)
    public static void aListing_fitsTheGlassItWasWrittenFor(final GameTestHelper helper) {
        final Fleet fleet = wire(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    for (final String command : new String[] {"dir", "dir C:\\", "mem", "tasklist", "tree"}) {
                        narrow(helper, fleet.lab(), command);
                    }
                })
                .thenSucceed();
    }

    /** The same for the other family, whose listings are its own. */
    @GameTest(template = ARENA)
    public static void aListing_fitsTheGlassOnTheOtherFamilyToo(final GameTestHelper helper) {
        final Fleet fleet = wire(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    fleet.desk().installOs(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "debian"));
                    for (final String command : new String[] {"ls -l", "ls -l /", "df", "ps"}) {
                        narrow(helper, fleet.desk(), command);
                    }
                })
                .thenSucceed();
    }

    /** How wide a terminal window on a desktop is, which is narrower than a monitor and the case that broke. */
    private static final int NARROW = 52;

    /** Runs a command on a narrow glass and fails on the first line that runs past it. */
    private static void narrow(final GameTestHelper helper, final IComputerTerminalHost on,
                               final String command) {
        final ServerCliComputer computer = new ServerCliComputer(on, helper.getLevel());
        for (final CliLine line : CliCommands.newShell(NARROW).run(command, computer).lines()) {
            helper.assertTrue(line.text().length() <= NARROW,
                    "'" + command + "' wrote " + line.text().length() + " columns onto a glass of "
                            + NARROW + ": [" + line.text() + "]");
        }
    }
}
