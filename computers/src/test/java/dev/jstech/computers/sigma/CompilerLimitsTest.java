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
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Sources no compiler may go down with, and mistakes it has to say rather than pass over. */
class CompilerLimitsTest {

    private static final Duration SOON = Duration.ofSeconds(20);
    private static final String HEAD = "using System.*; using Standard.Script; namespace Tests; ";

    @Test
    void compile_refusesTypesAndTestsThatNestWithoutEnd() {
        for (final String line : List.of("int" + "*".repeat(5_000) + " p = null;", "int" + "[]".repeat(5_000)
                + " a = null;", "object o = null; object x = o" + " as object".repeat(5_000) + ";")) {
            final SigmaCompiler.Result built = assertTimeoutPreemptively(SOON,
                    () -> compiled("class A : Script { public override void OnTick() { unsafe { " + line + " } } }"));
            assertTrue(codes(built).contains("S2013"), () -> String.join("\n", built.lines()));
        }
    }

    @Test
    void compile_readsAConditionOfAnyLength() {
        final SigmaCompiler.Result nots = assertTimeoutPreemptively(SOON, () -> SigmaCompiler.compile(List.of(
                new SourceFile("A.sgs", "#if " + "!".repeat(100_000) + "NOTHING\n" + HEAD
                        + "class A : Script { public override void OnTick() { } }\n#endif\n"))));
        assertTrue(nots.ok() || !nots.lines().isEmpty(), "an even number of them, or an odd one: both are read");

        final SigmaCompiler.Result brackets = assertTimeoutPreemptively(SOON, () -> SigmaCompiler.compile(List.of(
                new SourceFile("A.sgs", "#if " + "(".repeat(100_000) + "A\n#endif\n"))));
        assertFalse(brackets.ok(), "a condition nobody could close is said to be none");
    }

    @Test
    void compile_looksAtEachStructOnceHoweverManyWaysThereAreToIt() {
        final StringBuilder types = new StringBuilder("struct S0 { public int A; } ");
        for (int i = 1; i <= 45; i++) {
            types.append("struct S").append(i).append(" { public S").append(i - 1).append(" A; public S")
                    .append(i - 1).append(" B; } ");
        }
        assertTimeoutPreemptively(SOON, () -> compiled(types
                + "class A : Script { public override void OnTick() { unsafe { int s = sizeof(S45); } } }"));
    }

    @Test
    void compile_looksAtEachInterfaceOnceHoweverManyWaysThereAreToIt() {
        final StringBuilder types = new StringBuilder("interface A0 { } interface B0 { } ");
        for (int i = 1; i <= 40; i++) {
            final String above = " : A" + (i - 1) + ", B" + (i - 1) + " { } ";
            types.append("interface A").append(i).append(above).append("interface B").append(i).append(above);
        }
        assertTimeoutPreemptively(SOON, () -> compiled(types
                + "class C : A40, B40 { } class A : Script { public override void OnTick() { C c = new C(); } }"));
    }

    @Test
    void compile_refusesATupleWhoseTypeDoublesEachTime() {
        final StringBuilder body = new StringBuilder("var t0 = (1, 2); ");
        for (int i = 1; i <= 40; i++) {
            body.append("var t").append(i).append(" = (t").append(i - 1).append(", t").append(i - 1).append("); ");
        }
        final SigmaCompiler.Result built = assertTimeoutPreemptively(SOON,
                () -> compiled("class A : Script { public override void OnTick() { " + body + "} }"));
        assertTrue(codes(built).contains("S3211"), () -> String.join("\n", built.lines()));
    }

    @Test
    void check_saysWhenAContinueLeavesAMethodWithNothingGivenBack() {
        assertFalse(compiled("class A : Script { int Of(int n) { do { if (n > 0) { continue; } return 1; } "
                + "while (n < 0); } public override void OnTick() { } }").ok());
        assertTrue(compiled("class A : Script { int Of(int n) { do { if (n > 0) { continue; } return 1; } "
                + "while (true); } public override void OnTick() { } }").ok());
    }

    @Test
    void check_takesAnOutValueAsGivenOnlyWhereItSurelyIs() {
        final String after = " int Parse(string s) { return 1; } public override void OnTick() { } }";
        assertFalse(compiled("class A : Script { bool Try(string s, out int v) "
                + "{ return s != null && (v = Parse(s)) > 0; }" + after).ok());
        assertTrue(compiled("class A : Script { int Pick(bool c, out int v) "
                + "{ return c ? (v = 1) : (v = 2); }" + after).ok());
        assertTrue(compiled("class A : Script { bool Other(string s, out int v) { if (Deep(out v)) { return true; } "
                + "return false; } bool Deep(out int v) { v = 3; return true; }" + after).ok());
    }

    @Test
    void check_saysAMisspeltCatchOnceAndNothingOfTheOneAfterIt() {
        final SigmaCompiler.Result built = compiled("class A : Script { public override void OnTick() { "
                + "try { int a = 1; } catch (Foo e) { } catch (Exception f) { } } }");
        assertEquals(1, built.diagnostics().size(), () -> String.join("\n", built.lines()));
    }

    private static List<String> codes(final SigmaCompiler.Result built) {
        return built.diagnostics().stream().map(Diagnostic::code).toList();
    }

    private static SigmaCompiler.Result compiled(final String source) {
        return SigmaCompiler.compile(List.of(new SourceFile("A.sgs", HEAD + source)));
    }
}
