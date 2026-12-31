/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.os.Platform;
import dev.jstech.computers.program.tty.ITtyProcess;
import dev.jstech.computers.program.tty.ITtySink;
import dev.jstech.computers.sigma.BuildTime;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SigmaCommandsTest {

    private static final String SCRIPT = """
            using System.*;
            using System.IO.*;
            namespace Tests;
            class Monitor : IScript {
                public void OnInit() { }
                public void OnTick() { Console.PrintLine("hello"); }
                public void OnDestroy() { }
            }
            """;

    /** The same program in the smaller language, written in functions: one library, and on_tick. */
    private static final String SUBSET = """
            use standard;

            void on_tick(void) {
                puts("hello");
            }
            """;

    /** More ticks than a build whose sources are still being compiled when its time is up is ever given. */
    private static final int LATE = 400;

    private CliShell shell;
    private Fake computer;

    @BeforeEach
    void setUp() {
        this.shell = new CliShell(BuiltinCommands.all(), 60);
        this.computer = new Fake();
    }

    private String run(final String line) {
        final StringBuilder text = new StringBuilder();
        for (final CliLine written : this.printed(line)) {
            text.append(written.text()).append('\n');
        }
        return text.toString();
    }

    private boolean errored(final String line) {
        return this.printed(line).stream().anyMatch(written -> written.style() == CliStyle.ERROR);
    }

    /* All a line prints, with what a build it left running says once that is over. */
    private List<CliLine> printed(final String line) {
        final CliShell.Response said = this.shell.run(line, this.computer);
        final List<CliLine> all = new ArrayList<>(said.lines());
        if (said.started() instanceof SigmaBuildRun<?> build) {
            all.addAll(build.doneNow());
        }
        return all;
    }

    /** A build holds the terminal for as long as the computer takes over it, and writes nothing before that is up. */
    @Test
    void compile_holdsTheTerminalUntilTheBuildsTimeIsUp() {
        this.computer.add(SigmaCommands.COMPILER);
        this.computer.files.put("Monitor.sgs", SCRIPT);
        final ITtyProcess build = this.shell.run("sgsc Monitor.sgs", this.computer).started();
        final int ticks = BuildTime.ticks(SCRIPT.length(), this.computer.cpuCapacity(), false);
        final Screen screen = new Screen();
        build.begin(0L);
        for (int now = 0; now < ticks; now++) {
            build.advance(now, screen);
        }
        assertFalse(build.over());
        assertFalse(this.computer.files.containsKey("Monitor.asm"));
        assertEquals("[1/1] Monitor.sgs", screen.lines.get(1).text(), screen.lines.toString());
        assertTrue(screen.lines.get(2).text().matches("\\[#+\\.+] \\d+%"), screen.lines.toString());
        assertEquals("Ctrl+C stops it.", screen.lines.getLast().text(), screen.lines.toString());

        for (int now = ticks; now < ticks + LATE && !build.over(); now++) {
            build.advance(now, screen);
        }

        assertTrue(build.over());
        assertTrue(this.computer.files.containsKey("Monitor.asm"));
        assertTrue(screen.lines.stream().anyMatch(line -> line.text().contains("wrote Monitor.asm")),
                screen.lines.toString());
    }

    /** Each source has a line of its own, with when it was done, over the bar; what it came to takes the hint's place. */
    @Test
    void compile_givesEachSourceALineOverTheBar() {
        this.computer.add(SigmaCommands.COMPILER);
        this.computer.files.put("Monitor.sgs", SCRIPT);
        final String shelf = "namespace Work;\nclass Shelf { }\n";
        this.computer.files.put("Shelf.sgs", shelf);
        final ITtyProcess build = this.shell.run("sgsc Monitor.sgs Shelf.sgs", this.computer).started();
        final int ticks = BuildTime.ticks(SCRIPT.length() + shelf.length(), this.computer.cpuCapacity(), false);
        final Screen screen = new Screen();
        build.begin(0L);
        for (int now = 0; now <= ticks * 9 / 10; now++) {
            build.advance(now, screen);
        }

        assertTrue(screen.lines.get(1).text().matches("\\[1/2] Monitor\\.sgs +\\d\\.\\d s"), screen.lines.toString());
        assertEquals("[2/2] Shelf.sgs", screen.lines.get(2).text(), screen.lines.toString());
        assertTrue(screen.lines.get(3).text().matches("\\[#{17,19}\\.+] \\d\\d%"), screen.lines.toString());
        assertEquals("", screen.lines.get(4).text());

        for (int now = ticks; now < ticks + LATE && !build.over(); now++) {
            build.advance(now, screen);
        }

        assertTrue(screen.lines.get(3).text().endsWith("100%"), screen.lines.toString());
        assertTrue(screen.lines.stream().noneMatch(line -> line.text().contains("Ctrl+C")), screen.lines.toString());
    }

    /** What a build says goes along a pipe or into a file, neither of which has a terminal to hold meanwhile. */
    @Test
    void compile_intoAFileEndsWithTheLine() {
        this.computer.add(SigmaCommands.COMPILER);
        this.computer.files.put("Monitor.sgs", SCRIPT);
        final CliShell.Response said = this.shell.run("sgsc Monitor.sgs > build.log", this.computer);

        assertNull(said.started());
        assertTrue(this.computer.files.containsKey("Monitor.asm"), said.lines().toString());
        assertTrue(this.computer.files.getOrDefault("build.log", "").contains("wrote Monitor.asm"),
                this.computer.files.toString());
    }

    /** Ctrl+C ends a build with everything as it was. */
    @Test
    void compile_interruptedWritesNothing() {
        this.computer.add(SigmaCommands.COMPILER);
        this.computer.files.put("Monitor.sgs", SCRIPT);
        final ITtyProcess build = this.shell.run("sgsc Monitor.sgs", this.computer).started();
        final Screen screen = new Screen();
        build.begin(0L);
        build.advance(1L, screen);

        build.interrupt(2L, screen);

        assertTrue(build.over());
        assertEquals("^C", screen.lines.getLast().text(), screen.lines.toString());
        assertFalse(this.computer.files.containsKey("Monitor.asm"));
    }

    @Test
    void run_hasNoSigmaVerbsUntilThePackagesAreInstalled() {
        this.computer.files.put("Monitor.sgs", SCRIPT);
        assertTrue(this.run("sgsc Monitor.sgs").contains("Bad command or file name"));
        assertTrue(this.run("sigma ps").contains("Bad command or file name"));
    }

    /** The smaller language's compiler is its own package, and brings its own verb with it. */
    @Test
    void scc_isNotThereUntilItsOwnPackageIs() {
        this.computer.files.put("Watch.sg", SUBSET);
        assertTrue(this.run("scc Watch.sg").contains("Bad command or file name"));
        this.computer.add(SigmaCommands.SUBSET_COMPILER);
        assertTrue(this.run("scc Watch.sg").contains("wrote Watch.asm"));
    }

    /** Each compiler builds its own language: a file of the other is refused, naming the compiler that builds it. */
    @Test
    void eachCompiler_refusesTheOtherLanguagesFile() {
        this.computer.add(SigmaCommands.SUBSET_COMPILER);
        this.computer.add(SigmaCommands.COMPILER);
        this.computer.files.put("Watch.sg", SUBSET);
        this.computer.files.put("Monitor.sgs", SCRIPT);
        final String sharpOfSigma = this.run("sgsc Watch.sg");
        assertTrue(sharpOfSigma.contains("build it with scc"), sharpOfSigma);
        final String sigmaOfSharp = this.run("scc Monitor.sgs");
        assertTrue(sigmaOfSharp.contains("build it with sgsc"), sigmaOfSharp);
        assertFalse(this.computer.files.containsKey("Watch.asm") || this.computer.files.containsKey("Monitor.asm"));
    }

    private static final String BEEPER = """
            using System.IO.*;
            using System.Sound.*;
            namespace Tests;
            class Beeper { static void Main() { Sound.Beep(880, 200); } }
            """;

    private static final String DEBUGGED = """
            using System.IO.*;
            namespace Plant;
            class Plant {
                static void Main() {
                    long logs = 41;
            #if DEBUG
                    Console.PrintLine("only when debugging");
            #endif
                    Console.PrintLine("" + logs);
                }
            }
            """;

    /** --debug writes the lines the debugger reads, defines DEBUG for the directives, and says how to debug it. */
    @Test
    void sgsc_debugWritesTheDebuggersLinesAndDefinesDebug() {
        this.computer.add(SigmaCommands.COMPILER);
        this.computer.files.put("Plant.sgs", DEBUGGED);
        final String said = this.run("sgsc --debug Plant.sgs");
        assertTrue(said.contains("wrote Plant.asm with its lines for the debugger"), said);
        assertTrue(said.contains("debug it with: sgdb Plant.asm"), said);
        final String listing = this.computer.files.get("Plant.asm");
        assertTrue(listing.contains(".local slot 0 logs long"), listing);
        assertTrue(listing.contains("only when debugging"), listing);
        assertTrue(this.run("sgsc Plant.sgs").contains("run it with"));
        assertFalse(this.computer.files.get("Plant.asm").contains("only when debugging"));
        assertFalse(this.computer.files.get("Plant.asm").contains(".local"));
    }

    /** The compiler says which it is before anything else, by the version of the package installed. */
    @Test
    void sgsc_firstSaysWhichCompilerItIs() {
        this.computer.add(SigmaCommands.COMPILER);
        this.computer.files.put("Beeper.sgs", BEEPER);
        assertTrue(this.run("sgsc Beeper.sgs").startsWith("Σ# Compiler 3.0\n"));
        this.computer.versions.put(SigmaCommands.COMPILER, "1.0");
        assertTrue(this.run("sgsc Beeper.sgs").startsWith("Σ# Compiler 1.0\n"));
    }

    /** --lang holds a build to an older version, which is refused what came later. */
    @Test
    void sgsc_langHoldsTheBuildToThatVersion() {
        this.computer.add(SigmaCommands.COMPILER);
        this.computer.files.put("Beeper.sgs", BEEPER);
        final String said = this.run("sgsc --lang 1 Beeper.sgs");
        assertTrue(said.contains("error S3057: 'Sound' needs Σ# 2; this project is Σ# 1"), said);
        assertFalse(this.computer.files.containsKey("Beeper.asm"));
        assertTrue(this.run("sgsc --lang 2 Beeper.sgs").contains("wrote Beeper.asm"));
    }

    /** An installed compiler is the ceiling: an older one builds at its own version and cannot be asked above it. */
    @Test
    void sgsc_atAnOlderPackage_buildsAtItsVersionAndRefusesANewerOne() {
        this.computer.add(SigmaCommands.COMPILER);
        this.computer.versions.put(SigmaCommands.COMPILER, "1.0");
        this.computer.files.put("Beeper.sgs", BEEPER);
        assertTrue(this.run("sgsc Beeper.sgs").contains("'Sound' needs Σ# 2; this project is Σ# 1"));
        assertTrue(this.run("sgsc --lang 2 Beeper.sgs")
                .contains("sgsc: this compiler knows Σ# 1 at most; Σ# 2 needs a newer one"));
    }

    @Test
    void sgsc_langOfNoVersionThereIs_isRefused() {
        this.computer.add(SigmaCommands.COMPILER);
        this.computer.files.put("Beeper.sgs", BEEPER);
        assertTrue(errored("sgsc --lang 9 Beeper.sgs"));
        assertTrue(this.run("sgsc --lang two Beeper.sgs").contains("'two' is not a version of Σ#; there are 1 to 3"));
    }

    /** A program of the smaller language is built for the oldest machine, and so runs on every later one. */
    @Test
    void scc_buildsForTheOldestMachineWithoutBeingAsked() {
        this.computer.add(SigmaCommands.SUBSET_COMPILER);
        this.computer.files.put("Watch.sg", SUBSET);
        this.run("scc Watch.sg");
        assertTrue(this.computer.files.get("Watch.asm").contains(".arch jsc:ia_16"),
                this.computer.files.get("Watch.asm"));
    }

    /** The bigger language starts where its library does, and is never built for the oldest machine. */
    @Test
    void sgsc_buildsForTheMachinesItsLibraryNeeds() {
        this.computer.add(SigmaCommands.COMPILER);
        this.computer.files.put("Monitor.sgs", SCRIPT);
        this.run("sgsc Monitor.sgs");
        assertTrue(this.computer.files.get("Monitor.asm").contains(".arch jsc:x86\n"),
                this.computer.files.get("Monitor.asm"));
    }

    @Test
    void scc_refusesWhatIsOutsideTheSmallerLanguage() {
        this.computer.add(SigmaCommands.SUBSET_COMPILER);
        this.computer.files.put("Watch.sg", """
                using Standard.*;
                namespace Tests;
                class Watch : Script {
                    public override void OnTick() { int[] n = new int[2]; foreach (int x in n) { } }
                }
                """);
        assertTrue(this.errored("scc Watch.sg"));
        assertFalse(this.computer.files.containsKey("Watch.asm"));
    }

    /** The oldest machines run the smaller language only, so the bigger one cannot be built for them. */
    @Test
    void sgsc_willNotBuildForTheIsaThatRunsSigmaOnly() {
        this.computer.add(SigmaCommands.COMPILER);
        this.computer.files.put("Monitor.sgs", SCRIPT);
        assertTrue(this.run("sgsc Monitor.sgs --arch IA-16").contains("scc"));
        assertFalse(this.computer.files.containsKey("Monitor.asm"));
    }

    @Test
    void scc_buildsForTheIsaThatRunsSigmaOnly() {
        this.computer.add(SigmaCommands.SUBSET_COMPILER);
        this.computer.files.put("Watch.sg", SUBSET);
        assertTrue(this.run("scc Watch.sg --arch IA-16").contains("wrote Watch.asm"));
    }

    @Test
    void sgpack_isNotThereUntilTheRuntimeIs() {
        assertTrue(this.run("sgpack init").contains("Bad command or file name"));
    }

    @Test
    void sgpackInit_writesAManifestThatIsAlreadyValid() {
        this.computer.add(SigmaCommands.RUNTIME);
        assertTrue(this.run("sgpack init stockwatch").contains("wrote package.cpk"));
        final dev.jstech.computers.sigma.pack.Manifest made =
                dev.jstech.computers.sigma.pack.Manifest.read(this.computer.files.get("package.cpk"));
        assertEquals("stockwatch", made.name());
        assertEquals("stockwatch.asm", made.entry());
        assertTrue(made.problems().isEmpty(), () -> made.problems().toString());
    }

    @Test
    void sgpackInit_refusesToPaveOverOneThatIsAlreadyThere() {
        this.computer.add(SigmaCommands.RUNTIME);
        this.computer.files.put("package.cpk", "name: mine\n");
        assertTrue(this.errored("sgpack init other"));
        // Whatever the player had written in it is still there.
        assertEquals("name: mine\n", this.computer.files.get("package.cpk"));
    }

    @Test
    void sgpackInit_namesTheProgramAStudioBuilt() {
        this.computer.add(SigmaCommands.RUNTIME);
        assertTrue(this.run("sgpack init Restock bin/Release/Restock.exe").contains("wrote package.cpk"));
        final dev.jstech.computers.sigma.pack.Manifest made =
                dev.jstech.computers.sigma.pack.Manifest.read(this.computer.files.get("package.cpk"));
        assertEquals("bin/Release/Restock.exe", made.entry());
        assertEquals(List.of("bin/Release/Restock.exe"), made.files());
        assertTrue(made.problems().isEmpty(), () -> made.problems().toString());
    }

    @Test
    void sgpackInit_withAProgramPutsItInPlaceOfTheOneAManifestNamed() {
        this.computer.add(SigmaCommands.RUNTIME);
        this.computer.files.put("package.cpk", """
                name: report
                version: 1.0.0
                house: me
                entry: report.asm
                ram: 1
                file: report.asm
                file: readme.txt
                """);
        assertTrue(this.run("sgpack init report bin/Debug/report.exe").contains("wrote package.cpk"));
        final dev.jstech.computers.sigma.pack.Manifest made =
                dev.jstech.computers.sigma.pack.Manifest.read(this.computer.files.get("package.cpk"));
        assertEquals("bin/Debug/report.exe", made.entry());
        assertEquals(List.of("bin/Debug/report.exe", "readme.txt"), made.files());
        assertEquals("me", made.house());
    }

    @Test
    void sgpackBuild_putsEveryNamedFileIntoOnePieceOfReadableText() {
        this.computer.add(SigmaCommands.RUNTIME);
        this.computer.files.put("package.cpk", """
                name: stockwatch
                version: 1.0.0
                house: jvpts11
                entry: stockwatch.asm
                icon: bell
                ram: 1
                file: stockwatch.asm
                file: readme.txt
                """);
        this.computer.files.put("stockwatch.asm", ".asm 1\n.start Watcher script\n");
        this.computer.files.put("readme.txt", "Watches the iron.\n");
        assertTrue(this.run("sgpack build").contains("built stockwatch-1.0.0.cpk"));
        final String packed = this.computer.files.get("stockwatch-1.0.0.cpk");
        assertTrue(packed.startsWith(".pkg 1\n"), packed);
        assertTrue(packed.contains(".start Watcher script"), packed);
        assertTrue(packed.contains("Watches the iron."), packed);
    }

    @Test
    void sgpackBuild_saysWhichFileIsMissingRatherThanBuildingHalfAPackage() {
        this.computer.add(SigmaCommands.RUNTIME);
        this.computer.files.put("package.cpk", """
                name: stockwatch
                version: 1.0.0
                entry: stockwatch.asm
                file: stockwatch.asm
                file: readme.txt
                """);
        this.computer.files.put("stockwatch.asm", ".asm 1\n");
        assertTrue(this.run("sgpack build").contains("readme.txt"));
        assertFalse(this.computer.files.containsKey("stockwatch-1.0.0.cpk"),
                "nothing half-built is left behind");
    }

    @Test
    void sgpackBuild_namesEveryLineOfTheManifestThatNeedsFixing() {
        this.computer.add(SigmaCommands.RUNTIME);
        this.computer.files.put("package.cpk", """
                name: Stock Watch
                version: 1
                entry: watch.sgs
                icon: sparkle
                ram: 0
                file: watch.sgs
                """);
        this.computer.files.put("watch.sgs", "class W { }\n");
        final String said = this.run("sgpack build");
        assertTrue(said.contains("name:"), said);
        assertTrue(said.contains("version:"), said);
        assertTrue(said.contains("icon:"), said);
    }

    @Test
    void sgpackBuild_asksForAManifestWhenThereIsNone() {
        this.computer.add(SigmaCommands.RUNTIME);
        assertTrue(this.run("sgpack build").contains("sgpack init"));
    }

    @Test
    void compile_writesTheAssemblyBesideTheSource() {
        this.computer.add(SigmaCommands.COMPILER);
        this.computer.files.put("Monitor.sgs", SCRIPT);
        assertTrue(this.run("sgsc Monitor.sgs").contains("wrote Monitor.asm"));
        assertTrue(this.computer.files.get("Monitor.asm").startsWith(".asm 3"));
        assertTrue(this.computer.files.get("Monitor.asm").contains(".arch jsc:x86"));
        assertTrue(this.computer.files.get("Monitor.asm").contains(".start Tests.Monitor"));
    }

    @Test
    void compile_leftAlone_buildsForTheOldestIsaThatRunsIt() {
        this.computer.add(SigmaCommands.COMPILER);
        this.computer.files.put("Monitor.sgs", SCRIPT);
        this.run("sgsc Monitor.sgs");
        assertTrue(this.computer.files.get("Monitor.asm").contains(".arch jsc:x86\n"),
                "a program nobody asked anything of runs on every machine it could have: "
                        + this.computer.files.get("Monitor.asm"));
    }

    @Test
    void compile_withAnIsaAsked_buildsForThatOne() {
        this.computer.add(SigmaCommands.COMPILER);
        this.computer.files.put("Monitor.sgs", SCRIPT);
        this.run("sgsc Monitor.sgs --arch jsc:x86_64");
        assertTrue(this.computer.files.get("Monitor.asm").contains(".arch jsc:x86_64"));
    }

    @Test
    void compile_withAnIsaAskedByName_buildsForThatOne() {
        this.computer.add(SigmaCommands.COMPILER);
        this.computer.files.put("Monitor.sgs", SCRIPT);
        this.run("sgsc Monitor.sgs --arch x86-64");
        assertTrue(this.computer.files.get("Monitor.asm").contains(".arch jsc:x86_64"));
    }

    @Test
    void compile_withAnIsaNothingAnswersTo_writesNothing() {
        this.computer.add(SigmaCommands.COMPILER);
        this.computer.files.put("Monitor.sgs", SCRIPT);
        final String said = this.run("sgsc Monitor.sgs --arch risc");
        assertTrue(said.contains("no instruction set is called 'risc'"), said);
        assertTrue(said.contains("x86-64"), "it says what there is instead: " + said);
        assertFalse(this.computer.files.containsKey("Monitor.asm"), "and nothing was written");
    }

    @Test
    void compile_saysHowToRunWhatItWrote() {
        this.computer.add(SigmaCommands.COMPILER);
        this.computer.files.put("Monitor.sgs", SCRIPT);
        assertTrue(this.run("sgsc Monitor.sgs").contains("run it with: sigma run Monitor.asm"));
        assertFalse(this.run("sgsc Missing.sgs").contains("run it with"));
    }

    /**
     * A Vintage machine can never hold the runtime, so scc teaches the way that machine really runs what it
     * wrote: by its own name, no extension, exactly as a program of that machine's day was started.
     */
    @Test
    void compile_onAVintageDosMachine_saysToRunItByName() {
        this.computer.add(SigmaCommands.SUBSET_COMPILER);
        this.computer.era = HardwareEra.VINTAGE;
        this.computer.platform = Platform.MC_DOS;
        this.computer.files.put("Watch.sg", SUBSET);
        assertTrue(this.run("scc Watch.sg").contains("run it with: Watch"));
        assertFalse(this.run("scc Watch.sg").contains("sigma run"));
    }

    /** The same machine on UNIX teaches the shell's own way instead: the current directory spelled out. */
    @Test
    void compile_onAVintageUnixMachine_saysToRunItFromTheCurrentDirectory() {
        this.computer.add(SigmaCommands.SUBSET_COMPILER);
        this.computer.era = HardwareEra.VINTAGE;
        this.computer.platform = Platform.UNIX;
        this.computer.files.put("Watch.sg", SUBSET);
        assertTrue(this.run("scc Watch.sg").contains("run it with: ./Watch"));
    }

    /** A target already inside a folder is run exactly as written, with no extra './' put in front of it. */
    @Test
    void compile_onAVintageUnixMachine_withATargetInAFolder_runsItAsWritten() {
        this.computer.add(SigmaCommands.SUBSET_COMPILER);
        this.computer.era = HardwareEra.VINTAGE;
        this.computer.platform = Platform.UNIX;
        this.computer.files.put("disk/Watch.sg", SUBSET);
        assertTrue(this.run("scc disk/Watch.sg").contains("run it with: disk/Watch"));
    }

    /** Off a Vintage machine, the runtime's own verb is the way, since the runtime can be installed there. */
    @Test
    void compile_offAVintageMachine_saysTheRuntimesVerb() {
        this.computer.add(SigmaCommands.SUBSET_COMPILER);
        this.computer.platform = Platform.MC_DOS;
        this.computer.files.put("Watch.sg", SUBSET);
        assertTrue(this.run("scc Watch.sg").contains("run it with: sigma run Watch.asm"));
    }

    @Test
    void compile_writesWhereItWasToldTo() {
        this.computer.add(SigmaCommands.COMPILER);
        this.computer.files.put("Monitor.sgs", SCRIPT);
        assertTrue(this.run("sgsc Monitor.sgs -o build.asm").contains("wrote build.asm"));
        assertTrue(this.computer.files.containsKey("build.asm"));
        assertFalse(this.computer.files.containsKey("Monitor.asm"));
    }

    @Test
    void compile_saysWhatIsWrongAndWritesNothing() {
        this.computer.add(SigmaCommands.COMPILER);
        this.computer.files.put("Bad.sgs", "class C { void M() { int n = \"text\"; } }\n");
        final String out = this.run("sgsc Bad.sgs");
        assertTrue(out.contains("Bad.sgs("), out);
        assertTrue(out.contains("nothing was written"), out);
        assertFalse(this.computer.files.containsKey("Bad.asm"));
    }

    @Test
    void compile_namesTheFileTheMistakeIsIn() {
        this.computer.add(SigmaCommands.COMPILER);
        this.computer.files.put("disk/Bad.sgs", "class C { void M() { nope(); } }\n");
        assertTrue(this.run("sgsc disk/Bad.sgs").contains("Bad.sgs("));
    }

    @Test
    void compile_saysSoWhenThereIsNoSuchFile() {
        this.computer.add(SigmaCommands.COMPILER);
        assertTrue(this.run("sgsc Missing.sgs").contains("no such file"));
    }

    @Test
    void compile_asksForAFileWhenGivenNone() {
        this.computer.add(SigmaCommands.COMPILER);
        assertTrue(this.run("sgsc").contains("usage: sgsc"));
    }

    @Test
    void sigma_listsWhatIsRunningAndSaysWhenNothingIs() {
        this.computer.add(SigmaCommands.RUNTIME);
        assertTrue(this.run("sigma ps").contains("no Σ# programs are running"));
        this.computer.running.add(new ICliComputer.SigmaProcess(1, "Monitor", "running", 2048, 65536));
        final String out = this.run("sigma ps");
        assertTrue(out.contains("Monitor"), out);
        assertTrue(out.contains("2 KB of 64 KB"), out);
    }

    @Test
    void sigma_listsAProgramWithNoNameOfItsOwnByItsFile() {
        this.computer.add(SigmaCommands.RUNTIME);
        this.computer.running.add(new ICliComputer.SigmaProcess(1, "sigma", "parked", 2048, 65536,
                "C:\\scores\\Scores.asm"));
        final String out = this.run("sigma ps");
        assertTrue(out.contains("Scores.asm"), out);
        assertFalse(out.contains("C:"), out);
    }

    @Test
    void sigma_printsWhatAProgramWroteWhileNobodyWasThere() {
        this.computer.add(SigmaCommands.RUNTIME);
        this.computer.printed.put(1000, List.of(Text.literal("postcard from Ember"),
                Text.literal("postcard from Oslo")));
        this.computer.printed.put(1001, List.of());
        final String out = this.run("sigma log 1000");
        assertTrue(out.contains("postcard from Ember") && out.contains("postcard from Oslo"), out);
        assertTrue(this.run("sigma log 1001").contains("1001 has printed nothing"));
        assertTrue(this.run("sigma log 7").contains("nothing is running as 7"));
        assertTrue(this.run("sigma log").contains("usage: sigma log <id>"));
    }

    @Test
    void sigma_startsAProgramAndHandsOnTheRoomItWasAskedFor() {
        this.computer.add(SigmaCommands.RUNTIME);
        assertTrue(this.run("sigma run Monitor.asm --heap 16M").contains("started"));
        assertEquals("Monitor.asm", this.computer.started);
        assertEquals(16, this.computer.startedHeap);
    }

    @Test
    void sigma_letsTheComputerDecideTheRoomWhenNoneIsAsked() {
        this.computer.add(SigmaCommands.RUNTIME);
        this.run("sigma run Monitor.asm");
        assertEquals(0, this.computer.startedHeap);
    }

    @Test
    void sigma_stopsOneByTheNumberItWasListedUnder() {
        this.computer.add(SigmaCommands.RUNTIME);
        assertTrue(this.run("sigma stop 3").contains("stopped 3"));
        assertEquals(3, this.computer.stopped);
        assertTrue(errored("sigma stop"));
    }

    @Test
    void sigma_saysHowItIsUsedWhenGivenSomethingElse() {
        this.computer.add(SigmaCommands.RUNTIME);
        assertTrue(this.run("sigma frobnicate").contains("usage: sigma"));
    }

    /** What a build drew, kept in order. */
    private static final class Screen implements ITtySink {

        private final List<CliLine> lines = new ArrayList<>();

        @Override
        public void line(final CliLine line) {
            this.lines.add(line);
        }

        @Override
        public void redraw(final CliLine line) {
            this.redraw(line, 1);
        }

        @Override
        public void redraw(final CliLine line, final int fromLast) {
            this.lines.set(this.lines.size() - fromLast, line);
        }
    }

    /**
     * A computer with only the parts the Σ# commands reach: a name to sign a package with, a disk, the programs it has
     * installed, and a note of what it was asked to run.
     */
    private static final class Fake implements ICliComputer {

        private final Map<String, String> files = new LinkedHashMap<>();
        private final Map<String, String> versions = new LinkedHashMap<>();
        private final List<ProgramInfo> installed = new ArrayList<>();
        private final List<SigmaProcess> running = new ArrayList<>();
        private final Map<Integer, List<Text>> printed = new LinkedHashMap<>();
        private String started;
        private int startedHeap = -1;
        private int stopped = -1;
        private Platform platform = Platform.LINUX;
        private Era era = HardwareEra.STANDARD;

        void add(final String id) {
            this.installed.add(new ProgramInfo(id.substring(id.indexOf(':') + 1), id));
        }

        @Override public String name() {
            return "TEST-PC";
        }

        @Override public Platform platform() {
            return this.platform;
        }

        @Override public Era era() {
            return this.era;
        }

        @Override public List<ProgramInfo> programs() {
            return List.copyOf(this.installed);
        }

        @Override public String installedVersion(final String programId) {
            return this.versions.getOrDefault(programId, "");
        }

        @Override public FsResult readFile(final String path) {
            final String held = this.files.get(path);
            return held == null ? FsResult.fail("no such file: " + path) : FsResult.content(held);
        }

        @Override public FsResult writeFile(final String path, final String content) {
            this.files.put(path, content);
            return FsResult.ok("wrote " + path);
        }

        @Override public List<SigmaProcess> sigmaProcesses() {
            return List.copyOf(this.running);
        }

        @Override public List<Text> sigmaLog(final int id) {
            return this.printed.get(id);
        }

        @Override public OpResult startSigma(final String path, final int heapMb) {
            this.started = path;
            this.startedHeap = heapMb;
            return OpResult.ok("started " + path);
        }

        @Override public OpResult stopSigma(final int id) {
            this.stopped = id;
            return OpResult.ok("stopped " + id);
        }
    }
}
