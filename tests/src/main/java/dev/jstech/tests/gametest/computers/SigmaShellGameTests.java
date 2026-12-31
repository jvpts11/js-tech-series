/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.api.language.ILanguageProcess;
import dev.jstech.computers.blockentity.CraftingComputerBlockEntity;
import dev.jstech.computers.machine.MachinePrograms;
import dev.jstech.computers.machine.ProgramView;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.CliCommands;
import dev.jstech.computers.program.cli.CliShell;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static dev.jstech.tests.testkit.computers.TestShell.text;

/**
 * The compiler and the runtime at the prompt, the way a player types them.
 *
 * <p>The explorer names a new file "New File.sgs", with a space in it, and a player working in a
 * folder types the name without the folder. Both have to reach the compiler whole.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class SigmaShellGameTests {

    private SigmaShellGameTests() {
    }

    private static final String ARENA = "empty";
    private static final int SETTLE = 2;

    private static final String HELLO = """
            using System.IO.*;
            namespace Programs;
            class Hello {
                static void Main() {
                    Console.PrintLine("it runs");
                }
            }
            """;

    private static CraftingComputerBlockEntity computer(final GameTestHelper helper, final BlockPos at) {
        final CraftingComputerBlockEntity computer = TestWorldBuilder.forGameTest(helper).placeCraftingComputer(at,
                ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "frames_xp"));
        for (final String id : new String[] {"sgsc", "sigma"}) {
            computer.console().install(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, id).toString());
        }
        return computer;
    }

    /**
     * The terminal editors are commands once their program is installed, and typing one hands the
     * terminal over to it. They were listed by a name the machine never used for them, so they read
     * as not found on every machine that had them.
     */
    @GameTest(template = ARENA)
    public static void editors_areCommandsOnceInstalled(final GameTestHelper helper) {
        final CraftingComputerBlockEntity computer = computer(helper, new BlockPos(2, 2, 2));
        if (computer == null) {
            return;
        }
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final ServerCliComputer cli = new ServerCliComputer(computer, helper.getLevel());
                    final CliShell shell = CliCommands.shellFor(cli, 52);
                    final String before = text(shell.run("vim progs/a.sgs", cli));
                    // The Crafting Computer runs Frames, whose cmd says the word is not recognized.
                    helper.assertTrue(before.contains("is not recognized"),
                            "vim is no command before it is installed; got " + before);
                    computer.console().install(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "vim").toString());
                    computer.console().install(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "emacs").toString());
                    final CliShell.Response vim = shell.run("vim progs/a.sgs", cli);
                    helper.assertTrue(vim.handOver() != null && "vim".equals(vim.handOver().editor()),
                            "vim hands the terminal over once installed; got " + text(vim));
                    final CliShell.Response emacs = shell.run("emacs progs/a.sgs", cli);
                    helper.assertTrue(emacs.handOver() != null && "emacs".equals(emacs.handOver().editor()),
                            "emacs hands the terminal over once installed; got " + text(emacs));
                    /*
                     * A file named from inside its folder is handed over by its whole path: the terminal
                     * asks the machine for the file by that, knowing nothing of where the prompt stands.
                     * It used to hand the bare name over, and the editor opened an empty file of that name.
                     */
                    DiskFilesystem.write(computer.systemDisk(), "progs/a.sgs", FileType.SGS, HELLO,
                            Long.MAX_VALUE, FilesystemKind.HIERARCHICAL);
                    final String moved = text(shell.run("cd progs", cli));
                    helper.assertFalse(moved.contains("not found"), "the folder is there to enter; got " + moved);
                    final CliShell.Response inside = shell.run("vim a.sgs", cli);
                    helper.assertTrue(inside.handOver() != null && "progs/a.sgs".equals(inside.handOver().path()),
                            "a file named from its folder is handed over whole; got "
                                    + (inside.handOver() == null ? "nothing" : inside.handOver().path()));
                    final CliShell.Response dos = shell.run("vim ..\\progs\\a.sgs", cli);
                    helper.assertTrue(dos.handOver() != null && "progs/a.sgs".equals(dos.handOver().path()),
                            "a DOS path is handed over as the disk knows it; got "
                                    + (dos.handOver() == null ? "nothing" : dos.handOver().path()));
                })
                .thenSucceed();
    }

    /** dir lists the files of a folder beside its folders, from the root and from inside it. */
    @GameTest(template = ARENA)
    public static void dir_listsFilesAndFoldersAlike(final GameTestHelper helper) {
        final CraftingComputerBlockEntity computer = computer(helper, new BlockPos(2, 2, 2));
        if (computer == null) {
            return;
        }
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    DiskFilesystem.write(computer.systemDisk(), "Projects/Farm/Farm/Program.sgs", FileType.SGS, HELLO,
                            Long.MAX_VALUE, FilesystemKind.HIERARCHICAL);
                    DiskFilesystem.write(computer.systemDisk(), "Projects/Farm/Farm.sln", FileType.SLN, "name: Farm",
                            Long.MAX_VALUE, FilesystemKind.HIERARCHICAL);
                    final ServerCliComputer cli = new ServerCliComputer(computer, helper.getLevel());
                    final CliShell shell = CliCommands.shellFor(cli, 52);
                    final String top = text(shell.run("dir Projects\\Farm", cli));
                    helper.assertTrue(top.contains("Farm") && top.contains("<DIR>") && top.contains("Farm.sln"),
                            "the solution folder lists its project folder and its file; got " + top);
                    shell.run("cd Projects\\Farm\\Farm", cli);
                    final String inside = text(shell.run("dir", cli));
                    helper.assertTrue(inside.contains("Program.sgs"), "the project folder lists its source; got " + inside);
                })
                .thenSucceed();
    }

    private static final String ASKS = """
            using System.IO.*;
            namespace Programs;
            class Asks {
                static void Main() {
                    Console.PrintLine("name?");
                    Console.PrintLine("hello " + Console.ReadLine());
                }
            }
            """;

    /**
     * A program in front of the terminal reads what is typed there: it stops on the read, the machine
     * lists it as waiting for input, and the line typed lets it finish.
     */
    @GameTest(template = ARENA)
    public static void sigma_aProgramReadsALineTypedAtItsTerminal(final GameTestHelper helper) {
        final CraftingComputerBlockEntity computer = computer(helper, new BlockPos(2, 2, 2));
        if (computer == null) {
            return;
        }
        // The machine itself ticks the program here, so it has to be on, not just built.
        computer.togglePower();
        /*
         * The process is kept from one step to the next: once it has returned with nobody watching the
         * terminal, the terminal lets it go, and what it printed is only on the process itself.
         */
        final dev.jstech.computers.machine.IMachineRuntime[] asked =
                new dev.jstech.computers.machine.IMachineRuntime[1];
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    DiskFilesystem.write(computer.systemDisk(), "progs/asks.sgs", FileType.SGS, ASKS,
                            Long.MAX_VALUE, FilesystemKind.HIERARCHICAL);
                    final ServerCliComputer cli = new ServerCliComputer(computer, helper.getLevel());
                    final CliShell shell = CliCommands.shellFor(cli, 52);
                    final String compiled = text(shell.run("sgsc progs/asks.sgs", cli));
                    helper.assertTrue(compiled.contains("wrote"), "the program compiles; got " + compiled);
                    final String ran = text(shell.run("sigma run progs/asks.asm", cli));
                    helper.assertFalse(ran.contains("not found") || ran.contains("No such") || ran.contains("sigma:"),
                            "the program starts at the terminal; got " + ran);
                })
                .thenExecuteAfter(SETTLE * 4, () -> {
                    final int id = computer.programs().held();
                    helper.assertTrue(id > 0, "the terminal is holding the program");
                    final var one = computer.programs().byId(id);
                    helper.assertTrue(one != null && one.process().waitingForInput(),
                            "the program stops on its read; state " + (one == null ? "gone" : one.process().state()));
                    helper.assertTrue("input".equals(dev.jstech.computers.machine.MachinePrograms.stateOf(one.process())),
                            "the machine lists it as waiting for input");
                    helper.assertTrue(one.process().console().contains("name?"), "what it printed before the read is there");
                    asked[0] = one.process();
                    helper.assertTrue(computer.programs().offerInput("Ada"),
                            "a typed line goes to the program in front");
                })
                .thenExecuteAfter(SETTLE * 4, () -> {
                    helper.assertTrue(asked[0].console().contains("hello Ada"),
                            "the line typed is what the program read; console " + asked[0].console());
                    helper.assertFalse(asked[0].waitingForInput(), "it is no longer waiting");
                    helper.assertTrue(asked[0].state() == ILanguageProcess.State.FINISHED,
                            "and it returned; state " + asked[0].state());
                })
                .thenExecuteAfter(SETTLE * 2, () -> {
                    // A program that returned is not something the machine is running any more.
                    helper.assertTrue(computer.programs().view().isEmpty(),
                            "a program that returned leaves the machine's list; still there: "
                                    + computer.programs().view().stream().map(one -> one.name() + "/"
                                    + one.state()).toList());
                })
                .thenSucceed();
    }

    /** A program that asks with a question it leaves open, the way the old consoles asked. */
    private static final String ASKS_OPEN = """
            using System.*;
            using System.IO.*;
            namespace Programs;
            class Asks {
                static void Main() {
                    printf("name? ");
                    Console.PrintLine("hello " + gets());
                }
            }
            """;

    /**
     * A question left open is what the program asks with: it stands open while the program waits, it is still
     * open after the machine is saved and loaded, and the answer typed goes on the same line.
     */
    @GameTest(template = ARENA)
    public static void sigma_aQuestionLeftOpenIsAskedWithAndOutlivesASave(final GameTestHelper helper) {
        final CraftingComputerBlockEntity computer = computer(helper, new BlockPos(2, 2, 2));
        if (computer == null) {
            return;
        }
        computer.togglePower();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    DiskFilesystem.write(computer.systemDisk(), "progs/open.sgs", FileType.SGS, ASKS_OPEN,
                            Long.MAX_VALUE, FilesystemKind.HIERARCHICAL);
                    final ServerCliComputer cli = new ServerCliComputer(computer, helper.getLevel());
                    final CliShell shell = CliCommands.shellFor(cli, 52);
                    final String compiled = text(shell.run("sgsc progs/open.sgs", cli));
                    helper.assertTrue(compiled.contains("wrote"), "the program compiles; got " + compiled);
                    shell.run("sigma run progs/open.asm", cli);
                    helper.assertTrue(computer.programs().held() > 0, "the program holds the terminal");
                })
                .thenExecuteAfter(SETTLE * 4, () -> {
                    final var asking = computer.programs().byId(computer.programs().held()).process();
                    helper.assertTrue(asking.waitingForInput() && "name? ".equals(asking.openLine()),
                            "it waits with its question open; open line '" + asking.openLine() + "'");
                    helper.assertTrue(asking.console().isEmpty(), "an open line is no line yet; got "
                            + asking.console());
                    final CompoundTag tag = new CompoundTag();
                    computer.programs().save(tag);
                    final MachinePrograms after = new MachinePrograms();
                    after.load(tag, computer);
                    helper.assertTrue(after.held() > 0, "the terminal still holds it after the load");
                    final var back = after.byId(after.held()).process();
                    helper.assertTrue("name? ".equals(back.openLine()),
                            "the question is still open after the load; got '" + back.openLine() + "'");
                    helper.assertTrue(after.offerInput("Ada"), "a typed line goes to it");
                    helper.assertTrue(back.console().equals(List.of("name? Ada")),
                            "the answer goes on the line the question left open; got " + back.console());
                    after.tick(2048);
                    helper.assertTrue(back.console().equals(List.of("name? Ada", "hello Ada")),
                            "and the program read it; got " + back.console());
                })
                .thenSucceed();
    }

    /**
     * A program run from a DOS path is listed by its file, as one run from a disk path is. The name was
     * cut at the last forward slash only, so a path written with backslashes was listed whole.
     */
    @GameTest(template = ARENA)
    public static void sigma_aProgramRunFromADosPathIsListedByItsFile(final GameTestHelper helper) {
        final CraftingComputerBlockEntity computer = computer(helper, new BlockPos(2, 2, 2));
        if (computer == null) {
            return;
        }
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    DiskFilesystem.write(computer.systemDisk(), "progs/asks.sgs", FileType.SGS, ASKS,
                            Long.MAX_VALUE, FilesystemKind.HIERARCHICAL);
                    final ServerCliComputer cli = new ServerCliComputer(computer, helper.getLevel());
                    final CliShell shell = CliCommands.shellFor(cli, 52);
                    final String compiled = text(shell.run("sgsc progs/asks.sgs", cli));
                    helper.assertTrue(compiled.contains("wrote"), "the program compiles; got " + compiled);
                    final String ran = text(shell.run("sigma run C:\\progs\\asks.asm", cli));
                    final var one = computer.programs().byId(computer.programs().held());
                    helper.assertTrue(one != null, "the program starts at the terminal; got " + ran);
                    helper.assertTrue("asks.asm".equals(one.file()), "it is listed by its file; got " + one.file());
                })
                .thenSucceed();
    }

    /**
     * A terminal program stopped on a read is stopped for good when it loses the terminal: another
     * program taking the terminal ends it there and then, and one found waiting with no terminal in
     * front of it is cleared by the machine's next tick. Either way it does not stay on the machine's
     * list for ever at no cost, as something running.
     */
    @GameTest(template = ARENA)
    public static void sigma_aProgramWaitingForALineWithNoTerminalIsStopped(final GameTestHelper helper) {
        final CraftingComputerBlockEntity computer = computer(helper, new BlockPos(2, 2, 2));
        if (computer == null) {
            return;
        }
        computer.togglePower();
        final int[] first = new int[1];
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    DiskFilesystem.write(computer.systemDisk(), "progs/asks.sgs", FileType.SGS, ASKS,
                            Long.MAX_VALUE, FilesystemKind.HIERARCHICAL);
                    final ServerCliComputer cli = new ServerCliComputer(computer, helper.getLevel());
                    final CliShell shell = CliCommands.shellFor(cli, 52);
                    // Read to its end, which is when it has been built.
                    helper.assertTrue(text(shell.run("sgsc progs/asks.sgs", cli)).contains("wrote"), "asks compiles");
                    shell.run("sigma run progs/asks.asm", cli);
                    first[0] = computer.programs().held();
                    helper.assertTrue(first[0] > 0, "the first run holds the terminal");
                })
                .thenExecuteAfter(SETTLE * 4, () -> {
                    helper.assertTrue(computer.programs().byId(first[0]).process().waitingForInput(),
                            "the first run is stopped on its read");
                    // A second run takes the terminal: the first can never be answered now, so it goes.
                    final ServerCliComputer cli = new ServerCliComputer(computer, helper.getLevel());
                    final CliShell shell = CliCommands.shellFor(cli, 52);
                    shell.run("sigma run progs/asks.asm", cli);
                    helper.assertTrue(computer.programs().held() != first[0] && computer.programs().held() > 0,
                            "the second run holds the terminal");
                    helper.assertTrue(computer.programs().byId(first[0]) == null,
                            "the first run is gone the moment the terminal moves on");
                    helper.assertTrue(computer.programs().view().size() == 1, "one program is left running");
                })
                .thenExecuteAfter(SETTLE * 4, () -> {
                    // The terminal lets the second go while it is still waiting: the tick clears it.
                    computer.programs().release();
                    helper.assertTrue(computer.programs().view().size() == 1,
                            "letting go leaves a waiting program in place for the tick to judge");
                })
                .thenExecuteAfter(SETTLE * 4, () -> {
                    helper.assertTrue(computer.programs().view().isEmpty(),
                            "a program waiting on a keyboard nobody can reach is cleared; still there: "
                                    + computer.programs().view().stream().map(one -> one.name()).toList());
                })
                .thenSucceed();
    }

    /** A program that stays up and says what it is called. */
    private static final String NAMED = """
            using System.*;
            using System.IO.*;
            using System.Execution.*;
            namespace Programs;
            class Named : IScript {
                public void OnInit() { Program.SetName("Sorter"); Console.PrintLine("I am " + Program.Name); }
                public void OnTick() { }
                public void OnDestroy() { }
            }
            """;

    /**
     * The runtime's own list names a program as it named itself, and one that gave itself no name by its file, never
     * by the path to it; the machine's list, which holds other runtimes' programs too, keeps the runtime's name for
     * it. What a program printed is read back with the log, whether or not anybody was there to see it.
     */
    @GameTest(template = ARENA)
    public static void sigma_listsAProgramByItsOwnNameOrByItsFile(final GameTestHelper helper) {
        final CraftingComputerBlockEntity computer = computer(helper, new BlockPos(2, 2, 2));
        if (computer == null) {
            return;
        }
        computer.togglePower();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    DiskFilesystem.write(computer.systemDisk(), "progs/named.sgs", FileType.SGS, NAMED,
                            Long.MAX_VALUE, FilesystemKind.HIERARCHICAL);
                    DiskFilesystem.write(computer.systemDisk(), "progs/asks.sgs", FileType.SGS, ASKS,
                            Long.MAX_VALUE, FilesystemKind.HIERARCHICAL);
                    final ServerCliComputer cli = new ServerCliComputer(computer, helper.getLevel());
                    final CliShell shell = CliCommands.shellFor(cli, 52);
                    helper.assertTrue(text(shell.run("sgsc progs/named.sgs", cli)).contains("wrote"), "named compiles");
                    helper.assertTrue(text(shell.run("sgsc progs/asks.sgs", cli)).contains("wrote"), "asks compiles");
                    shell.run("sigma run progs/named.asm", cli);
                    shell.run("sigma run progs/asks.asm", cli);
                })
                .thenExecuteAfter(SETTLE * 4, () -> {
                    final ServerCliComputer cli = new ServerCliComputer(computer, helper.getLevel());
                    final CliShell shell = CliCommands.shellFor(cli, 52);
                    final String listed = text(shell.run("sigma ps", cli));
                    helper.assertTrue(listed.contains("Sorter"), "the script is listed by the name it gave itself; got " + listed);
                    helper.assertTrue(listed.contains("asks.asm"),
                            "the nameless one is listed by its file; got " + listed);
                    helper.assertFalse(listed.contains("progs"), "no path stands in for a name; got " + listed);
                    int sorter = 0;
                    for (final ProgramView one : computer.programs().view()) {
                        helper.assertTrue("Sorter".equals(one.name()) || "sigma".equals(one.name()),
                                "the machine's own list keeps the runtime's name; got " + one.name());
                        sorter = "Sorter".equals(one.name()) ? one.id() : sorter;
                    }
                    final String printed = text(shell.run("sigma log " + sorter, cli));
                    helper.assertTrue(printed.contains("I am Sorter"), "the log says what it printed; got " + printed);
                    final String nobody = text(shell.run("sigma log 999999", cli));
                    helper.assertTrue(nobody.contains("nothing is running as 999999"),
                            "and there is none for a number nothing runs under; got " + nobody);
                })
                .thenSucceed();
    }

    /** A source whose name has a space, compiled by its quoted name, from the root and from its folder. */
    @GameTest(template = ARENA)
    public static void sgsc_compilesANameWithASpaceFromTheRootAndFromItsFolder(final GameTestHelper helper) {
        final CraftingComputerBlockEntity computer = computer(helper, new BlockPos(2, 2, 2));
        if (computer == null) {
            return;
        }
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    DiskFilesystem.write(computer.systemDisk(), "progs/New File.sgs", FileType.SGS, HELLO,
                            Long.MAX_VALUE, FilesystemKind.HIERARCHICAL);
                    final ServerCliComputer cli = new ServerCliComputer(computer, helper.getLevel());
                    final CliShell shell = CliCommands.shellFor(cli, 52);
                    final String fromRoot = text(shell.run("sgsc \"progs/New File.sgs\"", cli));
                    helper.assertTrue(fromRoot.contains("wrote"), "the quoted name reaches the compiler whole; got "
                            + fromRoot);
                    helper.assertTrue(DiskFilesystem.exists(computer.systemDisk(), "progs/New File.asm"),
                            "the listing lands beside the source, under the same name");
                    shell.run("cd progs", cli);
                    final String fromFolder = text(shell.run("sgsc \"New File.sgs\"", cli));
                    helper.assertTrue(fromFolder.contains("wrote"),
                            "a name without its folder resolves against the prompt's folder; got " + fromFolder);
                    // Without quotes the shell sees two names, and says so of the first rather than of nothing.
                    final String unquoted = text(shell.run("sgsc New File.sgs", cli));
                    helper.assertTrue(unquoted.contains("sgsc:") && !unquoted.contains("wrote"),
                            "two words are two files, and the first is not there; got " + unquoted);
                    final String ran = text(shell.run("sigma run \"New File.asm\"", cli));
                    helper.assertFalse(ran.contains("not found") || ran.contains("no such"),
                            "the runtime takes the quoted listing by its name; got " + ran);
                })
                .thenSucceed();
    }

    /**
     * sigma build builds a program for the instruction sets asked for, as a universal build when there are several:
     * one listing for each, one after another in one file, which runs here on the build for this machine's processor
     * (computers/docs/design/quince.md).
     */
    @GameTest(template = ARENA)
    public static void sigmaBuild_writesAUniversalBuildThatRunsHere(final GameTestHelper helper) {
        final CraftingComputerBlockEntity computer = computer(helper, new BlockPos(2, 2, 2));
        if (computer == null) {
            return;
        }
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    DiskFilesystem.write(computer.systemDisk(), "progs/hello.sgs", FileType.SGS, HELLO,
                            Long.MAX_VALUE, FilesystemKind.HIERARCHICAL);
                    final ServerCliComputer cli = new ServerCliComputer(computer, helper.getLevel());
                    final CliShell shell = CliCommands.shellFor(cli, 52);
                    // Written as a listing where -o says; with no -o, the build is a program in bin\Debug.
                    final String built = text(shell.run(
                            "sigma build progs/hello.sgs --isa powerpc,x86-64 -o progs/hello.asm", cli));
                    helper.assertTrue(built.contains("wrote") && built.contains("universal build for PowerPC, x86-64"),
                            "both builds are written as one; got " + built);
                    final String listing = DiskFilesystem.read(computer.systemDisk(), "progs/hello.asm").orElse("");
                    helper.assertTrue(listing.contains(".arch jsc:powerpc") && listing.contains(".arch jsc:x86_64"),
                            "the file carries a build for each; got " + listing);
                    final String ran = text(shell.run("sigma run progs/hello.asm", cli));
                    helper.assertFalse(ran.contains("A4015") || ran.contains("not found"),
                            "this machine runs the build for its own processor; got " + ran);
                    final String unknown = text(shell.run("sigma build progs/hello.sgs --isa risc", cli));
                    helper.assertTrue(unknown.contains("no instruction set is called 'risc'"),
                            "an instruction set nobody brought is refused; got " + unknown);
                    final String one = text(shell.run("sigma build progs/hello.sgs --isa 68k -o progs/old.asm", cli));
                    helper.assertTrue(one.contains("built for 68k") && DiskFilesystem.exists(computer.systemDisk(),
                            "progs/old.asm"), "one instruction set is one build, where it was asked to go; got " + one);
                })
                .thenSucceed();
    }
}
