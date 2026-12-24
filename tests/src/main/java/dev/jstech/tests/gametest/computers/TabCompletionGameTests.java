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
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.QuinceItems;
import dev.jstech.computers.api.shell.IShellCall;
import dev.jstech.computers.api.shell.IShellCommand;
import dev.jstech.computers.api.shell.IShellTyping;
import dev.jstech.computers.api.shell.ShellManual;
import dev.jstech.computers.blockentity.ComputerHardwareLayout;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.menu.DesktopMenu;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.operation.payload.program.CompleteLinePayload;
import dev.jstech.computers.operation.payload.program.LineChoicePayloads;
import dev.jstech.computers.operation.payload.program.LineChoicesPayload;
import dev.jstech.computers.os.virt.Zones;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.AddonShellCommand;
import dev.jstech.computers.program.cli.CliCommands;
import dev.jstech.computers.program.cli.CliShell;
import dev.jstech.computers.program.cli.CommandScope;
import dev.jstech.computers.program.cli.ICliCommand;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.program.cli.SigmaCommands;
import dev.jstech.computers.program.cli.SshTerminal;
import dev.jstech.computers.program.cli.tab.LineChoice;
import dev.jstech.computers.program.cli.tab.LineChoices;
import dev.jstech.computers.program.cli.tab.LineCompleter;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.network.payload.IPayloadGate;
import dev.jstech.core.text.Text;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.EraParts;
import dev.jstech.tests.testkit.computers.TerminalAt;
import dev.jstech.tests.testkit.computers.TestFetchCommand;
import dev.jstech.tests.testkit.computers.TestMirrors;
import dev.jstech.tests.testkit.computers.TestShell;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import io.netty.buffer.Unpooled;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * What Tab offers at a machine's prompt, asked as a terminal's question is: the folders, commands, packages and hosts
 * the machine has, written its own system's way, and never something the line would then be refused for.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class TabCompletionGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 10;
    private static final BlockPos MAINFRAME = new BlockPos(1, 2, 2);
    private static final BlockPos FIRST = new BlockPos(5, 2, 2);
    private static final BlockPos SECOND = new BlockPos(5, 2, 3);
    private static final BlockPos MONITOR = new BlockPos(6, 2, 2);
    /* One folder and one file, whose names begin alike, so what a word takes tells them apart. */
    private static final String FOLDER = "tabfolder";
    private static final String FILE = "tabnotes.txt";
    private static final String ZONE = "web";

    private TabCompletionGameTests() {
    }

    /** After cd come the folders and only the folders, and the line it makes goes there, on every kind of system. */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void cd_offersTheFoldersThereAndOnlyThem(final GameTestHelper helper) {
        final MainframeBlockEntity dos = mainframe(helper, new BlockPos(2, 2, 2), "mc_dos");
        final MainframeBlockEntity linux = mainframe(helper, new BlockPos(6, 2, 2), "debian");
        final MainframeBlockEntity bsd = mainframe(helper, new BlockPos(10, 2, 2), "freebsd");
        final PersonalComputerBlockEntity frames = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(new BlockPos(2, 2, 6), rl("frames_xp"));
        final PersonalComputerBlockEntity quince = quince(helper, new BlockPos(6, 2, 6));
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    assertFolders(helper, "MC-DOS", dos, "type", '\\', false);
                    assertFolders(helper, "Frames", frames, "type", '\\', false);
                    assertFolders(helper, "Linux", linux, "cat", '/', true);
                    assertFolders(helper, "FreeBSD", bsd, "cat", '/', true);
                    assertFolders(helper, "Quince OS X", quince, "cat", '/', true);
                    // Capitals and small letters are the same where the system's disks hold them to be, and only there.
                    helper.assertTrue(words(helper, frames, "cd TABF").equals(List.of(FOLDER + "\\")),
                            "Frames finds the folder in capitals");
                    helper.assertTrue(words(helper, linux, "cd TABF").isEmpty(), "Linux does not");
                })
                .thenSucceed();
    }

    /** The first word is a command of this computer: each one offered runs here, and another system's is not there. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void firstWord_offersWhatThisMachineRunsAndNothingElse(final GameTestHelper helper) {
        final MainframeBlockEntity linux = mainframe(helper, new BlockPos(2, 2, 2), "debian");
        final MainframeBlockEntity bsd = mainframe(helper, new BlockPos(6, 2, 2), "freebsd");
        final MainframeBlockEntity dos = mainframe(helper, new BlockPos(10, 2, 2), "mc_dos");
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    for (final MainframeBlockEntity machine : List.of(linux, bsd, dos)) {
                        final ServerCliComputer cli = new ServerCliComputer(machine, helper.getLevel());
                        final CliShell shell = CliCommands.shellFor(cli, TestShell.WIDTH);
                        for (final String word : words(helper, machine, "")) {
                            final ICliCommand command = shell.find(word, cli);
                            helper.assertTrue(command != null && command.available(cli), word + " runs here");
                        }
                    }
                    helper.assertTrue(words(helper, linux, "ap").contains("apt"), "Debian has apt");
                    helper.assertFalse(words(helper, bsd, "ap").contains("apt"), "FreeBSD has not");
                    helper.assertTrue(words(helper, bsd, "pk").contains("pkg"), "but it has pkg");
                    helper.assertTrue(words(helper, dos, "di").contains("dir"), "and MC-DOS its own");
                    helper.assertTrue(words(helper, linux, "ls | gr").contains("grep"), "after a pipe too");
                })
                .thenSucceed();
    }

    /** A package manager is offered the Mirror's packages to bring in and this computer's to take away. */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void packages_areTheMirrorsToInstallAndTheMachinesToRemove(final GameTestHelper helper) {
        final Pair pair = pair(helper, "ubuntu", "ubuntu");
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    TestMirrors.whole(pair.far());
                    pair.near().console().install(SigmaCommands.COMPILER);
                    final ServerCliComputer cli = new ServerCliComputer(pair.near(), helper.getLevel());
                    final List<String> served = cli.packagesAvailable().stream().map(ICliComputer.PackageInfo::name)
                            .toList();
                    final List<String> toInstall = words(helper, pair.near(), "apt install ");
                    helper.assertTrue(!toInstall.isEmpty() && served.containsAll(toInstall),
                            "apt install takes what the Mirror serves; got " + toInstall);
                    final List<String> had = cli.packagesInstalled().stream()
                            .filter(ICliComputer.PackageInfo::installed).map(ICliComputer.PackageInfo::name).toList();
                    final List<String> toRemove = words(helper, pair.near(), "sudo apt remove ");
                    helper.assertTrue(!toRemove.isEmpty() && had.containsAll(toRemove),
                            "apt remove takes what is installed, after sudo too; got " + toRemove);
                })
                .thenSucceed();
    }

    /**
     * After ssh comes the name of the other computer, and with a session open to it the files are its own; the word
     * that ends the session is finished as well.
     */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void ssh_offersTheOtherComputerAndASessionItsFiles(final GameTestHelper helper) {
        final Pair pair = pair(helper, "frames_xp", "ubuntu");
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    pair.near().console().setChosenHostname("near");
                    pair.far().console().setChosenHostname("far");
                    helper.assertTrue(words(helper, pair.near(), "ssh fa").equals(List.of("far")),
                            "ssh goes on to the other computer; got " + words(helper, pair.near(), "ssh fa"));
                    helper.assertFalse(words(helper, pair.near(), "ssh ").contains("near"), "and never to itself");

                    final ServerCliComputer here = new ServerCliComputer(pair.near(), helper.getLevel());
                    final ServerCliComputer there = new ServerCliComputer(pair.far(), helper.getLevel());
                    helper.assertTrue(here.makeDir("tabnear").ok() && there.makeDir("tabfar").ok(),
                            "each has a folder of its own");
                    helper.assertTrue(here.sshConnect("far").ok(), "ssh connects");
                    helper.assertTrue(words(helper, pair.near(), "cd tab").equals(List.of("tabfar/")),
                            "the session's folders are the far computer's, written its way; got "
                                    + words(helper, pair.near(), "cd tab"));
                    helper.assertTrue(words(helper, pair.near(), "exi").contains("exit"), "exit is finished there");
                    here.sshDisconnect();
                    helper.assertTrue(words(helper, pair.near(), "cd tab").equals(List.of("tabnear\\")),
                            "with the session closed they are this computer's again");
                })
                .thenSucceed();
    }

    /** A zone's shell is a computer of its own to Tab: its files, and not those of the machine it runs in. */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void zone_offersItsOwnFiles(final GameTestHelper helper) {
        final PersonalComputerBlockEntity machine = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(new BlockPos(3, 2, 2), rl("solarix_10"));
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    for (final Zones.Verb verb : new Zones.Verb[] {Zones.Verb.CREATE, Zones.Verb.INSTALL}) {
                        helper.assertTrue(Zones.act(machine, verb, ZONE, 0, -1).ok(), verb + " the zone");
                    }
                    helper.assertTrue(words(helper, machine, "zlogin ").isEmpty(), "a halted zone has no door");
                    helper.assertTrue(Zones.act(machine, Zones.Verb.BOOT, ZONE, 0, -1).ok(), "boot the zone");
                    helper.assertTrue(words(helper, machine, "zlogin ").equals(List.of(ZONE)),
                            "zlogin goes on to the zone that runs; got " + words(helper, machine, "zlogin "));
                    final ServerCliComputer outside = new ServerCliComputer(machine, helper.getLevel());
                    helper.assertTrue(outside.makeDir("tabmachine").ok(), "the machine has a folder");
                    new TerminalAt(machine, helper.getLevel()).type("zlogin " + ZONE);
                    final SshTerminal.Session session = SshTerminal.open(machine, helper.getLevel());
                    helper.assertTrue(session != null, "a session is open in the zone");
                    final ServerCliComputer inside = new ServerCliComputer(session.terminal(), helper.getLevel());
                    helper.assertTrue(session.run(() -> inside.makeDir("tabzone").ok()), "the zone has another");
                    helper.assertTrue(words(helper, machine, "cd tab").equals(List.of("tabzone/")),
                            "inside the zone only its own is offered; got " + words(helper, machine, "cd tab"));
                })
                .thenSucceed();
    }

    /** With a tool in front of the prompt there is no line of the shell's to finish. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void tool_inFrontOfThePromptLeavesNothingToOffer(final GameTestHelper helper) {
        final MainframeBlockEntity machine = mainframe(helper, new BlockPos(2, 2, 2), "debian");
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertFalse(words(helper, machine, "").isEmpty(), "the prompt offers its commands");
                    final TerminalAt terminal = new TerminalAt(machine, helper.getLevel());
                    terminal.type(TestFetchCommand.NAME);
                    helper.assertTrue(terminal.busy(), "a tool has the terminal");
                    helper.assertTrue(words(helper, machine, "").isEmpty(), "and nothing is offered while it has");
                })
                .thenSucceed();
    }

    /** Only a player at a screen of the machine is answered, whatever machine the question names. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void question_isTakenOnlyFromAPlayerAtTheMachine(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        world.placeRunningPersonalComputer(FIRST);
        world.placeMonitor(MONITOR, Direction.EAST);
        final IHostAddress machine = IHostAddress.of(helper.absolutePos(FIRST));
        final IHostAddress monitor = IHostAddress.of(helper.absolutePos(MONITOR));
        final ServerPlayer player = FakePlayerFactory.get(helper.getLevel(),
                new GameProfile(UUID.randomUUID(), "tab"));
        final Vec3 at = helper.absoluteVec(Vec3.atBottomCenterOf(new BlockPos(8, 2, 2)));
        player.setPos(at.x, at.y, at.z);
        final CompleteLinePayload question = new CompleteLinePayload(machine, 0, "cd ", 3, 1);
        final IPayloadGate<CompleteLinePayload> gate = ComputerAccess.machine(CompleteLinePayload::hostPos);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertFalse(gate.admits(player, question),
                            "beside the machine with no screen open: refused");
                    player.containerMenu = new DesktopMenu(1, player.getInventory(), monitor, machine, rl("frames_xp"),
                            "Desk", 8192, 0);
                })
                .thenWaitUntil(() -> helper.assertTrue(gate.admits(player, question),
                        "at its desktop: taken"))
                .thenExecute(() -> {
                    helper.assertFalse(gate.admits(player, new CompleteLinePayload(
                            IHostAddress.of(machine.blockPos().north(3)), 0, "cd ", 3, 1)),
                            "about another machine from there: refused");
                    player.containerMenu = player.inventoryMenu;
                })
                .thenSucceed();
    }

    /** The longest answer there can be goes over the wire and comes back the same. */
    @GameTest(template = ARENA)
    public static void answer_theLongestFitsTheWire(final GameTestHelper helper) {
        final List<LineChoice> most = new ArrayList<>();
        for (int i = 0; i < LineCompleter.MOST_CHOICES; i++) {
            final String word = String.valueOf((char) ('a' + i % 26)).repeat(LineCompleter.LONGEST_CHOICE);
            most.add(new LineChoice(word, i % 2 == 0, "short" + i));
        }
        final LineChoicesPayload sent = new LineChoicesPayload(7, new LineChoices(3, 9, '"',
                "x".repeat(LineCompleter.LONGEST_CHOICE), most, 5_000, true));
        final RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(),
                helper.getLevel().registryAccess());
        LineChoicesPayload.STREAM_CODEC.encode(buf, sent);
        helper.assertTrue(LineChoicesPayload.STREAM_CODEC.decode(buf).equals(sent), "what was sent is what arrives");
        helper.succeed();
    }

    /** Another mod's command offers what its usage says and what it names itself. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void addonCommand_offersItsUsageAndItsOwnNames(final GameTestHelper helper) {
        final MainframeBlockEntity machine = mainframe(helper, new BlockPos(2, 2, 2), "debian");
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final ServerCliComputer cli = new ServerCliComputer(machine, helper.getLevel());
                    final CliShell shell = new CliShell(List.of(new AddonShellCommand(new Reactor())),
                            TestShell.WIDTH);
                    helper.assertTrue(offered(LineCompleter.at(shell, cli, "reactor ", 8)).equals(List.of("start",
                            "status")), "its verbs, from its usage; got "
                            + offered(LineCompleter.at(shell, cli, "reactor ", 8)));
                    helper.assertTrue(offered(LineCompleter.at(shell, cli, "reactor start ", 14)).equals(List.of("core",
                            "pool")), "and the names only it knows; got "
                            + offered(LineCompleter.at(shell, cli, "reactor start ", 14)));
                })
                .thenSucceed();
    }

    /*
     * A machine offers its folder after cd and nothing that is not one, both after the command that reads a file, and
     * the line it makes stands in the folder.
     */
    private static void assertFolders(final GameTestHelper helper, final String system,
                                      final IComputerTerminalHost host, final String reads, final char separator,
                                      final boolean listed) {
        final ServerCliComputer cli = new ServerCliComputer(host, helper.getLevel());
        helper.assertTrue(cli.makeDir(FOLDER).ok() && cli.writeFile(FILE, "notes").ok(),
                system + " has a folder and a file");
        final String folder = FOLDER + separator;
        final LineChoices all = choices(helper, host, "cd ");
        helper.assertTrue(all.choices().stream().allMatch(LineChoice::goesOn) && offered(all).contains(folder),
                system + " offers its folders and only them after cd; got " + offered(all));
        helper.assertTrue(all.listed() == listed, system + (listed ? " shows them" : " only goes round them"));
        helper.assertTrue(words(helper, host, "cd tab").equals(List.of(folder)),
                system + " finishes the one begun; got " + words(helper, host, "cd tab"));
        helper.assertTrue(words(helper, host, reads + " tab").equals(List.of(folder, FILE)),
                system + " offers the file too where one is read; got " + words(helper, host, reads + " tab"));
        CliCommands.shellFor(cli, TestShell.WIDTH).run("cd " + folder, cli);
        helper.assertTrue(cli.currentLocation().dosPath().toLowerCase(Locale.ROOT).endsWith(FOLDER),
                system + " goes there; it stands in " + cli.currentLocation().dosPath());
        CliCommands.shellFor(cli, TestShell.WIDTH).run("cd ..", cli);
    }

    private static List<String> words(final GameTestHelper helper, final IComputerTerminalHost host,
                                      final String line) {
        return offered(choices(helper, host, line));
    }

    /* What a terminal of the machine is answered for a line with the caret at its end. */
    private static LineChoices choices(final GameTestHelper helper, final IComputerTerminalHost host,
                                       final String line) {
        return LineChoicePayloads.choicesFor(host, helper.getLevel(), null, 0, line, line.length());
    }

    private static List<String> offered(final LineChoices found) {
        return found.choices().stream().map(LineChoice::word).toList();
    }

    private static MainframeBlockEntity mainframe(final GameTestHelper helper, final BlockPos at,
                                                  final String system) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        world.setBlock(at, ComputingModule.MAINFRAME.get());
        final MainframeBlockEntity mainframe = world.blockEntity(at, MainframeBlockEntity.class);
        TestWorldBuilder.installMainframeBuild(mainframe);
        mainframe.uninstallOs();
        helper.assertTrue(mainframe.installOs(rl(system)), system + " installs");
        mainframe.togglePower();
        return mainframe;
    }

    private static PersonalComputerBlockEntity quince(final GameTestHelper helper, final BlockPos at) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        world.setBlock(at, ComputingModule.RUSSET_POWER_G4.get());
        final PersonalComputerBlockEntity machine = world.blockEntity(at, PersonalComputerBlockEntity.class);
        final ItemStackHandler hardware = machine.getHardware();
        final ComputerHardwareLayout map = machine.hardwareLayout();
        final ItemStack board = new ItemStack(QuinceItems.BOARD_POWER_G4.get());
        hardware.setStackInSlot(map.motherboardSlot(), board);
        hardware.setStackInSlot(map.cpuSlot(0), new ItemStack(QuinceItems.CPU_G4.get()));
        hardware.setStackInSlot(map.ramSlot(0), new ItemStack(EraParts.ramFor(board.getItem())));
        hardware.setStackInSlot(map.psuSlot(), new ItemStack(EraParts.psuFor(HardwareEra.LEGACY)));
        hardware.setStackInSlot(map.diskStart(), new ItemStack(EraParts.diskFor(HardwareEra.LEGACY)));
        helper.assertTrue(machine.installOs(rl("quince_os_x")), "Quince OS X installs");
        machine.togglePower();
        return machine;
    }

    /* Two computers on one network, a Mainframe at its head. */
    private static Pair pair(final GameTestHelper helper, final String near, final String far) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        world.placeRunningMainframe(MAINFRAME);
        TestCables.lay(helper, new BlockPos(2, 2, 2), ComputingModule.HBW_CABLE);
        helper.setBlock(new BlockPos(3, 2, 2), ComputingModule.PERSONAL_ROUTER.get());
        TestCables.lay(helper, new BlockPos(4, 2, 2), ComputingModule.ETHERNET_CABLE);
        TestCables.lay(helper, new BlockPos(4, 2, 3), ComputingModule.ETHERNET_CABLE);
        return new Pair(world.placeRunningPersonalComputer(FIRST, rl(near)),
                world.placeRunningPersonalComputer(SECOND, rl(far)));
    }

    private static ResourceLocation rl(final String path) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, path);
    }

    /* The computer the player is at, and the other one of its network. */
    private record Pair(PersonalComputerBlockEntity near, PersonalComputerBlockEntity far) {
    }

    /** A command as another mod writes one, which names what it works on itself. */
    private static final class Reactor implements IShellCommand {

        @Override
        public String name() {
            return "reactor";
        }

        @Override
        public Text summary() {
            return Text.literal("A reactor, for the tests.");
        }

        @Override
        public CommandScope scope() {
            return CommandScope.everywhere();
        }

        @Override
        public ShellManual manual() {
            return ShellManual.usage(Text.literal("status | start <reactor>")).build();
        }

        @Override
        public List<String> choices(final IShellTyping typing) {
            return typing.before().equals(List.of("start")) ? List.of("pool", "core") : List.of();
        }

        @Override
        public void run(final IShellCall call) {
        }
    }
}
