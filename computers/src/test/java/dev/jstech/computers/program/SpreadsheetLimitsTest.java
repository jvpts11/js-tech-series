/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** What a sheet does with a file past its rows and columns, a formula past its depth and a word like a number. */
class SpreadsheetLimitsTest {

    private Spreadsheet sheet;

    @BeforeEach
    void setUp() {
        sheet = new Spreadsheet();
    }

    @Test
    void display_countsTheDepthOfEveryCellAFormulaGoesThrough() {
        // Each one on its own is well inside the depth a formula may have; one inside the next they are far past it.
        for (int row = 0; row < Spreadsheet.ROWS - 1; row++) {
            sheet.set(row, 0, "=" + "(".repeat(200) + "A" + (row + 2) + ")".repeat(200));
        }
        assertEquals(Spreadsheet.ERROR, sheet.display(0, 0));
        sheet.set(0, 1, "=((2))+1");
        assertEquals("3", sheet.display(0, 1), "and the next formula starts from nothing");
    }

    @Test
    void toCsv_keepsTheRowsPastTheSheet() {
        final StringBuilder file = new StringBuilder();
        for (int row = 1; row <= Spreadsheet.ROWS + 40; row++) {
            file.append("row ").append(row).append('\n');
        }
        sheet.fromCsv(file.toString());
        assertEquals(file.toString(), sheet.toCsv());
    }

    @Test
    void toCsv_keepsTheColumnsPastTheSheet() {
        final StringBuilder line = new StringBuilder("c0");
        for (int column = 1; column < Spreadsheet.COLUMNS + 5; column++) {
            line.append(",c").append(column);
        }
        sheet.fromCsv(line + "\n");
        sheet.set(0, 0, "first");
        assertEquals("first" + line.substring(2) + "\n", sheet.toCsv());
    }

    @Test
    void fromCsv_forgetsWhatTheFileBeforeHeldPastTheSheet() {
        sheet.fromCsv("x\n".repeat(Spreadsheet.ROWS + 1));
        sheet.fromCsv("y\n");
        assertEquals("y\n", sheet.toCsv());
    }

    @Test
    void sum_overAWordJavaReadsAsANumberCountsItAsNothing() {
        sheet.set(0, 0, "Infinity");
        sheet.set(1, 0, "NaN");
        sheet.set(2, 0, "5");
        sheet.set(3, 0, "=SUM(A1:A3)");
        assertEquals("5", sheet.display(3, 0));
    }

    @Test
    void display_ofAResultPastEveryNumberIsAnError() {
        sheet.set(0, 0, "1e300");
        sheet.set(1, 0, "=A1*A1");
        assertEquals(Spreadsheet.ERROR, sheet.display(1, 0));
    }
}
