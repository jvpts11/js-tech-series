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

import dev.jstech.computers.sigma.parse.CParser;
import dev.jstech.computers.vm.listing.AsmProgram;
import dev.jstech.computers.vm.listing.AsmReader;
import dev.jstech.computers.vm.program.IHost;
import dev.jstech.computers.vm.program.Process;
import dev.jstech.computers.vm.program.ProgramImage;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class CSigmaTest {

    private static final long ROOM = 1L << 20;
    private static final int PLENTY = 1_000_000;

    @Test
    void program_countsWhatItsStructsHold() {
        assertEquals(List.of("4 items in silo", "iron"), run("""
                use standard;

                struct stock {
                    char name[32];
                    int amount;
                };

                typedef int (*counter)(struct stock *list, int n);

                enum state { READY, WAITING, ENDED };

                static counter counted[2];

                int count(struct stock *list, int n) {
                    int total = 0;
                    for (int i = 0; i < n; i++)
                        total += list[i].amount;
                    return total;
                }

                int main(void) {
                    struct stock list[64];
                    char label[16] = "silo";
                    list[0].amount = 3;
                    list[1].amount = WAITING;
                    strcpy(list[0].name, "iron");
                    counted[0] = count;
                    printf("%d items in %s\\n", counted[0](list, 2), label);
                    puts(list[0].name);
                    return 0;
                }
                """));
    }

    @Test
    void textFunctions_workOnCharactersInMemory() {
        assertEquals(List.of("12 of iron (10)", "10", "of iron", "null ok", "-1 0", "gold 7"), run("""
                use standard;

                struct stock {
                    char name[32];
                    int amount;
                };

                int main(void) {
                    char line[64];
                    char *nothing = 0;
                    struct stock *rows = calloc(4, sizeof(struct stock));
                    int n = sprintf(line, "%d of %s", 12, "iron");
                    printf("%s (%d)\\n", line, n);
                    printf("%d\\n", strlen(line));
                    puts(strstr(line, "of"));
                    if (nothing == NULL && strstr(line, "zinc") == 0)
                        puts("null ok");
                    printf("%d %d\\n", strcmp("a", "b"), strcmp(line, line));
                    strcpy(rows[1].name, "gold");
                    rows[1].amount = 7;
                    printf("%s %d\\n", rows[1].name, rows[1].amount);
                    free(rows);
                    return 0;
                }
                """));
    }

    @Test
    void condition_takesNumbersAndAddresses() {
        assertEquals(List.of("set", "empty", "none"), run("""
                use standard;

                int main(void) {
                    int flags = 0x80 | 3;
                    char *nothing = NULL;
                    if (flags & 0x80)
                        puts("set");
                    if (!(flags & 0x40))
                        puts("empty");
                    if (!nothing)
                        puts("none");
                    return 0;
                }
                """));
    }

    @Test
    void hexadecimal_isReadAsTheNumberItWrites() {
        assertEquals(List.of("96 233 255"), run("""
                use standard;

                int main(void) {
                    printf("%d %d %d\\n", 0x60, 0xE9, 0xff);
                    return 0;
                }
                """));
    }

    @Test
    void structHoldingAnArray_livesOnlyInMemory() {
        assertTrue(errors("""
                use standard;

                struct stock {
                    char name[32];
                    int amount;
                };

                int main(void) {
                    struct stock one;
                    return 0;
                }
                """).stream().anyMatch(line -> line.contains("S3206")));
    }

    @Test
    void arrayInsideAStruct_isNotGivenAValue() {
        assertTrue(errors("""
                use standard;

                struct stock {
                    char name[32];
                    int amount;
                };

                int main(void) {
                    struct stock list[4];
                    list[0].name = "x";
                    return 0;
                }
                """).stream().anyMatch(line -> line.contains("S3209")));
    }

    @Test
    void busItems_needsANameAndAnAmount() {
        assertTrue(errors("""
                use standard;

                struct pair { int a; int b; };

                int main(void) {
                    struct pair list[4];
                    int n = bus_items(list, 4);
                    return 0;
                }
                """).stream().anyMatch(line -> line.contains("S3208")));
    }

    @Test
    void busItems_readsTheNetworksStock() {
        final SigmaCompiler.Result built = built("""
                use standard;

                struct stock {
                    char name[32];
                    long amount;
                };

                int main(void) {
                    struct stock list[64];
                    printf("%d items\\n", bus_items(list, 64));
                    return 0;
                }
                """);
        assertTrue(built.ok(), () -> String.join("\n", built.lines()));
        assertTrue(built.assembly().contains("Network.Stock()"), built::assembly);
        assertTrue(built.assembly().contains("Memory.PutStock("), built::assembly);
    }

    @Test
    void oldSigma_isToldToBecomeSigmaSharp() {
        assertTrue(errors("""
                using Standard.*;
                namespace Old;
                class Tool { static void Main() { printf("hi"); } }
                """).stream().anyMatch(line -> line.contains("S3203")));
    }

    @Test
    void sigmaSharpCompiler_refusesASigmaFile() {
        final SigmaCompiler.Result built = SigmaCompiler.compile(List.of(new SourceFile("tool.sg",
                "int main(void) { return 0; }\n")), AsmProgram.DEFAULT_ISA, LanguageLevel.SIGMA_SHARP);
        assertFalse(built.ok());
        assertTrue(built.lines().stream().anyMatch(line -> line.contains("S3207")), () -> built.lines().toString());
    }

    /** The new Σ starts at int main from its first version, where Σ# took a Main that gives back a code at its 2nd. */
    @Test
    void firstVersion_buildsAProgramThatStartsAtIntMain() {
        final SigmaCompiler.Result built = SigmaCompiler.compile(List.of(new SourceFile("tool.sg", """
                use standard;

                int main(void) {
                    printf("Hello\\n");
                    return 0;
                }
                """)), AsmProgram.DEFAULT_ISA, LanguageLevel.SIGMA, 1);
        assertTrue(built.ok(), () -> built.lines().toString());
    }

    @Test
    void writtenIn_isSigmaOnlyWhenEveryFileIs() {
        assertEquals(LanguageLevel.SIGMA, SigmaCompiler.writtenIn(List.of(new SourceFile("a.sg", ""),
                new SourceFile("b.sg", ""))));
        assertEquals(LanguageLevel.SIGMA_SHARP, SigmaCompiler.writtenIn(List.of(new SourceFile("a.sg", ""),
                new SourceFile("b.sgs", ""))));
    }

    private static SigmaCompiler.Result built(final String source) {
        return SigmaCompiler.compile(List.of(new SourceFile("tool.sg", source)), AsmProgram.DEFAULT_ISA,
                LanguageLevel.SIGMA);
    }

    private static List<String> errors(final String source) {
        final SigmaCompiler.Result result = built(source);
        assertFalse(result.ok(), "the program does not compile");
        return result.lines();
    }

    /** A program of several files calls the functions and reads the globals of another, as the linker finds them. */
    @Test
    void program_ofSeveralFiles_reachesWhatAnotherFileDeclares() {
        final SigmaCompiler.Result result = SigmaCompiler.compile(List.of(
                new SourceFile("main.sg", "use standard;\n\nint main(void) {\n    count = 4;\n    say(\"hi\");\n"
                        + "    keep(2, 9);\n    printf(\"%d %d\\n\", twice(count), kept(2));\n    return 0;\n}\n"),
                new SourceFile("tty.sg", "use standard;\n\nint count = 0;\nstatic int table[4];\n\n"
                        + "void say(char *s) {\n    puts(s);\n}\n\nint twice(int n) {\n    return n * 2;\n}\n\n"
                        + "void keep(int at, int value) {\n    table[at] = value;\n}\n\n"
                        + "int kept(int at) {\n    return table[at];\n}\n")), "jsc:ia_16", LanguageLevel.SIGMA);
        assertEquals(List.of("hi", "8 9"), ran(result));
    }

    @Test
    void program_declaresSeveralNamesInAForAndInASwitch() {
        assertEquals(List.of("5", "iron 3"), run("""
                use standard;

                int main(void) {
                    int turns = 0;
                    for (int i = 0, j = 10; i < j; i++, j--)
                        turns++;
                    printf("%d\\n", turns);
                    switch (turns) {
                    case 5:
                        char name[8] = "iron";
                        int a = 1, b = 2;
                        printf("%s %d\\n", name, a + b);
                        break;
                    }
                    return 0;
                }
                """));
    }

    @Test
    void program_takesUnsignedAndTheOtherLanguagesWordsAsNames() {
        assertEquals(List.of("12"), run("""
                use standard;

                int twice(unsigned n) {
                    return n * 2;
                }

                int main(void) {
                    unsigned n = 5;
                    int in = 1, out = 1, base = 0;
                    printf("%d\\n", twice(n) + in + out + base);
                    return 0;
                }
                """));
    }

    @Test
    void globals_keepTheirConstAndRefuseBracesForAValue() {
        final String main = "\nint main(void) {\n    return 0;\n}\n";
        errors("use standard;\nconst int LIMIT = 5;\nint main(void) {\n    LIMIT = 6;\n    return 0;\n}\n");
        errors("use standard;\nstruct stock { int amount; };\nstatic struct stock now = { 3 };" + main);
        assertTrue(built("use standard;\nconst char *name = \"iron\";\nint main(void) {\n    name = \"gold\";\n"
                + "    return 0;\n}\n").ok(), "the const is what it points at's");
    }

    @Test
    void fileClassOf_tellsFilesApartByEveryMarkInTheirNames() {
        assertEquals(3, Set.of(CParser.fileClassOf("net-util.sg"), CParser.fileClassOf("net_util.sg"),
                CParser.fileClassOf("net/util.sg")).size());
    }

    private static List<String> run(final String source) {
        return ran(built(source));
    }

    private static List<String> ran(final SigmaCompiler.Result result) {
        assertTrue(result.ok(), () -> String.join("\n", result.lines()));
        final AsmReader reader = new AsmReader(result.assembly());
        final ProgramImage program = ProgramImage.of(reader.read());
        assertFalse(reader.hasProblems(), "the listing reads back");
        final Process process = new Process(program, ROOM, IHost.still());
        process.beginStatic(program.entryPoint(), "Main");
        process.step(PLENTY);
        assertEquals(Process.State.FINISHED, process.state(), () -> String.valueOf(process.message()));
        return process.console();
    }
}
