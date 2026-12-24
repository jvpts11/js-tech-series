/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.sigma;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.sigma.ast.IDecl;
import dev.jstech.computers.sigma.ast.IStmt;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Words of Σ# a program written as C calls its own things by. */
class CFreeWordsTest {

    private static final String FILE = "names.sg";

    /* The statements of the one function of a file, which has to read with nothing wrong. */
    private static List<IStmt> body(final String statements) {
        final SigmaFrontEnd.Result result = SigmaFrontEnd.parse(new SourceFile(FILE,
                "int main(void) {\n" + statements + "\n}\n"));
        assertTrue(result.ok(), () -> String.join("\n", result.lines()));
        final IDecl.ClassDecl file = (IDecl.ClassDecl) result.unit().declared().getLast().type();
        return ((IDecl.MethodDecl) file.members().getFirst()).body().statements();
    }

    @Test
    void lockAndDispose_areNamesInC() {
        final List<IStmt> read = body("int dispose = 2;\nint lock = dispose;\ndispose = lock + 1;\nreturn dispose;");
        assertEquals("dispose", assertInstanceOf(IStmt.LocalDecl.class, read.get(0)).name());
        assertEquals("lock", assertInstanceOf(IStmt.LocalDecl.class, read.get(1)).name());
        assertInstanceOf(IStmt.ExprStmt.class, body("lock(1);").getFirst(), "a call of a function of the program's");
    }

    @Test
    void disposeOfAThing_stillFreesIt() {
        assertInstanceOf(IStmt.Dispose.class, body("dispose thing;").getFirst());
    }
}
