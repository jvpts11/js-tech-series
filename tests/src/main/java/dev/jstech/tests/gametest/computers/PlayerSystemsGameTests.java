/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.block.MonitorBlock;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.machine.MachinePrograms;
import dev.jstech.computers.machine.PlayerMemory;
import dev.jstech.computers.machine.PlayerSystemBoot;
import dev.jstech.computers.machine.ProgramLauncher;
import dev.jstech.computers.machine.SchedulePolicy;
import dev.jstech.computers.mirror.MirrorDisk;
import dev.jstech.computers.mirror.MirrorRepositories;
import dev.jstech.computers.mirror.MirrorServers;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.operation.payload.FirmwareStatePayload;
import dev.jstech.computers.operation.payload.firmware.FirmwarePayloads;
import dev.jstech.computers.operation.payload.firmware.NetworkBoot;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.boot.SystemIntegrity;
import dev.jstech.computers.os.crash.CrashPage;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.os.fs.PixImage;
import dev.jstech.computers.os.fs.StoredFile;
import dev.jstech.computers.os.player.PlayerCodecs;
import dev.jstech.computers.os.player.PlayerDesktop;
import dev.jstech.computers.os.player.PlayerSystem;
import dev.jstech.computers.os.player.PlayerSystems;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.sigma.SystemFacts;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.vm.program.IProgramParent;
import dev.jstech.computers.vm.program.ProgramPriority;
import dev.jstech.core.text.Text;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.EraKit;
import dev.jstech.tests.testkit.computers.EraNetwork;
import dev.jstech.tests.testkit.computers.TerminalHand;
import dev.jstech.tests.testkit.computers.TestMirrors;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Operating systems and desktops that players write (computers/docs/design/player-systems.md): built at a prompt,
 * published to the Mirror, offered by the firmware through the network, installed and booted as process 1 with the
 * desktop they start, brought down on their own page, and run by the kernel they chose.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class PlayerSystemsGameTests {

    private static final String BENCH = "bench";
    private static final int TIMEOUT = 2_400;
    private static final int TRANSCRIPT = 1_200;
    private static final int DIAMONDS = 12;

    /** A job another computer sends to a server, which says where it ran. */
    private static final String JOB = """
            using System.IO.*;
            namespace Jobs;
            class Job {
                static void Main() {
                    Console.PrintLine("ran on the server");
                }
            }
            """;

    private static final String DESKTOP = """
            using System.OS.*;
            namespace Lantern;

            class LanternDesktop : IDesktop {
                public string Name => "lantern-desktop";
                public string Version => "1.2";
                public string Author => "Alex";
                public string Menu => "Lantern";
                public string PanelAt => "top";
                public string Frames => "flat";
                public string DesktopColour => "#241733";
                public string PanelColour => "#2E1F44";
                public string TextColour => "#F4E9D8";
                public string AccentColour => "#FFD27A";
                public string WindowColour => "#F6EEE3";
                public string TitleColour => "#FFD27A";
                public string Icons => "lantern";
                public string Wallpaper => "lantern/sky.pix";
                public string Programs => "";
            }
            """;

    private PlayerSystemsGameTests() {
    }

    /** Built at a prompt, the system and its desktop go to the Mirror, which offers the system through the network. */
    @GameTest(template = BENCH, timeoutTicks = TIMEOUT)
    public static void build_publishesTheSystemAndTheFirmwareOffersIt(final GameTestHelper helper) {
        final EraNetwork network = EraNetwork.lay(TestWorldBuilder.forGameTest(helper), EraKit.STANDARD);
        final PersonalComputerBlockEntity computer = network.computer();
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(computer.isRunning() && computer.networkUuid() != null,
                        "the computer is up on the network"))
                .thenExecute(() -> {
                    TestMirrors.whole(network.mainframe());
                    final TerminalHand hand = build(helper, computer, "1.2",
                            system("1.2", "Desktop.Start(\"lantern-desktop\");", "Kernel.Of(\"linux\")", ""));
                    final String published = hand.type("sgpack --publish lantern");
                    helper.assertTrue(published.contains("Published to the Mirror"),
                            "the system is published; got " + hand.transcript(TRANSCRIPT));
                    helper.assertTrue(TestMirrors.published(network.mainframe(), "lantern-os") != null,
                            "the Mirror keeps the system");
                    helper.assertTrue(TestMirrors.published(network.mainframe(), "lantern-desktop") != null,
                            "the Mirror keeps the desktop");
                    final NetworkBoot.Listing listing = NetworkBoot.listing(helper.getLevel(), computer);
                    helper.assertTrue(listing != null && listing.offers().stream()
                                    .anyMatch(offer -> offer.community() && offer.name().contains("Lantern OS")),
                            "the firmware offers the player's system, marked community");
                })
                .thenSucceed();
    }

    /** Published to a repository a player made, on the computer it was built on, and taken back off it. */
    @GameTest(template = BENCH, timeoutTicks = TIMEOUT)
    public static void build_publishesToAMirrorServersRepositoryAndIsTakenBackOff(final GameTestHelper helper) {
        final EraNetwork network = EraNetwork.lay(TestWorldBuilder.forGameTest(helper), EraKit.STANDARD);
        final PersonalComputerBlockEntity computer = network.computer();
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(computer.isRunning() && computer.networkUuid() != null,
                        "the computer is up on the network"))
                .thenExecute(() -> {
                    computer.console().install(MirrorServers.PROGRAM.toString());
                    helper.assertTrue(MirrorDisk.makePlayer(new ServerCliComputer(computer, helper.getLevel()),
                            MirrorRepositories.player("alex"), MirrorDisk.Release.OPEN), "a repository to publish to");
                    final TerminalHand hand = build(helper, computer, "1.9",
                            system("1.9", "Desktop.Start(\"lantern-desktop\");", "Kernel.Of(\"linux\")", ""));
                    final String published = hand.type("sgpack --publish lantern");
                    helper.assertTrue(published.contains("Published to the Mirror"),
                            "the system is published; got " + hand.transcript(TRANSCRIPT));
                    helper.assertTrue(offersLantern(helper, computer),
                            "the firmware offers the system the repository keeps");
                    hand.type("sgpack unpublish lantern-os");
                    helper.assertTrue(!offersLantern(helper, computer), "taken back off, it is offered no more; got "
                            + hand.transcript(TRANSCRIPT));
                })
                .thenSucceed();
    }

    /** With no Mirror on the network, the Legacy firmware still has its entry and says no Mirror answered. */
    @GameTest(template = BENCH, timeoutTicks = TIMEOUT)
    public static void networkBoot_findsNoMirrorWhereNoneServes(final GameTestHelper helper) {
        final EraNetwork network = EraNetwork.lay(TestWorldBuilder.forGameTest(helper), EraKit.LEGACY);
        final PersonalComputerBlockEntity computer = network.computer();
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(computer.isRunning() && computer.networkUuid() != null,
                        "the computer is up on the network"))
                .thenExecute(() -> {
                    final FirmwareStatePayload state = FirmwarePayloads.buildFirmwareState(helper.getLevel(),
                            computer, IHostAddress.of(computer.getBlockPos()));
                    helper.assertTrue(state.network() != null && state.network().label().english()
                            .contains("PXE"), "the Legacy firmware has Network (PXE)");
                    helper.assertTrue(NetworkBoot.listing(helper.getLevel(), computer) == null,
                            "no Mirror answers on a network whose Mainframe serves none");
                })
                .thenSucceed();
    }

    /** A guided installer booted from the Mirror comes up at once, as from a medium, with no self-test before it. */
    @GameTest(template = BENCH, timeoutTicks = TIMEOUT)
    public static void networkBoot_guidedInstallerComesUpAtOnce(final GameTestHelper helper) {
        final EraNetwork network = EraNetwork.lay(TestWorldBuilder.forGameTest(helper), EraKit.STANDARD);
        final PersonalComputerBlockEntity computer = network.computer();
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(computer.isRunning() && computer.networkUuid() != null,
                        "the computer is up on the network"))
                .thenExecute(() -> {
                    TestMirrors.whole(network.mainframe());
                    // At the firmware's setup, as a player choosing the network is: its self-test behind it.
                    computer.setNeedsPost(false);
                    final Text failure = NetworkBoot.boot(helper.getLevel(), computer, "jsc:fedora");
                    helper.assertTrue(failure == null, "the Mirror boots Fedora's installer; got "
                            + (failure == null ? "" : failure.english()));
                    helper.assertTrue(!computer.needsPost(), "no self-test stands before the installer");
                    helper.assertTrue(computer.installer() != null && computer.installing() != null,
                            "the installer and its copy are the machine's at once");
                })
                .thenSucceed();
    }

    /** Installed and started, the system runs as process 1, comes up, and brings the desktop it starts. */
    @GameTest(template = BENCH, timeoutTicks = TIMEOUT)
    public static void system_bootsAsProcessOneWithItsDesktop(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final EraNetwork network = EraNetwork.lay(world, EraKit.STANDARD);
        final PersonalComputerBlockEntity second = EraNetwork.secondComputer(world, EraKit.STANDARD);
        final PersonalComputerBlockEntity computer = network.computer();
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(computer.isRunning() && second.isRunning(),
                        "both computers are up"))
                .thenExecute(() -> install(helper, computer, second, "1.3",
                        system("1.3", "Desktop.Start(\"lantern-desktop\");", "Kernel.Of(\"linux\")", "")))
                .thenWaitUntil(() -> helper.assertTrue(second.isRunning() && second.systemRun() != null
                        && second.systemRun().done(), "the player's system comes up"))
                // Its boot starts the desktop after it says it is up, as Lantern OS does.
                .thenWaitUntil(() -> helper.assertTrue(
                        PlayerDesktop.idOf("lantern-desktop").equals(second.bootedDesktopId()),
                        "the desktop it started comes up; got " + second.bootedDesktopId() + ", " + state(second)))
                .thenExecute(() -> {
                    helper.assertTrue(second.programs() != null
                                    && second.programs().byId(MachinePrograms.SYSTEM_PID) != null,
                            "the system runs as process 1");
                    helper.assertTrue(second.console().communityProgram("lantern-desktop") != null,
                            "the system brought its desktop as a package");
                })
                .thenSucceed();
    }

    /** A system that halts brings the machine down on its own page, with the restart it asked for. */
    @GameTest(template = BENCH, timeoutTicks = TIMEOUT)
    public static void system_goesDownOnItsOwnPage(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final EraNetwork network = EraNetwork.lay(world, EraKit.STANDARD);
        final PersonalComputerBlockEntity second = EraNetwork.secondComputer(world, EraKit.STANDARD);
        final PersonalComputerBlockEntity computer = network.computer();
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(computer.isRunning() && second.isRunning(),
                        "both computers are up"))
                .thenExecute(() -> install(helper, computer, second, "1.4", system("1.4",
                        "Panic.RebootAfter(20); Panic.Halt(\"The lantern went out.\");", "Kernel.Of(\"linux\")", "")))
                .thenWaitUntil(() -> helper.assertTrue(second.crashPage() != null, "the system goes down"))
                .thenExecute(() -> {
                    final CrashPage page = second.crashPage();
                    helper.assertTrue(page.player() != null, "the page is the system's own");
                    helper.assertTrue(page.player().message().contains("The lantern went out."),
                            "with its message; got " + page.player().message() + " " + page.player().trace());
                    helper.assertValueEqual(page.player().rebootSeconds(), 20, "the restart it asked for");
                })
                .thenSucceed();
    }

    /** A kernel of its own schedules in turn as it chose, and its OnOutOfMemory refuses what it refuses. */
    @GameTest(template = BENCH, timeoutTicks = TIMEOUT)
    public static void ownKernel_schedulesAndRefusesAsItChose(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final EraNetwork network = EraNetwork.lay(world, EraKit.STANDARD);
        final PersonalComputerBlockEntity second = EraNetwork.secondComputer(world, EraKit.STANDARD);
        final PersonalComputerBlockEntity computer = network.computer();
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(computer.isRunning() && second.isRunning(),
                        "both computers are up"))
                .thenExecute(() -> install(helper, computer, second, "1.5", system("1.5", "",
                        "Kernel.Own().Scheduler(\"cooperative\").MemoryRule(\"end\")",
                        "public int OnOutOfMemory(string asker, int mb) { return Memory.Refuse; }")))
                .thenWaitUntil(() -> helper.assertTrue(second.isRunning() && second.systemRun() != null
                        && second.systemRun().done(), "the player's system comes up; " + state(second)))
                .thenExecute(() -> {
                    helper.assertValueEqual(PlayerSystemBoot.policy(second).kind(),
                            SchedulePolicy.Kind.COOPERATIVE, "the scheduler it chose");
                    helper.assertValueEqual(PlayerMemory.rule(second), "end", "the memory rule it chose");
                    helper.assertValueEqual(PlayerMemory.whenShort(second, "big", 1_000_000, "end"),
                            PlayerMemory.Verdict.REFUSED, "its OnOutOfMemory refuses");
                })
                .thenSucceed();
    }

    /**
     * A server in a rack runs a system a player wrote as its process 1, as a computer does: its drives still keep the
     * network's items, and a program another computer starts on it runs there. Once, a rack's servers ran the mod's
     * own systems only, and another computer could start nothing on one.
     */
    @GameTest(template = BENCH, timeoutTicks = TIMEOUT)
    public static void rackServer_runsAPlayersSystemKeepsItemsAndRunsWhatIsSentToIt(final GameTestHelper helper) {
        final EraNetwork network = EraNetwork.lay(TestWorldBuilder.forGameTest(helper), EraKit.STANDARD);
        final PersonalComputerBlockEntity computer = network.computer();
        final ServerRackBlockEntity rack = network.rack();
        final IOsHost server = rack.unitHost(rack.shownRow());
        final int[] job = new int[1];
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(computer.isRunning() && server.isRunning()
                        && computer.networkUuid() != null, "the computer and the server are up on the network"))
                .thenExecute(() -> {
                    final TerminalHand hand = build(helper, computer, "1.7", system("1.7", "", "Kernel.Own()", ""));
                    DiskFilesystem.write(computer.systemDisk(), "job.sgs", FileType.SGS, JOB, Long.MAX_VALUE,
                            FilesystemKind.HIERARCHICAL);
                    final String compiled = hand.type("sgsc job.sgs");
                    helper.assertTrue(compiled.contains("wrote"), "the job compiles; got " + compiled);
                    server.setPowered(false);
                    server.formatDisk(0);
                    helper.assertTrue(server.installOs(idOf("1.7")), "the player's system installs on the server");
                    server.setPowered(true);
                })
                .thenWaitUntil(() -> helper.assertTrue(server.isRunning() && server.systemRun() != null
                        && server.systemRun().done(), "the player's system comes up on the server"))
                .thenExecute(() -> {
                    helper.assertTrue(server.programs() != null
                            && server.programs().byId(MachinePrograms.SYSTEM_PID) != null,
                            "the system runs as the server's process 1; halted '" + server.systemRun().halted()
                                    + "' " + server.systemRun().trace() + ", page " + server.crashPage());
                    final NetworkStorage storage = NetworkStorage.of(helper.getLevel(), computer.networkUuid());
                    helper.assertValueEqual(storage.insert(StorageKey.of(Items.DIAMOND), DIAMONDS), (long) DIAMONDS,
                            "the server's drives take the network's items");
                    helper.assertValueEqual(storage.count(Items.DIAMOND), (long) DIAMONDS, "and keep them");
                    final ServerCliComputer onServer = new ServerCliComputer(rack, helper.getLevel());
                    final String listing = new ServerCliComputer(computer, helper.getLevel()).readFile("/job.asm")
                            .message().english();
                    helper.assertTrue(onServer.writeFile("/job.asm", listing).ok(), "the job is on the server");
                    final ProgramLauncher.Launch launch = computer.services().remotes().start(onServer, "/job.asm",
                            List.of(), IProgramParent.NONE, ProgramPriority.MEDIUM);
                    helper.assertTrue(launch != null && launch.ok(), "the computer starts the job on the server; got "
                            + (launch == null ? "nothing" : launch.message()));
                    job[0] = launch.id();
                })
                .thenWaitUntil(() -> {
                    final var started = server.programs().byId(job[0]);
                    helper.assertTrue(started != null && started.process().console().contains("ran on the server"),
                            "the job runs on the server; "
                                    + (started == null ? "gone" : started.process().console()));
                })
                .thenSucceed();
    }

    /*
     * A system of Alex's, Lantern OS at {@code version}, whose boot does {@code boot} on {@code kernel}, with
     * {@code more} in its class. Each test builds a version of its own, since the world keeps one system per version
     * and the tests run side by side.
     */
    private static String system(final String version, final String boot, final String kernel, final String more) {
        return """
                using System.OS.*;
                namespace Lantern;

                class LanternOs : ISystem {
                    public string Name => "Lantern OS";
                    public string Version => "%s";
                    public string Author => "Alex";
                    public Era Era => Era.Standard;
                    public Isa Isa => Isa.X86_64;
                    public int MemoryMb => 48;
                    public Kernel Kernel => %s;

                    public void OnBoot() {
                        Boot.Line("Lighting the lantern...");
                        Boot.Progress(100);
                        Boot.Done();
                        %s
                    }
                    public void OnTick() { }
                    public void OnInput(InputEvent e) { }
                    public void OnShutdown() { }
                    %s
                }
                """.formatted(version, kernel, boot, more);
    }

    /* Whether the firmware of {@code computer} offers Lantern OS through the network, as a player's. */
    private static boolean offersLantern(final GameTestHelper helper, final PersonalComputerBlockEntity computer) {
        final NetworkBoot.Listing listing = NetworkBoot.listing(helper.getLevel(), computer);
        return listing != null && listing.offers().stream()
                .anyMatch(offer -> offer.community() && offer.name().contains("Lantern OS"));
    }

    /* How a machine running a player's system stands, for a failure to say. */
    private static String state(final PersonalComputerBlockEntity machine) {
        final CrashPage page = machine.crashPage();
        final MachinePrograms programs = machine.programs();
        final String system = programs == null || programs.byId(MachinePrograms.SYSTEM_PID) == null ? "no process 1"
                : "process 1 " + programs.byId(MachinePrograms.SYSTEM_PID).process().state() + " "
                        + programs.byId(MachinePrograms.SYSTEM_PID).process().message();
        final String page1 = page == null ? "none" : page.player() == null ? String.valueOf(page.style())
                : page.player().message() + " " + page.player().trace();
        return "running " + machine.isRunning() + " at " + MonitorBlock.entryFor(machine, false) + " (integrity "
                + SystemIntegrity.check(machine).state() + "), " + system + ", os " + machine.installedOsId()
                + ", page " + page1;
    }

    /* Writes the system and its desktop into "lantern" on the computer, and builds both at its prompt. */
    private static TerminalHand build(final GameTestHelper helper, final PersonalComputerBlockEntity computer,
                                      final String version, final String system) {
        for (final String id : new String[] {"sgsc", "sigma"}) {
            computer.console().install(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, id).toString());
        }
        final FilesystemKind kind = FilesystemKind.HIERARCHICAL;
        DiskFilesystem.write(computer.systemDisk(), "lantern/LanternOs.sgs", FileType.SGS, system, Long.MAX_VALUE,
                kind);
        DiskFilesystem.write(computer.systemDisk(), "lantern/LanternDesktop.sgs", FileType.SGS, DESKTOP,
                Long.MAX_VALUE, kind);
        DiskFilesystem.write(computer.systemDisk(), "lantern/sky.pix", FileType.PIX, new PixImage(1, 1).encode(),
                Long.MAX_VALUE, kind);
        final TerminalHand hand = new TerminalHand(computer, helper.getLevel());
        hand.type("cd \\");
        hand.type("cd /");
        final String built = hand.type("sigma build --os lantern");
        helper.assertTrue(built.contains("Lantern OS " + version + " by Alex"), "the system builds; got "
                + hand.transcript(TRANSCRIPT));
        final String desktop = hand.type("sigma build --desktop lantern-desktop");
        helper.assertTrue(desktop.contains("lantern-desktop 1.2"), "the desktop builds; got "
                + hand.transcript(TRANSCRIPT));
        helper.assertTrue(PlayerSystems.withFiles(idOf(version)) != null, "the world keeps the system");
        return hand;
    }

    /* Builds the system on {@code computer} and installs it on {@code target}, which starts on it. */
    private static void install(final GameTestHelper helper, final PersonalComputerBlockEntity computer,
                                final PersonalComputerBlockEntity target, final String version,
                                final String system) {
        build(helper, computer, version, system);
        target.togglePower();
        target.formatDisk(0);
        helper.assertTrue(target.installOs(idOf(version)), "the player's system installs");
        target.togglePower();
    }

    /** Two systems whose long names begin alike are two systems; a short name keeps the id it always had. */
    @GameTest(template = "empty")
    public static void idOf_tellsApartLongNamesThatBeginAlike(final GameTestHelper helper) {
        final String alike = "The Long Running Operating System ";
        final ResourceLocation one = PlayerSystem.idOf(facts(alike + "One", "1.0"));
        final ResourceLocation two = PlayerSystem.idOf(facts(alike + "Two", "1.0"));
        helper.assertFalse(one.equals(two), "two long names that begin alike get two ids; both " + one);
        helper.assertTrue(one.equals(PlayerSystem.idOf(facts(alike + "One", "1.0"))),
                "a system built again keeps its id");
        helper.assertTrue(PlayerSystem.idOf(facts("Lantern OS", "1.0")).equals(idOf("1.0")),
                "and a short name keeps the id it always had");
        helper.succeed();
    }

    /**
     * A file of box drawing as long as a file may be is more than a save's string holds, and the world keeps the
     * system all the same, every letter of it.
     */
    @GameTest(template = "empty")
    public static void system_keepsAFileLongerThanASavesString(final GameTestHelper helper) {
        final String art = "█".repeat(StoredFile.MOST_CHARS);
        final SystemFacts facts = facts("Lantern OS", "1.0");
        final PlayerSystem system = new PlayerSystem(PlayerSystem.idOf(facts), facts, "lantern",
                Map.of("wallpaper.txt", art));
        final Tag saved = PlayerCodecs.SYSTEM.encodeStart(NbtOps.INSTANCE, system).getOrThrow();
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try {
            NbtIo.write((CompoundTag) saved, new DataOutputStream(bytes));
        } catch (final IOException failed) {
            throw new IllegalStateException("the system does not write to a save: " + failed.getMessage(), failed);
        }
        final PlayerSystem back = PlayerCodecs.SYSTEM.parse(NbtOps.INSTANCE, saved).getOrThrow();
        helper.assertTrue(art.equals(back.files().get("wallpaper.txt")), "and reads back whole");
        helper.succeed();
    }

    /* What Alex says of a system called {@code name} at {@code version}, all the id is made from. */
    private static SystemFacts facts(final String name, final String version) {
        return new SystemFacts(name, version, "Alex", "Standard", "x86", 64, SystemFacts.Kernel.OWN, List.of());
    }

    /* The id the world keeps Alex's Lantern OS at that version under. */
    private static ResourceLocation idOf(final String version) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "player/alex/lantern-os/" + version);
    }
}
