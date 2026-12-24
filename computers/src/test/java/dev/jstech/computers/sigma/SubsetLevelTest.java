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

import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * What the smaller language is: Σ, written in functions and structs, with arrays of characters for its text and one
 * library brought in with {@code use}. What Σ# has and Σ does not is refused where it was written, saying what Σ
 * writes instead; a whole file written the old way, with classes, is told to become Σ#.
 */
class SubsetLevelTest {

    private static SigmaSemantics.Result sigma(final String source) {
        return SigmaSemantics.checkProgram(List.of(new SourceFile("test.sg", source)), LanguageLevel.SIGMA);
    }

    private static void assertTaken(final String source) {
        final SigmaSemantics.Result result = sigma(source);
        assertTrue(result.ok(), () -> "Σ refused it: " + String.join("\n", result.lines()));
    }

    /** Refused with the code given, and the message says what to write instead. */
    private static void assertRefused(final String source, final String code, final String instead) {
        final SigmaSemantics.Result result = sigma(source);
        final String said = String.join("\n", result.lines());
        assertTrue(result.diagnostics().stream().anyMatch(d -> code.equals(d.code())), () -> "Σ took it: " + said);
        assertTrue(said.contains(instead), () -> "the message does not say '" + instead + "': " + said);
    }

    @Test
    void sigma_takesFunctionsCallingOneAnotherAndALoop() {
        assertTaken("""
                int total(int n) {
                    int sum = 0;
                    for (int i = 0; i < n; i = i + 1) {
                        sum = sum + i;
                    }
                    return sum;
                }

                int main(void) {
                    return total(4);
                }
                """);
    }

    @Test
    void sigma_takesAStructAnEnumAndAnArray() {
        assertTaken("""
                struct point { int x; int y; };

                enum colour { RED, BLUE };

                int main(void) {
                    int numbers[4];
                    struct point p;
                    numbers[0] = BLUE;
                    p.x = numbers[0];
                    return p.x;
                }
                """);
    }

    @Test
    void sigma_takesAProgramThatRunsEveryTick() {
        assertTaken("""
                use standard;

                void on_tick(void) {
                    puts("tick");
                }
                """);
    }

    /** The one library comes in with use, and its types are called by their names. */
    @Test
    void sigma_reachesItsLibraryWithUse() {
        assertTaken("""
                use standard;

                int main(void) {
                    Sound.Beep(440, 100);
                    Sound.Stop();
                    return 0;
                }
                """);
    }

    @Test
    void use_ofALibraryThereIsNot_isRefused() {
        final SigmaSemantics.Result result = sigma("use everything;\nint main(void) { return 0; }\n");
        assertTrue(result.diagnostics().stream().anyMatch(d -> "S3204".equals(d.code())),
                () -> String.join("\n", result.lines()));
    }

    @Test
    void sigma_hasNoClasses() {
        assertRefused("int main(void) { return 0; }\ninterface thing { }\n", "S3202", "write a function");
    }

    @Test
    void sigma_hasNoStringType() {
        assertRefused("int main(void) { string s; return 0; }\n", "S3202", "an array of char");
    }

    @Test
    void sigma_hasNoNew() {
        assertRefused("int main(void) { int n = new int(); return n; }\n", "S3202", "calloc");
    }

    @Test
    void sigma_hasNoLambdas() {
        assertRefused("int main(void) { int f = x => x; return 0; }\n", "S3202", "hand its name over");
    }

    @Test
    void sigma_hasNoForeach() {
        assertRefused("int main(void) { int n[2]; foreach (int x in n) { } return 0; }\n", "S3202", "for");
    }

    @Test
    void sigma_hasNoExceptions() {
        assertRefused("int main(void) { try { } finally { } return 0; }\n", "S3202", "last_error()");
    }

    @Test
    void sigma_hasNoStackalloc() {
        assertRefused("int main(void) { int *n = stackalloc int[4]; return 0; }\n", "S3202", "int values[16]");
    }

    /** A file written the old way, with classes, is told once to become Σ#. */
    @Test
    void oldSigma_isToldOnceToBecomeSigmaSharp() {
        final SigmaSemantics.Result result = sigma("using Standard.*; namespace Tests; "
                + "class Watch : Script { public override void OnTick() { } }");
        assertEquals(List.of("S3203"), result.diagnostics().stream().map(Diagnostic::code).toList());
        assertTrue(String.join("\n", result.lines()).contains("sgsc"), () -> String.join("\n", result.lines()));
    }

    /** Of each type of its library, Σ has a part, and names that part when a program reaches past it. */
    @Test
    void sigma_hasOnlyPartOfEachTypeItHas_andNamesThatPart() {
        final SigmaSemantics.Result result = sigma("use standard;\nint main(void) { long n = Console.ReadLong(); "
                + "return 0; }\n");
        assertTrue(result.diagnostics().stream().anyMatch(d -> "S3052".equals(d.code())),
                () -> "it went through: " + String.join("\n", result.lines()));
        assertTrue(result.lines().stream().anyMatch(line -> line.contains("PrintLine")),
                () -> "the message does not say what Console has: " + String.join("\n", result.lines()));
    }

    /** Writing a name of the full library out in full does not walk past the one library Σ has. */
    @Test
    void sigma_cannotReachTheFullLibraryByWritingItsNameOutInFull() {
        final SigmaSemantics.Result result = sigma("int main(void) { int n = System.Utils.Random.Next(4); "
                + "return n; }\n");
        assertTrue(result.diagnostics().stream().anyMatch(d -> "S3052".equals(d.code())),
                () -> "it went through: " + String.join("\n", result.lines()));
    }

    /** A name whose library was not taken in is answered in the smaller language's own word for taking one in. */
    @Test
    void sigma_aNameWithoutItsLibrary_isToldToUseIt() {
        final SigmaSemantics.Result result = sigma("int main(void) { Console.PrintLine(\"hi\"); return 0; }\n");
        final String said = String.join("\n", result.lines());
        assertTrue(result.diagnostics().stream().anyMatch(d -> "S3040".equals(d.code())), said);
        assertTrue(said.contains("write 'use standard;' at the top of the file"), said);
        assertFalse(said.contains("using"), said);
    }

    /** And one that is in no library of the smaller language is not said to be a line away. */
    @Test
    void sigma_aNameOnlyTheFullLibraryHas_isNotSaidToBeALineAway() {
        final SigmaSemantics.Result result = sigma("use standard;\nint main(void) { long n = Stopwatch.Ticks(); "
                + "return 0; }\n");
        final String said = String.join("\n", result.lines());
        assertFalse(said.contains("S3040") || said.contains("using"), said);
        assertFalse(result.diagnostics().isEmpty(), "it is refused all the same");
        assertFalse(said.contains("the the "), said);
    }

    /** The full language is not narrowed by any of this: it goes on taking everything it took before. */
    @Test
    void fullLanguage_isLeftAlone() {
        final SigmaSemantics.Result result = SigmaSemantics.checkProgram(List.of(new SourceFile("Test.sgs",
                "using Standard.*; using System.*; using System.Collections.*; namespace Tests; "
                        + "class M { static void Main() { List<int> n = new List<int>(); "
                        + "var total = 0; foreach (int x in n) { total = total + x; } } }")));
        assertEquals(List.of(), result.diagnostics().stream().map(Diagnostic::code).toList());
    }
}
