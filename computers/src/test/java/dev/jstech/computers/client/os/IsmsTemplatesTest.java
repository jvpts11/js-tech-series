/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.program.iql.IqlCatalog;
import dev.jstech.computers.program.iql.IqlDefinition;
import dev.jstech.computers.program.iql.IqlDefinitionParser;
import dev.jstech.computers.program.iql.IqlSavedObject;
import dev.jstech.computers.program.iql.IqlScript;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class IsmsTemplatesTest {

    @Test
    void modifyProcedure_putsTheNewOneInTheOldOnesPlaceAndDropsNothing() {
        final IqlCatalog catalog = new IqlCatalog();
        catalog.put(IqlSavedObject.from(IqlDefinitionParser.tryParse(
                "CREATE PROCEDURE restock AS { CRAFT 64 torch; }")));
        final List<IqlScript.Statement> script = IqlScript.split(
                IsmsTemplates.modifyProcedure("restock", "", "{ CRAFT 32 chest; }"));
        assertEquals(1, script.size());
        final IqlDefinition made = IqlDefinitionParser.tryParse(script.getFirst().text());
        assertEquals(IqlDefinition.Verb.CREATE, made.verb());
        catalog.put(IqlSavedObject.from(made));
        assertEquals(1, catalog.size());
        assertEquals("{ CRAFT 32 chest; }",
                catalog.get(IqlDefinition.ObjectType.PROCEDURE, "restock").body());
    }

    @Test
    void modifyProcedure_keepsTheParametersItTakes() {
        final IqlSavedObject before = IqlSavedObject.from(IqlDefinitionParser.tryParse(
                "CREATE PROCEDURE restock @min INT, @item TEXT = 'torch' AS { CRAFT @min @item; }"));
        final List<IqlScript.Statement> script = IqlScript.split(
                IsmsTemplates.modifyProcedure(before.name(), before.triggerSpec(), before.body()));
        assertEquals(1, script.size());
        assertEquals(before, IqlSavedObject.from(IqlDefinitionParser.tryParse(script.getFirst().text())));
    }
}
