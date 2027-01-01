/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.CraftingComputerBlockEntity;
import dev.jstech.computers.client.os.ActiveDesktop;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.IDesktopApp;
import dev.jstech.computers.client.os.ShellApp;
import dev.jstech.computers.client.os.VirtualStudioApp;
import dev.jstech.computers.client.os.VirtualStudioCodeApp;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.edit.project.ProjectFile;
import dev.jstech.computers.os.edit.project.ProjectTemplate;
import dev.jstech.computers.os.edit.project.SolutionFile;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.sigma.LanguageLevel;
import dev.jstech.computers.sigma.SigmaVersions;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import org.lwjgl.glfw.GLFW;

/**
 * Writing a program in the world, the way a player does it.
 *
 * <p>The language has been proved against a made-up machine and the editors a piece at a time. This is
 * the other half: a real computer with a real disk, a player opening an editor on its monitor, typing a
 * program into it, and the machine compiling and running what was typed. The program prints a line,
 * because a printed line is the one thing that can only appear if every part of the path worked.
 */
public final class SigmaEditorClientTests {

    private SigmaEditorClientTests() {
    }

    private static final int SETTLE = 4;
    private static final int SCREEN_WAIT = 80;
    /**
     * Long enough for a cold start's POST to play out on the monitor before the desktop shows, on a machine running
     * the other shards beside this one, where a start that takes two hundred ticks alone has taken over four hundred.
     */
    private static final int BOOT_WAIT = 1_200;

    private static final BlockPos COMPUTER = new BlockPos(5, 2, 2);
    private static final BlockPos MONITOR = new BlockPos(6, 2, 2);
    private static final BlockPos PLAYER_AT_MONITOR = new BlockPos(8, 2, 2);

