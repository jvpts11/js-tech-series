/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.harbor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class HarborfileTest {

    @Test
    void read_takesEveryInstruction() {
        final Harborfile file = Harborfile.read("""
                # the shop
                FROM sigma:4

                WORKDIR /srv/shop
                COPY Shop.exe .
                COPY prices.txt /etc/prices.txt
                EXPOSE 80
                CMD ["Shop.exe", "--open late"]
                """).file();
        assertEquals("sigma:4", file.from());
        assertEquals("srv/shop", file.workdir());
        assertEquals(List.of(new Harborfile.Copy("Shop.exe", "srv/shop", true),
                new Harborfile.Copy("prices.txt", "etc/prices.txt", false)), file.copies());
        assertEquals(80, file.expose());
        assertEquals(List.of("Shop.exe", "--open late"), file.command());
        assertEquals(6, file.steps().size());
    }

    @Test
    void read_takesACommandWrittenAsWords() {
        assertEquals(List.of("Shop.exe", "80"),
                Harborfile.read("FROM sigma\nCOPY Shop.exe /app/\nCMD Shop.exe 80").file().command());
    }

    @Test
    void read_saysWhatIsWrongAndWhere() {
        assertWrong("COPY a b", "Harborfile:1: FROM must come first");
        assertWrong("FROM sigma\nRUN make", "Harborfile:2: unknown instruction: RUN");
        assertWrong("FROM sigma\nCOPY a", "Harborfile:2: COPY requires a file and where it goes");
        assertWrong("FROM sigma\nEXPOSE 70000", "Harborfile:2: EXPOSE requires a port");
        assertWrong("FROM sigma\nCOPY a b", "no CMD");
        assertWrong("# nothing", "Harborfile is empty");
    }

    @Test
    void inside_neverLeavesTheContainer() {
        assertEquals("app/data.txt", Harborfile.inside("app", "data.txt"));
        assertEquals("etc/hosts", Harborfile.inside("app", "/etc/hosts"));
        assertEquals("etc/passwd", Harborfile.inside("app", "../../../etc/passwd"));
        assertEquals("", Harborfile.inside("app", ".."));
    }

    private static void assertWrong(final String text, final String said) {
        final Harborfile.Read read = Harborfile.read(text);
        assertNull(read.file(), text);
        assertTrue(read.wrong().english().contains(said), read.wrong().english());
    }
}
