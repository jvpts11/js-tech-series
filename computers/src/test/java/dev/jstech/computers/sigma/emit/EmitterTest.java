/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.sigma.emit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.sigma.SigmaCompiler;
import dev.jstech.computers.sigma.SourceFile;
import dev.jstech.computers.vm.listing.AsmReader;
import dev.jstech.computers.vm.listing.AsmWriter;
import dev.jstech.computers.vm.listing.ListingProblem;
import dev.jstech.computers.vm.program.IHost;
import dev.jstech.computers.vm.program.Process;
import dev.jstech.computers.vm.program.ProgramImage;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class EmitterTest {

    /* The memory a program run here is given, and how many steps it may take before it has to have finished. */
    private static final long ROOM = 64L * 1024;
    private static final int PLENTY = 1_000_000;
    private static final String ENTRY = """
                public void OnInit() { }
                public void OnTick() { }
                public void OnDestroy() { }
            """;

    /** What every file starts with, on one line so the sources keep their line numbers. */
    private static final String PRELUDE = "using System.*; using System.IO.*; using System.Collections.*; "
            + "using System.Utils.*; using System.Machine.*; using System.Network.*; using System.Operations.*; "
            + "using Standard.*; namespace Tests; ";

    private static SigmaCompiler.Result build(final String source) {
        return SigmaCompiler.compile(List.of(new SourceFile("Monitor.sgs", PRELUDE + source)));
    }

    /** Compiles the members as a whole script and hands back the listing. */
    private static String compile(final String members) {
        return compile("", members);
    }

    /** The same, with whatever the script needs declared beside it. */
    private static String compile(final String before, final String members) {
        final SigmaCompiler.Result result =
                build(before + "class Monitor : IScript {\n" + members + ENTRY + "}\n");
        assertTrue(result.ok(), () -> String.join("\n", result.lines()));
        return result.assembly();
    }

    /** The lines of one method, with the spacing squeezed out and the notes dropped. */
    private static List<String> bodyOf(final String listing, final String name) {
        final List<String> body = new ArrayList<>();
        boolean inside = false;
        for (final String raw : listing.split("\n", -1)) {
            final String line = raw.strip();
            if (line.startsWith(".method")) {
                inside = line.contains(" " + name + "(");
                continue;
            }
            if (line.startsWith(".")) {
                inside = false;
            } else if (inside && !line.isBlank()) {
                body.add(line.replaceAll("\\s+", " "));
            }
        }
        return body;
    }

    @Test
    void emit_putsAValueInAPlaceAndReadsItBack() {
        assertEquals(List.of("ldc.i4 1", "stloc 0", "ldloc 0", "stloc 1", "ret"),
                bodyOf(compile("    void M() { int a = 1; int b = a; }\n"), "M"));
    }

    @Test
    void emit_writesEveryConstructorAsCtorAndCallsTheOneItChainsTo() {
        final String listing = compile("""
                class Base { public Base(int a) { } }
                class Below : Base { public Below() : base(1) { } }
                """, "");
        assertTrue(listing.contains(".method void .ctor(int) slots"), listing);
        assertTrue(listing.contains(".method void .ctor() slots"), listing);
        assertTrue(bodyOf(listing, ".ctor").contains("call Tests.Base..ctor(int) -> void"), listing);
    }

    @Test
    void emit_widensANumberWhereItHasTo() {
        assertEquals(List.of("ldc.i4 1", "conv.r8", "stloc 0", "ret"),
                bodyOf(compile("    void M() { double d = 1; }\n"), "M"));
    }

    @Test
    void emit_turnsAChoiceIntoBranches() {
        assertEquals(List.of("ldc.i4 0", "stloc 1", "ldloc 0", "brfalse L1", "ldc.i4 1", "stloc 1",
                        "br L2", "L1: ldc.i4 2", "stloc 1", "L2: ret"),
                bodyOf(compile("    void M(bool b) { int n = 0; if (b) { n = 1; } else { n = 2; } }\n"), "M"));
    }

    @Test
    void emit_turnsALoopIntoATestAndAJumpBack() {
        assertEquals(List.of("L1: ldc.i4 1", "brfalse L2", "br L2", "br L1", "L2: ret"),
                bodyOf(compile("    void M() { while (true) { break; } }\n"), "M"));
    }

    @Test
    void emit_countsItsWayThroughAForeach() {
        assertEquals(List.of("ldc.i4 2", "newarr int", "stloc 0",
                        "ldloc 0", "stloc 1", "ldc.i4 0", "stloc 2",
                        "L1: ldloc 2", "ldloc 1", "ldlen", "bge L3",
                        "ldloc 1", "ldloc 2", "ldelem", "stloc 3",
                        "L2: ldloc 2", "ldc.i4 1", "add", "stloc 2", "br L1", "L3: ret"),
                bodyOf(compile("    void M() { int[] a = new int[2]; foreach (int x in a) { } }\n"), "M"));
    }

    @Test
    void emit_testsEveryLabelOfASwitchBeforeAnySectionRuns() {
        assertEquals(List.of("ldloc 0", "stloc 1", "ldloc 1", "ldc.i4 1", "beq L2", "br L3",
                        "L2: br L1", "L3: br L1", "L1: ret"),
                bodyOf(compile("    void M(int n) { switch (n) { case 1: break; default: break; } }\n"), "M"));
    }

    @Test
    void emit_leavesTheRightSideOfAndUnrunWhenTheLeftSettlesIt() {
        assertEquals(List.of("ldloc 0", "brfalse L1", "ldloc 1", "br L2", "L1: ldc.i4 0",
                        "L2: stloc 2", "ret"),
                bodyOf(compile("    void M(bool a, bool b) { bool c = a && b; }\n"), "M"));
    }

    @Test
    void emit_asksTheRuntimeToPutTextTogether() {
        assertEquals(List.of("ldstr \"a\"", "ldc.i4 1", "call string.Concat(string, int) -> string",
                        "stloc 0", "ret"),
                bodyOf(compile("    void M() { string s = \"a\" + 1; }\n"), "M"));
    }

    @Test
    void emit_writesAComparisonAndTheOnesThatAreItsOpposite() {
        assertEquals(List.of("ldc.i4 1", "ldc.i4 2", "clt", "stloc 0", "ret"),
                bodyOf(compile("    void M() { bool b = 1 < 2; }\n"), "M"));
        assertEquals(List.of("ldc.i4 1", "ldc.i4 2", "cgt", "ldc.i4 0", "ceq", "stloc 0", "ret"),
                bodyOf(compile("    void M() { bool b = 1 <= 2; }\n"), "M"));
    }

    @Test
    void emit_readsAFieldThroughTheObjectItBelongsTo() {
        final String listing = compile("    int threshold = 5;\n    void M() { int n = threshold; }\n");
        assertEquals(List.of("ldthis", "ldfld threshold", "stloc 0", "ret"), bodyOf(listing, "M"));
        assertTrue(listing.contains(".field int threshold"), listing);
    }

    @Test
    void emit_putsAFieldsStartingValueInAMethodOfTheTypeItself() {
        final String listing = compile("    int threshold = 5;\n");
        assertEquals(List.of("ldthis", "ldc.i4 5", "stfld threshold", "ret"), bodyOf(listing, ".ctor"));
    }

    @Test
    void emit_storesWhatAMethodFilledInAfterTheCall() {
        final String listing = compile("""
                    bool Find(out int value) { value = 0; return true; }
                    void M() { int a; Find(out a); }
                """);
        assertEquals(List.of("ldc.i4 0", "stloc 0", "ldc.i4 1", "ret"), bodyOf(listing, "Find"));
        assertEquals(List.of("ldthis", "call Tests.Monitor.Find(out int) -> bool", "stloc 0", "pop", "ret"),
                bodyOf(listing, "M"));
    }

    @Test
    void emit_joinsAHandlerToAnEventAndCallsThroughIt() {
        final String listing = compile("delegate void Handler(int v);\n", """
                    public event Handler Changed;
                    void OnValue(int v) { }
                    void M() { Changed += OnValue; Changed(1); }
                """);
        assertEquals(List.of("ldthis", "dup", "ldfld Changed", "ldthis",
                        "ldfn Tests.Monitor.OnValue(int) -> void",
                        "call Delegate.Combine(Tests.Handler, Tests.Handler) -> Tests.Handler", "stfld Changed",
                        "ldthis", "ldfld Changed", "ldc.i4 1", "callvirt Tests.Handler.Invoke(int) -> void", "ret"),
                bodyOf(listing, "M"));
    }

    @Test
    void emit_makesALambdaIntoAMethodOfItsOwn() {
        final String listing = compile("delegate int Count(string t);\n", """
                    void Use(Count c) { }
                    void M() { Use((t) => t.Length); }
                """);
        assertEquals(List.of("ldthis", "ldthis", "ldfn Tests.Monitor.0lambda1(string) -> int",
                        "call Tests.Monitor.Use(Tests.Count) -> void", "ret"), bodyOf(listing, "M"));
        assertEquals(List.of("ldloc 0", "ldfld string.Length", "ret"), bodyOf(listing, "0lambda1"));
    }

    @Test
    void emit_movesAVariableALambdaKeepsIntoAnObjectTheyShare() {
        final String listing = compile("delegate int Count(string t);\n", """
                    void Use(Count c) { }
                    void M() { int limit = 5; Use((t) => t.Length + limit); }
                """);
        assertTrue(listing.contains(".class 0closure1"), listing);
        assertTrue(listing.contains(".field int limit"), listing);
        assertEquals(List.of("newobj 0closure1()", "stloc 0",
                        "ldloc 0", "ldc.i4 5", "stfld 0closure1.limit",
                        "ldthis", "ldloc 0", "ldfn 0closure1.0lambda1(string) -> int",
                        "call Tests.Monitor.Use(Tests.Count) -> void", "ret"),
                bodyOf(listing, "M"));
        assertEquals(List.of("ldloc 0", "ldfld string.Length", "ldthis", "ldfld 0closure1.limit",
                        "add", "ret"), bodyOf(listing, "0lambda1"));
    }

    @Test
    void emit_startsACapturedStructLocalAsAnEmptyStruct() {
        final String listing = compile("delegate int Count(string t);\nstruct Vec { public int X; }\n", """
                    void Use(Count c) { }
                    void M() { Vec v; Use((t) => v.X); }
                """);
        assertTrue(bodyOf(listing, "M").stream().anyMatch(line -> line.startsWith("newobj Tests.Vec")), listing);
    }

    @Test
    void emit_putsTheObjectUnderAnOutValueStoredToAnInstanceField() {
        final String listing = compile("""
                    int stored;
                    bool Find(out int value) { value = 0; return true; }
                    void M() { Find(out stored); }
                """);
        final List<String> body = bodyOf(listing, "M");
        assertEquals(2, body.stream().filter("ldthis"::equals).count(), listing);
        assertTrue(body.stream().anyMatch(line -> line.startsWith("stfld")), listing);
    }

    @Test
    void emit_chainsToTheConstructorWhoseTypesFitNotJustTheFirstOfThatSize() {
        final String listing = compile("""
                class Foo {
                    public Foo(int a) { }
                    public Foo(string s) { }
                    public Foo() : this("x") { }
                }
                """, "");
        final List<String> body = bodyOf(listing, ".ctor");
        assertTrue(body.contains("call Tests.Foo..ctor(string) -> void"), listing);
        assertFalse(body.contains("call Tests.Foo..ctor(int) -> void"), listing);
    }

    @Test
    void emit_keepsAVariableALambdaReadsOnlyInsideAStringHole() {
        // Read only through ${...}, the variable was left in a slot of the lambda's own frame, which holds nothing.
        final String listing = compile("delegate string Label(string t);\n", """
                    void Use(Label l) { }
                    void M() { int count = 3; Use((t) => $"{t}: {count}"); }
                """);
        assertTrue(listing.contains(".class 0closure1"), listing);
        assertTrue(listing.contains(".field int count"), listing);
        assertTrue(bodyOf(listing, "0lambda1").contains("ldfld 0closure1.count"), listing);
    }

    @Test
    void emit_disposingAFieldClearsTheFieldOfTheObjectThatHoldsIt() {
        final String listing = compile("class Box { }\n", """
                    Box held = new Box();
                    void M() { dispose held; }
                """);
        // What the null is stored into is this object, not the box the field held.
        final List<String> body = bodyOf(listing, "M");
        final int store = body.indexOf("stfld held");
        assertTrue(store >= 2 && body.get(store - 1).equals("ldnull") && body.get(store - 2).equals("ldthis"),
                "the holder goes on the stack, then the null, then the store; got " + body);
    }

    @Test
    void emit_letsALambdaReachBothWhatItKeptAndTheObjectItWasWrittenIn() {
        final String listing = compile("delegate int Count(string t);\n", """
                    int threshold = 5;
                    void Use(Count c) { }
                    void M() { int limit = 1; Use((t) => limit + threshold); }
                """);
        assertTrue(listing.contains(".field Tests.Monitor 0this"), listing);
        assertEquals(List.of("ldthis", "ldfld 0closure1.limit",
                        "ldthis", "ldfld 0closure1.0this", "ldfld threshold", "add", "ret"),
                bodyOf(listing, "0lambda1"));
    }

    @Test
    void emit_writesThroughTheSharedObjectSoBothSidesSeeTheChange() {
        final String listing = compile("delegate int Count(string t);\n", """
                    void Use(Count c) { }
                    void M() { int limit = 1; Use((t) => limit); limit = 2; }
                """);
        assertTrue(bodyOf(listing, "M").contains("stfld 0closure1.limit"), listing);
        assertEquals(2, bodyOf(listing, "M").stream()
                .filter(line -> line.equals("stfld 0closure1.limit")).count(), listing);
    }

    @Test
    void emit_saysSoWhenALambdaKeepsAVariableALoopDeclares() {
        final SigmaCompiler.Result result = build("""
                delegate int Count(string t);
                class Monitor : IScript {
                    void Use(Count c) { }
                    void M() { for (int i = 0; i < 2; i++) { int n = i; Use((t) => n); } }
                """ + ENTRY + "}\n");
        assertFalse(result.ok());
        assertTrue(result.lines().getFirst().contains("S4011"), () -> String.join("\n", result.lines()));
    }

    @Test
    void emit_letsALambdaKeepAVariableALockDeclares() {
        // A lock's body runs once each time it is entered, so what it declares outlives no lambda's reading.
        final String listing = compile("delegate int Count(string t);\nclass Box { }\n", """
                    Box gate = new Box();
                    void Use(Count c) { }
                    void M() { lock (gate) { int n = 2; Use((t) => n); } }
                """);
        assertTrue(listing.contains(".field int n"), listing);
    }

    @Test
    void emit_saysSoWhenALambdaInAFieldsStartKeepsTheVariableOfTheOneAroundIt() {
        final SigmaCompiler.Result result = build("""
                delegate int Count();
                delegate Count Maker(int a);
                class Monitor : IScript {
                    Maker make = (a) => () => a;
                """ + ENTRY + "}\n");
        assertFalse(result.ok(), "the inner lambda would read a slot nothing was put in");
        assertTrue(result.lines().getFirst().contains("S4011"), () -> String.join("\n", result.lines()));
    }

    @Test
    void emit_writesAListingThatReadsBackAsItself() {
        final String listing = compile("""
                    private int threshold = 100;
                    private List<string> seen = new List<string>();
                    public int Count { get; private set; }

                    public Monitor(int start) {
                        threshold = start;
                    }

                    void Report() {
                        seen.Add("start");
                        for (int i = 0; i < seen.Count; i++) {
                            if (i < threshold) {
                                Console.PrintLine("at " + i);
                            }
                        }
                    }
                """);
        final AsmReader reader = new AsmReader(listing);
        final String again = AsmWriter.write(reader.read());
        assertFalse(reader.hasProblems(), () -> String.join("\n",
                reader.problems().stream().map(ListingProblem::format).toList()));
        assertEquals(listing, again);
    }

    @Test
    void emit_namesTheClassTheRuntimeStartsFromAndWhatKindOfProgramItIs() {
        assertTrue(compile("").startsWith(".asm 3\n.arch jsc:x86\n.start Tests.Monitor script\n"));
    }

    @Test
    void emit_marksAProgramThatRunsAtATerminalAsOne() {
        final SigmaCompiler.Result built = SigmaCompiler.compile(List.of(new SourceFile("Hello.sgs", PRELUDE + """
                class Hello {
                    static void Main() { Console.PrintLine("hi"); }
                }
                """)));
        assertTrue(built.ok(), () -> String.join("\n", built.lines()));
        assertTrue(built.assembly().startsWith(".asm 3\n.arch jsc:x86\n.start Tests.Hello console\n"),
                built.assembly());
    }

    /** A program that declares an interface builds: what the interface asks for has no body to read. */
    @Test
    void emit_buildsAProgramThatDeclaresAnInterface() {
        final SigmaCompiler.Result built = SigmaCompiler.compile(List.of(new SourceFile("Notes.sgs", PRELUDE + """
                interface INotes {
                    void Note(string text);
                }
                class Notes : INotes {
                    public void Note(string text) { Console.PrintLine(text); }
                    static void Main() { new Notes().Note("hi"); }
                }
                """)));
        assertTrue(built.ok(), () -> String.join("\n", built.lines()));
    }

    /**
     * A call made through the abstract class that declares a method loads, and runs the method of the object's own
     * class: the abstract class names the method with no body, as an interface does.
     */
    @Test
    void emit_callsAnAbstractMethodThroughTheClassThatDeclaresIt() {
        final SigmaCompiler.Result built = SigmaCompiler.compile(List.of(new SourceFile("Shapes.sgs", PRELUDE + """
                abstract class Shape {
                    public abstract int Sides();
                }
                class Square : Shape {
                    public override int Sides() { return 4; }
                }
                class Shapes {
                    static void Main() { Shape shape = new Square(); Console.PrintLine("sides " + shape.Sides()); }
                }
                """)));
        assertTrue(built.ok(), () -> String.join("\n", built.lines()));
        final ProgramImage program = ProgramImage.of(new AsmReader(built.assembly()).read());
        assertTrue(program.problems().isEmpty(), () -> program.problems() + "\n" + built.assembly());
        final Process process = new Process(program, ROOM, IHost.still());
        process.beginStatic(program.entryPoint(), "Main");
        process.step(PLENTY);
        assertEquals(List.of("sides 4"), process.console(), () -> String.valueOf(process.message()));
    }

    @Test
    void emit_wrapsALockedBodyInMonitorEnterAndExit() {
        final List<String> body = bodyOf(compile("    void M() { object o = null; lock (o) { int n = 1; } }\n"), "M");
        assertEquals(List.of("ldnull", "stloc 0", "ldloc 0", "dup", "stloc 1", "monitor.enter",
                "ldc.i4 1", "stloc 2", "ldloc 1", "monitor.exit", "ret"), body);
    }

    @Test
    void emit_letsGoOfTheLockOnAReturnAndOnABreak() {
        final List<String> early = bodyOf(compile("    int M() { object o = null; lock (o) { return 7; } }\n"), "M");
        final int given = early.indexOf("ldc.i4 7");
        assertEquals(List.of("ldc.i4 7", "ldloc 1", "monitor.exit", "ret"), early.subList(given, given + 4));

        final List<String> broken = bodyOf(compile(
                "    void M() { object o = null; while (true) { lock (o) { break; } } }\n"), "M");
        final int entered = broken.indexOf("monitor.enter");
        assertEquals(List.of("monitor.enter", "ldloc 1", "monitor.exit"), broken.subList(entered, entered + 3));
        assertTrue(broken.get(entered + 3).startsWith("br "), broken.get(entered + 3));
    }

    @Test
    void emit_aBreakOutOfASwitchLetsGoOfNoLockTheSwitchIsInside() {
        /*
         * The break leaves the switch, not the loop, so the lock taken between the two is still held after it
         * and is let go of once, where the lock ends. Counting from the loop let go of it at the break as well,
         * and the second letting go halted the program.
         */
        final List<String> broken = bodyOf(compile("    void M() { object o = null; int x = 1;"
                + " while (true) { lock (o) { switch (x) { case 1: break; } } } }\n"), "M");
        assertEquals(1, broken.stream().filter("monitor.exit"::equals).count(), String.join("\n", broken));

        // A continue does leave the lock, on its way back to the loop, and so lets go of it on that way out too.
        final List<String> continued = bodyOf(compile("    void M() { object o = null; int x = 1;"
                + " while (true) { lock (o) { switch (x) { case 1: continue; } } } }\n"), "M");
        assertEquals(2, continued.stream().filter("monitor.exit"::equals).count(), String.join("\n", continued));
    }

    /** How many times the listing calls that method anywhere in it. */
    private static int callsTo(final String listing, final String name) {
        int found = 0;
        for (final String raw : listing.split("\n", -1)) {
            if (raw.strip().startsWith("call ") && raw.contains("." + name + "(")) {
                found++;
            }
        }
        return found;
    }

    /**
     * Where a place is written is worked out once, however the place was written down.
     *
     * <p>An index is an expression like any other and may do something on its way to a number. Reading what is
     * there and writing what replaces it are one visit to one place, so whatever named that place runs once.
     */
    @Test
    void emit_worksOutAnIndexOnceWhenTheElementIsBothReadAndWritten() {
        final String listing = compile(
                "    int calls;\n"
                        + "    int Next() { calls = calls + 1; return 0; }\n"
                        + "    void M() { int[] n = new int[4]; n[Next()] += 5; }\n");
        assertEquals(1, callsTo(listing, "Next"),
                () -> "the index was worked out more than once:\n" + String.join("\n", bodyOf(listing, "M")));
    }

    @Test
    void emit_worksOutAnIndexOnceWhenTheElementIsStepped() {
        final String listing = compile(
                "    int calls;\n"
                        + "    int Next() { calls = calls + 1; return 0; }\n"
                        + "    void M() { int[] n = new int[4]; n[Next()]++; }\n");
        assertEquals(1, callsTo(listing, "Next"),
                () -> "the index was worked out more than once:\n" + String.join("\n", bodyOf(listing, "M")));
    }

    /**
     * A script standing on the base class compiles to a listing a machine takes.
     *
     * <p>The interface never reached the listing because a machine has nothing to do with one, and the base class
     * must not reach it either: its three do nothing, and a call to something nothing answers is a listing the
     * machine refuses at load. So the question is not what the compiler wrote but whether the machine takes it.
     */
    @Test
    void emit_writesALoadableListingForAScriptOnTheBaseClass() {
        final SigmaCompiler.Result result = build(
                "class Monitor : Script {\n public override void OnTick() { Console.PrintLine(\"tick\"); }\n}\n");
        assertTrue(result.ok(), () -> String.join("\n", result.lines()));
        final AsmReader reader = new AsmReader(result.assembly());
        final dev.jstech.computers.vm.listing.AsmProgram program = reader.read();
        final List<ListingProblem> problems = new ArrayList<>(reader.problems());
        if (!reader.hasProblems()) {
            problems.addAll(dev.jstech.computers.vm.program.ProgramImage.of(program).problems());
        }
        assertTrue(problems.isEmpty(), () -> problems.stream().map(ListingProblem::format).toList().toString());
    }

    /** A script that fills in none of the three still stands, because the base class already answers all of them. */
    @Test
    void emit_writesALoadableListingForAScriptThatOverridesNothing() {
        final SigmaCompiler.Result result = build("class Monitor : Script {\n}\n");
        assertTrue(result.ok(), () -> String.join("\n", result.lines()));
        final AsmReader reader = new AsmReader(result.assembly());
        final dev.jstech.computers.vm.listing.AsmProgram program = reader.read();
        final List<ListingProblem> problems = new ArrayList<>(reader.problems());
        if (!reader.hasProblems()) {
            problems.addAll(dev.jstech.computers.vm.program.ProgramImage.of(program).problems());
        }
        assertTrue(problems.isEmpty(), () -> problems.stream().map(ListingProblem::format).toList().toString());
    }
}
