/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.sigma;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.vm.listing.AsmReader;
import dev.jstech.computers.vm.program.IHost;
import dev.jstech.computers.vm.program.Process;
import dev.jstech.computers.vm.program.ProgramImage;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * What a Σ# program's objects do as C#'s do: an override calling what it overrides, a property only its type writes,
 * an event of a delegate filled in with its arguments, and what an array or a list reads as in a text.
 */
class SigmaObjectsTest {

    private static final long ROOM = 64L * 1024;
    private static final int PLENTY = 100_000;
    private static final String PRELUDE = "using System.*; using System.IO.*; using System.Collections.*; "
            + "namespace Shop;\n";

    @Test
    void base_callsTheMethodAboveAndNeverTheOverrideAgain() {
        assertEquals(List.of("smelter: machine 3", "machine 4"), run("""
                class Machine {
                    public virtual string Says(int n) { return "machine " + n; }
                }
                class Smelter : Machine {
                    public override string Says(int n) { return "smelter: " + base.Says(n + 1); }
                }
                class Till {
                    static void Main() {
                        Machine one = new Smelter();
                        Console.PrintLine(one.Says(2));
                        Machine two = new Machine();
                        Console.PrintLine(two.Says(4));
                    }
                }
                """));
    }

    /** Through two classes: each override calls the one above it, down to the first. */
    @Test
    void base_climbsOneClassAtATime() {
        assertEquals(List.of("cba"), run("""
                class A { public virtual string Name() { return "a"; } }
                class B : A { public override string Name() { return "b" + base.Name(); } }
                class C : B { public override string Name() { return "c" + base.Name(); } }
                class Till { static void Main() { A made = new C(); Console.PrintLine(made.Name()); } }
                """));
    }

    /** A place of an array of structs is an empty struct, the structs inside it too, and each place its own. */
    @Test
    void array_ofStructsStartsWithAnEmptyOneInEachPlace() {
        assertEquals(List.of("0", "7 0", "0 5"), run("""
                struct Spot { public int X; public int Y; }
                struct Line { public Spot From; public Spot To; }
                class Till {
                    static void Main() {
                        Spot[] spots = new Spot[3];
                        Console.PrintLine(spots[2].X + "");
                        spots[0].X = 7;
                        Console.PrintLine(spots[0].X + " " + spots[1].X);
                        Line[] lines = new Line[2];
                        lines[1].To.Y = 5;
                        Console.PrintLine(lines[0].To.Y + " " + lines[1].To.Y);
                    }
                }
                """));
    }

    @Test
    void property_withAGetAloneIsFilledInByItsOwnConstructor() {
        assertEquals(List.of("iron"), run("""
                class Stock {
                    public string Name { get; }
                    public Stock(string name) { Name = name; }
                }
                class Till { static void Main() { Console.PrintLine(new Stock("iron").Name); } }
                """));
        assertTrue(refused("""
                class Stock { public string Name { get; } public void Call(string name) { Name = name; } }
                class Till { static void Main() { } }
                """).contains("'Name' is readonly"));
    }

    @Test
    void property_withAPrivateSetIsWrittenByItsOwnTypeAlone() {
        final String type = """
                class Stock {
                    public int Count { get; private set; }
                    public void Add(int n) { Count = Count + n; }
                }
                """;
        assertEquals(List.of("5"), run(type + """
                class Till { static void Main() { Stock s = new Stock(); s.Add(5); Console.PrintLine("" + s.Count); } }
                """));
        final String said = refused(type
                + "class Till { static void Main() { Stock s = new Stock(); s.Count = 5; } }\n");
        assertTrue(said.contains("'Count.set' is private to 'Stock'"), said);
    }

    @Test
    void event_ofADelegateWithArgumentsIsRaisedAndHeard() {
        assertEquals(List.of("heard 7"), run("""
                class Gauge {
                    public event Action<int> Moved;
                    public void Move(int to) { Moved(to); }
                }
                class Till {
                    static void Main() {
                        Gauge gauge = new Gauge();
                        gauge.Moved += n => Console.PrintLine("heard " + n);
                        gauge.Move(7);
                    }
                }
                """));
    }

    @Test
    void text_joinedToAnArrayOrAListSaysItsType() {
        assertEquals(List.of("int[] List Map"), run("""
                class Till {
                    static void Main() {
                        int[] numbers = new int[3];
                        List<int> held = new List<int>();
                        Map<string, int> prices = new Map<string, int>();
                        Console.PrintLine(numbers + " " + held + " " + prices);
                    }
                }
                """));
    }

    /** A field and a local with no value of their own start as their type does, and read so. */
    @Test
    void number_leftWithNoValueReadsAsZero() {
        assertEquals(List.of("0 0"), run("""
                class Till {
                    static int kept;
                    int held;
                    static void Main() { Till till = new Till(); Console.PrintLine(kept + " " + till.held); }
                }
                """));
    }

    /** In Σ, {@code scanf("%d", &n)} fills the variable in, as C writes it. */
    @Test
    void scanf_inSigmaTakesTheAddressOfTheVariable() {
        final SigmaCompiler.Result built = SigmaCompiler.compile(List.of(new SourceFile("tool.sg", """
                use standard;

                int main(void) {
                    int n;
                    if (scanf("%d", &n) == 1)
                        printf("got %d\\n", n);
                    return 0;
                }
                """)), "jsc:ia_16", LanguageLevel.SIGMA);
        assertTrue(built.ok(), () -> String.join("\n", built.lines()));
        final Process process = started(built);
        process.step(PLENTY);
        process.offerInput("42");
        process.step(PLENTY);
        assertTrue(process.console().contains("got 42"), () -> process.console() + " " + process.message());
    }

    /** A file called at on_tick never runs a main, so one with both is refused rather than run without it. */
    @Test
    void sigmaFile_withAMainAndAnOnTickIsRefused() {
        final SigmaCompiler.Result built = SigmaCompiler.compile(List.of(new SourceFile("tool.sg",
                "use standard;\n\nvoid on_tick(void) {\n    puts(\"tick\");\n}\n\n"
                        + "int main(void) {\n    return 0;\n}\n")),
                "jsc:ia_16", LanguageLevel.SIGMA);
        assertFalse(built.ok(), "it was taken");
        assertTrue(String.join("\n", built.lines()).contains("a program starts at one main"),
                () -> String.join("\n", built.lines()));
    }

    private static List<String> run(final String source) {
        final SigmaCompiler.Result built = built(source);
        assertTrue(built.ok(), () -> String.join("\n", built.lines()));
        final Process process = started(built);
        process.step(PLENTY);
        assertEquals(Process.State.FINISHED, process.state(), () -> String.valueOf(process.message()));
        return process.console();
    }

    private static Process started(final SigmaCompiler.Result built) {
        final AsmReader reader = new AsmReader(built.assembly());
        final ProgramImage program = ProgramImage.of(reader.read());
        assertFalse(reader.hasProblems(), "the listing reads back");
        assertTrue(program.problems().isEmpty(), () -> program.problems() + "\n" + built.assembly());
        final Process process = new Process(program, ROOM, IHost.still());
        process.beginStatic(program.entryPoint(), "Main");
        return process;
    }

    private static String refused(final String source) {
        final SigmaCompiler.Result built = built(source);
        assertFalse(built.ok(), "it was taken");
        return String.join("\n", built.lines());
    }

    private static SigmaCompiler.Result built(final String source) {
        return SigmaCompiler.compile(List.of(new SourceFile("Till.sgs", PRELUDE + source)));
    }
}
