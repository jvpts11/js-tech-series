/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.program.iql.IqlParser;
import dev.jstech.computers.program.iql.IqlScript;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IsmsServerNameTest {

    @Test
    void queryServer_runsOneStatementWhateverTheServerIsCalled() {
        final List<IqlScript.Statement> script = IqlScript.split(
                IsmsTemplates.queryServer("shelf\"; DROP VIEW stock; QUERY items WHERE server = \"shelf"));
        assertEquals(1, script.size(), "the name stays inside its quotes; got " + script);
        assertTrue(script.getFirst().text().startsWith("QUERY items WHERE server = "));
    }

    @Test
    void queryServer_ofANameWithQuotesInItStillReadsAsAQuery() {
        final String statement = IqlScript.split(IsmsTemplates.queryServer("Ada's \"big\" shelf")).getFirst().text();
        assertEquals("QUERY items WHERE server = 'Ada''s \"big\" shelf'", statement);
        assertTrue(IqlParser.tryParse(statement).ok(), statement);
    }

    @Test
    void queryServer_leavesAPlainNameAsItIs() {
        assertEquals("QUERY items WHERE server = \"shelf-1\"",
                IqlScript.split(IsmsTemplates.queryServer("shelf-1")).getFirst().text());
    }
}
