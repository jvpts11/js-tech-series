/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.program.iql.query.IqlType;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ProcedureParamsTest {

    @Test
    void declare_readsNamesTypesAndDefaults() {
        final List<ProcedureParams.Param> params = ProcedureParams.declare("@min INT, @item TEXT = 'diamond'");
        assertEquals(2, params.size());
        assertEquals("@min", params.get(0).name());
        assertEquals(IqlType.INT, params.get(0).type());
        assertNull(params.get(0).fallback());
        assertEquals("@item", params.get(1).name());
        assertEquals(IqlType.TEXT, params.get(1).type());
        assertEquals("diamond", params.get(1).fallback());
    }

    @Test
    void declare_emptyTextDeclaresNone() {
        assertTrue(ProcedureParams.declare("  ").isEmpty());
    }

    @Test
    void declare_refusesABadName() {
        assertThrows(IqlError.class, () -> ProcedureParams.declare("min INT"));
        assertThrows(IqlError.class, () -> ProcedureParams.declare("@1min INT"));
    }

    @Test
    void declare_refusesAnUnknownType() {
        assertThrows(IqlError.class, () -> ProcedureParams.declare("@min NUMBERS"));
    }

    @Test
    void declare_refusesTheSameNameTwice() {
        assertThrows(IqlError.class, () -> ProcedureParams.declare("@min INT, @MIN REAL"));
    }

    @Test
    void declare_refusesADefaultOfTheWrongType() {
        assertThrows(IqlError.class, () -> ProcedureParams.declare("@min INT = 'lots'"));
    }

    @Test
    void bind_byPlace() {
        final Map<String, ProcedureParams.Bound> values = ProcedureParams.bind(params(), "64, 'iron_ingot'");
        assertEquals("64", values.get("@min").value());
        assertEquals("iron_ingot", values.get("@item").value());
    }

    @Test
    void bind_byNameInAnyOrderAndCase() {
        final Map<String, ProcedureParams.Bound> values = ProcedureParams.bind(params(), "@ITEM = 'coal', @min = 8");
        assertEquals("8", values.get("@min").value());
        assertEquals("coal", values.get("@item").value());
    }

    @Test
    void bind_takesTheDefaultOfAParameterLeftOut() {
        assertEquals("diamond", ProcedureParams.bind(params(), "64").get("@item").value());
    }

    @Test
    void bind_refusesAMissingValue() {
        assertThrows(IqlError.class, () -> ProcedureParams.bind(params(), ""));
    }

    @Test
    void bind_refusesTooManyValues() {
        assertThrows(IqlError.class, () -> ProcedureParams.bind(params(), "1, 'a', 3"));
    }

    @Test
    void bind_refusesAValueOfTheWrongType() {
        assertThrows(IqlError.class, () -> ProcedureParams.bind(params(), "'sixty'"));
    }

    @Test
    void bind_refusesAnUnknownName() {
        assertThrows(IqlError.class, () -> ProcedureParams.bind(params(), "@max = 3"));
    }

    @Test
    void bind_keepsACommaInsideQuotesInOneValue() {
        assertEquals("a, b", ProcedureParams.bind(params(), "1, 'a, b'").get("@item").value());
    }

    @Test
    void substitute_quotesATextAsTheStatementQuotes() {
        final Map<String, ProcedureParams.Bound> values = ProcedureParams.bind(params(), "64, 'it''s'");
        assertEquals("QUERY * FROM prices WHERE item = 'it''s' AND qty > 64",
                ProcedureParams.substitute("QUERY * FROM prices WHERE item = @item AND qty > @min", values, true));
        assertEquals("CRAFT \"it's\" TO 64", ProcedureParams.substitute("CRAFT @item TO @min", values, false));
    }

    @Test
    void substitute_anItemIsBareToTheItemVerbsAndQuotedToAQuery() {
        final Map<String, ProcedureParams.Bound> values = ProcedureParams.bind(
                ProcedureParams.declare("@item ITEM, @n INT"), "diamond, 64");
        assertEquals("CRAFT 64 diamond", ProcedureParams.substitute("CRAFT @n @item", values, false));
        assertEquals("QUERY * FROM items WHERE item = 'diamond'",
                ProcedureParams.substitute("QUERY * FROM items WHERE item = @item", values, true));
    }

    @Test
    void substitute_leavesAParameterNameInsideQuotesAlone() {
        final Map<String, ProcedureParams.Bound> values = ProcedureParams.bind(params(), "64");
        assertEquals("INSERT INTO notes VALUES ('@min', 64)",
                ProcedureParams.substitute("INSERT INTO notes VALUES ('@min', @min)", values, true));
    }

    @Test
    void substitute_aValueCannotEndTheText() {
        final Map<String, ProcedureParams.Bound> values = ProcedureParams.bind(params(), "1, 'x''; DROP TABLE t; --'");
        assertEquals("QUERY * FROM t WHERE item = 'x''; DROP TABLE t; --'",
                ProcedureParams.substitute("QUERY * FROM t WHERE item = @item", values, true));
    }

    @Test
    void substitute_refusesADoubleQuoteInAnItemVerbsText() {
        final Map<String, ProcedureParams.Bound> values = ProcedureParams.bind(params(), "1, 'say \"hi\"'");
        assertThrows(IqlError.class, () -> ProcedureParams.substitute("CRAFT @item TO 1", values, false));
    }

    @Test
    void boundOf_readsTheTypeFromTheValue() {
        assertEquals(IqlType.INT, ProcedureParams.boundOf(64L).type());
        assertEquals(IqlType.INT, ProcedureParams.boundOf(64).type());
        assertEquals(IqlType.REAL, ProcedureParams.boundOf(1.5).type());
        assertEquals(IqlType.BOOL, ProcedureParams.boundOf(true).type());
        assertEquals(IqlType.TEXT, ProcedureParams.boundOf("diamond").type());
        assertEquals("", ProcedureParams.boundOf(null).value());
    }

    @Test
    void keyOf_isLowerCaseWithItsAtSign() {
        assertEquals("@min", ProcedureParams.keyOf("MIN"));
        assertEquals("@min", ProcedureParams.keyOf(" @Min "));
    }

    private static List<ProcedureParams.Param> params() {
        return ProcedureParams.declare("@min INT, @item TEXT = 'diamond'");
    }
}