    private static final ResourceLocation FRAMES_XP =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "frames_xp");
    private static final String EDITOR_LAUNCHER = "Virtual Studio Code";

    /** The line of the studio's wizard most programs start from, in each of the two languages. */
    private static final ProjectTemplate.Offer SHARP_CONSOLE =
            new ProjectTemplate.Offer(ProjectTemplate.CONSOLE_APP, LanguageLevel.SIGMA_SHARP);
    private static final ProjectTemplate.Offer SIGMA_CONSOLE =
            new ProjectTemplate.Offer(ProjectTemplate.CONSOLE_APP, LanguageLevel.SIGMA);

    /** The program the player writes: short enough to type, and it says something when it runs. */
    private static final String SOURCE =
            "using System.IO.*; namespace Hello; class Hello { static void Main() { Console.PrintLine(\"it runs\"); } }";

    private static ResourceLocation program(final String path) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, path);
    }

    /** The window of a launched program, or null. */
    private static <T extends IDesktopApp> T app(final ClientTestContext ctx, final String label,
                                                 final Class<T> type) {
        final DesktopScreen desktop = ctx.screen(DesktopScreen.class);
        final var window = desktop == null ? null : desktop.windowFor(label);
        return window != null && type.isInstance(window.app()) ? type.cast(window.app()) : null;
    }

    private static VirtualStudioCodeApp editor(final ClientTestContext ctx) {
        return app(ctx, EDITOR_LAUNCHER, VirtualStudioCodeApp.class);
    }

    /** Opens a program from the Start menu, the way a player reaches one. */
    private static void launch(final ClientTestContext ctx, final String label) {
        final DesktopScreen desktop = ctx.screen(DesktopScreen.class);
        ctx.click(desktop.startButtonX(), desktop.startButtonY());
        final int item = desktop.launcherLabels().indexOf(label);
        ctx.click(desktop.startMenuItemX(item), desktop.startMenuItemY(item));
    }

    /** A program written at the keyboard, saved, compiled and run, all on one machine. */
    @ClientTest(timeoutTicks = 3000)
    public static void virtualStudioCode_writesAProgramTheMachineThenRuns(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
                    final CraftingComputerBlockEntity computer = world.placeRunningCraftingComputer(COMPUTER);
                    computer.installOs(FRAMES_XP);
                    for (final String id : new String[] {"virtual_studio_code", "sgsc", "sigma"}) {
                        computer.console().install(program(id).toString());
                    }
                    world.placeMonitor(MONITOR, Direction.EAST);
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenWaitUntil(() -> ctx.screen(DesktopScreen.class).launcherLabels().contains(EDITOR_LAUNCHER),
                        SCREEN_WAIT, "the editor to be listed in Start")
                .then(0, () -> launch(ctx, EDITOR_LAUNCHER))
                .thenWaitUntil(() -> editor(ctx) != null, SCREEN_WAIT, "the editor window to open")
                .thenScreenshot(2, "editor-open")
                /*
                 * A file the machine does not have yet: opening one that is not there is how writing a new
                 * program starts, so the editor has to take it as an empty buffer rather than refusing.
                 */
                .then(SETTLE, () -> editor(ctx).openFile("progs/hello.sgs"))
                .thenWaitUntil(() -> editor(ctx).openFile().equals("progs/hello.sgs"),
                        SCREEN_WAIT, "the editor to open the new file")
                .then(0, () -> ctx.type(SOURCE))
                .thenScreenshot(2, "editor-typed")
                .thenAssert(1, () -> editor(ctx).text().contains("Console.PrintLine"),
                        "what was typed is in the editor's buffer")
                .thenAssert(0, () -> editor(ctx).complaintCount() == 0,
                        "the compiler is happy with what was typed")
                // Ctrl+S, the way anybody saves.
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_S, GLFW.GLFW_MOD_CONTROL))
                .thenWaitUntilServer(level -> onDisk(ctx, level, "progs/hello.sgs"),
                        SCREEN_WAIT, "the program to be on the machine's disk", level -> "")
                .thenScreenshot(2, "editor-saved")
                /*
                 * The terminal panel is the machine's own console, so compiling and running happen at it and
                 * what the program prints lands where the player is already looking.
                 */
                .then(SETTLE, () -> editor(ctx).runInTerminal("sgsc progs/hello.sgs"))
                .thenWaitUntil(() -> editor(ctx).terminalText().contains(".asm"),
                        SCREEN_WAIT, "the compiler to say what it produced")
                .thenScreenshot(2, "compiled")
                .then(SETTLE, () -> editor(ctx).runInTerminal("sigma run progs/hello.asm"))
                .thenWaitUntil(() -> editor(ctx).terminalText().contains("it runs"),
                        SCREEN_WAIT, "the program the player wrote to print its line")
                .thenScreenshot(2, "ran");
    }

    private static final String STUDIO_LAUNCHER = "Virtual Studio";
    private static final String TERMINAL = "Command Prompt";

    private static VirtualStudioApp studio(final ClientTestContext ctx) {
        return app(ctx, STUDIO_LAUNCHER, VirtualStudioApp.class);
    }

    /* The line of {@code text}, counted from one as the editor counts it, that holds {@code part}. */
    private static int lineOf(final String text, final String part) {
        final String[] lines = text.split("\n", -1);
        for (int i = 0; i < lines.length; i++) {
            if (lines[i].contains(part)) {
                return i + 1;
            }
        }
        throw new IllegalStateException("no line holds " + part);
    }

    /* Takes back {@code count} characters, as a player does with the Backspace key. */
    private static void backspaces(final ClientTestContext ctx, final int count) {
        for (int i = 0; i < count; i++) {
            ctx.key(GLFW.GLFW_KEY_BACKSPACE);
        }
    }

    /** What the machine's terminal window has printed so far, or empty when there is none. */
    private static String terminalText(final ClientTestContext ctx) {
        final ShellApp shell = app(ctx, TERMINAL, ShellApp.class);
        return shell == null ? "" : shell.scrollbackText();
    }

    /** Whether the machine's system disk holds a non-empty file at {@code path}. */
    private static boolean onDisk(final ClientTestContext ctx, final ServerLevel level,
                                  final String path) {
        return !diskText(ctx, level, path).isEmpty();
    }

    private static String diskText(final ClientTestContext ctx, final ServerLevel level, final String path) {
        return DiskFilesystem.read(computerOf(ctx, level).systemDisk(), path).orElse("");
    }

    private static CraftingComputerBlockEntity computerOf(final ClientTestContext ctx, final ServerLevel level) {
        return TestWorldBuilder.at(level, ctx.origin()).blockEntity(COMPUTER, CraftingComputerBlockEntity.class);
    }

    /* A solution already on the disk, so a test can open it without going through the wizard. */

    private static final String FARM_DIR = "progs/Farm";
    private static final String FARM_PROJECT = FARM_DIR + "/Farm";
    private static final String FARM_SILO = FARM_PROJECT + "/Silo.sgs";

    private static void seedFarm(final CraftingComputerBlockEntity computer) {
        // A solution lists its projects by their files, folder and file, not by name.
        seed(computer, FARM_DIR + "/" + SolutionFile.fileName("Farm"), FileType.SLN,
                new SolutionFile("Farm", List.of(SolutionFile.projectPath("Farm")), "Farm").write());
        seed(computer, FARM_PROJECT + "/" + ProjectFile.fileName("Farm"), FileType.SGSPROJ,
                new ProjectFile("Farm", ProjectFile.Kind.CONSOLE, LanguageLevel.SIGMA_SHARP.id(),
                        List.of("Program.sgs", "Silo.sgs"), List.of(), ProjectFile.defaultEntry("Farm")).write());
        seed(computer, FARM_PROJECT + "/Program.sgs", FileType.SGS, "using System.IO.*; namespace Farm; "
                + "class Program { static void Main() { Console.PrintLine(\"farm\"); } }");
        seed(computer, FARM_SILO, FileType.SGS, "namespace Farm; class Silo { public long Stored; }");
    }

    private static void seed(final CraftingComputerBlockEntity computer, final String path, final FileType type,
                             final String text) {
        DiskFilesystem.write(computer.systemDisk(), path, type, text, Long.MAX_VALUE, FilesystemKind.HIERARCHICAL);
    }

    /** A machine with the studio, at its desktop, the studio open on the seeded solution with a file on a tab. */
    private static ClientTestContext studioOnFarm(final ClientTestContext ctx) {
        return ctx.thenBuild(0, world -> {
                    final CraftingComputerBlockEntity computer = world.placeRunningCraftingComputer(COMPUTER);
                    computer.installOs(FRAMES_XP);
                    for (final String id : new String[] {"virtual_studio", "sgsc", "sigma"}) {
                        computer.console().install(program(id).toString());
                    }
                    seedFarm(computer);
                    world.placeMonitor(MONITOR, Direction.EAST);
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenWaitUntil(() -> ctx.screen(DesktopScreen.class).launcherLabels().contains(STUDIO_LAUNCHER),
                        SCREEN_WAIT, "the studio to be listed in Start")
                .then(0, () -> launch(ctx, STUDIO_LAUNCHER))
                .thenWaitUntil(() -> studio(ctx) != null && studio(ctx).onStartWindow(),
                        SCREEN_WAIT, "the studio to open on its Start Window")
                .then(SETTLE, () -> studio(ctx).openSolutionFolder(FARM_DIR))
                .thenWaitUntil(() -> "Farm".equals(studio(ctx).solutionName())
                                && studio(ctx).explorerLabels().contains("Silo.sgs"),
                        SCREEN_WAIT, "the solution to open with its sources in the tree")
                .then(SETTLE, () -> studio(ctx).openFile(FARM_SILO))
                .thenWaitUntil(() -> FARM_SILO.equals(studio(ctx).openFile()), SCREEN_WAIT,
                        "the file to be on a tab");
    }

    /**
     * The machine remembers what the studio had open, not only that it was open: after the game itself
     * was closed (every kept instance forgotten), the studio comes back on the same solution with the
     * same file on its tab.
     */
    @ClientTest(timeoutTicks = 3000)
    public static void virtualStudio_comesBackOnItsSolutionAfterTheGameWasClosed(final ClientTestContext ctx) {
        studioOnFarm(ctx)
                .thenScreenshot(2, "before-leaving")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenAwaitNoScreen(SCREEN_WAIT)
                // What the game being closed does to the client: nothing of the programs' insides survives.
                .then(SETTLE, ActiveDesktop::forgetClientState)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenWaitUntil(() -> studio(ctx) != null && !studio(ctx).onStartWindow()
                                && "Farm".equals(studio(ctx).solutionName()) && FARM_SILO.equals(studio(ctx).openFile()),
                        SCREEN_WAIT * 3, "the studio to come back on its solution with the file on its tab")
                .thenScreenshot(2, "came-back");
    }

    /**
     * The tree is worked with the right button: a source is deleted from its row, off the disk and out
     * of the project, and a project gets a new item from its row, written into the project file.
     */
    @ClientTest(timeoutTicks = 3000)
    public static void virtualStudio_deletesAndAddsSourcesFromTheTree(final ClientTestContext ctx) {
        studioOnFarm(ctx)
                .then(SETTLE, () -> ctx.rightClickDesktop(studio(ctx).explorerRowPoint("Silo.sgs")))
                .thenWaitUntil(() -> studio(ctx).treeMenuOpen(), SCREEN_WAIT, "the tree's menu to open")
                .thenAssert(0, () -> studio(ctx).treeMenuLabels().contains("Delete")
                                && studio(ctx).treeMenuLabels().contains("Exclude From Project"),
                        "a source's menu offers Delete and Exclude From Project")
                .thenScreenshot(2, "source-menu")
                .then(SETTLE, () -> ctx.clickDesktop(studio(ctx).treeMenuPoint("Delete")))
                .thenWaitUntil(() -> studio(ctx).deleteQuestionOpen(), SCREEN_WAIT, "the delete question")
                .then(SETTLE, () -> studio(ctx).confirmDelete())
                .thenWaitUntilServer(level -> !onDisk(ctx, level, FARM_SILO)
                                && !diskText(ctx, level, FARM_PROJECT + "/Farm.sgsproj").contains("Silo.sgs"),
                        SCREEN_WAIT, "the file to be gone from the disk and from the project file",
                        level -> "project=" + diskText(ctx, level, FARM_PROJECT + "/Farm.sgsproj"))
                .thenWaitUntil(() -> !studio(ctx).explorerLabels().contains("Silo.sgs")
                                && !FARM_SILO.equals(studio(ctx).openFile()),
                        SCREEN_WAIT, "the tree and the tabs to let the file go")
                .then(SETTLE, () -> ctx.rightClickDesktop(studio(ctx).explorerRowPoint("Farm")))
                .thenWaitUntil(() -> studio(ctx).treeMenuOpen(), SCREEN_WAIT, "the project's menu to open")
                .then(SETTLE, () -> ctx.clickDesktop(studio(ctx).treeMenuPoint("Add New Item...")))
                .thenWaitUntil(() -> studio(ctx).askOpen(), SCREEN_WAIT, "the name question")
                .then(SETTLE, () -> studio(ctx).answerAsk("Barn.sgs"))
                .thenWaitUntil(() -> (FARM_PROJECT + "/Barn.sgs").equals(studio(ctx).openFile()), SCREEN_WAIT,
                        "the new item to be on a tab")
                .then(0, () -> ctx.type("namespace Farm; class Barn { }"))
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_S, GLFW.GLFW_MOD_CONTROL))
                .thenWaitUntilServer(level -> onDisk(ctx, level, FARM_PROJECT + "/Barn.sgs")
                                && diskText(ctx, level, FARM_PROJECT + "/Farm.sgsproj").contains("Barn.sgs"),
                        SCREEN_WAIT, "the new item to be on the disk and in the project file",
                        level -> "project=" + diskText(ctx, level, FARM_PROJECT + "/Farm.sgsproj"))
                .thenWaitUntil(() -> studio(ctx).explorerLabels().contains("Barn.sgs"), SCREEN_WAIT,
                        "the tree to list the new item")
                .thenScreenshot(2, "added-item");
    }

    /**
     * The Solution Explorer stands framed beside the code with its tree under its name: files in their folders, what
     * was built in a folder that starts shut; a search leaves what it finds with what it hangs from; Collapse All
     * shuts the branches; and put away, it comes back from the View menu.
     */
    @ClientTest(timeoutTicks = 3000)
    public static void virtualStudio_explorerShowsTheSolutionAsATree(final ClientTestContext ctx) {
        studioOnFarm(ctx)
                .thenServer(0, level -> {
                    final CraftingComputerBlockEntity computer = computerOf(ctx, level);
                    seed(computer, FARM_PROJECT + "/sheds/Barn.sgs", FileType.SGS, "namespace Farm; class Barn { }");
                    seed(computer, FARM_PROJECT + "/sheds/old/Coop.sgs", FileType.SGS,
                            "namespace Farm; class Coop { }");
                    seed(computer, FARM_PROJECT + "/" + ProjectFile.fileName("Farm"), FileType.SGSPROJ,
                            new ProjectFile("Farm", ProjectFile.Kind.CONSOLE, LanguageLevel.SIGMA_SHARP.id(),
                                    List.of("Program.sgs", "sheds/Barn.sgs", "Silo.sgs", "sheds/old/Coop.sgs"),
                                    List.of(), ProjectFile.defaultEntry("Farm")).write());
                })
                .then(SETTLE, () -> {
                    ctx.screen(DesktopScreen.class).windowFor(STUDIO_LAUNCHER).setMaximized(true);
                    studio(ctx).openSolutionFolder(FARM_DIR);
                })
                .thenWaitUntil(() -> studio(ctx).explorerLabels().equals(List.of("Solution 'Farm' (1)", "Farm",
                                "Dependencies", "Properties", "sheds", "old", "Coop.sgs", "Barn.sgs", "Program.sgs",
                                "Silo.sgs")), SCREEN_WAIT, "every file to stand in its folder, folders first",
                        () -> studio(ctx).explorerLabels().toString())
                .then(SETTLE, () -> studio(ctx).buildSolution())
                .thenWaitUntil(() -> studio(ctx).explorerLabels().contains("bin"), SCREEN_WAIT * 3,
                        "what was built to be in the tree", () -> studio(ctx).explorerLabels() + " "
                                + studio(ctx).outputLines())
                .thenAssert(0, () -> !studio(ctx).explorerLabels().contains("Farm.exe"), "its folder starts shut")
                .then(SETTLE, () -> ctx.clickDesktop(studio(ctx).explorerRowPoint("bin")))
                .then(SETTLE, () -> ctx.clickDesktop(studio(ctx).explorerRowPoint("Dependencies")))
                .thenAssert(SETTLE, () -> studio(ctx).explorerLabels().contains("Farm.exe"),
                        "opened, it lists the program")
                .then(SETTLE, () -> ctx.clickDesktop(studio(ctx).explorerRowPoint("Silo.sgs")))
                // What installing all this earned is said over the window's corner, where the explorer is.
                .then(SETTLE, () -> ctx.mc().getToasts().clear())
                .thenScreenshot(1, "explorer-tree")
                .then(0, () -> ctx.clickDesktop(studio(ctx).explorerPartCenters()[0]))
                .then(0, () -> ctx.type("coop"))
                .thenWaitUntil(() -> studio(ctx).explorerLabels().equals(List.of("Solution 'Farm' (1)", "Farm",
                                "sheds", "old", "Coop.sgs")), SCREEN_WAIT, "the search to leave the one it finds",
                        () -> studio(ctx).explorerLabels().toString())
                .thenAssert(0, () -> !studio(ctx).text().contains("coop"), "nothing of the search went to the code")
                .thenScreenshot(SETTLE, "explorer-search")
                .then(0, () -> backspaces(ctx, 4))
                .then(SETTLE, () -> ctx.clickDesktop(studio(ctx).explorerPartCenters()[1]))
                .thenWaitUntil(() -> studio(ctx).explorerLabels().equals(List.of("Solution 'Farm' (1)", "Farm")),
                        SCREEN_WAIT, "Collapse All to shut every branch",
                        () -> studio(ctx).explorerLabels().toString())
                .then(SETTLE, () -> ctx.clickDesktop(studio(ctx).explorerPartCenters()[2]))
                .thenWaitUntil(() -> !studio(ctx).explorerShown(), SCREEN_WAIT, "the explorer to be put away")
                .thenScreenshot(SETTLE, "explorer-away");
    }

    /**
     * A project is held to a version of its language from its Properties: Default follows the installed compiler,
     * a version's button writes that version into the project file, and Default takes the line out again.
     */
    @ClientTest(timeoutTicks = 3000)
    public static void virtualStudio_holdsAProjectToAVersionFromItsProperties(final ClientTestContext ctx) {
        final String mark = LanguageLevel.SIGMA_SHARP.mark();
        // The installed compiler knows the newest version, so Default follows that one.
        final String newest = mark + " " + SigmaVersions.NEWEST;
        final String defaultLabel = "Default (" + newest + ")";
        final String first = mark + " 1";
        studioOnFarm(ctx)
                .then(SETTLE, () -> ctx.rightClickDesktop(studio(ctx).explorerRowPoint("Farm")))
                .thenWaitUntil(() -> studio(ctx).treeMenuOpen(), SCREEN_WAIT, "the project's menu to open")
                .then(SETTLE, () -> ctx.clickDesktop(studio(ctx).treeMenuPoint("Properties")))
                .thenWaitUntil(() -> studio(ctx).propertiesOpen(), SCREEN_WAIT, "the Properties window to open")
                // It opens on Application; the language's version is on the Build page, as Visual Studio has it.
                .then(SETTLE, () -> studio(ctx).showPropertiesPage(1))
                .thenWaitUntil(() -> studio(ctx).versionButtonLabels().contains(defaultLabel),
                        SCREEN_WAIT, "the Build page to offer Default and every version")
                .thenAssert(0, () -> studio(ctx).versionButtonLabels().equals(List.of(defaultLabel, first, mark + " 2",
                                newest)), "Default, then one button for each version, oldest first")
                .thenAssert(0, () -> studio(ctx).versionHintLines().get(0).contains("sgsc " + SigmaVersions.NEWEST
                                + ".0"),
                        "Default names the installed compiler it follows")
                .thenAssert(0, () -> studio(ctx).versionHintLines().get(2).startsWith("Farm.sgs(4,5): error S3057"),
                        "the example is the error a build of this project would print")
                .thenScreenshot(2, "properties-default")
                .then(SETTLE, () -> ctx.clickDesktop(studio(ctx).versionButtonPoint(first)))
                .thenWaitUntilServer(level -> diskText(ctx, level, FARM_PROJECT + "/Farm.sgsproj")
                                .contains("langversion: 1"),
                        SCREEN_WAIT, "the version to be written into the project file",
                        level -> "project=" + diskText(ctx, level, FARM_PROJECT + "/Farm.sgsproj"))
                .thenAssert(0, () -> studio(ctx).versionHintLines().get(3).contains("langversion: 1"),
                        "the window says the line it wrote")
                .thenScreenshot(2, "properties-held-to-one")
                // The tree's Dependencies lists the language at the version the project is now held to.
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenWaitUntil(() -> !studio(ctx).propertiesOpen(), SCREEN_WAIT, "Escape to close the window")
                .then(SETTLE, () -> ctx.clickDesktop(studio(ctx).explorerRowPoint("Dependencies")))
                .thenWaitUntil(() -> studio(ctx).explorerLabels().contains(first), SCREEN_WAIT,
                        "the project's dependencies to list the version it is held to")
                .then(SETTLE, () -> ctx.clickDesktop(studio(ctx).explorerRowPoint("Properties")))
                .thenWaitUntil(() -> studio(ctx).propertiesOpen(), SCREEN_WAIT, "the Properties row to open it again")
                .then(SETTLE, () -> studio(ctx).showPropertiesPage(1))
                .then(SETTLE, () -> ctx.clickDesktop(studio(ctx).versionButtonPoint(defaultLabel)))
                .thenWaitUntilServer(level -> !diskText(ctx, level, FARM_PROJECT + "/Farm.sgsproj")
                                .contains("langversion"),
                        SCREEN_WAIT, "Default to take the line back out of the project file",
                        level -> "project=" + diskText(ctx, level, FARM_PROJECT + "/Farm.sgsproj"))
                .thenAssert(0, () -> studio(ctx).explorerLabels().contains(newest)
                                && !studio(ctx).explorerLabels().contains(first),
                        "and back at the installed compiler's once the project follows it again");
    }

    /**
     * The same program, run with F5: the editor builds it and runs it under its debugger, its line in the Debug
     * Console, in one key; then stopped at a breakpoint.
     */
    @ClientTest(timeoutTicks = 4000)
    public static void virtualStudioCode_runsTheOpenFileWithF5(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
                    final CraftingComputerBlockEntity computer = world.placeRunningCraftingComputer(COMPUTER);
                    computer.installOs(FRAMES_XP);
                    for (final String id : new String[] {"virtual_studio_code", "sgsc", "sigma"}) {
                        computer.console().install(program(id).toString());
                    }
                    world.placeMonitor(MONITOR, Direction.EAST);
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenWaitUntil(() -> ctx.screen(DesktopScreen.class).launcherLabels().contains(EDITOR_LAUNCHER),
                        SCREEN_WAIT, "the editor to be listed in Start")
                .then(0, () -> launch(ctx, EDITOR_LAUNCHER))
                .thenWaitUntil(() -> editor(ctx) != null, SCREEN_WAIT, "the editor window to open")
                .thenScreenshot(2, "welcome")
                .then(SETTLE, () -> editor(ctx).openFolder("progs"))
                .then(SETTLE, () -> editor(ctx).openFile("progs/hello.sgs"))
                .thenWaitUntil(() -> editor(ctx).openFile().equals("progs/hello.sgs"),
                        SCREEN_WAIT, "the editor to open the new file")
                .then(0, () -> ctx.type(SOURCE))
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_S, GLFW.GLFW_MOD_CONTROL))
                .thenWaitUntilServer(level -> onDisk(ctx, level, "progs/hello.sgs"),
                        SCREEN_WAIT, "the program to be on the machine's disk", level -> "")
                // F5: the build goes first and the run waits for it, under the debugger, in the Debug Console.
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_F5))
                .thenWaitUntil(() -> editor(ctx).debugger().output().stream().anyMatch(l -> l.contains("it runs")),
                        SCREEN_WAIT * 3, "the program to print its line after F5")
                .thenWaitUntilServer(level -> onDisk(ctx, level, "progs/build/hello.asm"),
                        SCREEN_WAIT, "the listing to be in the folder's build directory", level -> "")
                .thenScreenshot(2, "ran-f5")
                // Under the debugger: a breakpoint on its one line stops it there.
                .then(SETTLE, () -> editor(ctx).debugger().toggle(editor(ctx).openFile(), 1))
                .then(SETTLE, () -> editor(ctx).startDebugging())
                .thenWaitUntil(() -> editor(ctx).debugger().paused(), SCREEN_WAIT * 3,
                        "the program to stop at its breakpoint")
                .thenScreenshot(2, "debugging")
                .then(SETTLE, () -> editor(ctx).debugger().stop())
                .thenWaitUntil(() -> !editor(ctx).debugger().active(), SCREEN_WAIT, "the debugging to end");
    }

    /**
     * A folder as the workspace: the status bar's language opens Select Language Mode, which offers both languages
     * and plain text; and Ctrl+F5 runs the folder as one program, built from its src into its bin and started.
     */
    @ClientTest(timeoutTicks = 4000)
    public static void virtualStudioCode_picksALanguageAndRunsAFolder(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
                    final CraftingComputerBlockEntity computer = world.placeRunningCraftingComputer(COMPUTER);
                    computer.installOs(FRAMES_XP);
                    for (final String id : new String[] {"virtual_studio_code", "scc", "sgsc", "sigma"}) {
                        computer.console().install(program(id).toString());
                    }
                    DiskFilesystem.write(computer.systemDisk(), "progs/lamp/src/lamp.sg", FileType.SG,
                            "use standard;\n\nint main(void) {\n    puts(\"the lamp is lit\");\n    return 0;\n}\n",
                            Long.MAX_VALUE, FilesystemKind.HIERARCHICAL);
                    world.placeMonitor(MONITOR, Direction.EAST);
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenWaitUntil(() -> ctx.screen(DesktopScreen.class).launcherLabels().contains(EDITOR_LAUNCHER),
                        SCREEN_WAIT, "the editor to be listed in Start")
                .then(0, () -> launch(ctx, EDITOR_LAUNCHER))
                .thenWaitUntil(() -> editor(ctx) != null, SCREEN_WAIT, "the editor window to open")
                .then(SETTLE, () -> editor(ctx).openFolder("progs/lamp"))
                .then(SETTLE, () -> editor(ctx).openFile("progs/lamp/src/lamp.sg"))
                .thenWaitUntil(() -> editor(ctx).openFile().equals("progs/lamp/src/lamp.sg")
                                && editor(ctx).languagePoint() != null, SCREEN_WAIT,
                        "the folder's program to be open, its language on the status bar")
                .then(SETTLE, () -> ctx.clickDesktop(editor(ctx).languagePoint()))
                .thenWaitUntil(() -> editor(ctx).paletteLabels().containsAll(List.of("Σ", "Σ#", "Plain Text")),
                        SCREEN_WAIT, "Select Language Mode to offer both languages and plain text")
                .thenScreenshot(2, "language-mode")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenWaitUntil(() -> !editor(ctx).paletteOpen(), SCREEN_WAIT, "Escape to put the palette away")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_F5, GLFW.GLFW_MOD_CONTROL))
                .thenWaitUntilServer(level -> onDisk(ctx, level, "progs/lamp/bin/Debug/lamp.exe"),
                        SCREEN_WAIT * 3, "Run to build the folder's program into its bin",
                        level -> editor(ctx).terminalText())
                .thenWaitUntil(() -> editor(ctx).terminalText().contains("start "), SCREEN_WAIT,
                        "and to start it once it built")
                .thenScreenshot(2, "ran-folder");
    }

    /**
     * The tree opens on a double click and only picks on one, and the empty end of the tab strip is
     * nothing to click: it used to be the last tab's close mark, and a stray click there shut the tabs
     * one at a time.
     */
    @ClientTest(timeoutTicks = 3000)
    public static void virtualStudioCode_opensOnADoubleClickAndKeepsItsTabs(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
                    final CraftingComputerBlockEntity computer = world.placeRunningCraftingComputer(COMPUTER);
                    computer.installOs(FRAMES_XP);
                    for (final String id : new String[] {"virtual_studio_code", "sgsc", "sigma"}) {
                        computer.console().install(program(id).toString());
                    }
                    seed(computer, "progs/hello.sgs", FileType.SGS, SOURCE);
                    world.placeMonitor(MONITOR, Direction.EAST);
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenWaitUntil(() -> ctx.screen(DesktopScreen.class).launcherLabels().contains(EDITOR_LAUNCHER),
                        SCREEN_WAIT, "the editor to be listed in Start")
                .then(0, () -> launch(ctx, EDITOR_LAUNCHER))
                .thenWaitUntil(() -> editor(ctx) != null, SCREEN_WAIT, "the editor window to open")
                .then(SETTLE, () -> editor(ctx).openFolder("progs"))
                .thenWaitUntil(() -> editor(ctx).sideLabels().contains("hello.sgs"), SCREEN_WAIT,
                        "the folder's tree to list the file")
                .thenAssert(0, () -> !editor(ctx).sideLabels().contains("OPEN EDITORS"),
                        "the side panel is the folder alone")
                .then(SETTLE, () -> ctx.clickDesktop(editor(ctx).sideRowPoint("hello.sgs")))
                // Well past the double-click window: one click has to leave the file where it is.
                .thenAssert(20, () -> editor(ctx).openFile().isEmpty(), "one click only picks the file")
                .then(SETTLE, () -> {
                    final int[] row = editor(ctx).sideRowPoint("hello.sgs");
                    ctx.clickDesktop(row);
                    ctx.clickDesktop(row);
                })
                .thenWaitUntil(() -> "progs/hello.sgs".equals(editor(ctx).openFile()), SCREEN_WAIT,
                        "two clicks to open the file onto a tab")
                .thenScreenshot(2, "opened-by-double-click")
                .then(SETTLE, () -> ctx.clickDesktop(editor(ctx).tabStripEnd()))
                .thenAssert(SETTLE, () -> "progs/hello.sgs".equals(editor(ctx).openFile()),
                        "a click past the last tab closes nothing");
    }

    /** A type the player wrote in one file, reached from another in the same folder. */
    private static final String SILO = "namespace Farm; class Silo { public long Stored; "
            + "public void Fill(long amount) { Stored = Stored + amount; } }";
    /** The file being written, stopped right after the dot the list should open at. */
    private static final String FARM = "namespace Farm; class Farm { private Silo silo = new Silo(); "
            + "public void Go() { silo.";

    /**
     * The suggestion list knows the program's own types, not only the language's: a file declares a
     * class, the file beside it reaches into a variable of that class, and the list names its members.
     */
    @ClientTest(timeoutTicks = 3000)
    public static void virtualStudioCode_suggestsWhatTheProgramItselfDeclares(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
                    final CraftingComputerBlockEntity computer = world.placeRunningCraftingComputer(COMPUTER);
                    computer.installOs(FRAMES_XP);
                    for (final String id : new String[] {"virtual_studio_code", "sgsc", "sigma"}) {
                        computer.console().install(program(id).toString());
                    }
                    world.placeMonitor(MONITOR, Direction.EAST);
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenWaitUntil(() -> ctx.screen(DesktopScreen.class).launcherLabels().contains(EDITOR_LAUNCHER),
                        SCREEN_WAIT, "the editor to be listed in Start")
                .then(0, () -> launch(ctx, EDITOR_LAUNCHER))
                .thenWaitUntil(() -> editor(ctx) != null, SCREEN_WAIT, "the editor window to open")
                .then(SETTLE, () -> editor(ctx).openFolder("progs"))
                .then(SETTLE, () -> editor(ctx).openFile("progs/silo.sgs"))
                .thenWaitUntil(() -> editor(ctx).openFile().equals("progs/silo.sgs"),
                        SCREEN_WAIT, "the editor to open the first file")
                .then(0, () -> ctx.type(SILO))
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_S, GLFW.GLFW_MOD_CONTROL))
                .thenWaitUntilServer(level -> onDisk(ctx, level, "progs/silo.sgs"),
                        SCREEN_WAIT, "the first file to be on the machine's disk", level -> "")
                .then(SETTLE, () -> editor(ctx).openFile("progs/farm.sgs"))
                .thenWaitUntil(() -> editor(ctx).openFile().equals("progs/farm.sgs"),
                        SCREEN_WAIT, "the editor to open the second file")
                .then(0, () -> ctx.type(FARM))
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_SPACE, GLFW.GLFW_MOD_CONTROL))
                .thenWaitUntil(() -> editor(ctx).completionLabels().contains("Fill"),
                        SCREEN_WAIT, "the list to name what the silo can do, from the file beside this one")
                .then(0, () -> {
                    final List<String> offered = editor(ctx).completionLabels();
                    if (!offered.contains("Stored")) {
                        throw new AssertionError("the silo's field is missing from " + offered);
                    }
                })
                .thenScreenshot(2, "own-type-suggestions");
    }

    /**
     * The smaller language in the studio, which is where anybody would rather write it: a project of its own
     * kind with a source of its own kind, the editor offering what that language's library has and nothing
     * it does not, a build for the oldest machines there are, and the program running on this one anyway.
     */
    @ClientTest(timeoutTicks = 3000)
    public static void virtualStudio_makesASigmaProjectSuggestsItsLibraryAndBuildsItForTheOldest(
            final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
                    final CraftingComputerBlockEntity computer = world.placeRunningCraftingComputer(COMPUTER);
                    computer.installOs(FRAMES_XP);
                    for (final String id : new String[] {"virtual_studio", "sgsc", "scc", "sigma"}) {
                        computer.console().install(program(id).toString());
                    }
                    // An scc of 1.0 knows Σ 1, which had no Sound and no Speaker: the editor follows the compiler.
                    computer.console().setInstalledVersion(program("scc").toString(), "1.0");
                    world.placeMonitor(MONITOR, Direction.EAST);
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenWaitUntil(() -> ctx.screen(DesktopScreen.class).launcherLabels().contains(STUDIO_LAUNCHER),
                        SCREEN_WAIT, "the studio to be listed in Start")
                .then(0, () -> launch(ctx, STUDIO_LAUNCHER))
                .thenWaitUntil(() -> studio(ctx) != null && studio(ctx).onStartWindow(),
                        SCREEN_WAIT, "the studio to open on its Start Window")
                .then(SETTLE, () -> ctx.clickDesktop(studio(ctx).startLinkCenter("Create a new project")))
                .thenWaitUntil(() -> studio(ctx).wizardOpen(), SCREEN_WAIT, "the New Project wizard to open")
                .thenScreenshot(2, "sigma-wizard-templates")
                .then(SETTLE, () -> studio(ctx).chooseTemplate(SIGMA_CONSOLE))
                .thenScreenshot(2, "sigma-wizard-configure")
                .then(SETTLE, () -> studio(ctx).createProject(SIGMA_CONSOLE, "Old"))
                .thenWaitUntilServer(level -> onDisk(ctx, level, "progs/Old/Old.sln")
                                && onDisk(ctx, level, "progs/Old/Old.sgproj")
                                && onDisk(ctx, level, "progs/Old/Old.sg"),
                        SCREEN_WAIT, "the solution, the Sigma project and its source to be on the disk", level -> "")
                .thenWaitUntil(() -> studio(ctx).openFile().equals("progs/Old/Old.sg"),
                        SCREEN_WAIT, "the first source to be open")
                .thenAssert(0, () -> studio(ctx).text().contains("use standard;")
                                && studio(ctx).text().contains("int main(void)"),
                        "the template's program brings in the one library this language has, and is a main")
                /*
                 * Typed on the empty line under the use, since nothing is offered with the caret against another
                 * word: a name followed by a dot is then all the list needs.
                 */
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_DOWN))
                .then(1, () -> ctx.type("Console."))
                .thenWaitUntil(() -> studio(ctx).completionLabels().contains("PrintLine"),
                        SCREEN_WAIT, "the list to offer what this language's Console has")
                .thenAssert(0, () -> !studio(ctx).completionLabels().contains("HasLine")
                                && !studio(ctx).completionLabels().contains("ReadDouble"),
                        "and nothing the compiler would then refuse, which the full language's Console has")
                .thenScreenshot(2, "sigma-suggestions")
                // Taken back out a character at a time, which is also what puts the list away.
                .then(SETTLE, () -> {
                    for (int i = 0; i < "Console.".length(); i++) {
                        ctx.key(GLFW.GLFW_KEY_BACKSPACE);
                    }
                })
                // The calls this version of the language has, and none of those that came in the next one.
                .then(SETTLE, () -> ctx.type("S"))
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_SPACE, GLFW.GLFW_MOD_CONTROL))
                .thenWaitUntil(() -> studio(ctx).completionLabels().contains("strlen"),
                        SCREEN_WAIT, "the list to offer the calls of Σ that start with S")
                .thenAssert(0, () -> !studio(ctx).completionLabels().contains("sqrt"),
                        "its own strlen, on characters in memory, and not sqrt, which came in Σ 2")
                .thenScreenshot(2, "sigma-first-version-suggestions")
                /*
                 * The list shows its first eight, the calls before the types, so a type is asked for by the letters
                 * that pick it out, as a player narrows a list. A name nothing has opens no list at all, and the
                 * names last offered stay what they were: a later type showing up there would be the language
                 * offering it.
                 */
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_BACKSPACE))
                .then(SETTLE, () -> ctx.type("Sc"))
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_SPACE, GLFW.GLFW_MOD_CONTROL))
                .thenWaitUntil(() -> studio(ctx).completionLabels().contains("Script"),
                        SCREEN_WAIT, "the list to offer Script, a type this version of Σ has")
                .then(SETTLE, () -> backspaces(ctx, "Sc".length()))
                .then(SETTLE, () -> ctx.type("Sou"))
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_SPACE, GLFW.GLFW_MOD_CONTROL))
                .thenAssert(SETTLE, () -> !studio(ctx).completionLabels().contains("Sound"),
                        "not Sound, which the installed scc 1.0 does not know")
                .then(SETTLE, () -> backspaces(ctx, "Sou".length()))
                .then(SETTLE, () -> ctx.type("Spe"))
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_SPACE, GLFW.GLFW_MOD_CONTROL))
                .thenAssert(SETTLE, () -> !studio(ctx).completionLabels().contains("Speaker"),
                        "nor Speaker, which came with it")
                .then(SETTLE, () -> backspaces(ctx, "Spe".length()))
                .then(SETTLE, () -> studio(ctx).buildSolution())
                .thenWaitUntil(() -> studio(ctx).outputLines().stream().anyMatch(l -> l.startsWith("Build succeeded")),
                        SCREEN_WAIT, "the build to succeed")
                .thenWaitUntilServer(level -> diskText(ctx, level, "progs/Old/bin/Debug/Old.exe")
                                .contains(".arch jsc:ia_16"), SCREEN_WAIT,
                        "the built program to say it was built for the oldest machines",
                        level -> diskText(ctx, level, "progs/Old/bin/Debug/Old.exe"))
                .thenScreenshot(2, "sigma-built")
                .then(SETTLE, () -> studio(ctx).startProgram())
                .thenWaitUntil(() -> studio(ctx).terminalText().contains("Hello from Old"),
                        SCREEN_WAIT * 3, "the program to run on this newer machine, as everything older does");
    }

    /**
     * A project made the way the studio wants it: from the Start Window, through the wizard, into a
     * solution with one project, built as a solution and started, with the program's line at the terminal, then
     * started under the debugger and stopped at a breakpoint on that line.
     */
    @ClientTest(timeoutTicks = 4000)
    public static void virtualStudio_createsASolutionBuildsItAndStartsIt(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
                    final CraftingComputerBlockEntity computer = world.placeRunningCraftingComputer(COMPUTER);
                    computer.installOs(FRAMES_XP);
                    for (final String id : new String[] {"virtual_studio", "sgsc", "sigma"}) {
                        computer.console().install(program(id).toString());
                    }
                    world.placeMonitor(MONITOR, Direction.EAST);
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenWaitUntil(() -> ctx.screen(DesktopScreen.class).launcherLabels().contains(STUDIO_LAUNCHER),
                        SCREEN_WAIT, "the studio to be listed in Start")
                .then(0, () -> launch(ctx, STUDIO_LAUNCHER))
                .thenWaitUntil(() -> studio(ctx) != null && studio(ctx).onStartWindow(),
                        SCREEN_WAIT, "the studio to open on its Start Window")
                .thenScreenshot(2, "start-window")
                // The card on the Start Window, clicked where it is drawn, opens the wizard.
                .then(SETTLE, () -> ctx.clickDesktop(studio(ctx).startLinkCenter("Create a new project")))
                .thenWaitUntil(() -> studio(ctx).wizardOpen(), SCREEN_WAIT, "the New Project wizard to open")
                .thenScreenshot(2, "wizard-templates")
                .then(SETTLE, () -> studio(ctx).chooseTemplate(SHARP_CONSOLE))
                .thenScreenshot(2, "wizard-configure")
                .then(SETTLE, () -> studio(ctx).createProject(SHARP_CONSOLE, "Hello"))
                .thenWaitUntilServer(level -> onDisk(ctx, level, "progs/Hello/Hello.sln")
                                && onDisk(ctx, level, "progs/Hello/Hello.sgsproj")
                                && onDisk(ctx, level, "progs/Hello/Hello.sgs"),
                        SCREEN_WAIT, "the solution, project and source to be on the disk", level -> "")
                .thenWaitUntil(() -> studio(ctx).solutionName().equals("Hello")
                                && studio(ctx).projectNames().contains("Hello"),
                        SCREEN_WAIT, "the studio to open the solution it made")
                .thenWaitUntil(() -> studio(ctx).openFile().equals("progs/Hello/Hello.sgs"),
                        SCREEN_WAIT, "the first source to be open")
                .thenAssert(0, () -> studio(ctx).text().contains("Hello from Hello"),
                        "the template's program is in the editor")
                .thenScreenshot(2, "solution-open")
                // The right button on the code: the clipboard and the refactorings, then Escape puts it away.
                .then(SETTLE, () -> ctx.rightClickDesktop(studio(ctx).editorCenter()))
                .thenWaitUntil(() -> studio(ctx).editorMenuOpen(), SCREEN_WAIT, "the code's menu to open")
                .thenAssert(0, () -> studio(ctx).editorMenuLabels().contains("Quick Actions and Refactorings"),
                        "the refactorings are on the code's menu")
                .thenScreenshot(2, "editor-menu")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenAssert(0, () -> !studio(ctx).editorMenuOpen() && ctx.screen(DesktopScreen.class) != null,
                        "Escape closes the menu and nothing more")
                .then(SETTLE, () -> studio(ctx).buildSolution())
                .thenWaitUntil(() -> studio(ctx).outputLines().stream().anyMatch(l -> l.startsWith("Build succeeded")),
                        SCREEN_WAIT, "the build to succeed")
                .thenWaitUntilServer(level -> onDisk(ctx, level, "progs/Hello/bin/Debug/Hello.exe"),
                        SCREEN_WAIT, "the program to be built into the project's bin\\Debug", level -> "")
                .thenScreenshot(2, "built")
                .then(SETTLE, () -> studio(ctx).startProgram())
                // Start runs at the studio's own terminal, in its dock, not in a window of its own.
                .thenWaitUntil(() -> studio(ctx).terminalText().contains("Hello from Hello"),
                        SCREEN_WAIT * 3, "the started program to print its line at the studio's terminal")
                .thenAssert(0, () -> app(ctx, TERMINAL, ShellApp.class) == null,
                        "no terminal window opened for it")
                .thenScreenshot(2, "started")
                // Once it has returned, the machine is not running it any more: the Task Manager must not list it.
                .thenWaitUntilServer(level -> computerOf(ctx, level).programs().view().isEmpty(), SCREEN_WAIT,
                        "the finished program to leave the machine's process list",
                        level -> "still listed: " + computerOf(ctx, level).programs().view().stream()
                                .map(one -> one.name() + "/" + one.state()).toList())
                // Under the debugger: a breakpoint on the program's line stops it there, with what it holds shown.
                .then(SETTLE, () -> studio(ctx).debugger().toggle(studio(ctx).openFile(),
                        lineOf(studio(ctx).text(), "Hello from Hello")))
                .then(SETTLE, () -> studio(ctx).startDebugging())
                .thenWaitUntil(() -> studio(ctx).debugger().paused(), SCREEN_WAIT * 3,
                        "the program to stop at its breakpoint")
                .thenScreenshot(2, "debugging")
                .then(SETTLE, () -> studio(ctx).debugger().stop())
                .thenWaitUntil(() -> !studio(ctx).debugger().active(), SCREEN_WAIT, "the debugging to end")
                // With the breakpoint off, Start runs it under the debugger, and what it prints lands in the Terminal.
                .then(SETTLE, () -> studio(ctx).debugger().toggle(studio(ctx).openFile(),
                        lineOf(studio(ctx).text(), "Hello from Hello")))
                .then(SETTLE, () -> studio(ctx).startDebugging())
                .thenWaitUntil(() -> studio(ctx).terminalText().split("Hello from Hello", -1).length >= 3,
                        SCREEN_WAIT * 3, "the program Start ran under the debugger to print at the Terminal")
                .thenWaitUntil(() -> !studio(ctx).debugger().active(), SCREEN_WAIT, "that run to end")
                // The system's file window, opened for a solution: the folder is entered, the file picked, Open opens it.
                .then(SETTLE, () -> studio(ctx).showOpenSolutionDialog())
                .thenWaitUntil(() -> studio(ctx).dialog().isOpen() && studio(ctx).dialog().rowNames().contains("Hello"),
                        SCREEN_WAIT, "the Open Project/Solution window to list the projects folder")
                /*
                 * The file window is a window of its own over the studio, listed with the studio on the
                 * panel rather than as a program of its own.
                 */
                .thenAssert(0, () -> ctx.screen(DesktopScreen.class).dialogTitles().contains("Open Project/Solution")
                                && ctx.screen(DesktopScreen.class).dialogWindowFor(STUDIO_LAUNCHER) != null
                                && java.util.Collections.frequency(ctx.screen(DesktopScreen.class).taskEntryLabels(), STUDIO_LAUNCHER) == 1
                                && !ctx.screen(DesktopScreen.class).taskEntryLabels().contains("Open Project/Solution"),
                        "the Open window is a dialog of the studio, under the studio's one panel entry")
                .thenScreenshot(2, "open-dialog")
                .then(SETTLE, () -> {
                    ctx.clickDesktop(studio(ctx).dialog().rowPoint("Hello"));
                    ctx.clickDesktop(studio(ctx).dialog().rowPoint("Hello"));
                })
                .thenWaitUntil(() -> studio(ctx).dialog().rowNames().contains("Hello.sln"), SCREEN_WAIT,
                        "a double click to go into the folder")
                .then(SETTLE, () -> ctx.clickDesktop(studio(ctx).dialog().rowPoint("Hello.sln")))
                .thenAssert(0, () -> studio(ctx).dialog().typedName().equals("Hello.sln"), "picking a row fills in the name")
                .thenScreenshot(2, "open-dialog-picked")
                .then(SETTLE, () -> ctx.clickDesktop(studio(ctx).dialog().primaryPoint()))
                .thenWaitUntil(() -> !studio(ctx).dialog().isOpen() && studio(ctx).solutionName().equals("Hello"),
                        SCREEN_WAIT, "Open to open the solution it named");
    }
}
